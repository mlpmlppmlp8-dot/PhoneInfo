package com.example.data

import android.app.KeyguardManager
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorManager
import android.hardware.camera2.CameraManager
import android.media.MediaDrm
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.nfc.NfcAdapter
import android.os.Build
import android.os.SystemClock
import android.telephony.TelephonyManager
import android.view.WindowManager
import com.example.model.AccentTone
import com.example.model.DeviceIdentityBanner
import com.example.model.SensorDescriptor
import com.example.model.SpecItem
import com.example.model.SpecSection
import java.io.File
import java.net.Inet4Address
import java.net.NetworkInterface
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID
import kotlin.math.roundToInt

object SystemCollector {

    private val WIDEVINE_UUID = UUID(-0x121074568629b532L, -0x5c37d8232ae2de13L)

    @Suppress("DEPRECATION")
    fun collectDeviceIdentity(context: Context): DeviceIdentityBanner {
        val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val (w, h, hz) = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val b = wm.maximumWindowMetrics.bounds
            val r = runCatching { context.display?.refreshRate }.getOrNull() ?: 60f
            Triple(b.width(), b.height(), r.roundToInt())
        } else {
            val d = wm.defaultDisplay
            val p = android.graphics.Point()
            d.getRealSize(p)
            Triple(p.x, p.y, d.refreshRate.roundToInt())
        }

        val socLabel = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            listOf(Build.SOC_MANUFACTURER, Build.SOC_MODEL)
                .filter { it.isNotBlank() && it != Build.UNKNOWN }
                .joinToString(" ")
                .ifBlank { Build.HARDWARE }
        } else {
            Build.HARDWARE
        }

        val brand = Build.BRAND.replaceFirstChar { it.titlecase(Locale.US) }
        val model = Build.MODEL
        val marketingName = if (model.startsWith(brand, ignoreCase = true)) model else "$brand $model"

        val sm = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val cm = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
        val sensorCount = sm.getSensorList(Sensor.TYPE_ALL).size
        val featureCount = context.packageManager.systemAvailableFeatures.count { it.name != null }
        val camCount = runCatching { cm?.cameraIdList?.size ?: 0 }.getOrDefault(0)

        return DeviceIdentityBanner(
            marketingName = marketingName,
            brand = brand,
            model = model,
            socLabel = socLabel,
            androidVersion = "Android ${Build.VERSION.RELEASE}",
            apiLevel = Build.VERSION.SDK_INT,
            securityPatch = Build.VERSION.SECURITY_PATCH,
            abiSummary = Build.SUPPORTED_ABIS.firstOrNull() ?: "unknown",
            resolutionSummary = "${w}×${h}",
            refreshRateHz = hz,
            sensorCount = sensorCount,
            featureCount = featureCount,
            cameraCount = camCount
        )
    }

    fun collectActiveNetworkSummary(context: Context): String {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val net = cm.activeNetwork ?: return "离线 / 无活动网络"
        val caps = cm.getNetworkCapabilities(net) ?: return "网络状态未知"
        val transport = when {
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "蜂窝移动数据"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "有线以太网"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> "VPN 隧道"
            else -> "已连接"
        }
        val downMbps = caps.linkDownstreamBandwidthKbps / 1000
        return if (downMbps > 0) "$transport · ${downMbps} Mbps" else transport
    }

    fun formatUptime(): String {
        val totalSec = SystemClock.elapsedRealtime() / 1000L
        val days = totalSec / 86400
        val hours = (totalSec % 86400) / 3600
        val mins = (totalSec % 3600) / 60
        val secs = totalSec % 60
        return if (days > 0) {
            String.format(Locale.US, "%dd %02d:%02d:%02d", days, hours, mins, secs)
        } else {
            String.format(Locale.US, "%02d:%02d:%02d", hours, mins, secs)
        }
    }

    fun collectAllSystemSections(context: Context): List<SpecSection> {
        return listOf(
            buildOsFirmwareSection(),
            buildNetworkWirelessSection(context),
            buildDrmSecuritySection(context)
        )
    }

    private fun buildOsFirmwareSection(): SpecSection {
        val kernelVer = System.getProperty("os.version") ?: "未知"
        val procVersion = runCatching { File("/proc/version").readText().trim() }.getOrNull()
        val vmName = System.getProperty("java.vm.name") ?: "ART"
        val vmVer = System.getProperty("java.vm.version") ?: ""
        val buildDate = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date(Build.TIME))
        val treble = readSystemProperty("ro.treble.enabled")
        val abUpdate = readSystemProperty("ro.build.ab_update")
        val dynamicPartitions = readSystemProperty("ro.boot.dynamic_partitions")
        val rootDetected = detectRootBinaries()

        val items = listOf(
            SpecItem("Android 系统版本", "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})", badge = "API ${Build.VERSION.SDK_INT}", accent = AccentTone.CYAN),
            SpecItem("安全补丁级别", Build.VERSION.SECURITY_PATCH, accent = AccentTone.EMERALD),
            SpecItem("品牌 / 制造商", "${Build.BRAND} / ${Build.MANUFACTURER}"),
            SpecItem("型号 / 设备代号", "${Build.MODEL} (${Build.DEVICE})"),
            SpecItem("产品代号 (Product)", Build.PRODUCT),
            SpecItem("固件版本号 (Display)", Build.DISPLAY),
            SpecItem("构建 ID / 类型", "${Build.ID} · ${Build.TYPE} (${Build.TAGS})"),
            SpecItem("编译时间", buildDate, detail = "Host: ${Build.HOST}"),
            SpecItem("Bootloader 引导版本", Build.BOOTLOADER.ifBlank { "未知" }),
            SpecItem("基带版本 (Radio)", Build.getRadioVersion()?.ifBlank { "无蜂窝基带" } ?: "无蜂窝基带"),
            SpecItem("系统指纹 (Fingerprint)", Build.FINGERPRINT),
            SpecItem("Linux 内核版本", kernelVer, detail = procVersion?.take(120)),
            SpecItem("Java 虚拟机运行时", "$vmName $vmVer"),
            SpecItem("Project Treble / 无缝更新", "Treble: ${formatPropBool(treble)} · A/B 分区: ${formatPropBool(abUpdate)}", detail = "动态分区: ${formatPropBool(dynamicPartitions)}"),
            SpecItem("Root / Su 环境检测", if (rootDetected) "检测到 su / 常见 Root 特征" else "未检测到 Root (原生安全)", badge = if (rootDetected) "ROOTED" else "CLEAN", accent = if (rootDetected) AccentTone.AMBER else AccentTone.EMERALD),
            SpecItem("系统语言与时区", "${Locale.getDefault().toLanguageTag()} · ${TimeZone.getDefault().id}"),
            SpecItem("本次开机运行时长", formatUptime())
        )

        return SpecSection(
            id = "os_firmware",
            categoryId = "os",
            title = "操作系统与内核固件",
            subtitle = "Android ${Build.VERSION.RELEASE} · Kernel $kernelVer",
            accent = AccentTone.CYAN,
            items = items
        )
    }

    private fun buildNetworkWirelessSection(context: Context): SpecSection {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val pm = context.packageManager
        val activeNet = cm.activeNetwork
        val caps = activeNet?.let { cm.getNetworkCapabilities(it) }
        val linkProps = activeNet?.let { cm.getLinkProperties(it) }

        val transports = buildList {
            if (caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true) add("Wi-Fi")
            if (caps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true) add("蜂窝网络")
            if (caps?.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) == true) add("以太网")
            if (caps?.hasTransport(NetworkCapabilities.TRANSPORT_VPN) == true) add("VPN")
            if (caps?.hasTransport(NetworkCapabilities.TRANSPORT_BLUETOOTH) == true) add("蓝牙共享")
        }.joinToString(" + ").ifBlank { "无活动连接" }

        val downKbps = caps?.linkDownstreamBandwidthKbps ?: 0
        val upKbps = caps?.linkUpstreamBandwidthKbps ?: 0
        val validated = caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true
        val metered = cm.isActiveNetworkMetered

        val dnsServers = linkProps?.dnsServers?.mapNotNull { it.hostAddress }?.joinToString(", ") ?: "无"
        val ifaceName = linkProps?.interfaceName ?: "未知"

        val localIps = collectNetworkInterfaces()

        val tm = context.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
        val operatorName = tm?.networkOperatorName?.ifBlank { "无运营商信号" } ?: "无蜂窝模块"
        val countryIso = tm?.networkCountryIso?.uppercase(Locale.US)?.ifBlank { "--" } ?: "--"
        val simState = when (tm?.simState) {
            TelephonyManager.SIM_STATE_READY -> "SIM 已就绪"
            TelephonyManager.SIM_STATE_ABSENT -> "未插入 SIM 卡"
            TelephonyManager.SIM_STATE_PIN_REQUIRED -> "需要 PIN 解锁"
            TelephonyManager.SIM_STATE_PUK_REQUIRED -> "需要 PUK 解锁"
            else -> "未知/模拟器"
        }

        val btManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        val btSupported = pm.hasSystemFeature(PackageManager.FEATURE_BLUETOOTH)
        val bleSupported = pm.hasSystemFeature(PackageManager.FEATURE_BLUETOOTH_LE)
        val btStatus = when {
            !btSupported -> "不支持"
            btManager?.adapter != null -> if (bleSupported) "支持经典蓝牙 + BLE 低功耗" else "支持蓝牙"
            else -> "已内置蓝牙特性"
        }

        val nfcAdapter = NfcAdapter.getDefaultAdapter(context)
        val nfcStatus = when {
            nfcAdapter == null -> "无 NFC 硬件"
            nfcAdapter.isEnabled -> "已开启 (支持 NFC)"
            else -> "支持 NFC (当前已关闭)"
        }

        val wifiFeatures = buildList {
            if (pm.hasSystemFeature(PackageManager.FEATURE_WIFI)) add("Wi-Fi")
            if (pm.hasSystemFeature(PackageManager.FEATURE_WIFI_DIRECT)) add("Wi-Fi Direct")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && pm.hasSystemFeature(PackageManager.FEATURE_WIFI_AWARE)) add("Wi-Fi Aware")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && pm.hasSystemFeature(PackageManager.FEATURE_WIFI_RTT)) add("Wi-Fi RTT 测距")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && pm.hasSystemFeature("android.hardware.uwb")) add("UWB 超宽带")
        }.joinToString(" · ").ifBlank { "基础 Wi-Fi" }

        val items = mutableListOf(
            SpecItem("活动网络通道", transports, badge = if (validated) "ONLINE" else "OFFLINE", accent = if (validated) AccentTone.EMERALD else AccentTone.AMBER),
            SpecItem("接口名称 / 计费属性", "$ifaceName · ${if (metered) "按流量计费" else "不限流量"}"),
            SpecItem("链路评估带宽", if (downKbps > 0) "下行 ${downKbps / 1000} Mbps / 上行 ${upKbps / 1000} Mbps" else "暂无链路带宽估值"),
            SpecItem("当前 DNS 服务器", dnsServers),
            SpecItem("蜂窝运营商 / 区域", "$operatorName ($countryIso)", detail = "SIM 状态: $simState"),
            SpecItem("蓝牙与低功耗 (BLE)", btStatus),
            SpecItem("NFC 近场通信", nfcStatus, badge = if (nfcAdapter != null) "NFC" else null),
            SpecItem("无线增强协议", wifiFeatures)
        )

        localIps.take(6).forEach { (iface, ip, mtu) ->
            items += SpecItem("网卡 $iface", ip, detail = "MTU: $mtu")
        }

        return SpecSection(
            id = "network_wireless",
            categoryId = "network",
            title = "网络连接与无线射频",
            subtitle = "$transports · DNS $dnsServers",
            accent = AccentTone.EMERALD,
            items = items
        )
    }

    private fun buildDrmSecuritySection(context: Context): SpecSection {
        val pm = context.packageManager
        val km = context.getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager

        val widevineInfo = queryWidevineDrm()
        val hasStrongBox = Build.VERSION.SDK_INT >= Build.VERSION_CODES.P &&
            pm.hasSystemFeature(PackageManager.FEATURE_STRONGBOX_KEYSTORE)
        val hasFingerprint = pm.hasSystemFeature(PackageManager.FEATURE_FINGERPRINT)
        val hasFace = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
            pm.hasSystemFeature(PackageManager.FEATURE_FACE)

        val items = mutableListOf(
            SpecItem("Widevine DRM 安全等级", widevineInfo["securityLevel"] ?: "不支持", badge = widevineInfo["securityLevel"]?.takeIf { it.startsWith("L") }, accent = if (widevineInfo["securityLevel"] == "L1") AccentTone.EMERALD else AccentTone.AMBER),
            SpecItem("Widevine 版本 / 厂商", "${widevineInfo["version"] ?: "--"} · ${widevineInfo["vendor"] ?: "--"}"),
            SpecItem("HDCP 版权保护级别", "${widevineInfo["hdcpLevel"] ?: "--"} (最高: ${widevineInfo["maxHdcpLevel"] ?: "--"})"),
            SpecItem("Widevine System ID", widevineInfo["systemId"] ?: "--"),
            SpecItem("设备锁屏加密保护", if (km.isDeviceSecure) "已设置安全锁屏" else "未设置锁屏密码", accent = if (km.isDeviceSecure) AccentTone.EMERALD else AccentTone.AMBER),
            SpecItem("StrongBox 独立安全芯片", if (hasStrongBox) "支持硬件级 StrongBox" else "标准 TEE Keystore", badge = if (hasStrongBox) "STRONGBOX" else null),
            SpecItem("生物识别硬件模块", buildList {
                if (hasFingerprint) add("指纹识别")
                if (hasFace) add("人脸识别")
            }.joinToString(" · ").ifBlank { "未声明生物识别硬件" }),
            SpecItem("SELinux 状态", readSystemProperty("ro.boot.selinux").ifBlank { "Enforcing (默认强制)" })
        )

        return SpecSection(
            id = "drm_security",
            categoryId = "drm",
            title = "DRM 版权与安全加密",
            subtitle = "Widevine ${widevineInfo["securityLevel"] ?: "N/A"} · ${if (hasStrongBox) "StrongBox" else "TEE"}",
            accent = AccentTone.VIOLET,
            items = items
        )
    }

    fun collectSystemFeatures(context: Context): List<SpecItem> {
        return context.packageManager.systemAvailableFeatures
            .mapNotNull { info ->
                val name = info.name ?: return@mapNotNull null
                val shortCategory = when {
                    name.contains("camera", true) -> "CAMERA"
                    name.contains("sensor", true) -> "SENSOR"
                    name.contains("vulkan", true) || name.contains("opengles", true) -> "GPU"
                    name.contains("wifi", true) || name.contains("bluetooth", true) || name.contains("nfc", true) -> "RF"
                    name.contains("audio", true) -> "AUDIO"
                    name.contains("security", true) || name.contains("keystore", true) || name.contains("biometric", true) || name.contains("fingerprint", true) -> "SEC"
                    else -> "SYS"
                }
                val verStr = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && info.version > 0) "v${info.version}" else "已支持"
                SpecItem(
                    label = name.removePrefix("android.hardware.").removePrefix("android.software."),
                    value = verStr,
                    detail = name,
                    badge = shortCategory
                )
            }
            .sortedBy { it.label }
    }

    fun collectAllSensors(context: Context): List<SensorDescriptor> {
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        return sm.getSensorList(Sensor.TYPE_ALL).mapIndexed { index, s ->
            val (typeName, unit, accent) = sensorMetadata(s.type)
            SensorDescriptor(
                id = "${s.type}_${s.name}_$index",
                type = s.type,
                typeName = typeName,
                name = s.name,
                vendor = s.vendor,
                version = s.version,
                powerMa = s.power,
                maxRange = s.maximumRange,
                resolution = s.resolution,
                minDelayUs = s.minDelay,
                isWakeUp = s.isWakeUpSensor,
                unit = unit,
                accent = accent
            )
        }
    }

    private fun sensorMetadata(type: Int): Triple<String, String, AccentTone> = when (type) {
        Sensor.TYPE_ACCELEROMETER -> Triple("加速度计", "m/s²", AccentTone.CYAN)
        Sensor.TYPE_GYROSCOPE -> Triple("陀螺仪", "rad/s", AccentTone.VIOLET)
        Sensor.TYPE_MAGNETIC_FIELD -> Triple("磁力计 / 罗盘", "µT", AccentTone.EMERALD)
        Sensor.TYPE_LIGHT -> Triple("环境光线", "lx", AccentTone.AMBER)
        Sensor.TYPE_PROXIMITY -> Triple("距离感应", "cm", AccentTone.MAGENTA)
        Sensor.TYPE_PRESSURE -> Triple("气压计", "hPa", AccentTone.CYAN)
        Sensor.TYPE_GRAVITY -> Triple("重力感应", "m/s²", AccentTone.CYAN)
        Sensor.TYPE_LINEAR_ACCELERATION -> Triple("线性加速度", "m/s²", AccentTone.CYAN)
        Sensor.TYPE_ROTATION_VECTOR -> Triple("旋转矢量", "vec", AccentTone.VIOLET)
        Sensor.TYPE_GAME_ROTATION_VECTOR -> Triple("游戏旋转矢量", "vec", AccentTone.VIOLET)
        Sensor.TYPE_STEP_COUNTER -> Triple("计步器", "steps", AccentTone.EMERALD)
        Sensor.TYPE_STEP_DETECTOR -> Triple("步行检测", "event", AccentTone.EMERALD)
        Sensor.TYPE_AMBIENT_TEMPERATURE -> Triple("环境温度", "°C", AccentTone.AMBER)
        Sensor.TYPE_RELATIVE_HUMIDITY -> Triple("相对湿度", "%", AccentTone.CYAN)
        Sensor.TYPE_HEART_RATE -> Triple("心率传感", "bpm", AccentTone.CRIMSON)
        else -> Triple("系统传感器 (#$type)", "val", AccentTone.CYAN)
    }

    private fun queryWidevineDrm(): Map<String, String> {
        val result = mutableMapOf<String, String>()
        runCatching {
            val drm = MediaDrm(WIDEVINE_UUID)
            try {
                listOf("vendor", "version", "securityLevel", "systemId", "hdcpLevel", "maxHdcpLevel").forEach { key ->
                    runCatching { drm.getPropertyString(key) }.getOrNull()?.let { value ->
                        if (value.isNotBlank()) result[key] = value
                    }
                }
            } finally {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    drm.close()
                } else {
                    @Suppress("DEPRECATION")
                    drm.release()
                }
            }
        }
        return result
    }

    private fun collectNetworkInterfaces(): List<Triple<String, String, Int>> {
        val list = mutableListOf<Triple<String, String, Int>>()
        runCatching {
            val ifaces = NetworkInterface.getNetworkInterfaces() ?: return emptyList()
            while (ifaces.hasMoreElements()) {
                val ni = ifaces.nextElement()
                if (!ni.isUp || ni.isLoopback) continue
                val addrs = ni.inetAddresses
                var ipv4: String? = null
                var ipv6: String? = null
                while (addrs.hasMoreElements()) {
                    val addr = addrs.nextElement()
                    if (!addr.isLoopbackAddress) {
                        val host = addr.hostAddress?.substringBefore('%') ?: continue
                        if (addr is Inet4Address) ipv4 = host else if (ipv6 == null) ipv6 = host
                    }
                }
                val ipSummary = listOfNotNull(ipv4, ipv6).joinToString(" / ")
                if (ipSummary.isNotBlank()) {
                    list += Triple(ni.name, ipSummary, ni.mtu)
                }
            }
        }
        return list
    }

    private fun readSystemProperty(key: String): String {
        return runCatching {
            val clazz = Class.forName("android.os.SystemProperties")
            val method = clazz.getMethod("get", String::class.java, String::class.java)
            (method.invoke(null, key, "") as? String).orEmpty()
        }.getOrDefault("")
    }

    private fun formatPropBool(value: String): String = when (value.lowercase(Locale.US)) {
        "true", "1" -> "支持"
        "false", "0" -> "不支持"
        else -> "未公开"
    }

    private fun detectRootBinaries(): Boolean {
        val paths = listOf(
            "/system/app/Superuser.apk",
            "/sbin/su",
            "/system/bin/su",
            "/system/xbin/su",
            "/data/local/xbin/su",
            "/data/local/bin/su",
            "/su/bin/su"
        )
        return paths.any { runCatching { File(it).exists() }.getOrDefault(false) } ||
            (Build.TAGS?.contains("test-keys") == true)
    }
}
