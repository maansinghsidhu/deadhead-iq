package com.northfield.deadheadiq.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.northfield.deadheadiq.data.billing.AppTier
import com.northfield.deadheadiq.domain.LoadCalculationInput
import com.northfield.deadheadiq.domain.LoadCalculationResult
import com.northfield.deadheadiq.domain.RpmCalculator
import com.northfield.deadheadiq.ui.components.ProfitTachometerDeck
import java.util.Locale
import kotlin.math.roundToInt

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

@Composable
fun DispatchClipboardScreen(
    form: DispatchFormState,
    result: LoadCalculationResult,
    tier: AppTier,
    aiStatusMessage: String?,
    isAiExtracting: Boolean,
    onFormChange: (DispatchFormState) -> Unit,
    onSaveLoadQuote: () -> Unit,
    onExtractDocument: (Uri, String?) -> Unit,
    onRequireProForAi: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    val pdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            onExtractDocument(uri, "application/pdf")
        }
    }

    val photoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            onExtractDocument(uri, null)
        }
    }

    val sensitivityPreview = remember(form, result.effectiveAllInRpm) {
        RpmCalculator.deadheadSensitivityCurve(form.toInput())
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding(),
    ) {
        // Persistent Top Profit Tachometer Header
        ProfitTachometerDeck(
            effectiveAllInRpm = result.effectiveAllInRpm,
            breakEvenCpm = result.breakEvenCpm,
            netProfit = result.netProfit,
            targetNetRpm = form.targetNetRpm,
            counterOfferGross = result.counterOfferGross,
            profitGrade = result.profitGrade,
            onTargetNetRpmChange = { newTarget ->
                onFormChange(form.copy(targetNetRpm = newTarget))
            },
        )

        // Split-Pane Dispatch Clipboard Body
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Dual-Column Core Rate & Deadhead Inputs
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ClipboardNumericField(
                    value = form.loadedMilesText,
                    onValueChange = { onFormChange(form.copy(loadedMilesText = it)) },
                    label = "Loaded Mi",
                    modifier = Modifier
                        .weight(1f)
                        .testTag("loaded_miles_input"),
                )
                ClipboardNumericField(
                    value = form.deadheadMilesText,
                    onValueChange = { onFormChange(form.copy(deadheadMilesText = it)) },
                    label = "Deadhead Mi",
                    modifier = Modifier
                        .weight(1f)
                        .testTag("deadhead_miles_input"),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ClipboardNumericField(
                    value = form.grossLinehaulText,
                    onValueChange = { onFormChange(form.copy(grossLinehaulText = it)) },
                    label = "Gross Pay ($)",
                    modifier = Modifier
                        .weight(1f)
                        .testTag("gross_linehaul_input"),
                )
                ClipboardNumericField(
                    value = form.lumperTollsText,
                    onValueChange = { onFormChange(form.copy(lumperTollsText = it)) },
                    label = "Lumper/Tolls ($)",
                    modifier = Modifier
                        .weight(1f)
                        .testTag("lumper_tolls_input"),
                )
            }

            // Deadhead Mile Sensitivity Slider
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                ),
                shape = RoundedCornerShape(16.dp),
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "Deadhead Sensitivity",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = String.format(
                                Locale.US,
                                "%.0f mi (%.1f%% DH)",
                                form.deadheadMilesText.toDoubleOrNull() ?: 0.0,
                                result.deadheadRatioPct,
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Slider(
                        value = (form.deadheadMilesText.toFloatOrNull() ?: 0f).coerceIn(0f, 300f),
                        onValueChange = { sliderVal ->
                            onFormChange(form.copy(deadheadMilesText = sliderVal.roundToInt().toString()))
                        },
                        valueRange = 0f..300f,
                        modifier = Modifier.testTag("deadhead_slider"),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        sensitivityPreview.take(4).forEach { (dh, rpm) ->
                            Text(
                                text = String.format(Locale.US, "+%.0fmi: $%.2f", dh, rpm),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            // Dual-Column Route & Rig Expenses
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = form.origin,
                    onValueChange = { onFormChange(form.copy(origin = it)) },
                    label = { Text("Origin") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("origin_input"),
                )
                OutlinedTextField(
                    value = form.destination,
                    onValueChange = { onFormChange(form.copy(destination = it)) },
                    label = { Text("Destination") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("destination_input"),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ClipboardNumericField(
                    value = form.mpgText,
                    onValueChange = { onFormChange(form.copy(mpgText = it)) },
                    label = "Truck MPG",
                    modifier = Modifier.weight(1f),
                )
                ClipboardNumericField(
                    value = form.dieselPriceText,
                    onValueChange = { onFormChange(form.copy(dieselPriceText = it)) },
                    label = "Diesel $/gal",
                    modifier = Modifier.weight(1f),
                )
                ClipboardNumericField(
                    value = form.factoringPctText,
                    onValueChange = { onFormChange(form.copy(factoringPctText = it)) },
                    label = "Factor %",
                    modifier = Modifier.weight(1f),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ClipboardNumericField(
                    value = form.dailyOverheadText,
                    onValueChange = { onFormChange(form.copy(dailyOverheadText = it)) },
                    label = "Daily Fixed ($)",
                    modifier = Modifier.weight(1f),
                )
                ClipboardNumericField(
                    value = form.tripDaysText,
                    onValueChange = { onFormChange(form.copy(tripDaysText = it)) },
                    label = "Trip Days",
                    modifier = Modifier.weight(1f),
                )
            }

            // Cost Breakdown Strip
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(14.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    CostCell("Fuel", result.fuelCost)
                    CostCell("Overhead", result.overheadCost)
                    CostCell("Factoring", result.factoringFee)
                    CostCell("Loaded RPM", result.loadedOnlyRpm, isRate = true)
                }
            }

            // Gemini 2.5 Flash Rate-Con / Receipt Multimodal Extractor
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                ),
                shape = RoundedCornerShape(16.dp),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                        )
                        Text(
                            text = if (tier == AppTier.PRO) {
                                "Gemini 2.5 Flash Rate-Con & Receipt Scanner"
                            } else {
                                "Rate-Con & Receipt AI Scanner (Pro)"
                            },
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                    if (!aiStatusMessage.isNullOrBlank()) {
                        Text(
                            text = aiStatusMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.testTag("ai_status_text"),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = {
                                if (tier == AppTier.PRO) {
                                    pdfLauncher.launch(arrayOf("application/pdf"))
                                } else {
                                    onRequireProForAi()
                                }
                            },
                            enabled = !isAiExtracting,
                            modifier = Modifier
                                .weight(1f)
                                .sizeIn(minHeight = 48.dp)
                                .testTag("scan_ratecon_pdf_button"),
                        ) {
                            Text(if (isAiExtracting) "Scanning..." else "Scan PDF")
                        }
                        OutlinedButton(
                            onClick = {
                                if (tier == AppTier.PRO) {
                                    photoLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                                    )
                                } else {
                                    onRequireProForAi()
                                }
                            },
                            enabled = !isAiExtracting,
                            modifier = Modifier
                                .weight(1f)
                                .sizeIn(minHeight = 48.dp)
                                .testTag("scan_receipt_photo_button"),
                        ) {
                            Text("Scan Photo")
                        }
                    }
                }
            }

            // Primary Action Bar: Save Load + Share Plain-Text Summary
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = onSaveLoadQuote,
                    modifier = Modifier
                        .weight(1.4f)
                        .sizeIn(minHeight = 50.dp)
                        .testTag("save_load_button"),
                ) {
                    Icon(Icons.Default.BookmarkAdd, contentDescription = null)
                    Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                    Text("Save Load Quote")
                }

                OutlinedButton(
                    onClick = {
                        val summary = RpmCalculator.formatPlainTextSummary(form.toInput(), result)
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, summary)
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "Share Load Summary"))
                    },
                    modifier = Modifier
                        .weight(1f)
                        .sizeIn(minHeight = 50.dp)
                        .testTag("share_summary_button"),
                ) {
                    Icon(Icons.Default.Share, contentDescription = "Share summary")
                    Spacer(modifier = Modifier.padding(horizontal = 3.dp))
                    Text("Share")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun ClipboardNumericField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = value,
        onValueChange = { raw ->
            val filtered = raw.filter { it.isDigit() || it == '.' }
            onValueChange(filtered)
        },
        label = { Text(label, maxLines = 1) },
        singleLine = true,
        textStyle = MaterialTheme.typography.titleMedium,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = modifier,
    )
}

@Composable
private fun CostCell(
    label: String,
    amount: Double,
    isRate: Boolean = false,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = if (isRate) {
                String.format(Locale.US, "$%.2f", amount)
            } else {
                String.format(Locale.US, "$%.0f", amount)
            },
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
    }
}
