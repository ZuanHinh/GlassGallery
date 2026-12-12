package com.kyant.backdrop.catalog

import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.input.pointer.pointerInput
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
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.catalog.components.LiquidButton
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class ShareItem(val image: ImageBitmap?, val isVideo: Boolean)

/** What the share sheet shows and whether it is up. */
object ShareSheetState {
    var open by mutableStateOf(false)
    /** The picture before, the picture itself and the one after it (whichever exist). */
    var items: List<ShareItem> by mutableStateOf(emptyList())
    /** Which of [items] was shared; it starts picked. */
    var center by mutableIntStateOf(0)
    var picked: Set<Int> by mutableStateOf(emptySet())
    var hasLocation by mutableStateOf(false)
    /** "0:14" for a video, else null. */
    var duration: String? by mutableStateOf(null)
    /** Where the picture was on screen (x, y, w, h, corner radius, all px); null = it just appears. */
    var from: FloatArray? by mutableStateOf(null)

    fun show(items: List<ShareItem>, center: Int, from: FloatArray? = null) {
        this.items = items
        this.center = center
        this.picked = setOf(center)
        this.hasLocation = false
        this.duration = null
        this.from = from
        open = true
    }

    fun hide() {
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
    val p by animateFloatAsState(
        if (open) 1f else 0f,
        tween(AnimCurves.shareSheet.durationMs, easing = AnimCurves.shareSheet.easing())
    )
    if (p <= 0.001f && drag != 0f) drag = 0f

    val sheetBg = if (light) Color(0xFFF2F2F7) else Color(0xFF1C1C1E)
    val fg = if (light) Color.Black else Color.White
    val sheetBackdrop = rememberLayerBackdrop()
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
            if (open) SearchBackHandler(true) { ShareSheetState.hide() }

            val pad = DockSettings.sharePad.dp
            val closeSize = DockSettings.shareClose.dp
            val sr = DockSettings.shareSheetCorner
            val items = ShareSheetState.items
            val picked = ShareSheetState.picked
            val dragY = drag * p

            Box(
                Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .onSizeChanged { sheetH = it.height.toFloat().coerceAtLeast(1f) }
                    .graphicsLayer { translationY = (1f - p) * size.height + dragY }
                    .clip(RoundedCornerShape(topStart = sr.dp, topEnd = sr.dp))
                    .pointerInput(Unit) {
                        detectVerticalDragGestures(
                            onDragEnd = {
                                if (drag > sheetH * 0.25f) ShareSheetState.hide()
                                else {
                                    val from = drag
                                    scope.launch { animate(from, 0f, animationSpec = tween(200)) { v, _ -> drag = v } }
                                }
                            },
                            onDragCancel = { drag = 0f }
                        ) { _, dy -> drag = (drag + dy).coerceAtLeast(0f) }
                    }
            ) {
                Box(Modifier.fillMaxSize().layerBackdrop(sheetBackdrop)) {
                    Box(Modifier.fillMaxSize().background(sheetBg))
                }
                // Title block: the first picked photo, how many are picked, and the Options button
                val pickedItems = picked.sorted().mapNotNull { items.getOrNull(it) }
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
                        n == 0 -> AppStrings.pick("Chưa chọn", "None Selected")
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
                        if (n == 1 && (ShareSheetState.hasLocation || ShareSheetState.duration != null) && picked.contains(ShareSheetState.center)) {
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
                            onClick = { },
                            backdrop = sheetBackdrop,
                            modifier = Modifier.height(40.dp),
                            surfaceColor = glass,
                            blurDp = DockSettings.viewerBlurDp,
                            horizontalPadding = 16.dp,
                            highlightAngle = DockSettings.buttonHighlightAngle,
                            highlightBrightness = DockSettings.viewerHighlightBrightness / 100f,
                            refraction = DockSettings.viewerRefractionPercent / 100f,
                            dampingRatio = DockSettings.buttonDampingRatio,
                            dragLimit = DockSettings.viewerDragLimitDp.dp
                        ) {
                            BasicText(
                                AppStrings.pick("Tùy chọn", "Options"), maxLines = 1,
                                style = TextStyle(fg, 17.sp, fontFamily = AppFonts.family(400), fontSynthesis = FontSynthesis.None)
                            )
                            Box(Modifier.padding(start = 6.dp)) { Ico(ViewerChevronIcon, 14.dp, fg.copy(alpha = 0.5f)) }
                        }
                    }
                }
                // Close, the same distance from the top and the right edge
                LiquidButton(
                    onClick = { ShareSheetState.hide() },
                    backdrop = sheetBackdrop,
                    modifier = Modifier.align(Alignment.TopEnd).padding(top = pad, end = pad).size(closeSize),
                    surfaceColor = glass,
                    blurDp = DockSettings.viewerBlurDp,
                    highlightAngle = DockSettings.buttonHighlightAngle,
                    highlightBrightness = DockSettings.viewerHighlightBrightness / 100f,
                    refraction = DockSettings.viewerRefractionPercent / 100f,
                    dampingRatio = DockSettings.buttonDampingRatio,
                    dragLimit = DockSettings.viewerDragLimitDp.dp
                ) { Ico(ViewerClearIcon, closeSize * 0.5f, fg) }
            }

            // The big pictures: the shared one flies in from where it was, the others slide in from the sides
            if (root.width > 0 && items.isNotEmpty()) {
                val topPx = WindowInsets.statusBars.getTop(density).toFloat()
                val padPx = with(density) { pad.toPx() }
                val gapPx = with(density) { 8.dp.toPx() }
                val headPx = with(density) { (closeSize * 2).toPx() }
                val w = root.width - 2f * padPx
                val h = w * 0.88f
                val fx = padPx
                val fy = topPx + padPx + headPx + padPx + dragY
                val frm = ShareSheetState.from
                val bigR = with(density) { 24.dp.toPx() }
                val side = ((p - 0.5f) / 0.5f).coerceIn(0f, 1f)
                for ((i, it) in items.withIndex()) {
                    val isCenter = i == ShareSheetState.center
                    var x: Float; var y: Float; var ww: Float; var hh: Float; var rr: Float; var a: Float
                    if (isCenter) {
                        if (frm != null) {
                            x = frm[0] + (fx - frm[0]) * p; y = frm[1] + (fy - frm[1]) * p
                            ww = frm[2] + (w - frm[2]) * p; hh = frm[3] + (h - frm[3]) * p
                            rr = frm[4] + (bigR - frm[4]) * p; a = 1f
                        } else {
                            x = fx; y = fy; ww = w; hh = h; rr = bigR; a = p
                        }
                    } else {
                        val dir = i - ShareSheetState.center
                        val restX = fx + dir * (w + gapPx)
                        x = restX + dir * root.width * (1f - side)
                        y = fy; ww = w; hh = h; rr = bigR; a = 1f
                    }
                    Box(
                        Modifier
                            .offset { IntOffset(x.roundToInt(), y.roundToInt()) }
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
                        val im = it.image
                        if (im != null) Image(im, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                        // The selection circle: a white ring, filled blue with a tick when picked
                        val on = picked.contains(i)
                        Box(
                            Modifier
                                .align(Alignment.BottomEnd)
                                .padding(10.dp)
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(if (on) Color(0xFF0A84FF) else Color.Black.copy(alpha = 0.12f))
                                .border(2.dp, Color.White, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (on) Ico(ViewerCheckIcon, 14.dp, Color.White)
                        }
                    }
                }
            }
        }
    }
}
