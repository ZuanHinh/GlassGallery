package com.kyant.backdrop.catalog

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable

@Composable
actual fun SearchBackHandler(enabled: Boolean, onBack: () -> Unit) {
    BackHandler(enabled = enabled, onBack = onBack)
}

@Composable
actual fun SheetBackHandler(enabled: Boolean, onProgress: (Float) -> Unit, onCommit: () -> Unit, onCancel: () -> Unit) {
    androidx.activity.compose.PredictiveBackHandler(enabled = enabled) { progress ->
        try {
            progress.collect { e -> onProgress(e.progress) }
            onCommit()
        } catch (e: kotlin.coroutines.cancellation.CancellationException) {
            onCancel()
        }
    }
}
