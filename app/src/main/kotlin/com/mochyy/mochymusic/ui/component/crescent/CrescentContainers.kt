// CrescentContainers.kt
// F1 container and state primitives for Yume Crescent (new code for Yume, GPL-3.0).
// Solid surfaces only: glass never wraps content cards, rows, dialogs or empty states.

package com.mochyy.mochymusic.ui.component.crescent

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil3.compose.AsyncImage
import com.mochyy.mochymusic.ui.theme.LookShapes
import com.mochyy.mochymusic.ui.theme.crescent.CrescentRadius
import com.mochyy.mochymusic.ui.theme.crescent.CrescentTheme

/** A continuous-corner shape for a radius that has no dedicated token; squares under LookShapes.square. */
@Composable
fun crescentRadiusShape(radius: Dp): CornerBasedShape {
    val square = LookShapes.square
    return remember(radius, square) {
        if (square) RoundedCornerShape(0.dp) else ContinuousCornerShape(CornerSize(radius))
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    val colors = CrescentTheme.colors
    val type = CrescentTheme.type
    val haptics = LocalYumeHaptics.current
    val actionInteraction = remember { MutableInteractionSource() }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = CrescentTheme.spacing.gutter),
    ) {
        Text(
            text = title,
            style = type.title3,
            color = colors.labelPrimary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.width(12.dp))
            Text(
                text = actionLabel,
                style = type.subhead,
                color = colors.accent,
                maxLines = 1,
                modifier = Modifier
                    .clip(CrescentTheme.shapes.capsule)
                    .clickable(
                        interactionSource = actionInteraction,
                        indication = null,
                        role = Role.Button,
                    ) {
                        haptics.perform(YumeHapticAction.Selection)
                        onAction()
                    }
                    .padding(horizontal = 8.dp, vertical = 6.dp),
            )
        }
    }
}

@Composable
fun GroupedSection(
    modifier: Modifier = Modifier,
    header: String? = null,
    footer: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = CrescentTheme.colors
    val type = CrescentTheme.type
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = CrescentTheme.spacing.gutter),
    ) {
        if (!header.isNullOrBlank()) {
            Text(
                text = header.uppercase(),
                style = type.label.copy(letterSpacing = 0.6.sp),
                color = colors.labelSecondary,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(CrescentTheme.shapes.card)
                .background(colors.surface1),
            content = content,
        )
        if (!footer.isNullOrBlank()) {
            Text(
                text = footer,
                style = type.footnote,
                color = colors.labelTertiary,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp),
            )
        }
    }
}

@Composable
fun GroupedRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    value: String? = null,
    leadingIcon: ImageVector? = null,
    leading: (@Composable () -> Unit)? = null,
    showChevron: Boolean = false,
    showSeparator: Boolean = true,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val colors = CrescentTheme.colors
    val type = CrescentTheme.type
    val haptics = LocalYumeHaptics.current
    val interaction = remember { MutableInteractionSource() }
    val clickableModifier = if (onClick != null) {
        Modifier.clickable(
            interactionSource = interaction,
            indication = null,
            enabled = enabled,
            role = Role.Button,
        ) {
            haptics.perform(YumeHapticAction.Selection)
            onClick()
        }
    } else {
        Modifier
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {},
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .then(clickableModifier)
                .padding(horizontal = 16.dp, vertical = 10.dp),
        ) {
            if (leading != null) {
                leading()
                Spacer(Modifier.width(12.dp))
            } else if (leadingIcon != null) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(28.dp)
                        .clip(crescentRadiusShape(8.dp))
                        .background(colors.surface3),
                ) {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = colors.labelPrimary,
                        modifier = Modifier.size(16.dp),
                    )
                }
                Spacer(Modifier.width(12.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = type.rowTitle,
                    color = if (enabled) colors.labelPrimary else colors.labelTertiary,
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
            if (!value.isNullOrBlank()) {
                Spacer(Modifier.width(12.dp))
                Text(
                    text = value,
                    style = type.callout,
                    color = colors.labelSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (trailing != null) {
                Spacer(Modifier.width(8.dp))
                trailing()
            }
            if (showChevron) {
                Spacer(Modifier.width(6.dp))
                Icon(
                    imageVector = YumeIcons.chevronRight,
                    contentDescription = null,
                    tint = colors.labelTertiary,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
        if (showSeparator) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp)
                    .height(0.5.dp)
                    .background(colors.separator),
            )
        }
    }
}

@Composable
fun EmptyState(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    val colors = CrescentTheme.colors
    val type = CrescentTheme.type
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 40.dp),
    ) {
        Icon(
            imageVector = YumeIcons.crescent,
            contentDescription = null,
            tint = colors.brandCream,
            modifier = Modifier.size(40.dp),
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = title,
            style = type.headline,
            color = colors.labelPrimary,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = message,
            style = type.footnote,
            color = colors.labelSecondary,
            textAlign = TextAlign.Center,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(12.dp))
            CrescentButton(
                text = actionLabel,
                onClick = onAction,
                variant = CrescentButtonVariant.Ghost,
            )
        }
    }
}

@Composable
fun ErrorCard(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    retryLabel: String = "Coba lagi",
    onRetry: (() -> Unit)? = null,
) {
    val colors = CrescentTheme.colors
    val type = CrescentTheme.type
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(CrescentTheme.shapes.card)
            .background(colors.surface1)
            .padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = YumeIcons.xCircle,
                contentDescription = null,
                tint = colors.danger,
                modifier = Modifier.size(22.dp),
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = title,
                style = type.headline,
                color = colors.labelPrimary,
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = message,
            style = type.footnote,
            color = colors.labelSecondary,
        )
        if (onRetry != null) {
            Spacer(Modifier.height(12.dp))
            CrescentButton(
                text = retryLabel,
                onClick = onRetry,
                variant = CrescentButtonVariant.Secondary,
            )
        }
    }
}

@Composable
private fun DialogTextAction(
    label: String,
    color: Color,
    onClick: () -> Unit,
) {
    val haptics = LocalYumeHaptics.current
    val interaction = remember { MutableInteractionSource() }
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .heightIn(min = 44.dp)
            .clip(CrescentTheme.shapes.capsule)
            .clickable(
                interactionSource = interaction,
                indication = null,
                role = Role.Button,
            ) {
                haptics.perform(YumeHapticAction.Selection)
                onClick()
            }
            .padding(horizontal = 12.dp),
    ) {
        Text(
            text = label,
            style = CrescentTheme.type.headline,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun CrescentDialog(
    onDismissRequest: () -> Unit,
    title: String,
    modifier: Modifier = Modifier,
    message: String? = null,
    confirmLabel: String? = null,
    onConfirm: (() -> Unit)? = null,
    dismissLabel: String? = null,
    destructive: Boolean = false,
    content: @Composable ColumnScope.() -> Unit = {},
) {
    val colors = CrescentTheme.colors
    val type = CrescentTheme.type
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = modifier
                    .widthIn(max = 340.dp)
                    .fillMaxWidth()
                    .clip(crescentRadiusShape(20.dp))
                    .background(colors.surface2)
                    .padding(20.dp),
            ) {
                Text(
                    text = title,
                    style = type.headline,
                    color = colors.labelPrimary,
                )
                if (!message.isNullOrBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = message,
                        style = type.footnote,
                        color = colors.labelSecondary,
                    )
                }
                content()
                if (dismissLabel != null || (confirmLabel != null && onConfirm != null)) {
                    Spacer(Modifier.height(16.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.End,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        if (dismissLabel != null) {
                            DialogTextAction(
                                label = dismissLabel,
                                color = colors.labelSecondary,
                                onClick = onDismissRequest,
                            )
                        }
                        if (confirmLabel != null && onConfirm != null) {
                            Spacer(Modifier.width(8.dp))
                            DialogTextAction(
                                label = confirmLabel,
                                color = if (destructive) colors.danger else colors.accent,
                                onClick = onConfirm,
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CrescentSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = CrescentTheme.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        sheetState = sheetState,
        shape = CrescentTheme.shapes.sheet,
        containerColor = colors.surface1,
        contentColor = colors.labelPrimary,
        scrimColor = colors.scrim,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp, bottom = 10.dp)
                    .size(width = 36.dp, height = 5.dp)
                    .clip(CrescentTheme.shapes.capsule)
                    .background(colors.onMediaPrimary.copy(alpha = 0.35f)),
            )
        },
        content = content,
    )
}

@Composable
fun CoverImage(
    model: Any?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    radius: Dp = CrescentRadius.control,
) {
    val colors = CrescentTheme.colors
    val shape = crescentRadiusShape(radius)
    Box(
        modifier = modifier
            .clip(shape)
            .background(colors.surface2),
    ) {
        if (model != null) {
            AsyncImage(
                model = model,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
