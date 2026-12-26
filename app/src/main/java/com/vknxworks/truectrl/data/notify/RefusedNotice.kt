package com.vknxworks.truectrl.data.notify

/**
 * Says once that the server refused the saved sign-in: it isn't sent again by itself, so no check comes through until you
 * sign in again. Whatever events are chosen, because none of them comes any more. It goes when the sign-in works, when
 * another one is saved, or when the server is removed.
 */
class RefusedNotice(
    private val refused: () -> Set<String>,
    private val told: () -> Set<String>,
    private val keep: (Set<String>) -> Unit,
    private val cancel: (String) -> Unit,
) {
    /** The server said no to the saved sign-in of [id], so it can be reached. */
    fun isRefused(id: String) = id in refused()

    /** After a check of [id]. [show] returns false when notifications aren't allowed: then the next check tries again. */
    @Synchronized
    fun tell(id: String, show: () -> Boolean) {
        if (id !in refused() || id in told()) return
        if (show()) keep(told() + id)
    }

    /** The sign-ins that are refused changed to [now]. */
    @Synchronized
    fun changed(now: Set<String>) {
        val gone = told() - now
        if (gone.isEmpty()) return
        keep(told() - gone)
        gone.forEach(cancel)
    }

    companion object {
        const val KEY = "told"

        fun key(id: String) = "$id:refused"
    }
}
