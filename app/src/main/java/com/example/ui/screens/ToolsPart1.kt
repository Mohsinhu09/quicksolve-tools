package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.calculators.AgeCalculator
import com.example.calculators.AgeOutput
import com.example.calculators.BmiCalculator
import com.example.calculators.BmiCategory
import com.example.calculators.BmiOutput
import com.example.calculators.CalcResult
import com.example.calculators.DateCalculator
import com.example.calculators.DateDiffOutput
import com.example.calculators.DateShiftOutput
import com.example.calculators.MeasurementSystem
import com.example.calculators.NumberFormatters
import com.example.calculators.PercentageCalculator
import com.example.calculators.PercentageMode
import com.example.calculators.PercentageOutput
import com.example.calculators.SimpleDate
import com.example.ui.components.CalculatorActionRow
import com.example.ui.components.CategoryBadge
import com.example.ui.components.DateInputGroup
import com.example.ui.components.QuickNumberField
import com.example.ui.components.ResultHeroCard
import com.example.ui.components.ResultMetricTile
import com.example.ui.components.ToolSectionCard
import com.example.ui.components.ValidationBanner
import com.example.ui.theme.Amber100
import com.example.ui.theme.Amber600
import com.example.ui.theme.Crimson100
import com.example.ui.theme.Crimson600
import com.example.ui.theme.Emerald100
import com.example.ui.theme.Emerald600
import com.example.ui.theme.MonoFormulaStyle
import com.example.ui.theme.Navy900
import com.example.ui.theme.Sky100
import com.example.ui.theme.Sky200
import com.example.ui.theme.Sky400

@Composable
fun AgeCalculatorScreen(modifier: Modifier = Modifier) {
    val today = remember { SimpleDate.today() }
    var dobMonth by remember { mutableStateOf("") }
    var dobDay by remember { mutableStateOf("") }
    var dobYear by remember { mutableStateOf("") }

    var targetMonth by remember { mutableStateOf(today.month.toString()) }
    var targetDay by remember { mutableStateOf(today.day.toString()) }
    var targetYear by remember { mutableStateOf(today.year.toString()) }

    var errorMessage by remember { mutableStateOf<String?>(null) }
    var result by remember { mutableStateOf<AgeOutput?>(null) }

    fun onCalculate() {
        val m1 = dobMonth.toIntOrNull()
        val d1 = dobDay.toIntOrNull()
        val y1 = dobYear.toIntOrNull()
        if (m1 == null || d1 == null || y1 == null) {
            errorMessage = "Please enter a complete Date of Birth (Month, Day, Year)."
            result = null
            return
        }
        val dobCheck = SimpleDate.validate(y1, m1, d1, "Date of Birth")
        if (dobCheck is CalcResult.Error) {
            errorMessage = dobCheck.message
            result = null
            return
        }

        val m2 = targetMonth.toIntOrNull()
        val d2 = targetDay.toIntOrNull()
        val y2 = targetYear.toIntOrNull()
        if (m2 == null || d2 == null || y2 == null) {
            errorMessage = "Please enter a complete Target Date (Month, Day, Year)."
            result = null
            return
        }
        val targetCheck = SimpleDate.validate(y2, m2, d2, "Target Date")
        if (targetCheck is CalcResult.Error) {
            errorMessage = targetCheck.message
            result = null
            return
        }

        val dob = (dobCheck as CalcResult.Success).data
        val target = (targetCheck as CalcResult.Success).data
        when (val calc = AgeCalculator.calculate(dob, target)) {
            is CalcResult.Error -> {
                errorMessage = calc.message
                result = null
            }
            is CalcResult.Success -> {
                errorMessage = null
                result = calc.data
            }
        }
    }

    fun onReset() {
        dobMonth = ""
        dobDay = ""
        dobYear = ""
        targetMonth = today.month.toString()
        targetDay = today.day.toString()
        targetYear = today.year.toString()
        errorMessage = null
        result = null
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 640.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        ToolSectionCard(title = "Enter Dates") {
            DateInputGroup(
                label = "Date of Birth",
                monthText = dobMonth,
                dayText = dobDay,
                yearText = dobYear,
                onMonthChange = { dobMonth = it },
                onDayChange = { dobDay = it },
                onYearChange = { dobYear = it },
                onDatePicked = { date ->
                    dobMonth = date.month.toString()
                    dobDay = date.day.toString()
                    dobYear = date.year.toString()
                },
                tagPrefix = "age_dob",
            )

            DateInputGroup(
                label = "Age at Date (defaults to Today)",
                monthText = targetMonth,
                dayText = targetDay,
                yearText = targetYear,
                onMonthChange = { targetMonth = it },
                onDayChange = { targetDay = it },
                onYearChange = { targetYear = it },
                onDatePicked = { date ->
                    targetMonth = date.month.toString()
                    targetDay = date.day.toString()
                    targetYear = date.year.toString()
                },
                tagPrefix = "age_target",
            )

            CalculatorActionRow(
                calculateLabel = "Calculate Age",
                onCalculate = ::onCalculate,
                onReset = ::onReset,
            )
        }

        ValidationBanner(message = errorMessage)

        result?.let { age ->
            val summary = "${age.years} yrs, ${age.months} mos, ${age.days} days"
            ResultHeroCard(
                badgeText = "Exact Age",
                primaryValue = "${age.years} Years",
                primaryLabel = "${age.months} months, ${age.days} days (Born on a ${age.birthDayOfWeek})",
                copyText = "Age: $summary | Total Days: ${NumberFormatters.formatInteger(age.totalDays)}",
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ResultMetricTile(
                        label = "Total Months",
                        value = NumberFormatters.formatInteger(age.totalMonths),
                        modifier = Modifier.weight(1f),
                    )
                    ResultMetricTile(
                        label = "Total Weeks",
                        value = "${NumberFormatters.formatInteger(age.totalWeeks)}w ${age.remainingWeekDays}d",
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ResultMetricTile(
                        label = "Total Days",
                        value = NumberFormatters.formatInteger(age.totalDays),
                        modifier = Modifier.weight(1f),
                    )
                    ResultMetricTile(
                        label = "Total Hours",
                        value = NumberFormatters.formatInteger(age.totalHours),
                        modifier = Modifier.weight(1f),
                    )
                }
                ResultMetricTile(
                    label = "Next Birthday",
                    value = if (age.daysUntilNextBirthday == 0L) {
                        "Happy Birthday! Today (${age.nextBirthdayDayOfWeek})"
                    } else {
                        "${age.daysUntilNextBirthday} days (${age.nextBirthdayDate.formatted()} • ${age.nextBirthdayDayOfWeek})"
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
fun PercentageCalculatorScreen(modifier: Modifier = Modifier) {
    var selectedMode by remember { mutableStateOf(PercentageMode.PERCENT_OF_VALUE) }
    var xInput by remember { mutableStateOf("") }
    var yInput by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var result by remember { mutableStateOf<PercentageOutput?>(null) }

    fun onCalculate() {
        val x = xInput.toDoubleOrNull()
        val y = yInput.toDoubleOrNull()
        when (val calc = PercentageCalculator.calculate(selectedMode, x, y)) {
            is CalcResult.Error -> {
                errorMessage = calc.message
                result = null
            }
            is CalcResult.Success -> {
                errorMessage = null
                result = calc.data
            }
        }
    }

    fun onReset() {
        xInput = ""
        yInput = ""
        errorMessage = null
        result = null
    }

    val (firstLabel, firstSuffix, secondLabel, secondSuffix) = when (selectedMode) {
        PercentageMode.PERCENT_OF_VALUE -> listOf("Percentage (X)", "%", "Of Value (Y)", "")
        PercentageMode.WHAT_PERCENT -> listOf("Part Value (X)", "", "Total Value (Y)", "")
        PercentageMode.PERCENT_CHANGE -> listOf("From Value", "", "To Value", "")
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 640.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        ToolSectionCard(title = "Choose Calculation Mode") {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                PercentageMode.entries.forEachIndexed { index, mode ->
                    SegmentedButton(
                        selected = selectedMode == mode,
                        onClick = {
                            selectedMode = mode
                            errorMessage = null
                            result = null
                        },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = PercentageMode.entries.size,
                        ),
                    ) {
                        Text(
                            text = mode.title,
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                        )
                    }
                }
            }
            Text(
                text = selectedMode.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            QuickNumberField(
                value = xInput,
                onValueChange = { xInput = it },
                label = firstLabel,
                placeholder = "e.g. 15",
                suffixText = firstSuffix.ifEmpty { null },
                allowNegative = selectedMode != PercentageMode.PERCENT_OF_VALUE,
                testTag = "percent_x_input",
            )

            QuickNumberField(
                value = yInput,
                onValueChange = { yInput = it },
                label = secondLabel,
                placeholder = "e.g. 200",
                suffixText = secondSuffix.ifEmpty { null },
                allowNegative = true,
                imeAction = ImeAction.Done,
                testTag = "percent_y_input",
            )

            CalculatorActionRow(
                calculateLabel = "Calculate",
                onCalculate = ::onCalculate,
                onReset = ::onReset,
            )
        }

        ValidationBanner(message = errorMessage)

        result?.let { out ->
            ResultHeroCard(
                badgeText = selectedMode.title,
                primaryValue = out.formattedResult,
                primaryLabel = out.descriptionText,
                copyText = "${out.descriptionText} (${out.formulaText})",
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Sky200.copy(alpha = 0.14f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Formula",
                            style = MaterialTheme.typography.labelSmall,
                            color = Sky200,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = out.formulaText,
                            style = MonoFormulaStyle,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BmiCalculatorScreen(modifier: Modifier = Modifier) {
    var system by remember { mutableStateOf(MeasurementSystem.US_STANDARD) }
    var feetInput by remember { mutableStateOf("") }
    var inchesInput by remember { mutableStateOf("") }
    var poundsInput by remember { mutableStateOf("") }
    var cmInput by remember { mutableStateOf("") }
    var kgInput by remember { mutableStateOf("") }

    var errorMessage by remember { mutableStateOf<String?>(null) }
    var result by remember { mutableStateOf<BmiOutput?>(null) }

    fun onCalculate() {
        val calc = when (system) {
            MeasurementSystem.US_STANDARD -> {
                if (feetInput.isBlank() && inchesInput.isBlank()) {
                    CalcResult.Error("Please enter your height in feet and/or inches.")
                } else {
                    BmiCalculator.calculateUs(
                        feet = feetInput.toIntOrNull() ?: 0,
                        inches = inchesInput.toDoubleOrNull() ?: 0.0,
                        pounds = poundsInput.toDoubleOrNull(),
                    )
                }
            }
            MeasurementSystem.METRIC -> {
                BmiCalculator.calculateMetric(
                    cm = cmInput.toDoubleOrNull(),
                    kg = kgInput.toDoubleOrNull(),
                )
            }
        }
        when (calc) {
            is CalcResult.Error -> {
                errorMessage = calc.message
                result = null
            }
            is CalcResult.Success -> {
                errorMessage = null
                result = calc.data
            }
        }
    }

    fun onReset() {
        feetInput = ""
        inchesInput = ""
        poundsInput = ""
        cmInput = ""
        kgInput = ""
        errorMessage = null
        result = null
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 640.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        ToolSectionCard(title = "Units & Measurements") {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                MeasurementSystem.entries.forEachIndexed { index, sys ->
                    SegmentedButton(
                        selected = system == sys,
                        onClick = {
                            system = sys
                            errorMessage = null
                            result = null
                        },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = MeasurementSystem.entries.size,
                        ),
                    ) {
                        Text(sys.label, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            if (system == MeasurementSystem.US_STANDARD) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    QuickNumberField(
                        value = feetInput,
                        onValueChange = { feetInput = it },
                        label = "Height (ft)",
                        placeholder = "5",
                        suffixText = "ft",
                        allowDecimal = false,
                        modifier = Modifier.weight(1f),
                        testTag = "bmi_feet_input",
                    )
                    QuickNumberField(
                        value = inchesInput,
                        onValueChange = { inchesInput = it },
                        label = "Inches (in)",
                        placeholder = "9",
                        suffixText = "in",
                        modifier = Modifier.weight(1f),
                        testTag = "bmi_inches_input",
                    )
                }
                QuickNumberField(
                    value = poundsInput,
                    onValueChange = { poundsInput = it },
                    label = "Weight (lbs)",
                    placeholder = "160",
                    suffixText = "lbs",
                    imeAction = ImeAction.Done,
                    testTag = "bmi_pounds_input",
                )
            } else {
                QuickNumberField(
                    value = cmInput,
                    onValueChange = { cmInput = it },
                    label = "Height (cm)",
                    placeholder = "175",
                    suffixText = "cm",
                    testTag = "bmi_cm_input",
                )
                QuickNumberField(
                    value = kgInput,
                    onValueChange = { kgInput = it },
                    label = "Weight (kg)",
                    placeholder = "70",
                    suffixText = "kg",
                    imeAction = ImeAction.Done,
                    testTag = "bmi_kg_input",
                )
            }

            CalculatorActionRow(
                calculateLabel = "Calculate BMI",
                onCalculate = ::onCalculate,
                onReset = ::onReset,
            )
        }

        ValidationBanner(message = errorMessage)

        result?.let { out ->
            val bmiFormatted = NumberFormatters.formatFixed(out.bmi, 1)
            val (badgeBg, badgeFg) = when (out.category) {
                BmiCategory.UNDERWEIGHT -> Sky100 to Navy900
                BmiCategory.NORMAL -> Emerald100 to Emerald600
                BmiCategory.OVERWEIGHT -> Amber100 to Amber600
                else -> Crimson100 to Crimson600
            }

            ResultHeroCard(
                badgeText = "BMI Score",
                primaryValue = bmiFormatted,
                primaryLabel = "${out.category.label} (${out.category.rangeHint})",
                copyText = "BMI: $bmiFormatted (${out.category.label}) • Healthy Range: ${out.healthyWeightMinLabel} – ${out.healthyWeightMaxLabel}",
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ResultMetricTile(
                        label = "Healthy Weight Range",
                        value = "${out.healthyWeightMinLabel} – ${out.healthyWeightMaxLabel}",
                        modifier = Modifier.weight(1f),
                    )
                }

                // Visual BMI Gauge Bar
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "BMI Scale",
                            style = MaterialTheme.typography.labelSmall,
                            color = Sky200,
                        )
                        CategoryBadge(
                            text = out.category.label,
                            containerColor = badgeBg,
                            contentColor = badgeFg,
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(50)),
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Box(modifier = Modifier.weight(1f).height(10.dp).background(Sky400))
                        Box(modifier = Modifier.weight(1.3f).height(10.dp).background(Emerald600))
                        Box(modifier = Modifier.weight(1f).height(10.dp).background(Amber600))
                        Box(modifier = Modifier.weight(1.2f).height(10.dp).background(Crimson600))
                    }
                }
            }
        }
    }
}

private enum class DateToolMode(val label: String) {
    DIFFERENCE("Date Difference"),
    ADD_SUBTRACT("Add / Subtract"),
}

@Composable
fun DateCalculatorScreen(modifier: Modifier = Modifier) {
    val today = remember { SimpleDate.today() }
    var mode by remember { mutableStateOf(DateToolMode.DIFFERENCE) }

    // Difference mode state
    var startM by remember { mutableStateOf(today.month.toString()) }
    var startD by remember { mutableStateOf(today.day.toString()) }
    var startY by remember { mutableStateOf(today.year.toString()) }

    var endM by remember { mutableStateOf("") }
    var endD by remember { mutableStateOf("") }
    var endY by remember { mutableStateOf("") }
    var includeEndDay by remember { mutableStateOf(false) }

    // Add/Subtract mode state
    var baseM by remember { mutableStateOf(today.month.toString()) }
    var baseD by remember { mutableStateOf(today.day.toString()) }
    var baseY by remember { mutableStateOf(today.year.toString()) }
    var isAddOperation by remember { mutableStateOf(true) }
    var offsetYears by remember { mutableStateOf("0") }
    var offsetMonths by remember { mutableStateOf("0") }
    var offsetWeeks by remember { mutableStateOf("0") }
    var offsetDays by remember { mutableStateOf("30") }

    var errorMessage by remember { mutableStateOf<String?>(null) }
    var diffResult by remember { mutableStateOf<DateDiffOutput?>(null) }
    var shiftResult by remember { mutableStateOf<DateShiftOutput?>(null) }

    fun onCalculate() {
        if (mode == DateToolMode.DIFFERENCE) {
            val sm = startM.toIntOrNull()
            val sd = startD.toIntOrNull()
            val sy = startY.toIntOrNull()
            val em = endM.toIntOrNull()
            val ed = endD.toIntOrNull()
            val ey = endY.toIntOrNull()
            if (sm == null || sd == null || sy == null || em == null || ed == null || ey == null) {
                errorMessage = "Please enter both Start Date and End Date (Month, Day, Year)."
                diffResult = null
                return
            }
            val sValid = SimpleDate.validate(sy, sm, sd, "Start Date")
            if (sValid is CalcResult.Error) {
                errorMessage = sValid.message
                diffResult = null
                return
            }
            val eValid = SimpleDate.validate(ey, em, ed, "End Date")
            if (eValid is CalcResult.Error) {
                errorMessage = eValid.message
                diffResult = null
                return
            }
            val calc = DateCalculator.calculateDifference(
                (sValid as CalcResult.Success).data,
                (eValid as CalcResult.Success).data,
                includeEndDay,
            )
            when (calc) {
                is CalcResult.Error -> {
                    errorMessage = calc.message
                    diffResult = null
                }
                is CalcResult.Success -> {
                    errorMessage = null
                    diffResult = calc.data
                }
            }
        } else {
            val bm = baseM.toIntOrNull()
            val bd = baseD.toIntOrNull()
            val by = baseY.toIntOrNull()
            if (bm == null || bd == null || by == null) {
                errorMessage = "Please enter a complete Base Date (Month, Day, Year)."
                shiftResult = null
                return
            }
            val bValid = SimpleDate.validate(by, bm, bd, "Base Date")
            if (bValid is CalcResult.Error) {
                errorMessage = bValid.message
                shiftResult = null
                return
            }
            val y = offsetYears.ifBlank { "0" }.toIntOrNull()
            val m = offsetMonths.ifBlank { "0" }.toIntOrNull()
            val w = offsetWeeks.ifBlank { "0" }.toIntOrNull()
            val d = offsetDays.ifBlank { "0" }.toIntOrNull()
            if (y == null || m == null || w == null || d == null) {
                errorMessage = "Please enter valid whole numbers for offsets."
                shiftResult = null
                return
            }
            val calc = DateCalculator.addOrSubtract(
                (bValid as CalcResult.Success).data,
                years = y,
                months = m,
                weeks = w,
                days = d,
                isAdd = isAddOperation,
            )
            when (calc) {
                is CalcResult.Error -> {
                    errorMessage = calc.message
                    shiftResult = null
                }
                is CalcResult.Success -> {
                    errorMessage = null
                    shiftResult = calc.data
                }
            }
        }
    }

    fun onReset() {
        startM = today.month.toString()
        startD = today.day.toString()
        startY = today.year.toString()
        endM = ""
        endD = ""
        endY = ""
        includeEndDay = false
        baseM = today.month.toString()
        baseD = today.day.toString()
        baseY = today.year.toString()
        isAddOperation = true
        offsetYears = "0"
        offsetMonths = "0"
        offsetWeeks = "0"
        offsetDays = "30"
        errorMessage = null
        diffResult = null
        shiftResult = null
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 640.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        ToolSectionCard(title = "Date Mode") {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                DateToolMode.entries.forEachIndexed { index, item ->
                    SegmentedButton(
                        selected = mode == item,
                        onClick = {
                            mode = item
                            errorMessage = null
                        },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = DateToolMode.entries.size,
                        ),
                    ) {
                        Text(item.label, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            if (mode == DateToolMode.DIFFERENCE) {
                DateInputGroup(
                    label = "Start Date",
                    monthText = startM,
                    dayText = startD,
                    yearText = startY,
                    onMonthChange = { startM = it },
                    onDayChange = { startD = it },
                    onYearChange = { startY = it },
                    onDatePicked = { date ->
                        startM = date.month.toString()
                        startD = date.day.toString()
                        startY = date.year.toString()
                    },
                    tagPrefix = "date_start",
                )
                DateInputGroup(
                    label = "End Date",
                    monthText = endM,
                    dayText = endD,
                    yearText = endY,
                    onMonthChange = { endM = it },
                    onDayChange = { endD = it },
                    onYearChange = { endY = it },
                    onDatePicked = { date ->
                        endM = date.month.toString()
                        endD = date.day.toString()
                        endY = date.year.toString()
                    },
                    tagPrefix = "date_end",
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Include end date (+1 day)",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Switch(
                        checked = includeEndDay,
                        onCheckedChange = { includeEndDay = it },
                    )
                }
            } else {
                DateInputGroup(
                    label = "Starting Date",
                    monthText = baseM,
                    dayText = baseD,
                    yearText = baseY,
                    onMonthChange = { baseM = it },
                    onDayChange = { baseD = it },
                    onYearChange = { baseY = it },
                    onDatePicked = { date ->
                        baseM = date.month.toString()
                        baseD = date.day.toString()
                        baseY = date.year.toString()
                    },
                    tagPrefix = "date_base",
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilterChip(
                        selected = isAddOperation,
                        onClick = { isAddOperation = true },
                        label = { Text("Add (+)") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Sky100,
                            selectedLabelColor = Navy900,
                        ),
                    )
                    FilterChip(
                        selected = !isAddOperation,
                        onClick = { isAddOperation = false },
                        label = { Text("Subtract (-)") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Sky100,
                            selectedLabelColor = Navy900,
                        ),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    QuickNumberField(
                        value = offsetYears,
                        onValueChange = { offsetYears = it },
                        label = "Years",
                        allowDecimal = false,
                        modifier = Modifier.weight(1f),
                    )
                    QuickNumberField(
                        value = offsetMonths,
                        onValueChange = { offsetMonths = it },
                        label = "Months",
                        allowDecimal = false,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    QuickNumberField(
                        value = offsetWeeks,
                        onValueChange = { offsetWeeks = it },
                        label = "Weeks",
                        allowDecimal = false,
                        modifier = Modifier.weight(1f),
                    )
                    QuickNumberField(
                        value = offsetDays,
                        onValueChange = { offsetDays = it },
                        label = "Days",
                        allowDecimal = false,
                        imeAction = ImeAction.Done,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            CalculatorActionRow(
                calculateLabel = "Calculate Date",
                onCalculate = ::onCalculate,
                onReset = ::onReset,
            )
        }

        ValidationBanner(message = errorMessage)

        if (mode == DateToolMode.DIFFERENCE) {
            diffResult?.let { diff ->
                ResultHeroCard(
                    badgeText = "Date Difference",
                    primaryValue = "${NumberFormatters.formatInteger(diff.totalDays)} Days",
                    primaryLabel = "${diff.years} yrs, ${diff.months} mos, ${diff.days} days (${diff.startDayOfWeek} to ${diff.endDayOfWeek})",
                    copyText = "${diff.totalDays} days (${diff.businessDays} business days, ${diff.totalWeeks} weeks ${diff.remainingDays} days)",
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        ResultMetricTile(
                            label = "Business Days (Mon–Fri)",
                            value = NumberFormatters.formatInteger(diff.businessDays),
                            modifier = Modifier.weight(1f),
                        )
                        ResultMetricTile(
                            label = "Weeks + Days",
                            value = "${diff.totalWeeks}w ${diff.remainingDays}d",
                            modifier = Modifier.weight(1f),
                        )
                    }
                    ResultMetricTile(
                        label = "Weekend Days",
                        value = NumberFormatters.formatInteger(diff.weekendDays),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        } else {
            shiftResult?.let { shifted ->
                ResultHeroCard(
                    badgeText = "Resulting Date",
                    primaryValue = shifted.resultDate.formatted(),
                    primaryLabel = "${shifted.dayOfWeek} (${shifted.resultDate.isoFormatted()})",
                    copyText = "${shifted.resultDate.formatted()} (${shifted.dayOfWeek})",
                ) {
                    ResultMetricTile(
                        label = "Day Offset from Start",
                        value = "${if (shifted.daysDifferenceFromBase >= 0) "+" else ""}${shifted.daysDifferenceFromBase} days",
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}
