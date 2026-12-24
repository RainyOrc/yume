/*
 * Yume's liquid glass glue.
 *
 * The glass rendering itself is Kyant0/backdrop (Apache-2.0), vendored at
 * [com.mochyy.mochymusic.ui.component.backdrop] — see that package for the
 * upstream attribution. This file is the integration glue, adapted from
 * EchoMusicApp/Echo-Music's GlassEffectConfig/Modifier.liquidGlass
 * (GPL-3.0) through BitChord's LiquidGlass.kt (GPL-3.0), cut down to Yume's
 * existing Liquid Glass on/off and performance-mode switches. It is used by
 * the floating nav bar.
 */
package com.mochyy.mochymusic.ui.component

import android.os.Build
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.mochyy.mochymusic.ui.component.backdrop.Backdrop
import com.mochyy.mochymusic.ui.component.backdrop.backdrops.LayerBackdrop
import com.mochyy.mochymusic.ui.component.backdrop.drawBackdrop
import com.mochyy.mochymusic.ui.component.backdrop.effects.blur
import com.mochyy.mochymusic.ui.component.backdrop.effects.colorControls
import com.mochyy.mochymusic.ui.component.backdrop.effects.lens
import com.mochyy.mochymusic.ui.component.backdrop.highlight.Highlight
import com.mochyy.mochymusic.ui.component.backdrop.shadow.Shadow

/** The backdrop content (app UI) that a liquid glass surface samples from. */
val LocalAppBackdrop = staticCompositionLocalOf<Backdrop> { error("No AppBackdrop provided") }

/**
 * Where a [liquidGlass] surface composed under it also records the glass it
 * draws — the sampled, blurred and tinted backdrop, without its rim or shadow —
 * so a lens above it can refract that surface rather than the page behind it.
 * The tab bar's travelling selection pill is the one reader; see
 * [com.mochyy.mochymusic.ui.component.floatingtabbar.GlassSelectionPill].
 */
internal val LocalGlassExport = compositionLocalOf<LayerBackdrop?> { null }

/**
 * The active glass rendering mode under this composition, so the selection
 * pill can drop its lens in [LiquidGlassMode.SAVING] without re-reading
 * preferences. Static because Yume's mode only changes when the bar rebuilds.
 */
val LocalLiquidGlassMode = staticCompositionLocalOf { LiquidGlassMode.FULL }

/**
 * The backdrop blur pipeline requires [android.graphics.RenderEffect] on a
 * [android.graphics.RenderNode], available from Android 12 (API 31).
 */
fun isGlassSupported(sdkInt: Int = Build.VERSION.SDK_INT): Boolean = sdkInt >= Build.VERSION_CODES.S

/** Apple-matched defaults (Echo's GlassEffectConfig()), fixed rather than user sliders. */
internal const val BLUR_RADIUS_DP = 8f
internal const val LENS_HEIGHT = 0.5f
internal const val LENS_AMOUNT = 0.5f
internal const val LENS_MAX_DP = 48f
internal const val SURFACE_OPACITY = 0.4f

/**
 * Resolution fraction the glass surface records and processes its backdrop at.
 *
 * A third, which is what Echo's `glassResolutionScale` comes to at this blur
 * radius. A third is nine times fewer pixels than full resolution through the
 * colour matrix, the blur and the lens shader, on as many as six surfaces at
 * once in the middle of a fold, and the blur is what hides the upscale.
 */
internal const val GLASS_RESOLUTION_SCALE = 0.33f

/**
 * The blur and resolution under [LiquidGlassMode.SAVING] (glass performance).
 * With no lens to bend what is behind it, the frost alone has to break up a
 * page's text, so it is twice the radius — and that wider blur hides a smaller
 * recording, which takes the surface from about 11% of its pixels to about 6%.
 */
internal const val FROST_BLUR_RADIUS_DP = 16f
internal const val FROST_RESOLUTION_SCALE = 0.25f

/**
 * Icon and label colour for content sitting on a glass surface.
 *
 * Glass shows whatever is behind it rather than the theme's surface colour, so
 * the usual onSurface greys have nothing dependable to sit against. Pure black
 * or white off the theme's luminance is the only tint that holds against
 * arbitrary artwork, and it is what Echo's own glass nav bar uses.
 */
@Composable
fun glassContentColor(): Color =
    if (MaterialTheme.colorScheme.surface.luminance() > 0.5f) Color.Black else Color.White

/**
 * Selected-tab indicator colour for a glass surface.
 *
 * In light theme that is the inverse of [glassContentColor], a bright lift
 * behind a dark glyph. In dark theme it is a faint white lift over the bar's
 * dark glass rather than a black scrim pressed into it — the selected tab is
 * raised out of the bar, as on iOS, not sunk.
 */
@Composable
fun glassIndicatorColor(): Color =
    if (MaterialTheme.colorScheme.surface.luminance() > 0.5f) {
        Color.White.copy(alpha = 0.5f)
    } else {
        Color.White.copy(alpha = DARK_INDICATOR_OPACITY)
    }

/** The selected tab's pill in dark theme, a step whiter than the bar. */
private const val DARK_INDICATOR_OPACITY = 0.14f

/**
 * Renders this composable as a liquid glass surface sampling [LocalAppBackdrop]:
 * vibrancy, blur and lens refraction, then a theme-adaptive surface tint (light
 * glass on light theme, dark on dark). Returns the receiver unchanged on devices
 * without RenderEffect support — callers should still gate on [isGlassSupported]
 * to fall back to the regular chrome there.
 *
 * In [LiquidGlassMode.SAVING] the lens goes and the blur frosts instead, for
 * phones that can't spare the refraction shader. The vibrancy, tint, rim and
 * shadow are the same either way.
 *
 * [shape] is restricted to [CornerBasedShape] because the backdrop's lens effect
 * throws for any other shape type.
 */
@Composable
fun Modifier.liquidGlass(
    shape: CornerBasedShape,
    /** Drawn over the glass in place of the theme's default tint, when set. */
    surfaceTint: Color? = null,
): Modifier {
    if (!isGlassSupported()) return this
    val glassPerformance = LocalLiquidGlassMode.current == LiquidGlassMode.SAVING
    val backdrop = LocalAppBackdrop.current
    val exportedBackdrop = LocalGlassExport.current
    val density = LocalDensity.current
    val resolutionScale = if (glassPerformance) FROST_RESOLUTION_SCALE else GLASS_RESOLUTION_SCALE
    val blurRadiusDp = if (glassPerformance) FROST_BLUR_RADIUS_DP else BLUR_RADIUS_DP
    val blurPx = with(density) { blurRadiusDp.dp.toPx() } * resolutionScale
    val lensHeightPx = with(density) { (LENS_HEIGHT * LENS_MAX_DP).dp.toPx() } * resolutionScale
    val lensAmountPx = with(density) { (LENS_AMOUNT * LENS_MAX_DP).dp.toPx() } * resolutionScale
    val themeTint = if (MaterialTheme.colorScheme.surface.luminance() > 0.5f) {
        Color(0xFFFAFAFA)
    } else {
        Color(0xFF121212)
    }
    val surfaceTintColor = surfaceTint ?: themeTint.copy(alpha = SURFACE_OPACITY)

    return drawBackdrop(
        backdrop = backdrop,
        shape = { shape },
        effects = {
            colorControls(saturation = 1.5f)
            blur(blurPx)
            if (!glassPerformance && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                lens(
                    refractionHeight = lensHeightPx,
                    refractionAmount = lensAmountPx,
                    depthEffect = true,
                    chromaticAberration = true,
                )
            }
        },
        highlight = { Highlight.Default },
        shadow = { Shadow.Default },
        onDrawSurface = {
            drawRect(color = surfaceTintColor, size = size)
        },
        exportedBackdrop = exportedBackdrop,
        backdropScale = resolutionScale,
    )
}
