# Yadea dashboard projection and automatic reconnect

Experimental iOS CarPlay / Android CarLife output based on [YadaFlow](https://github.com/BanananaKK/YadaFlow), cross-checked against protocol behavior in [Yadea Screen Helper](https://github.com/ydl52/yadea-screen-helper). CarWithin vehicle acceptance is pending.

| Preset | Default projection region | Other reported panel sizes |
| --- | --- | --- |
| 4.3 inch | 480×272 | 480×272 |
| 5 inch | 800×384 | 800×400, 800×480 |
| 6 inch | 960×384 | 1280×640 |
| 7 inch Starship | 1024×448 | 1024×600 |

Instrument `0x20` dimensions take precedence. Output is capped at 10 FPS or a lower instrument rate. Physical panel size and projection region may differ. The 4.3-inch iOS preset uses a 960×544 CarPlay source scaled to the instrument region.

## Android

Select the Yadea size in Current Output and grant fine location and nearby Wi-Fi permissions. Enable Wi-Fi and system location. CarWithin follows the regular instrument flow: it scans for the AP and connects automatically using the derived default passphrase. Android asks for approval the first time. Tap the usual Scan Instrument button to retry immediately. Once connected, CarWithin saves the SSID, BSSID and credential, then reconnects when that AP returns.

The credential is saved only in private app storage, excluded from backups and device migration. Reconnect requires both the saved SSID and full BSSID. Android 11+ also receives an auto-join suggestion, subject to system-managed background behavior.

Disconnect Instrument pauses Wi-Fi recovery. Scanning again or starting CarLife resumes it. Stopping CarLife, the test pattern or an explicit instrument end response does not restart projection. Android may limit scans or background requests, and permission changes may require system confirmation.

## iOS

Select a size, save the instrument SSID, password and channel, and start CarPlay. `NEHotspotConfiguration` requests the network and asks for system confirmation the first time; it retains the configuration for auto-join without opening the official Yadea app. When the network returns, the session renegotiates and requests a fresh CarPlay keyframe.

Ordinary iOS apps cannot scan nearby Wi-Fi. Signing needs the Hotspot Configuration capability. The default build uses `App/CarWithin.entitlements`; the Wi-Fi SSID reader also uses `App/TDSCarKit.entitlements`. Auto-join remains subject to the system and instrument firmware.

## Reconnect limits and acceptance

The user reports that Yadea Screen Helper reconnects after the official app is fully closed and the dashboard is power-cycled. CarWithin Android now derives the default passphrase, saves it after connection, checks the saved SSID/BSSID and scans for AP restarts. On first discovery of multiple same-brand APs, it uses the strongest scan result once, then pins its SSID/BSSID. Real vehicle acceptance is pending.

Hardware checks should cover first connection and first projected frame; closing the official app and launching only CarWithin after cycling instrument power; reconnect when the AP returns; a second nearby AP; leaving and returning; lock-screen recovery; and DHCP address changes. Include the model, firmware, OS and reproduction steps.

## Protocol and verification

- TCP 8888 sends heartbeat `0x1f` and startup `0x10` together; `0x20` negotiates dimensions, heartbeat repeats each second and `0x23` ends the session.
- UDP 8889 sends JPEG `0x1a` in 1434-byte chunks, with an 81920-byte image cap and CRC16 polynomial `0xa001`, initial value `0xffff`. Oversized frames lower quality or are dropped.
- Frame parsing checks `59 44`, direction `3c/4c`, big-endian lengths, SUM8 and the `4b 4a` trailer. It accepts split and coalesced TCP frames and both observed length conventions.
- If no dimensions arrive within four seconds, the selected preset is attempted. A send does not confirm the dashboard displayed the image.

Android: `gradlew.bat testDebugUnitTest lintDebug assembleDebug`. macOS Swift protocol test: `bash Tools/test_yadea.sh`. Full iOS build requires Xcode.
