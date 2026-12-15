package com.example.carwithin

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
internal fun SupportContent(coffee: Boolean, autoOpenAlipay: Boolean) {
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) { SupportInfo() }
}

@Composable
internal fun SupportInfo() {
    val context = LocalContext.current
    var message by remember { mutableStateOf<String?>(null) }
    Group("一起把体验做好") {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("${AppIdentity.NAME} · ${AppIdentity.ENGLISH_NAME}", fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleLarge)
            Text("连接、投屏或车型适配遇到问题，欢迎通过邮件反馈。请写明手机型号、Android 版本、仪表型号和复现步骤。",
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(AppIdentity.EMAIL, fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilledTonalButton(onClick = {
                    val uri = Uri.parse("mailto:${AppIdentity.EMAIL}?subject=" + Uri.encode("${AppIdentity.NAME} · 使用反馈"))
                    if (runCatching { context.startActivity(Intent(Intent.ACTION_SENDTO, uri)) }.isFailure)
                        message = "未找到邮件应用，可以复制邮箱后发送。"
                }) { Text("发送反馈") }
                TextButton(onClick = {
                    context.getSystemService(ClipboardManager::class.java)
                        .setPrimaryClip(ClipData.newPlainText("联系邮箱", AppIdentity.EMAIL))
                    message = "已复制邮箱"
                }) { Text("复制邮箱") }
            }
        }
    }
    Group("赞赏") {
        Text("赞赏入口暂未开放。你也可以通过反馈帮助改进体验。",
            Modifier.padding(20.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    message?.let { text -> AlertDialog(onDismissRequest = { message = null }, title = { Text("提示") },
        text = { Text(text) }, confirmButton = { TextButton(onClick = { message = null }) { Text("完成") } }) }
}
