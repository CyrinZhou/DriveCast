# DriveCast · 驰映

Navigation, riding dashboards and phone content on your instrument display.

[中文](README.md) · [Download APK](https://github.com/CyrinZhou/DriveCast/releases/latest) · [User guide](docs/USER-GUIDE.en.md) · [FAQ](docs/FAQ.en.md) · [Documentation](docs/README.md)

DriveCast is an Android dashboard projection app. Configure the instrument and default source in Settings, then connect from Home. Yadea AP discovery and saved-target recovery are supported, alongside inherited multi-brand profiles with model-specific limits.

## Install and start

Current version: **1.0.2 (build count 2, versionCode 3)**. Android 8.0+, application ID `com.cyrin.drivecast`, with the same dedicated DriveCast release key.

[Download 1.0.2](https://github.com/CyrinZhou/DriveCast/releases/download/android-v1.0.2/DriveCast-Android-1.0.2.apk) · [Notes and checksums](https://github.com/CyrinZhou/DriveCast/releases/tag/android-v1.0.2) · [Changelog](CHANGELOG.en.md)

1. Enable Wi-Fi and system location; grant the requested permissions.
2. Choose the dashboard and content in Settings. CarLife needs a compatible same-phone Car+, CarWith, Jovi InCar or standalone Baidu CarLife+ host. Select files before using media.
3. Tap Connect on Home. Choose your AP and approve Android's Wi-Fi request on first use; later connections prefer the saved target.
4. The selected host or source starts when the network is ready. Stop before changing settings and stop from Home when finished.

Update 1.0.1 in place to preserve settings. Independent 1.0.0 needs a manual update to enable this repository's update source. The older CarWithin package can coexist with separate settings. Yadea APs may appear in the app scanner without appearing in system Wi-Fi; Bluetooth alone does not prove projection connectivity.

## Features and documentation

CarLife desktop, M Power GPS dashboard, image, looping video, Android app/screen sharing, front/rear camera, optional message overlays, LAN browser output and read-only BMS are available. Yadea connection/recovery has user feedback on a dashboard; other sizes and firmware need separate verification. Each screen-sharing session needs system consent.

| Need | Guide |
| --- | --- |
| Installation, daily use, sources and reconnect | [User guide](docs/USER-GUIDE.en.md) |
| Discovery, black screens, drops or update errors | [FAQ](docs/FAQ.en.md) |
| Project contact, Douyin and optional support | [Support](docs/SUPPORT.en.md) |
| Permissions and data details | [Chinese permissions guide](docs/PERMISSIONS.md) |
| Development and historical protocol material | [Documentation index](docs/README.md) |
| Building and releases | [Source and signing](SOURCE-BUILD.md), [update protocol](UPDATE-PROTOCOL.md) |

## Contact and development

[Issues](https://github.com/CyrinZhou/DriveCast/issues) · [cyrin.zhou@foxmail.com](mailto:cyrin.zhou@foxmail.com) · [Douyin](https://v.douyin.com/WT3rs7PtbR4) · [Optional support](docs/SUPPORT.en.md)

Use JDK 21 and Android SDK 37.0 / Build Tools 37.0.0. Run `./gradlew testDebugUnitTest lintDebug assembleDebug` from `android/` (`gradlew.bat` on Windows).

The combined distribution is [AGPL-3.0-only](LICENSE). Original authors and upstream sources are identified in [third-party notices](android/THIRD_PARTY_NOTICES.md). Inherited iOS/Swift sources remain research/development material; this project currently publishes Android APKs only. Project support links belong to DriveCast; upstream credits remain separate.
