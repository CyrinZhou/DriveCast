# 驰映 Android 快速开始

[English](README.en.md) · [项目主页](../README.md) · [完整使用手册](../docs/USER-GUIDE.md) · [常见问题](../docs/FAQ.md)

当前 **1.0.2（构建 2，versionCode 3）**，Android 8.0+。包名 `com.cyrin.drivecast`，专用签名与独立版保持一致。首次安装需授权；覆盖独立版可保留设置，旧包名应用可共存。

1. 从[正式 Releases](https://github.com/CyrinZhou/DriveCast/releases/latest)安装 APK。1.0.0 需手动升级，新版支持应用内检查更新。
2. 打开 Wi-Fi、定位并按提示授权。在设置中选择仪表、组件和默认投屏内容。
3. 车联桌面需兼容的 Car+ / CarWith / Jovi InCar / 百度 CarLife+；图片、视频先选择本地文件。
4. 首页点击连接：首次选择仪表 AP 并确认 Android 弹窗，之后主动回连保存的目标，不需要先点击扫描。
5. 网络就绪后按所选来源启动。需要更改内容先停止、进入设置修改，再连接；使用结束在首页停止。

## 操作说明

- [完整手册](../docs/USER-GUIDE.md)：逐项介绍连接、回连、M Power、媒体、屏幕共享、摄像头、通知、声音、后台和更新。
- [排查指南](../docs/FAQ.md)：按扫描、连接、画面、音频、通知、BMS 和升级现象排查。
- [权限与数据](../docs/PERMISSIONS.md)：解释精确位置、附近设备、通知访问、文件授权和换机边界。
- [雅迪指南](../docs/yadea-projection.md)：尺寸、AP、SSID/BSSID 与协议限制。
- [支持与关注](../docs/SUPPORT.md)：当前项目、邮箱、抖音和赞赏码。

## 兼容与构建

雅迪已有仪表连接与回连获得用户确认，其他尺寸、固件和多品牌实验档需对应实车验证。协议历史记录见[文档中心](../docs/README.md)，不能直接替代 Android 使用说明。

JDK 21、Android SDK `platforms;android-37.0` 与 Build Tools 37.0.0。在本目录执行：

```powershell
.\gradlew.bat testDebugUnitTest lintDebug assembleDebug
```

Linux/macOS 使用 `./gradlew`。Debug APK 在 `app/build/outputs/apk/debug/`。正式发布沿用专用签名并递增构建次数，详见[源码与签名](../SOURCE-BUILD.md)、[发布协议](../UPDATE-PROTOCOL.md)和[第三方声明](THIRD_PARTY_NOTICES.md)。
