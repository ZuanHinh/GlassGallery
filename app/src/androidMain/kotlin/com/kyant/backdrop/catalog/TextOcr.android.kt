package com.kyant.backdrop.catalog

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.graphics.Rect
import android.media.MediaMetadataRetriever
import android.os.Build
import android.util.Size
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.Text
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.TextRecognizer
import com.google.mlkit.vision.text.chinese.ChineseTextRecognizerOptions
import com.google.mlkit.vision.text.devanagari.DevanagariTextRecognizerOptions
import com.google.mlkit.vision.text.japanese.JapaneseTextRecognizerOptions
import com.google.mlkit.vision.text.korean.KoreanTextRecognizerOptions
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

private const val OCR_MAX_EDGE = 2560

private val latinRec: TextRecognizer by lazy { TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS) }
private val chineseRec: TextRecognizer by lazy { TextRecognition.getClient(ChineseTextRecognizerOptions.Builder().build()) }
private val japaneseRec: TextRecognizer by lazy { TextRecognition.getClient(JapaneseTextRecognizerOptions.Builder().build()) }
private val koreanRec: TextRecognizer by lazy { TextRecognition.getClient(KoreanTextRecognizerOptions.Builder().build()) }
private val devanagariRec: TextRecognizer by lazy { TextRecognition.getClient(DevanagariTextRecognizerOptions.Builder().build()) }

private class OLine(val text: String, val rect: Rect, val words: List<Pair<String, Rect>>)

private suspend fun TextRecognizer.read(bmp: Bitmap): List<OLine> = try {
    val text: Text = suspendCancellableCoroutine { c ->
        process(InputImage.fromBitmap(bmp, 0))
            .addOnSuccessListener { c.resumeWith(Result.success(it)) }
            .addOnFailureListener { c.resumeWith(Result.failure(it)) }
    }
    text.textBlocks.flatMap { it.lines }.mapNotNull { ln ->
        val r = ln.boundingBox ?: return@mapNotNull null
        val ws = ln.elements.mapNotNull { e -> e.boundingBox?.let { e.text to it } }
        OLine(ln.text, r, if (ws.isEmpty()) listOf(ln.text to r) else ws)
    }
} catch (e: Throwable) {
    emptyList()
}

private fun hasHangul(s: String) = s.any { it.code in 0xAC00..0xD7AF || it.code in 0x1100..0x11FF || it.code in 0x3130..0x318F }
private fun hasKana(s: String) = s.any { it.code in 0x3040..0x30FF }
private fun hasDevanagari(s: String) = s.any { it.code in 0x0900..0x097F }
private fun hasHan(s: String) = s.any { it.code in 0x3400..0x9FFF }

private fun area(r: Rect) = max(r.width(), 0).toLong() * max(r.height(), 0)

private fun overlaps(a: Rect, b: Rect): Boolean {
    val i = Rect()
    if (!i.setIntersect(a, b)) return false
    val m = min(area(a), area(b))
    return m > 0 && area(i) > 0.4 * m
}

private fun scaleDown(src: Bitmap): Bitmap {
    val m = max(src.width, src.height)
    if (m <= OCR_MAX_EDGE) return src
    val k = OCR_MAX_EDGE.toFloat() / m
    return Bitmap.createScaledBitmap(src, (src.width * k).roundToInt().coerceAtLeast(1), (src.height * k).roundToInt().coerceAtLeast(1), true)
}

private fun decodeForOcr(context: Context, photo: Photo, posMs: Long): Bitmap? {
    if (photo.isVideo) {
        val r = MediaMetadataRetriever()
        return try {
            r.setDataSource(context, photo.uri)
            r.getFrameAtTime(posMs.coerceAtLeast(0) * 1000, MediaMetadataRetriever.OPTION_CLOSEST)?.let { scaleDown(it) }
        } catch (e: Throwable) {
            null
        } finally {
            try { r.release() } catch (_: Throwable) { }
        }
    }
    if (Build.VERSION.SDK_INT >= 28) {
        try {
            return ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, photo.uri)) { dec, info, _ ->
                dec.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                val m = max(info.size.width, info.size.height)
                if (m > OCR_MAX_EDGE) {
                    val k = OCR_MAX_EDGE.toFloat() / m
                    dec.setTargetSize((info.size.width * k).roundToInt().coerceAtLeast(1), (info.size.height * k).roundToInt().coerceAtLeast(1))
                }
            }
        } catch (_: Throwable) {
        }
        if (Build.VERSION.SDK_INT >= 29) {
            try {
                return context.contentResolver.loadThumbnail(photo.uri, Size(OCR_MAX_EDGE, OCR_MAX_EDGE), null)
            } catch (_: Throwable) {
            }
        }
        return null
    }
    return try {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(photo.uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        var sample = 1
        while (max(bounds.outWidth, bounds.outHeight) / (sample * 2) >= OCR_MAX_EDGE) sample *= 2
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        val bmp = context.contentResolver.openInputStream(photo.uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
        if (bmp != null && photo.orientation != 0)
            Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, Matrix().apply { postRotate(photo.orientation.toFloat()) }, true)
        else bmp
    } catch (e: Throwable) {
        null
    }
}

/** Reads the text of a photo (or of the video frame at [posMs]) in Latin, Chinese, Japanese, Korean and Devanagari scripts. */
internal suspend fun runOcr(context: Context, photo: Photo, posMs: Long): List<OcrWord>? = withContext(Dispatchers.Default) {
    val bmp = decodeForOcr(context, photo, posMs) ?: return@withContext null
    val bw = bmp.width.toFloat()
    val bh = bmp.height.toFloat()
    val latin = latinRec.read(bmp)
    val chinese = chineseRec.read(bmp)
    val japanese = japaneseRec.read(bmp)
    val korean = koreanRec.read(bmp)
    val devanagari = devanagariRec.read(bmp)
    // A line is taken from the recogniser of its own script; Latin fills what no other one claimed
    val acc = ArrayList<OLine>()
    fun take(lines: List<OLine>, ok: (String) -> Boolean) {
        for (l in lines) if (ok(l.text) && acc.none { overlaps(it.rect, l.rect) }) acc.add(l)
    }
    take(korean, ::hasHangul)
    take(japanese, ::hasKana)
    take(devanagari, ::hasDevanagari)
    take(chinese, ::hasHan)
    take(latin) { true }
    val sorted = acc.sortedWith(compareBy({ it.rect.centerY() / max(it.rect.height(), 1) }, { it.rect.left }))
    val out = ArrayList<OcrWord>()
    for ((li, l) in sorted.withIndex()) for ((txt, r) in l.words) {
        if (txt.isBlank()) continue
        out.add(OcrWord(txt, (r.left / bw).coerceIn(0f, 1f), (r.top / bh).coerceIn(0f, 1f), (r.right / bw).coerceIn(0f, 1f), (r.bottom / bh).coerceIn(0f, 1f), li))
    }
    out
}

/** All the text of a picture in one line (Latin script only: cheap enough to run on every photo). */
internal suspend fun ocrPlainText(bmp: Bitmap): String = try {
    latinRec.read(bmp).joinToString(" ") { it.text }
} catch (e: Throwable) {
    ""
}
