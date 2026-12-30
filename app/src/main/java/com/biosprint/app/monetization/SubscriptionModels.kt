package com.biosprint.app.monetization

/**
 * Single source of truth for SciSprint Pro subscription constants & pure entitlement logic.
 * Zero Android dependencies so every state transition is thoroughly JVM unit-testable.
 */
object SciSprintBillingConfig {
    const val PRO_PRODUCT_ID = "scisprint_pro"
    const val PRO_DISPLAY_PRICE_FALLBACK = "₹299"
    const val PRO_DISPLAY_PERIOD_FALLBACK = "3 Months"
    const val PRIVACY_POLICY_URL = "https://abdus5amad.github.io/scisprint-privacy/"
    const val APP_PACKAGE_NAME = "com.biosprint.app"

    // Official Google AdMob TEST ad unit IDs ONLY (never commit unverified production IDs).
    const val TEST_ADMOB_APP_ID = "ca-app-pub-3940256099942544~3347511713"
    const val TEST_BANNER_AD_UNIT_ID = "ca-app-pub-3940256099942544/6300978111"
    const val TEST_REWARDED_AD_UNIT_ID = "ca-app-pub-3940256099942544/5224354917"

    /**
     * True strictly while official Google AdMob sample/test IDs are configured.
     * Prevents missing production UMP messages from silently blocking Google test ads
     * while preserving strict UMP enforcement once production IDs are supplied.
     */
    val isUsingOfficialTestAds: Boolean
        get() = TEST_REWARDED_AD_UNIT_ID.startsWith("ca-app-pub-3940256099942544/") &&
            TEST_BANNER_AD_UNIT_ID.startsWith("ca-app-pub-3940256099942544/")

    fun manageSubscriptionUrl(productId: String = PRO_PRODUCT_ID): String =
        "https://play.google.com/store/account/subscriptions?sku=$productId&package=$APP_PACKAGE_NAME"
}

enum class EntitlementStatus {
    FREE,
    PRO_ACTIVE,
    PENDING,
    GRACE_PERIOD,
    ACCOUNT_HOLD,
    EXPIRED
}

enum class PurchaseOutcome {
    SUCCESS,
    PENDING,
    CANCELLED,
    ALREADY_OWNED,
    ERROR,
    NOT_AVAILABLE
}

data class SubscriptionPlanDetails(
    val productId: String = SciSprintBillingConfig.PRO_PRODUCT_ID,
    val formattedPrice: String = SciSprintBillingConfig.PRO_DISPLAY_PRICE_FALLBACK,
    val billingPeriodLabel: String = SciSprintBillingConfig.PRO_DISPLAY_PERIOD_FALLBACK,
    val offerToken: String = "",
    val isLiveFromPlayStore: Boolean = false
)

data class ProEntitlementState(
    val status: EntitlementStatus = EntitlementStatus.FREE,
    val productId: String? = null,
    val autoRenewing: Boolean = false,
    val lastVerifiedAtMillis: Long = 0L,
    val purchaseTokenHash: String? = null,
    val statusMessage: String? = null
) {
    /**
     * Pro benefits apply during active subscription and Google Play grace period.
     * PENDING, ACCOUNT_HOLD, EXPIRED, and FREE never unlock ad-free Pro.
     */
    val isPro: Boolean
        get() = status == EntitlementStatus.PRO_ACTIVE || status == EntitlementStatus.GRACE_PERIOD

    fun shouldShowAds(canRequestAdsByConsent: Boolean): Boolean =
        !isPro && canRequestAdsByConsent

    val displayBadge: String
        get() = when (status) {
            EntitlementStatus.PRO_ACTIVE -> "Pro Active"
            EntitlementStatus.GRACE_PERIOD -> "Pro (Renewal Issue)"
            EntitlementStatus.PENDING -> "Payment Pending"
            EntitlementStatus.ACCOUNT_HOLD -> "Account Hold"
            EntitlementStatus.EXPIRED -> "Expired"
            EntitlementStatus.FREE -> "Free"
        }
}

/**
 * Pure state machine evaluating verified Google Play Billing purchase states.
 * Never grants permanent Pro from a local SharedPreferences boolean.
 */
object EntitlementEvaluator {

    const val PURCHASE_STATE_UNSPECIFIED = 0
    const val PURCHASE_STATE_PURCHASED = 1
    const val PURCHASE_STATE_PENDING = 2

    fun fromPlayPurchaseState(
        hasMatchingProduct: Boolean,
        purchaseState: Int,
        autoRenewing: Boolean,
        nowMillis: Long,
        inGracePeriod: Boolean = false,
        inAccountHold: Boolean = false,
        tokenHash: String? = null
    ): ProEntitlementState {
        if (!hasMatchingProduct) {
            return ProEntitlementState(
                status = EntitlementStatus.FREE,
                lastVerifiedAtMillis = nowMillis,
                statusMessage = "No active SciSprint Pro subscription found."
            )
        }
        if (inAccountHold) {
            return ProEntitlementState(
                status = EntitlementStatus.ACCOUNT_HOLD,
                productId = SciSprintBillingConfig.PRO_PRODUCT_ID,
                autoRenewing = autoRenewing,
                lastVerifiedAtMillis = nowMillis,
                purchaseTokenHash = tokenHash,
                statusMessage = "Subscription is on account hold. Update payment method in Google Play."
            )
        }
        if (inGracePeriod) {
            return ProEntitlementState(
                status = EntitlementStatus.GRACE_PERIOD,
                productId = SciSprintBillingConfig.PRO_PRODUCT_ID,
                autoRenewing = autoRenewing,
                lastVerifiedAtMillis = nowMillis,
                purchaseTokenHash = tokenHash,
                statusMessage = "Payment renewal issue — Pro remains active during grace period."
            )
        }
        return when (purchaseState) {
            PURCHASE_STATE_PURCHASED -> ProEntitlementState(
                status = EntitlementStatus.PRO_ACTIVE,
                productId = SciSprintBillingConfig.PRO_PRODUCT_ID,
                autoRenewing = autoRenewing,
                lastVerifiedAtMillis = nowMillis,
                purchaseTokenHash = tokenHash,
                statusMessage = if (autoRenewing) "SciSprint Pro is active (auto-renews)." else "SciSprint Pro is active (cancels at end of billing period)."
            )
            PURCHASE_STATE_PENDING -> ProEntitlementState(
                status = EntitlementStatus.PENDING,
                productId = SciSprintBillingConfig.PRO_PRODUCT_ID,
                autoRenewing = false,
                lastVerifiedAtMillis = nowMillis,
                purchaseTokenHash = tokenHash,
                statusMessage = "Purchase is pending confirmation from Google Play."
            )
            else -> ProEntitlementState(
                status = EntitlementStatus.EXPIRED,
                lastVerifiedAtMillis = nowMillis,
                statusMessage = "Subscription is not active."
            )
        }
    }

    /**
     * On authoritative restore/query: if Google Play reports zero active subscriptions
     * while the device previously showed Pro, immediately downgrade to EXPIRED (or FREE).
     */
    fun reconcileWithEmptyQuery(previous: ProEntitlementState, nowMillis: Long): ProEntitlementState {
        return if (previous.isPro) {
            ProEntitlementState(
                status = EntitlementStatus.EXPIRED,
                lastVerifiedAtMillis = nowMillis,
                statusMessage = "Your SciSprint Pro subscription has expired."
            )
        } else {
            ProEntitlementState(
                status = EntitlementStatus.FREE,
                lastVerifiedAtMillis = nowMillis,
                statusMessage = "No active SciSprint Pro subscription found."
            )
        }
    }

    fun formatBillingPeriod(isoPeriod: String): String = when (isoPeriod.uppercase()) {
        "P3M" -> "3 Months"
        "P1M" -> "1 Month"
        "P6M" -> "6 Months"
        "P1Y" -> "1 Year"
        "P1W" -> "1 Week"
        else -> SciSprintBillingConfig.PRO_DISPLAY_PERIOD_FALLBACK
    }
}

/**
 * Prevents duplicate reward grants for the same rewarded-ad session
 * and guarantees rewards are granted ONLY after the SDK reward callback fires.
 */
class RewardedAdGate {
    private val grantedSessionIds = mutableSetOf<String>()

    fun grantOnce(sessionId: String, callbackConfirmed: Boolean, onGrant: () -> Unit): Boolean {
        if (!callbackConfirmed || sessionId.isBlank()) return false
        if (sessionId in grantedSessionIds) return false
        grantedSessionIds.add(sessionId)
        onGrant()
        return true
    }

    fun hasGranted(sessionId: String): Boolean = sessionId in grantedSessionIds
}
