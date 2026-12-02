package com.kyant.backdrop.catalog

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.font.FontFamily

/** App-wide fonts. The host app sets these at start-up (Pretendard on Android). */
object AppFonts {
    /** Regular weight (400): dock labels and body text. */
    var regular: FontFamily by mutableStateOf(FontFamily.Default)

    /** Bold weight (700): page titles. */
    var bold: FontFamily by mutableStateOf(FontFamily.Default)
}
