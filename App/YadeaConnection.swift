// SPDX-License-Identifier: AGPL-3.0-only
import Foundation

/// Runs on the existing motorcycle output worker; TCP reads use a separate bounded parser.
final class YadeaConnection: @unchecked Sendable {
    private let condition = NSCondition()
    private var control: TailingSocket?
    private var video: NinebotUDPSocket?
    private var closed = false
    private var ended = false
    private var failure: Error?
    private var display: YadeaProtocol.Display
    private var acknowledged = false
    private var sequence: UInt32 = 0
    private var nextHeartbeat = 0.0
    private let fallback: YadeaProtocol.Display

    init(width: Int, height: Int) {
        fallback = .init(width: width, height: height, fps: 10)
        display = fallback
    }
    func start(local: String, target: String) throws -> (Int, Int) {
        let socket = try TailingSocket.create()
        condition.lock()
        if closed { condition.unlock(); socket.close(); throw TailingError.closed }
        control = socket
        condition.unlock()
        try socket.connect(localIP: local, remoteIP: target, port: YadeaProtocol.controlPort)
        let udp = try NinebotUDPSocket(localIP: local, localPort: 0, remoteIP: target, remotePort: YadeaProtocol.imagePort)
        condition.lock()
        if closed { condition.unlock(); udp.close(); socket.close(); throw TailingError.closed }
        video = udp
        condition.unlock()
        try socket.write(YadeaProtocol.heartbeat() + YadeaProtocol.start)
        nextHeartbeat = ProcessInfo.processInfo.systemUptime + 1
        DispatchQueue.global(qos: .userInitiated).async { [self] in read(socket) }
        condition.lock()
        let deadline = Date().addingTimeInterval(4)
        while !closed && failure == nil && !acknowledged && !ended {
            if !condition.wait(until: min(deadline, Date().addingTimeInterval(1))) {
                if Date() >= deadline { break }
                condition.unlock()
                try socket.write(YadeaProtocol.heartbeat())
                condition.lock()
            }
        }
        let result = (display.width, display.height)
        condition.unlock()
        try checkHealth()
        return result
    }
    private func read(_ socket: TailingSocket) {
        var parser = YadeaProtocol.Reader()
        do {
            while true {
                // Control traffic is small. Reading one byte preserves split frames without
                // changing the shared, regression-locked legacy TCP implementation.
                let data = try socket.readExactly(1, timeout: nil)
                parser.accept(data) { command, payload in
                    condition.lock()
                    if command == 0x20, let config = YadeaProtocol.display(payload, fallback: fallback) {
                        display = config; acknowledged = true
                    }
                    if command == 0x23 { ended = true }
                    condition.broadcast()
                    condition.unlock()
                }
            }
        } catch {
            condition.lock()
            if !closed { failure = error }
            condition.broadcast(); condition.unlock()
        }
    }
    var configuration: YadeaProtocol.Display {
        condition.lock(); defer { condition.unlock() }; return display
    }
    var remotelyEnded: Bool { condition.lock(); defer { condition.unlock() }; return ended }
    func checkHealth() throws {
        condition.lock(); defer { condition.unlock() }
        if ended { throw ConfigurationError("雅迪仪表已结束投屏") }
        if let failure { throw failure }
        if closed { throw TailingError.closed }
    }
    func tick() throws {
        try checkHealth()
        let now = ProcessInfo.processInfo.systemUptime
        guard now >= nextHeartbeat else { return }
        condition.lock(); let socket = control; condition.unlock()
        try socket?.write(YadeaProtocol.heartbeat())
        nextHeartbeat = now + 1
    }
    func send(_ jpeg: Data) throws {
        try tick()
        condition.lock(); let udp = video; condition.unlock()
        guard let udp else { throw TailingError.closed }
        try YadeaProtocol.image(jpeg, sequence: sequence,
            timestamp: UInt32(truncatingIfNeeded: Int64(Date().timeIntervalSince1970 * 1000))) { try udp.send($0) }
        sequence &+= 1
    }
    func close(graceful: Bool = false) {
        condition.lock()
        closed = true
        let socket = control, udp = video
        control = nil; video = nil
        condition.broadcast(); condition.unlock()
        udp?.close()
        if graceful, let socket {
            DispatchQueue.global(qos: .utility).async {
                try? socket.write(YadeaProtocol.end, timeout: 0.2)
                socket.close()
            }
        } else { socket?.close() }
    }
    deinit { close() }
}
