package com.biosprint.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.biosprint.app.ui.theme.BioSprintTokens
import com.biosprint.app.ui.theme.subjectAccentColor

/**
 * Reusable, equal-width unified Subject Selector shared across all 3 subject dashboards.
 * Always displays full labels: Biology | Chemistry | Physics (zero clipping or overflow).
 */
@Composable
fun SubjectSelector(
    selectedSubject: String,
    onSelectSubject: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val t = BioSprintTokens.colors
    val chemAccent = subjectAccentColor("CHEMISTRY", t.isDark)
    val physAccent = subjectAccentColor("PHYSICS", t.isDark)

    val tabs = listOf(
        Triple("BIOLOGY", "Biology", t.accent),
        Triple("CHEMISTRY", "Chemistry", chemAccent),
        Triple("PHYSICS", "Physics", physAccent)
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(999.dp))
            .background(t.elevated)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        tabs.forEach { (key, label, activeColor) ->
            val isSelected = selectedSubject.equals(key, ignoreCase = true)
            val bg by animateColorAsState(
                targetValue = if (isSelected) activeColor else Color.Transparent,
                animationSpec = tween(200),
                label = "subj_bg_$key"
            )
            val fg by animateColorAsState(
                targetValue = if (isSelected) (if (t.isDark) Color.Black else Color.White) else t.textSecondary,
                animationSpec = tween(200),
                label = "subj_fg_$key"
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(38.dp)
                    .tactileClickable { onSelectSubject(key) }
                    .clip(RoundedCornerShape(999.dp))
                    .background(bg),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.5.sp),
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = fg,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}
