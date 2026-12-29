package com.example.domain

import java.util.Calendar

/**
 * Timezone-safe, API 24+ calendar date using exact proleptic Gregorian epoch days.
 * Avoids java.time desugaring requirements while staying DST-proof and deterministic.
 */
data class CycleDate(
    val year: Int,
    val month: Int, // 1..12
    val day: Int    // 1..31
) : Comparable<CycleDate> {

    /** Days since 1970-01-01 (Howard Hinnant's civil-to-days algorithm). */
    fun toEpochDay(): Long {
        val y = year.toLong() - if (month <= 2) 1L else 0L
        val era = (if (y >= 0) y else y - 399L) / 400L
        val yoe = y - era * 400L
        val m = month.toLong()
        val d = day.toLong()
        val doy = (153L * (m + if (m > 2) -3L else 9L) + 2L) / 5L + d - 1L
        val doe = yoe * 365L + yoe / 4L - yoe / 100L + doy
        return era * 146097L + doe - 719468L
    }

    fun plusDays(days: Int): CycleDate = fromEpochDay(toEpochDay() + days.toLong())

    fun minusDays(days: Int): CycleDate = plusDays(-days)

    fun daysUntil(other: CycleDate): Int = (other.toEpochDay() - toEpochDay()).toInt()

    /** Day of week: 0 = Sunday, 1 = Monday, ..., 6 = Saturday. */
    fun dayOfWeekIndex(): Int {
        val raw = ((toEpochDay() + 4L) % 7L).toInt()
        return if (raw < 0) raw + 7 else raw
    }

    fun firstDayOfMonth(): CycleDate = CycleDate(year, month, 1)

    fun plusMonths(deltaMonths: Int): CycleDate {
        val total = year * 12 + (month - 1) + deltaMonths
        val newYear = Math.floorDiv(total, 12)
        val newMonth = Math.floorMod(total, 12) + 1
        val maxDay = lengthOfMonth(newYear, newMonth)
        return CycleDate(newYear, newMonth, minOf(day, maxDay))
    }

    fun isSameMonth(other: CycleDate): Boolean = year == other.year && month == other.month

    fun formatShortMonthDay(): String = "${MONTH_SHORT[month - 1]} $day"

    fun formatMonthDayYear(): String = "${MONTH_SHORT[month - 1]} $day, $year"

    fun formatFullMonthYear(): String = "${MONTH_FULL[month - 1]} $year"

    fun formatShortMonth(): String = MONTH_SHORT[month - 1]

    fun formatCompactRangeEnd(start: CycleDate): String =
        if (start.month == month && start.year == year) {
            "$day"
        } else {
            "${MONTH_SHORT[month - 1]} $day"
        }

    fun formatWeekdayDate(): String =
        "${WEEKDAY_FULL[dayOfWeekIndex()]}, ${MONTH_FULL[month - 1]} $day"

    override fun compareTo(other: CycleDate): Int = toEpochDay().compareTo(other.toEpochDay())

    companion object {
        private val MONTH_SHORT = arrayOf(
            "Jan", "Feb", "Mar", "Apr", "May", "Jun",
            "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
        )
        private val MONTH_FULL = arrayOf(
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
        )
        private val WEEKDAY_FULL = arrayOf(
            "Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"
        )
        val WEEKDAY_LABELS_SUNDAY_FIRST = listOf("S", "M", "T", "W", "T", "F", "S")
        val WEEKDAY_LABELS_MONDAY_FIRST = listOf("M", "T", "W", "T", "F", "S", "S")

        fun today(): CycleDate {
            val cal = Calendar.getInstance()
            return CycleDate(
                year = cal.get(Calendar.YEAR),
                month = cal.get(Calendar.MONTH) + 1,
                day = cal.get(Calendar.DAY_OF_MONTH)
            )
        }

        fun isLeapYear(year: Int): Boolean =
            (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)

        fun lengthOfMonth(year: Int, month: Int): Int = when (month) {
            1, 3, 5, 7, 8, 10, 12 -> 31
            4, 6, 9, 11 -> 30
            2 -> if (isLeapYear(year)) 29 else 28
            else -> 30
        }

        /** Howard Hinnant's days-to-civil algorithm. */
        fun fromEpochDay(epochDay: Long): CycleDate {
            val z = epochDay + 719468L
            val era = (if (z >= 0) z else z - 146096L) / 146097L
            val doe = z - era * 146097L
            val yoe = (doe - doe / 1460L + doe / 36524L - doe / 146096L) / 365L
            val y = yoe + era * 400L
            val doy = doe - (365L * yoe + yoe / 4L - yoe / 100L)
            val mp = (5L * doy + 2L) / 153L
            val d = doy - (153L * mp + 2L) / 5L + 1L
            val m = mp + if (mp < 10L) 3L else -9L
            val finalYear = y + if (m <= 2L) 1L else 0L
            return CycleDate(finalYear.toInt(), m.toInt(), d.toInt())
        }
    }
}
