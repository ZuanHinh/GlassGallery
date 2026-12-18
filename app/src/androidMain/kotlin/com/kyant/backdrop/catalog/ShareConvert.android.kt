package com.kyant.backdrop.catalog

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.media.ExifInterface
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMetadataRetriever
import android.media.MediaMuxer
import android.net.Uri
import android.os.Build
import androidx.core.content.FileProvider
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.transformer.Composition
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.Transformer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import java.nio.ByteBuffer
import java.util.UUID
import kotlin.coroutines.resume

/**
 * Makes the copies that go out when sharing, following the Share Options: the place can be taken
 * out of the photo / video, and "Most Compatible" turns photos into JPEG and videos into H.264.
 * Files that need nothing are shared as they are. The copies live in the cache for a day.
 */
internal object ShareConvert {
    private fun dir(ctx: Context) = File(ctx.cacheDir, "shares").also { it.mkdirs() }

    private fun fileUri(ctx: Context, f: File): Uri =
        FileProvider.getUriForFile(ctx, ctx.packageName + ".shares", f)

    /** Removes copies older than a day. */
    fun cleanOld(ctx: Context) {
        val limit = System.currentTimeMillis() - 24L * 3600L * 1000L
        dir(ctx).listFiles()?.forEach { if (it.lastModified() < limit) it.delete() }
    }

    /** True when the options may change what is sent. */
    fun mayChange(): Boolean = stripLocation() || ShareOptions.format == 1

    // "All photos data" on = the metadata is left as it is, so the place stays
    private fun stripLocation() = !ShareOptions.includeLocation && !ShareOptions.allData

    /** The things to send, in the order of [photos]; null when the place could not be removed (nothing is sent then). */
    suspend fun prepare(ctx: Context, photos: List<Photo>): ArrayList<Uri>? = withContext(Dispatchers.IO) {
        cleanOld(ctx)
        val out = ArrayList<Uri>()
        for (p in photos) {
            val u = if (p.isVideo) video(ctx, p) else image(ctx, p)
            if (u == null) return@withContext null
            out.add(u)
        }
        out
    }

    private val GPS_TAGS = listOf(
        ExifInterface.TAG_GPS_LATITUDE, ExifInterface.TAG_GPS_LATITUDE_REF,
        ExifInterface.TAG_GPS_LONGITUDE, ExifInterface.TAG_GPS_LONGITUDE_REF,
        ExifInterface.TAG_GPS_ALTITUDE, ExifInterface.TAG_GPS_ALTITUDE_REF,
        ExifInterface.TAG_GPS_TIMESTAMP, ExifInterface.TAG_GPS_DATESTAMP,
        ExifInterface.TAG_GPS_PROCESSING_METHOD, ExifInterface.TAG_GPS_AREA_INFORMATION,
        ExifInterface.TAG_GPS_SPEED, ExifInterface.TAG_GPS_SPEED_REF,
        ExifInterface.TAG_GPS_TRACK, ExifInterface.TAG_GPS_TRACK_REF,
        ExifInterface.TAG_GPS_IMG_DIRECTION, ExifInterface.TAG_GPS_IMG_DIRECTION_REF,
        ExifInterface.TAG_GPS_MAP_DATUM, ExifInterface.TAG_GPS_DOP,
        ExifInterface.TAG_GPS_STATUS, ExifInterface.TAG_GPS_MEASURE_MODE, ExifInterface.TAG_GPS_SATELLITES
    )

    // Kept when a photo is turned into a JPEG (the picture is already upright, so no orientation)
    private val KEEP_TAGS = listOf(
        ExifInterface.TAG_DATETIME, ExifInterface.TAG_DATETIME_ORIGINAL, ExifInterface.TAG_DATETIME_DIGITIZED,
        ExifInterface.TAG_MAKE, ExifInterface.TAG_MODEL, ExifInterface.TAG_LENS_MODEL, ExifInterface.TAG_LENS_MAKE,
        ExifInterface.TAG_EXPOSURE_TIME, ExifInterface.TAG_F_NUMBER, ExifInterface.TAG_PHOTOGRAPHIC_SENSITIVITY,
        ExifInterface.TAG_FOCAL_LENGTH, ExifInterface.TAG_FOCAL_LENGTH_IN_35MM_FILM, ExifInterface.TAG_EXPOSURE_BIAS_VALUE,
        ExifInterface.TAG_WHITE_BALANCE, ExifInterface.TAG_FLASH, ExifInterface.TAG_USER_COMMENT
    )

    private fun image(ctx: Context, p: Photo): Uri? {
        val cr = ctx.contentResolver
        val mime = (cr.getType(p.uri) ?: "image/jpeg").lowercase()
        val compat = ShareOptions.format == 1
        val strip = stripLocation()
        val isJpeg = mime == "image/jpeg" || mime == "image/jpg"
        val isPng = mime == "image/png"
        val toJpeg = compat && !isJpeg && !isPng && mime != "image/gif"
        // The place of a format that cannot be edited in place is removed by turning it into a JPEG
        val needJpeg = toJpeg || (strip && !isJpeg && !isPng && mime != "image/gif")
        if (!needJpeg && !(strip && isJpeg)) return p.uri

        val f = File(dir(ctx), UUID.randomUUID().toString() + ".jpg")
        try {
            if (!needJpeg) {
                // A JPEG: copy it and clear the place tags
                cr.openInputStream(p.uri)!!.use { i -> f.outputStream().use { o -> i.copyTo(o) } }
                val ex = ExifInterface(f.absolutePath)
                for (t in GPS_TAGS) ex.setAttribute(t, null)
                ex.saveAttributes()
                return fileUri(ctx, f)
            }
            val bmp = decode(ctx, p) ?: run { f.delete(); return if (strip) null else p.uri }
            f.outputStream().use { bmp.compress(Bitmap.CompressFormat.JPEG, 95, it) }
            bmp.recycle()
            try {
                val src = cr.openInputStream(p.uri)?.use { ExifInterface(it) }
                if (src != null) {
                    val dst = ExifInterface(f.absolutePath)
                    for (t in KEEP_TAGS) src.getAttribute(t)?.let { dst.setAttribute(t, it) }
                    if (!strip) for (t in GPS_TAGS) src.getAttribute(t)?.let { dst.setAttribute(t, it) }
                    dst.saveAttributes()
                }
            } catch (_: Throwable) { }
            return fileUri(ctx, f)
        } catch (_: Throwable) {
            f.delete()
            // Could not make the copy: sharing the original is only fine when no place has to go
            return if (strip) null else p.uri
        }
    }

    private fun decode(ctx: Context, p: Photo): Bitmap? {
        val cr = ctx.contentResolver
        return try {
            if (Build.VERSION.SDK_INT >= 28) {
                // Applies the photo's rotation by itself
                ImageDecoder.decodeBitmap(ImageDecoder.createSource(cr, p.uri)) { dec, _, _ ->
                    dec.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                }
            } else {
                val b = cr.openInputStream(p.uri)?.use { BitmapFactory.decodeStream(it) } ?: return null
                if (p.orientation != 0) {
                    val m = Matrix().apply { postRotate(p.orientation.toFloat()) }
                    Bitmap.createBitmap(b, 0, 0, b.width, b.height, m, true)
                } else b
            }
        } catch (_: Throwable) { null }
    }

    private suspend fun video(ctx: Context, p: Photo): Uri? {
        val compat = ShareOptions.format == 1
        val strip = stripLocation()
        var cur: Uri = p.uri
        var curFile: File? = null
        if (compat && videoMime(ctx, p.uri) != MediaFormat.MIMETYPE_VIDEO_AVC) {
            val f = transcode(ctx, p.uri)
            if (f != null) { curFile = f; cur = fileUri(ctx, f) }
        }
        if (strip) {
            val f = remux(ctx, curFile, p.uri) ?: return null
            return fileUri(ctx, f)
        }
        return cur
    }

    private fun videoMime(ctx: Context, uri: Uri): String? {
        val ex = MediaExtractor()
        return try {
            ex.setDataSource(ctx, uri, null)
            (0 until ex.trackCount).map { ex.getTrackFormat(it).getString(MediaFormat.KEY_MIME) }
                .firstOrNull { it?.startsWith("video/") == true }
        } catch (_: Throwable) { null } finally { ex.release() }
    }

    /** Videos that are not H.264 are converted to it. null = it did not work (the original is sent). */
    private suspend fun transcode(ctx: Context, uri: Uri): File? = withContext(Dispatchers.Main) {
        val out = File(dir(ctx), UUID.randomUUID().toString() + ".mp4")
        suspendCancellableCoroutine<File?> { cont ->
            try {
                val t = Transformer.Builder(ctx)
                    .setVideoMimeType(MimeTypes.VIDEO_H264)
                    .addListener(object : Transformer.Listener {
                        override fun onCompleted(composition: Composition, exportResult: ExportResult) {
                            if (cont.isActive) cont.resume(out)
                        }
                        override fun onError(composition: Composition, exportResult: ExportResult, exportException: ExportException) {
                            if (cont.isActive) cont.resume(null)
                        }
                    })
                    .build()
                cont.invokeOnCancellation { try { t.cancel() } catch (_: Throwable) { } }
                t.start(MediaItem.fromUri(uri), out.absolutePath)
            } catch (_: Throwable) {
                if (cont.isActive) cont.resume(null)
            }
        }
    }

    /** Copies the video's tracks into a new file that has no place in it (nothing is re-encoded). */
    private fun remux(ctx: Context, file: File?, uri: Uri): File? {
        val ex = MediaExtractor()
        val out = File(dir(ctx), UUID.randomUUID().toString() + ".mp4")
        var mux: MediaMuxer? = null
        var started = false
        return try {
            if (file != null) ex.setDataSource(file.absolutePath) else ex.setDataSource(ctx, uri, null)
            var rotation = 0
            try {
                val r = MediaMetadataRetriever()
                if (file != null) r.setDataSource(file.absolutePath) else r.setDataSource(ctx, uri)
                rotation = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION)?.toIntOrNull() ?: 0
                r.release()
            } catch (_: Throwable) { }
            mux = MediaMuxer(out.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            mux.setOrientationHint(rotation)
            val map = IntArray(ex.trackCount) { -1 }
            for (i in 0 until ex.trackCount) {
                val fmt = ex.getTrackFormat(i)
                val m = fmt.getString(MediaFormat.KEY_MIME) ?: continue
                if (m.startsWith("video/") || m.startsWith("audio/")) {
                    ex.selectTrack(i)
                    map[i] = mux.addTrack(fmt)
                }
            }
            mux.start(); started = true
            val buf = ByteBuffer.allocate(8 * 1024 * 1024)
            val info = MediaCodec.BufferInfo()
            while (true) {
                val size = ex.readSampleData(buf, 0)
                if (size < 0) break
                val ti = ex.sampleTrackIndex
                if (ti in map.indices && map[ti] >= 0) {
                    info.offset = 0
                    info.size = size
                    info.presentationTimeUs = ex.sampleTime
                    info.flags = ex.sampleFlags
                    mux.writeSampleData(map[ti], buf, info)
                }
                ex.advance()
            }
            mux.stop()
            out
        } catch (_: Throwable) {
            try { if (started) mux?.stop() } catch (_: Throwable) { }
            out.delete()
            null
        } finally {
            try { mux?.release() } catch (_: Throwable) { }
            ex.release()
        }
    }
}
