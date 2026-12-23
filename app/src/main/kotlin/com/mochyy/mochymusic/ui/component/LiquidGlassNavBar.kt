// Yume's Liquid Glass nav bar: an expanded glass pill with a lit-tab lens and a folded row of glass orbs with the mini player capsule between them

package com.mochyy.mochymusic.ui.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.compose.rememberAsyncImagePainter
import com.mochyy.mochymusic.LocalGlassState
import com.mochyy.mochymusic.LocalPlayerConnection
import com.mochyy.mochymusic.R
import com.mochyy.mochymusic.models.MediaMetadata
import com.mochyy.mochymusic.playback.PlayerConnection
import com.mochyy.mochymusic.ui.screens.Screens
import com.mochyy.mochymusic.ui.theme.CircleShape
import com.mochyy.mochymusic.ui.theme.LookShapes
import com.mochyy.mochymusic.ui.theme.RoundedCornerShape
import kotlin.math.roundToInt

@Composable
internal fun LiquidGlassNavBar(
    navigationItems: List<Screens>,
    selectedTabRoute: String,
    onItemClick: (Screens, Boolean) -> Unit,
    mode: LiquidGlassMode,
    modifier: Modifier = Modifier,
    onSearchDoubleTap: (() -> Unit)? = null,
    obscured: () -> Boolean = { false },
) {
    // raw index: expanded pieces and drag follow the 1.0.0 bar, roles are only for the collapsed row
    val selectedIndex = navigationItems.indexOfFirst { it.route == selectedTabRoute }
    val searchIndex = navigationItems.indexOfFirst { it == Screens.Search }
    val roles = collapsedTabRoles(selectedIndex, navigationItems.size, searchIndex)
    val glassState = LocalGlassState.current ?: remember { GlassState() }
    val density = LocalDensity.current
    val pill = rememberNavPill(selectedIndex)
    val collapse = LocalChromeScrollCollapse.current
    val isCollapsed = collapse?.collapsed == true
    val foldState = collapse?.fold
    LaunchedEffect(foldState, isCollapsed) {
        foldState?.animateTo(if (isCollapsed) 1f else 0f, spring(dampingRatio = 0.8f, stiffness = 300f))
    }
    val foldProgress: () -> Float = remember(foldState) { { foldState?.value ?: 0f } }
    val showFull by remember(foldState) { derivedStateOf { foldProgress() < 0.999f } }
    val showFolded by remember(foldState) { derivedStateOf { foldProgress() > 0.001f } }
    val fullBarWidth = remember { IntArray(1) }
    val capsuleFinalWidth = remember { IntArray(1) }
    val rowPaddingPx = with(density) { NavRowPadding.toPx() }
    val foldedOrbPx = with(density) { 48.dp.toPx() }
    // where the mini player pill sits in this row's pixels, the folded capsule grows out of it
    val miniFrame = LocalMiniPillFrame.current
    val miniFrom = with(density) {
        MiniFrom(
            left = (miniFrame.start - 24.dp).toPx(),
            right = (miniFrame.end - 24.dp).toPx(),
            top = -(8.dp + miniFrame.height).toPx(),
            height = miniFrame.height.toPx(),
        )
    }
    val sheetState = LocalPlayerBottomSheetState.current
    val onExpandBar: () -> Unit = { collapse?.expand() }
    val onOpenPlayer: () -> Unit = {
        collapse?.expand()
        sheetState?.expandSoft()
    }
    val onSearchTap: () -> Unit = {
        collapse?.expand()
        navigationItems.getOrNull(roles.anchorIndex)?.let { onItemClick(it, false) }
    }

    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Horizontal))
                .padding(horizontal = 24.dp, vertical = 8.dp)
                .align(Alignment.TopCenter)
                .height(NavBarHeight)
                // a scroll heading for the fold squeezes the bar a little first, and the squeeze gives way as it folds
                .graphicsLayer {
                    val squeeze = (collapse?.squeeze ?: 0f) * (1f - foldProgress())
                    val s = 1f - ChromeSqueezeAmount * squeeze
                    scaleX = s
                    scaleY = s
                },
        ) {
            if (showFolded) {
                CollapsedLiquidRow(
                    progress = foldProgress,
                    rowHeight = NavBarHeight,
                    miniFrom = miniFrom,
                    roles = roles,
                    navigationItems = navigationItems,
                    glassState = glassState,
                    mode = mode,
                    obscured = obscured,
                    capsuleFinalWidth = capsuleFinalWidth,
                    onExpandBar = onExpandBar,
                    onOpenPlayer = onOpenPlayer,
                    onSearchTap = onSearchTap,
                    onSearchDoubleTap = onSearchDoubleTap,
                )
            }
            if (showFull) {
                ExpandedLiquidPill(
                    navigationItems = navigationItems,
                    selectedIndex = selectedIndex,
                    selectedTabRoute = selectedTabRoute,
                    onItemClick = onItemClick,
                    onSearchDoubleTap = onSearchDoubleTap,
                    glassState = glassState,
                    mode = mode,
                    obscured = obscured,
                    foldProgress = foldProgress,
                    foldedOrbPx = foldedOrbPx,
                    fullBarWidth = fullBarWidth,
                    pill = pill,
                    rowPaddingPx = rowPaddingPx,
                )
            }
        }
    }
}

@Composable
private fun ExpandedLiquidPill(
    navigationItems: List<Screens>,
    selectedIndex: Int,
    selectedTabRoute: String,
    onItemClick: (Screens, Boolean) -> Unit,
    onSearchDoubleTap: (() -> Unit)?,
    glassState: GlassState,
    mode: LiquidGlassMode,
    obscured: () -> Boolean,
    foldProgress: () -> Float,
    foldedOrbPx: Float,
    fullBarWidth: IntArray,
    pill: NavPillState,
    rowPaddingPx: Float,
    modifier: Modifier = Modifier,
) {
    // read in composition: composable calls cannot live in drawBehind
    val indicatorColor = liquidGlassIndicatorColor()
    val contentColor = liquidGlassContentColor()
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(NavBarHeight)
            .foldInto(foldProgress, foldedOrbPx, fullBarWidth)
            .press3D(maxTilt = 4f, pressedScale = 0.985f)
            .dropShadow(NavBarShape, ChromeShadow)
            .clip(NavBarShape),
    ) {
        LiquidGlassSurface(
            state = glassState,
            mode = mode,
            modifier = Modifier.fillMaxSize(),
            overlay = true,
            obscured = obscured,
        )
        Row(
            modifier = Modifier
                .keepTabsWhileFolding(foldProgress, fullBarWidth, selectedIndex, navigationItems.size, rowPaddingPx)
                .fillMaxSize()
                .padding(horizontal = NavRowPadding)
                .liquidNavHighlight(pill, navigationItems.size, indicatorColor)
                .navPillDrag(pill, navigationItems.size, selectedIndex) { index ->
                    navigationItems.getOrNull(index)?.let { onItemClick(it, index == selectedIndex) }
                },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            navigationItems.forEach { screen ->
                LiquidNavTab(
                    screen = screen,
                    isSelected = screen.route == selectedTabRoute,
                    onItemClick = onItemClick,
                    onDoubleTap = onSearchDoubleTap.takeIf { screen == Screens.Search },
                    contentColor = contentColor,
                )
            }
        }
    }
}

// the lit tab's wash in the glass indicator colour, lifted under a finger like the bar's own pill
private fun Modifier.liquidNavHighlight(pill: NavPillState, tabCount: Int, indicator: Color): Modifier = drawBehind {
    val rect = pill.rect(size, tabCount, this) ?: return@drawBehind
    val lift = pill.lift.value
    // lifted, it swells a little past its slot and brightens, as if it rose off the bar
    val grow = lift * 3.dp.toPx()
    val corner = if (LookShapes.square) 0f else rect.height / 2f + grow
    drawRoundRect(
        color = indicator.copy(alpha = (indicator.alpha * (1f + 0.7f * lift)).coerceAtMost(1f)),
        topLeft = Offset(rect.left - grow, rect.top - grow),
        size = Size(rect.width + grow * 2f, rect.height + grow * 2f),
        cornerRadius = CornerRadius(corner),
        alpha = pill.shown.value,
    )
}

@Composable
private fun RowScope.LiquidNavTab(
    screen: Screens,
    isSelected: Boolean,
    onItemClick: (Screens, Boolean) -> Unit,
    onDoubleTap: (() -> Unit)?,
    contentColor: Color,
) {
    val viewConfiguration = LocalViewConfiguration.current
    val haptics = LocalMochyHaptics.current
    val interactionSource = remember { MutableInteractionSource() }
    val lastTap = remember { longArrayOf(0L) }
    val lit = animateFloatAsState(
        targetValue = if (isSelected) 1f else 0f,
        animationSpec = tween(200),
        label = "liquid_nav_lit",
    )
    val labelAlpha = animateFloatAsState(
        targetValue = if (isSelected) 1f else LiquidGlassUnselectedAlpha,
        animationSpec = tween(200),
        label = "liquid_nav_label",
    )
    Box(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .pressBounce(interactionSource, pressedScale = 0.88f)
            .clickable(
                interactionSource = interactionSource,
                indication = RemoteFocus,
            ) {
                tabTapped(lastTap, viewConfiguration.doubleTapTimeoutMillis, onDoubleTap, haptics) {
                    onItemClick(screen, isSelected)
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            if (screen == Screens.Library) {
                LibraryDownloadIcon { LiquidTabIcon(screen, { lit.value }, contentColor) }
            } else {
                LiquidTabIcon(screen, { lit.value }, contentColor)
            }
            Spacer(Modifier.height(1.dp))
            Text(
                text = stringResource(screen.titleId),
                color = contentColor.copy(alpha = labelAlpha.value),
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

// both icons stay loaded so lighting a tab never flashes an empty frame while the filled one loads
@Composable
private fun LiquidTabIcon(
    screen: Screens,
    lit: () -> Float,
    tint: Color,
) {
    val unlitIcon = rememberAsyncImagePainter(model = screen.iconIdInactive)
    val litIcon = rememberAsyncImagePainter(model = screen.iconIdActive)
    val iconSize = if (screen == Screens.Home || screen == Screens.Search) 22.dp else 24.dp
    Box(contentAlignment = Alignment.Center) {
        Icon(
            painter = unlitIcon,
            contentDescription = stringResource(screen.titleId),
            tint = tint,
            modifier = Modifier
                .size(iconSize)
                .graphicsLayer {
                    alpha = LiquidGlassUnselectedAlpha * (1f - lit())
                    compositingStrategy = CompositingStrategy.ModulateAlpha
                },
        )
        Icon(
            painter = litIcon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier
                .size(iconSize)
                .graphicsLayer {
                    alpha = lit()
                    compositingStrategy = CompositingStrategy.ModulateAlpha
                },
        )
    }
}

/** compact scroll-collapsed row: the selected orb, the mini player as a capsule and the right anchor orb, each placed by the fold's progress */
@Composable
private fun CollapsedLiquidRow(
    progress: () -> Float,
    rowHeight: Dp,
    miniFrom: MiniFrom,
    roles: CollapsedTabRoles,
    navigationItems: List<Screens>,
    glassState: GlassState,
    mode: LiquidGlassMode,
    obscured: () -> Boolean,
    capsuleFinalWidth: IntArray,
    onExpandBar: () -> Unit,
    onOpenPlayer: () -> Unit,
    onSearchTap: () -> Unit,
    onSearchDoubleTap: (() -> Unit)?,
) {
    val connection = LocalPlayerConnection.current
    val media by (connection?.mediaMetadata ?: EmptyNavMetaFlow).collectAsState()
    val playing by (connection?.isPlaying ?: EmptyNavBoolFlow).collectAsState()
    val showInlineMini = media != null

    Layout(
        modifier = Modifier
            .fillMaxWidth()
            .height(rowHeight),
        content = {
            // the folding bar becomes this orb on its last frame, so it only shows once the fold has landed
            Box(Modifier.graphicsLayer { alpha = if (progress() >= 0.999f) 1f else 0f }) {
                navigationItems.getOrNull(roles.selectedIndex)?.let { screen ->
                    LiquidOrb(
                        screen = screen,
                        selected = true,
                        glassState = glassState,
                        mode = mode,
                        obscured = obscured,
                        onTap = onExpandBar,
                        onDoubleTap = null,
                    )
                }
            }
            Box {
                media?.let { current ->
                    InlineLiquidCapsule(
                        current = current,
                        playing = playing,
                        connection = connection,
                        capsuleFinalWidth = capsuleFinalWidth,
                        glassState = glassState,
                        mode = mode,
                        obscured = obscured,
                        onOpenPlayer = onOpenPlayer,
                    )
                }
            }
            Box {
                navigationItems.getOrNull(roles.anchorIndex)?.let { screen ->
                    LiquidOrb(
                        screen = screen,
                        selected = false,
                        glassState = glassState,
                        mode = mode,
                        obscured = obscured,
                        onTap = onSearchTap,
                        onDoubleTap = onSearchDoubleTap.takeIf { screen == Screens.Search },
                    )
                }
            }
        },
    ) { measurables, constraints ->
        val c = progress()
        val e = c * c * (3f - 2f * c)
        val width = constraints.maxWidth
        val height = rowHeight.roundToPx()
        val orb = 48.dp.toPx()
        val gap = 14.dp.toPx()
        val middle = (height - orb) / 2f
        // the anchor orb buds off the bar's right end while the bar pulls away
        val bud = ((c - 0.05f) / 0.7f).coerceIn(0f, 1f).let { it * it * (3f - 2f * it) }
        val rightOrbWidth = if (roles.anchorIndex >= 0) orb * bud else 0f
        val rightEdgeAfterOrb = if (roles.anchorIndex >= 0) width - orb - gap else width.toFloat()
        // the capsule reshapes from the mini player's own pill above the bar into the gap between the orbs
        val capLeft = lerpPx(miniFrom.left, orb + gap, e)
        val capRight = lerpPx(width - miniFrom.right, rightEdgeAfterOrb, e)
        val capTop = lerpPx(miniFrom.top, middle, e)
        val capHeight = lerpPx(miniFrom.height, orb, e)
        capsuleFinalWidth[0] = (rightEdgeAfterOrb - orb - gap).roundToInt().coerceAtLeast(0)

        val left = measurables[0].measure(Constraints.fixed(orb.roundToInt(), orb.roundToInt()))
        val capW = (capRight - capLeft).roundToInt().coerceAtLeast(0)
        val capsule = if (showInlineMini && capW > 0) {
            measurables[1].measure(Constraints.fixed(capW, capHeight.roundToInt().coerceAtLeast(1)))
        } else null
        val right = if (rightOrbWidth >= 1f) {
            measurables[2].measure(Constraints.fixed(rightOrbWidth.roundToInt().coerceAtLeast(1), orb.roundToInt()))
        } else null
        layout(width, height) {
            left.place(0, middle.roundToInt())
            capsule?.place(capLeft.roundToInt(), capTop.roundToInt())
            right?.place((width - rightOrbWidth).roundToInt(), middle.roundToInt())
        }
    }
}

/** a round glass orb for the selected tab or the collapsed Search anchor */
@Composable
private fun LiquidOrb(
    screen: Screens,
    selected: Boolean,
    glassState: GlassState,
    mode: LiquidGlassMode,
    obscured: () -> Boolean,
    onTap: () -> Unit,
    onDoubleTap: (() -> Unit)?,
) {
    val viewConfiguration = LocalViewConfiguration.current
    val haptics = LocalMochyHaptics.current
    val interaction = remember { MutableInteractionSource() }
    val lastTap = remember { longArrayOf(0L) }
    val lit = animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = tween(200),
        label = "liquid_orb_lit",
    )
    val ink = liquidGlassContentColor()
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .press3D(maxTilt = 4f, pressedScale = 0.94f)
            .dropShadow(CircleShape, ChromeShadow)
            .clip(CircleShape)
            .clickable(interactionSource = interaction, indication = RemoteFocus) {
                tabTapped(lastTap, viewConfiguration.doubleTapTimeoutMillis, onDoubleTap, haptics, onTap)
            },
    ) {
        LiquidGlassSurface(
            state = glassState,
            mode = mode,
            modifier = Modifier.fillMaxSize(),
            overlay = true,
            obscured = obscured,
        )
        if (screen == Screens.Library) {
            LibraryDownloadIcon { LiquidTabIcon(screen, { lit.value }, ink) }
        } else {
            LiquidTabIcon(screen, { lit.value }, ink)
        }
    }
}

/** the collapsed mini player capsule: cover, title and artist, and play/pause in place; tap or swipe up opens the player */
@Composable
private fun InlineLiquidCapsule(
    current: MediaMetadata,
    playing: Boolean,
    connection: PlayerConnection?,
    capsuleFinalWidth: IntArray,
    glassState: GlassState,
    mode: LiquidGlassMode,
    obscured: () -> Boolean,
    onOpenPlayer: () -> Unit,
) {
    val shape = RoundedCornerShape(50)
    val ink = liquidGlassContentColor()
    val muted = ink.copy(alpha = LiquidGlassUnselectedAlpha)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .press3D(maxTilt = 3f, pressedScale = 0.985f)
            .dropShadow(shape, ChromeShadow)
            .clip(shape)
            .pointerInput(connection) {
                var totalY = 0f
                detectVerticalDragGestures(
                    onDragStart = { totalY = 0f },
                    onVerticalDrag = { _, dragAmount -> totalY += dragAmount },
                    onDragEnd = {
                        if (totalY < -24.dp.toPx()) onOpenPlayer()
                        totalY = 0f
                    },
                    onDragCancel = { totalY = 0f },
                )
            }
            .clickable { onOpenPlayer() },
    ) {
        LiquidGlassSurface(
            state = glassState,
            mode = mode,
            modifier = Modifier.fillMaxSize(),
            overlay = true,
            obscured = obscured,
        )
        Row(
            modifier = Modifier
                // laid out at the capsule's final width and pinned to its left, so the words don't squeeze while it reshapes
                .atLeastWidth(capsuleFinalWidth)
                .fillMaxSize()
                .padding(start = 8.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            AsyncImage(
                model = current.thumbnailUrl,
                contentDescription = current.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(Color.White.copy(alpha = 0.08f)),
            )
            Column(Modifier.weight(1f)) {
                Text(
                    text = current.title,
                    color = ink,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                val artistLine = current.artists.joinToString(", ") { it.name }
                if (artistLine.isNotBlank()) {
                    Text(
                        text = artistLine,
                        color = muted,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .clickable { connection?.togglePlayPause() },
            ) {
                Icon(
                    painter = painterResource(if (playing) R.drawable.pause else R.drawable.play),
                    contentDescription = null,
                    tint = ink,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}
