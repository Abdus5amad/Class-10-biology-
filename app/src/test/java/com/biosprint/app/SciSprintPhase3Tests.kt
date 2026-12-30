package com.biosprint.app

import com.biosprint.app.data.model.BoardCurriculum
import com.biosprint.app.ui.screens.tools.VisualLabCalculations
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Phase 3 Deep QA unit tests:
 * - Scientific calculation boundary & safety guards
 * - BoardCurriculum CBSE vs Bihar Board (BSEB) switching
 * - Combined Science mock split math (20 / 40 / 60 questions)
 * - Missing/malformed content graceful fallback rules
 */
class SciSprintPhase3Tests {

    @Test
    fun ohmsLaw_guardsAgainstZeroOrNegativeResistance() {
        val zeroR = VisualLabCalculations.calculateOhms(voltageV = 12.0, resistanceOhm = 0.0)
        assertTrue(zeroR.currentA.isFinite() && zeroR.powerW.isFinite())
        val negR = VisualLabCalculations.calculateOhms(voltageV = 12.0, resistanceOhm = -5.0)
        assertTrue(negR.currentA.isFinite() && negR.currentA > 0.0)
    }

    @Test
    fun phScale_clampsOutOfRangeValuesSafely() {
        val low = VisualLabCalculations.classifyPh(-4.0)
        val high = VisualLabCalculations.classifyPh(99.0)
        assertEquals("Strong Acid", low.classification)
        assertEquals("Strong Base", high.classification)
    }

    @Test
    fun reactivityComparator_handlesUnknownAndIdenticalMetals() {
        assertTrue(VisualLabCalculations.compareReactivity("Xx", "Cu").contains("Select two metals", true))
        assertTrue(VisualLabCalculations.compareReactivity("Fe", "Fe").contains("same reactivity", true))
        assertTrue(VisualLabCalculations.compareReactivity("K", "Au").contains("Potassium", true))
    }

    @Test
    fun boardCurriculum_detectsBiharBoardAndFormatsBilingualSubtitle() {
        assertTrue(BoardCurriculum.isBiharBoard("Bihar Board (BSEB)"))
        assertFalse(BoardCurriculum.isBiharBoard("CBSE (NCERT)"))
        val en = BoardCurriculum.subjectSubtitle("PHYSICS", "CBSE (NCERT)", 4, 16, false)
        val hi = BoardCurriculum.subjectSubtitle("PHYSICS", "Bihar Board (BSEB)", 4, 16, true)
        assertTrue(en.contains("4") && en.contains("16"))
        assertTrue(hi.contains("4") && hi.contains("16"))
    }

    @Test
    fun combinedScienceMockSplit_sumsExactlyToRequestedTotal() {
        for (total in listOf(20, 40, 60)) {
            val bio = total / 3 + (if (total % 3 > 0) 1 else 0)
            val chem = total / 3 + (if (total % 3 > 1) 1 else 0)
            val phys = total / 3
            assertEquals(total, bio + chem + phys)
        }
    }

    @Test
    fun lensFormula_handlesVerySmallInputsWithoutNaN() {
        val res = VisualLabCalculations.calculateConvexLens(objectDistancePositiveCm = 0.0, focalLengthCm = 0.0)
        // Clamped to 1.0 cm each -> u = -1, f = 1 -> image at infinity (null)
        assertEquals(null, res.imageDistanceCm)
    }
}
