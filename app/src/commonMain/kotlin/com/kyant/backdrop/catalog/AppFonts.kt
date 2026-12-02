package com.kyant.backdrop.catalog

import androidx.compose.ui.text.font.FontFamily

/** App-wide fonts. The host app sets [factory] at start-up (Pretendard on Android). */
object AppFonts {
    /** Builds a font family for a weight between 100 and 900. */
    var factory: (Int) -> FontFamily = { FontFamily.Default }

    fun family(weight: Int): FontFamily = factory(weight)

    /** Regular weight (400): body text. */
    val regular: FontFamily get() = family(400)
}
