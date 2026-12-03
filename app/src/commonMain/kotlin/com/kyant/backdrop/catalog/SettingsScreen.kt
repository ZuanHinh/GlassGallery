package com.kyant.backdrop.catalog

import androidx.compose.foundation.background
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.draw.paint
import androidx.compose.ui.Alignment
import androidx.compose.runtime.key
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.backdrops.rememberCanvasBackdrop
import com.kyant.backdrop.catalog.components.LiquidSlider
import kotlin.math.roundToInt

class SettingSpec(
    val key: String,
    val label: String,
    val short: String,
    val hint: String,
    val default: Int,
    val min: Int,
    val max: Int,
    val unit: String
)

/** Tuning screen: every slider is a Liquid Glass slider. */
@Composable
fun SettingsScreen(
    specs: List<SettingSpec>,
    initial: (SettingSpec) -> Int,
    onChange: (SettingSpec, Int) -> Unit,
    licenses: List<LicenseEntry>,
    nav: SettingsNav
) {
    val dark = isSystemInDarkTheme()
    val background = if (dark) Color(0xFF121212) else Color.White
    val textColor = if (dark) Color.White else Color.Black
    val accent = if (dark) Color(0xFF0091FF) else Color(0xFF0088FF)
    val backdrop = rememberCanvasBackdrop { drawRect(background) }
    val values = remember {
        mutableStateMapOf<String, Int>().apply {
            specs.forEach { put(it.key, initial(it).coerceIn(it.min, it.max)) }
        }
    }
    val bold = AppFonts.family(700)
    val regular = AppFonts.family(400)

    val rowColor = if (dark) Color(0xFF444444) else Color(0xFFE9E9EE)
    val chevronColor = if (dark) Color(0xFF9A9A9A) else Color(0xFFB0B0B5)

    WithAppleOverscroll {
        SelectionContainer {
            when (val page = nav.page) {
                SettingsPage.Main -> key("main") {
                    Column(
                        Modifier
                            .fillMaxSize()
                            .background(background)
                            .windowInsetsPadding(WindowInsets.systemBars)
                            .verticalScroll(rememberScrollState())
                            .padding(24.dp)
                    ) {
                        BasicText(
                            AppStrings.pick("Cài đặt giao diện", "Appearance settings"),
                            style = TextStyle(textColor, 24.sp, fontFamily = bold)
                        )
                        BasicText(
                            AppStrings.pick("Số liệu hiện tại: ", "Current values: ") + specs.joinToString(", ") {
                                "${it.short} ${values[it.key]}${it.unit}"
                            },
                            modifier = Modifier.padding(top = 12.dp),
                            style = TextStyle(textColor, 14.sp, fontFamily = regular)
                        )

            specs.forEach { spec ->
                val current = values[spec.key] ?: spec.default
                Column(Modifier.padding(top = 28.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        BasicText(
                            spec.label,
                            modifier = Modifier.padding(end = 12.dp),
                            style = TextStyle(textColor, 18.sp, fontFamily = bold)
                        )
                        BasicText(
                            "$current${spec.unit}",
                            style = TextStyle(accent, 16.sp, fontFamily = regular)
                        )
                    }
                    LiquidSlider(
                        value = { (values[spec.key] ?: spec.default).toFloat() },
                        onValueChange = { v ->
                            val n = v.roundToInt().coerceIn(spec.min, spec.max)
                            if (values[spec.key] != n) {
                                values[spec.key] = n
                                onChange(spec, n)
                            }
                        },
                        valueRange = spec.min.toFloat()..spec.max.toFloat(),
                        visibilityThreshold = 0.01f,
                        backdrop = backdrop,
                        modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp)
                    )
                    BasicText(
                        "${spec.hint} ${AppStrings.pick("Mặc định", "Default")}: ${spec.default}${spec.unit}.",
                        modifier = Modifier.alpha(0.7f),
                        style = TextStyle(textColor, 13.sp, fontFamily = regular)
                    )
                }
            }


                        // Licences: one rounded row that opens its own page
                        Box(Modifier.padding(top = 40.dp)) {
                            SettingsRow(
                                title = AppStrings.pick("Giấy phép", "Licences"),
                                subtitle = null,
                                rowColor = rowColor,
                                chevronColor = chevronColor,
                                textColor = textColor,
                                font = regular,
                                showSealIcon = true,
                                onClick = { nav.page = SettingsPage.Licenses }
                            )
                        }
                    }
                }

                SettingsPage.Licenses -> key("licenses") {
                    Column(
                        Modifier
                            .fillMaxSize()
                            .background(background)
                            .windowInsetsPadding(WindowInsets.systemBars)
                            .verticalScroll(rememberScrollState())
                            .padding(24.dp)
                    ) {
                        BasicText(
                            "‹ " + AppStrings.pick("Cài đặt", "Settings"),
                            modifier = Modifier.clickable { nav.back() },
                            style = TextStyle(accent, 17.sp, fontFamily = regular)
                        )
                        BasicText(
                            AppStrings.pick("Giấy phép", "Licences"),
                            modifier = Modifier.padding(top = 16.dp, bottom = 20.dp),
                            style = TextStyle(textColor, 28.sp, fontFamily = bold)
                        )
                        licenses.forEachIndexed { i, entry ->
                            Box(Modifier.padding(bottom = 12.dp)) {
                                SettingsRow(
                                    title = entry.title,
                                    subtitle = entry.subtitle,
                                    rowColor = rowColor,
                                    chevronColor = chevronColor,
                                    textColor = textColor,
                                    font = regular,
                                    showSealIcon = false,
                                    onClick = { nav.page = SettingsPage.License(i) }
                                )
                            }
                        }
                    }
                }

                is SettingsPage.License -> key("license-${page.index}") {
                    val entry = licenses.getOrNull(page.index)
                    Column(
                        Modifier
                            .fillMaxSize()
                            .background(background)
                            .windowInsetsPadding(WindowInsets.systemBars)
                            .verticalScroll(rememberScrollState())
                            .padding(24.dp)
                    ) {
                        BasicText(
                            "‹ " + AppStrings.pick("Giấy phép", "Licences"),
                            modifier = Modifier.clickable { nav.back() },
                            style = TextStyle(accent, 17.sp, fontFamily = regular)
                        )
                        BasicText(
                            entry?.title ?: "",
                            modifier = Modifier.padding(top = 16.dp, bottom = 16.dp),
                            style = TextStyle(textColor, 24.sp, fontFamily = bold)
                        )
                        BasicText(
                            entry?.text ?: "",
                            style = TextStyle(textColor, 12.sp, fontFamily = regular)
                        )
                    }
                }
            }
        }
    }
}

/** Fully rounded row in the iOS Settings style: blue rounded-square icon, title, chevron. */
@Composable
private fun SettingsRow(
    title: String,
    subtitle: String?,
    rowColor: Color,
    chevronColor: Color,
    textColor: Color,
    font: FontFamily,
    showSealIcon: Boolean,
    onClick: () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(68.dp)
            .clip(RoundedCornerShape(50))
            .background(rowColor)
            .clickable(onClick = onClick)
            .padding(start = 18.dp, end = 22.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (showSealIcon) {
            Box(
                Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF4DCEFF)),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    Modifier
                        .size(26.dp)
                        .paint(
                            rememberVectorPainter(SealIcon),
                            colorFilter = ColorFilter.tint(Color.White),
                            contentScale = ContentScale.Fit
                        )
                )
            }
            Spacer(Modifier.width(14.dp))
        } else {
            Spacer(Modifier.width(6.dp))
        }
        Column(Modifier.weight(1f)) {
            BasicText(title, style = TextStyle(textColor, 17.sp, fontFamily = font))
            if (subtitle != null) {
                BasicText(
                    subtitle,
                    modifier = Modifier.alpha(0.6f),
                    style = TextStyle(textColor, 12.sp, fontFamily = font)
                )
            }
        }
        BasicText("›", style = TextStyle(chevronColor, 26.sp, fontFamily = font))
    }
}
