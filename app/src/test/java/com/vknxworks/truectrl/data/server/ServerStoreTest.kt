package com.vknxworks.truectrl.data.server

import android.content.SharedPreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

/** Saved servers and logins must survive a secure storage that fails, byte for byte. */
class ServerStoreTest {
    private class Box : SecretBox {
        var failing = 0
        var dead = setOf<String>()
        override fun encrypt(plain: String) = "new:$plain"
        override fun decrypt(encoded: String): Secret = when {
            encoded.isEmpty() -> Secret.Text("")
            failing > 0 -> { failing--; Secret.Unreadable(busy = true) }
            encoded.substringBefore(':') in dead -> Secret.Unreadable(busy = false)
            else -> Secret.Text(encoded.substringAfter(':'))
        }
        override fun isOld(encoded: String) = encoded.startsWith("old:")
        override fun pause() = Unit
    }

    private class Lock(override var isOpen: Boolean = true) : Sealer {
        override fun isSealed(plain: String) = plain.startsWith("<")
        override fun seal(plain: String) = if (isOpen) "<$plain" else null
        override fun open(sealed: String) = if (isOpen) sealed.removePrefix("<") else null
    }

    private val list = """[{"id":"a","name":"Home","url":"https://nas.example.org","auth":"API_KEY","username":"alice"}]"""
    private val map = mutableMapOf<String, Any?>("servers" to list, "secret_a_api_key" to "old:t1")
    private val box = Box()
    private val lock = Lock()
    private var seal = false
    private fun store() = ServerStore(FakePrefs(map), box, lock) { seal }

    @Test fun oneFailureAtTheStartChangesNothing() {
        val before = map.toMap()
        for (sealed in listOf(true, false)) {
            box.failing = 1
            assertThrows(StorageBusyException::class.java) { store().applySealing(sealed) }
            assertEquals(before, map)
        }
        box.failing = 1
        assertEquals("t1", store().secrets("a", wait = true).apiKey)
        box.failing = 2
        assertEquals(ServerSecrets(unreadable = true, busy = true), store().secrets("a", wait = true))
        assertEquals(before, map)
    }

    @Test fun aDeadKeyLeavesTheTokenAsItWas() {
        box.dead = setOf("old")
        val before = map.toMap()
        val s = store()
        s.applySealing(true)
        s.applySealing(false)
        assertEquals(before, map)
        assertEquals(ServerSecrets(unreadable = true), s.secrets("a"))
        assertEquals("Home", s.servers.value.single().name)
        // The key works again (another phone update): so does the token.
        box.dead = emptySet()
        assertEquals("t1", s.secrets("a").apiKey)
    }

    @Test fun anOldKeyIsReplacedWhileItStillWorks() {
        store().applySealing(false)
        assertEquals("new:t1", map["secret_a_api_key"])
    }

    @Test fun signingInAgainReplacesALostToken() {
        box.dead = setOf("old")
        store().saveSecrets("a", ServerSecrets("t2"))
        assertEquals("new:t2", map["secret_a_api_key"])
    }

    @Test fun aPasswordTakesTheKeysPlaceAndTheNtfyTokenIsSealedAlong() {
        val s = store()
        s.saveSecrets("a", ServerSecrets(password = "p1"))
        s.saveNtfyToken(" n1 ")
        s.applySealing(true)
        assertEquals(null, map["secret_a_api_key"])
        assertEquals("new:<p1", map["secret_a_password"])
        assertEquals("new:<n1", map["secret_ntfy_token"])
        assertEquals(ServerSecrets(password = "p1"), s.secrets("a"))
        assertEquals(Secret.Text("n1"), s.ntfyToken())
        seal = true
        lock.isOpen = false
        assertEquals(Secret.Locked, s.ntfyToken())
        assertThrows(LockedException::class.java) { s.saveNtfyToken("n2") }
        lock.isOpen = true
        box.failing = 2
        assertEquals(Secret.Unreadable(busy = true), s.ntfyToken())
        assertEquals("new:<n1", map["secret_ntfy_token"])
        s.saveNtfyToken("")
        assertFalse("secret_ntfy_token" in map)
        assertEquals(Secret.Text(""), s.ntfyToken())
    }

    @Test fun lockedNothingIsWritten() {
        val s = store()
        s.applySealing(true)
        assertEquals("new:<t1", map["secret_a_api_key"])
        seal = true
        lock.isOpen = false
        val before = map.toMap()
        assertEquals(ServerSecrets(), s.secrets("a"))
        assertThrows(LockedException::class.java) { s.saveSecrets("a", ServerSecrets("t2")) }
        assertThrows(LockedException::class.java) { s.applySealing(false) }
        assertEquals(before, map)
    }

    @Test fun aDamagedListIsSaidAndKept() {
        map["servers"] = "x$list"
        val s = store()
        assertTrue(s.damaged)
        assertTrue(s.servers.value.isEmpty())
        assertEquals("x$list", map["servers"])
        s.save(Server(id = "b", name = "New", url = "https://other.example.org", auth = AuthMethod.API_KEY, username = "alice"))
        assertFalse(s.damaged)
        assertEquals("x$list", map.entries.single { it.key.startsWith("servers_unreadable_") }.value)
        assertEquals("old:t1", map["secret_a_api_key"])
    }

    /** The settings file is made from [ServerStore.readable]: a damaged list is not "no servers". */
    @Test fun onlyAListThatWasReadIsExported() {
        assertEquals(listOf("a"), store().readable?.map { it.id })
        map["servers"] = "x$list"
        val s = store()
        assertEquals(null, s.readable)
        s.save(Server(id = "b", name = "New", url = "https://other.example.org", auth = AuthMethod.API_KEY, username = "alice"))
        assertEquals(listOf("b"), s.readable?.map { it.id })
        map.clear()
        assertEquals(emptyList<Server>(), store().readable)
    }

    /** With full storage: all of it or nothing, and it is said. */
    @Test fun whatCannotBeSavedChangesNothing() {
        val s = ServerStore(FakePrefs(map) { false }, box, lock) { seal }
        val before = map.toMap()
        val other = Server(id = "b", name = "New", url = "https://other.example.org", auth = AuthMethod.API_KEY, username = "alice")
        assertThrows(NotSavedException::class.java) { s.add(other, ServerSecrets("t2")) }
        assertThrows(NotSavedException::class.java) { s.save(other) }
        assertThrows(NotSavedException::class.java) { s.update("a") { it.copy(name = "Else") } }
        assertThrows(NotSavedException::class.java) { s.setActive("b") }
        assertThrows(NotSavedException::class.java) { s.remove("a") }
        assertEquals(before, map)
        assertEquals("Home", s.servers.value.single().name)
        assertEquals("a", s.activeId.value)
    }

    @Test fun aNewServerAndItsSignInAreSavedTogether() {
        val s = store()
        s.add(Server(id = "b", name = "New", url = "https://other.example.org", auth = AuthMethod.API_KEY, username = "alice"), ServerSecrets("t2"))
        assertEquals("b", s.activeId.value)
        assertEquals("t2", s.secrets("b").apiKey)
        assertEquals(listOf("a", "b"), store().servers.value.map { it.id })
        s.remove("b")
        assertEquals("a", s.activeId.value)
        assertFalse("secret_b_api_key" in map)
    }

    @Test fun withTheLastServerADamagedListGoesToo() {
        map["servers"] = "x$list"
        val s = store()
        val b = Server(id = "b", name = "New", url = "https://other.example.org", auth = AuthMethod.API_KEY, username = "alice")
        s.add(b, ServerSecrets("t2"))
        s.add(b.copy(id = "c"), ServerSecrets("t3"))
        s.remove("b")
        assertTrue(map.keys.any { it.startsWith("servers_unreadable_") })
        s.remove("c")
        assertFalse(map.keys.any { it.startsWith("servers_unreadable_") })
    }
}

private class FakePrefs(private val map: MutableMap<String, Any?>, private val saves: () -> Boolean = { true }) : SharedPreferences {
    override fun getAll() = map.toMap()
    override fun getString(k: String, d: String?) = map[k] as String? ?: d
    @Suppress("UNCHECKED_CAST")
    override fun getStringSet(k: String, d: Set<String>?) = map[k] as Set<String>? ?: d
    override fun getInt(k: String, d: Int) = d
    override fun getLong(k: String, d: Long) = map[k] as Long? ?: d
    override fun getFloat(k: String, d: Float) = d
    override fun getBoolean(k: String, d: Boolean) = d
    override fun contains(k: String) = k in map
    override fun registerOnSharedPreferenceChangeListener(l: SharedPreferences.OnSharedPreferenceChangeListener?) = Unit
    override fun unregisterOnSharedPreferenceChangeListener(l: SharedPreferences.OnSharedPreferenceChangeListener?) = Unit
    override fun edit() = object : SharedPreferences.Editor {
        val next = map.toMutableMap()
        private fun put(k: String, v: Any?) = apply { next[k] = v }
        override fun putString(k: String, v: String?) = put(k, v)
        override fun putStringSet(k: String, v: Set<String>?) = put(k, v)
        override fun putInt(k: String, v: Int) = put(k, v)
        override fun putLong(k: String, v: Long) = put(k, v)
        override fun putFloat(k: String, v: Float) = put(k, v)
        override fun putBoolean(k: String, v: Boolean) = put(k, v)
        override fun remove(k: String) = apply { next.remove(k) }
        override fun clear() = apply { next.clear() }
        override fun commit(): Boolean { if (!saves()) return false; map.clear(); map.putAll(next); return true }
        override fun apply() { commit() }
    }
}
