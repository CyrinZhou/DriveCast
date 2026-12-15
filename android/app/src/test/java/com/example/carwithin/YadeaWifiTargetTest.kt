package com.example.carwithin

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class YadeaWifiTargetTest {
    @Test fun firstScanSelectsStrongestAndLeavesLaterReconnectPinned() {
        val nearby = YadeaWifiRecovery.Identity("AP YD_NEARBY", "11:22:33:44:55:66")
        val instrument = YadeaWifiRecovery.Identity("AP YD123456", "AA:BB:CC:DD:EE:FF")
        val selected = requireNotNull(YadeaWifiTarget.strongest(listOf(
            YadeaWifiTarget.Candidate(nearby, -63),
            YadeaWifiTarget.Candidate(instrument, -42),
        )))
        assertEquals(instrument, selected)

        val recovery = YadeaWifiRecovery()
        recovery.configure(selected, enabled = true)
        recovery.observed(visible = false)
        recovery.observed(visible = true)
        assertEquals(instrument, recovery.begin(0)?.target)
        assertNull(YadeaWifiTarget.strongest(emptyList()))
    }

    @Test fun savedInstrumentWinsWhenVisibleAndStrongestYadeaApIsFallback() {
        val saved = YadeaWifiRecovery.Identity("YD63254857ICM", "AA:BB:CC:DD:EE:FF")
        val replacement = YadeaWifiRecovery.Identity("YD63254857ICM", "11:22:33:44:55:66")
        val nearby = YadeaWifiRecovery.Identity("YD99999999ICM", "22:33:44:55:66:77")
        val candidates = listOf(
            YadeaWifiTarget.Candidate(replacement, -55),
            YadeaWifiTarget.Candidate(nearby, -35),
        )

        assertEquals(nearby, YadeaWifiTarget.preferredOrStrongest(candidates, saved))
        assertEquals(replacement, YadeaWifiTarget.preferredOrStrongest(candidates, replacement))
        assertTrue(DeviceCatalog.yadeaCandidate("YD63254857ICM"))
    }
}
