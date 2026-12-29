package com.biosprint.app.ui.screens.tools

import android.content.Context
import android.content.Intent
import android.widget.Toast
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Close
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.biosprint.app.ui.components.BioBadge
import com.biosprint.app.ui.components.BioCard
import com.biosprint.app.ui.components.tactileClickable
import com.biosprint.app.ui.theme.BioSprintTokens
import com.biosprint.app.ui.theme.TabularNumsFeature
import com.biosprint.app.ui.viewmodel.MainViewModel

private data class FormulaBankItem(
    val id: String,
    val subject: String,
    val chapter: String,
    val title: String,
    val expression: String,
    val details: String
)

@Composable
fun FormulaAndQuestionsBankScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val t = BioSprintTokens.colors
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val prefs = remember { context.getSharedPreferences("scisprint_formula_prefs", Context.MODE_PRIVATE) }
    val settings by viewModel.settings.collectAsState()
    val isHindi = settings.language.contains("हिंदी") || settings.language.equals("Hindi", ignoreCase = true)

    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    var selectedSubject by remember { mutableStateOf("PHYSICS") }
    var mode by remember { mutableStateOf("FORMULAS") } // FORMULAS | QUESTIONS
    var searchQuery by remember { mutableStateOf("") }

    val formulas = remember(selectedSubject, isHindi) {
        when (selectedSubject) {
            "PHYSICS" -> viewModel.physicsRepository.getFormulas(isHindi).mapIndexed { i, f ->
                FormulaBankItem("phys_f_$i", "PHYSICS", f.chapter, f.name, f.expr, "${f.symbols} · Unit: ${f.unit}\nExample: ${f.example}")
            }
            "CHEMISTRY" -> listOf(
                FormulaBankItem("chem_f_1", "CHEMISTRY", "Chemical Reactions", "Combination Reaction", "2Mg + O₂ → 2MgO", "Two or more reactants combine to form a single product."),
                FormulaBankItem("chem_f_2", "CHEMISTRY", "Chemical Reactions", "Decomposition of CaCO₃", "CaCO₃(s) → CaO(s) + CO₂(g)", "Thermal decomposition on heating (quicklime + carbon dioxide)."),
                FormulaBankItem("chem_f_3", "CHEMISTRY", "Acids, Bases & Salts", "Neutralisation Reaction", "HCl + NaOH → NaCl + H₂O", "Acid + Base → Salt + Water (exothermic)."),
                FormulaBankItem("chem_f_4", "CHEMISTRY", "Acids, Bases & Salts", "Important Salts", "NaHCO₃ · Na₂CO₃·10H₂O · CaOCl₂ · CaSO₄·½H₂O", "Baking soda · Washing soda · Bleaching powder · Plaster of Paris."),
                FormulaBankItem("chem_f_5", "CHEMISTRY", "Metals & Non-Metals", "Displacement Reaction", "Fe + CuSO₄ → FeSO₄ + Cu", "More reactive iron displaces copper (blue solution turns green)."),
                FormulaBankItem("chem_f_6", "CHEMISTRY", "Carbon & Compounds", "Combustion of Ethanol", "C₂H₅OH + 3O₂ → 2CO₂ + 3H₂O + Heat", "Clean blue flame in excess oxygen; incomplete gives soot.")
            )
            else -> listOf(
                FormulaBankItem("bio_f_1", "BIOLOGY", "Life Processes", "Photosynthesis Equation", "6CO₂ + 6H₂O —(Sunlight, Chlorophyll)→ C₆H₁₂O₆ + 6O₂", "Converts light energy into chemical energy (glucose) inside chloroplasts."),
                FormulaBankItem("bio_f_2", "BIOLOGY", "Life Processes", "Aerobic Respiration", "Glucose → Pyruvate → 6CO₂ + 6H₂O + Energy (ATP)", "Complete breakdown of glucose in mitochondria using oxygen."),
                FormulaBankItem("bio_f_3", "BIOLOGY", "Life Processes", "Anaerobic (Yeast)", "Glucose → Pyruvate → 2C₂H₅OH + 2CO₂ + Energy", "Incomplete breakdown producing ethanol + carbon dioxide."),
                FormulaBankItem("bio_f_4", "BIOLOGY", "Life Processes", "Anaerobic (Muscle Cells)", "Glucose → Pyruvate → Lactic acid + Energy", "Occurs during vigorous exercise; excess lactic acid causes cramps."),
                FormulaBankItem("bio_f_5", "BIOLOGY", "Control & Coordination", "Reflex Arc Pathway", "Stimulus → Receptor → Sensory Neuron → Spinal Cord → Motor Neuron → Effector", "Fast, automatic protective response bypassing conscious brain delay.")
            )
        }
    }

    val questions = remember(selectedSubject, isHindi) {
        when (selectedSubject) {
            "CHEMISTRY" -> viewModel.chemistryRepository.getAllMcqs(isHindi).take(40)
            "PHYSICS" -> viewModel.physicsRepository.getAllMcqs(isHindi).take(40)
            else -> viewModel.getAllQuestionsLocalized(isHindi).filter { it.options.isNotEmpty() }.take(40)
        }
    }

    val tabAccent = when (selectedSubject) {
        "CHEMISTRY" -> if (t.isDark) Color(0xFF38BDF8) else Color(0xFF0284C7)
        "PHYSICS" -> if (t.isDark) Color(0xFF818CF8) else Color(0xFF4F46E5)
        else -> t.accent
    }

    Column(modifier = Modifier.fillMaxSize().background(t.canvas)) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = statusBarTop + 14.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(40.dp).tactileClickable(onClick = onBack).clip(CircleShape).background(t.card).border(BorderStroke(1.dp, t.border), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = t.textPrimary, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(if (isHindi) "सूत्र व महत्वपूर्ण प्रश्न" else "Formula & Q Bank", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = t.textPrimary)
                Text("NCERT Class 10 · Copy, bookmark & revise", style = MaterialTheme.typography.bodySmall, color = t.textSecondary)
            }
        }

        // Subject Tabs
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("BIOLOGY" to "Biology", "CHEMISTRY" to "Chemistry", "PHYSICS" to "Physics").forEach { (id, lbl) ->
                val sel = selectedSubject == id
                val color = when (id) {
                    "CHEMISTRY" -> if (t.isDark) Color(0xFF38BDF8) else Color(0xFF0284C7)
                    "PHYSICS" -> if (t.isDark) Color(0xFF818CF8) else Color(0xFF4F46E5)
                    else -> t.accent
                }
                Box(
                    modifier = Modifier.weight(1f).tactileClickable { selectedSubject = id }
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (sel) color else t.card)
                        .border(BorderStroke(1.dp, if (sel) color else t.border), RoundedCornerShape(999.dp))
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(lbl, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = if (sel) (if (t.isDark && id == "BIOLOGY") Color.Black else Color.White) else t.textSecondary)
                }
            }
        }

        // Mode Toggle: Formulas vs Important Questions
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("FORMULAS" to "Formulas & Equations", "QUESTIONS" to "Important Questions").forEach { (id, lbl) ->
                val sel = mode == id
                Box(
                    modifier = Modifier.weight(1f).tactileClickable { mode = id }
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (sel) t.accentTint else t.elevated)
                        .border(BorderStroke(1.dp, if (sel) t.accent else t.border), RoundedCornerShape(12.dp))
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(lbl, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = if (sel) t.accentLink else t.textSecondary)
                }
            }
        }

        // Search
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp).height(42.dp)
                .clip(RoundedCornerShape(14.dp)).background(t.card).border(BorderStroke(1.dp, t.border), RoundedCornerShape(14.dp)).padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Outlined.Search, null, tint = t.textTertiary, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (searchQuery.isEmpty()) Text("Search formulas, topics or questions...", style = MaterialTheme.typography.bodySmall, color = t.textTertiary)
                BasicTextField(value = searchQuery, onValueChange = { searchQuery = it }, singleLine = true, textStyle = MaterialTheme.typography.bodySmall.copy(color = t.textPrimary), cursorBrush = SolidColor(tabAccent), modifier = Modifier.fillMaxWidth())
            }
            if (searchQuery.isNotEmpty()) Icon(Icons.Rounded.Close, "Clear", tint = t.textSecondary, modifier = Modifier.size(16.dp).tactileClickable { searchQuery = "" })
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = navBarBottom + 36.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (mode == "FORMULAS") {
                val filtered = formulas.filter {
                    searchQuery.isBlank() || it.title.contains(searchQuery, true) || it.expression.contains(searchQuery, true) || it.chapter.contains(searchQuery, true)
                }
                items(filtered, key = { it.id }) { item ->
                    var saved by remember(item.id) { mutableStateOf(prefs.getBoolean("bm_${item.id}", false)) }
                    BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                BioBadge(text = item.chapter, containerColor = t.elevated, contentColor = tabAccent)
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Icon(
                                        Icons.Outlined.ContentCopy, "Copy formula", tint = t.textTertiary,
                                        modifier = Modifier.size(18.dp).tactileClickable {
                                            clipboard.setText(AnnotatedString("${item.title}: ${item.expression}"))
                                            Toast.makeText(context, "Formula copied!", Toast.LENGTH_SHORT).show()
                                        }
                                    )
                                    Icon(
                                        if (saved) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                                        "Bookmark",
                                        tint = if (saved) t.accent else t.textTertiary,
                                        modifier = Modifier.size(19.dp).tactileClickable {
                                            saved = !saved
                                            prefs.edit().putBoolean("bm_${item.id}", saved).apply()
                                        }
                                    )
                                }
                            }
                            Text(item.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = t.textPrimary)
                            Box(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(t.elevated).padding(12.dp)) {
                                Text(item.expression, style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = TabularNumsFeature), fontWeight = FontWeight.Bold, color = tabAccent)
                            }
                            Text(item.details, style = MaterialTheme.typography.bodySmall, color = t.textSecondary)
                        }
                    }
                }
            } else {
                val filtered = questions.filter {
                    searchQuery.isBlank() || it.prompt.contains(searchQuery, true) || it.topicTitle.contains(searchQuery, true)
                }
                items(filtered, key = { it.id }) { q ->
                    BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    BioBadge(text = q.difficulty, containerColor = t.elevated, contentColor = tabAccent)
                                    if (q.topicTitle.isNotBlank()) BioBadge(text = q.topicTitle.take(18), containerColor = t.accentTint, contentColor = t.accentLink)
                                }
                                Icon(
                                    Icons.Outlined.Share, "Share", tint = t.textTertiary,
                                    modifier = Modifier.size(18.dp).tactileClickable {
                                        val intent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, "SciSprint Q:\n${q.prompt}\n\nAnswer: ${q.answer}\n${q.explanation}")
                                        }
                                        context.startActivity(Intent.createChooser(intent, "Share Question"))
                                    }
                                )
                            }
                            Text(q.prompt, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = t.textPrimary)
                            Text("Answer: ${q.answer}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color(0xFF16A34A))
                            if (q.explanation.isNotBlank()) Text(q.explanation, style = MaterialTheme.typography.bodySmall, color = t.textSecondary)
                        }
                    }
                }
            }
        }
    }
}
