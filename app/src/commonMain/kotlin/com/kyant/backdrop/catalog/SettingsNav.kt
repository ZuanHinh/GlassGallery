package com.kyant.backdrop.catalog

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

sealed interface SettingsPage {
    data object Main : SettingsPage
    data object Licenses : SettingsPage
    data class License(val index: Int) : SettingsPage
}

/** Which page of the settings is open: settings, list of licences, or one licence. */
class SettingsNav {
    var page: SettingsPage by mutableStateOf(SettingsPage.Main)

    /** Goes one level back. Returns false when already on the main page. */
    fun back(): Boolean = when (page) {
        SettingsPage.Main -> false
        SettingsPage.Licenses -> { page = SettingsPage.Main; true }
        is SettingsPage.License -> { page = SettingsPage.Licenses; true }
    }
}

class LicenseEntry(val title: String, val subtitle: String, val text: String)
