package com.rahat.clovergrid.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.rahat.clovergrid.data.AppTab
import com.rahat.clovergrid.ui.theme.LocalCloverDarkTheme
import com.rahat.clovergrid.ui.theme.LocalExpressivePalette
import com.rahat.clovergrid.ui.theme.MotionTokens
import com.rahat.clovergrid.ui.theme.expressivePress
import kotlin.math.roundToInt

/* ──────────────────────────────────────────────────────────────────────────
 * 1. ConnectedButtonGroup (Segmented pill toggle with sliding indicator)
 * ────────────────────────────────────────────────────────────────────────── */

/**
 * Material 3 Expressive segmented pill toggle with an animated sliding active
 * pill indicator and optical corner nesting. Ideal for mode toggles
 * (`You vs AI` / `2 Players`) and difficulty selectors.
 */
@Composable
fun <T> ConnectedButtonGroup(
    options: List<T>,
    selectedOption: T,
    onOptionSelected: (T) -> Unit,
    labelProvider: (T) -> String,
    modifier: Modifier = Modifier,
    containerColor: Color = LocalExpressivePalette.current.resolvedSurfaceHigh(LocalCloverDarkTheme.current),
    selectedPillColor: Color = LocalExpressivePalette.current.resolvedSurfaceLowest(LocalCloverDarkTheme.current),
    selectedTextColor: Color = MaterialTheme.colorScheme.primary,
    unselectedTextColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    height: Dp = 46.dp,
    innerPadding: Dp = 4.dp
) {
    if (options.isEmpty()) return

    val palette = LocalExpressivePalette.current
    val isDark = LocalCloverDarkTheme.current
    val haptics = LocalHapticFeedback.current
    val selectedIndex = options.indexOf(selectedOption).coerceAtLeast(0)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(height.coerceAtLeast(0.dp))
            .clip(CircleShape)
            .background(containerColor)
            .border(
                1.dp,
                palette.resolvedOutlineHairline(isDark).copy(alpha = if (isDark) 0.50f else 0.55f),
                CircleShape
            )
            .padding(innerPadding.coerceAtLeast(0.dp))
    ) {
        val segmentWidth = (maxWidth / options.size.toFloat()).coerceAtLeast(0.dp)
        val indicatorOffset by animateDpAsState(
            targetValue = segmentWidth * selectedIndex.toFloat(),
            animationSpec = MotionTokens.defaultSpatialSpec(),
            label = "segmentIndicatorOffset"
        )

        // Sliding pill highlight
        Box(
            modifier = Modifier
                .offset(x = indicatorOffset)
                .width(segmentWidth)
                .fillMaxHeight()
                .shadow(
                    elevation = if (isDark) 1.dp else 2.dp,
                    shape = CircleShape,
                    ambientColor = MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.18f else 0.14f),
                    spotColor = MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.22f else 0.18f)
                )
                .clip(CircleShape)
                .background(selectedPillColor)
        )

        // Foreground option labels
        Row(modifier = Modifier.fillMaxSize()) {
            options.forEach { option ->
                val isSelected = option == selectedOption
                val textColor by animateColorAsState(
                    targetValue = if (isSelected) selectedTextColor else unselectedTextColor,
                    animationSpec = MotionTokens.fastEffectsSpec(),
                    label = "segmentTextColor"
                )
                val interactionSource = remember { MutableInteractionSource() }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .expressivePress(interactionSource = interactionSource, pressedScale = 0.96f)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            role = Role.RadioButton
                        ) {
                            if (!isSelected) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onOptionSelected(option)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = labelProvider(option),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                        ),
                        color = textColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/* ──────────────────────────────────────────────────────────────────────────
 * 2. ExpressiveFloatingToolbar (Game controls + Primary Pill CTA)
 * ────────────────────────────────────────────────────────────────────────── */

/**
 * Floating pill-shaped game toolbar housing crisp vector icon actions
 * (Undo, Hint, Reset, Theme, Sound) beside a prominent primary pill CTA
 * (**New Round** / **Play Again**).
 */
@Composable
fun ExpressiveFloatingToolbar(
    primaryCtaLabel: String,
    onPrimaryCtaClick: () -> Unit,
    onUndoClick: () -> Unit,
    onHintClick: () -> Unit,
    onResetClick: () -> Unit,
    onThemeClick: () -> Unit,
    onSoundToggleClick: () -> Unit,
    modifier: Modifier = Modifier,
    canUndo: Boolean = true,
    canHint: Boolean = true,
    soundEnabled: Boolean = true
) {
    val palette = LocalExpressivePalette.current
    val isDark = LocalCloverDarkTheme.current
    val haptics = LocalHapticFeedback.current

    Surface(
        modifier = modifier
            .shadow(
                elevation = if (isDark) 8.dp else 10.dp,
                shape = CircleShape,
                ambientColor = MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.18f else 0.14f),
                spotColor = MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.28f else 0.22f)
            ),
        shape = CircleShape,
        color = palette.resolvedSurfaceLowest(isDark).copy(alpha = 0.96f),
        border = BorderStroke(
            1.dp,
            palette.resolvedOutlineHairline(isDark).copy(alpha = if (isDark) 0.55f else 0.7f)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            ToolbarIconButton(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onUndoClick()
                },
                enabled = canUndo
            ) { tint ->
                UndoIcon(modifier = Modifier.size(20.dp), tint = tint)
            }

            ToolbarIconButton(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onHintClick()
                },
                enabled = canHint
            ) { tint ->
                HintBulbIcon(modifier = Modifier.size(20.dp), tint = tint)
            }

            ToolbarIconButton(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onResetClick()
                }
            ) { tint ->
                ResetIcon(modifier = Modifier.size(20.dp), tint = tint)
            }

            ToolbarIconButton(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onThemeClick()
                }
            ) { tint ->
                PaletteIcon(modifier = Modifier.size(20.dp), tint = tint)
            }

            ToolbarIconButton(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSoundToggleClick()
                }
            ) { tint ->
                if (soundEnabled) {
                    SoundOnIcon(modifier = Modifier.size(20.dp), tint = tint)
                } else {
                    SoundOffIcon(modifier = Modifier.size(20.dp), tint = tint.copy(alpha = 0.65f))
                }
            }

            Spacer(modifier = Modifier.width(4.dp))

            val ctaInteraction = remember { MutableInteractionSource() }
            Button(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onPrimaryCtaClick()
                },
                modifier = Modifier
                    .height(42.dp)
                    .expressivePress(interactionSource = ctaInteraction, pressedScale = 0.94f),
                interactionSource = ctaInteraction,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 0.dp)
            ) {
                Text(
                    text = primaryCtaLabel,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ToolbarIconButton(
    onClick: () -> Unit,
    enabled: Boolean = true,
    content: @Composable (tint: Color) -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val tint = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.36f)

    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .expressivePress(interactionSource = interactionSource, pressedScale = 0.90f)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        content(tint)
    }
}

/* ──────────────────────────────────────────────────────────────────────────
 * 3. ExpressivePillNavBar (Draggable & clickable floating bottom pill bar)
 * ────────────────────────────────────────────────────────────────────────── */

/**
 * Apple/Pixel-inspired floating pill bottom navigation bar with a spring-sliding
 * active pill highlight across [AppTab.PLAY], [AppTab.STATS], [AppTab.THEMES],
 * and [AppTab.SETTINGS].
 *
 * Supports both tap selection and smooth horizontal drag scrubbing.
 */
@Composable
fun ExpressivePillNavBar(
    selectedTab: AppTab,
    onTabSelected: (AppTab) -> Unit,
    modifier: Modifier = Modifier,
    tabs: List<AppTab> = AppTab.entries,
    labelProvider: (AppTab) -> String = { tab ->
        when (tab) {
            AppTab.PLAY -> "Play"
            AppTab.STATS -> "Stats"
            AppTab.THEMES -> "Themes"
            AppTab.SETTINGS -> "Settings"
        }
    }
) {
    val palette = LocalExpressivePalette.current
    val isDark = LocalCloverDarkTheme.current
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current

    if (tabs.isEmpty()) return
    val selectedIndex = tabs.indexOf(selectedTab).coerceAtLeast(0)
    var isDragging by remember { mutableIntStateOf(0) }
    var dragFraction by remember { mutableFloatStateOf(selectedIndex.toFloat()) }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = if (isDark) 10.dp else 14.dp,
                shape = CircleShape,
                ambientColor = MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.20f else 0.16f),
                spotColor = MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.28f else 0.24f)
            ),
        shape = CircleShape,
        color = palette.resolvedNavContainer(isDark).copy(alpha = 0.96f),
        border = BorderStroke(
            1.dp,
            palette.resolvedOutlineHairline(isDark).copy(alpha = if (isDark) 0.55f else 0.65f)
        )
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(66.dp)
                .padding(5.dp)
                .pointerInput(tabs.size, selectedIndex) {
                    val slotWidthPx = size.width / tabs.size.toFloat()
                    if (slotWidthPx <= 0f || slotWidthPx.isNaN()) return@pointerInput
                    var currentDragX = 0f

                    detectHorizontalDragGestures(
                        onDragStart = { startOffset ->
                            isDragging = 1
                            currentDragX = startOffset.x
                            val raw = currentDragX / slotWidthPx - 0.5f
                            val target = if (raw.isNaN()) {
                                selectedIndex.toFloat()
                            } else {
                                raw.coerceIn(0f, (tabs.size - 1).toFloat())
                            }
                            dragFraction = target
                        },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            currentDragX += dragAmount
                            val raw = currentDragX / slotWidthPx - 0.5f
                            val target = if (raw.isNaN()) {
                                dragFraction
                            } else {
                                raw.coerceIn(0f, (tabs.size - 1).toFloat())
                            }
                            val prevRounded = dragFraction.roundToInt()
                            val nextRounded = target.roundToInt()
                            if (nextRounded != prevRounded) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            dragFraction = target
                        },
                        onDragEnd = {
                            val safeFraction = if (dragFraction.isNaN()) selectedIndex.toFloat() else dragFraction
                            val snapped = safeFraction.roundToInt().coerceIn(0, tabs.lastIndex)
                            isDragging = 0
                            if (snapped != selectedIndex) {
                                onTabSelected(tabs[snapped])
                            }
                        },
                        onDragCancel = {
                            isDragging = 0
                            dragFraction = selectedIndex.toFloat()
                        }
                    )
                }
        ) {
            val slotWidthDp = (maxWidth / tabs.size.toFloat()).coerceAtLeast(0.dp)
            val safeDragFraction = if (dragFraction.isNaN()) {
                selectedIndex.toFloat()
            } else {
                dragFraction.coerceIn(0f, (tabs.size - 1).toFloat())
            }
            val targetPosition = if (isDragging == 1) safeDragFraction else selectedIndex.toFloat()
            val animatedPosition by animateFloatAsState(
                targetValue = targetPosition,
                animationSpec = MotionTokens.defaultSpatialSpec(),
                label = "navPillPosition"
            )
            val safeAnimatedPosition = if (!animatedPosition.isFinite()) {
                selectedIndex.toFloat()
            } else {
                animatedPosition.coerceIn(0f, (tabs.size - 1).toFloat())
            }
            val offsetX = with(density) { (slotWidthDp.toPx() * safeAnimatedPosition).toDp() }

            // Spring-sliding active pill capsule
            Box(
                modifier = Modifier
                    .offset(x = offsetX)
                    .width(slotWidthDp)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(palette.resolvedHighlightContainer(isDark))
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.22f else 0.14f),
                        CircleShape
                    )
            )

            // Foreground nav destinations
            Row(modifier = Modifier.fillMaxSize()) {
                tabs.forEachIndexed { idx, tab ->
                    val isActive = if (isDragging == 1) {
                        safeDragFraction.roundToInt() == idx
                    } else {
                        tab == selectedTab
                    }
                    val contentColor by animateColorAsState(
                        targetValue = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        animationSpec = MotionTokens.fastEffectsSpec(),
                        label = "navItemColor"
                    )
                    val interactionSource = remember { MutableInteractionSource() }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .expressivePress(interactionSource = interactionSource, pressedScale = 0.94f)
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null,
                                role = Role.Tab
                            ) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onTabSelected(tab)
                            },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        when (tab) {
                            AppTab.PLAY -> PlayIcon(
                                selected = isActive,
                                modifier = Modifier.size(22.dp),
                                tint = contentColor
                            )
                            AppTab.STATS -> StatsIcon(
                                selected = isActive,
                                modifier = Modifier.size(22.dp),
                                tint = contentColor
                            )
                            AppTab.THEMES -> ThemesIcon(
                                selected = isActive,
                                modifier = Modifier.size(22.dp),
                                tint = contentColor
                            )
                            AppTab.SETTINGS -> SettingsIcon(
                                selected = isActive,
                                modifier = Modifier.size(22.dp),
                                tint = contentColor
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = labelProvider(tab),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = contentColor,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

/* ──────────────────────────────────────────────────────────────────────────
 * 4. ConnectedListGroupItem (M3E cardless grouped list rows)
 * ────────────────────────────────────────────────────────────────────────── */

/**
 * Position of a row inside a cardless M3 Expressive connected list group.
 */
enum class ConnectedGroupPosition {
    FIRST,
    MIDDLE,
    LAST,
    SINGLE
}

/**
 * Cardless Material 3 Expressive connected list item with `20dp` outer
 * top/bottom radius, `4dp` inner radius, and `2dp` vertical gap.
 *
 * Smoothly morphs toward a full pill (`28dp` radius) when selected or pressed!
 */
@Composable
fun ConnectedListGroupItem(
    position: ConnectedGroupPosition,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    enabled: Boolean = true,
    leadingContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    headline: String,
    supportingText: String? = null
) {
    val palette = LocalExpressivePalette.current
    val isDark = LocalCloverDarkTheme.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val outerRadius = 20.dp
    val innerRadius = 4.dp
    val pillRadius = 28.dp

    val targetTop = when {
        selected || isPressed -> pillRadius
        position == ConnectedGroupPosition.FIRST || position == ConnectedGroupPosition.SINGLE -> outerRadius
        else -> innerRadius
    }
    val targetBottom = when {
        selected || isPressed -> pillRadius
        position == ConnectedGroupPosition.LAST || position == ConnectedGroupPosition.SINGLE -> outerRadius
        else -> innerRadius
    }

    val topCorner by animateDpAsState(
        targetValue = targetTop.coerceAtLeast(0.dp),
        animationSpec = MotionTokens.fastSpatialSpec(),
        label = "listItemTopCorner"
    )
    val bottomCorner by animateDpAsState(
        targetValue = targetBottom.coerceAtLeast(0.dp),
        animationSpec = MotionTokens.fastSpatialSpec(),
        label = "listItemBottomCorner"
    )
    val bgColor by animateColorAsState(
        targetValue = when {
            selected -> palette.resolvedHighlightContainer(isDark)
            isPressed -> palette.resolvedSurfaceHigh(isDark)
            else -> palette.resolvedSurfaceLow(isDark)
        },
        animationSpec = MotionTokens.fastEffectsSpec(),
        label = "listItemBg"
    )

    val bottomGap = if (position == ConnectedGroupPosition.LAST || position == ConnectedGroupPosition.SINGLE) {
        0.dp
    } else {
        2.dp
    }

    // Spring overshoot below 0.dp throws IllegalArgumentException in RoundedCornerShape
    val safeTopCorner = topCorner.coerceAtLeast(0.dp)
    val safeBottomCorner = bottomCorner.coerceAtLeast(0.dp)
    val shape = RoundedCornerShape(
        topStart = safeTopCorner,
        topEnd = safeTopCorner,
        bottomStart = safeBottomCorner,
        bottomEnd = safeBottomCorner
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = bottomGap)
            .clip(shape)
            .background(bgColor)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (leadingContent != null) {
            Box(
                modifier = Modifier.size(38.dp),
                contentAlignment = Alignment.Center
            ) {
                leadingContent()
            }
            Spacer(modifier = Modifier.width(12.dp))
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = headline,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                ),
                color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (supportingText != null) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = supportingText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (trailingContent != null) {
            Spacer(modifier = Modifier.width(12.dp))
            trailingContent()
        }
    }
}

/* ──────────────────────────────────────────────────────────────────────────
 * 5. SplitSwatchMedallion (3-tone circular palette preview + scalloped ring)
 * ────────────────────────────────────────────────────────────────────────── */

/**
 * 3-tone split circular palette preview medallion showing primary (left half),
 * Player X color (top-right quarter), and Player O color (bottom-right quarter),
 * framed by an animated rotating scalloped active ring when [selected] is true.
 */
@Composable
fun SplitSwatchMedallion(
    primaryColor: Color,
    playerXColor: Color,
    playerOColor: Color,
    selected: Boolean,
    modifier: Modifier = Modifier.size(56.dp),
    onClick: (() -> Unit)? = null
) {
    val palette = LocalExpressivePalette.current
    val isDark = LocalCloverDarkTheme.current
    val rawRingScale by animateFloatAsState(
        targetValue = if (selected) 1f else 0.72f,
        animationSpec = MotionTokens.defaultSpatialSpec(),
        label = "swatchRingScale"
    )
    val ringScale = rawRingScale.coerceAtLeast(0f)
    val rawRingAlpha by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = MotionTokens.fastEffectsSpec(),
        label = "swatchRingAlpha"
    )
    val ringAlpha = rawRingAlpha.coerceIn(0f, 1f)

    val spinDeg = if (selected) {
        val infinite = rememberInfiniteTransition(label = "swatchRingSpin")
        val deg by infinite.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 14000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "swatchRingDeg"
        )
        deg
    } else {
        0f
    }

    val scallopPath = remember { Path() }
    val interactionSource = remember { MutableInteractionSource() }
    val dividerColor = palette.resolvedSurfaceLowest(isDark)

    Box(
        modifier = modifier
            .then(
                if (onClick != null) {
                    Modifier
                        .expressivePress(interactionSource = interactionSource, pressedScale = 0.92f)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            onClick = onClick
                        )
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val s = size.minDimension
            if (s <= 0f || !s.isFinite()) return@Canvas
            val cx = size.width * 0.5f
            val cy = size.height * 0.5f

            // Animated rotating scalloped selection ring
            if (ringAlpha > 0.01f) {
                buildScallopedPath(
                    cx = cx,
                    cy = cy,
                    outerRadius = s * 0.49f * ringScale,
                    lobes = 12,
                    depth = 0.11f,
                    target = scallopPath
                )
                rotate(degrees = spinDeg, pivot = Offset(cx, cy)) {
                    drawPath(
                        path = scallopPath,
                        color = primaryColor.copy(alpha = 0.28f * ringAlpha)
                    )
                    drawPath(
                        path = scallopPath,
                        color = primaryColor.copy(alpha = ringAlpha),
                        style = Stroke(width = s * 0.055f, join = StrokeJoin.Round)
                    )
                }
            }

            // Inner 3-tone split circle swatch
            val swatchR = s * (if (selected) 0.34f else 0.40f)
            val topLeft = Offset(cx - swatchR, cy - swatchR)
            val arcSize = Size(swatchR * 2f, swatchR * 2f)

            // Left half: Primary
            drawArc(
                color = primaryColor,
                startAngle = 90f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = topLeft,
                size = arcSize
            )
            // Top-right quadrant: Player X
            drawArc(
                color = playerXColor,
                startAngle = -90f,
                sweepAngle = 90f,
                useCenter = true,
                topLeft = topLeft,
                size = arcSize
            )
            // Bottom-right quadrant: Player O
            drawArc(
                color = playerOColor,
                startAngle = 0f,
                sweepAngle = 90f,
                useCenter = true,
                topLeft = topLeft,
                size = arcSize
            )

            // Subtle inner hairline border for crisp separation on light/dark surfaces
            drawCircle(
                color = dividerColor.copy(alpha = 0.85f),
                radius = swatchR,
                center = Offset(cx, cy),
                style = Stroke(width = s * 0.032f)
            )
            // Crisp center divider hairlines
            drawLine(
                color = dividerColor.copy(alpha = 0.7f),
                start = Offset(cx, cy - swatchR),
                end = Offset(cx, cy + swatchR),
                strokeWidth = s * 0.025f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = dividerColor.copy(alpha = 0.7f),
                start = Offset(cx, cy),
                end = Offset(cx + swatchR, cy),
                strokeWidth = s * 0.025f,
                cap = StrokeCap.Round
            )
        }
    }
}

/* ──────────────────────────────────────────────────────────────────────────
 * 6. ScallopedWinBadge (Celebratory rotating/breathing 12-sided burst badge)
 * ────────────────────────────────────────────────────────────────────────── */

/**
 * Celebratory rotating and breathing 12-sided soft-burst badge used for win,
 * draw, and achievement announcements.
 */
@Composable
fun ScallopedWinBadge(
    containerColor: Color,
    accentColor: Color,
    modifier: Modifier = Modifier.size(112.dp),
    lobes: Int = 12,
    content: @Composable BoxScope.() -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "winBadgeTransition")

    val rotation by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "winBadgeRotation"
    )
    val breath by infinite.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "winBadgeBreath"
    )

    val outerPath = remember { Path() }
    val innerPath = remember { Path() }

    Box(
        modifier = modifier.graphicsLayer {
            scaleX = breath
            scaleY = breath
        },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val s = size.minDimension
            if (s <= 0f || !s.isFinite()) return@Canvas
            val cx = size.width * 0.5f
            val cy = size.height * 0.5f

            // Soft outer radial celebration glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        accentColor.copy(alpha = 0.28f),
                        Color.Transparent
                    ),
                    center = Offset(cx, cy),
                    radius = s * 0.56f
                ),
                radius = s * 0.56f,
                center = Offset(cx, cy)
            )

            // Slowly spinning 12-sided scalloped body
            buildScallopedPath(
                cx = cx,
                cy = cy,
                outerRadius = s * 0.45f,
                lobes = lobes,
                depth = 0.14f,
                target = outerPath
            )
            rotate(degrees = rotation, pivot = Offset(cx, cy)) {
                drawPath(path = outerPath, color = containerColor)
                drawPath(
                    path = outerPath,
                    color = accentColor.copy(alpha = 0.45f),
                    style = Stroke(width = s * 0.03f, join = StrokeJoin.Round)
                )
            }

            // Counter-rotating delicate inner halo ring
            buildScallopedPath(
                cx = cx,
                cy = cy,
                outerRadius = s * 0.34f,
                lobes = lobes,
                depth = 0.08f,
                target = innerPath
            )
            rotate(degrees = -rotation * 0.6f, pivot = Offset(cx, cy)) {
                drawPath(
                    path = innerPath,
                    color = Color.White.copy(alpha = 0.28f),
                    style = Stroke(width = s * 0.02f)
                )
            }
        }

        content()
    }
}


// ── Compatibility Overloads for Multi-Screen Call Sites ────────────────────────

@Composable
fun ConnectedButtonGroup(
    options: List<String>,
    selectedIndex: Int,
    onOptionSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = LocalExpressivePalette.current.resolvedSurfaceHigh(LocalCloverDarkTheme.current),
    selectedPillColor: Color = LocalExpressivePalette.current.resolvedSurfaceLowest(LocalCloverDarkTheme.current),
    selectedTextColor: Color = MaterialTheme.colorScheme.primary,
    unselectedTextColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    height: Dp = 44.dp,
    innerPadding: Dp = 4.dp
) {
    if (options.isEmpty()) return
    val safeIndex = selectedIndex.coerceIn(0, options.lastIndex)
    val indices = remember(options.size) { options.indices.toList() }
    ConnectedButtonGroup(
        options = indices,
        selectedOption = safeIndex,
        onOptionSelected = onOptionSelected,
        labelProvider = { idx -> options.getOrElse(idx) { "" } },
        modifier = modifier,
        containerColor = containerColor,
        selectedPillColor = selectedPillColor,
        selectedTextColor = selectedTextColor,
        unselectedTextColor = unselectedTextColor,
        height = height,
        innerPadding = innerPadding
    )
}

@Composable
fun ExpressiveFloatingToolbar(
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit
) {
    val palette = LocalExpressivePalette.current
    val isDark = LocalCloverDarkTheme.current
    Surface(
        modifier = modifier
            .shadow(
                elevation = if (isDark) 8.dp else 10.dp,
                shape = CircleShape,
                ambientColor = MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.18f else 0.14f),
                spotColor = MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.28f else 0.22f)
            ),
        shape = CircleShape,
        color = palette.resolvedSurfaceLowest(isDark).copy(alpha = 0.96f),
        border = BorderStroke(
            1.dp,
            palette.resolvedOutlineHairline(isDark).copy(alpha = if (isDark) 0.55f else 0.7f)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            content = actions
        )
    }
}

@Composable
fun ConnectedListGroupItem(
    index: Int,
    count: Int,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    enabled: Boolean = true,
    leadingContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit = {}
) {
    val position = when {
        count <= 1 -> ConnectedGroupPosition.SINGLE
        index <= 0 -> ConnectedGroupPosition.FIRST
        index >= count - 1 -> ConnectedGroupPosition.LAST
        else -> ConnectedGroupPosition.MIDDLE
    }
    ConnectedListGroupItem(
        position = position,
        onClick = onClick,
        modifier = modifier,
        selected = selected,
        enabled = enabled,
        leadingContent = leadingContent,
        trailingContent = trailingContent,
        headline = title,
        supportingText = subtitle
    )
}

@Composable
fun SplitSwatchMedallion(
    primaryColor: Color,
    secondaryColor: Color,
    modifier: Modifier = Modifier.size(50.dp),
    selected: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    SplitSwatchMedallion(
        primaryColor = primaryColor,
        playerXColor = primaryColor,
        playerOColor = secondaryColor,
        selected = selected,
        modifier = modifier,
        onClick = onClick
    )
}

@Composable
fun ScallopedWinBadge(
    title: String,
    subtitle: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val palette = LocalExpressivePalette.current
    val isDark = LocalCloverDarkTheme.current
    val accentLuminance = 0.299f * accentColor.red + 0.587f * accentColor.green + 0.114f * accentColor.blue
    val badgeIconTint = if (accentLuminance > 0.62f) Color(0xFF161C18) else Color.White

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = palette.resolvedSurfaceLowest(isDark),
        border = BorderStroke(1.5.dp, accentColor.copy(alpha = if (isDark) 0.45f else 0.35f)),
        tonalElevation = if (isDark) 6.dp else 4.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(accentColor, ScallopedBurstShape(12, 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                TrophyIcon(
                    modifier = Modifier.size(20.dp),
                    tint = badgeIconTint
                )
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = accentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
