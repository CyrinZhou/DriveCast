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

internal enum class ContentRotation(val degrees: Int, val label: String) {
    NONE(0, "原始"), RIGHT(90, "90°"), HALF(180, "180°"), LEFT(270, "270°");
}

/** Applied after source orientation, so mirrors always refer to the displayed axes. */
internal data class ContentTransform(
    val rotation: ContentRotation = ContentRotation.NONE,
    val mirrorHorizontal: Boolean = false,
    val flipVertical: Boolean = false,
)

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
    val transforms: Map<ProjectionContent, ContentTransform> = emptyMap(),
) {
    fun transform(): ContentTransform = transforms[content] ?: ContentTransform()

    fun withTransform(value: ContentTransform): ContentSettings = copy(transforms = transforms + (content to value))

    fun missingMedia(): String? = when (content) {
        ProjectionContent.IMAGE -> if (imageUri.isNullOrBlank()) "请先在设置中选择图片" else null
        ProjectionContent.VIDEO -> if (videoUri.isNullOrBlank()) "请先在设置中选择视频" else null
        else -> null
    }

    fun save(prefs: SharedPreferences) {
        val edit = prefs.edit().putString("source", content.name)
            .putString("image_uri", imageUri).putString("image_name", imageName)
            .putString("video_uri", videoUri).putString("video_name", videoName)
            .putBoolean("front_camera", frontCamera).putBoolean("video_sound", videoSound)
            .putString("dashboard_layout", dashboardLayout.name)
            .putString("dashboard_appearance", dashboardAppearance.name)
        ProjectionContent.entries.filter { it != ProjectionContent.CARLIFE }.forEach { source ->
            val value = transforms[source] ?: ContentTransform()
            edit.putString("rotation_${source.name}", value.rotation.name)
                .putBoolean("mirror_${source.name}", value.mirrorHorizontal)
                .putBoolean("flip_${source.name}", value.flipVertical)
        }
        edit.apply()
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
            transforms = ProjectionContent.entries.filter { it != ProjectionContent.CARLIFE }.associateWith { source ->
                ContentTransform(prefs.rideEnum("rotation_${source.name}", ContentRotation.NONE),
                    prefs.getBoolean("mirror_${source.name}", false), prefs.getBoolean("flip_${source.name}", false))
            },
        )
    }
}

internal object AppIdentity {
    const val NAME = "DriveCast"
    const val EMAIL = "cyrin.zhou@foxmail.com"
    const val REPOSITORY = "https://github.com/CyrinZhou/DriveCast"
    const val ISSUES = "$REPOSITORY/issues"
    const val USER_GUIDE = "$REPOSITORY/blob/master/docs/USER-GUIDE.md"
    const val SUPPORT = "$REPOSITORY/blob/master/docs/SUPPORT.md"
    const val DOUYIN = "https://v.douyin.com/WT3rs7PtbR4"
}
