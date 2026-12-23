package com.mochyy.mochymusic.ui.component

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ChromeScrollCollapseStateTest {
    private fun state(threshold: Float = 150f) = ChromeScrollCollapseState().apply {
        enabled = true
        thresholdPx = threshold
    }

    @Test fun disabledStateNeverCollapsesOrSqueezes() {
        val s = ChromeScrollCollapseState()
        s.enabled = false
        s.onVerticalDelta(-1000f)
        assertFalse(s.collapsed)
        assertEquals(0f, s.squeeze, 0.0001f)
        s.collapse()
        assertFalse(s.collapsed)
    }

    @Test fun scrollingDownSqueezesThenCollapsesAtThreshold() {
        val s = state(150f)
        s.onVerticalDelta(-75f)
        assertFalse(s.collapsed)
        assertEquals(0.5f, s.squeeze, 0.0001f)
        s.onVerticalDelta(-74f)
        assertFalse(s.collapsed)
        s.onVerticalDelta(-1f)
        assertTrue(s.collapsed)
    }

    @Test fun thresholdIsFlooredAtThirtySixPixels() {
        val s = state(10f)
        s.onVerticalDelta(-35f)
        assertFalse(s.collapsed)
        s.onVerticalDelta(-1f)
        assertTrue(s.collapsed)
    }

    @Test fun scrollingUpWhileOpenRelaxesSqueeze() {
        val s = state(100f)
        s.onVerticalDelta(-50f)
        assertEquals(0.5f, s.squeeze, 0.0001f)
        s.onVerticalDelta(20f)
        assertEquals(0.3f, s.squeeze, 0.0001f)
    }

    @Test fun collapsedBarReopensOnlyAfterFiftyFivePercentUp() {
        val s = state(100f)
        s.onVerticalDelta(-100f)
        assertTrue(s.collapsed)
        s.onVerticalDelta(54f)
        assertTrue(s.collapsed)
        s.onVerticalDelta(1f)
        assertFalse(s.collapsed)
    }

    @Test fun expandResetsCollapseSqueezeAndAccumulation() {
        val s = state(100f)
        s.onVerticalDelta(-70f)
        assertEquals(0.7f, s.squeeze, 0.0001f)
        s.expand()
        assertFalse(s.collapsed)
        assertEquals(0f, s.squeeze, 0.0001f)
        s.onVerticalDelta(-70f)
        assertFalse(s.collapsed)
        assertEquals(0.7f, s.squeeze, 0.0001f)
    }

    @Test fun disablingReopensOnNextDelta() {
        val s = state(100f)
        s.onVerticalDelta(-100f)
        assertTrue(s.collapsed)
        s.enabled = false
        s.onVerticalDelta(-1f)
        assertFalse(s.collapsed)
    }

    @Test fun userScrollFeedsDeltaWithoutConsumingIt() {
        val s = state(100f)
        val consumed = s.nestedScrollConnection.onPreScroll(Offset(0f, -100f), NestedScrollSource.UserInput)
        assertEquals(Offset.Zero, consumed)
        assertTrue(s.collapsed)
    }

    @Test fun topOverscrollExpandsOnlyPastTwelvePixelsOfUserInput() {
        val s = state(100f)
        s.onVerticalDelta(-100f)
        s.nestedScrollConnection.onPostScroll(Offset.Zero, Offset(0f, 12f), NestedScrollSource.UserInput)
        assertTrue(s.collapsed)
        s.nestedScrollConnection.onPostScroll(Offset.Zero, Offset(0f, 13f), NestedScrollSource.UserInput)
        assertFalse(s.collapsed)
    }
}
