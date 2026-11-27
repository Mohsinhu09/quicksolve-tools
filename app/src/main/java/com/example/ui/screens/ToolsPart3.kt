package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.calculators.CalcResult
import com.example.calculators.CharacterCounter
import com.example.calculators.MeasurementUnit
import com.example.calculators.NumberFormatters
import com.example.calculators.UnitCategory
import com.example.calculators.UnitConversionOutput
import com.example.calculators.UnitConverter
import com.example.calculators.WordCounter
import com.example.ui.components.CalculatorActionRow
import com.example.ui.components.CategoryBadge
import com.example.ui.components.QuickNumberField
import com.example.ui.components.ResultHeroCard
import com.example.ui.components.ResultMetricTile
import com.example.ui.components.ToolSectionCard
import com.example.ui.components.ValidationBanner
import com.example.ui.theme.Crimson600
import com.example.ui.theme.MonoMetricMedium
import com.example.ui.theme.Navy900
import com.example.ui.theme.Sky100
import com.example.ui.theme.Sky200
import com.example.ui.theme.Sky50

@Composable
fun WordCounterScreen(modifier: Modifier = Modifier) {
    var text by remember { mutableStateOf("") }
    val stats = remember(text) { WordCounter.analyze(text) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 640.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        ResultHeroCard(
            badgeText = "Live Word Analysis",
            primaryValue = "${NumberFormatters.formatInteger(stats.words.toLong())} Words",
            primaryLabel = "Reading time: ${stats.readingTimeLabel} • Speaking time: ${stats.speakingTimeLabel}",
            copyText = "Words: ${stats.words} | Characters: ${stats.charactersWithSpaces} | Sentences: ${stats.sentences} | Paragraphs: ${stats.paragraphs}",
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ResultMetricTile(
                    label = "Sentences",
                    value = stats.sentences.toString(),
                    modifier = Modifier.weight(1f),
                )
                ResultMetricTile(
                    label = "Paragraphs",
                    value = stats.paragraphs.toString(),
                    modifier = Modifier.weight(1f),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ResultMetricTile(
                    label = "Chars (with spaces)",
                    value = stats.charactersWithSpaces.toString(),
                    modifier = Modifier.weight(1f),
                )
                ResultMetricTile(
                    label = "Chars (no spaces)",
                    value = stats.charactersWithoutSpaces.toString(),
                    modifier = Modifier.weight(1f),
                )
            }
        }

        ToolSectionCard(title = "Enter or Paste Text") {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                placeholder = { Text("Start typing or paste your article, essay, or paragraph here...") },
                minLines = 6,
                maxLines = 12,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.secondary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("word_counter_input"),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (stats.words == 0) {
                        "Enter text to see live counts"
                    } else {
                        "Avg word length: ${NumberFormatters.formatFixed(stats.averageWordLength, 1)} chars"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                OutlinedButton(
                    onClick = { text = "" },
                    enabled = text.isNotEmpty(),
                    modifier = Modifier.heightIn(min = 48.dp).testTag("reset_button"),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Reset text")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Clear")
                }
            }
        }

        if (stats.topWords.isNotEmpty()) {
            ToolSectionCard(title = "Top Frequent Words") {
                stats.topWords.forEachIndexed { index, item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${index + 1}. ${item.word}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                        )
                        CategoryBadge(text = "${item.count}×")
                    }
                    if (index < stats.topWords.lastIndex) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CharacterCounterScreen(modifier: Modifier = Modifier) {
    var text by remember { mutableStateOf("") }
    var limitInput by remember { mutableStateOf("280") }
    val limitVal = limitInput.toIntOrNull()
    val stats = remember(text, limitVal) { CharacterCounter.analyze(text, limitVal) }

    val presets = listOf(
        "Meta Title (60)" to 60,
        "SMS / Meta Desc (160)" to 160,
        "Social Post (280)" to 280,
        "No Limit" to 0,
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 640.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        ResultHeroCard(
            badgeText = "Character Count",
            primaryValue = "${NumberFormatters.formatInteger(stats.totalCharacters.toLong())} Characters",
            primaryLabel = if (stats.limit != null) {
                val rem = stats.remaining ?: 0
                if (rem >= 0) "$rem remaining of ${stats.limit} limit" else "${-rem} over ${stats.limit} limit"
            } else {
                "${stats.charactersWithoutSpaces} characters without spaces"
            },
            copyText = "Characters: ${stats.totalCharacters} | No Spaces: ${stats.charactersWithoutSpaces} | Letters: ${stats.letters} | Digits: ${stats.digits} | Lines: ${stats.lines}",
        ) {
            if (stats.limit != null && stats.limit > 0) {
                val progress = (stats.totalCharacters.toFloat() / stats.limit.toFloat()).coerceIn(0f, 1f)
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth(),
                    color = if (stats.isOverLimit) Crimson600 else Sky200,
                    trackColor = Sky200.copy(alpha = 0.25f),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ResultMetricTile(
                    label = "Without Spaces",
                    value = stats.charactersWithoutSpaces.toString(),
                    modifier = Modifier.weight(1f),
                )
                ResultMetricTile(
                    label = "Letters",
                    value = stats.letters.toString(),
                    modifier = Modifier.weight(1f),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ResultMetricTile(
                    label = "Digits",
                    value = stats.digits.toString(),
                    modifier = Modifier.weight(1f),
                )
                ResultMetricTile(
                    label = "Spaces / Lines",
                    value = "${stats.spaces} sp / ${stats.lines} ln",
                    modifier = Modifier.weight(1f),
                )
            }
        }

        ToolSectionCard(title = "Text & Character Limit") {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                placeholder = { Text("Type or paste text to inspect character breakdown...") },
                minLines = 5,
                maxLines = 10,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("char_counter_input"),
            )

            Text(
                text = "Optional Character Limit Presets",
                style = MaterialTheme.typography.titleSmall,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                presets.forEach { (label, value) ->
                    val current = limitInput.toIntOrNull() ?: 0
                    FilterChip(
                        selected = current == value,
                        onClick = { limitInput = if (value == 0) "" else value.toString() },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Sky100,
                            selectedLabelColor = Navy900,
                        ),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                QuickNumberField(
                    value = limitInput,
                    onValueChange = { limitInput = it },
                    label = "Custom Limit",
                    placeholder = "None",
                    allowDecimal = false,
                    imeAction = ImeAction.Done,
                    modifier = Modifier.weight(1f),
                    testTag = "char_limit_input",
                )
                OutlinedButton(
                    onClick = {
                        text = ""
                        limitInput = "280"
                    },
                    modifier = Modifier.heightIn(min = 52.dp).testTag("reset_button"),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Reset")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Reset")
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun UnitConverterScreen(modifier: Modifier = Modifier) {
    var selectedCategory by remember { mutableStateOf(UnitCategory.LENGTH) }
    var units by remember(selectedCategory) {
        mutableStateOf(UnitConverter.unitsFor(selectedCategory))
    }
    var fromUnit by remember(selectedCategory) { mutableStateOf(units.first()) }
    var toUnit by remember(selectedCategory) {
        mutableStateOf(if (units.size > 4) units[4] else units.last())
    }
    var valueInput by remember { mutableStateOf("1") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var result by remember {
        mutableStateOf<UnitConversionOutput?>(
            (UnitConverter.convert(1.0, fromUnit, toUnit) as? CalcResult.Success)?.data
        )
    }

    fun runConvert(
        valueStr: String = valueInput,
        from: MeasurementUnit = fromUnit,
        to: MeasurementUnit = toUnit,
    ) {
        val parsed = valueStr.toDoubleOrNull()
        when (val calc = UnitConverter.convert(parsed, from, to)) {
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
        valueInput = ""
        errorMessage = null
        result = null
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 640.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        ToolSectionCard(title = "Measurement Category") {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                UnitCategory.entries.forEach { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = {
                            selectedCategory = category
                            val list = UnitConverter.unitsFor(category)
                            units = list
                            fromUnit = list.first()
                            toUnit = if (list.size > 1) list[1] else list.first()
                            if (valueInput.isNotBlank()) {
                                runConvert(valueInput, fromUnit, toUnit)
                            } else {
                                errorMessage = null
                                result = null
                            }
                        },
                        label = { Text(category.title) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Sky100,
                            selectedLabelColor = Navy900,
                        ),
                    )
                }
            }

            QuickNumberField(
                value = valueInput,
                onValueChange = { valueInput = it },
                label = "Value to Convert",
                placeholder = "e.g. 10",
                allowNegative = selectedCategory == UnitCategory.TEMPERATURE,
                imeAction = ImeAction.Done,
                testTag = "unit_value_input",
            )

            UnitDropdown(
                label = "From Unit",
                selected = fromUnit,
                options = units,
                onSelect = {
                    fromUnit = it
                    if (valueInput.isNotBlank()) runConvert(valueInput, it, toUnit)
                },
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
            ) {
                FilledTonalButton(
                    onClick = {
                        val prevFrom = fromUnit
                        fromUnit = toUnit
                        toUnit = prevFrom
                        if (valueInput.isNotBlank()) runConvert(valueInput, fromUnit, toUnit)
                    },
                    modifier = Modifier.heightIn(min = 48.dp).testTag("unit_swap_button"),
                ) {
                    Icon(Icons.Rounded.SwapVert, contentDescription = "Swap units")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Swap Units")
                }
            }

            UnitDropdown(
                label = "To Unit",
                selected = toUnit,
                options = units,
                onSelect = {
                    toUnit = it
                    if (valueInput.isNotBlank()) runConvert(valueInput, fromUnit, it)
                },
            )

            CalculatorActionRow(
                calculateLabel = "Convert",
                onCalculate = { runConvert() },
                onReset = ::onReset,
            )
        }

        ValidationBanner(message = errorMessage)

        result?.let { out ->
            ResultHeroCard(
                badgeText = "${selectedCategory.title} Conversion",
                primaryValue = "${out.formattedResult} ${out.toUnit.symbol}",
                primaryLabel = out.summaryText,
                copyText = out.summaryText,
            )

            ToolSectionCard(title = "All ${selectedCategory.title} Equivalents") {
                out.allConversions.forEachIndexed { idx, row ->
                    Surface(
                        color = if (row.unit.id == out.toUnit.id) Sky50 else MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(10.dp),
                        border = if (row.unit.id == out.toUnit.id) BorderStroke(1.dp, Sky200) else null,
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "${row.unit.name} (${row.unit.symbol})",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (row.unit.id == out.toUnit.id) FontWeight.SemiBold else FontWeight.Normal,
                            )
                            Text(
                                text = row.formattedValue,
                                style = MonoMetricMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                    if (idx < out.allConversions.lastIndex) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UnitDropdown(
    label: String,
    selected: MeasurementUnit,
    options: List<MeasurementUnit>,
    onSelect: (MeasurementUnit) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
    ) {
        OutlinedTextField(
            value = "${selected.name} (${selected.symbol})",
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth(),
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text("${option.name} (${option.symbol})") },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    },
                )
            }
        }
    }
}
