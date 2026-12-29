package com.biosprint.app.ui.screens.ai

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.ThumbDown
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.biosprint.app.data.ai.AiTutorReply
import com.biosprint.app.data.ai.AnswerEvaluation
import com.biosprint.app.data.ai.BioSprintAiEngine
import com.biosprint.app.data.ai.NumericalSolution
import com.biosprint.app.data.ai.OnlineAiClient
import com.biosprint.app.data.ai.TutorConversationContext
import com.biosprint.app.ui.components.BioBadge
import com.biosprint.app.ui.components.BioCard
import com.biosprint.app.ui.components.tactileClickable
import com.biosprint.app.ui.theme.BioSprintTokens
import com.biosprint.app.ui.theme.TabularNumsFeature
import com.biosprint.app.ui.viewmodel.MainViewModel

@Composable
fun AiHubScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit,
    onOpenTutor: () -> Unit,
    onOpenSolver: () -> Unit,
    onOpenPlanner: () -> Unit,
    onOpenEvaluator: () -> Unit,
    onGenerateAiQuiz: () -> Unit
) {
    val t = BioSprintTokens.colors
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Column(modifier = Modifier.fillMaxSize().background(t.canvas)) {
        AiHeader("AI Science Suite", "Secure Cloud AI Tutor (Gemini) + Smart Study Tools", statusBarTop, onBack)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = navBarBottom + 36.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, containerColor = t.accentTint, borderColor = t.accent.copy(alpha = 0.28f)) {
                    Text(
                        text = if (OnlineAiClient.isConfigured) {
                            "Online AI Tutor connected via SciSprint Secure Cloud Proxy (Gemini). Zero API keys are stored in this APK."
                        } else {
                            "Online AI backend URL is not configured in this build."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = t.textPrimary,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
            item { AiHubTile("AI Science Tutor", "Biology, Chemistry & Physics · Greetings + Follow-ups + ELI10", Icons.Outlined.AutoAwesome, t.accent, t.accentTint, onOpenTutor) }
            item { AiHubTile("Numerical Solver", "Deterministic step-by-step calculator (Ohm, Power, Mirror, Lens)", Icons.Outlined.Calculate, t.chapterSky, t.chapterSkyBg, onOpenSolver) }
            item { AiHubTile("Smart Study Planner", "Personalized daily plan from your real progress & mistakes", Icons.Outlined.CalendarToday, t.chapterAmber, t.chapterAmberBg, onOpenPlanner) }
            item { AiHubTile("Written-Answer Evaluator", "Instant NCERT keyword check & estimated feedback", Icons.Outlined.EditNote, t.chapterViolet, t.chapterVioletBg, onOpenEvaluator) }
            item { AiHubTile("AI Practice Quiz", "Generate a fresh 20-question mixed Science practice quiz", Icons.Outlined.Quiz, t.accent, t.accentTint, onGenerateAiQuiz) }
        }
    }
}

@Composable
private fun AiHubTile(title: String, subtitle: String, icon: ImageVector, accent: Color, accentBg: Color, onClick: () -> Unit) {
    val t = BioSprintTokens.colors
    BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp, onClick = onClick) {
        Row(modifier = Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(accentBg), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = accent, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = t.textPrimary)
                Spacer(Modifier.height(2.dp))
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = t.textSecondary)
            }
            Icon(Icons.Outlined.ChevronRight, null, tint = t.textTertiary, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
fun AiTutorScreen(viewModel: MainViewModel, onBack: () -> Unit) {
    val t = BioSprintTokens.colors
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val settings by viewModel.settings.collectAsState()
    val isHindi = settings.language.contains("हिंदी") || settings.language.equals("Hindi", ignoreCase = true)

    var input by remember { mutableStateOf("") }
    var searchQuery by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("ALL") }
    var responseMode by remember { mutableStateOf("SIMPLE") }
    var voiceLocale by remember(isHindi) {
        mutableStateOf(if (isHindi) VoiceLocale.HINDI else VoiceLocale.ENGLISH)
    }
    var chatContext by remember { mutableStateOf(TutorConversationContext()) }
    val messages = remember { mutableStateListOf<Pair<String, AiTutorReply>>() }
    val recentSearches = remember { mutableStateListOf<String>() }
    val feedbackMap = remember { mutableStateMapOf<Int, Boolean>() }
    val listState = rememberLazyListState()
    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()
    var activeJob by remember { mutableStateOf<Job?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var lastFailedInfo by remember { mutableStateOf<Triple<String, String, AiTutorReply>?>(null) }
    // Honest connection state: CONNECTING | ONLINE | UNAVAILABLE | OFFLINE
    var liveStatus by remember { mutableStateOf(if (OnlineAiClient.isConfigured) "CONNECTING" else "OFFLINE") }

    fun refreshConnectionStatus() {
        if (!OnlineAiClient.isConfigured) {
            liveStatus = "OFFLINE"
            return
        }
        scope.launch {
            liveStatus = "CONNECTING"
            val health = OnlineAiClient.checkHealth()
            liveStatus = when {
                health.reachable -> "ONLINE"
                health.message.startsWith("HTTP ") -> "UNAVAILABLE"
                else -> "OFFLINE"
            }
        }
    }

    val voiceController = rememberVoiceInputController(context) { recognizedText ->
        input = if (input.isBlank()) recognizedText else "$input $recognizedText"
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            voiceController.startListening(voiceLocale)
        } else {
            Toast.makeText(
                context,
                if (isHindi) "आवाज़ से प्रश्न पूछने के लिए माइक्रोफोन अनुमति दें।" else "Microphone permission denied. Enable it in Settings to use voice input.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    fun triggerMic() {
        if (voiceController.isListening) {
            voiceController.stopListening()
            return
        }
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            voiceController.startListening(voiceLocale)
        } else {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            activeJob?.cancel()
            voiceController.release()
        }
    }

    LaunchedEffect(Unit) {
        refreshConnectionStatus()
    }

    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    LaunchedEffect(messages.size, isLoading, lastFailedInfo) {
        val extra = (if (isLoading) 1 else 0) + (if (lastFailedInfo != null) 1 else 0)
        val targetIndex = messages.size - 1 + extra
        if (targetIndex >= 0) {
            listState.animateScrollToItem(targetIndex)
        }
    }

    fun send(text: String, replaceIndex: Int? = null, fromSearch: Boolean = false) {
        val clean = text.trim()
        if (clean.isEmpty() || isLoading) return
        if (voiceController.isListening) voiceController.cancel()
        lastFailedInfo = null

        if (clean.length >= 3 && !recentSearches.contains(clean)) {
            recentSearches.add(0, clean)
            if (recentSearches.size > 6) recentSearches.removeAt(recentSearches.lastIndex)
        }
        val (offlineReply, nextCtx) = BioSprintAiEngine.askTutor(
            query = clean,
            preferredSubject = subject,
            explainLikeIm10 = (responseMode == "ELI10"),
            isHindi = isHindi,
            viewModel = viewModel,
            context = chatContext,
            responseMode = responseMode
        )
        chatContext = nextCtx
        if (fromSearch) {
            searchQuery = ""
        } else if (replaceIndex == null) {
            input = ""
        }
        focusManager.clearFocus()

        if (!OnlineAiClient.isConfigured) {
            liveStatus = "OFFLINE"
            if (replaceIndex != null && replaceIndex in messages.indices) {
                messages[replaceIndex] = clean to offlineReply
            } else {
                messages.add(clean to offlineReply)
            }
            return
        }

        val histSnapshot = (if (replaceIndex != null) messages.take(replaceIndex) else messages.toList())
            .map { it.first to it.second.body }

        isLoading = true
        liveStatus = "CONNECTING"
        activeJob?.cancel()
        activeJob = scope.launch {
            val onlineResult = OnlineAiClient.askOnlineTutor(
                query = clean,
                subject = subject,
                board = settings.selectedBoard,
                language = if (isHindi) "Hindi" else "English",
                responseMode = responseMode,
                retrievedContext = "${offlineReply.title}\n${offlineReply.body}",
                history = histSnapshot
            )
            isLoading = false
            onlineResult.fold(
                onSuccess = { aiReply ->
                    liveStatus = "ONLINE"
                    if (replaceIndex != null && replaceIndex in messages.indices) {
                        messages[replaceIndex] = clean to aiReply
                    } else {
                        messages.add(clean to aiReply)
                    }
                },
                onFailure = { err ->
                    val msg = err.message ?: "Connection error"
                    liveStatus = if (msg.contains("unreachable", ignoreCase = true) || msg.contains("UnknownHost", ignoreCase = true)) {
                        "OFFLINE"
                    } else {
                        "UNAVAILABLE"
                    }
                    // Never silently replace a failed online AI request with offline notes.
                    // Preserve the student's question with Retry + optional explicit offline view.
                    lastFailedInfo = Triple(clean, msg, offlineReply)
                }
            )
        }
    }

    val liveSuggestions = remember(searchQuery, subject, isHindi) {
        BioSprintAiEngine.searchTopics(searchQuery, subject, isHindi, viewModel, limit = 5)
            .distinctBy { it.second.lowercase() }
    }

    Column(modifier = Modifier.fillMaxSize().background(t.canvas).imePadding()) {
        // 1. Clean Header with honest connection status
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
            Column(modifier = Modifier.weight(1f)) {
                Text("AI Science Tutor", style = MaterialTheme.typography.titleLarge, color = t.textPrimary)
                val (badgeText, badgeBg, badgeFg) = when (liveStatus) {
                    "ONLINE" -> Triple("ONLINE AI", t.accentTint, t.accentLink)
                    "CONNECTING" -> Triple("CONNECTING...", t.elevated, t.textSecondary)
                    "UNAVAILABLE" -> Triple("AI UNAVAILABLE · TAP TO RETRY", t.errorBg, t.error)
                    else -> Triple("OFFLINE · TAP TO RETRY", t.elevated, t.textSecondary)
                }
                Box(modifier = Modifier.tactileClickable { if (liveStatus == "OFFLINE" || liveStatus == "UNAVAILABLE") refreshConnectionStatus() }) {
                    BioBadge(text = badgeText, containerColor = badgeBg, contentColor = badgeFg)
                }
            }
            if (messages.isNotEmpty() || lastFailedInfo != null) {
                Box(
                    modifier = Modifier.size(38.dp).tactileClickable {
                        activeJob?.cancel()
                        isLoading = false
                        messages.clear()
                        feedbackMap.clear()
                        lastFailedInfo = null
                        chatContext = TutorConversationContext()
                        Toast.makeText(context, "Conversation cleared", Toast.LENGTH_SHORT).show()
                    }.clip(CircleShape).background(t.card).border(BorderStroke(1.dp, t.border), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.DeleteOutline, "Clear chat", tint = t.textSecondary, modifier = Modifier.size(18.dp))
                }
            }
        }

        // 2. Subject Filter Chips
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp).horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                "ALL" to (if (isHindi) "सभी" else "All"),
                "BIOLOGY" to (if (isHindi) "जीव विज्ञान" else "Biology"),
                "CHEMISTRY" to (if (isHindi) "रसायन" else "Chemistry"),
                "PHYSICS" to (if (isHindi) "भौतिक" else "Physics")
            ).forEach { (id, lbl) ->
                val sel = subject == id
                Box(
                    modifier = Modifier.tactileClickable { subject = id }
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (sel) t.accent else t.card)
                        .border(BorderStroke(1.dp, if (sel) t.accent else t.border), RoundedCornerShape(999.dp))
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Text(lbl, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = if (sel) (if (t.isDark) Color.Black else Color.White) else t.textSecondary)
                }
            }
        }

        // 3. Learning Mode Chips (5 modes including NCERT & Board Answer)
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp).horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                "SIMPLE" to (if (isHindi) "सरल उत्तर" else "Simple"),
                "ELI10" to (if (isHindi) "आसान भाषा" else "ELI10"),
                "NCERT" to (if (isHindi) "NCERT उत्तर" else "NCERT"),
                "BOARD" to (if (isHindi) "बोर्ड उत्तर" else "Board Answer"),
                "REVISION" to (if (isHindi) "त्वरित रिवीजन" else "Quick Revision")
            ).forEach { (modeId, lbl) ->
                val sel = responseMode == modeId
                Box(
                    modifier = Modifier.tactileClickable { responseMode = modeId }
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (sel) t.accentTint else t.elevated)
                        .border(BorderStroke(1.dp, if (sel) t.accent else t.border), RoundedCornerShape(999.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(lbl, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, color = if (sel) t.accentLink else t.textSecondary)
                }
            }
        }

        // 4. Explain Like I'm 10 toggle (explicitly placed above topic search)
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                if (isHindi) "आसान भाषा मोड (ELI10)" else "Explain Like I'm 10",
                style = MaterialTheme.typography.labelLarge,
                color = t.textPrimary
            )
            Switch(
                checked = responseMode == "ELI10",
                onCheckedChange = { checked -> responseMode = if (checked) "ELI10" else "SIMPLE" },
                colors = SwitchDefaults.colors(checkedTrackColor = t.accent)
            )
        }

        // 5. Topic Search Bar — placed BELOW subject, mode chips & ELI10 toggle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .height(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(t.elevated)
                .border(BorderStroke(1.dp, t.border), RoundedCornerShape(14.dp))
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Outlined.Search, null, tint = t.textTertiary, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (searchQuery.isEmpty()) {
                    Text(
                        if (isHindi) "अध्याय या विषय खोजें..." else "Search chapters or topics...",
                        style = MaterialTheme.typography.bodySmall,
                        color = t.textTertiary,
                        maxLines = 1
                    )
                }
                BasicTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            val top = liveSuggestions.firstOrNull()?.second ?: searchQuery.trim()
                            if (top.isNotBlank()) send(top, fromSearch = true)
                        }
                    ),
                    textStyle = MaterialTheme.typography.bodySmall.copy(color = t.textPrimary),
                    cursorBrush = SolidColor(t.accent),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (searchQuery.isNotEmpty()) {
                Icon(
                    Icons.Rounded.Close,
                    "Clear search",
                    tint = t.textSecondary,
                    modifier = Modifier.size(18.dp).tactileClickable { searchQuery = "" }
                )
            }
        }

        // Live Topic Suggestions (strictly filtered by selected subject, deduplicated)
        AnimatedVisibility(visible = liveSuggestions.isNotEmpty(), enter = fadeIn(), exit = fadeOut()) {
            BioCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 2.dp), cornerRadius = 16.dp) {
                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    liveSuggestions.forEachIndexed { idx, (subjLbl, title) ->
                        Row(
                            modifier = Modifier.fillMaxWidth().tactileClickable { send(title, fromSearch = true) }.padding(horizontal = 14.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(title, style = MaterialTheme.typography.bodySmall, color = t.textPrimary, modifier = Modifier.weight(1f))
                            BioBadge(text = subjLbl, containerColor = t.accentTint, contentColor = t.accentLink)
                        }
                        if (idx < liveSuggestions.lastIndex) HorizontalDivider(thickness = 1.dp, color = t.divider)
                    }
                }
            }
        }

        HorizontalDivider(modifier = Modifier.padding(top = 4.dp), thickness = 1.dp, color = t.divider)

        // 5. Chat Conversation Area
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (messages.isEmpty() && !isLoading && lastFailedInfo == null) {
                item(key = "empty_state") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (recentSearches.isNotEmpty()) {
                            Text(if (isHindi) "हाल की खोज:" else "Recent searches:", style = MaterialTheme.typography.labelLarge, color = t.textSecondary)
                            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                recentSearches.forEach { rs ->
                                    Box(modifier = Modifier.tactileClickable { send(rs) }.clip(RoundedCornerShape(999.dp)).background(t.elevated).border(BorderStroke(1.dp, t.border), RoundedCornerShape(999.dp)).padding(horizontal = 12.dp, vertical = 6.dp)) {
                                        Text(rs, style = MaterialTheme.typography.labelSmall, color = t.textPrimary)
                                    }
                                }
                            }
                        }
                        Text(if (isHindi) "पूछकर देखें (टाइप करें या बोलें):" else "Try asking (type or speak):", style = MaterialTheme.typography.labelLarge, color = t.textSecondary)
                        val starters = if (isHindi) {
                            listOf("प्रकाश संश्लेषण के संक्षिप्त नोट्स दो", "ओम का नियम क्या है?", "अम्ल और क्षारक समझाओ", "कार्बन यौगिक के संक्षिप्त नोट्स")
                        } else {
                            listOf("Short notes on photosynthesis", "What is Ohm's law?", "Explain acids and bases", "Give me short notes on carbon compounds")
                        }
                        starters.forEach { prompt ->
                            BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp, onClick = { send(prompt) }) {
                                Text(prompt, style = MaterialTheme.typography.bodyMedium, color = t.textPrimary, modifier = Modifier.padding(14.dp))
                            }
                        }
                    }
                }
            }
            itemsIndexed(messages, key = { idx, _ -> "msg_$idx" }) { idx, (question, reply) ->
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        Box(modifier = Modifier.clip(RoundedCornerShape(18.dp)).background(t.accent).padding(horizontal = 14.dp, vertical = 10.dp)) {
                            Text(question, style = MaterialTheme.typography.bodyMedium, color = if (t.isDark) Color.Black else Color.White)
                        }
                    }
                    BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    BioBadge(text = reply.subject, containerColor = t.accentTint, contentColor = t.accentLink)
                                    val isLive = reply.modeLabel.contains("ONLINE", ignoreCase = true)
                                    BioBadge(
                                        text = if (isLive) "LIVE AI" else "OFFLINE",
                                        containerColor = if (isLive) t.accentTint else t.elevated,
                                        contentColor = if (isLive) t.accentLink else t.textSecondary
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(
                                        Icons.Outlined.ContentCopy, "Copy", tint = t.textTertiary,
                                        modifier = Modifier.size(18.dp).tactileClickable {
                                            clipboard.setText(AnnotatedString("${reply.title}\n${reply.body}"))
                                            Toast.makeText(context, "Copied!", Toast.LENGTH_SHORT).show()
                                        }
                                    )
                                    Icon(
                                        Icons.Outlined.Share, "Share", tint = t.textTertiary,
                                        modifier = Modifier.size(18.dp).tactileClickable {
                                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(Intent.EXTRA_TEXT, "${reply.title}\n\n${reply.body}\n\n— SciSprint")
                                            }
                                            context.startActivity(Intent.createChooser(shareIntent, "Share Answer"))
                                        }
                                    )
                                    Icon(
                                        Icons.Outlined.Refresh, "Regenerate", tint = t.textTertiary,
                                        modifier = Modifier.size(18.dp).tactileClickable { send(question, replaceIndex = idx) }
                                    )
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(reply.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = t.textPrimary)
                            Spacer(Modifier.height(6.dp))
                            AiMarkdownText(rawText = reply.body)
                            reply.formulaOrTip?.let {
                                Spacer(Modifier.height(8.dp))
                                Text("Key Tip / Formula: $it", style = MaterialTheme.typography.labelMedium, color = t.accentLink)
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(reply.sourceNote, style = MaterialTheme.typography.labelSmall, color = t.textTertiary, modifier = Modifier.weight(1f))
                                if (!reply.isGreeting) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Icon(
                                            Icons.Outlined.ThumbUp, "Helpful",
                                            tint = if (feedbackMap[idx] == true) t.accent else t.textTertiary,
                                            modifier = Modifier.size(16.dp).tactileClickable { feedbackMap[idx] = true }
                                        )
                                        Icon(
                                            Icons.Outlined.ThumbDown, "Not helpful",
                                            tint = if (feedbackMap[idx] == false) t.error else t.textTertiary,
                                            modifier = Modifier.size(16.dp).tactileClickable { feedbackMap[idx] = false }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            if (isLoading) {
                item(key = "loading_indicator") {
                    BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = t.accent)
                            Text(
                                if (isHindi) "AI उत्तर तैयार हो रहा है..." else "Thinking with live AI...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = t.textSecondary
                            )
                        }
                    }
                }
            }
            lastFailedInfo?.let { (failedQ, errReason, offlineFallback) ->
                item(key = "failed_banner") {
                    BioCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 18.dp,
                        containerColor = t.errorBg,
                        borderColor = t.error.copy(alpha = 0.35f)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Couldn't reach live Gemini AI", style = MaterialTheme.typography.titleSmall, color = t.error)
                            Text(errReason, style = MaterialTheme.typography.bodySmall, color = t.textPrimary)
                            Text("Your question: \"$failedQ\"", style = MaterialTheme.typography.labelSmall, color = t.textSecondary)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 4.dp)) {
                                Box(
                                    modifier = Modifier.tactileClickable { send(failedQ) }
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(t.accent)
                                        .padding(horizontal = 14.dp, vertical = 6.dp)
                                ) {
                                    Text("Retry", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = if (t.isDark) Color.Black else Color.White)
                                }
                                Box(
                                    modifier = Modifier.tactileClickable {
                                        input = failedQ
                                        lastFailedInfo = null
                                    }
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(t.card)
                                        .border(BorderStroke(1.dp, t.border), RoundedCornerShape(999.dp))
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text("Edit", style = MaterialTheme.typography.labelMedium, color = t.textPrimary)
                                }
                                Box(
                                    modifier = Modifier.tactileClickable {
                                        messages.add(
                                            failedQ to offlineFallback.copy(
                                                modeLabel = "OFFLINE NOTES",
                                                sourceNote = "User-requested offline fallback · Not generated by Gemini"
                                            )
                                        )
                                        lastFailedInfo = null
                                    }
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(t.elevated)
                                        .border(BorderStroke(1.dp, t.border), RoundedCornerShape(999.dp))
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text("Offline Notes", style = MaterialTheme.typography.labelMedium, color = t.textSecondary)
                                }
                            }
                        }
                    }
                }
            }
        }

        // 6. Voice Listening / Error Banner (only visible when mic active or error occurs)
        AnimatedVisibility(visible = voiceController.isListening || voiceController.errorMessage != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(t.card)
                    .border(BorderStroke(1.dp, if (voiceController.isListening) t.accent.copy(alpha = 0.4f) else t.error.copy(alpha = 0.35f)))
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (voiceController.isListening) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = t.accent)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Listening (${voiceLocale.displayLabel})...",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = t.accentLink
                        )
                        if (voiceController.partialText.isNotEmpty()) {
                            Text(voiceController.partialText, style = MaterialTheme.typography.bodySmall, color = t.textPrimary, maxLines = 2)
                        }
                    }
                    // Cycle EN / HI / UR voice language
                    Box(
                        modifier = Modifier.tactileClickable {
                            val next = when (voiceLocale) {
                                VoiceLocale.ENGLISH -> VoiceLocale.HINDI
                                VoiceLocale.HINDI -> VoiceLocale.URDU
                                VoiceLocale.URDU -> VoiceLocale.ENGLISH
                            }
                            voiceLocale = next
                            voiceController.cancel()
                            voiceController.startListening(next)
                        }.clip(RoundedCornerShape(999.dp)).background(t.elevated).padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(voiceLocale.shortLabel, style = MaterialTheme.typography.labelSmall, color = t.textPrimary)
                    }
                    Box(
                        modifier = Modifier.tactileClickable { voiceController.cancel() }
                            .clip(RoundedCornerShape(999.dp))
                            .background(t.errorBg)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text("Cancel", style = MaterialTheme.typography.labelSmall, color = t.error)
                    }
                } else {
                    Text(
                        voiceController.errorMessage.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = t.error,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        Icons.Rounded.Close,
                        "Dismiss",
                        tint = t.textSecondary,
                        modifier = Modifier.size(18.dp).tactileClickable { voiceController.clearError() }
                    )
                }
            }
        }

        // 7. Chat Composer with Microphone (never auto-sends) + Send button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(t.navBar)
                .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = navBarBottom + 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(t.card)
                    .border(BorderStroke(1.dp, t.border), RoundedCornerShape(999.dp))
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (input.isEmpty()) {
                    Text(
                        if (isHindi) "कोई भी विज्ञान प्रश्न पूछें..." else "Ask any Science question...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = t.textTertiary,
                        maxLines = 1
                    )
                }
                BasicTextField(
                    value = input,
                    onValueChange = { input = it },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { if (input.isNotBlank() && !isLoading) send(input) }),
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = t.textPrimary),
                    cursorBrush = SolidColor(t.accent),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            // Microphone button (English / Hindi / Urdu via SpeechRecognizer)
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .tactileClickable { triggerMic() }
                    .clip(CircleShape)
                    .background(if (voiceController.isListening) t.errorBg else t.elevated)
                    .border(BorderStroke(1.dp, if (voiceController.isListening) t.error else t.border), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (voiceController.isListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                    contentDescription = if (voiceController.isListening) "Stop listening" else "Voice input",
                    tint = if (voiceController.isListening) t.error else t.accent,
                    modifier = Modifier.size(20.dp)
                )
            }
            // Separate Send button
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .tactileClickable { if (!isLoading && input.isNotBlank()) send(input) }
                    .clip(CircleShape)
                    .background(if (isLoading || input.isBlank()) t.elevated else t.accent),
                contentAlignment = Alignment.Center
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = t.accent)
                } else {
                    Icon(
                        Icons.AutoMirrored.Rounded.Send,
                        "Send",
                        tint = if (input.isBlank()) t.textTertiary else if (t.isDark) Color.Black else Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun AiNumericalSolverScreen(onBack: () -> Unit) {
    val t = BioSprintTokens.colors
    val physAccent = if (t.isDark) Color(0xFF818CF8) else Color(0xFF4F46E5)
    var mode by remember { mutableStateOf("OHM_I") }
    var v1 by remember { mutableStateOf("12") }
    var v2 by remember { mutableStateOf("4") }
    var solution by remember { mutableStateOf<NumericalSolution?>(BioSprintAiEngine.solveDeterministic("OHM_I", "12", "4")) }
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val modes = listOf(
        Triple("OHM_I", "I = V/R", "Voltage V" to "Resistance Ω"),
        Triple("OHM_V", "V = IR", "Current A" to "Resistance Ω"),
        Triple("POWER", "P = VI", "Voltage V" to "Current A"),
        Triple("CURRENT_Q", "I = Q/t", "Charge C" to "Time s"),
        Triple("MIRROR_V", "Mirror v", "f (cm)" to "u (cm)"),
        Triple("LENS_V", "Lens v", "f (cm)" to "u (cm)")
    )
    val labels = modes.first { it.first == mode }.third

    Column(modifier = Modifier.fillMaxSize().background(t.canvas)) {
        AiHeader("Numerical Solver", "Deterministic calculation engine — verified steps", statusBarTop, onBack)
        LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = navBarBottom + 36.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item {
                Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    modes.forEach { (key, label, _) ->
                        val active = mode == key
                        Box(modifier = Modifier.height(36.dp).tactileClickable { mode = key; solution = BioSprintAiEngine.solveDeterministic(key, v1, v2) }.clip(RoundedCornerShape(999.dp)).background(if (active) physAccent else t.card).border(BorderStroke(1.dp, if (active) physAccent else t.border), RoundedCornerShape(999.dp)).padding(horizontal = 14.dp), contentAlignment = Alignment.Center) {
                            Text(label, style = MaterialTheme.typography.labelMedium, color = if (active) (if (t.isDark) Color.Black else Color.White) else t.textSecondary)
                        }
                    }
                }
            }
            item {
                BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        NumInputRow(labels.first, v1) { v1 = it }
                        NumInputRow(labels.second, v2) { v2 = it }
                        Box(modifier = Modifier.fillMaxWidth().height(48.dp).tactileClickable { solution = BioSprintAiEngine.solveDeterministic(mode, v1, v2) }.clip(RoundedCornerShape(999.dp)).background(physAccent), contentAlignment = Alignment.Center) {
                            Text("Calculate & Verify Steps", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = if (t.isDark) Color.Black else Color.White)
                        }
                    }
                }
            }
            solution?.let { sol ->
                item {
                    BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            BioBadge(text = "VERIFIED CALCULATION", containerColor = t.accentTint, contentColor = t.accentLink)
                            Spacer(Modifier.height(4.dp))
                            Text(sol.title, style = MaterialTheme.typography.titleMedium, color = t.textPrimary)
                            Text("Given: ${sol.given}", style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = TabularNumsFeature), color = t.textSecondary)
                            Text("Required: ${sol.required}", style = MaterialTheme.typography.bodyMedium, color = t.textSecondary)
                            Text("Formula: ${sol.formula}", style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = TabularNumsFeature), color = physAccent)
                            Text("Substitution: ${sol.substitution}", style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = TabularNumsFeature), color = t.textPrimary)
                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), thickness = 1.dp, color = t.divider)
                            Text("Final Answer: ${sol.result}", style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = TabularNumsFeature), color = t.accentLink)
                            Text(sol.unitNote, style = MaterialTheme.typography.labelSmall, color = t.textTertiary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NumInputRow(label: String, value: String, onValueChange: (String) -> Unit) {
    val t = BioSprintTokens.colors
    Column {
        Text(label, style = MaterialTheme.typography.labelMedium, color = t.textSecondary)
        Spacer(Modifier.height(4.dp))
        Box(modifier = Modifier.fillMaxWidth().height(46.dp).clip(RoundedCornerShape(14.dp)).background(t.elevated).border(BorderStroke(1.dp, t.border), RoundedCornerShape(14.dp)).padding(horizontal = 14.dp), contentAlignment = Alignment.CenterStart) {
            BasicTextField(value = value, onValueChange = onValueChange, singleLine = true, textStyle = MaterialTheme.typography.titleSmall.copy(color = t.textPrimary, fontFeatureSettings = TabularNumsFeature), cursorBrush = SolidColor(t.accent), modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
fun AiStudyPlannerScreen(viewModel: MainViewModel, onBack: () -> Unit) {
    val t = BioSprintTokens.colors
    val tasks = remember { BioSprintAiEngine.buildDailyPlan(viewModel) }
    val doneMap = remember { mutableStateMapOf<String, Boolean>() }
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Column(modifier = Modifier.fillMaxSize().background(t.canvas)) {
        AiHeader("Smart Study Planner", "Generated from your real progress & goal", statusBarTop, onBack)
        LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = navBarBottom + 36.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(tasks, key = { it.id }) { task ->
                val done = doneMap[task.id] == true
                BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp, containerColor = if (done) t.accentTint else t.card, onClick = { doneMap[task.id] = !done }) {
                    Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(26.dp).clip(CircleShape).background(if (done) t.accent else Color.Transparent).border(BorderStroke(1.5.dp, if (done) t.accent else t.border), CircleShape), contentAlignment = Alignment.Center) {
                            if (done) Icon(Icons.Rounded.Check, null, tint = if (t.isDark) Color.Black else Color.White, modifier = Modifier.size(16.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${task.subject} · ${task.minutes} min", style = MaterialTheme.typography.labelSmall, color = t.accentLink)
                            Text(task.title, style = MaterialTheme.typography.titleSmall, color = t.textPrimary)
                            Text(task.subtitle, style = MaterialTheme.typography.bodySmall, color = t.textSecondary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AiAnswerEvaluatorScreen(onBack: () -> Unit) {
    val t = BioSprintTokens.colors
    val samples = listOf(
        Triple("What is photosynthesis?", listOf("sunlight", "chlorophyll", "glucose", "carbon dioxide", "oxygen"), "Plants make food using sunlight, chlorophyll, water, and CO2."),
        Triple("State Ohm's Law.", listOf("potential difference", "current", "proportional", "temperature", "resistance"), "At constant temperature, V is directly proportional to I."),
        Triple("What is a neutralisation reaction?", listOf("acid", "base", "salt", "water"), "Acid reacts with a base to form salt and water.")
    )
    var idx by remember { mutableStateOf(0) }
    var text by remember { mutableStateOf("") }
    var eval by remember { mutableStateOf<AnswerEvaluation?>(null) }
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Column(modifier = Modifier.fillMaxSize().background(t.canvas)) {
        AiHeader("Answer Evaluator", "Estimated keyword feedback (not official CBSE marks)", statusBarTop, onBack)
        LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = navBarBottom + 36.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    samples.forEachIndexed { i, _ ->
                        val active = idx == i
                        Box(modifier = Modifier.height(34.dp).tactileClickable { idx = i; text = ""; eval = null }.clip(RoundedCornerShape(999.dp)).background(if (active) t.accentTint else t.card).border(BorderStroke(1.dp, if (active) t.accent else t.border), RoundedCornerShape(999.dp)).padding(horizontal = 14.dp), contentAlignment = Alignment.Center) {
                            Text("Q${i + 1}", style = MaterialTheme.typography.labelMedium, color = if (active) t.accentLink else t.textSecondary)
                        }
                    }
                }
            }
            item {
                BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(samples[idx].first, style = MaterialTheme.typography.titleMedium, color = t.textPrimary)
                        Spacer(Modifier.height(12.dp))
                        Box(modifier = Modifier.fillMaxWidth().height(110.dp).clip(RoundedCornerShape(16.dp)).background(t.elevated).border(BorderStroke(1.dp, t.border), RoundedCornerShape(16.dp)).padding(14.dp)) {
                            if (text.isEmpty()) Text("Write your answer here...", style = MaterialTheme.typography.bodyMedium, color = t.textTertiary)
                            BasicTextField(value = text, onValueChange = { text = it }, textStyle = MaterialTheme.typography.bodyMedium.copy(color = t.textPrimary), cursorBrush = SolidColor(t.accent), modifier = Modifier.fillMaxSize())
                        }
                        Spacer(Modifier.height(12.dp))
                        Box(modifier = Modifier.fillMaxWidth().height(48.dp).tactileClickable { eval = BioSprintAiEngine.evaluateAnswer(text, samples[idx].second) }.clip(RoundedCornerShape(999.dp)).background(t.accent), contentAlignment = Alignment.Center) {
                            Text("Evaluate Answer", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = if (t.isDark) Color.Black else Color.White)
                        }
                    }
                }
            }
            item {
                AnimatedVisibility(visible = eval != null) {
                    eval?.let { res ->
                        BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp, containerColor = t.accentTint, borderColor = t.accent.copy(alpha = 0.25f)) {
                            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(res.estimatedLabel, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = t.accentLink)
                                Text(res.feedback, style = MaterialTheme.typography.bodySmall, color = t.textPrimary)
                                if (res.matchedKeywords.isNotEmpty()) Text("Matched: ${res.matchedKeywords.joinToString(", ")}", style = MaterialTheme.typography.labelSmall, color = t.accentLink)
                                if (res.missingKeywords.isNotEmpty()) Text("Missing: ${res.missingKeywords.joinToString(", ")}", style = MaterialTheme.typography.labelSmall, color = t.error)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AiHeader(title: String, subtitle: String, statusBarTop: Dp, onBack: () -> Unit) {
    val t = BioSprintTokens.colors
    Row(modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = statusBarTop + 14.dp, bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(40.dp).tactileClickable(onClick = onBack).clip(CircleShape).background(t.card).border(BorderStroke(1.dp, t.border), CircleShape), contentAlignment = Alignment.Center) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = t.textPrimary, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column {
            Text(title, style = MaterialTheme.typography.headlineMedium, color = t.textPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = t.textSecondary)
        }
    }
}
