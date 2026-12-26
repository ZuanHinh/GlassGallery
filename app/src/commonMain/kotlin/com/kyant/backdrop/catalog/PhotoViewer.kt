package com.kyant.backdrop.catalog

import androidx.compose.ui.zIndex
import androidx.compose.runtime.derivedStateOf
import androidx.compose.ui.graphics.compositeOver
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
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.ui.draw.rotate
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
import androidx.compose.runtime.produceState
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.foundation.text.BasicTextField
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
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.runtime.mutableStateListOf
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
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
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
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.collectLatest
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
    val isVideo: Boolean,
    /** A Motion Photo: holding it plays the short video that is inside the picture. */
    val isMotion: Boolean = false,
    /** An iPhone Live Photo (a Motion Photo whose video is a separate file): shown as "LIVE". */
    val isLive: Boolean = false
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

    /** True: when the video reaches its end it starts again. */
    var loop: Boolean
        get() = false
        set(_) {}

    @Composable
    fun Content(modifier: Modifier)
}

/** The lines of the file-information panel. */
class ViewerDetails(
    /** e.g. "Lúc 04:29 Thứ Năm, ngày 9 tháng 8, 2012". */
    val dateLine: String,
    /** File name without the extension. */
    val name: String,
    /** Camera make and model, or null when the file has none. */
    val camera: String?,
    /** Lens line, or null when the file has none. */
    val lens: String?,
    /** e.g. "JPEG", or the codec of a video ("HEVC"). */
    val format: String,
    val isVideo: Boolean,
    /** e.g. "4K • 2160 x 3840 • 46,5 MB". */
    val resolutionLine: String,
    /** The cells of the last row: the video's FPS and length, or a photo's ISO, focal length, ... */
    val stats: List<ViewerStat>,
    val lat: Double?,
    val lon: Double?
)

class ViewerStat(val text: String, val moon: Boolean = false)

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
    /** A clear mid-size picture, shown while the full one is still loading. */
    val preview: suspend (Int) -> ImageBitmap? = { null },
    /** Where it was taken (from EXIF), or null. */
    val place: suspend (Int) -> String?,
    /** The grid cell of a photo while it is on screen, else null (x, y, w, h in px). */
    val cellOf: (Int) -> FloatArray?,
    val video: (Int) -> ViewerVideo?,
    /** The video inside Motion Photo i (silent), ready to play; null when it has none. */
    val motion: suspend (Int) -> ViewerVideo? = { null },
    /** Short physical vibration, strength 0..100. */
    val haptic: (Float) -> Unit,
    /** What the phone side needs to send photo i from the share sheet (its library entry). */
    val shareTarget: (Int) -> Any? = { null },
    val details: suspend (Int) -> ViewerDetails? = { null },
    val caption: (Int) -> String = { "" },
    val saveCaption: (Int, String) -> Unit = { _, _ -> },
    val keywords: (Int) -> List<String> = { emptyList() },
    val saveKeywords: (Int, List<String>) -> Unit = { _, _ -> },
    /** A map picture of a place (lat, lon, width px, height px), or null when none can be had. */
    val mapImage: suspend (Double, Double, Int, Int) -> ImageBitmap? = { _, _, _, _ -> null },
    /** Size of photo i in megapixels (0 when unknown); the more there are, the further it zooms. */
    val megapixels: (Int) -> Float = { 0f },
    /** The words in photo i (for a video, in the frame at the given position in ms), or null. */
    val ocr: suspend (Int, Long) -> List<OcrWord>? = { _, _ -> null },
    /** Puts text on the clipboard. */
    val copyText: (String) -> Unit = {},
    /** An entry of the "more" menu for photo i: HOLD_COPY, HOLD_DUPLICATE, HOLD_HIDE, HOLD_ADD or HOLD_SAVE_VIDEO. */
    val menuAction: (Int, Int) -> Unit = { _, _ -> }
)

/** One recognised word; the box is a fraction (0..1) of the picture. [line] numbers its line of text. */
class OcrWord(val text: String, val l: Float, val t: Float, val r: Float, val b: Float, val line: Int)

private fun ocrLineBoxes(words: List<OcrWord>): List<FloatArray> {
    val out = LinkedHashMap<Int, FloatArray>()
    for (w in words) {
        val b = out[w.line]
        if (b == null) out[w.line] = floatArrayOf(w.l, w.t, w.r, w.b)
        else { b[0] = minOf(b[0], w.l); b[1] = minOf(b[1], w.t); b[2] = maxOf(b[2], w.r); b[3] = maxOf(b[3], w.b) }
    }
    return out.values.toList()
}

private fun isCjkChar(c: Char): Boolean =
    c.code in 0x3040..0x30FF || c.code in 0x3400..0x9FFF || c.code in 0xAC00..0xD7AF || c.code in 0xFF00..0xFFEF

private fun joinOcr(words: List<OcrWord>, lo: Int, hi: Int): String {
    val sb = StringBuilder()
    for (i in lo..hi) {
        val w = words[i]
        if (i > lo) {
            val p = words[i - 1]
            if (p.line != w.line) sb.append('\n')
            else if (!(isCjkChar(p.text.last()) || isCjkChar(w.text.first()))) sb.append(' ')
        }
        sb.append(w.text)
    }
    return sb.toString()
}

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
    // The file information panel: 0 = closed, 1 = open
    var info by remember(req) { mutableFloatStateOf(0f) }
    val infoJob = remember(req) { arrayOfNulls<Job>(1) }
    val focusManager = LocalFocusManager.current
    val detailsCache = remember(req) { mutableStateMapOf<Int, ViewerDetails>() }
    val mapCache = remember(req) { mutableStateMapOf<Int, ImageBitmap>() }
    // The information page scrolls as a whole, the photo above it goes up with it
    var infoScroll by remember(req) { mutableFloatStateOf(0f) }
    val scrollJob = remember(req) { arrayOfNulls<Job>(1) }
    var contentH by remember(req) { mutableIntStateOf(0) }
    // Keywords
    var kwOpen by remember(req) { mutableStateOf(false) }
    var kwVersion by remember(req) { mutableIntStateOf(0) }
    val kwDraft = remember(req) { mutableStateListOf<String>() }
    var kwSel by remember(req) { mutableStateOf(false) }
    var kwText by remember(req) { mutableStateOf(TextFieldValue(KW_SENT, TextRange(1))) }
    val kwFocus = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    val kwP by androidx.compose.animation.core.animateFloatAsState(
        if (kwOpen) 1f else 0f,
        tween(AnimCurves.keywordSheet.durationMs, easing = AnimCurves.keywordSheet.easing()),
        label = "kw"
    )
    // How far the keyword page is pulled down by the back gesture (px)
    var kwDrag by remember(req) { mutableFloatStateOf(0f) }
    // The info of the photos around this one is ready before it is swiped in
    LaunchedEffect(req, index, info > 0.01f) {
        if (info > 0.01f) {
            for (k in index - 2..index + 2) {
                if (k < 0 || k >= req.count) continue
                launch {
                    val dd = detailsCache[k] ?: req.details(k)?.also { detailsCache[k] = it }
                    val la = dd?.lat
                    val lo = dd?.lon
                    if (la != null && lo != null && k !in mapCache && abs(k - index) <= 1) {
                        req.mapImage(la, lo, 640, 320)?.let { mapCache[k] = it }
                    }
                }
            }
        }
    }
    var editing by remember(req) { mutableStateOf(false) }
    var savedCaption by remember(req, index) { mutableStateOf(req.caption(index)) }
    var draftCaption by remember(req, index) { mutableStateOf(savedCaption) }
    val editP by animateFloatAsState(if (editing) 1f else 0f, tween(AnimCurves.viewerCaption.durationMs, easing = AnimCurves.viewerCaption.easing()))
    val pageJob = remember(req) { arrayOfNulls<Job>(1) }
    val pageDir = remember(req) { IntArray(1) }
    var closeCell by remember(req) { mutableStateOf<FloatArray?>(null) }
    LaunchedEffect(req) {
        animate(0f, 1f, animationSpec = tween(AnimCurves.viewerOpen.durationMs, easing = AnimCurves.viewerOpen.easing())) { v, _ -> t = v }
    }

    // Zoomed in: black page, no buttons. Tap to come back.
    var zoom by remember(req) { mutableFloatStateOf(1f) }
    var panX by remember(req) { mutableFloatStateOf(0f) }
    var panY by remember(req) { mutableFloatStateOf(0f) }
    var immersive by remember(req) { mutableStateOf(false) }
    var im by remember(req) { mutableFloatStateOf(0f) }
    // How hidden the buttons are; it can differ from im, which is the picture's own full-screen size
    var imUi by remember(req) { mutableFloatStateOf(0f) }
    var box by remember(req) { mutableStateOf(IntSize.Zero) }
    // Where the photo area sits in the window, so a rect can be handed to another layer
    val boxOrigin = remember(req) { FloatArray(2) }
    var keepZoom by remember(req) { mutableStateOf(false) }
    LaunchedEffect(immersive) {
        val keep = keepZoom
        keepZoom = false
        val from = im
        val fromUi = imUi
        // Zoomed in: the picture keeps its size when the buttons come back
        val to = if (immersive || keep) 1f else 0f
        val toUi = if (immersive) 1f else 0f
        val z0 = zoom; val px0 = panX; val py0 = panY
        animate(0f, 1f, animationSpec = tween(AnimCurves.viewerImmersive.durationMs, easing = AnimCurves.viewerImmersive.easing())) { v, _ ->
            im = from + (to - from) * v
            imUi = fromUi + (toUi - fromUi) * v
            if (!immersive && !keep) {
                zoom = 1f + (z0 - 1f) * (1f - v)
                panX = px0 * (1f - v); panY = py0 * (1f - v)
            }
        }
    }

    // Back to the normal zoom with the buttons showing: the picture shrinks back to its normal size
    LaunchedEffect(zoom <= 1.02f) {
        if (zoom <= 1.02f && !immersive && im > 0f) {
            val from = im
            animate(0f, 1f, animationSpec = tween(AnimCurves.viewerImmersive.durationMs, easing = AnimCurves.viewerImmersive.easing())) { v, _ ->
                im = from * (1f - v)
            }
        }
    }

    // Per-photo data
    val fulls = remember(req) { mutableStateMapOf<Int, ImageBitmap>() }
    val previews = remember(req) { mutableStateMapOf<Int, ImageBitmap>() }
    fun bestImg(i: Int): ImageBitmap? = fulls[i] ?: previews[i] ?: req.image(i)
    var place by remember(req) { mutableStateOf<String?>(null) }
    val players = remember(req) { HashMap<Int, ViewerVideo>() }
    var settled by remember(req) { mutableIntStateOf(req.index) }
    LaunchedEffect(index) {
        if (settled != index) { kotlinx.coroutines.delay(200); settled = index }
    }
    // The full-size picture is only fetched once browsing has stopped; a fast swipe past many
    // (RAW) photos never starts their heavy decodes
    LaunchedEffect(settled) {
        if (!fulls.containsKey(settled) && !previews.containsKey(settled)) req.preview(settled)?.let { previews[settled] = it }
        kotlinx.coroutines.delay(150)
        if (!fulls.containsKey(settled)) req.full(settled)?.let { fulls[settled] = it }
    }
    LaunchedEffect(index) {
        controller.viewerIndex = index
        for (k in fulls.keys.toList()) if (abs(k - index) > 1) fulls.remove(k)
        for (k in previews.keys.toList()) if (abs(k - index) > 1) previews.remove(k)
        for (k in players.keys.toList()) if (k != index) players.remove(k)?.release()
        launch { req.ensureThumb(index) }
        place = null
        place = req.place(index)
    }
    DisposableEffect(req) { onDispose { for (v in players.values) v.release(); players.clear() } }
    val curItem = req.item(index)
    // HDR display mode only while a video is on screen; photos are shown exactly as before
    HdrEffect(ViewOptions.fullHdr && curItem.isVideo)
    val video: ViewerVideo? =
        if (curItem.isVideo && settled == index && t >= 1f) (players[index] ?: req.video(index)?.also { players[index] = it }) else null

    LaunchedEffect(video, ViewOptions.loopVideo) { video?.loop = ViewOptions.loopVideo }

    // The still picture stays under the video until its first frame is really on screen
    var videoReady by remember(req, index) { mutableStateOf(false) }
    val hasF = video?.hasFrame == true
    LaunchedEffect(video, hasF) {
        if (hasF) { kotlinx.coroutines.delay(120); videoReady = true } else videoReady = false
    }
    val videoShown = video != null && videoReady

    // Motion Photo: holding the picture plays the video inside it, fading over the still one
    var motionVideo by remember(req) { mutableStateOf<ViewerVideo?>(null) }
    var motionOn by remember(req) { mutableStateOf(false) }
    val motionHeld = remember(req) { BooleanArray(1) }
    val holdFlag = remember(req) { BooleanArray(1) }
    val motionAlpha by androidx.compose.animation.core.animateFloatAsState(
        if (motionOn && motionVideo?.hasFrame == true) 1f else 0f,
        tween(220),
        label = "motion"
    )
    LaunchedEffect(motionOn, motionAlpha) {
        if (!motionOn && motionAlpha <= 0.01f) { motionVideo?.release(); motionVideo = null }
    }
    LaunchedEffect(index) { motionHeld[0] = false; motionOn = false }
    fun startMotion() {
        motionHeld[0] = true
        req.haptic(DockSettings.viewerHapticDndPercent)
        val idx = index
        scope.launch {
            val v = req.motion(idx) ?: return@launch
            if (!motionHeld[0] || index != idx) { v.release(); return@launch }
            motionVideo?.release()
            motionVideo = v
            motionOn = true
            v.play()
        }
    }
    fun stopMotion() { motionHeld[0] = false; motionOn = false }

    // A Motion Photo that stays on screen for 2 seconds plays once by itself (the "auto-play motion" option)
    LaunchedEffect(index, ViewOptions.autoMotion) {
        if (!ViewOptions.autoMotion || !req.item(index).isMotion) return@LaunchedEffect
        val idx = index
        kotlinx.coroutines.delay(2000)
        if (index != idx || zoom > 1.02f || info > 0.05f || kwOpen || motionOn || motionHeld[0]) return@LaunchedEffect
        val v = req.motion(idx) ?: return@LaunchedEffect
        if (index != idx) { v.release(); return@LaunchedEffect }
        motionVideo?.release()
        motionVideo = v
        motionOn = true
        v.play()
        kotlinx.coroutines.delay(400)
        while (motionOn && motionVideo === v && (v.playing || !v.hasFrame) && index == idx) kotlinx.coroutines.delay(100)
        if (motionVideo === v && !motionHeld[0]) motionOn = false
    }

    // A little vibration each time another photo comes to the front

    val dark = isSystemInDarkTheme()
    // Light page: dark status bar icons, otherwise they vanish into the white
    SideEffect { SystemBars.override = if (closing) null else (dark || im >= 0.5f) }
    DisposableEffect(Unit) { onDispose { SystemBars.override = null } }
    val bgBase = if (dark) Color.Black else Color.White
    val bg = lerp(bgBase, Color.Black, im)
    // Light theme + the picture at full-screen size (black page): the buttons and icons take the dark style
    val fg = if (dark) Color.White else lerp(Color.Black, Color.White, im)
    val pageBackdrop = rememberLayerBackdrop()
    val btn = DockSettings.viewerButtonDp
    val stripH = DockSettings.viewerStripHeightDp
    // The real status bar is hidden while a photo is zoomed, but the buttons must not jump up then
    val liveTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    var topCache by remember { mutableStateOf(liveTop) }
    SideEffect { if (liveTop > topCache) topCache = liveTop }
    val topInset = if (liveTop > topCache) liveTop else topCache
    val statusHidden = !closing && (zoom > 1.02f || info > 0.5f)
    SideEffect { SystemBars.hidden = statusHidden }
    DisposableEffect(Unit) { onDispose { SystemBars.hidden = false } }
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val gray = (if (dark) DockSettings.viewerDarkGray else DockSettings.viewerLightGray + (DockSettings.viewerDarkGray - DockSettings.viewerLightGray) * im) / 100f
    val surface = Color(gray, gray, gray, (1f - DockSettings.viewerTransparencyPercent / 100f) * 0.8f)
    val iconSize = (btn * 0.48f).dp

    // ---- geometry (px) ----
    val gapPx = with(density) { 24.dp.toPx() }
    val topPx = with(density) { topInset.toPx() + btn.dp.toPx() + 8.dp.toPx() + 16.dp.toPx() }
    val bottomPx = with(density) {
        bottomInset.toPx() + 16.dp.toPx() + btn.dp.toPx() + 10.dp.toPx() + stripH.dp.toPx() + 12.dp.toPx() +
            0f
    }
    val radiusPx = with(density) { DockSettings.viewerRadiusDp.dp.toPx() }
    val cornerPx = with(density) { req.cornerDp.dp.toPx() }
    val fitTmp = remember { FloatArray(4) }
    val infoTmp = remember { FloatArray(4) }
    val bandTmp = remember { FloatArray(4) }

    fun rawAspect(i: Int): Float {
        val img = bestImg(i)
        val a = if (img != null && img.height > 0) img.width.toFloat() / img.height else req.item(i).aspect
        return a.coerceIn(0.05f, 20f)
    }
    // When a sharper picture turns out to have a slightly different shape than the grid's thumbnail
    // (RAW files), the frame eases to it instead of jumping
    val aspectShown = remember(req) { mutableStateMapOf<Int, Float>() }
    val aspectJobs = remember(req) { HashMap<Int, kotlinx.coroutines.Job>() }
    LaunchedEffect(index, fulls.size, previews.size) {
        for (i in index - 1..index + 1) {
            if (i < 0 || i >= req.count) continue
            val target = rawAspect(i)
            val cur = aspectShown[i]
            if (cur == null) aspectShown[i] = target
            else if (abs(cur - target) > 0.003f) {
                aspectJobs[i]?.cancel()
                aspectJobs[i] = launch {
                    androidx.compose.animation.core.animate(cur, target, animationSpec = androidx.compose.animation.core.tween(220)) { v, _ -> aspectShown[i] = v }
                }
            }
        }
    }
    fun aspectOf(i: Int): Float = aspectShown[i] ?: rawAspect(i)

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
        if (info > 0f) {
            // Information open: the picture fills the screen width, centred in the part above the
            // panel (what falls under the panel is hidden), square corners
            // (it fills all of that part, below the status bar, and the picture is cropped to fit)
            val panelTop = h * (1f - DockSettings.viewerInfoSplit / 100f)
            infoTmp[0] = 0f; infoTmp[2] = w
            // The status bar is hidden then, so the picture reaches the very top
            infoTmp[1] = 0f; infoTmp[3] = panelTop.coerceAtLeast(1f)
            for (k in 0..3) out[k] = out[k] + (infoTmp[k] - out[k]) * info
            out[4] = out[4] * (1f - info)
        }
    }

    // While the share sheet takes the picture, the picture here steps aside
    fun shareHide(): Float =
        if (ShareSheetState.from == null) 1f
        else if (ShareSheetState.open) (if (ShareSheetState.progress > 0.001f) 0f else 1f)
        else 1f - ShareSheetState.progress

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
        if (info > 0f) y -= infoScroll * info
        out[0] = x; out[1] = y; out[2] = rw; out[3] = rh; out[4] = r
    }

    fun close(why: String = "?") {
        controller.debugNote("Đóng trình xem: $why (info=${(info * 100).toInt()}%, t=${(t * 100).toInt()}%)")
        if (closing) return
        closing = true
        closeCell = req.cellOf(index)
        scope.launch {
            animate(t, 0f, animationSpec = tween(AnimCurves.viewerClose.durationMs, easing = AnimCurves.viewerClose.easing())) { v, _ -> t = v }
            controller.viewer = null
            controller.viewerIndex = -1
        }
    }

    fun setInfo(open: Boolean, vel: Float = Float.NaN) {
        if (!open && editing) { draftCaption = savedCaption; focusManager.clearFocus(); editing = false }
        if (!open && immersive) immersive = false
        if (open) {
            // The picture goes back to its normal size and place, whatever the zoom or full screen was
            if (immersive) immersive = false
            else if (zoom > 1.02f) {
                val z0 = zoom; val px0 = panX; val py0 = panY
                scope.launch {
                    animate(0f, 1f, animationSpec = tween(AnimCurves.viewerInfo.durationMs, easing = AnimCurves.viewerInfo.easing())) { v, _ ->
                        zoom = 1f + (z0 - 1f) * (1f - v)
                        panX = px0 * (1f - v); panY = py0 * (1f - v)
                    }
                }
            }
        }
        infoJob[0]?.cancel()
        infoJob[0] = scope.launch {
            if (vel.isNaN()) {
                animate(info, if (open) 1f else 0f, animationSpec = tween(AnimCurves.viewerInfo.durationMs, easing = AnimCurves.viewerInfo.easing())) { v, _ -> info = v }
            } else {
                // Let go of the finger: carry on at the speed it had, without a restart
                animate(
                    info, if (open) 1f else 0f, initialVelocity = vel,
                    animationSpec = spring(dampingRatio = 1f, stiffness = 420f)
                ) { v, _ -> info = v.coerceIn(0f, 1f) }
            }
        }
    }

    // ---- the information page: scrolling, closing by pulling down ----
    fun infoMax(): Float {
        val h = box.height.toFloat()
        val panelTop = h * (1f - DockSettings.viewerInfoSplit / 100f)
        val limit = h - with(density) { (bottomInset + 16.dp + btn.dp + DockSettings.viewerInfoGap.dp).toPx() }
        return (panelTop + contentH - limit).coerceAtLeast(0f)
    }
    fun flingInfo(v0: Float) {
        scrollJob[0]?.cancel()
        scrollJob[0] = scope.launch {
            val max = infoMax()
            if (infoScroll < 0f || infoScroll > max) {
                animate(infoScroll, infoScroll.coerceIn(0f, max), initialVelocity = v0, animationSpec = spring(dampingRatio = 0.8f, stiffness = 220f)) { x, _ -> infoScroll = x }
                return@launch
            }
            var hit = false
            var hitV = 0f
            androidx.compose.animation.core.AnimationState(infoScroll, v0)
                .animateDecay(androidx.compose.animation.core.exponentialDecay<Float>(frictionMultiplier = 1.4f)) {
                    infoScroll = value
                    if (value <= 0f || value >= max) { hit = true; hitV = velocity; cancelAnimation() }
                }
            if (hit) {
                val tgt = infoScroll.coerceIn(0f, max)
                infoScroll = tgt
                val a = androidx.compose.animation.core.Animatable(0f)
                a.animateTo(0f, spring(dampingRatio = 0.7f, stiffness = 190f), initialVelocity = (hitV * 0.4f).coerceIn(-2500f, 2500f)) { infoScroll = tgt + value }
            }
        }
    }
    /** A finger moved the information page: [sc0] where it was, [py] how far the finger went down. */
    fun vertDrag(sc0: Float, py: Float, h: Float) {
        val v = sc0 - py
        if (v < 0f) {
            infoScroll = 0f
            info = (1f + v / (0.35f * h)).coerceIn(0f, 1f)
        } else {
            info = 1f
            val max = infoMax()
            infoScroll = if (v <= max) v else max + rubber(v - max, 0.35f * h)
        }
    }
    fun vertEnd(vy: Float, h: Float) {
        if (info < 0.999f) {
            setInfo(!(info < 0.7f || vy > with(density) { 900.dp.toPx() }), -vy / (0.35f * h))
        } else flingInfo(-vy)
    }
    SideEffect { if (info < 0.001f && infoScroll != 0f) infoScroll = 0f }
    LaunchedEffect(index) {
        if (infoScroll != 0f) {
            scrollJob[0]?.cancel()
            animate(infoScroll, 0f, animationSpec = tween(AnimCurves.viewerInfo.durationMs, easing = AnimCurves.viewerInfo.easing())) { v, _ -> infoScroll = v }
        }
    }

    // ---- keywords ----
    fun kwReset() { kwText = TextFieldValue(KW_SENT, TextRange(1)) }
    fun kwCommit() {
        val s = kwText.text.replace(KW_SENT, "").trim()
        if (s.isNotEmpty() && s !in kwDraft) kwDraft.add(s)
        kwSel = false
        kwReset()
    }
    fun openKeywords() {
        kwDraft.clear(); kwDraft.addAll(req.keywords(index))
        kwSel = false; kwReset()
        // The page and the photo go back down to where they were
        scrollJob[0]?.cancel()
        scrollJob[0] = scope.launch {
            animate(infoScroll, 0f, animationSpec = tween(AnimCurves.keywordSheet.durationMs, easing = AnimCurves.keywordSheet.easing())) { v, _ -> infoScroll = v }
        }
        kwDrag = 0f
        kwOpen = true
    }
    fun closeKeywords(save: Boolean) {
        if (save) { kwCommit(); req.saveKeywords(index, kwDraft.toList()); kwVersion++ }
        focusManager.clearFocus()
        keyboard?.hide()
        kwOpen = false
    }
    LaunchedEffect(kwOpen) {
        if (kwOpen) {
            kotlinx.coroutines.delay(160)
            try { kwFocus.requestFocus() } catch (_: Throwable) {}
            keyboard?.show()
        }
    }

    // Back button / back gesture
    SideEffect {
        controller.viewerBackProgress = { p, fromLeft ->
            if (kwOpen) {
                kwDrag = p * DockSettings.shareBackPull / 100f * box.height
            } else if (!closing && !busy && info < 0.01f) {
                dScale = 1f - 0.25f * p
                dX = (if (fromLeft) 1f else -1f) * p * with(density) { 28.dp.toPx() }
                dY = p * with(density) { 20.dp.toPx() }
                dP = p * 0.6f
            }
        }
        controller.viewerBackCancel = {
            if (kwOpen) {
                val from0 = kwDrag
                scope.launch {
                    animate(from0, 0f, animationSpec = tween(AnimCurves.shareBack.durationMs, easing = AnimCurves.shareBack.easing())) { v, _ -> kwDrag = v }
                }
            } else if (!closing) {
                val x0 = dX; val y0 = dY; val s0 = dScale; val p0 = dP
                scope.launch {
                    animate(1f, 0f, animationSpec = tween(AnimCurves.viewerBack.durationMs, easing = AnimCurves.viewerBack.easing())) { v, _ ->
                        dX = x0 * v; dY = y0 * v; dScale = 1f + (s0 - 1f) * v; dP = p0 * v
                    }
                }
            }
        }
        controller.viewerBackCommit = { if (kwOpen) closeKeywords(false) else if (info > 0.01f) setInfo(false) else close("back") }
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
            animate(from, to, animationSpec = tween(AnimCurves.viewerPage.durationMs, easing = AnimCurves.viewerPage.easing())) { v, _ -> pageOff = v }
            if (dir != 0) {
                index += dir
                pageOff = 0f
            }
            pageDir[0] = 0
        }
    }

    /** After a drag down: leave, or come back. */
    fun endDismiss(vy: Float) {
        if (info > 0.01f) {
            dX = 0f; dY = 0f; dScale = 1f; dP = 0f
            return
        }
        val far = with(density) { DockSettings.viewerDismissDp.dp.toPx() }
        val fast = with(density) { 1100.dp.toPx() }
        if (dY > far || vy > fast) {
            close("kéo xuống")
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
        val mp = req.megapixels(index)
        // 8x at least; big photos zoom further: 5x at 10 MP, 20x at 100 MP
        val maxZoom = maxOf(8f, when {
            mp <= 2f -> 3f
            mp <= 10f -> 3f + (mp - 2f) * 0.25f
            else -> 5f + (mp - 10f) * (15f / 90f)
        }).coerceAtMost(30f)
        val z1 = (z0 * zm).coerceIn(1f, maxZoom)
        val cxs = w / 2f; val cys = h / 2f
        val nx = c.x + pan.x - cxs - (c.x - cxs - panX) * z1 / z0
        val ny = c.y + pan.y - cys - (c.y - cys - panY) * z1 / z0
        val ox = (fit[2] * z1 - w) / 2f
        val oy = (fit[3] * z1 - h) / 2f
        zoom = z1
        panX = if (ox <= 0f) 0f else nx.coerceIn(-ox, ox)
        panY = if (oy <= 0f) 0f else ny.coerceIn(-oy, oy)
        if (z1 > 1.02f && z0 <= 1.02f && !immersive) immersive = true
    }

    // Scrubbing a video
    var scrubbing by remember(req) { mutableStateOf(false) }
    var scrubFrac by remember(req) { mutableFloatStateOf(0f) }
    val scrubP by animateFloatAsState(if (scrubbing) 1f else 0f, tween(AnimCurves.viewerScrub.durationMs, easing = AnimCurves.viewerScrub.easing()))

    val openAlpha = ((t - 0.35f) / 0.65f).coerceIn(0f, 1f)
    val fadeDrag = 1f - (dP * 4f).coerceIn(0f, 1f)
    val chromeAlpha = openAlpha * (1f - imUi) * fadeDrag * (1f - scrubP)
    val bareAlpha = openAlpha * fadeDrag * (1f - scrubP)
    // Full screen hides the buttons, but opening the info brings the bottom ones back, and the
    // top ones while a caption is being typed
    val topAlpha = bareAlpha * ((1f - imUi) * (1f - info) + info * editP)
    val bottomAlpha = bareAlpha * (1f - imUi * (1f - info))
    val barAlpha = openAlpha * (1f - imUi) * fadeDrag * (1f - info)

    @Composable
    fun Glyph(icon: ImageVector, size: Dp = iconSize, shift: Dp = 0.dp, tint: Color = fg) {
        Box(
            Modifier.offset(x = shift).size(size).paint(
                rememberVectorPainter(icon), colorFilter = ColorFilter.tint(tint), contentScale = ContentScale.Fit
            )
        )
    }

    @Composable
    fun GlassButton(
        modifier: Modifier,
        onClick: () -> Unit,
        horizontalPadding: Dp = 0.dp,
        interactive: Boolean = true,
        tint: Color? = null,
        content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit
    ) {
        LiquidButton(
            onClick = onClick,
            backdrop = pageBackdrop,
            modifier = modifier,
            isInteractive = interactive,
            surfaceColor = tint ?: surface,
            customTint = false,
            ownSurface = tint != null,
            darkProgress = { if (dark) 1f else im },
            blurDp = DockSettings.viewerBlurDp,
            horizontalPadding = horizontalPadding,
            highlightBrightness = DockSettings.viewerHighlightBrightness / 100f,
            refraction = DockSettings.viewerRefractionPercent / 100f,
            dampingRatio = DockSettings.buttonDampingRatio,
            dragLimit = DockSettings.viewerDragLimitDp.dp,
            content = content
        )
    }

    val pageTmp = remember { FloatArray(5) }
    val videoTmp = remember { FloatArray(5) }

    // Text recognition: read the picture 1.5 s after the last touch; a button then lets the words be picked
    val ocrWords = remember(req) { mutableStateMapOf<Int, List<OcrWord>>() }
    val ocrPos = remember(req) { HashMap<Int, Long>() }
    var ocrOn by remember(req) { mutableStateOf(false) }
    var selA by remember(req) { mutableIntStateOf(-1) }
    var selB by remember(req) { mutableIntStateOf(-1) }
    var selecting by remember(req) { mutableStateOf(false) }
    var copied by remember(req) { mutableStateOf(false) }
    var touchTick by remember(req) { mutableIntStateOf(0) }
    var bottomH by remember(req) { mutableIntStateOf(0) }
    // The "more" menu: grows out of the button; a finger that stays down can slide onto an entry
    var menuOpen by remember(req) { mutableStateOf(false) }
    var menuHover by remember(req) { mutableIntStateOf(-1) }
    var moreBounds by remember { mutableStateOf(androidx.compose.ui.geometry.Rect.Zero) }
    val menuDensity = LocalDensity.current.density
    val menuSystemDark = androidx.compose.foundation.isSystemInDarkTheme()
    val menuAnim = remember { ViewerMenuAnim() }
    val menuTouch = remember(req, DockSettings.viewerMenuBounce) { ViewerMenuTouch(scope, 1f - 0.8f * DockSettings.viewerMenuBounce / 100f) }
    val menuPick: (Int) -> Unit = { i ->
        req.menuAction(
            index,
            when (i) {
                VMENU_COPY -> HOLD_COPY
                VMENU_DUPLICATE -> HOLD_DUPLICATE
                VMENU_HIDE -> HOLD_HIDE
                VMENU_SAVE_VIDEO -> HOLD_SAVE_VIDEO
                else -> HOLD_ADD
            }
        )
        menuOpen = false
        menuHover = -1
    }
    val morePress = Modifier.pointerInput(editing, req, menuTouch) {
                        if (editing) return@pointerInput
                        awaitPointerEventScope {
                            while (true) {
                                val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                                val b0 = moreBounds
                                val start = b0.topLeft + down.position
                                var moved = false
                                menuOpen = true
                                menuHover = -1
                                menuTouch.press(start)
                                req.haptic(DockSettings.viewerHapticPercent)
                                while (true) {
                                    val ev = awaitPointerEvent(PointerEventPass.Initial)
                                    val ch = ev.changes.firstOrNull { it.id == down.id } ?: break
                                    val pos = b0.topLeft + ch.position
                                    menuTouch.move(pos)
                                    if (!moved && (pos - start).getDistance() > viewConfiguration.touchSlop) moved = true
                                    val isMotion = req.item(index).isMotion
                                    menuHover = if (moved) viewerMenuIndexFor(
                                        pos.x, pos.y, b0.right + DockSettings.vmX * menuDensity, b0.top + DockSettings.vmY * menuDensity,
                                        menuDensity, isMotion
                                    ) else -1
                                    // The drag belongs to the menu: nothing under it may swipe or close it
                                    if (moved) ch.consume()
                                    if (!ch.pressed) {
                                        val h = menuHover
                                        if (moved && h >= 0) menuPick(h)
                                        menuHover = -1
                                        break
                                    }
                                }
                                menuTouch.release()
                            }
                        }
                    }
    LaunchedEffect(index, closing, info > 0.5f, topAlpha < 0.5f) {
        menuOpen = false
        menuHover = -1
    }
    val ocrTmp = remember { FloatArray(5) }
    val vPlaying = video?.playing == true
    LaunchedEffect(index, touchTick, settled, vPlaying, info > 0.5f) {
        if (settled != index || closing || t < 1f || vPlaying || info > 0.5f || zoom > 1.05f) return@LaunchedEffect
        val isVid = curItem.isVideo
        val pos = if (isVid) (video?.positionMs ?: 0L) else 0L
        if (ocrWords.containsKey(index) && (!isVid || abs((ocrPos[index] ?: -100000L) - pos) < 400L)) return@LaunchedEffect
        kotlinx.coroutines.delay(1500)
        val r = req.ocr(index, pos)
        ocrWords[index] = r ?: emptyList()
        ocrPos[index] = pos
    }
    LaunchedEffect(index, vPlaying) {
        ocrOn = false; selA = -1; selB = -1; selecting = false
        for (k in ocrWords.keys.toList()) if (abs(k - index) > 2) ocrWords.remove(k)
    }
    LaunchedEffect(im > 0.5f, info > 0.5f) { if (im > 0.5f || info > 0.5f) { ocrOn = false; selA = -1; selB = -1 } }
    val ocrWordsNow = ocrWords[index]
    val hasText = !ocrWordsNow.isNullOrEmpty() && !vPlaying
    val ocrAlpha by androidx.compose.animation.core.animateFloatAsState(if (hasText) 1f else 0f, tween(220))

    Box(
        Modifier
            .fillMaxSize()
            // Nothing underneath may be touched while the viewer is open
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val ev = awaitPointerEvent()
                        touchTick++
                        ev.changes.forEach { it.consume() }
                    }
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
                    Modifier.graphicsLayer { alpha = shareHide() }.layout { m, c ->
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
            // The video of a Motion Photo, under the still picture which fades away while it plays
            motionVideo?.let { mv ->
                androidx.compose.runtime.key(mv) { mv.Content(
                    Modifier.graphicsLayer { alpha = shareHide() }.layout { m, c ->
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
                    .onGloballyPositioned { boxOrigin[0] = it.positionInRoot().x; boxOrigin[1] = it.positionInRoot().y }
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
                            var info0 = info
                            var sc0 = infoScroll
                            holdFlag[0] = false
                            val canHold = req.item(index).isMotion && zoom <= 1.02f && info < 0.05f
                            val holdDeadline = down.uptimeMillis + viewConfiguration.longPressTimeoutMillis
                            var lastMs = down.uptimeMillis
                            var held = false
                            while (true) {
                                // A finger that stays down on a Motion Photo plays it
                                val ev = (if (mode == 0 && canHold && !held)
                                    withTimeoutOrNull((holdDeadline - lastMs).coerceAtLeast(1L)) { awaitPointerEvent() }
                                else awaitPointerEvent())
                                    ?: run { held = true; mode = 8; holdFlag[0] = true; startMotion(); null }
                                    ?: continue
                                lastMs = ev.changes.firstOrNull()?.uptimeMillis ?: lastMs
                                val pressed = ev.changes.count { it.pressed }
                                if (pressed == 0) break
                                if (mode == 8) { ev.changes.forEach { it.consume() }; continue }
                                if (pressed >= 2 && mode != 3 && info < 0.05f) {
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
                                        else if (total.y > 0f) (if (info > 0.5f) 7 else if (info > 0.01f) 6 else 2)
                                        else (if (info > 0.5f) 7 else 5)
                                        info0 = info
                                        sc0 = infoScroll
                                        if (mode == 7) scrollJob[0]?.cancel()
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
                                    5 -> {
                                        info = (info0 - py / (0.35f * h)).coerceIn(0f, 1f)
                                        ch.consume()
                                    }
                                    6 -> {
                                        info = (info0 - py / (0.35f * h)).coerceIn(0f, 1f)
                                        ch.consume()
                                    }
                                    7 -> {
                                        vertDrag(sc0, py, h)
                                        ch.consume()
                                    }
                                }
                            }
                            if (held) stopMotion()
                            when (mode) {
                                1 -> endPage(tracker.calculateVelocity().x, w)
                                2 -> endDismiss(tracker.calculateVelocity().y)
                                5 -> {
                                    val vy = tracker.calculateVelocity().y
                                    setInfo(info > 0.3f || vy < -with(density) { 900.dp.toPx() }, -vy / (0.35f * h))
                                }
                                6 -> {
                                    val vy = tracker.calculateVelocity().y
                                    setInfo(!(info < 0.7f || vy > with(density) { 900.dp.toPx() }), -vy / (0.35f * h))
                                }
                                7 -> vertEnd(tracker.calculateVelocity().y, h)
                            }
                        }
                    }
                    .pointerInput(req) {
                        detectTapGestures(
                            onTap = { p ->
                                if (holdFlag[0]) { holdFlag[0] = false; return@detectTapGestures }
                                if (!closing && t >= 1f && !busy) {
                                    if (info > 0.5f) {
                                        // Only a tap on the photo above the page closes it
                                        if (p.y < size.height * (1f - DockSettings.viewerInfoSplit / 100f) - infoScroll) setInfo(false)
                                    }
                                    else {
                                        // Zoomed: the bars come and go, the zoom and the position stay
                                        if (zoom > 1.02f) keepZoom = true
                                        immersive = !immersive
                                    }
                                }
                            },
                            onDoubleTap = { p ->
                                if (closing || t < 1f || busy || info > 0.05f) return@detectTapGestures
                                if (zoom > 1.02f && !immersive) {
                                    // Zoomed with the buttons showing: a double tap zooms back out
                                    val z0 = zoom; val px0 = panX; val py0 = panY
                                    scope.launch {
                                        animate(0f, 1f, animationSpec = tween(AnimCurves.viewerDoubleTap.durationMs, easing = AnimCurves.viewerDoubleTap.easing())) { v, _ ->
                                            zoom = z0 + (1f - z0) * v
                                            panX = px0 * (1f - v); panY = py0 * (1f - v)
                                        }
                                    }
                                    return@detectTapGestures
                                }
                                if (immersive) {
                                    immersive = false
                                } else {
                                    immersive = true
                                    val fit = FloatArray(4)
                                    fitRect(aspectOf(index), 0f, 0f, size.width.toFloat(), size.height.toFloat(), fit)
                                    val cxs = size.width / 2f; val cys = size.height / 2f
                                    scope.launch {
                                        animate(0f, 1f, animationSpec = tween(AnimCurves.viewerDoubleTap.durationMs, easing = AnimCurves.viewerDoubleTap.easing())) { v, _ ->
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
                        for (i in index - 1..index + 1) {
                            if (i < 0 || i >= req.count) continue
                            if (i != index && t < 1f) continue
                            if (i == index && videoShown) continue
                            val ha = if (i == index) shareHide() * (1f - motionAlpha) else 1f
                            if (ha <= 0.01f) continue
                            val img = bestImg(i) ?: continue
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
                                    drawImage(img, src, IntSize(sw, sh), dst, dstSize, alpha = ha, filterQuality = FilterQuality.Medium)
                                }
                            } else {
                                if (img.hasAlpha) drawRect(bg, Offset(x, y), androidx.compose.ui.geometry.Size(w, h))
                                drawImage(img, src, IntSize(sw, sh), dst, dstSize, alpha = ha, filterQuality = FilterQuality.Medium)
                            }
                        }
                    }
            ) {
        // File information: the lower half of the screen, under the picture; the buttons stay on top
        if (info > 0.01f) {
            val gray2 = Color(0xFF8E8E93)
            val blue = Color(0xFF0A84FF)
            val card = if (dark) Color(0xFF1C1C1E) else Color(0xFFF2F2F7)
            fun ts(c: Color, sz: Int, w: Int) =
                TextStyle(c, sz.sp, fontFamily = AppFonts.family(w), fontSynthesis = FontSynthesis.None)
            val padX = DockSettings.viewerInfoPadX.dp
            val padY = DockSettings.viewerInfoPadY.dp
            val size1 = DockSettings.viewerInfoSize1.toInt()
            val size2 = DockSettings.viewerInfoSize2.toInt()
            val weight1 = DockSettings.viewerInfoWeight.toInt()
            val cardR = DockSettings.viewerInfoCorner.dp
            val line = Modifier.fillMaxWidth().height(1.dp).drawBehind { drawRect(gray2.copy(alpha = 0.3f)) }
            val panelR = DockSettings.viewerPanelCorner.dp
            // OpenStreetMap only has a light map: at night it is inverted, then turned back so water stays blue
            val mapDark = remember {
                ColorFilter.colorMatrix(ColorMatrix(floatArrayOf(
                    0.574f, -1.430f, -0.144f, 0f, 255f,
                    -0.426f, -0.430f, -0.144f, 0f, 255f,
                    -0.426f, -1.430f, 0.856f, 0f, 255f,
                    0f, 0f, 0f, 1f, 0f
                )))
            }
            @Composable
            fun AddButton(text: String, onClick: () -> Unit) {
                val oc by rememberUpdatedState(onClick)
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(DockSettings.viewerCaptionHeight.dp)
                        .drawBehind { drawRoundRect(card, cornerRadius = CornerRadius(DockSettings.viewerCaptionCorner.dp.toPx())) }
                        .pointerInput(Unit) { detectTapGestures { oc() } }
                        .padding(horizontal = padX),
                    contentAlignment = Alignment.CenterStart
                ) {
                    BasicText(text, maxLines = 1, style = ts(blue, DockSettings.viewerAddSize.toInt(), DockSettings.viewerAddWeight.toInt()))
                }
            }
            @Composable
            fun InfoPage(i: Int) {
            val cur = i == index
            val d: ViewerDetails? = detailsCache[i]
            val mapBmp: ImageBitmap? = mapCache[i]
            val kws = remember(i, kwVersion) { req.keywords(i) }
            val capText = if (cur) draftCaption else req.caption(i)
            Box(
                Modifier
                    .fillMaxSize()
                    .graphicsLayer { translationX = (i - index) * (size.width + gapPx) + pageOff }
                    .clip(RoundedCornerShape(topStart = panelR, topEnd = panelR))
                    .drawBehind { drawRect(bgBase) }
            ) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .onSizeChanged { if (cur) contentH = it.height }
                        .padding(start = DockSettings.viewerInfoPad.dp, end = DockSettings.viewerInfoPad.dp, top = DockSettings.viewerInfoPad.dp)
                ) {
                    // Caption
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(DockSettings.viewerCaptionHeight.dp)
                            .drawBehind { drawRoundRect(card, cornerRadius = CornerRadius(DockSettings.viewerCaptionCorner.dp.toPx())) }
                            .padding(horizontal = padX),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (capText.isEmpty()) {
                            BasicText(AppStrings.pick("Thêm chú thích", "Add a Caption"), style = ts(gray2.copy(alpha = 0.7f), DockSettings.viewerCaptionSize.toInt(), 400))
                        }
                        BasicTextField(
                            value = capText,
                            onValueChange = { if (cur) draftCaption = it },
                            readOnly = !cur,
                            singleLine = true,
                            textStyle = ts(fg, DockSettings.viewerCaptionSize.toInt(), 400),
                            cursorBrush = SolidColor(blue),
                            modifier = Modifier.fillMaxWidth().onFocusChanged { if (cur) editing = it.isFocused }
                        )
                    }
                    Spacer(Modifier.height(DockSettings.viewerInfoGap.dp))
                    // Details
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .drawBehind { drawRoundRect(card, cornerRadius = CornerRadius(cardR.toPx())) }
                    ) {
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = padX, vertical = padY),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                BasicText(d?.dateLine ?: "", style = ts(fg, size1, weight1))
                                Spacer(Modifier.height(DockSettings.viewerGapDate.dp))
                                BasicText(d?.name ?: "", maxLines = 1, style = ts(gray2, size2, 400))
                            }
                            Spacer(Modifier.width(12.dp))
                            BasicText(AppStrings.pick("Điều chỉnh", "Adjust"), style = ts(blue, size1, weight1), modifier = Modifier.align(Alignment.Top))
                        }
                        Box(line.offset(y = DockSettings.viewerDiv1.dp))
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = padX, vertical = padY),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            BasicText(
                                d?.camera ?: AppStrings.pick("Không có thông tin máy ảnh", "No camera information"),
                                maxLines = 1,
                                style = ts(fg, size1, weight1),
                                modifier = Modifier.weight(1f)
                            )
                            if (d != null && d.format.isNotEmpty()) {
                                Spacer(Modifier.width(10.dp))
                                Box(
                                    Modifier
                                        .drawBehind { drawRoundRect(gray2.copy(alpha = 0.18f), cornerRadius = CornerRadius(14.dp.toPx())) }
                                        .padding(horizontal = 12.dp, vertical = 5.dp)
                                ) { BasicText(d.format, maxLines = 1, style = ts(fg, DockSettings.viewerInfoBadgeSize.toInt(), 500)) }
                            }
                            if (d != null && d.isVideo) {
                                Spacer(Modifier.width(8.dp))
                                Box(
                                    Modifier
                                        .drawBehind { drawRoundRect(gray2.copy(alpha = 0.18f), cornerRadius = CornerRadius(14.dp.toPx())) }
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Box(
                                        Modifier.size(width = 22.dp, height = 16.dp).paint(
                                            rememberVectorPainter(ViewerVideoBadgeIcon),
                                            colorFilter = ColorFilter.tint(fg),
                                            contentScale = ContentScale.Fit
                                        )
                                    )
                                }
                            }
                        }
                        Box(line.offset(y = DockSettings.viewerDiv2.dp))
                        Column(Modifier.fillMaxWidth().padding(horizontal = padX, vertical = padY)) {
                            BasicText(
                                d?.lens ?: AppStrings.pick("Không có thông tin ống kính", "No lens information"),
                                maxLines = 1,
                                style = ts(gray2, size1, weight1)
                            )
                            if (d != null && d.resolutionLine.isNotEmpty()) {
                                Spacer(Modifier.height(DockSettings.viewerGapLens.dp))
                                BasicText(d.resolutionLine, maxLines = 1, style = ts(gray2, size1, weight1))
                            }
                        }
                        if (d != null && d.stats.isNotEmpty()) {
                            Box(line.offset(y = DockSettings.viewerDiv3.dp))
                            Row(
                                Modifier.fillMaxWidth().height(IntrinsicSize.Min).padding(vertical = padY),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                d.stats.forEachIndexed { k, st ->
                                    if (k > 0) Box(Modifier.width(1.dp).height(22.dp).drawBehind { drawRect(gray2.copy(alpha = 0.3f)) })
                                    Row(
                                        Modifier.weight(1f),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (st.moon) {
                                            Box(
                                                Modifier.size(15.dp).paint(
                                                    rememberVectorPainter(ViewerMoonStarsIcon),
                                                    colorFilter = ColorFilter.tint(gray2),
                                                    contentScale = ContentScale.Fit
                                                )
                                            )
                                            Spacer(Modifier.width(3.dp))
                                        }
                                        BasicText(st.text, maxLines = 1, softWrap = false, style = ts(gray2, DockSettings.viewerStatSize.toInt(), DockSettings.viewerStatWeight.toInt()))
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                    }
                    // Where it was taken
                    if (d?.lat != null && d.lon != null) {
                        Spacer(Modifier.height(DockSettings.viewerInfoGap.dp))
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(cardR))
                                .drawBehind { drawRect(card) }
                        ) {
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .height(210.dp)
                                    .drawBehind {
                                        val m = mapBmp
                                        if (m == null) drawRect(Color(0xFFDCE8D2))
                                        else {
                                            val sc = max(size.width / m.width, size.height / m.height)
                                            val sw = (size.width / sc).roundToInt().coerceIn(1, m.width)
                                            val sh = (size.height / sc).roundToInt().coerceIn(1, m.height)
                                            drawImage(
                                                m,
                                                IntOffset((m.width - sw) / 2, (m.height - sh) / 2), IntSize(sw, sh),
                                                IntOffset.Zero, IntSize(size.width.roundToInt(), size.height.roundToInt()),
                                                colorFilter = if (dark) mapDark else null,
                                                filterQuality = FilterQuality.Medium
                                            )
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (mapBmp == null) {
                                    BasicText(
                                        "%.4f, %.4f".format(d.lat, d.lon),
                                        modifier = Modifier.align(Alignment.TopStart).padding(12.dp),
                                        style = ts(Color(0xFF5C6B52), 13, 500)
                                    )
                                }
                                // The photo as a pin
                                Box(
                                    Modifier
                                        .offset(y = (-34).dp)
                                        .size(width = 56.dp, height = 68.dp)
                                        .drawBehind {
                                            val sq = 56.dp.toPx()
                                            drawRoundRect(Color.White, size = androidx.compose.ui.geometry.Size(sq, sq), cornerRadius = CornerRadius(10.dp.toPx()))
                                            val tri = Path().apply {
                                                moveTo(sq / 2f - 8.dp.toPx(), sq - 1f)
                                                lineTo(sq / 2f + 8.dp.toPx(), sq - 1f)
                                                lineTo(sq / 2f, sq + 10.dp.toPx())
                                                this.close()
                                            }
                                            drawPath(tri, Color.White)
                                            val im = req.image(i)
                                            val inset = 3.dp.toPx()
                                            val inner = sq - 2f * inset
                                            if (im != null) {
                                                val clipP = Path().apply {
                                                    addRoundRect(RoundRect(inset, inset, inset + inner, inset + inner, CornerRadius(8.dp.toPx())))
                                                }
                                                clipPath(clipP) {
                                                    val sc = max(inner / im.width, inner / im.height)
                                                    val sw = (inner / sc).roundToInt().coerceIn(1, im.width)
                                                    val sh = (inner / sc).roundToInt().coerceIn(1, im.height)
                                                    drawImage(
                                                        im,
                                                        IntOffset((im.width - sw) / 2, (im.height - sh) / 2), IntSize(sw, sh),
                                                        IntOffset(inset.roundToInt(), inset.roundToInt()),
                                                        IntSize(inner.roundToInt(), inner.roundToInt()),
                                                        filterQuality = FilterQuality.Medium
                                                    )
                                                }
                                            }
                                        }
                                )
                            }
                            Row(
                                Modifier.fillMaxWidth().padding(horizontal = padX, vertical = padY),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                BasicText(AppStrings.pick("Vị trí ảnh", "Photo location"), style = ts(blue, size1, 500), modifier = Modifier.weight(1f))
                                BasicText(AppStrings.pick("Điều chỉnh", "Adjust"), style = ts(blue, size1, 500))
                            }
                        }
                    }
                    if (d != null && (d.lat == null || d.lon == null)) {
                        Spacer(Modifier.height(DockSettings.viewerInfoGap.dp))
                        AddButton(AppStrings.pick("Thêm vị trí", "Add Location")) { }
                    }
                    Spacer(Modifier.height(DockSettings.viewerInfoGap.dp))
                    if (kws.isEmpty()) {
                        AddButton(AppStrings.pick("Thêm từ khoá", "Add Keywords")) { if (cur) openKeywords() }
                    } else {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .drawBehind { drawRoundRect(card, cornerRadius = CornerRadius(cardR.toPx())) }
                                .padding(horizontal = padX, vertical = padY),
                            verticalAlignment = Alignment.Top
                        ) {
                            ChipFlow(6.dp, 6.dp, Modifier.weight(1f)) {
                                kws.forEach { KeywordChip(it, false, gray2, blue, ts(fg, size2, 400)) }
                            }
                            Spacer(Modifier.width(12.dp))
                            BasicText(
                                AppStrings.pick("Sửa", "Edit"),
                                style = ts(blue, size1, weight1),
                                modifier = Modifier.pointerInput(Unit) { detectTapGestures { if (cur) openKeywords() } }
                            )
                        }
                    }
                }
            }
            }
            // The page of information: inside the touch area of the photos, so one finger moves both
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(with(density) { box.height.toDp() })
                    .offset {
                        val h = box.height.toFloat()
                        val ph = h * DockSettings.viewerInfoSplit / 100f
                        IntOffset(0, ((h - ph) + (1f - info) * ph - infoScroll * info).roundToInt())
                    }
            ) {
                for (pi in (index - 1)..(index + 1)) {
                    if (pi in 0 until req.count) androidx.compose.runtime.key(pi) { InfoPage(pi) }
                }
            }
        }

            }
            // The text: everything else is dimmed, and words can be picked by pressing and dragging
            val words = ocrWordsNow
            if (ocrOn && !words.isNullOrEmpty()) {
                val lineBoxes = remember(words) { ocrLineBoxes(words) }
                Box(
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer { compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.Offscreen }
                        .drawBehind {
                            pageRect(index, size.width, size.height, ocrTmp)
                            val x = ocrTmp[0]; val y = ocrTmp[1]; val w = ocrTmp[2]; val h = ocrTmp[3]
                            val pad = 3.dp.toPx()
                            drawRect(Color.Black.copy(alpha = 0.62f), Offset(x, y), androidx.compose.ui.geometry.Size(w, h))
                            for (b in lineBoxes) drawRoundRect(
                                Color.Black,
                                Offset(x + b[0] * w - pad, y + b[1] * h - pad),
                                androidx.compose.ui.geometry.Size((b[2] - b[0]) * w + 2 * pad, (b[3] - b[1]) * h + 2 * pad),
                                CornerRadius(5.dp.toPx()),
                                blendMode = androidx.compose.ui.graphics.BlendMode.Clear
                            )
                            if (selA >= 0) {
                                val lo = minOf(selA, selB).coerceIn(0, words.size - 1)
                                val hi = maxOf(selA, selB).coerceIn(0, words.size - 1)
                                for (i in lo..hi) {
                                    val wd = words[i]
                                    drawRoundRect(
                                        Color(0xFF0A84FF).copy(alpha = 0.40f),
                                        Offset(x + wd.l * w - 1.5.dp.toPx(), y + wd.t * h - 1.5.dp.toPx()),
                                        androidx.compose.ui.geometry.Size((wd.r - wd.l) * w + 3.dp.toPx(), (wd.b - wd.t) * h + 3.dp.toPx()),
                                        CornerRadius(3.dp.toPx())
                                    )
                                }
                            }
                        }
                        .pointerInput(words) {
                            fun hit(p: Offset): Int {
                                pageRect(index, size.width.toFloat(), size.height.toFloat(), ocrTmp)
                                val x = ocrTmp[0]; val y = ocrTmp[1]; val w = ocrTmp[2]; val h = ocrTmp[3]
                                val tol = 16.dp.toPx()
                                var best = -1
                                var bd = Float.MAX_VALUE
                                for (i in words.indices) {
                                    val wd = words[i]
                                    val dx = max(max(x + wd.l * w - p.x, p.x - (x + wd.r * w)), 0f)
                                    val dy = max(max(y + wd.t * h - p.y, p.y - (y + wd.b * h)), 0f)
                                    val d = kotlin.math.sqrt(dx * dx + dy * dy)
                                    if (d <= tol && d < bd) { bd = d; best = i }
                                }
                                return best
                            }
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                val slop = viewConfiguration.touchSlop
                                var moved = false
                                val res: Boolean? = withTimeoutOrNull<Boolean>(viewConfiguration.longPressTimeoutMillis) {
                                    while (true) {
                                        val ev = awaitPointerEvent()
                                        val c = ev.changes.firstOrNull { it.id == down.id } ?: return@withTimeoutOrNull false
                                        if (!c.pressed) return@withTimeoutOrNull false
                                        if ((c.position - down.position).getDistance() > slop) { moved = true; return@withTimeoutOrNull false }
                                    }
                                    @Suppress("UNREACHABLE_CODE") false
                                }
                                if (res == null) {
                                    // Pressed and held: start picking at the word under the finger
                                    val a = hit(down.position)
                                    if (a >= 0) {
                                        selA = a; selB = a; copied = false; selecting = true
                                        req.haptic(DockSettings.viewerHapticPercent)
                                        while (true) {
                                            val ev = awaitPointerEvent()
                                            val c = ev.changes.firstOrNull { it.id == down.id } ?: break
                                            c.consume()
                                            if (!c.pressed) break
                                            val j = hit(c.position)
                                            if (j >= 0) selB = j
                                        }
                                        selecting = false
                                    } else {
                                        while (true) {
                                            val ev = awaitPointerEvent()
                                            val c = ev.changes.firstOrNull { it.id == down.id } ?: break
                                            c.consume()
                                            if (!c.pressed) break
                                        }
                                    }
                                } else if (moved) {
                                    // A swipe: leave the picking mode so the photos can be moved again
                                    ocrOn = false; selA = -1; selB = -1
                                } else {
                                    // A tap clears what was picked
                                    selA = -1; selB = -1
                                }
                            }
                        }
                )
            }
        }

        // The status bar: solid black or white while the viewer is open, see-through only on the way out or full screen
        Box(
            Modifier
                .align(Alignment.TopStart)
                .fillMaxWidth()
                .height(topInset)
                .graphicsLayer { alpha = if (statusHidden) 0f else (t * (1f - imUi) * (1f - dP)).coerceIn(0f, 1f) }
                .drawBehind { drawRect(bgBase) }
        )

        // The text-recognition button, 15 dp inside the picture's bottom-right corner
        if (hasText && bareAlpha * (1f - imUi) * (1f - info) * ocrAlpha > 0.01f) {
            GlassButton(
                Modifier
                    .offset {
                        pageRect(index, box.width.toFloat(), box.height.toFloat(), ocrTmp)
                        val m = 15.dp.toPx()
                        val right = minOf(ocrTmp[0] + ocrTmp[2], box.width.toFloat())
                        val bottom = minOf(ocrTmp[1] + ocrTmp[3], box.height - bottomH.toFloat() - 8.dp.toPx())
                        IntOffset((right - m - DockSettings.viewerOcrBtnDp.dp.toPx()).roundToInt(), (bottom - m - DockSettings.viewerOcrBtnDp.dp.toPx()).roundToInt())
                    }
                    .size(DockSettings.viewerOcrBtnDp.dp)
                    .graphicsLayer { alpha = bareAlpha * (1f - imUi) * (1f - info) * ocrAlpha },
                onClick = {
                    ocrOn = !ocrOn
                    if (!ocrOn) { selA = -1; selB = -1 }
                },
                tint = if (ocrOn) Color(0xFF0A84FF).copy(alpha = (1f - DockSettings.viewerFillTransparency / 100f).coerceIn(0f, 1f)) else null
            ) { Glyph(ViewerTextScanIcon, DockSettings.viewerIconOcr.dp, tint = if (ocrOn) Color.White else fg) }
        }
        // Copy what was picked
        val selWords = ocrWordsNow
        if (ocrOn && selWords != null && selA >= 0 && !selecting && selA < selWords.size && selB < selWords.size) {
            val lo = minOf(selA, selB); val hi = maxOf(selA, selB)
            GlassButton(
                Modifier
                    .offset {
                        pageRect(index, box.width.toFloat(), box.height.toFloat(), ocrTmp)
                        val x = ocrTmp[0]; val y = ocrTmp[1]; val w = ocrTmp[2]; val h = ocrTmp[3]
                        var l = Float.MAX_VALUE; var tp = Float.MAX_VALUE; var r = 0f; var bt = 0f
                        for (i in lo..hi) {
                            val wd = selWords[i]
                            l = minOf(l, x + wd.l * w); tp = minOf(tp, y + wd.t * h)
                            r = maxOf(r, x + wd.r * w); bt = maxOf(bt, y + wd.b * h)
                        }
                        val pw = 110.dp.toPx(); val ph = 38.dp.toPx(); val gap = 10.dp.toPx()
                        val px = ((l + r) / 2f - pw / 2f).coerceIn(8.dp.toPx(), box.width - pw - 8.dp.toPx())
                        val above = tp - ph - gap
                        val py = if (above > topInset.toPx() + 8.dp.toPx()) above else bt + gap
                        IntOffset(px.roundToInt(), py.roundToInt())
                    }
                    .width(110.dp).height(38.dp),
                onClick = {
                    if (!copied) {
                        req.copyText(joinOcr(selWords, lo, hi))
                        req.haptic(DockSettings.viewerHapticPercent)
                        copied = true
                        scope.launch { kotlinx.coroutines.delay(900); selA = -1; selB = -1; copied = false }
                    }
                },
                horizontalPadding = 8.dp
            ) {
                BasicText(
                    if (copied) AppStrings.pick("Đã sao chép", "Copied") else AppStrings.pick("Sao chép", "Copy"),
                    maxLines = 1,
                    style = TextStyle(fg, 15.sp, fontFamily = AppFonts.family(500), fontSynthesis = FontSynthesis.None)
                )
            }
        }

        // Motion Photo badge under the top row
        if (curItem.isMotion && topAlpha > 0.01f) {
            Row(
                Modifier
                    .align(Alignment.TopStart)
                    .padding(top = topInset + (16f + 41f / 2f + btn / 2f).coerceAtLeast(0f).dp + 12.dp, start = 20.dp)
                    .graphicsLayer { alpha = topAlpha * (1f - info) }
            ) {
                GlassButton(Modifier.height(32.dp), onClick = { }, horizontalPadding = 10.dp) {
                    Glyph(if (curItem.isLive) ViewerLiveIcon else ViewerMotionPlayIcon, 18.dp)
                    Spacer(Modifier.width(5.dp))
                    BasicText(
                        if (curItem.isLive) "LIVE" else "Motion Photo",
                        maxLines = 1,
                        style = TextStyle(fg, 13.sp, fontFamily = AppFonts.family(500), fontSynthesis = FontSynthesis.None)
                    )
                    Spacer(Modifier.width(3.dp))
                    Box(
                        Modifier.size(12.dp).rotate(90f).paint(
                            rememberVectorPainter(ViewerChevronIcon),
                            colorFilter = ColorFilter.tint(fg.copy(alpha = 0.6f)),
                            contentScale = ContentScale.Fit
                        )
                    )
                }
            }
        }
        // Top row: back, date / place, more
        if (topAlpha > 0.01f) Row(
            Modifier
                .align(Alignment.TopStart)
                .fillMaxWidth()
                .padding(top = topInset)
                .padding(start = 20.dp, end = 20.dp, top = (16f + 41f / 2f - btn / 2f).coerceAtLeast(0f).dp)
                .graphicsLayer { alpha = topAlpha },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlassButton(
                Modifier.size(btn.dp),
                onClick = {
                    if (editing) { draftCaption = savedCaption; focusManager.clearFocus() } else close("nút quay lại")
                }
            ) {
                if (editing) Glyph(ViewerClearIcon, DockSettings.viewerClearIconDp.dp) else Glyph(ViewerBackIcon, DockSettings.viewerBackDp.dp, (-1).dp)
            }
            GlassButton(
                Modifier.width(DockSettings.viewerPillWidthDp.dp).height(btn.dp),
                onClick = { if (!closing && t >= 1f && !editing) setInfo(true) },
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
            Box(
                Modifier
                    .size(btn.dp)
                    .onGloballyPositioned { moreBounds = it.boundsInRoot() }
                    .graphicsLayer {
                        // The button goes when the menu's drop appears and comes back when the drop is taken in
                        alpha = if (editing) 1f else menuAnim.buttonAlpha
                        translationY = if (editing) 0f else menuAnim.buttonShiftDp * menuDensity
                        scaleX = if (editing) 1f else menuAnim.buttonScale
                        scaleY = if (editing) 1f else menuAnim.buttonScale
                    }
                    .then(morePress)
            ) {
                GlassButton(
                    Modifier.size(btn.dp),
                    onClick = {
                        if (editing) {
                            savedCaption = draftCaption
                            req.saveCaption(index, draftCaption)
                            focusManager.clearFocus()
                        }
                    },
                    tint = if (editing) DockSettings.tickColor() else null
                ) {
                    if (editing) Glyph(ViewerCheckIcon, DockSettings.viewerCheckIconDp.dp, tint = Color.White) else Glyph(EllipsisIcon, DockSettings.viewerIconMore.dp)
                }
            }
        }
        // While the menu is still leaving, the button's own glass is cut away and may not take touches:
        // this stands in its place, so it can be pressed again at once
        val moreLeaving by remember { derivedStateOf { menuAnim.buttonAlpha < 0.99f } }
        if (!editing && topAlpha > 0.5f && moreLeaving && moreBounds.width > 1f) Box(
            Modifier
                .zIndex(9f)
                .offset { IntOffset(moreBounds.left.roundToInt(), moreBounds.top.roundToInt()) }
                .size(with(LocalDensity.current) { moreBounds.width.toDp() })
                .then(morePress)
        )
        if (!editing && moreBounds.width > 1f && topAlpha > 0.01f) ViewerMenu(
            backdrop = pageBackdrop,
            anchorRight = moreBounds.right,
            anchorTop = moreBounds.top,
            anchorSize = moreBounds.width,
            open = menuOpen,
            hover = menuHover,
            touch = menuTouch,
            anim = menuAnim,
            motion = curItem.isMotion,
            onHover = { menuHover = it },
            onPick = menuPick,
            onDismiss = { menuOpen = false; menuHover = -1 },
            // the same paint as GlassButton
            buttonColor = {
                val dk = if (dark || menuSystemDark) 1f else im.coerceIn(0f, 1f)
                glassCloseColorMix(dk) ?: run {
                    if (menuSystemDark) surface else {
                        val lt = glassLightTint()
                        surface.compositeOver(lt.copy(alpha = lt.alpha * (1f - dk)))
                    }
                }
            }
        )

        // Bottom: the strip of every photo, then share, three joined buttons, delete
        if (bottomAlpha > 0.01f) Column(
            Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .onSizeChanged { bottomH = it.height }
                .navigationBarsPadding()
                .padding(bottom = 16.dp)
                .graphicsLayer { alpha = bottomAlpha }
        ) {
            if (info < 0.5f) Filmstrip(
                req = req,
                index = index,
                onPick = { i ->
                    if (i != index && !closing) {
                        pageOff = 0f
                        index = i
                    }
                },
                modifier = Modifier.fillMaxWidth().graphicsLayer { alpha = (1f - info * 2f).coerceIn(0f, 1f) }
            ) else Spacer(Modifier.fillMaxWidth().height(stripH.dp))
            Spacer(Modifier.height(10.dp))
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                horizontalArrangement = if (DockSettings.viewerMidW > 0f) Arrangement.SpaceBetween else Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassButton(Modifier.size(btn.dp), onClick = {
                    if (!closing && t >= 1f) {
                        val cur = index
                        scope.launch {
                            // Information open: it closes first, then the sheet comes up
                            if (info > 0.05f) {
                                setInfo(false)
                                kotlinx.coroutines.delay(AnimCurves.viewerInfo.durationMs.toLong() + 40L)
                            }
                            if (closing || index != cur) return@launch
                            pageRect(index, box.width.toFloat(), box.height.toFloat(), ocrTmp)
                            ShareSheetState.show(
                                req.count, index,
                                { k -> if (k in 0 until req.count) req.item(k).let { ShareItem(bestImg(k), it.isVideo, aspectOf(k)) } else null },
                                floatArrayOf(ocrTmp[0] + boxOrigin[0], ocrTmp[1] + boxOrigin[1], ocrTmp[2], ocrTmp[3], ocrTmp[4]),
                                req.shareTarget
                            )
                            val d = req.details(cur)
                            if (ShareSheetState.open) {
                                ShareSheetState.hasLocation = d?.lat != null && d.lon != null
                                ShareSheetState.duration = if (req.item(cur).isVideo) d?.stats?.getOrNull(1)?.text?.let { shortClock(it) } else null
                            }
                        }
                    }
                }) { Glyph(ViewerShareIcon, DockSettings.viewerIconShare.dp) }
                GlassButton(
                    (if (DockSettings.viewerMidW > 0f) Modifier.width(DockSettings.viewerMidW.dp) else Modifier.weight(1f))
                        .height(btn.dp),
                    onClick = { },
                    horizontalPadding = 4.dp
                ) {
                    for (icon in listOf(ViewerHeartIcon, ViewerInfoIcon, ViewerAdjustIcon)) {
                        val shown = if (icon === ViewerInfoIcon && info > 0.5f) ViewerInfoFillIcon else icon
                        Box(
                            Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .then(
                                    if (icon === ViewerInfoIcon) Modifier.pointerInput(Unit) {
                                        detectTapGestures { if (!closing && t >= 1f) setInfo(info < 0.5f) }
                                    } else Modifier
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Glyph(
                                shown,
                                when (icon) {
                                    ViewerHeartIcon -> DockSettings.viewerIconHeart.dp
                                    ViewerInfoIcon -> DockSettings.viewerIconInfo.dp
                                    else -> DockSettings.viewerIconAdjust.dp
                                }
                            )
                        }
                    }
                }
                GlassButton(Modifier.size(btn.dp), onClick = { /* delete comes later */ }) { Glyph(ViewerDeleteIcon, DockSettings.viewerIconDelete.dp) }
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
                            .graphicsLayer { alpha = 1f - scrubP; translationY = -scrubP * 24.dp.toPx() }
                            .pointerInput(video) {
                                detectTapGestures { if (scrubP < 0.5f) { if (video.playing) video.pause() else video.play() } }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (scrubP < 0.98f) Glyph(if (video.playing) ViewerPauseIcon else ViewerPlayIcon, DockSettings.viewerIconPlay.dp, shift = DockSettings.viewerPlayShiftDp.dp)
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
                                .graphicsLayer { alpha = scrubP; translationY = (1f - scrubP) * 24.dp.toPx() },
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
        if (kwP > 0.001f) {
            val sheetBg = if (dark) Color(0xFF1C1C1E) else Color(0xFFF2F2F7)
            val fieldBg = if (dark) Color(0xFF2C2C2E) else Color.White
            val kgray = Color(0xFF8E8E93)
            val kblue = Color(0xFF0A84FF)
            fun kts(c: Color, w: Int) = TextStyle(c, 17.sp, fontFamily = AppFonts.family(w), fontSynthesis = FontSynthesis.None)
            Box(
                Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = kwP }
                    .drawBehind { drawRect(Color.Black.copy(alpha = 0.32f)) }
                    .pointerInput(Unit) { detectTapGestures { } }
            )
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(top = topInset + 8.dp)
                    .graphicsLayer { translationY = (1f - kwP) * size.height + kwDrag }
                    .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                    .drawBehind { drawRect(sheetBg) }
                    .pointerInput(Unit) { detectTapGestures { } }
                    .padding(horizontal = 16.dp)
            ) {
                Box(Modifier.fillMaxWidth().padding(top = 16.dp).height(btn.dp), contentAlignment = Alignment.Center) {
                    BasicText(AppStrings.pick("Thêm từ khoá", "Add Keywords"), style = kts(fg, 600))
                    Box(Modifier.align(Alignment.CenterEnd)) {
                        GlassButton(
                            Modifier.size(btn.dp),
                            onClick = { closeKeywords(true) },
                            tint = DockSettings.tickColor()
                        ) { Glyph(ViewerCheckIcon, DockSettings.viewerCheckIconDp.dp, tint = Color.White) }
                    }
                }
                Spacer(Modifier.height(16.dp))
                Row(
                    Modifier
                        .fillMaxWidth()
                        .drawBehind { drawRoundRect(fieldBg, cornerRadius = CornerRadius(22.dp.toPx())) }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Column(Modifier.weight(1f)) {
                        if (kwDraft.isNotEmpty()) {
                            ChipFlow(6.dp, 6.dp, Modifier.fillMaxWidth()) {
                                kwDraft.forEachIndexed { k, s -> KeywordChip(s, kwSel && k == kwDraft.lastIndex, kgray, kblue, kts(fg, 400)) }
                            }
                            Spacer(Modifier.height(10.dp))
                        }
                        Box(Modifier.fillMaxWidth()) {
                            if (kwText.text.replace(KW_SENT, "").isEmpty()) {
                                BasicText(AppStrings.pick("Thêm từ khoá", "Add Keywords"), style = kts(kgray.copy(alpha = 0.8f), 400))
                            }
                            BasicTextField(
                                value = kwText,
                                onValueChange = { nv ->
                                    if (nv.text.isEmpty()) {
                                        // Backspace on an empty field: the last keyword turns blue, once more removes it
                                        if (kwDraft.isNotEmpty()) {
                                            if (kwSel) { kwDraft.removeAt(kwDraft.lastIndex); kwSel = false } else kwSel = true
                                        }
                                        kwReset()
                                    } else {
                                        kwSel = false
                                        kwText = if (!nv.text.startsWith(KW_SENT))
                                            nv.copy(text = KW_SENT + nv.text, selection = TextRange(nv.selection.start + 1, nv.selection.end + 1))
                                        else if (nv.selection.start < 1) nv.copy(selection = TextRange(1))
                                        else nv
                                    }
                                },
                                singleLine = true,
                                textStyle = kts(fg, 400),
                                cursorBrush = SolidColor(kblue),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                keyboardActions = KeyboardActions(onDone = { kwCommit() }),
                                modifier = Modifier.fillMaxWidth().focusRequester(kwFocus)
                            )
                        }
                    }
                    if (kwDraft.isNotEmpty()) {
                        Spacer(Modifier.width(8.dp))
                        Box(
                            Modifier
                                .size(24.dp)
                                .drawBehind {
                                    drawCircle(kgray.copy(alpha = 0.35f))
                                    val c = size.width / 2f; val d = size.width * 0.17f
                                    val sw = 1.6.dp.toPx()
                                    drawLine(fieldBg, Offset(c - d, c - d), Offset(c + d, c + d), sw)
                                    drawLine(fieldBg, Offset(c - d, c + d), Offset(c + d, c - d), sw)
                                }
                                .pointerInput(Unit) { detectTapGestures { kwDraft.clear(); kwSel = false } }
                        )
                    }
                }
            }
        }
    }
}

private const val KW_SENT = "\u200B"

private fun rubber(over: Float, span: Float): Float = (1f - 1f / (over * 0.55f / span + 1f)) * span

/** Keywords laid out left to right, wrapping to the next line. */
@Composable
private fun ChipFlow(hGap: Dp, vGap: Dp, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Layout(content, modifier) { measurables, constraints ->
        val hg = hGap.roundToPx(); val vg = vGap.roundToPx()
        val ps = measurables.map { it.measure(constraints.copy(minWidth = 0, minHeight = 0)) }
        var x = 0; var y = 0; var rowH = 0; var maxW = 0
        val pos = ArrayList<IntOffset>(ps.size)
        for (p in ps) {
            if (x > 0 && x + p.width > constraints.maxWidth) { x = 0; y += rowH + vg; rowH = 0 }
            pos.add(IntOffset(x, y))
            x += p.width + hg
            rowH = max(rowH, p.height)
            maxW = max(maxW, x - hg)
        }
        layout(if (constraints.hasBoundedWidth) constraints.maxWidth else maxW, y + rowH) {
            ps.forEachIndexed { k, p -> p.placeRelative(pos[k]) }
        }
    }
}

@Composable
private fun KeywordChip(text: String, selected: Boolean, gray: Color, blue: Color, style: TextStyle) {
    Box(
        Modifier
            .drawBehind { drawRoundRect(if (selected) blue else gray.copy(alpha = 0.22f), cornerRadius = CornerRadius(12.dp.toPx())) }
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) { BasicText(text, maxLines = 1, style = if (selected) style.copy(color = Color.White) else style) }
}

/**
 * The strip of every photo, drawn straight from one position along the strip: the photo at that
 * position is square and in the middle, the others 3:4. The finger moves the position 1:1, a
 * flick lets it coast, and it always settles with a photo exactly in the middle.
 */
@Composable
private fun Filmstrip(req: ViewerRequest, index: Int, onPick: (Int) -> Unit, modifier: Modifier) {
    val h = DockSettings.viewerStripHeightDp
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val last = (req.count - 1).coerceAtLeast(0)
    val currentIndex by rememberUpdatedState(index)
    val pick by rememberUpdatedState(onPick)
    var active by remember { mutableStateOf(false) }
    var virt by remember { mutableFloatStateOf(index.toFloat()) }
    var wpx by remember { mutableFloatStateOf(0f) }
    val job = remember { arrayOfNulls<Job>(1) }
    val lastPicked = remember { IntArray(1) { index } }
    val hPx = with(density) { h.dp.toPx() }
    val gapPx = with(density) { DockSettings.viewerStripGapDp.dp.toPx() }
    val slotPx = hPx * 0.75f + gapPx
    val radius = with(density) { 4.dp.toPx() }
    val cx = remember { FloatArray(32) }
    val cw = remember { FloatArray(32) }
    val reach = 14
    val shapePath = remember { Path() }

    /** Fills [cx] / [cw] for the photos around the position; returns the index of entry 0. */
    fun layoutItems(): Int {
        val k = kotlin.math.floor(virt).toInt()
        val first = k - reach
        val n = 2 * reach + 2
        for (j in 0 until n) {
            val d = abs((first + j) - virt)
            cw[j] = hPx * (0.75f + 0.25f * max(0f, 1f - d))
        }
        cx[reach] = 0f
        for (j in reach + 1 until n) cx[j] = cx[j - 1] + (cw[j - 1] + cw[j]) / 2f + gapPx
        for (j in reach - 1 downTo 0) cx[j] = cx[j + 1] - (cw[j] + cw[j + 1]) / 2f - gapPx
        val f = virt - k
        val ref = cx[reach] + f * (cx[reach + 1] - cx[reach])
        for (j in 0 until n) cx[j] = wpx / 2f + cx[j] - ref
        return first
    }

    /** The photo at the position comes to the front (and ticks). */
    fun follow() {
        val n = virt.roundToInt().coerceIn(0, last)
        if (n != lastPicked[0]) {
            lastPicked[0] = n
            if (n != currentIndex) {
                pick(n)
                req.haptic(DockSettings.viewerHapticPercent)
            }
        }
    }

    // Another photo chosen elsewhere (swiping the big picture): slide the strip to it
    LaunchedEffect(index) {
        lastPicked[0] = index
        if (!active) {
            animate(virt, index.toFloat(), animationSpec = spring(dampingRatio = 1f, stiffness = 400f)) { x, _ -> virt = x }
        }
    }
    // Small pictures for the photos near the middle
    LaunchedEffect(Unit) {
        snapshotFlow { virt.roundToInt() }.collectLatest { n ->
            kotlinx.coroutines.delay(50)
            coroutineScope {
                for (i in (n - 12).coerceAtLeast(0)..(n + 12).coerceAtMost(last)) launch { req.ensureThumb(i) }
            }
        }
    }

    Box(
        modifier
            .height(h.dp)
            .onSizeChanged { wpx = it.width.toFloat() }
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val slop = viewConfiguration.touchSlop
                    val tracker = VelocityTracker()
                    tracker.addPosition(down.uptimeMillis, down.position)
                    var dragging = false
                    var moved = 0f
                    var upPos = down.position
                    while (true) {
                        val ev = awaitPointerEvent()
                        val ch = ev.changes.firstOrNull { it.id == down.id } ?: break
                        upPos = ch.position
                        if (!ch.pressed) break
                        tracker.addPosition(ch.uptimeMillis, ch.position)
                        val dx = ch.position.x - ch.previousPosition.x
                        if (!dragging) {
                            moved += dx
                            if (abs(moved) > slop) {
                                dragging = true
                                job[0]?.cancel()
                                active = true
                            }
                        }
                        if (dragging) {
                            var dv = -dx * DockSettings.viewerStripSensPercent / 100f / slotPx
                            // Past either end it pulls back (rubber band)
                            if ((virt <= 0f && dv < 0f) || (virt >= last && dv > 0f)) dv *= 0.4f
                            virt += dv
                            follow()
                            ch.consume()
                        }
                    }
                    if (!dragging) {
                        // A tap on a small picture: go there
                        if (abs(upPos.x - down.position.x) <= slop) {
                            val first = layoutItems()
                            var hit = -1
                            for (j in 0 until 2 * reach + 2) {
                                if (abs(down.position.x - cx[j]) <= cw[j] / 2f) hit = first + j
                            }
                            if (hit in 0..last && hit != currentIndex) {
                                job[0]?.cancel()
                                job[0] = scope.launch {
                                    active = true
                                    animate(virt, hit.toFloat(), animationSpec = spring(dampingRatio = 1f, stiffness = 400f)) { x, _ ->
                                        virt = x
                                        follow()
                                    }
                                    active = false
                                }
                            }
                        }
                    } else {
                        val v = -tracker.calculateVelocity().x * DockSettings.viewerStripSensPercent / 100f *
                            DockSettings.viewerStripFlingPercent / 100f / slotPx
                        job[0] = scope.launch {
                            // Coasts on: fast at first, slower and slower, then stops
                            if (virt in 0f..last.toFloat() && abs(v) > 0.2f) {
                                androidx.compose.animation.core.AnimationState(virt, v).animateDecay(
                                    androidx.compose.animation.core.exponentialDecay<Float>(
                                        DockSettings.viewerStripFrictionPercent / 100f
                                    )
                                ) {
                                    virt = value
                                    follow()
                                    if (value < 0f || value > last) {
                                        virt = value.coerceIn(-0.6f, last + 0.6f)
                                        cancelAnimation()
                                    }
                                }
                            }
                            // Stretched past an end, or between two photos: settle with one in the middle
                            val target = virt.roundToInt().coerceIn(0, last).toFloat()
                            animate(virt, target, animationSpec = spring(dampingRatio = 0.8f, stiffness = 350f)) { x, _ ->
                                virt = x
                                follow()
                            }
                            active = false
                        }
                    }
                }
            }
            .drawBehind {
                if (wpx <= 0f) return@drawBehind
                val first = layoutItems()
                for (j in 0 until 2 * reach + 2) {
                    val i = first + j
                    if (i < 0 || i > last) continue
                    val x0 = cx[j] - cw[j] / 2f
                    if (x0 > size.width || x0 + cw[j] < 0f) continue
                    val img = req.thumb(i)
                    shapePath.reset()
                    shapePath.addRoundRect(RoundRect(x0, 0f, x0 + cw[j], size.height, CornerRadius(radius)))
                    clipPath(shapePath) {
                        if (img == null) {
                            drawRect(Color.Gray.copy(alpha = 0.25f), Offset(x0, 0f), androidx.compose.ui.geometry.Size(cw[j], size.height))
                        } else {
                            val scale = max(cw[j] / img.width, size.height / img.height)
                            val sw = (cw[j] / scale).roundToInt().coerceIn(1, img.width)
                            val sh = (size.height / scale).roundToInt().coerceIn(1, img.height)
                            drawImage(
                                img,
                                IntOffset((img.width - sw) / 2, (img.height - sh) / 2), IntSize(sw, sh),
                                IntOffset(x0.roundToInt(), 0),
                                IntSize(cw[j].roundToInt().coerceAtLeast(1), size.height.roundToInt().coerceAtLeast(1)),
                                filterQuality = FilterQuality.Low
                            )
                        }
                    }
                }
            }
    )
}

/** The biggest rectangle of this width / height ratio that fits the given area, centred in it. */
private fun fitRect(aspect: Float, x0: Float, y0: Float, w: Float, h: Float, out: FloatArray) {
    var fw = w
    var fh = fw / aspect
    if (fh > h) { fh = h; fw = fh * aspect }
    out[0] = x0 + (w - fw) / 2f; out[1] = y0 + (h - fh) / 2f; out[2] = fw; out[3] = fh
}
