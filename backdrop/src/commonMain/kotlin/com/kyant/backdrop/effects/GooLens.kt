package com.kyant.backdrop.effects

import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.util.fastCoerceAtLeast
import com.kyant.backdrop.BackdropEffectScope
import com.kyant.backdrop.RuntimeShader
import com.kyant.backdrop.internal.RuntimeShaderEffect
import com.kyant.backdrop.isRuntimeShaderSupported
import org.intellij.lang.annotations.Language

/**
 * A rounded box melted together with a circle, in pixels of the node it is drawn on.
 * [smooth] is how far apart the two still hold on to each other; 0 leaves the box alone.
 * [drop] 0..1 turns the box into a circle joined to the other one by straight tangents, like a
 * falling drop.
 */
class GooOutline(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float,
    val topLeft: Float,
    val topRight: Float,
    val bottomRight: Float,
    val bottomLeft: Float,
    val circleX: Float,
    val circleY: Float,
    val circleRadius: Float,
    val smooth: Float,
    val drop: Float = 0f
)

@Language("AGSL")
private const val GooLensShaderString = """
uniform shader content;

uniform float2 origin;
uniform float4 box;
uniform float4 radii;
uniform float3 circle;
uniform float smoothing;
uniform float drop;
uniform float refractionHeight;
uniform float refractionAmount;

// two circles and the straight sides touching both
float cone(float2 p, float2 a, float ra, float2 b, float rb) {
    float2 ba = b - a;
    float h = dot(ba, ba);
    float diff = ra - rb;
    if (h <= diff * diff + 0.01) {
        return min(length(p - a) - ra, length(p - b) - rb);
    }
    float2 pa = p - a;
    float2 q = float2(abs(dot(pa, float2(ba.y, -ba.x))), dot(pa, ba)) / h;
    float2 c = float2(sqrt(h - diff * diff), diff);
    float k = c.x * q.y - c.y * q.x;
    float n = dot(q, q);
    if (k < 0.0) {
        return sqrt(h * n) - ra;
    }
    if (k > c.x) {
        return sqrt(h * max(n + 1.0 - 2.0 * q.y, 0.0)) - rb;
    }
    return dot(c, q) - ra;
}

float sdf(float2 p) {
    float2 halfSize = (box.zw - box.xy) * 0.5;
    float2 c = p - (box.xy + box.zw) * 0.5;
    float radius = c.x < 0.0 ? (c.y < 0.0 ? radii.x : radii.w) : (c.y < 0.0 ? radii.y : radii.z);
    radius = min(radius, min(halfSize.x, halfSize.y));
    float2 q = abs(c) - halfSize + radius;
    float d = length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - radius;
    if (drop > 0.0) {
        d = mix(d, cone(p, (box.xy + box.zw) * 0.5, (halfSize.x + halfSize.y) * 0.5, circle.xy, circle.z), drop);
    } else if (smoothing > 0.5) {
        float other = length(p - circle.xy) - circle.z;
        float m = max(smoothing - abs(d - other), 0.0) / smoothing;
        d = min(d, other) - m * m * smoothing * 0.25;
    }
    return d;
}

float circleMap(float x) {
    return 1.0 - sqrt(1.0 - x * x);
}

half4 main(float2 coord) {
    float2 p = coord + origin;
    float d = sdf(p);
    if (-d >= refractionHeight) {
        return content.eval(coord);
    }
    d = min(d, 0.0);
    float2 grad = float2(
        sdf(p + float2(1.0, 0.0)) - sdf(p - float2(1.0, 0.0)),
        sdf(p + float2(0.0, 1.0)) - sdf(p - float2(0.0, 1.0))
    );
    float len = length(grad);
    if (len < 0.0001) {
        return content.eval(coord);
    }
    float bend = circleMap(1.0 - -d / refractionHeight) * refractionAmount;
    return content.eval(coord - bend * (grad / len));
}"""

private fun RuntimeShader.setGoo(outline: GooOutline, origin: Float, height: Float, amount: Float) {
    setFloatUniform("origin", origin, origin)
    setFloatUniform("box", outline.left, outline.top, outline.right, outline.bottom)
    setFloatUniform("radii", outline.topLeft, outline.topRight, outline.bottomRight, outline.bottomLeft)
    setFloatUniform("circle", outline.circleX, outline.circleY, outline.circleRadius)
    setFloatUniform("smoothing", outline.smooth)
    setFloatUniform("drop", outline.drop)
    setFloatUniform("refractionHeight", height)
    setFloatUniform("refractionAmount", amount)
}

/** The shader for [gooWarpEffect], or null on phones that cannot run it. */
fun createGooShader(): RuntimeShader? =
    if (isRuntimeShaderSupported()) {
        runCatching { RuntimeShader(GooLensShaderString) }
            .onFailure { gooShaderError = it.message ?: it.toString() }
            .getOrNull()
    } else null

/** Why [createGooShader] last failed, for showing on screen. */
var gooShaderError: String = ""
    private set

/** Bends whatever a layer draws near the rim of [outline], as if seen through the edge of the glass. */
fun gooWarpEffect(shader: RuntimeShader, outline: GooOutline, height: Float, amount: Float): RenderEffect {
    shader.setGoo(outline, 0f, height, amount)
    return RuntimeShaderEffect(shader, "content")
}

/** Like [lens], but for the joined outline instead of a plain rounded box. */
fun BackdropEffectScope.gooLens(outline: GooOutline, height: Float, amount: Float) {
    if (!isRuntimeShaderSupported()) return
    if (height <= 0f || amount <= 0f) return
    val shader = runCatching { obtainRuntimeShader("GooLens", GooLensShaderString) }.getOrNull() ?: return

    if (padding > 0f) {
        padding = (padding - height).fastCoerceAtLeast(0f)
    }
    shader.setGoo(outline, -padding, height, amount)
    effect(RuntimeShaderEffect(shader, "content"))
}
