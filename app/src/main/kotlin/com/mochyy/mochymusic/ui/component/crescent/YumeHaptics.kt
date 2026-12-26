package com.mochyy.mochymusic.ui.component.crescent

import android.content.Context
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import com.mochyy.mochymusic.ui.component.HapticCue
import com.mochyy.mochymusic.ui.component.LocalMochyHaptics
import com.mochyy.mochymusic.ui.component.MochyHaptics

enum class YumeHapticAction {
    Selection,
    ScrubTick,
    Play,
    Pause,
    Skip,
    ToggleOn,
    ToggleOff,
    LongPress,
    Dismiss,
    Edge,
    Error,
    Delete,
}

fun hapticCueFor(action: YumeHapticAction): HapticCue = when (action) {
    YumeHapticAction.Selection,
    YumeHapticAction.ScrubTick,
    YumeHapticAction.Skip,
    YumeHapticAction.ToggleOn,
    YumeHapticAction.ToggleOff -> HapticCue.TICK
    YumeHapticAction.Play -> HapticCue.PLAY
    YumeHapticAction.Pause -> HapticCue.PAUSE
    YumeHapticAction.LongPress,
    YumeHapticAction.Dismiss,
    YumeHapticAction.Delete -> HapticCue.LONG_PRESS
    YumeHapticAction.Edge -> HapticCue.EDGE_BUMP
    YumeHapticAction.Error -> HapticCue.REJECT
}

@Stable
class YumeHaptics internal constructor(
    private val fire: (HapticCue) -> Unit,
    private val systemEnabled: () -> Boolean,
) {
    fun perform(action: YumeHapticAction) {
        if (!systemEnabled()) return
        fire(hapticCueFor(action))
    }

    companion object {
        val NoOp = YumeHaptics(fire = {}, systemEnabled = { false })
    }
}

val LocalYumeHaptics = staticCompositionLocalOf { YumeHaptics.NoOp }

fun yumeHapticsFor(mochy: MochyHaptics, context: Context): YumeHaptics =
    YumeHaptics(
        fire = { cue -> mochy.play(cue) },
        systemEnabled = { systemHapticsEnabled(context.applicationContext) },
    )

internal fun systemHapticsEnabled(context: Context): Boolean =
    runCatching {
        Settings.System.getInt(context.contentResolver, Settings.System.HAPTIC_FEEDBACK_ENABLED, 1) != 0
    }.getOrDefault(true)

@Composable
fun rememberYumeHaptics(): YumeHaptics {
    val mochy = LocalMochyHaptics.current
    val appContext = LocalContext.current.applicationContext
    return remember(mochy, appContext) { yumeHapticsFor(mochy, appContext) }
}
