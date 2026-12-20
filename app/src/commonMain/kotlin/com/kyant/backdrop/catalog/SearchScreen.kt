package com.kyant.backdrop.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.paint
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.catalog.components.LiquidButton
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontSynthesis
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.unit.Dp
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalDensity
import com.kyant.backdrop.catalog.components.LiquidBottomTab
import com.kyant.backdrop.catalog.components.LiquidBottomTabs
import com.kyant.backdrop.catalog.components.LiquidButtonPair

/** Back button / gesture for the search page. */
@Composable
expect fun SearchBackHandler(enabled: Boolean, onBack: () -> Unit)

/** Back gesture that follows the finger (Android 14+): progress 0..1, then commit or cancel. */
@Composable
expect fun SheetBackHandler(enabled: Boolean, onProgress: (Float) -> Unit, onCommit: () -> Unit, onCancel: () -> Unit)

/** The words searched for lately, newest first, kept on the phone. */
class RecentStore(private val read: () -> List<String>, private val write: (List<String>) -> Unit) {
    val items = mutableStateListOf<String>().also { it.addAll(read()) }
    fun add(q: String) {
        val s = q.trim()
        if (s.isEmpty()) return
        items.remove(s)
        items.add(0, s)
        while (items.size > 12) items.removeAt(items.size - 1)
        write(items.toList())
    }

    fun clear() {
        items.clear()
        write(emptyList())
    }
}

@Composable
expect fun rememberRecentStore(): RecentStore

/** Top results (3x3) and then every result; counts are reported through [onCount]. */
@Composable
expect fun SearchResultsView(
    query: String,
    controller: PhotoGridController,
    topPadding: Dp,
    bottomPadding: Dp,
    textColor: Color,
    onCount: (Int) -> Unit,
    onOpened: () -> Unit,
    /** Y (px) of the bottom of the two buttons beside the title; [onPhotosUnder] tells when a photo is above it. */
    underY: Float,
    onPhotosUnder: (Boolean) -> Unit,
    modifier: Modifier
)

/** The cards of the "Gần đây" list: the words in quotes over up to three of the photos they find. */
@Composable
expect fun SearchRecentCards(items: List<String>, controller: PhotoGridController, onPick: (String) -> Unit, modifier: Modifier)

/** The search page: title, Photos / Collections bar, results (or recent searches) and the bar at the bottom. */
@Composable
fun SearchPage(open: Boolean, controller: PhotoGridController, onClose: () -> Unit) {
    SearchBackHandler(open, onClose)
    val light = !isSystemInDarkTheme()
    val bg = if (light) Color.White else Color.Black
    val fg = if (light) Color.Black else Color.White
    AnimatedVisibility(open, enter = fadeIn(tween(250)), exit = fadeOut(tween(200))) {
        val backdrop = rememberLayerBackdrop()
        val focus = remember { FocusRequester() }
        val keyboard = LocalSoftwareKeyboardController.current
        val focusManager = LocalFocusManager.current
        val store = rememberRecentStore()
        var query by remember { mutableStateOf("") }
        var tab by remember { mutableIntStateOf(0) }
        var hasResults by remember { mutableStateOf(false) }
        var recentsOpen by remember { mutableStateOf(false) }
        var photosUnder by remember { mutableStateOf(false) }
        val density = LocalDensity.current
        val imeUp = WindowInsets.ime.getBottom(density) > 0
        // The keyboard comes up by itself
        LaunchedEffect(Unit) {
            kotlinx.coroutines.delay(120)
            focus.requestFocus()
            keyboard?.show()
        }
        // Photos under the bottom controls make them dark, even in light mode
        val photosBehind = query.isNotBlank() && hasResults && tab == 0
        val dark by animateFloatAsState(if (light && photosBehind) 1f else 0f, tween(250))
        val barFg = androidx.compose.ui.graphics.lerp(fg, Color.White, dark)
        val gray = (if (light) DockSettings.viewerLightGray else DockSettings.viewerDarkGray) / 100f
        val lightSurface = Color(gray, gray, gray, (1f - DockSettings.viewerTransparencyPercent / 100f) * 0.8f)
        val darkGray = DockSettings.searchDarkLevel / 100f
        val surface = androidx.compose.ui.graphics.lerp(lightSurface, Color(darkGray, darkGray, darkGray, lightSurface.alpha), dark)
        val topLevel = (if (light) DockSettings.topButtonLightLevel else DockSettings.topButtonDarkLevel) / 100f
        // Like the Library page: in light mode the two buttons are clear glass (white) until a photo comes up under them
        val under = photosUnder && query.isNotBlank() && tab == 0
        val buttonsAtTop by animateFloatAsState(
            if (light && !under) 1f else 0f,
            tween(AnimCurves.headerButtons.durationMs, easing = AnimCurves.headerButtons.easing())
        )
        val topTransparency = DockSettings.topButtonTransparencyPercent + (100f - DockSettings.topButtonTransparencyPercent) * buttonsAtTop
        val topSurface = Color(topLevel, topLevel, topLevel).copy(alpha = (1f - topTransparency / 100f) * 0.8f)
        val btn = DockSettings.topButtonSizeDp
        val underPx = with(density) { (WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + (16f + 41f / 2f + btn / 2f).dp).toPx() }
        val btnScale = btn / 41f
        val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
        val bottomInset = WindowInsets.ime.union(WindowInsets.navigationBars).asPaddingValues().calculateBottomPadding()
        val tabsH = DockSettings.searchTabsHeight.dp
        // The Photos / Collections bar only shows once something is typed
        val tabsShown = query.isNotEmpty()
        val headerBottom = statusTop + 16.dp + 41.dp + 10.dp + (if (tabsShown) tabsH + 8.dp else 0.dp)
        LaunchedEffect(tabsShown) { if (!tabsShown) tab = 0 }
        val barHeight = DockSettings.viewerButtonDp.dp
        val bottomPad = bottomInset + 12.dp + barHeight + 12.dp
        Box(
            Modifier
                .fillMaxSize()
                .clickable(interactionSource = null, indication = null) { }
        ) {
            Box(Modifier.fillMaxSize().layerBackdrop(backdrop).background(bg)) {
                if (tab == 1) {
                    // Collections: an empty page for now
                } else if (query.isBlank()) {
                    Column(
                        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                            .padding(top = headerBottom, bottom = bottomPad, start = 20.dp, end = 20.dp)
                    ) {
                        if (store.items.isNotEmpty()) {
                            Row(Modifier.fillMaxWidth().padding(bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                                BasicText(
                                    AppStrings.pick("Gần đây", "Recent"),
                                    style = TextStyle(fg, 21.sp, fontFamily = AppFonts.family(600), fontSynthesis = FontSynthesis.None),
                                    modifier = Modifier.weight(1f)
                                )
                                Box(
                                    Modifier.size(34.dp).clip(CircleShape).clickable { recentsOpen = !recentsOpen },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        Modifier.size(18.dp).rotate(if (recentsOpen) 90f else 270f).paint(
                                            rememberVectorPainter(ViewerChevronIcon),
                                            colorFilter = ColorFilter.tint(Color(0xFF979797)),
                                            contentScale = ContentScale.Fit
                                        )
                                    )
                                }
                                BasicText(
                                    AppStrings.pick("Xóa", "Clear"),
                                    style = TextStyle(Color(0xFF0A84FF), 17.sp, fontFamily = AppFonts.family(500), fontSynthesis = FontSynthesis.None),
                                    modifier = Modifier.clickable { store.clear() }.padding(horizontal = 8.dp, vertical = 6.dp)
                                )
                            }
                            SearchRecentCards(
                                store.items.take(if (recentsOpen) 12 else 3), controller,
                                { query = it }, Modifier
                            )
                        }
                    }
                } else {
                    SearchResultsView(
                        query = query,
                        controller = controller,
                        topPadding = headerBottom,
                        bottomPadding = bottomPad,
                        textColor = fg,
                        onCount = { hasResults = it > 0 },
                        onOpened = { store.add(query) },
                        underY = underPx,
                        onPhotosUnder = { photosUnder = it },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
            Column(Modifier.statusBarsPadding().padding(start = 20.dp, top = 16.dp)) {
                BasicText(
                    AppStrings.pick("Tìm kiếm", "Search"),
                    style = TextStyle(
                        fg,
                        34f.sp,
                        FontWeight.Normal,
                        fontFamily = AppFonts.family(DockSettings.titleWeight),
                        fontSynthesis = FontSynthesis.None
                    )
                )
            }
            // The same two glass buttons as the Library page
            // They only show once something is typed
            AnimatedVisibility(
                visible = tabsShown,
                enter = fadeIn(tween(200)),
                exit = fadeOut(tween(150)),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(top = (16f + 41f / 2f - btn / 2f).coerceAtLeast(0f).dp, end = 20f.dp)
            ) {
            LiquidButtonPair(
                backdrop = backdrop,
                height = btn.dp,
                onFirstClick = { },
                onSecondClick = { },
                secondHorizontalPadding = (16f * btnScale).dp,
                surfaceColor = topSurface,
                blurDp = DockSettings.topButtonBlurDp,
                highlightBrightness = DockSettings.buttonHighlightBrightness / 100f,
                refraction = DockSettings.buttonRefractionPercent / 100f,
                dampingRatio = DockSettings.buttonDampingRatio,
                dragLimit = DockSettings.buttonDragLimitDp.dp,
                firstContent = {
                    Box(
                        Modifier.size((20f * btnScale).dp).paint(
                            rememberVectorPainter(EllipsisIcon), colorFilter = ColorFilter.tint(fg), contentScale = ContentScale.Fit
                        )
                    )
                },
                secondContent = {
                    BasicText(
                        AppStrings.pick("Chọn", "Select"),
                        style = TextStyle(
                            fg, (16f * btnScale).sp,
                            fontFamily = AppFonts.family(DockSettings.selectWeight),
                            fontSynthesis = FontSynthesis.None
                        )
                    )
                }
            )
            }
            // Photos / Collections: a bar of glass that can be dragged like the dock
            AnimatedVisibility(
                visible = tabsShown,
                enter = fadeIn(tween(200)),
                exit = fadeOut(tween(150)),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 16.dp + 41.dp + 10.dp)
            ) {
            LiquidBottomTabs(
                selectedTabIndex = { tab },
                onTabSelected = { tab = it },
                backdrop = backdrop,
                tabsCount = 2,
                selectedColor = { fg },
                barHeight = tabsH,
                modifier = Modifier.width(DockSettings.searchTabsWidth.dp)
            ) {
                listOf(AppStrings.pick("Ảnh", "Photos"), AppStrings.pick("Bộ sưu tập", "Collections")).forEachIndexed { i, label ->
                    LiquidBottomTab({ tab = i }) {
                        BasicText(
                            label,
                            maxLines = 1,
                            style = TextStyle(fg, 15.sp, fontFamily = AppFonts.family(500), fontSynthesis = FontSynthesis.None)
                        )
                    }
                }
            }
            }
            Row(
                Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(start = 20.dp, end = 20.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // With the keyboard down: the dock, shrunk to its first button, to go back to the Library
                AnimatedVisibility(!imeUp, enter = fadeIn(tween(200)) + expandHorizontally(), exit = fadeOut(tween(150)) + shrinkHorizontally()) {
                    LiquidButton(
                        onClick = { keyboard?.hide(); focusManager.clearFocus(); onClose() },
                        backdrop = backdrop,
                        modifier = Modifier.size(btn.dp),
                        surfaceColor = surface,
                        blurDp = DockSettings.viewerBlurDp,
                        horizontalPadding = 0.dp,
                        darkProgress = { dark },
                        highlightBrightness = DockSettings.viewerHighlightBrightness / 100f,
                        refraction = DockSettings.viewerRefractionPercent / 100f,
                        dampingRatio = DockSettings.buttonDampingRatio,
                        dragLimit = DockSettings.viewerDragLimitDp.dp
                    ) {
                        Box(
                            Modifier.size(22.dp).paint(
                                rememberVectorPainter(LibraryTabIcon),
                                colorFilter = ColorFilter.tint(barFg),
                                contentScale = ContentScale.Fit
                            )
                        )
                    }
                }
                // The bar: glass like the video bar, not draggable
                LiquidButton(
                    onClick = { focus.requestFocus() },
                    backdrop = backdrop,
                    modifier = Modifier.weight(1f).height(barHeight),
                    isInteractive = false,
                    surfaceColor = surface,
                    blurDp = DockSettings.viewerBlurDp,
                    horizontalPadding = 16.dp,
                    darkProgress = { dark },
                    highlightBrightness = DockSettings.viewerHighlightBrightness / 100f,
                    refraction = DockSettings.viewerRefractionPercent / 100f,
                    dampingRatio = DockSettings.buttonDampingRatio,
                    dragLimit = DockSettings.viewerDragLimitDp.dp
                ) {
                    Box(
                        Modifier.size(20.dp).paint(
                            rememberVectorPainter(SearchIcon),
                            colorFilter = ColorFilter.tint(Color(0xFF979797)),
                            contentScale = ContentScale.Fit
                        )
                    )
                    Box(Modifier.weight(1f).padding(start = 8.dp), contentAlignment = Alignment.CenterStart) {
                        val style = TextStyle(barFg, 17.sp, fontFamily = AppFonts.family(400), fontSynthesis = FontSynthesis.None)
                        if (query.isEmpty()) {
                            BasicText(
                                AppStrings.pick("Tìm trong thư viện...", "Search your Library..."),
                                maxLines = 1,
                                style = style.copy(color = Color(0xFF979797))
                            )
                        }
                        BasicTextField(
                            value = query,
                            onValueChange = { query = it },
                            singleLine = true,
                            textStyle = style,
                            cursorBrush = SolidColor(Color(0xFF0A84FF)),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = { store.add(query); keyboard?.hide() }),
                            modifier = Modifier.fillMaxWidth().focusRequester(focus)
                        )
                    }
                    if (query.isNotEmpty()) {
                        // Clears everything typed: a small filled "x"
                        Box(
                            Modifier.size(20.dp).clip(CircleShape).background(Color(0xFF979797)).clickable { query = "" },
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                Modifier.size(11.dp).paint(
                                    rememberVectorPainter(ViewerClearIcon),
                                    colorFilter = ColorFilter.tint(Color.White),
                                    contentScale = ContentScale.Fit
                                )
                            )
                        }
                    }
                }
                // Close, as big as the round buttons beside the title
                LiquidButton(
                    onClick = { keyboard?.hide(); focusManager.clearFocus(); onClose() },
                    backdrop = backdrop,
                    modifier = Modifier.size(btn.dp),
                    surfaceColor = surface,
                    blurDp = DockSettings.viewerBlurDp,
                    horizontalPadding = 0.dp,
                    darkProgress = { dark },
                    highlightBrightness = DockSettings.viewerHighlightBrightness / 100f,
                    refraction = DockSettings.viewerRefractionPercent / 100f,
                    dampingRatio = DockSettings.buttonDampingRatio,
                    dragLimit = DockSettings.viewerDragLimitDp.dp
                ) {
                    Box(
                        Modifier.size(DockSettings.shareCloseIcon.dp).paint(
                            rememberVectorPainter(ViewerClearIcon),
                            colorFilter = ColorFilter.tint(barFg),
                            contentScale = ContentScale.Fit
                        )
                    )
                }
            }
        }
    }
}
