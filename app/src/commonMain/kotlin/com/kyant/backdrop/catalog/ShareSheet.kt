package com.kyant.backdrop.catalog

import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontSynthesis
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

/** What the share sheet shows and whether it is up. */
object ShareSheetState {
    var open by mutableStateOf(false)
    var thumb: ImageBitmap? by mutableStateOf(null)
    var count by mutableIntStateOf(1)

    fun show(thumb: ImageBitmap?, count: Int = 1) {
        this.thumb = thumb
        this.count = count
        open = true
    }

    fun hide() {
        open = false
    }
}

/**
 * Wraps the whole app. While the share sheet is up the page shrinks to the top (only its top two
 * corners rounded) and the sheet rises from the bottom, like a system share sheet.
 */
@Composable
fun ShareSheetHost(content: @Composable BoxScope.() -> Unit) {
    val open = ShareSheetState.open
    val light = !isSystemInDarkTheme()
    val scope = rememberCoroutineScope()
    var drag by remember { mutableFloatStateOf(0f) }
    var sheetH by remember { mutableFloatStateOf(1f) }
    val p by animateFloatAsState(
        if (open) 1f else 0f,
        tween(AnimCurves.shareSheet.durationMs, easing = AnimCurves.shareSheet.easing())
    )
    if (p <= 0.001f && drag != 0f) drag = 0f
    // How far the page is shrunk: it grows back as the sheet is pulled down
    fun eff(): Float = (p * (1f - (drag / sheetH).coerceIn(0f, 1f))).coerceIn(0f, 1f)

    val sheetBg = if (light) Color(0xFFF2F2F7) else Color(0xFF1C1C1E)
    val chipBg = if (light) Color.White else Color(0xFF2C2C2E)
    val fg = if (light) Color.Black else Color.White

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val e = eff()
                    val s = 1f - (1f - DockSettings.shareBgScale / 100f) * e
                    scaleX = s
                    scaleY = s
                    transformOrigin = TransformOrigin(0.5f, 0f)
                    translationY = 10.dp.toPx() * e
                    val r = DockSettings.shareBgCorner.dp.toPx() * e
                    shape = RoundedCornerShape(topStart = r, topEnd = r, bottomEnd = 0f, bottomStart = 0f)
                    clip = e > 0.001f
                }
        ) {
            content()
            if (p > 0.001f) {
                // A dim veil; a tap on the visible part of the page closes the sheet
                Box(
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer { alpha = eff() }
                        .background(Color.Black.copy(alpha = 0.3f))
                )
                Box(
                    Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) { detectTapGestures { ShareSheetState.hide() } }
                )
            }
        }

        if (p > 0.001f) {
            if (open) SearchBackHandler(true) { ShareSheetState.hide() }
            val pad = DockSettings.sharePad.dp
            val closeSize = DockSettings.shareClose.dp
            val sr = DockSettings.shareSheetCorner
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .fillMaxHeight(DockSettings.shareSheetHeight / 100f)
                    .onSizeChanged { sheetH = it.height.toFloat().coerceAtLeast(1f) }
                    .graphicsLayer { translationY = (1f - p) * size.height + drag * p }
                    .clip(RoundedCornerShape(topStart = sr.dp, topEnd = sr.dp))
                    .background(sheetBg)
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
                // The picked photo, its title and the Options button
                Row(
                    Modifier.align(Alignment.TopStart).padding(start = pad, top = pad),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val t = ShareSheetState.thumb
                    val tm = Modifier.size(closeSize * 2).clip(RoundedCornerShape(DockSettings.shareThumbR.dp))
                    if (t != null) Image(t, null, tm, contentScale = ContentScale.Crop)
                    else Box(tm.background(fg.copy(alpha = 0.1f)))
                    Column(Modifier.padding(start = 16.dp), verticalArrangement = Arrangement.spacedBy(pad)) {
                        val n = ShareSheetState.count
                        BasicText(
                            AppStrings.pick("Đã chọn $n ảnh", if (n == 1) "1 Photo Selected" else "$n Photos Selected"),
                            maxLines = 1,
                            style = TextStyle(fg, 17.sp, fontFamily = AppFonts.family(600), fontSynthesis = FontSynthesis.None)
                        )
                        Row(
                            Modifier
                                .height(34.dp)
                                .clip(RoundedCornerShape(50))
                                .background(chipBg)
                                .clickable(interactionSource = null, indication = null) { }
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            BasicText(
                                AppStrings.pick("Tùy chọn", "Options"),
                                maxLines = 1,
                                style = TextStyle(fg, 17.sp, fontFamily = AppFonts.family(400), fontSynthesis = FontSynthesis.None)
                            )
                            Box(
                                Modifier.padding(start = 4.dp).size(14.dp).paint(
                                    rememberVectorPainter(ViewerChevronIcon),
                                    colorFilter = ColorFilter.tint(fg.copy(alpha = 0.5f)),
                                    contentScale = ContentScale.Fit
                                )
                            )
                        }
                    }
                }
                // Close, the same distance from the top and the right edge
                Box(
                    Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = pad, end = pad)
                        .size(closeSize)
                        .clip(CircleShape)
                        .background(chipBg)
                        .clickable(interactionSource = null, indication = null) { ShareSheetState.hide() },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        Modifier.size(closeSize * 0.5f).paint(
                            rememberVectorPainter(ViewerClearIcon),
                            colorFilter = ColorFilter.tint(fg),
                            contentScale = ContentScale.Fit
                        )
                    )
                }
            }
        }
    }
}
