package com.kyant.backdrop.catalog

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat

/**
 * Opened from the system "App info" page ("Additional settings in the app").
 * Tuning screen for the dock and the header, built with Liquid Glass sliders.
 */
class SettingsActivity : ComponentActivity() {

    private val specs = listOf(
        SettingSpec(KEY_DOCK_TRANSPARENCY, "Độ trong suốt của thanh dock", "dock", "0% = đặc nhất, 100% = trong suốt hoàn toàn.", DockSettings.DEFAULT_DOCK_TRANSPARENCY_PERCENT, 0, 100, "%"),
        SettingSpec(KEY_THUMB_TRANSPARENCY, "Độ trong suốt của bóng nổi", "bóng nổi", "Phần bong bóng hiện ra khi ấn giữ vào thanh dock.", DockSettings.DEFAULT_THUMB_TRANSPARENCY_PERCENT, 0, 100, "%"),
        SettingSpec(KEY_ICON_SIZE, "Cỡ icon của thanh dock", "icon", "Kích thước icon.", DockSettings.DEFAULT_ICON_SIZE_DP, 16, 48, "dp"),
        SettingSpec(KEY_ICON_OFFSET, "Khoảng cách giữa icon và chữ", "khoảng cách icon-chữ", "Âm = icon và chữ sát nhau hơn, dương = xa nhau hơn. Cả cụm icon + chữ luôn tự căn giữa thanh dock, cách đều trên và dưới.", DockSettings.DEFAULT_ICON_OFFSET_DP, -20, 20, "dp"),
        SettingSpec(KEY_LABEL_SIZE, "Cỡ chữ của thanh dock", "chữ", "Kích thước chữ dưới icon.", DockSettings.DEFAULT_LABEL_SIZE_SP, 6, 20, "sp"),
        SettingSpec(KEY_HEADER_BLUR, "Độ mờ của phần tiêu đề (trên cùng)", "mờ tiêu đề", "Bán kính mờ mạnh nhất, ở chỗ thanh trạng thái và chữ \"Thư viện\". 0 = tắt mờ.", DockSettings.DEFAULT_HEADER_BLUR_DP, 0, 60, "dp"),
        SettingSpec(KEY_TITLE_WEIGHT, "Độ đậm chữ tiêu đề (trên cùng)", "đậm tiêu đề", "100 = rất mỏng, 400 = regular, 500 = medium, 600 = semibold, 700 = bold, 900 = rất đậm.", DockSettings.DEFAULT_TITLE_WEIGHT, 100, 900, ""),
        SettingSpec(KEY_LABEL_WEIGHT, "Độ đậm chữ thanh dock", "đậm chữ dock", "Cùng thang 100–900 như trên.", DockSettings.DEFAULT_LABEL_WEIGHT, 100, 900, ""),
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        installAppFonts(this)

        val prefs = getSharedPreferences(PREFS, MODE_PRIVATE)
        val license = try {
            assets.open("licenses/Pretendard-OFL.txt").bufferedReader().use { it.readText() }
        } catch (_: Exception) {
            "Pretendard, SIL Open Font License 1.1"
        }

        setContent {
            SettingsScreen(
                specs = specs,
                initial = { prefs.getInt(it.key, it.default) },
                onChange = { spec, value -> prefs.edit().putInt(spec.key, value).apply() },
                licenseText = license
            )
        }
    }

    companion object {
        const val PREFS = "dock_settings"
        // Same keys as earlier versions, so saved values carry over
        const val KEY_DOCK_TRANSPARENCY = "transparency_percent"
        const val KEY_THUMB_TRANSPARENCY = "thumb_transparency_percent"
        const val KEY_ICON_SIZE = "icon_size_dp"
        const val KEY_LABEL_SIZE = "label_size_sp"
        const val KEY_ICON_OFFSET = "icon_offset_dp"
        const val KEY_HEADER_BLUR = "header_blur_dp"
        const val KEY_TITLE_WEIGHT = "title_weight"
        const val KEY_LABEL_WEIGHT = "label_weight"
    }
}
