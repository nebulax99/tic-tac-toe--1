package com.rahat.clovergrid.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rahat.clovergrid.data.AppLanguage
import com.rahat.clovergrid.data.BoardStyle
import com.rahat.clovergrid.data.BoardVariant
import com.rahat.clovergrid.data.MatchSummary
import com.rahat.clovergrid.data.PieceStyle
import com.rahat.clovergrid.data.Player
import com.rahat.clovergrid.ui.components.BackArrowIcon
import com.rahat.clovergrid.ui.components.ChevronRightIcon
import com.rahat.clovergrid.ui.components.CloseIcon
import com.rahat.clovergrid.ui.components.ReplayIcon
import com.rahat.clovergrid.ui.components.ResetIcon
import com.rahat.clovergrid.ui.theme.LocalCloverDarkTheme
import com.rahat.clovergrid.ui.theme.LocalExpressivePalette
import com.rahat.clovergrid.ui.theme.MotionTokens
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

/**
 * Modal bottom sheet that replays any [MatchSummary] move-by-move.
 *
 * Includes:
 * - Animated optically nested replay board honoring user's [BoardStyle] & [PieceStyle]
 * - Winning line highlight automatically drawn at the final move
 * - Auto-step Play / Pause playback loop
 * - Previous / Next step buttons and interactive move scrubber [Slider]
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReplaySheet(
    match: MatchSummary,
    pieceStyle: PieceStyle,
    boardStyle: BoardStyle,
    language: AppLanguage,
    onDismiss: () -> Unit,
) {
    val palette = LocalExpressivePalette.current
    val isDark = LocalCloverDarkTheme.current
    val isBengali = language == AppLanguage.BENGALI
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val playerXColor = palette.resolvedPlayerXColor(isDark)
    val playerOColor = palette.resolvedPlayerOColor(isDark)

    val totalMoves = match.moves.size
    val boardSize = match.variant.boardSize
    val cellCount = boardSize * boardSize

    var currentStep by remember(match.id) { mutableIntStateOf(totalMoves) }
    var isPlaying by remember(match.id) { mutableStateOf(false) }

    // Auto-advance playback when playing
    LaunchedEffect(isPlaying, currentStep, totalMoves) {
        if (isPlaying) {
            if (currentStep >= totalMoves) {
                isPlaying = false
            } else {
                delay(680L)
                currentStep = (currentStep + 1).coerceAtMost(totalMoves)
            }
        }
    }

    // Reconstruct board state at currentStep (respecting Infinite mode max-3-marks decay)
    val boardState = remember(match, currentStep) {
        val cells = MutableList(cellCount) { Player.NONE }
        val xQueue = ArrayDeque<Int>()
        val oQueue = ArrayDeque<Int>()

        for (i in 0 until currentStep.coerceAtMost(totalMoves)) {
            val move = match.moves[i]
            if (move.index in cells.indices) {
                if (match.variant == BoardVariant.DECAY_3X3) {
                    val queue = if (move.player == Player.X) xQueue else oQueue
                    if (queue.size >= 3) {
                        val oldest = queue.removeFirst()
                        cells[oldest] = Player.NONE
                    }
                    queue.addLast(move.index)
                }
                cells[move.index] = move.player
            }
        }
        cells
    }

    val showWinLine = currentStep >= totalMoves && match.winningLine.isNotEmpty()
    val rawWinLineProgress by animateFloatAsState(
        targetValue = if (showWinLine) 1f else 0f,
        animationSpec = MotionTokens.defaultSpatialSpec(),
        label = "replayWinLine",
    )
    val winLineProgress = rawWinLineProgress.coerceIn(0f, 1f)

    val activeMove = if (currentStep in 1..totalMoves) match.moves[currentStep - 1] else null
    val winnerLabel = when (match.winner) {
        Player.X -> if (isBengali) "X জিতেছে" else "Player X Won"
        Player.O -> if (isBengali) "O জিতেছে" else "Player O Won"
        Player.NONE -> if (isBengali) "ড্র রাউন্ড" else "Draw Round"
    }
    val winnerColor = when (match.winner) {
        Player.X -> playerXColor
        Player.O -> playerOColor
        Player.NONE -> MaterialTheme.colorScheme.tertiary
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Sheet header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = if (isBengali) "ম্যাচ রিপ্লে" else "Match Replay",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Surface(
                            color = winnerColor.copy(alpha = 0.14f),
                            shape = CircleShape,
                        ) {
                            Text(
                                text = winnerLabel,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = winnerColor,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }
                    Text(
                        text = "${variantLabel(match.variant, isBengali)} • " +
                            if (isBengali) "চাল $currentStep / $totalMoves" else "Move $currentStep / $totalMoves",
                        style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                IconButton(onClick = onDismiss) {
                    CloseIcon(
                        modifier = Modifier.size(20.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Replay optically nested board
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.84f)
                    .widthIn(max = 320.dp)
                    .aspectRatio(1f),
            ) {
                ExpressiveGameBoard(
                    board = boardState,
                    boardSize = boardSize,
                    boardStyle = boardStyle,
                    pieceStyle = pieceStyle,
                    playerXColor = playerXColor,
                    playerOColor = playerOColor,
                    winningLine = if (showWinLine) match.winningLine else emptyList(),
                    winningLineColor = winnerColor,
                    winningLineProgress = winLineProgress,
                    fadingCellIndex = null,
                    hintCellIndex = null,
                    enabled = false,
                    isBengali = isBengali,
                    onCellClick = {},
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Current move info pill
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = CircleShape,
            ) {
                val moveText = if (activeMove != null) {
                    val row = (activeMove.index / boardSize) + 1
                    val col = (activeMove.index % boardSize) + 1
                    val actor = if (activeMove.player == Player.X) "X" else "O"
                    if (isBengali) {
                        "চাল #$currentStep: $actor → সারি $row, কলাম $col"
                    } else {
                        "Move #$currentStep: $actor → Row $row, Col $col"
                    }
                } else {
                    if (isBengali) "খালি বোর্ড (শুরুর অবস্থা)" else "Empty board (start state)"
                }
                Text(
                    text = moveText,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Medium,
                        fontFeatureSettings = "tnum",
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Scrubber slider
            Slider(
                value = currentStep.toFloat(),
                onValueChange = { value ->
                    isPlaying = false
                    currentStep = value.roundToInt().coerceIn(0, totalMoves)
                },
                enabled = totalMoves > 0,
                valueRange = 0f..totalMoves.coerceAtLeast(1).toFloat(),
                steps = (totalMoves - 1).coerceAtLeast(0),
                colors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.primary,
                    activeTrackColor = MaterialTheme.colorScheme.primary,
                ),
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Playback controls row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Jump to start
                FilledTonalIconButton(
                    onClick = {
                        isPlaying = false
                        currentStep = 0
                    },
                    enabled = currentStep > 0,
                    modifier = Modifier.size(44.dp),
                ) {
                    ResetIcon(
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                }

                // Previous step
                FilledTonalIconButton(
                    onClick = {
                        isPlaying = false
                        currentStep = (currentStep - 1).coerceAtLeast(0)
                    },
                    enabled = currentStep > 0,
                    modifier = Modifier.size(46.dp),
                ) {
                    BackArrowIcon(
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                }

                // Play / Pause pill button
                Button(
                    onClick = {
                        if (isPlaying) {
                            isPlaying = false
                        } else {
                            if (currentStep >= totalMoves) currentStep = 0
                            isPlaying = true
                        }
                    },
                    enabled = totalMoves > 0,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .widthIn(min = 128.dp),
                ) {
                    if (isPlaying) {
                        PauseBarsIcon(
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(16.dp),
                        )
                    } else {
                        ReplayIcon(
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.onPrimary,
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isPlaying) {
                            if (isBengali) "থামান" else "Pause"
                        } else {
                            if (isBengali) "চালান" else "Play"
                        },
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    )
                }

                // Next step
                FilledTonalIconButton(
                    onClick = {
                        isPlaying = false
                        currentStep = (currentStep + 1).coerceAtMost(totalMoves)
                    },
                    enabled = currentStep < totalMoves,
                    modifier = Modifier.size(46.dp),
                ) {
                    ChevronRightIcon(
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                }
            }
        }
    }
}

@Composable
private fun PauseBarsIcon(
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(14.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(color),
        )
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(14.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(color),
        )
    }
}
