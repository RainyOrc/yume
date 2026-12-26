// Type.kt

package com.mochyy.mochymusic.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.mochyy.mochymusic.R
import com.mochyy.mochymusic.ui.theme.crescent.crescentTypography
import com.mochyy.mochymusic.ui.theme.crescent.toMaterialTypography

internal val BundledInter = FontFamily(
    Font(R.font.inter_thin, FontWeight.Thin),
    Font(R.font.inter_extralight, FontWeight.ExtraLight),
    Font(R.font.inter_light, FontWeight.Light),
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_bold, FontWeight.Bold),
)

// only swapped in when the user explicitly turns on bold for inter so stock screens stay identical
internal val InterBoldOverride = FontFamily(
    Font(R.font.inter_thin, FontWeight.Thin),
    Font(R.font.inter_extralight, FontWeight.ExtraLight),
    Font(R.font.inter_light, FontWeight.Light),
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_bold, FontWeight.Bold),
    Font(R.font.inter_extrabold, FontWeight.ExtraBold),
)

internal val BundledBbhBartle = FontFamily(
    Font(R.font.bbh_bartle_regular, FontWeight.Normal),
)

/** a look module's font, standing in for inter across the app while that look is on; null is inter */
object LookFont {
    var family: FontFamily? by mutableStateOf(null)
}

// read during composition so look changes and global font picks update direct fontfamily call sites
val InterFontFamily: FontFamily
    get() = AppFonts.resolvedFor(FontRole.GLOBAL).family

// caches a base style per role by pointer check so reading it on every recomposition allocates nothing
internal class RoleTextStyle(
    private val role: FontRole,
    rawBase: TextStyle,
) {
    private val base = if (rawBase.fontFamily == null) rawBase.copy(fontFamily = BundledInter) else rawBase
    @Volatile private var lastResolved: ResolvedRoleFont? = null
    @Volatile private var cached: TextStyle = base

    fun current(): TextStyle {
        val resolved = AppFonts.resolvedFor(role)
        if (resolved === lastResolved) return cached
        val next = resolved.applyTo(base)
        lastResolved = resolved
        cached = next
        return next
    }
}

internal fun headingTextStyle(base: TextStyle): RoleTextStyle = RoleTextStyle(FontRole.HEADING, base)

internal fun subheadingTextStyle(base: TextStyle): RoleTextStyle = RoleTextStyle(FontRole.SUBHEADING, base)

internal fun globalTextStyle(base: TextStyle): RoleTextStyle = RoleTextStyle(FontRole.GLOBAL, base)

/** the app's text styles in [font], kept for callers that pass a single family */
fun appTypography(font: FontFamily): Typography {
    val single = ResolvedRoleFont(fontId = BuiltinInterId, family = font, isDefaultInter = font === BundledInter)
    return appTypography(ResolvedFonts(heading = single, subheading = single, global = single))
}

/** the app's text styles with heading, subheading, and global roles applied */
internal fun appTypography(resolved: ResolvedFonts): Typography {
    return crescentTypography(resolved).toMaterialTypography()
}
