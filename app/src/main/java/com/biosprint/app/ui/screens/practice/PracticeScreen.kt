package com.biosprint.app.ui.screens.practice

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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.biosprint.app.ui.components.BioBadge
import com.biosprint.app.ui.components.SectionHeader
import com.biosprint.app.ui.components.chapterAccentColor
import com.biosprint.app.ui.theme.CoralError
import com.biosprint.app.ui.theme.EmeraldDark
import com.biosprint.app.ui.theme.EmeraldPrimary
import com.biosprint.app.ui.theme.SkyInfo
import com.biosprint.app.ui.theme.VioletAccent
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

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text("Practice & Tests", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text(
                    "Timed mock exams, chapter quizzes & exam booster",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Full Syllabus Timed Mock Test
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Brush.linearGradient(listOf(SkyInfo, Color(0xFF195891))))
                    .clickable { onStartFullMock() }
                    .padding(20.dp)
            ) {
                Column {
                    BioBadge(
                        text = "TIMED MOCK EXAM",
                        containerColor = Color.White.copy(alpha = 0.2f),
                        contentColor = Color.White
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "Full Syllabus Biology Mock Test",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "20 mixed MCQs · 20 minutes · Instant score, accuracy & weak topics",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = onStartFullMock,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = SkyInfo),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.Timer, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Start Mock Test", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Booster & Mistake Review
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onOpenExamBooster() },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Box(
                            modifier = Modifier.size(38.dp).clip(CircleShape).background(VioletAccent.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = VioletAccent)
                        }
                        Spacer(Modifier.height(10.dp))
                        Text("Exam Booster", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("Differences & Q&A", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                val hasMistakes = stats.mistakeQuestionIds.isNotEmpty()
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(enabled = hasMistakes) { onStartMistakeReview() },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Box(
                            modifier = Modifier.size(38.dp).clip(CircleShape).background(CoralError.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = CoralError)
                        }
                        Spacer(Modifier.height(10.dp))
                        Text("Retry Mistakes", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("${stats.mistakeQuestionIds.size} saved wrong Qs", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        // Chapter-wise Tests
        item { SectionHeader(title = "Chapter-wise Tests") }

        items(viewModel.chapters, key = { it.id }) { chapter ->
            val accent = chapterAccentColor(chapter.accentColor)
            val mcqCount = viewModel.getTopicsForChapter(chapter.id).flatMap { it.questions }.count { it.options.isNotEmpty() }
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onStartChapterQuiz(chapter.id) },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(1.dp)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)).background(accent.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Quiz, contentDescription = null, tint = accent)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(chapter.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("$mcqCount MCQs · Timed 10 min", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Icon(Icons.Rounded.ChevronRight, contentDescription = null)
                }
            }
        }

        // Recent Test History
        if (stats.testResults.isNotEmpty()) {
            item { SectionHeader(title = "Recent Test Results") }
            items(stats.testResults.take(5)) { res ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(res.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                "${res.correctCount}/${res.totalQuestions} correct · ${res.timeTakenSeconds}s",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        BioBadge(
                            text = "${res.accuracyPercent}%",
                            containerColor = if (res.accuracyPercent >= 70) EmeraldPrimary.copy(alpha = 0.15f) else CoralError.copy(alpha = 0.15f),
                            contentColor = if (res.accuracyPercent >= 70) EmeraldDark else CoralError
                        )
                    }
                }
            }
        }
    }
}
