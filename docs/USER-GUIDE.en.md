# DriveCast user guide

[中文手册](USER-GUIDE.md) · [FAQ](FAQ.en.md) · [Support](SUPPORT.en.md) · [Documentation index](README.md)

DriveCast currently ships Android APKs only. It projects a same-phone CarLife interface or a selected content source to a compatible dashboard. Configure the model and source in Settings; use Home to connect and stop. This guide describes the current project's menus and implementation.

## Install and update

Requires Android 8.0+. Download `DriveCast-Android-<version>.apk` from [official Releases](https://github.com/CyrinZhou/DriveCast/releases/latest). Android may request permission for the browser, file manager or DriveCast to install packages; final installation always requires system confirmation.

The application ID is `com.cyrin.drivecast`. Update an existing independent DriveCast installation in place with the same official signing key and a higher versionCode; keep the old app if a signature check fails. Independent 1.0.0 needs a manual update to 1.0.1 or later to enable the new update source. Older apps with a different application ID can coexist, with separate settings and permissions.

CarLife mode needs a compatible OPPO Car+, Xiaomi CarWith, vivo Jovi InCar or standalone Baidu CarLife+ host. Other content sources do not require that host.

## First connection

1. End other active dashboard projection sessions and put the dashboard in its supported connection/projection mode.
2. Enable phone Wi-Fi and system location. Grant precise location and the nearby Wi-Fi/Bluetooth permissions requested for your Android version and chosen feature.
3. In Settings → Connection → Instrument & receiver, choose the correct brand, size and protocol. For CarLife, select an installed compatible host under Settings → Projection Content → CarLife desktop.
4. Select default content in Settings → Projection Content. Choose files or grant camera/GPS permission as required.
5. Establish the network using the selected profile's entry in the [multi-brand connection guide](dashboards/README.en.md). Yadea can scan from Home → Connect and show an in-app AP chooser before Android's approval; other profiles use their respective Wi-Fi Direct, AP or Bluetooth flow.
6. Once the network is ready, DriveCast attempts to start the selected host or source. Check the dashboard itself for successful display. Stop before changing the model or content; affected options can be disabled during a session.

## Yadea discovery and reconnect

Yadea has 4.3/5/6/7-inch profiles; negotiated sizes can differ from panel dimensions. See the [Yadea guide](yadea-projection.en.md). User feedback confirms an existing dashboard connection and recovery, not every model or firmware.

Tap Connect on Home, select your own `YD…` AP, and approve Android's connection request. An AP such as `YD63254857ICM` may be visible in the app scanner even when absent from the system Wi-Fi list. The app uses its supported default credential rules and saves the SSID/BSSID and credential after connection.

For later use, launch DriveCast and tap Connect; no separate Scan Instrument step is required. Recovery prefers the saved target when its AP returns. Bluetooth being connected does not prove Wi-Fi projection is ready. Automatic recovery is subject to scan throttling, permission and battery policies; it is not a promise to wake every dashboard firmware or run forever in the background. If no AP is visible, confirm its mode and whether the official app can enable it.

An intentional stop or ended capture session should not restart unexpectedly. Tap Connect to begin again. A changed password, dashboard hardware or BSSID can require selecting the target again.

## Content sources

| Source | Setup and limitations |
| --- | --- |
| CarLife desktop | Choose a compatible installed host; some systems still require opening its wireless CarLife page manually. The Honor built-in adapter package alone is not a same-phone host. |
| M Power | Choose commuting/performance/BMS layout and system/light/dark appearance. Uses actual GPS; media/turn text needs notification access and BMS needs a real connected module. |
| Image | Select a local file with persistent read permission; deleting/moving it or changing phones may require reselection. |
| Video | Select a local video; frames follow playback time and loop. Optional sound uses the phone's current audio device. |
| App / phone screen | Confirm Android's share dialog for each new session. Single-app sharing depends on the Android version. Protected/security content may remain black. |
| Camera | Grant camera permission, choose rear or front, and close other apps using the camera. Stopping releases capture resources. |

Stop, return to Settings and reconnect to change sources. DriveCast does not store screen-sharing tokens to bypass new consent, fabricate GPS/BMS readings, or generate navigation routes from missing notifications.

## Preview and direction

Every source except CarLife has a preview. Images use the selected file; videos show a thumbnail and can play a muted preview. M Power uses the current renderer with explicitly labeled sample readings. Camera and app sharing show actual capture after Android permission. Preview does not initiate an instrument connection or output. Leaving the content page stops a local preview without stopping a normal projection session. App sharing can continue while viewing the target app; camera and media previews stop in the background.

Non-CarLife sources independently save clockwise 0/90/180/270-degree rotation, horizontal mirroring and vertical flipping. Rotation precedes mirroring in displayed coordinates, and image EXIF orientation is corrected first. Preview and projection share the same transform and never modify the original file. Stop before changing direction.

Connection options are directly on the main Settings page. The QR entry is on Home; separate output, test-pattern and manual CarLife-send controls have been removed. CarLife host, frame rate, audio and navigation appear under the CarLife content source. Battery/BMS connection, overlays and statistics are at the bottom of Projection Content.

## Audio, display and browser output

Most dashboards receive video while audio uses the phone, a headset or a Bluetooth helmet. The CarLife frame-rate setting is a request to its local host; actual rates are limited by each transport. Yadea JPEG is capped at 10 FPS or a lower rate required by the dashboard. Choose the correct instrument profile and use the source direction controls for non-CarLife content.

Display area: stop instrument projection, then open Settings → Connection → Display area to adjust left/right/top/bottom margins. Apply saves them per instrument profile for the next session; Restore defaults uses that profile's initial margins. Existing saved margins are retained.

For LAN browser output, put the receiver on a mutually reachable network and open the current address shown on Home. It is a local address. Wi-Fi audio additionally needs its output option and Enable Sound on the receiver page. VPNs, isolation and hotspot policies can block access.

## Notifications and BMS

In Settings → Message Notifications, enable reminders, grant notification access in Android, select WeChat/QQ/WeCom/SMS, and choose whether to show bodies and a 3/6/10-second duration. Test with a real new notification. Notification access is different from permission to post DriveCast notifications. Hidden text cannot be reconstructed; persistent notifications and grouped summaries are excluded. Messages remain in local memory and are not uploaded or stored as chat history.

For supported BMS modules, scan and select one in Settings → Projection Content → Battery & BMS, grant Bluetooth access and verify actual readings before using the M Power BMS layout. Reading is read-only; fields and compatibility depend on module firmware. Review exported CSV/logs before sharing.

## Stop, background operation and migration

Stop from Home after use. Allow background operation or unrestricted battery use when lock-screen projection is required, but Android may still end the session. If it has ended, reconnect from Home. New screen-sharing sessions require fresh consent.

A new phone, cleared app data or reinstall needs new permissions, dashboard selection and file access. Dashboard credentials, pairing records and content authorizations are excluded from automatic migration. Gallery images and user exports are managed separately by the system/file manager.

## Updates and help

Settings → About → Check for updates uses [DriveCast Releases](https://github.com/CyrinZhou/DriveCast/releases). Automatic checks run while the foreground app is idle: normally daily after success, or after 15 minutes on failure. API/network failures try the public Latest manifest. Downloads check size, SHA-256, package, version and the installed signature before Android installation.

See the [FAQ](FAQ.en.md), [support template](SUPPORT.en.md) and [Chinese permissions detail](PERMISSIONS.md). The [documentation index](README.md) covers this project's usage, development and releases. The [instrument catalog](COMPATIBILITY-REFERENCE.en.md) lists all current profiles and links to the [multi-brand connection guide](dashboards/README.en.md).
