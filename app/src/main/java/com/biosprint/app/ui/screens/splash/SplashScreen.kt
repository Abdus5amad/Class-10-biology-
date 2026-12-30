package com.biosprint.app.ui.screens.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.biosprint.app.ui.components.BioSprintLogo
import com.biosprint.app.ui.theme.subjectAccentColor
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onFinished: () -> Unit
) {
    val scale = remember { Animatable(0.76f) }
    val alpha = remember { Animatable(0f) }
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    LaunchedEffect(Unit) {
        scale.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing)
        )
        alpha.animateTo(1f, animationSpec = tween(durationMillis = 420))
        delay(850)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF13291F), Color(0xFF0A120E), Color(0xFF050806)),
                    radius = 950f
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 28.dp)
        ) {
            BioSprintLogo(
                size = 116.dp,
                inverted = true,
                modifier = Modifier.scale(scale.value)
            )
            Spacer(Modifier.height(24.dp))
            Text(
                text = "SciSprint",
                style = MaterialTheme.typography.displaySmall.copy(
                    fontSize = 38.sp,
                    letterSpacing = (-0.5).sp
                ),
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                modifier = Modifier.alpha(alpha.value)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Learn Smart. Practice Better. Score Higher.",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF86EFAC),
                textAlign = TextAlign.Center,
                modifier = Modifier.alpha(alpha.value)
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Class 10 Science Learning App",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF9CA3AF),
                textAlign = TextAlign.Center,
                modifier = Modifier.alpha(alpha.value)
            )
        }

        // Bottom tri-subject pill strip
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = navBarBottom + 36.dp)
                .alpha(alpha.value)
                .clip(RoundedCornerShape(999.dp))
                .background(Color(0xFF121D18))
                .border(BorderStroke(1.dp, Color(0xFF22C55E).copy(alpha = 0.28f)), RoundedCornerShape(999.dp))
                .padding(horizontal = 18.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Biology", style = MaterialTheme.typography.labelMedium, color = subjectAccentColor("BIOLOGY", isDark = true), fontWeight = FontWeight.SemiBold)
            Text("·", color = Color(0xFF4B5563))
            Text("Chemistry", style = MaterialTheme.typography.labelMedium, color = subjectAccentColor("CHEMISTRY", isDark = true), fontWeight = FontWeight.SemiBold)
            Text("·", color = Color(0xFF4B5563))
            Text("Physics", style = MaterialTheme.typography.labelMedium, color = subjectAccentColor("PHYSICS", isDark = true), fontWeight = FontWeight.SemiBold)
        }
    }
}
