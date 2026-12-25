package com.kyant.backdrop.catalog.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.RuntimeShader
import com.kyant.backdrop.RuntimeShaderCache
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.highlight.HighlightStyle
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.kyant.backdrop.catalog.glassHighlight
import com.kyant.backdrop.catalog.glassDarkRim
import com.kyant.backdrop.catalog.glassDarkRimTop
import com.kyant.backdrop.catalog.glassButtonColor
import com.kyant.backdrop.catalog.glassButtonColorMix
import com.kyant.backdrop.catalog.glassLightTint
import com.kyant.backdrop.catalog.DockSettings
import com.kyant.backdrop.catalog.utils.InteractiveHighlight
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.runtimeShaderEffect
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.isRenderEffectSupported
import com.kyant.backdrop.isRuntimeShaderSupported
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.tanh
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

/**
 * Two glass buttons side by side that join like liquid while one of them is pressed: the pressed
 * button swells and a glass "neck" grows between the two (the iOS 26 look). Both buttons are one
 * piece of glass, so the refraction, rim light and shadow flow around the joined outline.
 *
 * The first button is a circle (height x height); the second is as wide as its content, but at
 * least height wide.
 */
@Composable
fun LiquidButtonPair(
    backdrop: Backdrop,
    height: Dp,
    onFirstClick: () -> Unit,
    onSecondClick: () -> Unit,
    modifier: Modifier = Modifier,
    gap: Dp = 8.dp,
    secondHorizontalPadding: Dp = 0.dp,
    surfaceColor: Color = Color.Unspecified,
    blurDp: Float = 2f,
    highlightBrightness: Float = 1f,
    highlightDark: Float = DockSettings.buttonDarkRim / 100f,
    refraction: Float = 1f,
    /** 0 = normal style, 1 = dark style (light theme while photos pass behind the buttons). */
    darkProgress: () -> Float = { 0f },
    /** Spring damping on release: 0.5 = original bounce, 1 = none. */
    dampingRatio: Float = 0.5f,
    /** The most (dp) a button may slide away from its place while dragged. */
    dragLimit: Dp = 14.dp,
    /** Added to the first button's touch area. */
    firstModifier: Modifier = Modifier,
    /** For a first button that turns into something else: 0..1 shown, its shift down (px) and size. */
    firstShown: () -> Float = { 1f },
    firstShiftPx: () -> Float = { 0f },
    firstScale: () -> Float = { 1f },
    firstContent: @Composable BoxScope.() -> Unit,
    secondContent: @Composable BoxScope.() -> Unit
) {
    val scope = rememberCoroutineScope()
    val first = remember(scope, dampingRatio) { InteractiveHighlight(scope, dampingRatio) }
    val second = remember(scope, dampingRatio) { InteractiveHighlight(scope, dampingRatio) }
    val geometry = remember { PairGeometry() }
    geometry.firstShown = firstShown
    geometry.firstShiftPx = firstShiftPx
    geometry.firstScale = firstScale
    val systemDark = isSystemInDarkTheme()
    val needsVeil = !isRuntimeShaderSupported()
    val veilAlpha = 0.6f
    // Room around the buttons so the glass can swell past their edges
    val margin = dragLimit + 8.dp

    Box(
        modifier
            .layout { measurable, constraints ->
                val mg = margin.roundToPx()
                val placeable = measurable.measure(constraints)
                // Takes the space of the buttons only; the swelling glass draws outside of it
                layout(placeable.width - 2 * mg, placeable.height - 2 * mg) {
                    placeable.place(-mg, -mg)
                }
            }
            .drawBackdrop(
                backdrop = backdrop,
                shape = { geometry.shape(first, second) },
                effects = {
                    vibrancy()
                    if (blurDp > 0f) blur(blurDp.dp.toPx())
                    if (isRuntimeShaderSupported()) {
                        val refractionHeight = 12f.dp.toPx() * refraction
                        val refractionAmount = 24f.dp.toPx() * refraction
                        if (refractionHeight > 0f && refractionAmount > 0f) {
                            if (padding > 0f) padding = (padding - refractionHeight).coerceAtLeast(0f)
                            val s = geometry.shape(first, second)
                            val offset = padding
                            runtimeShaderEffect("PairLens", PAIR_LENS, "content") {
                                setFloatUniform("offset", -offset, -offset)
                                setFloatUniform("c1", s.c1x, s.c1y)
                                setFloatUniform("h1", s.h1x, s.h1y)
                                setFloatUniform("c2", s.c2x, s.c2y)
                                setFloatUniform("h2", s.h2x, s.h2y)
                                setFloatUniform("k", s.k)
                                setFloatUniform("refractionHeight", refractionHeight)
                                setFloatUniform("refractionAmount", -refractionAmount)
                            }
                        }
                    }
                },
                highlight = { glassHighlight(highlightBrightness).forPair(geometry.shape(first, second)) },
                darkHighlight = { glassDarkRim(highlightDark * (if (systemDark) 1f else DockSettings.lightRimScale / 100f)).forPair(geometry.shape(first, second)) },
                darkHighlight2 = { glassDarkRimTop(highlightDark * (if (systemDark) 1f else DockSettings.lightRimScale / 100f)).forPair(geometry.shape(first, second)) },
                onDrawSurface = {
                    val dk = if (systemDark) 1f else darkProgress().coerceIn(0f, 1f)
                    val custom = glassButtonColorMix(dk)
                    if (custom != null) {
                        drawRect(custom)
                    } else {
                        if (!systemDark) {
                            val lt = glassLightTint()
                            drawRect(lt.copy(alpha = lt.alpha * (1f - dk)))
                        }
                        if (surfaceColor.isSpecified) drawRect(surfaceColor)
                    }
                    if (needsVeil) {
                        drawRect(
                            androidx.compose.ui.graphics.lerp(Color.White, Color(0xFF1C1C1E), dk).copy(alpha = veilAlpha)
                        )
                    }
                }
            )
            .padding(margin)
    ) {
        val gapPx = with(androidx.compose.ui.platform.LocalDensity.current) { gap.toPx() }
        val heightPx = with(androidx.compose.ui.platform.LocalDensity.current) { height.toPx() }
        val marginPx = with(androidx.compose.ui.platform.LocalDensity.current) { margin.toPx() }
        val bumpPx = with(androidx.compose.ui.platform.LocalDensity.current) { 4f.dp.toPx() }
        geometry.configure(marginPx, heightPx, gapPx, bumpPx, with(androidx.compose.ui.platform.LocalDensity.current) { dragLimit.toPx() })

        Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
            Box(
                Modifier
                    .height(height)
                    .defaultMinSize(minWidth = height)
                    .then(firstModifier)
                    .clickable(interactionSource = null, indication = null, role = Role.Button, onClick = onFirstClick)
                    .then(first.gestureModifier),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    Modifier.graphicsLayer {
                        val x = geometry.transform(first, geometry.heightOnly(), geometry.heightOnly())
                        translationX = x.tx; translationY = x.ty
                        scaleX = x.sx; scaleY = x.sy
                    },
                    contentAlignment = Alignment.Center,
                    content = firstContent
                )
                // The light that comes on under the finger, kept inside this button's glass
                Box(
                    Modifier
                        .matchParentSize()
                        .graphicsLayer {
                            val x = geometry.transform(first, geometry.heightOnly(), geometry.heightOnly())
                            translationX = x.tx; translationY = x.ty
                            scaleX = x.sx; scaleY = x.sy
                            shape = RoundedCornerShape(50)
                            clip = true
                        }
                        .then(first.modifier)
                )
            }
            Box(
                Modifier
                    .height(height)
                    .defaultMinSize(minWidth = height)
                    .onSizeChanged { geometry.rightWidth = it.width.toFloat() }
                    .clickable(interactionSource = null, indication = null, role = Role.Button, onClick = onSecondClick)
                    .then(second.gestureModifier),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    Modifier.padding(horizontal = secondHorizontalPadding).graphicsLayer {
                        val x = geometry.transform(second, geometry.rightWidthPx(), geometry.heightOnly())
                        translationX = x.tx; translationY = x.ty
                        scaleX = x.sx; scaleY = x.sy
                    },
                    contentAlignment = Alignment.Center,
                    content = secondContent
                )
                Box(
                    Modifier
                        .matchParentSize()
                        .graphicsLayer {
                            val x = geometry.transform(second, geometry.rightWidthPx(), geometry.heightOnly())
                            translationX = x.tx; translationY = x.ty
                            scaleX = x.sx; scaleY = x.sy
                            shape = RoundedCornerShape(50)
                            clip = true
                        }
                        .then(second.modifier)
                )
            }
        }
    }
}

/** Sizes (in px) the pair is laid out with, shared by the outline and the refraction shader. */
private class PairGeometry {
    var rightWidth by mutableFloatStateOf(0f)
    private var margin = 0f
    private var height = 0f
    private var gap = 0f
    private var bump = 0f
    private var dragLimit = 0f

    fun configure(margin: Float, height: Float, gap: Float, bump: Float, dragLimit: Float) {
        this.dragLimit = dragLimit
        this.margin = margin
        this.height = height
        this.gap = gap
        this.bump = bump
    }

    var firstShown: () -> Float = { 1f }
    var firstShiftPx: () -> Float = { 0f }
    var firstScale: () -> Float = { 1f }

    fun heightOnly() = height
    fun rightWidthPx() = max(rightWidth, height)

    /**
     * The same press / drag behaviour as a single LiquidButton: the button swells a little when
     * pressed, follows the finger a short way and stretches in the direction of the drag.
     */
    fun transform(ih: InteractiveHighlight, w: Float, h: Float): ButtonTransform {
        if (h <= 0f) return ButtonTransform(0f, 0f, 1f, 1f)
        val progress = ih.pressProgress
        val scale = 1f + (bump / h) * progress
        val maxOffset = min(w, h)
        val offset = ih.offset
        // Slides with the finger at first, then stops at the limit from settings
        val slide = min(maxOffset, dragLimit).coerceAtLeast(0.01f)
        val tx = slide * tanh(0.05f * offset.x / slide)
        val ty = slide * tanh(0.05f * offset.y / slide)
        val maxDragScale = bump / h
        val angle = atan2(offset.y, offset.x)
        val maxDim = max(w, h)
        // Quick at first, then more and more resistance, so the glass never over-stretches
        val limit = maxOffset * 1.2f
        val ox = limit * tanh(offset.x / limit)
        val oy = limit * tanh(offset.y / limit)
        val sx = scale + maxDragScale * abs(cos(angle) * ox / maxDim) * min(w / h, 1f)
        val sy = scale + maxDragScale * abs(sin(angle) * oy / maxDim) * min(h / w, 1f)
        return ButtonTransform(tx, ty, sx.coerceAtMost(1.3f), sy.coerceAtMost(1.3f))
    }

    fun shape(first: InteractiveHighlight, second: InteractiveHighlight): PairShape {
        val w2 = rightWidthPx()
        val t1 = transform(first, height, height)
        val t2 = transform(second, w2, height)
        val c1x = margin + height / 2f + t1.tx
        val c1y = margin + height / 2f + t1.ty
        val c2x = margin + height + gap + w2 / 2f + t2.tx
        val c2y = margin + height / 2f + t2.ty
        val h1x = height / 2f * t1.sx
        val h1y = height / 2f * t1.sy
        val h2x = w2 / 2f * t2.sx
        val h2y = height / 2f * t2.sy
        val surfaceGap = (c2x - h2x) - (c1x + h1x)
        // The glass neck: starts once a button is pressed, wide enough to bridge the gap
        val press = max(first.pressProgress, second.pressProgress)
        val k = (max(surfaceGap, 0f) * 2f + 10f) * press * 1.2f
        // Gone (as the menu's drop): only the second button is left, with no neck
        if (firstShown() < 0.5f) return PairShape(-10000f, c1y, 0f, 0f, c2x, c2y, h2x, h2y, 0f)
        val s1 = firstScale()
        return PairShape(c1x, c1y + firstShiftPx(), h1x * s1, h1y * s1, c2x, c2y, h2x, h2y, k)
    }
}

private class ButtonTransform(val tx: Float, val ty: Float, val sx: Float, val sy: Float)

private data class PairShape(
    val c1x: Float, val c1y: Float, val h1x: Float, val h1y: Float,
    val c2x: Float, val c2y: Float, val h2x: Float, val h2y: Float,
    val k: Float
) : Shape {

    private fun sdRoundRect(px: Float, py: Float, cx: Float, cy: Float, hx: Float, hy: Float): Float {
        val r = min(hx, hy)
        val qx = abs(px - cx) - (hx - r)
        val qy = abs(py - cy) - (hy - r)
        val outside = sqrt(max(qx, 0f) * max(qx, 0f) + max(qy, 0f) * max(qy, 0f))
        return outside + min(max(qx, qy), 0f) - r
    }

    private fun sdf(px: Float, py: Float): Float {
        val a = sdRoundRect(px, py, c1x, c1y, h1x, h1y)
        val b = sdRoundRect(px, py, c2x, c2y, h2x, h2y)
        if (k <= 0f) return min(a, b)
        val h = max(k - abs(a - b), 0f) / k
        return min(a, b) - h * h * k * 0.25f
    }

    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val left = Path().apply {
            addRoundRect(
                RoundRect(
                    Rect(c1x - h1x, c1y - h1y, c1x + h1x, c1y + h1y),
                    CornerRadius(min(h1x, h1y))
                )
            )
        }
        val right = Path().apply {
            addRoundRect(
                RoundRect(
                    Rect(c2x - h2x, c2y - h2y, c2x + h2x, c2y + h2y),
                    CornerRadius(min(h2x, h2y))
                )
            )
        }
        var union = Path.combine(PathOperation.Union, left, right)

        // Joined: one smooth outline, traced over the whole width of the shape with the same
        // signed distance the refraction uses (samples are packed at both ends, where the
        // outline turns). A single continuous curve keeps the rim light even all the way round.
        val midX = (c1x + c2x) / 2f
        val midY = (c1y + c2y) / 2f
        if (k > 0f && sdf(midX, midY) < 0f) {
            val xMin = c1x - h1x
            val xMax = c2x + h2x
            val n = 220
            val reach = max(h1y, h2y) + k + abs(c1y - c2y)
            val xs = FloatArray(n + 1)
            val top = FloatArray(n + 1)
            val bottom = FloatArray(n + 1)
            var ok = true
            for (i in 0..n) {
                val t = i / n.toFloat()
                val x = xMin + (xMax - xMin) * (1f - cos(PI.toFloat() * t)) / 2f
                xs[i] = x
                // A point of this column that is surely inside the glass (try a few); if there is
                // none the two buttons are not really joined here
                val line = when {
                    x <= c1x -> c1y
                    x >= c2x -> c2y
                    else -> c1y + (c2y - c1y) * (x - c1x) / (c2x - c1x)
                }
                val yRef = when {
                    sdf(x, line) < 0f -> line
                    sdf(x, c1y) < 0f -> c1y
                    sdf(x, c2y) < 0f -> c2y
                    else -> Float.NaN
                }
                if (yRef.isNaN()) {
                    // Only the neck (between the two centres) has to be solid glass. At the two
                    // extreme ends the outline simply closes on the middle line.
                    if (x > c1x && x < c2x) {
                        ok = false
                        break
                    }
                    top[i] = line
                    bottom[i] = line
                    continue
                }
                var inside = yRef
                var outside = yRef - reach
                repeat(16) {
                    val m = (inside + outside) / 2f
                    if (sdf(x, m) < 0f) inside = m else outside = m
                }
                top[i] = inside
                inside = yRef
                outside = yRef + reach
                repeat(16) {
                    val m = (inside + outside) / 2f
                    if (sdf(x, m) < 0f) inside = m else outside = m
                }
                bottom[i] = inside
            }
            // A neck thinner than a couple of pixels is only a sliver: treat it as already apart
            val neckIndex = n / 2
            if (ok && bottom[neckIndex] - top[neckIndex] >= 2f) {
                union = Path().apply {
                    moveTo(xs[0], top[0])
                    for (i in 1..n) lineTo(xs[i], top[i])
                    for (i in n downTo 0) lineTo(xs[i], bottom[i])
                    close()
                }
            }
        }
        return Outline.Generic(union)
    }
}

/** Refraction for the joined outline: signed distance of two rounded rects, smooth-unioned. */
private const val PAIR_LENS = """
uniform shader content;

uniform float2 offset;
uniform float2 c1;
uniform float2 h1;
uniform float2 c2;
uniform float2 h2;
uniform float k;
uniform float refractionHeight;
uniform float refractionAmount;

float sdRR(float2 p, float2 c, float2 h) {
    float r = min(h.x, h.y);
    float2 q = abs(p - c) - (h - float2(r));
    return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - r;
}

float sdf(float2 p) {
    float a = sdRR(p, c1, h1);
    float b = sdRR(p, c2, h2);
    if (k <= 0.0) return min(a, b);
    float t = max(k - abs(a - b), 0.0) / k;
    return min(a, b) - t * t * k * 0.25;
}

float circleMap(float x) {
    return 1.0 - sqrt(1.0 - x * x);
}

half4 main(float2 coord) {
    float2 p = coord + offset;
    float sd = sdf(p);
    if (-sd >= refractionHeight) {
        return content.eval(coord);
    }
    sd = min(sd, 0.0);

    float d = circleMap(1.0 - (-sd) / refractionHeight) * refractionAmount;
    float e = 1.0;
    float2 grad = float2(
        sdf(p + float2(e, 0.0)) - sdf(p - float2(e, 0.0)),
        sdf(p + float2(0.0, e)) - sdf(p - float2(0.0, e))
    );
    float len = length(grad);
    if (len < 0.0001) {
        return content.eval(coord);
    }
    // Near the middle line of a thin neck the normal flips direction; fade the bending out there
    // instead of tearing the picture
    float steady = smoothstep(0.35, 0.95, len / (2.0 * e));
    return content.eval(coord + d * steady * (grad / len));
}"""


/**
 * The rim light for the joined outline. The library's own style treats the whole drawing area as
 * one big rounded rectangle, so on the pair the outer sides of the two circles got the rim and the
 * sides that face each other got almost none. This one takes the direction of the rim from the
 * real outline (the two buttons and the neck between them), so each button is lit the same way.
 */
private class PairHighlightStyle(
    val s: PairShape,
    override val color: Color,
    override val blendMode: BlendMode,
    val angle: Float,
    val falloff: Float
) : HighlightStyle {
    override fun DrawScope.createShader(shape: Shape, runtimeShaderCache: RuntimeShaderCache): RuntimeShader? {
        if (!isRuntimeShaderSupported()) return null
        return runtimeShaderCache.obtainRuntimeShader("PairHighlight", PAIR_HIGHLIGHT).apply {
            setFloatUniform("c1", s.c1x, s.c1y)
            setFloatUniform("h1", s.h1x, s.h1y)
            setFloatUniform("c2", s.c2x, s.c2y)
            setFloatUniform("h2", s.h2x, s.h2y)
            setFloatUniform("k", s.k)
            setColorUniform("color", color.copy(alpha = 1f))
            setFloatUniform("angle", angle * (PI / 180.0).toFloat())
            setFloatUniform("falloff", falloff)
        }
    }
}

private fun Highlight?.forPair(s: PairShape): Highlight? {
    val h = this ?: return null
    val st = h.style as? HighlightStyle.Default ?: return h
    return h.copy(style = PairHighlightStyle(s, st.color, st.blendMode, st.angle, st.falloff))
}

private const val PAIR_HIGHLIGHT = """
uniform float2 c1;
uniform float2 h1;
uniform float2 c2;
uniform float2 h2;
uniform float k;
layout(color) uniform half4 color;
uniform float angle;
uniform float falloff;

float sdRR(float2 p, float2 c, float2 h) {
    float r = min(h.x, h.y);
    float2 q = abs(p - c) - (h - r);
    return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - r;
}

float sdf(float2 p) {
    float a = sdRR(p, c1, h1);
    float b = sdRR(p, c2, h2);
    if (k <= 0.0) return min(a, b);
    float h = max(k - abs(a - b), 0.0) / k;
    return min(a, b) - h * h * k * 0.25;
}

half4 main(float2 coord) {
    float e = 0.5;
    float2 g = float2(
        sdf(coord + float2(e, 0.0)) - sdf(coord - float2(e, 0.0)),
        sdf(coord + float2(0.0, e)) - sdf(coord - float2(0.0, e))
    );
    float len = length(g);
    if (len < 0.0001) return half4(0.0);
    g = g / len;
    float2 normal = float2(cos(angle), sin(angle));
    float d = dot(g, normal);
    float intensity = pow(abs(d), falloff);
    return color * intensity;
}"""
