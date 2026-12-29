package com.vknxworks.truectrl.ui.system

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Regression: a word and its space, given by the keyboard before the screen was drawn again, reached the server twice. */
class TypedTextTest {
    private val filler = "    "
    private val typed = TypedText(filler)
    private val shell = StringBuilder()

    private fun field(text: String, composing: Boolean = false) {
        val c = typed.changed(text, composing) ?: return
        shell.setLength(shell.length - c.takenBack.coerceAtMost(shell.length))
        shell.append(c.added)
    }

    @Test
    fun severalChangesBeforeTheFieldIsDrawnAgain() {
        for (n in 1..6) field(filler + "uptime".take(n))
        field("${filler}uptime ")
        assertEquals("uptime ", shell.toString())
        typed.cleared()
        field("${filler}now")
        assertEquals("uptime now", shell.toString())
    }

    @Test
    fun aWordIsSentWhenItIsDone() {
        field("${filler}l", composing = true)
        field("${filler}ls", composing = true)
        assertEquals("", shell.toString())
        field("${filler}ls")
        field("${filler}ls t", composing = true)
        field("${filler}ls tmp")
        assertEquals("ls tmp", shell.toString())
    }

    @Test
    fun aWordIsReplaced() {
        field("${filler}uptmie ")
        field("${filler}uptime ")
        assertEquals("uptime ", shell.toString())
        // After the field was drawn again the keyboard takes the word out of the filler text.
        typed.cleared()
        field("")
        field("new")
        assertEquals("uptnew", shell.toString())
    }

    @Test
    fun nothingTypedBehindTheLockIsSentLater() {
        typed.ignored("${filler}secret")
        field("${filler}secretx")
        assertEquals("x", shell.toString())
        typed.cleared()
        field("${filler}y")
        assertEquals("xy", shell.toString())
    }

    /** The field keeps what was typed, so also the fastest letters go on from there; it starts anew when little is left to take back. */
    @Test
    fun theFieldKeepsWhatWasTyped() {
        val f = " ".repeat(32)
        val t = TypedText(f)
        var text = f
        for (ch in "ls /tmp\nuptime\n") {
            text += ch
            t.changed(text, false)!!.let { assertEquals(0, it.takenBack); assertEquals("$ch", it.added) }
            assertFalse(t.worn(text))
        }
        while (!t.worn(text)) {
            text = text.dropLast(1)
            t.changed(text, false)!!.let { assertEquals(1, it.takenBack); assertEquals("", it.added) }
        }
        assertEquals(7, text.length)
        assertTrue(t.worn(f + "x".repeat(300)))
    }
}
