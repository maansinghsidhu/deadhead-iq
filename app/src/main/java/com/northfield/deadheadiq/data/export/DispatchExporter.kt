package com.northfield.deadheadiq.data.export

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import com.northfield.deadheadiq.data.local.IftaFuelStopEntity
import com.northfield.deadheadiq.data.local.LoadQuoteEntity
import com.northfield.deadheadiq.data.local.TruckProfileEntity
import com.northfield.deadheadiq.domain.CsvSanitizer
import com.northfield.deadheadiq.domain.IftaQuarterSummary
import com.northfield.deadheadiq.domain.IftaStateSpreadRow
import com.northfield.deadheadiq.domain.IftaTaxEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File
import java.util.Locale

@Serializable
data class DeadheadBackupBundle(
    val schemaVersion: Int = 1,
    val exportedAtEpochMs: Long,
    val loadQuotes: List<BackupLoadQuote> = emptyList(),
    val fuelStops: List<BackupFuelStop> = emptyList(),
    val truckProfiles: List<BackupTruckProfile> = emptyList(),
)

@Serializable
data class BackupLoadQuote(
    val id: String,
    val origin: String,
    val destination: String,
    val brokerName: String,
    val loadedMiles: Double,
    val deadheadMiles: Double,
    val grossLinehaul: Double,
    val mpg: Double,
    val avgDieselPrice: Double,
    val fixedDailyOverhead: Double,
    val tripDays: Double,
    val factoringPct: Double,
    val lumperAndTolls: Double,
    val targetNetRpm: Double,
    val netProfit: Double,
    val effectiveAllInRpm: Double,
    val breakEvenCpm: Double,
    val profitGrade: String,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long,
)

@Serializable
data class BackupFuelStop(
    val id: String,
    val quarterId: String,
    val stateCode: String,
    val milesDriven: Double,
    val fuelGallonsPurchased: Double,
    val pricePerGallon: Double,
    val stationName: String,
    val customTaxRatePerGallon: Double? = null,
    val loggedAtEpochMs: Long,
)

@Serializable
data class BackupTruckProfile(
    val id: String,
    val name: String,
    val mpg: Double,
    val avgDieselPrice: Double,
    val fixedDailyOverhead: Double,
    val factoringPct: Double,
    val targetNetRpm: Double,
    val isDefault: Boolean,
    val updatedAtEpochMs: Long,
)

class DispatchExporter(private val context: Context) {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    suspend fun writeIftaCsvFile(summary: IftaQuarterSummary): File = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, "deadheadiq-ifta-${summary.quarterId}.csv")
        file.writeText(IftaTaxEngine.formatQuarterCsv(summary))
        file
    }

    suspend fun writeAccountantPdfFile(
        summary: IftaQuarterSummary,
        quotes: List<LoadQuoteEntity>,
    ): File = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, "deadheadiq-ifta-pnl-${summary.quarterId}.pdf")
        val renderedWithAndroidPdf = runCatching {
            renderAndroidPdfDocument(file, summary, quotes)
        }.isSuccess
        if (!renderedWithAndroidPdf) {
            file.writeText(buildMinimalFallbackPdf(summary, quotes))
        }
        file
    }

    private fun renderAndroidPdfDocument(
        file: File,
        summary: IftaQuarterSummary,
        quotes: List<LoadQuoteEntity>,
    ) {
        val document = PdfDocument()
        try {
            val rowChunks = summary.rows.chunked(24).ifEmpty { listOf(emptyList()) }
            rowChunks.forEachIndexed { idx, chunk ->
                val pageInfo = PdfDocument.PageInfo.Builder(595, 842, idx + 1).create()
                val page = document.startPage(pageInfo)
                drawAccountantPage(
                    canvas = page.canvas,
                    summary = summary,
                    rows = chunk,
                    quotes = quotes,
                    isFirstPage = idx == 0,
                    isLastPage = idx == rowChunks.lastIndex,
                )
                document.finishPage(page)
            }
            file.outputStream().use { out ->
                document.writeTo(out)
            }
        } finally {
            document.close()
        }
    }

    private fun drawAccountantPage(
        canvas: android.graphics.Canvas,
        summary: IftaQuarterSummary,
        rows: List<IftaStateSpreadRow>,
        quotes: List<LoadQuoteEntity>,
        isFirstPage: Boolean,
        isLastPage: Boolean,
    ) {
        val headerPaint = Paint().apply {
            color = Color.rgb(179, 71, 0)
            textSize = 18f
            isFakeBoldText = true
        }
        val titlePaint = Paint().apply {
            color = Color.rgb(15, 20, 25)
            textSize = 13f
            isFakeBoldText = true
        }
        val bodyPaint = Paint().apply {
            color = Color.rgb(40, 50, 60)
            textSize = 11f
        }

        var y = 48f
        if (isFirstPage) {
            canvas.drawText("DeadheadIQ — Accountant Quarterly IFTA & P&L Report", 40f, y, headerPaint)
            y += 24f
            canvas.drawText(
                String.format(
                    Locale.US,
                    "Quarter: %s | Total Miles: %.1f | Fuel Gal: %.2f | Fleet MPG: %.2f | Net IFTA: $%.2f",
                    summary.quarterId,
                    summary.totalMiles,
                    summary.totalGallons,
                    summary.fleetMpg,
                    summary.totalNetTaxSpreadDollars,
                ),
                40f,
                y,
                bodyPaint,
            )
            y += 28f
        }
        canvas.drawText("State-by-State IFTA Jurisdiction Breakdown", 40f, y, titlePaint)
        y += 18f

        rows.forEach { row ->
            canvas.drawText(
                String.format(
                    Locale.US,
                    "%s (%s): %.0f mi | Burn %.1f gal | Bought %.1f gal | Tax $%.3f | Spread $%.2f",
                    row.stateCode,
                    row.stateName,
                    row.milesDriven,
                    row.taxableGallonsBurned,
                    row.taxPaidGallons,
                    row.taxRatePerGallon,
                    row.netTaxSpreadDollars,
                ),
                40f,
                y,
                bodyPaint,
            )
            y += 16f
        }

        if (isLastPage) {
            y += 18f
            val totalGross = quotes.sumOf { it.grossLinehaul }
            val totalNet = quotes.sumOf { it.netProfit }
            canvas.drawText("Load Profit & Loss Summary (${quotes.size} Recorded Loads)", 40f, y, titlePaint)
            y += 18f
            canvas.drawText(
                String.format(Locale.US, "Gross Linehaul: $%.2f | Total Net Profit: $%.2f", totalGross, totalNet),
                40f,
                y,
                bodyPaint,
            )
        }
    }

    private fun buildMinimalFallbackPdf(
        summary: IftaQuarterSummary,
        quotes: List<LoadQuoteEntity>,
    ): String {
        val totalGross = quotes.sumOf { it.grossLinehaul }
        val totalNet = quotes.sumOf { it.netProfit }
        val line = String.format(
            Locale.US,
            "DeadheadIQ IFTA %s | Miles %.0f | Gal %.1f | NetTax $%.2f | Loads %d | Gross $%.2f | Net $%.2f",
            summary.quarterId,
            summary.totalMiles,
            summary.totalGallons,
            summary.totalNetTaxSpreadDollars,
            quotes.size,
            totalGross,
            totalNet,
        ).replace("(", "[").replace(")", "]")
        val streamContent = "BT /F1 11 Tf 40 780 Td ($line) Tj ET"
        val pageObj =
            "3 0 obj << /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] " +
                "/Contents 4 0 R /Resources << /Font << /F1 5 0 R >> >> >> endobj"
        return """
            %PDF-1.4
            1 0 obj << /Type /Catalog /Pages 2 0 R >> endobj
            2 0 obj << /Type /Pages /Kids [3 0 R] /Count 1 >> endobj
            $pageObj
            4 0 obj << /Length ${streamContent.length} >> stream
            $streamContent
            endstream endobj
            5 0 obj << /Type /Font /Subtype /Type1 /BaseFont /Helvetica >> endobj
            trailer << /Root 1 0 R >>
            %%EOF
        """.trimIndent()
    }

    fun encodeBackupJson(
        quotes: List<LoadQuoteEntity>,
        stops: List<IftaFuelStopEntity>,
        profiles: List<TruckProfileEntity>,
    ): String {
        val bundle = DeadheadBackupBundle(
            exportedAtEpochMs = System.currentTimeMillis(),
            loadQuotes = quotes.map {
                BackupLoadQuote(
                    id = it.id,
                    origin = it.origin,
                    destination = it.destination,
                    brokerName = it.brokerName,
                    loadedMiles = it.loadedMiles,
                    deadheadMiles = it.deadheadMiles,
                    grossLinehaul = it.grossLinehaul,
                    mpg = it.mpg,
                    avgDieselPrice = it.avgDieselPrice,
                    fixedDailyOverhead = it.fixedDailyOverhead,
                    tripDays = it.tripDays,
                    factoringPct = it.factoringPct,
                    lumperAndTolls = it.lumperAndTolls,
                    targetNetRpm = it.targetNetRpm,
                    netProfit = it.netProfit,
                    effectiveAllInRpm = it.effectiveAllInRpm,
                    breakEvenCpm = it.breakEvenCpm,
                    profitGrade = it.profitGrade,
                    createdAtEpochMs = it.createdAtEpochMs,
                    updatedAtEpochMs = it.updatedAtEpochMs,
                )
            },
            fuelStops = stops.map {
                BackupFuelStop(
                    id = it.id,
                    quarterId = it.quarterId,
                    stateCode = it.stateCode,
                    milesDriven = it.milesDriven,
                    fuelGallonsPurchased = it.fuelGallonsPurchased,
                    pricePerGallon = it.pricePerGallon,
                    stationName = it.stationName,
                    customTaxRatePerGallon = it.customTaxRatePerGallon,
                    loggedAtEpochMs = it.loggedAtEpochMs,
                )
            },
            truckProfiles = profiles.map {
                BackupTruckProfile(
                    id = it.id,
                    name = it.name,
                    mpg = it.mpg,
                    avgDieselPrice = it.avgDieselPrice,
                    fixedDailyOverhead = it.fixedDailyOverhead,
                    factoringPct = it.factoringPct,
                    targetNetRpm = it.targetNetRpm,
                    isDefault = it.isDefault,
                    updatedAtEpochMs = it.updatedAtEpochMs,
                )
            },
        )
        return json.encodeToString(DeadheadBackupBundle.serializer(), bundle)
    }

    fun decodeBackupJsonBounded(bytes: ByteArray): Result<DeadheadBackupBundle> {
        return CsvSanitizer.validateImportBytes(bytes).mapCatching { text ->
            val bundle = json.decodeFromString(DeadheadBackupBundle.serializer(), text)
            val totalRecords = bundle.loadQuotes.size + bundle.fuelStops.size + bundle.truckProfiles.size
            require(totalRecords <= CsvSanitizer.MAX_IMPORT_ROWS) {
                "Backup exceeds maximum $totalRecords / ${CsvSanitizer.MAX_IMPORT_ROWS} records."
            }
            bundle
        }
    }
}
