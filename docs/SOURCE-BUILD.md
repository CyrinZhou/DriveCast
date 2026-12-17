# DriveCast 源码构建与签名

[项目主页](../README.md) · [发布与更新协议](UPDATE-PROTOCOL.md)

文中的命令与源码路径均以仓库根目录为起点，标注进入 `android/` 的步骤除外。

## Android

当前版本为 **DriveCast 1.0.3（构建 3，versionCode 4）**，包名及命名空间均为 `com.cyrin.drivecast`。[对应标签](https://github.com/CyrinZhou/DriveCast/tree/android-v1.0.3)包含本版源码。最低安装目标 Android 8.0（API 26），构建使用 JDK 21、Android SDK 37、Build Tools 37.0.0。

```sh
git clone https://github.com/CyrinZhou/DriveCast.git
cd DriveCast/android
./gradlew testDebugUnitTest lintDebug assembleDebug
```

Windows 使用 `gradlew.bat`，也可用 Android Studio 打开 `android/`。首次编译需下载 Gradle 和依赖。Debug APK 位于 `app/build/outputs/apk/debug/app-debug.apk`。

## 专用签名

独立版 1.0.0 起使用新的 DriveCast 签名，后续升级沿用同一密钥。密钥与凭据不能提交到仓库。创建本地 `android/keystore.properties`：

```properties
storeFile=../.local/signing/drivecast-release.jks
storePassword=YOUR_PRIVATE_STORE_PASSWORD
keyAlias=drivecast-release
keyPassword=YOUR_PRIVATE_KEY_PASSWORD
```

`storeFile` 相对 `android/` 解析。当前维护环境的密钥在 `.local/signing/drivecast-release.jks`，请与凭据一起私下备份。没有该配置时，Debug 使用 Android 开发签名，Release 未签名；不能把这样的包作为正式升级分发。有本地配置时 Debug / Release 均使用专用密钥。

```sh
cd android
./gradlew testDebugUnitTest lintDebug assembleRelease
```

正式 APK 位于 `app/build/outputs/apk/release/app-release.apk`。请使用[发布脚本](../Tools/make_android_release.py)校验最终文件并生成发布附件。

## 版本控制

`android/app/build.gradle.kts` 是 Android 版本来源：`versionName` 为展示版本，`buildNumber` 为从 0 开始的构建次数，`versionCode = buildNumber + 1` 满足 Android 正整数要求。日常编译不自动递增；常规新版本需要增加 `buildNumber`，并修改 `versionName`，标签为 `android-v<versionName>`。重试同一未公开发布无需再次增加；同版本替换仅按[发布协议](UPDATE-PROTOCOL.md#版本与签名)中的明确授权流程手动处理。

更新清单必须来自实际 APK，不能把界面构建次数误填进 `versionCode`。包名、专用签名一致且内部版本号更高，才能覆盖更新。

## GitHub Actions

仓库的 Android 工作流在 PR 中运行单元测试与 Lint，在 `android-v*` 标签中完成检查、签名、清单生成与发布。四个仓库 Secrets：

| Secret | 内容 |
| --- | --- |
| `ANDROID_KEYSTORE_BASE64` | 专用 JKS 文件的 Base64 内容 |
| `ANDROID_KEYSTORE_PASSWORD` | JKS 密码 |
| `ANDROID_KEY_ALIAS` | 签名别名 |
| `ANDROID_KEY_PASSWORD` | 对应私钥密码 |

这些值通过 GitHub 加密 Secrets 保存，工作流结束后清理临时签名文件。运行时 APK 不包含仓库管理凭据。

## iOS 源码目录

`App/`、`Sources/` 与 Swift 工具保留在仓库中，引用来源及代码位置统一见[第三方声明](../android/THIRD_PARTY_NOTICES.md)。DriveCast 当前只发布 Android APK，没有 IPA；iOS 更新服务只识别 DriveCast iOS 清单，不能使用 Android Release 升级。

macOS 上可用 `python3 Tools/generate_project.py` 生成 Xcode 工程，再以自己的团队及 Bundle ID 构建。真实 CarPlay 联调需要有权使用的 MFi 配件身份，源码不附带该材料。身份文件、设备签名与发布密钥都应保留在本地授权环境。各原始模块的许可与出处见 [Android 第三方声明](../android/THIRD_PARTY_NOTICES.md)及仓库原有许可文件。

`Vendor/OpenCfMotoKit` 只保留当前构建所需的源码与已启用的协议回归，裁剪范围和上游版本见其 [PROVENANCE.md](../Vendor/OpenCfMotoKit/PROVENANCE.md)。原始许可及署名一并保留。

中文与英文界面文案维护于 `App/Localization/Localizable.xcstrings`，权限说明维护于该目录下的 `*.lproj/InfoPlist.strings`。英文浏览器接收页的译文映射位于 `Tools/localization/browser.en.json`，修改后运行 `python Tools/prepare_english_receiver.py` 生成 `App/Localization/Receiver.en.html`。
