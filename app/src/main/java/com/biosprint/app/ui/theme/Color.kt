package com.biosprint.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// --- AMOLED Dark Mode Tokens (Calm OLED, Tonal Separation) ---
val AmoledCanvas = Color(0xFF000000)
val AmoledCard = Color(0xFF181B23)
val AmoledElevated = Color(0xFF111318)
val AmoledTrack = Color(0xFF232732)
val AmoledBorder = Color(0x0FFFFFFF)     // ultra-subtle rgba(255,255,255,0.06)
val AmoledDivider = Color(0x0FFFFFFF)
val AmoledTextPrimary = Color(0xFFF4F5F7)
val AmoledTextSecondary = Color(0xFFA2A8B8)
val AmoledTextTertiary = Color(0xFF717889)
val AmoledEmerald = Color(0xFF34D37B)    // Biology signature emerald (softened for OLED)
val AmoledEmeraldTint = Color(0xFF0F261A)
val AmoledNavBar = Color(0xEB171A21)     // translucent Obsidian Liquid Glass pill
val AmoledHeroStart = Color(0xFF133322)
val AmoledHeroEnd = Color(0xFF0F261A)
val AmoledMockStart = Color(0xFF191C36)
val AmoledMockEnd = Color(0xFF111318)
val AmoledMockBorder = Color(0x388F98F5)

// --- Warm Light Mode Tokens (Tactile Editorial Ed-Tech Palette) ---
val WarmCanvas = Color(0xFFF7F7F7)
val WarmCard = Color(0xFFFFFFFF)
val WarmElevated = Color(0xFFF0F1F4)
val WarmTrack = Color(0xFFE6E8EC)
val WarmBorder = Color(0xFFE5E7EB)
val WarmDivider = Color(0xFFECEEF2)
val WarmTextPrimary = Color(0xFF1D2027)  // Anchor Obsidian ink
val WarmTextSecondary = Color(0xFF525866)
val WarmTextTertiary = Color(0xFF717889)
val WarmEmerald = Color(0xFF22C55E)      // Biology signature emerald
val WarmEmeraldLink = Color(0xFF136A39)  // WCAG AA high-contrast text on light
val WarmEmeraldTint = Color(0xFFE0F6E8)
val WarmNavBar = Color(0xEB1D2027)       // floating Anchor Obsidian Liquid Glass pill
val WarmHeroStart = Color(0xFF1D2027)
val WarmHeroEnd = Color(0xFF2A2F3A)
val WarmMockStart = Color(0xFF3C46AE)    // Periwinkle deep
val WarmMockEnd = Color(0xFF7C86E8)      // Periwinkle primary
val WarmMockBorder = Color(0x00000000)

// --- Brand / Subject Accents (Single Source of Truth) ---
val EmeraldPrimary = Color(0xFF22C55E)   // Biology
val EmeraldDark = Color(0xFF136A39)
val EmeraldLight = Color(0xFF34D37B)
val AmberAccent = Color(0xFFA6531A)      // Chemistry Terracotta data/cap accent
val AmberSoft = Color(0xFFF9A066)        // Chemistry Apricot
val CoralError = Color(0xFFE55847)       // Alert Coral (mistakes, unread dot)
val SkyInfo = Color(0xFFF9A066)          // Warm Apricot
val SkyDeep = Color(0xFFA6531A)
val VioletAccent = Color(0xFF7C86E8)     // Physics Periwinkle

// --- Centralized Notebook Paper Tokens (Handwritten Notes) ---
object NotebookPaperTokens {
    val paperBg = Color(0xFFFFFFFF)
    val paperWarm = Color(0xFFFFFEF9)
    val ruledLine = Color(0xFFD6E4F0)
    val marginCoral = Color(0xFFFCA5A5)
    val inkBlack = Color(0xFF161A1E)
    val inkCharcoal = Color(0xFF1E242B)
    val inkTermUnderline = Color(0xFF0F2942)
    val highlightYellow = Color(0xFFFEF08A)
    val highlightOrange = Color(0xFFFED7AA)
    val highlightPink = Color(0xFFFBCFE8)
    val highlightBlue = Color(0xFFBAE6FD)
    val formulaBoxBg = Color(0xFFEFF6FF)
}

/**
 * Single source of truth for subject accent & soft tint colors.
 */
fun subjectAccentColor(subject: String, isDark: Boolean): Color = when (subject.uppercase()) {
    "CHEMISTRY" -> if (isDark) Color(0xFFFCA46E) else Color(0xFFA6531A)
    "PHYSICS" -> if (isDark) Color(0xFF8F98F5) else Color(0xFF3C46AE)
    else -> if (isDark) Color(0xFF34D37B) else Color(0xFF136A39)
}

fun subjectTintColor(subject: String, isDark: Boolean): Color = when (subject.uppercase()) {
    "CHEMISTRY" -> if (isDark) Color(0xFF2A1A11) else Color(0xFFFDEEE3)
    "PHYSICS" -> if (isDark) Color(0xFF191C36) else Color(0xFFE6E8FC)
    else -> if (isDark) Color(0xFF0F261A) else Color(0xFFE0F6E8)
}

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
    chapterEmerald = Color(0xFF34D37B),
    chapterEmeraldBg = Color(0xFF0F261A),
    chapterSky = Color(0xFFFCA46E),
    chapterSkyBg = Color(0xFF2A1A11),
    chapterViolet = Color(0xFF8F98F5),
    chapterVioletBg = Color(0xFF191C36),
    chapterAmber = Color(0xFFF5C842),
    chapterAmberBg = Color(0x26F5C842),
    error = Color(0xFFE55847),
    errorBg = Color(0x24E55847)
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
    chapterEmerald = Color(0xFF136A39),
    chapterEmeraldBg = Color(0xFFE0F6E8),
    chapterSky = Color(0xFFA6531A),
    chapterSkyBg = Color(0xFFFDEEE3),
    chapterViolet = Color(0xFF3C46AE),
    chapterVioletBg = Color(0xFFE6E8FC),
    chapterAmber = Color(0xFF1D2027),
    chapterAmberBg = Color(0xFFF5C842),
    error = Color(0xFFE55847),
    errorBg = Color(0x1AE55847)
)
