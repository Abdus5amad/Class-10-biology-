package com.biosprint.app.ui.screens.tools

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.biosprint.app.ui.components.BioBadge
import com.biosprint.app.ui.components.BioCard
import com.biosprint.app.ui.components.tactileClickable
import com.biosprint.app.ui.theme.BioSprintTokens
import com.biosprint.app.ui.theme.TabularNumsFeature
import java.util.Locale

private fun fmt(v: Double, decimals: Int = 2): String = String.format(Locale.US, "%.${decimals}f", v)

// ==========================================
// BIOLOGY: Interactive Plant vs Animal Cell
// ==========================================
@Composable
fun PlantVsAnimalCellLabCard() {
    val t = BioSprintTokens.colors
    var showPlant by remember { mutableStateOf(true) }
    var selectedPart by remember { mutableStateOf("Nucleus") }

    val partInfo = remember(selectedPart, showPlant) {
        when (selectedPart) {
            "Cell Wall" -> "Rigid cellulose outer layer found ONLY in plant cells — provides shape and mechanical strength."
            "Chloroplast" -> "Contains green chlorophyll pigment for photosynthesis — found in plant cells, absent in animal cells."
            "Vacuole" -> if (showPlant) "Single large central vacuole storing water, sap and maintaining turgidity." else "Small, temporary vacuoles in animal cells (much smaller than in plants)."
            "Mitochondria" -> "Powerhouse of the cell — produces ATP energy by cellular respiration in both plant and animal cells."
            else -> "Controls all cell activities and contains hereditary DNA inside chromatin."
        }
    }

    BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Plant vs Animal Cell", style = MaterialTheme.typography.titleMedium, color = t.textPrimary)
                BioBadge(text = "Interactive", containerColor = t.accentTint, contentColor = t.accentLink)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(true to "Plant Cell", false to "Animal Cell").forEach { (isPlant, label) ->
                    val sel = showPlant == isPlant
                    Box(
                        modifier = Modifier.tactileClickable { showPlant = isPlant }
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (sel) t.accent else t.elevated)
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = if (sel) (if (t.isDark) Color.Black else Color.White) else t.textSecondary)
                    }
                }
            }
            Box(
                modifier = Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(16.dp)).background(if (t.isDark) Color(0xFF0E1813) else Color(0xFFF3F8F5)),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(width = 240.dp, height = 130.dp)) {
                    val w = size.width
                    val h = size.height
                    if (showPlant) {
                        drawRoundRect(color = Color(0xFF16A34A), cornerRadius = androidx.compose.ui.geometry.CornerRadius(28f, 28f), style = Stroke(width = 10f))
                        drawRoundRect(color = Color(0xFF86EFAC).copy(alpha = 0.25f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(22f, 22f))
                        // Large central vacuole
                        drawRoundRect(color = Color(0xFF38BDF8).copy(alpha = 0.45f), topLeft = Offset(w * 0.22f, h * 0.24f), size = Size(w * 0.42f, h * 0.54f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(22f, 22f))
                        // Chloroplasts
                        drawOval(color = Color(0xFF22C55E), topLeft = Offset(w * 0.08f, h * 0.16f), size = Size(34f, 18f))
                        drawOval(color = Color(0xFF22C55E), topLeft = Offset(w * 0.72f, h * 0.68f), size = Size(34f, 18f))
                        // Nucleus pushed to side
                        drawCircle(color = Color(0xFF8B5CF6), radius = 20f, center = Offset(w * 0.78f, h * 0.34f))
                    } else {
                        drawOval(color = Color(0xFF38BDF8).copy(alpha = 0.18f))
                        drawOval(color = Color(0xFF0284C7), style = Stroke(width = 6f))
                        // Centered nucleus
                        drawCircle(color = Color(0xFF8B5CF6), radius = 26f, center = Offset(w * 0.50f, h * 0.50f))
                        // Small vacuoles
                        drawCircle(color = Color(0xFF38BDF8).copy(alpha = 0.55f), radius = 10f, center = Offset(w * 0.28f, h * 0.40f))
                        drawCircle(color = Color(0xFF38BDF8).copy(alpha = 0.55f), radius = 8f, center = Offset(w * 0.72f, h * 0.62f))
                        // Mitochondria
                        drawOval(color = Color(0xFFF59E0B), topLeft = Offset(w * 0.24f, h * 0.62f), size = Size(32f, 16f))
                    }
                }
            }
            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val parts = if (showPlant) listOf("Cell Wall", "Chloroplast", "Vacuole", "Nucleus", "Mitochondria") else listOf("Nucleus", "Mitochondria", "Vacuole")
                parts.forEach { part ->
                    val sel = selectedPart == part
                    Box(
                        modifier = Modifier.tactileClickable { selectedPart = part }
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (sel) t.accentTint else t.elevated)
                            .border(BorderStroke(1.dp, if (sel) t.accent else t.border), RoundedCornerShape(999.dp))
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    ) {
                        Text(part, style = MaterialTheme.typography.labelSmall, color = if (sel) t.accentLink else t.textSecondary)
                    }
                }
            }
            Text(partInfo, style = MaterialTheme.typography.bodySmall, color = t.textPrimary)
        }
    }
}

// ==========================================
// CHEMISTRY: Interactive pH Scale (0 - 14)
// ==========================================
@Composable
fun InteractivePhLabCard() {
    val t = BioSprintTokens.colors
    var phValue by remember { mutableFloatStateOf(7f) }
    val info = remember(phValue) { VisualLabCalculations.classifyPh(phValue.toDouble()) }
    val swatchColor = remember(phValue) {
        when {
            phValue < 2f -> Color(0xFFDC2626)
            phValue < 4f -> Color(0xFFEA580C)
            phValue < 6f -> Color(0xFFF59E0B)
            phValue < 6.6f -> Color(0xFFEAB308)
            phValue <= 7.4f -> Color(0xFF16A34A)
            phValue < 9.5f -> Color(0xFF06B6D4)
            phValue < 11.5f -> Color(0xFF2563EB)
            else -> Color(0xFF7C3AED)
        }
    }

    BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Interactive pH Scale (0–14)", style = MaterialTheme.typography.titleMedium, color = t.textPrimary)
                BioBadge(text = "pH ${fmt(phValue.toDouble(), 1)}", containerColor = swatchColor.copy(alpha = 0.2f), contentColor = swatchColor)
            }
            Box(
                modifier = Modifier.fillMaxWidth().height(18.dp).clip(RoundedCornerShape(999.dp)).background(swatchColor.copy(alpha = 0.85f))
            )
            Slider(
                value = phValue,
                onValueChange = { phValue = it },
                valueRange = 0f..14f,
                colors = SliderDefaults.colors(thumbColor = swatchColor, activeTrackColor = swatchColor)
            )
            Text("${info.classification} · Universal Indicator: ${info.universalIndicatorLabel}", style = MaterialTheme.typography.labelLarge, color = t.textPrimary)
            HorizontalDivider(thickness = 1.dp, color = t.divider)
            Text("• Litmus: ${info.litmusColor}\n• Phenolphthalein: ${info.phenolphthalein}\n• Methyl Orange: ${info.methylOrange}\n• Common Example: ${info.example}", style = MaterialTheme.typography.bodySmall, color = t.textSecondary)
            Text("Educational simulation only — do not handle strong acids/bases without supervision.", style = MaterialTheme.typography.labelSmall, color = t.textTertiary)
        }
    }
}

// ==========================================
// CHEMISTRY: Reactivity Series Comparator
// ==========================================
@Composable
fun ReactivitySeriesLabCard() {
    val t = BioSprintTokens.colors
    var metalA by remember { mutableStateOf("Zn") }
    var metalB by remember { mutableStateOf("Cu") }
    val chemAccent = if (t.isDark) Color(0xFF38BDF8) else Color(0xFF0284C7)

    BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Reactivity Series Comparator", style = MaterialTheme.typography.titleMedium, color = t.textPrimary)
            Text("Select Metal A:", style = MaterialTheme.typography.labelSmall, color = t.textSecondary)
            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                VisualLabCalculations.reactivityOrder.forEach { (sym, _) ->
                    val sel = metalA == sym
                    Box(modifier = Modifier.tactileClickable { metalA = sym }.clip(RoundedCornerShape(10.dp)).background(if (sel) chemAccent else t.elevated).padding(horizontal = 10.dp, vertical = 6.dp)) {
                        Text(sym, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = if (sel) Color.White else t.textPrimary)
                    }
                }
            }
            Text("Select Metal B:", style = MaterialTheme.typography.labelSmall, color = t.textSecondary)
            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                VisualLabCalculations.reactivityOrder.forEach { (sym, _) ->
                    val sel = metalB == sym
                    Box(modifier = Modifier.tactileClickable { metalB = sym }.clip(RoundedCornerShape(10.dp)).background(if (sel) t.accent else t.elevated).padding(horizontal = 10.dp, vertical = 6.dp)) {
                        Text(sym, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = if (sel) (if (t.isDark) Color.Black else Color.White) else t.textPrimary)
                    }
                }
            }
            Box(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(t.elevated).padding(12.dp)) {
                Text(VisualLabCalculations.compareReactivity(metalA, metalB), style = MaterialTheme.typography.bodySmall, color = t.textPrimary)
            }
        }
    }
}

// ==========================================
// PHYSICS: Ohm's Law Interactive Circuit
// ==========================================
@Composable
fun OhmsLawInteractiveLabCard() {
    val t = BioSprintTokens.colors
    var voltage by remember { mutableDoubleStateOf(12.0) }
    var resistance by remember { mutableDoubleStateOf(4.0) }
    var playing by remember { mutableStateOf(true) }
    val res = remember(voltage, resistance) { VisualLabCalculations.calculateOhms(voltage, resistance) }
    val physAccent = if (t.isDark) Color(0xFF818CF8) else Color(0xFF4F46E5)

    val phase = if (playing) {
        val transition = rememberInfiniteTransition(label = "ohm_flow")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(durationMillis = (2600 / res.currentA.coerceIn(0.4, 8.0)).toInt(), easing = LinearEasing), RepeatMode.Restart),
            label = "electron_phase"
        ).value
    } else 0f

    BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Ohm's Law Circuit (V = I × R)", style = MaterialTheme.typography.titleMedium, color = t.textPrimary)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(modifier = Modifier.tactileClickable { playing = !playing }.clip(RoundedCornerShape(999.dp)).background(t.accentTint).padding(horizontal = 10.dp, vertical = 4.dp)) {
                        Text(if (playing) "Pause" else "Play", style = MaterialTheme.typography.labelSmall, color = t.accentLink)
                    }
                    Box(modifier = Modifier.tactileClickable { voltage = 12.0; resistance = 4.0; playing = true }.clip(RoundedCornerShape(999.dp)).background(t.elevated).padding(horizontal = 10.dp, vertical = 4.dp)) {
                        Text("Reset", style = MaterialTheme.typography.labelSmall, color = t.textSecondary)
                    }
                }
            }
            // Animated current-flow circuit canvas
            Box(modifier = Modifier.fillMaxWidth().height(92.dp).clip(RoundedCornerShape(14.dp)).background(t.elevated)) {
                Canvas(modifier = Modifier.fillMaxWidth().height(92.dp).padding(16.dp)) {
                    val w = size.width
                    val h = size.height
                    drawRect(color = physAccent.copy(alpha = 0.55f), topLeft = Offset.Zero, size = Size(w, h), style = Stroke(width = 5f))
                    // Moving electron dots along top wire
                    for (i in 0..4) {
                        val frac = ((i / 5f) + phase) % 1f
                        drawCircle(color = Color(0xFF22C55E), radius = 6f, center = Offset(w * frac, 0f))
                        drawCircle(color = Color(0xFF22C55E), radius = 6f, center = Offset(w * (1f - frac), h))
                    }
                    // Resistor box
                    drawRect(color = Color(0xFFF59E0B), topLeft = Offset(w * 0.40f, -10f), size = Size(w * 0.20f, 20f))
                }
            }
            Text("Voltage (V): ${fmt(voltage, 1)} V", style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = TabularNumsFeature), color = t.textPrimary)
            Slider(value = voltage.toFloat(), onValueChange = { voltage = it.toDouble() }, valueRange = 1f..24f, colors = SliderDefaults.colors(thumbColor = physAccent, activeTrackColor = physAccent))
            Text("Resistance (R): ${fmt(resistance, 1)} Ω", style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = TabularNumsFeature), color = t.textPrimary)
            Slider(value = resistance.toFloat(), onValueChange = { resistance = it.toDouble() }, valueRange = 1f..20f, colors = SliderDefaults.colors(thumbColor = Color(0xFFF59E0B), activeTrackColor = Color(0xFFF59E0B)))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                BioBadge(text = "I = ${fmt(res.currentA)} A", containerColor = t.accentTint, contentColor = t.accentLink)
                BioBadge(text = "P = ${fmt(res.powerW)} W", containerColor = t.elevated, contentColor = physAccent)
                BioBadge(text = "${fmt(res.energyKwhPerHour, 3)} kWh/h", containerColor = t.elevated, contentColor = t.textSecondary)
            }
        }
    }
}

// ==========================================
// PHYSICS: Series vs Parallel Circuit Lab
// ==========================================
@Composable
fun SeriesParallelLabCard() {
    val t = BioSprintTokens.colors
    var isSeries by remember { mutableStateOf(true) }
    var r1 by remember { mutableDoubleStateOf(4.0) }
    var r2 by remember { mutableDoubleStateOf(6.0) }
    val v = 12.0
    val res = remember(isSeries, r1, r2) {
        if (isSeries) VisualLabCalculations.calculateSeries(v, r1, r2)
        else VisualLabCalculations.calculateParallel(v, r1, r2)
    }

    BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Series & Parallel Circuits (12 V)", style = MaterialTheme.typography.titleMedium, color = t.textPrimary)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(true to "Series", false to "Parallel").forEach { (ser, lbl) ->
                    val sel = isSeries == ser
                    Box(modifier = Modifier.tactileClickable { isSeries = ser }.clip(RoundedCornerShape(999.dp)).background(if (sel) t.accent else t.elevated).padding(horizontal = 14.dp, vertical = 6.dp)) {
                        Text(lbl, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = if (sel) (if (t.isDark) Color.Black else Color.White) else t.textSecondary)
                    }
                }
            }
            Text("R₁ = ${fmt(r1, 0)} Ω · R₂ = ${fmt(r2, 0)} Ω", style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = TabularNumsFeature), color = t.textSecondary)
            Slider(value = r1.toFloat(), onValueChange = { r1 = it.toDouble() }, valueRange = 1f..20f)
            Slider(value = r2.toFloat(), onValueChange = { r2 = it.toDouble() }, valueRange = 1f..20f)
            Text(
                "Req = ${fmt(res.eqResistanceOhm)} Ω   |   I total = ${fmt(res.totalCurrentA)} A\nI₁ = ${fmt(res.branch1A)} A   |   I₂ = ${fmt(res.branch2A)} A",
                style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = TabularNumsFeature),
                color = t.textPrimary
            )
        }
    }
}

// ==========================================
// PHYSICS: Convex Lens Ray Diagram Simulator
// ==========================================
@Composable
fun ConvexLensLabCard() {
    val t = BioSprintTokens.colors
    var objDist by remember { mutableDoubleStateOf(20.0) }
    var focalLen by remember { mutableDoubleStateOf(10.0) }
    val res = remember(objDist, focalLen) { VisualLabCalculations.calculateConvexLens(objDist, focalLen) }
    val physAccent = if (t.isDark) Color(0xFF818CF8) else Color(0xFF4F46E5)

    BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Convex Lens Simulator (1/v - 1/u = 1/f)", style = MaterialTheme.typography.titleMedium, color = t.textPrimary)
            Box(modifier = Modifier.fillMaxWidth().height(120.dp).clip(RoundedCornerShape(14.dp)).background(t.elevated)) {
                Canvas(modifier = Modifier.fillMaxWidth().height(120.dp).padding(12.dp)) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    // Principal axis
                    drawLine(color = Color.Gray, start = Offset(0f, cy), end = Offset(size.width, cy), strokeWidth = 2f)
                    // Convex lens vertical line
                    drawLine(color = physAccent, start = Offset(cx, 6f), end = Offset(cx, size.height - 6f), strokeWidth = 6f, cap = StrokeCap.Round)
                    val pxPerCm = (size.width / 2f) / 40f
                    val ox = (cx - (objDist * pxPerCm).toFloat()).coerceIn(8f, cx - 10f)
                    // Object arrow
                    drawLine(color = Color(0xFF22C55E), start = Offset(ox, cy), end = Offset(ox, cy - 34f), strokeWidth = 5f, cap = StrokeCap.Round)
                    // Parallel ray to lens then through F'
                    drawLine(color = Color(0xFFF59E0B), start = Offset(ox, cy - 34f), end = Offset(cx, cy - 34f), strokeWidth = 2.5f)
                    val fx = (cx + (focalLen * pxPerCm).toFloat()).coerceAtMost(size.width - 6f)
                    drawLine(color = Color(0xFFF59E0B), start = Offset(cx, cy - 34f), end = Offset(fx, cy), strokeWidth = 2.5f)
                    // Image arrow if finite
                    res.imageDistanceCm?.let { v ->
                        val ix = (cx + (v * pxPerCm).toFloat()).coerceIn(8f, size.width - 8f)
                        val ih = (34f * (res.magnification ?: 1.0).toFloat()).coerceIn(-46f, 46f)
                        drawLine(color = Color(0xFF38BDF8), start = Offset(ix, cy), end = Offset(ix, cy - ih), strokeWidth = 5f, cap = StrokeCap.Round)
                    }
                }
            }
            Text("Object u = -${fmt(objDist, 0)} cm   |   Focal length f = +${fmt(focalLen, 0)} cm", style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = TabularNumsFeature), color = t.textSecondary)
            Slider(value = objDist.toFloat(), onValueChange = { objDist = it.toDouble() }, valueRange = 5f..35f)
            Text(
                if (res.imageDistanceCm == null) "v = ∞  ·  ${res.nature}"
                else "v = ${fmt(res.imageDistanceCm, 1)} cm   |   m = ${fmt(res.magnification ?: 0.0, 2)}   ·   ${res.nature}",
                style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = TabularNumsFeature),
                color = t.textPrimary
            )
        }
    }
}
