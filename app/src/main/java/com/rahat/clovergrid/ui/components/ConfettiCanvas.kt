package com.rahat.clovergrid.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Geometric shape variants used by [ConfettiCanvas] particles.
 */
private enum class ConfettiShape {
    CIRCLE,
    ROUNDED_PILL,
    SCALLOP_BURST,
    DIAMOND,
    RIBBON
}

/**
 * Mutable per-particle physics state updated inside the frame loop to avoid
 * allocating new objects on every 60–120fps tick.
 */
private class ConfettiParticle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var size: Float,
    var rotation: Float,
    var vRot: Float,
    var tiltAngle: Float,
    var vTilt: Float,
    var flutterPhase: Float,
    var flutterSpeed: Float,
    var dragFactor: Float,
    var life: Float,
    var maxLife: Float,
    val color: Color,
    val shape: ConfettiShape
)

/**
 * Physics-based 60–120fps Compose [Canvas] confetti burst featuring circles,
 * rounded pills, tiny scalloped bursts, diamonds, and ribbons with realistic
 * gravity, aerodynamic drag, spin, tumble flip, and gentle flutter.
 *
 * Increment [trigger] (with a value > 0) to fire a fresh celebratory burst.
 */
@Composable
fun ConfettiCanvas(
    trigger: Int,
    colors: List<Color>,
    modifier: Modifier = Modifier,
    particleCount: Int = 92,
    originXFraction: Float = 0.5f,
    originYFraction: Float = 0.34f,
    enabled: Boolean = true,
    onComplete: (() -> Unit)? = null
) {
    if (!enabled || colors.isEmpty()) {
        return
    }

    // Plain ArrayList avoids SnapshotStateList tracking overhead during 120Hz physics ticks.
    val particles = remember { ArrayList<ConfettiParticle>(200) }
    var frameTick by remember { mutableLongStateOf(0L) }

    // Precomputed unit-radius paths reused for every frame & particle (zero GC churn).
    val scallopUnitPath = remember {
        buildScallopedPath(
            cx = 0f,
            cy = 0f,
            outerRadius = 1f,
            lobes = 8,
            depth = 0.22f
        )
    }
    val diamondUnitPath = remember {
        Path().apply {
            moveTo(0f, -1f)
            lineTo(0.75f, 0f)
            lineTo(0f, 1f)
            lineTo(-0.75f, 0f)
            close()
        }
    }

    LaunchedEffect(trigger) {
        if (trigger <= 0) return@LaunchedEffect

        // Spawn a fresh radial-upward bouquet of particles in normalized coordinates (0f..1f)
        particles.clear()
        val rng = Random(trigger * 7919 + 42)
        val shapes = ConfettiShape.entries

        repeat(particleCount.coerceIn(12, 200)) { index ->
            // Fan strongly upward with a cheerful 220° canopy spread
            val angleDeg = -200.0 + rng.nextDouble() * 220.0
            val angleRad = angleDeg * PI / 180.0
            val speed = 0.30f + rng.nextFloat() * 0.62f

            val shape = when {
                index % 7 == 0 -> ConfettiShape.SCALLOP_BURST
                index % 5 == 0 -> ConfettiShape.RIBBON
                index % 3 == 0 -> ConfettiShape.ROUNDED_PILL
                else -> shapes[rng.nextInt(shapes.size)]
            }

            // Lighter paper shapes catch more air and drift gracefully longer.
            val dragFactor = when (shape) {
                ConfettiShape.RIBBON -> 1.28f
                ConfettiShape.SCALLOP_BURST -> 1.15f
                ConfettiShape.ROUNDED_PILL -> 1.04f
                ConfettiShape.DIAMOND -> 0.96f
                ConfettiShape.CIRCLE -> 0.88f
            }

            particles.add(
                ConfettiParticle(
                    x = originXFraction + (rng.nextFloat() - 0.5f) * 0.14f,
                    y = originYFraction + (rng.nextFloat() - 0.5f) * 0.06f,
                    vx = (cos(angleRad) * speed).toFloat() * 0.72f,
                    vy = (sin(angleRad) * speed).toFloat() - 0.20f,
                    size = 0.011f + rng.nextFloat() * 0.014f,
                    rotation = rng.nextFloat() * 360f,
                    vRot = (rng.nextFloat() - 0.5f) * 440f,
                    tiltAngle = rng.nextFloat() * (PI.toFloat() * 2f),
                    vTilt = 4.5f + rng.nextFloat() * 8.5f,
                    flutterPhase = rng.nextFloat() * (PI.toFloat() * 2f),
                    flutterSpeed = 3.0f + rng.nextFloat() * 4.0f,
                    dragFactor = dragFactor,
                    life = 0f,
                    maxLife = 2.1f + rng.nextFloat() * 1.4f,
                    color = colors[rng.nextInt(colors.size)],
                    shape = shape
                )
            )
        }

        // Trigger initial frame immediately on spawn.
        frameTick = 1L

        // Physics simulation synchronized directly to display refresh rate via withFrameNanos
        var lastNanos = 0L
        val gravity = 0.78f
        val baseDragX = 1.65f
        val baseDragY = 0.75f

        while (particles.isNotEmpty()) {
            val now = withFrameNanos { it }
            if (lastNanos == 0L) {
                lastNanos = now
                continue
            }
            val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
            lastNanos = now

            var writeIdx = particles.lastIndex
            while (writeIdx >= 0) {
                val p = particles[writeIdx]
                p.life += dt

                // Remove expired or well off-screen particles
                if (p.life >= p.maxLife || p.y > 1.25f) {
                    particles.removeAt(writeIdx)
                } else {
                    // Aerodynamic drag + gravity scaled per shape silhouette
                    val dragX = baseDragX * p.dragFactor
                    val dragY = baseDragY * p.dragFactor
                    p.vx -= p.vx * dragX * dt
                    p.vy += (gravity - p.vy * dragY) * dt

                    // Dual-harmonic side-to-side flutter wave for crisp paper-like drift
                    p.flutterPhase += p.flutterSpeed * dt
                    val flutter = (sin(p.flutterPhase) + 0.35f * sin(p.flutterPhase * 2.1f)) * 0.09f * dt

                    p.x += p.vx * dt + flutter
                    p.y += p.vy * dt
                    p.rotation += p.vRot * dt
                    p.tiltAngle += p.vTilt * dt
                }
                writeIdx--
            }

            frameTick = now
        }

        onComplete?.invoke()
    }

    // Also subscribe to frameTick outside Canvas so empty-state cleanup recomposes cleanly.
    val currentTick = frameTick
    if (particles.isEmpty() || currentTick == 0L) return

    Canvas(modifier = modifier.fillMaxSize()) {
        // Reading currentTick forces Canvas redraw on each physics frame.
        if (currentTick < 0L) return@Canvas

        val w = size.width
        val h = size.height
        val minDim = size.minDimension
        if (minDim <= 0f || !minDim.isFinite() || w <= 0f || h <= 0f) return@Canvas

        for (i in particles.indices) {
            val p = particles[i]
            val lifeFraction = (p.life / p.maxLife).coerceIn(0f, 1f)
            val popIn = if (lifeFraction < 0.06f) {
                0.6f + 0.4f * (lifeFraction / 0.06f)
            } else {
                1f
            }
            val fadeOut = if (lifeFraction > 0.68f) {
                1f - ((lifeFraction - 0.68f) / 0.32f)
            } else {
                1f
            }
            val alpha = fadeOut.coerceIn(0f, 1f)
            if (alpha <= 0.01f) continue

            val px = p.x * w
            val py = p.y * h
            val ps = p.size * minDim * popIn
            val color = p.color.copy(alpha = p.color.alpha * alpha)
            val tiltCos = abs(cos(p.tiltAngle))
            val flipScaleY = 0.24f + 0.76f * tiltCos
            val flipScaleX = 0.88f + 0.12f * tiltCos

            translate(left = px, top = py) {
                rotate(degrees = p.rotation, pivot = Offset.Zero) {
                    scale(scaleX = flipScaleX, scaleY = flipScaleY, pivot = Offset.Zero) {
                        when (p.shape) {
                            ConfettiShape.CIRCLE -> {
                                drawCircle(
                                    color = color,
                                    radius = ps * 0.56f,
                                    center = Offset.Zero
                                )
                            }

                            ConfettiShape.ROUNDED_PILL -> {
                                val pillW = ps * 1.48f
                                val pillH = ps * 0.62f
                                drawRoundRect(
                                    color = color,
                                    topLeft = Offset(-pillW * 0.5f, -pillH * 0.5f),
                                    size = Size(pillW, pillH),
                                    cornerRadius = CornerRadius(pillH * 0.5f, pillH * 0.5f)
                                )
                            }

                            ConfettiShape.SCALLOP_BURST -> {
                                val burstScale = ps * 0.74f
                                scale(scale = burstScale, pivot = Offset.Zero) {
                                    drawPath(path = scallopUnitPath, color = color)
                                }
                            }

                            ConfettiShape.DIAMOND -> {
                                val diamondScale = ps * 0.68f
                                scale(scale = diamondScale, pivot = Offset.Zero) {
                                    drawPath(path = diamondUnitPath, color = color)
                                }
                            }

                            ConfettiShape.RIBBON -> {
                                val rw = ps * 1.95f
                                val rh = ps * 0.40f
                                drawRoundRect(
                                    color = color,
                                    topLeft = Offset(-rw * 0.5f, -rh * 0.5f),
                                    size = Size(rw, rh),
                                    cornerRadius = CornerRadius(rh * 0.4f, rh * 0.4f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
