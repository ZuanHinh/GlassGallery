package com.kyant.backdrop.catalog

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        loadSettings()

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
    }
}
