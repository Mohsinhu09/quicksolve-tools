package com.example.calculators

data class AgeOutput(
    val years: Int,
    val months: Int,
    val days: Int,
    val totalMonths: Long,
    val totalWeeks: Long,
    val remainingWeekDays: Long,
    val totalDays: Long,
    val totalHours: Long,
    val daysUntilNextBirthday: Long,
    val nextBirthdayDate: SimpleDate,
    val nextBirthdayDayOfWeek: String,
    val birthDayOfWeek: String,
)

object AgeCalculator {
    fun calculate(birthDate: SimpleDate, targetDate: SimpleDate): CalcResult<AgeOutput> {
        if (birthDate > targetDate) {
            return CalcResult.Error("Date of birth cannot be after the target date.")
        }

        val (years, months, days) = SimpleDate.periodBetween(birthDate, targetDate)
        val totalDays = targetDate.toEpochDay() - birthDate.toEpochDay()
        val totalMonths = years.toLong() * 12L + months.toLong()
        val totalWeeks = totalDays / 7L
        val remainingWeekDays = totalDays % 7L
        val totalHours = totalDays * 24L

        val nextBirthday = computeNextBirthday(birthDate, targetDate)
        val daysUntilNextBirthday = nextBirthday.toEpochDay() - targetDate.toEpochDay()

        return CalcResult.Success(
            AgeOutput(
                years = years,
                months = months,
                days = days,
                totalMonths = totalMonths,
                totalWeeks = totalWeeks,
                remainingWeekDays = remainingWeekDays,
                totalDays = totalDays,
                totalHours = totalHours,
                daysUntilNextBirthday = daysUntilNextBirthday,
                nextBirthdayDate = nextBirthday,
                nextBirthdayDayOfWeek = nextBirthday.dayOfWeekName(),
                birthDayOfWeek = birthDate.dayOfWeekName(),
            )
        )
    }

    private fun computeNextBirthday(birthDate: SimpleDate, targetDate: SimpleDate): SimpleDate {
        fun birthdayInYear(year: Int): SimpleDate {
            val day = if (birthDate.month == 2 && birthDate.day == 29 && !SimpleDate.isLeapYear(year)) {
                28
            } else {
                birthDate.day
            }
            return SimpleDate(year, birthDate.month, day)
        }

        val thisYearBday = birthdayInYear(targetDate.year)
        return if (thisYearBday >= targetDate) {
            thisYearBday
        } else {
            birthdayInYear(targetDate.year + 1)
        }
    }
}

data class DateDiffOutput(
    val years: Int,
    val months: Int,
    val days: Int,
    val totalDays: Long,
    val totalWeeks: Long,
    val remainingDays: Long,
    val businessDays: Long,
    val weekendDays: Long,
    val startDayOfWeek: String,
    val endDayOfWeek: String,
    val isReversed: Boolean,
)

data class DateShiftOutput(
    val resultDate: SimpleDate,
    val dayOfWeek: String,
    val daysDifferenceFromBase: Long,
)

object DateCalculator {
    fun calculateDifference(
        startDate: SimpleDate,
        endDate: SimpleDate,
        includeEndDate: Boolean = false,
    ): CalcResult<DateDiffOutput> {
        val isReversed = endDate < startDate
        val (from, to) = if (isReversed) endDate to startDate else startDate to endDate

        val adjustedTo = if (includeEndDate) to.plusDays(1) else to
        val (years, months, days) = SimpleDate.periodBetween(from, adjustedTo)
        val totalDays = adjustedTo.toEpochDay() - from.toEpochDay()
        val totalWeeks = totalDays / 7L
        val remainingDays = totalDays % 7L

        // Efficient O(1) business day counting
        val businessDays = countWeekdaysBetween(from, adjustedTo)
        val weekendDays = totalDays - businessDays

        return CalcResult.Success(
            DateDiffOutput(
                years = years,
                months = months,
                days = days,
                totalDays = totalDays,
                totalWeeks = totalWeeks,
                remainingDays = remainingDays,
                businessDays = businessDays,
                weekendDays = weekendDays,
                startDayOfWeek = startDate.dayOfWeekName(),
                endDayOfWeek = endDate.dayOfWeekName(),
                isReversed = isReversed,
            )
        )
    }

    fun addOrSubtract(
        baseDate: SimpleDate,
        years: Int,
        months: Int,
        weeks: Int,
        days: Int,
        isAdd: Boolean,
    ): CalcResult<DateShiftOutput> {
        if (years < 0 || months < 0 || weeks < 0 || days < 0) {
            return CalcResult.Error("Offset values cannot be negative. Choose Add or Subtract instead.")
        }
        if (years > 500 || months > 6000 || weeks > 26000 || days > 200000) {
            return CalcResult.Error("Please enter a smaller date offset.")
        }
        val sign = if (isAdd) 1 else -1
        val shifted = baseDate
            .plusYears(years * sign)
            .plusMonths(months * sign)
            .plusDays((weeks.toLong() * 7L + days.toLong()) * sign)

        if (shifted.year !in 1800..2200) {
            return CalcResult.Error("Resulting date is outside the supported range (1800–2200).")
        }

        return CalcResult.Success(
            DateShiftOutput(
                resultDate = shifted,
                dayOfWeek = shifted.dayOfWeekName(),
                daysDifferenceFromBase = shifted.toEpochDay() - baseDate.toEpochDay(),
            )
        )
    }

    private fun countWeekdaysBetween(fromInclusive: SimpleDate, toExclusive: SimpleDate): Long {
        val total = toExclusive.toEpochDay() - fromInclusive.toEpochDay()
        if (total <= 0) return 0L
        val fullWeeks = total / 7L
        val remainder = (total % 7L).toInt()
        var weekdays = fullWeeks * 5L
        val startDow = fromInclusive.dayOfWeekIndex()
        for (i in 0 until remainder) {
            val dow = (startDow + i) % 7
            if (dow != 0 && dow != 6) {
                weekdays += 1L
            }
        }
        return weekdays
    }
}
