package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Loop
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.ConsistencyLevel
import com.example.domain.CycleAnalytics
import com.example.domain.CycleCalculator
import com.example.domain.CycleInterval
import com.example.ui.components.ConsistencyGaugeRing
import com.example.ui.components.CycleLengthTrendChart
import com.example.ui.components.PeriodDurationBarChart
import com.example.ui.theme.cycleColors
import java.util.Locale
import kotlin.math.abs

@Composable
fun AnalyticsScreen(
    analytics: CycleAnalytics,
    onLogPeriodClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cycleColors = MaterialTheme.cycleColors

    val (badgeColor, badgeContainer) = when (analytics.consistencyLevel) {
        ConsistencyLevel.VERY_REGULAR, ConsistencyLevel.REGULAR -> {
            cycleColors.regularBadge to cycleColors.regularBadgeContainer
        }
        ConsistencyLevel.MODERATE -> {
            cycleColors.moderateBadge to cycleColors.moderateBadgeContainer
        }
        ConsistencyLevel.VARIABLE -> {
            cycleColors.variableBadge to cycleColors.variableBadgeContainer
        }
        ConsistencyLevel.INSUFFICIENT_DATA -> {
            MaterialTheme.colorScheme.onSurfaceVariant to MaterialTheme.colorScheme.surfaceVariant
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            item {
                Column(modifier = Modifier.padding(horizontal = 4.dp)) {
                    Text(
                        text = "INSIGHTS",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = stringResource(R.string.analytics_title),
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = stringResource(R.string.analytics_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Consistency Score Hero Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    border = BorderStroke(1.dp, cycleColors.cardBorder)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(cycleColors.heroGradientTop, MaterialTheme.colorScheme.surface)
                                )
                            )
                            .padding(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(18.dp)
                        ) {
                            ConsistencyGaugeRing(
                                scorePercent = analytics.consistencyScorePercent,
                                accentColor = badgeColor,
                                size = 94.dp
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = badgeContainer
                                ) {
                                    Text(
                                        text = analytics.consistencyLevel.label,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = badgeColor,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Text(
                                    text = "Cycle consistency",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = analytics.consistencyLevel.summary,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // 2x2 Key Metrics Grid
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AnalyticsKpiCard(
                            icon = Icons.Rounded.Loop,
                            label = "Avg Cycle Length",
                            value = "${analytics.averageCycleLengthDays}",
                            unit = "days",
                            detail = if (analytics.isCycleAverageCalculated) {
                                String.format(Locale.US, "Exact: %.1f d", analytics.exactAverageCycleLength)
                            } else {
                                "Using default"
                            },
                            accentColor = cycleColors.periodStart,
                            modifier = Modifier.weight(1f)
                        )
                        AnalyticsKpiCard(
                            icon = Icons.Rounded.WaterDrop,
                            label = "Avg Duration",
                            value = "${analytics.averagePeriodDurationDays}",
                            unit = "days",
                            detail = if (analytics.isDurationAverageCalculated) {
                                String.format(Locale.US, "Exact: %.1f d", analytics.exactAveragePeriodDuration)
                            } else {
                                "Using default"
                            },
                            accentColor = cycleColors.estimatedAccent,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val rangeValue = if (analytics.shortestCycleDays != null && analytics.longestCycleDays != null) {
                            "${analytics.shortestCycleDays}–${analytics.longestCycleDays}"
                        } else {
                            "--"
                        }
                        val stdDevDetail = if (analytics.cycleStdDevDays != null && analytics.totalMeasuredCycles >= 2) {
                            String.format(Locale.US, "±%.1f d deviation", analytics.cycleStdDevDays)
                        } else {
                            "Need 2+ cycles"
                        }
                        AnalyticsKpiCard(
                            icon = Icons.Rounded.TrendingUp,
                            label = "Cycle Range",
                            value = rangeValue,
                            unit = if (rangeValue != "--") "days" else "",
                            detail = stdDevDetail,
                            accentColor = cycleColors.regularBadge,
                            modifier = Modifier.weight(1f)
                        )
                        val periodRange = if (analytics.shortestPeriodDays != null && analytics.longestPeriodDays != null) {
                            if (analytics.shortestPeriodDays == analytics.longestPeriodDays) {
                                "${analytics.shortestPeriodDays}"
                            } else {
                                "${analytics.shortestPeriodDays}–${analytics.longestPeriodDays}"
                            }
                        } else {
                            "--"
                        }
                        AnalyticsKpiCard(
                            icon = Icons.Rounded.CalendarMonth,
                            label = "Saved Periods",
                            value = "${analytics.totalLoggedPeriods}",
                            unit = if (analytics.totalLoggedPeriods == 1) "log" else "logs",
                            detail = if (periodRange != "--") "Span: $periodRange days" else "No entries yet",
                            accentColor = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            if (!analytics.hasEntries) {
                item {
                    AnalyticsEmptyCard(
                        title = "Start building your trends",
                        body = "Log your first period day to unlock personalized averages, consistency scoring, and cycle-length trend charts.",
                        buttonText = "Log Period Start",
                        onAction = onLogPeriodClick
                    )
                }
            } else {
                // Cycle Length Trend Chart
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, cycleColors.cardBorder),
                        tonalElevation = 1.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "Cycle Length Trend",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (analytics.intervals.isEmpty()) {
                                            "Log one more start date to chart your first cycle"
                                        } else {
                                            "Tap a month below to inspect variation"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Text(
                                        text = "${analytics.totalMeasuredCycles} cycles",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            if (analytics.intervals.isEmpty()) {
                                InlineNeedsDataBanner(
                                    text = "Your first period is logged. Once you add another period start date, the gap between them will appear here as your cycle trend.",
                                    onLogPeriodClick = onLogPeriodClick
                                )
                            } else {
                                CycleLengthTrendChart(
                                    intervals = analytics.intervals,
                                    averageCycleDays = analytics.exactAverageCycleLength
                                )
                            }
                        }
                    }
                }

                // Period Duration Bar Chart
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, cycleColors.cardBorder),
                        tonalElevation = 1.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "Period Duration",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Length of each logged period in days",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = "Avg ${analytics.averagePeriodDurationDays}d",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = cycleColors.periodStart
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            PeriodDurationBarChart(
                                points = analytics.durationPoints,
                                averageDurationDays = analytics.exactAveragePeriodDuration
                            )
                        }
                    }
                }

                // Recent Consistency Breakdown
                if (analytics.intervals.isNotEmpty()) {
                    item {
                        Text(
                            text = "Cycle-by-Cycle Comparison",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.large,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, cycleColors.cardBorder),
                            tonalElevation = 1.dp
                        ) {
                            val recentDesc = analytics.intervals.reversed().take(6)
                            Column(modifier = Modifier.fillMaxWidth()) {
                                recentDesc.forEachIndexed { index, interval ->
                                    CycleBreakdownRow(interval = interval)
                                    if (index < recentDesc.lastIndex) {
                                        HorizontalDivider(
                                            color = MaterialTheme.colorScheme.outlineVariant,
                                            modifier = Modifier.padding(horizontal = 16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AnalyticsKpiCard(
    icon: ImageVector,
    label: String,
    value: String,
    unit: String,
    detail: String,
    accentColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.cycleColors.cardBorder),
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (unit.isNotEmpty()) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = unit,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 5.dp)
                    )
                }
            }

            Text(
                text = detail,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun CycleBreakdownRow(interval: CycleInterval) {
    val cycleColors = MaterialTheme.cycleColors
    val isSteady = abs(interval.deltaFromAverage) <= 2.0
    val pillColor = if (isSteady) cycleColors.regularBadge else cycleColors.moderateBadge
    val pillBg = if (isSteady) cycleColors.regularBadgeContainer else cycleColors.moderateBadgeContainer

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "${interval.startDate.formatShortMonthDay()} → ${interval.endDate.formatShortMonthDay()}",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = if (interval.isWithinTypicalRange) "Typical range" else "Outside 21–35d range",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "${interval.lengthDays} days",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum"
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
            Surface(
                shape = CircleShape,
                color = pillBg
            ) {
                Text(
                    text = CycleCalculator.formatDelta(interval.deltaFromAverage),
                    style = MaterialTheme.typography.labelSmall,
                    color = pillColor,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun InlineNeedsDataBanner(
    text: String,
    onLogPeriodClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Rounded.CheckCircleOutline,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Button(
            onClick = onLogPeriodClick,
            shape = CircleShape,
            modifier = Modifier
                .height(48.dp)
                .testTag("analytics_add_more_button")
        ) {
            Text(
                text = "Log another start date",
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Composable
private fun AnalyticsEmptyCard(
    title: String,
    body: String,
    buttonText: String,
    onAction: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.cycleColors.cardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.cycleColors.periodRange),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Insights,
                    contentDescription = null,
                    tint = MaterialTheme.cycleColors.periodStart,
                    modifier = Modifier.size(28.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = onAction,
                shape = CircleShape,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("analytics_empty_log_button")
            ) {
                Text(text = buttonText, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
