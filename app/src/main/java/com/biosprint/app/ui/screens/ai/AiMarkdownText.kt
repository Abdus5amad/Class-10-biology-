package com.biosprint.app.ui.screens.ai

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.biosprint.app.ui.theme.BioSprintTokens

/**
 * Lightweight Compose renderer for Markdown-formatted AI Science answers
 * (headings, bullet points, bold emphasis, horizontal dividers, clean formulas).
 */
@Composable
fun AiMarkdownText(
    rawText: String,
    textColor: Color = BioSprintTokens.colors.textPrimary,
    accentColor: Color = BioSprintTokens.colors.accentLink
) {
    val t = BioSprintTokens.colors
    val lines = remember(rawText) {
        rawText
            .replace("\r\n", "\n")
            .split("\n")
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        lines.forEach { rawLine ->
            val line = rawLine.trim()
            when {
                line.isEmpty() -> Spacer(Modifier.padding(vertical = 1.dp))
                line == "---" || line == "***" -> {
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 4.dp),
                        thickness = 1.dp,
                        color = t.divider
                    )
                }
                line.startsWith("### ") -> {
                    Text(
                        text = cleanInlineFormula(line.removePrefix("### ").trim()).replace("**", ""),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = accentColor,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                line.startsWith("## ") || line.startsWith("# ") -> {
                    val heading = line.removePrefix("## ").removePrefix("# ").trim().replace("**", "")
                    Text(
                        text = cleanInlineFormula(heading),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = textColor,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
                line.startsWith("> ") -> {
                    Text(
                        text = parseInlineBold(cleanInlineFormula(line.removePrefix("> ").trim()), textColor),
                        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                        color = t.textSecondary,
                        modifier = Modifier.padding(start = 10.dp, top = 2.dp, bottom = 2.dp)
                    )
                }
                line.startsWith("* ") || line.startsWith("- ") || line.startsWith("• ") -> {
                    val bulletContent = line.drop(2).trim()
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text("•", color = accentColor, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = parseInlineBold(cleanInlineFormula(bulletContent), textColor),
                            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                            color = textColor,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                else -> {
                    Text(
                        text = parseInlineBold(cleanInlineFormula(line), textColor),
                        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                        color = textColor
                    )
                }
            }
        }
    }
}

private fun cleanInlineFormula(text: String): String {
    return text
        .replace("$$", "")
        .replace("\\times", "×")
        .replace("\\propto", "∝")
        .replace("\\Omega", "Ω")
        .replace("\\rightarrow", "→")
        .replace("\\to", "→")
        .replace("\\degree", "°")
        .replace("\\circ", "°")
        .replace("\\Delta", "Δ")
        .replace("\\text{", "")
        .replace("}", "")
        .replace("\\frac{", "(")
        .replace("}{", " / ")
        .replace("$", "")
}

private fun parseInlineBold(text: String, defaultColor: Color): AnnotatedString {
    return buildAnnotatedString {
        var idx = 0
        while (idx < text.length) {
            val start = text.indexOf("**", idx)
            if (start == -1) {
                append(text.substring(idx))
                break
            }
            append(text.substring(idx, start))
            val end = text.indexOf("**", start + 2)
            if (end == -1) {
                append(text.substring(start))
                break
            }
            withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = defaultColor)) {
                append(text.substring(start + 2, end))
            }
            idx = end + 2
        }
    }
}
