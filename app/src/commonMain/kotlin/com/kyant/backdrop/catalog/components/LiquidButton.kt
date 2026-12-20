package com.kyant.backdrop.catalog.components

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.isUnspecified
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastCoerceAtMost
import androidx.compose.ui.util.lerp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.catalog.utils.InteractiveHighlight
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.isRenderEffectSupported
import com.kyant.backdrop.isRuntimeShaderSupported
import androidx.compose.foundation.isSystemInDarkTheme
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.catalog.glassHighlight
import com.kyant.backdrop.catalog.glassDarkRim
import com.kyant.backdrop.catalog.glassDarkRimTop
import com.kyant.backdrop.catalog.glassButtonColor
import com.kyant.backdrop.catalog.glassCloseColor
import com.kyant.backdrop.catalog.glassButtonColorMix
import com.kyant.backdrop.catalog.glassCloseColorMix
import com.kyant.backdrop.catalog.glassLightTint
import com.kyant.backdrop.catalog.DockSettings
import com.kyant.shapes.Capsule
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.tanh

@Composable
fun LiquidButton(
    onClick: () -> Unit,
    backdrop: Backdrop,
    modifier: Modifier = Modifier,
    isInteractive: Boolean = true,
    tint: Color = Color.Unspecified,
    surfaceColor: Color = Color.Unspecified,
    /** False keeps the button's own flat tint even when a custom glass colour is set. */
    customTint: Boolean = true,
    /** True: only [surfaceColor] colours the button; no app-wide glass colour replaces it. */
    ownSurface: Boolean = false,
    blurDp: Float = 2f,
    horizontalPadding: Dp = 16f.dp,
    highlightBrightness: Float = 1f,
    highlightDark: Float = DockSettings.buttonDarkRim / 100f,
    refraction: Float = 1f,
    /** 0 = normal style, 1 = dark style (light mode while photos pass behind the dock). */
    darkProgress: () -> Float = { 0f },
    /** Spring damping on release: 0.5 = original bounce, 1 = none. */
    dampingRatio: Float = 0.5f,
    /** The most (dp) the button may slide away from its place while dragged. */
    dragLimit: Dp = 46.dp,
    content: @Composable RowScope.() -> Unit
) {
    val animationScope = rememberCoroutineScope()
    // Without the refraction shader (older Android) the glass would be see-through and hard to
    // read, so a white / black veil is added (denser when there is no blur either)
    val systemDark = isSystemInDarkTheme()
    val needsVeil = !isRuntimeShaderSupported()
    val veilAlpha = 0.6f

    val interactiveHighlight = remember(animationScope, dampingRatio) {
        InteractiveHighlight(
            animationScope = animationScope,
            dampingRatio = dampingRatio
        )
    }

    Row(
        modifier
            .drawBackdrop(
                backdrop = backdrop,
                shape = { Capsule() },
                effects = {
                    vibrancy()
                    if (blurDp > 0f) blur(blurDp.dp.toPx())
                    lens(12f.dp.toPx() * refraction, 24f.dp.toPx() * refraction)
                },
                highlight = { glassHighlight(highlightBrightness) },
                darkHighlight = { glassDarkRim(highlightDark * (if (systemDark) 1f else DockSettings.lightRimScale / 100f)) },
                darkHighlight2 = { glassDarkRimTop(highlightDark * (if (systemDark) 1f else DockSettings.lightRimScale / 100f)) },
                layerBlock = if (isInteractive) {
                    {
                        val width = size.width
                        val height = size.height

                        val progress = interactiveHighlight.pressProgress
                        val scale = lerp(1f, 1f + 4f.dp.toPx() / size.height, progress)

                        val maxOffset = minOf(size.minDimension, dragLimit.toPx()).coerceAtLeast(0.01f)
                        val initialDerivative = 0.05f
                        val offset = interactiveHighlight.offset
                        translationX = maxOffset * tanh(initialDerivative * offset.x / maxOffset)
                        translationY = maxOffset * tanh(initialDerivative * offset.y / maxOffset)

                        val maxDragScale = 4f.dp.toPx() / size.height
                        val offsetAngle = atan2(offset.y, offset.x)
                        scaleX =
                            scale +
                                    maxDragScale * abs(cos(offsetAngle) * offset.x / size.maxDimension) *
                                    (width / height).fastCoerceAtMost(1f)
                        scaleY =
                            scale +
                                    maxDragScale * abs(sin(offsetAngle) * offset.y / size.maxDimension) *
                                    (height / width).fastCoerceAtMost(1f)
                    }
                } else {
                    null
                },
                onDrawSurface = {
                    // 0 = light style, 1 = dark style (the dock's rule: photos behind a light-theme button)
                    val dk = if (systemDark) 1f else darkProgress().coerceIn(0f, 1f)
                    val custom = if (tint.isUnspecified && !ownSurface) (if (customTint) glassButtonColorMix(dk) else glassCloseColorMix(dk)) else null
                    if (custom != null) {
                        drawRect(custom)
                    } else {
                        if (!systemDark) {
                            val lt = glassLightTint()
                            drawRect(lt.copy(alpha = lt.alpha * (1f - dk)))
                        }
                        if (tint.isSpecified) {
                            drawRect(tint, blendMode = BlendMode.Hue)
                            drawRect(tint.copy(alpha = 0.75f))
                        }
                        if (surfaceColor.isSpecified) {
                            drawRect(surfaceColor)
                        }
                    }
                    if (needsVeil) {
                        val dark = if (systemDark) 1f else darkProgress()
                        drawRect(
                            androidx.compose.ui.graphics.lerp(Color.White, Color(0xFF1C1C1E), dark)
                                .copy(alpha = veilAlpha)
                        )
                    }
                }
            )
            .clickable(
                interactionSource = null,
                indication = if (isInteractive) null else LocalIndication.current,
                role = Role.Button,
                onClick = onClick
            )
            .then(
                if (isInteractive) {
                    Modifier
                        .then(interactiveHighlight.modifier)
                        .then(interactiveHighlight.gestureModifier)
                } else {
                    Modifier
                }
            )
            .height(48f.dp)
            .padding(horizontal = horizontalPadding),
        horizontalArrangement = Arrangement.spacedBy(8f.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
        content = content
    )
}
