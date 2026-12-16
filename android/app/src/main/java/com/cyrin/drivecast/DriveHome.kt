package com.cyrin.drivecast

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
internal fun DriveHome(
    service: ProjectionService,
    state: ProjectionState,
    hostLabel: String,
    pending: Boolean,
    connect: () -> Unit,
    stop: () -> Unit,
    settings: () -> Unit,
    readQr: () -> Unit,
    livePreview: @Composable () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val running = state.carLifeRunning || state.contentRunning || state.outputRunning
    val busy = running || pending || state.connecting
    val online = state.connected || state.model == InstrumentModel.BROWSER && running
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text("READY FOR YOUR NEXT RIDE", color = colors.primary, fontSize = 10.sp,
            fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        Text(if (running) "一路，尽在眼前。" else "连接，即刻出发。",
            style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
        Text("你的车联桌面与随行屏幕", style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant)
    }
    Surface(shape = RoundedCornerShape(24.dp), color = Color(0xFF162641), contentColor = Color.White) {
        Column(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(
            Color(0xFF142B4C), Color(0xFF28335F), Color(0xFF293753))))
            .padding(22.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("DRIVE / CONNECT", fontSize = 11.sp, letterSpacing = 2.sp, color = Color(0xFFADBFE3))
                Surface(shape = CircleShape, color = Color(0xFF344566)) {
                    Row(Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(Modifier.size(6.dp).background(if (online) Color(0xFF9CE6C8) else Color(0xFFFFCA83), CircleShape))
                        Text(if (online) if (state.model == InstrumentModel.BROWSER) "接收已开启" else "仪表在线"
                            else if (pending) "正在寻找" else "待连接", fontSize = 11.sp)
                    }
                }
            }
            ConnectionArt(online, Modifier.fillMaxWidth().height(125.dp))
            Text(state.vehicleLabel.ifBlank { state.model.title.replace("（实验）", "") },
                style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Text(if (online) "${state.contentSettings.content.title} · 连接已就绪" else state.connection,
                color = Color(0xFFBDCDEA), style = MaterialTheme.typography.bodySmall)
            Button(onClick = if (busy) stop else connect,
                modifier = Modifier.fillMaxWidth().height(58.dp), shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFBDD4FF), contentColor = Color(0xFF172C51))) {
                Icon(if (busy) ImageVector.vectorResource(R.drawable.ic_stop_screen)
                    else Icons.Outlined.PlayArrow, null)
                Spacer(Modifier.width(10.dp))
                Text(if (busy) "停止投屏" else if (state.connected) "连接并投屏" else "连接",
                    fontWeight = FontWeight.Bold, fontSize = 17.sp)
            }
        }
    }
    if (state.model.isInstrument) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = readQr, enabled = !busy) {
                Icon(ImageVector.vectorResource(R.drawable.ic_feature_qr), null, tint = Color.Unspecified,
                    modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("扫描仪表二维码")
            }
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        HomeMetric("投屏内容", state.contentSettings.content.title, state.contentSettings.content.icon,
            state.contentSettings.content.accent, Modifier.weight(1f))
        HomeMetric(if (state.contentSettings.content == ProjectionContent.CARLIFE) "车联组件" else "接收设备",
            if (state.contentSettings.content == ProjectionContent.CARLIFE) hostLabel else state.model.title,
            ImageVector.vectorResource(R.drawable.ic_output_screen),
            Color(0xFF22B8D4), Modifier.weight(1f))
    }
    if (state.contentRunning) {
        ContentPreview(service, state)
        Text(state.contentStatus, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
    } else if (state.carLifeRunning) {
        Group("实时画面") { livePreview() }
    }
    if (!state.contentRunning && state.contentStatus.isNotBlank()) Text(state.contentStatus,
        style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
    if (state.model == InstrumentModel.BROWSER && state.browserUrl != null) {
        Surface(shape = RoundedCornerShape(16.dp), color = colors.secondaryContainer) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("浏览器接收地址", fontWeight = FontWeight.Bold)
                androidx.compose.foundation.text.selection.SelectionContainer { Text(state.browserUrl) }
                Text("接收设备与手机连接同一 Wi-Fi", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
    Surface(onClick = settings, shape = RoundedCornerShape(16.dp), color = colors.surface) {
        Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FeatureIcon(Icons.Outlined.Settings, Color(0xFF9D7CF5))
            Column(Modifier.weight(1f)) {
                Text("按你的方式出发", fontWeight = FontWeight.SemiBold)
                Text("连接设置、内容与消息通知", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            }
            Text("设置 →", color = colors.primary, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun HomeMetric(label: String, value: String, icon: ImageVector, accent: Color, modifier: Modifier) {
    Surface(modifier, shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            FeatureIcon(icon, accent, originalColors = label == "投屏内容")
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

@Composable
internal fun ContentPreview(service: ProjectionService, state: ProjectionState) {
    var picture by remember { mutableStateOf<android.graphics.Bitmap?>(null) }
    LaunchedEffect(service) {
        while (true) {
            // Compose may still submit the previous bitmap to the render thread this frame.
            picture = service.contentBitmap()
            delay(200)
        }
    }
    Box(Modifier.fillMaxWidth().aspectRatio(state.width.toFloat() / state.height.coerceAtLeast(1))
        .clip(RoundedCornerShape(18.dp)).background(Color(0xFF090F13)), contentAlignment = Alignment.Center) {
        picture?.let { Image(it.asImageBitmap(), "投屏内容预览", Modifier.fillMaxSize()) }
            ?: Text("正在准备画面", color = Color.White)
    }
}

@Composable
private fun ConnectionArt(connected: Boolean, modifier: Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val accent = Color(0xFFA7CAFF)
        drawCircle(accent.copy(alpha = .035f), w * .36f, Offset(w * .57f, h * .6f))
        drawCircle(accent.copy(alpha = .08f), w * .24f, Offset(w * .57f, h * .6f), style = Stroke(1.dp.toPx()))
        drawCircle(accent.copy(alpha = .12f), w * .17f, Offset(w * .57f, h * .6f), style = Stroke(1.dp.toPx()))
        val left = w * .27f
        val top = h * .13f
        drawRoundRect(Color(0xFF101D35), Offset(left, top), Size(w * .48f, h * .69f), CornerRadius(10.dp.toPx()))
        drawRoundRect(accent.copy(alpha = .8f), Offset(left, top), Size(w * .48f, h * .69f), CornerRadius(10.dp.toPx()), style = Stroke(1.5.dp.toPx()))
        val path = androidx.compose.ui.graphics.Path().apply {
            moveTo(w * .33f, h * .62f); lineTo(w * .43f, h * .62f)
            quadraticTo(w * .47f, h * .62f, w * .47f, h * .48f)
            lineTo(w * .47f, h * .43f); quadraticTo(w * .47f, h * .31f, w * .53f, h * .31f)
            lineTo(w * .65f, h * .31f)
        }
        drawPath(path, Brush.horizontalGradient(listOf(Color(0xFF8D8BF4), accent, Color(0xFF66DCC4))), style = Stroke(3.dp.toPx()))
        drawCircle(Color(0xFFE8BB83), 4.dp.toPx(), Offset(w * .65f, h * .31f))
        drawLine(accent.copy(alpha = .3f), Offset(w * .47f, h * .87f), Offset(w * .55f, h * .87f), 2.dp.toPx())
        drawCircle(if (connected) accent else Color(0xFFE8BB83), 3.dp.toPx(), Offset(w * .71f, h * .72f))
    }
}
