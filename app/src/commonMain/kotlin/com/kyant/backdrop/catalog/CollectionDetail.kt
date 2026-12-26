package com.kyant.backdrop.catalog

import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.drawBehind
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontSynthesis
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.catalog.components.LiquidButton
import kotlinx.coroutines.launch

private class UtilEntry(val icon: ImageVector, val vi: String, val en: String, val locked: Boolean = false)

private val utilities: List<UtilEntry> by lazy {
    listOf(
        UtilEntry(UtilHeartIcon, "Mục ưa thích", "Favorites"),
        UtilEntry(UtilHiddenIcon, "Bị ẩn", "Hidden", locked = true),
        UtilEntry(UtilTrashIcon, "Đã xóa gần đây", "Recently Deleted", locked = true),
        UtilEntry(UtilDuplicateIcon, "Mục trùng lặp", "Duplicates"),
        UtilEntry(UtilByMeIcon, "Do tôi chụp", "Captured by Me"),
        UtilEntry(UtilReceiptIcon, "Biên lai", "Receipts"),
        UtilEntry(UtilPencilIcon, "Chữ viết tay", "Handwriting"),
        UtilEntry(UtilQrIcon, "Mã QR", "QR Codes"),
        UtilEntry(UtilSavedIcon, "Đã lưu gần đây", "Recently Saved"),
        UtilEntry(UtilViewedIcon, "Đã xem gần đây", "Recently Viewed"),
        UtilEntry(UtilEditedIcon, "Đã sửa gần đây", "Recently Edited"),
        UtilEntry(UtilSharedIcon, "Đã chia sẻ gần đây", "Recently Shared"),
        UtilEntry(UtilDocIcon, "Tài liệu", "Documents"),
        UtilEntry(UtilImportIcon, "Nhập", "Imports"),
        UtilEntry(UtilMapIcon, "Bản đồ", "Map")
    )
}

/** A Collections section opened as a page: it slides in from the right, the dock stays on top of it. */
@Composable
fun CollectionDetail(statusTop: Dp, bottomPadding: Dp) {
    val anim = CollectionsState.pageAnim
    var shown by remember { mutableStateOf(CollectionsState.page) }
    val scope = rememberCoroutineScope()
    val wanted = CollectionsState.page
    val ms = CollLook["page_ms"].toInt()
    // fast at first, then a long soft landing
    val curve = CubicBezierEasing(0.32f, 0.72f, 0f, 1f)
    LaunchedEffect(wanted) {
        if (wanted != null) {
            shown = wanted
            anim.animateTo(1f, tween(ms, easing = curve))
        } else {
            // what is left of the way, when a finger already took it part of the way
            anim.animateTo(0f, tween((ms * (0.35f + 0.65f * anim.value)).toInt(), easing = curve))
            shown = null
        }
    }
    // Let go: carry on away from where the finger left it, or spring back
    fun leave() {
        scope.launch {
            anim.snapTo(CollectionsState.pageShown)
            CollectionsState.pageBack = 0f
            CollectionsState.page = null
        }
    }
    fun stay() {
        scope.launch {
            animate(CollectionsState.pageBack, 0f, animationSpec = tween(ms * 3 / 4, easing = curve)) { v, _ ->
                CollectionsState.pageBack = v
            }
        }
    }
    SheetBackHandler(
        wanted != null,
        onProgress = { CollectionsState.pageBack = it },
        onCommit = { leave() },
        onCancel = { stay() }
    )
    val id = shown ?: return

    val dark = isSystemInDarkTheme()
    val fg = if (dark) Color.White else Color.Black
    val gray = Color(0xFF8E8E93)
    val pageBg = if (dark) Color.Black else Color.White
    val card = if (dark) Color(0xFF1C1C1E) else Color(0xFFEEEEEE)
    val sep = if (dark) Color(0xFF38383A) else Color(0xFFC6C6C8)
    val btn = DockSettings.topButtonSizeDp.dp
    val bar = statusTop + 8.dp + maxOf(btn, DockSettings.viewerButtonDp.dp) + 12.dp
    val body = rememberLayerBackdrop()
    val scroll = rememberScrollState()
    val pull = remember { SheetPull() }
    val under = sheetBarAmount(scroll.value - pull.px > sheetBarStart(12.dp, bar))
    fun ts(c: Color, size: Int, w: Int) =
        TextStyle(c, size.sp, fontFamily = AppFonts.family(w), fontSynthesis = FontSynthesis.None)

    // What lies underneath darkens as the page comes over it
    Box(
        Modifier.fillMaxSize().drawBehind {
            drawRect(Color.Black.copy(alpha = CollLook["page_dim"] / 100f * CollectionsState.pageShown))
        }
    )
    Box(
        Modifier
            .fillMaxSize()
            .graphicsLayer {
                val p = CollectionsState.pageShown
                translationX = size.width * (1f - p)
                if (p < 0.999f) {
                    val r = CollLook["page_corner"].dp
                    shape = RoundedCornerShape(topStart = r, bottomStart = r)
                    clip = true
                }
            }
            .background(pageBg)
            // a swipe to the right pulls the page away, as the back gesture does
            .pointerInput(wanted) {
                if (wanted == null) return@pointerInput
                val velocity = VelocityTracker()
                var dragged = 0f
                detectHorizontalDragGestures(
                    onDragStart = { dragged = 0f; velocity.resetTracking() },
                    onDragEnd = {
                        val v = velocity.calculateVelocity().x
                        if (v > 700.dp.toPx() || (dragged > size.width * 0.4f && v > -200.dp.toPx())) leave() else stay()
                    },
                    onDragCancel = { stay() }
                ) { change, amount ->
                    change.consume()
                    dragged = (dragged + amount).coerceIn(0f, size.width.toFloat())
                    velocity.addPosition(change.uptimeMillis, Offset(dragged, 0f))
                    CollectionsState.pageBack = dragged / size.width
                }
            }
            // nothing of the list underneath can be touched
            .clickable(interactionSource = null, indication = null) {}
    ) {
        SheetBarBody(body, pageBg, pull) {
            Column(Modifier.fillMaxSize().verticalScroll(scroll).padding(horizontal = CollLook["util_side"].dp)) {
                Spacer(Modifier.height(bar + CollLook["util_top"].dp))
                // Only Utilities has its list so far
                if (id == "utilities") {
                    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(CollLook["util_corner"].dp)).background(card)) {
                        utilities.forEachIndexed { i, e ->
                            Box(Modifier.fillMaxWidth().height(CollLook["util_row"].dp)) {
                                Row(
                                    Modifier.fillMaxSize().padding(start = CollLook["util_start"].dp, end = CollLook["util_end"].dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Glyph(e.icon, CollLook["util_icon"].dp, fg)
                                    Spacer(Modifier.width(CollLook["util_gap"].dp))
                                    BasicText(
                                        AppStrings.pick(e.vi, e.en), Modifier.weight(1f),
                                        style = ts(fg, CollLook["util_text"].toInt(), CollLook["util_weight"].toInt()), maxLines = 1
                                    )
                                    if (e.locked) Glyph(UtilLockIcon, CollLook["util_lock"].dp, gray)
                                }
                                if (i < utilities.lastIndex) Box(
                                    Modifier.align(Alignment.BottomStart).padding(start = (CollLook["util_start"] + CollLook["util_icon"] + CollLook["util_gap"]).dp)
                                        .fillMaxWidth().height(0.5.dp).background(sep)
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(bottomPadding + 16.dp))
            }
        }
        Box(Modifier.fillMaxWidth().height(bar).sheetBar(body, pageBg) { under }) {
            SheetBarLine { under }
            Box(Modifier.fillMaxSize().padding(top = statusTop + 8.dp, start = 20.dp, end = 20.dp, bottom = 12.dp)) {
                // The same button as the photo viewer's back: size, glass and icon
                val gray8 = (if (dark) DockSettings.viewerDarkGray else DockSettings.viewerLightGray) / 100f
                LiquidButton(
                    onClick = { CollectionsState.page = null },
                    backdrop = body,
                    modifier = Modifier.align(Alignment.CenterStart).size(DockSettings.viewerButtonDp.dp),
                    surfaceColor = Color(gray8, gray8, gray8, (1f - DockSettings.viewerTransparencyPercent / 100f) * 0.8f),
                    customTint = false,
                    darkProgress = { if (dark) 1f else 0f },
                    horizontalPadding = 0.dp,
                    blurDp = DockSettings.viewerBlurDp,
                    highlightBrightness = DockSettings.viewerHighlightBrightness / 100f,
                    refraction = DockSettings.viewerRefractionPercent / 100f,
                    dampingRatio = DockSettings.buttonDampingRatio,
                    dragLimit = DockSettings.viewerDragLimitDp.dp
                ) { Glyph(ViewerBackIcon, DockSettings.viewerBackDp.dp, fg, (-1).dp) }
                BasicText(
                    CollectionsState.title(id), Modifier.align(Alignment.Center), style = ts(fg, 17, 600)
                )
                if (id == "utilities") LiquidButton(
                    onClick = { /* editing comes later */ },
                    backdrop = body,
                    modifier = Modifier.align(Alignment.CenterEnd).height(btn),
                    horizontalPadding = 18.dp,
                    blurDp = DockSettings.topButtonBlurDp,
                    highlightBrightness = DockSettings.buttonHighlightBrightness / 100f,
                    refraction = DockSettings.buttonRefractionPercent / 100f,
                    dampingRatio = DockSettings.buttonDampingRatio,
                    dragLimit = DockSettings.buttonDragLimitDp.dp
                ) { BasicText(AppStrings.pick("Sửa", "Edit"), style = ts(fg, 17, 500)) }
            }
        }
    }
}

@Composable
private fun Glyph(icon: ImageVector, size: Dp, tint: Color, shift: Dp = 0.dp) {
    Box(
        Modifier.offset(x = shift).size(size).paint(
            rememberVectorPainter(icon), colorFilter = ColorFilter.tint(tint), contentScale = ContentScale.Fit
        )
    )
}
