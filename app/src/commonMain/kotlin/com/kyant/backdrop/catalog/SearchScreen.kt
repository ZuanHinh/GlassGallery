package com.kyant.backdrop.catalog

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

/** The search page: a full page with the "Tìm kiếm" title, set like the "Thư viện" title. Empty for now. */
@Composable
fun SearchPage(open: Boolean, onClose: () -> Unit) {
    SearchBackHandler(open, onClose)
    val light = !isSystemInDarkTheme()
    val bg = if (light) Color.White else Color.Black
    val fg = if (light) Color.Black else Color.White
    AnimatedVisibility(open, enter = fadeIn(tween(250)), exit = fadeOut(tween(200))) {
        Box(
            Modifier
                .fillMaxSize()
                .background(bg)
                .clickable(interactionSource = null, indication = null) { }
        ) {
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
        }
    }
}
