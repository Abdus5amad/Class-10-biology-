package com.biosprint.app.ui.screens.chemistry

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.BookmarkBorder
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
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.biosprint.app.ui.components.BioBadge
import com.biosprint.app.ui.components.BioCard
import com.biosprint.app.ui.components.tactileClickable
import com.biosprint.app.ui.theme.BioSprintTokens
import com.biosprint.app.ui.theme.TabularNumsFeature
import com.biosprint.app.ui.viewmodel.MainViewModel

@Composable
fun ChemistryBankScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val t = BioSprintTokens.colors
    val stats by viewModel.stats.collectAsState()
    val bank = viewModel.chemistryRepository.bank
    val chemAccent = if (t.isDark) Color(0xFF38BDF8) else Color(0xFF0284C7)
    val chemBg = if (t.isDark) Color(0x1F38BDF8) else Color(0x1A0284C7)

    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    var query by remember { mutableStateOf("") }
    var chapterFilter by remember { mutableStateOf("ALL") }
    val revealed = remember { mutableStateMapOf<String, Boolean>() }

    val filtered = remember(query, chapterFilter) {
        bank.filter { item ->
            (chapterFilter == "ALL" || item.chapterId == chapterFilter) &&
                (query.isBlank() || item.prompt.contains(query, ignoreCase = true) || item.topic.contains(query, ignoreCase = true))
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
                modifier = Modifier.size(40.dp).tactileClickable(onClick = onBack).clip(CircleShape).background(t.card).border(BorderStroke(1.dp, t.border), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = t.textPrimary, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column {
                Text("Chemistry 500-Q Bank", style = MaterialTheme.typography.headlineMedium, color = t.textPrimary)
                Text("${bank.size} unique questions · ${filtered.size} shown", style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = TabularNumsFeature), color = t.textSecondary)
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = navBarBottom + 36.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp, containerColor = chemBg, borderColor = chemAccent.copy(alpha = 0.25f)) {
                    Text(
                        text = "Honest labelling: All 500 records are CBSE-Pattern Practice or NCERT Core Concept questions (no fabricated historical exam years).",
                        style = MaterialTheme.typography.bodySmall,
                        color = t.textPrimary,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            item {
                val shape = RoundedCornerShape(999.dp)
                Row(
                    modifier = Modifier.fillMaxWidth().height(48.dp).clip(shape).background(t.card, shape).border(BorderStroke(1.dp, t.border), shape).padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.Search, null, tint = t.textTertiary, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (query.isEmpty()) Text("Search equations, pH, metals...", style = MaterialTheme.typography.bodyMedium, color = t.textTertiary)
                        BasicTextField(
                            value = query,
                            onValueChange = { query = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = t.textPrimary),
                            cursorBrush = SolidColor(chemAccent),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (query.isNotEmpty()) Icon(Icons.Rounded.Close, null, tint = t.textSecondary, modifier = Modifier.size(18.dp).tactileClickable { query = "" })
                }
            }

            item {
                Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("ALL" to "All", "chem_ch01" to "Ch. 1 Reactions", "chem_ch02" to "Ch. 2 Acids/Bases", "chem_ch03" to "Ch. 3 Metals", "chem_ch04" to "Ch. 4 Carbon").forEach { (id, label) ->
                        val active = chapterFilter == id
                        Box(
                            modifier = Modifier.height(36.dp).tactileClickable { chapterFilter = id }
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (active) chemBg else t.card)
                                .border(BorderStroke(1.dp, if (active) chemAccent else t.border), RoundedCornerShape(999.dp))
                                .padding(horizontal = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(label, style = MaterialTheme.typography.labelMedium, color = if (active) chemAccent else t.textSecondary, maxLines = 1, softWrap = false)
                        }
                    }
                }
            }

            items(filtered.take(125), key = { it.id }) { item ->
                val isOpen = revealed[item.id] == true
                val isSaved = item.id in stats.savedQuestionIds
                BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                                BioBadge(text = item.sourceLabel, containerColor = chemBg, contentColor = chemAccent)
                                BioBadge(text = "${item.marks}M · ${item.difficulty}", containerColor = t.elevated, contentColor = t.textSecondary)
                            }
                            Row {
                                Box(modifier = Modifier.size(34.dp).tactileClickable { viewModel.toggleSavedQuestion(item.id) }, contentAlignment = Alignment.Center) {
                                    Icon(if (isSaved) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder, null, tint = if (isSaved) chemAccent else t.textSecondary, modifier = Modifier.size(18.dp))
                                }
                                Box(modifier = Modifier.size(34.dp).tactileClickable {
                                    val send = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, "Chemistry Q (${item.topic}):\n${item.prompt}\n\nAnswer: ${item.answer}")
                                    }
                                    context.startActivity(Intent.createChooser(send, "Share question"))
                                }, contentAlignment = Alignment.Center) {
                                    Icon(Icons.Outlined.Share, null, tint = t.textSecondary, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text("${item.topic} · ${item.type}", style = MaterialTheme.typography.labelSmall, color = t.textTertiary)
                        Spacer(Modifier.height(6.dp))
                        Text(item.prompt, style = MaterialTheme.typography.titleSmall, color = t.textPrimary)
                        Spacer(Modifier.height(10.dp))
                        Box(
                            modifier = Modifier.height(36.dp).tactileClickable { revealed[item.id] = !isOpen }
                                .clip(RoundedCornerShape(999.dp)).background(t.elevated).border(BorderStroke(1.dp, t.border), RoundedCornerShape(999.dp)).padding(horizontal = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(if (isOpen) "Hide Answer" else "Show Model Answer", style = MaterialTheme.typography.labelMedium, color = t.textPrimary)
                        }
                        AnimatedVisibility(visible = isOpen) {
                            Box(
                                modifier = Modifier.fillMaxWidth().padding(top = 10.dp).clip(RoundedCornerShape(14.dp)).background(chemBg).padding(12.dp)
                            ) {
                                Column {
                                    Text("Answer: ${item.answer}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = chemAccent)
                                    Spacer(Modifier.height(4.dp))
                                    Text(item.explanation, style = MaterialTheme.typography.bodySmall, color = t.textPrimary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
