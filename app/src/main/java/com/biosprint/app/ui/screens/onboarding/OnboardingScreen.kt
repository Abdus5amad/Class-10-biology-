package com.biosprint.app.ui.screens.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.biosprint.app.ui.components.BioCard
import com.biosprint.app.ui.components.BioSprintLogo
import com.biosprint.app.ui.components.tactileClickable
import com.biosprint.app.ui.theme.BioSprintTokens
import com.biosprint.app.ui.theme.TabularNumsFeature

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    onComplete: (
        name: String,
        board: String,
        dailyGoalMinutes: Int,
        language: String,
        preparationLevel: String,
        studyPriorities: String
    ) -> Unit
) {
    val t = BioSprintTokens.colors
    var step by remember { mutableIntStateOf(0) }
    var prepLevel by remember { mutableStateOf("Regular Student") }
    var dailyGoal by remember { mutableIntStateOf(30) }
    var selectedLanguage by remember { mutableStateOf("English") }
    val priorities = remember { mutableStateListOf("Quick Notes", "Previous Year Questions") }

    val finishOnboarding = {
        onComplete(
            "Student",
            "CBSE (NCERT)",
            dailyGoal,
            selectedLanguage,
            prepLevel,
            priorities.joinToString(",")
        )
    }

    val invertedBg = if (t.isDark) Color.White else Color(0xFF18181B)
    val invertedFg = if (t.isDark) Color.Black else Color.White

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(t.canvas)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        // Top Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                BioSprintLogo(size = 34.dp)
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "SciSprint",
                    style = MaterialTheme.typography.titleMedium,
                    color = t.textPrimary
                )
            }
            Box(
                modifier = Modifier
                    .height(36.dp)
                    .tactileClickable(onClick = finishOnboarding)
                    .clip(RoundedCornerShape(999.dp))
                    .background(t.elevated)
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Skip",
                    style = MaterialTheme.typography.labelLarge,
                    color = t.textSecondary
                )
            }
        }

        Spacer(Modifier.height(28.dp))

        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.TopStart) {
            AnimatedContent(targetState = step, label = "onboarding_step") { current ->
                when (current) {
                    0 -> PreparationLevelStep(
                        selected = prepLevel,
                        onSelect = { prepLevel = it }
                    )
                    1 -> DailyGoalStep(
                        selectedMinutes = dailyGoal,
                        onSelect = { dailyGoal = it }
                    )
                    2 -> LanguageStep(
                        selected = selectedLanguage,
                        onSelect = { selectedLanguage = it }
                    )
                    else -> PrioritiesStep(
                        selected = priorities,
                        onToggle = { item ->
                            if (item in priorities) {
                                if (priorities.size > 1) priorities.remove(item)
                            } else {
                                priorities.add(item)
                            }
                        }
                    )
                }
            }
        }

        // Step Progress Indicator
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 20.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(4) { i ->
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .height(6.dp)
                        .width(if (i == step) 26.dp else 6.dp)
                        .clip(CircleShape)
                        .background(if (i == step) t.accent else t.track)
                )
            }
        }

        // Navigation Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (step > 0) {
                Box(
                    modifier = Modifier
                        .weight(0.4f)
                        .height(54.dp)
                        .tactileClickable { step-- }
                        .clip(RoundedCornerShape(999.dp))
                        .background(t.card)
                        .border(BorderStroke(1.dp, t.border), RoundedCornerShape(999.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Back", style = MaterialTheme.typography.titleSmall, color = t.textPrimary)
                }
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp)
                    .tactileClickable {
                        if (step < 3) step++ else finishOnboarding()
                    }
                    .clip(RoundedCornerShape(999.dp))
                    .background(invertedBg),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (step < 3) "Continue" else "Start Learning",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = invertedFg
                )
            }
        }
    }
}

@Composable
private fun PreparationLevelStep(selected: String, onSelect: (String) -> Unit) {
    val t = BioSprintTokens.colors
    val levels = listOf(
        "Beginner" to "Learn Biology from the basics with clear examples.",
        "Regular Student" to "Understand concepts and revise daily.",
        "Board Exam Preparation" to "Focus on CBSE questions and exam strategy.",
        "Intensive Preparation" to "Complete revision, exam bank & mock tests."
    )
    Column(modifier = Modifier.fillMaxWidth()) {
        Text("STEP 1 OF 4", style = MaterialTheme.typography.labelSmall, color = t.accentLink)
        Spacer(Modifier.height(6.dp))
        Text("Choose your preparation level", style = MaterialTheme.typography.headlineMedium, color = t.textPrimary)
        Spacer(Modifier.height(6.dp))
        Text("We tailor your daily plan — change anytime in Settings.", style = MaterialTheme.typography.bodySmall, color = t.textSecondary)
        Spacer(Modifier.height(22.dp))
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            levels.forEach { (title, desc) ->
                val isSelected = selected == title
                BioCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 22.dp,
                    containerColor = if (isSelected) t.accentTint else t.card,
                    borderColor = if (isSelected) t.accent else t.border,
                    onClick = { onSelect(title) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                            Text(title, style = MaterialTheme.typography.titleMedium, color = t.textPrimary)
                            Spacer(Modifier.height(3.dp))
                            Text(desc, style = MaterialTheme.typography.bodySmall, color = t.textSecondary)
                        }
                        if (isSelected) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = t.accent, modifier = Modifier.size(22.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyGoalStep(selectedMinutes: Int, onSelect: (Int) -> Unit) {
    val t = BioSprintTokens.colors
    val goals = listOf(
        15 to "Quick daily revision",
        30 to "Recommended balanced pace",
        45 to "Deep chapter mastery",
        60 to "Board exam prep mode",
        90 to "Intensive full-syllabus sprint"
    )
    Column(modifier = Modifier.fillMaxWidth()) {
        Text("STEP 2 OF 4", style = MaterialTheme.typography.labelSmall, color = t.accentLink)
        Spacer(Modifier.height(6.dp))
        Text("Select daily study goal", style = MaterialTheme.typography.headlineMedium, color = t.textPrimary)
        Spacer(Modifier.height(6.dp))
        Text("Build a consistent learning streak every day.", style = MaterialTheme.typography.bodySmall, color = t.textSecondary)
        Spacer(Modifier.height(22.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            goals.forEach { (mins, subtitle) ->
                val isSelected = selectedMinutes == mins
                BioCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 22.dp,
                    containerColor = if (isSelected) t.accentTint else t.card,
                    borderColor = if (isSelected) t.accent else t.border,
                    onClick = { onSelect(mins) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) t.accent else t.elevated),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${mins}m",
                                style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = TabularNumsFeature),
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) (if (t.isDark) Color.Black else Color.White) else t.textPrimary
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "$mins minutes / day",
                                style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = TabularNumsFeature),
                                color = t.textPrimary
                            )
                            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = t.textSecondary)
                        }
                        if (isSelected) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = t.accent, modifier = Modifier.size(22.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LanguageStep(selected: String, onSelect: (String) -> Unit) {
    val t = BioSprintTokens.colors
    val options = listOf(
        "English" to "Standard CBSE NCERT English interface",
        "हिंदी (Hindi)" to "सरल हिंदी में मुख्य इंटरफ़ेस व शब्द"
    )
    Column(modifier = Modifier.fillMaxWidth()) {
        Text("STEP 3 OF 4", style = MaterialTheme.typography.labelSmall, color = t.accentLink)
        Spacer(Modifier.height(6.dp))
        Text("Select preferred language", style = MaterialTheme.typography.headlineMedium, color = t.textPrimary)
        Spacer(Modifier.height(6.dp))
        Text("Switch anytime instantly inside Settings.", style = MaterialTheme.typography.bodySmall, color = t.textSecondary)
        Spacer(Modifier.height(22.dp))
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            options.forEach { (label, desc) ->
                val isSelected = selected == label
                BioCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 24.dp,
                    containerColor = if (isSelected) t.accentTint else t.card,
                    borderColor = if (isSelected) t.accent else t.border,
                    onClick = { onSelect(label) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(label, style = MaterialTheme.typography.titleLarge, color = t.textPrimary)
                            Spacer(Modifier.height(4.dp))
                            Text(desc, style = MaterialTheme.typography.bodySmall, color = t.textSecondary)
                        }
                        if (isSelected) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = t.accent, modifier = Modifier.size(24.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PrioritiesStep(selected: List<String>, onToggle: (String) -> Unit) {
    val t = BioSprintTokens.colors
    val items = listOf(
        "Quick Notes",
        "Previous Year Questions",
        "Flashcards",
        "Mock Tests",
        "Diagram Practice"
    )
    Column(modifier = Modifier.fillMaxWidth()) {
        Text("STEP 4 OF 4", style = MaterialTheme.typography.labelSmall, color = t.accentLink)
        Spacer(Modifier.height(6.dp))
        Text("Choose your study priorities", style = MaterialTheme.typography.headlineMedium, color = t.textPrimary)
        Spacer(Modifier.height(6.dp))
        Text("Pick one or more areas to focus on first.", style = MaterialTheme.typography.bodySmall, color = t.textSecondary)
        Spacer(Modifier.height(22.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items.forEach { item ->
                val isSelected = item in selected
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .tactileClickable { onToggle(item) }
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (isSelected) t.accentTint else t.card)
                        .border(
                            BorderStroke(if (isSelected) 1.5.dp else 1.dp, if (isSelected) t.accent else t.border),
                            RoundedCornerShape(18.dp)
                        )
                        .padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = item,
                        style = MaterialTheme.typography.titleSmall,
                        color = if (isSelected) t.textPrimary else t.textSecondary,
                        maxLines = 1
                    )
                    // Fixed-width circle slot — zero layout shift on toggle
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) t.accent else Color.Transparent)
                            .border(
                                BorderStroke(1.5.dp, if (isSelected) t.accent else t.border),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = if (t.isDark) Color.Black else Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
