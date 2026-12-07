package com.example.billing

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.android.billingclient.api.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class PetoraProductOffer(
    val productId: String,
    val title: String,
    val periodLabel: String,
    val formattedPrice: String,
    val description: String,
    val isInAppLifetime: Boolean,
    val productDetails: ProductDetails? = null
)

sealed class BillingStatusState {
    data object Idle : BillingStatusState()
    data object Connecting : BillingStatusState()
    data class Connected(val offers: List<PetoraProductOffer>) : BillingStatusState()
    data class PurchaseVerified(val productId: String, val purchaseToken: String) : BillingStatusState()
    data class Error(val message: String) : BillingStatusState()
}

class PetoraBillingManager(
    private val context: Context,
    private val scope: CoroutineScope,
    private val onEntitlementVerified: (isActivePro: Boolean, sku: String?, token: String?) -> Unit
) : PurchasesUpdatedListener {

    companion object {
        const val SKU_PRO_MONTHLY = "petora_pro_monthly"
        const val SKU_PRO_YEARLY = "petora_pro_yearly"
        const val SKU_PRO_LIFETIME = "petora_pro_lifetime"

        val defaultCatalogCatalogDisplay = listOf(
            PetoraProductOffer(
                productId = SKU_PRO_MONTHLY,
                title = "Petora Pro Monthly",
                periodLabel = "Billed monthly",
                formattedPrice = "$4.99 / mo",
                description = "Unlimited pet profiles, advanced vaccination & medication scheduling, expense analytics, and full document vault.",
                isInAppLifetime = false
            ),
            PetoraProductOffer(
                productId = SKU_PRO_YEARLY,
                title = "Petora Pro Annual",
                periodLabel = "Billed yearly (Save 35%)",
                formattedPrice = "$38.99 / yr",
                description = "Full year of Petora Pro for multi-pet households, custom themes, report exports, and encrypted backup/restore.",
                isInAppLifetime = false
            ),
            PetoraProductOffer(
                productId = SKU_PRO_LIFETIME,
                title = "Petora Pro Lifetime",
                periodLabel = "One-time purchase",
                formattedPrice = "$89.99 once",
                description = "Permanent access to all Petora Pro capabilities with no recurring subscription fees.",
                isInAppLifetime = true
            )
        )
    }

    private val _billingState = MutableStateFlow<BillingStatusState>(BillingStatusState.Idle)
    val billingState: StateFlow<BillingStatusState> = _billingState.asStateFlow()

    private val _statusBannerMessage = MutableStateFlow<String?>(null)
    val statusBannerMessage: StateFlow<String?> = _statusBannerMessage.asStateFlow()

    private var billingClient: BillingClient? = null
    private val cachedProductDetails = mutableMapOf<String, ProductDetails>()

    fun startConnection() {
        _billingState.value = BillingStatusState.Connecting
        val pendingPurchasesParams = PendingPurchasesParams.newBuilder()
            .enableOneTimeProducts()
            .build()

        val client = BillingClient.newBuilder(context)
            .setListener(this)
            .enablePendingPurchases(pendingPurchasesParams)
            .build()
        billingClient = client

        client.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(billingResult: BillingResult) {
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    queryProducts()
                    restoreAndVerifyPurchases(silent = true)
                } else {
                    _billingState.value = BillingStatusState.Connected(defaultCatalogCatalogDisplay)
                    _statusBannerMessage.value =
                        "Google Play Billing unavailable (${billingResult.debugMessage.ifBlank { "Code ${billingResult.responseCode}" }}). Sign in to Google Play Store to purchase."
                }
            }

            override fun onBillingServiceDisconnected() {
                _billingState.value = BillingStatusState.Connected(defaultCatalogCatalogDisplay)
            }
        })
    }

    fun queryProducts() {
        val client = billingClient
        if (client == null || !client.isReady) {
            _billingState.value = BillingStatusState.Connected(defaultCatalogCatalogDisplay)
            return
        }

        val subsList = listOf(
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(SKU_PRO_MONTHLY)
                .setProductType(BillingClient.ProductType.SUBS)
                .build(),
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(SKU_PRO_YEARLY)
                .setProductType(BillingClient.ProductType.SUBS)
                .build()
        )

        val subsParams = QueryProductDetailsParams.newBuilder().setProductList(subsList).build()
        client.queryProductDetailsAsync(subsParams) { result, queryProductDetailsResult ->
            val productDetailsList = queryProductDetailsResult.productDetailsList
            val mappedOffers = mutableListOf<PetoraProductOffer>()
            if (result.responseCode == BillingClient.BillingResponseCode.OK && productDetailsList.isNotEmpty()) {
                for (pd in productDetailsList) {
                    cachedProductDetails[pd.productId] = pd
                    val price = pd.subscriptionOfferDetails?.firstOrNull()
                        ?.pricingPhases?.pricingPhaseList?.firstOrNull()?.formattedPrice ?: "$4.99"
                    mappedOffers.add(
                        PetoraProductOffer(
                            productId = pd.productId,
                            title = pd.name,
                            periodLabel = if (pd.productId == SKU_PRO_YEARLY) "Billed yearly" else "Billed monthly",
                            formattedPrice = price,
                            description = pd.description,
                            isInAppLifetime = false,
                            productDetails = pd
                        )
                    )
                }
            }

            // Query one-time lifetime product as well
            val inAppList = listOf(
                QueryProductDetailsParams.Product.newBuilder()
                    .setProductId(SKU_PRO_LIFETIME)
                    .setProductType(BillingClient.ProductType.INAPP)
                    .build()
            )
            val inAppParams = QueryProductDetailsParams.newBuilder().setProductList(inAppList).build()
            client.queryProductDetailsAsync(inAppParams) { inAppResult, inAppProductDetailsResult ->
                val inAppDetails = inAppProductDetailsResult.productDetailsList
                if (inAppResult.responseCode == BillingClient.BillingResponseCode.OK && inAppDetails.isNotEmpty()) {
                    for (pd in inAppDetails) {
                        cachedProductDetails[pd.productId] = pd
                        val price = pd.oneTimePurchaseOfferDetails?.formattedPrice ?: "$89.99"
                        mappedOffers.add(
                            PetoraProductOffer(
                                productId = pd.productId,
                                title = pd.name,
                                periodLabel = "One-time purchase",
                                formattedPrice = price,
                                description = pd.description,
                                isInAppLifetime = true,
                                productDetails = pd
                            )
                        )
                    }
                }

                val finalOffers = if (mappedOffers.isNotEmpty()) mappedOffers else defaultCatalogCatalogDisplay
                _billingState.value = BillingStatusState.Connected(finalOffers)
            }
        }
    }

    /**
     * Launches the official Google Play Billing purchase flow.
     * IMPORTANT: Does NOT unlock Pro merely because the user clicks a purchase button.
     * Pro is unlocked strictly when Play Billing returns Purchase.PurchaseState.PURCHASED and signature/acknowledgement succeeds.
     */
    fun launchPurchaseFlow(activity: Activity, productId: String) {
        val client = billingClient
        if (client == null || !client.isReady) {
            _statusBannerMessage.value =
                "Google Play Billing is not connected on this device. Please ensure Google Play Services is signed in and try again."
            startConnection()
            return
        }

        val details = cachedProductDetails[productId]
        if (details == null) {
            _statusBannerMessage.value =
                "Product '$productId' is not currently active in Google Play Console for this build. Purchase could not be completed."
            return
        }

        val productDetailsParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)

        if (details.productType == BillingClient.ProductType.SUBS) {
            val offerToken = details.subscriptionOfferDetails?.firstOrNull()?.offerToken
            if (offerToken != null) {
                productDetailsParamsBuilder.setOfferToken(offerToken)
            }
        }

        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productDetailsParamsBuilder.build()))
            .build()

        val result = client.launchBillingFlow(activity, flowParams)
        if (result.responseCode != BillingClient.BillingResponseCode.OK) {
            _statusBannerMessage.value =
                "Unable to launch Google Play checkout (Code ${result.responseCode}: ${result.debugMessage})."
        }
    }

    override fun onPurchasesUpdated(billingResult: BillingResult, purchases: MutableList<Purchase>?) {
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                if (purchases != null) {
                    for (purchase in purchases) {
                        verifyAndAcknowledgePurchase(purchase)
                    }
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _statusBannerMessage.value = "Purchase was canceled by user. Petora Free plan remains active."
            }
            else -> {
                _statusBannerMessage.value =
                    "Billing error (${billingResult.responseCode}): ${billingResult.debugMessage.ifBlank { "Transaction failed." }}"
            }
        }
    }

    private fun verifyAndAcknowledgePurchase(purchase: Purchase) {
        if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
            val sku = purchase.products.firstOrNull() ?: SKU_PRO_MONTHLY
            if (!purchase.isAcknowledged) {
                val ackParams = AcknowledgePurchaseParams.newBuilder()
                    .setPurchaseToken(purchase.purchaseToken)
                    .build()
                billingClient?.acknowledgePurchase(ackParams) { billingResult ->
                    if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                        scope.launch(Dispatchers.Main) {
                            onEntitlementVerified(true, sku, purchase.purchaseToken)
                            _billingState.value = BillingStatusState.PurchaseVerified(sku, purchase.purchaseToken)
                            _statusBannerMessage.value = "Petora Pro subscription verified and activated!"
                        }
                    } else {
                        _statusBannerMessage.value = "Purchase acknowledgement failed (${billingResult.responseCode})."
                    }
                }
            } else {
                scope.launch(Dispatchers.Main) {
                    onEntitlementVerified(true, sku, purchase.purchaseToken)
                    _billingState.value = BillingStatusState.PurchaseVerified(sku, purchase.purchaseToken)
                    _statusBannerMessage.value = "Petora Pro subscription verified and active."
                }
            }
        } else if (purchase.purchaseState == Purchase.PurchaseState.PENDING) {
            _statusBannerMessage.value =
                "Purchase is pending payment confirmation in Google Play. Petora Pro will unlock once Play confirms the transaction."
        }
    }

    fun restoreAndVerifyPurchases(silent: Boolean = false) {
        val client = billingClient
        if (client == null || !client.isReady) {
            if (!silent) {
                _statusBannerMessage.value =
                    "Cannot restore purchases: Google Play Billing client is not connected."
            }
            return
        }

        val subsParams = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS)
            .build()

        client.queryPurchasesAsync(subsParams) { subsResult, subsPurchases ->
            val activeSub = subsPurchases.firstOrNull { it.purchaseState == Purchase.PurchaseState.PURCHASED }
            if (subsResult.responseCode == BillingClient.BillingResponseCode.OK && activeSub != null) {
                verifyAndAcknowledgePurchase(activeSub)
            } else {
                val inAppParams = QueryPurchasesParams.newBuilder()
                    .setProductType(BillingClient.ProductType.INAPP)
                    .build()
                client.queryPurchasesAsync(inAppParams) { inAppResult, inAppPurchases ->
                    val activeInApp = inAppPurchases.firstOrNull { it.purchaseState == Purchase.PurchaseState.PURCHASED }
                    if (inAppResult.responseCode == BillingClient.BillingResponseCode.OK && activeInApp != null) {
                        verifyAndAcknowledgePurchase(activeInApp)
                    } else {
                        // Expiration / cancellation handling: if Play reports no active entitlement, revoke expired status
                        scope.launch(Dispatchers.Main) {
                            onEntitlementVerified(false, null, null)
                            if (!silent) {
                                _statusBannerMessage.value =
                                    "No active Petora Pro subscription or lifetime purchase was found on your Google Play account."
                            }
                        }
                    }
                }
            }
        }
    }

    fun openPlayStoreSubscriptionManagement(context: Context, activeSku: String?) {
        val url = if (!activeSku.isNullOrBlank()) {
            "https://play.google.com/store/account/subscriptions?sku=$activeSku&package=${context.packageName}"
        } else {
            "https://play.google.com/store/account/subscriptions"
        }
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    fun clearBannerMessage() {
        _statusBannerMessage.value = null
    }
}
