package com.kyant.backdrop.catalog

import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontSynthesis
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.catalog.components.LiquidButton
import com.kyant.backdrop.catalog.components.LiquidToggle
import kotlinx.coroutines.launch

/** What goes out with a shared photo or video. Kept between launches (the phone side fills [persist]). */
object ShareOptions {
    const val K_LOCATION = "share_opt_location"
    const val K_FORMAT = "share_opt_format"
    const val K_ALL_DATA = "share_opt_all_data"

    /** Keep the place the photo was taken in. Off = it is removed from the copy that is shared. */
    var includeLocation by mutableStateOf(true)
    /** 0 = as they are, 1 = most compatible (JPEG / PNG photos, H.264 videos). */
    var format by mutableIntStateOf(0)
    /** On = nothing about the file's metadata is touched. */
    var allData by mutableStateOf(false)

    var persist: (String, Int) -> Unit = { _, _ -> }

    fun load(location: Int, format: Int, allData: Int) {
        this.includeLocation = location != 0
        this.format = if (format == 1) 1 else 0
        this.allData = allData != 0
    }

    fun setLocation(v: Boolean) { includeLocation = v; persist(K_LOCATION, if (v) 1 else 0) }
    fun chooseFormat(v: Int) { format = v; persist(K_FORMAT, v) }
    fun chooseAllData(v: Boolean) { allData = v; persist(K_ALL_DATA, if (v) 1 else 0) }
}

@Composable
private fun OptIco(icon: ImageVector, size: Dp, tint: Color) {
    Box(
        Modifier.size(size).paint(
            rememberVectorPainter(icon), colorFilter = ColorFilter.tint(tint), contentScale = ContentScale.Fit
        )
    )
}

/**
 * The "Share options" page: a header with a round glass button on the left (a back arrow in the
 * account sheet, a close cross over the share sheet) and the title in the middle, then the options.
 */
@Composable
fun ShareOptionsContent(backdrop: Backdrop, backArrow: Boolean, onLeft: () -> Unit) {
    val dark = isSystemInDarkTheme()
    // over the share sheet it takes that sheet's light colour
    val sheetBg = if (dark) Color(0xFF1C1C1E) else if (backArrow) Color(0xFFF2F2F7) else Color(0xFFF3F4F2)
    val card = if (dark) Color(0xFF2C2C2E) else Color.White
    val fg = if (dark) Color.White else Color.Black
    val gray = Color(0xFF8E8E93)
    val blue = Color(0xFF0A84FF)
    val sep = if (dark) Color(0xFF48484A) else Color(0xFFD1D1D6)
    val glass = if (dark) Color(0xFF3A3A3C).copy(alpha = 0.85f) else sheetBg.copy(alpha = 0.85f)
    val flash = if (dark) Color.White.copy(alpha = 0.10f) else Color.Black.copy(alpha = 0.09f)
    val inset = DockSettings.accountTextInset.dp
    fun ts(c: Color, w: Int, size: Int = DockSettings.accountText.toInt()) =
        TextStyle(c, size.sp, fontFamily = AppFonts.family(w), fontSynthesis = FontSynthesis.None)

    val btn = DockSettings.topButtonSizeDp.dp
    // What scrolls (with the page colour) is recorded for the blurred bar
    val body = rememberLayerBackdrop()
    val scroll = rememberScrollState()
    val pull = remember { SheetPull() }
    val under = sheetBarAmount(scroll.value - pull.px > sheetBarStart(16.dp, 16.dp + btn + 12.dp))
    Box(Modifier.fillMaxSize()) {
        SheetBarBody(body, sheetBg, pull) {
        Column(
            Modifier.fillMaxSize().verticalScroll(scroll).padding(horizontal = 16.dp),
        ) {
            Spacer(Modifier.height(16.dp + btn + 28.dp))
            // Include
            BasicText(
                AppStrings.pick("Bao gồm", "Include"),
                modifier = Modifier.fillMaxWidth().padding(start = 16.dp),
                style = ts(gray, 600)
            )
            Spacer(Modifier.height(10.dp))
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp)).background(card)) {
                Row(
                    Modifier.fillMaxWidth().height(DockSettings.accountRow.dp).padding(start = inset, end = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    BasicText(AppStrings.pick("Vị trí", "Location"), style = ts(fg, 400))
                    LiquidToggle(
                        selected = { ShareOptions.includeLocation },
                        onSelect = { ShareOptions.setLocation(it) },
                        backdrop = backdrop
                    )
                }
            }
            Spacer(Modifier.height(DockSettings.accountGap.dp))
            // Format
            BasicText(
                AppStrings.pick("Định dạng", "Format"),
                modifier = Modifier.fillMaxWidth().padding(start = 16.dp),
                style = ts(gray, 600)
            )
            Spacer(Modifier.height(10.dp))
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp)).background(card)) {
                val rows = listOf(
                    AppStrings.pick("Hiện tại", "Current"),
                    AppStrings.pick("Tương thích nhất", "Most Compatible")
                )
                rows.forEachIndexed { i, label ->
                    val src = remember { MutableInteractionSource() }
                    val pressed by src.collectIsPressedAsState()
                    Row(
                        Modifier.fillMaxWidth().height(DockSettings.accountRow.dp)
                            .background(if (pressed) flash else Color.Transparent)
                            .clickable(interactionSource = src, indication = null) { ShareOptions.chooseFormat(i) }
                            .padding(start = inset, end = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        BasicText(label, style = ts(fg, 400))
                        if (ShareOptions.format == i) OptIco(ViewerCheckIcon, 22.dp, blue)
                    }
                    if (i < rows.lastIndex) Box(Modifier.fillMaxWidth().padding(horizontal = inset).height(0.5.dp).background(sep))
                }
            }
            Spacer(Modifier.height(10.dp))
            BasicText(
                AppStrings.pick(
                    "Chọn Hiện tại để ngăn việc chuyển đổi định dạng tệp. Ảnh và video có thể chuyển đổi thành định dạng JPEG, PNG và H.264 nếu bạn chọn Tương thích nhất.",
                    "Choose Current to prevent file format conversion. Photos and videos may be converted to JPEG, PNG and H.264 if you choose Most Compatible."
                ),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                style = ts(gray, DockSettings.optDescWeight.toInt(), DockSettings.optDescSize.toInt())
            )
            Spacer(Modifier.height(DockSettings.accountGap.dp))
            // Photo data
            BasicText(
                AppStrings.pick("Dữ liệu ảnh", "Photo Data"),
                modifier = Modifier.fillMaxWidth().padding(start = 16.dp),
                style = ts(gray, 600)
            )
            Spacer(Modifier.height(10.dp))
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp)).background(card)) {
                Row(
                    Modifier.fillMaxWidth().height(DockSettings.accountRow.dp).padding(start = inset, end = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    BasicText(AppStrings.pick("Tất cả dữ liệu ảnh", "All Photos Data"), style = ts(fg, 400))
                    LiquidToggle(
                        selected = { ShareOptions.allData },
                        onSelect = { ShareOptions.chooseAllData(it) },
                        backdrop = backdrop
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            BasicText(
                AppStrings.pick(
                    "Các tệp có chất lượng nguyên bản sẽ bao gồm lịch sử chỉnh sửa và siêu dữ liệu như vị trí, thông tin chiều sâu và chú thích. Người nhận có thể xem phiên bản hiện tại và sửa đổi bất kỳ chỉnh sửa nào.",
                    "Full-quality files include editing history and metadata such as location, depth information and captions. Recipients can see the current version and change any edits."
                ),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                style = ts(gray, DockSettings.optDescWeight.toInt(), DockSettings.optDescSize.toInt())
            )
            Spacer(Modifier.height(48.dp))
        }
        }
        // The header floats over the scrolling content: button on the left, title in the middle
        Box(Modifier.fillMaxWidth().height(16.dp + btn + 12.dp).sheetBar(body, sheetBg) { under }) {
            SheetBarLine { under }
            Box(Modifier.align(Alignment.TopCenter).padding(top = 16.dp).height(btn), contentAlignment = Alignment.Center) {
                BasicText(
                    AppStrings.pick("Tùy chọn chia sẻ", "Share Options"),
                    style = ts(fg, 600).copy(textAlign = TextAlign.Center)
                )
            }
            LiquidButton(
                onClick = onLeft,
                backdrop = backdrop,
                modifier = Modifier.align(Alignment.TopStart).padding(top = 16.dp, start = 16.dp).size(btn),
                surfaceColor = glass,
                customTint = false,
                blurDp = DockSettings.viewerBlurDp,
                horizontalPadding = 0.dp,
                highlightBrightness = DockSettings.viewerHighlightBrightness / 100f,
                refraction = DockSettings.viewerRefractionPercent / 100f,
                dampingRatio = DockSettings.buttonDampingRatio,
                dragLimit = DockSettings.viewerDragLimitDp.dp
            ) {
                if (backArrow) {
                    Box(Modifier.padding(end = 1.dp)) { OptIco(ViewerBackIcon, DockSettings.viewerBackDp.dp, fg) }
                } else {
                    OptIco(ViewerClearIcon, DockSettings.shareCloseIcon.dp, fg)
                }
            }
        }
    }
}

/**
 * The share options as a sheet that rises over the share sheet (the sheet below stays visible
 * above it). Closes with the cross, a tap on the dim strip, a pull down or the back gesture.
 */
@Composable
fun ShareOptionsSheet(open: Boolean, onClose: () -> Unit) {
    val dark = isSystemInDarkTheme()
    val sheetBg = if (dark) Color(0xFF1C1C1E) else Color(0xFFF3F4F2)
    val cv = AnimCurves.shareOptions
    val p by androidx.compose.animation.core.animateFloatAsState(
        if (open) 1f else 0f,
        tween(cv.durationMs, easing = cv.easing()),
        label = "shareOptions"
    )
    var drag by remember { mutableFloatStateOf(0f) }
    var lastDy by remember { mutableFloatStateOf(0f) }
    var sheetH by remember { mutableFloatStateOf(1f) }
    val scope = rememberCoroutineScope()
    val dens = LocalDensity.current
    LaunchedEffect(open) { if (open) drag = 0f }
    // How far this sheet is up, for the share sheet behind it (it shrinks while this one rises)
    androidx.compose.runtime.SideEffect {
        ShareSheetState.optionsProgress = if (p <= 0.001f) 0f else p * (1f - (drag / sheetH).coerceIn(0f, 1f))
    }
    if (p <= 0.001f) return
    val backdrop = rememberLayerBackdrop()

    Box(
        Modifier
            .fillMaxSize()
            .graphicsLayer { alpha = p }
            .background(Color.Black.copy(alpha = DockSettings.shareOptDim / 100f))
            .pointerInput(Unit) { detectTapGestures { onClose() } }
    )
    BoxWithConstraints(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.statusBars)) {
        Box(
            Modifier
                .fillMaxSize()
                .padding(top = DockSettings.shareTop.dp + DockSettings.shareOptTop.dp)
                .graphicsLayer { sheetH = size.height.toFloat().coerceAtLeast(1f); translationY = (1f - p) * size.height + drag }
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .pointerInput(Unit) { detectTapGestures { } }
                .pointerInput(Unit) {
                    detectVerticalDragGestures(
                        onDragStart = { lastDy = 0f },
                        onVerticalDrag = { change, dy ->
                            change.consume(); lastDy = dy
                            drag = (drag + dy).coerceAtLeast(0f)
                        },
                        onDragEnd = {
                            if (drag > size.height * 0.18f || lastDy > 24f) onClose()
                            else {
                                val f = drag
                                scope.launch {
                                    animate(f, 0f, animationSpec = tween(AnimCurves.accountBack.durationMs, easing = AnimCurves.accountBack.easing())) { v, _ -> drag = v }
                                }
                            }
                        },
                        onDragCancel = { drag = 0f }
                    )
                }
        ) {
            Box(Modifier.fillMaxSize().layerBackdrop(backdrop).background(sheetBg))
            ShareOptionsContent(backdrop, backArrow = false, onLeft = onClose)
        }
    }
    SheetBackHandler(
        open,
        onProgress = { pr -> drag = pr * 240f * dens.density * (1f - DockSettings.accountBackResist / 100f) },
        onCommit = { onClose() },
        onCancel = {
            val f = drag
            scope.launch {
                animate(f, 0f, animationSpec = tween(AnimCurves.accountBack.durationMs, easing = AnimCurves.accountBack.easing())) { v, _ -> drag = v }
            }
        }
    )
}
