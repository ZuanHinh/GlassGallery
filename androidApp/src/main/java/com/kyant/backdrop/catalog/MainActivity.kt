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

        // Pretendard (variable font): one file, any weight
        installAppFonts(this)

        // The status bar icons follow the title colour
        val insetsController = WindowCompat.getInsetsController(window, window.decorView)
        SystemBars.onChange = { light -> insetsController.isAppearanceLightStatusBars = !light }
        insetsController.isAppearanceLightStatusBars = !SystemBars.lightIcons
        installAppLanguage()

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
        DockSettings.labelSizeSp = prefs.getInt(
            SettingsActivity.KEY_LABEL_SIZE, DockSettings.DEFAULT_LABEL_SIZE_SP
        ).toFloat()
        DockSettings.subtitleSizeSp = prefs.getInt(
            SettingsActivity.KEY_SUBTITLE_SIZE, DockSettings.DEFAULT_SUBTITLE_SIZE_SP
        ).toFloat()
        DockSettings.searchTransparencyPercent = prefs.getInt(
            SettingsActivity.KEY_SEARCH_TRANSPARENCY, DockSettings.DEFAULT_SEARCH_TRANSPARENCY_PERCENT
        ).toFloat()
        DockSettings.searchBlurDp = prefs.getInt(
            SettingsActivity.KEY_SEARCH_BLUR, DockSettings.DEFAULT_SEARCH_BLUR_DP
        ).toFloat()
        DockSettings.subtitleWeight = prefs.getInt(
            SettingsActivity.KEY_SUBTITLE_WEIGHT, DockSettings.DEFAULT_SUBTITLE_WEIGHT
        )
        DockSettings.headerDarknessPercent = prefs.getInt(
            SettingsActivity.KEY_HEADER_DARKNESS, DockSettings.DEFAULT_HEADER_DARKNESS_PERCENT
        ).toFloat()
        DockSettings.pillRadiusDp = prefs.getInt(
            SettingsActivity.KEY_PILL_RADIUS, DockSettings.DEFAULT_PILL_RADIUS_DP
        ).toFloat()
        DockSettings.topButtonTransparencyPercent = prefs.getInt(
            SettingsActivity.KEY_TOP_BUTTON_TRANSPARENCY,
            DockSettings.DEFAULT_TOP_BUTTON_TRANSPARENCY_PERCENT
        ).toFloat()
        DockSettings.topButtonLightLevel = prefs.getInt(
            SettingsActivity.KEY_TOP_BUTTON_LIGHT_LEVEL, DockSettings.DEFAULT_TOP_BUTTON_LIGHT_LEVEL
        ).toFloat()
        DockSettings.topButtonDarkLevel = prefs.getInt(
            SettingsActivity.KEY_TOP_BUTTON_DARK_LEVEL, DockSettings.DEFAULT_TOP_BUTTON_DARK_LEVEL
        ).toFloat()
        DockSettings.dockHighlightAngle = prefs.getInt(
            SettingsActivity.KEY_DOCK_HL_ANGLE, DockSettings.DEFAULT_HIGHLIGHT_ANGLE
        ).toFloat()
        DockSettings.dockHighlightBrightness = prefs.getInt(
            SettingsActivity.KEY_DOCK_HL_BRIGHTNESS, DockSettings.DEFAULT_HIGHLIGHT_BRIGHTNESS
        ).toFloat()
        DockSettings.dockRefractionPercent = prefs.getInt(
            SettingsActivity.KEY_DOCK_REFRACTION, DockSettings.DEFAULT_REFRACTION_PERCENT
        ).toFloat()
        DockSettings.buttonHighlightAngle = prefs.getInt(
            SettingsActivity.KEY_BTN_HL_ANGLE, DockSettings.DEFAULT_HIGHLIGHT_ANGLE
        ).toFloat()
        DockSettings.buttonHighlightBrightness = prefs.getInt(
            SettingsActivity.KEY_BTN_HL_BRIGHTNESS, DockSettings.DEFAULT_HIGHLIGHT_BRIGHTNESS
        ).toFloat()
        DockSettings.buttonRefractionPercent = prefs.getInt(
            SettingsActivity.KEY_BTN_REFRACTION, DockSettings.DEFAULT_REFRACTION_PERCENT
        ).toFloat()
        DockSettings.pillWeight = prefs.getInt(
            SettingsActivity.KEY_PILL_WEIGHT, DockSettings.DEFAULT_PILL_WEIGHT
        )
        DockSettings.overscrollSensitivityPercent = prefs.getInt(
            SettingsActivity.KEY_OVERSCROLL_SENSITIVITY, DockSettings.DEFAULT_OVERSCROLL_SENSITIVITY
        ).toFloat()
        DockSettings.pinchSensitivityPercent = prefs.getInt(
            SettingsActivity.KEY_PINCH_SENSITIVITY, DockSettings.DEFAULT_PINCH_SENSITIVITY
        ).toFloat()
        // Fixed 700; 900 when Android's "Bold text" accessibility option is on
        DockSettings.titleWeight =
            if (android.os.Build.VERSION.SDK_INT >= 31 &&
                resources.configuration.fontWeightAdjustment > 0
            ) 900 else DockSettings.DEFAULT_TITLE_WEIGHT
        // "Select" button: fixed 475; 800 when Android's "Bold text" option is on
        DockSettings.selectWeight =
            if (android.os.Build.VERSION.SDK_INT >= 31 &&
                resources.configuration.fontWeightAdjustment > 0
            ) 800 else DockSettings.DEFAULT_SELECT_WEIGHT
        // Dock labels: fixed 550; 750 when Android's "Bold text" option is on
        DockSettings.labelWeight =
            if (android.os.Build.VERSION.SDK_INT >= 31 &&
                resources.configuration.fontWeightAdjustment > 0
            ) 750 else DockSettings.DEFAULT_LABEL_WEIGHT
        DockSettings.gap1Dp = prefs.getInt(
            SettingsActivity.KEY_GAP_1, DockSettings.DEFAULT_GAP_1_DP
        ).toFloat()
        DockSettings.corner1Dp = prefs.getInt(
            SettingsActivity.KEY_CORNER_1, DockSettings.DEFAULT_CORNER_1_DP
        ).toFloat()
        DockSettings.gap3Dp = prefs.getInt(
            SettingsActivity.KEY_GAP_3, DockSettings.DEFAULT_GAP_3_DP
        ).toFloat()
        DockSettings.corner3Dp = prefs.getInt(
            SettingsActivity.KEY_CORNER_3, DockSettings.DEFAULT_CORNER_3_DP
        ).toFloat()
        DockSettings.gap5Dp = prefs.getInt(
            SettingsActivity.KEY_GAP_5, DockSettings.DEFAULT_GAP_5_DP
        ).toFloat()
        DockSettings.corner5Dp = prefs.getInt(
            SettingsActivity.KEY_CORNER_5, DockSettings.DEFAULT_CORNER_5_DP
        ).toFloat()
        DockSettings.buttonDragLimitDp = prefs.getInt(
            SettingsActivity.KEY_BUTTON_DRAG_LIMIT, DockSettings.DEFAULT_BUTTON_DRAG_LIMIT_DP
        ).toFloat()
        DockSettings.buttonBouncePercent = prefs.getInt(
            SettingsActivity.KEY_BUTTON_BOUNCE, DockSettings.DEFAULT_BUTTON_BOUNCE_PERCENT
        ).toFloat()
        DockSettings.topButtonBlurDp = prefs.getInt(
            SettingsActivity.KEY_TOP_BUTTON_BLUR, DockSettings.DEFAULT_TOP_BUTTON_BLUR_DP
        ).toFloat()
        DockSettings.dockBlurDp = prefs.getInt(
            SettingsActivity.KEY_DOCK_BLUR, DockSettings.DEFAULT_DOCK_BLUR_DP
        ).toFloat()
        DockSettings.legacyHeaderDarknessPercent = prefs.getInt(
            SettingsActivity.KEY_LEGACY_HEADER_DARKNESS, DockSettings.DEFAULT_LEGACY_HEADER_DARKNESS_PERCENT
        ).toFloat()
        DockSettings.hapticStrengthPercent = prefs.getInt(
            SettingsActivity.KEY_HAPTIC_STRENGTH, DockSettings.DEFAULT_HAPTIC_STRENGTH_PERCENT
        ).toFloat()
        DockSettings.headerBlurDp = prefs.getInt(
            SettingsActivity.KEY_HEADER_BLUR, DockSettings.DEFAULT_HEADER_BLUR_DP
        ).toFloat()
    }
}
