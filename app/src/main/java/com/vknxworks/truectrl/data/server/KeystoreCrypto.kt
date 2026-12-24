package com.vknxworks.truectrl.data.server

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import com.vknxworks.truectrl.data.lock.keystoreIsBusy
import java.security.KeyStore
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Encrypts the saved logins with a non-exportable AES key held in the Android Keystore.
 *
 * Every text says which key it was made with ("k2:<key>:..."); one without that is from before and belongs to
 * [OLD_ALIAS], maybe in the separate security chip, where keys can stop working after a phone update. Such a text is
 * written again with a newer key as long as it still opens. Reading never makes a key, and making one never replaces
 * another: what can't be read today may be readable again later.
 */
object KeystoreCrypto : SecretBox {
    private const val OLD_ALIAS = "truectrl_secrets"
    private const val PROVIDER = "AndroidKeyStore"
    private const val TRANSFORM = "AES/GCM/NoPadding"
    private const val PREFIX = "k2:"

    @Volatile private var current: String? = null

    private fun store() = KeyStore.getInstance(PROVIDER).apply { load(null) }

    private fun find(alias: String): SecretKey? = store().getKey(alias, null) as? SecretKey

    private fun make(): String {
        val alias = OLD_ALIAS + "_" + ByteArray(6).also(SecureRandom()::nextBytes).joinToString("") { "%02x".format(it) }
        val gen = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, PROVIDER)
        gen.init(
            KeyGenParameterSpec.Builder(alias, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setRandomizedEncryptionRequired(true)
                .setKeySize(256)
                .build()
        )
        gen.generateKey()
        return alias
    }

    @Synchronized
    override fun encrypt(plain: String): String {
        if (plain.isEmpty()) return ""
        val known = current?.let(::listOf) ?: runCatching { store().aliases().toList().filter { it.startsWith(OLD_ALIAS + "_") } }.getOrDefault(emptyList())
        for (alias in known) runCatching { return encryptWith(alias, plain) }
        return encryptWith(make(), plain)
    }

    /** Encrypts and opens it again before giving it back. */
    private fun encryptWith(alias: String, plain: String): String {
        val cipher = Cipher.getInstance(TRANSFORM)
        cipher.init(Cipher.ENCRYPT_MODE, checkNotNull(find(alias)))
        val ct = cipher.doFinal(plain.toByteArray(Charsets.UTF_8))
        val text = PREFIX + alias.removePrefix(OLD_ALIAS + "_") + ":" + Base64.encodeToString(cipher.iv + ct, Base64.NO_WRAP)
        check(open(text) == plain) { "read back something else" }
        current = alias
        return text
    }

    /** Made with the key of an earlier version. */
    override fun isOld(encoded: String): Boolean = encoded.isNotEmpty() && !encoded.startsWith(PREFIX)

    override fun decrypt(encoded: String): Secret {
        if (encoded.isEmpty()) return Secret.Text("")
        return runCatching { open(encoded) }.fold({ Secret.Text(it) }, { Secret.Unreadable(busy = keystoreIsBusy(it)) })
    }

    override fun pause() = Thread.sleep(200)

    private fun open(encoded: String): String {
        val alias = if (isOld(encoded)) OLD_ALIAS else OLD_ALIAS + "_" + encoded.removePrefix(PREFIX).substringBefore(':')
        val data = Base64.decode(encoded.substringAfterLast(':'), Base64.NO_WRAP)
        val cipher = Cipher.getInstance(TRANSFORM)
        cipher.init(Cipher.DECRYPT_MODE, checkNotNull(find(alias)) { "no key" }, GCMParameterSpec(128, data, 0, 12))
        return String(cipher.doFinal(data, 12, data.size - 12), Charsets.UTF_8)
    }
}
