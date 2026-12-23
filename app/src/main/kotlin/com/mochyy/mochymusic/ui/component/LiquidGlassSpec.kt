// pure policy and constants for the Liquid Glass nav bar and mini player, kept free of Android and Compose imports so JVM tests can pin them

package com.mochyy.mochymusic.ui.component

enum class LiquidGlassMode { FULL, SAVING }

const val LiquidGlassMinSdk = 31
const val LiquidGlassLensMinSdk = 33
const val LiquidGlassTintAlpha = 0.4f
const val LiquidGlassLensHeightFraction = 0.5f
const val LiquidGlassLensAmount = 0.5f
const val LiquidGlassLensMaxDp = 48f
const val LiquidGlassVibrancy = 1.5f
const val LiquidGlassRimWidthDp = 0.5f
const val LiquidGlassRimAlpha = 0.10f
const val LiquidGlassHighlightAlpha = 0.18f
const val LiquidGlassIndicatorAlphaDark = 0.14f
const val LiquidGlassIndicatorAlphaLight = 0.5f
const val LiquidGlassUnselectedAlpha = 0.65f
const val DefaultChromeCollapseThresholdDp = 50f

fun isLiquidGlassSupported(sdkInt: Int): Boolean = sdkInt >= LiquidGlassMinSdk

fun isLiquidGlassLensSupported(sdkInt: Int): Boolean = sdkInt >= LiquidGlassLensMinSdk

fun resolveLiquidGlassMode(
    sdkInt: Int,
    liquidGlassOn: Boolean,
    blurDisabled: Boolean,
    noBlur: Boolean,
    moduleBarActive: Boolean,
    wideBarActive: Boolean,
    performance: LiquidGlassMode,
): LiquidGlassMode? =
    if (!liquidGlassOn || !isLiquidGlassSupported(sdkInt) || blurDisabled || noBlur || moduleBarActive || wideBarActive) {
        null
    } else {
        performance
    }

fun liquidGlassBlurRadiusDp(mode: LiquidGlassMode): Float = when (mode) {
    LiquidGlassMode.FULL -> 8f
    LiquidGlassMode.SAVING -> 16f
}

fun liquidGlassBackdropDivisor(mode: LiquidGlassMode): Int = when (mode) {
    LiquidGlassMode.FULL -> 3
    LiquidGlassMode.SAVING -> 4
}

fun liquidGlassLensEnabled(mode: LiquidGlassMode, sdkInt: Int): Boolean =
    mode == LiquidGlassMode.FULL && isLiquidGlassLensSupported(sdkInt)

data class CollapsedTabRoles(val selectedIndex: Int, val anchorIndex: Int)

fun collapsedTabRoles(selectedIndex: Int, tabCount: Int, searchIndex: Int): CollapsedTabRoles {
    if (tabCount <= 0) return CollapsedTabRoles(-1, -1)
    val selected = selectedIndex.coerceIn(0, tabCount - 1)
    val anchor = if (searchIndex in 0 until tabCount && searchIndex != selected) searchIndex else -1
    return CollapsedTabRoles(selected, anchor)
}

data class ChromeCollapseSetup(val enabled: Boolean, val mergesMini: Boolean, val thresholdDp: Float)

fun chromeCollapseSetup(
    moduleBarActive: Boolean,
    moduleCollapseOnScroll: Boolean,
    moduleMergeMini: Boolean,
    moduleThresholdDp: Float?,
    liquidGlassActive: Boolean,
): ChromeCollapseSetup {
    if (moduleBarActive) {
        if (!moduleCollapseOnScroll) return ChromeCollapseSetup(false, false, DefaultChromeCollapseThresholdDp)
        return ChromeCollapseSetup(true, moduleMergeMini, moduleThresholdDp ?: DefaultChromeCollapseThresholdDp)
    }
    if (liquidGlassActive) return ChromeCollapseSetup(true, true, DefaultChromeCollapseThresholdDp)
    return ChromeCollapseSetup(false, false, DefaultChromeCollapseThresholdDp)
}
