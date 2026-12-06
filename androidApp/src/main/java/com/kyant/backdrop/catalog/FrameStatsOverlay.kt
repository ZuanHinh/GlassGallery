package com.kyant.backdrop.catalog

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.os.Build
import android.os.Handler
import android.os.HandlerThread
import android.util.TypedValue
import android.view.FrameMetrics
import android.view.Gravity
import android.view.ViewGroup
import android.view.Window
import android.widget.FrameLayout
import android.widget.TextView

/**
 * Temporary tool: shows, in the corner, how long each stage of the last ~60 frames took
 * (average / worst, in ms), so it is clear whether the app (layout, draw) or the GPU (sync,
 * command, swap, gpu) is the slow part.
 */
class FrameStatsOverlay(private val activity: Activity) {
    private val names = arrayOf("input", "anim", "layout", "draw", "sync", "cmd", "swap", "gpu", "total")
    private val n = 60
    private val data = Array(names.size) { LongArray(n) }
    private var count = 0
    private var thread: HandlerThread? = null
    private var listener: Window.OnFrameMetricsAvailableListener? = null
    private var view: TextView? = null
    private var timer: Runnable? = null

    fun start() {
        if (Build.VERSION.SDK_INT < 24 || view != null) return
        val tv = TextView(activity).apply {
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 9f)
            typeface = Typeface.MONOSPACE
            setTextColor(Color.WHITE)
            setBackgroundColor(0xB3000000.toInt())
            setPadding(8, 4, 8, 4)
            isClickable = false
            isFocusable = false
        }
        (activity.window.decorView as ViewGroup).addView(
            tv,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP or Gravity.START
            ).apply { topMargin = 120 }
        )
        view = tv
        val t = HandlerThread("frame-stats").also { it.start() }
        thread = t
        val l = Window.OnFrameMetricsAvailableListener { _, m, _ ->
            val i = count % n
            data[0][i] = m.getMetric(FrameMetrics.INPUT_HANDLING_DURATION)
            data[1][i] = m.getMetric(FrameMetrics.ANIMATION_DURATION)
            data[2][i] = m.getMetric(FrameMetrics.LAYOUT_MEASURE_DURATION)
            data[3][i] = m.getMetric(FrameMetrics.DRAW_DURATION)
            data[4][i] = m.getMetric(FrameMetrics.SYNC_DURATION)
            data[5][i] = m.getMetric(FrameMetrics.COMMAND_ISSUE_DURATION)
            data[6][i] = m.getMetric(FrameMetrics.SWAP_BUFFERS_DURATION)
            data[7][i] = if (Build.VERSION.SDK_INT >= 31) m.getMetric(FrameMetrics.GPU_DURATION) else 0L
            data[8][i] = m.getMetric(FrameMetrics.TOTAL_DURATION)
            count++
        }
        listener = l
        activity.window.addOnFrameMetricsAvailableListener(l, Handler(t.looper))
        val r = object : Runnable {
            override fun run() {
                val frames = minOf(count, n)
                if (frames > 0) {
                    val sb = StringBuilder()
                    var slow = 0
                    for (k in 0 until frames) if (data[8][k] > 16_700_000L) slow++
                    sb.append("frames ").append(frames).append("  >16.7ms: ").append(slow).append('\n')
                    for (m in names.indices) {
                        var sum = 0L
                        var max = 0L
                        for (k in 0 until frames) {
                            sum += data[m][k]
                            if (data[m][k] > max) max = data[m][k]
                        }
                        sb.append(names[m].padEnd(7))
                            .append(String.format("avg %5.1f  max %5.1f", sum / frames / 1e6, max / 1e6))
                            .append('\n')
                    }
                    view?.text = sb.toString().trimEnd()
                }
                view?.postDelayed(this, 500)
            }
        }
        timer = r
        tv.postDelayed(r, 500)
    }

    fun stop() {
        timer?.let { view?.removeCallbacks(it) }
        listener?.let { activity.window.removeOnFrameMetricsAvailableListener(it) }
        thread?.quitSafely()
        (view?.parent as? ViewGroup)?.removeView(view)
        view = null
        thread = null
        listener = null
        timer = null
        count = 0
    }
}
