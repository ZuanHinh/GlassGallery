package com.kyant.backdrop.catalog

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontSynthesis
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.catalog.components.LiquidButton
import kotlinx.coroutines.launch
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/** What the viewer needs to open one photo (filled in by the photo grid). */
class ViewerRequest(
    val index: Int,
    /** The photo's cell in the grid: x, y, width, height in px. */
    val cell: FloatArray,
    /** Width / height of the whole picture. */
    val aspect: Float,
    /** Corner radius (dp) of the cell. */
    val cornerDp: Float,
    /** Strength (0..1) of the dimming that was behind the photo when it opened from a hold. */
    val startDim: Float = 0f,
    /** e.g. "14 tháng 12" or "Ngày 14 tháng 12, 2024". */
    val dateText: String,
    /** e.g. "08:16". */
    val timeText: String,
    /** The picture; read while drawing, so it may change as sharper versions load. */
    val image: () -> ImageBitmap?,
    /** The picture at full resolution (loaded after the viewer opens). */
    val full: suspend () -> ImageBitmap?,
    /** Where it was taken (from EXIF), or null. */
    val place: suspend () -> String?
)

/**
 * Full-screen photo viewer: the tapped photo grows from its cell to fit the screen on a white (or
 * black) page, with glass buttons around it. The back button shrinks it back into its cell.
 */
@Composable
fun PhotoViewerOverlay(controller: PhotoGridController) {
    val req = controller.viewer ?: return
    val scope = rememberCoroutineScope()
    var t by remember(req) { mutableFloatStateOf(0f) }
    var closing by remember(req) { mutableStateOf(false) }
    val ease = remember(
        DockSettings.pinchCurveX1, DockSettings.pinchCurveY1, DockSettings.pinchCurveX2, DockSettings.pinchCurveY2
    ) {
        CubicBezierEasing(
            DockSettings.pinchCurveX1 / 100f, DockSettings.pinchCurveY1 / 100f,
            DockSettings.pinchCurveX2 / 100f, DockSettings.pinchCurveY2 / 100f
        )
    }
    LaunchedEffect(req) {
        animate(0f, 1f, animationSpec = tween(DockSettings.viewerOpenMs.toInt().coerceAtLeast(60), easing = ease)) { v, _ -> t = v }
    }
    fun close() {
        if (closing) return
        closing = true
        scope.launch {
            animate(t, 0f, animationSpec = tween(DockSettings.viewerOpenMs.toInt().coerceAtLeast(60), easing = ease)) { v, _ -> t = v }
            controller.viewer = null
        }
    }
    var place by remember(req) { mutableStateOf<String?>(null) }
    LaunchedEffect(req) { place = req.place() }
    var full by remember(req) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(req) { full = req.full() }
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

    val dark = isSystemInDarkTheme()
    val bgBase = if (dark) Color.Black else Color.White
    val bg = lerp(bgBase, Color.Black, im)
    val fg = if (dark) Color.White else Color.Black
    val pageBackdrop = rememberLayerBackdrop()
    val density = LocalDensity.current
    val btn = DockSettings.viewerButtonDp
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val chromeAlpha = ((t - 0.35f) / 0.65f).coerceIn(0f, 1f) * (1f - im)
    val gray = (if (dark) DockSettings.viewerDarkGray else DockSettings.viewerLightGray) / 100f
    val surface = Color(gray, gray, gray, (1f - DockSettings.viewerTransparencyPercent / 100f) * 0.8f)
    val iconSize = (btn * 0.48f).dp

    @Composable
    fun Glyph(icon: ImageVector, size: androidx.compose.ui.unit.Dp = iconSize, shift: androidx.compose.ui.unit.Dp = 0.dp) {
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
        horizontalPadding: androidx.compose.ui.unit.Dp = 0.dp,
        content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit
    ) {
        LiquidButton(
            onClick = onClick,
            backdrop = pageBackdrop,
            modifier = modifier,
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
        // The page and the photo: what the glass buttons look through
        Box(
            Modifier
                .fillMaxSize()
                .layerBackdrop(pageBackdrop)
                .onSizeChanged { box = it }
                .pointerInput(req) {
                    detectTransformGestures { centroid, pan, zm, _ ->
                        if (closing || t < 1f) return@detectTransformGestures
                        val img = full ?: req.image() ?: return@detectTransformGestures
                        val a = (img.width.toFloat() / img.height).coerceIn(0.05f, 20f)
                        val fit = FloatArray(4)
                        fitRect(a, 0f, 0f, size.width.toFloat(), size.height.toFloat(), fit)
                        val z0 = zoom
                        val z1 = (z0 * zm).coerceIn(1f, 8f)
                        val cxs = size.width / 2f; val cys = size.height / 2f
                        val nx = centroid.x + pan.x - cxs - (centroid.x - cxs - panX) * z1 / z0
                        val ny = centroid.y + pan.y - cys - (centroid.y - cys - panY) * z1 / z0
                        val ox = (fit[2] * z1 - size.width) / 2f
                        val oy = (fit[3] * z1 - size.height) / 2f
                        zoom = z1
                        panX = if (ox <= 0f) 0f else nx.coerceIn(-ox, ox)
                        panY = if (oy <= 0f) 0f else ny.coerceIn(-oy, oy)
                        if (z1 > 1.02f && !immersive) immersive = true
                    }
                }
                .pointerInput(req) {
                    detectTapGestures(
                        onTap = { if (!closing && t >= 1f) immersive = !immersive },
                        onDoubleTap = { p ->
                            if (closing || t < 1f) return@detectTapGestures
                            if (immersive) {
                                immersive = false
                            } else {
                                immersive = true
                                val img = full ?: req.image()
                                val a = if (img == null) 1f else (img.width.toFloat() / img.height).coerceIn(0.05f, 20f)
                                val fit = FloatArray(4)
                                fitRect(a, 0f, 0f, size.width.toFloat(), size.height.toFloat(), fit)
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
                    if (req.startDim > 0f) drawRect(bgBase.copy(alpha = req.startDim * (1f - t)))
                    drawRect(bg.copy(alpha = t))
                    val img = full ?: req.image() ?: return@drawBehind
                    val cx = req.cell[0]; val cy = req.cell[1]; val cw = req.cell[2]; val ch = req.cell[3]
                    if (cw < 1f || ch < 1f) return@drawBehind
                    val a = (img.width.toFloat() / img.height).coerceIn(0.05f, 20f)
                    val gap = 16.dp.toPx()
                    val top = topInset.toPx() + btn.dp.toPx() + 8.dp.toPx() + gap
                    val bottom = bottomInset.toPx() + btn.dp.toPx() + 16.dp.toPx() + gap
                    // Normal-shaped pictures fill the screen; very tall / wide ones sit between the buttons
                    // Portrait phone: only pictures taller than 9:16 are shrunk and rounded; landscape
                    // phone: only those wider than 16:9
                    val long = if (size.width <= size.height) a <= 9f / 16f else a >= 16f / 9f
                    val fit = FloatArray(4)
                    fitRect(a, 0f, 0f, size.width, size.height, fit)
                    val band = FloatArray(4)
                    fitRect(a, 0f, top, size.width, (size.height - top - bottom).coerceAtLeast(1f), band)
                    val base = if (long) band else fit
                    val baseR = if (long) DockSettings.viewerRadiusDp.dp.toPx() else 0f
                    val fx = base[0] + (fit[0] - base[0]) * im
                    val fy = base[1] + (fit[1] - base[1]) * im
                    val fw = base[2] + (fit[2] - base[2]) * im
                    val fh = base[3] + (fit[3] - base[3]) * im
                    val rFinal = baseR * (1f - im)
                    var w = cw + (fw - cw) * t
                    var h = ch + (fh - ch) * t
                    var x = cx + (fx - cx) * t
                    var y = cy + (fy - cy) * t
                    val r = req.cornerDp.dp.toPx() * (1f - t) + rFinal * t
                    if (zoom > 1f) {
                        val mx = x + w / 2f; val my = y + h / 2f
                        w *= zoom; h *= zoom
                        x = mx + panX - w / 2f; y = my + panY - h / 2f
                    }
                    val scale = max(w / img.width, h / img.height)
                    val sw = (w / scale).roundToInt().coerceIn(1, img.width)
                    val sh = (h / scale).roundToInt().coerceIn(1, img.height)
                    val path = Path().apply { addRoundRect(RoundRect(x, y, x + w, y + h, CornerRadius(r))) }
                    clipPath(path) {
                        if (img.hasAlpha) drawRect(bg, Offset(x, y), androidx.compose.ui.geometry.Size(w, h))
                        drawImage(
                            img, IntOffset((img.width - sw) / 2, (img.height - sh) / 2), IntSize(sw, sh),
                            IntOffset(x.roundToInt(), y.roundToInt()),
                            IntSize(w.roundToInt().coerceAtLeast(1), h.roundToInt().coerceAtLeast(1)),
                            filterQuality = FilterQuality.Medium
                        )
                    }
                }
        )

        // Top row: back, date / place, more
        if (im < 0.98f) Row(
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
                val line1 = place ?: req.dateText
                val line2 = if (place != null) req.dateText + " " + req.timeText else req.timeText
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

        // Bottom row: share, three joined buttons, delete
        if (im < 0.98f) Row(
            Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                .graphicsLayer { alpha = chromeAlpha },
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
}

/** The biggest rectangle of this width / height ratio that fits the given area, centred in it. */
private fun fitRect(aspect: Float, x0: Float, y0: Float, w: Float, h: Float, out: FloatArray) {
    var fw = w
    var fh = fw / aspect
    if (fh > h) { fh = h; fw = fh * aspect }
    out[0] = x0 + (w - fw) / 2f; out[1] = y0 + (h - fh) / 2f; out[2] = fw; out[3] = fh
}
