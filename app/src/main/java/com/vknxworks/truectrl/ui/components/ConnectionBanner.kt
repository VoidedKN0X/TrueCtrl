package com.vknxworks.truectrl.ui.components

import androidx.compose.material3.ButtonDefaults
import androidx.compose.foundation.BorderStroke
import com.vknxworks.truectrl.ui.theme.CtrlColors
import com.vknxworks.truectrl.ui.theme.CtrlShapes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vknxworks.truectrl.R
import com.vknxworks.truectrl.container
import com.vknxworks.truectrl.data.api.TnError
import com.vknxworks.truectrl.ui.nav.EditServerRoute
import com.vknxworks.truectrl.ui.nav.LocalNavigator
import com.vknxworks.truectrl.ui.theme.Gutter

/**
 * Shown on the tabs when the active server can't be used right now: unreachable, a changed
 * certificate, a rejected API key, or a session that needs signing in again. Offers the one action that fixes it.
 */
@Composable
fun ConnectionBanner(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val c = context.container
    val nav = LocalNavigator.current
    val active by c.sessions.active.collectAsStateWithLifecycle()
    val access by c.sessions.access.collectAsStateWithLifecycle()
    val server = active?.server ?: return
    if (access.connected) return
    val error = access.error ?: return

    val certificate = error is TnError.PinMismatch || error is TnError.UntrustedCertificate
    val needsSetup = certificate || error is TnError.NeedsSignIn || (error is TnError.LoginLost && !error.busy) || error is TnError.BadApiKey ||
        error is TnError.KeyExpired || error is TnError.BadPassword || error is TnError.Denied ||
        error is TnError.InsecureAddress || error is TnError.ApiKeyOverHttp || error is TnError.RedirectsToHttps
    Surface(
        shape = CtrlShapes.Card,
        color = MaterialTheme.colorScheme.errorContainer,
        border = BorderStroke(1.dp, CtrlColors.Error.copy(alpha = 0.45f)),
        modifier = modifier.fillMaxWidth().padding(horizontal = Gutter, vertical = 8.dp),
    ) {
        Column(Modifier.padding(start = 16.dp, end = 8.dp, top = 14.dp, bottom = 4.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Icon(Icons.Outlined.CloudOff, null, Modifier.size(22.dp), tint = MaterialTheme.colorScheme.onErrorContainer)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(stringResource(R.string.connection_problem), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onErrorContainer)
                    Text(
                        errorMessage(context, error, server.host),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                    )
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = androidx.compose.foundation.layout.Arrangement.End) {
                if (needsSetup) {
                    TextButton(onClick = { nav.navigate(EditServerRoute(server.id)) }, colors = ButtonDefaults.textButtonColors(contentColor = CtrlColors.Error)) {
                        Text(stringResource(if (certificate) R.string.check_again else R.string.sign_in_again))
                    }
                }
                // A server can refuse a good sign-in for a moment (locked out after wrong tries), so that can ask again too.
                val refused = error is TnError.BadApiKey || error is TnError.KeyExpired || error is TnError.BadPassword || error is TnError.Denied
                if (!needsSetup || refused) {
                    TextButton(onClick = c.sessions::reconnect, colors = ButtonDefaults.textButtonColors(contentColor = CtrlColors.Error)) { Text(stringResource(R.string.retry)) }
                }
            }
        }
    }
}
