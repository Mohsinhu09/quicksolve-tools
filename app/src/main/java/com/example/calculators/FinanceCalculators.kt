package com.example.calculators

import kotlin.math.ceil
import kotlin.math.pow

enum class LoanTermUnit(val label: String) {
    YEARS("Years"),
    MONTHS("Months"),
}

data class AmortizationYearSummary(
    val yearNumber: Int,
    val principalPaid: Double,
    val interestPaid: Double,
    val endingBalance: Double,
)

data class LoanOutput(
    val monthlyPayment: Double,
    val totalPayment: Double,
    val totalInterest: Double,
    val principalAmount: Double,
    val totalMonths: Int,
    val principalPercent: Double,
    val interestPercent: Double,
    val yearlyBreakdown: List<AmortizationYearSummary>,
)

object LoanCalculator {
    fun calculate(
        principal: Double?,
        annualRatePercent: Double?,
        termValue: Int?,
        termUnit: LoanTermUnit,
    ): CalcResult<LoanOutput> {
        if (principal == null || principal <= 0.0) {
            return CalcResult.Error("Please enter a loan amount greater than $0.")
        }
        if (principal > 100_000_000.0) {
            return CalcResult.Error("Loan amount must be $100,000,000 or less.")
        }
        if (annualRatePercent == null || annualRatePercent < 0.0) {
            return CalcResult.Error("Interest rate cannot be negative.")
        }
        if (annualRatePercent > 100.0) {
            return CalcResult.Error("Interest rate must be 100% or less.")
        }
        if (termValue == null || termValue <= 0) {
            return CalcResult.Error("Please enter a loan term greater than 0.")
        }

        val totalMonths = when (termUnit) {
            LoanTermUnit.YEARS -> termValue * 12
            LoanTermUnit.MONTHS -> termValue
        }
        if (totalMonths > 600) {
            return CalcResult.Error("Maximum supported loan term is 50 years (600 months).")
        }

        val monthlyRate = (annualRatePercent / 100.0) / 12.0
        val monthlyPayment = if (monthlyRate == 0.0) {
            principal / totalMonths
        } else {
            val factor = (1.0 + monthlyRate).pow(totalMonths.toDouble())
            principal * (monthlyRate * factor) / (factor - 1.0)
        }

        val totalPayment = monthlyPayment * totalMonths
        val totalInterest = (totalPayment - principal).coerceAtLeast(0.0)
        val principalPct = if (totalPayment > 0) (principal / totalPayment) * 100.0 else 100.0
        val interestPct = 100.0 - principalPct

        // Build annual amortization summary
        val breakdown = mutableListOf<AmortizationYearSummary>()
        var balance: Double = principal
        var yearPrincipal = 0.0
        var yearInterest = 0.0

        for (month in 1..totalMonths) {
            val interestForMonth = balance * monthlyRate
            val principalForMonth = (monthlyPayment - interestForMonth).coerceAtMost(balance)
            balance = (balance - principalForMonth).coerceAtLeast(0.0)
            yearPrincipal += principalForMonth
            yearInterest += interestForMonth

            if (month % 12 == 0 || month == totalMonths) {
                val yearNum = ((month - 1) / 12) + 1
                breakdown.add(
                    AmortizationYearSummary(
                        yearNumber = yearNum,
                        principalPaid = yearPrincipal,
                        interestPaid = yearInterest,
                        endingBalance = balance,
                    )
                )
                yearPrincipal = 0.0
                yearInterest = 0.0
            }
        }

        return CalcResult.Success(
            LoanOutput(
                monthlyPayment = monthlyPayment,
                totalPayment = totalPayment,
                totalInterest = totalInterest,
                principalAmount = principal,
                totalMonths = totalMonths,
                principalPercent = principalPct,
                interestPercent = interestPct,
                yearlyBreakdown = breakdown,
            )
        )
    }
}

data class DiscountOutput(
    val originalPrice: Double,
    val discountAmount: Double,
    val priceAfterDiscount: Double,
    val taxAmount: Double,
    val finalPrice: Double,
    val effectiveDiscountPercent: Double,
)

object DiscountCalculator {
    fun calculate(
        originalPrice: Double?,
        discountPercent: Double?,
        extraDiscountPercent: Double? = 0.0,
        salesTaxPercent: Double? = 0.0,
    ): CalcResult<DiscountOutput> {
        if (originalPrice == null || originalPrice < 0.0) {
            return CalcResult.Error("Please enter a valid original price ($0 or more).")
        }
        if (discountPercent == null || discountPercent < 0.0 || discountPercent > 100.0) {
            return CalcResult.Error("Discount percentage must be between 0% and 100%.")
        }
        val extra = extraDiscountPercent ?: 0.0
        if (extra < 0.0 || extra > 100.0) {
            return CalcResult.Error("Additional discount must be between 0% and 100%.")
        }
        val tax = salesTaxPercent ?: 0.0
        if (tax < 0.0 || tax > 100.0) {
            return CalcResult.Error("Sales tax must be between 0% and 100%.")
        }

        val afterFirst = originalPrice * (1.0 - discountPercent / 100.0)
        val afterSecond = afterFirst * (1.0 - extra / 100.0)
        val totalSaved = originalPrice - afterSecond
        val effectivePct = if (originalPrice > 0.0) (totalSaved / originalPrice) * 100.0 else 0.0
        val taxAmount = afterSecond * (tax / 100.0)
        val finalPrice = afterSecond + taxAmount

        return CalcResult.Success(
            DiscountOutput(
                originalPrice = originalPrice,
                discountAmount = totalSaved,
                priceAfterDiscount = afterSecond,
                taxAmount = taxAmount,
                finalPrice = finalPrice,
                effectiveDiscountPercent = effectivePct,
            )
        )
    }
}

data class TipOutput(
    val billAmount: Double,
    val tipPercent: Double,
    val tipAmount: Double,
    val totalBill: Double,
    val splitCount: Int,
    val perPersonBill: Double,
    val perPersonTip: Double,
    val perPersonTotal: Double,
    val roundedUpApplied: Boolean,
)

object TipCalculator {
    fun calculate(
        billAmount: Double?,
        tipPercent: Double?,
        splitCount: Int?,
        roundUpPerPerson: Boolean = false,
    ): CalcResult<TipOutput> {
        if (billAmount == null || billAmount <= 0.0) {
            return CalcResult.Error("Please enter a bill amount greater than $0.")
        }
        if (tipPercent == null || tipPercent < 0.0 || tipPercent > 500.0) {
            return CalcResult.Error("Tip percentage must be between 0% and 500%.")
        }
        if (splitCount == null || splitCount < 1 || splitCount > 100) {
            return CalcResult.Error("Number of people must be between 1 and 100.")
        }

        val rawTip = billAmount * (tipPercent / 100.0)
        val rawTotal = billAmount + rawTip
        val rawPerPersonTotal = rawTotal / splitCount

        val perPersonTotal: Double
        val totalBill: Double
        val tipAmount: Double

        if (roundUpPerPerson) {
            perPersonTotal = ceil(rawPerPersonTotal)
            totalBill = perPersonTotal * splitCount
            tipAmount = (totalBill - billAmount).coerceAtLeast(0.0)
        } else {
            perPersonTotal = rawPerPersonTotal
            totalBill = rawTotal
            tipAmount = rawTip
        }

        val perPersonBill = billAmount / splitCount
        val perPersonTip = tipAmount / splitCount

        return CalcResult.Success(
            TipOutput(
                billAmount = billAmount,
                tipPercent = tipPercent,
                tipAmount = tipAmount,
                totalBill = totalBill,
                splitCount = splitCount,
                perPersonBill = perPersonBill,
                perPersonTip = perPersonTip,
                perPersonTotal = perPersonTotal,
                roundedUpApplied = roundUpPerPerson,
            )
        )
    }
}
