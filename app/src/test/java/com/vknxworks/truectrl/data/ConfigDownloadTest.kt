package com.vknxworks.truectrl.data

import com.vknxworks.truectrl.data.system.ConfigDownload
import java.io.File
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ConfigDownloadTest {
    private fun right(bytes: ByteArray): Boolean {
        val f = File.createTempFile("config", ".part")
        return try { f.writeBytes(bytes); ConfigDownload.looksRight(f) } finally { f.delete() }
    }

    @Test fun onlyADatabaseOrATar() {
        assertTrue(right("SQLite format 3\u0000".toByteArray() + ByteArray(100)))
        assertTrue(right(ByteArray(257) { 'a'.code.toByte() } + "ustar\u000000".toByteArray() + ByteArray(300)))
        assertFalse(right(ByteArray(0)))
        assertFalse(right("SQLite".toByteArray()))
        assertFalse(right("<!DOCTYPE html><html><body>Sign in</body></html>".padEnd(600).toByteArray()))
        assertFalse(right("{\"error\":\"no\"}".toByteArray()))
        assertFalse(right(ByteArray(600)))
    }
}
