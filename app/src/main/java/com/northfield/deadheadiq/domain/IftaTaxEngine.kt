package com.northfield.deadheadiq.domain

import java.util.Locale
import kotlin.math.max

object IftaTaxEngine {
    private const val MIN_MPG = 0.5

    fun calculateQuarterSummary(
        quarterId: String,
        mpg: Double,
        trips: List<IftaStateTripEntry>,
    ): IftaQuarterSummary {
        val safeMpg = max(MIN_MPG, mpg)
        val grouped = trips
            .filter { it.stateCode.isNotBlank() }
            .groupBy { it.stateCode.trim().uppercase() }

        val rows = grouped.entries
            .sortedBy { it.key }
            .map { (code, entries) ->
                val jurisdiction = IftaTaxRates.findByCode(code)
                val miles = entries.sumOf { max(0.0, it.milesDriven) }
                val gallonsBought = entries.sumOf { max(0.0, it.fuelGallonsPurchased) }
                val rate = entries.lastOrNull { it.customTaxRatePerGallon != null }?.customTaxRatePerGallon
                    ?: jurisdiction.dieselTaxRatePerGallon
                val safeRate = max(0.0, rate)
                val burnedGallons = miles / safeMpg
                val liability = burnedGallons * safeRate
                val paid = gallonsBought * safeRate
                val spread = liability - paid

                IftaStateSpreadRow(
                    stateCode = jurisdiction.code,
                    stateName = jurisdiction.name,
                    milesDriven = miles,
                    taxPaidGallons = gallonsBought,
                    taxableGallonsBurned = burnedGallons,
                    taxRatePerGallon = safeRate,
                    taxLiabilityDollars = liability,
                    taxPaidDollars = paid,
                    netTaxSpreadDollars = spread,
                )
            }

        val totalMiles = rows.sumOf { it.milesDriven }
        val totalGallons = rows.sumOf { it.taxPaidGallons }
        val computedFleetMpg = if (totalGallons > 0.0) totalMiles / totalGallons else safeMpg

        return IftaQuarterSummary(
            quarterId = quarterId,
            totalMiles = totalMiles,
            totalGallons = totalGallons,
            fleetMpg = computedFleetMpg,
            totalNetTaxSpreadDollars = rows.sumOf { it.netTaxSpreadDollars },
            rows = rows,
        )
    }

    fun formatQuarterCsv(summary: IftaQuarterSummary): String {
        val header = listOf(
            "Quarter",
            "StateCode",
            "StateName",
            "MilesDriven",
            "TaxableGallonsBurned",
            "TaxPaidGallonsPurchased",
            "TaxRatePerGallon",
            "TaxLiabilityUSD",
            "TaxPaidAtPumpUSD",
            "NetTaxSpreadUSD",
        ).joinToString(",") { CsvSanitizer.escapeCell(it) }

        val dataLines = summary.rows.map { row ->
            listOf(
                summary.quarterId,
                row.stateCode,
                row.stateName,
                String.format(Locale.US, "%.1f", row.milesDriven),
                String.format(Locale.US, "%.2f", row.taxableGallonsBurned),
                String.format(Locale.US, "%.2f", row.taxPaidGallons),
                String.format(Locale.US, "%.4f", row.taxRatePerGallon),
                String.format(Locale.US, "%.2f", row.taxLiabilityDollars),
                String.format(Locale.US, "%.2f", row.taxPaidDollars),
                String.format(Locale.US, "%.2f", row.netTaxSpreadDollars),
            ).joinToString(",") { CsvSanitizer.escapeCell(it) }
        }

        val totalsLine = listOf(
            summary.quarterId,
            "TOTAL",
            "All Jurisdictions",
            String.format(Locale.US, "%.1f", summary.totalMiles),
            String.format(Locale.US, "%.2f", summary.rows.sumOf { it.taxableGallonsBurned }),
            String.format(Locale.US, "%.2f", summary.totalGallons),
            "",
            String.format(Locale.US, "%.2f", summary.rows.sumOf { it.taxLiabilityDollars }),
            String.format(Locale.US, "%.2f", summary.rows.sumOf { it.taxPaidDollars }),
            String.format(Locale.US, "%.2f", summary.totalNetTaxSpreadDollars),
        ).joinToString(",") { CsvSanitizer.escapeCell(it) }

        return (listOf(header) + dataLines + totalsLine).joinToString("\n")
    }
}
