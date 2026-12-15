# 驰映 · DriveCast Android

**简体中文** · [English](README.en.md) · [项目主页](../README.md) · [下载 APK](https://github.com/CyrinZhou/DriveCast/releases/latest)

当前版本 **1.0.1（构建 1，versionCode 2）**。Android 8.0+，独立包名 `com.cyrin.drivecast`，使用驰映专用签名；覆盖独立版 1.0.0 可保留配置，与旧 CarWithin 并存。

## 开始使用

1. 打开 Wi-Fi 与系统定位，在设置中选择仪表型号和默认投屏内容。
2. 车联桌面可选择 OPPO Car+、小米 CarWith、vivo Jovi InCar 或兼容的独立百度 CarLife+；图片与视频先选择本地文件。
3. 首页点「连接」主动扫描和回连。首次在应用内选择仪表热点，再确认 Android 的 Wi-Fi 连接提示。保存后不必先进入连接设置扫描。
4. 网络就绪后自动启动所选内容。修改内容需返回设置，结束时在首页停止。遇到问题可在「连接设置」使用动态测试图和诊断日志。

首次按提示授予精确位置、附近设备等所需权限。Android 会限制后台扫描，手机省电设置也可能影响锁屏投屏；需要持续运行时，将驰映的省电策略设为允许后台运行。

## 投屏内容与通知

「设置 → 投屏内容」保存下一次连接使用的来源：

| 来源 | 使用条件 |
| --- | --- |
| 车联桌面 | 兼容的同机 CarLife 组件 |
| M Power | GPS 权限；音乐、导航转向文字可选通知访问；BMS 使用只读数据 |
| 图片 / 视频 | 系统文件选择器授权；视频循环播放 |
| 应用 / 手机屏幕 | 每次新会话需要 Android 屏幕共享确认 |
| 前 / 后摄像头 | 摄像头权限 |

「设置 → 消息通知」可开启微信、QQ、企业微信、短信提醒，选择正文与显示时长，并按提示授权通知访问。持续通知与分组摘要不投送；消息仅在内存处理，不上传或保存聊天记录。

## 仪表适配

雅迪 4.3 / 5 / 6 / 7 寸沿用 AP 扫描、默认密码派生和保存目标回连。用户已验证已有雅迪仪表的连接与回连，不代表全部尺寸、年款和固件均已覆盖。[雅迪说明](../docs/yadea-projection.md)

保留九号、台铃、极核、本田、春风、凯越等上游预设，实验档仍需对应硬件验证。[历史车型资料](../docs/dashboards/README.md)中的版本为上游历史版本，不能作为 DriveCast 的升级编号。

## 更新与支持

「设置 → 关于 → 检查更新」读取 [CyrinZhou/DriveCast Releases](https://github.com/CyrinZhou/DriveCast/releases)。自动检查在前台空闲时执行，成功后间隔 24 小时，失败后 15 分钟重试。安装前校验包名、版本、SHA-256 与签名，最终由 Android 确认安装。旧独立版 1.0.0 请先手动安装 1.0.1 以启用新源。

「联系与支持」提供 [GitHub 问题反馈](https://github.com/CyrinZhou/DriveCast/issues)、邮箱 [cyrin.zhou@foxmail.com](mailto:cyrin.zhou@foxmail.com)、[抖音关注](https://v.douyin.com/WT3rs7PtbR4)、抖音码、支付宝收款码和微信赞赏码。图片可预览并按原始 JPEG 保存到相册 `Pictures/DriveCast`；Android 8/9 保存需存储权限，Android 10+ 不额外申请相册权限。

## 从源码构建

需要 JDK 21、Android SDK 37。进入 `android/`：

```powershell
.\gradlew.bat testDebugUnitTest lintDebug assembleDebug
```

Linux/macOS 使用 `./gradlew`。Debug APK 在 `app/build/outputs/apk/debug/`。版本和构建次数定义于 `app/build.gradle.kts`。正式发布沿用专用签名，不能用开发签名替代。

[构建与签名配置](../SOURCE-BUILD.md) · [发布清单与 GitHub Actions](../UPDATE-PROTOCOL.md) · [功能与验证详情](../docs/drivecast-android.md) · [第三方声明](THIRD_PARTY_NOTICES.md)
