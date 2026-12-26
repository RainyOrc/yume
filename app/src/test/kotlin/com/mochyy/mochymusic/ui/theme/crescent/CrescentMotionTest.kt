package com.mochyy.mochymusic.ui.theme.crescent

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.TweenSpec
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CrescentMotionTest {
    @Test fun tokenValuesMatchSpec() {
        assertEquals(2500f, CrescentMotionTokens.PlayMorphStiffness)
        assertEquals(600, CrescentMotionTokens.SkipRingMs)
        assertEquals(0.30f, CrescentMotionTokens.DismissFraction, 0.0001f)
        assertEquals(450f, CrescentMotionTokens.DismissVelocityDpPerSec, 0.0001f)
        assertEquals(32f, CrescentMotionTokens.DismissStripHeightDp, 0.0001f)
        assertEquals(5_000L, CrescentMotionTokens.LyricControlsIdleMs)
        assertEquals(0.96f, CrescentMotionTokens.PressScaleButton, 0.0001f)
        assertEquals(0.90f, CrescentMotionTokens.PressScalePlay, 0.0001f)
        assertEquals(0.98f, CrescentMotionTokens.ArtworkScaleFrom, 0.0001f)
        assertEquals(100, CrescentMotionTokens.ReducedFadeMs)
        assertEquals(120, CrescentMotionTokens.ReducedArtZoomFadeMs)
        assertEquals(420, CrescentMotionTokens.TrackTravelMs)
        assertEquals(340, CrescentMotionTokens.LyricLineMs)
        assertEquals(400, CrescentMotionTokens.LyricFadeMs)
    }

    @Test fun easingCurvesStartEndAndRiseMonotonically() {
        for (easing in listOf(LyricLineEasing, ArtZoomEasing)) {
            assertEquals(0f, easing.transform(0f), 0.0001f)
            assertEquals(1f, easing.transform(1f), 0.0001f)
            val values = listOf(0.25f, 0.5f, 0.75f).map { easing.transform(it) }
            assertTrue(values[0] < values[1])
            assertTrue(values[1] < values[2])
        }
    }

    @Test fun expandedMotionUsesSpecSpringsAndTimings() {
        val motion = CrescentMotion(reduced = false)

        val selection = motion.selection() as SpringSpec<*>
        assertEquals(0.72f, selection.dampingRatio, 0.0001f)
        assertEquals(320f, selection.stiffness, 0.0001f)

        val pop = motion.pop() as SpringSpec<*>
        assertEquals(0.68f, pop.dampingRatio, 0.0001f)
        assertEquals(320f, pop.stiffness, 0.0001f)

        val settleFloat = motion.settleFloat() as SpringSpec<Float>
        assertEquals(Spring.DampingRatioNoBouncy, settleFloat.dampingRatio, 0.0001f)
        assertEquals(195f, settleFloat.stiffness, 0.0001f)
        assertEquals(0.5f, settleFloat.visibilityThreshold ?: -1f, 0.0001f)

        val settleDp = motion.settleDp() as SpringSpec<Dp>
        assertEquals(Spring.DampingRatioNoBouncy, settleDp.dampingRatio, 0.0001f)
        assertEquals(195f, settleDp.stiffness, 0.0001f)
        assertEquals(0.5.dp, settleDp.visibilityThreshold)

        assertTrue(motion.playMorphEnabled)
        assertTrue(motion.artZoomEnabled)

        assertEquals(100, (motion.pressDown() as TweenSpec<*>).durationMillis)
        assertEquals(120, (motion.quick() as TweenSpec<*>).durationMillis)
        assertEquals(420, (motion.artwork() as TweenSpec<*>).durationMillis)
        assertEquals(340, (motion.lyricLine() as TweenSpec<*>).durationMillis)
        assertEquals(400, (motion.lyricFade() as TweenSpec<*>).durationMillis)
        assertEquals(420, (motion.trackTravel() as TweenSpec<*>).durationMillis)
        assertEquals(180, (motion.titleIn() as TweenSpec<*>).durationMillis)
        assertEquals(100, (motion.titleOut() as TweenSpec<*>).durationMillis)
    }

    @Test fun reducedMotionReplacesSpringsWithHundredMsFades() {
        val motion = CrescentMotion(reduced = true)
        val springs = listOf(motion.selection(), motion.pop(), motion.settleFloat(), motion.settleDp())
        for (spec in springs) {
            val tween = spec as TweenSpec<*>
            assertEquals(100, tween.durationMillis)
        }
        assertFalse(motion.playMorphEnabled)
        assertFalse(motion.artZoomEnabled)
        assertEquals(120, (motion.quick() as TweenSpec<*>).durationMillis)
        assertEquals(420, (motion.artwork() as TweenSpec<*>).durationMillis)
    }

    @Test fun reducedMotionGatesWithModuleOverride() {
        assertFalse(reducedMotionEnabled(true, false, false, false))
        assertTrue(reducedMotionEnabled(false, false, false, false))
        assertTrue(reducedMotionEnabled(true, true, false, false))
        assertFalse(reducedMotionEnabled(true, true, true, false))
        assertFalse(reducedMotionEnabled(true, true, false, true))
        assertFalse(reducedMotionEnabled(false, false, true, true))
    }

    @Test fun dismissNeedsEitherThresholdToPass() {
        assertFalse(shouldDismissPlayer(0f, 0f))
        assertFalse(shouldDismissPlayer(0.30f, 449.9f))
        assertTrue(shouldDismissPlayer(0.31f, 0f))
        assertTrue(shouldDismissPlayer(0.10f, 450f))
        assertTrue(shouldDismissPlayer(0.60f, 0f))
    }

    @Test fun lyricBlurIsOffWhenReducedOrNoBlur() {
        assertTrue(lyricBlurEnabled(reduced = false, noBlur = false))
        assertFalse(lyricBlurEnabled(reduced = true, noBlur = false))
        assertFalse(lyricBlurEnabled(reduced = false, noBlur = true))
        assertFalse(lyricBlurEnabled(reduced = true, noBlur = true))
    }
}
