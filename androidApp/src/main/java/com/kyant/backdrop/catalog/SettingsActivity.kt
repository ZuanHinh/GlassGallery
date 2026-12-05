package com.kyant.backdrop.catalog

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat

/**
 * Opened from the system "App info" page ("Additional settings in the app").
 * Tuning screen for the dock and the header, built with Liquid Glass sliders.
 */
class SettingsActivity : ComponentActivity() {

    private fun buildSpecs() = listOf(
        SettingSpec(
            KEY_DOCK_TRANSPARENCY,
            AppStrings.pick("Độ trong suốt của thanh dock", "Dock transparency"),
            AppStrings.pick("dock", "dock"),
            AppStrings.pick("0% = đặc nhất, 100% = trong suốt hoàn toàn.", "0% = most opaque, 100% = fully transparent."),
            DockSettings.DEFAULT_DOCK_TRANSPARENCY_PERCENT, 0, 100, "%"
        ),
        SettingSpec(
            KEY_THUMB_TRANSPARENCY,
            AppStrings.pick("Độ trong suốt của bóng nổi", "Floating bubble transparency"),
            AppStrings.pick("bóng nổi", "bubble"),
            AppStrings.pick("Phần bong bóng hiện ra khi ấn giữ vào thanh dock.", "The bubble that appears when you press and hold the dock."),
            DockSettings.DEFAULT_THUMB_TRANSPARENCY_PERCENT, 0, 100, "%"
        ),
        SettingSpec(
            KEY_ICON_SIZE,
            AppStrings.pick("Cỡ icon của thanh dock", "Dock icon size"),
            AppStrings.pick("icon", "icon"),
            AppStrings.pick("Kích thước icon.", "Icon size."),
            DockSettings.DEFAULT_ICON_SIZE_DP, 16, 48, "dp"
        ),
        SettingSpec(
            KEY_LABEL_SIZE,
            AppStrings.pick("Cỡ chữ của thanh dock", "Dock label size"),
            AppStrings.pick("chữ", "label"),
            AppStrings.pick("Kích thước chữ dưới icon.", "Size of the text under the icon."),
            DockSettings.DEFAULT_LABEL_SIZE_SP, 6, 20, "sp"
        ),
        SettingSpec(
            KEY_HEADER_BLUR,
            AppStrings.pick("Độ mờ của phần tiêu đề (trên cùng)", "Header blur (top)"),
            AppStrings.pick("mờ tiêu đề", "header blur"),
            AppStrings.pick("Bán kính mờ mạnh nhất, ở chỗ thanh trạng thái và chữ \"Thư viện\". 0 = tắt mờ.", "Strongest blur radius, at the status bar and the \"Library\" title. 0 = no blur."),
            DockSettings.DEFAULT_HEADER_BLUR_DP, 0, 60, "dp"
        ),
        SettingSpec(
            KEY_SEARCH_TRANSPARENCY,
            AppStrings.pick("Độ trong suốt của nút tìm kiếm", "Search button transparency"),
            AppStrings.pick("nút tìm kiếm", "search"),
            AppStrings.pick("100% = kính trong suốt hoàn toàn, thấp hơn thì nền đặc dần.", "100% = fully transparent glass, lower values make it more solid."),
            DockSettings.DEFAULT_SEARCH_TRANSPARENCY_PERCENT, 0, 100, "%"
        ),
        SettingSpec(
            KEY_SEARCH_BLUR,
            AppStrings.pick("Độ mờ nền của nút tìm kiếm", "Search button background blur"),
            AppStrings.pick("mờ nút tìm kiếm", "search blur"),
            AppStrings.pick("Độ mờ của nội dung phía sau nút.", "How much the content behind the button is blurred."),
            DockSettings.DEFAULT_SEARCH_BLUR_DP, 0, 30, "dp"
        ),
        SettingSpec(
            KEY_SUBTITLE_WEIGHT,
            AppStrings.pick("Độ đậm chữ dòng phụ dưới tiêu đề", "Subtitle font weight"),
            AppStrings.pick("đậm chữ phụ", "subtitle weight"),
            AppStrings.pick("Chỉ cho chữ dưới icon trên thanh dock. 100 = rất mỏng, 400 = regular, 700 = bold, 900 = rất đậm.", "Only for the labels under the dock icons. 100 = very thin, 400 = regular, 700 = bold, 900 = black."),
            DockSettings.DEFAULT_SUBTITLE_WEIGHT, 100, 900, ""
        ),
        SettingSpec(
            KEY_HEADER_DARKNESS,
            AppStrings.pick("Độ tối vùng mờ phía trên", "Header darkening"),
            AppStrings.pick("tối tiêu đề", "header dark"),
            AppStrings.pick("Làm tối nhẹ vùng mờ sau chữ \"Thư viện\". 0 = không tối.", "Slightly darkens the blurred band behind the title. 0 = no darkening."),
            DockSettings.DEFAULT_HEADER_DARKNESS_PERCENT, 0, 100, "%"
        ),
        SettingSpec(
            KEY_DOCK_HL_ANGLE,
            AppStrings.pick("Góc viền sáng – thanh dock", "Rim light angle – Dock"),
            AppStrings.pick("góc sáng dock", "dock angle"),
            AppStrings.pick("0–360°. 45 = chéo (mặc định), 90 hoặc 270 = dọc (trên/dưới), 0 hoặc 180 = ngang.", "0–360°. 45 = diagonal (default), 90 or 270 = vertical (top/bottom), 0 or 180 = horizontal."),
            DockSettings.DEFAULT_HIGHLIGHT_ANGLE, 0, 360, "°"
        ),
        SettingSpec(
            KEY_DOCK_HL_BRIGHTNESS,
            AppStrings.pick("Độ sáng viền sáng – thanh dock", "Rim light brightness – Dock"),
            AppStrings.pick("độ sáng dock", "dock bright"),
            AppStrings.pick("100% = như hiện tại, giảm xuống nếu thấy trắng quá. 0 = tắt viền sáng.", "100% = current look, lower it if it looks too white. 0 = no rim light."),
            DockSettings.DEFAULT_HIGHLIGHT_BRIGHTNESS, 0, 100, "%"
        ),
        SettingSpec(
            KEY_DOCK_REFRACTION,
            AppStrings.pick("Độ khúc xạ – thanh dock", "Refraction strength – Dock"),
            AppStrings.pick("khúc xạ dock", "dock refraction"),
            AppStrings.pick("100% = như hiện tại. 0 = không khúc xạ, 200 = mạnh gấp đôi.", "100% = current look. 0 = none, 200 = twice as strong."),
            DockSettings.DEFAULT_REFRACTION_PERCENT, 0, 200, "%"
        ),
        SettingSpec(
            KEY_BTN_HL_ANGLE,
            AppStrings.pick("Góc viền sáng – nút (tìm kiếm + cạnh tiêu đề)", "Rim light angle – Buttons (search + next to title)"),
            AppStrings.pick("góc sáng nút", "btn angle"),
            AppStrings.pick("0–360°. 45 = chéo (mặc định), 90 hoặc 270 = dọc (trên/dưới), 0 hoặc 180 = ngang.", "0–360°. 45 = diagonal (default), 90 or 270 = vertical (top/bottom), 0 or 180 = horizontal."),
            DockSettings.DEFAULT_HIGHLIGHT_ANGLE, 0, 360, "°"
        ),
        SettingSpec(
            KEY_BTN_HL_BRIGHTNESS,
            AppStrings.pick("Độ sáng viền sáng – nút (tìm kiếm + cạnh tiêu đề)", "Rim light brightness – Buttons (search + next to title)"),
            AppStrings.pick("độ sáng nút", "btn bright"),
            AppStrings.pick("100% = như hiện tại, giảm xuống nếu thấy trắng quá. 0 = tắt viền sáng.", "100% = current look, lower it if it looks too white. 0 = no rim light."),
            DockSettings.DEFAULT_HIGHLIGHT_BRIGHTNESS, 0, 100, "%"
        ),
        SettingSpec(
            KEY_BTN_REFRACTION,
            AppStrings.pick("Độ khúc xạ – nút (tìm kiếm + cạnh tiêu đề)", "Refraction strength – Buttons (search + next to title)"),
            AppStrings.pick("khúc xạ nút", "btn refraction"),
            AppStrings.pick("100% = như hiện tại. 0 = không khúc xạ, 200 = mạnh gấp đôi.", "100% = current look. 0 = none, 200 = twice as strong."),
            DockSettings.DEFAULT_REFRACTION_PERCENT, 0, 200, "%"
        ),
        SettingSpec(
            KEY_PILL_WEIGHT,
            AppStrings.pick("Độ đậm chữ khung tháng/năm (10 ảnh/hàng)", "Month pill font weight (10 per row)"),
            AppStrings.pick("đậm khung tháng", "pill weight"),
            AppStrings.pick("Riêng cho dạng 10 ảnh một hàng, tách khỏi dòng phụ của các dạng khác. Thang 100–900.", "Only for the 10-per-row view, separate from the subtitle of the other views. Scale 100–900."),
            DockSettings.DEFAULT_PILL_WEIGHT, 100, 900, ""
        ),
        SettingSpec(
            KEY_PINCH_SENSITIVITY,
            AppStrings.pick("Độ nhạy khi chụm ngón tay đổi dạng xem", "Pinch zoom sensitivity"),
            AppStrings.pick("độ nhạy chụm", "pinch"),
            AppStrings.pick("100% = mặc định. Cao hơn thì chụm/giãn ít cũng nhảy nhiều mức.", "100% = default. Higher values change more levels with a smaller pinch."),
            DockSettings.DEFAULT_PINCH_SENSITIVITY, 30, 300, "%"
        ),
        SettingSpec(
            KEY_GAP_1,
            AppStrings.pick("Khoảng cách giữa các ảnh (1 ảnh/hàng)", "Gap between photos (1 per row)"),
            AppStrings.pick("khoảng cách 1", "gap 1"),
            AppStrings.pick("0 = ảnh dính sát nhau. Từ 10 ảnh/hàng trở lên luôn không có khoảng cách.", "0 = photos touch. From 10 per row up there is never a gap."),
            DockSettings.DEFAULT_GAP_1_DP, 0, 8, "dp"
        ),
        SettingSpec(
            KEY_CORNER_1,
            AppStrings.pick("Độ bo góc ảnh (1 ảnh/hàng)", "Photo corner radius (1 per row)"),
            AppStrings.pick("bo góc 1", "corner 1"),
            AppStrings.pick("0 = góc vuông.", "0 = square corners."),
            DockSettings.DEFAULT_CORNER_1_DP, 0, 24, "dp"
        ),
        SettingSpec(
            KEY_GAP_3,
            AppStrings.pick("Khoảng cách giữa các ảnh (3 ảnh/hàng)", "Gap between photos (3 per row)"),
            AppStrings.pick("khoảng cách 3", "gap 3"),
            AppStrings.pick("0 = ảnh dính sát nhau. Từ 10 ảnh/hàng trở lên luôn không có khoảng cách.", "0 = photos touch. From 10 per row up there is never a gap."),
            DockSettings.DEFAULT_GAP_3_DP, 0, 8, "dp"
        ),
        SettingSpec(
            KEY_CORNER_3,
            AppStrings.pick("Độ bo góc ảnh (3 ảnh/hàng)", "Photo corner radius (3 per row)"),
            AppStrings.pick("bo góc 3", "corner 3"),
            AppStrings.pick("0 = góc vuông.", "0 = square corners."),
            DockSettings.DEFAULT_CORNER_3_DP, 0, 24, "dp"
        ),
        SettingSpec(
            KEY_GAP_5,
            AppStrings.pick("Khoảng cách giữa các ảnh (5 ảnh/hàng)", "Gap between photos (5 per row)"),
            AppStrings.pick("khoảng cách 5", "gap 5"),
            AppStrings.pick("0 = ảnh dính sát nhau. Từ 10 ảnh/hàng trở lên luôn không có khoảng cách.", "0 = photos touch. From 10 per row up there is never a gap."),
            DockSettings.DEFAULT_GAP_5_DP, 0, 8, "dp"
        ),
        SettingSpec(
            KEY_CORNER_5,
            AppStrings.pick("Độ bo góc ảnh (5 ảnh/hàng)", "Photo corner radius (5 per row)"),
            AppStrings.pick("bo góc 5", "corner 5"),
            AppStrings.pick("0 = góc vuông.", "0 = square corners."),
            DockSettings.DEFAULT_CORNER_5_DP, 0, 24, "dp"
        ),
        SettingSpec(
            KEY_BUTTON_DRAG_LIMIT,
            AppStrings.pick("Giới hạn nút trượt khi kéo", "Button slide limit while dragging"),
            AppStrings.pick("giới hạn trượt", "slide limit"),
            AppStrings.pick("Nút (và icon bên trong) trượt theo ngón tay tối đa bấy nhiêu dp rồi dừng, để kéo mạnh cũng không lệch xuống quá. 0 = không trượt, chỉ phình/giãn.", "The button (and its icon) follows the finger at most this far, so a hard pull can't send it too low. 0 = no sliding, only swelling/stretching."),
            DockSettings.DEFAULT_BUTTON_DRAG_LIMIT_DP, 0, 46, "dp"
        ),
        SettingSpec(
            KEY_BUTTON_BOUNCE,
            AppStrings.pick("Độ nảy khi thả tay (nút kính)", "Bounce on release (glass buttons)"),
            AppStrings.pick("độ nảy nút", "button bounce"),
            AppStrings.pick("Cho 2 nút cạnh tiêu đề và nút tìm kiếm. 0% = về chỗ cũ mượt, không nảy; 100% = nảy mạnh và lắc lâu. Mặc định 60% giống bản gốc.", "For the two title buttons and the search button. 0% = settles smoothly with no bounce; 100% = bounces a lot and wobbles. Default 60% matches the original."),
            DockSettings.DEFAULT_BUTTON_BOUNCE_PERCENT, 0, 100, "%"
        ),
        SettingSpec(
            KEY_TOP_BUTTON_BLUR,
            AppStrings.pick("Độ mờ nền của 2 nút cạnh tiêu đề", "Title buttons background blur"),
            AppStrings.pick("mờ nút trên", "top buttons blur"),
            AppStrings.pick("Riêng cho 2 nút cạnh Thư viện / Bộ sưu tập, không liên quan độ mờ của phần tiêu đề hay của nút tìm kiếm.", "Only for the two buttons next to Library / Collections; independent of the header blur and the search button."),
            DockSettings.DEFAULT_TOP_BUTTON_BLUR_DP, 0, 30, "dp"
        ),
        SettingSpec(
            KEY_DOCK_BLUR,
            AppStrings.pick("Độ mờ nền của thanh dock", "Dock background blur"),
            AppStrings.pick("mờ dock", "dock blur"),
            AppStrings.pick("Riêng cho thanh dock, độc lập với độ trong suốt của nó.", "Only for the dock, independent of its transparency."),
            DockSettings.DEFAULT_DOCK_BLUR_DP, 0, 30, "dp"
        ),
        SettingSpec(
            KEY_LEGACY_HEADER_DARKNESS,
            AppStrings.pick("Độ đen nền mờ tiêu đề (Android cũ)", "Header dark fade (older Android)"),
            AppStrings.pick("đen tiêu đề (cũ)", "header fade (old)"),
            AppStrings.pick("Chỉ dùng trên Android chưa có làm mờ trực tiếp (dưới Android 13). Là dải đen mờ dần phía trên, giúp chữ tiêu đề dễ đọc. Không ảnh hưởng thanh \"Độ đen\" của Android mới.", "Only used on Android without live blur (below Android 13): a black fade at the top that keeps the title readable. Does not affect the newer-Android darkness setting."),
            DockSettings.DEFAULT_LEGACY_HEADER_DARKNESS_PERCENT, 0, 100, "%"
        ),
        SettingSpec(
            KEY_HAPTIC_STRENGTH,
            AppStrings.pick("Cường độ rung khi giữ thanh cuộn", "Scrollbar haptic strength"),
            AppStrings.pick("độ rung", "haptic"),
            AppStrings.pick("Rung nhẹ khi nhấn giữ thanh cuộn bên phải. 0 = tắt rung.", "A short vibration when you press and hold the scrollbar on the right. 0 = off."),
            DockSettings.DEFAULT_HAPTIC_STRENGTH_PERCENT, 0, 100, "%"
        ),
        SettingSpec(
            KEY_OVERSCROLL_SENSITIVITY,
            AppStrings.pick("Độ nhạy kéo quá mép (overscroll)", "Overscroll sensitivity"),
            AppStrings.pick("độ nhạy overscroll", "overscroll"),
            AppStrings.pick("Kéo càng sâu thì lực kéo càng giảm. 100% = mặc định; thấp hơn thì nặng, nhanh chạm giới hạn; cao hơn thì nhẹ, kéo được sâu hơn.", "The deeper you pull, the less the content follows. 100% = default; lower is heavier and reaches the limit sooner, higher is lighter and goes deeper."),
            DockSettings.DEFAULT_OVERSCROLL_SENSITIVITY, 20, 200, "%"
        ),
        SettingSpec(
            KEY_PILL_RADIUS,
            AppStrings.pick("Bo góc khung tháng/năm", "Month pill corner radius"),
            AppStrings.pick("bo góc khung", "pill radius"),
            AppStrings.pick("Khung trắng/đen quanh \"Tháng … năm\" khi xem 10 ảnh một hàng.", "The white/black pill around the month and year in the 10-per-row view."),
            DockSettings.DEFAULT_PILL_RADIUS_DP, 0, 30, "dp"
        ),
        SettingSpec(
            KEY_TOP_BUTTON_TRANSPARENCY,
            AppStrings.pick("Độ trong suốt 2 nút cạnh tiêu đề", "Title buttons transparency"),
            AppStrings.pick("nút tiêu đề", "title buttons"),
            AppStrings.pick("Hai nút (lọc và Chọn). 100% = kính trong suốt hoàn toàn.", "The two buttons (filter and Select). 100% = fully transparent glass."),
            DockSettings.DEFAULT_TOP_BUTTON_TRANSPARENCY_PERCENT, 0, 100, "%"
        ),
        SettingSpec(
            KEY_TOP_BUTTON_LIGHT_LEVEL,
            AppStrings.pick("Màu nền 2 nút – giao diện sáng", "Title buttons colour – light mode"),
            AppStrings.pick("màu nút sáng", "button light"),
            AppStrings.pick("0 = đen, 100 = trắng (chỉ thấy khi độ trong suốt dưới 100%).", "0 = black, 100 = white (only visible when transparency is below 100%)."),
            DockSettings.DEFAULT_TOP_BUTTON_LIGHT_LEVEL, 0, 100, ""
        ),
        SettingSpec(
            KEY_TOP_BUTTON_DARK_LEVEL,
            AppStrings.pick("Màu nền 2 nút – giao diện tối", "Title buttons colour – dark mode"),
            AppStrings.pick("màu nút tối", "button dark"),
            AppStrings.pick("0 = đen, 100 = trắng (chỉ thấy khi độ trong suốt dưới 100%).", "0 = black, 100 = white (only visible when transparency is below 100%)."),
            DockSettings.DEFAULT_TOP_BUTTON_DARK_LEVEL, 0, 100, ""
        ),
        SettingSpec(
            KEY_SUBTITLE_SIZE,
            AppStrings.pick("Cỡ chữ dòng phụ dưới tiêu đề", "Subtitle size"),
            AppStrings.pick("chữ phụ", "subtitle"),
            AppStrings.pick("Dòng chữ nhỏ dưới \"Thư viện\" (số mục / khoảng ngày).", "The small line under the title (item count / date range)."),
            DockSettings.DEFAULT_SUBTITLE_SIZE_SP, 8, 24, "sp"
        ),
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        installAppFonts(this)
        installAppLanguage()
        title = AppStrings.pick("Cài đặt giao diện", "Appearance settings")

        val prefs = getSharedPreferences(PREFS, MODE_PRIVATE)
        fun asset(name: String, fallback: String) = try {
            assets.open("licenses/$name").bufferedReader().use { it.readText() }
        } catch (_: Exception) {
            fallback
        }
        val licenses = listOf(
            LicenseEntry(
                "Pretendard",
                "SIL Open Font License 1.1",
                asset("Pretendard-OFL.txt", "Pretendard, SIL Open Font License 1.1")
            ),
            LicenseEntry(
                "Cupertino Icons",
                "MIT License",
                asset("CupertinoIcons-MIT.txt", "Cupertino Icons, MIT License")
            ),
            LicenseEntry(
                "AndroidLiquidGlass (backdrop)",
                "Apache License 2.0",
                asset("Backdrop-Apache-2.0.txt", "AndroidLiquidGlass, Apache License 2.0")
            )
        )

        val nav = SettingsNav()
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (!nav.back()) {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        })

        setContent {
            SettingsScreen(
                specs = buildSpecs(),
                initial = { prefs.getInt(it.key, it.default) },
                onChange = { spec, value -> prefs.edit().putInt(spec.key, value).apply() },
                licenses = licenses,
                nav = nav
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
        const val KEY_HEADER_BLUR = "header_blur_dp"
        const val KEY_SUBTITLE_SIZE = "subtitle_size_sp"
        const val KEY_DOCK_HL_ANGLE = "dock_hl_angle"
        const val KEY_DOCK_HL_BRIGHTNESS = "dock_hl_brightness"
        const val KEY_DOCK_REFRACTION = "dock_refraction"
        const val KEY_BTN_HL_ANGLE = "btn_hl_angle"
        const val KEY_BTN_HL_BRIGHTNESS = "btn_hl_brightness"
        const val KEY_BTN_REFRACTION = "btn_refraction"
        const val KEY_PILL_WEIGHT = "pill_weight"
        const val KEY_PINCH_SENSITIVITY = "pinch_sensitivity"
        const val KEY_OVERSCROLL_SENSITIVITY = "overscroll_sensitivity"
        const val KEY_BUTTON_DRAG_LIMIT = "button_drag_limit_dp"
        const val KEY_GAP_1 = "gap_1_dp"
        const val KEY_CORNER_1 = "corner_1_dp"
        const val KEY_GAP_3 = "gap_3_dp"
        const val KEY_CORNER_3 = "corner_3_dp"
        const val KEY_GAP_5 = "gap_5_dp"
        const val KEY_CORNER_5 = "corner_5_dp"
        const val KEY_BUTTON_BOUNCE = "button_bounce"
        const val KEY_TOP_BUTTON_BLUR = "top_button_blur_dp"
        const val KEY_DOCK_BLUR = "dock_blur_dp"
        const val KEY_LEGACY_HEADER_DARKNESS = "legacy_header_darkness"
        const val KEY_HAPTIC_STRENGTH = "haptic_strength"
        const val KEY_PILL_RADIUS = "pill_radius_dp"
        const val KEY_TOP_BUTTON_TRANSPARENCY = "top_button_transparency_percent"
        const val KEY_TOP_BUTTON_LIGHT_LEVEL = "top_button_light_level"
        const val KEY_TOP_BUTTON_DARK_LEVEL = "top_button_dark_level"
        const val KEY_HEADER_DARKNESS = "header_darkness_percent"
        const val KEY_SUBTITLE_WEIGHT = "subtitle_weight"
        const val KEY_SEARCH_TRANSPARENCY = "search_transparency_percent"
        const val KEY_SEARCH_BLUR = "search_blur_dp"
    }
}
