package com.biosprint.app.ui.screens.chemistry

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material.icons.rounded.PlayArrow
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.biosprint.app.ui.components.BioBadge
import com.biosprint.app.ui.components.BioCard
import com.biosprint.app.ui.components.CircularProgressRing
import com.biosprint.app.ui.components.ProgressBarLine
import com.biosprint.app.ui.components.SectionHeader
import com.biosprint.app.ui.components.tactileClickable
import com.biosprint.app.ui.theme.BioSprintTokens
import com.biosprint.app.ui.theme.TabularNumsFeature
import com.biosprint.app.ui.viewmodel.MainViewModel

@Composable
fun ChemistryHomeScreen(
    viewModel: MainViewModel,
    onSwitchToBiology: () -> Unit,
    onOpenChapter: (String) -> Unit,
    onOpenTopic: (String) -> Unit,
    onOpenBank: () -> Unit,
    onOpenDefinitions: () -> Unit,
    onOpenTricks: () -> Unit,
    onOpenDiagrams: () -> Unit,
    onOpenFlashcards: () -> Unit,
    onStartMockTest: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val t = BioSprintTokens.colors
    val settings by viewModel.settings.collectAsState()
    val stats by viewModel.stats.collectAsState()
    val repo = viewModel.chemistryRepository
    val isHindi = settings.language.contains("हिंदी") || settings.language.equals("Hindi", ignoreCase = true)

    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val chemAccent = if (t.isDark) Color(0xFF38BDF8) else Color(0xFF0284C7)
    val chemBg = if (t.isDark) Color(0x1F38BDF8) else Color(0x1A0284C7)
    val heroStart = if (t.isDark) Color(0xFF0369A1) else Color(0xFF0284C7)
    val heroEnd = if (t.isDark) Color(0xFF0C4A6E) else Color(0xFF0369A1)

    val completedCount = viewModel.chemistryCompletedCount()
    val totalTopics = repo.topics.size.coerceAtLeast(1)
    val chemProgress = completedCount.toFloat() / totalTopics.toFloat()
    val chemPercent = (chemProgress * 100).toInt()
    val firstTopic = repo.topics.firstOrNull { it.id !in stats.completedTopicIds } ?: repo.topics.firstOrNull()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(t.canvas),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = statusBarTop + 14.dp,
            bottom = navBarBottom + 48.dp
        ),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Instant Subject Switcher + Settings Icon
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 12.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(t.elevated)
                        .padding(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(36.dp)
                            .tactileClickable {
                                viewModel.updateSettings(settings.copy(selectedSubject = "BIOLOGY"))
                                onSwitchToBiology()
                            }
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color.Transparent),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isHindi) "जीव विज्ञान" else "Biology",
                            style = MaterialTheme.typography.labelLarge,
                            color = t.textSecondary
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(36.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(chemAccent),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isHindi) "रसायन विज्ञान" else "Chemistry",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (t.isDark) Color.Black else Color.White
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .tactileClickable(onClick = onOpenSettings)
                        .clip(CircleShape)
                        .background(t.card)
                        .border(BorderStroke(1.dp, t.border), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.Settings, contentDescription = "Settings", tint = t.textPrimary, modifier = Modifier.size(20.dp))
                }
            }
        }

        // Title
        item {
            Column {
                Text(
                    text = if (isHindi) "रसायन विज्ञान (कक्षा 10)" else "Class 10 Chemistry",
                    style = MaterialTheme.typography.headlineMedium,
                    color = t.textPrimary
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "CBSE NCERT · 4 Board Chapters + 1 Enrichment Module",
                    style = MaterialTheme.typography.bodySmall,
                    color = t.textSecondary
                )
            }
        }

        // Cobalt Chemistry Hero Card
        if (firstTopic != null) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .tactileClickable { onOpenTopic(firstTopic.id) }
                        .clip(RoundedCornerShape(28.dp))
                        .background(Brush.linearGradient(listOf(heroStart, heroEnd)))
                        .padding(20.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(Color.White.copy(alpha = 0.18f))
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text("CHEMISTRY SPRINT", style = MaterialTheme.typography.labelSmall, color = Color.White)
                            }
                            CircularProgressRing(
                                progress = chemProgress,
                                size = 44.dp,
                                strokeWidth = 5.dp,
                                activeColor = Color.White,
                                trackColor = Color.White.copy(alpha = 0.25f),
                                centerLabel = "$chemPercent%"
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = firstTopic.title,
                            style = MaterialTheme.typography.headlineSmall.copy(fontSize = 20.sp),
                            color = Color.White,
                            maxLines = 2
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "$completedCount/$totalTopics topics done · ${repo.bank.size} practice Qs",
                            style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = TabularNumsFeature),
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        Spacer(Modifier.height(16.dp))
                        Row(
                            modifier = Modifier
                                .height(42.dp)
                                .tactileClickable { onOpenTopic(firstTopic.id) }
                                .clip(RoundedCornerShape(999.dp))
                                .background(Color.White)
                                .padding(horizontal = 18.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color(0xFF0369A1), modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (completedCount == 0) "Start Learning" else "Continue Learning",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0369A1)
                            )
                        }
                    }
                }
            }
        }

        // 2×2 Chemistry Study Tools
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader(title = "Chemistry Tools")
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ChemToolTile("500-Q Bank", "Board pattern Qs", Icons.Outlined.Quiz, chemAccent, chemBg, Modifier.weight(1f), onOpenBank)
                    ChemToolTile("Definitions", "English – हिंदी", Icons.Outlined.MenuBook, t.accent, t.accentTint, Modifier.weight(1f), onOpenDefinitions)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ChemToolTile("Visual Lab", "pH, Reactivity & more", Icons.Outlined.Science, t.chapterViolet, t.chapterVioletBg, Modifier.weight(1f), onOpenDiagrams)
                    ChemToolTile("Memory Tricks", "Rules & mnemonics", Icons.Outlined.Lightbulb, t.chapterAmber, t.chapterAmberBg, Modifier.weight(1f), onOpenTricks)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ChemToolTile("Flashcards", "${repo.flashcards.size} active recall", Icons.Outlined.Style, chemAccent, chemBg, Modifier.weight(1f), onOpenFlashcards)
                    ChemToolTile("Mock Test", "20 timed MCQs", Icons.Outlined.Quiz, t.error, t.errorBg, Modifier.weight(1f), onStartMockTest)
                }
            }
        }

        // Chapters
        item {
            SectionHeader(title = "Chapters", subtitle = "NCERT Class 10 Chemistry")
        }

        items(repo.chapters, key = { it.id }) { chapter ->
            val chTopics = repo.getTopicsForChapter(chapter.id)
            val done = viewModel.chemistryChapterCompletedCount(chapter.id)
            val prog = if (chTopics.isEmpty()) 0f else done.toFloat() / chTopics.size.toFloat()

            BioCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 24.dp,
                onClick = { onOpenChapter(chapter.id) }
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BioBadge(
                            text = "${chapter.number} · ${chapter.badge}",
                            containerColor = if (chapter.isBoardExam) chemBg else t.chapterAmberBg,
                            contentColor = if (chapter.isBoardExam) chemAccent else t.chapterAmber
                        )
                        Text(
                            text = "$done/${chTopics.size} done",
                            style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = TabularNumsFeature),
                            color = t.textSecondary
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = if (isHindi && chapter.hindiTitle.isNotBlank()) chapter.hindiTitle else chapter.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = t.textPrimary,
                        maxLines = 2
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(chapter.subtitle, style = MaterialTheme.typography.bodySmall, color = t.textSecondary, maxLines = 2)
                    Spacer(Modifier.height(12.dp))
                    ProgressBarLine(progress = prog, color = if (chapter.isBoardExam) chemAccent else t.chapterAmber, height = 6.dp)
                }
            }
        }
    }
}

@Composable
private fun ChemToolTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    accentBg: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val t = BioSprintTokens.colors
    BioCard(modifier = modifier, cornerRadius = 22.dp, onClick = onClick) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier.size(40.dp).clip(RoundedCornerShape(14.dp)).background(accentBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.height(10.dp))
            Text(title, style = MaterialTheme.typography.titleSmall, color = t.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(2.dp))
            Text(subtitle, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Normal, color = t.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
