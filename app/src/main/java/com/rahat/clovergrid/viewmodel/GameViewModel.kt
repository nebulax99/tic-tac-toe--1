package com.rahat.clovergrid.viewmodel

import android.app.Application
import android.view.View
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.rahat.clovergrid.audio.FeedbackManager
import com.rahat.clovergrid.audio.HapticPattern
import com.rahat.clovergrid.audio.SoundEffect
import com.rahat.clovergrid.data.AchievementDef
import com.rahat.clovergrid.data.AppLanguage
import com.rahat.clovergrid.data.AppTab
import com.rahat.clovergrid.data.BoardStyle
import com.rahat.clovergrid.data.BoardVariant
import com.rahat.clovergrid.data.Difficulty
import com.rahat.clovergrid.data.GameMode
import com.rahat.clovergrid.data.GameRepository
import com.rahat.clovergrid.data.GameUiState
import com.rahat.clovergrid.data.MatchSummary
import com.rahat.clovergrid.data.ModeStats
import com.rahat.clovergrid.data.MoveRecord
import com.rahat.clovergrid.data.PieceStyle
import com.rahat.clovergrid.data.Player
import com.rahat.clovergrid.data.UserSettings
import com.rahat.clovergrid.data.buildStatsKey
import com.rahat.clovergrid.engine.AchievementsEngine
import com.rahat.clovergrid.engine.AiEngine
import com.rahat.clovergrid.engine.GameEngine
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = GameRepository(application.applicationContext)
    val feedbackManager = FeedbackManager(application.applicationContext)

    private val _uiState = MutableStateFlow(createInitialState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private val _selectedReplayMatch = MutableStateFlow<MatchSummary?>(null)
    val selectedReplayMatch: StateFlow<MatchSummary?> = _selectedReplayMatch.asStateFlow()

    private var xQueue: List<Int> = emptyList()
    private var oQueue: List<Int> = emptyList()

    private var aiJob: Job? = null
    private var hintJob: Job? = null
    private var bannerJob: Job? = null

    private fun createInitialState(): GameUiState {
        return try {
            val settings = repository.loadSettings()
            runCatching { syncFeedbackSettings(settings) }
            val stats = repository.loadStats()
            val history = repository.loadHistory()
            val achievements = repository.loadAchievements().ifEmpty {
                AchievementsEngine.createInitialProgress()
            }
            val variant = settings.defaultVariant
            GameUiState(
                board = GameEngine.createEmptyBoard(variant),
                activePlayer = Player.X,
                fadingXIndex = null,
                fadingOIndex = null,
                winResult = null,
                moves = emptyList(),
                redoStack = emptyList(),
                hintIndex = null,
                isAiThinking = false,
                mode = settings.defaultMode,
                difficulty = settings.defaultDifficulty,
                variant = variant,
                sessionWinsX = 0,
                sessionWinsO = 0,
                sessionDraws = 0,
                matchStartTimeMs = System.currentTimeMillis(),
                settings = settings,
                statsByKey = stats,
                history = history,
                achievements = achievements,
                newlyUnlockedAchievement = null,
                selectedTab = AppTab.PLAY
            )
        } catch (_: Throwable) {
            val defaultSettings = UserSettings()
            GameUiState(
                board = GameEngine.createEmptyBoard(defaultSettings.defaultVariant),
                activePlayer = Player.X,
                fadingXIndex = null,
                fadingOIndex = null,
                winResult = null,
                moves = emptyList(),
                redoStack = emptyList(),
                hintIndex = null,
                isAiThinking = false,
                mode = defaultSettings.defaultMode,
                difficulty = defaultSettings.defaultDifficulty,
                variant = defaultSettings.defaultVariant,
                sessionWinsX = 0,
                sessionWinsO = 0,
                sessionDraws = 0,
                matchStartTimeMs = System.currentTimeMillis(),
                settings = defaultSettings,
                statsByKey = emptyMap(),
                history = emptyList(),
                achievements = runCatching { AchievementsEngine.createInitialProgress() }.getOrDefault(emptyList()),
                newlyUnlockedAchievement = null,
                selectedTab = AppTab.PLAY
            )
        }
    }

    private fun syncFeedbackSettings(settings: UserSettings) {
        feedbackManager.soundEnabled = settings.soundEnabled
        feedbackManager.soundVolume = settings.soundVolume
        feedbackManager.hapticsEnabled = settings.hapticsEnabled
        feedbackManager.hapticsIntensity = settings.hapticsIntensity
    }

    fun selectTab(tab: AppTab, view: View? = null) {
        if (_uiState.value.selectedTab == tab) return
        feedbackManager.playFeedback(SoundEffect.BUTTON_CLICK, HapticPattern.BUTTON_TAP, view)
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun setMode(mode: GameMode, view: View? = null) {
        if (_uiState.value.mode == mode) return
        feedbackManager.playFeedback(SoundEffect.BUTTON_CLICK, HapticPattern.TOGGLE, view)
        aiJob?.cancel()
        xQueue = emptyList()
        oQueue = emptyList()
        val updatedSettings = _uiState.value.settings.copy(defaultMode = mode)
        _uiState.update { state ->
            resetBoardState(state.copy(mode = mode, settings = updatedSettings))
        }
        repository.saveSettings(updatedSettings)
    }

    fun setDifficulty(difficulty: Difficulty, view: View? = null) {
        if (_uiState.value.difficulty == difficulty) return
        feedbackManager.playFeedback(SoundEffect.BUTTON_CLICK, HapticPattern.TOGGLE, view)
        aiJob?.cancel()
        xQueue = emptyList()
        oQueue = emptyList()
        val updatedSettings = _uiState.value.settings.copy(defaultDifficulty = difficulty)
        _uiState.update { state ->
            resetBoardState(state.copy(difficulty = difficulty, settings = updatedSettings))
        }
        repository.saveSettings(updatedSettings)
    }

    fun setVariant(variant: BoardVariant, view: View? = null) {
        if (_uiState.value.variant == variant) return
        feedbackManager.playFeedback(SoundEffect.BUTTON_CLICK, HapticPattern.TOGGLE, view)
        aiJob?.cancel()
        xQueue = emptyList()
        oQueue = emptyList()
        val updatedSettings = _uiState.value.settings.copy(defaultVariant = variant)
        _uiState.update { state ->
            resetBoardState(state.copy(variant = variant, settings = updatedSettings))
        }
        repository.saveSettings(updatedSettings)
    }

    fun resetCurrentBoard(view: View? = null) {
        feedbackManager.playFeedback(SoundEffect.RESET_POP, HapticPattern.UNDO, view)
        aiJob?.cancel()
        xQueue = emptyList()
        oQueue = emptyList()
        _uiState.update { state -> resetBoardState(state, Player.X) }
    }

    fun startNewRound(view: View? = null) {
        feedbackManager.playFeedback(SoundEffect.RESET_POP, HapticPattern.BUTTON_TAP, view)
        aiJob?.cancel()
        xQueue = emptyList()
        oQueue = emptyList()
        _uiState.update { state ->
            val aiStarts = state.mode == GameMode.VS_AI &&
                state.settings.aiStartsWhenRandom &&
                ((state.sessionWinsX + state.sessionWinsO + state.sessionDraws) % 2 == 1)
            val starting = if (aiStarts) Player.O else Player.X
            resetBoardState(state, starting)
        }
        maybeScheduleAiMove()
    }

    private fun resetBoardState(
        state: GameUiState,
        startingPlayer: Player = Player.X
    ): GameUiState {
        return state.copy(
            board = GameEngine.createEmptyBoard(state.variant),
            activePlayer = startingPlayer,
            fadingXIndex = null,
            fadingOIndex = null,
            winResult = null,
            moves = emptyList(),
            redoStack = emptyList(),
            hintIndex = null,
            isAiThinking = false,
            matchStartTimeMs = System.currentTimeMillis()
        )
    }

    fun onCellTap(index: Int, view: View? = null) {
        val state = _uiState.value
        if (state.winResult != null || state.isAiThinking) return
        if (!GameEngine.isValidMove(state.board, state.variant, index)) {
            feedbackManager.playFeedback(SoundEffect.INVALID_THUD, HapticPattern.INVALID, view)
            return
        }
        if (state.mode == GameMode.VS_AI && state.activePlayer == Player.O) return

        try {
            performMove(index, view)
            maybeScheduleAiMove()
        } catch (_: IllegalArgumentException) {
            feedbackManager.playFeedback(SoundEffect.INVALID_THUD, HapticPattern.INVALID, view)
        } catch (_: Throwable) {
            _uiState.update { it.copy(isAiThinking = false) }
        }
    }

    private fun performMove(index: Int, view: View?) {
        val current = _uiState.value
        if (current.winResult != null) return
        val mover = current.activePlayer
        if (mover != Player.X && mover != Player.O) return
        if (!GameEngine.isValidMove(current.board, current.variant, index)) return

        val app = GameEngine.applyMove(
            board = current.board,
            variant = current.variant,
            player = mover,
            index = index,
            timestampMs = System.currentTimeMillis(),
            xQueue = xQueue,
            oQueue = oQueue
        )

        xQueue = app.xQueue
        oQueue = app.oQueue
        val newMoves = current.moves + app.moveRecord

        if (mover == Player.X) {
            feedbackManager.playFeedback(SoundEffect.TAP_CELL_X, HapticPattern.CELL_PLACE_X, view)
        } else {
            feedbackManager.playFeedback(SoundEffect.TAP_CELL_O, HapticPattern.CELL_PLACE_O, view)
        }

        val winResult = app.winResult
        var sessionWinsX = current.sessionWinsX
        var sessionWinsO = current.sessionWinsO
        var sessionDraws = current.sessionDraws
        var statsByKey = current.statsByKey
        var history = current.history
        var achievements = current.achievements
        var newlyUnlocked: AchievementDef? = null

        if (winResult != null) {
            when {
                winResult.isDraw -> {
                    sessionDraws += 1
                    feedbackManager.playFeedback(SoundEffect.DRAW_CHIME, HapticPattern.DRAW, view)
                }
                winResult.winner == Player.X -> {
                    sessionWinsX += 1
                    feedbackManager.playFeedback(SoundEffect.WIN_ARPEGGIO, HapticPattern.WIN, view)
                }
                winResult.winner == Player.O -> {
                    sessionWinsO += 1
                    val sfx = if (current.mode == GameMode.VS_AI) SoundEffect.LOSE_CHIME else SoundEffect.WIN_ARPEGGIO
                    val hap = if (current.mode == GameMode.VS_AI) HapticPattern.LOSE else HapticPattern.WIN
                    feedbackManager.playFeedback(sfx, hap, view)
                }
            }

            val statsKey = statsKeyFor(current.mode, current.variant, current.difficulty)
            val prev = statsByKey[statsKey] ?: ModeStats()
            val matchMoves = newMoves.size
            val updatedModeStats = when {
                winResult.isDraw -> prev.copy(
                    draws = prev.draws + 1,
                    currentStreak = 0,
                    totalMoves = prev.totalMoves + matchMoves,
                    variant = current.variant
                )
                winResult.winner == Player.X -> {
                    val newStreak = prev.currentStreak + 1
                    val best = maxOf(prev.bestStreak, newStreak)
                    val fastest = if (prev.fastestWinMoves == 0) matchMoves else minOf(prev.fastestWinMoves, matchMoves)
                    prev.copy(
                        winsX = prev.winsX + 1,
                        currentStreak = newStreak,
                        bestStreak = best,
                        totalMoves = prev.totalMoves + matchMoves,
                        fastestWinMoves = fastest,
                        variant = current.variant
                    )
                }
                else -> prev.copy(
                    winsO = prev.winsO + 1,
                    currentStreak = 0,
                    totalMoves = prev.totalMoves + matchMoves,
                    variant = current.variant
                )
            }
            statsByKey = statsByKey.toMutableMap().apply { put(statsKey, updatedModeStats) }
            repository.saveStats(statsByKey)

            val summary = MatchSummary(
                id = repository.createMatchId(),
                mode = current.mode,
                variant = current.variant,
                difficulty = current.difficulty,
                winner = if (winResult.isDraw) Player.NONE else winResult.winner,
                moveCount = matchMoves,
                durationMs = (System.currentTimeMillis() - current.matchStartTimeMs).coerceAtLeast(1000L),
                timestampMs = System.currentTimeMillis(),
                moves = newMoves,
                playerXName = current.settings.playerXName,
                playerOName = if (current.mode == GameMode.VS_AI) "AI (${current.difficulty.name})" else current.settings.playerOName,
                winningLine = winResult.winningLine
            )
            history = repository.addMatchSummary(history, summary)

            val eval = AchievementsEngine.evaluateAfterMatch(
                existing = achievements,
                statsByKey = statsByKey,
                history = history,
                latestMatch = summary
            )
            achievements = eval.updatedProgress
            newlyUnlocked = eval.newlyUnlocked.firstOrNull()
            repository.saveAchievements(achievements)
            if (newlyUnlocked != null) {
                scheduleAchievementBannerDismiss()
            }
        }

        _uiState.update { state ->
            state.copy(
                board = app.board,
                activePlayer = app.nextPlayer,
                fadingXIndex = app.fadingXIndex,
                fadingOIndex = app.fadingOIndex,
                winResult = winResult,
                moves = newMoves,
                redoStack = emptyList(),
                hintIndex = null,
                isAiThinking = false,
                sessionWinsX = sessionWinsX,
                sessionWinsO = sessionWinsO,
                sessionDraws = sessionDraws,
                statsByKey = statsByKey,
                history = history,
                achievements = achievements,
                newlyUnlockedAchievement = newlyUnlocked ?: state.newlyUnlockedAchievement
            )
        }
    }

    private fun maybeScheduleAiMove() {
        val state = _uiState.value
        if (state.mode != GameMode.VS_AI) return
        if (state.winResult != null) return
        if (state.activePlayer != Player.O) return

        aiJob?.cancel()
        aiJob = viewModelScope.launch {
            _uiState.update { it.copy(isAiThinking = true) }
            try {
                delay(360L)
                val snap = _uiState.value
                val xq = xQueue
                val oq = oQueue
                val chosen = withContext(Dispatchers.Default) {
                    AiEngine.chooseMove(
                        board = snap.board,
                        variant = snap.variant,
                        aiPlayer = Player.O,
                        difficulty = snap.difficulty,
                        xQueue = xq,
                        oQueue = oq
                    )
                }
                if (chosen != null && _uiState.value.winResult == null && _uiState.value.activePlayer == Player.O) {
                    performMove(chosen, view = null)
                } else {
                    _uiState.update { it.copy(isAiThinking = false) }
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (_: Throwable) {
                _uiState.update { it.copy(isAiThinking = false) }
            }
        }
    }

    fun undoMove(view: View? = null) {
        val state = _uiState.value
        if (state.moves.isEmpty() || state.isAiThinking || state.winResult != null) return
        feedbackManager.playFeedback(SoundEffect.UNDO_WHOOSH, HapticPattern.UNDO, view)
        aiJob?.cancel()

        val stepsToUndo = if (state.mode == GameMode.VS_AI && state.moves.size >= 2 && state.activePlayer == Player.X && state.winResult == null) 2 else 1
        var board = state.board
        var moves = state.moves
        var lastActivePlayer: Player? = null
        val popped = mutableListOf<MoveRecord>()

        repeat(stepsToUndo.coerceAtMost(moves.size)) {
            val undone = GameEngine.undoMove(
                board = board,
                variant = state.variant,
                moves = moves,
                xQueue = xQueue,
                oQueue = oQueue
            )
            undone.undoneMove?.let { popped.add(0, it) }
            board = undone.board
            moves = undone.moves
            lastActivePlayer = undone.activePlayer
            xQueue = undone.xQueue
            oQueue = undone.oQueue
        }

        val fadingX = if (state.variant.isDecayMode) GameEngine.computeDecayNextToExpire(xQueue) else null
        val fadingO = if (state.variant.isDecayMode) GameEngine.computeDecayNextToExpire(oQueue) else null
        val nextActive = lastActivePlayer ?: if (moves.isEmpty()) Player.X else moves.last().player.other()

        _uiState.update {
            it.copy(
                board = board,
                activePlayer = nextActive,
                fadingXIndex = fadingX,
                fadingOIndex = fadingO,
                winResult = null,
                moves = moves,
                redoStack = popped + it.redoStack,
                hintIndex = null,
                isAiThinking = false
            )
        }
    }

    fun requestHint(view: View? = null) {
        val state = _uiState.value
        if (!state.settings.showHints || state.winResult != null || state.isAiThinking) return
        if (state.mode == GameMode.VS_AI && state.activePlayer == Player.O) return
        feedbackManager.playFeedback(SoundEffect.BUTTON_CLICK, HapticPattern.BUTTON_TAP, view)

        val xq = xQueue
        val oq = oQueue
        val expectedMoves = state.moves.size
        val expectedVariant = state.variant
        hintJob?.cancel()
        hintJob = viewModelScope.launch {
            try {
                val best = withContext(Dispatchers.Default) {
                    AiEngine.getBestMoveHint(
                        board = state.board,
                        variant = state.variant,
                        player = state.activePlayer,
                        xQueue = xq,
                        oQueue = oq
                    )
                }
                _uiState.update { cur ->
                    if (cur.winResult == null && cur.moves.size == expectedMoves && cur.variant == expectedVariant) {
                        cur.copy(hintIndex = best)
                    } else cur
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (_: Throwable) {
                // Ignore hint calculation failures safely.
            }
        }
    }

    fun applySettings(updated: UserSettings, view: View? = null) {
        val previous = _uiState.value.settings
        syncFeedbackSettings(updated)
        repository.saveSettings(updated)
        if (updated.soundEnabled != previous.soundEnabled) {
            feedbackManager.playFeedback(
                if (updated.soundEnabled) SoundEffect.TOGGLE_ON else SoundEffect.TOGGLE_OFF,
                HapticPattern.TOGGLE,
                view
            )
        }
        _uiState.update { state ->
            state.copy(
                settings = updated,
                hintIndex = if (!updated.showHints) null else state.hintIndex
            )
        }
    }

    fun updatePalette(paletteId: String, view: View? = null) {
        feedbackManager.playFeedback(SoundEffect.BUTTON_CLICK, HapticPattern.BUTTON_TAP, view)
        applySettings(_uiState.value.settings.copy(paletteId = paletteId))
    }

    fun toggleDarkMode(enabled: Boolean, view: View? = null) {
        feedbackManager.playFeedback(if (enabled) SoundEffect.TOGGLE_ON else SoundEffect.TOGGLE_OFF, HapticPattern.TOGGLE, view)
        applySettings(_uiState.value.settings.copy(darkMode = enabled))
    }

    fun updatePieceStyle(style: PieceStyle, view: View? = null) {
        feedbackManager.playFeedback(SoundEffect.BUTTON_CLICK, HapticPattern.BUTTON_TAP, view)
        applySettings(_uiState.value.settings.copy(pieceStyle = style))
    }

    fun updateBoardStyle(style: BoardStyle, view: View? = null) {
        feedbackManager.playFeedback(SoundEffect.BUTTON_CLICK, HapticPattern.BUTTON_TAP, view)
        applySettings(_uiState.value.settings.copy(boardStyle = style))
    }

    fun updateLanguage(language: AppLanguage, view: View? = null) {
        feedbackManager.playFeedback(SoundEffect.BUTTON_CLICK, HapticPattern.TOGGLE, view)
        applySettings(_uiState.value.settings.copy(language = language))
    }

    fun toggleSound(view: View? = null) {
        val current = _uiState.value.settings
        val next = !current.soundEnabled
        applySettings(current.copy(soundEnabled = next), view)
    }

    fun clearHistory(view: View? = null) {
        feedbackManager.playFeedback(SoundEffect.UNDO_WHOOSH, HapticPattern.UNDO, view)
        repository.clearHistory()
        _uiState.update { it.copy(history = emptyList()) }
    }

    fun resetAllStats(view: View? = null) {
        feedbackManager.playFeedback(SoundEffect.UNDO_WHOOSH, HapticPattern.UNDO, view)
        repository.clearProgressData()
        _uiState.update {
            it.copy(
                statsByKey = emptyMap(),
                history = emptyList(),
                achievements = AchievementsEngine.createInitialProgress(),
                sessionWinsX = 0,
                sessionWinsO = 0,
                sessionDraws = 0
            )
        }
    }

    fun openReplay(summary: MatchSummary, view: View? = null) {
        feedbackManager.playFeedback(SoundEffect.BUTTON_CLICK, HapticPattern.BUTTON_TAP, view)
        _selectedReplayMatch.value = summary
    }

    fun closeReplay() {
        _selectedReplayMatch.value = null
    }

    fun dismissAchievementBanner() {
        _uiState.update { it.copy(newlyUnlockedAchievement = null) }
    }

    private fun scheduleAchievementBannerDismiss() {
        bannerJob?.cancel()
        bannerJob = viewModelScope.launch {
            delay(4000L)
            dismissAchievementBanner()
        }
    }

    private fun statsKeyFor(mode: GameMode, variant: BoardVariant, difficulty: Difficulty): String {
        return buildStatsKey(mode, variant, difficulty)
    }

    override fun onCleared() {
        super.onCleared()
        aiJob?.cancel()
        hintJob?.cancel()
        bannerJob?.cancel()
        feedbackManager.release()
    }
}
