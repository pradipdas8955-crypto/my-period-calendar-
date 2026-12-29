package com.example.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "period_entries",
    indices = [Index(value = ["startDateEpochDay"], unique = true)]
)
data class PeriodEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val startDateEpochDay: Long,
    val durationDays: Int,
    val note: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)
