package com.biosprint.app.ui.theme

import android.app.Activity
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

val LocalBioSprintColors = staticCompositionLocalOf { DarkBioSprintTokens }

object BioSprintTokens {
    val colors: BioSprintColorTokens
        @Composable
        @ReadOnlyComposable
        get() = LocalBioSprintColors.current
}

private fun buildLightScheme(t: BioSprintColorTokens) = lightColorScheme(
    primary = t.accent,
    onPrimary = Color.White,
    primaryContainer = t.accentTint,
    onPrimaryContainer = t.accentLink,
    secondary = t.chapterSky,
    onSecondary = Color.White,
    secondaryContainer = t.chapterSkyBg,
    onSecondaryContainer = t.chapterSky,
    tertiary = t.chapterAmber,
    onTertiary = Color.White,
    tertiaryContainer = t.chapterAmberBg,
    onTertiaryContainer = t.chapterAmber,
    background = t.canvas,
    onBackground = t.textPrimary,
    surface = t.card,
    onSurface = t.textPrimary,
    surfaceVariant = t.elevated,
    onSurfaceVariant = t.textSecondary,
    surfaceContainerLowest = t.canvas,
    surfaceContainerLow = t.card,
    surfaceContainer = t.card,
    surfaceContainerHigh = t.elevated,
    outline = t.border,
    outlineVariant = t.divider,
    error = t.error,
    onError = Color.White,
    errorContainer = t.errorBg,
    onErrorContainer = t.error
)

private fun buildDarkScheme(t: BioSprintColorTokens) = darkColorScheme(
    primary = t.accent,
    onPrimary = Color(0xFF000000),
    primaryContainer = t.accentTint,
    onPrimaryContainer = t.accent,
    secondary = t.chapterSky,
    onSecondary = Color(0xFF08203E),
    secondaryContainer = t.chapterSkyBg,
    onSecondaryContainer = t.chapterSky,
    tertiary = t.chapterAmber,
    onTertiary = Color(0xFF332000),
    tertiaryContainer = t.chapterAmberBg,
    onTertiaryContainer = t.chapterAmber,
    background = t.canvas,
    onBackground = t.textPrimary,
    surface = t.card,
    onSurface = t.textPrimary,
    surfaceVariant = t.elevated,
    onSurfaceVariant = t.textSecondary,
    surfaceContainerLowest = t.canvas,
    surfaceContainerLow = t.card,
    surfaceContainer = t.card,
    surfaceContainerHigh = t.elevated,
    outline = t.border,
    outlineVariant = t.divider,
    error = t.error,
    onError = Color(0xFF3D0C0C),
    errorContainer = t.errorBg,
    onErrorContainer = t.error
)

val BioSprintShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun BioSprintTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val target = if (darkTheme) DarkBioSprintTokens else LightBioSprintTokens
    val animSpec = tween<Color>(durationMillis = 200)

    val animatedTokens = target.copy(
        canvas = animateColorAsState(target.canvas, animSpec, label = "canvas").value,
        card = animateColorAsState(target.card, animSpec, label = "card").value,
        elevated = animateColorAsState(target.elevated, animSpec, label = "elevated").value,
        track = animateColorAsState(target.track, animSpec, label = "track").value,
        border = animateColorAsState(target.border, animSpec, label = "border").value,
        divider = animateColorAsState(target.divider, animSpec, label = "divider").value,
        textPrimary = animateColorAsState(target.textPrimary, animSpec, label = "textPrimary").value,
        textSecondary = animateColorAsState(target.textSecondary, animSpec, label = "textSecondary").value,
        textTertiary = animateColorAsState(target.textTertiary, animSpec, label = "textTertiary").value,
        accent = animateColorAsState(target.accent, animSpec, label = "accent").value,
        accentLink = animateColorAsState(target.accentLink, animSpec, label = "accentLink").value,
        navBar = animateColorAsState(target.navBar, animSpec, label = "navBar").value,
        navBorder = animateColorAsState(target.navBorder, animSpec, label = "navBorder").value
    )

    val colorScheme = if (darkTheme) buildDarkScheme(animatedTokens) else buildLightScheme(animatedTokens)
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !darkTheme
            insetsController.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    CompositionLocalProvider(LocalBioSprintColors provides animatedTokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = BioSprintTypography,
            shapes = BioSprintShapes,
            content = content
        )
    }
}
