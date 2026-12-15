package com.example.carwithin

/** Chooses the strongest candidate once; recovery pins the resulting complete SSID/BSSID identity. */
internal object YadeaWifiTarget {
    data class Candidate(val identity: YadeaWifiRecovery.Identity, val level: Int)

    fun strongest(candidates: Collection<Candidate>): YadeaWifiRecovery.Identity? =
        candidates.maxByOrNull { it.level }?.identity

    /** Prefer the saved instrument while it is visible, then recover from a changed AP identity. */
    fun preferredOrStrongest(
        candidates: Collection<Candidate>,
        preferred: YadeaWifiRecovery.Identity?,
    ): YadeaWifiRecovery.Identity? = preferred?.let { target ->
        candidates.firstOrNull { it.identity == target }?.identity
    } ?: strongest(candidates)
}
