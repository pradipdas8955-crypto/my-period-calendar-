package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.periodSettingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "period_calendar_preferences"
)

data class CyclePreferences(
    val defaultCycleLengthDays: Int = 28,
    val defaultPeriodLengthDays: Int = 5,
    val weekStartsOnMonday: Boolean = false
)

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val DEFAULT_CYCLE_LENGTH = intPreferencesKey("default_cycle_length_days")
        val DEFAULT_PERIOD_LENGTH = intPreferencesKey("default_period_length_days")
        val WEEK_STARTS_ON_MONDAY = booleanPreferencesKey("week_starts_on_monday")
    }

    val preferencesFlow: Flow<CyclePreferences> = context.periodSettingsDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            CyclePreferences(
                defaultCycleLengthDays = (prefs[Keys.DEFAULT_CYCLE_LENGTH] ?: 28).coerceIn(18, 45),
                defaultPeriodLengthDays = (prefs[Keys.DEFAULT_PERIOD_LENGTH] ?: 5).coerceIn(1, 10),
                weekStartsOnMonday = prefs[Keys.WEEK_STARTS_ON_MONDAY] ?: false
            )
        }

    suspend fun setDefaultCycleLength(days: Int) {
        context.periodSettingsDataStore.edit { prefs ->
            prefs[Keys.DEFAULT_CYCLE_LENGTH] = days.coerceIn(18, 45)
        }
    }

    suspend fun setDefaultPeriodLength(days: Int) {
        context.periodSettingsDataStore.edit { prefs ->
            prefs[Keys.DEFAULT_PERIOD_LENGTH] = days.coerceIn(1, 10)
        }
    }

    suspend fun setWeekStartsOnMonday(startsOnMonday: Boolean) {
        context.periodSettingsDataStore.edit { prefs ->
            prefs[Keys.WEEK_STARTS_ON_MONDAY] = startsOnMonday
        }
    }

    suspend fun resetDefaults() {
        context.periodSettingsDataStore.edit { prefs ->
            prefs.clear()
        }
    }
}
