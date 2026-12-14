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
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.DeviceProbeUiState
import com.example.model.ShortcutCategory
import com.example.model.ShortcutEntry
import com.example.ui.components.CategoryFilterStrip
import com.example.ui.components.GlassTelemetryCard
import com.example.ui.components.toColor
import com.example.ui.theme.LocalTelemetryColors
import com.example.ui.theme.MonoTypography

@Composable
fun ShortcutsScreen(
    state: DeviceProbeUiState,
    onLaunchShortcut: (ShortcutEntry) -> Unit,
    onOpenHardwareLab: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalTelemetryColors.current
    var selectedCategoryId by rememberSaveable { mutableStateOf(ShortcutCategory.ALL.id) }
    var filterText by rememberSaveable { mutableStateOf("") }

    val categories = ShortcutCategory.entries.map { it.id to it.label }

    val filtered = state.shortcuts.filter { entry ->
        val catOk = selectedCategoryId == ShortcutCategory.ALL.id || entry.category.id == selectedCategoryId
        val textOk = filterText.isBlank() ||
            entry.title.contains(filterText, ignoreCase = true) ||
            entry.subtitle.contains(filterText, ignoreCase = true) ||
            entry.actionHint.contains(filterText, ignoreCase = true)
        catOk && textOk
    }

    Column(modifier = modifier.fillMaxSize()) {
        OutlinedTextField(
            value = filterText,
            onValueChange = { filterText = it },
            placeholder = { Text("检索 50+ 系统入口，例如 开发者 / Wi-Fi / 电池 / 悬浮窗 / 4636") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = colors.amber) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = colors.amber,
                unfocusedBorderColor = colors.cardBorder
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .testTag("shortcuts_search_input")
        )

        CategoryFilterStrip(
            categories = categories,
            selectedId = selectedCategoryId,
            accentColor = colors.amber,
            onSelect = { selectedCategoryId = it },
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .testTag("shortcuts_filter_strip")
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("shortcuts_list"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Built-in Hardware Self-Test Lab Banner
            item(key = "lab_banner") {
                GlassTelemetryCard(
                    accentColor = colors.magenta,
                    onClick = onOpenHardwareLab,
                    modifier = Modifier.testTag("shortcuts_open_lab_button")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(colors.magenta.copy(alpha = 0.28f), colors.cyan.copy(alpha = 0.2f))
                                    )
                                )
                                .border(1.dp, colors.magenta.copy(alpha = 0.5f), RoundedCornerShape(13.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Science,
                                contentDescription = "硬件自检实验室",
                                tint = colors.magenta,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "打开硬件自检实验室 (App 内置)",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "纯色屏幕坏点测试 · 多点触控追踪 · 线性马达震感 · 手电筒",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = colors.magenta.copy(alpha = 0.16f),
                            border = BorderStroke(0.8.dp, colors.magenta.copy(alpha = 0.45f))
                        ) {
                            Text(
                                text = "进入",
                                style = MonoTypography.CodeTag,
                                color = colors.magenta,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            items(filtered, key = { it.id }) { shortcut ->
                val accent = shortcut.category.accent.toColor()
                GlassTelemetryCard(
                    accentColor = accent,
                    contentPadding = PaddingValues(14.dp),
                    onClick = { onLaunchShortcut(shortcut) },
                    modifier = Modifier.testTag("shortcut_item_${shortcut.id}")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(accent.copy(alpha = 0.14f))
                                .border(0.9.dp, accent.copy(alpha = 0.36f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = shortcut.icon,
                                contentDescription = shortcut.title,
                                tint = accent,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = shortcut.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colors.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(5.dp),
                                    color = (if (shortcut.isAvailable) colors.emerald else colors.amber).copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = if (shortcut.isAvailable) "直达" else "兼容",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (shortcut.isAvailable) colors.emerald else colors.amber,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = shortcut.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = shortcut.actionHint,
                                style = MonoTypography.CodeTag,
                                color = colors.textMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = "跳转到 ${shortcut.title}",
                            tint = accent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}
