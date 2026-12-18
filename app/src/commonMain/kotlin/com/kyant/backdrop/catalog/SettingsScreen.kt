package com.kyant.backdrop.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.Canvas
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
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
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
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
    groups: List<SettingsGroup>,
    nav: SettingsNav,
    presets: List<GlassPreset> = emptyList(),
    presetKey: String = "",
    profileStore: ProfileStore? = null
) {
    val dark = isSystemInDarkTheme()
    var colorEdit by remember { mutableStateOf<ColorPickerSpec?>(null) }
    val background = if (dark) Color(0xFF121212) else Color.White
    val textColor = if (dark) Color.White else Color.Black
    val accent = if (dark) Color(0xFF45B2FF) else Color(0xFF0088FF)
    val backdrop = rememberCanvasBackdrop { drawRect(background) }
    val values = remember {
        mutableStateMapOf<String, Int>().apply {
            specs.forEach { put(it.key, initial(it).coerceIn(it.min, it.max)) }
        }
    }
    val bold = AppFonts.family(700)
    val regular = AppFonts.family(400)

    // The value a setting returns to: the active Liquid Glass look if it defines one, else the built-in default
    fun resetTarget(spec: SettingSpec): Int {
        val preset = presets.getOrNull(values[presetKey] ?: 0)
        return (preset?.values?.get(spec.key) ?: spec.default).coerceIn(spec.min, spec.max)
    }
    fun resetOne(spec: SettingSpec) {
        val n = resetTarget(spec)
        if (values[spec.key] != n) {
            values[spec.key] = n
            onChange(spec, n)
        }
    }
    fun resetKeys(keys: List<String>) {
        keys.forEach { k -> specs.firstOrNull { it.key == k }?.let { resetOne(it) } }
    }
    fun applyPreset(index: Int) {
        val preset = presets.getOrNull(index) ?: return
        val old = values[presetKey] ?: 0
        // The sliders on the Liquid Glass page belong to the look: keep what was set under the one we leave
        val ownKeys = groups.firstOrNull { it.profilePicker }?.keys.orEmpty()
        if (old != index) {
            profileStore?.save(old, ownKeys.mapNotNull { k -> values[k]?.let { k to it } }.toMap())
        }
        val saved = if (old != index) profileStore?.load(index, ownKeys) else null
        specs.firstOrNull { it.key == presetKey }?.let {
            values[it.key] = index
            onChange(it, index)
        }
        // Saved values of the look we enter win; otherwise the look's own value, else the built-in default
        (ownKeys + presets.flatMap { it.values.keys }).distinct().forEach { k ->
            specs.firstOrNull { it.key == k }?.let { s ->
                val n = (saved?.get(k) ?: preset.values[k] ?: s.default).coerceIn(s.min, s.max)
                if (values[k] != n) {
                    values[k] = n
                    onChange(s, n)
                }
            }
        }
    }

    val rowColor = if (dark) Color(0xFF444444) else Color(0xFFE9E9EE)
    val chevronColor = if (dark) Color(0xFF9A9A9A) else Color(0xFFB0B0B5)

    Box(Modifier.fillMaxSize()) {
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
                            AppStrings.pick("Số liệu hiện tại: ", "Current values: ") + specs.filter { !it.key.startsWith("glass_") }.joinToString(", ") {
                                "${it.short} ${values[it.key]}${it.unit}"
                            },
                            modifier = Modifier.padding(top = 12.dp),
                            style = TextStyle(textColor, 14.sp, fontFamily = regular)
                        )

                        Column(Modifier.padding(top = 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            groups.forEachIndexed { gi, g ->
                                SettingsRow(
                                    title = g.title,
                                    subtitle = g.subtitle,
                                    rowColor = rowColor,
                                    chevronColor = chevronColor,
                                    textColor = textColor,
                                    font = regular,
                                    showSealIcon = false,
                                    onClick = { nav.page = SettingsPage.Group(gi) }
                                )
                            }
                        }

                        BasicText(
                            AppStrings.pick("Đặt lại tất cả cài đặt", "Reset all settings"),
                            modifier = Modifier
                                .padding(top = 24.dp)
                                .clickable {
                                    // back to the first look, then every setting to that look's value
                                    profileStore?.clear()
                                    specs.firstOrNull { it.key == presetKey }?.let { resetOne(it) }
                                    resetKeys(specs.map { it.key })
                                },
                            style = TextStyle(accent, 17.sp, fontFamily = regular)
                        )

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

                is SettingsPage.Group -> key("group-${page.index}") {
                    val g = groups.getOrNull(page.index)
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
                            g?.title ?: "",
                            modifier = Modifier.padding(top = 16.dp, bottom = 4.dp),
                            style = TextStyle(textColor, 28.sp, fontFamily = bold)
                        )
                        if (g?.profilePicker == true && presets.isNotEmpty()) {
                            Row(
                                Modifier.fillMaxWidth().padding(top = 12.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                val active = values[presetKey] ?: 0
                                presets.forEachIndexed { pi, preset ->
                                    val on = pi == active
                                    Box(
                                        Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(if (on) accent else rowColor)
                                            .clickable { applyPreset(pi) }
                                            .padding(vertical = 14.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        BasicText(
                                            preset.name,
                                            style = TextStyle(if (on) Color.White else textColor, 17.sp, fontFamily = bold)
                                        )
                                    }
                                }
                            }
                            BasicText(
                                AppStrings.pick(
                                    "Chọn kiểu sẽ ghi các giá trị của kiểu đó vào những thanh bên dưới. Bạn vẫn chỉnh từng thanh được, và \"Đặt lại\" đưa về giá trị của kiểu đang chọn.",
                                    "Picking a look writes its values into the sliders below. You can still change each one, and \"Reset\" returns it to the picked look's value."
                                ),
                                modifier = Modifier.padding(top = 10.dp).alpha(0.7f),
                                style = TextStyle(textColor, 13.sp, fontFamily = regular)
                            )
                        }
                        if (g != null && g.keys.isNotEmpty()) {
                            BasicText(
                                AppStrings.pick("Đặt lại cả nhóm này", "Reset this whole group"),
                                modifier = Modifier.padding(top = 14.dp).clickable { resetKeys(g.keys) },
                                style = TextStyle(accent, 16.sp, fontFamily = regular)
                            )
                        }
                        if (g?.curveKeys != null) {
                            val ks = g.curveKeys.mapNotNull { k -> specs.firstOrNull { it.key == k } }
                            if (ks.size == 4) {
                                CurvePad(
                                    specs = ks,
                                    values = values,
                                    onChange = onChange,
                                    padColor = rowColor,
                                    lineColor = textColor,
                                    accent = accent,
                                    textColor = textColor,
                                    font = regular
                                )
                            }
                        }
                        val pickerKeys = g?.colorPickers.orEmpty().flatMap { listOf(it.r, it.g, it.b, it.a) }.toSet()
                        val groupSpecs = g?.keys.orEmpty().filter { it !in pickerKeys }.mapNotNull { k -> specs.firstOrNull { it.key == k } }
                        @Composable
                        fun SpecItem(spec: SettingSpec) {
                val current = values[spec.key] ?: spec.default
                Column(Modifier.padding(top = 28.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        BasicText(
                            spec.label,
                            modifier = Modifier.padding(end = 12.dp),
                            style = TextStyle(textColor, 18.sp, fontFamily = bold)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            if (current != resetTarget(spec)) {
                                BasicText(
                                    AppStrings.pick("Đặt lại", "Reset"),
                                    modifier = Modifier.clickable { resetOne(spec) },
                                    style = TextStyle(accent, 16.sp, fontFamily = bold)
                                )
                            }
                            BasicText(
                                if (spec.min == 0 && spec.max == 1) AppStrings.pick(if (current == 1) "Bật" else "Tắt", if (current == 1) "On" else "Off") else "$current${spec.unit}",
                                style = TextStyle(accent, 16.sp, fontFamily = regular)
                            )
                        }
                    }
                    if (spec.min == 0 && spec.max == 1) {
                        val on = current == 1
                        Box(
                            Modifier
                                .padding(vertical = 10.dp)
                                .width(56.dp)
                                .height(34.dp)
                                .clip(RoundedCornerShape(17.dp))
                                .background(if (on) accent else rowColor)
                                .clickable {
                                    val n = if (on) 0 else 1
                                    values[spec.key] = n
                                    onChange(spec, n)
                                }
                        ) {
                            Box(
                                Modifier
                                    .align(if (on) Alignment.CenterEnd else Alignment.CenterStart)
                                    .padding(3.dp)
                                    .size(28.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color.White)
                            )
                        }
                    } else LiquidSlider(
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
                        "${spec.hint} ${AppStrings.pick("Mặc định", "Default")}: ${resetTarget(spec)}${spec.unit}.",
                        modifier = Modifier.alpha(0.7f),
                        style = TextStyle(textColor, 13.sp, fontFamily = regular)
                    )
                }
                                    }
                        g?.curveSets?.forEach { (title, keys) ->
                            val ks = keys.take(4).mapNotNull { k -> specs.firstOrNull { it.key == k } }
                            if (ks.size == 4) {
                                BasicText(
                                    title,
                                    modifier = Modifier.padding(top = 28.dp, bottom = 4.dp),
                                    style = TextStyle(textColor, 18.sp, fontFamily = bold)
                                )
                                CurvePad(
                                    specs = ks,
                                    values = values,
                                    onChange = onChange,
                                    padColor = rowColor,
                                    lineColor = textColor,
                                    accent = accent,
                                    textColor = textColor,
                                    font = regular
                                )
                                keys.getOrNull(4)?.let { mk -> specs.firstOrNull { it.key == mk }?.let { SpecItem(it) } }
                            }
                        }
                        groupSpecs.forEach { spec -> SpecItem(spec) }
                        g?.colorPickers?.forEach { cp ->
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(top = 24.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(rowColor)
                                    .clickable { colorEdit = cp }
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                BasicText(cp.title, Modifier.weight(1f).padding(end = 12.dp), style = TextStyle(textColor, 17.sp, fontFamily = bold))
                                ColorSwatch(
                                    values[cp.r] ?: 0, values[cp.g] ?: 0, values[cp.b] ?: 0, values[cp.a] ?: 100,
                                    Modifier.size(width = 64.dp, height = 36.dp)
                                )
                            }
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
    colorEdit?.let { p ->
        ColorPickerSheet(
            title = p.title,
            initial = intArrayOf(values[p.r] ?: 0, values[p.g] ?: 0, values[p.b] ?: 0, values[p.a] ?: 100),
            dark = dark,
            accent = accent,
            onCancel = { colorEdit = null },
            onApply = { c ->
                listOf(p.r, p.g, p.b, p.a).forEachIndexed { i, k ->
                    specs.firstOrNull { it.key == k }?.let { s ->
                        values[k] = c[i].coerceIn(s.min, s.max)
                        onChange(s, values[k] ?: c[i])
                    }
                }
                colorEdit = null
            }
        )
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

/** Square pad for the zoom curve: drag the two dots to shape cubic-bezier(x1, y1, x2, y2). */
@Composable
private fun CurvePad(
    specs: List<SettingSpec>,
    values: androidx.compose.runtime.snapshots.SnapshotStateMap<String, Int>,
    onChange: (SettingSpec, Int) -> Unit,
    padColor: Color,
    lineColor: Color,
    accent: Color,
    textColor: Color,
    font: FontFamily
) {
    fun v(i: Int) = (values[specs[i].key] ?: specs[i].default) / 100f
    fun set(i: Int, f: Float) {
        val n = (f * 100f).roundToInt().coerceIn(0, 100)
        if (values[specs[i].key] != n) {
            values[specs[i].key] = n
            onChange(specs[i], n)
        }
    }
    val padPx = remember { floatArrayOf(1f) }
    val active = remember { intArrayOf(-1) }
    Column(Modifier.padding(top = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        BasicText(
            "cubic-bezier(${v(0)}, ${v(1)}, ${v(2)}, ${v(3)})",
            style = TextStyle(accent, 16.sp, fontFamily = font)
        )
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(24.dp))
                .background(padColor)
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { p ->
                            val w = size.width.toFloat()
                            val h = size.height.toFloat()
                            val inset = w * 0.1f
                            fun px(x: Float) = inset + x * (w - 2 * inset)
                            fun py(y: Float) = h - inset - y * (h - 2 * inset)
                            val d1 = (p - Offset(px(v(0)), py(v(1)))).getDistance()
                            val d2 = (p - Offset(px(v(2)), py(v(3)))).getDistance()
                            active[0] = if (d1 <= d2) 0 else 1
                        },
                        onDragEnd = { active[0] = -1 },
                        onDragCancel = { active[0] = -1 }
                    ) { change, _ ->
                        change.consume()
                        val w = size.width.toFloat()
                        val h = size.height.toFloat()
                        val inset = w * 0.1f
                        val x = ((change.position.x - inset) / (w - 2 * inset)).coerceIn(0f, 1f)
                        val y = ((h - inset - change.position.y) / (h - 2 * inset)).coerceIn(0f, 1f)
                        val i = active[0]
                        if (i >= 0) {
                            set(i * 2, x)
                            set(i * 2 + 1, y)
                        }
                    }
                }
                .drawBehind {
                    val w = size.width
                    val h = size.height
                    val inset = w * 0.1f
                    fun px(x: Float) = inset + x * (w - 2 * inset)
                    fun py(y: Float) = h - inset - y * (h - 2 * inset)
                    // grid
                    for (i in 0..4) {
                        val t = i / 4f
                        drawLine(lineColor.copy(alpha = 0.12f), Offset(px(t), py(0f)), Offset(px(t), py(1f)), 1.dp.toPx())
                        drawLine(lineColor.copy(alpha = 0.12f), Offset(px(0f), py(t)), Offset(px(1f), py(t)), 1.dp.toPx())
                    }
                    val p0 = Offset(px(0f), py(0f))
                    val p3 = Offset(px(1f), py(1f))
                    val c1 = Offset(px(v(0)), py(v(1)))
                    val c2 = Offset(px(v(2)), py(v(3)))
                    // handles' stems
                    drawLine(lineColor.copy(alpha = 0.4f), p0, c1, 2.dp.toPx())
                    drawLine(lineColor.copy(alpha = 0.4f), p3, c2, 2.dp.toPx())
                    val path = androidx.compose.ui.graphics.Path().apply {
                        moveTo(p0.x, p0.y)
                        cubicTo(c1.x, c1.y, c2.x, c2.y, p3.x, p3.y)
                    }
                    drawPath(path, accent, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4.dp.toPx()))
                    drawCircle(lineColor, 5.dp.toPx(), p0)
                    drawCircle(lineColor, 5.dp.toPx(), p3)
                    drawCircle(Color.White, 15.dp.toPx(), c1)
                    drawCircle(accent, 11.dp.toPx(), c1)
                    drawCircle(Color.White, 15.dp.toPx(), c2)
                    drawCircle(accent, 11.dp.toPx(), c2)
                }
        )
        BasicText(
            AppStrings.pick(
                "Kéo hai chấm tròn để chỉnh đường cong của animation đổi lưới. Trục ngang là thời gian, trục dọc là tiến độ. Mặc định 0, 1, 0, 1.",
                "Drag the two dots to shape the grid-change animation. Horizontal is time, vertical is progress. Default 0, 1, 0, 1."
            ),
            modifier = Modifier.alpha(0.7f),
            style = TextStyle(textColor, 13.sp, fontFamily = font)
        )
    }
}
