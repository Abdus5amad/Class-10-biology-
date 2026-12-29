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
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.biosprint.app.ui.components.BioBadge
import com.biosprint.app.ui.components.BioCard
import com.biosprint.app.ui.components.ScientificDiagramCard
import com.biosprint.app.ui.components.tactileClickable
import com.biosprint.app.ui.theme.BioSprintTokens
import com.biosprint.app.ui.viewmodel.MainViewModel

@Composable
fun DiagramsScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val t = BioSprintTokens.colors
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    var selectedTab by remember { mutableStateOf("BIOLOGY") }
    var searchQuery by remember { mutableStateOf("") }
    var onlyFavorites by remember { mutableStateOf(false) }
    val favoriteIds = remember { mutableStateListOf<String>() }

    val diagramTopics = remember(viewModel.allTopics, searchQuery, onlyFavorites, favoriteIds.size) {
        viewModel.allTopics
            .filter { it.diagramId != "none" && it.diagramId.isNotBlank() }
            .filter { topic ->
                val matchesSearch = searchQuery.isBlank() ||
                    topic.diagramTitle.contains(searchQuery, ignoreCase = true) ||
                    topic.title.contains(searchQuery, ignoreCase = true) ||
                    topic.diagramCaption.contains(searchQuery, ignoreCase = true)
                val matchesFav = !onlyFavorites || favoriteIds.contains(topic.id)
                matchesSearch && matchesFav
            }
    }

    val chemNotes = remember {
        listOf(
            Triple("Electrolysis of Water", "2H₂O(l) → 2H₂(g) + O₂(g)", "Hydrogen collects at cathode (double volume); Oxygen at anode. Simulation only — requires lab DC setup."),
            Triple("Ionic & Covalent Bonding", "NaCl (ionic) · CH₄ (covalent)", "Ionic bonds transfer electrons (high melting point); covalent bonds share electron pairs."),
            Triple("Homologous Series", "CH₄, C₂H₆, C₃H₈ (differs by –CH₂–)", "Successive members differ by molecular mass 14 u and share the same functional group & chemical properties."),
            Triple("Soap Micelle Formation", "Hydrophilic head · Hydrophobic tail", "Hydrophobic tails trap oily dirt at the centre while ionic heads face water, forming a washable emulsion.")
        )
    }

    val physNotes = remember {
        listOf(
            Triple("Magnetic Field Lines", "North → South (outside magnet)", "Closed continuous curves that never intersect. Stronger field where lines are denser."),
            Triple("Electric Motor Principle", "Fleming's Left-Hand Rule", "Converts electrical energy into mechanical rotation using a current-carrying coil inside a magnetic field."),
            Triple("Electric Generator Principle", "Electromagnetic Induction", "Converts mechanical energy into electrical energy using Fleming's Right-Hand Rule."),
            Triple("Human Eye & Vision Defects", "Myopia (concave) · Hypermetropia (convex)", "Myopia focuses distant images in front of the retina; hypermetropia focuses nearby images behind the retina.")
        )
    }

    val tabAccent = when (selectedTab) {
        "CHEMISTRY" -> if (t.isDark) Color(0xFF38BDF8) else Color(0xFF0284C7)
        "PHYSICS" -> if (t.isDark) Color(0xFF818CF8) else Color(0xFF4F46E5)
        else -> t.accent
    }

    Column(modifier = Modifier.fillMaxSize().background(t.canvas)) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = statusBarTop + 14.dp, bottom = 10.dp),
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
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("SciSprint Visual Lab", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = t.textPrimary)
                Text("Interactive NCERT simulations & diagrams", style = MaterialTheme.typography.bodySmall, color = t.textSecondary)
            }
            if (selectedTab == "BIOLOGY") {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .tactileClickable { onlyFavorites = !onlyFavorites }
                        .clip(CircleShape)
                        .background(if (onlyFavorites) t.accentTint else t.card)
                        .border(BorderStroke(1.dp, if (onlyFavorites) t.accent else t.border), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        if (onlyFavorites) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                        contentDescription = "Favourites",
                        tint = if (onlyFavorites) t.accent else t.textSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Subject Tabs: Biology | Chemistry | Physics
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("BIOLOGY" to "Biology", "CHEMISTRY" to "Chemistry", "PHYSICS" to "Physics").forEach { (id, label) ->
                val sel = selectedTab == id
                val color = when (id) {
                    "CHEMISTRY" -> if (t.isDark) Color(0xFF38BDF8) else Color(0xFF0284C7)
                    "PHYSICS" -> if (t.isDark) Color(0xFF818CF8) else Color(0xFF4F46E5)
                    else -> t.accent
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .tactileClickable { selectedTab = id }
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (sel) color else t.card)
                        .border(BorderStroke(1.dp, if (sel) color else t.border), RoundedCornerShape(999.dp))
                        .padding(vertical = 9.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (sel) (if (t.isDark && id == "BIOLOGY") Color.Black else Color.White) else t.textSecondary
                    )
                }
            }
        }

        // Search Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .height(42.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(t.card)
                .border(BorderStroke(1.dp, t.border), RoundedCornerShape(14.dp))
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Outlined.Search, null, tint = t.textTertiary, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (searchQuery.isEmpty()) {
                    Text("Search diagrams or experiments...", style = MaterialTheme.typography.bodySmall, color = t.textTertiary)
                }
                BasicTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodySmall.copy(color = t.textPrimary),
                    cursorBrush = SolidColor(tabAccent),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (searchQuery.isNotEmpty()) {
                Icon(Icons.Rounded.Close, "Clear", tint = t.textSecondary, modifier = Modifier.size(16.dp).tactileClickable { searchQuery = "" })
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = navBarBottom + 36.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when (selectedTab) {
                "BIOLOGY" -> {
                    if (searchQuery.isBlank() || "plant cell animal cell".contains(searchQuery, ignoreCase = true)) {
                        item(key = "bio_cell_lab") { PlantVsAnimalCellLabCard() }
                    }
                    items(diagramTopics, key = { it.id }) { topic ->
                        val isFav = favoriteIds.contains(topic.id)
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                BioBadge(text = "Pinch to zoom", containerColor = t.accentTint, contentColor = t.accentLink)
                                Icon(
                                    if (isFav) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                    contentDescription = "Favourite",
                                    tint = if (isFav) t.accent else t.textTertiary,
                                    modifier = Modifier.size(20.dp).tactileClickable {
                                        if (isFav) favoriteIds.remove(topic.id) else favoriteIds.add(topic.id)
                                    }
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(if (t.isDark) Color(0xFFF4F4F0) else t.card)
                                    .border(BorderStroke(1.dp, t.border), RoundedCornerShape(22.dp))
                                    .padding(if (t.isDark) 12.dp else 0.dp)
                            ) {
                                ScientificDiagramCard(
                                    diagramId = topic.diagramId,
                                    title = topic.diagramTitle,
                                    caption = topic.diagramCaption
                                )
                            }
                        }
                    }
                }
                "CHEMISTRY" -> {
                    item(key = "chem_ph_lab") { InteractivePhLabCard() }
                    item(key = "chem_reactivity_lab") { ReactivitySeriesLabCard() }
                    items(
                        chemNotes.filter { searchQuery.isBlank() || it.first.contains(searchQuery, true) || it.third.contains(searchQuery, true) },
                        key = { it.first }
                    ) { (title, equation, desc) ->
                        BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = t.textPrimary)
                                Text(equation, style = MaterialTheme.typography.labelMedium, color = tabAccent)
                                Text(desc, style = MaterialTheme.typography.bodySmall, color = t.textSecondary)
                            }
                        }
                    }
                }
                "PHYSICS" -> {
                    item(key = "phys_ohm_lab") { OhmsLawInteractiveLabCard() }
                    item(key = "phys_circuit_lab") { SeriesParallelLabCard() }
                    item(key = "phys_lens_lab") { ConvexLensLabCard() }
                    items(
                        physNotes.filter { searchQuery.isBlank() || it.first.contains(searchQuery, true) || it.third.contains(searchQuery, true) },
                        key = { it.first }
                    ) { (title, formula, desc) ->
                        BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = t.textPrimary)
                                Text(formula, style = MaterialTheme.typography.labelMedium, color = tabAccent)
                                Text(desc, style = MaterialTheme.typography.bodySmall, color = t.textSecondary)
                            }
                        }
                    }
                }
            }
        }
    }
}
