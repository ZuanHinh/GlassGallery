package com.kyant.backdrop.catalog

import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalOverscrollFactory
import androidx.compose.foundation.OverscrollEffect
import androidx.compose.foundation.OverscrollFactory
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.LayoutModifierNode
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Velocity
import kotlin.math.abs

/**
 * iOS-style rubber band: pulling past the end moves the content with growing resistance, and
 * letting go makes it settle back smoothly (no Android stretch or glow).
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun WithAppleOverscroll(content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalOverscrollFactory provides AppleOverscrollFactory,
        content = content
    )
}

@OptIn(ExperimentalFoundationApi::class)
private object AppleOverscrollFactory : OverscrollFactory {
    override fun createOverscrollEffect(): OverscrollEffect = RubberBandOverscrollEffect()

    override fun hashCode(): Int = 1

    override fun equals(other: Any?): Boolean = other === this
}

private class RubberBandOverscrollEffect : OverscrollEffect {
    /** How far the content is pulled past the end, in px. Positive = past the top. */
    private var offset by mutableFloatStateOf(0f)
    private var extent = 1f

    override val isInProgress: Boolean get() = offset != 0f

    private fun visual(): Float = offset

    override fun applyToScroll(
        delta: Offset,
        source: NestedScrollSource,
        performScroll: (Offset) -> Offset
    ): Offset {
        val d = delta.y
        if (d == 0f || source != NestedScrollSource.UserInput) return performScroll(delta)

        var remaining = d
        // Moving back toward the edge: the content follows the finger one to one, so a swipe
        // in the other direction is picked up immediately.
        if (offset != 0f && (offset > 0f) != (remaining > 0f)) {
            val back = if (abs(remaining) < abs(offset)) remaining else -offset
            offset += back
            remaining -= back
        }
        val consumed = if (remaining != 0f) performScroll(Offset(delta.x, remaining)).y else 0f
        val over = remaining - consumed
        if (over != 0f) {
            // Pulling further: the content moves less and less (iOS-style resistance)
            val limit = extent * 0.45f
            val resistance = 0.55f * (1f - abs(offset) / limit).coerceIn(0f, 1f)
            offset += over * resistance
        }
        return delta
    }

    override suspend fun applyToFling(
        velocity: Velocity,
        performFling: suspend (Velocity) -> Velocity
    ) {
        if (offset != 0f) {
            // Released while stretched: settle back smoothly
            performFling(Velocity.Zero)
            settle(0f, dampingRatio = 1f, stiffness = 260f)
        } else {
            val left = performFling(velocity).y
            // The fling ran into the end: a small bounce, like iOS
            if (left != 0f) settle(left * 0.1f, dampingRatio = 0.8f, stiffness = 220f)
        }
    }

    private suspend fun settle(initialVelocity: Float, dampingRatio: Float, stiffness: Float) {
        animate(
            initialValue = offset,
            targetValue = 0f,
            initialVelocity = initialVelocity,
            animationSpec = spring(dampingRatio = dampingRatio, stiffness = stiffness)
        ) { value, _ -> offset = value }
        offset = 0f
    }

    override val node: DelegatableNode = object : Modifier.Node(), LayoutModifierNode {
        override fun MeasureScope.measure(
            measurable: Measurable,
            constraints: Constraints
        ): MeasureResult {
            val placeable = measurable.measure(constraints)
            extent = placeable.height.coerceAtLeast(1).toFloat()
            return layout(placeable.width, placeable.height) {
                placeable.placeWithLayer(0, 0) { translationY = visual() }
            }
        }
    }
}
