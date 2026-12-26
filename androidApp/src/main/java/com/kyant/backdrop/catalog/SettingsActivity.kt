package com.kyant.backdrop.catalog

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.graphicsLayer
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat

/**
 * Opened from the system "App info" page ("Additional settings in the app").
 * Tuning screen for the dock and the header, built with Liquid Glass sliders.
 */
class SettingsActivity : ComponentActivity() {

    private fun buildSpecs() = animCurveSpecs() + collSpecs() + listOf(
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
            KEY_THUMB_BLUR,
            AppStrings.pick("Độ mờ của bóng nổi", "Floating bubble blur"),
            AppStrings.pick("mờ bóng nổi", "bubble blur"),
            AppStrings.pick("Làm mờ phần nằm sau bóng nổi, nằm trên lớp Liquid Glass, tách khỏi độ trong suốt. 0 = không mờ.", "Blurs what is behind the bubble, on top of its Liquid Glass layer and independent of its transparency. 0 = no blur."),
            DockSettings.DEFAULT_THUMB_BLUR_DP, 0, 30, "dp"
        ),
        SettingSpec(
            KEY_COLOR_FADE,
            AppStrings.pick("Thời gian chuyển màu dock khi chạm ảnh", "Dock colour change time over photos"),
            AppStrings.pick("chuyển màu dock", "dock colour time"),
            AppStrings.pick("Thời gian để chữ xanh và dock đổi màu êm giữa lúc chưa chạm ảnh và đã chạm ảnh.", "How long the blue label and the dock take to change smoothly between not touching photos and touching them."),
            DockSettings.DEFAULT_COLOR_FADE_MS, 0, 1500, "ms"
        ),
        SettingSpec(
            KEY_HOLD_SCALE,
            AppStrings.pick("Độ phóng to khi ấn giữ ảnh", "Zoom of a held photo"),
            AppStrings.pick("phóng to khi giữ", "hold zoom"),
            AppStrings.pick("Ấn giữ ảnh ở dạng 5 / 3 / 1 ảnh một hàng thì ảnh rung rồi phóng to. 100% = không phóng; 200% = gấp đôi (tối đa là vừa bề ngang màn hình).", "Press and hold a photo at 5 / 3 / 1 per row: it shakes then grows. 100% = no growth; 200% = twice the size (at most the screen width)."),
            DockSettings.DEFAULT_HOLD_SCALE_PERCENT, 100, 300, "%"
        ),
        SettingSpec(
            KEY_HOLD_DIM,
            AppStrings.pick("Độ tối xung quanh khi ấn giữ ảnh", "Dimming around a held photo"),
            AppStrings.pick("tối khi giữ", "hold dim"),
            AppStrings.pick("Phần còn lại của màn hình tối đi bao nhiêu khi ảnh được phóng to. 0 = không tối.", "How dark the rest of the screen gets while the photo is enlarged. 0 = no dimming."),
            DockSettings.DEFAULT_HOLD_DIM_PERCENT, 0, 90, "%"
        ),
        SettingSpec(
            KEY_HOLD_SHAKE,
            AppStrings.pick("Cường độ rung của máy khi ấn giữ ảnh", "Phone vibration when holding a photo"),
            AppStrings.pick("rung khi giữ", "hold vibration"),
            AppStrings.pick("Máy rung một nhịp khi ảnh bắt đầu phóng. 0 = không rung; 100% = mặc định.", "The phone buzzes once when the photo starts to grow. 0 = none; 100% = default."),
            DockSettings.DEFAULT_HOLD_SHAKE_PERCENT, 0, 300, "%"
        ),
        SettingSpec(
            KEY_HOLD_MARGIN,
            AppStrings.pick("Khoảng cách ảnh tới mép màn hình", "Gap between the photo and the screen edge"),
            AppStrings.pick("cách mép", "edge gap"),
            AppStrings.pick("Ảnh phóng to không bao giờ chạm sát mép màn hình: luôn cách đều bốn phía ít nhất khoảng này.", "The enlarged photo never touches the screen edge: it keeps at least this gap on every side."),
            DockSettings.DEFAULT_HOLD_MARGIN_DP, 0, 100, "dp"
        ),
        SettingSpec(
            KEY_HOLD_MS,
            AppStrings.pick("Thời gian ấn giữ để phóng to ảnh", "Press time to enlarge a photo"),
            AppStrings.pick("thời gian giữ", "hold time"),
            AppStrings.pick("Phải ấn giữ ảnh bao lâu thì ảnh mới rung và phóng to.", "How long you must press before the photo shakes and grows."),
            DockSettings.DEFAULT_HOLD_MS, 150, 1000, "ms"
        ),
        SettingSpec(
            KEY_HOLD_RADIUS,
            AppStrings.pick("Độ bo góc của ảnh khi phóng", "Corner radius of the enlarged photo"),
            AppStrings.pick("bo góc khi giữ", "hold radius"),
            AppStrings.pick("Bo góc của ảnh sau khi đã phóng to.", "Corner radius of the photo once enlarged."),
            DockSettings.DEFAULT_HOLD_RADIUS_DP, 0, 40, "dp"
        ),
        SettingSpec(
            KEY_VIEWER_BUTTON,
            AppStrings.pick("Cỡ nút trong trình xem ảnh", "Viewer button size"),
            AppStrings.pick("cỡ nút", "button size"),
            AppStrings.pick("Đường kính các nút tròn (quay lại, ba chấm, chia sẻ, xóa) và chiều cao thanh giữa.", "Diameter of the round buttons and the height of the middle bar."),
            DockSettings.DEFAULT_VIEWER_BUTTON_DP, 30, 70, "dp"
        ),
        SettingSpec(
            KEY_VIEWER_PILL,
            AppStrings.pick("Độ dài thanh ngày giờ", "Date bar width"),
            AppStrings.pick("dài thanh ngày", "date bar width"),
            AppStrings.pick("Chiều ngang của thanh Liquid Glass ở giữa phía trên.", "Width of the Liquid Glass bar at the top centre."),
            DockSettings.DEFAULT_VIEWER_PILL_WIDTH_DP, 120, 300, "dp"
        ),
        SettingSpec(
            KEY_VIEWER_TRANSPARENCY,
            AppStrings.pick("Độ trong suốt nút trình xem", "Viewer button transparency"),
            AppStrings.pick("trong suốt nút", "button transparency"),
            AppStrings.pick("100% = kính trong hoàn toàn.", "100% = fully clear glass."),
            DockSettings.DEFAULT_VIEWER_TRANSPARENCY_PERCENT, 0, 100, "%"
        ),
        SettingSpec(
            KEY_VIEWER_BLUR,
            AppStrings.pick("Độ mờ nút trình xem", "Viewer button blur"),
            AppStrings.pick("mờ nút", "button blur"),
            AppStrings.pick("Làm mờ phần nằm sau các nút kính.", "Blur behind the glass buttons."),
            DockSettings.DEFAULT_VIEWER_BLUR_DP, 0, 30, "dp"
        ),
        SettingSpec(
            KEY_VIEWER_DRAG,
            AppStrings.pick("Độ kéo giãn nút trình xem", "Viewer button stretch"),
            AppStrings.pick("kéo giãn nút", "button stretch"),
            AppStrings.pick("Nút trượt xa tối đa bao nhiêu khi kéo.", "How far a button may slide when dragged."),
            DockSettings.DEFAULT_VIEWER_DRAG_LIMIT_DP, 0, 80, "dp"
        ),
        SettingSpec(
            KEY_VIEWER_REFRACTION,
            AppStrings.pick("Khúc xạ nút trình xem", "Viewer button refraction"),
            AppStrings.pick("khúc xạ nút", "button refraction"),
            AppStrings.pick("Độ cong ánh sáng ở rìa nút kính.", "How much the glass edge bends light."),
            DockSettings.DEFAULT_VIEWER_REFRACTION_PERCENT, 0, 200, "%"
        ),
        SettingSpec(
            KEY_VIEWER_HIGHLIGHT,
            AppStrings.pick("Viền sáng nút trình xem", "Viewer button rim light"),
            AppStrings.pick("viền sáng nút", "button rim light"),
            AppStrings.pick("Độ sáng của viền nút kính.", "Brightness of the glass rim."),
            DockSettings.DEFAULT_VIEWER_HIGHLIGHT_PERCENT, 0, 200, "%"
        ),
        SettingSpec(
            KEY_VIEWER_OPEN,
            AppStrings.pick("Thời gian mở / đóng trình xem", "Viewer open / close time"),
            AppStrings.pick("thời gian mở", "open time"),
            AppStrings.pick("Ảnh phóng ra hoặc thu về theo đường cong zoom trong thời gian này.", "The photo grows or shrinks back over this time, along the zoom curve."),
            DockSettings.DEFAULT_VIEWER_OPEN_MS, 100, 1000, "ms"
        ),
        SettingSpec(
            KEY_VIEWER_LIGHT,
            AppStrings.pick("Màu nền nút (giao diện sáng)", "Button colour (light theme)"),
            AppStrings.pick("màu nút sáng", "light colour"),
            AppStrings.pick("0 = đen, 100 = trắng.", "0 = black, 100 = white."),
            DockSettings.DEFAULT_VIEWER_LIGHT_GRAY, 0, 100, "%"
        ),
        SettingSpec(
            KEY_VIEWER_DARKC,
            AppStrings.pick("Màu nền nút (giao diện tối)", "Button colour (dark theme)"),
            AppStrings.pick("màu nút tối", "dark colour"),
            AppStrings.pick("0 = đen, 100 = trắng.", "0 = black, 100 = white."),
            DockSettings.DEFAULT_VIEWER_DARK_GRAY, 0, 100, "%"
        ),
        SettingSpec(
            KEY_HOLD_OPEN,
            AppStrings.pick("Thời gian phóng ảnh khi ấn giữ", "Hold preview open time"),
            AppStrings.pick("thời gian phóng", "open time"),
            AppStrings.pick("Ảnh phóng ra (và nền tối đi) trong thời gian này.", "How long the photo takes to grow and the background to fade."),
            DockSettings.DEFAULT_HOLD_OPEN_V, 80, 1500, "ms"
        ),
        SettingSpec(
            KEY_HOLD_CLOSE,
            AppStrings.pick("Thời gian thu ảnh khi ấn lại", "Hold preview close time"),
            AppStrings.pick("thời gian thu", "close time"),
            AppStrings.pick("Ảnh thu nhỏ về chỗ cũ trong thời gian này.", "How long the photo takes to shrink back."),
            DockSettings.DEFAULT_HOLD_CLOSE_V, 80, 1500, "ms"
        ),
        SettingSpec(
            KEY_HOLD_X1,
            AppStrings.pick("Đường cong ấn giữ: x1", "Hold curve: x1"),
            AppStrings.pick("x1", "x1"),
            AppStrings.pick("Đường cong ấn giữ: x1", "Hold curve: x1"),
            DockSettings.DEFAULT_HOLD_X1_V, 0, 100, ""
        ),
        SettingSpec(
            KEY_HOLD_Y1,
            AppStrings.pick("Đường cong ấn giữ: y1", "Hold curve: y1"),
            AppStrings.pick("y1", "y1"),
            AppStrings.pick("Đường cong ấn giữ: y1", "Hold curve: y1"),
            DockSettings.DEFAULT_HOLD_Y1_V, 0, 100, ""
        ),
        SettingSpec(
            KEY_HOLD_X2,
            AppStrings.pick("Đường cong ấn giữ: x2", "Hold curve: x2"),
            AppStrings.pick("x2", "x2"),
            AppStrings.pick("Đường cong ấn giữ: x2", "Hold curve: x2"),
            DockSettings.DEFAULT_HOLD_X2_V, 0, 100, ""
        ),
        SettingSpec(
            KEY_HOLD_Y2,
            AppStrings.pick("Đường cong ấn giữ: y2", "Hold curve: y2"),
            AppStrings.pick("y2", "y2"),
            AppStrings.pick("Đường cong ấn giữ: y2", "Hold curve: y2"),
            DockSettings.DEFAULT_HOLD_Y2_V, 0, 100, ""
        ),
        SettingSpec(
            KEY_VIEWER_RADIUS,
            AppStrings.pick("Bo góc ảnh trong trình xem", "Viewer photo corner radius"),
            AppStrings.pick("bo góc ảnh", "photo radius"),
            AppStrings.pick("Ảnh quá dài hoặc quá rộng (dọc: cao hơn 9:16; màn hình xoay ngang: rộng hơn 16:9) được thu nhỏ giữa hai hàng nút và bo góc theo mức này.", "Very tall or wide pictures (portrait: taller than 9:16; landscape phone: wider than 16:9) are shown smaller between the button rows with this corner radius."),
            DockSettings.DEFAULT_VIEWER_RADIUS_V, 0, 80, "dp"
        ),
        SettingSpec(
            KEY_VIEWER_L1_WEIGHT,
            AppStrings.pick("Độ dày chữ dòng trên (thanh ngày)", "Date bar top line weight"),
            AppStrings.pick("dày chữ trên", "top weight"),
            AppStrings.pick("Dòng trên: ngày tháng hoặc địa điểm.", "Top line: date or place."),
            DockSettings.DEFAULT_VIEWER_L1_WEIGHT_V, 100, 900, ""
        ),
        SettingSpec(
            KEY_VIEWER_L1_SIZE,
            AppStrings.pick("Cỡ chữ dòng trên (thanh ngày)", "Date bar top line size"),
            AppStrings.pick("cỡ chữ trên", "top size"),
            AppStrings.pick("Cỡ chữ dòng trên (thanh ngày)", "Date bar top line size"),
            DockSettings.DEFAULT_VIEWER_L1_SIZE_V, 8, 30, "sp"
        ),
        SettingSpec(
            KEY_VIEWER_L2_WEIGHT,
            AppStrings.pick("Độ dày chữ dòng dưới (thanh ngày)", "Date bar bottom line weight"),
            AppStrings.pick("dày chữ dưới", "bottom weight"),
            AppStrings.pick("Dòng dưới: giờ (hoặc ngày giờ khi có địa điểm).", "Bottom line: the time (or date and time with a place)."),
            DockSettings.DEFAULT_VIEWER_L2_WEIGHT_V, 100, 900, ""
        ),
        SettingSpec(
            KEY_DEBUG_HUD,
            AppStrings.pick("Chữ gỡ lỗi trên màn hình", "On-screen debug text"),
            AppStrings.pick("chữ gỡ lỗi", "debug text"),
            AppStrings.pick("Bật để hiện hai khung chữ vàng / trắng theo dõi thu phóng. Chỉ bật khi cần tìm lỗi.", "Turn on to show the two yellow / white boxes that follow the zoom. Only for hunting bugs."),
            DockSettings.DEFAULT_DEBUG_HUD, 0, 1, ""
        ),
        SettingSpec(
            KEY_VIEWER_LINE_GAP,
            AppStrings.pick("Khoảng cách hai dòng chữ (thanh ngày)", "Gap between the two lines (date bar)"),
            AppStrings.pick("cách hai dòng", "line gap"),
            AppStrings.pick("Khoảng trống giữa dòng trên và dòng dưới của thanh ngày giờ.", "Space between the top and bottom line of the date bar."),
            DockSettings.DEFAULT_VIEWER_LINE_GAP_DP, 0, 24, "dp"
        ),
        SettingSpec(
            KEY_V_HAPTIC,
            AppStrings.pick("Rung khi đổi ảnh", "Haptic on photo change"),
            AppStrings.pick("rung đổi ảnh", "change haptic"),
            AppStrings.pick("Độ mạnh rung khi chuyển sang ảnh khác (0 = tắt).", "Vibration strength when another photo comes to front (0 = off)."),
            DockSettings.DEFAULT_VIEWER_HAPTIC_PERCENT, 0, 100, "%"
        ),
        SettingSpec(
            KEY_V_STRIP_H,
            AppStrings.pick("Chiều cao dải ảnh nhỏ", "Filmstrip height"),
            AppStrings.pick("cao dải ảnh", "strip height"),
            AppStrings.pick("Chiều cao dải ảnh nhỏ phía trên nút xóa (ảnh hiện tại vuông, ảnh khác 3:4).", "Height of the thumbnail strip above the delete button."),
            DockSettings.DEFAULT_VIEWER_STRIP_HEIGHT_DP, 32, 80, "dp"
        ),
        SettingSpec(
            KEY_V_STRIP_GAP,
            AppStrings.pick("Khoảng cách giữa các ảnh nhỏ", "Strip gap"),
            AppStrings.pick("cách ảnh nhỏ", "strip gap"),
            AppStrings.pick("Khoảng trống giữa hai ảnh trong dải.", "Space between two thumbnails."),
            DockSettings.DEFAULT_VIEWER_STRIP_GAP_DP, 0, 10, "dp"
        ),
        SettingSpec(
            KEY_V_SWIPE,
            AppStrings.pick("Ngưỡng vuốt đổi ảnh", "Swipe threshold"),
            AppStrings.pick("ngưỡng vuốt", "swipe threshold"),
            AppStrings.pick("Phải kéo ngang bao nhiêu % chiều rộng để sang ảnh khác (vuốt nhanh luôn đổi).", "How far (% of width) to drag sideways to switch photos."),
            DockSettings.DEFAULT_VIEWER_SWIPE_PERCENT, 10, 60, "%"
        ),
        SettingSpec(
            KEY_V_DISMISS,
            AppStrings.pick("Ngưỡng kéo xuống để thoát", "Drag-down to exit"),
            AppStrings.pick("ngưỡng thoát", "exit distance"),
            AppStrings.pick("Kéo ảnh xuống quá khoảng này thì thoát trình xem.", "Drag the photo down past this to leave."),
            DockSettings.DEFAULT_VIEWER_DISMISS_DP, 40, 300, "dp"
        ),
        SettingSpec(
            KEY_V_SCRUB_HALF,
            AppStrings.pick("Độ cao giảm một nửa độ nhạy tua", "Scrub halving height"),
            AppStrings.pick("cao giảm nhạy", "halving height"),
            AppStrings.pick("Đưa ngón lên cao thêm bấy nhiêu thì độ nhạy tua video giảm một nửa.", "Finger height above the bar at which scrub speed halves."),
            DockSettings.DEFAULT_VIEWER_SCRUB_HALF_DP, 20, 300, "dp"
        ),
        SettingSpec(
            KEY_V_SCRUB_MIN,
            AppStrings.pick("Độ nhạy tua thấp nhất", "Minimum scrub speed"),
            AppStrings.pick("nhạy tua tối thiểu", "min scrub"),
            AppStrings.pick("Độ nhạy thấp nhất khi ngón rất cao (tua từng chút).", "Lowest scrub speed when the finger is very high."),
            DockSettings.DEFAULT_VIEWER_SCRUB_MIN_PERCENT, 1, 30, "%"
        ),
        SettingSpec(
            KEY_V_STRIP_SENS,
            AppStrings.pick("Độ nhạy vuốt dải ảnh nhỏ", "Strip drag sensitivity"),
            AppStrings.pick("nhạy dải ảnh", "strip sensitivity"),
            AppStrings.pick("100% = ngón đi bao nhiêu dải đi bấy nhiêu; cao hơn thì lướt nhanh hơn.", "100% = the strip moves as far as the finger; higher is faster."),
            DockSettings.DEFAULT_VIEWER_STRIP_SENS_PERCENT, 20, 400, "%"
        ),
        SettingSpec(
            KEY_V_STRIP_FRIC,
            AppStrings.pick("Độ ma sát khi lướt dải ảnh", "Strip fling friction"),
            AppStrings.pick("ma sát dải ảnh", "strip friction"),
            AppStrings.pick("Thấp thì lướt xa và lâu hơn; cao thì dừng nhanh hơn.", "Lower coasts farther and longer; higher stops sooner."),
            DockSettings.DEFAULT_VIEWER_STRIP_FRICTION_PERCENT, 20, 400, "%"
        ),
        SettingSpec(
            KEY_V_TIME_SIZE,
            AppStrings.pick("Cỡ chữ thời gian video", "Video time font size"),
            AppStrings.pick("cỡ chữ giờ", "time size"),
            AppStrings.pick("Cỡ chữ của số giờ phút giây khi tua video.", "Font size of the time shown while scrubbing a video."),
            DockSettings.DEFAULT_VIEWER_TIME_SIZE, 10, 32, "sp"
        ),
        SettingSpec(
            KEY_V_TIME_WEIGHT,
            AppStrings.pick("Độ dày chữ thời gian video", "Video time font weight"),
            AppStrings.pick("dày chữ giờ", "time weight"),
            AppStrings.pick("Độ dày chữ của số giờ phút giây khi tua video.", "Font weight of the time shown while scrubbing a video."),
            DockSettings.DEFAULT_VIEWER_TIME_WEIGHT, 100, 900, ""
        ),
        SettingSpec(
            KEY_V_STRIP_FLING,
            AppStrings.pick("Lực lướt dải ảnh nhỏ", "Strip fling strength"),
            AppStrings.pick("lực lướt", "fling strength"),
            AppStrings.pick("Thả tay khi đang kéo thì dải chạy tiếp theo lực: cao thì đi xa hơn (100% = bình thường).", "After letting go mid-drag the strip coasts on: higher goes farther."),
            DockSettings.DEFAULT_VIEWER_STRIP_FLING_PERCENT, 0, 400, "%"
        ),
        SettingSpec(
            KEY_VIEWER_L2_SIZE,
            AppStrings.pick("Cỡ chữ dòng dưới (thanh ngày)", "Date bar bottom line size"),
            AppStrings.pick("cỡ chữ dưới", "bottom size"),
            AppStrings.pick("Dòng dưới: giờ (hoặc ngày giờ khi có địa điểm).", "Bottom line: the time (or date and time with a place)."),
            DockSettings.DEFAULT_VIEWER_L2_SIZE_V, 8, 40, "sp"
        ),
        SettingSpec(
            KEY_V_PLAY_W,
            AppStrings.pick("Độ rộng nút phát video", "Video play button width"),
            AppStrings.pick("rộng nút phát", "play width"),
            AppStrings.pick("Độ rộng vùng nút phát cạnh thanh tua (% cỡ nút).", "Width of the play button area beside the scrub bar (% of button size)."),
            DockSettings.DEFAULT_VIEWER_PLAY_WIDTH_PERCENT, 40, 100, "%"
        ),
        SettingSpec(
            KEY_I_GAP,
            AppStrings.pick("Khoảng cách giữa các ô trong thông tin ảnh", "Gap between the boxes in photo info"),
            AppStrings.pick("cách các ô", "box gap"),
            AppStrings.pick("Khoảng cách dọc giữa các ô trong bảng thông tin: chú thích, thông tin file, vị trí và từ khoá. Cũng là khoảng cách từ ô cuối tới hàng nút khi cuộn hết.", "Vertical gap between the boxes of the info panel: caption, file details, location and keywords. Also the gap from the last box to the button row when scrolled to the end."),
            DockSettings.DEFAULT_VIEWER_INFO_GAP_DP, 0, 40, "dp"
        ),
        SettingSpec(
            KEY_I_DIV1,
            AppStrings.pick("Thanh ngăn 1 (dưới ngày giờ và tên tệp)", "Divider 1 (under date and file name)"),
            AppStrings.pick("thanh ngăn 1", "divider 1"),
            AppStrings.pick("Dịch thanh ngăn thứ nhất lên (âm) hoặc xuống (dương).", "Move the first divider up (negative) or down (positive)."),
            DockSettings.DEFAULT_VIEWER_DIV_DP, -20, 20, "dp"
        ),
        SettingSpec(
            KEY_I_DIV2,
            AppStrings.pick("Thanh ngăn 2 (dưới tên máy ảnh)", "Divider 2 (under the camera name)"),
            AppStrings.pick("thanh ngăn 2", "divider 2"),
            AppStrings.pick("Dịch thanh ngăn thứ hai lên (âm) hoặc xuống (dương).", "Move the second divider up (negative) or down (positive)."),
            DockSettings.DEFAULT_VIEWER_DIV_DP, -20, 20, "dp"
        ),
        SettingSpec(
            KEY_I_DIV3,
            AppStrings.pick("Thanh ngăn 3 (trên hàng ISO)", "Divider 3 (above the ISO row)"),
            AppStrings.pick("thanh ngăn 3", "divider 3"),
            AppStrings.pick("Dịch thanh ngăn thứ ba lên (âm) hoặc xuống (dương).", "Move the third divider up (negative) or down (positive)."),
            DockSettings.DEFAULT_VIEWER_DIV_DP, -20, 20, "dp"
        ),
        SettingSpec(
            KEY_I_GAP_DATE,
            AppStrings.pick("Cách dòng ngày giờ và tên tệp", "Gap between the date line and file name"),
            AppStrings.pick("cách ngày giờ - tên", "date-name gap"),
            AppStrings.pick("Khoảng cách dọc giữa dòng ngày giờ và dòng tên tệp.", "Vertical gap between the date line and the file name line."),
            DockSettings.DEFAULT_VIEWER_GAP_DATE_DP, 0, 20, "dp"
        ),
        SettingSpec(
            KEY_I_GAP_LENS,
            AppStrings.pick("Cách dòng ống kính và độ phân giải", "Gap between the lens line and resolution"),
            AppStrings.pick("cách ống kính - độ phân giải", "lens-resolution gap"),
            AppStrings.pick("Khoảng cách dọc giữa dòng thông tin ống kính và dòng độ phân giải.", "Vertical gap between the lens line and the resolution line."),
            DockSettings.DEFAULT_VIEWER_GAP_LENS_DP, 0, 20, "dp"
        ),
        SettingSpec(
            KEY_I_ADD_SIZE,
            AppStrings.pick("Cỡ chữ nút Thêm từ khoá / Thêm vị trí", "Text size of Add Keywords / Add Location"),
            AppStrings.pick("cỡ chữ nút thêm", "add button text"),
            AppStrings.pick("Cỡ chữ (xanh) của các nút Thêm từ khoá và Thêm vị trí. Chiều cao, bo góc và màu ô giống ô chú thích.", "Text size (blue) of the Add Keywords and Add Location buttons. Height, corners and colour are those of the caption box."),
            DockSettings.DEFAULT_VIEWER_ADD_SIZE, 8, 40, "sp"
        ),
        SettingSpec(
            KEY_I_CAP_H,
            AppStrings.pick("Chiều cao ô chú thích", "Caption box height"),
            AppStrings.pick("cao chú thích", "caption height"),
            AppStrings.pick("Chiều cao ô nhập chú thích.", "Height of the caption box."),
            DockSettings.DEFAULT_VIEWER_CAPTION_HEIGHT_DP, 36, 90, "dp"
        ),
        SettingSpec(
            KEY_I_CAP_R,
            AppStrings.pick("Bo góc ô chú thích", "Caption box corner radius"),
            AppStrings.pick("bo chú thích", "caption corner"),
            AppStrings.pick("Độ bo góc của ô chú thích.", "Corner radius of the caption box."),
            DockSettings.DEFAULT_VIEWER_CAPTION_CORNER_DP, 0, 45, "dp"
        ),
        SettingSpec(
            KEY_I_CAP_SIZE,
            AppStrings.pick("Cỡ chữ chú thích", "Caption text size"),
            AppStrings.pick("cỡ chữ chú thích", "caption size"),
            AppStrings.pick("Cỡ chữ trong ô chú thích.", "Text size in the caption box."),
            DockSettings.DEFAULT_VIEWER_CAPTION_SIZE, 12, 32, "sp"
        ),
        SettingSpec(
            KEY_I_CARD_R,
            AppStrings.pick("Bo góc ô thông tin", "Details box corner radius"),
            AppStrings.pick("bo ô thông tin", "details corner"),
            AppStrings.pick("Độ bo góc của ô thông tin file.", "Corner radius of the file details box."),
            DockSettings.DEFAULT_VIEWER_INFO_CORNER_DP, 0, 45, "dp"
        ),
        SettingSpec(
            KEY_I_ROW_X,
            AppStrings.pick("Lề ngang trong ô thông tin", "Details box side padding"),
            AppStrings.pick("lề ngang ô", "side padding"),
            AppStrings.pick("Khoảng cách chữ tới mép trái, phải trong các ô.", "Space between the text and the left / right edge of the boxes."),
            DockSettings.DEFAULT_VIEWER_INFO_PAD_X_DP, 4, 40, "dp"
        ),
        SettingSpec(
            KEY_I_ROW_Y,
            AppStrings.pick("Lề dọc mỗi dòng thông tin", "Details row vertical padding"),
            AppStrings.pick("lề dọc dòng", "row padding"),
            AppStrings.pick("Khoảng cách trên và dưới của mỗi dòng trong ô thông tin.", "Space above and below each row of the details box."),
            DockSettings.DEFAULT_VIEWER_INFO_PAD_Y_DP, 4, 30, "dp"
        ),
        SettingSpec(
            KEY_I_SIZE1,
            AppStrings.pick("Cỡ chữ dòng chính", "Main line text size"),
            AppStrings.pick("cỡ chữ chính", "main size"),
            AppStrings.pick("Cỡ chữ ngày giờ, tên máy ảnh, ống kính.", "Text size of the date, camera and lens lines."),
            DockSettings.DEFAULT_VIEWER_INFO_SIZE1, 12, 28, "sp"
        ),
        SettingSpec(
            KEY_I_SIZE2,
            AppStrings.pick("Cỡ chữ dòng phụ (tên tệp)", "Secondary line size (file name)"),
            AppStrings.pick("cỡ chữ phụ", "secondary size"),
            AppStrings.pick("Cỡ chữ tên tệp màu xám.", "Text size of the gray file name."),
            DockSettings.DEFAULT_VIEWER_INFO_SIZE2, 10, 26, "sp"
        ),
        SettingSpec(
            KEY_I_WEIGHT,
            AppStrings.pick("Độ dày chữ dòng chính", "Main line text weight"),
            AppStrings.pick("dày chữ chính", "main weight"),
            AppStrings.pick("Độ dày chữ ngày giờ, tên máy ảnh, ống kính.", "Weight of the date, camera and lens text."),
            DockSettings.DEFAULT_VIEWER_INFO_WEIGHT, 100, 900, ""
        ),
        SettingSpec(
            KEY_I_BADGE,
            AppStrings.pick("Cỡ chữ ô định dạng", "Format badge text size"),
            AppStrings.pick("cỡ chữ định dạng", "badge size"),
            AppStrings.pick("Cỡ chữ của ô bo góc ghi định dạng tệp (JPEG...).", "Text size of the rounded file format badge (JPEG...)."),
            DockSettings.DEFAULT_VIEWER_INFO_BADGE_SIZE, 8, 24, "sp"
        ),
        SettingSpec(
            KEY_I_CLEAR,
            AppStrings.pick("Cỡ biểu tượng nút đóng (X)", "Close (X) icon size"),
            AppStrings.pick("cỡ nút X", "X icon"),
            AppStrings.pick("Cỡ biểu tượng X bên trong nút kính khi nhập chú thích.", "Size of the X icon inside its glass button while typing a caption."),
            DockSettings.DEFAULT_VIEWER_CLEAR_ICON_DP, 10, 48, "dp"
        ),
        SettingSpec(
            KEY_I_FILL_T,
            AppStrings.pick("Độ trong suốt nút fill màu", "Filled button transparency"),
            AppStrings.pick("trong suốt nút fill", "fill transparency"),
            AppStrings.pick("Độ trong suốt của nút kính có màu (nút tick xanh dương khi nhập chú thích). 0 là đặc, 100 là trong suốt hẳn.", "Transparency of the coloured glass button (the blue tick while typing a caption). 0 is solid, 100 fully clear."),
            DockSettings.DEFAULT_VIEWER_FILL_TRANSPARENCY, 0, 100, "%"
        ),
        SettingSpec(
            KEY_V_MID_GAP,
            AppStrings.pick("Khoảng cách các nút dưới", "Bottom buttons spacing"),
            AppStrings.pick("cách nút dưới", "button spacing"),
            AppStrings.pick("Khoảng cách giữa ba nút bên dưới trình xem ảnh (chia sẻ, cụm giữa, xóa). Luôn đều nhau.", "Space between the three bottom buttons (share, middle group, delete). Always equal."),
            DockSettings.DEFAULT_VIEWER_MID_GAP, 0, 60, "dp"
        ),
        SettingSpec(
            KEY_V_PREVIEW,
            AppStrings.pick("Độ phân giải ảnh xem trước", "Preview resolution"),
            AppStrings.pick("phân giải xem trước", "preview resolution"),
            AppStrings.pick("Cạnh dài (px) của ảnh trung gian hiện trong trình xem trước khi ảnh đầy đủ tải xong (khoảng 0,15 giây sau). Cao hơn thì nét hơn nhưng tải chậm hơn.", "Long side (px) of the in-between picture shown in the viewer before the full one has loaded (about 0.15 s later). Higher is sharper but slower."),
            DockSettings.DEFAULT_VIEWER_PREVIEW_PX, 256, 4096, "px"
        ),
        SettingSpec(
            KEY_V_TABS_W,
            AppStrings.pick("Chiều ngang thanh Ảnh / Bộ sưu tập", "Photos / Collections bar width"),
            AppStrings.pick("độ dài thanh ảnh bộ sưu tập", "photos collections bar width"),
            AppStrings.pick("Chiều ngang (dp) của thanh kính Ảnh / Bộ sưu tập trong trang Tìm kiếm, căn giữa màn hình. Bóng nổi bên trong rộng bằng một nửa thanh.", "Width (dp) of the Photos / Collections glass bar on the Search page, centred. The floating thumb inside is half of it."),
            DockSettings.DEFAULT_SEARCH_TABS_W, 120, 600, "dp"
        ),
        SettingSpec(
            KEY_V_TABS_H,
            AppStrings.pick("Chiều cao thanh Ảnh / Bộ sưu tập", "Photos / Collections bar height"),
            AppStrings.pick("chiều cao thanh ảnh bộ sưu tập", "photos collections bar height"),
            AppStrings.pick("Chiều cao (dp) của thanh kính Ảnh / Bộ sưu tập trong trang Tìm kiếm.", "Height (dp) of the Photos / Collections glass bar on the Search page."),
            DockSettings.DEFAULT_SEARCH_TABS_H, 28, 80, "dp"
        ),
        SettingSpec(
            KEY_V_ICON_OCR,
            AppStrings.pick("Cỡ biểu tượng nút nhận dạng chữ", "Text recognition icon size"),
            AppStrings.pick("cỡ icon nhận dạng chữ", "text scan icon size"),
            AppStrings.pick("Cỡ biểu tượng bên trong nút nhận dạng chữ trong trình xem ảnh.", "Size of the icon inside the text recognition button in the viewer."),
            DockSettings.DEFAULT_VIEWER_ICON_OCR, 10, 48, "dp"
        ),
        SettingSpec(
            KEY_SHARE_BG_SCALE,
            AppStrings.pick("Độ thu nhỏ trang phía sau bảng chia sẻ", "Page scale behind the share sheet"),
            AppStrings.pick("thu nhỏ trang sau", "page scale"),
            AppStrings.pick("Trang phía sau thu về còn bao nhiêu % khi bảng chia sẻ bật lên.", "How small the page behind shrinks to when the share sheet opens."),
            DockSettings.DEFAULT_SHARE_BG_SCALE, 70, 100, "%"
        ),
        SettingSpec(
            KEY_SHARE_BG_CORNER,
            AppStrings.pick("Bo góc trang phía sau (2 góc trên)", "Corner of the page behind (top two)"),
            AppStrings.pick("bo trang sau", "page corner"),
            AppStrings.pick("Độ bo của hai góc trên của trang phía sau khi thu nhỏ. Góc dưới giữ nguyên.", "Top corner radius of the shrunk page; the bottom corners stay square."),
            DockSettings.DEFAULT_SHARE_BG_CORNER, 0, 80, "dp"
        ),
        SettingSpec(
            KEY_SHARE_SHEET_CORNER,
            AppStrings.pick("Bo góc trên của bảng chia sẻ", "Share sheet top corners"),
            AppStrings.pick("bo bảng chia sẻ", "sheet corner"),
            AppStrings.pick("Độ bo hai góc trên của bảng chia sẻ.", "Top corner radius of the share sheet."),
            DockSettings.DEFAULT_SHARE_SHEET_CORNER, 0, 80, "dp"
        ),
        SettingSpec(
            KEY_SHARE_SHEET_H,
            AppStrings.pick("Chiều cao bảng chia sẻ", "Share sheet height"),
            AppStrings.pick("cao bảng chia sẻ", "sheet height"),
            AppStrings.pick("Chiều cao bảng so với màn hình.", "Sheet height as a share of the screen."),
            DockSettings.DEFAULT_SHARE_SHEET_H, 40, 100, "%"
        ),
        SettingSpec(
            KEY_SHARE_PAD,
            AppStrings.pick("Lề bảng chia sẻ", "Share sheet margin"),
            AppStrings.pick("lề bảng chia sẻ", "sheet margin"),
            AppStrings.pick("Khoảng cách từ nút đóng và ảnh đã chọn tới mép bảng, cũng là khoảng cách giữa dòng chữ và nút Tùy chọn.", "Distance of the close button and the picked photo from the sheet edge, and the gap between the title and Options."),
            DockSettings.DEFAULT_SHARE_PAD, 0, 60, "dp"
        ),
        SettingSpec(
            KEY_SHARE_BACK_PULL,
            AppStrings.pick("Độ trượt khi vuốt Back bảng chia sẻ", "Share sheet back-swipe pull"),
            AppStrings.pick("độ trượt Back", "back pull"),
            AppStrings.pick("Khi vuốt Back, cả bảng chia sẻ trượt xuống nhẹ theo ngón tay. Số này là phần chiều cao bảng nó trượt được khi vuốt hết cỡ. Thời lượng và đường cong khi thả tay chỉnh ở trang \"Đường cong từng animation\".", "While swiping back the whole sheet slides down with the finger. This is how much of its height it moves at a full swipe. Duration and curve on release are on the animation curves page."),
            DockSettings.DEFAULT_SHARE_BACK_PULL, 0, 60, "%"
        ),
        SettingSpec(
            KEY_SHARE_THUMB_R,
            AppStrings.pick("Bo góc ảnh đã chọn", "Picked photo corner"),
            AppStrings.pick("bo ảnh đã chọn", "photo corner"),
            AppStrings.pick("Độ bo góc của ảnh nhỏ ở góc trái bảng chia sẻ.", "Corner radius of the small photo at the top left of the sheet."),
            DockSettings.DEFAULT_SHARE_THUMB_R, 0, 60, "dp"
        ),
        SettingSpec(
            KEY_VIEWER_OCR_BTN,
            AppStrings.pick("Cỡ nút nhận dạng chữ", "Text recognition button size"),
            AppStrings.pick("cỡ nút nhận dạng chữ", "text scan button"),
            AppStrings.pick("Cỡ nút kính nhận dạng chữ trong trình xem ảnh.", "Size of the glass text recognition button in the viewer."),
            DockSettings.DEFAULT_VIEWER_OCR_BTN, 24, 80, "dp"
        ),
        SettingSpec(
            KEY_SHARE_TOP,
            AppStrings.pick("Độ dịch bảng chia sẻ xuống", "Share sheet offset down"),
            AppStrings.pick("dịch bảng xuống", "sheet offset"),
            AppStrings.pick("Bảng chia sẻ cách thanh trạng thái thêm bao nhiêu dp.", "How far below the status bar the share sheet starts."),
            DockSettings.DEFAULT_SHARE_TOP, 0, 300, "dp"
        ),
        SettingSpec(
            KEY_SHARE_CLOSE_ICON,
            AppStrings.pick("Cỡ biểu tượng nút đóng chia sẻ", "Share close icon size"),
            AppStrings.pick("icon nút đóng", "close icon"),
            AppStrings.pick("Cỡ dấu X bên trong nút đóng của bảng chia sẻ.", "Size of the X inside the share sheet close button."),
            DockSettings.DEFAULT_SHARE_CLOSE_ICON, 8, 48, "dp"
        ),
        SettingSpec(
            KEY_SHARE_OPT_H,
            AppStrings.pick("Chiều cao nút Tùy chọn", "Options button height"),
            AppStrings.pick("cao nút Tùy chọn", "options height"),
            AppStrings.pick("Chiều cao nút kính Tùy chọn.", "Height of the glass Options button."),
            DockSettings.DEFAULT_SHARE_OPT_H, 24, 64, "dp"
        ),
        SettingSpec(
            KEY_SHARE_IMG_H,
            AppStrings.pick("Chiều cao các ảnh lớn trong bảng chia sẻ", "Big photo height"),
            AppStrings.pick("cao ảnh lớn", "photo height"),
            AppStrings.pick("Mọi ảnh lớn cao bằng nhau, chỉ chiều rộng đổi theo tỉ lệ ảnh.", "All big photos are this tall; only the width follows each photo."),
            DockSettings.DEFAULT_SHARE_IMG_H, 120, 600, "dp"
        ),
        SettingSpec(
            KEY_SHARE_IMG_GAP,
            AppStrings.pick("Khoảng cách giữa các ảnh lớn", "Gap between big photos"),
            AppStrings.pick("cách ảnh lớn", "photo gap"),
            AppStrings.pick("Khoảng cách giữa hai ảnh lớn cạnh nhau.", "Space between neighbouring big photos."),
            DockSettings.DEFAULT_SHARE_IMG_GAP, 0, 40, "dp"
        ),
        SettingSpec(
            KEY_SHARE_APP_ICON,
            AppStrings.pick("Cỡ biểu tượng ứng dụng chia sẻ", "Share app icon size"),
            AppStrings.pick("cỡ app chia sẻ", "share app size"),
            AppStrings.pick("Cạnh của biểu tượng mỗi ứng dụng trong hàng chia sẻ.", "Side of each app icon in the share row."),
            DockSettings.DEFAULT_SHARE_APP_ICON, 36, 96, "dp"
        ),
        SettingSpec(
            KEY_SHARE_APP_GAP,
            AppStrings.pick("Khoảng cách giữa các ứng dụng", "Gap between share apps"),
            AppStrings.pick("cách app chia sẻ", "share app gap"),
            AppStrings.pick("Khoảng trống giữa hai ứng dụng cạnh nhau.", "Space between neighbouring apps."),
            DockSettings.DEFAULT_SHARE_APP_GAP, 0, 40, "dp"
        ),
        SettingSpec(
            KEY_SHARE_APP_TOP,
            AppStrings.pick("Khoảng cách từ ảnh lớn tới hàng ứng dụng", "Gap from big photos to the apps"),
            AppStrings.pick("cách xuống app", "apps below photos"),
            AppStrings.pick("Khoảng trống giữa hàng ảnh lớn và hàng ứng dụng chia sẻ.", "Space between the big photos and the app row."),
            DockSettings.DEFAULT_SHARE_APP_TOP, 0, 60, "dp"
        ),
        SettingSpec(
            KEY_SHARE_APP_LABEL,
            AppStrings.pick("Cỡ chữ tên ứng dụng chia sẻ", "Share app name size"),
            AppStrings.pick("cỡ tên app", "app name size"),
            AppStrings.pick("Cỡ chữ tên dưới biểu tượng ứng dụng.", "Text size of the name under each app icon."),
            DockSettings.DEFAULT_SHARE_APP_LABEL, 8, 18, "sp"
        ),
        SettingSpec(
            KEY_SHARE_APP_CORNER,
            AppStrings.pick("Bo góc biểu tượng ứng dụng chia sẻ", "Share app icon corner"),
            AppStrings.pick("bo app chia sẻ", "app icon corner"),
            AppStrings.pick("Độ bo góc theo phần trăm cạnh biểu tượng. Khoảng 22% giống iPhone, 50% là hình tròn.", "Corner as a share of the icon side. About 22% looks like iPhone, 50% is a circle."),
            DockSettings.DEFAULT_SHARE_APP_CORNER, 0, 50, "%"
        ),
        SettingSpec(
            KEY_SHARE_LABEL_WEIGHT,
            AppStrings.pick("Độ dày chữ tên ứng dụng và tác vụ", "App and action name weight"),
            AppStrings.pick("độ dày tên app", "độ dày tên app"),
            AppStrings.pick("Độ dày chữ tên dưới biểu tượng ứng dụng, tác vụ và chữ trong thẻ tùy chọn của bảng chia sẻ.", "Weight of the names under the app and action icons and of the text in the options card."),
            DockSettings.DEFAULT_SHARE_LABEL_WEIGHT, 100, 900, ""
        ),
        SettingSpec(
            KEY_SHARE_LABEL_LIGHT,
            AppStrings.pick("Độ sáng chữ tên (giao diện sáng)", "Name text brightness (light theme)"),
            AppStrings.pick("sáng chữ tên", "sáng chữ tên"),
            AppStrings.pick("0% là đen tuyền, tăng lên thì chữ xám dần. Giao diện tối luôn là chữ trắng.", "0% is pure black; higher makes the text greyer. The dark theme is always white."),
            DockSettings.DEFAULT_SHARE_LABEL_LIGHT, 0, 60, "%"
        ),
        SettingSpec(
            KEY_SHARE_DIV_THICK,
            AppStrings.pick("Độ dày thanh ngăn ngang", "Divider thickness"),
            AppStrings.pick("dày thanh ngăn", "dày thanh ngăn"),
            AppStrings.pick("Độ dày các thanh ngăn mỏng trong bảng chia sẻ, tính bằng điểm ảnh.", "Thickness of the thin dividers in the share sheet, in pixels."),
            DockSettings.DEFAULT_SHARE_DIV_THICK, 1, 8, "px"
        ),
        SettingSpec(
            KEY_SHARE_ROW_GAP,
            AppStrings.pick("Khoảng cách quanh thanh ngăn", "Space around the dividers"),
            AppStrings.pick("cách thanh ngăn", "cách thanh ngăn"),
            AppStrings.pick("Khoảng trống trên và dưới mỗi thanh ngăn, tức khoảng cách giữa hàng ứng dụng và hàng tác vụ.", "Space above and below each divider, i.e. between the app row and the action row."),
            DockSettings.DEFAULT_SHARE_ROW_GAP, 0, 60, "dp"
        ),
        SettingSpec(
            "sheetbar_start",
            AppStrings.pick("Thanh trên hiện sau khi trườn lên", "Top bar shows after sliding under"),
            AppStrings.pick("Thanh trên hiện sau khi trườn lên", "Top bar shows after sliding under"),
            AppStrings.pick("Tính theo % chiều cao thanh.", "In % of the bar height."),
            com.kyant.backdrop.catalog.SheetBar.DEFAULT_START, 0, 100, "%"
        ),
        SettingSpec(
            "sheetbar_line_r",
            AppStrings.pick("Đỏ (R) — đường ngăn", "Red (R) — divider line"),
            AppStrings.pick("Đỏ (R) — đường ngăn", "Red (R) — divider line"),
            AppStrings.pick("0 đến 255.", "0 to 255."),
            com.kyant.backdrop.catalog.SheetBar.DEFAULT_LINE_GREY, 0, 255, ""
        ),
        SettingSpec(
            "sheetbar_line_g",
            AppStrings.pick("Xanh lá (G) — đường ngăn", "Green (G) — divider line"),
            AppStrings.pick("Xanh lá (G) — đường ngăn", "Green (G) — divider line"),
            AppStrings.pick("0 đến 255.", "0 to 255."),
            com.kyant.backdrop.catalog.SheetBar.DEFAULT_LINE_GREY, 0, 255, ""
        ),
        SettingSpec(
            "sheetbar_line_b",
            AppStrings.pick("Xanh dương (B) — đường ngăn", "Blue (B) — divider line"),
            AppStrings.pick("Xanh dương (B) — đường ngăn", "Blue (B) — divider line"),
            AppStrings.pick("0 đến 255.", "0 to 255."),
            com.kyant.backdrop.catalog.SheetBar.DEFAULT_LINE_GREY, 0, 255, ""
        ),
        SettingSpec(
            "sheetbar_line_a",
            AppStrings.pick("Độ đặc (A) — đường ngăn", "Opacity (A) — divider line"),
            AppStrings.pick("Độ đặc (A) — đường ngăn", "Opacity (A) — divider line"),
            AppStrings.pick("0% là ẩn đường ngăn.", "0% hides the line."),
            com.kyant.backdrop.catalog.SheetBar.DEFAULT_LINE_A, 0, 100, "%"
        ),
        SettingSpec(
            "sheetbar_blur",
            AppStrings.pick("Độ mờ thanh trên của các bảng", "Blur of the sheets' top bar"),
            AppStrings.pick("mờ thanh bảng", "sheet bar blur"),
            AppStrings.pick("Áp dụng cho bảng chia sẻ và các trang trong bảng tài khoản khi cuộn.", "For the share sheet and the pages of the account sheet, once scrolled."),
            com.kyant.backdrop.catalog.SheetBar.DEFAULT_BLUR, 0, 60, "dp"
        ),
        SettingSpec(
            "sheetbar_tint",
            AppStrings.pick("Độ đục thanh trên khi đã cuộn", "How solid the top bar is once scrolled"),
            AppStrings.pick("đục thanh bảng", "sheet bar tint"),
            AppStrings.pick("100% là đặc hẳn, càng nhỏ càng thấy rõ nội dung mờ phía sau.", "100% is solid; lower shows more of the blurred content."),
            com.kyant.backdrop.catalog.SheetBar.DEFAULT_TINT, 0, 100, "%"
        ),
        SettingSpec(
            KEY_SHARE_OPT_TOP,
            AppStrings.pick("Độ nhô lên / xuống của bảng Tùy chọn chia sẻ (thấp hơn bảng chia sẻ)", "Share Options sheet height (below the share sheet)"),
            AppStrings.pick("bảng tùy chọn thấp hơn", "options sheet offset"),
            AppStrings.pick("Bảng Tùy chọn chia sẻ (mở từ nút Tùy chọn) bắt đầu thấp hơn đỉnh bảng chia sẻ bao nhiêu dp, để lộ bảng chia sẻ phía sau.", "How far below the top of the share sheet the Share Options sheet starts, so the share sheet shows above it."),
            DockSettings.DEFAULT_SHARE_OPT_TOP, 0, 160, "dp"
        ),
        SettingSpec(
            KEY_SHARE_OPT_BACK_SCALE,
            AppStrings.pick("Bảng chia sẻ thu nhỏ khi mở Tùy chọn", "Share sheet scale behind Options"),
            AppStrings.pick("thu nhỏ bảng chia sẻ", "sheet scale"),
            AppStrings.pick("Bảng chia sẻ thu nhỏ còn bao nhiêu phần trăm khi bảng Tùy chọn chia sẻ nhô lên đè lên nó.", "How much the share sheet shrinks while the Share Options sheet rises over it."),
            DockSettings.DEFAULT_SHARE_OPT_BACK_SCALE, 80, 100, "%"
        ),
        SettingSpec(
            KEY_SHARE_OPT_DIM,
            AppStrings.pick("Độ tối phía sau bảng Tùy chọn chia sẻ", "Dim behind the Share Options sheet"),
            AppStrings.pick("độ tối phía sau", "dim behind"),
            AppStrings.pick("Độ tối của lớp phủ phía sau bảng Tùy chọn chia sẻ (mở từ bảng chia sẻ).", "How dark the veil behind the Share Options sheet is."),
            DockSettings.DEFAULT_SHARE_OPT_DIM, 0, 70, "%"
        ),
        SettingSpec(
            KEY_SHARE_CARD_CORNER,
            AppStrings.pick("Bo góc thẻ tùy chọn", "Options card corner"),
            AppStrings.pick("bo thẻ tùy chọn", "bo thẻ tùy chọn"),
            AppStrings.pick("Độ bo góc của thẻ chứa các tùy chọn như Dùng làm hình nền.", "Corner of the card holding options like Use as Wallpaper."),
            DockSettings.DEFAULT_SHARE_CARD_CORNER, 0, 40, "dp"
        ),
        SettingSpec(
            KEY_V_MID_W,
            AppStrings.pick("Độ dài thanh kính cụm giữa", "Middle glass bar length"),
            AppStrings.pick("dài cụm giữa", "middle length"),
            AppStrings.pick("Độ dài thanh kính chứa tim, thông tin, điều chỉnh. 0 là tự giãn lấp chỗ còn lại.", "Length of the glass bar holding heart, info, adjust. 0 stretches to fill the rest."),
            DockSettings.DEFAULT_VIEWER_MID_W, 0, 400, "dp"
        ),
        SettingSpec(
            KEY_V_MID_H,
            AppStrings.pick("Kích cỡ (cao) thanh kính cụm giữa", "Middle glass bar height"),
            AppStrings.pick("cao cụm giữa", "middle height"),
            AppStrings.pick("Chiều cao thanh kính cụm giữa. 0 là bằng cỡ nút kính.", "Height of the middle glass bar. 0 is the same as the glass button size."),
            DockSettings.DEFAULT_VIEWER_MID_H, 0, 120, "dp"
        ),
        SettingSpec(
            KEY_V_PLAY_SHIFT,
            AppStrings.pick("Lệch ngang nút phát / tạm dừng", "Play / pause icon shift"),
            AppStrings.pick("lệch nút phát", "icon shift"),
            AppStrings.pick("Dịch biểu tượng phát và tạm dừng ngang (dương = sang phải, âm = sang trái). Dùng chung cho cả hai.", "Moves the play and pause icons sideways (positive = right). Shared by both."),
            DockSettings.DEFAULT_VIEWER_PLAY_SHIFT_DP, -20, 20, "dp"
        ),
        SettingSpec(
            KEY_V_BAR_FILL,
            AppStrings.pick("Độ đậm thanh thời lượng", "Scrub bar fill strength"),
            AppStrings.pick("đậm thanh", "bar fill"),
            AppStrings.pick("Phần đã chạy của thanh: thấp thì xám nhạt, 100% là đen/trắng tuyền.", "The played part of the bar: lower is greyer, 100% is pure black / white."),
            DockSettings.DEFAULT_VIEWER_BAR_FILL_PERCENT, 10, 100, "%"
        ),
        SettingSpec(
            KEY_V_HAPTIC_MS,
            AppStrings.pick("Thời lượng rung", "Vibration length"),
            AppStrings.pick("thời lượng rung", "vibration length"),
            AppStrings.pick("Ngắn hơn thì rung nhẹ và gọn hơn (mọi chỗ trong app).", "Shorter feels lighter and crisper (everywhere in the app)."),
            DockSettings.DEFAULT_HAPTIC_DURATION_MS, 1, 40, "ms"
        ),
        SettingSpec(
            KEY_V_DOCK_LIGHT,
            AppStrings.pick("Độ sáng thanh dock (giao diện sáng)", "Dock brightness (light theme)"),
            AppStrings.pick("sáng dock sáng", "dock light"),
            AppStrings.pick("Độ sáng màu nền thanh dock ở giao diện sáng (0 = đen, 100 = trắng). Độ trong suốt và độ mờ chỉnh ở các mục bên cạnh.", "Dock background brightness in the light theme (0 = black, 100 = white)."),
            DockSettings.DEFAULT_DOCK_LIGHT_LEVEL, 0, 100, "%"
        ),
        SettingSpec(
            KEY_V_DOCK_DARK,
            AppStrings.pick("Độ sáng thanh dock (giao diện tối)", "Dock brightness (dark theme)"),
            AppStrings.pick("sáng dock tối", "dock dark"),
            AppStrings.pick("Độ sáng màu nền thanh dock ở giao diện tối, và khi ảnh trượt phía sau dock ở giao diện sáng.", "Dock background brightness in the dark theme, and when photos pass behind it in the light theme."),
            DockSettings.DEFAULT_DOCK_DARK_LEVEL, 0, 100, "%"
        ),
        SettingSpec(
            KEY_HIDE_LIVE_VIDEO,
            AppStrings.pick("Ẩn video của Live Photo khỏi lưới", "Hide Live Photo clips from the grid"),
            AppStrings.pick("ẩn video live", "hide live clips"),
            AppStrings.pick("Ảnh Live Photo của iPhone gồm một ảnh và một video .MOV cùng tên. Bật để chỉ hiện ảnh, video đó vẫn phát khi giữ ảnh. Có tác dụng sau khi mở lại ứng dụng.", "An iPhone Live Photo is a picture plus a .MOV of the same name. On: only the picture shows, the clip still plays when you hold it. Takes effect after the app is reopened."),
            DockSettings.DEFAULT_HIDE_LIVE_VIDEO, 0, 1, ""
        ),
        SettingSpec(
            KEY_THUMB_BLACK,
            AppStrings.pick("Viên kính nổi màu đen", "Black floating glass"),
            AppStrings.pick("kính nổi đen", "black thumb"),
            AppStrings.pick("Bật để viên kính nổi trên dock (tab đang chọn) và trên thanh Ảnh / Bộ sưu tập trong Tìm kiếm có màu đen (kiểu iOS 27). Giữ độ trong suốt khi ảnh trượt phía sau.", "Turn on to make the floating glass on the dock (selected tab) and on the Photos / Collections slider in Search black (the iOS 27 look). It stays see-through when photos slide behind."),
            DockSettings.DEFAULT_THUMB_BLACK, 0, 1, ""
        ),
        SettingSpec(
            KEY_THUMB_BLACK_ALPHA,
            AppStrings.pick("Độ đậm viên kính đen", "Black thumb opacity"),
            AppStrings.pick("đậm kính đen", "black thumb opacity"),
            AppStrings.pick("100% = đen tuyền, thấp hơn thì nhìn xuyên qua được ảnh phía sau.", "100% = solid black, lower lets the photos behind show through."),
            DockSettings.DEFAULT_THUMB_BLACK_ALPHA, 0, 100, "%"
        ),
        SettingSpec(
            KEY_THUMB_BLACK_DARK,
            AppStrings.pick("Độ tối nền xuyên qua kính đen", "Darkening behind the black glass"),
            AppStrings.pick("tối nền kính đen", "black glass darkening"),
            AppStrings.pick("Làm tối hình nhìn xuyên qua viên kính đen trước khi phủ đen, để nó ra đen tuyền mà vẫn còn chút trong suốt. 0 = không làm tối.", "Darkens what is seen through the black glass before the black is laid on, so it reads as true black yet keeps a little see-through. 0 = no darkening."),
            DockSettings.DEFAULT_THUMB_BLACK_DARK, 0, 100, "%"
        ),
        SettingSpec(
            KEY_ACCOUNT_GAP,
            AppStrings.pick("Khoảng cách giữa các phần (bảng tài khoản)", "Gap between sections (account sheet)"),
            AppStrings.pick("khoảng cách phần", "section gap"),
            AppStrings.pick("Khoảng cách trước chữ Cài đặt ứng dụng và trước nút Cài đặt Ảnh.", "Gap before App Settings and before the Photos Settings button."),
            DockSettings.DEFAULT_ACCOUNT_GAP, 12, 80, "dp"
        ),
        SettingSpec(
            KEY_ACCOUNT_BACK_RESIST,
            AppStrings.pick("Lực cản khi vuốt Back (bảng tài khoản)", "Back swipe resistance (account sheet)"),
            AppStrings.pick("lực cản Back", "back resistance"),
            AppStrings.pick("Vuốt Back từ mép màn hình thì bảng trượt xuống theo ngón tay. Lực cản càng lớn thì bảng đi xuống càng ít. 0 = đi xa nhất.", "Swiping back from the edge pulls the sheet down with the finger. More resistance means it moves less. 0 = moves the most."),
            DockSettings.DEFAULT_ACCOUNT_BACK_RESIST, 0, 90, "%"
        ),
        SettingSpec(
            KEY_ACCOUNT_BOUNCE,
            AppStrings.pick("Độ nảy khi vuốt quay lại (các trang trong bảng tài khoản)", "Bounce when swiping back (account sheet pages)"),
            AppStrings.pick("độ nảy", "bounce"),
            AppStrings.pick("Khi quay lại bằng cách vuốt tay, trang nảy thêm bao nhiêu. Vuốt càng nhanh càng nảy. 0 = không nảy.", "How much the page bounces when you swipe back by hand. The faster the swipe, the more it bounces. 0 = none."),
            DockSettings.DEFAULT_ACCOUNT_BOUNCE, 0, 400, "%"
        ),
        SettingSpec(
            KEY_ACCOUNT_SWIPE_STIFF,
            AppStrings.pick("Độ cứng lò xo khi vuốt quay lại", "Spring stiffness when swiping back"),
            AppStrings.pick("độ cứng vuốt", "swipe stiffness"),
            AppStrings.pick("Lò xo của animation vuốt quay lại: càng lớn thì trang về càng nhanh.", "The spring of the swipe-back animation: higher = the page returns faster."),
            DockSettings.DEFAULT_ACCOUNT_SWIPE_STIFF, 30, 2500, ""
        ),
        SettingSpec(
            KEY_ACCOUNT_PAGE_DIM,
            AppStrings.pick("Độ tối của trang phía trước", "Dim of the page underneath"),
            AppStrings.pick("độ tối trang trước", "page dim"),
            AppStrings.pick("Trang phía trước tối đi bao nhiêu khi trang mới trượt đè lên (và sáng lại khi vuốt quay lại).", "How dark the previous page gets while the next one slides over it."),
            DockSettings.DEFAULT_ACCOUNT_PAGE_DIM, 0, 60, "%"
        ),
        SettingSpec(
            KEY_ACCOUNT_CORNER,
            AppStrings.pick("Bo góc bảng tài khoản (cả trên lẫn dưới)", "Account sheet corners (top and bottom)"),
            AppStrings.pick("bo góc bảng", "sheet corners"),
            AppStrings.pick("Độ bo của cả bốn góc bảng tài khoản và các trang trong đó.", "Radius of all four corners of the account sheet and its pages."),
            DockSettings.DEFAULT_ACCOUNT_CORNER, 0, 80, "dp"
        ),
        SettingSpec(
            KEY_OPT_DESC_WEIGHT,
            AppStrings.pick("Độ đậm chữ mô tả (Tùy chọn chia sẻ)", "Description weight (Share Options)"),
            AppStrings.pick("độ đậm mô tả", "description weight"),
            AppStrings.pick("Độ đậm của dòng mô tả nhỏ dưới mỗi mục.", "Weight of the small description under each section."),
            DockSettings.DEFAULT_OPT_DESC_WEIGHT, 100, 900, ""
        ),
        SettingSpec(
            KEY_OPT_DESC_SIZE,
            AppStrings.pick("Cỡ chữ mô tả (Tùy chọn chia sẻ)", "Description size (Share Options)"),
            AppStrings.pick("cỡ mô tả", "description size"),
            AppStrings.pick("Cỡ chữ của dòng mô tả nhỏ dưới mỗi mục.", "Text size of the small description under each section."),
            DockSettings.DEFAULT_OPT_DESC_SIZE, 10, 24, "sp"
        ),
        SettingSpec(
            KEY_DEBUG_CLOSE_NOTE,
            AppStrings.pick("Thông báo khi đóng trình xem ảnh", "Note when the photo viewer closes"),
            AppStrings.pick("thông báo đóng", "close note"),
            AppStrings.pick("Bật để hiện một thông báo nhỏ mỗi lần trình xem ảnh đóng, kèm lý do. Dùng để tìm lỗi.", "Turn on to show a small note each time the photo viewer closes, with the reason. For finding bugs."),
            DockSettings.DEFAULT_DEBUG_CLOSE_NOTE, 0, 1, ""
        ),
        SettingSpec(
            KEY_TOUCH_DOTS,
            AppStrings.pick("Chấm đỏ theo ngón tay", "Red dot under each finger"),
            AppStrings.pick("chấm đỏ", "red dot"),
            AppStrings.pick("Bật để hiện một chấm tròn đỏ chạy theo mỗi ngón tay chạm trên màn hình (thay cho mục hiện thao tác chạm trong cài đặt nhà phát triển).", "Turn on to show a red dot that follows every finger on the screen (instead of the developer option)."),
            DockSettings.DEFAULT_TOUCH_DOTS, 0, 1, ""
        ),
        SettingSpec(
            KEY_V_TIME_INSET,
            AppStrings.pick("Thời gian tua: lệch vào trong (trái/phải)", "Scrub times: inset from the sides"),
            AppStrings.pick("lệch trái phải", "side inset"),
            AppStrings.pick("Đẩy hai số thời gian vào trong từ hai mép (số bên trái sang phải, số bên phải sang trái).", "Moves the two times inward from the edges."),
            DockSettings.DEFAULT_VIEWER_TIME_INSET_DP, 0, 60, "dp"
        ),
        SettingSpec(
            KEY_V_TIME_Y,
            AppStrings.pick("Thời gian tua: lệch trên/dưới", "Scrub times: vertical shift"),
            AppStrings.pick("lệch trên dưới", "vertical shift"),
            AppStrings.pick("Dương = xuống, âm = lên.", "Positive = down, negative = up."),
            DockSettings.DEFAULT_VIEWER_TIME_OFFSET_Y_DP, -20, 20, "dp"
        ),
        SettingSpec(
            KEY_V_BAR_THICK,
            AppStrings.pick("Độ dày thanh thời lượng", "Scrub bar thickness"),
            AppStrings.pick("dày thanh", "bar thickness"),
            AppStrings.pick("Độ dày thanh xám khi bình thường.", "Thickness of the bar at rest."),
            DockSettings.DEFAULT_VIEWER_BAR_THICK_DP, 2, 16, "dp"
        ),
        SettingSpec(
            KEY_V_BAR_THICK_SCRUB,
            AppStrings.pick("Độ dày thanh khi tua", "Scrub bar thickness while scrubbing"),
            AppStrings.pick("dày khi tua", "scrub thickness"),
            AppStrings.pick("Độ dày thanh xám lúc đang kéo tua.", "Thickness while scrubbing."),
            DockSettings.DEFAULT_VIEWER_BAR_THICK_SCRUB_DP, 2, 24, "dp"
        ),
        SettingSpec(
            KEY_V_STRIP_CENTER,
            AppStrings.pick("Căn ảnh nhỏ hiện tại ra giữa", "Centre the front thumbnail"),
            AppStrings.pick("căn giữa", "centre"),
            AppStrings.pick("Bật: khi thả tay dải ảnh nhỏ tự trượt nhẹ để ảnh đang xem nằm chính giữa.", "On: after a drag the strip eases so the front photo sits in the middle."),
            DockSettings.DEFAULT_VIEWER_STRIP_CENTER, 0, 1, ""
        ),
        SettingSpec(
            KEY_V_HAPTIC_DND,
            AppStrings.pick("Rung khi ảnh thành kéo thả", "Haptic when the photo becomes draggable"),
            AppStrings.pick("rung kéo thả", "drag haptic"),
            AppStrings.pick("Một cái rung khi ảnh được nhấc ra khỏi lưới để kéo sang app khác (0 = tắt).", "One tick when the photo lifts out to be dragged to another app (0 = off)."),
            DockSettings.DEFAULT_VIEWER_HAPTIC_DND_PERCENT, 0, 100, "%"
        ),
        SettingSpec(
            KEY_HOLD_MENU_BLUR,
            AppStrings.pick("Độ mờ bảng tùy chọn", "Menu blur"),
            AppStrings.pick("mờ bảng", "menu blur"),
            AppStrings.pick("Làm mờ phần nằm sau bảng tùy chọn khi ấn giữ ảnh.", "Blur behind the menu under a held photo."),
            DockSettings.DEFAULT_HOLD_MENU_BLUR_V, 0, 40, "dp"
        ),
        SettingSpec(
            KEY_HOLD_MENU_LIGHT,
            AppStrings.pick("Độ sáng nền bảng (giao diện sáng)", "Menu brightness (light theme)"),
            AppStrings.pick("sáng bảng (sáng)", "menu light"),
            AppStrings.pick("0 = đen, 100 = trắng.", "0 = black, 100 = white."),
            DockSettings.DEFAULT_HOLD_MENU_LIGHT_V, 0, 100, "%"
        ),
        SettingSpec(
            KEY_HOLD_MENU_DARK,
            AppStrings.pick("Độ sáng nền bảng (giao diện tối)", "Menu brightness (dark theme)"),
            AppStrings.pick("sáng bảng (tối)", "menu dark"),
            AppStrings.pick("0 = đen, 100 = trắng.", "0 = black, 100 = white."),
            DockSettings.DEFAULT_HOLD_MENU_DARK_V, 0, 100, "%"
        ),
        SettingSpec(
            KEY_HOLD_DRAG_RESIST,
            AppStrings.pick("Độ nhẹ khi kéo ảnh đang giữ", "Drag lightness of a held photo"),
            AppStrings.pick("nhẹ khi kéo", "drag lightness"),
            AppStrings.pick("Ảnh đi theo tay bao nhiêu khi kéo (càng thấp lực cản càng nặng, ở mọi hướng).", "How much the photo follows the finger (lower = heavier resistance, in every direction)."),
            DockSettings.DEFAULT_HOLD_DRAG_RESIST_V, 10, 100, "%"
        ),
        SettingSpec(
            KEY_HOLD_DRAG_SPEED,
            AppStrings.pick("Tốc độ kéo để thả ảnh ra ngoài", "Speed that starts drag and drop"),
            AppStrings.pick("tốc độ thả", "drop speed"),
            AppStrings.pick("Kéo nhanh hơn mức này thì ảnh thành kéo thả (drag & drop) sang app khác, bảng và nền tối biến mất.", "Dragging faster than this turns the photo into a system drag and drop; the menu and dimming vanish."),
            DockSettings.DEFAULT_HOLD_DRAG_SPEED_V, 300, 6000, "dp/s"
        ),
        SettingSpec(
            KEY_HOLD_MENU_HL,
            AppStrings.pick("Viền sáng bảng tùy chọn", "Menu rim light"),
            AppStrings.pick("viền sáng bảng", "menu rim"),
            AppStrings.pick("Độ sáng viền kính của bảng tùy chọn.", "Brightness of the menu's glass rim."),
            DockSettings.DEFAULT_HOLD_MENU_HL_V, 0, 200, "%"
        ),
        SettingSpec(
            KEY_HOLD_MENU_REFRACT,
            AppStrings.pick("Khúc xạ bảng tùy chọn", "Menu refraction"),
            AppStrings.pick("khúc xạ bảng", "menu refraction"),
            AppStrings.pick("Độ cong ánh sáng ở rìa bảng.", "How much the menu's edge bends light."),
            DockSettings.DEFAULT_HOLD_MENU_REFRACT_V, 0, 200, "%"
        ),
        SettingSpec(
            KEY_HOLD_RET_MS,
            AppStrings.pick("Thời gian ảnh quay về sau kéo thả", "Return time after drag and drop"),
            AppStrings.pick("thời gian quay về", "return time"),
            AppStrings.pick("Sau khi thả tay (kéo thả xong), ảnh bay về đúng chỗ cũ trong thời gian này.", "After the drop, the photo flies back to its place over this time."),
            DockSettings.DEFAULT_HOLD_RET_MS_V, 100, 1500, "ms"
        ),
        SettingSpec(
            KEY_HOLD_RET_X1,
            AppStrings.pick("Đường cong quay về: x1", "Return curve: x1"),
            AppStrings.pick("x1", "x1"),
            AppStrings.pick("Đường cong quay về: x1", "Return curve: x1"),
            DockSettings.DEFAULT_HOLD_RET_X1_V, 0, 100, ""
        ),
        SettingSpec(
            KEY_HOLD_RET_Y1,
            AppStrings.pick("Đường cong quay về: y1", "Return curve: y1"),
            AppStrings.pick("y1", "y1"),
            AppStrings.pick("Đường cong quay về: y1", "Return curve: y1"),
            DockSettings.DEFAULT_HOLD_RET_Y1_V, 0, 100, ""
        ),
        SettingSpec(
            KEY_HOLD_RET_X2,
            AppStrings.pick("Đường cong quay về: x2", "Return curve: x2"),
            AppStrings.pick("x2", "x2"),
            AppStrings.pick("Đường cong quay về: x2", "Return curve: x2"),
            DockSettings.DEFAULT_HOLD_RET_X2_V, 0, 100, ""
        ),
        SettingSpec(
            KEY_HOLD_RET_Y2,
            AppStrings.pick("Đường cong quay về: y2", "Return curve: y2"),
            AppStrings.pick("y2", "y2"),
            AppStrings.pick("Đường cong quay về: y2", "Return curve: y2"),
            DockSettings.DEFAULT_HOLD_RET_Y2_V, 0, 100, ""
        ),
        SettingSpec(
            KEY_TAB_FADE,
            AppStrings.pick("Độ trong suốt chữ xanh khi có ảnh phía sau dock", "Blue label transparency over photos"),
            AppStrings.pick("trong suốt chữ xanh", "tab fade"),
            AppStrings.pick("Chữ/icon xanh của tab đang chọn trên thanh dock, lúc có ảnh trượt phía sau. 0% = đặc hẳn, 20% = như cũ.", "The blue label/icon of the selected dock tab while photos pass behind. 0% = solid, 20% = as before."),
            DockSettings.DEFAULT_TAB_FADE_PERCENT, 0, 60, "%"
        ),
        SettingSpec(
            KEY_TAB_LIFT,
            AppStrings.pick("Độ sáng chữ xanh khi có ảnh phía sau dock", "Blue label brightness over photos"),
            AppStrings.pick("sáng chữ xanh", "tab lift"),
            AppStrings.pick("Pha thêm màu trắng vào chữ/icon xanh cùng lúc đó cho sáng hơn. 0% = giữ màu xanh gốc.", "Mixes some white into the blue at the same time to make it brighter. 0% = the original blue."),
            DockSettings.DEFAULT_TAB_LIFT_PERCENT, 0, 60, "%"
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
            KEY_DOCK_HL_BRIGHTNESS,
            AppStrings.pick("Độ sáng viền sáng – thanh dock", "Rim light brightness – Dock"),
            AppStrings.pick("độ sáng dock", "dock bright"),
            AppStrings.pick("100% = như hiện tại, giảm xuống nếu thấy trắng quá. 0 = tắt viền sáng.", "100% = current look, lower it if it looks too white. 0 = no rim light."),
            DockSettings.DEFAULT_HIGHLIGHT_BRIGHTNESS, 0, 100, "%"
        ),
        SettingSpec(
            KEY_DOCK_DARK_RIM,
            AppStrings.pick("Độ đen viền đen – thanh dock", "Dark rim strength – Dock"),
            AppStrings.pick("viền đen dock", "dock dark rim"),
            AppStrings.pick("Viền đen ở hai cạnh trái và phải (góc 180°). 0 = tắt. Máy Android 12 trở xuống không có viền đen.", "Dark rim on the left and right edges (180°). 0 = off. Not shown on Android 12 and below."),
            DockSettings.DEFAULT_DOCK_DARK_RIM, 0, 100, "%"
        ),
        SettingSpec(
            KEY_BTN_DARK_RIM,
            AppStrings.pick("Độ đen viền đen – nút kính", "Dark rim strength – Glass buttons"),
            AppStrings.pick("viền đen nút", "btn dark rim"),
            AppStrings.pick("Viền đen ở hai cạnh trái và phải của nút tìm kiếm, nút cạnh tiêu đề, nút trong trình xem, bảng chia sẻ và bảng ấn giữ. 0 = tắt.", "Dark rim on the left and right edges of the search button, title buttons, viewer buttons, share sheet and hold menu. 0 = off."),
            DockSettings.DEFAULT_BTN_DARK_RIM, 0, 100, "%"
        ),
        SettingSpec(
            KEY_GLASS_SHADOW,
            AppStrings.pick("Độ đậm bóng kính", "Glass shadow strength"),
            AppStrings.pick("bóng kính", "glass shadow"),
            AppStrings.pick("Bóng mờ quanh mọi Liquid Glass. 0 = không bóng (kiểu iOS 27). Áp dụng khi mở lại app.", "Soft shadow around every Liquid Glass. 0 = none (the iOS 27 look). Applies after reopening the app."),
            DockSettings.DEFAULT_GLASS_SHADOW, 0, 100, "%"
        ),
        SettingSpec(
            KEY_LIGHT_RIM_SCALE,
            AppStrings.pick("Viền đen ở giao diện sáng", "Dark rim in light theme"),
            AppStrings.pick("viền đen sáng", "light dark rim"),
            AppStrings.pick("100% = như giao diện tối. Giảm xuống nếu thấy viền đen lấn quá nhiều ở giao diện sáng.", "100% = same as the dark theme. Lower it if the dark rim feels too heavy in the light theme."),
            DockSettings.DEFAULT_LIGHT_RIM_SCALE, 0, 100, "%"
        ),
        SettingSpec(
            KEY_DARK_RIM_WIDTH,
            AppStrings.pick("Độ rộng viền đen trái / phải (180°)", "Dark rim width left / right (180°)"),
            AppStrings.pick("rộng viền đen trái phải", "dark rim width sides"),
            AppStrings.pick("Tính bằng 0,1dp (15 = 1,5dp). Rộng hơn thì viền mềm và hai bên đều nhau hơn; hẹp thì sắc nét hơn.", "In 0.1dp units (15 = 1.5dp). Wider is softer and more even left to right; narrower is crisper."),
            DockSettings.DEFAULT_DARK_RIM_WIDTH, 3, 40, ""
        ),
        SettingSpec(
            KEY_DARK_RIM_WIDTH_TOP,
            AppStrings.pick("Độ rộng viền đen trên / dưới (90°)", "Dark rim width top / bottom (90°)"),
            AppStrings.pick("rộng viền đen trên dưới", "dark rim width top bottom"),
            AppStrings.pick("Tính bằng 0,1dp (15 = 1,5dp). Chỉnh riêng với viền hai bên.", "In 0.1dp units (15 = 1.5dp). Separate from the side rim."),
            DockSettings.DEFAULT_DARK_RIM_WIDTH_TOP, 3, 40, ""
        ),
        SettingSpec(
            KEY_DOCK_COLOR_ON,
            AppStrings.pick("Màu tuỳ chỉnh cho thanh dock", "Custom colour for the dock"),
            AppStrings.pick("màu tuỳ chỉnh dock", "custom colour dock"),
            AppStrings.pick("Bật để dùng bảng màu RGB bên dưới thay cho độ sáng và độ trong suốt cũ. Giao diện sáng và tối chỉnh riêng.", "Turn on to use the RGB colour below instead of the old brightness and transparency. Light and dark are set separately."),
            0, 0, 1, ""
        ),
        SettingSpec(
            KEY_DOCK_COLOR_LR,
            AppStrings.pick("Đỏ (R) — sáng (dock)", "Red (R) — light (dock)"),
            AppStrings.pick("R sáng dock", "R light dock"),
            AppStrings.pick("0 đến 255.", "0 to 255."),
            glassColorDefaults()[0], 0, 255, ""
        ),
        SettingSpec(
            KEY_DOCK_COLOR_LG,
            AppStrings.pick("Xanh lá (G) — sáng (dock)", "Green (G) — light (dock)"),
            AppStrings.pick("G sáng dock", "G light dock"),
            AppStrings.pick("0 đến 255.", "0 to 255."),
            glassColorDefaults()[1], 0, 255, ""
        ),
        SettingSpec(
            KEY_DOCK_COLOR_LB,
            AppStrings.pick("Xanh dương (B) — sáng (dock)", "Blue (B) — light (dock)"),
            AppStrings.pick("B sáng dock", "B light dock"),
            AppStrings.pick("0 đến 255.", "0 to 255."),
            glassColorDefaults()[2], 0, 255, ""
        ),
        SettingSpec(
            KEY_DOCK_COLOR_LA,
            AppStrings.pick("Độ đặc (A) — sáng (dock)", "Opacity (A) — light (dock)"),
            AppStrings.pick("A sáng dock", "A light dock"),
            AppStrings.pick("0 đến 100%, 100% là đặc hoàn toàn.", "0 to 100%, 100% is fully opaque."),
            glassColorDefaults()[3], 0, 100, "%"
        ),
        SettingSpec(
            KEY_DOCK_COLOR_DR,
            AppStrings.pick("Đỏ (R) — tối (dock)", "Red (R) — dark (dock)"),
            AppStrings.pick("R tối dock", "R dark dock"),
            AppStrings.pick("0 đến 255.", "0 to 255."),
            glassColorDefaults()[4], 0, 255, ""
        ),
        SettingSpec(
            KEY_DOCK_COLOR_DG,
            AppStrings.pick("Xanh lá (G) — tối (dock)", "Green (G) — dark (dock)"),
            AppStrings.pick("G tối dock", "G dark dock"),
            AppStrings.pick("0 đến 255.", "0 to 255."),
            glassColorDefaults()[5], 0, 255, ""
        ),
        SettingSpec(
            KEY_DOCK_COLOR_DB,
            AppStrings.pick("Xanh dương (B) — tối (dock)", "Blue (B) — dark (dock)"),
            AppStrings.pick("B tối dock", "B dark dock"),
            AppStrings.pick("0 đến 255.", "0 to 255."),
            glassColorDefaults()[6], 0, 255, ""
        ),
        SettingSpec(
            KEY_DOCK_COLOR_DA,
            AppStrings.pick("Độ đặc (A) — tối (dock)", "Opacity (A) — dark (dock)"),
            AppStrings.pick("A tối dock", "A dark dock"),
            AppStrings.pick("0 đến 100%, 100% là đặc hoàn toàn.", "0 to 100%, 100% is fully opaque."),
            glassColorDefaults()[7], 0, 100, "%"
        ),
        SettingSpec(
            KEY_BTN_COLOR_ON,
            AppStrings.pick("Màu tuỳ chỉnh cho nút tròn, thanh tìm kiếm và menu ấn giữ", "Custom colour for the round buttons, search bar and hold menu"),
            AppStrings.pick("màu tuỳ chỉnh btn", "custom colour btn"),
            AppStrings.pick("Bật để dùng bảng màu RGB bên dưới thay cho độ sáng và độ trong suốt cũ. Giao diện sáng và tối chỉnh riêng.", "Turn on to use the RGB colour below instead of the old brightness and transparency. Light and dark are set separately."),
            0, 0, 1, ""
        ),
        SettingSpec(
            KEY_BTN_COLOR_LR,
            AppStrings.pick("Đỏ (R) — sáng (btn)", "Red (R) — light (btn)"),
            AppStrings.pick("R sáng btn", "R light btn"),
            AppStrings.pick("0 đến 255.", "0 to 255."),
            glassColorDefaults()[0], 0, 255, ""
        ),
        SettingSpec(
            KEY_BTN_COLOR_LG,
            AppStrings.pick("Xanh lá (G) — sáng (btn)", "Green (G) — light (btn)"),
            AppStrings.pick("G sáng btn", "G light btn"),
            AppStrings.pick("0 đến 255.", "0 to 255."),
            glassColorDefaults()[1], 0, 255, ""
        ),
        SettingSpec(
            KEY_BTN_COLOR_LB,
            AppStrings.pick("Xanh dương (B) — sáng (btn)", "Blue (B) — light (btn)"),
            AppStrings.pick("B sáng btn", "B light btn"),
            AppStrings.pick("0 đến 255.", "0 to 255."),
            glassColorDefaults()[2], 0, 255, ""
        ),
        SettingSpec(
            KEY_BTN_COLOR_LA,
            AppStrings.pick("Độ đặc (A) — sáng (btn)", "Opacity (A) — light (btn)"),
            AppStrings.pick("A sáng btn", "A light btn"),
            AppStrings.pick("0 đến 100%, 100% là đặc hoàn toàn.", "0 to 100%, 100% is fully opaque."),
            glassColorDefaults()[3], 0, 100, "%"
        ),
        SettingSpec(
            KEY_BTN_COLOR_DR,
            AppStrings.pick("Đỏ (R) — tối (btn)", "Red (R) — dark (btn)"),
            AppStrings.pick("R tối btn", "R dark btn"),
            AppStrings.pick("0 đến 255.", "0 to 255."),
            glassColorDefaults()[4], 0, 255, ""
        ),
        SettingSpec(
            KEY_BTN_COLOR_DG,
            AppStrings.pick("Xanh lá (G) — tối (btn)", "Green (G) — dark (btn)"),
            AppStrings.pick("G tối btn", "G dark btn"),
            AppStrings.pick("0 đến 255.", "0 to 255."),
            glassColorDefaults()[5], 0, 255, ""
        ),
        SettingSpec(
            KEY_BTN_COLOR_DB,
            AppStrings.pick("Xanh dương (B) — tối (btn)", "Blue (B) — dark (btn)"),
            AppStrings.pick("B tối btn", "B dark btn"),
            AppStrings.pick("0 đến 255.", "0 to 255."),
            glassColorDefaults()[6], 0, 255, ""
        ),
        SettingSpec(
            KEY_BTN_COLOR_DA,
            AppStrings.pick("Độ đặc (A) — tối (btn)", "Opacity (A) — dark (btn)"),
            AppStrings.pick("A tối btn", "A dark btn"),
            AppStrings.pick("0 đến 100%, 100% là đặc hoàn toàn.", "0 to 100%, 100% is fully opaque."),
            glassColorDefaults()[7], 0, 100, "%"
        ),
        SettingSpec(
            KEY_THUMB_COLOR_ON,
            AppStrings.pick("Màu tuỳ chỉnh cho viên kính nổi của thanh dock và thanh Ảnh / Bộ sưu tập", "Custom colour for the floating thumb of the dock and the Photos / Collections bar"),
            AppStrings.pick("màu viên nổi", "thumb colour"),
            AppStrings.pick("Bật để dùng bảng màu RGB bên dưới cho viên kính nổi. Giao diện sáng và tối chỉnh riêng. Khi bật, viên nổi không bị làm tối thêm.", "Turn on to use the RGB colour below for the floating thumb. Light and dark themes are set separately. While on, the thumb is not darkened any further."),
            0, 0, 1, ""
        ),
        SettingSpec(
            KEY_THUMB_COLOR_LR,
            AppStrings.pick("Đỏ (R) — sáng (viên nổi)", "Red (R) — light (thumb)"),
            AppStrings.pick("R sáng viên", "R light thumb"),
            AppStrings.pick("0 đến 255.", "0 to 255."),
            thumbColorDefaults()[0], 0, 255, ""
        ),
        SettingSpec(
            KEY_THUMB_COLOR_LG,
            AppStrings.pick("Xanh lá (G) — sáng (viên nổi)", "Green (G) — light (thumb)"),
            AppStrings.pick("G sáng viên", "G light thumb"),
            AppStrings.pick("0 đến 255.", "0 to 255."),
            thumbColorDefaults()[1], 0, 255, ""
        ),
        SettingSpec(
            KEY_THUMB_COLOR_LB,
            AppStrings.pick("Xanh dương (B) — sáng (viên nổi)", "Blue (B) — light (thumb)"),
            AppStrings.pick("B sáng viên", "B light thumb"),
            AppStrings.pick("0 đến 255.", "0 to 255."),
            thumbColorDefaults()[2], 0, 255, ""
        ),
        SettingSpec(
            KEY_THUMB_COLOR_LA,
            AppStrings.pick("Độ đặc (A) — sáng (viên nổi)", "Opacity (A) — light (thumb)"),
            AppStrings.pick("A sáng viên", "A light thumb"),
            AppStrings.pick("0 đến 100%.", "0 to 100%."),
            thumbColorDefaults()[3], 0, 100, "%"
        ),
        SettingSpec(
            KEY_THUMB_COLOR_DR,
            AppStrings.pick("Đỏ (R) — tối (viên nổi)", "Red (R) — dark (thumb)"),
            AppStrings.pick("R tối viên", "R dark thumb"),
            AppStrings.pick("0 đến 255.", "0 to 255."),
            thumbColorDefaults()[4], 0, 255, ""
        ),
        SettingSpec(
            KEY_THUMB_COLOR_DG,
            AppStrings.pick("Xanh lá (G) — tối (viên nổi)", "Green (G) — dark (thumb)"),
            AppStrings.pick("G tối viên", "G dark thumb"),
            AppStrings.pick("0 đến 255.", "0 to 255."),
            thumbColorDefaults()[5], 0, 255, ""
        ),
        SettingSpec(
            KEY_THUMB_COLOR_DB,
            AppStrings.pick("Xanh dương (B) — tối (viên nổi)", "Blue (B) — dark (thumb)"),
            AppStrings.pick("B tối viên", "B dark thumb"),
            AppStrings.pick("0 đến 255.", "0 to 255."),
            thumbColorDefaults()[6], 0, 255, ""
        ),
        SettingSpec(
            KEY_THUMB_COLOR_DA,
            AppStrings.pick("Độ đặc (A) — tối (viên nổi)", "Opacity (A) — dark (thumb)"),
            AppStrings.pick("A tối viên", "A dark thumb"),
            AppStrings.pick("0 đến 100%.", "0 to 100%."),
            thumbColorDefaults()[7], 0, 100, "%"
        ),
        SettingSpec(
            KEY_CHROMA_STRENGTH,
            AppStrings.pick("Độ quang sai của viên nổi", "Chromatic aberration of the thumb"),
            AppStrings.pick("quang sai", "aberration"),
            AppStrings.pick("0 là không có quang sai, 100% là như cũ.", "0 is none, 100% is as before."),
            100, 0, 300, "%"
        ),
        SettingSpec(
            KEY_CHROMA_TOP,
            AppStrings.pick("Quang sai ở cạnh trên (so với phần còn lại)", "Aberration at the top edge (compared with the rest)"),
            AppStrings.pick("quang sai trên", "top aberration"),
            AppStrings.pick("100% là bằng chỗ khác, 0 là không có quang sai ở cạnh trên.", "100% is the same as elsewhere, 0 is no aberration at the top edge."),
            100, 0, 100, "%"
        ),
        SettingSpec(
            KEY_CLOSE_COLOR_ON,
            AppStrings.pick("Màu tuỳ chỉnh cho nút đóng và các nút trong bảng, trình xem ảnh", "Custom colour for the close buttons and the buttons inside sheets and the photo viewer"),
            AppStrings.pick("màu nút đóng", "close button colour"),
            AppStrings.pick("Bật để dùng bảng màu RGB bên dưới thay cho độ sáng và độ trong suốt cũ. Giao diện sáng và tối chỉnh riêng.", "Turn on to use the RGB colour below instead of the old brightness and transparency. Light and dark are set separately."),
            0, 0, 1, ""
        ),
        SettingSpec(
            KEY_CLOSE_COLOR_LR,
            AppStrings.pick("Đỏ (R) — sáng (đóng)", "Red (R) — light (đóng)"),
            AppStrings.pick("R sáng đóng", "R light close"),
            AppStrings.pick("0 đến 255.", "0 to 255."),
            glassColorDefaults()[0], 0, 255, ""
        ),
        SettingSpec(
            KEY_CLOSE_COLOR_LG,
            AppStrings.pick("Xanh lá (G) — sáng (đóng)", "Green (G) — light (đóng)"),
            AppStrings.pick("G sáng đóng", "G light close"),
            AppStrings.pick("0 đến 255.", "0 to 255."),
            glassColorDefaults()[1], 0, 255, ""
        ),
        SettingSpec(
            KEY_CLOSE_COLOR_LB,
            AppStrings.pick("Xanh dương (B) — sáng (đóng)", "Blue (B) — light (đóng)"),
            AppStrings.pick("B sáng đóng", "B light close"),
            AppStrings.pick("0 đến 255.", "0 to 255."),
            glassColorDefaults()[2], 0, 255, ""
        ),
        SettingSpec(
            KEY_CLOSE_COLOR_LA,
            AppStrings.pick("Độ đặc (A) — sáng (đóng)", "Opacity (A) — light (đóng)"),
            AppStrings.pick("A sáng đóng", "A light close"),
            AppStrings.pick("0 đến 100%, 100% là đặc hoàn toàn.", "0 to 100%, 100% is fully opaque."),
            glassColorDefaults()[3], 0, 100, "%"
        ),
        SettingSpec(
            KEY_CLOSE_COLOR_DR,
            AppStrings.pick("Đỏ (R) — tối (đóng)", "Red (R) — dark (đóng)"),
            AppStrings.pick("R tối đóng", "R dark close"),
            AppStrings.pick("0 đến 255.", "0 to 255."),
            glassColorDefaults()[4], 0, 255, ""
        ),
        SettingSpec(
            KEY_CLOSE_COLOR_DG,
            AppStrings.pick("Xanh lá (G) — tối (đóng)", "Green (G) — dark (đóng)"),
            AppStrings.pick("G tối đóng", "G dark close"),
            AppStrings.pick("0 đến 255.", "0 to 255."),
            glassColorDefaults()[5], 0, 255, ""
        ),
        SettingSpec(
            KEY_CLOSE_COLOR_DB,
            AppStrings.pick("Xanh dương (B) — tối (đóng)", "Blue (B) — dark (đóng)"),
            AppStrings.pick("B tối đóng", "B dark close"),
            AppStrings.pick("0 đến 255.", "0 to 255."),
            glassColorDefaults()[6], 0, 255, ""
        ),
        SettingSpec(
            KEY_CLOSE_COLOR_DA,
            AppStrings.pick("Độ đặc (A) — tối (đóng)", "Opacity (A) — dark (đóng)"),
            AppStrings.pick("A tối đóng", "A dark close"),
            AppStrings.pick("0 đến 100%, 100% là đặc hoàn toàn.", "0 to 100%, 100% is fully opaque."),
            glassColorDefaults()[7], 0, 100, "%"
        ),
        SettingSpec(
            KEY_COLL_TICK_R,
            AppStrings.pick("Đỏ (R) — nút tick", "Red (R) — tick buttons"),
            AppStrings.pick("R nút tick", "R tick"),
            AppStrings.pick("0 đến 255. Mặc định là xanh dương của nút tick cũ.", "0 to 255. The default is the blue of the old tick button."),
            DockSettings.DEFAULT_COLL_TICK_R, 0, 255, ""
        ),
        SettingSpec(
            KEY_COLL_TICK_G,
            AppStrings.pick("Xanh lá (G) — nút tick", "Green (G) — tick buttons"),
            AppStrings.pick("G nút tick", "G tick"),
            AppStrings.pick("0 đến 255.", "0 to 255."),
            DockSettings.DEFAULT_COLL_TICK_G, 0, 255, ""
        ),
        SettingSpec(
            KEY_COLL_TICK_B,
            AppStrings.pick("Xanh dương (B) — nút tick", "Blue (B) — tick buttons"),
            AppStrings.pick("B nút tick", "B tick"),
            AppStrings.pick("0 đến 255.", "0 to 255."),
            DockSettings.DEFAULT_COLL_TICK_B, 0, 255, ""
        ),
        SettingSpec(
            KEY_COLL_TICK_A,
            AppStrings.pick("Độ đặc (A) — nút tick", "Opacity (A) — tick buttons"),
            AppStrings.pick("A nút tick", "A tick"),
            AppStrings.pick("0 đến 100%, 100% là đặc hoàn toàn, thấp hơn thì trong suốt hơn.", "0 to 100%, 100% is fully opaque, lower is more see-through."),
            DockSettings.DEFAULT_COLL_TICK_A, 0, 100, "%"
        ),
        SettingSpec(
            KEY_DARK_RIM_TOP,
            AppStrings.pick("Viền đen cạnh trên/dưới (90°)", "Dark rim on top/bottom (90°)"),
            AppStrings.pick("viền đen 90°", "dark rim 90°"),
            AppStrings.pick("Độ đen của viền ở cạnh trên và dưới, tính theo phần trăm của viền đen hai bên (180°). 0 = không có.", "Darkness of the top and bottom edges as a percent of the side (180°) dark rim. 0 = none."),
            DockSettings.DEFAULT_DARK_RIM_TOP, 0, 100, "%"
        ),
        SettingSpec(
            KEY_GLASS_PROFILE,
            "Liquid Glass profile",
            "glass profile",
            "",
            0, 0, 1, ""
        ),
        SettingSpec(
            KEY_DOCK_REFRACTION,
            AppStrings.pick("Độ khúc xạ – thanh dock", "Refraction strength – Dock"),
            AppStrings.pick("khúc xạ dock", "dock refraction"),
            AppStrings.pick("100% = như hiện tại. 0 = không khúc xạ, 200 = mạnh gấp đôi.", "100% = current look. 0 = none, 200 = twice as strong."),
            DockSettings.DEFAULT_REFRACTION_PERCENT, 0, 200, "%"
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
            KEY_FRAME_STATS,
            AppStrings.pick("Hiện số liệu khung hình (tạm thời)", "Show frame timings (temporary)"),
            AppStrings.pick("số liệu khung hình", "frame timings"),
            AppStrings.pick("1 = hiện bảng nhỏ ở góc màn hình, cho biết mỗi giai đoạn của khung hình mất bao nhiêu ms (trung bình / tệ nhất trong 60 khung gần nhất). Để tìm nguyên nhân lag; đặt 0 để tắt.", "1 = shows a small panel in the corner with how long each stage of a frame takes in ms (average / worst of the last 60 frames). To find the cause of lag; 0 turns it off."),
            0, 0, 1, ""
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
            KEY_ACCN_COLOR_ON,
            AppStrings.pick("Màu tuỳ chỉnh cho tab đang chọn (chữ và icon trong viên nổi)", "Custom colour for the selected tab (label and icon in the thumb)"),
            AppStrings.pick("màu tab chọn", "selected tab colour"),
            AppStrings.pick("Bật để chọn màu bên dưới. Có bốn màu: giao diện sáng và tối, mỗi bên có màu thường và màu khi ảnh lướt qua phía sau thanh dock. Khi bật, hai thanh làm sáng và làm mờ cũ không còn tác dụng.", "Turn on to choose the colours below. There are four: light and dark theme, each with a normal colour and a colour for when photos pass behind the dock. While on, the old brighten and fade sliders have no effect."),
            0, 0, 1, ""
        ),
        SettingSpec(
            KEY_ACCN_COLOR_LR,
            AppStrings.pick("Đỏ (R) — sáng thường", "Red (R) — light normal"),
            AppStrings.pick("R sáng thường", "R light normal"),
            AppStrings.pick("0 đến 255.", "0 to 255."),
            accentNormalDefaults()[0], 0, 255, ""
        ),
        SettingSpec(
            KEY_ACCN_COLOR_LG,
            AppStrings.pick("Xanh lá (G) — sáng thường", "Green (G) — light normal"),
            AppStrings.pick("G sáng thường", "G light normal"),
            AppStrings.pick("0 đến 255.", "0 to 255."),
            accentNormalDefaults()[1], 0, 255, ""
        ),
        SettingSpec(
            KEY_ACCN_COLOR_LB,
            AppStrings.pick("Xanh dương (B) — sáng thường", "Blue (B) — light normal"),
            AppStrings.pick("B sáng thường", "B light normal"),
            AppStrings.pick("0 đến 255.", "0 to 255."),
            accentNormalDefaults()[2], 0, 255, ""
        ),
        SettingSpec(
            KEY_ACCN_COLOR_LA,
            AppStrings.pick("Độ đặc (A) — sáng thường", "Opacity (A) — light normal"),
            AppStrings.pick("A sáng thường", "A light normal"),
            AppStrings.pick("0 đến 100%.", "0 to 100%."),
            accentNormalDefaults()[3], 0, 100, "%"
        ),
        SettingSpec(
            KEY_ACCP_COLOR_LR,
            AppStrings.pick("Đỏ (R) — sáng, ảnh phía sau", "Red (R) — light, photos behind"),
            AppStrings.pick("R sáng, ảnh phía sau", "R light, photos behind"),
            AppStrings.pick("0 đến 255.", "0 to 255."),
            accentPhotosDefaults()[0], 0, 255, ""
        ),
        SettingSpec(
            KEY_ACCP_COLOR_LG,
            AppStrings.pick("Xanh lá (G) — sáng, ảnh phía sau", "Green (G) — light, photos behind"),
            AppStrings.pick("G sáng, ảnh phía sau", "G light, photos behind"),
            AppStrings.pick("0 đến 255.", "0 to 255."),
            accentPhotosDefaults()[1], 0, 255, ""
        ),
        SettingSpec(
            KEY_ACCP_COLOR_LB,
            AppStrings.pick("Xanh dương (B) — sáng, ảnh phía sau", "Blue (B) — light, photos behind"),
            AppStrings.pick("B sáng, ảnh phía sau", "B light, photos behind"),
            AppStrings.pick("0 đến 255.", "0 to 255."),
            accentPhotosDefaults()[2], 0, 255, ""
        ),
        SettingSpec(
            KEY_ACCP_COLOR_LA,
            AppStrings.pick("Độ đặc (A) — sáng, ảnh phía sau", "Opacity (A) — light, photos behind"),
            AppStrings.pick("A sáng, ảnh phía sau", "A light, photos behind"),
            AppStrings.pick("0 đến 100%.", "0 to 100%."),
            accentPhotosDefaults()[3], 0, 100, "%"
        ),
        SettingSpec(
            KEY_ACCN_COLOR_DR,
            AppStrings.pick("Đỏ (R) — tối thường", "Red (R) — dark normal"),
            AppStrings.pick("R tối thường", "R dark normal"),
            AppStrings.pick("0 đến 255.", "0 to 255."),
            accentNormalDefaults()[4], 0, 255, ""
        ),
        SettingSpec(
            KEY_ACCN_COLOR_DG,
            AppStrings.pick("Xanh lá (G) — tối thường", "Green (G) — dark normal"),
            AppStrings.pick("G tối thường", "G dark normal"),
            AppStrings.pick("0 đến 255.", "0 to 255."),
            accentNormalDefaults()[5], 0, 255, ""
        ),
        SettingSpec(
            KEY_ACCN_COLOR_DB,
            AppStrings.pick("Xanh dương (B) — tối thường", "Blue (B) — dark normal"),
            AppStrings.pick("B tối thường", "B dark normal"),
            AppStrings.pick("0 đến 255.", "0 to 255."),
            accentNormalDefaults()[6], 0, 255, ""
        ),
        SettingSpec(
            KEY_ACCN_COLOR_DA,
            AppStrings.pick("Độ đặc (A) — tối thường", "Opacity (A) — dark normal"),
            AppStrings.pick("A tối thường", "A dark normal"),
            AppStrings.pick("0 đến 100%.", "0 to 100%."),
            accentNormalDefaults()[7], 0, 100, "%"
        ),
        SettingSpec(
            KEY_ACCP_COLOR_DR,
            AppStrings.pick("Đỏ (R) — tối, ảnh phía sau", "Red (R) — dark, photos behind"),
            AppStrings.pick("R tối, ảnh phía sau", "R dark, photos behind"),
            AppStrings.pick("0 đến 255.", "0 to 255."),
            accentPhotosDefaults()[4], 0, 255, ""
        ),
        SettingSpec(
            KEY_ACCP_COLOR_DG,
            AppStrings.pick("Xanh lá (G) — tối, ảnh phía sau", "Green (G) — dark, photos behind"),
            AppStrings.pick("G tối, ảnh phía sau", "G dark, photos behind"),
            AppStrings.pick("0 đến 255.", "0 to 255."),
            accentPhotosDefaults()[5], 0, 255, ""
        ),
        SettingSpec(
            KEY_ACCP_COLOR_DB,
            AppStrings.pick("Xanh dương (B) — tối, ảnh phía sau", "Blue (B) — dark, photos behind"),
            AppStrings.pick("B tối, ảnh phía sau", "B dark, photos behind"),
            AppStrings.pick("0 đến 255.", "0 to 255."),
            accentPhotosDefaults()[6], 0, 255, ""
        ),
        SettingSpec(
            KEY_ACCP_COLOR_DA,
            AppStrings.pick("Độ đặc (A) — tối, ảnh phía sau", "Opacity (A) — dark, photos behind"),
            AppStrings.pick("A tối, ảnh phía sau", "A dark, photos behind"),
            AppStrings.pick("0 đến 100%.", "0 to 100%."),
            accentPhotosDefaults()[7], 0, 100, "%"
        ),
        SettingSpec(
            KEY_VMENU_SPEED,
            AppStrings.pick("Tốc độ mở menu ba chấm", "Speed of the more menu opening"),
            AppStrings.pick("tốc độ mở menu", "menu opening speed"),
            AppStrings.pick("Nhỏ hơn thì chậm hơn.", "Lower is slower."),
            160, 25, 400, "%"
        ),
        SettingSpec(
            "vmenu_close_speed",
            AppStrings.pick("Tốc độ đóng menu ba chấm", "Speed of the more menu closing"),
            AppStrings.pick("tốc độ đóng menu", "menu closing speed"),
            AppStrings.pick("200% là tốc độ thật của video iOS.", "200% is the real speed of the iOS recording."),
            200, 25, 400, "%"
        ),
        SettingSpec(
            KEY_VMENU_BLUR,
            AppStrings.pick("Độ nhòe chữ khi menu mở / đóng", "Blur of the text while the menu opens and closes"),
            AppStrings.pick("nhòe chữ menu", "menu text blur"),
            AppStrings.pick("0 là chữ luôn nét. 100% là như video mẫu (chữ nhòe rồi nét dần). Cần Android 12 trở lên.", "0 keeps the text sharp. 100% is like the recording (blurred, then sharpening). Needs Android 12 or newer."),
            100, 0, 300, "%"
        ),
        SettingSpec(
            KEY_VMENU_DELAY,
            AppStrings.pick("Độ trễ trước khi menu bung ra", "Wait before the menu bursts out"),
            AppStrings.pick("trễ menu", "menu delay"),
            AppStrings.pick("Thời gian nút ba chấm giữ dáng bị ấn trước khi giọt kính xuất hiện. Video mẫu (quay chậm 0.5x) khoảng 330 ms, tốc độ thật khoảng 165 ms.", "How long the button stays pressed before the glass drop appears. The recording has about 330 ms."),
            120, 0, 400, "ms"
        ),
        SettingSpec(
            KEY_VMENU_NECK,
            AppStrings.pick("Độ dày cổ nối nút ba chấm với menu", "Thickness of the neck between the button and the menu"),
            AppStrings.pick("cổ nối menu", "menu neck"),
            AppStrings.pick("0 là không nối. Cao hơn thì cổ dày và lâu đứt hơn.", "0 is no neck. Higher is thicker and breaks later."),
            100, 0, 200, "%"
        ),
        SettingSpec(
            "vmx_width",
            AppStrings.pick("Chiều rộng bảng", "Panel width"),
            AppStrings.pick("chiều rộng bảng", "panel width"),
            AppStrings.pick("Chiều rộng bảng của menu ba chấm.", "Panel width of the more menu."),
            250, 180, 360, "dp"
        ),
        SettingSpec(
            "vmx_corner",
            AppStrings.pick("Bo góc bảng", "Panel corner radius"),
            AppStrings.pick("bo góc bảng", "panel corner radius"),
            AppStrings.pick("Bo góc bảng của menu ba chấm.", "Panel corner radius of the more menu."),
            30, 0, 60, "dp"
        ),
        SettingSpec(
            "vmx_x",
            AppStrings.pick("Dịch bảng ngang (âm là sang trái)", "Move the panel sideways"),
            AppStrings.pick("dịch bảng ngang (âm là sang trái)", "move the panel sideways"),
            AppStrings.pick("Dịch bảng ngang (âm là sang trái) của menu ba chấm.", "Move the panel sideways of the more menu."),
            0, -150, 150, "dp"
        ),
        SettingSpec(
            "vmx_y",
            AppStrings.pick("Dịch bảng dọc (âm là lên trên)", "Move the panel up or down"),
            AppStrings.pick("dịch bảng dọc (âm là lên trên)", "move the panel up or down"),
            AppStrings.pick("Dịch bảng dọc (âm là lên trên) của menu ba chấm.", "Move the panel up or down of the more menu."),
            0, -100, 200, "dp"
        ),
        SettingSpec(
            "vmx_pad",
            AppStrings.pick("Lề trên và dưới bảng", "Top and bottom padding"),
            AppStrings.pick("lề trên và dưới bảng", "top and bottom padding"),
            AppStrings.pick("Lề trên và dưới bảng của menu ba chấm.", "Top and bottom padding of the more menu."),
            6, 0, 24, "dp"
        ),
        SettingSpec(
            "vmx_top_row",
            AppStrings.pick("Chiều cao hàng 3 nút trên", "Height of the top row"),
            AppStrings.pick("chiều cao hàng 3 nút trên", "height of the top row"),
            AppStrings.pick("Chiều cao hàng 3 nút trên của menu ba chấm.", "Height of the top row of the more menu."),
            76, 50, 130, "dp"
        ),
        SettingSpec(
            "vmx_div",
            AppStrings.pick("Khoảng chỗ đường kẻ", "Space around a divider"),
            AppStrings.pick("khoảng chỗ đường kẻ", "space around a divider"),
            AppStrings.pick("Khoảng chỗ đường kẻ của menu ba chấm.", "Space around a divider of the more menu."),
            10, 2, 32, "dp"
        ),
        SettingSpec(
            "vmx_row",
            AppStrings.pick("Chiều cao mỗi dòng", "Height of a row"),
            AppStrings.pick("chiều cao mỗi dòng", "height of a row"),
            AppStrings.pick("Chiều cao mỗi dòng của menu ba chấm.", "Height of a row of the more menu."),
            46, 32, 76, "dp"
        ),
        SettingSpec(
            "vmx_icon_gap",
            AppStrings.pick("Khoảng cách icon và chữ ở hàng trên", "Gap between icon and label on top"),
            AppStrings.pick("khoảng cách icon và chữ ở hàng trên", "gap between icon and label on top"),
            AppStrings.pick("Khoảng cách icon và chữ ở hàng trên của menu ba chấm.", "Gap between icon and label on top of the more menu."),
            6, 0, 24, "dp"
        ),
        SettingSpec(
            "vmx_row_icon",
            AppStrings.pick("Cỡ icon mỗi dòng", "Row icon size"),
            AppStrings.pick("cỡ icon mỗi dòng", "row icon size"),
            AppStrings.pick("Cỡ icon mỗi dòng của menu ba chấm.", "Row icon size of the more menu."),
            22, 12, 40, "dp"
        ),
        SettingSpec(
            "vmx_row_text",
            AppStrings.pick("Cỡ chữ mỗi dòng", "Row text size"),
            AppStrings.pick("cỡ chữ mỗi dòng", "row text size"),
            AppStrings.pick("Cỡ chữ mỗi dòng của menu ba chấm.", "Row text size of the more menu."),
            16, 10, 26, "sp"
        ),
        SettingSpec(
            "vmx_row_weight",
            AppStrings.pick("Độ dày chữ mỗi dòng", "Row text weight"),
            AppStrings.pick("độ dày chữ mỗi dòng", "row text weight"),
            AppStrings.pick("Độ dày chữ mỗi dòng của menu ba chấm.", "Row text weight of the more menu."),
            400, 100, 900, ""
        ),
        SettingSpec(
            "vmx_row_pad",
            AppStrings.pick("Lề trong của dòng (trái, phải)", "Inner side padding of a row"),
            AppStrings.pick("lề trong của dòng (trái, phải)", "inner side padding of a row"),
            AppStrings.pick("Lề trong của dòng (trái, phải) của menu ba chấm.", "Inner side padding of a row of the more menu."),
            14, 0, 40, "dp"
        ),
        SettingSpec(
            "vmx_row_gap",
            AppStrings.pick("Khoảng cách icon và chữ mỗi dòng", "Gap between icon and text in a row"),
            AppStrings.pick("khoảng cách icon và chữ mỗi dòng", "gap between icon and text in a row"),
            AppStrings.pick("Khoảng cách icon và chữ mỗi dòng của menu ba chấm.", "Gap between icon and text in a row of the more menu."),
            14, 0, 32, "dp"
        ),
        SettingSpec(
            "vmx_div_pad",
            AppStrings.pick("Lề hai đầu đường kẻ", "Divider side padding"),
            AppStrings.pick("lề hai đầu đường kẻ", "divider side padding"),
            AppStrings.pick("Lề hai đầu đường kẻ của menu ba chấm.", "Divider side padding of the more menu."),
            22, 0, 60, "dp"
        ),
        SettingSpec(
            "vmx_div_alpha",
            AppStrings.pick("Độ đậm đường kẻ", "Divider opacity"),
            AppStrings.pick("độ đậm đường kẻ", "divider opacity"),
            AppStrings.pick("Độ đậm đường kẻ của menu ba chấm.", "Divider opacity of the more menu."),
            18, 0, 100, "%"
        ),
        SettingSpec(
            "vmx_pad_alpha",
            AppStrings.pick("Độ đậm bóng chọn", "Highlight opacity"),
            AppStrings.pick("độ đậm bóng chọn", "highlight opacity"),
            AppStrings.pick("Độ đậm bóng chọn của menu ba chấm.", "Highlight opacity of the more menu."),
            14, 0, 60, "%"
        ),
        SettingSpec(
            "vmx_pad_corner",
            AppStrings.pick("Bo góc bóng chọn", "Highlight corner radius"),
            AppStrings.pick("bo góc bóng chọn", "highlight corner radius"),
            AppStrings.pick("Bo góc bóng chọn của menu ba chấm.", "Highlight corner radius of the more menu."),
            22, 0, 40, "dp"
        ),
        SettingSpec(
            "vmx_square",
            AppStrings.pick("Cỡ bóng chọn vuông ở hàng trên", "Size of the square highlight"),
            AppStrings.pick("cỡ bóng chọn vuông ở hàng trên", "size of the square highlight"),
            AppStrings.pick("Cỡ bóng chọn vuông ở hàng trên của menu ba chấm.", "Size of the square highlight of the more menu."),
            74, 40, 100, "dp"
        ),
        SettingSpec(
            "vmx_side",
            AppStrings.pick("Lề bóng chọn hai bên ở mỗi dòng", "Side inset of the row highlight"),
            AppStrings.pick("lề bóng chọn hai bên ở mỗi dòng", "side inset of the row highlight"),
            AppStrings.pick("Lề bóng chọn hai bên ở mỗi dòng của menu ba chấm.", "Side inset of the row highlight of the more menu."),
            8, 0, 30, "dp"
        ),
        SettingSpec(
            "vmx_g_blur",
            AppStrings.pick("Độ mờ kính (so với menu ấn giữ)", "Glass blur (relative to the hold menu)"),
            AppStrings.pick("độ mờ kính (so với menu ấn giữ)", "glass blur (relative to the hold menu)"),
            AppStrings.pick("Độ mờ kính (so với menu ấn giữ) của menu ba chấm.", "Glass blur (relative to the hold menu) of the more menu."),
            100, 0, 400, "%"
        ),
        SettingSpec(
            "vmx_g_bend",
            AppStrings.pick("Khúc xạ viền kính khi đứng yên", "Rim refraction at rest"),
            AppStrings.pick("khúc xạ viền kính khi đứng yên", "rim refraction at rest"),
            AppStrings.pick("Khúc xạ viền kính khi đứng yên của menu ba chấm.", "Rim refraction at rest of the more menu."),
            100, 0, 400, "%"
        ),
        SettingSpec(
            "vmx_g_rim",
            AppStrings.pick("Độ sáng viền sáng", "Rim light"),
            AppStrings.pick("độ sáng viền sáng", "rim light"),
            AppStrings.pick("Độ sáng viền sáng của menu ba chấm.", "Rim light of the more menu."),
            100, 0, 400, "%"
        ),
        SettingSpec(
            "vmx_g_gray",
            AppStrings.pick("Độ sáng màu nền bảng", "Background brightness"),
            AppStrings.pick("độ sáng màu nền bảng", "background brightness"),
            AppStrings.pick("Độ sáng màu nền bảng của menu ba chấm.", "Background brightness of the more menu."),
            100, 0, 300, "%"
        ),
        SettingSpec(
            "vmx_g_alpha",
            AppStrings.pick("Độ đậm màu nền bảng", "Background opacity"),
            AppStrings.pick("độ đậm màu nền bảng", "background opacity"),
            AppStrings.pick("Độ đậm màu nền bảng của menu ba chấm.", "Background opacity of the more menu."),
            100, 0, 200, "%"
        ),
        SettingSpec(
            "vmx_warp",
            AppStrings.pick("Độ bẻ cong chữ khi bảng chuyển động", "Text bending while the panel moves"),
            AppStrings.pick("độ bẻ cong chữ khi bảng chuyển động", "text bending while the panel moves"),
            AppStrings.pick("Độ bẻ cong chữ khi bảng chuyển động của menu ba chấm.", "Text bending while the panel moves of the more menu."),
            100, 0, 300, "%"
        ),
        SettingSpec(
            KEY_VMENU_ICON,
            AppStrings.pick("Cỡ icon Sao chép / Nhân bản / Ẩn", "Size of the Copy / Duplicate / Hide icons"),
            AppStrings.pick("cỡ icon menu", "menu icon size"),
            AppStrings.pick("Cỡ ba icon đặc ở hàng trên của menu ba chấm.", "Size of the three solid icons in the top row of the more menu."),
            26, 12, 48, "dp"
        ),
        SettingSpec(
            KEY_VMENU_LABEL,
            AppStrings.pick("Cỡ chữ Sao chép / Nhân bản / Ẩn", "Size of the Copy / Duplicate / Hide labels"),
            AppStrings.pick("cỡ chữ menu", "menu label size"),
            AppStrings.pick("Cỡ chữ dưới ba icon.", "Size of the text under the three icons."),
            12, 8, 22, "sp"
        ),
        SettingSpec(
            KEY_VMENU_WEIGHT,
            AppStrings.pick("Độ dày chữ Sao chép / Nhân bản / Ẩn", "Weight of the Copy / Duplicate / Hide labels"),
            AppStrings.pick("dày chữ menu", "menu label weight"),
            AppStrings.pick("100 là rất mỏng, 900 là rất dày.", "100 is very thin, 900 is very bold."),
            400, 100, 900, ""
        ),
        SettingSpec(
            "vmx_soft",
            AppStrings.pick("Độ mượt khi menu ba chấm mở / đóng", "Smoothness of the more menu opening and closing"),
            AppStrings.pick("mượt menu", "menu smoothness"),
            AppStrings.pick("Cao thì chuyển động mềm hơn, 0 là bám đúng từng mốc (cứng nhất).", "Higher is softer, 0 follows every key frame (stiffest)."),
            100, 0, 250, "%"
        ),
        SettingSpec(
            "vmx_elastic",
            AppStrings.pick("Độ đàn hồi khi menu ba chấm bung ra", "Elasticity of the more menu as it opens"),
            AppStrings.pick("đàn hồi menu", "menu elasticity"),
            AppStrings.pick("Bảng vọt quá rồi thu về bao nhiêu. 0 là không vọt.", "How far the panel overshoots before settling. 0 is no overshoot."),
            100, 0, 250, "%"
        ),
        SettingSpec(
            KEY_VMENU_BOUNCE,
            AppStrings.pick("Độ nảy của menu ba chấm khi thả tay", "Bounce of the more menu when you let go"),
            AppStrings.pick("nảy menu", "menu bounce"),
            AppStrings.pick("0 là không nảy, 100% là nảy nhiều nhất.", "0 is no bounce, 100% is the most."),
            40, 0, 100, "%"
        ),
        SettingSpec(
            KEY_VMENU_DRAG,
            AppStrings.pick("Menu ba chấm trượt theo tay tối đa", "Most the more menu slides with a finger"),
            AppStrings.pick("menu trượt", "menu slide"),
            AppStrings.pick("Số dp tối đa menu dời đi khi kéo ngón tay.", "The most dp the menu moves away when a finger is dragged."),
            24, 0, 80, "dp"
        ),
        SettingSpec(
            KEY_VMENU_STRETCH,
            AppStrings.pick("Độ giãn của menu theo tay", "Stretch of the menu with a finger"),
            AppStrings.pick("menu giãn", "menu stretch"),
            AppStrings.pick("Menu và chữ bên trong giãn ra theo hướng kéo, tính bằng dp thêm vào kích cỡ.", "The menu and its text stretch the way you drag, in dp added to its size."),
            14, 0, 60, "dp"
        ),
        SettingSpec(
            KEY_VMENU_PRESS,
            AppStrings.pick("Độ phóng menu khi ấn", "Menu grow when pressed"),
            AppStrings.pick("menu phóng", "menu grow"),
            AppStrings.pick("Menu và chữ bên trong phóng to thêm bấy nhiêu dp khi ngón tay chạm vào.", "The menu and its text grow by this many dp when touched."),
            6, 0, 30, "dp"
        ),
        SettingSpec(
            KEY_VMENU_LIGHT,
            AppStrings.pick("Độ sáng của ánh sáng theo tay (menu)", "Brightness of the light that follows the finger (menu)"),
            AppStrings.pick("ánh sáng menu", "menu light"),
            AppStrings.pick("0 là tắt.", "0 is off."),
            15, 0, 60, "%"
        ),
        SettingSpec(
            KEY_VMENU_LIGHT_R,
            AppStrings.pick("Độ lan của ánh sáng theo tay (menu)", "Spread of the light that follows the finger (menu)"),
            AppStrings.pick("lan sáng menu", "menu light spread"),
            AppStrings.pick("Càng lớn càng lan rộng.", "The larger, the wider it spreads."),
            150, 50, 400, "%"
        ),
        SettingSpec(
            KEY_SAFE_ZONE_EXTRA,
            AppStrings.pick("Vùng an toàn phía dưới (cao thêm trên thanh dock)", "Bottom safe zone (extra height above the dock)"),
            AppStrings.pick("vùng an toàn", "safe zone"),
            AppStrings.pick("Từ mép trên của thanh dock trở xuống không chạm vào ảnh được. 0 là vừa đến mép trên thanh dock, số dương kéo vùng đó cao thêm lên trên dock, số âm hạ mép trên của vùng xuống thấp hơn mép trên thanh dock (tối đa -76dp là hết vùng).", "From the top edge of the dock down, photos cannot be touched. 0 is exactly the top edge of the dock, a positive value makes the zone taller above the dock, a negative value lowers the zone's top edge below the dock's top edge (-76dp removes the zone)."),
            0, -76, 80, "dp"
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
            KEY_I_STAT_SIZE,
            AppStrings.pick("Cỡ chữ hàng thông số (ISO, ev, ƒ...)", "Stats row text size (ISO, ev, ƒ...)"),
            AppStrings.pick("cỡ chữ thông số", "stats size"),
            AppStrings.pick("Cỡ chữ của hàng cuối trong bảng thông tin: ISO, tiêu cự, ev, khẩu độ, màn chập hoặc FPS và thời lượng.", "Text size of the last row of the info panel: ISO, focal length, ev, aperture, shutter, or FPS and length."),
            DockSettings.DEFAULT_VIEWER_STAT_SIZE, 8, 26, "sp"
        ),
        SettingSpec(
            KEY_I_STAT_W,
            AppStrings.pick("Độ dày chữ hàng thông số", "Stats row text weight"),
            AppStrings.pick("dày chữ thông số", "stats weight"),
            AppStrings.pick("Độ dày chữ của hàng thông số.", "Weight of the stats row text."),
            DockSettings.DEFAULT_VIEWER_STAT_WEIGHT, 100, 900, ""
        ),
        SettingSpec(
            KEY_I_PANEL_R,
            AppStrings.pick("Bo góc cả bảng thông tin", "Info panel corner radius"),
            AppStrings.pick("bo bảng", "panel corner"),
            AppStrings.pick("Bo hai góc trên của cả bảng thông tin (không phải từng ô bên trong).", "Rounds the top two corners of the whole info panel (not the boxes inside)."),
            DockSettings.DEFAULT_VIEWER_PANEL_CORNER, 0, 60, "dp"
        ),
        SettingSpec(
            KEY_V_ICON_SHARE,
            AppStrings.pick("Cỡ biểu tượng nút chia sẻ", "Share icon size"),
            AppStrings.pick("cỡ nút chia sẻ", "share icon size"),
            AppStrings.pick("Cỡ biểu tượng bên trong viên kính, chỉ trong trình xem ảnh.", "Size of the icon inside its glass, in the photo viewer only."),
            DockSettings.DEFAULT_VIEWER_ICON_SHARE, 10, 48, "dp"
        ),
        SettingSpec(
            KEY_V_ICON_HEART,
            AppStrings.pick("Cỡ biểu tượng trái tim", "Heart icon size"),
            AppStrings.pick("cỡ trái tim", "heart icon size"),
            AppStrings.pick("Cỡ biểu tượng bên trong viên kính, chỉ trong trình xem ảnh.", "Size of the icon inside its glass, in the photo viewer only."),
            DockSettings.DEFAULT_VIEWER_ICON_HEART, 10, 48, "dp"
        ),
        SettingSpec(
            KEY_V_ICON_INFO,
            AppStrings.pick("Cỡ biểu tượng thông tin (i)", "Info (i) icon size"),
            AppStrings.pick("cỡ thông tin (i)", "info (i) icon size"),
            AppStrings.pick("Cỡ biểu tượng bên trong viên kính, chỉ trong trình xem ảnh.", "Size of the icon inside its glass, in the photo viewer only."),
            DockSettings.DEFAULT_VIEWER_ICON_INFO, 10, 48, "dp"
        ),
        SettingSpec(
            KEY_V_ICON_ADJUST,
            AppStrings.pick("Cỡ biểu tượng điều chỉnh", "Adjust icon size"),
            AppStrings.pick("cỡ điều chỉnh", "adjust icon size"),
            AppStrings.pick("Cỡ biểu tượng bên trong viên kính, chỉ trong trình xem ảnh.", "Size of the icon inside its glass, in the photo viewer only."),
            DockSettings.DEFAULT_VIEWER_ICON_ADJUST, 10, 48, "dp"
        ),
        SettingSpec(
            KEY_V_ICON_DELETE,
            AppStrings.pick("Cỡ biểu tượng thùng rác", "Trash icon size"),
            AppStrings.pick("cỡ thùng rác", "trash icon size"),
            AppStrings.pick("Cỡ biểu tượng bên trong viên kính, chỉ trong trình xem ảnh.", "Size of the icon inside its glass, in the photo viewer only."),
            DockSettings.DEFAULT_VIEWER_ICON_DELETE, 10, 48, "dp"
        ),
        SettingSpec(
            KEY_V_ICON_MORE,
            AppStrings.pick("Cỡ biểu tượng ba chấm", "More (...) icon size"),
            AppStrings.pick("cỡ ba chấm", "more (...) icon size"),
            AppStrings.pick("Cỡ biểu tượng bên trong viên kính, chỉ trong trình xem ảnh.", "Size of the icon inside its glass, in the photo viewer only."),
            DockSettings.DEFAULT_VIEWER_ICON_MORE, 10, 48, "dp"
        ),
        SettingSpec(
            KEY_V_ICON_PLAY,
            AppStrings.pick("Cỡ biểu tượng phát / tạm dừng", "Play / pause icon size"),
            AppStrings.pick("cỡ phát / tạm dừng", "play / pause icon size"),
            AppStrings.pick("Cỡ biểu tượng bên trong viên kính, chỉ trong trình xem ảnh.", "Size of the icon inside its glass, in the photo viewer only."),
            DockSettings.DEFAULT_VIEWER_ICON_PLAY, 10, 48, "dp"
        ),
        SettingSpec(
            KEY_PINCH_DURATION,
            AppStrings.pick("Thời gian đổi lưới khi thu phóng", "Zoom animation duration"),
            AppStrings.pick("thời gian zoom", "zoom time"),
            AppStrings.pick("Thời gian để đổi sang lưới khác sau khi thả tay (khi chụm trọn một mức). Thả giữa chừng thì ngắn hơn theo tỉ lệ.", "How long the grid takes to change after you let go (for a full step). Shorter when you let go part-way."),
            DockSettings.DEFAULT_PINCH_DURATION_MS, 150, 1200, "ms"
        ),
        SettingSpec(
            KEY_PINCH_X1,
            AppStrings.pick("Đường cong zoom: x1", "Zoom curve: x1"),
            AppStrings.pick("đường cong x1", "curve x1"),
            AppStrings.pick("Đường cong cubic-bezier(x1, y1, x2, y2) của animation đổi lưới. Mặc định 0, 1, 0, 1: nhanh lúc đầu rồi chậm dần. Giá trị 0–100 tương ứng 0,0–1,0.", "cubic-bezier(x1, y1, x2, y2) of the grid-change animation. Default 0, 1, 0, 1: fast at first, then slowing down. Values 0–100 mean 0.0–1.0."),
            DockSettings.DEFAULT_PINCH_X1, 0, 100, ""
        ),
        SettingSpec(
            KEY_PINCH_Y1,
            AppStrings.pick("Đường cong zoom: y1", "Zoom curve: y1"),
            AppStrings.pick("đường cong y1", "curve y1"),
            AppStrings.pick("Điểm điều khiển thứ nhất, trục dọc.", "First control point, vertical axis."),
            DockSettings.DEFAULT_PINCH_Y1, 0, 100, ""
        ),
        SettingSpec(
            KEY_PINCH_X2,
            AppStrings.pick("Đường cong zoom: x2", "Zoom curve: x2"),
            AppStrings.pick("đường cong x2", "curve x2"),
            AppStrings.pick("Điểm điều khiển thứ hai, trục ngang.", "Second control point, horizontal axis."),
            DockSettings.DEFAULT_PINCH_X2, 0, 100, ""
        ),
        SettingSpec(
            KEY_PINCH_Y2,
            AppStrings.pick("Đường cong zoom: y2", "Zoom curve: y2"),
            AppStrings.pick("đường cong y2", "curve y2"),
            AppStrings.pick("Điểm điều khiển thứ hai, trục dọc.", "Second control point, vertical axis."),
            DockSettings.DEFAULT_PINCH_Y2, 0, 100, ""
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
            KEY_SEARCH_LIGHT_LEVEL,
            AppStrings.pick("Màu nền nút tìm kiếm – giao diện sáng", "Search button colour – light mode"),
            AppStrings.pick("màu tìm sáng", "search light"),
            AppStrings.pick("0 = đen, 100 = trắng (chỉ thấy khi độ trong suốt dưới 100%).", "0 = black, 100 = white (only visible when transparency is below 100%)."),
            DockSettings.DEFAULT_SEARCH_LIGHT_LEVEL, 0, 100, ""
        ),
        SettingSpec(
            KEY_SEARCH_DARK_LEVEL,
            AppStrings.pick("Màu nền nút tìm kiếm – giao diện tối", "Search button colour – dark mode"),
            AppStrings.pick("màu tìm tối", "search dark"),
            AppStrings.pick("0 = đen, 100 = trắng (chỉ thấy khi độ trong suốt dưới 100%).", "0 = black, 100 = white (only visible when transparency is below 100%)."),
            DockSettings.DEFAULT_SEARCH_DARK_LEVEL, 0, 100, ""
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

    private fun collSpecs(): List<SettingSpec> = com.kyant.backdrop.catalog.CollLook.specs.map {
        val label = AppStrings.pick(it.vi, it.en)
        SettingSpec(it.key, label, label, label, it.def, it.min, it.max, it.unit)
    }

    private fun animCurveSpecs(): List<SettingSpec> = AnimCurves.all.flatMap { c ->
        listOf(
            Triple(c.keyX1, "x1", c.x1d), Triple(c.keyY1, "y1", c.y1d),
            Triple(c.keyX2, "x2", c.x2d), Triple(c.keyY2, "y2", c.y2d)
        ).map { (k, n, d) ->
            SettingSpec(k, c.title + ": " + n, n, c.title + ": " + n, d, 0, 100, "")
        } + SettingSpec(
            c.keyMs,
            c.title + ": " + AppStrings.pick("thời lượng", "duration"),
            AppStrings.pick("thời lượng", "duration"),
            AppStrings.pick("Thời gian chạy của animation này.", "How long this animation takes."),
            c.msd, 40, 3000, "ms"
        )
    }


    /** Liquid Glass looks. Choosing one writes these values; each can still be changed or reset by hand. */
    private fun buildPresets() = listOf(
        // iOS 26 = the built-in defaults, so it sets nothing itself
        GlassPreset("iOS 26", emptyMap()),
        GlassPreset(
            "iOS 27",
            mapOf(
                KEY_GLASS_SHADOW to 0, KEY_THUMB_BLACK to 1,
                KEY_DOCK_HL_BRIGHTNESS to 70, KEY_DOCK_DARK_RIM to 55,
                KEY_BTN_HL_BRIGHTNESS to 70, KEY_BTN_DARK_RIM to 55,
                KEY_VIEWER_HIGHLIGHT to 70, KEY_HOLD_MENU_HL to 70,
                KEY_DOCK_REFRACTION to 70, KEY_BTN_REFRACTION to 70,
                KEY_VIEWER_REFRACTION to 70, KEY_HOLD_MENU_REFRACT to 70
            )
        )
    )

    private fun buildGroups() = listOf(
        SettingsGroup(
            AppStrings.pick("Bộ sưu tập: menu ba chấm", "Collections: more menu"),
            AppStrings.pick("Chỉnh riêng so với menu của trình xem ảnh; 0 là giống nhau", "On top of the viewer's menu; 0 is the same"),
            com.kyant.backdrop.catalog.CollLook.menu.map { it.key }
        ),
        SettingsGroup(
            AppStrings.pick("Bộ sưu tập: trang Tiện ích", "Collections: Utilities page"),
            AppStrings.pick("Lề, khoảng cách, cỡ chữ và icon", "Margins, spacing, text and icon sizes"),
            com.kyant.backdrop.catalog.CollLook.utilities.map { it.key }
        ),
        SettingsGroup(
            AppStrings.pick("Bộ sưu tập: chuyển trang", "Collections: page movement"),
            AppStrings.pick("Thời lượng, độ tối, độ trượt của trang sau", "Duration, dim and parallax"),
            com.kyant.backdrop.catalog.CollLook.page.map { it.key }
        ),
        SettingsGroup(
            AppStrings.pick("Liquid Glass", "Liquid Glass"),
            AppStrings.pick("Chọn kiểu iOS 26 hoặc iOS 27, chỉnh viền sáng, viền đen, khúc xạ", "Pick the iOS 26 or iOS 27 look, tune light rim, dark rim and refraction"),
            listOf(KEY_GLASS_SHADOW, KEY_THUMB_BLACK, KEY_THUMB_BLACK_ALPHA, KEY_THUMB_BLACK_DARK, KEY_LIGHT_RIM_SCALE, KEY_DARK_RIM_TOP, KEY_DARK_RIM_WIDTH, KEY_DARK_RIM_WIDTH_TOP, KEY_DOCK_HL_BRIGHTNESS, KEY_DOCK_DARK_RIM, KEY_BTN_HL_BRIGHTNESS, KEY_BTN_DARK_RIM, KEY_VIEWER_HIGHLIGHT, KEY_HOLD_MENU_HL,
                KEY_DOCK_REFRACTION, KEY_BTN_REFRACTION, KEY_VIEWER_REFRACTION, KEY_HOLD_MENU_REFRACT),
            profilePicker = true
        ),
        SettingsGroup(
            AppStrings.pick("Menu ba chấm (trình xem ảnh)", "More menu (photo viewer)"),
            AppStrings.pick("Cách menu mở / đóng (tốc độ, độ nhòe chữ) và cách nó kéo giãn, sáng theo ngón tay", "How the menu opens and closes (speed, text blur) and how it stretches and lights up with the finger"),
            listOf(KEY_VMENU_SPEED, "vmenu_close_speed", "vmx_soft", "vmx_elastic", KEY_VMENU_NECK, KEY_VMENU_BLUR, KEY_VMENU_DELAY, KEY_VMENU_ICON, KEY_VMENU_LABEL, KEY_VMENU_WEIGHT, KEY_VMENU_BOUNCE, KEY_VMENU_DRAG, KEY_VMENU_STRETCH, KEY_VMENU_PRESS, KEY_VMENU_LIGHT, KEY_VMENU_LIGHT_R)
        ),
        SettingsGroup(
            AppStrings.pick("Menu ba chấm: kích thước và kính", "More menu: size and glass"),
            AppStrings.pick("Kích thước bảng, từng dòng, bóng chọn, đường kẻ và kính", "Size of the panel, rows, highlight, dividers and glass"),
            listOf("vmx_width", "vmx_corner", "vmx_x", "vmx_y", "vmx_pad", "vmx_top_row", "vmx_div", "vmx_row", "vmx_icon_gap", "vmx_row_icon", "vmx_row_text", "vmx_row_weight", "vmx_row_pad", "vmx_row_gap", "vmx_div_pad", "vmx_div_alpha", "vmx_pad_alpha", "vmx_pad_corner", "vmx_square", "vmx_side", "vmx_g_blur", "vmx_g_bend", "vmx_g_rim", "vmx_g_gray", "vmx_g_alpha", "vmx_warp")
        ),
        SettingsGroup(
            AppStrings.pick("Màu tab đang chọn", "Selected tab colour"),
            AppStrings.pick("Màu chữ và icon của tab đang chọn trong thanh dock: giao diện sáng, tối, và khi ảnh lướt qua phía sau", "Label and icon colour of the selected dock tab: light, dark, and when photos pass behind"),
            listOf(KEY_ACCN_COLOR_ON, KEY_ACCN_COLOR_LR, KEY_ACCN_COLOR_LG, KEY_ACCN_COLOR_LB, KEY_ACCN_COLOR_LA, KEY_ACCP_COLOR_LR, KEY_ACCP_COLOR_LG, KEY_ACCP_COLOR_LB, KEY_ACCP_COLOR_LA, KEY_ACCN_COLOR_DR, KEY_ACCN_COLOR_DG, KEY_ACCN_COLOR_DB, KEY_ACCN_COLOR_DA, KEY_ACCP_COLOR_DR, KEY_ACCP_COLOR_DG, KEY_ACCP_COLOR_DB, KEY_ACCP_COLOR_DA),
            colorPickers = listOf(
                ColorPickerSpec(AppStrings.pick("Tab đang chọn — sáng thường", "Selected tab — light normal"), KEY_ACCN_COLOR_LR, KEY_ACCN_COLOR_LG, KEY_ACCN_COLOR_LB, KEY_ACCN_COLOR_LA),
                ColorPickerSpec(AppStrings.pick("Tab đang chọn — sáng, ảnh phía sau", "Selected tab — light, photos behind"), KEY_ACCP_COLOR_LR, KEY_ACCP_COLOR_LG, KEY_ACCP_COLOR_LB, KEY_ACCP_COLOR_LA),
                ColorPickerSpec(AppStrings.pick("Tab đang chọn — tối thường", "Selected tab — dark normal"), KEY_ACCN_COLOR_DR, KEY_ACCN_COLOR_DG, KEY_ACCN_COLOR_DB, KEY_ACCN_COLOR_DA),
                ColorPickerSpec(AppStrings.pick("Tab đang chọn — tối, ảnh phía sau", "Selected tab — dark, photos behind"), KEY_ACCP_COLOR_DR, KEY_ACCP_COLOR_DG, KEY_ACCP_COLOR_DB, KEY_ACCP_COLOR_DA)
            )
        ),
        SettingsGroup(
            AppStrings.pick("Màu kính (RGB)", "Glass colour (RGB)"),
            AppStrings.pick("Bảng màu RGB và độ đặc riêng cho thanh dock và các nút, giao diện sáng và tối chỉnh riêng", "RGB colour and opacity for the dock and the buttons, light and dark set separately"),
            listOf(KEY_DOCK_COLOR_ON, KEY_DOCK_COLOR_LR, KEY_DOCK_COLOR_LG, KEY_DOCK_COLOR_LB, KEY_DOCK_COLOR_LA, KEY_DOCK_COLOR_DR, KEY_DOCK_COLOR_DG, KEY_DOCK_COLOR_DB, KEY_DOCK_COLOR_DA,
                KEY_BTN_COLOR_ON, KEY_BTN_COLOR_LR, KEY_BTN_COLOR_LG, KEY_BTN_COLOR_LB, KEY_BTN_COLOR_LA, KEY_BTN_COLOR_DR, KEY_BTN_COLOR_DG, KEY_BTN_COLOR_DB, KEY_BTN_COLOR_DA,
                KEY_CLOSE_COLOR_ON, KEY_CLOSE_COLOR_LR, KEY_CLOSE_COLOR_LG, KEY_CLOSE_COLOR_LB, KEY_CLOSE_COLOR_LA, KEY_CLOSE_COLOR_DR, KEY_CLOSE_COLOR_DG, KEY_CLOSE_COLOR_DB, KEY_CLOSE_COLOR_DA,
                KEY_THUMB_COLOR_ON, KEY_THUMB_COLOR_LR, KEY_THUMB_COLOR_LG, KEY_THUMB_COLOR_LB, KEY_THUMB_COLOR_LA, KEY_THUMB_COLOR_DR, KEY_THUMB_COLOR_DG, KEY_THUMB_COLOR_DB, KEY_THUMB_COLOR_DA),
            colorPickers = listOf(
                ColorPickerSpec(AppStrings.pick("Thanh dock — giao diện sáng", "Dock — light theme"), KEY_DOCK_COLOR_LR, KEY_DOCK_COLOR_LG, KEY_DOCK_COLOR_LB, KEY_DOCK_COLOR_LA),
                ColorPickerSpec(AppStrings.pick("Thanh dock — giao diện tối", "Dock — dark theme"), KEY_DOCK_COLOR_DR, KEY_DOCK_COLOR_DG, KEY_DOCK_COLOR_DB, KEY_DOCK_COLOR_DA),
                ColorPickerSpec(AppStrings.pick("Nút — giao diện sáng", "Buttons — light theme"), KEY_BTN_COLOR_LR, KEY_BTN_COLOR_LG, KEY_BTN_COLOR_LB, KEY_BTN_COLOR_LA),
                ColorPickerSpec(AppStrings.pick("Nút — giao diện tối", "Buttons — dark theme"), KEY_BTN_COLOR_DR, KEY_BTN_COLOR_DG, KEY_BTN_COLOR_DB, KEY_BTN_COLOR_DA),
                ColorPickerSpec(AppStrings.pick("Nút đóng và nút trong bảng — giao diện sáng", "Close and sheet buttons — light theme"), KEY_CLOSE_COLOR_LR, KEY_CLOSE_COLOR_LG, KEY_CLOSE_COLOR_LB, KEY_CLOSE_COLOR_LA),
                ColorPickerSpec(AppStrings.pick("Nút đóng và nút trong bảng — giao diện tối", "Close and sheet buttons — dark theme"), KEY_CLOSE_COLOR_DR, KEY_CLOSE_COLOR_DG, KEY_CLOSE_COLOR_DB, KEY_CLOSE_COLOR_DA),
                ColorPickerSpec(AppStrings.pick("Viên kính nổi — giao diện sáng", "Floating thumb — light theme"), KEY_THUMB_COLOR_LR, KEY_THUMB_COLOR_LG, KEY_THUMB_COLOR_LB, KEY_THUMB_COLOR_LA),
                ColorPickerSpec(AppStrings.pick("Viên kính nổi — giao diện tối", "Floating thumb — dark theme"), KEY_THUMB_COLOR_DR, KEY_THUMB_COLOR_DG, KEY_THUMB_COLOR_DB, KEY_THUMB_COLOR_DA)
            )
        ),
        SettingsGroup(
            AppStrings.pick("Bảng tài khoản", "Account sheet"),
            AppStrings.pick("Bảng mở bằng nút hình người ở Bộ sưu tập", "Opened by the person button in Collections"),
            listOf(KEY_ACCOUNT_GAP, KEY_ACCOUNT_BACK_RESIST, KEY_ACCOUNT_BOUNCE, KEY_ACCOUNT_SWIPE_STIFF, KEY_ACCOUNT_PAGE_DIM, KEY_ACCOUNT_CORNER, KEY_OPT_DESC_WEIGHT, KEY_OPT_DESC_SIZE)
        ),
        SettingsGroup(
            AppStrings.pick("Nút tick", "Tick buttons"),
            AppStrings.pick("Màu và độ đặc của mọi nút tick tròn: sắp xếp lại Bộ sưu tập, chú thích, thêm từ khoá", "Colour and opacity of every round tick button: rearranging Collections, captions, adding keywords"),
            listOf(KEY_COLL_TICK_R, KEY_COLL_TICK_G, KEY_COLL_TICK_B, KEY_COLL_TICK_A),
            colorPickers = listOf(
                ColorPickerSpec(AppStrings.pick("Nút tick", "Tick buttons"), KEY_COLL_TICK_R, KEY_COLL_TICK_G, KEY_COLL_TICK_B, KEY_COLL_TICK_A)
            )
        ),
        SettingsGroup(
            AppStrings.pick("Đường cong từng animation", "Curve of each animation"),
            AppStrings.pick("Mỗi animation có một đường cong riêng: trình xem ảnh, ấn giữ, tiêu đề, dock, thanh cuộn", "Every animation has its own curve: viewer, hold, header, dock, scroll bar"),
            emptyList(),
            curveSets = AnimCurves.all.map { it.title to listOf(it.keyX1, it.keyY1, it.keyX2, it.keyY2, it.keyMs) }
        ),
        SettingsGroup(
            AppStrings.pick("Thanh dock", "Dock"),
            AppStrings.pick("Độ trong suốt, cỡ icon, chữ, viền sáng, khúc xạ", "Transparency, icon size, labels, rim light, refraction"),
            listOf(
                KEY_DOCK_TRANSPARENCY, KEY_V_DOCK_LIGHT, KEY_V_DOCK_DARK, KEY_THUMB_TRANSPARENCY, KEY_ICON_SIZE, KEY_LABEL_SIZE,
                KEY_SAFE_ZONE_EXTRA, KEY_CHROMA_STRENGTH, KEY_CHROMA_TOP, KEY_DOCK_BLUR, KEY_THUMB_BLUR, KEY_TAB_FADE, KEY_TAB_LIFT, KEY_DOCK_HL_BRIGHTNESS, KEY_DOCK_DARK_RIM, KEY_DOCK_REFRACTION
            )
        ),
        SettingsGroup(
            AppStrings.pick("Tiêu đề", "Header"),
            AppStrings.pick("Vùng mờ phía trên và dòng chữ phụ", "Blurred band on top and the subtitle"),
            listOf(KEY_HEADER_BLUR, KEY_LEGACY_HEADER_DARKNESS, KEY_SUBTITLE_SIZE)
        ),
        SettingsGroup(
            AppStrings.pick("Các nút kính", "Glass buttons"),
            AppStrings.pick("Nút tìm kiếm và 2 nút cạnh tiêu đề", "Search button and the two title buttons"),
            listOf(
                KEY_SEARCH_TRANSPARENCY, KEY_SEARCH_LIGHT_LEVEL, KEY_SEARCH_DARK_LEVEL, KEY_SEARCH_BLUR, KEY_TOP_BUTTON_TRANSPARENCY, KEY_TOP_BUTTON_BLUR,
                KEY_TOP_BUTTON_LIGHT_LEVEL, KEY_TOP_BUTTON_DARK_LEVEL, KEY_BTN_HL_BRIGHTNESS, KEY_BTN_DARK_RIM,
                KEY_BTN_REFRACTION, KEY_BUTTON_DRAG_LIMIT, KEY_BUTTON_BOUNCE
            )
        ),
        SettingsGroup(
            AppStrings.pick("Lưới ảnh", "Photo grid"),
            AppStrings.pick("Độ nhạy chụm, thời gian đổi lưới, kéo quá mép, khung tháng", "Pinch sensitivity, zoom time, overscroll, month pill"),
            listOf(
                KEY_PINCH_SENSITIVITY, KEY_OVERSCROLL_SENSITIVITY, KEY_PILL_WEIGHT, KEY_PILL_RADIUS, KEY_HIDE_LIVE_VIDEO
            )
        ),
        SettingsGroup(
            AppStrings.pick("Ấn giữ ảnh", "Press and hold"),
            AppStrings.pick("Độ phóng to, độ tối xung quanh, rung, thời gian giữ, bo góc", "Zoom, dimming, shake, press time, corner radius"),
            listOf(KEY_HOLD_SCALE, KEY_HOLD_MARGIN, KEY_HOLD_DIM, KEY_HOLD_MS, KEY_HOLD_RADIUS,
                KEY_HOLD_MENU_BLUR, KEY_HOLD_MENU_LIGHT, KEY_HOLD_MENU_DARK, KEY_HOLD_DRAG_RESIST, KEY_HOLD_DRAG_SPEED,
                KEY_HOLD_MENU_HL, KEY_HOLD_MENU_REFRACT)
        ),
        SettingsGroup(
            AppStrings.pick("Trình xem ảnh", "Photo viewer"),
            AppStrings.pick("Cỡ, độ dài, độ trong suốt, mờ, kéo giãn, khúc xạ của các nút kính", "Size, width, transparency, blur, stretch, refraction of the glass buttons"),
            listOf(KEY_VIEWER_LIGHT, KEY_VIEWER_DARKC, KEY_VIEWER_RADIUS, KEY_VIEWER_PILL, KEY_VIEWER_LINE_GAP, KEY_VIEWER_L1_WEIGHT, KEY_VIEWER_L1_SIZE, KEY_VIEWER_L2_WEIGHT, KEY_VIEWER_L2_SIZE, KEY_VIEWER_TRANSPARENCY, KEY_VIEWER_BLUR, KEY_VIEWER_DRAG,
                KEY_VIEWER_REFRACTION, KEY_VIEWER_HIGHLIGHT,
                KEY_V_PREVIEW, KEY_V_TABS_W, KEY_V_TABS_H, KEY_VIEWER_OCR_BTN, KEY_V_ICON_OCR, KEY_V_MID_W, KEY_V_STRIP_SENS, KEY_V_STRIP_FRIC, KEY_V_STRIP_FLING, KEY_V_SWIPE, KEY_V_DISMISS, KEY_V_SCRUB_HALF, KEY_V_SCRUB_MIN, KEY_V_TIME_SIZE, KEY_V_TIME_WEIGHT, KEY_V_PLAY_W, KEY_V_PLAY_SHIFT, KEY_V_BAR_FILL, KEY_V_TIME_INSET, KEY_V_TIME_Y, KEY_V_BAR_THICK, KEY_V_BAR_THICK_SCRUB, KEY_V_ICON_PLAY)
        ),
        SettingsGroup(
            AppStrings.pick("Thông tin ảnh", "Photo info"),
            AppStrings.pick("Bảng thông tin file, ô chú thích, cỡ chữ, bo góc, nút đóng và tick", "File info panel, caption box, text sizes, corners, close and check buttons"),
            listOf(KEY_I_GAP, KEY_I_DIV1, KEY_I_DIV2, KEY_I_DIV3, KEY_I_GAP_DATE, KEY_I_GAP_LENS, KEY_I_ADD_SIZE, KEY_I_CAP_H, KEY_I_CAP_R, KEY_I_CAP_SIZE, KEY_I_CARD_R, KEY_I_ROW_X, KEY_I_ROW_Y, KEY_I_SIZE1, KEY_I_SIZE2, KEY_I_WEIGHT, KEY_I_BADGE, KEY_I_CLEAR, KEY_I_FILL_T, KEY_I_STAT_SIZE, KEY_I_STAT_W, KEY_I_PANEL_R)
        ),
        SettingsGroup(
            AppStrings.pick("Thanh trên của các bảng", "Top bar of the sheets"),
            AppStrings.pick("Độ mờ, độ đục và đường ngăn của bảng chia sẻ, bảng tài khoản", "Blur, solidity and divider of the share and account sheets"),
            listOf("sheetbar_blur", "sheetbar_tint", "sheetbar_start", "sheetbar_line_r", "sheetbar_line_g", "sheetbar_line_b", "sheetbar_line_a"),
            colorPickers = listOf(
                ColorPickerSpec(AppStrings.pick("Đường ngăn", "Divider line"), "sheetbar_line_r", "sheetbar_line_g", "sheetbar_line_b", "sheetbar_line_a")
            )
        ),
        SettingsGroup(
            AppStrings.pick("Bảng chia sẻ", "Share sheet"),
            AppStrings.pick("Bảng chia sẻ khi bấm nút chia sẻ: bo góc, lề, cỡ nút đóng và ảnh đã chọn", "The share sheet: corners, margin, close button and picked photo sizes"),
            listOf(KEY_SHARE_TOP, KEY_SHARE_SHEET_CORNER, KEY_SHARE_PAD, KEY_SHARE_BACK_PULL, KEY_SHARE_CLOSE_ICON, KEY_SHARE_OPT_H, KEY_SHARE_THUMB_R, KEY_SHARE_IMG_H, KEY_SHARE_IMG_GAP, KEY_SHARE_APP_ICON, KEY_SHARE_APP_GAP, KEY_SHARE_APP_TOP, KEY_SHARE_APP_LABEL, KEY_SHARE_APP_CORNER, KEY_SHARE_LABEL_WEIGHT, KEY_SHARE_LABEL_LIGHT, KEY_SHARE_DIV_THICK, KEY_SHARE_ROW_GAP, KEY_SHARE_CARD_CORNER, KEY_SHARE_OPT_TOP, KEY_SHARE_OPT_BACK_SCALE, KEY_SHARE_OPT_DIM)
        ),
        SettingsGroup(
            AppStrings.pick("Rung", "Haptics"),
            AppStrings.pick("Tất cả các kiểu rung và thời lượng rung", "Every kind of vibration and its length"),
            listOf(KEY_HOLD_SHAKE, KEY_HAPTIC_STRENGTH, KEY_V_HAPTIC, KEY_V_HAPTIC_DND, KEY_V_HAPTIC_MS)
        ),
        SettingsGroup(
            AppStrings.pick("Đường cong ấn giữ", "Hold curve"),
            AppStrings.pick("Kéo hai chấm để chỉnh animation phóng / thu ảnh khi ấn giữ", "Drag two dots to shape the hold open / close animation"),
            listOf(KEY_HOLD_OPEN),
            curveKeys = listOf(KEY_HOLD_X1, KEY_HOLD_Y1, KEY_HOLD_X2, KEY_HOLD_Y2)
        ),
        SettingsGroup(
            AppStrings.pick("Đường cong quay về", "Return curve"),
            AppStrings.pick("Kéo hai chấm để chỉnh animation ảnh bay về chỗ cũ sau kéo thả", "Drag two dots to shape the photo's flight back after drag and drop"),
            listOf(KEY_HOLD_RET_MS),
            curveKeys = listOf(KEY_HOLD_RET_X1, KEY_HOLD_RET_Y1, KEY_HOLD_RET_X2, KEY_HOLD_RET_Y2)
        ),
        SettingsGroup(
            AppStrings.pick("Đường cong zoom", "Zoom curve"),
            AppStrings.pick("Kéo hai chấm để chỉnh animation đổi lưới", "Drag two dots to shape the grid animation"),
            listOf(KEY_PINCH_DURATION),
            curveKeys = listOf(KEY_PINCH_X1, KEY_PINCH_Y1, KEY_PINCH_X2, KEY_PINCH_Y2)
        ),
        SettingsGroup(
            AppStrings.pick("Gỡ lỗi (tạm thời)", "Debug (temporary)"),
            AppStrings.pick("Số liệu khung hình, chữ gỡ lỗi", "Frame timings, debug text"),
            listOf(KEY_FRAME_STATS, KEY_DEBUG_HUD, KEY_TOUCH_DOTS, KEY_DEBUG_CLOSE_NOTE)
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

        setContent {
            // On a sub-page the back gesture pulls the page back, then goes up one level. On the main page
            // no callback is registered, so Android's own predictive back animation closes the activity.
            androidx.activity.compose.PredictiveBackHandler(enabled = nav.page != SettingsPage.Main) { progress ->
                try {
                    progress.collect { e -> nav.backProgress = e.progress }
                    nav.back()
                    nav.backProgress = 0f
                } catch (e: kotlin.coroutines.cancellation.CancellationException) {
                    nav.backProgress = 0f
                    throw e
                }
            }
            SettingsBackWrap(nav) {
            SettingsScreen(
                specs = buildSpecs(),
                initial = { prefs.getInt(it.key, it.default) },
                onChange = { spec, value -> prefs.edit().putInt(spec.key, value).apply() },
                licenses = licenses,
                groups = buildGroups(),
                presets = buildPresets(),
                presetKey = KEY_GLASS_PROFILE,
                profileStore = object : ProfileStore {
                    override fun save(profile: Int, values: Map<String, Int>) {
                        prefs.edit().apply {
                            values.forEach { (k, v) -> putInt("profile_${profile}_$k", v) }
                            putBoolean("profile_${profile}_saved", true)
                        }.apply()
                    }
                    override fun load(profile: Int, keys: List<String>): Map<String, Int>? {
                        if (!prefs.getBoolean("profile_${profile}_saved", false)) return null
                        return keys.mapNotNull { k ->
                            if (prefs.contains("profile_${profile}_$k")) k to prefs.getInt("profile_${profile}_$k", 0) else null
                        }.toMap()
                    }
                    override fun clear() {
                        val e = prefs.edit()
                        prefs.all.keys.filter { it.startsWith("profile_") }.forEach { e.remove(it) }
                        e.apply()
                    }
                },
                nav = nav
            )
            }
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
        const val KEY_DOCK_DARK_RIM = "dock_dark_rim"
        const val KEY_BTN_DARK_RIM = "btn_dark_rim"
        const val KEY_GLASS_PROFILE = "glass_profile"
        const val KEY_GLASS_SHADOW = "glass_shadow"
        const val KEY_DARK_RIM_TOP = "dark_rim_top"
        const val KEY_DARK_RIM_WIDTH = "dark_rim_width"
        const val KEY_DARK_RIM_WIDTH_TOP = "dark_rim_width_top"
        const val KEY_DOCK_COLOR_ON = "dock_color_on"
        const val KEY_DOCK_COLOR_LR = "dock_color_lr"
        const val KEY_DOCK_COLOR_LG = "dock_color_lg"
        const val KEY_DOCK_COLOR_LB = "dock_color_lb"
        const val KEY_DOCK_COLOR_LA = "dock_color_la"
        const val KEY_DOCK_COLOR_DR = "dock_color_dr"
        const val KEY_DOCK_COLOR_DG = "dock_color_dg"
        const val KEY_DOCK_COLOR_DB = "dock_color_db"
        const val KEY_DOCK_COLOR_DA = "dock_color_da"
        const val KEY_BTN_COLOR_ON = "btn_color_on"
        const val KEY_BTN_COLOR_LR = "btn_color_lr"
        const val KEY_BTN_COLOR_LG = "btn_color_lg"
        const val KEY_BTN_COLOR_LB = "btn_color_lb"
        const val KEY_BTN_COLOR_LA = "btn_color_la"
        const val KEY_BTN_COLOR_DR = "btn_color_dr"
        const val KEY_BTN_COLOR_DG = "btn_color_dg"
        const val KEY_BTN_COLOR_DB = "btn_color_db"
        const val KEY_BTN_COLOR_DA = "btn_color_da"
        const val KEY_THUMB_COLOR_ON = "thumb_color_on"
        const val KEY_THUMB_COLOR_LR = "thumb_color_lr"
        const val KEY_THUMB_COLOR_LG = "thumb_color_lg"
        const val KEY_THUMB_COLOR_LB = "thumb_color_lb"
        const val KEY_THUMB_COLOR_LA = "thumb_color_la"
        const val KEY_THUMB_COLOR_DR = "thumb_color_dr"
        const val KEY_THUMB_COLOR_DG = "thumb_color_dg"
        const val KEY_THUMB_COLOR_DB = "thumb_color_db"
        const val KEY_THUMB_COLOR_DA = "thumb_color_da"
        const val KEY_CHROMA_STRENGTH = "chroma_strength"
        const val KEY_CHROMA_TOP = "chroma_top"
        const val KEY_CLOSE_COLOR_ON = "close_color_on"
        const val KEY_CLOSE_COLOR_LR = "close_color_lr"
        const val KEY_CLOSE_COLOR_LG = "close_color_lg"
        const val KEY_CLOSE_COLOR_LB = "close_color_lb"
        const val KEY_CLOSE_COLOR_LA = "close_color_la"
        const val KEY_CLOSE_COLOR_DR = "close_color_dr"
        const val KEY_CLOSE_COLOR_DG = "close_color_dg"
        const val KEY_CLOSE_COLOR_DB = "close_color_db"
        const val KEY_CLOSE_COLOR_DA = "close_color_da"
        fun glassColorDefaults() = intArrayOf(248, 248, 248, 30, 24, 24, 26, 70)
        const val KEY_ACCN_COLOR_LR = "accn_color_lr"
        const val KEY_ACCN_COLOR_LG = "accn_color_lg"
        const val KEY_ACCN_COLOR_LB = "accn_color_lb"
        const val KEY_ACCN_COLOR_LA = "accn_color_la"
        const val KEY_ACCN_COLOR_DR = "accn_color_dr"
        const val KEY_ACCN_COLOR_DG = "accn_color_dg"
        const val KEY_ACCN_COLOR_DB = "accn_color_db"
        const val KEY_ACCN_COLOR_DA = "accn_color_da"
        const val KEY_ACCP_COLOR_LR = "accp_color_lr"
        const val KEY_ACCP_COLOR_LG = "accp_color_lg"
        const val KEY_ACCP_COLOR_LB = "accp_color_lb"
        const val KEY_ACCP_COLOR_LA = "accp_color_la"
        const val KEY_ACCP_COLOR_DR = "accp_color_dr"
        const val KEY_ACCP_COLOR_DG = "accp_color_dg"
        const val KEY_ACCP_COLOR_DB = "accp_color_db"
        const val KEY_ACCP_COLOR_DA = "accp_color_da"
        const val KEY_ACCN_COLOR_ON = "accn_color_on"
        fun accentNormalDefaults() = intArrayOf(0, 136, 255, 100, 69, 178, 255, 100)
        fun accentPhotosDefaults() = intArrayOf(126, 222, 252, 100, 126, 222, 252, 100)
        fun thumbColorDefaults() = intArrayOf(248, 248, 248, 30, 0, 0, 0, 70)
        const val KEY_LIGHT_RIM_SCALE = "light_rim_scale"
        const val KEY_DOCK_HL_BRIGHTNESS = "dock_hl_brightness"
        const val KEY_DOCK_REFRACTION = "dock_refraction"
        const val KEY_BTN_HL_BRIGHTNESS = "btn_hl_brightness"
        const val KEY_BTN_REFRACTION = "btn_refraction"
        const val KEY_PILL_WEIGHT = "pill_weight"
        const val KEY_TAB_FADE = "tab_fade_percent"
        const val KEY_HOLD_MENU_HL = "hold_menu_hl"
        const val KEY_HOLD_MENU_REFRACT = "hold_menu_refract"
        const val KEY_HOLD_RET_MS = "hold_ret_ms"
        const val KEY_HOLD_RET_X1 = "hold_ret_x1"
        const val KEY_HOLD_RET_Y1 = "hold_ret_y1"
        const val KEY_HOLD_RET_X2 = "hold_ret_x2"
        const val KEY_HOLD_RET_Y2 = "hold_ret_y2"
        const val KEY_HOLD_MENU_BLUR = "hold_menu_blur_dp"
        const val KEY_HOLD_MENU_LIGHT = "hold_menu_light_gray"
        const val KEY_HOLD_MENU_DARK = "hold_menu_dark_gray"
        const val KEY_HOLD_DRAG_RESIST = "hold_drag_resist"
        const val KEY_HOLD_DRAG_SPEED = "hold_drag_speed"
        const val KEY_DEBUG_HUD = "debug_hud"
        const val KEY_TOUCH_DOTS = "touch_dots"
        const val KEY_THUMB_BLACK = "thumb_black"
        const val KEY_ACCOUNT_TOP = "account_top"
        const val KEY_ACCOUNT_PERSON = "account_person"
        const val KEY_ACCOUNT_CHEVRON = "account_chevron"
        const val KEY_ACCOUNT_TEXT = "account_text"
        const val KEY_ACCOUNT_ROW = "account_row"
        const val KEY_ACCOUNT_GAP = "account_gap"
        const val KEY_ACCOUNT_BACK_RESIST = "account_back_resist"
        const val KEY_ACCOUNT_TEXT_INSET = "account_text_inset"
        const val KEY_THUMB_BLACK_ALPHA = "thumb_black_alpha"
        const val KEY_THUMB_BLACK_DARK = "thumb_black_dark"
        const val KEY_DEBUG_CLOSE_NOTE = "debug_close_note"
        const val KEY_HIDE_LIVE_VIDEO = "hide_live_video"
        const val KEY_VIEWER_LINE_GAP = "viewer_line_gap_dp"
        const val KEY_V_TIME_INSET = "viewer_time_inset_dp"
        const val KEY_V_TIME_Y = "viewer_time_offset_y_dp"
        const val KEY_V_BAR_THICK = "viewer_bar_thick_dp"
        const val KEY_V_BAR_THICK_SCRUB = "viewer_bar_thick_scrub_dp"
        const val KEY_V_STRIP_CENTER = "viewer_strip_center"
        const val KEY_V_DOCK_LIGHT = "viewer_dock_light_level"
        const val KEY_V_DOCK_DARK = "viewer_dock_dark_level"
        const val KEY_V_PLAY_W = "viewer_play_width_percent"
        const val KEY_V_PLAY_SHIFT = "viewer_play_shift_dp"
        const val KEY_V_MID_GAP = "viewer_mid_gap_dp"
        const val KEY_V_MID_W = "viewer_mid_w_dp"
        const val KEY_SHARE_TOP = "share_top"
        const val KEY_SHARE_CLOSE_ICON = "share_close_icon"
        const val KEY_SHARE_OPT_H = "share_opt_h"
        const val KEY_SHARE_IMG_H = "share_img_h"
        const val KEY_SHARE_IMG_GAP = "share_img_gap"
        const val KEY_SHARE_APP_ICON = "share_app_icon"
        const val KEY_SHARE_APP_GAP = "share_app_gap"
        const val KEY_SHARE_APP_TOP = "share_app_top"
        const val KEY_SHARE_APP_LABEL = "share_app_label"
        const val KEY_SHARE_APP_CORNER = "share_app_corner"
        const val KEY_SHARE_LABEL_WEIGHT = "share_label_weight"
        const val KEY_SHARE_LABEL_LIGHT = "share_label_light"
        const val KEY_SHARE_DIV_THICK = "share_div_thick"
        const val KEY_SHARE_ROW_GAP = "share_row_gap"
        const val KEY_SHARE_FADE = "share_fade"
        const val KEY_SHARE_CARD_CORNER = "share_card_corner"
        const val KEY_SHARE_OPT_TOP = "share_opt_top"
        const val KEY_ACCOUNT_BOUNCE = "account_bounce"
        const val KEY_ACCOUNT_SWIPE_STIFF = "account_swipe_stiff"
        const val KEY_ACCOUNT_PAGE_DIM = "account_page_dim"
        const val KEY_COLL_TICK_R = "coll_tick_r"
        const val KEY_COLL_TICK_G = "coll_tick_g"
        const val KEY_COLL_TICK_B = "coll_tick_b"
        const val KEY_COLL_TICK_A = "coll_tick_a"
        const val KEY_ACCOUNT_CORNER = "account_corner"
        const val KEY_OPT_DESC_WEIGHT = "opt_desc_weight"
        const val KEY_OPT_DESC_SIZE = "opt_desc_size"
        const val KEY_SHARE_OPT_BACK_SCALE = "share_opt_back_scale"
        const val KEY_SHARE_OPT_DIM = "share_opt_dim"
        const val KEY_SHARE_CHECK_ICON = "share_check_icon"
        const val KEY_SHARE_CHECK_SIZE = "share_check_size"
        const val KEY_SHARE_CHECK_RING = "share_check_ring"
        const val KEY_SHARE_BG_SCALE = "share_bg_scale"
        const val KEY_SHARE_BG_CORNER = "share_bg_corner"
        const val KEY_SHARE_SHEET_CORNER = "share_sheet_corner"
        const val KEY_SHARE_SHEET_H = "share_sheet_h"
        const val KEY_SHARE_PAD = "share_pad"
        const val KEY_SHARE_CLOSE = "share_close"
        const val KEY_SHARE_BACK_PULL = "share_back_pull"
        const val KEY_SHARE_THUMB_R = "share_thumb_r"
        const val KEY_VIEWER_OCR_BTN = "viewer_ocr_btn"
        const val KEY_V_ICON_OCR = "viewer_icon_ocr_dp"
        const val KEY_V_PREVIEW = "viewer_preview_px"
        const val KEY_V_TABS_W = "search_tabs_width_dp"
        const val KEY_V_TABS_H = "search_tabs_height_dp"
        const val KEY_V_MID_H = "viewer_mid_h_dp"
        const val KEY_I_SPLIT = "viewer_info_split_percent"
        const val KEY_I_PAD = "viewer_info_pad_dp"
        const val KEY_I_GAP = "viewer_info_gap_dp"
        const val KEY_I_DIV1 = "viewer_info_div1_dp"
        const val KEY_I_DIV2 = "viewer_info_div2_dp"
        const val KEY_I_DIV3 = "viewer_info_div3_dp"
        const val KEY_I_GAP_DATE = "viewer_info_gap_date_dp"
        const val KEY_I_GAP_LENS = "viewer_info_gap_lens_dp"
        const val KEY_I_ADD_SIZE = "viewer_add_btn_size_sp"
        const val KEY_I_ADD_WEIGHT = "viewer_add_btn_weight"
        const val KEY_I_CAP_H = "viewer_caption_height_dp"
        const val KEY_I_CAP_R = "viewer_caption_corner_dp"
        const val KEY_I_CAP_SIZE = "viewer_caption_size_sp"
        const val KEY_I_CARD_R = "viewer_info_card_corner_dp"
        const val KEY_I_ROW_X = "viewer_info_row_x_dp"
        const val KEY_I_ROW_Y = "viewer_info_row_y_dp"
        const val KEY_I_SIZE1 = "viewer_info_size1_sp"
        const val KEY_I_SIZE2 = "viewer_info_size2_sp"
        const val KEY_I_WEIGHT = "viewer_info_weight"
        const val KEY_I_BADGE = "viewer_info_badge_sp"
        const val KEY_I_CLEAR = "viewer_clear_icon_dp"
        const val KEY_I_CHECK = "viewer_check_icon_dp"
        const val KEY_I_FILL_T = "viewer_fill_transparency"
        const val KEY_V_BAR_FILL = "viewer_bar_fill_percent"
        const val KEY_V_HAPTIC_MS = "viewer_haptic_ms"
        const val KEY_V_HAPTIC_DND = "viewer_haptic_dnd_percent"
        const val KEY_V_STRIP_FLING = "viewer_strip_fling_percent"
        const val KEY_VIEWER_L2_SIZE = "viewer_l2_size_sp_v2"
        const val KEY_V_TIME_SIZE = "viewer_time_size_sp"
        const val KEY_V_TIME_WEIGHT = "viewer_time_weight"
        const val KEY_V_STRIP_SENS = "viewer_strip_sens_percent"
        const val KEY_V_STRIP_FRIC = "viewer_strip_friction_percent"
        const val KEY_V_HAPTIC = "viewer_haptic_percent"
        const val KEY_V_STRIP_H = "viewer_strip_height_dp"
        const val KEY_V_STRIP_GAP = "viewer_strip_gap_dp"
        const val KEY_V_SWIPE = "viewer_swipe_percent"
        const val KEY_V_DISMISS = "viewer_dismiss_dp"
        const val KEY_V_SCRUB_HALF = "viewer_scrub_half_dp"
        const val KEY_V_SCRUB_MIN = "viewer_scrub_min_percent"
        const val KEY_HOLD_OPEN = "hold_open_ms"
        const val KEY_HOLD_CLOSE = "hold_close_ms"
        const val KEY_HOLD_X1 = "hold_curve_x1"
        const val KEY_HOLD_Y1 = "hold_curve_y1"
        const val KEY_HOLD_X2 = "hold_curve_x2"
        const val KEY_HOLD_Y2 = "hold_curve_y2"
        const val KEY_VIEWER_RADIUS = "viewer_radius_dp"
        const val KEY_VIEWER_L1_WEIGHT = "viewer_l1_weight"
        const val KEY_VIEWER_L1_SIZE = "viewer_l1_size"
        const val KEY_VIEWER_L2_WEIGHT = "viewer_l2_weight"
        const val KEY_VIEWER_BACK = "viewer_back_dp"
        const val KEY_VIEWER_LIGHT = "viewer_light_gray"
        const val KEY_VIEWER_DARKC = "viewer_dark_gray"
        const val KEY_VIEWER_BUTTON = "viewer_button_dp"
        const val KEY_VIEWER_PILL = "viewer_pill_width_dp"
        const val KEY_VIEWER_TRANSPARENCY = "viewer_transparency_percent"
        const val KEY_VIEWER_BLUR = "viewer_blur_dp"
        const val KEY_VIEWER_DRAG = "viewer_drag_limit_dp"
        const val KEY_VIEWER_REFRACTION = "viewer_refraction_percent"
        const val KEY_VIEWER_HIGHLIGHT = "viewer_highlight_percent"
        const val KEY_VIEWER_OPEN = "viewer_open_ms"
        const val KEY_HOLD_SCALE = "hold_scale_percent"
        const val KEY_HOLD_DIM = "hold_dim_percent"
        const val KEY_HOLD_MARGIN = "hold_margin_dp"
        const val KEY_HOLD_SHAKE = "hold_shake_percent"
        const val KEY_HOLD_MS = "hold_ms"
        const val KEY_HOLD_RADIUS = "hold_radius_dp"
        const val KEY_THUMB_BLUR = "thumb_blur_dp"
        const val KEY_COLOR_FADE = "color_fade_ms"
        const val KEY_TAB_LIFT = "tab_lift_percent"
        const val KEY_PINCH_SENSITIVITY = "pinch_sensitivity"
        const val KEY_OVERSCROLL_SENSITIVITY = "overscroll_sensitivity"
        const val KEY_PINCH_DURATION = "pinch_duration_ms"
        const val KEY_SHARP10 = "thumb_sharp10_pct"
        const val KEY_V_ICON_SHARE = "viewer_icon_share_dp"
        const val KEY_V_ICON_HEART = "viewer_icon_heart_dp"
        const val KEY_V_ICON_INFO = "viewer_icon_info_dp"
        const val KEY_V_ICON_ADJUST = "viewer_icon_adjust_dp"
        const val KEY_V_ICON_DELETE = "viewer_icon_delete_dp"
        const val KEY_V_ICON_MORE = "viewer_icon_more_dp"
        const val KEY_V_ICON_PLAY = "viewer_icon_play_dp"
        const val KEY_I_STAT_SIZE = "viewer_stat_size_sp"
        const val KEY_I_STAT_W = "viewer_stat_weight"
        const val KEY_I_PANEL_R = "viewer_panel_corner_dp"
        const val KEY_SHARP20 = "thumb_sharp20_pct"
        const val KEY_PINCH_X1 = "pinch_curve_x1"
        const val KEY_PINCH_Y1 = "pinch_curve_y1"
        const val KEY_PINCH_X2 = "pinch_curve_x2"
        const val KEY_PINCH_Y2 = "pinch_curve_y2"
        const val KEY_BUTTON_DRAG_LIMIT = "button_drag_limit_dp"
        const val KEY_FRAME_STATS = "frame_stats"
        const val KEY_BUTTON_BOUNCE = "button_bounce"
        const val KEY_TOP_BUTTON_BLUR = "top_button_blur_dp"
        const val KEY_DOCK_BLUR = "dock_blur_dp"
        const val KEY_SAFE_ZONE_EXTRA = "safe_zone_extra_dp"
        const val KEY_VMENU_BOUNCE = "vmenu_bounce"
        const val KEY_VMENU_ICON = "vmenu_icon"
        const val KEY_VMENU_LABEL = "vmenu_label"
        const val KEY_VMENU_WEIGHT = "vmenu_weight"
        const val KEY_VMENU_DRAG = "vmenu_drag"
        const val KEY_VMENU_STRETCH = "vmenu_stretch"
        const val KEY_VMENU_PRESS = "vmenu_press"
        const val KEY_VMENU_LIGHT = "vmenu_light"
        const val KEY_VMENU_LIGHT_R = "vmenu_light_r"
        const val KEY_VMENU_SPEED = "vmenu_speed"
        const val KEY_VMENU_NECK = "vmenu_neck"
        const val KEY_VMENU_BLUR = "vmenu_blur"
        const val KEY_VMENU_DELAY = "vmenu_delay"
        const val KEY_LEGACY_HEADER_DARKNESS = "legacy_header_darkness"
        const val KEY_HAPTIC_STRENGTH = "haptic_strength"
        const val KEY_PILL_RADIUS = "pill_radius_dp"
        const val KEY_TOP_BUTTON_TRANSPARENCY = "top_button_transparency_percent"
        const val KEY_TOP_BUTTON_LIGHT_LEVEL = "top_button_light_level"
        const val KEY_TOP_BUTTON_DARK_LEVEL = "top_button_dark_level"
        const val KEY_HEADER_DARKNESS = "header_darkness_percent"
        const val KEY_SUBTITLE_WEIGHT = "subtitle_weight"
        const val KEY_SEARCH_TRANSPARENCY = "search_transparency_percent"
        const val KEY_SEARCH_LIGHT_LEVEL = "search_light_level"
        const val KEY_SEARCH_DARK_LEVEL = "search_dark_level"
        const val KEY_SEARCH_BLUR = "search_blur_dp"
    }
}
