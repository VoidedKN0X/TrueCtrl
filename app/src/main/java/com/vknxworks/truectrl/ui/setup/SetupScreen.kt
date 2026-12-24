package com.vknxworks.truectrl.ui.setup
import com.vknxworks.truectrl.ui.components.NoAutofill

import com.vknxworks.truectrl.ui.components.ShieldScreen
import com.vknxworks.truectrl.ui.components.ctrlSegmentColors
import com.vknxworks.truectrl.ui.components.ctrlSegmentShape
import com.vknxworks.truectrl.ui.components.CtrlTextField
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import com.vknxworks.truectrl.ui.components.CtrlDialog
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.vknxworks.truectrl.R
import com.vknxworks.truectrl.container
import com.vknxworks.truectrl.data.api.Capabilities
import com.vknxworks.truectrl.data.api.LoginResult
import com.vknxworks.truectrl.data.api.RpcSocket
import com.vknxworks.truectrl.data.overview.SystemInfo
import com.vknxworks.truectrl.data.api.TnAuth
import com.vknxworks.truectrl.data.api.TnError
import com.vknxworks.truectrl.data.api.TnVersion
import com.vknxworks.truectrl.data.api.httpFor
import com.vknxworks.truectrl.data.server.AuthMethod
import com.vknxworks.truectrl.data.server.Server
import com.vknxworks.truectrl.data.server.ServerAddress
import com.vknxworks.truectrl.data.server.ServerSecrets
import com.vknxworks.truectrl.ui.components.Group
import com.vknxworks.truectrl.ui.components.GroupSwitch
import com.vknxworks.truectrl.ui.components.PillButton
import com.vknxworks.truectrl.ui.components.ScreenTopBar
import com.vknxworks.truectrl.ui.components.SecureWindow
import com.vknxworks.truectrl.ui.components.errorMessage
import com.vknxworks.truectrl.ui.theme.Gutter
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import androidx.compose.runtime.LaunchedEffect
import okhttp3.HttpUrl

/** Everything learned from a successful connection, shown before the server is saved. */
private class Connected(
    val server: Server,
    val secrets: ServerSecrets,
    val capabilities: Capabilities,
    val info: SystemInfo?,
)

private class CertPrompt(val cert: CertInfo, val changed: Boolean)

/**
 * Adds a TrueNAS server, or changes the address or sign-in of an existing one ([editId]).
 *
 * 1. The address is checked with GET /api/versions, which needs no login: that shows whether it
 *    is a TrueNAS with the JSON-RPC API, which version, and whether its certificate is trusted. An
 *    untrusted certificate is shown by its SHA-256 fingerprint to confirm and pin (nothing has been
 *    sent to the server at that point).
 * 2. Then it opens the WebSocket and signs in with auth.login_ex: an API key, or a username and
 *    password (plus a one-time password when the account uses two-factor authentication).
 * 3. The version and the user's roles are read and shown, and the server is saved on Continue.
 */
@Composable
fun SetupScreen(editId: String? = null, onDone: () -> Unit, onCancel: (() -> Unit)?) {
    val context = LocalContext.current
    val c = context.container
    val scope = rememberCoroutineScope()
    val existing = remember(editId) { editId?.let { id -> c.sessions.servers.value.firstOrNull { it.id == id } } }
    // Only whether a key is saved; the key itself is decrypted when it's used, not kept in the screen's state.
    // Read off the main thread (a Keystore decrypt); false until then, so the key field simply shows as empty for a moment.
    var keptKey by remember(editId) { mutableStateOf(false) }
    LaunchedEffect(editId) {
        keptKey = existing?.auth == AuthMethod.API_KEY && editId != null &&
            withContext(Dispatchers.IO) { runCatching { c.serverStore.hasApiKey(editId) }.getOrDefault(false) }
    }

    var name by remember { mutableStateOf(existing?.name.orEmpty()) }
    var address by remember { mutableStateOf(existing?.url?.removePrefix("https://").orEmpty()) }
    var method by remember { mutableStateOf(existing?.auth ?: AuthMethod.API_KEY) }
    var username by remember { mutableStateOf(existing?.username.orEmpty()) }
    var apiKey by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showSecret by remember { mutableStateOf(false) }

    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var certPrompt by remember { mutableStateOf<CertPrompt?>(null) }
    var otpSocket by remember { mutableStateOf<RpcSocket?>(null) }
    var otpVersion by remember { mutableStateOf<TnVersion?>(null) }
    var otpError by remember { mutableStateOf<String?>(null) }
    var connected by remember { mutableStateOf<Connected?>(null) }
    var readOnly by remember { mutableStateOf(existing?.readOnly ?: false) }

    // The http:// address the user accepted the "Use an unencrypted connection?" warning for (per server).
    var httpAcceptedFor by remember { mutableStateOf(existing?.takeIf { it.httpAccepted && it.isPlainHttp }?.url) }
    var httpPrompt by remember { mutableStateOf(false) }

    // A certificate the user trusted in this session, or the one already pinned for this server.
    var pinnedHost by remember { mutableStateOf(existing?.host) }
    var pin by remember { mutableStateOf(existing?.certPin.orEmpty()) }

    // A socket left open for the one-time password step is closed when leaving the screen.
    DisposableEffect(Unit) { onDispose { otpSocket?.close() } }
    // API keys, passwords and one-time passwords are typed here: no screenshots, recordings or casting,
    // no floating windows over it.
    SecureWindow()
    // Not marked sensitive for accessibility: password managers fill these fields through it.
    ShieldScreen(sensitive = false)

    val resolved: HttpUrl? = ServerAddress.normalize(address)
    val plainHttp = resolved != null && !resolved.isHttps
    // TrueNAS revokes an API key that's used over plain HTTP, so an API key is never sent there.
    val keyOverHttp = plainHttp && method == AuthMethod.API_KEY
    val addressError = when {
        address.isBlank() -> null
        resolved == null -> stringResource(R.string.address_invalid)
        keyOverHttp -> stringResource(R.string.address_http_api_key)
        else -> null
    }
    val canConnect = !busy && resolved != null && !keyOverHttp && username.isNotBlank() && when (method) {
        AuthMethod.API_KEY -> apiKey.isNotBlank() || keptKey
        AuthMethod.PASSWORD -> password.isNotEmpty()
    }

    fun pinFor(url: HttpUrl): String = if (pinnedHost.equals(url.host, ignoreCase = true)) pin else ""

    /** The API key to sign in with: the one typed, or the saved one when the field was left empty. Throws when that can't be opened now. */
    suspend fun keyToUse(): String {
        val typed = apiKey.trim()
        if (typed.isNotEmpty()) return typed
        if (!keptKey || editId == null) return ""
        val saved = withContext(Dispatchers.IO) { c.serverStore.secrets(editId, wait = true) }
        // An empty key would be sent, and then saved over the one that can't be opened.
        if (saved.unreadable) throw TnError.LoginLost(saved.busy)
        return saved.apiKey.ifEmpty { throw TnError.NeedsSignIn() }
    }

    /** Reads roles, version and system info on the signed-in [socket], then shows the result. */
    suspend fun finish(socket: RpcSocket, url: HttpUrl, newest: TnVersion, usesOtp: Boolean) {
        try {
            val caps = TnAuth.capabilities(socket, newest)
            val info = TnAuth.systemInfo(socket)
            val draft = Server(
                id = existing?.id.orEmpty(),
                name = name.trim().ifBlank { info?.hostname?.takeIf { it.isNotBlank() } ?: url.host },
                url = ServerAddress.base(url),
                auth = method,
                username = username.trim(),
                // There's no certificate on plain HTTP; it's only reached here once the warning was accepted.
                certPin = if (url.isHttps) pinFor(url) else "",
                httpAccepted = !url.isHttps,
                usesOtp = usesOtp,
                tnVersion = caps.version?.label.orEmpty(),
            )
            // The password is only kept when it can sign in again on its own (no one-time password).
            val secrets = when (method) {
                AuthMethod.API_KEY -> ServerSecrets(apiKey = keyToUse())
                AuthMethod.PASSWORD -> ServerSecrets(password = if (usesOtp) "" else password)
            }
            // Keep the user's read-only choice when editing; a user that can't change anything starts read-only.
            readOnly = existing?.readOnly ?: caps.isReadOnly
            connected = Connected(draft, secrets, caps, info)
        } finally {
            socket.close()
        }
    }

    fun connect() {
        val url = resolved ?: return
        val base = ServerAddress.base(url)
        val httpOk = !url.isHttps && httpAcceptedFor == base
        // Never an API key over HTTP (TrueNAS would revoke it), and nothing at all to an http:// address
        // until the user has accepted the warning for it.
        if (!url.isHttps && method == AuthMethod.API_KEY) {
            error = context.getString(R.string.error_api_key_over_http, url.host)
            return
        }
        if (!url.isHttps && !httpOk) {
            // Plain HTTP only to a NAS on your own network (home, VPN), never across the internet: asked about
            // only when the address is a private one.
            busy = true
            error = null
            scope.launch {
                val private = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { com.vknxworks.truectrl.data.server.PrivateHosts.isPrivateHost(url.host) }
                busy = false
                if (private) httpPrompt = true else error = context.getString(R.string.http_public_refused, url.host)
            }
            return
        }
        busy = true
        error = null
        scope.launch {
            val http = httpFor(c.http, url.host, pinFor(url))
            // 1. Reachable, a supported TrueNAS, and a trusted certificate? Nothing secret is sent yet.
            val newest = try {
                TnAuth.requireSupported(TnAuth.probe(http, base, allowHttp = httpOk))
            } catch (e: TnError.UntrustedCertificate) {
                askToTrust(context, url, changed = false, onCert = { certPrompt = it }, onFail = { error = it })
                busy = false
                return@launch
            } catch (e: TnError.PinMismatch) {
                askToTrust(context, url, changed = true, onCert = { certPrompt = it }, onFail = { error = it })
                busy = false
                return@launch
            } catch (e: Exception) {
                error = errorMessage(context, e, url.host)
                busy = false
                return@launch
            }
            // 2. Open the WebSocket and sign in.
            val socket = RpcSocket(http, TnAuth.socketUrl(base, allowHttp = httpOk))
            try {
                socket.open()
                val result = when (method) {
                    AuthMethod.API_KEY -> TnAuth.loginApiKey(socket, username.trim(), keyToUse())
                    AuthMethod.PASSWORD -> TnAuth.loginPassword(socket, username.trim(), password)
                }
                if (result == LoginResult.OtpRequired) {
                    otpError = null
                    otpVersion = newest
                    otpSocket = socket
                    busy = false
                    return@launch
                }
                // 3. What may this user do?
                finish(socket, url, newest, usesOtp = false)
            } catch (e: Exception) {
                socket.close()
                error = errorMessage(context, e, url.host)
            }
            busy = false
        }
    }

    fun answerOtp(code: String) {
        val url = resolved ?: return
        val socket = otpSocket ?: return
        val newest = otpVersion ?: return
        busy = true
        scope.launch {
            try {
                when (TnAuth.continueOtp(socket, code)) {
                    LoginResult.Success -> {
                        otpSocket = null
                        finish(socket, url, newest, usesOtp = true)
                    }
                    LoginResult.OtpRequired -> otpError = context.getString(R.string.error_bad_otp)
                }
            } catch (e: TnError.BadOtp) {
                otpError = context.getString(R.string.error_bad_otp)
            } catch (e: Exception) {
                otpSocket = null
                socket.close()
                error = errorMessage(context, e, url.host)
            }
            busy = false
        }
    }

    fun cancelOtp() {
        otpSocket?.close()
        otpSocket = null
        busy = false
    }

    fun save() {
        val result = connected ?: return
        if (runCatching { c.sessions.add(result.server.copy(readOnly = readOnly), result.secrets) }.isFailure) {
            connected = null
            error = context.getString(R.string.setup_not_saved)
            return
        }
        onDone()
    }

    val result = connected
    Column(Modifier.fillMaxSize()) {
        if (onCancel != null) {
            ScreenTopBar(stringResource(if (editId != null) R.string.edit_server_title else R.string.add_server))
        } else {
            Spacer(Modifier.statusBarsPadding())
        }
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
        ) {
            if (result == null) {
                if (onCancel == null) {
                    Column(Modifier.padding(horizontal = Gutter, vertical = 16.dp)) {
                        Icon(Icons.Outlined.Storage, null, Modifier.size(48.dp), tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(16.dp))
                        Text(stringResource(R.string.setup_title), style = MaterialTheme.typography.headlineMedium)
                        Spacer(Modifier.height(8.dp))
                        // An empty list because the saved one can't be read is not the same as no servers.
                        if (c.serverStore.damaged) {
                            Text(stringResource(R.string.servers_damaged), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                            Spacer(Modifier.height(8.dp))
                        }
                        Text(stringResource(R.string.setup_intro), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Column(Modifier.padding(horizontal = Gutter), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    CtrlTextField(
                        value = address,
                        onValueChange = { address = it.trim() },
                        label = { Text(stringResource(R.string.field_address)) },
                        placeholder = { Text(stringResource(R.string.field_address_hint)) },
                        singleLine = true,
                        isError = addressError != null,
                        supportingText = {
                            when {
                                addressError != null -> Text(addressError)
                                resolved != null && plainHttp -> Text(
                                    stringResource(R.string.address_resolves, ServerAddress.base(resolved)) + "\n" +
                                        stringResource(R.string.address_http_warning),
                                )
                                resolved != null -> Text(stringResource(R.string.address_resolves, ServerAddress.base(resolved)))
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Next),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    CtrlTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text(stringResource(R.string.field_name)) },
                        placeholder = { Text(stringResource(R.string.field_name_hint)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Text(stringResource(R.string.auth_method), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                        listOf(AuthMethod.API_KEY to R.string.auth_api_key, AuthMethod.PASSWORD to R.string.auth_password).forEachIndexed { i, (m, label) ->
                            SegmentedButton(
                                selected = method == m,
                                onClick = { method = m; error = null },
                                shape = ctrlSegmentShape(i, 2), colors = ctrlSegmentColors(),
                            ) { Text(stringResource(label)) }
                        }
                    }
                    Text(
                        stringResource(if (method == AuthMethod.API_KEY) R.string.auth_api_key_note else R.string.auth_password_note),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    val secretToggle: @Composable () -> Unit = {
                        IconButton(onClick = { showSecret = !showSecret }) {
                            Icon(
                                if (showSecret) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                stringResource(if (showSecret) R.string.hide_secret else R.string.show_secret),
                            )
                        }
                    }
                    NoAutofill(enabled = method == AuthMethod.API_KEY) // An API key isn't a login to save in a password manager.
                    val secretTransform = if (showSecret) VisualTransformation.None else PasswordVisualTransformation()

                    CtrlTextField(
                        value = username,
                        onValueChange = { username = it.trim() },
                        label = { Text(stringResource(R.string.field_username)) },
                        placeholder = { Text(stringResource(R.string.field_username_hint)) },
                        supportingText = when {
                            // The built-in administrators work, but give the phone every right on the NAS: say so here.
                            username.lowercase() in setOf("root", "admin", "truenas_admin") -> {
                                { Text(stringResource(R.string.field_username_admin_note)) }
                            }
                            method == AuthMethod.API_KEY -> {
                                { Text(stringResource(R.string.field_username_key_note)) }
                            }
                            else -> null
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii, imeAction = ImeAction.Next, autoCorrectEnabled = false),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    when (method) {
                        AuthMethod.API_KEY -> CtrlTextField(
                            value = apiKey,
                            onValueChange = { apiKey = it },
                            label = { Text(stringResource(R.string.field_api_key)) },
                            placeholder = if (keptKey) {
                                { Text("••••••••") }
                            } else {
                                null
                            },
                            singleLine = true,
                            visualTransformation = secretTransform,
                            trailingIcon = secretToggle,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done, autoCorrectEnabled = false),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        AuthMethod.PASSWORD -> CtrlTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text(stringResource(R.string.field_password)) },
                            singleLine = true,
                            visualTransformation = secretTransform,
                            trailingIcon = secretToggle,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done, autoCorrectEnabled = false),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    error?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                    }
                    Spacer(Modifier.height(4.dp))
                    PillButton(
                        text = stringResource(if (busy) R.string.connecting else R.string.connect),
                        onClick = ::connect,
                        enabled = canConnect,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (busy) CircularProgressIndicator(Modifier.padding(top = 8.dp).size(24.dp), strokeWidth = 2.dp)
                }
            } else {
                ConnectedSummary(result, readOnly, onReadOnly = { readOnly = it })
                PillButton(
                    text = stringResource(if (editId != null) R.string.save_changes else R.string.continue_label),
                    onClick = ::save,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = Gutter, vertical = 12.dp),
                )
            }
        }
    }

    certPrompt?.let { prompt ->
        CertTrustDialog(
            cert = prompt.cert,
            changed = prompt.changed,
            onTrust = {
                certPrompt = null
                pinnedHost = prompt.cert.host
                pin = prompt.cert.fingerprint
                connect()
            },
            onCancel = { certPrompt = null },
        )
    }
    if (httpPrompt) {
        val target = resolved
        CtrlDialog(
            onDismissRequest = { httpPrompt = false },
            title = { Text(stringResource(R.string.http_title)) },
            text = { Text(stringResource(R.string.http_body, target?.let { ServerAddress.base(it) }.orEmpty())) },
            confirmButton = {
                TextButton(onClick = {
                    httpPrompt = false
                    if (target != null && !target.isHttps) {
                        httpAcceptedFor = ServerAddress.base(target)
                        connect()
                    }
                }) { Text(stringResource(R.string.http_confirm)) }
            },
            dismissButton = { TextButton(onClick = { httpPrompt = false }) { Text(stringResource(R.string.cancel)) } },
        )
    }
    if (otpSocket != null) {
        OtpDialog(
            error = otpError,
            busy = busy,
            onSubmit = ::answerOtp,
            onCancel = ::cancelOtp,
        )
    }
}

/** Reads the certificate the server presents and asks the user to confirm it. */
private suspend fun askToTrust(
    context: android.content.Context,
    url: HttpUrl,
    changed: Boolean,
    onCert: (CertPrompt) -> Unit,
    onFail: (String) -> Unit,
) {
    try {
        onCert(CertPrompt(fetchCertInfo(url), changed))
    } catch (e: kotlinx.coroutines.CancellationException) {
        throw e
    } catch (e: Exception) {
        // A plain connection problem reads like the connection test; anything else means the certificate itself
        // couldn't be read. Never the exception's own (English, technical) text.
        val unreachable = e is java.io.IOException && e !is javax.net.ssl.SSLException
        onFail(context.getString(if (unreachable) R.string.error_unreachable else R.string.error_cert_unreadable, url.host))
    }
}

@Composable
private fun ConnectedSummary(result: Connected, readOnly: Boolean, onReadOnly: (Boolean) -> Unit) {
    val server = result.server
    Column(Modifier.padding(horizontal = Gutter, vertical = 16.dp)) {
        Icon(Icons.Outlined.Storage, null, Modifier.size(48.dp), tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(16.dp))
        Text(stringResource(R.string.connected_to, server.name), style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(4.dp))
        Text(
            listOf(
                stringResource(R.string.tn_version, server.tnVersion.ifBlank { "?" }),
                stringResource(R.string.signed_in_as, server.username),
            ).joinToString("  ·  "),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
    Group(footer = if (result.capabilities.isReadOnly && readOnly) stringResource(R.string.read_only_suggest) else null) {
        GroupSwitch(
            stringResource(R.string.read_only_mode),
            stringResource(R.string.read_only_mode_subtitle),
            checked = readOnly,
            onChange = onReadOnly,
        )
    }
    AccessSummary(result.capabilities)
}
