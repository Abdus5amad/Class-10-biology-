package com.biosprint.app

import com.biosprint.app.ui.screens.tools.VisualLabCalculations
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VisualLabCalculationsTest {

    @Test
    fun ohmsLaw_computesCurrentPowerAndEnergyAccurately() {
        val res = VisualLabCalculations.calculateOhms(voltageV = 12.0, resistanceOhm = 4.0)
        assertEquals(3.0, res.currentA, 1e-4)
        assertEquals(36.0, res.powerW, 1e-4)
        assertEquals(0.036, res.energyKwhPerHour, 1e-6)
    }

    @Test
    fun seriesAndParallelCircuits_matchNcertFormulas() {
        val series = VisualLabCalculations.calculateSeries(voltageV = 12.0, r1Ohm = 4.0, r2Ohm = 2.0)
        assertEquals(6.0, series.eqResistanceOhm, 1e-4)
        assertEquals(2.0, series.totalCurrentA, 1e-4)

        val parallel = VisualLabCalculations.calculateParallel(voltageV = 12.0, r1Ohm = 6.0, r2Ohm = 6.0)
        assertEquals(3.0, parallel.eqResistanceOhm, 1e-4)
        assertEquals(4.0, parallel.totalCurrentA, 1e-4)
        assertEquals(2.0, parallel.branch1A, 1e-4)
        assertEquals(2.0, parallel.branch2A, 1e-4)
    }

    @Test
    fun convexLens_handlesAtFAnd2F() {
        val atF = VisualLabCalculations.calculateConvexLens(objectDistancePositiveCm = 10.0, focalLengthCm = 10.0)
        assertNull(atF.imageDistanceCm)

        val at2F = VisualLabCalculations.calculateConvexLens(objectDistancePositiveCm = 20.0, focalLengthCm = 10.0)
        assertEquals(20.0, at2F.imageDistanceCm ?: 0.0, 1e-3)
        assertEquals(-1.0, at2F.magnification ?: 0.0, 1e-3)
        assertTrue(at2F.nature.contains("same size", ignoreCase = true))
    }

    @Test
    fun phScaleAndReactivity_classifyCorrectly() {
        assertEquals("Strong Acid", VisualLabCalculations.classifyPh(1.5).classification)
        assertEquals("Neutral", VisualLabCalculations.classifyPh(7.0).classification)
        assertEquals("Strong Base", VisualLabCalculations.classifyPh(13.0).classification)
        assertTrue(VisualLabCalculations.compareReactivity("Zn", "Cu").contains("more reactive", ignoreCase = true))
    }
}
