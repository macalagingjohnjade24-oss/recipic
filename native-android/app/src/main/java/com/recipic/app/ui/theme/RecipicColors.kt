package com.recipic.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Exact Figma color token contract from RECIPIC-APP (Light node 2:2 and Dark node 2:22).
 * Semantic tokens `paper` and `on` are preserved identically to the design specification.
 */
@Immutable
data class RecipicColorTokens(
    val bg: Color,
    val surface: Color,
    val input: Color,
    val card: Color,
    val line: Color,
    val ink: Color,
    val sub: Color,
    val muted: Color,
    val orange: Color,
    val accent: Color,
    val tint: Color,
    val paper: Color,
    val on: Color,
    val good: Color,
    val amber: Color,
    val bad: Color,
    val bannerEyebrow: Color,
    val bannerBase: Color,
    val scrim: Color,
    val isDark: Boolean,
)

val LightRecipicColors = RecipicColorTokens(
    bg = Color(0xFFFFFFFF),
    surface = Color(0xFFF5F5F5),
    input = Color(0xFFF5F5F5),
    card = Color(0xFFFFFFFF),
    line = Color(0xFFEAEAEA),
    ink = Color(0xFF111111),
    sub = Color(0xFF646464),
    muted = Color(0xFF757575),
    orange = Color(0xFFF24E0F),
    accent = Color(0xFFA7330B),
    tint = Color(0xFFFFF0E8),
    paper = Color(0xFFFFFFFF),
    on = Color(0xFFFFFFFF),
    good = Color(0xFF27864A),
    amber = Color(0xFFE9A23B),
    bad = Color(0xFFAA2C32),
    bannerEyebrow = Color(0xFFFFAB83),
    bannerBase = Color(0xFF111111),
    scrim = Color(0x7A111111),
    isDark = false,
)

val DarkRecipicColors = RecipicColorTokens(
    bg = Color(0xFF121212),
    surface = Color(0xFF1A1A1A),
    input = Color(0xFF252525),
    card = Color(0xFF202020),
    line = Color(0xFF333333),
    ink = Color(0xFFFFFFFF),
    sub = Color(0xFFB3B3B3),
    muted = Color(0xFF858585),
    orange = Color(0xFFF24E0F),
    accent = Color(0xFFFF8457),
    tint = Color(0xFF392219),
    paper = Color(0xFFFFFFFF),
    on = Color(0xFF111111),
    good = Color(0xFF4ADE80),
    amber = Color(0xFFFBBF24),
    bad = Color(0xFFF87171),
    bannerEyebrow = Color(0xFFFFAB83),
    bannerBase = Color(0xFF111111),
    scrim = Color(0xA6000000),
    isDark = true,
)
