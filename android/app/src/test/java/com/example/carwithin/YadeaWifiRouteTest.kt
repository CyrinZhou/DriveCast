package com.example.carwithin

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.net.Inet4Address
import java.net.InetAddress

class YadeaWifiRouteTest {
    private fun ip(text: String) = InetAddress.getByName(text) as Inet4Address

    @Test fun usesReportedDefaultGatewayWhenItSharesTheApSubnet() {
        val local = ip("192.168.7.23")
        val gateway = ip("192.168.7.1")
        val route = YadeaWifiRoute.resolve(
            listOf(YadeaWifiRoute.LocalAddress(local, 24)), listOf(gateway), isYadeaNetwork = true,
        )
        assertEquals(YadeaWifiRoute.RouteAddress(local, gateway), route)
    }

    @Test fun usesYadeaDefaultAddressWhenAndroidOmitsTheGatewayRoute() {
        val local = ip("192.168.7.23")
        val route = YadeaWifiRoute.resolve(
            listOf(YadeaWifiRoute.LocalAddress(local, 24)), emptyList(), isYadeaNetwork = true,
        )
        assertEquals(YadeaWifiRoute.RouteAddress(local, ip("192.168.7.1")), route)
    }

    @Test fun recognizesYadeaApWhenAndroidPublishesHostPrefix() {
        val local = ip("192.168.7.23")
        val route = YadeaWifiRoute.resolve(
            listOf(YadeaWifiRoute.LocalAddress(local, 32)), emptyList(), isYadeaNetwork = true,
        )
        assertEquals(YadeaWifiRoute.RouteAddress(local, ip("192.168.7.1")), route)
    }

    @Test fun doesNotApplyYadeaFallbackOutsideItsSubnetOrToOtherBrands() {
        assertNull(YadeaWifiRoute.resolve(
            listOf(YadeaWifiRoute.LocalAddress(ip("192.168.8.23"), 24)), emptyList(), isYadeaNetwork = true,
        ))
        assertNull(YadeaWifiRoute.resolve(
            listOf(YadeaWifiRoute.LocalAddress(ip("192.168.7.23"), 24)), emptyList(), isYadeaNetwork = false,
        ))
    }
}
