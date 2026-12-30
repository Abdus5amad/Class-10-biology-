package com.biosprint.app.ui.screens.profile

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.biosprint.app.ui.components.BioCard
import com.biosprint.app.ui.components.BioSprintLogo
import com.biosprint.app.ui.components.EmptyStateCard
import com.biosprint.app.ui.components.MetricCard
import com.biosprint.app.ui.components.SectionHeader
import com.biosprint.app.ui.components.tactileClickable
import com.biosprint.app.ui.theme.BioSprintTokens
import com.biosprint.app.ui.theme.TabularNumsFeature
import com.biosprint.app.ui.viewmodel.MainViewModel

@Composable
fun ProfileScreen(
    viewModel: MainViewModel,
    onOpenTopic: (String) -> Unit,
    onStartMistakeReview: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val settings by viewModel.settings.collectAsState()
    val stats by viewModel.stats.collectAsState()
    val t = BioSprintTokens.colors
    var showResetDialog by remember { mutableStateOf(false) }

    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val totalStudyMins = (stats.totalStudySeconds / 60L).toInt()
    val streakLabel = if (stats.currentStreakDays == 1) "1 day" else "${stats.currentStreakDays} days"
    val bookmarkedTopics = viewModel.allTopics.filter { it.id in stats.bookmarkedTopicIds }
    val mistakeQuestions = viewModel.allQuestions.filter { it.id in stats.mistakeQuestionIds }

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
        // Screen Title + Settings gear button
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Profile",
                    style = MaterialTheme.typography.headlineMedium,
                    color = t.textPrimary
                )
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .tactileClickable(onClick = onOpenSettings)
                        .clip(CircleShape)
                        .background(t.card)
                        .border(BorderStroke(1.dp, t.border), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Settings,
                        contentDescription = "Settings",
                        tint = t.textPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Profile Header Card
        item {
            BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BioSprintLogo(size = 56.dp)
                    Spacer(Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = settings.studentName,
                            style = MaterialTheme.typography.titleLarge,
                            color = t.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "Class 10 Science · ${settings.selectedBoard}",
                            style = MaterialTheme.typography.bodySmall,
                            color = t.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Daily Goal: ${settings.dailyGoalMinutes} min/day",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFeatureSettings = TabularNumsFeature
                            ),
                            color = t.accentLink
                        )
                    }
                }
            }
        }

        // 2×3 Progress Stat Grid
        item {
            Column {
                SectionHeader(title = "Your Progress")
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val totalScienceTopics = viewModel.allTopics.size +
                        viewModel.chemistryRepository.topics.size +
                        viewModel.physicsRepository.topics.size
                    MetricCard(
                        label = "Topics Done",
                        value = "${stats.completedTopicIds.size}/$totalScienceTopics",
                        icon = Icons.Outlined.CheckCircle,
                        accent = t.accent,
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        label = "Accuracy",
                        value = "${stats.overallAccuracy}%",
                        icon = Icons.Outlined.Quiz,
                        accent = t.chapterSky,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MetricCard(
                        label = "Mastered Cards",
                        value = "${stats.masteredFlashcardCount}",
                        icon = Icons.Outlined.Style,
                        accent = t.chapterViolet,
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        label = "Streak",
                        value = streakLabel,
                        icon = Icons.Outlined.LocalFireDepartment,
                        accent = t.chapterAmber,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MetricCard(
                        label = "Q Attempted",
                        value = "${stats.totalQuestionsAttempted}",
                        icon = Icons.Outlined.Quiz,
                        accent = t.chapterEmerald,
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        label = "Study Time",
                        value = "${totalStudyMins}m",
                        icon = Icons.Outlined.Schedule,
                        accent = t.chapterSky,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Theme Switcher (AMOLED Dark / Warm Light / System)
        item {
            BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(t.accentTint),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DarkMode,
                                contentDescription = null,
                                tint = t.accent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Appearance",
                                style = MaterialTheme.typography.titleMedium,
                                color = t.textPrimary
                            )
                            Text(
                                text = "AMOLED Dark or Warm Light reading mode",
                                style = MaterialTheme.typography.bodySmall,
                                color = t.textSecondary
                            )
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(999.dp))
                            .background(t.elevated)
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf("DARK" to "Dark", "LIGHT" to "Warm Light", "SYSTEM" to "System").forEach { (mode, label) ->
                            val selected = settings.themeMode == mode
                            val bg by animateColorAsState(
                                targetValue = if (selected) t.accent else t.elevated,
                                animationSpec = tween(200),
                                label = "theme_chip_bg"
                            )
                            val fg by animateColorAsState(
                                targetValue = if (selected) {
                                    if (t.isDark) androidx.compose.ui.graphics.Color.Black else androidx.compose.ui.graphics.Color.White
                                } else t.textSecondary,
                                animationSpec = tween(200),
                                label = "theme_chip_fg"
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .tactileClickable { viewModel.updateSettings(settings.copy(themeMode = mode)) }
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(bg),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = fg,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }
        }

        // Mistake Notebook
        item {
            Column {
                SectionHeader(
                    title = "Mistake Notebook (${mistakeQuestions.size})",
                    subtitle = "Incorrect answers saved automatically",
                    actionLabel = if (mistakeQuestions.isNotEmpty()) "Review" else null,
                    onAction = if (mistakeQuestions.isNotEmpty()) onStartMistakeReview else null
                )
                Spacer(Modifier.height(12.dp))
                if (mistakeQuestions.isEmpty()) {
                    EmptyStateCard(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "No mistakes yet",
                        message = "Wrong quiz answers will appear here automatically for quick revision."
                    )
                } else {
                    BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp) {
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                            mistakeQuestions.take(5).forEachIndexed { idx, q ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(t.errorBg),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.ErrorOutline,
                                            contentDescription = null,
                                            tint = t.error,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = q.prompt,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = t.textPrimary
                                        )
                                        Spacer(Modifier.height(3.dp))
                                        Text(
                                            text = "Correct: ${q.answer}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = t.accentLink,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                                if (idx < mistakeQuestions.take(5).lastIndex) {
                                    HorizontalDivider(thickness = 1.dp, color = t.divider)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bookmarked Topics
        item {
            Column {
                SectionHeader(title = "Bookmarked Topics (${bookmarkedTopics.size})")
                Spacer(Modifier.height(12.dp))
                if (bookmarkedTopics.isEmpty()) {
                    EmptyStateCard(
                        icon = Icons.Outlined.BookmarkBorder,
                        title = "No bookmarks yet",
                        message = "Tap the bookmark icon on any Quick Notes topic to save it here for offline revision."
                    )
                } else {
                    BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp) {
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                            bookmarkedTopics.forEachIndexed { idx, topic ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .tactileClickable { onOpenTopic(topic.id) },
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.BookmarkBorder,
                                        contentDescription = null,
                                        tint = t.chapterAmber,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Text(
                                        text = topic.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = t.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Icon(
                                        imageVector = Icons.Outlined.ChevronRight,
                                        contentDescription = null,
                                        tint = t.textTertiary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                if (idx < bookmarkedTopics.lastIndex) {
                                    HorizontalDivider(thickness = 1.dp, color = t.divider)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Reset Progress
        item {
            BioCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 22.dp,
                containerColor = t.errorBg,
                borderColor = t.error.copy(alpha = if (t.isDark) 0.28f else 0.20f),
                onClick = { showResetDialog = true }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = null,
                        tint = t.error,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Reset Study Progress",
                            style = MaterialTheme.typography.titleSmall,
                            color = t.error
                        )
                        Text(
                            text = "Clear completed topics, scores, flashcards & mistakes",
                            style = MaterialTheme.typography.bodySmall,
                            color = t.textSecondary
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "SciSprint · Developed by Abdus Samad · BootScreen Labs",
                style = MaterialTheme.typography.labelSmall,
                color = t.textTertiary,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = t.card,
            titleContentColor = t.textPrimary,
            textContentColor = t.textSecondary,
            title = { Text("Reset all progress?") },
            text = { Text("This clears completed topics, flashcard mastery, quiz history, bookmarks, and your mistake notebook. This cannot be undone.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.resetAllProgress()
                        showResetDialog = false
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = t.error)
                ) { Text("Reset") }
            },
            dismissButton = {
                TextButton(
                    onClick = { showResetDialog = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = t.textSecondary)
                ) { Text("Cancel") }
            }
        )
    }
}
