package com.vknxworks.truectrl.data.server

import java.net.Inet4Address
import java.net.Inet6Address
import java.net.InetAddress

/**
 * Tells a server on your own network (home, VPN) from one on the internet. Plain http is only accepted for the
 * first kind: there, the password and access token would otherwise cross the internet unencrypted.
 */
object PrivateHosts {
    /** Loopback, the private IPv4 ranges, carrier-grade NAT (Tailscale and other VPNs), link-local, and IPv6 unique-local. */
    fun isPrivateAddress(a: InetAddress): Boolean {
        if (a.isLoopbackAddress || a.isSiteLocalAddress || a.isLinkLocalAddress) return true
        val b = a.address
        return when (a) {
            // 100.64.0.0/10
            is Inet4Address -> (b[0].toInt() and 0xff) == 100 && (b[1].toInt() and 0xc0) == 64
            // fc00::/7
            is Inet6Address -> (b[0].toInt() and 0xfe) == 0xfc
            else -> false
        }
    }

    /** The address [host] is written as, when it is an IP address and not a name (no lookup is made). */
    fun literal(host: String): InetAddress? {
        val h = host.trim().removePrefix("[").removeSuffix("]")
        val v4 = Regex("""\d{1,3}(\.\d{1,3}){3}""").matches(h)
        val v6 = h.contains(':') && h.all { it.isLetterOrDigit() || it == ':' || it == '.' || it == '%' }
        return if (v4 || v6) runCatching { InetAddress.getByName(h) }.getOrNull() else null
    }

    /** Names that only exist on a local network. */
    fun isLocalName(host: String): Boolean {
        val h = host.trim().trimEnd('.').lowercase()
        if (h.isEmpty()) return false
        return h == "localhost" || !h.contains('.') ||
            listOf(".local", ".lan", ".home", ".internal", ".home.arpa", ".localdomain", ".fritz.box").any { h.endsWith(it) }
    }

    /**
     * Whether [host] is on your own network: a private address, a local-only name, or a name that looks up to
     * private addresses only ([lookup] is the system's by default). Makes a DNS lookup for other names: call it
     * off the main thread.
     */
    fun isPrivateHost(host: String, lookup: (String) -> List<InetAddress> = { InetAddress.getAllByName(it).toList() }): Boolean {
        literal(host)?.let { return isPrivateAddress(it) }
        if (isLocalName(host)) return true
        val all = runCatching { lookup(host.trim()) }.getOrDefault(emptyList())
        return all.isNotEmpty() && all.all(::isPrivateAddress)
    }
}
