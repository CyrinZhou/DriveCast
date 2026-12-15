package com.example.carwithin

import org.junit.Assert.*
import org.junit.Test

class RideTelemetryTest {
    @Test fun accelerationUsesInterpolatedGpsCrossingTimesAndDiscardsStaleRuns() {
        val saved = mutableMapOf<Int, Double>()
        val timer = RideAcceleration(emptyMap()) { target, seconds -> saved[target] = seconds }
        timer.sample(0f, 1000)
        timer.sample(20f, 2000)
        timer.sample(40f, 3000)
        val thirty = timer.readings(3000).first { it.target == 30 }
        assertEquals(1.5, requireNotNull(thirty.seconds), 0.001)
        assertEquals(1.5, requireNotNull(saved[30]), 0.001)
        timer.sample(45f, 12_000)
        assertFalse(timer.readings(12_000).any { it.running })
    }

    @Test fun turnHintsOnlyAcceptActualDirectionsAndExpireByMonotonicTime() {
        val cue = requireNotNull(AmapNotice.parse("前方200米后右转进入人民路"))
        assertEquals(RideTurn.RIGHT, cue.turn)
        assertEquals(200, cue.distanceMeters)
        assertNull(AmapNotice.parse("剩余200米"))
        assertNull(AmapNotice.parse("导航结束"))
        assertTrue(rideDataFresh(100, 15_100, AMAP_NOTICE_TTL_MS))
        assertFalse(rideDataFresh(100, 15_101, AMAP_NOTICE_TTL_MS))
    }
}
