package com.vknxworks.truectrl.data.settings

import androidx.datastore.preferences.core.Preferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * The settings for the screen and the rest of the app: the careful ones until the saved ones are there. [SafePrefs.unreadable]
 * turns false a moment before [settings] has them, so whoever sends something waits for [real] and reads the settings after.
 */
class RealSettings<T>(safe: SafePrefs, scope: CoroutineScope, of: (Preferences) -> T) {
    private val _settings = MutableStateFlow(of(safe.cautious))
    val settings: StateFlow<T> = _settings.asStateFlow()

    private val _real = MutableStateFlow(false)

    /** [settings] has what is saved. */
    val real: StateFlow<Boolean> = _real.asStateFlow()

    init {
        scope.launch {
            safe.dataOrCautious.collect { p ->
                val saved = p !== safe.cautious
                if (!saved) _real.value = false
                _settings.value = of(p)
                if (saved) _real.value = true
            }
        }
    }
}
