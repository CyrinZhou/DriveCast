# DriveCast for Android

**English** · [简体中文](README.md) · [Project home](../README.en.md) · [Download APK](https://github.com/CyrinZhou/DriveCast/releases/latest)

Current version: **1.0.1 (build count 1, versionCode 2)**. Requires Android 8.0+, application ID `com.cyrin.drivecast` and the dedicated DriveCast signing key. Install over independent DriveCast 1.0.0 to retain settings; it coexists with CarWithin.

## Setup

1. Enable Wi-Fi and system location. Choose the dashboard and default content in Settings.
2. CarLife uses a compatible OPPO Car+, Xiaomi CarWith, vivo Jovi InCar or standalone Baidu CarLife+ host. Select local files first for images or videos.
3. Tap Connect on Home. The app scans and reconnects proactively; on first use, choose the dashboard inside the app and confirm Android's network prompt.
4. Once the network is ready, the selected content starts. Return to Settings to change it; stop from Home when finished. Connection settings provide a moving test pattern and diagnostics.

Grant precise location, nearby-device and source-specific permissions when requested. Background scanning and lock-screen projection depend on Android and vendor battery policies.

## Sources and notifications

Choose CarLife, M Power (GPS, riding metrics, optional media/BMS), an image, looping video, Android app/screen sharing, or front/rear camera. Screen sharing requires a fresh system grant each session. Camera projection requires camera permission. Configure notification access separately for optional WeChat, QQ, WeCom and SMS overlays, body visibility and display duration. Messages stay in memory and are not uploaded or stored.

Yadea 4.3/5/6/7-inch profiles use AP scanning, derived default passphrases and saved SSID/BSSID reconnect. Existing user feedback confirms connection and recovery on a dashboard, with other sizes and firmware needing separate validation. [Yadea guide](../docs/yadea-projection.en.md). Inherited multi-brand presets remain available; [historical dashboard notes](../docs/dashboards/README.en.md) use upstream version numbers.

## Updates and support

Settings → About → Check for updates uses [CyrinZhou/DriveCast Releases](https://github.com/CyrinZhou/DriveCast/releases). Automatic checks run while the foreground app is idle: daily after success, or after 15 minutes on failure. Downloads validate application ID, version, file size, SHA-256 and the installed signing certificate before Android confirms installation. Independent version 1.0.0 needs a manual update to 1.0.1 to enable this source.

[Issues](https://github.com/CyrinZhou/DriveCast/issues) · [cyrin.zhou@foxmail.com](mailto:cyrin.zhou@foxmail.com) · [Follow Cyrin on Douyin](https://v.douyin.com/WT3rs7PtbR4). The support page includes the supplied Douyin, Alipay and WeChat images, original previews and byte-preserving gallery saving under `Pictures/DriveCast`.

## Build

Use JDK 21 and Android SDK 37. Run `./gradlew testDebugUnitTest lintDebug assembleDebug` from `android/` (`gradlew.bat` on Windows). The APK is under `app/build/outputs/apk/debug/`. Public releases must keep the dedicated signing key and increase `buildNumber` in `app/build.gradle.kts`.

[Build and signing](../SOURCE-BUILD.md) · [Release workflow and manifest](../UPDATE-PROTOCOL.md) · [Validation scope](../docs/drivecast-android.md) · [Third-party notices](THIRD_PARTY_NOTICES.md)
