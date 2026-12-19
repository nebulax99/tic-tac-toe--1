package com.rahat.clovergrid.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.dp
import androidx.compose.material3.MaterialTheme
import com.rahat.clovergrid.ui.theme.MotionTokens
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/* ──────────────────────────────────────────────────────────────────────────
 * Bottom Navigation Icons (animated fill / scale / rotation on selected)
 * ────────────────────────────────────────────────────────────────────────── */

/**
 * Animated Play tab icon representing a sleek 2x2 clover/grid board mark.
 * Smoothly tilts and fills when [selected] is true.
 */
@Composable
fun PlayIcon(
    selected: Boolean,
    modifier: Modifier = Modifier.size(24.dp),
    tint: Color = MaterialTheme.colorScheme.onSurface
) {
    val fillFraction by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = MotionTokens.fastEffectsSpec(),
        label = "playIconFill"
    )
    val iconScale by animateFloatAsState(
        targetValue = if (selected) 1.08f else 1f,
        animationSpec = MotionTokens.fastSpatialSpec(),
        label = "playIconScale"
    )
    val tilt by animateFloatAsState(
        targetValue = if (selected) 6f else 0f,
        animationSpec = MotionTokens.defaultSpatialSpec(),
        label = "playIconTilt"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val s = size.minDimension
        if (s <= 0f || !s.isFinite()) return@Canvas
        val cx = w * 0.5f
        val cy = h * 0.5f
        val strokeW = s * 0.085f
        val pad = s * 0.16f
        val gap = s * 0.10f
        val cell = (s - pad * 2f - gap) * 0.5f
        val corner = CornerRadius(cell * 0.36f, cell * 0.36f)

        scale(iconScale, pivot = Offset(cx, cy)) {
            rotate(tilt, pivot = Offset(cx, cy)) {
                val offsets = arrayOf(
                    Offset(pad, pad),
                    Offset(pad + cell + gap, pad),
                    Offset(pad, pad + cell + gap),
                    Offset(pad + cell + gap, pad + cell + gap)
                )
                offsets.forEachIndexed { idx, topLeft ->
                    val shouldFill = idx == 0 || idx == 3 || fillFraction > 0.3f
                    if (shouldFill && fillFraction > 0.02f) {
                        drawRoundRect(
                            color = tint.copy(alpha = ((if (idx == 0 || idx == 3) 0.95f else 0.35f) * fillFraction).coerceIn(0f, 1f)),
                            topLeft = topLeft,
                            size = Size(cell, cell),
                            cornerRadius = corner
                        )
                    }
                    drawRoundRect(
                        color = tint,
                        topLeft = topLeft,
                        size = Size(cell, cell),
                        cornerRadius = corner,
                        style = Stroke(width = strokeW, join = StrokeJoin.Round)
                    )
                }
            }
        }
    }
}

/**
 * Animated Stats tab icon with three rounded ascending bar columns that
 * spring upward and fill when [selected] is true.
 */
@Composable
fun StatsIcon(
    selected: Boolean,
    modifier: Modifier = Modifier.size(24.dp),
    tint: Color = MaterialTheme.colorScheme.onSurface
) {
    val active by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = MotionTokens.defaultSpatialSpec(),
        label = "statsIconActive"
    )

    Canvas(modifier = modifier) {
        val s = size.minDimension
        if (s <= 0f || !s.isFinite()) return@Canvas
        val strokeW = s * 0.085f
        val barW = s * 0.18f
        val gap = s * 0.09f
        val totalW = barW * 3f + gap * 2f
        val startX = (size.width - totalW) * 0.5f
        val baseY = size.height * 0.84f
        val corner = CornerRadius(barW * 0.42f, barW * 0.42f)

        val heights = floatArrayOf(
            s * (0.34f + 0.08f * active),
            s * (0.56f + 0.12f * active),
            s * (0.44f + 0.06f * active)
        )

        for (i in 0..2) {
            val left = startX + i * (barW + gap)
            val h = heights[i]
            val topLeft = Offset(left, baseY - h)
            val barSize = Size(barW, h)

            if (active > 0.02f) {
                drawRoundRect(
                    color = tint.copy(alpha = ((if (i == 1) 0.95f else 0.6f) * active).coerceIn(0f, 1f)),
                    topLeft = topLeft,
                    size = barSize,
                    cornerRadius = corner
                )
            }
            drawRoundRect(
                color = tint,
                topLeft = topLeft,
                size = barSize,
                cornerRadius = corner,
                style = Stroke(width = strokeW, join = StrokeJoin.Round)
            )
        }
    }
}

/**
 * Animated Themes tab icon rendered as a painter's palette with pigment dots.
 * Gently rotates and illuminates the swatches when [selected] is true.
 */
@Composable
fun ThemesIcon(
    selected: Boolean,
    modifier: Modifier = Modifier.size(24.dp),
    tint: Color = MaterialTheme.colorScheme.onSurface
) {
    val rotation by animateFloatAsState(
        targetValue = if (selected) -14f else 0f,
        animationSpec = MotionTokens.defaultSpatialSpec(),
        label = "themesRotation"
    )
    val fillAlpha by animateFloatAsState(
        targetValue = if (selected) 0.22f else 0f,
        animationSpec = MotionTokens.fastEffectsSpec(),
        label = "themesFill"
    )
    val path = remember { Path() }

    Canvas(modifier = modifier) {
        val s = size.minDimension
        if (s <= 0f || !s.isFinite()) return@Canvas
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f
        val r = s * 0.37f
        val strokeW = s * 0.085f

        path.reset()
        path.moveTo(cx, cy - r)
        path.cubicTo(cx + r * 1.15f, cy - r, cx + r * 1.15f, cy + r * 0.45f, cx + r * 0.32f, cy + r * 0.52f)
        path.cubicTo(cx + r * 0.05f, cy + r * 0.55f, cx + r * 0.16f, cy + r, cx - r * 0.22f, cy + r)
        path.cubicTo(cx - r * 1.15f, cy + r, cx - r * 1.15f, cy - r, cx, cy - r)
        path.close()

        rotate(rotation, pivot = Offset(cx, cy)) {
            if (fillAlpha > 0.01f) {
                drawPath(path = path, color = tint.copy(alpha = fillAlpha.coerceIn(0f, 1f)))
            }
            drawPath(
                path = path,
                color = tint,
                style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            // Three pigment swatch dots
            val dotR = s * 0.068f
            drawCircle(tint, radius = dotR, center = Offset(cx - r * 0.42f, cy - r * 0.16f))
            drawCircle(tint, radius = dotR, center = Offset(cx - r * 0.10f, cy - r * 0.48f))
            drawCircle(tint, radius = dotR, center = Offset(cx + r * 0.38f, cy - r * 0.24f))
        }
    }
}

/**
 * Animated Settings tab icon rendered as a smooth 6-tooth rounded gear that
 * rotates 30° and fills its center hub when [selected] is true.
 */
@Composable
fun SettingsIcon(
    selected: Boolean,
    modifier: Modifier = Modifier.size(24.dp),
    tint: Color = MaterialTheme.colorScheme.onSurface
) {
    val rotation by animateFloatAsState(
        targetValue = if (selected) 30f else 0f,
        animationSpec = MotionTokens.defaultSpatialSpec(),
        label = "settingsRotation"
    )
    val fillAlpha by animateFloatAsState(
        targetValue = if (selected) 0.22f else 0f,
        animationSpec = MotionTokens.fastEffectsSpec(),
        label = "settingsFill"
    )
    val gearPath = remember { Path() }

    Canvas(modifier = modifier) {
        val s = size.minDimension
        if (s <= 0f || !s.isFinite()) return@Canvas
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f
        val strokeW = s * 0.085f

        buildScallopedPath(
            cx = cx,
            cy = cy,
            outerRadius = s * 0.39f,
            lobes = 6,
            depth = 0.22f,
            rotationRadians = 0f,
            target = gearPath
        )

        rotate(rotation, pivot = Offset(cx, cy)) {
            if (fillAlpha > 0.01f) {
                drawPath(path = gearPath, color = tint.copy(alpha = fillAlpha.coerceIn(0f, 1f)))
            }
            drawPath(
                path = gearPath,
                color = tint,
                style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            drawCircle(
                color = tint,
                radius = s * 0.135f,
                center = Offset(cx, cy),
                style = Stroke(width = strokeW)
            )
        }
    }
}

/* ──────────────────────────────────────────────────────────────────────────
 * Action & Utility Vector Icons (pure Canvas, zero material-icons-extended)
 * ────────────────────────────────────────────────────────────────────────── */

/** Curved left-pointing undo arrow. */
@Composable
fun UndoIcon(
    modifier: Modifier = Modifier.size(24.dp),
    tint: Color = MaterialTheme.colorScheme.onSurface
) {
    val path = remember { Path() }
    Canvas(modifier = modifier) {
        val s = size.minDimension
        val strokeW = s * 0.09f
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f

        path.reset()
        path.moveTo(cx - s * 0.24f, cy - s * 0.12f)
        path.cubicTo(
            cx - s * 0.04f, cy - s * 0.30f,
            cx + s * 0.30f, cy - s * 0.22f,
            cx + s * 0.30f, cy + s * 0.06f
        )
        path.cubicTo(
            cx + s * 0.30f, cy + s * 0.24f,
            cx + s * 0.14f, cy + s * 0.32f,
            cx - s * 0.04f, cy + s * 0.32f
        )
        drawPath(path, tint, style = Stroke(strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round))

        // Arrowhead
        val tip = Offset(cx - s * 0.28f, cy - s * 0.10f)
        drawLine(tint, tip, Offset(tip.x + s * 0.04f, tip.y - s * 0.18f), strokeW, StrokeCap.Round)
        drawLine(tint, tip, Offset(tip.x + s * 0.18f, tip.y + s * 0.03f), strokeW, StrokeCap.Round)
    }
}

/** Curved right-pointing redo arrow. */
@Composable
fun RedoIcon(
    modifier: Modifier = Modifier.size(24.dp),
    tint: Color = MaterialTheme.colorScheme.onSurface
) {
    val path = remember { Path() }
    Canvas(modifier = modifier) {
        val s = size.minDimension
        val strokeW = s * 0.09f
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f

        path.reset()
        path.moveTo(cx + s * 0.24f, cy - s * 0.12f)
        path.cubicTo(
            cx + s * 0.04f, cy - s * 0.30f,
            cx - s * 0.30f, cy - s * 0.22f,
            cx - s * 0.30f, cy + s * 0.06f
        )
        path.cubicTo(
            cx - s * 0.30f, cy + s * 0.24f,
            cx - s * 0.14f, cy + s * 0.32f,
            cx + s * 0.04f, cy + s * 0.32f
        )
        drawPath(path, tint, style = Stroke(strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round))

        val tip = Offset(cx + s * 0.28f, cy - s * 0.10f)
        drawLine(tint, tip, Offset(tip.x - s * 0.04f, tip.y - s * 0.18f), strokeW, StrokeCap.Round)
        drawLine(tint, tip, Offset(tip.x - s * 0.18f, tip.y + s * 0.03f), strokeW, StrokeCap.Round)
    }
}

/** Circular reset arrow icon. */
@Composable
fun ResetIcon(
    modifier: Modifier = Modifier.size(24.dp),
    tint: Color = MaterialTheme.colorScheme.onSurface
) {
    Canvas(modifier = modifier) {
        val s = size.minDimension
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f
        val r = s * 0.31f
        val strokeW = s * 0.09f

        drawArc(
            color = tint,
            startAngle = -35f,
            sweepAngle = 290f,
            useCenter = false,
            topLeft = Offset(cx - r, cy - r),
            size = Size(r * 2f, r * 2f),
            style = Stroke(width = strokeW, cap = StrokeCap.Round)
        )
        val tipAngle = (-35.0 * PI / 180.0).toFloat()
        val tip = Offset(cx + cos(tipAngle) * r, cy + sin(tipAngle) * r)
        drawLine(tint, tip, Offset(tip.x + s * 0.02f, tip.y - s * 0.16f), strokeW, StrokeCap.Round)
        drawLine(tint, tip, Offset(tip.x - s * 0.15f, tip.y - s * 0.01f), strokeW, StrokeCap.Round)
    }
}

/** Friendly rounded hint lightbulb icon with glowing base ticks. */
@Composable
fun HintBulbIcon(
    modifier: Modifier = Modifier.size(24.dp),
    tint: Color = MaterialTheme.colorScheme.onSurface
) {
    val path = remember { Path() }
    Canvas(modifier = modifier) {
        val s = size.minDimension
        val cx = size.width * 0.5f
        val cy = size.height * 0.44f
        val r = s * 0.25f
        val strokeW = s * 0.085f

        path.reset()
        path.moveTo(cx - r * 0.55f, cy + r * 0.88f)
        path.cubicTo(cx - r * 1.18f, cy + r * 0.32f, cx - r * 1.15f, cy - r * 1.05f, cx, cy - r * 1.05f)
        path.cubicTo(cx + r * 1.15f, cy - r * 1.05f, cx + r * 1.18f, cy + r * 0.32f, cx + r * 0.55f, cy + r * 0.88f)
        path.close()
        drawPath(path, tint, style = Stroke(strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round))

        // Base lines
        drawLine(
            tint,
            Offset(cx - s * 0.11f, cy + r * 1.16f),
            Offset(cx + s * 0.11f, cy + r * 1.16f),
            strokeW,
            StrokeCap.Round
        )
        drawLine(
            tint,
            Offset(cx - s * 0.07f, cy + r * 1.46f),
            Offset(cx + s * 0.07f, cy + r * 1.46f),
            strokeW,
            StrokeCap.Round
        )
        // Small inner glow dot
        drawCircle(tint.copy(alpha = 0.7f), radius = s * 0.05f, center = Offset(cx, cy - r * 0.15f))
    }
}

/** Sound enabled speaker icon with two soft acoustic waves. */
@Composable
fun SoundOnIcon(
    modifier: Modifier = Modifier.size(24.dp),
    tint: Color = MaterialTheme.colorScheme.onSurface
) {
    val speaker = remember { Path() }
    Canvas(modifier = modifier) {
        val s = size.minDimension
        val cy = size.height * 0.5f
        val strokeW = s * 0.085f
        val left = size.width * 0.18f

        speaker.reset()
        speaker.moveTo(left, cy - s * 0.12f)
        speaker.lineTo(left + s * 0.14f, cy - s * 0.12f)
        speaker.lineTo(left + s * 0.32f, cy - s * 0.28f)
        speaker.lineTo(left + s * 0.32f, cy + s * 0.28f)
        speaker.lineTo(left + s * 0.14f, cy + s * 0.12f)
        speaker.lineTo(left, cy + s * 0.12f)
        speaker.close()
        drawPath(speaker, tint, style = Stroke(strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round))

        val waveCenterX = left + s * 0.32f
        val r1 = s * 0.15f
        val r2 = s * 0.28f
        drawArc(
            tint,
            startAngle = -52f,
            sweepAngle = 104f,
            useCenter = false,
            topLeft = Offset(waveCenterX - r1, cy - r1),
            size = Size(r1 * 2f, r1 * 2f),
            style = Stroke(strokeW, cap = StrokeCap.Round)
        )
        drawArc(
            tint,
            startAngle = -55f,
            sweepAngle = 110f,
            useCenter = false,
            topLeft = Offset(waveCenterX - r2, cy - r2),
            size = Size(r2 * 2f, r2 * 2f),
            style = Stroke(strokeW, cap = StrokeCap.Round)
        )
    }
}

/** Muted speaker icon with crisp diagonal slash. */
@Composable
fun SoundOffIcon(
    modifier: Modifier = Modifier.size(24.dp),
    tint: Color = MaterialTheme.colorScheme.onSurface
) {
    val speaker = remember { Path() }
    Canvas(modifier = modifier) {
        val s = size.minDimension
        val cy = size.height * 0.5f
        val strokeW = s * 0.085f
        val left = size.width * 0.18f

        speaker.reset()
        speaker.moveTo(left, cy - s * 0.12f)
        speaker.lineTo(left + s * 0.14f, cy - s * 0.12f)
        speaker.lineTo(left + s * 0.32f, cy - s * 0.28f)
        speaker.lineTo(left + s * 0.32f, cy + s * 0.28f)
        speaker.lineTo(left + s * 0.14f, cy + s * 0.12f)
        speaker.lineTo(left, cy + s * 0.12f)
        speaker.close()
        drawPath(speaker, tint, style = Stroke(strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round))

        val xCenter = size.width * 0.72f
        val d = s * 0.11f
        drawLine(tint, Offset(xCenter - d, cy - d), Offset(xCenter + d, cy + d), strokeW, StrokeCap.Round)
        drawLine(tint, Offset(xCenter + d, cy - d), Offset(xCenter - d, cy + d), strokeW, StrokeCap.Round)
    }
}

/** Phone haptics vibration icon. */
@Composable
fun HapticsIcon(
    modifier: Modifier = Modifier.size(24.dp),
    tint: Color = MaterialTheme.colorScheme.onSurface
) {
    Canvas(modifier = modifier) {
        val s = size.minDimension
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f
        val strokeW = s * 0.08f
        val phoneW = s * 0.32f
        val phoneH = s * 0.58f

        drawRoundRect(
            color = tint,
            topLeft = Offset(cx - phoneW * 0.5f, cy - phoneH * 0.5f),
            size = Size(phoneW, phoneH),
            cornerRadius = CornerRadius(s * 0.07f, s * 0.07f),
            style = Stroke(strokeW, join = StrokeJoin.Round)
        )
        // Side vibration ticks
        drawLine(tint, Offset(cx - phoneW * 0.85f, cy - s * 0.14f), Offset(cx - phoneW * 0.85f, cy + s * 0.14f), strokeW, StrokeCap.Round)
        drawLine(tint, Offset(cx + phoneW * 0.85f, cy - s * 0.14f), Offset(cx + phoneW * 0.85f, cy + s * 0.14f), strokeW, StrokeCap.Round)
        drawLine(tint, Offset(cx - phoneW * 1.15f, cy - s * 0.07f), Offset(cx - phoneW * 1.15f, cy + s * 0.07f), strokeW, StrokeCap.Round)
        drawLine(tint, Offset(cx + phoneW * 1.15f, cy - s * 0.07f), Offset(cx + phoneW * 1.15f, cy + s * 0.07f), strokeW, StrokeCap.Round)
    }
}

/** Standalone painter's palette utility icon. */
@Composable
fun PaletteIcon(
    modifier: Modifier = Modifier.size(24.dp),
    tint: Color = MaterialTheme.colorScheme.onSurface
) {
    ThemesIcon(selected = false, modifier = modifier, tint = tint)
}

/** Expressive rounded trophy cup icon. */
@Composable
fun TrophyIcon(
    modifier: Modifier = Modifier.size(24.dp),
    tint: Color = MaterialTheme.colorScheme.onSurface
) {
    val cup = remember { Path() }
    Canvas(modifier = modifier) {
        val s = size.minDimension
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f
        val strokeW = s * 0.085f

        cup.reset()
        cup.moveTo(cx - s * 0.22f, cy - s * 0.30f)
        cup.lineTo(cx + s * 0.22f, cy - s * 0.30f)
        cup.cubicTo(cx + s * 0.22f, cy + s * 0.04f, cx + s * 0.12f, cy + s * 0.14f, cx, cy + s * 0.14f)
        cup.cubicTo(cx - s * 0.12f, cy + s * 0.14f, cx - s * 0.22f, cy + s * 0.04f, cx - s * 0.22f, cy - s * 0.30f)
        cup.close()
        drawPath(cup, tint, style = Stroke(strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round))

        // Side handles
        drawArc(
            tint, 90f, 180f, false,
            Offset(cx - s * 0.36f, cy - s * 0.22f), Size(s * 0.24f, s * 0.24f),
            style = Stroke(strokeW * 0.85f, cap = StrokeCap.Round)
        )
        drawArc(
            tint, -90f, 180f, false,
            Offset(cx + s * 0.12f, cy - s * 0.22f), Size(s * 0.24f, s * 0.24f),
            style = Stroke(strokeW * 0.85f, cap = StrokeCap.Round)
        )

        // Stem and pedestal base
        drawLine(tint, Offset(cx, cy + s * 0.14f), Offset(cx, cy + s * 0.30f), strokeW, StrokeCap.Round)
        drawLine(tint, Offset(cx - s * 0.18f, cy + s * 0.32f), Offset(cx + s * 0.18f, cy + s * 0.32f), strokeW, StrokeCap.Round)
    }
}

/** Clean back navigation arrow. */
@Composable
fun BackArrowIcon(
    modifier: Modifier = Modifier.size(24.dp),
    tint: Color = MaterialTheme.colorScheme.onSurface
) {
    Canvas(modifier = modifier) {
        val s = size.minDimension
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f
        val strokeW = s * 0.09f

        drawLine(tint, Offset(cx - s * 0.26f, cy), Offset(cx + s * 0.28f, cy), strokeW, StrokeCap.Round)
        drawLine(tint, Offset(cx - s * 0.26f, cy), Offset(cx - s * 0.03f, cy - s * 0.23f), strokeW, StrokeCap.Round)
        drawLine(tint, Offset(cx - s * 0.26f, cy), Offset(cx - s * 0.03f, cy + s * 0.23f), strokeW, StrokeCap.Round)
    }
}

/** Subtle right-facing chevron for list rows. */
@Composable
fun ChevronRightIcon(
    modifier: Modifier = Modifier.size(20.dp),
    tint: Color = MaterialTheme.colorScheme.onSurfaceVariant
) {
    Canvas(modifier = modifier) {
        val s = size.minDimension
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f
        val strokeW = s * 0.10f

        drawLine(tint, Offset(cx - s * 0.10f, cy - s * 0.22f), Offset(cx + s * 0.13f, cy), strokeW, StrokeCap.Round)
        drawLine(tint, Offset(cx + s * 0.13f, cy), Offset(cx - s * 0.10f, cy + s * 0.22f), strokeW, StrokeCap.Round)
    }
}

/** Checkmark inside a rounded circle. */
@Composable
fun CheckCircleIcon(
    modifier: Modifier = Modifier.size(24.dp),
    tint: Color = MaterialTheme.colorScheme.primary
) {
    val check = remember { Path() }
    Canvas(modifier = modifier) {
        val s = size.minDimension
        if (s <= 0f || !s.isFinite()) return@Canvas
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f
        val r = s * 0.37f
        val strokeW = s * 0.085f

        drawCircle(tint.copy(alpha = 0.16f), radius = r, center = Offset(cx, cy))
        drawCircle(tint, radius = r, center = Offset(cx, cy), style = Stroke(strokeW))

        check.reset()
        check.moveTo(cx - r * 0.42f, cy + r * 0.02f)
        check.lineTo(cx - r * 0.10f, cy + r * 0.34f)
        check.lineTo(cx + r * 0.44f, cy - r * 0.28f)
        drawPath(check, tint, style = Stroke(strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

/** Clean rounded close X icon. */
@Composable
fun CloseIcon(
    modifier: Modifier = Modifier.size(24.dp),
    tint: Color = MaterialTheme.colorScheme.onSurface
) {
    Canvas(modifier = modifier) {
        val s = size.minDimension
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f
        val d = s * 0.24f
        val strokeW = s * 0.09f

        drawLine(tint, Offset(cx - d, cy - d), Offset(cx + d, cy + d), strokeW, StrokeCap.Round)
        drawLine(tint, Offset(cx + d, cy - d), Offset(cx - d, cy + d), strokeW, StrokeCap.Round)
    }
}

/** Replay icon combining a rounded arc arrow and tiny play center cue. */
@Composable
fun ReplayIcon(
    modifier: Modifier = Modifier.size(24.dp),
    tint: Color = MaterialTheme.colorScheme.onSurface
) {
    val tri = remember { Path() }
    Canvas(modifier = modifier) {
        val s = size.minDimension
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f
        val r = s * 0.32f
        val strokeW = s * 0.085f

        drawArc(
            tint,
            startAngle = -140f,
            sweepAngle = 290f,
            useCenter = false,
            topLeft = Offset(cx - r, cy - r),
            size = Size(r * 2f, r * 2f),
            style = Stroke(strokeW, cap = StrokeCap.Round)
        )
        // Small centered play triangle
        tri.reset()
        tri.moveTo(cx - s * 0.07f, cy - s * 0.11f)
        tri.lineTo(cx + s * 0.12f, cy)
        tri.lineTo(cx - s * 0.07f, cy + s * 0.11f)
        tri.close()
        drawPath(tri, tint)
    }
}

/** Four-point expressive sparkle icon. */
@Composable
fun SparkleIcon(
    modifier: Modifier = Modifier.size(24.dp),
    tint: Color = MaterialTheme.colorScheme.primary
) {
    val star = remember { Path() }
    Canvas(modifier = modifier) {
        val s = size.minDimension
        val cx = size.width * 0.48f
        val cy = size.height * 0.52f
        val outer = s * 0.34f
        val inner = s * 0.11f

        star.reset()
        star.moveTo(cx, cy - outer)
        star.quadraticTo(cx + inner * 0.5f, cy - inner * 0.5f, cx + outer, cy)
        star.quadraticTo(cx + inner * 0.5f, cy + inner * 0.5f, cx, cy + outer)
        star.quadraticTo(cx - inner * 0.5f, cy + inner * 0.5f, cx - outer, cy)
        star.quadraticTo(cx - inner * 0.5f, cy - inner * 0.5f, cx, cy - outer)
        star.close()
        drawPath(star, tint)

        // Companion accent sparkle dot
        drawCircle(tint.copy(alpha = 0.72f), radius = s * 0.065f, center = Offset(cx + s * 0.27f, cy - s * 0.28f))
    }
}

/** Minimal rounded trash bin icon. */
@Composable
fun TrashIcon(
    modifier: Modifier = Modifier.size(24.dp),
    tint: Color = MaterialTheme.colorScheme.onSurface
) {
    Canvas(modifier = modifier) {
        val s = size.minDimension
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f
        val strokeW = s * 0.085f

        // Lid and handle
        drawLine(tint, Offset(cx - s * 0.28f, cy - s * 0.18f), Offset(cx + s * 0.28f, cy - s * 0.18f), strokeW, StrokeCap.Round)
        drawLine(tint, Offset(cx - s * 0.10f, cy - s * 0.30f), Offset(cx + s * 0.10f, cy - s * 0.30f), strokeW, StrokeCap.Round)

        // Bin body
        drawRoundRect(
            color = tint,
            topLeft = Offset(cx - s * 0.20f, cy - s * 0.10f),
            size = Size(s * 0.40f, s * 0.42f),
            cornerRadius = CornerRadius(s * 0.06f, s * 0.06f),
            style = Stroke(strokeW, join = StrokeJoin.Round)
        )
        // Inner vertical slats
        drawLine(tint, Offset(cx - s * 0.07f, cy + s * 0.02f), Offset(cx - s * 0.07f, cy + s * 0.21f), strokeW * 0.7f, StrokeCap.Round)
        drawLine(tint, Offset(cx + s * 0.07f, cy + s * 0.02f), Offset(cx + s * 0.07f, cy + s * 0.21f), strokeW * 0.7f, StrokeCap.Round)
    }
}

/** Rounded info circle icon. */
@Composable
fun InfoIcon(
    modifier: Modifier = Modifier.size(24.dp),
    tint: Color = MaterialTheme.colorScheme.onSurface
) {
    Canvas(modifier = modifier) {
        val s = size.minDimension
        if (s <= 0f || !s.isFinite()) return@Canvas
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f
        val r = s * 0.37f
        val strokeW = s * 0.085f

        drawCircle(tint, radius = r, center = Offset(cx, cy), style = Stroke(strokeW))
        drawCircle(tint, radius = s * 0.052f, center = Offset(cx, cy - r * 0.42f))
        drawLine(tint, Offset(cx, cy - r * 0.05f), Offset(cx, cy + r * 0.46f), strokeW, StrokeCap.Round)
    }
}

/** Globe language icon with meridian ellipse and equator line. */
@Composable
fun LanguageIcon(
    modifier: Modifier = Modifier.size(24.dp),
    tint: Color = MaterialTheme.colorScheme.onSurface
) {
    Canvas(modifier = modifier) {
        val s = size.minDimension
        if (s <= 0f || !s.isFinite()) return@Canvas
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f
        val r = s * 0.37f
        val strokeW = s * 0.08f

        drawCircle(tint, radius = r, center = Offset(cx, cy), style = Stroke(strokeW))
        drawOval(
            tint,
            topLeft = Offset(cx - r * 0.48f, cy - r),
            size = Size(r * 0.96f, r * 2f),
            style = Stroke(strokeW * 0.85f)
        )
        drawLine(tint, Offset(cx - r, cy), Offset(cx + r, cy), strokeW * 0.85f, StrokeCap.Round)
    }
}
