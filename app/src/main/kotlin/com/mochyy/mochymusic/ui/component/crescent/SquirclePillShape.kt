// Ported from BitChord (https://github.com/TeamBitChord/BitChord), GPL-3.0.
// Original: sharedUi/src/jvmSharedMain/kotlin/com/music/bitchord/ui/components/SquirclePillShape.kt. Modified for Yume Crescent.

package com.mochyy.mochymusic.ui.component.crescent

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.toRect
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.LayoutDirection
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

/**
 * A pill cut as a fully rounded squircle, the way Liquid Glass draws its capsules.
 *
 * Fully rounded like a capsule — each end spans the whole height and reaches in
 * half of it, with no straight run — but each quarter of an end is a
 * superellipse, `|x|ⁿ + |y|ⁿ = 1`, rather than a circle. Past `n = 2` the
 * shoulders sit fuller than a semicircle's and the curve meets the straight
 * edges with no jump in curvature, which is what makes it a squircle; well past
 * it the ends square off into a rounded rectangle. [exponent] is that `n`.
 *
 * Neither way of getting there from [ContinuousCornerShape] worked: at half the
 * height its ramps only soften the shoulders, just inside the semicircle, so it
 * read as a plain capsule; and a radius small enough for the ramps to fit the
 * ends squared them off.
 *
 * A [CornerBasedShape] of half the height, so the backdrop's lens, which reads
 * corner radii off one, takes it for the capsule it nearly is.
 */
class SquirclePillShape(val exponent: Float = SquirclePillExponent) :
    CornerBasedShape(CornerSize(50), CornerSize(50), CornerSize(50), CornerSize(50)) {

    /** Always fully rounded, whatever corners are asked for. */
    override fun copy(
        topStart: CornerSize,
        topEnd: CornerSize,
        bottomEnd: CornerSize,
        bottomStart: CornerSize,
    ): CornerBasedShape = SquirclePillShape(exponent)

    override fun createOutline(
        size: Size,
        topStart: Float,
        topEnd: Float,
        bottomEnd: Float,
        bottomStart: Float,
        layoutDirection: LayoutDirection,
    ): Outline {
        val points = squirclePillOutlinePoints(size, exponent)
        if (points.isEmpty()) return Outline.Rectangle(size.toRect())
        val path = Path()
        path.moveTo(points.first().x, points.first().y)
        for (i in 1 until points.size) {
            val point = points[i]
            path.lineTo(point.x, point.y)
        }
        path.close()
        return Outline.Generic(path)
    }

    override fun equals(other: Any?): Boolean = other is SquirclePillShape && other.exponent == exponent

    override fun hashCode(): Int = exponent.hashCode()

    override fun toString(): String = "SquirclePillShape(exponent = $exponent)"
}

/**
 * The closed outline of a [SquirclePillShape] as plain coordinates, clockwise
 * from the top edge; empty when the pill has no area. Kept off [Path] so the
 * geometry can be checked on the JVM, where Android's Path is only a stub.
 */
internal fun squirclePillOutlinePoints(size: Size, exponent: Float): List<Offset> {
    val r = size.minDimension / 2f
    if (r <= 0f) return emptyList()
    val w = size.width
    val h = size.height
    val points = ArrayList<Offset>()
    // Clockwise from the top edge; each quarter centred `r` in from its corner.
    points += Offset(r, 0f)
    points += Offset(w - r, 0f)
    points.addQuarter(w - r, r, 1f, -1f, r, exponent, towardEdge = false)
    points += Offset(w, h - r)
    points.addQuarter(w - r, h - r, 1f, 1f, r, exponent, towardEdge = true)
    points += Offset(r, h)
    points.addQuarter(r, h - r, -1f, 1f, r, exponent, towardEdge = false)
    points += Offset(0f, r)
    points.addQuarter(r, r, -1f, -1f, r, exponent, towardEdge = true)
    return points
}

/**
 * One quarter of the superellipse round ([cx], [cy]), from the point on its
 * vertical through the centre to the one on its horizontal, or the reverse
 * when [towardEdge] — toward the top or bottom edge.
 */
private fun MutableList<Offset>.addQuarter(
    cx: Float,
    cy: Float,
    sx: Float,
    sy: Float,
    r: Float,
    exponent: Float,
    towardEdge: Boolean,
) {
    val power = 2f / exponent
    for (i in 1..QUARTER_STEPS) {
        val step = if (towardEdge) i else QUARTER_STEPS - i
        val t = step * (Math.PI / 2) / QUARTER_STEPS
        val x = cos(t).toFloat().coerceAtLeast(0f).pow(power)
        val y = sin(t).toFloat().coerceAtLeast(0f).pow(power)
        add(Offset(cx + sx * r * x, cy + sy * r * y))
    }
}

/**
 * How squircle the pill is: 2 is a plain capsule. Tuned by eye on device, where
 * even 2.2 read a little boxy.
 */
const val SquirclePillExponent = 2.1f

/** Segments in each quarter of an end: past what any pill's edge shows as facets. */
private const val QUARTER_STEPS = 32
