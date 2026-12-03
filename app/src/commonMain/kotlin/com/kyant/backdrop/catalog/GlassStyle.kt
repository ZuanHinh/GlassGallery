package com.kyant.backdrop.catalog

import androidx.compose.ui.graphics.Color
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.highlight.HighlightStyle

/**
 * Rim light of the glass. [angle] is the direction the light comes from (45 = diagonal,
 * 90 = vertical, 0 = horizontal), [brightness] 0..1 scales how bright it is.
 */
fun glassHighlight(angle: Float, brightness: Float, alpha: Float = 1f): Highlight = Highlight(
    alpha = alpha,
    style = HighlightStyle.Default(
        color = Color.White.copy(alpha = (0.5f * brightness).coerceIn(0f, 1f)),
        angle = angle
    )
)
