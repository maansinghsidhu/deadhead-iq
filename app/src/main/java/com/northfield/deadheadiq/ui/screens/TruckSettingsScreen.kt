package com.northfield.deadheadiq.ui.screens

import android.app.Activity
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import com.northfield.deadheadiq.data.billing.AppTier
import com.northfield.deadheadiq.data.billing.BillingProductOffer
import com.northfield.deadheadiq.data.preferences.ThemeModePreference
import com.northfield.deadheadiq.data.preferences.UserPreferencesSnapshot
import com.northfield.deadheadiq.data.sync.CloudAuthState
import com.northfield.deadheadiq.domain.TruckCostProfile

private val BUILT_IN_PRESETS = listOf(
    TruckCostProfile("sleeper", "Sleeper Tractor (6.8 MPG)", 6.8, 3.89, 245.0, 2.5, 1.45),
    TruckCostProfile("hotshot", "Hotshot Dually (10.5 MPG)", 10.5, 3.85, 145.0, 2.5, 1.15),
    TruckCostProfile("box", "26ft Box Truck (9.2 MPG)", 9.2, 3.85, 165.0, 2.0, 1.25),
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TruckSettingsScreen(
    preferences: UserPreferencesSnapshot,
    tier: AppTier,
    offers: List<BillingProductOffer>,
    isProPreviewEnabled: Boolean,
    billingStatusMessage: String?,
    cloudAuthState: CloudAuthState,
    onSaveTruckProfile: (TruckCostProfile) -> Unit,
    onLaunchBillingPurchase: (Activity, String) -> Unit,
    onRestorePurchases: () -> Unit,
    onToggleProPreview: (Boolean) -> Unit,
    onGoogleSignIn: () -> Unit,
    onCloudSyncNow: () -> Unit,
    onSignOut: () -> Unit,
    onThemeModeChange: (ThemeModePreference) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val activity = context as? Activity

    var mpgText by remember(preferences.defaultTruckProfile) {
        mutableStateOf(preferences.defaultTruckProfile.mpg.toString())
    }
    var dieselText by remember(preferences.defaultTruckProfile) {
        mutableStateOf(preferences.defaultTruckProfile.avgDieselPrice.toString())
    }
    var overheadText by remember(preferences.defaultTruckProfile) {
        mutableStateOf(preferences.defaultTruckProfile.fixedDailyOverhead.toString())
    }
    var factoringText by remember(preferences.defaultTruckProfile) {
        mutableStateOf(preferences.defaultTruckProfile.factoringPct.toString())
    }
    var targetRpmText by remember(preferences.defaultTruckProfile) {
        mutableStateOf(preferences.defaultTruckProfile.targetNetRpm.toString())
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Pro Subscription & Billing v8 Card
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                ),
                shape = RoundedCornerShape(18.dp),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (tier == AppTier.PRO) "DeadheadIQ Pro Active" else "Upgrade to DeadheadIQ Pro",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "Gemini 2.5 Flash rate-con & fuel OCR, Accountant IFTA PDF+CSV bundle, " +
                                    "multi-year lane ranking, and Firestore multi-device sync.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    if (!billingStatusMessage.isNullOrBlank()) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            shape = RoundedCornerShape(10.dp),
                        ) {
                            Text(
                                text = billingStatusMessage,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(10.dp),
                            )
                        }
                    }

                    offers.forEach { offer ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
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
                                        text = if (offer.isBestValue) "${offer.title} ★ Best Value" else offer.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        text = "${offer.priceLabel} · ${offer.periodLabel}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Button(
                                    onClick = {
                                        if (activity != null) {
                                            onLaunchBillingPurchase(activity, offer.productId)
                                        }
                                    },
                                    modifier = Modifier
                                        .sizeIn(minHeight = 48.dp)
                                        .testTag("buy_${offer.productId}"),
                                ) {
                                    Text(if (tier == AppTier.PRO) "Manage" else "Choose")
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TextButton(
                            onClick = onRestorePurchases,
                            modifier = Modifier.testTag("restore_purchases_button"),
                        ) {
                            Text("Restore Purchases")
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = "Pro Preview",
                                style = MaterialTheme.typography.labelLarge,
                            )
                            Switch(
                                checked = isProPreviewEnabled,
                                onCheckedChange = onToggleProPreview,
                                modifier = Modifier.testTag("pro_preview_switch"),
                            )
                        }
                    }
                }
            }
        }

        // Truck Default CPM & Presets
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                shape = RoundedCornerShape(18.dp),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "Truck Cost Profile & Presets",
                        style = MaterialTheme.typography.titleLarge,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        BUILT_IN_PRESETS.forEach { preset ->
                            FilterChip(
                                selected = false,
                                onClick = {
                                    mpgText = preset.mpg.toString()
                                    dieselText = preset.avgDieselPrice.toString()
                                    overheadText = preset.fixedDailyOverhead.toString()
                                    factoringText = preset.factoringPct.toString()
                                    targetRpmText = preset.targetNetRpm.toString()
                                    onSaveTruckProfile(preset)
                                },
                                label = { Text(preset.name) },
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = mpgText,
                            onValueChange = { mpgText = it.filter { c -> c.isDigit() || c == '.' } },
                            label = { Text("Default MPG") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = dieselText,
                            onValueChange = { dieselText = it.filter { c -> c.isDigit() || c == '.' } },
                            label = { Text("Diesel $/gal") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = overheadText,
                            onValueChange = { overheadText = it.filter { c -> c.isDigit() || c == '.' } },
                            label = { Text("Daily Overhead ($)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = factoringText,
                            onValueChange = { factoringText = it.filter { c -> c.isDigit() || c == '.' } },
                            label = { Text("Factoring %") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = targetRpmText,
                            onValueChange = { targetRpmText = it.filter { c -> c.isDigit() || c == '.' } },
                            label = { Text("Target Net $/mi") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    Button(
                        onClick = {
                            onSaveTruckProfile(
                                TruckCostProfile(
                                    name = preferences.defaultTruckProfile.name,
                                    mpg = mpgText.toDoubleOrNull() ?: 6.8,
                                    avgDieselPrice = dieselText.toDoubleOrNull() ?: 3.89,
                                    fixedDailyOverhead = overheadText.toDoubleOrNull() ?: 245.0,
                                    factoringPct = factoringText.toDoubleOrNull() ?: 2.5,
                                    targetNetRpm = targetRpmText.toDoubleOrNull() ?: 1.45,
                                ),
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .sizeIn(minHeight = 48.dp)
                            .testTag("save_truck_profile_button"),
                    ) {
                        Text("Apply & Save Rig Defaults")
                    }
                }
            }
        }

        // Optional Google Sign-In & Tenant Firestore Sync
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                shape = RoundedCornerShape(18.dp),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "Optional Multi-Device Cloud Sync",
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        text = cloudAuthState.statusMessage
                            ?: if (cloudAuthState.isSignedIn) {
                                "Signed in as ${cloudAuthState.userEmail ?: cloudAuthState.userId}"
                            } else {
                                "100% offline-first. Sign in optionally with Google to sync loads and IFTA stops."
                            },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (!cloudAuthState.isSignedIn) {
                            OutlinedButton(
                                onClick = onGoogleSignIn,
                                modifier = Modifier
                                    .weight(1f)
                                    .sizeIn(minHeight = 48.dp),
                            ) {
                                Text("Google Sign-In")
                            }
                        } else {
                            Button(
                                onClick = onCloudSyncNow,
                                modifier = Modifier
                                    .weight(1f)
                                    .sizeIn(minHeight = 48.dp),
                            ) {
                                Text("Sync Now")
                            }
                            OutlinedButton(
                                onClick = onSignOut,
                                modifier = Modifier.sizeIn(minHeight = 48.dp),
                            ) {
                                Text("Sign Out")
                            }
                        }
                    }
                }
            }
        }

        // Display & Theme Preferences
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                shape = RoundedCornerShape(18.dp),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "Cab Display & Contrast",
                        style = MaterialTheme.typography.titleLarge,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ThemeModePreference.entries.forEach { mode ->
                            FilterChip(
                                selected = preferences.themeMode == mode,
                                onClick = { onThemeModeChange(mode) },
                                label = { Text(mode.name.lowercase().replaceFirstChar { it.uppercase() }) },
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Material You Dynamic Color",
                            style = MaterialTheme.typography.bodyLarge,
                        )
                        Switch(
                            checked = preferences.dynamicColorEnabled,
                            onCheckedChange = onDynamicColorChange,
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
