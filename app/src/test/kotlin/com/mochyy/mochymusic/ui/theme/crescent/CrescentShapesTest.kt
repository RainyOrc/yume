package com.mochyy.mochymusic.ui.theme.crescent

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.mochyy.mochymusic.ui.component.crescent.ContinuousCornerShape
import com.mochyy.mochymusic.ui.component.crescent.CrescentCornerSmoothing
import com.mochyy.mochymusic.ui.component.crescent.SquirclePillExponent
import com.mochyy.mochymusic.ui.component.crescent.SquirclePillShape
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CrescentShapesTest {
    private fun CornerBasedShape.outline(
        width: Float,
        height: Float,
        direction: LayoutDirection = LayoutDirection.Ltr,
    ): Outline = createOutline(Size(width, height), direction, Density(1f))

    @Test fun constantsMatchSpec() {
        assertEquals(0.607f, CrescentCornerSmoothing, 0.0001f)
        assertEquals(2.1f, SquirclePillExponent, 0.0001f)
        assertEquals(10.dp, CrescentRadius.controlS)
        assertEquals(12.dp, CrescentRadius.control)
        assertEquals(16.dp, CrescentRadius.card)
        assertEquals(20.dp, CrescentRadius.hero)
        assertEquals(24.dp, CrescentRadius.artwork)
        assertEquals(28.dp, CrescentRadius.sheet)
    }

    @Test fun spacingDefaultsMatchSpec() {
        val s = CrescentSpacingTokens
        assertEquals(4.dp, s.unit)
        assertEquals(20.dp, s.gutter)
        assertEquals(28.dp, s.sectionGap)
        assertEquals(12.dp, s.titleToContent)
        assertEquals(16.dp, s.groupPadding)
        assertEquals(14.dp, s.shelfGap)
        assertEquals(12.dp, s.listGap)
        assertEquals(8.dp, s.chipGap)
        assertEquals(56.dp, s.row)
        assertEquals(52.dp, s.rowTextOnly)
        assertEquals(48.dp, s.rowCover)
        assertEquals(48.dp, s.touchMin)
        assertEquals(19.dp, s.navGutter)
        assertEquals(150.dp, s.shelfCardWidth)
        assertEquals(160.dp, s.keepListeningWidth)
        assertEquals(184.dp, s.keepListeningWide)
        assertEquals(280.dp, s.topPickMax)
        assertEquals(360.dp, s.topPickWideMax)
        assertEquals(0.60f, s.topPickWidthFraction, 0.0001f)
        assertEquals(0.74f, s.topPickWideFraction, 0.0001f)
        assertEquals(1200.dp, s.homeFeedMaxWidth)
    }

    @Test fun roundedModeUsesContinuousCornersSheetTopOnlyAndSquircleCapsule() {
        val shapes = resolveCrescentShapes(false)
        assertTrue(shapes.controlS is ContinuousCornerShape)
        assertTrue(shapes.control is ContinuousCornerShape)
        assertTrue(shapes.card is ContinuousCornerShape)
        assertTrue(shapes.hero is ContinuousCornerShape)
        assertTrue(shapes.artwork is ContinuousCornerShape)
        assertTrue(shapes.sheet is ContinuousCornerShape)
        assertTrue(shapes.capsule is SquirclePillShape)

        assertEquals(CornerSize(CrescentRadius.sheet), shapes.sheet.topStart)
        assertEquals(CornerSize(CrescentRadius.sheet), shapes.sheet.topEnd)
        assertEquals(CornerSize(0.dp), shapes.sheet.bottomEnd)
        assertEquals(CornerSize(0.dp), shapes.sheet.bottomStart)

        val copied = shapes.capsule.copy(
            CornerSize(3.dp), CornerSize(3.dp), CornerSize(3.dp), CornerSize(3.dp),
        )
        assertTrue(copied is SquirclePillShape)
        assertEquals(2.1f, (copied as SquirclePillShape).exponent, 0.0001f)

        for (shape in listOf(
            shapes.controlS, shapes.control, shapes.card, shapes.hero,
            shapes.artwork, shapes.sheet, shapes.capsule,
        )) {
            assertTrue(shape is CornerBasedShape)
        }
    }

    @Test fun squareModeReturnsZeroRoundedRectangleForAllShapes() {
        val shapes = resolveCrescentShapes(true)
        val zero = RoundedCornerShape(0.dp)
        for (shape in listOf(
            shapes.controlS, shapes.control, shapes.card, shapes.hero,
            shapes.artwork, shapes.sheet, shapes.capsule,
        )) {
            assertEquals(zero, shape)
            val outline = (shape as CornerBasedShape).outline(120f, 80f)
            assertTrue(outline is Outline.Rectangle)
        }
    }

    @Test fun continuousCornerBoundsMatchSize() {
        val outline = ContinuousCornerShape(CornerSize(16.dp)).outline(100f, 100f)
        assertTrue(outline is Outline.Generic)
        val bounds = (outline as Outline.Generic).path.getBounds()
        assertEquals(0f, bounds.left, 0.5f)
        assertEquals(0f, bounds.top, 0.5f)
        assertEquals(100f, bounds.right, 0.5f)
        assertEquals(100f, bounds.bottom, 0.5f)
    }

    @Test fun continuousCornerClampsRadiusToHalfHeightAndAcceptsZero() {
        val clamped = ContinuousCornerShape(CornerSize(16.dp)).outline(40f, 20f)
        assertTrue(clamped is Outline.Generic)
        val zero = ContinuousCornerShape(CornerSize(0.dp)).outline(40f, 20f)
        assertTrue(zero is Outline.Rectangle)
    }

    @Test fun squirclePillBoundsMatchSizeAndZeroSizeIsRectangle() {
        val outline = SquirclePillShape().outline(100f, 50f)
        assertTrue(outline is Outline.Generic)
        val bounds = (outline as Outline.Generic).path.getBounds()
        assertEquals(100f, bounds.width, 0.5f)
        assertEquals(50f, bounds.height, 0.5f)
        assertEquals(0f, bounds.left, 0.5f)
        assertEquals(0f, bounds.top, 0.5f)

        val zero = SquirclePillShape().outline(0f, 0f)
        assertTrue(zero is Outline.Rectangle)
    }

    @Test fun materialShapesMapToCrescentRadii() {
        val rounded = resolveCrescentShapes(false)
        val m = crescentMaterialShapes(rounded)
        assertEquals(rounded.controlS, m.extraSmall)
        assertEquals(rounded.control, m.small)
        assertEquals(rounded.card, m.medium)
        assertEquals(rounded.hero, m.large)
        assertEquals(rounded.sheet, m.extraLarge)

        val square = crescentMaterialShapes(resolveCrescentShapes(true))
        val zero = RoundedCornerShape(0.dp)
        assertEquals(zero, square.extraSmall)
        assertEquals(zero, square.small)
        assertEquals(zero, square.medium)
        assertEquals(zero, square.large)
        assertEquals(zero, square.extraLarge)
    }
}
