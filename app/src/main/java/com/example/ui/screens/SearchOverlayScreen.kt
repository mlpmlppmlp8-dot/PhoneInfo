package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.DeviceProbeUiState
import com.example.model.ShortcutEntry
import com.example.ui.components.GlassTelemetryCard
import com.example.ui.components.SpecRowItem
import com.example.ui.components.toColor
import com.example.ui.theme.LocalTelemetryColors
import com.example.ui.theme.MonoTypography

@Composable
fun SearchOverlayScreen(
    state: DeviceProbeUiState,
    onQueryChange: (String) -> Unit,
    onClose: () -> Unit,
    onCopySpec: (String, String) -> Unit,
    onLaunchShortcut: (ShortcutEntry) -> Unit
) {
    val colors = LocalTelemetryColors.current
    val q = state.searchQuery.trim()

    BackHandler(enabled = true, onBack = onClose)

    val matchedShortcuts = if (q.isBlank()) {
        state.shortcuts.filter { it.isFeatured }
    } else {
        state.shortcuts.filter {
            it.title.contains(q, true) || it.subtitle.contains(q, true) || it.actionHint.contains(q, true)
        }
    }

    val matchedSpecs = if (q.isBlank()) {
        emptyList()
    } else {
        (state.hardwareSections + state.systemSections).flatMap { sec ->
            sec.items.filter {
                it.label.contains(q, true) ||
                    it.value.contains(q, true) ||
                    (it.detail?.contains(q, true) == true)
            }.map { sec.title to it }
        }
    }

    val matchedSensors = if (q.isBlank()) {
        emptyList()
    } else {
        state.sensors.filter {
            it.typeName.contains(q, true) || it.name.contains(q, true) || it.vendor.contains(q, true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.canvasBackground)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onClose, modifier = Modifier.testTag("search_close_button")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "关闭搜索", tint = colors.textPrimary)
            }
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = onQueryChange,
                placeholder = { Text("搜全机参数 / 传感器 / 系统跳转 (如 GPU, HDR, Widevine, 开发者)") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = colors.cyan) },
                trailingIcon = {
                    if (q.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "清空", tint = colors.textMuted)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.cyan,
                    unfocusedBorderColor = colors.cardBorder
                ),
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
                    .testTag("global_search_input")
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (matchedShortcuts.isNotEmpty()) {
                item {
                    Text(
                        text = if (q.isBlank()) "热门快捷入口" else "匹配的系统跳转入口 (${matchedShortcuts.size})",
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.amber
                    )
                }
                items(matchedShortcuts.take(10), key = { "sc_${it.id}" }) { sc ->
                    val accent = sc.category.accent.toColor()
                    GlassTelemetryCard(
                        accentColor = accent,
                        contentPadding = PaddingValues(12.dp),
                        onClick = { onLaunchShortcut(sc) }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(sc.icon, contentDescription = sc.title, tint = accent, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(sc.title, style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
                                Text(sc.subtitle, style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                            }
                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            if (matchedSpecs.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "匹配的硬件与系统参数 (${matchedSpecs.size})",
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.cyan
                    )
                }
                item {
                    GlassTelemetryCard(accentColor = colors.cyan) {
                        matchedSpecs.take(30).forEachIndexed { idx, (secTitle, spec) ->
                            SpecRowItem(
                                item = spec.copy(detail = listOfNotNull(secTitle, spec.detail).joinToString(" · ")),
                                showDivider = idx < matchedSpecs.take(30).lastIndex,
                                onCopy = onCopySpec
                            )
                        }
                    }
                }
            }

            if (matchedSensors.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "匹配的传感器 (${matchedSensors.size})",
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.emerald
                    )
                }
                items(matchedSensors.take(15), key = { "sn_${it.id}" }) { sensor ->
                    GlassTelemetryCard(accentColor = colors.emerald, contentPadding = PaddingValues(12.dp)) {
                        Text(sensor.typeName, style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
                        Text("${sensor.name} · ${sensor.vendor}", style = MonoTypography.CodeTag, color = colors.textSecondary)
                    }
                }
            }

            if (q.isNotBlank() && matchedShortcuts.isEmpty() && matchedSpecs.isEmpty() && matchedSensors.isEmpty()) {
                item {
                    GlassTelemetryCard {
                        Text("未找到与「$q」匹配的参数或入口", color = colors.textSecondary)
                    }
                }
            }
        }
    }
}
