package com.example.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.AppSettingsAlt
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.CellTower
import androidx.compose.material.icons.rounded.ClosedCaption
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DataUsage
import androidx.compose.material.icons.rounded.DeveloperMode
import androidx.compose.material.icons.rounded.Dialpad
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.InstallMobile
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Nfc
import androidx.compose.material.icons.rounded.NightlightRound
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsPaused
import androidx.compose.material.icons.rounded.Password
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Router
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SdStorage
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SettingsApplications
import androidx.compose.material.icons.rounded.SimCard
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.VpnKey
import androidx.compose.material.icons.rounded.Web
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiTethering
import com.example.model.ShortcutCategory
import com.example.model.ShortcutEntry
import com.example.model.ShortcutTarget

object ShortcutsCatalog {

    fun buildCatalog(context: Context): List<ShortcutEntry> {
        val raw = listOf(
            // 1. System & Developer
            ShortcutEntry(
                id = "dev_options",
                title = "开发者选项",
                subtitle = "USB 调试 · 动画缩放 · GPU 渲染分析 · 刷新率显示",
                actionHint = "ACTION_APPLICATION_DEVELOPMENT_SETTINGS",
                category = ShortcutCategory.SYSTEM_DEV,
                icon = Icons.Rounded.DeveloperMode,
                target = ShortcutTarget.ActionIntent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS, Settings.ACTION_SETTINGS),
                isFeatured = true
            ),
            ShortcutEntry(
                id = "about_phone",
                title = "关于手机 / 固件信息",
                subtitle = "版本号 · 内核 · IMEI · 安全补丁详情",
                actionHint = "ACTION_DEVICE_INFO_SETTINGS",
                category = ShortcutCategory.SYSTEM_DEV,
                icon = Icons.Rounded.PhoneAndroid,
                target = ShortcutTarget.ActionIntent(Settings.ACTION_DEVICE_INFO_SETTINGS, Settings.ACTION_SETTINGS),
                isFeatured = true
            ),
            ShortcutEntry(
                id = "main_settings",
                title = "Android 系统主设置",
                subtitle = "直达设备顶层系统设置面板",
                actionHint = "ACTION_SETTINGS",
                category = ShortcutCategory.SYSTEM_DEV,
                icon = Icons.Rounded.Settings,
                target = ShortcutTarget.ActionIntent(Settings.ACTION_SETTINGS)
            ),
            ShortcutEntry(
                id = "accessibility",
                title = "无障碍 / 辅助功能",
                subtitle = "屏幕阅读器 · 放大手势 · 色彩校正 · 开关控制",
                actionHint = "ACTION_ACCESSIBILITY_SETTINGS",
                category = ShortcutCategory.SYSTEM_DEV,
                icon = Icons.Rounded.AccessibilityNew,
                target = ShortcutTarget.ActionIntent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
            ),
            ShortcutEntry(
                id = "webview_impl",
                title = "WebView 内核切换",
                subtitle = "查看或切换系统 Android System WebView 实现",
                actionHint = "ACTION_WEBVIEW_SETTINGS",
                category = ShortcutCategory.SYSTEM_DEV,
                icon = Icons.Rounded.Web,
                target = ShortcutTarget.ActionIntent(Settings.ACTION_WEBVIEW_SETTINGS, Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS)
            ),
            ShortcutEntry(
                id = "locale",
                title = "系统语言与地区",
                subtitle = "多语言切换与首选区域格式",
                actionHint = "ACTION_LOCALE_SETTINGS",
                category = ShortcutCategory.SYSTEM_DEV,
                icon = Icons.Rounded.Language,
                target = ShortcutTarget.ActionIntent(Settings.ACTION_LOCALE_SETTINGS)
            ),
            ShortcutEntry(
                id = "input_method",
                title = "输入法与虚拟键盘",
                subtitle = "管理已安装输入法及键盘偏好",
                actionHint = "ACTION_INPUT_METHOD_SETTINGS",
                category = ShortcutCategory.SYSTEM_DEV,
                icon = Icons.Rounded.Keyboard,
                target = ShortcutTarget.ActionIntent(Settings.ACTION_INPUT_METHOD_SETTINGS)
            ),
            ShortcutEntry(
                id = "date_time",
                title = "日期、时间与时区",
                subtitle = "网络对时 · 24小时制 · 手动时区配置",
                actionHint = "ACTION_DATE_SETTINGS",
                category = ShortcutCategory.SYSTEM_DEV,
                icon = Icons.Rounded.Schedule,
                target = ShortcutTarget.ActionIntent(Settings.ACTION_DATE_SETTINGS)
            ),
            ShortcutEntry(
                id = "print_settings",
                title = "打印服务管理",
                subtitle = "无线打印插件与默认打印队列",
                actionHint = "ACTION_PRINT_SETTINGS",
                category = ShortcutCategory.SYSTEM_DEV,
                icon = Icons.Rounded.Print,
                target = ShortcutTarget.ActionIntent(Settings.ACTION_PRINT_SETTINGS)
            ),

            // 2. Network & Wireless
            ShortcutEntry(
                id = "wifi",
                title = "Wi-Fi 无线网络",
                subtitle = "扫描接入点 · 查看频段 · Wi-Fi 偏好设置",
                actionHint = "ACTION_WIFI_SETTINGS",
                category = ShortcutCategory.NETWORK,
                icon = Icons.Rounded.Wifi,
                target = ShortcutTarget.ActionIntent(Settings.ACTION_WIFI_SETTINGS),
                isFeatured = true
            ),
            ShortcutEntry(
                id = "internet_panel",
                title = "悬浮网络快捷面板",
                subtitle = "Android 10+ 原生底部弹出 Wi-Fi / 流量切换面板",
                actionHint = "Settings.Panel.ACTION_INTERNET_CONNECTIVITY",
                category = ShortcutCategory.NETWORK,
                icon = Icons.Rounded.Router,
                target = ShortcutTarget.ActionIntent(
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) Settings.Panel.ACTION_INTERNET_CONNECTIVITY else Settings.ACTION_WIFI_SETTINGS,
                    Settings.ACTION_WIFI_SETTINGS
                )
            ),
            ShortcutEntry(
                id = "wifi_ip",
                title = "Wi-Fi 高级 / IP 配置",
                subtitle = "休眠策略 · 静态 IP · 代理设置",
                actionHint = "ACTION_WIFI_IP_SETTINGS",
                category = ShortcutCategory.NETWORK,
                icon = Icons.Rounded.Tune,
                target = ShortcutTarget.ActionIntent(Settings.ACTION_WIFI_IP_SETTINGS, Settings.ACTION_WIFI_SETTINGS)
            ),
            ShortcutEntry(
                id = "bluetooth",
                title = "蓝牙配对与音频设备",
                subtitle = "管理已配对蓝牙耳机、穿戴设备与解码协议",
                actionHint = "ACTION_BLUETOOTH_SETTINGS",
                category = ShortcutCategory.NETWORK,
                icon = Icons.Rounded.Bluetooth,
                target = ShortcutTarget.ActionIntent(Settings.ACTION_BLUETOOTH_SETTINGS),
                isFeatured = true
            ),
            ShortcutEntry(
                id = "mobile_network",
                title = "移动网络与数据漫游",
                subtitle = "5G/4G 首选网络类型 · APN 接入点 · 漫游开关",
                actionHint = "ACTION_DATA_ROAMING_SETTINGS",
                category = ShortcutCategory.NETWORK,
                icon = Icons.Rounded.CellTower,
                target = ShortcutTarget.ActionIntent(Settings.ACTION_DATA_ROAMING_SETTINGS, Settings.ACTION_WIRELESS_SETTINGS)
            ),
            ShortcutEntry(
                id = "network_operator",
                title = "手动搜网 / 运营商选择",
                subtitle = "手动搜索周边蜂窝基站运营商",
                actionHint = "ACTION_NETWORK_OPERATOR_SETTINGS",
                category = ShortcutCategory.NETWORK,
                icon = Icons.Rounded.SimCard,
                target = ShortcutTarget.ActionIntent(Settings.ACTION_NETWORK_OPERATOR_SETTINGS, Settings.ACTION_WIRELESS_SETTINGS)
            ),
            ShortcutEntry(
                id = "wireless_more",
                title = "网络与互联网总览",
                subtitle = "私人 DNS · 飞行模式 · 热点与流量控制",
                actionHint = "ACTION_WIRELESS_SETTINGS",
                category = ShortcutCategory.NETWORK,
                icon = Icons.Rounded.DataUsage,
                target = ShortcutTarget.ActionIntent(Settings.ACTION_WIRELESS_SETTINGS)
            ),
            ShortcutEntry(
                id = "tether",
                title = "便携热点与网络共享",
                subtitle = "Wi-Fi 热点 · USB 共享 · 蓝牙网络共享",
                actionHint = "TetherSettings",
                category = ShortcutCategory.NETWORK,
                icon = Icons.Rounded.WifiTethering,
                target = ShortcutTarget.ComponentIntent("com.android.settings", "com.android.settings.TetherSettings", Settings.ACTION_WIRELESS_SETTINGS)
            ),
            ShortcutEntry(
                id = "airplane",
                title = "飞行模式控制",
                subtitle = "快速管理射频开关与无线电状态",
                actionHint = "ACTION_AIRPLANE_MODE_SETTINGS",
                category = ShortcutCategory.NETWORK,
                icon = Icons.Rounded.AirplanemodeActive,
                target = ShortcutTarget.ActionIntent(Settings.ACTION_AIRPLANE_MODE_SETTINGS)
            ),
            ShortcutEntry(
                id = "vpn",
                title = "VPN 虚拟专用网络",
                subtitle = "配置安全隧道与 Always-on VPN",
                actionHint = "ACTION_VPN_SETTINGS",
                category = ShortcutCategory.NETWORK,
                icon = Icons.Rounded.VpnKey,
                target = ShortcutTarget.ActionIntent(Settings.ACTION_VPN_SETTINGS)
            ),
            ShortcutEntry(
                id = "nfc",
                title = "NFC 近场通信设置",
                subtitle = "NFC 读写开关与触碰传输",
                actionHint = "ACTION_NFC_SETTINGS",
                category = ShortcutCategory.NETWORK,
                icon = Icons.Rounded.Nfc,
                target = ShortcutTarget.ActionIntent(Settings.ACTION_NFC_SETTINGS, Settings.ACTION_WIRELESS_SETTINGS)
            ),
            ShortcutEntry(
                id = "nfc_pay",
                title = "NFC 默认钱包 / 触碰付款",
                subtitle = "管理 HCE 模拟门禁与默认支付应用",
                actionHint = "ACTION_NFC_PAYMENT_SETTINGS",
                category = ShortcutCategory.NETWORK,
                icon = Icons.Rounded.Nfc,
                target = ShortcutTarget.ActionIntent(Settings.ACTION_NFC_PAYMENT_SETTINGS, Settings.ACTION_NFC_SETTINGS)
            ),
            ShortcutEntry(
                id = "cast",
                title = "无线投屏 / Cast",
                subtitle = "搜索周边 Miracast / Chromecast 显示设备",
                actionHint = "ACTION_CAST_SETTINGS",
                category = ShortcutCategory.NETWORK,
                icon = Icons.Rounded.Cast,
                target = ShortcutTarget.ActionIntent(Settings.ACTION_CAST_SETTINGS)
            ),

            // 3. Battery & Storage
            ShortcutEntry(
                id = "battery_usage",
                title = "电池耗电排行与详情",
                subtitle = "各应用耗电曲线 · 亮屏时间 · 系统耗电分析",
                actionHint = "ACTION_POWER_USAGE_SUMMARY",
                category = ShortcutCategory.POWER_STORAGE,
                icon = Icons.Rounded.BatteryChargingFull,
                target = ShortcutTarget.ActionIntent(Intent.ACTION_POWER_USAGE_SUMMARY, Settings.ACTION_SETTINGS),
                isFeatured = true
            ),
            ShortcutEntry(
                id = "battery_saver",
                title = "省电模式与调度策略",
                subtitle = "自动开启阈值 · 极致省电策略",
                actionHint = "ACTION_BATTERY_SAVER_SETTINGS",
                category = ShortcutCategory.POWER_STORAGE,
                icon = Icons.Rounded.BatterySaver,
                target = ShortcutTarget.ActionIntent(Settings.ACTION_BATTERY_SAVER_SETTINGS)
            ),
            ShortcutEntry(
                id = "battery_opt",
                title = "电池后台优化白名单",
                subtitle = "配置允许后台无限制运行的关键应用",
                actionHint = "ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS",
                category = ShortcutCategory.POWER_STORAGE,
                icon = Icons.Rounded.Memory,
                target = ShortcutTarget.ActionIntent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
            ),
            ShortcutEntry(
                id = "internal_storage",
                title = "内部存储空间分析",
                subtitle = "系统占用 · 应用缓存 · 图片视频清理",
                actionHint = "ACTION_INTERNAL_STORAGE_SETTINGS",
                category = ShortcutCategory.POWER_STORAGE,
                icon = Icons.Rounded.Storage,
                target = ShortcutTarget.ActionIntent(Settings.ACTION_INTERNAL_STORAGE_SETTINGS),
                isFeatured = true
            ),
            ShortcutEntry(
                id = "sd_storage",
                title = "外部存储 / SD 卡管理",
                subtitle = "挂载卸载 · 存储卡容量详情",
                actionHint = "ACTION_MEMORY_CARD_SETTINGS",
                category = ShortcutCategory.POWER_STORAGE,
                icon = Icons.Rounded.SdStorage,
                target = ShortcutTarget.ActionIntent(Settings.ACTION_MEMORY_CARD_SETTINGS, Settings.ACTION_INTERNAL_STORAGE_SETTINGS)
            ),

            // 4. Display & Audio
            ShortcutEntry(
                id = "display",
                title = "显示、亮度与刷新率",
                subtitle = "深色主题 · 色彩风格 · 屏幕刷新率 · 字体大小",
                actionHint = "ACTION_DISPLAY_SETTINGS",
                category = ShortcutCategory.DISPLAY_AUDIO,
                icon = Icons.Rounded.Brightness6,
                target = ShortcutTarget.ActionIntent(Settings.ACTION_DISPLAY_SETTINGS),
                isFeatured = true
            ),
            ShortcutEntry(
                id = "night_display",
                title = "夜间护眼 / 色温过滤",
                subtitle = "滤蓝光色温强度与定时护眼计划",
                actionHint = "ACTION_NIGHT_DISPLAY_SETTINGS",
                category = ShortcutCategory.DISPLAY_AUDIO,
                icon = Icons.Rounded.NightlightRound,
                target = ShortcutTarget.ActionIntent(
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) Settings.ACTION_NIGHT_DISPLAY_SETTINGS else Settings.ACTION_DISPLAY_SETTINGS,
                    Settings.ACTION_DISPLAY_SETTINGS
                )
            ),
            ShortcutEntry(
                id = "sound",
                title = "声音、振动与触感反馈",
                subtitle = "铃声 · 杜比全景声 · 线性马达触感强度",
                actionHint = "ACTION_SOUND_SETTINGS",
                category = ShortcutCategory.DISPLAY_AUDIO,
                icon = Icons.Rounded.VolumeUp,
                target = ShortcutTarget.ActionIntent(Settings.ACTION_SOUND_SETTINGS)
            ),
            ShortcutEntry(
                id = "volume_panel",
                title = "原生悬浮音量控制台",
                subtitle = "一键唤出系统多通道音量滑块面板",
                actionHint = "Settings.Panel.ACTION_VOLUME",
                category = ShortcutCategory.DISPLAY_AUDIO,
                icon = Icons.Rounded.Tune,
                target = ShortcutTarget.ActionIntent(
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) Settings.Panel.ACTION_VOLUME else Settings.ACTION_SOUND_SETTINGS,
                    Settings.ACTION_SOUND_SETTINGS
                )
            ),
            ShortcutEntry(
                id = "dnd_access",
                title = "勿扰模式权限管理",
                subtitle = "控制哪些应用可突破或切换勿扰状态",
                actionHint = "ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS",
                category = ShortcutCategory.DISPLAY_AUDIO,
                icon = Icons.Rounded.DoNotDisturbOn,
                target = ShortcutTarget.ActionIntent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)
            ),
            ShortcutEntry(
                id = "captioning",
                title = "系统实时字幕偏好",
                subtitle = "全局字幕字号、配色与语言引擎",
                actionHint = "ACTION_CAPTIONING_SETTINGS",
                category = ShortcutCategory.DISPLAY_AUDIO,
                icon = Icons.Rounded.ClosedCaption,
                target = ShortcutTarget.ActionIntent(Settings.ACTION_CAPTIONING_SETTINGS)
            ),
            ShortcutEntry(
                id = "dream",
                title = "息屏屏保 / 充电画框",
                subtitle = "配置充电或底座模式下的屏幕保护程序",
                actionHint = "ACTION_DREAM_SETTINGS",
                category = ShortcutCategory.DISPLAY_AUDIO,
                icon = Icons.Rounded.AutoFixHigh,
                target = ShortcutTarget.ActionIntent(Settings.ACTION_DREAM_SETTINGS, Settings.ACTION_DISPLAY_SETTINGS)
            ),

            // 5. Apps & Permissions
            ShortcutEntry(
                id = "all_apps",
                title = "全部应用管理列表",
                subtitle = "卸载 · 强行停止 · 清理缓存 · 权限审查",
                actionHint = "ACTION_MANAGE_ALL_APPLICATIONS_SETTINGS",
                category = ShortcutCategory.APPS_PERMS,
                icon = Icons.Rounded.Apps,
                target = ShortcutTarget.ActionIntent(Settings.ACTION_MANAGE_ALL_APPLICATIONS_SETTINGS, Settings.ACTION_APPLICATION_SETTINGS),
                isFeatured = true
            ),
            ShortcutEntry(
                id = "self_app_info",
                title = "本应用系统详情页",
                subtitle = "查看极客探针的权限、存储占用与电池策略",
                actionHint = "ACTION_APPLICATION_DETAILS_SETTINGS",
                category = ShortcutCategory.APPS_PERMS,
                icon = Icons.Rounded.Info,
                target = ShortcutTarget.ActionIntent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, usePackageUri = true)
            ),
            ShortcutEntry(
                id = "default_apps",
                title = "默认应用分配",
                subtitle = "默认桌面 Launcher · 浏览器 · 拨号 · 短信",
                actionHint = "ACTION_MANAGE_DEFAULT_APPS_SETTINGS",
                category = ShortcutCategory.APPS_PERMS,
                icon = Icons.Rounded.AppSettingsAlt,
                target = ShortcutTarget.ActionIntent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS, Settings.ACTION_APPLICATION_SETTINGS)
            ),
            ShortcutEntry(
                id = "overlay_perm",
                title = "悬浮窗权限总管",
                subtitle = "管理允许显示在其他应用上层的软件",
                actionHint = "ACTION_MANAGE_OVERLAY_PERMISSION",
                category = ShortcutCategory.APPS_PERMS,
                icon = Icons.Rounded.Layers,
                target = ShortcutTarget.ActionIntent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION)
            ),
            ShortcutEntry(
                id = "write_settings",
                title = "修改系统设置权限",
                subtitle = "审查可修改系统亮度、音量等参数的应用",
                actionHint = "ACTION_MANAGE_WRITE_SETTINGS",
                category = ShortcutCategory.APPS_PERMS,
                icon = Icons.Rounded.SettingsApplications,
                target = ShortcutTarget.ActionIntent(Settings.ACTION_MANAGE_WRITE_SETTINGS)
            ),
            ShortcutEntry(
                id = "unknown_sources",
                title = "安装未知来源应用",
                subtitle = "控制各应用侧载安装 APK 的许可",
                actionHint = "ACTION_MANAGE_UNKNOWN_APP_SOURCES",
                category = ShortcutCategory.APPS_PERMS,
                icon = Icons.Rounded.InstallMobile,
                target = ShortcutTarget.ActionIntent(
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES else Settings.ACTION_SECURITY_SETTINGS,
                    Settings.ACTION_SECURITY_SETTINGS
                )
            ),
            ShortcutEntry(
                id = "usage_access",
                title = "使用情况访问权限",
                subtitle = "查看拥有应用时长统计权限的工具",
                actionHint = "ACTION_USAGE_ACCESS_SETTINGS",
                category = ShortcutCategory.APPS_PERMS,
                icon = Icons.Rounded.DataUsage,
                target = ShortcutTarget.ActionIntent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
            ),
            ShortcutEntry(
                id = "notif_listener",
                title = "通知使用权 (监听)",
                subtitle = "管理可读取系统通知栏内容的应用",
                actionHint = "ACTION_NOTIFICATION_LISTENER_SETTINGS",
                category = ShortcutCategory.APPS_PERMS,
                icon = Icons.Rounded.NotificationsPaused,
                target = ShortcutTarget.ActionIntent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
            ),
            ShortcutEntry(
                id = "app_notifs",
                title = "本应用通知渠道设置",
                subtitle = "精细控制通知推送与提示音",
                actionHint = "ACTION_APP_NOTIFICATION_SETTINGS",
                category = ShortcutCategory.APPS_PERMS,
                icon = Icons.Rounded.NotificationsActive,
                target = ShortcutTarget.ActionIntent(
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) Settings.ACTION_APP_NOTIFICATION_SETTINGS else Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    fallbackAction = Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    extraAppPackageKey = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) Settings.EXTRA_APP_PACKAGE else null,
                    usePackageUri = Build.VERSION.SDK_INT < Build.VERSION_CODES.O
                )
            ),
            ShortcutEntry(
                id = "all_files_access",
                title = "所有文件访问管理",
                subtitle = "Android 11+ 全盘文件读写权限审查面板",
                actionHint = "ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION",
                category = ShortcutCategory.APPS_PERMS,
                icon = Icons.Rounded.FolderOpen,
                target = ShortcutTarget.ActionIntent(
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION else Settings.ACTION_INTERNAL_STORAGE_SETTINGS,
                    Settings.ACTION_INTERNAL_STORAGE_SETTINGS
                )
            ),

            // 6. Security, Privacy & Location
            ShortcutEntry(
                id = "security",
                title = "安全与设备加密",
                subtitle = "锁屏方式 · 查找我的设备 · Google Play 保护",
                actionHint = "ACTION_SECURITY_SETTINGS",
                category = ShortcutCategory.SECURITY,
                icon = Icons.Rounded.Security,
                target = ShortcutTarget.ActionIntent(Settings.ACTION_SECURITY_SETTINGS)
            ),
            ShortcutEntry(
                id = "biometric",
                title = "生物识别 / 指纹人脸录入",
                subtitle = "添加或管理指纹、面部解锁凭据",
                actionHint = "ACTION_BIOMETRIC_ENROLL",
                category = ShortcutCategory.SECURITY,
                icon = Icons.Rounded.Fingerprint,
                target = ShortcutTarget.ActionIntent(
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) Settings.ACTION_BIOMETRIC_ENROLL else Settings.ACTION_SECURITY_SETTINGS,
                    Settings.ACTION_SECURITY_SETTINGS
                )
            ),
            ShortcutEntry(
                id = "privacy",
                title = "隐私保护面板",
                subtitle = "权限使用记录 · 剪贴板访问 · 广告 ID 重置",
                actionHint = "ACTION_PRIVACY_SETTINGS",
                category = ShortcutCategory.SECURITY,
                icon = Icons.Rounded.PrivacyTip,
                target = ShortcutTarget.ActionIntent(Settings.ACTION_PRIVACY_SETTINGS)
            ),
            ShortcutEntry(
                id = "location",
                title = "位置信息与 GPS 定位",
                subtitle = "高精度定位 · Wi-Fi / 蓝牙扫描 · 紧急位置服务",
                actionHint = "ACTION_LOCATION_SOURCE_SETTINGS",
                category = ShortcutCategory.SECURITY,
                icon = Icons.Rounded.GpsFixed,
                target = ShortcutTarget.ActionIntent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
            ),
            ShortcutEntry(
                id = "sync_accounts",
                title = "账号与自动同步",
                subtitle = "管理设备登录的所有系统账号及同步周期",
                actionHint = "ACTION_SYNC_SETTINGS",
                category = ShortcutCategory.SECURITY,
                icon = Icons.Rounded.AccountCircle,
                target = ShortcutTarget.ActionIntent(Settings.ACTION_SYNC_SETTINGS)
            ),
            ShortcutEntry(
                id = "autofill",
                title = "密码与自动填充服务",
                subtitle = "选择系统级密码管理器与密钥库",
                actionHint = "ACTION_REQUEST_SET_AUTOFILL_SERVICE",
                category = ShortcutCategory.SECURITY,
                icon = Icons.Rounded.Password,
                target = ShortcutTarget.ActionIntent(
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) Settings.ACTION_REQUEST_SET_AUTOFILL_SERVICE else Settings.ACTION_SECURITY_SETTINGS,
                    Settings.ACTION_SECURITY_SETTINGS,
                    usePackageUri = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                )
            ),

            // 7. Engineering Dialer Codes (Zero-permission ACTION_DIAL)
            ShortcutEntry(
                id = "code_4636",
                title = "射频与网络工程测试菜单",
                subtitle = "拨号盘输入 *#*#4636#*#* 查看手机基站信号 / Wi-Fi 统计",
                actionHint = "*#*#4636#*#*",
                category = ShortcutCategory.ENGINEERING,
                icon = Icons.Rounded.BugReport,
                target = ShortcutTarget.DialerCode("*#*#4636#*#*")
            ),
            ShortcutEntry(
                id = "code_imei",
                title = "查询 IMEI / MEID / 序列号",
                subtitle = "拨号盘输入 *#06# 快速调出国际移动设备识别码",
                actionHint = "*#06#",
                category = ShortcutCategory.ENGINEERING,
                icon = Icons.Rounded.Dialpad,
                target = ShortcutTarget.DialerCode("*#06#")
            ),
            ShortcutEntry(
                id = "code_fcm",
                title = "FCM 推送通道诊断",
                subtitle = "拨号盘输入 *#*#426#*#* 查看 Google Firebase 推送心跳",
                actionHint = "*#*#426#*#*",
                category = ShortcutCategory.ENGINEERING,
                icon = Icons.Rounded.Code,
                target = ShortcutTarget.DialerCode("*#*#426#*#*")
            ),
            ShortcutEntry(
                id = "code_calendar",
                title = "日历存储与事件诊断",
                subtitle = "拨号盘输入 *#*#225#*#* 查看系统日历同步状态",
                actionHint = "*#*#225#*#*",
                category = ShortcutCategory.ENGINEERING,
                icon = Icons.Rounded.Code,
                target = ShortcutTarget.DialerCode("*#*#225#*#*")
            )
        )

        val pm = context.packageManager
        return raw.map { entry ->
            val intent = buildPrimaryIntent(context, entry.target)
            val available = runCatching { intent.resolveActivity(pm) != null }.getOrDefault(true)
            entry.copy(isAvailable = available)
        }
    }

    fun launchShortcut(context: Context, entry: ShortcutEntry): Result<String> {
        return when (val target = entry.target) {
            is ShortcutTarget.DialerCode -> {
                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${Uri.encode(target.code)}")).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                runCatching {
                    context.startActivity(intent)
                    "已填充 ${target.code} 至拨号盘"
                }
            }
            is ShortcutTarget.ComponentIntent -> {
                val primary = Intent().apply {
                    component = ComponentName(target.packageName, target.className)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                val res = runCatching { context.startActivity(primary) }
                if (res.isSuccess) {
                    Result.success("已跳转：${entry.title}")
                } else {
                    runCatching {
                        val fb = Intent(target.fallbackAction).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        context.startActivity(fb)
                        "已通过兼容入口打开：${entry.title}"
                    }
                }
            }
            is ShortcutTarget.ActionIntent -> {
                val primary = buildPrimaryIntent(context, target)
                val res = runCatching { context.startActivity(primary) }
                if (res.isSuccess) {
                    Result.success("已跳转：${entry.title}")
                } else if (target.fallbackAction != null) {
                    runCatching {
                        val fb = Intent(target.fallbackAction).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            if (target.fallbackAction == Settings.ACTION_APPLICATION_DETAILS_SETTINGS) {
                                data = Uri.fromParts("package", context.packageName, null)
                            }
                        }
                        context.startActivity(fb)
                        "已通过兼容入口打开：${entry.title}"
                    }
                } else {
                    Result.failure(res.exceptionOrNull() ?: IllegalStateException("Unsupported"))
                }
            }
        }
    }

    private fun buildPrimaryIntent(context: Context, target: ShortcutTarget): Intent {
        return when (target) {
            is ShortcutTarget.DialerCode ->
                Intent(Intent.ACTION_DIAL, Uri.parse("tel:${Uri.encode(target.code)}")).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            is ShortcutTarget.ComponentIntent ->
                Intent().apply {
                    component = ComponentName(target.packageName, target.className)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            is ShortcutTarget.ActionIntent ->
                Intent(target.action).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    if (target.usePackageUri) {
                        data = Uri.fromParts("package", context.packageName, null)
                    }
                    if (!target.extraAppPackageKey.isNullOrBlank()) {
                        putExtra(target.extraAppPackageKey, context.packageName)
                    }
                }
        }
    }
}
