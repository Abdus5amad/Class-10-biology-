package com.biosprint.app.ui.screens.flashcards

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.PriorityHigh
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.unit.dp
import com.biosprint.app.ui.components.ProgressBarLine
import com.biosprint.app.ui.components.SectionHeader
import com.biosprint.app.ui.components.chapterAccentColor
import com.biosprint.app.ui.theme.AmberAccent
import com.biosprint.app.ui.theme.CoralError
import com.biosprint.app.ui.theme.EmeraldPrimary
import com.biosprint.app.ui.theme.SkyInfo
import com.biosprint.app.ui.viewmodel.MainViewModel

@Composable
fun FlashcardsScreen(
    viewModel: MainViewModel,
    onOpenDeck: (title: String, cards: List<com.biosprint.app.data.model.Flashcard>) -> Unit
) {
    val stats by viewModel.stats.collectAsState()
    val allCards = viewModel.allFlashcards
    val masteredCount = stats.masteredFlashcardCount
    val difficultCards = allCards.filter { it.id in stats.difficultFlashcardIds }
    val savedCards = allCards.filter { it.id in stats.bookmarkedFlashcardIds }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text("Flashcards", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text(
                    "Active recall with spaced repetition · $masteredCount / ${allCards.size} mastered",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Mastery Progress", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            "${if (allCards.isEmpty()) 0 else (masteredCount * 100 / allCards.size)}%",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    ProgressBarLine(
                        progress = if (allCards.isEmpty()) 0f else masteredCount.toFloat() / allCards.size.toFloat(),
                        color = EmeraldPrimary,
                        trackColor = MaterialTheme.colorScheme.surface
                    )
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SmartDeckCard(
                    title = "Daily 10 Challenge",
                    subtitle = "Mixed revision",
                    icon = Icons.Rounded.Bolt,
                    accent = AmberAccent,
                    modifier = Modifier.weight(1f),
                    onClick = { onOpenDeck("Daily 10-Card Challenge", allCards.shuffled().take(10)) }
                )
                SmartDeckCard(
                    title = "Random Revision",
                    subtitle = "All ${allCards.size} cards",
                    icon = Icons.Rounded.Shuffle,
                    accent = SkyInfo,
                    modifier = Modifier.weight(1f),
                    onClick = { onOpenDeck("Random Revision", allCards.shuffled()) }
                )
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SmartDeckCard(
                    title = "Need Revision",
                    subtitle = "${difficultCards.size} cards",
                    icon = Icons.Rounded.PriorityHigh,
                    accent = CoralError,
                    modifier = Modifier.weight(1f),
                    enabled = difficultCards.isNotEmpty(),
                    onClick = { onOpenDeck("Difficult Cards", difficultCards) }
                )
                SmartDeckCard(
                    title = "Saved Cards",
                    subtitle = "${savedCards.size} bookmarked",
                    icon = Icons.Rounded.Bookmark,
                    accent = EmeraldPrimary,
                    modifier = Modifier.weight(1f),
                    enabled = savedCards.isNotEmpty(),
                    onClick = { onOpenDeck("Saved Flashcards", savedCards) }
                )
            }
        }

        item {
            SectionHeader(title = "Chapter Decks")
        }

        items(viewModel.chapters, key = { it.id }) { chapter ->
            val cards = viewModel.getFlashcardsForChapter(chapter.id)
            val mastered = cards.count { stats.flashcardProgress[it.id]?.status == "MASTERED" }
            val accent = chapterAccentColor(chapter.accentColor)

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenDeck("${chapter.number}: ${chapter.title}", cards) },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(1.dp)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(accent.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Style, contentDescription = null, tint = accent)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(chapter.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            "$mastered/${cards.size} mastered",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(6.dp))
                        ProgressBarLine(
                            progress = if (cards.isEmpty()) 0f else mastered.toFloat() / cards.size.toFloat(),
                            color = accent,
                            height = 5.dp
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun SmartDeckCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .clickable(enabled = enabled, onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (enabled) MaterialTheme.colorScheme.surface
            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ),
        elevation = CardDefaults.cardElevation(if (enabled) 1.dp else 0.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = if (enabled) 0.15f else 0.08f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent.copy(alpha = if (enabled) 1f else 0.5f), modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.height(10.dp))
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
