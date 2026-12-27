package com.vknxworks.truectrl

import com.vknxworks.truectrl.ui.components.SettingsNotice
import com.vknxworks.truectrl.ui.components.OverlayShield
import android.graphics.Color
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.vknxworks.truectrl.ui.lock.AppLockOverlay
import com.vknxworks.truectrl.ui.lock.lockCovering
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vknxworks.truectrl.ui.nav.AppRoot
import com.vknxworks.truectrl.ui.nav.Shortcuts
import com.vknxworks.truectrl.ui.theme.TrueCtrlTheme
import androidx.compose.runtime.CompositionLocalProvider
import com.vknxworks.truectrl.ui.components.LocalUnderLock
import com.vknxworks.truectrl.ui.components.ScreenPrivacy
import com.vknxworks.truectrl.ui.components.WindowPrivacy

/**
 * Whether this process has shown the app before. Opened from the recent apps after Android ended it, the app comes back
 * with its saved state: that is opening it too, turning the phone isn't.
 */
private var openedBefore = false

class MainActivity : ComponentActivity() {
    private val handledIntents = HandledIntents()

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        handledIntents.save(outState)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handledIntents.taken(intent)
        Shortcuts.handle(intent)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // The app was opened: a sign-in the server refused may be sent once more.
        if (savedInstanceState == null || !openedBefore) container.sessions.newStart()
        openedBefore = true
        // An app shortcut; not again when the activity is recreated.
        if (handledIntents.shouldTake(savedInstanceState, intent)) {
            handledIntents.taken(intent)
            Shortcuts.handle(intent)
        }
        // Debug builds only (QA on a phone with a password manager): no autofill pop-ups over the test's fields.
        // Release builds keep the normal autofill behaviour.
        if (BuildConfig.DEBUG) window.decorView.importantForAutofill = android.view.View.IMPORTANT_FOR_AUTOFILL_NO_EXCLUDE_DESCENDANTS
        // Bars follow the phone's dark / light setting; icons switch with it, the bar colour is the background.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        val c = container
        setContent {
            val settings by c.settings.settings.collectAsStateWithLifecycle()
            // uiMode changes don't recreate the activity (see the manifest), so update the bars here.
            val dark = isSystemInDarkTheme()
            DisposableEffect(dark) {
                val style = if (dark) SystemBarStyle.dark(Color.TRANSPARENT) else SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
                onDispose { }
            }
            val stored by c.settings.shown.collectAsState(initial = null)
            // Until the settings are read, trust the synchronous read made at start-up.
            val lockSetting = stored?.appLock ?: c.lockAtStart
            val covered = lockCovering(lockSetting, c.vault)
            // "Hide in screenshots" and "Hide in recent apps" (both off by default). FLAG_SECURE is always on
            // for the lock and PIN screens and the screens where secrets are typed (see SecureWindow), and
            // with the app lock on Recents always shows a blank card (a preview would skip the PIN).
            val secure = settings.hideScreenshots || covered || ScreenPrivacy.forced > 0
            WindowPrivacy(this, secure, hideRecents = settings.hideRecents || lockSetting || c.vault.enabled)
            // No other app's floating window over the lock, PIN, key and confirm screens.
            OverlayShield(this, covered || ScreenPrivacy.shielded > 0)
            TrueCtrlTheme(dark) {
                Box(Modifier.fillMaxSize()) {
                    // The app stays underneath (so nothing you typed is lost), hidden from TalkBack too.
                    // Dialogs, sheets and the shell under the lock stay hidden (they'd be drawn above it otherwise).
                    Box(if (covered) Modifier.fillMaxSize().clearAndSetSemantics { } else Modifier.fillMaxSize()) {
                        CompositionLocalProvider(LocalUnderLock provides covered) {
                            AppRoot()
                            // Only while the app is unlocked. What can't be read of the servers comes first: opening again settles both.
                            if (!covered) {
                                if (c.serverStore.unreadable) SettingsNotice({}, c.serverStore::tryAgain) { c.serverStore.startOver() }
                                else SettingsNotice(c.settings.safe)
                            }
                        }
                    }
                    AppLockOverlay(lockSetting)
                }
            }
        }
    }
}
