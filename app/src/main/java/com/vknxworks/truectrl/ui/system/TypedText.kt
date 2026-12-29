package com.vknxworks.truectrl.ui.system

/**
 * What the phone keyboard changed in the shell's hidden field, as typing for the server: letters to send and
 * how many to take back.
 *
 * The field keeps what was typed: giving it its filler text back starts the keyboard's connection anew, and letters
 * that come just then are lost. So it only gets it back when that's needed ([worn]) or nobody types, and each change
 * is compared with what the field held after the one before. A new text only counts once it is drawn ([cleared]):
 * until then the keyboard goes on with the old one.
 */
class TypedText(private val filler: String) {
    /** What the field holds of which the server already knows. */
    private var known = filler

    class Change(val takenBack: Int, val added: String)

    /** The field now holds [text]. Null: a word is still being put together, and is sent once it's done. */
    fun changed(text: String, composing: Boolean): Change? {
        if (composing && text.startsWith(known)) return null
        val same = known.commonPrefixWith(text).length
        val change = Change(known.length - same, text.substring(same))
        known = text
        return change
    }

    /** The field holds [text], and none of the change is for the server (the app lock covers the shell). */
    fun ignored(text: String) {
        known = text
    }

    /** Too little is left to take back with Backspace, or the field has grown long: time for its filler text again. */
    fun worn(text: String): Boolean = text.length > MOST || !text.startsWith(filler.take(LEAST))

    /** The field holds its filler text again. */
    fun cleared() {
        known = filler
    }

    private companion object {
        const val LEAST = 8
        const val MOST = 300
    }
}
