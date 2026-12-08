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
import androidx.compose.foundation.Image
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
    /** e.g. "14 tháng 12" or "Ngày 14 tháng 12, 2024". */
    val dateText: String,
    /** e.g. "08:16". */
    val timeText: String,
    /** The picture; read while drawing, so it may change as sharper versions load. */
    val image: () -> ImageBitmap?,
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

    val dark = isSystemInDarkTheme()
    val bg = if (dark) Color.Black else Color.White
    val fg = if (dark) Color.White else Color.Black
    val pageBackdrop = rememberLayerBackdrop()
    val density = LocalDensity.current
    val btn = DockSettings.viewerButtonDp
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val chromeAlpha = ((t - 0.35f) / 0.65f).coerceIn(0f, 1f)
    val gray = (if (dark) DockSettings.viewerDarkGray else DockSettings.viewerLightGray) / 100f
    val surface = Color(gray, gray, gray, (1f - DockSettings.viewerTransparencyPercent / 100f) * 0.8f)
    val iconSize = (btn * 0.48f).dp

    @Composable
    fun Glyph(icon: ImageVector, size: androidx.compose.ui.unit.Dp = iconSize) {
        Box(
            Modifier.size(size).paint(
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
                .drawBehind {
                    drawRect(bg.copy(alpha = t))
                    val img = req.image() ?: return@drawBehind
                    val cx = req.cell[0]; val cy = req.cell[1]; val cw = req.cell[2]; val ch = req.cell[3]
                    if (cw < 1f || ch < 1f) return@drawBehind
                    // Where it ends up: the whole picture, as big as fits between the two button rows
                    val gap = 16.dp.toPx()
                    val top = topInset.toPx() + btn.dp.toPx() + 8.dp.toPx() + gap
                    val bottom = bottomInset.toPx() + btn.dp.toPx() + 16.dp.toPx() + gap
                    val availH = (size.height - top - bottom).coerceAtLeast(1f)
                    val a = req.aspect.coerceIn(0.1f, 10f)
                    var fw = size.width
                    var fh = fw / a
                    if (fh > availH) { fh = availH; fw = fh * a }
                    val fx = (size.width - fw) / 2f
                    val fy = top + (availH - fh) / 2f
                    val w = cw + (fw - cw) * t
                    val h = ch + (fh - ch) * t
                    val x = cx + (fx - cx) * t
                    val y = cy + (fy - cy) * t
                    val r = req.cornerDp.dp.toPx() * (1f - t)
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
        Row(
            Modifier
                .align(Alignment.TopStart)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(start = 16.dp, end = 16.dp, top = 8.dp)
                .graphicsLayer { alpha = chromeAlpha },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlassButton(Modifier.size(DockSettings.viewerBackDp.dp), onClick = { close() }) { Glyph(ViewerBackIcon, (DockSettings.viewerBackDp * 0.48f).dp) }
            GlassButton(
                Modifier.width(DockSettings.viewerPillWidthDp.dp).height(btn.dp),
                onClick = { },
                horizontalPadding = 12.dp
            ) {
                val size1 = (15f * btn / 44f).sp
                val size2 = (12f * btn / 44f).sp // 20% smaller than the line above
                val line1 = place ?: req.dateText
                val line2 = if (place != null) req.dateText + " " + req.timeText else req.timeText
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    BasicText(
                        line1, maxLines = 1,
                        style = TextStyle(fg, size1, fontFamily = AppFonts.family(DockSettings.selectWeight), fontSynthesis = FontSynthesis.None)
                    )
                    BasicText(
                        line2, maxLines = 1,
                        style = TextStyle(fg, size2, fontFamily = AppFonts.family(DockSettings.selectWeight), fontSynthesis = FontSynthesis.None)
                    )
                }
            }
            GlassButton(Modifier.size(btn.dp), onClick = { /* the menu comes later */ }) { Glyph(EllipsisIcon) }
        }

        // Bottom row: share, three joined buttons, delete
        Row(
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
