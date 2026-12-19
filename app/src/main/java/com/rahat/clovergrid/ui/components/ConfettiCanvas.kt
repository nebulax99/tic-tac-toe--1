package com.rahat.clovergrid.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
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

    val particles = remember { mutableStateListOf<ConfettiParticle>() }
    var frameTick by remember { mutableLongStateOf(0L) }
    val reusablePath = remember { Path() }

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
            val speed = 0.28f + rng.nextFloat() * 0.62f

            val shape = when {
                index % 7 == 0 -> ConfettiShape.SCALLOP_BURST
                index % 5 == 0 -> ConfettiShape.RIBBON
                else -> shapes[rng.nextInt(shapes.size)]
            }

            particles.add(
                ConfettiParticle(
                    x = originXFraction + (rng.nextFloat() - 0.5f) * 0.14f,
                    y = originYFraction + (rng.nextFloat() - 0.5f) * 0.06f,
                    vx = (cos(angleRad) * speed).toFloat() * 0.72f,
                    vy = (sin(angleRad) * speed).toFloat() - 0.18f,
                    size = 0.011f + rng.nextFloat() * 0.014f,
                    rotation = rng.nextFloat() * 360f,
                    vRot = (rng.nextFloat() - 0.5f) * 420f,
                    tiltAngle = rng.nextFloat() * (PI.toFloat() * 2f),
                    vTilt = 4f + rng.nextFloat() * 8f,
                    flutterPhase = rng.nextFloat() * (PI.toFloat() * 2f),
                    flutterSpeed = 2.8f + rng.nextFloat() * 3.8f,
                    life = 0f,
                    maxLife = 2.1f + rng.nextFloat() * 1.4f,
                    color = colors[rng.nextInt(colors.size)],
                    shape = shape
                )
            )
        }

        // Physics simulation synchronized directly to display refresh rate via withFrameNanos
        var lastNanos = 0L
        val gravity = 0.78f
        val dragX = 1.65f
        val dragY = 0.75f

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
                    // Aerodynamic drag + gravity
                    p.vx -= p.vx * dragX * dt
                    p.vy += (gravity - p.vy * dragY) * dt

                    // Gentle side-to-side flutter wave
                    p.flutterPhase += p.flutterSpeed * dt
                    val flutter = sin(p.flutterPhase) * 0.10f * dt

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

    if (particles.isEmpty()) return

    Canvas(modifier = modifier.fillMaxSize()) {
        // Reading frameTick forces Canvas redraw on each physics frame
        if (frameTick < 0L) return@Canvas

        val w = size.width
        val h = size.height
        val minDim = size.minDimension
        if (minDim <= 0f) return@Canvas

        for (i in particles.indices) {
            val p = particles[i]
            val lifeFraction = (p.life / p.maxLife).coerceIn(0f, 1f)
            val fadeOut = if (lifeFraction > 0.68f) {
                1f - ((lifeFraction - 0.68f) / 0.32f)
            } else {
                1f
            }
            val alpha = fadeOut.coerceIn(0f, 1f)
            if (alpha <= 0.01f) continue

            val px = p.x * w
            val py = p.y * h
            val ps = p.size * minDim
            val color = p.color.copy(alpha = p.color.alpha * alpha)
            val flipScaleY = 0.28f + 0.72f * abs(cos(p.tiltAngle))

            rotate(degrees = p.rotation, pivot = Offset(px, py)) {
                scale(scaleX = 1f, scaleY = flipScaleY, pivot = Offset(px, py)) {
                    when (p.shape) {
                        ConfettiShape.CIRCLE -> {
                            drawCircle(
                                color = color,
                                radius = ps * 0.56f,
                                center = Offset(px, py)
                            )
                        }

                        ConfettiShape.ROUNDED_PILL -> {
                            val pillW = ps * 1.45f
                            val pillH = ps * 0.62f
                            drawRoundRect(
                                color = color,
                                topLeft = Offset(px - pillW * 0.5f, py - pillH * 0.5f),
                                size = Size(pillW, pillH),
                                cornerRadius = CornerRadius(pillH * 0.5f, pillH * 0.5f)
                            )
                        }

                        ConfettiShape.SCALLOP_BURST -> {
                            buildScallopedPath(
                                cx = px,
                                cy = py,
                                outerRadius = ps * 0.72f,
                                lobes = 8,
                                depth = 0.22f,
                                target = reusablePath
                            )
                            drawPath(path = reusablePath, color = color)
                        }

                        ConfettiShape.DIAMOND -> {
                            reusablePath.reset()
                            val d = ps * 0.68f
                            reusablePath.moveTo(px, py - d)
                            reusablePath.lineTo(px + d * 0.75f, py)
                            reusablePath.lineTo(px, py + d)
                            reusablePath.lineTo(px - d * 0.75f, py)
                            reusablePath.close()
                            drawPath(path = reusablePath, color = color)
                        }

                        ConfettiShape.RIBBON -> {
                            val rw = ps * 1.9f
                            val rh = ps * 0.40f
                            drawRoundRect(
                                color = color,
                                topLeft = Offset(px - rw * 0.5f, py - rh * 0.5f),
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
