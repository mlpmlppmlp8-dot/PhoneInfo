package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.DeveloperBoard
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.VideogameAsset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.DeviceProbeUiState
import com.example.ui.components.CategoryFilterStrip
import com.example.ui.components.GlassTelemetryCard
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.SpecRowItem
import com.example.ui.components.toColor
import com.example.ui.theme.LocalTelemetryColors

@Composable
fun HardwareScreen(
    state: DeviceProbeUiState,
    onCopySpec: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalTelemetryColors.current
    var selectedCategory by rememberSaveable { mutableStateOf("all") }

    val categories = listOf(
        "all" to "全部硬件",
        "soc" to "SoC / CPU",
        "gpu" to "GPU 图形",
        "memory" to "内存存储",
        "display" to "屏幕显示",
        "battery" to "电池温控",
        "camera" to "相机光学",
        "audio" to "音频解码"
    )

    val visibleSections = if (selectedCategory == "all") {
        state.hardwareSections
    } else {
        state.hardwareSections.filter { it.categoryId == selectedCategory }
    }

    Column(modifier = modifier.fillMaxSize()) {
        CategoryFilterStrip(
            categories = categories,
            selectedId = selectedCategory,
            accentColor = colors.cyan,
            onSelect = { selectedCategory = it },
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .testTag("hardware_filter_strip")
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("hardware_spec_list"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(visibleSections, key = { it.id }) { section ->
                val accent = section.accent.toColor()
                GlassTelemetryCard(accentColor = accent) {
                    SectionHeaderRow(
                        title = section.title,
                        subtitle = section.subtitle,
                        icon = hardwareIconFor(section.categoryId),
                        accentColor = accent,
                        trailingBadge = "${section.items.size} 项"
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    section.items.forEachIndexed { idx, item ->
                        SpecRowItem(
                            item = item,
                            showDivider = idx < section.items.lastIndex,
                            onCopy = onCopySpec
                        )
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

private fun hardwareIconFor(categoryId: String): ImageVector = when (categoryId) {
    "soc" -> Icons.Rounded.DeveloperBoard
    "gpu" -> Icons.Rounded.VideogameAsset
    "memory" -> Icons.Rounded.Memory
    "display" -> Icons.Rounded.Smartphone
    "battery" -> Icons.Rounded.BatteryChargingFull
    "camera" -> Icons.Rounded.CameraAlt
    "audio" -> Icons.Rounded.GraphicEq
    else -> Icons.Rounded.DeveloperBoard
}
