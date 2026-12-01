package com.kyant.backdrop.catalog

import android.app.Activity
import android.graphics.Typeface
import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

/**
 * Opened from the system "App info" page ("Additional settings in the app").
 * Lets the user choose how transparent the dock and the floating thumb are.
 */
class SettingsActivity : Activity() {

    private fun dp(v: Int) = TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_DIP, v.toFloat(), resources.displayMetrics
    ).toInt()

    private fun matchWrap() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
    )

    private fun LinearLayout.addSlider(
        label: String,
        hintText: String,
        key: String,
        default: Int
    ) {
        val prefs = getSharedPreferences(PREFS, MODE_PRIVATE)
        var percent = prefs.getInt(key, default)

        val title = TextView(context).apply {
            text = label
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f)
            typeface = Typeface.DEFAULT_BOLD
        }
        val value = TextView(context).apply {
            text = "$percent%"
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
            gravity = Gravity.END
        }
        val seek = SeekBar(context).apply {
            max = 100
            progress = percent
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar, p: Int, fromUser: Boolean) {
                    percent = p
                    value.text = "$p%"
                }

                override fun onStartTrackingTouch(sb: SeekBar) {}

                override fun onStopTrackingTouch(sb: SeekBar) {
                    prefs.edit().putInt(key, percent).apply()
                }
            })
        }
        val hint = TextView(context).apply {
            text = "$hintText Mặc định: $default%."
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
            alpha = 0.7f
        }

        addView(title, matchWrap().apply { topMargin = dp(28) })
        addView(value, matchWrap())
        addView(seek, matchWrap())
        addView(hint, matchWrap().apply { topMargin = dp(4) })
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(24), dp(24), dp(24))

            addView(TextView(context).apply {
                text = "Cài đặt thanh dock"
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 24f)
                typeface = Typeface.DEFAULT_BOLD
            })
            addSlider(
                "Độ trong suốt của thanh dock",
                "0% = đặc nhất, 100% = trong suốt hoàn toàn.",
                KEY_DOCK_TRANSPARENCY,
                DockSettings.DEFAULT_DOCK_TRANSPARENCY_PERCENT
            )
            addSlider(
                "Độ trong suốt của bóng nổi",
                "Phần bong bóng hiện ra khi ấn giữ vào thanh dock.",
                KEY_THUMB_TRANSPARENCY,
                DockSettings.DEFAULT_THUMB_TRANSPARENCY_PERCENT
            )
        }
        // Keep content clear of the status bar / navigation bar (edge-to-edge)
        ViewCompat.setOnApplyWindowInsetsListener(root) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(dp(24), dp(24) + bars.top, dp(24), dp(24) + bars.bottom)
            insets
        }
        setContentView(root)
    }

    companion object {
        const val PREFS = "dock_settings"
        // Same key as the earlier single-slider version, so a saved value carries over
        const val KEY_DOCK_TRANSPARENCY = "transparency_percent"
        const val KEY_THUMB_TRANSPARENCY = "thumb_transparency_percent"
    }
}
