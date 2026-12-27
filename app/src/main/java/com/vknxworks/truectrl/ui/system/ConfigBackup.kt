package com.vknxworks.truectrl.ui.system

import android.provider.DocumentsContract
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.vknxworks.truectrl.data.ChosenFile
import com.vknxworks.truectrl.data.system.ConfigDownload
import com.vknxworks.truectrl.R
import com.vknxworks.truectrl.container
import com.vknxworks.truectrl.ui.components.CtrlDialog
import com.vknxworks.truectrl.ui.components.CtrlProgressBar
import com.vknxworks.truectrl.ui.components.GroupSwitch
import com.vknxworks.truectrl.ui.components.errorMessage
import com.vknxworks.truectrl.ui.components.formatBytes
import com.vknxworks.truectrl.ui.lock.AppLock
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Saves TrueNAS's configuration backup to a file you pick. Asks what to include first: the
 * secret seed (needed to read the saved passwords back after a fresh install) and root's SSH
 * keys both make the file more sensitive, so both start off. The download runs in the app's own
 * scope, so it finishes even when this screen is left; [onDone] gets the message to show.
 */
@Composable
fun ConfigBackupDialog(hostname: String, version: String, onDismiss: () -> Unit, onDone: (String) -> Unit) {
    val context = LocalContext.current
    val c = context.container
    // Kept when Android ends the app behind its file page: the file gets what you chose.
    var seed by rememberSaveable { mutableStateOf(false) }
    var keys by rememberSaveable { mutableStateOf(false) }
    var running by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val host = c.sessions.active.value?.server?.host.orEmpty()
        val name = fileName(hostname, version, seed || keys)
        running = true
        c.appScope.launch {
            var begun = false
            var own: File? = null
            val message = try {
                // After such a new start the app may still be locked: the sign-in is there a moment after the PIN, however long that takes.
                snapshotFlow { !c.vault.enabled || AppLock.unlocked }.first { it }
                withTimeoutOrNull(SIGN_IN_READ_MS) { c.sessions.active.filterNotNull().first() }
                val part = withContext(Dispatchers.IO) { ConfigDownload.newFile(context) }.also { own = it }
                val bytes = c.admin.downloadConfig(seed, keys, name, part)
                withContext(Dispatchers.IO) {
                    // Only now that the backup is here and looks right: "wt" empties the file, also an existing one that was picked.
                    (context.contentResolver.openOutputStream(uri, "wt") ?: throw IOException("Could not open the file")).use { out ->
                        begun = true
                        part.inputStream().use { it.copyTo(out) }
                    }
                }
                context.getString(R.string.config_saved, formatBytes(bytes))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                withContext(Dispatchers.IO) {
                    // Half a backup is of no use. A file nothing was written to can be an earlier backup that was picked: only an empty one goes.
                    if (begun) runCatching { DocumentsContract.deleteDocument(context.contentResolver, uri) } else ChosenFile.deleteIfEmpty(context.contentResolver, uri)
                }
                context.getString(R.string.config_failed, errorMessage(context, e, host))
            } finally {
                own?.delete()
            }
            running = false
            onDone(message)
        }
    }

    CtrlDialog(
        onDismissRequest = { if (!running) onDismiss() },
        properties = DialogProperties(dismissOnBackPress = !running, dismissOnClickOutside = !running),
        title = { Text(stringResource(R.string.config_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (running) {
                    Text(stringResource(R.string.config_downloading))
                    CtrlProgressBar(progress = null, modifier = Modifier.fillMaxWidth())
                } else {
                    Text(stringResource(R.string.config_body))
                    GroupSwitch(stringResource(R.string.config_seed), stringResource(R.string.config_seed_sub), checked = seed) { seed = it }
                    GroupSwitch(stringResource(R.string.config_keys), stringResource(R.string.config_keys_sub), checked = keys) { keys = it }
                    Text(stringResource(R.string.config_warning), style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !running,
                onClick = {
                    // Android's file picker opens over TrueCtrl: that isn't leaving the app.
                    AppLock.expectReturn()
                    runCatching { launcher.launch(fileName(hostname, version, seed || keys)) }
                },
            ) { Text(stringResource(R.string.config_save)) }
        },
        dismissButton = { TextButton(enabled = !running, onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

/** How long a chosen file waits for the server's sign-in to be read. */
private const val SIGN_IN_READ_MS = 15_000L

/** "truenas-25.10.1-20261121-184500.tar": a tar when extras are included, otherwise the database file. */
private fun fileName(hostname: String, version: String, tar: Boolean): String {
    val safe = { s: String -> s.replace(Regex("[^A-Za-z0-9._-]+"), "-").trim('-') }
    val stamp = SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(Date())
    return listOf(safe(hostname).ifBlank { "truenas" }, safe(version), stamp).filter { it.isNotBlank() }.joinToString("-") + if (tar) ".tar" else ".db"
}
