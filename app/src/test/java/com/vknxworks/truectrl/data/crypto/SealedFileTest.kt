package com.vknxworks.truectrl.data.crypto

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files

/** Encryption at rest: the sealed file format, the loss-proof move from an ordinary file, the data key's rules and the sealed cache. */
class SealedFileTest {
    private val key = ByteArray(32) { (it * 7 + 1).toByte() }
    private val json = "{\"updatedAt\":1,\"guests\":[]}".toByteArray()

    private fun tempDir(): File = Files.createTempDirectory("truectrl-test").toFile()

    /** Stands in for the Android Keystore: a wrap only its own [secret] can undo. */
    private class FakeWrapper(var secret: Byte = 7, var broken: Boolean = false) : KeyWrapper {
        override fun wrap(plain: ByteArray): ByteArray {
            if (broken) throw IllegalStateException("keystore unavailable")
            return byteArrayOf(secret) + plain.map { (it + secret).toByte() }
        }

        override fun unwrap(wrapped: ByteArray): ByteArray {
            if (broken) throw IllegalStateException("keystore unavailable")
            if (wrapped[0] != secret) throw IllegalStateException("wrong key")
            return wrapped.drop(1).map { (it - secret).toByte() }.toByteArray()
        }

        override fun isOld(wrapped: ByteArray) = false
        override fun isBusy(error: Throwable) = error.message == "keystore unavailable"
        override fun cleanUp(keep: ByteArray) = Unit
    }

    private fun cache(dir: File, wrapper: KeyWrapper) = SealedCache { DataKeyStore(dir, wrapper) { } }

    @Test
    fun cacheWritesSealedAndReadsBothKinds() {
        val keyDir = tempDir()
        val dir = tempDir()
        val c = cache(keyDir, FakeWrapper())
        val file = File(dir, "overview-a.json")
        assertNull(c.readText(file))
        c.writeText(file, "{\"a\":1}")
        assertTrue(SealedFile.isSealed(file))
        assertFalse(File(dir, "overview-a.json.tmp").exists())
        assertEquals("{\"a\":1}", c.readText(file))
        // A new run with the same key file reads it too.
        assertEquals("{\"a\":1}", cache(keyDir, FakeWrapper()).readText(file))
        // An ordinary file from before encryption is read as it is.
        val old = File(dir, "guests-a.json").apply { writeText("{\"b\":2}") }
        assertEquals("{\"b\":2}", c.readText(old))
        assertFalse(SealedFile.isSealed(old))
    }

    @Test
    fun cacheWithoutAKeySavesNothing() {
        val keyDir = tempDir()
        val dir = tempDir()
        val file = File(dir, "overview-a.json")
        val c = cache(keyDir, FakeWrapper(broken = true))
        c.writeText(file, "{\"a\":1}")
        assertEquals(0, dir.list()!!.size)
        // An ordinary file from before encryption stays, and is still read.
        val old = File(dir, "guests-a.json").apply { writeText("{\"b\":2}") }
        c.sealAll(listOf(dir))
        assertEquals("{\"b\":2}", c.readText(old))
        // What was saved sealed before stays as it was, and opens once the Keystore answers again.
        cache(keyDir, FakeWrapper()).writeText(file, "{\"a\":1}")
        val sealed = file.readBytes()
        val busy = cache(keyDir, FakeWrapper(broken = true))
        assertNull(busy.readText(file))
        busy.writeText(file, "{\"a\":2}")
        assertArrayEquals(sealed, file.readBytes())
        assertEquals("{\"a\":1}", cache(keyDir, FakeWrapper()).readText(file))
    }

    @Test
    fun aSealedCacheThatCantBeOpenedIsAMissAndIsRemoved() {
        val keyDir = tempDir()
        val file = File(tempDir(), "overview-a.json")
        cache(keyDir, FakeWrapper()).writeText(file, "{\"a\":1}")
        // The Keystore key is gone: nothing to show, the file goes, and it's sealed again with a new key.
        val lost = cache(keyDir, FakeWrapper(secret = 9))
        assertNull(lost.readText(file))
        assertFalse(file.exists())
        lost.writeText(file, "{\"a\":2}")
        assertTrue(SealedFile.isSealed(file))
        assertEquals("{\"a\":2}", lost.readText(file))
        // A damaged sealed file is a miss too.
        file.writeBytes(file.readBytes().also { it[it.size - 1] = (it[it.size - 1] + 1).toByte() })
        assertNull(lost.readText(file))
        assertFalse(file.exists())
    }

    @Test
    fun sealAllSealsOrdinaryJsonFilesAndClearsLeftovers() {
        val keyDir = tempDir()
        val dir = tempDir()
        val c = cache(keyDir, FakeWrapper())
        val a = File(dir, "guests-a.json").apply { writeText("{\"a\":1}") }
        val b = File(dir, "overview-a.json")
        c.writeText(b, "{\"b\":2}")
        val sealedBefore = b.readBytes()
        val leftover = File(dir, "guests-b.json.tmp").apply { writeText("half") }
        val other = File(dir, "notes.txt").apply { writeText("x") }
        c.sealAll(listOf(dir, File(dir, "missing")))
        assertTrue(SealedFile.isSealed(a))
        assertEquals("{\"a\":1}", c.readText(a))
        assertArrayEquals(sealedBefore, b.readBytes())
        assertFalse(leftover.exists())
        assertEquals("x", other.readText())
        c.delete(a)
        assertFalse(a.exists())
    }

    @Test
    fun sealedBytesOpenAgainAndAreRecognised() {
        val sealed = SealedFile.seal(key, json)
        assertTrue(SealedFile.isSealed(sealed))
        assertFalse(SealedFile.isSealed(json))
        assertFalse(SealedFile.isSealed(byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte())))
        assertArrayEquals(json, SealedFile.open(key, sealed))
        assertArrayEquals(ByteArray(0), SealedFile.open(key, SealedFile.seal(key, ByteArray(0))))
    }

    @Test
    fun wrongKeyOrDamageIsRefused() {
        val sealed = SealedFile.seal(key, json)
        assertTrue(runCatching { SealedFile.open(ByteArray(32), sealed) }.exceptionOrNull() is SealedDataException)
        val damaged = sealed.copyOf().also { it[it.size - 1] = (it[it.size - 1] + 1).toByte() }
        assertTrue(runCatching { SealedFile.open(key, damaged) }.exceptionOrNull() is SealedDataException)
        assertTrue(runCatching { SealedFile.open(key, json) }.exceptionOrNull() is SealedDataException)
    }

    @Test
    fun sealInPlaceReplacesTheOrdinaryFileWithACheckedCopy() {
        val dir = tempDir()
        val file = File(dir, "data.json").apply { writeBytes(json) }
        val tmp = File(dir, "data.json.tmp")
        assertTrue(SealedFile.sealInPlace(key, file, tmp))
        assertTrue(SealedFile.isSealed(file))
        assertFalse(tmp.exists())
        assertArrayEquals(json, SealedFile.open(key, file.readBytes()))
        // Already sealed: nothing to do.
        val before = file.readBytes()
        assertTrue(SealedFile.sealInPlace(key, file, tmp))
        assertArrayEquals(before, file.readBytes())
    }

    @Test
    fun aFailedSealLeavesTheOrdinaryFileAsItWas() {
        val dir = tempDir()
        val file = File(dir, "cache.json").apply { writeBytes(json) }
        // The temporary file can't be written (it's a folder with something in it).
        val blocked = File(dir, "cache.json.seal.tmp").apply { mkdirs(); File(this, "x").writeText("x") }
        assertFalse(SealedFile.sealInPlace(key, file, blocked))
        assertArrayEquals(json, file.readBytes())
        // A key of the wrong size can't seal anything.
        val tmp = File(dir, "t")
        assertFalse(SealedFile.sealInPlace(ByteArray(5), file, tmp))
        assertArrayEquals(json, file.readBytes())
        assertFalse(tmp.exists())
        // A file that isn't there.
        assertFalse(SealedFile.sealInPlace(key, File(dir, "missing"), tmp))
        assertFalse(File(dir, "missing").exists())
    }
}
