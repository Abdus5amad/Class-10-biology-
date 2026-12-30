package com.biosprint.app.ui.screens.tools

import android.content.Context
import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTransformGestures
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Fullscreen
import androidx.compose.material.icons.outlined.FullscreenExit
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ZoomOutMap
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.biosprint.app.BioSprintApplication
import com.biosprint.app.monetization.ContentAccessManager
import com.biosprint.app.ui.screens.pro.ProLockedContentCard
import com.biosprint.app.ui.screens.pro.ProLockedGateScreen
import com.biosprint.app.ui.components.BioBadge
import com.biosprint.app.ui.components.BioCard
import com.biosprint.app.ui.components.ScientificDiagramCard
import com.biosprint.app.ui.components.tactileClickable
import com.biosprint.app.ui.theme.BioSprintTokens
import com.biosprint.app.ui.theme.HandwrittenFontFamily
import com.biosprint.app.ui.theme.NotebookPaperTokens
import com.biosprint.app.ui.theme.subjectAccentColor
import com.biosprint.app.ui.viewmodel.MainViewModel

private const val HW_PREFS = "scisprint_handwritten_prefs"

// Centralized notebook paper tokens from ui/theme/Color.kt
private val PaperBg = NotebookPaperTokens.paperBg
private val RuledLine = NotebookPaperTokens.ruledLine
private val MarginRed = NotebookPaperTokens.marginCoral
private val InkBlue = NotebookPaperTokens.inkCharcoal
private val InkDark = NotebookPaperTokens.inkBlack
private val HighlightYellow = NotebookPaperTokens.highlightYellow
private val HighlightGreen = NotebookPaperTokens.highlightOrange
private val HighlightPink = NotebookPaperTokens.highlightPink
private val HighlightBlue = NotebookPaperTokens.highlightBlue

private data class NotebookPage(
    val id: String,
    val subject: String,
    val chapterTitle: String,
    val topicTitle: String,
    val readingTime: String,
    val intro: String,
    val notes: List<String>,
    val formulasOrEquations: List<String>,
    val examTip: String?,
    val memoryTrick: String?,
    val diagramId: String? = null,
    val diagramTitle: String? = null,
    val diagramCaption: String? = null
)

private data class NotebookChapterSummary(
    val id: String,
    val subject: String,
    val number: String,
    val title: String,
    val subtitle: String,
    val boardBadge: String,
    val estimatedMinutes: Int,
    val pages: List<NotebookPage>
)

@Composable
fun HandwrittenNotesScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit,
    initialSubject: String? = null,
    initialChapterId: String? = null,
    onOpenPro: () -> Unit = {}
) {
    val t = BioSprintTokens.colors
    val context = LocalContext.current
    val app = context.applicationContext as? BioSprintApplication
    val isPro = app?.billingManager?.entitlement?.collectAsState()?.value?.isPro == true
    val prefs = remember { context.getSharedPreferences(HW_PREFS, Context.MODE_PRIVATE) }
    val settings by viewModel.settings.collectAsState()
    val isHindi = settings.language.contains("हिंदी") || settings.language.equals("Hindi", ignoreCase = true)

    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    var selectedSubject by remember(initialSubject) { mutableStateOf(initialSubject?.uppercase() ?: "BIOLOGY") }
    var searchQuery by remember { mutableStateOf("") }
    var openChapter by remember { mutableStateOf<NotebookChapterSummary?>(null) }

    val chapters = remember(selectedSubject, isHindi) {
        when (selectedSubject) {
            "CHEMISTRY" -> viewModel.chemistryRepository.chapters.map { ch ->
                val topicPages = viewModel.chemistryRepository.getTopicsForChapter(ch.id, isHindi).map { tp ->
                    NotebookPage(
                        id = "hw_chem_${tp.id}",
                        subject = if (isHindi) "रसायन विज्ञान" else "Chemistry",
                        chapterTitle = if (isHindi) ch.hindiTitle else ch.title,
                        topicTitle = tp.title,
                        readingTime = tp.readingTime,
                        intro = tp.intro,
                        notes = tp.notes,
                        formulasOrEquations = tp.equations,
                        examTip = tp.examPoint.takeIf { it.isNotBlank() },
                        memoryTrick = tp.memoryTrick.takeIf { it.isNotBlank() }
                    )
                }
                NotebookChapterSummary(
                    id = "chem_${ch.id}",
                    subject = "CHEMISTRY",
                    number = ch.number,
                    title = if (isHindi) ch.hindiTitle else ch.title,
                    subtitle = ch.subtitle,
                    boardBadge = ch.badge,
                    estimatedMinutes = ch.estimatedMinutes,
                    pages = topicPages
                )
            }
            "PHYSICS" -> viewModel.physicsRepository.chapters.map { ch ->
                val topicPages = viewModel.physicsRepository.getTopicsForChapter(ch.id, isHindi).map { tp ->
                    NotebookPage(
                        id = "hw_phys_${tp.id}",
                        subject = if (isHindi) "भौतिक विज्ञान" else "Physics",
                        chapterTitle = if (isHindi) ch.hindiTitle else ch.title,
                        topicTitle = tp.title,
                        readingTime = tp.readingTime,
                        intro = tp.intro,
                        notes = tp.notes,
                        formulasOrEquations = tp.formulas,
                        examTip = null,
                        memoryTrick = tp.memoryTrick.takeIf { it.isNotBlank() }
                    )
                }
                NotebookChapterSummary(
                    id = "phys_${ch.id}",
                    subject = "PHYSICS",
                    number = ch.number,
                    title = if (isHindi) ch.hindiTitle else ch.title,
                    subtitle = ch.subtitle,
                    boardBadge = "NCERT / BSEB",
                    estimatedMinutes = ch.estimatedMinutes,
                    pages = topicPages
                )
            }
            else -> viewModel.getChaptersLocalized(isHindi).map { ch ->
                // Deduplicate shared diagrams within the same chapter so each appears once
                // on its primary topic page instead of repeating across consecutive pages.
                val seenDiagrams = mutableSetOf<String>()
                val topicPages = viewModel.getTopicsForChapterLocalized(ch.id, isHindi).map { tp ->
                    val rawDiagramId = tp.diagramId.takeIf { it.isNotBlank() && it != "none" }
                    val uniqueDiagramId = rawDiagramId?.takeIf { seenDiagrams.add(it) }
                    NotebookPage(
                        id = "hw_bio_${tp.id}",
                        subject = if (isHindi) "जीव विज्ञान" else "Biology",
                        chapterTitle = ch.title,
                        topicTitle = tp.title,
                        readingTime = tp.readingTime,
                        intro = tp.intro,
                        notes = tp.notes,
                        formulasOrEquations = tp.definitions.map { "${it.term}: ${it.definition}" },
                        examTip = tp.examPoints.firstOrNull(),
                        memoryTrick = tp.commonMistakes.firstOrNull()?.let { (if (isHindi) "बचें: " else "Avoid mistake: ") + it },
                        diagramId = uniqueDiagramId,
                        diagramTitle = if (uniqueDiagramId != null) tp.diagramTitle else null,
                        diagramCaption = if (uniqueDiagramId != null) tp.diagramCaption else null
                    )
                }
                NotebookChapterSummary(
                    id = "bio_${ch.id}",
                    subject = "BIOLOGY",
                    number = ch.number,
                    title = ch.title,
                    subtitle = ch.subtitle,
                    boardBadge = "NCERT / BSEB",
                    estimatedMinutes = ch.estimatedMinutes,
                    pages = topicPages
                )
            }
        }
    }

    val isSubjectAllowed = ContentAccessManager.canAccessHandwrittenNotes(selectedSubject, isPro)
    val activeChapter = if (!isSubjectAllowed) null else (openChapter ?: remember(chapters, initialChapterId) {
        if (initialChapterId.isNullOrBlank()) null
        else chapters.find { it.id.endsWith("_$initialChapterId") || it.id == initialChapterId }
    })
    if (!initialChapterId.isNullOrBlank() && !isSubjectAllowed) {
        ProLockedGateScreen(
            title = if (selectedSubject == "CHEMISTRY") "Chemistry Handwritten Notes" else "Physics Handwritten Notes",
            subtitle = "All Biology Handwritten Notes are completely free. Upgrade to SciSprint Pro to unlock Chemistry & Physics Handwritten Notes.",
            benefitLine = "Includes all chapters, diagrams & ad-free reading",
            onBack = onBack,
            onUnlock = onOpenPro
        )
        return
    }
    if (activeChapter != null) {
        NotebookChapterReader(
            chapter = activeChapter,
            prefs = prefs,
            isHindi = isHindi,
            onBack = {
                if (initialChapterId != null) onBack() else openChapter = null
            }
        )
        return
    }

    val filtered = remember(chapters, searchQuery) {
        if (searchQuery.isBlank()) chapters
        else chapters.filter {
            it.title.contains(searchQuery, ignoreCase = true) ||
                it.subtitle.contains(searchQuery, ignoreCase = true) ||
                it.pages.any { p -> p.topicTitle.contains(searchQuery, ignoreCase = true) }
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(t.canvas)) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = statusBarTop + 14.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .tactileClickable(onClick = onBack)
                    .clip(CircleShape)
                    .background(t.card)
                    .border(BorderStroke(1.dp, t.border), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = t.textPrimary, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    if (isHindi) "हस्तलिखित नोट्स" else "Handwritten Notes",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = t.textPrimary
                )
                Text(
                    if (isHindi) "आरेखों सहित पूर्ण नोटबुक-शैली अध्याय नोट्स" else "Complete chapter notes with diagrams",
                    style = MaterialTheme.typography.bodySmall,
                    color = t.textSecondary
                )
            }
            Box(
                modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(t.accentTint),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Outlined.EditNote, null, tint = t.accent, modifier = Modifier.size(22.dp))
            }
        }

        // Subject Tabs: Biology | Chemistry | Physics
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                "BIOLOGY" to (if (isHindi) "जीव विज्ञान" else "Biology"),
                "CHEMISTRY" to (if (isHindi) "रसायन" else "Chemistry"),
                "PHYSICS" to (if (isHindi) "भौतिक" else "Physics")
            ).forEach { (id, label) ->
                val sel = selectedSubject == id
                val color = when (id) {
                    "CHEMISTRY" -> if (t.isDark) Color(0xFF38BDF8) else Color(0xFF0284C7)
                    "PHYSICS" -> if (t.isDark) Color(0xFF818CF8) else Color(0xFF4F46E5)
                    else -> t.accent
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .tactileClickable { selectedSubject = id }
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (sel) color else t.card)
                        .border(BorderStroke(1.dp, if (sel) color else t.border), RoundedCornerShape(999.dp))
                        .padding(vertical = 9.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (sel) (if (t.isDark && id == "BIOLOGY") Color.Black else Color.White) else t.textSecondary
                    )
                }
            }
        }

        // Chapter Search
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 6.dp)
                .height(42.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(t.card)
                .border(BorderStroke(1.dp, t.border), RoundedCornerShape(14.dp))
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Outlined.Search, null, tint = t.textTertiary, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (searchQuery.isEmpty()) {
                    Text(
                        if (isHindi) "अध्याय या विषय खोजें..." else "Search chapters or topics...",
                        style = MaterialTheme.typography.bodySmall,
                        color = t.textTertiary
                    )
                }
                BasicTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodySmall.copy(color = t.textPrimary),
                    cursorBrush = SolidColor(t.accent),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (searchQuery.isNotEmpty()) {
                Icon(Icons.Rounded.Close, "Clear", tint = t.textSecondary, modifier = Modifier.size(16.dp).tactileClickable { searchQuery = "" })
            }
        }

        // Chapter List (or Pro Lock card for locked Chemistry / Physics handwritten notes)
        if (!isSubjectAllowed) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                ProLockedContentCard(
                    title = if (selectedSubject == "CHEMISTRY") "Chemistry Handwritten Notes" else "Physics Handwritten Notes",
                    subtitle = "All Biology Handwritten Notes are 100% free! Unlock Chemistry & Physics Handwritten Notes with SciSprint Pro.",
                    benefitLine = "All Handwritten Notes · All Mock Tests & OMR · Ad-Free",
                    onUnlock = onOpenPro
                )
            }
        } else LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = navBarBottom + 36.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(filtered, key = { it.id }) { ch ->
                val lastPage = prefs.getInt("last_${ch.id}", 0)
                BioCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 20.dp,
                    onClick = { openChapter = ch }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Mini white ruled-notebook thumbnail badge (clean 2-digit number, never splits "Chapter")
                        val shortNum = ch.number.filter { it.isDigit() }.ifBlank { ch.number.take(2) }.padStart(2, '0')
                        val subjAccent = subjectAccentColor(ch.subject, isDark = false)
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(PaperBg)
                                .border(BorderStroke(1.5.dp, subjAccent.copy(alpha = 0.55f)), RoundedCornerShape(14.dp))
                                .drawBehind {
                                    drawLine(MarginRed, Offset(11.dp.toPx(), 0f), Offset(11.dp.toPx(), size.height), strokeWidth = 1.5f)
                                    for (frac in listOf(0.28f, 0.52f, 0.76f)) {
                                        val y = size.height * frac
                                        drawLine(RuledLine, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.2f)
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = shortNum,
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.ExtraBold,
                                color = InkBlue,
                                fontSize = 18.sp,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(start = 6.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Ch. $shortNum",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = subjAccent,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                Text(
                                    text = "· ${ch.boardBadge}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = t.textTertiary,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                            Text(ch.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = t.textPrimary, maxLines = 2)
                            Text(ch.subtitle, style = MaterialTheme.typography.bodySmall, color = t.textSecondary, maxLines = 1)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                BioBadge(text = "${ch.pages.size} pages", containerColor = t.accentTint, contentColor = t.accentLink)
                                Text("${ch.estimatedMinutes} min", style = MaterialTheme.typography.labelSmall, color = t.textTertiary)
                                if (lastPage > 0) {
                                    Text("· Resume p.${lastPage + 1}", style = MaterialTheme.typography.labelSmall, color = t.accentLink)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NotebookChapterReader(
    chapter: NotebookChapterSummary,
    prefs: android.content.SharedPreferences,
    isHindi: Boolean,
    onBack: () -> Unit
) {
    val t = BioSprintTokens.colors
    val context = LocalContext.current
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val pages = chapter.pages
    if (pages.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize().background(t.canvas), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("No pages available for this chapter.", color = t.textPrimary)
                BioBadge(text = "Back", containerColor = t.accentTint, contentColor = t.accentLink)
            }
        }
        return
    }

    var pageIndex by remember(chapter.id) {
        mutableIntStateOf(prefs.getInt("last_${chapter.id}", 0).coerceIn(0, pages.lastIndex))
    }
    var fullScreen by remember { mutableStateOf(false) }
    var searchInChapter by remember { mutableStateOf("") }
    var showSearch by remember { mutableStateOf(false) }
    var scale by remember { mutableFloatStateOf(1f) }
    val scrollState = rememberScrollState()

    val currentPage = pages[pageIndex.coerceIn(0, pages.lastIndex)]
    var bookmarked by remember(currentPage.id) {
        mutableStateOf(prefs.getBoolean("bm_${currentPage.id}", false))
    }

    LaunchedEffect(pageIndex) {
        prefs.edit().putInt("last_${chapter.id}", pageIndex).apply()
        scrollState.scrollTo(0)
        scale = 1f
    }

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFF101311))) {
        // Top reader toolbar (hidden in full-screen mode)
        AnimatedVisibility(visible = !fullScreen) {
            Column(modifier = Modifier.fillMaxWidth().background(t.card).padding(top = statusBarTop + 8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = t.textPrimary,
                        modifier = Modifier.size(24.dp).tactileClickable(onClick = onBack)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(chapter.title, style = MaterialTheme.typography.titleSmall, color = t.textPrimary, maxLines = 1)
                        Text("Page ${pageIndex + 1} / ${pages.size} · ${chapter.boardBadge}", style = MaterialTheme.typography.labelSmall, color = t.textSecondary)
                    }
                    Icon(
                        Icons.Outlined.Search, "Search", tint = t.textSecondary,
                        modifier = Modifier.size(21.dp).tactileClickable { showSearch = !showSearch }
                    )
                    Icon(
                        if (bookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                        "Bookmark",
                        tint = if (bookmarked) t.accent else t.textSecondary,
                        modifier = Modifier.size(22.dp).tactileClickable {
                            bookmarked = !bookmarked
                            prefs.edit().putBoolean("bm_${currentPage.id}", bookmarked).apply()
                        }
                    )
                    Icon(
                        Icons.Outlined.Share, "Share", tint = t.textSecondary,
                        modifier = Modifier.size(20.dp).tactileClickable {
                            val txt = buildString {
                                appendLine("SciSprint Handwritten Notes — ${currentPage.chapterTitle}")
                                appendLine(currentPage.topicTitle)
                                appendLine()
                                appendLine(currentPage.intro)
                                currentPage.notes.forEach { appendLine("• $it") }
                            }
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, txt)
                            }
                            context.startActivity(Intent.createChooser(intent, "Share Note Page"))
                        }
                    )
                    Icon(
                        Icons.Outlined.Fullscreen, "Full screen", tint = t.textSecondary,
                        modifier = Modifier.size(22.dp).tactileClickable { fullScreen = true }
                    )
                }
                AnimatedVisibility(visible = showSearch) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp).height(38.dp)
                            .clip(RoundedCornerShape(10.dp)).background(t.elevated).padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BasicTextField(
                            value = searchInChapter,
                            onValueChange = { q ->
                                searchInChapter = q
                                if (q.length >= 2) {
                                    val found = pages.indexOfFirst { p ->
                                        p.topicTitle.contains(q, true) || p.intro.contains(q, true) || p.notes.any { it.contains(q, true) }
                                    }
                                    if (found >= 0) pageIndex = found
                                }
                            },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodySmall.copy(color = t.textPrimary),
                            cursorBrush = SolidColor(t.accent),
                            modifier = Modifier.weight(1f)
                        )
                        if (searchInChapter.isNotEmpty()) {
                            Icon(Icons.Rounded.Close, "Clear", tint = t.textSecondary, modifier = Modifier.size(16.dp).tactileClickable { searchInChapter = "" })
                        }
                    }
                }
                HorizontalDivider(thickness = 1.dp, color = t.divider)
            }
        }

        // Authentic white ruled notebook paper (responsive max width in landscape)
        val sectionHighlight = when (chapter.subject) {
            "CHEMISTRY" -> Color(0xFFBAE6FD)
            "PHYSICS" -> Color(0xFFDDD6FE)
            else -> HighlightGreen
        }
        val sectionTextColor = when (chapter.subject) {
            "CHEMISTRY" -> Color(0xFF0C4A6E)
            "PHYSICS" -> Color(0xFF4C1D95)
            else -> Color(0xFF14532D)
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .pointerInput(Unit) {
                    detectTransformGestures { _, _, zoom, _ ->
                        if (zoom != 1f) {
                            scale = (scale * zoom).coerceIn(1f, 2.5f)
                        }
                    }
                }
                .padding(horizontal = if (fullScreen) 4.dp else 10.dp, vertical = if (fullScreen) statusBarTop + 6.dp else 10.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            // Outer scrollable sheet — white paper moves smoothly with content
            Box(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxSize()
                    .graphicsLayer(scaleX = scale, scaleY = scale)
                    .shadow(6.dp, RoundedCornerShape(10.dp))
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFFFFEF9))
                    .verticalScroll(scrollState)
            ) {
                // Inner content column — margin line is drawn INSIDE scroll so it never freezes or drifts
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .drawBehind {
                            val marginX = 36.dp.toPx()
                            // Double coral vertical notebook margin line spanning full scrolled height
                            drawLine(MarginRed, Offset(marginX, 0f), Offset(marginX, size.height), strokeWidth = 2f)
                            drawLine(
                                MarginRed.copy(alpha = 0.45f),
                                Offset(marginX + 3.dp.toPx(), 0f),
                                Offset(marginX + 3.dp.toPx(), size.height),
                                strokeWidth = 1f
                            )
                            // Classic top double notebook header line
                            val headerY = 44.dp.toPx()
                            drawLine(MarginRed.copy(alpha = 0.65f), Offset(0f, headerY), Offset(size.width, headerY), strokeWidth = 1.4f)
                            drawLine(MarginRed.copy(alpha = 0.35f), Offset(0f, headerY + 3.dp.toPx()), Offset(size.width, headerY + 3.dp.toPx()), strokeWidth = 1f)
                        }
                        .padding(start = 48.dp, end = 18.dp, top = 14.dp, bottom = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Page header strip above the red double header line
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "${currentPage.subject.uppercase()} · ${chapter.boardBadge}",
                            fontFamily = FontFamily.Serif,
                            fontStyle = FontStyle.Italic,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = sectionTextColor,
                            maxLines = 1
                        )
                        Text(
                            "Page ${pageIndex + 1} / ${pages.size}",
                            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF475569),
                            maxLines = 1
                        )
                    }

                    // Highlighted handwritten-style topic title (Kalam bold print + yellow highlighter)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(HighlightYellow)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            currentPage.topicTitle,
                            fontFamily = HandwrittenFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            lineHeight = 28.sp,
                            color = InkDark,
                            textDecoration = TextDecoration.Underline
                        )
                    }

                    // Baseline-locked ruled notebook introduction in natural black ballpoint pen
                    NotebookRuledText(
                        text = currentPage.intro,
                        fontSize = 16.sp,
                        lineHeight = 28.sp,
                        color = InkDark,
                        italic = false
                    )

                    // Key handwritten bullet notes with subject-colored highlighter label
                    if (currentPage.notes.isNotEmpty()) {
                        Box(modifier = Modifier.clip(RoundedCornerShape(4.dp)).background(sectionHighlight).padding(horizontal = 8.dp, vertical = 3.dp)) {
                            Text(
                                if (isHindi) "★ मुख्य बिंदु" else "★ Key Points",
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = sectionTextColor
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            currentPage.notes.forEach { note ->
                                Row(modifier = Modifier.fillMaxWidth()) {
                                    Text("→ ", fontWeight = FontWeight.Bold, color = Color(0xFFDC2626), fontSize = 15.sp, lineHeight = 27.sp)
                                    NotebookRuledText(
                                        text = note,
                                        fontSize = 14.5.sp,
                                        lineHeight = 27.sp,
                                        color = InkBlue,
                                        italic = false,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }

                    // Opaque boxed formulas / equations / definitions (ruled lines never cut through)
                    if (currentPage.formulasOrEquations.isNotEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFEFF6FF))
                                .border(BorderStroke(1.5.dp, InkBlue), RoundedCornerShape(8.dp))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                if (isHindi) "सूत्र / परिभाषाएँ / समीकरण" else "Definitions / Formulas / Equations",
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                                color = InkBlue
                            )
                            currentPage.formulasOrEquations.forEach { eq ->
                                Text(
                                    "• $eq",
                                    fontFamily = FontFamily.Serif,
                                    fontSize = 14.sp,
                                    lineHeight = 22.sp,
                                    color = InkDark
                                )
                            }
                        }
                    }

                // Embedded Biology hand-drawn NCERT diagram if available
                if (!currentPage.diagramId.isNullOrBlank()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.White)
                            .border(BorderStroke(1.dp, Color(0xFFCBD5E1)), RoundedCornerShape(10.dp))
                            .padding(6.dp)
                    ) {
                        ScientificDiagramCard(
                            diagramId = currentPage.diagramId,
                            title = currentPage.diagramTitle ?: currentPage.topicTitle,
                            caption = currentPage.diagramCaption ?: ""
                        )
                    }
                }

                // Starred exam tip / memory trick highlight
                currentPage.examTip?.let { tip ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(HighlightPink.copy(alpha = 0.72f))
                            .padding(10.dp)
                    ) {
                        Text(
                            "★ ${if (isHindi) "परीक्षा टिप: " else "Exam Tip: "}$tip",
                            fontFamily = FontFamily.Serif,
                            fontStyle = FontStyle.Italic,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            lineHeight = 21.sp,
                            color = Color(0xFF831843)
                        )
                    }
                }

                currentPage.memoryTrick?.let { trick ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(HighlightYellow.copy(alpha = 0.75f))
                            .padding(10.dp)
                    ) {
                        Text(
                            "💡 ${if (isHindi) "याद रखने की ट्रिक: " else "Remember: "}$trick",
                            fontFamily = FontFamily.Serif,
                            fontStyle = FontStyle.Italic,
                            fontSize = 13.5.sp,
                            lineHeight = 20.sp,
                            color = Color(0xFF713F12)
                        )
                    }
                }
                }
            }

            // Floating zoom reset / exit full-screen controls
            if (fullScreen || scale > 1.05f) {
                Row(
                    modifier = Modifier.align(Alignment.TopEnd).padding(top = 14.dp, end = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (scale > 1.05f) {
                        Box(
                            modifier = Modifier.size(36.dp).tactileClickable { scale = 1f }
                                .clip(CircleShape).background(Color.Black.copy(alpha = 0.72f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.ZoomOutMap, "Reset zoom", tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }
                    if (fullScreen) {
                        Box(
                            modifier = Modifier.size(36.dp).tactileClickable { fullScreen = false }
                                .clip(CircleShape).background(Color.Black.copy(alpha = 0.72f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Outlined.FullscreenExit, "Exit fullscreen", tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        // Bottom Prev / Next page bar
        AnimatedVisibility(visible = !fullScreen) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(t.card)
                    .padding(start = 20.dp, end = 20.dp, top = 10.dp, bottom = navBarBottom + 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .tactileClickable { if (pageIndex > 0) pageIndex-- }
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (pageIndex > 0) t.elevated else t.canvas)
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, null, tint = if (pageIndex > 0) t.textPrimary else t.textTertiary, modifier = Modifier.size(16.dp))
                    Text("Prev", style = MaterialTheme.typography.labelMedium, color = if (pageIndex > 0) t.textPrimary else t.textTertiary)
                }

                Text(
                    "${pageIndex + 1} / ${pages.size}",
                    style = MaterialTheme.typography.labelLarge,
                    color = t.textPrimary
                )

                Row(
                    modifier = Modifier
                        .tactileClickable { if (pageIndex < pages.lastIndex) pageIndex++ }
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (pageIndex < pages.lastIndex) t.accent else t.elevated)
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        "Next",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (pageIndex < pages.lastIndex) (if (t.isDark) Color.Black else Color.White) else t.textTertiary
                    )
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, tint = if (pageIndex < pages.lastIndex) (if (t.isDark) Color.Black else Color.White) else t.textTertiary, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

/**
 * Renders natural handwritten print-style notebook text (Kalam font, EN + Hindi)
 * where EVERY line (including wrapped lines and font scaling) sits on its own
 * ruled horizontal blue/grey line using exact TextLayoutResult baselines.
 */
@Composable
private fun NotebookRuledText(
    text: String,
    fontSize: TextUnit,
    lineHeight: TextUnit,
    color: Color,
    italic: Boolean,
    modifier: Modifier = Modifier
) {
    val annotated = remember(text) { ScientificTermHighlighter.annotate(text) }
    var layoutResult by remember(annotated, fontSize, lineHeight) { mutableStateOf<TextLayoutResult?>(null) }
    Text(
        text = annotated,
        fontFamily = HandwrittenFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = fontSize,
        lineHeight = lineHeight,
        color = color,
        onTextLayout = { layoutResult = it },
        modifier = modifier.drawBehind {
            val lr = layoutResult ?: return@drawBehind
            val offsetPx = 4.dp.toPx()
            for (line in 0 until lr.lineCount) {
                val y = lr.getLineBaseline(line) + offsetPx
                drawLine(
                    color = RuledLine,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.4f
                )
            }
        }
    )
}
