package com.mochyy.mochymusic.ui.theme.crescent

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Test

class CrescentThemeMappingTest {
    @Test fun darkSchemeMapsEveryRole() {
        val colors = resolveCrescentColors()
        val scheme = crescentColorScheme(colors)

        assertEquals(colors.accent, scheme.primary)
        assertEquals(colors.accentInk, scheme.onPrimary)
        assertEquals(colors.accentSoft, scheme.primaryContainer)
        assertEquals(colors.labelPrimary, scheme.onPrimaryContainer)
        assertEquals(colors.accentPressed, scheme.inversePrimary)

        assertEquals(colors.labelSecondary, scheme.secondary)
        assertEquals(colors.bgBase, scheme.onSecondary)
        assertEquals(colors.surface2, scheme.secondaryContainer)
        assertEquals(colors.labelPrimary, scheme.onSecondaryContainer)

        assertEquals(colors.accent, scheme.tertiary)
        assertEquals(colors.accentInk, scheme.onTertiary)
        assertEquals(colors.surface3, scheme.tertiaryContainer)
        assertEquals(colors.labelPrimary, scheme.onTertiaryContainer)

        assertEquals(colors.bgBase, scheme.background)
        assertEquals(colors.labelPrimary, scheme.onBackground)
        assertEquals(colors.bgBase, scheme.surface)
        assertEquals(colors.labelPrimary, scheme.onSurface)
        assertEquals(colors.surface1, scheme.surfaceVariant)
        assertEquals(colors.labelSecondary, scheme.onSurfaceVariant)
        assertEquals(colors.bgBase, scheme.surfaceTint)

        assertEquals(colors.bgBase, scheme.surfaceContainerLowest)
        assertEquals(colors.surface1, scheme.surfaceContainerLow)
        assertEquals(colors.surface1, scheme.surfaceContainer)
        assertEquals(colors.surface2, scheme.surfaceContainerHigh)
        assertEquals(colors.surface3, scheme.surfaceContainerHighest)
        assertEquals(colors.surface3, scheme.surfaceBright)
        assertEquals(colors.bgBase, scheme.surfaceDim)

        assertEquals(colors.labelPrimary, scheme.inverseSurface)
        assertEquals(colors.bgBase, scheme.inverseOnSurface)

        assertEquals(colors.danger, scheme.error)
        assertEquals(colors.accentInk, scheme.onError)
        assertEquals(colors.danger.copy(alpha = 0.16f), scheme.errorContainer)
        assertEquals(colors.danger, scheme.onErrorContainer)

        assertEquals(colors.separatorStrong, scheme.outline)
        assertEquals(colors.separator, scheme.outlineVariant)
        assertEquals(colors.scrim, scheme.scrim)
    }

    @Test fun pureBlackSchemeUsesPureBlackSurfaces() {
        val scheme = crescentColorScheme(resolveCrescentColors(pureBlack = true))

        assertEquals(Color.Black, scheme.background)
        assertEquals(Color.Black, scheme.surface)
        assertEquals(Color(0xFF0D0D0E), scheme.surfaceContainer)
        assertEquals(Color(0xFF18181A), scheme.surfaceContainerHigh)
        assertEquals(Color(0xFF242427), scheme.surfaceContainerHighest)
    }

    @Test fun lookOverridesPropagateThroughTheScheme() {
        val colors = resolveCrescentColors(
            overrides = CrescentColorOverrides(
                background = Color(0xFF102030),
                accent = Color(0xFF336699),
            ),
        )
        val scheme = crescentColorScheme(colors)

        assertEquals(Color(0xFF336699), scheme.primary)
        assertEquals(Color(0xFF102030), scheme.background)
        assertEquals(Color(0xFF102030), scheme.surfaceTint)
        assertEquals(Color(0xFF102030), scheme.onPrimary)
    }

    @Test fun highContrastKeepsSecondaryInkWhiteAtEightyTwoPercent() {
        val scheme = crescentColorScheme(resolveCrescentColors(highContrast = true))

        assertEquals(Color.White.copy(alpha = 0.82f), scheme.onSurfaceVariant)
    }

    @Test fun mappingIsDeterministic() {
        val colors = resolveCrescentColors()

        // Material 3 ColorScheme has no structural equals, so compare every mapped role.
        fun fields(scheme: ColorScheme): List<Color> = listOf(
            scheme.primary, scheme.onPrimary, scheme.primaryContainer, scheme.onPrimaryContainer,
            scheme.inversePrimary, scheme.secondary, scheme.onSecondary, scheme.secondaryContainer,
            scheme.onSecondaryContainer, scheme.tertiary, scheme.onTertiary, scheme.tertiaryContainer,
            scheme.onTertiaryContainer, scheme.background, scheme.onBackground, scheme.surface,
            scheme.onSurface, scheme.surfaceVariant, scheme.onSurfaceVariant, scheme.surfaceTint,
            scheme.inverseSurface, scheme.inverseOnSurface, scheme.error, scheme.onError,
            scheme.errorContainer, scheme.onErrorContainer, scheme.outline, scheme.outlineVariant,
            scheme.scrim, scheme.surfaceBright, scheme.surfaceContainer,
            scheme.surfaceContainerHigh, scheme.surfaceContainerHighest, scheme.surfaceContainerLow,
            scheme.surfaceContainerLowest, scheme.surfaceDim,
        )

        assertEquals(fields(crescentColorScheme(colors)), fields(crescentColorScheme(colors)))
    }
}
