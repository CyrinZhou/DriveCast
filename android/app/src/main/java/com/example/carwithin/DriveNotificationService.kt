package com.example.carwithin

import android.app.Notification
import android.content.ComponentName
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.os.SystemClock
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.text.TextUtils
import android.text.TextPaint
import androidx.core.app.NotificationManagerCompat

internal data class MessageSettings(
    val enabled: Boolean = false,
    val showBody: Boolean = true,
    val wechat: Boolean = true,
    val qq: Boolean = true,
    val work: Boolean = true,
    val sms: Boolean = true,
    val seconds: Int = 6,
) {
    fun accepts(packageName: String) = when {
        packageName.startsWith("com.tencent.mm") -> wechat
        packageName.startsWith("com.tencent.mobileqq") -> qq
        packageName.startsWith("com.tencent.wework") -> work
        packageName in setOf("com.android.mms", "com.google.android.apps.messaging", "com.coloros.mms") -> sms
        else -> false
    }

    fun save(context: Context) = prefs(context).edit().putBoolean("enabled", enabled)
        .putBoolean("body", showBody).putBoolean("wechat", wechat).putBoolean("qq", qq)
        .putBoolean("work", work).putBoolean("sms", sms).putInt("seconds", seconds).apply()

    companion object {
        private fun prefs(c: Context) = c.getSharedPreferences("message_projection", Context.MODE_PRIVATE)
        fun load(c: Context) = prefs(c).let { p -> MessageSettings(
            p.getBoolean("enabled", false), p.getBoolean("body", true), p.getBoolean("wechat", true),
            p.getBoolean("qq", true), p.getBoolean("work", true), p.getBoolean("sms", true),
            p.getInt("seconds", 6).coerceIn(3, 15),
        ) }
    }
}

internal data class ProjectedMessage(val key: String, val app: String, val title: String, val body: String, val at: Long)

/** Notification contents stay in memory; only explicit display preferences are stored. */
class DriveNotificationService : NotificationListenerService() {
    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val settings = MessageSettings.load(this)
        val n = sbn.notification
        if (sbn.packageName == "com.autonavi.minimap") {
            val text = listOf(Notification.EXTRA_TITLE, Notification.EXTRA_TEXT, Notification.EXTRA_BIG_TEXT)
                .mapNotNull { n.extras.getCharSequence(it)?.toString() }.joinToString(" ")
            navigation = AmapNotice.parse(text)?.let { it to SystemClock.elapsedRealtime() }
        }
        if (!settings.enabled || !settings.accepts(sbn.packageName) ||
            n.flags and (Notification.FLAG_ONGOING_EVENT or Notification.FLAG_GROUP_SUMMARY) != 0) return
        val extras = n.extras
        val title = (extras.getCharSequence(Notification.EXTRA_CONVERSATION_TITLE)
            ?: extras.getCharSequence(Notification.EXTRA_TITLE))?.toString().orEmpty().trim().take(100)
        val body = (extras.getCharSequence(Notification.EXTRA_BIG_TEXT)
            ?: extras.getCharSequence(Notification.EXTRA_TEXT)
            ?: extras.getCharSequenceArray(Notification.EXTRA_TEXT_LINES)?.lastOrNull())
            ?.toString().orEmpty().trim().take(300)
        if (title.isBlank() && body.isBlank()) return
        val app = when {
            sbn.packageName.startsWith("com.tencent.mm") -> "微信"
            sbn.packageName.startsWith("com.tencent.mobileqq") -> "QQ"
            sbn.packageName.startsWith("com.tencent.wework") -> "企业微信"
            else -> "短信"
        }
        val next = ProjectedMessage(sbn.key, app, title, body, SystemClock.elapsedRealtime())
        if (latest?.let { it.key == next.key && it.title == title && it.body == body } == true) return
        latest = next
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification) {
        if (latest?.key == sbn.key) latest = null
    }
    override fun onListenerDisconnected() { latest = null; navigation = null }

    companion object {
        @Volatile private var latest: ProjectedMessage? = null
        @Volatile private var navigation: Pair<RideNavigationCue, Long>? = null
        fun hasAccess(c: Context) = c.packageName in NotificationManagerCompat.getEnabledListenerPackages(c)
        fun requestRebind(c: Context) = requestRebind(ComponentName(c, DriveNotificationService::class.java))
        internal fun navigation() = navigation?.takeIf { SystemClock.elapsedRealtime() - it.second in 0..15_000 }?.first
        internal fun message(c: Context): ProjectedMessage? {
            val settings = MessageSettings.load(c)
            if (!settings.enabled || !hasAccess(c)) return null
            return latest?.takeIf {
                val accepts = when (it.app) { "微信" -> settings.wechat; "QQ" -> settings.qq
                    "企业微信" -> settings.work; "短信" -> settings.sms; else -> false }
                accepts && SystemClock.elapsedRealtime() - it.at in 0..settings.seconds * 1000L
            }
        }
    }
}

internal fun drawProjectedMessage(canvas: Canvas, context: Context, message: ProjectedMessage?) {
    if (message == null) return
    val settings = MessageSettings.load(context)
    val paint = TextPaint(Paint.ANTI_ALIAS_FLAG)
    val save = canvas.save()
    val scale = canvas.width / 800f
    canvas.scale(scale, scale)
    val width = 744f
    val height = 90f.coerceAtMost(canvas.height / scale - 16f)
    val bounds = RectF(28f, 12f, 28f + width, 12f + height)
    paint.color = Color.rgb(19, 32, 46)
    canvas.drawRoundRect(bounds, 14f, 14f, paint)
    paint.color = Color.rgb(104, 226, 200)
    canvas.drawRoundRect(RectF(28f, 25f, 32f, height), 2f, 2f, paint)
    paint.textSize = 18f
    paint.typeface = android.graphics.Typeface.DEFAULT_BOLD
    val title = TextUtils.ellipsize("${message.app} · ${message.title}".replace('\n', ' '), paint,
        width - 40f, TextUtils.TruncateAt.END)
    canvas.drawText(title.toString(), 48f, 43f, paint)
    paint.typeface = android.graphics.Typeface.DEFAULT
    paint.color = Color.WHITE
    paint.textSize = 19f
    val body = if (settings.showBody) message.body else "收到新消息"
    val text = TextUtils.ellipsize(body.replace('\n', ' '), paint, width - 40f, TextUtils.TruncateAt.END)
    canvas.drawText(text.toString(), 48f, 76f, paint)
    canvas.restoreToCount(save)
}
