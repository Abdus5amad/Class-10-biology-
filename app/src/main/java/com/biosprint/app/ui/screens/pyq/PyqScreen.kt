package com.biosprint.app.ui.screens.pyq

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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.biosprint.app.ui.components.BioBadge
import com.biosprint.app.ui.components.BioCard
import com.biosprint.app.ui.components.EmptyStateCard
import com.biosprint.app.ui.components.tactileClickable
import com.biosprint.app.ui.theme.BioSprintStrings
import com.biosprint.app.ui.theme.BioSprintTokens
import com.biosprint.app.ui.theme.TabularNumsFeature
import com.biosprint.app.ui.viewmodel.MainViewModel
import org.json.JSONArray

private data class ExamBankItem(
    val id: String,
    val chapterId: String,
    val chapterTitle: String,
    val topic: String,
    val type: String,
    val marks: Int,
    val difficulty: String,
    val sourceLabel: String,
    val prompt: String,
    val answer: String,
    val explanation: String
)

@Composable
fun PyqScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val t = BioSprintTokens.colors
    val s = BioSprintStrings.current
    val stats by viewModel.stats.collectAsState()

    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val allRecords = remember {
        val list = mutableListOf<ExamBankItem>()
        // 1. Existing 203 verified NCERT Core topic questions
        viewModel.allQuestions.forEach { q ->
            val ch = viewModel.getChapter(q.chapterId)
            list.add(
                ExamBankItem(
                    id = q.id,
                    chapterId = q.chapterId,
                    chapterTitle = ch?.title ?: q.chapterId,
                    topic = q.topicTitle.ifBlank { "Core Topic" },
                    type = q.type.replace("_", " "),
                    marks = if (q.type == "SHORT_ANSWER") 2 else 1,
                    difficulty = q.difficulty,
                    sourceLabel = "NCERT Core Concept",
                    prompt = q.prompt,
                    answer = q.answer,
                    explanation = q.explanation
                )
            )
        }
        // 2. 300 CBSE-Pattern Practice records
        runCatching {
            val raw = context.assets.open("content/cbse_pattern_bank.json").bufferedReader().use { it.readText() }
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                list.add(
                    ExamBankItem(
                        id = o.getString("id"),
                        chapterId = o.getString("chapterId"),
                        chapterTitle = o.getString("chapterTitle"),
                        topic = o.getString("topic"),
                        type = o.getString("type"),
                        marks = o.optInt("marks", 2),
                        difficulty = o.optString("difficulty", "Medium"),
                        sourceLabel = o.optString("sourceLabel", "CBSE-Pattern Practice"),
                        prompt = o.getString("prompt"),
                        answer = o.getString("answer"),
                        explanation = o.getString("explanation")
                    )
                )
            }
        }
        list
    }

    var query by remember { mutableStateOf("") }
    var selectedChapter by remember { mutableStateOf("ALL") }
    var selectedFilter by remember { mutableStateOf("ALL") } // ALL, SAVED, MISTAKES, EASY, MEDIUM
    val revealed = remember { mutableStateMapOf<String, Boolean>() }

    val filtered = remember(query, selectedChapter, selectedFilter, stats.savedQuestionIds, stats.mistakeQuestionIds) {
        allRecords.filter { item ->
            val chMatch = selectedChapter == "ALL" || item.chapterId == selectedChapter
            val filterMatch = when (selectedFilter) {
                "SAVED" -> item.id in stats.savedQuestionIds
                "MISTAKES" -> item.id in stats.mistakeQuestionIds
                "EASY" -> item.difficulty.equals("Easy", ignoreCase = true)
                "MEDIUM" -> item.difficulty.equals("Medium", ignoreCase = true)
                else -> true
            }
            val qMatch = query.isBlank() ||
                item.prompt.contains(query, ignoreCase = true) ||
                item.topic.contains(query, ignoreCase = true) ||
                item.type.contains(query, ignoreCase = true)
            chMatch && filterMatch && qMatch
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(t.canvas)
    ) {
        // Header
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
                Text(s.pyqTitle, style = MaterialTheme.typography.headlineMedium, color = t.textPrimary)
                Text(
                    "${allRecords.size} total questions · ${filtered.size} shown",
                    style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = TabularNumsFeature),
                    color = t.textSecondary
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 4.dp,
                bottom = navBarBottom + 36.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Honest Source Notice Card
            item {
                BioCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 18.dp,
                    containerColor = t.accentTint,
                    borderColor = t.accent.copy(alpha = 0.25f)
                ) {
                    Text(
                        text = "Transparency note: This bank combines 203 verified NCERT Core questions and 300 CBSE-Pattern Practice questions (no fabricated historical exam years).",
                        style = MaterialTheme.typography.bodySmall,
                        color = t.textPrimary,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            // Pill Search Bar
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
                        if (query.isEmpty()) {
                            Text("Search chapter, topic or type...", style = MaterialTheme.typography.bodyMedium, color = t.textTertiary, maxLines = 1)
                        }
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

            // Chapter Filter Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val chapters = listOf("ALL" to "All Chapters", "ch05" to "Life Processes", "ch06" to "Control & Coord.", "ch07" to "Reproduction", "ch08" to "Heredity", "ch13" to "Our Environment")
                    chapters.forEach { (id, label) ->
                        val active = selectedChapter == id
                        Box(
                            modifier = Modifier
                                .height(36.dp)
                                .tactileClickable { selectedChapter = id }
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (active) t.accentTint else t.card)
                                .border(BorderStroke(1.dp, if (active) t.accent else t.border), RoundedCornerShape(999.dp))
                                .padding(horizontal = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(label, style = MaterialTheme.typography.labelMedium, color = if (active) t.accentLink else t.textSecondary, maxLines = 1, softWrap = false)
                        }
                    }
                }
            }

            // Quick Filter Chips
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("ALL" to "All", "EASY" to "Easy", "MEDIUM" to "Medium", "SAVED" to "Bookmarked", "MISTAKES" to "Incorrect").forEach { (key, label) ->
                        val active = selectedFilter == key
                        Box(
                            modifier = Modifier
                                .height(34.dp)
                                .tactileClickable { selectedFilter = key }
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (active) t.elevated else t.canvas)
                                .border(BorderStroke(1.dp, if (active) t.textPrimary else t.border), RoundedCornerShape(999.dp))
                                .padding(horizontal = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(label, style = MaterialTheme.typography.labelSmall, color = if (active) t.textPrimary else t.textSecondary, maxLines = 1, softWrap = false)
                        }
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Outlined.Search,
                        title = "No matching questions",
                        message = "Try changing your chapter, difficulty, or search filter."
                    )
                }
            } else {
                items(filtered.take(120), key = { it.id }) { item ->
                    val isOpen = revealed[item.id] == true
                    val isSaved = item.id in stats.savedQuestionIds
                    BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                                    BioBadge(text = item.sourceLabel, containerColor = t.accentTint, contentColor = t.accentLink)
                                    BioBadge(text = "${item.marks}M · ${item.difficulty}", containerColor = t.elevated, contentColor = t.textSecondary)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Box(
                                        modifier = Modifier.size(34.dp).tactileClickable { viewModel.toggleSavedQuestion(item.id) }.clip(CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                                            contentDescription = "Bookmark",
                                            tint = if (isSaved) t.accent else t.textSecondary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Box(
                                        modifier = Modifier.size(34.dp).tactileClickable {
                                            val send = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(Intent.EXTRA_TEXT, "SciSprint Q (${item.topic}):\n${item.prompt}\n\nAnswer: ${item.answer}")
                                            }
                                            context.startActivity(Intent.createChooser(send, "Share question"))
                                        }.clip(CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Outlined.Share, contentDescription = "Share", tint = t.textSecondary, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }

                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "${item.topic} · ${item.type}",
                                style = MaterialTheme.typography.labelSmall,
                                color = t.textTertiary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(item.prompt, style = MaterialTheme.typography.titleSmall, color = t.textPrimary)
                            Spacer(Modifier.height(12.dp))

                            Box(
                                modifier = Modifier
                                    .height(38.dp)
                                    .tactileClickable { revealed[item.id] = !isOpen }
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(t.elevated)
                                    .border(BorderStroke(1.dp, t.border), RoundedCornerShape(999.dp))
                                    .padding(horizontal = 14.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (isOpen) "Hide Model Answer" else "Show Model Answer",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = t.textPrimary
                                )
                            }

                            AnimatedVisibility(visible = isOpen) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 12.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(t.accentTint)
                                        .border(BorderStroke(1.dp, t.accent.copy(alpha = 0.25f)), RoundedCornerShape(16.dp))
                                        .padding(14.dp)
                                ) {
                                    Column {
                                        Text("Model Answer: ${item.answer}", style = MaterialTheme.typography.labelLarge, color = t.accentLink, fontWeight = FontWeight.Bold)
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
}
