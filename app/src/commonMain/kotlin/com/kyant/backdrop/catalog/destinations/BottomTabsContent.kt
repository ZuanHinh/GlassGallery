package com.kyant.backdrop.catalog.destinations

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.paint
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberCombinedBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.catalog.AppsTabIcon
import com.kyant.backdrop.catalog.BackdropDemoScaffold
import com.kyant.backdrop.catalog.HomeTabIcon
import com.kyant.backdrop.catalog.SearchTabIcon
import com.kyant.backdrop.catalog.UpdatesTabIcon
import com.kyant.backdrop.catalog.components.LiquidBottomTab
import com.kyant.backdrop.catalog.components.LiquidBottomTabs

private class StoreTab(val title: String, val icon: ImageVector)

private val placeholderGradients = listOf(
    listOf(Color(0xFFFF9A8B), Color(0xFFFF6A88)),
    listOf(Color(0xFF84FAB0), Color(0xFF8FD3F4)),
    listOf(Color(0xFFA18CD1), Color(0xFFFBC2EB))
)

private val storeTabs = listOf(
    StoreTab("Trang chủ", HomeTabIcon),
    StoreTab("Ứng dụng", AppsTabIcon),
    StoreTab("Cập nhật", UpdatesTabIcon),
    StoreTab("Tìm kiếm", SearchTabIcon)
)

@Composable
fun BottomTabsContent() {
    val isLightTheme = !isSystemInDarkTheme()
    val contentColor = if (isLightTheme) Color.Black else Color.White
    val iconColorFilter = ColorFilter.tint(contentColor)

    BackdropDemoScaffold { backdrop ->
        BoxWithConstraints(Modifier.fillMaxSize()) {
            // Dock width never exceeds its portrait width (shorter screen side minus margins)
            val horizontalMargin = 36f.dp
            val maxDockWidth = min(maxWidth, maxHeight) - horizontalMargin * 2

            var selectedTabIndex by rememberSaveable { mutableIntStateOf(0) }

            // The scrolling content is recorded too, so the glass dock can see through to it
            val contentBackdrop = rememberLayerBackdrop()
            val dockBackdrop = rememberCombinedBackdrop(backdrop, contentBackdrop)

            // Large page title (changes with the selected tab)
            BasicText(
                storeTabs[selectedTabIndex].title,
                Modifier
                    .align(Alignment.TopStart)
                    .statusBarsPadding()
                    .padding(start = 20f.dp, top = 16f.dp),
                style = TextStyle(contentColor, 34f.sp, FontWeight.Bold)
            )

            // Temporary showcase: 3:4 cards stacked vertically, each as wide as the dock
            Column(
                Modifier
                    .fillMaxSize()
                    .layerBackdrop(contentBackdrop)
                    .statusBarsPadding()
                    .padding(top = 72f.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16f.dp)
            ) {
                placeholderGradients.forEach { colors ->
                    Box(
                        Modifier
                            .padding(horizontal = horizontalMargin)
                            .widthIn(max = maxDockWidth)
                            .fillMaxWidth()
                            .aspectRatio(3f / 4f)
                            .clip(RoundedCornerShape(20f.dp))
                            .background(Brush.linearGradient(colors))
                    )
                }
            }

            LiquidBottomTabs(
                selectedTabIndex = { selectedTabIndex },
                onTabSelected = { selectedTabIndex = it },
                backdrop = dockBackdrop,
                tabsCount = storeTabs.size,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(start = horizontalMargin, end = horizontalMargin, bottom = 24f.dp)
                    .widthIn(max = maxDockWidth)
            ) {
                storeTabs.forEachIndexed { index, tab ->
                    val painter = rememberVectorPainter(tab.icon)
                    LiquidBottomTab({ selectedTabIndex = index }) {
                        Box(
                            Modifier
                                .size(28f.dp)
                                .paint(painter, colorFilter = iconColorFilter)
                        )
                        BasicText(
                            tab.title,
                            style = TextStyle(contentColor, 12f.sp)
                        )
                    }
                }
            }
        }
    }
}
