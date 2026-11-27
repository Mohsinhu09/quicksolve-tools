package com.example.calculators

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Calendar
import java.util.Locale
import kotlin.math.abs

sealed class CalcResult<out T> {
    data class Success<T>(val data: T) : CalcResult<T>()
    data class Error(val message: String) : CalcResult<Nothing>()
}

object NumberFormatters {
    private val usSymbols = DecimalFormatSymbols(Locale.US)

    fun formatDecimal(value: Double, maxFractionDigits: Int = 2): String {
        if (value.isNaN() || value.isInfinite()) return "—"
        val pattern = if (maxFractionDigits <= 0) {
            "#,##0"
        } else {
            "#,##0." + "#".repeat(maxFractionDigits)
        }
        val df = DecimalFormat(pattern, usSymbols)
        val cleaned = if (abs(value) < 1e-12) 0.0 else value
        return df.format(cleaned)
    }

    fun formatFixed(value: Double, fractionDigits: Int = 2): String {
        if (value.isNaN() || value.isInfinite()) return "—"
        val pattern = if (fractionDigits <= 0) {
            "#,##0"
        } else {
            "#,##0." + "0".repeat(fractionDigits)
        }
        val df = DecimalFormat(pattern, usSymbols)
        val cleaned = if (abs(value) < 1e-12) 0.0 else value
        return df.format(cleaned)
    }

    fun formatCurrency(value: Double): String {
        return "$" + formatFixed(value, 2)
    }

    fun formatInteger(value: Long): String {
        val df = DecimalFormat("#,##0", usSymbols)
        return df.format(value)
    }
}

/**
 * Pure Kotlin Gregorian calendar date that works identically across all Android API levels (24+).
 */
data class SimpleDate(
    val year: Int,
    val month: Int,
    val day: Int,
) : Comparable<SimpleDate> {

    override fun compareTo(other: SimpleDate): Int {
        if (year != other.year) return year.compareTo(other.year)
        if (month != other.month) return month.compareTo(other.month)
        return day.compareTo(other.day)
    }

    /**
     * Howard Hinnant's civil-to-days algorithm (days since 1970-01-01).
     */
    fun toEpochDay(): Long {
        val y = year.toLong() - if (month <= 2) 1L else 0L
        val era = (if (y >= 0) y else y - 399L) / 400L
        val yoe = y - era * 400L
        val m = month.toLong()
        val doy = (153L * (m + (if (m > 2) -3L else 9L)) + 2L) / 5L + day.toLong() - 1L
        val doe = yoe * 365L + yoe / 4L - yoe / 100L + doy
        return era * 146097L + doe - 719468L
    }

    /**
     * Day of week: 0 = Sunday, 1 = Monday, ..., 6 = Saturday.
     */
    fun dayOfWeekIndex(): Int {
        // 1970-01-01 was Thursday (4)
        val mod = ((toEpochDay() + 4L) % 7L + 7L) % 7L
        return mod.toInt()
    }

    fun dayOfWeekName(): String = DAY_NAMES[dayOfWeekIndex()]

    fun isWeekend(): Boolean {
        val dow = dayOfWeekIndex()
        return dow == 0 || dow == 6
    }

    fun formatted(): String = "${MONTH_SHORT[month - 1]} $day, $year"

    fun isoFormatted(): String =
        "%04d-%02d-%02d".format(Locale.US, year, month, day)

    fun plusDays(daysToAdd: Long): SimpleDate = fromEpochDay(toEpochDay() + daysToAdd)

    fun plusMonths(monthsToAdd: Int): SimpleDate {
        val totalMonths = year * 12L + (month - 1) + monthsToAdd.toLong()
        val newYear = Math.floorDiv(totalMonths, 12L).toInt()
        val newMonth = Math.floorMod(totalMonths, 12L).toInt() + 1
        val clampedDay = day.coerceAtMost(daysInMonth(newYear, newMonth))
        return SimpleDate(newYear, newMonth, clampedDay)
    }

    fun plusYears(yearsToAdd: Int): SimpleDate {
        val newYear = year + yearsToAdd
        val clampedDay = day.coerceAtMost(daysInMonth(newYear, month))
        return SimpleDate(newYear, month, clampedDay)
    }

    companion object {
        private val DAY_NAMES = listOf(
            "Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"
        )
        private val MONTH_SHORT = listOf(
            "Jan", "Feb", "Mar", "Apr", "May", "Jun",
            "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
        )

        fun today(): SimpleDate {
            val cal = Calendar.getInstance()
            return SimpleDate(
                year = cal.get(Calendar.YEAR),
                month = cal.get(Calendar.MONTH) + 1,
                day = cal.get(Calendar.DAY_OF_MONTH),
            )
        }

        fun isLeapYear(year: Int): Boolean {
            return (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)
        }

        fun daysInMonth(year: Int, month: Int): Int {
            return when (month) {
                1, 3, 5, 7, 8, 10, 12 -> 31
                4, 6, 9, 11 -> 30
                2 -> if (isLeapYear(year)) 29 else 28
                else -> 0
            }
        }

        fun validate(year: Int, month: Int, day: Int, label: String = "Date"): CalcResult<SimpleDate> {
            if (year !in 1900..2100) {
                return CalcResult.Error("$label year must be between 1900 and 2100.")
            }
            if (month !in 1..12) {
                return CalcResult.Error("$label month must be between 1 and 12.")
            }
            val maxDay = daysInMonth(year, month)
            if (day !in 1..maxDay) {
                return CalcResult.Error("$label day must be between 1 and $maxDay for ${MONTH_SHORT[month - 1]} $year.")
            }
            return CalcResult.Success(SimpleDate(year, month, day))
        }

        fun fromEpochDay(epochDay: Long): SimpleDate {
            val z = epochDay + 719468L
            val era = (if (z >= 0) z else z - 146096L) / 146097L
            val doe = z - era * 146097L
            val yoe = (doe - doe / 1460L + doe / 36524L - doe / 146096L) / 365L
            val y = yoe + era * 400L
            val doy = doe - (365L * yoe + yoe / 4L - yoe / 100L)
            val mp = (5L * doy + 2L) / 153L
            val d = doy - (153L * mp + 2L) / 5L + 1L
            val m = mp + if (mp < 10) 3L else -9L
            val finalYear = y + if (m <= 2) 1L else 0L
            return SimpleDate(finalYear.toInt(), m.toInt(), d.toInt())
        }

        fun periodBetween(start: SimpleDate, end: SimpleDate): Triple<Int, Int, Int> {
            val (from, to) = if (start <= end) start to end else end to start
            var years = to.year - from.year
            if (from.plusYears(years) > to) {
                years -= 1
            }
            val afterYears = from.plusYears(years)
            var months = (to.year - afterYears.year) * 12 + (to.month - afterYears.month)
            if (afterYears.plusMonths(months) > to) {
                months -= 1
            }
            val afterMonths = afterYears.plusMonths(months)
            val days = (to.toEpochDay() - afterMonths.toEpochDay()).toInt()
            return Triple(years, months, days)
        }
    }
}
