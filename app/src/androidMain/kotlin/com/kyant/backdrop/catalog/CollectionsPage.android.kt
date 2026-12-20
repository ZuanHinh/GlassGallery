package com.kyant.backdrop.catalog

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

@Composable
actual fun rememberHaptic(): (Float) -> Unit {
    val context = LocalContext.current
    return remember(context) { { s: Float -> hapticTick(context, s) } }
}
