package com.northfield.deadheadiq.data.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.northfield.deadheadiq.data.preferences.UserPreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class AppTier {
    FREE,
    PRO,
}

data class BillingProductOffer(
    val productId: String,
    val title: String,
    val priceLabel: String,
    val periodLabel: String,
    val isBestValue: Boolean = false,
    val isSubscription: Boolean = true,
)

interface EntitlementRepository {
    val tier: StateFlow<AppTier>
    val offers: StateFlow<List<BillingProductOffer>>
    val isBillingConnected: StateFlow<Boolean>
    val isProPreviewEnabled: StateFlow<Boolean>
    val hasPendingPurchase: StateFlow<Boolean>
    val statusMessage: StateFlow<String?>

    fun start()
    fun refreshPurchases()
    fun launchPurchase(
        activity: Activity,
        productId: String,
    )

    fun restorePurchases()
    fun setProPreviewEnabled(enabled: Boolean)
    fun clearStatusMessage()
}

object BillingCatalog {
    const val PRO_MONTHLY_ID = "deadheadiq_pro_monthly"
    const val PRO_YEARLY_ID = "deadheadiq_pro_yearly"
    const val PRO_LIFETIME_ID = "deadheadiq_pro_lifetime"

    val defaultOffers: List<BillingProductOffer> = listOf(
        BillingProductOffer(
            productId = PRO_YEARLY_ID,
            title = "Pro Annual Dispatch",
            priceLabel = "$39.99",
            periodLabel = "per year (save 44%)",
            isBestValue = true,
            isSubscription = true,
        ),
        BillingProductOffer(
            productId = PRO_MONTHLY_ID,
            title = "Pro Monthly",
            priceLabel = "$5.99",
            periodLabel = "per month",
            isBestValue = false,
            isSubscription = true,
        ),
        BillingProductOffer(
            productId = PRO_LIFETIME_ID,
            title = "Pro Lifetime Rig License",
            priceLabel = "$69.99",
            periodLabel = "one-time purchase",
            isBestValue = false,
            isSubscription = false,
        ),
    )

    val allProductIds: Set<String> = setOf(PRO_MONTHLY_ID, PRO_YEARLY_ID, PRO_LIFETIME_ID)
}

class PlayBillingEntitlementRepository(
    context: Context,
    private val preferencesRepository: UserPreferencesRepository,
) : EntitlementRepository, PurchasesUpdatedListener {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val hasLivePurchaseFlow = MutableStateFlow(false)
    private val _isProPreviewEnabled = MutableStateFlow(false)
    override val isProPreviewEnabled: StateFlow<Boolean> = _isProPreviewEnabled.asStateFlow()

    @Volatile
    private var previewManuallyChanged = false

    private val _tier = MutableStateFlow(AppTier.FREE)
    override val tier: StateFlow<AppTier> = _tier.asStateFlow()

    private val _offers = MutableStateFlow(BillingCatalog.defaultOffers)
    override val offers: StateFlow<List<BillingProductOffer>> = _offers.asStateFlow()

    private val _isBillingConnected = MutableStateFlow(false)
    override val isBillingConnected: StateFlow<Boolean> = _isBillingConnected.asStateFlow()

    private val _hasPendingPurchase = MutableStateFlow(false)
    override val hasPendingPurchase: StateFlow<Boolean> = _hasPendingPurchase.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    override val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val productDetailsById = mutableMapOf<String, ProductDetails>()

    private val billingClient: BillingClient = BillingClient.newBuilder(appContext)
        .setListener(this)
        .enableAutoServiceReconnection()
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .enablePrepaidPlans()
                .build(),
        )
        .build()

    override fun start() {
        scope.launch {
            val snapshot = preferencesRepository.getSnapshot()
            if (!previewManuallyChanged) {
                _isProPreviewEnabled.value = snapshot.proPreviewEnabled
                recomputeTier()
            }
        }
        connectBillingClient()
    }

    private fun connectBillingClient() {
        if (billingClient.isReady) {
            _isBillingConnected.value = true
            queryCatalogAndPurchases()
            return
        }
        billingClient.startConnection(
            object : BillingClientStateListener {
                override fun onBillingSetupFinished(result: BillingResult) {
                    if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                        _isBillingConnected.value = true
                        queryCatalogAndPurchases()
                    } else {
                        _isBillingConnected.value = false
                    }
                }

                override fun onBillingServiceDisconnected() {
                    _isBillingConnected.value = false
                }
            },
        )
    }

    override fun refreshPurchases() {
        if (!billingClient.isReady) {
            connectBillingClient()
            return
        }
        queryActivePurchases()
    }

    override fun restorePurchases() {
        if (!billingClient.isReady) {
            _statusMessage.value = "Google Play Billing unavailable offline. Use Offline Pro Preview or connect to Play."
            connectBillingClient()
            return
        }
        queryActivePurchases(userTriggered = true)
    }

    override fun launchPurchase(
        activity: Activity,
        productId: String,
    ) {
        val details = productDetailsById[productId]
        if (!billingClient.isReady || details == null) {
            _statusMessage.value = "Play Store product catalog not loaded yet. Connect to Google Play or use Offline Pro Preview."
            connectBillingClient()
            return
        }

        val productParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)

        if (details.productType == BillingClient.ProductType.SUBS) {
            val offerToken = details.subscriptionOfferDetails?.firstOrNull()?.offerToken
            if (offerToken != null) {
                productParamsBuilder.setOfferToken(offerToken)
            }
        }

        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParamsBuilder.build()))
            .build()

        val result = billingClient.launchBillingFlow(activity, flowParams)
        if (result.responseCode != BillingClient.BillingResponseCode.OK) {
            _statusMessage.value = "Billing launch status: ${result.debugMessage.ifBlank { "Cancelled" }}"
        }
    }

    override fun setProPreviewEnabled(enabled: Boolean) {
        previewManuallyChanged = true
        _isProPreviewEnabled.value = enabled
        recomputeTier()
        scope.launch {
            preferencesRepository.setProPreviewEnabled(enabled)
        }
        _statusMessage.value = if (enabled) {
            "Pro Preview active (all Pro tools unlocked locally)."
        } else {
            "Switched back to Free tier."
        }
    }

    private fun recomputeTier() {
        _tier.value = if (hasLivePurchaseFlow.value || _isProPreviewEnabled.value) {
            AppTier.PRO
        } else {
            AppTier.FREE
        }
    }

    override fun clearStatusMessage() {
        _statusMessage.value = null
    }

    override fun onPurchasesUpdated(
        billingResult: BillingResult,
        purchases: MutableList<Purchase>?,
    ) {
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                if (purchases != null) {
                    processPurchases(purchases, userTriggered = true)
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _statusMessage.value = "Purchase cancelled."
            }
            else -> {
                _statusMessage.value = "Play Billing error (${billingResult.responseCode}): ${billingResult.debugMessage}"
            }
        }
    }

    private fun queryCatalogAndPurchases() {
        queryProductsForType(
            BillingClient.ProductType.SUBS,
            listOf(BillingCatalog.PRO_MONTHLY_ID, BillingCatalog.PRO_YEARLY_ID),
        )
        queryProductsForType(
            BillingClient.ProductType.INAPP,
            listOf(BillingCatalog.PRO_LIFETIME_ID),
        )
        queryActivePurchases()
    }

    private fun queryProductsForType(
        productType: String,
        productIds: List<String>,
    ) {
        val products = productIds.map { id ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(id)
                .setProductType(productType)
                .build()
        }
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(products)
            .build()

        billingClient.queryProductDetailsAsync(params) { billingResult, queryResult ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                queryResult.productDetailsList.forEach { details ->
                    productDetailsById[details.productId] = details
                }
                refreshOfferDisplayPrices()
            }
        }
    }

    private fun refreshOfferDisplayPrices() {
        _offers.value = BillingCatalog.defaultOffers.map { defaultOffer ->
            val details = productDetailsById[defaultOffer.productId] ?: return@map defaultOffer
            val formattedPrice = if (details.productType == BillingClient.ProductType.SUBS) {
                details.subscriptionOfferDetails
                    ?.firstOrNull()
                    ?.pricingPhases
                    ?.pricingPhaseList
                    ?.firstOrNull()
                    ?.formattedPrice
            } else {
                details.oneTimePurchaseOfferDetails?.formattedPrice
            }
            if (formattedPrice.isNullOrBlank()) {
                defaultOffer
            } else {
                defaultOffer.copy(priceLabel = formattedPrice)
            }
        }
    }

    private fun queryActivePurchases(userTriggered: Boolean = false) {
        val collected = mutableListOf<Purchase>()
        val subsParams = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS)
            .build()
        val inappParams = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()

        billingClient.queryPurchasesAsync(subsParams) { subsResult, subsPurchases ->
            val subsOk = subsResult.responseCode == BillingClient.BillingResponseCode.OK
            if (subsOk) {
                collected.addAll(subsPurchases)
            }
            billingClient.queryPurchasesAsync(inappParams) { inappResult, inappPurchases ->
                val inappOk = inappResult.responseCode == BillingClient.BillingResponseCode.OK
                if (inappOk) {
                    collected.addAll(inappPurchases)
                }
                if (subsOk && inappOk) {
                    processPurchases(collected, userTriggered)
                } else if (userTriggered) {
                    _statusMessage.value = "Could not verify Play purchases right now; keeping current status."
                }
            }
        }
    }

    private fun processPurchases(
        purchases: List<Purchase>,
        userTriggered: Boolean,
    ) {
        val relevant = purchases.filter { p -> p.products.any { it in BillingCatalog.allProductIds } }
        val activePurchased = relevant.filter { it.purchaseState == Purchase.PurchaseState.PURCHASED }
        val pending = relevant.any { it.purchaseState == Purchase.PurchaseState.PENDING }

        _hasPendingPurchase.value = pending
        hasLivePurchaseFlow.value = activePurchased.isNotEmpty()
        recomputeTier()

        activePurchased.filter { !it.isAcknowledged }.forEach { purchase ->
            val ackParams = AcknowledgePurchaseParams.newBuilder()
                .setPurchaseToken(purchase.purchaseToken)
                .build()
            billingClient.acknowledgePurchase(ackParams) { ackResult ->
                if (ackResult.responseCode != BillingClient.BillingResponseCode.OK) {
                    _statusMessage.value = "Purchase acknowledgement deferred (${ackResult.responseCode}); will retry."
                }
            }
        }

        if (pending) {
            _statusMessage.value = "Purchase is pending Google Play payment confirmation."
        } else if (userTriggered) {
            _statusMessage.value = if (activePurchased.isNotEmpty()) {
                "DeadheadIQ Pro entitlement verified!"
            } else {
                "No active Play purchases found for this Google account."
            }
        }
    }
}
