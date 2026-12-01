package com.kyant.backdrop.catalog

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier

/** Lets the rest of the UI ask the photo grid to scroll. */
class PhotoGridController {
    var newestRequest by mutableIntStateOf(0)
        private set
    var oldestRequest by mutableIntStateOf(0)
        private set

    fun scrollToNewest() {
        newestRequest++
    }

    fun scrollToOldest() {
        oldestRequest++
    }
}

/**
 * Full-screen photo library: oldest at the top, newest at the bottom, opens at the newest.
 * Columns: 5 by default; pinch to switch between 1 / 3 / 5 / 10 / 20 per row.
 */
@Composable
expect fun PhotoGrid(
    controller: PhotoGridController,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues()
)
