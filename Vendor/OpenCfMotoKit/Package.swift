// swift-tools-version:5.9
// SPDX-License-Identifier: AGPL-3.0-or-later
import PackageDescription

let package = Package(
    name: "OpenCfMotoKit",
    platforms: [.iOS(.v15), .macOS(.v13)],
    products: [.library(name: "OpenCfMotoCore", targets: ["OpenCfMotoCore"])],
    targets: [
        // DriveCast uses the EasyConn transport and its dependencies.
        .target(name: "OpenCfMotoCore"),
        // Run the suites for the EasyConn subset linked into DriveCast.
        .testTarget(name: "OpenCfMotoCoreTests", dependencies: ["OpenCfMotoCore"],
            sources: [
                "ClockTimeSyncTests.swift",
                "LinkEndToEndTests.swift",
                "LinkFieldFollowUpTests.swift",
                "LinkHandlerTests.swift",
                "LinkNetworkingTests.swift",
                "LinkPOSIXTransportTests.swift",
                "ProtocolClientInfoTests.swift",
                "Support"
            ]),
    ]
)
