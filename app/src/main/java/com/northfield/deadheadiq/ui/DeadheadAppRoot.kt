package com.northfield.deadheadiq.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.northfield.deadheadiq.ui.screens.DispatchClipboardScreen
import com.northfield.deadheadiq.ui.screens.IftaLedgerScreen
import com.northfield.deadheadiq.ui.screens.LoadHistoryScreen
import com.northfield.deadheadiq.ui.screens.TruckSettingsScreen
import com.northfield.deadheadiq.ui.theme.DeadheadIQTheme

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun DeadheadAppRoot(viewModel: DeadheadViewModel) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val preferences by viewModel.preferences.collectAsState()
    val tier by viewModel.tier.collectAsState()
    val selectedTab by viewModel.selectedTab.collectAsState()
    val form by viewModel.dispatchForm.collectAsState()
    val result by viewModel.calculationResult.collectAsState()
    val quotes by viewModel.loadQuotes.collectAsState()
    val rollingRpm by viewModel.rolling7DayAllInRpm.collectAsState()
    val laneRankings by viewModel.laneRankings.collectAsState()
    val fuelStops by viewModel.activeQuarterFuelStops.collectAsState()
    val iftaSummary by viewModel.iftaSummary.collectAsState()
    val showFuelDialog by viewModel.showFuelDialog.collectAsState()
    val aiStatus by viewModel.aiStatusMessage.collectAsState()
    val isAiExtracting by viewModel.isAiExtracting.collectAsState()
    val lastExportFile by viewModel.lastExportFile.collectAsState()
    val exportStatus by viewModel.exportStatusMessage.collectAsState()
    val snackbarMessage by viewModel.snackbarMessage.collectAsState()
    val offers by viewModel.billingOffers.collectAsState()
    val isProPreview by viewModel.isProPreviewEnabled.collectAsState()
    val billingStatus by viewModel.billingStatusMessage.collectAsState()
    val cloudAuthState by viewModel.cloudAuthState.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.entitlementRepository.refreshPurchases()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    DeadheadIQTheme(
        themeMode = preferences.themeMode,
        dynamicColor = preferences.dynamicColorEnabled,
    ) {
        Scaffold(
            modifier = Modifier.semantics { testTagsAsResourceId = true },
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                NavigationBar {
                    DispatchTab.entries.forEach { tab ->
                        val icon = when (tab) {
                            DispatchTab.DISPATCH -> Icons.Default.Speed
                            DispatchTab.IFTA -> Icons.Default.LocalGasStation
                            DispatchTab.LOADS -> Icons.Default.History
                            DispatchTab.SETTINGS -> Icons.Default.Build
                        }
                        NavigationBarItem(
                            selected = selectedTab == tab,
                            onClick = { viewModel.selectTab(tab) },
                            icon = { Icon(icon, contentDescription = tab.label) },
                            label = { Text(tab.label) },
                            modifier = Modifier.testTag("nav_${tab.route}"),
                        )
                    }
                }
            },
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                when (selectedTab) {
                    DispatchTab.DISPATCH -> DispatchClipboardScreen(
                        form = form,
                        result = result,
                        tier = tier,
                        aiStatusMessage = aiStatus,
                        isAiExtracting = isAiExtracting,
                        onFormChange = viewModel::updateDispatchForm,
                        onSaveLoadQuote = viewModel::saveCurrentLoadQuote,
                        onExtractDocument = viewModel::extractDocumentWithAi,
                        onRequireProForAi = { viewModel.selectTab(DispatchTab.SETTINGS) },
                    )

                    DispatchTab.IFTA -> IftaLedgerScreen(
                        activeQuarter = preferences.activeQuarterId,
                        summary = iftaSummary,
                        fuelStops = fuelStops,
                        tier = tier,
                        showFuelDialog = showFuelDialog,
                        lastExportFile = lastExportFile,
                        exportStatusMessage = exportStatus,
                        onSelectQuarter = viewModel::selectActiveQuarter,
                        onOpenFuelDialog = viewModel::openFuelDialog,
                        onDismissFuelDialog = viewModel::dismissFuelDialog,
                        onLogFuelStop = viewModel::logFuelStop,
                        onDeleteFuelStop = viewModel::deleteFuelStop,
                        onExportCsv = viewModel::exportQuarterCsv,
                        onExportAccountantPdf = viewModel::exportAccountantPdf,
                        onRequirePro = { viewModel.selectTab(DispatchTab.SETTINGS) },
                    )

                    DispatchTab.LOADS -> LoadHistoryScreen(
                        quotes = quotes,
                        rolling7DayAllInRpm = rollingRpm,
                        laneRankings = laneRankings,
                        tier = tier,
                        onLoadIntoCalculator = viewModel::loadQuoteIntoForm,
                        onDeleteLoadQuote = viewModel::deleteLoadQuote,
                        onRequirePro = { viewModel.selectTab(DispatchTab.SETTINGS) },
                    )

                    DispatchTab.SETTINGS -> TruckSettingsScreen(
                        preferences = preferences,
                        tier = tier,
                        offers = offers,
                        isProPreviewEnabled = isProPreview,
                        billingStatusMessage = billingStatus,
                        cloudAuthState = cloudAuthState,
                        onSaveTruckProfile = viewModel::saveDefaultTruckProfile,
                        onLaunchBillingPurchase = viewModel.entitlementRepository::launchPurchase,
                        onRestorePurchases = viewModel.entitlementRepository::restorePurchases,
                        onToggleProPreview = viewModel.entitlementRepository::setProPreviewEnabled,
                        onGoogleSignIn = { viewModel.signInWithGoogle(context) },
                        onCloudSyncNow = viewModel::syncCloudRecords,
                        onSignOut = viewModel::signOutCloud,
                        onThemeModeChange = viewModel::setThemeMode,
                        onDynamicColorChange = viewModel::setDynamicColorEnabled,
                    )
                }
            }
        }
    }
}
