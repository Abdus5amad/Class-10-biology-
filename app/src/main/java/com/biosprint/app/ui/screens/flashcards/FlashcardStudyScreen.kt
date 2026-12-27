package com.biosprint.app.ui.screens.flashcards

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.biosprint.app.ui.components.BioBadge
import com.biosprint.app.ui.components.ProgressBarLine
import com.biosprint.app.ui.components.tactileClickable
import com.biosprint.app.ui.theme.BioSprintTokens
import com.biosprint.app.ui.theme.TabularNumsFeature
import com.biosprint.app.ui.viewmodel.MainViewModel

@Composable
fun FlashcardStudyScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val deckPair by viewModel.activeFlashcardDeck.collectAsState()
    val settings by viewModel.settings.collectAsState()
    val stats by viewModel.stats.collectAsState()
    val t = BioSprintTokens.colors
    val isHindi = settings.language.equals("Hindi", ignoreCase = true)

    val title = deckPair?.first ?: (if (isHindi) "फ़्लैशकार्ड्स" else "Flashcards")
    val cards = deckPair?.second.orEmpty()

    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    var currentIndex by remember { mutableIntStateOf(0) }
    var isFlipped by remember { mutableStateOf(false) }
    var knowCount by remember { mutableIntStateOf(0) }
    var reviewCount by remember { mutableIntStateOf(0) }

    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing),
        label = "flashcard_flip"
    )

    val invertedBg = if (t.isDark) Color.White else Color(0xFF18181B)
    val invertedFg = if (t.isDark) Color.Black else Color.White
    val card = cards.getOrNull(currentIndex)
    val isBookmarked = card != null && stats.flashcardProgress[card.id]?.isBookmarked == true

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(t.canvas)
            .padding(
                start = 20.dp,
                end = 20.dp,
                top = statusBarTop + 12.dp,
                bottom = navBarBottom + 20.dp
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Minimalist Top Bar: close (×), centered counter + slim 6dp progress bar, bookmark icon
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .tactileClickable(onClick = onBack)
                    .clip(CircleShape)
                    .background(t.card)
                    .border(BorderStroke(1.dp, t.border), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Close",
                    tint = t.textPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (currentIndex < cards.size) "${currentIndex + 1} / ${cards.size}" else "Done",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFeatureSettings = TabularNumsFeature
                    ),
                    color = t.textPrimary,
                    maxLines = 1,
                    softWrap = false
                )
                Spacer(Modifier.height(6.dp))
                val progress = if (cards.isEmpty()) 0f
                else (currentIndex + if (currentIndex < cards.size) 1 else 0).toFloat() / cards.size.toFloat()
                ProgressBarLine(progress = progress, color = t.accent, height = 6.dp)
            }

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .tactileClickable(enabled = card != null) {
                        card?.let { viewModel.toggleFlashcardBookmark(it.id) }
                    }
                    .clip(CircleShape)
                    .background(if (isBookmarked) t.accentTint else t.card)
                    .border(BorderStroke(1.dp, if (isBookmarked) t.accent else t.border), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = "Save Card",
                    tint = if (isBookmarked) t.accent else t.textPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        if (cards.isEmpty()) {
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Text("No flashcards in this deck.", color = t.textSecondary)
            }
        } else if (currentIndex >= cards.size) {
            // Completion Summary
            Spacer(Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(t.accentTint),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = t.accent,
                    modifier = Modifier.size(40.dp)
                )
            }
            Spacer(Modifier.height(20.dp))
            Text(
                text = "Deck Completed!",
                style = MaterialTheme.typography.headlineMedium,
                color = t.textPrimary
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Got It: $knowCount  ·  Need Revision: $reviewCount",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFeatureSettings = TabularNumsFeature
                ),
                color = t.textSecondary
            )
            Spacer(Modifier.height(32.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .tactileClickable {
                        currentIndex = 0
                        isFlipped = false
                        knowCount = 0
                        reviewCount = 0
                    }
                    .clip(RoundedCornerShape(999.dp))
                    .background(invertedBg),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Replay, contentDescription = null, tint = invertedFg, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Practice Again", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = invertedFg)
            }
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .tactileClickable(onClick = onBack)
                    .clip(RoundedCornerShape(999.dp))
                    .background(t.card)
                    .border(BorderStroke(1.dp, t.border), RoundedCornerShape(999.dp)),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Back to Flashcards", style = MaterialTheme.typography.labelLarge, color = t.textPrimary)
            }
            Spacer(Modifier.weight(1f))
        } else {
            val activeCard = cards[currentIndex]
            val chapterTitle = viewModel.getChapter(activeCard.chapterId)?.title ?: title

            Spacer(Modifier.height(28.dp))

            // Hero 3D Flip Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .heightIn(min = 360.dp)
                    .graphicsLayer {
                        rotationY = rotation
                        cameraDistance = 12f * density
                    }
                    .tactileClickable { isFlipped = !isFlipped }
                    .clip(RoundedCornerShape(28.dp))
                    .background(t.card)
                    .border(
                        BorderStroke(1.dp, if (rotation > 90f) t.accent.copy(alpha = 0.4f) else t.border),
                        RoundedCornerShape(28.dp)
                    )
                    .padding(24.dp)
            ) {
                if (rotation <= 90f) {
                    // Front — Question
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
                            BioBadge(
                                text = if (isHindi) "प्रश्न · $chapterTitle" else "QUESTION · $chapterTitle",
                                containerColor = t.elevated,
                                contentColor = t.textSecondary
                            )
                        }

                        Text(
                            text = activeCard.front,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontSize = 21.sp,
                                lineHeight = 29.sp
                            ),
                            fontWeight = FontWeight.SemiBold,
                            color = t.textPrimary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.TouchApp,
                                contentDescription = null,
                                tint = t.textTertiary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (isHindi) "उत्तर देखने के लिए कार्ड पर टैप करें" else "Tap card to reveal answer",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Normal,
                                color = t.textTertiary
                            )
                        }
                    }
                } else {
                    // Back — Answer
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer { rotationY = 180f },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
                            BioBadge(
                                text = if (isHindi) "उत्तर" else "ANSWER",
                                containerColor = t.accentTint,
                                contentColor = t.accentLink
                            )
                        }

                        Text(
                            text = activeCard.back,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontSize = 19.sp,
                                lineHeight = 28.sp
                            ),
                            fontWeight = FontWeight.SemiBold,
                            color = t.textPrimary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )

                        Text(
                            text = "NCERT Class 10 · $chapterTitle",
                            style = MaterialTheme.typography.labelSmall,
                            color = t.textTertiary
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            // Spaced-Repetition Action Dock
            AnimatedContent(
                targetState = isFlipped,
                transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
                label = "action_dock"
            ) { flipped ->
                if (!flipped) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .tactileClickable { isFlipped = true }
                            .clip(RoundedCornerShape(999.dp))
                            .background(invertedBg),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isHindi) "उत्तर देखें" else "Show Answer",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = invertedFg
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .tactileClickable {
                                    viewModel.updateFlashcardProgress(activeCard.id, knowIt = false)
                                    reviewCount++
                                    isFlipped = false
                                    currentIndex++
                                }
                                .clip(RoundedCornerShape(999.dp))
                                .background(t.errorBg)
                                .border(BorderStroke(1.dp, t.error.copy(alpha = 0.55f)), RoundedCornerShape(999.dp)),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isHindi) "दोहराना है" else "Need Revision",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = t.error,
                                maxLines = 1,
                                softWrap = false
                            )
                        }

                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .tactileClickable {
                                    viewModel.updateFlashcardProgress(activeCard.id, knowIt = true)
                                    knowCount++
                                    isFlipped = false
                                    currentIndex++
                                }
                                .clip(RoundedCornerShape(999.dp))
                                .background(t.accent),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = if (t.isDark) Color.Black else Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (isHindi) "याद है" else "Got It",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (t.isDark) Color.Black else Color.White,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }
    }
}
