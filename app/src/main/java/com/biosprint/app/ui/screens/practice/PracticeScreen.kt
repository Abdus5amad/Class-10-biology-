package com.biosprint.app.ui.screens.practice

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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.biosprint.app.BioSprintApplication
import com.biosprint.app.monetization.ContentAccessManager
import com.biosprint.app.ui.screens.pro.ProLockBadge
import com.biosprint.app.ui.components.BioBadge
import com.biosprint.app.ui.components.BioCard
import com.biosprint.app.ui.components.SectionHeader
import com.biosprint.app.ui.components.SubjectSelector
import com.biosprint.app.ui.components.chapterAccentPair
import com.biosprint.app.ui.components.tactileClickable
import com.biosprint.app.ui.theme.BioSprintTokens
import com.biosprint.app.ui.theme.TabularNumsFeature
import com.biosprint.app.ui.theme.subjectAccentColor
import com.biosprint.app.ui.theme.subjectTintColor
import com.biosprint.app.ui.viewmodel.MainViewModel

@Composable
fun PracticeScreen(
    viewModel: MainViewModel,
    onStartFullMock: () -> Unit,
    onStartChapterQuiz: (String) -> Unit,
    onStartMistakeReview: () -> Unit,
    onOpenExamBooster: () -> Unit,
    onStartFullScienceMock: () -> Unit,
    onOpenChemBank: () -> Unit,
    onOpenPhysBank: () -> Unit,
    onOpenBioPyq: () -> Unit,
    onOpenQuizPlayer: () -> Unit,
    onOpenPro: () -> Unit = {}
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val app = context.applicationContext as? BioSprintApplication
    val isPro = app?.billingManager?.entitlement?.collectAsState()?.value?.isPro == true
    val settings by viewModel.settings.collectAsState()
    val stats by viewModel.stats.collectAsState()
    val t = BioSprintTokens.colors
    val isHindi = settings.language.equals("Hindi", ignoreCase = true)
    val subject = settings.selectedSubject.uppercase()
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val chemAccent = subjectAccentColor("CHEMISTRY", t.isDark)
    val chemBg = subjectTintColor("CHEMISTRY", t.isDark)
    val physAccent = subjectAccentColor("PHYSICS", t.isDark)
    val physBg = subjectTintColor("PHYSICS", t.isDark)

    val heroTitle = when (subject) {
        "CHEMISTRY" -> if (isHindi) "रसायन विज्ञान मॉक टेस्ट" else "Full Chemistry Mock Test"
        "PHYSICS" -> if (isHindi) "भौतिक विज्ञान मॉक टेस्ट" else "Full Physics Mock Test"
        else -> if (isHindi) "जीव विज्ञान मॉक टेस्ट" else "Full Biology Mock Test"
    }
    val heroStart = when (subject) {
        "CHEMISTRY" -> if (t.isDark) Color(0xFF0369A1) else Color(0xFF0284C7)
        "PHYSICS" -> if (t.isDark) Color(0xFF4338CA) else Color(0xFF4F46E5)
        else -> t.mockStart
    }
    val heroEnd = when (subject) {
        "CHEMISTRY" -> if (t.isDark) Color(0xFF0C4A6E) else Color(0xFF0369A1)
        "PHYSICS" -> if (t.isDark) Color(0xFF312E81) else Color(0xFF4338CA)
        else -> t.mockEnd
    }
    val heroUnlocked = ContentAccessManager.canAccessMockTest(subject, 1, isPro)
    val onHeroClick = when {
        !heroUnlocked -> onOpenPro
        subject == "CHEMISTRY" -> { { viewModel.startChemistryFullMockTest(); onOpenQuizPlayer() } }
        subject == "PHYSICS" -> { { viewModel.startPhysicsFullMockTest(); onOpenQuizPlayer() } }
        else -> onStartFullMock
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(t.canvas),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = statusBarTop + 16.dp, bottom = navBarBottom + 104.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            Column {
                Text(if (isHindi) "अभ्यास व टेस्ट" else "Practice & Tests", style = MaterialTheme.typography.headlineMedium, color = t.textPrimary)
                Spacer(Modifier.height(4.dp))
                val totalVerified = viewModel.allQuestions.size + viewModel.chemistryRepository.getAllMcqs().size + viewModel.physicsRepository.getAllMcqs().size
                val totalBank = 300 + viewModel.chemistryRepository.bank.size + viewModel.physicsRepository.bank.size
                Text(
                    if (isHindi) "$totalVerified सत्यापित विषय प्रश्न · $totalBank अतिरिक्त बैंक" else "$totalVerified verified topic Qs · $totalBank practice bank",
                    style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = TabularNumsFeature),
                    color = t.textSecondary
                )
            }
        }

        // Shared Subject Selector
        item {
            SubjectSelector(
                selectedSubject = subject,
                onSelectSubject = { viewModel.updateSettings(settings.copy(selectedSubject = it)) }
            )
        }

        // Subject-aware Hero Mock Test Card
        item {
            val shape = RoundedCornerShape(28.dp)
            Box(
                modifier = Modifier.fillMaxWidth().tactileClickable { onHeroClick() }.clip(shape)
                    .background(Brush.linearGradient(listOf(heroStart, heroEnd)), shape)
                    .padding(20.dp)
            ) {
                Column {
                    Box(modifier = Modifier.clip(RoundedCornerShape(999.dp)).background(Color.White.copy(alpha = 0.16f)).padding(horizontal = 10.dp, vertical = 5.dp)) {
                        Text("TIMED MOCK EXAM", style = MaterialTheme.typography.labelSmall, color = Color.White, maxLines = 1, softWrap = false)
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(heroTitle, style = MaterialTheme.typography.headlineSmall, color = Color.White)
                    Spacer(Modifier.height(6.dp))
                    Text("20 mixed MCQs · 20 min · Instant score & weak topics", style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = TabularNumsFeature), color = Color.White.copy(alpha = 0.85f))
                    Spacer(Modifier.height(18.dp))
                    Row(
                        modifier = Modifier.height(44.dp).tactileClickable { onHeroClick() }.clip(RoundedCornerShape(999.dp)).background(Color.White).padding(horizontal = 18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.Timer, null, tint = Color.Black, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Start Mock Test", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Color.Black)
                    }
                }
            }
        }

        // Balanced 2-col row: Question Bank / Booster + Retry Mistakes
        item {
            val bankUnlocked = ContentAccessManager.canAccessPracticeQuestions(isPro)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                BioCard(
                    modifier = Modifier.weight(1f),
                    cornerRadius = 22.dp,
                    onClick = {
                        if (!bankUnlocked) {
                            onOpenPro()
                        } else when (subject) {
                            "CHEMISTRY" -> onOpenChemBank()
                            "PHYSICS" -> onOpenPhysBank()
                            else -> onOpenBioPyq()
                        }
                    }
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(modifier = Modifier.size(40.dp).clip(RoundedCornerShape(14.dp)).background(t.chapterVioletBg), contentAlignment = Alignment.Center) {
                                Icon(Icons.Outlined.AutoAwesome, null, tint = t.chapterViolet, modifier = Modifier.size(20.dp))
                            }
                            if (!bankUnlocked) ProLockBadge()
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(if (subject == "BIOLOGY") "PYQ & Exam Bank" else "500-Q Bank", style = MaterialTheme.typography.titleSmall, color = t.textPrimary, maxLines = 1)
                        Spacer(Modifier.height(2.dp))
                        Text(if (bankUnlocked) "500+ practice Qs" else "Unlock with Pro", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Normal, color = t.textSecondary, maxLines = 1)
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
                        Box(modifier = Modifier.size(40.dp).clip(RoundedCornerShape(14.dp)).background(if (hasMistakes) t.errorBg else t.elevated), contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.ErrorOutline, null, tint = if (hasMistakes) t.error else t.textTertiary, modifier = Modifier.size(20.dp))
                        }
                        Spacer(Modifier.height(12.dp))
                        Text("Retry Mistakes", style = MaterialTheme.typography.titleSmall, color = if (hasMistakes) t.textPrimary else t.textSecondary, maxLines = 1)
                        Spacer(Modifier.height(2.dp))
                        Text("${stats.mistakeQuestionIds.size} saved wrong Qs", style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = TabularNumsFeature), fontWeight = FontWeight.Normal, color = if (hasMistakes) t.textSecondary else t.textTertiary, maxLines = 1)
                    }
                }
            }
        }

        // Combined Full Science Mock Test card with 20 / 40 / 60 selector pills
        item {
            BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(if (isHindi) "संयुक्त विज्ञान मॉक टेस्ट" else "Combined Science Mock Test", style = MaterialTheme.typography.titleSmall, color = t.textPrimary)
                    Spacer(Modifier.height(2.dp))
                    Text(if (isHindi) "जीव + रसायन + भौतिक · संतुलित प्रश्न" else "Biology + Chemistry + Physics · Balanced mix", style = MaterialTheme.typography.labelSmall, color = t.textSecondary)
                    Spacer(Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(20, 40, 60).forEach { cnt ->
                            Box(
                                modifier = Modifier.weight(1f).height(44.dp).tactileClickable {
                                    if (isPro) {
                                        viewModel.startCombinedScienceMock(cnt)
                                        onOpenQuizPlayer()
                                    } else {
                                        onOpenPro()
                                    }
                                }.clip(RoundedCornerShape(999.dp)).background(t.accentTint),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(if (isHindi) "$cnt प्रश्न" else if (isPro) "$cnt Qs" else "$cnt Qs · PRO", style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = TabularNumsFeature), fontWeight = FontWeight.Bold, color = t.accentLink)
                            }
                        }
                    }
                }
            }
        }

        // 40-Test Subject Mock Series (120 total mock slots: 40 Bio + 40 Chem + 40 Phys)
        item {
            var mockFilter by remember { mutableStateOf("ALL") }
            val subjectPool = remember(subject, isHindi) {
                when (subject) {
                    "CHEMISTRY" -> viewModel.chemistryRepository.getAllMcqs(isHindi)
                    "PHYSICS" -> viewModel.physicsRepository.getAllMcqs(isHindi)
                    else -> viewModel.getAllQuestionsLocalized(isHindi).filter { it.options.isNotEmpty() }
                }.distinctBy { it.id }
            }
            val subjectPoolSize = subjectPool.size
            val completedMocks = (1..40).count { viewModel.mockTestBestScore(subject, it) != null }
            val avgBest = (1..40).mapNotNull { viewModel.mockTestBestScore(subject, it) }.takeIf { it.isNotEmpty() }?.average()?.toInt()
            val subjAccent = when (subject) {
                "CHEMISTRY" -> chemAccent
                "PHYSICS" -> physAccent
                else -> t.accent
            }
            val subjBg = when (subject) {
                "CHEMISTRY" -> chemBg
                "PHYSICS" -> physBg
                else -> t.accentTint
            }
            val subjName = when {
                isHindi && subject == "CHEMISTRY" -> "रसायन विज्ञान"
                isHindi && subject == "PHYSICS" -> "भौतिक विज्ञान"
                isHindi -> "जीव विज्ञान"
                subject == "CHEMISTRY" -> "Chemistry"
                subject == "PHYSICS" -> "Physics"
                else -> "Biology"
            }

            BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                if (isHindi) "$subjName — 40 मॉक टेस्ट सीरीज़" else "$subjName — 40 Mock Tests",
                                style = MaterialTheme.typography.titleMedium,
                                color = t.textPrimary
                            )
                            Text(
                                buildString {
                                    append(if (isHindi) "$completedMocks/40 पूर्ण" else "$completedMocks/40 completed")
                                    if (avgBest != null) append(if (isHindi) " · औसत: $avgBest%" else " · Avg best: $avgBest%")
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = TabularNumsFeature),
                                color = subjAccent
                            )
                        }
                        BioBadge(
                            text = if (isHindi) "$subjectPoolSize अद्वितीय प्रश्न" else "$subjectPoolSize Q pool",
                            containerColor = subjBg,
                            contentColor = subjAccent
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        if (isHindi) "प्रत्येक टेस्ट में 20 अद्वितीय प्रश्न (20 मिनट)। टेस्ट के बीच प्रश्न वास्तविक $subjectPoolSize प्रश्न पूल से लिए जाते हैं (कोई नकली प्रश्न नहीं)।"
                        else "Each test picks 20 unique MCQs (20 min). Sets sample across the real $subjectPoolSize MCQ pool (no fake or duplicate intra-test Qs).",
                        style = MaterialTheme.typography.labelSmall,
                        color = t.textSecondary
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("ALL" to "All", "EASY" to "Easy", "MEDIUM" to "Mod", "HARD" to "Hard", "AR" to "A&R").forEach { (id, lbl) ->
                            val sel = mockFilter == id
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(if (sel) subjAccent else t.elevated)
                                    .tactileClickable { mockFilter = id }
                                    .padding(vertical = 5.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    lbl,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium,
                                    color = if (sel) (if (t.isDark && subject == "BIOLOGY") Color.Black else Color.White) else t.textSecondary,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (rowIdx in 0 until 10) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                for (colIdx in 0 until 4) {
                                    val testNum = rowIdx * 4 + colIdx + 1
                                    val best = viewModel.mockTestBestScore(subject, testNum)
                                    val done = best != null
                                    val mockUnlocked = ContentAccessManager.canAccessMockTest(subject, testNum, isPro)
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(if (!mockUnlocked) t.elevated.copy(alpha = 0.55f) else if (done) subjBg else t.elevated)
                                            .tactileClickable {
                                                if (mockUnlocked) {
                                                    viewModel.startSubjectMockTest(subject, testNum, mockFilter)
                                                    onOpenQuizPlayer()
                                                } else {
                                                    onOpenPro()
                                                }
                                            }
                                            .padding(vertical = 10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            "#${testNum.toString().padStart(2, '0')}",
                                            style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = TabularNumsFeature),
                                            fontWeight = FontWeight.Bold,
                                            color = if (!mockUnlocked) t.textSecondary else if (done) subjAccent else t.textPrimary
                                        )
                                        Text(
                                            when {
                                                !mockUnlocked -> "PRO"
                                                done -> "$best%"
                                                else -> "FREE"
                                            },
                                            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = TabularNumsFeature),
                                            color = if (!mockUnlocked) Color(0xFFD4A017) else subjAccent
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item { SectionHeader(title = if (isHindi) "अध्याय-वार टेस्ट" else "Chapter-wise Tests") }

        when (subject) {
            "CHEMISTRY" -> {
                val repo = viewModel.chemistryRepository
                items(repo.chapters.filter { it.isBoardExam }, key = { it.id }) { ch ->
                    val qs = repo.getQuestionsForChapter(ch.id)
                    val easy = qs.count { it.difficulty.equals("Easy", true) }
                    val med = qs.count { it.difficulty.equals("Medium", true) }
                    val hard = qs.size - easy - med
                    val best = viewModel.bestChapterScorePercent(ch.number) ?: viewModel.bestChapterScorePercent(ch.title)
                    val title = if (isHindi && ch.hindiTitle.isNotBlank()) ch.hindiTitle else ch.title
                    val diffLine = buildString {
                        if (isHindi) append("$easy सरल · $med मध्यम") else append("$easy Easy · $med Medium")
                        if (hard > 0) append(if (isHindi) " · $hard कठिन" else " · $hard Hard")
                        if (best != null) append(if (isHindi) " · श्रेष्ठ: $best%" else " · Best: $best%")
                    }
                    ChapterTestCard(
                        title = title,
                        subtitle = if (isHindi) "${qs.size} MCQs उपलब्ध" else "${qs.size} MCQs available",
                        diffLine = diffLine,
                        totalCount = qs.size,
                        accent = chemAccent,
                        accentBg = chemBg,
                        isHindi = isHindi,
                        onQuick10 = { viewModel.startChapterCustomQuiz("CHEMISTRY", ch.id, 10, timedMinutes = 10); onOpenQuizPlayer() },
                        onFull = { viewModel.startChapterCustomQuiz("CHEMISTRY", ch.id, qs.size, timedMinutes = qs.size.coerceAtLeast(10)); onOpenQuizPlayer() }
                    )
                }
            }
            "PHYSICS" -> {
                val repo = viewModel.physicsRepository
                items(repo.chapters, key = { it.id }) { ch ->
                    val qs = repo.getQuestionsForChapter(ch.id)
                    val easy = qs.count { it.difficulty.equals("Easy", true) }
                    val med = qs.count { it.difficulty.equals("Medium", true) }
                    val hard = qs.size - easy - med
                    val best = viewModel.bestChapterScorePercent(ch.number) ?: viewModel.bestChapterScorePercent(ch.title)
                    val title = if (isHindi && ch.hindiTitle.isNotBlank()) ch.hindiTitle else ch.title
                    val diffLine = buildString {
                        if (isHindi) append("$easy सरल · $med मध्यम") else append("$easy Easy · $med Medium")
                        if (hard > 0) append(if (isHindi) " · $hard कठिन" else " · $hard Hard")
                        if (best != null) append(if (isHindi) " · श्रेष्ठ: $best%" else " · Best: $best%")
                    }
                    ChapterTestCard(
                        title = title,
                        subtitle = if (isHindi) "${qs.size} MCQs उपलब्ध" else "${qs.size} MCQs available",
                        diffLine = diffLine,
                        totalCount = qs.size,
                        accent = physAccent,
                        accentBg = physBg,
                        isHindi = isHindi,
                        onQuick10 = { viewModel.startChapterCustomQuiz("PHYSICS", ch.id, 10, timedMinutes = 10); onOpenQuizPlayer() },
                        onFull = { viewModel.startChapterCustomQuiz("PHYSICS", ch.id, qs.size, timedMinutes = qs.size.coerceAtLeast(10)); onOpenQuizPlayer() }
                    )
                }
            }
            else -> {
                val bioChapters = viewModel.getChaptersLocalized(isHindi)
                items(bioChapters, key = { it.id }) { ch ->
                    val (accent, accentBg) = chapterAccentPair(ch.accentColor)
                    val qs = viewModel.getTopicsForChapter(ch.id).flatMap { it.questions }.filter { it.options.isNotEmpty() }
                    val easy = qs.count { it.difficulty.equals("Easy", true) }
                    val med = qs.count { it.difficulty.equals("Medium", true) }
                    val hard = qs.size - easy - med
                    val best = viewModel.bestChapterScorePercent(ch.number) ?: viewModel.bestChapterScorePercent(ch.title)
                    val diffLine = buildString {
                        if (isHindi) append("$easy सरल · $med मध्यम") else append("$easy Easy · $med Medium")
                        if (hard > 0) append(if (isHindi) " · $hard कठिन" else " · $hard Hard")
                        if (best != null) append(if (isHindi) " · श्रेष्ठ: $best%" else " · Best: $best%")
                    }
                    ChapterTestCard(
                        title = ch.title,
                        subtitle = if (isHindi) "${qs.size} MCQs उपलब्ध" else "${qs.size} MCQs available",
                        diffLine = diffLine,
                        totalCount = qs.size,
                        accent = accent,
                        accentBg = accentBg,
                        isHindi = isHindi,
                        onQuick10 = { viewModel.startChapterCustomQuiz("BIOLOGY", ch.id, 10, timedMinutes = 10); onOpenQuizPlayer() },
                        onFull = { viewModel.startChapterCustomQuiz("BIOLOGY", ch.id, qs.size, timedMinutes = qs.size.coerceAtLeast(10)); onOpenQuizPlayer() }
                    )
                }
            }
        }

        if (stats.testResults.isNotEmpty()) {
            item { SectionHeader(title = "Recent Test Results") }
            items(stats.testResults.take(5)) { res ->
                BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
                    Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                            Text(res.title, style = MaterialTheme.typography.titleSmall, color = t.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Spacer(Modifier.height(2.dp))
                            Text("${res.correctCount}/${res.totalQuestions} correct · ${res.timeTakenSeconds}s", style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = TabularNumsFeature), color = t.textSecondary)
                        }
                        val passed = res.accuracyPercent >= 70
                        BioBadge(text = "${res.accuracyPercent}%", containerColor = if (passed) t.accentTint else t.errorBg, contentColor = if (passed) t.accentLink else t.error)
                    }
                }
            }
        }
    }
}

@Composable
private fun ChapterTestCard(
    title: String,
    subtitle: String,
    diffLine: String,
    totalCount: Int,
    accent: Color,
    accentBg: Color,
    isHindi: Boolean,
    onQuick10: () -> Unit,
    onFull: () -> Unit
) {
    val t = BioSprintTokens.colors
    BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp, onClick = onFull) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(40.dp).clip(RoundedCornerShape(14.dp)).background(accentBg), contentAlignment = Alignment.Center) {
                    Icon(Icons.Outlined.Quiz, null, tint = accent, modifier = Modifier.size(20.dp))
                }
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleMedium, color = t.textPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.height(2.dp))
                    Text(subtitle, style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = TabularNumsFeature), color = accent, fontWeight = FontWeight.SemiBold)
                    Text(diffLine, style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = TabularNumsFeature), color = t.textSecondary)
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier.weight(1f).height(44.dp).tactileClickable { onQuick10() }
                        .clip(RoundedCornerShape(999.dp)).background(t.elevated),
                    contentAlignment = Alignment.Center
                ) {
                    Text(if (isHindi) "10 प्रश्न" else "10 Qs Quick", style = MaterialTheme.typography.labelMedium, color = t.textPrimary, fontWeight = FontWeight.SemiBold)
                }
                Box(
                    modifier = Modifier.weight(1f).height(44.dp).tactileClickable { onFull() }
                        .clip(RoundedCornerShape(999.dp)).background(accentBg),
                    contentAlignment = Alignment.Center
                ) {
                    Text(if (isHindi) "सभी $totalCount प्रश्न" else "All $totalCount MCQs", style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = TabularNumsFeature), color = accent, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
