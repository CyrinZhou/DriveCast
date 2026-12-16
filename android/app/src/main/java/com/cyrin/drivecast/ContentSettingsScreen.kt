package com.cyrin.drivecast

import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
internal fun ContentSettingsScreen(service: ProjectionService, state: ProjectionState,
                                   preview: () -> Unit, battery: () -> Unit,
                                   carLifeSettings: @Composable () -> Unit) {
    val context = LocalContext.current
    var fileError by remember { mutableStateOf<String?>(null) }
    val current = state.contentSettings
    val enabled = !state.carLifeRunning && !state.contentRunning && !state.outputRunning
    DisposableEffect(service) {
        onDispose { if (service.state.value.contentPreviewOnly) service.stopSelectedContent("预览已停止") }
    }
    fun selectFile(uri: Uri?, video: Boolean) {
        if (uri == null) return
        val retained = runCatching {
            context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }.isSuccess
        val name = runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use {
                if (it.moveToFirst()) it.getString(0) else null
            }
        }.getOrNull() ?: uri.lastPathSegment.orEmpty()
        if (!retained) {
            service.record("所选文件不能保留读取权限，请选择本地文件")
            fileError = "所选文件无法保留读取权限，请从本地存储重新选择。"
            return
        }
        fileError = null
        service.updateContentSettings(if (video) current.copy(videoUri = uri.toString(), videoName = name)
            else current.copy(imageUri = uri.toString(), imageName = name))
    }
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { selectFile(it, false) }
    val videoPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { selectFile(it, true) }
    Text("选择连接时自动投送的内容", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
    Text("选好内容后，首页连接即可投屏。预览和画面方向在这里调整。",
        color = MaterialTheme.colorScheme.onSurfaceVariant)
    fileError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
    Group("连接时投屏") {
        ProjectionContent.entries.forEachIndexed { index, content ->
            if (index > 0) Rule()
            Row(Modifier.fillMaxWidth().clickable(enabled = enabled) {
                service.updateContentSettings(current.copy(content = content))
            }.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FeatureIcon(content.icon, content.accent, enabled, originalColors = true)
                Column(Modifier.weight(1f)) {
                    Text(content.title, fontWeight = FontWeight.SemiBold)
                    Text(content.detail, style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                RadioButton(current.content == content, onClick = {
                    service.updateContentSettings(current.copy(content = content))
                }, enabled = enabled)
            }
        }
    }
    if (current.content != ProjectionContent.CARLIFE) {
        ContentSettingsPreview(service, state, preview)
    }
    when (current.content) {
        ProjectionContent.CARLIFE -> carLifeSettings()
        ProjectionContent.IMAGE -> Group("图片文件") {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(current.imageName ?: "尚未选择图片")
                FilledTonalButton(onClick = { imagePicker.launch(arrayOf("image/*")) }, enabled = enabled) { Text("选择图片") }
            }
        }
        ProjectionContent.VIDEO -> Group("视频文件") {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(current.videoName ?: "尚未选择视频")
                FilledTonalButton(onClick = { videoPicker.launch(arrayOf("video/*")) }, enabled = enabled) { Text("选择视频") }
                PreferenceSwitch("手机播放视频声音", current.videoSound, enabled) {
                    service.updateContentSettings(current.copy(videoSound = it))
                }
                Text("视频循环播放，声音从手机输出。", style = MaterialTheme.typography.bodySmall)
            }
        }
        ProjectionContent.M_POWER -> {
            Group("M Power 布局") {
                RideLayout.entries.filter { it != RideLayout.CUSTOM }.forEach { layout ->
                    Row(Modifier.fillMaxWidth().clickable(enabled = enabled) {
                        service.updateContentSettings(current.copy(dashboardLayout = layout))
                    }.padding(12.dp)) {
                        Text(layout.label, Modifier.weight(1f))
                        RadioButton(current.dashboardLayout == layout, onClick = {
                            service.updateContentSettings(current.copy(dashboardLayout = layout))
                        }, enabled = enabled)
                    }
                }
            }
            Group("表盘外观") {
                Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RideAppearance.entries.forEach { appearance ->
                        FilterChip(current.dashboardAppearance == appearance, onClick = {
                            service.updateContentSettings(current.copy(dashboardAppearance = appearance))
                        }, label = { Text(appearance.label) }, enabled = enabled)
                    }
                }
                Text("车速来自手机 GPS，BMS 数据来自已配对电池。授权通知访问后可显示音乐与高德转向提示。",
                    Modifier.padding(16.dp), style = MaterialTheme.typography.bodySmall)
            }
        }
        ProjectionContent.CAMERA -> Group("摄像头") {
            PreferenceSwitch("使用前置摄像头", current.frontCamera, enabled) {
                service.updateContentSettings(current.copy(frontCamera = it))
            }
        }
        ProjectionContent.APPLICATION -> Group {
            Text("点击首页连接后，在 Android 共享弹窗中选择应用或整个屏幕。每次新建共享会话均需系统确认。",
                Modifier.padding(18.dp), style = MaterialTheme.typography.bodyMedium)
        }
    }
    if (current.content != ProjectionContent.CARLIFE) {
        val transform = current.transform()
        Group("画面方向") {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("顺时针旋转", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ContentRotation.entries.forEach { rotation ->
                        FilterChip(transform.rotation == rotation, onClick = {
                            service.updateContentSettings(current.withTransform(transform.copy(rotation = rotation)))
                        }, enabled = enabled, label = { Text(rotation.label) })
                    }
                }
            }
            Rule()
            PreferenceSwitch("左右镜像", transform.mirrorHorizontal, enabled) {
                service.updateContentSettings(current.withTransform(transform.copy(mirrorHorizontal = it)))
            }
            Rule()
            PreferenceSwitch("上下翻转", transform.flipVertical, enabled) {
                service.updateContentSettings(current.withTransform(transform.copy(flipVertical = it)))
            }
            Text("按内容类型分别保存。预览与实际投屏使用相同方向，切换到其他内容互不影响。",
                Modifier.padding(16.dp), style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
    Group("叠加与数据") {
        Setting(ImageVector.vectorResource(R.drawable.ic_feature_battery),
            androidx.compose.ui.graphics.Color(0xFF22B994), "电池与 BMS", "连接、卡片与骑行数据",
            originalIconColors = true, onClick = battery)
    }
}

@Composable
internal fun MessageSettingsScreen() {
    val context = LocalContext.current
    var settings by remember { mutableStateOf(MessageSettings.load(context)) }
    var refresh by remember { mutableIntStateOf(0) }
    val access = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { refresh++ }
    fun update(value: MessageSettings) { value.save(context); settings = value }
    val allowed = remember(refresh) { DriveNotificationService.hasAccess(context) }
    Group("仪表消息") {
        PreferenceSwitch("接收消息提醒", settings.enabled) { update(settings.copy(enabled = it)) }
        Rule()
        PreferenceSwitch("显示消息正文", settings.showBody) { update(settings.copy(showBody = it)) }
        Text("消息仅用于本机仪表显示，不上传、不保存聊天记录。关闭正文后只提示收到新消息。",
            Modifier.padding(16.dp), style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        FilledTonalButton(onClick = {
            access.launch(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        }, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            Text(if (allowed) "通知访问已授权 · 管理" else "授权通知访问")
        }
    }
    Group("接收应用") {
        PreferenceSwitch("微信", settings.wechat) { update(settings.copy(wechat = it)) }
        Rule()
        PreferenceSwitch("QQ", settings.qq) { update(settings.copy(qq = it)) }
        Rule()
        PreferenceSwitch("企业微信", settings.work) { update(settings.copy(work = it)) }
        Rule()
        PreferenceSwitch("短信", settings.sms) { update(settings.copy(sms = it)) }
    }
    Group("提醒时长") {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(3, 6, 10).forEach { seconds ->
                FilterChip(settings.seconds == seconds, onClick = { update(settings.copy(seconds = seconds)) }, label = { Text("$seconds 秒") })
            }
        }
    }
}

@Composable
internal fun PreferenceSwitch(label: String, checked: Boolean, enabled: Boolean = true, update: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f))
        Switch(checked, update, enabled = enabled)
    }
}
