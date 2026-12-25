package com.vknxworks.truectrl.data.settings

import kotlinx.coroutines.flow.first
import androidx.datastore.preferences.core.MutablePreferences
import java.io.IOException
import java.io.File
import android.content.Context
import androidx.annotation.StringRes
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.vknxworks.truectrl.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/** App-wide preferences (not per server). Only for [SettingsRepository.safe]: nothing else reads or writes it. */
private val Context.appDataStore: DataStore<Preferences> by preferencesDataStore(name = "truectrl")

enum class ThemeChoice(@StringRes val label: Int) {
    SYSTEM(R.string.theme_system),
    DARK(R.string.theme_dark),
    LIGHT(R.string.theme_light),
    BLACK(R.string.theme_black),
}

/** When the app lock asks again after you leave the app. */
enum class LockTimeout(@StringRes val label: Int, val millis: Long) {
    IMMEDIATELY(R.string.lock_again_immediately, 0L),
    MINUTE_1(R.string.lock_again_1m, 60_000L),
    MINUTES_5(R.string.lock_again_5m, 5 * 60_000L),
    MINUTES_15(R.string.lock_again_15m, 15 * 60_000L),
    HOUR_1(R.string.lock_again_1h, 60 * 60_000L),
    RESTART(R.string.lock_again_restart, -1L),
}

data class AppSettings(
    val theme: ThemeChoice = ThemeChoice.SYSTEM,
    val dynamicColor: Boolean = false,
    /** Pool usage (percent) from which a pool is flagged in the attention list. */
    val poolWarnPercent: Int = 80,
    /** A replication, cloud sync or rsync task whose last success is older than this is flagged. */
    val backupMaxAgeDays: Int = 7,
    /** The app lock is on (the PIN itself lives in LockVault). */
    val appLock: Boolean = false,
    val lockTimeout: LockTimeout = LockTimeout.IMMEDIATELY,
    /** "Hide in screenshots": FLAG_SECURE on every window (also blanks the recent-apps preview). */
    val hideScreenshots: Boolean = false,
    /** "Hide in recent apps": the recent-apps view shows a blank card. Screenshots still work. */
    val hideRecents: Boolean = false,
)

/** [onNotSaved]: a change couldn't be saved, usually because the phone's storage is full. */
class SettingsRepository(context: Context, scope: CoroutineScope, private val onNotSaved: () -> Unit) {
    private object K {
        val theme = stringPreferencesKey("theme")
        val dynamic = booleanPreferencesKey("dynamic_color")
        val poolWarn = intPreferencesKey("pool_warn_percent")
        val backupAge = intPreferencesKey("backup_max_age_days")
        val appLock = booleanPreferencesKey("app_lock")
        val lockTimeout = stringPreferencesKey("lock_timeout")
        val hideScreenshots = booleanPreferencesKey("hide_screenshots")
        val hideRecents = booleanPreferencesKey("hide_recents")
        /** 0.10.4's single "Hide in screenshots and recent apps": turned on, it turns both switches on. */
        val legacyHideContent = booleanPreferencesKey("hide_content")
    }

    /**
     * The settings, those of the notifications too. While they can't be read, the defaults count with everything that hides
     * something on. Nothing runs in the background then, and what is scheduled stays.
     */
    val safe = SafePrefs(context.appDataStore, File(context.filesDir, "datastore/truectrl.preferences_pb")) {
        it[K.hideScreenshots] = true
        it[K.hideRecents] = true
    }

    private val now = RealSettings(safe, scope) { it.toSettings() }
    val settings: StateFlow<AppSettings> = now.settings

    /** The stored settings as they're read and changed, without [settings]' placeholder at start-up. Waits while they can't be read. */
    val stored: Flow<AppSettings> = safe.data.map { it.toSettings() }

    /** The same for the screen: the careful ones while they can't be read. */
    val shown: Flow<AppSettings> = safe.dataOrCautious.map { it.toSettings() }

    /** Saves a change to the settings. False: it couldn't be saved, everything stays as it was, and the user was told. */
    internal suspend fun save(change: (MutablePreferences) -> Unit): Boolean = try {
        safe.edit { change(it) }
        true
    } catch (e: SettingsUnreadableException) {
        // The notice shows again by itself.
        false
    } catch (e: IOException) {
        onNotSaved()
        false
    }

    init {
        // Versions before 0.9.2 stored the choice for the old opt-in stats under keys starting with
        // "usage_". Nothing uses them any more, so they're deleted from the phone.
        scope.launch {
            runCatching {
                if (safe.data.first().asMap().keys.any { it.name.startsWith("usage_") }) safe.edit { p ->
                    p.asMap().keys.filter { it.name.startsWith("usage_") }.forEach { p.remove(it) }
                }
            }
        }
    }

    private fun Preferences.toSettings() = AppSettings(
        theme = enumOr(this[K.theme], ThemeChoice.SYSTEM),
        dynamicColor = this[K.dynamic] ?: false,
        poolWarnPercent = (this[K.poolWarn] ?: 80).coerceIn(50, 99),
        backupMaxAgeDays = (this[K.backupAge] ?: 7).coerceIn(1, 90),
        appLock = this[K.appLock] ?: false,
        lockTimeout = enumOr(this[K.lockTimeout], LockTimeout.IMMEDIATELY),
        hideScreenshots = this[K.hideScreenshots] ?: this[K.legacyHideContent] ?: false,
        hideRecents = this[K.hideRecents] ?: this[K.legacyHideContent] ?: false,
    )

    /** See [save]. */
    suspend fun update(transform: (AppSettings) -> AppSettings): Boolean {
        return save { p ->
            val s = transform(p.toSettings())
            p[K.theme] = s.theme.name
            p[K.dynamic] = s.dynamicColor
            p[K.poolWarn] = s.poolWarnPercent
            p[K.backupAge] = s.backupMaxAgeDays
            p[K.appLock] = s.appLock
            p[K.lockTimeout] = s.lockTimeout.name
            p[K.hideScreenshots] = s.hideScreenshots
            p[K.hideRecents] = s.hideRecents
            p.remove(K.legacyHideContent)
        }
    }

    private inline fun <reified E : Enum<E>> enumOr(name: String?, default: E): E =
        name?.let { n -> enumValues<E>().firstOrNull { it.name == n } } ?: default
}
