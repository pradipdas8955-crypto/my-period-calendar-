package com.example

import com.example.data.PeriodEntryEntity
import com.example.domain.ConsistencyLevel
import com.example.domain.CycleCalculator
import com.example.domain.CycleDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CycleCalculatorTest {

    @Test
    fun cycleDateEpochRoundTripAndLeapYear() {
        val leapDay = CycleDate(2024, 2, 29)
        assertEquals(leapDay, CycleDate.fromEpochDay(leapDay.toEpochDay()))
        assertEquals(29, CycleDate.lengthOfMonth(2024, 2))
        assertEquals(28, CycleDate.lengthOfMonth(2026, 2))
        assertEquals(CycleDate(2024, 3, 1), leapDay.plusDays(1))
        assertEquals(CycleDate(2027, 1, 5), CycleDate(2026, 12, 29).plusDays(7))
    }

    @Test
    fun emptyEntriesUseDefaultsAndInsufficientConsistency() {
        val today = CycleDate(2026, 12, 29)
        val result = CycleCalculator.compute(
            entries = emptyList(),
            defaultCycleLengthDays = 29,
            defaultPeriodLengthDays = 4,
            today = today
        )

        assertFalse(result.hasEntries)
        assertEquals(29, result.averageCycleLengthDays)
        assertEquals(4, result.averagePeriodDurationDays)
        assertEquals(ConsistencyLevel.INSUFFICIENT_DATA, result.consistencyLevel)
        assertNull(result.consistencyScorePercent)
        assertNull(result.estimatedNextStartDate)
    }

    @Test
    fun regularCyclesComputeAccurateAverageDurationAndNextDate() {
        val d1 = CycleDate(2026, 9, 1)
        val d2 = CycleDate(2026, 9, 29)  // 28 days
        val d3 = CycleDate(2026, 10, 27) // 28 days
        val d4 = CycleDate(2026, 11, 25) // 29 days
        val today = CycleDate(2026, 12, 10)

        val entries = listOf(
            PeriodEntryEntity(id = 1, startDateEpochDay = d1.toEpochDay(), durationDays = 5),
            PeriodEntryEntity(id = 2, startDateEpochDay = d2.toEpochDay(), durationDays = 4),
            PeriodEntryEntity(id = 3, startDateEpochDay = d3.toEpochDay(), durationDays = 5),
            PeriodEntryEntity(id = 4, startDateEpochDay = d4.toEpochDay(), durationDays = 6)
        )

        val result = CycleCalculator.compute(
            entries = entries,
            defaultCycleLengthDays = 30,
            defaultPeriodLengthDays = 4,
            today = today
        )

        assertTrue(result.hasEntries)
        assertEquals(4, result.totalLoggedPeriods)
        assertEquals(3, result.totalMeasuredCycles)
        assertEquals(28, result.averageCycleLengthDays)
        assertEquals(5, result.averagePeriodDurationDays)
        assertEquals(28, result.shortestCycleDays)
        assertEquals(29, result.longestCycleDays)
        assertEquals(4, result.shortestPeriodDays)
        assertEquals(6, result.longestPeriodDays)
        assertEquals(ConsistencyLevel.VERY_REGULAR, result.consistencyLevel)
        assertNotNull(result.consistencyScorePercent)
        assertEquals(d4.plusDays(28), result.estimatedNextStartDate)
        assertEquals(16, result.currentCycleDay)
        assertTrue(result.loggedStartEpochDays.contains(d4.toEpochDay()))
        assertTrue(result.loggedPeriodEpochDays.contains(d4.plusDays(5).toEpochDay()))
        assertTrue(result.estimatedStartEpochDays.contains(d4.plusDays(28).toEpochDay()))
    }
}
