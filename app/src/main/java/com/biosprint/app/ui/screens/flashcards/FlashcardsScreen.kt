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
import com.biosprint.app.ui.components.chapterAccentPair
import com.biosprint.app.ui.theme.BioSprintTokens
import com.biosprint.app.ui.theme.TabularNumsFeature
import com.biosprint.app.ui.viewmodel.MainViewModel

@Composable
fun FlashcardsScreen(
    viewModel: MainViewModel,
    onOpenDeck: (title: String, cards: List<Flashcard>) -> Unit
) {
    val stats by viewModel.stats.collectAsState()
    val t = BioSprintTokens.colors
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val allCards = viewModel.allFlashcards
    val masteredCount = stats.masteredFlashcardCount
    val masteryPercent = if (allCards.isEmpty()) 0 else (masteredCount * 100 / allCards.size)
    val difficultCards = allCards.filter { it.id in stats.difficultFlashcardIds }
    val savedCards = allCards.filter { it.id in stats.bookmarkedFlashcardIds }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(t.canvas),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = statusBarTop + 16.dp,
            bottom = navBarBottom + 100.dp
        ),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Flashcards",
                    style = MaterialTheme.typography.headlineMedium,
                    color = t.textPrimary
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Active recall · $masteredCount/${allCards.size} mastered",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFeatureSettings = TabularNumsFeature
                    ),
                    color = t.textSecondary
                )
            }
        }

        // Clean Primary Mastery Progress Card
        item {
            BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Mastery Progress",
                                style = MaterialTheme.typography.titleMedium,
                                color = t.textPrimary
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "Spaced repetition recall",
                                style = MaterialTheme.typography.bodySmall,
                                color = t.textSecondary
                            )
                        }
                        Text(
                            text = "$masteryPercent%",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontSize = 26.sp,
                                fontFeatureSettings = TabularNumsFeature
                            ),
                            fontWeight = FontWeight.Bold,
                            color = t.accentLink
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    ProgressBarLine(
                        progress = if (allCards.isEmpty()) 0f else masteredCount.toFloat() / allCards.size.toFloat(),
                        color = t.accent,
                        height = 6.dp
                    )
                }
            }
        }

        // 2×2 Smart Deck Grid with uniform 40dp rounded-square icon tiles
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SmartDeckCard(
                        title = "Daily 10 Challenge",
                        subtitle = "Mixed revision",
                        icon = Icons.Outlined.Bolt,
                        accent = t.chapterAmber,
                        accentBg = t.chapterAmberBg,
                        modifier = Modifier.weight(1f),
                        onClick = { onOpenDeck("Daily 10-Card Challenge", allCards.shuffled().take(10)) }
                    )
                    SmartDeckCard(
                        title = "Random Revision",
                        subtitle = "All ${allCards.size} cards",
                        icon = Icons.Outlined.Shuffle,
                        accent = t.chapterSky,
                        accentBg = t.chapterSkyBg,
                        modifier = Modifier.weight(1f),
                        onClick = { onOpenDeck("Random Revision", allCards.shuffled()) }
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SmartDeckCard(
                        title = "Need Revision",
                        subtitle = "${difficultCards.size} cards",
                        icon = Icons.Outlined.PriorityHigh,
                        accent = t.error,
                        accentBg = t.errorBg,
                        modifier = Modifier.weight(1f),
                        enabled = difficultCards.isNotEmpty(),
                        onClick = { onOpenDeck("Difficult Cards", difficultCards) }
                    )
                    SmartDeckCard(
                        title = "Saved Cards",
                        subtitle = "${savedCards.size} bookmarked",
                        icon = Icons.Outlined.BookmarkBorder,
                        accent = t.chapterEmerald,
                        accentBg = t.chapterEmeraldBg,
                        modifier = Modifier.weight(1f),
                        enabled = savedCards.isNotEmpty(),
                        onClick = { onOpenDeck("Saved Flashcards", savedCards) }
                    )
                }
            }
        }

        item {
            SectionHeader(title = "Chapter Decks")
        }

        items(viewModel.chapters, key = { it.id }) { chapter ->
            val cards = viewModel.getFlashcardsForChapter(chapter.id)
            val mastered = cards.count { stats.flashcardProgress[it.id]?.status == "MASTERED" }
            val (accent, accentBg) = chapterAccentPair(chapter.accentColor)

            BioCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 22.dp,
                onClick = { onOpenDeck("${chapter.number}: ${chapter.title}", cards) }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(accentBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Style,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = chapter.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = t.textPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "$mastered/${cards.size} mastered",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFeatureSettings = TabularNumsFeature
                            ),
                            color = t.textSecondary
                        )
                        Spacer(Modifier.height(8.dp))
                        ProgressBarLine(
                            progress = if (cards.isEmpty()) 0f else mastered.toFloat() / cards.size.toFloat(),
                            color = accent,
                            height = 6.dp
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Outlined.ChevronRight,
                        contentDescription = null,
                        tint = t.textTertiary,
                        modifier = Modifier.size(20.dp)
                    )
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
    accentBg: Color,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val t = BioSprintTokens.colors
    BioCard(
        modifier = modifier,
        cornerRadius = 22.dp,
        containerColor = if (enabled) t.card else t.elevated.copy(alpha = 0.65f),
        onClick = if (enabled) onClick else null
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (enabled) accentBg else t.elevated),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = if (enabled) accent else t.textTertiary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = if (enabled) t.textPrimary else t.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFeatureSettings = TabularNumsFeature
                ),
                fontWeight = FontWeight.Normal,
                color = if (enabled) t.textSecondary else t.textTertiary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
