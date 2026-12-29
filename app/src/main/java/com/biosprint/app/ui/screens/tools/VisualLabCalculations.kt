package com.biosprint.app.ui.screens.tools

import kotlin.math.abs

/**
 * Pure, testable NCERT Class 10 scientific calculations used by SciSprint Visual Lab 2.0.
 */
object VisualLabCalculations {

    // --- Physics: Electricity ---
    data class OhmsResult(val currentA: Double, val powerW: Double, val energyKwhPerHour: Double)

    fun calculateOhms(voltageV: Double, resistanceOhm: Double): OhmsResult {
        val safeR = resistanceOhm.coerceAtLeast(0.1)
        val i = voltageV / safeR
        val p = voltageV * i
        return OhmsResult(currentA = i, powerW = p, energyKwhPerHour = p / 1000.0)
    }

    data class CircuitResult(val eqResistanceOhm: Double, val totalCurrentA: Double, val branch1A: Double, val branch2A: Double)

    fun calculateSeries(voltageV: Double, r1Ohm: Double, r2Ohm: Double): CircuitResult {
        val req = (r1Ohm.coerceAtLeast(0.1) + r2Ohm.coerceAtLeast(0.1))
        val i = voltageV / req
        return CircuitResult(eqResistanceOhm = req, totalCurrentA = i, branch1A = i, branch2A = i)
    }

    fun calculateParallel(voltageV: Double, r1Ohm: Double, r2Ohm: Double): CircuitResult {
        val safeR1 = r1Ohm.coerceAtLeast(0.1)
        val safeR2 = r2Ohm.coerceAtLeast(0.1)
        val req = (safeR1 * safeR2) / (safeR1 + safeR2)
        val i1 = voltageV / safeR1
        val i2 = voltageV / safeR2
        return CircuitResult(eqResistanceOhm = req, totalCurrentA = i1 + i2, branch1A = i1, branch2A = i2)
    }

    // --- Physics: Convex Lens (Cartesian sign convention: object distance u is negative) ---
    data class LensResult(
        val imageDistanceCm: Double?, // null when object is at focal point F (image at infinity)
        val magnification: Double?,
        val nature: String
    )

    fun calculateConvexLens(objectDistancePositiveCm: Double, focalLengthCm: Double): LensResult {
        val u = -abs(objectDistancePositiveCm.coerceAtLeast(1.0))
        val f = abs(focalLengthCm.coerceAtLeast(1.0))
        val denom = (1.0 / f) + (1.0 / u)
        if (abs(denom) < 1e-4) {
            return LensResult(imageDistanceCm = null, magnification = null, nature = "Image at infinity (Real, inverted, highly enlarged)")
        }
        val v = 1.0 / denom
        val m = v / u
        val nature = when {
            v > 0 && abs(m) > 1.05 -> "Real, inverted & magnified"
            v > 0 && abs(m) < 0.95 -> "Real, inverted & diminished"
            v > 0 -> "Real, inverted & same size"
            else -> "Virtual, erect & magnified (same side as object)"
        }
        return LensResult(imageDistanceCm = v, magnification = m, nature = nature)
    }

    // --- Chemistry: pH Scale ---
    data class PhInfo(
        val classification: String,
        val universalIndicatorLabel: String,
        val litmusColor: String,
        val phenolphthalein: String,
        val methylOrange: String,
        val example: String
    )

    fun classifyPh(ph: Double): PhInfo {
        val p = ph.coerceIn(0.0, 14.0)
        return when {
            p < 3.0 -> PhInfo("Strong Acid", "Deep Red / Orange-Red", "Blue → Red", "Colourless", "Red", "Hydrochloric acid (HCl) / Gastric juice")
            p < 6.5 -> PhInfo("Weak Acid", "Orange / Yellow", "Blue → Red", "Colourless", "Red / Orange", "Lemon juice / Vinegar / Curd")
            p <= 7.5 -> PhInfo("Neutral", "Green", "No change", "Colourless", "Orange", "Pure distilled water (pH 7)")
            p <= 11.0 -> PhInfo("Weak Base", "Blue / Turquoise", "Red → Blue", "Pink", "Yellow", "Baking soda / Milk of magnesia")
            else -> PhInfo("Strong Base", "Deep Violet / Purple", "Red → Blue", "Deep Pink", "Yellow", "Sodium hydroxide (NaOH) / Drain cleaner")
        }
    }

    // --- Chemistry: Reactivity Series (higher rank = more reactive) ---
    val reactivityOrder = listOf(
        "K" to "Potassium",
        "Na" to "Sodium",
        "Ca" to "Calcium",
        "Mg" to "Magnesium",
        "Al" to "Aluminium",
        "Zn" to "Zinc",
        "Fe" to "Iron",
        "Pb" to "Lead",
        "H" to "Hydrogen",
        "Cu" to "Copper",
        "Ag" to "Silver",
        "Au" to "Gold"
    )

    fun compareReactivity(metalA: String, metalB: String): String {
        val idxA = reactivityOrder.indexOfFirst { it.first == metalA }
        val idxB = reactivityOrder.indexOfFirst { it.first == metalB }
        if (idxA == -1 || idxB == -1) return "Select two metals from the series."
        if (idxA == idxB) return "$metalA and $metalB have the same reactivity — no displacement reaction."
        val more = reactivityOrder[minOf(idxA, idxB)]
        val less = reactivityOrder[maxOf(idxA, idxB)]
        return "${more.second} (${more.first}) is more reactive than ${less.second} (${less.first}) and can displace ${less.first} from its salt solution."
    }
}
