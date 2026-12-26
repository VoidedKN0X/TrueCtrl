package com.vknxworks.truectrl.data.system

import android.content.Context
import java.io.File
import java.io.InputStream

/**
 * TrueNAS's configuration backup on its way to the file you pick: it lands in the app's own storage first and is looked
 * at there, so a server that refuses or stops halfway never touches your file. It holds secrets, so it goes as soon as
 * it's copied or failed, and what a stopped app left behind goes at the next start ([clear]).
 */
object ConfigDownload {
    private fun dir(context: Context) = File(context.noBackupFilesDir, "config-download")

    fun newFile(context: Context): File = File.createTempFile("config", ".part", dir(context).apply { mkdirs() })

    fun clear(context: Context) {
        runCatching { dir(context).deleteRecursively() }
    }

    /** Whether [file] starts like what TrueNAS sends: its database, or a tar with the secret seed and keys as well. */
    fun looksRight(file: File): Boolean {
        val head = ByteArray(262)
        val n = file.inputStream().use { it.readUpTo(head) }
        fun at(start: Int, text: String) = n >= start + text.length && text.indices.all { head[start + it] == text[it].code.toByte() }
        return at(0, "SQLite format 3\u0000") || at(257, "ustar")
    }

    private fun InputStream.readUpTo(into: ByteArray): Int {
        var n = 0
        while (n < into.size) {
            val r = read(into, n, into.size - n)
            if (r < 0) break
            n += r
        }
        return n
    }
}
