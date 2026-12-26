package com.vknxworks.truectrl.data.server

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

/** The saved logins must survive a secure storage that fails, byte for byte. */
class SavedTextsTest {
    /** Texts are "old:..." or "new:..."; the first [failing] reads, and all of a dead key, fail. */
    private class Box : SecretBox {
        var failing = 0
        var busy = true
        var dead = setOf<String>()
        var writes = true
        var pauses = 0

        /** Every reading after this many fails. */
        var good = Int.MAX_VALUE
        override fun encrypt(plain: String): String { check(writes); return "new:$plain" }
        override fun decrypt(encoded: String): Secret = when {
            encoded.isEmpty() -> Secret.Text("")
            failing > 0 -> { failing--; Secret.Unreadable(busy) }
            good-- <= 0 -> Secret.Unreadable(busy)
            encoded.substringBefore(':') in dead -> Secret.Unreadable(false)
            else -> Secret.Text(encoded.substringAfter(':'))
        }
        override fun isOld(encoded: String) = encoded.startsWith("old:")
        override fun pause() { pauses++ }
    }

    private class Lock(override var isOpen: Boolean = true, var name: String = "A") : Sealer {
        override fun isSealed(plain: String) = plain.startsWith("<")
        override fun seal(plain: String) = if (isOpen) "<$name>$plain" else null
        override fun open(sealed: String) = if (isOpen && sealed.startsWith("<$name>")) sealed.removePrefix("<$name>") else null
    }

    private val box = Box()
    private val lock = Lock()
    private val texts = SavedTexts(box, lock)

    @Test fun oneFailureAtTheStartIsWaitedFor() {
        box.failing = 1
        assertEquals(Secret.Text("secret"), texts.read("old:secret", wait = true))
        assertEquals(1, box.pauses)
    }

    @Test fun withoutWaitingNothingPauses() {
        box.failing = 1
        assertEquals(Secret.Unreadable(true), texts.read("old:secret"))
        assertEquals(0, box.pauses)
    }

    @Test fun oneFailureNeverChangesTheSavedText() {
        for (seal in listOf(true, false)) for (saved in listOf("old:secret", "new:secret", "old:<A>secret")) {
            box.failing = 1
            assertThrows(StorageBusyException::class.java) { texts.again(saved, seal) }
        }
    }

    @Test fun oneGoodReadingIsEnough() {
        // A second one that failed left the text sealed without a word, and the lock's key went.
        box.good = 1
        assertEquals("new:secret", texts.again("new:<A>secret", seal = false))
        box.good = 1
        assertEquals("new:<A>secret", texts.again("new:secret", seal = true))
    }

    @Test fun aDeadKeyLeavesTheTextByteForByte() {
        box.dead = setOf("old", "new")
        for (seal in listOf(true, false)) for (saved in listOf("old:secret", "new:<A>secret")) assertEquals(saved, texts.again(saved, seal))
    }

    @Test fun anOldKeyIsReplacedWhileItWorks() {
        assertEquals("new:secret", texts.again("old:secret", seal = false))
        assertEquals("new:<A>secret", texts.again("old:<A>secret", seal = true))
    }

    @Test fun theLockGoesOnAndOff() {
        assertEquals("new:<A>secret", texts.again("new:secret", seal = true))
        assertEquals("new:secret", texts.again("new:<A>secret", seal = false))
        assertEquals("new:<A>secret", texts.again("new:<A>secret", seal = true))
    }

    @Test fun lockedNothingIsWritten() {
        lock.isOpen = false
        assertEquals(Secret.Locked, texts.read("new:<A>secret"))
        assertThrows(LockedException::class.java) { texts.again("new:<A>secret", seal = false) }
        assertThrows(LockedException::class.java) { texts.write("other", seal = true) }
    }

    @Test fun anotherLockCannotOpenIt() {
        lock.name = "B"
        assertEquals(Secret.Unreadable(false), texts.read("new:<A>secret"))
        assertEquals("new:<A>secret", texts.again("new:<A>secret", seal = true))
    }

    @Test fun aKeyThatCannotBeMadeSaysSo() {
        box.writes = false
        assertThrows(IllegalStateException::class.java) { texts.again("old:secret", seal = false) }
        assertThrows(IllegalStateException::class.java) { texts.write("secret", seal = false) }
    }

    @Test fun nothingSavedStaysNothing() {
        assertNull(texts.again(null, seal = true))
        assertNull(texts.write("", seal = true))
        assertEquals(Secret.Text(""), texts.read(null))
        assertNotEquals(Secret.Unreadable(false), texts.read(""))
        assertTrue(box.pauses == 0)
    }
}
