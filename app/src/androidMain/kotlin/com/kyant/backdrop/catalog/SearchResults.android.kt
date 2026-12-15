package com.kyant.backdrop.catalog

import android.Manifest
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.provider.Settings
import android.util.LruCache
import android.util.Size
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.draw.clip
import java.util.concurrent.Executors
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.flow.first
import androidx.compose.foundation.layout.Spacer
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.unit.IntSize
import android.graphics.ImageDecoder
import kotlin.math.exp
import kotlin.math.roundToInt
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.text.font.FontSynthesis
import androidx.compose.ui.unit.Dp
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.IntOffset
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.derivedStateOf
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import kotlinx.coroutines.withTimeoutOrNull
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.TransformOrigin
import kotlin.math.pow
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.delay
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import kotlin.math.abs
import androidx.compose.ui.graphics.asAndroidBitmap
import kotlin.math.hypot
import kotlin.math.tanh
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import java.util.Calendar
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.Canvas
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow

private fun levelForColumns(cols: Int) = when (cols) { 1 -> 0; 3 -> 1; else -> 2 }

@Composable
private fun SearchThumbs(photos: List<Photo>, list: LazyListState, topRows: Int, cols: Int) {
    val context = LocalContext.current
    LaunchedEffect(photos, cols) {
        var dirty = false
        launch {
            while (true) {
                delay(80)
                if (dirty) { dirty = false; thumbVersion.intValue++ }
            }
        }
        snapshotFlow {
            val v = list.layoutInfo.visibleItemsInfo
            if (v.isEmpty()) null else v.first().index to v.last().index
        }.distinctUntilChanged().collectLatest { range ->
            if (range == null) return@collectLatest
            delay(40)
            val need = ArrayList<Pair<Photo, Int>>()
            for (item in (range.first - 2)..(range.second + 2)) {
                if (item < 1) continue
                if (item in 1..topRows) {
                    for (c in 0 until 3) photos.getOrNull((item - 1) * 3 + c)?.let { need.add(it to 1) }
                } else if (item >= topRows + 2) {
                    val r = item - topRows - 2
                    for (c in 0 until cols) photos.getOrNull(r * cols + c)?.let { need.add(it to levelForColumns(cols)) }
                }
            }
            coroutineScope {
                for ((p, lv) in need) {
                    if (cachedAtLeast(p.id, lv) != null) continue
                    launch {
                        val b = withContext(decodeDispatcher) {
                            decodeGate.withPermit {
                                ensureActive()
                                loadThumbnail(context, p, thumbEdge(lv))?.toGpuBitmap()?.asImageBitmap()
                            }
                        }
                        if (b != null) { thumbCache.put(cacheKey(p.id, lv), b); dirty = true }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchRow(photos: List<Photo>, row: Int, columns: Int, level: Int, gapPx: Float, onTap: (Int, FloatArray) -> Unit) {
    var rowOrigin by remember { mutableStateOf(Offset.Zero) }
    var rowSize by remember { mutableStateOf(IntSize.Zero) }
    Box(
        Modifier
            .onGloballyPositioned { rowOrigin = it.positionInWindow(); rowSize = it.size }
            .pointerInput(photos, columns, row, gapPx) {
                detectTapGestures { off ->
                    val cw = (rowSize.width - gapPx * (columns - 1)) / columns
                    val col = (off.x / (cw + gapPx)).toInt().coerceIn(0, columns - 1)
                    val idx = row * columns + col
                    if (idx < photos.size) {
                        onTap(idx, floatArrayOf(rowOrigin.x + col * (cw + gapPx), rowOrigin.y, cw, rowSize.height.toFloat()))
                    }
                }
            }
    ) {
        PhotoRow(photos, row, columns, level, gapPx)
    }
}

@Composable
actual fun SearchResultsView(
    query: String,
    controller: PhotoGridController,
    topPadding: Dp,
    bottomPadding: Dp,
    textColor: Color,
    onCount: (Int) -> Unit,
    onOpened: () -> Unit,
    underY: Float,
    onPhotosUnder: (Boolean) -> Unit,
    modifier: Modifier
) {
    val context = LocalContext.current
    @Suppress("UNCHECKED_CAST")
    val all = (controller.photoCache as? List<Photo>) ?: emptyList()
    var results by remember { mutableStateOf<List<Photo>>(emptyList()) }
    val ver = SearchIndex.version.intValue
    LaunchedEffect(query, all, ver) {
        delay(150)
        val r = withContext(Dispatchers.Default) { SearchIndex.search(context, all, query) }
        results = r
        onCount(r.size)
    }
    val list = rememberLazyListState()
    LaunchedEffect(query) { list.scrollToItem(0) }
    // Tells the page when a photo has come up under the two buttons beside the title
    LaunchedEffect(list, underY) {
        snapshotFlow { list.layoutInfo.visibleItemsInfo.any { it.index >= 1 && it.offset < underY && it.offset + it.size > 0 } }
            .distinctUntilChanged()
            .collect { onPhotosUnder(it) }
    }
    var cols by remember { mutableIntStateOf(5) }
    val level = levelForColumns(cols)
    val top = remember(results) { results.take(9) }
    val topRows = (top.size + 2) / 3
    val density = LocalDensity.current
    val gapMain = with(density) { spacingFor(cols).toPx() }
    val gapTop = with(density) { spacingFor(3).toPx() }
    val listOrigin = remember { floatArrayOf(0f, 0f) }
    SearchThumbs(results, list, topRows, cols)

    fun rowRect(itemIdx: Int, columns: Int, col: Int, gap: Float): FloatArray? {
        val it = list.layoutInfo.visibleItemsInfo.firstOrNull { x -> x.index == itemIdx } ?: return null
        val w = list.layoutInfo.viewportSize.width
        val cw = (w - gap * (columns - 1)) / columns
        return floatArrayOf(listOrigin[0] + col * (cw + gap), listOrigin[1] + it.offset, cw, it.size.toFloat())
    }

    fun open(photosList: List<Photo>, idx: Int, rect: FloatArray, lvl: Int, columnsNow: Int, gapNow: Float, topRowsNow: Int, topNow: Int) {
        val cellOf: (Int) -> FloatArray? = { i ->
            (if (i < topNow) rowRect(1 + i / 3, 3, i % 3, gapTop) else null)
                ?: rowRect(topRowsNow + 2 + i / columnsNow, columnsNow, i % columnsNow, gapNow)
        }
        openSearchViewer(context, controller, photosList, idx, rect, cornerFor(lvl), lvl, cellOf)
        onOpened()
    }

    val headStyle = TextStyle(textColor, 21.sp, fontFamily = AppFonts.family(600), fontSynthesis = FontSynthesis.None)
    val grayStyle = TextStyle(Color(0xFF979797), 14.sp, fontFamily = AppFonts.family(400), fontSynthesis = FontSynthesis.None)
    val steps = intArrayOf(1, 3, 5)
    LazyColumn(
        state = list,
        contentPadding = PaddingValues(top = topPadding, bottom = bottomPadding),
        modifier = modifier
            .onGloballyPositioned { val p = it.positionInWindow(); listOrigin[0] = p.x; listOrigin[1] = p.y }
            .pointerInput(Unit) {
                // Two fingers spreading / pinching change how many photos are in a row (1, 3 or 5)
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    var acc = 1f
                    do {
                        val ev = awaitPointerEvent(PointerEventPass.Initial)
                        if (ev.changes.count { it.pressed } >= 2) {
                            acc *= ev.calculateZoom()
                            val at = steps.indexOf(cols)
                            if (acc > 1.3f && at > 0) { cols = steps[at - 1]; acc = 1f }
                            else if (acc < 0.77f && at < steps.size - 1) { cols = steps[at + 1]; acc = 1f }
                        }
                    } while (ev.changes.any { it.pressed })
                }
            }
    ) {
        item {
            Column(Modifier.padding(start = 20.dp, top = 8.dp, bottom = 8.dp)) {
                if (results.isNotEmpty()) BasicText(AppStrings.pick("Top kết quả", "Top Results"), style = headStyle)
                val total = SearchIndex.total.intValue
                val done = SearchIndex.done.intValue
                if (total > 0 && done < total) {
                    BasicText(
                        AppStrings.pick("Đang phân tích ảnh để tìm kiếm: $done/$total", "Analysing photos for search: $done/$total"),
                        style = grayStyle,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                if (results.isEmpty()) {
                    BasicText(
                        AppStrings.pick("Không có kết quả", "No results"),
                        style = headStyle,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                }
            }
        }
        if (results.isNotEmpty()) {
            items(topRows) { r ->
                SearchRow(top, r, 3, 1, gapTop) { idx, rect ->
                    open(results, idx, rect, 1, cols, gapMain, topRows, top.size)
                }
            }
            item {
                BasicText(
                    AppStrings.pick("${results.size} kết quả", "${results.size} results"),
                    style = headStyle,
                    modifier = Modifier.padding(start = 20.dp, top = 16.dp, bottom = 8.dp)
                )
            }
            items((results.size + cols - 1) / cols) { r ->
                SearchRow(results, r, cols, level, gapMain) { idx, rect ->
                    open(results, idx, rect, level, cols, gapMain, topRows, top.size)
                }
            }
        }
    }
}

@Composable
private fun SearchRecentCard(q: String, controller: PhotoGridController, onClick: () -> Unit) {
    val context = LocalContext.current
    @Suppress("UNCHECKED_CAST")
    val all = (controller.photoCache as? List<Photo>) ?: emptyList()
    var found by remember(q) { mutableStateOf<List<Photo>>(emptyList()) }
    val ver = SearchIndex.version.intValue
    LaunchedEffect(q, all, ver) {
        val r = withContext(Dispatchers.Default) { SearchIndex.search(context, all, q).take(3) }
        found = r
        for (p in r) {
            if (cachedAtLeast(p.id, 1) != null) continue
            val b = withContext(decodeDispatcher) {
                decodeGate.withPermit { loadThumbnail(context, p, thumbEdge(1))?.toGpuBitmap()?.asImageBitmap() }
            }
            if (b != null) { thumbCache.put(cacheKey(p.id, 1), b); thumbVersion.intValue++ }
        }
    }
    val gapPx = with(LocalDensity.current) { 6.dp.toPx() }
    val radiusPx = with(LocalDensity.current) { 16.dp.toPx() }
    Box(
        Modifier
            .fillMaxWidth()
            .layout { measurable, constraints ->
                // Three square tiles side by side: the card is exactly one tile high
                val w = constraints.maxWidth
                val h = ((w - 2 * gapPx) / 3f).roundToInt().coerceAtLeast(1)
                val placeable = measurable.measure(androidx.compose.ui.unit.Constraints.fixed(w, h))
                layout(w, h) { placeable.place(0, 0) }
            }
            .clickable(onClick = onClick)
            .drawBehind {
                thumbVersion.intValue
                val tile = (size.width - 2 * gapPx) / 3f
                for (i in 0 until 3) {
                    val x = i * (tile + gapPx)
                    val p = found.getOrNull(i)
                    val path = Path().apply { addRoundRect(RoundRect(x, 0f, x + tile, tile, CornerRadius(radiusPx))) }
                    clipPath(path) {
                        drawRect(Color(0xFF2C2C2E).copy(alpha = if (p == null && found.isNotEmpty()) 0.0f else 1f), Offset(x, 0f), androidx.compose.ui.geometry.Size(tile, tile))
                        val img = if (p == null) null else cachedThumb(p.id, 1)
                        if (img != null) {
                            val scale = max(tile / img.width, tile / img.height)
                            val sw = (tile / scale).roundToInt().coerceIn(1, img.width)
                            val sh = (tile / scale).roundToInt().coerceIn(1, img.height)
                            drawImage(
                                img,
                                IntOffset((img.width - sw) / 2, (img.height - sh) / 2), IntSize(sw, sh),
                                IntOffset(x.roundToInt(), 0), IntSize(tile.roundToInt() + 1, tile.roundToInt() + 1),
                                filterQuality = FilterQuality.Low
                            )
                        }
                        // A faint darkening under the words
                        if (p != null || found.isEmpty()) {
                            drawRect(
                                Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.10f)), startY = tile * 0.4f, endY = tile),
                                Offset(x, 0f), androidx.compose.ui.geometry.Size(tile, tile)
                            )
                        }
                    }
                }
            },
        contentAlignment = Alignment.BottomStart
    ) {
        BasicText(
            "\u201C$q\u201D",
            maxLines = 1,
            style = TextStyle(Color.White, 18.sp, fontFamily = AppFonts.family(600), fontSynthesis = FontSynthesis.None),
            modifier = Modifier.padding(start = 12.dp, bottom = 10.dp, end = 12.dp)
        )
    }
}

@Composable
actual fun SearchRecentCards(items: List<String>, controller: PhotoGridController, onPick: (String) -> Unit, modifier: Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        for (q in items) SearchRecentCard(q, controller) { onPick(q) }
    }
}

@Composable
actual fun rememberRecentStore(): RecentStore {
    val app = LocalContext.current.applicationContext
    return remember {
        val p = app.getSharedPreferences("gallery_search", Context.MODE_PRIVATE)
        RecentStore(
            { p.getString("recent", "")?.split('\u0001')?.filter { it.isNotEmpty() } ?: emptyList() },
            { l -> p.edit().putString("recent", l.joinToString("\u0001")).apply() }
        )
    }
}
