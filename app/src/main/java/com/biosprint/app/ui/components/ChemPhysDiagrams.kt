package com.biosprint.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.biosprint.app.ui.theme.BioSprintTokens
import kotlin.math.cos
import kotlin.math.sin

/**
 * Scientifically accurate, bilingual (English / Hindi) vector diagrams
 * embedded directly inside Chemistry & Physics Quick Notes topics.
 */
@Composable
fun InlineChemistryDiagram(topicId: String, isHindi: Boolean) {
    val t = BioSprintTokens.colors
    val chemAccent = if (t.isDark) Color(0xFF38BDF8) else Color(0xFF0284C7)
    val chemBg = if (t.isDark) Color(0x1F38BDF8) else Color(0x1A0284C7)

    when (topicId) {
        "chem_c2_t3" -> {
            val phColors = listOf(
                Color(0xFFDC2626), Color(0xFFEA580C), Color(0xFFF59E0B), Color(0xFFFACC15),
                Color(0xFFA3E635), Color(0xFF4ADE80), Color(0xFF22C55E), Color(0xFF10B981),
                Color(0xFF14B8A6), Color(0xFF06B6D4), Color(0xFF0EA5E9), Color(0xFF3B82F6),
                Color(0xFF6366F1), Color(0xFF8B5CF6), Color(0xFF7E22CE)
            )
            BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp) {
                Column(modifier = Modifier.padding(18.dp)) {
                    BioBadge(
                        text = if (isHindi) "चित्र · pH स्केल (0–14)" else "DIAGRAM · pH Scale (0–14)",
                        containerColor = chemBg,
                        contentColor = chemAccent
                    )
                    Spacer(Modifier.height(10.dp))
                    Canvas(
                        modifier = Modifier.fillMaxWidth().height(38.dp).clip(RoundedCornerShape(10.dp))
                    ) {
                        val w = size.width / phColors.size
                        phColors.forEachIndexed { idx, col ->
                            drawRect(color = col, topLeft = Offset(idx * w, 0f), size = Size(w + 1f, size.height))
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(if (isHindi) "0 · प्रबल अम्ल" else "0 · Strong Acid", style = MaterialTheme.typography.labelSmall, color = t.error)
                        Text(if (isHindi) "7 · उदासीन" else "7 · Neutral", style = MaterialTheme.typography.labelSmall, color = t.accentLink)
                        Text(if (isHindi) "14 · प्रबल क्षारक" else "14 · Strong Base", style = MaterialTheme.typography.labelSmall, color = chemAccent)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        if (isHindi) "दंत-क्षय pH < 5.5 · अम्लीय वर्षा pH < 5.6 · मानव रक्त pH 7.0–7.8"
                        else "Tooth decay pH < 5.5 · Acid rain pH < 5.6 · Human body pH 7.0–7.8",
                        style = MaterialTheme.typography.bodySmall,
                        color = t.textSecondary
                    )
                }
            }
        }

        "chem_c3_t2" -> {
            val metals = listOf(
                ("K, Na" to if (isHindi) "सर्वाधिक क्रियाशील (केरोसिन में संग्रह)" else "Most reactive (stored under kerosene)"),
                ("Ca, Mg, Al" to if (isHindi) "विद्युत अपघटन द्वारा निष्कर्षण" else "Extracted by electrolysis"),
                ("Zn, Fe, Pb" to if (isHindi) "मध्यम क्रियाशील (भर्जन / निस्तापन)" else "Medium reactivity (roast / calcine)"),
                ("[H]" to if (isHindi) "हाइड्रोजन (संदर्भ तत्व)" else "Hydrogen (reference)"),
                ("Cu, Hg, Ag, Au" to if (isHindi) "सबसे कम क्रियाशील (मुक्त/कम ताप)" else "Least reactive (native / heating)")
            )
            BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp) {
                Column(modifier = Modifier.padding(18.dp)) {
                    BioBadge(
                        text = if (isHindi) "चित्र · सक्रियता श्रेणी" else "DIAGRAM · Reactivity Series",
                        containerColor = chemBg,
                        contentColor = chemAccent
                    )
                    Spacer(Modifier.height(10.dp))
                    metals.forEachIndexed { i, (sym, desc) ->
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("${i + 1}. $sym", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = chemAccent)
                            Text(desc, style = MaterialTheme.typography.bodySmall, color = t.textSecondary)
                        }
                        if (i < metals.lastIndex) HorizontalDivider(thickness = 1.dp, color = t.divider)
                    }
                }
            }
        }

        "chem_c4_t2" -> {
            BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp) {
                Column(modifier = Modifier.padding(18.dp)) {
                    BioBadge(
                        text = if (isHindi) "चित्र · हाइड्रोकार्बन बंध" else "DIAGRAM · Hydrocarbon Bonds",
                        containerColor = chemBg,
                        contentColor = chemAccent
                    )
                    Spacer(Modifier.height(10.dp))
                    listOf(
                        Triple(if (isHindi) "एल्केन (संतृप्त)" else "Alkane (Saturated)", "C–C", "CnH2n+2  ·  CH₄"),
                        Triple(if (isHindi) "एल्कीन (असंतृप्त)" else "Alkene (Unsaturated)", "C=C", "CnH2n  ·  C₂H₄"),
                        Triple(if (isHindi) "एल्काइन (असंतृप्त)" else "Alkyne (Unsaturated)", "C≡C", "CnH2n-2  ·  C₂H₂")
                    ).forEachIndexed { i, (label, bond, formula) ->
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(label, style = MaterialTheme.typography.bodyMedium, color = t.textPrimary)
                            Text(bond, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = chemAccent)
                            Text(formula, style = MaterialTheme.typography.labelMedium, color = t.textSecondary)
                        }
                        if (i < 2) HorizontalDivider(thickness = 1.dp, color = t.divider)
                    }
                }
            }
        }

        "chem_c4_t3" -> {
            BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp) {
                Column(modifier = Modifier.padding(18.dp)) {
                    BioBadge(
                        text = if (isHindi) "चित्र · साबुन मिसेल संरचना" else "DIAGRAM · Soap Micelle Structure",
                        containerColor = chemBg,
                        contentColor = chemAccent
                    )
                    Spacer(Modifier.height(12.dp))
                    Box(
                        modifier = Modifier.fillMaxWidth().height(130.dp).clip(RoundedCornerShape(14.dp)).background(t.elevated),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxWidth().height(130.dp)) {
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            // Oil droplet core
                            drawCircle(color = Color(0xFFF59E0B), radius = 26f, center = Offset(cx, cy))
                            // 12 radial soap molecules (tail into oil, hydrophilic ionic head facing water)
                            for (k in 0 until 12) {
                                val ang = (k * 30.0) * Math.PI / 180.0
                                val start = Offset(cx + (26f * cos(ang)).toFloat(), cy + (26f * sin(ang)).toFloat())
                                val end = Offset(cx + (78f * cos(ang)).toFloat(), cy + (78f * sin(ang)).toFloat())
                                drawLine(color = chemAccent, start = start, end = end, strokeWidth = 4f, cap = StrokeCap.Round)
                                drawCircle(color = chemAccent, radius = 7f, center = end)
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        if (isHindi) "पीला केंद्र = तैलीय मैल (जलविरागी पूँछ अंदर) · नीले सिरे = आयनिक सिरा Na⁺/COO⁻ (जलरागी, पानी में बाहर)"
                        else "Amber core = Oil droplet (hydrophobic tails inside) · Blue tips = Ionic heads (hydrophilic, facing water)",
                        style = MaterialTheme.typography.bodySmall,
                        color = t.textSecondary
                    )
                }
            }
        }
    }
}

@Composable
fun InlinePhysicsDiagram(topicId: String, isHindi: Boolean) {
    val t = BioSprintTokens.colors
    val physAccent = if (t.isDark) Color(0xFF818CF8) else Color(0xFF4F46E5)
    val physBg = if (t.isDark) Color(0x1F818CF8) else Color(0x1A4F46E5)

    when (topicId) {
        "phys_c9_t1" -> {
            BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp) {
                Column(modifier = Modifier.padding(18.dp)) {
                    BioBadge(
                        text = if (isHindi) "चित्र · परावर्तन का नियम (∠i = ∠r)" else "DIAGRAM · Law of Reflection (∠i = ∠r)",
                        containerColor = physBg,
                        contentColor = physAccent
                    )
                    Spacer(Modifier.height(10.dp))
                    val lineCol = t.textSecondary
                    Canvas(modifier = Modifier.fillMaxWidth().height(120.dp).clip(RoundedCornerShape(14.dp)).background(t.elevated)) {
                        val cx = size.width / 2f
                        val yBase = size.height - 20f
                        // Mirror surface
                        drawLine(t.textPrimary, Offset(36f, yBase), Offset(size.width - 36f, yBase), strokeWidth = 6f)
                        // Normal
                        drawLine(lineCol, Offset(cx, yBase), Offset(cx, 18f), strokeWidth = 3f)
                        // Incident ray
                        drawLine(Color(0xFFF59E0B), Offset(cx - 120f, 24f), Offset(cx, yBase), strokeWidth = 5f, cap = StrokeCap.Round)
                        // Reflected ray
                        drawLine(physAccent, Offset(cx, yBase), Offset(cx + 120f, 24f), strokeWidth = 5f, cap = StrokeCap.Round)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        if (isHindi) "पीली रेखा = आपतित किरण · मध्य रेखा = अभिलंब · नीली रेखा = परावर्तित किरण (∠i = ∠r)"
                        else "Amber = Incident ray · Centre = Normal · Indigo = Reflected ray (∠i = ∠r)",
                        style = MaterialTheme.typography.bodySmall,
                        color = t.textSecondary
                    )
                }
            }
        }

        "phys_c10_t2" -> {
            BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp) {
                Column(modifier = Modifier.padding(18.dp)) {
                    BioBadge(
                        text = if (isHindi) "चित्र · दृष्टि दोष एवं संशोधन" else "DIAGRAM · Vision Defects & Lenses",
                        containerColor = physBg,
                        contentColor = physAccent
                    )
                    Spacer(Modifier.height(10.dp))
                    listOf(
                        Triple(if (isHindi) "मायोपिया (निकट-दृष्टि)" else "Myopia (Near-sighted)", if (isHindi) "रेटिना से पहले" else "Before retina", if (isHindi) "अवतल लेंस (-)" else "Concave lens (-)"),
                        Triple(if (isHindi) "हाइपरमेट्रोपिया (दूर-दृष्टि)" else "Hypermetropia", if (isHindi) "रेटिना के पीछे" else "Behind retina", if (isHindi) "उत्तल लेंस (+)" else "Convex lens (+)"),
                        Triple(if (isHindi) "जरा-दूरदृष्टिता" else "Presbyopia", if (isHindi) "कमज़ोर पेशियाँ" else "Weakened muscles", if (isHindi) "द्विफोकसी लेंस" else "Bifocal lens")
                    ).forEachIndexed { i, (d, pos, fix) ->
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(d, style = MaterialTheme.typography.labelLarge, color = t.textPrimary, modifier = Modifier.weight(1.2f))
                            Text(pos, style = MaterialTheme.typography.bodySmall, color = t.textSecondary, modifier = Modifier.weight(0.9f))
                            Text(fix, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = physAccent)
                        }
                        if (i < 2) HorizontalDivider(thickness = 1.dp, color = t.divider)
                    }
                }
            }
        }

        "phys_c11_t1" -> {
            BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp) {
                Column(modifier = Modifier.padding(18.dp)) {
                    BioBadge(
                        text = if (isHindi) "चित्र · ओम का नियम V–I ग्राफ" else "DIAGRAM · Ohm's Law V–I Graph",
                        containerColor = physBg,
                        contentColor = physAccent
                    )
                    Spacer(Modifier.height(10.dp))
                    val axisColor = t.textSecondary
                    Box(modifier = Modifier.fillMaxWidth().height(132.dp).clip(RoundedCornerShape(14.dp)).background(t.elevated).padding(14.dp)) {
                        Canvas(modifier = Modifier.fillMaxWidth().height(104.dp)) {
                            drawLine(axisColor, Offset(20f, size.height - 12f), Offset(size.width - 12f, size.height - 12f), strokeWidth = 4f, cap = StrokeCap.Round)
                            drawLine(axisColor, Offset(20f, size.height - 12f), Offset(20f, 8f), strokeWidth = 4f, cap = StrokeCap.Round)
                            drawLine(physAccent, Offset(20f, size.height - 12f), Offset(size.width - 28f, 16f), strokeWidth = 7f, cap = StrokeCap.Round)
                        }
                        Text("V (Volt)", style = MaterialTheme.typography.labelSmall, color = t.textSecondary, modifier = Modifier.align(Alignment.TopStart).padding(start = 26.dp))
                        Text("I (Ampere)", style = MaterialTheme.typography.labelSmall, color = t.textSecondary, modifier = Modifier.align(Alignment.BottomEnd))
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        if (isHindi) "सीधी रेखा दर्शाती है कि स्थिर ताप पर V ∝ I (ढाल = प्रतिरोध R)।"
                        else "Straight line through origin proves V ∝ I at constant temperature (Slope = R).",
                        style = MaterialTheme.typography.bodySmall,
                        color = t.textSecondary
                    )
                }
            }
        }

        "phys_c12_t1" -> {
            BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp) {
                Column(modifier = Modifier.padding(18.dp)) {
                    BioBadge(
                        text = if (isHindi) "चित्र · छड़ चुम्बक क्षेत्र रेखाएँ (N → S)" else "DIAGRAM · Bar Magnet Field Lines (N → S)",
                        containerColor = physBg,
                        contentColor = physAccent
                    )
                    Spacer(Modifier.height(10.dp))
                    Canvas(modifier = Modifier.fillMaxWidth().height(120.dp).clip(RoundedCornerShape(14.dp)).background(t.elevated)) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        // Curved field loops above and below
                        val upperPath = Path().apply {
                            moveTo(cx - 75f, cy - 14f)
                            cubicTo(cx - 75f, 10f, cx + 75f, 10f, cx + 75f, cy - 14f)
                        }
                        val lowerPath = Path().apply {
                            moveTo(cx - 75f, cy + 14f)
                            cubicTo(cx - 75f, size.height - 10f, cx + 75f, size.height - 10f, cx + 75f, cy + 14f)
                        }
                        drawPath(upperPath, color = physAccent, style = Stroke(width = 4f))
                        drawPath(lowerPath, color = physAccent, style = Stroke(width = 4f))
                        // Bar magnet (N left, S right)
                        drawRect(color = Color(0xFFEF4444), topLeft = Offset(cx - 80f, cy - 18f), size = Size(80f, 36f))
                        drawRect(color = Color(0xFF3B82F6), topLeft = Offset(cx, cy - 18f), size = Size(80f, 36f))
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        if (isHindi) "लाल = उत्तर ध्रुव (N) · नीला = दक्षिण ध्रुव (S) · बाहर रेखाएँ N → S और भीतर S → N जाती हैं।"
                        else "Red = North pole (N) · Blue = South pole (S) · Outside: N → S · Inside: S → N (closed loops).",
                        style = MaterialTheme.typography.bodySmall,
                        color = t.textSecondary
                    )
                }
            }
        }
    }
}
