// the tilted card the audio lab headers show, it always dips under the sheet's top edge so the sheet cuts it off whatever height the title is

package com.mochyy.mochymusic.ui.screens.audiolab

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.mochyy.mochymusic.ui.theme.crescent.CrescentTheme

/** where a card stands in the header picture: low in its corner, its bottom well under the sheet */
internal val LabCardStart = 22.dp
internal val LabCardBottom = 18.dp

internal val LabCardWidth = 128.dp
internal val LabCardHeight = 186.dp
internal val LabCardBars: Color
    @Composable
    @ReadOnlyComposable
    get() = CrescentTheme.colors.labelTertiary

internal val LabCardInk: Color
    @Composable
    @ReadOnlyComposable
    get() = CrescentTheme.colors.labelSecondary

/** the card itself, before what's on it */
@Composable
internal fun LabHeaderCardFrame(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    val colors = CrescentTheme.colors
    val cardShape = CrescentTheme.shapes.artwork
    Box(
        modifier = modifier
            .size(LabCardWidth, LabCardHeight)
            .clip(cardShape)
            .background(colors.surface2)
            .border(1.5.dp, colors.separator, cardShape),
        content = content,
    )
}

/** what's on a card: topStart and topEnd in small type, label under them, bars in the panel that fills the rest, leave the text ones out for a card that's only bars */
@Composable
internal fun LabCardFace(
    modifier: Modifier = Modifier,
    topStart: String? = null,
    topEnd: String? = null,
    label: String? = null,
    bars: @Composable (Modifier) -> Unit,
) {
    val colors = CrescentTheme.colors
    Column(modifier.fillMaxSize().padding(12.dp)) {
        if (topStart != null || topEnd != null) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                topStart?.let { Text(it, style = CrescentTheme.type.tabLabel, color = colors.labelSecondary, maxLines = 1) }
                Spacer(Modifier.weight(1f))
                topEnd?.let { Text(it, style = CrescentTheme.type.tabLabel, color = colors.labelSecondary, maxLines = 1) }
            }
        }
        if (label != null) {
            Text(
                label.uppercase(),
                style = CrescentTheme.type.headline.copy(
                    fontWeight = FontWeight.SemiBold,
                    // a long name gets smaller rather than cut, loudness still fits
                    fontSize = (20f * (7f / label.length).coerceAtMost(1f)).coerceAtLeast(13f).sp,
                    letterSpacing = (-0.01).em,
                ),
                color = colors.labelPrimary,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
            Spacer(Modifier.height(8.dp))
        }
        Box(
            Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(CrescentTheme.shapes.card)
                .background(colors.bgBase),
        ) {
            bars(Modifier.fillMaxSize().padding(start = 10.dp, end = 10.dp, top = 14.dp))
        }
    }
}
