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

import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import java.io.InputStream
import java.util.concurrent.ConcurrentHashMap

/** Where the video sits inside a Motion Photo file: from byte [start], [length] bytes long. */
internal class MotionInfo(val start: Long, val length: Long)

/**
 * iPhone Live Photos: a picture (HEIC or JPEG) and a short .MOV of the same name in the same folder.
 * [videoOf] maps a picture (by its caption key) to its clip; it is filled when the library is read.
 */
internal object LivePhotos {
    @Volatile
    var videoOf: Map<String, Photo> = emptyMap()

    fun videoFor(p: Photo): Photo? = if (p.isVideo) null else videoOf[captionKey(p)]
}

/**
 * Motion Photos (Google Camera, Samsung and others) are a JPEG with a short mp4 video glued to the
 * end. The picture's XMP says so and says how long the video is.
 */
internal object MotionPhotos {
    val version = mutableIntStateOf(0)
    private val NONE = MotionInfo(-1, 0)
    private val known = ConcurrentHashMap<String, MotionInfo>()
    private val asked = ConcurrentHashMap.newKeySet<String>()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /** True when the photo is a Motion Photo; the first time it is asked, it finds out in the background. */
    fun isMotion(context: Context, p: Photo): Boolean {
        version.intValue // read: whoever asks is told again when something new is known
        if (p.isVideo) return false
        if (LivePhotos.videoFor(p) != null) return true
        val key = captionKey(p)
        known[key]?.let { return it.start >= 0 }
        if (asked.add(key)) {
            val app = context.applicationContext
            scope.launch {
                val info = try { detect(app, p) } catch (_: Throwable) { null }
                known[key] = info ?: NONE
                if (info != null) version.intValue++
            }
        }
        return false
    }

    /** True for an iPhone Live Photo (its clip is a separate file). */
    fun isLive(p: Photo): Boolean = LivePhotos.videoFor(p) != null

    /** The silent video to play when the photo is held: the paired clip, or the one inside the file. */
    fun open(context: Context, p: Photo): AndroidViewerVideo? {
        LivePhotos.videoFor(p)?.let { return AndroidViewerVideo(context, it.uri, muted = true) }
        return extract(context, p)?.let { f -> AndroidViewerVideo(context, Uri.fromFile(f), muted = true) }
    }

    /** The last 64 KB of the file as text (old Samsung Motion Photos list "MotionPhoto_Data" there). */
    private fun tailText(context: Context, p: Photo, total: Long): String {
        val n = minOf(total, 65536L).toInt()
        return try {
            context.contentResolver.openInputStream(p.uri)?.use { s ->
                skipFully(s, total - n)
                val b = ByteArray(n)
                var k = 0
                while (k < n) { val r = s.read(b, k, n - k); if (r <= 0) break; k += r }
                String(b, 0, k, Charsets.ISO_8859_1)
            } ?: ""
        } catch (_: Throwable) {
            ""
        }
    }

    private fun skipFully(s: InputStream, n: Long) {
        var left = n
        while (left > 0) {
            val k = s.skip(left)
            if (k <= 0) { if (s.read() < 0) return; left-- } else left -= k
        }
    }

    private fun hasFtypAt(context: Context, p: Photo, at: Long): Boolean = try {
        context.contentResolver.openInputStream(p.uri)?.use { s ->
            skipFully(s, at)
            val b = ByteArray(8)
            var n = 0
            while (n < 8) { val r = s.read(b, n, 8 - n); if (r <= 0) break; n += r }
            n == 8 && b[4] == 'f'.code.toByte() && b[5] == 't'.code.toByte() && b[6] == 'y'.code.toByte() && b[7] == 'p'.code.toByte()
        } ?: false
    } catch (_: Throwable) {
        false
    }

    /** The start of the first "ftyp" box after the picture's own header (a last resort). */
    private fun scanForFtyp(context: Context, p: Photo): Long {
        val s = context.contentResolver.openInputStream(p.uri) ?: return -1
        s.use {
            val buf = ByteArray(65536 + 3)
            var carry = 0
            var base = 0L // file offset of buf[0]
            while (true) {
                val r = it.read(buf, carry, 65536)
                if (r <= 0) return -1
                val end = carry + r
                for (i in 0..end - 4) {
                    val at = base + i
                    if (at >= 4096 && i >= 0 && buf[i] == 'f'.code.toByte() && buf[i + 1] == 't'.code.toByte() &&
                        buf[i + 2] == 'y'.code.toByte() && buf[i + 3] == 'p'.code.toByte()
                    ) return at - 4
                }
                // keep the last 3 bytes: the word may be cut between two reads
                System.arraycopy(buf, end - 3, buf, 0, 3)
                base += end - 3
                carry = 3
            }
        }
    }

    private fun detect(context: Context, p: Photo): MotionInfo? {
        val cr = context.contentResolver
        val head = cr.openInputStream(p.uri)?.use { s ->
            val buf = ByteArray(262144)
            var n = 0
            while (n < buf.size) { val r = s.read(buf, n, buf.size - n); if (r <= 0) break; n += r }
            String(buf, 0, n, Charsets.ISO_8859_1)
        } ?: return null
        val flagged = head.contains("MotionPhoto=\"1\"") || head.contains("MotionPhoto>1<") ||
            head.contains("MicroVideo=\"1\"") || head.contains("MicroVideo>1<")
        val total = cr.openAssetFileDescriptor(p.uri, "r")?.use { it.length } ?: return null
        if (total <= 0) return null
        if (!flagged) {
            // Older Samsung phones: no XMP, but the end of the file names the video ("MotionPhoto_Data")
            if (!tailText(context, p, total).contains("MotionPhoto_Data")) return null
            val at = scanForFtyp(context, p)
            return if (at in 1 until total) MotionInfo(at, total - at) else null
        }
        var length = -1L
        for (m in Regex("<Container:Item[^>]*>").findAll(head)) {
            val el = m.value
            if (!el.contains("video/mp4")) continue
            Regex("Item:Length=\"(\\d+)\"").find(el)?.let { length = it.groupValues[1].toLong() }
            if (length > 0) break
        }
        if (length <= 0) Regex("GCamera:MicroVideoOffset=\"(\\d+)\"").find(head)?.let { length = it.groupValues[1].toLong() }
        var start = if (length in 1 until total) total - length else -1L
        if (start < 0 || !hasFtypAt(context, p, start)) {
            start = scanForFtyp(context, p)
            if (start < 0) return null
            length = total - start
        }
        return MotionInfo(start, length)
    }

    /** The video of the photo written to a file the player can open (reused when it is already there). */
    fun extract(context: Context, p: Photo): File? {
        val key = captionKey(p)
        val info = known[key]?.takeIf { it.start >= 0 } ?: detect(context, p) ?: return null
        val dir = context.cacheDir
        val f = File(dir, "motion_${key}_${info.length}.mp4")
        if (f.exists() && f.length() == info.length) { f.setLastModified(System.currentTimeMillis()); return f }
        context.contentResolver.openInputStream(p.uri)?.use { s ->
            skipFully(s, info.start)
            f.outputStream().use { o -> s.copyTo(o) }
        } ?: return null
        if (f.length() != info.length) { f.delete(); return null }
        // Keep only the latest few
        dir.listFiles { x -> x.name.startsWith("motion_") }?.sortedByDescending { it.lastModified() }?.drop(12)?.forEach { it.delete() }
        return f
    }
}
