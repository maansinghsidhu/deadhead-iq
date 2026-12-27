package com.northfield.deadheadiq.domain

import java.util.Locale
import kotlin.math.max

object RpmCalculator {
    private const val MIN_MPG = 0.5
    private const val MAX_FACTORING_PCT = 95.0
    private const val PERCENT_DIVISOR = 100.0

    fun calculate(input: LoadCalculationInput): LoadCalculationResult {
        val loaded = max(0.0, input.loadedMiles)
        val deadhead = max(0.0, input.deadheadMiles)
        val gross = max(0.0, input.grossLinehaul)
        val mpg = max(MIN_MPG, input.mpg)
        val dieselPrice = max(0.0, input.avgDieselPrice)
        val dailyOverhead = max(0.0, input.fixedDailyOverhead)
        val days = max(0.0, input.tripDays)
        val factoringPct = input.factoringPct.coerceIn(0.0, MAX_FACTORING_PCT)
        val lumperTolls = max(0.0, input.lumperAndTolls)
        val targetNetRpm = max(0.0, input.targetNetRpm)

        val totalMiles = loaded + deadhead
        val deadheadRatioPct = if (totalMiles > 0.0) (deadhead / totalMiles) * PERCENT_DIVISOR else 0.0

        val fuelCost = (totalMiles / mpg) * dieselPrice
        val overheadCost = dailyOverhead * days
        val factoringFee = gross * (factoringPct / PERCENT_DIVISOR)
        val totalOperatingCost = fuelCost + overheadCost + factoringFee + lumperTolls
        val netProfit = gross - totalOperatingCost

        val effectiveAllInRpm = if (totalMiles > 0.0) gross / totalMiles else 0.0
        val loadedOnlyRpm = if (loaded > 0.0) gross / loaded else 0.0
        val netRpm = if (totalMiles > 0.0) netProfit / totalMiles else 0.0
        val breakEvenCpm = if (totalMiles > 0.0) totalOperatingCost / totalMiles else 0.0

        val counterOfferGross = counterOfferForTargetNetRpm(
            deadheadMiles = deadhead,
            loadedMiles = loaded,
            mpg = mpg,
            avgDieselPrice = dieselPrice,
            fixedDailyOverhead = dailyOverhead,
            tripDays = days,
            factoringPct = factoringPct,
            lumperAndTolls = lumperTolls,
            targetNetRpm = targetNetRpm,
        )
        val counterOfferAllInRpm = if (totalMiles > 0.0) counterOfferGross / totalMiles else 0.0
        val counterOfferDeltaGross = counterOfferGross - gross

        val grade = gradeLoad(
            netRpm = netRpm,
            targetNetRpm = targetNetRpm,
            breakEvenCpm = breakEvenCpm,
            effectiveAllInRpm = effectiveAllInRpm,
        )

        return LoadCalculationResult(
            totalMiles = totalMiles,
            deadheadRatioPct = deadheadRatioPct,
            fuelCost = fuelCost,
            overheadCost = overheadCost,
            factoringFee = factoringFee,
            totalOperatingCost = totalOperatingCost,
            netProfit = netProfit,
            effectiveAllInRpm = effectiveAllInRpm,
            loadedOnlyRpm = loadedOnlyRpm,
            netRpm = netRpm,
            breakEvenCpm = breakEvenCpm,
            counterOfferGross = counterOfferGross,
            counterOfferAllInRpm = counterOfferAllInRpm,
            counterOfferDeltaGross = counterOfferDeltaGross,
            profitGrade = grade,
        )
    }

    fun counterOfferForTargetNetRpm(
        deadheadMiles: Double,
        loadedMiles: Double,
        mpg: Double,
        avgDieselPrice: Double,
        fixedDailyOverhead: Double,
        tripDays: Double,
        factoringPct: Double,
        lumperAndTolls: Double,
        targetNetRpm: Double,
    ): Double {
        val totalMiles = max(0.0, deadheadMiles) + max(0.0, loadedMiles)
        if (totalMiles <= 0.0) return 0.0

        val safeMpg = max(MIN_MPG, mpg)
        val fuelCost = (totalMiles / safeMpg) * max(0.0, avgDieselPrice)
        val overheadCost = max(0.0, fixedDailyOverhead) * max(0.0, tripDays)
        val fixedVariableCosts = fuelCost + overheadCost + max(0.0, lumperAndTolls)
        val keepFraction = 1.0 - (factoringPct.coerceIn(0.0, MAX_FACTORING_PCT) / PERCENT_DIVISOR)

        val numerator = (max(0.0, targetNetRpm) * totalMiles) + fixedVariableCosts
        return numerator / keepFraction
    }

    fun gradeLoad(
        netRpm: Double,
        targetNetRpm: Double,
        breakEvenCpm: Double,
        effectiveAllInRpm: Double,
    ): LoadProfitGrade {
        if (effectiveAllInRpm <= 0.0 || effectiveAllInRpm < breakEvenCpm || netRpm < 0.0) {
            return LoadProfitGrade.PASS
        }
        val safeTarget = max(0.25, targetNetRpm)
        return when {
            netRpm >= safeTarget * 1.35 -> LoadProfitGrade.A_PLUS
            netRpm >= safeTarget * 1.10 -> LoadProfitGrade.A
            netRpm >= safeTarget * 0.90 -> LoadProfitGrade.B
            else -> LoadProfitGrade.C
        }
    }

    fun deadheadSensitivityCurve(
        input: LoadCalculationInput,
        steps: List<Double> = listOf(0.0, 50.0, 100.0, 150.0, 200.0, 300.0),
    ): List<Pair<Double, Double>> {
        return steps.map { dh ->
            val result = calculate(input.copy(deadheadMiles = dh))
            dh to result.effectiveAllInRpm
        }
    }

    fun formatPlainTextSummary(
        input: LoadCalculationInput,
        result: LoadCalculationResult,
    ): String {
        val route = listOf(input.origin.trim(), input.destination.trim())
            .filter { it.isNotEmpty() }
            .joinToString(" -> ")
            .ifEmpty { "Dispatch Quote" }
        return buildString {
            appendLine("DeadheadIQ Load Sheet: $route")
            if (input.brokerName.isNotBlank()) {
                appendLine("Broker: ${input.brokerName.trim()}")
            }
            appendLine(
                String.format(
                    Locale.US,
                    "Miles: %.0f loaded + %.0f deadhead = %.0f total (%.1f%% DH)",
                    input.loadedMiles,
                    input.deadheadMiles,
                    result.totalMiles,
                    result.deadheadRatioPct,
                ),
            )
            appendLine(
                String.format(
                    Locale.US,
                    "Gross: $%.2f | All-In RPM: $%.2f/mi | Break-Even CPM: $%.2f/mi",
                    input.grossLinehaul,
                    result.effectiveAllInRpm,
                    result.breakEvenCpm,
                ),
            )
            appendLine(
                String.format(
                    Locale.US,
                    "Net Profit: $%.2f ($%.2f/mi) | Grade: %s",
                    result.netProfit,
                    result.netRpm,
                    result.profitGrade.badge,
                ),
            )
            append(
                String.format(
                    Locale.US,
                    "Counter-Offer @ $%.2f/mi net target: $%.2f ($%.2f/mi all-in)",
                    input.targetNetRpm,
                    result.counterOfferGross,
                    result.counterOfferAllInRpm,
                ),
            )
        }
    }
}
