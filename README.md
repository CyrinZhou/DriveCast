# 驰映 · DriveCast

让车联桌面、骑行表盘与手机内容，一键抵达你的仪表。

[English](README.en.md) · [下载 APK](https://github.com/CyrinZhou/DriveCast/releases/latest) · [完整使用手册](docs/USER-GUIDE.md) · [常见问题](docs/FAQ.md) · [文档中心](docs/README.md)

驰映是 Android 仪表投屏应用，支持雅迪热点扫描与保存目标回连，也可使用兼容的多品牌仪表档位。首页连接，设置中保存仪表、车联组件和默认投屏内容。

## 安装与快速开始

当前版本 **1.0.2（构建 2，versionCode 3）**，支持 Android 8.0+。包名 `com.cyrin.drivecast`，沿用驰映专用签名。

[下载 1.0.2 APK](https://github.com/CyrinZhou/DriveCast/releases/download/android-v1.0.2/DriveCast-Android-1.0.2.apk) · [发布说明与校验附件](https://github.com/CyrinZhou/DriveCast/releases/tag/android-v1.0.2) · [版本记录](CHANGELOG.md)

1. 开启 Wi-Fi 与系统定位，按提示授予所需权限。
2. 在设置中选择仪表与投屏内容；车联桌面需兼容的 Car+、CarWith、Jovi InCar 或独立百度 CarLife+，媒体先选择文件。
3. 首页点「连接」。首次在应用内选择自己的热点并确认 Android 的连接请求；以后按保存目标主动回连。
4. 网络就绪后尝试启动已选组件或内容。修改内容前先停止，使用结束在首页停止投屏。

1.0.1 可覆盖升级并保留配置。独立版 1.0.0 未启用新更新源，请先手动安装本版；旧 CarWithin 包名应用可共存，配置不自动迁移。雅迪热点可能出现在应用 AP 扫描中而不在系统 Wi-Fi 列表中显示；蓝牙连接不等于投屏 Wi-Fi 已就绪。

## 功能一览

| 功能 | 内容与限制 |
| --- | --- |
| 雅迪 4.3 / 5 / 6 / 7 寸 | AP 扫描、默认凭据、目标保存与回连；尺寸和能力取决于仪表固件 |
| 车联桌面 | 接收兼容同机 CarLife 导航与音乐，支持触控和仪表输出 |
| M Power | 真实 GPS、通勤 / 性能 / BMS 布局、可选音乐与转向文字 |
| 本地内容 | 图片、循环视频、Android 应用 / 屏幕共享、前后摄像头 |
| 消息通知 | 微信、QQ、企业微信、短信，可选择正文与提醒时长 |
| 其他输出与电池 | 兼容多品牌协议预设、局域网浏览器和只读 BMS，按实际型号验证 |

用户已验证已有雅迪仪表的连接与回连，不能推断所有尺寸和固件都已实测。屏幕共享每次新会话需系统确认；高帧率和屏幕内容受协议、系统与组件限制。详细步骤与排查见下方文档。

## 文档导航

| 我需要… | 文档 |
| --- | --- |
| 安装、首次连接与每天使用 | [完整使用手册](docs/USER-GUIDE.md) |
| 扫不到仪表、卡住、黑屏、断线或更新失败 | [常见问题](docs/FAQ.md) |
| 理解权限和数据保存 | [权限与数据](docs/PERMISSIONS.md) |
| 查看当前联系方式、抖音和赞赏码 | [支持与关注](docs/SUPPORT.md) |
| 查实现、车型资料与验证范围 | [文档中心](docs/README.md) |
| 构建或发布 | [源码与签名](SOURCE-BUILD.md)、[发布协议](UPDATE-PROTOCOL.md) |

## 联系与支持

[GitHub Issues](https://github.com/CyrinZhou/DriveCast/issues) · [cyrin.zhou@foxmail.com](mailto:cyrin.zhou@foxmail.com) · [抖音关注 Cyrin](https://v.douyin.com/WT3rs7PtbR4) · [自愿赞赏](docs/SUPPORT.md)

赞赏图片和抖音码统一在支持页与应用内提供。问题反馈请注明手机、系统、仪表与车联组件版本，附复现步骤和脱敏日志。

## 开发与来源

JDK 21、Android SDK 37.0 / Build Tools 37.0.0。在 `android/` 运行 `./gradlew testDebugUnitTest lintDebug assembleDebug`，Windows 使用 `gradlew.bat`。PR 与发布工作流包含单元测试、Lint、签名与实际 APK 清单校验。

整体采用 [AGPL-3.0-only](LICENSE)，来源及原作者版权集中于[第三方声明](android/THIRD_PARTY_NOTICES.md)。继承的 Swift/iOS 源码与历史记录用于研究和开发，本项目当前仅发布 Android APK。项目支持入口统一属于驰映，上游署名与许可不作为驰映联系方式。
