package com.mochyy.mochymusic.ui.theme.crescent

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

/** Android Settings.Secure key for the system high-contrast text setting. */
const val HighTextContrastKey = "high_text_contrast_enabled"

@Immutable
data class CrescentColors(
    val bgBase: Color,
    val surface1: Color,
    val surface2: Color,
    val surface3: Color,
    val surface4: Color,
    val labelPrimary: Color,
    val labelSecondary: Color,
    val labelTertiary: Color,
    val labelQuaternary: Color,
    val separator: Color,
    val separatorStrong: Color,
    val fillSubtle: Color,
    val fillMedium: Color,
    val scrim: Color,
    val onMediaPrimary: Color,
    val onMediaSecondary: Color,
    val onMediaTertiary: Color,
    val accent: Color,
    val accentPressed: Color,
    val accentSoft: Color,
    val accentInk: Color,
    val brandCream: Color,
    val brandMint: Color,
    val danger: Color,
    val success: Color,
)

@Immutable
data class CrescentColorOverrides(
    val background: Color? = null,
    val surface: Color? = null,
    val ink: Color? = null,
    val muted: Color? = null,
    val accent: Color? = null,
    val line: Color? = null,
)

private val DarkBase = CrescentColors(
    bgBase = Color(0xFF0B0B0C),
    surface1 = Color(0xFF161617),
    surface2 = Color(0xFF202022),
    surface3 = Color(0xFF2C2C2F),
    surface4 = Color(0xFF3A3A3E),
    labelPrimary = Color(0xFFFFF3E4),
    labelSecondary = Color(0xFFB9B2AA),
    labelTertiary = Color(0xFF857F79),
    labelQuaternary = Color(0xFF57534F),
    separator = Color.White.copy(alpha = 0.08f),
    separatorStrong = Color.White.copy(alpha = 0.14f),
    fillSubtle = Color.White.copy(alpha = 0.08f),
    fillMedium = Color.White.copy(alpha = 0.14f),
    scrim = Color.Black.copy(alpha = 0.45f),
    onMediaPrimary = Color.White,
    onMediaSecondary = Color.White.copy(alpha = 0.65f),
    onMediaTertiary = Color.White.copy(alpha = 0.45f),
    accent = Color(0xFFFFB4A2),
    accentPressed = Color(0xFFF0A08E),
    accentSoft = Color(0xFFFFB4A2).copy(alpha = 0.12f),
    accentInk = Color(0xFF1A1210),
    brandCream = Color(0xFFFFF3E4),
    brandMint = Color(0xFF8FE3C0),
    danger = Color(0xFFFF6B5E),
    success = Color(0xFF7BD88F),
)

private val PureBlackBase = DarkBase.copy(
    bgBase = Color(0xFF000000),
    surface1 = Color(0xFF0D0D0E),
    surface2 = Color(0xFF18181A),
    surface3 = Color(0xFF242427),
)

// Light mode is defined here but stays inactive until F5; F0 always resolves the dark palette.
private val LightBase = CrescentColors(
    bgBase = Color(0xFFFCFBF9),
    surface1 = Color(0xFFFFFFFF),
    surface2 = Color(0xFFF3F0EC),
    surface3 = Color(0xFFE8E4DE),
    surface4 = Color(0xFFDCD7D0),
    labelPrimary = Color(0xFF171513),
    labelSecondary = Color(0xFF6B655F),
    labelTertiary = Color(0xFF8E8882),
    labelQuaternary = Color(0xFFB3ADA6),
    separator = Color.Black.copy(alpha = 0.08f),
    separatorStrong = Color.Black.copy(alpha = 0.14f),
    fillSubtle = Color.Black.copy(alpha = 0.06f),
    fillMedium = Color.Black.copy(alpha = 0.10f),
    scrim = Color.Black.copy(alpha = 0.35f),
    onMediaPrimary = Color.White,
    onMediaSecondary = Color.White.copy(alpha = 0.65f),
    onMediaTertiary = Color.White.copy(alpha = 0.45f),
    accent = Color(0xFFC9604A),
    accentPressed = Color(0xFFB4533F),
    accentSoft = Color(0xFFC9604A).copy(alpha = 0.12f),
    accentInk = Color(0xFFFFFFFF),
    brandCream = Color(0xFFFFF3E4),
    brandMint = Color(0xFF8FE3C0),
    danger = Color(0xFFD9473C),
    success = Color(0xFF2E9E5B),
)

/**
 * Resolves Crescent colours in precedence order:
 * look/module overrides > high-contrast system setting > pure black > dark palette.
 */
fun resolveCrescentColors(
    highContrast: Boolean = false,
    pureBlack: Boolean = false,
    overrides: CrescentColorOverrides = CrescentColorOverrides(),
    light: Boolean = false,
): CrescentColors {
    val palette = when {
        light -> LightBase
        pureBlack -> PureBlackBase
        else -> DarkBase
    }
    var resolved = palette
    if (highContrast) {
        val contrastInk = if (light) Color.Black else Color.White
        resolved = resolved.copy(
            labelSecondary = contrastInk.copy(alpha = 0.82f),
            labelTertiary = contrastInk.copy(alpha = 0.64f),
            separator = contrastInk.copy(alpha = 0.16f),
            separatorStrong = contrastInk.copy(alpha = 0.24f),
            fillSubtle = contrastInk.copy(alpha = 0.14f),
        )
    }

    overrides.background?.let { resolved = resolved.copy(bgBase = it) }
    overrides.surface?.let { resolved = resolved.copy(surface1 = it) }
    overrides.ink?.let { ink ->
        resolved = resolved.copy(
            labelPrimary = ink,
            labelSecondary = ink.copy(alpha = 0.72f),
            labelTertiary = ink.copy(alpha = 0.50f),
            labelQuaternary = ink.copy(alpha = 0.32f),
        )
    }
    overrides.muted?.let { resolved = resolved.copy(labelSecondary = it) }
    overrides.line?.let { line ->
        resolved = resolved.copy(
            separator = line,
            separatorStrong = line.copy(alpha = 0.24f),
        )
    }
    overrides.accent?.let { accent ->
        resolved = resolved.copy(
            accent = accent,
            accentPressed = lerp(accent, Color.Black, 0.12f),
            accentSoft = accent.copy(alpha = 0.12f),
            accentInk = overrides.background ?: resolved.accentInk,
        )
    }
    return resolved
}
