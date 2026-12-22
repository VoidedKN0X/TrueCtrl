package com.vknxworks.truectrl.data.server

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.InetAddress

/** Plain HTTP is only for servers on your own network: what counts as that. */
class PrivateHostsTest {
    private fun ip(s: String) = InetAddress.getByName(s)
    private val never: (String) -> List<InetAddress> = { error("no lookup expected for $it") }

    @Test
    fun privateAddresses() {
        for (a in listOf("127.0.0.1", "10.1.2.3", "172.16.0.1", "172.31.255.254", "192.168.0.1", "169.254.10.10", "100.64.0.1", "100.127.255.254", "::1", "fd12:3456:789a::1", "fe80::1"))
            assertTrue(a, PrivateHosts.isPrivateHost(a, never))
        assertTrue(PrivateHosts.isPrivateHost("[fd12:3456:789a::1]", never))
    }

    @Test
    fun publicAddresses() {
        for (a in listOf("203.0.113.5", "8.8.8.8", "172.32.0.1", "100.128.0.1", "100.63.255.255", "192.169.1.1", "2001:db8::1"))
            assertFalse(a, PrivateHosts.isPrivateHost(a, never))
    }

    @Test
    fun localNamesNeedNoLookup() {
        for (n in listOf("localhost", "nas", "router.lan", "pve.local", "box.home.arpa", "printer.internal", "fritz.box".let { "my.fritz.box" }))
            assertTrue(n, PrivateHosts.isPrivateHost(n, never))
    }

    @Test
    fun otherNamesGoByWhatTheyLookUpTo() {
        assertTrue(PrivateHosts.isPrivateHost("nas.example.org") { listOf(ip("192.168.0.20")) })
        assertFalse(PrivateHosts.isPrivateHost("nas.example.org") { listOf(ip("203.0.113.5")) })
        // One public address among them is enough to refuse.
        assertFalse(PrivateHosts.isPrivateHost("nas.example.org") { listOf(ip("192.168.0.20"), ip("203.0.113.5")) })
        // A name that can't be looked up is not known to be private.
        assertFalse(PrivateHosts.isPrivateHost("nas.example.org") { throw java.net.UnknownHostException(it) })
        assertFalse(PrivateHosts.isPrivateHost("nas.example.org") { emptyList() })
    }
}
