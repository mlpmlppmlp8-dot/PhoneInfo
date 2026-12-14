package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.DeveloperBoard
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.HardwareCollector
import com.example.model.AppTab
import com.example.model.DeviceProbeUiState
import com.example.model.ShortcutEntry
import com.example.ui.components.CircularTelemetryGauge
import com.example.ui.components.GlassTelemetryCard
import com.example.ui.components.LiveSparklineChart
import com.example.ui.components.PulsingLiveDot
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.toColor
import com.example.ui.theme.LocalTelemetryColors
import com.example.ui.theme.MonoTypography
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun DashboardScreen(
    state: DeviceProbeUiState,
    onNavigateTab: (AppTab) -> Unit,
    onLaunchShortcut: (ShortcutEntry) -> Unit,
    onOpenHardwareLab: () -> Unit,
    onExportReport: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalTelemetryColors.current
    val featuredShortcuts = state.shortcuts.filter { it.isFeatured }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("dashboard_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Bespoke Hero Telemetry Card with Generated Processor Art
        item(key = "hero_banner") {
            HeroDeviceBanner(
                state = state,
                onExportReport = onExportReport
            )
        }

        // 2. Three Live Animated Circular Telemetry Gauges (RAM / Storage / Battery)
        item(key = "live_gauges") {
            GlassTelemetryCard(
                accentColor = colors.cyan,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PulsingLiveDot(color = colors.emerald)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "核心负载仪表盘",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary
                        )
                    }
                    Text(
                        text = "UP ${state.live.uptimeFormatted}",
                        style = MonoTypography.CodeTag,
                        color = colors.cyan
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    val ramPct = (state.live.ram.usedPercent * 100).roundToInt()
                    CircularTelemetryGauge(
                        progress = state.live.ram.usedPercent,
                        primaryValue = "$ramPct%",
                        label = "RAM",
                        sublabel = "${HardwareCollector.formatBytes(state.live.ram.usedBytes)} / ${HardwareCollector.formatBytes(state.live.ram.totalBytes)}",
                        accentColor = colors.cyan,
                        modifier = Modifier.weight(1f)
                    )

                    val storPct = (state.live.storage.usedPercent * 100).roundToInt()
                    CircularTelemetryGauge(
                        progress = state.live.storage.usedPercent,
                        primaryValue = "$storPct%",
                        label = "存储",
                        sublabel = "可用 ${HardwareCollector.formatBytes(state.live.storage.internalAvailBytes)}",
                        accentColor = colors.emerald,
                        modifier = Modifier.weight(1f)
                    )

                    val bat = state.live.battery
                    CircularTelemetryGauge(
                        progress = bat.levelPercent / 100f,
                        primaryValue = "${bat.levelPercent}%",
                        label = if (bat.isCharging) "充电中" else "电量",
                        sublabel = String.format(Locale.US, "%.1f°C · %dmV", bat.temperatureC, bat.voltageMv),
                        accentColor = if (bat.temperatureC >= 41f) colors.crimson else colors.amber,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 3. Real-Time RAM & CPU Waveform Sparkline + Core Clock Matrix
        item(key = "live_waveform_cpu") {
            GlassTelemetryCard(accentColor = colors.violet) {
                SectionHeaderRow(
                    title = "CPU 实时频率与内存波形",
                    subtitle = "${state.live.cpuCores.size} 核心动态调度 · 每 1.5s 实时采样",
                    icon = Icons.Rounded.MonitorHeart,
                    accentColor = colors.violet,
                    trailingBadge = state.identity.abiSummary
                )
                Spacer(modifier = Modifier.height(12.dp))
                LiveSparklineChart(
                    primarySeries = state.live.ramHistory,
                    secondarySeries = state.live.cpuLoadHistory,
                    primaryColor = colors.cyan,
                    secondaryColor = colors.violet
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    LegendPill("RAM 占用曲线", colors.cyan)
                    LegendPill("CPU 频率负载", colors.violet)
                }

                if (state.live.cpuCores.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    val rows = state.live.cpuCores.chunked(2)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        rows.forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                pair.forEach { core ->
                                    val ratio = if (core.currentMhz != null && core.maxMhz != null && core.maxMhz > 0) {
                                        (core.currentMhz.toFloat() / core.maxMhz.toFloat()).coerceIn(0.08f, 1f)
                                    } else 0.35f
                                    val freqText = when {
                                        core.currentMhz != null -> "${core.currentMhz} MHz"
                                        core.maxMhz != null -> "Max ${core.maxMhz}"
                                        else -> "Active"
                                    }
                                    CoreClockChip(
                                        coreIndex = core.coreIndex,
                                        freqText = freqText,
                                        ratio = ratio,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (pair.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. Quick Jump System Shortcuts Dock
        item(key = "quick_jumps") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "高频系统直达入口",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary
                    )
                    Text(
                        text = "全部 ${state.shortcuts.size}+ 入口 →",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.cyan,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onNavigateTab(AppTab.SHORTCUTS) }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .testTag("dashboard_all_shortcuts_link")
                    )
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(featuredShortcuts, key = { it.id }) { shortcut ->
                        val accent = shortcut.category.accent.toColor()
                        GlassTelemetryCard(
                            accentColor = accent,
                            contentPadding = PaddingValues(12.dp),
                            onClick = { onLaunchShortcut(shortcut) },
                            modifier = Modifier
                                .width(136.dp)
                                .testTag("quick_shortcut_${shortcut.id}")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(accent.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = shortcut.icon,
                                    contentDescription = shortcut.title,
                                    tint = accent,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = shortcut.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "一键直达",
                                style = MaterialTheme.typography.labelSmall,
                                color = accent
                            )
                        }
                    }
                }
            }
        }

        // 5. Built-in Hardware Self-Test Lab Entry Card
        item(key = "hardware_lab_cta") {
            GlassTelemetryCard(
                accentColor = colors.magenta,
                onClick = onOpenHardwareLab,
                modifier = Modifier.testTag("open_hardware_lab_card")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(colors.magenta.copy(alpha = 0.28f), colors.violet.copy(alpha = 0.25f))
                                )
                            )
                            .border(1.dp, colors.magenta.copy(alpha = 0.5f), RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Science,
                            contentDescription = "硬件自检实验室",
                            tint = colors.magenta,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "内置硬件自检实验室",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary
                        )
                        Text(
                            text = "屏幕坏点纯色检验 · 多点触控追踪 · 线性马达震感 · 手电筒",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.RocketLaunch,
                        contentDescription = null,
                        tint = colors.magenta,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // 6. Hardware Highlights 2x2 Matrix
        item(key = "highlights_grid") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "全机维度速览",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HighlightTile(
                        title = "屏幕规格",
                        value = state.identity.resolutionSummary,
                        sub = "${state.identity.refreshRateHz} Hz 刷新率",
                        icon = Icons.Rounded.Smartphone,
                        accent = colors.cyan,
                        onClick = { onNavigateTab(AppTab.HARDWARE) },
                        modifier = Modifier.weight(1f)
                    )
                    HighlightTile(
                        title = "网络通道",
                        value = state.live.activeNetworkSummary,
                        sub = "点击查 IP / DNS",
                        icon = Icons.Rounded.Wifi,
                        accent = colors.emerald,
                        onClick = { onNavigateTab(AppTab.SYSTEM) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HighlightTile(
                        title = "传感器阵列",
                        value = "${state.identity.sensorCount} 颗传感器",
                        sub = "开启实时示波器",
                        icon = Icons.Rounded.Sensors,
                        accent = colors.amber,
                        onClick = { onNavigateTab(AppTab.SENSORS) },
                        modifier = Modifier.weight(1f)
                    )
                    HighlightTile(
                        title = "光学与特性",
                        value = "${state.identity.cameraCount} 镜头 · ${state.identity.featureCount} 特性",
                        sub = "Camera2 / DRM / 硬件表",
                        icon = Icons.Rounded.CameraAlt,
                        accent = colors.violet,
                        onClick = { onNavigateTab(AppTab.HARDWARE) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun HeroDeviceBanner(
    state: DeviceProbeUiState,
    onExportReport: () -> Unit
) {
    val colors = LocalTelemetryColors.current
    val shape = RoundedCornerShape(24.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(198.dp)
            .clip(shape)
            .border(
                width = 1.2.dp,
                brush = Brush.linearGradient(
                    listOf(
                        colors.cyan.copy(alpha = 0.55f),
                        colors.emerald.copy(alpha = 0.25f),
                        colors.violet.copy(alpha = 0.45f)
                    )
                ),
                shape = shape
            )
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_hero_telemetry_1797261583451),
            contentDescription = "设备硬件探针背景",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Atmospheric directional scrim so typography stays razor-sharp in both dark and light mode
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xEE060A12),
                            Color(0xC4080E1B),
                            Color(0x55080E1B)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color(0xFF00E5FF).copy(alpha = 0.16f),
                    border = BorderStroke(0.8.dp, Color(0xFF00E5FF).copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PulsingLiveDot(color = Color(0xFF00E676), size = 6.dp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "LIVE PROBE · API ${state.identity.apiLevel}",
                            style = MonoTypography.CodeTag,
                            color = Color(0xFF00E5FF)
                        )
                    }
                }

                Surface(
                    onClick = onExportReport,
                    shape = RoundedCornerShape(999.dp),
                    color = Color(0xCC111827),
                    border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.22f)),
                    modifier = Modifier.testTag("hero_export_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = "导出报告",
                            tint = Color(0xFFF1F5F9),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "导出体检报告",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFFF1F5F9)
                        )
                    }
                }
            }

            Column {
                Text(
                    text = state.identity.marketingName,
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color(0xFFF8FAFC),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.DeveloperBoard,
                        contentDescription = null,
                        tint = Color(0xFF00E676),
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = state.identity.socLabel.ifBlank { "Android Hardware Platform" },
                        style = MonoTypography.MetricValue,
                        color = Color(0xFFCBD5E1),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HeroSpecPill(state.identity.androidVersion, Color(0xFF00E5FF))
                HeroSpecPill("补丁 ${state.identity.securityPatch}", Color(0xFF00E676))
                HeroSpecPill("${state.live.cpuCores.size} 核", Color(0xFFFFB703))
            }
        }
    }
}

@Composable
private fun HeroSpecPill(text: String, accent: Color) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = Color(0xB80B1220),
        border = BorderStroke(0.75.dp, accent.copy(alpha = 0.4f))
    ) {
        Text(
            text = text,
            style = MonoTypography.CodeTag,
            color = accent,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            maxLines = 1
        )
    }
}

@Composable
private fun CoreClockChip(
    coreIndex: Int,
    freqText: String,
    ratio: Float,
    modifier: Modifier = Modifier
) {
    val colors = LocalTelemetryColors.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(colors.canvasBackground.copy(alpha = if (colors.isDark) 0.7f else 0.9f))
            .border(0.8.dp, colors.cardBorder, RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "CPU $coreIndex",
                style = MaterialTheme.typography.labelSmall,
                color = colors.textMuted
            )
            Text(
                text = freqText,
                style = MonoTypography.CodeTag,
                color = colors.textPrimary
            )
        }
        Spacer(modifier = Modifier.height(5.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(colors.gridLine)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(ratio)
                    .height(4.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(
                        Brush.horizontalGradient(listOf(colors.cyan, colors.violet))
                    )
            )
        }
    }
}

@Composable
private fun HighlightTile(
    title: String,
    value: String,
    sub: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalTelemetryColors.current
    GlassTelemetryCard(
        accentColor = accent,
        contentPadding = PaddingValues(14.dp),
        onClick = onClick,
        modifier = modifier
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = accent,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = colors.textSecondary
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = value,
            style = MonoTypography.MetricValue.copy(fontSize = 14.sp),
            color = colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = sub,
            style = MaterialTheme.typography.labelSmall,
            color = accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun LegendPill(label: String, color: Color) {
    val colors = LocalTelemetryColors.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(color)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = colors.textSecondary
        )
    }
}
