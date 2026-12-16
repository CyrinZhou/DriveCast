# 驰映 · DriveCast

让导航、骑行数据与手机内容，一键抵达你的仪表。

[English](README.en.md) · [下载 APK](https://github.com/CyrinZhou/DriveCast/releases/latest) · [文档中心](docs/README.md) · [反馈问题](https://github.com/CyrinZhou/DriveCast/issues)

驰映是一款面向骑行仪表的 Android 投屏应用。日常通勤时使用车联导航，查看 M Power 骑行数据；停车后也可以投放图片、视频、应用画面或手机摄像头。投屏来源在设置中保存，下次从首页连接即可沿用。

针对雅迪，驰映通过 AP 扫描发现仪表热点，首次在应用内选择，连接成功后保存目标。再次点击首页「连接」会主动扫描并尝试回连，无需先去设置中扫描；默认车联桌面会尝试自动启动兼容的 Car+ 等组件。

**Android 8.0+ · 当前版本 1.0.2 · 独立包名 `com.cyrin.drivecast`**

## 仪表功能预览

以下展示**投到仪表上的横屏功能画面**。图片由当前 Android 版的 M Power 渲染器与消息覆盖层直接输出，使用示例 GPS、音乐、BMS 和消息数据，**不是实车拍摄**。预览按 800×384 画幅以 2 倍像素导出；实际画幅随仪表协商，速度和电池读数来自实际设备，不会由这些示例数据填充。

### M Power · 通勤

中央车速、转向提示、正在播放、加速计时，以及本次里程、时长、海拔和均速。同屏查看常用骑行信息；高德通知提供转向文字，不生成路线地图。

![仪表投屏预览：M Power 通勤，展示车速、转向、音乐与骑行数据，使用示例数据](docs/images/instrument/m-power-commute.png)

### M Power · 性能

突出车速、0–50 加速计时、实时功率和峰值功率。功率等电池字段需要连接兼容的 BMS。

![仪表投屏预览：M Power 性能，展示加速计时与实时功率，使用示例数据](docs/images/instrument/m-power-sport.png)

### M Power · BMS

查看电池电量、电压、电流、温度和单体压差。下图使用亮色外观；M Power 可在设置中选择跟随系统、亮色或暗色。

![仪表投屏预览：亮色 M Power BMS，展示电压、电流、温度与压差，使用示例数据](docs/images/instrument/m-power-bms.png)

### 消息提醒

新消息在当前投屏画面上方短暂显示，支持微信、QQ、企业微信和短信；可选择应用、隐藏正文和设置提醒时长。

![仪表投屏预览：微信示例消息叠加在 M Power 表盘上方](docs/images/instrument/message-overlay.png)

## 可以投什么

| 功能 | 仪表上的体验 | 使用条件 |
| --- | --- | --- |
| 车联桌面 | 使用兼容组件提供的导航、音乐与车联界面 | 同手机兼容的 OPPO Car+、小米 CarWith、vivo Jovi InCar 或独立 CarLife+；启动与确认依组件而异 |
| M Power | 通勤、性能、BMS 三种布局，集中显示骑行信息 | 速度等依赖 GPS；电池字段需 BMS，媒体和转向通知需通知访问 |
| 图片 | 显示选定的本地图片 | 在设置中选择文件并保留读取授权 |
| 视频 | 循环播放选定的本地视频，可选择是否播放声音 | 声音由手机当前音频设备输出 |
| 应用 / 手机屏幕 | 显示单个应用或手机屏幕的采集画面 | 每次会话需 Android 屏幕共享授权，单应用共享依系统版本 |
| 手机摄像头 | 显示前置或后置摄像头画面 | 需要摄像头权限 |
| 消息通知 | 在当前投屏画面上叠加提醒 | 需要通知访问，可关闭正文 |

详细设置、声音与权限说明见[使用手册](docs/USER-GUIDE.md#4-选择投屏内容)。

## 连接与回连

1. **设置一次**：进入「设置」，选择仪表档位和默认投屏内容；媒体来源先选好文件。
2. **首次连接**：回首页点「连接」。雅迪会显示扫描到的仪表热点，在应用内选择后按 Android 提示确认加入，无需跳到系统 Wi-Fi 设置手动填写。
3. **下次使用**：首页点「连接」即可发起扫描、恢复已保存的仪表并启动默认内容；热点恢复后，在当前连接请求与系统允许的条件下尝试回连。

主动停止会结束当前会话。屏幕共享、摄像头和通知等来源仍需对应的系统授权。完整步骤见[首次连接与自动回连](docs/USER-GUIDE.md#3-雅迪首次连接与自动回连)。

## 仪表与设备

雅迪已接入 **4.3 / 5 / 6 / 7 寸**协议档位，优先使用仪表协商的尺寸；用户已确认现有仪表能够连接、投屏和自动回连。不同尺寸、固件与手机组合仍需分别验证，详见[雅迪连接与协议说明](docs/yadea-projection.md)。

项目同时保留多品牌仪表预设与 BMS 只读协议，具体支持范围见[兼容资料汇总](docs/COMPATIBILITY-REFERENCE.md)。历史 iOS 与上游资料是开发参考，当前发布平台为 Android。

## 下载与升级

从 [GitHub Releases](https://github.com/CyrinZhou/DriveCast/releases/latest) 下载正式 APK。驰映使用独立包名和专用签名；后续正式版保持签名一致，可覆盖升级并保留设置。

「设置 → 关于 → 检查更新」使用本仓库的发布信息，下载后核对安装包完整性、包名、版本和签名，再交给 Android 确认安装。独立版 1.0.0 需先手动安装新版本，之后可使用应用内更新。版本变化见[更新记录](docs/CHANGELOG.md)。

## 使用文档与项目开发

- [完整使用手册](docs/USER-GUIDE.md)：安装、首次连接、自动回连与各投屏功能。
- [常见问题](docs/FAQ.md)：扫描、黑屏、断连、通知和更新排查。
- [权限与数据](docs/PERMISSIONS.md) · [支持与关注](docs/SUPPORT.md)。
- [构建与签名](docs/SOURCE-BUILD.md) · [发布协议](docs/UPDATE-PROTOCOL.md) · [版本记录](docs/CHANGELOG.md)。
- [全部文档](docs/README.md)：当前使用说明、开发资料和历史协议记录。

根目录 README 是项目与产品介绍，详细操作、开发资料统一维护在 `docs/`，历史资料位于 `docs/history/`。

## 反馈与支持

[GitHub Issues](https://github.com/CyrinZhou/DriveCast/issues) · [cyrin.zhou@foxmail.com](mailto:cyrin.zhou@foxmail.com) · [抖音关注 Cyrin](https://v.douyin.com/WT3rs7PtbR4)

反馈请附手机系统、仪表型号与固件、投屏来源及复现步骤。[支持与关注](docs/SUPPORT.md)提供完整反馈模板、赞赏码与抖音码。

代码采用 [AGPL-3.0-only](LICENSE)。感谢协议与功能参考项目 [yadea-screen-helper](https://github.com/ydl52/yadea-screen-helper)、[YadaFlow](https://github.com/BanananaKK/YadaFlow) 及原始代码贡献者；原作者和模块许可见[第三方声明](android/THIRD_PARTY_NOTICES.md)。
