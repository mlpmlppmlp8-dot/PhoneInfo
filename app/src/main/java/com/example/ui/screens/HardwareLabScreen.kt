package com.example.ui.screens

import android.content.Context
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.components.GlassTelemetryCard
import com.example.ui.components.SectionHeaderRow
import com.example.ui.theme.LocalTelemetryColors
import com.example.ui.theme.MonoTypography

@Composable
fun HardwareLabScreen(
    onBack: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val colors = LocalTelemetryColors.current

    var screenTestActive by remember { mutableStateOf(false) }
    var screenPatternIdx by remember { mutableIntStateOf(0) }
    var touchTestActive by remember { mutableStateOf(false) }
    var torchOn by remember { mutableStateOf(false) }

    BackHandler(enabled = true) {
        when {
            screenTestActive -> screenTestActive = false
            touchTestActive -> touchTestActive = false
            else -> onBack()
        }
    }

    // Ensure torch turns off when leaving lab
    DisposableEffect(Unit) {
        onDispose {
            if (torchOn) {
                toggleTorch(context, false)
            }
        }
    }

    if (screenTestActive) {
        FullScreenDeadPixelTester(
            patternIndex = screenPatternIdx,
            onCycle = { screenPatternIdx = (screenPatternIdx + 1) % 7 },
            onExit = { screenTestActive = false }
        )
        return
    }

    if (touchTestActive) {
        FullScreenMultiTouchTester(onExit = { touchTestActive = false })
        return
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
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("lab_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "返回",
                    tint = colors.textPrimary
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            Column {
                Text(
                    text = "硬件自检实验室",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary
                )
                Text(
                    text = "纯硬件原生 API 现场检验工具集",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.magenta
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Screen Dead Pixel & Banding Tester
            item {
                GlassTelemetryCard(accentColor = colors.cyan) {
                    SectionHeaderRow(
                        title = "屏幕坏点与色阶纯色检测",
                        subtitle = "全屏循环纯红 / 纯绿 / 纯蓝 / 纯白 / 纯黑 / 灰阶渐变 / 像素网格",
                        icon = Icons.Rounded.Palette,
                        accentColor = colors.cyan,
                        trailingBadge = "7 组画面"
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = {
                            screenPatternIdx = 0
                            screenTestActive = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = colors.cyan, contentColor = Color.Black),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("lab_start_screen_test")
                    ) {
                        Text("进入全屏屏幕坏点检测", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            // 2. Multi-Touch Finger Tracker
            item {
                GlassTelemetryCard(accentColor = colors.emerald) {
                    SectionHeaderRow(
                        title = "多点触控与断触轨迹检测",
                        subtitle = "实时追踪多指坐标、最大并发触控点数及十字准星精度",
                        icon = Icons.Rounded.TouchApp,
                        accentColor = colors.emerald,
                        trailingBadge = "MULTI-TOUCH"
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = { touchTestActive = true },
                        colors = ButtonDefaults.buttonColors(containerColor = colors.emerald, contentColor = Color.Black),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("lab_start_touch_test")
                    ) {
                        Text("开启多点触控画板", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            // 3. Haptics / Linear Vibration Motor Tester
            item {
                GlassTelemetryCard(accentColor = colors.amber) {
                    SectionHeaderRow(
                        title = "线性马达与震动波形检验",
                        subtitle = "测试系统短促清脆点击、双击脉冲与长按马达共振",
                        icon = Icons.Rounded.Vibration,
                        accentColor = colors.amber,
                        trailingBadge = "HAPTICS"
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HapticActionChip("清脆短震", colors.amber, Modifier.weight(1f)) {
                            triggerVibration(context, pattern = longArrayOf(0, 35), amps = intArrayOf(0, 220))
                            onShowMessage("已触发 35ms 短脉冲震动")
                        }
                        HapticActionChip("双连脉冲", colors.cyan, Modifier.weight(1f)) {
                            triggerVibration(context, pattern = longArrayOf(0, 45, 70, 55), amps = intArrayOf(0, 200, 0, 255))
                            onShowMessage("已触发双连高频震动")
                        }
                        HapticActionChip("持续测试", colors.magenta, Modifier.weight(1f)) {
                            triggerVibration(context, pattern = longArrayOf(0, 320), amps = intArrayOf(0, 255))
                            onShowMessage("已触发 320ms 持续震动")
                        }
                    }
                }
            }

            // 4. Camera2 Torch Flashlight Switch
            item {
                GlassTelemetryCard(accentColor = colors.violet) {
                    SectionHeaderRow(
                        title = "后置 LED 闪光灯自检",
                        subtitle = "通过 Camera2 setTorchMode 直接控制硬件补光灯",
                        icon = if (torchOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                        accentColor = colors.violet,
                        trailingBadge = if (torchOn) "ON" else "OFF"
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = {
                            val next = !torchOn
                            val ok = toggleTorch(context, next)
                            if (ok) {
                                torchOn = next
                                onShowMessage(if (next) "闪光灯已点亮" else "闪光灯已关闭")
                            } else {
                                onShowMessage("当前设备无可用硬件闪光灯")
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (torchOn) colors.amber else colors.violet,
                            contentColor = if (torchOn) Color.Black else Color.White
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("lab_toggle_torch")
                    ) {
                        Text(if (torchOn) "关闭闪光灯" else "点亮闪光灯测试", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun HapticActionChip(
    label: String,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = accent.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
        modifier = modifier.height(48.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(text = label, style = MaterialTheme.typography.labelLarge, color = accent)
        }
    }
}

@Composable
private fun FullScreenDeadPixelTester(
    patternIndex: Int,
    onCycle: () -> Unit,
    onExit: () -> Unit
) {
    val labels = listOf("纯红 RED", "纯绿 GREEN", "纯蓝 BLUE", "纯白 WHITE", "纯黑 OLED BLACK", "灰阶过渡 GRAYSCALE", "精准网格 GRID")
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable { onCycle() }
            .testTag("screen_dead_pixel_canvas")
    ) {
        when (patternIndex) {
            0 -> Box(Modifier.fillMaxSize().background(Color.Red))
            1 -> Box(Modifier.fillMaxSize().background(Color.Green))
            2 -> Box(Modifier.fillMaxSize().background(Color.Blue))
            3 -> Box(Modifier.fillMaxSize().background(Color.White))
            4 -> Box(Modifier.fillMaxSize().background(Color.Black))
            5 -> Box(
                Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Color.Black, Color.Gray, Color.White)))
            )
            else -> Canvas(Modifier.fillMaxSize().background(Color.Black)) {
                val step = 28.dp.toPx()
                var x = 0f
                while (x <= size.width) {
                    drawLine(Color(0xFF00E5FF).copy(alpha = 0.6f), Offset(x, 0f), Offset(x, size.height), 1f)
                    x += step
                }
                var y = 0f
                while (y <= size.height) {
                    drawLine(Color(0xFF00E5FF).copy(alpha = 0.6f), Offset(0f, y), Offset(size.width, y), 1f)
                    y += step
                }
            }
        }

        // Subtle floating HUD pill at top
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(16.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(Color.Black.copy(alpha = 0.62f))
                .padding(horizontal = 14.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${labels[patternIndex]} · 轻触切换",
                style = MonoTypography.CodeTag,
                color = Color.White
            )
            Spacer(modifier = Modifier.width(10.dp))
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "退出屏幕测试",
                tint = Color.White,
                modifier = Modifier
                    .size(20.dp)
                    .clickable { onExit() }
            )
        }
    }
}

@Composable
private fun FullScreenMultiTouchTester(onExit: () -> Unit) {
    var activePointers by remember { mutableStateOf<Map<Long, Offset>>(emptyMap()) }
    var maxSimultaneous by remember { mutableIntStateOf(0) }
    val pointerColors = listOf(
        Color(0xFF00E5FF),
        Color(0xFF00E676),
        Color(0xFFFFB703),
        Color(0xFFFF2E93),
        Color(0xFF9B72FF),
        Color(0xFFFF6D00)
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF06080E))
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        val map = mutableMapOf<Long, Offset>()
                        event.changes.forEach { change ->
                            if (change.pressed) {
                                map[change.id.value] = change.position
                            }
                        }
                        activePointers = map
                        if (map.size > maxSimultaneous) maxSimultaneous = map.size
                    }
                }
            }
            .testTag("multi_touch_canvas")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            activePointers.entries.forEachIndexed { idx, (_, pos) ->
                val c = pointerColors[idx % pointerColors.size]
                // Crosshair
                drawLine(c.copy(alpha = 0.45f), Offset(0f, pos.y), Offset(size.width, pos.y), 1.5f)
                drawLine(c.copy(alpha = 0.45f), Offset(pos.x, 0f), Offset(pos.x, size.height), 1.5f)
                // Glowing touch reticle
                drawCircle(c.copy(alpha = 0.2f), radius = 52.dp.toPx(), center = pos)
                drawCircle(c, radius = 32.dp.toPx(), center = pos, style = Stroke(width = 3.dp.toPx()))
                drawCircle(c, radius = 7.dp.toPx(), center = pos)
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = Color(0xCC111827),
                border = BorderStroke(1.dp, Color(0xFF00E676).copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "当前触点: ${activePointers.size}  ·  峰值多指: $maxSimultaneous",
                        style = MonoTypography.MetricValue,
                        color = Color(0xFF00E676)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "退出触控测试",
                        tint = Color.White,
                        modifier = Modifier
                            .size(20.dp)
                            .clickable { onExit() }
                    )
                }
            }
        }
    }
}

@Suppress("DEPRECATION")
private fun triggerVibration(context: Context, pattern: LongArray, amps: IntArray) {
    runCatching {
        val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator
        } else {
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
        if (vibrator?.hasVibrator() == true) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createWaveform(pattern, amps, -1))
            } else {
                vibrator.vibrate(pattern, -1)
            }
        }
    }
}

private fun toggleTorch(context: Context, enable: Boolean): Boolean {
    return runCatching {
        val cm = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
        val camId = cm.cameraIdList.firstOrNull { id ->
            val chars = cm.getCameraCharacteristics(id)
            chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true &&
                chars.get(CameraCharacteristics.LENS_FACING) == CameraCharacteristics.LENS_FACING_BACK
        } ?: cm.cameraIdList.firstOrNull { id ->
            cm.getCameraCharacteristics(id).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
        } ?: return false
        cm.setTorchMode(camId, enable)
        true
    }.getOrDefault(false)
}
