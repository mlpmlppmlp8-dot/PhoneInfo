package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DeviceProbeUiState
import com.example.model.SensorDescriptor
import com.example.ui.components.GlassTelemetryCard
import com.example.ui.components.MultiAxisOscilloscope
import com.example.ui.components.PulsingLiveDot
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.toColor
import com.example.ui.theme.LocalTelemetryColors
import com.example.ui.theme.MonoTypography
import java.util.Locale

@Composable
fun SensorsScreen(
    state: DeviceProbeUiState,
    onSelectSensor: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalTelemetryColors.current
    val activeDescriptor = state.sensors.firstOrNull { it.id == state.selectedSensorId }
    val reading = state.liveSensorReading

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("sensors_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Mini Ambient Instruments Strip
        item(key = "ambient_instruments") {
            val snap = state.quickSensorSnapshot
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MiniInstrumentBox(
                    title = "电子罗盘",
                    value = snap.azimuthDeg?.let { String.format(Locale.US, "%.0f°", it) } ?: "--",
                    icon = Icons.Rounded.Explore,
                    accent = colors.emerald,
                    modifier = Modifier.weight(1f)
                )
                MiniInstrumentBox(
                    title = "重力过载",
                    value = snap.accelMagnitudeG?.let { String.format(Locale.US, "%.2f G", it) } ?: "--",
                    icon = Icons.Rounded.Speed,
                    accent = colors.cyan,
                    modifier = Modifier.weight(1f)
                )
                MiniInstrumentBox(
                    title = "环境光照",
                    value = snap.lightLux?.let { String.format(Locale.US, "%.0f lx", it) } ?: "--",
                    icon = Icons.Rounded.LightMode,
                    accent = colors.amber,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 2. Live Multi-Axis Oscilloscope Console
        item(key = "live_oscilloscope") {
            val accent = activeDescriptor?.accent?.toColor() ?: colors.cyan
            GlassTelemetryCard(accentColor = accent) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        PulsingLiveDot(color = accent)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = activeDescriptor?.typeName ?: "实时传感器示波器",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.textPrimary
                            )
                            Text(
                                text = activeDescriptor?.name ?: "点击下方任意传感器开启波形采集",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = accent.copy(alpha = 0.15f),
                        border = BorderStroke(0.75.dp, accent.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = activeDescriptor?.unit ?: "LIVE",
                            style = MonoTypography.CodeTag,
                            color = accent,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                MultiAxisOscilloscope(
                    historyX = reading?.historyX.orEmpty(),
                    historyY = reading?.historyY.orEmpty(),
                    historyZ = reading?.historyZ.orEmpty()
                )

                Spacer(modifier = Modifier.height(10.dp))

                val vals = reading?.values.orEmpty()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AxisReadoutChip(
                        axis = "X / V0",
                        value = vals.getOrNull(0)?.let { String.format(Locale.US, "%.3f", it) } ?: "--",
                        color = colors.cyan,
                        modifier = Modifier.weight(1f)
                    )
                    AxisReadoutChip(
                        axis = "Y / V1",
                        value = vals.getOrNull(1)?.let { String.format(Locale.US, "%.3f", it) } ?: "--",
                        color = colors.emerald,
                        modifier = Modifier.weight(1f)
                    )
                    AxisReadoutChip(
                        axis = "Z / V2",
                        value = vals.getOrNull(2)?.let { String.format(Locale.US, "%.3f", it) } ?: "--",
                        color = colors.amber,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 3. Registry Header
        item(key = "registry_header") {
            SectionHeaderRow(
                title = "物理与融合传感器全清单",
                subtitle = "点击任意传感器切换示波器通道",
                icon = Icons.Rounded.Waves,
                accentColor = colors.cyan,
                trailingBadge = "共 ${state.sensors.size} 颗"
            )
        }

        if (state.sensors.isEmpty()) {
            item(key = "empty_sensors") {
                GlassTelemetryCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Sensors, contentDescription = null, tint = colors.textMuted)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("当前设备未暴露可用硬件传感器", color = colors.textSecondary)
                    }
                }
            }
        } else {
            items(state.sensors, key = { it.id }) { sensor ->
                SensorItemCard(
                    sensor = sensor,
                    selected = sensor.id == state.selectedSensorId,
                    onClick = { onSelectSensor(sensor.id) }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun MiniInstrumentBox(
    title: String,
    value: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val colors = LocalTelemetryColors.current
    GlassTelemetryCard(
        accentColor = accent,
        contentPadding = PaddingValues(12.dp),
        modifier = modifier
    ) {
        Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = value,
            style = MonoTypography.GaugeHero.copy(fontSize = 16.sp),
            color = colors.textPrimary,
            maxLines = 1
        )
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = colors.textSecondary,
            maxLines = 1
        )
    }
}

@Composable
private fun AxisReadoutChip(
    axis: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    val colors = LocalTelemetryColors.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(color.copy(alpha = 0.1f))
            .border(0.8.dp, color.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 7.dp)
    ) {
        Text(text = axis, style = MaterialTheme.typography.labelSmall, color = color)
        Text(text = value, style = MonoTypography.MetricValue, color = colors.textPrimary, maxLines = 1)
    }
}

@Composable
private fun SensorItemCard(
    sensor: SensorDescriptor,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalTelemetryColors.current
    val accent = sensor.accent.toColor()

    GlassTelemetryCard(
        accentColor = if (selected) accent else null,
        contentPadding = PaddingValues(14.dp),
        onClick = onClick,
        modifier = Modifier.testTag("sensor_card_${sensor.type}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = sensor.typeName,
                        style = MaterialTheme.typography.titleSmall,
                        color = if (selected) accent else colors.textPrimary
                    )
                    if (sensor.isWakeUp) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(5.dp),
                            color = colors.amber.copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = "WAKEUP",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.amber,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = sensor.name,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            if (selected) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = accent.copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, accent)
                ) {
                    Text(
                        text = "监测中",
                        style = MonoTypography.CodeTag,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            } else {
                Text(
                    text = String.format(Locale.US, "%.2f mA", sensor.powerMa),
                    style = MonoTypography.CodeTag,
                    color = colors.textMuted
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "厂商: ${sensor.vendor}",
                style = MaterialTheme.typography.labelSmall,
                color = colors.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = String.format(Locale.US, "量程 %.1f %s · 分辨率 %.4f", sensor.maxRange, sensor.unit, sensor.resolution),
                style = MonoTypography.CodeTag,
                color = colors.textSecondary,
                maxLines = 1
            )
        }
    }
}
