package com.mochyy.mochymusic.ui.theme.crescent

import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.mochyy.mochymusic.ui.theme.FontRole
import com.mochyy.mochymusic.ui.theme.ResolvedFonts

@Immutable
data class CrescentTypography(
    val editorial: TextStyle,
    val display: TextStyle,
    val title1: TextStyle,
    val title2: TextStyle,
    val title3: TextStyle,
    val headline: TextStyle,
    val body: TextStyle,
    val rowTitle: TextStyle,
    val callout: TextStyle,
    val subhead: TextStyle,
    val footnote: TextStyle,
    val caption: TextStyle,
    val label: TextStyle,
    val tabLabel: TextStyle,
    val timecode: TextStyle,
)

private fun crescentStyle(
    resolved: ResolvedFonts,
    role: FontRole,
    sizeSp: Int,
    lineSp: Int,
    weight: FontWeight,
    trackingSp: Float,
): TextStyle {
    val roleFont = resolved.forRole(role)
    val base = TextStyle(
        fontFamily = roleFont.family,
        fontWeight = weight,
        fontSize = sizeSp.sp,
        lineHeight = lineSp.sp,
        letterSpacing = trackingSp.sp,
    )
    return roleFont.applyTo(base)
}

internal fun crescentTypography(resolved: ResolvedFonts): CrescentTypography = CrescentTypography(
    editorial = crescentStyle(resolved, FontRole.HEADING, 36, 40, FontWeight.Bold, -0.3f),
    display = crescentStyle(resolved, FontRole.HEADING, 34, 40, FontWeight.Bold, -0.4f),
    title1 = crescentStyle(resolved, FontRole.HEADING, 28, 34, FontWeight.Bold, -0.3f),
    title2 = crescentStyle(resolved, FontRole.HEADING, 22, 28, FontWeight.Bold, -0.25f),
    title3 = crescentStyle(resolved, FontRole.HEADING, 20, 26, FontWeight.SemiBold, -0.2f),
    headline = crescentStyle(resolved, FontRole.HEADING, 17, 22, FontWeight.SemiBold, -0.1f),
    body = crescentStyle(resolved, FontRole.GLOBAL, 16, 22, FontWeight.Normal, 0.1f),
    rowTitle = crescentStyle(resolved, FontRole.SUBHEADING, 15, 20, FontWeight.Medium, 0.05f),
    callout = crescentStyle(resolved, FontRole.GLOBAL, 15, 20, FontWeight.Normal, 0.1f),
    subhead = crescentStyle(resolved, FontRole.SUBHEADING, 14, 19, FontWeight.Medium, 0.15f),
    footnote = crescentStyle(resolved, FontRole.GLOBAL, 13, 18, FontWeight.Normal, 0.2f),
    caption = crescentStyle(resolved, FontRole.SUBHEADING, 12, 16, FontWeight.Medium, 0.25f),
    label = crescentStyle(resolved, FontRole.SUBHEADING, 11, 14, FontWeight.SemiBold, 0.35f),
    tabLabel = crescentStyle(resolved, FontRole.SUBHEADING, 10, 12, FontWeight.SemiBold, 0.5f),
    timecode = crescentStyle(resolved, FontRole.GLOBAL, 11, 14, FontWeight.Medium, 0.4f),
)

fun CrescentTypography.toMaterialTypography(): Typography = Typography(
    displayLarge = editorial,
    displayMedium = display,
    displaySmall = title1,
    headlineLarge = title2,
    headlineMedium = title3,
    headlineSmall = headline,
    titleLarge = title2,
    titleMedium = headline,
    titleSmall = subhead,
    bodyLarge = body,
    bodyMedium = callout,
    bodySmall = footnote,
    labelLarge = subhead,
    labelMedium = caption,
    labelSmall = label,
)
