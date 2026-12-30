package com.biosprint.app.ui.screens.tools

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.biosprint.app.data.model.PracticeQuestion
import com.biosprint.app.BioSprintApplication
import com.biosprint.app.monetization.ContentAccessManager
import com.biosprint.app.ui.screens.pro.ProLockBadge
import com.biosprint.app.ui.components.BioBadge
import com.biosprint.app.ui.components.BioCard
import com.biosprint.app.ui.components.tactileClickable
import com.biosprint.app.ui.theme.BioSprintTokens
import com.biosprint.app.ui.theme.TabularNumsFeature
import com.biosprint.app.ui.viewmodel.MainViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val OMR_PREFS = "scisprint_omr_prefs"

@Composable
fun OmrPracticeScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit,
    onOpenPro: () -> Unit = {}
) {
    val t = BioSprintTokens.colors
    val context = LocalContext.current
    val app = context.applicationContext as? BioSprintApplication
    val isPro = app?.billingManager?.entitlement?.collectAsState()?.value?.isPro == true
    val prefs = remember { context.getSharedPreferences(OMR_PREFS, Context.MODE_PRIVATE) }
    val settings by viewModel.settings.collectAsState()
    val isHindi = settings.language.contains("हिंदी") || settings.language.equals("Hindi", ignoreCase = true)

    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    // Setup state
    var phase by remember { mutableStateOf("SETUP") } // SETUP | ACTIVE | RESULT
    var selectedSubject by remember { mutableStateOf("BIOLOGY") } // BIOLOGY | CHEMISTRY | PHYSICS | COMBINED
    var selectedSet by remember { mutableIntStateOf(1) } // 1..10 per subject (40 total sets)
    var questionCount by remember { mutableIntStateOf(20) }
    var difficulty by remember { mutableStateOf("MIXED") } // EASY | MEDIUM | HARD | MIXED
    var isTimed by remember { mutableStateOf(true) }
    var attemptRevision by remember { mutableIntStateOf(0) } // refresh UI cards after submit

    // Active test state
    var questions by remember { mutableStateOf<List<PracticeQuestion>>(emptyList()) }
    val selectedAnswers = remember { mutableStateMapOf<Int, Int>() } // index -> optionIndex (0..3)
    val markedForReview = remember { mutableStateMapOf<Int, Boolean>() }
    var secondsLeft by remember { mutableIntStateOf(20 * 60) }
    var totalSecondsUsed by remember { mutableIntStateOf(0) }
    var showConfirmSubmit by remember { mutableStateOf(false) }
    var isSubmitted by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    fun subjectBasePool(subj: String = selectedSubject): List<PracticeQuestion> {
        val bio = viewModel.getAllQuestionsLocalized(isHindi).filter { it.options.size >= 4 }
        val chem = viewModel.chemistryRepository.getAllMcqs(isHindi).filter { it.options.size >= 4 }
        val phys = viewModel.physicsRepository.getAllMcqs(isHindi).filter { it.options.size >= 4 }
        return when (subj) {
            "BIOLOGY" -> bio
            "CHEMISTRY" -> chem
            "PHYSICS" -> phys
            else -> (bio + chem + phys)
        }.distinctBy { it.id }
    }

    fun buildPool(setNum: Int = selectedSet): List<PracticeQuestion> {
        val base = subjectBasePool()
        val filtered = when (difficulty) {
            "EASY" -> base.filter { it.difficulty.equals("Easy", true) }
            "MEDIUM" -> base.filter { it.difficulty.equals("Medium", true) || it.difficulty.equals("Moderate", true) }
            "HARD" -> base.filter { it.difficulty.equals("Hard", true) || it.difficulty.equals("Difficult", true) }
            else -> base
        }
        val pool = if (filtered.size >= questionCount) filtered else (filtered + base.filter { it !in filtered })
        val seed = selectedSubject.hashCode() * 31L + setNum * 1009L + difficulty.hashCode() * 17L
        val shuffled = pool.shuffled(kotlin.random.Random(seed))
        val target = questionCount.coerceAtMost(shuffled.size)
        return shuffled.take(target)
    }

    fun startTest(customQuestions: List<PracticeQuestion>? = null, setNum: Int = selectedSet) {
        selectedSet = setNum
        val qList = customQuestions ?: buildPool(setNum)
        if (qList.isEmpty()) return
        questions = qList
        selectedAnswers.clear()
        markedForReview.clear()
        secondsLeft = qList.size * 60
        totalSecondsUsed = 0
        isSubmitted = false
        phase = "ACTIVE"
    }

    fun submitTest() {
        if (isSubmitted) return
        isSubmitted = true
        showConfirmSubmit = false
        val correctCount = questions.indices.count { idx ->
            val optIdx = selectedAnswers[idx] ?: return@count false
            questions[idx].options.getOrNull(optIdx) == questions[idx].answer
        }
        val setKey = "${selectedSubject}_set_${selectedSet.toString().padStart(2, '0')}"
        val pct = if (questions.isNotEmpty()) (correctCount * 100) / questions.size else 0
        val prevBest = prefs.getInt("best_pct_$setKey", -1)
        val prevAttempts = prefs.getInt("attempts_$setKey", 0)
        val prevHistory = prefs.getString("history_$setKey", "").orEmpty()
        val updatedHistory = if (prevHistory.isBlank()) "$correctCount/${questions.size}" else "$prevHistory,$correctCount/${questions.size}"

        prefs.edit()
            .putInt("last_score", correctCount)
            .putInt("last_total", questions.size)
            .putString("last_subject", selectedSubject)
            .putInt("last_score_$setKey", correctCount)
            .putInt("last_total_$setKey", questions.size)
            .putInt("best_pct_$setKey", maxOf(prevBest, pct))
            .putInt("attempts_$setKey", prevAttempts + 1)
            .putString("history_$setKey", updatedHistory)
            .apply()
        attemptRevision++
        phase = "RESULT"
    }

    LaunchedEffect(phase, isTimed) {
        if (phase != "ACTIVE") return@LaunchedEffect
        while (phase == "ACTIVE" && !isSubmitted) {
            delay(1000L)
            totalSecondsUsed++
            if (isTimed) {
                secondsLeft--
                if (secondsLeft <= 0) {
                    submitTest()
                    break
                }
            }
        }
    }

    // --- SETUP SCREEN ---
    if (phase == "SETUP") {
        val lastScore = prefs.getInt("last_score", -1)
        val lastTotal = prefs.getInt("last_total", 0)
        Column(modifier = Modifier.fillMaxSize().background(t.canvas)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = statusBarTop + 14.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(40.dp).tactileClickable(onClick = onBack).clip(CircleShape).background(t.card).border(BorderStroke(1.dp, t.border), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = t.textPrimary, modifier = Modifier.size(20.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(if (isHindi) "OMR अभ्यास मोड" else "OMR Practice Mode", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = t.textPrimary)
                    Text(if (isHindi) "बोर्ड परीक्षा जैसा डिजिटल बबल शीट अभ्यास" else "Board-exam style digital bubble sheet", style = MaterialTheme.typography.bodySmall, color = t.textSecondary)
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = navBarBottom + 36.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (lastScore >= 0 && lastTotal > 0) {
                    item {
                        BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, containerColor = t.accentTint) {
                            Text(
                                "Last OMR attempt: $lastScore / $lastTotal (${(lastScore * 100 / lastTotal)}%)",
                                style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = TabularNumsFeature),
                                color = t.accentLink,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                }

                item {
                    BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("1. Select Subject", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = t.textPrimary)
                            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("COMBINED" to "Combined Science", "BIOLOGY" to "Biology", "CHEMISTRY" to "Chemistry", "PHYSICS" to "Physics").forEach { (id, lbl) ->
                                    val sel = selectedSubject == id
                                    Box(
                                        modifier = Modifier.tactileClickable { selectedSubject = id }
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(if (sel) t.accent else t.elevated)
                                            .padding(horizontal = 14.dp, vertical = 8.dp)
                                    ) {
                                        Text(lbl, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = if (sel) (if (t.isDark) Color.Black else Color.White) else t.textSecondary)
                                    }
                                }
                            }

                            Text("2. Number of Questions", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = t.textPrimary)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(20, 40, 60).forEach { count ->
                                    val sel = questionCount == count
                                    Box(
                                        modifier = Modifier.weight(1f).tactileClickable { questionCount = count }
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(if (sel) t.accent else t.elevated)
                                            .padding(vertical = 10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("$count Qs", style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = TabularNumsFeature), fontWeight = FontWeight.Bold, color = if (sel) (if (t.isDark) Color.Black else Color.White) else t.textPrimary)
                                    }
                                }
                            }

                            Text("3. Difficulty", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = t.textPrimary)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("MIXED" to "Mixed", "EASY" to "Easy", "MEDIUM" to "Med", "HARD" to "Hard").forEach { (id, lbl) ->
                                    val sel = difficulty == id
                                    Box(
                                        modifier = Modifier.weight(1f).tactileClickable { difficulty = id }
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(if (sel) t.accentTint else t.elevated)
                                            .border(BorderStroke(1.dp, if (sel) t.accent else t.border), RoundedCornerShape(999.dp))
                                            .padding(vertical = 7.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(lbl, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, color = if (sel) t.accentLink else t.textSecondary)
                                    }
                                }
                            }

                            Text("4. Mode", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = t.textPrimary)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(true to "Timed Exam (${questionCount} min)", false to "Untimed Practice").forEach { (timed, lbl) ->
                                    val sel = isTimed == timed
                                    Box(
                                        modifier = Modifier.weight(1f).tactileClickable { isTimed = timed }
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(if (sel) t.accentTint else t.elevated)
                                            .border(BorderStroke(1.dp, if (sel) t.accent else t.border), RoundedCornerShape(14.dp))
                                            .padding(vertical = 10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(lbl, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = if (sel) t.accentLink else t.textSecondary)
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    val poolSize = remember(selectedSubject, isHindi) { subjectBasePool(selectedSubject).size }
                    val actualSetCount = questionCount.coerceAtMost(poolSize)
                    val completedSets = remember(selectedSubject, attemptRevision) {
                        (1..10).count { setNum ->
                            prefs.getInt("attempts_${selectedSubject}_set_${setNum.toString().padStart(2, '0')}", 0) > 0
                        }
                    }
                    BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    if (isHindi) "5. सेट चुनें (10 सेट)" else "5. Select Set (10 Sets)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = t.textPrimary
                                )
                                BioBadge(
                                    text = "$completedSets/10 done · $poolSize Q pool",
                                    containerColor = t.accentTint,
                                    contentColor = t.accentLink
                                )
                            }
                            Text(
                                if (poolSize < questionCount)
                                    "Showing actual available $poolSize unique MCQs (no duplicate/fake questions)."
                                else
                                    "Each set loads its own deterministic $actualSetCount unique MCQs. Previous attempts are preserved.",
                                style = MaterialTheme.typography.labelSmall,
                                color = t.textSecondary
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                for (rowIdx in 0 until 5) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        for (colIdx in 0 until 2) {
                                            val setNum = rowIdx * 2 + colIdx + 1
                                            val numStr = setNum.toString().padStart(2, '0')
                                            val setKey = "${selectedSubject}_set_$numStr"
                                            val attempts = prefs.getInt("attempts_$setKey", 0)
                                            val lastSetScore = prefs.getInt("last_score_$setKey", -1)
                                            val lastSetTotal = prefs.getInt("last_total_$setKey", 0)
                                            val bestPct = prefs.getInt("best_pct_$setKey", -1)
                                            val isSelected = selectedSet == setNum
                                            val done = attempts > 0
                                            val setUnlocked = ContentAccessManager.canAccessOmrSet(selectedSubject, setNum, isPro)
                                            Column(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .background(
                                                        when {
                                                            !setUnlocked -> t.elevated.copy(alpha = 0.55f)
                                                            isSelected -> t.accentTint
                                                            done -> t.elevated
                                                            else -> t.canvas
                                                        }
                                                    )
                                                    .border(
                                                        BorderStroke(
                                                            width = if (isSelected && setUnlocked) 1.5.dp else 1.dp,
                                                            color = if (isSelected && setUnlocked) t.accent else if (done) t.accent.copy(alpha = 0.45f) else t.border
                                                        ),
                                                        RoundedCornerShape(14.dp)
                                                    )
                                                    .tactileClickable {
                                                        if (setUnlocked) selectedSet = setNum else onOpenPro()
                                                    }
                                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                                verticalArrangement = Arrangement.spacedBy(2.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        "Set $numStr",
                                                        style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = TabularNumsFeature),
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (!setUnlocked) t.textSecondary else if (isSelected || done) t.accentLink else t.textPrimary
                                                    )
                                                    if (!setUnlocked) {
                                                        ProLockBadge()
                                                    } else {
                                                        Text(
                                                            if (done) "Best $bestPct%" else "FREE",
                                                            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = TabularNumsFeature),
                                                            color = t.accentLink
                                                        )
                                                    }
                                                }
                                                Text(
                                                    if (done && lastSetScore >= 0 && lastSetTotal > 0)
                                                        "Last: $lastSetScore/$lastSetTotal · ${attempts}x"
                                                    else
                                                        "${difficulty.lowercase().replaceFirstChar { it.uppercase() }} · Not tried",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = t.textSecondary,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    val activeSetUnlocked = ContentAccessManager.canAccessOmrSet(selectedSubject, selectedSet, isPro)
                    Box(
                        modifier = Modifier.fillMaxWidth().height(54.dp).tactileClickable {
                            if (activeSetUnlocked) startTest(setNum = selectedSet) else onOpenPro()
                        }
                            .clip(RoundedCornerShape(999.dp)).background(if (activeSetUnlocked) t.accent else Color(0xFF1D4ED8)),
                        contentAlignment = Alignment.Center
                    ) {
                        val numStr = selectedSet.toString().padStart(2, '0')
                        Text(
                            if (!activeSetUnlocked) "Unlock Set $numStr with SciSprint Pro"
                            else if (isHindi) "सेट $numStr — OMR शुरू करें" else "Start Set $numStr OMR Sheet",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (!activeSetUnlocked) Color.White else if (t.isDark) Color.Black else Color.White
                        )
                    }
                }
            }
        }
        return
    }

    // --- RESULT SCREEN ---
    if (phase == "RESULT") {
        val correctCount = questions.indices.count { i ->
            val optIdx = selectedAnswers[i] ?: return@count false
            questions[i].options.getOrNull(optIdx) == questions[i].answer
        }
        val unanswered = questions.indices.count { !selectedAnswers.containsKey(it) }
        val wrong = questions.size - correctCount - unanswered
        val accuracy = if (questions.isNotEmpty()) (correctCount * 100) / questions.size else 0
        val wrongQuestions = questions.filterIndexed { i, q ->
            val optIdx = selectedAnswers[i]
            optIdx != null && q.options.getOrNull(optIdx) != q.answer
        }

        Column(modifier = Modifier.fillMaxSize().background(t.canvas)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = statusBarTop + 14.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(40.dp).tactileClickable { phase = "SETUP" }.clip(CircleShape).background(t.card).border(BorderStroke(1.dp, t.border), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = t.textPrimary, modifier = Modifier.size(20.dp))
                }
                Spacer(Modifier.width(12.dp))
                Text("OMR Result Summary", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = t.textPrimary)
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = navBarBottom + 36.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp, containerColor = t.accentTint) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("$correctCount / ${questions.size}", style = MaterialTheme.typography.displaySmall.copy(fontFeatureSettings = TabularNumsFeature), fontWeight = FontWeight.ExtraBold, color = t.accentLink)
                            Text("Accuracy: $accuracy%   ·   Time: ${totalSecondsUsed / 60}m ${totalSecondsUsed % 60}s", style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = TabularNumsFeature), color = t.textPrimary)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                BioBadge(text = "✓ $correctCount Correct", containerColor = Color(0x2622C55E), contentColor = Color(0xFF16A34A))
                                BioBadge(text = "✗ $wrong Wrong", containerColor = t.errorBg, contentColor = t.error)
                                BioBadge(text = "○ $unanswered Skipped", containerColor = t.elevated, contentColor = t.textSecondary)
                            }
                            if (wrongQuestions.isNotEmpty()) {
                                Spacer(Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier.tactileClickable { startTest(wrongQuestions) }
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(t.accent)
                                        .padding(horizontal = 16.dp, vertical = 8.dp)
                                ) {
                                    Text("Retry ${wrongQuestions.size} Wrong Questions", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = if (t.isDark) Color.Black else Color.White)
                                }
                            }
                        }
                    }
                }

                itemsIndexed(questions, key = { idx, q -> "res_${q.id}_$idx" }) { idx, q ->
                    val chosenIdx = selectedAnswers[idx]
                    val chosenText = chosenIdx?.let { q.options.getOrNull(it) }
                    val isRight = chosenText == q.answer
                    BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Q${idx + 1}. ${q.prompt}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = t.textPrimary)
                            Text(
                                "Your answer: ${chosenText ?: "Not attempted"}",
                                style = MaterialTheme.typography.labelMedium,
                                color = when {
                                    chosenText == null -> t.textTertiary
                                    isRight -> Color(0xFF16A34A)
                                    else -> t.error
                                }
                            )
                            Text("Correct: ${q.answer}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color(0xFF16A34A))
                            if (q.explanation.isNotBlank()) {
                                Text(q.explanation, style = MaterialTheme.typography.bodySmall, color = t.textSecondary)
                            }
                        }
                    }
                }
            }
        }
        return
    }

    // --- ACTIVE OMR SHEET ---
    val answeredCount = selectedAnswers.size
    val unansweredCount = questions.size - answeredCount
    val mins = (secondsLeft.coerceAtLeast(0)) / 60
    val secs = (secondsLeft.coerceAtLeast(0)) % 60

    Column(modifier = Modifier.fillMaxSize().background(t.canvas)) {
        // Sticky header with live timer & counts
        Column(modifier = Modifier.fillMaxWidth().background(t.card).padding(top = statusBarTop + 10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = t.textPrimary, modifier = Modifier.size(22.dp).tactileClickable { phase = "SETUP" })
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("OMR Sheet · $answeredCount/${questions.size} answered", style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = TabularNumsFeature), fontWeight = FontWeight.Bold, color = t.textPrimary)
                    if (isTimed) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Outlined.Timer, null, tint = if (secondsLeft < 120) t.error else t.accent, modifier = Modifier.size(14.dp))
                            Text(
                                "${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}",
                                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = TabularNumsFeature),
                                color = if (secondsLeft < 120) t.error else t.accentLink
                            )
                        }
                    }
                }
                Box(
                    modifier = Modifier.tactileClickable { showConfirmSubmit = true }
                        .clip(RoundedCornerShape(999.dp))
                        .background(t.accent)
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text("Submit", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = if (t.isDark) Color.Black else Color.White)
                }
            }
            // Quick-jump question palette row
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                questions.indices.forEach { idx ->
                    val ans = selectedAnswers.containsKey(idx)
                    val rev = markedForReview[idx] == true
                    val bg = when {
                        rev -> Color(0xFFF59E0B)
                        ans -> t.accent
                        else -> t.elevated
                    }
                    Box(
                        modifier = Modifier.size(30.dp).tactileClickable {
                            scope.launch { listState.animateScrollToItem(idx) }
                        }.clip(CircleShape).background(bg),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "${idx + 1}",
                            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = TabularNumsFeature),
                            color = if (ans || rev) Color.White else t.textSecondary
                        )
                    }
                }
            }
            HorizontalDivider(thickness = 1.dp, color = t.divider)
        }

        // Scrollable OMR question rows with A / B / C / D bubbles
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = navBarBottom + 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            itemsIndexed(questions, key = { idx, q -> "omr_${q.id}_$idx" }) { idx, q ->
                val chosen = selectedAnswers[idx]
                val isMarked = markedForReview[idx] == true
                BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                            Text(
                                "${(idx + 1).toString().padStart(2, '0')}. ${q.prompt}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = t.textPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                if (isMarked) Icons.Rounded.Flag else Icons.Outlined.Flag,
                                "Mark for review",
                                tint = if (isMarked) Color(0xFFF59E0B) else t.textTertiary,
                                modifier = Modifier.size(20.dp).tactileClickable { markedForReview[idx] = !isMarked }
                            )
                        }
                        // Realistic A / B / C / D OMR bubble row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            listOf("A", "B", "C", "D").forEachIndexed { optIdx, letter ->
                                val filled = chosen == optIdx
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .tactileClickable {
                                            if (filled) selectedAnswers.remove(idx) else selectedAnswers[idx] = optIdx
                                        }
                                        .clip(CircleShape)
                                        .background(if (filled) t.accent else Color.Transparent)
                                        .border(BorderStroke(2.dp, if (filled) t.accent else t.textSecondary), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        letter,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = if (filled) (if (t.isDark) Color.Black else Color.White) else t.textPrimary
                                    )
                                }
                            }
                        }
                        // Compact option legend
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            q.options.take(4).forEachIndexed { optIdx, optText ->
                                Text(
                                    "${listOf("A", "B", "C", "D")[optIdx]}. $optText",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (chosen == optIdx) t.accentLink else t.textSecondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showConfirmSubmit) {
        AlertDialog(
            onDismissRequest = { showConfirmSubmit = false },
            containerColor = t.card,
            title = { Text("Submit OMR Sheet?", color = t.textPrimary) },
            text = {
                Text(
                    "Answered: $answeredCount\nUnanswered: $unansweredCount\nMarked for review: ${markedForReview.values.count { it }}",
                    color = t.textSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = { submitTest() }) {
                    Text("Submit Now", color = t.accentLink, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmSubmit = false }) {
                    Text("Keep Reviewing", color = t.textSecondary)
                }
            }
        )
    }
}
