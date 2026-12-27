package com.biosprint.app.ui.screens.notes

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.biosprint.app.data.model.PracticeQuestion
import com.biosprint.app.ui.components.BioBadge
import com.biosprint.app.ui.components.ScientificDiagramCard
import com.biosprint.app.ui.theme.AmberAccent
import com.biosprint.app.ui.theme.CoralError
import com.biosprint.app.ui.theme.EmeraldPrimary
import com.biosprint.app.ui.theme.SkyInfo
import com.biosprint.app.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TopicDetailScreen(
    topicId: String,
    viewModel: MainViewModel,
    onBack: () -> Unit,
    onNavigateTopic: (String) -> Unit
) {
    val topic = viewModel.getTopic(topicId) ?: return
    val chapter = viewModel.getChapter(topic.chapterId)
    val chapterTopics = viewModel.getTopicsForChapter(topic.chapterId)
    val currentIndex = chapterTopics.indexOfFirst { it.id == topic.id }
    val nextTopic = chapterTopics.getOrNull(currentIndex + 1)

    val stats by viewModel.stats.collectAsState()
    val isCompleted = topic.id in stats.completedTopicIds
    val isBookmarked = topic.id in stats.bookmarkedTopicIds

    val enterTime = remember(topicId) { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(topicId) {
        viewModel.markTopicOpened(topicId)
    }
    DisposableEffect(topicId) {
        onDispose {
            val spentSecs = ((System.currentTimeMillis() - enterTime.longValue) / 1000L).coerceIn(0L, 1800L)
            if (spentSecs >= 5L) viewModel.addStudySeconds(spentSecs)
        }
    }

    val selectedMcq = remember(topicId) { mutableStateMapOf<String, String>() }
    val revealedAnswers = remember(topicId) { mutableStateMapOf<String, Boolean>() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = chapter?.let { "${it.number} · Topic ${topic.order}" } ?: "Quick Notes",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = topic.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.toggleTopicBookmarked(topic.id) }) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = "Bookmark",
                            tint = if (isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1-2. Title + Simple Intro
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f))
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            BioBadge(text = topic.difficulty)
                            BioBadge(
                                text = topic.readingTime,
                                containerColor = MaterialTheme.colorScheme.surface,
                                contentColor = MaterialTheme.colorScheme.onSurface
                            )
                            BioBadge(
                                text = "${topic.questions.size} Practice Qs",
                                containerColor = MaterialTheme.colorScheme.surface,
                                contentColor = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(topic.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(6.dp))
                        Text(topic.intro, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }

            // 3. Concise Line-by-Line Quick Notes
            item {
                SectionCard(title = "Quick Notes", accent = EmeraldPrimary) {
                    topic.notes.forEachIndexed { idx, line ->
                        Row(
                            modifier = Modifier.padding(vertical = 5.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 3.dp)
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(EmeraldPrimary.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${idx + 1}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldPrimary
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Text(line, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            // 5. Labelled Interactive Scientific Diagram
            if (topic.diagramId != "none") {
                item {
                    ScientificDiagramCard(
                        diagramId = topic.diagramId,
                        title = topic.diagramTitle,
                        caption = topic.diagramCaption
                    )
                }
            }

            // 4. Essential Concept Explanation
            item {
                SectionCard(title = "Understand the Concept", accent = SkyInfo) {
                    Text(topic.conceptExplanation, style = MaterialTheme.typography.bodyMedium)
                }
            }

            // 6. Important Definitions
            if (topic.definitions.isNotEmpty()) {
                item {
                    SectionCard(title = "Important Definitions", accent = EmeraldPrimary) {
                        topic.definitions.forEach { def ->
                            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                                Text(def.term, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Text(def.definition, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }

            // 7. Important Terminology Chips
            if (topic.terminology.isNotEmpty()) {
                item {
                    Column {
                        Text("Key Terminology", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            topic.terminology.forEach { term ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    tonalElevation = 1.dp
                                ) {
                                    Text(
                                        text = term,
                                        style = MaterialTheme.typography.labelLarge,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 8. Daily Life Examples
            if (topic.dailyExamples.isNotEmpty()) {
                item {
                    SectionCard(title = "Real-Life Examples", accent = AmberAccent) {
                        topic.dailyExamples.forEach { ex ->
                            Row(modifier = Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.Top) {
                                Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = AmberAccent, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(ex, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }

            // 9. Exam-Focused Key Points
            if (topic.examPoints.isNotEmpty()) {
                item {
                    SectionCard(title = "Exam-Focused Key Points", accent = EmeraldPrimary) {
                        topic.examPoints.forEach { pt ->
                            Row(modifier = Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.Top) {
                                Icon(Icons.Rounded.Star, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(pt, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }

            // 10. Common Student Mistakes
            if (topic.commonMistakes.isNotEmpty()) {
                item {
                    SectionCard(title = "Common Mistakes to Avoid", accent = CoralError) {
                        topic.commonMistakes.forEach { mk ->
                            Row(modifier = Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.Top) {
                                Icon(Icons.Rounded.Warning, contentDescription = null, tint = CoralError, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(mk, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }

            // 11-12. Topic-Specific Practice Questions (4-5 per topic)
            item {
                Column {
                    Text(
                        text = "Topic Practice Questions (${topic.questions.size})",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Test what you just studied with instant feedback & explanations.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            items(topic.questions.size) { index ->
                val q = topic.questions[index]
                InlineTopicQuestionCard(
                    number = index + 1,
                    question = q,
                    selectedOption = selectedMcq[q.id],
                    isRevealed = revealedAnswers[q.id] == true,
                    isSaved = q.id in stats.savedQuestionIds,
                    onSelectOption = { opt ->
                        if (selectedMcq[q.id] == null) {
                            selectedMcq[q.id] = opt
                            revealedAnswers[q.id] = true
                            viewModel.recordQuestionAttempt(q.id, opt == q.answer)
                        }
                    },
                    onToggleReveal = {
                        revealedAnswers[q.id] = !(revealedAnswers[q.id] ?: false)
                    },
                    onToggleSave = { viewModel.toggleSavedQuestion(q.id) }
                )
            }

            // Complete & Next Topic Actions
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { viewModel.toggleTopicCompleted(topic.id) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isCompleted) MaterialTheme.colorScheme.surfaceVariant else EmeraldPrimary,
                            contentColor = if (isCompleted) MaterialTheme.colorScheme.onSurface else Color.White
                        )
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (isCompleted) "Completed ✓ (Tap to undo)" else "Mark Topic as Completed",
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (nextTopic != null) {
                        OutlinedButton(
                            onClick = { onNavigateTopic(nextTopic.id) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text("Next: ${nextTopic.title}", maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                            Spacer(Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    accent: Color,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(18.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(accent)
                )
                Spacer(Modifier.width(8.dp))
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
private fun InlineTopicQuestionCard(
    number: Int,
    question: PracticeQuestion,
    selectedOption: String?,
    isRevealed: Boolean,
    isSaved: Boolean,
    onSelectOption: (String) -> Unit,
    onToggleReveal: () -> Unit,
    onToggleSave: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    BioBadge(text = "Q$number · ${question.type.replace("_", " ")}")
                    BioBadge(
                        text = question.difficulty,
                        containerColor = if (question.difficulty == "Medium") AmberAccent.copy(alpha = 0.16f) else EmeraldPrimary.copy(alpha = 0.14f),
                        contentColor = if (question.difficulty == "Medium") AmberAccent else EmeraldPrimary
                    )
                }
                IconButton(onClick = onToggleSave, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = "Save question",
                        tint = if (isSaved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            Text(question.prompt, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)

            if (question.options.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                question.options.forEach { option ->
                    val isSelected = selectedOption == option
                    val isAnswer = option == question.answer
                    val bg = when {
                        selectedOption != null && isAnswer -> EmeraldPrimary.copy(alpha = 0.18f)
                        isSelected && !isAnswer -> CoralError.copy(alpha = 0.18f)
                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                    }
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable { onSelectOption(option) },
                        shape = RoundedCornerShape(12.dp),
                        color = bg
                    ) {
                        Text(
                            text = option,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (isSelected || (selectedOption != null && isAnswer)) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        )
                    }
                }
            } else {
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onToggleReveal,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(if (isRevealed) "Hide Answer" else "Show Answer & Explanation")
                }
            }

            AnimatedVisibility(visible = isRevealed) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Answer: ${question.answer}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = question.explanation,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }
    }
}
