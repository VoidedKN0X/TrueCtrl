package com.vknxworks.truectrl.data.crypto

import java.io.File
import java.security.SecureRandom

/** Wraps and unwraps the data key with a key that never leaves the phone's secure hardware. */
interface KeyWrapper {
    /** With a new hardware key every time; one that is already there isn't touched. */
    fun wrap(plain: ByteArray): ByteArray
    fun unwrap(wrapped: ByteArray): ByteArray

    /** Made by an earlier version, with a key that may stop working after a phone update. */
    fun isOld(wrapped: ByteArray): Boolean

    /** The secure hardware didn't answer just now, so trying again later can help. */
    fun isBusy(error: Throwable): Boolean

    /** Deletes the hardware keys that [keep] doesn't need. */
    fun cleanUp(keep: ByteArray)
}

/**
 * The app's **data key**: 32 random bytes that encrypt the offline copies and the background checks' notes at rest ([SealedFile]). It is
 * stored in `data.key` in the app's private folder, itself encrypted ("wrapped") by an AES-256-GCM key in the
 * Android Keystore ([KeystoreWrapper]), and kept in memory while the app runs. Like the other Ctrl apps'
 * Keystore keys it needs no fingerprint or PIN, so background checks keep working with the screen locked.
 *
 * - When the secure hardware doesn't answer, there is no key for now and nothing changes.
 * - When it can't open the key any more (after a phone update, or on a phone restored from another one), a new data key
 *   takes its place. **Only because what it encrypts can be fetched from the servers again**; for anything else the
 *   old one would have to be kept.
 * - A key made by an earlier version moves to a new hardware key while it still works.
 * - A key file is replaced in one step, after the new one was opened again. The old hardware key goes last.
 */
class DataKeyStore(dir: File, private val wrapper: KeyWrapper, private val pause: (Long) -> Unit = Thread::sleep) {
    private val file = File(dir, FILE)
    private val tmp = File(dir, "$FILE.tmp")

    private var cached: ByteArray? = null

    /**
     * The data key, made when there is none, or null when there is none to be had right now. Slow the first time (it
     * asks the secure hardware): call it off the main thread.
     */
    @Synchronized
    fun get(): ByteArray? {
        cached?.let { return it }
        return try {
            if (file.exists()) open(file.readBytes()) else replace(newKey())
        } catch (e: Exception) {
            null
        }?.also { cached = it }
    }

    private fun open(wrapped: ByteArray): ByteArray? {
        var error: Exception? = null
        for (wait in RETRY_MS) {
            if (wait > 0) pause(wait)
            val key = try {
                wrapper.unwrap(wrapped).also { check(it.size == KEY_LEN) }
            } catch (e: Exception) {
                error = e
                continue
            }
            if (wrapper.isOld(wrapped)) runCatching { replace(key) }
            return key
        }
        return if (wrapper.isBusy(error!!)) null else replace(newKey())
    }

    private fun newKey() = ByteArray(KEY_LEN).also(SecureRandom()::nextBytes)

    /** Puts [key] in the file with a new hardware key, or throws and leaves everything as it was. */
    private fun replace(key: ByteArray): ByteArray {
        val wrapped = wrapper.wrap(key)
        check(wrapper.unwrap(wrapped).contentEquals(key)) { "key check failed" }
        SealedFile.writeAtomic(file, tmp, wrapped)
        check(file.readBytes().contentEquals(wrapped)) { "key file check failed" }
        runCatching { wrapper.cleanUp(wrapped) }
        return key
    }

    companion object {
        const val FILE = "data.key"
        private const val KEY_LEN = 32
        private val RETRY_MS = longArrayOf(0, 150, 600)
    }
}
