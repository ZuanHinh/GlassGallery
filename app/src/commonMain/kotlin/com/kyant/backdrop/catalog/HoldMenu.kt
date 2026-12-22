package com.kyant.backdrop.catalog

import androidx.compose.foundation.background
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.getValue
import androidx.compose.foundation.layout.offset
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.animateFloatAsState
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
const val HOLD_ROW_DP = 46
const val HOLD_DIVIDER_DP = 12
const val HOLD_MENU_HEIGHT_DP = 6 * HOLD_ROW_DP + HOLD_DIVIDER_DP + HOLD_ROW_DP + 12

/** Index of each entry, as given to onAction. */
const val HOLD_COPY = 0
const val HOLD_SHARE = 1
const val HOLD_FAVORITE = 2
const val HOLD_DUPLICATE = 3
const val HOLD_HIDE = 4
const val HOLD_ADD = 5
const val HOLD_DELETE = 6
/** Only in the viewer's "more" menu, for Live / Motion Photos. */
const val HOLD_SAVE_VIDEO = 7

/** Top (dp, inside the menu) of an entry's row. */
fun holdMenuRowTopDp(i: Int): Float = 6f + i * HOLD_ROW_DP + (if (i >= HOLD_DELETE) HOLD_DIVIDER_DP else 0)

/** Which entry is at this height (dp) inside the menu, or -1. */
fun holdMenuIndexAtDp(y: Float): Int {
    for (i in 0..HOLD_DELETE) {
        val top = holdMenuRowTopDp(i)
        if (y >= top && y < top + HOLD_ROW_DP) return i
    }
    return -1
}

/** The Liquid Glass menu that grows out of a held photo: copy, share, favourite, ... delete. */
@Composable
fun HoldMenu(backdrop: Backdrop, modifier: Modifier, hover: () -> Int) {
    val dark = isSystemInDarkTheme()
    val fg = if (dark) Color.White else Color.Black
    val veil = !isRuntimeShaderSupported()
    val gray = (if (dark) DockSettings.holdMenuDarkGray else DockSettings.holdMenuLightGray) / 100f
    val surface = Color(gray, gray, gray, if (veil) 0.8f else 0.5f)
    val red = Color(0xFFFF3B30)

    @Composable
    fun Item( icon: ImageVector, label: String, color: Color) {
        Row(
            Modifier
                .fillMaxWidth()
                .height(HOLD_ROW_DP.dp)
                .padding(horizontal = 22.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(22.dp).paint(
                    rememberVectorPainter(icon), colorFilter = ColorFilter.tint(color), contentScale = ContentScale.Fit
                )
            )
            BasicText(
                label,
                style = TextStyle(color, 17.sp, fontFamily = AppFonts.family(400), fontSynthesis = FontSynthesis.None)
            )
        }
    }

    val hv = hover()
    var lastTop by remember { mutableFloatStateOf(holdMenuRowTopDp(0)) }
    if (hv >= 0) lastTop = holdMenuRowTopDp(hv)
    val pillAlpha by animateFloatAsState(if (hv >= 0) 1f else 0f, tween(AnimCurves.holdPill.durationMs, easing = AnimCurves.holdPill.easing()))
    val pillTop by animateFloatAsState(lastTop, if (pillAlpha < 0.05f) snap() else spring(stiffness = 800f))

    Box(
        modifier.drawBackdrop(
            backdrop = backdrop,
            shape = { RoundedCornerShape(30.dp) },
            effects = {
                vibrancy()
                blur(DockSettings.holdMenuBlurDp.dp.toPx())
                lens(10.dp.toPx() * DockSettings.holdMenuRefractPercent / 100f, 20.dp.toPx() * DockSettings.holdMenuRefractPercent / 100f)
            },
            highlight = { glassHighlight(DockSettings.holdMenuHlPercent / 100f) },
            darkHighlight = { glassDarkRim(DockSettings.buttonDarkRim / 100f) },
            darkHighlight2 = { glassDarkRimTop(DockSettings.buttonDarkRim / 100f) },
            onDrawSurface = {
                val custom = glassButtonColor(dark)
                if (custom != null) {
                    drawRect(custom)
                } else {
                    if (!dark) drawRect(glassLightTint())
                    drawRect(surface)
                }
            }
        )
    ) {
        // A plain soft pad under the finger (not glass), following it from entry to entry
        Box(
            Modifier
                .offset(y = pillTop.dp)
                .padding(horizontal = 8.dp)
                .fillMaxWidth()
                .height(HOLD_ROW_DP.dp)
                .graphicsLayer { alpha = pillAlpha }
                .background(fg.copy(alpha = 0.14f), RoundedCornerShape(22.dp))
        )
        Column(Modifier.padding(vertical = 6.dp)) {
            Item(MenuCopyIcon, AppStrings.pick("Sao chép", "Copy"), fg)
            Item(ViewerShareIcon, AppStrings.pick("Chia sẻ", "Share"), fg)
            Item(ViewerHeartIcon, AppStrings.pick("Yêu thích", "Favorite"), fg)
            Item(MenuDuplicateIcon, AppStrings.pick("Nhân bản", "Duplicate"), fg)
            Item(MenuHideIcon, AppStrings.pick("Ẩn", "Hide"), fg)
            Item(MenuAddIcon, AppStrings.pick("Thêm vào", "Add to"), fg)
            Box(
                Modifier.fillMaxWidth().height(HOLD_DIVIDER_DP.dp).padding(horizontal = 22.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(Modifier.fillMaxWidth().height(1.dp).background(fg.copy(alpha = 0.18f)))
            }
            Item(ViewerDeleteIcon, AppStrings.pick("Xóa", "Delete"), red)
        }
    }
}
