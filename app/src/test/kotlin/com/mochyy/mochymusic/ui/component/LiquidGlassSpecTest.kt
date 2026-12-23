package com.mochyy.mochymusic.ui.component

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LiquidGlassSpecTest {
    @Test fun supportStartsAtAndroid12() {
        assertFalse(isLiquidGlassSupported(30))
        assertTrue(isLiquidGlassSupported(31))
        assertTrue(isLiquidGlassSupported(33))
    }

    @Test fun lensStartsAtAndroid13() {
        assertFalse(isLiquidGlassLensSupported(32))
        assertTrue(isLiquidGlassLensSupported(33))
    }

    @Test fun fullQualityUsesEightDpBlurThirdScaleAndLensOnApi33Plus() {
        assertEquals(8f, liquidGlassBlurRadiusDp(LiquidGlassMode.FULL), 0.001f)
        assertEquals(3, liquidGlassBackdropDivisor(LiquidGlassMode.FULL))
        assertTrue(liquidGlassLensEnabled(LiquidGlassMode.FULL, 33))
        assertFalse(liquidGlassLensEnabled(LiquidGlassMode.FULL, 32))
    }

    @Test fun savingQualityDropsLensAndUsesSixteenDpBlurQuarterScale() {
        assertEquals(16f, liquidGlassBlurRadiusDp(LiquidGlassMode.SAVING), 0.001f)
        assertEquals(4, liquidGlassBackdropDivisor(LiquidGlassMode.SAVING))
        assertFalse(liquidGlassLensEnabled(LiquidGlassMode.SAVING, 33))
        assertFalse(liquidGlassLensEnabled(LiquidGlassMode.SAVING, 34))
    }

    @Test fun unsupportedOrDisabledPathsResolveToNull() {
        assertEquals(LiquidGlassMode.FULL, resolveLiquidGlassMode(33, true, false, false, false, false, LiquidGlassMode.FULL))
        assertEquals(LiquidGlassMode.SAVING, resolveLiquidGlassMode(31, true, false, false, false, false, LiquidGlassMode.SAVING))
        assertNull(resolveLiquidGlassMode(30, true, false, false, false, false, LiquidGlassMode.FULL))
        assertNull(resolveLiquidGlassMode(33, false, false, false, false, false, LiquidGlassMode.FULL))
        assertNull(resolveLiquidGlassMode(33, true, true, false, false, false, LiquidGlassMode.FULL))
        assertNull(resolveLiquidGlassMode(33, true, false, true, false, false, LiquidGlassMode.FULL))
        assertNull(resolveLiquidGlassMode(33, true, false, false, true, false, LiquidGlassMode.FULL))
        assertNull(resolveLiquidGlassMode(33, true, false, false, false, true, LiquidGlassMode.FULL))
    }

    @Test fun selectedTabAndSearchAnchorRolesAreCorrect() {
        assertEquals(CollapsedTabRoles(1, 2), collapsedTabRoles(selectedIndex = 1, tabCount = 4, searchIndex = 2))
        assertEquals(CollapsedTabRoles(0, 2), collapsedTabRoles(selectedIndex = 0, tabCount = 4, searchIndex = 2))
        assertEquals(CollapsedTabRoles(2, -1), collapsedTabRoles(selectedIndex = 2, tabCount = 4, searchIndex = 2))
    }

    @Test fun invalidOrMissingTabRolesAreSafe() {
        assertEquals(CollapsedTabRoles(-1, -1), collapsedTabRoles(selectedIndex = 0, tabCount = 0, searchIndex = 0))
        assertEquals(CollapsedTabRoles(0, 2), collapsedTabRoles(selectedIndex = -1, tabCount = 4, searchIndex = 2))
        assertEquals(CollapsedTabRoles(3, 2), collapsedTabRoles(selectedIndex = 9, tabCount = 4, searchIndex = 2))
        assertEquals(CollapsedTabRoles(0, -1), collapsedTabRoles(selectedIndex = 0, tabCount = 4, searchIndex = -1))
    }

    @Test fun moduleBarCollapseSetupWinsOverLiquidGlass() {
        assertEquals(
            ChromeCollapseSetup(enabled = true, mergesMini = true, thresholdDp = 80f),
            chromeCollapseSetup(true, true, true, 80f, true),
        )
        assertEquals(
            ChromeCollapseSetup(enabled = true, mergesMini = false, thresholdDp = 50f),
            chromeCollapseSetup(true, true, false, null, false),
        )
        assertEquals(
            ChromeCollapseSetup(enabled = false, mergesMini = false, thresholdDp = 50f),
            chromeCollapseSetup(true, false, true, 80f, true),
        )
    }

    @Test fun defaultBarOnlyCollapsesWhenLiquidGlassIsActive() {
        assertEquals(
            ChromeCollapseSetup(enabled = true, mergesMini = true, thresholdDp = 50f),
            chromeCollapseSetup(false, false, false, null, true),
        )
        assertEquals(
            ChromeCollapseSetup(enabled = false, mergesMini = false, thresholdDp = 50f),
            chromeCollapseSetup(false, false, false, null, false),
        )
    }

    @Test fun approvedGlassConstantsAreExact() {
        assertEquals(0.4f, LiquidGlassTintAlpha, 0.0001f)
        assertEquals(0.5f, LiquidGlassLensHeightFraction, 0.0001f)
        assertEquals(0.5f, LiquidGlassLensAmount, 0.0001f)
        assertEquals(48f, LiquidGlassLensMaxDp, 0.0001f)
        assertEquals(1.5f, LiquidGlassVibrancy, 0.0001f)
        assertEquals(0.5f, LiquidGlassRimWidthDp, 0.0001f)
        assertEquals(0.10f, LiquidGlassRimAlpha, 0.0001f)
        assertEquals(0.18f, LiquidGlassHighlightAlpha, 0.0001f)
        assertEquals(0.14f, LiquidGlassIndicatorAlphaDark, 0.0001f)
        assertEquals(0.5f, LiquidGlassIndicatorAlphaLight, 0.0001f)
        assertEquals(0.65f, LiquidGlassUnselectedAlpha, 0.0001f)
        assertEquals(50f, DefaultChromeCollapseThresholdDp, 0.0001f)
    }
}
