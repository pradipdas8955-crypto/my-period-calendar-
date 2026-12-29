package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PeriodEntryDao {
    @Query("SELECT * FROM period_entries ORDER BY startDateEpochDay ASC")
    fun observeAllEntries(): Flow<List<PeriodEntryEntity>>

    @Query("SELECT * FROM period_entries WHERE startDateEpochDay = :epochDay LIMIT 1")
    suspend fun getByStartDate(epochDay: Long): PeriodEntryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEntry(entry: PeriodEntryEntity)

    @Delete
    suspend fun deleteEntry(entry: PeriodEntryEntity)

    @Query("DELETE FROM period_entries WHERE startDateEpochDay = :epochDay")
    suspend fun deleteByStartDate(epochDay: Long)

    @Query("DELETE FROM period_entries")
    suspend fun clearAll()
}
