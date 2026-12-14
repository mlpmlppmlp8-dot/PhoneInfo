package com.example.model

import androidx.compose.ui.graphics.vector.ImageVector

enum class AppTab(val route: String) {
    DASHBOARD("dashboard"),
    HARDWARE("hardware"),
    SYSTEM("system"),
    SENSORS("sensors"),
    SHORTCUTS("shortcuts")
}

enum class AccentTone {
    CYAN,
    EMERALD,
    AMBER,
    MAGENTA,
    VIOLET,
    CRIMSON
}

data class SpecItem(
    val label: String,
    val value: String,
    val detail: String? = null,
    val badge: String? = null,
    val accent: AccentTone? = null
)

data class SpecSection(
    val id: String,
    val categoryId: String,
    val title: String,
    val subtitle: String,
    val accent: AccentTone,
    val items: List<SpecItem>
)

data class CpuCoreInfo(
    val coreIndex: Int,
    val currentMhz: Int?,
    val minMhz: Int?,
    val maxMhz: Int?,
    val governor: String?
)

data class BatteryTelemetry(
    val levelPercent: Int = 0,
    val statusText: String = "未知",
    val isCharging: Boolean = false,
    val pluggedSource: String = "未连接电源",
    val healthText: String = "良好",
    val technology: String = "Li-ion",
    val voltageMv: Int = 0,
    val temperatureC: Float = 0f,
    val currentMa: Float? = null,
    val powerWatts: Float? = null,
    val chargeCounterMah: Int? = null,
    val cycleCount: Int? = null,
    val isPowerSaveMode: Boolean = false,
    val thermalStatus: String = "正常"
)

data class StorageTelemetry(
    val internalTotalBytes: Long = 0L,
    val internalUsedBytes: Long = 0L,
    val internalAvailBytes: Long = 0L,
    val systemTotalBytes: Long = 0L,
    val systemUsedBytes: Long = 0L,
    val usedPercent: Float = 0f
)

data class RamTelemetry(
    val totalBytes: Long = 0L,
    val availBytes: Long = 0L,
    val usedBytes: Long = 0L,
    val thresholdBytes: Long = 0L,
    val isLowMemory: Boolean = false,
    val usedPercent: Float = 0f,
    val jvmMaxBytes: Long = 0L,
    val jvmUsedBytes: Long = 0L
)

data class LiveTelemetry(
    val ram: RamTelemetry = RamTelemetry(),
    val storage: StorageTelemetry = StorageTelemetry(),
    val battery: BatteryTelemetry = BatteryTelemetry(),
    val cpuCores: List<CpuCoreInfo> = emptyList(),
    val uptimeFormatted: String = "00:00:00",
    val activeNetworkSummary: String = "检测中...",
    val ramHistory: List<Float> = emptyList(),
    val cpuLoadHistory: List<Float> = emptyList()
)

data class DeviceIdentityBanner(
    val marketingName: String = "Android Device",
    val brand: String = "",
    val model: String = "",
    val socLabel: String = "",
    val androidVersion: String = "",
    val apiLevel: Int = 0,
    val securityPatch: String = "",
    val abiSummary: String = "",
    val resolutionSummary: String = "",
    val refreshRateHz: Int = 60,
    val sensorCount: Int = 0,
    val featureCount: Int = 0,
    val cameraCount: Int = 0
)

data class SensorDescriptor(
    val id: String,
    val type: Int,
    val typeName: String,
    val name: String,
    val vendor: String,
    val version: Int,
    val powerMa: Float,
    val maxRange: Float,
    val resolution: Float,
    val minDelayUs: Int,
    val isWakeUp: Boolean,
    val unit: String,
    val accent: AccentTone
)

data class LiveSensorReading(
    val sensorId: String,
    val values: List<Float> = emptyList(),
    val accuracy: Int = 0,
    val historyX: List<Float> = emptyList(),
    val historyY: List<Float> = emptyList(),
    val historyZ: List<Float> = emptyList()
)

data class QuickSensorSnapshot(
    val azimuthDeg: Float? = null,
    val accelMagnitudeG: Float? = null,
    val lightLux: Float? = null,
    val pressureHpa: Float? = null
)

enum class ShortcutCategory(val id: String, val label: String, val accent: AccentTone) {
    ALL("all", "全部入口", AccentTone.CYAN),
    SYSTEM_DEV("system_dev", "系统与开发", AccentTone.CYAN),
    NETWORK("network", "网络与无线", AccentTone.EMERALD),
    POWER_STORAGE("power_storage", "电池与存储", AccentTone.AMBER),
    DISPLAY_AUDIO("display_audio", "显示与声音", AccentTone.VIOLET),
    APPS_PERMS("apps_perms", "应用与权限", AccentTone.MAGENTA),
    SECURITY("security", "安全与定位", AccentTone.CYAN),
    ENGINEERING("engineering", "工程指令码", AccentTone.CRIMSON)
}

sealed interface ShortcutTarget {
    data class ActionIntent(
        val action: String,
        val fallbackAction: String? = null,
        val usePackageUri: Boolean = false,
        val extraAppPackageKey: String? = null
    ) : ShortcutTarget

    data class ComponentIntent(
        val packageName: String,
        val className: String,
        val fallbackAction: String
    ) : ShortcutTarget

    data class DialerCode(val code: String) : ShortcutTarget
}

data class ShortcutEntry(
    val id: String,
    val title: String,
    val subtitle: String,
    val actionHint: String,
    val category: ShortcutCategory,
    val icon: ImageVector,
    val target: ShortcutTarget,
    val isFeatured: Boolean = false,
    val isAvailable: Boolean = true
)

data class DeviceProbeUiState(
    val isLoading: Boolean = true,
    val darkTheme: Boolean = true,
    val identity: DeviceIdentityBanner = DeviceIdentityBanner(),
    val live: LiveTelemetry = LiveTelemetry(),
    val hardwareSections: List<SpecSection> = emptyList(),
    val systemSections: List<SpecSection> = emptyList(),
    val systemFeatures: List<SpecItem> = emptyList(),
    val sensors: List<SensorDescriptor> = emptyList(),
    val selectedSensorId: String? = null,
    val liveSensorReading: LiveSensorReading? = null,
    val quickSensorSnapshot: QuickSensorSnapshot = QuickSensorSnapshot(),
    val shortcuts: List<ShortcutEntry> = emptyList(),
    val searchQuery: String = "",
    val isSearchOpen: Boolean = false,
    val isHardwareLabOpen: Boolean = false
)
