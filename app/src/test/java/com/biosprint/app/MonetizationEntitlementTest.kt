package com.biosprint.app

import com.biosprint.app.monetization.EntitlementEvaluator
import com.biosprint.app.monetization.EntitlementStatus
import com.biosprint.app.monetization.ProEntitlementState
import com.biosprint.app.monetization.RewardedAdGate
import com.biosprint.app.monetization.SciSprintBillingConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * JVM unit tests for SciSprint Pro entitlement, Google Play Billing state transitions,
 * AdMob gating, and rewarded-ad duplicate-grant prevention.
 */
class MonetizationEntitlementTest {

    @Test
    fun freeUser_seesPermittedAdsWhenConsentReady() {
        val state = ProEntitlementState(status = EntitlementStatus.FREE)
        assertFalse(state.isPro)
        assertTrue(state.shouldShowAds(canRequestAdsByConsent = true))
        assertFalse(state.shouldShowAds(canRequestAdsByConsent = false))
    }

    @Test
    fun proUser_seesZeroAdsEvenWhenConsentReady() {
        val active = EntitlementEvaluator.fromPlayPurchaseState(
            hasMatchingProduct = true,
            purchaseState = EntitlementEvaluator.PURCHASE_STATE_PURCHASED,
            autoRenewing = true,
            nowMillis = 1_000L
        )
        assertTrue(active.isPro)
        assertEquals(EntitlementStatus.PRO_ACTIVE, active.status)
        assertFalse(active.shouldShowAds(canRequestAdsByConsent = true))
    }

    @Test
    fun pendingPurchase_doesNotUnlockPro() {
        val pending = EntitlementEvaluator.fromPlayPurchaseState(
            hasMatchingProduct = true,
            purchaseState = EntitlementEvaluator.PURCHASE_STATE_PENDING,
            autoRenewing = false,
            nowMillis = 1_000L
        )
        assertEquals(EntitlementStatus.PENDING, pending.status)
        assertFalse(pending.isPro)
        assertTrue(pending.shouldShowAds(canRequestAdsByConsent = true))
    }

    @Test
    fun gracePeriod_keepsProActive_accountHold_suspendsPro() {
        val grace = EntitlementEvaluator.fromPlayPurchaseState(
            hasMatchingProduct = true,
            purchaseState = EntitlementEvaluator.PURCHASE_STATE_PURCHASED,
            autoRenewing = true,
            nowMillis = 1_000L,
            inGracePeriod = true
        )
        assertTrue(grace.isPro)
        assertFalse(grace.shouldShowAds(canRequestAdsByConsent = true))

        val hold = EntitlementEvaluator.fromPlayPurchaseState(
            hasMatchingProduct = true,
            purchaseState = EntitlementEvaluator.PURCHASE_STATE_PURCHASED,
            autoRenewing = true,
            nowMillis = 2_000L,
            inAccountHold = true
        )
        assertFalse(hold.isPro)
        assertEquals(EntitlementStatus.ACCOUNT_HOLD, hold.status)
    }

    @Test
    fun expirationReconciliation_downgradesProWhenPlayQueryEmpty() {
        val prevPro = ProEntitlementState(
            status = EntitlementStatus.PRO_ACTIVE,
            productId = SciSprintBillingConfig.PRO_PRODUCT_ID,
            autoRenewing = false,
            lastVerifiedAtMillis = 1_000L
        )
        val afterExpiry = EntitlementEvaluator.reconcileWithEmptyQuery(prevPro, nowMillis = 99_000L)
        assertEquals(EntitlementStatus.EXPIRED, afterExpiry.status)
        assertFalse(afterExpiry.isPro)
        assertTrue(afterExpiry.shouldShowAds(canRequestAdsByConsent = true))
    }

    @Test
    fun restoreAndRestart_nonMatchingProductReturnsFree() {
        val state = EntitlementEvaluator.fromPlayPurchaseState(
            hasMatchingProduct = false,
            purchaseState = EntitlementEvaluator.PURCHASE_STATE_UNSPECIFIED,
            autoRenewing = false,
            nowMillis = 5_000L
        )
        assertEquals(EntitlementStatus.FREE, state.status)
        assertFalse(state.isPro)
    }

    @Test
    fun rewardedAdGate_grantsOnlyOnConfirmedCallbackAndNeverDuplicates() {
        val gate = RewardedAdGate()
        var grantCount = 0

        // Unconfirmed callback must never grant
        val blocked = gate.grantOnce("session_1", callbackConfirmed = false) { grantCount++ }
        assertFalse(blocked)
        assertEquals(0, grantCount)

        // Confirmed callback grants once
        val first = gate.grantOnce("session_1", callbackConfirmed = true) { grantCount++ }
        assertTrue(first)
        assertEquals(1, grantCount)

        // Duplicate callback for same session must be rejected
        val dup = gate.grantOnce("session_1", callbackConfirmed = true) { grantCount++ }
        assertFalse(dup)
        assertEquals(1, grantCount)
    }

    @Test
    fun billingConfig_usesExpectedProductIdAndTestAdIds() {
        assertEquals("scisprint_pro", SciSprintBillingConfig.PRO_PRODUCT_ID)
        assertEquals("3 Months", EntitlementEvaluator.formatBillingPeriod("P3M"))
        assertTrue(SciSprintBillingConfig.TEST_BANNER_AD_UNIT_ID.startsWith("ca-app-pub-3940256099942544/"))
        assertTrue(SciSprintBillingConfig.TEST_REWARDED_AD_UNIT_ID.startsWith("ca-app-pub-3940256099942544/"))
        assertTrue(SciSprintBillingConfig.isUsingOfficialTestAds)
        assertTrue(SciSprintBillingConfig.manageSubscriptionUrl().contains("scisprint_pro"))
    }
}
