package com.example.calculators

enum class UnitCategory(val title: String) {
    LENGTH("Length"),
    WEIGHT("Weight / Mass"),
    TEMPERATURE("Temperature"),
    VOLUME("Volume"),
    SPEED("Speed"),
    AREA("Area"),
}

data class MeasurementUnit(
    val id: String,
    val name: String,
    val symbol: String,
    val category: UnitCategory,
    val toBaseFactor: Double = 1.0, // Multiplier to convert 1 unit -> SI base unit
)

data class UnitConversionRow(
    val unit: MeasurementUnit,
    val convertedValue: Double,
    val formattedValue: String,
)

data class UnitConversionOutput(
    val inputValue: Double,
    val fromUnit: MeasurementUnit,
    val toUnit: MeasurementUnit,
    val resultValue: Double,
    val formattedResult: String,
    val summaryText: String,
    val allConversions: List<UnitConversionRow>,
)

object UnitConverter {
    private val unitsByCategory: Map<UnitCategory, List<MeasurementUnit>> = mapOf(
        UnitCategory.LENGTH to listOf(
            MeasurementUnit("m", "Meter", "m", UnitCategory.LENGTH, 1.0),
            MeasurementUnit("km", "Kilometer", "km", UnitCategory.LENGTH, 1000.0),
            MeasurementUnit("cm", "Centimeter", "cm", UnitCategory.LENGTH, 0.01),
            MeasurementUnit("mm", "Millimeter", "mm", UnitCategory.LENGTH, 0.001),
            MeasurementUnit("mi", "Mile", "mi", UnitCategory.LENGTH, 1609.344),
            MeasurementUnit("yd", "Yard", "yd", UnitCategory.LENGTH, 0.9144),
            MeasurementUnit("ft", "Foot", "ft", UnitCategory.LENGTH, 0.3048),
            MeasurementUnit("in", "Inch", "in", UnitCategory.LENGTH, 0.0254),
        ),
        UnitCategory.WEIGHT to listOf(
            MeasurementUnit("kg", "Kilogram", "kg", UnitCategory.WEIGHT, 1.0),
            MeasurementUnit("g", "Gram", "g", UnitCategory.WEIGHT, 0.001),
            MeasurementUnit("mg", "Milligram", "mg", UnitCategory.WEIGHT, 1e-6),
            MeasurementUnit("lb", "Pound", "lb", UnitCategory.WEIGHT, 0.45359237),
            MeasurementUnit("oz", "Ounce", "oz", UnitCategory.WEIGHT, 0.028349523125),
            MeasurementUnit("ton", "Metric Ton", "t", UnitCategory.WEIGHT, 1000.0),
        ),
        UnitCategory.TEMPERATURE to listOf(
            MeasurementUnit("c", "Celsius", "°C", UnitCategory.TEMPERATURE),
            MeasurementUnit("f", "Fahrenheit", "°F", UnitCategory.TEMPERATURE),
            MeasurementUnit("k", "Kelvin", "K", UnitCategory.TEMPERATURE),
        ),
        UnitCategory.VOLUME to listOf(
            MeasurementUnit("l", "Liter", "L", UnitCategory.VOLUME, 1.0),
            MeasurementUnit("ml", "Milliliter", "mL", UnitCategory.VOLUME, 0.001),
            MeasurementUnit("gal", "US Gallon", "gal", UnitCategory.VOLUME, 3.785411784),
            MeasurementUnit("qt", "US Quart", "qt", UnitCategory.VOLUME, 0.946352946),
            MeasurementUnit("pt", "US Pint", "pt", UnitCategory.VOLUME, 0.473176473),
            MeasurementUnit("cup", "US Cup", "cup", UnitCategory.VOLUME, 0.2365882365),
            MeasurementUnit("floz", "US Fluid Ounce", "fl oz", UnitCategory.VOLUME, 0.0295735295625),
        ),
        UnitCategory.SPEED to listOf(
            MeasurementUnit("mps", "Meters / sec", "m/s", UnitCategory.SPEED, 1.0),
            MeasurementUnit("kph", "Kilometers / hr", "km/h", UnitCategory.SPEED, 1.0 / 3.6),
            MeasurementUnit("mph", "Miles / hr", "mph", UnitCategory.SPEED, 0.44704),
            MeasurementUnit("kn", "Knot", "kn", UnitCategory.SPEED, 0.5144444444),
        ),
        UnitCategory.AREA to listOf(
            MeasurementUnit("sqm", "Square Meter", "m²", UnitCategory.AREA, 1.0),
            MeasurementUnit("sqkm", "Square Kilometer", "km²", UnitCategory.AREA, 1_000_000.0),
            MeasurementUnit("sqft", "Square Foot", "ft²", UnitCategory.AREA, 0.09290304),
            MeasurementUnit("sqyd", "Square Yard", "yd²", UnitCategory.AREA, 0.83612736),
            MeasurementUnit("acre", "Acre", "ac", UnitCategory.AREA, 4046.8564224),
            MeasurementUnit("ha", "Hectare", "ha", UnitCategory.AREA, 10_000.0),
        ),
    )

    fun unitsFor(category: UnitCategory): List<MeasurementUnit> =
        unitsByCategory[category].orEmpty()

    fun convert(
        value: Double?,
        from: MeasurementUnit,
        to: MeasurementUnit,
    ): CalcResult<UnitConversionOutput> {
        if (value == null || value.isNaN() || value.isInfinite()) {
            return CalcResult.Error("Please enter a valid numeric value to convert.")
        }
        if (from.category != to.category) {
            return CalcResult.Error("Cannot convert between ${from.category.title} and ${to.category.title}.")
        }
        if (from.category == UnitCategory.TEMPERATURE && from.id == "k" && value < 0.0) {
            return CalcResult.Error("Kelvin temperature cannot be below 0 K (absolute zero).")
        }

        val resultValue = convertSingle(value, from, to)
        val formattedInput = NumberFormatters.formatDecimal(value, 6)
        val formattedResult = NumberFormatters.formatDecimal(resultValue, 6)

        val allRows = unitsFor(from.category).map { target ->
            val converted = convertSingle(value, from, target)
            UnitConversionRow(
                unit = target,
                convertedValue = converted,
                formattedValue = NumberFormatters.formatDecimal(converted, 6),
            )
        }

        return CalcResult.Success(
            UnitConversionOutput(
                inputValue = value,
                fromUnit = from,
                toUnit = to,
                resultValue = resultValue,
                formattedResult = formattedResult,
                summaryText = "$formattedInput ${from.symbol} = $formattedResult ${to.symbol}",
                allConversions = allRows,
            )
        )
    }

    private fun convertSingle(value: Double, from: MeasurementUnit, to: MeasurementUnit): Double {
        if (from.id == to.id) return value
        if (from.category == UnitCategory.TEMPERATURE) {
            val celsius = when (from.id) {
                "c" -> value
                "f" -> (value - 32.0) * (5.0 / 9.0)
                "k" -> value - 273.15
                else -> value
            }
            return when (to.id) {
                "c" -> celsius
                "f" -> (celsius * 9.0 / 5.0) + 32.0
                "k" -> celsius + 273.15
                else -> celsius
            }
        }
        val baseValue = value * from.toBaseFactor
        return baseValue / to.toBaseFactor
    }
}
