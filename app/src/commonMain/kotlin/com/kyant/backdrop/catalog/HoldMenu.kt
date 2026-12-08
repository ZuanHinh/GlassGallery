package com.kyant.backdrop.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.paint
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontSynthesis
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.isRuntimeShaderSupported

/** Sizes of the menu under a held photo (dp). */
const val HOLD_MENU_WIDTH_DP = 250
private const val ROW_DP = 46
private const val DIVIDER_DP = 12
const val HOLD_MENU_HEIGHT_DP = 6 * ROW_DP + DIVIDER_DP + ROW_DP + 12

/** Index of each entry, as given to onAction. */
const val HOLD_COPY = 0
const val HOLD_SHARE = 1
const val HOLD_FAVORITE = 2
const val HOLD_DUPLICATE = 3
const val HOLD_HIDE = 4
const val HOLD_ADD = 5
const val HOLD_DELETE = 6

/** The Liquid Glass menu that grows out of a held photo: copy, share, favourite, ... delete. */
@Composable
fun HoldMenu(backdrop: Backdrop, modifier: Modifier, onAction: (Int) -> Unit) {
    val dark = isSystemInDarkTheme()
    val fg = if (dark) Color.White else Color.Black
    val veil = !isRuntimeShaderSupported()
    val surface = (if (dark) Color(0xFF1C1C1E) else Color.White).copy(alpha = if (veil) 0.8f else 0.5f)
    val red = Color(0xFFFF3B30)

    @Composable
    fun Item(index: Int, icon: ImageVector, label: String, color: Color) {
        Row(
            Modifier
                .fillMaxWidth()
                .height(ROW_DP.dp)
                .clickable(interactionSource = null, indication = null) { onAction(index) }
                .padding(horizontal = 22.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BasicText(
                label,
                style = TextStyle(color, 17.sp, fontFamily = AppFonts.family(400), fontSynthesis = FontSynthesis.None)
            )
            Box(
                Modifier.size(22.dp).paint(
                    rememberVectorPainter(icon), colorFilter = ColorFilter.tint(color), contentScale = ContentScale.Fit
                )
            )
        }
    }

    Column(
        modifier
            .drawBackdrop(
                backdrop = backdrop,
                shape = { RoundedCornerShape(30.dp) },
                effects = {
                    vibrancy()
                    blur(8.dp.toPx())
                    lens(10.dp.toPx(), 20.dp.toPx())
                },
                highlight = { glassHighlight(45f, 1f) },
                onDrawSurface = { drawRect(surface) }
            )
            .pointerInput(Unit) { detectTapGestures { } }
            .padding(vertical = 6.dp)
    ) {
        Item(HOLD_COPY, MenuCopyIcon, AppStrings.pick("Sao chép", "Copy"), fg)
        Item(HOLD_SHARE, ViewerShareIcon, AppStrings.pick("Chia sẻ", "Share"), fg)
        Item(HOLD_FAVORITE, ViewerHeartIcon, AppStrings.pick("Yêu thích", "Favorite"), fg)
        Item(HOLD_DUPLICATE, MenuDuplicateIcon, AppStrings.pick("Nhân bản", "Duplicate"), fg)
        Item(HOLD_HIDE, MenuHideIcon, AppStrings.pick("Ẩn", "Hide"), fg)
        Item(HOLD_ADD, MenuAddIcon, AppStrings.pick("Thêm vào", "Add to"), fg)
        Box(
            Modifier.fillMaxWidth().height(DIVIDER_DP.dp).padding(horizontal = 22.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(Modifier.fillMaxWidth().height(1.dp).background(fg.copy(alpha = 0.18f)))
        }
        Item(HOLD_DELETE, ViewerDeleteIcon, AppStrings.pick("Xóa", "Delete"), red)
    }
}
