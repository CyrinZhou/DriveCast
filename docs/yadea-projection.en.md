# Yadea dashboard projection and automatic reconnect

DriveCast Yadea output is based on [YadaFlow](https://github.com/BanananaKK/YadaFlow), cross-checked against protocol behavior in [Yadea Screen Helper](https://github.com/ydl52/yadea-screen-helper). A user confirmed Android connection, projection and reconnect on an existing dashboard; other sizes and firmware need separate validation. iOS notes describe inherited upstream code; this release ships Android only.

| Preset | Default projection region | Other reported panel sizes |
| --- | --- | --- |
| 4.3 inch | 480×272 | 480×272 |
| 5 inch | 800×384 | 800×400, 800×480 |
| 6 inch | 960×384 | 1280×640 |
| 7 inch Starship | 1024×448 | 1024×600 |

Instrument `0x20` dimensions take precedence. Output is capped at 10 FPS or a lower instrument rate. Physical panel size and projection region may differ. The 4.3-inch iOS preset uses a 960×544 CarPlay source scaled to the instrument region.

## Android

Select the Yadea size in Settings, grant precise location and nearby Wi-Fi permissions, and enable Wi-Fi and system location. Tap Connect on Home to scan and reconnect proactively. First use presents an in-app AP chooser, followed by Android's connection confirmation. No prior scan inside connection settings is required. The app saves the SSID, BSSID and credential after connection, then attempts recovery when the AP returns.

The credential is saved only in private app storage, excluded from backups and device migration. Reconnect requires both the saved SSID and full BSSID. Android 11+ also receives an auto-join suggestion, subject to system-managed background behavior.

Disconnect Instrument pauses Wi-Fi recovery. Scanning again or starting CarLife resumes it. Stopping CarLife, the test pattern or an explicit instrument end response does not restart projection. Android may limit scans or background requests, and permission changes may require system confirmation.

## iOS

Select a size, save the instrument SSID, password and channel, and start CarPlay. `NEHotspotConfiguration` requests the network and asks for system confirmation the first time; it retains the configuration for auto-join without opening the official Yadea app. When the network returns, the session renegotiates and requests a fresh CarPlay keyframe.

Ordinary iOS apps cannot scan nearby Wi-Fi. Signing needs the Hotspot Configuration capability. The default build uses `App/CarWithin.entitlements`; the Wi-Fi SSID reader also uses `App/TDSCarKit.entitlements`. Auto-join remains subject to the system and instrument firmware.

## Reconnect limits and acceptance

The user confirmed connection and automatic reconnect in the existing DriveCast adaptation. Home now triggers scanning directly, with explicit first-time AP selection and subsequent preference for the saved SSID/BSSID. Screen sizes, firmware, Android battery policies and background behavior require individual verification.

Hardware checks should cover first connection and first projected frame; closing the official app and launching only CarWithin after cycling instrument power; reconnect when the AP returns; a second nearby AP; leaving and returning; lock-screen recovery; and DHCP address changes. Include the model, firmware, OS and reproduction steps.

## Protocol and verification

- TCP 8888 sends heartbeat `0x1f` and startup `0x10` together; `0x20` negotiates dimensions, heartbeat repeats each second and `0x23` ends the session.
- UDP 8889 sends JPEG `0x1a` in 1434-byte chunks, with an 81920-byte image cap and CRC16 polynomial `0xa001`, initial value `0xffff`. Oversized frames lower quality or are dropped.
- Frame parsing checks `59 44`, direction `3c/4c`, big-endian lengths, SUM8 and the `4b 4a` trailer. It accepts split and coalesced TCP frames and both observed length conventions.
- If no dimensions arrive within four seconds, the selected preset is attempted. A send does not confirm the dashboard displayed the image.

Android: `gradlew.bat testDebugUnitTest lintDebug assembleDebug`. macOS Swift protocol test: `bash Tools/test_yadea.sh`. Full iOS build requires Xcode.
