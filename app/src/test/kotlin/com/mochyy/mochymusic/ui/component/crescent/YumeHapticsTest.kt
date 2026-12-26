package com.mochyy.mochymusic.ui.component.crescent

import com.mochyy.mochymusic.ui.component.HapticCue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class YumeHapticsTest {
    private val expected = mapOf(
        YumeHapticAction.Selection to HapticCue.TICK,
        YumeHapticAction.ScrubTick to HapticCue.TICK,
        YumeHapticAction.Skip to HapticCue.TICK,
        YumeHapticAction.ToggleOn to HapticCue.TICK,
        YumeHapticAction.ToggleOff to HapticCue.TICK,
        YumeHapticAction.Play to HapticCue.PLAY,
        YumeHapticAction.Pause to HapticCue.PAUSE,
        YumeHapticAction.LongPress to HapticCue.LONG_PRESS,
        YumeHapticAction.Dismiss to HapticCue.LONG_PRESS,
        YumeHapticAction.Delete to HapticCue.LONG_PRESS,
        YumeHapticAction.Edge to HapticCue.EDGE_BUMP,
        YumeHapticAction.Error to HapticCue.REJECT,
    )

    @Test fun allTwelveActionsMapToExactCues() {
        assertEquals(12, YumeHapticAction.entries.size)
        for ((action, cue) in expected) {
            assertEquals(cue, hapticCueFor(action))
        }
    }

    @Test fun enabledSystemFiresMappedCueOnce() {
        val fired = mutableListOf<HapticCue>()
        val haptics = YumeHaptics(fire = { fired += it }, systemEnabled = { true })
        haptics.perform(YumeHapticAction.Selection)
        assertEquals(listOf(HapticCue.TICK), fired)

        fired.clear()
        haptics.perform(YumeHapticAction.Play)
        assertEquals(listOf(HapticCue.PLAY), fired)

        fired.clear()
        haptics.perform(YumeHapticAction.Skip)
        assertEquals(listOf(HapticCue.TICK), fired)

        fired.clear()
        haptics.perform(YumeHapticAction.Dismiss)
        assertEquals(listOf(HapticCue.LONG_PRESS), fired)

        fired.clear()
        haptics.perform(YumeHapticAction.Error)
        assertEquals(listOf(HapticCue.REJECT), fired)
    }

    @Test fun disabledSystemFiresNothingForEveryAction() {
        val fired = mutableListOf<HapticCue>()
        val haptics = YumeHaptics(fire = { fired += it }, systemEnabled = { false })
        for (action in YumeHapticAction.entries) {
            haptics.perform(action)
        }
        assertTrue(fired.isEmpty())
    }

    @Test fun noOpAcceptsEveryAction() {
        for (action in YumeHapticAction.entries) {
            YumeHaptics.NoOp.perform(action)
        }
        assertTrue(YumeHapticAction.entries.isNotEmpty())
    }

    @Test fun gateIsEvaluatedOnEveryCall() {
        var enabled = true
        val fired = mutableListOf<HapticCue>()
        val haptics = YumeHaptics(fire = { fired += it }, systemEnabled = { enabled })
        haptics.perform(YumeHapticAction.Play)
        assertEquals(1, fired.size)
        enabled = false
        haptics.perform(YumeHapticAction.Play)
        assertEquals(1, fired.size)
        enabled = true
        haptics.perform(YumeHapticAction.Pause)
        assertEquals(listOf(HapticCue.PLAY, HapticCue.PAUSE), fired)
    }
}
