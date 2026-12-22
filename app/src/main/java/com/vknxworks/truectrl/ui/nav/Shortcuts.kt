package com.vknxworks.truectrl.ui.nav

import android.content.Intent
import com.vknxworks.truectrl.MainActivity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * App shortcuts (long-press the icon) open TrueCtrl with one of these actions; [MainActivity] hands them
 * here and the main screen goes to the right page. They only open a page: the app lock asks first.
 */
object Shortcuts {
    const val ACTION_ALERTS = "com.vknxworks.truectrl.ALERTS"
    const val ACTION_STORAGE = "com.vknxworks.truectrl.STORAGE"
    const val ACTION_APPS = "com.vknxworks.truectrl.APPS"

    enum class Target { ALERTS, STORAGE, APPS }

    private val _pending = MutableStateFlow<Target?>(null)
    val pending: StateFlow<Target?> = _pending.asStateFlow()

    fun handle(intent: Intent?) {
        _pending.value = when (intent?.action) {
            ACTION_ALERTS -> Target.ALERTS
            ACTION_STORAGE -> Target.STORAGE
            ACTION_APPS -> Target.APPS
            else -> return
        }
    }

    fun consumed() {
        _pending.value = null
    }
}
