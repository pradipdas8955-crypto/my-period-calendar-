package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [PeriodEntryEntity::class],
    version = 1,
    exportSchema = false
)
abstract class PeriodDatabase : RoomDatabase() {
    abstract fun periodEntryDao(): PeriodEntryDao

    companion object {
        @Volatile
        private var instance: PeriodDatabase? = null

        fun getInstance(context: Context): PeriodDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    PeriodDatabase::class.java,
                    "period_calendar.db"
                ).build().also { instance = it }
            }
        }
    }
}
