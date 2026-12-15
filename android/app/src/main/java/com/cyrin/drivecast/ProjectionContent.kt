package com.cyrin.drivecast

import android.content.Context
import android.content.SharedPreferences

/** The selected source is persisted; capture permission tokens are deliberately session-only. */
internal enum class ProjectionContent(val title: String, val detail: String) {
    CARLIFE("车联桌面", "Car+、CarWith 或百度 CarLife 的导航与音乐"),
    M_POWER("M Power 表盘", "实时 GPS 车速、骑行数据、音乐与 BMS"),
    IMAGE("图片", "选择一张图片，连接后自动显示"),
    VIDEO("视频", "循环播放选中的本地视频"),
    APPLICATION("应用 / 手机屏幕", "通过 Android 屏幕共享投送应用画面"),
    CAMERA("手机摄像头", "投送前置或后置摄像头的实时画面");
}

internal data class ContentSettings(
    val content: ProjectionContent = ProjectionContent.CARLIFE,
    val imageUri: String? = null,
    val imageName: String? = null,
    val videoUri: String? = null,
    val videoName: String? = null,
    val frontCamera: Boolean = false,
    val videoSound: Boolean = true,
    val dashboardLayout: RideLayout = RideLayout.COMMUTE,
    val dashboardAppearance: RideAppearance = RideAppearance.DARK,
) {
    fun missingMedia(): String? = when (content) {
        ProjectionContent.IMAGE -> if (imageUri.isNullOrBlank()) "请先在设置中选择图片" else null
        ProjectionContent.VIDEO -> if (videoUri.isNullOrBlank()) "请先在设置中选择视频" else null
        else -> null
    }

    fun save(prefs: SharedPreferences) {
        prefs.edit().putString("source", content.name)
            .putString("image_uri", imageUri).putString("image_name", imageName)
            .putString("video_uri", videoUri).putString("video_name", videoName)
            .putBoolean("front_camera", frontCamera).putBoolean("video_sound", videoSound)
            .putString("dashboard_layout", dashboardLayout.name)
            .putString("dashboard_appearance", dashboardAppearance.name).apply()
    }

    companion object {
        fun preferences(context: Context) = context.getSharedPreferences("projection_content", Context.MODE_PRIVATE)
        fun load(prefs: SharedPreferences) = ContentSettings(
            content = prefs.rideEnum("source", ProjectionContent.CARLIFE),
            imageUri = prefs.getString("image_uri", null), imageName = prefs.getString("image_name", null),
            videoUri = prefs.getString("video_uri", null), videoName = prefs.getString("video_name", null),
            frontCamera = prefs.getBoolean("front_camera", false), videoSound = prefs.getBoolean("video_sound", true),
            dashboardLayout = prefs.rideEnum("dashboard_layout", RideLayout.COMMUTE),
            dashboardAppearance = prefs.rideEnum("dashboard_appearance", RideAppearance.DARK),
        )
    }
}

internal object AppIdentity {
    const val NAME = "驰映"
    const val ENGLISH_NAME = "DriveCast"
    const val EMAIL = "cyrin.zhou@foxmail.com"
    const val REPOSITORY = "https://github.com/CyrinZhou/DriveCast"
    const val ISSUES = "$REPOSITORY/issues"
    const val USER_GUIDE = "$REPOSITORY/blob/master/docs/USER-GUIDE.md"
    const val SUPPORT = "$REPOSITORY/blob/master/docs/SUPPORT.md"
    const val DOUYIN = "https://v.douyin.com/WT3rs7PtbR4"
}
