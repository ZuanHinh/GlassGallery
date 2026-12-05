package com.kyant.backdrop.catalog.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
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
import com.kyant.backdrop.catalog.glassHighlight
import com.kyant.backdrop.catalog.utils.InteractiveHighlight
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.runtimeShaderEffect
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.isRenderEffectSupported
import com.kyant.backdrop.isRuntimeShaderSupported
import kotlin.math.abs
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
    highlightAngle: Float = 45f,
    highlightBrightness: Float = 1f,
    refraction: Float = 1f,
    firstContent: @Composable BoxScope.() -> Unit,
    secondContent: @Composable BoxScope.() -> Unit
) {
    val scope = rememberCoroutineScope()
    val first = remember(scope) { InteractiveHighlight(animationScope = scope) }
    val second = remember(scope) { InteractiveHighlight(animationScope = scope) }
    val geometry = remember { PairGeometry() }
    val systemDark = isSystemInDarkTheme()
    val needsVeil = !isRuntimeShaderSupported()
    val veilAlpha = if (isRenderEffectSupported()) 0.6f else 0.78f
    // Room around the buttons so the glass can swell past their edges
    val margin = 8.dp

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
                shape = { geometry.shape(first.pressProgress, second.pressProgress) },
                effects = {
                    vibrancy()
                    if (blurDp > 0f) blur(blurDp.dp.toPx())
                    if (isRuntimeShaderSupported()) {
                        val refractionHeight = 12f.dp.toPx() * refraction
                        val refractionAmount = 24f.dp.toPx() * refraction
                        if (refractionHeight > 0f && refractionAmount > 0f) {
                            if (padding > 0f) padding = (padding - refractionHeight).coerceAtLeast(0f)
                            val s = geometry.shape(first.pressProgress, second.pressProgress)
                            val offset = padding
                            runtimeShaderEffect("PairLens", PAIR_LENS, "content") {
                                setFloatUniform("offset", -offset, -offset)
                                setFloatUniform("c1", s.c1x, s.cy)
                                setFloatUniform("h1", s.h1x, s.h1y)
                                setFloatUniform("c2", s.c2x, s.cy)
                                setFloatUniform("h2", s.h2x, s.h2y)
                                setFloatUniform("k", s.k)
                                setFloatUniform("refractionHeight", refractionHeight)
                                setFloatUniform("refractionAmount", -refractionAmount)
                            }
                        }
                    }
                },
                highlight = { glassHighlight(highlightAngle, highlightBrightness) },
                onDrawSurface = {
                    if (surfaceColor.isSpecified) drawRect(surfaceColor)
                    if (needsVeil) {
                        drawRect(
                            (if (systemDark) Color(0xFF1C1C1E) else Color.White).copy(alpha = veilAlpha)
                        )
                    }
                }
            )
            .padding(margin)
    ) {
        val gapPx = with(androidx.compose.ui.platform.LocalDensity.current) { gap.toPx() }
        val heightPx = with(androidx.compose.ui.platform.LocalDensity.current) { height.toPx() }
        val marginPx = with(androidx.compose.ui.platform.LocalDensity.current) { margin.toPx() }
        val swellPx = with(androidx.compose.ui.platform.LocalDensity.current) { 3f.dp.toPx() }
        geometry.configure(marginPx, heightPx, gapPx, swellPx)

        Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
            Box(
                Modifier
                    .height(height)
                    .defaultMinSize(minWidth = height)
                    .clickable(interactionSource = null, indication = null, role = Role.Button, onClick = onFirstClick)
                    .then(first.gestureModifier),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    Modifier.graphicsLayer {
                        val s = 1f + 0.08f * first.pressProgress
                        scaleX = s; scaleY = s
                    },
                    contentAlignment = Alignment.Center,
                    content = firstContent
                )
            }
            Box(
                Modifier
                    .height(height)
                    .defaultMinSize(minWidth = height)
                    .onSizeChanged { geometry.rightWidth = it.width.toFloat() }
                    .clickable(interactionSource = null, indication = null, role = Role.Button, onClick = onSecondClick)
                    .then(second.gestureModifier)
                    .padding(horizontal = secondHorizontalPadding),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    Modifier.graphicsLayer {
                        val s = 1f + 0.08f * second.pressProgress
                        scaleX = s; scaleY = s
                    },
                    contentAlignment = Alignment.Center,
                    content = secondContent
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
    private var swell = 0f

    fun configure(margin: Float, height: Float, gap: Float, swell: Float) {
        this.margin = margin
        this.height = height
        this.gap = gap
        this.swell = swell
    }

    /** p1 / p2: how much each button is pressed (0..1). */
    fun shape(p1: Float, p2: Float): PairShape {
        val w2 = max(rightWidth, height)
        val e1 = swell * p1
        val e2 = swell * p2
        val cy = margin + height / 2f
        val c1x = margin + height / 2f
        val c2x = margin + height + gap + w2 / 2f
        val surfaceGap = gap - e1 - e2
        // The glass neck: starts once a button is pressed, wide enough to bridge the gap
        val k = (surfaceGap * 2f + 10f) * max(p1, p2) * 1.2f
        return PairShape(
            c1x, cy, height / 2f + e1, height / 2f + e1,
            c2x, w2 / 2f + e2, height / 2f + e2,
            k
        )
    }
}

private data class PairShape(
    val c1x: Float, val cy: Float, val h1x: Float, val h1y: Float,
    val c2x: Float, val h2x: Float, val h2y: Float,
    val k: Float
) : Shape {

    private fun sdRoundRect(px: Float, py: Float, cx: Float, hx: Float, hy: Float): Float {
        val r = min(hx, hy)
        val qx = abs(px - cx) - (hx - r)
        val qy = abs(py - cy) - (hy - r)
        val outside = sqrt(max(qx, 0f) * max(qx, 0f) + max(qy, 0f) * max(qy, 0f))
        return outside + min(max(qx, qy), 0f) - r
    }

    private fun sdf(px: Float, py: Float): Float {
        val a = sdRoundRect(px, py, c1x, h1x, h1y)
        val b = sdRoundRect(px, py, c2x, h2x, h2y)
        if (k <= 0f) return min(a, b)
        val h = max(k - abs(a - b), 0f) / k
        return min(a, b) - h * h * k * 0.25f
    }

    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val left = Path().apply {
            addRoundRect(
                RoundRect(
                    Rect(c1x - h1x, cy - h1y, c1x + h1x, cy + h1y),
                    CornerRadius(min(h1x, h1y))
                )
            )
        }
        val right = Path().apply {
            addRoundRect(
                RoundRect(
                    Rect(c2x - h2x, cy - h2y, c2x + h2x, cy + h2y),
                    CornerRadius(min(h2x, h2y))
                )
            )
        }
        var union = Path.combine(PathOperation.Union, left, right)

        // Joined: trace the metaball boundary between the two centres so the neck matches the shader
        val midX = (c1x + c2x) / 2f
        if (k > 0f && sdf(midX, cy) < 0f) {
            val steps = 28
            val reach = max(h1y, h2y) + k
            val top = FloatArray(steps + 1)
            for (i in 0..steps) {
                val x = c1x + (c2x - c1x) * i / steps
                var inside = cy // inside the glass
                var outside = cy - reach // outside the glass
                repeat(14) {
                    val mid = (inside + outside) / 2f
                    if (sdf(x, mid) < 0f) inside = mid else outside = mid
                }
                top[i] = inside
            }
            val neck = Path().apply {
                moveTo(c1x, top[0])
                for (i in 1..steps) lineTo(c1x + (c2x - c1x) * i / steps, top[i])
                for (i in steps downTo 0) lineTo(c1x + (c2x - c1x) * i / steps, 2f * cy - top[i])
                close()
            }
            union = Path.combine(PathOperation.Union, union, neck)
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
    return content.eval(coord + d * (grad / len));
}"""
