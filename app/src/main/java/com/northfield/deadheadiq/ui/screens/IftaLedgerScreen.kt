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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.northfield.deadheadiq.data.billing.AppTier
import com.northfield.deadheadiq.data.local.IftaFuelStopEntity
import com.northfield.deadheadiq.domain.IftaQuarterSummary
import com.northfield.deadheadiq.domain.IftaTaxRates
import java.io.File
import java.util.Locale

private val QUARTER_OPTIONS = listOf("2026-Q4", "2026-Q3", "2026-Q2", "2026-Q1")
private val QUICK_STATES = listOf("TX", "CA", "PA", "IL", "OH", "GA", "IN", "FL", "NC", "NY")

@OptIn(ExperimentalLayoutApi::class)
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
    val context = LocalContext.current

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Quarterly IFTA Fuel & Miles Ledger",
                    style = MaterialTheme.typography.headlineMedium,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    QUARTER_OPTIONS.forEachIndexed { index, q ->
                        val locked = index > 0 && tier == AppTier.FREE
                        FilterChip(
                            selected = q == activeQuarter,
                            onClick = {
                                if (locked) onRequirePro() else onSelectQuarter(q)
                            },
                            label = { Text(if (locked) "$q (Pro)" else q) },
                            modifier = Modifier.testTag("quarter_chip_$q"),
                        )
                    }
                }
            }
        }

        // Quarter Summary Card
        item {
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        SummaryStat("Total Miles", String.format(Locale.US, "%.0f mi", summary.totalMiles))
                        SummaryStat("Fuel Purchased", String.format(Locale.US, "%.1f gal", summary.totalGallons))
                        SummaryStat(
                            "Net IFTA Spread",
                            String.format(Locale.US, "$%.2f", summary.totalNetTaxSpreadDollars),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Button(
                            onClick = onOpenFuelDialog,
                            modifier = Modifier
                                .weight(1f)
                                .sizeIn(minHeight = 48.dp)
                                .testTag("add_fuel_stop_button"),
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(modifier = Modifier.padding(horizontal = 3.dp))
                            Text("Log Fuel Stop")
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
                            Text("Export CSV")
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            if (tier == AppTier.PRO) onExportAccountantPdf() else onRequirePro()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .sizeIn(minHeight = 48.dp)
                            .testTag("export_ifta_pdf_button"),
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null)
                        Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                        Text(
                            if (tier == AppTier.PRO) {
                                "Export Accountant PDF & P&L Bundle"
                            } else {
                                "Accountant IFTA & P&L PDF Bundle (Pro)"
                            },
                        )
                    }

                    if (!exportStatusMessage.isNullOrBlank()) {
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
                                    text = exportStatusMessage,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.weight(1f),
                                )
                                if (lastExportFile != null && lastExportFile.exists()) {
                                    TextButton(
                                        onClick = {
                                            val uri = FileProvider.getUriForFile(
                                                context,
                                                "${context.packageName}.fileprovider",
                                                lastExportFile,
                                            )
                                            val intent = Intent(Intent.ACTION_SEND).apply {
                                                type = if (lastExportFile.extension == "pdf") {
                                                    "application/pdf"
                                                } else {
                                                    "text/csv"
                                                }
                                                putExtra(Intent.EXTRA_STREAM, uri)
                                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                            }
                                            context.startActivity(Intent.createChooser(intent, "Share IFTA Report"))
                                        },
                                    ) {
                                        Text("Share")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (summary.rows.isEmpty()) {
            item {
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
                        Icon(
                            imageVector = Icons.Default.LocalGasStation,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = "No state mileage or fuel stops logged for $activeQuarter yet.",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = "Tap Log Fuel Stop to record state odometer miles and diesel gallons.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        } else {
            item {
                Text(
                    text = "State-by-State Tax Spread",
                    style = MaterialTheme.typography.titleLarge,
                )
            }
            items(summary.rows, key = { it.stateCode }) { row ->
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
                                text = if (row.netTaxSpreadDollars > 0.0) "Owed" else "Credit",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Recent Fuel & State Entries (${fuelStops.size})",
                    style = MaterialTheme.typography.titleLarge,
                )
            }
            items(fuelStops, key = { it.id }) { stop ->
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
                                text = "${stop.stateCode} · ${stop.stationName.ifBlank { "Diesel Stop" }}",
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
                            onClick = { onDeleteFuelStop(stop.id) },
                            modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = "Delete fuel stop",
                            )
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }

    if (showFuelDialog) {
        LogFuelStopDialog(
            onDismiss = onDismissFuelDialog,
            onSave = onLogFuelStop,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LogFuelStopDialog(
    onDismiss: () -> Unit,
    onSave: (stateCode: String, miles: Double, gallons: Double, pricePerGal: Double, station: String) -> Unit,
) {
    var stateCode by remember { mutableStateOf("TX") }
    var milesText by remember { mutableStateOf("320") }
    var gallonsText by remember { mutableStateOf("65") }
    var priceText by remember { mutableStateOf("3.85") }
    var stationText by remember { mutableStateOf("") }

    val jurisdiction = remember(stateCode) { IftaTaxRates.findByCode(stateCode) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log IFTA Fuel & State Miles") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    QUICK_STATES.forEach { code ->
                        FilterChip(
                            selected = stateCode.equals(code, ignoreCase = true),
                            onClick = { stateCode = code },
                            label = { Text(code) },
                            modifier = Modifier.testTag("state_chip_$code"),
                        )
                    }
                }
                OutlinedTextField(
                    value = stateCode,
                    onValueChange = { stateCode = it.uppercase().take(2) },
                    label = { Text("State Code (${jurisdiction.name}: $${jurisdiction.dieselTaxRatePerGallon}/gal)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("fuel_state_input"),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = milesText,
                        onValueChange = { milesText = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("State Miles") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("fuel_miles_input"),
                    )
                    OutlinedTextField(
                        value = gallonsText,
                        onValueChange = { gallonsText = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Gallons") },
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
                        onValueChange = { priceText = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("$/Gallon") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("fuel_price_input"),
                    )
                    OutlinedTextField(
                        value = stationText,
                        onValueChange = { stationText = it },
                        label = { Text("Truck Stop") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1.3f)
                            .testTag("fuel_station_input"),
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        stateCode.ifBlank { "TX" },
                        milesText.toDoubleOrNull() ?: 0.0,
                        gallonsText.toDoubleOrNull() ?: 0.0,
                        priceText.toDoubleOrNull() ?: 3.85,
                        stationText.trim(),
                    )
                },
                modifier = Modifier.testTag("save_fuel_stop_button"),
            ) {
                Text("Save Stop")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}

@Composable
private fun SummaryStat(
    label: String,
    value: String,
) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
    }
}
