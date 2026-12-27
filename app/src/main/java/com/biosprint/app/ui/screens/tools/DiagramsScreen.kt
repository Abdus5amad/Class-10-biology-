package com.biosprint.app.ui.screens.tools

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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.biosprint.app.ui.components.ScientificDiagramCard
import com.biosprint.app.ui.components.tactileClickable
import com.biosprint.app.ui.theme.BioSprintStrings
import com.biosprint.app.ui.theme.BioSprintTokens
import com.biosprint.app.ui.viewmodel.MainViewModel

@Composable
fun DiagramsScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val t = BioSprintTokens.colors
    val s = BioSprintStrings.current
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val diagramTopics = viewModel.allTopics.filter { it.diagramId != "none" && it.diagramId.isNotBlank() }

    Column(modifier = Modifier.fillMaxSize().background(t.canvas)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = statusBarTop + 14.dp, bottom = 12.dp),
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
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = t.textPrimary, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column {
                Text(s.diagramsTitle, style = MaterialTheme.typography.headlineMedium, color = t.textPrimary)
                Text("${diagramTopics.size} offline labelled NCERT diagrams · Pinch to zoom", style = MaterialTheme.typography.bodySmall, color = t.textSecondary)
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = navBarBottom + 36.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            items(diagramTopics, key = { it.id }) { topic ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(if (t.isDark) Color(0xFFF4F4F0) else t.card)
                        .border(BorderStroke(1.dp, t.border), RoundedCornerShape(22.dp))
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
    }
}
