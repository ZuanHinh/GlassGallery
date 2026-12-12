package com.kyant.backdrop.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.paint
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.catalog.components.LiquidButton
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontSynthesis
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Back button / gesture for the search page. */
@Composable
expect fun SearchBackHandler(enabled: Boolean, onBack: () -> Unit)

/** Back gesture that follows the finger (Android 14+): progress 0..1, then commit or cancel. */
@Composable
expect fun SheetBackHandler(enabled: Boolean, onProgress: (Float) -> Unit, onCommit: () -> Unit, onCancel: () -> Unit)

/** The search page: a full page with the "Tìm kiếm" title, set like the "Thư viện" title; the search bar sits at the bottom. */
@Composable
fun SearchPage(open: Boolean, onClose: () -> Unit) {
    SearchBackHandler(open, onClose)
    val light = !isSystemInDarkTheme()
    val bg = if (light) Color.White else Color.Black
    val fg = if (light) Color.Black else Color.White
    AnimatedVisibility(open, enter = fadeIn(tween(250)), exit = fadeOut(tween(200))) {
        val backdrop = rememberLayerBackdrop()
        val focus = remember { FocusRequester() }
        val keyboard = LocalSoftwareKeyboardController.current
        val focusManager = LocalFocusManager.current
        var query by remember { mutableStateOf("") }
        // The keyboard comes up by itself
        LaunchedEffect(Unit) {
            kotlinx.coroutines.delay(120)
            focus.requestFocus()
            keyboard?.show()
        }
        val gray = (if (light) DockSettings.viewerLightGray else DockSettings.viewerDarkGray) / 100f
        val surface = Color(gray, gray, gray, (1f - DockSettings.viewerTransparencyPercent / 100f) * 0.8f)
        val closeSize = DockSettings.topButtonSizeDp.dp
        Box(
            Modifier
                .fillMaxSize()
                .clickable(interactionSource = null, indication = null) { }
        ) {
            Box(Modifier.fillMaxSize().layerBackdrop(backdrop).background(bg))
            Column(Modifier.statusBarsPadding().padding(start = 20.dp, top = 16.dp)) {
                BasicText(
                    AppStrings.pick("Tìm kiếm", "Search"),
                    style = TextStyle(
                        fg,
                        34f.sp,
                        FontWeight.Normal,
                        fontFamily = AppFonts.family(DockSettings.titleWeight),
                        fontSynthesis = FontSynthesis.None
                    )
                )
            }
            Row(
                Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(start = 20.dp, end = 20.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // The bar: glass like the video bar, not draggable
                LiquidButton(
                    onClick = { focus.requestFocus() },
                    backdrop = backdrop,
                    modifier = Modifier.weight(1f).height(DockSettings.viewerButtonDp.dp),
                    isInteractive = false,
                    surfaceColor = surface,
                    blurDp = DockSettings.viewerBlurDp,
                    horizontalPadding = 16.dp,
                    highlightAngle = DockSettings.buttonHighlightAngle,
                    highlightBrightness = DockSettings.viewerHighlightBrightness / 100f,
                    refraction = DockSettings.viewerRefractionPercent / 100f,
                    dampingRatio = DockSettings.buttonDampingRatio,
                    dragLimit = DockSettings.viewerDragLimitDp.dp
                ) {
                    Box(
                        Modifier.size(20.dp).paint(
                            rememberVectorPainter(SearchIcon),
                            colorFilter = ColorFilter.tint(Color(0xFF979797)),
                            contentScale = ContentScale.Fit
                        )
                    )
                    Box(Modifier.weight(1f).padding(start = 8.dp), contentAlignment = Alignment.CenterStart) {
                        val style = TextStyle(fg, 17.sp, fontFamily = AppFonts.family(400), fontSynthesis = FontSynthesis.None)
                        if (query.isEmpty()) {
                            BasicText(
                                AppStrings.pick("Tìm trong thư viện...", "Search your Library..."),
                                maxLines = 1,
                                style = style.copy(color = Color(0xFF979797))
                            )
                        }
                        BasicTextField(
                            value = query,
                            onValueChange = { query = it },
                            singleLine = true,
                            textStyle = style,
                            cursorBrush = SolidColor(Color(0xFF0A84FF)),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            modifier = Modifier.fillMaxWidth().focusRequester(focus)
                        )
                    }
                }
                // Close, as big as the round buttons beside the title
                LiquidButton(
                    onClick = { keyboard?.hide(); focusManager.clearFocus(); onClose() },
                    backdrop = backdrop,
                    modifier = Modifier.size(closeSize),
                    surfaceColor = surface,
                    blurDp = DockSettings.viewerBlurDp,
                    horizontalPadding = 0.dp,
                    highlightAngle = DockSettings.buttonHighlightAngle,
                    highlightBrightness = DockSettings.viewerHighlightBrightness / 100f,
                    refraction = DockSettings.viewerRefractionPercent / 100f,
                    dampingRatio = DockSettings.buttonDampingRatio,
                    dragLimit = DockSettings.viewerDragLimitDp.dp
                ) {
                    Box(
                        Modifier.size(DockSettings.shareCloseIcon.dp).paint(
                            rememberVectorPainter(ViewerClearIcon),
                            colorFilter = ColorFilter.tint(fg),
                            contentScale = ContentScale.Fit
                        )
                    )
                }
            }
        }
    }
}
