package com.example.carwithin

import java.util.Locale

/** Reproduces the default AP passphrase format used by the public Yadea screen helper. */
internal object YadeaWifiCredentials {
    private val macPattern = Regex("(?:[0-9A-F]{2}:){5}[0-9A-F]{2}")
    private val hexPair = Regex("[0-9A-F]{2}")

    fun defaultPassword(ssid: String, bssid: String): String? {
        val normalizedSsid = ssid.uppercase(Locale.ROOT)
        val normalizedBssid = bssid.uppercase(Locale.ROOT)
        if (!DeviceCatalog.yadeaCandidate(ssid) || !normalizedBssid.matches(macPattern) ||
            normalizedBssid in setOf("02:00:00:00:00:00", "00:00:00:00:00:00", "FF:FF:FF:FF:FF:FF")) return null

        val parts = normalizedBssid.split(':')
        val suffixStart = normalizedSsid.length - 5
        val suffix = normalizedSsid.substringOrNull(suffixStart, suffixStart + 2)
        if (suffix?.matches(hexPair) == true) {
            return "Yadea@C1:${parts.subList(1, 5).joinToString(":")}:$suffix"
        }
        return "Yadea@$normalizedBssid"
    }

    fun password(ssid: String, bssid: String, secured: Boolean,
                 savedIdentity: YadeaWifiRecovery.Identity?, savedPassword: String?): String? {
        if (!secured) return ""
        if (savedIdentity?.matches(ssid, bssid) == true && savedPassword != null && valid(savedPassword))
            return savedPassword
        return defaultPassword(ssid, bssid)
    }

    fun valid(password: String) = password.length in 8..63 && password.all { it in ' '..'~' }

    private fun String.substringOrNull(start: Int, end: Int): String? =
        takeIf { start >= 0 && end <= length }?.substring(start, end)
}
