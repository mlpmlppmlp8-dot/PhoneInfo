package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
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
fun SystemScreen(
    state: DeviceProbeUiState,
    onCopySpec: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalTelemetryColors.current
    var selectedCategory by rememberSaveable { mutableStateOf("all") }
    var featureFilter by rememberSaveable { mutableStateOf("") }

    val categories = listOf(
        "all" to "全部系统",
        "os" to "系统固件",
        "network" to "网络射频",
        "drm" to "DRM 安全",
        "features" to "硬件特性 (${state.systemFeatures.size})"
    )

    val visibleSections = when (selectedCategory) {
        "all" -> state.systemSections
        "features" -> emptyList()
        else -> state.systemSections.filter { it.categoryId == selectedCategory }
    }

    val filteredFeatures = if (featureFilter.isBlank()) {
        state.systemFeatures
    } else {
        state.systemFeatures.filter {
            it.label.contains(featureFilter, ignoreCase = true) ||
                (it.detail?.contains(featureFilter, ignoreCase = true) == true) ||
                (it.badge?.contains(featureFilter, ignoreCase = true) == true)
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        CategoryFilterStrip(
            categories = categories,
            selectedId = selectedCategory,
            accentColor = colors.emerald,
            onSelect = { selectedCategory = it },
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .testTag("system_filter_strip")
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("system_spec_list"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(visibleSections, key = { it.id }) { section ->
                val accent = section.accent.toColor()
                GlassTelemetryCard(accentColor = accent) {
                    SectionHeaderRow(
                        title = section.title,
                        subtitle = section.subtitle,
                        icon = systemIconFor(section.categoryId),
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

            if (selectedCategory == "all" || selectedCategory == "features") {
                item(key = "features_card") {
                    GlassTelemetryCard(accentColor = colors.cyan) {
                        SectionHeaderRow(
                            title = "系统硬件与软件特性表",
                            subtitle = "PackageManager.systemAvailableFeatures 实时声明清单",
                            icon = Icons.Rounded.Extension,
                            accentColor = colors.cyan,
                            trailingBadge = "${filteredFeatures.size} / ${state.systemFeatures.size}"
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = featureFilter,
                            onValueChange = { featureFilter = it },
                            placeholder = { Text("过滤特性，例如 vulkan / nfc / camera / biometric") },
                            leadingIcon = {
                                Icon(Icons.Rounded.Search, contentDescription = null, tint = colors.cyan)
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = colors.cyan,
                                unfocusedBorderColor = colors.cardBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("feature_filter_input")
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        val displayList = if (selectedCategory == "features") filteredFeatures else filteredFeatures.take(25)
                        displayList.forEachIndexed { idx, feat ->
                            SpecRowItem(
                                item = feat,
                                showDivider = idx < displayList.lastIndex,
                                onCopy = onCopySpec
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

private fun systemIconFor(categoryId: String): ImageVector = when (categoryId) {
    "os" -> Icons.Rounded.Android
    "network" -> Icons.Rounded.Wifi
    "drm" -> Icons.Rounded.VerifiedUser
    else -> Icons.Rounded.Extension
}
