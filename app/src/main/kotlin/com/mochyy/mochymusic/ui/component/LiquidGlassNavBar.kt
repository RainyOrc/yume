/*
 * Yume's liquid glass navigation bar, on BitChord's GlassNavBar (GPL-3.0),
 * which itself carries EchoMusicApp/Echo-Music's AppFloatingNavBar and
 * FloatingMiniPlayer structure (GPL-3.0) over the FloatingTabBar vendored in
 * [com.mochyy.mochymusic.ui.component.floatingtabbar]. Yume's own screens,
 * icons, player connection and glass mode are wired through it in place of
 * BitChord's tabs, song model and transport.
 */
@file:OptIn(ExperimentalSharedTransitionApi::class)

package com.mochyy.mochymusic.ui.component

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.compose.rememberAsyncImagePainter
import com.mochyy.mochymusic.LocalPlayerConnection
import com.mochyy.mochymusic.R
import com.mochyy.mochymusic.models.MediaMetadata
import com.mochyy.mochymusic.ui.component.floatingtabbar.FloatingTabBar
import com.mochyy.mochymusic.ui.component.floatingtabbar.FloatingTabBarDefaults
import com.mochyy.mochymusic.ui.component.floatingtabbar.FloatingTabBarInlineBehavior
import com.mochyy.mochymusic.ui.component.floatingtabbar.NAV_BAR_GUTTER
import com.mochyy.mochymusic.ui.component.floatingtabbar.NAV_BAR_LIFT
import com.mochyy.mochymusic.ui.component.floatingtabbar.PILL_INSET
import com.mochyy.mochymusic.ui.component.floatingtabbar.TAB_ICON_LABEL_GAP
import com.mochyy.mochymusic.ui.component.floatingtabbar.TAB_ICON_SIZE
import com.mochyy.mochymusic.ui.component.floatingtabbar.TAB_VERTICAL_PADDING
import com.mochyy.mochymusic.ui.component.floatingtabbar.floatingBarInsets
import com.mochyy.mochymusic.ui.component.floatingtabbar.rememberFloatingTabBarScrollConnection
import com.mochyy.mochymusic.ui.component.floatingtabbar.tabLabelStyle
import com.mochyy.mochymusic.ui.screens.Screens
import com.mochyy.mochymusic.ui.theme.crescent.CrescentTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * The liquid glass navigation bar: the iOS 26 shape where the now playing
 * controls and the tabs are one component rather than two stacked bars.
 *
 * Expanded, it is a full width now playing pill sitting over the tab pill, with
 * Search folded into the pill at its own position in the tab order. Scrolling
 * down collapses it inline — the tabs fold down to just the selected one, the
 * now playing controls narrow into the gap between it and Search, and the
 * whole thing becomes a single row. Scrolling back up expands it. The collapse
 * is driven by [LocalChromeScrollCollapse]; the inline/expanded state is kept
 * in step with it through [scrollConnection].
 *
 * Every surface here samples the app backdrop through [Modifier.liquidGlass].
 * [mode] carries Yume's full or performance rendering mode into the selection
 * pill's lens as well.
 */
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
    val selectedIndex = navigationItems.indexOfFirst { it.route == selectedTabRoute }
    val searchIndex = navigationItems.indexOfFirst { it == Screens.Search }
    val standaloneIndex = if (searchIndex >= 0) searchIndex else navigationItems.lastIndex

    val pillShape = remember { RoundedCornerShape(percent = 50) }
    val contentColor = glassContentColor()
    val unselectedColor = contentColor.copy(alpha = LiquidGlassUnselectedAlpha)
    // Crescent: selected icon and label use the single accent (resolved through LookTheme by the theme).
    val selectedColor = CrescentTheme.colors.accent

    val connection = LocalPlayerConnection.current
    val media by (connection?.mediaMetadata ?: EmptyNavMetaFlow).collectAsState()
    val playing by (connection?.isPlaying ?: EmptyNavBoolFlow).collectAsState()
    val sheetState = LocalPlayerBottomSheetState.current

    val collapse = LocalChromeScrollCollapse.current
    val collapseState = rememberUpdatedState(collapse)
    // Frozen for the connection's lifetime so a collapse change never recreates
    // it; the two flows below keep its inline state and collapse in step.
    val initialInline = remember(collapse) { collapse?.collapsed == true }
    val scrollConnection = rememberFloatingTabBarScrollConnection(
        initialIsInline = initialInline,
        inlineBehavior = FloatingTabBarInlineBehavior.Never,
    )
    LaunchedEffect(scrollConnection) {
        snapshotFlow { scrollConnection.isInline }
            .distinctUntilChanged()
            .collect { inline ->
                val current = collapseState.value ?: return@collect
                if (inline) current.collapse() else current.expand()
            }
    }
    LaunchedEffect(scrollConnection) {
        snapshotFlow { collapseState.value?.collapsed }
            .distinctUntilChanged()
            .collect { collapsed ->
                if (collapsed == true) scrollConnection.inline() else scrollConnection.expand()
            }
    }

    // The tab content lambdas below are captured once per contentKey and held
    // until it changes, so callbacks and haptics are read through state that is
    // always current instead of closing over this call's values.
    val currentOnItemClick = rememberUpdatedState(onItemClick)
    val currentOnSearchDoubleTap = rememberUpdatedState(onSearchDoubleTap)
    val currentHaptics = rememberUpdatedState(LocalMochyHaptics.current)
    val currentViewConfiguration = rememberUpdatedState(LocalViewConfiguration.current)
    val lastTap = remember { longArrayOf(0L) }
    val obscuredState = rememberUpdatedState(obscured)

    val onExpand: () -> Unit = {
        collapse?.expand()
        sheetState?.expandSoft()
    }

    // A factory, not a value — see the note in FloatingTabBar's header. Each of
    // the three surfaces gets its own glass modifier and so its own shape cache.
    val glassSurface: @Composable () -> Modifier = {
        if (obscuredState.value()) Modifier else Modifier.liquidGlass(shape = pillShape)
    }

    CompositionLocalProvider(LocalLiquidGlassMode provides mode) {
        Box(modifier = modifier) {
            FloatingTabBar(
                selectedTabKey = selectedIndex,
                scrollConnection = scrollConnection,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(floatingBarInsets)
                    .padding(horizontal = NAV_BAR_GUTTER)
                    .padding(bottom = NAV_BAR_LIFT)
                    .fillMaxWidth(),
                tabBarContentModifier = glassSurface,
                inlineAccessory = media?.let { current ->
                    { accessoryModifier, _ ->
                        GlassNowPlaying(
                            current = current,
                            isInline = true,
                            isPlaying = playing,
                            contentColor = contentColor,
                            onExpand = onExpand,
                            modifier = accessoryModifier.then(glassSurface()),
                        )
                    }
                },
                expandedAccessory = media?.let { current ->
                    { accessoryModifier, _ ->
                        GlassNowPlaying(
                            current = current,
                            isInline = false,
                            isPlaying = playing,
                            contentColor = contentColor,
                            onExpand = onExpand,
                            modifier = accessoryModifier.fillMaxWidth().then(glassSurface()),
                        )
                    }
                },
                // Transparent: the glass surface underneath is the background,
                // and a colour over it would be the thing you saw instead of
                // the backdrop.
                colors = FloatingTabBarDefaults.colors(
                    backgroundColor = Color.Transparent,
                    accessoryBackgroundColor = Color.Transparent,
                    indicatorColor = glassIndicatorColor(),
                ),
                // Flat, because the glass is not. Every surface here already
                // draws its own Shadow.Default as part of the backdrop pass.
                elevations = FloatingTabBarDefaults.elevations(
                    inlineElevation = 0.dp,
                    expandedElevation = 0.dp,
                ),
                sizes = FloatingTabBarDefaults.sizes(
                    tabBarContentPadding = PaddingValues(PILL_INSET),
                    tabExpandedContentPadding = PaddingValues(vertical = TAB_VERTICAL_PADDING),
                    // Collapsed, the row is narrower and more spaced: 48dp
                    // circles 28dp in from the screen's sides, 14dp apart,
                    // centred on the expanded bar's middle line.
                    inlineComponentSpacing = INLINE_SPACING,
                    inlineBarPadding = PaddingValues(
                        start = INLINE_GUTTER - NAV_BAR_GUTTER,
                        end = INLINE_GUTTER - NAV_BAR_GUTTER,
                        bottom = INLINE_LIFT,
                    ),
                ),
                // Held too: declared Any?, so a fresh list every pass would be a
                // changed argument by identity and defeat skipping on its own.
                contentKey = remember(selectedIndex, navigationItems, contentColor, selectedColor) {
                    listOf(selectedIndex, navigationItems, contentColor, selectedColor)
                },
                // Expanded, Search shares the tab pill at its own index;
                // collapsed, it is the circle at the end of the row.
                mergeStandaloneWhenExpanded = true,
            ) {
                navigationItems.forEachIndexed { index, screen ->
                    val isSelected = index == selectedIndex
                    val tint = if (isSelected) selectedColor else unselectedColor
                    val onClick = {
                        tabTapped(
                            lastTap = lastTap,
                            doubleTapTimeoutMillis = currentViewConfiguration.value.doubleTapTimeoutMillis,
                            onDoubleTap = if (screen == Screens.Search) currentOnSearchDoubleTap.value else null,
                            haptics = currentHaptics.value,
                        ) {
                            currentOnItemClick.value(screen, isSelected)
                        }
                    }
                    val icon: @Composable () -> Unit = {
                        val iconPainter = rememberAsyncImagePainter(
                            model = if (isSelected) screen.iconIdActive else screen.iconIdInactive,
                        )
                        val glyph: @Composable () -> Unit = {
                            Icon(
                                painter = iconPainter,
                                contentDescription = stringResource(screen.titleId),
                                tint = tint,
                                modifier = Modifier.size(TAB_ICON_SIZE),
                            )
                        }
                        if (screen == Screens.Library) {
                            LibraryDownloadIcon { glyph() }
                        } else {
                            glyph()
                        }
                    }
                    val title: @Composable () -> Unit = {
                        Text(
                            text = stringResource(screen.titleId),
                            style = tabLabelStyle(),
                            color = tint,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            // The library's Tab stacks the glyph and the label
                            // with nothing between them; the plain bar spaces
                            // them, and this is where that gap goes.
                            modifier = Modifier.padding(top = TAB_ICON_LABEL_GAP),
                        )
                    }
                    if (index == standaloneIndex) {
                        // Titled for the expanded bar, where it folds back
                        // into the pill at the same index.
                        standaloneTab(key = index, icon = icon, onClick = onClick, title = title)
                    } else {
                        tab(key = index, icon = icon, title = title, onClick = onClick)
                    }
                }
            }
        }
    }
}

/**
 * The now playing controls docked into [LiquidGlassNavBar] as its accessory.
 *
 * Two densities of the same row rather than two components, so the shared
 * element carrying it between the bar's states has one thing to interpolate:
 * [isInline] drops the skip button and draws the play button smaller. The
 * artwork and the type are the same at both, matching BitChord's accessory and
 * Apple Music's, which only change width between their two placements.
 *
 * The gestures and the tap belong to the whole glass surface, not the row
 * centred in it. Inline, that row is shorter than the pill it sits in, and a
 * pull started in the strip above or below it would otherwise go nowhere on a
 * bar only 48dp tall to begin with.
 */
@Composable
private fun GlassNowPlaying(
    current: MediaMetadata,
    isInline: Boolean,
    isPlaying: Boolean,
    contentColor: Color,
    onExpand: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val connection = LocalPlayerConnection.current
    val haptics = LocalMochyHaptics.current
    val pressSource = remember { MutableInteractionSource() }
    val currentOnExpand = rememberUpdatedState(onExpand)
    val isPressed by pressSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 1.04f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "accessoryPressScale",
    )

    // Crescent: expanded uses rowTitle/footnote; inline keeps the tighter 13sp/12sp row.
    val titleStyle = if (isInline) {
        CrescentTheme.type.footnote.copy(
            fontWeight = ACCESSORY_TITLE_WEIGHT,
            letterSpacing = ACCESSORY_TITLE_TRACKING,
        )
    } else {
        CrescentTheme.type.rowTitle.copy(fontWeight = FontWeight.SemiBold)
    }
    val artistStyle = if (isInline) {
        CrescentTheme.type.caption.copy(letterSpacing = ACCESSORY_ARTIST_TRACKING)
    } else {
        CrescentTheme.type.footnote
    }
    val artSize = if (isInline) ACCESSORY_ART_SIZE else EXPANDED_ART_SIZE
    val artCorner = if (isInline) ACCESSORY_ART_CORNER else EXPANDED_ART_CORNER
    val glyphSlot = if (isInline) 32.dp else 40.dp
    val glyphSize = if (isInline) 24.dp else EXPANDED_GLYPH_SIZE
    val artistLine = current.artists.joinToString(", ") { it.name }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .pointerInput(connection) {
                var totalY = 0f
                detectVerticalDragGestures(
                    onDragStart = { totalY = 0f },
                    onVerticalDrag = { _, dragAmount -> totalY += dragAmount },
                    onDragEnd = {
                        if (totalY < -24.dp.toPx()) currentOnExpand.value()
                        totalY = 0f
                    },
                    onDragCancel = { totalY = 0f },
                )
            }
            // Outside the press scale, which lifts the glass along with
            // everything else.
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .then(modifier)
            .clickable(
                interactionSource = pressSource,
                indication = null,
                onClick = { currentOnExpand.value() },
            ),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    // The artwork sits at the end of a capsule, which curves
                    // away from it; at 8dp its corner met the curve.
                    start = 16.dp,
                    end = if (isInline) 8.dp else 12.dp,
                    // Expanded, the 40dp play button and these come to the
                    // 48dp Apple's accessory is.
                    top = 4.dp,
                    bottom = 4.dp,
                ),
        ) {
            AsyncImage(
                model = current.thumbnailUrl,
                contentDescription = current.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(artSize)
                    .clip(RoundedCornerShape(artCorner))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
            )
            Spacer(Modifier.width(if (isInline) 8.dp else 9.dp))
            // Title and artist at both densities, in BitChord's small, openly
            // spaced type. The inline row shares its width with the tab pill
            // and the Search circle, so a long line fades out at its end.
            Column(Modifier.weight(1f)) {
                Text(
                    text = current.title,
                    style = titleStyle,
                    color = contentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (artistLine.isNotBlank()) {
                    Text(
                        text = artistLine,
                        style = artistStyle,
                        color = contentColor.copy(alpha = 0.7f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            IconButton(
                onClick = {
                    haptics.play(if (isPlaying) HapticCue.PAUSE else HapticCue.PLAY)
                    connection?.togglePlayPause()
                },
                modifier = Modifier.size(glyphSlot),
            ) {
                Icon(
                    painter = painterResource(if (isPlaying) R.drawable.pause else R.drawable.play),
                    contentDescription = stringResource(if (isPlaying) R.string.pause else R.string.play),
                    tint = contentColor,
                    modifier = Modifier.size(glyphSize),
                )
            }
            // Dropped inline: the collapsed row is sharing its width with the
            // tab pill and the Search circle, and the title is what has to
            // survive that, not a second transport button.
            if (!isInline) {
                // Glyph centres 44dp apart, matching BitChord's accessory.
                Spacer(Modifier.width(4.dp))
                IconButton(
                    onClick = {
                        haptics.play(HapticCue.SKIP)
                        connection?.seekToNext()
                    },
                    modifier = Modifier.size(glyphSlot),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.skip_next),
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(glyphSize),
                    )
                }
            }
        }
        if (!isInline) {
            val (positionMs, durationMs) = rememberAccessoryProgress(connection)
            val fraction = if (durationMs > 0L) {
                (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
            } else {
                0f
            }
            Canvas(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp)
                    .height(2.dp),
            ) {
                val radius = CornerRadius(size.height / 2f, size.height / 2f)
                drawRoundRect(
                    color = contentColor.copy(alpha = 0.18f),
                    cornerRadius = radius,
                )
                if (fraction > 0f) {
                    drawRoundRect(
                        color = contentColor.copy(alpha = 0.92f),
                        size = Size(size.width * fraction, size.height),
                        cornerRadius = radius,
                    )
                }
            }
        }
    }
}

/** Polls the player connection at half a second for the expanded accessory's 2dp progress line. */
@Composable
private fun rememberAccessoryProgress(
    connection: com.mochyy.mochymusic.playback.PlayerConnection?,
): Pair<Long, Long> {
    var progress by remember(connection) { mutableStateOf(0L to 0L) }
    LaunchedEffect(connection) {
        if (connection == null) return@LaunchedEffect
        while (true) {
            progress = connection.effectivePositionMs.coerceAtLeast(0L) to
                connection.effectiveDurationMs.coerceAtLeast(0L)
            delay(500L)
        }
    }
    return progress
}

/** The collapsed row's margin at either side of the screen, and its items' spacing. */
private val INLINE_GUTTER = 28.dp
private val INLINE_SPACING = 14.dp

/**
 * Half the difference between the expanded tab row, 62dp, and the collapsed
 * one, 48 — a 28dp glyph in 10dp of padding — so the one folds onto the other's
 * centre line.
 */
private val INLINE_LIFT = 7.dp

/**
 * The accessory's type, measured off Apple's, collapsed and expanded alike:
 * 13pt over 12pt, set looser than the scale's 16 and 14 as SF Pro Text spaces
 * these sizes — the title less so than measured, tuned by eye on device: in
 * Semibold +0.4 read loose and the cut's own spacing tight.
 */
private val ACCESSORY_TITLE_SIZE = 13.sp

/**
 * W700, which in this app's family draws the Semibold cut: Apple's accessory
 * sets its title in Semibold, and the scale's W600 — the Medium cut — read
 * thin at 13sp.
 */
private val ACCESSORY_TITLE_WEIGHT = FontWeight.W700
private val ACCESSORY_TITLE_TRACKING = 0.15.sp
private val ACCESSORY_ARTIST_SIZE = 12.sp
private val ACCESSORY_ARTIST_TRACKING = 0.35.sp

/** The accessory's artwork, about Apple's 30pt at both densities, and its corner. */
private val ACCESSORY_ART_SIZE = 30.4.dp
private val ACCESSORY_ART_CORNER = 5.7.dp

/** Crescent expanded mini player: 40dp cover at 8dp, inline keeps the compact 30.4dp/5.7dp. */
private val EXPANDED_ART_SIZE = 40.dp
private val EXPANDED_ART_CORNER = 8.dp

/** The expanded play glyph: its triangle about Apple's 15pt tall. */
private val EXPANDED_GLYPH_SIZE = 29.dp
