package com.biosprint.app.ui.screens.tools

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.biosprint.app.ui.components.BioBadge
import com.biosprint.app.ui.components.BioCard
import com.biosprint.app.ui.components.tactileClickable
import com.biosprint.app.ui.theme.BioSprintStrings
import com.biosprint.app.ui.theme.BioSprintTokens

private data class MemoryTrick(
    val chapter: String,
    val title: String,
    val formula: String,
    val points: List<String>
)

private val memoryTricks = listOf(
    MemoryTrick(
        "Life Processes",
        "Human Heart Blood Flow",
        "Vena Cava → RA → RV → Lungs → LA → LV → Aorta",
        listOf(
            "Right side always carries deoxygenated blood.",
            "Left side always carries oxygenated blood.",
            "Pulmonary artery carries deoxygenated blood; pulmonary vein carries oxygenated blood."
        )
    ),
    MemoryTrick(
        "Life Processes",
        "Aerobic vs Anaerobic Respiration",
        "Oxygen + Mitochondria = 38 ATP (high energy)",
        listOf(
            "Aerobic: Needs O2 → CO2 + H2O + High Energy.",
            "Anaerobic (Yeast): No O2 → Ethanol + CO2 + Low Energy.",
            "Muscle cells (O2 lack): Lactic acid + Low Energy (causes cramps)."
        )
    ),
    MemoryTrick(
        "Control & Coordination",
        "Plant Hormones Shortcut",
        "A-G-C = Growth | ABA = Stop",
        listOf(
            "Auxin: Cell elongation & phototropism (bends shoot toward light).",
            "Gibberellin: Stem elongation & growth.",
            "Cytokinin: Rapid cell division (high in fruits & seeds).",
            "Abscisic Acid (ABA): Growth inhibitor, leaf wilting."
        )
    ),
    MemoryTrick(
        "Control & Coordination",
        "Reflex Arc Sequence",
        "R → S → SP → M → E",
        listOf(
            "Receptor (skin) → Sensory Neuron → Spinal Cord (relay) → Motor Neuron → Effector (muscle)."
        )
    ),
    MemoryTrick(
        "Reproduction",
        "Flower Parts (Outside → Inside)",
        "Sepals → Petals → Stamens → Carpel",
        listOf(
            "Stamen (Male): Anther + Filament.",
            "Carpel (Female): Stigma + Style + Ovary (Ovule → Seed, Ovary → Fruit)."
        )
    ),
    MemoryTrick(
        "Heredity",
        "Mendel's F2 Ratios",
        "Monohybrid = 3:1 (Genotypic 1:2:1) | Dihybrid = 9:3:3:1",
        listOf(
            "TT & Tt are Tall; only tt is Short (recessive).",
            "Mother always gives X; Father decides sex (X = girl, Y = boy)."
        )
    ),
    MemoryTrick(
        "Our Environment",
        "10% Energy Law Rule",
        "Divide by 10 at every trophic step",
        listOf(
            "Example: 10,000 J (Plants) → 1,000 J (Deer) → 100 J (Tiger).",
            "90% of energy is lost as heat/life processes at each level."
        )
    )
)

@Composable
fun MemoryTricksScreen(onBack: () -> Unit) {
    val t = BioSprintTokens.colors
    val s = BioSprintStrings.current
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Column(modifier = Modifier.fillMaxSize().background(t.canvas)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = statusBarTop + 14.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .tactileClickable(onClick = onBack)
                    .clip(CircleShape)
                    .background(t.card)
                    .border(BorderStroke(1.dp, t.border), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = t.textPrimary, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column {
                Text(s.memoryTricksTitle, style = MaterialTheme.typography.headlineMedium, color = t.textPrimary)
                Text("Fast, accurate mnemonics & revision formulas", style = MaterialTheme.typography.bodySmall, color = t.textSecondary)
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = navBarBottom + 36.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(memoryTricks, key = { it.title }) { trick ->
                BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        BioBadge(text = trick.chapter, containerColor = t.accentTint, contentColor = t.accentLink)
                        Spacer(Modifier.height(10.dp))
                        Text(trick.title, style = MaterialTheme.typography.titleLarge, color = t.textPrimary)
                        Spacer(Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(t.elevated, androidx.compose.foundation.shape.RoundedCornerShape(14.dp))
                                .padding(12.dp)
                        ) {
                            Text(
                                text = trick.formula,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = t.accentLink
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        HorizontalDivider(thickness = 1.dp, color = t.divider)
                        Spacer(Modifier.height(10.dp))
                        trick.points.forEach { pt ->
                            Text(
                                text = "• $pt",
                                style = MaterialTheme.typography.bodyMedium,
                                color = t.textPrimary,
                                modifier = Modifier.padding(vertical = 3.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
