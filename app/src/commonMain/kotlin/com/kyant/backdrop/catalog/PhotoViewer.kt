package com.kyant.backdrop.catalog

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateDecay
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.paint
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontSynthesis
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.catalog.components.LiquidButton
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/** One photo or video as the viewer needs to know it. */
class ViewerItem(
    /** Width / height. */
    val aspect: Float,
    /** e.g. "14 tháng 12" or "Ngày 14 tháng 12, 2024". */
    val dateText: String,
    /** e.g. "08:16". */
    val timeText: String,
    val isVideo: Boolean
)

/** A video player the viewer can drive (the platform provides it). */
interface ViewerVideo {
    val playing: Boolean
    /** True once a picture of the video is on screen (until then the still image is shown). */
    val hasFrame: Boolean
    val positionMs: Long
    val durationMs: Long
    fun play()
    fun pause()
    fun seekTo(ms: Long)
    fun release()

    @Composable
    fun Content(modifier: Modifier)
}

/** What the viewer needs to open the library at one photo (filled in by the photo grid). */
class ViewerRequest(
    val index: Int,
    val count: Int,
    /** The photo's cell in the grid: x, y, width, height in px. */
    val cell: FloatArray,
    /** Corner radius (dp) of the cell. */
    val cornerDp: Float,
    /** Strength (0..1) of the dimming that was behind the photo when it opened from a hold. */
    val startDim: Float = 0f,
    val item: (Int) -> ViewerItem,
    /** A quick picture (the grid's thumbnail); read while drawing. */
    val image: (Int) -> ImageBitmap?,
    /** A small picture for the strip under the photo; read while drawing. */
    val thumb: (Int) -> ImageBitmap?,
    val ensureThumb: suspend (Int) -> Unit,
    /** The picture at full resolution. */
    val full: suspend (Int) -> ImageBitmap?,
    /** Where it was taken (from EXIF), or null. */
    val place: suspend (Int) -> String?,
    /** The grid cell of a photo while it is on screen, else null (x, y, w, h in px). */
    val cellOf: (Int) -> FloatArray?,
    val video: (Int) -> ViewerVideo?,
    /** Short physical vibration, strength 0..100. */
    val haptic: (Float) -> Unit
)

private fun two(n: Long) = if (n < 10) "0$n" else n.toString()

/** 03:25,48 (minutes:seconds,hundredths); with hours 1:05 (hours:minutes). */
private fun clock(ms: Long): String {
    val v = ms.coerceAtLeast(0)
    val s = v / 1000
    val h = s / 3600
    val m = (s % 3600) / 60
    val sec = s % 60
    return if (h > 0) "$h:${two(m)}" else "${two(m)}:${two(sec)},${two((v % 1000) / 10)}"
}

/**
 * Full-screen viewer: the tapped photo grows from its cell to fit the screen on a white (or black)
 * page, with glass buttons and a strip of every photo around it. Swipe sideways for the next
 * photo, drag down to leave; a video has a play / scrub bar.
 */
@Composable
fun PhotoViewerOverlay(controller: PhotoGridController) {
    val req = controller.viewer ?: return
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    var t by remember(req) { mutableFloatStateOf(0f) }
    var closing by remember(req) { mutableStateOf(false) }
    var index by remember(req) { mutableIntStateOf(req.index) }
    var pageOff by remember(req) { mutableFloatStateOf(0f) }
    // Drag-down / back gesture: the photo follows, shrinks, the page fades
    var dX by remember(req) { mutableFloatStateOf(0f) }
    var dY by remember(req) { mutableFloatStateOf(0f) }
    var dScale by remember(req) { mutableFloatStateOf(1f) }
    var dP by remember(req) { mutableFloatStateOf(0f) }
    var busy by remember(req) { mutableStateOf(false) }
    val pageJob = remember(req) { arrayOfNulls<Job>(1) }
    val pageDir = remember(req) { IntArray(1) }
    var closeCell by remember(req) { mutableStateOf<FloatArray?>(null) }
    val ease = remember(
        DockSettings.pinchCurveX1, DockSettings.pinchCurveY1, DockSettings.pinchCurveX2, DockSettings.pinchCurveY2
    ) {
        CubicBezierEasing(
            DockSettings.pinchCurveX1 / 100f, DockSettings.pinchCurveY1 / 100f,
            DockSettings.pinchCurveX2 / 100f, DockSettings.pinchCurveY2 / 100f
        )
    }
    val openMs = DockSettings.viewerOpenMs.toInt().coerceAtLeast(60)
    LaunchedEffect(req) {
        animate(0f, 1f, animationSpec = tween(openMs, easing = ease)) { v, _ -> t = v }
    }

    // Zoomed in: black page, no buttons. Tap to come back.
    var zoom by remember(req) { mutableFloatStateOf(1f) }
    var panX by remember(req) { mutableFloatStateOf(0f) }
    var panY by remember(req) { mutableFloatStateOf(0f) }
    var immersive by remember(req) { mutableStateOf(false) }
    var im by remember(req) { mutableFloatStateOf(0f) }
    var box by remember(req) { mutableStateOf(IntSize.Zero) }
    LaunchedEffect(immersive) {
        val from = im
        val to = if (immersive) 1f else 0f
        val z0 = zoom; val px0 = panX; val py0 = panY
        animate(0f, 1f, animationSpec = tween(260, easing = ease)) { v, _ ->
            im = from + (to - from) * v
            if (!immersive) {
                zoom = 1f + (z0 - 1f) * (1f - v)
                panX = px0 * (1f - v); panY = py0 * (1f - v)
            }
        }
    }

    // Per-photo data
    val fulls = remember(req) { mutableStateMapOf<Int, ImageBitmap>() }
    var place by remember(req) { mutableStateOf<String?>(null) }
    val players = remember(req) { HashMap<Int, ViewerVideo>() }
    var settled by remember(req) { mutableIntStateOf(req.index) }
    LaunchedEffect(index) {
        if (settled != index) { kotlinx.coroutines.delay(200); settled = index }
    }
    LaunchedEffect(index) {
        controller.viewerIndex = index
        for (k in fulls.keys.toList()) if (abs(k - index) > 1) fulls.remove(k)
        for (k in players.keys.toList()) if (k != index) players.remove(k)?.release()
        launch { req.ensureThumb(index) }
        // Browsing fast: wait until the photo stays before loading it in full
        if (index != req.index) kotlinx.coroutines.delay(150)
        if (!fulls.containsKey(index)) launch { req.full(index)?.let { fulls[index] = it } }
        place = null
        place = req.place(index)
    }
    DisposableEffect(req) { onDispose { for (v in players.values) v.release(); players.clear() } }
    val curItem = req.item(index)
    val video: ViewerVideo? =
        if (curItem.isVideo && settled == index) (players[index] ?: req.video(index)?.also { players[index] = it }) else null

    // A little vibration each time another photo comes to the front

    val dark = isSystemInDarkTheme()
    // Light page: dark status bar icons, otherwise they vanish into the white
    SideEffect { SystemBars.override = if (closing) null else (dark || im >= 0.5f) }
    DisposableEffect(Unit) { onDispose { SystemBars.override = null } }
    val bgBase = if (dark) Color.Black else Color.White
    val bg = lerp(bgBase, Color.Black, im)
    val fg = if (dark) Color.White else Color.Black
    val pageBackdrop = rememberLayerBackdrop()
    val btn = DockSettings.viewerButtonDp
    val stripH = DockSettings.viewerStripHeightDp
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val gray = (if (dark) DockSettings.viewerDarkGray else DockSettings.viewerLightGray) / 100f
    val surface = Color(gray, gray, gray, (1f - DockSettings.viewerTransparencyPercent / 100f) * 0.8f)
    val iconSize = (btn * 0.48f).dp

    // ---- geometry (px) ----
    val gapPx = with(density) { 24.dp.toPx() }
    val topPx = with(density) { topInset.toPx() + btn.dp.toPx() + 8.dp.toPx() + 16.dp.toPx() }
    val bottomPx = with(density) {
        bottomInset.toPx() + 16.dp.toPx() + btn.dp.toPx() + 10.dp.toPx() + stripH.dp.toPx() + 12.dp.toPx() +
            (if (curItem.isVideo) 8.dp.toPx() + btn.dp.toPx() else 0f)
    }
    val radiusPx = with(density) { DockSettings.viewerRadiusDp.dp.toPx() }
    val cornerPx = with(density) { req.cornerDp.dp.toPx() }
    val fitTmp = remember { FloatArray(4) }
    val bandTmp = remember { FloatArray(4) }

    fun aspectOf(i: Int): Float {
        val img = fulls[i] ?: req.image(i)
        val a = if (img != null && img.height > 0) img.width.toFloat() / img.height else req.item(i).aspect
        return a.coerceIn(0.05f, 20f)
    }

    /** Where a picture rests (x, y, w, h, corner), before any drag, zoom or page offset. */
    fun restRect(a: Float, w: Float, h: Float, out: FloatArray) {
        // Portrait phone: only pictures taller than 9:16 are shrunk and rounded; landscape phone:
        // only those wider than 16:9
        val long = if (w <= h) a <= 9f / 16f else a >= 16f / 9f
        fitRect(a, 0f, 0f, w, h, fitTmp)
        fitRect(a, 0f, topPx, w, (h - topPx - bottomPx).coerceAtLeast(1f), bandTmp)
        val base = if (long) bandTmp else fitTmp
        val baseR = if (long) radiusPx else 0f
        out[0] = base[0] + (fitTmp[0] - base[0]) * im
        out[1] = base[1] + (fitTmp[1] - base[1]) * im
        out[2] = base[2] + (fitTmp[2] - base[2]) * im
        out[3] = base[3] + (fitTmp[3] - base[3]) * im
        out[4] = baseR * (1f - im)
    }

    /** Where page i is drawn right now (x, y, w, h, corner), with open / close, drag, zoom, paging. */
    fun pageRect(i: Int, w: Float, h: Float, out: FloatArray) {
        restRect(aspectOf(i), w, h, out)
        var x = out[0]; var y = out[1]; var rw = out[2]; var rh = out[3]; var r = out[4]
        if (i == index) {
            if (dScale != 1f || dX != 0f || dY != 0f) {
                val cx = x + rw / 2f + dX
                val cy = y + rh / 2f + dY
                rw *= dScale; rh *= dScale
                x = cx - rw / 2f; y = cy - rh / 2f
            }
            if (zoom > 1f) {
                val mx = x + rw / 2f; val my = y + rh / 2f
                rw *= zoom; rh *= zoom
                x = mx + panX - rw / 2f; y = my + panY - rh / 2f
            }
            if (t < 1f) {
                val c = if (closing) (closeCell ?: floatArrayOf(w / 2f - 1f, h / 2f - 1f, 2f, 2f)) else req.cell
                x = c[0] + (x - c[0]) * t
                y = c[1] + (y - c[1]) * t
                rw = c[2] + (rw - c[2]) * t
                rh = c[3] + (rh - c[3]) * t
                r = cornerPx * (1f - t) + r * t
            }
        }
        x += (i - index) * (w + gapPx) + pageOff
        out[0] = x; out[1] = y; out[2] = rw; out[3] = rh; out[4] = r
    }

    fun close() {
        if (closing) return
        closing = true
        closeCell = req.cellOf(index)
        scope.launch {
            animate(t, 0f, animationSpec = tween(openMs, easing = ease)) { v, _ -> t = v }
            controller.viewer = null
            controller.viewerIndex = -1
        }
    }

    // Back button / back gesture
    SideEffect {
        controller.viewerBackProgress = { p, fromLeft ->
            if (!closing && !busy) {
                dScale = 1f - 0.25f * p
                dX = (if (fromLeft) 1f else -1f) * p * with(density) { 28.dp.toPx() }
                dY = p * with(density) { 20.dp.toPx() }
                dP = p * 0.6f
            }
        }
        controller.viewerBackCancel = {
            if (!closing) {
                val x0 = dX; val y0 = dY; val s0 = dScale; val p0 = dP
                scope.launch {
                    animate(1f, 0f, animationSpec = tween(220, easing = ease)) { v, _ ->
                        dX = x0 * v; dY = y0 * v; dScale = 1f + (s0 - 1f) * v; dP = p0 * v
                    }
                }
            }
        }
        controller.viewerBackCommit = { close() }
    }

    /** Settles the pages after a sideways drag: to the next / previous photo, or back. */
    fun endPage(vx: Float, w: Float) {
        val thr = w * DockSettings.viewerSwipePercent / 100f
        val vthr = with(density) { 700.dp.toPx() }
        val dir = when {
            (pageOff < -thr || vx < -vthr) && index < req.count - 1 -> 1
            (pageOff > thr || vx > vthr) && index > 0 -> -1
            else -> 0
        }
        pageDir[0] = dir
        pageJob[0] = scope.launch {
            val from = pageOff
            val to = -dir * (w + gapPx)
            animate(from, to, animationSpec = tween(260, easing = ease)) { v, _ -> pageOff = v }
            if (dir != 0) {
                index += dir
                pageOff = 0f
            }
            pageDir[0] = 0
        }
    }

    /** After a drag down: leave, or come back. */
    fun endDismiss(vy: Float) {
        val far = with(density) { DockSettings.viewerDismissDp.dp.toPx() }
        val fast = with(density) { 1100.dp.toPx() }
        if (dY > far || vy > fast) {
            close()
        } else {
            busy = true
            val x0 = dX; val y0 = dY; val s0 = dScale; val p0 = dP
            scope.launch {
                animate(1f, 0f, animationSpec = spring(dampingRatio = 0.8f, stiffness = 380f)) { v, _ ->
                    dX = x0 * v; dY = y0 * v; dScale = 1f + (s0 - 1f) * v; dP = p0 * v
                }
                busy = false
            }
        }
    }

    fun applyTransform(c: Offset, pan: Offset, zm: Float, w: Float, h: Float) {
        val a = aspectOf(index)
        val fit = FloatArray(4)
        fitRect(a, 0f, 0f, w, h, fit)
        val z0 = zoom
        val z1 = (z0 * zm).coerceIn(1f, 8f)
        val cxs = w / 2f; val cys = h / 2f
        val nx = c.x + pan.x - cxs - (c.x - cxs - panX) * z1 / z0
        val ny = c.y + pan.y - cys - (c.y - cys - panY) * z1 / z0
        val ox = (fit[2] * z1 - w) / 2f
        val oy = (fit[3] * z1 - h) / 2f
        zoom = z1
        panX = if (ox <= 0f) 0f else nx.coerceIn(-ox, ox)
        panY = if (oy <= 0f) 0f else ny.coerceIn(-oy, oy)
        if (z1 > 1.02f && !immersive) immersive = true
    }

    // Scrubbing a video
    var scrubbing by remember(req) { mutableStateOf(false) }
    var scrubFrac by remember(req) { mutableFloatStateOf(0f) }
    val scrubP by animateFloatAsState(if (scrubbing) 1f else 0f, tween(220))

    val openAlpha = ((t - 0.35f) / 0.65f).coerceIn(0f, 1f)
    val fadeDrag = 1f - (dP * 4f).coerceIn(0f, 1f)
    val chromeAlpha = openAlpha * (1f - im) * fadeDrag * (1f - scrubP)
    val barAlpha = openAlpha * (1f - im) * fadeDrag

    @Composable
    fun Glyph(icon: ImageVector, size: Dp = iconSize, shift: Dp = 0.dp) {
        Box(
            Modifier.offset(x = shift).size(size).paint(
                rememberVectorPainter(icon), colorFilter = ColorFilter.tint(fg), contentScale = ContentScale.Fit
            )
        )
    }

    @Composable
    fun GlassButton(
        modifier: Modifier,
        onClick: () -> Unit,
        horizontalPadding: Dp = 0.dp,
        interactive: Boolean = true,
        content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit
    ) {
        LiquidButton(
            onClick = onClick,
            backdrop = pageBackdrop,
            modifier = modifier,
            isInteractive = interactive,
            surfaceColor = surface,
            blurDp = DockSettings.viewerBlurDp,
            horizontalPadding = horizontalPadding,
            highlightAngle = DockSettings.buttonHighlightAngle,
            highlightBrightness = DockSettings.viewerHighlightBrightness / 100f,
            refraction = DockSettings.viewerRefractionPercent / 100f,
            dampingRatio = DockSettings.buttonDampingRatio,
            dragLimit = DockSettings.viewerDragLimitDp.dp,
            content = content
        )
    }

    val pageTmp = remember { FloatArray(5) }
    val videoTmp = remember { FloatArray(5) }

    Box(
        Modifier
            .fillMaxSize()
            // Nothing underneath may be touched while the viewer is open
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) awaitPointerEvent().changes.forEach { it.consume() }
                }
            }
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .layerBackdrop(pageBackdrop)
        ) {
            // The page
            Box(
                Modifier
                    .fillMaxSize()
                    .drawBehind {
                        if (req.startDim > 0f) drawRect(Color.Black.copy(alpha = req.startDim * (1f - t)))
                        drawRect(bg.copy(alpha = t * (1f - dP)))
                    }
            )
            // The playing video (the still picture takes over again when it is not on show)
            if (video != null) {
                androidx.compose.runtime.key(index) { video.Content(
                    Modifier.layout { m, c ->
                        pageRect(index, c.maxWidth.toFloat(), c.maxHeight.toFloat(), videoTmp)
                        val w = videoTmp[2].roundToInt().coerceAtLeast(1)
                        val h = videoTmp[3].roundToInt().coerceAtLeast(1)
                        val p = m.measure(Constraints.fixed(w, h))
                        val rr = videoTmp[4]
                        layout(c.maxWidth, c.maxHeight) {
                            p.placeWithLayer(videoTmp[0].roundToInt(), videoTmp[1].roundToInt()) {
                                shape = RoundedCornerShape(rr)
                                clip = rr > 0f
                            }
                        }
                    }
                ) }
            }
            // The photos, and the touches on them
            Box(
                Modifier
                    .fillMaxSize()
                    .onSizeChanged { box = it }
                    .pointerInput(req) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            if (closing || t < 1f || busy) return@awaitEachGesture
                            val w = size.width.toFloat()
                            val h = size.height.toFloat()
                            // Grabbing the photos while they are still settling: carry on from there
                            pageJob[0]?.let { job ->
                                if (job.isActive) {
                                    job.cancel()
                                    val d = pageDir[0]
                                    if (d != 0) {
                                        index += d
                                        pageOff += d * (w + gapPx)
                                    }
                                    pageDir[0] = 0
                                }
                            }
                            val pageBase = pageOff
                            val slop = viewConfiguration.touchSlop
                            val tracker = VelocityTracker()
                            tracker.addPosition(down.uptimeMillis, down.position)
                            var mode = 0 // 0 undecided, 1 sideways, 2 down, 3 zoom / pan, 4 ignore
                            var total = Offset.Zero
                            var px = 0f
                            var py = 0f
                            while (true) {
                                val ev = awaitPointerEvent()
                                val pressed = ev.changes.count { it.pressed }
                                if (pressed == 0) break
                                if (pressed >= 2 && mode != 3) {
                                    // A second finger: pinch. Undo what the first one was doing.
                                    pageOff = 0f
                                    dX = 0f; dY = 0f; dScale = 1f; dP = 0f
                                    mode = 3
                                }
                                if (mode == 3 && pressed >= 2) {
                                    val z = ev.calculateZoom()
                                    val pan = ev.calculatePan()
                                    val c = ev.calculateCentroid(useCurrent = true)
                                    if (z != 1f || pan != Offset.Zero) {
                                        applyTransform(c, pan, z, w, h)
                                        ev.changes.forEach { if (it.positionChanged()) it.consume() }
                                    }
                                    continue
                                }
                                val ch = ev.changes.firstOrNull { it.pressed } ?: continue
                                tracker.addPosition(ch.uptimeMillis, ch.position)
                                val delta = ch.position - ch.previousPosition
                                if (mode == 0) {
                                    total += delta
                                    if (total.getDistance() > slop) {
                                        mode = if (zoom > 1.02f) 3
                                        else if (abs(total.x) > abs(total.y)) 1
                                        else if (total.y > 0f) 2 else 4
                                        px = total.x
                                        py = total.y
                                    } else continue
                                } else {
                                    px += delta.x
                                    py += delta.y
                                }
                                when (mode) {
                                    1 -> {
                                        val target = pageBase + px
                                        val atEdge = (index == 0 && target > 0f) || (index == req.count - 1 && target < 0f)
                                        pageOff = if (atEdge) target * 0.35f else target
                                        ch.consume()
                                    }
                                    2 -> {
                                        dX = px
                                        dY = if (py < 0f) py * 0.3f else py
                                        val far = with(density) { DockSettings.viewerDismissDp.dp.toPx() } * 1.6f
                                        dP = (dY / far).coerceIn(0f, 1f)
                                        dScale = 1f - 0.4f * dP
                                        ch.consume()
                                    }
                                    3 -> {
                                        applyTransform(ch.position, delta, 1f, w, h)
                                        ch.consume()
                                    }
                                }
                            }
                            when (mode) {
                                1 -> endPage(tracker.calculateVelocity().x, w)
                                2 -> endDismiss(tracker.calculateVelocity().y)
                            }
                        }
                    }
                    .pointerInput(req) {
                        detectTapGestures(
                            onTap = { if (!closing && t >= 1f && !busy) immersive = !immersive },
                            onDoubleTap = { p ->
                                if (closing || t < 1f || busy) return@detectTapGestures
                                if (immersive) {
                                    immersive = false
                                } else {
                                    immersive = true
                                    val fit = FloatArray(4)
                                    fitRect(aspectOf(index), 0f, 0f, size.width.toFloat(), size.height.toFloat(), fit)
                                    val cxs = size.width / 2f; val cys = size.height / 2f
                                    scope.launch {
                                        animate(0f, 1f, animationSpec = tween(260, easing = ease)) { v, _ ->
                                            val z = 1f + 1.5f * v
                                            val ox = (fit[2] * z - size.width) / 2f
                                            val oy = (fit[3] * z - size.height) / 2f
                                            zoom = z
                                            val px = (p.x - cxs) * (1f - z)
                                            val py = (p.y - cys) * (1f - z)
                                            panX = if (ox <= 0f) 0f else px.coerceIn(-ox, ox)
                                            panY = if (oy <= 0f) 0f else py.coerceIn(-oy, oy)
                                        }
                                    }
                                }
                            }
                        )
                    }
                    .drawBehind {
                        val sw0 = size.width
                        val sh0 = size.height
                        val videoShown = video != null && video.hasFrame
                        for (i in index - 1..index + 1) {
                            if (i < 0 || i >= req.count) continue
                            if (i != index && t < 1f) continue
                            if (i == index && videoShown) continue
                            val img = fulls[i] ?: req.image(i) ?: continue
                            pageRect(i, sw0, sh0, pageTmp)
                            val x = pageTmp[0]; val y = pageTmp[1]; val w = pageTmp[2]; val h = pageTmp[3]; val r = pageTmp[4]
                            if (w < 1f || h < 1f || x > sw0 || x + w < 0f) continue
                            val scale = max(w / img.width, h / img.height)
                            val sw = (w / scale).roundToInt().coerceIn(1, img.width)
                            val sh = (h / scale).roundToInt().coerceIn(1, img.height)
                            val src = IntOffset((img.width - sw) / 2, (img.height - sh) / 2)
                            val dst = IntOffset(x.roundToInt(), y.roundToInt())
                            val dstSize = IntSize(w.roundToInt().coerceAtLeast(1), h.roundToInt().coerceAtLeast(1))
                            if (r > 0.5f) {
                                val path = Path().apply { addRoundRect(RoundRect(x, y, x + w, y + h, CornerRadius(r))) }
                                clipPath(path) {
                                    if (img.hasAlpha) drawRect(bg, Offset(x, y), androidx.compose.ui.geometry.Size(w, h))
                                    drawImage(img, src, IntSize(sw, sh), dst, dstSize, filterQuality = FilterQuality.Medium)
                                }
                            } else {
                                if (img.hasAlpha) drawRect(bg, Offset(x, y), androidx.compose.ui.geometry.Size(w, h))
                                drawImage(img, src, IntSize(sw, sh), dst, dstSize, filterQuality = FilterQuality.Medium)
                            }
                        }
                    }
            )
        }

        // Top row: back, date / place, more
        if (chromeAlpha > 0.01f) Row(
            Modifier
                .align(Alignment.TopStart)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(start = 16.dp, end = 16.dp, top = 8.dp)
                .graphicsLayer { alpha = chromeAlpha },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlassButton(Modifier.size(btn.dp), onClick = { close() }) { Glyph(ViewerBackIcon, DockSettings.viewerBackDp.dp, (-1).dp) }
            GlassButton(
                Modifier.width(DockSettings.viewerPillWidthDp.dp).height(btn.dp),
                onClick = { },
                horizontalPadding = 12.dp
            ) {
                val size1 = DockSettings.viewerLine1Size.sp
                val size2 = DockSettings.viewerLine2Size.sp
                val line1 = place ?: curItem.dateText
                val line2 = if (place != null) curItem.dateText + " " + curItem.timeText else curItem.timeText
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(DockSettings.viewerLineGapDp.dp)
                ) {
                    BasicText(
                        line1, maxLines = 1,
                        style = TextStyle(fg, size1, fontFamily = AppFonts.family(DockSettings.viewerLine1Weight.toInt()), fontSynthesis = FontSynthesis.None)
                    )
                    BasicText(
                        line2, maxLines = 1,
                        style = TextStyle(fg, size2, fontFamily = AppFonts.family(DockSettings.viewerLine2Weight.toInt()), fontSynthesis = FontSynthesis.None)
                    )
                }
            }
            GlassButton(Modifier.size(btn.dp), onClick = { /* the menu comes later */ }) { Glyph(EllipsisIcon) }
        }

        // Bottom: the strip of every photo, then share, three joined buttons, delete
        if (chromeAlpha > 0.01f) Column(
            Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(bottom = 16.dp)
                .graphicsLayer { alpha = chromeAlpha }
        ) {
            Filmstrip(
                req = req,
                index = index,
                onPick = { i ->
                    if (i != index && !closing) {
                        pageOff = 0f
                        index = i
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassButton(Modifier.size(btn.dp), onClick = { /* share comes later */ }) { Glyph(ViewerShareIcon) }
                GlassButton(
                    Modifier.width((btn * 3.1f).dp).height(btn.dp),
                    onClick = { },
                    horizontalPadding = 4.dp
                ) {
                    for (icon in listOf(ViewerHeartIcon, ViewerInfoIcon, ViewerAdjustIcon)) {
                        Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) { Glyph(icon) }
                    }
                }
                GlassButton(Modifier.size(btn.dp), onClick = { /* delete comes later */ }) { Glyph(ViewerDeleteIcon) }
            }
        }

        // A video's play / pause button and scrub bar (one glass), above the strip
        if (video != null && barAlpha > 0.01f) {
            val barBottom = bottomInset + 16.dp + btn.dp + 10.dp + stripH.dp + 8.dp
            Column(
                Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, bottom = barBottom)
                    .graphicsLayer { alpha = barAlpha }
            ) {
                val dur = video.durationMs.coerceAtLeast(1L)
                val shownPos = if (scrubbing) (scrubFrac * dur).toLong() else video.positionMs
                val tsz = DockSettings.viewerTimeSize
                val ts = TextStyle(fg, tsz.sp, fontFamily = AppFonts.family(DockSettings.viewerTimeWeight.toInt()), fontSynthesis = FontSynthesis.None)
                // One bar: the play button sits inside it and folds away while scrubbing.
                // The bar itself is fixed: it never stretches or slides.
                GlassButton(
                    Modifier.fillMaxWidth().height((btn + 30f * scrubP).dp),
                    onClick = { },
                    horizontalPadding = 6.dp,
                    interactive = false
                ) {
                    Box(
                        Modifier
                            .width((btn * DockSettings.viewerPlayWidthPercent / 100f * (1f - scrubP)).dp)
                            .height(btn.dp)
                            .align(Alignment.Bottom)
                            .graphicsLayer { alpha = 1f - scrubP }
                            .pointerInput(video) {
                                detectTapGestures { if (scrubP < 0.5f) { if (video.playing) video.pause() else video.play() } }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (scrubP < 0.98f) Glyph(if (video.playing) ViewerPauseIcon else ViewerPlayIcon, shift = DockSettings.viewerPlayShiftDp.dp)
                    }
                    val halfPx = with(density) { DockSettings.viewerScrubHalfDp.dp.toPx() }
                    val minFactor = DockSettings.viewerScrubMinPercent / 100f
                    Box(
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .padding(horizontal = 10.dp)
                            .pointerInput(video) {
                                awaitEachGesture {
                                    val down = awaitFirstDown(requireUnconsumed = false)
                                    down.consume()
                                    val wpx = size.width.toFloat().coerceAtLeast(1f)
                                    val total = video.durationMs.coerceAtLeast(1L)
                                    var frac = (video.positionMs.toFloat() / total).coerceIn(0f, 1f)
                                    var lastX = down.position.x
                                    var moved = false
                                    val wasPlaying = video.playing
                                    val slop = viewConfiguration.touchSlop
                                    while (true) {
                                        val ev = awaitPointerEvent()
                                        val ch = ev.changes.firstOrNull { it.id == down.id } ?: break
                                        if (!ch.pressed) { ch.consume(); break }
                                        if (!moved &&
                                            (abs(ch.position.x - down.position.x) > slop || abs(ch.position.y - down.position.y) > slop)
                                        ) {
                                            moved = true
                                            scrubFrac = frac
                                            scrubbing = true
                                            if (wasPlaying) video.pause()
                                        }
                                        if (moved) {
                                            // The higher the finger, the finer the steps
                                            val up = (-ch.position.y).coerceAtLeast(0f)
                                            val factor = max(minFactor, 1f / (1f + up / halfPx))
                                            frac = (frac + (ch.position.x - lastX) / wpx * factor).coerceIn(0f, 1f)
                                            scrubFrac = frac
                                            video.seekTo((frac * total).toLong())
                                            ch.consume()
                                        }
                                        lastX = ch.position.x
                                    }
                                    if (!moved) {
                                        frac = (down.position.x / wpx).coerceIn(0f, 1f)
                                        video.seekTo((frac * total).toLong())
                                    } else {
                                        scrubbing = false
                                        if (wasPlaying) video.play()
                                    }
                                }
                            }
                            .drawBehind {
                                val total = video.durationMs.coerceAtLeast(1L)
                                val frac = if (scrubbing) scrubFrac else (video.positionMs.toFloat() / total).coerceIn(0f, 1f)
                                val th = (DockSettings.viewerBarThickDp + (DockSettings.viewerBarThickScrubDp - DockSettings.viewerBarThickDp) * scrubP).dp.toPx()
                                val y = size.height - btn.dp.toPx() / 2f - th / 2f
                                // The grey track is round at both ends; the dark part is cut straight and only
                                // follows the track's curve at the very start and very end
                                val track = Path().apply { addRoundRect(RoundRect(0f, y, size.width, y + th, CornerRadius(th / 2f))) }
                                drawPath(track, fg.copy(alpha = 0.28f))
                                clipPath(track) {
                                    drawRect(
                                        fg.copy(alpha = DockSettings.viewerBarFillPercent / 100f),
                                        Offset(0f, y),
                                        androidx.compose.ui.geometry.Size(size.width * frac, th)
                                    )
                                }
                            }
                    ) {
                        // The two times sit inside the same glass, above the bar, once it has grown
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .height(30.dp)
                                .align(Alignment.TopStart)
                                .padding(horizontal = DockSettings.viewerTimeInsetDp.dp)
                                .offset(y = DockSettings.viewerTimeOffsetYDp.dp)
                                .graphicsLayer { alpha = scrubP },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            BasicText(clock(shownPos), style = ts)
                            BasicText(clock((dur - shownPos).coerceAtLeast(0L)), style = ts)
                        }
                    }
                }
            }
        }
    }
}

/** The strip of every photo: the one in front is square, the others 3:4. Drag or fling to browse. */
@Composable
private fun Filmstrip(req: ViewerRequest, index: Int, onPick: (Int) -> Unit, modifier: Modifier) {
    val h = DockSettings.viewerStripHeightDp
    val state = rememberLazyListState(initialFirstVisibleItemIndex = index)
    val scope = rememberCoroutineScope()
    val currentIndex by rememberUpdatedState(index)
    val pick by rememberUpdatedState(onPick)
    var active by remember { mutableStateOf(false) }
    var programmatic by remember { mutableStateOf(false) }
    val flingJob = remember { arrayOfNulls<Job>(1) }
    var over by remember { mutableFloatStateOf(0f) }
    val lastPicked = remember { IntArray(1) { index } }
    LaunchedEffect(index) { lastPicked[0] = index }
    /** The photo nearest the middle of the strip comes to the front right away (and ticks). */
    fun follow() {
        val info = state.layoutInfo
        val c = info.viewportSize.width / 2f
        val n = info.visibleItemsInfo.minByOrNull { abs(it.offset + it.size / 2f - c) }?.index ?: return
        if (n != lastPicked[0]) {
            lastPicked[0] = n
            if (n != currentIndex) {
                pick(n)
                req.haptic(DockSettings.viewerHapticPercent)
            }
        }
    }
    BoxWithConstraints(modifier.height(h.dp)) {
        val pad = ((maxWidth - h.dp) / 2f).coerceAtLeast(0.dp)
        LaunchedEffect(index) {
            if (!active) {
                programmatic = true
                try { state.animateScrollToItem(index) } finally { programmatic = false }
            }
        }
        LazyRow(
            state = state,
            userScrollEnabled = false,
            contentPadding = PaddingValues(horizontal = pad),
            horizontalArrangement = Arrangement.spacedBy(DockSettings.viewerStripGapDp.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val slop = viewConfiguration.touchSlop
                        val tracker = VelocityTracker()
                        tracker.addPosition(down.uptimeMillis, down.position)
                        var dragging = false
                        var moved = 0f
                        while (true) {
                            val ev = awaitPointerEvent()
                            val ch = ev.changes.firstOrNull { it.id == down.id } ?: break
                            if (!ch.pressed) break
                            tracker.addPosition(ch.uptimeMillis, ch.position)
                            val dx = ch.position.x - ch.previousPosition.x
                            if (!dragging) {
                                moved += dx
                                if (abs(moved) > slop) {
                                    dragging = true
                                    flingJob[0]?.cancel()
                                    active = true
                                }
                            }
                            if (dragging) {
                                val maxOver = 90.dp.toPx()
                                var w = -dx * DockSettings.viewerStripSensPercent / 100f
                                if (over != 0f) {
                                    // Pulling back out of the stretch first
                                    val t = over - w * 0.5f
                                    if ((over > 0f && t < 0f) || (over < 0f && t > 0f)) {
                                        over = 0f
                                        w = t / 0.5f * -1f
                                    } else {
                                        over = t
                                        w = 0f
                                    }
                                }
                                if (w != 0f) {
                                    val used = state.dispatchRawDelta(w)
                                    val rest = w - used
                                    if (abs(rest) > 0.5f) over = (over - rest * 0.5f).coerceIn(-maxOver, maxOver)
                                }
                                follow()
                                ch.consume()
                            }
                        }
                        if (dragging) {
                            val v = -tracker.calculateVelocity().x * DockSettings.viewerStripSensPercent / 100f *
                                DockSettings.viewerStripFlingPercent / 100f
                            val maxOver = 90.dp.toPx()
                            flingJob[0] = scope.launch {
                                if (over != 0f) {
                                    // Let go while stretched: spring back
                                    animate(over, 0f, animationSpec = spring(dampingRatio = 0.75f, stiffness = 300f)) { x, _ -> over = x }
                                    active = false
                                    if (DockSettings.viewerStripCenter > 0.5f) {
                                        programmatic = true
                                        try { state.animateScrollToItem(currentIndex) } finally { programmatic = false }
                                    }
                                    return@launch
                                }
                                // Coasts on: fast at first, slower and slower, then stops
                                var last = 0f
                                var edgeVel = 0f
                                androidx.compose.animation.core.AnimationState(0f, v).animateDecay(
                                    androidx.compose.animation.core.exponentialDecay<Float>(
                                        DockSettings.viewerStripFrictionPercent / 100f
                                    )
                                ) {
                                    val d = value - last
                                    last = value
                                    if (state.dispatchRawDelta(d) == 0f && d != 0f) {
                                        edgeVel = velocity
                                        cancelAnimation()
                                    }
                                    follow()
                                }
                                if (edgeVel != 0f) {
                                    // Hit the end while coasting: stretch a little, then bounce back
                                    val start = -(if (edgeVel > 0f) 1f else -1f) * min(abs(edgeVel) * 0.06f, maxOver)
                                    animate(start, 0f, animationSpec = spring(dampingRatio = 0.6f, stiffness = 250f)) { x, _ -> over = x }
                                }
                                active = false
                                if (DockSettings.viewerStripCenter > 0.5f) {
                                    // Come to rest with the front photo in the middle
                                    programmatic = true
                                    try { state.animateScrollToItem(currentIndex) } finally { programmatic = false }
                                }
                            }
                        }
                    }
                }
                .graphicsLayer { translationX = over }
        ) {
            items(req.count, key = { it }) { i ->
                val cur = i == index
                val w by androidx.compose.animation.core.animateDpAsState((if (cur) h else h * 0.75f).dp, tween(140))
                LaunchedEffect(i) { req.ensureThumb(i) }
                Box(
                    Modifier
                        .width(w)
                        .height(h.dp)
                        .graphicsLayer {
                            shape = RoundedCornerShape(4.dp)
                            clip = true
                        }
                        .drawBehind {
                            val img = req.thumb(i)
                            if (img == null) {
                                drawRect(Color.Gray.copy(alpha = 0.25f))
                            } else {
                                val scale = max(size.width / img.width, size.height / img.height)
                                val sw = (size.width / scale).roundToInt().coerceIn(1, img.width)
                                val sh = (size.height / scale).roundToInt().coerceIn(1, img.height)
                                drawImage(
                                    img,
                                    IntOffset((img.width - sw) / 2, (img.height - sh) / 2), IntSize(sw, sh),
                                    IntOffset.Zero,
                                    IntSize(size.width.roundToInt().coerceAtLeast(1), size.height.roundToInt().coerceAtLeast(1)),
                                    filterQuality = FilterQuality.Low
                                )
                            }
                        }
                        .pointerInput(i) { detectTapGestures { pick(i) } }
                )
            }
        }
    }
}

/** The biggest rectangle of this width / height ratio that fits the given area, centred in it. */
private fun fitRect(aspect: Float, x0: Float, y0: Float, w: Float, h: Float, out: FloatArray) {
    var fw = w
    var fh = fw / aspect
    if (fh > h) { fh = h; fw = fh * aspect }
    out[0] = x0 + (w - fw) / 2f; out[1] = y0 + (h - fh) / 2f; out[2] = fw; out[3] = fh
}
