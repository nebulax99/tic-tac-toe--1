package com.rahat.clovergrid

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rahat.clovergrid.data.AppLanguage
import com.rahat.clovergrid.data.AppTab
import com.rahat.clovergrid.data.GameUiState
import com.rahat.clovergrid.data.MatchSummary
import com.rahat.clovergrid.engine.AchievementsEngine
import com.rahat.clovergrid.ui.components.ExpressivePillNavBar
import com.rahat.clovergrid.ui.components.ScallopedBurstShape
import com.rahat.clovergrid.ui.components.TrophyIcon
import com.rahat.clovergrid.ui.screens.GameScreen
import com.rahat.clovergrid.ui.screens.ReplaySheet
import com.rahat.clovergrid.ui.screens.SettingsScreen
import com.rahat.clovergrid.ui.screens.StatsScreen
import com.rahat.clovergrid.ui.screens.ThemesScreen
import com.rahat.clovergrid.ui.theme.CloverGridTheme
import com.rahat.clovergrid.ui.theme.LocalExpressivePalette
import com.rahat.clovergrid.ui.theme.MotionTokens
import com.rahat.clovergrid.viewmodel.GameViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: GameViewModel = viewModel()
            val state by vm.uiState.collectAsState()
            val replayMatch by vm.selectedReplayMatch.collectAsState()

            CloverGridTheme(
                paletteId = state.settings.paletteId,
                darkTheme = state.settings.darkMode
            ) {
                CloverGridApp(
                    state = state,
                    replayMatch = replayMatch,
                    vm = vm
                )
            }
        }
    }
}

@Composable
private fun CloverGridApp(
    state: GameUiState,
    replayMatch: MatchSummary?,
    vm: GameViewModel
) {
    val palette = LocalExpressivePalette.current
    val view = LocalView.current
    val isBn = state.settings.language == AppLanguage.BENGALI

    val achievementPairs = remember(state.achievements) {
        val byId = state.achievements.associateBy { it.id }
        AchievementsEngine.definitions.map { def ->
            def to (byId[def.id] ?: com.rahat.clovergrid.data.AchievementProgress(
                id = def.id,
                current = 0,
                unlocked = false,
                unlockedAtMs = null
            ))
        }
    }
    val modeStatsList = remember(state.statsByKey) { state.statsByKey.values.toList() }
    val bestStreak = remember(modeStatsList) { modeStatsList.maxOfOrNull { it.bestStreak } ?: 0 }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                AnimatedContent(
                    targetState = state.selectedTab,
                    transitionSpec = {
                        fadeIn(MotionTokens.fastEffectsSpec()) togetherWith fadeOut(MotionTokens.fastEffectsSpec())
                    },
                    label = "tabTransition"
                ) { tab ->
                    when (tab) {
                        AppTab.PLAY -> GameScreen(
                            uiState = state,
                            settings = state.settings,
                            onCellClick = { vm.onCellTap(it, view) },
                            onModeChange = { vm.setMode(it, view) },
                            onVariantChange = { vm.setVariant(it, view) },
                            onDifficultyChange = { vm.setDifficulty(it, view) },
                            onUndo = { vm.undoMove(view) },
                            onHint = { vm.requestHint(view) },
                            onReset = { vm.resetCurrentBoard(view) },
                            onNewRound = { vm.startNewRound(view) },
                            onToggleSound = { vm.toggleSound(view) },
                            onNavigateThemes = { vm.selectTab(AppTab.THEMES, view) }
                        )
                        AppTab.STATS -> StatsScreen(
                            modeStats = modeStatsList,
                            achievements = achievementPairs,
                            recentMatches = state.history,
                            bestStreak = bestStreak,
                            language = state.settings.language,
                            onMatchClick = { vm.openReplay(it, view) }
                        )
                        AppTab.THEMES -> ThemesScreen(
                            settings = state.settings,
                            onPaletteChange = { vm.updatePalette(it, view) },
                            onDarkModeChange = { vm.toggleDarkMode(it, view) },
                            onPieceStyleChange = { vm.updatePieceStyle(it, view) },
                            onBoardStyleChange = { vm.updateBoardStyle(it, view) },
                            onLanguageChange = { vm.updateLanguage(it, view) }
                        )
                        AppTab.SETTINGS -> SettingsScreen(
                            settings = state.settings,
                            onSettingsChange = { vm.applySettings(it, view) },
                            onClearHistory = { vm.clearHistory(view) },
                            onResetStats = { vm.resetAllStats(view) }
                        )
                    }
                }
            }
        }

        // Bottom floating pill navigation bar
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 10.dp)
        ) {
            ExpressivePillNavBar(
                selectedTab = state.selectedTab,
                onTabSelected = { vm.selectTab(it, view) },
                labelProvider = { tab ->
                    if (isBn) {
                        when (tab) {
                            AppTab.PLAY -> "খেলা"
                            AppTab.STATS -> "পরিসংখ্যান"
                            AppTab.THEMES -> "থিম"
                            AppTab.SETTINGS -> "সেটিংস"
                        }
                    } else {
                        when (tab) {
                            AppTab.PLAY -> "Play"
                            AppTab.STATS -> "Stats"
                            AppTab.THEMES -> "Themes"
                            AppTab.SETTINGS -> "Settings"
                        }
                    }
                }
            )
        }

        // Achievement unlocked toast banner
        AnimatedVisibility(
            visible = state.newlyUnlockedAchievement != null,
            enter = slideInVertically { -it } + fadeIn(MotionTokens.fastEffectsSpec()),
            exit = slideOutVertically { -it } + fadeOut(MotionTokens.fastEffectsSpec()),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 12.dp, start = 20.dp, end = 20.dp)
        ) {
            val achievement = state.newlyUnlockedAchievement
            if (achievement != null) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = palette.resolvedHighlightContainer(state.settings.darkMode),
                    tonalElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .clickable { vm.dismissAchievementBanner() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(palette.colorScheme(state.settings.darkMode).primary, ScallopedBurstShape(12, 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            TrophyIcon(
                                tint = palette.resolvedSurfaceLowest(state.settings.darkMode),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isBn) "নতুন অ্যাচিভমেন্ট!" else "Achievement Unlocked!",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.colorScheme(state.settings.darkMode).primary
                            )
                            Text(
                                text = if (isBn) achievement.titleBn else achievement.titleEn,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Match Replay Modal Sheet
        val activeReplay = replayMatch
        if (activeReplay != null) {
            ReplaySheet(
                match = activeReplay,
                pieceStyle = state.settings.pieceStyle,
                boardStyle = state.settings.boardStyle,
                language = state.settings.language,
                onDismiss = { vm.closeReplay() }
            )
        }
    }
}
