package com.kyant.backdrop.catalog

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Display language. The host sets [vietnamese] from the app's locale (the per-app language
 * chosen in the phone's system settings): Vietnamese for "vi", English for everything else.
 */
object AppStrings {
    var vietnamese by mutableStateOf(true)

    fun pick(vi: String, en: String): String = if (vietnamese) vi else en
}
