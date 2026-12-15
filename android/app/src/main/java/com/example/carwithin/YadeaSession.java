package com.example.carwithin;

// SPDX-License-Identifier: AGPL-3.0-only
import android.graphics.*;
import android.os.SystemClock;
import java.io.*;
import java.net.*;

/** Independent JPEG path: CarLife's decoded frame source is rendered at the negotiated size. */
final class YadeaSession {
    private final P2pController.Route route;
    private final StreamProfile profile;
    private final MirrorSession.FrameSource source;
    private final MirrorSession.Listener listener;
    private final Socket control = new Socket();
    private volatile DatagramSocket video;
    private volatile boolean stopped;
    private volatile boolean remoteEnded;

    YadeaSession(P2pController.Route route, StreamProfile profile, MirrorSession.FrameSource source, MirrorSession.Listener listener) {
        this.route = route; this.profile = profile; this.source = source; this.listener = listener;
    }
    void stop() {
        stopped = true;
        // Wake the reader, then let the worker send NAV_END. A deadline closes blocked writes.
        if (control.isConnected() && !control.isClosed()) {
            try { control.shutdownInput(); } catch (IOException ignored) {}
            new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(this::closeControl, 200);
        } else closeControl();
        DatagramSocket socket = video;
        if (socket != null) socket.close();
    }
    private void closeControl() { try { control.close(); } catch (IOException ignored) {} }
    void run() {
        Bitmap bitmap = null;
        String failure = null;
        try {
            if (stopped) return;
            video = new DatagramSocket(null);
            if (route.network() != null) { route.network().bindSocket(control); route.network().bindSocket(video); }
            control.bind(new InetSocketAddress(route.local(), 0));
            video.bind(new InetSocketAddress(route.local(), 0));
            control.connect(new InetSocketAddress(route.remote(), YadeaProtocol.CONTROL_PORT), 3000);
            video.connect(route.remote(), YadeaProtocol.IMAGE_PORT);
            control.setTcpNoDelay(true); control.setSoTimeout(20);
            OutputStream output = control.getOutputStream(); InputStream input = control.getInputStream();
            output.write(YadeaProtocol.startup());
            YadeaProtocol.Reader parser = new YadeaProtocol.Reader();
            YadeaProtocol.Display[] size = {new YadeaProtocol.Display(profile.width(), profile.height(), profile.fps())};
            boolean[] ready = {false};
            byte[] incoming = new byte[4096], cached = null;
            ByteArrayOutputStream encoded = new ByteArrayOutputStream(51200);
            Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
            long began = SystemClock.elapsedRealtime(), nextBeat = began + 1000, nextFrame = 0, lastFrame = 0, nextStats = began;
            int frames = 0;
            listener.stats("等待雅迪仪表回应…");
            listener.log("雅迪控制 TCP 8888 · JPEG UDP 8889");
            while (!stopped) {
                int count;
                try { count = input.read(incoming); } catch (SocketTimeoutException timeout) { count = 0; }
                if (count < 0) throw new EOFException("雅迪控制连接已断开");
                if (count > 0) parser.accept(incoming, count, message -> {
                    if (message.type() == 0x23) { remoteEnded = true; return; }
                    if (message.type() == 0x20) {
                        YadeaProtocol.Display reported = YadeaProtocol.display(message.payload(), profile);
                        if (reported != null) { size[0] = reported; ready[0] = true; }
                    }
                    listener.acknowledged(SystemClock.elapsedRealtime());
                });
                if (remoteEnded) break;
                long now = SystemClock.elapsedRealtime();
                if (now >= nextBeat) { output.write(YadeaProtocol.heartbeat()); nextBeat = now + 1000; }
                // A few firmware versions omit 0x20. Try the selected preset after four seconds.
                if ((!ready[0] && now - began < 4000) || now < nextFrame) continue;
                YadeaProtocol.Display display = size[0];
                nextFrame = now + (1000 + display.fps() - 1) / display.fps();
                if (bitmap == null || bitmap.getWidth() != display.width() || bitmap.getHeight() != display.height()) {
                    if (bitmap != null) bitmap.recycle();
                    bitmap = Bitmap.createBitmap(display.width(), display.height(), Bitmap.Config.ARGB_8888); cached = null;
                }
                if (source.hasFreshFrame() || cached == null) {
                    if (!source.draw(new Canvas(bitmap), paint, frames)) continue;
                    int quality = profile.jpegQuality();
                    do {
                        encoded.reset();
                        if (!bitmap.compress(Bitmap.CompressFormat.JPEG, quality, encoded)) throw new IOException("雅迪 JPEG 编码失败");
                        quality -= 10;
                    } while (encoded.size() > 51200 && quality >= 30);
                    if (encoded.size() > YadeaProtocol.MAX_JPEG) { cached = null; continue; }
                    cached = encoded.toByteArray(); source.submitted();
                } else if (now - lastFrame < 500) continue;
                if (stopped) break;
                YadeaProtocol.image(cached, frames, () -> (int)System.currentTimeMillis(), packet -> {
                    if (stopped) throw new InterruptedIOException("已停止");
                    video.send(new DatagramPacket(packet, packet.length));
                });
                frames++; lastFrame = now;
                if (now >= nextStats) {
                    listener.stats("雅迪 " + display.width() + "×" + display.height() + " · 已发送 " + frames + " 帧 · JPEG");
                    nextStats = now + 1000;
                }
            }
        } catch (Exception error) {
            if (!stopped) { failure = "雅迪传输中断：" + error.getMessage(); listener.log(failure); }
        } finally {
            if (stopped && control.isConnected() && !control.isClosed()) {
                try { control.getOutputStream().write(YadeaProtocol.end()); } catch (IOException ignored) {}
            }
            closeControl();
            if (video != null) video.close();
            if (bitmap != null) bitmap.recycle();
            source.close();
            if (failure != null && !stopped) listener.transportLost(failure);
            else listener.finished(remoteEnded ? "雅迪仪表已结束投屏" : null);
        }
    }
}
