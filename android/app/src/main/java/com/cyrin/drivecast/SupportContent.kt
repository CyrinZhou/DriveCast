package com.cyrin.drivecast

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@Composable
internal fun SupportContent() {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)) { SupportInfo() }
}

private enum class SupportCode(val title: String, @param:DrawableRes val image: Int, val fileName: String, val app: String) {
    ALIPAY("支付宝收款码", R.drawable.support_alipay, "Alipay", "支付宝"),
    WECHAT("微信赞赏码", R.drawable.support_wechat_appreciation, "WeChat-Appreciation", "微信"),
    DOUYIN("抖音码", R.drawable.support_douyin, "Douyin", "抖音"),
}

@Composable
internal fun SupportInfo() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var message by remember { mutableStateOf<String?>(null) }
    var preview by rememberSaveable { mutableStateOf<SupportCode?>(null) }
    var pendingSave by rememberSaveable { mutableStateOf<SupportCode?>(null) }
    var saving by remember { mutableStateOf(false) }
    fun save(code: SupportCode) {
        if (saving) return
        saving = true
        scope.launch {
            val result = withContext(Dispatchers.IO) { runCatching { saveSupportCode(context, code) } }
            saving = false
            message = if (result.isSuccess) "已保存到相册 Pictures/DriveCast，可在${code.app}扫一扫中从相册选择。"
                else "保存失败，请稍后重试。"
        }
    }
    val storagePermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        val code = pendingSave
        pendingSave = null
        if (granted && code != null) save(code)
        else if (!granted) message = "保存到相册需要存储权限，可在应用权限中开启后重试。"
    }
    fun requestSave(code: SupportCode) {
        if (Build.VERSION.SDK_INT <= 28 &&
            context.checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            pendingSave = code
            storagePermission.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
        } else save(code)
    }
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
            TextButton(onClick = {
                if (runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(AppIdentity.ISSUES))) }.isFailure)
                    message = "未找到浏览器，可以通过邮件反馈。"
            }) { Text("GitHub 问题反馈") }
        }
    }
    Group("关注作者") {
        Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("在抖音关注 Cyrin，了解驰映的适配进展与使用演示。",
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Image(painterResource(SupportCode.DOUYIN.image), "Cyrin 的抖音码",
                Modifier.widthIn(max = 280.dp).fillMaxWidth().aspectRatio(1f)
                    .clickable(onClickLabel = "查看抖音码原图") { preview = SupportCode.DOUYIN },
                contentScale = ContentScale.Fit)
            Button(onClick = {
                if (runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(AppIdentity.DOUYIN))) }.isFailure)
                    message = "未找到可打开链接的应用，可以保存抖音码后识别。"
            }) { Text("打开抖音关注") }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = { preview = SupportCode.DOUYIN }) { Text("查看抖音码") }
                FilledTonalButton(onClick = { requestSave(SupportCode.DOUYIN) }, enabled = !saving) { Text("保存抖音码") }
            }
        }
    }
    Group("赞赏") {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
            Text("感谢支持 Cyrin。赞赏自愿，反馈同样能帮助驰映持续改进。",
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            SupportCode.entries.filter { it != SupportCode.DOUYIN }.forEachIndexed { index, code ->
                if (index > 0) HorizontalDivider()
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(code.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Image(painterResource(code.image), code.title,
                        Modifier.widthIn(max = 280.dp).fillMaxWidth().aspectRatio(1f).background(Color.White)
                            .clickable(onClickLabel = "查看${code.title}原图") { preview = code },
                        contentScale = ContentScale.Fit)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = { preview = code }) { Text("查看原图") }
                        FilledTonalButton(onClick = { requestSave(code) }, enabled = !saving) {
                            Text("保存${code.title}")
                        }
                    }
                }
            }
        }
    }
    preview?.let { code ->
        AlertDialog(onDismissRequest = { preview = null }, title = { Text(code.title) },
            text = { Image(painterResource(code.image), "${code.title}原图",
                Modifier.fillMaxWidth().aspectRatio(1f).background(Color.White), contentScale = ContentScale.Fit) },
            confirmButton = { TextButton(onClick = { requestSave(code) }, enabled = !saving) { Text("保存到相册") } },
            dismissButton = { TextButton(onClick = { preview = null }) { Text("关闭") } })
    }
    message?.let { text -> AlertDialog(onDismissRequest = { message = null }, title = { Text("提示") },
        text = { Text(text) }, confirmButton = { TextButton(onClick = { message = null }) { Text("完成") } }) }
}

// Copy the supplied JPEG bytes without resizing or re-encoding the payment codes.
@android.annotation.SuppressLint("ResourceType")
@Suppress("DEPRECATION")
private fun saveSupportCode(context: Context, code: SupportCode) {
    val name = "DriveCast-${code.fileName}-${System.currentTimeMillis()}.jpg"
    if (Build.VERSION.SDK_INT < 29) {
        val folder = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "DriveCast")
        check(folder.isDirectory || folder.mkdirs())
        val file = File(folder, name)
        try {
            context.resources.openRawResource(code.image).use { input -> file.outputStream().use { input.copyTo(it) } }
            MediaScannerConnection.scanFile(context, arrayOf(file.path), arrayOf("image/jpeg"), null)
        } catch (failure: Exception) {
            file.delete()
            throw failure
        }
        return
    }
    val resolver = context.contentResolver
    val values = ContentValues().apply {
        put(MediaStore.Images.Media.DISPLAY_NAME, name)
        put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
        put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/DriveCast")
        put(MediaStore.Images.Media.IS_PENDING, 1)
    }
    val item = checkNotNull(resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values))
    try {
        checkNotNull(resolver.openOutputStream(item)).use { output ->
            context.resources.openRawResource(code.image).use { it.copyTo(output) }
        }
        values.clear()
        values.put(MediaStore.Images.Media.IS_PENDING, 0)
        check(resolver.update(item, values, null, null) == 1)
    } catch (failure: Exception) {
        resolver.delete(item, null, null)
        throw failure
    }
}
