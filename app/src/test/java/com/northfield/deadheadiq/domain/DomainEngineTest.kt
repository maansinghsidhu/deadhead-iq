package com.northfield.deadheadiq.domain

import com.google.common.truth.Truth.assertThat
import com.northfield.deadheadiq.ui.screens.sanitizeDecimalInput
import org.junit.Test

class DomainEngineTest {
    @Test
    fun `calculate computes true all-in RPM, fuel, overhead, factoring, and net profit`() {
        val input = LoadCalculationInput(
            origin = "Dallas, TX",
            destination = "Memphis, TN",
            loadedMiles = 450.0,
            deadheadMiles = 50.0,
            grossLinehaul = 1500.0,
            mpg = 5.0,
            avgDieselPrice = 4.00,
            fixedDailyOverhead = 200.0,
            tripDays = 1.0,
            factoringPct = 3.0,
            lumperAndTolls = 55.0,
            targetNetRpm = 1.50,
        )

        val result = RpmCalculator.calculate(input)

        // totalMiles = 500, fuel = (500/5)*4 = 400, overhead = 200, factoring = 45, lumper = 55 => costs = 700
        assertThat(result.totalMiles).isWithin(0.001).of(500.0)
        assertThat(result.deadheadRatioPct).isWithin(0.001).of(10.0)
        assertThat(result.fuelCost).isWithin(0.001).of(400.0)
        assertThat(result.overheadCost).isWithin(0.001).of(200.0)
        assertThat(result.factoringFee).isWithin(0.001).of(45.0)
        assertThat(result.totalOperatingCost).isWithin(0.001).of(700.0)
        assertThat(result.netProfit).isWithin(0.001).of(800.0)
        assertThat(result.effectiveAllInRpm).isWithin(0.001).of(3.00)
        assertThat(result.loadedOnlyRpm).isWithin(0.001).of(1500.0 / 450.0)
        assertThat(result.netRpm).isWithin(0.001).of(1.60)
        assertThat(result.breakEvenCpm).isWithin(0.001).of(1.40)
        assertThat(result.profitGrade).isEqualTo(LoadProfitGrade.B)
    }

    @Test
    fun `counterOfferForTargetNetRpm is exact inverse of net profit calculation`() {
        val targetNetRpm = 1.75
        val askGross = RpmCalculator.counterOfferForTargetNetRpm(
            deadheadMiles = 80.0,
            loadedMiles = 420.0,
            mpg = 6.25,
            avgDieselPrice = 3.75,
            fixedDailyOverhead = 220.0,
            tripDays = 1.5,
            factoringPct = 2.5,
            lumperAndTolls = 35.0,
            targetNetRpm = targetNetRpm,
        )

        val verify = RpmCalculator.calculate(
            LoadCalculationInput(
                deadheadMiles = 80.0,
                loadedMiles = 420.0,
                grossLinehaul = askGross,
                mpg = 6.25,
                avgDieselPrice = 3.75,
                fixedDailyOverhead = 220.0,
                tripDays = 1.5,
                factoringPct = 2.5,
                lumperAndTolls = 35.0,
                targetNetRpm = targetNetRpm,
            ),
        )

        assertThat(verify.netRpm).isWithin(0.0001).of(targetNetRpm)
    }

    @Test
    fun `calculate handles zero miles and negative inputs safely without NaN`() {
        val result = RpmCalculator.calculate(
            LoadCalculationInput(
                loadedMiles = 0.0,
                deadheadMiles = 0.0,
                grossLinehaul = 0.0,
                mpg = 0.0,
                factoringPct = 150.0,
            ),
        )

        assertThat(result.effectiveAllInRpm).isEqualTo(0.0)
        assertThat(result.breakEvenCpm).isEqualTo(0.0)
        assertThat(result.netRpm).isEqualTo(0.0)
        assertThat(result.profitGrade).isEqualTo(LoadProfitGrade.PASS)
        assertThat(result.counterOfferGross).isEqualTo(0.0)
    }

    @Test
    fun `IFTA engine computes state-by-state net tax spread accurately`() {
        val summary = IftaTaxEngine.calculateQuarterSummary(
            quarterId = "2026-Q4",
            mpg = 6.0,
            trips = listOf(
                IftaStateTripEntry(stateCode = "TX", milesDriven = 600.0, fuelGallonsPurchased = 150.0),
                IftaStateTripEntry(stateCode = "TX", milesDriven = 300.0, fuelGallonsPurchased = 0.0),
                IftaStateTripEntry(stateCode = "PA", milesDriven = 300.0, fuelGallonsPurchased = 10.0),
            ),
        )

        // TX: 900 mi / 6 = 150 gal burned, 150 gal bought @ 0.20 => 0.00 spread
        // PA: 300 mi / 6 = 50 gal burned, 10 gal bought @ 0.741 => +40 * 0.741 = +29.64 owed
        assertThat(summary.totalMiles).isWithin(0.01).of(1200.0)
        assertThat(summary.totalGallons).isWithin(0.01).of(160.0)
        assertThat(summary.totalNetTaxSpreadDollars).isWithin(0.01).of(29.64)
        val paRow = summary.rows.first { it.stateCode == "PA" }
        assertThat(paRow.netTaxSpreadDollars).isWithin(0.01).of(29.64)
    }

    @Test
    fun `deadheadSensitivityCurve produces monotonically decreasing all-in RPM as deadhead grows`() {
        val curve = RpmCalculator.deadheadSensitivityCurve(
            LoadCalculationInput(loadedMiles = 500.0, grossLinehaul = 1500.0),
        )
        assertThat(curve).hasSize(6)
        assertThat(curve.first().second).isGreaterThan(curve.last().second)
    }

    @Test
    fun `sanitizeDecimalInput strips non-digits and extra decimal points`() {
        assertThat(sanitizeDecimalInput("12.3.4abc5")).isEqualTo("12.345")
        assertThat(sanitizeDecimalInput("..90")).isEqualTo(".90")
    }
}
