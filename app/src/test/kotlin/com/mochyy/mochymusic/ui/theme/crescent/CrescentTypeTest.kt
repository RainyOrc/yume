package com.mochyy.mochymusic.ui.theme.crescent

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.mochyy.mochymusic.ui.theme.FontCapabilities
import com.mochyy.mochymusic.ui.theme.FontRole
import com.mochyy.mochymusic.ui.theme.ResolvedFonts
import com.mochyy.mochymusic.ui.theme.ResolvedRoleFont
import com.mochyy.mochymusic.ui.theme.RoleWeight
import com.mochyy.mochymusic.ui.theme.appTypography
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CrescentTypeTest {
    private val headingFamily = FontFamily.Serif
    private val subheadingFamily = FontFamily.Monospace
    private val globalFamily = FontFamily.SansSerif

    private fun resolved(
        heading: FontFamily = headingFamily,
        subheading: FontFamily = subheadingFamily,
        global: FontFamily = globalFamily,
    ): ResolvedFonts {
        fun role(family: FontFamily) = ResolvedRoleFont(
            fontId = "test",
            family = family,
            weight = RoleWeight.AUTO,
            capabilities = FontCapabilities(),
        )
        return ResolvedFonts(
            heading = role(heading),
            subheading = role(subheading),
            global = role(global),
        )
    }

    private data class Row(
        val name: String,
        val style: TextStyle,
        val role: FontRole,
        val size: Float,
        val line: Float,
        val weight: Int,
        val tracking: Float,
    )

    private fun rows(type: CrescentTypography): List<Row> = listOf(
        Row("editorial", type.editorial, FontRole.HEADING, 36f, 40f, 700, -0.3f),
        Row("display", type.display, FontRole.HEADING, 34f, 40f, 700, -0.4f),
        Row("title1", type.title1, FontRole.HEADING, 28f, 34f, 700, -0.3f),
        Row("title2", type.title2, FontRole.HEADING, 22f, 28f, 700, -0.25f),
        Row("title3", type.title3, FontRole.HEADING, 20f, 26f, 600, -0.2f),
        Row("headline", type.headline, FontRole.HEADING, 17f, 22f, 600, -0.1f),
        Row("body", type.body, FontRole.GLOBAL, 16f, 22f, 400, 0.1f),
        Row("rowTitle", type.rowTitle, FontRole.SUBHEADING, 15f, 20f, 500, 0.05f),
        Row("callout", type.callout, FontRole.GLOBAL, 15f, 20f, 400, 0.1f),
        Row("subhead", type.subhead, FontRole.SUBHEADING, 14f, 19f, 500, 0.15f),
        Row("footnote", type.footnote, FontRole.GLOBAL, 13f, 18f, 400, 0.2f),
        Row("caption", type.caption, FontRole.SUBHEADING, 12f, 16f, 500, 0.25f),
        Row("label", type.label, FontRole.SUBHEADING, 11f, 14f, 600, 0.35f),
        Row("tabLabel", type.tabLabel, FontRole.SUBHEADING, 10f, 12f, 600, 0.5f),
        Row("timecode", type.timecode, FontRole.GLOBAL, 11f, 14f, 500, 0.4f),
    )

    @Test fun allFifteenRolesMatchTheStyleTable() {
        val fonts = resolved()
        val type = crescentTypography(fonts)
        for (row in rows(type)) {
            assertEquals("${row.name} fontSize", row.size, row.style.fontSize.value, 0.001f)
            assertEquals("${row.name} lineHeight", row.line, row.style.lineHeight.value, 0.001f)
            assertEquals("${row.name} fontWeight", FontWeight(row.weight), row.style.fontWeight)
            assertEquals("${row.name} letterSpacing", row.tracking, row.style.letterSpacing.value, 0.001f)
            assertEquals("${row.name} fontFamily", fonts.forRole(row.role).family, row.style.fontFamily)
        }
    }

    @Test fun roleFontsOverrideOnlyTheFamily() {
        val fonts = resolved()
        val type = crescentTypography(fonts)
        assertEquals(headingFamily, type.display.fontFamily)
        assertEquals(headingFamily, type.editorial.fontFamily)
        assertEquals(subheadingFamily, type.rowTitle.fontFamily)
        assertEquals(globalFamily, type.body.fontFamily)

        val defaults = crescentTypography(resolved(FontFamily.Default, FontFamily.Default, FontFamily.Default))
        for (row in rows(type)) {
            val baseline = rows(defaults).first { it.name == row.name }.style
            assertEquals("${row.name} weight stays table value", baseline.fontWeight, row.style.fontWeight)
            assertEquals("${row.name} tracking stays table value", baseline.letterSpacing, row.style.letterSpacing)
        }
    }

    @Test fun noResidualGlobalSemiBoldOrNegativeTracking() {
        val material = crescentTypography(resolved()).toMaterialTypography()
        assertEquals(FontWeight.Normal, material.bodyLarge.fontWeight)
        assertEquals(0.1.sp, material.bodyLarge.letterSpacing)
        val all = listOf(
            material.displayLarge, material.displayMedium, material.displaySmall,
            material.headlineLarge, material.headlineMedium, material.headlineSmall,
            material.titleLarge, material.titleMedium, material.titleSmall,
            material.bodyLarge, material.bodyMedium, material.bodySmall,
            material.labelLarge, material.labelMedium, material.labelSmall,
        )
        for (style in all) {
            assertTrue(
                "letterSpacing ${style.letterSpacing} must not be below -0.5sp",
                style.letterSpacing >= (-0.5).sp,
            )
        }
    }

    @Test fun smallTextIsNeverBold() {
        val type = crescentTypography(resolved())
        val small = listOf(
            type.headline, type.body, type.rowTitle, type.callout, type.subhead,
            type.footnote, type.caption, type.label, type.tabLabel, type.timecode,
        )
        for (style in small) {
            assertTrue(style.fontWeight!! <= FontWeight.SemiBold)
        }
    }

    @Test fun materialMappingUsesCrescentStyles() {
        val type = crescentTypography(resolved())
        val m = type.toMaterialTypography()
        assertEquals(type.editorial, m.displayLarge)
        assertEquals(type.display, m.displayMedium)
        assertEquals(type.title1, m.displaySmall)
        assertEquals(type.title2, m.headlineLarge)
        assertEquals(type.title3, m.headlineMedium)
        assertEquals(type.headline, m.headlineSmall)
        assertEquals(type.title2, m.titleLarge)
        assertEquals(type.headline, m.titleMedium)
        assertEquals(type.subhead, m.titleSmall)
        assertEquals(type.body, m.bodyLarge)
        assertEquals(type.callout, m.bodyMedium)
        assertEquals(type.footnote, m.bodySmall)
        assertEquals(type.subhead, m.labelLarge)
        assertEquals(type.caption, m.labelMedium)
        assertEquals(type.label, m.labelSmall)
    }

    @Test fun publicSingleFamilyMappingStillWorks() {
        val material = appTypography(FontFamily.Cursive)
        assertEquals(FontFamily.Cursive, material.bodyLarge.fontFamily)
        assertEquals(22.sp, material.titleLarge.fontSize)
    }
}
