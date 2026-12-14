<div align="center">

<img src="docs/screenshots/app_icon.jpg" width="112" height="112" alt="极客探针 App Icon" style="border-radius: 24px;" />

# 极客探针 · GeekProbe

**全维度 Android 手机硬件参数深度探测 · 实时传感器示波器 · 硬件自检实验室 · 50+ 系统工程快捷跳转中枢**

![Platform](https://img.shields.io/badge/Platform-Android%207.0%2B%20(API%2024--36)-00E5FF?style=for-the-badge&logo=android&logoColor=white)
![Language](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-9B72FF?style=for-the-badge&logo=kotlin&logoColor=white)
![Design](https://img.shields.io/badge/Design-Obsidian%20Cyber--Telemetry%20M3-00E676?style=for-the-badge)
![Permissions](https://img.shields.io/badge/Privacy-Zero%20Dangerous%20Permissions-FFB703?style=for-the-badge)

<br/>

<img src="docs/screenshots/hero_banner.jpg" width="100%" alt="极客探针 Hero Telemetry Banner" />

</div>

---

## ✨ 界面预览 · Screenshots

> 采用 **Obsidian Cyber-Telemetry（黑曜石赛博遥测）** 视觉语言，搭配 **Space Grotesk + JetBrains Mono** 定制字体、实时 Canvas 弧形仪表盘、多通道荧光示波器与双主题一键切换（深邃黑曜石 / 日间精密模式）。

| 实时遥测仪表盘 (Dashboard HUD) | 传感器实时示波实验室 (Sensors Lab) | 50+ 系统万能跳转中枢 (Shortcuts Hub) |
| :---: | :---: | :---: |
| <img src="docs/screenshots/dashboard_hud.jpg" width="260" alt="Dashboard HUD" /> | <img src="docs/screenshots/sensors_oscilloscope.jpg" width="260" alt="Sensors Oscilloscope" /> | <img src="docs/screenshots/shortcuts_hub.jpg" width="260" alt="Shortcuts Hub" /> |
| 实时 RAM / 存储 / 电量弧形表盘<br/>CPU 多核频率矩阵 & 实时波形图 | 电子罗盘 / 重力过载 / 光照仪表<br/>三轴 X/Y/Z 实时多通道示波器 | 50+ 系统深层设置与工程码一键直达<br/>内置屏幕坏点 / 触控 / 马达自检实验室 |

---

## 🚀 核心功能全景（包罗万象）

### 1. 📊 实时遥测总览仪表盘 (`DashboardScreen`)
- **动态硬件身份铭牌**：实时展示设备品牌型号、SoC 芯片平台、Android 版本、API 等级、安全补丁日期与开机运行时长 (`SystemClock.elapsedRealtime()`)。
- **三联发光弧形仪表盘（自定义 Compose `Canvas`）**：每 `1.5s` 动态刷新 **物理内存 RAM 占用率**、**内部存储空间占用**、**电池电量 / 温度 / 电压**。
- **实时波形与多核主频矩阵**：双通道实时折线波形图（RAM 占用曲线 + CPU 频率负载曲线），实时读取 `/sys/devices/system/cpu/cpuX/cpufreq/` 每颗物理核心频率与调频策略 (`Governor`)。
- **一键导出全机体检报告**：自动将全机硬件、系统、网络、DRM 及传感器参数汇总为结构化 Markdown 报告，支持一键复制到剪贴板或调用系统分享面板导出。

### 2. 🔩 深度硬件核心探测 (`HardwareScreen`)
覆盖 7 大硬件子系统，**所有参数均来自真实 Android 原生 API 与 Linux 内核节点**，且支持点击任意参数行一键复制：
- **SoC 与处理器**：`Build.SOC_MANUFACTURER / SOC_MODEL`、核心数、64位/32位 ABI 指令集、`/proc/cpuinfo`（ARM 架构、BogoMIPS、NEON/AES/SHA 扩展指令集）、逐核实时/峰值主频。
- **GPU 图形管线**：通过 **EGL14 离屏 Pbuffer 上下文**真实读取 `GL_RENDERER`、`GL_VENDOR`、`GL_VERSION`、`GL_SHADING_LANGUAGE_VERSION`、`GL_MAX_TEXTURE_SIZE`，以及 **Vulkan 1.0~1.3 硬件等级与版本**。
- **内存与闪存存储**：物理 RAM 总量/已用/可用/低内存警戒线、JVM 堆上限、`/proc/meminfo`（Cached / Buffers / ZRAM Swap）、内部 Data 分区与 Root 系统分区 (`StatFs`)、块大小与模拟存储状态。
- **屏幕与 HDR 显示**：物理分辨率、逻辑 dp 与 `sw` 最小宽度、对角线英寸与 PPI 估算、系统 DPI 档位、当前及全部支持刷新率档位 (`Display.supportedModes`)、**HDR10 / HDR10+ / HLG / Dolby Vision** 能力、DCI-P3 广色域、当前亮度与息屏超时。
- **电池健康与热力温控**：实时电量、充电方式（AC/USB/无线/底座）、电芯化学体系、健康度、温度 (°C)、电压 (mV)、实时电流 (mA)、瞬时估算功率 (W)、剩余电荷 (mAh)、API 34+ 循环次数、`PowerManager` 热力温控状态 (`THERMAL_STATUS_*`)。
- **Camera2 光学模组**：枚举每一颗前置/后置/外接镜头，精确输出像素数 (MP)、CMOS 物理尺寸 (mm)、光圈 (f-stop)、焦距 (mm)、数字变焦倍数、闪光灯、RAW 能力与硬件等级 (`LEGACY / LIMITED / FULL / LEVEL_3`)。
- **音频引擎与编解码器**：原生输出采样率、Buffer 帧大小、低延迟/Pro Audio 特性、多通道音量，以及 `MediaCodecList` 全量统计（AV1 / HEVC / H.264 / VP9 / Dolby Vision / FLAC / Opus / AAC）。

### 3. 🌐 系统固件、网络射频、DRM 安全与特性表 (`SystemScreen`)
- **系统与内核固件**：Android 版本、安全补丁、Build Fingerprint、Bootloader、基带版本、Linux 内核 (`/proc/version`)、ART 虚拟机、Project Treble / A/B 无缝更新 / 动态分区、原生 Root/Su 环境检测、时区与语言。
- **网络与无线连接**：`ConnectivityManager` 活动传输通道（Wi-Fi / 蜂窝 / 以太网 / VPN）、上下行评估带宽、DNS 服务器、全网卡 `NetworkInterface` 本地 IPv4/IPv6 与 MTU、运营商与 SIM 状态、蓝牙 BLE、NFC、Wi-Fi Direct / Aware / RTT / UWB 特性。
- **DRM 版权与安全加密**：实时调用 `MediaDrm` 查询 **Widevine 安全等级 (`L1 / L3`)**、Vendor、Version、System ID、HDCP 级别，检测 **StrongBox 独立安全芯片**、生物识别硬件与 SELinux 状态。
- **硬件特性全表**：支持实时关键词过滤的全部 `PackageManager.systemAvailableFeatures` 系统特性声明清单。

### 4. 📡 实时传感器示波实验室 (`SensorsScreen`)
- **顶部环境仪表条**：实时展示 **电子罗盘方位角 (°)**、**综合重力过载 (G-Force)**、**环境光强 (Lux)**。
- **三轴实时多通道示波器 (`MultiAxisOscilloscope`)**：点击设备上任意一颗物理或融合传感器，立即注册真实 `SensorEventListener`，在黑曜石示波器画布上以 **青 / 绿 / 琥珀三色** 绘制实时滚动波形并精确显示 X / Y / Z 读数。
- **完整传感器注册表**：展示每颗传感器的厂商、量程、分辨率、功耗 (mA) 与 `WAKEUP` 唤醒标识。

### 5. ⚡ 50+ 万能系统跳转中枢 & 内置硬件自检实验室 (`ShortcutsScreen` & `HardwareLabScreen`)
- **7 大分类、50+ 真实 Android 系统入口**：
  - **系统与开发**：开发者选项、关于手机、主设置、无障碍、WebView 内核切换、语言、输入法、日期时间、打印服务。
  - **网络与无线**：Wi-Fi、Android 10+ 悬浮网络面板 (`Settings.Panel`)、Wi-Fi 高级 IP、蓝牙、移动网络、手动搜网、便携热点、飞行模式、VPN、NFC 与 NFC 支付、无线投屏 Cast。
  - **电池与存储**：电池耗电排行、省电模式、后台电池优化白名单、内部存储分析、SD 卡管理。
  - **显示与声音**：显示亮度与刷新率、夜间护眼、声音与振动、原生悬浮音量面板、勿扰权限、实时字幕、息屏屏保。
  - **应用与权限**：全部应用管理、本应用详情、默认应用、悬浮窗权限、修改系统设置、未知来源安装、使用情况访问、通知监听、通知渠道、全盘文件访问管理。
  - **安全与定位**：安全加密、生物识别录入、隐私面板、GPS 定位、账号同步、密码自动填充。
  - **工程指令码（安全拨号盘填充）**：`*#*#4636#*#*`（射频工程测试）、`*#06#`（IMEI/MEID）、`*#*#426#*#*`（FCM 诊断）、`*#*#225#*#*`（日历存储诊断）。
- **内置硬件自检实验室 (`HardwareLabScreen`)**：
  - 🎨 **屏幕坏点与色阶纯色检测**：全屏 7 组测试画面（纯红 / 纯绿 / 纯蓝 / 纯白 / 纯黑 / 灰阶渐变 / 精密网格）。
  - 👆 **多点触控与断触检测**：全屏十字准星实时追踪所有并发手指触点坐标与峰值多指计数。
  - 📳 **线性马达震动波形检验**：清脆短震 / 双连高频脉冲 / 持续震动三档原生 `VibrationEffect` 测试。
  - 🔦 **后置 LED 闪光灯开关**：通过 `CameraManager.setTorchMode` 直接自检补光灯。

### 6. 🔍 全局秒搜 (`SearchOverlayScreen`)
- 顶部搜索框支持一键跨模块同时检索 **全部硬件参数、系统信息、传感器型号、50+ 系统跳转入口**。

---

## 🏗️ 项目架构与技术栈

```text
app/src/main/java/com/example/
├── MainActivity.kt                    # 自适应主容器 (手机 NavigationBar / 平板 NavigationRail) + 主题/搜索/导出调度
├── model/
│   └── DeviceModels.kt                # 全套强类型不可变数据模型与 UI State
├── data/
│   ├── HardwareCollector.kt           # CPU/SoC/EGL14 GPU/RAM/StatFs/Display/Battery/Camera2/MediaCodec 采集引擎
│   ├── SystemCollector.kt             # OS/Kernel/Network/Widevine DRM/Security/Features/Sensors 采集引擎
│   └── ShortcutsCatalog.kt            # 50+ Android 系统设置、悬浮面板与工程指令码注册表 + 兼容回退启动器
├── viewmodel/
│   └── DeviceProbeViewModel.kt        # MVVM 状态管理、1.5s 实时遥测轮询、传感器示波监听与 Markdown 报告生成
└── ui/
    ├── theme/                         # Color.kt / Type.kt (Space Grotesk + JetBrains Mono) / Theme.kt
    ├── components/
    │   └── TelemetryComponents.kt     # GlassTelemetryCard / CircularTelemetryGauge / LiveSparklineChart / MultiAxisOscilloscope
    └── screens/
        ├── DashboardScreen.kt         # 实时遥测总览仪表盘
        ├── HardwareScreen.kt          # 深度硬件参数分类浏览
        ├── SystemScreen.kt            # 系统固件、网络、DRM 与特性表
        ├── SensorsScreen.kt           # 实时传感器示波实验室
        ├── ShortcutsScreen.kt         # 50+ 系统万能跳转中枢
        ├── HardwareLabScreen.kt       # 屏幕坏点 / 多点触控 / 线性马达 / 手电筒自检实验室
        └── SearchOverlayScreen.kt     # 跨维度全局即时搜索
```

### 核心技术亮点
- **100% Kotlin + Jetpack Compose + Material Design 3**，支持 `enableEdgeToEdge()` 与完整 `WindowInsets` 安全区适配。
- **自适应响应式布局**：通过 `BoxWithConstraints` 自动在手机端使用底部 `NavigationBar`，在大屏折叠屏/平板端切换为侧边 `NavigationRail`。
- **零危险权限弹窗**：仅声明 3 项安装时普通权限（`ACCESS_NETWORK_STATE`、`ACCESS_WIFI_STATE`、`VIBRATE`），严格遵循 Google Play 隐私合规准则。
- **极致轻量化**：未引入冗余重型第三方框架，纯原生 Android SDK 与定制 Compose Canvas 渲染，流畅丝滑。

---

## 🛠️ 本地构建指南

### 环境要求
- Android Studio Ladybug / Meerkat 或更高版本
- JDK 11+
- Android SDK API 36（支持最低运行版本 Android 7.0 / API 24）

### 编译命令
```bash
# 编译 Debug 安装包
./gradlew :app:assembleDebug

# 运行本地单元测试
./gradlew :app:testDebugUnitTest
```

---

<div align="center">
  <sub>Crafted with precision using Kotlin & Jetpack Compose · 极客探针 GeekProbe</sub>
</div>
