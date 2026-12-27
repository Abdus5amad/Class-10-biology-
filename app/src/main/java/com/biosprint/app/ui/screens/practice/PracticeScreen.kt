package com.biosprint.app.ui.screens.practice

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.biosprint.app.ui.components.BioBadge
import com.biosprint.app.ui.components.BioCard
import com.biosprint.app.ui.components.SectionHeader
import com.biosprint.app.ui.components.chapterAccentPair
import com.biosprint.app.ui.components.tactileClickable
import com.biosprint.app.ui.theme.BioSprintTokens
import com.biosprint.app.ui.theme.TabularNumsFeature
import com.biosprint.app.ui.viewmodel.MainViewModel

@Composable
fun PracticeScreen(
    viewModel: MainViewModel,
    onStartFullMock: () -> Unit,
    onStartChapterQuiz: (String) -> Unit,
    onStartMistakeReview: () -> Unit,
    onOpenExamBooster: () -> Unit
) {
    val stats by viewModel.stats.collectAsState()
    val t = BioSprintTokens.colors
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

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
                    text = "Practice & Tests",
                    style = MaterialTheme.typography.headlineMedium,
                    color = t.textPrimary
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Timed mock exams, chapter quizzes & exam booster",
                    style = MaterialTheme.typography.bodySmall,
                    color = t.textSecondary
                )
            }
        }

        // Theme-aware Full Syllabus Biology Mock Test Hero Card
        item {
            val shape = RoundedCornerShape(28.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .tactileClickable { onStartFullMock() }
                    .clip(shape)
                    .background(Brush.linearGradient(listOf(t.mockStart, t.mockEnd)), shape)
                    .then(
                        if (t.mockBorder.alpha > 0f) {
                            Modifier.border(BorderStroke(1.dp, t.mockBorder), shape)
                        } else Modifier
                    )
                    .padding(20.dp)
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color.White.copy(alpha = 0.16f))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "TIMED MOCK EXAM",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = "Full Syllabus Biology Mock Test",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "20 mixed MCQs · 20 min · Score, accuracy & weak topics",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFeatureSettings = TabularNumsFeature
                        ),
                        color = Color.White.copy(alpha = 0.85f)
                    )
                    Spacer(Modifier.height(18.dp))
                    Row(
                        modifier = Modifier
                            .tactileClickable { onStartFullMock() }
                            .height(44.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(t.mockCtaBg)
                            .padding(horizontal = 18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Timer,
                            contentDescription = null,
                            tint = t.mockCtaText,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Start Mock Test",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = t.mockCtaText,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }

        // Balanced 2-column action row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BioCard(
                    modifier = Modifier.weight(1f),
                    cornerRadius = 22.dp,
                    onClick = onOpenExamBooster
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(t.chapterVioletBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AutoAwesome,
                                contentDescription = null,
                                tint = t.chapterViolet,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = "Exam Booster",
                            style = MaterialTheme.typography.titleSmall,
                            color = t.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "Differences & Q&A",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Normal,
                            color = t.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                val hasMistakes = stats.mistakeQuestionIds.isNotEmpty()
                BioCard(
                    modifier = Modifier.weight(1f),
                    cornerRadius = 22.dp,
                    containerColor = if (hasMistakes) t.card else t.elevated.copy(alpha = 0.65f),
                    onClick = if (hasMistakes) onStartMistakeReview else null
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (hasMistakes) t.errorBg else t.elevated),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ErrorOutline,
                                contentDescription = null,
                                tint = if (hasMistakes) t.error else t.textTertiary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = "Retry Mistakes",
                            style = MaterialTheme.typography.titleSmall,
                            color = if (hasMistakes) t.textPrimary else t.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "${stats.mistakeQuestionIds.size} saved wrong Qs",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFeatureSettings = TabularNumsFeature
                            ),
                            fontWeight = FontWeight.Normal,
                            color = if (hasMistakes) t.textSecondary else t.textTertiary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Chapter-wise Tests
        item { SectionHeader(title = "Chapter-wise Tests") }

        items(viewModel.chapters, key = { it.id }) { chapter ->
            val (accent, accentBg) = chapterAccentPair(chapter.accentColor)
            val mcqCount = viewModel.getTopicsForChapter(chapter.id).flatMap { it.questions }.count { it.options.isNotEmpty() }

            BioCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 22.dp,
                onClick = { onStartChapterQuiz(chapter.id) }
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
                            imageVector = Icons.Outlined.Quiz,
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
                            text = "$mcqCount MCQs · Timed 10 min",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFeatureSettings = TabularNumsFeature
                            ),
                            color = t.textSecondary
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

        // Recent Test History
        if (stats.testResults.isNotEmpty()) {
            item { SectionHeader(title = "Recent Test Results") }
            items(stats.testResults.take(5)) { res ->
                BioCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 20.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                            Text(
                                text = res.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = t.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "${res.correctCount}/${res.totalQuestions} correct · ${res.timeTakenSeconds}s",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFeatureSettings = TabularNumsFeature
                                ),
                                color = t.textSecondary
                            )
                        }
                        val passed = res.accuracyPercent >= 70
                        BioBadge(
                            text = "${res.accuracyPercent}%",
                            containerColor = if (passed) t.accentTint else t.errorBg,
                            contentColor = if (passed) t.accentLink else t.error
                        )
                    }
                }
            }
        }
    }
}
