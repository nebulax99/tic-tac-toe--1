package com.rahat.clovergrid.data

/**
 * Represents the occupant of a board cell or the winner of a match.
 */
enum class Player {
    X,
    O,
    NONE;

    /**
     * Returns the opposing player. Calling this on [NONE] returns [NONE].
     */
    fun other(): Player = when (this) {
        X -> O
        O -> X
        NONE -> NONE
    }

    /**
     * Returns the short single-character symbol used for display and serialization.
     */
    fun symbol(): String = when (this) {
        X -> "X"
        O -> "O"
        NONE -> ""
    }

    companion object {
        fun fromNameOrNone(value: String?): Player = when (value?.uppercase()) {
            "X" -> X
            "O" -> O
            else -> NONE
        }
    }
}

/**
 * Supported gameplay modes.
 */
enum class GameMode {
    VS_AI,
    LOCAL_2P;

    fun label(language: AppLanguage): String = when (language) {
        AppLanguage.ENGLISH -> when (this) {
            VS_AI -> "vs AI"
            LOCAL_2P -> "2 Players"
        }
        AppLanguage.BENGALI -> when (this) {
            VS_AI -> "এআই বনাম"
            LOCAL_2P -> "২ জন খেলোয়াড়"
        }
    }

    companion object {
        fun fromNameOrDefault(value: String?, fallback: GameMode = VS_AI): GameMode =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: fallback
    }
}

/**
 * AI difficulty levels available when playing [GameMode.VS_AI].
 */
enum class Difficulty {
    EASY,
    MEDIUM,
    HARD,
    UNBEATABLE;

    fun label(language: AppLanguage): String = when (language) {
        AppLanguage.ENGLISH -> when (this) {
            EASY -> "Easy"
            MEDIUM -> "Medium"
            HARD -> "Hard"
            UNBEATABLE -> "Unbeatable"
        }
        AppLanguage.BENGALI -> when (this) {
            EASY -> "সহজ"
            MEDIUM -> "মাঝারি"
            HARD -> "কঠিন"
            UNBEATABLE -> "অজেয়"
        }
    }

    companion object {
        fun fromNameOrDefault(value: String?, fallback: Difficulty = HARD): Difficulty =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: fallback
    }
}

/**
 * Board configurations and rule variants supported by Clover Grid.
 */
enum class BoardVariant(
    val size: Int,
    val winLength: Int,
    val isDecayMode: Boolean,
    val labelEn: String,
    val labelBn: String
) {
    CLASSIC_3X3(3, 3, false, "3×3 Classic", "৩×৩ ক্লাসিক"),
    DECAY_3X3(3, 3, true, "3×3 Infinite", "৩×৩ ইনফিনিট"),
    EXTENDED_4X4(4, 3, false, "4×4 Quick", "৪×৪ কুইক"),
    STRATEGY_5X5(5, 4, false, "5×5 Strategy", "৫×৫ স্ট্র্যাটেজি");

    /**
     * Total number of playable cells on this board.
     */
    val boardSize: Int
        get() = size

    val cellCount: Int
        get() = size * size

    /**
     * Returns the localized display label for the variant.
     */
    fun label(language: AppLanguage): String = when (language) {
        AppLanguage.ENGLISH -> labelEn
        AppLanguage.BENGALI -> labelBn
    }

    companion object {
        fun fromNameOrDefault(
            value: String?,
            fallback: BoardVariant = CLASSIC_3X3
        ): BoardVariant =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: fallback
    }
}

/**
 * Visual piece rendering styles.
 */
enum class PieceStyle {
    CLASSIC_ROUNDED,
    SCALLOP_CROSS,
    DIAMOND_HEART,
    STAR_CRESCENT,
    PETAL_CLOVER,
    MINIMAL_STROKE;

    fun label(language: AppLanguage): String = when (language) {
        AppLanguage.ENGLISH -> when (this) {
            CLASSIC_ROUNDED -> "Classic Rounded"
            SCALLOP_CROSS -> "Scallop Cross"
            DIAMOND_HEART -> "Diamond Heart"
            STAR_CRESCENT -> "Star & Crescent"
            PETAL_CLOVER -> "Petal Clover"
            MINIMAL_STROKE -> "Minimal Stroke"
        }
        AppLanguage.BENGALI -> when (this) {
            CLASSIC_ROUNDED -> "ক্লাসিক রাউন্ডেড"
            SCALLOP_CROSS -> "স্ক্যালপ ক্রস"
            DIAMOND_HEART -> "ডায়মন্ড হার্ট"
            STAR_CRESCENT -> "তারা ও চাঁদ"
            PETAL_CLOVER -> "ক্লোভার পাপড়ি"
            MINIMAL_STROKE -> "মিনিমাল স্ট্রোক"
        }
    }

    companion object {
        fun fromNameOrDefault(
            value: String?,
            fallback: PieceStyle = SCALLOP_CROSS
        ): PieceStyle =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: fallback
    }
}

/**
 * Visual surface styles for the game board container and grid lines.
 */
enum class BoardStyle {
    SOFT_TONAL,
    CRISP_HAIRLINE,
    PAPER_GRID,
    GLASSY_MIST;

    fun label(language: AppLanguage): String = when (language) {
        AppLanguage.ENGLISH -> when (this) {
            SOFT_TONAL -> "Soft Tonal"
            CRISP_HAIRLINE -> "Crisp Hairline"
            PAPER_GRID -> "Paper Grid"
            GLASSY_MIST -> "Glassy Mist"
        }
        AppLanguage.BENGALI -> when (this) {
            SOFT_TONAL -> "সফট টোনাল"
            CRISP_HAIRLINE -> "ক্রিস্প হেয়ারলাইন"
            PAPER_GRID -> "পেপার গ্রিড"
            GLASSY_MIST -> "গ্লাসি মিস্ট"
        }
    }

    companion object {
        fun fromNameOrDefault(
            value: String?,
            fallback: BoardStyle = SOFT_TONAL
        ): BoardStyle =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: fallback
    }
}

/**
 * Supported UI localization languages.
 */
enum class AppLanguage {
    ENGLISH,
    BENGALI;

    val localeCode: String
        get() = when (this) {
            ENGLISH -> "en"
            BENGALI -> "bn"
        }

    companion object {
        fun fromNameOrDefault(
            value: String?,
            fallback: AppLanguage = ENGLISH
        ): AppLanguage =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: fallback
    }
}

/**
 * Top-level navigation destinations in the app.
 */
enum class AppTab {
    PLAY,
    STATS,
    THEMES,
    SETTINGS
}

/**
 * Zero-based row/column coordinate inside a square board.
 */
data class CellCoord(
    val row: Int,
    val col: Int
) {
    /**
     * Converts this coordinate into a flat row-major cell index for a square board of [boardSize].
     */
    fun toIndex(boardSize: Int): Int = row * boardSize + col
}

/**
 * Immutable record of a single move made during a match.
 *
 * @property fadedIndex Optional index of an older mark automatically expired during this move
 * in [BoardVariant.DECAY_3X3] mode.
 */
data class MoveRecord(
    val player: Player,
    val index: Int,
    val row: Int,
    val col: Int,
    val timestampMs: Long,
    val fadedIndex: Int? = null
)

/**
 * Terminal evaluation of a board state.
 */
data class WinResult(
    val winner: Player,
    val winningLine: List<Int>,
    val isDraw: Boolean
)

/**
 * Persisted summary of a completed match, including the full ordered move log for replay.
 */
data class MatchSummary(
    val id: String,
    val mode: GameMode,
    val variant: BoardVariant,
    val difficulty: Difficulty,
    val winner: Player,
    val moveCount: Int,
    val durationMs: Long,
    val timestampMs: Long,
    val moves: List<MoveRecord>,
    val playerXName: String,
    val playerOName: String,
    val winningLine: List<Int> = emptyList()
)

/**
 * Aggregated win/loss/streak statistics for a specific mode, variant, and difficulty tuple.
 */
data class ModeStats(
    val winsX: Int = 0,
    val winsO: Int = 0,
    val draws: Int = 0,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val totalMoves: Int = 0,
    val fastestWinMoves: Int = 0,
    val variant: BoardVariant = BoardVariant.CLASSIC_3X3
) {
    val wins: Int
        get() = winsX

    val losses: Int
        get() = winsO

    val totalGames: Int
        get() = winsX + winsO + draws

    val winRateX: Float
        get() = if (totalGames == 0) 0f else winsX.toFloat() / totalGames.toFloat()

    val averageMoves: Float
        get() = if (totalGames == 0) 0f else totalMoves.toFloat() / totalGames.toFloat()
}

/**
 * Static definition of an unlockable achievement.
 */
data class AchievementDef(
    val id: String,
    val titleEn: String,
    val titleBn: String,
    val descEn: String,
    val descBn: String,
    val targetProgress: Int,
    val iconKey: String
) {
    fun title(language: AppLanguage): String = when (language) {
        AppLanguage.ENGLISH -> titleEn
        AppLanguage.BENGALI -> titleBn
    }

    fun description(language: AppLanguage): String = when (language) {
        AppLanguage.ENGLISH -> descEn
        AppLanguage.BENGALI -> descBn
    }
}

/**
 * Runtime/persisted progress toward an [AchievementDef].
 */
data class AchievementProgress(
    val id: String,
    val current: Int,
    val unlocked: Boolean,
    val unlockedAtMs: Long?
)

/**
 * Persisted user preferences and visual customization options.
 */
data class UserSettings(
    val paletteId: String = "coral",
    val darkMode: Boolean = false,
    val pieceStyle: PieceStyle = PieceStyle.SCALLOP_CROSS,
    val boardStyle: BoardStyle = BoardStyle.SOFT_TONAL,
    val language: AppLanguage = AppLanguage.ENGLISH,
    val soundEnabled: Boolean = true,
    val soundVolume: Float = 0.65f,
    val hapticsEnabled: Boolean = true,
    val hapticsIntensity: Float = 0.75f,
    val showHints: Boolean = true,
    val playerXName: String = "Player X",
    val playerOName: String = "Player O",
    val aiStartsWhenRandom: Boolean = false,
    val defaultVariant: BoardVariant = BoardVariant.CLASSIC_3X3,
    val defaultDifficulty: Difficulty = Difficulty.HARD,
    val defaultMode: GameMode = GameMode.VS_AI
) {
    val hapticIntensity: Float
        get() = hapticsIntensity
}

/**
 * Complete immutable UI state snapshot observed by Compose screens.
 */
data class GameUiState(
    val board: List<Player> = emptyBoard(BoardVariant.CLASSIC_3X3),
    val activePlayer: Player = Player.X,
    val fadingXIndex: Int? = null,
    val fadingOIndex: Int? = null,
    val winResult: WinResult? = null,
    val moves: List<MoveRecord> = emptyList(),
    val redoStack: List<MoveRecord> = emptyList(),
    val hintIndex: Int? = null,
    val isAiThinking: Boolean = false,
    val mode: GameMode = GameMode.VS_AI,
    val difficulty: Difficulty = Difficulty.HARD,
    val variant: BoardVariant = BoardVariant.CLASSIC_3X3,
    val sessionWinsX: Int = 0,
    val sessionWinsO: Int = 0,
    val sessionDraws: Int = 0,
    val matchStartTimeMs: Long = 0L,
    val settings: UserSettings = UserSettings(),
    val statsByKey: Map<String, ModeStats> = emptyMap(),
    val history: List<MatchSummary> = emptyList(),
    val achievements: List<AchievementProgress> = emptyList(),
    val newlyUnlockedAchievement: AchievementDef? = null,
    val selectedTab: AppTab = AppTab.PLAY
) {
    /**
     * True when the current match has ended in either a win or a draw.
     */
    val isGameOver: Boolean
        get() = winResult != null

    /**
     * True when the user can undo at least one move.
     */
    val currentPlayer: Player
        get() = activePlayer

    val scoreX: Int
        get() = sessionWinsX

    val scoreO: Int
        get() = sessionWinsO

    val draws: Int
        get() = sessionDraws

    val moveHistory: List<MoveRecord>
        get() = moves

    val fadingIndex: Int?
        get() = if (activePlayer == Player.X) fadingXIndex else fadingOIndex

    val currentStreak: Int
        get() = statsByKey[buildStatsKey(mode, variant, difficulty)]?.currentStreak ?: 0

    val canUndo: Boolean
        get() = moves.isNotEmpty() && !isAiThinking

    /**
     * True when there is at least one undone move available to redo.
     */
    val canRedo: Boolean
        get() = redoStack.isNotEmpty() && !isAiThinking

    /**
     * Current display name for Player X.
     */
    val displayNameX: String
        get() = settings.playerXName.ifBlank { "Player X" }

    /**
     * Current display name for Player O (or the AI label in [GameMode.VS_AI]).
     */
    val displayNameO: String
        get() = if (mode == GameMode.VS_AI) {
            when (settings.language) {
                AppLanguage.ENGLISH -> "AI · ${difficulty.label(settings.language)}"
                AppLanguage.BENGALI -> "এআই · ${difficulty.label(settings.language)}"
            }
        } else {
            settings.playerOName.ifBlank { "Player O" }
        }
}

/**
 * Generates a deterministic map key for storing [ModeStats] entries.
 */
fun buildStatsKey(
    mode: GameMode,
    variant: BoardVariant,
    difficulty: Difficulty
): String {
    val diffPart = if (mode == GameMode.LOCAL_2P) "LOCAL" else difficulty.name
    return "${mode.name}|${variant.name}|$diffPart"
}

/**
 * Creates a fresh empty board list sized for [variant].
 */
fun emptyBoard(variant: BoardVariant): List<Player> =
    List(variant.cellCount) { Player.NONE }
