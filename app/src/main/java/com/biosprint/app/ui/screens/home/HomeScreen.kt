package com.biosprint.app.ui.screens.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Schema
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material.icons.rounded.LocalFireDepartment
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
import com.biosprint.app.ui.components.BioCard
import com.biosprint.app.ui.components.CircularProgressRing
import com.biosprint.app.ui.components.ProgressBarLine
import com.biosprint.app.ui.components.SectionHeader
import com.biosprint.app.ui.components.SubjectSelector
import com.biosprint.app.ui.components.chapterAccentPair
import com.biosprint.app.ui.components.tactileClickable
import com.biosprint.app.ui.theme.BioSprintStrings
import com.biosprint.app.ui.theme.BioSprintTokens
import com.biosprint.app.ui.theme.TabularNumsFeature
import com.biosprint.app.ui.viewmodel.MainViewModel
import java.util.Calendar

@Composable
fun HomeScreen(
    viewModel: MainViewModel,
    onOpenChapter: (String) -> Unit,
    onOpenTopic: (String) -> Unit,
    onOpenQuickNotes: () -> Unit,
    onOpenFlashcards: () -> Unit,
    onStartDailyChallenge: () -> Unit,
    onOpenPractice: () -> Unit,
    onOpenExamBooster: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenPyqBank: () -> Unit,
    onOpenDefinitions: () -> Unit,
    onOpenDiagrams: () -> Unit,
    onOpenMemoryTricks: () -> Unit,
    onOpenHandwrittenNotes: () -> Unit,
    onOpenOmrPractice: () -> Unit,
    onOpenFormulaBank: () -> Unit,
    onOpenChemistry: () -> Unit,
    onOpenPhysics: () -> Unit,
    onStartFullScienceMock: () -> Unit,
    onOpenAiSuite: () -> Unit
) {
    val settings by viewModel.settings.collectAsState()
    val stats by viewModel.stats.collectAsState()
    val t = BioSprintTokens.colors
    val s = BioSprintStrings.current

    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val greeting = when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
        in 0..11 -> s.greetingMorning
        in 12..16 -> s.greetingAfternoon
        else -> s.greetingEvening
    }
    val isHindi = s.isHindi

    val totalBioTopics = viewModel.allTopics.size
    val totalChemTopics = viewModel.chemistryRepository.topics.size
    val totalPhysTopics = viewModel.physicsRepository.topics.size
    val totalTopics = (totalBioTopics + totalChemTopics + totalPhysTopics).coerceAtLeast(1)
    val bioDone = viewModel.allTopics.count { it.id in stats.completedTopicIds }
    val chemDone = viewModel.chemistryCompletedCount()
    val physDone = viewModel.physicsCompletedCount()
    val completedTopics = bioDone + chemDone + physDone
    val overallProgress = completedTopics.toFloat() / totalTopics.toFloat()

    val todayMinutes = (stats.todayStudySeconds / 60L).toInt()
    val goalProgress = (todayMinutes.toFloat() / settings.dailyGoalMinutes.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)

    val continueTopic = stats.lastStudyTopicId?.let { viewModel.getTopicLocalized(it, isHindi) }
        ?: viewModel.getAllTopicsLocalized(isHindi).firstOrNull()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(t.canvas),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = statusBarTop + 16.dp,
            bottom = navBarBottom + 112.dp
        ),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        // Header — full width greeting (never truncated) + Settings gear icon
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                        text = "$greeting,",
                        style = MaterialTheme.typography.bodyMedium,
                        color = t.textSecondary,
                        maxLines = 1,
                        softWrap = false
                    )
                    Text(
                        text = settings.studentName,
                        style = MaterialTheme.typography.headlineMedium,
                        color = t.textPrimary,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = if (isHindi) "कक्षा 10 विज्ञान · ${settings.selectedBoard}" else "Class 10 Science · ${settings.selectedBoard}",
                        style = MaterialTheme.typography.bodySmall,
                        color = t.textSecondary,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Box(
                    modifier = Modifier
                        .size(42.dp)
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

        // SCIENCE LANDING — 3 Prominent Independent Subject Cards (no duplicate selector!)
        item {
            val bioPct = viewModel.biologyCompletionPercent()
            val chemPct = viewModel.chemistryCompletionPercent()
            val physPct = viewModel.physicsCompletionPercent()
            val chemAccent = if (t.isDark) Color(0xFF38BDF8) else Color(0xFF0284C7)
            val chemBg = if (t.isDark) Color(0x1F38BDF8) else Color(0x1A0284C7)
            val physAccent = if (t.isDark) Color(0xFF818CF8) else Color(0xFF4F46E5)
            val physBg = if (t.isDark) Color(0x1F818CF8) else Color(0x1A4F46E5)
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = if (isHindi) "अपना विषय चुनें" else "CHOOSE YOUR SUBJECT",
                    style = MaterialTheme.typography.labelSmall,
                    color = t.textTertiary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    BioCard(
                        modifier = Modifier.weight(1f),
                        cornerRadius = 22.dp,
                        containerColor = t.accentTint,
                        borderColor = t.accent.copy(alpha = 0.45f),
                        onClick = {
                            viewModel.updateSettings(settings.copy(selectedSubject = "BIOLOGY"))
                            onOpenQuickNotes()
                        }
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Box(modifier = Modifier.size(36.dp).clip(RoundedCornerShape(12.dp)).background(t.accent), contentAlignment = Alignment.Center) {
                                Icon(Icons.Outlined.MenuBook, "Biology", tint = if (t.isDark) Color.Black else Color.White, modifier = Modifier.size(19.dp))
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(if (isHindi) "जीव विज्ञान" else "Biology", style = MaterialTheme.typography.titleSmall, color = t.textPrimary, maxLines = 1)
                            Text(
                                if (isHindi) "$bioDone/$totalBioTopics · $bioPct%" else "$bioDone/$totalBioTopics · $bioPct%",
                                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = TabularNumsFeature),
                                color = t.accentLink,
                                maxLines = 1
                            )
                        }
                    }
                    BioCard(
                        modifier = Modifier.weight(1f),
                        cornerRadius = 22.dp,
                        containerColor = chemBg,
                        borderColor = chemAccent.copy(alpha = 0.45f),
                        onClick = {
                            viewModel.updateSettings(settings.copy(selectedSubject = "CHEMISTRY"))
                            onOpenChemistry()
                        }
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Box(modifier = Modifier.size(36.dp).clip(RoundedCornerShape(12.dp)).background(chemAccent), contentAlignment = Alignment.Center) {
                                Icon(Icons.Outlined.Science, "Chemistry", tint = if (t.isDark) Color.Black else Color.White, modifier = Modifier.size(19.dp))
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(if (isHindi) "रसायन" else "Chemistry", style = MaterialTheme.typography.titleSmall, color = t.textPrimary, maxLines = 1)
                            Text(
                                if (isHindi) "$chemDone/$totalChemTopics · $chemPct%" else "$chemDone/$totalChemTopics · $chemPct%",
                                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = TabularNumsFeature),
                                color = chemAccent,
                                maxLines = 1
                            )
                        }
                    }
                    BioCard(
                        modifier = Modifier.weight(1f),
                        cornerRadius = 22.dp,
                        containerColor = physBg,
                        borderColor = physAccent.copy(alpha = 0.45f),
                        onClick = {
                            viewModel.updateSettings(settings.copy(selectedSubject = "PHYSICS"))
                            onOpenPhysics()
                        }
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Box(modifier = Modifier.size(36.dp).clip(RoundedCornerShape(12.dp)).background(physAccent), contentAlignment = Alignment.Center) {
                                Icon(Icons.Outlined.Bolt, "Physics", tint = if (t.isDark) Color.Black else Color.White, modifier = Modifier.size(19.dp))
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(if (isHindi) "भौतिक" else "Physics", style = MaterialTheme.typography.titleSmall, color = t.textPrimary, maxLines = 1)
                            Text(
                                if (isHindi) "$physDone/$totalPhysTopics · $physPct%" else "$physDone/$totalPhysTopics · $physPct%",
                                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = TabularNumsFeature),
                                color = physAccent,
                                maxLines = 1
                            )
                        }
                    }
                }
                // Combined Science Mock Test quick launch bar
                BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp, onClick = onStartFullScienceMock) {
                    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                if (isHindi) "पूर्ण विज्ञान मॉक टेस्ट" else "Full Science Mock Test",
                                style = MaterialTheme.typography.titleSmall,
                                color = t.textPrimary,
                                maxLines = 1
                            )
                            Text(
                                if (isHindi) "जीव + रसायन + भौतिक · 20 प्रश्न · 20 मिनट" else "Bio + Chem + Phys · 20 mixed MCQs · 20 min",
                                style = MaterialTheme.typography.labelSmall,
                                color = t.textSecondary,
                                maxLines = 1
                            )
                        }
                        Icon(Icons.Outlined.ChevronRight, null, tint = t.accent, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }

        // Hero Continue Learning Card
        if (continueTopic != null) {
            item {
                val chapter = viewModel.getChapter(continueTopic.chapterId)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .tactileClickable { onOpenTopic(continueTopic.id) }
                        .clip(RoundedCornerShape(28.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(t.heroStart, t.heroEnd)
                            )
                        )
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
                                Text(
                                    text = "CONTINUE LEARNING",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(Color.White.copy(alpha = 0.18f))
                                    .padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalFireDepartment,
                                    contentDescription = "Streak",
                                    tint = Color(0xFFFDE047),
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "${stats.currentStreakDays}d streak",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFeatureSettings = TabularNumsFeature
                                    ),
                                    color = Color.White,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }

                        Spacer(Modifier.height(16.dp))
                        Text(
                            text = chapter?.let { "${it.number}: ${it.title}" } ?: "Class 10 Biology",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.84f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = continueTopic.title,
                            style = MaterialTheme.typography.headlineSmall.copy(fontSize = 21.sp, lineHeight = 26.sp),
                            color = Color.White,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(Modifier.height(18.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "${continueTopic.readingTime} · ${continueTopic.questions.size} Qs",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFeatureSettings = TabularNumsFeature
                                ),
                                color = Color.White.copy(alpha = 0.88f),
                                maxLines = 1,
                                softWrap = false
                            )
                            Row(
                                modifier = Modifier
                                    .tactileClickable { onOpenTopic(continueTopic.id) }
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(t.heroCtaBg)
                                    .padding(horizontal = 18.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    tint = t.heroCtaText,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "Resume",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = t.heroCtaText,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }
        }

        // Daily Goal & Syllabus Cards — identical height, clean single-line counters
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BioCard(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    cornerRadius = 24.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressRing(
                            progress = goalProgress,
                            size = 44.dp,
                            strokeWidth = 5.dp,
                            activeColor = t.chapterAmber,
                            centerLabel = "${(goalProgress * 100).toInt()}%"
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = s.dailyGoal,
                                style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.5.sp),
                                color = t.textPrimary,
                                maxLines = 1,
                                softWrap = false
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "$todayMinutes/${settings.dailyGoalMinutes} min",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontSize = 11.5.sp,
                                    fontFeatureSettings = TabularNumsFeature
                                ),
                                fontWeight = FontWeight.Medium,
                                color = t.textSecondary,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }

                BioCard(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    cornerRadius = 24.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressRing(
                            progress = overallProgress,
                            size = 44.dp,
                            strokeWidth = 5.dp,
                            activeColor = t.accent,
                            centerLabel = "${(overallProgress * 100).toInt()}%"
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = s.syllabus,
                                style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.5.sp),
                                color = t.textPrimary,
                                maxLines = 1,
                                softWrap = false
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "$completedTopics/$totalTopics topics",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontSize = 11.5.sp,
                                    fontFeatureSettings = TabularNumsFeature
                                ),
                                fontWeight = FontWeight.Medium,
                                color = t.textSecondary,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }

        // Quick Access — clean 2×2 grid matching Flashcards (zero truncation)
        item {
            Column {
                SectionHeader(title = s.quickAccess)
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickAccessCard(
                        title = s.examBooster,
                        subtitle = "Differences & Q&A",
                        icon = Icons.Outlined.AutoAwesome,
                        accent = t.chapterViolet,
                        accentBg = t.chapterVioletBg,
                        modifier = Modifier.weight(1f),
                        onClick = onOpenExamBooster
                    )
                    QuickAccessCard(
                        title = "Daily 10 Cards",
                        subtitle = "Active recall",
                        icon = Icons.Outlined.Style,
                        accent = t.chapterSky,
                        accentBg = t.chapterSkyBg,
                        modifier = Modifier.weight(1f),
                        onClick = onStartDailyChallenge
                    )
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickAccessCard(
                        title = "Mistakes (${stats.mistakeQuestionIds.size})",
                        subtitle = "Review wrong Qs",
                        icon = Icons.Outlined.ErrorOutline,
                        accent = t.error,
                        accentBg = t.errorBg,
                        modifier = Modifier.weight(1f),
                        onClick = onOpenProfile
                    )
                    QuickAccessCard(
                        title = "Bookmarks",
                        subtitle = "${stats.bookmarkedTopicIds.size} saved topics",
                        icon = Icons.Outlined.BookmarkBorder,
                        accent = t.chapterAmber,
                        accentBg = t.chapterAmberBg,
                        modifier = Modifier.weight(1f),
                        onClick = onOpenProfile
                    )
                }
            }
        }

        // Exam Prep Tools (SciSprint) — balanced 3×2 grid + compact Definitions row
        item {
            Column {
                SectionHeader(title = s.studyTools)
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickAccessCard(
                        title = if (isHindi) "हस्तलिखित नोट्स" else "Handwritten Notes",
                        subtitle = if (isHindi) "आरेखों सहित अध्याय नोट्स" else "Notebook & diagrams",
                        icon = Icons.Outlined.EditNote,
                        accent = t.accent,
                        accentBg = t.accentTint,
                        modifier = Modifier.weight(1f),
                        onClick = onOpenHandwrittenNotes
                    )
                    QuickAccessCard(
                        title = if (isHindi) "OMR अभ्यास" else "OMR Practice",
                        subtitle = if (isHindi) "40 सेट · टाइमर सहित" else "10 sets/subject · Timed",
                        icon = Icons.Outlined.FactCheck,
                        accent = t.chapterViolet,
                        accentBg = t.chapterVioletBg,
                        modifier = Modifier.weight(1f),
                        onClick = onOpenOmrPractice
                    )
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickAccessCard(
                        title = s.pyqTitle,
                        subtitle = s.pyqSubtitle,
                        icon = Icons.Outlined.Quiz,
                        accent = t.accent,
                        accentBg = t.accentTint,
                        modifier = Modifier.weight(1f),
                        onClick = onOpenPyqBank
                    )
                    QuickAccessCard(
                        title = if (isHindi) "सूत्र व प्रश्न बैंक" else "Formula Bank",
                        subtitle = if (isHindi) "सूत्र, समीकरण व प्रश्न" else "Equations & Key Qs",
                        icon = Icons.Outlined.Calculate,
                        accent = t.chapterSky,
                        accentBg = t.chapterSkyBg,
                        modifier = Modifier.weight(1f),
                        onClick = onOpenFormulaBank
                    )
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickAccessCard(
                        title = s.diagramsTitle,
                        subtitle = s.diagramsSubtitle,
                        icon = Icons.Outlined.Schema,
                        accent = t.chapterViolet,
                        accentBg = t.chapterVioletBg,
                        modifier = Modifier.weight(1f),
                        onClick = onOpenDiagrams
                    )
                    QuickAccessCard(
                        title = s.memoryTricksTitle,
                        subtitle = s.memoryTricksSubtitle,
                        icon = Icons.Outlined.Lightbulb,
                        accent = t.chapterAmber,
                        accentBg = t.chapterAmberBg,
                        modifier = Modifier.weight(1f),
                        onClick = onOpenMemoryTricks
                    )
                }
                Spacer(Modifier.height(12.dp))
                BioCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 20.dp,
                    onClick = onOpenDefinitions
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(t.chapterSkyBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Outlined.MenuBook, contentDescription = s.definitionsTitle, tint = t.chapterSky, modifier = Modifier.size(20.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(s.definitionsTitle, style = MaterialTheme.typography.titleSmall, color = t.textPrimary)
                            Text(s.definitionsSubtitle, style = MaterialTheme.typography.bodySmall, color = t.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = t.textTertiary, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }

        // Chapter Progress Cards
        item {
            Column {
                SectionHeader(
                    title = "Chapters",
                    subtitle = "NCERT Class 10 Science — Biology",
                    actionLabel = if (isHindi) "सभी देखें" else "View All",
                    onAction = onOpenQuickNotes
                )
                Spacer(Modifier.height(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    viewModel.chapters.forEach { chapter ->
                        val (accent, accentBg) = chapterAccentPair(chapter.accentColor)
                        val done = viewModel.chapterCompletedCount(chapter.id)
                        val total = viewModel.getTopicsForChapter(chapter.id).size
                        val prog = if (total == 0) 0f else done.toFloat() / total.toFloat()

                        BioCard(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 24.dp,
                            onClick = { onOpenChapter(chapter.id) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(accentBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = chapter.number.removePrefix("Chapter "),
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFeatureSettings = TabularNumsFeature
                                        ),
                                        fontWeight = FontWeight.Bold,
                                        color = accent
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
                                        text = "$done/$total topics · ${chapter.estimatedMinutes} min",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontFeatureSettings = TabularNumsFeature
                                        ),
                                        color = t.textSecondary,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                    Spacer(Modifier.height(10.dp))
                                    ProgressBarLine(progress = prog, color = accent, height = 6.dp)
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
        }

        // Recently Studied — deduplicated, maximum 4 recent topics
        val recentTopics = stats.recentTopicIds
            .mapNotNull { viewModel.getTopic(it) }
            .distinctBy { it.id }
            .take(4)
        if (recentTopics.isNotEmpty()) {
            item {
                Column {
                    SectionHeader(title = if (isHindi) "हाल ही में पढ़ा गया" else "Recently Studied")
                    Spacer(Modifier.height(12.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(recentTopics, key = { it.id }) { topic ->
                            val isDone = stats.completedTopicIds.contains(topic.id)
                            BioCard(
                                modifier = Modifier.width(214.dp),
                                cornerRadius = 22.dp,
                                onClick = { onOpenTopic(topic.id) }
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Biology · ${topic.readingTime}",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFeatureSettings = TabularNumsFeature
                                            ),
                                            color = t.accentLink
                                        )
                                        Text(
                                            text = if (isDone) "Done" else "In progress",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isDone) t.accent else t.textTertiary
                                        )
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = topic.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = t.textPrimary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Daily Revision Card
        item {
            BioCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 24.dp,
                onClick = onOpenPractice
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(t.chapterSkyBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Quiz,
                            contentDescription = null,
                            tint = t.chapterSky,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Daily Revision Test",
                            style = MaterialTheme.typography.titleMedium,
                            color = t.textPrimary
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "${viewModel.allQuestions.size} offline Qs · ${stats.masteredFlashcardCount} cards mastered",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFeatureSettings = TabularNumsFeature
                            ),
                            color = t.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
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
private fun QuickAccessCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    accentBg: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val t = BioSprintTokens.colors
    BioCard(
        modifier = modifier,
        cornerRadius = 22.dp,
        onClick = onClick
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accentBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFeatureSettings = TabularNumsFeature
                ),
                color = t.textPrimary,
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
                color = t.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
