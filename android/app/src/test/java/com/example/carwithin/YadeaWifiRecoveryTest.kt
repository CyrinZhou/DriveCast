package com.example.carwithin

import org.junit.Assert.*
import org.junit.Test

class YadeaWifiRecoveryTest {
    private val target = YadeaWifiRecovery.Identity("AP YD123456", "AA:BB:CC:DD:EE:FF")

    @Test fun retriesOnlyAfterAnApReappearsOrTheUserRequestsRetry() {
        val recovery = YadeaWifiRecovery()
        recovery.configure(target, enabled = true)
        val first = requireNotNull(recovery.begin(0))
        assertNull(recovery.begin(1))
        assertTrue(recovery.failed(first))
        assertNull(recovery.begin(10_000))
        recovery.observed(visible = false)
        assertNull(recovery.begin(10_001))
        recovery.observed(visible = true)
        val second = requireNotNull(recovery.begin(10_002))
        assertTrue(recovery.isCurrent(second))
    }

    @Test fun lossAllowsBoundedDelayRetryAndStaleCallbacksAreIgnored() {
        val recovery = YadeaWifiRecovery()
        recovery.configure(target, enabled = true)
        val first = requireNotNull(recovery.begin(0))
        assertTrue(recovery.lost(first, 20))
        assertNull(recovery.begin(3_019))
        val second = requireNotNull(recovery.begin(3_020))
        assertFalse(recovery.failed(first))
        assertTrue(recovery.isCurrent(second))
    }

    @Test fun explicitRetryReleasesARequestDismissedByTheSystem() {
        val recovery = YadeaWifiRecovery()
        recovery.configure(target, enabled = true)
        val first = requireNotNull(recovery.begin(0))
        assertTrue(recovery.failed(first))
        assertNull(recovery.begin(100))
        recovery.retry()
        val second = requireNotNull(recovery.begin(101))
        assertTrue(recovery.isCurrent(second))
        assertFalse(recovery.failed(first))
    }

    @Test fun disablingOrSwitchingTargetInvalidatesPendingRequests() {
        val recovery = YadeaWifiRecovery()
        recovery.configure(target, enabled = true)
        val first = requireNotNull(recovery.begin(0))
        recovery.configure(target, enabled = false)
        assertFalse(recovery.isCurrent(first))
        recovery.configure(target.copy(bssid = "11:22:33:44:55:66"), enabled = true)
        assertFalse(recovery.failed(first))
        assertNotNull(recovery.begin(1))
    }

    @Test fun rememberingAssociatedTargetKeepsItsLossCallbackValid() {
        val recovery = YadeaWifiRecovery()
        recovery.configure(target, enabled = true)
        val attempt = requireNotNull(recovery.begin(0))
        assertTrue(recovery.succeeded(attempt))
        recovery.remember(target)
        assertTrue(recovery.isCurrent(attempt))
        assertTrue(recovery.lost(attempt, 100))
        assertNull(recovery.begin(3099))
        assertNotNull(recovery.begin(3100))
    }
}
