package com.biosprint.app.ui.screens.notes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.biosprint.app.BioSprintApplication
import com.biosprint.app.data.model.BoardCurriculum
import com.biosprint.app.monetization.ContentAccessManager
import com.biosprint.app.ui.components.BioBadge
import com.biosprint.app.ui.components.BioCard
import com.biosprint.app.ui.components.EmptyStateCard
import com.biosprint.app.ui.components.ProgressBarLine
import com.biosprint.app.ui.components.SubjectSelector
import com.biosprint.app.ui.components.chapterAccentPair
import com.biosprint.app.ui.components.tactileClickable
import com.biosprint.app.ui.screens.pro.ProLockBadge
import com.biosprint.app.ui.theme.BioSprintStrings
import com.biosprint.app.ui.theme.BioSprintTokens
import com.biosprint.app.ui.theme.TabularNumsFeature
import com.biosprint.app.ui.theme.subjectAccentColor
import com.biosprint.app.ui.theme.subjectTintColor
import com.biosprint.app.ui.viewmodel.MainViewModel

@Composable
fun QuickNotesScreen(
    viewModel: MainViewModel,
    onOpenChapter: (String) -> Unit,
    onOpenTopic: (String) -> Unit,
    onOpenChemistryChapter: (String) -> Unit,
    onOpenChemistryTopic: (String) -> Unit,
    onOpenPhysicsChapter: (String) -> Unit,
    onOpenPhysicsTopic: (String) -> Unit,
    onOpenHandwrittenChapter: (String, String) -> Unit,
    onOpenPro: () -> Unit = {}
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val app = context.applicationContext as? BioSprintApplication
    val isPro = app?.billingManager?.entitlement?.collectAsState()?.value?.isPro == true
    val settings by viewModel.settings.collectAsState()
    val stats by viewModel.stats.collectAsState()
    val t = BioSprintTokens.colors
    val s = BioSprintStrings.current
    var query by remember { mutableStateOf("") }

    val subject = settings.selectedSubject.uppercase()
    val isHindi = s.isHindi
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val chemAccent = subjectAccentColor("CHEMISTRY", t.isDark)
    val chemBg = subjectTintColor("CHEMISTRY", t.isDark)
    val physAccent = subjectAccentColor("PHYSICS", t.isDark)
    val physBg = subjectTintColor("PHYSICS", t.isDark)

    val bioChapters = remember(isHindi) { viewModel.getChaptersLocalized(isHindi) }
    val bioAllTopics = remember(isHindi) { viewModel.getAllTopicsLocalized(isHindi) }
    val chemTopicsLoc = remember(isHindi) { viewModel.chemistryRepository.getTopics(isHindi) }
    val physTopicsLoc = remember(isHindi) { viewModel.physicsRepository.getTopics(isHindi) }

    val subtitleText = when (subject) {
        "CHEMISTRY" -> BoardCurriculum.subjectSubtitle("CHEMISTRY", settings.selectedBoard, viewModel.chemistryRepository.chapters.size, chemTopicsLoc.size, isHindi)
        "PHYSICS" -> BoardCurriculum.subjectSubtitle("PHYSICS", settings.selectedBoard, viewModel.physicsRepository.chapters.size, physTopicsLoc.size, isHindi)
        else -> BoardCurriculum.subjectSubtitle("BIOLOGY", settings.selectedBoard, bioChapters.size, bioAllTopics.size, isHindi)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(t.canvas),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = statusBarTop + 16.dp, bottom = navBarBottom + 104.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(s.quickNotes, style = MaterialTheme.typography.headlineMedium, color = t.textPrimary)
                Spacer(Modifier.height(4.dp))
                Text(subtitleText, style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = TabularNumsFeature), color = t.textSecondary)
            }
        }

        // Shared Subject Selector
        item {
            SubjectSelector(
                selectedSubject = subject,
                onSelectSubject = {
                    query = ""
                    viewModel.updateSettings(settings.copy(selectedSubject = it))
                }
            )
        }

        // Single-line 48dp full-pill search bar
        item {
            val pillShape = RoundedCornerShape(999.dp)
            val placeholder = when (subject) {
                "CHEMISTRY" -> if (isHindi) "समीकरण, pH, धातु खोजें..." else "Search equations, pH, metals..."
                "PHYSICS" -> if (isHindi) "दर्पण, लेंस, ओम का नियम खोजें..." else "Search mirror, lens, Ohm's law..."
                else -> if (isHindi) "विषय खोजें, नेफ्रॉन, ऑक्सिन..." else "Search topics, nephron, auxin..."
            }
            Row(
                modifier = Modifier.fillMaxWidth().height(48.dp).clip(pillShape).background(t.card, pillShape).border(BorderStroke(1.dp, t.border), pillShape).padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.Search, null, tint = t.textTertiary, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(10.dp))
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (query.isEmpty()) Text(placeholder, style = MaterialTheme.typography.bodyMedium, color = t.textTertiary, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                    BasicTextField(value = query, onValueChange = { query = it }, singleLine = true, textStyle = MaterialTheme.typography.bodyMedium.copy(color = t.textPrimary), cursorBrush = SolidColor(t.accent), modifier = Modifier.fillMaxWidth())
                }
                if (query.isNotEmpty()) {
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.Rounded.Close, "Clear", tint = t.textSecondary, modifier = Modifier.size(18.dp).tactileClickable { query = "" })
                }
            }
        }

        when (subject) {
            "CHEMISTRY" -> {
                val repo = viewModel.chemistryRepository
                if (query.isNotBlank()) {
                    val hits = chemTopicsLoc.filter { it.title.contains(query, true) || it.intro.contains(query, true) }
                    if (hits.isEmpty()) {
                        item {
                            EmptyStateCard(
                                Icons.Outlined.SearchOff,
                                if (isHindi) "कोई रसायन विषय नहीं मिला" else "No matching Chemistry topics",
                                if (isHindi) "pH, रेडॉक्स, सहसंयोजक या धातु खोजें।" else "Try searching pH, redox, covalent, or metals."
                            )
                        }
                    } else {
                        items(hits, key = { it.id }) { topic ->
                            TopicSearchRow(topic.title, topic.intro, topic.id in stats.completedTopicIds, chemAccent, chemBg) { onOpenChemistryTopic(topic.id) }
                        }
                    }
                } else {
                    items(repo.chapters, key = { it.id }) { ch ->
                        val chTopics = repo.getTopicsForChapter(ch.id, isHindi)
                        val done = chTopics.count { it.id in stats.completedTopicIds }
                        val prog = if (chTopics.isEmpty()) 0f else done.toFloat() / chTopics.size.toFloat()
                        val bNote = BoardCurriculum.chapterBoardNote(ch.id, settings.selectedBoard)
                        val badgeLabel = if (isHindi) bNote.boardLabelHi else bNote.boardLabelEn
                        ChapterNoteCard(
                            badge = "${ch.number} · $badgeLabel",
                            title = if (isHindi && ch.hindiTitle.isNotBlank()) ch.hindiTitle else ch.title,
                            subtitle = if (isHindi) bNote.syllabusNoteHi else ch.subtitle,
                            done = done,
                            total = chTopics.size,
                            minutes = ch.estimatedMinutes,
                            progress = prog,
                            accent = if (ch.isBoardExam || BoardCurriculum.isBiharBoard(settings.selectedBoard)) chemAccent else t.chapterAmber,
                            accentBg = if (ch.isBoardExam || BoardCurriculum.isBiharBoard(settings.selectedBoard)) chemBg else t.chapterAmberBg,
                            isHindi = isHindi,
                            isHandwrittenLocked = !ContentAccessManager.canAccessHandwrittenNotes("CHEMISTRY", isPro),
                            onOpenNormal = { onOpenChemistryChapter(ch.id) },
                            onOpenHandwritten = { onOpenHandwrittenChapter("CHEMISTRY", ch.id) },
                            onOpenPro = onOpenPro
                        )
                    }
                }
            }

            "PHYSICS" -> {
                val repo = viewModel.physicsRepository
                if (query.isNotBlank()) {
                    val hits = physTopicsLoc.filter { it.title.contains(query, true) || it.intro.contains(query, true) }
                    if (hits.isEmpty()) {
                        item {
                            EmptyStateCard(
                                Icons.Outlined.SearchOff,
                                if (isHindi) "कोई भौतिक विषय नहीं मिला" else "No matching Physics topics",
                                if (isHindi) "दर्पण, लेंस, ओम या परिनालिका खोजें।" else "Try searching mirror, lens, Ohm, or solenoid."
                            )
                        }
                    } else {
                        items(hits, key = { it.id }) { topic ->
                            TopicSearchRow(topic.title, topic.intro, topic.id in stats.completedTopicIds, physAccent, physBg) { onOpenPhysicsTopic(topic.id) }
                        }
                    }
                } else {
                    items(repo.chapters, key = { it.id }) { ch ->
                        val chTopics = repo.getTopicsForChapter(ch.id, isHindi)
                        val done = chTopics.count { it.id in stats.completedTopicIds }
                        val prog = if (chTopics.isEmpty()) 0f else done.toFloat() / chTopics.size.toFloat()
                        val bNote = BoardCurriculum.chapterBoardNote(ch.id, settings.selectedBoard)
                        val badgeLabel = if (isHindi) bNote.boardLabelHi else bNote.boardLabelEn
                        ChapterNoteCard(
                            badge = "${ch.number} · $badgeLabel",
                            title = if (isHindi && ch.hindiTitle.isNotBlank()) ch.hindiTitle else ch.title,
                            subtitle = if (isHindi) bNote.syllabusNoteHi else ch.subtitle,
                            done = done,
                            total = chTopics.size,
                            minutes = ch.estimatedMinutes,
                            progress = prog,
                            accent = physAccent,
                            accentBg = physBg,
                            isHindi = isHindi,
                            isHandwrittenLocked = !ContentAccessManager.canAccessHandwrittenNotes("PHYSICS", isPro),
                            onOpenNormal = { onOpenPhysicsChapter(ch.id) },
                            onOpenHandwritten = { onOpenHandwrittenChapter("PHYSICS", ch.id) },
                            onOpenPro = onOpenPro
                        )
                    }
                }
            }

            else -> {
                if (query.isNotBlank()) {
                    val hits = bioAllTopics.filter {
                        it.title.contains(query, true) || it.intro.contains(query, true) || it.terminology.any { term -> term.contains(query, true) }
                    }
                    if (hits.isEmpty()) {
                        item {
                            EmptyStateCard(
                                Icons.Outlined.SearchOff,
                                if (isHindi) "कोई जीव विज्ञान विषय नहीं मिला" else "No matching Biology topics",
                                if (isHindi) "प्रकाश संश्लेषण, हृदय या मेंडल खोजें।" else "Try searching photosynthesis, heart, or Mendel."
                            )
                        }
                    } else {
                        items(hits, key = { it.id }) { topic ->
                            TopicSearchRow(topic.title, topic.intro, topic.id in stats.completedTopicIds, t.accent, t.accentTint) { onOpenTopic(topic.id) }
                        }
                    }
                } else {
                    items(bioChapters, key = { it.id }) { ch ->
                        val (accent, accentBg) = chapterAccentPair(ch.accentColor)
                        val chTopics = viewModel.getTopicsForChapterLocalized(ch.id, isHindi)
                        val done = chTopics.count { it.id in stats.completedTopicIds }
                        val prog = if (chTopics.isEmpty()) 0f else done.toFloat() / chTopics.size.toFloat()
                        val bNote = BoardCurriculum.chapterBoardNote(ch.id, settings.selectedBoard)
                        ChapterNoteCard(
                            badge = "${ch.number} · ${if (isHindi) bNote.boardLabelHi else ch.ncertUnit.substringBefore(":")}",
                            title = ch.title,
                            subtitle = ch.subtitle,
                            done = done,
                            total = chTopics.size,
                            minutes = ch.estimatedMinutes,
                            progress = prog,
                            accent = accent,
                            accentBg = accentBg,
                            isHindi = isHindi,
                            isHandwrittenLocked = !ContentAccessManager.canAccessHandwrittenNotes("BIOLOGY", isPro),
                            onOpenNormal = { onOpenChapter(ch.id) },
                            onOpenHandwritten = { onOpenHandwrittenChapter("BIOLOGY", ch.id) },
                            onOpenPro = onOpenPro
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChapterNoteCard(
    badge: String,
    title: String,
    subtitle: String,
    done: Int,
    total: Int,
    minutes: Int,
    progress: Float,
    accent: Color,
    accentBg: Color,
    isHindi: Boolean = false,
    isHandwrittenLocked: Boolean = false,
    onOpenNormal: () -> Unit,
    onOpenHandwritten: () -> Unit,
    onOpenPro: () -> Unit = {}
) {
    val t = BioSprintTokens.colors

    BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                BioBadge(text = badge, containerColor = accentBg, contentColor = accent)
                Text(if (isHindi) "$done/$total पूर्ण" else "$done/$total done", style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = TabularNumsFeature), color = t.textSecondary, maxLines = 1, softWrap = false)
            }
            Spacer(Modifier.height(10.dp))
            Text(title, style = MaterialTheme.typography.titleLarge, color = t.textPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(3.dp))
            Text(
                if (isHindi) "$total विषय · ~$minutes मिनट · $subtitle" else "$total topics · ~$minutes min · $subtitle",
                style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = TabularNumsFeature),
                color = t.textSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(12.dp))
            ProgressBarLine(progress = progress, color = accent, height = 6.dp)
            Spacer(Modifier.height(14.dp))
            DualChapterNoteButtons(
                isHindi = isHindi,
                isHandwrittenLocked = isHandwrittenLocked,
                onOpenNormal = onOpenNormal,
                onOpenHandwritten = onOpenHandwritten,
                onOpenPro = onOpenPro
            )
        }
    }
}

/**
 * Shared side-by-side chapter cards rendered identically in Biology, Chemistry & Physics:
 * [ Normal Notes ]  [ Handwritten Notes (or PRO-locked) ]
 */
@Composable
fun DualChapterNoteButtons(
    isHindi: Boolean,
    isHandwrittenLocked: Boolean,
    onOpenNormal: () -> Unit,
    onOpenHandwritten: () -> Unit,
    onOpenPro: () -> Unit,
    modifier: Modifier = Modifier
) {
    val t = BioSprintTokens.colors
    val hwAccent = if (t.isDark) Color(0xFFFBBF24) else Color(0xFFB45309)
    val hwBg = if (t.isDark) Color(0x26F59E0B) else Color(0xFFFEF3C7)
    val normalAccent = if (t.isDark) Color(0xFF34D37B) else Color(0xFF136A39)
    val normalBg = if (t.isDark) Color(0xFF0F261A) else Color(0xFFE0F6E8)
    val proGold = Color(0xFFD4A017)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Max),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(16.dp))
                .background(normalBg)
                .border(BorderStroke(1.dp, normalAccent.copy(alpha = 0.35f)), RoundedCornerShape(16.dp))
                .tactileClickable(onClick = onOpenNormal)
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.MenuBook,
                contentDescription = if (isHindi) "सामान्य नोट्स" else "Normal Notes",
                tint = normalAccent,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = if (isHindi) "सामान्य नोट्स" else "Normal Notes",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = t.textPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (isHindi) "विस्तृत अध्याय नोट्स" else "Detailed Chapter Notes",
                style = MaterialTheme.typography.labelSmall,
                color = t.textSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(16.dp))
                .background(if (isHandwrittenLocked) t.elevated else hwBg)
                .border(
                    BorderStroke(1.dp, if (isHandwrittenLocked) proGold.copy(alpha = 0.45f) else hwAccent.copy(alpha = 0.40f)),
                    RoundedCornerShape(16.dp)
                )
                .tactileClickable(onClick = { if (isHandwrittenLocked) onOpenPro() else onOpenHandwritten() })
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.EditNote,
                    contentDescription = if (isHindi) "हस्तलिखित नोट्स" else "Handwritten Notes",
                    tint = if (isHandwrittenLocked) proGold else hwAccent,
                    modifier = Modifier.size(20.dp)
                )
                if (isHandwrittenLocked) {
                    ProLockBadge()
                }
            }
            Text(
                text = if (isHindi) "हस्तलिखित नोट्स" else "Handwritten Notes",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = t.textPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = when {
                    isHandwrittenLocked && isHindi -> "SciSprint Pro से अनलॉक करें"
                    isHandwrittenLocked -> "Unlock with SciSprint Pro"
                    isHindi -> "नोटबुक-शैली नोट्स"
                    else -> "Notebook-Style Notes"
                },
                style = MaterialTheme.typography.labelSmall,
                color = if (isHandwrittenLocked) proGold else t.textSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun TopicSearchRow(title: String, intro: String, completed: Boolean, accent: Color, accentBg: Color, onClick: () -> Unit) {
    val t = BioSprintTokens.colors
    BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, onClick = onClick) {
        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(40.dp).clip(RoundedCornerShape(14.dp)).background(accentBg), contentAlignment = Alignment.Center) {
                Icon(if (completed) Icons.Outlined.CheckCircle else Icons.Outlined.MenuBook, null, tint = accent, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = t.textPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(2.dp))
                Text(intro, style = MaterialTheme.typography.bodySmall, color = t.textSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            Spacer(Modifier.width(8.dp))
            Icon(Icons.Outlined.ChevronRight, null, tint = t.textTertiary, modifier = Modifier.size(20.dp))
        }
    }
}
