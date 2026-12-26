package com.vknxworks.truectrl.data.notify

import com.vknxworks.truectrl.R
import com.vknxworks.truectrl.data.api.TnError
import com.vknxworks.truectrl.data.server.AuthMethod
import com.vknxworks.truectrl.data.server.Server
import org.junit.Assert.assertEquals
import org.junit.Test

class UnreadTest {
    private val server = Server(id = "a", name = "Home", url = "http://127.0.0.1:1", auth = AuthMethod.PASSWORD)
    private val config = CheckConfig(NotifySettings(), 80, manyServers = false)

    private fun check(prev: CheckState, refused: Boolean, e: TnError = TnError.BadPassword()) =
        unread(server, config, prev, e, 1, refused, { "why" }) { id, _ -> "text $id" }

    @Test
    fun whatIsntMarkedKeepsItsMessage() {
        val r = check(CheckState(), refused = false, TnError.Unreachable(null))
        assertEquals(emptyList<Alert>(), r.post)
        assertEquals(listOf("text ${R.string.nt_unreachable}"), check(r.state, refused = false, TnError.Unreachable(null)).post.map { it.title })
        val no = check(CheckState(), refused = false)
        assertEquals(listOf("why"), no.post.map { it.text })
        assertEquals(emptyList<Alert>(), check(no.state, refused = false).post)
    }

    @Test
    fun aRefusalIsLeftToItsNoticeAndCantReachGoes() {
        val r = check(CheckState(active = setOf("a:unreachable"), unreachableCount = 3), refused = true)
        assertEquals(emptyList<Alert>(), r.post)
        assertEquals(setOf("a:unreachable"), r.cancel)
        assertEquals(emptySet<String>(), r.state.active)
        assertEquals(emptyList<Alert>(), check(r.state, refused = true).post)
    }
}
