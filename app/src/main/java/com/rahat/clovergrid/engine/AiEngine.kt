package com.rahat.clovergrid.engine

import com.rahat.clovergrid.data.BoardVariant
import com.rahat.clovergrid.data.Difficulty
import com.rahat.clovergrid.data.Player
import kotlin.math.abs
import kotlin.random.Random

/**
 * Multi-tier AI engine for Clover Grid.
 *
 * Strategy by variant:
 * - [BoardVariant.CLASSIC_3X3]: Exact alpha-beta pruned minimax with randomized equal-value openings.
 * - [BoardVariant.DECAY_3X3]: Decay-aware alpha-beta lookahead that models FIFO mark expiration
 *   and guards against repeating cycles.
 * - [BoardVariant.EXTENDED_4X4] / [BoardVariant.STRATEGY_5X5]: Tactical win/block/fork engine
 *   paired with positional weighting and depth-limited alpha-beta search.
 */
object AiEngine {

    private const val WIN_SCORE = 100_000
    private const val LOSS_SCORE = -100_000
    private const val DECAY_MAX_DEPTH = 4
    private const val EXTENDED_4X4_DEPTH = 3
    private const val STRATEGY_5X5_DEPTH = 2

    private val random = Random.Default

    /**
     * Selects the next move index for [aiPlayer] given the current [board], [variant], and
     * [difficulty]. Returns `null` if no legal moves exist or if the game is already over.
     */
    fun chooseMove(
        board: List<Player>,
        variant: BoardVariant,
        aiPlayer: Player,
        difficulty: Difficulty,
        xQueue: List<Int> = emptyList(),
        oQueue: List<Int> = emptyList()
    ): Int? {
        if (aiPlayer == Player.NONE) return null
        if (board.size < variant.cellCount) return null
        if (GameEngine.checkWinner(board, variant) != null) return null

        val available = GameEngine.getAvailableMoves(board)
        if (available.isEmpty()) return null
        if (available.size == 1) return available.first()

        return when (difficulty) {
            Difficulty.EASY -> chooseEasyMove(board, variant, aiPlayer, available, xQueue, oQueue)
            Difficulty.MEDIUM -> chooseMediumMove(board, variant, aiPlayer, available, xQueue, oQueue)
            Difficulty.HARD -> chooseHardMove(board, variant, aiPlayer, available, xQueue, oQueue)
            Difficulty.UNBEATABLE -> chooseOptimalMove(board, variant, aiPlayer, available, xQueue, oQueue)
        }
    }

    /**
     * Returns the recommended best move index for [player] to display as a subtle UI hint.
     */
    fun getBestMoveHint(
        board: List<Player>,
        variant: BoardVariant,
        player: Player,
        xQueue: List<Int> = emptyList(),
        oQueue: List<Int> = emptyList()
    ): Int? = chooseMove(
        board = board,
        variant = variant,
        aiPlayer = player,
        difficulty = Difficulty.UNBEATABLE,
        xQueue = xQueue,
        oQueue = oQueue
    )

    /**
     * Computes a heuristic positional score from [player]'s perspective.
     * Positive values favor [player]; negative values favor [player.other()].
     */
    fun evaluatePositionScore(
        board: List<Player>,
        variant: BoardVariant,
        player: Player
    ): Int {
        if (player == Player.NONE || board.size < variant.cellCount) return 0
        val win = GameEngine.checkWinner(board, variant)
        if (win != null) {
            return when (win.winner) {
                player -> WIN_SCORE
                player.other() -> LOSS_SCORE
                else -> 0
            }
        }
        return evaluateHeuristic(board, variant, player)
    }

    private fun chooseEasyMove(
        board: List<Player>,
        variant: BoardVariant,
        aiPlayer: Player,
        available: List<Int>,
        xQueue: List<Int>,
        oQueue: List<Int>
    ): Int {
        // Still occasionally takes an obvious winning move so play feels natural.
        if (random.nextFloat() < 0.35f) {
            val immediateWin = findWinningMove(board, variant, aiPlayer, xQueue, oQueue)
            if (immediateWin != null) return immediateWin
        }
        // Small chance to block an immediate loss.
        if (random.nextFloat() < 0.25f) {
            val immediateBlock = findWinningMove(board, variant, aiPlayer.other(), xQueue, oQueue)
            if (immediateBlock != null) return immediateBlock
        }
        return available[random.nextInt(available.size)]
    }

    private fun chooseMediumMove(
        board: List<Player>,
        variant: BoardVariant,
        aiPlayer: Player,
        available: List<Int>,
        xQueue: List<Int>,
        oQueue: List<Int>
    ): Int {
        // Always take an immediate win if available.
        findWinningMove(board, variant, aiPlayer, xQueue, oQueue)?.let { return it }

        // Block immediate losses most of the time.
        if (random.nextFloat() < 0.80f) {
            findWinningMove(board, variant, aiPlayer.other(), xQueue, oQueue)?.let { return it }
        }

        // Play optimally 50% of the time; otherwise prefer good positional squares.
        return if (random.nextFloat() < 0.50f) {
            chooseOptimalMove(board, variant, aiPlayer, available, xQueue, oQueue)
        } else {
            val sorted = available.sortedByDescending { cellPositionalWeight(it, variant.size) }
            val topPool = sorted.take(minOf(3, sorted.size))
            if (topPool.isEmpty()) available.first() else topPool[random.nextInt(topPool.size)]
        }
    }

    private fun chooseHardMove(
        board: List<Player>,
        variant: BoardVariant,
        aiPlayer: Player,
        available: List<Int>,
        xQueue: List<Int>,
        oQueue: List<Int>
    ): Int {
        // Always take an immediate win or block an immediate loss.
        findWinningMove(board, variant, aiPlayer, xQueue, oQueue)?.let { return it }
        findWinningMove(board, variant, aiPlayer.other(), xQueue, oQueue)?.let { return it }

        // Introduce a tiny human-like imperfection on non-critical turns.
        return if (random.nextFloat() < 0.88f) {
            chooseOptimalMove(board, variant, aiPlayer, available, xQueue, oQueue)
        } else {
            val scored = scoreAllMoves(board, variant, aiPlayer, available, xQueue, oQueue)
                .sortedByDescending { it.second }
            if (scored.isEmpty()) return available.first()
            val pickIndex = if (scored.size >= 2) 1 else 0
            scored[pickIndex].first
        }
    }

    private fun chooseOptimalMove(
        board: List<Player>,
        variant: BoardVariant,
        aiPlayer: Player,
        available: List<Int>,
        xQueue: List<Int>,
        oQueue: List<Int>
    ): Int {
        // Fast opening randomization for classic 3×3 empty board.
        if (variant == BoardVariant.CLASSIC_3X3 && available.size == 9) {
            val preferredOpenings = listOf(4, 0, 2, 6, 8)
            return preferredOpenings[random.nextInt(preferredOpenings.size)]
        }

        // Immediate winning move shortcut.
        findWinningMove(board, variant, aiPlayer, xQueue, oQueue)?.let { return it }

        // Immediate blocking move shortcut (for non-decay modes where opponent can win next turn).
        val opponentBlock = findWinningMove(board, variant, aiPlayer.other(), xQueue, oQueue)
        if (opponentBlock != null && !variant.isDecayMode) {
            return opponentBlock
        }

        // Check for immediate fork creation on larger boards.
        if (variant.size >= 4) {
            val forks = GameEngine.findForkMoves(board, variant, aiPlayer)
            if (forks.isNotEmpty()) {
                return forks.maxByOrNull { cellPositionalWeight(it, variant.size) } ?: forks.first()
            }
        }

        val scored = scoreAllMoves(board, variant, aiPlayer, available, xQueue, oQueue)
        if (scored.isEmpty()) return available.first()
        val bestScore = scored.maxOf { it.second }
        val tiedBest = scored.filter { it.second == bestScore }.map { it.first }
        if (tiedBest.isEmpty()) return available.first()

        return tiedBest[random.nextInt(tiedBest.size)]
    }

    private fun scoreAllMoves(
        board: List<Player>,
        variant: BoardVariant,
        aiPlayer: Player,
        available: List<Int>,
        xQueue: List<Int>,
        oQueue: List<Int>
    ): List<Pair<Int, Int>> {
        val orderedMoves = orderMovesByHeuristic(board, variant, aiPlayer, available)

        return when (variant) {
            BoardVariant.CLASSIC_3X3 -> {
                val scratch = board.toMutableList()
                orderedMoves.map { move ->
                    scratch[move] = aiPlayer
                    val score = minimaxClassic(
                        board = scratch,
                        currentPlayer = aiPlayer.other(),
                        aiPlayer = aiPlayer,
                        depth = 1,
                        alpha = Int.MIN_VALUE + 1,
                        beta = Int.MAX_VALUE - 1
                    )
                    scratch[move] = Player.NONE
                    move to score
                }
            }

            BoardVariant.DECAY_3X3 -> {
                val rootKey = decayStateKey(board, aiPlayer, xQueue, oQueue)
                orderedMoves.map { move ->
                    val next = GameEngine.applyMove(
                        board = board,
                        variant = variant,
                        player = aiPlayer,
                        index = move,
                        timestampMs = 0L,
                        xQueue = xQueue,
                        oQueue = oQueue
                    )
                    val score = if (next.winResult?.winner == aiPlayer) {
                        WIN_SCORE - 1
                    } else {
                        val visited = HashSet<String>(16).apply { add(rootKey) }
                        minimaxDecay(
                            board = next.board,
                            currentPlayer = aiPlayer.other(),
                            aiPlayer = aiPlayer,
                            xQueue = next.xQueue,
                            oQueue = next.oQueue,
                            depth = 1,
                            maxDepth = DECAY_MAX_DEPTH,
                            alpha = Int.MIN_VALUE + 1,
                            beta = Int.MAX_VALUE - 1,
                            visited = visited
                        )
                    }
                    move to score
                }
            }

            BoardVariant.EXTENDED_4X4, BoardVariant.STRATEGY_5X5 -> {
                val maxDepth = if (variant == BoardVariant.EXTENDED_4X4) {
                    EXTENDED_4X4_DEPTH
                } else {
                    STRATEGY_5X5_DEPTH
                }
                val candidateMoves = if (orderedMoves.size > 12) orderedMoves.take(12) else orderedMoves
                val scratch = board.toMutableList()

                candidateMoves.map { move ->
                    scratch[move] = aiPlayer
                    val score = minimaxExtended(
                        board = scratch,
                        variant = variant,
                        currentPlayer = aiPlayer.other(),
                        aiPlayer = aiPlayer,
                        depth = 1,
                        maxDepth = maxDepth,
                        alpha = Int.MIN_VALUE + 1,
                        beta = Int.MAX_VALUE - 1
                    )
                    scratch[move] = Player.NONE
                    move to score
                }
            }
        }
    }

    /**
     * Exact alpha-beta pruned minimax for 3×3 Classic Tic Tac Toe.
     */
    private fun minimaxClassic(
        board: MutableList<Player>,
        currentPlayer: Player,
        aiPlayer: Player,
        depth: Int,
        alpha: Int,
        beta: Int
    ): Int {
        val win = GameEngine.checkWinner(board, BoardVariant.CLASSIC_3X3)
        if (win != null) {
            return when (win.winner) {
                aiPlayer -> WIN_SCORE - depth
                aiPlayer.other() -> LOSS_SCORE + depth
                else -> 0
            }
        }

        val available = GameEngine.getAvailableMoves(board)
        var a = alpha
        var b = beta

        if (currentPlayer == aiPlayer) {
            var best = Int.MIN_VALUE + 1
            for (move in available) {
                board[move] = currentPlayer
                val score = minimaxClassic(board, currentPlayer.other(), aiPlayer, depth + 1, a, b)
                board[move] = Player.NONE
                if (score > best) best = score
                if (best > a) a = best
                if (b <= a) break
            }
            return best
        } else {
            var best = Int.MAX_VALUE - 1
            for (move in available) {
                board[move] = currentPlayer
                val score = minimaxClassic(board, currentPlayer.other(), aiPlayer, depth + 1, a, b)
                board[move] = Player.NONE
                if (score < best) best = score
                if (best < b) b = best
                if (b <= a) break
            }
            return best
        }
    }

    /**
     * Decay-aware alpha-beta search simulating FIFO mark expiration at every ply,
     * protected by a cycle-detection [visited] set and safe depth cap to prevent ANRs.
     */
    private fun minimaxDecay(
        board: List<Player>,
        currentPlayer: Player,
        aiPlayer: Player,
        xQueue: List<Int>,
        oQueue: List<Int>,
        depth: Int,
        maxDepth: Int,
        alpha: Int,
        beta: Int,
        visited: MutableSet<String> = HashSet()
    ): Int {
        if (board.size < BoardVariant.DECAY_3X3.cellCount) return 0
        val win = GameEngine.checkWinner(board, BoardVariant.DECAY_3X3)
        if (win != null) {
            return when (win.winner) {
                aiPlayer -> WIN_SCORE - depth
                aiPlayer.other() -> LOSS_SCORE + depth
                else -> 0
            }
        }

        val effectiveMaxDepth = maxDepth.coerceAtMost(DECAY_MAX_DEPTH)
        if (depth >= effectiveMaxDepth) {
            return evaluateDecayHeuristic(board, aiPlayer, xQueue, oQueue)
        }

        val stateKey = decayStateKey(board, currentPlayer, xQueue, oQueue)
        if (!visited.add(stateKey)) {
            return 0
        }

        try {
            val available = GameEngine.getAvailableMoves(board)
            if (available.isEmpty()) return 0

            var a = alpha
            var b = beta

            if (currentPlayer == aiPlayer) {
                var best = Int.MIN_VALUE + 1
                for (move in available) {
                    val applied = GameEngine.applyMove(
                        board = board,
                        variant = BoardVariant.DECAY_3X3,
                        player = currentPlayer,
                        index = move,
                        timestampMs = 0L,
                        xQueue = xQueue,
                        oQueue = oQueue
                    )
                    val score = minimaxDecay(
                        board = applied.board,
                        currentPlayer = currentPlayer.other(),
                        aiPlayer = aiPlayer,
                        xQueue = applied.xQueue,
                        oQueue = applied.oQueue,
                        depth = depth + 1,
                        maxDepth = effectiveMaxDepth,
                        alpha = a,
                        beta = b,
                        visited = visited
                    )
                    if (score > best) best = score
                    if (best > a) a = best
                    if (b <= a) break
                }
                return best
            } else {
                var best = Int.MAX_VALUE - 1
                for (move in available) {
                    val applied = GameEngine.applyMove(
                        board = board,
                        variant = BoardVariant.DECAY_3X3,
                        player = currentPlayer,
                        index = move,
                        timestampMs = 0L,
                        xQueue = xQueue,
                        oQueue = oQueue
                    )
                    val score = minimaxDecay(
                        board = applied.board,
                        currentPlayer = currentPlayer.other(),
                        aiPlayer = aiPlayer,
                        xQueue = applied.xQueue,
                        oQueue = applied.oQueue,
                        depth = depth + 1,
                        maxDepth = effectiveMaxDepth,
                        alpha = a,
                        beta = b,
                        visited = visited
                    )
                    if (score < best) best = score
                    if (best < b) b = best
                    if (b <= a) break
                }
                return best
            }
        } finally {
            visited.remove(stateKey)
        }
    }

    private fun decayStateKey(
        board: List<Player>,
        currentPlayer: Player,
        xQueue: List<Int>,
        oQueue: List<Int>
    ): String = buildString(32) {
        append(currentPlayer.ordinal)
        append('|')
        for (cell in board) append(cell.ordinal)
        append('|')
        for (idx in xQueue) append(idx)
        append('|')
        for (idx in oQueue) append(idx)
    }

    /**
     * Depth-limited alpha-beta search with heuristic move ordering for 4×4 and 5×5 boards.
     */
    private fun minimaxExtended(
        board: MutableList<Player>,
        variant: BoardVariant,
        currentPlayer: Player,
        aiPlayer: Player,
        depth: Int,
        maxDepth: Int,
        alpha: Int,
        beta: Int
    ): Int {
        val win = GameEngine.checkWinner(board, variant)
        if (win != null) {
            return when (win.winner) {
                aiPlayer -> WIN_SCORE - depth * 10
                aiPlayer.other() -> LOSS_SCORE + depth * 10
                else -> 0
            }
        }

        if (depth >= maxDepth) {
            return evaluateHeuristic(board, variant, aiPlayer)
        }

        val available = orderMovesByHeuristic(
            board = board,
            variant = variant,
            player = currentPlayer,
            available = GameEngine.getAvailableMoves(board)
        )
        val branchLimit = if (variant == BoardVariant.STRATEGY_5X5) 8 else 10
        val candidates = if (available.size > branchLimit) available.take(branchLimit) else available

        var a = alpha
        var b = beta

        if (currentPlayer == aiPlayer) {
            var best = Int.MIN_VALUE + 1
            for (move in candidates) {
                board[move] = currentPlayer
                val score = minimaxExtended(
                    board = board,
                    variant = variant,
                    currentPlayer = currentPlayer.other(),
                    aiPlayer = aiPlayer,
                    depth = depth + 1,
                    maxDepth = maxDepth,
                    alpha = a,
                    beta = b
                )
                board[move] = Player.NONE
                if (score > best) best = score
                if (best > a) a = best
                if (b <= a) break
            }
            return best
        } else {
            var best = Int.MAX_VALUE - 1
            for (move in candidates) {
                board[move] = currentPlayer
                val score = minimaxExtended(
                    board = board,
                    variant = variant,
                    currentPlayer = currentPlayer.other(),
                    aiPlayer = aiPlayer,
                    depth = depth + 1,
                    maxDepth = maxDepth,
                    alpha = a,
                    beta = b
                )
                board[move] = Player.NONE
                if (score < best) best = score
                if (best < b) b = best
                if (b <= a) break
            }
            return best
        }
    }

    /**
     * Checks if [player] has an immediate winning move taking Decay mark expiration into account.
     */
    private fun findWinningMove(
        board: List<Player>,
        variant: BoardVariant,
        player: Player,
        xQueue: List<Int>,
        oQueue: List<Int>
    ): Int? {
        if (player == Player.NONE || board.size < variant.cellCount) return null
        if (!variant.isDecayMode) {
            return GameEngine.findImmediateWins(board, variant, player).firstOrNull()
        }

        val available = GameEngine.getAvailableMoves(board)
        for (move in available) {
            val next = GameEngine.applyMove(
                board = board,
                variant = variant,
                player = player,
                index = move,
                timestampMs = 0L,
                xQueue = xQueue,
                oQueue = oQueue
            )
            if (next.winResult?.winner == player) {
                return move
            }
        }
        return null
    }

    /**
     * General line-potential + positional heuristic for non-terminal boards.
     */
    private fun evaluateHeuristic(
        board: List<Player>,
        variant: BoardVariant,
        player: Player
    ): Int {
        if (board.size < variant.cellCount) return 0
        val opponent = player.other()
        val lines = GameEngine.getWinningLines(variant)
        val winLen = variant.winLength
        var score = 0

        for (line in lines) {
            var mine = 0
            var theirs = 0
            for (cell in line) {
                if (cell !in board.indices) continue
                when (board[cell]) {
                    player -> mine++
                    opponent -> theirs++
                    Player.NONE -> Unit
                    else -> Unit
                }
            }
            if (mine > 0 && theirs > 0) continue

            if (mine > 0) {
                score += lineWeight(mine, winLen)
            } else if (theirs > 0) {
                // Slightly penalize opponent threats more heavily to encourage active defense.
                score -= (lineWeight(theirs, winLen) * 1.15f).toInt()
            }
        }

        for (i in board.indices) {
            when (board[i]) {
                player -> score += cellPositionalWeight(i, variant.size)
                opponent -> score -= cellPositionalWeight(i, variant.size)
                Player.NONE -> Unit
                else -> Unit
            }
        }

        return score
    }

    /**
     * Decay-specific heuristic that discounts marks about to expire on the player's next turn.
     */
    private fun evaluateDecayHeuristic(
        board: List<Player>,
        player: Player,
        xQueue: List<Int>,
        oQueue: List<Int>
    ): Int {
        if (board.size < BoardVariant.DECAY_3X3.cellCount) return 0
        val expiringX = GameEngine.computeDecayNextToExpire(xQueue)
        val expiringO = GameEngine.computeDecayNextToExpire(oQueue)
        val myExpiring = if (player == Player.X) expiringX else expiringO
        val oppExpiring = if (player == Player.X) expiringO else expiringX

        val opponent = player.other()
        var score = 0

        for (line in GameEngine.getWinningLines(BoardVariant.DECAY_3X3)) {
            var mine = 0
            var theirs = 0
            var mineFresh = 0
            var theirsFresh = 0

            for (cell in line) {
                if (cell !in board.indices) continue
                when (board[cell]) {
                    player -> {
                        mine++
                        if (cell != myExpiring) mineFresh++
                    }
                    opponent -> {
                        theirs++
                        if (cell != oppExpiring) theirsFresh++
                    }
                    Player.NONE -> Unit
                    else -> Unit
                }
            }

            if (mine > 0 && theirs == 0) {
                score += mineFresh * mineFresh * 25 + mine * 8
            } else if (theirs > 0 && mine == 0) {
                score -= theirsFresh * theirsFresh * 28 + theirs * 8
            }
        }

        for (i in board.indices) {
            val weight = cellPositionalWeight(i, 3)
            if (board[i] == player && i != myExpiring) score += weight
            if (board[i] == opponent && i != oppExpiring) score -= weight
        }

        return score
    }

    private fun lineWeight(count: Int, winLength: Int): Int {
        val remaining = winLength - count
        return when {
            remaining <= 0 -> WIN_SCORE
            remaining == 1 -> 1_200
            remaining == 2 -> 120
            remaining == 3 -> 18
            else -> 4
        }
    }

    /**
     * Prefers central squares and corners over edge squares.
     */
    private fun cellPositionalWeight(index: Int, size: Int): Int {
        val safeSize = size.coerceAtLeast(1)
        val safeIndex = index.coerceAtLeast(0)
        val row = safeIndex / safeSize
        val col = safeIndex % safeSize
        val center = (safeSize - 1) / 2.0
        val dist = abs(row - center) + abs(col - center)
        val centerScore = ((safeSize - dist) * 6).toInt().coerceAtLeast(1)
        val isCorner = (row == 0 || row == safeSize - 1) && (col == 0 || col == safeSize - 1)
        return centerScore + if (isCorner) 5 else 0
    }

    /**
     * Orders candidate moves to improve alpha-beta pruning cutoffs on larger boards.
     */
    private fun orderMovesByHeuristic(
        board: List<Player>,
        variant: BoardVariant,
        player: Player,
        available: List<Int>
    ): List<Int> {
        if (available.size <= 3) return available

        val opponent = player.other()
        val myWins = GameEngine.findImmediateWins(board, variant, player).toSet()
        val oppWins = GameEngine.findImmediateWins(board, variant, opponent).toSet()

        return available.sortedByDescending { index ->
            var priority = cellPositionalWeight(index, variant.size) * 2
            if (index in myWins) priority += 10_000
            if (index in oppWins) priority += 5_000
            if (hasAdjacentPiece(board, index, variant.size)) priority += 12
            priority
        }
    }

    private fun hasAdjacentPiece(board: List<Player>, index: Int, size: Int): Boolean {
        val safeSize = size.coerceAtLeast(1)
        val safeIndex = index.coerceAtLeast(0)
        val row = safeIndex / safeSize
        val col = safeIndex % safeSize
        for (dr in -1..1) {
            for (dc in -1..1) {
                if (dr == 0 && dc == 0) continue
                val nr = row + dr
                val nc = col + dc
                if (nr in 0 until safeSize && nc in 0 until safeSize) {
                    val idx = nr * safeSize + nc
                    if (idx in board.indices && board[idx] != Player.NONE) return true
                }
            }
        }
        return false
    }
}
