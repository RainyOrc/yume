package com.mochyy.mochymusic.ui.component.crescent

import org.junit.Assert.assertEquals
import org.junit.Test

class GlassSurfaceSpecTest {
    @Test fun constantsMatchSpec() {
        assertEquals(0.40f, GlassTintAlphaRegular, 0.0001f)
        assertEquals(0.22f, GlassTintAlphaClear, 0.0001f)
        assertEquals(0.92f, GlassFallbackAlpha, 0.0001f)
        assertEquals(0.5f, GlassRimWidthDp, 0.0001f)
        assertEquals(0.10f, GlassRimAlpha, 0.0001f)
        assertEquals(0.60f, GlassDimThresholdStrong, 0.0001f)
        assertEquals(0.35f, GlassDimAlphaStrong, 0.0001f)
        assertEquals(0.35f, GlassDimThresholdSoft, 0.0001f)
        assertEquals(0.20f, GlassDimAlphaSoft, 0.0001f)
        assertEquals(0xFF121212L, GlassTintArgb)
        assertEquals(4, GlassLuminanceSamplesPerSecond)
        assertEquals(31, GlassMinSdk)
    }

    @Test fun resolveGlassVariantFallsBackBeforeSaving() {
        assertEquals(
            GlassVariant.Fallback,
            resolveGlassVariant(GlassVariant.Regular, sdkInt = 30, blurAllowed = true, saving = false),
        )
        assertEquals(
            GlassVariant.Fallback,
            resolveGlassVariant(GlassVariant.Regular, sdkInt = 31, blurAllowed = false, saving = false),
        )
        assertEquals(
            GlassVariant.Fallback,
            resolveGlassVariant(GlassVariant.Clear, sdkInt = 34, blurAllowed = false, saving = false),
        )
        assertEquals(
            GlassVariant.Fallback,
            resolveGlassVariant(GlassVariant.Fallback, sdkInt = 34, blurAllowed = true, saving = false),
        )
        assertEquals(
            GlassVariant.Fallback,
            resolveGlassVariant(GlassVariant.Fallback, sdkInt = 34, blurAllowed = true, saving = true),
        )
        assertEquals(
            GlassVariant.Saving,
            resolveGlassVariant(GlassVariant.Regular, sdkInt = 34, blurAllowed = true, saving = true),
        )
        assertEquals(
            GlassVariant.Saving,
            resolveGlassVariant(GlassVariant.Clear, sdkInt = 34, blurAllowed = true, saving = true),
        )
        assertEquals(
            GlassVariant.Fallback,
            resolveGlassVariant(GlassVariant.Clear, sdkInt = 30, blurAllowed = true, saving = true),
        )
    }

    @Test fun resolveGlassVariantKeepsRegularClearAndExplicitSaving() {
        assertEquals(
            GlassVariant.Clear,
            resolveGlassVariant(GlassVariant.Clear, sdkInt = 31, blurAllowed = true, saving = false),
        )
        assertEquals(
            GlassVariant.Regular,
            resolveGlassVariant(GlassVariant.Regular, sdkInt = 34, blurAllowed = true, saving = false),
        )
        assertEquals(
            GlassVariant.Saving,
            resolveGlassVariant(GlassVariant.Saving, sdkInt = 34, blurAllowed = true, saving = false),
        )
    }

    @Test fun tintAlphaCoversAllVariants() {
        assertEquals(0.40f, glassTintAlpha(GlassVariant.Regular), 0.0001f)
        assertEquals(0.22f, glassTintAlpha(GlassVariant.Clear), 0.0001f)
        assertEquals(0.40f, glassTintAlpha(GlassVariant.Saving), 0.0001f)
        assertEquals(0f, glassTintAlpha(GlassVariant.Fallback), 0.0001f)
    }

    @Test fun onlyClearGetsAdaptiveDim() {
        assertEquals(0f, glassDimAlpha(GlassVariant.Clear, 0f), 0.0001f)
        assertEquals(0f, glassDimAlpha(GlassVariant.Clear, 0.35f), 0.0001f)
        assertEquals(0.20f, glassDimAlpha(GlassVariant.Clear, 0.36f), 0.0001f)
        assertEquals(0.20f, glassDimAlpha(GlassVariant.Clear, 0.60f), 0.0001f)
        assertEquals(0.35f, glassDimAlpha(GlassVariant.Clear, 0.61f), 0.0001f)
        assertEquals(0.35f, glassDimAlpha(GlassVariant.Clear, 1.0f), 0.0001f)

        for (variant in listOf(GlassVariant.Regular, GlassVariant.Saving, GlassVariant.Fallback)) {
            assertEquals(0f, glassDimAlpha(variant, 0.9f), 0.0001f)
        }
    }

    @Test fun invalidLuminanceNeverDims() {
        assertEquals(0f, glassDimAlpha(GlassVariant.Clear, Float.NaN), 0.0001f)
        assertEquals(0f, glassDimAlpha(GlassVariant.Clear, -0.5f), 0.0001f)
    }
}
