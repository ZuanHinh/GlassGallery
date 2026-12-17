package com.kyant.backdrop.catalog

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlin.math.roundToInt
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier

/** One photo's place on screen (like a grid item, but derived from a row of the list). */
class CellInfo(val index: Int, val row: Int, val offset: IntOffset, val size: IntSize)

class RowGridInfo(
    val visibleItemsInfo: List<CellInfo>,
    val beforeContentPadding: Int,
    val afterContentPadding: Int,
    val viewportSize: IntSize
)

/**
 * The photo grid is a list of ROWS (one node per row that draws all of its photos) instead of
 * one node per photo: hundreds fewer nodes to measure and place on every scrolled frame. This
 * class makes it look like a grid to the rest of the code: it turns the visible rows into
 * per-photo positions, and scrolls by photo index.
 */
class RowGridState(val columns: Int) {
    val list = LazyListState()
    var gapPx: Float = 0f
    var count: Int = 0

    private var srcInfo: Any? = null
    private var srcGap = -1f
    private var srcCount = -1
    private var built: RowGridInfo? = null

    val layoutInfo: RowGridInfo
        get() {
            val src = list.layoutInfo
            val b = built
            if (b != null && src === srcInfo && gapPx == srcGap && count == srcCount) return b
            val width = src.viewportSize.width
            val cellW = (width - gapPx * (columns - 1)) / columns
            val cells = ArrayList<CellInfo>(src.visibleItemsInfo.size * columns)
            // Make every offset a plain screen coordinate (distance from the top of the list view),
            // whether or not the list counts its top content padding in them: the first visible
            // row always starts at (top padding - how far it is scrolled up) on screen
            // (a row hidden under the top padding can come first in the list, so look for the
            // row that really is the first visible one)
            val ref = src.visibleItemsInfo.firstOrNull { it.index == list.firstVisibleItemIndex }
            val shift = if (ref != null) {
                (src.beforeContentPadding - list.firstVisibleItemScrollOffset) - ref.offset
            } else src.beforeContentPadding
            for (row in src.visibleItemsInfo) {
                for (c in 0 until columns) {
                    val idx = row.index * columns + c
                    if (idx >= count) break
                    cells.add(
                        CellInfo(
                            idx, row.index,
                            IntOffset((c * (cellW + gapPx)).roundToInt(), row.offset + shift),
                            IntSize(cellW.roundToInt(), row.size)
                        )
                    )
                }
            }
            val info = RowGridInfo(cells, src.beforeContentPadding, src.afterContentPadding, src.viewportSize)
            srcInfo = src
            srcGap = gapPx
            srcCount = count
            built = info
            return info
        }

    val canScrollForward: Boolean get() = list.canScrollForward
    val canScrollBackward: Boolean get() = list.canScrollBackward
    val isScrollInProgress: Boolean get() = list.isScrollInProgress

    /** Like [scrollToItem] but takes effect at the next layout, without waiting. */
    fun requestScroll(index: Int, scrollOffset: Int = 0) {
        list.requestScrollToItem(index / columns, scrollOffset)
    }

    /** Scrolls so the row holding photo [index] sits [scrollOffset] px above its resting place. */
    suspend fun scrollToItem(index: Int, scrollOffset: Int = 0) {
        list.scrollToItem(index / columns, scrollOffset)
    }
}

/** Lets the rest of the UI ask the photo grid to scroll. */
class PhotoGridController {
    var newestRequest by mutableIntStateOf(0)
        private set
    var oldestRequest by mutableIntStateOf(0)
        private set

    // Kept here (not inside the screen) so switching tab and coming back changes nothing:
    // same zoom level, same scroll position per level, same photo list.
    val gridStates: List<RowGridState> = listOf(1, 3, 5, 10, 20).map { RowGridState(it) }
    var levelIndex by mutableIntStateOf(2)

    /** The photo open in the full-screen viewer, if any (shown by PhotoViewerOverlay). */
    var viewer by mutableStateOf<ViewerRequest?>(null)

    /** Which photo the viewer is showing now (-1 = none). */
    var viewerIndex by mutableIntStateOf(-1)

    /** Back gesture hooks, set by the viewer; the platform's back handling calls them. */
    var viewerBackProgress: (Float, Boolean) -> Unit = { _, _ -> }
    var viewerBackCancel: () -> Unit = {}
    var viewerBackCommit: () -> Unit = {}

    /** Debug note shown as a toast while the red touch dots are on (who closed the viewer, ...). */
    var debugNote: (String) -> Unit = {}

    /** The held-photo preview, drawn above everything (set by the photo grid). */
    var holdOverlay by mutableStateOf<(@androidx.compose.runtime.Composable (com.kyant.backdrop.Backdrop) -> Unit)?>(null)
    var didInitialScroll: Boolean = false
    var photoCache: Any? = null

    /** Number of photos in the library. */
    var totalCount by mutableIntStateOf(0)

    /** How many of them are videos. */
    var videoCount by mutableIntStateOf(0)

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
