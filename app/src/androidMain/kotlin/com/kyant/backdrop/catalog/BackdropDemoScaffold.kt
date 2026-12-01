package com.kyant.backdrop.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop

@Composable
actual fun BackdropDemoScaffold(
    modifier: Modifier,
    content: @Composable BoxScope.(backdrop: LayerBackdrop) -> Unit
) {
    // Plain background that follows the device theme: white (light) / black (dark).
    val backgroundColor = if (isSystemInDarkTheme()) Color.Black else Color.White

    Box(
        Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        val backdrop = rememberLayerBackdrop()

        Box(
            Modifier
                .layerBackdrop(backdrop)
                .then(modifier)
                .fillMaxSize()
                .background(backgroundColor)
        )

        content(backdrop)
    }
}
