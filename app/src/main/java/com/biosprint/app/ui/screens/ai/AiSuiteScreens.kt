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
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.OfflinePin
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.ThumbDown
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.biosprint.app.data.ai.AiTutorReply
import com.biosprint.app.data.ai.AnswerEvaluation
import com.biosprint.app.data.ai.BioSprintAiEngine
import com.biosprint.app.data.ai.MatchConfidence
import com.biosprint.app.data.ai.NumericalSolution
import com.biosprint.app.data.ai.OfflineTutorStorage
import com.biosprint.app.data.ai.TutorConversationContext
import com.biosprint.app.ui.components.BioBadge
import com.biosprint.app.ui.components.BioCard
import com.biosprint.app.ui.components.tactileClickable
import com.biosprint.app.ui.theme.BioSprintTokens
import com.biosprint.app.ui.theme.TabularNumsFeature
import com.biosprint.app.ui.viewmodel.MainViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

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
    val engine = remember(viewModel) { BioSprintAiEngine.getOfflineEngine(viewModel) }
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Column(modifier = Modifier.fillMaxSize().background(t.canvas)) {
        AiHeader("Science Study Suite", "100% Offline — No Internet Required", statusBarTop, onBack)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = navBarBottom + 36.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, containerColor = t.accentTint, borderColor = t.accent.copy(alpha = 0.28f)) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Outlined.OfflinePin, null, tint = t.accentLink, modifier = Modifier.size(20.dp))
                        Text(
                            text = "100% Offline — ${engine.knowledgeEntryCount()} verified local Biology, Chemistry & Physics entries bundled on your device. No questions leave your phone.",
                            style = MaterialTheme.typography.bodySmall,
                            color = t.textPrimary
                        )
                    }
                }
            }
            item { AiHubTile("Offline Science Tutor", "Biology, Chemistry & Physics · Search, Formulas, EN & HI", Icons.Outlined.AutoAwesome, t.accent, t.accentTint, onOpenTutor) }
            item { AiHubTile("Numerical Solver", "Deterministic step-by-step calculator (Ohm, Power, Mirror, Lens)", Icons.Outlined.Calculate, t.chapterSky, t.chapterSkyBg, onOpenSolver) }
            item { AiHubTile("Smart Study Planner", "Personalized daily plan from your real progress & mistakes", Icons.Outlined.CalendarToday, t.chapterAmber, t.chapterAmberBg, onOpenPlanner) }
            item { AiHubTile("Written-Answer Evaluator", "Instant NCERT keyword check & estimated feedback", Icons.Outlined.EditNote, t.chapterViolet, t.chapterVioletBg, onOpenEvaluator) }
            item { AiHubTile("Practice Quiz Generator", "Generate a fresh 20-question mixed Science practice quiz", Icons.Outlined.Quiz, t.accent, t.accentTint, onGenerateAiQuiz) }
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
    var isHindi by remember(settings.language) {
        mutableStateOf(settings.language.contains("हिंदी") || settings.language.equals("Hindi", ignoreCase = true))
    }

    val engine = remember(viewModel) { BioSprintAiEngine.getOfflineEngine(viewModel) }

    var input by remember { mutableStateOf("") }
    var searchQuery by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("ALL") }
    var chapterFilter by remember { mutableStateOf("ALL") }
    var responseMode by remember { mutableStateOf("SIMPLE") }
    var voiceLocale by remember(isHindi) {
        mutableStateOf(if (isHindi) VoiceLocale.HINDI else VoiceLocale.ENGLISH)
    }
    var chatContext by remember { mutableStateOf(TutorConversationContext()) }
    val messages = remember { mutableStateListOf<Pair<String, AiTutorReply>>() }
    val recentSearches = remember { mutableStateListOf<String>() }
    var bookmarkedKeys by remember { mutableStateOf(OfflineTutorStorage.loadBookmarkedTitles(context)) }
    val feedbackMap = remember { mutableStateMapOf<Int, Boolean>() }
    val listState = rememberLazyListState()
    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()

    // Load persisted local chat history & recent searches once (off UI blocking)
    LaunchedEffect(Unit) {
        val (savedHistory, savedRecent) = withContext(Dispatchers.IO) {
            OfflineTutorStorage.loadHistory(context) to OfflineTutorStorage.loadRecentSearches(context)
        }
        if (messages.isEmpty() && savedHistory.isNotEmpty()) {
            messages.addAll(savedHistory)
        }
        if (recentSearches.isEmpty() && savedRecent.isNotEmpty()) {
            recentSearches.addAll(savedRecent)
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
        onDispose { voiceController.release() }
    }

    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    fun send(text: String, fromSearch: Boolean = false) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        if (voiceController.isListening) voiceController.cancel()

        if (clean.length >= 3 && !recentSearches.contains(clean)) {
            recentSearches.add(0, clean)
            if (recentSearches.size > 8) recentSearches.removeAt(recentSearches.lastIndex)
            val snapshot = recentSearches.toList()
            scope.launch(Dispatchers.IO) { OfflineTutorStorage.saveRecentSearches(context, snapshot) }
        }
        if (fromSearch) {
            searchQuery = ""
        } else {
            input = ""
        }
        focusManager.clearFocus()

        scope.launch {
            val (reply, nextCtx) = withContext(Dispatchers.Default) {
                engine.ask(
                    query = clean,
                    preferredSubject = subject,
                    chapterFilter = if (chapterFilter == "ALL") null else chapterFilter,
                    responseMode = responseMode,
                    isHindi = isHindi,
                    context = chatContext
                )
            }
            chatContext = nextCtx
            messages.add(clean to reply)
            val histSnapshot = messages.toList()
            launch(Dispatchers.IO) { OfflineTutorStorage.saveHistory(context, histSnapshot) }
        }
    }

    val availableChapters = remember(subject) {
        engine.chaptersForSubject(subject)
    }

    val liveSuggestions = remember(searchQuery, subject, chapterFilter, isHindi) {
        engine.searchSuggestions(
            query = searchQuery,
            preferredSubject = subject,
            chapterFilter = if (chapterFilter == "ALL") null else chapterFilter,
            isHindi = isHindi,
            limit = 6
        )
    }

    Column(modifier = Modifier.fillMaxSize().background(t.canvas).imePadding()) {
        // 1. Header — explicit 100% Offline badge + EN/HI toggle + Clear History
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = statusBarTop + 14.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(44.dp).tactileClickable(onClick = onBack).clip(CircleShape).background(t.card).border(BorderStroke(1.dp, t.border), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = t.textPrimary, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    if (isHindi) "ऑफ़लाइन साइंस ट्यूटर" else "Science Tutor",
                    style = MaterialTheme.typography.titleLarge,
                    color = t.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                BioBadge(
                    text = if (isHindi) "100% ऑफ़लाइन — इंटरनेट की आवश्यकता नहीं" else "100% Offline — No Internet Required",
                    containerColor = t.accentTint,
                    contentColor = t.accentLink
                )
            }
            Spacer(Modifier.width(8.dp))
            // Language Toggle (EN / हिंदी)
            Box(
                modifier = Modifier
                    .height(36.dp)
                    .tactileClickable { isHindi = !isHindi }
                    .clip(RoundedCornerShape(999.dp))
                    .background(t.elevated)
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    if (isHindi) "EN" else "हिंदी",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = t.accentLink
                )
            }
            if (messages.isNotEmpty()) {
                Spacer(Modifier.width(6.dp))
                Box(
                    modifier = Modifier.size(40.dp).tactileClickable {
                        messages.clear()
                        feedbackMap.clear()
                        chatContext = TutorConversationContext()
                        scope.launch(Dispatchers.IO) { OfflineTutorStorage.clearHistory(context) }
                        Toast.makeText(
                            context,
                            if (isHindi) "चैट इतिहास साफ़ कर दिया गया" else "Local chat history cleared",
                            Toast.LENGTH_SHORT
                        ).show()
                    }.clip(CircleShape).background(t.card),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.DeleteOutline, "Clear chat history", tint = t.textSecondary, modifier = Modifier.size(18.dp))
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
                    modifier = Modifier.tactileClickable {
                        subject = id
                        chapterFilter = "ALL"
                    }
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (sel) t.accent else t.elevated)
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(lbl, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = if (sel) (if (t.isDark) Color.Black else Color.White) else t.textSecondary)
                }
            }
        }

        // 3. Chapter Filter Chips (shown cleanly when a subject is selected)
        AnimatedVisibility(visible = subject != "ALL" && availableChapters.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp).horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val allSel = chapterFilter == "ALL"
                Box(
                    modifier = Modifier.tactileClickable { chapterFilter = "ALL" }
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (allSel) t.accentTint else t.elevated)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(if (isHindi) "सभी अध्याय" else "All Chapters", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, color = if (allSel) t.accentLink else t.textSecondary)
                }
                availableChapters.forEach { ch ->
                    val sel = chapterFilter == ch.id
                    Box(
                        modifier = Modifier.tactileClickable { chapterFilter = ch.id }
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (sel) t.accentTint else t.elevated)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            if (isHindi) ch.nameHi else ch.name,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium,
                            color = if (sel) t.accentLink else t.textSecondary,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // 4. Answer Mode Chips
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp).horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                "SIMPLE" to (if (isHindi) "सरल उत्तर" else "Simple"),
                "ELI10" to (if (isHindi) "आसान भाषा" else "Like I'm 10"),
                "NCERT" to (if (isHindi) "NCERT उत्तर" else "NCERT"),
                "BOARD" to (if (isHindi) "बोर्ड उत्तर" else "Board Answer"),
                "REVISION" to (if (isHindi) "त्वरित रिवीजन" else "Bullet Notes")
            ).forEach { (modeId, lbl) ->
                val sel = responseMode == modeId
                Box(
                    modifier = Modifier.tactileClickable { responseMode = modeId }
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (sel) t.accentTint else t.elevated)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(lbl, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, color = if (sel) t.accentLink else t.textSecondary)
                }
            }
        }

        // 5. Offline Search Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .height(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(t.elevated)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Outlined.Search, null, tint = t.textTertiary, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (searchQuery.isEmpty()) {
                    Text(
                        if (isHindi) "ऑफ़लाइन विषय, सूत्र या परिभाषा खोजें..." else "Search offline topics, formulas or terms...",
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

        // Instant Local Topic Suggestions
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

        // 6. Conversation Area
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (messages.isEmpty()) {
                item(key = "empty_state") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (recentSearches.isNotEmpty()) {
                            Text(if (isHindi) "हाल के प्रश्न:" else "Recent questions:", style = MaterialTheme.typography.labelLarge, color = t.textSecondary)
                            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                recentSearches.forEach { rs ->
                                    Box(modifier = Modifier.tactileClickable { send(rs) }.clip(RoundedCornerShape(999.dp)).background(t.elevated).padding(horizontal = 12.dp, vertical = 7.dp)) {
                                        Text(rs, style = MaterialTheme.typography.labelSmall, color = t.textPrimary)
                                    }
                                }
                            }
                        }
                        Text(
                            if (isHindi) "सुझाए गए प्रश्न (${engine.knowledgeEntryCount()} सत्यापित ऑफ़लाइन प्रविष्टियाँ):"
                            else "Suggested questions (${engine.knowledgeEntryCount()} verified offline entries):",
                            style = MaterialTheme.typography.labelLarge,
                            color = t.textSecondary
                        )
                        val starters = if (isHindi) {
                            listOf(
                                "प्रकाश संश्लेषण क्या है?",
                                "ओम का नियम क्या है?",
                                "अम्ल और क्षारक समझाओ",
                                "नेफ्रॉन क्या होता है?",
                                "दर्पण सूत्र बताओ"
                            )
                        } else {
                            listOf(
                                "What is photosynthesis?",
                                "What is Ohm's law?",
                                "Explain acids and bases",
                                "Difference between arteries and veins",
                                "Mirror formula"
                            )
                        }
                        starters.forEach { prompt ->
                            BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp, onClick = { send(prompt) }) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(prompt, style = MaterialTheme.typography.bodyMedium, color = t.textPrimary, modifier = Modifier.weight(1f))
                                    Icon(Icons.Outlined.ChevronRight, null, tint = t.textTertiary, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }

            itemsIndexed(messages, key = { idx, _ -> "msg_$idx" }) { idx, (question, reply) ->
                val bookmarkKey = "${reply.subject}::${reply.title}"
                val isBookmarked = bookmarkKey in bookmarkedKeys
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        Box(modifier = Modifier.clip(RoundedCornerShape(18.dp)).background(t.accent).padding(horizontal = 14.dp, vertical = 10.dp)) {
                            Text(question, style = MaterialTheme.typography.bodyMedium, color = if (t.isDark) Color.Black else Color.White)
                        }
                    }
                    BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    BioBadge(text = reply.subject, containerColor = t.accentTint, contentColor = t.accentLink)
                                    val badgeLabel = when (reply.confidence) {
                                        MatchConfidence.VERIFIED -> if (isHindi) "सत्यापित" else "VERIFIED"
                                        MatchConfidence.APPROXIMATE -> if (isHindi) "अनुमानित मिलान" else "APPROXIMATE"
                                        MatchConfidence.LOW_CONFIDENCE -> if (isHindi) "नहीं मिला" else "NO MATCH"
                                        MatchConfidence.INTENT -> "OFFLINE"
                                    }
                                    BioBadge(
                                        text = badgeLabel,
                                        containerColor = if (reply.confidence == MatchConfidence.LOW_CONFIDENCE) t.errorBg else t.elevated,
                                        contentColor = if (reply.confidence == MatchConfidence.LOW_CONFIDENCE) t.error else t.textSecondary
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                                        contentDescription = "Bookmark answer",
                                        tint = if (isBookmarked) t.accent else t.textTertiary,
                                        modifier = Modifier.size(18.dp).tactileClickable {
                                            bookmarkedKeys = OfflineTutorStorage.toggleBookmark(context, reply)
                                            Toast.makeText(
                                                context,
                                                if (!isBookmarked) (if (isHindi) "उत्तर बुकमार्क किया गया" else "Answer bookmarked locally")
                                                else (if (isHindi) "बुकमार्क हटाया गया" else "Bookmark removed"),
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    )
                                    Icon(
                                        Icons.Outlined.ContentCopy, "Copy", tint = t.textTertiary,
                                        modifier = Modifier.size(18.dp).tactileClickable {
                                            clipboard.setText(AnnotatedString("${reply.title}\n${reply.body}"))
                                            Toast.makeText(context, if (isHindi) "कॉपी हो गया!" else "Copied!", Toast.LENGTH_SHORT).show()
                                        }
                                    )
                                    Icon(
                                        Icons.Outlined.Share, "Share", tint = t.textTertiary,
                                        modifier = Modifier.size(18.dp).tactileClickable {
                                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(Intent.EXTRA_TEXT, "${reply.title}\n\n${reply.body}\n\n— SciSprint (100% Offline)")
                                            }
                                            context.startActivity(Intent.createChooser(shareIntent, "Share Answer"))
                                        }
                                    )
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(reply.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = t.textPrimary)
                            Spacer(Modifier.height(6.dp))
                            AiMarkdownText(rawText = reply.body)

                            // Related Questions (clickable!)
                            if (reply.relatedQuestions.isNotEmpty()) {
                                Spacer(Modifier.height(12.dp))
                                Text(
                                    if (isHindi) "संबंधित प्रश्न:" else "Related questions:",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = t.textSecondary
                                )
                                Spacer(Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    reply.relatedQuestions.forEach { rq ->
                                        Box(
                                            modifier = Modifier
                                                .tactileClickable { send(rq) }
                                                .clip(RoundedCornerShape(999.dp))
                                                .background(t.elevated)
                                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                        ) {
                                            Text(rq, style = MaterialTheme.typography.labelSmall, color = t.accentLink, maxLines = 1)
                                        }
                                    }
                                }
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
        }

        // 7. Voice Listening Banner (optional local mic input)
        AnimatedVisibility(visible = voiceController.isListening || voiceController.errorMessage != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(t.card)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (voiceController.isListening) {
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

        // 8. Chat Composer (instant offline submit — no spinner, no fake AI typing!)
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
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (input.isEmpty()) {
                    Text(
                        if (isHindi) "विज्ञान प्रश्न लिखें (ऑफ़लाइन)..." else "Ask a Science question (offline)...",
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
                    keyboardActions = KeyboardActions(onSend = { if (input.isNotBlank()) send(input) }),
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = t.textPrimary),
                    cursorBrush = SolidColor(t.accent),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .tactileClickable { triggerMic() }
                    .clip(CircleShape)
                    .background(if (voiceController.isListening) t.errorBg else t.elevated),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (voiceController.isListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                    contentDescription = if (voiceController.isListening) "Stop listening" else "Voice input",
                    tint = if (voiceController.isListening) t.error else t.accent,
                    modifier = Modifier.size(20.dp)
                )
            }
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .tactileClickable { if (input.isNotBlank()) send(input) }
                    .clip(CircleShape)
                    .background(if (input.isBlank()) t.elevated else t.accent),
                contentAlignment = Alignment.Center
            ) {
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

@Composable
fun AiNumericalSolverScreen(onBack: () -> Unit) {
    val t = BioSprintTokens.colors
    val physAccent = if (t.isDark) Color(0xFF8F98F5) else Color(0xFF3C46AE)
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
                        Box(modifier = Modifier.height(38.dp).tactileClickable { mode = key; solution = BioSprintAiEngine.solveDeterministic(key, v1, v2) }.clip(RoundedCornerShape(999.dp)).background(if (active) physAccent else t.elevated).padding(horizontal = 14.dp), contentAlignment = Alignment.Center) {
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
        Box(modifier = Modifier.fillMaxWidth().height(46.dp).clip(RoundedCornerShape(14.dp)).background(t.elevated).padding(horizontal = 14.dp), contentAlignment = Alignment.CenterStart) {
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
        Triple("What is photosynthesis?", listOf("sunlight", "chlorophyll", "glucose", "carbon dioxide", "oxygen"), "Plants make food using sunlight, chlorophyll, water, and CO₂."),
        Triple("State Ohm's Law.", listOf("potential difference", "current", "proportional", "temperature", "resistance"), "At constant temperature, V is directly proportional to I."),
        Triple("What is a neutralisation reaction?", listOf("acid", "base", "salt", "water"), "Acid reacts with a base to form salt and water.")
    )
    var idx by remember { mutableIntStateOf(0) }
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
                        Box(modifier = Modifier.height(36.dp).tactileClickable { idx = i; text = ""; eval = null }.clip(RoundedCornerShape(999.dp)).background(if (active) t.accentTint else t.elevated).padding(horizontal = 14.dp), contentAlignment = Alignment.Center) {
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
                        Box(modifier = Modifier.fillMaxWidth().height(110.dp).clip(RoundedCornerShape(16.dp)).background(t.elevated).padding(14.dp)) {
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
        Box(modifier = Modifier.size(44.dp).tactileClickable(onClick = onBack).clip(CircleShape).background(t.card).border(BorderStroke(1.dp, t.border), CircleShape), contentAlignment = Alignment.Center) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = t.textPrimary, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column {
            Text(title, style = MaterialTheme.typography.headlineMedium, color = t.textPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = t.textSecondary)
        }
    }
}
