# DiPlay

[English](README.md) · [简体中文](README.zh-CN.md) · [繁體中文](README.zh-TW.md) · [日本語](README.ja.md) · [Français](README.fr.md)

[下载与中文网站](https://shihabal3amri.github.io/DiPlay/zh-Hans/) · [0.2.23 版本](https://github.com/shihabal3amri/DiPlay/releases/tag/v0.2.23) · [完整说明](README.md) · [报告问题](https://github.com/shihabal3amri/DiPlay/issues/new/choose)

## 个人分支说明 — 2024 款小鹏 G9（E38）

本分支基于上游 DiPlay 0.2.23，针对非比亚迪的 **2024 款小鹏 G9（E38）** 车机（Android 10，2400×1200）做了适配，并只在该车型上验证过，其他车型和不同固件版本不保证兼容。使用独立包名 `com.shihab.diplay.xpeng`，不会覆盖或升级原版 `com.shihab.diplay`。

本分支改动：

- **分屏倒车不再重连 CarPlay**：分屏启动时会按全屏画布协商并声明“全屏 + 分屏”两个 CarPlay view area，初始停在分屏区域；倒车影像把 DiPlay 临时切到全屏时只切换 view area，不再 teardown 重连；视区切换在窗口尺寸就绪后立即执行，并用旧帧覆盖到 iPhone 渲染新区域，避免退出倒车影像时的闪屏。**“分屏中的 CarPlay”默认开启**；普通 1:2 分屏使用建议关闭“画中画与分屏自适应”。声明第二个 view area 后，Dock 为 Automatic 时 CarPlay 会把 Dock 放到屏幕底部，想保持驾驶侧请改选 Driver's side。
- **Docker 线性图标与 XPeng 车辆按钮**：Docker/桌面启动图标（`ic_launcher_diplay`）改为深色圆角底 + 白色线性屏幕/播放图形，在应用列表里保持可见，同时匹配线性风格的 Docker；App 内部图标（`ic_carplay`）保留上游原绿色图标；CarPlay 车辆按钮使用 XPeng 图标，默认名称改为 `XPENG`，旧的 BYD 预设名称会自动迁移。
- **内置图片选择回退**：没有系统 DocumentsUI／图库的车机，点“选择图片”时改为列出 MediaStore 图片和 DiPlay 外部 `Pictures` 目录中的图片，不再出现点击无反应。
- **权限页跳转回退**：权限按钮优先打开标准系统设置页，失败时回退到通用设置/应用详情页；车机没有任何对应页面时改为显示应用内对话框，不再表现为点击无反应。
- **更新检查指向本 fork**：关于页的“检查更新”读取 `https://api.github.com/repos/zhongdom/DiPlay/releases`。发布更新时需提供比当前版本新的 tag、`.apk` 资源和使用相同 release 签名密钥的 `SHA256SUMS.txt`（格式 `<sha256>  <apk 文件名>`）。
- **默认显示设置**：全新安装默认 **CarPlay 尺寸“小”**、**60 fps**、分辨率 **100%**；已有保存值不会被覆盖。自定义分辨率范围为 30–160%，高于 100% 时会协商更大的 CarPlay 画布再由车机缩小显示；若硬件解码器无法在当前帧率下处理放大后的视频流，会自动回退到 100%。
- **蓝牙关闭后的恢复**：车机关闭蓝牙导致无线连接失败时，最多重试 5 次后停止；蓝牙重新打开时自动恢复，不再每 30 秒无限重试。
- **非 BYD 车机移除/关闭 BYD 专属内容**：删除内置 BYD 车标预设图标和 `byd-hud-icons` 资源；在非 BYD 车机上隐藏 BYD 车辆数据、仪表地图、氛围灯、DiLink 设置向导和 BYD 诊断段，并关闭对应的运行时输出。底层共享 BYD 类仍保留以兼容上游，但在该车型上不会启用。

Release 构建使用 `applicationIdSuffix = ".xpeng"`，需要本地认证材料与签名密钥，二者均不进入 Git。示例：

```sh
DIPLAY_AUTH_ASSETS_DIR="$PWD/runtime-assets" \
ANDROID_KEYSTORE_PATH="$PWD/runtime-keys/diplay-xpeng-release.jks" \
ANDROID_KEYSTORE_PASSWORD=... ANDROID_KEY_ALIAS=... ANDROID_KEY_PASSWORD=... \
./gradlew :mobile:assembleRelease
```

已增加倒车 view area 和内置图片选择测试；倒车路径目前只在 Android 模拟器和单测中验证，尚未在 2024 款 G9 实车倒车影像上验证。

## 0.2.23 — 公开预览版

请安装在允许 APK 安装的 Android 7.0+（API 24+）车机上；Android 7.0–8.1 上的有线 CarPlay 已在一台实车上确认，无线连接尚未经实车验证。无需越狱、转接盒、账户或认证服务器。有线及无线核心连接不要求 ADB；可选车辆数据及车辆控制需要支持的固件和已授权网络 ADB。

Wi-Fi Direct 现支持 Android 7.0–9 的旧版建组路径，使用系统返回的真实凭据。首选信道依赖固件 API；Android 7.0–9 无法读回协商频率，所以请求信道在诊断中标为未经验证，系统默认为信道 0。Android 10+ 保留频率验证。也可使用车机内置热点、USB 或[现有 Wi-Fi／同一局域网](docs/EXISTING_WIFI.md)；同一局域网模式由车机和 iPhone 自行连接外部路由器，DiPlay 不替你修改默认路由。[Android 9 Wi-Fi Direct 限制](docs/ANDROID9_WIFI_DIRECT.md)说明清理及持久配置边界。

### 新增与修正

- **有线连接**：在原本要等 iPhone 的 USB 连接就绪的车机上，有线 CarPlay 的启动应会快很多；共用一辆车的两部 iPhone 不再每次都弹出是否信任此配件的提示。
- **无线连接**：掉线更少。CarPlay 画面关闭而 iPhone 播放音频时，不再约每 50 秒重启一次；导航途中短暂卡顿后，不再每 11–19 秒重启一次；IPv4 或 IPv6 其中一种不可用时，会改用另一种。
- **音乐与通话**：Wi-Fi 丢包时，无线播放的音乐保持 iPhone 的原始速度；通话麦克风失灵或只录到静音时，会在通话中重建。
- **画面**：CarPlay 窗口大小变化时更少重新连接；在较慢的车机上，快捷菜单不再让触控卡住；开启“**驻车时播放视频**”后，在视频播放器中返回会回到 CarPlay。
- **新页面与语言**：新增“**设置 → 权限**”页面和仪表上可选的“正在播放”播放器视图（实验性），并新增法语、越南语和巴西葡萄牙语。
- **新选项（默认关闭）**：通话改走媒体输出、断开或恢复车机蓝牙音乐、视频流量使用 iPhone 网络、自动打开蓝牙、询问连接哪部 iPhone、低配车机模式，以及显示车辆数据的侧边面板小组件。维护者尚未在实车上测试此版本。

[0.2.23 完整说明](docs/RELEASE-NOTES-0.2.23.md)包含贡献链接及功能限制；构建和验证信息见[验证记录](docs/VALIDATION.md)。Android 7.0–8.1 尚需实车验证，不宣称所有车型的连接、音频或 Siri 问题均已解决。可选功能请停车后测试。

### 请提供 0.2.23 的新诊断报告

1. 更新到 **0.2.23**，复现问题并记录发生时间。开机／自动启动问题发生后，可手动打开 DiPlay 导出。
2. 打开“**设置 → 诊断 → 保存诊断报告**”。Android 10+ 通常保存到 **Downloads/DiPlay**；Android 7.0–9 会请求存储权限并同样保存到该位置，也可点“选择保存位置”。如选择器或公共存储不可用，应用会使用专用外部或私有目录，并在确认中说明目的地。
3. 使用确认中的**查看报告／分享**；没有分享应用时，可在报告视图中选择并复制文本。检查 `.txt` 并删除隐私信息，再附到匹配的[现有问题](https://github.com/shihabal3amri/DiPlay/issues)，或[新建问题](https://github.com/shihabal3amri/DiPlay/issues/new/choose)。报告不会自动上传，请勿公开热点密码或私有认证文件。
4. 注明车型／车机、DiLink/Android/完整固件版本、iPhone/iOS、USB／车机热点／Wi-Fi Direct／同一局域网、相关设置、复现步骤、预期与实际结果及故障时间。

贡献说明见 [CONTRIBUTING.md](CONTRIBUTING.md)（英文）。讨论和 PR 描述可以用中文，提交信息和 PR 标题请用英文，方便检索。

[从源码构建](docs/BUILD.md)：主应用请选择 `mobile` 模块。`maphost` 是地图演示应用，构建步骤和 APK 路径见说明。

历史记录：[0.2.17](docs/RELEASE-NOTES-0.2.17.md)、[0.2.16](docs/RELEASE-NOTES-0.2.16.md)、[0.2.15](docs/RELEASE-NOTES-0.2.15.md)、[0.2.14](docs/RELEASE-NOTES-0.2.14.md)、[0.2.13](docs/RELEASE-NOTES-0.2.13.md)、[0.2.12](docs/RELEASE-NOTES-0.2.12.md)、[0.2.11](docs/RELEASE-NOTES-0.2.11.md)、[安装与连接](docs/INSTALL.md)。

这是公开预览版，**未经 Apple 认证**。APK 使用从公开固件中提取的既有实验性配件身份，并非为 DiPlay 新签发的 MFi 身份；其中的私钥可被提取，未来 iOS 是否继续接受及其公开分发适用性尚未确定。Android 签名密钥和配件身份不进入 Git 或源代码压缩包；普通源代码/CI 构建默认不配置身份。部分车机仍可能卡顿或无法应用图标大小设置。

标准导航小组件需要支持 Android 小组件的启动器；比亚迪内置主页不接受任意小组件。悬浮地图和嵌入地图需要启用“CarPlay 仪表地图”。应用和网站都包含十二种语言：英语、简体中文、繁体中文（台湾）、阿拉伯语、俄语、乌克兰语、西班牙语、日语、意大利语、韩语、土耳其语和法语。应用另提供越南语和巴西葡萄牙语。应用的香港／澳门及 Hant 选择使用台湾译文，不宣称提供独立地区翻译。[繁体中文说明](README.zh-TW.md)提供安装、设置、隐私和构建指南。源代码、构建说明及许可证随版本提供。
