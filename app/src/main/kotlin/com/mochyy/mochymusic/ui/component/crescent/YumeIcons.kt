/*
 * YumeIcons: Crescent's single icon family.
 * Glyphs ported from BitChord (https://github.com/TeamBitChord/BitChord), GPL-3.0.
 * Original: sharedUi/src/jvmSharedMain/kotlin/com/music/bitchord/ui/icons/BitChordIcons.kt
 * Ported: Queue, Play, Home, Search, Explore, Shuffle, Repeat, Lyrics, ChevronRight,
 * Heart, HeartFilled, Share, Plus, Check, Download, Clock, Pin, Library, GridView,
 * ListView, AirPlay. New glyphs follow the same 24dp grid, 2.0-2.2 stroke and round caps.
 * Modified for Yume Crescent.
 */

package com.mochyy.mochymusic.ui.component.crescent

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.graphics.vector.group
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

object YumeIcons {

    private const val STROKE = 2.2f

    // Lighter weight used by BitChord's ported Share glyph beside the player's title.
    private const val PLAYER_TOP_STROKE = 1.6f
    private val stroke = SolidColor(Color.Black)

    val queue: ImageVector by lazy {
        ImageVector.Builder(
            name = "yume_queue", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).apply {
            path(stroke = stroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round) {
                for (y in listOf(6f, 12f, 18f)) {
                    moveTo(8f, y)
                    lineTo(21f, y)
                }
            }
            path(fill = stroke) {
                for (y in listOf(6f, 12f, 18f)) {
                    moveTo(4.35f, y)
                    arcToRelative(1.25f, 1.25f, 0f, true, true, -2.5f, 0f)
                    arcToRelative(1.25f, 1.25f, 0f, true, true, 2.5f, 0f)
                    close()
                }
            }
        }.build()
    }

    val play: ImageVector by lazy {
        ImageVector.Builder(
            name = "yume_play",
            defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).apply {
            path(
                stroke = stroke,
                strokeLineWidth = STROKE,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
                fill = stroke,
            ) {
                moveTo(6.8f, 4.8f)
                lineTo(19.2f, 12f)
                lineTo(6.8f, 19.2f)
                close()
            }
        }.build()
    }

    val home: ImageVector by lazy {
        ImageVector.Builder(
            name = "yume_home",
            defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).apply {
            path(
                fill = stroke,
                stroke = stroke,
                strokeLineWidth = 1.7f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                // Roof, flush with the walls rather than overhanging them: an
                // eave narrower than the pen it is drawn with comes out as a
                // blob on the corner instead of a ledge.
                moveTo(12f, 4.05f)
                lineTo(19.75f, 11.35f)
                // Right wall, down to the floor
                lineTo(19.75f, 19.65f)
                // Door, cut up out of the bottom edge
                lineTo(14.95f, 19.65f)
                lineTo(14.95f, 15.6f)
                lineTo(9.05f, 15.6f)
                lineTo(9.05f, 19.65f)
                // Left wall, back up to the apex
                lineTo(4.25f, 19.65f)
                lineTo(4.25f, 11.35f)
                close()
            }
        }.build()
    }

    val search: ImageVector by lazy {
        ImageVector.Builder(
            name = "yume_search",
            defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).apply {
            path(
                stroke = stroke,
                strokeLineWidth = STROKE,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                // Lens (full circle from two arcs)
                moveTo(4.6f, 11f)
                arcToRelative(6.4f, 6.4f, 0f, isMoreThanHalf = true, isPositiveArc = true, 12.8f, 0f)
                arcToRelative(6.4f, 6.4f, 0f, isMoreThanHalf = true, isPositiveArc = true, -12.8f, 0f)
                // Handle
                moveTo(15.9f, 15.9f)
                lineTo(20.4f, 20.4f)
            }
        }.build()
    }

    val compass: ImageVector by lazy {
        ImageVector.Builder(
            name = "yume_compass",
            defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).apply {
            path(
                stroke = stroke,
                strokeLineWidth = STROKE,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                // Compass dial
                moveTo(3.4f, 12f)
                arcToRelative(8.6f, 8.6f, 0f, isMoreThanHalf = true, isPositiveArc = true, 17.2f, 0f)
                arcToRelative(8.6f, 8.6f, 0f, isMoreThanHalf = true, isPositiveArc = true, -17.2f, 0f)
                // Needle
                moveTo(15.4f, 8.6f)
                lineTo(13.6f, 13.6f)
                lineTo(8.6f, 15.4f)
                lineTo(10.4f, 10.4f)
                close()
            }
        }.build()
    }

    val shuffle: ImageVector by lazy {
        ImageVector.Builder(
            name = "yume_shuffle",
            defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).apply {
            path(
                stroke = stroke,
                strokeLineWidth = STROKE,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                // Strand that crosses downwards, with its arrow head
                moveTo(3.4f, 7.4f); lineTo(7f, 7.4f); lineTo(16.6f, 16.6f); lineTo(20.6f, 16.6f)
                moveTo(18.1f, 14.1f); lineTo(20.6f, 16.6f); lineTo(18.1f, 19.1f)
                // Strand that crosses upwards, broken around the intersection
                moveTo(3.4f, 16.6f); lineTo(7f, 16.6f); lineTo(9.8f, 13.9f)
                moveTo(13.9f, 10.1f); lineTo(16.6f, 7.4f); lineTo(20.6f, 7.4f)
                moveTo(18.1f, 4.9f); lineTo(20.6f, 7.4f); lineTo(18.1f, 9.9f)
            }
        }.build()
    }

    val repeat: ImageVector by lazy { repeatLoop("yume_repeat") }

    /**
     * Two straight runs joined by semicircles, with the arrow heads lying flat
     * at the ends of the straights. Putting them on the curves instead — as a
     * first pass did — makes the glyph read as a refresh/sync symbol.
     */
    private fun repeatLoop(name: String): ImageVector =
        ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).apply {
            path(
                stroke = stroke,
                strokeLineWidth = STROKE,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(8.6f, 7.6f)
                lineTo(15.4f, 7.6f)
                arcToRelative(4.4f, 4.4f, 0f, isMoreThanHalf = false, isPositiveArc = true, 0f, 8.8f)
                lineTo(8.6f, 16.4f)
                arcToRelative(4.4f, 4.4f, 0f, isMoreThanHalf = false, isPositiveArc = true, 0f, -8.8f)
                close()
                // Direction of travel: right along the top, left along the bottom.
                moveTo(13.5f, 5.7f); lineTo(15.4f, 7.6f); lineTo(13.5f, 9.5f)
                moveTo(10.5f, 14.5f); lineTo(8.6f, 16.4f); lineTo(10.5f, 18.3f)
            }
        }.build()

    val lyrics: ImageVector by lazy {
        ImageVector.Builder(
            name = "yume_lyrics",
            defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).apply {
            path(
                stroke = stroke,
                strokeLineWidth = STROKE,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(6.2f, 4.6f)
                lineTo(17.8f, 4.6f)
                arcToRelative(2.8f, 2.8f, 0f, isMoreThanHalf = false, isPositiveArc = true, 2.8f, 2.8f)
                lineTo(20.6f, 13.6f)
                arcToRelative(2.8f, 2.8f, 0f, isMoreThanHalf = false, isPositiveArc = true, -2.8f, 2.8f)
                lineTo(10.6f, 16.4f)
                lineTo(6.8f, 19.6f)
                lineTo(6.8f, 16.4f)
                lineTo(6.2f, 16.4f)
                arcToRelative(2.8f, 2.8f, 0f, isMoreThanHalf = false, isPositiveArc = true, -2.8f, -2.8f)
                lineTo(3.4f, 7.4f)
                arcToRelative(2.8f, 2.8f, 0f, isMoreThanHalf = false, isPositiveArc = true, 2.8f, -2.8f)
                close()
                moveTo(7.6f, 9f); lineTo(16.4f, 9f)
                moveTo(7.6f, 12.1f); lineTo(13.2f, 12.1f)
            }
        }.build()
    }

    val chevronRight: ImageVector by lazy {
        ImageVector.Builder(
            name = "yume_chevronRight",
            defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).apply {
            path(
                stroke = stroke,
                strokeLineWidth = STROKE,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(9.5f, 6.2f)
                lineTo(15.3f, 12f)
                lineTo(9.5f, 17.8f)
            }
        }.build()
    }

    val heart: ImageVector by lazy { heart("yume_heart", filled = false) }

    val heartFill: ImageVector by lazy { heart("yume_heart_fill", filled = true) }

    private fun heart(name: String, filled: Boolean): ImageVector =
        ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).apply {
            path(
                stroke = stroke,
                strokeLineWidth = STROKE,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
                fill = if (filled) stroke else null,
            ) {
                // Two lobes meeting at the top notch, falling to a single point.
                moveTo(12f, 20f)
                curveTo(12f, 20f, 3.2f, 14.6f, 3.2f, 8.9f)
                arcToRelative(4.5f, 4.5f, 0f, isMoreThanHalf = false, isPositiveArc = true, 8.8f, -1.5f)
                arcToRelative(4.5f, 4.5f, 0f, isMoreThanHalf = false, isPositiveArc = true, 8.8f, 1.5f)
                curveTo(20.8f, 14.6f, 12f, 20f, 12f, 20f)
                close()
            }
        }.build()

    val share: ImageVector by lazy {
        ImageVector.Builder(
            name = "yume_share",
            defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).apply {
            path(
                stroke = stroke,
                strokeLineWidth = PLAYER_TOP_STROKE,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                // The tray, with a gap in its top edge where the arrow leaves.
                moveTo(9f, 9.2f)
                lineTo(7.6f, 9.2f)
                curveTo(6.3f, 9.2f, 5.3f, 10.2f, 5.3f, 11.5f)
                lineTo(5.3f, 18.4f)
                curveTo(5.3f, 19.7f, 6.3f, 20.7f, 7.6f, 20.7f)
                lineTo(16.4f, 20.7f)
                curveTo(17.7f, 20.7f, 18.7f, 19.7f, 18.7f, 18.4f)
                lineTo(18.7f, 11.5f)
                curveTo(18.7f, 10.2f, 17.7f, 9.2f, 16.4f, 9.2f)
                lineTo(15f, 9.2f)
                // The arrow: shaft, then head.
                moveTo(12f, 14.6f)
                lineTo(12f, 3.6f)
                moveTo(8.9f, 6.7f)
                lineTo(12f, 3.6f)
                lineTo(15.1f, 6.7f)
            }
        }.build()
    }

    val plus: ImageVector by lazy {
        ImageVector.Builder(
            name = "yume_plus",
            defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).apply {
            path(
                stroke = stroke,
                strokeLineWidth = STROKE,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(12f, 5f); lineTo(12f, 19f)
                moveTo(5f, 12f); lineTo(19f, 12f)
            }
        }.build()
    }

    val check: ImageVector by lazy {
        ImageVector.Builder(
            name = "yume_check",
            defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).apply {
            path(
                stroke = stroke,
                strokeLineWidth = STROKE,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(5f, 12.8f); lineTo(9.6f, 17.4f); lineTo(19f, 6.9f)
            }
        }.build()
    }

    val download: ImageVector by lazy {
        ImageVector.Builder(
            name = "yume_download",
            defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).apply {
            path(
                stroke = stroke,
                strokeLineWidth = STROKE,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                // Vertical stem
                moveTo(12f, 4.5f); lineTo(12f, 15.5f)
                // Arrow head
                moveTo(7.5f, 11f); lineTo(12f, 15.5f); lineTo(16.5f, 11f)
                // Tray base
                moveTo(4.5f, 18f); lineTo(19.5f, 18f)
            }
        }.build()
    }

    val clock: ImageVector by lazy {
        ImageVector.Builder(
            name = "yume_clock",
            defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).apply {
            path(
                stroke = stroke,
                strokeLineWidth = STROKE,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                // Dial (full circle from two arcs)
                moveTo(3.4f, 12f)
                arcToRelative(8.6f, 8.6f, 0f, isMoreThanHalf = true, isPositiveArc = true, 17.2f, 0f)
                arcToRelative(8.6f, 8.6f, 0f, isMoreThanHalf = true, isPositiveArc = true, -17.2f, 0f)
                // Minute hand up, hour hand down to the right
                moveTo(12f, 7.4f); lineTo(12f, 12f); lineTo(15.4f, 13.8f)
            }
        }.build()
    }

    val pin: ImageVector by lazy {
        ImageVector.Builder(
            name = "yume_pin",
            defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).apply {
            path(
                stroke = stroke,
                strokeLineWidth = STROKE,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                // Round head.
                moveTo(9.6f, 8.4f)
                arcToRelative(3.4f, 3.4f, 0f, isMoreThanHalf = true, isPositiveArc = true, 6.8f, 0f)
                arcToRelative(3.4f, 3.4f, 0f, isMoreThanHalf = true, isPositiveArc = true, -6.8f, 0f)
                // Needle, kicked out from the underside of the head to a point.
                moveTo(10.8f, 10.8f)
                lineTo(5.6f, 19.6f)
            }
        }.build()
    }

    val library: ImageVector by lazy {
        ImageVector.Builder(
            name = "yume_library",
            defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).apply {
            path(
                stroke = stroke,
                strokeLineWidth = STROKE,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                // Three upright spines + one leaning — Apple Music's library glyph, thickened
                moveTo(4.6f, 4.8f); lineTo(4.6f, 19.2f)
                moveTo(9.2f, 4.8f); lineTo(9.2f, 19.2f)
                moveTo(13.8f, 4.8f); lineTo(13.8f, 19.2f)
                moveTo(17.2f, 5.6f); lineTo(20.6f, 18.9f)
            }
        }.build()
    }

    val grid: ImageVector by lazy {
        ImageVector.Builder(
            name = "yume_grid",
            defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).apply {
            path(
                stroke = stroke,
                strokeLineWidth = STROKE,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                // Top-left
                moveTo(6.5f, 4.5f)
                lineTo(8.5f, 4.5f)
                arcToRelative(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, 2f, 2f)
                lineTo(10.5f, 8.5f)
                arcToRelative(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, -2f, 2f)
                lineTo(6.5f, 10.5f)
                arcToRelative(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, -2f, -2f)
                lineTo(4.5f, 6.5f)
                arcToRelative(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, 2f, -2f)
                close()

                // Top-right
                moveTo(15.5f, 4.5f)
                lineTo(17.5f, 4.5f)
                arcToRelative(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, 2f, 2f)
                lineTo(19.5f, 8.5f)
                arcToRelative(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, -2f, 2f)
                lineTo(15.5f, 10.5f)
                arcToRelative(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, -2f, -2f)
                lineTo(13.5f, 6.5f)
                arcToRelative(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, 2f, -2f)
                close()

                // Bottom-left
                moveTo(6.5f, 13.5f)
                lineTo(8.5f, 13.5f)
                arcToRelative(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, 2f, 2f)
                lineTo(10.5f, 17.5f)
                arcToRelative(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, -2f, 2f)
                lineTo(6.5f, 19.5f)
                arcToRelative(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, -2f, -2f)
                lineTo(4.5f, 15.5f)
                arcToRelative(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, 2f, -2f)
                close()

                // Bottom-right
                moveTo(15.5f, 13.5f)
                lineTo(17.5f, 13.5f)
                arcToRelative(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, 2f, 2f)
                lineTo(19.5f, 17.5f)
                arcToRelative(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, -2f, 2f)
                lineTo(15.5f, 19.5f)
                arcToRelative(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, -2f, -2f)
                lineTo(13.5f, 15.5f)
                arcToRelative(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, 2f, -2f)
                close()
            }
        }.build()
    }

    val list: ImageVector by lazy {
        ImageVector.Builder(
            name = "yume_list",
            defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).apply {
            path(
                stroke = stroke,
                strokeLineWidth = STROKE,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                // Three horizontal lines with bullet markers
                moveTo(4.5f, 6.5f); lineTo(5.5f, 6.5f)
                moveTo(9.5f, 6.5f); lineTo(19.5f, 6.5f)

                moveTo(4.5f, 12f); lineTo(5.5f, 12f)
                moveTo(9.5f, 12f); lineTo(19.5f, 12f)

                moveTo(4.5f, 17.5f); lineTo(5.5f, 17.5f)
                moveTo(9.5f, 17.5f); lineTo(19.5f, 17.5f)
            }
        }.build()
    }

    val cast: ImageVector by lazy {
        ImageVector.Builder(
            name = "yume_cast",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            // The ported AirPlay artwork lives in a ~27.6 unit box; scale and centre it on the 24 grid.
            group(
                translationX = AIRPLAY_INSET * CAST_SCALE,
                translationY = AIRPLAY_INSET * CAST_SCALE + CAST_OFFSET_Y,
                scaleX = CAST_SCALE,
                scaleY = CAST_SCALE,
            ) {
                listOf(
                    "M0 12.8125C0 16.5137 1.5918 19.8535 4.12109 22.1777C4.25781 22.3145 4.41406 22.3047 4.53125 22.168L5.04883 21.6016C5.16602 21.4453 5.15625 21.3086 5.01953 21.1816C2.77344 19.0918 1.33789 16.1035 1.33789 12.8125C1.33789 6.55273 6.52344 1.35742 12.8027 1.35742C19.0918 1.35742 24.2676 6.55273 24.2676 12.8125C24.2676 16.1133 22.8223 19.1113 20.5664 21.1914C20.4297 21.3281 20.4199 21.4648 20.5371 21.6113L21.0547 22.1875C21.1719 22.3242 21.3281 22.334 21.4551 22.1973C24.0039 19.873 25.6055 16.5234 25.6055 12.8125C25.6055 5.79102 19.873 0 12.8027 0C5.74219 0 0 5.79102 0 12.8125Z",
                    "M3.67188 12.8125C3.67188 15.4199 4.77539 17.7637 6.5625 19.4238C6.69922 19.5605 6.85547 19.541 6.97266 19.4043L7.48047 18.8574C7.61719 18.7207 7.59766 18.5645 7.4707 18.418C5.9668 17.0215 5.01953 15.0195 5.01953 12.8125C5.01953 8.55469 8.53516 5.0293 12.8027 5.0293C17.0801 5.0293 20.5859 8.55469 20.5859 12.8125C20.5859 15.0293 19.6387 17.041 18.125 18.4277C17.998 18.5742 17.9785 18.7305 18.1055 18.8672L18.623 19.4336C18.7402 19.5703 18.8965 19.5801 19.0332 19.4434C20.8203 17.7832 21.9434 15.4297 21.9434 12.8125C21.9434 7.80273 17.8418 3.67188 12.8027 3.67188C7.76367 3.67188 3.67188 7.80273 3.67188 12.8125Z",
                    "M7.33398 12.8125C7.33398 14.3164 7.97852 15.6836 8.99414 16.6406C9.12109 16.7773 9.27734 16.7773 9.4043 16.6309L9.92188 16.0938C10.0586 15.9473 10.0488 15.8008 9.93164 15.6543C9.16992 14.9512 8.69141 13.9258 8.69141 12.8125C8.69141 10.5664 10.5566 8.69141 12.8027 8.69141C15.0488 8.69141 16.9238 10.5664 16.9238 12.8125C16.9238 13.9355 16.4355 14.9707 15.6543 15.6738C15.5371 15.8203 15.5273 15.9668 15.6641 16.1133L16.1914 16.6602C16.3184 16.7969 16.4648 16.7969 16.5918 16.6602C17.627 15.7031 18.2715 14.3262 18.2715 12.8125C18.2715 9.81445 15.8203 7.34375 12.8027 7.34375C9.79492 7.34375 7.33398 9.81445 7.33398 12.8125Z",
                ).forEach { data ->
                    addPath(
                        pathData = PathParser().parsePathString(data).toNodes(),
                        fill = stroke,
                        stroke = stroke,
                        strokeLineWidth = AIRPLAY_RING_STROKE,
                        strokeLineJoin = StrokeJoin.Round,
                    )
                }
                addPath(
                    pathData = PathParser().parsePathString(
                        "M5.07812 25.2148L20.4883 25.2148C21.0059 25.2148 21.2012 24.668 20.8789 24.2969L13.2715 15.6934C13.0176 15.4004 12.5586 15.4004 12.3047 15.6934L4.69727 24.2969C4.36523 24.6777 4.57031 25.2148 5.07812 25.2148Z",
                    ).toNodes(),
                    fill = stroke,
                    stroke = stroke,
                    strokeLineWidth = AIRPLAY_TRIANGLE_STROKE,
                    strokeLineJoin = StrokeJoin.Round,
                )
            }
        }.build()
    }

    private const val AIRPLAY_RING_STROKE = 0.6f
    private const val AIRPLAY_TRIANGLE_STROKE = 1.6f
    private const val AIRPLAY_INSET = AIRPLAY_TRIANGLE_STROKE / 2f
    private const val AIRPLAY_WIDTH = 25.9668f + AIRPLAY_INSET * 2f
    private const val AIRPLAY_HEIGHT = 25.6348f + AIRPLAY_INSET * 2f
    private const val CAST_SCALE = 24f / AIRPLAY_WIDTH
    private const val CAST_OFFSET_Y = (24f - AIRPLAY_HEIGHT * CAST_SCALE) / 2f

    private fun icon(name: String, block: ImageVector.Builder.() -> Unit): ImageVector =
        ImageVector.Builder(
            name = "yume_$name",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply(block).build()

    private fun ImageVector.Builder.strokePath(
        width: Float = STROKE,
        block: PathBuilder.() -> Unit,
    ) {
        path(
            stroke = stroke,
            strokeLineWidth = width,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathBuilder = block,
        )
    }

    private fun ImageVector.Builder.fillPath(block: PathBuilder.() -> Unit) {
        path(fill = stroke, pathBuilder = block)
    }

    private fun ImageVector.Builder.fillAndStrokePath(
        width: Float = STROKE,
        block: PathBuilder.() -> Unit,
    ) {
        path(
            fill = stroke,
            stroke = stroke,
            strokeLineWidth = width,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathBuilder = block,
        )
    }

    private fun PathBuilder.circle(cx: Float, cy: Float, radius: Float) {
        moveTo(cx - radius, cy)
        arcToRelative(radius, radius, 0f, true, true, radius * 2f, 0f)
        arcToRelative(radius, radius, 0f, true, true, -radius * 2f, 0f)
        close()
    }

    private fun PathBuilder.roundedRect(x0: Float, y0: Float, x1: Float, y1: Float, radius: Float) {
        moveTo(x0 + radius, y0)
        lineTo(x1 - radius, y0)
        quadTo(x1, y0, x1, y0 + radius)
        lineTo(x1, y1 - radius)
        quadTo(x1, y1, x1 - radius, y1)
        lineTo(x0 + radius, y1)
        quadTo(x0, y1, x0, y1 - radius)
        lineTo(x0, y0 + radius)
        quadTo(x0, y0, x0 + radius, y0)
        close()
    }

    val pause: ImageVector by lazy {
        icon("pause") {
            fillAndStrokePath {
                moveTo(8.5f, 5f); lineTo(8.5f, 19f)
                moveTo(15.5f, 5f); lineTo(15.5f, 19f)
            }
        }
    }

    val next: ImageVector by lazy {
        icon("next") {
            fillAndStrokePath {
                moveTo(2.8f, 4.8f); lineTo(15f, 12f); lineTo(2.8f, 19.2f); close()
            }
            fillPath {
                moveTo(18.5f, 5f); lineTo(20.2f, 5f); lineTo(20.2f, 19f); lineTo(18.5f, 19f); close()
            }
        }
    }

    val previous: ImageVector by lazy {
        icon("previous") {
            fillPath {
                moveTo(3.8f, 5f); lineTo(5.5f, 5f); lineTo(5.5f, 19f); lineTo(3.8f, 19f); close()
            }
            fillAndStrokePath {
                moveTo(21.2f, 4.8f); lineTo(9f, 12f); lineTo(21.2f, 19.2f); close()
            }
        }
    }

    val repeatOne: ImageVector by lazy {
        icon("repeatOne") {
            strokePath(width = 2f) {
                moveTo(8.6f, 7.6f)
                lineTo(15.4f, 7.6f)
                arcToRelative(4.4f, 4.4f, 0f, false, true, 0f, 8.8f)
                lineTo(8.6f, 16.4f)
                arcToRelative(4.4f, 4.4f, 0f, false, true, 0f, -8.8f)
                close()
                moveTo(13.5f, 5.7f); lineTo(15.4f, 7.6f); lineTo(13.5f, 9.5f)
                moveTo(10.5f, 14.5f); lineTo(8.6f, 16.4f); lineTo(10.5f, 18.3f)
                moveTo(12f, 9.2f); lineTo(12f, 14.5f)
                moveTo(10.6f, 10.4f); lineTo(12f, 9.2f)
            }
        }
    }

    val more: ImageVector by lazy {
        icon("more") {
            fillPath {
                circle(5.5f, 12f, 1.6f)
                circle(12f, 12f, 1.6f)
                circle(18.5f, 12f, 1.6f)
            }
        }
    }

    val moreCircle: ImageVector by lazy {
        icon("moreCircle") {
            strokePath(width = 2f) { circle(12f, 12f, 9f) }
            fillPath {
                circle(8f, 12f, 1.4f)
                circle(12f, 12f, 1.4f)
                circle(16f, 12f, 1.4f)
            }
        }
    }

    val chevronDown: ImageVector by lazy {
        icon("chevronDown") {
            strokePath {
                moveTo(6.5f, 9.5f); lineTo(12f, 15f); lineTo(17.5f, 9.5f)
            }
        }
    }

    val chevronLeft: ImageVector by lazy {
        icon("chevronLeft") {
            strokePath {
                moveTo(14.5f, 6.2f); lineTo(8.7f, 12f); lineTo(14.5f, 17.8f)
            }
        }
    }

    val close: ImageVector by lazy {
        icon("close") {
            strokePath {
                moveTo(6f, 6f); lineTo(18f, 18f)
                moveTo(18f, 6f); lineTo(6f, 18f)
            }
        }
    }

    val settings: ImageVector by lazy {
        icon("settings") {
            strokePath(width = 2f) {
                circle(12f, 12f, 3.2f)
                for (i in 0 until 8) {
                    val angle = i * Math.PI / 4.0
                    val c = cos(angle).toFloat()
                    val s = sin(angle).toFloat()
                    moveTo(12f + c * 6.4f, 12f + s * 6.4f)
                    lineTo(12f + c * 9.2f, 12f + s * 9.2f)
                }
            }
        }
    }

    val minus: ImageVector by lazy {
        icon("minus") {
            strokePath { moveTo(5f, 12f); lineTo(19f, 12f) }
        }
    }

    val xCircle: ImageVector by lazy {
        icon("xCircle") {
            strokePath(width = 2f) {
                circle(12f, 12f, 9f)
                moveTo(9f, 9f); lineTo(15f, 15f)
                moveTo(15f, 9f); lineTo(9f, 15f)
            }
        }
    }

    val downloadDone: ImageVector by lazy {
        icon("downloadDone") {
            strokePath(width = 2f) {
                circle(12f, 12f, 9f)
                moveTo(7.5f, 12.5f); lineTo(10.8f, 15.8f); lineTo(16.5f, 9.5f)
            }
        }
    }

    val edit: ImageVector by lazy {
        icon("edit") {
            strokePath(width = 2f) {
                moveTo(4.5f, 19.5f)
                lineTo(6.5f, 14f)
                lineTo(15.5f, 5f)
                lineTo(19f, 8.5f)
                lineTo(10f, 17.5f)
                close()
                moveTo(13f, 7.5f); lineTo(16.5f, 11f)
            }
        }
    }

    val trash: ImageVector by lazy {
        icon("trash") {
            strokePath(width = 2f) {
                moveTo(4.5f, 7f); lineTo(19.5f, 7f)
                moveTo(9.5f, 7f); lineTo(9.5f, 4.2f); lineTo(14.5f, 4.2f); lineTo(14.5f, 7f)
                moveTo(6.8f, 7f); lineTo(7.8f, 19.8f); lineTo(16.2f, 19.8f); lineTo(17.2f, 7f)
                moveTo(10.3f, 10.5f); lineTo(10.3f, 17f)
                moveTo(13.7f, 10.5f); lineTo(13.7f, 17f)
            }
        }
    }

    val timer: ImageVector by lazy {
        icon("timer") {
            strokePath(width = 2f) {
                circle(12f, 13.5f, 8f)
                moveTo(12f, 3f); lineTo(12f, 5.5f)
                moveTo(9.8f, 3f); lineTo(14.2f, 3f)
                moveTo(12f, 13.5f); lineTo(12f, 9.5f)
            }
        }
    }

    val mic: ImageVector by lazy {
        icon("mic") {
            strokePath(width = 2f) {
                moveTo(9f, 7.5f)
                arcToRelative(3f, 3f, 0f, false, true, 3f, -3f)
                arcToRelative(3f, 3f, 0f, false, true, 3f, 3f)
                lineTo(15f, 9f)
                arcToRelative(3f, 3f, 0f, false, true, -3f, 3f)
                arcToRelative(3f, 3f, 0f, false, true, -3f, -3f)
                close()
                moveTo(5.5f, 11.5f)
                quadTo(5.5f, 17f, 12f, 17f)
                quadTo(18.5f, 17f, 18.5f, 11.5f)
                moveTo(12f, 17f); lineTo(12f, 20.5f)
                moveTo(9f, 20.5f); lineTo(15f, 20.5f)
            }
        }
    }

    val wifi: ImageVector by lazy {
        icon("wifi") {
            strokePath {
                val d0 = 0.70710678f
                for (r in listOf(4.2f, 8f, 11.8f)) {
                    val d = r * d0
                    moveTo(12f - d, 18f - d)
                    arcToRelative(r, r, 0f, false, true, 2f * d, 0f)
                }
            }
            fillPath { circle(12f, 18f, 1.2f) }
        }
    }

    val headphones: ImageVector by lazy {
        icon("headphones") {
            strokePath {
                moveTo(3.8f, 14.5f)
                arcToRelative(8.2f, 8.2f, 0f, false, true, 16.4f, 0f)
                roundedRect(3.6f, 13.5f, 6.6f, 19.5f, 1.5f)
                roundedRect(17.4f, 13.5f, 20.4f, 19.5f, 1.5f)
            }
        }
    }

    val link: ImageVector by lazy {
        icon("link") {
            strokePath {
                moveTo(10f, 13f)
                arcToRelative(5f, 5f, 0f, false, false, 7.54f, 0.54f)
                lineTo(20.54f, 10.54f)
                arcToRelative(5f, 5f, 0f, false, false, -7.07f, -7.07f)
                lineTo(11.75f, 5.18f)
                moveTo(14f, 11f)
                arcToRelative(5f, 5f, 0f, false, false, -7.54f, -0.54f)
                lineTo(3.46f, 13.46f)
                arcToRelative(5f, 5f, 0f, false, false, 7.07f, 7.07f)
                lineTo(12.25f, 18.82f)
            }
        }
    }

    val eye: ImageVector by lazy {
        icon("eye") {
            strokePath(width = 2f) {
                moveTo(2.8f, 12f)
                quadTo(12f, 4.2f, 21.2f, 12f)
                quadTo(12f, 19.8f, 2.8f, 12f)
                close()
                circle(12f, 12f, 3f)
            }
        }
    }

    val lock: ImageVector by lazy {
        icon("lock") {
            strokePath(width = 2f) {
                roundedRect(5.6f, 10.4f, 18.4f, 20.2f, 2f)
                moveTo(8.2f, 10.4f); lineTo(8.2f, 7.8f)
                arcToRelative(3.8f, 3.8f, 0f, false, true, 7.6f, 0f)
                lineTo(15.8f, 10.4f)
                moveTo(12f, 14.2f); lineTo(12f, 16.4f)
            }
        }
    }

    val folder: ImageVector by lazy {
        icon("folder") {
            strokePath {
                moveTo(3.4f, 7.2f)
                lineTo(3.4f, 18.6f)
                lineTo(20.6f, 18.6f)
                lineTo(20.6f, 8.4f)
                lineTo(12.2f, 8.4f)
                lineTo(10f, 5.8f)
                lineTo(3.4f, 5.8f)
                close()
            }
        }
    }

    val sliders: ImageVector by lazy {
        icon("sliders") {
            strokePath(width = 2f) {
                moveTo(4f, 7f); lineTo(20f, 7f)
                moveTo(4f, 12f); lineTo(20f, 12f)
                moveTo(4f, 17f); lineTo(20f, 17f)
            }
            fillPath {
                circle(9f, 7f, 2.3f)
                circle(15f, 12f, 2.3f)
                circle(10f, 17f, 2.3f)
            }
        }
    }

    val radio: ImageVector by lazy {
        icon("radio") {
            strokePath(width = 2f) {
                roundedRect(3.4f, 8.2f, 20.6f, 20.2f, 2.2f)
                moveTo(7.8f, 8.2f); lineTo(15.6f, 4.2f)
                circle(9.2f, 14.2f, 3.6f)
            }
            fillPath {
                circle(16.4f, 12.2f, 1.2f)
                circle(18.2f, 12.2f, 1.2f)
            }
        }
    }

    val sparkle: ImageVector by lazy {
        icon("sparkle") {
            strokePath(width = 2f) {
                moveTo(12f, 3.2f)
                curveTo(10.933f, 10.133f, 13.867f, 13.067f, 20.8f, 12f)
                curveTo(13.867f, 10.933f, 10.933f, 13.867f, 12f, 20.8f)
                curveTo(13.067f, 13.867f, 10.133f, 10.933f, 3.2f, 12f)
                curveTo(10.133f, 13.067f, 13.067f, 10.133f, 12f, 3.2f)
                close()
            }
        }
    }

    val crescent: ImageVector by lazy {
        icon("crescent") {
            strokePath(width = 2f) {
                moveTo(17.07f, 5.18f)
                arcTo(8.5f, 8.5f, 0f, true, false, 17.07f, 18.82f)
                arcTo(7f, 7f, 0f, true, true, 17.07f, 5.18f)
                close()
            }
        }
    }

    val requiredNames: List<String> = listOf(
        "play", "pause", "next", "previous", "shuffle", "repeat", "repeatOne", "heart",
        "heartFill", "queue", "cast", "lyrics", "more", "moreCircle", "chevronDown",
        "chevronLeft", "chevronRight", "search", "close", "home", "library", "settings",
        "compass", "plus", "minus", "check", "xCircle", "download", "downloadDone",
        "share", "edit", "trash", "clock", "timer", "mic", "wifi", "headphones", "link",
        "eye", "lock", "pin", "folder", "list", "grid", "sliders", "radio", "sparkle",
        "crescent",
    )

    val byName: Map<String, ImageVector> by lazy {
        mapOf(
            "play" to play, "pause" to pause, "next" to next, "previous" to previous,
            "shuffle" to shuffle, "repeat" to repeat, "repeatOne" to repeatOne,
            "heart" to heart, "heartFill" to heartFill, "queue" to queue, "cast" to cast,
            "lyrics" to lyrics, "more" to more, "moreCircle" to moreCircle,
            "chevronDown" to chevronDown, "chevronLeft" to chevronLeft,
            "chevronRight" to chevronRight, "search" to search, "close" to close,
            "home" to home, "library" to library, "settings" to settings,
            "compass" to compass, "plus" to plus, "minus" to minus, "check" to check,
            "xCircle" to xCircle, "download" to download, "downloadDone" to downloadDone,
            "share" to share, "edit" to edit, "trash" to trash, "clock" to clock,
            "timer" to timer, "mic" to mic, "wifi" to wifi, "headphones" to headphones,
            "link" to link, "eye" to eye, "lock" to lock, "pin" to pin, "folder" to folder,
            "list" to list, "grid" to grid, "sliders" to sliders, "radio" to radio,
            "sparkle" to sparkle, "crescent" to crescent,
        )
    }

    operator fun get(name: String): ImageVector? = byName[name]
}
