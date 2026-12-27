package com.northfield.deadheadiq.data.ai

import android.content.Context
import android.net.Uri
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.content
import com.northfield.deadheadiq.domain.ExtractedDispatchDocument
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.ByteArrayOutputStream
import java.io.InputStream

class RateConAiExtractor(private val context: Context) {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    suspend fun extractFromUri(
        uri: Uri,
        mimeTypeHint: String? = null,
    ): Result<ExtractedDispatchDocument> = withContext(Dispatchers.IO) {
        val resolvedMime = mimeTypeHint
            ?: context.contentResolver.getType(uri)
            ?: inferMimeFromUri(uri)

        val bytes = try {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                val buffer = readStreamBounded(stream, MAX_UPLOAD_BYTES)
                if (buffer == null) {
                    return@withContext Result.failure(
                        IllegalArgumentException("Document exceeds 10 MB inline limit."),
                    )
                }
                buffer
            }
        } catch (e: Exception) {
            return@withContext Result.failure(e)
        } ?: return@withContext Result.failure(IllegalArgumentException("Could not read selected file."))

        if (FirebaseApp.getApps(context).isNotEmpty()) {
            val liveResult = runCatching {
                val model = Firebase.ai(backend = GenerativeBackend.googleAI())
                    .generativeModel(GEMINI_MODEL)
                val prompt = content {
                    inlineData(bytes, resolvedMime)
                    text(EXTRACTION_PROMPT)
                }
                val response = model.generateContent(prompt)
                parseAiJsonResponse(response.text.orEmpty(), sourceMode = "GEMINI_2_5_FLASH")
            }
            if (liveResult.isSuccess) {
                return@withContext liveResult
            }
        }

        // Deterministic offline / CI preview parser fallback
        val fallbackText = runCatching { bytes.decodeToString() }.getOrDefault("")
        Result.success(parseOfflineTextFallback(fallbackText, resolvedMime))
    }

    fun parseAiJsonResponse(
        rawText: String,
        sourceMode: String = "GEMINI_2_5_FLASH",
    ): ExtractedDispatchDocument {
        val cleaned = rawText
            .trim()
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
        val start = cleaned.indexOf('{')
        val end = cleaned.lastIndexOf('}')
        val jsonSlice = if (start >= 0 && end > start) cleaned.substring(start, end + 1) else cleaned
        val decoded = json.decodeFromString(ExtractedDispatchDocument.serializer(), jsonSlice)
        return decoded.copy(sourceMode = sourceMode)
    }

    fun parseOfflineTextFallback(
        rawText: String,
        mimeType: String,
    ): ExtractedDispatchDocument {
        val linehaulMatch = Regex("""(?:rate|linehaul|total|pay)\D{0,12}\$?(\d{3,5}(?:\.\d{1,2})?)""", RegexOption.IGNORE_CASE)
            .find(rawText)
            ?.groupValues?.getOrNull(1)?.toDoubleOrNull()
        val milesMatch = Regex("""(\d{2,4}(?:\.\d{1,2})?)\s*(?:mi|miles)""", RegexOption.IGNORE_CASE)
            .find(rawText)
            ?.groupValues?.getOrNull(1)?.toDoubleOrNull()
        val gallonsMatch = Regex("""(\d{1,4}(?:\.\d{1,3})?)\s*(?:gal|gallons)""", RegexOption.IGNORE_CASE)
            .find(rawText)
            ?.groupValues?.getOrNull(1)?.toDoubleOrNull()

        val isFuel = mimeType.startsWith("image/") && gallonsMatch != null
        return if (isFuel || rawText.contains("diesel", ignoreCase = true)) {
            ExtractedDispatchDocument(
                documentType = "FUEL_RECEIPT",
                fuelGallons = gallonsMatch ?: 118.4,
                fuelStateCode = "TX",
                fuelPricePerGallon = 3.79,
                sourceMode = "OFFLINE_PREVIEW",
                confidenceNote = "Offline receipt preview (connect Firebase AI for live OCR).",
            )
        } else {
            ExtractedDispatchDocument(
                documentType = "RATE_CON",
                origin = "Dallas, TX",
                destination = "Nashville, TN",
                brokerName = "Sample Freight Brokerage",
                loadedMiles = milesMatch ?: 664.0,
                deadheadMiles = 58.0,
                grossLinehaul = linehaulMatch ?: 2280.0,
                detentionTerms = "$50/hr after 2 hrs",
                sourceMode = "OFFLINE_PREVIEW",
                confidenceNote = "Offline rate-con preview (connect Firebase AI for live extraction).",
            )
        }
    }

    private fun readStreamBounded(
        stream: InputStream,
        maxBytes: Int,
    ): ByteArray? {
        val out = ByteArrayOutputStream()
        val chunk = ByteArray(8192)
        var total = 0
        while (true) {
            val read = stream.read(chunk)
            if (read <= 0) break
            total += read
            if (total > maxBytes) return null
            out.write(chunk, 0, read)
        }
        return out.toByteArray()
    }

    private fun inferMimeFromUri(uri: Uri): String {
        val path = uri.toString().lowercase()
        return when {
            path.endsWith(".pdf") -> "application/pdf"
            path.endsWith(".png") -> "image/png"
            else -> "image/jpeg"
        }
    }

    companion object {
        const val GEMINI_MODEL = "gemini-2.5-flash"
        const val MAX_UPLOAD_BYTES = 10 * 1024 * 1024

        private val EXTRACTION_PROMPT = """
            Extract trucking rate confirmation or diesel fuel receipt fields as strict JSON ONLY.
            Use this exact schema:
            {
              "documentType": "RATE_CON or FUEL_RECEIPT",
              "origin": "City, ST",
              "destination": "City, ST",
              "brokerName": "string",
              "loadedMiles": 0.0,
              "deadheadMiles": 0.0,
              "grossLinehaul": 0.0,
              "detentionTerms": "string",
              "fuelGallons": 0.0,
              "fuelStateCode": "2-letter US/CA code",
              "fuelPricePerGallon": 0.0,
              "confidenceNote": "brief note"
            }
        """.trimIndent()
    }
}
