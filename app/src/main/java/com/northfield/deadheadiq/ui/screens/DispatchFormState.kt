package com.northfield.deadheadiq.ui.screens

import com.northfield.deadheadiq.domain.LoadCalculationInput

data class DispatchFormState(
    val origin: String = "Dallas, TX",
    val destination: String = "Atlanta, GA",
    val brokerName: String = "",
    val loadedMilesText: String = "782",
    val deadheadMilesText: String = "64",
    val grossLinehaulText: String = "2450",
    val mpgText: String = "6.8",
    val dieselPriceText: String = "3.89",
    val dailyOverheadText: String = "245",
    val tripDaysText: String = "1.5",
    val factoringPctText: String = "2.5",
    val lumperTollsText: String = "45",
    val targetNetRpm: Double = 1.45,
) {
    fun toInput(): LoadCalculationInput = LoadCalculationInput(
        origin = origin,
        destination = destination,
        brokerName = brokerName,
        loadedMiles = loadedMilesText.toDoubleOrNull() ?: 0.0,
        deadheadMiles = deadheadMilesText.toDoubleOrNull() ?: 0.0,
        grossLinehaul = grossLinehaulText.toDoubleOrNull() ?: 0.0,
        mpg = mpgText.toDoubleOrNull() ?: 6.5,
        avgDieselPrice = dieselPriceText.toDoubleOrNull() ?: 3.85,
        fixedDailyOverhead = dailyOverheadText.toDoubleOrNull() ?: 0.0,
        tripDays = tripDaysText.toDoubleOrNull() ?: 1.0,
        factoringPct = factoringPctText.toDoubleOrNull() ?: 0.0,
        lumperAndTolls = lumperTollsText.toDoubleOrNull() ?: 0.0,
        targetNetRpm = targetNetRpm,
    )
}

fun sanitizeDecimalInput(raw: String): String {
    var seenDot = false
    return buildString(raw.length) {
        for (ch in raw) {
            when {
                ch.isDigit() -> append(ch)
                ch == '.' && !seenDot -> {
                    seenDot = true
                    append(ch)
                }
            }
        }
    }
}
