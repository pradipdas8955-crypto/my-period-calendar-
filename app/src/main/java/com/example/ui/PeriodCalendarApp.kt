package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.components.PeriodEntrySheet
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.cycleColors

private data class NavItemSpec(
    val destination: AppDestination,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val navItems = listOf(
    NavItemSpec(
        destination = AppDestination.CALENDAR,
        labelRes = R.string.nav_calendar,
        selectedIcon = Icons.Rounded.CalendarMonth,
        unselectedIcon = Icons.Outlined.CalendarMonth,
        testTag = "nav_calendar"
    ),
    NavItemSpec(
        destination = AppDestination.ANALYTICS,
        labelRes = R.string.nav_analytics,
        selectedIcon = Icons.Rounded.Insights,
        unselectedIcon = Icons.Outlined.Insights,
        testTag = "nav_analytics"
    ),
    NavItemSpec(
        destination = AppDestination.HISTORY,
        labelRes = R.string.nav_history,
        selectedIcon = Icons.Rounded.History,
        unselectedIcon = Icons.Outlined.History,
        testTag = "nav_history"
    ),
    NavItemSpec(
        destination = AppDestination.SETTINGS,
        labelRes = R.string.nav_settings,
        selectedIcon = Icons.Rounded.Settings,
        unselectedIcon = Icons.Outlined.Settings,
        testTag = "nav_settings"
    )
)

@Composable
fun PeriodCalendarApp(
    viewModel: PeriodViewModel
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.snackbarMessages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    // Handle system back from secondary tabs back to Calendar
    BackHandler(enabled = state.currentDestination != AppDestination.CALENDAR) {
        viewModel.navigateTo(AppDestination.CALENDAR)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 840.dp
        val showFab = state.currentDestination != AppDestination.SETTINGS

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp
                    ) {
                        navItems.forEach { item ->
                            val selected = state.currentDestination == item.destination
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.navigateTo(item.destination) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = stringResource(item.labelRes)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(item.labelRes),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.cycleColors.periodStart,
                                    selectedTextColor = MaterialTheme.cycleColors.periodStart,
                                    indicatorColor = MaterialTheme.cycleColors.periodRange,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }
            },
            floatingActionButton = {
                if (showFab) {
                    ExtendedFloatingActionButton(
                        onClick = { viewModel.openEntrySheet(state.selectedDate) },
                        icon = {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null
                            )
                        },
                        text = {
                            Text(
                                text = stringResource(R.string.action_log_period),
                                style = MaterialTheme.typography.labelLarge
                            )
                        },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.testTag("log_period_fab")
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets(0, 0, 0, 0))
                    ) {
                        navItems.forEach { item ->
                            val selected = state.currentDestination == item.destination
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.navigateTo(item.destination) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = stringResource(item.labelRes)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(item.labelRes),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.cycleColors.periodStart,
                                    selectedTextColor = MaterialTheme.cycleColors.periodStart,
                                    indicatorColor = MaterialTheme.cycleColors.periodRange,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    Crossfade(
                        targetState = state.currentDestination,
                        label = "destination_crossfade"
                    ) { destination ->
                        when (destination) {
                            AppDestination.CALENDAR -> CalendarScreen(
                                state = state,
                                onSelectDate = viewModel::selectDate,
                                onPrevMonth = viewModel::showPreviousMonth,
                                onNextMonth = viewModel::showNextMonth,
                                onGoToToday = viewModel::goToToday,
                                onQuickMarkStart = viewModel::quickMarkPeriodStart,
                                onOpenEntrySheet = viewModel::openEntrySheet,
                                onOpenAnalytics = { viewModel.navigateTo(AppDestination.ANALYTICS) }
                            )
                            AppDestination.ANALYTICS -> AnalyticsScreen(
                                analytics = state.analytics,
                                onLogPeriodClick = { viewModel.openEntrySheet(state.today) }
                            )
                            AppDestination.HISTORY -> HistoryScreen(
                                analytics = state.analytics,
                                onEditEntry = viewModel::openEditSheet,
                                onDeleteEntry = viewModel::deleteEntry,
                                onLogPeriodClick = { viewModel.openEntrySheet(state.today) }
                            )
                            AppDestination.SETTINGS -> SettingsScreen(
                                preferences = state.preferences,
                                totalSavedEntries = state.entries.size,
                                onUpdateDefaultCycleLength = viewModel::updateDefaultCycleLength,
                                onUpdateDefaultPeriodLength = viewModel::updateDefaultPeriodLength,
                                onUpdateWeekStartsOnMonday = viewModel::updateWeekStartsOnMonday,
                                onClearAllData = viewModel::clearAllData
                            )
                        }
                    }
                }
            }
        }
    }

    state.entrySheet?.let { sheetState ->
        PeriodEntrySheet(
            sheetState = sheetState,
            onDismiss = viewModel::dismissEntrySheet,
            onSave = viewModel::saveEntry,
            onDelete = viewModel::deleteEntry
        )
    }
}
