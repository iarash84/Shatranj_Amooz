package com.example.chess

enum class PuzzleDifficulty(val id: String, val persianLabel: String, val rewardPoints: Int) {
    EASY("easy", "آسان", 30),
    MEDIUM("medium", "متوسط", 50),
    HARD("hard", "سخت", 80)
}

data class ChessPuzzle(
    val id: String,
    val title: String,
    val motif: String,
    val difficulty: PuzzleDifficulty,
    val fen: String,
    val solutionUci: List<String>, // alternating: player move, opponent forced reply, player move...
    val hintText: String,
    val explanation: String
) {
    val sideToMove: PieceColor
        get() = if (fen.split(" ").getOrNull(1) == "b") PieceColor.BLACK else PieceColor.WHITE

    val rewardPoints: Int
        get() = difficulty.rewardPoints
}

object ChessPuzzleRepository {
    /**
     * All 100 verified puzzles strictly ordered from easiest to hardest:
     * 1..34  -> EASY (Mate-in-1: back-rank -> ladder -> corner -> batteries -> minor/pawn/promotion)
     * 35..70 -> MEDIUM (captures -> forks -> skewers -> pins -> discovered checks -> classic mates -> underpromotions)
     * 71..100 -> HARD (forced Mate-in-2: Queen+Knight -> deflections -> windmills -> sacrifices -> 1858 Opera Game)
     */
    val allPuzzles: List<ChessPuzzle> = easyPuzzles + mediumPuzzles + hardPuzzles

    private val indexById: Map<String, Int> by lazy {
        allPuzzles.withIndex().associate { (index, puzzle) -> puzzle.id to index }
    }

    fun orderNumberOf(puzzleId: String): Int = (indexById[puzzleId] ?: 0) + 1

    fun indexOf(puzzleId: String): Int = indexById[puzzleId] ?: -1

    /**
     * Returns the index of the first unsolved puzzle (0..allPuzzles.size).
     * Equals allPuzzles.size when all 100 puzzles have been solved.
     */
    fun firstUnsolvedIndex(solvedIds: Set<String>): Int {
        val idx = allPuzzles.indexOfFirst { it.id !in solvedIds }
        return if (idx == -1) allPuzzles.size else idx
    }

    /**
     * Strict sequential unlock: puzzle #0 is always unlocked, and puzzle #k is unlocked
     * only when every preceding puzzle 0..(k-1) has been solved.
     */
    fun isPuzzleUnlocked(puzzle: ChessPuzzle, solvedIds: Set<String>): Boolean {
        val idx = indexById[puzzle.id] ?: return false
        return idx <= firstUnsolvedIndex(solvedIds)
    }

    /**
     * A difficulty tier is unlocked once the player has solved every puzzle before that tier.
     */
    fun isDifficultyUnlocked(difficulty: PuzzleDifficulty, solvedIds: Set<String>): Boolean {
        val firstOfTier = allPuzzles.indexOfFirst { it.difficulty == difficulty }
        if (firstOfTier <= 0) return true
        return firstUnsolvedIndex(solvedIds) >= firstOfTier
    }

    /**
     * Returns a concise Persian explanation when a puzzle is locked, or null if unlocked.
     */
    fun lockReason(puzzle: ChessPuzzle, solvedIds: Set<String>): String? {
        val idx = indexById[puzzle.id] ?: return null
        val firstUnsolved = firstUnsolvedIndex(solvedIds)
        if (idx <= firstUnsolved) return null

        val blocker = allPuzzles[firstUnsolved]
        return if (blocker.difficulty != puzzle.difficulty) {
            "ابتدا همه معماهای سطح ${blocker.difficulty.persianLabel} را کامل کن (بعدی: معمای ${firstUnsolved + 1})"
        } else {
            "ابتدا معمای ${firstUnsolved + 1} («${blocker.title}») را حل کن"
        }
    }
}
