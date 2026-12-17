# 贡献指南

请向 [CyrinZhou/DriveCast](https://github.com/CyrinZhou/DriveCast) 的 `master` 分支提交 PR，通过 [Issues](https://github.com/CyrinZhou/DriveCast/issues) 反馈问题。一个 PR 尽量解决一个可独立审阅的问题。

## 改动与验证

- 说明平台、车型、仪表尺寸、年款和固件；未知的信息请标明未知。
- 区分编译通过、模拟仪表、实车出画、持续投屏与断线回连；提供脱敏日志和可重复步骤。
- 改动共享协议、音频、回连或打包时，说明其他品牌的影响，并运行相关回归。
- 引入其他项目的实现或协议资料时，保留出处、作者和许可。不要提交 Wi-Fi 密码、签名密钥、管理 Token 或配件身份文件。

## 本地检查

Android 使用 JDK 21 和 Android SDK 37，在 `android/` 运行：

```sh
./gradlew testDebugUnitTest lintDebug assembleDebug
```

Windows 使用 `gradlew.bat`。PR 的 Android Checks 会运行相同检查。涉及更新时覆盖清单身份、附件地址、哈希及版本比较场景。正式发布流程见 [UPDATE-PROTOCOL.md](UPDATE-PROTOCOL.md)。

在仓库根目录运行 `python Tools/check_project_docs.py`，校验 Markdown 本地链接、当前支持 / 更新地址、独立支持名单产品身份与 Android 档位同步。此检查同时调用 `Tools/check_project_identity.py`：上游项目名称仅保留在集中维护的第三方声明和许可文件中；当前应用文案、贡献者说明、源码注释、内部标识、对照副本及文件名均不得使用旧名称。源码引用通过第三方声明追溯，作者姓名和许可继续保留。修改车型目录时先运行 `python Tools/sync_vehicle_docs.py`，使中英文首页和完整清单一致。使用步骤集中维护于[完整手册](USER-GUIDE.md)，排查场景进入[常见问题](FAQ.md)。

保留的 Swift 协议实现可在 macOS 上用 `bash Tools/test.sh`、`bash Tools/test_yadea.sh` 和 `python3 Tools/verify_legacy62.py` 验证。Swift 工作流只验证继承模块，不代表已发布 DriveCast iOS 应用。

## 车型与问题反馈

现有型号见[完整仪表清单](COMPATIBILITY-REFERENCE.md)。新增档位需同时修改 Android 枚举、品牌菜单和 `docs/data/vehicles.json`，新增协议引擎需要相应验证。Android 当前使用内置档位，不提供外部 `.cwprofile` 导入入口。

实车反馈只登记 DriveCast 应用版本与对应设备信息，不引用其他项目的测试结果作为本项目验收。版权与技术来源继续保留在第三方声明中。

问题请包含手机型号、Android 版本、车联组件、仪表信息、复现步骤，以及从哪个版本开始出现。可通过 [cyrin.zhou@foxmail.com](mailto:cyrin.zhou@foxmail.com) 提交不适合公开的信息。
