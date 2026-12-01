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
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext

/** Bumped by the activity on every resume so the library re-checks permission and re-scans. */
object PhotoLibraryState {
    var refreshTick by mutableIntStateOf(0)
}

private class Photo(val id: Long, val uri: Uri, val orientation: Int)

private const val THUMB_SIZE = 288

// Decode at most 4 thumbnails at once. Without this limit, every visible/scrolled-past cell
// starts its own decode at the same time and the CPU and storage are overwhelmed.
private val decodeGate = Semaphore(4)

private val thumbCache = object : LruCache<Long, ImageBitmap>(
    (Runtime.getRuntime().maxMemory() / 1024 / 8).toInt()
) {
    override fun sizeOf(key: Long, value: ImageBitmap): Int = value.width * value.height * 4 / 1024
}

private fun readPermissions(): Array<String> = when {
    Build.VERSION.SDK_INT >= 34 -> arrayOf(
        Manifest.permission.READ_MEDIA_IMAGES,
        Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED
    )

    Build.VERSION.SDK_INT >= 33 -> arrayOf(Manifest.permission.READ_MEDIA_IMAGES)
    else -> arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
}

private fun hasPhotoAccess(context: Context): Boolean {
    fun granted(p: String) =
        context.checkSelfPermission(p) == PackageManager.PERMISSION_GRANTED
    return when {
        Build.VERSION.SDK_INT >= 34 ->
            granted(Manifest.permission.READ_MEDIA_IMAGES) ||
                granted(Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED)

        Build.VERSION.SDK_INT >= 33 -> granted(Manifest.permission.READ_MEDIA_IMAGES)
        else -> granted(Manifest.permission.READ_EXTERNAL_STORAGE)
    }
}

/** All photos, oldest first, newest last. */
private fun queryPhotos(context: Context): List<Photo> {
    val collection = MediaStore.Images.Media.EXTERNAL_CONTENT_URI
    val projection = arrayOf(
        MediaStore.Images.Media._ID,
        MediaStore.Images.Media.ORIENTATION
    )
    val sort = "${MediaStore.Images.Media.DATE_ADDED} ASC, ${MediaStore.Images.Media._ID} ASC"
    val result = ArrayList<Photo>()
    try {
        context.contentResolver.query(collection, projection, null, null, sort)?.use { c ->
            val idCol = c.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
            val orientationCol = c.getColumnIndex(MediaStore.Images.Media.ORIENTATION)
            while (c.moveToNext()) {
                val id = c.getLong(idCol)
                result.add(
                    Photo(
                        id,
                        ContentUris.withAppendedId(collection, id),
                        if (orientationCol >= 0) c.getInt(orientationCol) else 0
                    )
                )
            }
        }
    } catch (_: Exception) {
    }
    return result
}

private fun loadThumbnail(context: Context, photo: Photo): Bitmap? = try {
    if (Build.VERSION.SDK_INT >= 29) {
        context.contentResolver.loadThumbnail(photo.uri, Size(THUMB_SIZE, THUMB_SIZE), null)
    } else {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(photo.uri)?.use {
            BitmapFactory.decodeStream(it, null, bounds)
        }
        var sample = 1
        while (bounds.outWidth / (sample * 2) >= THUMB_SIZE &&
            bounds.outHeight / (sample * 2) >= THUMB_SIZE
        ) sample *= 2
        val options = BitmapFactory.Options().apply { inSampleSize = sample }
        val bitmap = context.contentResolver.openInputStream(photo.uri)?.use {
            BitmapFactory.decodeStream(it, null, options)
        }
        if (bitmap != null && photo.orientation != 0) {
            val matrix = Matrix().apply { postRotate(photo.orientation.toFloat()) }
            Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        } else bitmap
    }
} catch (_: Exception) {
    null
}

@Composable
actual fun PhotoGrid(modifier: Modifier, contentPadding: PaddingValues) {
    val context = LocalContext.current
    val textColor = if (isSystemInDarkTheme()) Color.White else Color.Black

    var granted by remember { mutableStateOf(hasPhotoAccess(context)) }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { granted = hasPhotoAccess(context) }

    // Ask once when the library is first shown
    LaunchedEffect(Unit) {
        if (!hasPhotoAccess(context)) permissionLauncher.launch(readPermissions())
    }

    var photos by remember { mutableStateOf<List<Photo>>(emptyList()) }
    var loaded by remember { mutableStateOf(false) }
    val refreshTick = PhotoLibraryState.refreshTick
    LaunchedEffect(granted, refreshTick) {
        granted = hasPhotoAccess(context)
        photos = if (granted) withContext(Dispatchers.IO) { queryPhotos(context) } else emptyList()
        loaded = true
    }

    if (!granted) {
        Box(modifier.padding(contentPadding), contentAlignment = Alignment.Center) {
            Column(
                Modifier.padding(horizontal = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                BasicText(
                    "Cần quyền truy cập ảnh để hiển thị và quản lý thư viện.",
                    style = TextStyle(textColor, 16.sp, textAlign = TextAlign.Center)
                )
                BasicText(
                    "Cấp quyền",
                    Modifier.clickable { permissionLauncher.launch(readPermissions()) },
                    style = TextStyle(Color(0xFF0088FF), 17.sp)
                )
                BasicText(
                    "Mở cài đặt ứng dụng",
                    Modifier.clickable {
                        context.startActivity(
                            Intent(
                                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                Uri.fromParts("package", context.packageName, null)
                            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        )
                    },
                    style = TextStyle(Color(0xFF0088FF), 15.sp)
                )
            }
        }
        return
    }

    if (loaded && photos.isEmpty()) {
        Box(modifier.padding(contentPadding), contentAlignment = Alignment.Center) {
            BasicText("Chưa có ảnh nào.", style = TextStyle(textColor, 16.sp))
        }
        return
    }

    val gridState = rememberLazyGridState()
    var didInitialScroll by rememberSaveable { mutableStateOf(false) }
    // Open at the newest photo (last item = bottom of the list)
    LaunchedEffect(photos.size) {
        if (!didInitialScroll && photos.isNotEmpty()) {
            gridState.scrollToItem(photos.lastIndex)
            didInitialScroll = true
        }
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(4),
        modifier = modifier,
        state = gridState,
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        items(photos, key = { it.id }, contentType = { "photo" }) { photo ->
            PhotoCell(photo)
        }
    }
}

@Composable
private fun PhotoCell(photo: Photo) {
    val context = LocalContext.current
    val bitmap by produceState<ImageBitmap?>(thumbCache.get(photo.id), photo.id) {
        if (value == null) {
            value = withContext(Dispatchers.IO) {
                decodeGate.withPermit {
                    // The cell may have scrolled away while waiting in line: skip the work
                    ensureActive()
                    loadThumbnail(context, photo)?.asImageBitmap()
                        ?.also { thumbCache.put(photo.id, it) }
                }
            }
        }
    }
    Box(
        Modifier
            .aspectRatio(1f)
            .background(Color.Gray.copy(alpha = 0.2f))
    ) {
        bitmap?.let {
            Image(
                it,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }
    }
}
