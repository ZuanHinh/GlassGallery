package com.kyant.backdrop.catalog

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue

/** One animation's own cubic Bézier curve (values 0..100 = 0..1), adjustable in the settings. */
class AnimCurve(
    val id: String,
    val title: String,
    val x1d: Int, val y1d: Int, val x2d: Int, val y2d: Int,
    val msd: Int
) {
    var x1 by mutableFloatStateOf(x1d.toFloat())
    var y1 by mutableFloatStateOf(y1d.toFloat())
    var x2 by mutableFloatStateOf(x2d.toFloat())
    var y2 by mutableFloatStateOf(y2d.toFloat())
    /** How long the animation takes (ms). */
    var ms by mutableFloatStateOf(msd.toFloat())
    val durationMs: Int get() = ms.toInt().coerceAtLeast(40)

    fun easing() = CubicBezierEasing(x1 / 100f, y1 / 100f, x2 / 100f, y2 / 100f)

    val keyX1 get() = "curve_${id}_x1"
    val keyY1 get() = "curve_${id}_y1"
    val keyX2 get() = "curve_${id}_x2"
    val keyY2 get() = "curve_${id}_y2"
    val keyMs get() = "curve_${id}_ms"
}

/** Every animation that has a curve of its own. */
object AnimCurves {
    val viewerOpen = AnimCurve("viewerOpen", AppStrings.pick("Mở trình xem ảnh", "Open the photo viewer"), 0, 100, 0, 100, DockSettings.DEFAULT_VIEWER_OPEN_MS)
    val viewerClose = AnimCurve("viewerClose", AppStrings.pick("Đóng trình xem ảnh", "Close the photo viewer"), 0, 100, 0, 100, DockSettings.DEFAULT_VIEWER_OPEN_MS)
    val viewerImmersive = AnimCurve("viewerImmersive", AppStrings.pick("Nền đen khi chạm vào ảnh", "Black background on tap"), 0, 100, 0, 100, 260)
    val viewerPage = AnimCurve("viewerPage", AppStrings.pick("Trượt sang ảnh khác sau khi vuốt", "Sliding to another photo"), 0, 100, 0, 100, 260)
    val viewerInfo = AnimCurve("viewerInfo", AppStrings.pick("Mở / đóng thông tin ảnh", "Open / close photo info"), 0, 100, 0, 100, 280)
    val viewerBack = AnimCurve("viewerBack", AppStrings.pick("Huỷ cử chỉ Back", "Cancelling the back gesture"), 0, 100, 0, 100, 220)
    val viewerDoubleTap = AnimCurve("viewerDoubleTap", AppStrings.pick("Chạm đúp phóng to", "Double-tap zoom"), 0, 100, 0, 100, 260)
    val viewerCaption = AnimCurve("viewerCaption", AppStrings.pick("Thanh thời gian khi nhập chú thích", "Time bar while typing a caption"), 40, 0, 20, 100, 180)
    val viewerScrub = AnimCurve("viewerScrub", AppStrings.pick("Thanh video giãn ra khi tua", "Video bar growing while scrubbing"), 40, 0, 20, 100, 220)
    val holdClose = AnimCurve("holdClose", AppStrings.pick("Thu ảnh khi thả ấn giữ", "Closing the press-and-hold preview"), 20, 90, 20, 100, DockSettings.DEFAULT_HOLD_CLOSE_V)
    val holdFade = AnimCurve("holdFade", AppStrings.pick("Ảnh mờ dần sau kéo thả", "Photo fading after drag and drop"), 40, 0, 20, 100, 160)
    val holdPill = AnimCurve("holdPill", AppStrings.pick("Viên chọn trong menu ấn giữ", "Highlight in the hold menu"), 40, 0, 20, 100, 120)
    val shareSheet = AnimCurve("shareSheet", AppStrings.pick("Mở / đóng bảng chia sẻ", "Open / close the share sheet"), 32, 72, 0, 100, 420)
    val keywordSheet = AnimCurve("keywordSheet", AppStrings.pick("Mở / đóng bảng từ khoá", "Open / close the keywords sheet"), 32, 72, 0, 100, 420)
    val shareBack = AnimCurve("shareBack", AppStrings.pick("Bảng chia sẻ khi thả tay Back", "Share sheet on releasing back"), 32, 72, 0, 100, 300)
    val accountSheet = AnimCurve("accountSheet", AppStrings.pick("Mở / đóng bảng tài khoản", "Open / close the account sheet"), 32, 72, 0, 100, 420)
    val accountBack = AnimCurve("accountBack", AppStrings.pick("Bảng tài khoản khi Back / thả tay", "Account sheet on back / releasing"), 32, 72, 0, 100, 300)
    val accountPage = AnimCurve("accountPage", AppStrings.pick("Chuyển trang trong bảng tài khoản", "Pages inside the account sheet"), 32, 72, 0, 100, 380)
    val shareOptions = AnimCurve("shareOptions", AppStrings.pick("Mở / đóng bảng tùy chọn chia sẻ", "Open / close the share options sheet"), 32, 72, 0, 100, 420)
    val headerButtons = AnimCurve("headerButtons", AppStrings.pick("Hai nút cạnh tiêu đề đổi màu", "Header buttons changing colour"), 40, 0, 20, 100, 300)
    val dockColor = AnimCurve("dockColor", AppStrings.pick("Đổi màu nền thanh dock", "Dock background colour change"), 40, 0, 20, 100, DockSettings.DEFAULT_COLOR_FADE_MS)
    val dockIcon = AnimCurve("dockIcon", AppStrings.pick("Đổi màu biểu tượng thanh dock", "Dock icon colour change"), 40, 0, 20, 100, DockSettings.DEFAULT_COLOR_FADE_MS)
    val scrollFade = AnimCurve("scrollFade", AppStrings.pick("Thanh cuộn hiện / ẩn", "Scroll bar fading"), 40, 0, 20, 100, 220)
    val scrollWidth = AnimCurve("scrollWidth", AppStrings.pick("Thanh cuộn dày ra khi giữ", "Scroll bar widening when held"), 40, 0, 20, 100, 120)

    val all: List<AnimCurve> = listOf(viewerOpen, viewerClose, viewerImmersive, viewerPage, viewerInfo, viewerBack, viewerDoubleTap, viewerCaption, viewerScrub, shareSheet, keywordSheet, shareBack, accountSheet, accountBack, accountPage, shareOptions, holdClose, holdFade, holdPill, headerButtons, dockColor, dockIcon, scrollFade, scrollWidth)
}
