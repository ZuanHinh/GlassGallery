package com.kyant.backdrop.catalog

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.paint
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontSynthesis
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.isRuntimeShaderSupported
import kotlin.math.roundToInt

/** Entries of the viewer's "more" menu, as given to the pick callback. */
const val VMENU_COPY = 0
const val VMENU_DUPLICATE = 1
const val VMENU_HIDE = 2
const val VMENU_ADD = 3
const val VMENU_ADJUST = 4

private const val VM_W = 250f
private const val VM_PAD = 6f
private const val VM_TOP_ROW = 76f
private const val VM_DIV = 10f
private const val VM_ROW = 46f
private const val VM_H = VM_PAD + VM_TOP_ROW + VM_DIV + VM_ROW * 2 + VM_PAD

/** Which entry is at this place (dp, from the top-left of the finished menu), or -1. */
fun viewerMenuIndexAt(x: Float, y: Float): Int {
    if (x < 0f || x > VM_W || y < 0f || y > VM_H) return -1
    val topRowEnd = VM_PAD + VM_TOP_ROW
    if (y >= VM_PAD && y < topRowEnd) return (x / (VM_W / 3f)).toInt().coerceIn(0, 2)
    val rowsTop = topRowEnd + VM_DIV
    if (y >= rowsTop && y < rowsTop + VM_ROW) return VMENU_ADD
    if (y >= rowsTop + VM_ROW && y < rowsTop + VM_ROW * 2) return VMENU_ADJUST
    return -1
}

/** The menu index under a finger, given where the menu's top-right corner is (px). */
fun viewerMenuIndexFor(px: Float, py: Float, right: Float, top: Float, density: Float): Int =
    viewerMenuIndexAt((px - (right - VM_W * density)) / density, (py - top) / density)

/**
 * The menu that grows out of the "more" button: three round actions on top, then two rows.
 * [anchorRight] / [anchorTop] / [anchorSize] are the button's top-right corner and size in px.
 */
@Composable
internal fun ViewerMenu(
    backdrop: Backdrop,
    anchorRight: Float,
    anchorTop: Float,
    anchorSize: Float,
    open: Boolean,
    hover: Int,
    onPick: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val p by animateFloatAsState(if (open) 1f else 0f, spring(dampingRatio = 0.82f, stiffness = 420f))
    if (p <= 0.002f && !open) return
    val density = LocalDensity.current.density
    val dark = isSystemInDarkTheme()
    val fg = if (dark) Color.White else Color.Black
    val veil = !isRuntimeShaderSupported()
    val gray = (if (dark) DockSettings.holdMenuDarkGray else DockSettings.holdMenuLightGray) / 100f
    val surface = Color(gray, gray, gray, if (veil) 0.8f else 0.5f)
    val btnDp = anchorSize / density
    // Two steps: the button swells into a round drop that drifts towards the middle of the menu,
    // then the drop stretches into the menu (closing runs the same way backwards)
    val pc = p.coerceIn(0f, 1.1f)
    val drop = 140f
    val wDp: Float
    val hDp: Float
    val radius: Float
    if (pc < 0.5f) {
        val a = pc / 0.5f
        wDp = btnDp + (drop - btnDp) * a
        hDp = wDp
        radius = wDp / 2f
    } else {
        val b = (pc - 0.5f) / 0.5f
        wDp = drop + (VM_W - drop) * b
        hDp = drop + (VM_H - drop) * b
        radius = minOf(drop / 2f + (30f - drop / 2f) * b.coerceIn(0f, 1f), minOf(wDp, hDp) / 2f)
    }
    val cx0 = anchorRight - anchorSize / 2f
    val cy0 = anchorTop + anchorSize / 2f
    val cx1 = anchorRight - VM_W * density / 2f
    val cy1 = anchorTop + VM_H * density / 2f
    val boxLeft = cx0 + (cx1 - cx0) * pc - wDp * density / 2f
    val boxTop = cy0 + (cy1 - cy0) * pc - hDp * density / 2f

    Box(
        Modifier
            .fillMaxSize()
            .then(
                if (open) Modifier.pointerInput(Unit) {
                    detectTapGestures { off ->
                        val i = viewerMenuIndexFor(off.x, off.y, anchorRight, anchorTop, density)
                        if (i >= 0) onPick(i) else onDismiss()
                    }
                } else Modifier
            )
    ) {
        Box(
            Modifier
                .offset { IntOffset(boxLeft.roundToInt(), boxTop.roundToInt()) }
                .size(wDp.dp, hDp.dp)
                .drawBackdrop(
                    backdrop = backdrop,
                    shape = { RoundedCornerShape(radius.dp) },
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
                .clip(RoundedCornerShape(radius.dp))
        ) {
            Column(
                Modifier
                    .requiredSize(VM_W.dp, VM_H.dp)
                    .align(Alignment.Center)
                    .graphicsLayer { alpha = ((p - 0.55f) / 0.45f).coerceIn(0f, 1f) }
                    .padding(vertical = VM_PAD.dp)
            ) {
                Row(Modifier.fillMaxWidth().height(VM_TOP_ROW.dp).padding(horizontal = 6.dp)) {
                    TopCell(MenuCopyIcon, AppStrings.pick("Sao chép", "Copy"), fg, hover == VMENU_COPY, Modifier.weight(1f))
                    TopCell(MenuDuplicateIcon, AppStrings.pick("Nhân bản", "Duplicate"), fg, hover == VMENU_DUPLICATE, Modifier.weight(1f))
                    TopCell(MenuHideIcon, AppStrings.pick("Ẩn", "Hide"), fg, hover == VMENU_HIDE, Modifier.weight(1f))
                }
                Box(
                    Modifier.fillMaxWidth().height(VM_DIV.dp).padding(horizontal = 22.dp),
                    contentAlignment = Alignment.Center
                ) { Box(Modifier.fillMaxWidth().height(1.dp).background(fg.copy(alpha = 0.18f))) }
                MenuRow(MenuAddIcon, AppStrings.pick("Thêm vào", "Add to"), fg, hover == VMENU_ADD)
                MenuRow(ViewerInfoIcon, AppStrings.pick("Điều chỉnh thông tin", "Adjust information"), fg, hover == VMENU_ADJUST)
            }
        }
    }
}

@Composable
private fun TopCell(icon: ImageVector, label: String, fg: Color, hot: Boolean, modifier: Modifier) {
    Box(
        modifier
            .fillMaxSize()
            .padding(horizontal = 2.dp)
            .background(if (hot) fg.copy(alpha = 0.14f) else Color.Transparent, RoundedCornerShape(22.dp)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                Modifier.size(26.dp).paint(
                    rememberVectorPainter(icon), colorFilter = ColorFilter.tint(fg), contentScale = ContentScale.Fit
                )
            )
            Spacer(Modifier.height(6.dp))
            BasicText(
                label, maxLines = 1,
                style = TextStyle(fg, 12.sp, fontFamily = AppFonts.family(400), fontSynthesis = FontSynthesis.None)
            )
        }
    }
}

@Composable
private fun MenuRow(icon: ImageVector, label: String, fg: Color, hot: Boolean) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(VM_ROW.dp)
            .padding(horizontal = 8.dp)
            .background(if (hot) fg.copy(alpha = 0.14f) else Color.Transparent, RoundedCornerShape(22.dp))
    ) {
        Row(
            Modifier.fillMaxSize().padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(22.dp).paint(
                    rememberVectorPainter(icon), colorFilter = ColorFilter.tint(fg), contentScale = ContentScale.Fit
                )
            )
            BasicText(
                label, maxLines = 1,
                modifier = Modifier.weight(1f),
                style = TextStyle(fg, 16.sp, fontFamily = AppFonts.family(400), fontSynthesis = FontSynthesis.None)
            )
            Box(
                Modifier.size(13.dp).paint(
                    rememberVectorPainter(ViewerChevronIcon), colorFilter = ColorFilter.tint(fg.copy(alpha = 0.55f)), contentScale = ContentScale.Fit
                )
            )
        }
    }
}
