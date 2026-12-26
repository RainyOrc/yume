package com.mochyy.mochymusic.ui.theme.crescent

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

object CrescentMotionTokens {
    const val SelectionDamping = 0.72f
    const val SelectionStiffness = 320f
    const val SettleStiffness = 195f
    const val SettleThresholdDp = 0.5f
    const val SettleThresholdFloat = 0.5f
    const val PopDamping = 0.68f
    const val PopStiffness = 320f
    const val PressDurationMs = 100
    const val PressScaleButton = 0.96f
    const val PressScalePlay = 0.90f
    const val PlayMorphDip = 0.12f
    const val PlayMorphStiffness = 2500f
    const val PlayMorphDamping = 1f
    const val PlayMorphHoldMs = 85
    const val PlayMorphRestFraction = 0.20f
    const val PlayMorphReturnDamping = 0.68f
    const val PlayMorphReturnStiffness = 322f
    const val SkipRingMs = 600
    const val SkipRingOldOutAt = 0.35f
    const val SkipRingNewInAt = 0.28f
    const val SkipRingAlpha = 0.08f
    const val SkipRingScale = 1.7f
    const val SkipRingInMs = 45
    const val SkipRingHoldMs = 125
    const val SkipRingOutMs = 100
    const val QuickMs = 120
    const val TitleOutMs = 100
    const val TitleInMs = 180
    const val ArtworkMs = 420
    const val ArtworkScaleFrom = 0.98f
    const val LyricLineMs = 340
    const val LyricFadeMs = 400
    const val TrackTravelMs = 420
    const val ArtZoomControlsFadeMs = 180
    const val DismissVelocityDpPerSec = 450f
    const val DismissFraction = 0.30f
    const val DismissStripHeightDp = 32f
    const val LyricControlsIdleMs = 5_000L
    const val ReducedFadeMs = 100
    const val ReducedArtZoomFadeMs = 120
}

val LyricLineEasing: Easing = CubicBezierEasing(0.41f, 0f, 0.12f, 0.99f)
val ArtZoomEasing: Easing = CubicBezierEasing(0.215f, 0.61f, 0.355f, 1f)

@Immutable
class CrescentMotion(val reduced: Boolean = false) {
    fun selection(): FiniteAnimationSpec<Float> =
        if (reduced) tween(durationMillis = CrescentMotionTokens.ReducedFadeMs)
        else spring(CrescentMotionTokens.SelectionDamping, CrescentMotionTokens.SelectionStiffness)

    fun settleFloat(): FiniteAnimationSpec<Float> =
        if (reduced) tween(durationMillis = CrescentMotionTokens.ReducedFadeMs)
        else spring(
            Spring.DampingRatioNoBouncy,
            CrescentMotionTokens.SettleStiffness,
            visibilityThreshold = CrescentMotionTokens.SettleThresholdFloat,
        )

    fun settleDp(): FiniteAnimationSpec<Dp> =
        if (reduced) tween(durationMillis = CrescentMotionTokens.ReducedFadeMs)
        else spring(
            Spring.DampingRatioNoBouncy,
            CrescentMotionTokens.SettleStiffness,
            visibilityThreshold = CrescentMotionTokens.SettleThresholdDp.dp,
        )

    fun pop(): FiniteAnimationSpec<Float> =
        if (reduced) tween(durationMillis = CrescentMotionTokens.ReducedFadeMs)
        else spring(CrescentMotionTokens.PopDamping, CrescentMotionTokens.PopStiffness)

    fun pressDown(): FiniteAnimationSpec<Float> = tween(CrescentMotionTokens.PressDurationMs)

    fun quick(): FiniteAnimationSpec<Float> =
        tween(CrescentMotionTokens.QuickMs, easing = FastOutSlowInEasing)

    fun titleOut(): FiniteAnimationSpec<Float> = tween(CrescentMotionTokens.TitleOutMs)

    fun titleIn(): FiniteAnimationSpec<Float> = tween(CrescentMotionTokens.TitleInMs)

    fun artwork(): FiniteAnimationSpec<Float> = tween(CrescentMotionTokens.ArtworkMs)

    fun lyricLine(): FiniteAnimationSpec<Float> =
        tween(CrescentMotionTokens.LyricLineMs, easing = LyricLineEasing)

    fun lyricFade(): FiniteAnimationSpec<Float> = tween(CrescentMotionTokens.LyricFadeMs)

    fun trackTravel(): FiniteAnimationSpec<Float> = tween(CrescentMotionTokens.TrackTravelMs)

    val playMorphEnabled: Boolean get() = !reduced
    val artZoomEnabled: Boolean get() = !reduced
}

fun reducedMotionEnabled(
    appMotionEnabled: Boolean,
    systemScaleZero: Boolean,
    flickerMotion: Boolean,
    glitchMotion: Boolean,
): Boolean = (!appMotionEnabled || systemScaleZero) && !flickerMotion && !glitchMotion

fun shouldDismissPlayer(dragFraction: Float, velocityDpPerSec: Float): Boolean =
    dragFraction > CrescentMotionTokens.DismissFraction || velocityDpPerSec >= CrescentMotionTokens.DismissVelocityDpPerSec

fun lyricBlurEnabled(reduced: Boolean, noBlur: Boolean): Boolean = !reduced && !noBlur
