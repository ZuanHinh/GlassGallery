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
