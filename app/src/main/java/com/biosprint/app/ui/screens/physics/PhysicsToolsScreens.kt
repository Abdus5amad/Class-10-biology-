package com.biosprint.app.ui.screens.physics

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.biosprint.app.ui.components.BioBadge
import com.biosprint.app.ui.components.BioCard
import com.biosprint.app.ui.components.tactileClickable
import com.biosprint.app.ui.theme.BioSprintTokens
import com.biosprint.app.ui.theme.TabularNumsFeature
import com.biosprint.app.ui.viewmodel.MainViewModel

@Composable
fun PhysicsFormulasScreen(viewModel: MainViewModel, onBack: () -> Unit) {
    val t = BioSprintTokens.colors
    val settings by viewModel.settings.collectAsState()
    val isHindi = settings.language.equals("Hindi", ignoreCase = true)
    val physAccent = if (t.isDark) Color(0xFF818CF8) else Color(0xFF4F46E5)
    val physBg = if (t.isDark) Color(0x1F818CF8) else Color(0x1A4F46E5)
    val formulas = remember(isHindi) { viewModel.physicsRepository.getFormulas(isHindi) }
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Column(modifier = Modifier.fillMaxSize().background(t.canvas)) {
        PhysToolHeader(
            if (isHindi) "सूत्र बैंक (Formula Bank)" else "Formula Bank",
            if (isHindi) "${formulas.size} अध्याय-वार NCERT भौतिक विज्ञान सूत्र" else "${formulas.size} chapter-wise NCERT Physics formulas",
            statusBarTop,
            onBack
        )
        LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = navBarBottom + 36.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            items(formulas, key = { it.name }) { f ->
                BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        BioBadge(text = f.chapter, containerColor = physBg, contentColor = physAccent)
                        Spacer(Modifier.height(8.dp))
                        Text(f.name, style = MaterialTheme.typography.titleMedium, color = t.textPrimary)
                        Spacer(Modifier.height(8.dp))
                        Box(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(t.elevated).padding(12.dp)) {
                            Text(f.expr, style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = TabularNumsFeature), fontWeight = FontWeight.Bold, color = physAccent)
                        }
                        Spacer(Modifier.height(10.dp))
                        Text("Symbols: ${f.symbols}", style = MaterialTheme.typography.bodySmall, color = t.textSecondary)
                        Text("SI Unit: ${f.unit}", style = MaterialTheme.typography.bodySmall, color = t.textSecondary)
                        Text("Use: ${f.use}", style = MaterialTheme.typography.bodySmall, color = t.textSecondary)
                        Spacer(Modifier.height(6.dp))
                        Text("Example: ${f.example}", style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = TabularNumsFeature), color = t.accentLink)
                    }
                }
            }
        }
    }
}

@Composable
fun PhysicsNumericalsScreen(viewModel: MainViewModel, onBack: () -> Unit) {
    val t = BioSprintTokens.colors
    val settings by viewModel.settings.collectAsState()
    val isHindi = settings.language.equals("Hindi", ignoreCase = true)
    val physAccent = if (t.isDark) Color(0xFF818CF8) else Color(0xFF4F46E5)
    val physBg = if (t.isDark) Color(0x1F818CF8) else Color(0x1A4F46E5)
    val list = remember(isHindi) { viewModel.physicsRepository.getNumericals(isHindi) }
    val showHint = remember { mutableStateMapOf<String, Boolean>() }
    val showSol = remember { mutableStateMapOf<String, Boolean>() }
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Column(modifier = Modifier.fillMaxSize().background(t.canvas)) {
        PhysToolHeader(
            if (isHindi) "संख्यात्मक प्रश्न हल" else "Numerical Solver",
            if (isHindi) "पहले स्वयं हल करें, फिर चरण देखें" else "Solve independently first, then check steps",
            statusBarTop,
            onBack
        )
        LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = navBarBottom + 36.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            items(list, key = { it.id }) { n ->
                val hintOpen = showHint[n.id] == true
                val solOpen = showSol[n.id] == true
                BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            BioBadge(text = n.level, containerColor = physBg, contentColor = physAccent)
                            BioBadge(text = n.chapter, containerColor = t.elevated, contentColor = t.textSecondary)
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(n.prompt, style = MaterialTheme.typography.titleSmall, color = t.textPrimary)
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(modifier = Modifier.height(36.dp).tactileClickable { showHint[n.id] = !hintOpen }.clip(RoundedCornerShape(999.dp)).background(t.chapterAmberBg).padding(horizontal = 14.dp), contentAlignment = Alignment.Center) {
                                Text(if (hintOpen) "Hide Hint" else "Hint", style = MaterialTheme.typography.labelMedium, color = t.chapterAmber)
                            }
                            Box(modifier = Modifier.height(36.dp).tactileClickable { showSol[n.id] = !solOpen }.clip(RoundedCornerShape(999.dp)).background(physAccent).padding(horizontal = 14.dp), contentAlignment = Alignment.Center) {
                                Text(if (solOpen) "Hide Solution" else "Show Step-by-Step", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = if (t.isDark) Color.Black else Color.White)
                            }
                        }
                        AnimatedVisibility(visible = hintOpen) {
                            Text("Hint: ${n.hint}", style = MaterialTheme.typography.bodySmall, color = t.chapterAmber, modifier = Modifier.padding(top = 10.dp))
                        }
                        AnimatedVisibility(visible = solOpen) {
                            Box(modifier = Modifier.fillMaxWidth().padding(top = 12.dp).clip(RoundedCornerShape(16.dp)).background(t.elevated).padding(14.dp)) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("Given: ${n.given}", style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = TabularNumsFeature), color = t.textPrimary)
                                    Text("Formula: ${n.formula}", style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = TabularNumsFeature), fontWeight = FontWeight.SemiBold, color = physAccent)
                                    Text("Calculation: ${n.steps}", style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = TabularNumsFeature), color = t.textPrimary)
                                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), thickness = 1.dp, color = t.divider)
                                    Text("Final Answer: ${n.answer}", style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = TabularNumsFeature), fontWeight = FontWeight.Bold, color = t.accentLink)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PhysicsDefinitionsScreen(viewModel: MainViewModel, onBack: () -> Unit) {
    val t = BioSprintTokens.colors
    val physAccent = if (t.isDark) Color(0xFF818CF8) else Color(0xFF4F46E5)
    val physBg = if (t.isDark) Color(0x1F818CF8) else Color(0x1A4F46E5)
    val defs = viewModel.physicsRepository.definitions
    var query by remember { mutableStateOf("") }
    val filtered = remember(query) {
        if (query.isBlank()) defs
        else defs.filter { it.term.contains(query, ignoreCase = true) || it.hindi.contains(query, ignoreCase = true) }
    }
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Column(modifier = Modifier.fillMaxSize().background(t.canvas)) {
        PhysToolHeader("Physics Definitions", "${filtered.size} bilingual A–Z terms (English – हिंदी)", statusBarTop, onBack)
        LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = navBarBottom + 36.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                val shape = RoundedCornerShape(999.dp)
                Row(modifier = Modifier.fillMaxWidth().height(48.dp).clip(shape).background(t.card, shape).border(BorderStroke(1.dp, t.border), shape).padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Search, null, tint = t.textTertiary, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (query.isEmpty()) Text("Search terms (English or हिंदी)...", style = MaterialTheme.typography.bodyMedium, color = t.textTertiary)
                        BasicTextField(value = query, onValueChange = { query = it }, singleLine = true, textStyle = MaterialTheme.typography.bodyMedium.copy(color = t.textPrimary), cursorBrush = SolidColor(physAccent), modifier = Modifier.fillMaxWidth())
                    }
                    if (query.isNotEmpty()) Icon(Icons.Rounded.Close, null, tint = t.textSecondary, modifier = Modifier.size(18.dp).tactileClickable { query = "" })
                }
            }
            items(filtered, key = { it.term }) { item ->
                BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text("${item.term} – ${item.hindi}", style = MaterialTheme.typography.titleMedium, color = t.textPrimary)
                        Spacer(Modifier.height(6.dp))
                        BioBadge(text = item.chapter, containerColor = physBg, contentColor = physAccent)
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
fun PhysicsTricksScreen(viewModel: MainViewModel, onBack: () -> Unit) {
    val t = BioSprintTokens.colors
    val settings by viewModel.settings.collectAsState()
    val isHindi = settings.language.equals("Hindi", ignoreCase = true)
    val physAccent = if (t.isDark) Color(0xFF818CF8) else Color(0xFF4F46E5)
    val physBg = if (t.isDark) Color(0x1F818CF8) else Color(0x1A4F46E5)
    val tricks = remember(isHindi) { viewModel.physicsRepository.getMemoryTricks(isHindi) }
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Column(modifier = Modifier.fillMaxSize().background(t.canvas)) {
        PhysToolHeader(
            if (isHindi) "भौतिक विज्ञान मेमोरी ट्रिक्स" else "Physics Memory Tricks",
            if (isHindi) "चिह्न परिपाटी, फ्लेमिंग नियम व सूत्र शॉर्टकट" else "Sign conventions, Fleming rules & formula shortcuts",
            statusBarTop,
            onBack
        )
        LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = navBarBottom + 36.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            items(tricks, key = { it.title }) { tr ->
                BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        BioBadge(text = tr.chapter, containerColor = physBg, contentColor = physAccent)
                        Spacer(Modifier.height(10.dp))
                        Text(tr.title, style = MaterialTheme.typography.titleLarge, color = t.textPrimary)
                        Spacer(Modifier.height(10.dp))
                        Box(modifier = Modifier.fillMaxWidth().background(t.elevated, RoundedCornerShape(14.dp)).padding(12.dp)) {
                            Text(tr.formula, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = physAccent)
                        }
                        Spacer(Modifier.height(12.dp))
                        tr.points.forEach { pt ->
                            Text("• $pt", style = MaterialTheme.typography.bodyMedium, color = t.textPrimary, modifier = Modifier.padding(vertical = 3.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PhysicsDiagramsScreen(onBack: () -> Unit) {
    val t = BioSprintTokens.colors
    val physAccent = if (t.isDark) Color(0xFF818CF8) else Color(0xFF4F46E5)
    val physBg = if (t.isDark) Color(0x1F818CF8) else Color(0x1A4F46E5)
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Column(modifier = Modifier.fillMaxSize().background(t.canvas)) {
        PhysToolHeader("Physics Visual Lab", "Ohm's Law graph, ray rules & circuits", statusBarTop, onBack)
        LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = navBarBottom + 36.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            item {
                BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        BioBadge(text = "Ch. 11 · Ohm's Law V–I Graph", containerColor = physBg, contentColor = physAccent)
                        Spacer(Modifier.height(10.dp))
                        Text("Linear Relationship (Slope = Resistance R)", style = MaterialTheme.typography.titleMedium, color = t.textPrimary)
                        Spacer(Modifier.height(12.dp))
                        val axisColor = t.textSecondary
                        Box(modifier = Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(14.dp)).background(t.elevated).padding(16.dp)) {
                            Canvas(modifier = Modifier.fillMaxWidth().height(118.dp)) {
                                // Axes
                                drawLine(axisColor, Offset(20f, size.height - 14f), Offset(size.width - 12f, size.height - 14f), strokeWidth = 4f, cap = StrokeCap.Round)
                                drawLine(axisColor, Offset(20f, size.height - 14f), Offset(20f, 10f), strokeWidth = 4f, cap = StrokeCap.Round)
                                // V = IR linear line
                                drawLine(physAccent, Offset(20f, size.height - 14f), Offset(size.width - 28f, 18f), strokeWidth = 7f, cap = StrokeCap.Round)
                            }
                            Text("V (Volt)", style = MaterialTheme.typography.labelSmall, color = t.textSecondary, modifier = Modifier.align(Alignment.TopStart).padding(start = 26.dp))
                            Text("I (Ampere)", style = MaterialTheme.typography.labelSmall, color = t.textSecondary, modifier = Modifier.align(Alignment.BottomEnd))
                        }
                        Spacer(Modifier.height(8.dp))
                        Text("At constant temperature, current I is directly proportional to potential difference V. Straight line through origin proves ohmic behaviour.", style = MaterialTheme.typography.bodySmall, color = t.textSecondary)
                    }
                }
            }
            item {
                BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        BioBadge(text = "Ch. 10 · Vision Defects Quick Reference", containerColor = physBg, contentColor = physAccent)
                        Spacer(Modifier.height(10.dp))
                        listOf(
                            "Myopia" to "Image before retina → Concave lens (-)",
                            "Hypermetropia" to "Image behind retina → Convex lens (+)",
                            "Presbyopia" to "Weakened ciliary muscles → Bifocal lens"
                        ).forEachIndexed { i, (d, fix) ->
                            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(d, style = MaterialTheme.typography.titleSmall, color = t.textPrimary)
                                Text(fix, style = MaterialTheme.typography.bodySmall, color = t.textSecondary)
                            }
                            if (i < 2) HorizontalDivider(thickness = 1.dp, color = t.divider)
                        }
                    }
                }
            }
            item {
                BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        BioBadge(text = "Ch. 9 · Mirror & Lens Image Rules", containerColor = physBg, contentColor = physAccent)
                        Spacer(Modifier.height(10.dp))
                        listOf(
                            "Object at ∞" to "Image at Focus (F), highly diminished",
                            "Object beyond 2F" to "Between F and 2F, diminished, inverted",
                            "Object at 2F" to "At 2F, same size, real & inverted",
                            "Object between F & 2F" to "Beyond 2F, magnified, real & inverted",
                            "Object between P/O & F" to "Virtual, erect & magnified"
                        ).forEach { (pos, img) ->
                            Text("• $pos → $img", style = MaterialTheme.typography.bodySmall, color = t.textPrimary, modifier = Modifier.padding(vertical = 3.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PhysToolHeader(title: String, subtitle: String, statusBarTop: Dp, onBack: () -> Unit) {
    val t = BioSprintTokens.colors
    Row(modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = statusBarTop + 14.dp, bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(40.dp).tactileClickable(onClick = onBack).clip(CircleShape).background(t.card).border(BorderStroke(1.dp, t.border), CircleShape), contentAlignment = Alignment.Center) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = t.textPrimary, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column {
            Text(title, style = MaterialTheme.typography.headlineMedium, color = t.textPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = t.textSecondary)
        }
    }
}
