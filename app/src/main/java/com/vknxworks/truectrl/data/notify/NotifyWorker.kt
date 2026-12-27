package com.vknxworks.truectrl.data.notify

import kotlinx.coroutines.flow.first
import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.vknxworks.truectrl.container
import com.vknxworks.truectrl.data.api.TnJson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.TimeUnit

/** Saved [CheckState] per server, in no-backup storage, encrypted at rest ([com.vknxworks.truectrl.data.crypto.SealedCache]). */
object CheckStore {
    private val _lastCheck = MutableStateFlow<Map<String, CheckState>>(emptyMap())

    /** The last check of each server, for the notification settings page. */
    val lastCheck: StateFlow<Map<String, CheckState>> = _lastCheck.asStateFlow()

    private fun file(context: Context, serverId: String) =
        File(File(context.noBackupFilesDir, "notify").apply { mkdirs() }, "$serverId.json")

    suspend fun read(context: Context, serverId: String): CheckState = withContext(Dispatchers.IO) {
        val s = runCatching {
            context.container.sealedCache.readText(file(context, serverId))?.let { TnJson.decodeFromString(CheckState.serializer(), it) }
        }.getOrNull() ?: CheckState()
        _lastCheck.value = _lastCheck.value + (serverId to s)
        s
    }

    suspend fun write(context: Context, serverId: String, state: CheckState) = withContext(Dispatchers.IO) {
        runCatching { context.container.sealedCache.writeText(file(context, serverId), TnJson.encodeToString(CheckState.serializer(), state)) }
        _lastCheck.value = _lastCheck.value + (serverId to state)
    }

    fun forget(context: Context, serverId: String) {
        runCatching { context.container.sealedCache.delete(file(context, serverId)) }
        _lastCheck.value = _lastCheck.value - serverId
    }
}

/**
 * Background check of every saved server, over its own short-lived connection. Runs every 15, 30,
 * 60 or 120 minutes while polling is on (Android doesn't allow less than 15), only with a network
 * connection, and once right away after a push from TrueNAS or when "Check now" is tapped.
 */
class NotifyWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        // Before you signed in there nothing can be reached, and that says nothing about the server.
        if (CheckNetwork.asksToSignIn(applicationContext)) return Result.success()
        val c = applicationContext.container
        // What can't be read says nothing about what you chose or have: later again.
        if (c.serverStore.unreadable) return Result.retry()
        val notify = c.notifySettings.currentOrNull() ?: return Result.retry()
        if (!notify.polling && !inputData.getBoolean(KEY_FORCE, false)) return Result.success()
        // The stored settings, not the StateFlow: on a cold start (the app not open) it still holds the defaults.
        val app = c.settings.stored.first()
        val servers = c.sessions.servers.value
        val checker = Checker(applicationContext)
        val config = CheckConfig(notify, app.poolWarnPercent, manyServers = servers.size > 1)
        for (server in servers) {
            // The phone's secure storage didn't answer: that says nothing about the server. Next time again.
            if (c.serverStore.secrets(server.id, wait = true).busy) continue
            val prev = CheckStore.read(applicationContext, server.id)
            val connection = c.sessions.backgroundConnection(server)
            val outcome = runCatching { checker.check(server, connection, config, prev) { c.refusedNotice.isRefused(server.id) } }
            connection.stop()
            c.refusedNotice.tell(server.id) { Notifier.postRefused(applicationContext, server.id, server.name) }
            val result = outcome.getOrNull() ?: continue
            result.cancel.forEach { Notifier.cancel(applicationContext, it) }
            result.post.forEach { Notifier.post(applicationContext, it) }
            CheckStore.write(applicationContext, server.id, result.state)
        }
        return Result.success()
    }

    companion object {
        private const val PERIODIC = "truectrl-check"
        private const val ONCE = "truectrl-check-now"
        const val KEY_FORCE = "force"

        /** Starts, changes or stops the periodic check to match [settings]. */
        fun schedule(context: Context, settings: NotifySettings) {
            val wm = WorkManager.getInstance(context)
            if (!settings.polling) {
                wm.cancelUniqueWork(PERIODIC)
                return
            }
            val request = PeriodicWorkRequestBuilder<NotifyWorker>(settings.intervalMinutes.toLong(), TimeUnit.MINUTES)
                .setConstraints(CheckNetwork.constraints)
                .addTag(PERIODIC)
                .build()
            wm.enqueueUniquePeriodicWork(PERIODIC, ExistingPeriodicWorkPolicy.UPDATE, request)
        }

        /** One check now (from "Check now" or after a push), even when polling is off. */
        fun runNow(context: Context) {
            val request = OneTimeWorkRequestBuilder<NotifyWorker>()
                .setConstraints(CheckNetwork.constraints)
                .setInputData(workDataOf(KEY_FORCE to true))
                .build()
            WorkManager.getInstance(context).enqueueUniqueWork(ONCE, ExistingWorkPolicy.REPLACE, request)
        }
    }
}
