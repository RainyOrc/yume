/*
 * Yume's performance-mode display helpers, adapted from BitChord (GPL-3.0) by
 * kushagrasinghx: https://github.com/kushagrasinghx/BitChord
 * (ui/performance/DisplayRefreshRates.kt). They only report which refresh
 * rates the current display can select and pick the nearest one to a saved
 * preference; Android still decides the actual rate.
 */

package com.mochyy.mochymusic.ui.performance

import android.view.Display
import kotlin.math.abs
import kotlin.math.roundToInt

private const val MIN_PERFORMANCE_REFRESH_RATE = 50
private const val MAX_REASONABLE_REFRESH_RATE = 240

/** Refresh rate picked when nothing valid was saved yet, matching BitChord's default. */
const val DefaultPerformanceRefreshRate = 120

/** Keeps a saved refresh rate in a sane range, falling back to [DefaultPerformanceRefreshRate]. */
fun normalizePerformanceRefreshRate(value: Int): Int =
    value.takeIf { it in MIN_PERFORMANCE_REFRESH_RATE..MAX_REASONABLE_REFRESH_RATE } ?: DefaultPerformanceRefreshRate

/** Refresh rates the current display can actually select, normalized for UI labels. */
fun Display?.supportedPerformanceRefreshRates(): List<Int> {
    val fallback = this?.refreshRate?.roundToInt()?.coerceAtLeast(MIN_PERFORMANCE_REFRESH_RATE) ?: 60
    return this?.supportedModes
        ?.asSequence()
        ?.map { it.refreshRate.roundToInt() }
        ?.filter { it in MIN_PERFORMANCE_REFRESH_RATE..MAX_REASONABLE_REFRESH_RATE }
        ?.distinct()
        ?.sorted()
        ?.toList()
        ?.ifEmpty { listOf(fallback) }
        ?: listOf(fallback)
}

/** Picks the supported rate closest to [preferred], including preferences restored from another device. */
fun closestPerformanceRefreshRate(supported: List<Int>, preferred: Int): Int =
    supported.minByOrNull { abs(it - preferred) } ?: preferred

/** Maps a saved preference to a real mode, including preferences restored on another device. */
fun Display?.resolvePerformanceRefreshRate(preferred: Int): Int =
    closestPerformanceRefreshRate(supportedPerformanceRefreshRates(), preferred)
