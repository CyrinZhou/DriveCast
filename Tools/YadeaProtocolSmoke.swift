import Foundation

struct ConfigurationError: Error { let message: String; init(_ message: String) { self.message = message } }

@main enum YadeaProtocolSmoke {
    static func main() throws {
        let start: [UInt8] = [0x59,0x44,0x3c,0,0,0,16,16,0,0,0,8,5,0x9a,0xf0,0xff,0,0,5,0x9a,0x91,0x4b,0x4a]
        precondition(YadeaProtocol.start == Data(start))
        precondition(YadeaProtocol.end == Data([0x59,0x44,0x3c,0,0,0,8,0x13,0,0,0,0,0x57,0x4b,0x4a]))
        precondition(YadeaProtocol.crc16(Data("123456789".utf8)) == 0x4b37)
        let reply: [UInt8] = [0x59,0x44,0x4c,0,0,0,16,0x20,0,0,0,8,3,32,1,128,0,15,2,10,0x43,0x4b,0x4a]
        for split in 0...reply.count {
            var parser = YadeaProtocol.Reader()
            var commands: [UInt8] = []
            parser.accept(Data([9,8])) { commands.append($0); _ = $1 }
            parser.accept(Data(reply.prefix(split))) { commands.append($0); _ = $1 }
            parser.accept(Data(reply.dropFirst(split)) + YadeaProtocol.end) { commands.append($0); _ = $1 }
            precondition(commands == [0x20,0x13])
        }
        var adjusted = reply
        adjusted[6] = 14; adjusted[20] -= 2
        var parser = YadeaProtocol.Reader(), received = 0
        parser.accept(Data(adjusted)) { command, _ in precondition(command == 0x20); received += 1 }
        precondition(received == 1)
        var corrupt = reply
        corrupt[20] ^= 1
        parser.accept(Data(corrupt) + YadeaProtocol.end) { command, _ in precondition(command == 0x13); received += 1 }
        precondition(received == 2)
        for size in [(480,272),(800,384),(800,400),(800,480),(960,384),(1280,640),(1024,448),(1024,600)] {
            let bytes: [UInt8] = [UInt8(size.0 >> 8),UInt8(truncatingIfNeeded:size.0),UInt8(size.1 >> 8),UInt8(truncatingIfNeeded:size.1),0,15,2,30]
            let display = YadeaProtocol.display(Data(bytes),fallback: .init(width:800,height:384,fps:10))
            precondition(display == .init(width:size.0,height:size.1,fps:10))
        }
        let jpeg = Data((0..<81920).map { UInt8(truncatingIfNeeded:$0) })
        var rebuilt = Data(), sequence = 0
        try YadeaProtocol.image(jpeg,sequence: .max,timestamp:17) { packet in
            let bytes = [UInt8](packet)
            precondition(packet.count <= 1469 && bytes[7] == 0x1a)
            precondition(Array(bytes[16..<20]) == [255,255,255,255])
            let length = Int(bytes[14])*256+Int(bytes[15])
            let offset = (24..<28).reduce(0) { ($0 << 8) | Int(bytes[$1]) }
            precondition(offset == sequence*1434)
            rebuilt.append(contentsOf: bytes[32..<(32+length)])
            sequence += 1
        }
        precondition(rebuilt == jpeg)
        print("PASS: Yadea wire fixtures, TCP reassembly and corruption, all display sizes, CRC and JPEG reconstruction")
    }
}
