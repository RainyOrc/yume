package com.mochyy.mochymusic.ui.component.crescent

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.mochyy.mochymusic.constants.DisableBlurKey
import com.mochyy.mochymusic.ui.component.LocalLiquidGlassMode
import com.mochyy.mochymusic.ui.component.LiquidGlassMode
import com.mochyy.mochymusic.ui.component.liquidGlass
import com.mochyy.mochymusic.ui.theme.LookTheme
import com.mochyy.mochymusic.ui.theme.crescent.CrescentTheme
import com.mochyy.mochymusic.utils.rememberPreference

/**
 * F0 glass surface contract.
 *
 * Resolves to Regular, Clear, Saving or Fallback. Glass never carries the
 * theme's warm tint; the tint colour is always [GlassTintArgb]. Never wrap content cards,
 * rows or dialogs in this surface. Callers pass [backdropLuminance] in 0f..1f;
 * live backdrop luminance sampling (at most [GlassLuminanceSamplesPerSecond]
 * times per second), Regular-to-Clear 24dp hysteresis and the 200ms crossfade
 * are F1 concerns.
 */
@Composable
fun GlassSurface(
    variant: GlassVariant,
    shape: CornerBasedShape,
    modifier: Modifier = Modifier,
    backdropLuminance: Float = 0f,
    content: @Composable BoxScope.() -> Unit,
) {
    val (disableBlur) = rememberPreference(DisableBlurKey, defaultValue = false)
    val saving = LocalLiquidGlassMode.current == LiquidGlassMode.SAVING
    val resolved = resolveGlassVariant(
        requested = variant,
        sdkInt = Build.VERSION.SDK_INT,
        blurAllowed = !disableBlur && !LookTheme.noBlur,
        saving = saving,
    )

    val surfaceModifier = if (resolved == GlassVariant.Fallback) {
        Modifier
            .background(CrescentTheme.colors.surface1.copy(alpha = GlassFallbackAlpha), shape)
            .border(
                GlassRimWidthDp.dp,
                Color.White.copy(alpha = GlassRimAlpha),
                shape,
            )
    } else {
        val glass = Modifier.liquidGlass(
            shape = shape,
            surfaceTint = Color(GlassTintArgb).copy(alpha = glassTintAlpha(resolved)),
        )
        val dim = glassDimAlpha(resolved, backdropLuminance)
        if (dim > 0f) {
            glass.background(Color.Black.copy(alpha = dim), shape)
        } else {
            glass
        }
    }

    Box(modifier = modifier.then(surfaceModifier), content = content)
}
