package com.example.data

import kotlinx.coroutines.flow.Flow

class ChessRepository(private val dao: ChessDao) {
    val gameRecords: Flow<List<GameRecordEntity>> = dao.getAllGameRecords()
    val puzzleProgress: Flow<List<PuzzleProgressEntity>> = dao.getAllPuzzleProgress()

    suspend fun saveGameRecord(record: GameRecordEntity) {
        dao.insertGameRecord(record)
    }

    suspend fun markPuzzleSolved(
        puzzleId: String,
        withoutHint: Boolean,
        earnedPoints: Int,
        previousAttempts: Int,
        previousBest: Int
    ) {
        dao.upsertPuzzleProgress(
            PuzzleProgressEntity(
                puzzleId = puzzleId,
                solved = true,
                solvedWithoutHint = withoutHint,
                bestPoints = maxOf(previousBest, earnedPoints),
                attempts = previousAttempts + 1,
                solvedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun recordPuzzleAttempt(puzzleId: String, existing: PuzzleProgressEntity?) {
        dao.upsertPuzzleProgress(
            PuzzleProgressEntity(
                puzzleId = puzzleId,
                solved = existing?.solved ?: false,
                solvedWithoutHint = existing?.solvedWithoutHint ?: false,
                bestPoints = existing?.bestPoints ?: 0,
                attempts = (existing?.attempts ?: 0) + 1,
                solvedAt = existing?.solvedAt ?: System.currentTimeMillis()
            )
        )
    }

    suspend fun clearHistory() {
        dao.clearGameRecords()
    }
}
