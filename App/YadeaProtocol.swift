// SPDX-License-Identifier: AGPL-3.0-only
// Wire format: BanananaKK/YadaFlow and the YuRong protocol work.
import Foundation

enum YadeaProtocol {
    static let controlPort: UInt16 = 8888
    static let imagePort: UInt16 = 8889
    static let chunkSize = 1434
    static let maximumJPEGBytes = 81920
    struct Display: Equatable { let width: Int; let height: Int; let fps: Int }

    static func frame(_ command: UInt8, _ payload: Data = Data()) -> Data {
        var bytes: [UInt8] = [0x59, 0x44, 0x3c]
        append(UInt32(payload.count + 8), to: &bytes)
        bytes.append(command)
        append(UInt32(payload.count), to: &bytes)
        bytes.append(contentsOf: payload)
        bytes.append(UInt8(truncatingIfNeeded: bytes.dropFirst(2).reduce(0) { $0 + Int($1) }))
        bytes.append(contentsOf: [0x4b, 0x4a])
        return Data(bytes)
    }
    static var start: Data { frame(0x10, Data([5, 0x9a, 0xf0, 0xff, 0, 0, 5, 0x9a])) }
    static var end: Data { frame(0x13) }
    static func heartbeat(_ date: Date = Date()) -> Data {
        let c = Calendar(identifier: .gregorian).dateComponents([.year, .month, .day, .hour, .minute, .second], from: date)
        return frame(0x1f, Data([UInt8((c.year ?? 2000) % 100), UInt8(c.month ?? 1), UInt8(c.day ?? 1),
            UInt8(c.hour ?? 0), UInt8(c.minute ?? 0), UInt8(c.second ?? 0), 0xff, 0xff]))
    }
    static func display(_ payload: Data, fallback: Display) -> Display? {
        let b = [UInt8](payload)
        guard b.count >= 8 else { return nil }
        let w = Int(b[0]) * 256 + Int(b[1]), h = Int(b[2]) * 256 + Int(b[3])
        guard (320...1920).contains(w), (160...1080).contains(h), w * h <= 2073600 else { return nil }
        return Display(width: w, height: h, fps: (1...30).contains(Int(b[7])) ? min(Int(b[7]), fallback.fps) : fallback.fps)
    }
    static func image(_ jpeg: Data, sequence: UInt32, timestamp: UInt32, send: (Data) throws -> Void) throws {
        guard !jpeg.isEmpty, jpeg.count <= maximumJPEGBytes else { throw ConfigurationError("雅迪 JPEG 超出长度限制") }
        let crc = crc16(jpeg)
        for offset in stride(from: 0, to: jpeg.count, by: chunkSize) {
            let length = min(chunkSize, jpeg.count - offset)
            var payload: [UInt8] = [UInt8(truncatingIfNeeded: crc), UInt8(crc >> 8), UInt8(length >> 8), UInt8(truncatingIfNeeded: length)]
            for value in [sequence, UInt32(jpeg.count), UInt32(offset), timestamp] { append(value, to: &payload) }
            payload.append(contentsOf: jpeg[offset..<(offset + length)])
            try send(frame(0x1a, Data(payload)))
        }
    }
    static func crc16(_ data: Data) -> UInt16 {
        var crc: UInt16 = 0xffff
        for byte in data {
            crc ^= UInt16(byte)
            for _ in 0..<8 { crc = (crc >> 1) ^ (crc & 1 == 0 ? 0 : 0xa001) }
        }
        return crc
    }
    private static func append(_ value: UInt32, to bytes: inout [UInt8]) {
        for shift in stride(from: 24, through: 0, by: -8) { bytes.append(UInt8(truncatingIfNeeded: value >> shift)) }
    }
    struct Reader {
        private var pending: [UInt8] = []
        mutating func accept(_ data: Data, receive: (UInt8, Data) -> Void) {
            guard data.count <= 65536 else { pending.removeAll(); return }
            pending.append(contentsOf: data)
            var offset = 0
            while offset + 1 < pending.count {
                guard pending[offset] == 0x59, pending[offset + 1] == 0x44 else { offset += 1; continue }
                guard pending.count - offset >= 12 else { break }
                func number(_ at: Int) -> Int { (0..<4).reduce(0) { ($0 << 8) | Int(pending[at + $1]) } }
                let payload = number(offset + 8), declared = number(offset + 3)
                guard [0x3c, 0x4c].contains(pending[offset + 2]), payload <= 65520,
                      declared == payload + 8 || declared == payload + 6 else { offset += 1; continue }
                let end = offset + payload + 15
                guard end <= pending.count else { break }
                let checksum = UInt8(truncatingIfNeeded: pending[(offset + 2)..<(end - 3)].reduce(0) { $0 + Int($1) })
                if pending[end - 2] == 0x4b, pending[end - 1] == 0x4a, checksum == pending[end - 3] {
                    receive(pending[offset + 7], Data(pending[(offset + 12)..<(end - 3)]))
                    offset = end
                } else { offset += 1 }
            }
            pending.removeFirst(offset)
        }
    }
}
