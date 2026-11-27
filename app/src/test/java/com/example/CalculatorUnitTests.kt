package com.example

import com.example.calculators.AgeCalculator
import com.example.calculators.BmiCalculator
import com.example.calculators.BmiCategory
import com.example.calculators.CalcResult
import com.example.calculators.CharacterCounter
import com.example.calculators.DateCalculator
import com.example.calculators.DiscountCalculator
import com.example.calculators.LoanCalculator
import com.example.calculators.LoanTermUnit
import com.example.calculators.PercentageCalculator
import com.example.calculators.PercentageMode
import com.example.calculators.SimpleDate
import com.example.calculators.TipCalculator
import com.example.calculators.UnitCategory
import com.example.calculators.UnitConverter
import com.example.calculators.WordCounter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculatorUnitTests {

    @Test
    fun `1_age_calculator exact years months days and leap birthday`() {
        val dob = SimpleDate(2000, 2, 29)
        val target = SimpleDate(2025, 3, 1)
        val res = AgeCalculator.calculate(dob, target)
        assertTrue(res is CalcResult.Success)
        val data = (res as CalcResult.Success).data
        assertEquals(25, data.years)
        assertEquals(0, data.months)
        assertEquals(1, data.days)
        assertEquals(SimpleDate(2026, 2, 28), data.nextBirthdayDate)

        // Future DOB rejected
        val invalid = AgeCalculator.calculate(SimpleDate(2030, 1, 1), SimpleDate(2025, 1, 1))
        assertTrue(invalid is CalcResult.Error)
    }

    @Test
    fun `2_percentage_calculator all three modes and division by zero`() {
        val m1 = PercentageCalculator.calculate(PercentageMode.PERCENT_OF_VALUE, 15.0, 200.0)
        assertEquals(30.0, (m1 as CalcResult.Success).data.resultValue, 1e-6)

        val m2 = PercentageCalculator.calculate(PercentageMode.WHAT_PERCENT, 45.0, 180.0)
        assertEquals(25.0, (m2 as CalcResult.Success).data.resultValue, 1e-6)

        val m3 = PercentageCalculator.calculate(PercentageMode.PERCENT_CHANGE, 80.0, 100.0)
        assertEquals(25.0, (m3 as CalcResult.Success).data.resultValue, 1e-6)

        val m3Dec = PercentageCalculator.calculate(PercentageMode.PERCENT_CHANGE, 100.0, 75.0)
        assertEquals(-25.0, (m3Dec as CalcResult.Success).data.resultValue, 1e-6)

        val divZero = PercentageCalculator.calculate(PercentageMode.WHAT_PERCENT, 10.0, 0.0)
        assertTrue(divZero is CalcResult.Error)
    }

    @Test
    fun `3_bmi_calculator metric and US standard`() {
        val metric = BmiCalculator.calculateMetric(180.0, 72.9)
        assertTrue(metric is CalcResult.Success)
        val mData = (metric as CalcResult.Success).data
        assertEquals(22.5, mData.bmi, 0.05)
        assertEquals(BmiCategory.NORMAL, mData.category)

        val us = BmiCalculator.calculateUs(5, 10.0, 175.0)
        assertTrue(us is CalcResult.Success)
        val uData = (us as CalcResult.Success).data
        assertEquals(25.1, uData.bmi, 0.1)
        assertEquals(BmiCategory.OVERWEIGHT, uData.category)

        val invalid = BmiCalculator.calculateMetric(0.0, 70.0)
        assertTrue(invalid is CalcResult.Error)
    }

    @Test
    fun `4_word_counter words sentences paragraphs and frequency`() {
        val text = "QuickSolve Tools is fast. QuickSolve is free!\n\nQuickSolve works."
        val out = WordCounter.analyze(text)
        assertEquals(9, out.words)
        assertEquals(3, out.sentences)
        assertEquals(2, out.paragraphs)
        assertEquals("quicksolve", out.topWords.first().word)
        assertEquals(3, out.topWords.first().count)

        val empty = WordCounter.analyze("   ")
        assertEquals(0, empty.words)
        assertEquals(0, empty.sentences)
        assertEquals(0, empty.paragraphs)
    }

    @Test
    fun `5_character_counter breakdown and limit tracking`() {
        val out = CharacterCounter.analyze("Hi 2026!", limit = 5)
        assertEquals(8, out.totalCharacters)
        assertEquals(7, out.charactersWithoutSpaces)
        assertEquals(2, out.letters)
        assertEquals(4, out.digits)
        assertEquals(1, out.spaces)
        assertEquals(1, out.punctuationAndSymbols)
        assertEquals(1, out.lines)
        assertEquals(-3, out.remaining)
        assertTrue(out.isOverLimit)

        val under = CharacterCounter.analyze("Hello", limit = 10)
        assertFalse(under.isOverLimit)
        assertEquals(5, under.remaining)
    }

    @Test
    fun `6_date_calculator difference business days and add subtract`() {
        // Mon Nov 23, 2026 to Mon Nov 30, 2026 = 7 days, 5 business days
        val diff = DateCalculator.calculateDifference(
            SimpleDate(2026, 11, 23),
            SimpleDate(2026, 11, 30),
            includeEndDate = false,
        )
        assertTrue(diff is CalcResult.Success)
        val d = (diff as CalcResult.Success).data
        assertEquals(7L, d.totalDays)
        assertEquals(5L, d.businessDays)
        assertEquals(2L, d.weekendDays)

        val shift = DateCalculator.addOrSubtract(
            baseDate = SimpleDate(2026, 1, 31),
            years = 0,
            months = 1,
            weeks = 0,
            days = 0,
            isAdd = true,
        )
        assertTrue(shift is CalcResult.Success)
        // Jan 31 + 1 month clamps cleanly to Feb 28, 2026
        assertEquals(SimpleDate(2026, 2, 28), (shift as CalcResult.Success).data.resultDate)
    }

    @Test
    fun `7_loan_calculator standard amortization and zero interest`() {
        val loan = LoanCalculator.calculate(
            principal = 10_000.0,
            annualRatePercent = 6.0,
            termValue = 1,
            termUnit = LoanTermUnit.YEARS,
        )
        assertTrue(loan is CalcResult.Success)
        val l = (loan as CalcResult.Success).data
        assertEquals(860.66, l.monthlyPayment, 0.05)
        assertEquals(10_327.97, l.totalPayment, 0.2)
        assertEquals(0.0, l.yearlyBreakdown.last().endingBalance, 0.01)

        val zeroRate = LoanCalculator.calculate(12_000.0, 0.0, 12, LoanTermUnit.MONTHS)
        assertEquals(1_000.0, (zeroRate as CalcResult.Success).data.monthlyPayment, 0.01)

        val badLoan = LoanCalculator.calculate(-500.0, 5.0, 2, LoanTermUnit.YEARS)
        assertTrue(badLoan is CalcResult.Error)
    }

    @Test
    fun `8_discount_calculator stacked discount and sales tax`() {
        val disc = DiscountCalculator.calculate(
            originalPrice = 100.0,
            discountPercent = 20.0,
            extraDiscountPercent = 10.0,
            salesTaxPercent = 8.0,
        )
        assertTrue(disc is CalcResult.Success)
        val d = (disc as CalcResult.Success).data
        // 100 -> 80 -> 72 before tax; 72 * 1.08 = 77.76
        assertEquals(72.0, d.priceAfterDiscount, 1e-6)
        assertEquals(28.0, d.discountAmount, 1e-6)
        assertEquals(5.76, d.taxAmount, 1e-6)
        assertEquals(77.76, d.finalPrice, 1e-6)

        val invalid = DiscountCalculator.calculate(50.0, 150.0, 0.0, 0.0)
        assertTrue(invalid is CalcResult.Error)
    }

    @Test
    fun `9_unit_converter length weight and temperature`() {
        val lengthUnits = UnitConverter.unitsFor(UnitCategory.LENGTH)
        val miles = lengthUnits.first { it.id == "mi" }
        val km = lengthUnits.first { it.id == "km" }
        val lenOut = UnitConverter.convert(1.0, miles, km)
        assertEquals(1.609344, (lenOut as CalcResult.Success).data.resultValue, 1e-6)

        val tempUnits = UnitConverter.unitsFor(UnitCategory.TEMPERATURE)
        val c = tempUnits.first { it.id == "c" }
        val f = tempUnits.first { it.id == "f" }
        val k = tempUnits.first { it.id == "k" }
        assertEquals(212.0, (UnitConverter.convert(100.0, c, f) as CalcResult.Success).data.resultValue, 1e-6)
        assertEquals(273.15, (UnitConverter.convert(0.0, c, k) as CalcResult.Success).data.resultValue, 1e-6)

        val invalidK = UnitConverter.convert(-1.0, k, c)
        assertTrue(invalidK is CalcResult.Error)
    }

    @Test
    fun `10_tip_calculator split and round up`() {
        val tip = TipCalculator.calculate(
            billAmount = 100.0,
            tipPercent = 20.0,
            splitCount = 4,
            roundUpPerPerson = false,
        )
        assertTrue(tip is CalcResult.Success)
        val t = (tip as CalcResult.Success).data
        assertEquals(20.0, t.tipAmount, 1e-6)
        assertEquals(120.0, t.totalBill, 1e-6)
        assertEquals(30.0, t.perPersonTotal, 1e-6)

        val rounded = TipCalculator.calculate(
            billAmount = 50.0,
            tipPercent = 15.0,
            splitCount = 3,
            roundUpPerPerson = true,
        )
        // 57.5 / 3 = 19.166 -> rounds up to 20.00 per person
        assertEquals(20.0, (rounded as CalcResult.Success).data.perPersonTotal, 1e-6)
        assertEquals(60.0, rounded.data.totalBill, 1e-6)
    }
}
