package com.kyant.backdrop.catalog

import android.content.Context
import android.graphics.Typeface
import android.os.Build

/** Pretendard variable font from assets, with a real "wght" axis value for each weight. */
object PretendardFace {
    private val cache = HashMap<Int, Typeface>()

    fun get(context: Context, weight: Int): Typeface {
        val w = weight.coerceIn(100, 900)
        return cache.getOrPut(w) {
            if (Build.VERSION.SDK_INT >= 26) {
                try {
                    Typeface.Builder(context.applicationContext.assets, "fonts/pretendard.ttf")
                        .setFontVariationSettings("'wght' $w")
                        .setWeight(w)
                        .build()
                        ?: Typeface.DEFAULT
                } catch (_: Exception) {
                    Typeface.DEFAULT
                }
            } else {
                Typeface.DEFAULT
            }
        }
    }
}

/** Makes Compose text use Pretendard. Safe to call from every activity. */
fun installAppFonts(context: Context) {
    val appContext = context.applicationContext
    val cache = HashMap<Int, androidx.compose.ui.text.font.FontFamily>()
    AppFonts.factory = { w ->
        cache.getOrPut(w.coerceIn(100, 900)) {
            androidx.compose.ui.text.font.FontFamily(
                androidx.compose.ui.text.font.Typeface(PretendardFace.get(appContext, w))
            )
        }
    }
}

/** Reads the app's current locale (per-app language from system settings) into [AppStrings]. */
fun android.app.Activity.installAppLanguage() {
    val locale = androidx.core.os.ConfigurationCompat.getLocales(resources.configuration).get(0)
    AppStrings.vietnamese = (locale?.language ?: java.util.Locale.getDefault().language) == "vi"
}
