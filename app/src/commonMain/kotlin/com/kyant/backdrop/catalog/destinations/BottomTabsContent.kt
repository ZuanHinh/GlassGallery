package com.kyant.backdrop.catalog.destinations

import kotlin.math.roundToInt
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.zIndex
import com.kyant.backdrop.catalog.glassButtonColorMix
import com.kyant.backdrop.catalog.glassLightTint
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.layout.onSizeChanged
import com.kyant.backdrop.catalog.CollLook
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.geometry.Rect
import com.kyant.backdrop.catalog.rememberHaptic
import com.kyant.backdrop.catalog.viewerMenuIndexFor
import com.kyant.backdrop.catalog.ViewerMenuTouch
import com.kyant.backdrop.catalog.ViewerMenuAnim
import com.kyant.backdrop.catalog.ViewerMenu
import com.kyant.backdrop.catalog.CollectionDetail
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.graphics.lerp
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.layout.layout
import com.kyant.backdrop.catalog.SearchIcon
import com.kyant.backdrop.catalog.WithAppleOverscroll
import com.kyant.backdrop.catalog.PersonIcon
import com.kyant.backdrop.catalog.EllipsisIcon
import com.kyant.backdrop.catalog.SelectIcon
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import com.kyant.backdrop.catalog.SystemBars
import com.kyant.backdrop.catalog.components.LiquidButton
import com.kyant.backdrop.catalog.components.LiquidButtonPair
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.paint
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.font.FontSynthesis
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberCombinedBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.catalog.AppFonts
import com.kyant.backdrop.catalog.AppStrings
import com.kyant.backdrop.catalog.BackdropDemoScaffold
import com.kyant.backdrop.catalog.CollectionsTabIcon
import com.kyant.backdrop.catalog.CollectionsPage
import com.kyant.backdrop.catalog.CollectionsState
import com.kyant.backdrop.catalog.ViewerCheckIcon
import com.kyant.backdrop.catalog.AnimCurves
import com.kyant.backdrop.catalog.DockSettings
import com.kyant.backdrop.catalog.LibraryTabIcon
import com.kyant.backdrop.catalog.PhotoGrid
import com.kyant.backdrop.catalog.PhotoGridController
import com.kyant.backdrop.catalog.components.LiquidBottomTab
import com.kyant.backdrop.catalog.components.LiquidBottomTabs
import com.kyant.backdrop.drawPlainBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.runtimeShaderEffect
import com.kyant.backdrop.isRuntimeShaderSupported

private class StoreTab(val vi: String, val en: String, val icon: ImageVector) {
    val title: String get() = AppStrings.pick(vi, en)
}

private val storeTabs = listOf(
    StoreTab("Thư viện", "Library", LibraryTabIcon),
    StoreTab("Bộ sưu tập", "Collections", CollectionsTabIcon)
)

private val DockBottomMargin = 12.dp
private val DockHeight = 64.dp

/** Height of the status bar + title zone that gets the full blur. */
private val TitleZone = 64.dp

/** The blur fades out over this distance below the title (strong blur layer / light blur layer). */
private val StrongFade = 40.dp
private val LightFade = 64.dp

// Alpha-masks the blurred backdrop: fully visible down to `fullY`, then fading to nothing at `endY`.
private const val HEADER_BLUR_MASK = """
    uniform shader content;

    uniform float fullY;
    uniform float endY;
    layout(color) uniform half4 tint;
    uniform float tintIntensity;

    half4 main(float2 coord) {
        float a = 1.0 - smoothstep(fullY, endY, coord.y);
        return mix(content.eval(coord), tint, tintIntensity) * a;
    }"""

@Composable
private fun HeaderBlur(
    backdrop: Backdrop,
    statusBarHeight: Dp,
    blurRadius: Dp,
    fadeLength: Dp,
    tint: Color,
    tintIntensity: Float
) {
    val fullY = statusBarHeight + TitleZone
    val endY = fullY + fadeLength
    Box(
        Modifier
            .drawPlainBackdrop(
                backdrop = backdrop,
                shape = { RectangleShape },
                effects = {
                    // Without shader support the fade can't be drawn, so skip the blur entirely
                    // rather than show a hard-edged blurred band.
                    if (isRuntimeShaderSupported()) {
                        blur(blurRadius.toPx())
                        runtimeShaderEffect("HeaderBlurMask", HEADER_BLUR_MASK, "content") {
                            setFloatUniform("fullY", fullY.toPx())
                            setFloatUniform("endY", endY.toPx())
                            setColorUniform("tint", tint)
                            setFloatUniform("tintIntensity", tintIntensity)
                        }
                    }
                }
            )
            .height(endY)
            .fillMaxWidth()
    )
}

@Composable
fun BottomTabsContent() {
    // iOS-style rubber band instead of Android's stretch
    WithAppleOverscroll { BottomTabsContentInner() }
}

@Composable
private fun BottomTabsContentInner() {
    val isLightTheme = !isSystemInDarkTheme()
    val contentColor = if (isLightTheme) Color.Black else Color.White
    val iconColorFilter = ColorFilter.tint(contentColor)

    BackdropDemoScaffold { backdrop ->
        var selectedTabIndex by rememberSaveable { mutableIntStateOf(0) }
        val photoController = remember { PhotoGridController() }
        var searchOpen by rememberSaveable { mutableStateOf(false) }
        var accountOpen by rememberSaveable { mutableStateOf(false) }

        // The content is recorded too, so the glass dock and the header blur can see it
        val contentBackdrop = rememberLayerBackdrop()
        val glassBackdrop = rememberCombinedBackdrop(backdrop, contentBackdrop)
        // Content + the header blur together, so the two top buttons also pick up the blur
        val topBackdrop = rememberLayerBackdrop()
        // How far (part of the width) what lies under an opened Collections page slides away
        var listWidth by remember { mutableFloatStateOf(0f) }
        fun pageParallax() =
            if (selectedTabIndex == 1) CollLook["page_parallax"] / 100f * CollectionsState.pageShown else 0f
        val topButtonsBackdrop = rememberCombinedBackdrop(backdrop, topBackdrop)

        val statusBarHeight = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

        // Keep the newest photos reachable above the dock
        val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        // Space for the title + subtitle, so the oldest photo rests below them with a small margin
        val headerHeight = statusBarHeight + (16f + 41f + 2f + DockSettings.subtitleSizeSp * 1.3f + 18f).dp
        val gridPadding = PaddingValues(
            top = headerHeight,
            bottom = navBottom + DockBottomMargin + DockHeight + 8.dp
        )

        // The sticky month pill (10 per row) rests just below the blurred header band
        SideEffect { photoController.stickyTop = statusBarHeight + TitleZone + StrongFade }

        // At the oldest photo the title turns black on a white band (animated)
        val topTarget = if (selectedTabIndex == 0 && photoController.atTop) 1f else 0f
        val topProgress by animateFloatAsState(topTarget, tween(250))
        // Library: white over photos, the theme colour once the white/black band is shown.
        // Collections: always the theme colour (black in light mode, white in dark mode).
        val bandColor = if (isLightTheme) Color.White else Color.Black
        val titleColor =
            if (selectedTabIndex == 0) lerp(Color.White, contentColor, topProgress) else contentColor

        // Status bar icons follow the title colour
        SideEffect { SystemBars.lightIcons = titleColor.luminance() > 0.5f }

        Box(Modifier.fillMaxSize().layerBackdrop(topBackdrop)) {
        if (selectedTabIndex == 0) {
            PhotoGrid(
                photoController,
                Modifier.fillMaxSize().layerBackdrop(contentBackdrop),
                contentPadding = gridPadding
            )
        } else {
            Box(Modifier.fillMaxSize().layerBackdrop(contentBackdrop)) {
                CollectionsPage(
                    modifier = Modifier
                        .onSizeChanged { listWidth = it.width.toFloat() }
                        .graphicsLayer { translationX = -size.width * pageParallax() },
                    topPadding = statusBarHeight + 72.dp,
                    bottomPadding = navBottom + DockBottomMargin + DockHeight + 8.dp
                )
                // A section opened as a page: inside what is recorded, so the dock's glass follows it
                CollectionDetail(
                    statusTop = statusBarHeight,
                    bottomPadding = navBottom + DockBottomMargin + DockHeight + 8.dp
                )
            }
        }

        // Safe zone: from the top of the dock down nothing underneath can be touched (the dock and
        // the buttons are drawn above this, so they still work)
        Box(
            Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .height(maxOf(0.dp, navBottom + DockBottomMargin + DockHeight + DockSettings.safeZoneExtraDp.dp))
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            awaitPointerEvent().changes.forEach { it.consume() }
                        }
                    }
                }
        )

        // White band behind the title, visible only at the oldest photo
        Box(
            Modifier
                .align(Alignment.TopStart)
                .fillMaxWidth()
                .height(headerHeight)
                .graphicsLayer { alpha = topProgress }
                .background(bandColor)
        )
        }

        // (Outside the layer the two top buttons look through, so they do not get this blur)
        // Live progressive blur from the top edge down past the title: strong over the status bar
        // and title, then softening gradually. Two layers (strong + light) make the ramp smooth.
        // Black tint darkens the band slightly so the white title stays readable
        val blurTint = Color.Black
        val darkness = DockSettings.headerDarknessPercent / 100f * 0.6f
        // Hidden once the white/black band is shown, so no dark tint is left over it (e.g. while
        // overscrolling at the oldest photo)
        Box(Modifier.align(Alignment.TopStart).graphicsLayer { alpha = 1f - topProgress }) {
            val strongBlur = DockSettings.headerBlurDp
            if (!isRuntimeShaderSupported() && selectedTabIndex == 0) {
                // Older Android (no live blur / fade shader): a plain black fade instead, with its
                // own darkness setting. The newer-Android blur and its darkness are left as they are.
                val a = DockSettings.legacyHeaderDarknessPercent / 100f * 0.9f
                val full = statusBarHeight + TitleZone
                val end = full + StrongFade
                Box(Modifier.fillMaxWidth().height(end)) {
                    // Blurred picture behind the title, faded out with a plain gradient mask
                    // (no shader needed), then the darkening on top
                    if (strongBlur > 0f) {
                        Box(
                            Modifier
                                .fillMaxSize()
                                .graphicsLayer { compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.Offscreen }
                                .drawWithContent {
                                    drawContent()
                                    drawRect(
                                        Brush.verticalGradient(
                                            0f to Color.Black,
                                            (full / end) to Color.Black,
                                            1f to Color.Transparent
                                        ),
                                        blendMode = BlendMode.DstIn
                                    )
                                }
                        ) {
                            Box(
                                Modifier
                                    .fillMaxSize()
                                    .drawPlainBackdrop(
                                        backdrop = glassBackdrop,
                                        shape = { RectangleShape },
                                        effects = { blur(strongBlur.dp.toPx()) }
                                    )
                            )
                        }
                    }
                    Box(
                        Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0f to Color.Black.copy(alpha = a),
                                    (full / end) to Color.Black.copy(alpha = a),
                                    1f to Color.Transparent
                                )
                            )
                    )
                }
            } else if (strongBlur > 0f && selectedTabIndex == 0) {
                HeaderBlur(glassBackdrop, statusBarHeight, (strongBlur / 3f).dp, LightFade, blurTint, darkness * 0.4f)
                HeaderBlur(glassBackdrop, statusBarHeight, strongBlur.dp, StrongFade, blurTint, darkness)
            }
        }


        // Surface of the transparent glass buttons (search and select)
        val searchLevel = (if (isLightTheme) DockSettings.searchLightLevel else DockSettings.searchDarkLevel) / 100f
        val searchDarkColor = DockSettings.searchDarkLevel / 100f
        val searchSurface = Color(searchLevel, searchLevel, searchLevel)
            .copy(alpha = (1f - DockSettings.searchTransparencyPercent / 100f) * 0.8f)

        // Two glass buttons level with the title at the right edge.
        // Library: filter icon + "Select". Collections: three dots + person.
        val topLevel = (if (isLightTheme) DockSettings.topButtonLightLevel
        else DockSettings.topButtonDarkLevel) / 100f
        // Light mode: at the top of the page (white band) or on Collections the buttons are always
        // 100% transparent glass, so they read as pure white there. Dark mode follows settings. Once photos scroll
        // behind them they follow the transparency from settings.
        val buttonsAtTop by animateFloatAsState(
            if (isLightTheme && (selectedTabIndex == 1 || photoController.atTop)) 1f else 0f, tween(AnimCurves.headerButtons.durationMs, easing = AnimCurves.headerButtons.easing())
        )
        val topTransparency = DockSettings.topButtonTransparencyPercent +
            (100f - DockSettings.topButtonTransparencyPercent) * buttonsAtTop
        // Light theme: once photos scroll behind the title buttons they take the dark glass style, like the dock
        // The three-dot menu of Collections: the same movement as the photo viewer's
        var collMenu by remember { mutableStateOf(false) }
        var collHover by remember { mutableIntStateOf(-1) }
        var collMore by remember { mutableStateOf(Rect.Zero) }
        val menuScope = rememberCoroutineScope()
        val menuDensity = LocalDensity.current.density
        val collAnim = remember { ViewerMenuAnim() }
        val collTouch = remember(DockSettings.viewerMenuBounce) { ViewerMenuTouch(menuScope, 1f - 0.8f * DockSettings.viewerMenuBounce / 100f) }
        val menuHaptic = rememberHaptic()
        LaunchedEffect(selectedTabIndex) {
            if (selectedTabIndex != 1) {
                CollectionsState.cancel()
                CollectionsState.page = null
                CollectionsState.pageBack = 0f
                CollectionsState.pageAnim.snapTo(0f)
                collMenu = false
            }
        }
        val topDark by animateFloatAsState(
            if (isLightTheme && selectedTabIndex == 0 && !photoController.atTop) 1f else 0f,
            tween(AnimCurves.dockColor.durationMs, easing = AnimCurves.dockColor.easing())
        )
        val topButtonSurface = Color(topLevel, topLevel, topLevel)
            .copy(alpha = (1f - topTransparency / 100f) * 0.8f)
        val selectPainter = rememberVectorPainter(SelectIcon)
        val ellipsisPainter = rememberVectorPainter(EllipsisIcon)
        val personPainter = rememberVectorPainter(PersonIcon)
        // The buttons are centred on the title line (its centre is 16 + 41/2 dp below the status
        // bar) whatever their size, and keep 20dp from the right edge
        val btn = DockSettings.topButtonSizeDp
        val btnScale = btn / 41f
        // The two buttons are one piece of glass: pressing one swells it and joins it to the other
        @Composable
        fun BoxScope.iconBox(painter: androidx.compose.ui.graphics.painter.Painter) {
            Box(
                Modifier
                    .size((20f * btnScale).dp)
                    .paint(
                        painter,
                        colorFilter = ColorFilter.tint(titleColor),
                        contentScale = ContentScale.Fit
                    )
            )
        }
        val collPress = Modifier.pointerInput(collTouch) {
                            awaitPointerEventScope {
                                while (true) {
                                    val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                                    val b0 = collMore
                                    val start = b0.topLeft + down.position
                                    var moved = false
                                    collMenu = true
                                    collHover = -1
                                    collTouch.press(start)
                                    menuHaptic(DockSettings.viewerHapticPercent)
                                    while (true) {
                                        val ev = awaitPointerEvent(PointerEventPass.Initial)
                                        val ch = ev.changes.firstOrNull { it.id == down.id } ?: break
                                        val pos = b0.topLeft + ch.position
                                        collTouch.move(pos)
                                        if (!moved && (pos - start).getDistance() > viewConfiguration.touchSlop) moved = true
                                        collHover = if (moved) viewerMenuIndexFor(
                                            pos.x, pos.y, b0.right + (DockSettings.vmX + CollLook["coll_menu_x"]) * menuDensity,
                                            b0.top + (DockSettings.vmY + CollLook["coll_menu_y"]) * menuDensity,
                                            menuDensity, true, true
                                        ) else -1
                                        if (moved) ch.consume()
                                        if (!ch.pressed) {
                                            // the entries do nothing yet
                                            if (moved && collHover >= 0) collMenu = false
                                            collHover = -1
                                            break
                                        }
                                    }
                                    collTouch.release()
                                }
                            }
                        }

        // The title and its buttons lie under an opened page: they slide with the list and are cut
        // off at the page's edge
        Box(
            Modifier.fillMaxSize().graphicsLayer {
                val p = if (selectedTabIndex == 1) CollectionsState.pageShown else 0f
                if (p > 0.001f) {
                    val slid = listWidth * pageParallax()
                    translationX = -slid
                    val edge = listWidth * (1f - p) + slid
                    shape = GenericShape { size, _ -> addRect(Rect(0f, 0f, edge, size.height)) }
                    clip = true
                    alpha = 1f - CollLook["page_dim"] / 100f * p
                }
            }
        ) {
        if (selectedTabIndex == 1 && CollectionsState.editing) {
            // Rearranging: one blue tick button keeps the new order
            val tickPainter = rememberVectorPainter(ViewerCheckIcon)
            LiquidButton(
                onClick = { CollectionsState.finish() },
                backdrop = topButtonsBackdrop,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(top = (16f + 41f / 2f - btn / 2f).coerceAtLeast(0f).dp, end = 20f.dp)
                    .size(btn.dp),
                surfaceColor = DockSettings.tickColor(),
                customTint = false,
                ownSurface = true,
                horizontalPadding = 0.dp,
                blurDp = DockSettings.viewerBlurDp,
                highlightBrightness = DockSettings.viewerHighlightBrightness / 100f,
                refraction = DockSettings.viewerRefractionPercent / 100f,
                dampingRatio = DockSettings.buttonDampingRatio,
                dragLimit = DockSettings.viewerDragLimitDp.dp
            ) {
                Box(
                    Modifier.size(DockSettings.viewerCheckIconDp.dp)
                        .paint(tickPainter, colorFilter = ColorFilter.tint(Color.White), contentScale = ContentScale.Fit)
                )
            }
        } else
        LiquidButtonPair(
            backdrop = topButtonsBackdrop,
            height = btn.dp,
            onFirstClick = { /* menu comes later */ },
            onSecondClick = { if (selectedTabIndex == 1) accountOpen = true /* selection mode comes later */ },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(top = (16f + 41f / 2f - btn / 2f).coerceAtLeast(0f).dp, end = 20f.dp),
            secondHorizontalPadding = if (selectedTabIndex == 0) (16f * btnScale).dp else 0f.dp,
            surfaceColor = topButtonSurface,
            darkProgress = { topDark },
            blurDp = DockSettings.topButtonBlurDp,
            highlightBrightness = DockSettings.buttonHighlightBrightness / 100f,
            refraction = DockSettings.buttonRefractionPercent / 100f,
            dampingRatio = DockSettings.buttonDampingRatio,
            dragLimit = DockSettings.buttonDragLimitDp.dp,
            // On Collections the three dots turn into the menu
            firstShown = { if (selectedTabIndex == 1) collAnim.buttonAlpha else 1f },
            firstShiftPx = { if (selectedTabIndex == 1) collAnim.buttonShiftDp * menuDensity else 0f },
            firstScale = { if (selectedTabIndex == 1) collAnim.buttonScale else 1f },
            firstModifier = if (selectedTabIndex != 1) Modifier else Modifier
                .onGloballyPositioned { collMore = it.boundsInRoot() }
                .graphicsLayer {
                    alpha = collAnim.buttonAlpha
                    translationY = collAnim.buttonShiftDp * menuDensity
                    scaleX = collAnim.buttonScale
                    scaleY = collAnim.buttonScale
                }
                        // Press opens; a finger that stays down can slide onto an entry
                        .then(collPress),
            firstContent = { iconBox(if (selectedTabIndex == 0) selectPainter else ellipsisPainter) },
            secondContent = {
                if (selectedTabIndex == 0) {
                    BasicText(
                        AppStrings.pick("Chọn", "Select"),
                        style = TextStyle(
                            titleColor,
                            (16f * btnScale).sp,
                            fontFamily = AppFonts.family(DockSettings.selectWeight),
                            fontSynthesis = FontSynthesis.None
                        )
                    )
                } else {
                    iconBox(personPainter)
                }
            }
        )

        // Large page title + small subtitle (change with the selected tab)
        Column(
            Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .padding(start = 20f.dp, top = 16f.dp)
        ) {
            BasicText(
                storeTabs[selectedTabIndex].title,
                style = TextStyle(
                    titleColor,
                    34f.sp,
                    FontWeight.Normal,
                    fontFamily = AppFonts.family(DockSettings.titleWeight),
                    // The weight comes from the variable font itself; no fake bold on top
                    fontSynthesis = FontSynthesis.None
                )
            )
            if (selectedTabIndex == 0 && photoController.subtitle.isNotEmpty()) {
                BasicText(
                    photoController.subtitle,
                    Modifier.padding(top = 2.dp),
                    style = TextStyle(
                        titleColor, // same pure white / black as the title
                        DockSettings.subtitleSizeSp.sp,
                        fontFamily = AppFonts.family(if (DockSettings.boldText) DockSettings.BOLD_SUBTITLE_WEIGHT else DockSettings.DEFAULT_SUBTITLE_WEIGHT),
                        fontSynthesis = FontSynthesis.None
                    )
                )
            }
        }

        }

        // Tap just above the title (the status bar strip) to jump to the oldest photo.
        // It ends above the title text, so tapping "Thư viện" itself does nothing.
        if (selectedTabIndex == 0) {
            Box(
                Modifier
                    .align(Alignment.TopStart)
                    .fillMaxWidth()
                    .height(statusBarHeight + 12.dp)
                    .clickable(interactionSource = null, indication = null) {
                        photoController.scrollToOldest()
                    }
            )
        }

        // Light mode: once photos pass behind the dock it fades into the dark glass style, and the
        // blue selected icon becomes slightly see-through so bright photos lift it.
        val photosUnderDock by remember {
            derivedStateOf { photoController.photosUnderDock() }
        }
        val photosBehind = selectedTabIndex == 0 && photosUnderDock
        val dockDark by animateFloatAsState(
            if (isLightTheme && photosBehind) 1f else 0f,
            tween(AnimCurves.dockColor.durationMs, easing = AnimCurves.dockColor.easing())
        )
        val iconFade by animateFloatAsState(
            if (photosBehind) 1f else 0f,
            tween(AnimCurves.dockIcon.durationMs, easing = AnimCurves.dockIcon.easing())
        )
        val dockContentColor = lerp(contentColor, Color.White, dockDark)
        val dockIconFilter = ColorFilter.tint(dockContentColor)

        LiquidBottomTabs(
            darkProgress = { dockDark },
            selectedIconFade = { iconFade },
            selectedTabIndex = { selectedTabIndex },
            onTabSelected = {
                if (it == 1) CollectionsState.page = null
                selectedTabIndex = it
            },
            backdrop = glassBackdrop,
            tabsCount = storeTabs.size,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .navigationBarsPadding()
                .padding(start = 20f.dp, bottom = DockBottomMargin)
                .width(208f.dp),
            // Tapping "Thư viện" while already on it jumps to the newest photo
            onSelectedTabClick = { if (it == 0) photoController.scrollToNewest() }
        ) {
            storeTabs.forEachIndexed { index, tab ->
                val painter = rememberVectorPainter(tab.icon)
                LiquidBottomTab({ selectedTabIndex = index }) {
                    // The slot keeps its size, so the dock layout never changes; the icon is drawn
                    // at the chosen size around the slot's centre and shifted by the chosen offset.
                    // A negative gap (icon closer to the label) shrinks the slot's reported height,
                    // so the label moves up while the icon stays centred in its own slot.
                    val pull = (-(6f + DockSettings.iconOffsetDp)).coerceAtLeast(0f)
                    Box(
                        Modifier
                            .layout { measurable, constraints ->
                                val placeable = measurable.measure(constraints)
                                val h = (placeable.height - pull.dp.roundToPx()).coerceAtLeast(0)
                                layout(placeable.width, h) { placeable.place(0, 0) }
                            }
                            .size(28f.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            Modifier
                                .requiredSize(DockSettings.iconSizeDp.dp)
                                .paint(
                                    painter,
                                    colorFilter = dockIconFilter,
                                    contentScale = ContentScale.Fit
                                )
                        )
                    }
                    // Gap between icon and label. The icon + label block is always centred
                    // vertically in the dock, so the space above and below stays equal.
                    Spacer(Modifier.height((6f + DockSettings.iconOffsetDp).coerceIn(0f, 40f).dp))
                    BasicText(
                        tab.title,
                        style = TextStyle(
                            dockContentColor,
                            DockSettings.labelSizeSp.sp,
                            fontFamily = AppFonts.family(DockSettings.labelWeight),
                            fontSynthesis = FontSynthesis.None,
                            lineHeight = DockSettings.labelSizeSp.sp,
                            lineHeightStyle = LineHeightStyle(
                                LineHeightStyle.Alignment.Center,
                                LineHeightStyle.Trim.Both
                            )
                        )
                    )
                }
            }
        }

        // Search button: a Transparent Liquid Button next to the dock
        val searchPainter = rememberVectorPainter(SearchIcon)
        LiquidButton(
            onClick = { searchOpen = true },
            backdrop = glassBackdrop,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(end = 20f.dp, bottom = DockBottomMargin)
                .size(DockHeight),
            // Follows the dock into the dark style while photos pass behind it
            surfaceColor = lerp(searchSurface, Color(searchDarkColor, searchDarkColor, searchDarkColor, searchSurface.alpha), dockDark),
            darkProgress = { dockDark },
            dampingRatio = DockSettings.buttonDampingRatio,
            dragLimit = DockSettings.buttonDragLimitDp.dp,
            blurDp = DockSettings.searchBlurDp,
            highlightBrightness = DockSettings.buttonHighlightBrightness / 100f,
            refraction = DockSettings.buttonRefractionPercent / 100f
        ) {
            // Cupertino Icons "search"
            Box(
                Modifier
                    .size(28f.dp)
                    .paint(searchPainter, colorFilter = dockIconFilter, contentScale = ContentScale.Fit)
            )
        }

        com.kyant.backdrop.catalog.SearchPage(searchOpen, photoController) { searchOpen = false }
        com.kyant.backdrop.catalog.AccountSheet(
            accountOpen,
            photoController.totalCount - photoController.videoCount,
            photoController.videoCount
        ) { accountOpen = false }

        // While the menu is still leaving, the button's own glass is cut away and may not take touches:
        // this stands in its place, so it can be pressed again at once
        val collLeaving by remember { derivedStateOf { collAnim.buttonAlpha < 0.99f } }
        if (selectedTabIndex == 1 && collLeaving && collMore.width > 1f) Box(
            Modifier
                // the screen's Box centres its children: the offset is from the top left corner
                .align(Alignment.TopStart)
                .zIndex(9f)
                .offset { IntOffset(collMore.left.roundToInt(), collMore.top.roundToInt()) }
                .size(with(LocalDensity.current) { collMore.width.toDp() })
                .then(collPress)
        )
        if (selectedTabIndex == 1 && collMore.width > 1f) ViewerMenu(
            backdrop = topButtonsBackdrop,
            anchorRight = collMore.right,
            anchorTop = collMore.top,
            anchorSize = collMore.width,
            open = collMenu,
            hover = collHover,
            touch = collTouch,
            anim = collAnim,
            motion = true,
            onHover = { collHover = it },
            onPick = { collMenu = false; collHover = -1 },
            onDismiss = { collMenu = false; collHover = -1 },
            collections = true,
            dotsDp = 20f * btnScale,
            buttonColor = {
                // Dark: the menu's own paint already matches the button on screen (measured from a
                // recording); painting the drop with the surface colour made it dip darker: a blink
                glassButtonColorMix(if (isLightTheme) 0f else 1f) ?: if (isLightTheme) {
                    topButtonSurface.compositeOver(glassLightTint())
                } else Color.Unspecified
            }
        )
        com.kyant.backdrop.catalog.SheetBackHandler(collMenu, onProgress = {}, onCommit = { collMenu = false }, onCancel = {})

        photoController.holdOverlay?.invoke(glassBackdrop)

        // Full-screen photo viewer, above everything
        com.kyant.backdrop.catalog.PhotoViewerOverlay(photoController)
    }
}
