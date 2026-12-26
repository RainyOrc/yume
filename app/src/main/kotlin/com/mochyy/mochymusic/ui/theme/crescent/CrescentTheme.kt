package com.mochyy.mochymusic.ui.theme.crescent

import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

val LocalCrescentColors = staticCompositionLocalOf { resolveCrescentColors() }
val LocalCrescentType = staticCompositionLocalOf<CrescentTypography> {
    error("No CrescentTheme typography provided")
}
val LocalCrescentShapes = staticCompositionLocalOf { resolveCrescentShapes() }
val LocalCrescentMotion = staticCompositionLocalOf { CrescentMotion() }
val LocalCrescentSpacing = staticCompositionLocalOf { CrescentSpacingTokens }

object CrescentTheme {
    val colors: CrescentColors
        @Composable
        @ReadOnlyComposable
        get() = LocalCrescentColors.current

    val type: CrescentTypography
        @Composable
        @ReadOnlyComposable
        get() = LocalCrescentType.current

    val shapes: CrescentShapes
        @Composable
        @ReadOnlyComposable
        get() = LocalCrescentShapes.current

    val motion: CrescentMotion
        @Composable
        @ReadOnlyComposable
        get() = LocalCrescentMotion.current

    val spacing: CrescentSpacing
        @Composable
        @ReadOnlyComposable
        get() = LocalCrescentSpacing.current
}

@Composable
fun ProvideCrescentTheme(
    colors: CrescentColors,
    type: CrescentTypography,
    shapes: CrescentShapes,
    motion: CrescentMotion,
    spacing: CrescentSpacing = CrescentSpacingTokens,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalCrescentColors provides colors,
        LocalCrescentType provides type,
        LocalCrescentShapes provides shapes,
        LocalCrescentMotion provides motion,
        LocalCrescentSpacing provides spacing,
        content = content,
    )
}

fun crescentColorScheme(colors: CrescentColors): ColorScheme = darkColorScheme(
    primary = colors.accent,
    onPrimary = colors.accentInk,
    primaryContainer = colors.accentSoft,
    onPrimaryContainer = colors.labelPrimary,
    inversePrimary = colors.accentPressed,
    secondary = colors.labelSecondary,
    onSecondary = colors.bgBase,
    secondaryContainer = colors.surface2,
    onSecondaryContainer = colors.labelPrimary,
    tertiary = colors.accent,
    onTertiary = colors.accentInk,
    tertiaryContainer = colors.surface3,
    onTertiaryContainer = colors.labelPrimary,
    background = colors.bgBase,
    onBackground = colors.labelPrimary,
    surface = colors.bgBase,
    onSurface = colors.labelPrimary,
    surfaceVariant = colors.surface1,
    onSurfaceVariant = colors.labelSecondary,
    surfaceTint = colors.bgBase,
    surfaceContainerLowest = colors.bgBase,
    surfaceContainerLow = colors.surface1,
    surfaceContainer = colors.surface1,
    surfaceContainerHigh = colors.surface2,
    surfaceContainerHighest = colors.surface3,
    surfaceBright = colors.surface3,
    surfaceDim = colors.bgBase,
    inverseSurface = colors.labelPrimary,
    inverseOnSurface = colors.bgBase,
    error = colors.danger,
    onError = colors.accentInk,
    errorContainer = colors.danger.copy(alpha = 0.16f),
    onErrorContainer = colors.danger,
    outline = colors.separatorStrong,
    outlineVariant = colors.separator,
    scrim = colors.scrim,
)

@Composable
fun rememberHighTextContrast(): State<Boolean> {
    val context = LocalContext.current

    fun read(): Boolean = runCatching {
        Settings.Secure.getInt(context.contentResolver, HighTextContrastKey, 0) == 1
    }.getOrDefault(false)

    val state = remember { mutableStateOf(read()) }
    DisposableEffect(context) {
        val resolver = context.contentResolver
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                state.value = read()
            }
        }
        state.value = read()
        resolver.registerContentObserver(
            Settings.Secure.getUriFor(HighTextContrastKey),
            false,
            observer,
        )
        onDispose {
            resolver.unregisterContentObserver(observer)
        }
    }
    return state
}
