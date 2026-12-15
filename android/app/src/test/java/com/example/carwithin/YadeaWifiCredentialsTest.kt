package com.example.carwithin

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class YadeaWifiCredentialsTest {
    @Test fun derivesTheYadeaDefaultFromTheSsidSuffixAndBssid() {
        assertEquals("Yadea@C1:34:56:78:9A:BC", YadeaWifiCredentials.defaultPassword("AP YDABCDEF", "12:34:56:78:9a:bc"))
        assertEquals("Yadea@C1:AD:BE:EF:01:01", YadeaWifiCredentials.defaultPassword("AP_YD_001122", "de:ad:be:ef:01:23"))
        assertEquals("Yadea@C1:BB:CC:DD:EE:23", YadeaWifiCredentials.defaultPassword("AP YD123456", "aa:bb:cc:dd:ee:ff"))
    }

    @Test fun fallsBackToTheUppercaseBssidWhenTheSsidHasNoHexSuffix() {
        assertEquals("Yadea@AA:BB:CC:DD:EE:FF", YadeaWifiCredentials.defaultPassword("YD", "aa:bb:cc:dd:ee:ff"))
        assertNull(YadeaWifiCredentials.defaultPassword("AP YD123456", "unknown"))
        assertNull(YadeaWifiCredentials.defaultPassword("Home", "aa:bb:cc:dd:ee:ff"))
        assertNull(YadeaWifiCredentials.defaultPassword("AP YD123456", "02:00:00:00:00:00"))
    }

    @Test fun acceptsOnlyPlausibleWpaPassphrases() {
        assertTrue(YadeaWifiCredentials.valid("Yadea@C1:BB:CC:DD:EE:23"))
        assertTrue(YadeaWifiCredentials.valid("12345678"))
        assertFalse(YadeaWifiCredentials.valid("short"))
        assertFalse(YadeaWifiCredentials.valid("bad\npassword"))
        assertFalse(YadeaWifiCredentials.valid("éééééééé"))
    }
}
