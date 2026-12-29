package com.example.data

import kotlinx.coroutines.flow.Flow

class PeriodRepository(
    private val dao: PeriodEntryDao,
    private val preferencesRepository: UserPreferencesRepository
) {
    val entriesFlow: Flow<List<PeriodEntryEntity>> = dao.observeAllEntries()
    val preferencesFlow: Flow<CyclePreferences> = preferencesRepository.preferencesFlow

    suspend fun savePeriodStart(
        startEpochDay: Long,
        durationDays: Int,
        note: String = "",
        existingId: Long? = null
    ) {
        val existingByDate = dao.getByStartDate(startEpochDay)
        val entry = PeriodEntryEntity(
            id = existingId ?: existingByDate?.id ?: 0L,
            startDateEpochDay = startEpochDay,
            durationDays = durationDays.coerceIn(1, 14),
            note = note.trim(),
            createdAtMillis = existingByDate?.createdAtMillis ?: System.currentTimeMillis()
        )
        dao.upsertEntry(entry)
    }

    suspend fun deleteEntry(entry: PeriodEntryEntity) {
        dao.deleteEntry(entry)
    }

    suspend fun deleteByStartDate(startEpochDay: Long) {
        dao.deleteByStartDate(startEpochDay)
    }

    suspend fun updateDefaultCycleLength(days: Int) {
        preferencesRepository.setDefaultCycleLength(days)
    }

    suspend fun updateDefaultPeriodLength(days: Int) {
        preferencesRepository.setDefaultPeriodLength(days)
    }

    suspend fun updateWeekStartsOnMonday(startsOnMonday: Boolean) {
        preferencesRepository.setWeekStartsOnMonday(startsOnMonday)
    }

    suspend fun clearAllData() {
        dao.clearAll()
    }
}
