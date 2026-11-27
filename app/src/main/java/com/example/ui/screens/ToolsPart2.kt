package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.calculators.CalcResult
import com.example.calculators.DiscountCalculator
import com.example.calculators.DiscountOutput
import com.example.calculators.LoanCalculator
import com.example.calculators.LoanOutput
import com.example.calculators.LoanTermUnit
import com.example.calculators.NumberFormatters
import com.example.calculators.TipCalculator
import com.example.calculators.TipOutput
import com.example.ui.components.CalculatorActionRow
import com.example.ui.components.QuickNumberField
import com.example.ui.components.ResultHeroCard
import com.example.ui.components.ResultMetricTile
import com.example.ui.components.ToolSectionCard
import com.example.ui.components.ValidationBanner
import com.example.ui.theme.MonoMetricMedium
import com.example.ui.theme.Navy900
import com.example.ui.theme.PureWhite
import com.example.ui.theme.Sky100
import com.example.ui.theme.Sky200
import com.example.ui.theme.Sky400

@Composable
fun LoanCalculatorScreen(modifier: Modifier = Modifier) {
    var principalInput by remember { mutableStateOf("") }
    var rateInput by remember { mutableStateOf("") }
    var termInput by remember { mutableStateOf("") }
    var termUnit by remember { mutableStateOf(LoanTermUnit.YEARS) }
    var showAmortization by remember { mutableStateOf(false) }

    var errorMessage by remember { mutableStateOf<String?>(null) }
    var result by remember { mutableStateOf<LoanOutput?>(null) }

    fun onCalculate() {
        val principal = principalInput.toDoubleOrNull()
        val rate = rateInput.toDoubleOrNull()
        val term = termInput.toIntOrNull()
        when (val calc = LoanCalculator.calculate(principal, rate, term, termUnit)) {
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
        principalInput = ""
        rateInput = ""
        termInput = ""
        termUnit = LoanTermUnit.YEARS
        showAmortization = false
        errorMessage = null
        result = null
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 640.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        ToolSectionCard(title = "Loan Details") {
            QuickNumberField(
                value = principalInput,
                onValueChange = { principalInput = it },
                label = "Loan Amount",
                placeholder = "e.g. 25000",
                prefixText = "$",
                testTag = "loan_amount_input",
            )

            QuickNumberField(
                value = rateInput,
                onValueChange = { rateInput = it },
                label = "Annual Interest Rate (APR)",
                placeholder = "e.g. 6.5",
                suffixText = "%",
                testTag = "loan_rate_input",
            )

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                LoanTermUnit.entries.forEachIndexed { index, unit ->
                    SegmentedButton(
                        selected = termUnit == unit,
                        onClick = { termUnit = unit },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = LoanTermUnit.entries.size,
                        ),
                    ) {
                        Text("Term in ${unit.label}")
                    }
                }
            }

            QuickNumberField(
                value = termInput,
                onValueChange = { termInput = it },
                label = "Loan Term (${termUnit.label})",
                placeholder = if (termUnit == LoanTermUnit.YEARS) "e.g. 5" else "e.g. 60",
                suffixText = termUnit.label.lowercase(),
                allowDecimal = false,
                imeAction = ImeAction.Done,
                testTag = "loan_term_input",
            )

            CalculatorActionRow(
                calculateLabel = "Calculate Loan",
                onCalculate = ::onCalculate,
                onReset = ::onReset,
            )
        }

        ValidationBanner(message = errorMessage)

        result?.let { out ->
            ResultHeroCard(
                badgeText = "Monthly Payment",
                primaryValue = NumberFormatters.formatCurrency(out.monthlyPayment),
                primaryLabel = "Per month for ${out.totalMonths} months",
                copyText = "Monthly: ${NumberFormatters.formatCurrency(out.monthlyPayment)} | Total Payment: ${NumberFormatters.formatCurrency(out.totalPayment)} | Total Interest: ${NumberFormatters.formatCurrency(out.totalInterest)}",
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ResultMetricTile(
                        label = "Total Payment",
                        value = NumberFormatters.formatCurrency(out.totalPayment),
                        modifier = Modifier.weight(1f),
                    )
                    ResultMetricTile(
                        label = "Total Interest",
                        value = NumberFormatters.formatCurrency(out.totalInterest),
                        modifier = Modifier.weight(1f),
                    )
                }

                // Principal vs Interest split bar
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "Principal ${NumberFormatters.formatFixed(out.principalPercent, 1)}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = PureWhite,
                        )
                        Text(
                            text = "Interest ${NumberFormatters.formatFixed(out.interestPercent, 1)}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = Sky200,
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(50)),
                    ) {
                        val pWeight = out.principalPercent.toFloat().coerceAtLeast(1f)
                        val iWeight = out.interestPercent.toFloat().coerceAtLeast(0.01f)
                        Box(modifier = Modifier.weight(pWeight).height(10.dp).background(PureWhite))
                        if (out.totalInterest > 0.0) {
                            Box(modifier = Modifier.weight(iWeight).height(10.dp).background(Sky400))
                        }
                    }
                }
            }

            ToolSectionCard(title = "Annual Amortization Summary") {
                TextButton(
                    onClick = { showAmortization = !showAmortization },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = if (showAmortization) "Hide Yearly Breakdown" else "Show Yearly Breakdown (${out.yearlyBreakdown.size} yrs)",
                    )
                    Icon(
                        imageVector = if (showAmortization) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = null,
                    )
                }
                if (showAmortization) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("Year", style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(0.6f))
                        Text("Principal", style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(1f))
                        Text("Interest", style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(1f))
                        Text("Balance", style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(1f))
                    }
                    HorizontalDivider()
                    out.yearlyBreakdown.forEach { row ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("Yr ${row.yearNumber}", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(0.6f))
                            Text(NumberFormatters.formatCurrency(row.principalPaid), style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                            Text(NumberFormatters.formatCurrency(row.interestPaid), style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                            Text(NumberFormatters.formatCurrency(row.endingBalance), style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DiscountCalculatorScreen(modifier: Modifier = Modifier) {
    var priceInput by remember { mutableStateOf("") }
    var discountInput by remember { mutableStateOf("") }
    var extraDiscountInput by remember { mutableStateOf("") }
    var taxInput by remember { mutableStateOf("") }

    var errorMessage by remember { mutableStateOf<String?>(null) }
    var result by remember { mutableStateOf<DiscountOutput?>(null) }

    fun onCalculate() {
        val price = priceInput.toDoubleOrNull()
        val disc = discountInput.toDoubleOrNull()
        val extra = if (extraDiscountInput.isBlank()) 0.0 else extraDiscountInput.toDoubleOrNull()
        val tax = if (taxInput.isBlank()) 0.0 else taxInput.toDoubleOrNull()

        if (extra == null) {
            errorMessage = "Additional discount must be a valid number."
            result = null
            return
        }
        if (tax == null) {
            errorMessage = "Sales tax must be a valid number."
            result = null
            return
        }

        when (val calc = DiscountCalculator.calculate(price, disc, extra, tax)) {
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
        priceInput = ""
        discountInput = ""
        extraDiscountInput = ""
        taxInput = ""
        errorMessage = null
        result = null
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 640.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        ToolSectionCard(title = "Price & Discounts") {
            QuickNumberField(
                value = priceInput,
                onValueChange = { priceInput = it },
                label = "Original Price",
                placeholder = "e.g. 120.00",
                prefixText = "$",
                testTag = "discount_price_input",
            )
            QuickNumberField(
                value = discountInput,
                onValueChange = { discountInput = it },
                label = "Discount Percentage",
                placeholder = "e.g. 25",
                suffixText = "%",
                testTag = "discount_percent_input",
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                QuickNumberField(
                    value = extraDiscountInput,
                    onValueChange = { extraDiscountInput = it },
                    label = "Extra Off (Optional)",
                    placeholder = "0",
                    suffixText = "%",
                    modifier = Modifier.weight(1f),
                    testTag = "discount_extra_input",
                )
                QuickNumberField(
                    value = taxInput,
                    onValueChange = { taxInput = it },
                    label = "Sales Tax (Optional)",
                    placeholder = "0",
                    suffixText = "%",
                    imeAction = ImeAction.Done,
                    modifier = Modifier.weight(1f),
                    testTag = "discount_tax_input",
                )
            }

            CalculatorActionRow(
                calculateLabel = "Calculate Savings",
                onCalculate = ::onCalculate,
                onReset = ::onReset,
            )
        }

        ValidationBanner(message = errorMessage)

        result?.let { out ->
            ResultHeroCard(
                badgeText = "Final Price",
                primaryValue = NumberFormatters.formatCurrency(out.finalPrice),
                primaryLabel = "You save ${NumberFormatters.formatCurrency(out.discountAmount)} (${NumberFormatters.formatFixed(out.effectiveDiscountPercent, 1)}% off)",
                copyText = "Final Price: ${NumberFormatters.formatCurrency(out.finalPrice)} | Saved: ${NumberFormatters.formatCurrency(out.discountAmount)}",
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ResultMetricTile(
                        label = "You Save",
                        value = NumberFormatters.formatCurrency(out.discountAmount),
                        modifier = Modifier.weight(1f),
                    )
                    ResultMetricTile(
                        label = "Price Before Tax",
                        value = NumberFormatters.formatCurrency(out.priceAfterDiscount),
                        modifier = Modifier.weight(1f),
                    )
                }
                if (out.taxAmount > 0.0) {
                    ResultMetricTile(
                        label = "Sales Tax Added",
                        value = NumberFormatters.formatCurrency(out.taxAmount),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TipCalculatorScreen(modifier: Modifier = Modifier) {
    var billInput by remember { mutableStateOf("") }
    var tipInput by remember { mutableStateOf("18") }
    var splitCount by remember { mutableStateOf(1) }
    var roundUp by remember { mutableStateOf(false) }

    var errorMessage by remember { mutableStateOf<String?>(null) }
    var result by remember { mutableStateOf<TipOutput?>(null) }

    val tipPresets = listOf(10, 15, 18, 20, 25)

    fun onCalculate() {
        val bill = billInput.toDoubleOrNull()
        val tip = tipInput.toDoubleOrNull()
        when (val calc = TipCalculator.calculate(bill, tip, splitCount, roundUp)) {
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
        billInput = ""
        tipInput = "18"
        splitCount = 1
        roundUp = false
        errorMessage = null
        result = null
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 640.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        ToolSectionCard(title = "Bill & Gratuity") {
            QuickNumberField(
                value = billInput,
                onValueChange = { billInput = it },
                label = "Bill Amount",
                placeholder = "e.g. 84.50",
                prefixText = "$",
                testTag = "tip_bill_input",
            )

            Text(
                text = "Quick Tip Percentage",
                style = MaterialTheme.typography.titleSmall,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                tipPresets.forEach { preset ->
                    val selected = tipInput == preset.toString()
                    FilterChip(
                        selected = selected,
                        onClick = { tipInput = preset.toString() },
                        label = { Text("$preset%") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Sky100,
                            selectedLabelColor = Navy900,
                        ),
                    )
                }
            }

            QuickNumberField(
                value = tipInput,
                onValueChange = { tipInput = it },
                label = "Custom Tip %",
                suffixText = "%",
                imeAction = ImeAction.Done,
                testTag = "tip_percent_input",
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text("Split Between", style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = if (splitCount == 1) "1 person" else "$splitCount people",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    FilledTonalIconButton(
                        onClick = { if (splitCount > 1) splitCount-- },
                        modifier = Modifier.heightIn(min = 48.dp).testTag("tip_split_minus"),
                    ) {
                        Icon(Icons.Rounded.Remove, contentDescription = "Decrease split count")
                    }
                    Text(
                        text = splitCount.toString(),
                        style = MonoMetricMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    FilledTonalIconButton(
                        onClick = { if (splitCount < 100) splitCount++ },
                        modifier = Modifier.heightIn(min = 48.dp).testTag("tip_split_plus"),
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Increase split count")
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Round up per-person total",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Switch(
                    checked = roundUp,
                    onCheckedChange = { roundUp = it },
                )
            }

            CalculatorActionRow(
                calculateLabel = "Calculate Tip",
                onCalculate = ::onCalculate,
                onReset = ::onReset,
            )
        }

        ValidationBanner(message = errorMessage)

        result?.let { out ->
            ResultHeroCard(
                badgeText = if (out.splitCount > 1) "Per Person Total" else "Total With Tip",
                primaryValue = NumberFormatters.formatCurrency(out.perPersonTotal),
                primaryLabel = if (out.splitCount > 1) {
                    "Split ${out.splitCount} ways • Total bill ${NumberFormatters.formatCurrency(out.totalBill)}"
                } else {
                    "Includes ${NumberFormatters.formatCurrency(out.tipAmount)} tip (${NumberFormatters.formatDecimal(out.tipPercent, 1)}%)"
                },
                copyText = "Total: ${NumberFormatters.formatCurrency(out.totalBill)} | Tip: ${NumberFormatters.formatCurrency(out.tipAmount)} | Per Person (${out.splitCount}): ${NumberFormatters.formatCurrency(out.perPersonTotal)}",
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ResultMetricTile(
                        label = "Tip Amount",
                        value = NumberFormatters.formatCurrency(out.tipAmount),
                        modifier = Modifier.weight(1f),
                    )
                    ResultMetricTile(
                        label = "Total Bill",
                        value = NumberFormatters.formatCurrency(out.totalBill),
                        modifier = Modifier.weight(1f),
                    )
                }
                if (out.splitCount > 1) {
                    ResultMetricTile(
                        label = "Tip Per Person",
                        value = NumberFormatters.formatCurrency(out.perPersonTip),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}
