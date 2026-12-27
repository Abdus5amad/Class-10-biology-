package com.biosprint.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val LightColors = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = PureWhite,
    primaryContainer = EmeraldContainerLight,
    onPrimaryContainer = EmeraldDark,
    secondary = SkyInfo,
    onSecondary = PureWhite,
    secondaryContainer = SkyContainerLight,
    onSecondaryContainer = Color(0xFF0E3E69),
    tertiary = AmberAccent,
    onTertiary = PureWhite,
    tertiaryContainer = AmberContainerLight,
    onTertiaryContainer = Color(0xFF6B4504),
    background = SoftIvory,
    onBackground = DarkCharcoal,
    surface = PureWhite,
    onSurface = DarkCharcoal,
    surfaceVariant = SoftMintSurface,
    onSurfaceVariant = MutedCharcoal,
    surfaceContainerLowest = PureWhite,
    surfaceContainerLow = Color(0xFFF4F8F4),
    surfaceContainer = SoftMintSurface,
    surfaceContainerHigh = SurfaceVariantLight,
    outline = OutlineLight,
    error = CoralError,
    onError = PureWhite,
    errorContainer = CoralContainerLight,
    onErrorContainer = Color(0xFF6E1414)
)

private val DarkColors = darkColorScheme(
    primary = EmeraldLight,
    onPrimary = Color(0xFF052E1C),
    primaryContainer = EmeraldContainerDark,
    onPrimaryContainer = Color(0xFFA7F0CE),
    secondary = Color(0xFF7CB8EE),
    onSecondary = Color(0xFF0A2A47),
    secondaryContainer = SkyContainerDark,
    onSecondaryContainer = Color(0xFFC7E2FA),
    tertiary = Color(0xFFF6C05E),
    onTertiary = Color(0xFF3E2803),
    tertiaryContainer = AmberContainerDark,
    onTertiaryContainer = Color(0xFFFDE3AE),
    background = DarkBackground,
    onBackground = LightText,
    surface = DarkSurface,
    onSurface = LightText,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = MutedLightText,
    surfaceContainerLowest = DarkBackground,
    surfaceContainerLow = Color(0xFF121A16),
    surfaceContainer = DarkSurface,
    surfaceContainerHigh = DarkSurfaceVariant,
    outline = DarkOutline,
    error = Color(0xFFF08080),
    onError = Color(0xFF420D0D),
    errorContainer = CoralContainerDark,
    onErrorContainer = Color(0xFFFAD1D1)
)

val BioSprintShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun BioSprintTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !darkTheme
            insetsController.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = BioSprintTypography,
        shapes = BioSprintShapes,
        content = content
    )
}
