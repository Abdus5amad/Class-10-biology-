package com.biosprint.app.ui.screens.notes

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.biosprint.app.data.model.PracticeQuestion
import com.biosprint.app.ui.components.BioBadge
import com.biosprint.app.ui.components.BioCard
import com.biosprint.app.ui.components.ScientificDiagramCard
import com.biosprint.app.ui.components.tactileClickable
import com.biosprint.app.ui.theme.BioSprintTokens
import com.biosprint.app.ui.theme.TabularNumsFeature
import com.biosprint.app.ui.viewmodel.MainViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TopicDetailScreen(
    topicId: String,
    viewModel: MainViewModel,
    onBack: () -> Unit,
    onNavigateTopic: (String) -> Unit
) {
    val settings by viewModel.settings.collectAsState()
    val stats by viewModel.stats.collectAsState()
    val isHindi = settings.language.equals("Hindi", ignoreCase = true)
    val topic = remember(topicId, isHindi) { viewModel.getTopicLocalized(topicId, isHindi) } ?: return
    val chapter = remember(topic.chapterId, isHindi) { viewModel.getChapterLocalized(topic.chapterId, isHindi) }
    val chapterTopics = remember(topic.chapterId, isHindi) { viewModel.getTopicsForChapterLocalized(topic.chapterId, isHindi) }
    val currentIndex = chapterTopics.indexOfFirst { it.id == topic.id }
    val nextTopic = chapterTopics.getOrNull(currentIndex + 1)

    val t = BioSprintTokens.colors

    val isCompleted = topic.id in stats.completedTopicIds
    val isBookmarked = topic.id in stats.bookmarkedTopicIds

    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    // Base reading size — scales automatically with global LocalDensity fontScale from Settings!
    var fontScaleIndex by remember(settings.readingTextSize) { mutableIntStateOf(settings.readingTextSize.coerceIn(0, 3)) }
    var showFontMenu by remember { mutableStateOf(false) }
    val bodySize: TextUnit = 16.sp
    val bodyLineHeight: TextUnit = 26.sp

    val listState = rememberLazyListState()
    val readingProgress by remember {
        derivedStateOf {
            val totalItems = listState.layoutInfo.totalItemsCount.coerceAtLeast(1)
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            ((lastVisible + 1).toFloat() / totalItems.toFloat()).coerceIn(0f, 1f)
        }
    }
    val animatedProgress by animateFloatAsState(
        targetValue = readingProgress,
        animationSpec = tween(220),
        label = "reading_progress"
    )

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

    val frostedHeaderBg = if (t.isDark) Color(0xD9000000) else Color(0xE0F7F7F4)
    val frostedFooterBg = if (t.isDark) Color(0xEB0E0E0E) else Color(0xE6FFFFFF)
    val invertedBg = if (t.isDark) Color.White else Color(0xFF18181B)
    val invertedFg = if (t.isDark) Color.Black else Color.White

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(t.canvas)
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 12.dp,
                end = 12.dp,
                top = statusBarTop + 76.dp,
                bottom = navBarBottom + 104.dp
            ),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Topic Header Block
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        BioBadge(text = topic.difficulty)
                        BioBadge(
                            text = topic.readingTime,
                            containerColor = t.elevated,
                            contentColor = t.textSecondary
                        )
                        BioBadge(
                            text = if (isHindi) "${topic.questions.size} अभ्यास प्रश्न" else "${topic.questions.size} Practice Qs",
                            containerColor = t.accentTint,
                            contentColor = t.accentLink
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = topic.title,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontSize = 26.sp,
                            lineHeight = 32.sp,
                            letterSpacing = (-0.52).sp
                        ),
                        color = t.textPrimary
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = topic.intro,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = bodySize,
                            lineHeight = bodyLineHeight
                        ),
                        color = t.textSecondary
                    )
                }
            }

            // Quick Notes (Emerald left accent bar)
            item {
                CalloutSectionCard(
                    badge = if (isHindi) "NCERT मुख्य अवधारणा" else "NCERT KEY CONCEPT",
                    title = if (isHindi) "त्वरित नोट्स" else "Quick Notes",
                    accent = t.accent,
                    badgeBg = t.accentTint
                ) {
                    topic.notes.forEachIndexed { idx, line ->
                        Row(
                            modifier = Modifier.padding(vertical = 6.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 4.dp)
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(t.accentTint),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${idx + 1}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFeatureSettings = TabularNumsFeature
                                    ),
                                    color = t.accentLink
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = line,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontSize = bodySize,
                                    lineHeight = bodyLineHeight
                                ),
                                color = t.textPrimary,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Scientific Diagram — soft muted light paper container in dark mode for crisp legibility
            if (topic.diagramId != "none") {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (t.isDark) Color(0xFFF4F4F0) else t.card)
                            .border(BorderStroke(1.dp, t.border), RoundedCornerShape(20.dp))
                            .padding(if (t.isDark) 12.dp else 0.dp)
                    ) {
                        ScientificDiagramCard(
                            diagramId = topic.diagramId,
                            title = topic.diagramTitle,
                            caption = topic.diagramCaption
                        )
                    }
                }
            }

            // Understand the Concept (Violet accent)
            item {
                CalloutSectionCard(
                    badge = if (isHindi) "अवधारणा विश्लेषण" else "CONCEPT BREAKDOWN",
                    title = if (isHindi) "अवधारणा समझें" else "Understand the Concept",
                    accent = t.chapterViolet,
                    badgeBg = t.chapterVioletBg
                ) {
                    Text(
                        text = topic.conceptExplanation,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = bodySize,
                            lineHeight = bodyLineHeight
                        ),
                        color = t.textPrimary
                    )
                }
            }

            // Important Definitions (Emerald accent)
            if (topic.definitions.isNotEmpty()) {
                item {
                    CalloutSectionCard(
                        badge = if (isHindi) "परिभाषाएँ" else "DEFINITIONS",
                        title = if (isHindi) "महत्वपूर्ण परिभाषाएँ" else "Important Definitions",
                        accent = t.accent,
                        badgeBg = t.accentTint
                    ) {
                        topic.definitions.forEachIndexed { idx, def ->
                            Column(modifier = Modifier.padding(vertical = 8.dp)) {
                                Text(
                                    text = def.term,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = t.accentLink
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = def.definition,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontSize = bodySize,
                                        lineHeight = bodyLineHeight
                                    ),
                                    color = t.textPrimary
                                )
                            }
                            if (idx < topic.definitions.lastIndex) {
                                HorizontalDivider(thickness = 1.dp, color = t.divider)
                            }
                        }
                    }
                }
            }

            // Key Terminology Chips
            if (topic.terminology.isNotEmpty()) {
                item {
                    Column {
                        Text(
                            text = if (isHindi) "प्रमुख शब्दावली" else "Key Terminology",
                            style = MaterialTheme.typography.titleLarge,
                            color = t.textPrimary
                        )
                        Spacer(Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            topic.terminology.forEach { term ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(t.elevated)
                                        .border(BorderStroke(1.dp, t.border), RoundedCornerShape(999.dp))
                                        .padding(horizontal = 12.dp, vertical = 7.dp)
                                ) {
                                    Text(
                                        text = term,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = t.textPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Real-Life Examples (Amber accent)
            if (topic.dailyExamples.isNotEmpty()) {
                item {
                    CalloutSectionCard(
                        badge = if (isHindi) "दैनिक जीवन" else "DAILY LIFE",
                        title = if (isHindi) "वास्तविक जीवन के उदाहरण" else "Real-Life Examples",
                        accent = t.chapterAmber,
                        badgeBg = t.chapterAmberBg
                    ) {
                        topic.dailyExamples.forEach { ex ->
                            Row(
                                modifier = Modifier.padding(vertical = 5.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Lightbulb,
                                    contentDescription = null,
                                    tint = t.chapterAmber,
                                    modifier = Modifier.padding(top = 3.dp).size(18.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = ex,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontSize = bodySize,
                                        lineHeight = bodyLineHeight
                                    ),
                                    color = t.textPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // Exam-Focused Key Points (Amber Exam Tip)
            if (topic.examPoints.isNotEmpty()) {
                item {
                    CalloutSectionCard(
                        badge = if (isHindi) "बोर्ड परीक्षा टिप" else "CBSE BOARD EXAM TIP",
                        title = if (isHindi) "परीक्षा के प्रमुख बिंदु" else "Exam-Focused Key Points",
                        accent = t.chapterAmber,
                        badgeBg = t.chapterAmberBg
                    ) {
                        topic.examPoints.forEach { pt ->
                            Row(
                                modifier = Modifier.padding(vertical = 5.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.StarOutline,
                                    contentDescription = null,
                                    tint = t.chapterAmber,
                                    modifier = Modifier.padding(top = 3.dp).size(18.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = pt,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontSize = bodySize,
                                        lineHeight = bodyLineHeight
                                    ),
                                    color = t.textPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // Common Mistakes (Coral Error accent)
            if (topic.commonMistakes.isNotEmpty()) {
                item {
                    CalloutSectionCard(
                        badge = if (isHindi) "यह गलती न करें" else "AVOID THIS MISTAKE",
                        title = if (isHindi) "सामान्य गलतियाँ" else "Common Mistakes",
                        accent = t.error,
                        badgeBg = t.errorBg
                    ) {
                        topic.commonMistakes.forEach { mk ->
                            Row(
                                modifier = Modifier.padding(vertical = 5.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.WarningAmber,
                                    contentDescription = null,
                                    tint = t.error,
                                    modifier = Modifier.padding(top = 3.dp).size(18.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = mk,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontSize = bodySize,
                                        lineHeight = bodyLineHeight
                                    ),
                                    color = t.textPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // Practice Questions Header
            item {
                Column(modifier = Modifier.padding(top = 6.dp)) {
                    Text(
                        text = if (isHindi) "विषय अभ्यास प्रश्न (${topic.questions.size})" else "Topic Practice Questions (${topic.questions.size})",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFeatureSettings = TabularNumsFeature
                        ),
                        color = t.textPrimary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (isHindi) "तुरंत उत्तर व व्याख्या के साथ अपनी तैयारी जाँचें।" else "Test what you just studied with instant feedback & explanations.",
                        style = MaterialTheme.typography.bodySmall,
                        color = t.textSecondary
                    )
                }
            }

            // Inline Topic Practice Questions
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
        }

        // Sticky Translucent Header + 2dp Reading Progress Bar
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .background(frostedHeaderBg)
                .padding(top = statusBarTop)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Circular back button
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .tactileClickable(onClick = onBack)
                        .clip(CircleShape)
                        .background(t.card)
                        .border(BorderStroke(1.dp, t.border), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = t.textPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Compact chapter pill
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(t.card)
                        .border(BorderStroke(1.dp, t.border), RoundedCornerShape(999.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    val chNum = chapter?.number?.replace("Chapter ", "Ch. ") ?: "Notes"
                    val totalInCh = chapterTopics.size.coerceAtLeast(1)
                    Text(
                        text = "$chNum · Topic ${topic.order}/$totalInCh",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFeatureSettings = TabularNumsFeature
                        ),
                        color = t.textPrimary,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                // Utility icons: Aa Text Size, Theme Toggle, Bookmark
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .tactileClickable { showFontMenu = true }
                                .clip(CircleShape)
                                .background(t.card)
                                .border(BorderStroke(1.dp, t.border), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Aa",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = t.textPrimary
                            )
                        }
                        DropdownMenu(
                            expanded = showFontMenu,
                            onDismissRequest = { showFontMenu = false },
                            containerColor = t.card
                        ) {
                            listOf("Small" to 0, "Medium" to 1, "Large" to 2, "Extra Large" to 3).forEach { (label, idx) ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = if (fontScaleIndex == idx) "$label ✓" else label,
                                            color = if (fontScaleIndex == idx) t.accentLink else t.textPrimary,
                                            fontWeight = if (fontScaleIndex == idx) FontWeight.Bold else FontWeight.Normal
                                        )
                                    },
                                    onClick = {
                                        fontScaleIndex = idx
                                        viewModel.updateSettings(settings.copy(readingTextSize = idx))
                                        showFontMenu = false
                                    }
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .tactileClickable {
                                val nextMode = if (t.isDark) "LIGHT" else "DARK"
                                viewModel.updateSettings(settings.copy(themeMode = nextMode))
                            }
                            .clip(CircleShape)
                            .background(t.card)
                            .border(BorderStroke(1.dp, t.border), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (t.isDark) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                            contentDescription = "Toggle Theme",
                            tint = t.textPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .tactileClickable { viewModel.toggleTopicBookmarked(topic.id) }
                            .clip(CircleShape)
                            .background(if (isBookmarked) t.accentTint else t.card)
                            .border(BorderStroke(1.dp, if (isBookmarked) t.accent else t.border), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "Bookmark",
                            tint = if (isBookmarked) t.accent else t.textPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Ultra-slim 2dp emerald reading-progress bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(t.divider)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress)
                        .height(2.dp)
                        .background(t.accent)
                )
            }
        }

        // Sticky Frosted Bottom Action Bar
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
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
                // Mark as Done toggle pill
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .tactileClickable { viewModel.toggleTopicCompleted(topic.id) }
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (isCompleted) t.accent else t.card)
                        .border(BorderStroke(1.dp, if (isCompleted) t.accent else t.border), RoundedCornerShape(999.dp))
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (isCompleted) Icons.Rounded.Check else Icons.Outlined.CheckCircle,
                        contentDescription = null,
                        tint = if (isCompleted) {
                            if (t.isDark) Color.Black else Color.White
                        } else t.textPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (isCompleted) (if (isHindi) "पूर्ण" else "Done") else (if (isHindi) "पूर्ण चिह्नित करें" else "Mark as Done"),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (isCompleted) {
                            if (t.isDark) Color.Black else Color.White
                        } else t.textPrimary,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                // High-contrast inverted Next Topic pill
                if (nextTopic != null) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .tactileClickable { onNavigateTopic(nextTopic.id) }
                            .clip(RoundedCornerShape(999.dp))
                            .background(invertedBg)
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isHindi) "अगला विषय" else "Next Topic",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = invertedFg,
                            maxLines = 1,
                            softWrap = false
                        )
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = invertedFg,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .tactileClickable(onClick = onBack)
                            .clip(RoundedCornerShape(999.dp))
                            .background(invertedBg)
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isHindi) "अध्याय समाप्त" else "Finish Chapter",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = invertedFg,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CalloutSectionCard(
    badge: String,
    title: String,
    accent: Color,
    badgeBg: Color,
    content: @Composable () -> Unit
) {
    val t = BioSprintTokens.colors
    val shape = RoundedCornerShape(20.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(t.card, shape)
            .border(BorderStroke(1.dp, t.border), shape)
    ) {
        // 3dp left accent bar
        Box(
            modifier = Modifier
                .width(3.dp)
                .background(accent)
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 18.dp, vertical = 18.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(badgeBg)
                    .padding(horizontal = 9.dp, vertical = 3.dp)
            ) {
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = accent,
                    maxLines = 1,
                    softWrap = false
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = t.textPrimary
            )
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
    val t = BioSprintTokens.colors
    BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    BioBadge(text = "Q$number · ${question.type.replace("_", " ")}")
                    BioBadge(
                        text = question.difficulty,
                        containerColor = if (question.difficulty == "Medium") t.chapterAmberBg else t.accentTint,
                        contentColor = if (question.difficulty == "Medium") t.chapterAmber else t.accentLink
                    )
                }
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .tactileClickable(onClick = onToggleSave)
                        .clip(CircleShape)
                        .background(if (isSaved) t.accentTint else Color.Transparent),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = "Save question",
                        tint = if (isSaved) t.accent else t.textSecondary,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            Text(
                text = question.prompt,
                style = MaterialTheme.typography.titleMedium,
                color = t.textPrimary
            )

            if (question.options.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    question.options.forEachIndexed { optIdx, option ->
                        val letter = ('A' + optIdx).toString()
                        val isSelected = selectedOption == option
                        val isAnswer = option == question.answer
                        val borderColor = when {
                            selectedOption != null && isAnswer -> t.accent
                            isSelected && !isAnswer -> t.error
                            else -> t.border
                        }
                        val bg = when {
                            selectedOption != null && isAnswer -> t.accentTint
                            isSelected && !isAnswer -> t.errorBg
                            else -> t.elevated.copy(alpha = 0.55f)
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .tactileClickable(enabled = selectedOption == null) { onSelectOption(option) }
                                .clip(RoundedCornerShape(16.dp))
                                .background(bg)
                                .border(
                                    BorderStroke(if (selectedOption != null && (isAnswer || isSelected)) 1.5.dp else 1.dp, borderColor),
                                    RoundedCornerShape(16.dp)
                                )
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(t.card),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = letter,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = t.textPrimary
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = option,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isSelected || (selectedOption != null && isAnswer)) FontWeight.SemiBold else FontWeight.Normal,
                                color = t.textPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            if (selectedOption != null && isAnswer) {
                                Icon(Icons.Rounded.Check, contentDescription = null, tint = t.accent, modifier = Modifier.size(18.dp))
                            } else if (isSelected && !isAnswer) {
                                Icon(Icons.Rounded.Close, contentDescription = null, tint = t.error, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            } else {
                Spacer(Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .height(44.dp)
                        .tactileClickable(onClick = onToggleReveal)
                        .clip(RoundedCornerShape(999.dp))
                        .background(t.elevated)
                        .border(BorderStroke(1.dp, t.border), RoundedCornerShape(999.dp))
                        .padding(horizontal = 18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isRevealed) "Hide Answer" else "Show Answer & Explanation",
                        style = MaterialTheme.typography.labelLarge,
                        color = t.textPrimary
                    )
                }
            }

            AnimatedVisibility(visible = isRevealed) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(t.accentTint)
                        .border(BorderStroke(1.dp, t.accent.copy(alpha = 0.25f)), RoundedCornerShape(16.dp))
                        .padding(14.dp)
                ) {
                    Column {
                        Text(
                            text = "Answer: ${question.answer}",
                            style = MaterialTheme.typography.labelLarge,
                            color = t.accentLink,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = question.explanation,
                            style = MaterialTheme.typography.bodySmall,
                            color = t.textPrimary
                        )
                    }
                }
            }
        }
    }
}
