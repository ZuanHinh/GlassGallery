package com.kyant.backdrop.catalog

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext

private const val SEP = '\u0001'
private const val EXTRA = "kwx_extra"
private const val FAV = "kwx_fav"

private class AndroidKeywordApi(private val context: Context) : KeywordApi {
    override var version by mutableIntStateOf(0)
        private set

    private val prefs get() = captionPrefs(context)

    private fun split(s: String?): List<String> = s?.split(SEP)?.filter { it.isNotEmpty() } ?: emptyList()

    private fun photoEntries(): Map<String, List<String>> {
        val out = LinkedHashMap<String, List<String>>()
        for ((k, v) in prefs.all) {
            if (k.startsWith("kw_") && v is String) out[k] = split(v)
        }
        return out
    }

    override fun all(): List<String> {
        val words = LinkedHashSet<String>()
        photoEntries().values.forEach { words.addAll(it) }
        words.addAll(split(prefs.getString(EXTRA, "")))
        return words.sortedWith(String.CASE_INSENSITIVE_ORDER)
    }

    override fun favourites(): List<String> = split(prefs.getString(FAV, ""))

    override fun setFavourites(list: List<String>) {
        prefs.edit().putString(FAV, list.distinct().joinToString(SEP.toString())).apply()
        version++
    }

    override fun add(words: List<String>) {
        val known = all().map { it.lowercase() }.toMutableSet()
        val extra = split(prefs.getString(EXTRA, "")).toMutableList()
        for (w in words.map { it.trim() }.filter { it.isNotEmpty() }) {
            if (known.add(w.lowercase())) extra.add(w)
        }
        prefs.edit().putString(EXTRA, extra.joinToString(SEP.toString())).apply()
        version++
    }

    override fun rename(old: String, new: String) {
        val n = new.trim()
        if (n.isEmpty() || n == old) return
        fun swap(list: List<String>) = list.map { if (it == old) n else it }.distinct()
        val e = prefs.edit()
        for ((k, list) in photoEntries()) {
            if (old in list) e.putString(k, swap(list).joinToString(SEP.toString()))
        }
        e.putString(EXTRA, swap(split(prefs.getString(EXTRA, ""))).joinToString(SEP.toString()))
        e.putString(FAV, swap(split(prefs.getString(FAV, ""))).joinToString(SEP.toString()))
        e.apply()
        version++
    }

    override fun delete(words: List<String>) {
        if (words.isEmpty()) return
        val gone = words.toSet()
        val e = prefs.edit()
        for ((k, list) in photoEntries()) {
            if (list.any { it in gone }) {
                val left = list.filter { it !in gone }
                if (left.isEmpty()) e.remove(k) else e.putString(k, left.joinToString(SEP.toString()))
            }
        }
        e.putString(EXTRA, split(prefs.getString(EXTRA, "")).filter { it !in gone }.joinToString(SEP.toString()))
        e.putString(FAV, split(prefs.getString(FAV, "")).filter { it !in gone }.joinToString(SEP.toString()))
        e.apply()
        version++
    }
}

@Composable
actual fun rememberKeywordApi(): KeywordApi {
    val ctx = LocalContext.current.applicationContext
    return remember { AndroidKeywordApi(ctx) }
}

private fun Context.findActivity(): Activity? {
    var c: Context? = this
    while (c is ContextWrapper) {
        if (c is Activity) return c
        c = c.baseContext
    }
    return null
}

@Composable
actual fun HdrEffect(enabled: Boolean) {
    val ctx = LocalContext.current
    DisposableEffect(enabled) {
        val window = ctx.findActivity()?.window
        if (enabled && Build.VERSION.SDK_INT >= 26) {
            try { window?.colorMode = ActivityInfo.COLOR_MODE_HDR } catch (_: Throwable) {}
            // Android 15+: ask for the most HDR headroom the screen can give (the picture's own gain map limits it)
            if (Build.VERSION.SDK_INT >= 35) {
                try { window?.setDesiredHdrHeadroom(10f) } catch (_: Throwable) {}
            }
        }
        onDispose {
            if (Build.VERSION.SDK_INT >= 26) {
                try { window?.colorMode = ActivityInfo.COLOR_MODE_DEFAULT } catch (_: Throwable) {}
                if (Build.VERSION.SDK_INT >= 35) { try { window?.setDesiredHdrHeadroom(0f) } catch (_: Throwable) {} }
            }
        }
    }
}
