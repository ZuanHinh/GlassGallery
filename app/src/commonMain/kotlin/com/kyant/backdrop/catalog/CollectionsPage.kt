package com.kyant.backdrop.catalog

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontSynthesis
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import kotlin.math.roundToInt

/** The order of the Collections list, and whether it is being rearranged. */
object CollectionsState {
    val allIds = listOf("utilities", "pinned", "albums", "people", "trips", "media", "wallpapers")
    val order = mutableStateListOf<String>().apply { addAll(allIds) }
    var editing by mutableStateOf(false)
    /** The section opened as a page, or null. */
    var page by mutableStateOf<String?>(null)
    /** 0 = the list, 1 = the page fully in. */
    val pageAnim = Animatable(0f)
    /** How far the back gesture has pulled the page away. */
    var pageBack by mutableFloatStateOf(0f)
    val pageShown: Float get() = (pageAnim.value - pageBack).coerceIn(0f, 1f)
    /** Rows whose arrow points down. */
    val expanded = mutableStateListOf<String>()
    var persist: (String) -> Unit = {}
    private var backup: List<String> = allIds

    fun load(saved: String) {
        if (editing) return  // a settings reload must not undo a reorder in progress
        val kept = saved.split(',').filter { it in allIds }.distinct()
        order.clear()
        order.addAll(kept + allIds.filter { it !in kept })
    }

    fun startEdit() { backup = order.toList(); editing = true }

    /** The tick: keep the new order. */
    fun finish() {
        editing = false
        persist(order.joinToString(","))
    }

    /** Leaving the page without the tick: the old order comes back. */
    fun cancel() {
        if (!editing) return
        editing = false
        order.clear(); order.addAll(backup)
    }

    fun title(id: String): String = when (id) {
        "utilities" -> AppStrings.pick("Tiện ích", "Utilities")
        "pinned" -> AppStrings.pick("Đã ghim", "Pinned")
        "albums" -> AppStrings.pick("Album", "Albums")
        "people" -> AppStrings.pick("Người", "People")
        "trips" -> AppStrings.pick("Chuyến đi", "Trips")
        "media" -> AppStrings.pick("Loại phương tiện", "Media Types")
        else -> AppStrings.pick("Gợi ý hình nền", "Wallpaper Suggestions")
    }
}

@Composable
expect fun rememberHaptic(): (Float) -> Unit

private val Blue = Color(0xFF0A84FF)

/** The Collections tab: a list of sections; "Rearrange" lets the rows be dragged by their three-line handle. */
@Composable
fun CollectionsPage(topPadding: Dp, bottomPadding: Dp, modifier: Modifier = Modifier) {
    val dark = isSystemInDarkTheme()
    val fg = if (dark) Color.White else Color.Black
    val pageBg = if (dark) Color.Black else Color.White
    val line = if (dark) Color(0x33FFFFFF) else Color(0x26000000)
    val haptic = rememberHaptic()
    val rowH = 56.dp
    val rowPx = with(LocalDensity.current) { rowH.toPx() }
    val order = CollectionsState.order
    val editing = CollectionsState.editing
    var dragId by remember { mutableStateOf<String?>(null) }
    var dragDy by remember { mutableFloatStateOf(0f) }

    Column(modifier.fillMaxSize().padding(top = topPadding)) {
        Box(Modifier.fillMaxWidth().height(rowH * order.size)) {
            for (id in order.toList()) key(id) {
                val idx = order.indexOf(id)
                val dragging = dragId == id
                val animY by animateFloatAsState(idx * rowPx, tween(180))
                val y = if (dragging) idx * rowPx + dragDy else animY
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(rowH)
                        .offset { IntOffset(0, y.roundToInt()) }
                        .zIndex(if (dragging) 1f else 0f)
                        .graphicsLayer {
                            if (dragging) {
                                // Lifted: half see-through with a shadow (no shadow in the dark theme)
                                alpha = 0.5f
                                scaleX = 1.02f; scaleY = 1.02f
                                shadowElevation = if (dark) 0f else 18.dp.toPx()
                                shape = RoundedCornerShape(14.dp)
                                clip = false
                            }
                        }
                        .background(if (dragging) pageBg else Color.Transparent, RoundedCornerShape(14.dp))
                        // Anywhere but the arrow opens the section as a page
                        .then(
                            if (!editing) Modifier.clickable(interactionSource = null, indication = null) {
                                CollectionsState.page = id
                            } else Modifier
                        )
                ) {
                    BasicText(
                        CollectionsState.title(id),
                        modifier = Modifier.align(Alignment.CenterStart).padding(start = 20.dp),
                        style = TextStyle(
                            fg, 22.sp,
                            fontFamily = AppFonts.family(600),
                            fontSynthesis = FontSynthesis.None
                        )
                    )
                    if (!editing) {
                        val open = id in CollectionsState.expanded
                        val turn by animateFloatAsState(if (open) 90f else 0f, tween(220))
                        // The arrow has its own, wider, place to tap: it only turns the arrow
                        Box(
                            Modifier.align(Alignment.CenterEnd).width(72.dp).height(rowH)
                                .clickable(interactionSource = null, indication = null) {
                                    if (open) CollectionsState.expanded.remove(id) else CollectionsState.expanded.add(id)
                                }
                        )
                        Box(
                            Modifier.align(Alignment.CenterEnd).padding(end = 20.dp).size(28.dp)
                                .background(if (dark) Color(0x33FFFFFF) else Color(0x1F767680), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(Modifier.size(28.dp).graphicsLayer { rotationZ = turn }) {
                                val p = Path().apply {
                                    moveTo(size.width * 0.41f, size.height * 0.30f)
                                    lineTo(size.width * 0.60f, size.height * 0.50f)
                                    lineTo(size.width * 0.41f, size.height * 0.70f)
                                }
                                drawPath(p, Blue, style = Stroke(2.3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
                            }
                        }
                    } else {
                        // Three-line handle: hold to lift the row, then drag it up or down
                        Box(
                            Modifier
                                .align(Alignment.CenterEnd)
                                .width(72.dp)
                                .height(rowH)
                                .pointerInput(id) {
                                    detectDragGesturesAfterLongPress(
                                        onDragStart = {
                                            dragId = id
                                            dragDy = 0f
                                            haptic(DockSettings.viewerHapticDndPercent)
                                        },
                                        onDrag = { change, amount ->
                                            change.consume()
                                            val cur = order.indexOf(id)
                                            dragDy = (dragDy + amount.y).coerceIn(-cur * rowPx, (order.size - 1 - cur) * rowPx)
                                            val target = ((cur * rowPx + dragDy) / rowPx).roundToInt().coerceIn(0, order.size - 1)
                                            if (target != cur) {
                                                order.removeAt(cur)
                                                order.add(target, id)
                                                dragDy -= (target - cur) * rowPx
                                            }
                                        },
                                        onDragEnd = { dragId = null; dragDy = 0f },
                                        onDragCancel = { dragId = null; dragDy = 0f }
                                    )
                                }
                        ) {
                            Canvas(Modifier.align(Alignment.CenterEnd).padding(end = 20.dp).size(width = 22.dp, height = 12.dp)) {
                                val c = if (dark) Color(0xFF8E8E93) else Color(0xFFB4B4B9)
                                for (i in 0..2) {
                                    val yy = size.height * (i / 2f)
                                    drawLine(c, Offset(0f, yy), Offset(size.width, yy), strokeWidth = 1.6.dp.toPx(), cap = StrokeCap.Round)
                                }
                            }
                        }
                    }
                    // Hairline between rows
                    Box(
                        Modifier.align(Alignment.BottomStart).padding(horizontal = 20.dp)
                            .fillMaxWidth().height(0.5.dp).background(line)
                    )
                }
            }
        }
        if (!editing) {
            BasicText(
                AppStrings.pick("Sắp xếp lại", "Reorder"),
                modifier = Modifier
                    .padding(start = 20.dp, top = 16.dp)
                    .clickable(interactionSource = null, indication = null) { CollectionsState.startEdit() },
                style = TextStyle(Blue, 22.sp, fontFamily = AppFonts.family(600), fontSynthesis = FontSynthesis.None)
            )
        }
    }
}
