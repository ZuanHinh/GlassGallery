package com.kyant.backdrop.catalog.destinations

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.paint
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberCombinedBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.catalog.BackdropDemoScaffold
import com.kyant.backdrop.catalog.CollectionsTabIcon
import com.kyant.backdrop.catalog.LibraryTabIcon
import com.kyant.backdrop.catalog.PhotoGrid
import com.kyant.backdrop.catalog.components.LiquidBottomTab
import com.kyant.backdrop.catalog.components.LiquidBottomTabs

private class StoreTab(val title: String, val icon: ImageVector)

private val storeTabs = listOf(
    StoreTab("Thư viện", LibraryTabIcon),
    StoreTab("Bộ sưu tập", CollectionsTabIcon)
)

private val DockBottomMargin = 12.dp
private val DockHeight = 64.dp

@Composable
fun BottomTabsContent() {
    val isLightTheme = !isSystemInDarkTheme()
    val contentColor = if (isLightTheme) Color.Black else Color.White
    val iconColorFilter = ColorFilter.tint(contentColor)

    BackdropDemoScaffold { backdrop ->
        var selectedTabIndex by rememberSaveable { mutableIntStateOf(0) }

        // The content is recorded too, so the glass dock can see through to it
        val contentBackdrop = rememberLayerBackdrop()
        val dockBackdrop = rememberCombinedBackdrop(backdrop, contentBackdrop)

        // Keep the newest photos reachable above the dock
        val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        val gridPadding = PaddingValues(bottom = navBottom + DockBottomMargin + DockHeight + 8.dp)

        if (selectedTabIndex == 0) {
            PhotoGrid(
                Modifier.fillMaxSize().layerBackdrop(contentBackdrop),
                contentPadding = gridPadding
            )
        } else {
            Box(Modifier.fillMaxSize().layerBackdrop(contentBackdrop))
        }

        // Large page title (changes with the selected tab), with a soft shadow to stay readable
        BasicText(
            storeTabs[selectedTabIndex].title,
            Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .padding(start = 20f.dp, top = 16f.dp),
            style = TextStyle(
                contentColor,
                34f.sp,
                FontWeight.Bold,
                shadow = Shadow(
                    color = (if (isLightTheme) Color.White else Color.Black).copy(alpha = 0.6f),
                    offset = Offset.Zero,
                    blurRadius = 16f
                )
            )
        )

        LiquidBottomTabs(
            selectedTabIndex = { selectedTabIndex },
            onTabSelected = { selectedTabIndex = it },
            backdrop = dockBackdrop,
            tabsCount = storeTabs.size,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .navigationBarsPadding()
                .padding(start = 20f.dp, bottom = DockBottomMargin)
                .width(208f.dp)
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
