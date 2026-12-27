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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.northfield.deadheadiq.R
import com.northfield.deadheadiq.ui.screens.DispatchClipboardScreen
import com.northfield.deadheadiq.ui.screens.IftaLedgerScreen
import com.northfield.deadheadiq.ui.screens.LoadHistoryScreen
import com.northfield.deadheadiq.ui.screens.TruckSettingsScreen
import com.northfield.deadheadiq.ui.theme.DeadheadIQTheme

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun DeadheadAppRoot(viewModel: DeadheadViewModel) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val preferences by viewModel.preferences.collectAsState()
    val selectedTab by viewModel.selectedTab.collectAsState()
    val snackbarMessage by viewModel.snackbarMessage.collectAsState()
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

    DeadheadIQTheme(themeMode = preferences.themeMode, dynamicColor = preferences.dynamicColorEnabled) {
        Scaffold(
            modifier = Modifier.semantics { testTagsAsResourceId = true },
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = { DeadheadBottomBar(selectedTab = selectedTab, onSelectTab = viewModel::selectTab) },
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                DeadheadTabContent(selectedTab = selectedTab, viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun DeadheadBottomBar(
    selectedTab: DispatchTab,
    onSelectTab: (DispatchTab) -> Unit,
) {
    NavigationBar {
        DispatchTab.entries.forEach { tab ->
            val (icon, labelRes) = when (tab) {
                DispatchTab.DISPATCH -> Icons.Default.Speed to R.string.nav_dispatch
                DispatchTab.IFTA -> Icons.Default.LocalGasStation to R.string.nav_ifta
                DispatchTab.LOADS -> Icons.Default.History to R.string.nav_loads
                DispatchTab.SETTINGS -> Icons.Default.Build to R.string.nav_settings
            }
            val labelText = stringResource(labelRes)
            NavigationBarItem(
                selected = selectedTab == tab,
                onClick = { onSelectTab(tab) },
                icon = { Icon(icon, contentDescription = labelText) },
                label = { Text(labelText) },
                modifier = Modifier.testTag("nav_${tab.route}"),
            )
        }
    }
}

@Composable
private fun DeadheadTabContent(
    selectedTab: DispatchTab,
    viewModel: DeadheadViewModel,
) {
    val context = LocalContext.current
    val preferences by viewModel.preferences.collectAsState()
    val tier by viewModel.tier.collectAsState()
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
    val offers by viewModel.billingOffers.collectAsState()
    val isProPreview by viewModel.isProPreviewEnabled.collectAsState()
    val billingStatus by viewModel.billingStatusMessage.collectAsState()
    val cloudAuthState by viewModel.cloudAuthState.collectAsState()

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
            onOpenFuelDialog = { viewModel.setFuelDialogVisible(true) },
            onDismissFuelDialog = { viewModel.setFuelDialogVisible(false) },
            onLogFuelStop = viewModel::logFuelStop,
            onDeleteFuelStop = viewModel::deleteFuelStop,
            onExportCsv = { viewModel.exportQuarterReport(asPdf = false) },
            onExportAccountantPdf = { viewModel.exportQuarterReport(asPdf = true) },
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
            onGoogleSignIn = { viewModel.handleCloudAction("SIGN_IN", context) },
            onCloudSyncNow = { viewModel.handleCloudAction("SYNC") },
            onSignOut = { viewModel.handleCloudAction("SIGN_OUT") },
            onThemeModeChange = { viewModel.updateThemePreferences(mode = it) },
            onDynamicColorChange = { viewModel.updateThemePreferences(dynamicColor = it) },
        )
    }
}
