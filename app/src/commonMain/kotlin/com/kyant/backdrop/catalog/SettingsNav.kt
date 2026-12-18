package com.kyant.backdrop.catalog

import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.Modifier
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

sealed interface SettingsPage {
    data object Main : SettingsPage
    data object Licenses : SettingsPage
    data class Group(val index: Int) : SettingsPage
    data class License(val index: Int) : SettingsPage
}

/** Which page of the settings is open: settings, list of licences, or one licence. */
class SettingsNav {
    var page: SettingsPage by mutableStateOf(SettingsPage.Main)

    /** How far the back gesture has pulled the page (0..1) */
    var backProgress by mutableFloatStateOf(0f)

    /** Goes one level back. Returns false when already on the main page. */
    fun back(): Boolean = when (page) {
        SettingsPage.Main -> false
        SettingsPage.Licenses -> { page = SettingsPage.Main; true }
        is SettingsPage.Group -> { page = SettingsPage.Main; true }
        is SettingsPage.License -> { page = SettingsPage.Licenses; true }
    }
}

class LicenseEntry(val title: String, val subtitle: String, val text: String)

/** A sub-page of the settings: a list of sliders, or the zoom-curve pad when [curveKeys] is set. */
class SettingsGroup(
    val title: String,
    val subtitle: String?,
    val keys: List<String>,
    /** x1, y1, x2, y2 keys: shown as a square pad with two draggable handles instead of sliders */
    val curveKeys: List<String>? = null,
    /** Several named curve pads on one page: (title, x1 y1 x2 y2 keys) */
    val curveSets: List<Pair<String, List<String>>> = emptyList(),
    /** Show the Liquid Glass profile picker (iOS 26 / iOS 27) at the top of the page */
    val profilePicker: Boolean = false,
    /** Colours picked in a colour sheet (their four keys are not shown as sliders) */
    val colorPickers: List<ColorPickerSpec> = emptyList()
)

/** A named look: choosing it writes these values. */
class GlassPreset(val name: String, val values: Map<String, Int>)

/** Remembers what the user set under each Liquid Glass look, so switching looks doesn't lose it. */
interface ProfileStore {
    fun save(profile: Int, values: Map<String, Int>)
    fun load(profile: Int, keys: List<String>): Map<String, Int>?
    fun clear()
}

@Composable
fun SettingsBackWrap(nav: SettingsNav, content: @Composable () -> Unit) {
    Box(
        Modifier.graphicsLayer {
            val pr = nav.backProgress
            scaleX = 1f - 0.08f * pr
            scaleY = 1f - 0.08f * pr
            translationX = pr * 24.dp.toPx()
            alpha = 1f - 0.3f * pr
        }
    ) { content() }
}
