// Theme.kt

package com.mochyy.mochymusic.ui.theme

import android.graphics.Bitmap
import androidx.compose.foundation.LocalIndication
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.SaverScope
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.palette.graphics.Palette
import com.materialkolor.score.Score
import com.mochyy.mochymusic.modules.skin.ActiveSkin
import com.mochyy.mochymusic.ui.component.FlickerTap
import com.mochyy.mochymusic.ui.theme.crescent.CrescentColorOverrides
import com.mochyy.mochymusic.ui.theme.crescent.CrescentMotion
import com.mochyy.mochymusic.ui.theme.crescent.CrescentSpacingTokens
import com.mochyy.mochymusic.ui.theme.crescent.ProvideCrescentTheme
import com.mochyy.mochymusic.ui.theme.crescent.crescentColorScheme
import com.mochyy.mochymusic.ui.theme.crescent.crescentMaterialShapes
import com.mochyy.mochymusic.ui.theme.crescent.crescentTypography
import com.mochyy.mochymusic.ui.theme.crescent.reducedMotionEnabled
import com.mochyy.mochymusic.ui.theme.crescent.rememberHighTextContrast
import com.mochyy.mochymusic.ui.theme.crescent.resolveCrescentColors
import com.mochyy.mochymusic.ui.theme.crescent.resolveCrescentShapes
import com.mochyy.mochymusic.ui.theme.crescent.toMaterialTypography
import com.mochyy.mochymusic.ui.utils.AppMotion

val DefaultThemeColor = Color(0xFF8E8E8E)

// mochy renders dark only, the light palette was never finished since large parts of the ui hardcode white text and dark glass so on a light mode phone the app looked broken rather than light, pinned here as one switch instead of being decided at every call site
const val ForceDarkTheme = true

@Composable
fun MochyTheme(
    darkTheme: Boolean = ForceDarkTheme,
    pureBlack: Boolean = false,
    content: @Composable () -> Unit,
) {
    val look = ActiveSkin.theme
    val highContrast by rememberHighTextContrast()
    val overrides = CrescentColorOverrides(
        background = LookTheme.background,
        surface = LookTheme.surface,
        ink = LookTheme.ink,
        muted = LookTheme.muted,
        accent = LookTheme.accent,
        line = LookTheme.line,
    )
    val colors = remember(darkTheme, pureBlack, highContrast, overrides) {
        resolveCrescentColors(
            highContrast = highContrast,
            pureBlack = pureBlack,
            overrides = overrides,
            light = if (ForceDarkTheme) false else !darkTheme,
        )
    }
    val colorScheme = remember(colors) { crescentColorScheme(colors) }
    val resolvedFonts = AppFonts.resolvedFonts()
    val crescentType = remember(resolvedFonts) { crescentTypography(resolvedFonts) }
    val typography = remember(crescentType) { crescentType.toMaterialTypography() }
    val shapes = remember(LookShapes.square) { resolveCrescentShapes(square = LookShapes.square) }
    val materialShapes = remember(shapes) { crescentMaterialShapes(shapes) }
    val reduced = reducedMotionEnabled(
        appMotionEnabled = AppMotion.enabled,
        systemScaleZero = AppMotion.systemScaleZero,
        flickerMotion = LookTheme.flickerMotion,
        glitchMotion = LookTheme.glitchMotion,
    )
    val motion = remember(reduced) { CrescentMotion(reduced = reduced) }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        shapes = materialShapes,
    ) {
        ProvideCrescentTheme(
            colors = colors,
            type = crescentType,
            shapes = shapes,
            motion = motion,
            spacing = CrescentSpacingTokens,
        ) {
            // material put its ripple here; a theme that flickers taps puts its flash on every plain tap instead
            if (look?.flickerPress == true) {
                CompositionLocalProvider(LocalIndication provides FlickerTap) {
                    ProvideTextStyle(value = typography.bodyLarge, content = content)
                }
            } else {
                ProvideTextStyle(
                    value = typography.bodyLarge,
                    content = content
                )
            }
        }
    }
}

fun Bitmap.extractThemeColor(): Color {
    val colorsToPopulation = Palette.from(this)
        .maximumColorCount(8)
        .generate()
        .swatches
        .associate { it.rgb to it.population }
    val rankedColors = Score.score(colorsToPopulation)
    return Color(rankedColors.first())
}

fun Bitmap.extractGradientColors(): List<Color> {
    val extractedColors = Palette.from(this)
        .maximumColorCount(64)
        .generate()
        .swatches
        .associate { it.rgb to it.population }

    val orderedColors = Score.score(extractedColors, 2, 0xff4285f4.toInt(), true)
        .sortedByDescending { Color(it).luminance() }

    return if (orderedColors.size >= 2)
        listOf(Color(orderedColors[0]), Color(orderedColors[1]))
    else
        listOf(Color(0xFF595959), Color(0xFF0D0D0D))
}

fun ColorScheme.pureBlack(apply: Boolean) =
    if (apply) copy(
        surface = Color.Black,
        background = Color.Black
    ) else this

val ColorSaver = object : Saver<Color, Int> {
    override fun restore(value: Int): Color = Color(value)
    override fun SaverScope.save(value: Color): Int = value.toArgb()
}
