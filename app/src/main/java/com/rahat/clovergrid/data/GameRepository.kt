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
        val raw = prefs.getString(KEY_SETTINGS, null) ?: return UserSettings()
        return runCatching {
            val json = JSONObject(raw)
            UserSettings(
                paletteId = json.optString("paletteId", "coral").ifBlank { "coral" },
                darkMode = json.optBoolean("darkMode", false),
                pieceStyle = PieceStyle.fromNameOrDefault(json.optString("pieceStyle")),
                boardStyle = BoardStyle.fromNameOrDefault(json.optString("boardStyle")),
                language = AppLanguage.fromNameOrDefault(json.optString("language")),
                soundEnabled = json.optBoolean("soundEnabled", true),
                soundVolume = json.optDouble("soundVolume", 0.65).toFloat().coerceIn(0f, 1f),
                hapticsEnabled = json.optBoolean("hapticsEnabled", true),
                hapticsIntensity = json.optDouble("hapticsIntensity", 0.75).toFloat().coerceIn(0f, 1f),
                showHints = json.optBoolean("showHints", true),
                playerXName = json.optString("playerXName", "Player X"),
                playerOName = json.optString("playerOName", "Player O"),
                aiStartsWhenRandom = json.optBoolean("aiStartsWhenRandom", false),
                defaultVariant = BoardVariant.fromNameOrDefault(json.optString("defaultVariant")),
                defaultDifficulty = Difficulty.fromNameOrDefault(json.optString("defaultDifficulty")),
                defaultMode = GameMode.fromNameOrDefault(json.optString("defaultMode"))
            )
        }.getOrDefault(UserSettings())
    }

    /**
     * Persists [settings] asynchronously.
     */
    fun saveSettings(settings: UserSettings) {
        val json = JSONObject().apply {
            put("paletteId", settings.paletteId)
            put("darkMode", settings.darkMode)
            put("pieceStyle", settings.pieceStyle.name)
            put("boardStyle", settings.boardStyle.name)
            put("language", settings.language.name)
            put("soundEnabled", settings.soundEnabled)
            put("soundVolume", settings.soundVolume.toDouble())
            put("hapticsEnabled", settings.hapticsEnabled)
            put("hapticsIntensity", settings.hapticsIntensity.toDouble())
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

    // -------------------------------------------------------------------------
    // Mode Statistics
    // -------------------------------------------------------------------------

    /**
     * Loads the full map of mode/variant/difficulty keys to [ModeStats].
     */
    fun loadStats(): Map<String, ModeStats> {
        val raw = prefs.getString(KEY_STATS, null) ?: return emptyMap()
        return runCatching {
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

    /**
     * Updates [currentStats] with the outcome of [summary], persists the updated map, and
     * returns the new map snapshot.
     */
    fun recordMatchStats(
        currentStats: Map<String, ModeStats>,
        summary: MatchSummary
    ): Map<String, ModeStats> {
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
        return nextMap
    }

    /**
     * Removes all persisted statistics.
     */
    fun clearStats() {
        prefs.edit().remove(KEY_STATS).apply()
    }

    // -------------------------------------------------------------------------
    // Match History & Replays
    // -------------------------------------------------------------------------

    /**
     * Loads up to [MAX_HISTORY_SIZE] completed matches ordered newest-first.
     */
    fun loadHistory(): List<MatchSummary> {
        val raw = prefs.getString(KEY_HISTORY, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            val list = ArrayList<MatchSummary>(array.length())
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                list.add(parseMatchSummary(obj))
            }
            list
        }.getOrDefault(emptyList())
    }

    /**
     * Persists [history], trimming older records beyond [MAX_HISTORY_SIZE].
     */
    fun saveHistory(history: List<MatchSummary>) {
        val trimmed = history.take(MAX_HISTORY_SIZE)
        val array = JSONArray()
        for (summary in trimmed) {
            array.put(serializeMatchSummary(summary))
        }
        prefs.edit().putString(KEY_HISTORY, array.toString()).apply()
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
        prefs.edit().remove(KEY_HISTORY).apply()
    }

    // -------------------------------------------------------------------------
    // Achievements
    // -------------------------------------------------------------------------

    /**
     * Loads persisted achievement progress merged against [AchievementsEngine.definitions]
     * so newly added achievements always appear cleanly.
     */
    fun loadAchievements(): List<AchievementProgress> {
        val raw = prefs.getString(KEY_ACHIEVEMENTS, null)
        val savedById = HashMap<String, AchievementProgress>()

        if (raw != null) {
            runCatching {
                val array = JSONArray(raw)
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val id = obj.optString("id")
                    if (id.isBlank()) continue
                    val unlockedAt = if (obj.isNull("unlockedAtMs")) null else obj.optLong("unlockedAtMs")
                    savedById[id] = AchievementProgress(
                        id = id,
                        current = obj.optInt("current", 0),
                        unlocked = obj.optBoolean("unlocked", false),
                        unlockedAtMs = unlockedAt
                    )
                }
            }
        }

        return AchievementsEngine.definitions.map { def ->
            savedById[def.id] ?: AchievementProgress(
                id = def.id,
                current = 0,
                unlocked = false,
                unlockedAtMs = null
            )
        }
    }

    /**
     * Persists [achievements] progress.
     */
    fun saveAchievements(achievements: List<AchievementProgress>) {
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

    /**
     * Clears stats, match history, and achievement progress while preserving user settings.
     */
    fun clearProgressData() {
        prefs.edit()
            .remove(KEY_STATS)
            .remove(KEY_HISTORY)
            .remove(KEY_ACHIEVEMENTS)
            .apply()
    }

    /**
     * Clears every key stored by Clover Grid.
     */
    fun resetAllData() {
        prefs.edit().clear().apply()
    }

    // -------------------------------------------------------------------------
    // JSON Helpers
    // -------------------------------------------------------------------------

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
            put("playerXName", summary.playerXName)
            put("playerOName", summary.playerOName)
        }
    }

    private fun parseMatchSummary(obj: JSONObject): MatchSummary {
        val movesArray = obj.optJSONArray("moves") ?: JSONArray()
        val moves = ArrayList<MoveRecord>(movesArray.length())
        for (i in 0 until movesArray.length()) {
            val m = movesArray.optJSONObject(i) ?: continue
            val faded = if (m.isNull("fadedIndex")) null else m.optInt("fadedIndex")
            moves.add(
                MoveRecord(
                    player = Player.fromNameOrNone(m.optString("player")),
                    index = m.optInt("index", 0),
                    row = m.optInt("row", 0),
                    col = m.optInt("col", 0),
                    timestampMs = m.optLong("timestampMs", 0L),
                    fadedIndex = faded
                )
            )
        }

        return MatchSummary(
            id = obj.optString("id").ifBlank { createMatchId() },
            mode = GameMode.fromNameOrDefault(obj.optString("mode")),
            variant = BoardVariant.fromNameOrDefault(obj.optString("variant")),
            difficulty = Difficulty.fromNameOrDefault(obj.optString("difficulty")),
            winner = Player.fromNameOrNone(obj.optString("winner")),
            moveCount = obj.optInt("moveCount", moves.size),
            durationMs = obj.optLong("durationMs", 0L),
            timestampMs = obj.optLong("timestampMs", 0L),
            moves = moves,
            playerXName = obj.optString("playerXName", "Player X"),
            playerOName = obj.optString("playerOName", "Player O")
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
