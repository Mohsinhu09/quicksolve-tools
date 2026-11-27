package com.example.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AttachMoney
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.MonitorWeight
import androidx.compose.material.icons.rounded.Percent
import androidx.compose.material.icons.rounded.Pin
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.ui.graphics.vector.ImageVector

enum class ToolCategory(val label: String) {
    ALL("All Tools"),
    FINANCE("Finance"),
    HEALTH("Health"),
    MATH_UNITS("Math & Units"),
    TEXT_WRITING("Text & Writing"),
    DATE_TIME("Date & Time"),
}

enum class ToolId {
    AGE,
    PERCENTAGE,
    BMI,
    WORD_COUNTER,
    CHARACTER_COUNTER,
    DATE,
    LOAN,
    DISCOUNT,
    UNIT_CONVERTER,
    TIP,
}

data class ToolDescriptor(
    val id: ToolId,
    val title: String,
    val shortDescription: String,
    val category: ToolCategory,
    val icon: ImageVector,
    val keywords: List<String>,
    val seoTitle: String,
    val seoDescription: String,
)

enum class InfoPage(val title: String, val subtitle: String) {
    ABOUT_US("About Us", "Our mission, accuracy standards, and story"),
    CONTACT_US("Contact Us", "Questions, feedback, or tool suggestions"),
    PRIVACY_POLICY("Privacy Policy", "Zero tracking, zero login, 100% local"),
    TERMS_OF_SERVICE("Terms of Service", "Usage terms and calculation disclaimers"),
}

object ToolCatalog {
    val allTools: List<ToolDescriptor> = listOf(
        ToolDescriptor(
            id = ToolId.AGE,
            title = "Age Calculator",
            shortDescription = "Exact age in years, months, days, and next birthday countdown.",
            category = ToolCategory.DATE_TIME,
            icon = Icons.Rounded.Cake,
            keywords = listOf("age", "birthday", "birth", "years", "months", "days", "dob"),
            seoTitle = "Age Calculator | Exact Age in Years, Months & Days",
            seoDescription = "Calculate your exact age from date of birth in years, months, weeks, days, and hours plus next birthday countdown.",
        ),
        ToolDescriptor(
            id = ToolId.PERCENTAGE,
            title = "Percentage Calculator",
            shortDescription = "Find X% of Y, ratios, and percentage increase or decrease.",
            category = ToolCategory.MATH_UNITS,
            icon = Icons.Rounded.Percent,
            keywords = listOf("percentage", "percent", "ratio", "increase", "decrease", "math"),
            seoTitle = "Percentage Calculator | Percent Of, Ratio & Change",
            seoDescription = "Solve percentage problems instantly including X% of Y, percentage ratio, and percentage increase or decrease.",
        ),
        ToolDescriptor(
            id = ToolId.BMI,
            title = "BMI Calculator",
            shortDescription = "Body Mass Index for US (ft/lbs) and Metric (cm/kg) with healthy range.",
            category = ToolCategory.HEALTH,
            icon = Icons.Rounded.MonitorWeight,
            keywords = listOf("bmi", "body mass index", "weight", "height", "health", "fitness"),
            seoTitle = "BMI Calculator | US & Metric Body Mass Index",
            seoDescription = "Calculate your Body Mass Index (BMI) in US standard or metric units and see your healthy weight range.",
        ),
        ToolDescriptor(
            id = ToolId.WORD_COUNTER,
            title = "Word Counter",
            shortDescription = "Count words, sentences, paragraphs, reading time & top words.",
            category = ToolCategory.TEXT_WRITING,
            icon = Icons.Rounded.Description,
            keywords = listOf("word", "counter", "essay", "reading time", "sentences", "writing"),
            seoTitle = "Word Counter | Words, Sentences & Reading Time",
            seoDescription = "Analyze text for word count, sentences, paragraphs, reading time, speaking time, and keyword frequency.",
        ),
        ToolDescriptor(
            id = ToolId.CHARACTER_COUNTER,
            title = "Character Counter",
            shortDescription = "Track characters with/without spaces, letters, digits & limits.",
            category = ToolCategory.TEXT_WRITING,
            icon = Icons.Rounded.Pin,
            keywords = listOf("character", "char", "sms", "meta", "length", "limit", "text"),
            seoTitle = "Character Counter | Letters, Spaces & Limit Tracker",
            seoDescription = "Count total characters, characters without spaces, letters, digits, lines, and track custom limits.",
        ),
        ToolDescriptor(
            id = ToolId.DATE,
            title = "Date Calculator",
            shortDescription = "Days & business days between dates, or add/subtract time.",
            category = ToolCategory.DATE_TIME,
            icon = Icons.Rounded.CalendarMonth,
            keywords = listOf("date", "days", "business days", "calendar", "duration", "add", "subtract"),
            seoTitle = "Date Calculator | Days Between Dates & Date Math",
            seoDescription = "Calculate exact days, weeks, and business days between two dates or add and subtract days, months, and years.",
        ),
        ToolDescriptor(
            id = ToolId.LOAN,
            title = "Loan Calculator",
            shortDescription = "Monthly payment, total interest, and annual amortization table.",
            category = ToolCategory.FINANCE,
            icon = Icons.Rounded.AttachMoney,
            keywords = listOf("loan", "mortgage", "auto", "interest", "monthly payment", "amortization"),
            seoTitle = "Loan Calculator | Monthly Payment & Interest Breakdown",
            seoDescription = "Estimate monthly loan payments, total interest paid, and yearly amortization schedules.",
        ),
        ToolDescriptor(
            id = ToolId.DISCOUNT,
            title = "Discount Calculator",
            shortDescription = "Final sale price, savings, stacked discounts & sales tax.",
            category = ToolCategory.FINANCE,
            icon = Icons.Rounded.LocalOffer,
            keywords = listOf("discount", "sale", "price", "savings", "tax", "coupon", "percent off"),
            seoTitle = "Discount Calculator | Sale Price, Savings & Tax",
            seoDescription = "Calculate sale prices, money saved, stacked coupon discounts, and optional sales tax.",
        ),
        ToolDescriptor(
            id = ToolId.UNIT_CONVERTER,
            title = "Unit Converter",
            shortDescription = "Convert Length, Weight, Temperature, Volume, Speed & Area.",
            category = ToolCategory.MATH_UNITS,
            icon = Icons.Rounded.Straighten,
            keywords = listOf("unit", "convert", "length", "weight", "temperature", "volume", "speed", "area", "metric", "imperial"),
            seoTitle = "Unit Converter | Length, Weight, Temp, Volume & More",
            seoDescription = "Convert accurately between US imperial and metric units for length, weight, temperature, volume, speed, and area.",
        ),
        ToolDescriptor(
            id = ToolId.TIP,
            title = "Tip Calculator",
            shortDescription = "Calculate tip amount, split the bill evenly & round up totals.",
            category = ToolCategory.FINANCE,
            icon = Icons.Rounded.ReceiptLong,
            keywords = listOf("tip", "gratuity", "restaurant", "bill", "split", "dining"),
            seoTitle = "Tip Calculator | Gratuity & Bill Splitter",
            seoDescription = "Quickly calculate restaurant tips, split bills among friends, and optionally round up per-person totals.",
        ),
    )

    fun getById(id: ToolId): ToolDescriptor = allTools.first { it.id == id }

    fun filter(query: String, category: ToolCategory): List<ToolDescriptor> {
        val trimmed = query.trim().lowercase()
        return allTools.filter { tool ->
            val matchesCategory = category == ToolCategory.ALL || tool.category == category
            val matchesQuery = trimmed.isEmpty() ||
                tool.title.lowercase().contains(trimmed) ||
                tool.shortDescription.lowercase().contains(trimmed) ||
                tool.category.label.lowercase().contains(trimmed) ||
                tool.keywords.any { it.contains(trimmed) }
            matchesCategory && matchesQuery
        }
    }
}
