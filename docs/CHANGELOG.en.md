# DriveCast changelog

[中文](CHANGELOG.md) · [Project home](../README.en.md) · [Releases](https://github.com/CyrinZhou/DriveCast/releases)

Independent DriveCast releases only. Android versionCode equals the zero-based build count plus one. Keep the dedicated signing key and increase the build count for each public release.

## 1.0.3 (build count 3)

- Standardized the app and project name as DriveCast and introduced the rounded Drive Arc icon across launcher, app, notifications and documentation.
- Refined light/dark colors and preserved each feature's own icon colors. Instrument selection and display-area controls now appear directly in Settings, with margins saved per instrument profile.
- Moved CarLife host, frame rate, audio and navigation under the CarLife content source, and Battery/BMS configuration under Projection Content.
- Added M Power layout, selected image, video thumbnail/playback, camera and authorized screen-sharing previews.
- Saved clockwise 0/90/180/270-degree rotation, horizontal mirroring and vertical flipping independently per non-CarLife source. Preview and projection share the transform; image EXIF orientation is corrected without changing the original file.
- Removed duplicate output pages and controls, unused resources, template colors and sample tests; updated bilingual usage guides.
- Retains application ID `com.cyrin.drivecast` and the dedicated signing key. versionCode 4 supports updating 1.0.2 in place; Yadea connection and recovery protocols are unchanged.

## 1.0.2 (build count 2)

- Replaced old Sponsor, email, survey, remote donor source and inherited-platform payment resources with DriveCast support.
- Moved upstream copyright to third-party notices and linked in-app help to the complete manual.
- Added a documentation index, bilingual user guides, FAQ, permissions/data and support pages, separating platform history and protocol research.
- Bound the independent supporter directory to the DriveCast product, without importing another project's donor records.
- Retains the same application ID and dedicated key; connection, recovery and capture protocols are unchanged.

## 1.0.1 (build count 1)

- Moved project, issues, APK publication, update discovery and history to CyrinZhou/DriveCast.
- Added the supplied Douyin link and code, with preview and original-image saving.
- Added APK-derived metadata, hashes, certificate fingerprint and public Latest fallback when the API is unavailable.
- Hosted checks and signing passed. Local validation: 176 JVM, 7 capture runtime and 1 public-update acceptance test, with no Lint errors.

## 1.0.0 (build count 0, foundation)

Established DriveCast's core features, connection framework and application pages.

### Added projection content

- A navigation/music desktop from compatible Car+, CarWith, Jovi InCar or standalone CarLife+ hosts.
- M Power commuting, performance and BMS dashboards with GPS speed, ride data, media and actual connected-battery readings.
- Local images, looping videos, an app/phone screen, and front or rear phone cameras.
- WeChat, QQ, WeCom and SMS notification overlays with application, body and duration controls.

### Connection and recovery

- Wi-Fi Direct, instrument AP and Bluetooth network setup, with saved instrument profiles and default content.
- Yadea AP discovery, target selection, saved connection records and automatic recovery; Home connection/status/stop controls.
- LAN browser receivers, with system permissions, network setup and host startup handled by the chosen phone and instrument flow.

### Device support

- Multi-brand profiles for Yadea, Ninebot, Tailing, ZEEHO, CFMOTO, Honda, Cyclone, Benelli, VOGE, ZONTES, Haojue, QJMOTOR, Shouqu, ZXMOTO, KOVE and Moto Morini.
- LAN browser devices and integrated read-only battery/BMS sources, including ANT, JK, JBD and Xiaoha.
- Profiles depend on model, size and protocol; an implemented profile does not imply vehicle acceptance for every device. See the [instrument catalog](COMPATIBILITY-REFERENCE.en.md) and [BMS guide](multibrand-bms.md).

### Application foundation and pages

- Home, Settings, content sources, connection configuration, notifications, Battery/BMS, audio, About, diagnostics and support.
- Permissions, media selection, saved preferences, runtime status/logs, foreground services and capture cleanup.
- Independent application ID `com.cyrin.drivecast` and dedicated signing key, coexisting with the original application.

The first build did not enable the new repository's online update source. Install 1.0.1 or later manually before using in-app updates.
