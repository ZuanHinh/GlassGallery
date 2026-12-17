package com.kyant.backdrop.catalog

import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

@Composable
actual fun rememberOpenSettings(): () -> Unit {
    val context = LocalContext.current
    return remember(context) {
        {
            try {
                context.startActivity(
                    Intent(Intent.ACTION_APPLICATION_PREFERENCES).setPackage(context.packageName)
                )
            } catch (_: Throwable) {
            }
        }
    }
}
