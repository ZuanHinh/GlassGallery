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

import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.label.ImageLabeling
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlin.coroutines.cancellation.CancellationException

private suspend fun <T> com.google.android.gms.tasks.Task<T>.awaitSearch(): T = suspendCancellableCoroutine { c ->
    addOnSuccessListener { c.resume(it) }
    addOnFailureListener { c.resumeWithException(it) }
}

/** Lower case, no accents ("Hoa Hồng" -> "hoa hong"), so typing without accents finds accented text. */
internal fun searchNorm(s: String): String =
    java.text.Normalizer.normalize(s, java.text.Normalizer.Form.NFD)
        .replace(Regex("\\p{Mn}+"), "")
        .replace('đ', 'd').replace('Đ', 'd')
        .lowercase()

// Vietnamese word -> the English names ML Kit gives to what it sees
private val VI_LABELS: Map<String, List<String>> = mapOf(
    "hoa" to listOf("flower", "petal", "plant"), "hoa hong" to listOf("rose", "flower"), "cay" to listOf("plant", "tree"),
    "la" to listOf("leaf"), "co" to listOf("grass"), "rung" to listOf("forest"), "nui" to listOf("mountain"),
    "bien" to listOf("sea", "beach", "ocean"), "bai bien" to listOf("beach"), "song" to listOf("river"),
    "ho" to listOf("lake"), "thac" to listOf("waterfall"), "troi" to listOf("sky"), "may" to listOf("cloud"),
    "hoang hon" to listOf("sunset"), "binh minh" to listOf("sunrise"), "dem" to listOf("night"),
    "tuyet" to listOf("snow"), "mat troi" to listOf("sun"), "trang" to listOf("moon"), "sa mac" to listOf("desert"),
    "dao" to listOf("island"), "hang" to listOf("cave"), "da" to listOf("rock"), "cat" to listOf("sand"),
    "nuoc" to listOf("water"), "ho boi" to listOf("swimming pool"),
    "cho" to listOf("dog"), "con cho" to listOf("dog"), "meo" to listOf("cat"), "chim" to listOf("bird"),
    "ca" to listOf("fish"), "ngua" to listOf("horse"), "bo" to listOf("cow"), "voi" to listOf("elephant"),
    "khi" to listOf("monkey"), "buom" to listOf("butterfly"), "con trung" to listOf("insect"), "tho" to listOf("rabbit"),
    "vit" to listOf("duck"), "thu cung" to listOf("pet"),
    "nguoi" to listOf("person"), "em be" to listOf("baby"), "tre em" to listOf("child"), "be" to listOf("baby", "child"),
    "nu cuoi" to listOf("smile"), "dam cuoi" to listOf("wedding"), "selfie" to listOf("selfie"),
    "mat" to listOf("face"), "toc" to listOf("hair"), "rau" to listOf("beard"), "kinh" to listOf("glasses"),
    "mu" to listOf("hat"), "ao" to listOf("clothing", "shirt"), "vay" to listOf("dress"), "giay" to listOf("shoe"),
    "ban tay" to listOf("hand"), "ngon tay" to listOf("finger"), "chan" to listOf("foot", "leg"), "hinh xam" to listOf("tattoo"),
    "do an" to listOf("food", "cuisine", "dish"), "mon an" to listOf("food", "cuisine", "dish"),
    "banh" to listOf("cake", "dessert"), "banh kem" to listOf("cake"), "pizza" to listOf("pizza"),
    "ca phe" to listOf("coffee"), "trai cay" to listOf("fruit"), "rau cu" to listOf("vegetable"),
    "xe" to listOf("vehicle"), "o to" to listOf("car"), "xe hoi" to listOf("car"), "xe may" to listOf("motorcycle"),
    "xe dap" to listOf("bicycle"), "xe buyt" to listOf("bus"), "xe tai" to listOf("truck"), "tau hoa" to listOf("train"),
    "may bay" to listOf("airplane"), "thuyen" to listOf("boat"), "tau" to listOf("ship", "boat"),
    "nha" to listOf("house", "building"), "toa nha" to listOf("building", "skyscraper"), "thanh pho" to listOf("city"),
    "cau" to listOf("bridge"), "duong" to listOf("road", "street"), "nha tho" to listOf("church"), "thap" to listOf("tower"),
    "cong vien" to listOf("park"), "vuon" to listOf("garden"), "phong" to listOf("room"), "phong ngu" to listOf("bedroom"),
    "bep" to listOf("kitchen"), "ban" to listOf("table"), "ghe" to listOf("chair"), "sach" to listOf("book"),
    "dien thoai" to listOf("mobile phone"), "may tinh" to listOf("computer", "laptop"), "tivi" to listOf("television"),
    "may anh" to listOf("camera"), "tranh" to listOf("painting", "art"), "dan" to listOf("musical instrument"),
    "phao hoa" to listOf("fireworks"), "le hoi" to listOf("festival", "event"), "tiec" to listOf("party"),
    "sinh nhat" to listOf("birthday", "party"), "the thao" to listOf("sport"), "bong" to listOf("ball"), "bong da" to listOf("ball")
)

internal class SearchEntry(val labels: String, val ocr: String, val flags: Int)

private class IndexDb(context: Context) : SQLiteOpenHelper(context, "search_index.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE idx (k TEXT PRIMARY KEY, labels TEXT, ocr TEXT, flags INTEGER)")
    }

    override fun onUpgrade(db: SQLiteDatabase, o: Int, n: Int) {}
}

/**
 * What the search page looks through: the words you saved on a photo, the objects ML Kit sees in it
 * and the text printed on it. Objects and text are found once per photo, quietly in the background
 * (never while a finger is on the screen), and kept in a small database on the phone.
 */
internal object SearchIndex {
    private val indexDispatcher = java.util.concurrent.Executors.newSingleThreadExecutor { r ->
        Thread {
            android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_BACKGROUND)
            r.run()
        }.apply { isDaemon = true }
    }.asCoroutineDispatcher()

    val entries = java.util.concurrent.ConcurrentHashMap<String, SearchEntry>()
    /** Bumped every few photos so an open search page can look again. */
    val version = mutableIntStateOf(0)
    val done = mutableIntStateOf(0)
    val total = mutableIntStateOf(0)

    @Volatile
    private var current: List<Photo> = emptyList()
    private var job: Job? = null
    private var db: IndexDb? = null

    fun start(context: Context, photos: List<Photo>) {
        current = photos
        if (job?.isActive == true) return
        val app = context.applicationContext
        job = CoroutineScope(SupervisorJob() + indexDispatcher + kotlinx.coroutines.CoroutineExceptionHandler { _, _ -> }).launch {
            // Opening the app comes first: the first screen of photos must not share the phone with this
            delay(20_000)
            // Whatever goes wrong, searching in the background must never take the app down: try again later
            while (true) {
                try {
                    run(app)
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Throwable) {
                    delay(60_000)
                }
            }
        }
    }

    private fun load(app: Context) {
        val d = IndexDb(app)
        db = d
        d.readableDatabase.rawQuery("SELECT k, labels, ocr, flags FROM idx", null).use { c ->
            while (c.moveToNext()) entries[c.getString(0)] = SearchEntry(c.getString(1) ?: "", c.getString(2) ?: "", c.getInt(3))
        }
    }

    private fun save(key: String, e: SearchEntry) {
        entries[key] = e
        try {
            val cv = android.content.ContentValues()
            cv.put("k", key); cv.put("labels", e.labels); cv.put("ocr", e.ocr); cv.put("flags", e.flags)
            db?.writableDatabase?.insertWithOnConflict("idx", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
        } catch (_: Throwable) {
        }
    }

    private var guard: android.content.SharedPreferences? = null

    private fun mark(v: String) {
        try { guard?.edit()?.putString("inflight", v)?.commit() } catch (_: Throwable) {}
    }

    private fun tell(app: Context, text: String) {
        android.os.Handler(android.os.Looper.getMainLooper()).post {
            try {
                val cm = app.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                cm.setPrimaryClip(android.content.ClipData.newPlainText("search", text))
                android.widget.Toast.makeText(app, "Chỉ mục tìm kiếm vừa làm app sập: $text (đã sao chép, hãy dán gửi cho mình)", android.widget.Toast.LENGTH_LONG).show()
            } catch (_: Throwable) {
            }
        }
    }

    /**
     * A crash inside the phone's own recognition code cannot be caught. So before every step the
     * step is written down; if the app died in the middle of one, the next start skips it
     * (a photo that cannot be read) or, when it happens again, switches that kind of search off.
     */
    private fun recover(app: Context) {
        val g = guard ?: return
        val inflight = g.getString("inflight", null)
        if (inflight.isNullOrEmpty()) return
        g.edit().remove("inflight").commit()
        val stage = inflight.substringBefore('|')
        val key = inflight.substringAfter('|', "")
        val old = entries[key]
        when (stage) {
            "init" -> g.edit().putBoolean("noLabel", true).commit()
            "load" -> save(key, SearchEntry(old?.labels ?: "", old?.ocr ?: "", 3))
            "label" -> {
                save(key, SearchEntry(old?.labels ?: "", old?.ocr ?: "", (old?.flags ?: 0) or 1))
                val n = g.getInt("labelCrashes", 0) + 1
                g.edit().putInt("labelCrashes", n).apply { if (n >= 2) putBoolean("noLabel", true) }.commit()
            }
            "ocr" -> {
                save(key, SearchEntry(old?.labels ?: "", old?.ocr ?: "", (old?.flags ?: 0) or 2))
                val n = g.getInt("ocrCrashes", 0) + 1
                g.edit().putInt("ocrCrashes", n).apply { if (n >= 2) putBoolean("noOcr", true) }.commit()
            }
        }
        tell(app, "bước \"$stage\", ảnh $key, labelCrashes=${g.getInt("labelCrashes", 0)}, ocrCrashes=${g.getInt("ocrCrashes", 0)}, noLabel=${g.getBoolean("noLabel", false)}, noOcr=${g.getBoolean("noOcr", false)}")
    }

    private suspend fun run(app: Context) {
        guard = app.getSharedPreferences("gallery_search_guard", Context.MODE_PRIVATE)
        try { load(app) } catch (_: Throwable) {}
        try { recover(app) } catch (_: Throwable) {}
        val noLabel = guard?.getBoolean("noLabel", false) == true
        val noOcr = guard?.getBoolean("noOcr", false) == true
        val labeler = if (noLabel) null else {
            mark("init|")
            ImageLabeling.getClient(ImageLabelerOptions.Builder().setConfidenceThreshold(0.6f).build()).also { mark("") }
        }
        var failures = 0
        while (true) {
            val todo = current.asReversed().filter { (entries[captionKey(it)]?.flags ?: 0) < 3 }
            total.intValue = current.size
            done.intValue = current.size - todo.size
            if (todo.isEmpty()) { delay(30_000); continue }
            var sinceBump = 0
            for (p in todo) {
                // Never compete with the hand: wait until the screen has been quiet for a while
                while (System.currentTimeMillis() - lastTouchMs < 6000) delay(1000)
                val key = captionKey(p)
                val old = entries[key]
                var flags = old?.flags ?: 0
                var labels = old?.labels ?: ""
                var ocr = old?.ocr ?: ""
                mark("load|$key")
                val bmp = withContext(Dispatchers.IO) { try { loadThumbnail(app, p, 640, false) } catch (_: Throwable) { null } }
                if (bmp == null) {
                    save(key, SearchEntry(labels, ocr, 3))
                    mark("")
                    continue
                }
                var failed = false
                if (flags and 1 == 0) {
                    // Videos are not labelled (the crash that was seen came from a video's picture), and the
                    // labeller is only ever given a plain software picture
                    val plain = try {
                        if (bmp.config == Bitmap.Config.ARGB_8888) bmp else bmp.copy(Bitmap.Config.ARGB_8888, false)
                    } catch (_: Throwable) {
                        null
                    }
                    if (labeler == null || p.isVideo || plain == null) {
                        flags = flags or 1
                    } else {
                        mark("label|$key")
                        try {
                            val res = labeler.process(InputImage.fromBitmap(plain, 0)).awaitSearch()
                            labels = res.joinToString("|") { it.text.lowercase() }
                            flags = flags or 1
                            failures = 0
                        } catch (e: CancellationException) {
                            throw e
                        } catch (_: Throwable) {
                            failed = true
                        }
                    }
                }
                if (flags and 2 == 0) {
                    if (noOcr) {
                        flags = flags or 2
                    } else {
                        mark("ocr|$key")
                        ocr = searchNorm(ocrPlainText(bmp))
                        flags = flags or 2
                    }
                }
                save(key, SearchEntry(labels, ocr, flags))
                mark("")
                if (++sinceBump >= 25) { sinceBump = 0; version.intValue++; done.intValue = entries.size }
                if (failed) {
                    // The model is probably still being downloaded by Google Play services: try again later
                    failures++
                    delay(minOf(600_000L, 15_000L * failures))
                    break
                }
                delay(350)
            }
            version.intValue++
        }
    }

    /** The photos matching [query], best first (then newest first). */
    fun search(context: Context, all: List<Photo>, query: String): List<Photo> {
        val q = searchNorm(query).trim()
        if (q.isEmpty()) return emptyList()
        val tokens = q.split(Regex("\\s+")).filter { it.isNotEmpty() }
        // Each unit: the typed word (for your own words and printed text) and English names for what is seen
        class Tok(val raw: String, val labels: List<String>)
        val units = ArrayList<Tok>()
        var i = 0
        while (i < tokens.size) {
            if (i + 1 < tokens.size) {
                val two = tokens[i] + " " + tokens[i + 1]
                val d = VI_LABELS[two]
                if (d != null) { units.add(Tok(two, d + two)); i += 2; continue }
            }
            val t = tokens[i]
            val l = ArrayList<String>()
            l.add(t); if (t.length > 3) l.add(t.trimEnd('s'))
            VI_LABELS[t]?.let { l.addAll(it) }
            units.add(Tok(t, l))
            i++
        }
        val prefs = captionPrefs(context).all
        val scored = ArrayList<Pair<Photo, Int>>()
        for (p in all) {
            val key = captionKey(p)
            val e = entries[key]
            val mine = searchNorm(((prefs[key] as? String) ?: "") + " " + ((prefs["kw_$key"] as? String) ?: "").replace('\u0001', ' '))
            val lab = if (e != null && e.labels.isNotEmpty()) "|" + e.labels + "|" else ""
            var total = 0
            var ok = true
            for (u in units) {
                var s = 0
                if (mine.length > 1 && mine.contains(u.raw)) s = 100
                else if (lab.isNotEmpty() && u.labels.any { lab.contains("|$it|") }) s = 60
                else if (e != null && e.ocr.isNotEmpty() && u.raw.length >= 2 && e.ocr.contains(u.raw)) s = 40
                if (s == 0) { ok = false; break }
                total += s
            }
            if (ok) scored.add(p to total)
        }
        scored.sortWith(compareByDescending<Pair<Photo, Int>> { it.second }.thenByDescending { it.first.dateMillis })
        return scored.map { it.first }
    }
}
