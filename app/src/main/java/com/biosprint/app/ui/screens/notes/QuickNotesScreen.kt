package com.biosprint.app.ui.screens.notes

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ChevronRight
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.biosprint.app.ui.components.BioBadge
import com.biosprint.app.ui.components.BioCard
import com.biosprint.app.ui.components.EmptyStateCard
import com.biosprint.app.ui.components.ProgressBarLine
import com.biosprint.app.ui.components.chapterAccentPair
import com.biosprint.app.ui.components.tactileClickable
import com.biosprint.app.ui.theme.BioSprintTokens
import com.biosprint.app.ui.theme.TabularNumsFeature
import com.biosprint.app.ui.viewmodel.MainViewModel

@Composable
fun QuickNotesScreen(
    viewModel: MainViewModel,
    onOpenChapter: (String) -> Unit,
    onOpenTopic: (String) -> Unit
) {
    val stats by viewModel.stats.collectAsState()
    val t = BioSprintTokens.colors
    var query by remember { mutableStateOf("") }

    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val matchingTopics = remember(query) {
        if (query.isBlank()) emptyList()
        else viewModel.allTopics.filter {
            it.title.contains(query, ignoreCase = true) ||
                it.intro.contains(query, ignoreCase = true) ||
                it.terminology.any { term -> term.contains(query, ignoreCase = true) }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(t.canvas),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = statusBarTop + 16.dp,
            bottom = navBarBottom + 100.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Quick Notes",
                    style = MaterialTheme.typography.headlineMedium,
                    color = t.textPrimary
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Class 10 · ${viewModel.chapters.size} Chapters · ${viewModel.allTopics.size} Topics",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFeatureSettings = TabularNumsFeature
                    ),
                    color = t.textSecondary
                )
            }
        }

        // Single-line 48dp full-pill search bar
        item {
            val pillShape = RoundedCornerShape(999.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(pillShape)
                    .background(t.card, pillShape)
                    .border(BorderStroke(1.dp, t.border), pillShape)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = null,
                    tint = t.textTertiary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(10.dp))
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (query.isEmpty()) {
                        Text(
                            text = "Search topics, nephron, auxin...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = t.textTertiary,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = t.textPrimary),
                        cursorBrush = SolidColor(t.accent),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (query.isNotEmpty()) {
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Clear search",
                        tint = t.textSecondary,
                        modifier = Modifier
                            .size(18.dp)
                            .tactileClickable { query = "" }
                    )
                }
            }
        }

        if (query.isNotBlank()) {
            if (matchingTopics.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Outlined.SearchOff,
                        title = "No matching topics",
                        message = "Try searching another keyword like photosynthesis, heart, or Mendel."
                    )
                }
            } else {
                items(matchingTopics, key = { it.id }) { topic ->
                    val completed = topic.id in stats.completedTopicIds
                    BioCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 20.dp,
                        onClick = { onOpenTopic(topic.id) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(t.accentTint),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (completed) Icons.Outlined.CheckCircle else Icons.Outlined.MenuBook,
                                    contentDescription = null,
                                    tint = t.accent,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = topic.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = t.textPrimary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = topic.intro,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = t.textSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.Outlined.ChevronRight,
                                contentDescription = null,
                                tint = t.textTertiary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        } else {
            items(viewModel.chapters, key = { it.id }) { chapter ->
                val (accent, accentBg) = chapterAccentPair(chapter.accentColor)
                val topics = viewModel.getTopicsForChapter(chapter.id)
                val done = topics.count { it.id in stats.completedTopicIds }
                val progress = if (topics.isEmpty()) 0f else done.toFloat() / topics.size.toFloat()

                BioCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 24.dp,
                    onClick = { onOpenChapter(chapter.id) }
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            BioBadge(
                                text = "${chapter.number} · ${chapter.ncertUnit.substringBefore(":")}",
                                containerColor = accentBg,
                                contentColor = accent
                            )
                            Text(
                                text = "$done/${topics.size} done",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFeatureSettings = TabularNumsFeature
                                ),
                                color = t.textSecondary,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = chapter.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = t.textPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = chapter.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = t.textSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(14.dp))
                        ProgressBarLine(progress = progress, color = accent, height = 6.dp)
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${topics.size} topics · ~${chapter.estimatedMinutes} min",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFeatureSettings = TabularNumsFeature
                                ),
                                fontWeight = FontWeight.Normal,
                                color = t.textTertiary,
                                maxLines = 1,
                                softWrap = false
                            )
                            Text(
                                text = "Open →",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = t.accentLink,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }
    }
}
