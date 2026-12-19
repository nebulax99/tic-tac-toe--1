package com.rahat.clovergrid.ui.theme

import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp

/**
 * Verified Material 3 Expressive spring physics tokens for Clover Grid.
 *
 * Spatial springs govern physical movement (scale, translation, shape morphing) and allow a
 * tactile overshoot. Effects springs govern non-spatial properties (color, alpha, elevation glow)
 * and are critically damped (`dampingRatio = 1.0f`) so they settle without ringing.
 */
object MotionTokens {
    // Damping ratios
    const val FastSpatialDamping: Float = 0.62f
    const val DefaultSpatialDamping: Float = 0.78f
    const val SlowSpatialDamping: Float = 0.8f
    const val EffectsDamping: Float = 1.0f

    // Stiffness constants
    const val FastSpatialStiffness: Float = 750f
    const val DefaultSpatialStiffness: Float = 360f
    const val SlowSpatialStiffness: Float = 200f
    const val FastEffectsStiffness: Float = 3800f
    const val DefaultEffectsStiffness: Float = 1600f
    const val SlowEffectsStiffness: Float = 800f

    /** Bouncy quick spatial spring — ideal for press feedback, pops, and mark placement. */
    val FastSpatial: SpringSpec<Float> = spring(
        dampingRatio = FastSpatialDamping,
        stiffness = FastSpatialStiffness,
    )

    /** Balanced spatial spring — ideal for cards, pills, tab indicators, and modals. */
    val DefaultSpatial: SpringSpec<Float> = spring(
        dampingRatio = DefaultSpatialDamping,
        stiffness = DefaultSpatialStiffness,
    )

    /** Deliberate spatial spring — ideal for full-screen transitions and win celebrations. */
    val SlowSpatial: SpringSpec<Float> = spring(
        dampingRatio = SlowSpatialDamping,
        stiffness = SlowSpatialStiffness,
    )

    /** Ultra-crisp critically damped spring — ideal for press alpha/color ripples. */
    val FastEffects: SpringSpec<Float> = spring(
        dampingRatio = EffectsDamping,
        stiffness = FastEffectsStiffness,
    )

    /** Smooth critically damped spring — ideal for container color and turn highlight fades. */
    val DefaultEffects: SpringSpec<Float> = spring(
        dampingRatio = EffectsDamping,
        stiffness = DefaultEffectsStiffness,
    )

    /** Gentle critically damped spring — ideal for ambient backdrop transitions. */
    val SlowEffects: SpringSpec<Float> = spring(
        dampingRatio = EffectsDamping,
        stiffness = SlowEffectsStiffness,
    )

    /** Generic spatial spring factory for [Dp], [Color], [IntOffset], or custom value types. */
    fun <T> fastSpatialSpec(): FiniteAnimationSpec<T> = spring(
        dampingRatio = FastSpatialDamping,
        stiffness = FastSpatialStiffness,
    )

    /** Generic default spatial spring factory for [Dp], [Color], [IntOffset], etc. */
    fun <T> defaultSpatialSpec(): FiniteAnimationSpec<T> = spring(
        dampingRatio = DefaultSpatialDamping,
        stiffness = DefaultSpatialStiffness,
    )

    /** Generic slow spatial spring factory for [Dp], [Color], [IntOffset], etc. */
    fun <T> slowSpatialSpec(): FiniteAnimationSpec<T> = spring(
        dampingRatio = SlowSpatialDamping,
        stiffness = SlowSpatialStiffness,
    )

    /** Generic fast effects spring factory (critically damped). */
    fun <T> fastEffectsSpec(): FiniteAnimationSpec<T> = spring(
        dampingRatio = EffectsDamping,
        stiffness = FastEffectsStiffness,
    )

    /** Generic default effects spring factory (critically damped). */
    fun <T> defaultEffectsSpec(): FiniteAnimationSpec<T> = spring(
        dampingRatio = EffectsDamping,
        stiffness = DefaultEffectsStiffness,
    )

    /** Generic slow effects spring factory (critically damped). */
    fun <T> slowEffectsSpec(): FiniteAnimationSpec<T> = spring(
        dampingRatio = EffectsDamping,
        stiffness = SlowEffectsStiffness,
    )

    /** Convenience [Dp] spring spec for layout morphing. */
    val DefaultSpatialDp: SpringSpec<Dp> = spring(
        dampingRatio = DefaultSpatialDamping,
        stiffness = DefaultSpatialStiffness,
    )

    /** Convenience [IntOffset] spring spec for sliding pill/card indicators. */
    val DefaultSpatialOffset: SpringSpec<IntOffset> = spring(
        dampingRatio = DefaultSpatialDamping,
        stiffness = DefaultSpatialStiffness,
    )

    /** Convenience [Color] spring spec for smooth tonal palette transitions. */
    val DefaultEffectsColor: SpringSpec<Color> = spring(
        dampingRatio = EffectsDamping,
        stiffness = DefaultEffectsStiffness,
    )
}

/**
 * 10-step Material 3 Expressive corner radius scale for Clover Grid.
 *
 * Step values: `0, 4, 8, 12, 16, 20, 28, 32, 48, Full`.
 */
object CloverShapes {
    // Raw radius tokens
    val RadiusNone: Dp = 0.dp
    val RadiusExtraSmall: Dp = 4.dp
    val RadiusSmall: Dp = 8.dp
    val RadiusMedium: Dp = 12.dp
    val RadiusLarge: Dp = 16.dp
    val RadiusLargeIncreased: Dp = 20.dp
    val RadiusExtraLarge: Dp = 28.dp
    val RadiusExtraLargeIncreased: Dp = 32.dp
    val RadiusExtraExtraLarge: Dp = 48.dp

    // 10-step shape tokens
    val None: RoundedCornerShape = RoundedCornerShape(RadiusNone)
    val ExtraSmall: RoundedCornerShape = RoundedCornerShape(RadiusExtraSmall)
    val Small: RoundedCornerShape = RoundedCornerShape(RadiusSmall)
    val Medium: RoundedCornerShape = RoundedCornerShape(RadiusMedium)
    val Large: RoundedCornerShape = RoundedCornerShape(RadiusLarge)
    val LargeIncreased: RoundedCornerShape = RoundedCornerShape(RadiusLargeIncreased)
    val ExtraLarge: RoundedCornerShape = RoundedCornerShape(RadiusExtraLarge)
    val ExtraLargeIncreased: RoundedCornerShape = RoundedCornerShape(RadiusExtraLargeIncreased)
    val ExtraExtraLarge: RoundedCornerShape = RoundedCornerShape(RadiusExtraExtraLarge)
    val Full: RoundedCornerShape = CircleShape

    // Semantic aliases used across screens
    val BoardContainer: RoundedCornerShape = ExtraLargeIncreased
    val BoardCell: RoundedCornerShape = LargeIncreased
    val ScoreCard: RoundedCornerShape = ExtraLarge
    val HeroBanner: RoundedCornerShape = ExtraLargeIncreased
    val ActionPill: RoundedCornerShape = Full
    val DialogCard: RoundedCornerShape = ExtraLarge
    val SheetTop: RoundedCornerShape = RoundedCornerShape(
        topStart = RadiusExtraLargeIncreased,
        topEnd = RadiusExtraLargeIncreased,
        bottomStart = RadiusNone,
        bottomEnd = RadiusNone,
    )
    val SwatchChip: RoundedCornerShape = Large
}

/** Material 3 [Shapes] configuration mapped to [CloverShapes]. */
val CloverMaterialShapes: Shapes = Shapes(
    extraSmall = CloverShapes.ExtraSmall,
    small = CloverShapes.Small,
    medium = CloverShapes.Medium,
    large = CloverShapes.Large,
    extraLarge = CloverShapes.ExtraLarge,
)

/**
 * Applies a tactile M3 Expressive spring scale press reaction to any interactive component.
 *
 * Designed to pair directly with a shared [MutableInteractionSource] passed into `clickable`,
 * `Button`, `Surface(onClick = ...)`, or custom gesture handlers so it never intercepts clicks.
 *
 * @param interactionSource Interaction source tracking press state.
 * @param enabled When `false`, the modifier becomes a no-op.
 * @param pressedScale Target scale while pressed (defaults to `0.94f`).
 * @param enableHaptics When `true`, emits a subtle platform tick on press down.
 * @param reducedMotion When `true`, bypasses spring bounce and uses a subtle static response.
 */
fun Modifier.expressivePress(
    interactionSource: MutableInteractionSource? = null,
    enabled: Boolean = true,
    pressedScale: Float = 0.93f,
    enableHaptics: Boolean = false,
    reducedMotion: Boolean = false,
): Modifier = composed {
    var pointerPressed by remember { mutableStateOf(false) }
    val interactionPressed = if (interactionSource != null) {
        val state by interactionSource.collectIsPressedAsState()
        state
    } else {
        false
    }
    val isPressed = if (interactionSource != null) interactionPressed else pointerPressed
    val view = LocalView.current

    LaunchedEffect(isPressed, enabled, enableHaptics) {
        if (enabled && enableHaptics && isPressed) {
            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
        }
    }

    val safePressedScale = pressedScale.coerceIn(0.75f, 1.0f)
    val targetScale = if (enabled && isPressed) safePressedScale else 1f
    val rawScale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = if (reducedMotion) {
            tween(durationMillis = 60)
        } else {
            MotionTokens.fastSpatialSpec()
        },
        label = "expressivePressScale",
    )
    val safeScale = if (rawScale.isFinite()) rawScale.coerceIn(0.7f, 1.15f) else 1f

    val touchModifier = if (interactionSource == null && enabled) {
        Modifier.pointerInput(enabled) {
            awaitPointerEventScope {
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    val anyPressed = event.changes.any { it.pressed }
                    if (pointerPressed != anyPressed) {
                        pointerPressed = anyPressed
                    }
                }
            }
        }
    } else {
        Modifier
    }

    this
        .then(touchModifier)
        .graphicsLayer {
            scaleX = safeScale
            scaleY = safeScale
        }
}

/**
 * Renders a smooth, rotating sweep-gradient glow border around a rounded rectangle — ideal for
 * highlighting the active player's score card, turn pill, or winning grid cluster.
 *
 * Automatically degrades gracefully to a crisp static tonal border when [active] is `false`
 * or when reduced motion is preferred.
 *
 * @param active Whether the orbiting glow animation is running.
 * @param primaryColor Bright leading color of the orbiting beam.
 * @param secondaryColor Soft trailing glow color blended into the sweep.
 * @param trackColor Subtle resting track color behind the beam.
 * @param cornerRadius Corner radius matching the host surface.
 * @param strokeWidth Thickness of the orbiting border stroke.
 * @param durationMillis Full 360-degree revolution duration in milliseconds.
 * @param reducedMotion When `true`, renders a steady luminous border instead of rotating.
 */
fun Modifier.orbitingBorder(
    active: Boolean,
    primaryColor: Color,
    secondaryColor: Color = primaryColor.copy(alpha = 0.35f),
    trackColor: Color = primaryColor.copy(alpha = 0.14f),
    cornerRadius: Dp = CloverShapes.RadiusExtraLarge,
    strokeWidth: Dp = 2.5.dp,
    durationMillis: Int = 2800,
    reducedMotion: Boolean = false,
): Modifier = composed {
    if (!active) {
        return@composed this
    }

    val safeDuration = durationMillis.coerceAtLeast(100)
    val angle = if (reducedMotion) {
        0f
    } else {
        val transition = rememberInfiniteTransition(label = "orbitingBorderTransition")
        val animatedAngle by transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = safeDuration, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "orbitingBorderAngle",
        )
        animatedAngle
    }

    drawWithContent {
        drawContent()
        if (size.minDimension <= 0f || !size.minDimension.isFinite()) return@drawWithContent

        val strokePx = strokeWidth.toPx()
        if (strokePx <= 0f || !strokePx.isFinite()) return@drawWithContent

        val rectWidth = (size.width - strokePx).coerceAtLeast(0f)
        val rectHeight = (size.height - strokePx).coerceAtLeast(0f)
        if (rectWidth <= 0f || rectHeight <= 0f) return@drawWithContent

        val halfStroke = strokePx / 2f
        val maxRadius = minOf(rectWidth, rectHeight) * 0.5f
        val radiusPx = (cornerRadius.toPx() - halfStroke).coerceIn(0f, maxRadius)
        val rectTopLeft = Offset(halfStroke, halfStroke)
        val rectSize = Size(width = rectWidth, height = rectHeight)
        val corner = CornerRadius(radiusPx, radiusPx)

        // Resting subtle track ring.
        drawRoundRect(
            color = trackColor,
            topLeft = rectTopLeft,
            size = rectSize,
            cornerRadius = corner,
            style = Stroke(width = strokePx),
        )

        if (reducedMotion) {
            drawRoundRect(
                color = primaryColor.copy(alpha = 0.85f),
                topLeft = rectTopLeft,
                size = rectSize,
                cornerRadius = corner,
                style = Stroke(width = strokePx),
            )
        } else {
            val sweepBrush = Brush.sweepGradient(
                0.00f to Color.Transparent,
                0.28f to secondaryColor,
                0.50f to primaryColor,
                0.68f to secondaryColor,
                0.86f to Color.Transparent,
                1.00f to Color.Transparent,
                center = center,
            )
            rotate(degrees = angle, pivot = center) {
                drawRoundRect(
                    brush = sweepBrush,
                    topLeft = rectTopLeft,
                    size = rectSize,
                    cornerRadius = corner,
                    style = Stroke(width = strokePx),
                )
            }
        }
    }
}
