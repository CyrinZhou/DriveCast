# DriveCast

<img src="docs/images/brand/drivecast.png" alt="DriveCast" width="88">

让导航、骑行数据与手机内容，一键抵达你的仪表。

[English](README.en.md) · [下载 APK](https://github.com/CyrinZhou/DriveCast/releases/latest) · [文档中心](docs/README.md) · [反馈问题](https://github.com/CyrinZhou/DriveCast/issues)

DriveCast 是一款面向骑行仪表的 Android 投屏应用。日常通勤时使用车联导航，查看 M Power 骑行数据；停车后也可以投放图片、视频、应用画面或手机摄像头。投屏来源在设置中保存，下次从首页连接即可沿用。

DriveCast 内置电动车与摩托车多品牌仪表档位，按仪表方案使用 Wi-Fi Direct、AP 热点或蓝牙配网。首页负责连接与启动默认内容，连接设置集中在设置中；车联桌面会尝试启动兼容的 Car+、CarWith 等组件。

**Android 8.0+ · 当前版本 1.0.3 · 独立包名 `com.cyrin.drivecast`**

## 可以投什么


| 功能            | 仪表上的体验                               | 使用条件                                                                                    |
| --------------- | ------------------------------------------ | ------------------------------------------------------------------------------------------- |
| 车联桌面        | 使用兼容组件提供的导航、音乐与车联界面     | 同手机兼容的 OPPO Car+、小米 CarWith、vivo Jovi InCar 或独立 CarLife+；启动与确认依组件而异 |
| M Power         | 通勤、性能、BMS 三种布局，集中显示骑行信息 | 速度等依赖 GPS；电池字段需 BMS，媒体和转向通知需通知访问                                    |
| 图片            | 显示选定的本地图片                         | 在设置中选择文件并保留读取授权                                                              |
| 视频            | 循环播放选定的本地视频，可选择是否播放声音 | 声音由手机当前音频设备输出                                                                  |
| 应用 / 手机屏幕 | 显示单个应用或手机屏幕的采集画面           | 每次会话需 Android 屏幕共享授权，单应用共享依系统版本                                       |
| 手机摄像头      | 显示前置或后置摄像头画面                   | 需要摄像头权限                                                                              |
| 消息通知        | 在当前投屏画面上叠加提醒                   | 需要通知访问，可关闭正文                                                                    |

详细设置、声音与权限说明见[使用手册](docs/USER-GUIDE.md#4-选择投屏内容)。

## 仪表功能预览

以下展示**面向仪表的横屏功能预览**。车联桌面使用用户提供的原图；M Power 与消息提醒由当前 Android 渲染器输出，使用示例数据。实际画幅随仪表协商。

### CarLife · 车联桌面

连接兼容的 Car+、CarWith、Jovi InCar 或独立 CarLife+ 后，仪表显示对应组件提供的导航、音乐及车联桌面。下图为用户提供的原图，展示地图与音乐同屏的车联界面；具体布局由手机上的车联组件决定。设置和连接步骤见[车联组件说明](docs/USER-GUIDE.md#车联桌面与组件)。

![用户提供的车联横屏原图：地图、音乐控制与车联快捷入口](docs/images/instrument/carlife-user.jpg)

### M Power · 通勤

中央车速、转向提示、正在播放、加速计时，以及本次里程、时长、海拔和均速。同屏查看常用骑行信息；高德通知提供转向文字，不生成路线地图。以下 M Power 与消息提醒为 800×384 画幅的 2 倍像素导出，读数仅用于预览，运行时使用真实设备数据。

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

## 连接与回连

1. **设置一次**：进入「设置」，选择仪表档位和默认投屏内容；媒体来源先选好文件。
2. **首次连接**：按所选仪表的连接入口完成网络建立。Wi-Fi Direct、蓝牙配网和当前 AP 在连接设置中处理；雅迪可直接从首页「连接」扫描并在应用内选择热点，再确认 Android 提示。
3. **下次使用**：首页点「连接」，按所选档位恢复已保存的目标并启动默认内容。雅迪会主动扫描与恢复热点；其他方案沿用各自的配对与建网流程。

主动停止会结束当前会话。屏幕共享、摄像头和通知等来源仍需对应的系统授权。完整步骤见[多品牌连接指南](docs/dashboards/README.md)；雅迪的 AP 选择与回连见[专项说明](docs/yadea-projection.md)。

## 仪表与设备

当前 Android 内置 **16 个品牌、63 个仪表档位**，覆盖下列电动车与摩托车。清单与应用中的品牌菜单同步，按车型、年款、尺寸或协议方案选择。

<!-- BEGIN ANDROID_BRANDS -->
| 品牌 | 内置型号与仪表档位 |
| --- | --- |
| **雅迪** | 4.3 寸；5 寸；6 寸；7 寸星舰 |
| **九号** | 4.3 寸；5 寸；7 寸 |
| **台铃** | 4.3 寸 |
| **极核** | 6.2 寸；AE5i Pro 6.2 寸；SE+ 5/5.5 寸；AE2 Pro 5 寸；AE4i Pro+ 6.2 寸；AE6 系列 6.2 寸；AE3 / AE3i 5 寸 |
| **春风** | 5 寸；6.2 寸；700MT-ADV；800MT；800MT-X；675SRR；500SR |
| **本田** | 新大洲本田 NS150LA；NS125LA 5 寸 TFT（ABS 彩屏版）；NS150GX（25 款）；五羊本田 NWG150 7 寸；五羊本田 NWF150 智能扶手版；五羊本田 NWT150 Pro 2025 款 7 寸 |
| **赛科龙** | RT150E 5 寸；RT250 6.75 寸；RC401 6.75 寸（热点接收） |
| **贝纳利** | TRK 502/702/702X；552X 24 款 |
| **无极** | DS800X；SR150C；SR250GT 二代 Pro 7 寸 |
| **升仕** | 150D；368E；368G；703RR |
| **豪爵** | UFR150 VVL |
| **钱江** | SRT550；赛 450 / 骁 650；赛 550ES；26 款赛 600RS 竞技版 |
| **首驱** | 4.3 寸 JPEG；5 寸 H.264；5 寸 JPEG；6.2 寸 |
| **张雪** | 820R；500RR 25 款；500RR 26 款 |
| **凯越** | 625X；450RR 曼岛一代（亿连仪表）；450R 24 款（亿连仪表）；450RR 曼岛Ⅱ H.264；450RR 高性能版；450R 曼岛一代（ThinkerRide）；450 Rally；800X；800X 硬汉；800X 23 款旅行版 |
| **摩托莫里尼** | X-Cape 1200 |
<!-- END ANDROID_BRANDS -->

每个档位的默认画幅、帧率、连接方式与实验标记见[完整仪表清单](docs/COMPATIBILITY-REFERENCE.md)，连接入口见[多品牌指南](docs/dashboards/README.md)。**内置适配档不等于完成实车验收**：本项目已有雅迪仪表连接、投屏与回连反馈，具体尺寸和固件未完整提供；其余档位待独立 DriveCast 实车验证。

另支持局域网浏览器接收，以及蚂蚁 ANT、极空 JK、彦阳、嘉佰达 JBD、小哈、蓝宝、陆行和电岭等[电池 / BMS 只读数据](docs/multibrand-bms.md)。当前发布平台为 Android。

## 下载与升级

从 [GitHub Releases](https://github.com/CyrinZhou/DriveCast/releases/latest) 下载正式 APK。DriveCast 使用独立包名和专用签名；后续正式版保持签名一致，可覆盖升级并保留设置。

「设置 → 关于 → 检查更新」使用本仓库的发布信息，下载后核对安装包完整性、包名、版本和签名，再交给 Android 确认安装。独立版 1.0.0 需先手动安装新版本，之后可使用应用内更新。版本变化见[更新记录](docs/CHANGELOG.md)。

## 使用文档与项目开发

- [完整使用手册](docs/USER-GUIDE.md)：安装、首次连接、自动回连与各投屏功能。
- [常见问题](docs/FAQ.md)：扫描、黑屏、断连、通知和更新排查。
- [权限与数据](docs/PERMISSIONS.md) · [支持与关注](docs/SUPPORT.md)。
- [构建与签名](docs/SOURCE-BUILD.md) · [发布协议](docs/UPDATE-PROTOCOL.md) · [版本记录](docs/CHANGELOG.md)。
- [全部文档](docs/README.md)：当前使用说明、开发资料和 DriveCast 发布记录。

根目录 README 是项目与产品介绍，详细操作、开发资料和 DriveCast 版本记录统一维护在 `docs/`。

名称、图标和各平台资源约定见[品牌说明](docs/BRANDING.md)。

## 反馈与支持

[GitHub Issues](https://github.com/CyrinZhou/DriveCast/issues) · [cyrin.zhou@foxmail.com](mailto:cyrin.zhou@foxmail.com) · [抖音关注 Cyrin](https://v.douyin.com/WT3rs7PtbR4)

反馈请附手机系统、仪表型号与固件、投屏来源及复现步骤。[支持与关注](docs/SUPPORT.md)提供完整反馈模板、赞赏码与抖音码。

代码采用 [AGPL-3.0-only](LICENSE)。感谢协议与功能参考项目及原始代码贡献者；原作者和模块许可见[第三方声明](android/THIRD_PARTY_NOTICES.md)。
## Star History

<a href="https://www.star-history.com/?repos=cyrinzhou%2Fdrivecast&type=date&legend=top-left">
 <picture>
   <source media="(prefers-color-scheme: dark)" srcset="https://api.star-history.com/chart?repos=cyrinzhou/drivecast&type=date&theme=dark&legend=top-left" />
   <source media="(prefers-color-scheme: light)" srcset="https://api.star-history.com/chart?repos=cyrinzhou/drivecast&type=date&legend=top-left" />
   <img alt="Star History Chart" src="https://api.star-history.com/chart?repos=cyrinzhou/drivecast&type=date&legend=top-left" />
 </picture>
</a>