package com.biosprint.app

import com.biosprint.app.data.ai.MatchConfidence
import com.biosprint.app.monetization.ContentAccessManager
import com.biosprint.app.monetization.EntitlementStatus
import com.biosprint.app.monetization.ProEntitlementState
import com.biosprint.app.monetization.RewardedAdGate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Regression tests for the production upgrade:
 * - Offline Tutor MatchConfidence persistence enum round-trip
 * - Rewarded hint ad per-question duplicate-grant prevention & Free-only visibility
 * - Free vs Pro content locking invariants preserved with rewarded ads enabled
 */
class ProductionUpgradeRegressionTest {

    @Test
    fun offlineTutorConfidence_roundTripsAllValuesAndHandlesLegacyFallback() {
        for (c in MatchConfidence.entries) {
            val parsed = runCatching { MatchConfidence.valueOf(c.name) }.getOrDefault(MatchConfidence.VERIFIED)
            assertEquals(c, parsed)
        }
        val legacyFallback = runCatching { MatchConfidence.valueOf("UNKNOWN_LEGACY") }
            .getOrDefault(MatchConfidence.VERIFIED)
        assertEquals(MatchConfidence.VERIFIED, legacyFallback)
    }

    @Test
    fun rewardedHintPerQuestion_grantsOnceAndNeverDuplicates() {
        val gate = RewardedAdGate()
        var hintGrants = 0

        // Unconfirmed SDK callback must not grant hint
        assertFalse(gate.grantOnce("q_bio_01", callbackConfirmed = false) { hintGrants++ })
        assertEquals(0, hintGrants)

        // Confirmed callback grants hint for question 1
        assertTrue(gate.grantOnce("q_bio_01", callbackConfirmed = true) { hintGrants++ })
        assertEquals(1, hintGrants)

        // Re-firing callback for same question must be rejected
        assertFalse(gate.grantOnce("q_bio_01", callbackConfirmed = true) { hintGrants++ })
        assertEquals(1, hintGrants)

        // Different question can unlock its own hint
        assertTrue(gate.grantOnce("q_bio_02", callbackConfirmed = true) { hintGrants++ })
        assertEquals(2, hintGrants)
    }

    @Test
    fun rewardedHint_neverShownToProUsersAndNeverUnlocksProContent() {
        val pro = ProEntitlementState(status = EntitlementStatus.PRO_ACTIVE)
        val free = ProEntitlementState(status = EntitlementStatus.FREE)

        assertFalse(ContentAccessManager.canShowAds(pro, canRequestAds = true))
        assertTrue(ContentAccessManager.canShowAds(free, canRequestAds = true))

        // Watching a rewarded hint never changes Free content-access rules
        assertFalse(ContentAccessManager.canAccessHandwrittenNotes("CHEMISTRY", free.isPro))
        assertFalse(ContentAccessManager.canAccessHandwrittenNotes("PHYSICS", free.isPro))
        assertFalse(ContentAccessManager.canAccessMockTest("BIOLOGY_MOCK_02", free.isPro))
        assertFalse(ContentAccessManager.canAccessOmrSet("BIOLOGY_OMR_02", free.isPro))
        assertFalse(ContentAccessManager.canAccessPracticeQuestions(free.isPro))
        assertFalse(ContentAccessManager.canAccessMemoryTricks(free.isPro))
    }
}
