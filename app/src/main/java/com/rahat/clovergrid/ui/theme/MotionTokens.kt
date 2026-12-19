package com.rahat.clovergrid.ui.theme

import android.graphics.Matrix
import android.graphics.SweepGradient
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp

/**
 * Verified Material 3 Expressive spring physics tokens for Clover Grid v3.0.0.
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
 * Safely copies a [Color] with an alpha guaranteed to be finite and within `[0f, 1f]`.
 */
fun Color.safeCopyAlpha(alpha: Float): Color {
    val safe = if (alpha.isFinite()) alpha.coerceIn(0f, 1f) else 0f
    return this.copy(alpha = safe)
}

/**
 * Applies a tactile M3 Expressive spring scale press reaction to any interactive component.
 *
 * Works seamlessly both with a shared [MutableInteractionSource] or standalone (via a
 * non-consuming `PointerEventPass.Initial` observer so `.clickable(...)` never conflicts).
 */
fun Modifier.expressivePress(
    interactionSource: MutableInteractionSource? = null,
    enabled: Boolean = true,
    pressedScale: Float = 0.93f,
    enableHaptics: Boolean = false,
    reducedMotion: Boolean = false,
): Modifier = composed {
    var pointerPressed by remember { mutableStateOf(false) }

    LaunchedEffect(enabled) {
        if (!enabled) pointerPressed = false
    }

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
            runCatching {
                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
            }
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
 * Renders a GPU-accelerated rotating sweep-gradient glow border around a rounded rectangle
 * using `android.graphics.SweepGradient` + `Matrix.setRotate` (zero `saveLayer`, zero canvas
 * rotation distortion). Degrades cleanly when [active] is `false` or [reducedMotion] is `true`.
 */
fun Modifier.orbitingBorder(
    active: Boolean,
    primaryColor: Color,
    secondaryColor: Color = primaryColor.safeCopyAlpha(0.35f),
    trackColor: Color = primaryColor.safeCopyAlpha(0.14f),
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
        if (animatedAngle.isFinite()) animatedAngle else 0f
    }

    val shaderMatrix = remember { Matrix() }
    val sweepColors = remember(primaryColor, secondaryColor) {
        intArrayOf(
            Color.Transparent.toArgb(),
            secondaryColor.toArgb(),
            primaryColor.toArgb(),
            secondaryColor.toArgb(),
            Color.Transparent.toArgb(),
            Color.Transparent.toArgb(),
        )
    }
    val sweepStops = remember { floatArrayOf(0.00f, 0.28f, 0.50f, 0.68f, 0.86f, 1.00f) }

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
                color = primaryColor.safeCopyAlpha(0.85f),
                topLeft = rectTopLeft,
                size = rectSize,
                cornerRadius = corner,
                style = Stroke(width = strokePx),
            )
        } else {
            val rotatingBrush = object : ShaderBrush() {
                override fun createShader(size: Size): Shader {
                    val cx = size.width * 0.5f
                    val cy = size.height * 0.5f
                    val gradient = SweepGradient(cx, cy, sweepColors, sweepStops)
                    shaderMatrix.reset()
                    shaderMatrix.setRotate(angle, cx, cy)
                    gradient.setLocalMatrix(shaderMatrix)
                    return gradient
                }
            }
            drawRoundRect(
                brush = rotatingBrush,
                topLeft = rectTopLeft,
                size = rectSize,
                cornerRadius = corner,
                style = Stroke(width = strokePx),
            )
        }
    }
}
