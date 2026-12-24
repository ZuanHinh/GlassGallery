package com.kyant.backdrop.catalog

import android.Manifest
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.provider.Settings
import android.util.LruCache
import android.util.Size
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.draw.clip
import java.util.concurrent.Executors
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.flow.first
import androidx.compose.foundation.layout.Spacer
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.unit.IntSize
import android.graphics.ImageDecoder
import kotlin.math.exp
import kotlin.math.roundToInt
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.text.font.FontSynthesis
import androidx.compose.ui.unit.Dp
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.IntOffset
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.derivedStateOf
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import kotlinx.coroutines.withTimeoutOrNull
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.TransformOrigin
import kotlin.math.pow
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.delay
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import kotlin.math.abs
import androidx.compose.ui.graphics.asAndroidBitmap
import kotlin.math.hypot
import kotlin.math.tanh
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import java.util.Calendar

/** Bumped by the activity on every resume so the library re-checks permission and re-scans. */
object PhotoLibraryState {
    var refreshTick by mutableIntStateOf(0)
}

internal class Photo(
    val id: Long,
    val uri: Uri,
    val orientation: Int,
    val dateMillis: Long,
    val width: Int,
    val height: Int,
    val isVideo: Boolean = false
) {
    /** Width / height as displayed (after rotation), kept between 9:21 and 21:9. */
    val aspect: Float
        get() {
            if (width <= 0 || height <= 0) return 1f
            val sideways = orientation == 90 || orientation == 270
            val ratio = if (sideways) height.toFloat() / width else width.toFloat() / height
            return ratio.coerceIn(9f / 21f, 21f / 9f)
        }
}

/**
 * Where the photo under the pinch point sits in the current grid (x/y/w = top-left and width,
 * "c") and where it will sit in the grid being zoomed to ("t"). Both grids are scaled and moved
 * so that this photo glides from its old cell to its new one while the rest of each grid follows.
 */
private class PinchGeo(
    val photoIndex: Int, val fromLevel: Int, val toLevel: Int,
    /** The photo under the fingers in the current grid (position and size on screen)... */
    val xc: Float, val yc: Float, val wc: Float, val hc: Float,
    /** ...and the same photo in the target grid. */
    val xt: Float, val yt: Float, val wt: Float, val ht: Float,
    /** Where the fingers are on the photo in the current grid (0..1 across, 0..1 down)... */
    u: Float, v: Float,
    /** ...and across the cell they end up on in the target grid (the fingers never jump). */
    ut: Float,
    /** True when the target cell is the very same photo (it then morphs shape under the fingers). */
    val anchored: Boolean,
    /** False until the target grid has really been measured at its new position (not drawn before). */
    val measured: Boolean = false
) {
    private val acx = xc + u * wc
    private val acy = yc + v * hc
    private val atx = xt + ut * wt
    private val aty = yt + v * ht
    private fun x(p: Float) = acx + (atx - acx) * p
    private fun y(p: Float) = acy + (aty - acy) * p

    /**
     * Both grids are scaled (about their top-left corner) and moved so that, at stage [p], the
     * held photo has the same size in both and sits where the fingers are: the grid being left
     * grows (or shrinks) until its photos are as big as the target's, and the target starts
     * small (or big) and arrives at its natural size.
     */
    fun applyCurrent(g: GraphicsLayerScope, p: Float) {
        val s = (wt / wc).pow(p)
        g.transformOrigin = TransformOrigin(0f, 0f)
        g.scaleX = s; g.scaleY = s
        g.translationX = x(p) - s * acx
        g.translationY = y(p) - s * acy
    }

    fun applyTarget(g: GraphicsLayerScope, p: Float) {
        val s = (wc / wt).pow(1f - p)
        g.transformOrigin = TransformOrigin(0f, 0f)
        g.scaleX = s; g.scaleY = s
        g.translationX = x(p) - s * atx
        g.translationY = y(p) - s * aty
    }

    /**
     * Where the photo under the fingers is drawn at stage [p]: halfway between its place in the
     * scaled current grid and its place in the scaled target grid (its square cell turns into
     * the photo's own shape, or back). Fills out[0..3] = x, y, w, h.
     */
    fun anchorRect(p: Float, out: FloatArray, cell: CellInfo? = null) {
        val sc = (wt / wc).pow(p)
        val st = (wc / wt).pow(1f - p)
        val cx = x(p) - sc * (acx - xc)
        val cy = y(p) - sc * (acy - yc)
        val tx = x(p) - st * (atx - xt)
        val ty = y(p) - st * (aty - yt)
        // The frame changes height late when going to one per row, early when leaving it
        val q = when {
            toLevel == 0 -> p * p
            fromLevel == 0 -> 1f - (1f - p) * (1f - p)
            else -> p
        }
        out[0] = cx + (tx - cx) * p
        out[1] = cy + (ty - cy) * q
        out[2] = sc * wc + (st * wt - sc * wc) * p
        out[3] = sc * hc + (st * ht - sc * hc) * q
    }
}

/** The photo under the fingers while zooming: hidden in the grids, drawn by [AnchorPhoto]. */
private val hiddenPhoto = mutableIntStateOf(-1)

/**
 * The photo you are holding, drawn on top of both grids: it grows (or shrinks) with your fingers
 * and its frame changes shape from the square cell to the photo's own proportions, showing the
 * whole picture (cover-cropped at every step), while the other photos just fade.
 */
@Composable
private fun AnchorPhoto(photo: Photo, geo: PinchGeo, live: () -> CellInfo?, progress: () -> Float) {
    val density = LocalDensity.current
    val r0 = with(density) { cornerFor(geo.fromLevel).dp.toPx() }
    val r1 = with(density) { cornerFor(geo.toLevel).dp.toPx() }
    val rect = remember { FloatArray(4) }
    Spacer(
        Modifier
            .fillMaxSize()
            .drawBehind {
                thumbVersion.intValue
                val p = progress().coerceIn(0f, 1f)
                val img = cachedThumb(photo.id, min(geo.fromLevel, geo.toLevel)) ?: return@drawBehind
                geo.anchorRect(p, rect, live())
                val x = rect[0]; val y = rect[1]; val w = rect[2]; val h = rect[3]
                if (w < 1f || h < 1f) return@drawBehind
                val scale = max(w / img.width, h / img.height)
                val sw = (w / scale).roundToInt().coerceIn(1, img.width)
                val sh = (h / scale).roundToInt().coerceIn(1, img.height)
                val srcOffset = IntOffset((img.width - sw) / 2, (img.height - sh) / 2)
                val dstOffset = IntOffset(x.roundToInt(), y.roundToInt())
                val dstSize = IntSize(w.roundToInt().coerceAtLeast(1), h.roundToInt().coerceAtLeast(1))
                val radius = r0 + (r1 - r0) * p
                val back = img.hasAlpha
                if (radius > 0f) {
                    val path = Path().apply {
                        addRoundRect(RoundRect(x, y, x + w, y + h, CornerRadius(radius)))
                    }
                    clipPath(path) {
                        if (back) drawRect(gridBackdrop, Offset(x, y), androidx.compose.ui.geometry.Size(w, h))
                        drawImage(img, srcOffset, IntSize(sw, sh), dstOffset, dstSize, filterQuality = FilterQuality.Low)
                    }
                } else {
                    if (back) drawRect(gridBackdrop, Offset(x, y), androidx.compose.ui.geometry.Size(w, h))
                    drawImage(img, srcOffset, IntSize(sw, sh), dstOffset, dstSize, filterQuality = FilterQuality.Low)
                }
            }
    )
}

/**
 * Fingers on a held photo. The finger that started the hold, and any later touch, both report
 * here: moving over the menu picks an entry (lifting selects it); moving elsewhere drags the
 * photo with resistance; moving fast starts a system drag and drop.
 */
private class HoldTouch {
    val photo = FloatArray(4) // final photo rect (px)
    val menu = FloatArray(4) // final menu rect (px)
    var density = 1f
    var menuOpen = false
    var hover by mutableIntStateOf(-1)
    var offX by mutableFloatStateOf(0f)
    var offY by mutableFloatStateOf(0f)
    private var mode = 0 // 0 undecided, 1 menu, 2 drag
    private var fromHold = false
    private var start = Offset.Zero
    private var anchor = Offset.Zero
    private var dnd = false
    private val tracker = androidx.compose.ui.input.pointer.util.VelocityTracker()
    // Android drag and drop: 0 none, 1 the system is dragging the photo, 2 the photo flies back
    var dndPhase by mutableIntStateOf(0)
    var dndFade by mutableFloatStateOf(1f)
    // What the held photo shows: the sharpest picture, or a video that plays at once
    var video by mutableStateOf<AndroidViewerVideo?>(null)
    var full by mutableStateOf<ImageBitmap?>(null)
    // More photos picked up (by other fingers) while the first is being dragged
    val extras = androidx.compose.runtime.mutableStateListOf<Int>()
    var shadowView: android.view.View? = null
    var shadow: android.view.View.DragShadowBuilder? = null
    var shadowCount = 1
    fun refreshShadow() {
        shadowCount = 1 + extras.size
        val v = shadowView
        val s = shadow
        if (v != null && s != null && Build.VERSION.SDK_INT >= 24) {
            try { v.updateDragShadow(s) } catch (_: Throwable) {}
        }
    }
    var ghostX by mutableFloatStateOf(0f)
    var ghostY by mutableFloatStateOf(0f)
    var ghostW = 0f
    var ghostH = 0f
    var returnP by mutableFloatStateOf(0f)
    var lastPos = Offset.Zero
    var onSelect: (Int) -> Unit = {}
    var onOpen: () -> Unit = {}
    var onDismiss: () -> Unit = {}
    var onDrag: () -> Unit = {}
    var onSettle: () -> Unit = {}

    private fun inRect(r: FloatArray, p: Offset) =
        p.x >= r[0] && p.x <= r[0] + r[2] && p.y >= r[1] && p.y <= r[1] + r[3]

    private fun menuIndex(p: Offset) = holdMenuIndexAtDp((p.y - menu[1]) / density)

    fun begin(p: Offset, hold: Boolean, time: Long) {
        start = p; anchor = p; fromHold = hold; mode = 0; dnd = false; hover = -1
        tracker.resetTracking()
        tracker.addPosition(time, p)
        if (!hold && menuOpen && inRect(menu, p)) {
            mode = 1
            hover = menuIndex(p)
        }
    }

    fun move(p: Offset, time: Long, slop: Float) {
        if (dnd) return
        tracker.addPosition(time, p)
        lastPos = p
        if (menuOpen && inRect(menu, p) && mode != 2) {
            mode = 1
            hover = menuIndex(p)
            return
        }
        if (mode == 1) { hover = -1; return }
        if (mode == 0 && (p - start).getDistance() > slop) { mode = 2; anchor = p }
        if (mode == 2) {
            val d = p - anchor
            val len = d.getDistance()
            if (len > 0f) {
                val lim = 140f * density
                val k = lim * tanh(len * DockSettings.holdDragResistPercent / 100f / lim) / len
                offX = d.x * k; offY = d.y * k
            }
            val v = tracker.calculateVelocity()
            if (hypot(v.x, v.y) / density > DockSettings.holdDragSpeedDpS) {
                dnd = true
                onDrag()
            }
        }
    }

    fun up(p: Offset) {
        if (dnd) return
        when (mode) {
            1 -> { val h = hover; hover = -1; if (h >= 0) onSelect(h) }
            2 -> onSettle()
            else -> if (!fromHold) {
                if (inRect(photo, p)) onOpen() else if (!inRect(menu, p)) onDismiss()
            }
        }
    }
}

/**
 * Where a held photo ends up: its whole picture (at most 21:9 wide or 9:21 tall), sized from the
 * long side = the cell width x the zoom setting (1 per row uses the 3 per row cell size, because
 * its photo is already full width), sticking to the side it was on, pushed clear of the header
 * and the dock. Result in [out]: x, y, width, height.
 */
private fun holdFinalRect(
    cell: FloatArray, aspect: Float, level: Int, w0: Float, h0: Float,
    topPx: Float, bottomPx: Float, menuH: Float, gap: Float, out: FloatArray
) {
    val cw = cell[2]; val cx0 = cell[0]; val cy0 = cell[1]; val ch = cell[3]
    val a = aspect.coerceIn(9f / 21f, 21f / 9f)
    // Every level grows to the same size: the 5 per row cell, doubled (that is the square the
    // photo's centre fills; the rest of the picture shows around it)
    val short = (w0 / 5f) * DockSettings.holdScalePercent / 100f
    var w = if (a >= 1f) short * a else short
    var h = w / a
    val availH = (h0 - topPx - bottomPx - menuH - gap).coerceAtLeast(1f)
    val availW = (w0 - 2f * topPx).coerceAtLeast(1f) // the same fixed gap on the left and right
    if (h > availH) { h = availH; w = h * a }
    if (w > availW) { w = availW; h = w / a }
    val x = when {
        cx0 <= 2f && cx0 + cw < w0 - 2f -> cx0
        cx0 + cw >= w0 - 2f && cx0 > 2f -> cx0 + cw - w
        else -> cx0 + cw / 2f - w / 2f
    }.coerceIn(topPx, (w0 - topPx - w).coerceAtLeast(topPx))
    // Stays on its own row; only if the photo and the menu under it would run off the bottom
    // does the whole block move up
    var top = cy0 + ch / 2f - h / 2f
    top = min(top, h0 - bottomPx - (h + gap + menuH))
    top = max(top, topPx)
    out[0] = x; out[1] = top; out[2] = w; out[3] = h
}

/**
 * The photo held down (5 / 3 / 1 per row): everything else dims, the photo shakes briefly, slides
 * clear of the header / dock if it needs to, then grows to show its whole picture and stays put.
 * Tapping the dimmed area puts it back.
 */
@Composable
private fun HoldPhoto(
    photo: Photo, level: Int, cell: FloatArray, t: () -> Float, releasing: () -> Boolean,
    topPx: Float, bottomPx: Float, backdrop: com.kyant.backdrop.Backdrop,
    touch: HoldTouch
) {
    val density = LocalDensity.current
    val menuW = with(density) { HOLD_MENU_WIDTH_DP.dp.toPx() }
    val menuH = with(density) { HOLD_MENU_HEIGHT_DP.dp.toPx() }
    val menuGap = with(density) { 10.dp.toPx() }
    val r0 = with(density) { cornerFor(level).dp.toPx() }
    val r1 = with(density) { DockSettings.holdRadiusDp.dp.toPx() }
    val extra = with(density) { 6.dp.toPx() }
    val fin = remember { FloatArray(4) }
    androidx.compose.foundation.layout.BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    if (releasing() || touch.dndPhase != 0) return@awaitEachGesture
                    down.consume()
                    touch.begin(down.position, false, down.uptimeMillis)
                    val slop = viewConfiguration.touchSlop
                    while (true) {
                        val ev = awaitPointerEvent()
                        val ch = ev.changes.firstOrNull { it.id == down.id } ?: break
                        ch.consume()
                        if (ch.pressed) touch.move(ch.position, ch.uptimeMillis, slop)
                        else { touch.up(ch.position); break }
                    }
                }
            }
    ) {
    val sw0 = constraints.maxWidth.toFloat()
    val sh0 = constraints.maxHeight.toFloat()
    // Where the photo and the menu end up, for the finger to hit-test against
    touch.density = density.density
    holdFinalRect(cell, photo.aspect, level, sw0, sh0, topPx, bottomPx, menuH, menuGap, touch.photo)
    run {
        val p = touch.photo
        touch.menu[0] = (p[0] + p[2] / 2f - menuW / 2f).coerceIn(topPx, (sw0 - topPx - menuW).coerceAtLeast(topPx))
        touch.menu[1] = p[1] + p[3] + menuGap
        touch.menu[2] = menuW
        touch.menu[3] = menuH
    }
    Spacer(
        Modifier
            .fillMaxSize()
            .drawBehind {
                thumbVersion.intValue
                val tt = t().coerceIn(0f, 1f)
                val img = touch.full ?: cachedAtLeast(photo.id, level) ?: cachedThumb(photo.id, level) ?: return@drawBehind
                val cx0 = cell[0]; val cw = cell[2]; val ch = cell[3]
                if (cw < 1f || ch < 1f) return@drawBehind
                holdFinalRect(cell, photo.aspect, level, size.width, size.height, topPx, bottomPx, menuH, menuGap, fin)
                val cyc = cell[1] + ch / 2f
                val cyF = fin[1] + fin[3] / 2f
                // One progress (already eased by the animation) drives dimming, sliding and growing
                val dimT = tt
                val moveT = tt
                val scaleT = tt
                drawRect(Color.Black.copy(alpha = (DockSettings.holdDimPercent / 100f).coerceIn(0f, 1f) * dimT * touch.dndFade))
                // While the system drags the photo, only its shadow is seen
                if (touch.dndPhase == 1) return@drawBehind
                val ret = touch.dndPhase == 2
                val p2 = touch.returnP
                val gw = touch.ghostW
                val gh = touch.ghostH
                val cy = cyc + (cyF - cyc) * moveT
                val w = if (ret) gw + (cw - gw) * p2 else cw + (fin[2] - cw) * scaleT
                val h = if (ret) gh + (ch - gh) * p2 else ch + (fin[3] - ch) * scaleT
                val x0 = cx0 + (fin[0] - cx0) * scaleT
                val x = if (ret) (touch.ghostX - gw / 2f) + (cx0 - (touch.ghostX - gw / 2f)) * p2 else x0 + touch.offX
                val y = if (ret) (touch.ghostY - gh / 2f) + (cell[1] - (touch.ghostY - gh / 2f)) * p2 else cy - h / 2f + touch.offY
                val ringT = if (ret) 1f - p2 else scaleT
                touch.menuOpen = tt > 0.85f
                // A short shake while it is pressed and sliding, then it holds still
                val shake = 0f // no software shake: the phone's own vibration is enough
                val r = if (ret) r1 + (r0 - r1) * p2 else r0 + (r1 - r0) * scaleT
                val scale = max(w / img.width, h / img.height)
                val sw = (w / scale).roundToInt().coerceIn(1, img.width)
                val sh = (h / scale).roundToInt().coerceIn(1, img.height)
                rotate(shake, pivot = Offset(x + w / 2f, y + h / 2f)) {
                    val path = Path().apply { addRoundRect(RoundRect(x, y, x + w, y + h, CornerRadius(r))) }
                    clipPath(path) {
                        if (img.hasAlpha) drawRect(gridBackdrop, Offset(x, y), androidx.compose.ui.geometry.Size(w, h))
                        drawImage(
                            img, IntOffset((img.width - sw) / 2, (img.height - sh) / 2), IntSize(sw, sh),
                            IntOffset(x.roundToInt(), y.roundToInt()),
                            IntSize(w.roundToInt().coerceAtLeast(1), h.roundToInt().coerceAtLeast(1)),
                            filterQuality = FilterQuality.Low
                        )
                    }
                }
            }
    )
    // A held video plays right away, on top of its still picture
    val hv = touch.video
    if (hv != null && touch.dndPhase == 0 && !releasing()) {
        hv.Content(
            Modifier
                .offset { IntOffset((touch.photo[0] + touch.offX).roundToInt(), (touch.photo[1] + touch.offY).roundToInt()) }
                .size(with(density) { touch.photo[2].toDp() }, with(density) { touch.photo[3].toDp() })
                .graphicsLayer {
                    alpha = if (t() >= 0.98f && hv.hasFrame) 1f else 0f
                    shape = RoundedCornerShape(r1)
                    clip = true
                }
        )
    }
    // The Liquid Glass menu grows out under the photo
    val tNow = t().coerceIn(0f, 1f)
    if (tNow > 0.02f && touch.dndFade > 0.01f) {
        holdFinalRect(cell, photo.aspect, level, sw0, sh0, topPx, bottomPx, menuH, menuGap, fin)
        val cyc = cell[1] + cell[3] / 2f
        val cyF = fin[1] + fin[3] / 2f
        val cyT = cyc + (cyF - cyc) * tNow
        val hT = cell[3] + (fin[3] - cell[3]) * tNow
        val wT = cell[2] + (fin[2] - cell[2]) * tNow
        val xT = cell[0] + (fin[0] - cell[0]) * tNow
        val mx = (xT + wT / 2f - menuW / 2f).coerceIn(topPx, (sw0 - topPx - menuW).coerceAtLeast(topPx))
        val my = cyT + hT / 2f + menuGap * tNow
        HoldMenu(
            backdrop,
            Modifier
                .offset { IntOffset(mx.roundToInt(), my.roundToInt()) }
                .width(HOLD_MENU_WIDTH_DP.dp)
                .graphicsLayer {
                    val k = t().coerceIn(0f, 1f)
                    alpha = ((k - 0.25f) / 0.75f).coerceIn(0f, 1f) * touch.dndFade
                    val sc = 0.5f + 0.5f * k
                    scaleX = sc; scaleY = sc
                    transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.5f, 0f)
                },
            hover = { touch.hover }
        )
    }
    }
}

/** Photos per row for each zoom level, from the biggest photos to the smallest. */
private var pinchDebug by mutableStateOf("")
private var releaseDebug by mutableStateOf("")

/** What transparent pictures (PNG) are drawn over: white in light mode, black in dark mode. */
private var gridBackdrop by mutableStateOf(Color.White)

internal val COLUMN_LEVELS = intArrayOf(1, 3, 5, 10, 20)
private const val DEFAULT_LEVEL = 2 // 5 per row

/** Thumbnail edge (px) requested for each level, so big photos stay sharp and tiny ones stay cheap. */
private val THUMB_SIZES = intArrayOf(1000, 480, 320, 160, 96)

/** Width (px) of the screen: one-per-row photos are decoded at this width so they look sharp. */
internal var fullWidthPx = 1080

// Each level's thumbnails are about as big as the cells they fill (a bit more): fewer bytes per
// photo, so hundreds fit on screen without crowding the GPU's texture memory
internal fun thumbEdge(level: Int) = when (level) {
    0 -> fullWidthPx
    1 -> (fullWidthPx / 3f * 1.1f).roundToInt()
    2 -> (fullWidthPx / 5f * 1.1f).roundToInt()
    3 -> (fullWidthPx / 10f * DockSettings.thumbSharp10 / 100f).roundToInt()
    else -> (fullWidthPx / 20f * DockSettings.thumbSharp20 / 100f).roundToInt()
}

/** Corner radius (dp) of the photos: adjustable for 1/3/5 per row, none from 10 per row. */
internal fun cornerFor(level: Int) = when (level) {
    0 -> DockSettings.corner1Dp
    1 -> DockSettings.corner3Dp
    2 -> DockSettings.corner5Dp
    else -> 0f
}

internal fun spacingFor(columns: Int) = when {
    columns >= 10 -> 0.dp
    columns == 5 -> DockSettings.gap5Dp.dp
    columns == 3 -> DockSettings.gap3Dp.dp
    else -> DockSettings.gap1Dp.dp
}

// Decode at most 4 thumbnails at once. Without this limit, every visible/scrolled-past cell
// starts its own decode at the same time and the CPU and storage are overwhelmed.
internal val decodeGate = Semaphore(3)

private fun backgroundPool(threads: Int, priority: Int) = Executors.newFixedThreadPool(threads) { r ->
    Thread {
        android.os.Process.setThreadPriority(priority)
        r.run()
    }.apply { isDaemon = true }
}.asCoroutineDispatcher()

// Decoding runs on low-priority threads so it can never steal time from the UI thread
// (the true "background" priority starves the decoders of CPU, so visible photos are
// only slightly below normal; the 40 px job is the one that runs at background priority)
internal val decodeDispatcher = backgroundPool(3, 2)
// Full-size decodes of the viewer: one at a time, and a queued one is dropped if its photo was left
internal val previewDispatcher = java.util.concurrent.Executors.newSingleThreadExecutor().asCoroutineDispatcher()
internal val fullDispatcher = java.util.concurrent.Executors.newSingleThreadExecutor().asCoroutineDispatcher()
private val tinyDispatcher = backgroundPool(1, android.os.Process.THREAD_PRIORITY_BACKGROUND)

/** Time of the last touch: the background tiny-thumbnail job waits while the hand is busy. */
@Volatile
internal var lastTouchMs = 0L

/** Called by the activity for every touch, wherever it lands. */
fun noteTouch() {
    lastTouchMs = System.currentTimeMillis()
}

/** True while the list is moving too fast to read: nothing is decoded until it slows down. */
private val scrollFastFlow = kotlinx.coroutines.flow.MutableStateFlow(false)

/** True from the first touch of a pinch until its animation ends: no decoding meanwhile. */
private val pinchActive = kotlinx.coroutines.flow.MutableStateFlow(false)

// Thumbnails live in graphics memory (not the Java heap), so the cache can be much larger than
// 1/8 of the heap: it keeps a few hundred photos ready, which is what makes scrolling back and
// zooming smooth. Capped at 160 MB.
internal val thumbCache = object : LruCache<Long, ImageBitmap>(
    minOf(160 * 1024L, Runtime.getRuntime().maxMemory() / 1024 / 2).toInt()
) {
    override fun sizeOf(key: Long, value: ImageBitmap): Int = value.width * value.height * 4 / 1024
}

private fun holdEase() = CubicBezierEasing(
    DockSettings.holdCurveX1 / 100f, DockSettings.holdCurveY1 / 100f,
    DockSettings.holdCurveX2 / 100f, DockSettings.holdCurveY2 / 100f
)

internal fun cacheKey(id: Long, level: Int) = id * 8 + level

// A tiny (40 px) version of every photo, filled in the background. Whatever layout you zoom to
// has something to show on its very first frame (blurry, then it sharpens), so cells never
// appear empty and nothing has to be decoded in the middle of a pinch.
private const val TINY_EDGE = 40
private val tinyCache = object : LruCache<Long, ImageBitmap>(
    minOf(48 * 1024L, Runtime.getRuntime().maxMemory() / 1024 / 8).toInt()
) {
    override fun sizeOf(key: Long, value: ImageBitmap): Int = value.width * value.height * 4 / 1024 + 1
}

/** The thumbnail for this level, or any other resolution as a stand-in while the right one loads. */
internal fun cachedThumb(id: Long, level: Int): ImageBitmap? {
    thumbCache.get(cacheKey(id, level))?.let { return it }
    if (level >= 3) {
        // Tiny cells: a smaller picture (or the 40 px one) is far cheaper to draw than a big one
        for (l in level + 1 until COLUMN_LEVELS.size) thumbCache.get(cacheKey(id, l))?.let { return it }
        tinyCache.get(id)?.let { return it }
    }
    for (d in 1 until COLUMN_LEVELS.size) {
        for (l in intArrayOf(level + d, level - d)) {
            if (l in COLUMN_LEVELS.indices) thumbCache.get(cacheKey(id, l))?.let { return it }
        }
    }
    return tinyCache.get(id)
}

/**
 * A cached thumbnail that is at least as sharp as this level needs (the level's own, or a bigger
 * one from a closer zoom). Showing a bigger one just scales it down, so no decoding is needed
 * when zooming out.
 */
internal fun cachedAtLeast(id: Long, level: Int): ImageBitmap? {
    for (l in level downTo 0) thumbCache.get(cacheKey(id, l))?.let { return it }
    return null
}

/**
 * Android hides the place a picture was taken from apps that were not allowed to see it. With the
 * "media location" permission the unredacted file is opened instead.
 */
private fun originalUri(context: Context, uri: android.net.Uri): android.net.Uri {
    if (Build.VERSION.SDK_INT < 29) return uri
    if (context.checkSelfPermission(Manifest.permission.ACCESS_MEDIA_LOCATION) != PackageManager.PERMISSION_GRANTED) return uri
    return try { android.provider.MediaStore.setRequireOriginal(uri) } catch (e: Throwable) { uri }
}

private fun readPermissions(): Array<String> = when {
    Build.VERSION.SDK_INT >= 34 -> arrayOf(
        Manifest.permission.READ_MEDIA_IMAGES,
        Manifest.permission.READ_MEDIA_VIDEO,
        Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED
    )

    Build.VERSION.SDK_INT >= 33 -> arrayOf(
        Manifest.permission.READ_MEDIA_IMAGES,
        Manifest.permission.READ_MEDIA_VIDEO
    )
    else -> arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
}

private fun hasPhotoAccess(context: Context): Boolean {
    fun granted(p: String) =
        context.checkSelfPermission(p) == PackageManager.PERMISSION_GRANTED
    return when {
        Build.VERSION.SDK_INT >= 34 ->
            granted(Manifest.permission.READ_MEDIA_IMAGES) || granted(Manifest.permission.READ_MEDIA_VIDEO) ||
                granted(Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED)

        Build.VERSION.SDK_INT >= 33 ->
            granted(Manifest.permission.READ_MEDIA_IMAGES) || granted(Manifest.permission.READ_MEDIA_VIDEO)
        else -> granted(Manifest.permission.READ_EXTERNAL_STORAGE)
    }
}

/** All photos, oldest first, newest last. */
private fun queryPhotos(context: Context): List<Photo> {
    val collection = MediaStore.Images.Media.EXTERNAL_CONTENT_URI
    val projection = arrayOf(
        MediaStore.Images.Media._ID,
        MediaStore.Images.Media.ORIENTATION,
        MediaStore.Images.Media.DATE_TAKEN,
        MediaStore.Images.Media.DATE_ADDED,
        MediaStore.Images.Media.WIDTH,
        MediaStore.Images.Media.HEIGHT,
        MediaStore.MediaColumns.DISPLAY_NAME,
        MediaStore.Images.Media.BUCKET_ID
    )
    val sort = "${MediaStore.Images.Media.DATE_ADDED} ASC, ${MediaStore.Images.Media._ID} ASC"
    val result = ArrayList<Photo>()
    // Live Photos (iPhone): a picture and a short .MOV of the same name in the same folder
    val stillsByName = HashMap<String, Photo>()
    val liveClips = ArrayList<Triple<String, Photo, Long>>()
    try {
        context.contentResolver.query(collection, projection, null, null, sort)?.use { c ->
            val idCol = c.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
            val orientationCol = c.getColumnIndex(MediaStore.Images.Media.ORIENTATION)
            val takenCol = c.getColumnIndex(MediaStore.Images.Media.DATE_TAKEN)
            val addedCol = c.getColumnIndex(MediaStore.Images.Media.DATE_ADDED)
            val widthCol = c.getColumnIndex(MediaStore.Images.Media.WIDTH)
            val heightCol = c.getColumnIndex(MediaStore.Images.Media.HEIGHT)
            val nameCol = c.getColumnIndex(MediaStore.MediaColumns.DISPLAY_NAME)
            val bucketCol = c.getColumnIndex(MediaStore.Images.Media.BUCKET_ID)
            while (c.moveToNext()) {
                val id = c.getLong(idCol)
                val still = Photo(
                    id,
                    ContentUris.withAppendedId(collection, id),
                    if (orientationCol >= 0) c.getInt(orientationCol) else 0,
                    // Date taken if known, otherwise the date it was added
                    (if (takenCol >= 0) c.getLong(takenCol) else 0L).takeIf { it > 0 }
                        ?: ((if (addedCol >= 0) c.getLong(addedCol) else 0L) * 1000L),
                    if (widthCol >= 0) c.getInt(widthCol) else 0,
                    if (heightCol >= 0) c.getInt(heightCol) else 0
                )
                result.add(still)
                if (nameCol >= 0) {
                    val name = c.getString(nameCol)
                    val ext = name?.substringAfterLast('.', "")?.lowercase()
                    if (name != null && (ext == "heic" || ext == "heif" || ext == "jpg" || ext == "jpeg")) {
                        val bucket = if (bucketCol >= 0) c.getString(bucketCol) else ""
                        stillsByName[bucket + "|" + name.substringBeforeLast('.').lowercase()] = still
                    }
                }
            }
        }
    } catch (_: Exception) {
    }
    // Videos sit in the same grid, mixed in by date
    try {
        val vc = MediaStore.Video.Media.EXTERNAL_CONTENT_URI
        val vp = ArrayList<String>().apply {
            add(MediaStore.Video.Media._ID)
            add(MediaStore.Video.Media.DATE_TAKEN)
            add(MediaStore.Video.Media.DATE_ADDED)
            add(MediaStore.Video.Media.WIDTH)
            add(MediaStore.Video.Media.HEIGHT)
            add(MediaStore.MediaColumns.DISPLAY_NAME)
            add(MediaStore.Video.Media.BUCKET_ID)
            add(MediaStore.Video.Media.DURATION)
            if (Build.VERSION.SDK_INT >= 30) add(MediaStore.MediaColumns.ORIENTATION)
        }.toTypedArray()
        context.contentResolver.query(vc, vp, null, null, null)?.use { c ->
            val idCol = c.getColumnIndexOrThrow(MediaStore.Video.Media._ID)
            val takenCol = c.getColumnIndex(MediaStore.Video.Media.DATE_TAKEN)
            val addedCol = c.getColumnIndex(MediaStore.Video.Media.DATE_ADDED)
            val widthCol = c.getColumnIndex(MediaStore.Video.Media.WIDTH)
            val heightCol = c.getColumnIndex(MediaStore.Video.Media.HEIGHT)
            val orientationCol = c.getColumnIndex(MediaStore.MediaColumns.ORIENTATION)
            val nameCol = c.getColumnIndex(MediaStore.MediaColumns.DISPLAY_NAME)
            val bucketCol = c.getColumnIndex(MediaStore.Video.Media.BUCKET_ID)
            val durCol = c.getColumnIndex(MediaStore.Video.Media.DURATION)
            while (c.moveToNext()) {
                val id = c.getLong(idCol)
                val clip = Photo(
                    id,
                    ContentUris.withAppendedId(vc, id),
                    if (orientationCol >= 0) c.getInt(orientationCol) else 0,
                    (if (takenCol >= 0) c.getLong(takenCol) else 0L).takeIf { it > 0 }
                        ?: ((if (addedCol >= 0) c.getLong(addedCol) else 0L) * 1000L),
                    if (widthCol >= 0) c.getInt(widthCol) else 0,
                    if (heightCol >= 0) c.getInt(heightCol) else 0,
                    true
                )
                result.add(clip)
                if (nameCol >= 0) {
                    val name = c.getString(nameCol)
                    if (name != null && name.substringAfterLast('.', "").equals("mov", ignoreCase = true)) {
                        val bucket = if (bucketCol >= 0) c.getString(bucketCol) else ""
                        liveClips.add(Triple(bucket + "|" + name.substringBeforeLast('.').lowercase(), clip, if (durCol >= 0) c.getLong(durCol) else 0L))
                    }
                }
            }
        }
    } catch (_: Exception) {
    }
    // Pair each short .MOV with the picture of the same name beside it
    val pairs = HashMap<String, Photo>()
    val pairedClips = HashSet<Photo>()
    for ((key, clip, durMs) in liveClips) {
        val still = stillsByName[key] ?: continue
        if (durMs > 6000L) continue // a Live Photo clip is a few seconds long
        pairs[captionKey(still)] = clip
        pairedClips.add(clip)
    }
    LivePhotos.videoOf = pairs
    if (DockSettings.hideLiveVideo > 0.5f && pairedClips.isNotEmpty()) result.removeAll(pairedClips)
    // Oldest to newest by the date the photo was taken (MediaStore's own order mixes years)
    result.sortWith(compareBy<Photo>({ it.dateMillis }, { it.id }))
    return result
}

/**
 * Moves the pixels to graphics memory right here on the loading thread. A normal bitmap is only
 * uploaded to the GPU the first time it is drawn, which stalls a frame for every new photo that
 * scrolls in or appears while zooming. Falls back to the original if the copy is not possible.
 */
internal fun Bitmap.toGpuBitmap(): Bitmap {
    if (Build.VERSION.SDK_INT < 26 || config == Bitmap.Config.HARDWARE) return this
    return try {
        copy(Bitmap.Config.HARDWARE, false)?.also { recycle() } ?: this
    } catch (_: Throwable) {
        this
    }
}

/**
 * Decodes straight from the file, already shrunk by the decoder itself (fast, and it never
 * waits for the system to generate thumbnails). One per row is decoded at the screen's width;
 * smaller layouts at the size their cells need.
 */
internal fun loadThumbnail(context: Context, photo: Photo, edge: Int, hardware: Boolean = true): Bitmap? {
    if (edge >= fullWidthPx) return loadThumbnailUncached(context, photo, edge, hardware)
    // Small sizes are kept on disk: next time (and after a restart) they come back from a
    // tiny file in about a millisecond, with no decoding of the original at all
    val file = java.io.File(thumbDir(context), "${photo.id}_${edge}_s2")
    if (file.exists()) {
        android.graphics.BitmapFactory.decodeFile(file.path)?.let { return it }
    }
    val bmp = loadThumbnailUncached(context, photo, edge, false) ?: return null
    try {
        val tmp = java.io.File(file.path + ".tmp")
        // JPEG has no transparency (it would turn it black), so pictures with some keep PNG
        java.io.FileOutputStream(tmp).use {
            if (bmp.hasAlpha()) bmp.compress(Bitmap.CompressFormat.PNG, 100, it)
            else bmp.compress(Bitmap.CompressFormat.JPEG, 85, it)
        }
        if (!tmp.renameTo(file)) tmp.delete()
    } catch (_: Throwable) {
    }
    return bmp
}

private var thumbDirCache: java.io.File? = null

private fun thumbDir(context: Context): java.io.File =
    thumbDirCache ?: java.io.File(context.cacheDir, "thumbs2").also {
        it.mkdirs()
        thumbDirCache = it
    }

/** Keeps the disk cache under ~300 MB by removing the least recently written files. */
private fun trimThumbDir(context: Context) {
    try {
        val files = thumbDir(context).listFiles() ?: return
        var total = files.sumOf { it.length() }
        if (total < 400L * 1024 * 1024) return
        for (f in files.sortedBy { it.lastModified() }) {
            if (total < 300L * 1024 * 1024) break
            total -= f.length()
            f.delete()
        }
    } catch (_: Throwable) {
    }
}

private fun loadThumbnailUncached(context: Context, photo: Photo, edge: Int, hardware: Boolean): Bitmap? {
    // Small sizes: the system's ready-made thumbnails are the cheapest (cached, tiny files)
    if (edge < fullWidthPx) loadThumbnailBasic(context, photo, edge)?.let { return it }
    if (photo.isVideo) return loadThumbnailBasic(context, photo, edge)
    if (Build.VERSION.SDK_INT >= 28) {
        try {
            return ImageDecoder.decodeBitmap(
                ImageDecoder.createSource(context.contentResolver, photo.uri)
            ) { decoder, info, _ ->
                val w = info.size.width
                val h = info.size.height
                val scale = if (edge >= fullWidthPx) edge.toFloat() / w else edge.toFloat() / min(w, h)
                if (scale < 1f) {
                    decoder.setTargetSize(
                        (w * scale).roundToInt().coerceAtLeast(1),
                        (h * scale).roundToInt().coerceAtLeast(1)
                    )
                }
                decoder.allocator =
                    if (hardware) ImageDecoder.ALLOCATOR_HARDWARE else ImageDecoder.ALLOCATOR_SOFTWARE
            }
        } catch (_: Throwable) {
            // videos and odd formats: the system thumbnail below
        }
    }
    return if (edge < fullWidthPx) null else loadThumbnailBasic(context, photo, edge)
}

/** A video's first frame, scaled so its short side is [edge] (or its width, for full-width sizes). */
private fun videoFirstFrame(context: Context, photo: Photo, edge: Int): Bitmap? {
    val r = android.media.MediaMetadataRetriever()
    return try {
        r.setDataSource(context, photo.uri)
        val frame = r.getFrameAtTime(0, android.media.MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
            ?: r.getFrameAtTime(-1) ?: return null
        val w = frame.width
        val h = frame.height
        val scale = if (edge >= fullWidthPx) edge.toFloat() / w else edge.toFloat() / min(w, h)
        if (scale < 1f) {
            Bitmap.createScaledBitmap(
                frame, (w * scale).roundToInt().coerceAtLeast(1), (h * scale).roundToInt().coerceAtLeast(1), true
            ).also { if (it !== frame) frame.recycle() }
        } else frame
    } catch (_: Throwable) {
        null
    } finally {
        try { r.release() } catch (_: Throwable) {}
    }
}

private fun loadThumbnailBasic(context: Context, photo: Photo, edge: Int): Bitmap? =
    (if (photo.isVideo) videoFirstFrame(context, photo, edge) else null) ?: loadThumbnailSystem(context, photo, edge)

private fun loadThumbnailSystem(context: Context, photo: Photo, edge: Int): Bitmap? = try {
    if (Build.VERSION.SDK_INT >= 29) {
        // The system fits the picture INSIDE the size asked for (its long side gets the size), so
        // ask for more along the long side to give the short side the full [edge]
        val ar = photo.aspect.let { if (it >= 1f) it else 1f / it }.coerceIn(1f, 2.5f)
        val side = (edge * ar).roundToInt()
        context.contentResolver.loadThumbnail(photo.uri, Size(side, side), null)
    } else if (photo.isVideo) {
        @Suppress("DEPRECATION")
        MediaStore.Video.Thumbnails.getThumbnail(
            context.contentResolver, photo.id, MediaStore.Video.Thumbnails.MINI_KIND, null
        )
    } else {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(photo.uri)?.use {
            BitmapFactory.decodeStream(it, null, bounds)
        }
        var sample = 1
        while (bounds.outWidth / (sample * 2) >= edge &&
            bounds.outHeight / (sample * 2) >= edge
        ) sample *= 2
        val options = BitmapFactory.Options().apply { inSampleSize = sample }
        val bitmap = context.contentResolver.openInputStream(photo.uri)?.use {
            BitmapFactory.decodeStream(it, null, options)
        }
        if (bitmap != null && photo.orientation != 0) {
            val matrix = Matrix().apply { postRotate(photo.orientation.toFloat()) }
            Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        } else bitmap
    }
} catch (_: Exception) {
    null
}

@Composable
actual fun PhotoGrid(
    controller: PhotoGridController,
    modifier: Modifier,
    contentPadding: PaddingValues
) {
    val context = LocalContext.current
    val textColor = if (isSystemInDarkTheme()) Color.White else Color.Black

    // Back button / back gesture closes the viewer (and follows the finger on Android 14+)
    androidx.activity.compose.PredictiveBackHandler(enabled = controller.viewer != null) { progress ->
        try {
            progress.collect { e ->
                controller.viewerBackProgress(e.progress, e.swipeEdge == androidx.activity.BackEventCompat.EDGE_LEFT)
            }
            controller.viewerBackCommit()
        } catch (e: kotlin.coroutines.cancellation.CancellationException) {
            controller.viewerBackCancel()
        }
    }

    androidx.compose.runtime.SideEffect {
        controller.debugNote = { s ->
            if (DockSettings.debugCloseNote > 0.5f) android.widget.Toast.makeText(context, s, android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    var granted by remember { mutableStateOf(hasPhotoAccess(context)) }
    val locationLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    // Ask once for the place pictures were taken at (otherwise Android hides it from the information)
    LaunchedEffect(granted) {
        if (granted && Build.VERSION.SDK_INT >= 29 &&
            context.checkSelfPermission(Manifest.permission.ACCESS_MEDIA_LOCATION) != PackageManager.PERMISSION_GRANTED
        ) {
            val prefs = context.getSharedPreferences("gallery_state", Context.MODE_PRIVATE)
            if (!prefs.getBoolean("asked_media_location", false)) {
                prefs.edit().putBoolean("asked_media_location", true).apply()
                locationLauncher.launch(Manifest.permission.ACCESS_MEDIA_LOCATION)
            }
        }
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { granted = hasPhotoAccess(context) }

    // Ask once when the library is first shown
    LaunchedEffect(Unit) {
        if (!hasPhotoAccess(context)) {
            permissionLauncher.launch(readPermissions())
        } else if (Build.VERSION.SDK_INT >= 33 &&
            context.checkSelfPermission(Manifest.permission.READ_MEDIA_VIDEO) != PackageManager.PERMISSION_GRANTED
        ) {
            // Photos were allowed before videos were added: ask once more, for videos
            val prefs = context.getSharedPreferences("gallery_state", Context.MODE_PRIVATE)
            if (!prefs.getBoolean("asked_video", false)) {
                prefs.edit().putBoolean("asked_video", true).apply()
                permissionLauncher.launch(readPermissions())
            }
        }
    }

    @Suppress("UNCHECKED_CAST")
    var photos by remember { mutableStateOf((controller.photoCache as? List<Photo>) ?: emptyList()) }
    var loaded by remember { mutableStateOf(controller.photoCache != null) }
    val refreshTick = PhotoLibraryState.refreshTick
    LaunchedEffect(granted, refreshTick) {
        granted = hasPhotoAccess(context)
        photos = if (granted) withContext(Dispatchers.IO) { queryPhotos(context) } else emptyList()
        controller.totalCount = photos.size
        controller.videoCount = photos.count { it.isVideo }
        controller.photoCache = photos
        SearchIndex.start(context, photos)
        loaded = true
    }

    if (!granted) {
        Box(modifier.padding(contentPadding), contentAlignment = Alignment.Center) {
            Column(
                Modifier.padding(horizontal = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                BasicText(
                    AppStrings.pick("Cần quyền truy cập ảnh để hiển thị và quản lý thư viện.", "Photo access is needed to show and manage your library."),
                    style = TextStyle(textColor, 16.sp, textAlign = TextAlign.Center, fontFamily = AppFonts.regular)
                )
                BasicText(
                    AppStrings.pick("Cấp quyền", "Grant access"),
                    Modifier.clickable { permissionLauncher.launch(readPermissions()) },
                    style = TextStyle(Color(0xFF0088FF), 17.sp, fontFamily = AppFonts.regular)
                )
                BasicText(
                    AppStrings.pick("Mở cài đặt ứng dụng", "Open app settings"),
                    Modifier.clickable {
                        context.startActivity(
                            Intent(
                                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                Uri.fromParts("package", context.packageName, null)
                            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        )
                    },
                    style = TextStyle(Color(0xFF0088FF), 15.sp, fontFamily = AppFonts.regular)
                )
            }
        }
        return
    }

    if (loaded && photos.isEmpty()) {
        Box(modifier.padding(contentPadding), contentAlignment = Alignment.Center) {
            BasicText(
                AppStrings.pick("Chưa có ảnh nào.", "No photos yet."),
                style = TextStyle(textColor, 16.sp, fontFamily = AppFonts.regular)
            )
        }
        return
    }

    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    // One scroll state per zoom level (held by the controller, so they survive tab switches)
    val gridStates = controller.gridStates
    fullWidthPx = LocalContext.current.resources.displayMetrics.widthPixels.coerceIn(720, 1440)

    // Pinch state: the level being faded in, how far along the fade is, and whether it is positioned
    var pinchTarget by remember { mutableStateOf<Int?>(null) }
    var pinchSynced by remember { mutableStateOf(false) }
    var pinchProgress by remember { mutableFloatStateOf(0f) }
    var pinchGeo by remember { mutableStateOf<PinchGeo?>(null) }
    // Rubber-band zoom past the first/last level (1 = none), springs back when the fingers lift
    var overScale by remember { mutableFloatStateOf(1f) }
    // Pulling a list that already fits on screen: the normal scrolling never starts, so the
    // pull is followed here (same rubber band), and settles back when the finger lifts
    var fitOffset by remember { mutableFloatStateOf(0f) }
    val fitJob = remember { arrayOfNulls<Job>(1) }
    // Press-and-hold preview (5, 3, 1 per row): the held photo shakes, slides clear of the header /
    // dock if needed and grows. holdT runs 0..1 while growing, back to 0 on release.
    var holdIdx by remember { mutableIntStateOf(-1) }
    var holdLevel by remember { mutableIntStateOf(0) }
    var holdT by remember { mutableFloatStateOf(0f) }
    var holdReleasing by remember { mutableStateOf(false) }
    val holdCell = remember { FloatArray(4) }
    val holdJob = remember { arrayOfNulls<Job>(1) }
    val realPinch = remember { booleanArrayOf(false) } // two fingers are on the screen pinching
    // The list must not move under the hands while two fingers are down
    var pinchFrozen by remember { mutableStateOf(false) }
    val bounceJob = remember { arrayOfNulls<Job>(1) }
    val pivot = remember { floatArrayOf(0f, 0f) } // middle between the fingers, at pinch start
    val startLevel = remember { intArrayOf(0) }
    val startOffset = remember { floatArrayOf(0f) } // zoom stage carried over from an unfinished pinch
    val jobs = remember { arrayOfNulls<Job>(2) } // 0 = release animation, 1 = positioning

    // Open at the newest photo (last item = bottom of the list)
    LaunchedEffect(photos.size) {
        if (!controller.didInitialScroll && photos.isNotEmpty()) {
            gridStates[controller.levelIndex].scrollToItem(photos.lastIndex)
            controller.didInitialScroll = true
        }
    }

    // Scroll requests from the rest of the UI (linear 0.5 s)
    var handledNewest by remember { mutableIntStateOf(controller.newestRequest) }
    LaunchedEffect(controller.newestRequest) {
        if (controller.newestRequest != handledNewest) {
            handledNewest = controller.newestRequest
            val columns = COLUMN_LEVELS[controller.levelIndex]
            scrollLinear(
                gridStates[controller.levelIndex], columns, photos.size,
                with(density) { spacingFor(columns).toPx() }, toBottom = true
            )
        }
    }
    var handledOldest by remember { mutableIntStateOf(controller.oldestRequest) }
    LaunchedEffect(controller.oldestRequest) {
        if (controller.oldestRequest != handledOldest) {
            handledOldest = controller.oldestRequest
            val columns = COLUMN_LEVELS[controller.levelIndex]
            scrollLinear(
                gridStates[controller.levelIndex], columns, photos.size,
                with(density) { spacingFor(columns).toPx() }, toBottom = false
            )
        }
    }

    // Keep the title's subtitle and "at the top" flag up to date
    val vietnamese = AppStrings.vietnamese
    LaunchedEffect(controller.levelIndex, photos, vietnamese) {
        val state = gridStates[controller.levelIndex]
        snapshotFlow {
            val info = state.layoutInfo
            val top = info.beforeContentPadding
            val bottom = info.viewportSize.height - info.afterContentPadding
            var lo = Int.MAX_VALUE
            var hi = -1
            for (item in info.visibleItemsInfo) {
                if (item.offset.y + item.size.height > top && item.offset.y < bottom) {
                    lo = min(lo, item.index)
                    hi = max(hi, item.index)
                }
            }
            GridTrack(lo, hi, !state.canScrollForward, !state.canScrollBackward)
        }.distinctUntilChanged().collect { t ->
            controller.atTop = t.atTop
            val columns = COLUMN_LEVELS[controller.levelIndex]
            // 10 per row: month pill. 20 per row: nothing at all.
            controller.monthLabel = ""
            controller.yearLabel = ""
            if (columns == 10 && photos.isNotEmpty() && t.hi >= t.lo && t.lo < photos.size) {
                val c = Calendar.getInstance().apply { timeInMillis = photos[t.lo].dateMillis }
                val m = c.get(Calendar.MONTH)
                controller.monthLabel = if (vietnamese) "Tháng ${m + 1}" else EN_MONTHS[m]
                controller.yearLabel = c.get(Calendar.YEAR).toString()
            }
            controller.subtitle = when {
                photos.isEmpty() || columns >= 10 -> ""
                t.atNewest -> {
                    val n = photos.size
                    if (vietnamese) "$n mục" else if (n == 1) "1 item" else "$n items"
                }

                t.hi >= t.lo && t.hi < photos.size -> {
                    var oldest = Long.MAX_VALUE
                    var newest = Long.MIN_VALUE
                    for (i in t.lo..t.hi) {
                        val d = photos[i].dateMillis
                        if (d < oldest) oldest = d
                        if (d > newest) newest = d
                    }
                    dateRangeText(oldest, newest, vietnamese)
                }

                else -> ""
            }
        }
    }

    // The photo the hands grabbed when the pinch began: every level's held photo is worked out
    // from it (never hop by hop), so crossing several levels cannot drift to another row
    val anchorIdx = remember { intArrayOf(-1) }

    // Put the grid of level `to` so the photo under the pinch point keeps its row position, and
    // (when asked) report where that photo is in both grids so the zoom can glide between them.
    suspend fun syncTarget(from: Int, to: Int, wantGeo: Boolean, onGeo: (PinchGeo) -> Unit = {}): PinchGeo? {
        val source = gridStates[from]
        val destination = gridStates[to]
        val items = source.layoutInfo.visibleItemsInfo
        if (items.isEmpty()) return null
        val px = pivot[0]
        val py = pivot[1]
        // The photo under the fingers right now (in the grid being left)...
        val width = source.layoutInfo.viewportSize.width
        // Photo held at a level: the grabbed photo if it lies under the fingers' column there,
        // otherwise its neighbour in that column (same row)
        fun heldAt(level: Int): Int {
            val a = anchorIdx[0]
            val c = COLUMN_LEVELS[level]
            val g = with(density) { spacingFor(c).toPx() }
            val w = (width - g * (c - 1)) / c
            val left = (a % c) * (w + g)
            if (px >= left && px <= left + w) return a
            val col = floor(px / (w + g)).toInt().coerceIn(0, c - 1)
            return ((a / c) * c + col).coerceIn(0, photos.lastIndex)
        }
        val wantedHit = if (anchorIdx[0] >= 0) heldAt(from) else -1
        val hit = (if (wantedHit >= 0) items.firstOrNull { it.index == wantedHit } else null)
            ?: items.firstOrNull {
                px >= it.offset.x && px < it.offset.x + it.size.width &&
                    py >= it.offset.y && py < it.offset.y + it.size.height
            } ?: items.minByOrNull {
                abs(it.offset.x + it.size.width / 2f - px) + abs(it.offset.y + it.size.height / 2f - py)
            } ?: return null
        if (anchorIdx[0] < 0) anchorIdx[0] = hit.index
        val u = ((px - hit.offset.x) / hit.size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
        val v = ((py - hit.offset.y) / hit.size.height.coerceAtLeast(1)).coerceIn(0f, 1f)
        val padTop = source.layoutInfo.beforeContentPadding
        // ...and in the grid being entered, THE SAME photo, lined up at the same screen height,
        // so it is always the photo you are holding that grows or shrinks (a square cell grows
        // into the photo's real shape on the way to one per row).
        val cols = COLUMN_LEVELS[to]
        val gap = with(density) { spacingFor(cols).toPx() }
        val cellW = (source.layoutInfo.viewportSize.width - gap * (cols - 1)) / cols
        val target = heldAt(to)
        val tCol = target % cols
        val tLeft = tCol * (cellW + gap)
        val ut = ((px - tLeft) / cellW.coerceAtLeast(1f)).coerceIn(0f, 1f)
        val cellH = if (to == 0) cellW / photos[target].aspect else cellW
        val wantTop = py - v * cellH
        val hw = hit.size.width.toFloat(); val hh = hit.size.height.toFloat()
        if (hw <= 0f || hh <= 0f || cellW <= 0f || cellH <= 0f) {
            destination.scrollToItem(target, (padTop - wantTop).roundToInt())
            return null
        }
        fun geoAt(tx: Float, ty: Float, tw: Float, th: Float, ok: Boolean = false) = PinchGeo(
            target, from, to,
            hit.offset.x.toFloat(), hit.offset.y.toFloat(), hw, hh,
            tx, ty, tw, th, u, v, ut, target == hit.index, ok
        )
        // The geometry is known from the layout maths, so the zoom starts this very frame
        val offset = (padTop - wantTop).roundToInt()
        if (!wantGeo) {
            destination.scrollToItem(target, offset)
            return null
        }
        val first = geoAt(tLeft, wantTop, cellW, cellH)
        destination.requestScroll(target, offset)
        onGeo(first)

        // Once the target grid has laid out, take where its photo really is (rows at the very
        // ends clamp, so it may differ from the ideal)
        var lastOff: IntOffset? = null
        repeat(14) { n ->
            withFrameNanos { }
            val d = destination.layoutInfo.visibleItemsInfo.firstOrNull { it.index == target }
            if (n >= 1 && d != null && d.size.width > 0 && d.size.height > 0 &&
                (lastOff == d.offset || n >= 3)
            ) {
                val raw = destination.list.layoutInfo.visibleItemsInfo.firstOrNull { it.index == target / cols }
                pinchDebug = "from=$from to=$to px=${px.roundToInt()} py=${py.roundToInt()} pad=$padTop\n" +
                    "hit=${hit.index} held=$target v=${"%.2f".format(v)} cellH=${cellH.roundToInt()}\n" +
                    "wantTop=${wantTop.roundToInt()} measured=${d.offset.y} rawOff=${raw?.offset} " +
                    "fv=${destination.list.firstVisibleItemIndex}/${destination.list.firstVisibleItemScrollOffset} n=$n"
                return geoAt(
                    d.offset.x.toFloat(), d.offset.y.toFloat(),
                    d.size.width.toFloat(), d.size.height.toFloat(), true
                )
            }
            lastOff = d?.offset
        }
        return geoAt(tLeft, wantTop, cellW, cellH, true)
    }

    val pendingBase = remember { intArrayOf(-1) }
    val peak = remember { floatArrayOf(0f) } // furthest the zoom got during this pinch
    val pStart = remember { floatArrayOf(0f) } // zoom progress when this pinch began (non-zero when it carried on from a previous one)

    fun onPinchStart(center: Offset) {
        pinchActive.value = true
        pinchFrozen = true
        jobs[0]?.cancel()
        startLevel[0] = controller.levelIndex
        pendingBase[0] = -1
        bounceJob[0]?.cancel()
        val t = pinchTarget
        if (t != null && pinchSynced) {
            // The previous pinch is still settling: carry on from exactly where the grids are
            // now (same spot under the hand, same stage of the zoom), no restart
            startOffset[0] = (t - controller.levelIndex) * pinchProgress
            pStart[0] = pinchProgress
        } else {
            jobs[1]?.cancel()
            startOffset[0] = 0f
            pStart[0] = 0f
            anchorIdx[0] = -1
            peak[0] = 0f
            pivot[0] = center.x
            pivot[1] = center.y
            pinchTarget = null
            pinchGeo = null
            pinchSynced = false
            pinchProgress = 0f
        }
    }

    fun onPinchScale(ratio: Float) {
        // How many zoom steps the fingers have travelled (+ = fingers apart = bigger photos).
        // Several levels can be crossed in one pinch; the fractional part is the fade to the next.
        val sensitivity = DockSettings.pinchSensitivityPercent / 100f
        val z = ln(ratio) / ln(1.35f) * sensitivity - startOffset[0]
        // Pushing past the biggest/smallest layout: the grid stretches with growing resistance
        val pos = startLevel[0] - z
        val last = COLUMN_LEVELS.lastIndex
        val over = when {
            pos < 0f -> -pos
            pos > last -> pos - last
            else -> 0f
        }
        val soft = 1f - exp(-1.6f * over)
        overScale = when {
            over <= 0f -> 1f
            pos < 0f -> 1f + 0.12f * soft
            else -> 1f - 0.10f * soft
        }
        // Position measured from the grid that is on screen now (not from where the pinch began),
        // so wobbling across a level boundary just reverses the zoom smoothly instead of jumping
        val main = controller.levelIndex
        val dRaw = pos.coerceIn(0f, last.toFloat()) - main
        val steps = if (dRaw >= 0f) floor(dRaw).toInt() else ceil(dRaw).toInt()
        val frac = abs(dRaw - steps)
        val base = (main + steps).coerceIn(0, COLUMN_LEVELS.lastIndex)

        if (base != main) {
            if (pinchTarget == base && pinchSynced) {
                // The grid that was fading in is already in place: just make it the main one
                jobs[1]?.cancel()
                controller.levelIndex = base
                pinchTarget = null
                pinchGeo = null
                pinchSynced = false
                pinchProgress = 0f
                pendingBase[0] = -1
                onPinchScale(ratio)
                return
            }
            // Several levels in one go: move to that level's grid, keeping the position
            if (pendingBase[0] != base) {
                pendingBase[0] = base
                jobs[1]?.cancel()
                jobs[1] = scope.launch {
                    syncTarget(controller.levelIndex, base, false)
                    controller.levelIndex = base
                    pendingBase[0] = -1
                    pinchTarget = null
                    pinchGeo = null
                    pinchSynced = false
                    pinchProgress = 0f
                }
            }
            return
        }

        val direction = if (dRaw < 0f) -1 else 1
        // Lifting two fingers always nudges the distance between them, which used to bring a
        // light pinch back to zero right before release: once a target is chosen it is kept
        val wanted = (main + direction).takeIf { it in COLUMN_LEVELS.indices }
        val target = if (frac > 0.003f) wanted else pinchTarget
        if (target != pinchTarget) {
            peak[0] = 0f
            pinchTarget = target
            pinchGeo = null
            pinchSynced = false
            jobs[1]?.cancel()
            if (target != null) {
                jobs[1] = scope.launch(start = CoroutineStart.UNDISPATCHED) {
                    val geo = syncTarget(main, target, true) { g ->
                        if (pinchTarget == target) {
                            pinchGeo = g
                            pinchSynced = true
                        }
                    }
                    if (pinchTarget == target && geo != null) pinchGeo = geo
                }
            }
        }
        // The fade follows the fingers and never completes until they are lifted
        pinchProgress = if (target == null) 0f else frac.coerceIn(0f, 0.999f)
        if (target != null && pinchProgress > peak[0]) peak[0] = pinchProgress
    }

    fun onPinchEnd() {
        val target = pinchTarget
        releaseDebug = "END tgt=$target sync=$pinchSynced p=${pinchProgress} peak=${peak[0]} main=${controller.levelIndex} geo=${pinchGeo?.measured}"
        if (overScale != 1f) {
            bounceJob[0]?.cancel()
            bounceJob[0] = scope.launch {
                animate(overScale, 1f, animationSpec = spring(dampingRatio = 1f, stiffness = 320f)) { v, _ ->
                    overScale = v
                }
            }
        }
        jobs[0] = scope.launch {
            if (target != null && pinchTarget == target) {
                // A very quick, light pinch: the next grid may still be getting into place
                var waited = 0
                while (waited < 40 && pinchTarget == target &&
                    !(pinchSynced && pinchGeo.let { it != null && (it.measured || it.toLevel < it.fromLevel) })
                ) {
                    withFrameNanos { }
                    waited++
                }
            }
            if (target != null && pinchSynced) {
                // Letting go part-way still goes where the fingers were heading (like Oppo)
                // A new pinch that carried on from a settling one and pulled the other way means
                // "go back"; otherwise any pinch, however light, changes the view
                val back = pStart[0] > 0f && controller.levelIndex == startLevel[0] && pinchProgress < pStart[0] - 0.003f
                val commit = !back && (peak[0] > 0.02f || pinchProgress > 0.02f)
                val to = if (commit) 1f else 0f
                val ms = DockSettings.pinchDurationMs.toInt().coerceAtLeast(120) // always the configured time
                val ease = CubicBezierEasing(
                    DockSettings.pinchCurveX1 / 100f, DockSettings.pinchCurveY1 / 100f,
                    DockSettings.pinchCurveX2 / 100f, DockSettings.pinchCurveY2 / 100f
                )
                animate(pinchProgress, to, animationSpec = tween(ms, easing = ease)) { v, _ ->
                    pinchProgress = v
                }
                if (commit) controller.levelIndex = target
                releaseDebug += " | commit=$commit lvl=${controller.levelIndex}"
            }
            if (!(target != null && pinchSynced)) releaseDebug += " | NOT-COMMITTED (tgt=$target sync=$pinchSynced now=${pinchTarget})"
            pinchTarget = null
            pinchGeo = null
            pinchSynced = false
            pinchProgress = 0f
            pinchActive.value = false
            pinchFrozen = false
        }
    }

    val touch = remember { HoldTouch() }
    val settleJob = remember { arrayOfNulls<Job>(1) }
    val hostView = androidx.compose.ui.platform.LocalView.current

    fun openViewerAt(idx: Int, rect: FloatArray, corner: Float, lvl: Int, dim: Float) {
        if (photos.getOrNull(idx) == null) return
        controller.viewerIndex = idx
        controller.viewer = ViewerRequest(
            index = idx,
            count = photos.size,
            cell = rect,
            cornerDp = corner,
            startDim = dim,
            item = { i ->
                val ph = photos[i.coerceIn(0, photos.size - 1)]
                ViewerItem(ph.aspect, viewerDate(ph.dateMillis), viewerTime(ph.dateMillis), ph.isVideo, MotionPhotos.isMotion(context, ph), MotionPhotos.isLive(ph))
            },
            image = { i ->
                photos.getOrNull(i)?.let { cachedThumb(it.id, 0) ?: cachedThumb(it.id, lvl) ?: cachedThumb(it.id, 3) ?: cachedThumb(it.id, 2) ?: cachedThumb(it.id, 1) }
            },
            thumb = { i ->
                thumbVersion.intValue
                photos.getOrNull(i)?.let { cachedThumb(it.id, 3) ?: cachedThumb(it.id, 2) ?: cachedThumb(it.id, 1) ?: cachedThumb(it.id, 0) }
            },
            ensureThumb = { i ->
                val ph = photos.getOrNull(i)
                if (ph != null && cachedThumb(ph.id, 3) == null) {
                    val bmp = withContext(decodeDispatcher) {
                        decodeGate.withPermit {
                            loadThumbnail(context, ph, thumbEdge(3))?.toGpuBitmap()?.asImageBitmap()
                        }
                    }
                    if (bmp != null) {
                        thumbCache.put(cacheKey(ph.id, 3), bmp)
                        thumbVersion.intValue++
                    }
                }
            },
            full = { i -> photos.getOrNull(i)?.let { ph -> withContext(fullDispatcher) { ensureActive(); loadFullImage(context, ph) } } },
            place = { i -> photos.getOrNull(i)?.let { ph -> if (ph.isVideo) null else withContext(Dispatchers.IO) { photoPlace(context, ph) } } },
            cellOf = { i ->
                gridStates[controller.levelIndex].layoutInfo.visibleItemsInfo.firstOrNull { it.index == i }?.let {
                    floatArrayOf(it.offset.x.toFloat(), it.offset.y.toFloat(), it.size.width.toFloat(), it.size.height.toFloat())
                }
            },
            video = { i -> photos.getOrNull(i)?.let { ph -> if (ph.isVideo) AndroidViewerVideo(context, ph.uri) else null } },
            motion = { i ->
                photos.getOrNull(i)?.let { ph -> withContext(Dispatchers.IO) { MotionPhotos.open(context, ph) } }
            },
            haptic = { s -> hapticTick(context, s) },
            shareTarget = { i -> photos.getOrNull(i) },
            details = { i -> photos.getOrNull(i)?.let { ph -> withContext(Dispatchers.IO) { viewerDetails(context, ph) } } },
            caption = { i -> photos.getOrNull(i)?.let { captionPrefs(context).getString(captionKey(it), "") } ?: "" },
            mapImage = { la, lo, w, h -> withContext(Dispatchers.IO) { fetchMapImage(context, la, lo, w, h) } },
            preview = { i -> photos.getOrNull(i)?.let { ph -> withContext(previewDispatcher) { ensureActive(); loadFullImage(context, ph, DockSettings.viewerPreviewPx.toInt()) } } },
            ocr = { i, pos -> photos.getOrNull(i)?.let { ph -> runOcr(context, ph, pos) } },
            copyText = { s ->
                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                cm.setPrimaryClip(android.content.ClipData.newPlainText("text", s))
            },
            megapixels = { i -> photos.getOrNull(i)?.let { it.width.toLong() * it.height / 1_000_000f } ?: 0f },
            keywords = { i -> photos.getOrNull(i)?.let { ph -> captionPrefs(context).getString("kw_" + captionKey(ph), "")?.split('\u0001')?.filter { it.isNotEmpty() } } ?: emptyList() },
            saveKeywords = { i, list ->
                photos.getOrNull(i)?.let { ph ->
                    val e = captionPrefs(context).edit()
                    if (list.isEmpty()) e.remove("kw_" + captionKey(ph)) else e.putString("kw_" + captionKey(ph), list.joinToString("\u0001"))
                    e.apply()
                }
            },
            saveCaption = { i, text ->
                photos.getOrNull(i)?.let { ph ->
                    val e = captionPrefs(context).edit()
                    if (text.isBlank()) e.remove(captionKey(ph)) else e.putString(captionKey(ph), text)
                    e.apply()
                }
            },
            menuAction = { i, a -> photos.getOrNull(i)?.let { viewerMenuAction(context, it, a) } }
        )
    }

    fun startHold(cell: CellInfo, level: Int) {
        touch.offX = 0f; touch.offY = 0f; touch.hover = -1
        touch.dndPhase = 0; touch.dndFade = 1f; touch.returnP = 0f
        settleJob[0]?.cancel()
        holdJob[0]?.cancel()
        holdCell[0] = cell.offset.x.toFloat(); holdCell[1] = cell.offset.y.toFloat()
        holdCell[2] = cell.size.width.toFloat(); holdCell[3] = cell.size.height.toFloat()
        holdLevel = level
        holdIdx = cell.index
        touch.video?.release(); touch.video = null; touch.full = null
        touch.extras.clear(); touch.shadowCount = 1; touch.shadow = null
        photos.getOrNull(cell.index)?.let { ph ->
            if (ph.isVideo) {
                touch.video = AndroidViewerVideo(context, ph.uri).also { it.play() }
            } else {
                val idxAtStart = cell.index
                scope.launch {
                    val f = withContext(Dispatchers.IO) { loadFullImage(context, ph) }
                    if (holdIdx == idxAtStart) touch.full = f
                }
            }
        }
        holdReleasing = false
        holdT = 0f
        hapticTick(context, DockSettings.holdShakePercent * 0.6f)
        holdJob[0] = scope.launch {
            animate(0f, 1f, animationSpec = tween(DockSettings.holdOpenMs.toInt().coerceAtLeast(60), easing = holdEase())) { v, _ -> holdT = v }
        }
    }

    fun endHold() {
        holdJob[0]?.cancel()
        holdReleasing = true
        holdJob[0] = scope.launch {
            animate(holdT, 0f, animationSpec = tween(AnimCurves.holdClose.durationMs, easing = AnimCurves.holdClose.easing())) { v, _ -> holdT = v }
            holdIdx = -1
            holdT = 0f
            holdReleasing = false
            touch.video?.release(); touch.video = null; touch.full = null
        }
    }

    fun closeHoldNow() {
        holdJob[0]?.cancel()
        touch.video?.release(); touch.video = null; touch.full = null
        touch.extras.clear(); touch.shadowCount = 1; touch.shadow = null
        holdIdx = -1
        holdT = 0f
        holdReleasing = false
        touch.offX = 0f; touch.offY = 0f; touch.hover = -1
        touch.dndPhase = 0; touch.dndFade = 1f; touch.returnP = 0f
    }

    touch.onSelect = { a ->
        val ph = photos.getOrNull(holdIdx)
        if (ph != null) {
            if (a == HOLD_DUPLICATE) {
                scope.launch {
                    val ok = withContext(Dispatchers.IO) { duplicateMedia(context, ph) }
                    if (ok) PhotoLibraryState.refreshTick++
                    android.widget.Toast.makeText(
                        context,
                        if (ok) AppStrings.pick("Đã nhân bản", "Duplicated") else AppStrings.pick("Không nhân bản được", "Could not duplicate"),
                        android.widget.Toast.LENGTH_SHORT
                    ).show()
                }
            } else if (a == HOLD_SHARE) {
                val hi = holdIdx
                ShareSheetState.show(photos.size, hi, { k ->
                    photos.getOrNull(k)?.let { pk -> ShareItem(cachedThumb(pk.id, 0) ?: cachedThumb(pk.id, 2), pk.isVideo, pk.aspect) }
                }, null, { k -> photos.getOrNull(k) })
                scope.launch {
                    val d = withContext(Dispatchers.IO) { viewerDetails(context, ph) }
                    if (ShareSheetState.open) {
                        ShareSheetState.hasLocation = d.lat != null && d.lon != null
                        ShareSheetState.duration = if (ph.isVideo) d.stats.getOrNull(1)?.text?.let { shortClock(it) } else null
                    }
                }
            } else holdAction(context, ph, a)
        }
        endHold()
    }
    touch.onDismiss = { endHold() }
    touch.onOpen = {
        val idx = holdIdx
        val r = floatArrayOf(touch.photo[0] + touch.offX, touch.photo[1] + touch.offY, touch.photo[2], touch.photo[3])
        openViewerAt(idx, r, DockSettings.holdRadiusDp, holdLevel, (DockSettings.holdDimPercent / 100f) * holdT)
        closeHoldNow()
    }
    touch.onSettle = {
        settleJob[0]?.cancel()
        val ox = touch.offX
        val oy = touch.offY
        settleJob[0] = scope.launch {
            animate(1f, 0f, animationSpec = spring(dampingRatio = 0.65f, stiffness = 260f)) { v, _ ->
                touch.offX = ox * v
                touch.offY = oy * v
            }
        }
    }
    fun beginReturn() {
        if (touch.dndPhase != 1) return
        touch.dndPhase = 2
        touch.returnP = 0f
        holdJob[0]?.cancel()
        holdJob[0] = scope.launch {
            val ease = CubicBezierEasing(
                DockSettings.holdRetX1 / 100f, DockSettings.holdRetY1 / 100f,
                DockSettings.holdRetX2 / 100f, DockSettings.holdRetY2 / 100f
            )
            animate(0f, 1f, animationSpec = tween(DockSettings.holdReturnMs.toInt().coerceAtLeast(60), easing = ease)) { v, _ ->
                touch.returnP = v
            }
            closeHoldNow()
        }
    }

    touch.onDrag = {
        val ph = photos.getOrNull(holdIdx)
        var started = false
        if (ph != null) {
            touch.ghostX = touch.lastPos.x
            touch.ghostY = touch.lastPos.y
            touch.dndPhase = 1
            touch.video?.release(); touch.video = null
            touch.extras.clear(); touch.shadowCount = 1; touch.shadowView = hostView
            val sz = startPhotoDrag(hostView, ph, touch.full ?: cachedAtLeast(ph.id, holdLevel) ?: cachedThumb(ph.id, holdLevel), touch.photo[2], touch.photo[3], { touch.shadowCount }, { touch.shadow = it })
            if (sz != null) {
                started = true
                touch.ghostW = sz[0]
                touch.ghostH = sz[1]
            } else touch.dndPhase = 0
        }
        if (started) {
            hapticTick(context, DockSettings.viewerHapticDndPercent)
            touch.offX = 0f; touch.offY = 0f
            scope.launch { animate(1f, 0f, animationSpec = tween(AnimCurves.holdFade.durationMs, easing = AnimCurves.holdFade.easing())) { v, _ -> touch.dndFade = v } }
        } else {
            endHold()
            touch.onSettle()
        }
    }

    DisposableEffect(hostView) {
        val deco = (hostView.context as? android.app.Activity)?.window?.decorView ?: hostView.rootView
        deco.setOnDragListener { _, ev ->
            when (ev.action) {
                android.view.DragEvent.ACTION_DRAG_STARTED -> touch.dndPhase == 1
                android.view.DragEvent.ACTION_DRAG_ENTERED, android.view.DragEvent.ACTION_DRAG_LOCATION -> {
                    if (touch.dndPhase == 1) { touch.ghostX = ev.x; touch.ghostY = ev.y }
                    touch.dndPhase == 1
                }
                android.view.DragEvent.ACTION_DROP -> touch.dndPhase == 1
                android.view.DragEvent.ACTION_DRAG_ENDED -> {
                    if (touch.dndPhase == 1) beginReturn()
                    true
                }
                else -> false
            }
        }
        onDispose { deco.setOnDragListener(null) }
    }

    // Tap on 20 / 10 per row: zoom one level in around the finger, like a small pinch that is let go
    // A tap while the previous one is still animating carries the zoom on to the next level
    // (never past 5 per row).
    fun tapZoom(pos: Offset) {
        if (realPinch[0]) return
        val main = controller.levelIndex
        val tgt = pinchTarget
        val p = pinchProgress
        val zNeeded: Float
        if (tgt == null || !pinchSynced) {
            if (main <= 2) return
            zNeeded = 0.08f
        } else if (tgt < main) {
            if (tgt <= 2) return // already heading to 5 per row
            zNeeded = 1.08f - p
        } else {
            zNeeded = p + 0.08f // it was zooming out: turn round and zoom in
        }
        onPinchStart(pos)
        val sens = (DockSettings.pinchSensitivityPercent / 100f).coerceAtLeast(0.05f)
        onPinchScale(1.35f.pow(zNeeded / sens))
        onPinchEnd()
    }

    // Scrollbar on the right (press and hold the thumb, then drag)
    val scroller = remember { FastScroller() }
    scroller.state = gridStates[controller.levelIndex]
    scroller.columns = COLUMN_LEVELS[controller.levelIndex]
    scroller.count = photos.size
    scroller.spacingPx = with(density) { spacingFor(scroller.columns).toPx() }
    scroller.topPx = with(density) { contentPadding.calculateTopPadding().toPx() }
    scroller.bottomPx = with(density) { contentPadding.calculateBottomPadding().toPx() }
    scroller.minThumbPx = with(density) { 44.dp.toPx() }
    scroller.edgePx = with(density) { 40.dp.toPx() }
    val context2 = LocalContext.current
    gridBackdrop = if (isSystemInDarkTheme()) Color.Black else Color.White

    Box(
        modifier
            .onSizeChanged { scroller.heightPx = it.height.toFloat() }
            .pointerInput(Unit) {
                // Tap (10 / 20 per row) and press-and-hold (5 / 3 / 1 per row). Watches in the Initial
                // pass: it only consumes once a hold has begun, so scrolling and pinching are untouched.
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    val lvl = controller.levelIndex
                    val startPos = down.position
                    if (realPinch[0] || holdIdx >= 0 ||
                        startPos.x > size.width - scroller.edgePx
                    ) return@awaitEachGesture
                    val slop = viewConfiguration.touchSlop
                    val result = withTimeoutOrNull(DockSettings.holdMs.toLong()) {
                        var out = 0 // 1 = finger lifted (a tap), 2 = moved or a second finger came
                        while (out == 0) {
                            val ev = awaitPointerEvent(PointerEventPass.Initial)
                            val pr = ev.changes.filter { it.pressed }
                            out = when {
                                pr.size >= 2 -> 2
                                pr.isEmpty() -> 1
                                (pr[0].position - startPos).getDistance() > slop -> 2
                                else -> 0
                            }
                        }
                        out
                    }
                    if (result == 1) {
                        if (lvl >= 3) tapZoom(startPos)
                        else if (pinchTarget == null && !pinchFrozen && controller.viewer == null) {
                            val cell = gridStates[lvl].layoutInfo.visibleItemsInfo.firstOrNull {
                                startPos.x >= it.offset.x && startPos.x < it.offset.x + it.size.width &&
                                    startPos.y >= it.offset.y && startPos.y < it.offset.y + it.size.height
                            }
                            if (cell != null && cell.index in photos.indices) {
                                openViewerAt(
                                    cell.index,
                                    floatArrayOf(
                                        cell.offset.x.toFloat(), cell.offset.y.toFloat(),
                                        cell.size.width.toFloat(), cell.size.height.toFloat()
                                    ),
                                    if (lvl == 0) 0f else 3f, lvl, 0f
                                )
                            }
                        }
                    } else if (result == null && lvl <= 2 && pinchTarget == null && !pinchFrozen) {
                        val cell = gridStates[lvl].layoutInfo.visibleItemsInfo.firstOrNull {
                            startPos.x >= it.offset.x && startPos.x < it.offset.x + it.size.width &&
                                startPos.y >= it.offset.y && startPos.y < it.offset.y + it.size.height
                        }
                        if (cell != null && cell.index in photos.indices) {
                            startHold(cell, lvl)
                            touch.begin(startPos, true, down.uptimeMillis)
                            var lastPos = startPos
                            do {
                                val ev = awaitPointerEvent(PointerEventPass.Initial)
                                if (ev.changes.count { it.pressed } >= 2) break
                                ev.changes.forEach { it.consume() }
                                val c = ev.changes.firstOrNull()
                                if (c != null && c.pressed) {
                                    lastPos = c.position
                                    touch.move(c.position, c.uptimeMillis, slop)
                                }
                            } while (ev.changes.any { it.pressed })
                            touch.up(lastPos)
                            // The preview stays open after the finger lifts; a tap on the dim area closes it
                        }
                    }
                }
            }
            .pointerInput(Unit) {
                // Rubber band for lists that already fit the screen. Watches in the Initial pass and
                // never consumes, so the list's own scrolling cannot starve it of events.
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    fitJob[0]?.cancel()
                    var moved = 0f
                    var active = false
                    val slop = viewConfiguration.touchSlop
                    do {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        val pressed = event.changes.filter { it.pressed }
                        val st = gridStates[controller.levelIndex]
                        val fits = !st.canScrollForward && !st.canScrollBackward && !pinchFrozen
                        if (pressed.size == 1 && fits) {
                            val dy = pressed[0].positionChange().y
                            moved += dy
                            if (!active && abs(moved) > slop) active = true
                            if (active) {
                                val heightPx = size.height.toFloat().coerceAtLeast(1f)
                                val k = DockSettings.overscrollSensitivityPercent / 100f
                                val room = (1f - abs(fitOffset) / (heightPx * 0.5f * k.coerceAtLeast(0.2f))).coerceIn(0f, 1f)
                                fitOffset += dy * (0.75f * k).coerceIn(0.05f, 1f) * room * room
                            }
                        } else if (pressed.size >= 2) {
                            active = false
                        }
                    } while (event.changes.any { it.pressed })
                    if (fitOffset != 0f) {
                        fitJob[0]?.cancel()
                        fitJob[0] = scope.launch {
                            animate(fitOffset, 0f, animationSpec = spring(dampingRatio = 1f, stiffness = 140f, visibilityThreshold = 0.5f)) { v, _ -> fitOffset = v }
                        }
                    }
                }
            }
            .pointerInput(Unit) {
            awaitEachGesture {
                val firstDown = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                if (touch.dndPhase == 1) {
                    // Another finger while a photo is being dragged: tap photos to pick them up too
                    val pos = firstDown.position
                    val cell = gridStates[controller.levelIndex].layoutInfo.visibleItemsInfo.firstOrNull {
                        pos.x >= it.offset.x && pos.x < it.offset.x + it.size.width &&
                            pos.y >= it.offset.y && pos.y < it.offset.y + it.size.height
                    }
                    if (cell != null && cell.index in photos.indices && cell.index != holdIdx) {
                        if (!touch.extras.remove(cell.index)) touch.extras.add(cell.index)
                        touch.refreshShadow()
                        hapticTick(context2, DockSettings.hapticStrengthPercent)
                    }
                    firstDown.consume()
                    return@awaitEachGesture
                }
                if (holdIdx >= 0) return@awaitEachGesture
                val grabbed = fastScrollGesture(
                    firstDown, scroller,
                    onGrab = { hapticTick(context2, DockSettings.hapticStrengthPercent) },
                    scrollTo = { index, offset ->
                        scope.launch { scroller.state.scrollToItem(index, offset) }
                    }
                )
                if (grabbed) return@awaitEachGesture
                var pinching = false
                var finished = false
                var startDistance = 1f
                do {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    lastTouchMs = System.currentTimeMillis()
                    val pressed = event.changes.filter { it.pressed }
                    if (!finished && pressed.size >= 2) {
                        val distance = (pressed[0].position - pressed[1].position).getDistance()
                        if (!pinching) {
                            pinching = true
                            realPinch[0] = true
                            startDistance = distance.coerceAtLeast(1f)
                            onPinchStart((pressed[0].position + pressed[1].position) / 2f)
                        } else {
                            onPinchScale(distance / startDistance)
                        }
                        event.changes.forEach { it.consume() }
                    } else if (pinching) {
                        // A finger was lifted: end the pinch, ignore the rest of this touch
                        if (!finished) {
                            finished = true
                            realPinch[0] = false
                            onPinchEnd()
                        }
                        event.changes.forEach { it.consume() }
                    }
                } while (event.changes.any { it.pressed })
                realPinch[0] = false
            }
        }
    ) {
        TinyThumbLoader(photos)
        // Each level's grid keeps its own composition (keyed by level): when the grid that was
        // fading in becomes the main one it is reused as is, nothing is composed a second time.
        val levels = buildList {
            add(controller.levelIndex)
            pinchTarget?.let { if (it != controller.levelIndex) add(it) }
        }
        for (lvl in levels) {
            key(lvl) {
                // One single call site for both roles: when the fading-in grid becomes the main
                // one it keeps its composition (an if/else would compose it again from scratch,
                // which showed as a blink when pinching through several levels in a row)
                val isMain = lvl == controller.levelIndex
                PhotoLevelGrid(
                    photos, lvl, gridStates[lvl], contentPadding,
                    prefetch = isMain,
                    scrollEnabled = !isMain || !pinchFrozen,
                    opaque = { pinchTarget != null },
                    alpha = {
                        if (isMain) 1f
                        else if (pinchSynced && pinchGeo?.measured == true) pinchProgress.coerceIn(0f, 1f)
                        else 0f
                    },
                    layer = { g ->
                        val geo = pinchGeo
                        if (isMain) {
                            if (pinchTarget != null) g.compositingStrategy = CompositingStrategy.Offscreen
                            if (geo != null && pinchTarget != null && pinchSynced && (geo.measured || geo.toLevel < geo.fromLevel)) {
                                geo.applyCurrent(g, pinchProgress)
                            } else if (fitOffset != 0f) {
                                g.translationY = fitOffset
                            } else if (overScale != 1f) {
                                g.transformOrigin = TransformOrigin(
                                    pivot[0] / g.size.width.coerceAtLeast(1f),
                                    pivot[1] / g.size.height.coerceAtLeast(1f)
                                )
                                g.scaleX = overScale; g.scaleY = overScale
                            }
                        } else {
                            g.compositingStrategy = CompositingStrategy.Offscreen
                            if (geo != null && pinchSynced && geo.measured) geo.applyTarget(g, pinchProgress)
                        }
                    }
                )
            }
        }
        val geoNow = pinchGeo
        val zooming = geoNow != null && pinchTarget != null && pinchSynced &&
            (geoNow.measured || geoNow.toLevel < geoNow.fromLevel)
        hiddenPhoto.intValue = if (zooming && geoNow!!.anchored) geoNow.photoIndex else if (holdIdx >= 0) holdIdx else (if (controller.viewer != null) controller.viewerIndex else -1)
        if (zooming && geoNow!!.anchored && geoNow.photoIndex in photos.indices) {
            val srcState = gridStates[geoNow.fromLevel]
            AnchorPhoto(
                photos[geoNow.photoIndex], geoNow,
                live = { srcState.layoutInfo.visibleItemsInfo.firstOrNull { it.index == geoNow.photoIndex } }
            ) { pinchProgress }
        }
        // The held photo is drawn by the screen's top layer, so it floats over the dock and header
        val holdActive = holdIdx in photos.indices
        val marginPx = with(density) { DockSettings.holdMarginDp.dp.toPx() }
        LaunchedEffect(holdActive) {
            controller.holdOverlay = if (holdActive) {
                { bd ->
                    if (holdIdx in photos.indices) {
                        HoldPhoto(
                            photos[holdIdx], holdLevel, holdCell, { holdT }, { holdReleasing },
                            marginPx, marginPx, bd, touch
                        )
                    }
                }
            } else null
        }
        DisposableEffect(Unit) { onDispose { controller.holdOverlay = null } }
        FastScrollThumb(scroller)
        if (DockSettings.debugHud > 0.5f && releaseDebug.isNotEmpty()) {
            BasicText(
                releaseDebug,
                Modifier.align(Alignment.TopStart).padding(top = 150.dp)
                    .background(Color.Black.copy(alpha = 0.7f)).padding(4.dp),
                style = androidx.compose.ui.text.TextStyle(color = Color.Yellow, fontSize = 10.sp)
            )
        }
        if (DockSettings.debugHud > 0.5f && pinchDebug.isNotEmpty() && pinchTarget != null) {
            BasicText(
                pinchDebug,
                Modifier.align(Alignment.BottomStart).padding(bottom = 120.dp)
                    .background(Color.Black.copy(alpha = 0.6f)).padding(4.dp),
                style = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 10.sp)
            )
        }
        if (COLUMN_LEVELS[controller.levelIndex] == 10) {
            StickyMonthPills(photos, gridStates[controller.levelIndex], controller.stickyTop, vietnamese)
        }
    }
}

private class MonthRun(val start: Int, val month: Int, val year: Int)

private fun buildMonthRuns(photos: List<Photo>): List<MonthRun> {
    val runs = ArrayList<MonthRun>()
    val cal = Calendar.getInstance()
    var lastKey = -1
    for (i in photos.indices) {
        cal.timeInMillis = photos[i].dateMillis
        val y = cal.get(Calendar.YEAR)
        val m = cal.get(Calendar.MONTH)
        val key = y * 12 + m
        if (key != lastKey) {
            runs.add(MonthRun(i, m, y))
            lastKey = key
        }
    }
    return runs
}

/**
 * Month pills for the 10-per-row view. Like sticky headers: the pill of the month on screen
 * rests at the top-left; when older photos are pulled into view, it stays stuck to the first
 * photo of its month and travels down with it, while the older month's pill takes the top spot.
 */
@Composable
private fun StickyMonthPills(
    photos: List<Photo>,
    state: RowGridState,
    top: Dp,
    vietnamese: Boolean
) {
    val runs = remember(photos) { buildMonthRuns(photos) }
    val density = LocalDensity.current
    val topPx = with(density) { top.roundToPx() }
    // Which photos are on screen: changes only when a row enters or leaves, so this composable
    // does not recompose on every scrolled pixel
    val range by remember(state) {
        derivedStateOf {
            val items = state.layoutInfo.visibleItemsInfo
            if (items.isEmpty()) IntRange.EMPTY else items.first().index..items.last().index
        }
    }
    if (runs.isEmpty() || range.isEmpty()) return

    val dark = isSystemInDarkTheme()
    val pillColor = if (dark) Color.Black else Color.White
    val monthColor = if (dark) Color.White else Color.Black
    val yearColor = if (dark) Color(0xFF818181) else Color(0xFF747474)
    val style = TextStyle(
        monthColor,
        DockSettings.subtitleSizeSp.sp,
        fontFamily = AppFonts.family(DockSettings.pillWeight),
        fontSynthesis = FontSynthesis.None
    )

    Box(Modifier.fillMaxSize().padding(top = top)) {
        for (k in runs.indices) {
            val run = runs[k]
            val nextStart = if (k + 1 < runs.size) runs[k + 1].start else Int.MAX_VALUE
            if (run.start > range.last || nextStart <= range.first) continue
            Row(
                Modifier
                    .padding(start = 20.dp)
                    // The position is worked out while placing, from the grid's layout of this very
                    // frame. (Reading it during composition made the pill trail one frame behind
                    // the photos, and by a different distance on slower or faster screens.)
                    .layout { measurable, constraints ->
                        val placeable = measurable.measure(constraints)
                        layout(placeable.width, placeable.height) {
                            val items = state.layoutInfo.visibleItemsInfo
                            fun centred(idx: Int): Int? {
                                val item = items.firstOrNull { it.index == idx } ?: return null
                                return item.offset.y + (item.size.height - placeable.height) / 2
                            }
                            // The first month never detaches downwards; others follow their first
                            // photo's row, sitting in the vertical middle of it
                            val startY = if (k == 0) null else centred(run.start)
                            var y = if (startY == null) topPx else max(topPx, startY)
                            // Pushed up by the next month's pill
                            val nextY = centred(nextStart)
                            if (nextY != null) y = min(y, max(topPx, nextY) - placeable.height)
                            // Pushed up by the next month: it fades out whole instead of being cut flat
                            val fade = (1f - (topPx - y).coerceAtLeast(0) * 3f / placeable.height.toFloat()).coerceIn(0f, 1f)
                            placeable.placeWithLayer(0, y - topPx) { alpha = fade }
                        }
                    }
                    .background(
                        pillColor.copy(alpha = DockSettings.PILL_OPACITY),
                        RoundedCornerShape(DockSettings.pillRadiusDp.dp)
                    )
                    .padding(horizontal = 10.dp, vertical = 3.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                BasicText(
                    if (vietnamese) "Tháng ${run.month + 1}" else EN_MONTHS[run.month],
                    style = style
                )
                BasicText(run.year.toString(), style = style.copy(color = yearColor))
            }
        }
    }
}

private class GridTrack(val lo: Int, val hi: Int, val atNewest: Boolean, val atTop: Boolean) {
    override fun equals(other: Any?) = other is GridTrack && lo == other.lo && hi == other.hi &&
        atNewest == other.atNewest && atTop == other.atTop

    override fun hashCode() = ((lo * 31 + hi) * 31 + atNewest.hashCode()) * 31 + atTop.hashCode()
}

private val EN_MONTHS = arrayOf(
    "Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
)

/** "3 – 7 thg 11, 2026" (same month) or "3 thg 10 – 7 thg 11, 2026" (Vietnamese); "3 – 7 Nov 2026" or "3 Oct – 7 Nov 2026" (English). */
private fun dateRangeText(fromMs: Long, toMs: Long, vietnamese: Boolean): String {
    val a = Calendar.getInstance().apply { timeInMillis = fromMs }
    val b = Calendar.getInstance().apply { timeInMillis = toMs }
    val ad = a.get(Calendar.DAY_OF_MONTH)
    val am = a.get(Calendar.MONTH)
    val ay = a.get(Calendar.YEAR)
    val bd = b.get(Calendar.DAY_OF_MONTH)
    val bm = b.get(Calendar.MONTH)
    val by = b.get(Calendar.YEAR)
    fun day(d: Int, m: Int) = if (vietnamese) "$d thg ${m + 1}" else "$d ${EN_MONTHS[m]}"
    val dash = " – "
    // Vietnamese keeps "…, 2026"; English drops the comma: "3–7 Nov 2026"
    val comma = if (vietnamese) "," else ""
    return when {
        ad == bd && am == bm && ay == by -> "${day(ad, am)}$comma $ay"
        // Same month: "3–7 thg 11, 2026" / "3–7 Nov 2026"
        ay == by && am == bm -> if (vietnamese) "$ad – $bd thg ${am + 1}, $ay"
        else "$ad – $bd ${EN_MONTHS[am]} $ay"
        ay == by -> "${day(ad, am)}$dash${day(bd, bm)}$comma $ay"
        else -> "${day(ad, am)}$comma $ay$dash${day(bd, bm)}$comma $by"
    }
}

/** Scrolls to the newest (bottom) or oldest (top) photo in 0.5 s at constant speed. */
private suspend fun scrollLinear(
    state: RowGridState,
    columns: Int,
    count: Int,
    spacingPx: Float,
    toBottom: Boolean
) {
    if (count == 0) return
    // Already there: a second tap must not move anything
    if (toBottom && !state.canScrollForward) return
    if (!toBottom && !state.canScrollBackward) return
    val info = state.layoutInfo
    val first = info.visibleItemsInfo.firstOrNull() ?: return
    // With one column the photos have different heights: use the average of those on screen
    val rowHeight = (if (columns == 1)
        info.visibleItemsInfo.map { it.size.height }.average().toFloat()
    else first.size.height.toFloat()) + spacingPx
    val rows = (count + columns - 1) / columns
    val contentHeight =
        rows * rowHeight - spacingPx + info.beforeContentPadding + info.afterContentPadding
    val maxScroll = (contentHeight - info.viewportSize.height).coerceAtLeast(0f)
    val current = first.row * rowHeight - first.offset.y + info.beforeContentPadding
    val target = if (toBottom) maxScroll else 0f
    val distance = target - current
    if (abs(distance) > 1f) {
        state.list.animateScrollBy(distance, tween(durationMillis = 500, easing = LinearEasing))
    }
    // Land exactly on the end, in case the estimate was a pixel or two off
    if (toBottom && state.canScrollForward) state.scrollToItem(count - 1)
    if (!toBottom && state.canScrollBackward) state.scrollToItem(0)
}


@Composable
private fun PhotoLevelGrid(
    photos: List<Photo>,
    level: Int,
    state: RowGridState,
    contentPadding: PaddingValues,
    alpha: () -> Float,
    layer: (GraphicsLayerScope) -> Unit = {},
    prefetch: Boolean = true,
    scrollEnabled: Boolean = true,
    opaque: () -> Boolean = { false }
) {
    val columns = COLUMN_LEVELS[level]
    val spacing = spacingFor(columns)
    val gapPx = with(LocalDensity.current) { spacing.toPx() }
    state.gapPx = gapPx
    state.count = photos.size
    ThumbLoader(photos, state, level, margin = prefetch)
    if (prefetch) {
        // Measures how fast the list moves (only while it moves; costs nothing when idle)
        LaunchedEffect(state, columns) {
            fun position(): Float {
                val first = state.layoutInfo.visibleItemsInfo.firstOrNull() ?: return 0f
                val pitch = first.size.height + 1f
                return (first.index / columns) * pitch - first.offset.y
            }
            snapshotFlow { state.isScrollInProgress }.collectLatest { scrolling ->
                if (!scrolling) {
                    scrollFastFlow.value = false
                    return@collectLatest
                }
                var last = position()
                var lastT = System.nanoTime()
                var smooth = 0f
                try {
                    while (true) {
                        withFrameNanos { }
                        val now = System.nanoTime()
                        val pos = position()
                        val dt = (now - lastT) / 1_000_000f
                        if (dt > 0f) {
                            val v = abs(pos - last) / dt // px per ms
                            smooth = smooth * 0.6f + v * 0.4f
                            scrollFastFlow.value = smooth > 1.0f
                        }
                        last = pos
                        lastT = now
                    }
                } finally {
                    scrollFastFlow.value = false
                }
            }
        }
    }
    val rowCount = (photos.size + columns - 1) / columns
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                this.alpha = alpha()
                // Photos never overlap, so fade each one instead of rendering the whole grid
                // into an offscreen buffer first (much cheaper while zooming)
                compositingStrategy = CompositingStrategy.ModulateAlpha
                layer(this)
            }
            .drawBehind { if (opaque()) drawRect(gridBackdrop) },
        state = state.list,
        userScrollEnabled = scrollEnabled,
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(spacing)
    ) {
        items(rowCount, contentType = { "row" }) { row ->
            PhotoRow(photos, row, columns, level, gapPx)
        }
    }
}

/**
 * Loads the thumbnails just beyond the screen (a few rows each way) in the background once
 * scrolling calms down, so they are already there when you get to them.
 */
@Composable
private fun TinyThumbLoader(photos: List<Photo>) {
    val context = LocalContext.current
    LaunchedEffect(photos) {
        withContext(tinyDispatcher) {
            delay(1500) // let the first screen load first
            trimThumbDir(context)
            for (i in photos.indices.reversed()) { // newest first
                ensureActive()
                while (System.currentTimeMillis() - lastTouchMs < 1500) delay(300)
                val photo = photos[i]
                if (tinyCache.get(photo.id) != null) continue
                val raw = loadThumbnail(context, photo, TINY_EDGE, hardware = false) ?: continue
                val scale = TINY_EDGE.toFloat() / max(raw.width, raw.height)
                val small = if (scale < 1f) {
                    Bitmap.createScaledBitmap(
                        raw, (raw.width * scale).roundToInt().coerceAtLeast(1),
                        (raw.height * scale).roundToInt().coerceAtLeast(1), true
                    ).also { if (it !== raw) raw.recycle() }
                } else raw
                tinyCache.put(photo.id, small.toGpuBitmap().asImageBitmap())
            }
        }
    }
}

// Ten and twenty per row put hundreds of photos on screen, and the glass of the bars draws the grid
// again for each of its pieces. So there a whole row is glued into one picture: one draw, not twenty.
private val stripCache = object : LruCache<Long, ImageBitmap>(96 * 1024) {
    override fun sizeOf(key: Long, value: ImageBitmap): Int = value.width * value.height * 4 / 1024
}

private fun stripKey(photos: List<Photo>, row: Int, columns: Int, edge: Int): Long {
    var key = columns * 31L + edge
    for (i in row * columns until min((row + 1) * columns, photos.size)) key = key * 1_000_003L + cacheKey(photos[i].id, 0)
    return key
}

/** Makes the missing row pictures among [rows], in that order. [built] is called after each one. */
private suspend fun loadStrips(context: Context, photos: List<Photo>, rows: List<Int>, level: Int, built: () -> Unit) {
    val columns = COLUMN_LEVELS[level]
    val edge = thumbEdge(level).coerceAtLeast(1)
    coroutineScope {
        for (row in rows) {
            val first = row * columns
            if (row < 0 || first >= photos.size) continue
            val key = stripKey(photos, row, columns, edge)
            if (stripCache.get(key) != null) continue
            launch {
                // Nothing is read from disk in the middle of a pinch; rows already in memory go ahead
                if (pinchActive.value && (first until min(first + columns, photos.size)).any { cachedAtLeast(photos[it].id, level) == null }) {
                    pinchActive.first { !it }
                }
                withContext(decodeDispatcher) {
                    decodeGate.withPermit {
                        val strip = Bitmap.createBitmap(columns * edge, edge, Bitmap.Config.ARGB_8888)
                        val canvas = android.graphics.Canvas(strip)
                        val paint = android.graphics.Paint(android.graphics.Paint.FILTER_BITMAP_FLAG)
                        var complete = true
                        for (c in 0 until columns) {
                            val photo = photos.getOrNull(first + c) ?: break
                            ensureActive()
                            // A picture kept in graphics memory cannot be drawn here: read it again
                            var bmp = cachedAtLeast(photo.id, level)?.asAndroidBitmap()
                                ?.takeUnless { Build.VERSION.SDK_INT >= 26 && it.config == Bitmap.Config.HARDWARE }
                            if (bmp == null) {
                                bmp = loadThumbnail(context, photo, edge, false)
                                if (bmp != null) thumbCache.put(cacheKey(photo.id, level), bmp.asImageBitmap())
                            }
                            if (bmp == null) {
                                complete = false
                                continue
                            }
                            val side = min(bmp.width, bmp.height)
                            val left = (bmp.width - side) / 2
                            val top = (bmp.height - side) / 2
                            canvas.drawBitmap(
                                bmp,
                                android.graphics.Rect(left, top, left + side, top + side),
                                android.graphics.Rect(c * edge, 0, (c + 1) * edge, edge),
                                paint
                            )
                        }
                        // A row with a picture that could not be read is still shown photo by photo
                        if (complete) {
                            stripCache.put(key, strip.toGpuBitmap().asImageBitmap())
                        } else {
                            strip.recycle()
                        }
                    }
                }
                built()
            }
        }
    }
}

/** Bumped (a few times a second at most) when thumbnails arrive, so the cells redraw. */
internal val thumbVersion = mutableIntStateOf(0)

/**
 * One loader per grid instead of one coroutine per cell (hundreds of cells per screen made
 * scrolling stutter): it follows which photos are on screen, loads what is missing (visible
 * ones first, then a few rows beyond when [margin]) and tells the cells to redraw.
 */
@Composable
private fun ThumbLoader(photos: List<Photo>, state: RowGridState, level: Int, margin: Boolean) {
    val context = LocalContext.current
    LaunchedEffect(state, level, photos) {
        var dirty = false
        launch {
            while (true) {
                delay(80)
                if (dirty) {
                    dirty = false
                    thumbVersion.intValue++
                }
            }
        }
        snapshotFlow {
            val items = state.layoutInfo.visibleItemsInfo
            if (items.isEmpty()) null else items.first().index to items.last().index
        }.distinctUntilChanged().collectLatest { range ->
            if (range == null) return@collectLatest
            // Photos flying past never start any work; one wake-up when the list slows down
            delay(40)
            if (scrollFastFlow.value) scrollFastFlow.first { !it }
            if (level >= 3) {
                val columns = COLUMN_LEVELS[level]
                val top = range.first / columns
                val bottom = range.second / columns
                val rows = ArrayList<Int>()
                for (r in top..bottom) rows.add(r)
                for (n in 1..(if (margin) 16 else 0)) {
                    rows.add(bottom + n)
                    rows.add(top - n)
                }
                loadStrips(context, photos, rows, level) { dirty = true }
                return@collectLatest
            }
            if (pinchActive.value) pinchActive.first { !it }
            val ahead = if (!margin) 0 else if (level == 0) 2 else COLUMN_LEVELS[level] * 6
            val order = ArrayList<Int>()
            for (i in range.first..range.second) order.add(i)
            for (n in 1..ahead) {
                order.add(range.second + n)
                order.add(range.first - n)
            }
            coroutineScope {
                for (idx in order) {
                    val photo = photos.getOrNull(idx) ?: continue
                    if (cachedAtLeast(photo.id, level) != null) continue
                    launch {
                        if (level == 0) {
                            // Big photos: a quick medium-size version first, the full-width one
                            // only if the photo is still there a moment later
                            if (cachedAtLeast(photo.id, 1) == null) {
                                val quick = withContext(decodeDispatcher) {
                                    decodeGate.withPermit {
                                        ensureActive()
                                        loadThumbnail(context, photo, thumbEdge(1))?.toGpuBitmap()?.asImageBitmap()
                                    }
                                }
                                if (quick != null) {
                                    thumbCache.put(cacheKey(photo.id, 1), quick)
                                    dirty = true
                                }
                            }
                            delay(150)
                        }
                        val loaded = withContext(decodeDispatcher) {
                            decodeGate.withPermit {
                                ensureActive()
                                loadThumbnail(context, photo, thumbEdge(level))?.toGpuBitmap()?.asImageBitmap()
                            }
                        }
                        if (loaded != null) {
                            thumbCache.put(cacheKey(photo.id, level), loaded)
                            dirty = true
                        }
                    }
                }
            }
        }
    }
}

/**
 * One list item = one row of photos, drawn by a single node: hundreds fewer nodes to measure,
 * place and redraw on every scrolled frame. Photos are looked up while drawing (no state or
 * coroutine per photo); ThumbLoader fills the cache and bumps [thumbVersion].
 */
@Composable
internal fun PhotoRow(photos: List<Photo>, row: Int, columns: Int, level: Int, gapPx: Float) {
    val first = row * columns
    val diag = DockSettings.diagMode.toInt()
    val radiusPx = with(LocalDensity.current) { cornerFor(level).dp.toPx() }
    val aspect = if (level == 0) photos[first].aspect else 1f
    val path = remember { Path() }
    val strip = if (level >= 3) {
        val edge = thumbEdge(level).coerceAtLeast(1)
        remember(photos, row, columns, edge) { stripKey(photos, row, columns, edge) }
    } else 0L
    Spacer(
        Modifier
            .fillMaxWidth()
            .layout { measurable, constraints ->
                val w = constraints.maxWidth
                val cellW = (w - gapPx * (columns - 1)) / columns
                // One per row shows each photo in its real shape (never taller than 9:21)
                val h = (cellW / aspect).roundToInt().coerceAtLeast(1)
                val placeable = measurable.measure(androidx.compose.ui.unit.Constraints.fixed(w, h))
                layout(w, h) { placeable.place(0, 0) }
            }
            .drawBehind {
                if (diag == 2) return@drawBehind
                thumbVersion.intValue // redraw when new thumbnails arrive
                val cellW = (size.width - gapPx * (columns - 1)) / columns
                val cellH = size.height
                val whole = if (level >= 3 && diag == 0) stripCache.get(strip) else null
                if (whole != null) {
                    drawImage(
                        whole, dstSize = IntSize(size.width.roundToInt(), cellH.roundToInt().coerceAtLeast(1)),
                        filterQuality = FilterQuality.Low
                    )
                    // The photo that is open in the viewer leaves a hole
                    val hole = hiddenPhoto.intValue - first
                    if (hole in 0 until columns) {
                        drawRect(gridBackdrop, Offset(hole * cellW, 0f), androidx.compose.ui.geometry.Size(cellW, cellH))
                    }
                    return@drawBehind
                }
                for (c in 0 until columns) {
                    val idx = first + c
                    if (idx >= photos.size) break
                    if (idx == hiddenPhoto.intValue) continue
                    val x = c * (cellW + gapPx)
                    if (diag == 1) {
                        drawRect(Color.Gray.copy(alpha = 0.5f), Offset(x, 0f), androidx.compose.ui.geometry.Size(cellW, cellH))
                        continue
                    }
                    val img = cachedThumb(photos[idx].id, level)
                    if (img == null) {
                        drawRect(Color.Gray.copy(alpha = 0.2f), Offset(x, 0f), androidx.compose.ui.geometry.Size(cellW, cellH))
                        continue
                    }
                    val scale = max(cellW / img.width, cellH / img.height)
                    val sw = (cellW / scale).roundToInt().coerceIn(1, img.width)
                    val sh = (cellH / scale).roundToInt().coerceIn(1, img.height)
                    val srcOffset = IntOffset((img.width - sw) / 2, (img.height - sh) / 2)
                    val dstOffset = IntOffset(x.roundToInt(), 0)
                    val dstSize = IntSize(cellW.roundToInt().coerceAtLeast(1), cellH.roundToInt().coerceAtLeast(1))
                    val back = img.hasAlpha
                    if (radiusPx > 0f) {
                        path.reset()
                        path.addRoundRect(RoundRect(x, 0f, x + cellW, cellH, CornerRadius(radiusPx)))
                        clipPath(path) {
                            if (back) drawRect(gridBackdrop, Offset(x, 0f), androidx.compose.ui.geometry.Size(cellW, cellH))
                            drawImage(img, srcOffset, IntSize(sw, sh), dstOffset, dstSize, filterQuality = FilterQuality.Low)
                        }
                    } else {
                        if (back) drawRect(gridBackdrop, Offset(x, 0f), androidx.compose.ui.geometry.Size(cellW, cellH))
                        drawImage(img, srcOffset, IntSize(sw, sh), dstOffset, dstSize, filterQuality = FilterQuality.Low)
                    }
                }
            }
    )
}


/** State of the scrollbar on the right: where the thumb is, and whether it is being dragged. */
private class FastScroller {
    var state: RowGridState = RowGridState(5)
    var columns = 5
    var count = 0
    var spacingPx = 0f
    var topPx = 0f
    var bottomPx = 0f
    var heightPx = 0f
    var minThumbPx = 0f
    var edgePx = 0f
    var visible by mutableStateOf(false)
    var dragging by mutableStateOf(false)
    private var dragFraction = 0f

    private fun trackPx() = heightPx - topPx - bottomPx

    /** (fraction scrolled 0..1, thumb length in px), or null when there is nothing to show. */
    fun metrics(): Pair<Float, Float>? {
        val info = state.layoutInfo
        val items = info.visibleItemsInfo
        val track = trackPx()
        if (items.isEmpty() || count == 0 || track <= 0f) return null
        var sum = 0f
        for (item in items) sum += item.size.height
        val rowH = sum / items.size + spacingPx
        val rows = (count + columns - 1) / columns
        val viewport = (info.viewportSize.height - info.beforeContentPadding - info.afterContentPadding)
            .toFloat().coerceAtLeast(1f)
        val viewportRows = viewport / rowH
        val maxRows = (rows - viewportRows).coerceAtLeast(0.001f)
        val first = items.first()
        val rowFloat = first.index / columns + (info.beforeContentPadding - first.offset.y) / rowH
        val fraction = (rowFloat / maxRows).coerceIn(0f, 1f)
        val thumb = (track * viewportRows / rows).coerceIn(minThumbPx.coerceAtMost(track), track)
        return fraction to thumb
    }

    fun hit(x: Float, y: Float, width: Float): Boolean {
        if (!visible || x < width - edgePx) return false
        val (fraction, thumb) = metrics() ?: return false
        val thumbTop = topPx + (trackPx() - thumb) * fraction
        return y >= thumbTop - edgePx / 2 && y <= thumbTop + thumb + edgePx / 2
    }

    fun begin() {
        dragFraction = metrics()?.first ?: 0f
        dragging = true
    }

    /** Moves the finger by dy; returns (row index, pixel offset into that row) to scroll to. */
    fun dragBy(dy: Float): Pair<Int, Int>? {
        val (_, thumb) = metrics() ?: return null
        val travel = (trackPx() - thumb).coerceAtLeast(1f)
        dragFraction = (dragFraction + dy / travel).coerceIn(0f, 1f)
        val info = state.layoutInfo
        val items = info.visibleItemsInfo
        if (items.isEmpty()) return null
        var sum = 0f
        for (item in items) sum += item.size.height
        val rowH = sum / items.size + spacingPx
        val rows = (count + columns - 1) / columns
        val viewport = (info.viewportSize.height - info.beforeContentPadding - info.afterContentPadding)
            .toFloat().coerceAtLeast(1f)
        val maxRows = (rows - viewport / rowH).coerceAtLeast(0f)
        val rowFloat = dragFraction * maxRows
        val row = floor(rowFloat).toInt()
        return (row * columns).coerceIn(0, count - 1) to ((rowFloat - row) * rowH).toInt()
    }

    fun end() {
        dragging = false
    }
}

/** Short tick when the scrollbar is grabbed; strength comes from settings (0 = off). */
internal fun hapticTick(context: Context, strengthPercent: Float) {
    if (strengthPercent <= 0f) return
    try {
        val vibrator = if (Build.VERSION.SDK_INT >= 31) {
            context.getSystemService(android.os.VibratorManager::class.java)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? android.os.Vibrator
        } ?: return
        val amplitude = (strengthPercent / 100f * 255f).toInt().coerceIn(1, 255)
        val effect = if (vibrator.hasAmplitudeControl()) {
            android.os.VibrationEffect.createOneShot(DockSettings.hapticDurationMs.toLong().coerceAtLeast(1L), amplitude)
        } else {
            android.os.VibrationEffect.createOneShot(DockSettings.hapticDurationMs.toLong().coerceAtLeast(1L), android.os.VibrationEffect.DEFAULT_AMPLITUDE)
        }
        vibrator.vibrate(effect)
    } catch (_: Throwable) {
    }
}

/**
 * Press and hold on the scrollbar thumb, then drag to move through the library. Runs on the
 * Initial pass so the grid underneath never sees these touches. Returns true if it took the touch.
 */
private suspend fun androidx.compose.ui.input.pointer.AwaitPointerEventScope.fastScrollGesture(
    down: androidx.compose.ui.input.pointer.PointerInputChange,
    scroller: FastScroller,
    onGrab: () -> Unit,
    scrollTo: (Int, Int) -> Unit
): Boolean {
    if (!scroller.hit(down.position.x, down.position.y, size.width.toFloat())) return false
    var anyPressed = true
    val held = withTimeoutOrNull(viewConfiguration.longPressTimeoutMillis) {
        while (true) {
            val event = awaitPointerEvent(PointerEventPass.Initial)
            anyPressed = event.changes.any { it.pressed }
            val change = event.changes.firstOrNull { it.id == down.id }
            if (change == null || !change.pressed ||
                (change.position - down.position).getDistance() > viewConfiguration.touchSlop
            ) return@withTimeoutOrNull false
        }
        @Suppress("UNREACHABLE_CODE")
        true
    }
    if (held != null) {
        // Lifted or moved before the long press: an ordinary touch, nothing is consumed. Wait for
        // the fingers to go up (a pinch that starts on the scrollbar strip is not handled).
        while (anyPressed) {
            anyPressed = awaitPointerEvent(PointerEventPass.Initial).changes.any { it.pressed }
        }
        return true
    }
    scroller.begin()
    onGrab()
    do {
        val event = awaitPointerEvent(PointerEventPass.Initial)
        val change = event.changes.firstOrNull { it.id == down.id }
        if (change != null) {
            scroller.dragBy(change.position.y - change.previousPosition.y)?.let { (i, o) -> scrollTo(i, o) }
        }
        event.changes.forEach { it.consume() }
    } while (event.changes.any { it.pressed })
    scroller.end()
    return true
}

/** The dark rounded bar on the right edge: shows while scrolling, fades out afterwards. */
@Composable
private fun FastScrollThumb(scroller: FastScroller, modifier: Modifier = Modifier) {
    val dark = isSystemInDarkTheme()
    val scrolling = scroller.state.isScrollInProgress
    val dragging = scroller.dragging
    LaunchedEffect(scrolling, dragging) {
        if (scrolling || dragging) {
            scroller.visible = true
        } else {
            kotlinx.coroutines.delay(900)
            scroller.visible = false
        }
    }
    val alpha by androidx.compose.animation.core.animateFloatAsState(
        if (scroller.visible) 1f else 0f, tween(AnimCurves.scrollFade.durationMs, easing = AnimCurves.scrollFade.easing())
    )
    val width by androidx.compose.animation.core.animateDpAsState(if (dragging) 8.dp else 4.dp, tween(AnimCurves.scrollWidth.durationMs, easing = AnimCurves.scrollWidth.easing()))
    if (alpha <= 0.01f) return
    Box(modifier.fillMaxSize()) {
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .padding(end = 3.dp)
                .layout { measurable, constraints ->
                    val metrics = scroller.metrics()
                    val thumb = metrics?.second?.toInt() ?: 0
                    val placeable = measurable.measure(
                        Constraints.fixed(width.roundToPx(), thumb.coerceAtLeast(0))
                    )
                    layout(placeable.width, constraints.maxHeight) {
                        val fraction = metrics?.first ?: 0f
                        val track = constraints.maxHeight - scroller.topPx - scroller.bottomPx
                        val y = scroller.topPx + (track - thumb) * fraction
                        placeable.place(0, y.toInt())
                    }
                }
                .graphicsLayer { this.alpha = alpha }
                .background(
                    Color.Black,
                    RoundedCornerShape(50)
                )
        )
    }
}


internal fun viewerDate(millis: Long): String {
    val c = Calendar.getInstance().apply { timeInMillis = millis }
    val now = Calendar.getInstance()
    val d = c.get(Calendar.DAY_OF_MONTH)
    val m = c.get(Calendar.MONTH) + 1
    val y = c.get(Calendar.YEAR)
    val older = y != now.get(Calendar.YEAR)
    val yesterday = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
    fun sameDay(a: Calendar, b: Calendar) = a.get(Calendar.YEAR) == b.get(Calendar.YEAR) && a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)
    if (sameDay(c, now)) return AppStrings.pick("Hôm nay", "Today")
    if (sameDay(c, yesterday)) return AppStrings.pick("Hôm qua", "Yesterday")
    return if (AppStrings.vietnamese) {
        if (older) "Ngày $d tháng $m, $y" else "$d tháng $m"
    } else {
        val names = java.text.DateFormatSymbols(java.util.Locale.ENGLISH).months
        if (older) "${names[m - 1]} $d $y" else "${names[m - 1]} $d"
    }
}

internal fun captionPrefs(context: Context) = context.getSharedPreferences("gallery_captions", Context.MODE_PRIVATE)

internal fun captionKey(photo: Photo) = (if (photo.isVideo) "v" else "i") + photo.id

/** The lines of the file-information panel for one photo or video. */
internal fun viewerDetails(context: Context, photo: Photo): ViewerDetails {
    val vi = AppStrings.vietnamese
    fun dec(s: String) = if (vi) s.replace('.', ',') else s
    fun num(v: Double, digits: Int): String {
        var s = "%.${digits}f".format(java.util.Locale.ROOT, v)
        if (s.contains('.')) s = s.trimEnd('0').trimEnd('.')
        return dec(s)
    }
    val c = Calendar.getInstance().apply { timeInMillis = photo.dateMillis }
    val d = c.get(Calendar.DAY_OF_MONTH)
    val m = c.get(Calendar.MONTH) + 1
    val y = c.get(Calendar.YEAR)
    val dateLine = if (vi) {
        val days = arrayOf("", "Chủ Nhật", "Thứ Hai", "Thứ Ba", "Thứ Tư", "Thứ Năm", "Thứ Sáu", "Thứ Bảy")
        "Lúc " + viewerTime(photo.dateMillis) + " " + days[c.get(Calendar.DAY_OF_WEEK)] + ", ngày $d tháng $m, $y"
    } else {
        val sym = java.text.DateFormatSymbols(java.util.Locale.ENGLISH)
        val hour = c.get(Calendar.HOUR)
        val h12 = if (hour == 0) 12 else hour
        val ampm = if (c.get(Calendar.AM_PM) == Calendar.AM) "AM" else "PM"
        sym.weekdays[c.get(Calendar.DAY_OF_WEEK)] + " \u2022 " + sym.shortMonths[m - 1] + " $d, $y \u2022 " +
            h12 + ":" + "%02d".format(c.get(Calendar.MINUTE)) + " " + ampm
    }
    // The file's row in the media store
    var name = ""
    var mime = ""
    var bytes = 0L
    var folder = ""
    try {
        val cols = ArrayList<String>()
        cols.add(MediaStore.MediaColumns.DISPLAY_NAME)
        cols.add(MediaStore.MediaColumns.MIME_TYPE)
        cols.add(MediaStore.MediaColumns.SIZE)
        if (Build.VERSION.SDK_INT >= 29) cols.add(MediaStore.MediaColumns.RELATIVE_PATH)
        else cols.add(MediaStore.MediaColumns.DATA)
        context.contentResolver.query(photo.uri, cols.toTypedArray(), null, null, null)?.use { cur ->
            if (cur.moveToFirst()) {
                name = cur.getString(0) ?: ""
                mime = cur.getString(1) ?: ""
                bytes = cur.getLong(2)
                folder = cur.getString(3) ?: ""
            }
        }
    } catch (e: Throwable) { }
    val dot = name.lastIndexOf('.')
    val ext = if (dot > 0) name.substring(dot + 1) else ""
    val baseName = if (dot > 0) name.substring(0, dot) else name
    val screenshot = folder.contains("screenshot", ignoreCase = true) || folder.contains("screen record", ignoreCase = true) ||
        (photo.isVideo && baseName.startsWith("screenrecord", ignoreCase = true))

    fun sizeText(): String {
        if (bytes <= 0L) return ""
        val kb = bytes / 1024.0
        val mb = kb / 1024.0
        val gb = mb / 1024.0
        return when {
            gb >= 1.0 -> num(gb, 1) + " GB"
            mb >= 1.0 -> num(mb, 1) + " MB"
            else -> num(kb, 0) + " KB"
        }
    }

    var format = mime.substringAfter('/', "").uppercase()
    if (format.isEmpty() || format.startsWith("X-")) format = ext.uppercase()
    var camera: String? = null
    var lens: String? = null
    var resolution = ""
    val stats = ArrayList<ViewerStat>()
    var lat: Double? = null
    var lon: Double? = null
    val dash = "\u2013"

    if (photo.isVideo) {
        var w = 0
        var h = 0
        var fps = 0.0
        var durMs = 0L
        val r = android.media.MediaMetadataRetriever()
        try {
            r.setDataSource(context, originalUri(context, photo.uri))
            w = r.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)?.toIntOrNull() ?: 0
            h = r.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)?.toIntOrNull() ?: 0
            val rot = r.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION)?.toIntOrNull() ?: 0
            if (rot == 90 || rot == 270) { val x = w; w = h; h = x }
            durMs = r.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
            val frames = if (Build.VERSION.SDK_INT >= 28)
                r.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_VIDEO_FRAME_COUNT)?.toLongOrNull() ?: 0L
            else 0L
            fps = if (frames > 0L && durMs > 0L) frames * 1000.0 / durMs
            else if (Build.VERSION.SDK_INT >= 23)
                r.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_CAPTURE_FRAMERATE)?.toDoubleOrNull() ?: 0.0
            else 0.0
            r.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_LOCATION)?.let { loc ->
                val mm = Regex("""([+-]\d+(?:\.\d+)?)([+-]\d+(?:\.\d+)?)""").find(loc)
                if (mm != null) {
                    lat = mm.groupValues[1].toDoubleOrNull()
                    lon = mm.groupValues[2].toDoubleOrNull()
                }
            }
        } catch (e: Throwable) {
        } finally {
            try { r.release() } catch (e: Throwable) { }
        }
        // The codec of the video track (HEVC, H.264, ...)
        try {
            val ex = android.media.MediaExtractor()
            try {
                ex.setDataSource(context, photo.uri, null)
                for (k in 0 until ex.trackCount) {
                    val mt = ex.getTrackFormat(k).getString(android.media.MediaFormat.KEY_MIME) ?: continue
                    if (mt.startsWith("video/")) {
                        format = when (mt) {
                            "video/hevc" -> "HEVC"
                            "video/avc" -> "H.264"
                            "video/av01" -> "AV1"
                            "video/x-vnd.on2.vp9" -> "VP9"
                            "video/x-vnd.on2.vp8" -> "VP8"
                            "video/mp4v-es" -> "MPEG-4"
                            "video/3gpp" -> "H.263"
                            else -> mt.substringAfter('/').uppercase()
                        }
                        break
                    }
                }
            } finally {
                ex.release()
            }
        } catch (e: Throwable) { }
        val short = minOf(w, h)
        val label = when {
            short <= 0 -> ""
            short >= 4000 -> "8K"
            short >= 2000 -> "4K"
            short >= 1340 -> "1440p"
            short >= 1000 -> "1080p"
            short >= 670 -> "720p"
            short >= 440 -> "480p"
            short >= 330 -> "360p"
            short >= 220 -> "240p"
            else -> ""
        }
        resolution = listOf(label, if (w > 0 && h > 0) "$w \u00D7 $h" else "", sizeText())
            .filter { it.isNotEmpty() }.joinToString(" \u2022 ")
        val secs = (durMs / 1000L).toInt()
        val clock = if (secs >= 3600) "%d:%02d:%02d".format(secs / 3600, secs / 60 % 60, secs % 60)
        else "%02d:%02d".format(secs / 60, secs % 60)
        stats.add(ViewerStat(if (fps > 0.0) num(fps, 2) + " FPS" else dash))
        stats.add(ViewerStat(clock))
    } else {
        val sideways = photo.orientation == 90 || photo.orientation == 270
        val w = if (sideways) photo.height else photo.width
        val h = if (sideways) photo.width else photo.height
        if (w > 0 && h > 0) {
            val mp = w.toLong() * h / 1_000_000.0
            val mpText = if (mp < 10.0 && mp < 1.0) num(mp, 1) else Math.round(mp).coerceAtLeast(1).toString()
            resolution = listOf("$mpText MP", "$w \u00D7 $h", sizeText()).filter { it.isNotEmpty() }.joinToString(" \u2022 ")
        } else resolution = sizeText()
        try {
            (try { context.contentResolver.openInputStream(originalUri(context, photo.uri)) } catch (e: Throwable) { context.contentResolver.openInputStream(photo.uri) })?.use {
                val ex = androidx.exifinterface.media.ExifInterface(it)
                val make = ex.getAttribute(androidx.exifinterface.media.ExifInterface.TAG_MAKE)?.trim().orEmpty()
                val model = ex.getAttribute(androidx.exifinterface.media.ExifInterface.TAG_MODEL)?.trim().orEmpty()
                val s = if (model.isEmpty()) make
                else if (make.isNotEmpty() && !model.startsWith(make, ignoreCase = true)) "$make $model" else model
                if (s.isNotEmpty()) camera = s
                val lensModel = ex.getAttribute(androidx.exifinterface.media.ExifInterface.TAG_LENS_MODEL)?.trim().orEmpty()
                val lensMake = ex.getAttribute(androidx.exifinterface.media.ExifInterface.TAG_LENS_MAKE)?.trim().orEmpty()
                lens = if (lensMake.contains("Apple", true) || make.contains("Apple", true)) appleLens(ex, lensModel)
                else lensModel.ifEmpty { null }
                ex.latLong?.let { ll -> lat = ll[0]; lon = ll[1] }
                // ISO, focal length, exposure compensation, aperture, shutter
                val iso = ex.getAttributeInt(androidx.exifinterface.media.ExifInterface.TAG_PHOTOGRAPHIC_SENSITIVITY, 0)
                val equiv = ex.getAttributeInt(androidx.exifinterface.media.ExifInterface.TAG_FOCAL_LENGTH_IN_35MM_FILM, 0)
                val focal = ex.getAttributeDouble(androidx.exifinterface.media.ExifInterface.TAG_FOCAL_LENGTH, 0.0)
                val hasEv = ex.getAttribute(androidx.exifinterface.media.ExifInterface.TAG_EXPOSURE_BIAS_VALUE) != null
                val ev = ex.getAttributeDouble(androidx.exifinterface.media.ExifInterface.TAG_EXPOSURE_BIAS_VALUE, 0.0)
                val fn = ex.getAttributeDouble(androidx.exifinterface.media.ExifInterface.TAG_F_NUMBER, 0.0)
                val shutter = ex.getAttributeDouble(androidx.exifinterface.media.ExifInterface.TAG_EXPOSURE_TIME, 0.0)
                if (iso > 0 || equiv > 0 || focal > 0.0 || hasEv || fn > 0.0 || shutter > 0.0) {
                    stats.add(ViewerStat(if (iso > 0) "ISO $iso" else dash))
                    stats.add(ViewerStat(if (equiv > 0) "$equiv mm" else if (focal > 0.0) num(focal, 1) + " mm" else dash))
                    stats.add(ViewerStat(
                        if (!hasEv) dash
                        else if (Math.abs(ev) < 0.005) "0 ev"
                        else (if (ev > 0) "+" else "") + num(ev, 2) + " ev"
                    ))
                    stats.add(ViewerStat(if (fn > 0.0) "\u0192" + num(fn, 2) else dash))
                    stats.add(
                        if (shutter <= 0.0) ViewerStat(dash)
                        else if (shutter < 0.4) ViewerStat("1/" + Math.round(1.0 / shutter) + " s")
                        else ViewerStat(num(shutter, 1) + " s", moon = shutter >= 1.0)
                    )
                }
            }
        } catch (e: Throwable) { }
        // Whatever the file does not say stays a dash, so the table keeps its shape
        if (stats.isEmpty()) repeat(5) { stats.add(ViewerStat(dash)) }
    }
    if (camera == null && screenshot) {
        camera = if (photo.isVideo) AppStrings.pick("Ghi màn hình", "Screen Recording")
        else AppStrings.pick("Ảnh màn hình", "Screenshot")
    }
    return ViewerDetails(dateLine, baseName, camera, lens, format, photo.isVideo, resolution, stats, lat, lon)
}

/** A Google static map around a place, or null (no key, no network, ...). */
internal fun fetchMapImage(context: Context, lat: Double, lon: Double, w: Int, h: Int): ImageBitmap? {
    val id = context.resources.getIdentifier("google_maps_key", "string", context.packageName)
    val key = if (id == 0) "" else context.getString(id).trim()
    // No Google key: a map from OpenStreetMap, which needs none
    if (key.isEmpty() || key.startsWith("YOUR", ignoreCase = true)) return fetchOsmMap(lat, lon, w, h)
    return try {
        val url = java.net.URL(
            "https://maps.googleapis.com/maps/api/staticmap?center=$lat,$lon&zoom=15&size=${w}x$h&scale=2" +
                "&maptype=roadmap&language=" + (if (AppStrings.vietnamese) "vi" else "en") + "&key=$key"
        )
        val conn = url.openConnection() as java.net.HttpURLConnection
        conn.connectTimeout = 8000
        conn.readTimeout = 8000
        try {
            if (conn.responseCode != 200) null
            else conn.inputStream.use { BitmapFactory.decodeStream(it)?.asImageBitmap() }
        } finally {
            conn.disconnect()
        }
    } catch (e: Throwable) {
        null
    }
}

/** A map around a place built from OpenStreetMap tiles (no key needed), with its required credit. */
private fun fetchOsmMap(lat: Double, lon: Double, w: Int, h: Int): ImageBitmap? {
    return try {
        val z = 16
        val n = (1 shl z).toDouble()
        val px = (lon + 180.0) / 360.0 * n * 256.0
        val rad = Math.toRadians(lat)
        val py = (1.0 - Math.log(Math.tan(rad) + 1.0 / Math.cos(rad)) / Math.PI) / 2.0 * n * 256.0
        val left = px - w / 2.0
        val top = py - h / 2.0
        val tx0 = Math.floor(left / 256.0).toInt()
        val tx1 = Math.floor((left + w) / 256.0).toInt()
        val ty0 = Math.floor(top / 256.0).toInt()
        val ty1 = Math.floor((top + h) / 256.0).toInt()
        val out = android.graphics.Bitmap.createBitmap(w, h, android.graphics.Bitmap.Config.ARGB_8888)
        val canvas = android.graphics.Canvas(out)
        canvas.drawColor(0xFFE8E8E8.toInt())
        val pool = java.util.concurrent.Executors.newFixedThreadPool(6)
        try {
            val jobs = ArrayList<java.util.concurrent.Future<*>>()
            val lock = Any()
            var got = 0
            for (ty in ty0..ty1) for (tx in tx0..tx1) {
                if (ty < 0 || ty >= n.toInt()) continue
                val wrapX = ((tx % n.toInt()) + n.toInt()) % n.toInt()
                jobs += pool.submit {
                    try {
                        val c = java.net.URL("https://tile.openstreetmap.org/$z/$wrapX/$ty.png").openConnection() as java.net.HttpURLConnection
                        c.connectTimeout = 8000
                        c.readTimeout = 8000
                        c.setRequestProperty("User-Agent", "GlassGallery/1.0 (photo viewer)")
                        try {
                            if (c.responseCode == 200) {
                                val bmp = c.inputStream.use { BitmapFactory.decodeStream(it) }
                                if (bmp != null) synchronized(lock) {
                                    canvas.drawBitmap(bmp, (tx * 256 - left).toFloat(), (ty * 256 - top).toFloat(), null)
                                    got++
                                }
                            }
                        } finally {
                            c.disconnect()
                        }
                    } catch (e: Throwable) {
                    }
                }
            }
            jobs.forEach { try { it.get() } catch (e: Throwable) { } }
            if (got == 0) return null
        } finally {
            pool.shutdown()
        }
        val p = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
        p.textSize = h * 0.045f
        val credit = "© OpenStreetMap"
        val tw = p.measureText(credit)
        p.color = 0xB3FFFFFF.toInt()
        canvas.drawRect(w - tw - 12f, h - p.textSize - 8f, w.toFloat(), h.toFloat(), p)
        p.color = 0xFF333333.toInt()
        canvas.drawText(credit, w - tw - 6f, h - 6f, p)
        out.asImageBitmap()
    } catch (e: Throwable) {
        null
    }
}

/**
 * An iPhone lens: which of its cameras took the picture (from the real focal length, e.g. 1.54 mm is
 * the ultra wide of an iPhone 11), then the 35 mm equivalent and the aperture.
 */
private fun appleLens(ex: androidx.exifinterface.media.ExifInterface, lensModel: String): String? {
    val mm = Regex("""(\d+(?:\.\d+)?)\s*mm""").find(lensModel)?.groupValues?.get(1)?.toDoubleOrNull()
        ?: ex.getAttributeDouble(androidx.exifinterface.media.ExifInterface.TAG_FOCAL_LENGTH, 0.0)
    val equiv = ex.getAttributeInt(androidx.exifinterface.media.ExifInterface.TAG_FOCAL_LENGTH_IN_35MM_FILM, 0)
    val fn = ex.getAttributeDouble(androidx.exifinterface.media.ExifInterface.TAG_F_NUMBER, 0.0)
    if (mm <= 0.0 && equiv <= 0 && lensModel.isEmpty()) return null
    val front = lensModel.contains("front", true)
    val ultra: Boolean
    val tele: Boolean
    if (equiv > 0) {
        ultra = equiv <= 20
        tele = equiv > 40
    } else {
        ultra = mm in 0.1..3.0
        tele = mm >= 5.98 && !(mm > 6.7 && mm < 6.9)
    }
    val name = when {
        front -> AppStrings.pick("Camera trước", "Front camera")
        ultra -> AppStrings.pick("Camera cực rộng", "Ultra Wide camera")
        tele -> AppStrings.pick("Camera chụp xa", "Telephoto camera")
        else -> AppStrings.pick("Camera rộng", "Wide camera")
    }
    fun fmt(v: Double): String = "%.2f".format(java.util.Locale.ROOT, v).trimEnd('0').trimEnd('.')
    val length = if (equiv > 0) "$equiv mm" else if (mm > 0.0) fmt(mm) + " mm" else ""
    var aperture = if (fn > 0.0) "\u0192" + fmt(fn) else ""
    if (AppStrings.vietnamese) aperture = aperture.replace('.', ',')
    return listOf(name + if (length.isNotEmpty() || aperture.isNotEmpty()) " \u2014" else "", length, aperture)
        .filter { it.isNotEmpty() }.joinToString(" ")
}

internal fun viewerTime(millis: Long): String {
    val c = Calendar.getInstance().apply { timeInMillis = millis }
    return "%02d:%02d".format(c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE))
}

/** The place name from the photo's EXIF position, or null when it has none. */
internal fun photoPlace(context: Context, photo: Photo): String? = try {
    val ll = context.contentResolver.openInputStream(photo.uri)?.use {
        val arr = FloatArray(2)
        if (android.media.ExifInterface(it).getLatLong(arr)) arr else null
    }
    if (ll == null) null else {
        @Suppress("DEPRECATION")
        val a = android.location.Geocoder(context).getFromLocation(ll[0].toDouble(), ll[1].toDouble(), 1)?.firstOrNull()
        a?.subLocality ?: a?.locality ?: a?.subAdminArea ?: a?.adminArea ?: a?.countryName
    }
} catch (e: Throwable) { null }


/** The picture at (nearly) its full resolution, at most 4096 px on the long side. */
internal fun loadFullImage(context: Context, photo: Photo, maxEdge: Int = 4096): ImageBitmap? = try {
    if (photo.isVideo) throw IllegalStateException()
    if (Build.VERSION.SDK_INT < 28) throw IllegalStateException()
    val src = ImageDecoder.createSource(context.contentResolver, photo.uri)
    ImageDecoder.decodeBitmap(src) { dec, info, _ ->
        // Hardware bitmap: uploaded to the GPU here, not on the UI thread when first drawn
        dec.allocator = ImageDecoder.ALLOCATOR_HARDWARE
        val m = max(info.size.width, info.size.height)
        if (m > maxEdge) {
            val k = maxEdge.toFloat() / m
            dec.setTargetSize(
                (info.size.width * k).roundToInt().coerceAtLeast(1),
                (info.size.height * k).roundToInt().coerceAtLeast(1)
            )
        }
    }.asImageBitmap()
} catch (e: Throwable) {
    try { loadThumbnailBasic(context, photo, if (photo.isVideo) 1280 else 2048)?.asImageBitmap() } catch (e2: Throwable) { null }
}


/** What the held photo's menu entries do so far: copy and share work, the rest come later. */
private fun holdAction(context: Context, photo: Photo, action: Int) {
    try {
        when (action) {
            HOLD_COPY -> {
                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                cm.setPrimaryClip(android.content.ClipData.newUri(context.contentResolver, "media", photo.uri))
            }
            HOLD_SHARE -> {
                val send = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                    type = if (photo.isVideo) "video/*" else "image/*"
                    putExtra(android.content.Intent.EXTRA_STREAM, photo.uri)
                    clipData = android.content.ClipData.newRawUri("", photo.uri)
                    addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(android.content.Intent.createChooser(send, null).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK))
            }
        }
    } catch (_: Throwable) {
    }
}


/** What the "more" menu of the viewer does: copy and duplicate work, hide and add come later. */
internal fun viewerMenuAction(context: Context, photo: Photo, action: Int) {
    when (action) {
        HOLD_COPY -> holdAction(context, photo, HOLD_COPY)
        HOLD_SAVE_VIDEO -> kotlinx.coroutines.MainScope().launch {
            val folder = withContext(Dispatchers.IO) { saveMotionAsVideo(context, photo) }
            if (folder != null) PhotoLibraryState.refreshTick++
            android.widget.Toast.makeText(
                context,
                if (folder != null) AppStrings.pick("Đã lưu video vào $folder", "Video saved to $folder")
                else AppStrings.pick("Không lưu được video", "Could not save the video"),
                android.widget.Toast.LENGTH_SHORT
            ).show()
        }
        HOLD_DUPLICATE -> kotlinx.coroutines.MainScope().launch {
            val ok = withContext(Dispatchers.IO) { duplicateMedia(context, photo) }
            if (ok) PhotoLibraryState.refreshTick++
            android.widget.Toast.makeText(
                context,
                if (ok) AppStrings.pick("Đã nhân bản", "Duplicated") else AppStrings.pick("Không nhân bản được", "Could not duplicate"),
                android.widget.Toast.LENGTH_SHORT
            ).show()
        }
    }
}


/**
 * Writes the moving part of a Live / Motion Photo as a video of its own, next to the picture when
 * the folder may hold videos. Returns the folder, or null when it could not be done.
 */
private fun saveMotionAsVideo(context: Context, photo: Photo): String? {
    return try {
        val cr = context.contentResolver
        // iPhone: the clip is a file of its own; others: it sits at the end of the picture's file
        val live = LivePhotos.videoFor(photo)
        val source = live?.uri ?: MotionPhotos.extract(context, photo)?.let { android.net.Uri.fromFile(it) } ?: return null
        var name: String? = null
        var taken = 0L
        var rel: String? = null
        val proj = if (Build.VERSION.SDK_INT >= 29) arrayOf("_display_name", "datetaken", "relative_path")
        else arrayOf("_display_name", "datetaken")
        cr.query(photo.uri, proj, null, null, null)?.use { c ->
            if (c.moveToFirst()) {
                name = c.getString(0)
                taken = c.getLong(1)
                if (Build.VERSION.SDK_INT >= 29) rel = c.getString(2)
            }
        }
        val mime = live?.let { cr.getType(it.uri) } ?: "video/mp4"
        val ext = if (mime == "video/quicktime") "mov" else "mp4"
        // Not the picture's own name: a video with the same name would be taken for its Live clip
        val fileName = (name ?: "video").substringBeforeLast('.') + "_video." + ext
        val folder = rel?.takeIf { it.startsWith("DCIM/") || it.startsWith("Pictures/") || it.startsWith("Movies/") } ?: "Movies/"
        val values = android.content.ContentValues().apply {
            put("_display_name", fileName)
            put("mime_type", mime)
            if (taken > 0) put("datetaken", taken)
            if (Build.VERSION.SDK_INT >= 29) {
                put("relative_path", folder)
                put("is_pending", 1)
            }
        }
        val dest = cr.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values) ?: return null
        var ok = false
        try {
            cr.openInputStream(source)?.use { i -> cr.openOutputStream(dest)?.use { o -> i.copyTo(o); ok = true } }
        } finally {
            if (!ok) cr.delete(dest, null, null)
        }
        if (!ok) return null
        if (Build.VERSION.SDK_INT >= 29) {
            cr.update(dest, android.content.ContentValues().apply { put("is_pending", 0) }, null, null)
            folder.trimEnd('/')
        } else {
            "Movies"
        }
    } catch (_: Throwable) {
        null
    }
}

/** Makes an exact copy of the photo or video next to the original, named Copy_<old name>. */
private fun duplicateMedia(context: Context, photo: Photo): Boolean {
    return try {
        val cr = context.contentResolver
        val base = if (photo.isVideo) MediaStore.Video.Media.EXTERNAL_CONTENT_URI else MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        var name: String? = null
        var mime: String? = null
        var taken = 0L
        var rel: String? = null
        val proj = if (Build.VERSION.SDK_INT >= 29)
            arrayOf("_display_name", "mime_type", "datetaken", "relative_path")
        else arrayOf("_display_name", "mime_type", "datetaken")
        cr.query(photo.uri, proj, null, null, null)?.use { c ->
            if (c.moveToFirst()) {
                name = c.getString(0)
                mime = c.getString(1)
                taken = c.getLong(2)
                if (Build.VERSION.SDK_INT >= 29) rel = c.getString(3)
            }
        }
        val oldName = name ?: return false
        val values = android.content.ContentValues().apply {
            put("_display_name", "Copy_$oldName")
            mime?.let { put("mime_type", it) }
            if (taken > 0) put("datetaken", taken)
            if (Build.VERSION.SDK_INT >= 29) {
                rel?.let { put("relative_path", it) }
                put("is_pending", 1)
            }
        }
        val dest = cr.insert(base, values) ?: return false
        val input = cr.openInputStream(photo.uri)
        val output = cr.openOutputStream(dest)
        if (input == null || output == null) {
            input?.close(); output?.close()
            cr.delete(dest, null, null)
            return false
        }
        input.use { i -> output.use { o -> i.copyTo(o) } }
        if (Build.VERSION.SDK_INT >= 29) {
            cr.update(dest, android.content.ContentValues().apply { put("is_pending", 0) }, null, null)
        }
        true
    } catch (_: Throwable) {
        false
    }
}

/** Starts Android's own drag and drop with the photo, so it can be dropped into another app. */
private fun startPhotoDrag(
    view: android.view.View, photo: Photo, img: ImageBitmap?, w: Float, h: Float,
    count: () -> Int, keep: (android.view.View.DragShadowBuilder) -> Unit
): FloatArray? {
    return try {
        // Always a square the size of a 5 per row photo, whatever the level it was held at
        val side = (view.width / 5f).roundToInt().coerceAtLeast(1)
        val sw = side
        val sh = side
        val bmp = try {
            img?.asAndroidBitmap()?.copy(Bitmap.Config.ARGB_8888, false)
        } catch (_: Throwable) {
            null
        }
        val shadow = object : android.view.View.DragShadowBuilder() {
            override fun onProvideShadowMetrics(size: android.graphics.Point, touch: android.graphics.Point) {
                size.set(sw, sh)
                touch.set(sw / 2, sh / 2)
            }

            override fun onDrawShadow(canvas: android.graphics.Canvas) {
                if (bmp != null) {
                    // centre-crop to the shadow's shape
                    val s = max(sw.toFloat() / bmp.width, sh.toFloat() / bmp.height)
                    val cw = sw / s
                    val ch = sh / s
                    val src = android.graphics.Rect(
                        ((bmp.width - cw) / 2).toInt(), ((bmp.height - ch) / 2).toInt(),
                        ((bmp.width + cw) / 2).toInt(), ((bmp.height + ch) / 2).toInt()
                    )
                    canvas.drawBitmap(bmp, src, android.graphics.Rect(0, 0, sw, sh), null)
                }
                // How many photos are in hand: a blue circle in the top right corner
                val n = count()
                if (n >= 2) {
                    val r = sw * 0.17f
                    val cx = sw - r - sw * 0.02f
                    val cy = r + sw * 0.02f
                    val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
                    paint.color = 0xFF0A84FF.toInt()
                    canvas.drawCircle(cx, cy, r, paint)
                    paint.color = android.graphics.Color.WHITE
                    paint.textAlign = android.graphics.Paint.Align.CENTER
                    paint.textSize = r * 1.15f
                    paint.isFakeBoldText = true
                    val fm = paint.fontMetrics
                    canvas.drawText(n.toString(), cx, cy - (fm.ascent + fm.descent) / 2f, paint)
                }
            }
        }
        val clip = android.content.ClipData.newUri(view.context.contentResolver, "media", photo.uri)
        val ok = view.startDragAndDrop(
            clip, shadow, null,
            android.view.View.DRAG_FLAG_GLOBAL or android.view.View.DRAG_FLAG_GLOBAL_URI_READ
        )
        if (ok) keep(shadow)
        if (ok) floatArrayOf(sw.toFloat(), sh.toFloat()) else null
    } catch (_: Throwable) {
        null
    }
}
