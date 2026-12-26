package com.mochyy.mochymusic.ui.theme.crescent

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class CrescentColorsTest {
    private fun assertColor(expected: Color, actual: Color, message: String = "") {
        assertEquals("$message red", expected.red, actual.red, 0.001f)
        assertEquals("$message green", expected.green, actual.green, 0.001f)
        assertEquals("$message blue", expected.blue, actual.blue, 0.001f)
        assertEquals("$message alpha", expected.alpha, actual.alpha, 0.001f)
    }

    @Test fun defaultResolverMatchesDarkBasePalette() {
        val c = resolveCrescentColors()
        assertColor(Color(0xFF0B0B0C), c.bgBase, "bgBase")
        assertColor(Color(0xFF161617), c.surface1, "surface1")
        assertColor(Color(0xFF202022), c.surface2, "surface2")
        assertColor(Color(0xFF2C2C2F), c.surface3, "surface3")
        assertColor(Color(0xFF3A3A3E), c.surface4, "surface4")
        assertColor(Color(0xFFFFF3E4), c.labelPrimary, "labelPrimary")
        assertColor(Color(0xFFB9B2AA), c.labelSecondary, "labelSecondary")
        assertColor(Color(0xFF857F79), c.labelTertiary, "labelTertiary")
        assertColor(Color(0xFF57534F), c.labelQuaternary, "labelQuaternary")
        assertColor(Color.White.copy(alpha = 0.08f), c.separator, "separator")
        assertColor(Color.White.copy(alpha = 0.14f), c.separatorStrong, "separatorStrong")
        assertColor(Color.White.copy(alpha = 0.08f), c.fillSubtle, "fillSubtle")
        assertColor(Color.White.copy(alpha = 0.14f), c.fillMedium, "fillMedium")
        assertColor(Color.Black.copy(alpha = 0.45f), c.scrim, "scrim")
        assertColor(Color.White, c.onMediaPrimary, "onMediaPrimary")
        assertColor(Color.White.copy(alpha = 0.65f), c.onMediaSecondary, "onMediaSecondary")
        assertColor(Color.White.copy(alpha = 0.45f), c.onMediaTertiary, "onMediaTertiary")
        assertColor(Color(0xFFFFB4A2), c.accent, "accent")
        assertColor(Color(0xFFF0A08E), c.accentPressed, "accentPressed")
        assertColor(Color(0xFFFFB4A2).copy(alpha = 0.12f), c.accentSoft, "accentSoft")
        assertColor(Color(0xFF1A1210), c.accentInk, "accentInk")
        assertColor(Color(0xFFFFF3E4), c.brandCream, "brandCream")
        assertColor(Color(0xFF8FE3C0), c.brandMint, "brandMint")
        assertColor(Color(0xFFFF6B5E), c.danger, "danger")
        assertColor(Color(0xFF7BD88F), c.success, "success")
    }

    @Test fun pureBlackOverridesOnlyFourSurfaceFields() {
        val c = resolveCrescentColors(pureBlack = true)
        assertColor(Color(0xFF000000), c.bgBase, "bgBase")
        assertColor(Color(0xFF0D0D0E), c.surface1, "surface1")
        assertColor(Color(0xFF18181A), c.surface2, "surface2")
        assertColor(Color(0xFF242427), c.surface3, "surface3")
        assertColor(Color(0xFF3A3A3E), c.surface4, "surface4")
        assertColor(Color(0xFFFFF3E4), c.labelPrimary, "labelPrimary")
    }

    @Test fun highContrastLiftsFiveTokensWithoutChangingBackground() {
        val c = resolveCrescentColors(highContrast = true)
        assertColor(Color.White.copy(alpha = 0.82f), c.labelSecondary, "labelSecondary")
        assertColor(Color.White.copy(alpha = 0.64f), c.labelTertiary, "labelTertiary")
        assertColor(Color.White.copy(alpha = 0.16f), c.separator, "separator")
        assertColor(Color.White.copy(alpha = 0.24f), c.separatorStrong, "separatorStrong")
        assertColor(Color.White.copy(alpha = 0.14f), c.fillSubtle, "fillSubtle")
        assertColor(Color(0xFF0B0B0C), c.bgBase, "bgBase")
    }

    @Test fun pureBlackPlusHighContrastKeepsBlackBackgroundAndLiftsTokens() {
        val c = resolveCrescentColors(highContrast = true, pureBlack = true)
        assertColor(Color.Black, c.bgBase, "bgBase")
        assertColor(Color.White.copy(alpha = 0.82f), c.labelSecondary, "labelSecondary")
        assertColor(Color.White.copy(alpha = 0.64f), c.labelTertiary, "labelTertiary")
        assertColor(Color.White.copy(alpha = 0.16f), c.separator, "separator")
        assertColor(Color.White.copy(alpha = 0.24f), c.separatorStrong, "separatorStrong")
        assertColor(Color.White.copy(alpha = 0.14f), c.fillSubtle, "fillSubtle")
    }

    @Test fun lookOverridesBeatHighContrast() {
        val bg = Color(0xFF102030)
        val ink = Color(0xFFABCDEF)
        val line = Color(0xFF445566)
        val accent = Color(0xFF336699)
        val c = resolveCrescentColors(
            highContrast = true,
            overrides = CrescentColorOverrides(
                background = bg,
                ink = ink,
                line = line,
                accent = accent,
            ),
        )
        assertColor(bg, c.bgBase, "bgBase")
        assertColor(ink, c.labelPrimary, "labelPrimary")
        assertColor(ink.copy(alpha = 0.72f), c.labelSecondary, "labelSecondary")
        assertColor(ink.copy(alpha = 0.50f), c.labelTertiary, "labelTertiary")
        assertColor(ink.copy(alpha = 0.32f), c.labelQuaternary, "labelQuaternary")
        assertColor(line, c.separator, "separator")
        assertColor(line.copy(alpha = 0.24f), c.separatorStrong, "separatorStrong")
        assertColor(accent, c.accent, "accent")
        assertColor(accent.copy(alpha = 0.12f), c.accentSoft, "accentSoft")
        assertColor(bg, c.accentInk, "accentInk")
        assertColor(lerp(accent, Color.Black, 0.12f), c.accentPressed, "accentPressed")
    }

    @Test fun accentOnlyOverrideKeepsDefaultAccentInk() {
        val c = resolveCrescentColors(overrides = CrescentColorOverrides(accent = Color(0xFF336699)))
        assertColor(Color(0xFF336699), c.accent, "accent")
        assertColor(Color(0xFF1A1210), c.accentInk, "accentInk")
    }

    @Test fun inkOnlyOverrideDerivesTextHierarchy() {
        val ink = Color(0xFFABCDEF)
        val c = resolveCrescentColors(overrides = CrescentColorOverrides(ink = ink))
        assertColor(ink, c.labelPrimary, "labelPrimary")
        assertColor(ink.copy(alpha = 0.72f), c.labelSecondary, "labelSecondary")
        assertColor(ink.copy(alpha = 0.50f), c.labelTertiary, "labelTertiary")
        assertColor(ink.copy(alpha = 0.32f), c.labelQuaternary, "labelQuaternary")
    }

    @Test fun mutedBeatsInkDerivedSecondary() {
        val ink = Color(0xFFABCDEF)
        val muted = Color(0xFF123456)
        val c = resolveCrescentColors(overrides = CrescentColorOverrides(ink = ink, muted = muted))
        assertColor(ink, c.labelPrimary, "labelPrimary")
        assertColor(muted, c.labelSecondary, "labelSecondary")
        assertColor(ink.copy(alpha = 0.50f), c.labelTertiary, "labelTertiary")
    }

    @Test fun surfaceOverrideChangesOnlySurface1() {
        val base = resolveCrescentColors()
        val surface = Color(0xFF102030)
        val c = resolveCrescentColors(overrides = CrescentColorOverrides(surface = surface))
        assertColor(surface, c.surface1, "surface1")
        assertColor(base.surface2, c.surface2, "surface2")
        assertColor(base.surface3, c.surface3, "surface3")
        assertColor(base.surface4, c.surface4, "surface4")
        assertColor(base.bgBase, c.bgBase, "bgBase")
    }

    @Test fun lightPaletteIsDefinedWithSpecValues() {
        val c = resolveCrescentColors(light = true)
        assertColor(Color(0xFFFCFBF9), c.bgBase, "bgBase")
        assertColor(Color(0xFFFFFFFF), c.surface1, "surface1")
        assertColor(Color(0xFFF3F0EC), c.surface2, "surface2")
        assertColor(Color(0xFF171513), c.labelPrimary, "labelPrimary")
        assertColor(Color(0xFF6B655F), c.labelSecondary, "labelSecondary")
        assertColor(Color(0xFFC9604A), c.accent, "accent")
        assertColor(Color(0xFFFFFFFF), c.accentInk, "accentInk")
        assertNotEquals(resolveCrescentColors().bgBase, c.bgBase)
    }

    @Test fun lightHighContrastUsesBlackAtSameAlphas() {
        val c = resolveCrescentColors(highContrast = true, light = true)
        assertColor(Color.Black.copy(alpha = 0.82f), c.labelSecondary, "labelSecondary")
        assertColor(Color.Black.copy(alpha = 0.64f), c.labelTertiary, "labelTertiary")
        assertColor(Color.Black.copy(alpha = 0.16f), c.separator, "separator")
        assertColor(Color.Black.copy(alpha = 0.24f), c.separatorStrong, "separatorStrong")
        assertColor(Color.Black.copy(alpha = 0.14f), c.fillSubtle, "fillSubtle")
    }

    @Test fun highTextContrastKeyMatchesAndroidSetting() {
        assertEquals("high_text_contrast_enabled", HighTextContrastKey)
    }
}
