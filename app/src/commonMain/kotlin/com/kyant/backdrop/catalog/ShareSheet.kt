package com.kyant.backdrop.catalog

import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Spacer
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.exponentialDecay
import androidx.compose.animation.core.spring
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.paint
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontSynthesis
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.drawPlainBackdrop
import com.kyant.backdrop.effects.blur
import androidx.compose.ui.graphics.RectangleShape
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.catalog.components.LiquidButton
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

class ShareItem(val image: ImageBitmap?, val isVideo: Boolean, val aspect: Float)

/** An app the picked photos can be sent to: [id] is how the phone names it, [icon] is a full square. */
class ShareApp(val id: String, val label: String, val icon: ImageBitmap?)

/** What the share sheet shows and whether it is up. */
object ShareSheetState {
    var open by mutableStateOf(false)
    var count by mutableIntStateOf(0)
    /** The photo that was shared; it starts picked. */
    var start by mutableIntStateOf(0)
    /** The carousel position, in photos (a fraction while it is moving). */
    var pos by mutableFloatStateOf(0f)
    /** How far the sheet is up (0..1), for the page behind it. */
    var progress by mutableFloatStateOf(0f)
    var provider: (Int) -> ShareItem? = { null }
    var picked: Set<Int> by mutableStateOf(emptySet())
    var hasLocation by mutableStateOf(false)
    /** "0:14" for a video, else null. */
    var duration: String? by mutableStateOf(null)
    /** Where the picture was on screen (x, y, w, h, corner radius, all px); null = it just appears. */
    var from: FloatArray? by mutableStateOf(null)

    /** The apps in the row under the pictures (filled in the background after the sheet opens). */
    var apps: List<ShareApp> by mutableStateOf(emptyList())
    /** Photo number -> whatever the phone side needs to send it (the library entry). */
    var target: (Int) -> Any? = { null }
    /** Set by the phone side: called when the sheet opens, with whether the shared item is a video. */
    var onShow: (Boolean) -> Unit = { }
    /** Set by the phone side: send the picked photos to this app. */
    var onApp: (ShareApp, Set<Int>) -> Unit = { _, _ -> }
    /** Set by the phone side: a round action (ACTION_COPY, ACTION_WALLPAPER) on the picked photos. */
    var onAction: (Int, Set<Int>) -> Unit = { _, _ -> }
    const val ACTION_COPY = 0
    const val ACTION_WALLPAPER = 1

    fun show(count: Int, start: Int, provider: (Int) -> ShareItem?, from: FloatArray? = null, target: (Int) -> Any? = { null }) {
        this.target = target
        this.count = count
        this.start = start
        this.pos = start.toFloat()
        this.provider = provider
        this.picked = setOf(start)
        this.hasLocation = false
        this.duration = null
        this.from = from
        backClose = false
        optionsOpen = false
        open = true
        try { onShow(provider(start)?.isVideo == true) } catch (_: Throwable) { }
    }

    /** True while it closes after a back swipe / pull: it then uses the "release" curve. */
    var backClose by mutableStateOf(false)

    /** The share options sheet that rises over the share sheet. */
    var optionsOpen by mutableStateOf(false)
    /** How far the share options sheet is up (0..1); the share sheet shrinks with it. */
    var optionsProgress by mutableFloatStateOf(0f)

    fun hide() {
        optionsOpen = false
        open = false
    }
}

/** "00:14" -> "0:14", "03:25" -> "3:25", "1:05:00" stays. */
fun shortClock(s: String): String {
    val t = s.trimStart('0')
    return when {
        t.isEmpty() -> "0:00"
        t.startsWith(":") -> "0$t"
        else -> t
    }
}

@Composable
private fun Ico(icon: ImageVector, size: androidx.compose.ui.unit.Dp, tint: Color) {
    Box(
        Modifier.size(size).paint(
            rememberVectorPainter(icon), colorFilter = ColorFilter.tint(tint), contentScale = ContentScale.Fit
        )
    )
}

/** Fades what is above [y0] away and, over [fadeH] below it, brings it back: the soft edge under the sheet's header. */
private fun DrawScope.fadeTop(y0: Float, fadeH: Float) {
    val h = maxOf(fadeH, 1f)
    drawRect(
        brush = Brush.verticalGradient(0f to Color.Transparent, 1f to Color.Black, startY = y0, endY = y0 + h),
        topLeft = Offset.Zero,
        size = Size(size.width, y0 + h),
        blendMode = BlendMode.DstIn
    )
}

/**
 * Wraps the whole app. The share sheet rises over it from the bottom (the status bar is left
 * free); the shared picture flies from where it was into the sheet and its neighbours slide in.
 */
@Composable
fun ShareSheetHost(content: @Composable BoxScope.() -> Unit) {
    val open = ShareSheetState.open
    val light = !isSystemInDarkTheme()
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    var drag by remember { mutableFloatStateOf(0f) }
    var sheetH by remember { mutableFloatStateOf(1f) }
    var root by remember { mutableStateOf(IntSize.Zero) }
    // The content under the header scrolls: [raw] is where it is (past the end = pulled over the edge)
    var raw by remember { mutableFloatStateOf(0f) }
    var contentH by remember { mutableFloatStateOf(0f) }
    val scrollJob = remember { arrayOfNulls<kotlinx.coroutines.Job>(1) }
    val posJob = remember { arrayOfNulls<kotlinx.coroutines.Job>(1) }
    val cv = if (!open && ShareSheetState.backClose) AnimCurves.shareBack else AnimCurves.shareSheet
    val p by animateFloatAsState(
        if (open) 1f else 0f,
        tween(cv.durationMs, easing = cv.easing())
    )
    SideEffect { ShareSheetState.progress = p }
    if (p <= 0.001f && (drag != 0f || raw != 0f)) { drag = 0f; raw = 0f }

    val sheetBg = if (light) Color(0xFFF2F2F7) else Color(0xFF1C1C1E)
    val fg = if (light) Color.Black else Color.White
    val sheetBackdrop = rememberLayerBackdrop()
    val contentBackdrop = rememberLayerBackdrop()
    val glass = if (light) Color.White.copy(alpha = 0.85f) else Color(0xFF3A3A3C).copy(alpha = 0.85f)

    Box(Modifier.fillMaxSize().onSizeChanged { root = it }) {
        content()
        if (p > 0.001f) {
            // A dim veil over the page; a tap on the free strip at the top closes the sheet
            Box(
                Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = p * (1f - (drag / sheetH).coerceIn(0f, 1f)) }
                    .background(Color.Black.copy(alpha = 0.3f))
                    .pointerInput(Unit) { detectTapGestures { ShareSheetState.hide() } }
            )
            Box(
                Modifier.fillMaxSize().graphicsLayer {
                    val s = 1f - (1f - DockSettings.shareOptBackScale / 100f) * ShareSheetState.optionsProgress
                    scaleX = s
                    scaleY = s
                }
            ) {
            if (open && !ShareSheetState.optionsOpen) SheetBackHandler(
                true,
                onProgress = { pr -> drag = pr * DockSettings.shareBackPull / 100f * sheetH },
                onCommit = { ShareSheetState.backClose = true; ShareSheetState.hide() },
                onCancel = {
                    val from0 = drag
                    scope.launch {
                        animate(from0, 0f, animationSpec = tween(AnimCurves.shareBack.durationMs, easing = AnimCurves.shareBack.easing())) { v, _ -> drag = v }
                    }
                }
            )

            val pad = DockSettings.sharePad.dp
            val closeSize = DockSettings.topButtonSizeDp.dp
            val sr = DockSettings.shareSheetCorner
            val count = ShareSheetState.count
            val provider = ShareSheetState.provider
            val picked = ShareSheetState.picked
            val dragY = drag * p
            val headerPx = with(density) { (pad * 2 + closeSize * 2).toPx() }
            val fadePx = with(density) { DockSettings.shareFade.dp.toPx() }
            val maxS = (contentH - sheetH).coerceAtLeast(0f)
            val scrollPx = raw.coerceIn(0f, maxS)
            val overPx = (raw - maxS).coerceIn(0f, 800f) * 0.5f
            val st = scrollPx + overPx

            fun dragBy(dy: Float) {
                scrollJob[0]?.cancel()
                var d = dy
                if (d < 0f) { // finger up: first undo a pull of the sheet, then scroll
                    if (drag > 0f) { val u = minOf(drag, -d); drag -= u; d += u }
                    if (d < 0f) raw = (raw - d).coerceAtMost(maxS + 800f)
                } else if (d > 0f) {
                    if (raw > 0f) { val u = minOf(raw, d); raw -= u; d -= u }
                    if (d > 0f) drag += d
                }
            }
            fun endDrag(v: Float) {
                if (drag > 0f) {
                    if (drag > sheetH * 0.25f) { ShareSheetState.backClose = true; ShareSheetState.hide() }
                    else {
                        val from = drag
                        scope.launch { animate(from, 0f, animationSpec = tween(200)) { x, _ -> drag = x } }
                    }
                    return
                }
                scrollJob[0]?.cancel()
                scrollJob[0] = scope.launch {
                    if (raw > maxS) {
                        animate(raw, maxS, animationSpec = spring(dampingRatio = 0.7f, stiffness = 300f)) { x, _ -> raw = x }
                    } else if (raw > 0f && abs(v) > 50f) {
                        val a = Animatable(raw)
                        a.updateBounds(0f, maxS)
                        a.animateDecay(-v, exponentialDecay<Float>()) { raw = value }
                    }
                }
            }

            val dragMod = Modifier.draggable(
                state = rememberDraggableState { dragBy(it) },
                orientation = Orientation.Vertical,
                onDragStopped = { endDrag(it) }
            )
            // Where the sheet's top edge is on the screen (px)
            val sheetTop = WindowInsets.statusBars.getTop(density).toFloat() +
                with(density) { DockSettings.shareTop.dp.toPx() } + (1f - p) * sheetH + dragY
            Box(
                Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(top = DockSettings.shareTop.dp)
                    .onSizeChanged { sheetH = it.height.toFloat().coerceAtLeast(1f) }
                    .graphicsLayer { translationY = (1f - p) * size.height + dragY }
                    .clip(RoundedCornerShape(topStart = sr.dp, topEnd = sr.dp))
                    .then(dragMod)
            ) {
                Box(Modifier.fillMaxSize().layerBackdrop(sheetBackdrop)) {
                    Box(Modifier.fillMaxSize().background(sheetBg))
                }
            }

            // Everything that scrolls: the pictures and the lists. One layer, so the header can blur it
            Box(
                Modifier
                    .fillMaxSize()
                    .graphicsLayer { compositingStrategy = if (st > 0.5f) CompositingStrategy.Offscreen else CompositingStrategy.Auto }
                    .drawWithContent {
                        drawContent()
                        if (st > 0.5f) fadeTop(sheetTop + headerPx, fadePx)
                    }
                    .layerBackdrop(contentBackdrop)
            ) {
                // What scrolls under the header: the apps, the round actions and the list. It fades away
                // under the header edge; past the end it can be pulled over (the header stays still)
                run {
                    val iconDp = DockSettings.shareAppIcon.dp
                    val labelColor = if (light) {
                        val g = DockSettings.shareLabelLight / 100f
                        Color(g, g, g)
                    } else Color.White
                    val labelStyle = TextStyle(
                        labelColor, DockSettings.shareAppLabel.sp,
                        fontFamily = AppFonts.family(DockSettings.shareLabelWeight.toInt()), fontSynthesis = FontSynthesis.None,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    val rowGap = DockSettings.shareRowGap.dp
                    val thick = with(density) { DockSettings.shareDivThick.toInt().coerceAtLeast(1).toDp() }
                    val picks = picked.sorted().mapNotNull { provider(it) }
                    val onlyPhotos = picks.isNotEmpty() && picks.none { it.isVideo }
                    val onlyVideos = picks.isNotEmpty() && picks.all { it.isVideo }
                    val canWallpaper = picks.size == 1 && !picks[0].isVideo
                    Column(
                        Modifier
                            .offset { IntOffset(0, (sheetTop - st).roundToInt()) }
                            // As tall as it needs, even past the screen, so it can be measured and scrolled
                            .wrapContentSize(Alignment.TopStart, unbounded = true)
                            .width(with(density) { root.width.toDp() })
                            .onSizeChanged { contentH = it.height.toFloat() }
                            .then(dragMod)
                    ) {
                        // Room for the header and the big pictures (they are drawn on their own)
                        Spacer(Modifier.height(pad * 2 + closeSize * 2 + DockSettings.shareImgH.dp + DockSettings.shareAppTop.dp))
                        Box(Modifier.padding(horizontal = pad).fillMaxWidth().height(thick).background(fg.copy(alpha = 0.12f)))
                        Spacer(Modifier.height(rowGap))
                        if (ShareSheetState.apps.isNotEmpty()) {
                            Row(
                                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = pad),
                                horizontalArrangement = Arrangement.spacedBy(DockSettings.shareAppGap.dp)
                            ) {
                                for (a in ShareSheetState.apps) {
                                    Column(
                                        Modifier
                                            .width(iconDp + 14.dp)
                                            .pointerInput(a.id) {
                                                detectTapGestures {
                                                    ShareSheetState.onApp(a, ShareSheetState.picked)
                                                    ShareSheetState.hide()
                                                }
                                            },
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        val im = a.icon
                                        val shape = RoundedCornerShape(iconDp * (DockSettings.shareAppCorner / 100f))
                                        if (im != null) Image(im, null, Modifier.size(iconDp).clip(shape), contentScale = ContentScale.Crop)
                                        else Box(Modifier.size(iconDp).clip(shape).background(fg.copy(alpha = 0.1f)))
                                        BasicText(
                                            a.label, maxLines = 2,
                                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(top = 6.dp), style = labelStyle
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(rowGap))
                            Box(Modifier.padding(horizontal = pad).fillMaxWidth().height(thick).background(fg.copy(alpha = 0.12f)))
                            Spacer(Modifier.height(rowGap))
                        }
                        // Round actions: the same size as the app icons, always circles
                        Row(
                            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = pad),
                            horizontalArrangement = Arrangement.spacedBy(DockSettings.shareAppGap.dp)
                        ) {
                            val copyText = when {
                                onlyVideos -> AppStrings.pick("Sao chép video", "Copy Video")
                                onlyPhotos -> AppStrings.pick("Sao chép ảnh", "Copy Photo")
                                else -> AppStrings.pick("Sao chép", "Copy")
                            }
                            Column(
                                Modifier
                                    .width(iconDp + 14.dp)
                                    .pointerInput(Unit) {
                                        detectTapGestures {
                                            if (ShareSheetState.picked.isNotEmpty()) {
                                                ShareSheetState.onAction(ShareSheetState.ACTION_COPY, ShareSheetState.picked)
                                                ShareSheetState.hide()
                                            }
                                        }
                                    },
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    Modifier.size(iconDp).clip(CircleShape).background(fg.copy(alpha = 0.08f)),
                                    contentAlignment = Alignment.Center
                                ) { Ico(ViewerCopyDocIcon, iconDp * 0.42f, labelColor) }
                                BasicText(
                                    copyText, maxLines = 2,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(top = 6.dp), style = labelStyle
                                )
                            }
                        }
                        Spacer(Modifier.height(rowGap + 6.dp))
                        // Options in a rounded card (more come later)
                        Column(
                            Modifier
                                .padding(horizontal = pad)
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(DockSettings.shareCardCorner.dp))
                                .background(fg.copy(alpha = 0.06f))
                        ) {
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .graphicsLayer { alpha = if (canWallpaper) 1f else 0.4f }
                                    .pointerInput(canWallpaper) {
                                        detectTapGestures {
                                            if (canWallpaper) {
                                                ShareSheetState.onAction(ShareSheetState.ACTION_WALLPAPER, ShareSheetState.picked)
                                                ShareSheetState.hide()
                                            }
                                        }
                                    }
                                    .padding(horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Ico(ViewerPhoneIcon, 24.dp, labelColor)
                                BasicText(
                                    AppStrings.pick("Dùng làm hình nền", "Use as Wallpaper"),
                                    maxLines = 1,
                                    modifier = Modifier.padding(start = 14.dp),
                                    style = TextStyle(
                                        labelColor, 17.sp,
                                        fontFamily = AppFonts.family(DockSettings.shareLabelWeight.toInt()),
                                        fontSynthesis = FontSynthesis.None
                                    )
                                )
                            }
                        }
                        Spacer(Modifier.height(32.dp))
                    }
                }

            // The big pictures: all as tall as each other, each as wide as its own shape. The shared one
            // flies in from where it was, the others slide in from the sides; swipe to move along
            if (root.width > 0 && count > 0) {
                val topPx = WindowInsets.statusBars.getTop(density).toFloat() + with(density) { DockSettings.shareTop.dp.toPx() }
                val padPx = with(density) { pad.toPx() }
                val gapPx = with(density) { DockSettings.shareImgGap.dp.toPx() }
                val headPx = with(density) { (closeSize * 2).toPx() }
                val hPx = with(density) { DockSettings.shareImgH.dp.toPx() }
                val maxW = root.width - 2f * padPx
                val fyFinal = topPx + padPx + headPx + padPx
                val start = ShareSheetState.start
                // From the viewer the picture flies into the sheet when it opens; any other time, and
                // always when it closes, the row of pictures simply rides with the sheet
                val frm = ShareSheetState.from
                val fly = frm != null && open
                val fy = (if (fly) fyFinal + dragY else fyFinal + (1f - p) * sheetH + dragY) - st
                val side = ((p - 0.5f) / 0.5f).coerceIn(0f, 1f)
                val bigR = with(density) { 24.dp.toPx() }
                val pos = ShareSheetState.pos
                fun wOf(i: Int): Float = (hPx * (provider(i)?.aspect ?: 1f)).coerceIn(hPx * 0.3f, maxW)
                val base = kotlin.math.floor(pos).toInt().coerceIn(0, count - 1)
                val frac = pos - base
                fun dist(k: Int): Float = (wOf(k) + wOf(k + 1)) / 2f + gapPx
                val cxs = HashMap<Int, Float>()
                val c0 = root.width / 2f - frac * (if (base + 1 < count) dist(base) else 0f)
                cxs[base] = c0
                for (i in base + 1..minOf(count - 1, base + 3)) cxs[i] = cxs[i - 1]!! + dist(i - 1)
                for (i in base - 1 downTo maxOf(0, base - 3)) cxs[i] = cxs[i + 1]!! - dist(i)
                Box(
                    Modifier
                        .offset { IntOffset(0, fy.roundToInt()) }
                        .size(with(density) { root.width.toDp() }, with(density) { hPx.toDp() })
                        .pointerInput(count) {
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                posJob[0]?.cancel()
                                val slop = viewConfiguration.touchSlop
                                val tracker = VelocityTracker()
                                tracker.addPosition(down.uptimeMillis, down.position)
                                var dragging = false
                                var vertical = false
                                var total = 0f
                                var totalY = 0f
                                fun unit(): Float {
                                    val b = ShareSheetState.pos.toInt().coerceIn(0, count - 1)
                                    return (hPx * (ShareSheetState.provider(b)?.aspect ?: 1f)).coerceIn(hPx * 0.3f, maxW) + gapPx
                                }
                                while (true) {
                                    val ev = awaitPointerEvent()
                                    val c = ev.changes.firstOrNull { it.id == down.id } ?: break
                                    if (!c.pressed) break
                                    tracker.addPosition(c.uptimeMillis, c.position)
                                    val dx = c.position.x - c.previousPosition.x
                                    val dy = c.position.y - c.previousPosition.y
                                    total += dx
                                    totalY += dy
                                    if (!dragging && !vertical) {
                                        if (abs(total) > slop && abs(total) > abs(totalY)) dragging = true
                                        else if (abs(totalY) > slop && abs(totalY) > abs(total)) vertical = true
                                    }
                                    if (vertical) {
                                        dragBy(dy)
                                        c.consume()
                                    } else if (dragging) {
                                        ShareSheetState.pos = (ShareSheetState.pos - dx / unit()).coerceIn(0f, (count - 1).toFloat())
                                        c.consume()
                                    }
                                }
                                if (vertical) {
                                    endDrag(tracker.calculateVelocity().y)
                                } else if (dragging) {
                                    val vx = tracker.calculateVelocity().x
                                    val target = (ShareSheetState.pos - vx / unit() * 0.25f).roundToInt().coerceIn(0, count - 1)
                                    val from = ShareSheetState.pos
                                    posJob[0] = scope.launch {
                                        animate(from, target.toFloat(), animationSpec = tween(320, easing = androidx.compose.animation.core.FastOutSlowInEasing)) { v, _ -> ShareSheetState.pos = v }
                                    }
                                }
                            }
                        }
                ) {
                    for (i in cxs.keys.sorted()) {
                        val it0 = provider(i) ?: continue
                        val ww0 = wOf(i)
                        var x = cxs[i]!! - ww0 / 2f
                        var y = 0f
                        var ww = ww0
                        var hh = hPx
                        var rr = bigR
                        var a = 1f
                        if (fly) {
                            if (i == start) {
                                if (abs(pos - start) < 0.05f) {
                                    val f = frm!!
                                    x = f[0] + (x - f[0]) * p; y = (f[1] - fy) * (1f - p)
                                    ww = f[2] + (ww0 - f[2]) * p; hh = f[3] + (hPx - f[3]) * p
                                    rr = f[4] + (bigR - f[4]) * p
                                } else a = p
                            } else {
                                val dir = if (i > start) 1f else -1f
                                x += dir * root.width * (1f - side)
                            }
                        }
                        if (x > root.width || x + ww < 0f) continue
                        val on = picked.contains(i)
                        Box(
                            Modifier
                                .offset { IntOffset(x.roundToInt(), y.roundToInt()) }
                                // The flying picture is taller than this strip: it is measured without the strip's
                                // limits and kept at the top-left, so it is neither squeezed nor pushed off centre
                                .wrapContentSize(Alignment.TopStart, unbounded = true)
                                .size(with(density) { ww.toDp() }, with(density) { hh.toDp() })
                                .graphicsLayer { alpha = a }
                                .clip(RoundedCornerShape(with(density) { rr.toDp() }))
                                .background(fg.copy(alpha = 0.08f))
                                .pointerInput(i) {
                                    detectTapGestures {
                                        val cur = ShareSheetState.picked
                                        ShareSheetState.picked = if (cur.contains(i)) cur - i else cur + i
                                    }
                                }
                        ) {
                            val im = it0.image
                            if (im != null) Image(im, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                            // The selection circle: a white ring, filled blue with a tick when picked
                            val ring = DockSettings.shareCheckRing.dp
                            Box(
                                Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(10.dp)
                                    .size(DockSettings.shareCheckSize.dp)
                                    .clip(CircleShape)
                                    .background(if (on) Color(0xFF0A84FF) else Color.Black.copy(alpha = 0.12f))
                                    .border(ring, Color.White, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                if (on) Ico(ViewerCheckIcon, DockSettings.shareCheckIcon.dp, Color.White)
                            }
                        }
                    }
                }
            }
            }

            // Blurred content under the header (the same blur as the Library's title), only while scrolled
            if (st > 0.5f) {
                val bandH = headerPx + fadePx
                val bandA = (st / with(density) { 24.dp.toPx() }).coerceIn(0f, 1f)
                Box(
                    Modifier
                        .offset { IntOffset(0, sheetTop.roundToInt()) }
                        .size(with(density) { root.width.toDp() }, with(density) { bandH.toDp() })
                        .graphicsLayer { alpha = bandA; compositingStrategy = CompositingStrategy.Offscreen }
                        .drawWithContent {
                            drawContent()
                            drawRect(
                                Brush.verticalGradient(
                                    0f to Color.Black,
                                    (headerPx / bandH) to Color.Black,
                                    1f to Color.Transparent
                                ),
                                blendMode = BlendMode.DstIn
                            )
                        }
                ) {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .drawPlainBackdrop(
                                backdrop = contentBackdrop,
                                shape = { RectangleShape },
                                effects = { blur(DockSettings.headerBlurDp.dp.toPx()) }
                            )
                    )
                    Box(Modifier.fillMaxSize().background(sheetBg.copy(alpha = 0.25f)))
                }
            }

            // The header stays still: close button, picked photo, count and Options
            Box(
                Modifier
                    .offset { IntOffset(0, sheetTop.roundToInt()) }
                    .fillMaxWidth()
                    .height(pad * 2 + closeSize * 2)
                    .then(dragMod)
            ) {
                // Title block: the first picked photo, how many are picked, and the Options button
                val pickedItems = picked.sorted().mapNotNull { provider(it) }
                val firstPicked = pickedItems.firstOrNull()
                Row(
                    Modifier
                        .align(Alignment.TopStart)
                        .fillMaxWidth()
                        .padding(start = pad, top = pad, end = pad + closeSize + 12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    val tm = Modifier.size(closeSize * 2).clip(RoundedCornerShape(DockSettings.shareThumbR.dp))
                    val ti = firstPicked?.image
                    if (ti != null) Image(ti, null, tm, contentScale = ContentScale.Crop)
                    else Box(tm.background(fg.copy(alpha = 0.1f)))
                    val n = pickedItems.size
                    val allVideo = n > 0 && pickedItems.all { it.isVideo }
                    val allPhoto = n > 0 && pickedItems.none { it.isVideo }
                    val title = when {
                        n == 0 -> AppStrings.pick("Chưa chọn mục nào", "No Items Selected")
                        allVideo -> AppStrings.pick("Đã chọn $n video", if (n == 1) "1 Video Selected" else "$n Videos Selected")
                        allPhoto -> AppStrings.pick("Đã chọn $n ảnh", if (n == 1) "1 Photo Selected" else "$n Photos Selected")
                        else -> AppStrings.pick("Đã chọn $n mục", "$n Items Selected")
                    }
                    Column(
                        Modifier.padding(start = 16.dp).height(closeSize * 2),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        BasicText(
                            title, maxLines = 1,
                            style = TextStyle(fg, 17.sp, fontFamily = AppFonts.family(600), fontSynthesis = FontSynthesis.None)
                        )
                        if (n == 1 && (ShareSheetState.hasLocation || ShareSheetState.duration != null) && picked == setOf(ShareSheetState.start)) {
                            val sub = TextStyle(fg.copy(alpha = 0.55f), 15.sp, fontFamily = AppFonts.family(400), fontSynthesis = FontSynthesis.None)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                ShareSheetState.duration?.let {
                                    BasicText(if (ShareSheetState.hasLocation) "$it • " else it, maxLines = 1, style = sub)
                                }
                                if (ShareSheetState.hasLocation) {
                                    Ico(ViewerLocationFillIcon, 14.dp, fg.copy(alpha = 0.55f))
                                    BasicText(
                                        AppStrings.pick("Có thông tin vị trí", "Has location info"),
                                        maxLines = 1, modifier = Modifier.padding(start = 4.dp), style = sub
                                    )
                                }
                            }
                        }
                        LiquidButton(
                            onClick = { ShareSheetState.optionsOpen = true },
                            backdrop = sheetBackdrop,
                            modifier = Modifier.height(DockSettings.shareOptH.dp),
                            surfaceColor = glass,
                            customTint = false,
                            blurDp = DockSettings.viewerBlurDp,
                            horizontalPadding = 16.dp,
                            highlightBrightness = DockSettings.viewerHighlightBrightness / 100f,
                            refraction = DockSettings.viewerRefractionPercent / 100f,
                            dampingRatio = DockSettings.buttonDampingRatio,
                            dragLimit = DockSettings.viewerDragLimitDp.dp
                        ) {
                            BasicText(
                                AppStrings.pick("Tùy chọn", "Options"), maxLines = 1,
                                style = TextStyle(fg, 17.sp, fontFamily = AppFonts.family(400), fontSynthesis = FontSynthesis.None)
                            )
                            Box(Modifier.padding(start = 2.dp)) { Ico(ViewerChevronIcon, 14.dp, fg.copy(alpha = 0.5f)) }
                        }
                    }
                }
                // Close, the same distance from the top and the right edge
                LiquidButton(
                    onClick = { ShareSheetState.hide() },
                    backdrop = sheetBackdrop,
                    modifier = Modifier.align(Alignment.TopEnd).padding(top = pad, end = pad).size(closeSize),
                    surfaceColor = glass,
                    customTint = false,
                    blurDp = DockSettings.viewerBlurDp,
                    horizontalPadding = 0.dp,
                    highlightBrightness = DockSettings.viewerHighlightBrightness / 100f,
                    refraction = DockSettings.viewerRefractionPercent / 100f,
                    dampingRatio = DockSettings.buttonDampingRatio,
                    dragLimit = DockSettings.viewerDragLimitDp.dp
                ) { Ico(ViewerClearIcon, DockSettings.shareCloseIcon.dp, fg) }
            }
            }
        }
        ShareOptionsSheet(ShareSheetState.optionsOpen) { ShareSheetState.optionsOpen = false }
    }
}
