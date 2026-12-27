package com.biosprint.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.biosprint.app.ui.theme.EmeraldDark
import com.biosprint.app.ui.theme.EmeraldPrimary

/**
 * Custom BioSprint brand logo: Minimal leaf silhouette merged with a DNA double helix.
 */
@Composable
fun BioSprintLogo(
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    inverted: Boolean = false
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // Rounded emerald squircle background
        if (!inverted) {
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFF1DB978), EmeraldPrimary, EmeraldDark),
                    start = Offset(0f, 0f),
                    end = Offset(w, h)
                ),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.26f, w * 0.26f)
            )
        } else {
            drawRoundRect(
                color = Color.White,
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.26f, w * 0.26f)
            )
        }

        // Leaf shape
        val leafColor = if (inverted) EmeraldPrimary else Color.White
        val helixA = if (inverted) Color.White else EmeraldPrimary
        val helixB = if (inverted) Color(0xFFD9F5E8) else EmeraldDark

        val leafPath = Path().apply {
            moveTo(w * 0.50f, h * 0.16f)
            cubicTo(w * 0.26f, h * 0.28f, w * 0.18f, h * 0.50f, w * 0.26f, h * 0.69f)
            cubicTo(w * 0.31f, h * 0.80f, w * 0.42f, h * 0.84f, w * 0.50f, h * 0.84f)
            cubicTo(w * 0.58f, h * 0.84f, w * 0.69f, h * 0.80f, w * 0.74f, h * 0.69f)
            cubicTo(w * 0.82f, h * 0.50f, w * 0.74f, h * 0.28f, w * 0.50f, h * 0.16f)
            close()
        }
        drawPath(path = leafPath, color = leafColor)

        // DNA strand 1
        val strand1 = Path().apply {
            moveTo(w * 0.39f, h * 0.31f)
            cubicTo(w * 0.39f, h * 0.41f, w * 0.61f, h * 0.41f, w * 0.61f, h * 0.51f)
            cubicTo(w * 0.61f, h * 0.61f, w * 0.39f, h * 0.61f, w * 0.39f, h * 0.71f)
        }
        drawPath(
            path = strand1,
            color = helixA,
            style = Stroke(width = w * 0.045f, cap = StrokeCap.Round)
        )

        // DNA strand 2
        val strand2 = Path().apply {
            moveTo(w * 0.61f, h * 0.31f)
            cubicTo(w * 0.61f, h * 0.41f, w * 0.39f, h * 0.41f, w * 0.39f, h * 0.51f)
            cubicTo(w * 0.39f, h * 0.61f, w * 0.61f, h * 0.61f, w * 0.61f, h * 0.71f)
        }
        drawPath(
            path = strand2,
            color = helixB,
            style = Stroke(width = w * 0.045f, cap = StrokeCap.Round)
        )

        // Base-pair rungs
        val rungs = listOf(0.365f, 0.455f, 0.565f, 0.655f)
        for (ry in rungs) {
            drawLine(
                color = helixA,
                start = Offset(w * 0.435f, h * ry),
                end = Offset(w * 0.565f, h * ry),
                strokeWidth = w * 0.028f,
                cap = StrokeCap.Round
            )
        }

        // Leaf stem
        drawLine(
            color = leafColor,
            start = Offset(w * 0.50f, h * 0.83f),
            end = Offset(w * 0.50f, h * 0.90f),
            strokeWidth = w * 0.036f,
            cap = StrokeCap.Round
        )
    }
}
