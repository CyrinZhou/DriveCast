# DriveCast · 驰映

Navigation, ride data and phone content on your instrument display.

[中文](README.md) · [Download APK](https://github.com/CyrinZhou/DriveCast/releases/latest) · [Documentation](docs/README.md) · [Issues](https://github.com/CyrinZhou/DriveCast/issues)

DriveCast is an Android projection app for riding instrument displays. Use a compatible navigation host on your commute, see ride data with M Power, or show images, video, an app or a phone camera while parked. Save the default source in Settings and connect from Home on your next ride.

For Yadea, AP discovery finds the instrument hotspot for selection inside DriveCast. After the first successful connection, Home → Connect scans and attempts to restore the saved target. The default car-connectivity source attempts to launch a compatible host such as Car+.

**Android 8.0+ · Current version 1.0.2 · Independent application ID `com.cyrin.drivecast`**

## Instrument feature previews

These are **landscape frames intended for the instrument display**, exported directly from the current Android M Power renderer and message overlay with sample GPS, music, BMS and notification data. **They are not photographs of a physical instrument.** The 800×384 viewport is exported at twice the pixel size; actual output follows instrument negotiation. The running app uses real device readings, not these examples. The preview text uses the current Chinese instrument UI.

### M Power · Commute

Speed, turn instructions, now playing, acceleration timing, trip distance, elapsed time, altitude and average speed. Amap notifications provide text-based turn cues without route-map geometry.

![Instrument projection: M Power commute with sample speed, turn cues, music and trip data](docs/images/instrument/m-power-commute.png)

### M Power · Performance

Emphasizes speed, 0–50 acceleration timing, current power and peak power. Battery power fields require a compatible BMS connection.

![Instrument projection: M Power performance with sample acceleration timing and power readings](docs/images/instrument/m-power-sport.png)

### M Power · BMS

Battery charge, voltage, current, temperature and cell-voltage difference. This preview uses the light appearance; M Power supports system, light and dark appearance settings.

![Instrument projection: light M Power BMS with sample voltage, current, temperature and cell difference](docs/images/instrument/m-power-bms.png)

### Message overlays

Briefly display new WeChat, QQ, WeCom and SMS notifications above the projected content. Select which apps to include, hide message bodies and set the display duration.

![Instrument projection: an example WeChat message above the M Power dashboard](docs/images/instrument/message-overlay.png)

## Content sources

| Feature | On the instrument | Requirements |
| --- | --- | --- |
| Car-connectivity host | Navigation, music and the host's car interface | Compatible OPPO Car+, Xiaomi CarWith, vivo Jovi InCar or standalone CarLife+ on the same phone; startup and confirmation vary by host |
| M Power | Commute, performance and BMS riding layouts | GPS for motion data, a BMS for battery fields, notification access for music and turn notices |
| Images | Display a selected local image | Select a file in Settings and retain read access |
| Video | Loop a local video, with optional sound | Sound uses the phone's current audio device |
| App / phone screen | Display a captured app or phone screen | Android sharing consent for each session; single-app sharing depends on Android version |
| Phone camera | Display the front or rear camera | Camera permission |
| Notifications | Overlay messages on the projected content | Notification access; bodies can be hidden |

See the [user guide](docs/USER-GUIDE.en.md) for source selection, audio and permissions.

## Connect and reconnect

1. **Configure once:** select the instrument and default source in Settings; choose a file for media sources.
2. **First connection:** tap Connect on Home. For Yadea, select a discovered instrument AP inside DriveCast, then confirm Android's network prompt.
3. **Next time:** tap Connect to scan, attempt to recover the saved instrument and start the default source. If its hotspot returns during an active connection request, DriveCast attempts recovery within Android's limits.

Stopping explicitly ends the session. Screen sharing, cameras and notifications still require their respective system grants. See the [connection guide](docs/USER-GUIDE.en.md) for full instructions.

## Instruments and devices

Yadea **4.3 / 5 / 6 / 7-inch** protocol profiles are implemented, with the negotiated output size taking priority. A user has confirmed connection, projection and reconnection on their instrument; each size, firmware and phone combination still needs separate verification. See the [Yadea protocol guide](docs/yadea-projection.md).

The project also retains other instrument profiles and read-only BMS protocols; consult the [compatibility references](docs/COMPATIBILITY-REFERENCE.md) for their scope. Historical iOS and upstream materials are development references. Current releases ship Android APKs.

## Download and update

Download the official APK from [GitHub Releases](https://github.com/CyrinZhou/DriveCast/releases/latest). DriveCast uses its own application ID and dedicated signing key. Subsequent official releases retain that key for installation over the existing app while preserving settings.

Settings → About → Check for updates uses this repository's releases and verifies package integrity, application ID, version and signature before Android confirms installation. Independent version 1.0.0 needs a manual update first; later versions support in-app updates. See the [changelog](docs/CHANGELOG.en.md).

## Guides and development

- [User guide](docs/USER-GUIDE.en.md): installation, first connection, recovery and content sources.
- [FAQ](docs/FAQ.en.md) · [Support](docs/SUPPORT.en.md) · [Permissions and data](docs/PERMISSIONS.md).
- [Build/signing](docs/SOURCE-BUILD.md) · [Release protocol](docs/UPDATE-PROTOCOL.md) · [Changelog](docs/CHANGELOG.en.md).
- [Documentation index](docs/README.md): current instructions, development and historical protocol references.

The root README introduces the project and product. Detailed usage and development documents live in `docs/`, with inherited history under `docs/history/`.

## Feedback and support

[Issues](https://github.com/CyrinZhou/DriveCast/issues) · [cyrin.zhou@foxmail.com](mailto:cyrin.zhou@foxmail.com) · [Douyin](https://v.douyin.com/WT3rs7PtbR4)

Include your phone/Android version, instrument model and firmware, selected source and reproduction steps when reporting a problem. The [support guide](docs/SUPPORT.en.md) includes a feedback template, appreciation codes and the Douyin code.

The combined distribution is [AGPL-3.0-only](LICENSE). Thanks to protocol and feature reference projects [yadea-screen-helper](https://github.com/ydl52/yadea-screen-helper), [YadaFlow](https://github.com/BanananaKK/YadaFlow) and the original contributors. See the [third-party notices](android/THIRD_PARTY_NOTICES.md) for credits and module licenses.
