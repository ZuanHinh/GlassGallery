package com.kyant.backdrop.catalog

import androidx.compose.runtime.mutableStateOf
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
import kotlin.coroutines.cancellation.CancellationException
import kotlin.math.abs

/**
 * Port of the StackOverflow answer (q/40758635, a/40775953, CC BY-SA 3.0): unconsumed scroll moves the
 * content with the finger, and
 * letting go settles it back to 0 with a soft spring (no Android stretch or glow).
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun WithAppleOverscroll(content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalOverscrollFactory provides AppleOverscrollFactory,
        content = content
    )
}

/** The same rubber band for one page, which can tell how far it is pulled. */
@OptIn(ExperimentalFoundationApi::class)
class SheetPull : OverscrollFactory {
    private var effect by mutableStateOf<RubberBandOverscrollEffect?>(null)

    /** Px the content is moved past its end; negative = up. */
    val px: Float get() = effect?.pulled ?: 0f

    override fun createOverscrollEffect(): OverscrollEffect = RubberBandOverscrollEffect().also { effect = it }

    override fun hashCode(): Int = 2

    override fun equals(other: Any?): Boolean = other === this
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
    val pulled: Float get() = offset

    /** Bumped whenever a finger drags again, which stops a running settle animation. */
    private var dragId = 0

    /** How much of the fling's last step the list could not take: only a real end leaves a lot. */
    private var edgeHit = 0f

    override val isInProgress: Boolean get() = offset != 0f

    private fun visual(): Float = offset

    override fun applyToScroll(
        delta: Offset,
        source: NestedScrollSource,
        performScroll: (Offset) -> Offset
    ): Offset {
        val d = delta.y
        if (d != 0f && source != NestedScrollSource.UserInput) {
            // A fling's steps: remember how much the list could not take at the last one
            val taken = performScroll(delta)
            edgeHit = abs(d - taken.y)
            return taken
        }
        if (d == 0f) return performScroll(delta)

        dragId++ // a new drag takes over from any running settle animation
        var remaining = d
        // Moving back toward the edge: the content follows the finger one to one, so a swipe
        // in the other direction is picked up immediately.
        if (offset != 0f && (offset > 0f) != (remaining > 0f)) {
            val back = if (abs(remaining) < abs(offset)) remaining else -offset
            offset += back
            remaining -= back
        }
        val consumed = if (remaining != 0f) performScroll(Offset(delta.x, remaining)).y else 0f
        // Like OverScrollBounceBehavior: whatever the list could not consume moves the content
        // (here with growing resistance instead of 1:1)
        val over = remaining - consumed
        if (abs(over) > 0.5f) {
            // iOS rubber band: the deeper the pull, the less the content follows.
            // Same as offset = d * x*c / (x*c + d) written per step: factor = c * (1 - |offset|/d)^2
            // Sensitivity raises both how much the content follows (c) and how deep it can go (d)
            val k = DockSettings.overscrollSensitivityPercent / 100f
            val c = (0.75f * k).coerceIn(0.05f, 1f)
            val d = extent * 0.5f * k.coerceAtLeast(0.2f)
            val room = (1f - abs(offset) / d).coerceIn(0f, 1f)
            offset += over * c * room * room
        }
        return delta
    }

    override suspend fun applyToFling(
        velocity: Velocity,
        performFling: suspend (Velocity) -> Velocity
    ) {
        // onStopNestedScroll: animate the translation back to 0 once the finger lifts
        if (offset != 0f) {
            performFling(Velocity.Zero)
            settle()
        } else {
            // A fling that runs into the end bounces out and back, from anywhere in the list
            edgeHit = 0f
            val left = performFling(velocity).y
            // Rounding in the list can stop a fling early in the middle of it: no bounce for that
            if (left != 0f && edgeHit > 2f) bounce(left)
        }
    }

    private suspend fun bounce(leftover: Float) {
        val id = dragId
        val gain = 0.9f * DockSettings.overscrollSensitivityPercent / 100f
        val v = (leftover * gain).coerceIn(-extent * 3f, extent * 3f)
        try {
            animate(
                initialValue = 0f,
                targetValue = 0f,
                initialVelocity = v,
                animationSpec = spring(dampingRatio = 0.75f, stiffness = 170f, visibilityThreshold = 0.5f)
            ) { value, _ ->
                if (dragId != id) throw CancellationException("dragged again")
                offset = value
            }
            offset = 0f
        } catch (e: CancellationException) {
            if (dragId == id) throw e
        }
    }

    private suspend fun settle() {
        val id = dragId
        try {
            // Critically damped spring: quick at first, then a long soft tail (no hard stop)
            animate(
                initialValue = offset,
                targetValue = 0f,
                animationSpec = spring(dampingRatio = 1f, stiffness = 140f, visibilityThreshold = 0.5f)
            ) { value, _ ->
                // The finger is back: stop animating at once so the drag is not fought over
                if (dragId != id) throw CancellationException("dragged again")
                offset = value
            }
            offset = 0f
        } catch (e: CancellationException) {
            if (dragId == id) throw e // a real cancellation, not "dragged again"
        }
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
