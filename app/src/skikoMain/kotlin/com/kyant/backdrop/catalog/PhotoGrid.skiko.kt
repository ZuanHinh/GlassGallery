package com.kyant.backdrop.catalog

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

// The photo library only exists on Android.
@Composable
actual fun PhotoGrid(
    controller: PhotoGridController,
    modifier: Modifier,
    contentPadding: PaddingValues
) {
}
