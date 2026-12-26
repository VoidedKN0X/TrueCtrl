package com.vknxworks.truectrl.data.server

import com.vknxworks.truectrl.data.api.SignIns
import com.vknxworks.truectrl.data.api.Capabilities
import com.vknxworks.truectrl.data.api.LoginResult
import com.vknxworks.truectrl.data.api.ReadOnlyGate
import com.vknxworks.truectrl.data.api.RpcEvent
import com.vknxworks.truectrl.data.api.RpcSocket
import com.vknxworks.truectrl.data.overview.SystemInfo
import com.vknxworks.truectrl.data.api.TnAuth
import com.vknxworks.truectrl.data.api.TnError
import com.vknxworks.truectrl.data.api.httpFor
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import com.vknxworks.truectrl.data.api.str
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive
import okhttp3.OkHttpClient

/** What the signed-in user may do, and the server's state, for the active server. */
data class Access(
    val capabilities: Capabilities? = null,
    val info: SystemInfo? = null,
    /** A signed-in connection is open right now. */
    val connected: Boolean = false,
    /** Connecting or signing in. */
    val loading: Boolean = true,
    /** Why the last attempt failed; cleared when connected. */
    val error: TnError? = null,
    /** Goes up with every new signed-in socket, so subscriptions know to subscribe again. */
    val generation: Int = 0,
)

/**
 * The live connection to one server: a single WebSocket, signed in, kept open while the app is in
 * the foreground ([start]) and closed in the background ([stop]). Dropped connections are retried
 * with backoff (1 s up to 1 min); errors only the user can fix stop the retries.
 */
class Connection(
    val server: Server,
    baseHttp: OkHttpClient,
    private val secrets: () -> ServerSecrets,
    private val scope: CoroutineScope,
    /**
     * Whether read-only mode is on for this server right now. Read on every call (the setting can
     * change while the connection stays open); true when in doubt.
     */
    private val readOnly: () -> Boolean,
    /** Called with the exact TrueNAS version after each sign-in, so it can be remembered. */
    private val onVersion: (String) -> Unit = {},
    /** False while the app lock is locked: nothing connects or is sent until it's unlocked. */
    private val allowed: () -> Boolean = { true },
    /** Whether the server refused the saved sign-in: then it isn't sent again by itself. */
    private val signIn: SignIns.SignIn,
) {
    /** Built on first use (a connect, off the main thread): setting up TLS for a pinned certificate is slow. */
    private val http by lazy { httpFor(baseHttp, server.host, server.certPin) }

    /**
     * The newest API version GET /api/versions listed, once this connection has signed in successfully.
     * While set, reconnects (every return to the app) skip that extra request and open the socket
     * straight away; any failure to open it clears this and runs the check again.
     */
    @Volatile
    private var probed: com.vknxworks.truectrl.data.api.TnVersion? = null

    private val _access = MutableStateFlow(Access())
    val access: StateFlow<Access> = _access.asStateFlow()

    private val _events = MutableSharedFlow<RpcEvent>(extraBufferCapacity = 256, onBufferOverflow = BufferOverflow.DROP_OLDEST)

    /** Subscription updates from whichever socket is open. */
    val events: SharedFlow<RpcEvent> = _events.asSharedFlow()

    @Volatile
    private var socket: RpcSocket? = null
    private var job: Job? = null

    /** Opens the connection (if it isn't already) and keeps it open. */
    @Synchronized
    fun start() {
        if (!allowed()) return
        if (job?.isActive == true) return
        job = scope.launch { run() }
    }

    /** Closes the connection; the last known [access] is kept, marked not connected. */
    @Synchronized
    fun stop() {
        job?.cancel()
        job = null
        socket?.close()
        socket = null
        _access.value = _access.value.copy(connected = false, loading = false)
    }

    /** Drops the current attempt and connects again right away (the Retry button). */
    fun restart() {
        stop()
        // Asked for by hand: check the address and read what this user may do from scratch.
        probed = null
        TnAuth.forgetMethods(server.id)
        start()
    }

    private suspend fun run() {
        var backoff = MIN_BACKOFF_MS
        while (true) {
            _access.value = _access.value.copy(loading = true, connected = false)
            try {
                val s = open()
                backoff = MIN_BACKOFF_MS
                val reason = s.closed.await()
                socket = null
                _access.value = _access.value.copy(connected = false, loading = false, error = reason)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val error = TnError.fromIo(e)
                _access.value = _access.value.copy(connected = false, loading = false, error = error)
                if (error.needsUser) return
            }
            delay(backoff)
            backoff = (backoff * 2).coerceAtMost(MAX_BACKOFF_MS)
        }
    }

    private fun isRefusal(e: Exception?) = e is TnError.BadApiKey || e is TnError.KeyExpired || e is TnError.BadPassword || e is TnError.Denied

    /** What the server said to the saved sign-in, as far as this connection heard it. */
    private fun refusal(): TnError = _access.value.error?.takeIf(::isRefusal)
        ?: if (server.auth == AuthMethod.API_KEY) TnError.BadApiKey(null) else TnError.BadPassword()

    /** Checks the server, opens the socket, signs in and reads what the user may do. */
    private suspend fun open(): RpcSocket {
        // TrueNAS revokes an API key that arrives over plain HTTP: refuse before anything is sent.
        if (server.isPlainHttp && server.auth == AuthMethod.API_KEY) throw TnError.ApiKeyOverHttp()
        if (signIn.isRefused) throw refusal()
        // Asked first: without a sign-in there is nothing to ask the server.
        val sec = secrets()
        if (sec.unreadable) throw TnError.LoginLost(sec.busy)
        val known = probed
        val newest = known ?: TnAuth.requireSupported(TnAuth.probe(http, server.url, allowHttp = server.httpAccepted))
        val s = RpcSocket(http, TnAuth.socketUrl(server.url, allowHttp = server.httpAccepted))
        try {
            try {
                s.open()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (known != null) {
                    // The check of the address was skipped and the socket didn't open. Unless the server
                    // simply can't be reached, run the check now: it names the reason (an older TrueNAS,
                    // not TrueNAS, a redirect to https) exactly as it did before the socket was tried.
                    probed = null
                    if (e !is TnError.Unreachable) TnAuth.requireSupported(TnAuth.probe(http, server.url, allowHttp = server.httpAccepted))
                }
                throw e
            }
            val result = when (server.auth) {
                AuthMethod.API_KEY -> {
                    // Sealed by the app lock: never a try with an empty key.
                    if (sec.apiKey.isEmpty()) throw TnError.NeedsSignIn()
                    signIn.send(::refusal, ::isRefusal) { TnAuth.loginApiKey(s, server.username, sec.apiKey) }
                }
                AuthMethod.PASSWORD -> {
                    if (server.usesOtp || sec.password.isEmpty()) throw TnError.NeedsSignIn()
                    signIn.send(::refusal, ::isRefusal) { TnAuth.loginPassword(s, server.username, sec.password) }
                }
            }
            if (result == LoginResult.OtpRequired) throw TnError.NeedsSignIn()
            val caps = TnAuth.capabilities(s, newest, cacheKey = server.id)
            val info = TnAuth.systemInfo(s)
            caps.version?.label?.let(onVersion)
            probed = newest
            socket = s
            scope.launch {
                // Forward this socket's subscription updates until it closes.
                val forward = launch { s.events.collect { _events.emit(it) } }
                s.closed.await()
                forward.cancel()
            }
            _access.value = Access(
                capabilities = caps, info = info, connected = true, loading = false, error = null,
                generation = _access.value.generation + 1,
            )
            return s
        } catch (e: Throwable) {
            s.close()
            throw e
        }
    }

    /**
     * Calls [method] on the open connection, waiting up to [waitMs] for it to connect first.
     * Throws a [TnError] when it isn't connected in time or TrueNAS returns an error.
     * In read-only mode, anything that isn't a known read ([ReadOnlyGate]) is refused with
     * [TnError.ReadOnly] before it's sent: this is the one place every server call goes through.
     */
    /**
     * Opens a separate WebSocket to [path] on this server (e.g. `/websocket/shell`), with the same
     * pinned certificate as the API connection and no read timeout.
     */
    fun openWebSocket(path: String, listener: okhttp3.WebSocketListener): okhttp3.WebSocket {
        val trimmed = server.url.trimEnd('/')
        val base = when {
            trimmed.startsWith("https://", ignoreCase = true) -> "wss://" + trimmed.substring("https://".length)
            // Plain HTTP only for an address the user accepted, like the API connection.
            trimmed.startsWith("http://", ignoreCase = true) && server.httpAccepted -> "ws://" + trimmed.substring("http://".length)
            else -> throw TnError.InsecureAddress()
        }
        val client = http.newBuilder().readTimeout(0, java.util.concurrent.TimeUnit.MILLISECONDS).build()
        return client.newWebSocket(okhttp3.Request.Builder().url(base + path).build(), listener)
    }

    /**
     * GETs [path] (the one-time address core.download returned, starting with "/") from this server,
     * with the same pinned certificate as the API connection and no read timeout (a download can be
     * slow to start). Blocking: call it off the main thread and close the response.
     */
    fun download(path: String): okhttp3.Response {
        if (!allowed()) throw TnError.Unreachable(null)
        val trimmed = server.url.trimEnd('/')
        val plain = trimmed.startsWith("http://", ignoreCase = true)
        // Plain HTTP only for an address the user accepted, like the API connection.
        if (!trimmed.startsWith("https://", ignoreCase = true) && !(plain && server.httpAccepted)) throw TnError.InsecureAddress()
        val client = http.newBuilder().readTimeout(0, java.util.concurrent.TimeUnit.MILLISECONDS).build()
        return client.newCall(okhttp3.Request.Builder().url(trimmed + path).build()).execute()
    }

    suspend fun call(method: String, params: List<JsonElement> = emptyList(), waitMs: Long = 15_000): JsonElement {
        if (readOnly() && !ReadOnlyGate.allows(method)) throw TnError.ReadOnly(method)
        // Locked: refused before anything is sent, so nothing left on screen can act on the server.
        if (!allowed()) throw TnError.Unreachable(null)
        val s = socket?.takeIf { it.isOpen } ?: run {
            start()
            try {
                withTimeout(waitMs) { access.first { it.connected || (it.error?.needsUser == true) } }
            } catch (e: TimeoutCancellationException) {
                throw TnError.Unreachable(e)
            }
            socket?.takeIf { it.isOpen } ?: throw (access.value.error ?: TnError.Unreachable(null))
        }
        return s.call(method, params)
    }

    /**
     * Live updates for [event] (e.g. `alert.list` or `reporting.realtime:{"interval":2}`) while the
     * flow is collected. Subscribes again after every reconnect and unsubscribes when collection
     * stops. Nothing is emitted while disconnected; an event this user may not see ends quietly.
     */
    fun subscribe(event: String): Flow<RpcEvent> {
        val shortName = event.substringBefore(':')
        return access.map { if (it.connected) it.generation else -1 }.distinctUntilChanged().flatMapLatest { generation ->
            if (generation < 0) {
                emptyFlow()
            } else {
                channelFlow {
                    // Listen first, so nothing sent right after subscribing is missed.
                    val forward = launch {
                        events.collect { e -> if (e.collection.substringBefore(':') == shortName) send(e) }
                    }
                    val id = runCatching { call("core.subscribe", listOf(JsonPrimitive(event))).str() }.getOrNull()
                    if (id == null) {
                        forward.cancel()
                        return@channelFlow
                    }
                    try {
                        awaitCancellation()
                    } finally {
                        withContext(NonCancellable) {
                            runCatching { socket?.takeIf { it.isOpen }?.call("core.unsubscribe", listOf(JsonPrimitive(id))) }
                        }
                    }
                }
            }
        }
    }

    private companion object {
        const val MIN_BACKOFF_MS = 1_000L
        const val MAX_BACKOFF_MS = 60_000L
    }
}
