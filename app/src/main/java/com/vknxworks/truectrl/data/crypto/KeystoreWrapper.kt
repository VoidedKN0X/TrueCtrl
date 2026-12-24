package com.vknxworks.truectrl.data.crypto

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import com.vknxworks.truectrl.data.lock.keystoreIsBusy
import java.security.KeyStore
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Wraps the data key with an AES-256-GCM key that lives in the Android Keystore and can't be exported (no fingerprint
 * or PIN needed). Every wrapped key says which Keystore key it belongs to, and each one is made with a new one:
 *
 *     "TRUECTRL-KEY2" | name (12 hex digits) | IV (12, chosen by the Keystore) | ciphertext + tag
 *     "TRUECTRL-KEY1" | IV | ciphertext + tag: from before, with the key called [alias], maybe in the separate
 *     security chip, where keys can stop working after a phone update
 */
class KeystoreWrapper(private val alias: String) : KeyWrapper {
    private fun store() = KeyStore.getInstance(PROVIDER).apply { load(null) }

    override fun wrap(plain: ByteArray): ByteArray {
        val name = ByteArray(NAME_LEN / 2).also(SecureRandom()::nextBytes).joinToString("") { "%02x".format(it) }
        val gen = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, PROVIDER)
        gen.init(
            KeyGenParameterSpec.Builder("${alias}_$name", KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build(),
        )
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, gen.generateKey())
        val iv = cipher.iv
        if (iv == null || iv.size != IV_LEN) throw IllegalStateException("unexpected IV")
        return MAGIC + name.toByteArray(Charsets.US_ASCII) + iv + cipher.doFinal(plain)
    }

    override fun unwrap(wrapped: ByteArray): ByteArray {
        val headerEnd = (if (isOld(wrapped)) OLD_MAGIC.size else MAGIC.size + NAME_LEN) + IV_LEN
        if (wrapped.size <= headerEnd || (!isOld(wrapped) && !starts(wrapped, MAGIC))) throw IllegalStateException("not a key file")
        // Only ever with the key that's already there: unwrapping must not make a new Keystore key.
        val key = store().getKey(aliasOf(wrapped), null) as? SecretKey ?: throw IllegalStateException("the Keystore key is gone")
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, wrapped, headerEnd - IV_LEN, IV_LEN))
        return cipher.doFinal(wrapped, headerEnd, wrapped.size - headerEnd)
    }

    override fun isOld(wrapped: ByteArray): Boolean = starts(wrapped, OLD_MAGIC)

    override fun isBusy(error: Throwable): Boolean = keystoreIsBusy(error)

    override fun cleanUp(keep: ByteArray) {
        val used = aliasOf(keep)
        val store = store()
        for (name in store.aliases().toList()) {
            if ((name == alias || name.startsWith("${alias}_")) && name != used) runCatching { store.deleteEntry(name) }
        }
    }

    private fun aliasOf(wrapped: ByteArray): String =
        if (isOld(wrapped)) alias else "${alias}_${String(wrapped, MAGIC.size, NAME_LEN, Charsets.US_ASCII)}"

    private fun starts(bytes: ByteArray, magic: ByteArray) = bytes.size >= magic.size && bytes.copyOf(magic.size).contentEquals(magic)

    private companion object {
        const val PROVIDER = "AndroidKeyStore"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        val MAGIC = "TRUECTRL-KEY2".toByteArray(Charsets.US_ASCII)
        val OLD_MAGIC = "TRUECTRL-KEY1".toByteArray(Charsets.US_ASCII)
        const val NAME_LEN = 12
        const val IV_LEN = 12
    }
}
