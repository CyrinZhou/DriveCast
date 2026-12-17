原始文件取自最初导入的上游 v1.0.3 提交 dfb6c25a239eb52e7fab39c1299cb4120a0780f0，作者与完整来源见 ../android/THIRD_PARTY_NOTICES.md。
App/Zeeho62Legacy.swift 将原 6.2 寸输出、连接协商和协议编解码封装到独立命名空间。
ZeehoOutput 对照副本仅将调试队列标签统一为 DriveCast，其余原输出代码不修改。协商代码仅增加用户授权的自动 IP 发现入口、复用探测连接和成功地址记忆。
SPS/编码尺寸固定为原 1024×480，输出 25 FPS、2.5 Mbit/s，原有控制命令处理及媒体协商回应保留。
原始 Socket 和 RSA 身份实现与当前共用文件逐字节一致，Data 字节读写扩展也保持原样。
manifest.json 记录原文件 Git blob/SHA-256 及嵌入代码块哈希。Tools/verify_legacy62.py 可检查恢复结果。
branding-adapter.json 以占位符记录上游队列标签，其产品名称取自 manifest.json 引用的第三方声明。校验脚本仅在内存中还原队列标签，继续按原始 Git blob 和 SHA-256 核验对照副本及嵌入实现，不影响握手与输出协议。对照文件和适配记录不豁免项目名称检查。
bms-overlay-adapter.json 记录 BMS 卡片合成的输出层适配；校验脚本逆转适配后继续核对原始快照，握手、媒体尺寸和控制消息保持不变。
