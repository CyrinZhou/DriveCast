// SPDX-License-Identifier: AGPL-3.0-only
// Adapted from BanananaKK/YadaFlow.
package com.example.carwithin

// Timestamps are elapsedRealtime milliseconds, never wall time. A notification is an
// independent, text-only source. A phone GPS fix must never refresh its lifetime.
internal const val RIDE_GPS_TTL_MS = 5_000L
internal const val AMAP_NOTICE_TTL_MS = 15_000L

internal fun rideDataFresh(at: Long, now: Long, ttl: Long = RIDE_GPS_TTL_MS): Boolean =
    at >= 0 && now >= at && now - at <= ttl

internal enum class RideGuideMode(val title: String, val detail: String) {
    FREE("自由骑行", "未开启导航"),
    GPS("等待 GPS", "等待有效定位"),
    NOTICE("高德通知", "仅转向提示 · 无路线图"),
    ROUTE("内置导航", "高德路线"),
    MATCHING("确认位置", "正在匹配路线"),
    OFF_ROUTE("已偏航", "等待重新规划"),
    REROUTING("重新规划", "正在获取新路线"),
    ARRIVED("已到达", "本次路线已结束"),
}

internal data class RideGuideFrame(
    val mode: RideGuideMode = RideGuideMode.FREE,
    val cue: RideNavigationCue? = null,
) {
    val canDrawRoute get() = mode == RideGuideMode.ROUTE && (cue?.upcoming?.size ?: 0) >= 2
    fun canDrawTrail(count: Int) = mode == RideGuideMode.FREE && count >= 2
}
