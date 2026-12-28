package com.biosprint.app.ui.screens.physics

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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.biosprint.app.ui.components.BioBadge
import com.biosprint.app.ui.components.BioCard
import com.biosprint.app.ui.components.InlinePhysicsDiagram
import com.biosprint.app.ui.components.tactileClickable
import com.biosprint.app.ui.theme.BioSprintTokens
import com.biosprint.app.ui.theme.TabularNumsFeature
import com.biosprint.app.ui.viewmodel.MainViewModel

@Composable
fun PhysicsChapterScreen(
    chapterId: String,
    viewModel: MainViewModel,
    onBack: () -> Unit,
    onOpenTopic: (String) -> Unit,
    onStartQuiz: (String) -> Unit,
    onStartFlashcards: (String) -> Unit
) {
    val t = BioSprintTokens.colors
    val settings by viewModel.settings.collectAsState()
    val stats by viewModel.stats.collectAsState()
    val isHindi = settings.language.equals("Hindi", ignoreCase = true)
    val ch = viewModel.physicsRepository.getChapter(chapterId) ?: return
    val topics = remember(chapterId, isHindi) { viewModel.physicsRepository.getTopicsForChapter(chapterId, isHindi) }
    val physAccent = if (t.isDark) Color(0xFF818CF8) else Color(0xFF4F46E5)
    val physBg = if (t.isDark) Color(0x1F818CF8) else Color(0x1A4F46E5)
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Column(modifier = Modifier.fillMaxSize().background(t.canvas)) {
        Row(modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = statusBarTop + 14.dp, bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(40.dp).tactileClickable(onClick = onBack).clip(CircleShape).background(t.card).border(BorderStroke(1.dp, t.border), CircleShape), contentAlignment = Alignment.Center) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = t.textPrimary, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(ch.number, style = MaterialTheme.typography.labelSmall, color = physAccent)
                Text(if (isHindi && ch.hindiTitle.isNotBlank()) ch.hindiTitle else ch.title, style = MaterialTheme.typography.titleLarge, color = t.textPrimary)
            }
        }
        LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = navBarBottom + 36.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(modifier = Modifier.weight(1f).height(46.dp).tactileClickable { onStartQuiz(chapterId) }.clip(RoundedCornerShape(999.dp)).background(physAccent), contentAlignment = Alignment.Center) {
                        Text(if (isHindi) "अध्याय क्विज़" else "Chapter Quiz", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = if (t.isDark) Color.Black else Color.White)
                    }
                    Box(modifier = Modifier.weight(1f).height(46.dp).tactileClickable { onStartFlashcards(chapterId) }.clip(RoundedCornerShape(999.dp)).background(t.card).border(BorderStroke(1.dp, t.border), RoundedCornerShape(999.dp)), contentAlignment = Alignment.Center) {
                        Text(if (isHindi) "फ़्लैशकार्ड्स" else "Flashcards", style = MaterialTheme.typography.labelLarge, color = t.textPrimary)
                    }
                }
            }
            items(topics, key = { it.id }) { topic ->
                val done = topic.id in stats.completedTopicIds
                BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp, onClick = { onOpenTopic(topic.id) }) {
                    Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(if (done) t.accentTint else physBg), contentAlignment = Alignment.Center) {
                            if (done) Icon(Icons.Rounded.Check, null, tint = t.accent, modifier = Modifier.size(18.dp))
                            else Text("${topic.order}", style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = TabularNumsFeature), color = physAccent)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(topic.title, style = MaterialTheme.typography.titleMedium, color = t.textPrimary)
                            Text("${topic.readingTime} · ${topic.questions.size} Qs", style = MaterialTheme.typography.bodySmall, color = t.textSecondary)
                        }
                        Icon(Icons.Outlined.ChevronRight, null, tint = t.textTertiary, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun PhysicsTopicScreen(topicId: String, viewModel: MainViewModel, onBack: () -> Unit) {
    val t = BioSprintTokens.colors
    val settings by viewModel.settings.collectAsState()
    val stats by viewModel.stats.collectAsState()
    val isHindi = settings.language.equals("Hindi", ignoreCase = true)
    val topic = remember(topicId, isHindi) { viewModel.physicsRepository.getTopic(topicId, isHindi) } ?: return
    val isCompleted = topic.id in stats.completedTopicIds
    val physAccent = if (t.isDark) Color(0xFF818CF8) else Color(0xFF4F46E5)
    val physBg = if (t.isDark) Color(0x1F818CF8) else Color(0x1A4F46E5)
    val selected = remember(topicId) { mutableStateMapOf<String, String>() }
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Column(modifier = Modifier.fillMaxSize().background(t.canvas)) {
        Row(modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = statusBarTop + 14.dp, bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(40.dp).tactileClickable(onClick = onBack).clip(CircleShape).background(t.card).border(BorderStroke(1.dp, t.border), CircleShape), contentAlignment = Alignment.Center) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = t.textPrimary, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(14.dp))
            Text(topic.title, style = MaterialTheme.typography.titleLarge, color = t.textPrimary, modifier = Modifier.weight(1f), maxLines = 2)
        }
        LazyColumn(modifier = Modifier.weight(1f), contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item { Text(topic.intro, style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 26.sp), color = t.textSecondary) }
            item {
                BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        BioBadge(text = if (isHindi) "त्वरित नोट्स" else "QUICK NOTES", containerColor = physBg, contentColor = physAccent)
                        Spacer(Modifier.height(10.dp))
                        topic.notes.forEachIndexed { idx, line ->
                            Text("${idx + 1}. $line", style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 24.sp), color = t.textPrimary, modifier = Modifier.padding(vertical = 4.dp))
                        }
                    }
                }
            }
            if (topic.formulas.isNotEmpty()) {
                item {
                    BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp, containerColor = physBg, borderColor = physAccent.copy(alpha = 0.3f)) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Text(if (isHindi) "प्रमुख सूत्र" else "Key Formulas", style = MaterialTheme.typography.titleSmall, color = physAccent)
                            Spacer(Modifier.height(8.dp))
                            topic.formulas.forEach { f ->
                                Text(f, style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = TabularNumsFeature), fontWeight = FontWeight.Bold, color = t.textPrimary, modifier = Modifier.padding(vertical = 3.dp))
                            }
                        }
                    }
                }
            }

            // Inline Scientific Visual Diagram (Reflection law, Vision defects, Ohm's law graph, Bar magnet field lines)
            item {
                InlinePhysicsDiagram(topicId = topic.id, isHindi = isHindi)
            }
            if (topic.memoryTrick.isNotBlank()) {
                item {
                    BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp, containerColor = t.chapterAmberBg, borderColor = t.chapterAmber.copy(alpha = 0.3f)) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Text(if (isHindi) "याद रखने की ट्रिक" else "MEMORY TRICK", style = MaterialTheme.typography.labelSmall, color = t.chapterAmber)
                            Spacer(Modifier.height(6.dp))
                            Text(topic.memoryTrick, style = MaterialTheme.typography.bodyMedium, color = t.textPrimary)
                        }
                    }
                }
            }
            item { Text(if (isHindi) "अभ्यास प्रश्न (${topic.questions.size})" else "Practice Questions (${topic.questions.size})", style = MaterialTheme.typography.titleLarge, color = t.textPrimary) }
            items(topic.questions, key = { it.id }) { q ->
                val sel = selected[q.id]
                BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(q.prompt, style = MaterialTheme.typography.titleSmall, color = t.textPrimary)
                        Spacer(Modifier.height(10.dp))
                        q.options.forEach { opt ->
                            val isSel = sel == opt
                            val isAns = opt == q.answer
                            val bg = when { sel != null && isAns -> t.accentTint; isSel && !isAns -> t.errorBg; else -> t.elevated }
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).tactileClickable(enabled = sel == null) { selected[q.id] = opt; viewModel.recordQuestionAttempt(q.id, opt == q.answer) }.clip(RoundedCornerShape(14.dp)).background(bg).padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(opt, style = MaterialTheme.typography.bodyMedium, color = t.textPrimary, modifier = Modifier.weight(1f))
                                if (sel != null && isAns) Icon(Icons.Rounded.Check, null, tint = t.accent, modifier = Modifier.size(18.dp))
                                else if (isSel && !isAns) Icon(Icons.Rounded.Close, null, tint = t.error, modifier = Modifier.size(18.dp))
                            }
                        }
                        AnimatedVisibility(visible = sel != null) {
                            Text(if (isHindi) "व्याख्या: ${q.explanation}" else "Explanation: ${q.explanation}", style = MaterialTheme.typography.bodySmall, color = t.accentLink, modifier = Modifier.padding(top = 8.dp))
                        }
                    }
                }
            }
        }
        Row(modifier = Modifier.fillMaxWidth().background(t.navBar).padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = navBarBottom + 12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().height(50.dp).tactileClickable { viewModel.toggleTopicCompleted(topic.id) }.clip(RoundedCornerShape(999.dp)).background(if (isCompleted) t.accent else physAccent),
                horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(if (isCompleted) Icons.Rounded.Check else Icons.Outlined.CheckCircle, null, tint = if (t.isDark) Color.Black else Color.White, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(if (isCompleted) (if (isHindi) "पूर्ण ✓" else "Completed ✓") else (if (isHindi) "विषय पूर्ण चिह्नित करें" else "Mark Topic as Done"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = if (t.isDark) Color.Black else Color.White)
            }
        }
    }
}
