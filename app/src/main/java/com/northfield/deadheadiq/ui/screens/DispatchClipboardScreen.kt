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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.northfield.deadheadiq.R
import com.northfield.deadheadiq.data.billing.AppTier
import com.northfield.deadheadiq.domain.LoadCalculationResult
import com.northfield.deadheadiq.domain.RpmCalculator
import com.northfield.deadheadiq.ui.components.ProfitTachometerDeck
import java.util.Locale
import kotlin.math.roundToInt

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
    val scrollState = rememberScrollState()
    val pdfLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) onExtractDocument(uri, "application/pdf")
    }
    val photoLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onExtractDocument(uri, null)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding(),
    ) {
        ProfitTachometerDeck(
            effectiveAllInRpm = result.effectiveAllInRpm,
            breakEvenCpm = result.breakEvenCpm,
            netProfit = result.netProfit,
            targetNetRpm = form.targetNetRpm,
            counterOfferGross = result.counterOfferGross,
            profitGrade = result.profitGrade,
            onTargetNetRpmChange = { onFormChange(form.copy(targetNetRpm = it)) },
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            DispatchPrimaryInputs(form = form, onFormChange = onFormChange)
            DeadheadSensitivityCard(form = form, result = result, onFormChange = onFormChange)
            DispatchRouteAndRigInputs(form = form, onFormChange = onFormChange)
            CostBreakdownStrip(result = result)
            AiScannerCard(
                tier = tier,
                aiStatusMessage = aiStatusMessage,
                isAiExtracting = isAiExtracting,
                onScanPdf = {
                    if (tier == AppTier.PRO) pdfLauncher.launch(arrayOf("application/pdf")) else onRequireProForAi()
                },
                onScanPhoto = {
                    if (tier == AppTier.PRO) {
                        photoLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    } else {
                        onRequireProForAi()
                    }
                },
            )
            DispatchActionRow(form = form, result = result, onSaveLoadQuote = onSaveLoadQuote)
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun DispatchPrimaryInputs(
    form: DispatchFormState,
    onFormChange: (DispatchFormState) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        ClipboardNumericField(
            value = form.loadedMilesText,
            onValueChange = { onFormChange(form.copy(loadedMilesText = it)) },
            label = stringResource(R.string.label_loaded_miles),
            modifier = Modifier
                .weight(1f)
                .testTag("loaded_miles_input"),
        )
        ClipboardNumericField(
            value = form.deadheadMilesText,
            onValueChange = { onFormChange(form.copy(deadheadMilesText = it)) },
            label = stringResource(R.string.label_deadhead_miles),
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
            label = stringResource(R.string.label_gross_pay),
            modifier = Modifier
                .weight(1f)
                .testTag("gross_linehaul_input"),
        )
        ClipboardNumericField(
            value = form.lumperTollsText,
            onValueChange = { onFormChange(form.copy(lumperTollsText = it)) },
            label = stringResource(R.string.label_lumper_tolls),
            modifier = Modifier
                .weight(1f)
                .testTag("lumper_tolls_input"),
        )
    }
}

@Composable
private fun DeadheadSensitivityCard(
    form: DispatchFormState,
    result: LoadCalculationResult,
    onFormChange: (DispatchFormState) -> Unit,
) {
    val sensitivityPreview = remember(form, result.effectiveAllInRpm) {
        RpmCalculator.deadheadSensitivityCurve(form.toInput())
    }
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        shape = RoundedCornerShape(16.dp),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(text = stringResource(R.string.title_deadhead_sensitivity), style = MaterialTheme.typography.titleMedium)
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
                onValueChange = { onFormChange(form.copy(deadheadMilesText = it.roundToInt().toString())) },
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
}

@Composable
private fun DispatchRouteAndRigInputs(
    form: DispatchFormState,
    onFormChange: (DispatchFormState) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        OutlinedTextField(
            value = form.origin,
            onValueChange = { onFormChange(form.copy(origin = it)) },
            label = { Text(stringResource(R.string.label_origin)) },
            singleLine = true,
            modifier = Modifier
                .weight(1f)
                .testTag("origin_input"),
        )
        OutlinedTextField(
            value = form.destination,
            onValueChange = { onFormChange(form.copy(destination = it)) },
            label = { Text(stringResource(R.string.label_destination)) },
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
            label = stringResource(R.string.label_truck_mpg),
            modifier = Modifier.weight(1f),
        )
        ClipboardNumericField(
            value = form.dieselPriceText,
            onValueChange = { onFormChange(form.copy(dieselPriceText = it)) },
            label = stringResource(R.string.label_diesel_price),
            modifier = Modifier.weight(1f),
        )
        ClipboardNumericField(
            value = form.factoringPctText,
            onValueChange = { onFormChange(form.copy(factoringPctText = it)) },
            label = stringResource(R.string.label_factor_pct),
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
            label = stringResource(R.string.label_daily_fixed),
            modifier = Modifier.weight(1f),
        )
        ClipboardNumericField(
            value = form.tripDaysText,
            onValueChange = { onFormChange(form.copy(tripDaysText = it)) },
            label = stringResource(R.string.label_trip_days),
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun CostBreakdownStrip(result: LoadCalculationResult) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(14.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            CostCell(stringResource(R.string.cost_fuel), result.fuelCost, modifier = Modifier.weight(1f))
            CostCell(stringResource(R.string.cost_overhead), result.overheadCost, modifier = Modifier.weight(1f))
            CostCell(stringResource(R.string.cost_factoring), result.factoringFee, modifier = Modifier.weight(1f))
            CostCell(
                label = stringResource(R.string.cost_loaded_rpm),
                amount = result.loadedOnlyRpm,
                modifier = Modifier.weight(1f),
                isRate = true,
            )
        }
    }
}

@Composable
private fun AiScannerCard(
    tier: AppTier,
    aiStatusMessage: String?,
    isAiExtracting: Boolean,
    onScanPdf: () -> Unit,
    onScanPhoto: () -> Unit,
) {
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
                        stringResource(R.string.ai_scanner_title_pro)
                    } else {
                        stringResource(R.string.ai_scanner_title_free)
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
                    onClick = onScanPdf,
                    enabled = !isAiExtracting,
                    modifier = Modifier
                        .weight(1f)
                        .sizeIn(minHeight = 48.dp)
                        .testTag("scan_ratecon_pdf_button"),
                ) {
                    Text(
                        if (isAiExtracting) {
                            stringResource(R.string.ai_scanning)
                        } else {
                            stringResource(R.string.ai_scan_pdf)
                        },
                    )
                }
                OutlinedButton(
                    onClick = onScanPhoto,
                    enabled = !isAiExtracting,
                    modifier = Modifier
                        .weight(1f)
                        .sizeIn(minHeight = 48.dp)
                        .testTag("scan_receipt_photo_button"),
                ) {
                    Text(stringResource(R.string.ai_scan_photo))
                }
            }
        }
    }
}

@Composable
private fun DispatchActionRow(
    form: DispatchFormState,
    result: LoadCalculationResult,
    onSaveLoadQuote: () -> Unit,
) {
    val context = LocalContext.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        val shareChooserTitle = stringResource(R.string.share_summary_chooser)
        Button(
            onClick = onSaveLoadQuote,
            modifier = Modifier
                .weight(1.4f)
                .sizeIn(minHeight = 50.dp)
                .testTag("save_load_button"),
        ) {
            Icon(Icons.Default.BookmarkAdd, contentDescription = null)
            Spacer(modifier = Modifier.padding(horizontal = 4.dp))
            Text(stringResource(R.string.save_load_cta))
        }

        OutlinedButton(
            onClick = {
                val summary = RpmCalculator.formatPlainTextSummary(form.toInput(), result)
                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, summary)
                }
                context.startActivity(Intent.createChooser(sendIntent, shareChooserTitle))
            },
            modifier = Modifier
                .weight(1f)
                .sizeIn(minHeight = 50.dp)
                .testTag("share_summary_button"),
        ) {
            Icon(Icons.Default.Share, contentDescription = stringResource(R.string.cd_share_summary))
            Spacer(modifier = Modifier.padding(horizontal = 3.dp))
            Text(stringResource(R.string.action_share))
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
        onValueChange = { raw -> onValueChange(sanitizeDecimalInput(raw)) },
        label = { Text(label, maxLines = 2) },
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
    modifier: Modifier = Modifier,
    isRate: Boolean = false,
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = if (isRate) String.format(Locale.US, "$%.2f", amount) else String.format(Locale.US, "$%.0f", amount),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
    }
}
