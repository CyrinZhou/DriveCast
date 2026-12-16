# 驰映文档中心

[项目主页](../README.md) · [下载最新版](https://github.com/CyrinZhou/DriveCast/releases/latest) · [问题反馈](https://github.com/CyrinZhou/DriveCast/issues)

当前发布平台为 Android 8.0 及以上，安装包名 `com.cyrin.drivecast`。根目录 README 提供项目与产品介绍、仪表功能预览和快速上手，本目录是详细说明的唯一维护位置；`android/README` 仅提供源码目录导航。构建、发布、贡献和版本记录也在本目录，历史资料归入 `history/`。先按使用手册完成首次连接，再按现象查询常见问题。本文列出的“历史参考”只说明实现来源，不能据此认定当前 Android 已实车验证。

## 安装与使用

| 文档 | 解决的问题 |
| --- | --- |
| [完整使用手册](USER-GUIDE.md) | 安装升级、首次连接、雅迪回连、投屏来源、声音、通知、BMS、停止与后台运行 |
| [常见问题与排查](FAQ.md) | 扫不到热点、连接卡住、Car+ 不启动、黑屏、断连、通知及更新失败 |
| [权限与数据说明](PERMISSIONS.md) | 各权限用途、何时需要、数据保存位置、备份与换机边界 |
| [支持与关注](SUPPORT.md) | 当前仓库、邮箱、抖音、赞赏码及反馈模板 |
| [雅迪专项说明](yadea-projection.md) | 4.3 / 5 / 6 / 7 寸、SSID/BSSID、回连与协议边界 |

English: [User guide](USER-GUIDE.en.md) · [FAQ](FAQ.en.md) · [Support](SUPPORT.en.md).

## 开发、构建与发布

| 文档 | 内容 |
| --- | --- |
| [实现与验证摘要](drivecast-android.md) | 当前功能、实车反馈范围和测试证据 |
| [源码构建与签名](SOURCE-BUILD.md) | JDK / SDK、构建命令、专用签名、版本号和密钥备份 |
| [发布与检查更新](UPDATE-PROTOCOL.md) | update.json、GitHub Actions、校验与发布步骤 |
| [贡献指南](CONTRIBUTING.md) | PR、车型信息、复现步骤和回归要求 |
| [驰映版本记录](CHANGELOG.md) | 仅记录独立版变更 |
| [第三方来源与许可](../android/THIRD_PARTY_NOTICES.md) | 上游版权、协议来源及各模块许可 |

## 协议与历史参考

以下资料保留各自原始平台、车型、版本号和验证结论。上游 Issue / PR 是技术依据，不是驰映的问题提交或赞赏入口；当前反馈统一在 [DriveCast Issues](https://github.com/CyrinZhou/DriveCast/issues)。

- 仪表索引：[兼容资料汇总](COMPATIBILITY-REFERENCE.md)、[iOS 历史连接资料](dashboards/README.md)。历史表中的最低版本属于上游版本。
- 雅迪：[当前连接指南与协议](yadea-projection.md)。这是当前 Android 使用入口，尺寸以仪表协商为准。
- 凯越：[实验记录](凯越仪表实验测试.md)、[450RR 曼岛Ⅱ使用与测试](凯越450RR曼岛II-测试与交付.md)、[协议实现](凯越450RR曼岛II-协议分析与实现.md)、[曼岛一代试错记录](凯越450RR曼岛一代-适配与试错记录.md)、[625X 反馈](625X-test-report-2026-12.md)。
- 极核：[发现机制](zeeho-instrument-discovery.md)、[SE+](zeeho-seplus-experimental.md)、[AE4i Pro+](zeeho-ae4i-proplus.md)、[AE6 按键](zeeho-ae6-handlebar-keys.md)、[BMS 显示](zeeho-bms-display.md)。
- 其他车型：[本田 NS125LA](ns125la-adaptation.md)、[春风 800MT-X](cfmoto-800mtx-adaptation.md)、[豪爵 UFR150 VVL](ufr150vvl-adaptation.md)、[贝纳利 552X](benelli-552x.md)、[张雪 EYLink](ZXMOTO-EYLINK-PROTOCOL.md)、[首驱](首驱仪表适配-20261127.md)。
- 电池：[ANT 显示](ant-bms-display.md)、[ANT 记录](ant-bms-records.md)、[多品牌 BMS](multibrand-bms.md)、[彦阳实验读取](yanyang-bms-experimental.md)、[九号 BMS](ninebot-bms-display.md)。
- 继承的 iOS 工具与格式：[车型预设规范](vehicle-presets.md)、[CarLink 直连](carlink-direct.md)、[HTTPS 设置](history/HTTPS-SETUP.md)、[本地化参考](localization/en/README.md)。不表示 Android 具备相同菜单或导入能力。
- 历史整合：[车型与 BMS 整合](车型适配整合.md)、[协议调研](摩托车协议适配调研-20261126.md)、[扩展试验](车型扩展试验-20261202.md)、[外部贡献整合](contribution-integration-20261127.md)。

## 维护原则

使用文档以当前菜单和实现为准，避免同时维护多份互相冲突的操作步骤。新用户入口在本页与使用手册；协议细节进入专项文档；每次发布在版本记录中写清行为与验证范围。来源和许可证保留原作者信息，项目、支持、反馈、发布与远程数据源仅使用驰映当前地址。
