package com.example.chess

import kotlin.math.abs
import kotlin.random.Random

object ChessEngine {
    private const val INF = 100_000
    private const val MATE_SCORE = 30_000
    private const val MAX_PLY = 32
    private const val QUIESCENCE_DEPTH = 4
    private const val TT_BITS = 15
    private const val TT_SIZE = 1 shl TT_BITS
    private const val TT_MASK = TT_SIZE - 1

    private const val FLAG_EMPTY: Byte = 0
    private const val FLAG_EXACT: Byte = 1
    private const val FLAG_LOWER: Byte = 2
    private const val FLAG_UPPER: Byte = 3

    // Piece-Square Tables from White's perspective (row 0 = rank 8, row 7 = rank 1)
    private val PAWN_PST = intArrayOf(
        0,  0,  0,  0,  0,  0,  0,  0,
        50, 50, 50, 50, 50, 50, 50, 50,
        10, 10, 20, 30, 30, 20, 10, 10,
        5,  5, 10, 27, 27, 10,  5,  5,
        0,  0,  0, 24, 24,  0,  0,  0,
        5, -5,-10,  0,  0,-10, -5,  5,
        5, 10, 10,-20,-20, 10, 10,  5,
        0,  0,  0,  0,  0,  0,  0,  0
    )

    private val KNIGHT_PST = intArrayOf(
        -50,-40,-30,-30,-30,-30,-40,-50,
        -40,-20,  0,  0,  0,  0,-20,-40,
        -30,  0, 12, 16, 16, 12,  0,-30,
        -30,  5, 16, 22, 22, 16,  5,-30,
        -30,  0, 16, 22, 22, 16,  0,-30,
        -30,  5, 12, 16, 16, 12,  5,-30,
        -40,-20,  0,  5,  5,  0,-20,-40,
        -50,-40,-30,-30,-30,-30,-40,-50
    )

    private val BISHOP_PST = intArrayOf(
        -20,-10,-10,-10,-10,-10,-10,-20,
        -10,  0,  0,  0,  0,  0,  0,-10,
        -10,  0,  8, 12, 12,  8,  0,-10,
        -10,  6,  8, 12, 12,  8,  6,-10,
        -10,  0, 12, 12, 12, 12,  0,-10,
        -10, 10, 10, 10, 10, 10, 10,-10,
        -10,  6,  0,  0,  0,  0,  6,-10,
        -20,-10,-10,-10,-10,-10,-10,-20
    )

    private val ROOK_PST = intArrayOf(
        0,  0,  0,  0,  0,  0,  0,  0,
        5, 10, 10, 10, 10, 10, 10,  5,
        -5,  0,  0,  0,  0,  0,  0, -5,
        -5,  0,  0,  0,  0,  0,  0, -5,
        -5,  0,  0,  0,  0,  0,  0, -5,
        -5,  0,  0,  0,  0,  0,  0, -5,
        -5,  0,  0,  0,  0,  0,  0, -5,
        0,  0,  0,  6,  6,  0,  0,  0
    )

    private val QUEEN_PST = intArrayOf(
        -20,-10,-10, -5, -5,-10,-10,-20,
        -10,  0,  0,  0,  0,  0,  0,-10,
        -10,  0,  5,  5,  5,  5,  0,-10,
        -5,  0,  5,  5,  5,  5,  0, -5,
        0,  0,  5,  5,  5,  5,  0, -5,
        -10,  5,  5,  5,  5,  5,  0,-10,
        -10,  0,  5,  0,  0,  0,  0,-10,
        -20,-10,-10, -5, -5,-10,-10,-20
    )

    private val KING_MID_PST = intArrayOf(
        -30,-40,-40,-50,-50,-40,-40,-30,
        -30,-40,-40,-50,-50,-40,-40,-30,
        -30,-40,-40,-50,-50,-40,-40,-30,
        -30,-40,-40,-50,-50,-40,-40,-30,
        -20,-30,-30,-40,-40,-30,-30,-20,
        -10,-20,-20,-20,-20,-20,-20,-10,
        20, 20,  0,  0,  0,  0, 20, 20,
        20, 32, 10,  0,  0, 10, 32, 20
    )

    private val KING_END_PST = intArrayOf(
        -50,-40,-30,-20,-20,-30,-40,-50,
        -30,-20,-10,  0,  0,-10,-20,-30,
        -30,-10, 20, 30, 30, 20,-10,-30,
        -30,-10, 30, 40, 40, 30,-10,-30,
        -30,-10, 30, 40, 40, 30,-10,-30,
        -30,-10, 20, 30, 30, 20,-10,-30,
        -30,-30,  0,  0,  0,  0,-30,-30,
        -50,-30,-30,-30,-30,-30,-30,-50
    )

    // Deterministic Zobrist keys (read-only after init -> fully thread-safe)
    private val ZOBRIST_PIECE = LongArray(12 * 64)
    private val ZOBRIST_SIDE: Long
    private val ZOBRIST_CASTLE = LongArray(16)
    private val ZOBRIST_EP_FILE = LongArray(8)

    init {
        val rng = Random(0x5EED_CAFE_1234L)
        for (i in ZOBRIST_PIECE.indices) ZOBRIST_PIECE[i] = rng.nextLong()
        ZOBRIST_SIDE = rng.nextLong()
        for (i in ZOBRIST_CASTLE.indices) ZOBRIST_CASTLE[i] = rng.nextLong()
        for (i in ZOBRIST_EP_FILE.indices) ZOBRIST_EP_FILE[i] = rng.nextLong()
    }

    private fun computeZobristHash(board: ChessBoard): Long {
        var h = 0L
        for (r in 0..7) {
            for (c in 0..7) {
                val p = board.pieceAt(r, c) ?: continue
                val pieceIdx = p.type.ordinal + (if (p.color == PieceColor.BLACK) 6 else 0)
                h = h xor ZOBRIST_PIECE[pieceIdx * 64 + r * 8 + c]
            }
        }
        if (board.turn == PieceColor.BLACK) {
            h = h xor ZOBRIST_SIDE
        }
        var castleMask = 0
        if (board.castling.whiteKingSide) castleMask = castleMask or 1
        if (board.castling.whiteQueenSide) castleMask = castleMask or 2
        if (board.castling.blackKingSide) castleMask = castleMask or 4
        if (board.castling.blackQueenSide) castleMask = castleMask or 8
        h = h xor ZOBRIST_CASTLE[castleMask]
        board.enPassantTarget?.let { ep ->
            h = h xor ZOBRIST_EP_FILE[ep.col]
        }
        return h
    }

    private fun packMove(move: Move): Int {
        val promo = (move.promotion?.ordinal ?: 6) and 0x7
        return (1 shl 15) or
            move.from.row or
            (move.from.col shl 3) or
            (move.to.row shl 6) or
            (move.to.col shl 9) or
            (promo shl 12)
    }

    private fun sameMove(a: Move, b: Move): Boolean =
        a.from == b.from && a.to == b.to && a.promotion == b.promotion

    /**
     * Per-search mutable state so concurrent searches on Dispatchers.Default are 100% thread-safe.
     */
    private class SearchContext(
        var deadlineNanos: Long = Long.MAX_VALUE
    ) {
        val ttKeys = LongArray(TT_SIZE)
        val ttScores = IntArray(TT_SIZE)
        val ttDepths = ByteArray(TT_SIZE)
        val ttFlags = ByteArray(TT_SIZE)
        val ttBestMove = IntArray(TT_SIZE)
        val killers = Array(MAX_PLY) { IntArray(2) }
        var nodes = 0
        var aborted = false

        fun checkTime() {
            nodes++
            if (deadlineNanos != Long.MAX_VALUE && (nodes and 0x7FF) == 0) {
                if (System.nanoTime() >= deadlineNanos) {
                    aborted = true
                }
            }
        }

        fun storeKiller(ply: Int, packed: Int) {
            if (ply !in 0 until MAX_PLY) return
            if (killers[ply][0] != packed) {
                killers[ply][1] = killers[ply][0]
                killers[ply][0] = packed
            }
        }

        fun storeTt(hash: Long, depth: Int, flag: Byte, score: Int, ply: Int, bestPacked: Int) {
            val idx = (hash and TT_MASK.toLong()).toInt()
            val storedScore = when {
                score > MATE_SCORE - 100 -> score + ply
                score < -(MATE_SCORE - 100) -> score - ply
                else -> score
            }
            if (ttFlags[idx] == FLAG_EMPTY || ttKeys[idx] != hash || depth >= ttDepths[idx].toInt()) {
                ttKeys[idx] = hash
                ttScores[idx] = storedScore
                ttDepths[idx] = depth.coerceIn(0, 127).toByte()
                ttFlags[idx] = flag
                if (bestPacked != 0) {
                    ttBestMove[idx] = bestPacked
                }
            }
        }
    }

    /**
     * Evaluates position in centipawns relative to the side to move (positive = good for side to move).
     */
    fun evaluateRelative(board: ChessBoard): Int {
        val whiteScore = evaluateWhite(board)
        return if (board.turn == PieceColor.WHITE) whiteScore else -whiteScore
    }

    /**
     * Evaluates position in centipawns from White's perspective.
     */
    fun evaluateWhite(board: ChessBoard): Int {
        var score = 0
        var totalNonPawnMaterial = 0
        var whiteBishops = 0
        var blackBishops = 0

        for (r in 0..7) {
            for (c in 0..7) {
                val p = board.pieceAt(r, c) ?: continue
                if (p.type != PieceType.PAWN && p.type != PieceType.KING) {
                    totalNonPawnMaterial += p.type.value
                }
                if (p.type == PieceType.BISHOP) {
                    if (p.color == PieceColor.WHITE) whiteBishops++ else blackBishops++
                }
            }
        }

        val isEndgame = totalNonPawnMaterial <= 2600

        for (r in 0..7) {
            for (c in 0..7) {
                val p = board.pieceAt(r, c) ?: continue
                val valTotal = p.type.value + pstValue(p, r, c, isEndgame)
                if (p.color == PieceColor.WHITE) score += valTotal else score -= valTotal
            }
        }

        if (whiteBishops >= 2) score += 35
        if (blackBishops >= 2) score -= 35

        return score
    }

    private fun pstValue(p: Piece, r: Int, c: Int, isEndgame: Boolean): Int {
        val idx = if (p.color == PieceColor.WHITE) r * 8 + c else (7 - r) * 8 + c
        return when (p.type) {
            PieceType.PAWN -> PAWN_PST[idx]
            PieceType.KNIGHT -> KNIGHT_PST[idx]
            PieceType.BISHOP -> BISHOP_PST[idx]
            PieceType.ROOK -> ROOK_PST[idx]
            PieceType.QUEEN -> QUEEN_PST[idx]
            PieceType.KING -> if (isEndgame) KING_END_PST[idx] else KING_MID_PST[idx]
        }
    }

    fun chooseMove(
        board: ChessBoard,
        level: DifficultyLevel,
        recentPositionCounts: Map<String, Int> = emptyMap()
    ): Move? {
        val legal = board.generateLegalMoves()
        if (legal.isEmpty()) return null
        if (legal.size == 1) return legal[0]

        val ctx = SearchContext()

        // Intentional beginner mistake occasionally
        if (level.blunderChance > 0f && Random.nextFloat() < level.blunderChance) {
            val scored = scoreAllMoves(board, depth = 1, forAnalysis = false, ctx = ctx, recentPositionCounts = recentPositionCounts)
            val poolSize = (scored.size / 2).coerceAtLeast(2).coerceAtMost(scored.size)
            val pickFrom = scored.takeLast(poolSize)
            return pickFrom.random().first
        }

        val scored = scoreAllMoves(
            board = board,
            depth = level.searchDepth,
            forAnalysis = false,
            ctx = ctx,
            recentPositionCounts = recentPositionCounts
        )
        val bestScore = scored.first().second
        if (level.randomnessCentipawns <= 0) {
            return scored.first().first
        }

        val candidates = scored.filter { bestScore - it.second <= level.randomnessCentipawns }
        return if (candidates.isNotEmpty()) {
            candidates.random().first
        } else {
            scored.first().first
        }
    }

    /**
     * Returns a strong, difficulty-aware hint move so following hints on ADVANCED or MASTER
     * always matches or out-calculates the opponent instead of losing to a shallower search.
     */
    fun findHintMove(
        board: ChessBoard,
        level: DifficultyLevel,
        recentPositionCounts: Map<String, Int> = emptyMap()
    ): Pair<Move, Int>? {
        val legal = board.generateLegalMoves()
        if (legal.isEmpty()) return null
        if (legal.size == 1) {
            val only = legal[0]
            val next = board.applyMove(only)
            val score = if (next.isInCheck(next.turn) && next.generateLegalMoves(next.turn).isEmpty()) {
                MATE_SCORE - 1
            } else {
                -evaluateRelative(next)
            }
            return only to score
        }

        // The hint must out-calculate the opponent AI: guarantee at least one ply deeper than
        // the AI's own search, then keep deepening under a time budget so the hint always
        // recommends a move that is at least as strong as the AI's reply.
        val guaranteedDepth = maxOf(3, level.searchDepth + 1)
        val targetDepth = when (level) {
            DifficultyLevel.MASTER -> 6
            DifficultyLevel.ADVANCED -> 5
            DifficultyLevel.CLUB -> 5
            DifficultyLevel.CASUAL -> 4
            DifficultyLevel.BEGINNER -> 4
        }
        val extraTimeBudgetMs = when (level) {
            DifficultyLevel.MASTER -> 3000L
            DifficultyLevel.ADVANCED -> 2200L
            DifficultyLevel.CLUB -> 1400L
            else -> 900L
        }

        val ctx = SearchContext()
        var bestMove: Move = legal[0]
        var bestScore = -INF
        var pvMove: Move? = null

        // Iterative deepening: guaranteed depths complete unconditionally; deeper plies respect the time budget.
        for (depth in 1..targetDepth) {
            if (depth > guaranteedDepth) {
                ctx.deadlineNanos = System.nanoTime() + extraTimeBudgetMs * 1_000_000L
            } else {
                ctx.deadlineNanos = Long.MAX_VALUE
            }

            val result = searchRootPvs(
                board = board,
                legal = legal,
                depth = depth,
                pvMove = pvMove,
                ctx = ctx,
                recentPositionCounts = recentPositionCounts
            )

            if (ctx.aborted) {
                break
            }
            if (result != null) {
                bestMove = result.first
                bestScore = result.second
                pvMove = result.first
                // Forced mate already found; no need to spend extra time deepening further
                if (bestScore >= MATE_SCORE - 20) {
                    break
                }
            }
        }

        return bestMove to bestScore
    }

    fun getBestMoveAndEval(board: ChessBoard, depth: Int = 2): Pair<Move, Int>? {
        val ctx = SearchContext()
        val scored = scoreAllMoves(board, depth, forAnalysis = false, ctx = ctx)
        return scored.firstOrNull()
    }

    fun analyzePlayerMove(
        boardBefore: ChessBoard,
        playedMove: Move,
        depth: Int = 2
    ): MoveAnalysis? {
        val legal = boardBefore.generateLegalMoves()
        if (legal.isEmpty()) return null

        val ctx = SearchContext()
        val playedSan = boardBefore.toSan(playedMove)
        val bestPair = searchRootPvs(boardBefore, legal, depth, pvMove = null, ctx = ctx) ?: return null
        val bestMove = bestPair.first
        val bestEval = bestPair.second

        val playerEval = if (sameMove(playedMove, bestMove)) {
            bestEval
        } else {
            val next = boardBefore.applyMove(playedMove)
            if (next.isInCheck(next.turn) && next.generateLegalMoves(next.turn).isEmpty()) {
                MATE_SCORE - 1
            } else if (next.isFiftyMoveDraw() || next.isInsufficientMaterial() || next.generateLegalMoves(next.turn).isEmpty()) {
                0
            } else {
                -negamax(next, (depth - 1).coerceAtLeast(0), -INF, INF, 1, ctx)
            }
        }

        val cpLoss = (bestEval - playerEval).coerceAtLeast(0)
        // If player picked the exact best move or achieved equivalent forced mate, zero loss
        val effectiveLoss = if (
            sameMove(playedMove, bestMove) ||
            (playerEval >= MATE_SCORE - 10 && bestEval >= MATE_SCORE - 10)
        ) {
            0
        } else {
            cpLoss
        }

        val grade = when {
            effectiveLoss <= 18 -> MoveGrade.BEST
            effectiveLoss <= 60 -> MoveGrade.GOOD
            effectiveLoss <= 125 -> MoveGrade.OKAY
            effectiveLoss <= 230 -> MoveGrade.INACCURACY
            effectiveLoss <= 420 -> MoveGrade.MISTAKE
            else -> MoveGrade.BLUNDER
        }

        val bestSan = boardBefore.toSan(bestMove)
        val bestDesc = boardBefore.toPersianMoveDescription(bestMove)
        val reason = explainMoveReason(
            boardBefore = boardBefore,
            playedMove = playedMove,
            bestMove = bestMove,
            bestEval = bestEval,
            cpLoss = effectiveLoss
        )

        return MoveAnalysis(
            playedMove = playedMove,
            playedSan = playedSan,
            bestMove = bestMove,
            bestSan = bestSan,
            bestPersianDescription = bestDesc,
            bestReason = reason,
            evalBeforeCp = bestEval,
            evalAfterCp = playerEval,
            cpLoss = effectiveLoss,
            grade = grade,
            pointsDelta = grade.points
        )
    }

    private fun explainMoveReason(
        boardBefore: ChessBoard,
        playedMove: Move,
        bestMove: Move,
        bestEval: Int,
        cpLoss: Int
    ): String {
        if (cpLoss <= 18) return "دقیق‌ترین حرکت پوزیشن بود و برتری را حفظ کرد."

        val afterBest = boardBefore.applyMove(bestMove)
        val bestIsMate = afterBest.isInCheck(afterBest.turn) && afterBest.generateLegalMoves(afterBest.turn).isEmpty()
        if (bestIsMate || bestEval >= MATE_SCORE - 15) {
            return "فرصت کیش و مات حتمی از دست رفت!"
        }

        // Check if best move captures an undefended or more valuable piece
        val bestTarget = boardBefore.pieceAt(bestMove.to)
        val bestMover = boardBefore.pieceAt(bestMove.from)
        if (bestTarget != null && bestMover != null) {
            val defended = afterBest.isSquareAttacked(bestMove.to, afterBest.turn)
            if (!defended) {
                return "مهره ${bestTarget.type.persianName} حریف بی‌دفاع بود و می‌توانستی آن را رایگان بگیری."
            }
            if (bestTarget.type.value > bestMover.type.value) {
                return "با گرفتن ${bestTarget.type.persianName} برتری مادی بزرگی به دست می‌آوردی."
            }
        }

        // Check if best move creates a fork (attacks 2+ valuable enemy pieces)
        val oppColor = boardBefore.turn.opposite
        val valuableAttacked = afterBest.generateLegalMoves(boardBefore.turn).count { m ->
            m.from == bestMove.to && (afterBest.pieceAt(m.to)?.let {
                it.color == oppColor && (it.type == PieceType.KING || it.type.value >= PieceType.KNIGHT.value)
            } == true)
        }
        if (valuableAttacked >= 2 && bestMover != null) {
            return "یک چنگال تاکتیکی با ${bestMover.type.persianName} روی چند مهره ارزشمند از دست رفت."
        }

        // Check if player's move left their moved piece hanging
        val afterPlayed = boardBefore.applyMove(playedMove)
        val movedPiece = boardBefore.pieceAt(playedMove.from)
        if (movedPiece != null && movedPiece.type != PieceType.PAWN) {
            val attackedNow = afterPlayed.isSquareAttacked(playedMove.to, oppColor)
            val defendedNow = afterPlayed.isSquareAttacked(playedMove.to, boardBefore.turn)
            if (attackedNow && !defendedNow) {
                return "با این حرکت، ${movedPiece.type.persianName} در خانه ${playedMove.to.toAlgebraic()} بی‌دفاع ماند."
            }
            if (attackedNow && movedPiece.type.value >= PieceType.ROOK.value) {
                return "مهره ${movedPiece.type.persianName} در معرض خطر گرفتن قرار گرفت."
            }
        }

        if (bestMove.isCastleKingside || bestMove.isCastleQueenside) {
            return "قلعه رفتن امنیت شاه را افزایش می‌داد و رخ را وارد بازی می‌کرد."
        }

        if (bestMove.promotion != null) {
            return "فرصت ترفیع سرباز و ساخت مهره قدرتمندتر را داشتی."
        }

        if (afterBest.isInCheck(afterBest.turn)) {
            return "یک کیش تاکتیکی مؤثر در دسترس بود که ابتکار عمل را می‌گرفت."
        }

        return "این حرکت کنترل مرکز و هماهنگی مهره‌هایت را بیشتر می‌کرد."
    }

    /**
     * Exact Principal Variation Search at root; returns the single best move and exact score.
     */
    private fun searchRootPvs(
        board: ChessBoard,
        legal: List<Move>,
        depth: Int,
        pvMove: Move?,
        ctx: SearchContext,
        recentPositionCounts: Map<String, Int> = emptyMap()
    ): Pair<Move, Int>? {
        val pvPacked = pvMove?.let { packMove(it) } ?: 0
        val ordered = orderMoves(board, legal, pvPacked, ply = 0, ctx = ctx)
        if (ordered.isEmpty()) return null

        var bestMove = ordered[0]
        var bestScore = -INF
        var alpha = -INF
        val beta = INF

        for (i in ordered.indices) {
            val move = ordered[i]
            val next = board.applyMove(move)
            val seenCount = if (recentPositionCounts.isNotEmpty()) {
                recentPositionCounts[next.positionKey()] ?: 0
            } else 0

            val score = when {
                next.isInCheck(next.turn) && next.generateLegalMoves(next.turn).isEmpty() -> {
                    MATE_SCORE - 1
                }
                seenCount >= 2 || next.isFiftyMoveDraw() || next.isInsufficientMaterial() -> {
                    0
                }
                i == 0 -> {
                    -negamax(next, (depth - 1).coerceAtLeast(0), -beta, -alpha, 1, ctx)
                }
                else -> {
                    var s = -negamax(next, (depth - 1).coerceAtLeast(0), -alpha - 1, -alpha, 1, ctx)
                    if (!ctx.aborted && s > alpha) {
                        s = -negamax(next, (depth - 1).coerceAtLeast(0), -beta, -alpha, 1, ctx)
                    }
                    s
                }
            }

            if (ctx.aborted) return null

            // Mild discouragement for repeating a position once when winning (keeps play decisive)
            val adjustedScore = if (seenCount == 1 && score > 35 && score < MATE_SCORE - 100) {
                score - 25
            } else {
                score
            }

            if (i == 0 || adjustedScore > bestScore) {
                bestScore = adjustedScore
                bestMove = move
                if (adjustedScore > alpha) {
                    alpha = adjustedScore
                }
            }
        }
        return bestMove to bestScore
    }

    private fun scoreAllMoves(
        board: ChessBoard,
        depth: Int,
        forAnalysis: Boolean,
        ctx: SearchContext,
        recentPositionCounts: Map<String, Int> = emptyMap()
    ): List<Pair<Move, Int>> {
        val legal = orderMoves(board, board.generateLegalMoves(), ttMovePacked = 0, ply = 0, ctx = ctx)
        val results = ArrayList<Pair<Move, Int>>(legal.size)
        var alpha = -INF
        val beta = INF
        val windowMargin = if (forAnalysis) 800 else 220

        for (move in legal) {
            val next = board.applyMove(move)
            val seenCount = if (recentPositionCounts.isNotEmpty()) {
                recentPositionCounts[next.positionKey()] ?: 0
            } else 0
            val score = when {
                next.isInCheck(next.turn) && next.generateLegalMoves(next.turn).isEmpty() -> {
                    MATE_SCORE - 1
                }
                seenCount >= 2 || next.isFiftyMoveDraw() || next.isInsufficientMaterial() -> {
                    0
                }
                else -> {
                    -negamax(next, (depth - 1).coerceAtLeast(0), -beta, -alpha, 1, ctx)
                }
            }
            val adjustedScore = if (seenCount == 1 && score > 35 && score < MATE_SCORE - 100) {
                score - 25
            } else {
                score
            }
            results.add(move to adjustedScore)
            if (adjustedScore > alpha) {
                alpha = adjustedScore - windowMargin
            }
        }
        return results.sortedByDescending { it.second }
    }

    private fun negamax(
        board: ChessBoard,
        depth: Int,
        alphaInit: Int,
        betaInit: Int,
        ply: Int,
        ctx: SearchContext
    ): Int {
        ctx.checkTime()
        if (ctx.aborted) return 0

        if (ply >= MAX_PLY - 1) {
            return evaluateRelative(board)
        }

        if (board.isFiftyMoveDraw() || board.isInsufficientMaterial()) {
            return 0
        }

        val inCheck = board.isInCheck(board.turn)
        if (depth <= 0 && !inCheck) {
            return quiescence(board, alphaInit, betaInit, ply, QUIESCENCE_DEPTH, ctx)
        }

        var alpha = alphaInit
        var beta = betaInit
        val origAlpha = alphaInit

        val hash = computeZobristHash(board)
        val ttIdx = (hash and TT_MASK.toLong()).toInt()
        var ttMovePacked = 0
        if (ctx.ttFlags[ttIdx] != FLAG_EMPTY && ctx.ttKeys[ttIdx] == hash) {
            ttMovePacked = ctx.ttBestMove[ttIdx]
            if (ctx.ttDepths[ttIdx].toInt() >= depth) {
                var ttScore = ctx.ttScores[ttIdx]
                if (ttScore > MATE_SCORE - 100) ttScore -= ply
                else if (ttScore < -(MATE_SCORE - 100)) ttScore += ply

                when (ctx.ttFlags[ttIdx]) {
                    FLAG_EXACT -> return ttScore
                    FLAG_LOWER -> if (ttScore > alpha) alpha = ttScore
                    FLAG_UPPER -> if (ttScore < beta) beta = ttScore
                }
                if (alpha >= beta) return ttScore
            }
        }

        val legal = board.generateLegalMoves()
        if (legal.isEmpty()) {
            return if (inCheck) -MATE_SCORE + ply else 0
        }

        val ordered = orderMoves(board, legal, ttMovePacked, ply, ctx)
        var best = -INF
        var bestPacked = 0

        // Single-ply check extension so forcing checks don't hit the horizon while defending mate
        val effectiveDepth = if (depth <= 0 && inCheck) 1 else depth

        for (i in ordered.indices) {
            val move = ordered[i]
            val isQuiet = board.pieceAt(move.to) == null && !move.isEnPassant && move.promotion == null
            val next = board.applyMove(move)
            val score = if (i == 0) {
                -negamax(next, effectiveDepth - 1, -beta, -alpha, ply + 1, ctx)
            } else {
                var s = -negamax(next, effectiveDepth - 1, -alpha - 1, -alpha, ply + 1, ctx)
                if (!ctx.aborted && s > alpha && s < beta) {
                    s = -negamax(next, effectiveDepth - 1, -beta, -alpha, ply + 1, ctx)
                }
                s
            }
            if (ctx.aborted) return 0

            if (score > best) {
                best = score
                bestPacked = packMove(move)
            }
            if (score > alpha) {
                alpha = score
            }
            if (alpha >= beta) {
                if (isQuiet) {
                    ctx.storeKiller(ply, packMove(move))
                }
                break
            }
        }

        val flag = when {
            best <= origAlpha -> FLAG_UPPER
            best >= beta -> FLAG_LOWER
            else -> FLAG_EXACT
        }
        ctx.storeTt(hash, effectiveDepth, flag, best, ply, bestPacked)
        return best
    }

    private fun quiescence(
        board: ChessBoard,
        alphaInit: Int,
        beta: Int,
        ply: Int,
        qDepth: Int,
        ctx: SearchContext
    ): Int {
        ctx.checkTime()
        if (ctx.aborted) return 0
        if (ply >= MAX_PLY - 1) return evaluateRelative(board)

        val inCheck = board.isInCheck(board.turn)
        var alpha = alphaInit

        if (inCheck) {
            // Never stand pat while in check: search all legal evasions or detect checkmate.
            val evasions = board.generateLegalMoves()
            if (evasions.isEmpty()) return -MATE_SCORE + ply
            if (qDepth <= 0) return evaluateRelative(board)

            val ordered = orderMoves(board, evasions, ttMovePacked = 0, ply = ply, ctx = ctx)
            for (move in ordered) {
                val next = board.applyMove(move)
                val score = -quiescence(next, -beta, -alpha, ply + 1, qDepth - 1, ctx)
                if (ctx.aborted) return 0
                if (score >= beta) return beta
                if (score > alpha) alpha = score
            }
            return alpha
        }

        val standPat = evaluateRelative(board)
        if (standPat >= beta) return beta
        if (standPat > alpha) alpha = standPat
        if (qDepth <= 0) return standPat

        val allMoves = board.generateLegalMoves()
        if (allMoves.isEmpty()) return 0

        val captures = allMoves.filter { move ->
            board.pieceAt(move.to) != null || move.isEnPassant || move.promotion != null
        }
        if (captures.isEmpty()) return standPat

        val ordered = orderMoves(board, captures, ttMovePacked = 0, ply = ply, ctx = ctx)
        for (move in ordered) {
            val next = board.applyMove(move)
            val score = -quiescence(next, -beta, -alpha, ply + 1, qDepth - 1, ctx)
            if (ctx.aborted) return 0
            if (score >= beta) return beta
            if (score > alpha) alpha = score
        }
        return alpha
    }

    private fun orderMoves(
        board: ChessBoard,
        moves: List<Move>,
        ttMovePacked: Int,
        ply: Int,
        ctx: SearchContext
    ): List<Move> {
        val k0 = if (ply in 0 until MAX_PLY) ctx.killers[ply][0] else 0
        val k1 = if (ply in 0 until MAX_PLY) ctx.killers[ply][1] else 0

        return moves.sortedByDescending { move ->
            val packed = packMove(move)
            if (ttMovePacked != 0 && packed == ttMovePacked) {
                1_000_000
            } else {
                var score = 0
                val target = board.pieceAt(move.to)
                val moving = board.pieceAt(move.from)
                if (target != null && moving != null) {
                    // MVV-LVA capture ordering
                    score += 10 * target.type.value - moving.type.value + 50_000
                } else if (move.isEnPassant) {
                    score += 50_900
                }
                if (move.promotion != null) {
                    score += move.promotion.value + 40_000
                }
                if (target == null && !move.isEnPassant && move.promotion == null) {
                    if (packed == k0) score += 20_000
                    else if (packed == k1) score += 15_000
                }
                if (move.isCastleKingside || move.isCastleQueenside) {
                    score += 1_500
                }
                if (moving != null) {
                    val fromIdx = if (moving.color == PieceColor.WHITE) move.from.row * 8 + move.from.col else (7 - move.from.row) * 8 + move.from.col
                    val toIdx = if (moving.color == PieceColor.WHITE) move.to.row * 8 + move.to.col else (7 - move.to.row) * 8 + move.to.col
                    val delta = when (moving.type) {
                        PieceType.PAWN -> PAWN_PST[toIdx] - PAWN_PST[fromIdx]
                        PieceType.KNIGHT -> KNIGHT_PST[toIdx] - KNIGHT_PST[fromIdx]
                        PieceType.BISHOP -> BISHOP_PST[toIdx] - BISHOP_PST[fromIdx]
                        PieceType.ROOK -> ROOK_PST[toIdx] - ROOK_PST[fromIdx]
                        PieceType.QUEEN -> QUEEN_PST[toIdx] - QUEEN_PST[fromIdx]
                        PieceType.KING -> KING_MID_PST[toIdx] - KING_MID_PST[fromIdx]
                    }
                    score += delta
                }
                score
            }
        }
    }

    fun formatEvalText(whiteEvalCp: Int): String {
        return when {
            whiteEvalCp >= MATE_SCORE - 50 -> "مات +"
            whiteEvalCp <= -(MATE_SCORE - 50) -> "مات -"
            abs(whiteEvalCp) < 15 -> "0.0"
            else -> {
                val pawns = whiteEvalCp / 100.0
                if (pawns > 0) String.format("+%.1f", pawns) else String.format("%.1f", pawns)
            }
        }
    }
}
