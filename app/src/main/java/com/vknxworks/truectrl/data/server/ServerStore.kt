package com.vknxworks.truectrl.data.server

import android.content.Context
import android.content.SharedPreferences
import com.vknxworks.truectrl.data.lock.LockVault
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

/** The [ServerStore] on the phone. */
fun ServerStore(context: Context, vault: LockVault) = ServerStore(
    context.getSharedPreferences("servers", Context.MODE_PRIVATE),
    KeystoreCrypto,
    object : Sealer {
        override val isOpen get() = vault.isOpen
        override fun isSealed(plain: String) = LockVault.isSealed(plain)
        override fun seal(plain: String) = vault.seal(plain)
        override fun open(sealed: String) = vault.open(sealed)
    },
    { vault.enabled },
)

/**
 * Saved servers and the active one. Server settings are plain JSON; API keys and passwords are encrypted with an
 * AES-GCM key that lives in the Android Keystore and never leaves it ([KeystoreCrypto]). With the app lock on, every one is also sealed with the lock's vault key, so
 * it can't be read while TrueCtrl is locked. Nothing here is backed up or moved to another phone (see
 * data_extraction_rules).
 */
class ServerStore(
    private val sp: SharedPreferences,
    box: SecretBox,
    private val lock: Sealer,
    /**
     * Whether they are sealed with the app lock (AppContainer sets it): with the lock on, unless
     * background checks are on, because those have to sign in while TrueCtrl is locked.
     */
    var sealPolicy: () -> Boolean,
) {
    private val texts = SavedTexts(box, lock)

    // Before the list below is read: that sets it.
    private var damagedList = false
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private val listSerializer = ListSerializer(Server.serializer())

    private val _servers = MutableStateFlow(load())
    val servers: StateFlow<List<Server>> = _servers.asStateFlow()

    private val _activeId = MutableStateFlow(
        sp.getString(KEY_ACTIVE, null)?.takeIf { id -> _servers.value.any { it.id == id } } ?: _servers.value.firstOrNull()?.id,
    )
    val activeId: StateFlow<String?> = _activeId.asStateFlow()

    /** There is a saved list of servers, but it can't be read. It is put aside, never written over. */
    val damaged: Boolean get() = damagedList

    private fun load(): List<Server> = try {
        sp.getString(KEY_SERVERS, null)?.let { json.decodeFromString(listSerializer, it) } ?: emptyList()
    } catch (_: Exception) {
        damagedList = true
        emptyList()
    }

    /** The first new list after one that couldn't be read: the old text stays, under another name. */
    private fun SharedPreferences.Editor.keepDamaged() = apply {
        if (damagedList) sp.getString(KEY_SERVERS, null)?.let { putString(KEY_SERVERS + "_unreadable_" + System.currentTimeMillis(), it) }
        damagedList = false
    }

    @Synchronized
    fun save(server: Server) {
        val old = _servers.value
        val list = if (old.any { it.id == server.id }) old.map { if (it.id == server.id) server else it } else old + server
        sp.edit().keepDamaged().putString(KEY_SERVERS, json.encodeToString(listSerializer, list)).apply()
        _servers.value = list
    }

    @Synchronized
    fun update(id: String, transform: (Server) -> Server) {
        val current = _servers.value.firstOrNull { it.id == id } ?: return
        save(transform(current))
    }

    @Synchronized
    fun remove(id: String) {
        val list = _servers.value.filterNot { it.id == id }
        sp.edit()
            .putString(KEY_SERVERS, json.encodeToString(listSerializer, list))
            .remove(secretKey(id, "api_key")).remove(secretKey(id, "password"))
            .apply()
        _servers.value = list
        if (_activeId.value == id) setActive(list.firstOrNull()?.id)
    }

    fun setActive(id: String?) {
        sp.edit().putString(KEY_ACTIVE, id).apply()
        _activeId.value = id
    }

    /** Both are empty while they're sealed and TrueCtrl is locked. [wait]: when one can't be opened, once more a moment later; off the main thread. */
    fun secrets(id: String, wait: Boolean = false): ServerSecrets {
        val both = listOf("api_key", "password").map { texts.read(sp.getString(secretKey(id, it), null), wait) }
        val lost = both.filterIsInstance<Secret.Unreadable>()
        if (lost.isNotEmpty()) return ServerSecrets(unreadable = true, busy = lost.any { it.busy })
        val (key, password) = both.map { (it as? Secret.Text)?.value.orEmpty() }
        return ServerSecrets(apiKey = key, password = password)
    }

    /** Whether a usable API key is saved for [id], without handing the key itself to the caller. */
    fun hasApiKey(id: String): Boolean = secrets(id, wait = true).apiKey.isNotBlank()

    /** Throws when they can't be saved (the secure storage failed, or TrueCtrl is locked); what was saved before stays then. */
    @Synchronized
    fun saveSecrets(id: String, s: ServerSecrets) {
        val seal = sealPolicy()
        val edit = sp.edit()
            .putString(secretKey(id, "api_key"), texts.write(s.apiKey, seal))
            .putString(secretKey(id, "password"), texts.write(s.password, seal))
        check(edit.commit()) { "not saved" }
    }

    /**
     * The access token for posting disk-health warnings to the user's ntfy server: encrypted like the
     * sign-ins (and sealed with them while the app lock asks for it), never stored in plain text.
     */
    fun ntfyToken(): Secret = texts.read(sp.getString(KEY_NTFY_TOKEN, null), wait = true)

    /** Throws when it can't be saved; what was saved before stays then. */
    @Synchronized
    fun saveNtfyToken(token: String) {
        val value = texts.write(token.trim(), sealPolicy())
        check(sp.edit().apply { if (value == null) remove(KEY_NTFY_TOKEN) else putString(KEY_NTFY_TOKEN, value) }.commit()) { "not saved" }
    }

    /**
     * Seals or unseals every saved API key, password and token to match [seal] (the app lock was turned on or off), with a new Keystore key
     * for those that have one from an earlier version. All or nothing: throws when one can't be written the other way
     * now. What can't be opened any more stays as it is.
     */
    @Synchronized
    fun applySealing(seal: Boolean = sealPolicy()) {
        val edit = sp.edit()
        var changed = false
        for ((key, value) in sp.all) {
            if (!key.startsWith("secret_") || value !is String) continue
            val now = texts.again(value, seal)
            if (now != value) { edit.putString(key, now); changed = true }
        }
        if (changed) check(edit.commit()) { "not saved" }
    }

    /** Deletes every saved server and secret ("Forgot PIN?"). */
    @Synchronized
    fun removeAll() {
        sp.edit().clear().commit()
        _servers.value = emptyList()
        _activeId.value = null
    }

    private fun secretKey(id: String, what: String) = "secret_${id}_$what"

    private companion object {
        const val KEY_SERVERS = "servers"
        const val KEY_ACTIVE = "active"

        /** Starts with "secret_", so [applySealing] seals and unseals it with the sign-ins. */
        const val KEY_NTFY_TOKEN = "secret_ntfy_token"
    }
}
