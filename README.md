# 驰映 · DriveCast

让车联桌面、骑行表盘与手机内容，一键抵达你的仪表。

[English](README.en.md) · [下载 APK](https://github.com/CyrinZhou/DriveCast/releases/latest) · [使用说明](android/README.md) · [反馈问题](https://github.com/CyrinZhou/DriveCast/issues) · [抖音关注 Cyrin](https://v.douyin.com/WT3rs7PtbR4)

驰映是一款 Android 仪表投屏应用，接收同机 CarLife 导航与音乐，也能投送 M Power 表盘、图片、循环视频、手机应用和摄像头画面。连接方式与默认投屏内容统一在设置中配置，首页点击「连接」即可开始。

## 下载与安装

当前版本 **1.0.1（构建 1，Android 内部版本号 2）**，支持 **Android 8.0 及以上**。

- [下载 DriveCast-Android-1.0.1.apk](https://github.com/CyrinZhou/DriveCast/releases/download/android-v1.0.1/DriveCast-Android-1.0.1.apk)
- [发布说明与校验附件](https://github.com/CyrinZhou/DriveCast/releases/tag/android-v1.0.1) · [全部版本](https://github.com/CyrinZhou/DriveCast/releases)
- [对应源码](https://github.com/CyrinZhou/DriveCast/tree/android-v1.0.1) · [版本记录](CHANGELOG.md)

包名为 `com.cyrin.drivecast`，使用驰映专用签名，可与原 CarWithin 共存。独立版 1.0.0 可直接覆盖安装并保留配置；该版尚未接入更新源，请先手动安装 1.0.1。以后可在「设置 → 关于 → 检查更新」获取新版本。

## 主要功能

| 功能 | 使用方式 |
| --- | --- |
| 雅迪 4.3 / 5 / 6 / 7 寸仪表 | AP 热点扫描、默认密码派生、保存目标与自动回连，首次在应用内选择热点 |
| 车联桌面 | 支持 OPPO Car+、小米 CarWith、vivo Jovi InCar、兼容的独立百度 CarLife+ 等同机组件 |
| M Power | 实时 GPS 车速、方向与骑行数据，通勤 / 性能 / BMS 布局及音乐显示 |
| 图片与视频 | 本地图片、循环视频；连接时使用设置中保存的内容 |
| 应用与手机屏幕 | 使用 Android 系统屏幕共享，需要按系统提示授权 |
| 摄像头 | 前后摄像头实时投屏 |
| 消息通知 | 可选微信、QQ、企业微信、短信提醒，支持正文与显示时长设置 |
| 其他仪表与 BMS | 保留上游多品牌协议预设和只读 BMS 功能，适配程度依车型与固件而异 |

## 开始使用

1. 开启手机 Wi-Fi 与系统定位，按提示授予精确位置、附近设备等所需权限。
2. 在设置中选择仪表、车联组件和默认投屏内容。图片、视频需要先选择文件。
3. 回首页点击「连接」。首次选择扫描到的仪表热点，并确认 Android 的 Wi-Fi 连接提示；保存后会主动回连。
4. 网络就绪后启动已选 Car+ 等组件或其他投屏内容。需要修改投屏内容时返回设置，结束时在首页停止。

雅迪连接与回连已有用户实车反馈，不代表所有尺寸和固件均已实测。屏幕共享每次新会话需要系统确认；消息通知需单独授权通知访问。其他品牌请结合[原始车型资料](docs/dashboards/README.md)核对协议与年款。

[完整功能与验证范围](docs/drivecast-android.md) · [雅迪连接说明](docs/yadea-projection.md) · [Android 说明](android/README.md)

## 反馈、关注与支持

- 问题与建议：[GitHub Issues](https://github.com/CyrinZhou/DriveCast/issues)。请提供手机、Android 版本、车型 / 仪表尺寸、固件、复现步骤及脱敏日志。
- 邮箱：[cyrin.zhou@foxmail.com](mailto:cyrin.zhou@foxmail.com)
- 抖音：[关注 Cyrin](https://v.douyin.com/WT3rs7PtbR4)。应用内可查看和保存抖音码。

<img src="docs/images/douyin.jpg" alt="Cyrin 的抖音码" width="220">

赞赏自愿，反馈同样有助于改进体验。应用的「联系与支持」包含支付宝收款码与微信赞赏码，并支持原图保存。

<details>
<summary>查看赞赏码</summary>

<img src="docs/images/alipay.jpg" alt="Cyrin 的支付宝收款码" width="220">
<img src="docs/images/wechat-appreciation.jpg" alt="Cyrin 的微信赞赏码" width="220">

</details>

## 构建与发布

需要 JDK 21、Android SDK 37 和 Python 3.11+（生成发布清单时使用）。

```sh
cd android
./gradlew testDebugUnitTest lintDebug assembleDebug
```

Windows 使用 `gradlew.bat`。正式包必须使用相同专用签名，后续发布递增 `buildNumber`。发布脚本从实际 APK 读取版本、包名与证书，生成 `update.json`、SHA-256 和标准命名安装包；`android-v*` 标签触发 GitHub Actions 检查及签名发布。

[源码构建与签名](SOURCE-BUILD.md) · [APK 发布与更新协议](UPDATE-PROTOCOL.md) · [贡献指南](CONTRIBUTING.md)

## 来源与许可

驰映基于 [xmz28/CarWithin](https://github.com/xmz28/CarWithin) 开发，保留上游版权与贡献者署名。M Power 参考 [YadaFlow](https://github.com/BanananaKK/YadaFlow)，雅迪连接适配参考 [yadea-screen-helper](https://github.com/ydl52/yadea-screen-helper) 的公开协议行为。

整体代码按 [AGPL-3.0-only](LICENSE) 发布，第三方模块按各自许可分发，详见 [Android 第三方声明](android/THIRD_PARTY_NOTICES.md)。仓库中的 Swift / iOS 代码与历史协议文档继承自上游，本次 DriveCast 发布仅提供 Android APK，不提供新的 iOS 发行包。历史资料中的上游链接保留其原始出处。
