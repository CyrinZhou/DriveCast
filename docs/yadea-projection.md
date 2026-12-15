# 雅迪仪表投屏与自动回连

参考 [YadaFlow](https://github.com/BanananaKK/YadaFlow) 公开源码及 [雅迪屏幕助手](https://github.com/ydl52/yadea-screen-helper) 协议行为，接入 iOS CarPlay 和 Android CarLife。全部尺寸为实验适配，CarWithin 实车验收待完成。

| 档位 | 默认投屏区域 | 面板或其他固件可能上报的尺寸 |
| --- | --- | --- |
| 4.3 寸 | 480×272 | 480×272 |
| 5 寸 | 800×384 | 800×400、800×480 |
| 6 寸 | 960×384 | 1280×640 |
| 7 寸星舰 | 1024×448 | 1024×600 |

优先采用仪表 `0x20` 上报宽高；最高 10 FPS，并遵守仪表更低的帧率要求。面板物理分辨率与可投区域可能不同。iOS 4.3 寸使用 960×544 CarPlay 源画面缩小输出，以满足 CarPlay 最低高度。

## Android

在「当前输出」选择雅迪尺寸，允许精确位置和附近 Wi-Fi 权限，并开启手机 Wi-Fi 与系统定位。App 按普通车型流程自动扫描并连接热点，首次连接由 Android 系统确认。需要立即重试时点「扫描仪表」。连接成功后会保存 SSID、BSSID 和密码，仪表重新广播热点后自动回连。

密码仅在当前选择的 Wi-Fi 认证请求中使用，连接成功后保存于应用私有存储，排除备份和设备迁移。后续回连要求 SSID 和完整 BSSID 都匹配，避免连接到不同热点。Android 11+ 同时提交系统自动加入建议，后台行为由系统管理。

「断开仪表」会暂停 Wi-Fi 回连；重新扫描或启动 CarLife 可恢复。停止 CarLife、测试图或收到仪表结束应答后，不自动恢复投屏。系统可能限制扫描频率或后台请求，权限变化时仍需确认系统提示。

## iOS

选择尺寸，保存本车热点名称、密码和信道，启动 CarPlay。应用通过 `NEHotspotConfiguration` 请求连接，首次由系统确认，并保留配置供系统自动加入，无需先打开雅迪智行。网络恢复后重新协商并请求新 CarPlay 关键帧。

iOS 普通应用不能扫描附近 Wi-Fi。设备签名需要 Hotspot Configuration 能力，默认使用 `App/CarWithin.entitlements`；已有 Wi-Fi 名称读取构建使用的 `App/TDSCarKit.entitlements` 也包含该能力。自动加入仍受系统和仪表固件影响。

## 回连边界与验收

用户实测：彻底退出雅迪智行且仪表断电重启后，yadea-screen-helper 仅启动 App 即可自动连接。CarWithin Android 已实现默认密码生成、连接后保存、SSID/BSSID 核对及热点重新广播后的自动扫描回连；首次多个同品牌热点时沿用扫描结果中最强信号选择，成功后固定 SSID/BSSID。实车验收待完成。

实车验证：首次默认密码连接及出画；彻底退出雅迪智行、仪表断电后仅启动 CarWithin；热点重新广播后自动回连；附近其他热点不会改变已保存目标；离车返回、锁屏恢复和 DHCP 地址变化。反馈提供尺寸、固件、系统和复现步骤。

## 协议与验证

- TCP 8888：`0x1f` 心跳和 `0x10` 启动合并发送；`0x20` 协商，每秒心跳，`0x23` 结束。
- UDP 8889：JPEG `0x1a`，1434 字节分片，81920 字节整图上限，CRC16 多项式 `0xa001`、初值 `0xffff`；超限降低质量，仍超限则不发。
- 校验帧头 `59 44`、方向 `3c/4c`、大端长度、SUM8 和 `4b 4a` 尾标记；支持 TCP 拆包、粘包和已观察到的两种长度口径。
- 四秒无尺寸应答时按所选档位试发；发送状态不代表仪表实际出画。

Android：`gradlew.bat testDebugUnitTest lintDebug assembleDebug`。macOS Swift 协议测试：`bash Tools/test_yadea.sh`。完整 iOS 构建需要 Xcode。
