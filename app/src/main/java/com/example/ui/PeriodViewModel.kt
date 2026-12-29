package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.CyclePreferences
import com.example.data.PeriodEntryEntity
import com.example.data.PeriodRepository
import com.example.domain.CycleAnalytics
import com.example.domain.CycleCalculator
import com.example.domain.CycleDate
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppDestination {
    CALENDAR,
    ANALYTICS,
    HISTORY,
    SETTINGS
}

data class EntrySheetState(
    val initialDate: CycleDate,
    val initialDurationDays: Int,
    val initialNote: String,
    val existingEntry: PeriodEntryEntity?
)

data class PeriodUiState(
    val currentDestination: AppDestination = AppDestination.CALENDAR,
    val displayedMonth: CycleDate = CycleDate.today().firstDayOfMonth(),
    val selectedDate: CycleDate = CycleDate.today(),
    val today: CycleDate = CycleDate.today(),
    val entries: List<PeriodEntryEntity> = emptyList(),
    val preferences: CyclePreferences = CyclePreferences(),
    val analytics: CycleAnalytics = CycleCalculator.compute(
        entries = emptyList(),
        defaultCycleLengthDays = 28,
        defaultPeriodLengthDays = 5
    ),
    val entrySheet: EntrySheetState? = null,
    val isLoading: Boolean = true
)

class PeriodViewModel(
    private val repository: PeriodRepository
) : ViewModel() {

    private val currentDestination = MutableStateFlow(AppDestination.CALENDAR)
    private val displayedMonth = MutableStateFlow(CycleDate.today().firstDayOfMonth())
    private val selectedDate = MutableStateFlow(CycleDate.today())
    private val entrySheet = MutableStateFlow<EntrySheetState?>(null)
    private val isLoaded = MutableStateFlow(false)

    private val _snackbarMessages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarMessages: SharedFlow<String> = _snackbarMessages.asSharedFlow()

    val uiState: StateFlow<PeriodUiState> = combine(
        repository.entriesFlow,
        repository.preferencesFlow,
        currentDestination,
        displayedMonth,
        selectedDate
    ) { entries, prefs, destination, month, selected ->
        isLoaded.value = true
        val today = CycleDate.today()
        val analytics = CycleCalculator.compute(
            entries = entries,
            defaultCycleLengthDays = prefs.defaultCycleLengthDays,
            defaultPeriodLengthDays = prefs.defaultPeriodLengthDays,
            today = today
        )
        PeriodUiState(
            currentDestination = destination,
            displayedMonth = month,
            selectedDate = selected,
            today = today,
            entries = entries,
            preferences = prefs,
            analytics = analytics,
            entrySheet = entrySheet.value,
            isLoading = false
        )
    }.combine(entrySheet) { state, sheet ->
        state.copy(entrySheet = sheet)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PeriodUiState()
    )

    fun navigateTo(destination: AppDestination) {
        currentDestination.value = destination
    }

    fun selectDate(date: CycleDate) {
        selectedDate.value = date
        if (!date.isSameMonth(displayedMonth.value)) {
            displayedMonth.value = date.firstDayOfMonth()
        }
    }

    fun showPreviousMonth() {
        displayedMonth.value = displayedMonth.value.plusMonths(-1).firstDayOfMonth()
    }

    fun showNextMonth() {
        displayedMonth.value = displayedMonth.value.plusMonths(1).firstDayOfMonth()
    }

    fun goToToday() {
        val today = CycleDate.today()
        displayedMonth.value = today.firstDayOfMonth()
        selectedDate.value = today
    }

    fun quickMarkPeriodStart(date: CycleDate) {
        val state = uiState.value
        val existing = state.entries.firstOrNull { it.startDateEpochDay == date.toEpochDay() }
        if (existing != null) {
            openEntrySheet(date)
            return
        }
        viewModelScope.launch {
            repository.savePeriodStart(
                startEpochDay = date.toEpochDay(),
                durationDays = state.preferences.defaultPeriodLengthDays
            )
            _snackbarMessages.tryEmit("Period start saved for ${date.formatShortMonthDay()}")
        }
    }

    fun openEntrySheet(date: CycleDate = selectedDate.value) {
        val state = uiState.value
        val existing = state.entries.firstOrNull { it.startDateEpochDay == date.toEpochDay() }
        entrySheet.value = EntrySheetState(
            initialDate = date,
            initialDurationDays = existing?.durationDays ?: state.preferences.defaultPeriodLengthDays,
            initialNote = existing?.note.orEmpty(),
            existingEntry = existing
        )
    }

    fun openEditSheet(entry: PeriodEntryEntity) {
        val date = CycleDate.fromEpochDay(entry.startDateEpochDay)
        entrySheet.value = EntrySheetState(
            initialDate = date,
            initialDurationDays = entry.durationDays,
            initialNote = entry.note,
            existingEntry = entry
        )
    }

    fun dismissEntrySheet() {
        entrySheet.value = null
    }

    fun saveEntry(
        date: CycleDate,
        durationDays: Int,
        note: String,
        originalEntry: PeriodEntryEntity?
    ) {
        viewModelScope.launch {
            val newEpoch = date.toEpochDay()
            if (originalEntry != null && originalEntry.startDateEpochDay != newEpoch) {
                repository.deleteEntry(originalEntry)
            }
            repository.savePeriodStart(
                startEpochDay = newEpoch,
                durationDays = durationDays,
                note = note,
                existingId = if (originalEntry?.startDateEpochDay == newEpoch) originalEntry.id else null
            )
            selectedDate.value = date
            displayedMonth.value = date.firstDayOfMonth()
            entrySheet.value = null
            _snackbarMessages.tryEmit("Saved period starting ${date.formatShortMonthDay()}")
        }
    }

    fun removeStartDate(date: CycleDate) {
        viewModelScope.launch {
            repository.deleteByStartDate(date.toEpochDay())
            entrySheet.value = null
            _snackbarMessages.tryEmit("Removed ${date.formatShortMonthDay()}")
        }
    }

    fun deleteEntry(entry: PeriodEntryEntity) {
        val date = CycleDate.fromEpochDay(entry.startDateEpochDay)
        viewModelScope.launch {
            repository.deleteEntry(entry)
            entrySheet.value = null
            _snackbarMessages.tryEmit("Deleted ${date.formatShortMonthDay()}")
        }
    }

    fun updateDefaultCycleLength(days: Int) {
        viewModelScope.launch {
            repository.updateDefaultCycleLength(days)
        }
    }

    fun updateDefaultPeriodLength(days: Int) {
        viewModelScope.launch {
            repository.updateDefaultPeriodLength(days)
        }
    }

    fun updateWeekStartsOnMonday(startsOnMonday: Boolean) {
        viewModelScope.launch {
            repository.updateWeekStartsOnMonday(startsOnMonday)
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            repository.clearAllData()
            _snackbarMessages.tryEmit("All saved period dates cleared")
        }
    }

    class Factory(private val repository: PeriodRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(PeriodViewModel::class.java)) {
                return PeriodViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
