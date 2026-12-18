package com.kyant.backdrop.catalog

import android.content.ClipData
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Hooks the share sheet up to the apps on this phone. Called once when the app starts. */
fun installShareApps(context: Context) {
    val app = context.applicationContext
    ShareSheetState.onShow = { isVideo -> ShareApps.load(app, isVideo) }
    ShareSheetState.onApp = { a, picks -> ShareApps.send(app, a, picks) }
    ShareSheetState.onAction = { id, picks -> ShareApps.action(app, id, picks) }
}

/**
 * The row of apps under the pictures in the share sheet: every app that takes a shared picture,
 * Google's Quick Share first, then the ones used most.
 */
internal object ShareApps {
    private const val QUICK_SHARE = "com.google.android.gms.nearby.sharing.ShareSheetActivity"
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var job: kotlinx.coroutines.Job? = null

    private fun usage(context: Context) = context.getSharedPreferences("gallery_share_usage", Context.MODE_PRIVATE)

    fun load(context: Context, isVideo: Boolean) {
        job?.cancel()
        ShareSheetState.apps = emptyList()
        job = scope.launch {
            val list = try { query(context, isVideo) } catch (_: Throwable) { emptyList() }
            if (ShareSheetState.open) ShareSheetState.apps = list
        }
    }

    private fun query(context: Context, isVideo: Boolean): List<ShareApp> {
        val pm = context.packageManager
        val probe = Intent(Intent.ACTION_SEND).setType(if (isVideo) "video/*" else "image/*")
        val found = pm.queryIntentActivities(probe, PackageManager.MATCH_DEFAULT_ONLY)
        val counts = usage(context)
        val seen = HashSet<String>()
        val out = ArrayList<Triple<ShareApp, Int, Boolean>>()
        for (ri in found) {
            val ai = ri.activityInfo ?: continue
            if (ai.packageName == context.packageName || !ai.exported) continue
            val id = ai.packageName + "/" + ai.name
            if (!seen.add(id)) continue
            val quick = ai.name == QUICK_SHARE
            val label = if (quick) "Quick Share" else ri.loadLabel(pm).toString()
            val icon = try { iconBitmap(ri.loadIcon(pm)) } catch (_: Throwable) { null }
            out.add(Triple(ShareApp(id, label, icon?.asImageBitmap()), counts.getInt(id, 0), quick))
        }
        // Most used first; Quick Share wins a tie, so it leads until another app is used more
        out.sortWith(compareByDescending<Triple<ShareApp, Int, Boolean>> { it.second }.thenByDescending { it.third }.thenBy { it.first.label.lowercase() })
        return out.map { it.first }
    }

    /** The icon as a full square (the phone's own shape mask is left off; the sheet rounds it). */
    private fun iconBitmap(d: Drawable): Bitmap {
        val s = 192
        val bmp = Bitmap.createBitmap(s, s, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        if (Build.VERSION.SDK_INT >= 26 && d is AdaptiveIconDrawable) {
            // Layers are 108 wide; the visible window is the middle 72
            val pad = (s * 18f / 72f).toInt()
            d.background?.let { it.setBounds(-pad, -pad, s + pad, s + pad); it.draw(c) }
            d.foreground?.let { it.setBounds(-pad, -pad, s + pad, s + pad); it.draw(c) }
        } else {
            d.setBounds(0, 0, s, s)
            d.draw(c)
        }
        return bmp
    }

    /** The round actions: copy to the clipboard, open the wallpaper setter. */
    fun action(context: Context, id: Int, picks: Set<Int>) {
        val photos = picks.sorted().mapNotNull { ShareSheetState.target(it) as? Photo }
        if (photos.isEmpty()) return
        try {
            when (id) {
                ShareSheetState.ACTION_COPY -> {
                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                    val clip = ClipData.newUri(context.contentResolver, "media", photos[0].uri)
                    for (i in 1 until photos.size) clip.addItem(ClipData.Item(photos[i].uri))
                    cm.setPrimaryClip(clip)
                    android.widget.Toast.makeText(context, AppStrings.pick("Đã sao chép", "Copied"), android.widget.Toast.LENGTH_SHORT).show()
                }
                ShareSheetState.ACTION_WALLPAPER -> {
                    val p = photos[0]
                    if (p.isVideo) return
                    val intent = Intent(Intent.ACTION_ATTACH_DATA)
                        .setDataAndType(p.uri, "image/*")
                        .putExtra("mimeType", "image/*")
                        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    context.startActivity(
                        Intent.createChooser(intent, AppStrings.pick("Dùng làm hình nền", "Use as Wallpaper"))
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    )
                }
            }
        } catch (_: Throwable) {
            android.widget.Toast.makeText(context, AppStrings.pick("Không thực hiện được", "Could not do that"), android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    fun send(context: Context, app: ShareApp, picks: Set<Int>) {
        val photos = picks.sorted().mapNotNull { ShareSheetState.target(it) as? Photo }
        if (photos.isEmpty()) return
        if (!ShareConvert.mayChange()) {
            startShare(context, app, photos, photos.map { it.uri })
            return
        }
        // The Share Options may change what is sent (place removed, JPEG / H.264): make the copies first
        android.widget.Toast.makeText(context, AppStrings.pick("Đang chuẩn bị tệp…", "Preparing files…"), android.widget.Toast.LENGTH_SHORT).show()
        scope.launch {
            val uris = try { ShareConvert.prepare(context, photos) } catch (_: Throwable) { null }
            kotlinx.coroutines.withContext(Dispatchers.Main) {
                if (uris == null) {
                    android.widget.Toast.makeText(
                        context,
                        AppStrings.pick("Không xoá được vị trí nên chưa chia sẻ", "Could not remove the location, so nothing was shared"),
                        android.widget.Toast.LENGTH_LONG
                    ).show()
                } else {
                    startShare(context, app, photos, uris)
                }
            }
        }
    }

    private fun startShare(context: Context, app: ShareApp, photos: List<Photo>, list: List<android.net.Uri>) {
        try {
            val comp = ComponentName.unflattenFromString(app.id) ?: return
            val uris = ArrayList(list)
            val mime = when {
                photos.all { it.isVideo } -> "video/*"
                photos.none { it.isVideo } -> "image/*"
                else -> "*/*"
            }
            val intent = if (uris.size == 1) {
                Intent(Intent.ACTION_SEND).putExtra(Intent.EXTRA_STREAM, uris[0])
            } else {
                Intent(Intent.ACTION_SEND_MULTIPLE).putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris)
            }
            intent.type = mime
            intent.component = comp
            val clip = ClipData.newRawUri("", uris[0])
            for (i in 1 until uris.size) clip.addItem(ClipData.Item(uris[i]))
            intent.clipData = clip
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            val p = usage(context)
            p.edit().putInt(app.id, p.getInt(app.id, 0) + 1).apply()
        } catch (_: Throwable) {
            android.widget.Toast.makeText(context, AppStrings.pick("Không chia sẻ được qua ứng dụng này", "Could not share with this app"), android.widget.Toast.LENGTH_SHORT).show()
        }
    }
}
