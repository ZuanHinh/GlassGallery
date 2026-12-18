package com.kyant.backdrop.catalog

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.roundToInt

/** A colour made of four settings: red, green, blue (0-255) and opacity (0-100). */
class ColorPickerSpec(val title: String, val r: String, val g: String, val b: String, val a: String)

private fun hsl(h: Float, s: Float, l: Float): Color {
    val c = (1f - abs(2f * l - 1f)) * s
    val hp = (h % 360f) / 60f
    val x = c * (1f - abs(hp % 2f - 1f))
    val r1: Float
    val g1: Float
    val b1: Float
    if (hp < 1f) { r1 = c; g1 = x; b1 = 0f }
    else if (hp < 2f) { r1 = x; g1 = c; b1 = 0f }
    else if (hp < 3f) { r1 = 0f; g1 = c; b1 = x }
    else if (hp < 4f) { r1 = 0f; g1 = x; b1 = c }
    else if (hp < 5f) { r1 = x; g1 = 0f; b1 = c }
    else { r1 = c; g1 = 0f; b1 = x }
    val m = l - c / 2f
    return Color((r1 + m).coerceIn(0f, 1f), (g1 + m).coerceIn(0f, 1f), (b1 + m).coerceIn(0f, 1f))
}

private val GRID_HUES = listOf(195f, 220f, 250f, 280f, 335f, 5f, 25f, 40f, 50f, 65f, 80f, 110f)
private val GRID_LIGHTS = listOf(0.14f, 0.25f, 0.34f, 0.45f, 0.55f, 0.65f, 0.75f, 0.85f, 0.93f)

private fun gridColor(col: Int, row: Int): Color {
    if (row == 0) {
        val v = 1f - col / 11f
        return Color(v, v, v)
    }
    return hsl(GRID_HUES[col], 1f, GRID_LIGHTS[row - 1])
}

private fun DrawScope.drawChecker(topLeft: Offset, area: Size, cell: Float) {
    val cols = ceil(area.width / cell).toInt()
    val rows = ceil(area.height / cell).toInt()
    clipRect(topLeft.x, topLeft.y, topLeft.x + area.width, topLeft.y + area.height) {
        for (row in 0 until rows) {
            for (col in 0 until cols) {
                drawRect(
                    if ((row + col) % 2 == 0) Color(0xFFCFCFCF) else Color.White,
                    Offset(topLeft.x + col * cell, topLeft.y + row * cell),
                    Size(cell, cell)
                )
            }
        }
    }
}

/** A small preview of a colour over a chequerboard, so its opacity can be seen. */
@Composable
fun ColorSwatch(r: Int, g: Int, b: Int, a: Int, modifier: Modifier = Modifier, corner: Int = 10) {
    Canvas(modifier.clip(RoundedCornerShape(corner.dp))) {
        drawChecker(Offset.Zero, size, 8.dp.toPx())
        drawRect(Color(r / 255f, g / 255f, b / 255f, a / 100f))
    }
}

@Composable
private fun ChannelSlider(value: Int, max: Int, brush: Brush, checker: Boolean, onChange: (Int) -> Unit) {
    val density = LocalDensity.current
    var w by remember { mutableIntStateOf(0) }
    val rPx = with(density) { 15.dp.toPx() }
    fun at(x: Float): Int {
        val span = (w - 2f * rPx).coerceAtLeast(1f)
        return (((x - rPx) / span) * max).roundToInt().coerceIn(0, max)
    }
    Box(
        Modifier
            .fillMaxWidth()
            .height(30.dp)
            .onSizeChanged { w = it.width }
            .pointerInput(max) { detectTapGestures { o -> onChange(at(o.x)) } }
            .pointerInput(max) {
                detectDragGestures(onDragStart = { o -> onChange(at(o.x)) }) { change, _ -> onChange(at(change.position.x)) }
            }
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val h = size.height
            val trackH = h * 0.62f
            val top = (h - trackH) / 2f
            val path = Path().apply {
                addRoundRect(RoundRect(0f, top, size.width, top + trackH, CornerRadius(trackH / 2f)))
            }
            clipPath(path) {
                if (checker) drawChecker(Offset(0f, top), Size(size.width, trackH), 6.dp.toPx())
                drawRect(brush, Offset(0f, top), Size(size.width, trackH))
            }
            val r = h / 2f
            val cx = r + (value / max.toFloat()) * (size.width - 2f * r)
            drawCircle(Color.White, r - 1.dp.toPx(), Offset(cx, r))
            drawCircle(Color(0x33000000), r - 1.dp.toPx(), Offset(cx, r), style = Stroke(1.dp.toPx()))
        }
    }
}

/**
 * Bottom sheet that picks a colour, in the style of the iOS colour picker: a grid of colours, a
 * hue/brightness spectrum, or sliders, plus an opacity slider and a preview.
 */
@Composable
fun ColorPickerSheet(
    title: String,
    initial: IntArray,
    dark: Boolean,
    accent: Color,
    onCancel: () -> Unit,
    onApply: (IntArray) -> Unit
) {
    val bold = AppFonts.family(700)
    val regular = AppFonts.family(400)
    var r by remember { mutableIntStateOf(initial[0]) }
    var g by remember { mutableIntStateOf(initial[1]) }
    var b by remember { mutableIntStateOf(initial[2]) }
    var a by remember { mutableIntStateOf(initial[3]) }
    var mode by remember { mutableIntStateOf(0) }
    val shown = remember { Animatable(0f) }
    LaunchedEffect(Unit) { shown.animateTo(1f, tween(300)) }
    SheetBackHandler(enabled = true, onProgress = {}, onCommit = onCancel, onCancel = {})

    val sheetBg = if (dark) Color(0xFF1F1F21) else Color(0xFFF2F2F7)
    val chip = if (dark) Color(0xFF3A3A3C) else Color(0xFFE0E0E5)
    val text = if (dark) Color.White else Color.Black
    fun setRgb(c: Color) {
        r = (c.red * 255f).roundToInt().coerceIn(0, 255)
        g = (c.green * 255f).roundToInt().coerceIn(0, 255)
        b = (c.blue * 255f).roundToInt().coerceIn(0, 255)
    }
    val current = Color(r / 255f, g / 255f, b / 255f)

    Box(Modifier.fillMaxSize()) {
        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.45f * shown.value))
                .pointerInput(Unit) { detectTapGestures { onCancel() } }
        )
        Column(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .graphicsLayer { translationY = (1f - shown.value) * size.height }
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(sheetBg)
                .pointerInput(Unit) { detectTapGestures { } }
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header: cancel, title, apply
            Box(Modifier.fillMaxWidth().height(44.dp)) {
                Box(
                    Modifier
                        .align(Alignment.CenterStart)
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(chip)
                        .clickable { onCancel() },
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(Modifier.size(18.dp)) {
                        val s = 2.5.dp.toPx()
                        drawLine(text, Offset(0f, 0f), Offset(size.width, size.height), s, StrokeCap.Round)
                        drawLine(text, Offset(size.width, 0f), Offset(0f, size.height), s, StrokeCap.Round)
                    }
                }
                BasicText(
                    title,
                    modifier = Modifier.align(Alignment.Center),
                    style = TextStyle(text, 19.sp, fontFamily = bold, textAlign = TextAlign.Center)
                )
                Box(
                    Modifier
                        .align(Alignment.CenterEnd)
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(accent)
                        .clickable { onApply(intArrayOf(r, g, b, a)) },
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(Modifier.size(20.dp)) {
                        val path = Path().apply {
                            moveTo(0f, size.height * 0.55f)
                            lineTo(size.width * 0.38f, size.height * 0.92f)
                            lineTo(size.width, size.height * 0.08f)
                        }
                        drawPath(path, Color.White, style = Stroke(2.8.dp.toPx(), cap = StrokeCap.Round))
                    }
                }
            }

            // Tabs
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(50)).background(chip).padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                listOf(
                    AppStrings.pick("Lưới", "Grid"),
                    AppStrings.pick("Quang phổ", "Spectrum"),
                    AppStrings.pick("Thanh trượt", "Sliders")
                ).forEachIndexed { i, label ->
                    Box(
                        Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(50))
                            .background(if (mode == i) (if (dark) Color(0xFF6E6E73) else Color.White) else Color.Transparent)
                            .clickable { mode = i }
                            .padding(vertical = 9.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        BasicText(label, style = TextStyle(text, 16.sp, fontFamily = if (mode == i) bold else regular))
                    }
                }
            }

            when (mode) {
                0 -> {
                    var sz by remember { mutableStateSize() }
                    fun pick(o: Offset) {
                        if (sz.width <= 0 || sz.height <= 0) return
                        val col = (o.x / sz.width * 12f).toInt().coerceIn(0, 11)
                        val row = (o.y / sz.height * 10f).toInt().coerceIn(0, 9)
                        setRgb(gridColor(col, row))
                    }
                    Canvas(
                        Modifier
                            .fillMaxWidth()
                            .aspectRatio(12f / 10f)
                            .clip(RoundedCornerShape(18.dp))
                            .onSizeChanged { sz = it }
                            .pointerInput(Unit) { detectTapGestures { pick(it) } }
                            .pointerInput(Unit) {
                                detectDragGestures(onDragStart = { pick(it) }) { change, _ -> pick(change.position) }
                            }
                    ) {
                        val cw = size.width / 12f
                        val ch = size.height / 10f
                        for (row in 0 until 10) {
                            for (col in 0 until 12) {
                                drawRect(
                                    gridColor(col, row),
                                    Offset(col * cw, row * ch),
                                    Size(cw + 0.6f, ch + 0.6f)
                                )
                            }
                        }
                    }
                }
                1 -> {
                    var sz by remember { mutableStateSize() }
                    fun pick(o: Offset) {
                        if (sz.width <= 0 || sz.height <= 0) return
                        val hue = (o.x / sz.width).coerceIn(0f, 1f) * 359f
                        val t = (o.y / sz.height).coerceIn(0f, 1f)
                        val base = hsl(hue, 1f, 0.5f)
                        setRgb(if (t < 0.5f) lerp(Color.White, base, t * 2f) else lerp(base, Color.Black, (t - 0.5f) * 2f))
                    }
                    Canvas(
                        Modifier
                            .fillMaxWidth()
                            .height(250.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .onSizeChanged { sz = it }
                            .pointerInput(Unit) { detectTapGestures { pick(it) } }
                            .pointerInput(Unit) {
                                detectDragGestures(onDragStart = { pick(it) }) { change, _ -> pick(change.position) }
                            }
                    ) {
                        val hues = (0..12).map { hsl(it * 30f, 1f, 0.5f) }
                        drawRect(Brush.horizontalGradient(hues))
                        drawRect(
                            Brush.verticalGradient(
                                0f to Color.White,
                                0.5f to Color.Transparent,
                                1f to Color.Black
                            )
                        )
                    }
                }
                else -> {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(
                            Triple("R", r, Brush.horizontalGradient(listOf(Color(0, g, b), Color(255, g, b)))),
                            Triple("G", g, Brush.horizontalGradient(listOf(Color(r, 0, b), Color(r, 255, b)))),
                            Triple("B", b, Brush.horizontalGradient(listOf(Color(r, g, 0), Color(r, g, 255))))
                        ).forEachIndexed { i, (label, v, brush) ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                BasicText(label, Modifier.width(22.dp), style = TextStyle(text, 16.sp, fontFamily = bold))
                                Box(Modifier.weight(1f)) {
                                    ChannelSlider(v, 255, brush, false) { n ->
                                        when (i) { 0 -> r = n; 1 -> g = n; else -> b = n }
                                    }
                                }
                                BasicText(
                                    "$v",
                                    Modifier.width(44.dp),
                                    style = TextStyle(text, 15.sp, fontFamily = regular, textAlign = TextAlign.End)
                                )
                            }
                        }
                    }
                }
            }

            // Opacity
            Row(verticalAlignment = Alignment.CenterVertically) {
                BasicText(
                    AppStrings.pick("Độ đặc", "Opacity"),
                    Modifier.width(70.dp),
                    style = TextStyle(text, 16.sp, fontFamily = bold)
                )
                Box(Modifier.weight(1f)) {
                    ChannelSlider(
                        a, 100,
                        Brush.horizontalGradient(listOf(current.copy(alpha = 0f), current.copy(alpha = 1f))),
                        true
                    ) { a = it }
                }
                BasicText(
                    "$a%",
                    Modifier.width(52.dp),
                    style = TextStyle(text, 15.sp, fontFamily = regular, textAlign = TextAlign.End)
                )
            }

            // Preview and quick colours
            Row(
                Modifier.fillMaxWidth().padding(top = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ColorSwatch(r, g, b, a, Modifier.size(width = 76.dp, height = 56.dp), 14)
                listOf(
                    Color.Black, Color(0xFF1C1C1E), Color(0xFF8E8E93), Color.White,
                    Color(0xFF0A60FF), Color(0xFF30D158), Color(0xFFFFCC00), Color(0xFFFF3B30)
                ).forEach { c ->
                    Box(
                        Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .clip(CircleShape)
                            .background(c)
                            .clickable { setRgb(c) }
                    ) {
                        Canvas(Modifier.fillMaxSize()) {
                            drawCircle(Color(0x44808080), size.minDimension / 2f - 0.5.dp.toPx(), style = Stroke(1.dp.toPx()))
                        }
                    }
                }
            }
            BasicText(
                "#" + listOf(r, g, b).joinToString("") { it.toString(16).padStart(2, '0').uppercase() } + "  ·  $a%",
                Modifier.fillMaxWidth().padding(bottom = 4.dp),
                style = TextStyle(text.copy(alpha = 0.6f), 14.sp, fontFamily = regular, textAlign = TextAlign.Center)
            )
        }
    }
}

private fun mutableStateSize() = androidx.compose.runtime.mutableStateOf(IntSize.Zero)
