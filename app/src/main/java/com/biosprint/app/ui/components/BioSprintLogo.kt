package com.biosprint.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.biosprint.app.ui.theme.EmeraldDark
import com.biosprint.app.ui.theme.EmeraldPrimary

/**
 * SciSprint tri-science brand mark combining:
 * - Physics: tilted atom orbital rings
 * - Biology: minimal central leaf/cell silhouette
 * - Chemistry: orbiting molecular nodes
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
        val cx = w / 2f
        val cy = h / 2f

        // Squircle container
        if (!inverted) {
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFF0E1B15), Color(0xFF0B1310)),
                    start = Offset(0f, 0f),
                    end = Offset(w, h)
                ),
                cornerRadius = CornerRadius(w * 0.26f, w * 0.26f)
            )
            // Subtle emerald inner border
            drawRoundRect(
                color = Color(0xFF22C55E).copy(alpha = 0.42f),
                cornerRadius = CornerRadius(w * 0.26f, w * 0.26f),
                style = Stroke(width = w * 0.025f)
            )
        } else {
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFF13241C), Color(0xFF0B1310)),
                    start = Offset(0f, 0f),
                    end = Offset(w, h)
                ),
                cornerRadius = CornerRadius(w * 0.26f, w * 0.26f)
            )
            drawRoundRect(
                color = Color(0xFF22C55E).copy(alpha = 0.55f),
                cornerRadius = CornerRadius(w * 0.26f, w * 0.26f),
                style = Stroke(width = w * 0.028f)
            )
        }

        // Physics: tilted orbital ellipses
        val orbitSize = Size(w * 0.72f, h * 0.30f)
        val orbitTopLeft = Offset(cx - orbitSize.width / 2f, cy - orbitSize.height / 2f)

        rotate(degrees = -30f, pivot = Offset(cx, cy)) {
            drawOval(
                color = Color(0xFF22C55E),
                topLeft = orbitTopLeft,
                size = orbitSize,
                style = Stroke(width = w * 0.036f)
            )
        }
        rotate(degrees = 30f, pivot = Offset(cx, cy)) {
            drawOval(
                color = Color(0xFF86EFAC).copy(alpha = 0.85f),
                topLeft = orbitTopLeft,
                size = orbitSize,
                style = Stroke(width = w * 0.030f)
            )
        }

        // Biology: crisp minimal leaf/cell core
        val leafPath = Path().apply {
            moveTo(w * 0.50f, h * 0.27f)
            cubicTo(w * 0.37f, h * 0.36f, w * 0.33f, h * 0.49f, w * 0.37f, h * 0.60f)
            cubicTo(w * 0.40f, h * 0.68f, w * 0.45f, h * 0.73f, w * 0.50f, h * 0.73f)
            cubicTo(w * 0.55f, h * 0.73f, w * 0.60f, h * 0.68f, w * 0.63f, h * 0.60f)
            cubicTo(w * 0.67f, h * 0.49f, w * 0.63f, h * 0.36f, w * 0.50f, h * 0.27f)
            close()
        }
        drawPath(path = leafPath, color = Color.White)

        // Inner leaf veins in emerald
        drawLine(
            color = EmeraldPrimary,
            start = Offset(w * 0.50f, h * 0.39f),
            end = Offset(w * 0.50f, h * 0.69f),
            strokeWidth = w * 0.028f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = EmeraldDark,
            start = Offset(w * 0.50f, h * 0.52f),
            end = Offset(w * 0.42f, h * 0.46f),
            strokeWidth = w * 0.022f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = EmeraldDark,
            start = Offset(w * 0.50f, h * 0.58f),
            end = Offset(w * 0.58f, h * 0.51f),
            strokeWidth = w * 0.022f,
            cap = StrokeCap.Round
        )

        // Chemistry: crisp molecular orbital nodes
        drawCircle(
            color = Color.White,
            radius = w * 0.050f,
            center = Offset(w * 0.77f, h * 0.36f)
        )
        drawCircle(
            color = Color(0xFF22C55E),
            radius = w * 0.044f,
            center = Offset(w * 0.24f, h * 0.63f)
        )
        drawCircle(
            color = Color(0xFF86EFAC),
            radius = w * 0.036f,
            center = Offset(w * 0.75f, h * 0.65f)
        )
    }
}
