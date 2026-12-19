package com.rahat.clovergrid.data

import android.content.Context
import android.content.SharedPreferences
import com.rahat.clovergrid.engine.AchievementsEngine
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/**
 * Lightweight local persistence layer backed by [SharedPreferences] and [org.json].
 *
 * Stores user preferences, aggregated mode statistics, match history (up to [MAX_HISTORY_SIZE]
 * entries with full replay move logs), and unlocked achievement progress with zero third-party
 * database dependencies.
 */
class GameRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    /**
     * Generates a unique match identifier suitable for [MatchSummary.id].
     */
    fun createMatchId(): String = UUID.randomUUID().toString()

    // -------------------------------------------------------------------------
    // User Settings
    // -------------------------------------------------------------------------

    /**
     * Loads persisted [UserSettings], falling back gracefully to defaults for missing fields.
     */
    fun loadSettings(): UserSettings {
        return runCatching {
            val raw = prefs.getString(KEY_SETTINGS, null) ?: return UserSettings()
            val json = JSONObject(raw)
            val soundVol = json.optDouble("soundVolume", 0.65).toFloat()
            val hapticsInt = json.optDouble("hapticsIntensity", 0.75).toFloat()
            UserSettings(
                paletteId = json.optNonNullString("paletteId", "coral"),
                darkMode = json.optBoolean("darkMode", false),
                pieceStyle = PieceStyle.fromNameOrDefault(json.optNonNullString("pieceStyle")),
                boardStyle = BoardStyle.fromNameOrDefault(json.optNonNullString("boardStyle")),
                language = AppLanguage.fromNameOrDefault(json.optNonNullString("language")),
                soundEnabled = json.optBoolean("soundEnabled", true),
                soundVolume = if (soundVol.isFinite()) soundVol.coerceIn(0f, 1f) else 0.65f,
                hapticsEnabled = json.optBoolean("hapticsEnabled", true),
                hapticsIntensity = if (hapticsInt.isFinite()) hapticsInt.coerceIn(0f, 1f) else 0.75f,
                showHints = json.optBoolean("showHints", true),
                playerXName = json.optNonNullString("playerXName", "Player X"),
                playerOName = json.optNonNullString("playerOName", "Player O"),
                aiStartsWhenRandom = json.optBoolean("aiStartsWhenRandom", false),
                defaultVariant = BoardVariant.fromNameOrDefault(json.optNonNullString("defaultVariant")),
                defaultDifficulty = Difficulty.fromNameOrDefault(json.optNonNullString("defaultDifficulty")),
                defaultMode = GameMode.fromNameOrDefault(json.optNonNullString("defaultMode"))
            )
        }.getOrDefault(UserSettings())
    }

    /**
     * Persists [settings] asynchronously.
     */
    fun saveSettings(settings: UserSettings) {
        runCatching {
            val json = JSONObject().apply {
                put("paletteId", settings.paletteId)
                put("darkMode", settings.darkMode)
                put("pieceStyle", settings.pieceStyle.name)
                put("boardStyle", settings.boardStyle.name)
                put("language", settings.language.name)
                put("soundEnabled", settings.soundEnabled)
                put("soundVolume", if (settings.soundVolume.isFinite()) settings.soundVolume.toDouble() else 0.65)
                put("hapticsEnabled", settings.hapticsEnabled)
                put("hapticsIntensity", if (settings.hapticsIntensity.isFinite()) settings.hapticsIntensity.toDouble() else 0.75)
                put("showHints", settings.showHints)
                put("playerXName", settings.playerXName)
                put("playerOName", settings.playerOName)
                put("aiStartsWhenRandom", settings.aiStartsWhenRandom)
                put("defaultVariant", settings.defaultVariant.name)
                put("defaultDifficulty", settings.defaultDifficulty.name)
                put("defaultMode", settings.defaultMode.name)
            }
            prefs.edit().putString(KEY_SETTINGS, json.toString()).apply()
        }
    }

    // -------------------------------------------------------------------------
    // Mode Statistics
    // -------------------------------------------------------------------------

    /**
     * Loads the full map of mode/variant/difficulty keys to [ModeStats].
     */
    fun loadStats(): Map<String, ModeStats> {
        return runCatching {
            val raw = prefs.getString(KEY_STATS, null) ?: return emptyMap()
            val root = JSONObject(raw)
            val result = LinkedHashMap<String, ModeStats>(root.length())
            val keys = root.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val obj = root.optJSONObject(key) ?: continue
                result[key] = ModeStats(
                    winsX = obj.optInt("winsX", 0),
                    winsO = obj.optInt("winsO", 0),
                    draws = obj.optInt("draws", 0),
                    currentStreak = obj.optInt("currentStreak", 0),
                    bestStreak = obj.optInt("bestStreak", 0),
                    totalMoves = obj.optInt("totalMoves", 0),
                    fastestWinMoves = obj.optInt("fastestWinMoves", 0)
                )
            }
            result
        }.getOrDefault(emptyMap())
    }

    /**
     * Persists the full [statsByKey] map.
     */
    fun saveStats(statsByKey: Map<String, ModeStats>) {
        runCatching {
            val root = JSONObject()
            for ((key, stats) in statsByKey) {
                val obj = JSONObject().apply {
                    put("winsX", stats.winsX)
                    put("winsO", stats.winsO)
                    put("draws", stats.draws)
                    put("currentStreak", stats.currentStreak)
                    put("bestStreak", stats.bestStreak)
                    put("totalMoves", stats.totalMoves)
                    put("fastestWinMoves", stats.fastestWinMoves)
                }
                root.put(key, obj)
            }
            prefs.edit().putString(KEY_STATS, root.toString()).apply()
        }
    }

    /**
     * Updates [currentStats] with the outcome of [summary], persists the updated map, and
     * returns the new map snapshot.
     */
    fun recordMatchStats(
        currentStats: Map<String, ModeStats>,
        summary: MatchSummary
    ): Map<String, ModeStats> {
        return runCatching {
            val key = buildStatsKey(summary.mode, summary.variant, summary.difficulty)
            val existing = currentStats[key] ?: ModeStats()

            val nextWinsX = existing.winsX + if (summary.winner == Player.X) 1 else 0
            val nextWinsO = existing.winsO + if (summary.winner == Player.O) 1 else 0
            val nextDraws = existing.draws + if (summary.winner == Player.NONE) 1 else 0

            val nextCurrentStreak = when (summary.winner) {
                Player.X -> existing.currentStreak + 1
                else -> 0
            }
            val nextBestStreak = maxOf(existing.bestStreak, nextCurrentStreak)

            val nextFastest = if (summary.winner == Player.X && summary.moveCount > 0) {
                if (existing.fastestWinMoves == 0) summary.moveCount
                else minOf(existing.fastestWinMoves, summary.moveCount)
            } else {
                existing.fastestWinMoves
            }

            val updated = ModeStats(
                winsX = nextWinsX,
                winsO = nextWinsO,
                draws = nextDraws,
                currentStreak = nextCurrentStreak,
                bestStreak = nextBestStreak,
                totalMoves = existing.totalMoves + summary.moveCount,
                fastestWinMoves = nextFastest
            )

            val nextMap = currentStats.toMutableMap().apply { put(key, updated) }
            saveStats(nextMap)
            nextMap
        }.getOrDefault(currentStats)
    }

    /**
     * Removes all persisted statistics.
     */
    fun clearStats() {
        runCatching {
            prefs.edit().remove(KEY_STATS).apply()
        }
    }

    // -------------------------------------------------------------------------
    // Match History & Replays
    // -------------------------------------------------------------------------

    /**
     * Loads up to [MAX_HISTORY_SIZE] completed matches ordered newest-first.
     */
    fun loadHistory(): List<MatchSummary> {
        return runCatching {
            val raw = prefs.getString(KEY_HISTORY, null) ?: return emptyList()
            val array = JSONArray(raw)
            val list = ArrayList<MatchSummary>(array.length())
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                runCatching { parseMatchSummary(obj) }.getOrNull()?.let(list::add)
            }
            list
        }.getOrDefault(emptyList())
    }

    /**
     * Persists [history], trimming older records beyond [MAX_HISTORY_SIZE].
     */
    fun saveHistory(history: List<MatchSummary>) {
        runCatching {
            val trimmed = history.take(MAX_HISTORY_SIZE)
            val array = JSONArray()
            for (summary in trimmed) {
                array.put(serializeMatchSummary(summary))
            }
            prefs.edit().putString(KEY_HISTORY, array.toString()).apply()
        }
    }

    /**
     * Prepends [summary] to [currentHistory], enforces [MAX_HISTORY_SIZE], persists, and
     * returns the updated list.
     */
    fun addMatchSummary(
        currentHistory: List<MatchSummary>,
        summary: MatchSummary
    ): List<MatchSummary> {
        val updated = (listOf(summary) + currentHistory).take(MAX_HISTORY_SIZE)
        saveHistory(updated)
        return updated
    }

    /**
     * Removes all persisted match history entries.
     */
    fun clearHistory() {
        runCatching {
            prefs.edit().remove(KEY_HISTORY).apply()
        }
    }

    // -------------------------------------------------------------------------
    // Achievements
    // -------------------------------------------------------------------------

    /**
     * Loads persisted achievement progress merged against [AchievementsEngine.definitions]
     * so newly added achievements always appear cleanly.
     */
    fun loadAchievements(): List<AchievementProgress> {
        val savedById = HashMap<String, AchievementProgress>()

        runCatching {
            val raw = prefs.getString(KEY_ACHIEVEMENTS, null)
            if (raw != null) {
                val array = JSONArray(raw)
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val id = obj.optNonNullString("id")
                    if (id.isBlank()) continue
                    val unlockedAt = if (!obj.has("unlockedAtMs") || obj.isNull("unlockedAtMs")) {
                        null
                    } else {
                        obj.optLong("unlockedAtMs")
                    }
                    savedById[id] = AchievementProgress(
                        id = id,
                        current = obj.optInt("current", 0),
                        unlocked = obj.optBoolean("unlocked", false),
                        unlockedAtMs = unlockedAt
                    )
                }
            }
        }

        return runCatching {
            AchievementsEngine.definitions.map { def ->
                savedById[def.id] ?: AchievementProgress(
                    id = def.id,
                    current = 0,
                    unlocked = false,
                    unlockedAtMs = null
                )
            }
        }.getOrDefault(emptyList())
    }

    /**
     * Persists [achievements] progress.
     */
    fun saveAchievements(achievements: List<AchievementProgress>) {
        runCatching {
            val array = JSONArray()
            for (progress in achievements) {
                val obj = JSONObject().apply {
                    put("id", progress.id)
                    put("current", progress.current)
                    put("unlocked", progress.unlocked)
                    if (progress.unlockedAtMs != null) {
                        put("unlockedAtMs", progress.unlockedAtMs)
                    } else {
                        put("unlockedAtMs", JSONObject.NULL)
                    }
                }
                array.put(obj)
            }
            prefs.edit().putString(KEY_ACHIEVEMENTS, array.toString()).apply()
        }
    }

    /**
     * Clears stats, match history, and achievement progress while preserving user settings.
     */
    fun clearProgressData() {
        runCatching {
            prefs.edit()
                .remove(KEY_STATS)
                .remove(KEY_HISTORY)
                .remove(KEY_ACHIEVEMENTS)
                .apply()
        }
    }

    /**
     * Clears every key stored by Clover Grid.
     */
    fun resetAllData() {
        runCatching {
            prefs.edit().clear().apply()
        }
    }

    // -------------------------------------------------------------------------
    // JSON Helpers
    // -------------------------------------------------------------------------

    private fun JSONObject.optNonNullString(key: String, fallback: String = ""): String {
        if (!has(key) || isNull(key)) return fallback
        val value = optString(key, fallback)
        return if (value.isBlank() || value == "null") fallback else value
    }

    private fun serializeMatchSummary(summary: MatchSummary): JSONObject {
        val movesArray = JSONArray()
        for (move in summary.moves) {
            movesArray.put(
                JSONObject().apply {
                    put("player", move.player.name)
                    put("index", move.index)
                    put("row", move.row)
                    put("col", move.col)
                    put("timestampMs", move.timestampMs)
                    if (move.fadedIndex != null) {
                        put("fadedIndex", move.fadedIndex)
                    } else {
                        put("fadedIndex", JSONObject.NULL)
                    }
                }
            )
        }

        val winningLineArray = JSONArray()
        for (cellIndex in summary.winningLine) {
            winningLineArray.put(cellIndex)
        }

        return JSONObject().apply {
            put("id", summary.id)
            put("mode", summary.mode.name)
            put("variant", summary.variant.name)
            put("difficulty", summary.difficulty.name)
            put("winner", summary.winner.name)
            put("moveCount", summary.moveCount)
            put("durationMs", summary.durationMs)
            put("timestampMs", summary.timestampMs)
            put("moves", movesArray)
            put("winningLine", winningLineArray)
            put("playerXName", summary.playerXName)
            put("playerOName", summary.playerOName)
        }
    }

    private fun parseMatchSummary(obj: JSONObject): MatchSummary {
        val movesArray = obj.optJSONArray("moves") ?: JSONArray()
        val moves = ArrayList<MoveRecord>(movesArray.length())
        for (i in 0 until movesArray.length()) {
            val m = movesArray.optJSONObject(i) ?: continue
            val faded = if (!m.has("fadedIndex") || m.isNull("fadedIndex")) null else m.optInt("fadedIndex")
            moves.add(
                MoveRecord(
                    player = Player.fromNameOrNone(m.optNonNullString("player")),
                    index = m.optInt("index", 0),
                    row = m.optInt("row", 0),
                    col = m.optInt("col", 0),
                    timestampMs = m.optLong("timestampMs", 0L),
                    fadedIndex = faded
                )
            )
        }

        val winningLineArray = obj.optJSONArray("winningLine")
        val winningLine = if (winningLineArray != null) {
            ArrayList<Int>(winningLineArray.length()).apply {
                for (i in 0 until winningLineArray.length()) {
                    if (!winningLineArray.isNull(i)) {
                        add(winningLineArray.optInt(i))
                    }
                }
            }
        } else {
            emptyList()
        }

        return MatchSummary(
            id = obj.optNonNullString("id").ifBlank { createMatchId() },
            mode = GameMode.fromNameOrDefault(obj.optNonNullString("mode")),
            variant = BoardVariant.fromNameOrDefault(obj.optNonNullString("variant")),
            difficulty = Difficulty.fromNameOrDefault(obj.optNonNullString("difficulty")),
            winner = Player.fromNameOrNone(obj.optNonNullString("winner")),
            moveCount = obj.optInt("moveCount", moves.size),
            durationMs = obj.optLong("durationMs", 0L),
            timestampMs = obj.optLong("timestampMs", 0L),
            moves = moves,
            playerXName = obj.optNonNullString("playerXName", "Player X"),
            playerOName = obj.optNonNullString("playerOName", "Player O"),
            winningLine = winningLine
        )
    }

    companion object {
        private const val PREFS_NAME = "clover_grid_prefs"
        private const val KEY_SETTINGS = "settings_json"
        private const val KEY_STATS = "stats_json"
        private const val KEY_HISTORY = "history_json"
        private const val KEY_ACHIEVEMENTS = "achievements_json"

        /**
         * Maximum number of completed matches retained in history for replay and stats.
         */
        const val MAX_HISTORY_SIZE: Int = 60
    }
}
