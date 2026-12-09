package com.kyant.backdrop.catalog

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp

/** Debug aid: a red dot under every finger touching the screen. Never consumes a touch. */
@Composable
fun TouchDots(content: @Composable () -> Unit) {
    var points by remember { mutableStateOf(emptyList<Offset>()) }
    Box(
        Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val ev = awaitPointerEvent(PointerEventPass.Initial)
                        points = if (DockSettings.touchDots > 0.5f) {
                            ev.changes.filter { it.pressed }.map { it.position }
                        } else emptyList()
                    }
                }
            }
            .drawWithContent {
                drawContent()
                val r = 16.dp.toPx()
                for (p in points) {
                    drawCircle(Color(0xFFFF3B30).copy(alpha = 0.55f), r, p)
                    drawCircle(Color(0xFFFF3B30), r, p, style = androidx.compose.ui.graphics.drawscope.Stroke(2.dp.toPx()))
                }
            }
    ) {
        content()
    }
}
