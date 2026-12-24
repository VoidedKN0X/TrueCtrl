package com.vknxworks.truectrl.data.crypto

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/** A key is only given up when the hardware says it's gone, and never before the new one is in its place. */
class DataKeyStoreTest {
    @get:Rule val folder = TemporaryFolder()

    private class Hardware : KeyWrapper {
        val keys = mutableSetOf<Byte>()
        var next: Byte = 1
        var busy = 0
        var broken = false
        override fun wrap(plain: ByteArray): ByteArray {
            if (broken) error("no new keys")
            val k = next++
            keys += k
            return byteArrayOf(k) + plain.map { (it.toInt() xor k.toInt()).toByte() }
        }
        override fun unwrap(wrapped: ByteArray): ByteArray {
            if (busy > 0) { busy--; throw IllegalStateException("busy") }
            check(wrapped[0] in keys) { "gone" }
            return wrapped.drop(1).map { (it.toInt() xor wrapped[0].toInt()).toByte() }.toByteArray()
        }
        override fun isOld(wrapped: ByteArray) = wrapped[0] == OLD
        override fun isBusy(error: Throwable) = error.message == "busy"
        override fun cleanUp(keep: ByteArray) { keys.retainAll(setOf(keep[0])) }
    }

    private val hardware = Hardware()
    private val file get() = File(folder.root, DataKeyStore.FILE)
    private fun start() = DataKeyStore(folder.root, hardware) { }

    @Test
    fun theSameKeyAtEveryStart() {
        val key = start().get()!!
        val saved = file.readBytes()
        assertArrayEquals(key, start().get())
        assertArrayEquals(saved, file.readBytes())
    }

    @Test
    fun withoutAWorkingStorageThereIsNoKeyAndNoKeyFile() {
        hardware.broken = true
        val store = start()
        assertNull(store.get())
        assertFalse(file.exists())
        hardware.broken = false
        assertArrayEquals(store.get(), start().get())
    }

    @Test
    fun aBusyStorageChangesNothing() {
        val key = start().get()!!
        val saved = file.readBytes()
        hardware.busy = 1
        assertArrayEquals(key, start().get())
        hardware.busy = 3
        val store = start()
        assertNull(store.get())
        assertArrayEquals(saved, file.readBytes())
        // Later in the same run it's there again.
        assertArrayEquals(key, store.get())
    }

    @Test
    fun aLostKeyGetsANewOne() {
        val key = start().get()!!
        val saved = file.readBytes()
        hardware.keys.clear()
        hardware.broken = true
        assertNull(start().get())
        assertArrayEquals(saved, file.readBytes())
        hardware.broken = false
        val new = start().get()!!
        assertFalse(key.contentEquals(new))
        assertArrayEquals(new, start().get())
    }

    @Test
    fun aKeyFromBeforeMovesToANewHardwareKey() {
        val key = ByteArray(32) { it.toByte() }
        hardware.keys += OLD
        val old = byteArrayOf(OLD) + key.map { (it.toInt() xor OLD.toInt()).toByte() }
        file.writeBytes(old)
        hardware.broken = true
        assertArrayEquals(key, start().get())
        assertArrayEquals(old, file.readBytes())
        hardware.broken = false
        assertArrayEquals(key, start().get())
        assertFalse(hardware.isOld(file.readBytes()))
        assertEquals(1, hardware.keys.size)
        assertTrue(OLD !in hardware.keys)
        assertArrayEquals(key, start().get())
    }

    private companion object {
        const val OLD: Byte = 100
    }
}
