package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EditCalendar
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.domain.CycleAnalytics
import com.example.domain.CycleDate
import com.example.ui.PeriodUiState
import com.example.ui.components.CycleCalendarCard
import com.example.ui.theme.cycleColors

@Composable
fun CalendarScreen(
    state: PeriodUiState,
    onSelectDate: (CycleDate) -> Unit,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onGoToToday: () -> Unit,
    onQuickMarkStart: (CycleDate) -> Unit,
    onOpenEntrySheet: (CycleDate) -> Unit,
    onOpenAnalytics: () -> Unit,
    modifier: Modifier = Modifier
) {
    val analytics = state.analytics
    val selectedEpoch = state.selectedDate.toEpochDay()
    val isSelectedStart = analytics.loggedStartEpochDays.contains(selectedEpoch)
    val isSelectedPeriod = analytics.loggedPeriodEpochDays.contains(selectedEpoch)
    val isSelectedEstimated = analytics.estimatedPeriodEpochDays.contains(selectedEpoch)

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
            // App Title Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        Text(
                            text = "MY CYCLE",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    if (analytics.hasEntries && analytics.currentCycleDay != null) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.cycleColors.periodRange
                        ) {
                            Text(
                                text = "Day ${analytics.currentCycleDay}",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = MaterialTheme.cycleColors.onPeriodRange,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // Personal Greeting Card
            item {
                CreatorGreetingCard()
            }

            // Hero Prediction / Welcome Card
            item {
                if (analytics.hasEntries) {
                    NextPeriodHeroCard(
                        analytics = analytics,
                        onOpenAnalytics = onOpenAnalytics
                    )
                } else {
                    WelcomeHeroCard(
                        onLogFirstPeriod = { onOpenEntrySheet(state.selectedDate) }
                    )
                }
            }

            // Monthly Calendar
            item {
                CycleCalendarCard(
                    displayedMonth = state.displayedMonth,
                    selectedDate = state.selectedDate,
                    today = state.today,
                    analytics = analytics,
                    weekStartsOnMonday = state.preferences.weekStartsOnMonday,
                    onSelectDate = onSelectDate,
                    onPrevMonth = onPrevMonth,
                    onNextMonth = onNextMonth,
                    onGoToToday = onGoToToday
                )
            }

            // Selected Day Action Card
            item {
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    SelectedDayActionCard(
                        selectedDate = state.selectedDate,
                        isToday = state.selectedDate == state.today,
                        isStart = isSelectedStart,
                        isPeriodDay = isSelectedPeriod,
                        isEstimatedDay = isSelectedEstimated,
                        onQuickMarkStart = { onQuickMarkStart(state.selectedDate) },
                        onOpenEntrySheet = { onOpenEntrySheet(state.selectedDate) }
                    )
                }
            }
        }
    }
}

@Composable
private fun CreatorGreetingCard() {
    val cycleColors = MaterialTheme.cycleColors

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("creator_greeting_card"),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, cycleColors.cardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(cycleColors.periodRange),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Favorite,
                    contentDescription = null,
                    tint = cycleColors.periodStart,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = stringResource(R.string.greeting_creator),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(R.string.greeting_creator_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun WelcomeHeroCard(
    onLogFirstPeriod: () -> Unit
) {
    val cycleColors = MaterialTheme.cycleColors
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_welcome_blossom)
    } else {
        null
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, cycleColors.cardBorder),
        tonalElevation = 1.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(cycleColors.heroGradientTop, MaterialTheme.colorScheme.surface)
                        )
                    )
            ) {
                AsyncImage(
                    model = R.drawable.img_welcome_blossom,
                    contentDescription = stringResource(R.string.cd_welcome_illustration),
                    placeholder = previewPainter,
                    error = previewPainter,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 7.5f),
                    contentScale = ContentScale.Crop
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Text(
                    text = stringResource(R.string.hero_welcome_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.hero_welcome_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = onLogFirstPeriod,
                    shape = CircleShape,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("welcome_log_period_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WaterDrop,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Select first day",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun NextPeriodHeroCard(
    analytics: CycleAnalytics,
    onOpenAnalytics: () -> Unit
) {
    val cycleColors = MaterialTheme.cycleColors
    val daysUntil = analytics.daysUntilNextPeriod ?: 0
    val nextStart = analytics.estimatedNextStartDate
    val headlineText = when {
        daysUntil > 1 -> "In $daysUntil days"
        daysUntil == 1 -> "Tomorrow"
        daysUntil == 0 -> "Expected today"
        daysUntil == -1 -> "1 day late"
        else -> "${-daysUntil} days late"
    }

    val statusSubtext = when {
        nextStart != null && analytics.estimatedWindowStart != null && analytics.estimatedWindowEnd != null -> {
            "Window ${analytics.estimatedWindowStart.formatShortMonthDay()} – ${analytics.estimatedWindowEnd.formatCompactRangeEnd(analytics.estimatedWindowStart)}"
        }
        else -> ""
    }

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
                        colors = listOf(cycleColors.heroGradientTop, cycleColors.heroGradientBottom)
                    )
                )
                .padding(20.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.hero_next_estimated).uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WaterDrop,
                                contentDescription = null,
                                tint = cycleColors.periodStart,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = analytics.consistencyLevel.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = headlineText,
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                if (nextStart != null) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${nextStart.formatMonthDayYear()}  ·  $statusSubtext",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Quick cycle summary pills
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MiniStatPill(
                        label = "Avg cycle",
                        value = "${analytics.averageCycleLengthDays} days",
                        sublabel = if (analytics.isCycleAverageCalculated) "Calculated" else "Default",
                        modifier = Modifier.weight(1f)
                    )
                    MiniStatPill(
                        label = "Avg period",
                        value = "${analytics.averagePeriodDurationDays} days",
                        sublabel = "${analytics.totalLoggedPeriods} logged",
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = onOpenAnalytics,
                        modifier = Modifier.testTag("hero_view_analytics_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Insights,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "View analytics",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniStatPill(
    label: String,
    value: String,
    sublabel: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, MaterialTheme.cycleColors.cardBorder)
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum"
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = sublabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun SelectedDayActionCard(
    selectedDate: CycleDate,
    isToday: Boolean,
    isStart: Boolean,
    isPeriodDay: Boolean,
    isEstimatedDay: Boolean,
    onQuickMarkStart: () -> Unit,
    onOpenEntrySheet: () -> Unit
) {
    val cycleColors = MaterialTheme.cycleColors
    val badgeText = when {
        isStart -> "Period start logged"
        isPeriodDay -> "Logged period day"
        isEstimatedDay -> "Estimated period day"
        isToday -> "Today"
        else -> "Selected date"
    }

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
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = badgeText.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isStart || isPeriodDay) cycleColors.periodStart else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = selectedDate.formatWeekdayDate(),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                if (isStart) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = cycleColors.periodStart,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            if (isStart) {
                OutlinedButton(
                    onClick = onOpenEntrySheet,
                    shape = CircleShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("selected_day_edit_button"),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EditCalendar,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Edit duration or remove",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onQuickMarkStart,
                        shape = CircleShape,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("selected_day_mark_start_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AddCircleOutline,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.action_mark_start),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    OutlinedButton(
                        onClick = onOpenEntrySheet,
                        shape = CircleShape,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("selected_day_details_button")
                    ) {
                        Text(
                            text = "Details",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}
