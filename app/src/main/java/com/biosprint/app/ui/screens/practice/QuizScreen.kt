package com.biosprint.app.ui.screens.practice

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.biosprint.app.data.model.TestResultRecord
import com.biosprint.app.ui.components.BioBadge
import com.biosprint.app.ui.components.CircularProgressRing
import com.biosprint.app.ui.components.ProgressBarLine
import com.biosprint.app.ui.theme.CoralError
import com.biosprint.app.ui.theme.EmeraldPrimary
import com.biosprint.app.ui.viewmodel.MainViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val session by viewModel.activeQuiz.collectAsState()
    val questions = session?.questions.orEmpty()
    val title = session?.title ?: "Practice Quiz"
    val timedMinutes = session?.timedMinutes ?: 0

    var currentIndex by remember { mutableIntStateOf(0) }
    val answers = remember { mutableStateMapOf<String, String>() }
    var elapsedSeconds by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }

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
            val weak = questions.filter { answers[it.id] != it.answer }.mapNotNull { it.topicTitle.takeIf(String::isNotBlank) }.distinct()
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

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        if (!finished && questions.isNotEmpty()) {
                            Text("Question ${currentIndex + 1} of ${questions.size}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (!finished) {
                        val remaining = if (timedMinutes > 0) (timedMinutes * 60 - elapsedSeconds).coerceAtLeast(0) else elapsedSeconds
                        val mm = remaining / 60
                        val ss = remaining % 60
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.padding(end = 12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.Timer, contentDescription = null, modifier = Modifier.size(15.dp), tint = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.width(4.dp))
                                Text(String.format("%02d:%02d", mm, ss), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        if (questions.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("No questions available.")
                Spacer(Modifier.height(12.dp))
                Button(onClick = onBack) { Text("Go Back") }
            }
        } else if (finished) {
            val correct = questions.count { answers[it.id] == it.answer }
            val wrong = questions.size - correct
            val accuracy = (correct * 100f / questions.size).toInt()
            val weakTopics = questions.filter { answers[it.id] != it.answer }.mapNotNull { it.topicTitle.takeIf(String::isNotBlank) }.distinct()

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressRing(
                                progress = accuracy / 100f,
                                size = 96.dp,
                                strokeWidth = 10.dp,
                                activeColor = if (accuracy >= 60) EmeraldPrimary else CoralError,
                                centerLabel = "$accuracy%"
                            )
                            Spacer(Modifier.height(12.dp))
                            Text("Test Complete!", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                                Text("Correct: $correct", color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                                Text("Wrong: $wrong", color = CoralError, fontWeight = FontWeight.Bold)
                                Text("Time: ${elapsedSeconds}s", color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }

                if (weakTopics.isNotEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = CoralError.copy(alpha = 0.08f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Topics to Revise", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = CoralError)
                                Spacer(Modifier.height(6.dp))
                                weakTopics.forEach { t ->
                                    Text("• $t", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }

                item {
                    Text("Detailed Explanations", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }

                items(questions.size) { idx ->
                    val q = questions[idx]
                    val userAns = answers[q.id]
                    val isRight = userAns == q.answer
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                BioBadge(
                                    text = if (isRight) "Correct" else "Incorrect",
                                    containerColor = if (isRight) EmeraldPrimary.copy(alpha = 0.14f) else CoralError.copy(alpha = 0.14f),
                                    contentColor = if (isRight) EmeraldPrimary else CoralError
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(q.prompt, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(4.dp))
                            Text("Answer: ${q.answer}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = EmeraldPrimary)
                            Text(q.explanation, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }

                item {
                    Button(
                        onClick = onBack,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(52.dp)
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Done", fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            val q = questions[currentIndex]
            val selected = answers[q.id]
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(innerPadding)
                    .padding(16.dp)
            ) {
                ProgressBarLine(progress = (currentIndex + 1).toFloat() / questions.size.toFloat())
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BioBadge(text = q.difficulty)
                    if (q.topicTitle.isNotBlank()) {
                        BioBadge(
                            text = q.topicTitle,
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(q.prompt, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(18.dp))

                q.options.forEach { option ->
                    val isSel = selected == option
                    val isAns = option == q.answer
                    val bg = when {
                        selected != null && isAns -> EmeraldPrimary.copy(alpha = 0.2f)
                        isSel && !isAns -> CoralError.copy(alpha = 0.2f)
                        else -> MaterialTheme.colorScheme.surface
                    }
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp)
                            .clickable(enabled = selected == null) {
                                answers[q.id] = option
                                viewModel.recordQuestionAttempt(q.id, option == q.answer)
                            },
                        shape = RoundedCornerShape(14.dp),
                        color = bg,
                        tonalElevation = 1.dp
                    ) {
                        Text(
                            text = option,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = if (isSel || (selected != null && isAns)) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }

                AnimatedVisibility(visible = selected != null) {
                    Surface(
                        modifier = Modifier.fillMaxWidth().padding(top = 14.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("Explanation", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(4.dp))
                            Text(q.explanation, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }

                Spacer(Modifier.weight(1f))

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    if (currentIndex > 0) {
                        OutlinedButton(
                            onClick = { currentIndex-- },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).height(52.dp)
                        ) { Text("Previous") }
                    }
                    Button(
                        onClick = {
                            if (currentIndex < questions.lastIndex) currentIndex++ else finished = true
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).height(52.dp)
                    ) {
                        Text(
                            if (currentIndex < questions.lastIndex) "Next Question" else "Submit Test",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
