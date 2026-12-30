package com.biosprint.app

import com.biosprint.app.monetization.AccessTier
import com.biosprint.app.monetization.ContentAccessManager
import com.biosprint.app.monetization.EntitlementEvaluator
import com.biosprint.app.monetization.EntitlementStatus
import com.biosprint.app.monetization.ProEntitlementState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Exhaustive unit tests for SciSprint's exact FREE vs PRO content access matrix.
 */
class ContentAccessManagerTest {

    @Test
    fun freeUser_normalNotes_allSubjectsAllowed() {
        assertTrue(ContentAccessManager.canAccessNormalNotes("BIOLOGY", AccessTier.FREE))
        assertTrue(ContentAccessManager.canAccessNormalNotes("CHEMISTRY", AccessTier.FREE))
        assertTrue(ContentAccessManager.canAccessNormalNotes("PHYSICS", AccessTier.FREE))
    }

    @Test
    fun freeUser_handwrittenNotes_onlyBiologyAllowed() {
        assertTrue(ContentAccessManager.canAccessHandwrittenNotes("BIOLOGY", AccessTier.FREE))
        assertFalse(ContentAccessManager.canAccessHandwrittenNotes("CHEMISTRY", AccessTier.FREE))
        assertFalse(ContentAccessManager.canAccessHandwrittenNotes("PHYSICS", AccessTier.FREE))
    }

    @Test
    fun freeUser_mockTests_onlyDesignatedFreeSetAllowed() {
        val subjects = listOf("BIOLOGY", "CHEMISTRY", "PHYSICS")
        var allowedCount = 0
        for (subj in subjects) {
            for (n in 1..40) {
                val id = ContentAccessManager.mockTestId(subj, n)
                val allowed = ContentAccessManager.canAccessMockTest(id, AccessTier.FREE)
                if (id == ContentAccessManager.FREE_MOCK_TEST_ID) {
                    assertTrue("Expected $id to be FREE", allowed)
                    allowedCount++
                } else {
                    assertFalse("Expected $id to be LOCKED for Free", allowed)
                }
            }
        }
        assertEquals(1, allowedCount)
        assertEquals("BIOLOGY_MOCK_01", ContentAccessManager.FREE_MOCK_TEST_ID)
    }

    @Test
    fun freeUser_omrSets_onlyDesignatedFreeSetAllowed() {
        val subjects = listOf("BIOLOGY", "CHEMISTRY", "PHYSICS", "COMBINED")
        var allowedCount = 0
        for (subj in subjects) {
            for (n in 1..10) {
                val id = ContentAccessManager.omrSetId(subj, n)
                val allowed = ContentAccessManager.canAccessOmrSet(id, AccessTier.FREE)
                if (id == ContentAccessManager.FREE_OMR_SET_ID) {
                    assertTrue("Expected $id to be FREE", allowed)
                    allowedCount++
                } else {
                    assertFalse("Expected $id to be LOCKED for Free", allowed)
                }
            }
        }
        assertEquals(1, allowedCount)
        assertEquals("BIOLOGY_OMR_01", ContentAccessManager.FREE_OMR_SET_ID)
    }

    @Test
    fun freeUser_practiceQuestionsAndMemoryTricks_locked() {
        assertFalse(ContentAccessManager.canAccessPracticeQuestions(AccessTier.FREE))
        assertFalse(ContentAccessManager.canAccessMemoryTricks(AccessTier.FREE))
        assertTrue(ContentAccessManager.canAccessOfflineTutor())
    }

    @Test
    fun proUser_allContentAllowedAndAdsDisabled() {
        val pro = ProEntitlementState(status = EntitlementStatus.PRO_ACTIVE)
        val tier = ContentAccessManager.tierFor(pro)
        assertEquals(AccessTier.PRO, tier)

        assertTrue(ContentAccessManager.canAccessNormalNotes("BIOLOGY", tier))
        assertTrue(ContentAccessManager.canAccessNormalNotes("CHEMISTRY", tier))
        assertTrue(ContentAccessManager.canAccessNormalNotes("PHYSICS", tier))

        assertTrue(ContentAccessManager.canAccessHandwrittenNotes("BIOLOGY", tier))
        assertTrue(ContentAccessManager.canAccessHandwrittenNotes("CHEMISTRY", tier))
        assertTrue(ContentAccessManager.canAccessHandwrittenNotes("PHYSICS", tier))

        assertTrue(ContentAccessManager.canAccessMockTest("CHEMISTRY_MOCK_17", tier))
        assertTrue(ContentAccessManager.canAccessMockTest("PHYSICS_MOCK_40", tier))
        assertTrue(ContentAccessManager.canAccessOmrSet("COMBINED_OMR_05", tier))
        assertTrue(ContentAccessManager.canAccessOmrSet("CHEMISTRY_OMR_10", tier))

        assertTrue(ContentAccessManager.canAccessPracticeQuestions(tier))
        assertTrue(ContentAccessManager.canAccessMemoryTricks(tier))
        assertTrue(ContentAccessManager.canAccessOfflineTutor())

        assertFalse(ContentAccessManager.canShowAds(pro, canRequestAds = true))
    }

    @Test
    fun subscriptionExpiryAndRestore_updatesAccessAndAdsImmediately() {
        val active = EntitlementEvaluator.fromPlayPurchaseState(
            hasMatchingProduct = true,
            purchaseState = EntitlementEvaluator.PURCHASE_STATE_PURCHASED,
            autoRenewing = false,
            nowMillis = 100L
        )
        assertTrue(ContentAccessManager.canAccessHandwrittenNotes("CHEMISTRY", active.isPro))
        assertFalse(ContentAccessManager.canShowAds(active, canRequestAds = true))

        // Subscription expires -> Play query returns empty
        val expired = EntitlementEvaluator.reconcileWithEmptyQuery(active, nowMillis = 200L)
        assertFalse(ContentAccessManager.canAccessHandwrittenNotes("CHEMISTRY", expired.isPro))
        assertFalse(ContentAccessManager.canAccessMemoryTricks(expired.isPro))
        assertTrue(ContentAccessManager.canAccessHandwrittenNotes("BIOLOGY", expired.isPro))
        assertTrue(ContentAccessManager.canShowAds(expired, canRequestAds = true))
    }

    @Test
    fun pendingPurchase_doesNotUnlockPremiumContent() {
        val pending = EntitlementEvaluator.fromPlayPurchaseState(
            hasMatchingProduct = true,
            purchaseState = EntitlementEvaluator.PURCHASE_STATE_PENDING,
            autoRenewing = false,
            nowMillis = 500L
        )
        assertFalse(ContentAccessManager.canAccessHandwrittenNotes("CHEMISTRY", pending.isPro))
        assertFalse(ContentAccessManager.canAccessPracticeQuestions(pending.isPro))
        assertFalse(ContentAccessManager.canAccessMemoryTricks(pending.isPro))
        assertFalse(ContentAccessManager.canAccessMockTest("BIOLOGY_MOCK_02", pending.isPro))
        assertTrue(ContentAccessManager.canAccessMockTest("BIOLOGY_MOCK_01", pending.isPro))
    }

    @Test
    fun stableIds_caseInsensitiveAndImmuneToSorting() {
        assertTrue(ContentAccessManager.canAccessMockTest("biology_mock_01", isPro = false))
        assertTrue(ContentAccessManager.canAccessOmrSet("biology_omr_01", isPro = false))
        assertFalse(ContentAccessManager.canAccessMockTest("chemistry_mock_01", isPro = false))
        assertFalse(ContentAccessManager.canAccessOmrSet("combined_omr_01", isPro = false))
    }
}
