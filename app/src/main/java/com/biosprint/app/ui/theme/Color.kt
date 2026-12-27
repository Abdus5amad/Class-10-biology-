package com.biosprint.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// --- Premium Dark Charcoal Mode Tokens ---
val AmoledCanvas = Color(0xFF0F1115)
val AmoledCard = Color(0xFF171A21)
val AmoledElevated = Color(0xFF21252E)
val AmoledTrack = Color(0xFF282D38)
val AmoledBorder = Color(0xFF2B303C)
val AmoledDivider = Color(0xFF232833)
val AmoledTextPrimary = Color(0xFFF4F6FA)
val AmoledTextSecondary = Color(0xFF9AA3B2)
val AmoledTextTertiary = Color(0xFF6F7888)
val AmoledEmerald = Color(0xFF22C55E)
val AmoledEmeraldTint = Color(0x1F22C55E) // rgba(34, 197, 94, 0.12)
val AmoledNavBar = Color(0xFF12151B)      // solid opaque dark charcoal bottom bar
val AmoledHeroStart = Color(0xFF16A34A)
val AmoledHeroEnd = Color(0xFF0F5132)
val AmoledMockStart = Color(0xFF1E3A5F)
val AmoledMockEnd = Color(0xFF141414)
val AmoledMockBorder = Color(0x4D3B82F6)  // rgba(59, 130, 246, 0.30)

// --- Warm Light Reading Mode Tokens ---
val WarmCanvas = Color(0xFFF7F7F4)
val WarmCard = Color(0xFFFFFFFF)
val WarmElevated = Color(0xFFEFEFEA)
val WarmTrack = Color(0xFFEFEFEA)
val WarmBorder = Color(0xFFE5E5DF)
val WarmDivider = Color(0xFFECECE7)
val WarmTextPrimary = Color(0xFF18181B)
val WarmTextSecondary = Color(0xFF52525B)
val WarmTextTertiary = Color(0xFF71717A)
val WarmEmerald = Color(0xFF16A34A)
val WarmEmeraldLink = Color(0xFF15803D)   // WCAG AA contrast for small text links
val WarmEmeraldTint = Color(0x1A16A34A)   // rgba(22, 163, 74, 0.10)
val WarmNavBar = Color(0xFFFFFFFF)        // solid opaque bottom bar (prevents text bleed)
val WarmHeroStart = Color(0xFF16A34A)
val WarmHeroEnd = Color(0xFF15803D)
val WarmMockStart = Color(0xFF2563EB)
val WarmMockEnd = Color(0xFF1D4ED8)
val WarmMockBorder = Color(0x00000000)

// --- Brand / Chapter Accents (shared across legacy screens & diagrams) ---
val EmeraldPrimary = Color(0xFF16A34A)
val EmeraldDark = Color(0xFF15803D)
val EmeraldLight = Color(0xFF22C55E)
val AmberAccent = Color(0xFFD97706)
val AmberSoft = Color(0xFFF59E0B)
val CoralError = Color(0xFFEF4444)
val SkyInfo = Color(0xFF3B82F6)
val SkyDeep = Color(0xFF2563EB)
val VioletAccent = Color(0xFF8B5CF6)

@Immutable
data class BioSprintColorTokens(
    val isDark: Boolean,
    val canvas: Color,
    val card: Color,
    val elevated: Color,
    val track: Color,
    val border: Color,
    val divider: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val accent: Color,
    val accentLink: Color,
    val accentTint: Color,
    val heroStart: Color,
    val heroEnd: Color,
    val heroCtaBg: Color,
    val heroCtaText: Color,
    val mockStart: Color,
    val mockEnd: Color,
    val mockBorder: Color,
    val mockCtaBg: Color,
    val mockCtaText: Color,
    val navBar: Color,
    val navBorder: Color,
    val chapterEmerald: Color,
    val chapterEmeraldBg: Color,
    val chapterSky: Color,
    val chapterSkyBg: Color,
    val chapterViolet: Color,
    val chapterVioletBg: Color,
    val chapterAmber: Color,
    val chapterAmberBg: Color,
    val error: Color,
    val errorBg: Color
)

val DarkBioSprintTokens = BioSprintColorTokens(
    isDark = true,
    canvas = AmoledCanvas,
    card = AmoledCard,
    elevated = AmoledElevated,
    track = AmoledTrack,
    border = AmoledBorder,
    divider = AmoledDivider,
    textPrimary = AmoledTextPrimary,
    textSecondary = AmoledTextSecondary,
    textTertiary = AmoledTextTertiary,
    accent = AmoledEmerald,
    accentLink = AmoledEmerald,
    accentTint = AmoledEmeraldTint,
    heroStart = AmoledHeroStart,
    heroEnd = AmoledHeroEnd,
    heroCtaBg = Color.White,
    heroCtaText = Color.Black,
    mockStart = AmoledMockStart,
    mockEnd = AmoledMockEnd,
    mockBorder = AmoledMockBorder,
    mockCtaBg = Color.White,
    mockCtaText = Color.Black,
    navBar = AmoledNavBar,
    navBorder = AmoledDivider,
    chapterEmerald = Color(0xFF4ADE80),
    chapterEmeraldBg = Color(0x1F22C55E),
    chapterSky = Color(0xFF60A5FA),
    chapterSkyBg = Color(0x1F3B82F6),
    chapterViolet = Color(0xFFA78BFA),
    chapterVioletBg = Color(0x1F8B5CF6),
    chapterAmber = Color(0xFFFBBF24),
    chapterAmberBg = Color(0x1FF59E0B),
    error = Color(0xFFF87171),
    errorBg = Color(0x1FEF4444)
)

val LightBioSprintTokens = BioSprintColorTokens(
    isDark = false,
    canvas = WarmCanvas,
    card = WarmCard,
    elevated = WarmElevated,
    track = WarmTrack,
    border = WarmBorder,
    divider = WarmDivider,
    textPrimary = WarmTextPrimary,
    textSecondary = WarmTextSecondary,
    textTertiary = WarmTextTertiary,
    accent = WarmEmerald,
    accentLink = WarmEmeraldLink,
    accentTint = WarmEmeraldTint,
    heroStart = WarmHeroStart,
    heroEnd = WarmHeroEnd,
    heroCtaBg = Color.White,
    heroCtaText = WarmEmeraldLink,
    mockStart = WarmMockStart,
    mockEnd = WarmMockEnd,
    mockBorder = WarmMockBorder,
    mockCtaBg = Color.White,
    mockCtaText = Color(0xFF1D4ED8),
    navBar = WarmNavBar,
    navBorder = WarmBorder,
    chapterEmerald = Color(0xFF15803D),
    chapterEmeraldBg = Color(0x1A16A34A),
    chapterSky = Color(0xFF1D4ED8),
    chapterSkyBg = Color(0x1A2563EB),
    chapterViolet = Color(0xFF6D28D9),
    chapterVioletBg = Color(0x1A7C3AED),
    chapterAmber = Color(0xFFB45309),
    chapterAmberBg = Color(0x1AD97706),
    error = Color(0xFFDC2626),
    errorBg = Color(0x1AEF4444)
)
