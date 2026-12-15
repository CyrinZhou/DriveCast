# DriveCast · 驰映

Navigation, riding dashboards and phone content on your instrument display.

**English** · [简体中文](README.md) · [Download APK](https://github.com/CyrinZhou/DriveCast/releases/latest) · [Report an issue](https://github.com/CyrinZhou/DriveCast/issues) · [Follow Cyrin on Douyin](https://v.douyin.com/WT3rs7PtbR4)

DriveCast is an Android dashboard projection app. Use a same-phone CarLife host for navigation and music, or select M Power, an image, a looping video, Android screen sharing, or a front/rear camera. Configure the dashboard and content in Settings, then connect from Home.

## Download and install

Current version: **1.0.1 (build count 1, Android versionCode 2)**. Requires **Android 8.0+**.

[Download DriveCast-Android-1.0.1.apk](https://github.com/CyrinZhou/DriveCast/releases/download/android-v1.0.1/DriveCast-Android-1.0.1.apk) · [Release notes and checksums](https://github.com/CyrinZhou/DriveCast/releases/tag/android-v1.0.1) · [All releases](https://github.com/CyrinZhou/DriveCast/releases) · [Source tag](https://github.com/CyrinZhou/DriveCast/tree/android-v1.0.1)

Application ID: `com.cyrin.drivecast`, with a dedicated release key. It installs alongside CarWithin and updates independent DriveCast 1.0.0 while retaining settings. Install 1.0.1 manually if using 1.0.0, whose update source was not configured. Later versions can use Settings → About → Check for updates.

## Features and setup

- Yadea 4.3/5/6/7-inch AP discovery, default passphrase derivation, saved targets and automatic reconnect. First-time selection stays inside the app, followed by Android's Wi-Fi confirmation.
- Same-phone CarLife through compatible OPPO Car+, Xiaomi CarWith, vivo Jovi InCar or standalone Baidu CarLife+ hosts.
- M Power GPS dashboard, commuting/performance/BMS layouts and optional media information.
- Images, looping videos, Android app/screen sharing and front/rear camera projection.
- Optional WeChat, QQ, WeCom and SMS notification overlays, with body visibility and duration controls.
- Inherited multi-brand presets and read-only BMS support, with model-specific validation limits.

Enable Wi-Fi and location, grant the required permissions, and choose the dashboard and default content in Settings. Tap Connect on Home; select your dashboard on first use. Once its network is ready, the chosen CarLife host or content starts. Return to Settings to change content. Screen sharing needs a new system grant for each session; notification overlays require notification access.

Yadea connection and reconnect have user vehicle feedback, which does not cover every screen size or firmware. See the [Android guide](android/README.en.md), [Yadea guide](docs/yadea-projection.en.md) and [validation scope](docs/drivecast-android.md).

## Contact and support

[GitHub Issues](https://github.com/CyrinZhou/DriveCast/issues) · [cyrin.zhou@foxmail.com](mailto:cyrin.zhou@foxmail.com) · [Douyin](https://v.douyin.com/WT3rs7PtbR4)

<img src="docs/images/douyin.jpg" alt="Cyrin's Douyin code" width="220">

The app includes Cyrin's Alipay payment and WeChat appreciation images with original-image preview and gallery saving. Support is optional; useful bug reports are welcome.

## Development and releases

Use JDK 21 and Android SDK 37. Run `./gradlew testDebugUnitTest lintDebug assembleDebug` from `android/` (`gradlew.bat` on Windows). Python 3.11+ is required to generate release assets. Public updates must retain the same application ID and signing key and increase the build counter. The `android-v*` workflow tests, signs and publishes the APK together with a validated update manifest and checksum.

[Build and signing](SOURCE-BUILD.md) · [Release and update protocol](UPDATE-PROTOCOL.md) · [Changelog](CHANGELOG.en.md) · [Contributing](CONTRIBUTING.md)

## Credits and license

Based on [xmz28/CarWithin](https://github.com/xmz28/CarWithin), with original credits and licenses retained. M Power is adapted from [YadaFlow](https://github.com/BanananaKK/YadaFlow); Yadea behavior references [yadea-screen-helper](https://github.com/ydl52/yadea-screen-helper).

The combined distribution is [AGPL-3.0-only](LICENSE); see [Android third-party notices](android/THIRD_PARTY_NOTICES.md) for individual modules. Inherited Swift/iOS sources and historical protocol notes remain available. This DriveCast release ships Android only; historical upstream links identify their original sources.
