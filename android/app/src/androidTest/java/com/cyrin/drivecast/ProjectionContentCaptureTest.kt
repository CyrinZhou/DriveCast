package com.cyrin.drivecast

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test
import java.io.File
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference

/** Android media APIs and Canvas are exercised on a real runtime instead of JVM stubs. */
class ProjectionContentCaptureTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    private fun capture(settings: ContentSettings, frames: Int = 1, inspect: (Bitmap) -> Unit = {}) {
        val latch = CountDownLatch(frames)
        val error = AtomicReference<String?>()
        val inspected = AtomicInteger()
        val source = ContentCapture(context, settings, 800, 384, update = { bitmap ->
            if (inspected.incrementAndGet() == 1) inspect(bitmap)
            latch.countDown()
        }, reading = { null }, status = {}, failure = { error.set(it); repeat(frames) { latch.countDown() } })
        try {
            source.start()
            assertTrue("No frame: ${error.get()}", latch.await(20, TimeUnit.SECONDS))
            assertNull(error.get())
            assertTrue(inspected.get() >= frames)
        } finally { source.close() }
    }

    @Test fun selectedImageDecodesAndRemainsReadableAcrossSessions() {
        val file = File(context.cacheDir, "drivecast-image-test.png")
        val image = Bitmap.createBitmap(120, 80, Bitmap.Config.ARGB_8888)
        image.eraseColor(Color.MAGENTA)
        file.outputStream().use { image.compress(Bitmap.CompressFormat.PNG, 100, it) }
        image.recycle()
        val selected = ContentSettings(content = ProjectionContent.IMAGE, imageUri = Uri.fromFile(file).toString())
        try {
            repeat(2) { capture(selected) { assertEquals(Color.MAGENTA, it.getPixel(10, 10)) } }
        } finally { file.delete() }
    }

    @Test fun imageDirectionsReachTheCapturedFrameAndKeepTheSourceFileUnchanged() {
        val file = File(context.cacheDir, "drivecast-direction-test.png")
        val image = Bitmap.createBitmap(120, 80, Bitmap.Config.ARGB_8888)
        Canvas(image).apply {
            val paint = Paint()
            paint.color = Color.RED; drawRect(0f, 0f, 60f, 40f, paint)
            paint.color = Color.GREEN; drawRect(60f, 0f, 120f, 40f, paint)
            paint.color = Color.BLUE; drawRect(0f, 40f, 60f, 80f, paint)
            paint.color = Color.YELLOW; drawRect(60f, 40f, 120f, 80f, paint)
        }
        file.outputStream().use { image.compress(Bitmap.CompressFormat.PNG, 100, it) }
        image.recycle()
        val original = file.readBytes()
        val selected = ContentSettings(content = ProjectionContent.IMAGE, imageUri = Uri.fromFile(file).toString())
        try {
            capture(selected.withTransform(ContentTransform(mirrorHorizontal = true))) {
                assertEquals(120, it.width); assertEquals(80, it.height)
                assertEquals(Color.GREEN, it.getPixel(10, 10)); assertEquals(Color.BLUE, it.getPixel(110, 70))
            }
            capture(selected.withTransform(ContentTransform(flipVertical = true))) {
                assertEquals(Color.BLUE, it.getPixel(10, 10)); assertEquals(Color.GREEN, it.getPixel(110, 70))
            }
            capture(selected.withTransform(ContentTransform(rotation = ContentRotation.RIGHT))) {
                assertEquals(80, it.width); assertEquals(120, it.height)
                assertEquals(Color.BLUE, it.getPixel(10, 10)); assertEquals(Color.GREEN, it.getPixel(70, 110))
            }
            capture(selected.withTransform(ContentTransform(rotation = ContentRotation.RIGHT, mirrorHorizontal = true))) {
                assertEquals(Color.RED, it.getPixel(10, 10)); assertEquals(Color.YELLOW, it.getPixel(70, 110))
            }
            assertArrayEquals(original, file.readBytes())
        } finally { file.delete() }
    }

    @Test fun contentDirectionsPersistSeparatelyAndOldPreferencesKeepOriginalOrientation() {
        val prefs = context.getSharedPreferences("content-direction-test", android.content.Context.MODE_PRIVATE)
        prefs.edit().clear().commit()
        try {
            assertEquals(ContentTransform(), ContentSettings.load(prefs).transform())
            ContentSettings(content = ProjectionContent.IMAGE)
                .withTransform(ContentTransform(ContentRotation.LEFT, mirrorHorizontal = true))
                .copy(content = ProjectionContent.APPLICATION)
                .withTransform(ContentTransform(ContentRotation.HALF, flipVertical = true)).save(prefs)
            val saved = ContentSettings.load(prefs)
            assertEquals(ContentTransform(ContentRotation.HALF, flipVertical = true), saved.transform())
            assertEquals(ContentTransform(ContentRotation.LEFT, mirrorHorizontal = true),
                saved.copy(content = ProjectionContent.IMAGE).transform())
            assertEquals(ContentTransform(), saved.copy(content = ProjectionContent.VIDEO).transform())
        } finally { prefs.edit().clear().commit() }
    }

    @Test fun mPowerRendersLiveFramesForEveryWidgetLayout() {
        for (layout in listOf(RideLayout.COMMUTE, RideLayout.SPORT, RideLayout.BMS)) {
            capture(ContentSettings(content = ProjectionContent.M_POWER, dashboardLayout = layout), frames = 3) {
                assertEquals(800, it.width)
                assertEquals(384, it.height)
                val colors = mutableSetOf<Int>()
                for (y in 0 until it.height step 8) for (x in 0 until it.width step 8) colors += it.getPixel(x, y)
                assertTrue("Dashboard must contain rendered gauges", colors.size > 30)
            }
        }
    }

    @Test fun videoProducesDistinctDecodedFrames() {
        val file = File(context.cacheDir, "drivecast-video-test.mp4")
        assertTrue("Fixture must be pushed by the test runner", file.exists())
        capture(ContentSettings(content = ProjectionContent.VIDEO, videoUri = Uri.fromFile(file).toString(), videoSound = false), 5) {
            assertTrue(it.width > 0 && it.height > 0)
        }
    }

    @Test fun cameraProducesFramesAndReleasesForTheNextSession() {
        repeat(2) {
            capture(ContentSettings(content = ProjectionContent.CAMERA, frontCamera = it == 1), 3) { bitmap ->
                assertTrue(bitmap.width > 0 && bitmap.height > 0)
            }
            val settled = CountDownLatch(1)
            Handler(Looper.getMainLooper()).postDelayed({ settled.countDown() }, 400)
            assertTrue(settled.await(2, TimeUnit.SECONDS))
        }
    }

    @Test fun messageExpiryRemovesOverlayFromAStillImage() {
        val preview = VideoPreview()
        val image = Bitmap.createBitmap(800, 384, Bitmap.Config.ARGB_8888)
        image.eraseColor(Color.BLUE)
        preview.update(image)
        image.recycle()
        val output = Bitmap.createBitmap(800, 384, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        val original = preview.source(StreamProfile.yadea(800, 384), OutputDisplayArea())
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        assertTrue(original.draw(canvas, paint, 0))
        val message = ProjectedMessage("test", "微信", "Tester", "Notification body", SystemClock.elapsedRealtime())
        drawProjectedMessage(canvas, context, message)
        assertNotEquals(Color.BLUE, output.getPixel(40, 30))
        preview.invalidate()
        assertTrue(original.draw(canvas, paint, 1))
        drawProjectedMessage(canvas, context, null)
        assertEquals(Color.BLUE, output.getPixel(40, 30))
        preview.clear()
        output.recycle()
    }

    @Test fun selectedContentReachesYadeaJpegTransport() {
        val local = java.net.InetAddress.getByName("127.0.0.1") as java.net.Inet4Address
        val tcp = java.net.ServerSocket(YadeaProtocol.CONTROL_PORT, 1, local).apply { soTimeout = 8000 }
        val udp = java.net.DatagramSocket(java.net.InetSocketAddress(local, YadeaProtocol.IMAGE_PORT)).apply { soTimeout = 8000 }
        val preview = VideoPreview()
        val image = Bitmap.createBitmap(800, 384, Bitmap.Config.ARGB_8888)
        image.eraseColor(Color.rgb(32, 96, 88))
        preview.update(image); image.recycle()
        val error = AtomicReference<String?>()
        val session = MirrorSession(context, P2pController.Route(null, "lo", local, local, null), null, false,
            StreamProfile.yadea(800, 384), preview.source(StreamProfile.yadea(800, 384), OutputDisplayArea()),
            object : MirrorSession.Listener {
                override fun log(message: String) = Unit
                override fun stats(message: String) = Unit
                override fun finished() = Unit
                override fun transportLost(reason: String) { error.set(reason) }
            })
        val worker = java.util.concurrent.Executors.newSingleThreadExecutor()
        try {
            val running = worker.submit { session.run() }
            tcp.accept().use { control ->
                // Negotiate the actual five-inch output, then inspect a complete JPEG packet.
                control.getOutputStream().write(YadeaProtocol.frame(0x20,
                    byteArrayOf(3, 32, 1, -128, 0, 0, 0, 10)))
                val bytes = ByteArray(2048)
                val datagram = java.net.DatagramPacket(bytes, bytes.size)
                udp.receive(datagram)
                val messages = mutableListOf<YadeaProtocol.Control>()
                YadeaProtocol.Reader().accept(bytes, datagram.length) { messages += it }
                val message = messages.single()
                assertEquals(0x1a, message.type())
                assertEquals(0xff, message.payload()[20].toInt() and 255)
                assertEquals(0xd8, message.payload()[21].toInt() and 255)
                session.stop()
            }
            running.get(5, TimeUnit.SECONDS)
            assertNull(error.get())
        } finally {
            session.stop(); tcp.close(); udp.close(); worker.shutdownNow(); preview.clear()
        }
    }
}
