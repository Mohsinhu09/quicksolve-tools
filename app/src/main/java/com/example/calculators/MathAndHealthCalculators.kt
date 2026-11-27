package com.example.calculators

import kotlin.math.abs

enum class PercentageMode(val title: String, val subtitle: String) {
    PERCENT_OF_VALUE("X% of Y", "Find what percentage of a number equals"),
    WHAT_PERCENT("X is what % of Y", "Find the percentage ratio between two numbers"),
    PERCENT_CHANGE("% Change", "Calculate percentage increase or decrease"),
}

data class PercentageOutput(
    val resultValue: Double,
    val formattedResult: String,
    val formulaText: String,
    val descriptionText: String,
)

object PercentageCalculator {
    fun calculate(mode: PercentageMode, x: Double?, y: Double?): CalcResult<PercentageOutput> {
        if (x == null || y == null) {
            return CalcResult.Error("Please enter valid numbers for both fields.")
        }
        if (x.isNaN() || x.isInfinite() || y.isNaN() || y.isInfinite()) {
            return CalcResult.Error("Numbers are out of supported range.")
        }

        return when (mode) {
            PercentageMode.PERCENT_OF_VALUE -> {
                val res = (x / 100.0) * y
                val xStr = NumberFormatters.formatDecimal(x, 4)
                val yStr = NumberFormatters.formatDecimal(y, 4)
                val resStr = NumberFormatters.formatDecimal(res, 4)
                CalcResult.Success(
                    PercentageOutput(
                        resultValue = res,
                        formattedResult = resStr,
                        formulaText = "($xStr ÷ 100) × $yStr = $resStr",
                        descriptionText = "$xStr% of $yStr is $resStr",
                    )
                )
            }

            PercentageMode.WHAT_PERCENT -> {
                if (abs(y) < 1e-12) {
                    return CalcResult.Error("The total value (Y) cannot be zero.")
                }
                val res = (x / y) * 100.0
                val xStr = NumberFormatters.formatDecimal(x, 4)
                val yStr = NumberFormatters.formatDecimal(y, 4)
                val resStr = NumberFormatters.formatDecimal(res, 4)
                CalcResult.Success(
                    PercentageOutput(
                        resultValue = res,
                        formattedResult = "$resStr%",
                        formulaText = "($xStr ÷ $yStr) × 100 = $resStr%",
                        descriptionText = "$xStr is $resStr% of $yStr",
                    )
                )
            }

            PercentageMode.PERCENT_CHANGE -> {
                if (abs(x) < 1e-12) {
                    return CalcResult.Error("Starting value (From) cannot be zero.")
                }
                val res = ((y - x) / abs(x)) * 100.0
                val xStr = NumberFormatters.formatDecimal(x, 4)
                val yStr = NumberFormatters.formatDecimal(y, 4)
                val absResStr = NumberFormatters.formatDecimal(abs(res), 2)
                val signedStr = if (res > 0) "+$absResStr%" else if (res < 0) "-$absResStr%" else "0%"
                val direction = when {
                    res > 1e-9 -> "$absResStr% increase"
                    res < -1e-9 -> "$absResStr% decrease"
                    else -> "No change (0%)"
                }
                CalcResult.Success(
                    PercentageOutput(
                        resultValue = res,
                        formattedResult = signedStr,
                        formulaText = "(($yStr − $xStr) ÷ |$xStr|) × 100 = $signedStr",
                        descriptionText = "From $xStr to $yStr is a $direction",
                    )
                )
            }
        }
    }
}

enum class MeasurementSystem(val label: String) {
    US_STANDARD("US (ft / in / lbs)"),
    METRIC("Metric (cm / kg)"),
}

enum class BmiCategory(val label: String, val rangeHint: String) {
    UNDERWEIGHT("Underweight", "Below 18.5"),
    NORMAL("Normal Weight", "18.5 – 24.9"),
    OVERWEIGHT("Overweight", "25.0 – 29.9"),
    OBESITY_I("Obesity (Class I)", "30.0 – 34.9"),
    OBESITY_II("Obesity (Class II)", "35.0 – 39.9"),
    OBESITY_III("Obesity (Class III)", "40.0 or higher"),
}

data class BmiOutput(
    val bmi: Double,
    val category: BmiCategory,
    val healthyWeightMinLabel: String,
    val healthyWeightMaxLabel: String,
    val heightMeters: Double,
    val weightKg: Double,
)

object BmiCalculator {
    fun calculateUs(feet: Int?, inches: Double?, pounds: Double?): CalcResult<BmiOutput> {
        val ft = feet ?: 0
        val ins = inches ?: 0.0
        if (ft < 0 || ins < 0.0) {
            return CalcResult.Error("Height values cannot be negative.")
        }
        val totalInches = ft * 12.0 + ins
        if (totalInches <= 0.0) {
            return CalcResult.Error("Please enter a height greater than 0.")
        }
        if (totalInches > 120.0) {
            return CalcResult.Error("Please enter a realistic height (under 10 ft).")
        }
        if (pounds == null || pounds <= 0.0) {
            return CalcResult.Error("Please enter a weight greater than 0 lbs.")
        }
        if (pounds > 1500.0) {
            return CalcResult.Error("Please enter a realistic weight (under 1,500 lbs).")
        }

        val heightMeters = totalInches * 0.0254
        val weightKg = pounds * 0.45359237
        val bmi = 703.0 * pounds / (totalInches * totalInches)

        val minHealthyLbs = (18.5 * (totalInches * totalInches)) / 703.0
        val maxHealthyLbs = (24.9 * (totalInches * totalInches)) / 703.0

        return CalcResult.Success(
            BmiOutput(
                bmi = bmi,
                category = categorize(bmi),
                healthyWeightMinLabel = "${NumberFormatters.formatFixed(minHealthyLbs, 1)} lbs",
                healthyWeightMaxLabel = "${NumberFormatters.formatFixed(maxHealthyLbs, 1)} lbs",
                heightMeters = heightMeters,
                weightKg = weightKg,
            )
        )
    }

    fun calculateMetric(cm: Double?, kg: Double?): CalcResult<BmiOutput> {
        if (cm == null || cm <= 0.0) {
            return CalcResult.Error("Please enter a height greater than 0 cm.")
        }
        if (cm > 300.0) {
            return CalcResult.Error("Please enter a realistic height (under 300 cm).")
        }
        if (kg == null || kg <= 0.0) {
            return CalcResult.Error("Please enter a weight greater than 0 kg.")
        }
        if (kg > 700.0) {
            return CalcResult.Error("Please enter a realistic weight (under 700 kg).")
        }

        val heightMeters = cm / 100.0
        val bmi = kg / (heightMeters * heightMeters)
        val minHealthyKg = 18.5 * heightMeters * heightMeters
        val maxHealthyKg = 24.9 * heightMeters * heightMeters

        return CalcResult.Success(
            BmiOutput(
                bmi = bmi,
                category = categorize(bmi),
                healthyWeightMinLabel = "${NumberFormatters.formatFixed(minHealthyKg, 1)} kg",
                healthyWeightMaxLabel = "${NumberFormatters.formatFixed(maxHealthyKg, 1)} kg",
                heightMeters = heightMeters,
                weightKg = kg,
            )
        )
    }

    private fun categorize(bmi: Double): BmiCategory {
        return when {
            bmi < 18.5 -> BmiCategory.UNDERWEIGHT
            bmi < 25.0 -> BmiCategory.NORMAL
            bmi < 30.0 -> BmiCategory.OVERWEIGHT
            bmi < 35.0 -> BmiCategory.OBESITY_I
            bmi < 40.0 -> BmiCategory.OBESITY_II
            else -> BmiCategory.OBESITY_III
        }
    }
}
