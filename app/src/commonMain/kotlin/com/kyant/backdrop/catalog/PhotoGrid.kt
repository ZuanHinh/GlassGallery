package com.kyant.backdrop.catalog

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Full-screen photo library: 4 photos per row, oldest at the top, newest at the bottom.
 * Opens scrolled to the newest photo.
 */
@Composable
expect fun PhotoGrid(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp)
)
