package com.example

import com.example.chess.ChessBoard
import com.example.chess.ChessEngine
import com.example.chess.ChessLessonRepository
import com.example.chess.ChessPuzzleRepository
import com.example.chess.DifficultyLevel
import com.example.chess.GameStatus
import com.example.chess.PuzzleDifficulty
import com.example.chess.Square
import com.example.gamification.GamificationCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ChessLogicVerificationTest {

    @Test
    fun allPuzzlesHaveValidLegalSolutionsAndCorrectMates() {
        val puzzles = ChessPuzzleRepository.allPuzzles
        assertEquals(100, puzzles.size)
        assertEquals("Puzzle IDs must be unique", 100, puzzles.map { it.id }.toSet().size)
        assertEquals("Puzzle FENs must be unique", 100, puzzles.map { it.fen }.toSet().size)

        val easyCount = puzzles.count { it.difficulty.id == "easy" }
        val medCount = puzzles.count { it.difficulty.id == "medium" }
        val hardCount = puzzles.count { it.difficulty.id == "hard" }
        assertEquals("Expected 34 easy puzzles", 34, easyCount)
        assertEquals("Expected 36 medium puzzles", 36, medCount)
        assertEquals("Expected 30 hard puzzles", 30, hardCount)

        val errors = mutableListOf<String>()

        for (puzzle in puzzles) {
            var board = ChessBoard.fromFen(puzzle.fen)
            if (board.findKing(com.example.chess.PieceColor.WHITE) == null) {
                errors.add("${puzzle.id}: missing White king")
                continue
            }
            if (board.findKing(com.example.chess.PieceColor.BLACK) == null) {
                errors.add("${puzzle.id}: missing Black king")
                continue
            }
            if (puzzle.title.isBlank() || puzzle.hintText.isBlank() || puzzle.explanation.isBlank()) {
                errors.add("${puzzle.id}: blank Persian copy")
            }
            if (board.isInCheck(board.turn.opposite)) {
                errors.add("${puzzle.id}: opponent king starts in check on ${puzzle.fen}")
                continue
            }
            if (puzzle.solutionUci.isEmpty()) {
                errors.add("${puzzle.id}: empty solutionUci")
                continue
            }

            var aborted = false
            for ((idx, uci) in puzzle.solutionUci.withIndex()) {
                val legalMoves = board.generateLegalMoves()
                val match = legalMoves.find { it.matchesUci(uci) }
                if (match == null) {
                    errors.add("${puzzle.id}: step $idx move $uci illegal on ${board.toFen()} (legal=${legalMoves.map { it.toUci() }})")
                    aborted = true
                    break
                }
                if (idx == 1 && puzzle.solutionUci.size == 3 && legalMoves.size != 1) {
                    errors.add("${puzzle.id}: reply not forced (has ${legalMoves.size}: ${legalMoves.map { it.toUci() }}) on ${board.toFen()}")
                }
                board = board.applyMove(match)
            }

            if (!aborted && puzzle.motif.contains("مات") && board.getGameStatus() != GameStatus.CHECKMATE) {
                val replies = board.generateLegalMoves().map { it.toUci() }
                errors.add("${puzzle.id} (${puzzle.title}): expected CHECKMATE got ${board.getGameStatus()} replies=$replies")
            }
        }

        assertTrue("Puzzle validation errors:\n${errors.joinToString("\n")}", errors.isEmpty())
    }

    @Test
    fun puzzlesAreOrderedByDifficultyAndUnlockSequentially() {
        val puzzles = ChessPuzzleRepository.allPuzzles
        // Strict non-decreasing difficulty order: EASY -> MEDIUM -> HARD
        for (i in 1 until puzzles.size) {
            assertTrue(
                "Puzzle ${puzzles[i].id} (${puzzles[i].difficulty}) must not precede easier tier after ${puzzles[i - 1].id} (${puzzles[i - 1].difficulty})",
                puzzles[i].difficulty.ordinal >= puzzles[i - 1].difficulty.ordinal
            )
        }

        // With nothing solved, only #1 is unlocked and Medium/Hard tiers are locked
        val emptySolved = emptySet<String>()
        assertEquals(0, ChessPuzzleRepository.firstUnsolvedIndex(emptySolved))
        assertTrue(ChessPuzzleRepository.isPuzzleUnlocked(puzzles[0], emptySolved))
        assertNull(ChessPuzzleRepository.lockReason(puzzles[0], emptySolved))
        assertFalse(ChessPuzzleRepository.isPuzzleUnlocked(puzzles[1], emptySolved))
        assertNotNull(ChessPuzzleRepository.lockReason(puzzles[1], emptySolved))
        assertTrue(ChessPuzzleRepository.isDifficultyUnlocked(PuzzleDifficulty.EASY, emptySolved))
        assertFalse(ChessPuzzleRepository.isDifficultyUnlocked(PuzzleDifficulty.MEDIUM, emptySolved))
        assertFalse(ChessPuzzleRepository.isDifficultyUnlocked(PuzzleDifficulty.HARD, emptySolved))

        // Skipping ahead (solving #2 without #1) must NOT unlock #3
        assertFalse(ChessPuzzleRepository.isPuzzleUnlocked(puzzles[2], setOf(puzzles[1].id)))

        // Solving all 34 Easy puzzles unlocks the first Medium puzzle only
        val easySolved = puzzles.take(34).map { it.id }.toSet()
        assertEquals(34, ChessPuzzleRepository.firstUnsolvedIndex(easySolved))
        assertTrue(ChessPuzzleRepository.isDifficultyUnlocked(PuzzleDifficulty.MEDIUM, easySolved))
        assertFalse(ChessPuzzleRepository.isDifficultyUnlocked(PuzzleDifficulty.HARD, easySolved))
        assertTrue(ChessPuzzleRepository.isPuzzleUnlocked(puzzles[34], easySolved))
        assertFalse(ChessPuzzleRepository.isPuzzleUnlocked(puzzles[35], easySolved))

        // Solving all 34 Easy + 36 Medium unlocks the first Hard puzzle only
        val easyAndMediumSolved = puzzles.take(70).map { it.id }.toSet()
        assertEquals(70, ChessPuzzleRepository.firstUnsolvedIndex(easyAndMediumSolved))
        assertTrue(ChessPuzzleRepository.isDifficultyUnlocked(PuzzleDifficulty.HARD, easyAndMediumSolved))
        assertTrue(ChessPuzzleRepository.isPuzzleUnlocked(puzzles[70], easyAndMediumSolved))
        assertFalse(ChessPuzzleRepository.isPuzzleUnlocked(puzzles[71], easyAndMediumSolved))

        // Solving all 100 unlocks every puzzle
        val allSolved = puzzles.map { it.id }.toSet()
        assertEquals(100, ChessPuzzleRepository.firstUnsolvedIndex(allSolved))
        assertTrue(puzzles.all { ChessPuzzleRepository.isPuzzleUnlocked(it, allSolved) })
    }

    @Test
    fun engineChoosesLegalMoveAtAllLevels() {
        val start = ChessBoard.startPosition()
        for (level in DifficultyLevel.entries) {
            val move = ChessEngine.chooseMove(start, level)
            assertNotNull("Engine level ${level.name} returned null", move)
            val legal = start.generateLegalMoves()
            assertTrue(
                "Engine level ${level.name} returned illegal move ${move!!.toUci()}",
                legal.any { it.from == move.from && it.to == move.to }
            )
        }
    }

    @Test
    fun engineDetectsBlunderAndMissedOpportunity() {
        // White has mate-in-1 (Re8#), but plays a passive move (Kg1-h1)
        val board = ChessBoard.fromFen("6k1/5ppp/8/8/8/8/5PPP/4R1K1 w - - 0 1")
        val passive = board.generateLegalMoves().first { it.from == Square.fromAlgebraic("g1") && it.to == Square.fromAlgebraic("h1") }
        val analysis = ChessEngine.analyzePlayerMove(board, passive, depth = 2)
        assertNotNull(analysis)
        assertEquals("e1e8", analysis!!.bestMove.toUci())
        assertTrue("Missing mate-in-1 must be flagged as missed opportunity", analysis.grade.isMissedOpportunity)
        assertTrue("Missing mate-in-1 must deduct points", analysis.pointsDelta < 0)
        assertTrue("Tactical reason must be non-blank", analysis.bestReason.isNotBlank())
    }

    @Test
    fun engineRewardsBestMoveWithPositivePoints() {
        val board = ChessBoard.fromFen("6k1/5ppp/8/8/8/8/5PPP/4R1K1 w - - 0 1")
        val mateMove = board.generateLegalMoves().first { it.toUci() == "e1e8" }
        val analysis = ChessEngine.analyzePlayerMove(board, mateMove, depth = 2)
        assertNotNull(analysis)
        assertTrue("Mate-in-1 must award positive points", analysis!!.pointsDelta > 0)
    }

    @Test
    fun masterHintFindsForcedMateInTwoAndCoachAgrees() {
        // p_40: 3r2k1/5ppp/8/8/8/8/4RPPP/4R1K1 w - - 0 1 -> 1. Re8+ Rxe8 2. Rxe8#
        // Depth 2 thinks 1. Re8+ hangs a rook; MASTER hint (depth 3-4) MUST find the forced mate-in-2.
        val deflection = ChessPuzzleRepository.allPuzzles.first { it.id == "p_40" }
        val board = ChessBoard.fromFen(deflection.fen)
        val hint = ChessEngine.findHintMove(board, DifficultyLevel.MASTER)
        assertNotNull("Master hint must return a move", hint)
        assertTrue(
            "Master hint ${hint!!.first.toUci()} must find forced mate-in-2 Re8+ (e2e8)",
            hint.first.matchesUci(deflection.solutionUci[0])
        )
        assertTrue("Hint eval must detect forced mate, got ${hint.second}", hint.second >= 29_900)

        val analysis = ChessEngine.analyzePlayerMove(board, hint.first, depth = DifficultyLevel.MASTER.searchDepth)
        assertNotNull(analysis)
        assertFalse(
            "Coach analysis at MASTER depth must not flag MASTER hint as missed opportunity",
            analysis!!.grade.isMissedOpportunity
        )

        // Also test Black-to-move mirror (p_43: 1... Re1+ 2. Rxe1 Rxe1#)
        val blackDeflection = ChessPuzzleRepository.allPuzzles.first { it.id == "p_43" }
        val blackBoard = ChessBoard.fromFen(blackDeflection.fen)
        val blackHint = ChessEngine.findHintMove(blackBoard, DifficultyLevel.ADVANCED)
        assertNotNull("Advanced hint must return a move for Black", blackHint)
        assertTrue(
            "Advanced hint ${blackHint!!.first.toUci()} must find forced mate-in-2 Re1+ (e7e1)",
            blackHint.first.matchesUci(blackDeflection.solutionUci[0])
        )
    }

    @Test
    fun masterHintAvoidsWalkingIntoMateWhileInCheck() {
        // White king on g1 is in check by Rook on e1; Rxe1 captures the rook cleanly while Kh2 keeps Black up a rook.
        val inCheckBoard = ChessBoard.fromFen("6k1/5ppp/8/8/8/7P/5PP1/R3r1K1 w - - 0 1")
        val hint = ChessEngine.findHintMove(inCheckBoard, DifficultyLevel.MASTER)
        assertNotNull(hint)
        assertEquals("a1e1", hint!!.first.toUci())
    }

    @Test
    fun hintPlayerDoesNotLoseAgainstMasterAsWhiteOrBlack() {
        fun playMatch(hintPlaysWhite: Boolean): Pair<GameStatus, com.example.chess.PieceColor> {
            var board = ChessBoard.startPosition()
            val counts = HashMap<String, Int>()
            counts[board.positionKey()] = 1
            var maxPlies = 90
            while (maxPlies-- > 0) {
                val status = board.getGameStatus(counts)
                if (status != GameStatus.PLAYING && status != GameStatus.CHECK) {
                    return status to board.turn
                }
                val isHintTurn = (board.turn == com.example.chess.PieceColor.WHITE) == hintPlaysWhite
                val move = if (isHintTurn) {
                    ChessEngine.findHintMove(board, DifficultyLevel.MASTER, counts)?.first
                } else {
                    ChessEngine.chooseMove(board, DifficultyLevel.MASTER, counts)
                }
                assertNotNull("Move must be non-null", move)
                board = board.applyMove(move!!)
                val key = board.positionKey()
                counts[key] = (counts[key] ?: 0) + 1
            }
            return board.getGameStatus(counts) to board.turn
        }

        val (statusAsWhite, turnAsWhite) = playMatch(hintPlaysWhite = true)
        val lostAsWhite = statusAsWhite == GameStatus.CHECKMATE && turnAsWhite == com.example.chess.PieceColor.WHITE
        assertFalse("Following MASTER hints as White must not lose to MASTER (status=$statusAsWhite)", lostAsWhite)

        val (statusAsBlack, turnAsBlack) = playMatch(hintPlaysWhite = false)
        val lostAsBlack = statusAsBlack == GameStatus.CHECKMATE && turnAsBlack == com.example.chess.PieceColor.BLACK
        assertFalse("Following MASTER hints as Black must not lose to MASTER (status=$statusAsBlack)", lostAsBlack)
    }

    @Test
    fun allLessonsHaveValidLegalMovesAndNotes() {
        val lessons = ChessLessonRepository.allLessons
        assertTrue("Must have lessons", lessons.isNotEmpty())
        for (lesson in lessons) {
            assertEquals(
                "Lesson ${lesson.id} stepNotes size must match lineUci size",
                lesson.lineUci.size,
                lesson.stepNotes.size
            )
            var board = ChessBoard.fromFen(lesson.fen)
            for ((idx, uci) in lesson.lineUci.withIndex()) {
                val legal = board.generateLegalMoves()
                val match = legal.find { it.matchesUci(uci) }
                assertNotNull(
                    "Lesson ${lesson.id} step $idx move $uci must be legal on ${board.toFen()}",
                    match
                )
                board = board.applyMove(match!!)
            }
        }
    }

    @Test
    fun gamificationCatalogRanksMissionsAndBadgesAreValid() {
        val ranks = GamificationCatalog.ranks
        assertTrue(ranks.size >= 5)
        for (i in 1 until ranks.size) {
            assertTrue("Rank minXp must strictly increase", ranks[i].minXp > ranks[i - 1].minXp)
        }
        assertEquals("نوآموز", GamificationCatalog.rankForXp(0).title)
        assertEquals("شوالیه", GamificationCatalog.rankForXp(350).title)
        assertEquals("استاد بزرگ", GamificationCatalog.rankForXp(5000).title)

        val missionIds = GamificationCatalog.allMissions.map { it.id }
        assertEquals("Mission IDs must be unique", missionIds.size, missionIds.toSet().size)
        GamificationCatalog.allMissions.forEach {
            assertTrue("Mission target > 0", it.target > 0)
            assertTrue("Mission xpReward > 0", it.xpReward > 0)
            assertTrue("Mission title non-blank", it.title.isNotBlank())
        }

        val badgeIds = GamificationCatalog.badges.map { it.id }
        assertEquals("Badge IDs must be unique", badgeIds.size, badgeIds.toSet().size)
        GamificationCatalog.badges.forEach {
            assertTrue("Badge xpReward > 0", it.xpReward > 0)
            assertTrue("Badge title non-blank", it.title.isNotBlank())
        }
    }

    @Test
    fun allPieceGuidesHaveValidDemoAndChallengeMoves() {
        val guides = com.example.chess.ChessPieceGuideRepository.allPieces
        assertEquals(6, guides.size)
        assertEquals(
            "Every PieceType must have a guide",
            com.example.chess.PieceType.entries.toSet(),
            guides.map { it.pieceType }.toSet()
        )
        for (guide in guides) {
            val demoBoard = ChessBoard.fromFen(guide.demoFen)
            val demoPiece = demoBoard.pieceAt(guide.demoFocusSquare)
            assertNotNull("${guide.pieceType}: missing demo focus piece", demoPiece)
            assertEquals(guide.pieceType, demoPiece!!.type)
            val demoMoves = demoBoard.legalMovesFrom(guide.demoFocusSquare)
            assertTrue("${guide.pieceType}: demo must have legal moves", demoMoves.isNotEmpty())

            val challengeBoard = ChessBoard.fromFen(guide.challengeFen)
            val challengePiece = challengeBoard.pieceAt(guide.challengeStartSquare)
            assertNotNull("${guide.pieceType}: missing challenge start piece", challengePiece)
            assertEquals(guide.pieceType, challengePiece!!.type)
            val challengeMoves = challengeBoard.legalMovesFrom(guide.challengeStartSquare)
            assertTrue(
                "${guide.pieceType}: challenge target ${guide.challengeTargetSquare.toAlgebraic()} must be legally reachable from ${guide.challengeStartSquare.toAlgebraic()}",
                challengeMoves.any { it.to == guide.challengeTargetSquare }
            )
            assertTrue(guide.keyRules.size == 3)
            assertTrue(guide.simpleSummary.isNotBlank() && guide.superPowerText.isNotBlank())
            assertTrue(guide.wrongMoveTip.isNotBlank() && guide.challengeHintText.isNotBlank())

            // Verify every animated demo tour move is legally playable in sequence (keeping white to move)
            var tourBoard = demoBoard
            var tourSq = guide.demoFocusSquare
            assertTrue("${guide.pieceType}: demo tour must have steps", guide.demoTourSquares.isNotEmpty())
            for (target in guide.demoTourSquares) {
                val mv = tourBoard.legalMovesFrom(tourSq).firstOrNull { it.to == target }
                assertNotNull(
                    "${guide.pieceType}: demo tour step ${tourSq.toAlgebraic()}->${target.toAlgebraic()} must be legal",
                    mv
                )
                val parts = tourBoard.applyMove(mv!!).toFen().split(" ").toMutableList()
                parts[1] = "w"
                if (parts.size >= 4) parts[3] = "-"
                tourBoard = ChessBoard.fromFen(parts.joinToString(" "))
                tourSq = target
            }
        }

        val quizzes = com.example.chess.ChessPieceGuideRepository.quizQuestions
        assertEquals(14, quizzes.size)
        assertEquals(
            "Quiz IDs must be unique",
            quizzes.size,
            quizzes.map { it.id }.toSet().size
        )
        for (q in quizzes) {
            assertTrue("Category label must be non-blank for ${q.id}", q.categoryLabel.isNotBlank())
            assertTrue("Prompt and explanation must be non-blank for ${q.id}", q.prompt.isNotBlank() && q.explanation.isNotBlank())
            if (q.boardFen != null) {
                val quizBoard = ChessBoard.fromFen(q.boardFen!!)
                if (q.focusSquare != null) {
                    assertNotNull("Focus square piece must exist on boardFen for ${q.id}", quizBoard.pieceAt(q.focusSquare!!))
                }
            }
            val isPieceMode = q.options.isNotEmpty()
            val isTextMode = q.textOptions.isNotEmpty()
            assertTrue("Question ${q.id} must define either piece options or text options (not both)", isPieceMode xor isTextMode)
            if (isPieceMode) {
                assertEquals("Piece options size for ${q.id}", 4, q.options.size)
                assertEquals("Piece options must be distinct for ${q.id}", 4, q.options.toSet().size)
                assertNotNull("correctType must be set for ${q.id}", q.correctType)
                assertTrue("Correct answer must be in options for ${q.id}", q.correctType in q.options)
            } else {
                assertEquals("Text options size for ${q.id}", 4, q.textOptions.size)
                assertEquals("Text options must be distinct for ${q.id}", 4, q.textOptions.toSet().size)
                assertNotNull("correctTextIndex must be set for ${q.id}", q.correctTextIndex)
                assertTrue("correctTextIndex must be 0..3 for ${q.id}", q.correctTextIndex!! in 0..3)
            }
        }
    }

    @Test
    fun allSpecialConceptsHaveValidDemosAndChallenges() {
        val concepts = com.example.chess.ChessSpecialConceptsRepository.allConcepts
        assertEquals(5, concepts.size)
        assertEquals(
            com.example.chess.SpecialConceptKind.entries.toSet(),
            concepts.map { it.kind }.toSet()
        )
        for (c in concepts) {
            assertEquals(3, c.keyRules.size)
            assertEquals(c.demoSteps.size, c.demoStepNotes.size)
            var demoBoard = ChessBoard.fromFen(c.demoFen)
            for ((from, to) in c.demoSteps) {
                val mv = demoBoard.generateLegalMoves().firstOrNull {
                    it.from == from && it.to == to && (it.promotion == null || it.promotion == com.example.chess.PieceType.QUEEN)
                }
                assertNotNull("${c.kind}: demo move ${from.toAlgebraic()}->${to.toAlgebraic()} must be legal", mv)
                demoBoard = demoBoard.applyMove(mv!!)
            }
            if (c.kind == com.example.chess.SpecialConceptKind.CHECKMATE) {
                assertTrue("Checkmate demo must end in checkmate", demoBoard.isInCheck(demoBoard.turn) && demoBoard.generateLegalMoves().isEmpty())
            }
            if (c.kind == com.example.chess.SpecialConceptKind.STALEMATE) {
                assertTrue("Stalemate demo must end in stalemate", !demoBoard.isInCheck(demoBoard.turn) && demoBoard.generateLegalMoves().isEmpty())
            }

            val challengeBoard = ChessBoard.fromFen(c.challengeFen)
            val hintMv = challengeBoard.generateLegalMoves().firstOrNull {
                it.from == c.challengeHintMove.first && it.to == c.challengeHintMove.second &&
                    (it.promotion == null || it.promotion == com.example.chess.PieceType.QUEEN)
            }
            assertNotNull("${c.kind}: challenge hint move must be legal", hintMv)
            val solvedBoard = challengeBoard.applyMove(hintMv!!)
            when (c.kind) {
                com.example.chess.SpecialConceptKind.CHECK -> assertFalse(solvedBoard.isInCheck(challengeBoard.turn))
                com.example.chess.SpecialConceptKind.CHECKMATE -> assertTrue(solvedBoard.isInCheck(solvedBoard.turn) && solvedBoard.generateLegalMoves().isEmpty())
                com.example.chess.SpecialConceptKind.CASTLING -> assertTrue(hintMv.isCastleKingside || hintMv.isCastleQueenside)
                com.example.chess.SpecialConceptKind.STALEMATE -> assertTrue(solvedBoard.isInCheck(solvedBoard.turn) && solvedBoard.generateLegalMoves().isEmpty())
                com.example.chess.SpecialConceptKind.PROMOTION -> assertEquals(com.example.chess.PieceType.QUEEN, hintMv.promotion)
            }
        }
    }

    @Test
    fun allStrategyLessonsHaveValidDemosAndChallenges() {
        val lessons = com.example.chess.ChessStrategyRepository.allLessons
        assertEquals(30, lessons.size)
        assertEquals("Strategy lesson IDs must be unique", 30, lessons.map { it.id }.toSet().size)
        assertEquals("Beginner tier count", 8, com.example.chess.ChessStrategyRepository.lessonsFor(com.example.chess.StrategyTier.BEGINNER).size)
        assertEquals("Intermediate tier count", 11, com.example.chess.ChessStrategyRepository.lessonsFor(com.example.chess.StrategyTier.INTERMEDIATE).size)
        assertEquals("Advanced tier count", 11, com.example.chess.ChessStrategyRepository.lessonsFor(com.example.chess.StrategyTier.ADVANCED).size)
        for (l in lessons) {
            assertEquals("${l.id}: principles size", 3, l.principles.size)
            assertEquals("${l.id}: demo moves/notes mismatch", l.demoMoves.size, l.demoNotes.size)
            var demoBoard = ChessBoard.fromFen(l.demoFen)
            assertFalse("${l.id}: opponent king starts in check on demoFen", demoBoard.isInCheck(demoBoard.turn.opposite))
            for ((from, to) in l.demoMoves) {
                val mv = demoBoard.generateLegalMoves().firstOrNull {
                    it.from == from && it.to == to && (it.promotion == null || it.promotion == com.example.chess.PieceType.QUEEN)
                }
                assertNotNull("${l.id}: demo move ${from.toAlgebraic()}->${to.toAlgebraic()} must be legal on ${demoBoard.toFen()}", mv)
                demoBoard = demoBoard.applyMove(mv!!)
            }

            if (l.id in setOf("str_back_rank_mate", "str_deflection", "str_interference", "str_xray_attack", "str_smothered_mate", "str_quiet_move")) {
                assertEquals("${l.id}: demo must end in CHECKMATE", GameStatus.CHECKMATE, demoBoard.getGameStatus())
            }

            val challengeBoard = ChessBoard.fromFen(l.challengeFen)
            assertFalse("${l.id}: opponent king starts in check on challengeFen", challengeBoard.isInCheck(challengeBoard.turn.opposite))
            val sol = challengeBoard.generateLegalMoves().firstOrNull {
                it.from == l.challengeSolution.first && it.to == l.challengeSolution.second &&
                    (it.promotion == null || it.promotion == com.example.chess.PieceType.QUEEN)
            }
            assertNotNull("${l.id}: challenge move ${l.challengeSolution.first.toAlgebraic()}->${l.challengeSolution.second.toAlgebraic()} must be legal", sol)
            val afterChallenge = challengeBoard.applyMove(sol!!)
            if (l.id == "str_back_rank_mate") {
                assertEquals("str_back_rank_mate challenge must be CHECKMATE", GameStatus.CHECKMATE, afterChallenge.getGameStatus())
            }
            if (l.id == "str_double_check") {
                assertTrue("str_double_check challenge must give check", afterChallenge.isInCheck(afterChallenge.turn))
            }
            if (l.id == "str_quiet_move") {
                assertFalse("str_quiet_move challenge must not give check", afterChallenge.isInCheck(afterChallenge.turn))
                assertNull("str_quiet_move challenge must not capture a piece", challengeBoard.pieceAt(l.challengeSolution.second))
            }
            assertTrue(l.summary.isNotBlank() && l.proTip.isNotBlank() && l.commonMistake.isNotBlank())
        }
    }
}
