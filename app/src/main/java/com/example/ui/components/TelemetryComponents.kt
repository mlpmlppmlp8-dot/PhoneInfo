package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AccentTone
import com.example.model.SpecItem
import com.example.ui.theme.LocalTelemetryColors
import com.example.ui.theme.MonoTypography
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun AccentTone.toColor(): Color {
    val palette = LocalTelemetryColors.current
    return when (this) {
        AccentTone.CYAN -> palette.cyan
        AccentTone.EMERALD -> palette.emerald
        AccentTone.AMBER -> palette.amber
        AccentTone.MAGENTA -> palette.magenta
        AccentTone.VIOLET -> palette.violet
        AccentTone.CRIMSON -> palette.crimson
    }
}

@Composable
fun GlassTelemetryCard(
    modifier: Modifier = Modifier,
    accentColor: Color? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = LocalTelemetryColors.current
    val shape = RoundedCornerShape(20.dp)
    val borderBrush = if (accentColor != null) {
        Brush.linearGradient(
            colors = listOf(
                accentColor.copy(alpha = if (colors.isDark) 0.45f else 0.35f),
                colors.cardBorder.copy(alpha = 0.55f),
                accentColor.copy(alpha = if (colors.isDark) 0.18f else 0.14f)
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                colors.cardBorder.copy(alpha = 0.85f),
                colors.cardBorder.copy(alpha = 0.35f)
            )
        )
    }

    val surfaceBrush = Brush.verticalGradient(
        colors = listOf(
            colors.cardBackgroundElevated.copy(alpha = if (colors.isDark) 0.92f else 1f),
            colors.cardBackground.copy(alpha = if (colors.isDark) 0.96f else 1f)
        )
    )

    val clickableMod = if (onClick != null) {
        Modifier.clickable(onClick = onClick)
    } else {
        Modifier
    }

    Column(
        modifier = modifier
            .clip(shape)
            .background(surfaceBrush)
            .border(width = 1.dp, brush = borderBrush, shape = shape)
            .then(clickableMod)
            .padding(contentPadding),
        content = content
    )
}

@Composable
fun PulsingLiveDot(
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 8.dp
) {
    val transition = rememberInfiniteTransition(label = "live_dot")
    val pulse by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )
    Box(modifier = modifier.size(size * 1.8f), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .size(size * (1.2f + pulse * 0.55f))
                .clip(CircleShape)
                .background(color.copy(alpha = 0.25f * pulse))
        )
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(color)
        )
    }
}

@Composable
fun CircularTelemetryGauge(
    progress: Float,
    primaryValue: String,
    label: String,
    sublabel: String,
    accentColor: Color,
    modifier: Modifier = Modifier,
    diameter: Dp = 94.dp
) {
    val colors = LocalTelemetryColors.current
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 240f),
        label = "gauge_progress"
    )

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(diameter),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(diameter)) {
                val strokePx = 7.dp.toPx()
                val pad = strokePx / 2f + 4.dp.toPx()
                val arcSize = Size(size.width - pad * 2, size.height - pad * 2)
                val topLeft = Offset(pad, pad)
                val startAngle = 135f
                val maxSweep = 270f

                // Track arc
                drawArc(
                    color = colors.gridLine.copy(alpha = 0.7f),
                    startAngle = startAngle,
                    sweepAngle = maxSweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )

                // Soft outer halo glow
                drawArc(
                    color = accentColor.copy(alpha = if (colors.isDark) 0.22f else 0.14f),
                    startAngle = startAngle,
                    sweepAngle = maxSweep * animatedProgress,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx * 1.9f, cap = StrokeCap.Round)
                )

                // Foreground value arc
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            accentColor.copy(alpha = 0.75f),
                            accentColor,
                            accentColor.copy(alpha = 0.9f)
                        )
                    ),
                    startAngle = startAngle,
                    sweepAngle = (maxSweep * animatedProgress).coerceAtLeast(3f),
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )

                // Precision radial tick marks
                val center = Offset(size.width / 2f, size.height / 2f)
                val outerR = size.minDimension / 2f - 1.dp.toPx()
                val innerR = outerR - 3.dp.toPx()
                for (i in 0..12) {
                    val deg = startAngle + (maxSweep / 12f) * i
                    val rad = deg * PI / 180.0
                    val sx = center.x + (innerR * cos(rad)).toFloat()
                    val sy = center.y + (innerR * sin(rad)).toFloat()
                    val ex = center.x + (outerR * cos(rad)).toFloat()
                    val ey = center.y + (outerR * sin(rad)).toFloat()
                    val active = i / 12f <= animatedProgress
                    drawLine(
                        color = if (active) accentColor.copy(alpha = 0.7f) else colors.gridLine.copy(alpha = 0.5f),
                        start = Offset(sx, sy),
                        end = Offset(ex, ey),
                        strokeWidth = 1.dp.toPx()
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = primaryValue,
                    style = MonoTypography.GaugeHero,
                    color = colors.textPrimary,
                    maxLines = 1
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = accentColor,
                    maxLines = 1
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = sublabel,
            style = MaterialTheme.typography.labelSmall,
            color = colors.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun LiveSparklineChart(
    primarySeries: List<Float>,
    secondarySeries: List<Float>,
    primaryColor: Color,
    secondaryColor: Color,
    modifier: Modifier = Modifier
) {
    val colors = LocalTelemetryColors.current
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(92.dp)
    ) {
        val w = size.width
        val h = size.height
        val padTop = 8.dp.toPx()
        val padBottom = 8.dp.toPx()
        val usableH = (h - padTop - padBottom).coerceAtLeast(1f)

        // Subtle horizontal telemetry grid lines
        for (i in 0..3) {
            val y = padTop + usableH * (i / 3f)
            drawLine(
                color = colors.gridLine.copy(alpha = 0.55f),
                start = Offset(0f, y),
                end = Offset(w, y),
                strokeWidth = 1.dp.toPx()
            )
        }

        fun drawSeries(data: List<Float>, color: Color, fillArea: Boolean) {
            if (data.size < 2) return
            val stepX = w / (data.size - 1).coerceAtLeast(1)
            val linePath = Path()
            val fillPath = Path()
            data.forEachIndexed { idx, value ->
                val x = idx * stepX
                val clamped = value.coerceIn(0f, 1f)
                val y = padTop + usableH * (1f - clamped)
                if (idx == 0) {
                    linePath.moveTo(x, y)
                    fillPath.moveTo(x, h - padBottom)
                    fillPath.lineTo(x, y)
                } else {
                    linePath.lineTo(x, y)
                    fillPath.lineTo(x, y)
                }
            }
            if (fillArea) {
                fillPath.lineTo(w, h - padBottom)
                fillPath.close()
                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            color.copy(alpha = if (colors.isDark) 0.28f else 0.18f),
                            Color.Transparent
                        ),
                        startY = padTop,
                        endY = h
                    )
                )
            }
            drawPath(
                path = linePath,
                color = color,
                style = Stroke(
                    width = 2.2.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )
            // Live tip dot
            val lastY = padTop + usableH * (1f - data.last().coerceIn(0f, 1f))
            drawCircle(color = color.copy(alpha = 0.35f), radius = 6.dp.toPx(), center = Offset(w - 2.dp.toPx(), lastY))
            drawCircle(color = color, radius = 3.dp.toPx(), center = Offset(w - 2.dp.toPx(), lastY))
        }

        drawSeries(secondarySeries, secondaryColor, fillArea = false)
        drawSeries(primarySeries, primaryColor, fillArea = true)
    }
}

@Composable
fun MultiAxisOscilloscope(
    historyX: List<Float>,
    historyY: List<Float>,
    historyZ: List<Float>,
    modifier: Modifier = Modifier
) {
    val colors = LocalTelemetryColors.current
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(140.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (colors.isDark) Color(0xFF070B13) else Color(0xFFF0F4FA))
            .border(1.dp, colors.cardBorder, RoundedCornerShape(14.dp))
    ) {
        val w = size.width
        val h = size.height
        val pad = 12.dp.toPx()
        val usableH = (h - pad * 2).coerceAtLeast(1f)

        // Grid
        for (i in 0..4) {
            val y = pad + usableH * (i / 4f)
            drawLine(
                color = colors.gridLine.copy(alpha = if (i == 2) 0.9f else 0.45f),
                start = Offset(0f, y),
                end = Offset(w, y),
                strokeWidth = if (i == 2) 1.2.dp.toPx() else 0.8.dp.toPx()
            )
        }
        for (i in 1..5) {
            val x = w * (i / 6f)
            drawLine(
                color = colors.gridLine.copy(alpha = 0.3f),
                start = Offset(x, 0f),
                end = Offset(x, h),
                strokeWidth = 0.8.dp.toPx()
            )
        }

        val allValues = historyX + historyY + historyZ
        val rawMin = allValues.minOrNull() ?: -1f
        val rawMax = allValues.maxOrNull() ?: 1f
        val span = (rawMax - rawMin).let { if (it < 0.1f) 2f else it * 1.15f }
        val mid = (rawMax + rawMin) / 2f
        val minVal = mid - span / 2f

        fun drawChannel(series: List<Float>, color: Color) {
            if (series.size < 2) return
            val stepX = (w - pad * 2) / (series.size - 1).coerceAtLeast(1)
            val path = Path()
            series.forEachIndexed { idx, value ->
                val x = pad + idx * stepX
                val norm = ((value - minVal) / span).coerceIn(0f, 1f)
                val y = pad + usableH * (1f - norm)
                if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            drawPath(
                path = path,
                color = color,
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }

        drawChannel(historyZ, colors.amber)
        drawChannel(historyY, colors.emerald)
        drawChannel(historyX, colors.cyan)
    }
}

@Composable
fun SpecRowItem(
    item: SpecItem,
    showDivider: Boolean,
    onCopy: (String, String) -> Unit
) {
    val colors = LocalTelemetryColors.current
    val accentColor = item.accent?.toColor()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCopy(item.label, item.value) }
            .padding(vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(0.45f)) {
                Text(
                    text = item.label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
                if (!item.detail.isNullOrBlank()) {
                    Text(
                        text = item.detail,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textMuted,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Row(
                modifier = Modifier.weight(0.55f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End
            ) {
                if (!item.badge.isNullOrBlank()) {
                    val badgeTint = accentColor ?: colors.cyan
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = badgeTint.copy(alpha = 0.14f),
                        border = BorderStroke(0.75.dp, badgeTint.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = item.badge,
                            style = MonoTypography.CodeTag,
                            color = badgeTint,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            maxLines = 1
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text(
                    text = item.value,
                    style = MonoTypography.MetricValue,
                    color = accentColor ?: colors.textPrimary,
                    textAlign = TextAlign.End,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.Rounded.ContentCopy,
                    contentDescription = "复制 ${item.label}",
                    tint = colors.textMuted.copy(alpha = 0.6f),
                    modifier = Modifier.size(13.dp)
                )
            }
        }
    }
    if (showDivider) {
        HorizontalDivider(
            thickness = 0.6.dp,
            color = colors.cardBorder.copy(alpha = 0.55f)
        )
    }
}

@Composable
fun SectionHeaderRow(
    title: String,
    subtitle: String? = null,
    icon: ImageVector,
    accentColor: Color,
    trailingBadge: String? = null
) {
    val colors = LocalTelemetryColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(accentColor.copy(alpha = 0.14f))
                .border(1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(11.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary,
                fontWeight = FontWeight.Bold
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (!trailingBadge.isNullOrBlank()) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = accentColor.copy(alpha = 0.14f),
                border = BorderStroke(0.75.dp, accentColor.copy(alpha = 0.35f))
            ) {
                Text(
                    text = trailingBadge,
                    style = MonoTypography.CodeTag,
                    color = accentColor,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
fun CategoryFilterStrip(
    categories: List<Pair<String, String>>,
    selectedId: String,
    accentColor: Color,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalTelemetryColors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        categories.forEach { (id, label) ->
            val selected = id == selectedId
            Surface(
                onClick = { onSelect(id) },
                shape = RoundedCornerShape(999.dp),
                color = if (selected) accentColor.copy(alpha = 0.18f) else colors.cardBackground,
                border = BorderStroke(
                    width = if (selected) 1.2.dp else 0.8.dp,
                    color = if (selected) accentColor else colors.cardBorder
                )
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                    color = if (selected) accentColor else colors.textSecondary,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                )
            }
        }
    }
}
