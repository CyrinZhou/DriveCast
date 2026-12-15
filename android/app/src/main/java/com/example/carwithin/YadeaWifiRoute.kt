package com.example.carwithin

import java.net.Inet4Address
import java.net.InetAddress

/** Resolves the AP peer from Android routes, with Yadea's documented default as a fallback. */
internal object YadeaWifiRoute {
    data class LocalAddress(val address: Inet4Address, val prefixLength: Int)
    data class RouteAddress(val local: Inet4Address, val remote: Inet4Address)

    private val yadeaDefault by lazy { parse("192.168.7.1") }

    fun resolve(
        localAddresses: List<LocalAddress>,
        defaultGateways: List<Inet4Address>,
        isYadeaNetwork: Boolean,
    ): RouteAddress? {
        for (gateway in defaultGateways) {
            localAddresses.firstOrNull { it.address != gateway && sameSubnet(it.address, gateway, it.prefixLength) }
                ?.let { return RouteAddress(it.address, gateway) }
        }
        if (!isYadeaNetwork) return null
        val peer = yadeaDefault
        // YadaFlow resolves the same AP using a fixed /24, since some Android vendor ROMs
        // publish a host route (/32) for Wi-Fi specifier networks in LinkProperties.
        return localAddresses.firstOrNull { it.address != peer && sameSubnet(it.address, peer, 24) }
            ?.let { RouteAddress(it.address, peer) }
    }

    private fun sameSubnet(local: Inet4Address, remote: Inet4Address, prefix: Int): Boolean {
        if (prefix !in 0..32) return false
        val first = local.address
        val second = remote.address
        for (index in first.indices) {
            val bits = (prefix - index * 8).coerceIn(0, 8)
            val mask = if (bits == 0) 0 else (0xff shl (8 - bits)) and 0xff
            if (((first[index].toInt() and 0xff) xor (second[index].toInt() and 0xff)) and mask != 0)
                return false
        }
        return true
    }

    private fun parse(value: String): Inet4Address = InetAddress.getByAddress(
        value.split('.').map { it.toInt().toByte() }.toByteArray(),
    ) as Inet4Address
}
