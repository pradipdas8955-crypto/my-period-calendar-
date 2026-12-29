package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.CycleCalculator
import com.example.domain.CycleInterval
import com.example.domain.PeriodDurationPoint
import com.example.ui.theme.cycleColors
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

@Composable
fun ConsistencyGaugeRing(
    scorePercent: Int?,
    accentColor: Color,
    size: Dp = 84.dp,
    modifier: Modifier = Modifier
) {
    val trackColor = MaterialTheme.colorScheme.outlineVariant
    val targetSweep = if (scorePercent != null) (scorePercent / 100f).coerceIn(0.05f, 1f) else 0f
    val animatedFraction by animateFloatAsState(
        targetValue = targetSweep,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "consistency_gauge"
    )

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 8.dp.toPx()
            val inset = strokeWidth / 2f
            val arcSize = Size(this.size.width - strokeWidth, this.size.height - strokeWidth)
            drawArc(
                color = trackColor,
                startAngle = 140f,
                sweepAngle = 260f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
            if (animatedFraction > 0f) {
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(accentColor.copy(alpha = 0.7f), accentColor, accentColor)
                    ),
                    startAngle = 140f,
                    sweepAngle = 260f * animatedFraction,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = if (scorePercent != null) "$scorePercent" else "--",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontFeatureSettings = "tnum"
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = if (scorePercent != null) "score" else "ready",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun CycleLengthTrendChart(
    intervals: List<CycleInterval>,
    averageCycleDays: Double,
    modifier: Modifier = Modifier
) {
    if (intervals.isEmpty()) return

    val displayed = remember(intervals) { intervals.takeLast(8) }
    var selectedIndex by remember(displayed) { mutableIntStateOf(displayed.lastIndex) }
    val selectedInterval = displayed.getOrNull(selectedIndex.coerceIn(0, displayed.lastIndex))

    val cycleColors = MaterialTheme.cycleColors
    val scheme = MaterialTheme.colorScheme

    val minVal = remember(displayed, averageCycleDays) {
        val rawMin = min(displayed.minOf { it.lengthDays }.toDouble(), CycleCalculator.TYPICAL_MIN_CYCLE.toDouble())
        (min(rawMin, averageCycleDays) - 3).coerceAtLeast(14.0).toFloat()
    }
    val maxVal = remember(displayed, averageCycleDays) {
        val rawMax = max(displayed.maxOf { it.lengthDays }.toDouble(), CycleCalculator.TYPICAL_MAX_CYCLE.toDouble())
        (max(rawMax, averageCycleDays) + 3).toFloat()
    }
    val valueSpan = (maxVal - minVal).coerceAtLeast(10f)

    Column(modifier = modifier.fillMaxWidth()) {
        // Selected cycle callout header
        if (selectedInterval != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(scheme.surfaceVariant.copy(alpha = 0.7f))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "${selectedInterval.startDate.formatShortMonthDay()} → ${selectedInterval.endDate.formatShortMonthDay()}",
                        style = MaterialTheme.typography.labelLarge,
                        color = scheme.onSurface
                    )
                    Text(
                        text = if (selectedInterval.isWithinTypicalRange) {
                            "Within typical 21–35 day range"
                        } else {
                            "Outside typical 21–35 day range"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${selectedInterval.lengthDays} days",
                        style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                        color = scheme.primary
                    )
                    Text(
                        text = CycleCalculator.formatDelta(selectedInterval.deltaFromAverage),
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }

        // Chart canvas area
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(176.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val topPad = 14.dp.toPx()
                val bottomPad = 14.dp.toPx()
                val leftPad = 32.dp.toPx()
                val rightPad = 12.dp.toPx()
                val chartW = (size.width - leftPad - rightPad).coerceAtLeast(1f)
                val chartH = (size.height - topPad - bottomPad).coerceAtLeast(1f)

                fun yFor(value: Float): Float {
                    val norm = ((value - minVal) / valueSpan).coerceIn(0f, 1f)
                    return topPad + chartH * (1f - norm)
                }

                // Typical 21–35 day shaded reference band
                val typicalTop = yFor(CycleCalculator.TYPICAL_MAX_CYCLE.toFloat())
                val typicalBottom = yFor(CycleCalculator.TYPICAL_MIN_CYCLE.toFloat())
                drawRoundRect(
                    color = cycleColors.chartNormalBand,
                    topLeft = Offset(leftPad, typicalTop),
                    size = Size(chartW, (typicalBottom - typicalTop).coerceAtLeast(0f)),
                    cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
                )

                // Dashed average cycle line
                val avgY = yFor(averageCycleDays.toFloat())
                drawLine(
                    color = cycleColors.periodStart.copy(alpha = 0.7f),
                    start = Offset(leftPad, avgY),
                    end = Offset(leftPad + chartW, avgY),
                    strokeWidth = 1.6.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                )

                // Data point x/y positions
                val count = displayed.size
                val points = displayed.mapIndexed { idx, interval ->
                    val x = if (count == 1) {
                        leftPad + chartW / 2f
                    } else {
                        leftPad + (chartW * idx / (count - 1).toFloat())
                    }
                    Offset(x, yFor(interval.lengthDays.toFloat()))
                }

                // Soft vertical guide bars under points
                points.forEachIndexed { idx, pt ->
                    val isSel = idx == selectedIndex
                    val barColor = if (isSel) {
                        cycleColors.periodStart.copy(alpha = 0.18f)
                    } else {
                        scheme.outlineVariant.copy(alpha = 0.45f)
                    }
                    drawLine(
                        color = barColor,
                        start = Offset(pt.x, topPad + chartH),
                        end = Offset(pt.x, pt.y),
                        strokeWidth = if (isSel) 14.dp.toPx() else 6.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }

                // Connecting trend line
                if (points.size >= 2) {
                    val path = Path().apply {
                        moveTo(points.first().x, points.first().y)
                        for (i in 1 until points.size) {
                            val prev = points[i - 1]
                            val curr = points[i]
                            val midX = (prev.x + curr.x) / 2f
                            cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
                        }
                    }
                    drawPath(
                        path = path,
                        color = cycleColors.periodStart,
                        style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                // Node dots
                points.forEachIndexed { idx, pt ->
                    val isSel = idx == selectedIndex
                    val outerRadius = if (isSel) 8.dp.toPx() else 5.dp.toPx()
                    drawCircle(
                        color = scheme.surface,
                        radius = outerRadius + 2.dp.toPx(),
                        center = pt
                    )
                    drawCircle(
                        color = if (isSel) cycleColors.periodStart else cycleColors.estimatedAccent,
                        radius = outerRadius,
                        center = pt
                    )
                    if (isSel) {
                        drawCircle(
                            color = scheme.surface,
                            radius = 3.dp.toPx(),
                            center = pt
                        )
                    }
                }
            }

            // Y-axis reference labels
            Column(
                modifier = Modifier
                    .width(28.dp)
                    .height(176.dp)
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = "${maxVal.roundToInt()}",
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    color = scheme.onSurfaceVariant
                )
                Text(
                    text = "${averageCycleDays.roundToInt()}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = cycleColors.periodStart
                )
                Text(
                    text = "${minVal.roundToInt()}",
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    color = scheme.onSurfaceVariant
                )
            }
        }

        // Interactive X-axis month chips (min 48dp touch height)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 24.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            displayed.forEachIndexed { idx, interval ->
                val isSel = idx == selectedIndex
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(role = Role.Button) { selectedIndex = idx },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${interval.lengthDays}d",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                fontFeatureSettings = "tnum"
                            ),
                            color = if (isSel) cycleColors.periodStart else scheme.onSurface
                        )
                        Text(
                            text = interval.endDate.formatShortMonth(),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = if (isSel) scheme.onSurface else scheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SmallLegendDot(color = cycleColors.periodStart, text = "Cycle avg (${averageCycleDays.roundToInt()}d)")
            SmallLegendDot(color = cycleColors.regularBadgeContainer, text = "Typical 21–35d band")
        }
    }
}

@Composable
fun PeriodDurationBarChart(
    points: List<PeriodDurationPoint>,
    averageDurationDays: Double,
    modifier: Modifier = Modifier
) {
    if (points.isEmpty()) return
    val displayed = remember(points) { points.takeLast(8) }
    val cycleColors = MaterialTheme.cycleColors
    val scheme = MaterialTheme.colorScheme
    val maxDuration = remember(displayed, averageDurationDays) {
        max(displayed.maxOf { it.durationDays }.toDouble(), max(averageDurationDays, 7.0)).toFloat() + 1f
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            displayed.forEach { point ->
                val heightFraction = (point.durationDays / maxDuration).coerceIn(0.12f, 1f)
                val barColor = if (point.durationDays >= averageDurationDays) {
                    cycleColors.periodStart
                } else {
                    cycleColors.estimatedAccent
                }
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    Text(
                        text = "${point.durationDays}d",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = scheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.68f)
                            .height((90.dp * heightFraction))
                            .clip(RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp, bottomStart = 4.dp, bottomEnd = 4.dp))
                            .background(barColor.copy(alpha = 0.88f))
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = point.startDate.formatShortMonth(),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = scheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun SmallLegendDot(color: Color, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
