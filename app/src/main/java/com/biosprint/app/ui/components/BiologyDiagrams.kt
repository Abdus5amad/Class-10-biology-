package com.biosprint.app.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

/**
 * Interactive, crisp, zoomable vector scientific diagram card.
 * All diagrams are rendered offline via Compose Canvas with authentic NCERT labels.
 */
@Composable
fun ScientificDiagramCard(
    diagramId: String,
    title: String,
    caption: String,
    modifier: Modifier = Modifier
) {
    if (diagramId == "none" || diagramId.isBlank()) return

    var showFullscreen by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Tap zoom to pinch & inspect labels",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Surface(
                    onClick = { showFullscreen = true },
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ZoomIn,
                            contentDescription = "Zoom diagram",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Zoom",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
            ) {
                BiologyDiagramCanvas(
                    diagramId = diagramId,
                    modifier = Modifier.fillMaxSize()
                )
            }

            if (caption.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = caption,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    if (showFullscreen) {
        ZoomableDiagramDialog(
            diagramId = diagramId,
            title = title,
            caption = caption,
            onDismiss = { showFullscreen = false }
        )
    }
}

@Composable
fun ZoomableDiagramDialog(
    diagramId: String,
    title: String,
    caption: String,
    onDismiss: () -> Unit
) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Pinch to zoom · Drag to pan (${(scale * 100).toInt()}%)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row {
                        IconButton(onClick = { scale = 1f; offsetX = 0f; offsetY = 0f }) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Reset zoom")
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close")
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                        .pointerInput(Unit) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                val newScale = (scale * zoom).coerceIn(1f, 3.5f)
                                scale = newScale
                                if (newScale > 1f) {
                                    offsetX += pan.x
                                    offsetY += pan.y
                                } else {
                                    offsetX = 0f
                                    offsetY = 0f
                                }
                            }
                        }
                ) {
                    BiologyDiagramCanvas(
                        diagramId = diagramId,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer(
                                scaleX = scale,
                                scaleY = scale,
                                translationX = offsetX,
                                translationY = offsetY
                            )
                    )
                }

                Text(
                    text = caption,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    }
}

private fun DrawScope.label(
    text: String,
    x: Float,
    y: Float,
    color: Color,
    sizePx: Float = 24f,
    bold: Boolean = false,
    center: Boolean = false
) {
    val paint = Paint().apply {
        isAntiAlias = true
        this.color = color.toArgb()
        textSize = sizePx
        typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
        textAlign = if (center) Paint.Align.CENTER else Paint.Align.LEFT
    }
    drawContext.canvas.nativeCanvas.drawText(text, x, y, paint)
}

private fun DrawScope.callout(
    labelText: String,
    anchor: Offset,
    textPos: Offset,
    lineColor: Color,
    textColor: Color,
    alignCenter: Boolean = false,
    sizePx: Float = 23f
) {
    drawCircle(color = lineColor, radius = 4.5f, center = anchor)
    drawLine(
        color = lineColor,
        start = anchor,
        end = Offset(textPos.x - if (alignCenter) 0f else 6f, textPos.y - 6f),
        strokeWidth = 2.2f
    )
    label(labelText, textPos.x, textPos.y, textColor, sizePx = sizePx, bold = true, center = alignCenter)
}

@Composable
fun BiologyDiagramCanvas(
    diagramId: String,
    modifier: Modifier = Modifier
) {
    val textColor = MaterialTheme.colorScheme.onSurface
    val mutedColor = MaterialTheme.colorScheme.onSurfaceVariant
    val primary = MaterialTheme.colorScheme.primary

    Canvas(modifier = modifier.padding(8.dp)) {
        val w = size.width
        val h = size.height
        val fs = (minOf(w, h) * 0.058f).coerceIn(18f, 28f)

        when (diagramId) {
            "photosynthesis" -> drawPhotosynthesis(w, h, fs, textColor, mutedColor)
            "amoeba_nutrition" -> drawAmoeba(w, h, fs, textColor, mutedColor)
            "digestive_system" -> drawDigestiveSystem(w, h, fs, textColor, mutedColor)
            "respiratory_system" -> drawRespiratorySystem(w, h, fs, textColor, mutedColor)
            "heart_circulation" -> drawHeartCirculation(w, h, fs, textColor, mutedColor)
            "nephron" -> drawNephron(w, h, fs, textColor, mutedColor)
            "neuron" -> drawNeuron(w, h, fs, textColor, mutedColor)
            "reflex_arc" -> drawReflexArc(w, h, fs, textColor, mutedColor)
            "human_brain" -> drawHumanBrain(w, h, fs, textColor, mutedColor)
            "flower_structure" -> drawFlowerStructure(w, h, fs, textColor, mutedColor)
            "male_reproductive" -> drawMaleReproductive(w, h, fs, textColor, mutedColor)
            "female_reproductive" -> drawFemaleReproductive(w, h, fs, textColor, mutedColor)
            "monohybrid_cross" -> drawMonohybridCross(w, h, fs, textColor, primary)
            "sex_determination" -> drawSexDetermination(w, h, fs, textColor, primary)
            "food_chain_pyramid" -> drawFoodChainPyramid(w, h, fs, textColor)
            "ozone_layer" -> drawOzoneLayer(w, h, fs, textColor)
            else -> drawPhotosynthesis(w, h, fs, textColor, mutedColor)
        }
    }
}

private fun DrawScope.drawPhotosynthesis(w: Float, h: Float, fs: Float, text: Color, muted: Color) {
    // Sun
    drawCircle(Color(0xFFF5B727), radius = h * 0.10f, center = Offset(w * 0.14f, h * 0.18f))
    label("Sunlight", w * 0.14f, h * 0.35f, text, fs * 0.9f, bold = true, center = true)

    // Leaf
    val leaf = Path().apply {
        moveTo(w * 0.50f, h * 0.22f)
        cubicTo(w * 0.26f, h * 0.34f, w * 0.28f, h * 0.72f, w * 0.50f, h * 0.80f)
        cubicTo(w * 0.72f, h * 0.72f, w * 0.74f, h * 0.34f, w * 0.50f, h * 0.22f)
        close()
    }
    drawPath(leaf, Color(0xFF28B463))
    drawLine(Color(0xFF145A32), Offset(w * 0.50f, h * 0.24f), Offset(w * 0.50f, h * 0.88f), 5f)
    // Chloroplast dot cluster
    drawCircle(Color(0xFF0E6235), radius = 9f, center = Offset(w * 0.43f, h * 0.52f))
    drawCircle(Color(0xFF0E6235), radius = 9f, center = Offset(w * 0.57f, h * 0.56f))
    label("Chlorophyll", w * 0.50f, h * 0.48f, Color.White, fs * 0.82f, bold = true, center = true)

    // Arrows
    drawLine(Color(0xFFF5B727), Offset(w * 0.22f, h * 0.22f), Offset(w * 0.38f, h * 0.38f), 5f, StrokeCap.Round)
    callout("CO₂ In", Offset(w * 0.34f, h * 0.62f), Offset(w * 0.06f, h * 0.62f), Color(0xFF2578C2), text, sizePx = fs * 0.9f)
    callout("O₂ Out", Offset(w * 0.66f, h * 0.38f), Offset(w * 0.76f, h * 0.28f), Color(0xFF16A36A), text, sizePx = fs * 0.9f)
    callout("Glucose", Offset(w * 0.64f, h * 0.60f), Offset(w * 0.76f, h * 0.62f), Color(0xFFE59A1A), text, sizePx = fs * 0.9f)
    label("H₂O from roots ↑", w * 0.50f, h * 0.96f, muted, fs * 0.85f, bold = true, center = true)
}

private fun DrawScope.drawAmoeba(w: Float, h: Float, fs: Float, text: Color, muted: Color) {
    val centers = listOf(w * 0.16f, w * 0.50f, w * 0.84f)
    val titles = listOf("1. Pseudopodia", "2. Food Vacuole", "3. Digestion")
    for (i in 0..2) {
        val cx = centers[i]
        val cy = h * 0.52f
        val r = h * 0.20f
        drawCircle(Color(0xFF81D4FA).copy(alpha = 0.45f), radius = r, center = Offset(cx, cy))
        drawCircle(Color(0xFF0277BD), radius = r, center = Offset(cx, cy), style = Stroke(3.5f))
        drawCircle(Color(0xFF4A148C), radius = r * 0.24f, center = Offset(cx - r * 0.2f, cy - r * 0.1f))
        if (i == 0) {
            drawCircle(Color(0xFFE59A1A), radius = r * 0.18f, center = Offset(cx + r * 1.15f, cy))
        } else if (i == 1) {
            drawCircle(Color.White, radius = r * 0.30f, center = Offset(cx + r * 0.32f, cy + r * 0.1f))
            drawCircle(Color(0xFFE59A1A), radius = r * 0.16f, center = Offset(cx + r * 0.32f, cy + r * 0.1f))
        } else {
            drawCircle(Color(0xFF16A36A).copy(alpha = 0.6f), radius = r * 0.14f, center = Offset(cx + r * 0.32f, cy + r * 0.22f))
            drawCircle(Color(0xFFD94A4A), radius = r * 0.10f, center = Offset(cx + r * 0.95f, cy - r * 0.4f))
        }
        label(titles[i], cx, h * 0.86f, text, fs * 0.86f, bold = true, center = true)
    }
    label("Holozoic Nutrition in Amoeba", w * 0.5f, h * 0.14f, muted, fs * 0.9f, bold = true, center = true)
}

private fun DrawScope.drawDigestiveSystem(w: Float, h: Float, fs: Float, text: Color, muted: Color) {
    val cx = w * 0.45f
    // Mouth -> Oesophagus
    drawCircle(Color(0xFFE57373), radius = 14f, center = Offset(cx, h * 0.10f))
    drawLine(Color(0xFFEF9A9A), Offset(cx, h * 0.14f), Offset(cx, h * 0.34f), 14f, StrokeCap.Round)
    // Stomach (J-shape)
    drawOval(Color(0xFFEC7063), topLeft = Offset(cx - w * 0.04f, h * 0.32f), size = Size(w * 0.18f, h * 0.20f))
    // Liver
    val liver = Path().apply {
        moveTo(cx - w * 0.20f, h * 0.32f)
        lineTo(cx - w * 0.02f, h * 0.31f)
        lineTo(cx - w * 0.06f, h * 0.47f)
        close()
    }
    drawPath(liver, Color(0xFF9C4A1A))
    // Pancreas
    drawRoundRect(Color(0xFFF5B727), topLeft = Offset(cx - w * 0.02f, h * 0.52f), size = Size(w * 0.15f, h * 0.05f), cornerRadius = CornerRadius(8f, 8f))
    // Large intestine box
    drawRoundRect(Color(0xFF8D6E63), topLeft = Offset(cx - w * 0.16f, h * 0.59f), size = Size(w * 0.32f, h * 0.24f), cornerRadius = CornerRadius(18f, 18f), style = Stroke(12f))
    // Small intestine coils
    drawRoundRect(Color(0xFFF0B27A), topLeft = Offset(cx - w * 0.11f, h * 0.63f), size = Size(w * 0.22f, h * 0.16f), cornerRadius = CornerRadius(14f, 14f))

    callout("Mouth (Amylase)", Offset(cx + 12f, h * 0.10f), Offset(w * 0.64f, h * 0.12f), muted, text, sizePx = fs * 0.85f)
    callout("Liver (Bile)", Offset(cx - w * 0.14f, h * 0.36f), Offset(w * 0.03f, h * 0.32f), Color(0xFF9C4A1A), text, sizePx = fs * 0.85f)
    callout("Stomach (HCl)", Offset(cx + w * 0.12f, h * 0.40f), Offset(w * 0.66f, h * 0.38f), Color(0xFFEC7063), text, sizePx = fs * 0.85f)
    callout("Pancreas", Offset(cx + w * 0.12f, h * 0.54f), Offset(w * 0.66f, h * 0.54f), Color(0xFFE59A1A), text, sizePx = fs * 0.85f)
    callout("Small Intestine", Offset(cx + w * 0.08f, h * 0.72f), Offset(w * 0.66f, h * 0.72f), Color(0xFFD68910), text, sizePx = fs * 0.85f)
    callout("Large Intestine", Offset(cx - w * 0.15f, h * 0.78f), Offset(w * 0.03f, h * 0.84f), Color(0xFF8D6E63), text, sizePx = fs * 0.85f)
}

private fun DrawScope.drawRespiratorySystem(w: Float, h: Float, fs: Float, text: Color, muted: Color) {
    val cx = w * 0.50f
    // Trachea with cartilage rings
    drawRect(Color(0xFF80CBC4), topLeft = Offset(cx - 10f, h * 0.14f), size = Size(20f, h * 0.25f))
    for (i in 0..4) {
        val ry = h * (0.17f + i * 0.045f)
        drawLine(Color(0xFF00695C), Offset(cx - 11f, ry), Offset(cx + 11f, ry), 4f)
    }
    // Bronchi
    drawLine(Color(0xFF00695C), Offset(cx, h * 0.38f), Offset(cx - w * 0.14f, h * 0.52f), 9f, StrokeCap.Round)
    drawLine(Color(0xFF00695C), Offset(cx, h * 0.38f), Offset(cx + w * 0.14f, h * 0.52f), 9f, StrokeCap.Round)
    // Lungs
    drawOval(Color(0xFFF48FB1).copy(alpha = 0.75f), topLeft = Offset(cx - w * 0.28f, h * 0.36f), size = Size(w * 0.22f, h * 0.44f))
    drawOval(Color(0xFFF48FB1).copy(alpha = 0.75f), topLeft = Offset(cx + w * 0.06f, h * 0.36f), size = Size(w * 0.22f, h * 0.44f))
    // Alveoli cluster
    drawCircle(Color(0xFFE91E63), radius = 9f, center = Offset(cx + w * 0.15f, h * 0.58f))
    drawCircle(Color(0xFFE91E63), radius = 9f, center = Offset(cx + w * 0.19f, h * 0.62f))
    // Diaphragm
    val dia = Path().apply {
        moveTo(cx - w * 0.28f, h * 0.85f)
        quadraticTo(cx, h * 0.76f, cx + w * 0.28f, h * 0.85f)
    }
    drawPath(dia, Color(0xFF8D6E63), style = Stroke(8f, cap = StrokeCap.Round))

    callout("Trachea (Rings)", Offset(cx + 10f, h * 0.24f), Offset(w * 0.66f, h * 0.22f), Color(0xFF00695C), text, sizePx = fs * 0.85f)
    callout("Bronchus", Offset(cx - w * 0.11f, h * 0.48f), Offset(w * 0.04f, h * 0.36f), Color(0xFF00695C), text, sizePx = fs * 0.85f)
    callout("Alveoli", Offset(cx + w * 0.19f, h * 0.60f), Offset(w * 0.76f, h * 0.58f), Color(0xFFC2185B), text, sizePx = fs * 0.85f)
    label("Diaphragm", cx, h * 0.94f, muted, fs * 0.9f, bold = true, center = true)
}

private fun DrawScope.drawHeartCirculation(w: Float, h: Float, fs: Float, text: Color, muted: Color) {
    val cx = w * 0.50f
    val cy = h * 0.52f
    val hw = w * 0.34f
    val hh = h * 0.48f

    // Right side (deoxygenated - blue)
    drawRoundRect(Color(0xFF5DADE2), topLeft = Offset(cx - hw / 2f, cy - hh / 2f), size = Size(hw / 2f, hh / 2f), cornerRadius = CornerRadius(14f, 14f))
    drawRoundRect(Color(0xFF2E86C1), topLeft = Offset(cx - hw / 2f, cy), size = Size(hw / 2f, hh / 2f), cornerRadius = CornerRadius(14f, 14f))
    // Left side (oxygenated - red)
    drawRoundRect(Color(0xFFEC7063), topLeft = Offset(cx, cy - hh / 2f), size = Size(hw / 2f, hh / 2f), cornerRadius = CornerRadius(14f, 14f))
    drawRoundRect(Color(0xFFC0392B), topLeft = Offset(cx, cy), size = Size(hw / 2f, hh / 2f), cornerRadius = CornerRadius(14f, 14f))

    // Labels inside chambers
    label("RA", cx - hw * 0.25f, cy - hh * 0.16f, Color.White, fs * 0.9f, bold = true, center = true)
    label("RV", cx - hw * 0.25f, cy + hh * 0.30f, Color.White, fs * 0.9f, bold = true, center = true)
    label("LA", cx + hw * 0.25f, cy - hh * 0.16f, Color.White, fs * 0.9f, bold = true, center = true)
    label("LV", cx + hw * 0.25f, cy + hh * 0.30f, Color.White, fs * 0.9f, bold = true, center = true)

    // Septum divider
    drawLine(Color.White, Offset(cx, cy - hh / 2f), Offset(cx, cy + hh / 2f), 5f)
    // Vessels top/bottom
    label("Lungs (O₂)", cx, h * 0.12f, Color(0xFF16A36A), fs * 0.9f, bold = true, center = true)
    label("Body Organs", cx, h * 0.95f, muted, fs * 0.9f, bold = true, center = true)
    callout("Vena Cava (Deox.)", Offset(cx - hw * 0.5f, cy - hh * 0.2f), Offset(w * 0.02f, h * 0.30f), Color(0xFF2E86C1), text, sizePx = fs * 0.8f)
    callout("Aorta (Oxy.)", Offset(cx + hw * 0.5f, cy + hh * 0.2f), Offset(w * 0.72f, h * 0.68f), Color(0xFFC0392B), text, sizePx = fs * 0.8f)
    callout("Pulm. Vein", Offset(cx + hw * 0.4f, cy - hh * 0.45f), Offset(w * 0.70f, h * 0.24f), Color(0xFFC0392B), text, sizePx = fs * 0.8f)
    callout("Pulm. Artery", Offset(cx - hw * 0.4f, cy - hh * 0.45f), Offset(w * 0.02f, h * 0.70f), Color(0xFF2E86C1), text, sizePx = fs * 0.8f)
}

private fun DrawScope.drawNephron(w: Float, h: Float, fs: Float, text: Color, muted: Color) {
    // Bowman's capsule (cup)
    drawArc(Color(0xFF16A36A), startAngle = 60f, sweepAngle = 240f, useCenter = false, topLeft = Offset(w * 0.10f, h * 0.24f), size = Size(w * 0.18f, h * 0.32f), style = Stroke(8f, cap = StrokeCap.Round))
    // Glomerulus capillary tuft
    drawCircle(Color(0xFFD94A4A).copy(alpha = 0.85f), radius = h * 0.09f, center = Offset(w * 0.20f, h * 0.40f))
    // Coiled tubule + loop
    val tubule = Path().apply {
        moveTo(w * 0.27f, h * 0.40f)
        cubicTo(w * 0.36f, h * 0.15f, w * 0.42f, h * 0.65f, w * 0.50f, h * 0.42f)
        lineTo(w * 0.50f, h * 0.82f)
        cubicTo(w * 0.50f, h * 0.90f, w * 0.62f, h * 0.90f, w * 0.62f, h * 0.82f)
        lineTo(w * 0.62f, h * 0.36f)
        lineTo(w * 0.78f, h * 0.36f)
    }
    drawPath(tubule, Color(0xFFE59A1A), style = Stroke(9f, cap = StrokeCap.Round))
    // Collecting duct
    drawLine(Color(0xFF2578C2), Offset(w * 0.80f, h * 0.16f), Offset(w * 0.80f, h * 0.88f), 14f, StrokeCap.Round)

    callout("Glomerulus", Offset(w * 0.20f, h * 0.32f), Offset(w * 0.04f, h * 0.16f), Color(0xFFD94A4A), text, sizePx = fs * 0.85f)
    callout("Bowman's", Offset(w * 0.12f, h * 0.50f), Offset(w * 0.03f, h * 0.74f), Color(0xFF16A36A), text, sizePx = fs * 0.85f)
    callout("Tubule (Reabs.)", Offset(w * 0.42f, h * 0.46f), Offset(w * 0.30f, h * 0.16f), Color(0xFFE59A1A), text, sizePx = fs * 0.82f)
    label("Collecting", w * 0.80f, h * 0.96f, muted, fs * 0.8f, bold = true, center = true)
    label("Duct", w * 0.89f, h * 0.48f, Color(0xFF2578C2), fs * 0.82f, bold = true)
}

private fun DrawScope.drawNeuron(w: Float, h: Float, fs: Float, text: Color, muted: Color) {
    val cy = h * 0.48f
    // Dendrites
    for (angle in listOf(-0.6f, -0.3f, 0f, 0.3f, 0.6f)) {
        drawLine(Color(0xFF16A36A), Offset(w * 0.20f, cy), Offset(w * 0.08f, cy + angle * h * 0.45f), 5f, StrokeCap.Round)
    }
    // Cell body
    drawCircle(Color(0xFF16A36A).copy(alpha = 0.25f), radius = h * 0.16f, center = Offset(w * 0.22f, cy))
    drawCircle(Color(0xFF16A36A), radius = h * 0.16f, center = Offset(w * 0.22f, cy), style = Stroke(4.5f))
    // Nucleus
    drawCircle(Color(0xFF0F7A4F), radius = h * 0.06f, center = Offset(w * 0.22f, cy))
    // Axon
    drawLine(Color(0xFF16A36A), Offset(w * 0.30f, cy), Offset(w * 0.78f, cy), 8f, StrokeCap.Round)
    // Myelin sheaths
    for (mx in listOf(0.36f, 0.50f, 0.64f)) {
        drawRoundRect(Color(0xFFF5B727), topLeft = Offset(w * mx, cy - 12f), size = Size(w * 0.10f, 24f), cornerRadius = CornerRadius(10f, 10f))
    }
    // Nerve endings
    for (dy in listOf(-0.14f, 0f, 0.14f)) {
        drawLine(Color(0xFF16A36A), Offset(w * 0.78f, cy), Offset(w * 0.90f, cy + dy * h), 5f, StrokeCap.Round)
    }

    label("Dendrites", w * 0.09f, h * 0.84f, text, fs * 0.85f, bold = true, center = true)
    label("Cell Body", w * 0.25f, h * 0.22f, text, fs * 0.85f, bold = true, center = true)
    label("Axon", w * 0.54f, h * 0.28f, text, fs * 0.85f, bold = true, center = true)
    label("Nerve Ending", w * 0.84f, h * 0.84f, text, fs * 0.85f, bold = true, center = true)
    label("Impulse Direction →", w * 0.52f, h * 0.92f, muted, fs * 0.85f, bold = true, center = true)
}

private fun DrawScope.drawReflexArc(w: Float, h: Float, fs: Float, text: Color, muted: Color) {
    val boxes = listOf(
        Triple("Receptor", Color(0xFFE59A1A), Offset(w * 0.14f, h * 0.30f)),
        Triple("Sensory", Color(0xFF2578C2), Offset(w * 0.39f, h * 0.30f)),
        Triple("Spinal Cord", Color(0xFF7B4EC4), Offset(w * 0.74f, h * 0.50f)),
        Triple("Motor", Color(0xFFD94A4A), Offset(w * 0.39f, h * 0.72f)),
        Triple("Effector", Color(0xFF16A36A), Offset(w * 0.14f, h * 0.72f))
    )
    // Connections
    drawLine(Color(0xFF2578C2), Offset(w * 0.24f, h * 0.30f), Offset(w * 0.60f, h * 0.44f), 6f)
    drawLine(Color(0xFFD94A4A), Offset(w * 0.60f, h * 0.56f), Offset(w * 0.24f, h * 0.72f), 6f)

    for ((name, col, pos) in boxes) {
        val bw = if (name == "Spinal Cord") w * 0.28f else w * 0.23f
        val bh = h * 0.18f
        drawRoundRect(col.copy(alpha = 0.18f), topLeft = Offset(pos.x - bw / 2f, pos.y - bh / 2f), size = Size(bw, bh), cornerRadius = CornerRadius(14f, 14f))
        drawRoundRect(col, topLeft = Offset(pos.x - bw / 2f, pos.y - bh / 2f), size = Size(bw, bh), cornerRadius = CornerRadius(14f, 14f), style = Stroke(3.5f))
        label(name, pos.x, pos.y + 8f, text, fs * 0.85f, bold = true, center = true)
    }
    label("Fast Protective Pathway (Bypasses Conscious Thinking)", w * 0.5f, h * 0.12f, muted, fs * 0.82f, bold = true, center = true)
}

private fun DrawScope.drawHumanBrain(w: Float, h: Float, fs: Float, text: Color, muted: Color) {
    // Forebrain (Cerebrum)
    drawOval(Color(0xFF16A36A).copy(alpha = 0.30f), topLeft = Offset(w * 0.24f, h * 0.16f), size = Size(w * 0.48f, h * 0.44f))
    drawOval(Color(0xFF16A36A), topLeft = Offset(w * 0.24f, h * 0.16f), size = Size(w * 0.48f, h * 0.44f), style = Stroke(4.5f))
    // Midbrain center
    drawCircle(Color(0xFFF5B727), radius = h * 0.08f, center = Offset(w * 0.48f, h * 0.50f))
    // Cerebellum
    drawOval(Color(0xFF2578C2).copy(alpha = 0.35f), topLeft = Offset(w * 0.52f, h * 0.56f), size = Size(w * 0.20f, h * 0.18f))
    drawOval(Color(0xFF2578C2), topLeft = Offset(w * 0.52f, h * 0.56f), size = Size(w * 0.20f, h * 0.18f), style = Stroke(4f))
    // Medulla / stem
    drawRoundRect(Color(0xFF7B4EC4), topLeft = Offset(w * 0.44f, h * 0.58f), size = Size(w * 0.08f, h * 0.28f), cornerRadius = CornerRadius(10f, 10f))

    label("Cerebrum", w * 0.46f, h * 0.34f, text, fs * 0.9f, bold = true, center = true)
    callout("Forebrain", Offset(w * 0.30f, h * 0.28f), Offset(w * 0.04f, h * 0.24f), Color(0xFF16A36A), text, sizePx = fs * 0.85f)
    callout("Midbrain", Offset(w * 0.44f, h * 0.50f), Offset(w * 0.04f, h * 0.52f), Color(0xFFE59A1A), text, sizePx = fs * 0.85f)
    callout("Cerebellum", Offset(w * 0.68f, h * 0.65f), Offset(w * 0.74f, h * 0.68f), Color(0xFF2578C2), text, sizePx = fs * 0.85f)
    callout("Medulla", Offset(w * 0.46f, h * 0.78f), Offset(w * 0.04f, h * 0.82f), Color(0xFF7B4EC4), text, sizePx = fs * 0.85f)
    label("Balance & Posture", w * 0.84f, h * 0.76f, muted, fs * 0.72f, center = true)
}

private fun DrawScope.drawFlowerStructure(w: Float, h: Float, fs: Float, text: Color, muted: Color) {
    val cx = w * 0.50f
    // Petals
    drawOval(Color(0xFFF48FB1).copy(alpha = 0.7f), topLeft = Offset(cx - w * 0.22f, h * 0.24f), size = Size(w * 0.18f, h * 0.44f))
    drawOval(Color(0xFFF48FB1).copy(alpha = 0.7f), topLeft = Offset(cx + w * 0.04f, h * 0.24f), size = Size(w * 0.18f, h * 0.44f))
    // Stamens (male)
    drawLine(Color(0xFF2578C2), Offset(cx - w * 0.08f, h * 0.66f), Offset(cx - w * 0.11f, h * 0.34f), 4f)
    drawOval(Color(0xFFF5B727), topLeft = Offset(cx - w * 0.135f, h * 0.30f), size = Size(w * 0.05f, h * 0.07f))
    drawLine(Color(0xFF2578C2), Offset(cx + w * 0.08f, h * 0.66f), Offset(cx + w * 0.11f, h * 0.34f), 4f)
    drawOval(Color(0xFFF5B727), topLeft = Offset(cx + w * 0.085f, h * 0.30f), size = Size(w * 0.05f, h * 0.07f))
    // Pistil (female)
    drawLine(Color(0xFF16A36A), Offset(cx, h * 0.62f), Offset(cx, h * 0.24f), 10f, StrokeCap.Round)
    drawOval(Color(0xFF0F7A4F), topLeft = Offset(cx - 16f, h * 0.18f), size = Size(32f, 18f))
    drawOval(Color(0xFF16A36A), topLeft = Offset(cx - w * 0.06f, h * 0.56f), size = Size(w * 0.12f, h * 0.22f))
    // Ovule
    drawCircle(Color.White, radius = 10f, center = Offset(cx, h * 0.67f))
    // Sepals
    drawLine(Color(0xFF145A32), Offset(cx, h * 0.80f), Offset(cx - w * 0.14f, h * 0.72f), 8f, StrokeCap.Round)
    drawLine(Color(0xFF145A32), Offset(cx, h * 0.80f), Offset(cx + w * 0.14f, h * 0.72f), 8f, StrokeCap.Round)

    callout("Stigma", Offset(cx + 14f, h * 0.21f), Offset(w * 0.68f, h * 0.18f), Color(0xFF0F7A4F), text, sizePx = fs * 0.85f)
    callout("Anther", Offset(cx - w * 0.12f, h * 0.33f), Offset(w * 0.04f, h * 0.28f), Color(0xFFE59A1A), text, sizePx = fs * 0.85f)
    callout("Petal", Offset(cx + w * 0.18f, h * 0.44f), Offset(w * 0.78f, h * 0.44f), Color(0xFFC2185B), text, sizePx = fs * 0.85f)
    callout("Ovary/Ovule", Offset(cx + w * 0.06f, h * 0.67f), Offset(w * 0.70f, h * 0.70f), Color(0xFF16A36A), text, sizePx = fs * 0.85f)
    callout("Sepal", Offset(cx - w * 0.10f, h * 0.74f), Offset(w * 0.05f, h * 0.80f), Color(0xFF145A32), text, sizePx = fs * 0.85f)
    label("Bisexual Flower (L.S.)", cx, h * 0.95f, muted, fs * 0.82f, bold = true, center = true)
}

private fun DrawScope.drawMaleReproductive(w: Float, h: Float, fs: Float, text: Color, muted: Color) {
    val cx = w * 0.48f
    // Bladder
    drawOval(Color(0xFFF5B727).copy(alpha = 0.55f), topLeft = Offset(cx - w * 0.10f, h * 0.20f), size = Size(w * 0.20f, h * 0.20f))
    // Prostate
    drawRoundRect(Color(0xFF7B4EC4).copy(alpha = 0.6f), topLeft = Offset(cx - w * 0.06f, h * 0.41f), size = Size(w * 0.12f, h * 0.08f), cornerRadius = CornerRadius(10f, 10f))
    // Urethra
    drawLine(Color(0xFF2578C2), Offset(cx, h * 0.40f), Offset(cx, h * 0.78f), 8f, StrokeCap.Round)
    // Vas deferens loop
    drawLine(Color(0xFF16A36A), Offset(cx - w * 0.12f, h * 0.76f), Offset(cx - w * 0.16f, h * 0.34f), 6f)
    drawLine(Color(0xFF16A36A), Offset(cx - w * 0.16f, h * 0.34f), Offset(cx - w * 0.05f, h * 0.44f), 6f)
    // Testes in scrotum
    drawCircle(Color(0xFF16A36A), radius = 16f, center = Offset(cx - w * 0.12f, h * 0.80f))
    drawCircle(Color(0xFF16A36A), radius = 16f, center = Offset(cx + w * 0.12f, h * 0.80f))

    callout("Bladder", Offset(cx + w * 0.08f, h * 0.28f), Offset(w * 0.68f, h * 0.24f), Color(0xFFE59A1A), text, sizePx = fs * 0.82f)
    callout("Prostate", Offset(cx + w * 0.06f, h * 0.45f), Offset(w * 0.68f, h * 0.45f), Color(0xFF7B4EC4), text, sizePx = fs * 0.82f)
    callout("Vas Deferens", Offset(cx - w * 0.16f, h * 0.46f), Offset(w * 0.03f, h * 0.40f), Color(0xFF16A36A), text, sizePx = fs * 0.82f)
    callout("Testis (Scrotum)", Offset(cx + w * 0.14f, h * 0.80f), Offset(w * 0.64f, h * 0.82f), Color(0xFF16A36A), text, sizePx = fs * 0.82f)
    label("Human Male Reproductive System", cx, h * 0.12f, muted, fs * 0.82f, bold = true, center = true)
}

private fun DrawScope.drawFemaleReproductive(w: Float, h: Float, fs: Float, text: Color, muted: Color) {
    val cx = w * 0.50f
    // Uterus inverted triangle
    val uterus = Path().apply {
        moveTo(cx - w * 0.14f, h * 0.36f)
        lineTo(cx + w * 0.14f, h * 0.36f)
        lineTo(cx + w * 0.04f, h * 0.64f)
        lineTo(cx - w * 0.04f, h * 0.64f)
        close()
    }
    drawPath(uterus, Color(0xFFEC7063).copy(alpha = 0.72f))
    // Fallopian tubes
    drawLine(Color(0xFFEC7063), Offset(cx - w * 0.12f, h * 0.38f), Offset(cx - w * 0.28f, h * 0.42f), 9f, StrokeCap.Round)
    drawLine(Color(0xFFEC7063), Offset(cx + w * 0.12f, h * 0.38f), Offset(cx + w * 0.28f, h * 0.42f), 9f, StrokeCap.Round)
    // Ovaries
    drawOval(Color(0xFFF5B727), topLeft = Offset(cx - w * 0.32f, h * 0.46f), size = Size(w * 0.09f, h * 0.10f))
    drawOval(Color(0xFFF5B727), topLeft = Offset(cx + w * 0.23f, h * 0.46f), size = Size(w * 0.09f, h * 0.10f))
    // Vagina
    drawRect(Color(0xFFD98880), topLeft = Offset(cx - w * 0.04f, h * 0.64f), size = Size(w * 0.08f, h * 0.22f))

    callout("Oviduct (Fertilisation)", Offset(cx + w * 0.22f, h * 0.39f), Offset(w * 0.64f, h * 0.24f), Color(0xFFC0392B), text, sizePx = fs * 0.8f)
    callout("Uterus", Offset(cx - w * 0.08f, h * 0.48f), Offset(w * 0.04f, h * 0.28f), Color(0xFFEC7063), text, sizePx = fs * 0.82f)
    callout("Ovary", Offset(cx + w * 0.28f, h * 0.52f), Offset(w * 0.74f, h * 0.68f), Color(0xFFE59A1A), text, sizePx = fs * 0.82f)
    callout("Cervix / Vagina", Offset(cx - w * 0.04f, h * 0.76f), Offset(w * 0.04f, h * 0.82f), Color(0xFFD98880), text, sizePx = fs * 0.8f)
    label("Human Female Reproductive System", cx, h * 0.12f, muted, fs * 0.82f, bold = true, center = true)
}

private fun DrawScope.drawMonohybridCross(w: Float, h: Float, fs: Float, text: Color, primary: Color) {
    label("Punnett Square: Tt × Tt", w * 0.5f, h * 0.12f, text, fs * 0.95f, bold = true, center = true)
    val left = w * 0.26f
    val top = h * 0.24f
    val cellW = w * 0.24f
    val cellH = h * 0.25f

    label("T", left + cellW * 0.5f, top - 10f, primary, fs * 1.0f, bold = true, center = true)
    label("t", left + cellW * 1.5f, top - 10f, primary, fs * 1.0f, bold = true, center = true)
    label("T", left - 24f, top + cellH * 0.58f, primary, fs * 1.0f, bold = true, center = true)
    label("t", left - 24f, top + cellH * 1.58f, primary, fs * 1.0f, bold = true, center = true)

    val cells = listOf(
        Triple(0, 0, "TT (Tall)"),
        Triple(1, 0, "Tt (Tall)"),
        Triple(0, 1, "Tt (Tall)"),
        Triple(1, 1, "tt (Dwarf)")
    )
    for ((col, row, txt) in cells) {
        val bg = if (txt.startsWith("tt")) Color(0xFFFFF1D6) else Color(0xFFD9F5E8)
        drawRoundRect(bg, topLeft = Offset(left + col * cellW + 4f, top + row * cellH + 4f), size = Size(cellW - 8f, cellH - 8f), cornerRadius = CornerRadius(12f, 12f))
        label(txt, left + (col + 0.5f) * cellW, top + (row + 0.58f) * cellH, Color(0xFF18221D), fs * 0.85f, bold = true, center = true)
    }
    label("Phenotypic: 3 Tall : 1 Dwarf  |  Genotypic: 1 TT : 2 Tt : 1 tt", w * 0.5f, h * 0.90f, text, fs * 0.78f, bold = true, center = true)
}

private fun DrawScope.drawSexDetermination(w: Float, h: Float, fs: Float, text: Color, primary: Color) {
    // Mother XX
    drawRoundRect(Color(0xFFFCE4EC), topLeft = Offset(w * 0.14f, h * 0.16f), size = Size(w * 0.24f, h * 0.18f), cornerRadius = CornerRadius(12f, 12f))
    label("Mother (XX)", w * 0.26f, h * 0.27f, Color(0xFFAD1457), fs * 0.85f, bold = true, center = true)
    // Father XY
    drawRoundRect(Color(0xFFE3F2FD), topLeft = Offset(w * 0.62f, h * 0.16f), size = Size(w * 0.24f, h * 0.18f), cornerRadius = CornerRadius(12f, 12f))
    label("Father (XY)", w * 0.74f, h * 0.27f, Color(0xFF1565C0), fs * 0.85f, bold = true, center = true)

    // Gametes
    label("Egg: X", w * 0.26f, h * 0.52f, text, fs * 0.88f, bold = true, center = true)
    label("Sperm: X (50%)", w * 0.62f, h * 0.52f, Color(0xFF1565C0), fs * 0.8f, bold = true, center = true)
    label("Sperm: Y (50%)", w * 0.84f, h * 0.52f, primary, fs * 0.8f, bold = true, center = true)

    // Arrows
    drawLine(Color(0xFFAD1457), Offset(w * 0.26f, h * 0.56f), Offset(w * 0.30f, h * 0.72f), 4f)
    drawLine(Color(0xFF1565C0), Offset(w * 0.60f, h * 0.56f), Offset(w * 0.34f, h * 0.72f), 4f)
    drawLine(Color(0xFFAD1457), Offset(w * 0.28f, h * 0.56f), Offset(w * 0.68f, h * 0.72f), 4f)
    drawLine(primary, Offset(w * 0.82f, h * 0.56f), Offset(w * 0.72f, h * 0.72f), 4f)

    // Offspring
    drawRoundRect(Color(0xFFF8BBD0), topLeft = Offset(w * 0.14f, h * 0.72f), size = Size(w * 0.30f, h * 0.18f), cornerRadius = CornerRadius(12f, 12f))
    label("Girl (XX) · 50%", w * 0.29f, h * 0.83f, Color(0xFF880E4F), fs * 0.86f, bold = true, center = true)

    drawRoundRect(Color(0xFFBBDEFB), topLeft = Offset(w * 0.56f, h * 0.72f), size = Size(w * 0.30f, h * 0.18f), cornerRadius = CornerRadius(12f, 12f))
    label("Boy (XY) · 50%", w * 0.71f, h * 0.83f, Color(0xFF0D47A1), fs * 0.86f, bold = true, center = true)
}

private fun DrawScope.drawFoodChainPyramid(w: Float, h: Float, fs: Float, text: Color) {
    val levels = listOf(
        Triple("Top Carnivore · 10 J", 0.24f, Color(0xFFD94A4A)),
        Triple("Secondary Consumer · 100 J", 0.44f, Color(0xFFE59A1A)),
        Triple("Primary Consumer · 1,000 J", 0.64f, Color(0xFF2578C2)),
        Triple("Producers (Plants) · 10,000 J", 0.84f, Color(0xFF16A36A))
    )
    label("Energy Pyramid (10% Law)", w * 0.5f, h * 0.12f, text, fs * 0.92f, bold = true, center = true)
    val bandH = h * 0.17f
    levels.forEachIndexed { idx, (lbl, widthFrac, col) ->
        val top = h * 0.19f + idx * (bandH + 6f)
        val bw = w * widthFrac
        drawRoundRect(
            color = col,
            topLeft = Offset((w - bw) / 2f, top),
            size = Size(bw, bandH),
            cornerRadius = CornerRadius(10f, 10f)
        )
        label(lbl, w * 0.5f, top + bandH * 0.62f, Color.White, fs * 0.76f, bold = true, center = true)
    }
    label("Only 10% energy transfers upward · Unidirectional Flow ↑", w * 0.5f, h * 0.97f, text, fs * 0.72f, center = true)
}

private fun DrawScope.drawOzoneLayer(w: Float, h: Float, fs: Float, text: Color) {
    // Sun top
    drawCircle(Color(0xFFF5B727), radius = h * 0.08f, center = Offset(w * 0.5f, h * 0.12f))
    // Stratospheric ozone shield
    drawRoundRect(Color(0xFF2578C2).copy(alpha = 0.28f), topLeft = Offset(w * 0.06f, h * 0.38f), size = Size(w * 0.88f, h * 0.16f), cornerRadius = CornerRadius(14f, 14f))
    label("Ozone Layer (O₃) — Absorbs UV Rays", w * 0.5f, h * 0.48f, Color(0xFF0E3E69), fs * 0.86f, bold = true, center = true)
    // UV rays blocked
    drawLine(Color(0xFFE59A1A), Offset(w * 0.40f, h * 0.20f), Offset(w * 0.34f, h * 0.38f), 5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)))
    drawLine(Color(0xFFE59A1A), Offset(w * 0.60f, h * 0.20f), Offset(w * 0.66f, h * 0.38f), 5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)))
    // Earth surface
    drawRoundRect(Color(0xFF16A36A), topLeft = Offset(w * 0.10f, h * 0.78f), size = Size(w * 0.80f, h * 0.16f), cornerRadius = CornerRadius(16f, 16f))
    label("Earth (Protected Life)", w * 0.5f, h * 0.88f, Color.White, fs * 0.86f, bold = true, center = true)
    // CFCs rising
    label("CFCs ↑ deplete O₃", w * 0.5f, h * 0.69f, Color(0xFFD94A4A), fs * 0.86f, bold = true, center = true)
    label("O₂ + UV → O + O   |   O + O₂ → O₃", w * 0.5f, h * 0.32f, text, fs * 0.75f, bold = true, center = true)
}
