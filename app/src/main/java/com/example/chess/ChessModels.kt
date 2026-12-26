package com.example.chess

enum class PieceColor {
    WHITE, BLACK;

    val opposite: PieceColor
        get() = if (this == WHITE) BLACK else WHITE

    val persianName: String
        get() = if (this == WHITE) "سفید" else "سیاه"
}

enum class PieceType(val value: Int, val symbol: Char, val persianName: String) {
    PAWN(100, 'P', "سرباز"),
    KNIGHT(320, 'N', "اسب"),
    BISHOP(330, 'B', "فیل"),
    ROOK(500, 'R', "رخ"),
    QUEEN(900, 'Q', "وزیر"),
    KING(20000, 'K', "شاه");

    companion object {
        fun fromChar(c: Char): PieceType? = when (c.uppercaseChar()) {
            'P' -> PAWN
            'N' -> KNIGHT
            'B' -> BISHOP
            'R' -> ROOK
            'Q' -> QUEEN
            'K' -> KING
            else -> null
        }
    }
}

data class Piece(val color: PieceColor, val type: PieceType) {
    val fenChar: Char
        get() = if (color == PieceColor.WHITE) type.symbol else type.symbol.lowercaseChar()
}

data class Square(val row: Int, val col: Int) {
    val isValid: Boolean
        get() = row in 0..7 && col in 0..7

    fun toAlgebraic(): String {
        val file = ('a' + col)
        val rank = (8 - row)
        return "$file$rank"
    }

    companion object {
        fun fromAlgebraic(str: String): Square? {
            if (str.length != 2) return null
            val col = str[0] - 'a'
            val row = 8 - (str[1] - '0')
            val sq = Square(row, col)
            return if (sq.isValid) sq else null
        }
    }
}

data class Move(
    val from: Square,
    val to: Square,
    val promotion: PieceType? = null,
    val isEnPassant: Boolean = false,
    val isCastleKingside: Boolean = false,
    val isCastleQueenside: Boolean = false
) {
    fun toUci(): String {
        val promo = promotion?.symbol?.lowercaseChar()?.toString() ?: ""
        return "${from.toAlgebraic()}${to.toAlgebraic()}$promo"
    }

    fun matchesUci(uci: String): Boolean {
        if (uci.length < 4) return false
        val base = "${from.toAlgebraic()}${to.toAlgebraic()}"
        if (!uci.startsWith(base)) return false
        return if (uci.length == 5) {
            promotion?.symbol?.lowercaseChar() == uci[4].lowercaseChar()
        } else {
            promotion == null
        }
    }
}

data class CastlingRights(
    val whiteKingSide: Boolean = true,
    val whiteQueenSide: Boolean = true,
    val blackKingSide: Boolean = true,
    val blackQueenSide: Boolean = true
) {
    fun toFen(): String {
        val sb = StringBuilder()
        if (whiteKingSide) sb.append('K')
        if (whiteQueenSide) sb.append('Q')
        if (blackKingSide) sb.append('k')
        if (blackQueenSide) sb.append('q')
        return if (sb.isEmpty()) "-" else sb.toString()
    }

    companion object {
        fun fromFen(str: String): CastlingRights = CastlingRights(
            whiteKingSide = 'K' in str,
            whiteQueenSide = 'Q' in str,
            blackKingSide = 'k' in str,
            blackQueenSide = 'q' in str
        )
    }
}

enum class GameStatus {
    PLAYING,
    CHECK,
    CHECKMATE,
    STALEMATE,
    DRAW_INSUFFICIENT,
    DRAW_FIFTY_MOVE,
    DRAW_REPETITION
}

enum class DifficultyLevel(
    val id: Int,
    val persianTitle: String,
    val subtitle: String,
    val estimatedElo: Int,
    val searchDepth: Int,
    val randomnessCentipawns: Int,
    val blunderChance: Float
) {
    BEGINNER(0, "مبتدی", "مناسب شروع یادگیری", 650, 1, 220, 0.30f),
    CASUAL(1, "تازه‌کار", "حریف آرام و آموزشی", 1000, 1, 100, 0.14f),
    CLUB(2, "متوسط", "بازی متعادل باشگاهی", 1400, 2, 45, 0.05f),
    ADVANCED(3, "پیشرفته", "محاسبات تاکتیکی دقیق", 1750, 3, 15, 0.01f),
    MASTER(4, "استاد", "قدرت کامل و بدون بخشش", 2050, 3, 0, 0.0f);

    companion object {
        fun fromId(id: Int): DifficultyLevel = entries.find { it.id == id } ?: CLUB
    }
}

enum class MoveGrade(
    val persianLabel: String,
    val symbol: String,
    val points: Int,
    val isMissedOpportunity: Boolean
) {
    BEST("بهترین حرکت", "★", 25, false),
    GOOD("حرکت عالی", "!", 15, false),
    OKAY("حرکت قابل قبول", "•", 5, false),
    INACCURACY("دقت کم", "?!", -10, true),
    MISTAKE("اشتباه", "?", -25, true),
    BLUNDER("اشتباه بزرگ", "??", -50, true)
}

data class MoveAnalysis(
    val playedMove: Move,
    val playedSan: String,
    val bestMove: Move,
    val bestSan: String,
    val bestPersianDescription: String,
    val bestReason: String,
    val evalBeforeCp: Int,
    val evalAfterCp: Int,
    val cpLoss: Int,
    val grade: MoveGrade,
    val pointsDelta: Int
)

data class MissedOpportunity(
    val id: Int,
    val moveNumber: Int,
    val preBoardFen: String,
    val playedMove: Move,
    val playedSan: String,
    val bestMove: Move,
    val bestSan: String,
    val bestDescription: String,
    val bestReason: String,
    val cpLoss: Int,
    val grade: MoveGrade,
    val historyIndexBefore: Int
)

data class MoveRecord(
    val moveNumber: Int,
    val color: PieceColor,
    val move: Move,
    val san: String,
    val grade: MoveGrade? = null,
    val pointsDelta: Int? = null
)

data class CapturedInfo(
    val whiteCaptured: List<PieceType>, // Black pieces captured by White
    val blackCaptured: List<PieceType>, // White pieces captured by Black
    val materialAdvantageWhite: Int
)

enum class GameResultType(val persianLabel: String) {
    WIN("برد"),
    LOSS("باخت"),
    DRAW("مساوی")
}
