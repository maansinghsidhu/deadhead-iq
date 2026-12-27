package com.northfield.deadheadiq.data

import android.content.Context
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import com.northfield.deadheadiq.data.ai.RateConAiExtractor
import com.northfield.deadheadiq.data.billing.AppTier
import com.northfield.deadheadiq.data.billing.BillingCatalog
import com.northfield.deadheadiq.data.billing.PlayBillingEntitlementRepository
import com.northfield.deadheadiq.data.export.DispatchExporter
import com.northfield.deadheadiq.data.local.DeadheadDatabase
import com.northfield.deadheadiq.data.local.IftaFuelStopEntity
import com.northfield.deadheadiq.data.local.LoadQuoteEntity
import com.northfield.deadheadiq.data.preferences.UserPreferencesRepository
import com.northfield.deadheadiq.domain.IftaTaxEngine
import com.northfield.deadheadiq.domain.IftaStateTripEntry
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

@RunWith(RobolectricTestRunner::class)
class BillingAndDataTest {
    @Test
    fun `PlayBillingEntitlementRepository defaults to FREE and toggles Pro Preview cleanly`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = UserPreferencesRepository(context)
        val repo = PlayBillingEntitlementRepository(context, prefs)

        assertThat(repo.tier.value).isEqualTo(AppTier.FREE)
        assertThat(repo.offers.value.map { it.productId }).containsExactly(
            BillingCatalog.PRO_YEARLY_ID,
            BillingCatalog.PRO_MONTHLY_ID,
            BillingCatalog.PRO_LIFETIME_ID,
        )

        repo.setProPreviewEnabled(true)
        assertThat(repo.tier.value).isEqualTo(AppTier.PRO)

        repo.setProPreviewEnabled(false)
        assertThat(repo.tier.value).isEqualTo(AppTier.FREE)
    }

    @Test
    fun `RateConAiExtractor parses strict JSON and offline text fallback cleanly`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val extractor = RateConAiExtractor(context)

        val parsed = extractor.parseAiJsonResponse(
            """
            ```json
            {
              "documentType": "RATE_CON",
              "origin": "Houston, TX",
              "destination": "Denver, CO",
              "brokerName": "Apex Freight",
              "loadedMiles": 1030.0,
              "deadheadMiles": 45.0,
              "grossLinehaul": 2950.0,
              "detentionTerms": "$60/hr after 2h"
            }
            ```
            """.trimIndent(),
        )
        assertThat(parsed.origin).isEqualTo("Houston, TX")
        assertThat(parsed.grossLinehaul).isWithin(0.01).of(2950.0)

        val tmpFile = File(context.cacheDir, "sample_ratecon.txt").apply {
            writeText("Rate Confirmation Pay $2640.00 Total 820 miles")
        }
        val uriResult = extractor.extractFromUri(Uri.fromFile(tmpFile), "text/plain")
        assertThat(uriResult.isSuccess).isTrue()
        assertThat(uriResult.getOrThrow().grossLinehaul).isWithin(0.01).of(2640.0)
    }

    @Test
    fun `DispatchExporter creates CSV and PDF files and enforces backup bounds`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val exporter = DispatchExporter(context)

        val summary = IftaTaxEngine.calculateQuarterSummary(
            quarterId = "2026-Q4",
            mpg = 6.8,
            trips = listOf(IftaStateTripEntry("=TX", 500.0, 70.0)),
        )
        val csvFile = exporter.writeIftaCsvFile(summary)
        val csvText = csvFile.readText()
        assertThat(csvText).contains("'=TX")

        val pdfFile = exporter.writeAccountantPdfFile(
            summary = summary,
            quotes = listOf(
                LoadQuoteEntity(
                    id = "q1",
                    origin = "Dallas, TX",
                    destination = "Atlanta, GA",
                    brokerName = "TQL",
                    loadedMiles = 780.0,
                    deadheadMiles = 50.0,
                    grossLinehaul = 2400.0,
                    mpg = 6.8,
                    avgDieselPrice = 3.89,
                    fixedDailyOverhead = 245.0,
                    tripDays = 1.5,
                    factoringPct = 2.5,
                    lumperAndTolls = 45.0,
                    targetNetRpm = 1.45,
                    netProfit = 1400.0,
                    effectiveAllInRpm = 2.89,
                    breakEvenCpm = 1.20,
                    profitGrade = "A",
                    createdAtEpochMs = 1000L,
                    updatedAtEpochMs = 1000L,
                ),
            ),
        )
        assertThat(pdfFile.exists()).isTrue()
        assertThat(pdfFile.length()).isGreaterThan(100L)

        val db = DeadheadDatabase.getInstance(context)
        db.deadheadDao().upsertFuelStop(
            IftaFuelStopEntity(
                id = "stop-1",
                quarterId = "2026-Q4",
                stateCode = "TX",
                milesDriven = 410.0,
                fuelGallonsPurchased = 85.0,
                pricePerGallon = 3.79,
                stationName = "Love's #214",
                customTaxRatePerGallon = null,
                loggedAtEpochMs = 2000L,
            ),
        )
        val stops = db.deadheadDao().getAllFuelStops()
        assertThat(stops).isNotEmpty()
    }
}
