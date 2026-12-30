package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.ChessSoundPlayer
import com.example.chess.CapturedInfo
import com.example.chess.ChessBoard
import com.example.chess.ChessEngine
import com.example.chess.ChessLesson
import com.example.chess.ChessPuzzle
import com.example.chess.ChessPuzzleRepository
import com.example.chess.DifficultyLevel
import com.example.chess.GameResultType
import com.example.chess.GameStatus
import com.example.chess.MissedOpportunity
import com.example.chess.Move
import com.example.chess.MoveAnalysis
import com.example.chess.MoveGrade
import com.example.chess.MoveRecord
import com.example.chess.PieceColor
import com.example.chess.PieceType
import com.example.chess.PuzzleDifficulty
import com.example.chess.Square
import com.example.data.AppColorTheme
import com.example.data.AppThemeMode
import com.example.data.BoardTheme
import com.example.data.ChessDatabase
import com.example.data.ChessRepository
import com.example.data.GamePreferences
import com.example.data.GameRecordEntity
import com.example.data.PuzzleProgressEntity
import com.example.data.SavedActiveGame
import com.example.gamification.GamificationStore
import com.example.gamification.GamificationUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class AppTab(val route: String) {
    HOME("home"),
    PLAY("play"),
    PUZZLES("puzzles"),
    STATS("stats"),
    SETTINGS("settings")
}

enum class PuzzleFilter(val persianLabel: String) {
    ALL("همه"),
    EASY("آسان"),
    MEDIUM("متوسط"),
    HARD("سخت"),
    UNSOLVED("حل‌نشده"),
    MATE("مات"),
    FORK("چنگال"),
    SKEWER("سیخ")
}

data class BoardArrow(
    val from: Square,
    val to: Square,
    val isMissedHighlight: Boolean = false
)

data class PendingPromotion(
    val from: Square,
    val to: Square,
    val color: PieceColor
)

data class ScoreToastEvent(
    val id: Long,
    val grade: MoveGrade,
    val pointsDelta: Int,
    val san: String
)

data class GameSummary(
    val result: GameResultType,
    val endReason: String,
    val finalScore: Int,
    val accuracyPercent: Int,
    val bestMoves: Int,
    val goodMoves: Int,
    val okayMoves: Int,
    val inaccuracyMoves: Int,
    val mistakeMoves: Int,
    val blunderMoves: Int,
    val missedCount: Int
)

data class GameUiState(
    val boardTheme: BoardTheme = BoardTheme.WALNUT,
    val appColorTheme: AppColorTheme = AppColorTheme.EMERALD,
    val appThemeMode: AppThemeMode = AppThemeMode.LIGHT,
    val soundEnabled: Boolean = true,
    val difficulty: DifficultyLevel = DifficultyLevel.CLUB,
    val playerColor: PieceColor = PieceColor.WHITE,
    val scoringModeEnabled: Boolean = true,
    val missedMoveAlertsEnabled: Boolean = true,
    val hasActiveGame: Boolean = false,
    val board: ChessBoard = ChessBoard.startPosition(),
    val boardHistory: List<ChessBoard> = listOf(ChessBoard.startPosition()),
    val moveHistory: List<MoveRecord> = emptyList(),
    val selectedSquare: Square? = null,
    val legalMovesForSelection: List<Move> = emptyList(),
    val lastMove: Move? = null,
    val isFlipped: Boolean = false,
    val isEngineThinking: Boolean = false,
    val status: GameStatus = GameStatus.PLAYING,
    val evalWhiteCp: Int = 0,
    val capturedInfo: CapturedInfo = ChessBoard.startPosition().calculateCaptured(),
    val gameScore: Int = 0,
    val moveAnalyses: List<MoveAnalysis> = emptyList(),
    val moveAnalysisByPly: Map<Int, MoveAnalysis> = emptyMap(),
    val missedOpportunities: List<MissedOpportunity> = emptyList(),
    val activeMissedNotification: MissedOpportunity? = null,
    val previewingMissed: MissedOpportunity? = null,
    val hintArrow: BoardArrow? = null,
    val isHintLoading: Boolean = false,
    val scoreToast: ScoreToastEvent? = null,
    val pendingPromotion: PendingPromotion? = null,
    val showGameOverDialog: Boolean = false,
    val gameSummary: GameSummary? = null,
    val gameSaved: Boolean = false,
    val isReviewMode: Boolean = false,
    val reviewIndex: Int = 0
)

enum class PuzzleStatus {
    PLAYING, WRONG_MOVE, SOLVED
}

data class PuzzleUiState(
    val filter: PuzzleFilter = PuzzleFilter.ALL,
    val activePuzzle: ChessPuzzle? = null,
    val board: ChessBoard = ChessBoard.startPosition(),
    val stepIndex: Int = 0,
    val selectedSquare: Square? = null,
    val legalMovesForSelection: List<Move> = emptyList(),
    val lastMove: Move? = null,
    val status: PuzzleStatus = PuzzleStatus.PLAYING,
    val usedHint: Boolean = false,
    val hintSquare: Square? = null,
    val hintArrow: BoardArrow? = null,
    val earnedPoints: Int = 0,
    val streak: Int = 0,
    val isFlipped: Boolean = false,
    val activeLesson: ChessLesson? = null,
    val lessonStepIndex: Int = 0,
    val lessonBoards: List<ChessBoard> = emptyList(),
    val lessonMoves: List<Move> = emptyList(),
    val lessonSans: List<String> = emptyList(),
    val sessionSolvedIds: Set<String> = emptySet(),
    val pendingPromotion: PendingPromotion? = null,
    val isPieceGuideOpen: Boolean = false,
    val completedPieceGuides: Set<PieceType> = emptySet(),
    val isStrategyGuideOpen: Boolean = false,
    val completedStrategyGuides: Set<String> = emptySet()
)

class ChessViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = GamePreferences(application)
    private val gamificationStore = GamificationStore(application)
    private val repository: ChessRepository = ChessRepository(
        ChessDatabase.getInstance(application).chessDao()
    )

    val gameRecords: StateFlow<List<GameRecordEntity>> = repository.gameRecords
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val puzzleProgress: StateFlow<List<PuzzleProgressEntity>> = repository.puzzleProgress
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _currentTab = MutableStateFlow(AppTab.HOME)
    val currentTab: StateFlow<AppTab> = _currentTab.asStateFlow()

    private val _gameState = MutableStateFlow(
        GameUiState(
            boardTheme = prefs.getBoardTheme(),
            appColorTheme = prefs.getAppColorTheme(),
            appThemeMode = prefs.getThemeMode(),
            soundEnabled = prefs.isSoundEnabled(),
            scoringModeEnabled = prefs.isScoringEnabled(),
            missedMoveAlertsEnabled = prefs.isMissedAlertsEnabled()
        )
    )
    val gameState: StateFlow<GameUiState> = _gameState.asStateFlow()

    private val _puzzleState = MutableStateFlow(
        PuzzleUiState(
            completedPieceGuides = prefs.getCompletedPieceGuides()
                .mapNotNull { name -> PieceType.entries.find { it.name == name } }
                .toSet(),
            completedStrategyGuides = prefs.getCompletedStrategyGuides()
        )
    )
    val puzzleState: StateFlow<PuzzleUiState> = _puzzleState.asStateFlow()

    private val _gamificationState = MutableStateFlow(
        gamificationStore.buildUiState(emptyList(), emptyList())
    )
    val gamificationState: StateFlow<GamificationUiState> = _gamificationState.asStateFlow()

    private var engineJob: Job? = null
    private var analysisJob: Job? = null
    private var hintJob: Job? = null
    private var toastClearJob: Job? = null
    private var rewardBannerClearJob: Job? = null
    private var nextMissedId = 1
    private var toastCounter = 1L
    private val positionKeyCounts = HashMap<String, Int>(64)

    init {
        ChessSoundPlayer.prewarm(_gameState.value.soundEnabled)
        restoreSavedActiveGame()
        viewModelScope.launch {
            combine(gameRecords, puzzleProgress) { games, puzzles -> games to puzzles }
                .collect { (games, puzzles) ->
                    _gamificationState.update { current ->
                        gamificationStore.buildUiState(
                            gameRecords = games,
                            puzzleProgress = puzzles,
                            recentMessage = current.recentRewardMessage
                        )
                    }
                }
        }
    }

    private fun rebuildPositionCounts(boards: List<ChessBoard>) {
        positionKeyCounts.clear()
        for (b in boards) {
            val key = b.positionKey()
            positionKeyCounts[key] = (positionKeyCounts[key] ?: 0) + 1
        }
    }

    private fun refreshGamification(message: String? = null) {
        _gamificationState.value = gamificationStore.buildUiState(
            gameRecords = gameRecords.value,
            puzzleProgress = puzzleProgress.value,
            recentMessage = message ?: _gamificationState.value.recentRewardMessage
        )
        if (message != null) {
            rewardBannerClearJob?.cancel()
            rewardBannerClearJob = viewModelScope.launch {
                delay(4200)
                _gamificationState.update { it.copy(recentRewardMessage = null) }
            }
        }
    }

    fun claimMission(missionId: String) {
        val outcome = gamificationStore.claimMission(
            missionId = missionId,
            gameRecords = gameRecords.value,
            puzzleProgress = puzzleProgress.value
        ) ?: return

        ChessSoundPlayer.playWin(_gameState.value.soundEnabled)
        val msg = buildString {
            append("آفرین! +${outcome.xpGained} XP از «${outcome.missionTitle}» گرفتی")
            if (outcome.newRankTitle != null) {
                append(" • ارتقا به لقب ${outcome.newRankTitle}!")
            }
            if (outcome.newlyUnlockedBadges.isNotEmpty()) {
                append(" • نشان جدید: ${outcome.newlyUnlockedBadges.joinToString("، ")}")
            }
        }
        refreshGamification(message = msg.toPersianDigits())
    }

    fun dismissRewardBanner() {
        rewardBannerClearJob?.cancel()
        _gamificationState.update { it.copy(recentRewardMessage = null) }
    }

    private fun restoreSavedActiveGame() {
        val saved = prefs.loadActiveGame() ?: return
        val level = DifficultyLevel.fromId(saved.difficultyId)
        val playerColor = if (saved.playerIsWhite) PieceColor.WHITE else PieceColor.BLACK

        var currentBoard = ChessBoard.startPosition()
        val boards = mutableListOf(currentBoard)
        val moves = mutableListOf<MoveRecord>()

        for (uci in saved.moveUcis) {
            val legal = currentBoard.generateLegalMoves().find { it.matchesUci(uci) } ?: return
            val san = currentBoard.toSan(legal)
            val turnColor = currentBoard.turn
            val moveNum = currentBoard.fullMoveNumber
            currentBoard = currentBoard.applyMove(legal)
            boards.add(currentBoard)
            moves.add(MoveRecord(moveNumber = moveNum, color = turnColor, move = legal, san = san))
        }

        rebuildPositionCounts(boards)
        val status = currentBoard.getGameStatus(positionKeyCounts)
        if (isTerminal(status)) {
            prefs.clearActiveGame()
            return
        }

        _gameState.update {
            it.copy(
                difficulty = level,
                playerColor = playerColor,
                scoringModeEnabled = saved.scoringModeEnabled,
                missedMoveAlertsEnabled = saved.missedAlertsEnabled,
                hasActiveGame = true,
                board = currentBoard,
                boardHistory = boards,
                moveHistory = moves,
                lastMove = moves.lastOrNull()?.move,
                isFlipped = playerColor == PieceColor.BLACK,
                status = status,
                capturedInfo = currentBoard.calculateCaptured(),
                evalWhiteCp = ChessEngine.evaluateWhite(currentBoard),
                gameScore = saved.gameScore
            )
        }

        if (currentBoard.turn != playerColor) {
            triggerEngineMove()
        }
    }

    private fun persistActiveGame(state: GameUiState) {
        if (!state.hasActiveGame || isTerminal(state.status) || state.moveHistory.isEmpty()) {
            viewModelScope.launch(Dispatchers.IO) { prefs.clearActiveGame() }
            return
        }
        val snapshot = SavedActiveGame(
            difficultyId = state.difficulty.id,
            playerIsWhite = state.playerColor == PieceColor.WHITE,
            scoringModeEnabled = state.scoringModeEnabled,
            missedAlertsEnabled = state.missedMoveAlertsEnabled,
            gameScore = state.gameScore,
            moveUcis = state.moveHistory.map { it.move.toUci() }
        )
        viewModelScope.launch(Dispatchers.IO) {
            prefs.saveActiveGame(snapshot)
        }
    }

    fun selectTab(tab: AppTab) {
        _puzzleState.update { it.copy(isPieceGuideOpen = false, isStrategyGuideOpen = false) }
        _currentTab.value = tab
    }

    fun openPieceGuide() {
        _puzzleState.update { it.copy(isPieceGuideOpen = true, isStrategyGuideOpen = false) }
    }

    fun closePieceGuide() {
        _puzzleState.update { it.copy(isPieceGuideOpen = false) }
    }

    fun completePieceGuide(type: PieceType) {
        val updated = _puzzleState.value.completedPieceGuides + type
        prefs.setCompletedPieceGuides(updated.map { it.name }.toSet())
        _puzzleState.update { it.copy(completedPieceGuides = updated) }
    }

    fun openStrategyGuide() {
        _puzzleState.update { it.copy(isStrategyGuideOpen = true, isPieceGuideOpen = false) }
    }

    fun closeStrategyGuide() {
        _puzzleState.update { it.copy(isStrategyGuideOpen = false) }
    }

    fun completeStrategyGuide(lessonId: String) {
        val updated = _puzzleState.value.completedStrategyGuides + lessonId
        prefs.setCompletedStrategyGuides(updated)
        _puzzleState.update { it.copy(completedStrategyGuides = updated) }
    }

    fun setBoardTheme(theme: BoardTheme) {
        prefs.setBoardTheme(theme)
        _gameState.update { it.copy(boardTheme = theme) }
    }

    fun setAppColorTheme(theme: AppColorTheme) {
        prefs.setAppColorTheme(theme)
        _gameState.update { it.copy(appColorTheme = theme) }
    }

    fun setAppThemeMode(mode: AppThemeMode) {
        prefs.setThemeMode(mode)
        _gameState.update { it.copy(appThemeMode = mode) }
    }

    fun toggleSound(enabled: Boolean) {
        prefs.setSoundEnabled(enabled)
        _gameState.update { it.copy(soundEnabled = enabled) }
        if (enabled) ChessSoundPlayer.playSelect(true)
    }

    fun resetAppearanceSettings() {
        prefs.setThemeMode(AppThemeMode.LIGHT)
        prefs.setAppColorTheme(AppColorTheme.EMERALD)
        prefs.setBoardTheme(BoardTheme.WALNUT)
        prefs.setSoundEnabled(true)
        _gameState.update {
            it.copy(
                appThemeMode = AppThemeMode.LIGHT,
                appColorTheme = AppColorTheme.EMERALD,
                boardTheme = BoardTheme.WALNUT,
                soundEnabled = true
            )
        }
    }

    fun setDifficulty(level: DifficultyLevel) {
        _gameState.update { it.copy(difficulty = level) }
    }

    fun setPlayerColor(color: PieceColor) {
        _gameState.update { it.copy(playerColor = color) }
    }

    fun toggleScoringMode(enabled: Boolean) {
        prefs.setScoringEnabled(enabled)
        _gameState.update { it.copy(scoringModeEnabled = enabled) }
    }

    fun toggleMissedAlerts(enabled: Boolean) {
        prefs.setMissedAlertsEnabled(enabled)
        _gameState.update {
            it.copy(
                missedMoveAlertsEnabled = enabled,
                activeMissedNotification = if (!enabled) null else it.activeMissedNotification
            )
        }
    }

    fun startNewGame(
        difficulty: DifficultyLevel = _gameState.value.difficulty,
        playerColor: PieceColor = _gameState.value.playerColor,
        navigateToPlay: Boolean = true
    ) {
        engineJob?.cancel()
        analysisJob?.cancel()
        hintJob?.cancel()
        toastClearJob?.cancel()
        prefs.clearActiveGame()

        val initial = ChessBoard.startPosition()
        rebuildPositionCounts(listOf(initial))
        val prev = _gameState.value
        _gameState.value = GameUiState(
            boardTheme = prev.boardTheme,
            appColorTheme = prev.appColorTheme,
            appThemeMode = prev.appThemeMode,
            soundEnabled = prev.soundEnabled,
            difficulty = difficulty,
            playerColor = playerColor,
            scoringModeEnabled = prev.scoringModeEnabled,
            missedMoveAlertsEnabled = prev.missedMoveAlertsEnabled,
            hasActiveGame = true,
            board = initial,
            boardHistory = listOf(initial),
            isFlipped = playerColor == PieceColor.BLACK,
            capturedInfo = initial.calculateCaptured()
        )
        if (navigateToPlay) {
            _currentTab.value = AppTab.PLAY
        }
        if (playerColor == PieceColor.BLACK) {
            triggerEngineMove()
        }
    }

    fun continueOrStartGame() {
        if (!_gameState.value.hasActiveGame) {
            startNewGame(navigateToPlay = true)
        } else {
            _currentTab.value = AppTab.PLAY
        }
    }

    fun flipBoard() {
        _gameState.update { it.copy(isFlipped = !it.isFlipped) }
    }

    fun dismissGameOverDialog() {
        _gameState.update { it.copy(showGameOverDialog = false) }
    }

    fun enterReviewMode() {
        val state = _gameState.value
        if (state.boardHistory.size <= 1) return
        _gameState.update {
            it.copy(
                showGameOverDialog = false,
                isReviewMode = true,
                reviewIndex = it.boardHistory.lastIndex,
                previewingMissed = null,
                activeMissedNotification = null,
                selectedSquare = null,
                legalMovesForSelection = emptyList(),
                hintArrow = null,
                isHintLoading = false
            )
        }
    }

    fun exitReviewMode() {
        _gameState.update { it.copy(isReviewMode = false, hintArrow = null, isHintLoading = false) }
    }

    fun stepReviewFirst() {
        _gameState.update { it.copy(reviewIndex = 0) }
    }

    fun stepReviewLast() {
        _gameState.update { it.copy(reviewIndex = it.boardHistory.lastIndex) }
    }

    fun stepReviewPrev() {
        _gameState.update { it.copy(reviewIndex = (it.reviewIndex - 1).coerceAtLeast(0)) }
    }

    fun stepReviewNext() {
        _gameState.update { it.copy(reviewIndex = (it.reviewIndex + 1).coerceAtMost(it.boardHistory.lastIndex)) }
    }

    fun dismissMissedNotification() {
        _gameState.update { it.copy(activeMissedNotification = null) }
    }

    fun previewMissedOpportunity(missed: MissedOpportunity) {
        _gameState.update {
            it.copy(
                previewingMissed = missed,
                activeMissedNotification = null,
                selectedSquare = null,
                legalMovesForSelection = emptyList(),
                hintArrow = BoardArrow(missed.bestMove.from, missed.bestMove.to, isMissedHighlight = true)
            )
        }
    }

    fun exitMissedPreview() {
        _gameState.update {
            it.copy(
                previewingMissed = null,
                hintArrow = null
            )
        }
    }

    fun rewindToMissedAndTryAgain(missed: MissedOpportunity) {
        engineJob?.cancel()
        analysisJob?.cancel()
        hintJob?.cancel()
        val state = _gameState.value
        val idx = missed.historyIndexBefore.coerceIn(0, state.boardHistory.lastIndex)
        val restoredBoard = state.boardHistory[idx]
        val restoredBoardHist = state.boardHistory.take(idx + 1)
        val restoredMoves = state.moveHistory.take(idx)
        val prevLast = restoredMoves.lastOrNull()?.move
        rebuildPositionCounts(restoredBoardHist)

        _gameState.update {
            it.copy(
                board = restoredBoard,
                boardHistory = restoredBoardHist,
                moveHistory = restoredMoves,
                lastMove = prevLast,
                selectedSquare = null,
                legalMovesForSelection = emptyList(),
                isEngineThinking = false,
                status = restoredBoard.getGameStatus(),
                capturedInfo = restoredBoard.calculateCaptured(),
                evalWhiteCp = ChessEngine.evaluateWhite(restoredBoard),
                previewingMissed = null,
                activeMissedNotification = null,
                hintArrow = BoardArrow(missed.bestMove.from, missed.bestMove.to, isMissedHighlight = true),
                pendingPromotion = null,
                showGameOverDialog = false,
                isReviewMode = false,
                moveAnalysisByPly = it.moveAnalysisByPly.filterKeys { k -> k < idx },
                moveAnalyses = it.moveAnalyses.take(restoredMoves.count { m -> m.color == it.playerColor })
            )
        }
        persistActiveGame(_gameState.value)
    }

    fun onSquareTapped(square: Square) {
        val state = _gameState.value
        if (state.isReviewMode) return
        if (state.previewingMissed != null) {
            // Leave preview cleanly when interacting
            exitMissedPreview()
            return
        }
        if (state.isEngineThinking || isTerminal(state.status) || state.pendingPromotion != null) return
        if (state.board.turn != state.playerColor) return

        val tappedPiece = state.board.pieceAt(square)
        val currentSelected = state.selectedSquare

        // If user tapped a destination square of currently selected piece
        if (currentSelected != null) {
            val matching = state.legalMovesForSelection.filter { it.to == square }
            if (matching.isNotEmpty()) {
                if (matching.any { it.promotion != null }) {
                    _gameState.update {
                        it.copy(
                            pendingPromotion = PendingPromotion(currentSelected, square, state.playerColor)
                        )
                    }
                    return
                }
                executePlayerMove(matching.first())
                return
            }
        }

        // Select own piece
        if (tappedPiece != null && tappedPiece.color == state.playerColor) {
            val moves = state.board.legalMovesFrom(square)
            ChessSoundPlayer.playSelect(state.soundEnabled)
            _gameState.update {
                it.copy(
                    selectedSquare = square,
                    legalMovesForSelection = moves
                )
            }
        } else {
            _gameState.update {
                it.copy(selectedSquare = null, legalMovesForSelection = emptyList())
            }
        }
    }

    fun onDragMove(from: Square, to: Square) {
        val state = _gameState.value
        if (state.isReviewMode) return
        if (state.previewingMissed != null) {
            exitMissedPreview()
            return
        }
        if (state.isEngineThinking || isTerminal(state.status) || state.pendingPromotion != null) return
        if (state.board.turn != state.playerColor) return

        val matching = state.board.legalMovesFrom(from).filter { it.to == to }
        if (matching.isEmpty()) return

        if (matching.any { it.promotion != null }) {
            _gameState.update {
                it.copy(
                    selectedSquare = null,
                    legalMovesForSelection = emptyList(),
                    pendingPromotion = PendingPromotion(from, to, state.playerColor)
                )
            }
            return
        }
        executePlayerMove(matching.first())
    }

    fun confirmPromotion(pieceType: PieceType) {
        val state = _gameState.value
        val promo = state.pendingPromotion ?: return
        val move = state.board.legalMovesFrom(promo.from)
            .find { it.to == promo.to && it.promotion == pieceType }
        _gameState.update { it.copy(pendingPromotion = null) }
        if (move != null) {
            executePlayerMove(move)
        }
    }

    fun cancelPromotion() {
        _gameState.update { it.copy(pendingPromotion = null) }
    }

    private fun executePlayerMove(move: Move) {
        hintJob?.cancel()
        val stateBefore = _gameState.value
        val boardBefore = stateBefore.board
        val historyIndexBefore = stateBefore.boardHistory.lastIndex
        val isCapture = boardBefore.pieceAt(move.to) != null || move.isEnPassant
        val moveNumber = boardBefore.fullMoveNumber
        val san = boardBefore.toSan(move)
        val nextBoard = boardBefore.applyMove(move)
        val newBoardHistory = stateBefore.boardHistory + nextBoard
        val posKey = nextBoard.positionKey()
        positionKeyCounts[posKey] = (positionKeyCounts[posKey] ?: 0) + 1
        val newStatus = nextBoard.getGameStatus(positionKeyCounts)
        val newRecord = MoveRecord(
            moveNumber = moveNumber,
            color = stateBefore.playerColor,
            move = move,
            san = san
        )
        val newMoveHistory = stateBefore.moveHistory + newRecord

        when {
            newStatus == GameStatus.CHECK -> ChessSoundPlayer.playCheck(stateBefore.soundEnabled)
            isCapture -> ChessSoundPlayer.playCapture(stateBefore.soundEnabled)
            !isTerminal(newStatus) -> ChessSoundPlayer.playMove(stateBefore.soundEnabled)
        }

        _gameState.update {
            it.copy(
                hasActiveGame = true,
                board = nextBoard,
                boardHistory = newBoardHistory,
                moveHistory = newMoveHistory,
                selectedSquare = null,
                legalMovesForSelection = emptyList(),
                lastMove = move,
                status = newStatus,
                capturedInfo = nextBoard.calculateCaptured(),
                evalWhiteCp = ChessEngine.evaluateWhite(nextBoard),
                hintArrow = null,
                isHintLoading = false,
                activeMissedNotification = null,
                isEngineThinking = !isTerminal(newStatus)
            )
        }
        persistActiveGame(_gameState.value)

        // Analyze player move after piece-slide animation completes so frame pacing stays silky smooth
        val needAnalysis = stateBefore.scoringModeEnabled || stateBefore.missedMoveAlertsEnabled
        if (needAnalysis) {
            val moveIndexInList = newMoveHistory.lastIndex
            val analysisDepth = stateBefore.difficulty.searchDepth.coerceAtLeast(2)
            analysisJob = viewModelScope.launch {
                // Wait until the player's piece glide completes before running analysis
                delay(340)
                val analysis = withContext(Dispatchers.Default) {
                    ChessEngine.analyzePlayerMove(boardBefore, move, depth = analysisDepth)
                }
                if (analysis != null) {
                    applyMoveAnalysis(
                        analysis = analysis,
                        moveIndexInList = moveIndexInList,
                        preBoardFen = boardBefore.toFen(),
                        moveNumber = moveNumber,
                        historyIndexBefore = historyIndexBefore
                    )
                }
                if (isTerminal(newStatus)) {
                    finalizeGame(newStatus, resignedByPlayer = false)
                }
            }
        } else if (isTerminal(newStatus)) {
            finalizeGame(newStatus, resignedByPlayer = false)
        }

        if (!isTerminal(newStatus)) {
            triggerEngineMove()
        }
    }

    private fun applyMoveAnalysis(
        analysis: MoveAnalysis,
        moveIndexInList: Int,
        preBoardFen: String,
        moveNumber: Int,
        historyIndexBefore: Int
    ) {
        val toastId = toastCounter++
        var createdMissed: MissedOpportunity? = null

        _gameState.update { current ->
            val updatedHistory = current.moveHistory.toMutableList()
            if (moveIndexInList in updatedHistory.indices) {
                updatedHistory[moveIndexInList] = updatedHistory[moveIndexInList].copy(
                    grade = analysis.grade,
                    pointsDelta = analysis.pointsDelta
                )
            }

            val updatedAnalyses = current.moveAnalyses + analysis
            val updatedByPly = current.moveAnalysisByPly + (moveIndexInList to analysis)
            val newScore = if (current.scoringModeEnabled) {
                current.gameScore + analysis.pointsDelta
            } else {
                current.gameScore
            }

            val shouldNotifyMissed = current.missedMoveAlertsEnabled && analysis.grade.isMissedOpportunity
            val updatedMissedList = if (shouldNotifyMissed) {
                val m = MissedOpportunity(
                    id = nextMissedId++,
                    moveNumber = moveNumber,
                    preBoardFen = preBoardFen,
                    playedMove = analysis.playedMove,
                    playedSan = analysis.playedSan,
                    bestMove = analysis.bestMove,
                    bestSan = analysis.bestSan,
                    bestDescription = analysis.bestPersianDescription,
                    bestReason = analysis.bestReason,
                    cpLoss = analysis.cpLoss,
                    grade = analysis.grade,
                    historyIndexBefore = historyIndexBefore
                )
                createdMissed = m
                current.missedOpportunities + m
            } else {
                current.missedOpportunities
            }

            current.copy(
                moveHistory = updatedHistory,
                moveAnalyses = updatedAnalyses,
                moveAnalysisByPly = updatedByPly,
                gameScore = newScore,
                missedOpportunities = updatedMissedList,
                activeMissedNotification = createdMissed ?: current.activeMissedNotification,
                scoreToast = if (current.scoringModeEnabled) {
                    ScoreToastEvent(
                        id = toastId,
                        grade = analysis.grade,
                        pointsDelta = analysis.pointsDelta,
                        san = analysis.playedSan
                    )
                } else null
            )
        }
        persistActiveGame(_gameState.value)

        if (analysis.grade == MoveGrade.BEST) {
            gamificationStore.recordBestMove()
            refreshGamification()
        }

        toastClearJob?.cancel()
        toastClearJob = viewModelScope.launch {
            delay(2600)
            _gameState.update { current ->
                if (current.scoreToast?.id == toastId) current.copy(scoreToast = null) else current
            }
        }
    }

    private fun triggerEngineMove() {
        engineJob?.cancel()
        val level = _gameState.value.difficulty
        _gameState.update { it.copy(isEngineThinking = true) }

        engineJob = viewModelScope.launch {
            val boardSnapshot = _gameState.value.board
            val positionSnapshot = positionKeyCounts.toMap()
            delay(440) // let player's glide and analysis finish cleanly without CPU contention
            val aiMove = withContext(Dispatchers.Default) {
                ChessEngine.chooseMove(boardSnapshot, level, positionSnapshot)
            }
            if (aiMove == null) {
                _gameState.update { it.copy(isEngineThinking = false) }
                return@launch
            }
            val isCapture = boardSnapshot.pieceAt(aiMove.to) != null || aiMove.isEnPassant
            val san = boardSnapshot.toSan(aiMove)
            val nextBoard = boardSnapshot.applyMove(aiMove)
            val stateNow = _gameState.value
            val newBoardHistory = stateNow.boardHistory + nextBoard
            val posKey = nextBoard.positionKey()
            positionKeyCounts[posKey] = (positionKeyCounts[posKey] ?: 0) + 1
            val newStatus = nextBoard.getGameStatus(positionKeyCounts)
            val moveRecord = MoveRecord(
                moveNumber = boardSnapshot.fullMoveNumber,
                color = boardSnapshot.turn,
                move = aiMove,
                san = san
            )

            when {
                newStatus == GameStatus.CHECK -> ChessSoundPlayer.playCheck(stateNow.soundEnabled)
                isCapture -> ChessSoundPlayer.playCapture(stateNow.soundEnabled)
                !isTerminal(newStatus) -> ChessSoundPlayer.playMove(stateNow.soundEnabled)
            }

            _gameState.update {
                it.copy(
                    board = nextBoard,
                    boardHistory = newBoardHistory,
                    moveHistory = it.moveHistory + moveRecord,
                    lastMove = aiMove,
                    status = newStatus,
                    capturedInfo = nextBoard.calculateCaptured(),
                    evalWhiteCp = ChessEngine.evaluateWhite(nextBoard),
                    isEngineThinking = false
                )
            }
            persistActiveGame(_gameState.value)

            if (isTerminal(newStatus)) {
                finalizeGame(newStatus, resignedByPlayer = false)
            }
        }
    }

    fun requestHint() {
        val state = _gameState.value
        if (state.isEngineThinking || state.isHintLoading || isTerminal(state.status) || state.board.turn != state.playerColor) return
        hintJob?.cancel()
        val boardSnapshot = state.board
        val expectedKey = boardSnapshot.positionKey()
        val levelSnapshot = state.difficulty
        val positionSnapshot = positionKeyCounts.toMap()
        _gameState.update { it.copy(isHintLoading = true) }

        hintJob = viewModelScope.launch {
            val best = withContext(Dispatchers.Default) {
                ChessEngine.findHintMove(boardSnapshot, levelSnapshot, positionSnapshot)
            }
            _gameState.update { current ->
                val stillValid = !current.isEngineThinking &&
                    !isTerminal(current.status) &&
                    current.board.turn == current.playerColor &&
                    current.board.positionKey() == expectedKey
                if (best != null && stillValid) {
                    current.copy(
                        hintArrow = BoardArrow(best.first.from, best.first.to, isMissedHighlight = false),
                        isHintLoading = false
                    )
                } else {
                    current.copy(isHintLoading = false)
                }
            }
        }
    }

    fun undoMove() {
        engineJob?.cancel()
        analysisJob?.cancel()
        hintJob?.cancel()
        val state = _gameState.value
        if (state.boardHistory.size <= 1) return

        // Undo back to player's turn (typically 2 plies if AI already moved, or 1 if AI is thinking)
        val pliesToUndo = if (state.board.turn == state.playerColor && state.boardHistory.size >= 3) 2 else 1
        val targetIdx = (state.boardHistory.lastIndex - pliesToUndo).coerceAtLeast(0)
        val restoredBoard = state.boardHistory[targetIdx]
        val newBoardHistory = state.boardHistory.take(targetIdx + 1)
        val newMoveHistory = state.moveHistory.take(targetIdx)
        val lastMove = newMoveHistory.lastOrNull()?.move
        rebuildPositionCounts(newBoardHistory)

        // Remove analyses belonging to undone moves
        val playerMovesKept = newMoveHistory.count { it.color == state.playerColor }
        val keptAnalyses = state.moveAnalyses.take(playerMovesKept)
        val recomputedScore = if (state.scoringModeEnabled) keptAnalyses.sumOf { it.pointsDelta } else 0

        _gameState.update {
            it.copy(
                board = restoredBoard,
                boardHistory = newBoardHistory,
                moveHistory = newMoveHistory,
                lastMove = lastMove,
                selectedSquare = null,
                legalMovesForSelection = emptyList(),
                isEngineThinking = false,
                status = restoredBoard.getGameStatus(),
                capturedInfo = restoredBoard.calculateCaptured(),
                evalWhiteCp = ChessEngine.evaluateWhite(restoredBoard),
                moveAnalyses = keptAnalyses,
                moveAnalysisByPly = state.moveAnalysisByPly.filterKeys { it < targetIdx },
                gameScore = recomputedScore,
                hintArrow = null,
                isHintLoading = false,
                previewingMissed = null,
                activeMissedNotification = null,
                showGameOverDialog = false,
                pendingPromotion = null,
                isReviewMode = false
            )
        }
        persistActiveGame(_gameState.value)
    }

    fun resignGame() {
        if (!_gameState.value.hasActiveGame || isTerminal(_gameState.value.status)) return
        engineJob?.cancel()
        hintJob?.cancel()
        finalizeGame(GameStatus.CHECKMATE, resignedByPlayer = true)
    }

    private fun finalizeGame(finalStatus: GameStatus, resignedByPlayer: Boolean) {
        val state = _gameState.value
        if (state.gameSaved) return

        val (result, reason) = when {
            resignedByPlayer -> GameResultType.LOSS to "تسلیم شدی"
            finalStatus == GameStatus.CHECKMATE -> {
                val loser = state.board.turn
                if (loser == state.playerColor) {
                    GameResultType.LOSS to "کیش و مات شدی"
                } else {
                    GameResultType.WIN to "کیش و مات! پیروزی درخشان"
                }
            }
            finalStatus == GameStatus.STALEMATE -> GameResultType.DRAW to "پات (تساوی)"
            finalStatus == GameStatus.DRAW_INSUFFICIENT -> GameResultType.DRAW to "مهره ناکافی (تساوی)"
            finalStatus == GameStatus.DRAW_FIFTY_MOVE -> GameResultType.DRAW to "قانون ۵۰ حرکت (تساوی)"
            finalStatus == GameStatus.DRAW_REPETITION -> GameResultType.DRAW to "تکرار سه‌گانه (تساوی)"
            else -> GameResultType.DRAW to "پایان بازی"
        }

        val bonus = when {
            !state.scoringModeEnabled -> 0
            result == GameResultType.WIN -> 100
            result == GameResultType.DRAW -> 20
            else -> 0
        }
        val finalScore = state.gameScore + bonus
        val analyses = state.moveAnalyses
        val best = analyses.count { it.grade == MoveGrade.BEST }
        val good = analyses.count { it.grade == MoveGrade.GOOD }
        val okay = analyses.count { it.grade == MoveGrade.OKAY }
        val inacc = analyses.count { it.grade == MoveGrade.INACCURACY }
        val mistake = analyses.count { it.grade == MoveGrade.MISTAKE }
        val blunder = analyses.count { it.grade == MoveGrade.BLUNDER }

        val accuracy = if (analyses.isEmpty()) {
            0
        } else {
            val avgLoss = analyses.map { it.cpLoss.coerceAtMost(600) }.average()
            (100.0 - avgLoss * 0.17).toInt().coerceIn(5, 100)
        }

        val summary = GameSummary(
            result = result,
            endReason = reason,
            finalScore = finalScore,
            accuracyPercent = accuracy,
            bestMoves = best,
            goodMoves = good,
            okayMoves = okay,
            inaccuracyMoves = inacc,
            mistakeMoves = mistake,
            blunderMoves = blunder,
            missedCount = state.missedOpportunities.size
        )

        prefs.clearActiveGame()
        if (result == GameResultType.WIN) {
            ChessSoundPlayer.playWin(state.soundEnabled)
        } else {
            ChessSoundPlayer.playDrawOrLoss(state.soundEnabled)
        }

        _gameState.update {
            it.copy(
                gameScore = finalScore,
                isEngineThinking = false,
                showGameOverDialog = true,
                gameSummary = summary,
                gameSaved = true
            )
        }

        viewModelScope.launch {
            repository.saveGameRecord(
                GameRecordEntity(
                    difficultyId = state.difficulty.id,
                    playerIsWhite = state.playerColor == PieceColor.WHITE,
                    result = result.name,
                    finalScore = finalScore,
                    accuracyPercent = accuracy,
                    bestMoves = best,
                    goodMoves = good,
                    inaccuracyMoves = inacc,
                    mistakeMoves = mistake,
                    blunderMoves = blunder,
                    missedOpportunitiesCount = state.missedOpportunities.size,
                    totalPlayerMoves = analyses.size
                )
            )
        }

        val unlocked = gamificationStore.recordGameFinished(
            result = result,
            difficultyId = state.difficulty.id,
            accuracyPercent = accuracy,
            blunderCount = blunder,
            gameRecords = gameRecords.value,
            puzzleProgress = puzzleProgress.value
        )
        refreshGamification(
            message = if (unlocked.isNotEmpty()) "نشان جدید باز شد: ${unlocked.joinToString("، ")}" else null
        )
    }

    // =========================================================================
    // PUZZLES
    // =========================================================================

    fun setPuzzleFilter(filter: PuzzleFilter) {
        _puzzleState.update { it.copy(filter = filter) }
    }

    private fun effectiveSolvedIds(): Set<String> {
        val dbSolved = puzzleProgress.value.asSequence().filter { it.solved }.map { it.puzzleId }.toSet()
        return dbSolved + _puzzleState.value.sessionSolvedIds
    }

    fun openPuzzle(puzzle: ChessPuzzle) {
        if (!ChessPuzzleRepository.isPuzzleUnlocked(puzzle, effectiveSolvedIds())) {
            return
        }
        val board = ChessBoard.fromFen(puzzle.fen)
        _puzzleState.update {
            it.copy(
                activePuzzle = puzzle,
                board = board,
                stepIndex = 0,
                selectedSquare = null,
                legalMovesForSelection = emptyList(),
                lastMove = null,
                status = PuzzleStatus.PLAYING,
                usedHint = false,
                hintSquare = null,
                hintArrow = null,
                earnedPoints = 0,
                isFlipped = puzzle.sideToMove == PieceColor.BLACK,
                pendingPromotion = null
            )
        }
        _currentTab.value = AppTab.PUZZLES
    }

    fun closePuzzle() {
        _puzzleState.update { it.copy(activePuzzle = null) }
    }

    fun retryActivePuzzle() {
        val p = _puzzleState.value.activePuzzle ?: return
        openPuzzle(p)
    }

    fun openNextPuzzle() {
        val current = _puzzleState.value.activePuzzle
        val all = ChessPuzzleRepository.allPuzzles
        val solved = effectiveSolvedIds()
        if (current == null) {
            val firstIdx = ChessPuzzleRepository.firstUnsolvedIndex(solved).coerceAtMost(all.lastIndex)
            openPuzzle(all[firstIdx])
            return
        }
        val currentIdx = ChessPuzzleRepository.indexOf(current.id)
        if (currentIdx in 0 until all.lastIndex) {
            val next = all[currentIdx + 1]
            if (ChessPuzzleRepository.isPuzzleUnlocked(next, solved)) {
                openPuzzle(next)
            } else {
                closePuzzle()
            }
        } else {
            // Reached the final puzzle (#50)
            closePuzzle()
        }
    }

    fun showPuzzleHint() {
        val state = _puzzleState.value
        val puzzle = state.activePuzzle ?: return
        val expectedUci = puzzle.solutionUci.getOrNull(state.stepIndex) ?: return
        val from = Square.fromAlgebraic(expectedUci.substring(0, 2))
        val to = Square.fromAlgebraic(expectedUci.substring(2, 4))
        _puzzleState.update {
            it.copy(
                usedHint = true,
                hintSquare = from,
                hintArrow = if (from != null && to != null) BoardArrow(from, to, isMissedHighlight = true) else null
            )
        }
    }

    fun onPuzzleSquareTapped(square: Square) {
        val state = _puzzleState.value
        val puzzle = state.activePuzzle ?: return
        if (state.status == PuzzleStatus.SOLVED) return
        val expectedColor = puzzle.sideToMove
        if (state.board.turn != expectedColor) return

        val selected = state.selectedSquare
        if (selected != null) {
            val matching = state.legalMovesForSelection.filter { it.to == square }
            if (matching.isNotEmpty()) {
                if (matching.any { it.promotion != null }) {
                    _puzzleState.update {
                        it.copy(
                            pendingPromotion = PendingPromotion(selected, square, expectedColor),
                            selectedSquare = null,
                            legalMovesForSelection = emptyList()
                        )
                    }
                    return
                }
                submitPuzzleMove(matching.first())
                return
            }
        }

        val tappedPiece = state.board.pieceAt(square)
        if (tappedPiece != null && tappedPiece.color == expectedColor) {
            ChessSoundPlayer.playSelect(_gameState.value.soundEnabled)
            _puzzleState.update {
                it.copy(
                    selectedSquare = square,
                    legalMovesForSelection = it.board.legalMovesFrom(square),
                    status = PuzzleStatus.PLAYING
                )
            }
        } else {
            _puzzleState.update { it.copy(selectedSquare = null, legalMovesForSelection = emptyList()) }
        }
    }

    fun onPuzzleDragMove(from: Square, to: Square) {
        val state = _puzzleState.value
        val puzzle = state.activePuzzle ?: return
        if (state.status == PuzzleStatus.SOLVED) return
        if (state.board.turn != puzzle.sideToMove) return

        val matching = state.board.legalMovesFrom(from).filter { it.to == to }
        if (matching.isEmpty()) return
        if (matching.any { it.promotion != null }) {
            _puzzleState.update {
                it.copy(
                    pendingPromotion = PendingPromotion(from, to, puzzle.sideToMove),
                    selectedSquare = null,
                    legalMovesForSelection = emptyList()
                )
            }
            return
        }
        submitPuzzleMove(matching.first())
    }

    fun confirmPuzzlePromotion(pieceType: PieceType) {
        val state = _puzzleState.value
        val puzzle = state.activePuzzle ?: return
        val promo = state.pendingPromotion ?: return
        val move = state.board.legalMovesFrom(promo.from)
            .find { it.to == promo.to && it.promotion == pieceType }
        _puzzleState.update { it.copy(pendingPromotion = null) }
        if (move != null) {
            submitPuzzleMove(move)
        }
    }

    fun cancelPuzzlePromotion() {
        _puzzleState.update { it.copy(pendingPromotion = null) }
    }

    private fun forcedMateInTwo(board: ChessBoard, first: Move): Boolean {
        val after = board.applyMove(first)
        if (after.getGameStatus() == GameStatus.CHECKMATE) return true
        val replies = after.generateLegalMoves()
        if (replies.isEmpty()) return false
        return replies.all { reply ->
            val b2 = after.applyMove(reply)
            b2.generateLegalMoves().any { b2.applyMove(it).getGameStatus() == GameStatus.CHECKMATE }
        }
    }

    private fun submitPuzzleMove(move: Move) {
        val state = _puzzleState.value
        val puzzle = state.activePuzzle ?: return
        val expectedUci = puzzle.solutionUci.getOrNull(state.stepIndex) ?: return

        val existing = puzzleProgress.value.find { it.puzzleId == puzzle.id }

        val matchesSolution = move.matchesUci(expectedUci)
        val isCapture = state.board.pieceAt(move.to) != null || move.isEnPassant
        val nextBoard = state.board.applyMove(move)
        val givesCheckmate = nextBoard.getGameStatus() == GameStatus.CHECKMATE
        val isMatePuzzle = puzzle.motif.contains("مات")
        val alternativeMate = !matchesSolution && isMatePuzzle && givesCheckmate
        val alternativeForcedMateInTwo = !matchesSolution && isMatePuzzle &&
            puzzle.solutionUci.size >= 3 && state.stepIndex == 0 && !givesCheckmate &&
            forcedMateInTwo(state.board, move)
        val isDiscoveredCheckPuzzle = puzzle.motif.contains("کیش برگردان")
        val capturesQueen = state.board.pieceAt(move.to)?.type == PieceType.QUEEN
        val enemyQueenSquare = nextBoard.allPieces()
            .firstOrNull { it.second.color == puzzle.sideToMove.opposite && it.second.type == PieceType.QUEEN }
            ?.first
        val discoveredCheckWinsQueen = !matchesSolution && isDiscoveredCheckPuzzle &&
            puzzle.solutionUci.size == 1 &&
            nextBoard.isInCheck(puzzle.sideToMove.opposite) &&
            (capturesQueen || (enemyQueenSquare != null && nextBoard.isSquareAttacked(enemyQueenSquare, puzzle.sideToMove)))

        if (matchesSolution || alternativeMate || alternativeForcedMateInTwo || discoveredCheckWinsQueen) {
            val nextStep = when {
                alternativeMate || discoveredCheckWinsQueen -> puzzle.solutionUci.size
                alternativeForcedMateInTwo -> 1
                else -> state.stepIndex + 1
            }

            if (nextStep >= puzzle.solutionUci.size) {
                // Solved!
                ChessSoundPlayer.playWin(_gameState.value.soundEnabled)
                val earned = if (state.usedHint) (puzzle.rewardPoints / 2) else puzzle.rewardPoints
                _puzzleState.update {
                    it.copy(
                        board = nextBoard,
                        stepIndex = nextStep,
                        lastMove = move,
                        selectedSquare = null,
                        legalMovesForSelection = emptyList(),
                        hintSquare = null,
                        hintArrow = null,
                        status = PuzzleStatus.SOLVED,
                        earnedPoints = earned,
                        streak = it.streak + 1,
                        sessionSolvedIds = it.sessionSolvedIds + puzzle.id
                    )
                }
                viewModelScope.launch {
                    repository.markPuzzleSolved(
                        puzzleId = puzzle.id,
                        withoutHint = !state.usedHint,
                        earnedPoints = earned,
                        previousAttempts = existing?.attempts ?: 0,
                        previousBest = existing?.bestPoints ?: 0
                    )
                }
                val unlocked = gamificationStore.recordPuzzleSolved(
                    withoutHint = !state.usedHint,
                    gameRecords = gameRecords.value,
                    puzzleProgress = puzzleProgress.value
                )
                refreshGamification(
                    message = if (unlocked.isNotEmpty()) "نشان جدید باز شد: ${unlocked.joinToString("، ")}" else null
                )
            } else {
                // Apply player move and auto-play opponent forced reply
                if (isCapture) ChessSoundPlayer.playCapture(_gameState.value.soundEnabled)
                else ChessSoundPlayer.playMove(_gameState.value.soundEnabled)
                _puzzleState.update {
                    it.copy(
                        board = nextBoard,
                        stepIndex = nextStep,
                        lastMove = move,
                        selectedSquare = null,
                        legalMovesForSelection = emptyList(),
                        hintSquare = null,
                        hintArrow = null,
                        status = PuzzleStatus.PLAYING
                    )
                }
                viewModelScope.launch {
                    delay(450)
                    val replyMove = if (alternativeForcedMateInTwo) {
                        nextBoard.generateLegalMoves().firstOrNull()
                    } else {
                        val replyUci = puzzle.solutionUci.getOrNull(nextStep) ?: return@launch
                        nextBoard.generateLegalMoves().find { it.matchesUci(replyUci) }
                    } ?: return@launch
                    val afterReply = nextBoard.applyMove(replyMove)
                    _puzzleState.update {
                        it.copy(
                            board = afterReply,
                            stepIndex = nextStep + 1,
                            lastMove = replyMove
                        )
                    }
                }
            }
        } else {
            // Wrong move!
            ChessSoundPlayer.playWrong(_gameState.value.soundEnabled)
            _puzzleState.update {
                it.copy(
                    selectedSquare = null,
                    legalMovesForSelection = emptyList(),
                    status = PuzzleStatus.WRONG_MOVE,
                    streak = 0
                )
            }
            viewModelScope.launch {
                repository.recordPuzzleAttempt(puzzle.id, existing)
            }
        }
    }

    // =========================================================================
    // LESSONS (Openings & Endgames)
    // =========================================================================

    fun openLesson(lesson: ChessLesson) {
        var b = ChessBoard.fromFen(lesson.fen)
        val boards = mutableListOf(b)
        val moves = mutableListOf<Move>()
        val sans = mutableListOf<String>()

        for (uci in lesson.lineUci) {
            val m = b.generateLegalMoves().find { it.matchesUci(uci) } ?: break
            sans.add(b.toSan(m))
            moves.add(m)
            b = b.applyMove(m)
            boards.add(b)
        }

        _puzzleState.update {
            it.copy(
                activePuzzle = null,
                activeLesson = lesson,
                lessonStepIndex = 0,
                lessonBoards = boards,
                lessonMoves = moves,
                lessonSans = sans
            )
        }
        _currentTab.value = AppTab.PUZZLES
    }

    fun closeLesson() {
        _puzzleState.update {
            it.copy(
                activeLesson = null,
                lessonStepIndex = 0,
                lessonBoards = emptyList(),
                lessonMoves = emptyList(),
                lessonSans = emptyList()
            )
        }
    }

    fun lessonNext() {
        val state = _puzzleState.value
        val maxIdx = state.lessonBoards.lastIndex.coerceAtLeast(0)
        if (state.lessonStepIndex < maxIdx) {
            val nextIdx = state.lessonStepIndex + 1
            ChessSoundPlayer.playMove(_gameState.value.soundEnabled)
            _puzzleState.update { it.copy(lessonStepIndex = nextIdx) }
            val lesson = state.activeLesson
            if (lesson != null && nextIdx == maxIdx && maxIdx > 0) {
                val unlocked = gamificationStore.recordLessonCompleted(
                    lessonId = lesson.id,
                    gameRecords = gameRecords.value,
                    puzzleProgress = puzzleProgress.value
                )
                refreshGamification(
                    message = if (unlocked.isNotEmpty()) "نشان جدید باز شد: ${unlocked.joinToString("، ")}" else null
                )
            }
        }
    }

    fun lessonPrev() {
        val state = _puzzleState.value
        if (state.lessonStepIndex > 0) {
            ChessSoundPlayer.playSelect(_gameState.value.soundEnabled)
            _puzzleState.update { it.copy(lessonStepIndex = it.lessonStepIndex - 1) }
        }
    }

    fun lessonReset() {
        ChessSoundPlayer.playSelect(_gameState.value.soundEnabled)
        _puzzleState.update { it.copy(lessonStepIndex = 0) }
    }

    fun clearHistory() {
        _puzzleState.update { it.copy(sessionSolvedIds = emptySet(), activePuzzle = null) }
        viewModelScope.launch {
            repository.clearHistory()
        }
    }

    private fun isTerminal(status: GameStatus): Boolean = status != GameStatus.PLAYING && status != GameStatus.CHECK

    companion object {
        fun getFilteredPuzzles(
            filter: PuzzleFilter,
            progressMap: Map<String, PuzzleProgressEntity>
        ): List<ChessPuzzle> {
            return ChessPuzzleRepository.allPuzzles.filter { p ->
                when (filter) {
                    PuzzleFilter.ALL -> true
                    PuzzleFilter.EASY -> p.difficulty == PuzzleDifficulty.EASY
                    PuzzleFilter.MEDIUM -> p.difficulty == PuzzleDifficulty.MEDIUM
                    PuzzleFilter.HARD -> p.difficulty == PuzzleDifficulty.HARD
                    PuzzleFilter.UNSOLVED -> progressMap[p.id]?.solved != true
                    PuzzleFilter.MATE -> p.motif.contains("مات")
                    PuzzleFilter.FORK -> p.motif.contains("چنگال")
                    PuzzleFilter.SKEWER -> p.motif.contains("سیخ")
                }
            }
        }
    }
}
