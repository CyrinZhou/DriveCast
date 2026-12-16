# DriveCast 文档中心

[项目主页](../README.md) · [下载最新版](https://github.com/CyrinZhou/DriveCast/releases/latest) · [问题反馈](https://github.com/CyrinZhou/DriveCast/issues)

当前发布平台为 Android 8.0 及以上，包名 `com.cyrin.drivecast`。根目录 README 提供产品介绍、仪表功能预览与快速上手；详细使用、开发和发布文档集中在本目录。所有验证结论只记录 DriveCast 本项目，车型目录按当前 Android 菜单维护。

## 安装与使用

| 文档 | 内容 |
| --- | --- |
| [完整使用手册](USER-GUIDE.md) | 安装升级、首次配置、连接回连、内容来源、声音、通知和后台运行 |
| [全部品牌与仪表档位](COMPATIBILITY-REFERENCE.md) | 当前 Android 的 16 个品牌、63 个仪表档位，默认画幅、帧率和实验标记 |
| [多品牌连接指南](dashboards/README.md) | Wi-Fi Direct、仪表热点、蓝牙配网、手机热点接收和浏览器输出 |
| [雅迪 AP 与回连](yadea-projection.md) | 应用内扫描选择、SSID/BSSID 保存、自动恢复及协议边界 |
| [电池与 BMS](multibrand-bms.md) | 支持的保护板、电量计、连接、显示、记录与字段限制 |
| [常见问题](FAQ.md) | 扫描、连接、黑屏、断连、通知和更新排查 |
| [权限与数据说明](PERMISSIONS.md) | 权限用途、本地保存、通知与媒体采集 |
| [支持、反馈与关注](SUPPORT.md) | 仓库、邮箱、反馈模板、抖音与赞赏码 |

English: [User guide](USER-GUIDE.en.md) · [Instrument catalog](COMPATIBILITY-REFERENCE.en.md) · [Connection guide](dashboards/README.en.md) · [FAQ](FAQ.en.md) · [Support](SUPPORT.en.md).

## 开发、构建与发布

| 文档 | 内容 |
| --- | --- |
| [实现与验证摘要](drivecast-android.md) | 当前功能、本项目实车反馈及软件验证范围 |
| [源码构建与签名](SOURCE-BUILD.md) | JDK / SDK、构建命令、专用签名和版本控制 |
| [发布与检查更新](UPDATE-PROTOCOL.md) | 发布清单、GitHub Actions、下载校验与升级 |
| [贡献指南](CONTRIBUTING.md) | 代码修改、车型反馈、验证证据与文档同步 |
| [名称与图标](BRANDING.md) | DriveCast 名称、Drive Arc 图标、各平台资源与升级身份 |
| [DriveCast 版本记录](CHANGELOG.md) | 独立版变更；逐版发布说明位于 `releases/` |
| [第三方来源与许可](../android/THIRD_PARTY_NOTICES.md) | 代码出处、作者与许可 |

## 维护规则

新增仪表时同时更新 Android 档位和 `data/vehicles.json`，运行 `python Tools/sync_vehicle_docs.py` 同步首页与完整清单，再运行 `python Tools/check_project_docs.py`。菜单内置、编译通过、模拟协议、真实仪表出画与长期回连分别记录；未经本项目验证的车型不填写“已实车验证”。

仪表功能预览注明来源与处理方式：车联画面按用户要求使用所提供的原图，M Power 与消息提醒使用当前渲染器的示例数据输出。截图不能单独作为全部车型或协议的实车验证依据。原作者署名和许可在第三方声明及源码中保留；当前文档不包含其他项目的测试记录或旧版更新历史。
