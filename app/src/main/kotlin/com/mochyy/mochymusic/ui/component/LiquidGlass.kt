// Liquid Glass surface for Yume's nav bar and mini player: downscaled live backdrop blur, optional AGSL lens, tint, rim and top highlight

package com.mochyy.mochymusic.ui.component

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mochyy.mochymusic.constants.DisableBlurKey
import com.mochyy.mochymusic.constants.LiquidGlassDefault
import com.mochyy.mochymusic.constants.LiquidGlassKey
import com.mochyy.mochymusic.constants.LiquidGlassPerformanceKey
import com.mochyy.mochymusic.modules.skin.ActiveSkin
import com.mochyy.mochymusic.ui.theme.LookTheme
import com.mochyy.mochymusic.utils.rememberEnumPreference
import com.mochyy.mochymusic.utils.rememberPreference
import kotlin.math.abs
import kotlin.math.min

// bends the blurred backdrop near the top and bottom bands of the pill, a slight horizontal pull toward the centre and a touch of vibrancy
private const val LiquidGlassLensSource = """
uniform shader content;
uniform float2 size;
uniform float lensHeight;
uniform float lensAmount;
uniform float vibrancy;

half4 main(float2 p) {
    float lastX = max(size.x - 1.0, 1.0);
    float lastY = max(size.y - 1.0, 1.0);
    float band = max(lensHeight, 1.0);
    float edgeDist = min(p.y, lastY - p.y);
    float t = clamp(1.0 - edgeDist / band, 0.0, 1.0);
    float bend = t * t * lensAmount;
    float midX = lastX * 0.5;
    float2 q = p;
    q.y += (p.y < lastY * 0.5 ? bend : -bend);
    q.x += (midX - p.x) * (bend / max(size.y, 1.0)) * 0.35;
    q = clamp(q, float2(0.0, 0.0), float2(lastX, lastY));
    half4 c = content.eval(q);
    half luma = dot(c.rgb, half3(0.2126, 0.7152, 0.0722));
    half3 rgb = mix(half3(luma), c.rgb, half(vibrancy));
    return half4(rgb, c.a);
}
"""

// the lens effect and its failure live behind Any so no api 33 class is named in an always-loaded field
private class LiquidLensCache {
    var shader: Any? = null
    var effect: Any? = null
    var failed = false
    var width = -1f
    var height = -1f
    var lensHeight = -1f
    var lensAmount = -1f
    var blurRadius = -1f
}

@Composable
internal fun rememberLiquidGlassMode(wideBarActive: Boolean = false): LiquidGlassMode? {
    val (liquidGlassOn) = rememberPreference(LiquidGlassKey, defaultValue = LiquidGlassDefault)
    val (performance, _) = rememberEnumPreference(LiquidGlassPerformanceKey, defaultValue = LiquidGlassMode.FULL)
    val (disableBlur) = rememberPreference(DisableBlurKey, defaultValue = false)
    return resolveLiquidGlassMode(
        sdkInt = Build.VERSION.SDK_INT,
        liquidGlassOn = liquidGlassOn,
        blurDisabled = disableBlur,
        noBlur = LookTheme.noBlur,
        moduleBarActive = ActiveSkin.bar != null,
        wideBarActive = wideBarActive,
        performance = performance,
    )
}

@Composable
private fun liquidGlassLightSurface(): Boolean = MaterialTheme.colorScheme.surface.luminance() > 0.5f

@Composable
internal fun liquidGlassContentColor(): Color = if (liquidGlassLightSurface()) Color.Black else Color.White

@Composable
internal fun liquidGlassIndicatorColor(): Color =
    Color.White.copy(alpha = if (liquidGlassLightSurface()) LiquidGlassIndicatorAlphaLight else LiquidGlassIndicatorAlphaDark)

@Composable
internal fun liquidGlassTint(): Color =
    (if (liquidGlassLightSurface()) Color(0xFFFAFAFA) else Color(0xFF121212)).copy(alpha = LiquidGlassTintAlpha)

@RequiresApi(Build.VERSION_CODES.S)
private fun liquidGlassBlurOnly(blurRadius: Float): RenderEffect? =
    if (blurRadius > 0.5f) BlurEffectCache.getNative(blurRadius)?.asComposeRenderEffect() else null

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private fun liquidGlassLensEffect(
    mode: LiquidGlassMode,
    width: Float,
    height: Float,
    density: Float,
    cache: LiquidLensCache,
): RenderEffect? {
    if (cache.failed) return null
    val k = liquidGlassBackdropDivisor(mode).toFloat()
    val lensHeight = min(height * LiquidGlassLensHeightFraction, LiquidGlassLensMaxDp * LiquidGlassLensHeightFraction * density / k)
    val lensAmount = LiquidGlassLensMaxDp * LiquidGlassLensAmount * density / k
    val blurRadius = liquidGlassBlurRadiusDp(mode) * density / k
    val cached = cache.effect as? RenderEffect
    if (cached != null && cache.width == width && cache.height == height && cache.lensHeight == lensHeight &&
        cache.lensAmount == lensAmount && cache.blurRadius == blurRadius
    ) {
        return cached
    }
    val built = runCatching {
        val shader = cache.shader ?: createAgslShader(LiquidGlassLensSource).also { cache.shader = it }
        shader.setAgslUniform("size", width, height)
        shader.setAgslUniform("lensHeight", lensHeight)
        shader.setAgslUniform("lensAmount", lensAmount)
        shader.setAgslUniform("vibrancy", LiquidGlassVibrancy)
        val lens = agslRenderEffect(shader, "content")
        // the blur goes first, then the lens works on the blurred picture
        val native = if (blurRadius > 0.5f) {
            android.graphics.RenderEffect.createChainEffect(
                lens,
                android.graphics.RenderEffect.createBlurEffect(blurRadius, blurRadius, android.graphics.Shader.TileMode.DECAL),
            )
        } else {
            lens
        }
        native.asComposeRenderEffect()
    }
    return built.fold(
        onSuccess = { effect ->
            cache.effect = effect
            cache.width = width
            cache.height = height
            cache.lensHeight = lensHeight
            cache.lensAmount = lensAmount
            cache.blurRadius = blurRadius
            effect
        },
        onFailure = {
            // a shader that fails to compile on an OEM build stays failed so the bar falls back to blur only and never retries every frame
            cache.effect = null
            cache.failed = true
            null
        },
    )
}

@RequiresApi(Build.VERSION_CODES.S)
private fun liquidGlassEffect(
    mode: LiquidGlassMode,
    layerWidth: Float,
    layerHeight: Float,
    density: Float,
    cache: LiquidLensCache,
): RenderEffect? {
    if (layerWidth <= 0f || layerHeight <= 0f) return null
    val k = liquidGlassBackdropDivisor(mode).toFloat()
    val blurRadius = liquidGlassBlurRadiusDp(mode) * density / k
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && liquidGlassLensEnabled(mode, Build.VERSION.SDK_INT)) {
        val lens = liquidGlassLensEffect(mode, layerWidth, layerHeight, density, cache)
        if (lens != null) return lens
    }
    return liquidGlassBlurOnly(blurRadius)
}

@Composable
internal fun LiquidGlassSurface(
    state: GlassState,
    mode: LiquidGlassMode,
    modifier: Modifier = Modifier,
    cornerRadius: Dp? = null,
    overlay: Boolean = true,
    obscured: (() -> Boolean)? = null,
) {
    val density = LocalDensity.current
    // read in composition so a theme switch updates the tint and draws never call composables
    val tint = liquidGlassTint()
    val currentObscured by rememberUpdatedState(obscured)
    val divisor = liquidGlassBackdropDivisor(mode)
    val full = remember { FullSize() }
    val lensCache = remember { LiquidLensCache() }

    var relPosition by remember(state) { mutableStateOf<Offset?>(null) }
    val ownCoords = remember(state) { arrayOfNulls<LayoutCoordinates>(1) }
    val refresh = remember(state) {
        {
            val coords = ownCoords[0]
            if (currentObscured?.invoke() == true) {
                // the bar can move while hidden, so the old offset is no longer safe on the first frame back
                if (relPosition != null) relPosition = null
            } else if (coords != null && coords.isAttached) {
                val rel = state.relativeOffsetOf(coords)
                val last = relPosition
                if (last == null || abs(rel.x - last.x) > 0.5f || abs(rel.y - last.y) > 0.5f) relPosition = rel
            }
            Unit
        }
    }
    DisposableEffect(state) {
        state.addPositionListener(refresh)
        onDispose { state.removePositionListener(refresh) }
    }

    Box(modifier = modifier.onGloballyPositioned { coords ->
        ownCoords[0] = coords
        refresh()
    }) {
        Canvas(
            modifier = Modifier
                .downscaledLayout({ divisor }, full)
                .graphicsLayer {
                    if (currentObscured?.invoke() == true) {
                        renderEffect = null
                        return@graphicsLayer
                    }
                    // draw the small layer and scale it back up, so the blur runs on fewer pixels
                    val k = divisor.toFloat()
                    scaleX = k
                    scaleY = k
                    transformOrigin = TransformOrigin(0f, 0f)
                    clip = true
                    renderEffect = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && size.minDimension > 0f) {
                        liquidGlassEffect(mode, size.width, size.height, density.density, lensCache)
                    } else {
                        null
                    }
                },
        ) {
            if (currentObscured?.invoke() == true) return@Canvas
            // read the generation so the backdrop is redrawn after the glass root re-records
            val generation = state.resetGeneration
            val k = divisor.toFloat()
            val fullSize = Size(full.width.toFloat(), full.height.toFloat())
            val radius = cornerRadius?.toPx() ?: (fullSize.height / 2f)
            scale(1f / k, 1f / k, pivot = Offset.Zero) {
                val node = state.renderNode
                if (node != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && state.hasBackdropContent && glassNodeHasContent(node)) {
                    val offset = relPosition ?: ownCoords[0]?.takeIf { it.isAttached }?.let(state::relativeOffsetOf) ?: Offset.Zero
                    translate(left = -offset.x, top = -offset.y) {
                        drawIntoCanvas { it.nativeCanvas.drawGlassNode(node) }
                    }
                } else {
                    // never leave the surface transparent when there is no captured backdrop yet
                    drawRoundRect(
                        color = tint.copy(alpha = 0.78f),
                        size = fullSize,
                        cornerRadius = CornerRadius(radius),
                    )
                }
                drawRoundRect(color = tint, size = fullSize, cornerRadius = CornerRadius(radius))
            }
        }
        if (overlay) {
            Canvas(Modifier.matchParentSize()) {
                if (currentObscured?.invoke() == true) return@Canvas
                drawLiquidGlassOverlay(
                    topLeft = Offset.Zero,
                    size = size,
                    cornerRadius = cornerRadius?.toPx() ?: (size.height / 2f),
                )
            }
        }
    }
}

internal fun DrawScope.drawLiquidGlassOverlay(
    topLeft: Offset = Offset.Zero,
    size: Size = this.size,
    cornerRadius: Float = size.height / 2f,
    alpha: Float = 1f,
) {
    if (size.width <= 0f || size.height <= 0f || alpha <= 0f) return
    val radius = cornerRadius.coerceIn(0f, min(size.width, size.height) / 2f)
    // top specular highlight fading out by 45% of the height
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color.White.copy(alpha = LiquidGlassHighlightAlpha * alpha), Color.Transparent),
            startY = topLeft.y,
            endY = topLeft.y + size.height * 0.45f,
        ),
        topLeft = topLeft,
        size = size,
        cornerRadius = CornerRadius(radius),
    )
    // thin white rim
    val width = LiquidGlassRimWidthDp.dp.toPx()
    if (width > 0f) {
        val inset = width / 2f
        drawRoundRect(
            color = Color.White.copy(alpha = LiquidGlassRimAlpha * alpha),
            topLeft = Offset(topLeft.x + inset, topLeft.y + inset),
            size = Size((size.width - width).coerceAtLeast(0f), (size.height - width).coerceAtLeast(0f)),
            cornerRadius = CornerRadius((radius - inset).coerceAtLeast(0f)),
            style = Stroke(width),
        )
    }
}
