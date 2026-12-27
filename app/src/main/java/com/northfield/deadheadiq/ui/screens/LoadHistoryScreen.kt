package com.northfield.deadheadiq.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.northfield.deadheadiq.R
import com.northfield.deadheadiq.data.billing.AppTier
import com.northfield.deadheadiq.data.local.LoadQuoteEntity
import com.northfield.deadheadiq.domain.LaneProfitSummary
import java.util.Locale

@Composable
fun LoadHistoryScreen(
    quotes: List<LoadQuoteEntity>,
    rolling7DayAllInRpm: Double,
    laneRankings: List<LaneProfitSummary>,
    tier: AppTier,
    onLoadIntoCalculator: (LoadQuoteEntity) -> Unit,
    onDeleteLoadQuote: (String) -> Unit,
    onRequirePro: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var pendingDeleteId by rememberSaveable { mutableStateOf<String?>(null) }
    val pendingDelete = remember(quotes, pendingDeleteId) {
        pendingDeleteId?.let { id -> quotes.firstOrNull { it.id == id } }
    }

    val filtered = remember(quotes, searchQuery) {
        if (searchQuery.isBlank()) {
            quotes
        } else {
            val q = searchQuery.trim().lowercase()
            quotes.filter {
                it.origin.lowercase().contains(q) ||
                    it.destination.lowercase().contains(q) ||
                    it.brokerName.lowercase().contains(q)
            }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { RollingRpmBanner(rolling7DayAllInRpm = rolling7DayAllInRpm, quotes = quotes) }
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                label = { Text(stringResource(R.string.loads_search_label)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("load_history_search"),
            )
        }
        if (laneRankings.isNotEmpty()) {
            item { LaneRankingsCard(laneRankings = laneRankings, tier = tier, onRequirePro = onRequirePro) }
        }
        if (filtered.isEmpty()) {
            item { EmptyLoadsCard(hasAnyQuotes = quotes.isNotEmpty()) }
        } else {
            items(filtered, key = { it.id }) { quote ->
                SavedLoadCard(
                    quote = quote,
                    onReQuote = { onLoadIntoCalculator(quote) },
                    onRequestDelete = { pendingDeleteId = quote.id },
                )
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }

    pendingDelete?.let { quote ->
        DeleteLoadConfirmDialog(
            quote = quote,
            onDismiss = { pendingDeleteId = null },
            onConfirmDelete = {
                onDeleteLoadQuote(quote.id)
                pendingDeleteId = null
            },
        )
    }
}

@Composable
private fun RollingRpmBanner(
    rolling7DayAllInRpm: Double,
    quotes: List<LoadQuoteEntity>,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(18.dp),
        tonalElevation = 2.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.loads_rolling_rpm_title),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = String.format(Locale.US, "$%.2f/mi", rolling7DayAllInRpm),
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = stringResource(R.string.loads_saved_count_format, quotes.size),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = stringResource(R.string.loads_total_net_format, quotes.sumOf { it.netProfit }),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.tertiary,
                )
            }
        }
    }
}

@Composable
private fun LaneRankingsCard(
    laneRankings: List<LaneProfitSummary>,
    tier: AppTier,
    onRequirePro: () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)),
        shape = RoundedCornerShape(16.dp),
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.loads_lane_rankings_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                if (tier == AppTier.FREE) {
                    TextButton(onClick = onRequirePro) { Text(stringResource(R.string.loads_unlock_pro)) }
                }
            }
            val visibleLanes = if (tier == AppTier.PRO) laneRankings.take(5) else laneRankings.take(1)
            visibleLanes.forEach { lane ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        text = "${lane.laneKey} (${lane.loadCount}x)",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = String.format(Locale.US, "$%.2f/mi · $%.0f", lane.avgAllInRpm, lane.totalNetProfit),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyLoadsCard(hasAnyQuotes: Boolean) {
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
            Icon(Icons.Default.LocalShipping, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Text(
                text = if (!hasAnyQuotes) {
                    stringResource(R.string.loads_empty_none)
                } else {
                    stringResource(R.string.loads_empty_filtered)
                },
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = stringResource(R.string.loads_empty_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SavedLoadCard(
    quote: LoadQuoteEntity,
    onReQuote: () -> Unit,
    onRequestDelete: () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        shape = RoundedCornerShape(16.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${quote.origin.ifBlank { "Origin" }} -> ${quote.destination.ifBlank { "Dest" }}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = String.format(
                            Locale.US,
                            "%.0f loaded + %.0f DH mi | Gross $%.0f",
                            quote.loadedMiles,
                            quote.deadheadMiles,
                            quote.grossLinehaul,
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(10.dp)) {
                    Text(
                        text = quote.profitGrade,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = String.format(Locale.US, "All-In $%.2f/mi · Net $%.0f", quote.effectiveAllInRpm, quote.netProfit),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.weight(1f),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    OutlinedButton(onClick = onReQuote, modifier = Modifier.sizeIn(minHeight = 48.dp)) {
                        Text(stringResource(R.string.loads_re_quote))
                    }
                    IconButton(onClick = onRequestDelete, modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = stringResource(R.string.cd_delete_load_quote))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun DeleteLoadConfirmDialog(
    quote: LoadQuoteEntity,
    onDismiss: () -> Unit,
    onConfirmDelete: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        title = { Text(stringResource(R.string.dialog_delete_load_title)) },
        text = { Text(stringResource(R.string.dialog_delete_load_body, quote.origin, quote.destination)) },
        confirmButton = { Button(onClick = onConfirmDelete) { Text(stringResource(R.string.dialog_delete_confirm)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.dialog_delete_keep)) } },
    )
}
