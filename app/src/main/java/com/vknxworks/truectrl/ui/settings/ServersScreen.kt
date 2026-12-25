package com.vknxworks.truectrl.ui.settings

import com.vknxworks.truectrl.ui.components.CtrlDialog
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vknxworks.truectrl.R
import com.vknxworks.truectrl.container
import com.vknxworks.truectrl.data.server.AuthMethod
import com.vknxworks.truectrl.data.server.Server
import com.vknxworks.truectrl.ui.components.Group
import com.vknxworks.truectrl.ui.components.GroupRow
import com.vknxworks.truectrl.ui.components.GroupSwitch
import com.vknxworks.truectrl.ui.components.ScreenTopBar
import com.vknxworks.truectrl.ui.nav.AddServerRoute
import com.vknxworks.truectrl.ui.nav.EditServerRoute
import com.vknxworks.truectrl.ui.nav.LocalNavigator
import com.vknxworks.truectrl.ui.theme.Health

/** How a server is signed in to, for subtitles. */
@Composable
fun authSummary(server: Server): String = when {
    server.auth == AuthMethod.API_KEY -> stringResource(R.string.auth_summary_api_key, server.username)
    server.usesOtp -> stringResource(R.string.auth_summary_password_otp, server.username)
    else -> stringResource(R.string.auth_summary_password, server.username)
}

/** All saved servers: switch between them, change one, set read-only mode, or remove one. */
@Composable
fun ServersScreen() {
    val context = LocalContext.current
    val c = context.container
    val nav = LocalNavigator.current
    val servers by c.sessions.servers.collectAsStateWithLifecycle()
    val active by c.sessions.active.collectAsStateWithLifecycle()
    var removing by remember { mutableStateOf<Server?>(null) }

    Column(Modifier.fillMaxSize()) {
        ScreenTopBar(stringResource(R.string.servers_title))
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).navigationBarsPadding().padding(bottom = 24.dp)) {
            servers.forEach { server ->
                val isActive = server.id == active?.server?.id
                Group(server.name) {
                    GroupRow(
                        server.url.removePrefix("https://"),
                        listOfNotNull(
                            authSummary(server),
                            server.tnVersion.takeIf { it.isNotBlank() }?.let { stringResource(R.string.tn_version, it) },
                            when {
                                server.isPlainHttp -> stringResource(R.string.server_not_encrypted)
                                server.certPin.isNotBlank() -> stringResource(R.string.cert_pinned)
                                else -> stringResource(R.string.cert_system)
                            },
                        ).joinToString("  ·  "),
                        icon = Icons.Outlined.Storage,
                        trailing = if (isActive) {
                            { Icon(Icons.Outlined.CheckCircle, stringResource(R.string.active_server), tint = Health.ok) }
                        } else {
                            null
                        },
                    )
                    if (!isActive) {
                        GroupRow(stringResource(R.string.switch_to), icon = Icons.Outlined.SwapHoriz, onClick = { c.orSay { c.sessions.switchTo(server.id) } })
                    }
                    GroupSwitch(
                        stringResource(R.string.read_only_mode),
                        stringResource(R.string.read_only_mode_subtitle),
                        checked = server.readOnly,
                        icon = Icons.Outlined.Visibility,
                    ) { on -> c.orSay { c.sessions.setReadOnly(server.id, on) } }
                    GroupRow(stringResource(R.string.edit_server), icon = Icons.Outlined.Edit, showChevron = true, onClick = { nav.navigate(EditServerRoute(server.id)) })
                    GroupRow(
                        stringResource(R.string.remove_server),
                        icon = Icons.Outlined.Delete,
                        iconTint = MaterialTheme.colorScheme.error,
                        titleColor = MaterialTheme.colorScheme.error,
                        onClick = { removing = server },
                    )
                }
            }
            Group {
                GroupRow(stringResource(R.string.add_server), icon = Icons.Outlined.Add, showChevron = true, onClick = { nav.navigate(AddServerRoute) })
            }
        }
    }

    removing?.let { server ->
        CtrlDialog(
            onDismissRequest = { removing = null },
            title = { Text(stringResource(R.string.remove_server_title, server.name)) },
            text = { Text(stringResource(R.string.remove_server_body)) },
            confirmButton = {
                TextButton(onClick = {
                    removing = null
                    // Not removed: nothing of it goes, and you can do it again.
                    if (!c.orSay { c.sessions.remove(server.id) }) return@TextButton
                    c.overview.forget(server.id)
                    c.storage.forget(server.id)
                    c.datasets.forget(server.id)
                    c.protection.forget(server.id)
                    c.sharing.forget(server.id)
                    com.vknxworks.truectrl.data.notify.CheckStore.forget(context, server.id)
                    com.vknxworks.truectrl.data.notify.DiskHealthStore.forget(context, server.id)
                    com.vknxworks.truectrl.data.notify.Notifier.cancelServer(context, server.id)
                }) { Text(stringResource(R.string.remove), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { removing = null }) { Text(stringResource(R.string.cancel)) } },
        )
    }
}
