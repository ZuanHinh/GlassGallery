package com.kyant.backdrop.catalog

import androidx.compose.foundation.background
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
    licenseText: String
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

    SelectionContainer {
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

            BasicText(
                AppStrings.pick("Giấy phép phông chữ Pretendard", "Pretendard font license"),
                modifier = Modifier.padding(top = 36.dp),
                style = TextStyle(textColor, 18.sp, fontFamily = bold)
            )
            BasicText(
                licenseText,
                modifier = Modifier.padding(top = 8.dp).alpha(0.7f),
                style = TextStyle(textColor, 11.sp, fontFamily = regular)
            )
        }
    }
}
