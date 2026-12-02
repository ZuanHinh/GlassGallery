package com.kyant.backdrop.catalog

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.core.view.WindowCompat

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        loadSettings()

        // Pretendard (variable font): one file, any weight
        AppFonts.regular = FontFamily(
            Font(
                R.font.pretendard,
                FontWeight.Normal,
                variationSettings = FontVariation.Settings(FontVariation.weight(400))
            )
        )
        AppFonts.bold = FontFamily(
            Font(
                R.font.pretendard,
                FontWeight.Bold,
                variationSettings = FontVariation.Settings(FontVariation.weight(700))
            )
        )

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
        DockSettings.headerBlurDp = prefs.getInt(
            SettingsActivity.KEY_HEADER_BLUR, DockSettings.DEFAULT_HEADER_BLUR_DP
        ).toFloat()
    }
}
