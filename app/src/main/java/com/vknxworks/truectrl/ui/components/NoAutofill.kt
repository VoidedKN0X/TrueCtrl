package com.vknxworks.truectrl.ui.components

import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalView
import java.util.WeakHashMap

private val holds = WeakHashMap<View, Int>()
private val before = WeakHashMap<View, Int>()

/**
 * While shown (and [enabled]), the window is closed to autofill services: the secret typed here (an API key or token,
 * a passphrase, a password for something else) isn't a login of the user's, so no password manager may offer to
 * save it. Counted per window, so overlapping screens during a transition don't undo each other.
 */
@Composable
fun NoAutofill(enabled: Boolean = true) {
    val root = LocalView.current.rootView
    DisposableEffect(root, enabled) {
        if (!enabled) return@DisposableEffect onDispose { }
        if ((holds[root] ?: 0) == 0) before[root] = root.importantForAutofill
        holds[root] = (holds[root] ?: 0) + 1
        root.importantForAutofill = View.IMPORTANT_FOR_AUTOFILL_NO_EXCLUDE_DESCENDANTS
        onDispose {
            val left = (holds[root] ?: 1) - 1
            if (left > 0) {
                holds[root] = left
            } else {
                holds.remove(root)
                root.importantForAutofill = before.remove(root) ?: View.IMPORTANT_FOR_AUTOFILL_AUTO
            }
        }
    }
}
