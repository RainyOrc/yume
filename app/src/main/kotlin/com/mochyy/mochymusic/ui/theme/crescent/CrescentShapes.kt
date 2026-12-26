package com.mochyy.mochymusic.ui.theme.crescent

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mochyy.mochymusic.ui.component.crescent.ContinuousCornerShape
import com.mochyy.mochymusic.ui.component.crescent.SquirclePillShape

object CrescentRadius {
    val controlS = 10.dp
    val control = 12.dp
    val card = 16.dp
    val hero = 20.dp
    val artwork = 24.dp
    val sheet = 28.dp
}

@Immutable
class CrescentShapes(
    val controlS: CornerBasedShape,
    val control: CornerBasedShape,
    val card: CornerBasedShape,
    val hero: CornerBasedShape,
    val artwork: CornerBasedShape,
    val sheet: CornerBasedShape,
    val capsule: CornerBasedShape,
)

private val SquareShape = RoundedCornerShape(0.dp)

/** Resolves Crescent shapes; [square] comes from LookShapes.square and squares every surface. */
fun resolveCrescentShapes(square: Boolean = false): CrescentShapes {
    if (square) {
        return CrescentShapes(
            controlS = SquareShape,
            control = SquareShape,
            card = SquareShape,
            hero = SquareShape,
            artwork = SquareShape,
            sheet = SquareShape,
            capsule = SquareShape,
        )
    }
    return CrescentShapes(
        controlS = ContinuousCornerShape(CornerSize(CrescentRadius.controlS)),
        control = ContinuousCornerShape(CornerSize(CrescentRadius.control)),
        card = ContinuousCornerShape(CornerSize(CrescentRadius.card)),
        hero = ContinuousCornerShape(CornerSize(CrescentRadius.hero)),
        artwork = ContinuousCornerShape(CornerSize(CrescentRadius.artwork)),
        sheet = ContinuousCornerShape(
            CornerSize(CrescentRadius.sheet),
            CornerSize(CrescentRadius.sheet),
            CornerSize(0.dp),
            CornerSize(0.dp),
        ),
        capsule = SquirclePillShape(),
    )
}

@Immutable
data class CrescentSpacing(
    val unit: Dp = 4.dp,
    val gutter: Dp = 20.dp,
    val sectionGap: Dp = 28.dp,
    val titleToContent: Dp = 12.dp,
    val groupPadding: Dp = 16.dp,
    val shelfGap: Dp = 14.dp,
    val listGap: Dp = 12.dp,
    val chipGap: Dp = 8.dp,
    val row: Dp = 56.dp,
    val rowTextOnly: Dp = 52.dp,
    val rowCover: Dp = 48.dp,
    val touchMin: Dp = 48.dp,
    val navGutter: Dp = 19.dp,
    val shelfCardWidth: Dp = 150.dp,
    val keepListeningWidth: Dp = 160.dp,
    val keepListeningWide: Dp = 184.dp,
    val topPickMax: Dp = 280.dp,
    val topPickWideMax: Dp = 360.dp,
    val topPickWidthFraction: Float = 0.60f,
    val topPickWideFraction: Float = 0.74f,
    val homeFeedMaxWidth: Dp = 1200.dp,
)

val CrescentSpacingTokens = CrescentSpacing()

fun crescentMaterialShapes(shapes: CrescentShapes): Shapes = Shapes(
    extraSmall = shapes.controlS,
    small = shapes.control,
    medium = shapes.card,
    large = shapes.hero,
    extraLarge = shapes.sheet,
)
