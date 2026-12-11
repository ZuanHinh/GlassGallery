package com.kyant.backdrop.catalog

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable

@Composable
actual fun SearchBackHandler(enabled: Boolean, onBack: () -> Unit) {
    BackHandler(enabled = enabled, onBack = onBack)
}
