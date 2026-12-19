package com.kyant.backdrop.catalog

import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.paint
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontSynthesis
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.catalog.components.LiquidButton

/** Opens the app's own settings page (Android: the settings activity). */
@Composable
expect fun rememberOpenSettings(): () -> Unit

/** 1000 -> "1.000" */
private fun grouped(n: Int): String {
    val s = n.toString()
    val sb = StringBuilder()
    s.forEachIndexed { i, c ->
        if (i > 0 && (s.length - i) % 3 == 0) sb.append('.')
        sb.append(c)
    }
    return sb.toString()
}

/**
 * The account page of the Collections tab: slides up like the keywords sheet, a person in the
 * middle, how many photos and videos there are, the app settings and a button to the app's settings.
 */
@Composable
fun AccountSheet(open: Boolean, photos: Int, videos: Int, onClose: () -> Unit) {
    val dark = isSystemInDarkTheme()
    var backClose by remember { mutableStateOf(false) }
    val cv = if (!open && backClose) AnimCurves.accountBack else AnimCurves.accountSheet
    val p by animateFloatAsState(
        if (open) 1f else 0f,
        tween(cv.durationMs, easing = cv.easing()),
        label = "account"
    )
    var drag by remember { mutableFloatStateOf(0f) }
    var over by remember { mutableFloatStateOf(0f) }
    // The pages on top of the account page: 1 share options, 2 view options, 3 keywords, 4 add keywords.
    // [page] is how many are open (the target), [pg] how far they have slid in (0 = only the account page)
    val path = remember { mutableStateListOf<Int>() }
    var page by remember { mutableIntStateOf(0) }
    var pg by remember { mutableFloatStateOf(0f) }
    // The page that stays underneath springs sideways a little after a fast swipe back (bnc is a fraction of the width)
    var bnc by remember { mutableFloatStateOf(0f) }
    var bncPage by remember { mutableIntStateOf(0) }
    val pgJob = remember { arrayOfNulls<kotlinx.coroutines.Job>(1) }
    // Where the three rows sit on screen (top, bottom), so a tap on a page that is sliding out reaches the row under it
    val rowTop = remember { FloatArray(3) }
    val rowBottom = remember { FloatArray(3) }
    val dens = LocalDensity.current
    if (p <= 0.001f) return

    val openSettings = rememberOpenSettings()
    val kwApi = rememberKeywordApi()
    val sheetBg = if (dark) Color(0xFF1C1C1E) else Color(0xFFF2F2F7)
    val card = if (dark) Color(0xFF2C2C2E) else Color.White
    val fg = if (dark) Color.White else Color.Black
    val gray = Color(0xFF8E8E93)
    val blue = Color(0xFF0A84FF)
    val sep = if (dark) Color(0xFF48484A) else Color(0xFFD1D1D6)
    val glass = if (dark) Color(0xFF3A3A3C).copy(alpha = 0.85f) else sheetBg.copy(alpha = 0.85f)
    val flash = if (dark) Color.White.copy(alpha = 0.10f) else Color.Black.copy(alpha = 0.09f)
    fun ts(c: Color, w: Int, size: Int = DockSettings.accountText.toInt()) =
        TextStyle(c, size.sp, fontFamily = AppFonts.family(w), fontSynthesis = FontSynthesis.None)

    Box(
        Modifier
            .fillMaxSize()
            .graphicsLayer { alpha = p }
            .background(Color.Black.copy(alpha = 0.32f))
            .pointerInput(Unit) { detectTapGestures { onClose() } }
    )
    val sheetBackdrop = rememberLayerBackdrop()
    val scope = rememberCoroutineScope()
    var lastDy by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(open) { if (open) { drag = 0f; over = 0f; backClose = false; page = 0; pg = 0f; path.clear() } }
    val pageCv = AnimCurves.accountPage
    fun trimPath() { while (path.size > page) path.removeAt(path.size - 1) }
    fun slideTo(target: Int) {
        page = target
        pgJob[0]?.cancel()
        val from = pg
        pgJob[0] = scope.launch {
            animate(from, target.toFloat(), animationSpec = tween(pageCv.durationMs, easing = pageCv.easing())) { v, _ -> pg = v }
            trimPath()
        }
    }
    // Ignore a second tap on the same row (or a tap while a page is closing) so a page is never stacked twice
    fun push(id: Int) {
        if (path.size > page) {
            // A page is still closing: tapping its row again brings that same page back from where it is
            if (path.getOrNull(page) == id) {
                while (path.size > page + 1) path.removeAt(path.size - 1)
                slideTo(page + 1)
                return
            }
            trimPath()
        }
        if (path.lastOrNull() == id && page == path.size) return
        path.add(id); slideTo(path.size)
    }
    fun pop() { slideTo((page - 1).coerceAtLeast(0)) }
    // Back by a swipe: it springs back and bounces more the faster the finger was (v in px per ms)
    fun swipeBack(v: Float, width: Float, k: Int) {
        val target = (k - 1).coerceAtLeast(0)
        page = target
        pgJob[0]?.cancel()
        val from = pg
        val b = DockSettings.accountBounce / 100f
        val ratio = (1f - 0.55f * b - 0.3f * b * (v / 3f).coerceIn(0f, 1f)).coerceIn(0.2f, 1f)
        val w = width.coerceAtLeast(1f)
        bncPage = target
        // The page leaving slides out without any overshoot (it would come back in from the edge otherwise)
        pgJob[0] = scope.launch {
            animate(from, target.toFloat(), initialVelocity = -(v * 1000f / w),
                animationSpec = spring(dampingRatio = 1f, stiffness = DockSettings.accountSwipeStiff, visibilityThreshold = 0.0005f)) { x, _ -> pg = x }
            pg = target.toFloat()
            trimPath()
        }
        // ... and the page underneath carries the bounce: it overshoots to the right and settles, more for a faster swipe
        scope.launch {
            val kick = (v / 3f).coerceIn(0f, 1f) * 0.9f + 0.1f
            animate(0f, 0f, initialVelocity = b * kick * 1.6f,
                animationSpec = spring(dampingRatio = ratio.coerceAtLeast(0.25f), stiffness = DockSettings.accountSwipeStiff, visibilityThreshold = 0.0005f)) { x, _ -> bnc = x }
            bnc = 0f
        }
    }
    BoxWithConstraints(Modifier.fillMaxSize().statusBarsPadding()) {
    val topPad = 8.dp + maxHeight * (DockSettings.accountTop / 100f)
    Box(
        Modifier
            .fillMaxSize()
            .padding(top = topPad)
            .graphicsLayer { translationY = (1f - p) * size.height + drag }
            .clip(RoundedCornerShape(DockSettings.accountCorner.dp))
            .pointerInput(Unit) { detectTapGestures { } }
            .pointerInput(Unit) {
                // Swipe down to close: follows the finger, a short pull springs back, a pull or a flick closes
                detectVerticalDragGestures(
                    onDragStart = { lastDy = 0f },
                    onVerticalDrag = { change, dy ->
                        change.consume()
                        lastDy = dy
                        if (over < 0f || (drag <= 0f && dy < 0f)) {
                            // Pulling the content up past its place: the same rubber band as the lists
                            // (the overscroll sensitivity setting), one to one on the way back
                            if (dy > 0f) {
                                over = (over + dy).coerceAtMost(0f)
                            } else {
                                val k = DockSettings.overscrollSensitivityPercent / 100f
                                val c = (0.75f * k).coerceIn(0.05f, 1f)
                                val dmax = size.height * 0.5f * k.coerceAtLeast(0.2f)
                                val room = (1f - (-over) / dmax).coerceIn(0f, 1f)
                                over += dy * c * room * room
                            }
                        } else {
                            drag = (drag + dy).coerceAtLeast(0f)
                        }
                    },
                    onDragEnd = {
                        if (over != 0f) {
                            val o0 = over
                            scope.launch {
                                animate(o0, 0f, animationSpec = spring(dampingRatio = 1f, stiffness = 140f, visibilityThreshold = 0.5f)) { v, _ -> over = v }
                            }
                        }
                        if (drag > size.height * 0.18f || lastDy > 24f) {
                            onClose()
                        } else {
                            val from0 = drag
                            scope.launch {
                                animate(from0, 0f, animationSpec = tween(AnimCurves.accountBack.durationMs, easing = AnimCurves.accountBack.easing())) { v, _ -> drag = v }
                            }
                        }
                    },
                    onDragCancel = { drag = 0f; over = 0f }
                )
            }
    ) {
        Box(Modifier.fillMaxSize().layerBackdrop(sheetBackdrop).background(sheetBg))
        // The account page slides a little to the left while the options page comes in from the right
        Box(Modifier.fillMaxSize().graphicsLayer { translationX = (-pg.coerceIn(0f, 1f) * 0.3f + (if (bncPage == 0) bnc else 0f)) * size.width }) {
        Column(
            Modifier.fillMaxSize().graphicsLayer { translationY = over }.padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(DockSettings.topButtonSizeDp.dp * 0.9f + 8.dp))
            // The person: a white (dark theme) or black (light theme) disc with the person in the sheet colour
            Box(
                Modifier.size(90.dp).clip(CircleShape).background(if (dark) Color.White else Color.Black),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    Modifier.size(DockSettings.accountPerson.dp).paint(
                        rememberVectorPainter(PersonIcon),
                        colorFilter = ColorFilter.tint(sheetBg),
                        contentScale = ContentScale.Fit
                    )
                )
            }
            Spacer(Modifier.height(18.dp))
            val photoWord = AppStrings.pick("ảnh", if (photos == 1) "photo" else "photos")
            val videoWord = AppStrings.pick("video", if (videos == 1) "video" else "videos")
            BasicText(
                "${grouped(photos)} $photoWord, ${grouped(videos)} $videoWord",
                style = ts(fg, 600, 16).copy(textAlign = TextAlign.Center)
            )
            Spacer(Modifier.height(DockSettings.accountGap.dp))
            BasicText(
                AppStrings.pick("Cài đặt ứng dụng", "App Settings"),
                modifier = Modifier.fillMaxWidth().padding(start = 16.dp),
                style = ts(gray, 600)
            )
            Spacer(Modifier.height(10.dp))
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp)).background(card)) {
                val rows = listOf(
                    AppStrings.pick("Tùy chọn chia sẻ", "Share Options"),
                    AppStrings.pick("Tùy chọn xem", "View Options"),
                    AppStrings.pick("Nổi bật", "Featured")
                )
                rows.forEachIndexed { i, label ->
                    val src = remember { MutableInteractionSource() }
                    val pressed by src.collectIsPressedAsState()
                    Row(
                        Modifier.fillMaxWidth().height(DockSettings.accountRow.dp)
                            .onGloballyPositioned { c -> rowTop[i] = c.positionInRoot().y; rowBottom[i] = rowTop[i] + c.size.height }
                            .background(if (pressed) flash else Color.Transparent)
                            .clickable(interactionSource = src, indication = null) { if (i == 0) push(1) else if (i == 1) push(2) }
                            .padding(start = DockSettings.accountTextInset.dp, end = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        BasicText(label, style = ts(fg, 400))
                        Chevron(gray)
                    }
                    if (i < rows.lastIndex) Box(Modifier.fillMaxWidth().padding(horizontal = DockSettings.accountTextInset.dp).height(0.5.dp).background(sep))
                }
            }
            Spacer(Modifier.height(DockSettings.accountGap.dp))
            val btnSrc = remember { MutableInteractionSource() }
            val btnPressed by btnSrc.collectIsPressedAsState()
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(DockSettings.accountRow.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .background(card)
                    .background(if (btnPressed) flash else Color.Transparent)
                    .clickable(interactionSource = btnSrc, indication = null) { onClose(); openSettings() }
                    .padding(start = DockSettings.accountTextInset.dp, end = 16.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                BasicText(AppStrings.pick("Cài đặt Ảnh", "Photos Settings"), style = ts(blue, 400))
            }
        }
        // Close: same size as every other glass button
        val btn = DockSettings.topButtonSizeDp.dp
        LiquidButton(
            onClick = onClose,
            backdrop = sheetBackdrop,
            modifier = Modifier.align(Alignment.TopEnd).padding(top = 16.dp, end = 16.dp).size(btn),
            surfaceColor = glass,
            customTint = false,
            blurDp = DockSettings.viewerBlurDp,
            horizontalPadding = 0.dp,
            highlightBrightness = DockSettings.viewerHighlightBrightness / 100f,
            refraction = DockSettings.viewerRefractionPercent / 100f,
            dampingRatio = DockSettings.buttonDampingRatio,
            dragLimit = DockSettings.viewerDragLimitDp.dp
        ) {
            Box(
                Modifier.size(DockSettings.shareCloseIcon.dp).paint(
                    rememberVectorPainter(ViewerClearIcon), colorFilter = ColorFilter.tint(fg), contentScale = ContentScale.Fit
                )
            )
        }
        // The page underneath darkens a little while the next page slides over it
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = DockSettings.accountPageDim / 100f * pg.coerceIn(0f, 1f))))
        }
        path.forEachIndexed { k0, id ->
            val k = k0 + 1
            val local = (pg - k0).coerceIn(0f, 1f)
            if (local > 0.001f) key(k, id) {
                val subBackdrop = rememberLayerBackdrop()
                var hv by remember { mutableFloatStateOf(0f) }
                var subTop by remember { mutableFloatStateOf(0f) }
                val deeper = (pg - k).coerceIn(0f, 1f)
                Box(
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer { translationX = ((1f - local) - deeper * 0.3f + (if (bncPage == k) bnc else 0f)) * size.width }
                        .onGloballyPositioned { c -> subTop = c.positionInRoot().y }
                        .pointerInput(page, k, path.size) {
                            if (k == path.size && page == k - 1) {
                                // This page is sliding out: it takes no input itself, a tap goes to the row under the finger
                                // (and brings the page back from where it is)
                                awaitPointerEventScope {
                                    while (true) {
                                        val ev = awaitPointerEvent(PointerEventPass.Initial)
                                        val d = ev.changes.firstOrNull { it.pressed && !it.previousPressed } ?: continue
                                        val start = d.position
                                        var moved = false
                                        d.consume()
                                        while (true) {
                                            val e = awaitPointerEvent(PointerEventPass.Initial)
                                            e.changes.forEach {
                                                if ((it.position - start).getDistance() > viewConfiguration.touchSlop) moved = true
                                                it.consume()
                                            }
                                            if (e.changes.none { it.pressed }) break
                                        }
                                        if (!moved) {
                                            val y = subTop + start.y
                                            val ri = (0..2).firstOrNull { y >= rowTop[it] && y <= rowBottom[it] }
                                            if (ri == 0) push(1) else if (ri == 1) push(2)
                                        }
                                    }
                                }
                            } else detectTapGestures { }
                        }
                        .pointerInput(page, k, path.size) {
                            if (page == k) detectHorizontalDragGestures(
                                onDragStart = { hv = 0f; pgJob[0]?.cancel() },
                                onHorizontalDrag = { change, dx ->
                                    change.consume()
                                    val dt = (change.uptimeMillis - change.previousUptimeMillis).coerceAtLeast(1L)
                                    hv = dx / dt
                                    pg = (pg - dx / size.width).coerceIn((k - 1).toFloat(), k.toFloat())
                                },
                                onDragEnd = {
                                    if (k - pg > 0.3f || hv > 1f) swipeBack(hv.coerceAtLeast(0f), size.width.toFloat(), k)
                                    else slideTo(k)
                                },
                                onDragCancel = { slideTo(k) }
                            )
                        }
                ) {
                    Box(Modifier.fillMaxSize().layerBackdrop(subBackdrop).background(sheetBg))
                    when (id) {
                        1 -> ShareOptionsContent(subBackdrop, backArrow = true, onLeft = { pop() })
                        2 -> ViewOptionsContent(subBackdrop, onBack = { pop() }, onKeywords = { push(3) })
                        3 -> KeywordsContent(subBackdrop, kwApi, onBack = { pop() }, onAdd = { push(4) })
                        else -> AddKeywordsContent(subBackdrop, kwApi, onBack = { pop() })
                    }
                    // The page darkens a little while the next one slides over it
                    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = DockSettings.accountPageDim / 100f * deeper)))
                }
            }
        }
    }
    }
    // The system back gesture: on the options page it pulls the page back, otherwise it pulls the sheet down
    SheetBackHandler(
        open && page >= 1,
        onProgress = { pr -> pgJob[0]?.cancel(); pg = page - pr },
        onCommit = { pop() },
        onCancel = { slideTo(page) }
    )
    SheetBackHandler(
        open && page == 0,
        onProgress = { pr -> drag = pr * 240f * dens.density * (1f - DockSettings.accountBackResist / 100f) },
        onCommit = { backClose = true; onClose() },
        onCancel = {
            val from0 = drag
            scope.launch {
                animate(from0, 0f, animationSpec = tween(AnimCurves.accountBack.durationMs, easing = AnimCurves.accountBack.easing())) { v, _ -> drag = v }
            }
        }
    )
}

/** A thin right-pointing chevron. */
@Composable
private fun Chevron(color: Color) {
    Box(
        Modifier.size(width = DockSettings.accountChevron.dp, height = DockSettings.accountChevron.dp * 1.6f).drawBehind {
            val sw = 2.dp.toPx()
            val w = size.width; val h = size.height
            drawLine(color, Offset(sw / 2, sw / 2), Offset(w - sw / 2, h / 2), sw, StrokeCap.Round)
            drawLine(color, Offset(w - sw / 2, h / 2), Offset(sw / 2, h - sw / 2), sw, StrokeCap.Round)
        }
    )
}
