package com.kyant.backdrop.catalog

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat

class MainActivity : ComponentActivity() {

    override fun dispatchTouchEvent(ev: android.view.MotionEvent?): Boolean {
        noteTouch()
        return super.dispatchTouchEvent(ev)
    }

    private var frameStats: FrameStatsOverlay? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        installCrashReport()
        WindowCompat.setDecorFitsSystemWindows(window, false)
        loadSettings()

        // Pretendard (variable font): one file, any weight
        installAppFonts(this)
        installShareApps(this)

        // The status bar icons follow the title colour
        val insetsController = WindowCompat.getInsetsController(window, window.decorView)
        SystemBars.onChange = { light -> insetsController.isAppearanceLightStatusBars = !light }
        insetsController.isAppearanceLightStatusBars = !SystemBars.lightIcons
        // The keyboard must not pan the whole window: pages that need it use the keyboard inset
        window.setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        insetsController.systemBarsBehavior = androidx.core.view.WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        SystemBars.onHide = { hide ->
            if (hide) insetsController.hide(androidx.core.view.WindowInsetsCompat.Type.statusBars())
            else insetsController.show(androidx.core.view.WindowInsetsCompat.Type.statusBars())
        }
        installAppLanguage()

        setContent {
            MainContent()
        }
    }

    // Settings changed in the settings screen (for example in split screen) show up straight away
    private val prefsListener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
        if (!reloadPending) {
            reloadPending = true
            window.decorView.post {
                reloadPending = false
                loadSettings()
            }
        }
    }
    private var reloadPending = false

    override fun onStart() {
        super.onStart()
        getSharedPreferences(SettingsActivity.PREFS, MODE_PRIVATE)
            .registerOnSharedPreferenceChangeListener(prefsListener)
    }

    override fun onStop() {
        getSharedPreferences(SettingsActivity.PREFS, MODE_PRIVATE)
            .unregisterOnSharedPreferenceChangeListener(prefsListener)
        super.onStop()
    }

    override fun onResume() {
        super.onResume()
        // Picks up changes made in the settings screen
        loadSettings()
        val showStats = getSharedPreferences(SettingsActivity.PREFS, MODE_PRIVATE)
            .getInt(SettingsActivity.KEY_FRAME_STATS, 0) == 1
        if (showStats && frameStats == null) {
            frameStats = FrameStatsOverlay(this).also { it.start() }
        } else if (!showStats) {
            frameStats?.stop()
            frameStats = null
        }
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
        DockSettings.boldText = android.os.Build.VERSION.SDK_INT >= 31 && resources.configuration.fontWeightAdjustment > 0
        DockSettings.thumbBlack = prefs.getInt(
            SettingsActivity.KEY_THUMB_BLACK, DockSettings.DEFAULT_THUMB_BLACK
        ).toFloat()
        DockSettings.thumbBlackAlpha = prefs.getInt(
            SettingsActivity.KEY_THUMB_BLACK_ALPHA, DockSettings.DEFAULT_THUMB_BLACK_ALPHA
        ).toFloat()
        DockSettings.thumbBlackDark = prefs.getInt(
            SettingsActivity.KEY_THUMB_BLACK_DARK, DockSettings.DEFAULT_THUMB_BLACK_DARK
        ).toFloat()
        DockSettings.debugCloseNote = prefs.getInt(
            SettingsActivity.KEY_DEBUG_CLOSE_NOTE, DockSettings.DEFAULT_DEBUG_CLOSE_NOTE
        ).toFloat()
        DockSettings.touchDots = prefs.getInt(SettingsActivity.KEY_TOUCH_DOTS, DockSettings.DEFAULT_TOUCH_DOTS).toFloat()
        DockSettings.hideLiveVideo = prefs.getInt(SettingsActivity.KEY_HIDE_LIVE_VIDEO, DockSettings.DEFAULT_HIDE_LIVE_VIDEO).toFloat()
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
        DockSettings.glassShadowPercent = prefs.getInt(
            SettingsActivity.KEY_GLASS_SHADOW, DockSettings.DEFAULT_GLASS_SHADOW
        ).toFloat()
        setGlassShadow(DockSettings.glassShadowPercent)
        DockSettings.accountGap = prefs.getInt(SettingsActivity.KEY_ACCOUNT_GAP, DockSettings.DEFAULT_ACCOUNT_GAP).toFloat()
        DockSettings.shareOptTop = prefs.getInt(SettingsActivity.KEY_SHARE_OPT_TOP, DockSettings.DEFAULT_SHARE_OPT_TOP).toFloat()
        DockSettings.accountBounce = prefs.getInt(SettingsActivity.KEY_ACCOUNT_BOUNCE, DockSettings.DEFAULT_ACCOUNT_BOUNCE).toFloat()
        DockSettings.accountSwipeStiff = prefs.getInt(SettingsActivity.KEY_ACCOUNT_SWIPE_STIFF, DockSettings.DEFAULT_ACCOUNT_SWIPE_STIFF).toFloat()
        DockSettings.accountPageDim = prefs.getInt(SettingsActivity.KEY_ACCOUNT_PAGE_DIM, DockSettings.DEFAULT_ACCOUNT_PAGE_DIM).toFloat()
        DockSettings.collTickR = prefs.getInt(SettingsActivity.KEY_COLL_TICK_R, DockSettings.DEFAULT_COLL_TICK_R)
        DockSettings.collTickG = prefs.getInt(SettingsActivity.KEY_COLL_TICK_G, DockSettings.DEFAULT_COLL_TICK_G)
        DockSettings.collTickB = prefs.getInt(SettingsActivity.KEY_COLL_TICK_B, DockSettings.DEFAULT_COLL_TICK_B)
        DockSettings.collTickA = prefs.getInt(SettingsActivity.KEY_COLL_TICK_A, DockSettings.DEFAULT_COLL_TICK_A)
        DockSettings.accountCorner = prefs.getInt(SettingsActivity.KEY_ACCOUNT_CORNER, DockSettings.DEFAULT_ACCOUNT_CORNER).toFloat()
        DockSettings.optDescWeight = prefs.getInt(SettingsActivity.KEY_OPT_DESC_WEIGHT, DockSettings.DEFAULT_OPT_DESC_WEIGHT).toFloat()
        DockSettings.optDescSize = prefs.getInt(SettingsActivity.KEY_OPT_DESC_SIZE, DockSettings.DEFAULT_OPT_DESC_SIZE).toFloat()
        DockSettings.shareOptBackScale = prefs.getInt(SettingsActivity.KEY_SHARE_OPT_BACK_SCALE, DockSettings.DEFAULT_SHARE_OPT_BACK_SCALE).toFloat()
        DockSettings.shareOptDim = prefs.getInt(SettingsActivity.KEY_SHARE_OPT_DIM, DockSettings.DEFAULT_SHARE_OPT_DIM).toFloat()
        ShareOptions.load(
            prefs.getInt(ShareOptions.K_LOCATION, 1),
            prefs.getInt(ShareOptions.K_FORMAT, 0),
            prefs.getInt(ShareOptions.K_ALL_DATA, 0)
        )
        ShareOptions.persist = { k, v -> prefs.edit().putInt(k, v).apply() }
        ViewOptions.load(
            prefs.getInt(ViewOptions.K_AUTO, 1), prefs.getInt(ViewOptions.K_LOOP, 1), prefs.getInt(ViewOptions.K_HDR, 1)
        )
        ViewOptions.persist = { k, v -> prefs.edit().putInt(k, v).apply() }
        CollectionsState.load(prefs.getString("collections_order", "") ?: "")
        CollectionsState.persist = { prefs.edit().putString("collections_order", it).apply() }
        DockSettings.accountBackResist = prefs.getInt(SettingsActivity.KEY_ACCOUNT_BACK_RESIST, DockSettings.DEFAULT_ACCOUNT_BACK_RESIST).toFloat()
        DockSettings.darkRimWidth = prefs.getInt(
            SettingsActivity.KEY_DARK_RIM_WIDTH, DockSettings.DEFAULT_DARK_RIM_WIDTH
        ) / 10f
        fun loadGlassColor(c: GlassColor, base: String, d: IntArray = SettingsActivity.glassColorDefaults()) {
            c.on = prefs.getInt(base + "_color_on", 0) == 1
            c.lightR = prefs.getInt(base + "_color_lr", d[0]); c.lightG = prefs.getInt(base + "_color_lg", d[1])
            c.lightB = prefs.getInt(base + "_color_lb", d[2]); c.lightA = prefs.getInt(base + "_color_la", d[3])
            c.darkR = prefs.getInt(base + "_color_dr", d[4]); c.darkG = prefs.getInt(base + "_color_dg", d[5])
            c.darkB = prefs.getInt(base + "_color_db", d[6]); c.darkA = prefs.getInt(base + "_color_da", d[7])
        }
        loadGlassColor(DockSettings.dockColor, "dock")
        loadGlassColor(DockSettings.buttonColor, "btn")
        loadGlassColor(DockSettings.closeColor, "close")
        loadGlassColor(DockSettings.thumbColor, "thumb", SettingsActivity.thumbColorDefaults())
        loadGlassColor(DockSettings.accentNormal, "accn", SettingsActivity.accentNormalDefaults())
        loadGlassColor(DockSettings.accentPhotos, "accp", SettingsActivity.accentPhotosDefaults())
        DockSettings.chromaStrength = prefs.getInt(SettingsActivity.KEY_CHROMA_STRENGTH, 100).toFloat()
        DockSettings.chromaTop = prefs.getInt(SettingsActivity.KEY_CHROMA_TOP, 100).toFloat()
        DockSettings.darkRimWidthTop = prefs.getInt(
            SettingsActivity.KEY_DARK_RIM_WIDTH_TOP, DockSettings.DEFAULT_DARK_RIM_WIDTH_TOP
        ) / 10f
        DockSettings.darkRimTopPercent = prefs.getInt(
            SettingsActivity.KEY_DARK_RIM_TOP, DockSettings.DEFAULT_DARK_RIM_TOP
        ).toFloat()
        DockSettings.lightRimScale = prefs.getInt(
            SettingsActivity.KEY_LIGHT_RIM_SCALE, DockSettings.DEFAULT_LIGHT_RIM_SCALE
        ).toFloat()
        DockSettings.dockDarkRim = prefs.getInt(
            SettingsActivity.KEY_DOCK_DARK_RIM, DockSettings.DEFAULT_DOCK_DARK_RIM
        ).toFloat()
        DockSettings.dockHighlightBrightness = prefs.getInt(
            SettingsActivity.KEY_DOCK_HL_BRIGHTNESS, DockSettings.DEFAULT_HIGHLIGHT_BRIGHTNESS
        ).toFloat()
        DockSettings.dockRefractionPercent = prefs.getInt(
            SettingsActivity.KEY_DOCK_REFRACTION, DockSettings.DEFAULT_REFRACTION_PERCENT
        ).toFloat()
        DockSettings.buttonDarkRim = prefs.getInt(
            SettingsActivity.KEY_BTN_DARK_RIM, DockSettings.DEFAULT_BTN_DARK_RIM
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
        DockSettings.pinchDurationMs = prefs.getInt(
            SettingsActivity.KEY_PINCH_DURATION, DockSettings.DEFAULT_PINCH_DURATION_MS
        ).toFloat()
        DockSettings.viewerStatSize = prefs.getInt(SettingsActivity.KEY_I_STAT_SIZE, DockSettings.DEFAULT_VIEWER_STAT_SIZE).toFloat()
        DockSettings.viewerStatWeight = prefs.getInt(SettingsActivity.KEY_I_STAT_W, DockSettings.DEFAULT_VIEWER_STAT_WEIGHT).toFloat()
        DockSettings.viewerPanelCorner = prefs.getInt(SettingsActivity.KEY_I_PANEL_R, DockSettings.DEFAULT_VIEWER_PANEL_CORNER).toFloat()
        DockSettings.viewerIconShare = DockSettings.DEFAULT_VIEWER_ICON_SHARE.toFloat()
        DockSettings.viewerIconHeart = DockSettings.DEFAULT_VIEWER_ICON_HEART.toFloat()
        DockSettings.viewerIconInfo = DockSettings.DEFAULT_VIEWER_ICON_INFO.toFloat()
        DockSettings.viewerIconAdjust = DockSettings.DEFAULT_VIEWER_ICON_ADJUST.toFloat()
        DockSettings.viewerIconDelete = DockSettings.DEFAULT_VIEWER_ICON_DELETE.toFloat()
        DockSettings.viewerIconMore = DockSettings.DEFAULT_VIEWER_ICON_MORE.toFloat()
        DockSettings.viewerIconPlay = prefs.getInt(SettingsActivity.KEY_V_ICON_PLAY, DockSettings.DEFAULT_VIEWER_ICON_PLAY).toFloat()
        for (c in AnimCurves.all) {
            c.x1 = prefs.getInt(c.keyX1, c.x1d).toFloat()
            c.y1 = prefs.getInt(c.keyY1, c.y1d).toFloat()
            c.x2 = prefs.getInt(c.keyX2, c.x2d).toFloat()
            c.y2 = prefs.getInt(c.keyY2, c.y2d).toFloat()
            // Durations that used to be separate settings carry over until the new one is set
            val old = when (c.id) {
                "viewerOpen", "viewerClose" -> prefs.getInt(SettingsActivity.KEY_VIEWER_OPEN, c.msd)
                "holdClose" -> prefs.getInt(SettingsActivity.KEY_HOLD_CLOSE, c.msd)
                "dockColor", "dockIcon" -> prefs.getInt(SettingsActivity.KEY_COLOR_FADE, c.msd)
                else -> c.msd
            }
            c.ms = prefs.getInt(c.keyMs, old).toFloat()
        }
        DockSettings.pinchCurveX1 = prefs.getInt(SettingsActivity.KEY_PINCH_X1, DockSettings.DEFAULT_PINCH_X1).toFloat()
        DockSettings.pinchCurveY1 = prefs.getInt(SettingsActivity.KEY_PINCH_Y1, DockSettings.DEFAULT_PINCH_Y1).toFloat()
        DockSettings.pinchCurveX2 = prefs.getInt(SettingsActivity.KEY_PINCH_X2, DockSettings.DEFAULT_PINCH_X2).toFloat()
        DockSettings.pinchCurveY2 = prefs.getInt(SettingsActivity.KEY_PINCH_Y2, DockSettings.DEFAULT_PINCH_Y2).toFloat()
        DockSettings.thumbBlurDp = prefs.getInt(
            SettingsActivity.KEY_THUMB_BLUR, DockSettings.DEFAULT_THUMB_BLUR_DP
        ).toFloat()
        DockSettings.colorFadeMs = prefs.getInt(
            SettingsActivity.KEY_COLOR_FADE, DockSettings.DEFAULT_COLOR_FADE_MS
        ).toFloat()
        DockSettings.holdDimPercent = prefs.getInt(
            SettingsActivity.KEY_HOLD_DIM, DockSettings.DEFAULT_HOLD_DIM_PERCENT
        ).toFloat()
        DockSettings.holdShakePercent = prefs.getInt(
            SettingsActivity.KEY_HOLD_SHAKE, DockSettings.DEFAULT_HOLD_SHAKE_PERCENT
        ).toFloat()
        DockSettings.viewerButtonDp = DockSettings.DEFAULT_VIEWER_BUTTON_DP.toFloat()
        DockSettings.viewerPillWidthDp = prefs.getInt(
            SettingsActivity.KEY_VIEWER_PILL, DockSettings.DEFAULT_VIEWER_PILL_WIDTH_DP
        ).toFloat()
        DockSettings.viewerTransparencyPercent = prefs.getInt(
            SettingsActivity.KEY_VIEWER_TRANSPARENCY, DockSettings.DEFAULT_VIEWER_TRANSPARENCY_PERCENT
        ).toFloat()
        DockSettings.viewerBlurDp = prefs.getInt(
            SettingsActivity.KEY_VIEWER_BLUR, DockSettings.DEFAULT_VIEWER_BLUR_DP
        ).toFloat()
        DockSettings.viewerDragLimitDp = prefs.getInt(
            SettingsActivity.KEY_VIEWER_DRAG, DockSettings.DEFAULT_VIEWER_DRAG_LIMIT_DP
        ).toFloat()
        DockSettings.viewerRefractionPercent = prefs.getInt(
            SettingsActivity.KEY_VIEWER_REFRACTION, DockSettings.DEFAULT_VIEWER_REFRACTION_PERCENT
        ).toFloat()
        DockSettings.viewerHighlightBrightness = prefs.getInt(
            SettingsActivity.KEY_VIEWER_HIGHLIGHT, DockSettings.DEFAULT_VIEWER_HIGHLIGHT_PERCENT
        ).toFloat()
        DockSettings.viewerOpenMs = prefs.getInt(
            SettingsActivity.KEY_VIEWER_OPEN, DockSettings.DEFAULT_VIEWER_OPEN_MS
        ).toFloat()
        DockSettings.viewerLightGray = prefs.getInt(
            SettingsActivity.KEY_VIEWER_LIGHT, DockSettings.DEFAULT_VIEWER_LIGHT_GRAY
        ).toFloat()
        DockSettings.viewerDarkGray = prefs.getInt(
            SettingsActivity.KEY_VIEWER_DARKC, DockSettings.DEFAULT_VIEWER_DARK_GRAY
        ).toFloat()
        DockSettings.holdOpenMs = prefs.getInt(SettingsActivity.KEY_HOLD_OPEN, DockSettings.DEFAULT_HOLD_OPEN_V).toFloat()
        DockSettings.holdCloseMs = prefs.getInt(SettingsActivity.KEY_HOLD_CLOSE, DockSettings.DEFAULT_HOLD_CLOSE_V).toFloat()
        DockSettings.holdCurveX1 = prefs.getInt(SettingsActivity.KEY_HOLD_X1, DockSettings.DEFAULT_HOLD_X1_V).toFloat()
        DockSettings.holdCurveY1 = prefs.getInt(SettingsActivity.KEY_HOLD_Y1, DockSettings.DEFAULT_HOLD_Y1_V).toFloat()
        DockSettings.holdCurveX2 = prefs.getInt(SettingsActivity.KEY_HOLD_X2, DockSettings.DEFAULT_HOLD_X2_V).toFloat()
        DockSettings.holdCurveY2 = prefs.getInt(SettingsActivity.KEY_HOLD_Y2, DockSettings.DEFAULT_HOLD_Y2_V).toFloat()
        DockSettings.viewerRadiusDp = prefs.getInt(SettingsActivity.KEY_VIEWER_RADIUS, DockSettings.DEFAULT_VIEWER_RADIUS_V).toFloat()
        DockSettings.viewerLine1Weight = prefs.getInt(SettingsActivity.KEY_VIEWER_L1_WEIGHT, DockSettings.DEFAULT_VIEWER_L1_WEIGHT_V).toFloat()
        DockSettings.viewerLine1Size = prefs.getInt(SettingsActivity.KEY_VIEWER_L1_SIZE, DockSettings.DEFAULT_VIEWER_L1_SIZE_V).toFloat()
        DockSettings.viewerLine2Weight = prefs.getInt(SettingsActivity.KEY_VIEWER_L2_WEIGHT, DockSettings.DEFAULT_VIEWER_L2_WEIGHT_V).toFloat()
        DockSettings.debugHud = prefs.getInt(SettingsActivity.KEY_DEBUG_HUD, DockSettings.DEFAULT_DEBUG_HUD).toFloat()
        DockSettings.viewerHapticPercent = prefs.getInt(SettingsActivity.KEY_V_HAPTIC, DockSettings.DEFAULT_VIEWER_HAPTIC_PERCENT).toFloat()
        DockSettings.viewerStripHeightDp = DockSettings.DEFAULT_VIEWER_STRIP_HEIGHT_DP.toFloat()
        DockSettings.viewerStripGapDp = DockSettings.DEFAULT_VIEWER_STRIP_GAP_DP.toFloat()
        DockSettings.viewerSwipePercent = prefs.getInt(SettingsActivity.KEY_V_SWIPE, DockSettings.DEFAULT_VIEWER_SWIPE_PERCENT).toFloat()
        DockSettings.viewerDismissDp = prefs.getInt(SettingsActivity.KEY_V_DISMISS, DockSettings.DEFAULT_VIEWER_DISMISS_DP).toFloat()
        DockSettings.viewerScrubHalfDp = prefs.getInt(SettingsActivity.KEY_V_SCRUB_HALF, DockSettings.DEFAULT_VIEWER_SCRUB_HALF_DP).toFloat()
        DockSettings.viewerScrubMinPercent = prefs.getInt(SettingsActivity.KEY_V_SCRUB_MIN, DockSettings.DEFAULT_VIEWER_SCRUB_MIN_PERCENT).toFloat()
        DockSettings.viewerStripSensPercent = prefs.getInt(SettingsActivity.KEY_V_STRIP_SENS, DockSettings.DEFAULT_VIEWER_STRIP_SENS_PERCENT).toFloat()
        DockSettings.viewerStripFrictionPercent = prefs.getInt(SettingsActivity.KEY_V_STRIP_FRIC, DockSettings.DEFAULT_VIEWER_STRIP_FRICTION_PERCENT).toFloat()
        DockSettings.viewerTimeSize = prefs.getInt(SettingsActivity.KEY_V_TIME_SIZE, DockSettings.DEFAULT_VIEWER_TIME_SIZE).toFloat()
        DockSettings.viewerTimeWeight = prefs.getInt(SettingsActivity.KEY_V_TIME_WEIGHT, DockSettings.DEFAULT_VIEWER_TIME_WEIGHT).toFloat()
        DockSettings.viewerStripFlingPercent = prefs.getInt(SettingsActivity.KEY_V_STRIP_FLING, DockSettings.DEFAULT_VIEWER_STRIP_FLING_PERCENT).toFloat()
        DockSettings.viewerLine2Size = prefs.getInt(SettingsActivity.KEY_VIEWER_L2_SIZE, DockSettings.DEFAULT_VIEWER_L2_SIZE_V).toFloat()
        DockSettings.viewerPlayWidthPercent = prefs.getInt(SettingsActivity.KEY_V_PLAY_W, DockSettings.DEFAULT_VIEWER_PLAY_WIDTH_PERCENT).toFloat()
        DockSettings.viewerMidGap = prefs.getInt(SettingsActivity.KEY_V_MID_GAP, DockSettings.DEFAULT_VIEWER_MID_GAP).toFloat()
        DockSettings.viewerPreviewPx = prefs.getInt(SettingsActivity.KEY_V_PREVIEW, DockSettings.DEFAULT_VIEWER_PREVIEW_PX).toFloat()
        DockSettings.searchTabsWidth = prefs.getInt(SettingsActivity.KEY_V_TABS_W, DockSettings.DEFAULT_SEARCH_TABS_W).toFloat()
        DockSettings.searchTabsHeight = prefs.getInt(SettingsActivity.KEY_V_TABS_H, DockSettings.DEFAULT_SEARCH_TABS_H).toFloat()
        DockSettings.viewerIconOcr = prefs.getInt(SettingsActivity.KEY_V_ICON_OCR, DockSettings.DEFAULT_VIEWER_ICON_OCR).toFloat()
        DockSettings.shareBgScale = prefs.getInt(SettingsActivity.KEY_SHARE_BG_SCALE, DockSettings.DEFAULT_SHARE_BG_SCALE).toFloat()
        DockSettings.shareBgCorner = prefs.getInt(SettingsActivity.KEY_SHARE_BG_CORNER, DockSettings.DEFAULT_SHARE_BG_CORNER).toFloat()
        DockSettings.shareSheetCorner = prefs.getInt(SettingsActivity.KEY_SHARE_SHEET_CORNER, DockSettings.DEFAULT_SHARE_SHEET_CORNER).toFloat()
        DockSettings.shareSheetHeight = prefs.getInt(SettingsActivity.KEY_SHARE_SHEET_H, DockSettings.DEFAULT_SHARE_SHEET_H).toFloat()
        DockSettings.sharePad = prefs.getInt(SettingsActivity.KEY_SHARE_PAD, DockSettings.DEFAULT_SHARE_PAD).toFloat()
        DockSettings.shareBackPull = prefs.getInt(SettingsActivity.KEY_SHARE_BACK_PULL, DockSettings.DEFAULT_SHARE_BACK_PULL).toFloat()
        DockSettings.shareThumbR = prefs.getInt(SettingsActivity.KEY_SHARE_THUMB_R, DockSettings.DEFAULT_SHARE_THUMB_R).toFloat()
        DockSettings.viewerOcrBtnDp = prefs.getInt(SettingsActivity.KEY_VIEWER_OCR_BTN, DockSettings.DEFAULT_VIEWER_OCR_BTN).toFloat()
        DockSettings.shareTop = prefs.getInt(SettingsActivity.KEY_SHARE_TOP, DockSettings.DEFAULT_SHARE_TOP).toFloat()
        DockSettings.shareCloseIcon = prefs.getInt(SettingsActivity.KEY_SHARE_CLOSE_ICON, DockSettings.DEFAULT_SHARE_CLOSE_ICON).toFloat()
        DockSettings.shareOptH = prefs.getInt(SettingsActivity.KEY_SHARE_OPT_H, DockSettings.DEFAULT_SHARE_OPT_H).toFloat()
        DockSettings.shareImgH = prefs.getInt(SettingsActivity.KEY_SHARE_IMG_H, DockSettings.DEFAULT_SHARE_IMG_H).toFloat()
        DockSettings.shareImgGap = prefs.getInt(SettingsActivity.KEY_SHARE_IMG_GAP, DockSettings.DEFAULT_SHARE_IMG_GAP).toFloat()
        DockSettings.shareAppIcon = prefs.getInt(SettingsActivity.KEY_SHARE_APP_ICON, DockSettings.DEFAULT_SHARE_APP_ICON).toFloat()
        DockSettings.shareAppGap = prefs.getInt(SettingsActivity.KEY_SHARE_APP_GAP, DockSettings.DEFAULT_SHARE_APP_GAP).toFloat()
        DockSettings.shareAppTop = prefs.getInt(SettingsActivity.KEY_SHARE_APP_TOP, DockSettings.DEFAULT_SHARE_APP_TOP).toFloat()
        DockSettings.shareAppLabel = prefs.getInt(SettingsActivity.KEY_SHARE_APP_LABEL, DockSettings.DEFAULT_SHARE_APP_LABEL).toFloat()
        DockSettings.shareAppCorner = prefs.getInt(SettingsActivity.KEY_SHARE_APP_CORNER, DockSettings.DEFAULT_SHARE_APP_CORNER).toFloat()
        DockSettings.shareLabelWeight = prefs.getInt(SettingsActivity.KEY_SHARE_LABEL_WEIGHT, DockSettings.DEFAULT_SHARE_LABEL_WEIGHT).toFloat()
        DockSettings.shareLabelLight = prefs.getInt(SettingsActivity.KEY_SHARE_LABEL_LIGHT, DockSettings.DEFAULT_SHARE_LABEL_LIGHT).toFloat()
        DockSettings.shareDivThick = prefs.getInt(SettingsActivity.KEY_SHARE_DIV_THICK, DockSettings.DEFAULT_SHARE_DIV_THICK).toFloat()
        DockSettings.shareRowGap = prefs.getInt(SettingsActivity.KEY_SHARE_ROW_GAP, DockSettings.DEFAULT_SHARE_ROW_GAP).toFloat()
        com.kyant.backdrop.catalog.SheetBar.blur = prefs.getInt("sheetbar_blur", com.kyant.backdrop.catalog.SheetBar.DEFAULT_BLUR).toFloat()
        com.kyant.backdrop.catalog.CollLook.specs.forEach {
            com.kyant.backdrop.catalog.CollLook.values[it.key] = prefs.getInt(it.key, it.def).toFloat()
        }
        com.kyant.backdrop.catalog.SheetBar.tint = prefs.getInt("sheetbar_tint", com.kyant.backdrop.catalog.SheetBar.DEFAULT_TINT).toFloat()
        com.kyant.backdrop.catalog.SheetBar.start = prefs.getInt("sheetbar_start", com.kyant.backdrop.catalog.SheetBar.DEFAULT_START).toFloat()
        com.kyant.backdrop.catalog.SheetBar.lineR = prefs.getInt("sheetbar_line_r", com.kyant.backdrop.catalog.SheetBar.DEFAULT_LINE_GREY).toFloat()
        com.kyant.backdrop.catalog.SheetBar.lineG = prefs.getInt("sheetbar_line_g", com.kyant.backdrop.catalog.SheetBar.DEFAULT_LINE_GREY).toFloat()
        com.kyant.backdrop.catalog.SheetBar.lineB = prefs.getInt("sheetbar_line_b", com.kyant.backdrop.catalog.SheetBar.DEFAULT_LINE_GREY).toFloat()
        com.kyant.backdrop.catalog.SheetBar.lineA = prefs.getInt("sheetbar_line_a", com.kyant.backdrop.catalog.SheetBar.DEFAULT_LINE_A).toFloat()
        DockSettings.shareCardCorner = prefs.getInt(SettingsActivity.KEY_SHARE_CARD_CORNER, DockSettings.DEFAULT_SHARE_CARD_CORNER).toFloat()
        DockSettings.viewerMidW = prefs.getInt(SettingsActivity.KEY_V_MID_W, DockSettings.DEFAULT_VIEWER_MID_W).toFloat()
        DockSettings.viewerMidH = DockSettings.DEFAULT_VIEWER_MID_H.toFloat()
        DockSettings.viewerPlayShiftDp = prefs.getInt(SettingsActivity.KEY_V_PLAY_SHIFT, DockSettings.DEFAULT_VIEWER_PLAY_SHIFT_DP).toFloat()
        DockSettings.viewerInfoSplit = DockSettings.DEFAULT_VIEWER_INFO_SPLIT.toFloat()
        DockSettings.viewerInfoGap = prefs.getInt(SettingsActivity.KEY_I_GAP, DockSettings.DEFAULT_VIEWER_INFO_GAP_DP).toFloat()
        DockSettings.viewerDiv1 = prefs.getInt(SettingsActivity.KEY_I_DIV1, DockSettings.DEFAULT_VIEWER_DIV_DP).toFloat()
        DockSettings.viewerDiv2 = prefs.getInt(SettingsActivity.KEY_I_DIV2, DockSettings.DEFAULT_VIEWER_DIV_DP).toFloat()
        DockSettings.viewerDiv3 = prefs.getInt(SettingsActivity.KEY_I_DIV3, DockSettings.DEFAULT_VIEWER_DIV_DP).toFloat()
        DockSettings.viewerGapDate = prefs.getInt(SettingsActivity.KEY_I_GAP_DATE, DockSettings.DEFAULT_VIEWER_GAP_DATE_DP).toFloat()
        DockSettings.viewerGapLens = prefs.getInt(SettingsActivity.KEY_I_GAP_LENS, DockSettings.DEFAULT_VIEWER_GAP_LENS_DP).toFloat()
        DockSettings.viewerAddSize = prefs.getInt(SettingsActivity.KEY_I_ADD_SIZE, DockSettings.DEFAULT_VIEWER_ADD_SIZE).toFloat()
        DockSettings.viewerCaptionHeight = prefs.getInt(SettingsActivity.KEY_I_CAP_H, DockSettings.DEFAULT_VIEWER_CAPTION_HEIGHT_DP).toFloat()
        DockSettings.viewerCaptionCorner = prefs.getInt(SettingsActivity.KEY_I_CAP_R, DockSettings.DEFAULT_VIEWER_CAPTION_CORNER_DP).toFloat()
        DockSettings.viewerCaptionSize = prefs.getInt(SettingsActivity.KEY_I_CAP_SIZE, DockSettings.DEFAULT_VIEWER_CAPTION_SIZE).toFloat()
        DockSettings.viewerInfoCorner = prefs.getInt(SettingsActivity.KEY_I_CARD_R, DockSettings.DEFAULT_VIEWER_INFO_CORNER_DP).toFloat()
        DockSettings.viewerInfoPadX = prefs.getInt(SettingsActivity.KEY_I_ROW_X, DockSettings.DEFAULT_VIEWER_INFO_PAD_X_DP).toFloat()
        DockSettings.viewerInfoPadY = prefs.getInt(SettingsActivity.KEY_I_ROW_Y, DockSettings.DEFAULT_VIEWER_INFO_PAD_Y_DP).toFloat()
        DockSettings.viewerInfoSize1 = prefs.getInt(SettingsActivity.KEY_I_SIZE1, DockSettings.DEFAULT_VIEWER_INFO_SIZE1).toFloat()
        DockSettings.viewerInfoSize2 = prefs.getInt(SettingsActivity.KEY_I_SIZE2, DockSettings.DEFAULT_VIEWER_INFO_SIZE2).toFloat()
        DockSettings.viewerInfoWeight = prefs.getInt(SettingsActivity.KEY_I_WEIGHT, DockSettings.DEFAULT_VIEWER_INFO_WEIGHT).toFloat()
        DockSettings.viewerInfoBadgeSize = prefs.getInt(SettingsActivity.KEY_I_BADGE, DockSettings.DEFAULT_VIEWER_INFO_BADGE_SIZE).toFloat()
        DockSettings.viewerClearIconDp = prefs.getInt(SettingsActivity.KEY_I_CLEAR, DockSettings.DEFAULT_VIEWER_CLEAR_ICON_DP).toFloat()
        DockSettings.viewerFillTransparency = prefs.getInt(SettingsActivity.KEY_I_FILL_T, DockSettings.DEFAULT_VIEWER_FILL_TRANSPARENCY).toFloat()
        DockSettings.viewerBarFillPercent = prefs.getInt(SettingsActivity.KEY_V_BAR_FILL, DockSettings.DEFAULT_VIEWER_BAR_FILL_PERCENT).toFloat()
        DockSettings.hapticDurationMs = prefs.getInt(SettingsActivity.KEY_V_HAPTIC_MS, DockSettings.DEFAULT_HAPTIC_DURATION_MS).toFloat()
        DockSettings.dockLightLevel = prefs.getInt(SettingsActivity.KEY_V_DOCK_LIGHT, DockSettings.DEFAULT_DOCK_LIGHT_LEVEL).toFloat()
        DockSettings.dockDarkLevel = prefs.getInt(SettingsActivity.KEY_V_DOCK_DARK, DockSettings.DEFAULT_DOCK_DARK_LEVEL).toFloat()
        DockSettings.viewerTimeInsetDp = prefs.getInt(SettingsActivity.KEY_V_TIME_INSET, DockSettings.DEFAULT_VIEWER_TIME_INSET_DP).toFloat()
        DockSettings.viewerTimeOffsetYDp = prefs.getInt(SettingsActivity.KEY_V_TIME_Y, DockSettings.DEFAULT_VIEWER_TIME_OFFSET_Y_DP).toFloat()
        DockSettings.viewerBarThickDp = prefs.getInt(SettingsActivity.KEY_V_BAR_THICK, DockSettings.DEFAULT_VIEWER_BAR_THICK_DP).toFloat()
        DockSettings.viewerBarThickScrubDp = prefs.getInt(SettingsActivity.KEY_V_BAR_THICK_SCRUB, DockSettings.DEFAULT_VIEWER_BAR_THICK_SCRUB_DP).toFloat()
        DockSettings.viewerStripCenter = prefs.getInt(SettingsActivity.KEY_V_STRIP_CENTER, DockSettings.DEFAULT_VIEWER_STRIP_CENTER).toFloat()
        DockSettings.viewerHapticDndPercent = prefs.getInt(SettingsActivity.KEY_V_HAPTIC_DND, DockSettings.DEFAULT_VIEWER_HAPTIC_DND_PERCENT).toFloat()
        DockSettings.viewerLineGapDp = prefs.getInt(SettingsActivity.KEY_VIEWER_LINE_GAP, DockSettings.DEFAULT_VIEWER_LINE_GAP_DP).toFloat()
        DockSettings.holdMenuBlurDp = prefs.getInt(SettingsActivity.KEY_HOLD_MENU_BLUR, DockSettings.DEFAULT_HOLD_MENU_BLUR_V).toFloat()
        DockSettings.holdMenuLightGray = prefs.getInt(SettingsActivity.KEY_HOLD_MENU_LIGHT, DockSettings.DEFAULT_HOLD_MENU_LIGHT_V).toFloat()
        DockSettings.holdMenuDarkGray = prefs.getInt(SettingsActivity.KEY_HOLD_MENU_DARK, DockSettings.DEFAULT_HOLD_MENU_DARK_V).toFloat()
        DockSettings.holdDragResistPercent = prefs.getInt(SettingsActivity.KEY_HOLD_DRAG_RESIST, DockSettings.DEFAULT_HOLD_DRAG_RESIST_V).toFloat()
        DockSettings.holdDragSpeedDpS = prefs.getInt(SettingsActivity.KEY_HOLD_DRAG_SPEED, DockSettings.DEFAULT_HOLD_DRAG_SPEED_V).toFloat()
        DockSettings.holdMenuHlPercent = prefs.getInt(SettingsActivity.KEY_HOLD_MENU_HL, DockSettings.DEFAULT_HOLD_MENU_HL_V).toFloat()
        DockSettings.holdMenuRefractPercent = prefs.getInt(SettingsActivity.KEY_HOLD_MENU_REFRACT, DockSettings.DEFAULT_HOLD_MENU_REFRACT_V).toFloat()
        DockSettings.holdReturnMs = prefs.getInt(SettingsActivity.KEY_HOLD_RET_MS, DockSettings.DEFAULT_HOLD_RET_MS_V).toFloat()
        DockSettings.holdRetX1 = prefs.getInt(SettingsActivity.KEY_HOLD_RET_X1, DockSettings.DEFAULT_HOLD_RET_X1_V).toFloat()
        DockSettings.holdRetY1 = prefs.getInt(SettingsActivity.KEY_HOLD_RET_Y1, DockSettings.DEFAULT_HOLD_RET_Y1_V).toFloat()
        DockSettings.holdRetX2 = prefs.getInt(SettingsActivity.KEY_HOLD_RET_X2, DockSettings.DEFAULT_HOLD_RET_X2_V).toFloat()
        DockSettings.holdRetY2 = prefs.getInt(SettingsActivity.KEY_HOLD_RET_Y2, DockSettings.DEFAULT_HOLD_RET_Y2_V).toFloat()
        DockSettings.searchLightLevel = prefs.getInt(SettingsActivity.KEY_SEARCH_LIGHT_LEVEL, DockSettings.DEFAULT_SEARCH_LIGHT_LEVEL).toFloat()
        DockSettings.searchDarkLevel = prefs.getInt(SettingsActivity.KEY_SEARCH_DARK_LEVEL, DockSettings.DEFAULT_SEARCH_DARK_LEVEL).toFloat()
        DockSettings.holdMarginDp = prefs.getInt(
            SettingsActivity.KEY_HOLD_MARGIN, DockSettings.DEFAULT_HOLD_MARGIN_DP
        ).toFloat()
        DockSettings.holdMs = prefs.getInt(
            SettingsActivity.KEY_HOLD_MS, DockSettings.DEFAULT_HOLD_MS
        ).toFloat()
        DockSettings.holdRadiusDp = prefs.getInt(
            SettingsActivity.KEY_HOLD_RADIUS, DockSettings.DEFAULT_HOLD_RADIUS_DP
        ).toFloat()
        DockSettings.holdScalePercent = prefs.getInt(
            SettingsActivity.KEY_HOLD_SCALE, DockSettings.DEFAULT_HOLD_SCALE_PERCENT
        ).toFloat()
        DockSettings.tabFadePercent = prefs.getInt(
            SettingsActivity.KEY_TAB_FADE, DockSettings.DEFAULT_TAB_FADE_PERCENT
        ).toFloat()
        DockSettings.tabLiftPercent = prefs.getInt(
            SettingsActivity.KEY_TAB_LIFT, DockSettings.DEFAULT_TAB_LIFT_PERCENT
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
        DockSettings.buttonDragLimitDp = prefs.getInt(
            SettingsActivity.KEY_BUTTON_DRAG_LIMIT, DockSettings.DEFAULT_BUTTON_DRAG_LIMIT_DP
        ).toFloat()
        DockSettings.buttonBouncePercent = prefs.getInt(
            SettingsActivity.KEY_BUTTON_BOUNCE, DockSettings.DEFAULT_BUTTON_BOUNCE_PERCENT
        ).toFloat()
        DockSettings.topButtonBlurDp = prefs.getInt(
            SettingsActivity.KEY_TOP_BUTTON_BLUR, DockSettings.DEFAULT_TOP_BUTTON_BLUR_DP
        ).toFloat()
        DockSettings.viewerMenuIconDp = prefs.getInt(SettingsActivity.KEY_VMENU_ICON, 26).toFloat()
        DockSettings.viewerMenuLabelSp = prefs.getInt(SettingsActivity.KEY_VMENU_LABEL, 12).toFloat()
        DockSettings.viewerMenuLabelWeight = prefs.getInt(SettingsActivity.KEY_VMENU_WEIGHT, 400).toFloat()
        DockSettings.viewerMenuBounce = prefs.getInt(SettingsActivity.KEY_VMENU_BOUNCE, 40).toFloat()
        DockSettings.viewerMenuDragLimitDp = prefs.getInt(SettingsActivity.KEY_VMENU_DRAG, 24).toFloat()
        DockSettings.viewerMenuStretchDp = prefs.getInt(SettingsActivity.KEY_VMENU_STRETCH, 14).toFloat()
        DockSettings.viewerMenuPressDp = prefs.getInt(SettingsActivity.KEY_VMENU_PRESS, 6).toFloat()
        DockSettings.viewerMenuLightPercent = prefs.getInt(SettingsActivity.KEY_VMENU_LIGHT, 15).toFloat()
        DockSettings.viewerMenuLightRadiusPercent = prefs.getInt(SettingsActivity.KEY_VMENU_LIGHT_R, 150).toFloat()
        DockSettings.viewerMenuSpeedPercent = prefs.getInt(SettingsActivity.KEY_VMENU_SPEED, 160).toFloat()
        DockSettings.viewerMenuClosePercent = prefs.getInt("vmenu_close_speed", 200).toFloat()
        DockSettings.viewerMenuBlurPercent = prefs.getInt(SettingsActivity.KEY_VMENU_BLUR, 100).toFloat()
        DockSettings.viewerMenuDelayMs = prefs.getInt(SettingsActivity.KEY_VMENU_DELAY, 120).toFloat()
        DockSettings.viewerMenuNeckPercent = prefs.getInt(SettingsActivity.KEY_VMENU_NECK, 100).toFloat()
        DockSettings.vmSoft = prefs.getInt("vmx_soft", 100).toFloat()
        DockSettings.vmElastic = prefs.getInt("vmx_elastic", 100).toFloat()
        DockSettings.vmW = prefs.getInt("vmx_width", 250).toFloat()
        DockSettings.vmCorner = prefs.getInt("vmx_corner", 30).toFloat()
        DockSettings.vmX = prefs.getInt("vmx_x", 0).toFloat()
        DockSettings.vmY = prefs.getInt("vmx_y", 0).toFloat()
        DockSettings.vmPad = prefs.getInt("vmx_pad", 6).toFloat()
        DockSettings.vmTopRow = prefs.getInt("vmx_top_row", 76).toFloat()
        DockSettings.vmDiv = prefs.getInt("vmx_div", 10).toFloat()
        DockSettings.vmRow = prefs.getInt("vmx_row", 46).toFloat()
        DockSettings.vmGap = prefs.getInt("vmx_icon_gap", 6).toFloat()
        DockSettings.vmRowIcon = prefs.getInt("vmx_row_icon", 22).toFloat()
        DockSettings.vmRowText = prefs.getInt("vmx_row_text", 16).toFloat()
        DockSettings.vmRowWeight = prefs.getInt("vmx_row_weight", 400).toFloat()
        DockSettings.vmRowPad = prefs.getInt("vmx_row_pad", 14).toFloat()
        DockSettings.vmRowGap = prefs.getInt("vmx_row_gap", 14).toFloat()
        DockSettings.vmDivPad = prefs.getInt("vmx_div_pad", 22).toFloat()
        DockSettings.vmDivAlpha = prefs.getInt("vmx_div_alpha", 18).toFloat()
        DockSettings.vmPadAlpha = prefs.getInt("vmx_pad_alpha", 14).toFloat()
        DockSettings.vmPadCorner = prefs.getInt("vmx_pad_corner", 22).toFloat()
        DockSettings.vmSquare = prefs.getInt("vmx_square", 74).toFloat()
        DockSettings.vmSide = prefs.getInt("vmx_side", 8).toFloat()
        DockSettings.vmGlassBlur = prefs.getInt("vmx_g_blur", 100).toFloat()
        DockSettings.vmGlassBend = prefs.getInt("vmx_g_bend", 100).toFloat()
        DockSettings.vmGlassRim = prefs.getInt("vmx_g_rim", 100).toFloat()
        DockSettings.vmGlassGray = prefs.getInt("vmx_g_gray", 100).toFloat()
        DockSettings.vmGlassAlpha = prefs.getInt("vmx_g_alpha", 100).toFloat()
        DockSettings.vmWarp = prefs.getInt("vmx_warp", 100).toFloat()
        DockSettings.safeZoneExtraDp = prefs.getInt(SettingsActivity.KEY_SAFE_ZONE_EXTRA, 0).toFloat()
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


/**
 * Keeps the reason of a crash: the next time the app starts, the report is put on the clipboard
 * (and a message says so), so it can be pasted straight into a chat.
 */
private fun android.app.Activity.installCrashReport() {
    val prefs = getSharedPreferences("gallery_crash", android.content.Context.MODE_PRIVATE)
    val last = prefs.getString("last", null)
    if (!last.isNullOrEmpty()) {
        prefs.edit().remove("last").apply()
        try {
            val cm = getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
            cm.setPrimaryClip(android.content.ClipData.newPlainText("crash", last))
            android.widget.Toast.makeText(this, "App vừa bị lỗi. Báo cáo lỗi đã được sao chép, hãy dán gửi cho mình.", android.widget.Toast.LENGTH_LONG).show()
        } catch (_: Throwable) {
        }
    }
    val old = Thread.getDefaultUncaughtExceptionHandler()
    Thread.setDefaultUncaughtExceptionHandler { th, e ->
        try {
            val sw = java.io.StringWriter()
            e.printStackTrace(java.io.PrintWriter(sw))
            prefs.edit().putString("last", "Thread: ${th.name}\n" + sw.toString().take(6000)).commit()
        } catch (_: Throwable) {
        }
        old?.uncaughtException(th, e)
    }
}
