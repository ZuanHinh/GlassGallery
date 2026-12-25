package com.kyant.backdrop.catalog

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.paint
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontSynthesis
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.catalog.components.LiquidButton
import com.kyant.backdrop.catalog.components.LiquidToggle
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import kotlin.math.max

// ---------------------------------------------------------------------------------------------
// Shared pieces
// ---------------------------------------------------------------------------------------------

private class PageColors(dark: Boolean) {
    val sheetBg = if (dark) Color(0xFF1C1C1E) else Color(0xFFF2F2F7)
    val card = if (dark) Color(0xFF2C2C2E) else Color.White
    val fg = if (dark) Color.White else Color.Black
    val gray = Color(0xFF8E8E93)
    val blue = Color(0xFF0A84FF)
    val red = Color(0xFFFF453A)
    val sep = if (dark) Color(0xFF48484A) else Color(0xFFD1D1D6)
    val glass = if (dark) Color(0xFF3A3A3C).copy(alpha = 0.85f) else sheetBg.copy(alpha = 0.85f)
    val flash = if (dark) Color.White.copy(alpha = 0.10f) else Color.Black.copy(alpha = 0.09f)
    val chip = if (dark) Color(0xFF3A3A3C) else Color(0xFFE5E5EA)
    val field = if (dark) Color(0xFF2C2C2E) else Color.White
}

private fun pageText(c: Color, w: Int, size: Int = DockSettings.accountText.toInt()) =
    TextStyle(c, size.sp, fontFamily = AppFonts.family(w), fontSynthesis = FontSynthesis.None)

@Composable
private fun KwIco(icon: ImageVector, size: Dp, tint: Color) {
    Box(
        Modifier.size(size).paint(
            rememberVectorPainter(icon), colorFilter = ColorFilter.tint(tint), contentScale = ContentScale.Fit
        )
    )
}

/** A round glass button with the viewer's look (the same as the close button of the account sheet). */
@Composable
private fun GlassBtn(
    onClick: () -> Unit,
    backdrop: Backdrop,
    glass: Color,
    modifier: Modifier,
    horizontalPadding: Dp = 16.dp,
    content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit
) {
    LiquidButton(
        onClick = onClick,
        backdrop = backdrop,
        modifier = modifier,
        surfaceColor = glass,
        customTint = false,
        blurDp = DockSettings.viewerBlurDp,
        horizontalPadding = horizontalPadding,
        highlightBrightness = DockSettings.viewerHighlightBrightness / 100f,
        refraction = DockSettings.viewerRefractionPercent / 100f,
        dampingRatio = DockSettings.buttonDampingRatio,
        dragLimit = DockSettings.viewerDragLimitDp.dp,
        content = content
    )
}

/** The header: a back arrow on the left, the title in the middle and an optional button on the right. */
@Composable
private fun PageHeader(
    backdrop: Backdrop,
    c: PageColors,
    title: String,
    onBack: () -> Unit,
    body: Backdrop = backdrop,
    under: Float = 0f,
    trailing: (@Composable () -> Unit)? = null
) {
    val btn = DockSettings.topButtonSizeDp.dp
    Box(Modifier.fillMaxWidth().height(16.dp + btn + 12.dp).sheetBar(body, c.sheetBg) { under }) {
        SheetBarLine { under }
        Box(Modifier.align(Alignment.TopCenter).padding(top = 16.dp).height(btn), contentAlignment = Alignment.Center) {
            BasicText(title, style = pageText(c.fg, 600).copy(textAlign = TextAlign.Center))
        }
        GlassBtn(
            onClick = onBack,
            backdrop = backdrop,
            glass = c.glass,
            modifier = Modifier.align(Alignment.TopStart).padding(top = 16.dp, start = 16.dp).size(btn),
            horizontalPadding = 0.dp
        ) {
            Box(Modifier.padding(end = 1.dp)) { KwIco(ViewerBackIcon, DockSettings.viewerBackDp.dp, c.fg) }
        }
        if (trailing != null) {
            Box(Modifier.align(Alignment.TopEnd).padding(top = 16.dp, end = 16.dp).height(btn), contentAlignment = Alignment.Center) {
                trailing()
            }
        }
    }
}

/** A small arrow pointing down, inside a keyword. */
@Composable
private fun DownChevron(color: Color) {
    Canvas(Modifier.size(width = 13.dp, height = 8.dp)) {
        val sw = 2.dp.toPx()
        drawLine(color, Offset(sw / 2, sw / 2), Offset(size.width / 2, size.height - sw / 2), sw, StrokeCap.Round)
        drawLine(color, Offset(size.width / 2, size.height - sw / 2), Offset(size.width - sw / 2, sw / 2), sw, StrokeCap.Round)
    }
}

/** Words laid out left to right, wrapping to the next line. */
@Composable
private fun WordFlow(hGap: Dp, vGap: Dp, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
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

// ---------------------------------------------------------------------------------------------
// View options
// ---------------------------------------------------------------------------------------------

/** The "View options" page: the three switches and the way to the keywords. */
@Composable
fun ViewOptionsContent(backdrop: Backdrop, onBack: () -> Unit, onKeywords: () -> Unit) {
    val dark = isSystemInDarkTheme()
    val c = remember(dark) { PageColors(dark) }
    val inset = DockSettings.accountTextInset.dp
    val btn = DockSettings.topButtonSizeDp.dp

    val body = rememberLayerBackdrop()
    val scroll = rememberScrollState()
    val pull = remember { SheetPull() }
    val under = sheetBarAmount(scroll.value - pull.px > sheetBarStart(16.dp, 16.dp + DockSettings.topButtonSizeDp.dp + 12.dp))
    Box(Modifier.fillMaxSize()) {
        SheetBarBody(body, c.sheetBg, pull) {
        Column(Modifier.fillMaxSize().verticalScroll(scroll).padding(horizontal = 16.dp)) {
            Spacer(Modifier.height(16.dp + btn + 28.dp))
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp)).background(c.card)) {
                val rows = listOf(
                    Triple(AppStrings.pick("Tự động phát chuyển động", "Auto-Play Motion"), { ViewOptions.autoMotion }, { v: Boolean -> ViewOptions.chooseAuto(v) }),
                    Triple(AppStrings.pick("Lặp lại video", "Loop Videos"), { ViewOptions.loopVideo }, { v: Boolean -> ViewOptions.chooseLoop(v) }),
                    Triple(AppStrings.pick("Xem HDR đầy đủ", "View Full HDR"), { ViewOptions.fullHdr }, { v: Boolean -> ViewOptions.chooseHdr(v) })
                )
                rows.forEachIndexed { i, (label, get, set) ->
                    Row(
                        Modifier.fillMaxWidth().height(DockSettings.accountRow.dp).padding(start = inset, end = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        BasicText(label, style = pageText(c.fg, 400))
                        LiquidToggle(selected = get, onSelect = set, backdrop = backdrop)
                    }
                    if (i < rows.lastIndex) Box(Modifier.fillMaxWidth().padding(horizontal = inset).height(0.5.dp).background(c.sep))
                }
            }
            Spacer(Modifier.height(10.dp))
            BasicText(
                AppStrings.pick(
                    "Tự động điều chỉnh màn hình để hiển thị dải tần nhạy sáng đầy đủ (HDR) của ảnh và video.",
                    "Automatically adjusts the display to show the full dynamic range (HDR) of photos and videos."
                ),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                style = pageText(c.gray, DockSettings.optDescWeight.toInt(), DockSettings.optDescSize.toInt())
            )
            Spacer(Modifier.height(DockSettings.accountGap.dp))
            val src = remember { MutableInteractionSource() }
            val pressed by src.collectIsPressedAsState()
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(DockSettings.accountRow.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .background(c.card)
                    .background(if (pressed) c.flash else Color.Transparent)
                    .clickable(interactionSource = src, indication = null) { onKeywords() }
                    .padding(start = inset, end = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                BasicText(AppStrings.pick("Quản lý từ khoá", "Manage Keywords"), style = pageText(c.fg, 400))
                Canvas(Modifier.size(width = DockSettings.accountChevron.dp, height = DockSettings.accountChevron.dp * 1.6f)) {
                    val sw = 2.dp.toPx()
                    drawLine(c.gray, Offset(sw / 2, sw / 2), Offset(size.width - sw / 2, size.height / 2), sw, StrokeCap.Round)
                    drawLine(c.gray, Offset(size.width - sw / 2, size.height / 2), Offset(sw / 2, size.height - sw / 2), sw, StrokeCap.Round)
                }
            }
            Spacer(Modifier.height(48.dp))
        }
        }
        PageHeader(backdrop, c, AppStrings.pick("Tùy chọn xem", "View Options"), onBack, body, under)
    }
}

// ---------------------------------------------------------------------------------------------
// Keywords
// ---------------------------------------------------------------------------------------------

/**
 * Every keyword of the library: the favourites on top, all the others below. "Select" lets
 * several be picked (they turn blue) to favour or delete them, or to drag them onto the favourites.
 */
@Composable
fun KeywordsContent(backdrop: Backdrop, api: KeywordApi, onBack: () -> Unit, onAdd: () -> Unit) {
    val dark = isSystemInDarkTheme()
    val c = remember(dark) { PageColors(dark) }
    val btn = DockSettings.topButtonSizeDp.dp
    val version = api.version
    val all = remember(version) { api.all() }
    val favs = remember(version) { api.favourites() }
    var selecting by remember { mutableStateOf(false) }
    val selected = remember { mutableStateListOf<String>() }
    var menuWord by remember { mutableStateOf<String?>(null) }
    var menuAnchor by remember { mutableStateOf(Rect.Zero) }
    var renameWord by remember { mutableStateOf<String?>(null) }
    var rootOrigin by remember { mutableStateOf(Offset.Zero) }
    var rootSize by remember { mutableStateOf(IntSize.Zero) }
    var favBounds by remember { mutableStateOf(Rect.Zero) }
    var dragWord by remember { mutableStateOf<String?>(null) }
    var dragPos by remember { mutableStateOf(Offset.Zero) }
    val chipBounds = remember { HashMap<String, Rect>() }
    val contentBackdrop = rememberLayerBackdrop()
    val density = LocalDensity.current

    val scroll = rememberScrollState()
    val pull = remember { SheetPull() }
    val under = sheetBarAmount(scroll.value - pull.px > sheetBarStart(16.dp, 16.dp + DockSettings.topButtonSizeDp.dp + 12.dp))
    fun endSelect() { selecting = false; selected.clear() }
    fun favourSelected() {
        val add = selected.filter { it !in favs }
        if (add.isNotEmpty()) api.setFavourites(favs + add)
        endSelect()
    }

    @Composable
    fun Chip(word: String, arrow: Boolean) {
        val sel = selecting && word in selected
        Row(
            Modifier
                .onGloballyPositioned { chipBounds[word] = it.boundsInRoot() }
                .clip(RoundedCornerShape(12.dp))
                .background(if (sel) c.blue else c.chip)
                .then(
                    if (selecting) Modifier
                        .pointerInput(word) {
                            detectTapGestures { if (word in selected) selected.remove(word) else selected.add(word) }
                        }
                        .pointerInput(word) {
                            detectDragGestures(
                                onDragStart = { off ->
                                    if (word !in selected) selected.add(word)
                                    dragWord = word
                                    dragPos = (chipBounds[word]?.topLeft ?: Offset.Zero) + off
                                },
                                onDrag = { change, d -> change.consume(); dragPos += d },
                                onDragEnd = {
                                    if (dragWord != null && favBounds.contains(dragPos)) favourSelected()
                                    dragWord = null
                                },
                                onDragCancel = { dragWord = null }
                            )
                        }
                    else Modifier.pointerInput(word) {
                        detectTapGestures {
                            menuAnchor = chipBounds[word] ?: Rect.Zero
                            menuWord = word
                        }
                    }
                )
                .padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BasicText(word, maxLines = 1, style = pageText(if (sel) Color.White else c.fg, 400, 17))
            if (arrow && !selecting) {
                Spacer(Modifier.width(7.dp))
                DownChevron(c.fg)
            }
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .onGloballyPositioned { rootOrigin = it.positionInRoot() }
            .onSizeChanged { rootSize = it }
    ) {
        SheetBarBody(contentBackdrop, c.sheetBg, pull) {
            Column(Modifier.fillMaxSize().verticalScroll(scroll).padding(horizontal = 16.dp)) {
                Spacer(Modifier.height(16.dp + btn + 28.dp))
                BasicText(
                    AppStrings.pick("Mục ưa thích", "Favourites"),
                    modifier = Modifier.fillMaxWidth().padding(start = 16.dp),
                    style = pageText(c.gray, 600)
                )
                Spacer(Modifier.height(10.dp))
                val over = dragWord != null && favBounds.contains(dragPos)
                Box(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 60.dp)
                        .onGloballyPositioned { favBounds = it.boundsInRoot() }
                        .clip(RoundedCornerShape(26.dp))
                        .background(c.card)
                        .background(if (over) c.blue.copy(alpha = 0.18f) else Color.Transparent)
                        .padding(14.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (favs.isNotEmpty()) {
                        WordFlow(8.dp, 8.dp, Modifier.fillMaxWidth()) { favs.forEach { Chip(it, false) } }
                    }
                }
                Spacer(Modifier.height(10.dp))
                BasicText(
                    AppStrings.pick("Từ khóa ưa thích sẽ được thêm vào bộ lọc.", "Favourite keywords are added to the filter."),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    style = pageText(c.gray, DockSettings.optDescWeight.toInt(), DockSettings.optDescSize.toInt())
                )
                Spacer(Modifier.height(DockSettings.accountGap.dp))
                BasicText(
                    AppStrings.pick("Tất cả từ khóa", "All Keywords"),
                    modifier = Modifier.fillMaxWidth().padding(start = 16.dp),
                    style = pageText(c.gray, 600)
                )
                Spacer(Modifier.height(10.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 60.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .background(c.card)
                        .padding(14.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (all.isNotEmpty()) {
                        WordFlow(8.dp, 8.dp, Modifier.fillMaxWidth()) { all.forEach { Chip(it, true) } }
                    }
                }
                Spacer(Modifier.height(DockSettings.accountGap.dp / 2))
                val src = remember { MutableInteractionSource() }
                val pressed by src.collectIsPressedAsState()
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(DockSettings.accountRow.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .background(c.card)
                        .background(if (pressed) c.flash else Color.Transparent)
                        .clickable(interactionSource = src, indication = null) { onAdd() }
                        .padding(start = DockSettings.accountTextInset.dp, end = 16.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    BasicText(AppStrings.pick("Thêm từ khóa", "Add Keywords"), style = pageText(c.blue, 400))
                }
                Spacer(Modifier.height(if (selecting) 120.dp else 48.dp))
            }
        }
        PageHeader(
            backdrop, c, AppStrings.pick("Quản lý từ khoá", "Manage Keywords"), onBack,
            body = contentBackdrop, under = under,
            trailing = {
                GlassBtn(
                    onClick = { if (selecting) endSelect() else selecting = true },
                    backdrop = backdrop, glass = c.glass,
                    modifier = Modifier.height(btn)
                ) {
                    BasicText(
                        if (selecting) AppStrings.pick("Hủy", "Cancel") else AppStrings.pick("Chọn", "Select"),
                        style = pageText(c.fg, 400)
                    )
                }
            }
        )
        // While selecting: favour on the left, delete on the right
        if (selecting) {
            GlassBtn(
                onClick = { favourSelected() },
                backdrop = backdrop, glass = c.glass,
                modifier = Modifier.align(Alignment.BottomStart).windowInsetsPadding(WindowInsets.navigationBars).padding(start = 16.dp, bottom = 16.dp).size(btn),
                horizontalPadding = 0.dp
            ) { KwIco(ViewerHeartIcon, DockSettings.viewerIconHeart.dp, c.fg) }
            GlassBtn(
                onClick = {
                    if (selected.isNotEmpty()) api.delete(selected.toList())
                    endSelect()
                },
                backdrop = backdrop, glass = c.glass,
                modifier = Modifier.align(Alignment.BottomEnd).windowInsetsPadding(WindowInsets.navigationBars).padding(end = 16.dp, bottom = 16.dp).size(btn),
                horizontalPadding = 0.dp
            ) { KwIco(ViewerDeleteIcon, DockSettings.viewerIconDelete.dp, c.fg) }
        }
        // The word being dragged
        dragWord?.let { w ->
            Box(
                Modifier
                    .graphicsLayer {
                        translationX = dragPos.x - rootOrigin.x - 36.dp.toPx()
                        translationY = dragPos.y - rootOrigin.y - 20.dp.toPx()
                    }
                    .clip(RoundedCornerShape(12.dp))
                    .background(c.blue)
                    .padding(horizontal = 12.dp, vertical = 7.dp)
            ) { BasicText(w + if (selected.size > 1) " +${selected.size - 1}" else "", maxLines = 1, style = pageText(Color.White, 400, 17)) }
        }
        // The menu of one word
        menuWord?.let { w ->
            Box(
                Modifier.fillMaxSize().pointerInput(Unit) { detectTapGestures { menuWord = null } }
            )
            val menuW = 262.dp
            val menuWpx = with(density) { menuW.roundToPx() }
            val pad = with(density) { 16.dp.roundToPx() }
            val x = (menuAnchor.left - rootOrigin.x).toInt().coerceIn(pad, max(pad, rootSize.width - menuWpx - pad))
            val y = (menuAnchor.bottom - rootOrigin.y).toInt() + with(density) { 8.dp.roundToPx() }
            val isFav = w in favs
            Column(
                Modifier
                    .offset { IntOffset(x, y) }
                    .width(menuW)
                    .drawBackdrop(
                        backdrop = contentBackdrop,
                        shape = { RoundedCornerShape(30.dp) },
                        effects = {
                            vibrancy()
                            blur(DockSettings.holdMenuBlurDp.dp.toPx())
                            lens(10.dp.toPx() * DockSettings.holdMenuRefractPercent / 100f, 20.dp.toPx() * DockSettings.holdMenuRefractPercent / 100f)
                        },
                        highlight = { glassHighlight(DockSettings.holdMenuHlPercent / 100f) },
                        darkHighlight = { glassDarkRim(DockSettings.buttonDarkRim / 100f) },
                        darkHighlight2 = { glassDarkRimTop(DockSettings.buttonDarkRim / 100f) },
                        onDrawSurface = {
                            val custom = glassButtonColor(dark)
                            if (custom != null) drawRect(custom)
                            else drawRect(if (dark) Color(0xFF3A3A3C).copy(alpha = 0.72f) else Color.White.copy(alpha = 0.72f))
                        }
                    )
                    .padding(vertical = 10.dp)
            ) {
                BasicText(
                    w, maxLines = 1,
                    modifier = Modifier.padding(start = 22.dp, end = 22.dp, top = 6.dp, bottom = 6.dp),
                    style = pageText(c.gray, 400, 15)
                )
                @Composable
                fun Item(icon: ImageVector, label: String, color: Color, onClick: () -> Unit) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onClick() }
                            .padding(horizontal = 22.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        KwIco(icon, 24.dp, color)
                        Spacer(Modifier.width(16.dp))
                        BasicText(label, style = pageText(color, 400, 18))
                    }
                }
                Item(
                    ViewerHeartIcon,
                    if (isFav) AppStrings.pick("Bỏ khỏi mục ưa thích", "Remove from Favourites")
                    else AppStrings.pick("Thêm vào mục ưa thích", "Add to Favourites"),
                    c.fg
                ) {
                    api.setFavourites(if (isFav) favs.filter { it != w } else favs + w)
                    menuWord = null
                }
                Item(ViewerPenIcon, AppStrings.pick("Đổi tên", "Rename"), c.fg) {
                    renameWord = w
                    menuWord = null
                }
                Item(ViewerDeleteIcon, AppStrings.pick("Xóa", "Delete"), c.red) {
                    api.delete(listOf(w))
                    menuWord = null
                }
            }
        }
        // Rename: a glass panel in the middle
        renameWord?.let { old ->
            var text by remember(old) { mutableStateOf(TextFieldValue(old, TextRange(0, old.length))) }
            val focus = remember { FocusRequester() }
            fun done(apply: Boolean) {
                if (apply) api.rename(old, text.text)
                renameWord = null
            }
            LaunchedEffect(old) { focus.requestFocus() }
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f))
                    .pointerInput(Unit) { detectTapGestures { done(false) } }
            )
            Column(
                Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 110.dp, start = 28.dp, end = 28.dp)
                    .fillMaxWidth()
                    .drawBackdrop(
                        backdrop = contentBackdrop,
                        shape = { RoundedCornerShape(34.dp) },
                        effects = {
                            vibrancy()
                            blur(DockSettings.holdMenuBlurDp.dp.toPx())
                            lens(10.dp.toPx() * DockSettings.holdMenuRefractPercent / 100f, 20.dp.toPx() * DockSettings.holdMenuRefractPercent / 100f)
                        },
                        highlight = { glassHighlight(DockSettings.holdMenuHlPercent / 100f) },
                        darkHighlight = { glassDarkRim(DockSettings.buttonDarkRim / 100f) },
                        darkHighlight2 = { glassDarkRimTop(DockSettings.buttonDarkRim / 100f) },
                        onDrawSurface = {
                            val custom = glassButtonColor(dark)
                            if (custom != null) drawRect(custom)
                            else drawRect(if (dark) Color(0xFF3A3A3C).copy(alpha = 0.80f) else Color.White.copy(alpha = 0.80f))
                        }
                    )
                    .pointerInput(Unit) { detectTapGestures { } }
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                BasicText(
                    AppStrings.pick("Đổi tên từ khoá", "Rename Keyword"),
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                    style = pageText(c.fg, 400, 19).copy(textAlign = TextAlign.Center)
                )
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(50))
                        .background(if (dark) Color.White.copy(alpha = 0.14f) else Color.Black.copy(alpha = 0.07f))
                        .padding(horizontal = 18.dp, vertical = 14.dp)
                ) {
                    BasicTextField(
                        value = text,
                        onValueChange = { text = it },
                        singleLine = true,
                        textStyle = pageText(c.fg, 400, 18),
                        cursorBrush = SolidColor(c.blue),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { done(true) }),
                        modifier = Modifier.fillMaxWidth().focusRequester(focus)
                    )
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    GlassBtn(
                        onClick = { done(false) }, backdrop = contentBackdrop, glass = c.glass,
                        modifier = Modifier.weight(1f).height(btn)
                    ) { BasicText(AppStrings.pick("Hủy", "Cancel"), style = pageText(c.fg, 400, 18)) }
                    GlassBtn(
                        onClick = { done(true) }, backdrop = contentBackdrop, glass = c.glass,
                        modifier = Modifier.weight(1f).height(btn)
                    ) { BasicText(AppStrings.pick("Đổi tên", "Rename"), style = pageText(c.fg, 400, 18)) }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Add keywords
// ---------------------------------------------------------------------------------------------

private const val ADD_SENT = "\u200B"

/** The page where new keywords are typed (Enter makes one, "Add" puts them in the library). */
@Composable
fun AddKeywordsContent(backdrop: Backdrop, api: KeywordApi, onBack: () -> Unit) {
    val dark = isSystemInDarkTheme()
    val c = remember(dark) { PageColors(dark) }
    val btn = DockSettings.topButtonSizeDp.dp
    val draft = remember { mutableStateListOf<String>() }
    var text by remember { mutableStateOf(TextFieldValue(ADD_SENT, TextRange(1))) }
    var lastSelected by remember { mutableStateOf(false) }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }

    fun reset() { text = TextFieldValue(ADD_SENT, TextRange(1)) }
    fun commitWord() {
        val w = text.text.replace(ADD_SENT, "").trim()
        if (w.isNotEmpty() && draft.none { it.equals(w, ignoreCase = true) }) draft.add(w)
        lastSelected = false
        reset()
    }
    fun addAll() {
        commitWord()
        if (draft.isNotEmpty()) api.add(draft.toList())
        onBack()
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
            Spacer(Modifier.height(16.dp + btn + 28.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(c.field)
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.Top
            ) {
                Column(Modifier.weight(1f)) {
                    if (draft.isNotEmpty()) {
                        WordFlow(6.dp, 6.dp, Modifier.fillMaxWidth()) {
                            draft.forEachIndexed { k, s ->
                                val sel = lastSelected && k == draft.lastIndex
                                Box(
                                    Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (sel) c.blue else c.chip)
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) { BasicText(s, maxLines = 1, style = pageText(if (sel) Color.White else c.fg, 400, 17)) }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                    }
                    Box(Modifier.fillMaxWidth()) {
                        if (text.text.replace(ADD_SENT, "").isEmpty()) {
                            BasicText(AppStrings.pick("Thêm từ khoá", "Add Keywords"), style = pageText(c.gray.copy(alpha = 0.8f), 400, 17))
                        }
                        BasicTextField(
                            value = text,
                            onValueChange = { nv ->
                                if (nv.text.isEmpty()) {
                                    // Backspace on an empty field: the last word turns blue, once more removes it
                                    if (draft.isNotEmpty()) {
                                        if (lastSelected) { draft.removeAt(draft.lastIndex); lastSelected = false } else lastSelected = true
                                    }
                                    reset()
                                } else {
                                    lastSelected = false
                                    text = if (!nv.text.startsWith(ADD_SENT))
                                        nv.copy(text = ADD_SENT + nv.text, selection = TextRange(nv.selection.start + 1, nv.selection.end + 1))
                                    else if (nv.selection.start < 1) nv.copy(selection = TextRange(1))
                                    else nv
                                }
                            },
                            singleLine = true,
                            textStyle = pageText(c.fg, 400, 17),
                            cursorBrush = SolidColor(c.blue),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { commitWord() }),
                            modifier = Modifier.fillMaxWidth().focusRequester(focus)
                        )
                    }
                }
                if (draft.isNotEmpty()) {
                    Spacer(Modifier.width(8.dp))
                    Box(
                        Modifier
                            .size(24.dp)
                            .drawBehind {
                                drawCircle(c.gray.copy(alpha = 0.35f))
                                val m = size.width / 2f; val d = size.width * 0.17f
                                val sw = 1.6.dp.toPx()
                                drawLine(c.field, Offset(m - d, m - d), Offset(m + d, m + d), sw)
                                drawLine(c.field, Offset(m - d, m + d), Offset(m + d, m - d), sw)
                            }
                            .pointerInput(Unit) { detectTapGestures { draft.clear(); lastSelected = false } }
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            BasicText(
                AppStrings.pick("Mục trùng lặp sẽ không được thêm vào.", "Duplicate items will not be added."),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                style = pageText(c.fg, 400, 15)
            )
        }
        PageHeader(
            backdrop, c, AppStrings.pick("Thêm từ khoá", "Add Keywords"), onBack,
            trailing = {
                GlassBtn(
                    onClick = { addAll() },
                    backdrop = backdrop, glass = c.glass,
                    modifier = Modifier.height(btn)
                ) { BasicText(AppStrings.pick("Thêm", "Add"), style = pageText(c.fg, 600)) }
            }
        )
    }
}
