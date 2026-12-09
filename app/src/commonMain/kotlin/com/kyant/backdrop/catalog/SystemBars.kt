package com.kyant.backdrop.catalog

object SystemBars {
    /** The host app listens here and applies it to the real status bar. */
    var onChange: ((lightIcons: Boolean) -> Unit)? = null

    private var base = true
    private var over: Boolean? = null
    private var last: Boolean? = null

    /** True = white icons (for dark content behind them), false = dark icons. */
    var lightIcons: Boolean
        get() = over ?: base
        set(value) {
            base = value
            push()
        }

    /** A screen that needs its own icon colour (the photo viewer) sets this; null = follow the title. */
    var override: Boolean?
        get() = over
        set(value) {
            over = value
            push()
        }

    private fun push() {
        val e = over ?: base
        if (last != e) {
            last = e
            onChange?.invoke(e)
        }
    }
}
