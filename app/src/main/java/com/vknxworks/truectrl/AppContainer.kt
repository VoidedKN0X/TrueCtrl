package com.vknxworks.truectrl

import com.vknxworks.truectrl.data.api.SignIns
import android.content.Context
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.vknxworks.truectrl.data.notify.Notifier
import com.vknxworks.truectrl.data.notify.NotifySettingsRepository
import com.vknxworks.truectrl.data.notify.RefusedNotice
import com.vknxworks.truectrl.data.overview.OverviewRepository
import com.vknxworks.truectrl.data.server.ServerStore
import com.vknxworks.truectrl.data.protection.ProtectionRepository
import com.vknxworks.truectrl.data.sharing.SharingRepository
import com.vknxworks.truectrl.data.system.SystemRepository
import com.vknxworks.truectrl.data.storage.DatasetRepository
import com.vknxworks.truectrl.data.storage.StorageRepository
import com.vknxworks.truectrl.data.server.Sessions
import com.vknxworks.truectrl.data.settings.SettingsRepository
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import com.vknxworks.truectrl.data.crypto.DataKeyStore
import com.vknxworks.truectrl.data.crypto.KeystoreWrapper
import com.vknxworks.truectrl.data.crypto.SealedCache
import com.vknxworks.truectrl.data.lock.LockReset
import com.vknxworks.truectrl.data.lock.LockVault
import com.vknxworks.truectrl.ui.lock.AppLock
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import java.io.File
import java.util.concurrent.TimeUnit

/** Manual dependency container; one per process. Created on the main thread in [TrueCtrlApp]. */
class AppContainer(val context: Context) {
    /**
     * Work that outlives a screen (settings writes, push messages, connection upkeep). A failure in one
     * job (a storage or network error nobody expected) ends that job only, never the whole app.
     * Nothing is logged: errors can carry server addresses.
     */
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default + CoroutineExceptionHandler { _, _ -> })

    /** A change that can't be saved is said, never dropped without a word. */
    fun sayNotSaved() {
        android.os.Handler(android.os.Looper.getMainLooper()).post { android.widget.Toast.makeText(context, R.string.save_failed_storage, android.widget.Toast.LENGTH_LONG).show() }
    }

    /** False: [change] couldn't be saved, and that was said. */
    fun orSay(change: () -> Unit): Boolean = try {
        change()
        true
    } catch (e: com.vknxworks.truectrl.data.server.NotSavedException) {
        sayNotSaved()
        false
    }

    val settings = SettingsRepository(context, appScope, ::sayNotSaved)
    val notifySettings = NotifySettingsRepository(settings, appScope)

    /**
     * Shared HTTP client. Each server gets a copy with its own certificate pin (see httpFor), so a
     * pinned certificate is only ever accepted for the server it belongs to. Redirects are not
     * followed, so a sign-in can never be sent to another host. The WebSocket is pinged every 30 s
     * so a dead connection (Wi-Fi gone, TrueNAS rebooting) is noticed and reconnected.
     */
    val http: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .pingInterval(30, TimeUnit.SECONDS)
        .followRedirects(false)
        .followSslRedirects(false)
        .addInterceptor { chain ->
            chain.proceed(
                chain.request().newBuilder()
                    .header("User-Agent", "TrueCtrl/${BuildConfig.VERSION_NAME} (Android)")
                    .build(),
            )
        }
        .build()

    /** The app lock's PIN, fingerprint key and the key that seals the saved sign-ins while locked. */
    val vault = LockVault(context, "truectrl")

    /**
     * A small private settings file that can be read at once at start. It only remembers that the app
     * lock setting was last seen switched off, so the settings store doesn't have to be read (blocking
     * the main thread) before the first screen. Kept in step with the setting below.
     */
    private val startPrefs = context.getSharedPreferences("start", Context.MODE_PRIVATE)

    /**
     * Read once, synchronously, so the app never shows unlocked for a moment at start. With a PIN the
     * vault answers. Without one, the note in [startPrefs] answers when it says the lock is off;
     * when there's no such note (first start, or the lock may be on) the setting itself is read, as before.
     */
    val lockAtStart: Boolean = vault.enabled || (
        if (runCatching { startPrefs.getBoolean(KEY_LOCK_OFF, false) }.getOrDefault(false)) {
            false
        } else {
            runBlocking { runCatching { settings.shown.first().appLock }.getOrDefault(false) }
        }
    )

    val serverStore = ServerStore(context, vault).apply {
        sealPolicy = { vault.enabled && !notifySettings.settings.value.needsBackgroundSignIn }
    }
    private val refusals by lazy { context.getSharedPreferences(SignIns.PREFS, Context.MODE_PRIVATE) }
    val refusedNotice = RefusedNotice(
        refused = { refusals.getStringSet(SignIns.KEY, null).orEmpty() },
        told = { refusals.getStringSet(RefusedNotice.KEY, null).orEmpty() },
        keep = { refusals.edit().putStringSet(RefusedNotice.KEY, it).apply() },
        cancel = { Notifier.cancel(context, RefusedNotice.key(it)) },
    )
    val sessions = Sessions(
        serverStore, http, appScope, lockedAtStart = lockAtStart,
        signIns = SignIns(
            load = { refusals.getStringSet(SignIns.KEY, null).orEmpty() },
            save = {
                refusals.edit().putStringSet(SignIns.KEY, it).apply()
                refusedNotice.changed(it)
            },
        ),
    )

    /** The app lock is on, either with a PIN or still the old one waiting for a PIN. */
    val lockEnabled: Boolean get() = vault.enabled || settings.settings.value.appLock

    /** Turns the app lock on with [pin]. */
    suspend fun enableLock(pin: String) {
        // Unlocked first, so the lock screen doesn't flash up while the PIN is being saved.
        AppLock.markUnlocked()
        // The lock is about to be on: drop the "lock is off" note first, so a start never trusts an old one.
        withContext(Dispatchers.IO) { runCatching { startPrefs.edit().putBoolean(KEY_LOCK_OFF, false).commit() } }
        withContext(Dispatchers.Default) { vault.setUp(pin) }
        settings.update { it.copy(appLock = true) }
        // The PIN counts from here on; what fails now is done at the next unlock.
        if (notifySettings.real.value) withContext(Dispatchers.IO) { runCatching { serverStore.applySealing() } }
        else appScope.launch { runCatching { sealAsWanted() } }
        sessions.setLocked(false)
    }

    /** Whether background checks sign in while TrueCtrl is locked is in the settings: without those the sign-ins stay as they are. May wait for ever. */
    private suspend fun sealAsWanted() {
        notifySettings.real.first { it }
        serverStore.applySealing()
    }

    /**
     * The PIN chosen after resetting a lock whose key was lost. It takes the place of the old one in one step. Servers and
     * settings stay; API keys and passwords sealed with the lost lock can't be opened any more, and TrueCtrl asks for them again.
     */
    suspend fun resetLostLock(pin: String) {
        withContext(Dispatchers.Default) { vault.setUp(pin) }
        // Locked while the PIN was being saved: the new PIN counts, and it is asked for now.
        if (vault.isOpen) onUnlocked() else AppLock.lock()
    }

    /** Turns the app lock off (after the PIN was confirmed): sign-ins go back to Keystore-only encryption. Throws, still on, when they can't. */
    suspend fun disableLock() = withContext(Dispatchers.IO) {
        vault.turnOff({
            // Still on: sealed again at once. What can't be saved now either is done at the next unlock.
            withContext(kotlinx.coroutines.NonCancellable) {
                if (vault.enabled) {
                    settings.update { it.copy(appLock = true) }
                    if (notifySettings.real.value) runCatching { serverStore.applySealing() }
                }
            }
        }) {
            serverStore.applySealing(seal = false)
            if (!settings.update { it.copy(appLock = false) }) throw java.io.IOException("not saved")
        }
    }

    /**
     * "Forgot PIN?": the PIN can't be recovered, and skipping it would make the lock pointless, so everything the app
     * keeps in its own storage is erased with it (Android does that in one go and closes the app). Nothing outside
     * that storage is touched.
     * It is written down before anything goes and finished at the next start when it is cut off ([LockReset]).
     */
    fun resetLock() {
        appScope.launch { runReset() }
    }

    /** At the start, before anything is shown: finishes a reset that was cut off. */
    fun finishReset() {
        if (vault.unfinishedReset != null) appScope.launch { runReset() }
    }

    private suspend fun runReset() {
        // The push address stops working before it's forgotten here.
        vault.startReset(LockReset.ERASE)
        runCatching { com.vknxworks.truectrl.data.notify.Push.unregister(context) }
        val ok = LockReset.run(vault, LockReset.ERASE, eraseAll = { LockReset.eraseApp(context) }) { error("TrueCtrl erases everything") }
        if (!ok) LockReset.tellFailed(context)
    }

    /** Locked: wipe the key from memory and close the connection. */
    fun onLocked() {
        vault.close()
        sessions.setLocked(true)
    }

    fun onUnlocked() {
        AppLock.markUnlocked()
        // Background checks may have been turned on or off since the secrets were last sealed.
        appScope.launch { runCatching { sealAsWanted() } }
        sessions.setLocked(false)
    }

    /**
     * Encryption at rest for the offline copies (Overview, storage, datasets, protection, sharing) and the
     * background checks' notes. Its own data key in `data.key`, wrapped by its own Keystore key: nothing to
     * do with the app lock or with the key of the saved sign-ins. Nothing is read here; the Keystore is first
     * asked on a background thread, when a file is read or saved.
     */
    val sealedCache = SealedCache { DataKeyStore(context.filesDir, KeystoreWrapper(DATA_KEY_ALIAS)) }

    /** Seals the copies and notes saved before encryption (and those of servers that aren't open). Slow: off the main thread. */
    fun sealStoredFiles() {
        val dir = context.noBackupFilesDir
        sealedCache.sealAll(listOf(File(dir, "cache"), File(dir, "notify"), File(dir, "disk-health")))
    }

    val overview = OverviewRepository(context, sessions, appScope, sealedCache)
    val storage = StorageRepository(context, sessions, appScope, sealedCache)
    val datasets = DatasetRepository(context, sessions, appScope, sealedCache)
    val protection = ProtectionRepository(context, sessions, appScope, sealedCache)
    val sharing = SharingRepository(context, sessions, appScope, sealedCache)
    val system = SystemRepository(sessions)
    val admin = com.vknxworks.truectrl.data.system.AdminRepository(sessions)
    val catalog = com.vknxworks.truectrl.data.system.CatalogRepository(sessions)

    /** "Update all apps": runs in the app's scope, so it goes on when its screen is left. */
    val appUpdates = com.vknxworks.truectrl.data.system.AppUpdateRunner(appScope)

    init {
        AppLock.onLocked = { onLocked() }
        // Without the lock's seal nothing else moves the sign-ins to a new Keystore key, while the old one still works.
        if (!vault.enabled) appScope.launch(Dispatchers.IO) { runCatching { serverStore.applySealing(false) } }
        // One live connection while the app is on screen; background checks run in NotifyWorker.
        ProcessLifecycleOwner.get().lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onStart(owner: LifecycleOwner) {
                AppLock.onForeground(lockEnabled, settings.settings.value.lockTimeout.millis)
                sessions.setForeground(true)
            }

            override fun onStop(owner: LifecycleOwner) {
                sessions.setForeground(false)
                AppLock.onBackground(lockEnabled, settings.settings.value.lockTimeout.millis)
            }
        })
        // Keeps the note for the next start in step with the app lock setting (see [lockAtStart]).
        appScope.launch {
            settings.stored.map { it.appLock }.distinctUntilChanged().collect { on ->
                runCatching { startPrefs.edit().putBoolean(KEY_LOCK_OFF, !on).apply() }
            }
        }
        // Background checks sign in while the app is locked, so turning them on unseals the saved
        // sign-ins and turning them off seals them again (only possible while unlocked).
        appScope.launch {
            notifySettings.settings.map { it.needsBackgroundSignIn }.distinctUntilChanged().drop(1).collect {
                if (vault.isOpen) runCatching { sealAsWanted() }
            }
        }
    }

    private companion object {
        const val KEY_LOCK_OFF = "app_lock_off"
        const val DATA_KEY_ALIAS = "truectrl_data_at_rest"
    }
}

val Context.container: AppContainer
    get() = (applicationContext as TrueCtrlApp).container
