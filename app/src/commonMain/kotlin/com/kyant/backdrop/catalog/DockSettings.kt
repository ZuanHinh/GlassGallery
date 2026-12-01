package com.kyant.backdrop.catalog

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue

/** Live settings for the bottom dock. Updated by the host app (see MainActivity). */
object DockSettings {
    const val DEFAULT_DOCK_TRANSPARENCY_PERCENT = 60
    const val DEFAULT_THUMB_TRANSPARENCY_PERCENT = 80

    /** Opacity of the dock's glass tint: 0f = fully transparent, 1f = opaque. */
    var containerAlpha by mutableFloatStateOf(1f - DEFAULT_DOCK_TRANSPARENCY_PERCENT / 100f)

    /** Opacity of the tint seen by the floating thumb (the bubble shown while pressing). */
    var thumbAlpha by mutableFloatStateOf(1f - DEFAULT_THUMB_TRANSPARENCY_PERCENT / 100f)

    fun setDockTransparencyPercent(percent: Int) {
        containerAlpha = 1f - percent.coerceIn(0, 100) / 100f
    }

    fun setThumbTransparencyPercent(percent: Int) {
        thumbAlpha = 1f - percent.coerceIn(0, 100) / 100f
    }
}
