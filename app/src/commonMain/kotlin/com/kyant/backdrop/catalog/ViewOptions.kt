package com.kyant.backdrop.catalog

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** How photos and videos are looked at. Kept between launches (the phone side fills [persist]). */
object ViewOptions {
    const val K_AUTO = "view_opt_auto_motion"
    const val K_LOOP = "view_opt_loop_video"
    const val K_HDR = "view_opt_full_hdr"

    /** A Live / Motion Photo that stays still on screen for 2 seconds plays once by itself. */
    var autoMotion by mutableStateOf(true)
    /** A video that reaches its end starts again. */
    var loopVideo by mutableStateOf(true)
    /** The screen switches to its HDR mode while a photo or video is open. */
    var fullHdr by mutableStateOf(true)

    var persist: (String, Int) -> Unit = { _, _ -> }

    fun load(auto: Int, loop: Int, hdr: Int) {
        autoMotion = auto != 0
        loopVideo = loop != 0
        fullHdr = hdr != 0
    }

    fun chooseAuto(v: Boolean) { autoMotion = v; persist(K_AUTO, if (v) 1 else 0) }
    fun chooseLoop(v: Boolean) { loopVideo = v; persist(K_LOOP, if (v) 1 else 0) }
    fun chooseHdr(v: Boolean) { fullHdr = v; persist(K_HDR, if (v) 1 else 0) }
}

/** The keywords the user has put on photos, and the ones kept as favourites. */
interface KeywordApi {
    /** Goes up every time something changes, so a page showing the words can reload. */
    val version: Int
    /** Every keyword: on any photo, or added on its own. Sorted. */
    fun all(): List<String>
    fun favourites(): List<String>
    fun setFavourites(list: List<String>)
    /** New words of the library that belong to no photo (words already there are skipped). */
    fun add(words: List<String>)
    /** Changes the word everywhere it is used. */
    fun rename(old: String, new: String)
    /** Takes the words off every photo and out of the lists. */
    fun delete(words: List<String>)
}

@Composable
expect fun rememberKeywordApi(): KeywordApi

/** While this is on screen the display uses its HDR mode (when [enabled]). */
@Composable
expect fun HdrEffect(enabled: Boolean)
