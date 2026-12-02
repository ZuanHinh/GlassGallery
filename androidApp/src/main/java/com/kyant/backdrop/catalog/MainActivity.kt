package com.kyant.backdrop.catalog

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import android.os.Build
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.Typeface as ComposeTypeface
import androidx.core.content.res.ResourcesCompat
import androidx.core.view.WindowCompat

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        loadSettings()

        // Pretendard (variable font): one file, any weight
        val baseFace = ResourcesCompat.getFont(this, R.font.pretendard)
            ?: android.graphics.Typeface.DEFAULT
        val cache = HashMap<Int, FontFamily>()
        AppFonts.factory = { w ->
            val weight = w.coerceIn(100, 900)
            cache.getOrPut(weight) {
                val face = if (Build.VERSION.SDK_INT >= 28)
                    android.graphics.Typeface.create(baseFace, weight, false)
                else android.graphics.Typeface.create(
                    baseFace,
                    if (weight >= 600) android.graphics.Typeface.BOLD
                    else android.graphics.Typeface.NORMAL
                )
                FontFamily(ComposeTypeface(face))
            }
        }

        setContent {
            MainContent()
        }
    }

    override fun onResume() {
        super.onResume()
        // Picks up changes made in the settings screen
        loadSettings()
        // Re-check photo permission and re-scan the library
        PhotoLibraryState.refreshTick++
    }

    private fun loadSettings() {
        val prefs = getSharedPreferences(SettingsActivity.PREFS, MODE_PRIVATE)
        DockSettings.setDockTransparencyPercent(
            prefs.getInt(
                SettingsActivity.KEY_DOCK_TRANSPARENCY,
                DockSettings.DEFAULT_DOCK_TRANSPARENCY_PERCENT
            )
        )
        DockSettings.setThumbTransparencyPercent(
            prefs.getInt(
                SettingsActivity.KEY_THUMB_TRANSPARENCY,
                DockSettings.DEFAULT_THUMB_TRANSPARENCY_PERCENT
            )
        )
        DockSettings.iconSizeDp = prefs.getInt(
            SettingsActivity.KEY_ICON_SIZE, DockSettings.DEFAULT_ICON_SIZE_DP
        ).toFloat()
        DockSettings.iconOffsetDp = prefs.getInt(
            SettingsActivity.KEY_ICON_OFFSET, DockSettings.DEFAULT_ICON_OFFSET_DP
        ).toFloat()
        DockSettings.labelSizeSp = prefs.getInt(
            SettingsActivity.KEY_LABEL_SIZE, DockSettings.DEFAULT_LABEL_SIZE_SP
        ).toFloat()
        DockSettings.titleWeight = prefs.getInt(
            SettingsActivity.KEY_TITLE_WEIGHT, DockSettings.DEFAULT_TITLE_WEIGHT
        )
        DockSettings.labelWeight = prefs.getInt(
            SettingsActivity.KEY_LABEL_WEIGHT, DockSettings.DEFAULT_LABEL_WEIGHT
        )
        DockSettings.headerBlurDp = prefs.getInt(
            SettingsActivity.KEY_HEADER_BLUR, DockSettings.DEFAULT_HEADER_BLUR_DP
        ).toFloat()
    }
}
