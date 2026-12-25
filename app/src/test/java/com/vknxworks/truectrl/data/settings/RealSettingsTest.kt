package com.vknxworks.truectrl.data.settings

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import java.io.File
import java.nio.file.Files
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RealSettingsTest {
    private val dir: File = Files.createTempDirectory("real").toFile()
    private val file = File(dir, "app.preferences_pb")
    private val quality = stringPreferencesKey("quality")
    private val hide = booleanPreferencesKey("hide")

    @After fun clean() { dir.deleteRecursively() }

    private fun start(block: suspend CoroutineScope.(SafePrefs, RealSettings<Pair<String?, Boolean?>>) -> Unit) = runBlocking {
        val job = Job()
        val scope = CoroutineScope(Dispatchers.IO + job)
        try {
            val safe = SafePrefs(PreferenceDataStoreFactory.create(scope = scope) { file }, file) { it[hide] = true }
            withTimeout(20_000) { scope.block(safe, RealSettings(safe, scope) { it[quality] to it[hide] }) }
        } finally {
            job.cancelAndJoin()
        }
    }

    @Test fun aFirstStartIsReal() = start { _, s ->
        s.real.first { it }
        assertEquals(null to null, s.settings.value)
    }

    @Test fun nothingIsRealBeforeTheSavedSettingsAreThere() {
        start { safe, _ -> safe.edit { it[quality] = "LOW"; it[hide] = false } }
        val whole = file.readBytes()
        repeat(20) {
            file.writeBytes(whole.copyOf(whole.size - 3))
            start { safe, s ->
                safe.unreadable.first { it }
                assertFalse(s.real.value)
                assertEquals(null to true, s.settings.value)
                // What a sender sees at the moment it may go on.
                val sent = async { s.real.first { it }; s.settings.value }
                file.writeBytes(whole)
                assertTrue(safe.tryAgain())
                assertEquals("LOW" to false, sent.await())
            }
        }
    }
}
