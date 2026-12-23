package app.zephium.browser.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.compositionLocalOf

/**
 * Exact motion tokens ported from Zephium desktop (`frame/src/styles/tokens.css`
 * and `NewTab.svelte`). Leaving is always quicker than arriving, and reduced
 * motion collapses durations to a single frame instead of zero so callbacks fire.
 */
object ZephiumMotion {
    const val INSTANT_MS = 70
    const val FAST_MS = 120
    const val BASE_MS = 200
    const val SLOW_MS = 300
    const val PAGE_MS = 400
    const val SETTLE_MS = 320
    const val ARRIVE_MS = 640
    const val RISE_MS = 720
    const val RISE_DELAY_MS = 40
    const val RISE_AFTER_DELAY_MS = 120

    // Exact cubic-bezier curves from tokens.css
    val EaseOut = CubicBezierEasing(0.22f, 1.0f, 0.36f, 1.0f)
    val EaseSmooth = CubicBezierEasing(0.2f, 0.8f, 0.2f, 1.0f)
    val EaseInOut = CubicBezierEasing(0.65f, 0.0f, 0.35f, 1.0f)
    val EasePress = CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)
    val EaseExit = CubicBezierEasing(0.4f, 0.0f, 1.0f, 1.0f)
    val EaseEmphasized = CubicBezierEasing(0.16f, 1.0f, 0.3f, 1.0f)

    // Press feedback matching desktop NewTab button.figure (:active scale: 0.97)
    const val PRESS_SCALE = 0.97f
    const val STAGE_START_SCALE = 0.985f

    // Damped springs mirroring --ease-snap (1.4% overshoot) and --ease-spring (2% overshoot)
    fun <T> snapSpring(reduced: Boolean = false) = if (reduced) {
        spring<T>(stiffness = Spring.StiffnessHigh, dampingRatio = Spring.DampingRatioNoBouncy)
    } else {
        spring<T>(stiffness = 520f, dampingRatio = 0.80f)
    }

    fun <T> zephiumSpring(reduced: Boolean = false) = if (reduced) {
        spring<T>(stiffness = Spring.StiffnessHigh, dampingRatio = Spring.DampingRatioNoBouncy)
    } else {
        spring<T>(stiffness = 380f, dampingRatio = 0.76f)
    }

    fun <T> easeOutTween(durationMs: Int = BASE_MS, delayMs: Int = 0, reduced: Boolean = false) =
        tween<T>(
            durationMillis = if (reduced) 1 else durationMs,
            delayMillis = if (reduced) 0 else delayMs,
            easing = EaseOut,
        )

    fun <T> emphasizedTween(durationMs: Int = SLOW_MS, delayMs: Int = 0, reduced: Boolean = false) =
        tween<T>(
            durationMillis = if (reduced) 1 else durationMs,
            delayMillis = if (reduced) 0 else delayMs,
            easing = EaseEmphasized,
        )
}

/** Propagates OS reduce-motion or Zephium's in-app reduce-motion toggle. */
val LocalReducedMotion = compositionLocalOf { false }
