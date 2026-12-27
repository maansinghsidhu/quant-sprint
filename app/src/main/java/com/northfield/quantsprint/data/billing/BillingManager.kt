package com.northfield.quantsprint.data.billing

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
import com.northfield.quantsprint.data.local.UserPreferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

object BillingProducts {
    const val PRO_MONTHLY = "quantsprint_pro_monthly"
    const val PRO_YEARLY = "quantsprint_pro_yearly"
    const val PRO_LIFETIME = "quantsprint_pro_lifetime"

    val subscriptionIds = listOf(PRO_MONTHLY, PRO_YEARLY)
    val oneTimeIds = listOf(PRO_LIFETIME)
}

data class BillingPlanOffer(
    val productId: String,
    val title: String,
    val subtitle: String,
    val fallbackPrice: String,
    val formattedPrice: String,
    val isBestValue: Boolean,
    val isSubscription: Boolean,
    val isAvailableFromPlay: Boolean,
)

enum class BillingEntitlementState {
    FREE,
    PENDING_PURCHASE,
    PRO_ACTIVE,
}

data class BillingUiState(
    val isStoreConnected: Boolean = false,
    val entitlementState: BillingEntitlementState = BillingEntitlementState.FREE,
    val offers: List<BillingPlanOffer> = defaultOffers(),
    val statusMessage: String? = null,
) {
    companion object {
        fun defaultOffers(): List<BillingPlanOffer> = listOf(
            BillingPlanOffer(
                productId = BillingProducts.PRO_YEARLY,
                title = "Annual Pro",
                subtitle = "AI Case Coach, Cloud Sync & PDF Reports",
                fallbackPrice = "$29.99/yr",
                formattedPrice = "$29.99/yr",
                isBestValue = true,
                isSubscription = true,
                isAvailableFromPlay = false,
            ),
            BillingPlanOffer(
                productId = BillingProducts.PRO_MONTHLY,
                title = "Monthly Pro",
                subtitle = "Flexible monthly prep pass",
                fallbackPrice = "$4.99/mo",
                formattedPrice = "$4.99/mo",
                isBestValue = false,
                isSubscription = true,
                isAvailableFromPlay = false,
            ),
            BillingPlanOffer(
                productId = BillingProducts.PRO_LIFETIME,
                title = "Lifetime Unlock",
                subtitle = "One-time purchase · Own forever",
                fallbackPrice = "$49.99",
                formattedPrice = "$49.99",
                isBestValue = false,
                isSubscription = false,
                isAvailableFromPlay = false,
            ),
        )
    }
}

object PurchaseStateResolver {
    fun resolveEntitlement(
        purchases: List<Purchase>,
        knownProductIds: Set<String> = setOf(
            BillingProducts.PRO_MONTHLY,
            BillingProducts.PRO_YEARLY,
            BillingProducts.PRO_LIFETIME,
        ),
    ): BillingEntitlementState {
        val relevant = purchases.filter { purchase ->
            purchase.products.any { it in knownProductIds }
        }
        if (relevant.any { it.purchaseState == Purchase.PurchaseState.PURCHASED }) {
            return BillingEntitlementState.PRO_ACTIVE
        }
        if (relevant.any { it.purchaseState == Purchase.PurchaseState.PENDING }) {
            return BillingEntitlementState.PENDING_PURCHASE
        }
        return BillingEntitlementState.FREE
    }
}

class BillingManager(
    context: Context,
    private val preferencesDataStore: UserPreferencesDataStore,
) : PurchasesUpdatedListener {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val productDetailsMap = mutableMapOf<String, ProductDetails>()
    private val subsPurchases = mutableListOf<Purchase>()
    private val inAppPurchases = mutableListOf<Purchase>()

    private val _state = MutableStateFlow(BillingUiState())
    val state: StateFlow<BillingUiState> = _state.asStateFlow()

    private val billingClient: BillingClient = BillingClient.newBuilder(context.applicationContext)
        .setListener(this)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .build(),
        )
        .build()

    fun connectAndReconcile() {
        if (billingClient.isReady) {
            queryAllProducts()
            reconcilePurchases()
            return
        }
        billingClient.startConnection(
            object : BillingClientStateListener {
                override fun onBillingSetupFinished(result: BillingResult) {
                    if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                        _state.update { it.copy(isStoreConnected = true, statusMessage = null) }
                        queryAllProducts()
                        reconcilePurchases()
                    } else {
                        _state.update {
                            it.copy(
                                isStoreConnected = false,
                                statusMessage = "Google Play Billing unavailable (${result.debugMessage}).",
                            )
                        }
                    }
                }

                override fun onBillingServiceDisconnected() {
                    _state.update { it.copy(isStoreConnected = false) }
                }
            },
        )
    }

    fun reconcilePurchases() {
        if (!billingClient.isReady) {
            connectAndReconcile()
            return
        }
        queryPurchasesForType(BillingClient.ProductType.SUBS) { subsOk, subsList ->
            queryPurchasesForType(BillingClient.ProductType.INAPP) { inAppOk, inAppList ->
                if (subsOk) {
                    subsPurchases.clear()
                    subsPurchases.addAll(subsList)
                }
                if (inAppOk) {
                    inAppPurchases.clear()
                    inAppPurchases.addAll(inAppList)
                }
                if (subsOk && inAppOk) {
                    applyResolvedPurchases(persistFreeState = true)
                } else if (subsOk || inAppOk) {
                    applyResolvedPurchases(persistFreeState = false)
                }
            }
        }
    }

    fun restorePurchases() {
        _state.update { it.copy(statusMessage = "Checking Google Play purchases…") }
        reconcilePurchases()
    }

    fun launchPurchase(activity: Activity, productId: String) {
        val details = productDetailsMap[productId]
        if (!billingClient.isReady || details == null) {
            _state.update {
                it.copy(
                    statusMessage = "Play Store catalog not loaded yet. Use QA Pro Preview below for offline testing.",
                )
            }
            return
        }
        val productParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)
        if (details.productType == BillingClient.ProductType.SUBS) {
            val offerToken = details.subscriptionOfferDetails?.firstOrNull()?.offerToken
            if (offerToken == null) {
                _state.update { it.copy(statusMessage = "Subscription offer unavailable right now.") }
                return
            }
            productParamsBuilder.setOfferToken(offerToken)
        }
        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParamsBuilder.build()))
            .build()
        billingClient.launchBillingFlow(activity, flowParams)
    }

    override fun onPurchasesUpdated(result: BillingResult, purchases: List<Purchase>?) {
        when (result.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                if (purchases != null) {
                    handlePurchasesBatch(purchases)
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _state.update { it.copy(statusMessage = "Purchase canceled.") }
            }
            else -> {
                _state.update { it.copy(statusMessage = "Billing notice: ${result.debugMessage}") }
            }
        }
    }

    private fun queryAllProducts() {
        queryProductsByType(BillingProducts.subscriptionIds, BillingClient.ProductType.SUBS)
        queryProductsByType(BillingProducts.oneTimeIds, BillingClient.ProductType.INAPP)
    }

    private fun queryProductsByType(productIds: List<String>, productType: String) {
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
                    productDetailsMap[details.productId] = details
                }
                refreshOfferCatalog()
            }
        }
    }

    private fun refreshOfferCatalog() {
        _state.update { current ->
            val updatedOffers = current.offers.map { offer ->
                val details = productDetailsMap[offer.productId] ?: return@map offer
                val livePrice = if (details.productType == BillingClient.ProductType.SUBS) {
                    details.subscriptionOfferDetails
                        ?.firstOrNull()
                        ?.pricingPhases
                        ?.pricingPhaseList
                        ?.firstOrNull()
                        ?.formattedPrice
                } else {
                    details.oneTimePurchaseOfferDetails?.formattedPrice
                }
                offer.copy(
                    formattedPrice = livePrice ?: offer.fallbackPrice,
                    isAvailableFromPlay = true,
                )
            }
            current.copy(offers = updatedOffers)
        }
    }

    private fun queryPurchasesForType(
        productType: String,
        onComplete: (Boolean, List<Purchase>) -> Unit,
    ) {
        val params = QueryPurchasesParams.newBuilder()
            .setProductType(productType)
            .build()
        billingClient.queryPurchasesAsync(params) { result, purchases ->
            onComplete(result.responseCode == BillingClient.BillingResponseCode.OK, purchases)
        }
    }

    private fun handlePurchasesBatch(purchases: List<Purchase>) {
        purchases.forEach { purchase ->
            if (purchase.products.any { it in BillingProducts.subscriptionIds }) {
                subsPurchases.removeAll { it.purchaseToken == purchase.purchaseToken }
                subsPurchases.add(purchase)
            } else {
                inAppPurchases.removeAll { it.purchaseToken == purchase.purchaseToken }
                inAppPurchases.add(purchase)
            }
        }
        applyResolvedPurchases(persistFreeState = false)
    }

    private fun applyResolvedPurchases(persistFreeState: Boolean) {
        val combined = subsPurchases + inAppPurchases
        val resolved = PurchaseStateResolver.resolveEntitlement(combined)
        combined
            .filter { it.purchaseState == Purchase.PurchaseState.PURCHASED && !it.isAcknowledged }
            .forEach { purchase ->
                val ackParams = AcknowledgePurchaseParams.newBuilder()
                    .setPurchaseToken(purchase.purchaseToken)
                    .build()
                billingClient.acknowledgePurchase(ackParams) { }
            }

        val ownsPro = resolved == BillingEntitlementState.PRO_ACTIVE
        if (ownsPro || persistFreeState) {
            scope.launch {
                preferencesDataStore.setBillingOwnedPro(ownsPro)
            }
        }
        val notice = when (resolved) {
            BillingEntitlementState.PRO_ACTIVE -> "QuantSprint Pro active via Google Play."
            BillingEntitlementState.PENDING_PURCHASE -> "Purchase pending confirmation from Google Play."
            BillingEntitlementState.FREE -> null
        }
        _state.update {
            it.copy(
                entitlementState = resolved,
                statusMessage = notice ?: it.statusMessage,
            )
        }
    }
}
