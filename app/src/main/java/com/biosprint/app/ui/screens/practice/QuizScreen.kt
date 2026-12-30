package com.biosprint.app.ui.screens.practice

import android.app.Activity
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.biosprint.app.BioSprintApplication
import com.biosprint.app.data.model.TestResultRecord
import com.biosprint.app.monetization.AdsManager
import com.biosprint.app.ui.components.BioBadge
import com.biosprint.app.ui.components.BioCard
import com.biosprint.app.ui.components.CircularProgressRing
import com.biosprint.app.ui.components.ProgressBarLine
import com.biosprint.app.ui.components.tactileClickable
import com.biosprint.app.ui.theme.BioSprintTokens
import com.biosprint.app.ui.theme.TabularNumsFeature
import com.biosprint.app.ui.viewmodel.MainViewModel
import kotlinx.coroutines.delay

@Composable
fun QuizScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val app = context.applicationContext as? BioSprintApplication
    val entitlement = app?.billingManager?.entitlement?.collectAsState()?.value
    val isPro = entitlement?.isPro == true
    val canRequestAds = app?.consentManager?.canRequestAds?.collectAsState()?.value ?: false
    val adLoading by AdsManager.rewardedLoading.collectAsState()
    val adError by AdsManager.rewardedError.collectAsState()
    val adReady by AdsManager.rewardedReady.collectAsState()

    val session by viewModel.activeQuiz.collectAsState()
    val stats by viewModel.stats.collectAsState()
    val t = BioSprintTokens.colors

    val questions = session?.questions.orEmpty()
    val title = session?.title ?: "Practice Quiz"
    val timedMinutes = session?.timedMinutes ?: 0

    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    var currentIndex by remember { mutableIntStateOf(0) }
    val answers = remember { mutableStateMapOf<String, String>() }
    val hintUnlockedIds = remember { mutableStateListOf<String>() }
    var elapsedSeconds by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }
    var showExitConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(isPro, canRequestAds) {
        if (entitlement != null && !isPro && canRequestAds) {
            AdsManager.preloadRewardedIfAllowed(context, entitlement, canRequestAds)
        }
    }

    val invertedBg = if (t.isDark) Color.White else Color(0xFF18181B)
    val invertedFg = if (t.isDark) Color.Black else Color.White
    val frostedFooterBg = if (t.isDark) Color(0xEB0E0E0E) else Color(0xE6FFFFFF)

    LaunchedEffect(finished, questions.size) {
        if (!finished && questions.isNotEmpty()) {
            while (!finished) {
                delay(1000L)
                elapsedSeconds++
                if (timedMinutes > 0 && elapsedSeconds >= timedMinutes * 60) {
                    finished = true
                }
            }
        }
    }

    LaunchedEffect(finished) {
        if (finished && questions.isNotEmpty()) {
            val correct = questions.count { answers[it.id] == it.answer }
            val wrong = questions.size - correct
            val weak = questions
                .filter { answers[it.id] != it.answer }
                .mapNotNull { it.topicTitle.takeIf(String::isNotBlank) }
                .distinct()
            viewModel.saveTestResult(
                TestResultRecord(
                    title = title,
                    totalQuestions = questions.size,
                    correctCount = correct,
                    wrongCount = wrong,
                    timeTakenSeconds = elapsedSeconds,
                    weakTopics = weak,
                    timestamp = System.currentTimeMillis()
                )
            )
            viewModel.addStudySeconds(elapsedSeconds.toLong())
        }
    }

    val handleExit: () -> Unit = {
        if (!finished && answers.isNotEmpty()) showExitConfirm = true else onBack()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(t.canvas)
    ) {
        if (questions.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("No questions available.", color = t.textSecondary)
                Spacer(Modifier.height(16.dp))
                Box(
                    modifier = Modifier
                        .height(48.dp)
                        .tactileClickable(onClick = onBack)
                        .clip(RoundedCornerShape(999.dp))
                        .background(invertedBg)
                        .padding(horizontal = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Go Back", color = invertedFg, fontWeight = FontWeight.Bold)
                }
            }
        } else if (finished) {
            // --- RESULTS SUMMARY VIEW ---
            val correct = questions.count { answers[it.id] == it.answer }
            val wrong = questions.size - correct
            val accuracy = (correct * 100f / questions.size).toInt()
            val weakTopics = questions
                .filter { answers[it.id] != it.answer }
                .mapNotNull { it.topicTitle.takeIf(String::isNotBlank) }
                .distinct()

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 20.dp,
                    end = 20.dp,
                    top = statusBarTop + 20.dp,
                    bottom = navBarBottom + 32.dp
                ),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                item {
                    BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 28.dp) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressRing(
                                progress = accuracy / 100f,
                                size = 104.dp,
                                strokeWidth = 10.dp,
                                activeColor = if (accuracy >= 60) t.accent else t.error,
                                centerLabel = "$accuracy%"
                            )
                            Spacer(Modifier.height(16.dp))
                            Text(
                                text = "Test Complete!",
                                style = MaterialTheme.typography.headlineMedium,
                                color = t.textPrimary
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = title,
                                style = MaterialTheme.typography.bodySmall,
                                color = t.textSecondary
                            )
                            Spacer(Modifier.height(20.dp))

                            // 3-column stat strip
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(t.elevated)
                                    .padding(vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                ResultStat("Correct", "$correct", t.accentLink)
                                ResultStat("Wrong", "$wrong", t.error)
                                val mm = elapsedSeconds / 60
                                val ss = elapsedSeconds % 60
                                ResultStat("Time", String.format(java.util.Locale.US, "%d:%02d", mm, ss), t.textPrimary)
                            }
                        }
                    }
                }

                if (weakTopics.isNotEmpty()) {
                    item {
                        BioCard(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 22.dp,
                            containerColor = t.errorBg,
                            borderColor = t.error.copy(alpha = 0.28f)
                        ) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                Text(
                                    text = "Weak Topics to Revise",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = t.error
                                )
                                Spacer(Modifier.height(10.dp))
                                weakTopics.forEach { topicName ->
                                    Text(
                                        text = "• $topicName",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = t.textPrimary,
                                        modifier = Modifier.padding(vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (wrong > 0) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .tactileClickable {
                                        viewModel.startMistakeReviewQuiz()
                                        currentIndex = 0
                                        answers.clear()
                                        hintUnlockedIds.clear()
                                        elapsedSeconds = 0
                                        finished = false
                                    }
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(invertedBg),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Review Mistakes",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = invertedFg
                                )
                            }
                        }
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
                            Text(
                                text = "Back to Practice",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = t.textPrimary
                            )
                        }
                    }
                }

                item {
                    Text(
                        text = "Detailed Explanations",
                        style = MaterialTheme.typography.titleLarge,
                        color = t.textPrimary,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }

                items(questions.size) { idx ->
                    val q = questions[idx]
                    val userAns = answers[q.id]
                    val isRight = userAns == q.answer
                    BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            BioBadge(
                                text = if (isRight) "Correct" else "Incorrect",
                                containerColor = if (isRight) t.accentTint else t.errorBg,
                                contentColor = if (isRight) t.accentLink else t.error
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(q.prompt, style = MaterialTheme.typography.titleSmall, color = t.textPrimary)
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Answer: ${q.answer}",
                                style = MaterialTheme.typography.labelLarge,
                                color = t.accentLink
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = q.explanation,
                                style = MaterialTheme.typography.bodySmall,
                                color = t.textSecondary
                            )
                        }
                    }
                }
            }
        } else {
            // --- ACTIVE QUIZ VIEW ---
            val q = questions[currentIndex]
            val selected = answers[q.id]
            val isSaved = q.id in stats.savedQuestionIds

            val remaining = if (timedMinutes > 0) (timedMinutes * 60 - elapsedSeconds).coerceAtLeast(0) else elapsedSeconds
            val timerBg = when {
                timedMinutes > 0 && remaining <= 60 -> t.errorBg
                timedMinutes > 0 && remaining <= 180 -> t.chapterAmberBg
                else -> t.elevated
            }
            val timerFg = when {
                timedMinutes > 0 && remaining <= 60 -> t.error
                timedMinutes > 0 && remaining <= 180 -> t.chapterAmber
                else -> t.textPrimary
            }

            Column(modifier = Modifier.fillMaxSize()) {
                // Focused Exam Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 20.dp, top = statusBarTop + 12.dp, bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .tactileClickable(onClick = handleExit)
                            .clip(CircleShape)
                            .background(t.card)
                            .border(BorderStroke(1.dp, t.border), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Exit",
                            tint = t.textPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Q ${currentIndex + 1} of ${questions.size}",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFeatureSettings = TabularNumsFeature
                            ),
                            color = t.textPrimary,
                            maxLines = 1,
                            softWrap = false
                        )
                        Spacer(Modifier.height(6.dp))
                        ProgressBarLine(
                            progress = (currentIndex + 1).toFloat() / questions.size.toFloat(),
                            color = t.accent,
                            height = 6.dp
                        )
                    }

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(timerBg)
                            .border(BorderStroke(1.dp, timerFg.copy(alpha = 0.25f)), RoundedCornerShape(999.dp))
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Timer,
                            contentDescription = null,
                            tint = timerFg,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = String.format(java.util.Locale.US, "%02d:%02d", remaining / 60, remaining % 60),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFeatureSettings = TabularNumsFeature
                            ),
                            color = timerFg,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                // Scrollable Question + Options
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(
                        start = 20.dp,
                        end = 20.dp,
                        top = 12.dp,
                        bottom = 24.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            BioBadge(text = "1 Mark · Board Pattern", containerColor = t.elevated, contentColor = t.textSecondary)
                            BioBadge(text = q.difficulty, containerColor = t.accentTint, contentColor = t.accentLink)
                        }
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = q.prompt,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontSize = 19.sp,
                                lineHeight = 28.sp
                            ),
                            fontWeight = FontWeight.SemiBold,
                            color = t.textPrimary
                        )
                        Spacer(Modifier.height(12.dp))
                    }

                    items(q.options.size) { optIdx ->
                        val option = q.options[optIdx]
                        val letter = ('A' + optIdx).toString()
                        val isSel = selected == option
                        val isAns = option == q.answer

                        val borderColor = when {
                            selected != null && isAns -> t.accent
                            isSel && !isAns -> t.error
                            else -> t.border
                        }
                        val bg = when {
                            selected != null && isAns -> t.accentTint
                            isSel && !isAns -> t.errorBg
                            else -> t.card
                        }
                        val badgeBg = when {
                            selected != null && isAns -> t.accent
                            isSel && !isAns -> t.error
                            else -> t.elevated
                        }
                        val badgeFg = when {
                            selected != null && (isAns || isSel) -> if (t.isDark) Color.Black else Color.White
                            else -> t.textPrimary
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 56.dp)
                                .tactileClickable(enabled = selected == null) {
                                    answers[q.id] = option
                                    viewModel.recordQuestionAttempt(q.id, option == q.answer)
                                }
                                .clip(RoundedCornerShape(20.dp))
                                .background(bg)
                                .border(
                                    BorderStroke(if (selected != null && (isAns || isSel)) 1.5.dp else 1.dp, borderColor),
                                    RoundedCornerShape(20.dp)
                                )
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(badgeBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = letter,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = badgeFg
                                )
                            }
                            Spacer(Modifier.width(14.dp))
                            Text(
                                text = option,
                                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp),
                                fontWeight = if (isSel || (selected != null && isAns)) FontWeight.SemiBold else FontWeight.Medium,
                                color = t.textPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            if (selected != null && isAns) {
                                Spacer(Modifier.width(8.dp))
                                Icon(Icons.Rounded.Check, contentDescription = null, tint = t.accent, modifier = Modifier.size(20.dp))
                            } else if (isSel && !isAns) {
                                Spacer(Modifier.width(8.dp))
                                Icon(Icons.Rounded.Close, contentDescription = null, tint = t.error, modifier = Modifier.size(20.dp))
                            }
                        }
                    }

                    // Optional Rewarded Ad hint for FREE users ONLY (never shown to Pro users).
                    // Grants 1 helpful concept clue strictly inside the verified SDK reward callback.
                    val hintUnlocked = q.id in hintUnlockedIds
                    if (!isPro && selected == null) {
                        item(key = "rewarded_hint_${q.id}") {
                            if (hintUnlocked) {
                                val rawHint = q.topicTitle.takeIf { it.isNotBlank() }?.let { "Concept area: $it. " }.orEmpty() +
                                    q.explanation.replace(q.answer, "_____", ignoreCase = true)
                                        .substringBefore(".")
                                        .trim()
                                        .let { if (it.isNotBlank()) "$it." else "Focus on the core NCERT definition for this topic." }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 6.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(t.chapterAmberBg)
                                        .padding(14.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.Top,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(Icons.Outlined.Lightbulb, null, tint = t.chapterAmber, modifier = Modifier.size(18.dp))
                                        Column {
                                            Text("Free Hint Unlocked", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = t.chapterAmber)
                                            Spacer(Modifier.height(2.dp))
                                            Text(rawHint, style = MaterialTheme.typography.bodySmall, color = t.textPrimary)
                                        }
                                    }
                                }
                            } else if (entitlement != null && activity != null) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 46.dp)
                                            .tactileClickable(enabled = !adLoading) {
                                                if (adReady) {
                                                    AdsManager.showRewardedAd(
                                                        activity = activity,
                                                        entitlement = entitlement,
                                                        canRequestAds = canRequestAds,
                                                        onRewardEarned = {
                                                            if (q.id !in hintUnlockedIds) {
                                                                hintUnlockedIds.add(q.id)
                                                            }
                                                            Toast.makeText(context, "Free hint unlocked!", Toast.LENGTH_SHORT).show()
                                                        },
                                                        onUnavailable = { reason ->
                                                            Toast.makeText(context, reason, Toast.LENGTH_SHORT).show()
                                                        }
                                                    )
                                                } else {
                                                    AdsManager.preloadRewardedIfAllowed(
                                                        context = context,
                                                        entitlement = entitlement,
                                                        canRequestAds = canRequestAds,
                                                        forceRetry = true
                                                    )
                                                    Toast.makeText(context, "Loading free hint ad...", Toast.LENGTH_SHORT).show()
                                                }
                                            }
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(t.elevated)
                                            .padding(horizontal = 16.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        if (adLoading) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(16.dp),
                                                strokeWidth = 2.dp,
                                                color = t.chapterAmber
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Text(
                                                text = "Loading Free Hint Ad...",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.SemiBold,
                                                color = t.textSecondary
                                            )
                                        } else {
                                            Icon(Icons.Outlined.Lightbulb, null, tint = t.chapterAmber, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(8.dp))
                                            Text(
                                                text = when {
                                                    adReady -> "Watch an Ad to Get a Free Hint"
                                                    adError != null -> "Ad Unavailable · Tap to Retry"
                                                    else -> "Load Free Hint Ad"
                                                },
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.SemiBold,
                                                color = t.textPrimary
                                            )
                                        }
                                    }
                                    if (!adLoading && adError != null) {
                                        Text(
                                            text = adError.orEmpty(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = t.textSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        AnimatedVisibility(visible = selected != null) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(t.accentTint)
                                    .border(BorderStroke(1.dp, t.accent.copy(alpha = 0.25f)), RoundedCornerShape(20.dp))
                                    .padding(16.dp)
                            ) {
                                Column {
                                    Text(
                                        text = "Why this is correct",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = t.accentLink,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = q.explanation,
                                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 20.sp),
                                        color = t.textPrimary
                                    )
                                }
                            }
                        }
                    }
                }

                // Sticky Bottom Quiz Footer
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(frostedFooterBg)
                        .navigationBarsPadding()
                ) {
                    HorizontalDivider(thickness = 1.dp, color = t.navBorder)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .tactileClickable { viewModel.toggleSavedQuestion(q.id) }
                                .clip(CircleShape)
                                .background(if (isSaved) t.accentTint else t.card)
                                .border(BorderStroke(1.dp, if (isSaved) t.accent else t.border), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = "Bookmark question",
                                tint = if (isSaved) t.accent else t.textPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .tactileClickable {
                                    if (currentIndex < questions.lastIndex) currentIndex++ else finished = true
                                }
                                .clip(RoundedCornerShape(999.dp))
                                .background(invertedBg),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (currentIndex < questions.lastIndex) "Next Question" else "Submit Test",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = invertedFg
                            )
                            Spacer(Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = invertedFg,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showExitConfirm) {
        AlertDialog(
            onDismissRequest = { showExitConfirm = false },
            containerColor = t.card,
            titleContentColor = t.textPrimary,
            textContentColor = t.textSecondary,
            title = { Text("Leave test?") },
            text = { Text("Your current test progress won't be saved if you exit now.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showExitConfirm = false
                        onBack()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = t.error)
                ) { Text("Leave") }
            },
            dismissButton = {
                TextButton(
                    onClick = { showExitConfirm = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = t.textSecondary)
                ) { Text("Stay") }
            }
        )
    }
}

@Composable
private fun ResultStat(label: String, value: String, valueColor: Color) {
    val t = BioSprintTokens.colors
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(
                fontSize = 22.sp,
                fontFeatureSettings = TabularNumsFeature
            ),
            fontWeight = FontWeight.Bold,
            color = valueColor
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Normal,
            color = t.textSecondary
        )
    }
}
