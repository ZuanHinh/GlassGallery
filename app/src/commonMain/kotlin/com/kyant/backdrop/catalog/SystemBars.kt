package com.kyant.backdrop.catalog

/** Lets the UI tell the host which status-bar icon colour to use. */
object SystemBars {
    /** The host app listens here and applies it to the real status bar. */
    var onChange: ((lightIcons: Boolean) -> Unit)? = null

    /** True = white icons (for dark content behind them), false = dark icons. */
    var lightIcons: Boolean = true
        set(value) {
            if (field != value) {
                field = value
                onChange?.invoke(value)
            }
        }
}
