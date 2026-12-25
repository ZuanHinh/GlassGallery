package com.kyant.backdrop.catalog

import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.LayerBackdrop
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.LocalOverscrollFactory
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur

/** The blurred bar at the top of the sheets. */
object SheetBar {
    const val DEFAULT_BLUR = 20
    const val DEFAULT_TINT = 60
    const val DEFAULT_START = 10
    const val DEFAULT_LINE_GREY = 128
    const val DEFAULT_LINE_A = 40
    var start by mutableFloatStateOf(DEFAULT_START.toFloat()) // how far (% of the bar) content slides under before it shows
    var lineR by mutableFloatStateOf(DEFAULT_LINE_GREY.toFloat())
    var lineG by mutableFloatStateOf(DEFAULT_LINE_GREY.toFloat())
    var lineB by mutableFloatStateOf(DEFAULT_LINE_GREY.toFloat())
    var lineA by mutableFloatStateOf(DEFAULT_LINE_A.toFloat())
    var blur by mutableFloatStateOf(DEFAULT_BLUR.toFloat())   // blur radius (dp)
    var tint by mutableFloatStateOf(DEFAULT_TINT.toFloat())   // how solid the bar is once scrolled (%)
}

/** 0 at the top of the page, 1 once the content has slid under the bar. */
@Composable
fun sheetBarAmount(scrolled: Boolean): Float {
    val under by animateFloatAsState(if (scrolled) 1f else 0f, tween(200), label = "bar")
    return under
}

/**
 * The bar itself: solid at the top of the page; once scrolled it blurs what [body] recorded (the
 * page, with its background) under a veil of the page colour. A thin grey line closes it.
 */
fun Modifier.sheetBar(body: Backdrop, color: Color, under: () -> Float): Modifier =
    drawBackdrop(
        backdrop = body,
        shape = { RectangleShape },
        effects = { if (SheetBar.blur > 0f) blur(SheetBar.blur.dp.toPx()) },
        highlight = null,
        shadow = null,
        onDrawSurface = {
            val target = (SheetBar.tint / 100f).coerceIn(0f, 1f)
            drawRect(color.copy(alpha = 1f - under() * (1f - target)))
        }
    )

/** The line along the bottom of the bar; it fades in with the blur. */
@Composable
fun BoxScope.SheetBarLine(under: () -> Float) {
    val color = Color(
        SheetBar.lineR / 255f, SheetBar.lineG / 255f, SheetBar.lineB / 255f, (SheetBar.lineA / 100f).coerceIn(0f, 1f)
    )
    Box(
        Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(1.dp)
            .graphicsLayer { alpha = under() }
            .background(color)
    )
}

/** In px: how far a page scrolls, from rest, before the bar shows. [gap] is the space above the content. */
@Composable
fun sheetBarStart(gap: Dp, bar: Dp): Float =
    with(LocalDensity.current) { (gap + bar * (SheetBar.start / 100f)).toPx() }

/** What a sheet page scrolls, recorded with the page colour for the bar to blur. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SheetBarBody(body: LayerBackdrop, color: Color, pull: SheetPull, content: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize().layerBackdrop(body).background(color)) {
        CompositionLocalProvider(LocalOverscrollFactory provides pull, content = content)
    }
}
