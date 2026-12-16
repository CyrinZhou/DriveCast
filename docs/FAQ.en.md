# DriveCast troubleshooting

[User guide](USER-GUIDE.en.md) · [Support](SUPPORT.en.md) · [中文问题排查](FAQ.md)

Discovering an AP, joining its Wi-Fi and displaying a frame are separate steps. Keep the Home status and logs; repeatedly uninstalling deletes useful settings.

| Symptom | Checks |
| --- | --- |
| No dashboard after scanning | Correct brand/size; Wi-Fi and system location enabled; precise-location and nearby permissions granted; dashboard in projection mode. End other projection sessions and avoid repeated rapid scans. |
| Yadea absent from system Wi-Fi list | Try the in-app AP scan. Some `YD…` APs appear there without a visible system SSID. If still absent, confirm whether the official app can enable that dashboard's hotspot. |
| Bluetooth connected but no projection | Bluetooth does not establish the Wi-Fi/transport session. Check the actual dashboard network. |
| Wi-Fi reports no internet | A dashboard AP can be local-only. Retain it as the phone permits; mobile-data routing is controlled by Android and the host. |
| Connected to AP but stuck connecting | Check the dashboard mode, competing sessions, VPN/routing and logs. Check the content preview, then project a local image to separate capture failure from instrument transport. |
| Reconnect requires scanning manually | Current Home Connect triggers scanning itself. Prefer the saved SSID/BSSID; hardware or password changes may require selecting again. An intentional Stop requires a new Connect. |
| Recovery fails after lock/power cycle | Verify the AP returned, permissions remain and battery policies allow operation. A new screen-share session always needs consent. Report whether manual recovery works. |
| Car+ / CarWith does not launch | Select a compatible installed host manually and open its wireless CarLife page if necessary. A built-in Honor converter adapter alone is not a same-phone host. |
| A local image works but CarLife is black | Check the host, its session and component version. If the image also fails, fix the network/profile first. |
| Image/video is black | Reselect a local file with persistent permission; ensure it was not moved or deleted. Test a small, common-format video. |
| Camera or screen share is black | Grant the right permission; close competing camera apps; approve each screen-sharing session. Protected windows may block capture. |
| M Power waits for data | Obtain outdoor GPS, enable notification access for media/turn text, and connect a supported BMS for battery readings. Values are not simulated. |
| Cropping, low FPS or no sound | Check model, negotiated dimensions and content direction. CarLife's requested FPS does not override Yadea's 10 FPS cap. Audio generally uses the phone/Bluetooth device. |
| Messages absent or body empty | Enable reminders and per-app selection, grant notification access, and verify a real system notification exists. Hidden bodies, persistent alerts and group summaries are not reconstructed. |
| Update/network error | Retry or use official Releases. 1.0.0 needs a manual update first. Allow the installing source if requested; never uninstall to bypass a signature/hash mismatch. |
| Cannot save support image | Android 8/9 needs storage-write permission. Later Android saves to `Pictures/DriveCast` through MediaStore. Check free space. The Douyin link may open a browser if the app is absent. |

Feedback should include app version/build, phone/Android, dashboard size/model/firmware, host version, source, steps, Home status, content preview and local-image output results and redacted logs. Do not post passwords, pairing keys, chat bodies or payment evidence. Use the [current project contact](SUPPORT.en.md).
