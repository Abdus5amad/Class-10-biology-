package com.biosprint.app.ui.screens.notes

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SearchOff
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.biosprint.app.ui.components.BioBadge
import com.biosprint.app.ui.components.BioCard
import com.biosprint.app.ui.components.EmptyStateCard
import com.biosprint.app.ui.components.ProgressBarLine
import com.biosprint.app.ui.components.SubjectSelector
import com.biosprint.app.ui.components.chapterAccentPair
import com.biosprint.app.ui.components.tactileClickable
import com.biosprint.app.ui.theme.BioSprintStrings
import com.biosprint.app.ui.theme.BioSprintTokens
import com.biosprint.app.ui.theme.TabularNumsFeature
import com.biosprint.app.ui.viewmodel.MainViewModel

@Composable
fun QuickNotesScreen(
    viewModel: MainViewModel,
    onOpenChapter: (String) -> Unit,
    onOpenTopic: (String) -> Unit,
    onOpenChemistryChapter: (String) -> Unit,
    onOpenChemistryTopic: (String) -> Unit,
    onOpenPhysicsChapter: (String) -> Unit,
    onOpenPhysicsTopic: (String) -> Unit
) {
    val settings by viewModel.settings.collectAsState()
    val stats by viewModel.stats.collectAsState()
    val t = BioSprintTokens.colors
    val s = BioSprintStrings.current
    var query by remember { mutableStateOf("") }

    val subject = settings.selectedSubject.uppercase()
    val bioHindiMap = mapOf(
        "ch05" to "जैव प्रक्रम (Life Processes)",
        "ch06" to "नियंत्रण एवं समन्वय (Control & Coordination)",
        "ch07" to "जीव जनन कैसे करते हैं? (Reproduction)",
        "ch08" to "आनुवंशिकता (Heredity)",
        "ch13" to "हमारा पर्यावरण (Our Environment)"
    )
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val chemAccent = if (t.isDark) Color(0xFF38BDF8) else Color(0xFF0284C7)
    val chemBg = if (t.isDark) Color(0x1F38BDF8) else Color(0x1A0284C7)
    val physAccent = if (t.isDark) Color(0xFF818CF8) else Color(0xFF4F46E5)
    val physBg = if (t.isDark) Color(0x1F818CF8) else Color(0x1A4F46E5)

    val subtitleText = when (subject) {
        "CHEMISTRY" -> "Class 10 Chemistry · ${viewModel.chemistryRepository.chapters.size} Chapters · ${viewModel.chemistryRepository.topics.size} Topics"
        "PHYSICS" -> "Class 10 Physics · ${viewModel.physicsRepository.chapters.size} Chapters · ${viewModel.physicsRepository.topics.size} Topics"
        else -> "Class 10 Biology · ${viewModel.chapters.size} Chapters · ${viewModel.allTopics.size} Topics"
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(t.canvas),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = statusBarTop + 16.dp, bottom = navBarBottom + 104.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(s.quickNotes, style = MaterialTheme.typography.headlineMedium, color = t.textPrimary)
                Spacer(Modifier.height(4.dp))
                Text(subtitleText, style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = TabularNumsFeature), color = t.textSecondary)
            }
        }

        // Shared Subject Selector
        item {
            SubjectSelector(
                selectedSubject = subject,
                onSelectSubject = {
                    query = ""
                    viewModel.updateSettings(settings.copy(selectedSubject = it))
                }
            )
        }

        // Single-line 48dp full-pill search bar
        item {
            val pillShape = RoundedCornerShape(999.dp)
            val placeholder = when (subject) {
                "CHEMISTRY" -> "Search equations, pH, metals..."
                "PHYSICS" -> "Search mirror, lens, Ohm's law..."
                else -> "Search topics, nephron, auxin..."
            }
            Row(
                modifier = Modifier.fillMaxWidth().height(48.dp).clip(pillShape).background(t.card, pillShape).border(BorderStroke(1.dp, t.border), pillShape).padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.Search, null, tint = t.textTertiary, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(10.dp))
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (query.isEmpty()) Text(placeholder, style = MaterialTheme.typography.bodyMedium, color = t.textTertiary, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                    BasicTextField(value = query, onValueChange = { query = it }, singleLine = true, textStyle = MaterialTheme.typography.bodyMedium.copy(color = t.textPrimary), cursorBrush = SolidColor(t.accent), modifier = Modifier.fillMaxWidth())
                }
                if (query.isNotEmpty()) {
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.Rounded.Close, "Clear", tint = t.textSecondary, modifier = Modifier.size(18.dp).tactileClickable { query = "" })
                }
            }
        }

        when (subject) {
            "CHEMISTRY" -> {
                val repo = viewModel.chemistryRepository
                if (query.isNotBlank()) {
                    val hits = repo.topics.filter { it.title.contains(query, true) || it.intro.contains(query, true) }
                    if (hits.isEmpty()) {
                        item { EmptyStateCard(Icons.Outlined.SearchOff, "No matching Chemistry topics", "Try searching pH, redox, covalent, or metals.") }
                    } else {
                        items(hits, key = { it.id }) { topic ->
                            TopicSearchRow(topic.title, topic.intro, topic.id in stats.completedTopicIds, chemAccent, chemBg) { onOpenChemistryTopic(topic.id) }
                        }
                    }
                } else {
                    items(repo.chapters, key = { it.id }) { ch ->
                        val chTopics = repo.getTopicsForChapter(ch.id)
                        val done = chTopics.count { it.id in stats.completedTopicIds }
                        val prog = if (chTopics.isEmpty()) 0f else done.toFloat() / chTopics.size.toFloat()
                        ChapterNoteCard(
                            badge = "${ch.number} · ${ch.badge}",
                            title = if (s.isHindi && ch.hindiTitle.isNotBlank()) "${ch.hindiTitle} (${ch.title})" else ch.title,
                            subtitle = ch.subtitle,
                            done = done,
                            total = chTopics.size,
                            minutes = ch.estimatedMinutes,
                            progress = prog,
                            accent = if (ch.isBoardExam) chemAccent else t.chapterAmber,
                            accentBg = if (ch.isBoardExam) chemBg else t.chapterAmberBg,
                            onClick = { onOpenChemistryChapter(ch.id) }
                        )
                    }
                }
            }

            "PHYSICS" -> {
                val repo = viewModel.physicsRepository
                if (query.isNotBlank()) {
                    val hits = repo.topics.filter { it.title.contains(query, true) || it.intro.contains(query, true) }
                    if (hits.isEmpty()) {
                        item { EmptyStateCard(Icons.Outlined.SearchOff, "No matching Physics topics", "Try searching mirror, lens, Ohm, or solenoid.") }
                    } else {
                        items(hits, key = { it.id }) { topic ->
                            TopicSearchRow(topic.title, topic.intro, topic.id in stats.completedTopicIds, physAccent, physBg) { onOpenPhysicsTopic(topic.id) }
                        }
                    }
                } else {
                    items(repo.chapters, key = { it.id }) { ch ->
                        val chTopics = repo.getTopicsForChapter(ch.id)
                        val done = chTopics.count { it.id in stats.completedTopicIds }
                        val prog = if (chTopics.isEmpty()) 0f else done.toFloat() / chTopics.size.toFloat()
                        ChapterNoteCard(
                            badge = "${ch.number} · Board Exam",
                            title = if (s.isHindi && ch.hindiTitle.isNotBlank()) "${ch.hindiTitle} (${ch.title})" else ch.title,
                            subtitle = ch.subtitle,
                            done = done,
                            total = chTopics.size,
                            minutes = ch.estimatedMinutes,
                            progress = prog,
                            accent = physAccent,
                            accentBg = physBg,
                            onClick = { onOpenPhysicsChapter(ch.id) }
                        )
                    }
                }
            }

            else -> {
                if (query.isNotBlank()) {
                    val hits = viewModel.allTopics.filter {
                        it.title.contains(query, true) || it.intro.contains(query, true) || it.terminology.any { term -> term.contains(query, true) }
                    }
                    if (hits.isEmpty()) {
                        item { EmptyStateCard(Icons.Outlined.SearchOff, "No matching Biology topics", "Try searching photosynthesis, heart, or Mendel.") }
                    } else {
                        items(hits, key = { it.id }) { topic ->
                            TopicSearchRow(topic.title, topic.intro, topic.id in stats.completedTopicIds, t.accent, t.accentTint) { onOpenTopic(topic.id) }
                        }
                    }
                } else {
                    items(viewModel.chapters, key = { it.id }) { ch ->
                        val (accent, accentBg) = chapterAccentPair(ch.accentColor)
                        val chTopics = viewModel.getTopicsForChapter(ch.id)
                        val done = chTopics.count { it.id in stats.completedTopicIds }
                        val prog = if (chTopics.isEmpty()) 0f else done.toFloat() / chTopics.size.toFloat()
                        ChapterNoteCard(
                            badge = "${ch.number} · ${ch.ncertUnit.substringBefore(":")}",
                            title = if (s.isHindi) bioHindiMap[ch.id] ?: ch.title else ch.title,
                            subtitle = ch.subtitle,
                            done = done,
                            total = chTopics.size,
                            minutes = ch.estimatedMinutes,
                            progress = prog,
                            accent = accent,
                            accentBg = accentBg,
                            onClick = { onOpenChapter(ch.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChapterNoteCard(
    badge: String,
    title: String,
    subtitle: String,
    done: Int,
    total: Int,
    minutes: Int,
    progress: Float,
    accent: Color,
    accentBg: Color,
    onClick: () -> Unit
) {
    val t = BioSprintTokens.colors
    BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp, onClick = onClick) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                BioBadge(text = badge, containerColor = accentBg, contentColor = accent)
                Text("$done/$total done", style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = TabularNumsFeature), color = t.textSecondary, maxLines = 1, softWrap = false)
            }
            Spacer(Modifier.height(14.dp))
            Text(title, style = MaterialTheme.typography.titleLarge, color = t.textPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(4.dp))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = t.textSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(14.dp))
            ProgressBarLine(progress = progress, color = accent, height = 6.dp)
            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("$total topics · ~$minutes min", style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = TabularNumsFeature), fontWeight = FontWeight.Normal, color = t.textTertiary)
                Text("Open →", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = accent)
            }
        }
    }
}

@Composable
private fun TopicSearchRow(title: String, intro: String, completed: Boolean, accent: Color, accentBg: Color, onClick: () -> Unit) {
    val t = BioSprintTokens.colors
    BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, onClick = onClick) {
        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(40.dp).clip(RoundedCornerShape(14.dp)).background(accentBg), contentAlignment = Alignment.Center) {
                Icon(if (completed) Icons.Outlined.CheckCircle else Icons.Outlined.MenuBook, null, tint = accent, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = t.textPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(2.dp))
                Text(intro, style = MaterialTheme.typography.bodySmall, color = t.textSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            Spacer(Modifier.width(8.dp))
            Icon(Icons.Outlined.ChevronRight, null, tint = t.textTertiary, modifier = Modifier.size(20.dp))
        }
    }
}
