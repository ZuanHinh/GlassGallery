package com.kyant.backdrop.catalog

import androidx.compose.runtime.mutableStateMapOf

class CollSpec(val key: String, val vi: String, val en: String, val def: Int, val min: Int, val max: Int, val unit: String)

/** The adjustable looks of the Collections tab: its three-dot menu, the Utilities list and the page movement. */
object CollLook {
    /** Added on top of the photo viewer menu's values, so 0 looks the same as there. */
    val menu = listOf(
        CollSpec("coll_menu_w", "Chiều rộng bảng (±)", "Panel width (±)", 0, -100, 140, "dp"),
        CollSpec("coll_menu_corner", "Bo góc bảng (±)", "Panel corner (±)", 0, -50, 60, "dp"),
        CollSpec("coll_menu_x", "Dịch bảng ngang (±)", "Move panel sideways (±)", 0, -200, 200, "dp"),
        CollSpec("coll_menu_y", "Dịch bảng dọc (±)", "Move panel up / down (±)", 0, -100, 200, "dp"),
        CollSpec("coll_menu_pad", "Lề trên dưới (±)", "Top / bottom padding (±)", 0, -8, 30, "dp"),
        CollSpec("coll_menu_top", "Chiều cao hàng icon (±)", "Icon row height (±)", 0, -30, 40, "dp"),
        CollSpec("coll_menu_row", "Chiều cao mỗi dòng (±)", "Row height (±)", 0, -16, 30, "dp"),
        CollSpec("coll_menu_div", "Giãn quanh đường kẻ (±)", "Space around dividers (±)", 0, -10, 30, "dp"),
        CollSpec("coll_menu_text", "Cỡ chữ (±)", "Text size (±)", 0, -6, 10, "sp"),
        CollSpec("coll_menu_weight", "Độ dày chữ (±)", "Text weight (±)", 0, -300, 500, ""),
        CollSpec("coll_menu_indent", "Lề chữ (±)", "Text indent (±)", 0, -20, 40, "dp"),
        CollSpec("coll_menu_divpad", "Lề đường kẻ (±)", "Divider inset (±)", 0, -20, 40, "dp"),
        CollSpec("coll_menu_icon", "Cỡ icon (±)", "Icon size (±)", 0, -12, 20, "dp"),
        CollSpec("coll_menu_square", "Ô chọn icon (±)", "Icon highlight size (±)", 0, -20, 30, "dp")
    )
    val utilities = listOf(
        CollSpec("util_side", "Lề hai bên bảng", "Card side margin", 16, 0, 48, "dp"),
        CollSpec("util_top", "Cách thanh tiêu đề", "Gap under the title bar", 12, 0, 60, "dp"),
        CollSpec("util_corner", "Bo góc bảng", "Card corner", 26, 0, 48, "dp"),
        CollSpec("util_row", "Chiều cao mỗi hàng", "Row height", 54, 36, 90, "dp"),
        CollSpec("util_start", "Lề trái icon", "Left inset", 12, 0, 40, "dp"),
        CollSpec("util_end", "Lề phải", "Right inset", 16, 0, 40, "dp"),
        CollSpec("util_icon", "Cỡ icon", "Icon size", 23, 12, 40, "dp"),
        CollSpec("util_gap", "Khoảng cách icon và chữ", "Icon to text gap", 14, 0, 40, "dp"),
        CollSpec("util_text", "Cỡ chữ", "Text size", 17, 11, 28, "sp"),
        CollSpec("util_weight", "Độ dày chữ", "Text weight", 400, 100, 900, ""),
        CollSpec("util_lock", "Cỡ ổ khoá", "Lock size", 18, 8, 32, "dp")
    )
    val page = listOf(
        CollSpec("page_ms", "Thời lượng mở / đóng trang", "Page open / close duration", 420, 100, 900, "ms"),
        CollSpec("page_dim", "Độ tối trang phía sau", "Dim of the page behind", 30, 0, 80, "%"),
        CollSpec("page_parallax", "Trang sau trượt theo", "Parallax of the page behind", 30, 0, 100, "%"),
        CollSpec("page_corner", "Bo góc trang khi trượt", "Page corner while moving", 32, 0, 60, "dp")
    )
    val specs: List<CollSpec> = menu + utilities + page

    val values = mutableStateMapOf<String, Float>()

    operator fun get(key: String): Float = values[key] ?: specs.first { it.key == key }.def.toFloat()
}
