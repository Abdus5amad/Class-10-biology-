package com.biosprint.app.monetization

import android.app.Activity
import android.content.Context
import android.util.Log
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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.security.MessageDigest

/**
 * Authoritative Google Play Billing manager for SciSprint Pro (`scisprint_pro`).
 *
 * - Queries live subscription pricing & billing period from Google Play.
 * - Verifies purchases via Play Billing purchase state and acknowledges unacknowledged purchases.
 * - Never grants permanent Pro from a local SharedPreferences boolean.
 * - Reconciles entitlement on app start, resume, and explicit Restore Purchases.
 * - Never embeds service account credentials or secret keys in the Android APK.
 */
class BillingManager(private val context: Context) : PurchasesUpdatedListener {

    companion object {
        private const val TAG = "SciSprintBilling"
    }

    private val _entitlement = MutableStateFlow(ProEntitlementState())
    val entitlement: StateFlow<ProEntitlementState> = _entitlement.asStateFlow()

    private val _planDetails = MutableStateFlow(SubscriptionPlanDetails())
    val planDetails: StateFlow<SubscriptionPlanDetails> = _planDetails.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _lastMessage = MutableStateFlow<String?>(null)
    val lastMessage: StateFlow<String?> = _lastMessage.asStateFlow()

    private var cachedProductDetails: ProductDetails? = null
    private var isConnecting = false

    private val billingClient: BillingClient = BillingClient.newBuilder(context.applicationContext)
        .setListener(this)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .enablePrepaidPlans()
                .build()
        )
        .build()

    fun startConnection(onReady: (() -> Unit)? = null) {
        if (billingClient.isReady) {
            queryProductDetails()
            queryExistingPurchases()
            onReady?.invoke()
            return
        }
        if (isConnecting) return
        isConnecting = true
        runCatching {
            billingClient.startConnection(object : BillingClientStateListener {
                override fun onBillingSetupFinished(result: BillingResult) {
                    isConnecting = false
                    if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                        Log.d(TAG, "BillingClient connected")
                        queryProductDetails()
                        queryExistingPurchases()
                        onReady?.invoke()
                    } else {
                        Log.w(TAG, "Billing setup failed: code=${result.responseCode} msg=${result.debugMessage}")
                        _lastMessage.value = "Google Play Billing unavailable right now (${result.responseCode})."
                    }
                }

                override fun onBillingServiceDisconnected() {
                    isConnecting = false
                    Log.w(TAG, "BillingClient disconnected")
                }
            })
        }.onFailure { err ->
            isConnecting = false
            Log.w(TAG, "BillingClient start failed: ${err.javaClass.simpleName}")
        }
    }

    fun queryProductDetails() {
        if (!billingClient.isReady) return
        val productList = listOf(
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(SciSprintBillingConfig.PRO_PRODUCT_ID)
                .setProductType(BillingClient.ProductType.SUBS)
                .build()
        )
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(productList)
            .build()

        billingClient.queryProductDetailsAsync(params) { result, detailsList ->
            if (result.responseCode != BillingClient.BillingResponseCode.OK) {
                Log.w(TAG, "Product details query failed: code=${result.responseCode}")
                return@queryProductDetailsAsync
            }
            val details = detailsList.firstOrNull { it.productId == SciSprintBillingConfig.PRO_PRODUCT_ID }
            if (details == null) {
                Log.w(TAG, "Product '${SciSprintBillingConfig.PRO_PRODUCT_ID}' not yet configured in Play Console.")
                return@queryProductDetailsAsync
            }
            cachedProductDetails = details
            val offer = details.subscriptionOfferDetails?.firstOrNull()
            val pricingPhase = offer?.pricingPhases?.pricingPhaseList?.lastOrNull()
            if (offer != null && pricingPhase != null) {
                _planDetails.value = SubscriptionPlanDetails(
                    productId = details.productId,
                    formattedPrice = pricingPhase.formattedPrice,
                    billingPeriodLabel = EntitlementEvaluator.formatBillingPeriod(pricingPhase.billingPeriod),
                    offerToken = offer.offerToken,
                    isLiveFromPlayStore = true
                )
            }
        }
    }

    /**
     * Authoritative subscription reconciliation with Google Play.
     * Call on app start, Activity resume, and Restore Purchases.
     */
    fun queryExistingPurchases(showUserFeedback: Boolean = false) {
        if (!billingClient.isReady) {
            if (showUserFeedback) {
                _lastMessage.value = "Connecting to Google Play..."
                startConnection { queryExistingPurchases(showUserFeedback = true) }
            }
            return
        }
        if (showUserFeedback) _isBusy.value = true
        val params = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS)
            .build()

        billingClient.queryPurchasesAsync(params) { result, purchases ->
            _isBusy.value = false
            if (result.responseCode != BillingClient.BillingResponseCode.OK) {
                Log.w(TAG, "queryPurchasesAsync failed: code=${result.responseCode}")
                if (showUserFeedback) {
                    _lastMessage.value = "Unable to verify purchases right now (code ${result.responseCode})."
                }
                return@queryPurchasesAsync
            }

            val proPurchase = purchases.firstOrNull { p ->
                p.products.contains(SciSprintBillingConfig.PRO_PRODUCT_ID)
            }
            val now = System.currentTimeMillis()
            if (proPurchase == null) {
                val reconciled = EntitlementEvaluator.reconcileWithEmptyQuery(_entitlement.value, now)
                _entitlement.value = reconciled
                if (showUserFeedback) {
                    _lastMessage.value = reconciled.statusMessage
                }
                return@queryPurchasesAsync
            }

            applyVerifiedPurchase(proPurchase, showUserFeedback)
        }
    }

    fun launchPurchaseFlow(activity: Activity) {
        if (!billingClient.isReady) {
            _lastMessage.value = "Connecting to Google Play Billing. Please try again in a moment."
            startConnection()
            return
        }
        val details = cachedProductDetails
        val offerToken = _planDetails.value.offerToken
        if (details == null || offerToken.isBlank()) {
            _lastMessage.value = "Subscription product '${SciSprintBillingConfig.PRO_PRODUCT_ID}' is not available from Google Play yet."
            queryProductDetails()
            return
        }

        val productParams = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)
            .setOfferToken(offerToken)
            .build()

        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParams))
            .build()

        _isBusy.value = true
        val launchResult = billingClient.launchBillingFlow(activity, flowParams)
        if (launchResult.responseCode != BillingClient.BillingResponseCode.OK) {
            _isBusy.value = false
            _lastMessage.value = when (launchResult.responseCode) {
                BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> {
                    queryExistingPurchases(showUserFeedback = true)
                    "You already own SciSprint Pro. Restoring status..."
                }
                BillingClient.BillingResponseCode.USER_CANCELED -> "Purchase cancelled."
                else -> "Could not start purchase (code ${launchResult.responseCode})."
            }
        }
    }

    fun restorePurchases() {
        queryExistingPurchases(showUserFeedback = true)
    }

    fun clearMessage() {
        _lastMessage.value = null
    }

    override fun onPurchasesUpdated(result: BillingResult, purchases: List<Purchase>?) {
        _isBusy.value = false
        when (result.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                val proPurchase = purchases?.firstOrNull { p ->
                    p.products.contains(SciSprintBillingConfig.PRO_PRODUCT_ID)
                }
                if (proPurchase != null) {
                    applyVerifiedPurchase(proPurchase, showFeedback = true)
                } else {
                    queryExistingPurchases(showUserFeedback = true)
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _lastMessage.value = "Purchase cancelled. You remain on the current plan."
            }
            BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> {
                _lastMessage.value = "Subscription already owned. Restoring..."
                queryExistingPurchases(showUserFeedback = true)
            }
            else -> {
                Log.w(TAG, "onPurchasesUpdated error: code=${result.responseCode} msg=${result.debugMessage}")
                _lastMessage.value = "Purchase failed (code ${result.responseCode}). Please try again."
            }
        }
    }

    private fun applyVerifiedPurchase(purchase: Purchase, showFeedback: Boolean) {
        val now = System.currentTimeMillis()
        val tokenHash = sha256Short(purchase.purchaseToken)
        val evaluated = EntitlementEvaluator.fromPlayPurchaseState(
            hasMatchingProduct = true,
            purchaseState = purchase.purchaseState,
            autoRenewing = purchase.isAutoRenewing,
            nowMillis = now,
            tokenHash = tokenHash
        )
        _entitlement.value = evaluated

        if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED && !purchase.isAcknowledged) {
            val ackParams = AcknowledgePurchaseParams.newBuilder()
                .setPurchaseToken(purchase.purchaseToken)
                .build()
            billingClient.acknowledgePurchase(ackParams) { ackResult ->
                if (ackResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    Log.d(TAG, "Purchase acknowledged")
                } else {
                    Log.w(TAG, "Acknowledge failed: code=${ackResult.responseCode}")
                }
            }
        }

        if (showFeedback) {
            _lastMessage.value = evaluated.statusMessage
        }
    }

    fun release() {
        runCatching {
            if (billingClient.isReady) billingClient.endConnection()
        }
    }

    private fun sha256Short(raw: String): String = runCatching {
        val md = MessageDigest.getInstance("SHA-256")
        md.digest(raw.toByteArray(Charsets.UTF_8))
            .take(8)
            .joinToString("") { "%02x".format(it) }
    }.getOrDefault("")
}
