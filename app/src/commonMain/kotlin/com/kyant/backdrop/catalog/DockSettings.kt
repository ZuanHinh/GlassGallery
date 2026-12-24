package com.kyant.backdrop.catalog

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

/** Live settings for the bottom dock and header. Updated by the host app (see MainActivity). */
/** A custom RGBA glass colour, set separately for the light and the dark theme (alpha in percent). */
class GlassColor(
    lr: Int, lg: Int, lb: Int, la: Int,
    dr: Int, dg: Int, db: Int, da: Int
) {
    var on by mutableStateOf(false)
    var lightR by mutableIntStateOf(lr)
    var lightG by mutableIntStateOf(lg)
    var lightB by mutableIntStateOf(lb)
    var lightA by mutableIntStateOf(la)
    var darkR by mutableIntStateOf(dr)
    var darkG by mutableIntStateOf(dg)
    var darkB by mutableIntStateOf(db)
    var darkA by mutableIntStateOf(da)

    fun color(dark: Boolean): Color =
        if (dark) Color(darkR / 255f, darkG / 255f, darkB / 255f, darkA / 100f)
        else Color(lightR / 255f, lightG / 255f, lightB / 255f, lightA / 100f)
}

object DockSettings {
    const val DEFAULT_DOCK_TRANSPARENCY_PERCENT = 90
    const val DEFAULT_THUMB_TRANSPARENCY_PERCENT = 75
    const val DEFAULT_ICON_SIZE_DP = 28
    const val DEFAULT_LABEL_SIZE_SP = 12
    const val DEFAULT_HEADER_BLUR_DP = 18
    const val DEFAULT_ICON_OFFSET_DP = -8
    const val DEFAULT_TITLE_WEIGHT = 700
    const val DEFAULT_LABEL_WEIGHT = 550
    const val DEFAULT_SELECT_WEIGHT = 475
    const val DEFAULT_SUBTITLE_SIZE_SP = 14
    const val DEFAULT_SUBTITLE_WEIGHT = 610
    const val BOLD_SUBTITLE_WEIGHT = 800
    const val DEFAULT_HEADER_DARKNESS_PERCENT = 100
    const val DEFAULT_PILL_RADIUS_DP = 10
    /** Month pill background opacity: fixed at 85%. */
    const val PILL_OPACITY = 0.85f
    const val DEFAULT_DOCK_DARK_RIM = 35
    const val DEFAULT_GLASS_SHADOW = 100
    const val DEFAULT_LIGHT_RIM_SCALE = 100
    const val DEFAULT_DARK_RIM_TOP = 35
    const val DEFAULT_ACCOUNT_TOP = 10
    const val DEFAULT_ACCOUNT_PERSON = 48
    const val DEFAULT_ACCOUNT_CHEVRON = 7
    const val DEFAULT_ACCOUNT_TEXT = 17
    const val DEFAULT_ACCOUNT_ROW = 54
    const val DEFAULT_ACCOUNT_GAP = 36
    const val DEFAULT_ACCOUNT_BACK_RESIST = 50
    const val DEFAULT_SHARE_OPT_TOP = 44
    const val DEFAULT_ACCOUNT_BOUNCE = 50
    const val DEFAULT_ACCOUNT_SWIPE_STIFF = 260
    const val DEFAULT_ACCOUNT_PAGE_DIM = 18
    // Tick button while rearranging Collections: blue 0A84FF, fully opaque
    const val DEFAULT_COLL_TICK_R = 10
    const val DEFAULT_COLL_TICK_G = 132
    const val DEFAULT_COLL_TICK_B = 255
    const val DEFAULT_COLL_TICK_A = 100
    const val DEFAULT_ACCOUNT_CORNER = 28
    const val DEFAULT_OPT_DESC_WEIGHT = 400
    const val DEFAULT_OPT_DESC_SIZE = 15
    const val DEFAULT_SHARE_OPT_BACK_SCALE = 94
    const val DEFAULT_SHARE_OPT_DIM = 25
    const val DEFAULT_ACCOUNT_TEXT_INSET = 19
    const val DEFAULT_THUMB_BLACK = 0
    const val DEFAULT_THUMB_BLACK_ALPHA = 90
    const val DEFAULT_THUMB_BLACK_DARK = 90
    const val DEFAULT_DEBUG_CLOSE_NOTE = 0
    /** Dark rim width in tenths of a dp. */
    const val DEFAULT_DARK_RIM_WIDTH = 15
    /** Dark rim width of the top and bottom edges in tenths of a dp. */
    const val DEFAULT_DARK_RIM_WIDTH_TOP = 15
    const val DEFAULT_BTN_DARK_RIM = 35
    const val DEFAULT_HIGHLIGHT_BRIGHTNESS = 100
    const val DEFAULT_REFRACTION_PERCENT = 100
    const val DEFAULT_PILL_WEIGHT = 500
    const val DEFAULT_PINCH_SENSITIVITY = 100
    const val DEFAULT_TAB_FADE_PERCENT = 20
    const val DEFAULT_HOLD_SCALE_PERCENT = 200
    const val DEFAULT_HOLD_DIM_PERCENT = 80
    const val DEFAULT_HOLD_SHAKE_PERCENT = 100
    const val DEFAULT_HOLD_MS = 400
    const val DEFAULT_HOLD_MENU_HL_V = 100
    const val DEFAULT_HOLD_MENU_REFRACT_V = 100
    const val DEFAULT_HOLD_RET_MS_V = 450
    const val DEFAULT_HOLD_RET_X1_V = 20
    const val DEFAULT_HOLD_RET_Y1_V = 90
    const val DEFAULT_HOLD_RET_X2_V = 20
    const val DEFAULT_HOLD_RET_Y2_V = 100
    const val DEFAULT_HOLD_MENU_BLUR_V = 8
    const val DEFAULT_HOLD_MENU_LIGHT_V = 100
    const val DEFAULT_HOLD_MENU_DARK_V = 11
    const val DEFAULT_HOLD_DRAG_RESIST_V = 50
    const val DEFAULT_HOLD_DRAG_SPEED_V = 1800
    const val DEFAULT_DEBUG_HUD = 0
    const val DEFAULT_TOUCH_DOTS = 0
    const val DEFAULT_HIDE_LIVE_VIDEO = 1
    const val DEFAULT_VIEWER_LINE_GAP_DP = 2
    const val DEFAULT_VIEWER_HAPTIC_DND_PERCENT = 70
    const val DEFAULT_VIEWER_TIME_INSET_DP = 0
    const val DEFAULT_VIEWER_TIME_OFFSET_Y_DP = 0
    const val DEFAULT_VIEWER_BAR_THICK_DP = 4
    const val DEFAULT_VIEWER_BAR_THICK_SCRUB_DP = 10
    const val DEFAULT_VIEWER_STRIP_CENTER = 1
    // 72%: at 10% opacity it tints a white background to #F8F8F8, so the dock never turns pure white
    const val DEFAULT_DOCK_LIGHT_LEVEL = 72
    const val DEFAULT_DOCK_DARK_LEVEL = 17
    const val DEFAULT_VIEWER_PLAY_WIDTH_PERCENT = 76
    const val DEFAULT_VIEWER_PLAY_SHIFT_DP = 2
    const val DEFAULT_VIEWER_MID_GAP = 20
    const val DEFAULT_VIEWER_MID_W = 0
    const val DEFAULT_SHARE_TOP = 24
    const val DEFAULT_SHARE_CLOSE_ICON = 22
    const val DEFAULT_SHARE_OPT_H = 40
    const val DEFAULT_SHARE_IMG_H = 300
    const val DEFAULT_SHARE_IMG_GAP = 8
    const val DEFAULT_SHARE_APP_ICON = 60
    const val DEFAULT_SHARE_APP_GAP = 8
    const val DEFAULT_SHARE_APP_TOP = 16
    const val DEFAULT_SHARE_APP_LABEL = 12
    const val DEFAULT_SHARE_APP_CORNER = 22
    const val DEFAULT_SHARE_LABEL_WEIGHT = 400
    const val DEFAULT_SHARE_LABEL_LIGHT = 12
    const val DEFAULT_SHARE_DIV_THICK = 2
    const val DEFAULT_SHARE_ROW_GAP = 14
    const val DEFAULT_SHARE_FADE = 28
    const val DEFAULT_SHARE_CARD_CORNER = 22
    const val DEFAULT_SHARE_CHECK_ICON = 14
    const val DEFAULT_SHARE_CHECK_SIZE = 21
    const val DEFAULT_SHARE_CHECK_RING = 1
    const val DEFAULT_SHARE_BG_SCALE = 92
    const val DEFAULT_SHARE_BG_CORNER = 40
    const val DEFAULT_SHARE_SHEET_CORNER = 40
    const val DEFAULT_SHARE_SHEET_H = 88
    const val DEFAULT_SHARE_PAD = 20
    const val DEFAULT_SHARE_CLOSE = 44
    const val DEFAULT_SHARE_BACK_PULL = 15
    const val DEFAULT_SHARE_THUMB_R = 14
    const val DEFAULT_VIEWER_OCR_BTN = 47
    const val DEFAULT_VIEWER_ICON_OCR = 23
    const val DEFAULT_VIEWER_PREVIEW_PX = 1280
    const val DEFAULT_SEARCH_TABS_W = 300
    const val DEFAULT_SEARCH_TABS_H = 44
    const val DEFAULT_VIEWER_MID_H = 0
    const val DEFAULT_VIEWER_INFO_SPLIT = 50
    const val DEFAULT_VIEWER_INFO_PAD_DP = 19
    const val DEFAULT_VIEWER_INFO_GAP_DP = 14
    const val DEFAULT_VIEWER_DIV_DP = 0
    const val DEFAULT_VIEWER_GAP_DATE_DP = 3
    const val DEFAULT_VIEWER_GAP_LENS_DP = 3
    const val DEFAULT_VIEWER_ADD_SIZE = 19
    const val DEFAULT_VIEWER_ADD_WEIGHT = 400
    const val DEFAULT_VIEWER_CAPTION_HEIGHT_DP = 52
    const val DEFAULT_VIEWER_CAPTION_CORNER_DP = 26
    const val DEFAULT_VIEWER_CAPTION_SIZE = 19
    const val DEFAULT_VIEWER_INFO_CORNER_DP = 22
    const val DEFAULT_VIEWER_INFO_PAD_X_DP = 18
    const val DEFAULT_VIEWER_INFO_PAD_Y_DP = 14
    const val DEFAULT_VIEWER_INFO_SIZE1 = 17
    const val DEFAULT_VIEWER_INFO_SIZE2 = 16
    const val DEFAULT_VIEWER_INFO_WEIGHT = 500
    const val DEFAULT_VIEWER_INFO_BADGE_SIZE = 14
    const val DEFAULT_VIEWER_CLEAR_ICON_DP = 24
    const val DEFAULT_VIEWER_CHECK_ICON_DP = 27
    const val DEFAULT_VIEWER_FILL_TRANSPARENCY = 10
    const val DEFAULT_VIEWER_BAR_FILL_PERCENT = 55
    const val DEFAULT_HAPTIC_DURATION_MS = 10
    const val DEFAULT_VIEWER_STRIP_FLING_PERCENT = 100
    const val DEFAULT_VIEWER_TIME_SIZE = 15
    const val DEFAULT_VIEWER_TIME_WEIGHT = 500
    const val DEFAULT_VIEWER_STRIP_SENS_PERCENT = 100
    const val DEFAULT_VIEWER_STRIP_FRICTION_PERCENT = 100
    const val DEFAULT_VIEWER_HAPTIC_PERCENT = 50
    const val DEFAULT_VIEWER_STRIP_HEIGHT_DP = 32
    const val DEFAULT_VIEWER_STRIP_GAP_DP = 2
    const val DEFAULT_VIEWER_SWIPE_PERCENT = 25
    const val DEFAULT_VIEWER_DISMISS_DP = 120
    const val DEFAULT_VIEWER_SCRUB_HALF_DP = 80
    const val DEFAULT_VIEWER_SCRUB_MIN_PERCENT = 5
    const val DEFAULT_HOLD_OPEN_V = 350
    const val DEFAULT_HOLD_CLOSE_V = 300
    const val DEFAULT_HOLD_X1_V = 20
    const val DEFAULT_HOLD_Y1_V = 90
    const val DEFAULT_HOLD_X2_V = 20
    const val DEFAULT_HOLD_Y2_V = 100
    const val DEFAULT_VIEWER_RADIUS_V = 24
    const val DEFAULT_VIEWER_L1_WEIGHT_V = 600
    const val DEFAULT_VIEWER_L1_SIZE_V = 15
    const val DEFAULT_VIEWER_L2_WEIGHT_V = 500
    const val DEFAULT_VIEWER_L2_SIZE_V = 16
    const val DEFAULT_VIEWER_BUTTON_DP = 47
    const val DEFAULT_VIEWER_BACK_DP = 31
    const val DEFAULT_VIEWER_LIGHT_GRAY = 100
    const val DEFAULT_VIEWER_DARK_GRAY = 0
    const val DEFAULT_VIEWER_PILL_WIDTH_DP = 190
    const val DEFAULT_VIEWER_TRANSPARENCY_PERCENT = 100
    const val DEFAULT_VIEWER_BLUR_DP = 2
    const val DEFAULT_VIEWER_DRAG_LIMIT_DP = 14
    const val DEFAULT_VIEWER_REFRACTION_PERCENT = 100
    const val DEFAULT_VIEWER_HIGHLIGHT_PERCENT = 100
    const val DEFAULT_VIEWER_OPEN_MS = 350
    const val DEFAULT_THUMB_SHARP10 = 200
    const val DEFAULT_VIEWER_ICON_SHARE = 23
    const val DEFAULT_VIEWER_ICON_HEART = 23
    const val DEFAULT_VIEWER_ICON_INFO = 23
    const val DEFAULT_VIEWER_ICON_ADJUST = 23
    const val DEFAULT_VIEWER_ICON_DELETE = 23
    const val DEFAULT_VIEWER_ICON_MORE = 21
    const val DEFAULT_VIEWER_ICON_PLAY = 21
    const val DEFAULT_VIEWER_STAT_SIZE = 14
    const val DEFAULT_VIEWER_STAT_WEIGHT = 500
    const val DEFAULT_VIEWER_PANEL_CORNER = 0
    const val DEFAULT_THUMB_SHARP20 = 200
    const val DEFAULT_HOLD_MARGIN_DP = 36
    const val DEFAULT_HOLD_RADIUS_DP = 12
    const val DEFAULT_THUMB_BLUR_DP = 8
    const val DEFAULT_COLOR_FADE_MS = 450
    const val DEFAULT_TAB_LIFT_PERCENT = 15
    const val DEFAULT_OVERSCROLL_SENSITIVITY = 100
    const val DEFAULT_PINCH_DURATION_MS = 500
    const val DEFAULT_PINCH_X1 = 0
    const val DEFAULT_PINCH_Y1 = 100
    const val DEFAULT_PINCH_X2 = 0
    const val DEFAULT_PINCH_Y2 = 100
    const val DEFAULT_TOP_BUTTON_BLUR_DP = 2
    const val DEFAULT_BUTTON_BOUNCE_PERCENT = 60
    const val DEFAULT_BUTTON_DRAG_LIMIT_DP = 14
    const val DEFAULT_GAP_1_DP = 1
    const val DEFAULT_GAP_3_DP = 1
    const val DEFAULT_GAP_5_DP = 1
    const val DEFAULT_CORNER_1_DP = 0
    const val DEFAULT_CORNER_3_DP = 3
    const val DEFAULT_CORNER_5_DP = 3
    const val DEFAULT_DOCK_BLUR_DP = 8
    const val DEFAULT_LEGACY_HEADER_DARKNESS_PERCENT = 45
    const val DEFAULT_HAPTIC_STRENGTH_PERCENT = 60
    const val DEFAULT_TOP_BUTTON_SIZE_DP = 46
    const val DEFAULT_TOP_BUTTON_TRANSPARENCY_PERCENT = 100
    const val DEFAULT_TOP_BUTTON_LIGHT_LEVEL = 100
    const val DEFAULT_TOP_BUTTON_DARK_LEVEL = 0
    const val DEFAULT_SEARCH_TRANSPARENCY_PERCENT = 100
    const val DEFAULT_SEARCH_LIGHT_LEVEL = 100
    const val DEFAULT_SEARCH_DARK_LEVEL = 0
    const val DEFAULT_SEARCH_BLUR_DP = 2

    /** Opacity of the dock's glass tint: 0f = fully transparent, 1f = opaque. */
    var containerAlpha by mutableFloatStateOf(1f - DEFAULT_DOCK_TRANSPARENCY_PERCENT / 100f)

    /** Opacity of the tint seen by the floating thumb (the bubble shown while pressing). */
    var thumbAlpha by mutableFloatStateOf(1f - DEFAULT_THUMB_TRANSPARENCY_PERCENT / 100f)

    /** Size of the icons in the dock, in dp. */
    var iconSizeDp by mutableFloatStateOf(DEFAULT_ICON_SIZE_DP.toFloat())

    /** Vertical shift of the dock icons in dp: positive = down (closer to the label). */
    var iconOffsetDp by mutableFloatStateOf(DEFAULT_ICON_OFFSET_DP.toFloat())

    /** Size of the labels in the dock, in sp. */
    var labelSizeSp by mutableFloatStateOf(DEFAULT_LABEL_SIZE_SP.toFloat())

    /** Blur radius of the strongest header layer, in dp (0 = no blur). */
    var headerBlurDp by mutableFloatStateOf(DEFAULT_HEADER_BLUR_DP.toFloat())

    /** Font weight (100..900) of the big title at the top. */
    var titleWeight by mutableIntStateOf(DEFAULT_TITLE_WEIGHT)

    /** Font weight (100..900) of the dock labels. */
    var labelWeight by mutableIntStateOf(DEFAULT_LABEL_WEIGHT)
    var selectWeight by mutableIntStateOf(DEFAULT_SELECT_WEIGHT)

    /** Size of the small line under the page title, in sp. */
    var subtitleSizeSp by mutableFloatStateOf(DEFAULT_SUBTITLE_SIZE_SP.toFloat())

    /** Font weight (100..900) of the small line under the title. */
    var subtitleWeight by mutableIntStateOf(DEFAULT_SUBTITLE_WEIGHT)

    /** True when the phone's Bold text setting is on (set by the host app). */
    var boldText by mutableStateOf(false)

    /** Debug: a red dot follows every finger on the screen. */
    var touchDots by mutableFloatStateOf(0f)

    /** Hide the short .MOV of an iPhone Live Photo from the grid (1 = hide). Read when the library loads. */
    var hideLiveVideo by mutableFloatStateOf(1f)

    /** Corner radius of the month pill, in dp. */
    var pillRadiusDp by mutableFloatStateOf(DEFAULT_PILL_RADIUS_DP.toFloat())

    /** Glass shadow strength, percent (0 = none). */
    var glassShadowPercent by mutableFloatStateOf(DEFAULT_GLASS_SHADOW.toFloat())

    /** The floating glass thumb (selected tab, search slider) is solid black (iOS 27 look). */
    var thumbBlack by mutableFloatStateOf(DEFAULT_THUMB_BLACK.toFloat())

    /** Opacity of the black thumb, percent. */
    var thumbBlackAlpha by mutableFloatStateOf(DEFAULT_THUMB_BLACK_ALPHA.toFloat())

    /** How much the picture seen through the black thumb is darkened first, percent. */
    var thumbBlackDark by mutableFloatStateOf(DEFAULT_THUMB_BLACK_DARK.toFloat())

    /** Debug: show a note each time the photo viewer closes and why. */
    var debugCloseNote by mutableFloatStateOf(DEFAULT_DEBUG_CLOSE_NOTE.toFloat())

    /** How far down the account sheet starts, percent of the screen height. */
    var accountTop by mutableFloatStateOf(0.8f)
    var accountPerson by mutableFloatStateOf(DEFAULT_ACCOUNT_PERSON.toFloat())
    var accountChevron by mutableFloatStateOf(DEFAULT_ACCOUNT_CHEVRON.toFloat())
    var accountText by mutableFloatStateOf(DEFAULT_ACCOUNT_TEXT.toFloat())
    var accountRow by mutableFloatStateOf(DEFAULT_ACCOUNT_ROW.toFloat())
    var accountGap by mutableFloatStateOf(DEFAULT_ACCOUNT_GAP.toFloat())
    var accountBackResist by mutableFloatStateOf(DEFAULT_ACCOUNT_BACK_RESIST.toFloat())
    var shareOptTop by mutableFloatStateOf(DEFAULT_SHARE_OPT_TOP.toFloat())
    var accountBounce by mutableFloatStateOf(DEFAULT_ACCOUNT_BOUNCE.toFloat())
    var accountSwipeStiff by mutableFloatStateOf(DEFAULT_ACCOUNT_SWIPE_STIFF.toFloat())
    var accountPageDim by mutableFloatStateOf(DEFAULT_ACCOUNT_PAGE_DIM.toFloat())
    var collTickR by mutableIntStateOf(DEFAULT_COLL_TICK_R)
    var collTickG by mutableIntStateOf(DEFAULT_COLL_TICK_G)
    var collTickB by mutableIntStateOf(DEFAULT_COLL_TICK_B)
    var collTickA by mutableIntStateOf(DEFAULT_COLL_TICK_A)
    /** Colour (with its own opacity) of every round tick button in the app. */
    fun tickColor(): Color = Color(collTickR / 255f, collTickG / 255f, collTickB / 255f, collTickA / 100f)
    var accountCorner by mutableFloatStateOf(DEFAULT_ACCOUNT_CORNER.toFloat())
    var optDescWeight by mutableFloatStateOf(DEFAULT_OPT_DESC_WEIGHT.toFloat())
    var optDescSize by mutableFloatStateOf(DEFAULT_OPT_DESC_SIZE.toFloat())
    var shareOptBackScale by mutableFloatStateOf(DEFAULT_SHARE_OPT_BACK_SCALE.toFloat())
    var shareOptDim by mutableFloatStateOf(DEFAULT_SHARE_OPT_DIM.toFloat())
    var accountTextInset by mutableFloatStateOf(DEFAULT_ACCOUNT_TEXT_INSET.toFloat())

    /** Custom colour of the dock (off = the brightness and transparency sliders decide). */
    val dockColor = GlassColor(248, 248, 248, 30, 24, 24, 26, 70)

    /** Custom colour of the round buttons, the search bar and the hold menu. */
    val buttonColor = GlassColor(248, 248, 248, 30, 24, 24, 26, 70)
    // Close buttons and the buttons inside sheets and the photo viewer
    val closeColor = GlassColor(248, 248, 248, 30, 24, 24, 26, 70)

    /** Colour of the floating thumb of the dock and of the Photos / Collections bar. */
    val thumbColor = GlassColor(248, 248, 248, 30, 0, 0, 0, 70)

    /** Colour of the selected tab: normal, and when photos pass behind the dock (light / dark theme each). `.on` of the first one switches both on. */
    val accentNormal = GlassColor(0, 136, 255, 100, 69, 178, 255, 100)
    val accentPhotos = GlassColor(126, 222, 252, 100, 126, 222, 252, 100)

    /** Chromatic aberration of the thumb, percent, and how much of it stays at the top edge, percent. */
    var chromaStrength by mutableFloatStateOf(100f)
    var chromaTop by mutableFloatStateOf(100f)

    /** Dark rim width of the left and right edges, dp. */
    var darkRimWidth by mutableFloatStateOf(DEFAULT_DARK_RIM_WIDTH / 10f)

    /** Dark rim width of the top and bottom edges, dp. */
    var darkRimWidthTop by mutableFloatStateOf(DEFAULT_DARK_RIM_WIDTH_TOP / 10f)

    /** Dark rim on the top and bottom edges, percent of the side rim's strength. */
    var darkRimTopPercent by mutableFloatStateOf(DEFAULT_DARK_RIM_TOP.toFloat())

    /** In the light theme the dark rim is this percent of its normal strength. */
    var lightRimScale by mutableFloatStateOf(DEFAULT_LIGHT_RIM_SCALE.toFloat())

    /** Dock: dark rim strength, percent. */
    var dockDarkRim by mutableFloatStateOf(DEFAULT_DOCK_DARK_RIM.toFloat())

    /** Dock: rim light brightness, percent (100 = default). */
    var dockHighlightBrightness by mutableFloatStateOf(DEFAULT_HIGHLIGHT_BRIGHTNESS.toFloat())

    /** Dock: refraction strength, percent (100 = default). */
    var dockRefractionPercent by mutableFloatStateOf(DEFAULT_REFRACTION_PERCENT.toFloat())

    /** Buttons (search, title buttons, viewer, share sheet, menu): dark rim strength, percent. */
    var buttonDarkRim by mutableFloatStateOf(DEFAULT_BTN_DARK_RIM.toFloat())

    /** Buttons: rim light brightness, percent. */
    var buttonHighlightBrightness by mutableFloatStateOf(DEFAULT_HIGHLIGHT_BRIGHTNESS.toFloat())

    /** Buttons: refraction strength, percent. */
    var buttonRefractionPercent by mutableFloatStateOf(DEFAULT_REFRACTION_PERCENT.toFloat())

    /** Font weight (100..900) of the month pill (10 per row). */
    var pillWeight by mutableIntStateOf(DEFAULT_PILL_WEIGHT)

    /** How strongly a pinch changes the zoom, percent (100 = default). */
    var buttonDragLimitDp by mutableFloatStateOf(DEFAULT_BUTTON_DRAG_LIMIT_DP.toFloat())
    var buttonBouncePercent by mutableFloatStateOf(DEFAULT_BUTTON_BOUNCE_PERCENT.toFloat())
    /** Spring damping for the glass buttons: 0% bounce = 1.0 (none), 100% = 0.2 (very bouncy). */
    val buttonDampingRatio: Float get() = 1f - 0.8f * (buttonBouncePercent / 100f)
    var topButtonBlurDp by mutableFloatStateOf(DEFAULT_TOP_BUTTON_BLUR_DP.toFloat())
    var dockBlurDp by mutableFloatStateOf(DEFAULT_DOCK_BLUR_DP.toFloat())

    // The "more" menu of the viewer: how it follows a finger
    var viewerMenuBounce by mutableFloatStateOf(40f)
    var viewerMenuIconDp by mutableFloatStateOf(26f)
    var viewerMenuLabelSp by mutableFloatStateOf(12f)
    var viewerMenuLabelWeight by mutableFloatStateOf(400f)
    var viewerMenuDragLimitDp by mutableFloatStateOf(24f)
    var viewerMenuStretchDp by mutableFloatStateOf(14f)
    var viewerMenuPressDp by mutableFloatStateOf(6f)
    var viewerMenuLightPercent by mutableFloatStateOf(15f)
    var viewerMenuLightRadiusPercent by mutableFloatStateOf(150f)
    /** How fast the more menu opens and closes (100 = as in the recording it follows). */
    var viewerMenuSpeedPercent by mutableFloatStateOf(160f)
    var viewerMenuClosePercent by mutableFloatStateOf(200f)
    /** How blurred the text is while the menu opens and closes (100 = as in the recording). */
    var viewerMenuBlurPercent by mutableFloatStateOf(100f)
    /** How long the button shows its pressed look before the menu starts to come out. */
    var viewerMenuDelayMs by mutableFloatStateOf(120f)
    var viewerMenuNeckPercent by mutableFloatStateOf(100f)
    var vmSoft by mutableFloatStateOf(100f)
    var vmElastic by mutableFloatStateOf(100f)

    // Size and glass of the "more" menu
    var vmW by mutableFloatStateOf(250f)
    var vmCorner by mutableFloatStateOf(30f)
    var vmX by mutableFloatStateOf(0f)
    var vmY by mutableFloatStateOf(0f)
    var vmPad by mutableFloatStateOf(6f)
    var vmTopRow by mutableFloatStateOf(76f)
    var vmDiv by mutableFloatStateOf(10f)
    var vmRow by mutableFloatStateOf(46f)
    var vmGap by mutableFloatStateOf(6f)
    var vmRowIcon by mutableFloatStateOf(22f)
    var vmRowText by mutableFloatStateOf(16f)
    var vmRowWeight by mutableFloatStateOf(400f)
    var vmRowPad by mutableFloatStateOf(14f)
    var vmRowGap by mutableFloatStateOf(14f)
    var vmDivPad by mutableFloatStateOf(22f)
    var vmDivAlpha by mutableFloatStateOf(18f)
    var vmPadAlpha by mutableFloatStateOf(14f)
    var vmPadCorner by mutableFloatStateOf(22f)
    var vmSquare by mutableFloatStateOf(74f)
    var vmSide by mutableFloatStateOf(8f)
    var vmGlassBlur by mutableFloatStateOf(100f)
    var vmGlassBend by mutableFloatStateOf(100f)
    var vmGlassRim by mutableFloatStateOf(100f)
    var vmGlassGray by mutableFloatStateOf(100f)
    var vmGlassAlpha by mutableFloatStateOf(100f)
    var vmWarp by mutableFloatStateOf(100f)

    /** Extra height (dp) above the top of the dock where photos cannot be touched. 0 = from the top of the dock down. */
    var safeZoneExtraDp by mutableFloatStateOf(0f)
    var legacyHeaderDarknessPercent by mutableFloatStateOf(DEFAULT_LEGACY_HEADER_DARKNESS_PERCENT.toFloat())
    var hapticStrengthPercent by mutableFloatStateOf(DEFAULT_HAPTIC_STRENGTH_PERCENT.toFloat())
    var overscrollSensitivityPercent by mutableFloatStateOf(DEFAULT_OVERSCROLL_SENSITIVITY.toFloat())
    /** How long changing the grid takes after you let go (ms), and its cubic-bezier curve (percent). */
    var viewerStatSize by mutableFloatStateOf(DEFAULT_VIEWER_STAT_SIZE.toFloat())
    var viewerStatWeight by mutableFloatStateOf(DEFAULT_VIEWER_STAT_WEIGHT.toFloat())
    var viewerPanelCorner by mutableFloatStateOf(DEFAULT_VIEWER_PANEL_CORNER.toFloat())
    var viewerIconShare by mutableFloatStateOf(DEFAULT_VIEWER_ICON_SHARE.toFloat())
    var viewerIconHeart by mutableFloatStateOf(DEFAULT_VIEWER_ICON_HEART.toFloat())
    var viewerIconInfo by mutableFloatStateOf(DEFAULT_VIEWER_ICON_INFO.toFloat())
    var viewerIconAdjust by mutableFloatStateOf(DEFAULT_VIEWER_ICON_ADJUST.toFloat())
    var viewerIconDelete by mutableFloatStateOf(DEFAULT_VIEWER_ICON_DELETE.toFloat())
    var viewerIconMore by mutableFloatStateOf(DEFAULT_VIEWER_ICON_MORE.toFloat())
    var viewerIconPlay by mutableFloatStateOf(DEFAULT_VIEWER_ICON_PLAY.toFloat())
    var thumbSharp10 by mutableFloatStateOf(DEFAULT_THUMB_SHARP10.toFloat())
    var thumbSharp20 by mutableFloatStateOf(DEFAULT_THUMB_SHARP20.toFloat())
    var pinchDurationMs by mutableFloatStateOf(DEFAULT_PINCH_DURATION_MS.toFloat())
    var pinchCurveX1 by mutableFloatStateOf(DEFAULT_PINCH_X1.toFloat())
    var pinchCurveY1 by mutableFloatStateOf(DEFAULT_PINCH_Y1.toFloat())
    var pinchCurveX2 by mutableFloatStateOf(DEFAULT_PINCH_X2.toFloat())
    var pinchCurveY2 by mutableFloatStateOf(DEFAULT_PINCH_Y2.toFloat())
    var topButtonSizeDp by mutableFloatStateOf(DEFAULT_TOP_BUTTON_SIZE_DP.toFloat())
    var pinchSensitivityPercent by mutableFloatStateOf(DEFAULT_PINCH_SENSITIVITY.toFloat())
    /** Selected (blue) tab label while photos pass behind the dock: how see-through it gets */
    /** Blur behind the floating bubble, separate from its transparency */
    var thumbBlurDp by mutableFloatStateOf(DEFAULT_THUMB_BLUR_DP.toFloat())
    /** Time for the dock to change between its over-photos and plain colours */
    var colorFadeMs by mutableFloatStateOf(DEFAULT_COLOR_FADE_MS.toFloat())
    /** How big a held photo grows (100% = its own size) */
    var holdDimPercent by mutableFloatStateOf(DEFAULT_HOLD_DIM_PERCENT.toFloat())
    var holdShakePercent by mutableFloatStateOf(DEFAULT_HOLD_SHAKE_PERCENT.toFloat())
    var holdMarginDp by mutableFloatStateOf(DEFAULT_HOLD_MARGIN_DP.toFloat())
    var viewerBackDp by mutableFloatStateOf(DEFAULT_VIEWER_BACK_DP.toFloat())
    var viewerLightGray by mutableFloatStateOf(DEFAULT_VIEWER_LIGHT_GRAY.toFloat())
    var viewerDarkGray by mutableFloatStateOf(DEFAULT_VIEWER_DARK_GRAY.toFloat())
    var viewerButtonDp by mutableFloatStateOf(DEFAULT_VIEWER_BUTTON_DP.toFloat())
    var viewerPillWidthDp by mutableFloatStateOf(DEFAULT_VIEWER_PILL_WIDTH_DP.toFloat())
    var viewerTransparencyPercent by mutableFloatStateOf(DEFAULT_VIEWER_TRANSPARENCY_PERCENT.toFloat())
    var viewerBlurDp by mutableFloatStateOf(DEFAULT_VIEWER_BLUR_DP.toFloat())
    var viewerDragLimitDp by mutableFloatStateOf(DEFAULT_VIEWER_DRAG_LIMIT_DP.toFloat())
    var viewerRefractionPercent by mutableFloatStateOf(DEFAULT_VIEWER_REFRACTION_PERCENT.toFloat())
    var viewerHighlightBrightness by mutableFloatStateOf(DEFAULT_VIEWER_HIGHLIGHT_PERCENT.toFloat())
    var viewerOpenMs by mutableFloatStateOf(DEFAULT_VIEWER_OPEN_MS.toFloat())
    var holdOpenMs by mutableFloatStateOf(DEFAULT_HOLD_OPEN_V.toFloat())
    var holdCloseMs by mutableFloatStateOf(DEFAULT_HOLD_CLOSE_V.toFloat())
    var holdCurveX1 by mutableFloatStateOf(DEFAULT_HOLD_X1_V.toFloat())
    var holdCurveY1 by mutableFloatStateOf(DEFAULT_HOLD_Y1_V.toFloat())
    var holdCurveX2 by mutableFloatStateOf(DEFAULT_HOLD_X2_V.toFloat())
    var holdCurveY2 by mutableFloatStateOf(DEFAULT_HOLD_Y2_V.toFloat())
    var viewerRadiusDp by mutableFloatStateOf(DEFAULT_VIEWER_RADIUS_V.toFloat())
    var viewerLine1Weight by mutableFloatStateOf(DEFAULT_VIEWER_L1_WEIGHT_V.toFloat())
    var viewerLine1Size by mutableFloatStateOf(DEFAULT_VIEWER_L1_SIZE_V.toFloat())
    var viewerLine2Weight by mutableFloatStateOf(DEFAULT_VIEWER_L2_WEIGHT_V.toFloat())
    var viewerLine2Size by mutableFloatStateOf(DEFAULT_VIEWER_L2_SIZE_V.toFloat())
    var debugHud by mutableFloatStateOf(DEFAULT_DEBUG_HUD.toFloat())
    var viewerHapticPercent by mutableFloatStateOf(DEFAULT_VIEWER_HAPTIC_PERCENT.toFloat())
    var viewerStripHeightDp by mutableFloatStateOf(DEFAULT_VIEWER_STRIP_HEIGHT_DP.toFloat())
    var viewerStripGapDp by mutableFloatStateOf(DEFAULT_VIEWER_STRIP_GAP_DP.toFloat())
    var viewerSwipePercent by mutableFloatStateOf(DEFAULT_VIEWER_SWIPE_PERCENT.toFloat())
    var viewerDismissDp by mutableFloatStateOf(DEFAULT_VIEWER_DISMISS_DP.toFloat())
    var viewerScrubHalfDp by mutableFloatStateOf(DEFAULT_VIEWER_SCRUB_HALF_DP.toFloat())
    var viewerScrubMinPercent by mutableFloatStateOf(DEFAULT_VIEWER_SCRUB_MIN_PERCENT.toFloat())
    var viewerStripSensPercent by mutableFloatStateOf(DEFAULT_VIEWER_STRIP_SENS_PERCENT.toFloat())
    var viewerStripFrictionPercent by mutableFloatStateOf(DEFAULT_VIEWER_STRIP_FRICTION_PERCENT.toFloat())
    var viewerTimeSize by mutableFloatStateOf(DEFAULT_VIEWER_TIME_SIZE.toFloat())
    var viewerTimeWeight by mutableFloatStateOf(DEFAULT_VIEWER_TIME_WEIGHT.toFloat())
    var viewerStripFlingPercent by mutableFloatStateOf(DEFAULT_VIEWER_STRIP_FLING_PERCENT.toFloat())
    var viewerPlayWidthPercent by mutableFloatStateOf(DEFAULT_VIEWER_PLAY_WIDTH_PERCENT.toFloat())
    var viewerMidGap by mutableFloatStateOf(DEFAULT_VIEWER_MID_GAP.toFloat())
    var viewerPreviewPx by mutableFloatStateOf(DEFAULT_VIEWER_PREVIEW_PX.toFloat())
    var searchTabsWidth by mutableFloatStateOf(DEFAULT_SEARCH_TABS_W.toFloat())
    var searchTabsHeight by mutableFloatStateOf(DEFAULT_SEARCH_TABS_H.toFloat())
    var viewerIconOcr by mutableFloatStateOf(DEFAULT_VIEWER_ICON_OCR.toFloat())
    var shareBgScale by mutableFloatStateOf(DEFAULT_SHARE_BG_SCALE.toFloat())
    var shareBgCorner by mutableFloatStateOf(DEFAULT_SHARE_BG_CORNER.toFloat())
    var shareSheetCorner by mutableFloatStateOf(DEFAULT_SHARE_SHEET_CORNER.toFloat())
    var shareSheetHeight by mutableFloatStateOf(DEFAULT_SHARE_SHEET_H.toFloat())
    var sharePad by mutableFloatStateOf(DEFAULT_SHARE_PAD.toFloat())
    var shareClose by mutableFloatStateOf(DEFAULT_SHARE_CLOSE.toFloat())
    var shareBackPull by mutableFloatStateOf(DEFAULT_SHARE_BACK_PULL.toFloat())
    var shareThumbR by mutableFloatStateOf(DEFAULT_SHARE_THUMB_R.toFloat())
    var viewerOcrBtnDp by mutableFloatStateOf(DEFAULT_VIEWER_OCR_BTN.toFloat())
    var shareTop by mutableFloatStateOf(DEFAULT_SHARE_TOP.toFloat())
    var shareCloseIcon by mutableFloatStateOf(DEFAULT_SHARE_CLOSE_ICON.toFloat())
    var shareOptH by mutableFloatStateOf(DEFAULT_SHARE_OPT_H.toFloat())
    var shareImgH by mutableFloatStateOf(DEFAULT_SHARE_IMG_H.toFloat())
    var shareImgGap by mutableFloatStateOf(DEFAULT_SHARE_IMG_GAP.toFloat())
    var shareAppIcon by mutableFloatStateOf(DEFAULT_SHARE_APP_ICON.toFloat())
    var shareAppGap by mutableFloatStateOf(DEFAULT_SHARE_APP_GAP.toFloat())
    var shareAppTop by mutableFloatStateOf(DEFAULT_SHARE_APP_TOP.toFloat())
    var shareAppLabel by mutableFloatStateOf(DEFAULT_SHARE_APP_LABEL.toFloat())
    var shareAppCorner by mutableFloatStateOf(DEFAULT_SHARE_APP_CORNER.toFloat())
    var shareLabelWeight by mutableFloatStateOf(DEFAULT_SHARE_LABEL_WEIGHT.toFloat())
    var shareLabelLight by mutableFloatStateOf(DEFAULT_SHARE_LABEL_LIGHT.toFloat())
    var shareDivThick by mutableFloatStateOf(DEFAULT_SHARE_DIV_THICK.toFloat())
    var shareRowGap by mutableFloatStateOf(DEFAULT_SHARE_ROW_GAP.toFloat())
    var shareFade by mutableFloatStateOf(DEFAULT_SHARE_FADE.toFloat())
    var shareCardCorner by mutableFloatStateOf(DEFAULT_SHARE_CARD_CORNER.toFloat())
    var shareCheckIcon by mutableFloatStateOf(DEFAULT_SHARE_CHECK_ICON.toFloat())
    var shareCheckSize by mutableFloatStateOf(DEFAULT_SHARE_CHECK_SIZE.toFloat())
    var shareCheckRing by mutableFloatStateOf(DEFAULT_SHARE_CHECK_RING.toFloat())
    var viewerMidW by mutableFloatStateOf(DEFAULT_VIEWER_MID_W.toFloat())
    var viewerMidH by mutableFloatStateOf(DEFAULT_VIEWER_MID_H.toFloat())
    var viewerPlayShiftDp by mutableFloatStateOf(DEFAULT_VIEWER_PLAY_SHIFT_DP.toFloat())
    var viewerInfoSplit by mutableFloatStateOf(DEFAULT_VIEWER_INFO_SPLIT.toFloat())
    var viewerInfoPad by mutableFloatStateOf(DEFAULT_VIEWER_INFO_PAD_DP.toFloat())
    var viewerInfoGap by mutableFloatStateOf(DEFAULT_VIEWER_INFO_GAP_DP.toFloat())
    var viewerDiv1 by mutableFloatStateOf(DEFAULT_VIEWER_DIV_DP.toFloat())
    var viewerDiv2 by mutableFloatStateOf(DEFAULT_VIEWER_DIV_DP.toFloat())
    var viewerDiv3 by mutableFloatStateOf(DEFAULT_VIEWER_DIV_DP.toFloat())
    var viewerGapDate by mutableFloatStateOf(DEFAULT_VIEWER_GAP_DATE_DP.toFloat())
    var viewerGapLens by mutableFloatStateOf(DEFAULT_VIEWER_GAP_LENS_DP.toFloat())
    var viewerAddSize by mutableFloatStateOf(DEFAULT_VIEWER_ADD_SIZE.toFloat())
    var viewerAddWeight by mutableFloatStateOf(DEFAULT_VIEWER_ADD_WEIGHT.toFloat())
    var viewerCaptionHeight by mutableFloatStateOf(DEFAULT_VIEWER_CAPTION_HEIGHT_DP.toFloat())
    var viewerCaptionCorner by mutableFloatStateOf(DEFAULT_VIEWER_CAPTION_CORNER_DP.toFloat())
    var viewerCaptionSize by mutableFloatStateOf(DEFAULT_VIEWER_CAPTION_SIZE.toFloat())
    var viewerInfoCorner by mutableFloatStateOf(DEFAULT_VIEWER_INFO_CORNER_DP.toFloat())
    var viewerInfoPadX by mutableFloatStateOf(DEFAULT_VIEWER_INFO_PAD_X_DP.toFloat())
    var viewerInfoPadY by mutableFloatStateOf(DEFAULT_VIEWER_INFO_PAD_Y_DP.toFloat())
    var viewerInfoSize1 by mutableFloatStateOf(DEFAULT_VIEWER_INFO_SIZE1.toFloat())
    var viewerInfoSize2 by mutableFloatStateOf(DEFAULT_VIEWER_INFO_SIZE2.toFloat())
    var viewerInfoWeight by mutableFloatStateOf(DEFAULT_VIEWER_INFO_WEIGHT.toFloat())
    var viewerInfoBadgeSize by mutableFloatStateOf(DEFAULT_VIEWER_INFO_BADGE_SIZE.toFloat())
    var viewerClearIconDp by mutableFloatStateOf(DEFAULT_VIEWER_CLEAR_ICON_DP.toFloat())
    var viewerCheckIconDp by mutableFloatStateOf(DEFAULT_VIEWER_CHECK_ICON_DP.toFloat())
    var viewerFillTransparency by mutableFloatStateOf(DEFAULT_VIEWER_FILL_TRANSPARENCY.toFloat())
    var viewerBarFillPercent by mutableFloatStateOf(DEFAULT_VIEWER_BAR_FILL_PERCENT.toFloat())
    var hapticDurationMs by mutableFloatStateOf(DEFAULT_HAPTIC_DURATION_MS.toFloat())
    var dockLightLevel by mutableFloatStateOf(DEFAULT_DOCK_LIGHT_LEVEL.toFloat())
    var dockDarkLevel by mutableFloatStateOf(DEFAULT_DOCK_DARK_LEVEL.toFloat())
    var viewerTimeInsetDp by mutableFloatStateOf(DEFAULT_VIEWER_TIME_INSET_DP.toFloat())
    var viewerTimeOffsetYDp by mutableFloatStateOf(DEFAULT_VIEWER_TIME_OFFSET_Y_DP.toFloat())
    var viewerBarThickDp by mutableFloatStateOf(DEFAULT_VIEWER_BAR_THICK_DP.toFloat())
    var viewerBarThickScrubDp by mutableFloatStateOf(DEFAULT_VIEWER_BAR_THICK_SCRUB_DP.toFloat())
    var viewerStripCenter by mutableFloatStateOf(DEFAULT_VIEWER_STRIP_CENTER.toFloat())
    var viewerHapticDndPercent by mutableFloatStateOf(DEFAULT_VIEWER_HAPTIC_DND_PERCENT.toFloat())
    var viewerLineGapDp by mutableFloatStateOf(DEFAULT_VIEWER_LINE_GAP_DP.toFloat())
    var holdMenuBlurDp by mutableFloatStateOf(DEFAULT_HOLD_MENU_BLUR_V.toFloat())
    var holdMenuLightGray by mutableFloatStateOf(DEFAULT_HOLD_MENU_LIGHT_V.toFloat())
    var holdMenuDarkGray by mutableFloatStateOf(DEFAULT_HOLD_MENU_DARK_V.toFloat())
    var holdDragResistPercent by mutableFloatStateOf(DEFAULT_HOLD_DRAG_RESIST_V.toFloat())
    var holdDragSpeedDpS by mutableFloatStateOf(DEFAULT_HOLD_DRAG_SPEED_V.toFloat())
    var holdMenuHlPercent by mutableFloatStateOf(DEFAULT_HOLD_MENU_HL_V.toFloat())
    var holdMenuRefractPercent by mutableFloatStateOf(DEFAULT_HOLD_MENU_REFRACT_V.toFloat())
    var holdReturnMs by mutableFloatStateOf(DEFAULT_HOLD_RET_MS_V.toFloat())
    var holdRetX1 by mutableFloatStateOf(DEFAULT_HOLD_RET_X1_V.toFloat())
    var holdRetY1 by mutableFloatStateOf(DEFAULT_HOLD_RET_Y1_V.toFloat())
    var holdRetX2 by mutableFloatStateOf(DEFAULT_HOLD_RET_X2_V.toFloat())
    var holdRetY2 by mutableFloatStateOf(DEFAULT_HOLD_RET_Y2_V.toFloat())
    var holdMs by mutableFloatStateOf(DEFAULT_HOLD_MS.toFloat())
    var holdRadiusDp by mutableFloatStateOf(DEFAULT_HOLD_RADIUS_DP.toFloat())
    var holdScalePercent by mutableFloatStateOf(DEFAULT_HOLD_SCALE_PERCENT.toFloat())
    var tabFadePercent by mutableFloatStateOf(DEFAULT_TAB_FADE_PERCENT.toFloat())
    /** ...and how much it is lifted towards white */
    var tabLiftPercent by mutableFloatStateOf(DEFAULT_TAB_LIFT_PERCENT.toFloat())

    /** Gap between photos (dp) for 1, 3 and 5 per row (10 and 20 per row have no gap). */
    /** Temporary lag diagnosis: 0 normal, 1 cells draw flat colour, 2 cells draw nothing. */
    var diagMode by mutableFloatStateOf(0f)

    var gap1Dp by mutableFloatStateOf(DEFAULT_GAP_1_DP.toFloat())
    var gap3Dp by mutableFloatStateOf(DEFAULT_GAP_3_DP.toFloat())
    var gap5Dp by mutableFloatStateOf(DEFAULT_GAP_5_DP.toFloat())

    /** Corner radius of photos (dp) for 1, 3 and 5 per row. */
    var corner1Dp by mutableFloatStateOf(DEFAULT_CORNER_1_DP.toFloat())
    var corner3Dp by mutableFloatStateOf(DEFAULT_CORNER_3_DP.toFloat())
    var corner5Dp by mutableFloatStateOf(DEFAULT_CORNER_5_DP.toFloat())

    /** Transparency of the two buttons next to the title: 100 = fully transparent glass. */
    var topButtonTransparencyPercent by mutableFloatStateOf(DEFAULT_TOP_BUTTON_TRANSPARENCY_PERCENT.toFloat())

    /** Surface colour of those buttons in light mode, as a grey level (0 = black, 100 = white). */
    var topButtonLightLevel by mutableFloatStateOf(DEFAULT_TOP_BUTTON_LIGHT_LEVEL.toFloat())

    /** Same for dark mode. */
    var topButtonDarkLevel by mutableFloatStateOf(DEFAULT_TOP_BUTTON_DARK_LEVEL.toFloat())

    /** How dark the blurred header band is: 0 = no darkening, 100 = strongest. */
    var headerDarknessPercent by mutableFloatStateOf(DEFAULT_HEADER_DARKNESS_PERCENT.toFloat())

    /** Transparency of the search button: 100 = fully transparent glass. */
    var searchLightLevel by mutableFloatStateOf(DEFAULT_SEARCH_LIGHT_LEVEL.toFloat())
    var searchDarkLevel by mutableFloatStateOf(DEFAULT_SEARCH_DARK_LEVEL.toFloat())
    var searchTransparencyPercent by mutableFloatStateOf(DEFAULT_SEARCH_TRANSPARENCY_PERCENT.toFloat())

    /** Blur behind the search button, in dp. */
    var searchBlurDp by mutableFloatStateOf(DEFAULT_SEARCH_BLUR_DP.toFloat())

    fun setDockTransparencyPercent(percent: Int) {
        containerAlpha = 1f - percent.coerceIn(0, 100) / 100f
    }

    fun setThumbTransparencyPercent(percent: Int) {
        thumbAlpha = 1f - percent.coerceIn(0, 100) / 100f
    }
}
