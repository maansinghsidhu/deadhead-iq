package com.northfield.deadheadiq.ui.screens

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.northfield.deadheadiq.R
import com.northfield.deadheadiq.data.billing.AppTier
import com.northfield.deadheadiq.data.local.IftaFuelStopEntity
import com.northfield.deadheadiq.domain.IftaQuarterSummary
import com.northfield.deadheadiq.domain.IftaStateSpreadRow
import com.northfield.deadheadiq.domain.IftaTaxRates
import java.io.File
import java.util.Locale

private val QUARTER_OPTIONS = listOf("2026-Q4", "2026-Q3", "2026-Q2", "2026-Q1")
private val QUICK_STATES = listOf("TX", "CA", "PA", "IL", "OH", "GA", "IN", "FL", "NC", "NY")

@Composable
fun IftaLedgerScreen(
    activeQuarter: String,
    summary: IftaQuarterSummary,
    fuelStops: List<IftaFuelStopEntity>,
    tier: AppTier,
    showFuelDialog: Boolean,
    lastExportFile: File?,
    exportStatusMessage: String?,
    onSelectQuarter: (String) -> Unit,
    onOpenFuelDialog: () -> Unit,
    onDismissFuelDialog: () -> Unit,
    onLogFuelStop: (stateCode: String, miles: Double, gallons: Double, pricePerGal: Double, station: String) -> Unit,
    onDeleteFuelStop: (String) -> Unit,
    onExportCsv: () -> Unit,
    onExportAccountantPdf: () -> Unit,
    onRequirePro: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag("ifta_lazy_list"),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            QuarterSelectorHeader(
                activeQuarter = activeQuarter,
                tier = tier,
                onSelectQuarter = onSelectQuarter,
                onRequirePro = onRequirePro,
            )
        }
        item {
            IftaSummaryCard(
                summary = summary,
                tier = tier,
                lastExportFile = lastExportFile,
                exportStatusMessage = exportStatusMessage,
                onOpenFuelDialog = onOpenFuelDialog,
                onExportCsv = onExportCsv,
                onExportAccountantPdf = onExportAccountantPdf,
                onRequirePro = onRequirePro,
            )
        }
        if (summary.rows.isEmpty()) {
            item { EmptyIftaCard(activeQuarter = activeQuarter) }
        } else {
            item {
                Text(text = stringResource(R.string.ifta_state_spread_header), style = MaterialTheme.typography.titleLarge)
            }
            items(summary.rows, key = { it.stateCode }) { row ->
                IftaStateRowCard(row = row)
            }
            item {
                Text(
                    text = stringResource(R.string.ifta_recent_entries_header, fuelStops.size),
                    style = MaterialTheme.typography.titleLarge,
                )
            }
            items(fuelStops, key = { it.id }) { stop ->
                FuelStopCard(stop = stop, onDelete = { onDeleteFuelStop(stop.id) })
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }

    if (showFuelDialog) {
        LogFuelStopDialog(onDismiss = onDismissFuelDialog, onSave = onLogFuelStop)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuarterSelectorHeader(
    activeQuarter: String,
    tier: AppTier,
    onSelectQuarter: (String) -> Unit,
    onRequirePro: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(text = stringResource(R.string.ifta_header_title), style = MaterialTheme.typography.headlineMedium)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            QUARTER_OPTIONS.forEachIndexed { index, q ->
                val locked = index > 0 && tier == AppTier.FREE
                FilterChip(
                    selected = q == activeQuarter,
                    onClick = { if (locked) onRequirePro() else onSelectQuarter(q) },
                    label = { Text(if (locked) stringResource(R.string.ifta_quarter_pro_format, q) else q) },
                    modifier = Modifier.testTag("quarter_chip_$q"),
                )
            }
        }
    }
}

@Composable
private fun IftaSummaryCard(
    summary: IftaQuarterSummary,
    tier: AppTier,
    lastExportFile: File?,
    exportStatusMessage: String?,
    onOpenFuelDialog: () -> Unit,
    onExportCsv: () -> Unit,
    onExportAccountantPdf: () -> Unit,
    onRequirePro: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(18.dp),
        tonalElevation = 2.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SummaryStat(
                    stringResource(R.string.ifta_stat_total_miles),
                    String.format(Locale.US, "%.0f mi", summary.totalMiles),
                    Modifier.weight(1f),
                )
                SummaryStat(
                    stringResource(R.string.ifta_stat_fuel_purchased),
                    String.format(Locale.US, "%.1f gal", summary.totalGallons),
                    Modifier.weight(1f),
                )
                SummaryStat(
                    stringResource(R.string.ifta_stat_net_spread),
                    String.format(Locale.US, "$%.2f", summary.totalNetTaxSpreadDollars),
                    Modifier.weight(1f),
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onOpenFuelDialog,
                    modifier = Modifier
                        .weight(1f)
                        .sizeIn(minHeight = 48.dp)
                        .testTag("add_fuel_stop_button"),
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.padding(horizontal = 3.dp))
                    Text(stringResource(R.string.log_fuel_cta))
                }
                OutlinedButton(
                    onClick = onExportCsv,
                    modifier = Modifier
                        .weight(1f)
                        .sizeIn(minHeight = 48.dp)
                        .testTag("export_ifta_csv_button"),
                ) {
                    Icon(Icons.Default.Download, contentDescription = null)
                    Spacer(modifier = Modifier.padding(horizontal = 3.dp))
                    Text(stringResource(R.string.export_csv_cta))
                }
            }
            OutlinedButton(
                onClick = { if (tier == AppTier.PRO) onExportAccountantPdf() else onRequirePro() },
                modifier = Modifier
                    .fillMaxWidth()
                    .sizeIn(minHeight = 48.dp)
                    .testTag("export_ifta_pdf_button"),
            ) {
                Icon(Icons.Default.PictureAsPdf, contentDescription = null)
                Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                Text(
                    if (tier == AppTier.PRO) {
                        stringResource(R.string.ifta_export_pdf_pro)
                    } else {
                        stringResource(R.string.ifta_export_pdf_free)
                    },
                )
            }
            if (!exportStatusMessage.isNullOrBlank()) {
                ExportStatusBanner(message = exportStatusMessage, exportFile = lastExportFile)
            }
        }
    }
}

@Composable
private fun ExportStatusBanner(
    message: String,
    exportFile: File?,
) {
    val context = LocalContext.current
    Surface(
        color = MaterialTheme.colorScheme.tertiaryContainer,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("export_status_banner"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier.weight(1f),
            )
            if (exportFile != null && exportFile.exists()) {
                val shareReportChooser = stringResource(R.string.ifta_share_report_chooser)
                TextButton(
                    onClick = {
                        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", exportFile)
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = if (exportFile.extension == "pdf") "application/pdf" else "text/csv"
                            putExtra(Intent.EXTRA_STREAM, uri)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        context.startActivity(Intent.createChooser(intent, shareReportChooser))
                    },
                ) {
                    Text(stringResource(R.string.action_share))
                }
            }
        }
    }
}

@Composable
private fun EmptyIftaCard(activeQuarter: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(Icons.Default.LocalGasStation, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Text(
                text = stringResource(R.string.ifta_empty_title, activeQuarter),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = stringResource(R.string.ifta_empty_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun IftaStateRowCard(row: IftaStateSpreadRow) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        shape = RoundedCornerShape(14.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${row.stateCode} · ${row.stateName}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = String.format(
                        Locale.US,
                        "%.0f mi | Bought %.1f gal | Tax $%.3f/gal",
                        row.milesDriven,
                        row.taxPaidGallons,
                        row.taxRatePerGallon,
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = String.format(Locale.US, "$%.2f", row.netTaxSpreadDollars),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (row.netTaxSpreadDollars > 0.0) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.tertiary
                    },
                )
                Text(
                    text = if (row.netTaxSpreadDollars > 0.0) {
                        stringResource(R.string.ifta_status_owed)
                    } else {
                        stringResource(R.string.ifta_status_credit)
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun FuelStopCard(
    stop: IftaFuelStopEntity,
    onDelete: () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = RoundedCornerShape(14.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${stop.stateCode} · ${stop.stationName.ifBlank { stringResource(R.string.ifta_default_station) }}",
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = String.format(
                        Locale.US,
                        "%.0f mi | %.1f gal @ $%.2f/gal",
                        stop.milesDriven,
                        stop.fuelGallonsPurchased,
                        stop.pricePerGallon,
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp),
            ) {
                Icon(Icons.Default.DeleteOutline, contentDescription = stringResource(R.string.cd_delete_fuel_stop))
            }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun LogFuelStopDialog(
    onDismiss: () -> Unit,
    onSave: (stateCode: String, miles: Double, gallons: Double, pricePerGal: Double, station: String) -> Unit,
) {
    var stateCode by rememberSaveable { mutableStateOf("TX") }
    var milesText by rememberSaveable { mutableStateOf("320") }
    var gallonsText by rememberSaveable { mutableStateOf("65") }
    var priceText by rememberSaveable { mutableStateOf("3.85") }
    var stationText by rememberSaveable { mutableStateOf("") }
    var validationError by rememberSaveable { mutableStateOf<String?>(null) }
    val emptyStopError = stringResource(R.string.dialog_log_fuel_validation_error)

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        title = { Text(stringResource(R.string.dialog_log_fuel_title)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FuelStopDialogFields(
                    stateCode = stateCode,
                    milesText = milesText,
                    gallonsText = gallonsText,
                    priceText = priceText,
                    stationText = stationText,
                    onStateChange = { stateCode = it },
                    onMilesChange = {
                        milesText = it
                        validationError = null
                    },
                    onGallonsChange = {
                        gallonsText = it
                        validationError = null
                    },
                    onPriceChange = { priceText = it },
                    onStationChange = { stationText = it },
                )
                validationError?.let { errorMsg ->
                    Text(
                        text = errorMsg,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsedMiles = milesText.toDoubleOrNull() ?: 0.0
                    val parsedGallons = gallonsText.toDoubleOrNull() ?: 0.0
                    val parsedPrice = priceText.toDoubleOrNull() ?: 3.85
                    if (parsedMiles <= 0.0 && parsedGallons <= 0.0) {
                        validationError = emptyStopError
                    } else {
                        onSave(
                            stateCode.ifBlank { "TX" },
                            parsedMiles,
                            parsedGallons,
                            parsedPrice,
                            stationText.trim(),
                        )
                    }
                },
                modifier = Modifier.testTag("save_fuel_stop_button"),
            ) {
                Text(stringResource(R.string.dialog_save_stop))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.dialog_cancel)) } },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FuelStopDialogFields(
    stateCode: String,
    milesText: String,
    gallonsText: String,
    priceText: String,
    stationText: String,
    onStateChange: (String) -> Unit,
    onMilesChange: (String) -> Unit,
    onGallonsChange: (String) -> Unit,
    onPriceChange: (String) -> Unit,
    onStationChange: (String) -> Unit,
) {
    val jurisdiction = remember(stateCode) { IftaTaxRates.findByCode(stateCode) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            QUICK_STATES.forEach { code ->
                FilterChip(
                    selected = stateCode.equals(code, ignoreCase = true),
                    onClick = { onStateChange(code) },
                    label = { Text(code) },
                    modifier = Modifier.testTag("state_chip_$code"),
                )
            }
        }
        OutlinedTextField(
            value = stateCode,
            onValueChange = { onStateChange(it.uppercase().take(2)) },
            label = {
                Text(
                    stringResource(
                        R.string.dialog_log_fuel_state_label,
                        jurisdiction.name,
                        jurisdiction.dieselTaxRatePerGallon,
                    ),
                )
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("fuel_state_input"),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = milesText,
                onValueChange = { onMilesChange(sanitizeDecimalInput(it)) },
                label = { Text(stringResource(R.string.dialog_log_fuel_miles)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("fuel_miles_input"),
            )
            OutlinedTextField(
                value = gallonsText,
                onValueChange = { onGallonsChange(sanitizeDecimalInput(it)) },
                label = { Text(stringResource(R.string.dialog_log_fuel_gallons)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("fuel_gallons_input"),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = priceText,
                onValueChange = { onPriceChange(sanitizeDecimalInput(it)) },
                label = { Text(stringResource(R.string.dialog_log_fuel_price)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("fuel_price_input"),
            )
            OutlinedTextField(
                value = stationText,
                onValueChange = onStationChange,
                label = { Text(stringResource(R.string.dialog_log_fuel_station)) },
                singleLine = true,
                modifier = Modifier
                    .weight(1.3f)
                    .testTag("fuel_station_input"),
            )
        }
    }
}

@Composable
private fun SummaryStat(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(text = label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    }
}
