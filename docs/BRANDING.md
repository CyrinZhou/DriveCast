# DriveCast 名称与图标

应用显示名、项目名和文档中的产品名统一为 **DriveCast**。中文使用说明继续保留中文，产品名不使用中文别名。仓库为 [CyrinZhou/DriveCast](https://github.com/CyrinZhou/DriveCast)。

<img src="images/brand/drivecast.png" alt="DriveCast 图标" width="160">

## 图标

采用 **Drive Arc** 标识：圆润的白色表盘圆弧、暖色指针及紫色渐变底。图标内部不加文字，小尺寸沿用相同轮廓。

- [原始矢量](images/brand/drivecast.svg)：1024×1024，渐变 `#858DF7 → #5159DA`，指针 `#FFC58A`。
- [透明圆角 PNG](images/brand/drivecast.png)：用于文档与品牌展示。
- Android 启动图标分别提供背景、前景、单色主题图标和各密度兼容图片。圆形与其他形状由启动器裁切，前景内不重复绘制底板。
- 首页、关于页及前台服务通知使用同一标识；保留的 iOS 源码图标使用无预裁切方形底板，由系统处理外形。

## 名称与升级身份

Android 显示名在 `android/app/src/main/res/values/strings.xml`，应用内名称在 `ProjectionContent.kt` 的 `AppIdentity.NAME`，Gradle 项目名为 `DriveCast`。

品牌调整不改变 `com.cyrin.drivecast` 包名、专用签名、已保存的设置、媒体授权及网络记录。已有发行版附件不覆盖，新版本按[发布流程](UPDATE-PROTOCOL.md)递增版本并发布。
