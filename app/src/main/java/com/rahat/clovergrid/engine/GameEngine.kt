package com.rahat.clovergrid.engine

import com.rahat.clovergrid.data.BoardVariant
import com.rahat.clovergrid.data.CellCoord
import com.rahat.clovergrid.data.MoveRecord
import com.rahat.clovergrid.data.Player
import com.rahat.clovergrid.data.WinResult
import java.util.concurrent.ConcurrentHashMap

/**
 * Immutable result returned by [GameEngine.applyMove].
 */
data class MoveApplication(
    val board: List<Player>,
    val nextPlayer: Player,
    val moveRecord: MoveRecord,
    val xQueue: List<Int>,
    val oQueue: List<Int>,
    val fadingXIndex: Int?,
    val fadingOIndex: Int?,
    val winResult: WinResult?
)

/**
 * Immutable result returned by [GameEngine.undoMove].
 */
data class UndoResult(
    val board: List<Player>,
    val activePlayer: Player,
    val moves: List<MoveRecord>,
    val undoneMove: MoveRecord?,
    val xQueue: List<Int>,
    val oQueue: List<Int>,
    val fadingXIndex: Int?,
    val fadingOIndex: Int?
)

/**
 * Tactical threat summary computed for a board state.
 */
data class ThreatAnalysis(
    val immediateWinsX: List<Int>,
    val immediateWinsO: List<Int>,
    val forkMovesX: List<Int>,
    val forkMovesO: List<Int>,
    val maxChainX: Int,
    val maxChainO: Int
)

/**
 * A single frame produced by [GameEngine.simulateMatchSequence] for match replays.
 */
data class SimulationSnapshot(
    val moveIndex: Int,
    val board: List<Player>,
    val activePlayer: Player,
    val fadingXIndex: Int?,
    val fadingOIndex: Int?,
    val winResult: WinResult?,
    val lastMove: MoveRecord?
)

/**
 * Pure, immutable rules engine supporting 3×3 Classic, 3×3 Infinite Decay, 4×4 Quick,
 * and 5×5 Strategy variants.
 *
 * All operations are side-effect free and safe to call from any thread or coroutine dispatcher.
 */
object GameEngine {

    /**
     * Maximum number of active marks each player may hold simultaneously in Decay mode.
     * Placing a 4th mark automatically expires the player's oldest mark.
     */
    const val DECAY_MAX_MARKS_PER_PLAYER: Int = 3

    private val winningLinesCache = ConcurrentHashMap<Pair<Int, Int>, List<List<Int>>>()

    /**
     * Creates a fresh empty board list sized for [variant].
     */
    fun createEmptyBoard(variant: BoardVariant): List<Player> =
        List(variant.cellCount) { Player.NONE }

    /**
     * Converts a flat row-major cell [index] into a [CellCoord] for a square board of [size].
     */
    fun indexToCoord(index: Int, size: Int): CellCoord {
        val safeSize = size.coerceAtLeast(1)
        val safeIndex = index.coerceAtLeast(0)
        return CellCoord(row = safeIndex / safeSize, col = safeIndex % safeSize)
    }

    /**
     * Converts a [row], [col] pair into a flat row-major cell index for a square board of [size].
     */
    fun coordToIndex(row: Int, col: Int, size: Int): Int =
        row * size + col

    /**
     * Returns all winning line index sequences for [variant].
     */
    fun getWinningLines(variant: BoardVariant): List<List<Int>> =
        getWinningLines(variant.size, variant.winLength)

    /**
     * Computes (and caches) every contiguous horizontal, vertical, and diagonal line of length
     * [winLength] on a square board of side length [size].
     */
    fun getWinningLines(size: Int, winLength: Int): List<List<Int>> {
        require(size >= 3) { "Board size must be at least 3, got $size" }
        require(winLength in 3..size) { "Win length must be in 3..$size, got $winLength" }

        val key = size to winLength
        return winningLinesCache.getOrPut(key) {
            val lines = ArrayList<List<Int>>()

            // Horizontal lines
            for (row in 0 until size) {
                for (col in 0..(size - winLength)) {
                    lines.add(List(winLength) { offset -> coordToIndex(row, col + offset, size) })
                }
            }

            // Vertical lines
            for (col in 0 until size) {
                for (row in 0..(size - winLength)) {
                    lines.add(List(winLength) { offset -> coordToIndex(row + offset, col, size) })
                }
            }

            // Main diagonals (top-left to bottom-right)
            for (row in 0..(size - winLength)) {
                for (col in 0..(size - winLength)) {
                    lines.add(List(winLength) { offset -> coordToIndex(row + offset, col + offset, size) })
                }
            }

            // Anti-diagonals (top-right to bottom-left)
            for (row in 0..(size - winLength)) {
                for (col in (winLength - 1) until size) {
                    lines.add(List(winLength) { offset -> coordToIndex(row + offset, col - offset, size) })
                }
            }

            lines
        }
    }

    /**
     * Returns all currently empty cell indices in ascending order.
     */
    fun getAvailableMoves(board: List<Player>): List<Int> {
        val moves = ArrayList<Int>(board.size)
        for (i in board.indices) {
            if (board[i] == Player.NONE) {
                moves.add(i)
            }
        }
        return moves
    }

    /**
     * Checks whether [index] is a legal placement on [board] for [variant].
     */
    fun isValidMove(board: List<Player>, variant: BoardVariant, index: Int): Boolean {
        if (board.size < variant.cellCount) return false
        if (index !in 0 until variant.cellCount) return false
        return board[index] == Player.NONE
    }

    /**
     * Evaluates whether [board] has reached a terminal state (win or draw) under [variant] rules.
     *
     * Note: [BoardVariant.DECAY_3X3] never terminates in a draw because older marks expire.
     * Returns `null` if the game is still in progress or if [board] is smaller than [variant].
     */
    fun checkWinner(board: List<Player>, variant: BoardVariant): WinResult? {
        if (board.size < variant.cellCount) return null

        val lines = getWinningLines(variant)
        for (line in lines) {
            val firstIdx = line[0]
            if (firstIdx !in board.indices) continue
            val first = board[firstIdx]
            if (first == Player.NONE) continue

            var allMatch = true
            for (i in 1 until line.size) {
                val cellIdx = line[i]
                if (cellIdx !in board.indices || board[cellIdx] != first) {
                    allMatch = false
                    break
                }
            }
            if (allMatch) {
                return WinResult(winner = first, winningLine = line, isDraw = false)
            }
        }

        if (!variant.isDecayMode && board.none { it == Player.NONE }) {
            return WinResult(winner = Player.NONE, winningLine = emptyList(), isDraw = true)
        }

        return null
    }

    /**
     * Returns the index of the oldest mark that will expire on the player's next move in Decay
     * mode, or `null` if the player currently holds fewer than [maxMarks] marks.
     */
    fun computeDecayNextToExpire(
        queue: List<Int>,
        maxMarks: Int = DECAY_MAX_MARKS_PER_PLAYER
    ): Int? = if (queue.size >= maxMarks) queue.firstOrNull() else null

    /**
     * Reconstructs the ordered active mark queues for X and O directly from a move history list.
     * Useful after loading replays, restoring state, or undoing moves.
     */
    fun rebuildQueuesFromMoves(
        moves: List<MoveRecord>,
        isDecayMode: Boolean
    ): Pair<List<Int>, List<Int>> {
        val xQueue = ArrayList<Int>()
        val oQueue = ArrayList<Int>()

        for (move in moves) {
            when (move.player) {
                Player.X -> {
                    if (isDecayMode && move.fadedIndex != null) {
                        xQueue.remove(move.fadedIndex)
                    } else if (isDecayMode && xQueue.size >= DECAY_MAX_MARKS_PER_PLAYER) {
                        xQueue.removeAt(0)
                    }
                    xQueue.add(move.index)
                }
                Player.O -> {
                    if (isDecayMode && move.fadedIndex != null) {
                        oQueue.remove(move.fadedIndex)
                    } else if (isDecayMode && oQueue.size >= DECAY_MAX_MARKS_PER_PLAYER) {
                        oQueue.removeAt(0)
                    }
                    oQueue.add(move.index)
                }
                Player.NONE -> Unit
            }
        }

        return xQueue to oQueue
    }

    /**
     * Applies [player]'s move at [index] immutably, enforcing Decay mode eviction when active.
     *
     * Safely returns a no-op [MoveApplication] if [player] is [Player.NONE] or [index] is
     * invalid/occupied so callers can never crash with [IllegalArgumentException].
     */
    fun applyMove(
        board: List<Player>,
        variant: BoardVariant,
        player: Player,
        index: Int,
        timestampMs: Long = System.currentTimeMillis(),
        xQueue: List<Int> = emptyList(),
        oQueue: List<Int> = emptyList()
    ): MoveApplication {
        if ((player != Player.X && player != Player.O) || !isValidMove(board, variant, index)) {
            val coord = indexToCoord(index, variant.size)
            val fallbackRecord = MoveRecord(
                player = player,
                index = index,
                row = coord.row,
                col = coord.col,
                timestampMs = timestampMs,
                fadedIndex = null
            )
            return MoveApplication(
                board = board,
                nextPlayer = player,
                moveRecord = fallbackRecord,
                xQueue = xQueue,
                oQueue = oQueue,
                fadingXIndex = if (variant.isDecayMode) computeDecayNextToExpire(xQueue) else null,
                fadingOIndex = if (variant.isDecayMode) computeDecayNextToExpire(oQueue) else null,
                winResult = checkWinner(board, variant)
            )
        }

        val nextBoard = board.toMutableList()
        val nextXQueue = xQueue.toMutableList()
        val nextOQueue = oQueue.toMutableList()
        var fadedIndex: Int? = null

        if (variant.isDecayMode) {
            val activeQueue = if (player == Player.X) nextXQueue else nextOQueue
            if (activeQueue.size >= DECAY_MAX_MARKS_PER_PLAYER) {
                val oldest = activeQueue.removeAt(0)
                if (oldest in nextBoard.indices && nextBoard[oldest] == player) {
                    nextBoard[oldest] = Player.NONE
                    fadedIndex = oldest
                }
            }
            activeQueue.add(index)
        } else {
            val activeQueue = if (player == Player.X) nextXQueue else nextOQueue
            activeQueue.add(index)
        }

        nextBoard[index] = player

        val coord = indexToCoord(index, variant.size)
        val record = MoveRecord(
            player = player,
            index = index,
            row = coord.row,
            col = coord.col,
            timestampMs = timestampMs,
            fadedIndex = fadedIndex
        )

        val winResult = checkWinner(nextBoard, variant)
        val nextPlayer = if (winResult == null) player.other() else player

        val fadingX = if (variant.isDecayMode) computeDecayNextToExpire(nextXQueue) else null
        val fadingO = if (variant.isDecayMode) computeDecayNextToExpire(nextOQueue) else null

        return MoveApplication(
            board = nextBoard,
            nextPlayer = nextPlayer,
            moveRecord = record,
            xQueue = nextXQueue,
            oQueue = nextOQueue,
            fadingXIndex = fadingX,
            fadingOIndex = fadingO,
            winResult = winResult
        )
    }

    /**
     * Reverts the most recent move in [moves] immutably, restoring any expired Decay mark.
     */
    fun undoMove(
        board: List<Player>,
        variant: BoardVariant,
        moves: List<MoveRecord>,
        xQueue: List<Int> = emptyList(),
        oQueue: List<Int> = emptyList()
    ): UndoResult {
        if (moves.isEmpty()) {
            return UndoResult(
                board = board,
                activePlayer = Player.X,
                moves = emptyList(),
                undoneMove = null,
                xQueue = xQueue,
                oQueue = oQueue,
                fadingXIndex = if (variant.isDecayMode) computeDecayNextToExpire(xQueue) else null,
                fadingOIndex = if (variant.isDecayMode) computeDecayNextToExpire(oQueue) else null
            )
        }

        val undone = moves.last()
        val remainingMoves = moves.dropLast(1)
        val nextBoard = board.toMutableList()

        if (undone.index in nextBoard.indices) {
            nextBoard[undone.index] = Player.NONE
        }
        if (variant.isDecayMode && undone.fadedIndex != null && undone.fadedIndex in nextBoard.indices) {
            nextBoard[undone.fadedIndex] = undone.player
        }

        val (rebuiltX, rebuiltO) = rebuildQueuesFromMoves(remainingMoves, variant.isDecayMode)

        return UndoResult(
            board = nextBoard,
            activePlayer = undone.player,
            moves = remainingMoves,
            undoneMove = undone,
            xQueue = rebuiltX,
            oQueue = rebuiltO,
            fadingXIndex = if (variant.isDecayMode) computeDecayNextToExpire(rebuiltX) else null,
            fadingOIndex = if (variant.isDecayMode) computeDecayNextToExpire(rebuiltO) else null
        )
    }

    /**
     * Analyzes immediate winning cells, fork-creating moves (2+ simultaneous winning threats),
     * and longest unblocked chain lengths for both players.
     */
    fun evaluateBoardThreat(board: List<Player>, variant: BoardVariant): ThreatAnalysis {
        val immediateWinsX = findImmediateWins(board, variant, Player.X)
        val immediateWinsO = findImmediateWins(board, variant, Player.O)
        val forkMovesX = findForkMoves(board, variant, Player.X)
        val forkMovesO = findForkMoves(board, variant, Player.O)
        val maxChainX = findMaxUnblockedChain(board, variant, Player.X)
        val maxChainO = findMaxUnblockedChain(board, variant, Player.O)

        return ThreatAnalysis(
            immediateWinsX = immediateWinsX,
            immediateWinsO = immediateWinsO,
            forkMovesX = forkMovesX,
            forkMovesO = forkMovesO,
            maxChainX = maxChainX,
            maxChainO = maxChainO
        )
    }

    /**
     * Returns every empty cell index where [player] can win immediately on the next move.
     */
    fun findImmediateWins(
        board: List<Player>,
        variant: BoardVariant,
        player: Player
    ): List<Int> {
        if (player == Player.NONE || board.size < variant.cellCount) return emptyList()
        val wins = LinkedHashSet<Int>()
        val lines = getWinningLines(variant)
        val needed = variant.winLength - 1

        for (line in lines) {
            var playerCount = 0
            var emptyIndex = -1
            var blocked = false

            for (cell in line) {
                if (cell !in board.indices) {
                    blocked = true
                    break
                }
                when (board[cell]) {
                    player -> playerCount++
                    Player.NONE -> {
                        if (emptyIndex == -1) {
                            emptyIndex = cell
                        } else {
                            // More than one empty cell means it cannot win in a single move.
                            emptyIndex = -2
                        }
                    }
                    else -> {
                        blocked = true
                        break
                    }
                }
            }

            if (!blocked && playerCount == needed && emptyIndex >= 0) {
                wins.add(emptyIndex)
            }
        }
        return wins.toList()
    }

    /**
     * Returns empty cell indices that would create two or more immediate winning threats for [player].
     * Skipped for very dense searches only if no empty cells exist.
     */
    fun findForkMoves(
        board: List<Player>,
        variant: BoardVariant,
        player: Player
    ): List<Int> {
        if (player == Player.NONE || board.size < variant.cellCount) return emptyList()
        val available = getAvailableMoves(board)
        if (available.size < 2) return emptyList()

        val forks = ArrayList<Int>()
        val scratch = board.toMutableList()

        for (move in available) {
            if (move !in scratch.indices) continue
            scratch[move] = player
            val threats = findImmediateWins(scratch, variant, player)
            if (threats.size >= 2) {
                forks.add(move)
            }
            scratch[move] = Player.NONE
        }
        return forks
    }

    /**
     * Returns the maximum number of [player]'s marks appearing in any single unblocked winning line.
     */
    fun findMaxUnblockedChain(
        board: List<Player>,
        variant: BoardVariant,
        player: Player
    ): Int {
        if (player == Player.NONE || board.size < variant.cellCount) return 0
        var maxCount = 0
        val opponent = player.other()
        val lines = getWinningLines(variant)

        for (line in lines) {
            var count = 0
            var blocked = false
            for (cell in line) {
                if (cell !in board.indices) {
                    blocked = true
                    break
                }
                when (board[cell]) {
                    player -> count++
                    opponent -> {
                        blocked = true
                        break
                    }
                    Player.NONE -> Unit
                    else -> Unit
                }
            }
            if (!blocked && count > maxCount) {
                maxCount = count
            }
        }
        return maxCount
    }

    /**
     * Replays a sequence of [moves] from an empty board and returns every intermediate frame
     * (including frame 0 representing the empty starting board).
     */
    fun simulateMatchSequence(
        variant: BoardVariant,
        moves: List<MoveRecord>,
        startingPlayer: Player = Player.X
    ): List<SimulationSnapshot> {
        val snapshots = ArrayList<SimulationSnapshot>(moves.size + 1)
        var currentBoard = createEmptyBoard(variant)
        var currentXQueue = emptyList<Int>()
        var currentOQueue = emptyList<Int>()

        snapshots.add(
            SimulationSnapshot(
                moveIndex = 0,
                board = currentBoard,
                activePlayer = startingPlayer,
                fadingXIndex = null,
                fadingOIndex = null,
                winResult = null,
                lastMove = null
            )
        )

        for ((idx, move) in moves.withIndex()) {
            if ((move.player != Player.X && move.player != Player.O) ||
                !isValidMove(currentBoard, variant, move.index)
            ) {
                break
            }
            val applied = applyMove(
                board = currentBoard,
                variant = variant,
                player = move.player,
                index = move.index,
                timestampMs = move.timestampMs,
                xQueue = currentXQueue,
                oQueue = currentOQueue
            )
            currentBoard = applied.board
            currentXQueue = applied.xQueue
            currentOQueue = applied.oQueue

            snapshots.add(
                SimulationSnapshot(
                    moveIndex = idx + 1,
                    board = currentBoard,
                    activePlayer = applied.nextPlayer,
                    fadingXIndex = applied.fadingXIndex,
                    fadingOIndex = applied.fadingOIndex,
                    winResult = applied.winResult,
                    lastMove = applied.moveRecord
                )
            )

            if (applied.winResult != null) {
                break
            }
        }

        return snapshots
    }
}
