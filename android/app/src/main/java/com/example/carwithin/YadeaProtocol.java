package com.example.carwithin;

// SPDX-License-Identifier: AGPL-3.0-only
// Wire format adapted from BanananaKK/YadaFlow (YuRong protocol work).
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.Calendar;
import java.util.function.Consumer;
import java.util.function.IntSupplier;

final class YadeaProtocol {
    static final int CONTROL_PORT = 8888, IMAGE_PORT = 8889;
    static final int CHUNK_SIZE = 1434, MAX_JPEG = 81920;
    record Control(int type, byte[] payload) {}
    record Display(int width, int height, int fps) {}
    interface Sender { void send(byte[] packet) throws java.io.IOException; }
    private YadeaProtocol() {}

    static byte[] frame(int type, byte[] payload) {
        ByteBuffer out = ByteBuffer.allocate(15 + payload.length);
        out.put((byte) 0x59).put((byte) 0x44).put((byte) 0x3c).putInt(8 + payload.length);
        out.put((byte) type).putInt(payload.length).put(payload);
        int checksum = 0;
        for (int i = 2; i < out.position(); i++) checksum += out.array()[i] & 255;
        out.put((byte) checksum).put((byte) 0x4b).put((byte) 0x4a);
        return out.array();
    }
    static byte[] start() { return frame(0x10, new byte[]{5, (byte)0x9a, (byte)0xf0, -1, 0, 0, 5, (byte)0x9a}); }
    static byte[] end() { return frame(0x13, new byte[0]); }
    static byte[] startup() { return Avc.join(heartbeat(), start()); }
    static byte[] heartbeat() {
        Calendar now = Calendar.getInstance();
        return frame(0x1f, new byte[]{(byte)(now.get(Calendar.YEAR) % 100), (byte)(now.get(Calendar.MONTH) + 1),
            (byte)now.get(Calendar.DAY_OF_MONTH), (byte)now.get(Calendar.HOUR_OF_DAY),
            (byte)now.get(Calendar.MINUTE), (byte)now.get(Calendar.SECOND), -1, -1});
    }
    static Display display(byte[] payload, StreamProfile fallback) {
        if (payload.length < 8) return null;
        ByteBuffer data = ByteBuffer.wrap(payload);
        int w = data.getShort() & 65535, h = data.getShort() & 65535, fps = payload[7] & 255;
        if (w < 320 || w > 1920 || h < 160 || h > 1080 || w * h > 2073600) return null;
        return new Display(w, h, fps >= 1 && fps <= 30 ? Math.min(fps, fallback.fps()) : fallback.fps());
    }
    static void image(byte[] jpeg, int sequence, IntSupplier timestamp, Sender send) throws java.io.IOException {
        if (jpeg.length == 0 || jpeg.length > MAX_JPEG) throw new IllegalArgumentException("雅迪 JPEG 超出长度限制");
        int crc = crc16(jpeg);
        for (int offset = 0; offset < jpeg.length; offset += CHUNK_SIZE) {
            int length = Math.min(CHUNK_SIZE, jpeg.length - offset);
            ByteBuffer payload = ByteBuffer.allocate(20 + length);
            payload.put((byte)crc).put((byte)(crc >>> 8)).putShort((short)length)
                .putInt(sequence).putInt(jpeg.length).putInt(offset).putInt(timestamp.getAsInt()).put(jpeg, offset, length);
            send.send(frame(0x1a, payload.array()));
        }
    }
    static int crc16(byte[] bytes) {
        int crc = 0xffff;
        for (byte value : bytes) {
            crc ^= value & 255;
            for (int bit = 0; bit < 8; bit++) crc = (crc >>> 1) ^ ((crc & 1) == 0 ? 0 : 0xa001);
        }
        return crc;
    }

    /** Bounded TCP reassembly. Accept both observed outer-length conventions, with checksum validation. */
    static final class Reader {
        private byte[] pending = new byte[0];
        void accept(byte[] chunk, int length, Consumer<Control> receive) {
            if (length < 0 || length > chunk.length || length > 65536) throw new IllegalArgumentException("控制数据长度无效");
            int previous = pending.length;
            pending = Arrays.copyOf(pending, previous + length);
            System.arraycopy(chunk, 0, pending, previous, length);
            ByteBuffer data = ByteBuffer.wrap(pending);
            int offset = 0;
            while (offset + 1 < pending.length) {
                if (pending[offset] != 0x59 || pending[offset + 1] != 0x44) { offset++; continue; }
                if (pending.length - offset < 12) break;
                int marker = pending[offset + 2] & 255;
                int declared = data.getInt(offset + 3), payload = data.getInt(offset + 8);
                if ((marker != 0x3c && marker != 0x4c) || payload < 0 || payload > 65520 ||
                    (declared != payload + 8 && declared != payload + 6)) { offset++; continue; }
                int end = offset + payload + 15;
                if (end > pending.length) break;
                int checksum = 0;
                for (int i = offset + 2; i < end - 3; i++) checksum += pending[i] & 255;
                if (pending[end - 2] == 0x4b && pending[end - 1] == 0x4a &&
                    (checksum & 255) == (pending[end - 3] & 255)) {
                    receive.accept(new Control(pending[offset + 7] & 255,
                        Arrays.copyOfRange(pending, offset + 12, end - 3)));
                    offset = end;
                } else offset++;
            }
            pending = Arrays.copyOfRange(pending, offset, pending.length);
        }
    }
}
