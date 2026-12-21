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

/** Opens the viewer on a list of photos that is not the library (the search results). */
internal fun openSearchViewer(
    context: Context,
    controller: PhotoGridController,
    photos: List<Photo>,
    idx: Int,
    rect: FloatArray,
    corner: Float,
    lvl: Int,
    cellOf: (Int) -> FloatArray?
) {
    if (photos.getOrNull(idx) == null) return
    controller.viewerIndex = idx
    controller.viewer = ViewerRequest(
        index = idx,
            count = photos.size,
            cell = rect,
            cornerDp = corner,
            startDim = 0f,
            item = { i ->
                val ph = photos[i.coerceIn(0, photos.size - 1)]
                ViewerItem(ph.aspect, viewerDate(ph.dateMillis), viewerTime(ph.dateMillis), ph.isVideo, MotionPhotos.isMotion(context, ph), MotionPhotos.isLive(ph))
            },
            image = { i ->
                photos.getOrNull(i)?.let { cachedThumb(it.id, 0) ?: cachedThumb(it.id, lvl) ?: cachedThumb(it.id, 3) ?: cachedThumb(it.id, 2) ?: cachedThumb(it.id, 1) }
            },
            thumb = { i ->
                thumbVersion.intValue
                photos.getOrNull(i)?.let { cachedThumb(it.id, 3) ?: cachedThumb(it.id, 2) ?: cachedThumb(it.id, 1) ?: cachedThumb(it.id, 0) }
            },
            ensureThumb = { i ->
                val ph = photos.getOrNull(i)
                if (ph != null && cachedThumb(ph.id, 3) == null) {
                    val bmp = withContext(decodeDispatcher) {
                        decodeGate.withPermit {
                            loadThumbnail(context, ph, thumbEdge(3))?.toGpuBitmap()?.asImageBitmap()
                        }
                    }
                    if (bmp != null) {
                        thumbCache.put(cacheKey(ph.id, 3), bmp)
                        thumbVersion.intValue++
                    }
                }
            },
            full = { i -> photos.getOrNull(i)?.let { ph -> withContext(fullDispatcher) { ensureActive(); loadFullImage(context, ph) } } },
            place = { i -> photos.getOrNull(i)?.let { ph -> if (ph.isVideo) null else withContext(Dispatchers.IO) { photoPlace(context, ph) } } },
            cellOf = cellOf,
            video = { i -> photos.getOrNull(i)?.let { ph -> if (ph.isVideo) AndroidViewerVideo(context, ph.uri) else null } },
            motion = { i ->
                photos.getOrNull(i)?.let { ph -> withContext(Dispatchers.IO) { MotionPhotos.open(context, ph) } }
            },
            haptic = { s -> hapticTick(context, s) },
            shareTarget = { i -> photos.getOrNull(i) },
            details = { i -> photos.getOrNull(i)?.let { ph -> withContext(Dispatchers.IO) { viewerDetails(context, ph) } } },
            caption = { i -> photos.getOrNull(i)?.let { captionPrefs(context).getString(captionKey(it), "") } ?: "" },
            mapImage = { la, lo, w, h -> withContext(Dispatchers.IO) { fetchMapImage(context, la, lo, w, h) } },
            preview = { i -> photos.getOrNull(i)?.let { ph -> withContext(previewDispatcher) { ensureActive(); loadFullImage(context, ph, DockSettings.viewerPreviewPx.toInt()) } } },
            ocr = { i, pos -> photos.getOrNull(i)?.let { ph -> runOcr(context, ph, pos) } },
            copyText = { s ->
                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                cm.setPrimaryClip(android.content.ClipData.newPlainText("text", s))
            },
            megapixels = { i -> photos.getOrNull(i)?.let { it.width.toLong() * it.height / 1_000_000f } ?: 0f },
            keywords = { i -> photos.getOrNull(i)?.let { ph -> captionPrefs(context).getString("kw_" + captionKey(ph), "")?.split('\u0001')?.filter { it.isNotEmpty() } } ?: emptyList() },
            saveKeywords = { i, list ->
                photos.getOrNull(i)?.let { ph ->
                    val e = captionPrefs(context).edit()
                    if (list.isEmpty()) e.remove("kw_" + captionKey(ph)) else e.putString("kw_" + captionKey(ph), list.joinToString("\u0001"))
                    e.apply()
                }
            },
            saveCaption = { i, text ->
                photos.getOrNull(i)?.let { ph ->
                    val e = captionPrefs(context).edit()
                    if (text.isBlank()) e.remove(captionKey(ph)) else e.putString(captionKey(ph), text)
                    e.apply()
                }
            },
            menuAction = { i, a -> photos.getOrNull(i)?.let { viewerMenuAction(context, it, a) } }
    )
}
