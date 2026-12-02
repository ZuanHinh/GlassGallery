package com.kyant.backdrop.catalog

import android.app.Activity
import android.graphics.Typeface
import android.os.Build
import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.TextView
import androidx.core.content.res.ResourcesCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

/**
 * Opened from the system "App info" page ("Additional settings in the app").
 * Tuning screen for the dock and the header.
 */
class SettingsActivity : Activity() {

    private lateinit var summary: TextView

    // Pretendard everywhere in this screen too
    private val regularFace: Typeface by lazy {
        ResourcesCompat.getFont(this, R.font.pretendard) ?: Typeface.DEFAULT
    }
    private val boldFace: Typeface by lazy {
        if (Build.VERSION.SDK_INT >= 28) Typeface.create(regularFace, 700, false)
        else Typeface.create(regularFace, Typeface.BOLD)
    }

    private fun dp(v: Int) = TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_DIP, v.toFloat(), resources.displayMetrics
    ).toInt()

    private fun matchWrap() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
    )

    private fun refreshSummary() {
        val p = getSharedPreferences(PREFS, MODE_PRIVATE)
        summary.text = "Số liệu hiện tại: " +
            "dock ${p.getInt(KEY_DOCK_TRANSPARENCY, DockSettings.DEFAULT_DOCK_TRANSPARENCY_PERCENT)}%, " +
            "bóng nổi ${p.getInt(KEY_THUMB_TRANSPARENCY, DockSettings.DEFAULT_THUMB_TRANSPARENCY_PERCENT)}%, " +
            "icon ${p.getInt(KEY_ICON_SIZE, DockSettings.DEFAULT_ICON_SIZE_DP)}dp, " +
            "dịch icon ${p.getInt(KEY_ICON_OFFSET, DockSettings.DEFAULT_ICON_OFFSET_DP)}dp, " +
            "chữ ${p.getInt(KEY_LABEL_SIZE, DockSettings.DEFAULT_LABEL_SIZE_SP)}sp, " +
            "mờ tiêu đề ${p.getInt(KEY_HEADER_BLUR, DockSettings.DEFAULT_HEADER_BLUR_DP)}dp, " +
            "đậm tiêu đề ${p.getInt(KEY_TITLE_WEIGHT, DockSettings.DEFAULT_TITLE_WEIGHT)}, " +
            "đậm chữ dock ${p.getInt(KEY_LABEL_WEIGHT, DockSettings.DEFAULT_LABEL_WEIGHT)}"
    }

    private fun LinearLayout.addSlider(
        label: String,
        hintText: String,
        key: String,
        default: Int,
        min: Int,
        max: Int,
        unit: String
    ) {
        val prefs = getSharedPreferences(PREFS, MODE_PRIVATE)
        var current = prefs.getInt(key, default).coerceIn(min, max)

        val title = TextView(context).apply {
            text = label
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f)
            typeface = boldFace
        }
        val value = TextView(context).apply {
            text = "$current$unit"
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
            typeface = regularFace
            gravity = Gravity.END
        }
        val seek = SeekBar(context).apply {
            this.max = max - min
            progress = current - min
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar, p: Int, fromUser: Boolean) {
                    current = min + p
                    value.text = "$current$unit"
                }

                override fun onStartTrackingTouch(sb: SeekBar) {}

                override fun onStopTrackingTouch(sb: SeekBar) {
                    prefs.edit().putInt(key, current).apply()
                    refreshSummary()
                }
            })
        }
        val hint = TextView(context).apply {
            text = "$hintText Mặc định: $default$unit."
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
            typeface = regularFace
            alpha = 0.7f
        }

        addView(title, matchWrap().apply { topMargin = dp(28) })
        addView(value, matchWrap())
        addView(seek, matchWrap())
        addView(hint, matchWrap().apply { topMargin = dp(4) })
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        summary = TextView(this).apply {
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            typeface = regularFace
            setTextIsSelectable(true)
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(24), dp(24), dp(24))

            addView(TextView(context).apply {
                text = "Cài đặt giao diện"
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 24f)
                typeface = boldFace
            })
            addView(summary, matchWrap().apply { topMargin = dp(12) })

            addSlider(
                "Độ trong suốt của thanh dock",
                "0% = đặc nhất, 100% = trong suốt hoàn toàn.",
                KEY_DOCK_TRANSPARENCY, DockSettings.DEFAULT_DOCK_TRANSPARENCY_PERCENT, 0, 100, "%"
            )
            addSlider(
                "Độ trong suốt của bóng nổi",
                "Phần bong bóng hiện ra khi ấn giữ vào thanh dock.",
                KEY_THUMB_TRANSPARENCY, DockSettings.DEFAULT_THUMB_TRANSPARENCY_PERCENT, 0, 100, "%"
            )
            addSlider(
                "Cỡ icon của thanh dock",
                "Kích thước icon.",
                KEY_ICON_SIZE, DockSettings.DEFAULT_ICON_SIZE_DP, 16, 48, "dp"
            )
            addSlider(
                "Dịch icon lên / xuống",
                "Âm = lên (xa chữ hơn), dương = xuống (gần chữ hơn). Không làm đổi cỡ thanh dock.",
                KEY_ICON_OFFSET, DockSettings.DEFAULT_ICON_OFFSET_DP, -20, 20, "dp"
            )
            addSlider(
                "Cỡ chữ của thanh dock",
                "Kích thước chữ dưới icon.",
                KEY_LABEL_SIZE, DockSettings.DEFAULT_LABEL_SIZE_SP, 6, 20, "sp"
            )
            addSlider(
                "Độ mờ của phần tiêu đề (trên cùng)",
                "Bán kính mờ mạnh nhất, ở chỗ thanh trạng thái và chữ \"Thư viện\". 0 = tắt mờ.",
                KEY_HEADER_BLUR, DockSettings.DEFAULT_HEADER_BLUR_DP, 0, 60, "dp"
            )
            addSlider(
                "Độ đậm chữ tiêu đề (trên cùng)",
                "100 = rất mỏng, 400 = regular, 500 = medium, 600 = semibold, 700 = bold, 900 = rất đậm.",
                KEY_TITLE_WEIGHT, DockSettings.DEFAULT_TITLE_WEIGHT, 100, 900, ""
            )
            addSlider(
                "Độ đậm chữ thanh dock",
                "Cùng thang 100–900 như trên.",
                KEY_LABEL_WEIGHT, DockSettings.DEFAULT_LABEL_WEIGHT, 100, 900, ""
            )

            // Font license (SIL Open Font License), bundled with the app
            addView(TextView(context).apply {
                text = "Giấy phép phông chữ Pretendard"
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f)
                typeface = boldFace
            }, matchWrap().apply { topMargin = dp(36) })
            addView(TextView(context).apply {
                text = try {
                    assets.open("licenses/Pretendard-OFL.txt").bufferedReader().use { it.readText() }
                } catch (_: Exception) {
                    "Pretendard, SIL Open Font License 1.1"
                }
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
                typeface = regularFace
                alpha = 0.7f
                setTextIsSelectable(true)
            }, matchWrap().apply { topMargin = dp(8) })
        }
        refreshSummary()

        val scroll = ScrollView(this).apply { addView(root) }
        // Keep content clear of the status bar / navigation bar (edge-to-edge)
        ViewCompat.setOnApplyWindowInsetsListener(scroll) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            root.setPadding(dp(24), dp(24) + bars.top, dp(24), dp(24) + bars.bottom)
            insets
        }
        setContentView(scroll)
    }

    companion object {
        const val PREFS = "dock_settings"
        // Same keys as earlier versions, so saved values carry over
        const val KEY_DOCK_TRANSPARENCY = "transparency_percent"
        const val KEY_THUMB_TRANSPARENCY = "thumb_transparency_percent"
        const val KEY_ICON_SIZE = "icon_size_dp"
        const val KEY_LABEL_SIZE = "label_size_sp"
        const val KEY_ICON_OFFSET = "icon_offset_dp"
        const val KEY_HEADER_BLUR = "header_blur_dp"
        const val KEY_TITLE_WEIGHT = "title_weight"
        const val KEY_LABEL_WEIGHT = "label_weight"
    }
}
