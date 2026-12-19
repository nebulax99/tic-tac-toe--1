package com.rahat.clovergrid.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.rahat.clovergrid.data.PieceStyle
import com.rahat.clovergrid.data.Player
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Generates a smooth, symmetrical M3 Expressive scalloped soft-burst [Path]
 * centered at ([cx], [cy]).
 *
 * Uses a high-resolution harmonic polar contour smoothed through quadratic Bézier
 * midpoints so lobes look plump and organic at every display density.
 */
internal fun buildScallopedPath(
    cx: Float,
    cy: Float,
    outerRadius: Float,
    lobes: Int = 12,
    depth: Float = 0.14f,
    rotationRadians: Float = 0f,
    target: Path = Path()
): Path {
    target.reset()
    if (outerRadius <= 0f || !outerRadius.isFinite() || !cx.isFinite() || !cy.isFinite()) {
        return target
    }
    val safeLobes = lobes.coerceAtLeast(3)
    val clampedDepth = depth.coerceIn(0.02f, 0.42f)
    val sampleCount = safeLobes * 8
    val twoPi = (PI * 2.0).toFloat()

    // Compute wave points along the harmonic polar boundary
    val xs = FloatArray(sampleCount)
    val ys = FloatArray(sampleCount)
    for (i in 0 until sampleCount) {
        val t = (i.toFloat() / sampleCount.toFloat()) * twoPi
        val wave = 0.5f + 0.5f * cos(safeLobes * t)
        // Slightly soften the peaks and valleys with a power curve for a pillowy M3E feel
        val shapedWave = wave * wave * (3f - 2f * wave)
        val r = outerRadius * (1f - clampedDepth + clampedDepth * shapedWave)
        val angle = t + rotationRadians
        xs[i] = cx + cos(angle) * r
        ys[i] = cy + sin(angle) * r
    }

    // Start at the midpoint between the last and first points
    val startX = (xs[sampleCount - 1] + xs[0]) * 0.5f
    val startY = (ys[sampleCount - 1] + ys[0]) * 0.5f
    target.moveTo(startX, startY)

    for (i in 0 until sampleCount) {
        val next = (i + 1) % sampleCount
        val midX = (xs[i] + xs[next]) * 0.5f
        val midY = (ys[i] + ys[next]) * 0.5f
        target.quadraticTo(xs[i], ys[i], midX, midY)
    }
    target.close()
    return target
}

/**
 * Custom Material 3 Expressive [Shape] producing a smooth 12-sided soft-burst
 * polygon suitable for winning badges, FABs, achievement medallions, and
 * active palette indicator rings.
 */
class ScallopedBurstShape(
    private val lobes: Int = 12,
    private val depth: Float = 0.13f,
    private val rotationDegrees: Float = 0f
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        if (size.width <= 0f || size.height <= 0f || !size.width.isFinite() || !size.height.isFinite()) {
            return Outline.Rectangle(Rect.Zero)
        }
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f
        val radius = min(size.width, size.height) * 0.5f
        val rotationRad = (rotationDegrees * PI / 180.0).toFloat()
        val path = buildScallopedPath(
            cx = cx,
            cy = cy,
            outerRadius = radius,
            lobes = lobes,
            depth = depth,
            rotationRadians = rotationRad
        )
        return Outline.Generic(path)
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is ScallopedBurstShape) return false
        return lobes == other.lobes &&
            depth == other.depth &&
            rotationDegrees == other.rotationDegrees
    }

    override fun hashCode(): Int {
        var result = lobes
        result = 31 * result + depth.hashCode()
        result = 31 * result + rotationDegrees.hashCode()
        return result
    }
}

/**
 * Renders an expressive, hand-crafted geometric game piece ([Player.X] or [Player.O])
 * across all 6 [PieceStyle] designs using pure Compose [Canvas].
 *
 * Supports smooth progressive draw-in via [progress] (`0f..1f`), subtle breathing
 * glow when [isWinning] is true, and fading-piece warning pulse when [isFading] is true
 * (used in Infinite / 3-piece vanishing mode).
 */
@Composable
fun GamePieceCanvas(
    player: Player,
    style: PieceStyle,
    color: Color,
    secondaryColor: Color,
    modifier: Modifier = Modifier,
    progress: Float = 1f,
    isFading: Boolean = false,
    isWinning: Boolean = false
) {
    if (player == Player.NONE) {
        return
    }

    val clampedProgress = progress.coerceIn(0f, 1f)

    // Gate infinite animations strictly behind winning/fading states so idle boards run effortlessly at 120Hz.
    val winBreath: Float
    val winHaloAlpha: Float
    val fadePulse: Float
    if (isWinning || isFading) {
        val infiniteTransition = rememberInfiniteTransition(label = "pieceStatePulse")
        winBreath = if (isWinning) {
            val anim by infiniteTransition.animateFloat(
                initialValue = 1f,
                targetValue = 1.07f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 720, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "winBreath"
            )
            anim
        } else {
            1f
        }
        winHaloAlpha = if (isWinning) {
            val anim by infiniteTransition.animateFloat(
                initialValue = 0.22f,
                targetValue = 0.45f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "winHaloAlpha"
            )
            anim
        } else {
            0f
        }
        fadePulse = if (isFading) {
            val anim by infiniteTransition.animateFloat(
                initialValue = 0.34f,
                targetValue = 0.62f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 820, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "fadePulse"
            )
            anim
        } else {
            1f
        }
    } else {
        winBreath = 1f
        winHaloAlpha = 0f
        fadePulse = 1f
    }

    val effectiveAlpha = (if (isFading) fadePulse else 1f).coerceIn(0f, 1f)
    val effectiveScale = if (isWinning) winBreath else 1f

    // Reusable path objects across frames to minimize GC pressure during draw-in
    val primaryPath = remember { Path() }
    val secondaryPath = remember { Path() }
    val measure = remember { PathMeasure() }

    Canvas(modifier = modifier.fillMaxSize()) {
        val minDim = size.minDimension
        if (minDim <= 0f || !minDim.isFinite()) return@Canvas

        val cx = size.width * 0.5f
        val cy = size.height * 0.5f
        val radius = minDim * 0.34f

        // Soft ambient glow halo behind winning pieces
        if (isWinning && clampedProgress > 0.25f) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        color.copy(alpha = (winHaloAlpha * clampedProgress).coerceIn(0f, 1f)),
                        secondaryColor.copy(alpha = (winHaloAlpha * 0.45f * clampedProgress).coerceIn(0f, 1f)),
                        Color.Transparent
                    ),
                    center = Offset(cx, cy),
                    radius = minDim * 0.48f
                ),
                radius = minDim * 0.48f,
                center = Offset(cx, cy)
            )
        }

        val pieceColor = color.copy(alpha = color.alpha * effectiveAlpha)
        val accentColor = secondaryColor.copy(alpha = secondaryColor.alpha * effectiveAlpha)

        scale(scale = effectiveScale, pivot = Offset(cx, cy)) {
            when (style) {
                PieceStyle.CLASSIC_ROUNDED -> {
                    if (player == Player.X) {
                        drawClassicRoundedX(cx, cy, radius, pieceColor, accentColor, clampedProgress)
                    } else {
                        drawClassicRoundedO(cx, cy, radius, pieceColor, accentColor, clampedProgress)
                    }
                }

                PieceStyle.SCALLOP_CROSS -> {
                    if (player == Player.X) {
                        drawScallopCrossX(cx, cy, radius, pieceColor, accentColor, clampedProgress)
                    } else {
                        drawScallopRingO(
                            cx, cy, radius, pieceColor, accentColor,
                            clampedProgress, primaryPath, secondaryPath, measure
                        )
                    }
                }

                PieceStyle.DIAMOND_HEART -> {
                    if (player == Player.X) {
                        drawDiamondX(
                            cx, cy, radius, pieceColor, accentColor,
                            clampedProgress, primaryPath, secondaryPath, measure
                        )
                    } else {
                        drawHeartO(
                            cx, cy, radius, pieceColor, accentColor,
                            clampedProgress, primaryPath, secondaryPath, measure
                        )
                    }
                }

                PieceStyle.STAR_CRESCENT -> {
                    if (player == Player.X) {
                        drawSparkleStarX(
                            cx, cy, radius, pieceColor, accentColor,
                            clampedProgress, primaryPath, secondaryPath, measure
                        )
                    } else {
                        drawCrescentMoonO(
                            cx, cy, radius, pieceColor, accentColor,
                            clampedProgress, primaryPath, secondaryPath, measure
                        )
                    }
                }

                PieceStyle.PETAL_CLOVER -> {
                    if (player == Player.X) {
                        drawPetalCloverX(
                            cx, cy, radius, pieceColor, accentColor,
                            clampedProgress, primaryPath
                        )
                    } else {
                        drawLotusRingO(
                            cx, cy, radius, pieceColor, accentColor,
                            clampedProgress, primaryPath, secondaryPath, measure
                        )
                    }
                }

                PieceStyle.MINIMAL_STROKE -> {
                    if (player == Player.X) {
                        drawMinimalStrokeX(cx, cy, radius, pieceColor, accentColor, clampedProgress)
                    } else {
                        drawMinimalStrokeO(cx, cy, radius, pieceColor, accentColor, clampedProgress)
                    }
                }
            }
        }
    }
}

/* ──────────────────────────────────────────────────────────────────────────
 * 1. CLASSIC_ROUNDED
 * ────────────────────────────────────────────────────────────────────────── */

private fun DrawScope.drawClassicRoundedX(
    cx: Float,
    cy: Float,
    radius: Float,
    color: Color,
    secondaryColor: Color,
    progress: Float
) {
    val strokeW = radius * 0.42f
    val span = radius * 0.86f

    // Split draw-in cleanly between the two diagonals
    val p1 = (progress / 0.55f).coerceIn(0f, 1f)
    val p2 = ((progress - 0.35f) / 0.65f).coerceIn(0f, 1f)

    if (p1 > 0f) {
        val start1 = Offset(cx - span, cy - span)
        val end1 = Offset(
            cx - span + (span * 2f) * p1,
            cy - span + (span * 2f) * p1
        )
        drawLine(
            color = color,
            start = start1,
            end = end1,
            strokeWidth = strokeW,
            cap = StrokeCap.Round
        )
        // Soft glossy highlight strip
        drawLine(
            color = secondaryColor.copy(alpha = secondaryColor.alpha * 0.28f),
            start = Offset(start1.x, start1.y - strokeW * 0.1f),
            end = Offset(end1.x, end1.y - strokeW * 0.1f),
            strokeWidth = strokeW * 0.26f,
            cap = StrokeCap.Round
        )
    }

    if (p2 > 0f) {
        val start2 = Offset(cx + span, cy - span)
        val end2 = Offset(
            cx + span - (span * 2f) * p2,
            cy - span + (span * 2f) * p2
        )
        drawLine(
            color = color,
            start = start2,
            end = end2,
            strokeWidth = strokeW,
            cap = StrokeCap.Round
        )
        drawLine(
            color = secondaryColor.copy(alpha = secondaryColor.alpha * 0.25f),
            start = Offset(start2.x, start2.y - strokeW * 0.08f),
            end = Offset(end2.x, end2.y - strokeW * 0.08f),
            strokeWidth = strokeW * 0.24f,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawClassicRoundedO(
    cx: Float,
    cy: Float,
    radius: Float,
    color: Color,
    secondaryColor: Color,
    progress: Float
) {
    val ringRadius = radius * 0.88f
    val strokeW = radius * 0.38f
    val sweep = 360f * progress
    val topLeft = Offset(cx - ringRadius, cy - ringRadius)
    val arcSize = Size(ringRadius * 2f, ringRadius * 2f)

    // Subtle soft backing ring fill for tactile depth
    drawCircle(
        color = secondaryColor.copy(alpha = secondaryColor.alpha * 0.22f * progress),
        radius = ringRadius + strokeW * 0.18f,
        center = Offset(cx, cy)
    )

    if (sweep > 0.5f) {
        drawArc(
            color = color,
            startAngle = -90f,
            sweepAngle = sweep,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeW, cap = StrokeCap.Round)
        )
        // Delicate inner highlight arc
        val highlightR = ringRadius - strokeW * 0.18f
        drawArc(
            color = secondaryColor.copy(alpha = secondaryColor.alpha * 0.35f),
            startAngle = -70f,
            sweepAngle = (sweep * 0.55f).coerceAtMost(110f),
            useCenter = false,
            topLeft = Offset(cx - highlightR, cy - highlightR),
            size = Size(highlightR * 2f, highlightR * 2f),
            style = Stroke(width = strokeW * 0.18f, cap = StrokeCap.Round)
        )
    }
}

/* ──────────────────────────────────────────────────────────────────────────
 * 2. SCALLOP_CROSS (Material 3 Expressive hero default)
 * ────────────────────────────────────────────────────────────────────────── */

private fun DrawScope.drawScallopCrossX(
    cx: Float,
    cy: Float,
    radius: Float,
    color: Color,
    secondaryColor: Color,
    progress: Float
) {
    val armLength = radius * 1.94f
    val armThickness = radius * 0.50f
    val corner = CornerRadius(armThickness * 0.5f, armThickness * 0.5f)

    val p1 = (progress / 0.58f).coerceIn(0f, 1f)
    val p2 = ((progress - 0.30f) / 0.70f).coerceIn(0f, 1f)

    // First rounded pill bar rotated +45°
    if (p1 > 0f) {
        val currentLen = armLength * p1
        rotate(degrees = 45f, pivot = Offset(cx, cy)) {
            drawRoundRect(
                color = color,
                topLeft = Offset(cx - currentLen * 0.5f, cy - armThickness * 0.5f),
                size = Size(currentLen, armThickness),
                cornerRadius = corner
            )
        }
    }

    // Second rounded pill bar rotated -45°
    if (p2 > 0f) {
        val currentLen = armLength * p2
        rotate(degrees = -45f, pivot = Offset(cx, cy)) {
            drawRoundRect(
                color = color,
                topLeft = Offset(cx - currentLen * 0.5f, cy - armThickness * 0.5f),
                size = Size(currentLen, armThickness),
                cornerRadius = corner
            )
        }
    }

    // Playful center jewel accent when nearly drawn
    if (progress > 0.6f) {
        val dotScale = ((progress - 0.6f) / 0.4f).coerceIn(0f, 1f)
        drawCircle(
            color = secondaryColor.copy(alpha = secondaryColor.alpha * 0.55f),
            radius = radius * 0.14f * dotScale,
            center = Offset(cx, cy)
        )
    }
}

private fun DrawScope.drawScallopRingO(
    cx: Float,
    cy: Float,
    radius: Float,
    color: Color,
    secondaryColor: Color,
    progress: Float,
    fullPath: Path,
    segmentPath: Path,
    measure: PathMeasure
) {
    // Soft tinted 12-lobed cookie cushion beneath the scalloped ring
    val outerScallop = buildScallopedPath(
        cx = cx,
        cy = cy,
        outerRadius = radius * 1.06f,
        lobes = 12,
        depth = 0.16f,
        rotationRadians = (-PI / 2.0).toFloat(),
        target = fullPath
    )

    if (progress > 0.1f) {
        drawPath(
            path = outerScallop,
            color = secondaryColor.copy(alpha = secondaryColor.alpha * 0.30f * progress)
        )
    }

    val strokeWidth = radius * 0.32f
    if (progress >= 0.99f) {
        drawPath(
            path = outerScallop,
            color = color,
            style = Stroke(
                width = strokeWidth,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
    } else if (progress > 0f) {
        measure.setPath(outerScallop, false)
        segmentPath.reset()
        measure.getSegment(0f, measure.length * progress, segmentPath, true)
        drawPath(
            path = segmentPath,
            color = color,
            style = Stroke(
                width = strokeWidth,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
    }

    // Crisp inner decorative ring echoing the M3E flower badge
    if (progress > 0.45f) {
        val innerAlpha = ((progress - 0.45f) / 0.55f).coerceIn(0f, 1f)
        drawCircle(
            color = secondaryColor.copy(alpha = secondaryColor.alpha * 0.65f * innerAlpha),
            radius = radius * 0.46f,
            center = Offset(cx, cy),
            style = Stroke(width = radius * 0.08f)
        )
    }
}

/* ──────────────────────────────────────────────────────────────────────────
 * 3. DIAMOND_HEART
 * ────────────────────────────────────────────────────────────────────────── */

private fun DrawScope.drawDiamondX(
    cx: Float,
    cy: Float,
    radius: Float,
    color: Color,
    secondaryColor: Color,
    progress: Float,
    path: Path,
    segmentPath: Path,
    measure: PathMeasure
) {
    // Expressive rotated diamond outer frame
    val r = radius * 0.98f
    path.reset()
    path.moveTo(cx, cy - r)
    path.quadraticTo(cx + r * 0.14f, cy - r * 0.14f, cx + r, cy)
    path.quadraticTo(cx + r * 0.14f, cy + r * 0.14f, cx, cy + r)
    path.quadraticTo(cx - r * 0.14f, cy + r * 0.14f, cx - r, cy)
    path.quadraticTo(cx - r * 0.14f, cy - r * 0.14f, cx, cy - r)
    path.close()

    // Soft translucent fill inside the diamond
    drawPath(
        path = path,
        color = secondaryColor.copy(alpha = secondaryColor.alpha * 0.34f * progress)
    )

    // Crossed bold architectural diagonal bars inside the diamond
    val barSpan = radius * 0.72f
    val barStroke = radius * 0.30f
    val barProgress = (progress / 0.75f).coerceIn(0f, 1f)
    if (barProgress > 0f) {
        drawLine(
            color = color,
            start = Offset(cx - barSpan, cy - barSpan),
            end = Offset(cx - barSpan + barSpan * 2f * barProgress, cy - barSpan + barSpan * 2f * barProgress),
            strokeWidth = barStroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = color,
            start = Offset(cx + barSpan, cy - barSpan),
            end = Offset(cx + barSpan - barSpan * 2f * barProgress, cy - barSpan + barSpan * 2f * barProgress),
            strokeWidth = barStroke,
            cap = StrokeCap.Round
        )
    }

    // Diamond contour reveal
    val outlineWidth = radius * 0.14f
    if (progress >= 0.99f) {
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = outlineWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    } else if (progress > 0f) {
        measure.setPath(path, false)
        segmentPath.reset()
        measure.getSegment(0f, measure.length * progress, segmentPath, true)
        drawPath(
            path = segmentPath,
            color = color,
            style = Stroke(width = outlineWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

private fun DrawScope.drawHeartO(
    cx: Float,
    cy: Float,
    radius: Float,
    color: Color,
    secondaryColor: Color,
    progress: Float,
    path: Path,
    segmentPath: Path,
    measure: PathMeasure
) {
    val s = radius * 0.95f
    val topY = cy - s * 0.42f
    val bottomY = cy + s * 0.92f

    path.reset()
    path.moveTo(cx, bottomY)
    path.cubicTo(
        cx - s * 1.15f, cy + s * 0.35f,
        cx - s * 1.18f, cy - s * 0.92f,
        cx, topY
    )
    path.cubicTo(
        cx + s * 1.18f, cy - s * 0.92f,
        cx + s * 1.15f, cy + s * 0.35f,
        cx, bottomY
    )
    path.close()

    // Plump fill bloom
    if (progress > 0.25f) {
        val fillAlpha = ((progress - 0.25f) / 0.75f).coerceIn(0f, 1f)
        drawPath(
            path = path,
            color = color.copy(alpha = color.alpha * 0.92f * fillAlpha)
        )
        // Specular plump heart highlight on upper-left lobe
        drawOval(
            color = secondaryColor.copy(alpha = secondaryColor.alpha * 0.55f * fillAlpha),
            topLeft = Offset(cx - s * 0.62f, cy - s * 0.56f),
            size = Size(s * 0.36f, s * 0.22f)
        )
    }

    // Smooth outline draw-in
    val strokeW = radius * 0.16f
    if (progress >= 0.99f) {
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    } else if (progress > 0f) {
        measure.setPath(path, false)
        segmentPath.reset()
        measure.getSegment(0f, measure.length * progress, segmentPath, true)
        drawPath(
            path = segmentPath,
            color = color,
            style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

/* ──────────────────────────────────────────────────────────────────────────
 * 4. STAR_CRESCENT
 * ────────────────────────────────────────────────────────────────────────── */

private fun DrawScope.drawSparkleStarX(
    cx: Float,
    cy: Float,
    radius: Float,
    color: Color,
    secondaryColor: Color,
    progress: Float,
    path: Path,
    segmentPath: Path,
    measure: PathMeasure
) {
    val outer = radius * 1.08f
    val inner = radius * 0.34f

    path.reset()
    path.moveTo(cx, cy - outer)
    path.quadraticTo(cx + inner * 0.5f, cy - inner * 0.5f, cx + outer, cy)
    path.quadraticTo(cx + inner * 0.5f, cy + inner * 0.5f, cx, cy + outer)
    path.quadraticTo(cx - inner * 0.5f, cy + inner * 0.5f, cx - outer, cy)
    path.quadraticTo(cx - inner * 0.5f, cy - inner * 0.5f, cx, cy - outer)
    path.close()

    scale(scale = 0.65f + 0.35f * progress, pivot = Offset(cx, cy)) {
        drawPath(path = path, color = color.copy(alpha = color.alpha * progress))

        // Inner tilted 4-point gleam core
        val coreOuter = radius * 0.44f
        val coreInner = radius * 0.14f
        segmentPath.reset()
        segmentPath.moveTo(cx, cy - coreOuter)
        segmentPath.quadraticTo(cx + coreInner, cy - coreInner, cx + coreOuter, cy)
        segmentPath.quadraticTo(cx + coreInner, cy + coreInner, cx, cy + coreOuter)
        segmentPath.quadraticTo(cx - coreInner, cy + coreInner, cx - coreOuter, cy)
        segmentPath.quadraticTo(cx - coreInner, cy - coreInner, cx, cy - coreOuter)
        segmentPath.close()

        rotate(degrees = 45f, pivot = Offset(cx, cy)) {
            drawPath(
                path = segmentPath,
                color = secondaryColor.copy(alpha = secondaryColor.alpha * 0.85f * progress)
            )
        }
    }

    // Companion micro-sparkle in upper-right corner
    if (progress > 0.55f) {
        val sp = ((progress - 0.55f) / 0.45f).coerceIn(0f, 1f)
        drawCircle(
            color = color.copy(alpha = color.alpha * 0.85f * sp),
            radius = radius * 0.11f * sp,
            center = Offset(cx + radius * 0.68f, cy - radius * 0.66f)
        )
    }

    // Ensure contour is sharp during early draw-in
    if (progress in 0.01f..0.98f) {
        measure.setPath(path, false)
        segmentPath.reset()
        measure.getSegment(0f, measure.length * progress, segmentPath, true)
        drawPath(
            path = segmentPath,
            color = color,
            style = Stroke(width = radius * 0.12f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

private fun DrawScope.drawCrescentMoonO(
    cx: Float,
    cy: Float,
    radius: Float,
    color: Color,
    secondaryColor: Color,
    progress: Float,
    path: Path,
    segmentPath: Path,
    measure: PathMeasure
) {
    val r = radius * 0.96f
    // Outer crescent arc carved smoothly with two cubic curves
    val startX = cx + r * 0.46f
    val startY = cy - r * 0.84f
    val endX = cx + r * 0.46f
    val endY = cy + r * 0.84f

    path.reset()
    path.moveTo(startX, startY)
    // Outer left-curving belly
    path.cubicTo(
        cx - r * 1.16f, cy - r * 0.92f,
        cx - r * 1.16f, cy + r * 0.92f,
        endX, endY
    )
    // Inner scooped crescent edge
    path.cubicTo(
        cx - r * 0.34f, cy + r * 0.68f,
        cx - r * 0.34f, cy - r * 0.68f,
        startX, startY
    )
    path.close()

    rotate(degrees = -18f, pivot = Offset(cx, cy)) {
        if (progress > 0.2f) {
            val fillA = ((progress - 0.2f) / 0.8f).coerceIn(0f, 1f)
            drawPath(path = path, color = color.copy(alpha = color.alpha * fillA))
        }

        val strokeW = radius * 0.12f
        if (progress in 0.01f..0.98f) {
            measure.setPath(path, false)
            segmentPath.reset()
            measure.getSegment(0f, measure.length * progress, segmentPath, true)
            drawPath(
                path = segmentPath,
                color = color,
                style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }

        // Tiny companion star dot nestled inside the crescent curve
        if (progress > 0.5f) {
            val sp = ((progress - 0.5f) / 0.5f).coerceIn(0f, 1f)
            drawCircle(
                color = secondaryColor.copy(alpha = secondaryColor.alpha * 0.9f * sp),
                radius = radius * 0.16f * sp,
                center = Offset(cx + radius * 0.32f, cy - radius * 0.06f)
            )
            drawCircle(
                color = color.copy(alpha = color.alpha * 0.7f * sp),
                radius = radius * 0.08f * sp,
                center = Offset(cx + radius * 0.56f, cy - radius * 0.34f)
            )
        }
    }
}

/* ──────────────────────────────────────────────────────────────────────────
 * 5. PETAL_CLOVER
 * ────────────────────────────────────────────────────────────────────────── */

private fun DrawScope.drawPetalCloverX(
    cx: Float,
    cy: Float,
    radius: Float,
    color: Color,
    secondaryColor: Color,
    progress: Float,
    petalPath: Path
) {
    val petalDist = radius * 0.44f
    val petalW = radius * 0.48f
    val petalH = radius * 0.56f

    // Reusable teardrop clover petal oriented pointing upward from center
    petalPath.reset()
    petalPath.moveTo(cx, cy - radius * 0.04f)
    petalPath.cubicTo(
        cx - petalW * 0.95f, cy - petalDist * 0.85f,
        cx - petalW * 0.88f, cy - petalDist - petalH * 0.92f,
        cx, cy - petalDist - petalH * 0.55f
    )
    petalPath.cubicTo(
        cx + petalW * 0.88f, cy - petalDist - petalH * 0.92f,
        cx + petalW * 0.95f, cy - petalDist * 0.85f,
        cx, cy - radius * 0.04f
    )
    petalPath.close()

    val angles = floatArrayOf(45f, 135f, 225f, 315f)
    for (i in angles.indices) {
        val threshold = i * 0.16f
        val localP = ((progress - threshold) / 0.52f).coerceIn(0f, 1f)
        if (localP > 0f) {
            rotate(degrees = angles[i], pivot = Offset(cx, cy)) {
                scale(scale = localP, pivot = Offset(cx, cy)) {
                    drawPath(
                        path = petalPath,
                        color = color
                    )
                }
            }
        }
    }

    // Center stem button
    if (progress > 0.3f) {
        val coreP = ((progress - 0.3f) / 0.7f).coerceIn(0f, 1f)
        drawCircle(
            color = secondaryColor,
            radius = radius * 0.24f * coreP,
            center = Offset(cx, cy)
        )
        drawCircle(
            color = color.copy(alpha = color.alpha * 0.5f),
            radius = radius * 0.09f * coreP,
            center = Offset(cx, cy)
        )
    }
}

private fun DrawScope.drawLotusRingO(
    cx: Float,
    cy: Float,
    radius: Float,
    color: Color,
    secondaryColor: Color,
    progress: Float,
    outerPath: Path,
    segmentPath: Path,
    measure: PathMeasure
) {
    val lotusOuter = buildScallopedPath(
        cx = cx,
        cy = cy,
        outerRadius = radius * 1.08f,
        lobes = 8,
        depth = 0.20f,
        rotationRadians = (-PI / 2.0).toFloat(),
        target = outerPath
    )

    // Soft bloom cushion
    drawPath(
        path = lotusOuter,
        color = secondaryColor.copy(alpha = secondaryColor.alpha * 0.35f * progress)
    )

    val strokeW = radius * 0.20f
    if (progress >= 0.99f) {
        drawPath(
            path = lotusOuter,
            color = color,
            style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    } else if (progress > 0f) {
        measure.setPath(lotusOuter, false)
        segmentPath.reset()
        measure.getSegment(0f, measure.length * progress, segmentPath, true)
        drawPath(
            path = segmentPath,
            color = color,
            style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }

    // Concentric crisp inner lotus ring
    if (progress > 0.35f) {
        val innerP = ((progress - 0.35f) / 0.65f).coerceIn(0f, 1f)
        val innerR = radius * 0.54f
        drawArc(
            color = color,
            startAngle = -90f,
            sweepAngle = 360f * innerP,
            useCenter = false,
            topLeft = Offset(cx - innerR, cy - innerR),
            size = Size(innerR * 2f, innerR * 2f),
            style = Stroke(width = radius * 0.16f, cap = StrokeCap.Round)
        )
        drawCircle(
            color = secondaryColor.copy(alpha = secondaryColor.alpha * 0.75f * innerP),
            radius = radius * 0.16f * innerP,
            center = Offset(cx, cy)
        )
    }
}

/* ──────────────────────────────────────────────────────────────────────────
 * 6. MINIMAL_STROKE
 * ────────────────────────────────────────────────────────────────────────── */

private fun DrawScope.drawMinimalStrokeX(
    cx: Float,
    cy: Float,
    radius: Float,
    color: Color,
    secondaryColor: Color,
    progress: Float
) {
    val span = radius * 0.92f
    val mainStroke = radius * 0.18f
    val accentStroke = radius * 0.06f

    val p1 = (progress / 0.55f).coerceIn(0f, 1f)
    val p2 = ((progress - 0.35f) / 0.65f).coerceIn(0f, 1f)

    if (p1 > 0f) {
        drawLine(
            color = color,
            start = Offset(cx - span, cy - span),
            end = Offset(cx - span + span * 2f * p1, cy - span + span * 2f * p1),
            strokeWidth = mainStroke,
            cap = StrokeCap.Round
        )
    }
    if (p2 > 0f) {
        drawLine(
            color = color,
            start = Offset(cx + span, cy - span),
            end = Offset(cx + span - span * 2f * p2, cy - span + span * 2f * p2),
            strokeWidth = mainStroke,
            cap = StrokeCap.Round
        )
    }

    // Subtle precision architectural registration ticks at the tips
    if (progress > 0.7f) {
        val tickAlpha = ((progress - 0.7f) / 0.3f).coerceIn(0f, 1f)
        drawCircle(
            color = secondaryColor.copy(alpha = secondaryColor.alpha * 0.9f * tickAlpha),
            radius = accentStroke * 2.1f,
            center = Offset(cx, cy)
        )
    }
}

private fun DrawScope.drawMinimalStrokeO(
    cx: Float,
    cy: Float,
    radius: Float,
    color: Color,
    secondaryColor: Color,
    progress: Float
) {
    val ringR = radius * 0.92f
    val strokeW = radius * 0.18f
    // Sleek open-gap ring (315° max sweep)
    val maxSweep = 315f
    val sweep = maxSweep * progress

    if (sweep > 0.5f) {
        drawArc(
            color = color,
            startAngle = -55f,
            sweepAngle = sweep,
            useCenter = false,
            topLeft = Offset(cx - ringR, cy - ringR),
            size = Size(ringR * 2f, ringR * 2f),
            style = Stroke(width = strokeW, cap = StrokeCap.Round)
        )
    }

    // Floating orbital node nested cleanly inside the open gap
    if (progress > 0.65f) {
        val dotP = ((progress - 0.65f) / 0.35f).coerceIn(0f, 1f)
        val gapAngleRad = ((-77.5) * PI / 180.0).toFloat()
        val dx = cx + cos(gapAngleRad) * ringR
        val dy = cy + sin(gapAngleRad) * ringR
        drawCircle(
            color = color.copy(alpha = color.alpha * dotP),
            radius = strokeW * 0.55f * dotP,
            center = Offset(dx, dy)
        )
        drawCircle(
            color = secondaryColor.copy(alpha = secondaryColor.alpha * 0.45f * dotP),
            radius = ringR * 0.52f,
            center = Offset(cx, cy),
            style = Stroke(width = strokeW * 0.30f)
        )
    }
}

/* ──────────────────────────────────────────────────────────────────────────
 * Winning Line Sweep Ribbon Overlay
 * ────────────────────────────────────────────────────────────────────────── */

/**
 * Draws a glowing, pill-capped animated winning sweep ribbon across the board
 * connecting the first and last cells in [winningLine].
 *
 * Designed to layer directly over the board grid with the exact same bounds.
 */
@Composable
fun WinningLineOverlay(
    winningLine: List<Int>,
    boardSize: Int,
    color: Color,
    progress: Float,
    modifier: Modifier = Modifier
) {
    if (winningLine.size < 2 || boardSize <= 0 || progress <= 0f) {
        return
    }

    val clamped = progress.coerceIn(0f, 1f)

    Canvas(modifier = modifier.fillMaxSize()) {
        if (size.minDimension <= 0f || !size.minDimension.isFinite()) return@Canvas

        val firstIndex = winningLine.first()
        val lastIndex = winningLine.last()

        val cellW = size.width / boardSize.toFloat()
        val cellH = size.height / boardSize.toFloat()
        val minCell = min(cellW, cellH)
        if (minCell <= 0f || !minCell.isFinite()) return@Canvas

        val startRow = firstIndex / boardSize
        val startCol = firstIndex % boardSize
        val endRow = lastIndex / boardSize
        val endCol = lastIndex % boardSize

        val rawStart = Offset(
            x = (startCol + 0.5f) * cellW,
            y = (startRow + 0.5f) * cellH
        )
        val rawEnd = Offset(
            x = (endCol + 0.5f) * cellW,
            y = (endRow + 0.5f) * cellH
        )

        // Extend ends slightly outward so the pill cap frames the outer pieces cleanly
        val dx = rawEnd.x - rawStart.x
        val dy = rawEnd.y - rawStart.y
        val len = kotlin.math.sqrt(dx * dx + dy * dy)
        if (len <= 0.001f || !len.isFinite()) return@Canvas
        val ux = dx / len
        val uy = dy / len
        val overhang = minCell * 0.15f

        val start = Offset(rawStart.x - ux * overhang, rawStart.y - uy * overhang)
        val fullEnd = Offset(rawEnd.x + ux * overhang, rawEnd.y + uy * overhang)
        val currentEnd = Offset(
            x = start.x + (fullEnd.x - start.x) * clamped,
            y = start.y + (fullEnd.y - start.y) * clamped
        )

        val baseWidth = minCell * 0.13f
        if (baseWidth <= 0f) return@Canvas

        // Layer 1: Wide soft translucent ambient bloom
        drawLine(
            color = color.copy(alpha = 0.18f),
            start = start,
            end = currentEnd,
            strokeWidth = baseWidth * 3.4f,
            cap = StrokeCap.Round
        )

        // Layer 2: Focused luminous inner halo
        drawLine(
            color = color.copy(alpha = 0.34f),
            start = start,
            end = currentEnd,
            strokeWidth = baseWidth * 2.0f,
            cap = StrokeCap.Round
        )

        // Layer 3: Vibrant core pill ribbon with smooth sheen gradient
        drawLine(
            brush = Brush.linearGradient(
                colors = listOf(
                    color,
                    color.copy(alpha = 0.94f),
                    Color.White.copy(alpha = 0.88f),
                    color.copy(alpha = 0.94f),
                    color
                ),
                start = start,
                end = fullEnd
            ),
            start = start,
            end = currentEnd,
            strokeWidth = baseWidth,
            cap = StrokeCap.Round
        )

        // Layer 4: Crisp highlight sheen thread
        drawLine(
            color = Color.White.copy(alpha = 0.62f),
            start = start,
            end = currentEnd,
            strokeWidth = baseWidth * 0.28f,
            cap = StrokeCap.Round
        )

        // Layer 5: Luminous traveling tip beacon (outer glow + crisp white core)
        if (clamped < 0.99f) {
            drawCircle(
                color = color.copy(alpha = 0.42f),
                radius = baseWidth * 1.25f,
                center = currentEnd
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.96f),
                radius = baseWidth * 0.66f,
                center = currentEnd
            )
        } else {
            // Subtle settled cap sheen accents framing the winning line
            drawCircle(
                color = Color.White.copy(alpha = 0.65f),
                radius = baseWidth * 0.26f,
                center = start
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.65f),
                radius = baseWidth * 0.26f,
                center = fullEnd
            )
        }
    }
}
