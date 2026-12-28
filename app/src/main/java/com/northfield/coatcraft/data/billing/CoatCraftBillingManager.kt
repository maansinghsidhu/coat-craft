package com.northfield.coatcraft.data.billing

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
import com.android.billingclient.api.acknowledgePurchase
import com.android.billingclient.api.queryProductDetails
import com.android.billingclient.api.queryPurchasesAsync
import com.northfield.coatcraft.BuildConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class BillingProductOffer(
    val productId: String,
    val title: String,
    val formattedPrice: String,
    val isSubscription: Boolean,
    val productDetails: ProductDetails? = null,
    val offerToken: String? = null,
)

data class BillingState(
    val isPlayProActive: Boolean = false,
    val hasPendingPurchase: Boolean = false,
    val billingAvailable: Boolean = false,
    val offers: List<BillingProductOffer> = defaultCatalogOffers(),
    val statusMessage: String? = null,
) {
    companion object {
        fun defaultCatalogOffers(): List<BillingProductOffer> = listOf(
            BillingProductOffer(
                productId = BuildConfig.PRODUCT_PRO_MONTHLY,
                title = "Monthly Studio",
                formattedPrice = "$3.99 / mo",
                isSubscription = true,
            ),
            BillingProductOffer(
                productId = BuildConfig.PRODUCT_PRO_YEARLY,
                title = "Annual Bench Pass",
                formattedPrice = "$24.99 / yr",
                isSubscription = true,
            ),
            BillingProductOffer(
                productId = BuildConfig.PRODUCT_PRO_LIFETIME,
                title = "Lifetime Guild Unlock",
                formattedPrice = "$49.99",
                isSubscription = false,
            ),
        )
    }
}

class CoatCraftBillingManager(context: Context) : PurchasesUpdatedListener {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val mutableBillingState = MutableStateFlow(BillingState())
    val billingState: StateFlow<BillingState> = mutableBillingState.asStateFlow()

    private val billingClient: BillingClient = BillingClient.newBuilder(appContext)
        .setListener(this)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .enablePrepaidPlans()
                .build(),
        )
        .build()

    fun connectAndRefresh() {
        if (billingClient.isReady) {
            scope.launch {
                queryCatalog()
                refreshPurchases()
            }
            return
        }
        runCatching {
            billingClient.startConnection(
                object : BillingClientStateListener {
                    override fun onBillingSetupFinished(billingResult: BillingResult) {
                        val ready = billingResult.responseCode == BillingClient.BillingResponseCode.OK
                        mutableBillingState.value = mutableBillingState.value.copy(
                            billingAvailable = ready,
                        )
                        if (ready) {
                            scope.launch {
                                queryCatalog()
                                refreshPurchases()
                            }
                        }
                    }

                    override fun onBillingServiceDisconnected() {
                        mutableBillingState.value = mutableBillingState.value.copy(
                            billingAvailable = false,
                        )
                    }
                },
            )
        }
    }

    fun onActivityResumed() {
        if (billingClient.isReady) {
            scope.launch { refreshPurchases() }
        } else {
            connectAndRefresh()
        }
    }

    fun launchPurchaseFlow(activity: Activity, productId: String): Boolean {
        val offer = mutableBillingState.value.offers.firstOrNull { it.productId == productId }
        val details = offer?.productDetails
        if (details == null || !billingClient.isReady) {
            return false
        }
        val productParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)
        if (offer.isSubscription && !offer.offerToken.isNullOrBlank()) {
            productParamsBuilder.setOfferToken(offer.offerToken)
        }
        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParamsBuilder.build()))
            .build()
        val result = billingClient.launchBillingFlow(activity, flowParams)
        return result.responseCode == BillingClient.BillingResponseCode.OK
    }

    fun restorePurchases() {
        if (!billingClient.isReady) {
            connectAndRefresh()
            mutableBillingState.value = mutableBillingState.value.copy(
                statusMessage = "Connecting to Google Play to restore purchases…",
            )
            return
        }
        scope.launch {
            refreshPurchases()
            val message = if (mutableBillingState.value.isPlayProActive) {
                "CoatCraft Pro entitlement restored."
            } else {
                "No active CoatCraft Pro purchases found on this Google account."
            }
            mutableBillingState.value = mutableBillingState.value.copy(statusMessage = message)
        }
    }

    fun clearStatusMessage() {
        mutableBillingState.value = mutableBillingState.value.copy(statusMessage = null)
    }

    override fun onPurchasesUpdated(
        billingResult: BillingResult,
        purchases: MutableList<Purchase>?,
    ) {
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                scope.launch {
                    handlePurchases(purchases.orEmpty())
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                mutableBillingState.value = mutableBillingState.value.copy(
                    statusMessage = "Purchase cancelled.",
                )
            }
            else -> {
                mutableBillingState.value = mutableBillingState.value.copy(
                    statusMessage = "Google Play returned: ${billingResult.debugMessage.ifBlank { "unavailable" }}",
                )
            }
        }
    }

    private suspend fun queryCatalog() {
        val subsParams = QueryProductDetailsParams.newBuilder()
            .setProductList(
                listOf(
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(BuildConfig.PRODUCT_PRO_MONTHLY)
                        .setProductType(BillingClient.ProductType.SUBS)
                        .build(),
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(BuildConfig.PRODUCT_PRO_YEARLY)
                        .setProductType(BillingClient.ProductType.SUBS)
                        .build(),
                ),
            )
            .build()

        val inAppParams = QueryProductDetailsParams.newBuilder()
            .setProductList(
                listOf(
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(BuildConfig.PRODUCT_PRO_LIFETIME)
                        .setProductType(BillingClient.ProductType.INAPP)
                        .build(),
                ),
            )
            .build()

        val subsDetails = runCatching { billingClient.queryProductDetails(subsParams).productDetailsList.orEmpty() }
            .getOrDefault(emptyList())
        val inAppDetails = runCatching { billingClient.queryProductDetails(inAppParams).productDetailsList.orEmpty() }
            .getOrDefault(emptyList())

        val detailMap = (subsDetails + inAppDetails).associateBy { it.productId }
        val updatedOffers = BillingState.defaultCatalogOffers().map { baseOffer ->
            val details = detailMap[baseOffer.productId]
            if (details == null) {
                baseOffer
            } else if (baseOffer.isSubscription) {
                val subOffer = details.subscriptionOfferDetails?.firstOrNull()
                val phase = subOffer?.pricingPhases?.pricingPhaseList?.firstOrNull()
                baseOffer.copy(
                    formattedPrice = phase?.formattedPrice ?: baseOffer.formattedPrice,
                    productDetails = details,
                    offerToken = subOffer?.offerToken,
                )
            } else {
                baseOffer.copy(
                    formattedPrice = details.oneTimePurchaseOfferDetails?.formattedPrice ?: baseOffer.formattedPrice,
                    productDetails = details,
                )
            }
        }
        mutableBillingState.value = mutableBillingState.value.copy(offers = updatedOffers)
    }

    suspend fun refreshPurchases() {
        val subsResult = runCatching {
            billingClient.queryPurchasesAsync(
                QueryPurchasesParams.newBuilder()
                    .setProductType(BillingClient.ProductType.SUBS)
                    .build(),
            )
        }.getOrNull()

        val inAppResult = runCatching {
            billingClient.queryPurchasesAsync(
                QueryPurchasesParams.newBuilder()
                    .setProductType(BillingClient.ProductType.INAPP)
                    .build(),
            )
        }.getOrNull()

        val combined = subsResult?.purchasesList.orEmpty() + inAppResult?.purchasesList.orEmpty()
        handlePurchases(combined)
    }

    private suspend fun handlePurchases(purchases: List<Purchase>) {
        val validIds = setOf(
            BuildConfig.PRODUCT_PRO_MONTHLY,
            BuildConfig.PRODUCT_PRO_YEARLY,
            BuildConfig.PRODUCT_PRO_LIFETIME,
        )
        var active = false
        var pending = false

        for (purchase in purchases) {
            if (purchase.products.none { it in validIds }) continue
            when (purchase.purchaseState) {
                Purchase.PurchaseState.PURCHASED -> {
                    active = true
                    if (!purchase.isAcknowledged) {
                        val ackParams = AcknowledgePurchaseParams.newBuilder()
                            .setPurchaseToken(purchase.purchaseToken)
                            .build()
                        runCatching { billingClient.acknowledgePurchase(ackParams) }
                    }
                }
                Purchase.PurchaseState.PENDING -> {
                    pending = true
                }
            }
        }

        mutableBillingState.value = mutableBillingState.value.copy(
            isPlayProActive = active,
            hasPendingPurchase = pending,
        )
    }
}
