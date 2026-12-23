package app.zephium.browser.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.zephium.browser.ui.theme.LocalReducedMotion
import app.zephium.browser.ui.theme.ZephiumMotion
import app.zephium.browser.ui.theme.ZephiumTheme
import kotlinx.coroutines.launch

/**
 * Exact port of Zephium desktop's NewTab `@keyframes rise`:
 * 720ms `cubic-bezier(0.16, 1, 0.3, 1)` delayed 40ms,
 * animating opacity 0 -> 1, blur 8dp -> 0dp, translateY 18dp -> 0dp.
 */
fun Modifier.zephiumRise(key: Any = Unit): Modifier = composed {
    val reduced = LocalReducedMotion.current
    val density = LocalDensity.current
    val progress = remember(key) { Animatable(if (reduced) 1f else 0f) }

    LaunchedEffect(key, reduced) {
        if (reduced) {
            progress.snapTo(1f)
        } else {
            progress.animateTo(
                targetValue = 1f,
                animationSpec = ZephiumMotion.emphasizedTween(
                    durationMs = ZephiumMotion.RISE_MS,
                    delayMs = ZephiumMotion.RISE_DELAY_MS,
                ),
            )
        }
    }

    val p = progress.value
    val offsetPx = with(density) { (18f * (1f - p)).dp.toPx() }
    val blurRadius = (8f * (1f - p)).dp

    this
        .graphicsLayer {
            alpha = p
            translationY = offsetPx
        }
        .then(if (blurRadius > 0.2.dp) Modifier.blur(blurRadius) else Modifier)
}

/**
 * Exact port of Zephium desktop's NewTab `@keyframes rise-after`:
 * 640ms `cubic-bezier(0.16, 1, 0.3, 1)` delayed 120ms,
 * animating opacity 0 -> 1, translateY 10dp -> 0dp.
 */
fun Modifier.zephiumRiseAfter(key: Any = Unit, delayMs: Int = ZephiumMotion.RISE_AFTER_DELAY_MS): Modifier = composed {
    val reduced = LocalReducedMotion.current
    val density = LocalDensity.current
    val progress = remember(key) { Animatable(if (reduced) 1f else 0f) }

    LaunchedEffect(key, reduced) {
        if (reduced) {
            progress.snapTo(1f)
        } else {
            progress.animateTo(
                targetValue = 1f,
                animationSpec = ZephiumMotion.emphasizedTween(
                    durationMs = ZephiumMotion.ARRIVE_MS,
                    delayMs = delayMs,
                ),
            )
        }
    }

    val p = progress.value
    val offsetPx = with(density) { (10f * (1f - p)).dp.toPx() }
    this.graphicsLayer {
        alpha = p
        translationY = offsetPx
    }
}

/**
 * Exact port of Zephium desktop's `@keyframes stage-in`:
 * opacity 0 -> 1, scale 0.985 -> 1.
 */
fun Modifier.zephiumStageIn(key: Any = Unit): Modifier = composed {
    val reduced = LocalReducedMotion.current
    val alpha = remember(key) { Animatable(if (reduced) 1f else 0f) }
    val scale = remember(key) { Animatable(if (reduced) 1f else ZephiumMotion.STAGE_START_SCALE) }

    LaunchedEffect(key, reduced) {
        if (reduced) {
            alpha.snapTo(1f)
            scale.snapTo(1f)
        } else {
            launch {
                alpha.animateTo(1f, ZephiumMotion.easeOutTween(ZephiumMotion.BASE_MS))
            }
            launch {
                scale.animateTo(1f, ZephiumMotion.emphasizedTween(ZephiumMotion.SLOW_MS))
            }
        }
    }

    this.graphicsLayer {
        this.alpha = alpha.value
        this.scaleX = scale.value
        this.scaleY = scale.value
    }
}

/**
 * Exact port of Zephium desktop's button press (`scale: 0.97`, 120ms ease-out).
 */
fun Modifier.zephiumPressClickable(
    enabled: Boolean = true,
    onClick: () -> Unit,
): Modifier = composed {
    val reduced = LocalReducedMotion.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && !reduced) ZephiumMotion.PRESS_SCALE else 1f,
        animationSpec = ZephiumMotion.easeOutTween(
            durationMs = ZephiumMotion.FAST_MS,
            reduced = reduced,
        ),
        label = "pressScale",
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            enabled = enabled,
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick,
        )
}

/**
 * Exact port of Zephium desktop's `Shimmer.svelte` `@keyframes band`:
 * sweeping translucent highlight moving from -100% to +250%.
 */
@Composable
fun ZephiumShimmerBar(
    modifier: Modifier = Modifier,
    height: Dp = 14.dp,
    cornerRadius: Dp = 8.dp,
) {
    val colors = ZephiumTheme.colors
    val reduced = LocalReducedMotion.current
    val offsetX = if (reduced) {
        0.4f
    } else {
        val transition = rememberInfiniteTransition(label = "zephiumShimmer")
        transition.animateFloat(
            initialValue = -1f,
            targetValue = 2.5f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1500, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "shimmerOffset",
        ).value
    }

    val brush = Brush.linearGradient(
        colors = listOf(
            colors.fill,
            colors.fillStrong,
            colors.fill,
        ),
        start = Offset(offsetX * 300f, 0f),
        end = Offset(offsetX * 300f + 220f, 0f),
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(cornerRadius))
            .background(brush),
    )
}

/**
 * Continuous orbit rotation matching `@keyframes favicon-orbit`.
 */
fun Modifier.zephiumOrbit(active: Boolean): Modifier = composed {
    val reduced = LocalReducedMotion.current
    if (!active || reduced) return@composed this
    val transition = rememberInfiniteTransition(label = "faviconOrbit")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "orbitAngle",
    )
    this.graphicsLayer { rotationZ = angle }
}

/**
 * Settle fade-in animation matching `@keyframes settle` (320ms EaseOut).
 */
fun Modifier.zephiumSettle(key: Any = Unit): Modifier = composed {
    val reduced = LocalReducedMotion.current
    val alpha = remember(key) { Animatable(if (reduced) 1f else 0f) }
    LaunchedEffect(key, reduced) {
        if (reduced) {
            alpha.snapTo(1f)
        } else {
            alpha.animateTo(1f, ZephiumMotion.easeOutTween(ZephiumMotion.SETTLE_MS))
        }
    }
    this.graphicsLayer { this.alpha = alpha.value }
}
