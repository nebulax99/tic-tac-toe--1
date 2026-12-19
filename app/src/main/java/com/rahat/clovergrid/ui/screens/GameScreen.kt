package com.rahat.clovergrid.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rahat.clovergrid.data.AppLanguage
import com.rahat.clovergrid.data.BoardStyle
import com.rahat.clovergrid.data.BoardVariant
import com.rahat.clovergrid.data.Difficulty
import com.rahat.clovergrid.data.GameMode
import com.rahat.clovergrid.data.GameUiState
import com.rahat.clovergrid.data.PieceStyle
import com.rahat.clovergrid.data.Player
import com.rahat.clovergrid.data.UserSettings
import com.rahat.clovergrid.ui.components.ConfettiCanvas
import com.rahat.clovergrid.ui.components.ConnectedButtonGroup
import com.rahat.clovergrid.ui.components.ExpressiveFloatingToolbar
import com.rahat.clovergrid.ui.components.GamePieceCanvas
import com.rahat.clovergrid.ui.components.ScallopedWinBadge
import com.rahat.clovergrid.ui.components.SparkleIcon
import com.rahat.clovergrid.ui.components.WinningLineOverlay
import com.rahat.clovergrid.ui.theme.LocalCloverDarkTheme
import com.rahat.clovergrid.ui.theme.LocalExpressivePalette
import com.rahat.clovergrid.ui.theme.MotionTokens
import com.rahat.clovergrid.ui.theme.expressivePress
import com.rahat.clovergrid.ui.theme.orbitingBorder

/**
 * Flagship Board-First Material 3 Expressive gameplay screen for Clover Grid v3.0.0.
 *
 * Hierarchy:
 * 1. Compact sunlit header + animated live turn pill
 * 2. Borderless 3-column tonal scoreboard with tabular numerals & streak indicator
 * 3. Centerpiece optically nested [ExpressiveGameBoard] with spring piece entry & win badge
 * 4. Unified inline [ExpressiveFloatingToolbar] (zero overlap with bottom pill nav bar)
 * 5. Unobtrusive Mode / Board Variant / AI Difficulty configuration cluster below the dock
 */
@Composable
fun GameScreen(
    uiState: GameUiState,
    settings: UserSettings,
    onCellClick: (Int) -> Unit,
    onModeChange: (GameMode) -> Unit,
    onVariantChange: (BoardVariant) -> Unit,
    onDifficultyChange: (Difficulty) -> Unit,
    onUndo: () -> Unit,
    onHint: () -> Unit,
    onReset: () -> Unit,
    onNewRound: () -> Unit,
    onToggleSound: () -> Unit,
    onNavigateThemes: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalExpressivePalette.current
    val isDark = LocalCloverDarkTheme.current
    val language = settings.language
    val isBengali = language == AppLanguage.BENGALI
    val isFinished = uiState.winResult != null
    val isWin = uiState.winResult?.winner != null && uiState.winResult.winner != Player.NONE
    var confettiTrigger by remember { mutableIntStateOf(0) }
    LaunchedEffect(isWin) {
        if (isWin) confettiTrigger++
    }
    val boardSize = uiState.variant.boardSize

    val playerXColor = palette.resolvedPlayerXColor(isDark)
    val playerOColor = palette.resolvedPlayerOColor(isDark)
    val containerColor = MaterialTheme.colorScheme.surfaceContainerLow

    val heroStart = palette.resolvedHeroGradientStart(isDark)
    val heroEnd = palette.resolvedHeroGradientEnd(isDark)
    val backdropBrush = Brush.verticalGradient(
        colors = listOf(
            heroStart.copy(alpha = if (isDark) 0.14f else 0.10f),
            MaterialTheme.colorScheme.background,
            heroEnd.copy(alpha = if (isDark) 0.10f else 0.08f),
        ),
    )

    // Animate winning line drawing progress once a win occurs
    var targetLineProgress by remember(uiState.winResult) { mutableFloatStateOf(0f) }
    LaunchedEffect(uiState.winResult) {
        targetLineProgress = if (isWin) 1f else 0f
    }
    val rawWinLineProgress by animateFloatAsState(
        targetValue = targetLineProgress,
        animationSpec = MotionTokens.slowSpatialSpec(),
        label = "winLineProgress",
    )
    val winLineProgress = if (rawWinLineProgress.isFinite()) rawWinLineProgress.coerceIn(0f, 1f) else 0f

    val confettiColors = remember(palette, isDark) {
        listOf(
            palette.resolvedPlayerXColor(isDark),
            palette.resolvedPlayerOColor(isDark),
            palette.primary,
            palette.secondary,
            palette.tertiary,
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(backdropBrush),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(top = 12.dp, bottom = 116.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // 1. Compact sunlit header with live animated turn indicator pill
            GameHeader(
                currentPlayer = uiState.currentPlayer,
                isAiThinking = uiState.isAiThinking,
                winner = uiState.winResult?.winner,
                isDraw = isFinished && !isWin,
                playerXName = settings.playerXName.ifBlank { if (isBengali) "খেলোয়াড় X" else "Player X" },
                playerOName = if (uiState.mode == GameMode.VS_AI) {
                    if (isBengali) "ক্লোভার এআই" else "Clover AI"
                } else {
                    settings.playerOName.ifBlank { if (isBengali) "খেলোয়াড় O" else "Player O" }
                },
                playerXColor = playerXColor,
                playerOColor = playerOColor,
                isBengali = isBengali,
            )

            Spacer(modifier = Modifier.height(14.dp))

            // 2. Borderless, cardless 3-column scoreboard
            ScoreboardRow(
                xScore = uiState.scoreX,
                draws = uiState.draws,
                oScore = uiState.scoreO,
                activePlayer = if (isFinished) Player.NONE else uiState.currentPlayer,
                xLabel = settings.playerXName.ifBlank { if (isBengali) "আপনি (X)" else "You (X)" },
                drawsLabel = if (isBengali) "ড্র" else "Draws",
                oLabel = if (uiState.mode == GameMode.VS_AI) {
                    if (isBengali) "এআই (O)" else "AI (O)"
                } else {
                    settings.playerOName.ifBlank { if (isBengali) "খেলোয়াড় O" else "Player O" }
                },
                xColor = playerXColor,
                oColor = playerOColor,
                currentStreak = uiState.currentStreak,
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 3. Centerpiece optically nested game board (immediately front-and-center!)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
                    .aspectRatio(1f),
                contentAlignment = Alignment.Center,
            ) {
                ExpressiveGameBoard(
                    board = uiState.board,
                    boardSize = boardSize,
                    boardStyle = settings.boardStyle,
                    pieceStyle = settings.pieceStyle,
                    playerXColor = playerXColor,
                    playerOColor = playerOColor,
                    winningLine = uiState.winResult?.winningLine.orEmpty(),
                    winningLineColor = if (uiState.winResult?.winner == Player.O) playerOColor else playerXColor,
                    winningLineProgress = winLineProgress,
                    fadingCellIndex = uiState.fadingIndex,
                    hintCellIndex = if (settings.showHints) uiState.hintIndex else null,
                    enabled = !isFinished && !uiState.isAiThinking,
                    isBengali = isBengali,
                    onCellClick = onCellClick,
                )

                // Celebratory win / draw scalloped badge overlay
                this@Column.AnimatedVisibility(
                    visible = isFinished,
                    enter = scaleIn(
                        initialScale = 0.72f,
                        animationSpec = MotionTokens.defaultSpatialSpec(),
                    ) + fadeIn(MotionTokens.fastEffectsSpec()),
                    exit = scaleOut(
                        targetScale = 0.8f,
                        animationSpec = MotionTokens.fastEffectsSpec(),
                    ) + fadeOut(MotionTokens.fastEffectsSpec()),
                    modifier = Modifier.align(Alignment.BottomCenter),
                ) {
                    val badgeColor = when (uiState.winResult?.winner) {
                        Player.X -> playerXColor
                        Player.O -> playerOColor
                        else -> MaterialTheme.colorScheme.tertiary
                    }
                    val badgeTitle = when (uiState.winResult?.winner) {
                        Player.X -> if (isBengali) "X জিতেছে!" else "${settings.playerXName.ifBlank { "Player X" }} Wins!"
                        Player.O -> if (uiState.mode == GameMode.VS_AI) {
                            if (isBengali) "এআই জিতেছে" else "Clover AI Wins"
                        } else {
                            if (isBengali) "O জিতেছে!" else "${settings.playerOName.ifBlank { "Player O" }} Wins!"
                        }
                        else -> if (isBengali) "ম্যাচ ড্র!" else "It's a Draw!"
                    }
                    val badgeSubtitle = when {
                        uiState.winResult?.winner == Player.X && uiState.currentStreak >= 2 -> {
                            if (isBengali) "টানা ${uiState.currentStreak} জয়!" else "${uiState.currentStreak} Win Streak!"
                        }
                        isWin -> if (isBengali) "${uiState.moveHistory.size} চালে সমাপ্ত" else "Won in ${uiState.moveHistory.size} moves"
                        else -> if (isBengali) "দারুণ লড়াই!" else "Evenly matched round!"
                    }

                    Box(modifier = Modifier.padding(bottom = 12.dp)) {
                        ScallopedWinBadge(
                            title = badgeTitle,
                            subtitle = badgeSubtitle,
                            accentColor = badgeColor,
                            modifier = Modifier
                                .shadow(12.dp, RoundedCornerShape(24.dp))
                                .expressivePress()
                                .clickable(onClick = onNewRound),
                        )
                    }
                }
            }

            // Infinite mode rule hint pill when applicable
            AnimatedVisibility(
                visible = uiState.variant == BoardVariant.DECAY_3X3 && !isFinished,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
            ) {
                Surface(
                    color = containerColor,
                    shape = CircleShape,
                    modifier = Modifier.padding(top = 12.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        SparkleIcon(
                            modifier = Modifier.size(14.dp),
                            tint = playerOColor,
                        )
                        Text(
                            text = if (isBengali) {
                                "প্রতি খেলোয়াড় সর্বোচ্চ ৩টি চিহ্ন — পুরনো চিহ্নটি অদৃশ্য হবে"
                            } else {
                                "Max 3 marks per player — fading mark disappears next"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                lineHeight = if (isBengali) 18.sp else 16.sp,
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 4. Unified inline expressive action dock (zero overlap with bottom nav bar)
            ExpressiveFloatingToolbar(
                primaryCtaLabel = if (isFinished) {
                    if (isBengali) "আবার খেলুন" else "Play Again"
                } else {
                    if (isBengali) "নতুন রাউন্ড" else "New Round"
                },
                onPrimaryCtaClick = if (isFinished) onNewRound else onReset,
                onUndoClick = onUndo,
                onHintClick = onHint,
                onResetClick = onReset,
                onThemeClick = onNavigateThemes,
                onSoundToggleClick = onToggleSound,
                canUndo = uiState.canUndo && !uiState.isAiThinking,
                canHint = !isFinished && !uiState.isAiThinking && settings.showHints,
                soundEnabled = settings.soundEnabled,
            )

            Spacer(modifier = Modifier.height(20.dp))

            // 5. Unobtrusive Mode / Variant / AI Difficulty configuration cluster below the dock
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                val modeOptions = remember(isBengali) {
                    listOf(
                        if (isBengali) "আপনি বনাম এআই" else "You vs AI",
                        if (isBengali) "২ জন খেলোয়াড়" else "2 Players",
                    )
                }
                ConnectedButtonGroup(
                    options = modeOptions,
                    selectedIndex = if (uiState.mode == GameMode.VS_AI) 0 else 1,
                    onOptionSelected = { index ->
                        onModeChange(if (index == 0) GameMode.VS_AI else GameMode.LOCAL_2P)
                    },
                    modifier = Modifier.fillMaxWidth(),
                )

                VariantChipsRow(
                    selectedVariant = uiState.variant,
                    onVariantSelected = onVariantChange,
                    isBengali = isBengali,
                )

                AnimatedVisibility(
                    visible = uiState.mode == GameMode.VS_AI,
                    enter = expandVertically(MotionTokens.defaultSpatialSpec()) + fadeIn(MotionTokens.fastEffectsSpec()),
                    exit = shrinkVertically(MotionTokens.defaultSpatialSpec()) + fadeOut(MotionTokens.fastEffectsSpec()),
                ) {
                    DifficultyPillsRow(
                        selectedDifficulty = uiState.difficulty,
                        onDifficultySelected = onDifficultyChange,
                        isBengali = isBengali,
                    )
                }
            }
        }

        // Full-screen celebratory confetti overlay on decisive win
        ConfettiCanvas(
            trigger = confettiTrigger,
            colors = confettiColors,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Composable
private fun GameHeader(
    currentPlayer: Player,
    isAiThinking: Boolean,
    winner: Player?,
    isDraw: Boolean,
    playerXName: String,
    playerOName: String,
    playerXColor: Color,
    playerOColor: Color,
    isBengali: Boolean,
) {
    val indicatorColor by animateColorAsState(
        targetValue = when {
            isDraw -> MaterialTheme.colorScheme.tertiary
            winner == Player.X -> playerXColor
            winner == Player.O -> playerOColor
            currentPlayer == Player.X -> playerXColor
            else -> playerOColor
        },
        animationSpec = MotionTokens.defaultEffectsSpec(),
        label = "turnIndicatorColor",
    )

    val statusText = when {
        isDraw -> if (isBengali) "ড্র রাউন্ড" else "Draw Round"
        winner == Player.X -> if (isBengali) "$playerXName জিতেছে" else "$playerXName Won"
        winner == Player.O -> if (isBengali) "$playerOName জিতেছে" else "$playerOName Won"
        isAiThinking -> if (isBengali) "এআই ভাবছে…" else "AI thinking…"
        currentPlayer == Player.X -> if (isBengali) "$playerXName এর চাল" else "$playerXName's turn"
        else -> if (isBengali) "$playerOName এর চাল" else "$playerOName's turn"
    }

    val dotScale: Float
    val dotAlpha: Float
    if (isAiThinking) {
        val pulseTransition = rememberInfiniteTransition(label = "aiPulse")
        val animatedScale by pulseTransition.animateFloat(
            initialValue = 0.72f,
            targetValue = 1.24f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 650, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "dotScale",
        )
        val animatedAlpha by pulseTransition.animateFloat(
            initialValue = 0.5f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 650, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "dotAlpha",
        )
        dotScale = animatedScale.coerceAtLeast(0f)
        dotAlpha = animatedAlpha.coerceIn(0f, 1f)
    } else {
        dotScale = 1f
        dotAlpha = 1f
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 420.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier
                .weight(1f, fill = false)
                .padding(end = 12.dp),
        ) {
            Text(
                text = if (isBengali) "ক্লোভার গ্রিড" else "Clover Grid",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    lineHeight = if (isBengali) 32.sp else 28.sp,
                ),
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = if (isBengali) "এক্সপ্রেসিভ টিক ট্যাক টো" else "Expressive Tic Tac Toe",
                style = MaterialTheme.typography.labelMedium.copy(
                    lineHeight = if (isBengali) 18.sp else 16.sp,
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        // Animated live turn indicator pill with GPU orbiting sweep when AI is thinking
        Surface(
            color = indicatorColor.copy(alpha = 0.14f),
            shape = CircleShape,
            border = if (!isAiThinking) {
                BorderStroke(1.dp, indicatorColor.copy(alpha = 0.32f))
            } else {
                null
            },
            modifier = Modifier
                .widthIn(max = 200.dp)
                .orbitingBorder(
                    active = isAiThinking,
                    primaryColor = indicatorColor,
                    cornerRadius = 50.dp,
                    strokeWidth = 2.dp,
                    durationMillis = 1800,
                ),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(9.dp)
                        .scale(dotScale)
                        .alpha(dotAlpha)
                        .clip(CircleShape)
                        .background(indicatorColor),
                )
                AnimatedContent(
                    targetState = statusText,
                    transitionSpec = {
                        fadeIn(MotionTokens.fastEffectsSpec()) togetherWith fadeOut(MotionTokens.fastEffectsSpec())
                    },
                    label = "statusText",
                ) { text ->
                    Text(
                        text = text,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = indicatorColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun VariantChipsRow(
    selectedVariant: BoardVariant,
    onVariantSelected: (BoardVariant) -> Unit,
    isBengali: Boolean,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
    ) {
        BoardVariant.entries.forEach { variant ->
            val selected = variant == selectedVariant
            val bgColor by animateColorAsState(
                targetValue = if (selected) {
                    MaterialTheme.colorScheme.secondaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f)
                },
                animationSpec = MotionTokens.fastEffectsSpec(),
                label = "variantBg_${variant.name}",
            )
            val contentColor by animateColorAsState(
                targetValue = if (selected) {
                    MaterialTheme.colorScheme.onSecondaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                animationSpec = MotionTokens.fastEffectsSpec(),
                label = "variantFg_${variant.name}",
            )

            Surface(
                color = bgColor,
                shape = CircleShape,
                border = if (selected) {
                    BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.55f))
                } else {
                    null
                },
                modifier = Modifier
                    .expressivePress()
                    .clickable(
                        role = Role.Tab,
                        onClick = { onVariantSelected(variant) },
                    ),
            ) {
                Text(
                    text = variantLabel(variant, isBengali),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    ),
                    color = contentColor,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun DifficultyPillsRow(
    selectedDifficulty: Difficulty,
    onDifficultySelected: (Difficulty) -> Unit,
    isBengali: Boolean,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Difficulty.entries.forEach { difficulty ->
            val selected = difficulty == selectedDifficulty
            val bg by animateColorAsState(
                targetValue = if (selected) {
                    MaterialTheme.colorScheme.tertiaryContainer
                } else {
                    Color.Transparent
                },
                animationSpec = MotionTokens.fastEffectsSpec(),
                label = "diffBg_${difficulty.name}",
            )
            val fg by animateColorAsState(
                targetValue = if (selected) {
                    MaterialTheme.colorScheme.onTertiaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                },
                animationSpec = MotionTokens.fastEffectsSpec(),
                label = "diffFg_${difficulty.name}",
            )

            Surface(
                color = bg,
                shape = CircleShape,
                modifier = Modifier
                    .expressivePress()
                    .clickable { onDifficultySelected(difficulty) },
            ) {
                Text(
                    text = difficultyLabel(difficulty, isBengali),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    ),
                    color = fg,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }
        }
    }
}

@Composable
private fun ScoreboardRow(
    xScore: Int,
    draws: Int,
    oScore: Int,
    activePlayer: Player,
    xLabel: String,
    drawsLabel: String,
    oLabel: String,
    xColor: Color,
    oColor: Color,
    currentStreak: Int,
) {
    val palette = LocalExpressivePalette.current
    val isDark = LocalCloverDarkTheme.current

    // Single unified cardless tonal strip with 3 open columns (replaces 3 boxy cards)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 420.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(palette.resolvedSurfaceLow(isDark))
            .padding(6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ScoreColumn(
            label = xLabel,
            value = xScore,
            accentColor = xColor,
            isActive = activePlayer == Player.X,
            streakCount = if (currentStreak >= 2) currentStreak else 0,
            modifier = Modifier.weight(1f),
        )
        ScoreColumn(
            label = drawsLabel,
            value = draws,
            accentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            isActive = false,
            modifier = Modifier.weight(0.82f),
        )
        ScoreColumn(
            label = oLabel,
            value = oScore,
            accentColor = oColor,
            isActive = activePlayer == Player.O,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun ScoreColumn(
    label: String,
    value: Int,
    accentColor: Color,
    isActive: Boolean,
    modifier: Modifier = Modifier,
    streakCount: Int = 0,
) {
    val bgColor by animateColorAsState(
        targetValue = if (isActive) {
            accentColor.copy(alpha = 0.16f)
        } else {
            Color.Transparent
        },
        animationSpec = MotionTokens.defaultEffectsSpec(),
        label = "scoreBg_$label",
    )

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(bgColor)
            .padding(vertical = 8.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                ),
                color = if (isActive) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
            if (streakCount >= 2) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    SparkleIcon(
                        modifier = Modifier.size(11.dp),
                        tint = accentColor,
                    )
                    Text(
                        text = "$streakCount",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum",
                        ),
                        color = accentColor,
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(1.dp))
        Text(
            text = value.toString(),
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.ExtraBold,
                fontFeatureSettings = "tnum",
            ),
            color = if (isActive) accentColor else MaterialTheme.colorScheme.onSurface,
        )
    }
}

/**
 * Optically nested game board container supporting all 4 [BoardStyle] variants.
 * Inner tile corner radius automatically scales to preserve optical nesting:
 * 28dp outer - 12dp padding = 16dp inner for 3×3, 12dp for 4×4, 10dp for 5×5.
 */
@Composable
fun ExpressiveGameBoard(
    board: List<Player>,
    boardSize: Int,
    boardStyle: BoardStyle,
    pieceStyle: PieceStyle,
    playerXColor: Color,
    playerOColor: Color,
    winningLine: List<Int>,
    winningLineColor: Color,
    winningLineProgress: Float,
    fadingCellIndex: Int?,
    hintCellIndex: Int?,
    enabled: Boolean,
    isBengali: Boolean,
    onCellClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val outerRadius: Dp = 28.dp
    val boardPadding: Dp = when (boardSize) {
        3 -> 12.dp
        4 -> 10.dp
        else -> 8.dp
    }
    val cellSpacing: Dp = when (boardSize) {
        3 -> 10.dp
        4 -> 7.dp
        else -> 5.dp
    }
    val innerTileRadius: Dp = when (boardSize) {
        3 -> 16.dp
        4 -> 12.dp
        else -> 10.dp
    }

    val containerBrush = when (boardStyle) {
        BoardStyle.SOFT_TONAL -> Brush.verticalGradient(
            listOf(
                MaterialTheme.colorScheme.surfaceContainerLow,
                MaterialTheme.colorScheme.surfaceContainer,
            ),
        )
        BoardStyle.CRISP_HAIRLINE -> Brush.verticalGradient(
            listOf(
                MaterialTheme.colorScheme.surface,
                MaterialTheme.colorScheme.surface,
            ),
        )
        BoardStyle.PAPER_GRID -> Brush.verticalGradient(
            listOf(
                Color(0xFFFBF8F1).copy(alpha = if (MaterialTheme.colorScheme.surface.luminance() > 0.5f) 1f else 0.08f),
                Color(0xFFF4EFE4).copy(alpha = if (MaterialTheme.colorScheme.surface.luminance() > 0.5f) 1f else 0.06f),
            ),
        )
        BoardStyle.GLASSY_MIST -> Brush.linearGradient(
            listOf(
                MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.62f),
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.34f),
            ),
        )
    }

    val outerBorder: BorderStroke? = when (boardStyle) {
        BoardStyle.SOFT_TONAL -> null
        BoardStyle.CRISP_HAIRLINE -> BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant)
        BoardStyle.PAPER_GRID -> BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
        BoardStyle.GLASSY_MIST -> BorderStroke(
            1.25.dp,
            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f),
        )
    }

    val needsBoardPulse = hintCellIndex != null || fadingCellIndex != null
    val hintPulse: Float
    val fadeRingPulse: Float
    if (needsBoardPulse) {
        val pulseTransition = rememberInfiniteTransition(label = "boardPulse")
        val rawHintPulse by pulseTransition.animateFloat(
            initialValue = 0.35f,
            targetValue = 0.9f,
            animationSpec = infiniteRepeatable(
                animation = tween(720, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "hintPulse",
        )
        val rawFadeRingPulse by pulseTransition.animateFloat(
            initialValue = 0.45f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(550, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "fadeRingPulse",
        )
        hintPulse = rawHintPulse.coerceIn(0f, 1f)
        fadeRingPulse = rawFadeRingPulse.coerceIn(0f, 1f)
    } else {
        hintPulse = 0.6f
        fadeRingPulse = 0.7f
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .shadow(
                elevation = if (boardStyle == BoardStyle.CRISP_HAIRLINE) 0.dp else 6.dp,
                shape = RoundedCornerShape(outerRadius),
                ambientColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
            )
            .clip(RoundedCornerShape(outerRadius))
            .background(containerBrush)
            .then(
                if (outerBorder != null) {
                    Modifier.border(outerBorder, RoundedCornerShape(outerRadius))
                } else {
                    Modifier
                },
            )
            .padding(boardPadding),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(cellSpacing),
        ) {
            for (row in 0 until boardSize) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(cellSpacing),
                ) {
                    for (col in 0 until boardSize) {
                        val index = row * boardSize + col
                        val occupant = board.getOrElse(index) { Player.NONE }
                        val isWinning = index in winningLine
                        val isFading = fadingCellIndex == index && occupant != Player.NONE
                        val isHint = hintCellIndex == index && occupant == Player.NONE

                        BoardCellTile(
                            occupant = occupant,
                            pieceStyle = pieceStyle,
                            boardStyle = boardStyle,
                            tileRadius = innerTileRadius,
                            playerXColor = playerXColor,
                            playerOColor = playerOColor,
                            isWinning = isWinning,
                            isFading = isFading,
                            isHint = isHint,
                            hintPulse = hintPulse,
                            fadeRingPulse = fadeRingPulse,
                            enabled = enabled && occupant == Player.NONE,
                            contentDescription = if (isBengali) {
                                "ঘর সারি ${row + 1} কলাম ${col + 1}"
                            } else {
                                "Cell row ${row + 1} column ${col + 1}"
                            },
                            onClick = { onCellClick(index) },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize(),
                        )
                    }
                }
            }
        }

        // Animated winning line overlay drawn accurately across winning cells
        if (winningLine.size >= 2 && winningLineProgress > 0f) {
            WinningLineOverlay(
                winningLine = winningLine,
                boardSize = boardSize,
                color = winningLineColor,
                progress = winningLineProgress.coerceIn(0f, 1f),
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
private fun BoardCellTile(
    occupant: Player,
    pieceStyle: PieceStyle,
    boardStyle: BoardStyle,
    tileRadius: Dp,
    playerXColor: Color,
    playerOColor: Color,
    isWinning: Boolean,
    isFading: Boolean,
    isHint: Boolean,
    hintPulse: Float,
    fadeRingPulse: Float,
    enabled: Boolean,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeAccent = when (occupant) {
        Player.X -> playerXColor
        Player.O -> playerOColor
        Player.NONE -> MaterialTheme.colorScheme.primary
    }

    val baseTileColor = when (boardStyle) {
        BoardStyle.SOFT_TONAL -> MaterialTheme.colorScheme.surfaceContainerLowest
        BoardStyle.CRISP_HAIRLINE -> MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.45f)
        BoardStyle.PAPER_GRID -> MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
        BoardStyle.GLASSY_MIST -> MaterialTheme.colorScheme.surface.copy(alpha = 0.56f)
    }

    val safeHintPulse = hintPulse.coerceIn(0f, 1f)
    val safeFadeRingPulse = fadeRingPulse.coerceIn(0f, 1f)

    val tileColor by animateColorAsState(
        targetValue = when {
            isWinning -> activeAccent.copy(alpha = 0.20f)
            isHint -> MaterialTheme.colorScheme.tertiary.copy(alpha = (0.14f + 0.12f * safeHintPulse).coerceIn(0f, 1f))
            isFading -> activeAccent.copy(alpha = 0.10f)
            else -> baseTileColor
        },
        animationSpec = MotionTokens.fastEffectsSpec(),
        label = "tileColor",
    )

    val tileBorder: BorderStroke? = when {
        isWinning -> BorderStroke(2.dp, activeAccent.copy(alpha = 0.72f))
        isFading -> BorderStroke(2.dp, activeAccent.copy(alpha = safeFadeRingPulse))
        isHint -> BorderStroke(1.8.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = safeHintPulse))
        boardStyle == BoardStyle.CRISP_HAIRLINE -> BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        boardStyle == BoardStyle.PAPER_GRID -> BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.18f))
        boardStyle == BoardStyle.GLASSY_MIST -> BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f))
        else -> null
    }

    // Spring-animate mark entry smoothly from 0 -> 1 whenever a cell transitions from NONE to X/O
    val rawPieceProgress by animateFloatAsState(
        targetValue = if (occupant != Player.NONE) 1f else 0f,
        animationSpec = MotionTokens.fastSpatialSpec(),
        label = "pieceProgress",
    )
    val pieceProgress = if (rawPieceProgress.isFinite()) rawPieceProgress.coerceIn(0f, 1.15f) else 0f

    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(tileRadius))
            .background(tileColor)
            .then(
                if (tileBorder != null) {
                    Modifier.border(tileBorder, RoundedCornerShape(tileRadius))
                } else {
                    Modifier
                },
            )
            .expressivePress(
                interactionSource = interactionSource,
                enabled = enabled,
                pressedScale = 0.91f,
            )
            .semantics { this.contentDescription = contentDescription }
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (occupant != Player.NONE && pieceProgress > 0.01f) {
            GamePieceCanvas(
                player = occupant,
                style = pieceStyle,
                color = if (occupant == Player.X) playerXColor else playerOColor,
                secondaryColor = if (occupant == Player.X) playerOColor else playerXColor,
                progress = pieceProgress.coerceIn(0f, 1f),
                isFading = isFading,
                isWinning = isWinning,
                modifier = Modifier
                    .fillMaxSize()
                    .scale(pieceProgress.coerceIn(0.2f, 1.12f))
                    .padding(if (isWinning) 6.dp else 10.dp),
            )
        } else if (isHint) {
            SparkleIcon(
                modifier = Modifier
                    .size(22.dp)
                    .scale(0.85f + 0.25f * safeHintPulse)
                    .alpha(safeHintPulse),
                tint = MaterialTheme.colorScheme.tertiary,
            )
        }
    }
}

@Composable
private fun ToolbarActionButton(
    enabled: Boolean,
    contentDescription: String,
    onClick: () -> Unit,
    highlighted: Boolean = false,
    icon: @Composable (Color) -> Unit,
) {
    val containerColor = if (highlighted) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        Color.Transparent
    }
    val tint = when {
        !enabled -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.32f)
        highlighted -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    IconButton(
        onClick = onClick,
        enabled = enabled,
        colors = IconButtonDefaults.iconButtonColors(
            containerColor = containerColor,
            contentColor = tint,
        ),
        modifier = Modifier
            .size(44.dp)
            .semantics { this.contentDescription = contentDescription },
    ) {
        icon(tint)
    }
}

internal fun variantLabel(variant: BoardVariant, isBengali: Boolean): String = when (variant) {
    BoardVariant.CLASSIC_3X3 -> if (isBengali) "৩×৩ ক্লাসিক" else "3×3 Classic"
    BoardVariant.DECAY_3X3 -> if (isBengali) "৩×৩ অসীম" else "3×3 Infinite"
    BoardVariant.EXTENDED_4X4 -> if (isBengali) "৪×৪ কুইক" else "4×4 Quick"
    BoardVariant.STRATEGY_5X5 -> if (isBengali) "৫×৫ স্ট্র্যাটেজি" else "5×5 Strategy"
}

internal fun difficultyLabel(difficulty: Difficulty, isBengali: Boolean): String = when (difficulty) {
    Difficulty.EASY -> if (isBengali) "সহজ" else "Easy"
    Difficulty.MEDIUM -> if (isBengali) "মাঝারি" else "Medium"
    Difficulty.HARD -> if (isBengali) "কঠিন" else "Hard"
    Difficulty.UNBEATABLE -> if (isBengali) "বিশেষজ্ঞ" else "Expert"
}

private fun Color.luminance(): Float = 0.299f * red + 0.587f * green + 0.114f * blue
