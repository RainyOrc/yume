package com.mochyy.mochymusic.ui.component.crescent

enum class GlassVariant {
    Regular,
    Clear,
    Fallback,
    Saving,
}

const val GlassTintAlphaRegular = 0.40f
const val GlassTintAlphaClear = 0.22f
const val GlassFallbackAlpha = 0.92f
const val GlassRimWidthDp = 0.5f
const val GlassRimAlpha = 0.10f
const val GlassDimThresholdStrong = 0.60f
const val GlassDimAlphaStrong = 0.35f
const val GlassDimThresholdSoft = 0.35f
const val GlassDimAlphaSoft = 0.20f
const val GlassTintArgb = 0xFF121212L
const val GlassLuminanceSamplesPerSecond = 4
const val GlassMinSdk = 31

fun resolveGlassVariant(
    requested: GlassVariant,
    sdkInt: Int,
    blurAllowed: Boolean,
    saving: Boolean,
): GlassVariant = when {
    requested == GlassVariant.Fallback || sdkInt < GlassMinSdk || !blurAllowed -> GlassVariant.Fallback
    saving || requested == GlassVariant.Saving -> GlassVariant.Saving
    else -> requested
}

fun glassTintAlpha(variant: GlassVariant): Float = when (variant) {
    GlassVariant.Regular, GlassVariant.Saving -> GlassTintAlphaRegular
    GlassVariant.Clear -> GlassTintAlphaClear
    GlassVariant.Fallback -> 0f
}

fun glassDimAlpha(variant: GlassVariant, backdropLuminance: Float): Float = when {
    variant != GlassVariant.Clear -> 0f
    backdropLuminance > GlassDimThresholdStrong -> GlassDimAlphaStrong
    backdropLuminance > GlassDimThresholdSoft -> GlassDimAlphaSoft
    else -> 0f
}
