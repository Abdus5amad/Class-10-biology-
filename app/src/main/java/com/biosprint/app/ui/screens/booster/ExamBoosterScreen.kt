package com.biosprint.app.ui.screens.booster

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.biosprint.app.ui.components.BioBadge
import com.biosprint.app.ui.components.ScientificDiagramCard
import com.biosprint.app.ui.theme.SkyInfo
import com.biosprint.app.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExamBoosterScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val booster = viewModel.examBooster
    val tabs = listOf("Differences", "Definitions", "Diagrams", "Important Q&A")
    var selectedTab by remember { mutableStateOf(tabs.first()) }

    val diagramGallery = listOf(
        Triple("digestive_system", "Human Digestive System", "Mouth → Oesophagus → Stomach → Small & Large Intestine with liver & pancreas."),
        Triple("respiratory_system", "Human Respiratory System", "Trachea with cartilage rings, bronchi, lungs, alveoli & diaphragm."),
        Triple("heart_circulation", "Heart & Double Circulation", "4-chambered heart separating oxygenated & deoxygenated blood."),
        Triple("nephron", "Structure of a Nephron", "Glomerulus, Bowman's capsule, coiled tubule & collecting duct."),
        Triple("photosynthesis", "Photosynthesis", "Chlorophyll captures sunlight converting CO₂ + H₂O into glucose & O₂."),
        Triple("reflex_arc", "Reflex Arc", "Receptor → Sensory → Spinal cord → Motor → Effector muscle."),
        Triple("flower_structure", "L.S. of Flower", "Stamen (male) and Pistil (female) parts for sexual reproduction."),
        Triple("sex_determination", "Sex Determination", "Mother (XX) × Father (XY) → 50% Girl (XX), 50% Boy (XY)."),
        Triple("food_chain_pyramid", "Energy Pyramid (10% Law)", "Unidirectional flow with only 10% transferred per trophic level.")
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Exam Booster", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
        ) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(tabs) { tab ->
                    FilterChip(
                        selected = tab == selectedTab,
                        onClick = { selectedTab = tab },
                        label = { Text(tab, fontWeight = FontWeight.SemiBold) }
                    )
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (selectedTab) {
                    "Differences" -> {
                        items(booster.differences, key = { it.id }) { table ->
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(table.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.height(10.dp))
                                    Row(modifier = Modifier.fillMaxWidth()) {
                                        Text(table.leftHeader, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f).padding(end = 6.dp))
                                        Text(table.rightHeader, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = SkyInfo, modifier = Modifier.weight(1f).padding(start = 6.dp))
                                    }
                                    HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                                    table.rows.forEach { row ->
                                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                                            Text(row.getOrElse(0) { "" }, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f).padding(end = 6.dp))
                                            Text(row.getOrElse(1) { "" }, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f).padding(start = 6.dp))
                                        }
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                                    }
                                }
                            }
                        }
                    }

                    "Definitions" -> {
                        items(booster.definitions) { def ->
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(def.term, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                        BioBadge(text = def.chapter)
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(def.definition, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }

                    "Diagrams" -> {
                        items(diagramGallery) { (id, title, caption) ->
                            ScientificDiagramCard(diagramId = id, title = title, caption = caption)
                        }
                    }

                    else -> {
                        items(booster.importantQuestions, key = { it.id }) { item ->
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        BioBadge(text = item.type)
                                        BioBadge(
                                            text = item.tag,
                                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    Text(item.chapter, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Spacer(Modifier.height(4.dp))
                                    Text(item.question, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.height(8.dp))
                                    Text(item.answer, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
