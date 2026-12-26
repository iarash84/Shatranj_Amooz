package com.example.chess

import kotlin.math.abs

class ChessBoard private constructor(
    private val squares: Array<Piece?>,
    val turn: PieceColor,
    val castling: CastlingRights,
    val enPassantTarget: Square?,
    val halfMoveClock: Int,
    val fullMoveNumber: Int
) {
    fun pieceAt(row: Int, col: Int): Piece? {
        if (row !in 0..7 || col !in 0..7) return null
        return squares[row * 8 + col]
    }

    fun pieceAt(sq: Square): Piece? = pieceAt(sq.row, sq.col)

    fun allPieces(): List<Pair<Square, Piece>> {
        val list = ArrayList<Pair<Square, Piece>>(32)
        for (r in 0..7) {
            for (c in 0..7) {
                val p = squares[r * 8 + c]
                if (p != null) list.add(Square(r, c) to p)
            }
        }
        return list
    }

    fun findKing(color: PieceColor): Square? {
        for (r in 0..7) {
            for (c in 0..7) {
                val p = squares[r * 8 + c]
                if (p != null && p.color == color && p.type == PieceType.KING) {
                    return Square(r, c)
                }
            }
        }
        return null
    }

    fun isSquareAttacked(target: Square, byColor: PieceColor): Boolean {
        val tr = target.row
        val tc = target.col

        // Pawn attacks
        val pawnRow = if (byColor == PieceColor.WHITE) tr + 1 else tr - 1
        if (pawnRow in 0..7) {
            if (tc - 1 >= 0) {
                val p = pieceAt(pawnRow, tc - 1)
                if (p != null && p.color == byColor && p.type == PieceType.PAWN) return true
            }
            if (tc + 1 <= 7) {
                val p = pieceAt(pawnRow, tc + 1)
                if (p != null && p.color == byColor && p.type == PieceType.PAWN) return true
            }
        }

        // Knight attacks
        for (d in KNIGHT_DELTAS) {
            val r = tr + d[0]
            val c = tc + d[1]
            if (r in 0..7 && c in 0..7) {
                val p = pieceAt(r, c)
                if (p != null && p.color == byColor && p.type == PieceType.KNIGHT) return true
            }
        }

        // King attacks
        for (dr in -1..1) {
            for (dc in -1..1) {
                if (dr == 0 && dc == 0) continue
                val r = tr + dr
                val c = tc + dc
                if (r in 0..7 && c in 0..7) {
                    val p = pieceAt(r, c)
                    if (p != null && p.color == byColor && p.type == PieceType.KING) return true
                }
            }
        }

        // Rook / Queen orthogonal attacks
        for (d in ORTHO_DIRS) {
            var r = tr + d[0]
            var c = tc + d[1]
            while (r in 0..7 && c in 0..7) {
                val p = pieceAt(r, c)
                if (p != null) {
                    if (p.color == byColor && (p.type == PieceType.ROOK || p.type == PieceType.QUEEN)) {
                        return true
                    }
                    break
                }
                r += d[0]
                c += d[1]
            }
        }

        // Bishop / Queen diagonal attacks
        for (d in DIAG_DIRS) {
            var r = tr + d[0]
            var c = tc + d[1]
            while (r in 0..7 && c in 0..7) {
                val p = pieceAt(r, c)
                if (p != null) {
                    if (p.color == byColor && (p.type == PieceType.BISHOP || p.type == PieceType.QUEEN)) {
                        return true
                    }
                    break
                }
                r += d[0]
                c += d[1]
            }
        }

        return false
    }

    fun isInCheck(color: PieceColor = turn): Boolean {
        val kingSq = findKing(color) ?: return false
        return isSquareAttacked(kingSq, color.opposite)
    }

    fun generateLegalMoves(color: PieceColor = turn): List<Move> {
        val pseudo = generatePseudoLegalMoves(color)
        val legal = ArrayList<Move>(pseudo.size)
        for (move in pseudo) {
            val next = applyMoveUnchecked(move)
            if (!next.isInCheck(color)) {
                legal.add(move)
            }
        }
        return legal
    }

    fun legalMovesFrom(from: Square): List<Move> {
        val p = pieceAt(from) ?: return emptyList()
        if (p.color != turn) return emptyList()
        return generateLegalMoves(turn).filter { it.from == from }
    }

    fun applyMove(move: Move): ChessBoard {
        return applyMoveUnchecked(move)
    }

    private fun applyMoveUnchecked(move: Move): ChessBoard {
        val next = squares.copyOf()
        val moving = next[move.from.row * 8 + move.from.col] ?: return this
        val captured = next[move.to.row * 8 + move.to.col]

        next[move.from.row * 8 + move.from.col] = null
        next[move.to.row * 8 + move.to.col] = if (move.promotion != null) {
            Piece(moving.color, move.promotion)
        } else {
            moving
        }

        // Handle en passant capture
        if (move.isEnPassant) {
            val capturedPawnRow = if (moving.color == PieceColor.WHITE) move.to.row + 1 else move.to.row - 1
            next[capturedPawnRow * 8 + move.to.col] = null
        }

        // Handle castling rook move
        if (move.isCastleKingside) {
            val row = move.from.row
            next[row * 8 + 5] = next[row * 8 + 7]
            next[row * 8 + 7] = null
        } else if (move.isCastleQueenside) {
            val row = move.from.row
            next[row * 8 + 3] = next[row * 8 + 0]
            next[row * 8 + 0] = null
        }

        // Update en passant target
        val newEnPassant = if (moving.type == PieceType.PAWN && abs(move.to.row - move.from.row) == 2) {
            Square((move.from.row + move.to.row) / 2, move.from.col)
        } else {
            null
        }

        // Update castling rights
        var wk = castling.whiteKingSide
        var wq = castling.whiteQueenSide
        var bk = castling.blackKingSide
        var bq = castling.blackQueenSide

        if (moving.type == PieceType.KING) {
            if (moving.color == PieceColor.WHITE) {
                wk = false; wq = false
            } else {
                bk = false; bq = false
            }
        }
        if (move.from == Square(7, 0) || move.to == Square(7, 0)) wq = false
        if (move.from == Square(7, 7) || move.to == Square(7, 7)) wk = false
        if (move.from == Square(0, 0) || move.to == Square(0, 0)) bq = false
        if (move.from == Square(0, 7) || move.to == Square(0, 7)) bk = false

        val newHalfMove = if (moving.type == PieceType.PAWN || captured != null || move.isEnPassant) {
            0
        } else {
            halfMoveClock + 1
        }
        val newFullMove = if (turn == PieceColor.BLACK) fullMoveNumber + 1 else fullMoveNumber

        return ChessBoard(
            squares = next,
            turn = turn.opposite,
            castling = CastlingRights(wk, wq, bk, bq),
            enPassantTarget = newEnPassant,
            halfMoveClock = newHalfMove,
            fullMoveNumber = newFullMove
        )
    }

    private fun generatePseudoLegalMoves(color: PieceColor): List<Move> {
        val moves = ArrayList<Move>(40)
        for (r in 0..7) {
            for (c in 0..7) {
                val p = squares[r * 8 + c] ?: continue
                if (p.color != color) continue
                val from = Square(r, c)
                when (p.type) {
                    PieceType.PAWN -> addPawnMoves(from, color, moves)
                    PieceType.KNIGHT -> addKnightMoves(from, color, moves)
                    PieceType.BISHOP -> addSlidingMoves(from, color, DIAG_DIRS, moves)
                    PieceType.ROOK -> addSlidingMoves(from, color, ORTHO_DIRS, moves)
                    PieceType.QUEEN -> {
                        addSlidingMoves(from, color, ORTHO_DIRS, moves)
                        addSlidingMoves(from, color, DIAG_DIRS, moves)
                    }
                    PieceType.KING -> addKingMoves(from, color, moves)
                }
            }
        }
        return moves
    }

    private fun addPawnMoves(from: Square, color: PieceColor, out: MutableList<Move>) {
        val dir = if (color == PieceColor.WHITE) -1 else 1
        val startRow = if (color == PieceColor.WHITE) 6 else 1
        val promoRow = if (color == PieceColor.WHITE) 0 else 7

        val oneStep = from.row + dir
        if (oneStep in 0..7 && pieceAt(oneStep, from.col) == null) {
            val to = Square(oneStep, from.col)
            if (oneStep == promoRow) {
                addPromotions(from, to, out)
            } else {
                out.add(Move(from, to))
                val twoStep = from.row + 2 * dir
                if (from.row == startRow && pieceAt(twoStep, from.col) == null) {
                    out.add(Move(from, Square(twoStep, from.col)))
                }
            }
        }

        // Diagonal captures + en passant
        for (dc in listOf(-1, 1)) {
            val tc = from.col + dc
            val tr = from.row + dir
            if (tr in 0..7 && tc in 0..7) {
                val target = pieceAt(tr, tc)
                val to = Square(tr, tc)
                if (target != null && target.color != color) {
                    if (tr == promoRow) {
                        addPromotions(from, to, out)
                    } else {
                        out.add(Move(from, to))
                    }
                } else if (enPassantTarget != null && enPassantTarget == to) {
                    out.add(Move(from, to, isEnPassant = true))
                }
            }
        }
    }

    private fun addPromotions(from: Square, to: Square, out: MutableList<Move>) {
        out.add(Move(from, to, promotion = PieceType.QUEEN))
        out.add(Move(from, to, promotion = PieceType.ROOK))
        out.add(Move(from, to, promotion = PieceType.BISHOP))
        out.add(Move(from, to, promotion = PieceType.KNIGHT))
    }

    private fun addKnightMoves(from: Square, color: PieceColor, out: MutableList<Move>) {
        for (d in KNIGHT_DELTAS) {
            val r = from.row + d[0]
            val c = from.col + d[1]
            if (r in 0..7 && c in 0..7) {
                val target = pieceAt(r, c)
                if (target == null || target.color != color) {
                    out.add(Move(from, Square(r, c)))
                }
            }
        }
    }

    private fun addSlidingMoves(
        from: Square,
        color: PieceColor,
        dirs: Array<IntArray>,
        out: MutableList<Move>
    ) {
        for (d in dirs) {
            var r = from.row + d[0]
            var c = from.col + d[1]
            while (r in 0..7 && c in 0..7) {
                val target = pieceAt(r, c)
                if (target == null) {
                    out.add(Move(from, Square(r, c)))
                } else {
                    if (target.color != color) {
                        out.add(Move(from, Square(r, c)))
                    }
                    break
                }
                r += d[0]
                c += d[1]
            }
        }
    }

    private fun addKingMoves(from: Square, color: PieceColor, out: MutableList<Move>) {
        for (dr in -1..1) {
            for (dc in -1..1) {
                if (dr == 0 && dc == 0) continue
                val r = from.row + dr
                val c = from.col + dc
                if (r in 0..7 && c in 0..7) {
                    val target = pieceAt(r, c)
                    if (target == null || target.color != color) {
                        out.add(Move(from, Square(r, c)))
                    }
                }
            }
        }

        // Castling
        val homeRow = if (color == PieceColor.WHITE) 7 else 0
        if (from.row == homeRow && from.col == 4 && !isSquareAttacked(from, color.opposite)) {
            val canKingSide = if (color == PieceColor.WHITE) castling.whiteKingSide else castling.blackKingSide
            val canQueenSide = if (color == PieceColor.WHITE) castling.whiteQueenSide else castling.blackQueenSide

            if (canKingSide &&
                pieceAt(homeRow, 5) == null &&
                pieceAt(homeRow, 6) == null &&
                pieceAt(homeRow, 7)?.let { it.color == color && it.type == PieceType.ROOK } == true &&
                !isSquareAttacked(Square(homeRow, 5), color.opposite) &&
                !isSquareAttacked(Square(homeRow, 6), color.opposite)
            ) {
                out.add(Move(from, Square(homeRow, 6), isCastleKingside = true))
            }

            if (canQueenSide &&
                pieceAt(homeRow, 3) == null &&
                pieceAt(homeRow, 2) == null &&
                pieceAt(homeRow, 1) == null &&
                pieceAt(homeRow, 0)?.let { it.color == color && it.type == PieceType.ROOK } == true &&
                !isSquareAttacked(Square(homeRow, 3), color.opposite) &&
                !isSquareAttacked(Square(homeRow, 2), color.opposite)
            ) {
                out.add(Move(from, Square(homeRow, 2), isCastleQueenside = true))
            }
        }
    }

    fun getGameStatus(positionCounts: Map<String, Int> = emptyMap()): GameStatus {
        val legal = generateLegalMoves(turn)
        val inCheck = isInCheck(turn)
        if (legal.isEmpty()) {
            return if (inCheck) GameStatus.CHECKMATE else GameStatus.STALEMATE
        }
        if (isInsufficientMaterial()) return GameStatus.DRAW_INSUFFICIENT
        if (isFiftyMoveDraw()) return GameStatus.DRAW_FIFTY_MOVE
        if ((positionCounts[positionKey()] ?: 0) >= 3) return GameStatus.DRAW_REPETITION
        return if (inCheck) GameStatus.CHECK else GameStatus.PLAYING
    }

    fun isFiftyMoveDraw(): Boolean = halfMoveClock >= 100

    fun isInsufficientMaterial(): Boolean {
        var count = 0
        var firstType: PieceType? = null
        var firstSquareColor = 0
        var secondType: PieceType? = null
        var secondSquareColor = 0

        for (i in 0..63) {
            val p = squares[i] ?: continue
            if (p.type == PieceType.KING) continue
            if (p.type == PieceType.PAWN || p.type == PieceType.ROOK || p.type == PieceType.QUEEN) {
                return false
            }
            count++
            if (count == 1) {
                firstType = p.type
                firstSquareColor = ((i / 8) + (i % 8)) and 1
            } else if (count == 2) {
                secondType = p.type
                secondSquareColor = ((i / 8) + (i % 8)) and 1
            } else {
                return false
            }
        }

        if (count == 0) return true
        if (count == 1) return firstType == PieceType.KNIGHT || firstType == PieceType.BISHOP
        return firstType == PieceType.BISHOP && secondType == PieceType.BISHOP && firstSquareColor == secondSquareColor
    }

    fun positionKey(): String {
        val sb = StringBuilder(80)
        for (r in 0..7) {
            var empty = 0
            for (c in 0..7) {
                val p = squares[r * 8 + c]
                if (p == null) {
                    empty++
                } else {
                    if (empty > 0) {
                        sb.append(empty); empty = 0
                    }
                    sb.append(p.fenChar)
                }
            }
            if (empty > 0) sb.append(empty)
            if (r < 7) sb.append('/')
        }
        sb.append(' ').append(if (turn == PieceColor.WHITE) 'w' else 'b')
        sb.append(' ').append(castling.toFen())
        sb.append(' ').append(enPassantTarget?.toAlgebraic() ?: "-")
        return sb.toString()
    }

    fun toFen(): String = "${positionKey()} $halfMoveClock $fullMoveNumber"

    fun toSan(move: Move): String {
        if (move.isCastleKingside) return appendCheckSuffix(move, "O-O")
        if (move.isCastleQueenside) return appendCheckSuffix(move, "O-O-O")
        val moving = pieceAt(move.from) ?: return move.toUci()
        val captured = pieceAt(move.to) != null || move.isEnPassant
        val sb = StringBuilder()

        if (moving.type != PieceType.PAWN) {
            sb.append(moving.type.symbol)
            // Disambiguation
            val ambiguous = generateLegalMoves(moving.color).filter {
                it.to == move.to && it.from != move.from && pieceAt(it.from)?.type == moving.type
            }
            if (ambiguous.isNotEmpty()) {
                val sameFile = ambiguous.any { it.from.col == move.from.col }
                val sameRank = ambiguous.any { it.from.row == move.from.row }
                when {
                    !sameFile -> sb.append('a' + move.from.col)
                    !sameRank -> sb.append(8 - move.from.row)
                    else -> sb.append(move.from.toAlgebraic())
                }
            }
        } else if (captured) {
            sb.append('a' + move.from.col)
        }

        if (captured) sb.append('x')
        sb.append(move.to.toAlgebraic())
        if (move.promotion != null) {
            sb.append('=').append(move.promotion.symbol)
        }
        return appendCheckSuffix(move, sb.toString())
    }

    private fun appendCheckSuffix(move: Move, base: String): String {
        val next = applyMoveUnchecked(move)
        return when {
            !next.isInCheck(next.turn) -> base
            next.generateLegalMoves(next.turn).isEmpty() -> "$base#"
            else -> "$base+"
        }
    }

    fun toPersianMoveDescription(move: Move): String {
        if (move.isCastleKingside) return "قلعه کوچک (O-O)"
        if (move.isCastleQueenside) return "قلعه بزرگ (O-O-O)"
        val moving = pieceAt(move.from) ?: return move.to.toAlgebraic()
        val target = pieceAt(move.to)
        val isCapture = target != null || move.isEnPassant
        val next = applyMoveUnchecked(move)
        val isMate = next.isInCheck(next.turn) && next.generateLegalMoves(next.turn).isEmpty()
        val isCheck = next.isInCheck(next.turn)

        val core = when {
            isCapture -> "${moving.type.persianName} در ${move.to.toAlgebraic()} می‌زند"
            else -> "${moving.type.persianName} به ${move.to.toAlgebraic()}"
        }
        val promo = move.promotion?.let { " (ترفیع به ${it.persianName})" } ?: ""
        val suffix = when {
            isMate -> " — کیش و مات!"
            isCheck -> " — کیش!"
            else -> ""
        }
        return "$core$promo$suffix"
    }

    fun calculateCaptured(): CapturedInfo {
        val startCounts = mapOf(
            PieceType.PAWN to 8,
            PieceType.KNIGHT to 2,
            PieceType.BISHOP to 2,
            PieceType.ROOK to 2,
            PieceType.QUEEN to 1
        )
        val whitePresent = mutableMapOf<PieceType, Int>()
        val blackPresent = mutableMapOf<PieceType, Int>()
        var whiteScore = 0
        var blackScore = 0

        for (p in squares) {
            if (p == null || p.type == PieceType.KING) continue
            val map = if (p.color == PieceColor.WHITE) whitePresent else blackPresent
            map[p.type] = (map[p.type] ?: 0) + 1
            if (p.color == PieceColor.WHITE) whiteScore += p.type.value / 100
            else blackScore += p.type.value / 100
        }

        val order = listOf(PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT, PieceType.PAWN)
        val whiteCaptured = mutableListOf<PieceType>()
        val blackCaptured = mutableListOf<PieceType>()

        for (t in order) {
            val missingBlack = ((startCounts[t] ?: 0) - (blackPresent[t] ?: 0)).coerceAtLeast(0)
            repeat(missingBlack) { whiteCaptured.add(t) }
            val missingWhite = ((startCounts[t] ?: 0) - (whitePresent[t] ?: 0)).coerceAtLeast(0)
            repeat(missingWhite) { blackCaptured.add(t) }
        }

        return CapturedInfo(
            whiteCaptured = whiteCaptured,
            blackCaptured = blackCaptured,
            materialAdvantageWhite = whiteScore - blackScore
        )
    }

    companion object {
        const val START_FEN = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"

        private val KNIGHT_DELTAS = arrayOf(
            intArrayOf(-2, -1), intArrayOf(-2, 1),
            intArrayOf(-1, -2), intArrayOf(-1, 2),
            intArrayOf(1, -2), intArrayOf(1, 2),
            intArrayOf(2, -1), intArrayOf(2, 1)
        )
        private val ORTHO_DIRS = arrayOf(
            intArrayOf(-1, 0), intArrayOf(1, 0),
            intArrayOf(0, -1), intArrayOf(0, 1)
        )
        private val DIAG_DIRS = arrayOf(
            intArrayOf(-1, -1), intArrayOf(-1, 1),
            intArrayOf(1, -1), intArrayOf(1, 1)
        )

        fun startPosition(): ChessBoard = fromFen(START_FEN)

        fun fromFen(fen: String): ChessBoard {
            val parts = fen.trim().split(Regex("\\s+"))
            val squares = arrayOfNulls<Piece>(64)
            val ranks = parts[0].split('/')
            for (r in 0..7) {
                val rankStr = ranks.getOrNull(r) ?: continue
                var c = 0
                for (ch in rankStr) {
                    if (ch.isDigit()) {
                        c += ch - '0'
                    } else {
                        val type = PieceType.fromChar(ch)
                        if (type != null && c in 0..7) {
                            val color = if (ch.isUpperCase()) PieceColor.WHITE else PieceColor.BLACK
                            squares[r * 8 + c] = Piece(color, type)
                        }
                        c++
                    }
                }
            }
            val turn = if (parts.getOrNull(1) == "b") PieceColor.BLACK else PieceColor.WHITE
            val castling = CastlingRights.fromFen(parts.getOrNull(2) ?: "KQkq")
            val ep = parts.getOrNull(3)?.takeIf { it != "-" }?.let { Square.fromAlgebraic(it) }
            val half = parts.getOrNull(4)?.toIntOrNull() ?: 0
            val full = parts.getOrNull(5)?.toIntOrNull() ?: 1
            return ChessBoard(squares, turn, castling, ep, half, full)
        }
    }
}
