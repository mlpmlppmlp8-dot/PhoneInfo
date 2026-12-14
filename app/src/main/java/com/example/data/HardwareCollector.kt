package com.example.data

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.media.MediaCodecList
import android.opengl.EGL14
import android.opengl.EGLConfig
import android.opengl.GLES20
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.PowerManager
import android.os.StatFs
import android.provider.Settings
import android.util.DisplayMetrics
import android.view.Display
import android.view.WindowManager
import com.example.model.AccentTone
import com.example.model.BatteryTelemetry
import com.example.model.CpuCoreInfo
import com.example.model.RamTelemetry
import com.example.model.SpecItem
import com.example.model.SpecSection
import com.example.model.StorageTelemetry
import java.io.File
import java.util.Locale
import kotlin.math.hypot
import kotlin.math.roundToInt

object HardwareCollector {

    fun collectRamTelemetry(context: Context): RamTelemetry {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val mi = ActivityManager.MemoryInfo()
        am.getMemoryInfo(mi)
        val total = mi.totalMem.coerceAtLeast(1L)
        val avail = mi.availMem.coerceAtLeast(0L)
        val used = (total - avail).coerceAtLeast(0L)
        val runtime = Runtime.getRuntime()
        val jvmMax = runtime.maxMemory()
        val jvmUsed = runtime.totalMemory() - runtime.freeMemory()
        return RamTelemetry(
            totalBytes = total,
            availBytes = avail,
            usedBytes = used,
            thresholdBytes = mi.threshold,
            isLowMemory = mi.lowMemory,
            usedPercent = (used.toFloat() / total.toFloat()).coerceIn(0f, 1f),
            jvmMaxBytes = jvmMax,
            jvmUsedBytes = jvmUsed
        )
    }

    fun collectStorageTelemetry(): StorageTelemetry {
        val dataStat = runCatching { StatFs(Environment.getDataDirectory().path) }.getOrNull()
        val rootStat = runCatching { StatFs(Environment.getRootDirectory().path) }.getOrNull()

        val intTotal = dataStat?.totalBytes ?: 0L
        val intAvail = dataStat?.availableBytes ?: 0L
        val intUsed = (intTotal - intAvail).coerceAtLeast(0L)

        val sysTotal = rootStat?.totalBytes ?: 0L
        val sysAvail = rootStat?.availableBytes ?: 0L
        val sysUsed = (sysTotal - sysAvail).coerceAtLeast(0L)

        val pct = if (intTotal > 0L) (intUsed.toFloat() / intTotal.toFloat()).coerceIn(0f, 1f) else 0f
        return StorageTelemetry(
            internalTotalBytes = intTotal,
            internalUsedBytes = intUsed,
            internalAvailBytes = intAvail,
            systemTotalBytes = sysTotal,
            systemUsedBytes = sysUsed,
            usedPercent = pct
        )
    }

    fun collectCpuCores(): List<CpuCoreInfo> {
        val count = Runtime.getRuntime().availableProcessors().coerceAtLeast(1)
        return (0 until count).map { idx ->
            val base = "/sys/devices/system/cpu/cpu$idx/cpufreq"
            val curKhz = readIntFile("$base/scaling_cur_freq")
            val minKhz = readIntFile("$base/cpuinfo_min_freq") ?: readIntFile("$base/scaling_min_freq")
            val maxKhz = readIntFile("$base/cpuinfo_max_freq") ?: readIntFile("$base/scaling_max_freq")
            val gov = readTextFile("$base/scaling_governor")
            CpuCoreInfo(
                coreIndex = idx,
                currentMhz = curKhz?.div(1000),
                minMhz = minKhz?.div(1000),
                maxMhz = maxKhz?.div(1000),
                governor = gov
            )
        }
    }

    fun collectBatteryTelemetry(context: Context): BatteryTelemetry {
        val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val pct = if (level >= 0 && scale > 0) ((level * 100f) / scale).roundToInt() else 0

        val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val statusText = when (status) {
            BatteryManager.BATTERY_STATUS_CHARGING -> "正在充电"
            BatteryManager.BATTERY_STATUS_FULL -> "已充满"
            BatteryManager.BATTERY_STATUS_DISCHARGING -> "放电中"
            BatteryManager.BATTERY_STATUS_NOT_CHARGING -> "未充电"
            else -> "未知状态"
        }
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL

        val plugged = intent?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0
        val pluggedSource = when (plugged) {
            BatteryManager.BATTERY_PLUGGED_AC -> "交流适配器 (AC)"
            BatteryManager.BATTERY_PLUGGED_USB -> "USB 数据口"
            BatteryManager.BATTERY_PLUGGED_WIRELESS -> "无线充电"
            else -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                plugged == BatteryManager.BATTERY_PLUGGED_DOCK
            ) "底座充电 (Dock)" else "电池供电"
        }

        val health = intent?.getIntExtra(BatteryManager.EXTRA_HEALTH, -1) ?: -1
        val healthText = when (health) {
            BatteryManager.BATTERY_HEALTH_GOOD -> "健康良好"
            BatteryManager.BATTERY_HEALTH_OVERHEAT -> "温度过高"
            BatteryManager.BATTERY_HEALTH_DEAD -> "电池老化"
            BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> "电压过高"
            BatteryManager.BATTERY_HEALTH_COLD -> "温度过低"
            else -> "正常"
        }

        val tech = intent?.getStringExtra(BatteryManager.EXTRA_TECHNOLOGY)?.ifBlank { "Li-ion" } ?: "Li-ion"
        val voltageMv = intent?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0) ?: 0
        val tempTenths = intent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0
        val tempC = tempTenths / 10f

        val bm = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
        val rawCurrent = bm?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW)
        val currentMa = if (rawCurrent != null && rawCurrent != Int.MIN_VALUE && rawCurrent != 0) {
            // Normalize microamperes vs milliamperes across OEM HAL differences
            if (kotlin.math.abs(rawCurrent) > 10_000) rawCurrent / 1000f else rawCurrent.toFloat()
        } else null

        val powerWatts = if (currentMa != null && voltageMv > 0) {
            (kotlin.math.abs(currentMa) * voltageMv) / 1_000_000f
        } else null

        val rawCounter = bm?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CHARGE_COUNTER)
        val chargeMah = if (rawCounter != null && rawCounter > 0 && rawCounter != Int.MIN_VALUE) {
            rawCounter / 1000
        } else null

        val cycleCount = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            intent?.getIntExtra(BatteryManager.EXTRA_CYCLE_COUNT, -1)?.takeIf { it >= 0 }
        } else null

        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val isPowerSave = pm?.isPowerSaveMode == true
        val thermalStatus = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && pm != null) {
            when (pm.currentThermalStatus) {
                PowerManager.THERMAL_STATUS_NONE -> "低温凉爽 (NONE)"
                PowerManager.THERMAL_STATUS_LIGHT -> "轻度温热 (LIGHT)"
                PowerManager.THERMAL_STATUS_MODERATE -> "中度发热 (MODERATE)"
                PowerManager.THERMAL_STATUS_SEVERE -> "显著发热 (SEVERE)"
                PowerManager.THERMAL_STATUS_CRITICAL -> "临界高温 (CRITICAL)"
                PowerManager.THERMAL_STATUS_EMERGENCY -> "紧急降频 (EMERGENCY)"
                PowerManager.THERMAL_STATUS_SHUTDOWN -> "过热关机 (SHUTDOWN)"
                else -> "正常"
            }
        } else {
            when {
                tempC >= 43f -> "偏高"
                tempC >= 37f -> "微热"
                else -> "凉爽"
            }
        }

        return BatteryTelemetry(
            levelPercent = pct,
            statusText = statusText,
            isCharging = isCharging,
            pluggedSource = pluggedSource,
            healthText = healthText,
            technology = tech,
            voltageMv = voltageMv,
            temperatureC = tempC,
            currentMa = currentMa,
            powerWatts = powerWatts,
            chargeCounterMah = chargeMah,
            cycleCount = cycleCount,
            isPowerSaveMode = isPowerSave,
            thermalStatus = thermalStatus
        )
    }

    fun collectAllHardwareSections(context: Context): List<SpecSection> {
        return listOf(
            buildSocCpuSection(),
            buildGpuSection(context),
            buildMemoryStorageSection(context),
            buildDisplaySection(context),
            buildBatteryThermalSection(context),
            buildCameraSection(context),
            buildAudioCodecSection(context)
        )
    }

    private fun buildSocCpuSection(): SpecSection {
        val cpuInfoMap = parseProcCpuInfo()
        val cores = collectCpuCores()
        val items = mutableListOf<SpecItem>()

        val socModel = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            listOf(Build.SOC_MANUFACTURER, Build.SOC_MODEL)
                .filter { it.isNotBlank() && it != Build.UNKNOWN }
                .joinToString(" ")
                .ifBlank { cpuInfoMap["Hardware"] ?: Build.HARDWARE }
        } else {
            cpuInfoMap["Hardware"] ?: Build.HARDWARE
        }

        items += SpecItem("SoC 芯片平台", socModel, detail = "Board: ${Build.BOARD}", accent = AccentTone.CYAN)
        items += SpecItem("物理逻辑核心数", "${cores.size} Cores", badge = "${cores.size} 核")
        items += SpecItem("支持指令集 ABI", Build.SUPPORTED_ABIS.joinToString(", "))
        if (Build.SUPPORTED_64_BIT_ABIS.isNotEmpty()) {
            items += SpecItem("64位架构", Build.SUPPORTED_64_BIT_ABIS.joinToString(", "), badge = "64-BIT", accent = AccentTone.EMERALD)
        }
        items += SpecItem("硬件代号 (Hardware)", Build.HARDWARE)

        val maxFreq = cores.mapNotNull { it.maxMhz }.maxOrNull()
        val minFreq = cores.mapNotNull { it.minMhz }.minOrNull()
        if (maxFreq != null) {
            items += SpecItem(
                "峰值主频范围",
                "${minFreq ?: "?"} MHz ~ $maxFreq MHz",
                detail = String.format(Locale.US, "最高 %.2f GHz", maxFreq / 1000f),
                accent = AccentTone.AMBER
            )
        }

        val governors = cores.mapNotNull { it.governor }.distinct()
        if (governors.isNotEmpty()) {
            items += SpecItem("CPU 调频策略 (Governor)", governors.joinToString(" / "))
        }

        cpuInfoMap["Processor"]?.let { items += SpecItem("处理器架构标识", it) }
        cpuInfoMap["CPU architecture"]?.let { items += SpecItem("ARM 架构版本", "ARMv$it") }
        cpuInfoMap["BogoMIPS"]?.let { items += SpecItem("BogoMIPS", it) }
        cpuInfoMap["Features"]?.let { features ->
            val preview = features.split(" ").filter { it.isNotBlank() }.take(14).joinToString(" · ")
            items += SpecItem("CPU 扩展指令集", preview, detail = "完整特性数: ${features.split(" ").count { it.isNotBlank() }}")
        }

        cores.forEach { core ->
            val freqLabel = when {
                core.currentMhz != null && core.maxMhz != null -> "${core.currentMhz} / ${core.maxMhz} MHz"
                core.maxMhz != null -> "Max ${core.maxMhz} MHz"
                else -> "内核频率受系统隔离"
            }
            items += SpecItem("Core #${core.coreIndex}", freqLabel, detail = core.governor?.let { "Governor: $it" })
        }

        return SpecSection(
            id = "soc_cpu",
            categoryId = "soc",
            title = "SoC 与处理器核心",
            subtitle = "$socModel · ${cores.size} 核心架构",
            accent = AccentTone.CYAN,
            items = items
        )
    }

    private fun buildGpuSection(context: Context): SpecSection {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val glEsVersion = am.deviceConfigurationInfo.glEsVersion
        val egl = queryEglGpuInfo()
        val pm = context.packageManager

        val hasVulkan = pm.hasSystemFeature(PackageManager.FEATURE_VULKAN_HARDWARE_LEVEL)
        val vulkanLevel = if (hasVulkan) {
            when {
                pm.hasSystemFeature(PackageManager.FEATURE_VULKAN_HARDWARE_LEVEL, 1) -> "Level 1 (完整硬件支持)"
                else -> "Level 0 (基础硬件支持)"
            }
        } else "不支持"

        val vulkanVersion = when {
            pm.hasSystemFeature(PackageManager.FEATURE_VULKAN_HARDWARE_VERSION, 0x403000) -> "Vulkan 1.3+"
            pm.hasSystemFeature(PackageManager.FEATURE_VULKAN_HARDWARE_VERSION, 0x402000) -> "Vulkan 1.2"
            pm.hasSystemFeature(PackageManager.FEATURE_VULKAN_HARDWARE_VERSION, 0x401000) -> "Vulkan 1.1"
            pm.hasSystemFeature(PackageManager.FEATURE_VULKAN_HARDWARE_VERSION, 0x400003) -> "Vulkan 1.0"
            else -> if (hasVulkan) "已支持" else "未检测到"
        }

        val items = listOf(
            SpecItem("GPU 渲染器 (Renderer)", egl.renderer, accent = AccentTone.VIOLET),
            SpecItem("GPU 厂商 (Vendor)", egl.vendor),
            SpecItem("OpenGL ES 版本", "OpenGL ES $glEsVersion", detail = egl.version, badge = "GL $glEsVersion"),
            SpecItem("着色器语言 (GLSL)", egl.shadingLanguage),
            SpecItem("最大纹理尺寸", if (egl.maxTextureSize > 0) "${egl.maxTextureSize} × ${egl.maxTextureSize} px" else "未知"),
            SpecItem("Vulkan API 版本", vulkanVersion, badge = if (hasVulkan) "VULKAN" else null, accent = if (hasVulkan) AccentTone.EMERALD else null),
            SpecItem("Vulkan 硬件等级", vulkanLevel),
            SpecItem("OpenGL ES 扩展包 (AEP)", if (pm.hasSystemFeature(PackageManager.FEATURE_OPENGLES_EXTENSION_PACK)) "支持" else "不支持")
        )

        return SpecSection(
            id = "gpu",
            categoryId = "gpu",
            title = "GPU 图形与渲染管线",
            subtitle = "${egl.renderer} · GL ES $glEsVersion",
            accent = AccentTone.VIOLET,
            items = items
        )
    }

    private fun buildMemoryStorageSection(context: Context): SpecSection {
        val ram = collectRamTelemetry(context)
        val storage = collectStorageTelemetry()
        val memInfo = parseProcMemInfo()
        val dataStat = runCatching { StatFs(Environment.getDataDirectory().path) }.getOrNull()

        val items = mutableListOf(
            SpecItem("物理总内存 (RAM)", formatBytes(ram.totalBytes), badge = "RAM", accent = AccentTone.CYAN),
            SpecItem("当前已用内存", "${formatBytes(ram.usedBytes)} (${(ram.usedPercent * 100).roundToInt()}%)"),
            SpecItem("当前可用内存", formatBytes(ram.availBytes), accent = AccentTone.EMERALD),
            SpecItem("系统低内存警戒线", formatBytes(ram.thresholdBytes), badge = if (ram.isLowMemory) "低内存" else "充裕"),
            SpecItem("应用 JVM 堆上限", formatBytes(ram.jvmMaxBytes), detail = "当前应用堆占用: ${formatBytes(ram.jvmUsedBytes)}"),
            SpecItem("内部存储总容量 (Data)", formatBytes(storage.internalTotalBytes), badge = "STORAGE", accent = AccentTone.AMBER),
            SpecItem("内部存储已用", "${formatBytes(storage.internalUsedBytes)} (${(storage.usedPercent * 100).roundToInt()}%)"),
            SpecItem("内部存储可用", formatBytes(storage.internalAvailBytes)),
            SpecItem("系统分区总容量 (Root)", formatBytes(storage.systemTotalBytes), detail = "已用 ${formatBytes(storage.systemUsedBytes)}"),
            SpecItem("文件系统块大小", dataStat?.let { "${it.blockSizeLong} Bytes" } ?: "未知"),
            SpecItem("外部存储状态", Environment.getExternalStorageState(), detail = "模拟存储: ${if (Environment.isExternalStorageEmulated()) "是" else "否"} · 可移除: ${if (Environment.isExternalStorageRemovable()) "是" else "否"}")
        )

        memInfo["MemFree"]?.let { items += SpecItem("内核空闲内存 (MemFree)", it) }
        memInfo["Cached"]?.let { items += SpecItem("页面缓存 (Cached)", it) }
        memInfo["Buffers"]?.let { items += SpecItem("内核缓冲 (Buffers)", it) }
        memInfo["SwapTotal"]?.let { items += SpecItem("ZRAM / Swap 总量", it, detail = memInfo["SwapFree"]?.let { f -> "空闲: $f" }) }

        return SpecSection(
            id = "memory_storage",
            categoryId = "memory",
            title = "运行内存与闪存存储",
            subtitle = "${formatBytes(ram.totalBytes)} RAM · ${formatBytes(storage.internalTotalBytes)} Storage",
            accent = AccentTone.EMERALD,
            items = items
        )
    }

    @Suppress("DEPRECATION")
    private fun buildDisplaySection(context: Context): SpecSection {
        val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val metrics = context.resources.displayMetrics
        val config = context.resources.configuration

        val realWidth: Int
        val realHeight: Int
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val bounds = wm.maximumWindowMetrics.bounds
            realWidth = bounds.width()
            realHeight = bounds.height()
        } else {
            val realMetrics = DisplayMetrics()
            wm.defaultDisplay.getRealMetrics(realMetrics)
            realWidth = realMetrics.widthPixels
            realHeight = realMetrics.heightPixels
        }

        val display: Display? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            runCatching { context.display }.getOrNull() ?: wm.defaultDisplay
        } else {
            wm.defaultDisplay
        }

        val refreshRate = display?.refreshRate ?: 60f
        val supportedRates = display?.supportedModes
            ?.map { it.refreshRate.roundToInt() }
            ?.distinct()
            ?.sorted()
            ?.joinToString(" / ") { "${it}Hz" } ?: "${refreshRate.roundToInt()}Hz"

        val widthInches = if (metrics.xdpi > 0f) realWidth / metrics.xdpi else 0f
        val heightInches = if (metrics.ydpi > 0f) realHeight / metrics.ydpi else 0f
        val diagInches = hypot(widthInches.toDouble(), heightInches.toDouble())
        val ppi = if (diagInches > 0.5) (hypot(realWidth.toDouble(), realHeight.toDouble()) / diagInches).roundToInt() else metrics.densityDpi

        val hdrList = mutableListOf<String>()
        val hdrTypes = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            display?.mode?.supportedHdrTypes ?: intArrayOf()
        } else {
            display?.hdrCapabilities?.supportedHdrTypes ?: intArrayOf()
        }
        hdrTypes.forEach { t ->
            when (t) {
                Display.HdrCapabilities.HDR_TYPE_DOLBY_VISION -> hdrList += "Dolby Vision"
                Display.HdrCapabilities.HDR_TYPE_HDR10 -> hdrList += "HDR10"
                Display.HdrCapabilities.HDR_TYPE_HDR10_PLUS -> hdrList += "HDR10+"
                Display.HdrCapabilities.HDR_TYPE_HLG -> hdrList += "HLG"
            }
        }
        val hdrSummary = if (hdrList.isEmpty()) "SDR (无硬件 HDR 声明)" else hdrList.distinct().joinToString(" · ")

        val wideColor = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if (config.isScreenWideColorGamut) "支持 (DCI-P3 / 广色域)" else "标准 sRGB"
        } else "标准 sRGB"

        val brightness = runCatching {
            Settings.System.getInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS)
        }.getOrNull()
        val brightnessMode = runCatching {
            if (Settings.System.getInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS_MODE) ==
                Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC
            ) "自动亮度" else "手动亮度"
        }.getOrDefault("未知")
        val timeoutSec = runCatching {
            Settings.System.getInt(context.contentResolver, Settings.System.SCREEN_OFF_TIMEOUT) / 1000
        }.getOrNull()

        val densityBucket = when {
            metrics.densityDpi >= 640 -> "xxxhdpi"
            metrics.densityDpi >= 480 -> "xxhdpi"
            metrics.densityDpi >= 320 -> "xhdpi"
            metrics.densityDpi >= 240 -> "hdpi"
            else -> "mdpi"
        }

        val items = listOf(
            SpecItem("物理分辨率", "$realWidth × $realHeight px", badge = "${refreshRate.roundToInt()}Hz", accent = AccentTone.CYAN),
            SpecItem("逻辑尺寸 (dp)", "${config.screenWidthDp} × ${config.screenHeightDp} dp", detail = "Smallest Width: sw${config.smallestScreenWidthDp}dp"),
            SpecItem("估算对角尺寸 / 像素密度", String.format(Locale.US, "%.2f 英寸 · ~%d PPI", diagInches, ppi)),
            SpecItem("系统屏幕密度 (DPI)", "${metrics.densityDpi} dpi ($densityBucket)", detail = "缩放系数: ${metrics.density}x · 字体缩放: ${config.fontScale}x"),
            SpecItem("当前与支持刷新率", String.format(Locale.US, "%.1f Hz", refreshRate), detail = "全部挡位: $supportedRates", accent = AccentTone.EMERALD),
            SpecItem("HDR 高动态范围", hdrSummary, badge = if (hdrList.isNotEmpty()) "HDR" else null),
            SpecItem("色彩空间", wideColor),
            SpecItem("精准 X / Y DPI", String.format(Locale.US, "X: %.1f · Y: %.1f", metrics.xdpi, metrics.ydpi)),
            SpecItem("当前亮度设置", brightness?.let { "$it / 255 ($brightnessMode)" } ?: brightnessMode),
            SpecItem("自动息屏时间", timeoutSec?.let { "${it} 秒" } ?: "未知")
        )

        return SpecSection(
            id = "display",
            categoryId = "display",
            title = "屏幕显示与刷新率",
            subtitle = "$realWidth×$realHeight · ${refreshRate.roundToInt()}Hz · $ppi PPI",
            accent = AccentTone.CYAN,
            items = items
        )
    }

    private fun buildBatteryThermalSection(context: Context): SpecSection {
        val b = collectBatteryTelemetry(context)
        val items = mutableListOf(
            SpecItem("当前电量与状态", "${b.levelPercent}% · ${b.statusText}", badge = if (b.isCharging) "充电中" else "放电", accent = AccentTone.AMBER),
            SpecItem("电源输入方式", b.pluggedSource),
            SpecItem("电池温度", String.format(Locale.US, "%.1f °C", b.temperatureC), accent = if (b.temperatureC >= 40f) AccentTone.CRIMSON else AccentTone.EMERALD),
            SpecItem("实时电压", "${b.voltageMv} mV", detail = String.format(Locale.US, "%.3f V", b.voltageMv / 1000f)),
            SpecItem("实时充放电电流", b.currentMa?.let { String.format(Locale.US, "%.0f mA", it) } ?: "硬件未上报"),
            SpecItem("估算瞬时功率", b.powerWatts?.let { String.format(Locale.US, "%.2f W", it) } ?: "需电流数据"),
            SpecItem("电池健康度", b.healthText),
            SpecItem("电芯化学体系", b.technology),
            SpecItem("当前剩余电荷估算", b.chargeCounterMah?.let { "$it mAh" } ?: "系统未暴露"),
            SpecItem("温控热力状态", b.thermalStatus, badge = "THERMAL"),
            SpecItem("系统省电模式", if (b.isPowerSaveMode) "已开启" else "未开启")
        )
        b.cycleCount?.let {
            items += SpecItem("电池循环次数", "$it 次", badge = "API 34+")
        }

        return SpecSection(
            id = "battery_thermal",
            categoryId = "battery",
            title = "电池健康与热力温控",
            subtitle = "${b.levelPercent}% · ${String.format(Locale.US, "%.1f°C", b.temperatureC)} · ${b.voltageMv}mV",
            accent = AccentTone.AMBER,
            items = items
        )
    }

    private fun buildCameraSection(context: Context): SpecSection {
        val cm = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
        val items = mutableListOf<SpecItem>()
        val cameraIds = runCatching { cm?.cameraIdList ?: emptyArray() }.getOrDefault(emptyArray())

        if (cameraIds.isEmpty()) {
            items += SpecItem("相机模组", "未检测到 Camera2 硬件设备")
        } else {
            items += SpecItem("检测到的逻辑/物理镜头数", "${cameraIds.size} 颗模组", badge = "CAMERA2", accent = AccentTone.MAGENTA)
            cameraIds.forEach { id ->
                runCatching {
                    val chars = cm!!.getCameraCharacteristics(id)
                    val facing = when (chars.get(CameraCharacteristics.LENS_FACING)) {
                        CameraCharacteristics.LENS_FACING_BACK -> "后置镜头"
                        CameraCharacteristics.LENS_FACING_FRONT -> "前置镜头"
                        CameraCharacteristics.LENS_FACING_EXTERNAL -> "外接镜头"
                        else -> "未知朝向"
                    }
                    val pixelSize = chars.get(CameraCharacteristics.SENSOR_INFO_PIXEL_ARRAY_SIZE)
                    val mp = if (pixelSize != null) {
                        String.format(Locale.US, "%.1f MP", (pixelSize.width.toLong() * pixelSize.height.toLong()) / 1_000_000.0)
                    } else "未知像素"

                    val apertures = chars.get(CameraCharacteristics.LENS_INFO_AVAILABLE_APERTURES)
                    val apertureStr = apertures?.firstOrNull()?.let { String.format(Locale.US, "f/%.2f", it) } ?: ""

                    val focals = chars.get(CameraCharacteristics.LENS_INFO_AVAILABLE_FOCAL_LENGTHS)
                    val focalStr = focals?.firstOrNull()?.let { String.format(Locale.US, "%.2fmm", it) } ?: ""

                    val physical = chars.get(CameraCharacteristics.SENSOR_INFO_PHYSICAL_SIZE)
                    val sensorDim = physical?.let { String.format(Locale.US, "%.2f×%.2fmm", it.width, it.height) } ?: ""

                    val hwLevel = when (chars.get(CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL)) {
                        CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL_3 -> "LEVEL_3 (旗舰RAW/YUV)"
                        CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL_FULL -> "FULL (全手动控制)"
                        CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL_LIMITED -> "LIMITED"
                        CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL_LEGACY -> "LEGACY"
                        else -> "STANDARD"
                    }
                    val hasFlash = chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
                    val maxZoom = chars.get(CameraCharacteristics.SCALER_AVAILABLE_MAX_DIGITAL_ZOOM) ?: 1f
                    val caps = chars.get(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES) ?: intArrayOf()
                    val hasRaw = caps.contains(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES_RAW)

                    val detailParts = listOfNotNull(
                        pixelSize?.let { "${it.width}×${it.height}" },
                        sensorDim.takeIf { it.isNotBlank() },
                        "缩放 ${String.format(Locale.US, "%.1fx", maxZoom)}",
                        if (hasFlash) "含闪光灯" else null,
                        if (hasRaw) "支持RAW" else null,
                        hwLevel
                    ).joinToString(" · ")

                    items += SpecItem(
                        label = "Camera #$id ($facing)",
                        value = listOf(mp, apertureStr, focalStr).filter { it.isNotBlank() }.joinToString(" "),
                        detail = detailParts,
                        badge = if (hasRaw) "RAW" else null
                    )
                }
            }
        }

        return SpecSection(
            id = "camera",
            categoryId = "camera",
            title = "相机光学与传感器模组",
            subtitle = "Camera2 API · 共 ${cameraIds.size} 个摄像头通道",
            accent = AccentTone.MAGENTA,
            items = items
        )
    }

    private fun buildAudioCodecSection(context: Context): SpecSection {
        val audio = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val pm = context.packageManager

        val sampleRate = audio.getProperty(AudioManager.PROPERTY_OUTPUT_SAMPLE_RATE) ?: "未知"
        val framesPerBuffer = audio.getProperty(AudioManager.PROPERTY_OUTPUT_FRAMES_PER_BUFFER) ?: "未知"
        val ringerMode = when (audio.ringerMode) {
            AudioManager.RINGER_MODE_NORMAL -> "响铃模式"
            AudioManager.RINGER_MODE_VIBRATE -> "振动模式"
            AudioManager.RINGER_MODE_SILENT -> "静音模式"
            else -> "未知"
        }

        val mediaVol = "${audio.getStreamVolume(AudioManager.STREAM_MUSIC)} / ${audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC)}"
        val ringVol = "${audio.getStreamVolume(AudioManager.STREAM_RING)} / ${audio.getStreamMaxVolume(AudioManager.STREAM_RING)}"
        val alarmVol = "${audio.getStreamVolume(AudioManager.STREAM_ALARM)} / ${audio.getStreamMaxVolume(AudioManager.STREAM_ALARM)}"

        val codecs = runCatching { MediaCodecList(MediaCodecList.ALL_CODECS).codecInfos.toList() }.getOrDefault(emptyList())
        val videoDecoders = codecs.filter { !it.isEncoder && it.supportedTypes.any { t -> t.startsWith("video/") } }
        val videoEncoders = codecs.filter { it.isEncoder && it.supportedTypes.any { t -> t.startsWith("video/") } }
        val audioCodecs = codecs.filter { it.supportedTypes.any { t -> t.startsWith("audio/") } }

        val supportedFormats = buildList {
            val allMime = codecs.flatMap { it.supportedTypes.toList() }.map { it.lowercase(Locale.US) }.toSet()
            if (allMime.any { it.contains("av01") }) add("AV1")
            if (allMime.any { it.contains("hevc") }) add("HEVC/H.265")
            if (allMime.any { it.contains("avc") }) add("AVC/H.264")
            if (allMime.any { it.contains("vp9") }) add("VP9")
            if (allMime.any { it.contains("dolby-vision") }) add("Dolby Vision")
            if (allMime.any { it.contains("flac") }) add("FLAC")
            if (allMime.any { it.contains("opus") }) add("Opus")
            if (allMime.any { it.contains("mp4a") }) add("AAC")
        }

        val items = listOf(
            SpecItem("原生输出采样率", "$sampleRate Hz", detail = "每缓冲区帧数: $framesPerBuffer frames", accent = AccentTone.VIOLET),
            SpecItem("当前响铃模式", ringerMode),
            SpecItem("通道音量状态", "媒体 $mediaVol · 铃声 $ringVol · 闹钟 $alarmVol"),
            SpecItem("低延迟 / 专业音频", buildString {
                append(if (pm.hasSystemFeature(PackageManager.FEATURE_AUDIO_LOW_LATENCY)) "低延迟 ✓" else "低延迟 ✗")
                append("  ·  ")
                append(if (pm.hasSystemFeature(PackageManager.FEATURE_AUDIO_PRO)) "Pro Audio ✓" else "Pro Audio ✗")
            }),
            SpecItem("系统编解码器总数", "${codecs.size} 个", detail = "视频解码 ${videoDecoders.size} · 视频编码 ${videoEncoders.size} · 音频 ${audioCodecs.size}", badge = "CODEC"),
            SpecItem("主流媒体格式硬/软解", supportedFormats.joinToString(" · ").ifBlank { "标准系统格式" }, accent = AccentTone.EMERALD)
        )

        return SpecSection(
            id = "audio_codec",
            categoryId = "audio",
            title = "音频引擎与媒体编解码器",
            subtitle = "${sampleRate}Hz · ${codecs.size} 个 MediaCodec 引擎",
            accent = AccentTone.VIOLET,
            items = items
        )
    }

    private data class EglGpuInfo(
        val renderer: String,
        val vendor: String,
        val version: String,
        val shadingLanguage: String,
        val maxTextureSize: Int
    )

    private fun queryEglGpuInfo(): EglGpuInfo {
        return runCatching {
            val display = EGL14.eglGetDisplay(EGL14.EGL_DEFAULT_DISPLAY)
            val version = IntArray(2)
            if (!EGL14.eglInitialize(display, version, 0, version, 1)) {
                return EglGpuInfo("未知 GPU", "未知厂商", "OpenGL ES", "未知", 0)
            }
            val configAttrib = intArrayOf(
                EGL14.EGL_RENDERABLE_TYPE, EGL14.EGL_OPENGL_ES2_BIT,
                EGL14.EGL_SURFACE_TYPE, EGL14.EGL_PBUFFER_BIT,
                EGL14.EGL_RED_SIZE, 8,
                EGL14.EGL_GREEN_SIZE, 8,
                EGL14.EGL_BLUE_SIZE, 8,
                EGL14.EGL_NONE
            )
            val configs = arrayOfNulls<EGLConfig>(1)
            val numConfig = IntArray(1)
            EGL14.eglChooseConfig(display, configAttrib, 0, configs, 0, 1, numConfig, 0)
            val config = configs[0] ?: return EglGpuInfo("未知 GPU", "未知厂商", "OpenGL ES", "未知", 0)

            val surfAttrib = intArrayOf(EGL14.EGL_WIDTH, 1, EGL14.EGL_HEIGHT, 1, EGL14.EGL_NONE)
            val surface = EGL14.eglCreatePbufferSurface(display, config, surfAttrib, 0)
            val ctxAttrib = intArrayOf(EGL14.EGL_CONTEXT_CLIENT_VERSION, 2, EGL14.EGL_NONE)
            val context = EGL14.eglCreateContext(display, config, EGL14.EGL_NO_CONTEXT, ctxAttrib, 0)

            EGL14.eglMakeCurrent(display, surface, surface, context)
            val renderer = GLES20.glGetString(GLES20.GL_RENDERER) ?: "未知 GPU"
            val vendor = GLES20.glGetString(GLES20.GL_VENDOR) ?: "未知厂商"
            val glVersion = GLES20.glGetString(GLES20.GL_VERSION) ?: "OpenGL ES"
            val glsl = GLES20.glGetString(GLES20.GL_SHADING_LANGUAGE_VERSION) ?: "未知"
            val maxTex = IntArray(1)
            GLES20.glGetIntegerv(GLES20.GL_MAX_TEXTURE_SIZE, maxTex, 0)

            EGL14.eglMakeCurrent(display, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_CONTEXT)
            EGL14.eglDestroySurface(display, surface)
            EGL14.eglDestroyContext(display, context)
            EGL14.eglTerminate(display)

            EglGpuInfo(renderer, vendor, glVersion, glsl, maxTex[0])
        }.getOrElse {
            EglGpuInfo("硬件渲染器", Build.HARDWARE, "OpenGL ES", "未知", 0)
        }
    }

    private fun parseProcCpuInfo(): Map<String, String> {
        val map = mutableMapOf<String, String>()
        runCatching {
            File("/proc/cpuinfo").readLines().forEach { line ->
                val idx = line.indexOf(':')
                if (idx > 0) {
                    val key = line.substring(0, idx).trim()
                    val value = line.substring(idx + 1).trim()
                    if (key.isNotEmpty() && value.isNotEmpty() && !map.containsKey(key)) {
                        map[key] = value
                    }
                }
            }
        }
        return map
    }

    private fun parseProcMemInfo(): Map<String, String> {
        val map = mutableMapOf<String, String>()
        runCatching {
            File("/proc/meminfo").readLines().forEach { line ->
                val idx = line.indexOf(':')
                if (idx > 0) {
                    val key = line.substring(0, idx).trim()
                    val raw = line.substring(idx + 1).trim().replace("kB", "").trim()
                    val kb = raw.toLongOrNull()
                    if (kb != null) {
                        map[key] = formatBytes(kb * 1024L)
                    }
                }
            }
        }
        return map
    }

    private fun readIntFile(path: String): Int? =
        runCatching { File(path).readText().trim().toIntOrNull() }.getOrNull()

    private fun readTextFile(path: String): String? =
        runCatching { File(path).readText().trim().takeIf { it.isNotEmpty() } }.getOrNull()

    fun formatBytes(bytes: Long): String {
        if (bytes <= 0L) return "0 B"
        val kb = 1024.0
        val mb = kb * 1024.0
        val gb = mb * 1024.0
        return when {
            bytes >= gb -> String.format(Locale.US, "%.2f GB", bytes / gb)
            bytes >= mb -> String.format(Locale.US, "%.1f MB", bytes / mb)
            bytes >= kb -> String.format(Locale.US, "%.0f KB", bytes / kb)
            else -> "$bytes B"
        }
    }
}
