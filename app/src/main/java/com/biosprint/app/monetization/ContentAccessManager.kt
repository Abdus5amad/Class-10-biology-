package com.biosprint.app.monetization

import java.util.Locale

enum class AccessTier {
    FREE,
    PRO
}

/**
 * Centralized, deterministic FREE vs PRO content access control for SciSprint.
 *
 * Uses stable IDs (never display names or list indices) so sorting, filtering,
 * or chapter reordering can never accidentally unlock premium content.
 *
 * Exact Free Access Rules:
 * - Normal Notes (Biology, Chemistry, Physics): ALL FREE
 * - Handwritten Notes: Biology ALL FREE; Chemistry & Physics PRO
 * - Mock Tests: ONLY [FREE_MOCK_TEST_ID] ("BIOLOGY_MOCK_01") FREE; all others PRO
 * - OMR Practice: ONLY [FREE_OMR_SET_ID] ("BIOLOGY_OMR_01") FREE; all others PRO
 * - Practice Questions (Banks / PYQ Bank): PRO
 * - Memory Tricks (all subjects): PRO
 * - Offline Science Tutor: ALWAYS FREE
 */
object ContentAccessManager {

    const val FREE_MOCK_TEST_ID = "BIOLOGY_MOCK_01"
    const val FREE_OMR_SET_ID = "BIOLOGY_OMR_01"

    fun tierFor(entitlement: ProEntitlementState?): AccessTier =
        if (entitlement?.isPro == true) AccessTier.PRO else AccessTier.FREE

    fun mockTestId(subject: String, testNumber: Int): String =
        "${subject.trim().uppercase(Locale.US)}_MOCK_${testNumber.toString().padStart(2, '0')}"

    fun omrSetId(subject: String, setNumber: Int): String =
        "${subject.trim().uppercase(Locale.US)}_OMR_${setNumber.toString().padStart(2, '0')}"

    // --- Access checks ---

    fun canAccessNormalNotes(subject: String, tier: AccessTier): Boolean = true

    fun canAccessNormalNotes(subject: String, isPro: Boolean): Boolean = true

    fun canAccessHandwrittenNotes(subject: String, tier: AccessTier): Boolean =
        tier == AccessTier.PRO || subject.trim().equals("BIOLOGY", ignoreCase = true)

    fun canAccessHandwrittenNotes(subject: String, isPro: Boolean): Boolean =
        canAccessHandwrittenNotes(subject, if (isPro) AccessTier.PRO else AccessTier.FREE)

    fun canAccessMockTest(setId: String, tier: AccessTier): Boolean =
        tier == AccessTier.PRO || setId.trim().uppercase(Locale.US) == FREE_MOCK_TEST_ID

    fun canAccessMockTest(setId: String, isPro: Boolean): Boolean =
        canAccessMockTest(setId, if (isPro) AccessTier.PRO else AccessTier.FREE)

    fun canAccessMockTest(subject: String, testNumber: Int, isPro: Boolean): Boolean =
        canAccessMockTest(mockTestId(subject, testNumber), isPro)

    fun canAccessOmrSet(setId: String, tier: AccessTier): Boolean =
        tier == AccessTier.PRO || setId.trim().uppercase(Locale.US) == FREE_OMR_SET_ID

    fun canAccessOmrSet(setId: String, isPro: Boolean): Boolean =
        canAccessOmrSet(setId, if (isPro) AccessTier.PRO else AccessTier.FREE)

    fun canAccessOmrSet(subject: String, setNumber: Int, isPro: Boolean): Boolean =
        canAccessOmrSet(omrSetId(subject, setNumber), isPro)

    fun canAccessPracticeQuestions(tier: AccessTier): Boolean = tier == AccessTier.PRO

    fun canAccessPracticeQuestions(isPro: Boolean): Boolean = isPro

    fun canAccessMemoryTricks(tier: AccessTier): Boolean = tier == AccessTier.PRO

    fun canAccessMemoryTricks(isPro: Boolean): Boolean = isPro

    fun canAccessOfflineTutor(): Boolean = true

    fun canShowAds(entitlement: ProEntitlementState, canRequestAds: Boolean): Boolean =
        entitlement.shouldShowAds(canRequestAds)
}
