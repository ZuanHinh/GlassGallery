package com.kyant.backdrop.catalog

import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import com.kyant.backdrop.effects.gooShaderError
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.util.fastCoerceAtMost
import androidx.compose.ui.util.lerp
import androidx.compose.ui.zIndex
import com.kyant.backdrop.catalog.utils.InteractiveHighlight
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlinx.coroutines.launch
import kotlin.math.exp
import kotlin.math.atan2
import kotlin.math.ceil
import kotlin.math.sqrt
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.tanh
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.paint
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontSynthesis
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.GooOutline
import com.kyant.backdrop.effects.createGooShader
import com.kyant.backdrop.effects.gooLens
import com.kyant.backdrop.effects.gooWarpEffect
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.isRuntimeShaderSupported
import kotlin.math.roundToInt

/** Entries of the viewer's "more" menu, as given to the pick callback. */
const val VMENU_COPY = 0
const val VMENU_DUPLICATE = 1
const val VMENU_HIDE = 2
const val VMENU_ADD = 3
const val VMENU_ADJUST = 4
const val VMENU_SAVE_VIDEO = 5

private val VM_W: Float get() = DockSettings.vmW
private val VM_PAD: Float get() = DockSettings.vmPad
private val VM_TOP_ROW: Float get() = DockSettings.vmTopRow
private val VM_DIV: Float get() = DockSettings.vmDiv
private val VM_ROW: Float get() = DockSettings.vmRow
private val VM_H: Float get() = VM_PAD + VM_TOP_ROW + VM_DIV + VM_ROW * 2 + VM_PAD

/** A Live / Motion Photo has one more entry, "save as video", with a line under it. */
private fun vmHeight(motion: Boolean, z: VmLook = VmLook(false)): Float {
    val h = z.pad + z.topRow + z.div + z.row * 2 + z.pad
    return if (motion) h + z.row + z.div else h
}

/** The sizes of one of the two menus; Collections adds its own settings to the viewer's. */
private class VmLook(val coll: Boolean) {
    private fun add(key: String) = if (coll) CollLook[key] else 0f
    val w get() = VM_W + add("coll_menu_w")
    val pad get() = (VM_PAD + add("coll_menu_pad")).coerceAtLeast(0f)
    val topRow get() = VM_TOP_ROW + add("coll_menu_top")
    val div get() = (VM_DIV + add("coll_menu_div")).coerceAtLeast(1f)
    val row get() = VM_ROW + add("coll_menu_row")
    val corner get() = (DockSettings.vmCorner + add("coll_menu_corner")).coerceAtLeast(0f)
    val x get() = DockSettings.vmX + add("coll_menu_x")
    val y get() = DockSettings.vmY + add("coll_menu_y")
    val text get() = DockSettings.vmRowText + add("coll_menu_text")
    val weight get() = (DockSettings.vmRowWeight + add("coll_menu_weight")).coerceIn(100f, 900f)
    val indent get() = (DockSettings.vmSide + DockSettings.vmRowPad + add("coll_menu_indent")).coerceAtLeast(0f)
    val divPad get() = (DockSettings.vmDivPad + add("coll_menu_divpad")).coerceAtLeast(0f)
    val icon get() = (DockSettings.viewerMenuIconDp + add("coll_menu_icon")).coerceAtLeast(4f)
    val square get() = (DockSettings.vmSquare + add("coll_menu_square")).coerceAtLeast(8f)
}

/** Which entry is at this place (dp, from the top-left of the finished menu), or -1. */
fun viewerMenuIndexAt(x: Float, y: Float, motion: Boolean, coll: Boolean = false): Int {
    val z = VmLook(coll)
    if (x < 0f || x > z.w || y < 0f || y > vmHeight(motion, z)) return -1
    val topRowEnd = z.pad + z.topRow
    if (y >= z.pad && y < topRowEnd) return (x / (z.w / 3f)).toInt().coerceIn(0, 2)
    var rowsTop = topRowEnd + z.div
    // The Collections menu: two rows, a line, one row
    if (coll) return when {
        y >= rowsTop && y < rowsTop + z.row -> VMENU_ADD
        y >= rowsTop + z.row && y < rowsTop + z.row * 2 -> VMENU_ADJUST
        y >= rowsTop + z.row * 2 + z.div && y < rowsTop + z.row * 3 + z.div -> VMENU_SAVE_VIDEO
        else -> -1
    }
    if (motion) {
        if (y >= rowsTop && y < rowsTop + z.row) return VMENU_SAVE_VIDEO
        rowsTop += z.row + z.div
    }
    if (y >= rowsTop && y < rowsTop + z.row) return VMENU_ADD
    if (y >= rowsTop + z.row && y < rowsTop + z.row * 2) return VMENU_ADJUST
    return -1
}

/** Whether a finger is over the menu at all (px), given where its top-right corner is. */
fun viewerMenuContains(
    px: Float, py: Float, right: Float, top: Float, density: Float, motion: Boolean, coll: Boolean = false
): Boolean {
    val z = VmLook(coll)
    return px >= right - z.w * density && px <= right && py >= top && py <= top + vmHeight(motion, z) * density
}

/**
 * What follows a finger on the menu: the stretch and the light. Positions are in the screen's space;
 * [origin] is where the menu's top-left corner is right now.
 */
class ViewerMenuTouch(scope: CoroutineScope, damping: Float) {
    val origin = floatArrayOf(0f, 0f)
    val hl = InteractiveHighlight(
        animationScope = scope,
        dampingRatio = damping,
        position = { _, off -> off - Offset(origin[0], origin[1]) },
        lightAlpha = { DockSettings.viewerMenuLightPercent / 100f },
        lightRadius = { DockSettings.viewerMenuLightRadiusPercent / 100f }
    )
    fun press(p: Offset) = hl.pressAt(p)
    fun move(p: Offset) = hl.moveTo(p)
    fun release() = hl.release()
}

/** The menu index under a finger, given where the menu's top-right corner is (px). */
fun viewerMenuIndexFor(
    px: Float, py: Float, right: Float, top: Float, density: Float, motion: Boolean, coll: Boolean = false
): Int = viewerMenuIndexAt((px - (right - VmLook(coll).w * density)) / density, (py - top) / density, motion, coll)

/**
 * What the "more" button does while the menu comes and goes: it is gone while the drop is out and
 * comes back, a little high, when the drop is taken in. Read in the button's graphics layer.
 */
class ViewerMenuAnim {
    var buttonAlpha by mutableFloatStateOf(1f)
    var buttonShiftDp by mutableFloatStateOf(0f)
    var buttonScale by mutableFloatStateOf(1f)
    fun reset() {
        buttonScale = 1f
        buttonAlpha = 1f
        buttonShiftDp = 0f
    }
}

/**
 * One moment of the recording this animation follows (30 frames a second): where the edges of the
 * menu are, how round each corner is, and how its text looks. Lengths are in "reference pixels",
 * where the round button is 88 wide, and the edges are given as in the recording: the button's
 * top-right corner is at (646, 97) and the finished menu is (152, 97) to (646, 689).
 */
private class VmKey(
    val f: Float,
    val l: Float, val t: Float, val r: Float, val b: Float,
    val rtl: Float, val rtr: Float, val rbr: Float, val rbl: Float,
    val ca: Float, val cb: Float, val cs: Float, val cty: Float
)

private fun vk(
    f: Float, l: Float, t: Float, r: Float, b: Float,
    rtl: Float, rtr: Float, rbr: Float, rbl: Float,
    ca: Float, cb: Float, cs: Float, cty: Float = 0f
) = VmKey(f, l, t, r, b, rtl, rtr, rbr, rbl, ca, cb, cs, cty)

private const val VM_OPEN_END = 31f
private const val VM_CLOSE_END = 26f

// Closing, measured frame by frame from the iOS recording (60 per second). Lengths are in button
// diameters from the button's centre. First the menu sinks a little and shrinks into a round blob:
// how far along it is, and how far it has sunk.
private val VM_FOLD = floatArrayOf(0f, 0.08f, 0.24f, 0.39f, 0.51f, 0.62f, 0.78f, 1f)
private val VM_SINK = floatArrayOf(0f, 0.34f, 0.55f, 0.6f, 0.52f, 0.46f, 0.23f, 0f)
// Then, from frame 7 on, the blob flies into the button as one drop: centre x, centre y, half
// width and half height of the round body, then centre x, centre y and radius of the tip.
private val VM_DROP = arrayOf(
    floatArrayOf(-1.05f, 1.3f, 1.39f, 1.28f, -0.45f, 0.6f, 0.2f),
    floatArrayOf(-0.64f, 0.62f, 0.93f, 0.98f, -0.17f, -0.19f, 0.29f),
    floatArrayOf(-0.49f, 0.47f, 0.8f, 0.81f, -0.13f, -0.23f, 0.33f),
    floatArrayOf(-0.36f, 0.33f, 0.69f, 0.7f, -0.08f, -0.23f, 0.36f),
    floatArrayOf(-0.21f, 0.19f, 0.57f, 0.6f, -0.03f, -0.23f, 0.39f),
    floatArrayOf(-0.09f, 0.05f, 0.48f, 0.52f, -0.02f, -0.19f, 0.42f),
    floatArrayOf(-0.02f, -0.08f, 0.49f, 0.5f, -0.01f, -0.12f, 0.46f),
    floatArrayOf(0f, -0.1f, 0.5f, 0.5f, 0f, -0.1f, 0.48f)
)
// the three dots ride in the tip
private val VM_DOTS_X = floatArrayOf(-0.16f, -0.16f, -0.13f, -0.09f, -0.07f, -0.03f, -0.02f, 0f)
private val VM_DOTS_Y = floatArrayOf(-0.16f, -0.16f, -0.18f, -0.19f, -0.18f, -0.14f, -0.12f, -0.1f)

private fun tableAt(values: FloatArray, f: Float): Float {
    val i = f.toInt().coerceIn(0, values.size - 2)
    return values[i] + (values[i + 1] - values[i]) * (f - i).coerceIn(0f, 1f)
}

private fun dropAt(i: Int, f: Float): Float {
    val x = (f - 7f).coerceIn(0f, VM_DROP.size - 1f)
    val k = x.toInt().coerceAtMost(VM_DROP.size - 2)
    return VM_DROP[k][i] + (VM_DROP[k + 1][i] - VM_DROP[k][i]) * (x - k)
}

/** How far below (negative: above) its place the glass is, in button diameters, once it is round. */
private fun restDrop(f: Float): Float = if (f < 14f) dropAt(1, f) else -0.1f * (1f - ((f - 14f) / 11f).coerceIn(0f, 1f))

/** Measured from a recording of the menu, one frame per unit: a drop under the button, a round blob, then the menu. */
private val VM_OPEN = arrayOf(
    vk(0f, 551f, 136f, 611f, 203f, 48f, 17f, 37f, 22f, 0f, 14f, 1.14f),
    vk(2f, 429f, 166f, 621f, 352f, 85f, 88f, 88f, 85f, 0.28f, 13.33f, 1.14f),
    vk(3f, 370f, 180f, 627f, 421f, 114f, 114f, 114f, 117f, 0.4f, 12f, 1.14f),
    vk(4f, 273f, 190f, 634f, 513f, 153f, 153f, 153f, 153f, 0.5f, 11f, 1.14f),
    vk(6f, 236f, 184f, 636f, 537f, 170f, 168f, 165f, 168f, 0.58f, 10f, 1.13f),
    vk(7f, 184f, 162f, 641f, 554f, 170f, 170f, 170f, 170f, 0.67f, 8f, 1.14f),
    vk(8f, 166f, 148f, 644f, 553f, 168f, 170f, 168f, 165f, 0.75f, 6f, 1.15f),
    vk(9f, 146f, 125f, 646f, 542f, 128f, 128f, 128f, 128f, 0.86f, 4.33f, 1.13f),
    vk(11f, 142f, 116f, 647f, 537f, 114f, 114f, 114f, 114f, 1f, 1.2f, 1.08f),
    vk(12f, 140f, 103f, 647f, 526f, 88f, 88f, 85f, 85f, 1f, 0.4f, 1.06f),
    vk(14f, 142f, 97f, 647f, 518f, 71f, 71f, 71f, 68f, 1f, 0f, 1.03f),
    vk(15f, 143f, 95f, 647f, 516f, 65f, 65f, 68f, 65f, 1f, 0f, 1.03f),
    vk(16f, 144f, 94f, 646f, 514f, 62f, 60f, 62f, 62f, 1f, 0f, 1.02f),
    vk(17f, 145f, 94f, 646f, 514f, 60f, 60f, 62f, 60f, 1f, 0f, 1.01f),
    vk(19f, 148f, 94f, 646f, 512f, 57f, 57f, 57f, 57f, 1f, 0f, 1.01f),
    vk(20f, 149f, 95f, 646f, 512f, 57f, 57f, 57f, 57f, 1f, 0f, 1f),
    vk(21f, 150f, 95f, 646f, 511f, 60f, 57f, 57f, 57f, 1f, 0f, 1f),
    vk(22f, 151f, 96f, 646f, 511f, 60f, 57f, 60f, 57f, 1f, 0f, 1f),
    vk(23f, 152f, 97f, 646f, 513f, 60f, 60f, 60f, 60f, 1f, 0f, 1f),
    vk(31f, 152f, 97f, 646f, 513f, 60f, 60f, 60f, 60f, 1f, 0f, 1f)
)

/** Frame 0 is the finished menu; it sinks, loses its text, turns into a drop, and the button takes the drop in. */
private val VM_CLOSE = arrayOf(
    vk(0f, 152f, 97f, 646f, 513f, 60f, 60f, 60f, 60f, 1f, 0f, 1f),
    vk(1f, 160f, 123f, 646f, 532f, 71f, 68f, 71f, 68f, 0.8f, 1f, 1.01f),
    vk(2f, 183f, 162f, 644f, 553f, 85f, 85f, 85f, 85f, 0.38f, 5f, 1.02f),
    vk(3f, 252f, 196f, 640f, 536f, 102f, 102f, 102f, 102f, 0.19f, 7f, 1.01f),
    vk(4f, 293f, 196f, 637f, 504f, 102f, 102f, 102f, 102f, 0.08f, 8.67f, 1f),
    vk(5f, 332f, 187f, 635f, 464f, 102f, 99f, 99f, 99f, 0.03f, 10f, 1f),
    vk(7f, 369f, 176f, 632f, 420f, 94f, 94f, 94f, 94f, 0f, 10f, 1f),
    vk(8f, 405f, 165f, 629f, 377f, 85f, 85f, 85f, 85f, 0f, 10f, 1f),
    vk(9f, 437f, 155f, 628f, 337f, 80f, 77f, 77f, 80f, 0f, 10f, 1f),
    vk(9.68f, 466f, 148f, 625f, 301f, 170f, 170f, 170f, 170f, 0f, 10f, 1f),
    vk(10.35f, 480f, 139f, 624f, 280f, 170f, 170f, 170f, 170f, 0f, 10f, 1f),
    vk(11.7f, 512f, 124f, 624f, 243f, 170f, 170f, 170f, 170f, 0f, 10f, 1f),
    vk(12.35f, 526f, 113f, 628f, 226f, 170f, 170f, 170f, 170f, 0f, 10f, 1f),
    vk(13f, 544f, 95f, 636f, 204f, 170f, 170f, 170f, 170f, 0f, 10f, 1f),
    vk(14.33f, 560f, 86f, 642f, 178f, 170f, 170f, 170f, 170f, 0f, 10f, 1f),
    vk(15f, 559f, 87f, 645f, 175f, 120f, 120f, 120f, 120f, 0f, 10f, 1f),
    vk(16.83f, 558f, 91f, 646f, 181f, 120f, 120f, 120f, 120f, 0f, 10f, 1f),
    vk(19.58f, 558f, 94f, 646f, 184f, 120f, 120f, 120f, 120f, 0f, 10f, 1f),
    vk(22.33f, 558f, 96f, 646f, 185f, 120f, 120f, 120f, 120f, 0f, 10f, 1f),
    vk(26f, 558f, 97f, 646f, 185f, 120f, 120f, 120f, 120f, 0f, 10f, 1f)
)

private fun vmLine(keys: Array<VmKey>, f: Float): VmKey {
    if (f <= keys.first().f) return keys.first()
    if (f >= keys.last().f) return keys.last()
    var i = 0
    while (i < keys.size - 2 && f > keys[i + 1].f) i++
    val a = keys[i]
    val b = keys[i + 1]
    val u = (f - a.f) / (b.f - a.f)
    fun m(x: Float, y: Float) = x + (y - x) * u
    return VmKey(
        f, m(a.l, b.l), m(a.t, b.t), m(a.r, b.r), m(a.b, b.b),
        m(a.rtl, b.rtl), m(a.rtr, b.rtr), m(a.rbr, b.rbr), m(a.rbl, b.rbl),
        m(a.ca, b.ca), m(a.cb, b.cb), m(a.cs, b.cs), m(a.cty, b.cty)
    )
}

/**
 * The shape at frame [f], with the corners of the path through the key frames rounded off, so the
 * speed never jumps from one key to the next. [sigma] is how far (in frames) it looks around.
 * The first and last frames stay exactly where they are.
 */
private fun vmAt(keys: Array<VmKey>, f: Float, sigma: Float): VmKey {
    val line = vmLine(keys, f)
    if (sigma <= 0.01f) return line
    val first = keys.first()
    val last = keys.last()
    val sum = FloatArray(12)
    var weight = 0f
    for (n in -6..6) {
        val x = f + n * sigma / 3f
        val g = exp(-0.5f * (n / 3f) * (n / 3f))
        // Past either end the path carries on mirrored through the end point
        val end: VmKey?
        val k: VmKey
        if (x < first.f) {
            end = first
            k = vmLine(keys, 2f * first.f - x)
        } else if (x > last.f) {
            end = last
            k = vmLine(keys, 2f * last.f - x)
        } else {
            end = null
            k = vmLine(keys, x)
        }
        fun add(i: Int, value: Float, at: Float) {
            sum[i] += g * (if (end == null) value else 2f * at - value)
        }
        val e = end ?: k
        add(0, k.l, e.l)
        add(1, k.t, e.t)
        add(2, k.r, e.r)
        add(3, k.b, e.b)
        add(4, k.rtl, e.rtl)
        add(5, k.rtr, e.rtr)
        add(6, k.rbr, e.rbr)
        add(7, k.rbl, e.rbl)
        add(8, k.ca, e.ca)
        add(9, k.cb, e.cb)
        add(10, k.cs, e.cs)
        add(11, k.cty, e.cty)
        weight += g
    }
    for (i in sum.indices) sum[i] /= weight
    return VmKey(
        f, sum[0], sum[1], sum[2], sum[3], sum[4], sum[5], sum[6], sum[7],
        sum[8].coerceIn(0f, 1f), sum[9].coerceAtLeast(0f), sum[10], sum[11]
    )
}

/** The opening shape with its overshoot (past where it comes to rest) made bigger or smaller. */
private fun VmKey.springy(amount: Float): VmKey {
    val w = amount - 1f
    if (w == 0f) return this
    val k = 1f + w * ((f - 8f) / 4f).coerceIn(0f, 1f)
    val rest = VM_OPEN.last()
    fun m(x: Float, to: Float) = to + (x - to) * k
    return VmKey(f, m(l, rest.l), m(t, rest.t), m(r, rest.r), m(b, rest.b), rtl, rtr, rbr, rbl, ca, cb, m(cs, rest.cs), cty)
}

/** An outline that was already worked out (in the node's own pixels). */
private class PathShape(private val path: Path) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline =
        Outline.Generic(path)
}

/** Distance to the shape of two circles and the straight sides touching both: a drop. */
private fun dropDistance(x: Float, y: Float, ax: Float, ay: Float, ra: Float, bx: Float, by: Float, rb: Float): Float {
    val dx = bx - ax
    val dy = by - ay
    val h = dx * dx + dy * dy
    val diff = ra - rb
    val px = x - ax
    val py = y - ay
    if (h <= diff * diff + 0.01f) {
        val ex = x - bx
        val ey = y - by
        return minOf(sqrt(px * px + py * py) - ra, sqrt(ex * ex + ey * ey) - rb)
    }
    val qx = abs(px * dy - py * dx) / h
    val qy = (px * dx + py * dy) / h
    val cx = sqrt(h - diff * diff)
    val k = cx * qy - diff * qx
    val n = qx * qx + qy * qy
    return when {
        k < 0f -> sqrt(h * n) - ra
        k > cx -> sqrt(h * maxOf(n + 1f - 2f * qy, 0f)) - rb
        else -> cx * qx + diff * qy - ra
    }
}

/** Distance from (x, y) to the edge of a box with its own rounding per corner; negative inside. */
private fun boxDistance(
    x: Float, y: Float, l: Float, t: Float, r: Float, b: Float,
    rtl: Float, rtr: Float, rbr: Float, rbl: Float
): Float {
    val hw = (r - l) / 2f
    val hh = (b - t) / 2f
    val px = x - (l + r) / 2f
    val py = y - (t + b) / 2f
    val corner = if (px < 0f) (if (py < 0f) rtl else rbl) else (if (py < 0f) rtr else rbr)
    val rad = minOf(corner, hw, hh).coerceAtLeast(0f)
    val qx = abs(px) - hw + rad
    val qy = abs(py) - hh + rad
    val ox = maxOf(qx, 0f)
    val oy = maxOf(qy, 0f)
    return sqrt(ox * ox + oy * oy) + minOf(maxOf(qx, qy), 0f) - rad
}

/**
 * The outline of a distance field (inside where it is negative) over a [width] x [height] area:
 * the field is sampled on a grid and the zero line is followed around (marching squares).
 */
private fun contourPath(width: Float, height: Float, cell: Float, field: (Float, Float) -> Float): Path {
    val nx = ceil(width / cell).toInt().coerceIn(2, 200)
    val ny = ceil(height / cell).toInt().coerceIn(2, 240)
    val dx = width / nx
    val dy = height / ny
    val row = nx + 1
    val v = FloatArray(row * (ny + 1))
    for (j in 0..ny) for (i in 0..nx) {
        v[j * row + i] = if (i == 0 || j == 0 || i == nx || j == ny) 1f else field(i * dx, j * dy)
    }
    // Edge numbers: even = the edge going right from a grid point, odd = the edge going down from it
    val next = IntArray(v.size * 2) { -1 }
    val starts = IntArray(v.size * 2)
    var count = 0
    fun link(from: Int, to: Int) {
        next[from] = to
        starts[count++] = from
    }
    for (j in 0 until ny) for (i in 0 until nx) {
        val p = j * row + i
        var code = 0
        if (v[p] < 0f) code = code or 1
        if (v[p + 1] < 0f) code = code or 2
        if (v[p + row + 1] < 0f) code = code or 4
        if (v[p + row] < 0f) code = code or 8
        if (code == 0 || code == 15) continue
        val top = p * 2
        val bottom = (p + row) * 2
        val left = p * 2 + 1
        val right = (p + 1) * 2 + 1
        when (code) {
            1 -> link(top, left)
            2 -> link(right, top)
            3 -> link(right, left)
            4 -> link(bottom, right)
            5 -> { link(top, left); link(bottom, right) }
            6 -> link(bottom, top)
            7 -> link(bottom, left)
            8 -> link(left, bottom)
            9 -> link(top, bottom)
            10 -> { link(right, top); link(left, bottom) }
            11 -> link(right, bottom)
            12 -> link(left, right)
            13 -> link(top, right)
            14 -> link(left, top)
        }
    }
    val path = Path()
    for (s in 0 until count) {
        val start = starts[s]
        if (next[start] < 0) continue
        var edge = start
        var first = true
        while (true) {
            val to = next[edge]
            if (to < 0) break
            next[edge] = -1
            val p = edge / 2
            val down = edge % 2 == 1
            val a = v[p]
            val b = v[if (down) p + row else p + 1]
            val u = if (a == b) 0.5f else (a / (a - b)).coerceIn(0f, 1f)
            val x = (p % row + if (down) 0f else u) * dx
            val y = (p / row + if (down) u else 0f) * dy
            if (first) path.moveTo(x, y) else path.lineTo(x, y)
            first = false
            edge = to
        }
        path.close()
    }
    return path
}

/**
 * The menu that comes out of the "more" button: three round actions on top, then two rows.
 * [anchorRight] / [anchorTop] / [anchorSize] are the button's top-right corner and size in px.
 * The way it opens and closes follows a screen recording of the real thing, frame by frame.
 */
@Composable
internal fun ViewerMenu(
    backdrop: Backdrop,
    anchorRight: Float,
    anchorTop: Float,
    anchorSize: Float,
    open: Boolean,
    hover: Int,
    touch: ViewerMenuTouch,
    anim: ViewerMenuAnim,
    motion: Boolean,
    onHover: (Int) -> Unit,
    onPick: (Int) -> Unit,
    onDismiss: () -> Unit,
    /** The Collections tab's entries instead of the viewer's. Needs [motion] = true (same height). */
    collections: Boolean = false,
    dotsDp: Float = DockSettings.viewerIconMore,
    /** What the button's glass is painted with; the drop has this colour when it leaves or returns. */
    buttonColor: () -> Color = { Color.Unspecified }
) {
    val density = LocalDensity.current.density
    val z = VmLook(collections)
    val speed = (DockSettings.viewerMenuSpeedPercent / 100f).coerceIn(0.1f, 5f)
    val closeSpeed = (DockSettings.viewerMenuClosePercent / 100f).coerceIn(0.1f, 5f)
    // 0 not shown · 1 finger is down, the button still shows · 2 the drop grows into the menu
    // 3 open · 4 closing · 5 backing out of a half-open menu
    var phase by remember { mutableIntStateOf(0) }
    val tau = remember { Animatable(0f) }
    val tauC = remember { Animatable(0f) }
    val settle = remember { Animatable(0f) }
    // The button swells under the finger before the drop leaves it
    val press = remember { Animatable(0f) }
    val contentShader = remember { createGooShader() }
    // What was on screen last: left, top, right, bottom, four corners, text alpha, blur, stretch,
    // neck and bending. When the menu changes its mind half way, it moves on from there.
    val shown = remember { FloatArray(13) }
    val from = remember { FloatArray(13) }
    val blend = remember { Animatable(1f) }
    DisposableEffect(Unit) { onDispose { anim.reset() } }
    LaunchedEffect(open) {
        // Start the next movement from the shape that is on screen now
        suspend fun carryOn() {
            shown.copyInto(from)
            blend.snapTo(0f)
            launch { blend.animateTo(1f, tween((260f / speed).toInt().coerceAtLeast(1), easing = LinearEasing)) }
        }
        val openMillis = { left: Float -> (left / 30f * 1000f / speed).toInt().coerceAtLeast(1) }
        if (open) {
            if (phase == 4 || phase == 5) {
                // Tapped again while it was still leaving: turn round where it is
                carryOn()
                if (phase == 4) tau.snapTo(3f)
                tauC.snapTo(0f)
                settle.snapTo(0f)
                phase = 2
            } else {
                anim.reset()
                phase = 1
                press.snapTo(0f)
                blend.snapTo(1f)
                val wait = DockSettings.viewerMenuDelayMs.toInt().coerceAtLeast(0)
                if (wait > 0) press.animateTo(1f, tween(wait, easing = CubicBezierEasing(0.2f, 0.8f, 0.3f, 1f)))
                tau.snapTo(0f)
                tauC.snapTo(0f)
                settle.snapTo(0f)
                phase = 2
            }
            tau.animateTo(VM_OPEN_END, tween(openMillis(VM_OPEN_END - tau.value), easing = LinearEasing))
            phase = 3
        } else if (phase == 1) {
            phase = 0
        } else if (phase == 5 || (phase == 2 && tau.value < 4f)) {
            // Still only a drop: it goes back the way it came
            carryOn()
            phase = 5
            tau.animateTo(0f, tween(openMillis(tau.value).coerceAtLeast((300f / speed).toInt()), easing = LinearEasing))
            phase = 0
        } else if (phase != 0) {
            // Already (nearly) a menu: the full closing movement, even if it was still opening
            if (phase != 4) {
                carryOn()
                tauC.snapTo(0f)
                phase = 4
            }
            tauC.animateTo(VM_CLOSE_END, tween((VM_CLOSE_END / 30f * 1000f / closeSpeed).toInt().coerceAtLeast(1), easing = LinearEasing))
        }
    }

    // The button: gone the moment the drop shows up; back (a little high) as the drop is taken in
    val btnAlpha: Float
    val btnLift: Float
    when (phase) {
        2, 3, 5 -> {
            btnAlpha = 0f
            btnLift = 0f
        }
        4 -> {
            btnAlpha = ((tauC.value - 19f) / 2f).coerceIn(0f, 1f)
            // under the glass it sinks along with the drop
            btnLift = restDrop(tauC.value) * 88f
        }
        else -> {
            btnAlpha = 1f
            btnLift = settle.value
        }
    }
    val btnScale = if (phase == 1) 1f + 0.12f * press.value else 1f
    val kDp = anchorSize / density / 88f
    SideEffect {
        anim.buttonScale = btnScale
        anim.buttonAlpha = btnAlpha
        anim.buttonShiftDp = btnLift * kDp
    }
    if (phase <= 1) return

    val dark = isSystemInDarkTheme()
    val fg = if (dark) Color.White else Color.Black
    val veil = !isRuntimeShaderSupported()
    val rimDark = DockSettings.buttonDarkRim / 100f * (if (dark) 1f else DockSettings.lightRimScale / 100f)
    val gray = ((if (dark) DockSettings.holdMenuDarkGray else DockSettings.holdMenuLightGray) / 100f * DockSettings.vmGlassGray / 100f).coerceIn(0f, 1f)
    val surface = Color(gray, gray, gray, ((if (veil) 0.8f else 0.5f) * DockSettings.vmGlassAlpha / 100f).coerceIn(0f, 1f))

    // Where the edges are now. Left and bottom travel between the drop (or the button) and the
    // finished menu; top and right stay tied to the button's top-right corner.
    val kPx = anchorSize / 88f
    val soft = (DockSettings.vmSoft / 100f).coerceIn(0f, 3f)
    val shiftX = z.x * density
    val shiftY = z.y * density
    val finalLeft = anchorRight - z.w * density
    val finalBottom = anchorTop + vmHeight(motion, z) * density
    var s: VmKey
    var left: Float
    var top: Float
    var right: Float
    var bottom: Float
    s = if (phase == 4) {
        vmAt(VM_CLOSE, tauC.value, 0.9f * soft)
    } else {
        vmAt(VM_OPEN, if (phase == 3) VM_OPEN_END else tau.value, 1.1f * soft).springy(DockSettings.vmElastic / 100f)
    }
    // The recording's menu is stretched to the size of this one; a button-sized shape is left alone
    val wide = (z.w * density / kPx - 88f) / (646f - 152f - 88f)
    val tall = (vmHeight(motion, z) * density / kPx - 88f) / (513f - 97f - 88f)
    left = anchorRight - (88f + (646f - s.l - 88f) * wide) * kPx
    bottom = anchorTop + (s.t - 97f + 88f + (s.b - s.t - 88f) * tall) * kPx
    val away = when (phase) {
        4 -> 1f - (tauC.value / 8f).coerceIn(0f, 1f)
        3 -> 1f
        else -> ((tau.value - 1f) / 11f).coerceIn(0f, 1f)
    }
    top = anchorTop + (s.t - 97f) * kPx + shiftY * away
    right = anchorRight + (s.r - 646f) * kPx + shiftX * away
    left += shiftX * away
    bottom += shiftY * away
    val rs = z.corner * density / 60f
    val midX = anchorRight - anchorSize / 2f
    val midY = anchorTop + anchorSize / 2f
    if (phase == 4) {
        val t = tauC.value
        val d = anchorSize
        val radius: Float
        if (t < 7f) {
            // from the finished menu towards the blob
            val p = tableAt(VM_FOLD, t)
            val sink = tableAt(VM_SINK, t) * d
            left = lerp(finalLeft + shiftX, midX + (dropAt(0, 7f) - dropAt(2, 7f)) * d, p)
            right = lerp(anchorRight + shiftX, midX + (dropAt(0, 7f) + dropAt(2, 7f)) * d, p)
            top = lerp(anchorTop + shiftY, midY + (dropAt(1, 7f) - dropAt(3, 7f)) * d, p) + sink
            bottom = lerp(finalBottom + shiftY, midY + (dropAt(1, 7f) + dropAt(3, 7f)) * d, p) + sink
            radius = lerp(60f * rs, 1.15f * d, p)
        } else {
            val cx = midX + dropAt(0, t) * d
            val cy = midY + (if (t < 14f) dropAt(1, t) else restDrop(t)) * d
            val hw = dropAt(2, t) * d
            val hh = dropAt(3, t) * d
            left = cx - hw
            right = cx + hw
            top = cy - hh
            bottom = cy + hh
            radius = minOf(hw, hh) * (0.9f + 0.1f * (t - 7f).coerceIn(0f, 1f))
        }
        // one radius for all four corners: unequal ones bent the outline out of shape
        val r = radius.coerceAtMost(minOf(right - left, bottom - top) / 2f) / rs.coerceAtLeast(0.001f)
        s = VmKey(s.f, s.l, s.t, s.r, s.b, r, r, r, r, s.ca, s.cb, s.cs, s.cty)
    }
    // 1 right after a change of direction, fading to 0
    val carry = (1f - blend.value).let { it * it * (3f - 2f * it) }.coerceIn(0f, 1f)
    fun carried(i: Int, value: Float) = value + (from[i] - value) * carry
    if (carry > 0f) {
        left = carried(0, left)
        top = carried(1, top)
        right = carried(2, right)
        bottom = carried(3, bottom)
        s = VmKey(
            s.f, s.l, s.t, s.r, s.b,
            carried(4, s.rtl), carried(5, s.rtr), carried(6, s.rbr), carried(7, s.rbl),
            carried(8, s.ca), carried(9, s.cb), carried(10, s.cs), s.cty
        )
    }

    // The joined outline: the drop is pulled out of the button (a neck of glass), keeps a little
    // point towards it while it grows, and on the way back reaches the button again.
    fun ramp(x: Float) = x.coerceIn(0f, 1f).let { it * it * (3f - 2f * it) }
    val toTip: Float
    var hold: Float
    when (phase) {
        4 -> {
            toTip = 0f
            hold = 0f
        }
        3 -> {
            toTip = 1f
            hold = 0f
        }
        else -> {
            toTip = ramp((tau.value - 0.5f) / 1.5f)
            hold = 1f - ramp((tau.value - 2f) / 3f)
        }
    }
    hold = carried(11, hold)
    val buttonX = anchorRight - anchorSize / 2f
    val buttonY = anchorTop + anchorSize / 2f
    val buttonR = anchorSize / 2f * 1.1f
    // closing, the second circle is the tip of the drop
    val circleX = if (phase == 4) buttonX + dropAt(4, tauC.value) * anchorSize else lerp(buttonX, right - 0.2f * (right - left), toTip)
    val circleY = if (phase == 4) buttonY + dropAt(5, tauC.value) * anchorSize else lerp(buttonY, top + 6f * kPx, toTip)
    val circleR = if (phase == 4) dropAt(6, tauC.value) * anchorSize else lerp(buttonR, 11f * kPx * hold, toTip)
    val neckK = lerp(55f, 42f, toTip) * kPx * hold * (DockSettings.viewerMenuNeckPercent / 100f)
    // closing, the drop is one convex shape: adding the two up swelled it and left bumps on its sides
    val drop = if (phase == 4 && tauC.value < 14f && DockSettings.viewerMenuNeckPercent > 0) (tauC.value - 7f).coerceIn(0f, 1f) else 0f
    val gooey = neckK > 1f || drop > 0f
    // The node covers the menu, and the button too while they are joined
    val margin = if (gooey) 12f * kPx else 0f
    val nodeLeft = if (gooey) minOf(left, circleX - circleR) - margin else left
    val nodeTop = if (gooey) minOf(top, circleY - circleR) - margin else top
    val nodeRight = if (gooey) maxOf(right, circleX + circleR) + margin else right
    val nodeBottom = if (gooey) maxOf(bottom, circleY + circleR) + margin else bottom
    val w = (nodeRight - nodeLeft).coerceAtLeast(2f)
    val h = (nodeBottom - nodeTop).coerceAtLeast(2f)
    val boxW = (right - left).coerceAtLeast(1f)
    val boxH = (bottom - top).coerceAtLeast(1f)
    val fit = minOf(
        1f,
        boxW / ((s.rtl + s.rtr) * rs).coerceAtLeast(1f), boxW / ((s.rbl + s.rbr) * rs).coerceAtLeast(1f),
        boxH / ((s.rtl + s.rbl) * rs).coerceAtLeast(1f), boxH / ((s.rtr + s.rbr) * rs).coerceAtLeast(1f)
    )
    val outline = GooOutline(
        left - nodeLeft, top - nodeTop, right - nodeLeft, bottom - nodeTop,
        s.rtl * rs * fit, s.rtr * rs * fit, s.rbr * rs * fit, s.rbl * rs * fit,
        circleX - nodeLeft, circleY - nodeTop, circleR,
        if (neckK > 1f) neckK else 0f,
        drop
    )
    val shape: Shape = if (gooey) {
        PathShape(
            contourPath(w, h, (anchorSize / 20f).coerceAtLeast(4f)) { x, y ->
                val menu = boxDistance(
                    x, y, outline.left, outline.top, outline.right, outline.bottom,
                    outline.topLeft, outline.topRight, outline.bottomRight, outline.bottomLeft
                )
                if (drop > 0f) {
                    lerp(
                        menu,
                        dropDistance(
                            x, y, (outline.left + outline.right) / 2f, (outline.top + outline.bottom) / 2f, (boxW + boxH) / 4f,
                            outline.circleX, outline.circleY, outline.circleRadius
                        ),
                        drop
                    )
                } else {
                    val cx = x - outline.circleX
                    val cy = y - outline.circleY
                    val other = sqrt(cx * cx + cy * cy) - outline.circleRadius
                    val m = maxOf(neckK - abs(menu - other), 0f) / neckK
                    minOf(menu, other) - m * m * neckK / 4f
                }
            }
        )
    } else {
        RoundedCornerShape(
            topStart = s.rtl * rs, topEnd = s.rtr * rs, bottomEnd = s.rbr * rs, bottomStart = s.rbl * rs
        )
    }
    // While it moves the rim bends light (and the text) much more than when it rests
    var moving = when (phase) {
        4 -> ramp(tauC.value / 2f) * (1f - ramp((tauC.value - 15f) / 8f))
        3 -> 0f
        else -> 1f - ramp((tau.value - 9f) / 12f)
    }
    moving = carried(12, moving)
    floatArrayOf(left, top, right, bottom, s.rtl, s.rtr, s.rbr, s.rbl, s.ca, s.cb, s.cs, hold, moving)
        .copyInto(shown)
    val refract = DockSettings.holdMenuRefractPercent / 100f * DockSettings.vmGlassBend / 100f
    val dots = when (phase) {
        4 -> ramp((tauC.value - 7.3f) / 1.5f) * (1f - ramp(tauC.value - 21f))
        3 -> 0f
        else -> 1f - ramp(tau.value / 2.5f)
    }
    touch.origin[0] = nodeLeft
    touch.origin[1] = nodeTop
    val glassAlpha = if (phase == 4) 1f - ((tauC.value - 19f) / 2f).coerceIn(0f, 1f) else 1f
    // At first the glass is lighter, then it darkens to its resting colour (dark theme)
    val boost = if (dark && phase != 4) 0.04f * (1f - (tau.value / 13f).coerceIn(0f, 1f)) else 0f
    val blurPx = s.cb * kPx * (DockSettings.viewerMenuBlurPercent / 100f)
    val contentAlpha = s.ca
    val contentStretch = s.cs
    // The text shrinks and grows with the glass, staying centred under its top edge
    val contentScale = (0.85f + 0.15f * (((right - left) / (z.w * density) + (bottom - top) / (vmHeight(motion, z) * density)) / 2f))
        .coerceAtMost(1.03f)
    val contentShiftX = if (phase == 3) 0f else (left + right) / 2f - (finalLeft + shiftX + z.w * density / 2f)
    val contentShiftY = if (phase == 3) 0f else top - anchorTop - shiftY

    // The dark pad under the finger glides from entry to entry: a wide pill on the rows, drawing
    // itself into a rounded square on the three actions on top.
    var lastPad by remember { mutableIntStateOf(0) }
    if (hover >= 0) lastPad = hover
    val cellW = (z.w - 12f) / 3f
    val square = z.square
    val side = DockSettings.vmSide
    val rowsTop = (z.pad + z.topRow + z.div).toFloat()
    val extra = if (motion) (z.row + z.div).toFloat() else 0f
    val onTop = lastPad <= VMENU_HIDE
    val padW = if (onTop) square else z.w - side * 2f
    val padH = if (onTop) square else z.row
    val padX = if (onTop) 6f + cellW * (lastPad + 0.5f) - padW / 2f else side
    val padY = if (collections && !onTop) {
        rowsTop + when (lastPad) {
            VMENU_ADD -> 0f
            VMENU_ADJUST -> z.row.toFloat()
            else -> (z.row * 2 + z.div).toFloat()
        }
    } else when (lastPad) {
        VMENU_SAVE_VIDEO -> rowsTop
        VMENU_ADD -> rowsTop + extra
        VMENU_ADJUST -> rowsTop + extra + z.row
        else -> z.pad + (z.topRow - square) / 2f
    }
    val padAlpha by animateFloatAsState(if (hover >= 0) 1f else 0f, tween(AnimCurves.holdPill.durationMs, easing = AnimCurves.holdPill.easing()))
    val glide: AnimationSpec<Float> = if (padAlpha < 0.05f) snap() else spring(stiffness = 800f)
    val ax by animateFloatAsState(padX, glide)
    val ay by animateFloatAsState(padY, glide)
    val aw by animateFloatAsState(padW, glide)
    val ah by animateFloatAsState(padH, glide)

    Box(
        Modifier
            // Above the bottom bar and the other buttons, so a touch on them closes the menu too
            .zIndex(10f)
            .fillMaxSize()
            .then(
                // While the menu is open this covers the whole screen. A finger that goes down outside
                // closes it, however much that finger moves and whatever lies under it.
                if (open) Modifier.pointerInput(anchorRight + shiftX, anchorTop + shiftY, motion) {
                    awaitPointerEventScope {
                        while (true) {
                            val d = awaitFirstDown(requireUnconsumed = false)
                            d.consume()
                            var last = d.position
                            fun inside(p: Offset) = viewerMenuContains(p.x, p.y, anchorRight + shiftX, anchorTop + shiftY, density, motion, collections)
                            fun at(p: Offset) = viewerMenuIndexFor(p.x, p.y, anchorRight + shiftX, anchorTop + shiftY, density, motion, collections)
                            val startedInside = inside(d.position)
                            onHover(at(last))
                            // Nothing happens while the finger is down, wherever it goes
                            while (true) {
                                val ev = awaitPointerEvent()
                                for (ch in ev.changes) {
                                    if (ch.id == d.id) last = ch.position
                                    ch.consume()
                                }
                                if (ev.changes.none { it.pressed }) break
                                onHover(at(last))
                            }
                            onHover(-1)
                            // A finger that began on the menu never closes it, wherever it is let go
                            if (!startedInside) {
                                onDismiss()
                            } else if (inside(last)) {
                                val i = at(last)
                                if (i >= 0) onPick(i)
                            }
                        }
                    }
                } else Modifier
            )
            .then(
                // A finger that goes down on the open menu: the stretch and the light follow it
                if (open) Modifier.pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            val d = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                            touch.press(d.position)
                            while (true) {
                                val ev = awaitPointerEvent(PointerEventPass.Initial)
                                val ch = ev.changes.firstOrNull { it.id == d.id } ?: break
                                touch.move(ch.position)
                                if (!ch.pressed) break
                            }
                            touch.release()
                        }
                    }
                } else Modifier
            )
    ) {
        Box(
            Modifier
                .offset { IntOffset(nodeLeft.roundToInt(), nodeTop.roundToInt()) }
                .size((w / density).dp, (h / density).dp)
                .then(if (glassAlpha < 0.999f) Modifier.graphicsLayer { alpha = glassAlpha } else Modifier)
                .drawBackdrop(
                    backdrop = backdrop,
                    shape = { shape },
                    effects = {
                        vibrancy()
                        blur(DockSettings.holdMenuBlurDp.dp.toPx() * DockSettings.vmGlassBlur / 100f)
                        if (moving > 0f || gooey) {
                            gooLens(outline, (10f + 12f * moving).dp.toPx() * refract, (20f + 16f * moving).dp.toPx() * refract)
                        } else {
                            lens(10.dp.toPx() * refract, 20.dp.toPx() * refract)
                        }
                    },
                    highlight = { glassHighlight(DockSettings.holdMenuHlPercent / 100f * DockSettings.vmGlassRim / 100f) },
                    darkHighlight = { glassDarkRim(rimDark) },
                    darkHighlight2 = { glassDarkRimTop(rimDark) },
                    layerBlock = {
                        // The whole menu (and its text) stretches towards the finger and slides a little
                        val width = size.width
                        val height = size.height
                        val progress = touch.hl.pressProgress
                        val scale = lerp(1f, 1f + DockSettings.viewerMenuPressDp.dp.toPx() / height, progress)
                        val maxOffset = minOf(size.minDimension, DockSettings.viewerMenuDragLimitDp.dp.toPx()).coerceAtLeast(0.01f)
                        val offset = touch.hl.offset
                        translationX = maxOffset * tanh(0.05f * offset.x / maxOffset)
                        translationY = maxOffset * tanh(0.05f * offset.y / maxOffset)
                        val maxDragScale = DockSettings.viewerMenuStretchDp.dp.toPx() / height
                        val offsetAngle = atan2(offset.y, offset.x)
                        scaleX = scale + maxDragScale * abs(cos(offsetAngle) * offset.x / size.maxDimension) * (width / height).fastCoerceAtMost(1f)
                        scaleY = scale + maxDragScale * abs(sin(offsetAngle) * offset.y / size.maxDimension) * (height / width).fastCoerceAtMost(1f)
                    },
                    onDrawSurface = {
                        // 0 = painted like the button, 1 = like the menu
                        val own = when (phase) {
                            3 -> 1f
                            4 -> 1f - ramp((tauC.value - 6f) / 11f)
                            else -> ramp((tau.value - 2f) / 9f)
                        }
                        val menuColor = glassButtonColor(dark)
                            ?: if (dark) surface else surface.compositeOver(glassLightTint())
                        val button = buttonColor()
                        drawRect(if (button.isSpecified) lerp(button, menuColor, own) else menuColor)
                        if (boost * own > 0.003f) drawRect(Color.White.copy(alpha = boost * own))
                    }
                )
                .then(touch.hl.modifier)
                .clip(shape)
        ) {
            // The text stays where it will be in the finished menu; the growing glass uncovers it
            Box(
                Modifier
                    .graphicsLayer {
                        val bend = 44.dp.toPx() * moving * (DockSettings.holdMenuRefractPercent / 100f) * (DockSettings.vmWarp / 100f)
                        renderEffect = if (contentShader != null && bend > 0.5f) {
                            gooWarpEffect(contentShader, outline, 32.dp.toPx(), bend)
                        } else null
                    }
                    .layout { m, c ->
                    val p = m.measure(Constraints.fixed((z.w * density).roundToInt(), (vmHeight(motion, z) * density).roundToInt()))
                    layout(c.maxWidth, c.maxHeight) {
                        p.place((finalLeft + shiftX - nodeLeft).roundToInt(), (anchorTop + shiftY - nodeTop).roundToInt())
                    }
                }
            ) {
                Column(
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            alpha = contentAlpha
                            scaleX = contentScale
                            scaleY = contentScale * contentStretch
                            transformOrigin = TransformOrigin(0.5f, 0f)
                            translationX = contentShiftX
                            translationY = contentShiftY
                            renderEffect = if (blurPx > 0.5f) BlurEffect(blurPx, blurPx, TileMode.Decal) else null
                        }
                        .drawBehind {
                            if (padAlpha > 0.01f) drawRoundRect(
                                fg.copy(alpha = DockSettings.vmPadAlpha / 100f * padAlpha),
                                topLeft = Offset(ax.dp.toPx(), ay.dp.toPx()),
                                size = Size(aw.dp.toPx(), ah.dp.toPx()),
                                cornerRadius = CornerRadius(DockSettings.vmPadCorner.dp.toPx())
                            )
                        }
                        .padding(vertical = z.pad.dp)
                ) {
                    if (collections) {
                        CollectionsMenu(fg, z)
                    } else {
                        Row(Modifier.fillMaxWidth().height(z.topRow.dp).padding(horizontal = 6.dp)) {
                            TopCell(MenuCopyFillIcon, AppStrings.pick("Sao chép", "Copy"), fg, Modifier.weight(1f))
                            TopCell(MenuDuplicateFillIcon, AppStrings.pick("Nhân bản", "Duplicate"), fg, Modifier.weight(1f))
                            TopCell(MenuHideFillIcon, AppStrings.pick("Ẩn", "Hide"), fg, Modifier.weight(1f))
                        }
                        Box(
                            Modifier.fillMaxWidth().height(z.div.dp).padding(horizontal = DockSettings.vmDivPad.dp),
                            contentAlignment = Alignment.Center
                        ) { Box(Modifier.fillMaxWidth().height(1.dp).background(fg.copy(alpha = DockSettings.vmDivAlpha / 100f))) }
                        if (motion) {
                            MenuRow(MenuVideoIcon, AppStrings.pick("Lưu thành video", "Save as video"), fg)
                            Box(
                                Modifier.fillMaxWidth().height(z.div.dp).padding(horizontal = DockSettings.vmDivPad.dp),
                                contentAlignment = Alignment.Center
                            ) { Box(Modifier.fillMaxWidth().height(1.dp).background(fg.copy(alpha = DockSettings.vmDivAlpha / 100f))) }
                        }
                        MenuRow(MenuAddIcon, AppStrings.pick("Thêm vào", "Add to"), fg)
                        MenuRow(ViewerInfoIcon, AppStrings.pick("Điều chỉnh thông tin", "Adjust information"), fg)
                    }
                }
            }
        }
        if (open && contentShader == null && isRuntimeShaderSupported()) {
            BasicText(
                "Goo shader: " + gooShaderError,
                Modifier.padding(start = 16.dp, top = 200.dp, end = 16.dp),
                style = TextStyle(Color.Red, 11.sp)
            )
        }
        if (dots > 0.01f) {
            val icon = dotsDp
            var dotsX = buttonX
            var dotsY = buttonY
            if (phase == 4) {
                val t = tauC.value
                if (t < 14f) {
                    dotsX += tableAt(VM_DOTS_X, t - 7f) * anchorSize
                    dotsY += tableAt(VM_DOTS_Y, t - 7f) * anchorSize
                } else {
                    dotsY += restDrop(t) * anchorSize
                }
            }
            Box(
                Modifier
                    .offset {
                        IntOffset(
                            (dotsX - icon * density / 2f).roundToInt(),
                            (dotsY - icon * density / 2f).roundToInt()
                        )
                    }
                    .size(icon.dp)
                    .paint(
                        rememberVectorPainter(EllipsisIcon), colorFilter = ColorFilter.tint(fg), alpha = dots,
                        contentScale = ContentScale.Fit
                    )
            )
        }
    }
}

/** The entries of the Collections menu: three layouts on top, then plain rows. They do nothing yet. */
@Composable
private fun CollectionsMenu(fg: Color, z: VmLook) {
    val line: @Composable () -> Unit = {
        Box(
            Modifier.fillMaxWidth().height(z.div.dp).padding(horizontal = z.divPad.dp),
            contentAlignment = Alignment.Center
        ) { Box(Modifier.fillMaxWidth().height(1.dp).background(fg.copy(alpha = DockSettings.vmDivAlpha / 100f))) }
    }
    Row(Modifier.fillMaxWidth().height(z.topRow.dp).padding(horizontal = 6.dp)) {
        listOf(MenuGridFeatureIcon, MenuGrid3Icon, MenuGrid2Icon).forEachIndexed { i, icon ->
            Box(Modifier.weight(1f).fillMaxSize(), contentAlignment = Alignment.Center) {
                // the layout in use
                if (i == 0) Box(
                    Modifier.size(z.square.dp).background(
                        fg.copy(alpha = DockSettings.vmPadAlpha / 100f), RoundedCornerShape(DockSettings.vmPadCorner.dp)
                    )
                )
                Box(
                    Modifier.size(z.icon.dp).paint(
                        rememberVectorPainter(icon), colorFilter = ColorFilter.tint(fg), contentScale = ContentScale.Fit
                    )
                )
            }
        }
    }
    line()
    PlainRow(AppStrings.pick("Hiển thị tất cả", "Expand All"), fg, z)
    PlainRow(AppStrings.pick("Thu nhỏ tất cả", "Collapse All"), fg, z)
    line()
    PlainRow(AppStrings.pick("Sắp xếp lại", "Reorder"), fg, z)
}

@Composable
private fun PlainRow(label: String, fg: Color, z: VmLook) {
    Box(
        Modifier.fillMaxWidth().height(z.row.dp).padding(horizontal = z.indent.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        BasicText(
            label, maxLines = 1,
            style = TextStyle(fg, z.text.sp, fontFamily = AppFonts.family(z.weight.toInt()), fontSynthesis = FontSynthesis.None)
        )
    }
}

@Composable
private fun TopCell(icon: ImageVector, label: String, fg: Color, modifier: Modifier) {
    Box(
        modifier
            .fillMaxSize()
            .padding(horizontal = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                Modifier.size(DockSettings.viewerMenuIconDp.dp).paint(
                    rememberVectorPainter(icon), colorFilter = ColorFilter.tint(fg), contentScale = ContentScale.Fit
                )
            )
            Spacer(Modifier.height(DockSettings.vmGap.dp))
            BasicText(
                label, maxLines = 1,
                style = TextStyle(fg, DockSettings.viewerMenuLabelSp.sp, fontFamily = AppFonts.family(DockSettings.viewerMenuLabelWeight.toInt()), fontSynthesis = FontSynthesis.None)
            )
        }
    }
}

@Composable
private fun MenuRow(icon: ImageVector, label: String, fg: Color) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(VM_ROW.dp)
            .padding(horizontal = DockSettings.vmSide.dp)
    ) {
        Row(
            Modifier.fillMaxSize().padding(horizontal = DockSettings.vmRowPad.dp),
            horizontalArrangement = Arrangement.spacedBy(DockSettings.vmRowGap.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(DockSettings.vmRowIcon.dp).paint(
                    rememberVectorPainter(icon), colorFilter = ColorFilter.tint(fg), contentScale = ContentScale.Fit
                )
            )
            BasicText(
                label, maxLines = 1,
                modifier = Modifier.weight(1f),
                style = TextStyle(fg, DockSettings.vmRowText.sp, fontFamily = AppFonts.family(DockSettings.vmRowWeight.toInt()), fontSynthesis = FontSynthesis.None)
            )
            Box(
                Modifier.size(13.dp).paint(
                    rememberVectorPainter(ViewerChevronIcon), colorFilter = ColorFilter.tint(fg.copy(alpha = 0.55f)), contentScale = ContentScale.Fit
                )
            )
        }
    }
}
