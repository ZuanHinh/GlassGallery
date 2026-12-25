package com.kyant.backdrop.catalog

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
    var blur by mutableFloatStateOf(DEFAULT_BLUR.toFloat())   // blur radius (dp)
    var tint by mutableFloatStateOf(DEFAULT_TINT.toFloat())   // how solid the bar is once scrolled (%)
}

/** 0 at the top of the page, 1 once the content has slid under the bar. */
@Composable
fun sheetBarAmount(scrolled: Boolean): Float {
    val under by animateFloatAsState(if (scrolled) 1f else 0f, label = "bar")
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

/** The grey line along the bottom of the bar. */
@Composable
fun BoxScope.SheetBarLine() {
    Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(1.dp).background(Color.Gray.copy(alpha = 0.4f)))
}
