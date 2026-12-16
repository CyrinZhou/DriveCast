# DriveCast

<img src="docs/images/brand/drivecast.png" alt="DriveCast" width="88">

Navigation, ride data and phone content on your instrument display.

[中文](README.md) · [Download APK](https://github.com/CyrinZhou/DriveCast/releases/latest) · [Documentation](docs/README.md) · [Issues](https://github.com/CyrinZhou/DriveCast/issues)

DriveCast is an Android projection app for riding instrument displays. Use a compatible navigation host on your commute, see ride data with M Power, or show images, video, an app or a phone camera while parked. Save the default source in Settings and connect from Home on your next ride.

Built-in profiles cover multiple electric-scooter and motorcycle brands using Wi-Fi Direct, instrument APs or Bluetooth network setup. Use Home to connect and start saved content; connection configuration stays in Settings. Car-connectivity content attempts to launch a compatible host such as Car+ or CarWith.

**Android 8.0+ · Current version 1.0.3 · Independent application ID `com.cyrin.drivecast`**

## Instrument feature previews

These are **landscape feature previews for an instrument display**. The car-connectivity view is the original image supplied by the user. M Power and notifications use the current Android renderer with sample data. Actual output dimensions follow instrument negotiation; preview text is in Chinese.

### CarLife · Car-connectivity desktop

A compatible Car+, CarWith, Jovi InCar or standalone CarLife+ host provides its navigation, music and desktop interface for projection. The original user-provided image below shows the map alongside music controls. The installed host determines the actual layout. See the [host setup guide](docs/USER-GUIDE.en.md).

![Original user-provided landscape car-connectivity image with map, music controls and shortcuts](docs/images/instrument/carlife-user.jpg)

### M Power · Commute

Speed, turn instructions, now playing, acceleration timing, trip distance, elapsed time, altitude and average speed. Amap notifications provide text-based turn cues without route-map geometry. The M Power and notification frames below use an 800×384 viewport exported at twice the pixel size. Readings are sample values; the running app uses actual device data.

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
2. **First connection:** establish the network using the selected profile's Wi-Fi Direct, Bluetooth or AP entry in Settings. Yadea can scan directly from Home → Connect, offer an in-app AP choice and request Android's confirmation.
3. **Next time:** tap Connect to restore the saved target and start the default source using that profile's connection flow. Yadea actively scans and recovers its hotspot; other profiles use their respective pairing and network setup.

Stopping explicitly ends the session. Screen sharing, cameras and notifications still require their respective system grants. See the [multi-brand connection guide](docs/dashboards/README.en.md) and [Yadea AP/recovery guide](docs/yadea-projection.en.md).

## Instruments and devices

Android includes **16 brands and 63 instrument profiles**, listed below and synchronized with the app's brand menu. Choose the matching model, year, size and protocol.

<!-- BEGIN ANDROID_BRANDS -->
| Brand | Included models / display profiles |
| --- | --- |
| **Yadea** | 4.3-inch; 5-inch; 6-inch; 7-inch Starship |
| **Ninebot** | 4.3-inch; 5-inch; 7-inch |
| **TAILG** | 4.3-inch |
| **ZEEHO** | 6.2-inch; AE5i Pro 6.2-inch; SE+ 5/5.5-inch; AE2 Pro 5-inch; AE4i Pro+ 6.2-inch; AE6 series 6.2-inch; AE3 / AE3i 5-inch |
| **CFMOTO** | 5-inch; 6.2-inch; 700MT-ADV; 800MT; 800MT-X (portrait); 675SRR; 500SR |
| **Honda / Wuyang Honda** | Sundiro Honda NS150LA; NS125LA 5-inch TFT (ABS); NS150GX 2025; NWG150 7-inch; Wuyang Honda NWF150 smart-handlebar edition; Wuyang Honda NWT150 Pro 2025 7-inch |
| **Cyclone** | RT150E 5-inch; RT250 6.75-inch; RC401 6.75-inch (phone hotspot receiver) |
| **Benelli** | TRK 502 / 702 / 702X; 552X 2024 |
| **Voge** | DS800X; SR150C; SR250GT Gen 2 Pro 7-inch |
| **Zontes** | 150D; 368E; 368G; 703RR |
| **Haojue** | UFR150 VVL |
| **QJMOTOR** | SRT550; SRK 450 / SVT 650; SRK 550ES; SRK 600RS 2026 racing edition |
| **Shouqu** | 4.3-inch JPEG; 5-inch H.264; 5-inch JPEG; 6.2-inch H.264 |
| **ZXMOTO** | 820R; 500RR 2025; 500RR 2026 |
| **KOVE** | 625X; 450RR Isle of Man I (EasyConn); 450R 2024 (EasyConn); 450RR Isle of Man II H.264; 450RR High Performance; 450R Isle of Man I (ThinkerRide); 450 Rally; 800X (ThinkerRide); 800X Hard; 800X Travel 2023 |
| **Moto Morini** | X-Cape 1200 |
<!-- END ANDROID_BRANDS -->

The [complete catalog](docs/COMPATIBILITY-REFERENCE.en.md) lists default dimensions, frame rates, connection types and experimental labels. The [connection guide](docs/dashboards/README.en.md) describes available flows. **An implemented profile does not mean completed vehicle acceptance:** DriveCast has user feedback confirming projection and recovery on a Yadea instrument, with its exact size and firmware unspecified. Other profiles still need independent DriveCast vehicle testing.

LAN browser reception and [read-only battery data](docs/multibrand-bms.md) from ANT, JK, Yanyang, JBD, Xiaoha, Lanbao, Luxing and DL are also available. Current releases ship Android APKs.

## Download and update

Download the official APK from [GitHub Releases](https://github.com/CyrinZhou/DriveCast/releases/latest). DriveCast uses its own application ID and dedicated signing key. Subsequent official releases retain that key for installation over the existing app while preserving settings.

Settings → About → Check for updates uses this repository's releases and verifies package integrity, application ID, version and signature before Android confirms installation. Independent version 1.0.0 needs a manual update first; later versions support in-app updates. See the [changelog](docs/CHANGELOG.en.md).

## Guides and development

- [User guide](docs/USER-GUIDE.en.md): installation, first connection, recovery and content sources.
- [FAQ](docs/FAQ.en.md) · [Support](docs/SUPPORT.en.md) · [Permissions and data](docs/PERMISSIONS.md).
- [Build/signing](docs/SOURCE-BUILD.md) · [Release protocol](docs/UPDATE-PROTOCOL.md) · [Changelog](docs/CHANGELOG.en.md).
- [Documentation index](docs/README.md): current instructions, development and DriveCast release records.

The root README introduces the project and product. Detailed usage, development and DriveCast release records live in `docs/`.

## Feedback and support

[Issues](https://github.com/CyrinZhou/DriveCast/issues) · [cyrin.zhou@foxmail.com](mailto:cyrin.zhou@foxmail.com) · [Douyin](https://v.douyin.com/WT3rs7PtbR4)

Include your phone/Android version, instrument model and firmware, selected source and reproduction steps when reporting a problem. The [support guide](docs/SUPPORT.en.md) includes a feedback template, appreciation codes and the Douyin code.

The combined distribution is [AGPL-3.0-only](LICENSE). Thanks to protocol and feature reference projects [yadea-screen-helper](https://github.com/ydl52/yadea-screen-helper), [YadaFlow](https://github.com/BanananaKK/YadaFlow) and the original contributors. See the [third-party notices](android/THIRD_PARTY_NOTICES.md) for credits and module licenses.
