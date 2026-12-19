package com.rahat.clovergrid.engine

import com.rahat.clovergrid.data.AchievementDef
import com.rahat.clovergrid.data.AchievementProgress
import com.rahat.clovergrid.data.BoardVariant
import com.rahat.clovergrid.data.Difficulty
import com.rahat.clovergrid.data.GameMode
import com.rahat.clovergrid.data.MatchSummary
import com.rahat.clovergrid.data.ModeStats
import com.rahat.clovergrid.data.Player

/**
 * Result of evaluating all achievements after a completed match.
 */
data class AchievementEvaluationResult(
    val updatedProgress: List<AchievementProgress>,
    val newlyUnlocked: List<AchievementDef>
)

/**
 * Defines and evaluates Clover Grid's 12 bilingual achievements.
 */
object AchievementsEngine {

    const val ID_FIRST_WIN = "first_win"
    const val ID_HAT_TRICK = "hat_trick"
    const val ID_GIANT_SLAYER = "giant_slayer"
    const val ID_DECAY_MASTER = "decay_master"
    const val ID_SPEED_DEMON = "speed_demon"
    const val ID_TACTICIAN = "tactician"
    const val ID_COMEBACK_KID = "comeback_kid"
    const val ID_GRANDMASTER_5X5 = "grandmaster_5x5"
    const val ID_DRAW_ARTIST = "draw_artist"
    const val ID_COLLECTOR = "collector"
    const val ID_MARATHON_PLAYER = "marathon_player"
    const val ID_LOCAL_RIVAL = "local_rival"

    /**
     * Ordered catalog of all 12 achievements supported by the app.
     */
    val definitions: List<AchievementDef> = listOf(
        AchievementDef(
            id = ID_FIRST_WIN,
            titleEn = "First Win",
            titleBn = "প্রথম জয়",
            descEn = "Win your very first match in any mode.",
            descBn = "যেকোনো মোডে আপনার প্রথম ম্যাচটি জিতুন।",
            targetProgress = 1,
            iconKey = "trophy"
        ),
        AchievementDef(
            id = ID_HAT_TRICK,
            titleEn = "Hat Trick",
            titleBn = "হ্যাটট্রিক",
            descEn = "Reach a 3-win streak in any single mode.",
            descBn = "যেকোনো এক মোডে টানা ৩টি ম্যাচ জিতুন।",
            targetProgress = 3,
            iconKey = "local_fire_department"
        ),
        AchievementDef(
            id = ID_GIANT_SLAYER,
            titleEn = "Giant Slayer",
            titleBn = "জায়ান্ট স্লেয়ার",
            descEn = "Defeat the Unbeatable AI at least once.",
            descBn = "অজেয় এআই-কে অন্তত একবার পরাজিত করুন।",
            targetProgress = 1,
            iconKey = "bolt"
        ),
        AchievementDef(
            id = ID_DECAY_MASTER,
            titleEn = "Decay Master",
            titleBn = "ডিকে মাস্টার",
            descEn = "Win 5 matches in 3×3 Infinite mode.",
            descBn = "৩×৩ ইনফিনিট মোডে ৫টি ম্যাচ জিতুন।",
            targetProgress = 5,
            iconKey = "all_inclusive"
        ),
        AchievementDef(
            id = ID_SPEED_DEMON,
            titleEn = "Speed Demon",
            titleBn = "স্পিড ডেমন",
            descEn = "Win a 3×3 match in 5 total moves or fewer.",
            descBn = "৩×৩ ম্যাচে ৫ বা তার কম চালে জিতুন।",
            targetProgress = 1,
            iconKey = "speed"
        ),
        AchievementDef(
            id = ID_TACTICIAN,
            titleEn = "Tactician",
            titleBn = "ট্যাকটিশিয়ান",
            descEn = "Win 3 matches in 4×4 Quick mode.",
            descBn = "৪×৪ কুইক মোডে ৩টি ম্যাচ জিতুন।",
            targetProgress = 3,
            iconKey = "grid_on"
        ),
        AchievementDef(
            id = ID_COMEBACK_KID,
            titleEn = "Comeback Kid",
            titleBn = "কামব্যাক কিড",
            descEn = "Win a match after losing the previous one.",
            descBn = "আগের ম্যাচ হারার পর ঠিক পরের ম্যাচটি জিতুন।",
            targetProgress = 1,
            iconKey = "trending_up"
        ),
        AchievementDef(
            id = ID_GRANDMASTER_5X5,
            titleEn = "5×5 Grandmaster",
            titleBn = "৫×৫ গ্র্যান্ডমাস্টার",
            descEn = "Win 5 matches in 5×5 Strategy mode.",
            descBn = "৫×৫ স্ট্র্যাটেজি মোডে ৫টি ম্যাচ জিতুন।",
            targetProgress = 5,
            iconKey = "military_tech"
        ),
        AchievementDef(
            id = ID_DRAW_ARTIST,
            titleEn = "Draw Artist",
            titleBn = "ড্র আর্টিস্ট",
            descEn = "Hold the AI to a draw 5 times.",
            descBn = "এআই-এর সাথে ৫টি ম্যাচ ড্র করুন।",
            targetProgress = 5,
            iconKey = "balance"
        ),
        AchievementDef(
            id = ID_COLLECTOR,
            titleEn = "Collector",
            titleBn = "কালেক্টর",
            descEn = "Complete a match on all 4 board variants.",
            descBn = "৪টি বোর্ড ভ্যারিয়েন্টের প্রতিটিতে একটি করে ম্যাচ খেলুন।",
            targetProgress = BoardVariant.entries.size,
            iconKey = "auto_awesome"
        ),
        AchievementDef(
            id = ID_MARATHON_PLAYER,
            titleEn = "Marathon Player",
            titleBn = "ম্যারাথন প্লেয়ার",
            descEn = "Complete 25 total matches.",
            descBn = "মোট ২৫টি ম্যাচ সম্পন্ন করুন।",
            targetProgress = 25,
            iconKey = "timer"
        ),
        AchievementDef(
            id = ID_LOCAL_RIVAL,
            titleEn = "Local Rival",
            titleBn = "লোকাল রাইভাল",
            descEn = "Play 5 matches in Local 2-Player mode.",
            descBn = "লোকাল ২-প্লেয়ার মোডে ৫টি ম্যাচ খেলুন।",
            targetProgress = 5,
            iconKey = "groups"
        )
    )

    private val definitionsById: Map<String, AchievementDef> = definitions.associateBy { it.id }

    /**
     * Looks up an [AchievementDef] by its unique [id].
     */
    fun getDefinition(id: String): AchievementDef? = definitionsById[id]

    /**
     * Returns a fresh list of locked progress items matching [definitions].
     */
    fun createInitialProgress(): List<AchievementProgress> =
        definitions.map { def ->
            AchievementProgress(
                id = def.id,
                current = 0,
                unlocked = false,
                unlockedAtMs = null
            )
        }

    /**
     * Evaluates progress for every achievement using aggregated [statsByKey] and [history].
     * Any achievement that transitions from locked to unlocked is returned in
     * [AchievementEvaluationResult.newlyUnlocked].
     */
    fun evaluateAfterMatch(
        existing: List<AchievementProgress>,
        statsByKey: Map<String, ModeStats>,
        history: List<MatchSummary>,
        latestMatch: MatchSummary? = null,
        nowMs: Long = System.currentTimeMillis()
    ): AchievementEvaluationResult {
        val existingById = existing.associateBy { it.id }

        val totalWinsX = statsByKey.values.sumOf { it.winsX }
        val totalGames = statsByKey.values.sumOf { it.totalGames }
        val bestStreak = statsByKey.values.maxOfOrNull { it.bestStreak } ?: 0

        val unbeatableWins = statsByKey.entries
            .filter { (key, _) ->
                key.startsWith("${GameMode.VS_AI.name}|") && key.endsWith("|${Difficulty.UNBEATABLE.name}")
            }
            .sumOf { it.value.winsX }

        val decayWins = statsByKey.entries
            .filter { (key, _) -> key.contains("|${BoardVariant.DECAY_3X3.name}|") }
            .sumOf { it.value.winsX }

        val extended4x4Wins = statsByKey.entries
            .filter { (key, _) -> key.contains("|${BoardVariant.EXTENDED_4X4.name}|") }
            .sumOf { it.value.winsX }

        val strategy5x5Wins = statsByKey.entries
            .filter { (key, _) -> key.contains("|${BoardVariant.STRATEGY_5X5.name}|") }
            .sumOf { it.value.winsX }

        val aiDraws = statsByKey.entries
            .filter { (key, _) -> key.startsWith("${GameMode.VS_AI.name}|") }
            .sumOf { it.value.draws }

        val local2pGames = statsByKey.entries
            .filter { (key, _) -> key.startsWith("${GameMode.LOCAL_2P.name}|") }
            .sumOf { it.value.totalGames }

        val variantsPlayed = mutableSetOf<BoardVariant>()
        for (key in statsByKey.keys) {
            val parts = key.split("|")
            if (parts.size >= 2) {
                val variant = BoardVariant.entries.firstOrNull { it.name == parts[1] }
                if (variant != null && (statsByKey[key]?.totalGames ?: 0) > 0) {
                    variantsPlayed.add(variant)
                }
            }
        }
        history.forEach { variantsPlayed.add(it.variant) }

        val speedWin = hasSpeedWin(history, latestMatch, statsByKey)
        val comebackWin = hasComebackWin(history)

        val rawProgressById = mapOf(
            ID_FIRST_WIN to totalWinsX,
            ID_HAT_TRICK to bestStreak,
            ID_GIANT_SLAYER to unbeatableWins,
            ID_DECAY_MASTER to decayWins,
            ID_SPEED_DEMON to if (speedWin) 1 else 0,
            ID_TACTICIAN to extended4x4Wins,
            ID_COMEBACK_KID to if (comebackWin) 1 else 0,
            ID_GRANDMASTER_5X5 to strategy5x5Wins,
            ID_DRAW_ARTIST to aiDraws,
            ID_COLLECTOR to variantsPlayed.size,
            ID_MARATHON_PLAYER to totalGames,
            ID_LOCAL_RIVAL to local2pGames
        )

        val updatedList = ArrayList<AchievementProgress>(definitions.size)
        val newlyUnlocked = ArrayList<AchievementDef>()

        for (def in definitions) {
            val prev = existingById[def.id]
            val rawValue = rawProgressById[def.id] ?: 0
            val clamped = rawValue.coerceIn(0, def.targetProgress)

            val wasUnlocked = prev?.unlocked == true
            val isUnlockedNow = wasUnlocked || clamped >= def.targetProgress
            val unlockedAt = when {
                wasUnlocked -> prev?.unlockedAtMs
                isUnlockedNow -> nowMs
                else -> null
            }

            if (!wasUnlocked && isUnlockedNow) {
                newlyUnlocked.add(def)
            }

            updatedList.add(
                AchievementProgress(
                    id = def.id,
                    current = if (isUnlockedNow) def.targetProgress else maxOf(prev?.current ?: 0, clamped),
                    unlocked = isUnlockedNow,
                    unlockedAtMs = unlockedAt
                )
            )
        }

        return AchievementEvaluationResult(
            updatedProgress = updatedList,
            newlyUnlocked = newlyUnlocked
        )
    }

    private fun hasSpeedWin(
        history: List<MatchSummary>,
        latestMatch: MatchSummary?,
        statsByKey: Map<String, ModeStats>
    ): Boolean {
        if (latestMatch != null &&
            latestMatch.winner == Player.X &&
            latestMatch.variant.size == 3 &&
            latestMatch.moveCount in 1..5
        ) {
            return true
        }
        if (history.any { it.winner == Player.X && it.variant.size == 3 && it.moveCount in 1..5 }) {
            return true
        }
        return statsByKey.entries.any { (key, stats) ->
            (key.contains("|${BoardVariant.CLASSIC_3X3.name}|") ||
                key.contains("|${BoardVariant.DECAY_3X3.name}|")) &&
                stats.fastestWinMoves in 1..5
        }
    }

    /**
     * Returns true when a match won by Player X directly follows a match lost by Player X
     * (history is ordered newest-first).
     */
    private fun hasComebackWin(history: List<MatchSummary>): Boolean {
        if (history.size < 2) return false
        for (i in 0 until history.size - 1) {
            val newer = history[i]
            val older = history[i + 1]
            if (newer.winner == Player.X && older.winner == Player.O) {
                return true
            }
        }
        return false
    }
}
