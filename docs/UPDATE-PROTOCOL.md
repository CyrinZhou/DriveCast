# DriveCast Android APK 发布与检查更新

正式项目为 [CyrinZhou/DriveCast](https://github.com/CyrinZhou/DriveCast)。Android 产品 `DriveCast`，包名 `com.cyrin.drivecast`。本协议描述当前 Android 发布流程；仓库的 iOS 更新服务为上游历史代码，本次不发布 IPA。

## 版本与签名

版本从 `android/app/build.gradle.kts` 读取。独立首版 1.0.0 的构建次数为 0、内部版本号为 1；当前 1.0.3 的构建次数为 3、内部版本号为 4。常规新版本增加 `buildNumber`，`versionCode = buildNumber + 1`，发布保持相同包名和专用签名。自动发布不会覆盖已有 Release。

维护者明确要求同版本替换时，保留原 Release、版本号及构建次数，手动同步源码标签、APK、更新清单、哈希与证书文件，并重新核对公开下载。已安装同一内部版本号的客户端不会自动提示升级，需手动重新下载覆盖安装；更新记录不新增版本条目。

1.0.0 未启用新仓库检查，需要手动安装 1.0.1。此后客户端按内部版本号比较，较新才自动提示，同版可浏览和保存，较旧不作为升级安装。

## 检查与历史

客户端读取 `https://api.github.com/repos/CyrinZhou/DriveCast/releases`，排除草稿和预发布，识别 `android-v1.0.3` 这样的数字标签。选择最新正式 Android 版本后读取同一 Release 的 `update.json`。最新版本清单缺失或无效时明确失败，不静默回退旧版。历史记录可显示没有清单但包含标准命名 APK 的版本。

前台空闲时自动检查，成功后间隔 24 小时；失败后 15 分钟重试。手动检查可立即执行，投屏期间暂停。支持稍后提醒和按内部版本号忽略；运行时不包含 GitHub 管理 Token。REST 列表请求不可达或限流时，改读 `https://github.com/CyrinZhou/DriveCast/releases/latest/download/update.json`，下载地址仍按清单内的固定版本构造。API 不可用时历史列表提供当前 Latest，历史详情可从对应标签直接读取清单。最新清单本身无效时不回退；其他网络失败显示说明，可稍后重试或从项目发布页下载。

## update.json

清单 UTF-8，最大 128 KiB，必须和 APK 位于同一个正式 Release。示例字段（大小和哈希须由脚本从最终 APK 生成）：

```json
{
  "schemaVersion": 1,
  "product": "DriveCast",
  "platform": "android",
  "applicationId": "com.cyrin.drivecast",
  "versionName": "1.0.3",
  "versionCode": 4,
  "buildNumber": 3,
  "minSdk": 26,
  "releaseTag": "android-v1.0.3",
  "apkName": "DriveCast-Android-1.0.3.apk",
  "size": 123456,
  "sha256": "<64 lowercase hexadecimal characters>",
  "certificateSha256": "<64 lowercase hexadecimal characters>",
  "notes": "简短更新说明"
}
```

客户端核对产品、平台、包名、标签、标准 APK 名称、大小与 SHA-256，下载地址固定在本仓库对应 Release 下。下载时验证文件大小和哈希，安装前读取 APK，核对包名、实际版本和当前安装的签名。Android 系统确认来源授权与安装。清单中的证书指纹供发布审计使用，最终以实际 APK 与已安装应用的签名匹配为准。

## 本地准备发布

1. 修改 `versionName` 与 `buildNumber`，编写 `docs/releases/android-v<版本>.md`。
2. 按[签名说明](SOURCE-BUILD.md)配置私有密钥，运行 `testDebugUnitTest lintDebug assembleRelease`。
3. 使用 Python 3.11+ 从最终 Release APK 生成附件：

```sh
python3 Tools/make_android_release.py android/app/build/outputs/apk/release/app-release.apk \
  --notes docs/releases/android-v1.0.3.md --tag android-v1.0.3 --output-dir build/release
```

脚本读取真实包名、版本和最低系统，验证专用签名与非调试构建，然后生成 APK、`update.json`、APK `.sha256` 和 `signing-certificate-sha256.txt`。校验失败不生成可分发的清单。

4. 提交对应源码，创建 `android-v<版本>` 标签。Release 发布完整附件后再设为公开及 Latest，回读公开链接与清单，确认哈希一致。GitHub 的标签源码 ZIP / tar.gz 同时提供对应源代码。

## 自动发布

`.github/workflows/android.yml` 在 PR（master/main）执行检查；`android-v*` 标签通过后使用仓库 Secrets 恢复专用签名并构建。签名 Secrets 列表见[源码构建](SOURCE-BUILD.md#github-actions)。创建草稿 Release、上传全部附件后才公开；同标签已有 Release 时拒绝覆盖。手动运行工作流会执行检查与签名构建，并上传可校验的构建附件，不创建或修改正式 Release，可用于验证后续发布环境。

1.0.1 已完成本地同签名正式发布，并验证云端签名构建；后续版本沿用标签自动流程。发布前后检查安装包的签名指纹、实际应用版本、清单 URL 与附件哈希。下载计数仅代表 GitHub 附件请求量，不代表独立用户数。
