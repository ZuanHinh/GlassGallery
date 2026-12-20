package com.kyant.backdrop.catalog.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.spring
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastCoerceIn
import androidx.compose.ui.util.fastRoundToInt
import androidx.compose.ui.util.lerp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberCombinedBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.catalog.DockSettings
import com.kyant.backdrop.catalog.utils.DampedDragAnimation
import com.kyant.backdrop.catalog.utils.InteractiveHighlight
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.isRenderEffectSupported
import com.kyant.backdrop.isRuntimeShaderSupported
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.colorControls
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.catalog.glassHighlight
import com.kyant.backdrop.catalog.glassDarkRim
import com.kyant.backdrop.catalog.glassDarkRimTop
import com.kyant.backdrop.shadow.InnerShadow
import com.kyant.backdrop.shadow.Shadow
import com.kyant.shapes.Capsule
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.sign

@Composable
fun LiquidBottomTabs(
    selectedTabIndex: () -> Int,
    onTabSelected: (index: Int) -> Unit,
    backdrop: Backdrop,
    tabsCount: Int,
    modifier: Modifier = Modifier,
    onSelectedTabClick: (index: Int) -> Unit = {},
    /** 0 = normal style, 1 = dark style (used in light mode while photos pass behind the dock). */
    darkProgress: () -> Float = { 0f },
    /** 0..1: makes the blue selected icon slightly see-through so bright photos lift it. */
    selectedIconFade: () -> Float = { 0f },
    /** When set, the selected tab is drawn in this colour instead of the blue accent. */
    selectedColor: (() -> Color)? = null,
    /** Height of the whole bar (the dock's is 64dp). */
    barHeight: androidx.compose.ui.unit.Dp = 64f.dp,
    content: @Composable RowScope.() -> Unit
) {
    val isLightTheme = !isSystemInDarkTheme()
    // 0 = light style, 1 = dark style. In dark mode it is always 1.
    fun dark(): Float = if (isLightTheme) darkProgress() else 1f
    fun mix(light: Color, darkColor: Color): Color =
        androidx.compose.ui.graphics.lerp(light, darkColor, dark())
    fun accentNow(): Color = mix(Color(0xFF0088FF), Color(0xFF45B2FF))
    val containerAlpha = DockSettings.containerAlpha
    fun containerNow(): Color {
        if (DockSettings.dockColor.on) {
            return mix(DockSettings.dockColor.color(false), DockSettings.dockColor.color(true))
        }
        val lo = DockSettings.dockLightLevel / 100f
        val dk = DockSettings.dockDarkLevel / 100f
        return mix(Color(lo, lo, lo), Color(dk, dk, dk)).copy(containerAlpha)
    }
    // The floating thumb sees the dock through this tint (adjustable separately in settings).
    val thumbAlpha = DockSettings.thumbAlpha
    fun thumbContainerNow(): Color =
        if (DockSettings.thumbColor.on) mix(DockSettings.thumbColor.color(false), DockSettings.thumbColor.color(true))
        else if ((DockSettings.thumbBlack > 0.5f && !isLightTheme)) Color.Black.copy(alpha = DockSettings.thumbBlackAlpha / 100f)
        else containerNow().copy(alpha = thumbAlpha)
    val thumbEffectFactor = (thumbAlpha / 0.2f).coerceAtMost(1f)
    // Things seen through a transparent surface are lifted by up to 5% so they read clearly
    val dockLift = if (DockSettings.dockColor.on) Color.Transparent else Color.White.copy(alpha = 0.05f * (1f - containerAlpha))
    val thumbLift = Color.White.copy(alpha = 0.05f * (1f - thumbAlpha))

    val tabsBackdrop = rememberLayerBackdrop()

    BoxWithConstraints(
        modifier,
        contentAlignment = Alignment.CenterStart
    ) {
        val density = LocalDensity.current
        val tabWidth = with(density) {
            (constraints.maxWidth.toFloat() - 8f.dp.toPx()) / tabsCount
        }

        val offsetAnimation = remember { Animatable(0f) }
        val panelOffset by remember(density) {
            derivedStateOf {
                // Measured against a fixed reference width (not the dock's own width), so a
                // narrow dock with few tabs doesn't wobble more than a wide one
                val referenceWidth = with(density) { 320f.dp.toPx() }
                val fraction = (offsetAnimation.value / referenceWidth).fastCoerceIn(-1f, 1f)
                with(density) {
                    4f.dp.toPx() * fraction.sign * EaseOut.transform(abs(fraction))
                }
            }
        }

        val isLtr = LocalLayoutDirection.current == LayoutDirection.Ltr
        val animationScope = rememberCoroutineScope()
        var currentIndex by remember(selectedTabIndex) {
            mutableIntStateOf(selectedTabIndex())
        }
        // Total finger travel of the current press, to tell a tap on the selected tab from a drag
        val dragTravel = remember { floatArrayOf(0f) }
        val dampedDragAnimation = remember(animationScope) {
            DampedDragAnimation(
                animationScope = animationScope,
                initialValue = selectedTabIndex().toFloat(),
                valueRange = 0f..(tabsCount - 1).toFloat(),
                visibilityThreshold = 0.001f,
                initialScale = 1f,
                pressedScale = 78f / 56f,
                onDragStarted = { dragTravel[0] = 0f },
                onDragStopped = {
                    val targetIndex = targetValue.fastRoundToInt().fastCoerceIn(0, tabsCount - 1)
                    if (dragTravel[0] < 16f && targetIndex == selectedTabIndex()) {
                        onSelectedTabClick(targetIndex)
                    }
                    currentIndex = targetIndex
                    animateToValue(targetIndex.toFloat())
                    animationScope.launch {
                        offsetAnimation.animateTo(
                            0f,
                            spring(1f, 300f, 0.5f)
                        )
                    }
                },
                onDrag = { _, dragAmount ->
                    dragTravel[0] += kotlin.math.abs(dragAmount.x)
                    updateValue(
                        (targetValue + dragAmount.x / tabWidth * if (isLtr) 1f else -1f)
                            .fastCoerceIn(0f, (tabsCount - 1).toFloat())
                    )
                    animationScope.launch {
                        offsetAnimation.snapTo(offsetAnimation.value + dragAmount.x)
                    }
                }
            )
        }
        LaunchedEffect(selectedTabIndex) {
            snapshotFlow { selectedTabIndex() }
                .collectLatest { index ->
                    currentIndex = index
                }
        }
        LaunchedEffect(dampedDragAnimation) {
            snapshotFlow { currentIndex }
                .drop(1)
                .collectLatest { index ->
                    dampedDragAnimation.animateToValue(index.toFloat())
                    onTabSelected(index)
                }
        }

        val interactiveHighlight = remember(animationScope) {
            InteractiveHighlight(
                animationScope = animationScope,
                position = { size, offset ->
                    Offset(
                        if (isLtr) (dampedDragAnimation.value + 0.5f) * tabWidth + panelOffset
                        else size.width - (dampedDragAnimation.value + 0.5f) * tabWidth + panelOffset,
                        size.height / 2f
                    )
                }
            )
        }

        Row(
            Modifier
                .graphicsLayer {
                    translationX = panelOffset
                }
                .drawBackdrop(
                    backdrop = backdrop,
                    shape = { Capsule() },
                    effects = {
                        vibrancy()
                        blur(DockSettings.dockBlurDp.dp.toPx())
                        val r = DockSettings.dockRefractionPercent / 100f
                        lens(24f.dp.toPx() * r, 24f.dp.toPx() * r)
                    },
                    highlight = { glassHighlight(DockSettings.dockHighlightBrightness / 100f) },
                    darkHighlight = { glassDarkRim(DockSettings.dockDarkRim / 100f * (if (isLightTheme) DockSettings.lightRimScale / 100f else 1f)) },
                    darkHighlight2 = { glassDarkRimTop(DockSettings.dockDarkRim / 100f * (if (isLightTheme) DockSettings.lightRimScale / 100f else 1f)) },
                    layerBlock = {
                        val progress = dampedDragAnimation.pressProgress
                        val scale = lerp(1f, 1f + 16f.dp.toPx() / size.width, progress)
                        scaleX = scale
                        scaleY = scale
                    },
                    onDrawSurface = {
                        drawRect(containerNow())
                        drawRect(dockLift)
                        // No refraction shader (older Android): a white / black veil so the dock stays readable
                        if (!isRuntimeShaderSupported()) {
                            drawRect(
                                mix(Color.White, Color(0xFF1C1C1E))
                                    .copy(alpha = 0.6f)
                            )
                        }
                    }
                )
                .then(interactiveHighlight.modifier)
                .height(barHeight)
                .fillMaxWidth()
                .padding(4f.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )

        CompositionLocalProvider(
            LocalLiquidBottomTabScale provides {
                lerp(1f, 1.2f, dampedDragAnimation.pressProgress)
            }
        ) {
            Row(
                Modifier
                    .clearAndSetSemantics {}
                    .alpha(0f)
                    .layerBackdrop(tabsBackdrop)
                    .graphicsLayer {
                        translationX = panelOffset
                    }
                    .drawBackdrop(
                        backdrop = backdrop,
                        shape = { Capsule() },
                        effects = {
                            // Black thumb: darken the page seen through the capsule first so it reads as true
                            // black yet keeps a little see-through. This is the backdrop only: the labels are
                            // drawn on top of it, so they keep their colour.
                            if ((DockSettings.thumbBlack > 0.5f && !isLightTheme) && !DockSettings.thumbColor.on) {
                                colorControls(brightness = -DockSettings.thumbBlackDark / 100f, saturation = 0f)
                            }
                            val progress = dampedDragAnimation.pressProgress
                            vibrancy()
                            blur(DockSettings.thumbBlurDp.dp.toPx())
                            val r = DockSettings.dockRefractionPercent / 100f
                            lens(
                                24f.dp.toPx() * progress * r,
                                24f.dp.toPx() * progress * r
                            )
                        },
                        highlight = {
                            val progress = dampedDragAnimation.pressProgress
                            glassHighlight(DockSettings.dockHighlightBrightness / 100f, progress)
                        },
                        darkHighlight = {
                            val progress = dampedDragAnimation.pressProgress
                            glassDarkRim(DockSettings.dockDarkRim / 100f * (if (isLightTheme) DockSettings.lightRimScale / 100f else 1f), progress)
                        },
                        darkHighlight2 = {
                            val progress = dampedDragAnimation.pressProgress
                            glassDarkRimTop(DockSettings.dockDarkRim / 100f * (if (isLightTheme) DockSettings.lightRimScale / 100f else 1f), progress)
                        },
                        onDrawSurface = {
                            drawRect(thumbContainerNow())
                            if (!(DockSettings.thumbBlack > 0.5f && !isLightTheme) && !DockSettings.thumbColor.on) drawRect(thumbLift)
                        }
                    )
                    .then(interactiveHighlight.modifier)
                    .height(barHeight - 8f.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 4f.dp)
                    .graphicsLayer {
                        colorFilter = ColorFilter.tint(
                            selectedColor?.invoke() ?: if (DockSettings.accentNormal.on) androidx.compose.ui.graphics.lerp(
                                DockSettings.accentNormal.color(!isLightTheme),
                                DockSettings.accentPhotos.color(!isLightTheme),
                                selectedIconFade().coerceIn(0f, 1f)
                            ) else androidx.compose.ui.graphics.lerp(
                                accentNow(), Color.White, DockSettings.tabLiftPercent / 100f * selectedIconFade()
                            ).copy(alpha = 1f - DockSettings.tabFadePercent / 100f * selectedIconFade())
                        )
                    },
                verticalAlignment = Alignment.CenterVertically,
                content = content
            )
        }

        Box(
            Modifier
                .padding(horizontal = 4f.dp)
                .graphicsLayer {
                    translationX =
                        if (isLtr) dampedDragAnimation.value * tabWidth + panelOffset
                        else size.width - (dampedDragAnimation.value + 1f) * tabWidth + panelOffset
                }
                .then(interactiveHighlight.gestureModifier)
                .then(dampedDragAnimation.modifier)
                .drawBackdrop(
                    backdrop = rememberCombinedBackdrop(backdrop, tabsBackdrop),
                    shape = { Capsule() },
                    effects = {
                        val progress = dampedDragAnimation.pressProgress
                        val r = DockSettings.dockRefractionPercent / 100f
                        lens(
                            10f.dp.toPx() * progress * r,
                            14f.dp.toPx() * progress * r,
                            chromaticAberration = true,
                            chromaStrength = DockSettings.chromaStrength / 100f,
                            chromaTop = DockSettings.chromaTop / 100f
                        )
                    },
                    highlight = {
                        val progress = dampedDragAnimation.pressProgress
                        glassHighlight(DockSettings.dockHighlightBrightness / 100f, progress)
                    },
                    shadow = {
                        val progress = dampedDragAnimation.pressProgress
                        val a = com.kyant.backdrop.GlassShadow.alpha * progress
                        if (a <= 0f) null else Shadow(alpha = a)
                    },
                    darkHighlight = {
                        val progress = dampedDragAnimation.pressProgress
                        glassDarkRim(DockSettings.dockDarkRim / 100f * (if (isLightTheme) DockSettings.lightRimScale / 100f else 1f), progress)
                    },
                    darkHighlight2 = {
                        val progress = dampedDragAnimation.pressProgress
                        glassDarkRimTop(DockSettings.dockDarkRim / 100f * (if (isLightTheme) DockSettings.lightRimScale / 100f else 1f), progress)
                    },
                    innerShadow = {
                        val progress = dampedDragAnimation.pressProgress
                        InnerShadow(
                            radius = 8f.dp * progress,
                            alpha = progress
                        )
                    },
                    layerBlock = {
                        scaleX = dampedDragAnimation.scaleX
                        scaleY = dampedDragAnimation.scaleY
                        // The animation's velocity is relative to the whole travel (tabs - 1 tab
                        // widths). Convert it to real finger speed so the squash-and-stretch feels
                        // the same whether the dock has 2 tabs or 4.
                        val travelPx = (tabsCount - 1) * tabWidth
                        val velocity = dampedDragAnimation.velocity * travelPx / 240f.dp.toPx() / 10f
                        scaleX /= 1f - (velocity * 0.75f).fastCoerceIn(-0.2f, 0.2f)
                        scaleY *= 1f - (velocity * 0.25f).fastCoerceIn(-0.2f, 0.2f)
                    },
                    onDrawSurface = {
                        val progress = dampedDragAnimation.pressProgress
                        // A white veil would turn the black thumb grey: only for the normal thumb
                        // With a custom colour the colour already comes from the layer behind (under the labels): a veil here would cover the labels
                        if (!DockSettings.thumbColor.on && !(DockSettings.thumbBlack > 0.5f && !isLightTheme)) {
                            drawRect(
                                mix(Color.Black.copy(0.1f), Color.White.copy(0.1f)),
                                alpha = 1f - progress
                            )
                        }
                        drawRect(
                            mix(
                                Color.Black.copy(alpha = 0.03f * progress * thumbEffectFactor),
                                Color.White.copy(alpha = 0.1f * progress * thumbEffectFactor)
                            )
                        )
                    }
                )
                .height(barHeight - 8f.dp)
                .fillMaxWidth(1f / tabsCount)
        )
    }
}
