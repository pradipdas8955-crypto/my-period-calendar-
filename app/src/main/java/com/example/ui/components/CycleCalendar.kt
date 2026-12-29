package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.CycleAnalytics
import com.example.domain.CycleDate
import com.example.ui.theme.cycleColors

@Composable
fun CycleCalendarCard(
    displayedMonth: CycleDate,
    selectedDate: CycleDate,
    today: CycleDate,
    analytics: CycleAnalytics,
    weekStartsOnMonday: Boolean,
    onSelectDate: (CycleDate) -> Unit,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onGoToToday: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cycleColors = MaterialTheme.cycleColors
    val isCurrentMonth = displayedMonth.isSameMonth(today)
    val weekdayLabels = if (weekStartsOnMonday) {
        CycleDate.WEEKDAY_LABELS_MONDAY_FIRST
    } else {
        CycleDate.WEEKDAY_LABELS_SUNDAY_FIRST
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, cycleColors.cardBorder),
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 18.dp)
        ) {
            // Month navigation header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onPrevMonth,
                    modifier = Modifier.testTag("calendar_prev_month_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                        contentDescription = stringResource(R.string.action_prev_month),
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = displayedMonth.formatFullMonthYear(),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (!isCurrentMonth) {
                        TextButton(
                            onClick = onGoToToday,
                            modifier = Modifier.testTag("calendar_today_button")
                        ) {
                            Text(
                                text = stringResource(R.string.action_today),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                IconButton(
                    onClick = onNextMonth,
                    modifier = Modifier.testTag("calendar_next_month_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = stringResource(R.string.action_next_month),
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Weekday labels
            Row(modifier = Modifier.fillMaxWidth()) {
                weekdayLabels.forEach { label ->
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Animated month grid
            AnimatedContent(
                targetState = displayedMonth,
                transitionSpec = {
                    val direction = if (targetState > initialState) 1 else -1
                    (slideInHorizontally { width -> direction * (width / 5) } + fadeIn()) togetherWith
                        (slideOutHorizontally { width -> -direction * (width / 5) } + fadeOut())
                },
                label = "month_grid_transition"
            ) { month ->
                MonthGrid(
                    month = month,
                    selectedDate = selectedDate,
                    today = today,
                    analytics = analytics,
                    weekStartsOnMonday = weekStartsOnMonday,
                    onSelectDate = onSelectDate
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Compact visual legend
            CalendarLegend()
        }
    }
}

@Composable
private fun MonthGrid(
    month: CycleDate,
    selectedDate: CycleDate,
    today: CycleDate,
    analytics: CycleAnalytics,
    weekStartsOnMonday: Boolean,
    onSelectDate: (CycleDate) -> Unit
) {
    val weeks = remember(month.year, month.month, weekStartsOnMonday) {
        buildMonthWeeks(month.year, month.month, weekStartsOnMonday)
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        weeks.forEach { week ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                week.forEachIndexed { colIndex, date ->
                    if (date == null) {
                        Spacer(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                        )
                    } else {
                        val epoch = date.toEpochDay()
                        val isStart = analytics.loggedStartEpochDays.contains(epoch)
                        val isLoggedPeriod = analytics.loggedPeriodEpochDays.contains(epoch)
                        val isEstimatedStart = analytics.estimatedStartEpochDays.contains(epoch)
                        val isEstimatedPeriod = analytics.estimatedPeriodEpochDays.contains(epoch)
                        val isPrevLogged = analytics.loggedPeriodEpochDays.contains(epoch - 1)
                        val isNextLogged = analytics.loggedPeriodEpochDays.contains(epoch + 1)
                        val isPrevEstimated = analytics.estimatedPeriodEpochDays.contains(epoch - 1)
                        val isNextEstimated = analytics.estimatedPeriodEpochDays.contains(epoch + 1)

                        val isSelected = date == selectedDate
                        val isToday = date == today

                        CalendarDayCell(
                            date = date,
                            isToday = isToday,
                            isSelected = isSelected,
                            isStart = isStart,
                            isLoggedPeriod = isLoggedPeriod,
                            isEstimatedStart = isEstimatedStart,
                            isEstimatedPeriod = isEstimatedPeriod,
                            connectLeftLogged = isLoggedPeriod && isPrevLogged && colIndex > 0,
                            connectRightLogged = isLoggedPeriod && isNextLogged && colIndex < 6,
                            connectLeftEst = isEstimatedPeriod && isPrevEstimated && colIndex > 0,
                            connectRightEst = isEstimatedPeriod && isNextEstimated && colIndex < 6,
                            onClick = { onSelectDate(date) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarDayCell(
    date: CycleDate,
    isToday: Boolean,
    isSelected: Boolean,
    isStart: Boolean,
    isLoggedPeriod: Boolean,
    isEstimatedStart: Boolean,
    isEstimatedPeriod: Boolean,
    connectLeftLogged: Boolean,
    connectRightLogged: Boolean,
    connectLeftEst: Boolean,
    connectRightEst: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cycleColors = MaterialTheme.cycleColors
    val scheme = MaterialTheme.colorScheme

    val semanticLabel = buildString {
        append(date.formatWeekdayDate())
        if (isToday) append(", Today")
        if (isStart) append(", Period start")
        else if (isLoggedPeriod) append(", Period day")
        else if (isEstimatedStart) append(", Estimated next period start")
        else if (isEstimatedPeriod) append(", Estimated period day")
    }

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .semantics {
                contentDescription = semanticLabel
                selected = isSelected
            }
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        // Connected capsule backdrop for multi-day period or estimated period
        if (isLoggedPeriod || isEstimatedPeriod) {
            val fillColor = if (isLoggedPeriod) cycleColors.periodRange else cycleColors.estimatedFill
            val connectLeft = if (isLoggedPeriod) connectLeftLogged else connectLeftEst
            val connectRight = if (isLoggedPeriod) connectRightLogged else connectRightEst
            Canvas(modifier = Modifier.fillMaxSize()) {
                val barHeight = size.height * 0.78f
                val top = (size.height - barHeight) / 2f
                val left = if (connectLeft) 0f else size.width * 0.11f
                val right = if (connectRight) size.width else size.width * 0.89f
                val radius = barHeight / 2f

                // Draw rounded pill, then square off connected edges cleanly
                drawRoundRect(
                    color = fillColor,
                    topLeft = Offset(left, top),
                    size = Size(right - left, barHeight),
                    cornerRadius = CornerRadius(radius, radius)
                )
                if (connectLeft) {
                    drawRect(
                        color = fillColor,
                        topLeft = Offset(0f, top),
                        size = Size(size.width * 0.5f, barHeight)
                    )
                }
                if (connectRight) {
                    drawRect(
                        color = fillColor,
                        topLeft = Offset(size.width * 0.5f, top),
                        size = Size(size.width * 0.5f, barHeight)
                    )
                }
            }
        }

        // Start / estimated / today / selection circle indicator
        val circleColor = when {
            isStart -> cycleColors.periodStart
            else -> Color.Transparent
        }
        val selectionColor = if (isSelected) {
            if (isStart) scheme.onBackground else scheme.primary
        } else {
            Color.Transparent
        }

        Canvas(modifier = Modifier.fillMaxSize()) {
            val innerRadius = size.minDimension * 0.39f
            if (circleColor != Color.Transparent) {
                drawCircle(
                    color = circleColor,
                    radius = innerRadius,
                    center = center
                )
            }
            if (isEstimatedStart && !isLoggedPeriod) {
                drawCircle(
                    color = cycleColors.estimatedAccent,
                    radius = innerRadius,
                    center = center,
                    style = Stroke(
                        width = 1.8.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                    )
                )
            }
            if (isToday && !isStart) {
                drawCircle(
                    color = cycleColors.todayRing,
                    radius = innerRadius,
                    center = center,
                    style = Stroke(width = 1.6.dp.toPx())
                )
            }
            if (isSelected) {
                drawCircle(
                    color = selectionColor,
                    radius = size.minDimension * 0.45f,
                    center = center,
                    style = Stroke(width = 1.8.dp.toPx())
                )
            }
        }

        val textColor = when {
            isStart -> cycleColors.onPeriodStart
            isLoggedPeriod -> cycleColors.onPeriodRange
            isEstimatedStart -> cycleColors.onEstimated
            isEstimatedPeriod -> cycleColors.onEstimated
            isToday -> cycleColors.todayRing
            else -> scheme.onSurface
        }

        val fontWeight = when {
            isStart || isToday || isSelected || isEstimatedStart -> FontWeight.Bold
            isLoggedPeriod -> FontWeight.SemiBold
            else -> FontWeight.Medium
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = date.day.toString(),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = fontWeight,
                    fontSize = 14.sp,
                    fontFeatureSettings = "tnum"
                ),
                color = textColor,
                textAlign = TextAlign.Center
            )
            if (isStart) {
                Spacer(modifier = Modifier.height(1.dp))
                Box(
                    modifier = Modifier
                        .size(4.dp)
                        .clip(CircleShape)
                        .background(cycleColors.onPeriodStart.copy(alpha = 0.85f))
                )
            }
        }
    }
}

@Composable
private fun CalendarLegend() {
    val cycleColors = MaterialTheme.cycleColors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        LegendItem(
            label = stringResource(R.string.legend_start),
            indicator = {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(cycleColors.periodStart)
                )
            }
        )
        LegendItem(
            label = stringResource(R.string.legend_period),
            indicator = {
                Box(
                    modifier = Modifier
                        .width(16.dp)
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(cycleColors.periodRange)
                )
            }
        )
        LegendItem(
            label = stringResource(R.string.legend_estimated),
            indicator = {
                Canvas(modifier = Modifier.size(11.dp)) {
                    drawCircle(
                        color = cycleColors.estimatedAccent,
                        radius = size.minDimension / 2f - 1.dp.toPx(),
                        style = Stroke(
                            width = 1.4.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 4f), 0f)
                        )
                    )
                }
            }
        )
        LegendItem(
            label = stringResource(R.string.legend_today),
            indicator = {
                Canvas(modifier = Modifier.size(11.dp)) {
                    drawCircle(
                        color = cycleColors.todayRing,
                        radius = size.minDimension / 2f - 1.dp.toPx(),
                        style = Stroke(width = 1.5.dp.toPx())
                    )
                }
            }
        )
    }
}

@Composable
private fun LegendItem(
    label: String,
    indicator: @Composable () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        indicator()
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun buildMonthWeeks(
    year: Int,
    month: Int,
    weekStartsOnMonday: Boolean
): List<List<CycleDate?>> {
    val first = CycleDate(year, month, 1)
    val daysInMonth = CycleDate.lengthOfMonth(year, month)
    val firstDayOfWeek = first.dayOfWeekIndex() // 0 = Sun..6 = Sat
    val leadingBlanks = if (weekStartsOnMonday) {
        (firstDayOfWeek + 6) % 7
    } else {
        firstDayOfWeek
    }

    val cells = mutableListOf<CycleDate?>()
    repeat(leadingBlanks) { cells.add(null) }
    for (day in 1..daysInMonth) {
        cells.add(CycleDate(year, month, day))
    }
    while (cells.size % 7 != 0) {
        cells.add(null)
    }
    return cells.chunked(7)
}
