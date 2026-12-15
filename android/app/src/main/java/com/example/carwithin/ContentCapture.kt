package com.example.carwithin

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ImageFormat
import android.graphics.Matrix
import android.graphics.PixelFormat
import android.graphics.Rect
import android.graphics.YuvImage
import android.hardware.camera2.*
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.media.Image
import android.media.ImageReader
import android.media.MediaPlayer
import android.media.MediaMetadataRetriever
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.net.Uri
import android.os.BatteryManager
import android.os.Handler
import android.os.HandlerThread
import android.os.SystemClock
import java.io.ByteArrayOutputStream

/** Owns one non-CarLife source. The transport consumes the same VideoPreview as before. */
internal class ContentCapture(
    private val context: Context,
    private val settings: ContentSettings,
    private val width: Int,
    private val height: Int,
    private val update: (Bitmap) -> Unit,
    private val reading: () -> BmsReading?,
    private val status: (String) -> Unit,
    private val failure: (String) -> Unit,
) {
    private val thread = HandlerThread("DriveCastSource").apply { start() }
    private val worker = Handler(thread.looper)
    @Volatile private var closed = false
    private var reader: ImageReader? = null
    private var projection: MediaProjection? = null
    private var display: VirtualDisplay? = null
    private var player: MediaPlayer? = null
    private var movie: MediaMetadataRetriever? = null
    private var camera: CameraDevice? = null
    private var cameraSession: CameraCaptureSession? = null
    private var frameAt = 0L
    private var cameraRotation = 0
    private var dashboardBitmap: Bitmap? = null
    private val location = context.getSystemService(LocationManager::class.java)
    private var previousLocation: Location? = null
    private var currentLocation: Location? = null
    private var receivedLocationAt = 0L
    private var meters = 0.0
    private var peak = 0f
    private var peakPower: Int? = null
    private var peakCurrent: Double? = null
    private val began = SystemClock.elapsedRealtime()
    private val music = RideNowPlaying(context)
    private val acceleration = RideAcceleration(emptyMap()) { _, _ -> }
    private val fixes = object : LocationListener {
        override fun onLocationChanged(fix: Location) {
            if (closed || !fix.hasAccuracy() || fix.accuracy > 60f ||
                (SystemClock.elapsedRealtimeNanos() - fix.elapsedRealtimeNanos) !in 0..10_000_000_000L) return
            val speed = if (fix.hasSpeed()) fix.speed.coerceAtLeast(0f) * 3.6f else null
            currentLocation?.let { old ->
                val distance = old.distanceTo(fix)
                val seconds = (fix.elapsedRealtimeNanos - old.elapsedRealtimeNanos) / 1e9
                if (seconds in 0.01..10.0 && distance in 0f..(seconds * 60 + 5).toFloat() &&
                    speed != null && speed > 2f) meters += distance
            }
            previousLocation = currentLocation
            currentLocation = Location(fix)
            receivedLocationAt = SystemClock.elapsedRealtime()
            speed?.let { peak = maxOf(peak, it); acceleration.sample(it, receivedLocationAt) }
        }
        override fun onProviderEnabled(provider: String) = Unit
        override fun onProviderDisabled(provider: String) = Unit
    }

    fun start(resultCode: Int = Activity.RESULT_CANCELED, resultData: Intent? = null) {
        worker.post {
            if (closed) return@post
            runCatching {
                when (settings.content) {
                    ProjectionContent.M_POWER -> startDashboard()
                    ProjectionContent.IMAGE -> startImage()
                    ProjectionContent.VIDEO -> startVideo()
                    ProjectionContent.APPLICATION -> startProjection(resultCode, checkNotNull(resultData) { "请先允许屏幕共享" })
                    ProjectionContent.CAMERA -> startCamera()
                    ProjectionContent.CARLIFE -> error("车联桌面使用 CarLife 连接")
                }
            }.onFailure { if (!closed) failure(it.message ?: "投屏内容启动失败") }
        }
    }

    private fun publish(bitmap: Bitmap) {
        if (!closed) update(bitmap)
    }

    private fun startImage() {
        val uri = Uri.parse(checkNotNull(settings.imageUri) { "请先选择图片" })
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri).use { BitmapFactory.decodeStream(it, null, options) }
        check(options.outWidth > 0 && options.outHeight > 0) { "无法读取所选图片" }
        var sample = 1
        while (maxOf(options.outWidth, options.outHeight) / sample > 2048) sample *= 2
        val image = context.contentResolver.openInputStream(uri).use {
            BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
        } ?: error("无法解码所选图片")
        publish(image)
        image.recycle()
        status("图片已就绪")
    }

    private fun rgbaReader(w: Int, h: Int): ImageReader = ImageReader.newInstance(w, h, PixelFormat.RGBA_8888, 3).also { next ->
        reader = next
        next.setOnImageAvailableListener({ source ->
            val image = runCatching { source.acquireLatestImage() }.getOrNull() ?: return@setOnImageAvailableListener
            image.use {
                if (closed || SystemClock.elapsedRealtime() - frameAt < 90) return@use
                frameAt = SystemClock.elapsedRealtime()
                runCatching {
                    val plane = image.planes[0]
                    val strideWidth = plane.rowStride / plane.pixelStride
                    val padded = Bitmap.createBitmap(strideWidth, image.height, Bitmap.Config.ARGB_8888)
                    plane.buffer.rewind()
                    val source = plane.buffer
                    val needed = padded.byteCount
                    if (source.remaining() >= needed) padded.copyPixelsFromBuffer(source)
                    else {
                        val aligned = java.nio.ByteBuffer.allocateDirect(needed)
                        aligned.put(source); aligned.rewind()
                        padded.copyPixelsFromBuffer(aligned)
                    }
                    val cropped = Bitmap.createBitmap(padded, 0, 0, image.width, image.height)
                    publish(cropped)
                    if (cropped !== padded) cropped.recycle()
                    padded.recycle()
                }.onFailure { if (!closed) failure("无法读取画面：${it.message}") }
            }
        }, worker)
    }

    private fun startVideo() {
        val uri = Uri.parse(checkNotNull(settings.videoUri) { "请先选择视频" })
        // An RGBA ImageReader is not a supported output for every hardware video decoder.
        // Decode bounded frames directly, as the helper's software fallback does.
        val decoder = MediaMetadataRetriever().also { movie = it; it.setDataSource(context, uri) }
        val duration = decoder.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull()
            ?.takeIf { it > 0 } ?: error("无法读取视频时长")
        val videoW = decoder.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)?.toIntOrNull() ?: width
        val videoH = decoder.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)?.toIntOrNull() ?: height
        val scale = minOf(1f, 1280f / maxOf(videoW, videoH).coerceAtLeast(1))
        val w = (videoW * scale).toInt().coerceAtLeast(2)
        val h = (videoH * scale).toInt().coerceAtLeast(2)
        if (settings.videoSound) player = MediaPlayer().apply {
            setDataSource(context, uri); isLooping = true
            setOnPreparedListener { if (!closed) it.start() }
            setOnErrorListener { _, _, _ -> true }
            prepareAsync()
        }
        val start = SystemClock.elapsedRealtime()
        worker.post(object : Runnable {
            override fun run() {
                if (closed) return
                val now = SystemClock.elapsedRealtime()
                val at = (player?.takeIf { runCatching { it.isPlaying }.getOrDefault(false) }?.currentPosition?.toLong()
                    ?: (now - start)) % duration
                runCatching {
                    val frame = if (android.os.Build.VERSION.SDK_INT >= 27)
                        decoder.getScaledFrameAtTime(at * 1000, MediaMetadataRetriever.OPTION_CLOSEST, w, h)
                    else decoder.getFrameAtTime(at * 1000, MediaMetadataRetriever.OPTION_CLOSEST)
                    checkNotNull(frame) { "无法解码所选视频" }
                    publish(frame)
                    frame.recycle()
                }.onFailure { if (!closed) failure("视频读取失败：${it.message}"); return }
                worker.postDelayed(this, (100 - (SystemClock.elapsedRealtime() - now)).coerceAtLeast(1))
            }
        })
        status("视频循环播放中")
    }

    private fun startProjection(resultCode: Int, data: Intent) {
        val manager = context.getSystemService(MediaProjectionManager::class.java)
        val target = rgbaReader(width, height)
        projection = checkNotNull(manager.getMediaProjection(resultCode, data)) { "系统未允许屏幕共享" }.also { source ->
            source.registerCallback(object : MediaProjection.Callback() {
                override fun onStop() { if (!closed) failure("屏幕共享已由系统停止") }
                override fun onCapturedContentResize(w: Int, h: Int) {
                    if (closed || w <= 0 || h <= 0) return
                    val scale = minOf(1f, 1280f / maxOf(w, h))
                    val rw = ((w * scale).toInt() and -2).coerceAtLeast(2)
                    val rh = ((h * scale).toInt() and -2).coerceAtLeast(2)
                    val old = reader
                    val replacement = rgbaReader(rw, rh)
                    display?.surface = replacement.surface
                    display?.resize(rw, rh, context.resources.displayMetrics.densityDpi)
                    old?.close()
                }
            }, worker)
            display = source.createVirtualDisplay("DriveCast application", width, height,
                context.resources.displayMetrics.densityDpi, DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
                target.surface, null, worker)
        }
        status("应用画面共享中")
    }

    @Suppress("MissingPermission", "DEPRECATION")
    private fun startCamera() {
        check(context.checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) { "请先允许摄像头权限" }
        val manager = context.getSystemService(CameraManager::class.java)
        val facing = if (settings.frontCamera) CameraCharacteristics.LENS_FACING_FRONT else CameraCharacteristics.LENS_FACING_BACK
        val id = manager.cameraIdList.firstOrNull {
            manager.getCameraCharacteristics(it).get(CameraCharacteristics.LENS_FACING) == facing
        } ?: error("没有找到所选摄像头")
        val characteristics = manager.getCameraCharacteristics(id)
        cameraRotation = characteristics.get(CameraCharacteristics.SENSOR_ORIENTATION) ?: 0
        val sizes = characteristics.get(CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP)
            ?.getOutputSizes(ImageFormat.YUV_420_888).orEmpty()
        val size = sizes.filter { it.width <= 1280 && it.height <= 960 }.maxByOrNull { it.width * it.height }
            ?: sizes.minByOrNull { it.width * it.height } ?: error("摄像头没有可用的输出尺寸")
        val target = ImageReader.newInstance(size.width, size.height, ImageFormat.YUV_420_888, 3)
        reader = target
        target.setOnImageAvailableListener({ source ->
            val image = runCatching { source.acquireLatestImage() }.getOrNull() ?: return@setOnImageAvailableListener
            image.use {
                if (closed || SystemClock.elapsedRealtime() - frameAt < 90) return@use
                frameAt = SystemClock.elapsedRealtime()
                runCatching { cameraBitmap(image) }.onSuccess { bitmap ->
                    publish(bitmap); bitmap.recycle()
                }.onFailure { if (!closed) failure("摄像头画面读取失败：${it.message}") }
            }
        }, worker)
        manager.openCamera(id, object : CameraDevice.StateCallback() {
            override fun onOpened(device: CameraDevice) {
                if (closed) { device.close(); return }
                camera = device
                device.createCaptureSession(listOf(target.surface), object : CameraCaptureSession.StateCallback() {
                    override fun onConfigured(session: CameraCaptureSession) {
                        if (closed) { session.close(); return }
                        cameraSession = session
                        runCatching {
                            session.setRepeatingRequest(device.createCaptureRequest(CameraDevice.TEMPLATE_PREVIEW).apply {
                                addTarget(target.surface)
                                set(CaptureRequest.CONTROL_AF_MODE, CaptureRequest.CONTROL_AF_MODE_CONTINUOUS_VIDEO)
                            }.build(), null, worker)
                        }.onFailure { failure("无法启动摄像头：${it.message}") }
                        status("摄像头投屏中")
                    }
                    override fun onConfigureFailed(session: CameraCaptureSession) { if (!closed) failure("摄像头输出配置失败") }
                }, worker)
            }
            override fun onDisconnected(device: CameraDevice) { device.close(); if (!closed) failure("摄像头已断开") }
            override fun onError(device: CameraDevice, error: Int) { device.close(); if (!closed) failure("摄像头不可用（$error）") }
        }, worker)
    }

    private fun cameraBitmap(image: Image): Bitmap {
        val w = image.width
        val h = image.height
        val nv21 = ByteArray(w * h * 3 / 2)
        fun copy(plane: Image.Plane, pw: Int, ph: Int, offset: Int, step: Int) {
            val buffer = plane.buffer
            val base = buffer.position()
            for (y in 0 until ph) for (x in 0 until pw)
                nv21[offset + (y * pw + x) * step] = buffer.get(base + y * plane.rowStride + x * plane.pixelStride)
        }
        copy(image.planes[0], w, h, 0, 1)
        copy(image.planes[2], w / 2, h / 2, w * h, 2)
        copy(image.planes[1], w / 2, h / 2, w * h + 1, 2)
        val bytes = ByteArrayOutputStream()
        check(YuvImage(nv21, ImageFormat.NV21, w, h, null).compressToJpeg(Rect(0, 0, w, h), 80, bytes))
        val array = bytes.toByteArray()
        val bitmap = checkNotNull(BitmapFactory.decodeByteArray(array, 0, array.size))
        if (cameraRotation == 0 && !settings.frontCamera) return bitmap
        val matrix = Matrix().apply { postRotate(cameraRotation.toFloat()); if (settings.frontCamera) postScale(-1f, 1f) }
        return Bitmap.createBitmap(bitmap, 0, 0, w, h, matrix, true).also { if (it !== bitmap) bitmap.recycle() }
    }

    @Suppress("MissingPermission")
    private fun startDashboard() {
        val renderer = RideDashboardRenderer(context)
        val configuration = RideDashboardSettings(appearance = settings.dashboardAppearance, dialFont = RideDialFont.HEAVY)
            .withPreset(settings.dashboardLayout)
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).also { dashboardBitmap = it }
        music.setEnabled(true)
        if (context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            runCatching { location.requestLocationUpdates(LocationManager.GPS_PROVIDER, 500, 0f, fixes, worker.looper) }
            runCatching { location.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 1000, 0f, fixes, worker.looper) }
        }
        worker.post(object : Runnable {
            override fun run() {
                if (closed) return
                val now = SystemClock.elapsedRealtime()
                val fix = currentLocation?.takeIf { now - receivedLocationAt in 0..5000 }
                val speed = fix?.takeIf { it.hasSpeed() }?.speed?.times(3.6f)
                val seconds = (now - began) / 1000
                val bms = reading()
                bms?.watts?.let { peakPower = maxOf(peakPower ?: it, it) }
                bms?.amps?.let { peakCurrent = maxOf(peakCurrent ?: kotlin.math.abs(it), kotlin.math.abs(it)) }
                val cue = if (DriveNotificationService.hasAccess(context)) DriveNotificationService.navigation() else null
                val reading = RideDashboardReading(speed, speed ?: 0f,
                    fix?.takeIf { it.hasBearing() }?.bearing, fix?.accuracy?.toInt(), fix?.takeIf { it.hasAltitude() }?.altitude?.toInt(),
                    context.getSystemService(BatteryManager::class.java).getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY).takeIf { it in 0..100 },
                    meters / 1000, seconds, peak, if (seconds > 0) meters / seconds * 3.6 else 0.0,
                    acceleration.readings(now), cue, bms, music.track, peakPower = peakPower, peakCurrent = peakCurrent,
                    guideMode = if (cue != null) RideGuideMode.NOTICE else if (fix == null) RideGuideMode.GPS else RideGuideMode.FREE)
                runCatching {
                    renderer.drawTheme(Canvas(bitmap), reading, configuration, configuration.appearance.isLight(context.resources.configuration),
                        InstrumentModel.YADEA_FIVE, width.toFloat(), height.toFloat())
                    publish(bitmap)
                }.onFailure { if (!closed) failure("表盘绘制失败：${it.message}"); return }
                worker.postDelayed(this, 100)
            }
        })
        status("M Power 表盘运行中")
    }

    fun close() {
        if (closed) return
        closed = true
        music.setEnabled(false)
        worker.post {
            runCatching { location.removeUpdates(fixes) }
            runCatching { cameraSession?.close() }; cameraSession = null
            runCatching { camera?.close() }; camera = null
            runCatching { player?.release() }; player = null
            runCatching { movie?.release() }; movie = null
            runCatching { display?.release() }; display = null
            runCatching { projection?.stop() }; projection = null
            runCatching { reader?.close() }; reader = null
            dashboardBitmap?.recycle(); dashboardBitmap = null
            thread.quitSafely()
        }
    }
}
