package com.biosprint.app.ui.screens.chemistry

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.biosprint.app.ui.components.BioBadge
import com.biosprint.app.ui.components.BioCard
import com.biosprint.app.ui.components.tactileClickable
import com.biosprint.app.ui.theme.BioSprintTokens
import com.biosprint.app.ui.viewmodel.MainViewModel

@Composable
fun ChemistryDefinitionsScreen(viewModel: MainViewModel, onBack: () -> Unit) {
    val t = BioSprintTokens.colors
    val chemAccent = if (t.isDark) Color(0xFF38BDF8) else Color(0xFF0284C7)
    val chemBg = if (t.isDark) Color(0x1F38BDF8) else Color(0x1A0284C7)
    val defs = viewModel.chemistryRepository.definitions
    var query by remember { mutableStateOf("") }
    val filtered = remember(query) {
        if (query.isBlank()) defs
        else defs.filter { it.term.contains(query, ignoreCase = true) || it.hindi.contains(query, ignoreCase = true) || it.definition.contains(query, ignoreCase = true) }
    }
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Column(modifier = Modifier.fillMaxSize().background(t.canvas)) {
        ChemToolHeader("Chemistry Definitions", "${filtered.size} bilingual A–Z terms (English – हिंदी)", statusBarTop, onBack)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = navBarBottom + 36.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                val shape = RoundedCornerShape(999.dp)
                Row(
                    modifier = Modifier.fillMaxWidth().height(48.dp).clip(shape).background(t.card, shape).border(BorderStroke(1.dp, t.border), shape).padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.Search, null, tint = t.textTertiary, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (query.isEmpty()) Text("Search terms (English or हिंदी)...", style = MaterialTheme.typography.bodyMedium, color = t.textTertiary)
                        BasicTextField(value = query, onValueChange = { query = it }, singleLine = true, textStyle = MaterialTheme.typography.bodyMedium.copy(color = t.textPrimary), cursorBrush = SolidColor(chemAccent), modifier = Modifier.fillMaxWidth())
                    }
                    if (query.isNotEmpty()) Icon(Icons.Rounded.Close, null, tint = t.textSecondary, modifier = Modifier.size(18.dp).tactileClickable { query = "" })
                }
            }
            items(filtered, key = { it.term }) { item ->
                BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text("${item.term} – ${item.hindi}", style = MaterialTheme.typography.titleMedium, color = t.textPrimary)
                        Spacer(Modifier.height(6.dp))
                        BioBadge(text = item.chapter, containerColor = chemBg, contentColor = chemAccent)
                        Spacer(Modifier.height(10.dp))
                        Text(item.definition, style = MaterialTheme.typography.bodyMedium, color = t.textPrimary)
                        Spacer(Modifier.height(6.dp))
                        Text("Example: ${item.example}", style = MaterialTheme.typography.bodySmall, color = t.textSecondary)
                    }
                }
            }
        }
    }
}

@Composable
fun ChemistryTricksScreen(viewModel: MainViewModel, onBack: () -> Unit) {
    val t = BioSprintTokens.colors
    val settings by viewModel.settings.collectAsState()
    val isHindi = settings.language.equals("Hindi", ignoreCase = true)
    val chemAccent = if (t.isDark) Color(0xFF38BDF8) else Color(0xFF0284C7)
    val chemBg = if (t.isDark) Color(0x1F38BDF8) else Color(0x1A0284C7)
    val tricks = remember(isHindi) { viewModel.chemistryRepository.getMemoryTricks(isHindi) }
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Column(modifier = Modifier.fillMaxSize().background(t.canvas)) {
        ChemToolHeader(
            if (isHindi) "रसायन विज्ञान मेमोरी ट्रिक्स" else "Chemistry Memory Tricks",
            if (isHindi) "संतुलन नियम और सक्रियता श्रेणी शॉर्टकट" else "Fast balancing rules & reactivity mnemonics",
            statusBarTop,
            onBack
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = navBarBottom + 36.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(tricks, key = { it.title }) { trick ->
                BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        BioBadge(text = trick.chapter, containerColor = chemBg, contentColor = chemAccent)
                        Spacer(Modifier.height(10.dp))
                        Text(trick.title, style = MaterialTheme.typography.titleLarge, color = t.textPrimary)
                        Spacer(Modifier.height(10.dp))
                        Box(modifier = Modifier.fillMaxWidth().background(t.elevated, RoundedCornerShape(14.dp)).padding(12.dp)) {
                            Text(trick.formula, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = chemAccent)
                        }
                        Spacer(Modifier.height(12.dp))
                        HorizontalDivider(thickness = 1.dp, color = t.divider)
                        Spacer(Modifier.height(10.dp))
                        trick.points.forEach { pt ->
                            Text("• $pt", style = MaterialTheme.typography.bodyMedium, color = t.textPrimary, modifier = Modifier.padding(vertical = 3.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ChemistryDiagramsScreen(onBack: () -> Unit) {
    val t = BioSprintTokens.colors
    val chemAccent = if (t.isDark) Color(0xFF38BDF8) else Color(0xFF0284C7)
    val chemBg = if (t.isDark) Color(0x1F38BDF8) else Color(0x1A0284C7)
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val phColors = listOf(
        Color(0xFFDC2626), Color(0xFFEA580C), Color(0xFFF59E0B), Color(0xFFFACC15),
        Color(0xFFA3E635), Color(0xFF4ADE80), Color(0xFF22C55E), Color(0xFF10B981),
        Color(0xFF14B8A6), Color(0xFF06B6D4), Color(0xFF0EA5E9), Color(0xFF3B82F6),
        Color(0xFF6366F1), Color(0xFF8B5CF6), Color(0xFF7E22CE)
    )

    Column(modifier = Modifier.fillMaxSize().background(t.canvas)) {
        ChemToolHeader("Chemistry Visual Lab", "pH scale, reactivity series & hydrocarbon charts", statusBarTop, onBack)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = navBarBottom + 36.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // pH Scale Vector Chart
            item {
                BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        BioBadge(text = "Ch. 2 · pH Scale (0–14)", containerColor = chemBg, contentColor = chemAccent)
                        Spacer(Modifier.height(10.dp))
                        Text("Universal Indicator Colour Spectrum", style = MaterialTheme.typography.titleMedium, color = t.textPrimary)
                        Spacer(Modifier.height(12.dp))
                        Canvas(modifier = Modifier.fillMaxWidth().height(42.dp).clip(RoundedCornerShape(10.dp))) {
                            val w = size.width / phColors.size
                            phColors.forEachIndexed { idx, col ->
                                drawRect(color = col, topLeft = Offset(idx * w, 0f), size = Size(w + 1f, size.height))
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("0 · Strong Acid", style = MaterialTheme.typography.labelSmall, color = t.error)
                            Text("7 · Neutral", style = MaterialTheme.typography.labelSmall, color = t.accentLink)
                            Text("14 · Strong Base", style = MaterialTheme.typography.labelSmall, color = chemAccent)
                        }
                        Spacer(Modifier.height(8.dp))
                        Text("Tooth decay starts below pH 5.5 · Acid rain is below pH 5.6 · Gastric juice ≈ pH 1.2.", style = MaterialTheme.typography.bodySmall, color = t.textSecondary)
                    }
                }
            }

            // Reactivity Series Visual Ladder
            item {
                BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        BioBadge(text = "Ch. 3 · Reactivity Series", containerColor = chemBg, contentColor = chemAccent)
                        Spacer(Modifier.height(10.dp))
                        val metals = listOf(
                            "K — Potassium" to "Most reactive (cold water)",
                            "Na — Sodium" to "Stored under kerosene",
                            "Ca — Calcium" to "Floats on water",
                            "Mg — Magnesium" to "Reacts with hot water",
                            "Al / Zn / Fe" to "Medium reactivity (roast/calcine)",
                            "[H] — Hydrogen" to "Reference element",
                            "Cu / Hg / Ag / Au" to "Least reactive (native/low)"
                        )
                        metals.forEachIndexed { idx, (name, note) ->
                            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${idx + 1}. $name", style = MaterialTheme.typography.labelLarge, color = t.textPrimary)
                                Text(note, style = MaterialTheme.typography.bodySmall, color = t.textSecondary)
                            }
                            if (idx < metals.lastIndex) HorizontalDivider(thickness = 1.dp, color = t.divider)
                        }
                    }
                }
            }

            // Hydrocarbon Structural Matrix
            item {
                BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        BioBadge(text = "Ch. 4 · Hydrocarbons", containerColor = chemBg, contentColor = chemAccent)
                        Spacer(Modifier.height(10.dp))
                        val rows = listOf(
                            Triple("Alkanes", "CnH2n+2", "Single bond (C–C) · Methane CH4"),
                            Triple("Alkenes", "CnH2n", "Double bond (C=C) · Ethene C2H4"),
                            Triple("Alkynes", "CnH2n-2", "Triple bond (C≡C) · Ethyne C2H2")
                        )
                        rows.forEach { (family, formula, detail) ->
                            Column(modifier = Modifier.padding(vertical = 6.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(family, style = MaterialTheme.typography.titleSmall, color = t.textPrimary)
                                    Text(formula, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = chemAccent)
                                }
                                Text(detail, style = MaterialTheme.typography.bodySmall, color = t.textSecondary)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChemToolHeader(title: String, subtitle: String, statusBarTop: androidx.compose.ui.unit.Dp, onBack: () -> Unit) {
    val t = BioSprintTokens.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = statusBarTop + 14.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(40.dp).tactileClickable(onClick = onBack).clip(CircleShape).background(t.card).border(BorderStroke(1.dp, t.border), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = t.textPrimary, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column {
            Text(title, style = MaterialTheme.typography.headlineMedium, color = t.textPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = t.textSecondary)
        }
    }
}
