# DriveCast Android 仪表兼容清单

[文档中心](README.md) · [连接指南](dashboards/README.md) · [使用手册](USER-GUIDE.md) · [English](COMPATIBILITY-REFERENCE.en.md)

本表逐项对应当前 Android 的「仪表与接收设备」菜单，共 **16 个品牌、63 个仪表档位**。型号、实验标记和默认参数来自本仓库生产源码，不引用其他项目的实车测试结论。

- **内置档位 / 实验档**描述菜单和协议实现状态，不等于本项目已经完成实车验收。保留菜单原有实验标记。
- **本项目反馈**：用户已确认现有雅迪仪表连接、投屏与自动回连；完整车型、尺寸和固件未知，不能推广到四个尺寸。其他档位目前没有独立 DriveCast 实车验收记录。
- 画幅与 FPS 是默认输出参数，支持协商时以仪表返回结果为准；手机车联组件的请求参数另行设置。

<!-- BEGIN VEHICLE_TABLE -->
| 品牌 | Android 菜单档位 | 默认投屏参数 | 状态 | 连接与范围 |
| --- | --- | --- | --- | --- |
| 雅迪 | 雅迪 4.3 寸（实验） | 480×272 · 10 FPS · JPEG | 实验档 | AP 热点扫描 / 回连。用户已确认已有仪表连接、出画与自动回连；具体尺寸、车型和固件未完整提供，各尺寸仍需分别复测。 [连接说明](yadea-projection.md) |
| 雅迪 | 雅迪 5 寸（实验） | 800×384 · 10 FPS · JPEG | 实验档 | AP 热点扫描 / 回连。用户已确认已有仪表连接、出画与自动回连；具体尺寸、车型和固件未完整提供，各尺寸仍需分别复测。 [连接说明](yadea-projection.md) |
| 雅迪 | 雅迪 6 寸（实验） | 960×384 · 10 FPS · JPEG | 实验档 | AP 热点扫描 / 回连。用户已确认已有仪表连接、出画与自动回连；具体尺寸、车型和固件未完整提供，各尺寸仍需分别复测。 [连接说明](yadea-projection.md) |
| 雅迪 | 雅迪 7 寸星舰（实验） | 1024×448 · 10 FPS · JPEG | 实验档 | AP 热点扫描 / 回连。用户已确认已有仪表连接、出画与自动回连；具体尺寸、车型和固件未完整提供，各尺寸仍需分别复测。 [连接说明](yadea-projection.md) |
| 九号 | 九号 4.3 寸 | 480×272 · 10 FPS · JPEG | 内置档位 | Wi-Fi Direct。当前源码已内置此协议档位，暂无本项目实车验收记录。 [连接说明](dashboards/README.md#p2p-network) |
| 九号 | 九号 5 寸 | 848×480 · 20 FPS · H.264 | 内置档位 | Wi-Fi Direct。当前源码已内置此协议档位，暂无本项目实车验收记录。 [连接说明](dashboards/README.md#p2p-network) |
| 九号 | 九号 7 寸（实验） | 1024×600 · 25 FPS · H.264 | 实验档 | Wi-Fi Direct。当前源码已内置此协议档位，暂无本项目实车验收记录。 [连接说明](dashboards/README.md#p2p-network) |
| 台铃 | 台铃 4.3 寸 | 480×272 · 20 FPS · JPEG | 内置档位 | Wi-Fi Direct。当前源码已内置此协议档位，暂无本项目实车验收记录。 [连接说明](dashboards/README.md#p2p-network) |
| 极核 | 极核 6.2 寸 | 1024×480 · 25 FPS · H.264 | 内置档位 | Wi-Fi Direct。当前源码已内置此协议档位，暂无本项目实车验收记录。 [连接说明](dashboards/README.md#p2p-network) |
| 极核 | 极核 AE5i Pro 6.2 寸（实验） | 1024×600 · 25 FPS · H.264 | 实验档 | Wi-Fi Direct。当前源码已内置此协议档位，暂无本项目实车验收记录。 [连接说明](dashboards/README.md#p2p-network) |
| 极核 | 极核 SE+ 5/5.5 寸（实验） | 800×480 · 25 FPS · H.264 | 实验档 | Wi-Fi Direct。当前源码已内置此协议档位，暂无本项目实车验收记录。 [连接说明](dashboards/README.md#p2p-network) |
| 极核 | 极核 AE2 Pro 5 寸（实验） | 1024×480 · 25 FPS · H.264 | 实验档 | Wi-Fi Direct。当前源码已内置此协议档位，暂无本项目实车验收记录。 [连接说明](dashboards/README.md#p2p-network) |
| 极核 | 极核 AE4i Pro+ 6.2 寸（实验） | 2048×968 · 25 FPS · H.264 | 实验档 | Wi-Fi Direct。当前源码已内置此协议档位，暂无本项目实车验收记录。 [连接说明](dashboards/README.md#p2p-network) |
| 极核 | 极核 AE6 系列 6.2 寸（实验） | 2048×968 · 25 FPS · H.264 | 实验档 | Wi-Fi Direct。当前源码已内置此协议档位，暂无本项目实车验收记录。 [连接说明](dashboards/README.md#p2p-network) |
| 极核 | 极核 AE3 / AE3i 5 寸（实验） | 1600×770 · 25 FPS · H.264 | 实验档 | Wi-Fi Direct。当前源码已内置此协议档位，暂无本项目实车验收记录。 [连接说明](dashboards/README.md#p2p-network) |
| 春风 | 春风 5 寸（实验） | 800×386 · 25 FPS · H.264 | 实验档 | Wi-Fi Direct / 已连接的 AP。当前源码已内置此协议档位，暂无本项目实车验收记录。 [连接说明](dashboards/README.md#ap-network) |
| 春风 | 春风 6.2 寸（实验） | 1024×516 · 30 FPS · H.264 | 实验档 | Wi-Fi Direct / 已连接的 AP。当前源码已内置此协议档位，暂无本项目实车验收记录。 [连接说明](dashboards/README.md#ap-network) |
| 春风 | 春风 700MT-ADV（实验） | 1280×720 · 30 FPS · H.264 | 实验档 | Wi-Fi Direct / 已连接的 AP。当前源码已内置此协议档位，暂无本项目实车验收记录。 [连接说明](dashboards/README.md#ap-network) |
| 春风 | 春风 800MT（实验） | 1280×720 · 30 FPS · H.264 | 实验档 | Wi-Fi Direct / 已连接的 AP。当前源码已内置此协议档位，暂无本项目实车验收记录。 [连接说明](dashboards/README.md#ap-network) |
| 春风 | 春风 800MT-X（实验） | 448×736 · 30 FPS · H.264 | 实验档 | Wi-Fi Direct / 已连接的 AP。当前源码已内置此协议档位，暂无本项目实车验收记录。 [连接说明](dashboards/README.md#ap-network) |
| 春风 | 春风 675SRR（实验） | 1280×720 · 30 FPS · H.264 | 实验档 | Wi-Fi Direct / 已连接的 AP。当前源码已内置此协议档位，暂无本项目实车验收记录。 [连接说明](dashboards/README.md#ap-network) |
| 春风 | 春风 500SR（实验） | 800×386 · 25 FPS · H.264 | 实验档 | Wi-Fi Direct / 已连接的 AP。当前源码已内置此协议档位，暂无本项目实车验收记录。 [连接说明](dashboards/README.md#ap-network) |
| 本田 | 新大洲本田 NS150LA（实验） | 896×768 · 30 FPS · H.264 | 实验档 | Wi-Fi Direct / 已连接的 AP。当前源码已内置此协议档位，暂无本项目实车验收记录。 [连接说明](dashboards/README.md#ap-network) |
| 本田 | 本田 NS125LA 5 寸 TFT（实验） | 800×480 · 24 FPS · H.264 | 实验档 | Wi-Fi Direct / 已连接的 AP。仅面向具备投屏能力的 ABS 版 TFT 彩屏，普通液晶不适用；暂无本项目实车验收记录。 [连接说明](dashboards/README.md#ap-network) |
| 本田 | 本田 NS150GX（25 款，实验） | 1600×700 · 30 FPS · H.264 | 实验档 | Wi-Fi Direct / 已连接的 AP。当前源码已内置此协议档位，暂无本项目实车验收记录。 [连接说明](dashboards/README.md#ap-network) |
| 本田 | 本田 NWG150 7 寸（实验） | 1024×608 · 30 FPS · H.264 | 实验档 | Wi-Fi Direct / 已连接的 AP。当前源码已内置此协议档位，暂无本项目实车验收记录。 [连接说明](dashboards/README.md#ap-network) |
| 本田 | 五羊本田 NWF150 智能扶手版（实验） | 600×726 · 30 FPS · H.264 | 实验档 | Wi-Fi Direct / 已连接的 AP。当前源码已内置此协议档位，暂无本项目实车验收记录。 [连接说明](dashboards/README.md#ap-network) |
| 本田 | 五羊本田 NWT150 Pro 2025 款 7 寸（实验） | 1024×608 · 30 FPS · H.264 | 实验档 | Wi-Fi Direct / 已连接的 AP。当前源码已内置此协议档位，暂无本项目实车验收记录。 [连接说明](dashboards/README.md#ap-network) |
| 赛科龙 | 赛科龙 RT150E 5 寸（实验） | 480×720 · 24 FPS · H.264 | 实验档 | Wi-Fi Direct / 已连接的 AP。当前源码已内置此协议档位，暂无本项目实车验收记录。 [连接说明](dashboards/README.md#ap-network) |
| 赛科龙 | 赛科龙 RT250 6.75 寸（实验） | 1024×528 · 24 FPS · H.264 | 实验档 | Wi-Fi Direct / 已连接的 AP。当前源码已内置此协议档位，暂无本项目实车验收记录。 [连接说明](dashboards/README.md#ap-network) |
| 赛科龙 | 赛科龙 RC401 6.75 寸（热点接收·实验） | 784×512 · 24 FPS · H.264 | 实验档 | 仪表加入手机热点。填写手机热点设备列表中的仪表 IPv4；需在同一热点网段。当前没有本项目实车验收记录。 [连接说明](dashboards/README.md#phone-hotspot) |
| 贝纳利 | 贝纳利 TRK 502/702/702X（实验） | 1280×720 · 30 FPS · H.264 | 实验档 | Wi-Fi Direct。当前源码已内置此协议档位，暂无本项目实车验收记录。 [连接说明](dashboards/README.md#p2p-network) |
| 贝纳利 | 贝纳利 552X 24 款（实验） | 800×480 · 30 FPS · H.264 | 实验档 | Wi-Fi Direct。当前源码已内置此协议档位，暂无本项目实车验收记录。 [连接说明](dashboards/README.md#p2p-network) |
| 无极 | 无极 DS800X（实验） | 1280×720 · 30 FPS · H.264 | 实验档 | Wi-Fi Direct。当前源码已内置此协议档位，暂无本项目实车验收记录。 [连接说明](dashboards/README.md#p2p-network) |
| 无极 | 无极 SR150C（实验） | 480×800 · 30 FPS · H.264 | 实验档 | Wi-Fi Direct。当前源码已内置此协议档位，暂无本项目实车验收记录。 [连接说明](dashboards/README.md#p2p-network) |
| 无极 | 无极 SR250GT 二代 Pro 7 寸（实验） | 1024×608 · 30 FPS · H.264 | 实验档 | Wi-Fi Direct。当前源码已内置此协议档位，暂无本项目实车验收记录。 [连接说明](dashboards/README.md#p2p-network) |
| 升仕 | 升仕 150D（实验） | 800×384 · 30 FPS · H.264 | 实验档 | Wi-Fi Direct / 已连接的 AP。当前源码已内置此协议档位，暂无本项目实车验收记录。 [连接说明](dashboards/README.md#ap-network) |
| 升仕 | 升仕 368E（实验） | 1280×720 · 30 FPS · H.264 | 实验档 | Wi-Fi Direct。当前源码已内置此协议档位，暂无本项目实车验收记录。 [连接说明](dashboards/README.md#p2p-network) |
| 升仕 | 升仕 368G（实验） | 1280×720 · 30 FPS · H.264 | 实验档 | Wi-Fi Direct。当前源码已内置此协议档位，暂无本项目实车验收记录。 [连接说明](dashboards/README.md#p2p-network) |
| 升仕 | 升仕 703RR（实验） | 1280×720 · 30 FPS · H.264 | 实验档 | Wi-Fi Direct。当前源码已内置此协议档位，暂无本项目实车验收记录。 [连接说明](dashboards/README.md#p2p-network) |
| 豪爵 | 豪爵 UFR150 VVL（实验） | 800×384 · 30 FPS · H.264 | 实验档 | Wi-Fi Direct。当前源码已内置此协议档位，暂无本项目实车验收记录。 [连接说明](dashboards/README.md#p2p-network) |
| 钱江 | 钱江 SRT550（实验） | 1280×720 · 30 FPS · H.264 | 实验档 | Wi-Fi Direct。当前源码已内置此协议档位，暂无本项目实车验收记录。 [连接说明](dashboards/README.md#p2p-network) |
| 钱江 | 钱江赛 450／骁 650（实验） | 800×480 · 25 FPS · H.264 | 实验档 | Wi-Fi Direct。当前源码已内置此协议档位，暂无本项目实车验收记录。 [连接说明](dashboards/README.md#p2p-network) |
| 钱江 | 钱江赛 550ES（实验） | 1280×720 · 25 FPS · H.264 | 实验档 | Wi-Fi Direct。当前源码已内置此协议档位，暂无本项目实车验收记录。 [连接说明](dashboards/README.md#p2p-network) |
| 钱江 | 钱江 26 款赛 600RS 竞技版（实验） | 800×480 · 25 FPS · H.264 | 实验档 | Wi-Fi Direct。当前源码已内置此协议档位，暂无本项目实车验收记录。 [连接说明](dashboards/README.md#p2p-network) |
| 首驱 | 首驱 4.3 寸（实验） | 480×208 · 5 FPS · JPEG | 实验档 | Wi-Fi Direct / 已连接的 AP。当前源码已内置此协议档位，暂无本项目实车验收记录。 [连接说明](dashboards/README.md#ap-network) |
| 首驱 | 首驱 5 寸 H.264（实验） | 800×432 · 20 FPS · H.264 | 实验档 | Wi-Fi Direct / 已连接的 AP。当前源码已内置此协议档位，暂无本项目实车验收记录。 [连接说明](dashboards/README.md#ap-network) |
| 首驱 | 首驱 5 寸 JPEG（实验） | 800×480 · 5 FPS · JPEG | 实验档 | Wi-Fi Direct / 已连接的 AP。当前源码已内置此协议档位，暂无本项目实车验收记录。 [连接说明](dashboards/README.md#ap-network) |
| 首驱 | 首驱 6.2 寸（实验） | 1024×512 · 20 FPS · H.264 | 实验档 | Wi-Fi Direct / 已连接的 AP。当前源码已内置此协议档位，暂无本项目实车验收记录。 [连接说明](dashboards/README.md#ap-network) |
| 张雪 | 张雪 820R（实验） | 1600×736 · 30 FPS · H.264 | 实验档 | Wi-Fi Direct / 已连接的 AP。当前源码已内置此协议档位，暂无本项目实车验收记录。 [连接说明](dashboards/README.md#ap-network) |
| 张雪 | 张雪 500RR 25 款（实验） | 800×400 · 30 FPS · H.264 | 实验档 | 已连接的仪表 AP + 网关核对。默认核对网关 192.168.13.1，先让手机加入仪表热点。当前没有本项目实车验收记录。 [连接说明](dashboards/README.md#ap-network) |
| 张雪 | 张雪 500RR 26 款（实验） | 800×400 · 30 FPS · H.264 | 实验档 | 已连接的仪表 AP + 网关核对。默认核对网关 192.168.21.1，先让手机加入仪表热点。当前没有本项目实车验收记录。 [连接说明](dashboards/README.md#ap-network) |
| 凯越 | 凯越 625X（实验） | 640×480 · 20 FPS · JPEG | 实验档 | Wi-Fi Direct / 已连接的 AP。当前源码已内置此协议档位，暂无本项目实车验收记录。 [连接说明](dashboards/README.md#ap-network) |
| 凯越 | 凯越 450RR 曼岛一代（亿连仪表） | 640×352 · 30 FPS · H.264 | 内置档位 | EasyConn 蓝牙配网 + Wi-Fi。先选择匹配的仪表蓝牙，再建立仪表网络。当前没有本项目实车验收记录。 [连接说明](dashboards/README.md#bluetooth-network) |
| 凯越 | 凯越 450R 24 款（亿连仪表） | 640×352 · 30 FPS · H.264 | 内置档位 | EasyConn 蓝牙配网 + Wi-Fi。先选择匹配的仪表蓝牙，再建立仪表网络。当前没有本项目实车验收记录。 [连接说明](dashboards/README.md#bluetooth-network) |
| 凯越 | 凯越 450RR 曼岛Ⅱ H.264（实验） | 640×352 · 30 FPS · H.264 | 实验档 | Wi-Fi Direct / 已连接的 AP。当前源码已内置此协议档位，暂无本项目实车验收记录。 [连接说明](dashboards/README.md#ap-network) |
| 凯越 | 凯越 450RR 高性能版（实验） | 800×480 · 30 FPS · H.264 | 实验档 | Wi-Fi Direct。当前源码已内置此协议档位，暂无本项目实车验收记录。 [连接说明](dashboards/README.md#p2p-network) |
| 凯越 | 凯越 450R（曼岛一代）（实验） | 1280×640 · 30 FPS · H.264 | 实验档 | ThinkerRide 蓝牙配对 + Wi-Fi。选择 ThinkerRide 仪表蓝牙；使用对应配网流程。当前没有本项目实车验收记录。 [连接说明](dashboards/README.md#bluetooth-network) |
| 凯越 | 凯越 450 Rally（实验） | 1280×640 · 30 FPS · H.264 | 实验档 | ThinkerRide 蓝牙配对 + Wi-Fi。选择 ThinkerRide 仪表蓝牙；使用对应配网流程。当前没有本项目实车验收记录。 [连接说明](dashboards/README.md#bluetooth-network) |
| 凯越 | 凯越 800X（实验） | 600×1024 · 30 FPS · H.264 | 实验档 | ThinkerRide 蓝牙配对 + Wi-Fi。选择 ThinkerRide 仪表蓝牙；使用对应配网流程。当前没有本项目实车验收记录。 [连接说明](dashboards/README.md#bluetooth-network) |
| 凯越 | 凯越 800X 硬汉（实验） | 592×800 · 30 FPS · H.264 | 实验档 | Wi-Fi Direct / 已连接的 AP。当前源码已内置此协议档位，暂无本项目实车验收记录。 [连接说明](dashboards/README.md#ap-network) |
| 凯越 | 凯越 800X 23 款旅行版（实验） | 448×832 · 25 FPS · H.264 | 实验档 | Wi-Fi Direct。当前源码已内置此协议档位，暂无本项目实车验收记录。 [连接说明](dashboards/README.md#p2p-network) |
| 摩托莫里尼 | 摩托莫里尼 X-Cape 1200（实验） | 1024×464 · 10 FPS · JPEG | 实验档 | Wi-Fi Direct / 已连接的 AP。当前源码已内置此协议档位，暂无本项目实车验收记录。 [连接说明](dashboards/README.md#ap-network) |
<!-- END VEHICLE_TABLE -->

## 其他设备

另有[局域网浏览器输出](dashboards/README.md#browser-output)。Android 当前使用内置仪表菜单，不提供 `.cwprofile` 文件导入入口。

电池设备包括蚂蚁 ANT、极空 JK、彦阳、嘉佰达 JBD、小哈广播电量、蓝宝 FA50、陆行 EM2APP / EM02、电岭 DL；字段与限制见[电池与 BMS](multibrand-bms.md)。

反馈新车型或新固件时，请提供[本项目反馈模板](SUPPORT.md#反馈问题)中的信息。本页和首页品牌汇总由 `Tools/sync_vehicle_docs.py` 同步，新增档位应同时更新数据并运行文档检查。
