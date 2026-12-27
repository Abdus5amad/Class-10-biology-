package com.biosprint.app.ui.screens.flashcards

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.PriorityHigh
import androidx.compose.material.icons.outlined.Shuffle
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.biosprint.app.data.model.Flashcard
import com.biosprint.app.ui.components.BioCard
import com.biosprint.app.ui.components.ProgressBarLine
import com.biosprint.app.ui.components.SectionHeader
import com.biosprint.app.ui.components.SubjectSelector
import com.biosprint.app.ui.components.chapterAccentPair
import com.biosprint.app.ui.theme.BioSprintTokens
import com.biosprint.app.ui.theme.TabularNumsFeature
import com.biosprint.app.ui.viewmodel.MainViewModel

@Composable
fun FlashcardsScreen(
    viewModel: MainViewModel,
    onOpenDeck: (title: String, cards: List<Flashcard>) -> Unit
) {
    val settings by viewModel.settings.collectAsState()
    val stats by viewModel.stats.collectAsState()
    val t = BioSprintTokens.colors
    val subject = settings.selectedSubject.uppercase()
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val chemAccent = if (t.isDark) Color(0xFF38BDF8) else Color(0xFF0284C7)
    val chemBg = if (t.isDark) Color(0x1F38BDF8) else Color(0x1A0284C7)
    val physAccent = if (t.isDark) Color(0xFF818CF8) else Color(0xFF4F46E5)
    val physBg = if (t.isDark) Color(0x1F818CF8) else Color(0x1A4F46E5)

    val subjectCards = when (subject) {
        "CHEMISTRY" -> viewModel.chemistryRepository.flashcards
        "PHYSICS" -> viewModel.physicsRepository.flashcards
        else -> viewModel.allFlashcards
    }
    val subjectAccent = when (subject) {
        "CHEMISTRY" -> chemAccent
        "PHYSICS" -> physAccent
        else -> t.accent
    }
    val masteredCount = subjectCards.count { stats.flashcardProgress[it.id]?.status == "MASTERED" }
    val masteryPercent = if (subjectCards.isEmpty()) 0 else (masteredCount * 100 / subjectCards.size)
    val difficultCards = subjectCards.filter { it.id in stats.difficultFlashcardIds }
    val savedCards = subjectCards.filter { it.id in stats.bookmarkedFlashcardIds }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(t.canvas),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = statusBarTop + 16.dp, bottom = navBarBottom + 104.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            Column {
                Text("Flashcards", style = MaterialTheme.typography.headlineMedium, color = t.textPrimary)
                Spacer(Modifier.height(4.dp))
                val label = subject.lowercase().replaceFirstChar { it.uppercase() }
                Text("$label active recall · $masteredCount/${subjectCards.size} mastered", style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = TabularNumsFeature), color = t.textSecondary)
            }
        }

        // Shared Subject Selector
        item {
            SubjectSelector(
                selectedSubject = subject,
                onSelectSubject = { viewModel.updateSettings(settings.copy(selectedSubject = it)) }
            )
        }

        // Subject Mastery Progress Card
        item {
            BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("Mastery Progress", style = MaterialTheme.typography.titleMedium, color = t.textPrimary)
                            Spacer(Modifier.height(2.dp))
                            Text("Spaced repetition recall", style = MaterialTheme.typography.bodySmall, color = t.textSecondary)
                        }
                        Text("$masteryPercent%", style = MaterialTheme.typography.headlineMedium.copy(fontSize = 26.sp, fontFeatureSettings = TabularNumsFeature), fontWeight = FontWeight.Bold, color = subjectAccent)
                    }
                    Spacer(Modifier.height(14.dp))
                    ProgressBarLine(progress = if (subjectCards.isEmpty()) 0f else masteredCount.toFloat() / subjectCards.size.toFloat(), color = subjectAccent, height = 6.dp)
                }
            }
        }

        // 2×2 Smart Deck Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SmartDeckCard("Daily 10 Challenge", "Mixed revision", Icons.Outlined.Bolt, t.chapterAmber, t.chapterAmberBg, Modifier.weight(1f)) {
                        onOpenDeck("Daily 10-Card Challenge", subjectCards.shuffled().take(10))
                    }
                    SmartDeckCard("Random Revision", "All ${subjectCards.size} cards", Icons.Outlined.Shuffle, t.chapterSky, t.chapterSkyBg, Modifier.weight(1f)) {
                        onOpenDeck("Random Revision", subjectCards.shuffled())
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SmartDeckCard("Need Revision", "${difficultCards.size} cards", Icons.Outlined.PriorityHigh, t.error, t.errorBg, Modifier.weight(1f), enabled = difficultCards.isNotEmpty()) {
                        onOpenDeck("Difficult Cards", difficultCards)
                    }
                    SmartDeckCard("Saved Cards", "${savedCards.size} bookmarked", Icons.Outlined.BookmarkBorder, subjectAccent, subjectAccent.copy(alpha = 0.14f), Modifier.weight(1f), enabled = savedCards.isNotEmpty()) {
                        onOpenDeck("Saved Flashcards", savedCards)
                    }
                }
            }
        }

        item { SectionHeader(title = "Chapter Decks") }

        when (subject) {
            "CHEMISTRY" -> {
                val repo = viewModel.chemistryRepository
                items(repo.chapters.filter { it.isBoardExam }, key = { it.id }) { ch ->
                    val cards = repo.getFlashcardsForChapter(ch.id)
                    val m = cards.count { stats.flashcardProgress[it.id]?.status == "MASTERED" }
                    ChapterDeckCard(ch.title, m, cards.size, chemAccent, chemBg) { onOpenDeck("${ch.number}: ${ch.title}", cards) }
                }
            }
            "PHYSICS" -> {
                val repo = viewModel.physicsRepository
                items(repo.chapters, key = { it.id }) { ch ->
                    val cards = repo.getFlashcardsForChapter(ch.id)
                    val m = cards.count { stats.flashcardProgress[it.id]?.status == "MASTERED" }
                    ChapterDeckCard(ch.title, m, cards.size, physAccent, physBg) { onOpenDeck("${ch.number}: ${ch.title}", cards) }
                }
            }
            else -> {
                items(viewModel.chapters, key = { it.id }) { ch ->
                    val cards = viewModel.getFlashcardsForChapter(ch.id)
                    val m = cards.count { stats.flashcardProgress[it.id]?.status == "MASTERED" }
                    val (accent, accentBg) = chapterAccentPair(ch.accentColor)
                    ChapterDeckCard(ch.title, m, cards.size, accent, accentBg) { onOpenDeck("${ch.number}: ${ch.title}", cards) }
                }
            }
        }
    }
}

@Composable
private fun ChapterDeckCard(title: String, mastered: Int, total: Int, accent: Color, accentBg: Color, onClick: () -> Unit) {
    val t = BioSprintTokens.colors
    BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp, onClick = onClick) {
        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(40.dp).clip(RoundedCornerShape(14.dp)).background(accentBg), contentAlignment = Alignment.Center) {
                Icon(Icons.Outlined.Style, null, tint = accent, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = t.textPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(2.dp))
                Text("$mastered/$total mastered", style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = TabularNumsFeature), color = t.textSecondary)
                Spacer(Modifier.height(8.dp))
                ProgressBarLine(progress = if (total == 0) 0f else mastered.toFloat() / total.toFloat(), color = accent, height = 6.dp)
            }
            Spacer(Modifier.width(8.dp))
            Icon(Icons.Outlined.ChevronRight, null, tint = t.textTertiary, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun SmartDeckCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    accentBg: Color,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val t = BioSprintTokens.colors
    BioCard(modifier = modifier, cornerRadius = 22.dp, containerColor = if (enabled) t.card else t.elevated.copy(alpha = 0.65f), onClick = if (enabled) onClick else null) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(modifier = Modifier.size(40.dp).clip(RoundedCornerShape(14.dp)).background(if (enabled) accentBg else t.elevated), contentAlignment = Alignment.Center) {
                Icon(icon, title, tint = if (enabled) accent else t.textTertiary, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.height(12.dp))
            Text(title, style = MaterialTheme.typography.titleSmall, color = if (enabled) t.textPrimary else t.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(2.dp))
            Text(subtitle, style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = TabularNumsFeature), fontWeight = FontWeight.Normal, color = if (enabled) t.textSecondary else t.textTertiary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
