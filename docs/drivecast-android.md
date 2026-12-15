# 驰映 · DriveCast Android 1.0.1

Android 应用名称为「驰映」，项目为 [CyrinZhou/DriveCast](https://github.com/CyrinZhou/DriveCast)。包名及代码命名空间为 `com.cyrin.drivecast`，当前版本 `1.0.1（构建 1）`，内部版本号 `2`。独立首版的构建次数从 `0` 开始；Android 要求 `versionCode` 为正整数。沿用独立版专用签名，可覆盖 1.0.0 并保留配置，与旧 CarWithin 包名共存。全新安装需要重新选择仪表、文件和权限。上游许可、作者与贡献者署名保留。

## 签名与版本

版本由 `android/app/build.gradle.kts` 中的 `versionName` 与 `buildNumber` 控制，`versionCode = buildNumber + 1`，不随每次编译自动增加。后续发布递增 `buildNumber`，更新清单的 `versionCode` 必须填写 APK 的内部版本号。

本机专用签名文件位于 `.local/signing/drivecast-release.jks`，凭据配置为 `android/keystore.properties`，均被 Git 忽略。本机 Debug 和 Release 使用该新签名。请私下备份这两个文件，后续更新继续使用同一签名；不要提交密钥或密码。

其他构建环境可创建 `android/keystore.properties`，填写 `storeFile`、`storePassword`、`keyAlias`、`keyPassword`。没有配置时，Debug 使用 Android 开发签名，Release 生成未签名包。`storeFile` 相对 `android/` 解析。正式更新源为本仓库 Releases，使用 APK 生成的 `update.json`，自动检查、手动检查和历史记录均已启用。1.0.0 没有配置该源，请先手动安装 1.0.1；后续升级使用相同专用签名和更高内部版本号。详见[发布协议](../UPDATE-PROTOCOL.md)。

## 首页与连接

- 打开应用进入首页；在设置中选择仪表型号与默认投屏内容。
- 首页点击「连接」会主动启动已保存雅迪仪表的热点扫描与回连，不再要求先到连接设置点击扫描。
- 首次没有保存记录时，显示应用内热点选择框。选择后仍由 Android 确认加入 Wi-Fi；不跳转系统 Wi-Fi 设置。
- 选择「车联桌面」时，仪表网络就绪后启动已选的 Car+、CarWith 等组件。其他来源直接使用保存的内容。
- 停止会关闭内容采集和投屏；点击连接可重新开始。原有多品牌预设、动态测试图、CarLife、声音、BMS 和诊断入口保留在设置。

## 投屏内容

| 来源 | 设置与数据 | 系统授权 |
| --- | --- | --- |
| 车联桌面 | 使用原有本机 CarLife 功能与车联组件选择 | 原有连接权限 |
| M Power | YadaFlow 的 M Power 主题；通勤、性能、BMS 布局；系统/亮/暗外观 | GPS 位置；音乐及高德转向可选通知访问 |
| 图片 | 系统文件选择器保存 URI 读取权限，启动时解码有界图片 | 选择该文件 |
| 视频 | 按播放时钟取帧，循环播放；声音可从手机输出 | 选择该文件 |
| 应用/屏幕 | Android MediaProjection，支持系统单应用共享或整个屏幕 | 每次新会话由系统确认 |
| 摄像头 | Camera2 前后摄像头，停止后释放资源 | 摄像头权限 |

M Power 速度、方位、海拔来自真实 GPS；GPS 超时后显示等待，不模拟车速。里程和计时从本次启动累计。BMS 使用已选电池的只读数据，音乐使用已授权的媒体会话。高德提示只显示通知中实际包含的转向文字，不构造路线图。新来源复用现有帧与仪表传输路径，不修改雅迪封包。

## 消息与支持

在设置的「消息通知」开启提醒，并授权 Android 通知访问。可分别选择微信、QQ、企业微信和短信，控制正文显示以及 3/6/10 秒提醒时长。持续通知和分组汇总不投送。消息保留在内存，移除或超时后清除覆盖层，不上传或保存聊天记录。

联系邮箱为 `cyrin.zhou@foxmail.com`，问题反馈进入 [DriveCast Issues](https://github.com/CyrinZhou/DriveCast/issues)。「设置 → 联系与支持」和「关于 → 赞赏与支持」包含[抖音关注](https://v.douyin.com/WT3rs7PtbR4)、用户提供的抖音码、支付宝收款码和微信赞赏码，可查看原图并保存到相册 `Pictures/DriveCast`。保存直接复制原始 JPEG 字节；Android 8/9 保存时需要存储权限，Android 10 及以后不额外请求相册权限。

## 验证

本地构建：`gradlew.bat testDebugUnitTest lintDebug assembleRelease assembleDebug`。

Android 15 模拟器：新版首页与设置、首次连接弹窗、M Power 三种布局、图片两次启动、循环视频帧、前后摄像头及资源释放、通知覆盖层清除、屏幕共享系统授权与实际帧采集。设备测试在 `ProjectionContentCaptureTest.kt`；视频夹具由测试运行器复制到目标应用缓存。

独立首版 1.0.0 已通过 168 项 JVM 与 7 项 Android 测试，正式包在模拟器与旧包共存，两张收款图的保存结果与原始 JPEG 逐字节一致。1.0.1 增加更新产品身份、外部包名、错误哈希、附件地址、缺失清单和草稿过滤的回归验证，并继续使用相同专用签名。新发布的大小、APK 哈希和证书指纹从实际最终文件生成，随 Release 提供。

1.0.1 本地验证：176 项 JVM、7 项 Android 运行测试通过，Lint 无错误；正式 Release 可覆盖 1.0.0。抖音码保存结果与用户原始 JPEG 逐字节一致，预览与外部链接跳转通过。更新列表 API 限流或不可达时，备用路径读取正式 Latest 附件清单；无效的最新清单仍会明确失败。

实车基础：用户已验证旧包名测试版 1.1.8 的雅迪热点连接、投屏与自动回连。独立版沿用既有连接和投屏功能，新增来源、Car+ 前台启动、真实消息提醒和长时间后台运行仍需安装后验证。模拟器不代替对应仪表实测。

M Power 来源与许可见 [Android 第三方声明](../android/THIRD_PARTY_NOTICES.md)。
