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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp
import com.biosprint.app.ui.components.BioBadge
import com.biosprint.app.ui.components.BioCard
import com.biosprint.app.ui.components.tactileClickable
import com.biosprint.app.ui.theme.BioSprintStrings
import com.biosprint.app.ui.theme.BioSprintTokens
import com.biosprint.app.ui.viewmodel.MainViewModel

private data class BioDefEntry(
    val term: String,
    val hindi: String,
    val chapter: String,
    val definition: String,
    val example: String
)

private val coreDefinitions = listOf(
    BioDefEntry("Biodegradable", "जैव निम्नीकरणीय", "Our Environment", "Substances broken down naturally by microbial enzymes.", "Vegetable peels, paper"),
    BioDefEntry("Dominant Trait", "प्रभावी लक्षण", "Heredity", "A trait expressed even when only one copy of the allele is present.", "Tallness (T) in pea plants"),
    BioDefEntry("Ecosystem", "पारितंत्र", "Our Environment", "A functional unit where biotic (living) and abiotic factors interact.", "Forest, pond, aquarium"),
    BioDefEntry("Excretion", "उत्सर्जन", "Life Processes", "Biological removal of harmful metabolic wastes from the body.", "Urine formation via nephrons"),
    BioDefEntry("Fertilisation", "निषेचन", "Reproduction", "Fusion of male and female gametes to form a diploid zygote.", "Pollen + ovule, sperm + egg"),
    BioDefEntry("Gene", "जीन", "Heredity", "A functional segment of DNA that codes for a specific protein.", "Gene regulating pea height"),
    BioDefEntry("Heredity", "आनुवंशिकता", "Heredity", "Transmission of characters/traits from parents to offspring.", "Attached vs free earlobes"),
    BioDefEntry("Hormones", "हार्मोन", "Control & Coordination", "Chemical messengers secreted in small amounts to coordinate growth/body functions.", "Insulin, thyroxin, auxin"),
    BioDefEntry("Neuron", "तंत्रिका कोशिका", "Control & Coordination", "Structural and functional unit of the nervous system that conducts electrical impulses.", "Sensory & motor neurons"),
    BioDefEntry("Non-biodegradable", "अजैव निम्नीकरणीय", "Our Environment", "Substances that cannot be decomposed naturally by microbes and persist.", "Plastics, DDT, glass"),
    BioDefEntry("Nutrition", "पोषण", "Life Processes", "Process of obtaining food and utilizing it for energy, growth, and repair.", "Autotrophic & holozoic nutrition"),
    BioDefEntry("Photosynthesis", "प्रकाश संश्लेषण", "Life Processes", "Process by which green plants convert CO₂ and water into glucose using sunlight and chlorophyll.", "6CO₂ + 6H₂O → C₆H₁₂O₆ + 6O₂"),
    BioDefEntry("Pollination", "परागण", "Reproduction", "Transfer of pollen grains from the anther to the stigma of a flower.", "Self and cross-pollination"),
    BioDefEntry("Recessive Trait", "अप्रभावी लक्षण", "Heredity", "A trait expressed only when both alleles are identical recessive copies (e.g. tt).", "Dwarf height in pea plants"),
    BioDefEntry("Reflex Action", "प्रतिवर्ती क्रिया", "Control & Coordination", "Rapid, automatic, involuntary response to a stimulus mediated by the spinal cord.", "Withdrawing hand from hot object"),
    BioDefEntry("Respiration", "श्वसन", "Life Processes", "Cellular breakdown of glucose to release usable energy in the form of ATP.", "Aerobic vs anaerobic respiration"),
    BioDefEntry("Transpiration", "वाष्पोत्सर्जन", "Life Processes", "Loss of excess water vapour through leaf stomata, driving upward xylem pull.", "Water pull in tall trees"),
    BioDefEntry("Trophic Level", "पोषी स्तर", "Our Environment", "Each step or feeding level in a food chain where energy transfers.", "Producers → Herbivores → Carnivores")
).sortedBy { it.term }

@Composable
fun DefinitionsScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val t = BioSprintTokens.colors
    val s = BioSprintStrings.current
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    var query by remember { mutableStateOf("") }

    val filtered = remember(query) {
        if (query.isBlank()) coreDefinitions
        else coreDefinitions.filter {
            it.term.contains(query, ignoreCase = true) ||
                it.hindi.contains(query, ignoreCase = true) ||
                it.chapter.contains(query, ignoreCase = true) ||
                it.definition.contains(query, ignoreCase = true)
        }
    }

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
                Text(s.definitionsTitle, style = MaterialTheme.typography.headlineMedium, color = t.textPrimary)
                Text("${filtered.size} bilingual A–Z terms (English – हिंदी)", style = MaterialTheme.typography.bodySmall, color = t.textSecondary)
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = navBarBottom + 36.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                val shape = RoundedCornerShape(999.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(shape)
                        .background(t.card, shape)
                        .border(BorderStroke(1.dp, t.border), shape)
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.Search, contentDescription = null, tint = t.textTertiary, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (query.isEmpty()) Text("Search definitions (English or हिंदी)...", style = MaterialTheme.typography.bodyMedium, color = t.textTertiary, maxLines = 1)
                        BasicTextField(
                            value = query,
                            onValueChange = { query = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = t.textPrimary),
                            cursorBrush = SolidColor(t.accent),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (query.isNotEmpty()) {
                        Icon(Icons.Rounded.Close, contentDescription = "Clear", tint = t.textSecondary, modifier = Modifier.size(18.dp).tactileClickable { query = "" })
                    }
                }
            }

            items(filtered, key = { it.term }) { item ->
                BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${item.term} – ${item.hindi}",
                                style = MaterialTheme.typography.titleMedium,
                                color = t.textPrimary,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        BioBadge(text = item.chapter, containerColor = t.accentTint, contentColor = t.accentLink)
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
