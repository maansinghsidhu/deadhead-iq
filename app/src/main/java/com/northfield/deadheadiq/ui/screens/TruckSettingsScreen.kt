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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag("settings_lazy_list"),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            ProSubscriptionCard(
                tier = tier,
                offers = offers,
                isProPreviewEnabled = isProPreviewEnabled,
                billingStatusMessage = billingStatusMessage,
                onLaunchBillingPurchase = onLaunchBillingPurchase,
                onRestorePurchases = onRestorePurchases,
                onToggleProPreview = onToggleProPreview,
            )
        }
        item {
            TruckCostProfileCard(
                defaultProfile = preferences.defaultTruckProfile,
                onSaveTruckProfile = onSaveTruckProfile,
            )
        }
        item {
            CloudSyncCard(
                cloudAuthState = cloudAuthState,
                onGoogleSignIn = onGoogleSignIn,
                onCloudSyncNow = onCloudSyncNow,
                onSignOut = onSignOut,
            )
        }
        item {
            DisplayPreferencesCard(
                preferences = preferences,
                onThemeModeChange = onThemeModeChange,
                onDynamicColorChange = onDynamicColorChange,
            )
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun ProSubscriptionCard(
    tier: AppTier,
    offers: List<BillingProductOffer>,
    isProPreviewEnabled: Boolean,
    billingStatusMessage: String?,
    onLaunchBillingPurchase: (Activity, String) -> Unit,
    onRestorePurchases: () -> Unit,
    onToggleProPreview: (Boolean) -> Unit,
) {
    val activity = LocalContext.current as? Activity
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)),
        shape = RoundedCornerShape(18.dp),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = if (tier == AppTier.PRO) {
                    stringResource(R.string.pro_active_title)
                } else {
                    stringResource(R.string.pro_upgrade_title)
                },
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = stringResource(R.string.pro_upgrade_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (!billingStatusMessage.isNullOrBlank()) {
                Surface(color = MaterialTheme.colorScheme.surfaceContainerLow, shape = RoundedCornerShape(10.dp)) {
                    Text(
                        text = billingStatusMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(10.dp),
                    )
                }
            }
            offers.forEach { offer ->
                OfferRow(
                    offer = offer,
                    isPro = tier == AppTier.PRO,
                    onClick = { if (activity != null) onLaunchBillingPurchase(activity, offer.productId) },
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(onClick = onRestorePurchases, modifier = Modifier.testTag("restore_purchases_button")) {
                    Text(stringResource(R.string.settings_restore_purchases))
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = stringResource(R.string.settings_pro_preview), style = MaterialTheme.typography.labelLarge)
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

@Composable
private fun OfferRow(
    offer: BillingProductOffer,
    isPro: Boolean,
    onClick: () -> Unit,
) {
    Surface(color = MaterialTheme.colorScheme.surfaceContainerLow, shape = RoundedCornerShape(14.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (offer.isBestValue) {
                        stringResource(R.string.settings_best_value_format, offer.title)
                    } else {
                        offer.title
                    },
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
                onClick = onClick,
                modifier = Modifier
                    .sizeIn(minHeight = 48.dp)
                    .testTag("buy_${offer.productId}"),
            ) {
                Text(if (isPro) stringResource(R.string.settings_manage) else stringResource(R.string.settings_choose))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TruckCostProfileCard(
    defaultProfile: TruckCostProfile,
    onSaveTruckProfile: (TruckCostProfile) -> Unit,
) {
    var mpgText by rememberSaveable(defaultProfile) { mutableStateOf(defaultProfile.mpg.toString()) }
    var dieselText by rememberSaveable(defaultProfile) { mutableStateOf(defaultProfile.avgDieselPrice.toString()) }
    var overheadText by rememberSaveable(defaultProfile) { mutableStateOf(defaultProfile.fixedDailyOverhead.toString()) }
    var factoringText by rememberSaveable(defaultProfile) { mutableStateOf(defaultProfile.factoringPct.toString()) }
    var targetRpmText by rememberSaveable(defaultProfile) { mutableStateOf(defaultProfile.targetNetRpm.toString()) }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        shape = RoundedCornerShape(18.dp),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(text = stringResource(R.string.settings_truck_profile_title), style = MaterialTheme.typography.titleLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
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
                DecimalField(mpgText, { mpgText = it }, stringResource(R.string.settings_default_mpg), Modifier.weight(1f))
                DecimalField(dieselText, { dieselText = it }, stringResource(R.string.label_diesel_price), Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DecimalField(
                    value = overheadText,
                    onValueChange = { overheadText = it },
                    label = stringResource(R.string.label_daily_fixed),
                    modifier = Modifier.weight(1f),
                )
                DecimalField(
                    value = factoringText,
                    onValueChange = { factoringText = it },
                    label = stringResource(R.string.label_factor_pct),
                    modifier = Modifier.weight(1f),
                )
            }
            DecimalField(
                value = targetRpmText,
                onValueChange = { targetRpmText = it },
                label = stringResource(R.string.settings_target_net_rpm),
                modifier = Modifier.fillMaxWidth(),
            )
            Button(
                onClick = {
                    onSaveTruckProfile(
                        TruckCostProfile(
                            name = defaultProfile.name,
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
                Text(stringResource(R.string.settings_apply_rig_defaults))
            }
        }
    }
}

@Composable
private fun CloudSyncCard(
    cloudAuthState: CloudAuthState,
    onGoogleSignIn: () -> Unit,
    onCloudSyncNow: () -> Unit,
    onSignOut: () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        shape = RoundedCornerShape(18.dp),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = stringResource(R.string.settings_cloud_sync_title), style = MaterialTheme.typography.titleLarge)
            val statusText = cloudAuthState.statusMessage ?: if (cloudAuthState.isSignedIn) {
                stringResource(R.string.settings_signed_in_as, cloudAuthState.userEmail ?: cloudAuthState.userId.orEmpty())
            } else {
                stringResource(R.string.settings_cloud_offline_desc)
            }
            Text(
                text = statusText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!cloudAuthState.isSignedIn) {
                    OutlinedButton(onClick = onGoogleSignIn, modifier = Modifier.weight(1f).sizeIn(minHeight = 48.dp)) {
                        Text(stringResource(R.string.settings_google_sign_in))
                    }
                } else {
                    Button(onClick = onCloudSyncNow, modifier = Modifier.weight(1f).sizeIn(minHeight = 48.dp)) {
                        Text(stringResource(R.string.settings_sync_now))
                    }
                    OutlinedButton(onClick = onSignOut, modifier = Modifier.sizeIn(minHeight = 48.dp)) {
                        Text(stringResource(R.string.settings_sign_out))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DisplayPreferencesCard(
    preferences: UserPreferencesSnapshot,
    onThemeModeChange: (ThemeModePreference) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        shape = RoundedCornerShape(18.dp),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = stringResource(R.string.settings_display_contrast_title), style = MaterialTheme.typography.titleLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
                Text(text = stringResource(R.string.settings_dynamic_color), style = MaterialTheme.typography.bodyLarge)
                Switch(checked = preferences.dynamicColorEnabled, onCheckedChange = onDynamicColorChange)
            }
        }
    }
}

@Composable
private fun DecimalField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = value,
        onValueChange = { onValueChange(sanitizeDecimalInput(it)) },
        label = { Text(label, maxLines = 2) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        modifier = modifier,
    )
}
