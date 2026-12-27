// CrescentControls.kt
// F1 control primitives for Yume Crescent (new code for Yume, GPL-3.0).
// All colour, type and shape decisions come from CrescentTheme tokens, which
// already resolve LookTheme (module look) overrides first.

package com.mochyy.mochymusic.ui.component.crescent

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mochyy.mochymusic.ui.theme.crescent.CrescentMotionTokens
import com.mochyy.mochymusic.ui.theme.crescent.CrescentTheme

enum class CrescentButtonVariant { Primary, Secondary, Ghost, Glass }

@Composable
private fun quickColorSpec(): androidx.compose.animation.core.AnimationSpec<Color> {
    val reduced = CrescentTheme.motion.reduced
    return tween(durationMillis = if (reduced) 0 else CrescentMotionTokens.QuickMs)
}

@Composable
private fun rememberPressScale(interaction: MutableInteractionSource): Float {
    val pressed by interaction.collectIsPressedAsState()
    val motion = CrescentTheme.motion
    val scale by animateFloatAsState(
        targetValue = if (pressed) CrescentMotionTokens.PressScaleButton else 1f,
        animationSpec = if (pressed) motion.pressDown() else motion.pop(),
        label = "crescentPressScale",
    )
    return scale
}

@Composable
fun CrescentButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: CrescentButtonVariant = CrescentButtonVariant.Primary,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
) {
    val colors = CrescentTheme.colors
    val type = CrescentTheme.type
    val shape = CrescentTheme.shapes.capsule
    val haptics = LocalYumeHaptics.current
    val interaction = remember { MutableInteractionSource() }
    val scale = rememberPressScale(interaction)
    val background: Color = when (variant) {
        CrescentButtonVariant.Primary -> colors.accent
        CrescentButtonVariant.Secondary -> colors.fillSubtle
        CrescentButtonVariant.Ghost -> Color.Transparent
        CrescentButtonVariant.Glass -> colors.surface1.copy(alpha = GlassFallbackAlpha)
    }
    val content: Color = when (variant) {
        CrescentButtonVariant.Primary -> colors.accentInk
        CrescentButtonVariant.Secondary,
        CrescentButtonVariant.Ghost,
        CrescentButtonVariant.Glass -> colors.labelPrimary
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
            .heightIn(min = 44.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = if (enabled) 1f else 0.35f
            }
            .clip(shape)
            .background(background)
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                role = Role.Button,
            ) {
                haptics.perform(YumeHapticAction.Selection)
                onClick()
            }
            .padding(horizontal = 20.dp, vertical = 10.dp),
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = content,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = type.headline,
            color = content,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun CrescentChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
) {
    val colors = CrescentTheme.colors
    val type = CrescentTheme.type
    val shape = CrescentTheme.shapes.capsule
    val haptics = LocalYumeHaptics.current
    val interaction = remember { MutableInteractionSource() }
    val background by animateColorAsState(
        targetValue = if (selected) colors.accent else colors.fillSubtle,
        animationSpec = quickColorSpec(),
        label = "chipBackground",
    )
    val content by animateColorAsState(
        targetValue = if (selected) colors.accentInk else colors.labelPrimary,
        animationSpec = quickColorSpec(),
        label = "chipContent",
    )
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .height(34.dp)
            .graphicsLayer { alpha = if (enabled) 1f else 0.35f }
            .clip(shape)
            .background(background)
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                role = Role.Button,
            ) {
                haptics.perform(YumeHapticAction.Selection)
                onClick()
            }
            .padding(horizontal = 16.dp),
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = content,
                modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(6.dp))
        }
        Text(
            text = label,
            style = type.subhead,
            color = content,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun CrescentSegmented(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    textStyle: TextStyle? = null,
) {
    val colors = CrescentTheme.colors
    val motion = CrescentTheme.motion
    val resolvedTextStyle = textStyle ?: CrescentTheme.type.subhead
    val haptics = LocalYumeHaptics.current
    val count = options.size.coerceAtLeast(1)
    val safeSelected = selectedIndex.coerceIn(0, count - 1)
    val slide by animateFloatAsState(
        targetValue = safeSelected.toFloat(),
        animationSpec = motion.selection(),
        label = "segmentedSlide",
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(36.dp)
            .graphicsLayer { alpha = if (enabled) 1f else 0.35f }
            .clip(CrescentTheme.shapes.capsule)
            .background(colors.surface2)
            .padding(3.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(1f / count)
                .fillMaxHeight()
                .graphicsLayer { translationX = slide * size.width }
                .clip(CrescentTheme.shapes.capsule)
                .background(colors.surface4),
        )
        Row(Modifier.fillMaxSize()) {
            options.forEachIndexed { index, label ->
                val selected = index == safeSelected
                val interaction = remember { MutableInteractionSource() }
                val content by animateColorAsState(
                    targetValue = if (selected) colors.labelPrimary else colors.labelSecondary,
                    animationSpec = quickColorSpec(),
                    label = "segmentedLabel",
                )
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(CrescentTheme.shapes.capsule)
                        .clickable(
                            interactionSource = interaction,
                            indication = null,
                            enabled = enabled && !selected,
                            role = Role.Tab,
                        ) {
                            if (!selected) {
                                haptics.perform(YumeHapticAction.Selection)
                                onSelect(index)
                            }
                        },
                ) {
                    Text(
                        text = label,
                        style = resolvedTextStyle.copy(
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        ),
                        color = content,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
fun CrescentSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = CrescentTheme.colors
    val motion = CrescentTheme.motion
    val haptics = LocalYumeHaptics.current
    val interaction = remember { MutableInteractionSource() }
    val track by animateColorAsState(
        targetValue = if (checked) colors.accent else colors.surface3,
        animationSpec = quickColorSpec(),
        label = "switchTrack",
    )
    val progress by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = motion.selection(),
        label = "switchProgress",
    )
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(width = 48.dp, height = 48.dp)
            .clip(CrescentTheme.shapes.capsule)
            .alpha(if (enabled) 1f else 0.35f)
            .toggleable(
                value = checked,
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                role = Role.Switch,
            ) { next ->
                haptics.perform(if (next) YumeHapticAction.ToggleOn else YumeHapticAction.ToggleOff)
                onCheckedChange(next)
            },
    ) {
        Box(
            modifier = Modifier
                .size(width = 38.dp, height = 24.dp)
                .clip(CrescentTheme.shapes.capsule)
                .background(track),
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 2.dp)
                    .size(20.dp)
                    .graphicsLayer { translationX = progress * 14.dp.toPx() }
                    .clip(CrescentTheme.shapes.capsule)
                    .background(colors.onMediaPrimary),
            )
        }
    }
}

@Composable
fun CrescentSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    onValueChangeFinished: (() -> Unit)? = null,
) {
    val colors = CrescentTheme.colors
    val haptics = LocalYumeHaptics.current
    val span = (valueRange.endInclusive - valueRange.start).takeIf { it > 0f } ?: 1f
    val fraction = ((value - valueRange.start) / span).coerceIn(0f, 1f)
    var widthPx by remember { mutableFloatStateOf(1f) }
    var dragX by remember { mutableFloatStateOf(0f) }
    val currentFraction by rememberUpdatedState(fraction)
    val currentOnValueChange by rememberUpdatedState(onValueChange)
    val currentOnFinished by rememberUpdatedState(onValueChangeFinished)
    val currentRange by rememberUpdatedState(valueRange)
    val currentSpan by rememberUpdatedState(span)

    fun emitFromX(x: Float) {
        val f = (x / widthPx).coerceIn(0f, 1f)
        currentOnValueChange(currentRange.start + f * currentSpan)
    }

    val dragState = rememberDraggableState { delta ->
        dragX += delta
        emitFromX(dragX)
    }
    val thumbRadius = 11.dp
    val trackStroke = 4.dp

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp)
            .alpha(if (enabled) 1f else 0.35f)
            .onSizeChanged { widthPx = it.width.toFloat().coerceAtLeast(1f) }
            .pointerInput(enabled, valueRange) {
                if (enabled) {
                    detectTapGestures { offset ->
                        emitFromX(offset.x)
                        currentOnFinished?.invoke()
                    }
                }
            }
            .draggable(
                state = dragState,
                orientation = Orientation.Horizontal,
                enabled = enabled,
                onDragStarted = {
                    dragX = currentFraction * widthPx
                    haptics.perform(YumeHapticAction.ScrubTick)
                },
                onDragStopped = { currentOnFinished?.invoke() },
            ),
    ) {
        val thumbR = thumbRadius.toPx()
        val stroke = trackStroke.toPx()
        val centerY = size.height / 2f
        val startX = thumbR
        val endX = (size.width - thumbR).coerceAtLeast(startX)
        val usable = (endX - startX).coerceAtLeast(1f)
        val thumbX = startX + usable * fraction
        drawLine(colors.surface3, Offset(startX, centerY), Offset(endX, centerY), stroke, StrokeCap.Round)
        if (fraction > 0f) {
            drawLine(colors.accent, Offset(startX, centerY), Offset(thumbX, centerY), stroke, StrokeCap.Round)
        }
        drawCircle(colors.onMediaPrimary, radius = thumbR, center = Offset(thumbX, centerY))
    }
}

@Composable
fun CrescentRadio(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    enabled: Boolean = true,
) {
    val colors = CrescentTheme.colors
    val type = CrescentTheme.type
    val haptics = LocalYumeHaptics.current
    val interaction = remember { MutableInteractionSource() }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .alpha(if (enabled) 1f else 0.35f)
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                role = Role.RadioButton,
            ) {
                if (!selected) {
                    haptics.perform(YumeHapticAction.Selection)
                    onClick()
                }
            }
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = type.rowTitle,
                color = colors.labelPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = type.footnote,
                    color = colors.labelSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        if (selected) {
            Icon(
                imageVector = YumeIcons.check,
                contentDescription = null,
                tint = colors.accent,
                modifier = Modifier.size(20.dp),
            )
        } else {
            Spacer(Modifier.size(20.dp))
        }
    }
}

@Composable
fun CrescentSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClear: (() -> Unit)? = null,
    clearContentDescription: String = "Hapus",
) {
    val colors = CrescentTheme.colors
    val type = CrescentTheme.type
    val shape = CrescentTheme.shapes.capsule
    val haptics = LocalYumeHaptics.current
    val clearInteraction = remember { MutableInteractionSource() }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .height(40.dp)
            .clip(shape)
            .background(colors.surface2)
            .border(0.5.dp, colors.separatorStrong, shape)
            .padding(start = 12.dp, end = 6.dp),
    ) {
        Icon(
            imageVector = YumeIcons.search,
            contentDescription = null,
            tint = colors.labelTertiary,
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(8.dp))
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart,
        ) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    style = type.body,
                    color = colors.labelTertiary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                enabled = enabled,
                singleLine = true,
                textStyle = type.body.copy(color = colors.labelPrimary),
                cursorBrush = SolidColor(colors.accent),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (value.isNotEmpty()) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(32.dp)
                    .clip(CrescentTheme.shapes.capsule)
                    .clickable(
                        interactionSource = clearInteraction,
                        indication = null,
                        enabled = enabled,
                        role = Role.Button,
                    ) {
                        haptics.perform(YumeHapticAction.Selection)
                        if (onClear != null) onClear() else onValueChange("")
                    },
            ) {
                Icon(
                    imageVector = YumeIcons.close,
                    contentDescription = clearContentDescription,
                    tint = colors.labelSecondary,
                    modifier = Modifier.size(16.dp),
                )
            }
        } else {
            Spacer(Modifier.width(6.dp))
        }
    }
}
