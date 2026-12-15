# DriveCast Android quick start

[中文](README.md) · [Project](../README.en.md) · [User guide](../docs/USER-GUIDE.en.md) · [FAQ](../docs/FAQ.en.md)

Current **1.0.2 (build count 2, versionCode 3)**, Android 8.0+. Application ID `com.cyrin.drivecast`, with the existing dedicated independent-app signing key.

1. Install from [official Releases](https://github.com/CyrinZhou/DriveCast/releases/latest). Version 1.0.0 needs a manual update first; later versions support in-app updates.
2. Enable Wi-Fi/location, grant permissions and choose the dashboard, host and content in Settings.
3. CarLife needs a compatible same-phone host. Select local files before using image/video.
4. Tap Connect on Home, select your AP on first use and confirm Android's prompt. Later connections scan and recover the saved target directly.
5. Once ready, the selected source starts. Stop before changing content; stop from Home after use.

See the [full guide](../docs/USER-GUIDE.en.md), [troubleshooting](../docs/FAQ.en.md), [support](../docs/SUPPORT.en.md) and [Yadea details](../docs/yadea-projection.en.md). The [documentation index](../docs/README.md) separates current Android behavior from inherited protocol history. User-reported Yadea recovery does not cover every firmware or display size.

Build with JDK 21, Android SDK `platforms;android-37.0` and Build Tools 37.0.0: `./gradlew testDebugUnitTest lintDebug assembleDebug` (`gradlew.bat` on Windows). Public updates must retain the dedicated key and increase the build count. [Source/signing](../SOURCE-BUILD.md) · [Release protocol](../UPDATE-PROTOCOL.md) · [Licenses](THIRD_PARTY_NOTICES.md).
