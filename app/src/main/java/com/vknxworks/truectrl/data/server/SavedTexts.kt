package com.vknxworks.truectrl.data.server

/** What a saved secret says when it's opened. */
sealed interface Secret {
    data class Text(val value: String) : Secret

    /** Sealed with the app lock, which is locked. */
    data object Locked : Secret

    /** It can't be opened now. [busy]: the phone's secure storage didn't answer, so later may be different. */
    data class Unreadable(val busy: Boolean) : Secret
}

/** The phone's secure storage, as [KeystoreCrypto] uses it. */
interface SecretBox {
    fun encrypt(plain: String): String
    fun decrypt(encoded: String): Secret

    /** Made with the key of an earlier version. */
    fun isOld(encoded: String): Boolean

    /** Waits a moment: the secure storage is sometimes busy. */
    fun pause()
}

/** The app lock's vault key. [seal] and [open] give null while locked. */
interface Sealer {
    val isOpen: Boolean
    fun isSealed(plain: String): Boolean
    fun seal(plain: String): String?
    fun open(sealed: String): String?
}

/**
 * Opens and seals the saved API keys and passwords. What can't be opened is never written back empty: it stays exactly as
 * saved until another one is saved.
 */
class SavedTexts(private val box: SecretBox, private val lock: Sealer) {
    /** What [saved] says. [wait]: when it can't be opened, once more a moment later; off the main thread. */
    fun read(saved: String?, wait: Boolean = false): Secret {
        val first = open(saved.orEmpty())
        if (!wait || first !is Secret.Unreadable) return first
        box.pause()
        return open(saved.orEmpty())
    }

    private fun open(saved: String): Secret = opened(box.decrypt(saved))

    private fun opened(outer: Secret): Secret {
        if (outer !is Secret.Text || !lock.isSealed(outer.value)) return outer
        if (!lock.isOpen) return Secret.Locked
        return lock.open(outer.value)?.let(Secret::Text) ?: if (lock.isOpen) Secret.Unreadable(busy = false) else Secret.Locked
    }

    /** The text to save for [plain], or null for nothing. Throws when it can't be sealed or encrypted. */
    fun write(plain: String, seal: Boolean): String? = when {
        plain.isEmpty() -> null
        else -> box.encrypt(if (seal) lock.seal(plain) ?: throw LockedException() else plain)
    }

    /**
     * The text to save in place of [saved], with or without the app lock's seal, with a newer key if it has an old one.
     * [saved] itself when it can't be opened. Throws rather than losing something.
     */
    fun again(saved: String?, seal: Boolean): String? {
        if (saved.isNullOrEmpty()) return saved
        // Read once: with a second reading that fails, a sealed text would be taken for one that isn't, and stay sealed.
        val outer = box.decrypt(saved)
        return when (val now = opened(outer)) {
            is Secret.Text -> if ((outer is Secret.Text && lock.isSealed(outer.value)) == seal && !box.isOld(saved)) saved else write(now.value, seal)
            is Secret.Unreadable -> if (now.busy) throw StorageBusyException() else saved
            Secret.Locked -> throw LockedException()
        }
    }
}

/** Saving was refused because the login is sealed and TrueCtrl is locked (it would be written back empty). */
class LockedException : IllegalStateException("locked")

/** The phone's secure storage doesn't answer right now; trying again can help. */
class StorageBusyException : IllegalStateException("secure storage busy")
