package com.mochyy.mochymusic.ui.component.crescent

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mochyy.mochymusic.LocalPlayerAwareWindowInsets
import com.mochyy.mochymusic.ui.theme.crescent.CrescentMotionTokens
import com.mochyy.mochymusic.ui.theme.crescent.CrescentTheme

const val LargeTitleBarHeightDp = 56f
const val LargeTitleTopGapDp = 4f
const val LargeTitleBottomGapDp = 12f
const val LargeTitleBottomInsetExtraDp = 16f

fun largeTitleIsCollapsed(
    firstVisibleItemIndex: Int,
    firstVisibleItemScrollOffsetPx: Int,
    largeTitleHeightPx: Int,
): Boolean = firstVisibleItemIndex > 0 ||
    (largeTitleHeightPx > 0 && firstVisibleItemScrollOffsetPx >= largeTitleHeightPx)

@Composable
fun LargeTitleScaffold(
    title: String,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    listState: LazyListState = rememberLazyListState(),
    collapsedBarColor: Color = CrescentTheme.colors.bgBase.copy(alpha = 0.94f),
    content: LazyListScope.() -> Unit,
) {
    val density = LocalDensity.current
    val statusBarTopDp = with(density) { WindowInsets.statusBars.getTop(density).toDp() }
    val playerBottomInsetDp = with(density) {
        LocalPlayerAwareWindowInsets.current.getBottom(density).toDp()
    }
    var largeTitleHeightPx by remember { mutableIntStateOf(0) }
    val collapsed by remember(listState) {
        derivedStateOf {
            largeTitleIsCollapsed(
                firstVisibleItemIndex = listState.firstVisibleItemIndex,
                firstVisibleItemScrollOffsetPx = listState.firstVisibleItemScrollOffset,
                largeTitleHeightPx = largeTitleHeightPx,
            )
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
        ) {
            item(key = "crescent-large-title") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .onSizeChanged { largeTitleHeightPx = it.height }
                        .padding(
                            start = CrescentTheme.spacing.gutter,
                            end = CrescentTheme.spacing.gutter,
                            top = statusBarTopDp + (LargeTitleBarHeightDp + LargeTitleTopGapDp).dp,
                            bottom = LargeTitleBottomGapDp.dp,
                        ),
                ) {
                    Text(
                        text = title,
                        style = CrescentTheme.type.display,
                        color = CrescentTheme.colors.labelPrimary,
                    )
                }
            }
            content()
            item(key = "crescent-bottom-spacer") {
                Spacer(Modifier.height(playerBottomInsetDp + LargeTitleBottomInsetExtraDp.dp))
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .background(if (collapsed) collapsedBarColor else Color.Transparent)
                .windowInsetsPadding(WindowInsets.statusBars)
                .height(LargeTitleBarHeightDp.dp)
                .padding(
                    start = if (onBack == null) CrescentTheme.spacing.gutter else 4.dp,
                    end = 8.dp,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = YumeIcons.chevronLeft,
                        contentDescription = "Kembali",
                        tint = CrescentTheme.colors.labelPrimary,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
            AnimatedVisibility(
                visible = collapsed,
                enter = fadeIn(tween(CrescentMotionTokens.TitleInMs)),
                exit = fadeOut(tween(CrescentMotionTokens.TitleOutMs)),
            ) {
                Text(
                    text = title,
                    style = CrescentTheme.type.headline,
                    color = CrescentTheme.colors.labelPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.weight(1f))
            actions()
        }
    }
}
