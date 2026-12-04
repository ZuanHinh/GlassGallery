package com.kyant.backdrop.catalog

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier

/** Lets the rest of the UI ask the photo grid to scroll. */
class PhotoGridController {
    var newestRequest by mutableIntStateOf(0)
        private set
    var oldestRequest by mutableIntStateOf(0)
        private set

    // Kept here (not inside the screen) so switching tab and coming back changes nothing:
    // same zoom level, same scroll position per level, same photo list.
    val gridStates: List<LazyGridState> = List(5) { LazyGridState() }
    var levelIndex by mutableIntStateOf(2)
    var didInitialScroll: Boolean = false
    var photoCache: Any? = null

    /** Number of photos in the library. */
    var totalCount by mutableIntStateOf(0)

    /** True while the list is scrolled all the way to the oldest photo. */
    var atTop by mutableStateOf(false)

    /** Where the sticky month pill rests (distance from the top of the screen). */
    var stickyTop by mutableStateOf(0.dp)

    /** Month and year shown in a small pill (10 per row), e.g. "Tháng 12" and "2026". */
    var monthLabel by mutableStateOf("")
    var yearLabel by mutableStateOf("")

    /** Small line under the title: item count at the newest page, date range elsewhere. */
    var subtitle by mutableStateOf("")

    /**
     * True as soon as any photo has scrolled in behind the dock, i.e. the list is no longer resting
     * at the newest end (where the last row stops just above the dock).
     */
    fun photosUnderDock(): Boolean {
        val info = gridStates[levelIndex].layoutInfo
        if (info.visibleItemsInfo.isEmpty() || totalCount == 0) return false
        val last = info.visibleItemsInfo.lastOrNull { it.index == totalCount - 1 } ?: return true
        val line = info.viewportSize.height - info.afterContentPadding
        return last.offset.y + last.size.height - line > 2
    }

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
