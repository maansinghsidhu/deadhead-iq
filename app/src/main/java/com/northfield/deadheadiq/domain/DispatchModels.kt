package com.northfield.deadheadiq.domain

import kotlinx.serialization.Serializable

@Serializable
data class TruckCostProfile(
    val id: String = "default-rig",
    val name: String = "Primary Sleeper Tractor",
    val mpg: Double = 6.8,
    val avgDieselPrice: Double = 3.89,
    val fixedDailyOverhead: Double = 245.0,
    val factoringPct: Double = 2.5,
    val targetNetRpm: Double = 1.45,
)

@Serializable
data class LoadCalculationInput(
    val origin: String = "Dallas, TX",
    val destination: String = "Atlanta, GA",
    val brokerName: String = "",
    val loadedMiles: Double = 782.0,
    val deadheadMiles: Double = 64.0,
    val grossLinehaul: Double = 2450.0,
    val mpg: Double = 6.8,
    val avgDieselPrice: Double = 3.89,
    val fixedDailyOverhead: Double = 245.0,
    val tripDays: Double = 1.5,
    val factoringPct: Double = 2.5,
    val lumperAndTolls: Double = 45.0,
    val targetNetRpm: Double = 1.45,
)

enum class LoadProfitGrade(
    val badge: String,
    val summaryLabel: String,
) {
    A_PLUS("A+", "Prime Lane"),
    A("A", "Strong Profit"),
    B("B", "Meets Target"),
    C("C", "Thin Margin"),
    PASS("PASS", "Below Floor"),
}

data class LoadCalculationResult(
    val totalMiles: Double,
    val deadheadRatioPct: Double,
    val fuelCost: Double,
    val overheadCost: Double,
    val factoringFee: Double,
    val totalOperatingCost: Double,
    val netProfit: Double,
    val effectiveAllInRpm: Double,
    val loadedOnlyRpm: Double,
    val netRpm: Double,
    val breakEvenCpm: Double,
    val counterOfferGross: Double,
    val counterOfferAllInRpm: Double,
    val counterOfferDeltaGross: Double,
    val profitGrade: LoadProfitGrade,
)

data class IftaStateJurisdiction(
    val code: String,
    val name: String,
    val dieselTaxRatePerGallon: Double,
)

@Serializable
data class IftaStateTripEntry(
    val stateCode: String,
    val milesDriven: Double,
    val fuelGallonsPurchased: Double,
    val customTaxRatePerGallon: Double? = null,
)

data class IftaStateSpreadRow(
    val stateCode: String,
    val stateName: String,
    val milesDriven: Double,
    val taxPaidGallons: Double,
    val taxableGallonsBurned: Double,
    val taxRatePerGallon: Double,
    val taxLiabilityDollars: Double,
    val taxPaidDollars: Double,
    val netTaxSpreadDollars: Double,
)

data class IftaQuarterSummary(
    val quarterId: String,
    val totalMiles: Double,
    val totalGallons: Double,
    val fleetMpg: Double,
    val totalNetTaxSpreadDollars: Double,
    val rows: List<IftaStateSpreadRow>,
)

data class LaneProfitSummary(
    val laneKey: String,
    val loadCount: Int,
    val avgAllInRpm: Double,
    val avgNetProfit: Double,
    val avgDeadheadPct: Double,
    val totalNetProfit: Double,
)

@Serializable
data class ExtractedDispatchDocument(
    val documentType: String = "RATE_CON",
    val origin: String = "",
    val destination: String = "",
    val brokerName: String = "",
    val loadedMiles: Double = 0.0,
    val deadheadMiles: Double = 0.0,
    val grossLinehaul: Double = 0.0,
    val detentionTerms: String = "",
    val fuelGallons: Double = 0.0,
    val fuelStateCode: String = "",
    val fuelPricePerGallon: Double = 0.0,
    val sourceMode: String = "OFFLINE_PREVIEW",
    val confidenceNote: String = "",
)
