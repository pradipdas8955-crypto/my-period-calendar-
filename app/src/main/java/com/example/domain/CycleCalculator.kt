package com.example.domain

import com.example.data.PeriodEntryEntity
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sqrt

enum class ConsistencyLevel(val label: String, val summary: String) {
    INSUFFICIENT_DATA(
        label = "Building baseline",
        summary = "Log at least 2 period start dates to measure cycle consistency and trends."
    ),
    VERY_REGULAR(
        label = "Very regular",
        summary = "Your cycle lengths stay tightly clustered within a very steady rhythm."
    ),
    REGULAR(
        label = "Regular",
        summary = "Minor shifts of a couple days are typical and well within a steady pattern."
    ),
    MODERATE(
        label = "Slightly varied",
        summary = "Your cycle fluctuates moderately — tracking more months sharpens estimates."
    ),
    VARIABLE(
        label = "Variable",
        summary = "Your recorded cycles span a wider range, so predictions include a broader window."
    )
}

data class CycleInterval(
    val startDate: CycleDate,
    val endDate: CycleDate,
    val lengthDays: Int,
    val deltaFromAverage: Double,
    val isWithinTypicalRange: Boolean
)

data class PeriodDurationPoint(
    val startDate: CycleDate,
    val durationDays: Int,
    val deltaFromAverage: Double
)

data class PeriodHistoryItem(
    val entry: PeriodEntryEntity,
    val startDate: CycleDate,
    val endDate: CycleDate,
    val cycleLengthDays: Int?, // Days from this start to the next recorded start
    val isLatest: Boolean
)

data class CycleAnalytics(
    val today: CycleDate,
    val hasEntries: Boolean,
    val totalLoggedPeriods: Int,
    val totalMeasuredCycles: Int,
    val averageCycleLengthDays: Int,
    val exactAverageCycleLength: Double,
    val isCycleAverageCalculated: Boolean,
    val shortestCycleDays: Int?,
    val longestCycleDays: Int?,
    val cycleStdDevDays: Double?,
    val maxVariationDays: Int?,
    val averagePeriodDurationDays: Int,
    val exactAveragePeriodDuration: Double,
    val isDurationAverageCalculated: Boolean,
    val shortestPeriodDays: Int?,
    val longestPeriodDays: Int?,
    val consistencyLevel: ConsistencyLevel,
    val consistencyScorePercent: Int?,
    val latestStartDate: CycleDate?,
    val currentCycleDay: Int?,
    val estimatedNextStartDate: CycleDate?,
    val estimatedNextEndDate: CycleDate?,
    val estimatedWindowStart: CycleDate?,
    val estimatedWindowEnd: CycleDate?,
    val daysUntilNextPeriod: Int?,
    val intervals: List<CycleInterval>,
    val durationPoints: List<PeriodDurationPoint>,
    val historyItems: List<PeriodHistoryItem>,
    val loggedStartEpochDays: Set<Long>,
    val loggedPeriodEpochDays: Set<Long>,
    val estimatedStartEpochDays: Set<Long>,
    val estimatedPeriodEpochDays: Set<Long>
)

object CycleCalculator {
    const val TYPICAL_MIN_CYCLE = 21
    const val TYPICAL_MAX_CYCLE = 35
    private const val MAX_REASONABLE_CYCLE_GAP = 90

    fun compute(
        entries: List<PeriodEntryEntity>,
        defaultCycleLengthDays: Int,
        defaultPeriodLengthDays: Int,
        today: CycleDate = CycleDate.today()
    ): CycleAnalytics {
        val sortedAsc = entries.sortedBy { it.startDateEpochDay }
        val startDatesAsc = sortedAsc.map { CycleDate.fromEpochDay(it.startDateEpochDay) }

        val loggedStarts = sortedAsc.map { it.startDateEpochDay }.toSet()
        val loggedDays = mutableSetOf<Long>()
        sortedAsc.forEach { entry ->
            val safeDuration = entry.durationDays.coerceIn(1, 14)
            for (offset in 0 until safeDuration) {
                loggedDays.add(entry.startDateEpochDay + offset)
            }
        }

        // Compute raw gaps between consecutive period starts (ignore extreme gaps > 90d as missed logs)
        val rawIntervals = mutableListOf<Triple<CycleDate, CycleDate, Int>>()
        for (i in 0 until sortedAsc.size - 1) {
            val fromDate = startDatesAsc[i]
            val toDate = startDatesAsc[i + 1]
            val gap = fromDate.daysUntil(toDate)
            if (gap in 14..MAX_REASONABLE_CYCLE_GAP) {
                rawIntervals.add(Triple(fromDate, toDate, gap))
            }
        }

        val hasCalculatedCycle = rawIntervals.isNotEmpty()
        val exactAvgCycle = if (hasCalculatedCycle) {
            rawIntervals.map { it.third }.average()
        } else {
            defaultCycleLengthDays.toDouble()
        }
        val roundedAvgCycle = exactAvgCycle.roundToInt().coerceIn(18, 45)

        val intervals = rawIntervals.map { (from, to, len) ->
            CycleInterval(
                startDate = from,
                endDate = to,
                lengthDays = len,
                deltaFromAverage = len - exactAvgCycle,
                isWithinTypicalRange = len in TYPICAL_MIN_CYCLE..TYPICAL_MAX_CYCLE
            )
        }

        val shortestCycle = rawIntervals.minOfOrNull { it.third }
        val longestCycle = rawIntervals.maxOfOrNull { it.third }
        val maxVariation = if (shortestCycle != null && longestCycle != null) {
            longestCycle - shortestCycle
        } else {
            null
        }

        val stdDev = if (rawIntervals.size >= 2) {
            val variance = rawIntervals
                .map { (it.third - exactAvgCycle).pow(2) }
                .average()
            sqrt(variance)
        } else if (rawIntervals.size == 1) {
            0.0
        } else {
            null
        }

        val (consistencyLevel, consistencyScore) = evaluateConsistency(rawIntervals.size, stdDev, maxVariation)

        val hasCalculatedDuration = sortedAsc.isNotEmpty()
        val exactAvgDuration = if (hasCalculatedDuration) {
            sortedAsc.map { it.durationDays.coerceIn(1, 14) }.average()
        } else {
            defaultPeriodLengthDays.toDouble()
        }
        val roundedAvgDuration = exactAvgDuration.roundToInt().coerceIn(1, 14)
        val shortestPeriod = sortedAsc.minOfOrNull { it.durationDays.coerceIn(1, 14) }
        val longestPeriod = sortedAsc.maxOfOrNull { it.durationDays.coerceIn(1, 14) }

        val durationPoints = sortedAsc.map { entry ->
            val dur = entry.durationDays.coerceIn(1, 14)
            PeriodDurationPoint(
                startDate = CycleDate.fromEpochDay(entry.startDateEpochDay),
                durationDays = dur,
                deltaFromAverage = dur - exactAvgDuration
            )
        }

        // Latest logged period and next estimated period date
        val latestDate = startDatesAsc.lastOrNull()
        val currentCycleDay = latestDate?.let { latest ->
            val elapsed = latest.daysUntil(today)
            if (elapsed >= 0) elapsed + 1 else null
        }

        val estimatedNextStart = latestDate?.plusDays(roundedAvgCycle)
        val estimatedNextEnd = estimatedNextStart?.plusDays(roundedAvgDuration - 1)
        val uncertaintyMargin = when {
            stdDev == null -> 2
            stdDev <= 1.5 -> 1
            stdDev <= 3.5 -> 2
            else -> 4
        }
        val windowStart = estimatedNextStart?.minusDays(uncertaintyMargin)
        val windowEnd = estimatedNextStart?.plusDays(uncertaintyMargin)
        val daysUntilNext = estimatedNextStart?.let { today.daysUntil(it) }

        // Project the next 3 future cycles onto the calendar for forward browsing
        val estimatedStarts = mutableSetOf<Long>()
        val estimatedDays = mutableSetOf<Long>()
        if (latestDate != null) {
            for (cycleOffset in 1..3) {
                val projStart = latestDate.plusDays(roundedAvgCycle * cycleOffset)
                val projStartEpoch = projStart.toEpochDay()
                if (!loggedStarts.contains(projStartEpoch)) {
                    estimatedStarts.add(projStartEpoch)
                }
                for (d in 0 until roundedAvgDuration) {
                    val epoch = projStartEpoch + d
                    if (!loggedDays.contains(epoch)) {
                        estimatedDays.add(epoch)
                    }
                }
            }
        }

        // History items newest first, paired with the gap to the subsequent period start
        val historyItems = sortedAsc.mapIndexed { index, entry ->
            val start = startDatesAsc[index]
            val end = start.plusDays(entry.durationDays.coerceIn(1, 14) - 1)
            val gapAfter = if (index < sortedAsc.size - 1) {
                val diff = start.daysUntil(startDatesAsc[index + 1])
                if (diff in 14..MAX_REASONABLE_CYCLE_GAP) diff else null
            } else {
                null
            }
            PeriodHistoryItem(
                entry = entry,
                startDate = start,
                endDate = end,
                cycleLengthDays = gapAfter,
                isLatest = index == sortedAsc.lastIndex
            )
        }.reversed()

        return CycleAnalytics(
            today = today,
            hasEntries = sortedAsc.isNotEmpty(),
            totalLoggedPeriods = sortedAsc.size,
            totalMeasuredCycles = rawIntervals.size,
            averageCycleLengthDays = roundedAvgCycle,
            exactAverageCycleLength = exactAvgCycle,
            isCycleAverageCalculated = hasCalculatedCycle,
            shortestCycleDays = shortestCycle,
            longestCycleDays = longestCycle,
            cycleStdDevDays = stdDev,
            maxVariationDays = maxVariation,
            averagePeriodDurationDays = roundedAvgDuration,
            exactAveragePeriodDuration = exactAvgDuration,
            isDurationAverageCalculated = hasCalculatedDuration,
            shortestPeriodDays = shortestPeriod,
            longestPeriodDays = longestPeriod,
            consistencyLevel = consistencyLevel,
            consistencyScorePercent = consistencyScore,
            latestStartDate = latestDate,
            currentCycleDay = currentCycleDay,
            estimatedNextStartDate = estimatedNextStart,
            estimatedNextEndDate = estimatedNextEnd,
            estimatedWindowStart = windowStart,
            estimatedWindowEnd = windowEnd,
            daysUntilNextPeriod = daysUntilNext,
            intervals = intervals,
            durationPoints = durationPoints,
            historyItems = historyItems,
            loggedStartEpochDays = loggedStarts,
            loggedPeriodEpochDays = loggedDays,
            estimatedStartEpochDays = estimatedStarts,
            estimatedPeriodEpochDays = estimatedDays
        )
    }

    private fun evaluateConsistency(
        measuredCycles: Int,
        stdDev: Double?,
        maxVariation: Int?
    ): Pair<ConsistencyLevel, Int?> {
        if (measuredCycles < 1 || stdDev == null) {
            return ConsistencyLevel.INSUFFICIENT_DATA to null
        }
        if (measuredCycles == 1) {
            return ConsistencyLevel.INSUFFICIENT_DATA to null
        }
        val spread = maxVariation ?: 0
        // Smooth regularity score from 100 down toward 25 based on standard deviation
        val score = (100.0 - (stdDev * 11.5)).roundToInt().coerceIn(25, 100)
        val level = when {
            stdDev <= 1.5 && spread <= 4 -> ConsistencyLevel.VERY_REGULAR
            stdDev <= 3.0 && spread <= 7 -> ConsistencyLevel.REGULAR
            stdDev <= 5.0 -> ConsistencyLevel.MODERATE
            else -> ConsistencyLevel.VARIABLE
        }
        return level to score
    }

    fun formatDelta(delta: Double): String {
        val rounded = delta.roundToInt()
        return when {
            rounded == 0 && abs(delta) < 0.5 -> "On average"
            rounded > 0 -> "+${rounded}d vs avg"
            else -> "${rounded}d vs avg"
        }
    }
}
