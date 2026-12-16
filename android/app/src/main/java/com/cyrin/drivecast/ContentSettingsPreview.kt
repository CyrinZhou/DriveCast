package com.cyrin.drivecast

import android.graphics.Bitmap
import android.graphics.Canvas
import android.media.MediaMetadataRetriever
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private data class SettingsPreviewFrame(val bitmap: Bitmap? = null, val error: String? = null)

@Composable
internal fun ContentSettingsPreview(service: ProjectionService, state: ProjectionState, start: () -> Unit) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val settings = state.contentSettings
    val colors = MaterialTheme.colorScheme
    val live = state.contentRunning
    val busy = live || state.carLifeRunning || state.outputRunning || state.connecting
    val width = state.model.profile?.width() ?: 960
    val height = state.model.profile?.height() ?: 540
    val light = settings.dashboardAppearance.isLight(LocalConfiguration.current)
    val still by produceState(SettingsPreviewFrame(), settings, width, height, light, live) {
        value = SettingsPreviewFrame()
        if (!live) value = withContext(Dispatchers.Default) {
            runCatching {
                val original = when (settings.content) {
                    ProjectionContent.IMAGE -> settings.imageUri?.let { readContentImage(context, Uri.parse(it)) }
                    ProjectionContent.VIDEO -> settings.videoUri?.let { videoThumbnail(context, Uri.parse(it)) }
                    ProjectionContent.M_POWER -> dashboardPreview(context, settings, state.model, width, height, light)
                    else -> null
                }
                original?.let {
                    val transformed = transformContentFrame(it, settings.transform())
                    if (transformed !== it) it.recycle()
                    transformed
                }
            }.fold({ SettingsPreviewFrame(it) }, { SettingsPreviewFrame(error = it.message ?: "无法读取预览") })
        }
    }
    DisposableEffect(service, lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            val active = service.state.value
            if (event == Lifecycle.Event.ON_STOP && active.contentPreviewOnly &&
                active.contentSettings.content != ProjectionContent.APPLICATION) service.stopSelectedContent("预览已停止")
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }
    Group("内容预览") {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (live) ContentPreview(service, state)
            else Box(Modifier.fillMaxWidth().aspectRatio(width.toFloat() / height.coerceAtLeast(1))
                .clip(RoundedCornerShape(14.dp)).background(Color(0xFF0C1220)), contentAlignment = Alignment.Center) {
                if (still.bitmap != null) Image(still.bitmap!!.asImageBitmap(), "${settings.content.title}预览", Modifier.fillMaxSize())
                else Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    FeatureIcon(settings.content.icon, settings.content.accent, originalColors = true)
                    Text(when (settings.content) {
                        ProjectionContent.IMAGE -> "选择图片后查看预览"
                        ProjectionContent.VIDEO -> "选择视频后查看预览"
                        ProjectionContent.CAMERA -> "开启预览，查看摄像头画面"
                        ProjectionContent.APPLICATION -> "授权屏幕共享后查看实际画面"
                        else -> "正在准备预览"
                    }, color = Color(0xFFD4DFF0), fontWeight = FontWeight.Medium)
                }
            }
            still.error?.let { Text(it, color = colors.error, style = MaterialTheme.typography.bodySmall) }
            Text(when {
                live && !state.contentPreviewOnly -> "当前投屏的实时画面"
                state.contentPreviewOnly -> "本机实时预览 · ${state.contentStatus}"
                settings.content == ProjectionContent.M_POWER -> "布局预览使用示例读数；连接后显示真实 GPS 与电池数据。"
                settings.content == ProjectionContent.VIDEO -> "当前显示视频首帧，可播放预览；预览静音。"
                settings.content == ProjectionContent.APPLICATION -> "每次预览需要 Android 共享授权；预览结束后释放共享。"
                else -> "预览与投屏使用相同画面方向。"
            }, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            if (state.contentPreviewOnly) {
                FilledTonalButton(onClick = { service.stopSelectedContent("预览已停止") }) { Text("停止预览") }
            } else if (settings.content in setOf(ProjectionContent.VIDEO, ProjectionContent.CAMERA, ProjectionContent.APPLICATION)) {
                FilledTonalButton(onClick = start, enabled = !busy && settings.missingMedia() == null) {
                    Text(if (settings.content == ProjectionContent.VIDEO) "播放预览" else "开始预览")
                }
            }
        }
    }
}

private fun videoThumbnail(context: android.content.Context, uri: Uri): Bitmap {
    val retriever = MediaMetadataRetriever()
    try {
        retriever.setDataSource(context, uri)
        val w = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)?.toIntOrNull() ?: 960
        val h = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)?.toIntOrNull() ?: 540
        val scale = minOf(1f, 1280f / maxOf(w, h).coerceAtLeast(1))
        return checkNotNull(if (android.os.Build.VERSION.SDK_INT >= 27)
            retriever.getScaledFrameAtTime(0, MediaMetadataRetriever.OPTION_CLOSEST,
                (w * scale).toInt().coerceAtLeast(2), (h * scale).toInt().coerceAtLeast(2))
        else retriever.getFrameAtTime(0, MediaMetadataRetriever.OPTION_CLOSEST)) { "无法读取视频预览，请重新选择文件" }
    } finally { retriever.release() }
}

private fun dashboardPreview(context: android.content.Context, settings: ContentSettings, model: InstrumentModel,
                             width: Int, height: Int, light: Boolean): Bitmap {
    val reading = RideDashboardReading(28f, 28f, 135f, 4, 36, 86, 12.64, 1996L, 42.6f, 22.8,
        emptyList(), null, BmsReading(percent = 78, volts = 74.0, amps = 24.0, remaining = 31.2,
            capacity = 40.0, temperature = 32.0), null)
    val config = RideDashboardSettings(appearance = settings.dashboardAppearance, dialFont = RideDialFont.HEAVY)
        .withPreset(settings.dashboardLayout)
    return Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).also {
        RideDashboardRenderer(context).drawTheme(Canvas(it), reading, config, light, model, width.toFloat(), height.toFloat())
    }
}
