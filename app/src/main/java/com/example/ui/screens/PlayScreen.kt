package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.activity.compose.BackHandler
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FirstPage
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LastPage
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.chess.ChessBoard
import com.example.chess.ChessEngine
import com.example.chess.GameResultType
import com.example.chess.GameStatus
import com.example.chess.MissedOpportunity
import com.example.chess.MoveGrade
import com.example.chess.MoveRecord
import com.example.chess.Piece
import com.example.chess.PieceColor
import com.example.chess.PieceType
import com.example.chess.Square
import com.example.ui.BoardArrow
import com.example.ui.GameSummary
import com.example.ui.GameUiState
import com.example.ui.PendingPromotion
import com.example.ui.toPersianDigits
import com.example.ui.components.ChessBoardView
import com.example.ui.components.ChessPieceGraphic
import com.example.ui.theme.GradeBestColor
import com.example.ui.theme.GradeBlunderColor
import com.example.ui.theme.GradeGoodColor
import com.example.ui.theme.GradeInaccuracyColor
import com.example.ui.theme.GradeMistakeColor
import com.example.ui.theme.GradeOkayColor
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun PlayScreen(
    state: GameUiState,
    onSquareClick: (Square) -> Unit,
    onDragMove: (Square, Square) -> Unit,
    onUndo: () -> Unit,
    onHint: () -> Unit,
    onFlip: () -> Unit,
    onResign: () -> Unit,
    onNewGame: () -> Unit,
    onToggleScoring: (Boolean) -> Unit,
    onToggleMissedAlerts: (Boolean) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onDismissMissedNotification: () -> Unit,
    onPreviewMissed: (MissedOpportunity) -> Unit,
    onExitMissedPreview: () -> Unit,
    onRewindToMissed: (MissedOpportunity) -> Unit,
    onConfirmPromotion: (PieceType) -> Unit,
    onCancelPromotion: () -> Unit,
    onDismissGameOver: () -> Unit,
    onEnterReview: () -> Unit,
    onExitReview: () -> Unit,
    onReviewFirst: () -> Unit,
    onReviewPrev: () -> Unit,
    onReviewNext: () -> Unit,
    onReviewLast: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showResignDialog by remember { mutableStateOf(false) }
    var showNewGameConfirm by remember { mutableStateOf(false) }

    val isGameFinished = state.status != GameStatus.PLAYING && state.status != GameStatus.CHECK
    val isReview = state.isReviewMode
    if (isReview) {
        BackHandler(onBack = onExitReview)
    }

    val safeReviewIdx = state.reviewIndex.coerceIn(0, (state.boardHistory.size - 1).coerceAtLeast(0))
    val displayedBoard = remember(state.board, state.previewingMissed, isReview, safeReviewIdx, state.boardHistory) {
        when {
            isReview -> state.boardHistory.getOrElse(safeReviewIdx) { state.board }
            state.previewingMissed != null -> ChessBoard.fromFen(state.previewingMissed.preBoardFen)
            else -> state.board
        }
    }
    val displayedEvalCp = remember(displayedBoard, state.evalWhiteCp, isReview) {
        if (isReview) ChessEngine.evaluateWhite(displayedBoard) else state.evalWhiteCp
    }
    val reviewRecord = if (isReview && safeReviewIdx > 0) state.moveHistory.getOrNull(safeReviewIdx - 1) else null
    val reviewAnalysis = if (isReview && safeReviewIdx > 0) state.moveAnalysisByPly[safeReviewIdx - 1] else null
    val displayedLastMove = when {
        isReview -> reviewRecord?.move
        state.previewingMissed != null -> null
        else -> state.lastMove
    }
    val displayedArrow = when {
        isReview && reviewAnalysis != null && reviewAnalysis.grade.isMissedOpportunity ->
            BoardArrow(reviewAnalysis.bestMove.from, reviewAnalysis.bestMove.to, isMissedHighlight = true)
        isReview -> null
        else -> state.hintArrow
    }

    val opponentColor = state.playerColor.opposite
    val scoreColor = when {
        state.gameScore > 0 -> GradeBestColor
        state.gameScore < 0 -> GradeBlunderColor
        else -> MaterialTheme.colorScheme.onSurface
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Top Compact Status & Mode Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "سطح ${state.difficulty.persianTitle}".toPersianDigits(),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                    if (state.scoringModeEnabled) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                            shadowElevation = 1.dp,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Star,
                                    contentDescription = "امتیاز بازی",
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = (if (state.gameScore > 0) "+${state.gameScore}" else "${state.gameScore}").toPersianDigits(),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = scoreColor
                                )
                            }
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { onToggleSound(!state.soundEnabled) },
                        modifier = Modifier.testTag("play_toggle_sound")
                    ) {
                        Icon(
                            imageVector = if (state.soundEnabled) Icons.Filled.VolumeUp else Icons.Filled.VolumeOff,
                            contentDescription = "تغییر وضعیت صدا",
                            tint = if (state.soundEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    IconButton(
                        onClick = { onToggleScoring(!state.scoringModeEnabled) },
                        modifier = Modifier.testTag("play_toggle_scoring")
                    ) {
                        Icon(
                            imageVector = if (state.scoringModeEnabled) Icons.Filled.Star else Icons.Outlined.StarOutline,
                            contentDescription = "تغییر وضعیت امتیازدهی",
                            tint = if (state.scoringModeEnabled) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    IconButton(
                        onClick = { onToggleMissedAlerts(!state.missedMoveAlertsEnabled) },
                        modifier = Modifier.testTag("play_toggle_missed_alert")
                    ) {
                        Icon(
                            imageVector = if (state.missedMoveAlertsEnabled) Icons.Filled.NotificationsActive else Icons.Outlined.NotificationsOff,
                            contentDescription = "تغییر وضعیت هشدار حرکت از دست رفته",
                            tint = if (state.missedMoveAlertsEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    IconButton(
                        onClick = {
                            if (state.hasActiveGame && !isGameFinished && state.moveHistory.isNotEmpty() && !isReview) {
                                showNewGameConfirm = true
                            } else {
                                onNewGame()
                            }
                        },
                        modifier = Modifier.testTag("play_new_game_icon")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = stringResource(R.string.action_new_game),
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            // Missed Good Move Notification Banner
            AnimatedVisibility(
                visible = state.activeMissedNotification != null && state.previewingMissed == null,
                enter = expandVertically(animationSpec = spring(dampingRatio = 0.8f, stiffness = 360f)) + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                state.activeMissedNotification?.let { missed ->
                    MissedMoveNotificationCard(
                        missed = missed,
                        onShowOnBoard = { onPreviewMissed(missed) },
                        onRewind = { onRewindToMissed(missed) },
                        onDismiss = onDismissMissedNotification
                    )
                }
            }

            // Preview Mode Banner (when inspecting missed move on pre-move board)
            AnimatedVisibility(visible = state.previewingMissed != null) {
                state.previewingMissed?.let { missed ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "نمایش موقعیت قبل: حرکت پیشنهادی ${missed.bestDescription} (${missed.bestSan})".toPersianDigits(),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = "چرا بهتر بود؟ ${missed.bestReason}".toPersianDigits(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.88f)
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { onRewindToMissed(missed) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("missed_rewind_button")
                                ) {
                                    Icon(Icons.Filled.Replay, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(stringResource(R.string.undo_and_try), style = MaterialTheme.typography.labelLarge)
                                }
                                OutlinedButton(
                                    onClick = onExitMissedPreview,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.testTag("missed_exit_preview_button")
                                ) {
                                    Text(stringResource(R.string.close), style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }
            }

            // Opponent Bar
            PlayerInfoStrip(
                name = "حریف هوشمند (${state.difficulty.persianTitle})".toPersianDigits(),
                color = opponentColor,
                isTurnActive = state.board.turn == opponentColor && (state.status == GameStatus.PLAYING || state.status == GameStatus.CHECK),
                isThinking = state.isEngineThinking,
                isCheck = state.board.turn == opponentColor && state.status == GameStatus.CHECK,
                captured = if (opponentColor == PieceColor.WHITE) state.capturedInfo.whiteCaptured else state.capturedInfo.blackCaptured,
                materialDiff = if (opponentColor == PieceColor.WHITE) state.capturedInfo.materialAdvantageWhite else -state.capturedInfo.materialAdvantageWhite
            )

            // Live Evaluation Bar
            EvaluationBar(evalWhiteCp = displayedEvalCp)

            // Interactive Board + Floating Score Toast
            Box(modifier = Modifier.fillMaxWidth()) {
                ChessBoardView(
                    board = displayedBoard,
                    isFlipped = state.isFlipped,
                    selectedSquare = if (isReview || state.previewingMissed != null) null else state.selectedSquare,
                    legalMovesForSelection = if (isReview || state.previewingMissed != null) emptyList() else state.legalMovesForSelection,
                    lastMove = displayedLastMove,
                    boardTheme = state.boardTheme,
                    hintArrow = displayedArrow,
                    onSquareClick = onSquareClick,
                    onDragMove = if (isReview || state.previewingMissed != null) null else onDragMove
                )

                // Animated Floating Move Grade & Points Toast
                androidx.compose.animation.AnimatedVisibility(
                    visible = state.scoreToast != null,
                    enter = scaleIn(
                        initialScale = 0.78f,
                        animationSpec = spring(dampingRatio = 0.62f, stiffness = 420f)
                    ) + slideInVertically(initialOffsetY = { -32 }) + fadeIn(),
                    exit = scaleOut(targetScale = 0.85f) + fadeOut(),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 10.dp)
                ) {
                    state.scoreToast?.let { toast ->
                        val bg = gradeColor(toast.grade)
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = bg,
                            shadowElevation = 6.dp
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "${toast.grade.symbol} ${toast.grade.persianLabel}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = (if (toast.pointsDelta >= 0) "+${toast.pointsDelta}" else "${toast.pointsDelta}").toPersianDigits(),
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }

            // Player Bar
            PlayerInfoStrip(
                name = "شما (${state.playerColor.persianName})".toPersianDigits(),
                color = state.playerColor,
                isTurnActive = state.board.turn == state.playerColor && (state.status == GameStatus.PLAYING || state.status == GameStatus.CHECK),
                isThinking = false,
                isCheck = state.board.turn == state.playerColor && state.status == GameStatus.CHECK,
                captured = if (state.playerColor == PieceColor.WHITE) state.capturedInfo.whiteCaptured else state.capturedInfo.blackCaptured,
                materialDiff = if (state.playerColor == PieceColor.WHITE) state.capturedInfo.materialAdvantageWhite else -state.capturedInfo.materialAdvantageWhite
            )

            // Move List Strip with Grade Badges
            if (state.moveHistory.isNotEmpty()) {
                MoveHistoryStrip(moves = state.moveHistory)
            }

            // Interactive Post-Game Review Controls OR Regular Game Action Row
            if (isReview) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 2.dp,
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.48f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("review_controls_card")
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "مرور بازی • حرکت $safeReviewIdx از ${state.moveHistory.size}".toPersianDigits(),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            TextButton(
                                onClick = onExitReview,
                                modifier = Modifier.testTag("review_exit_button")
                            ) {
                                Text("خروج از مرور")
                            }
                        }

                        if (reviewAnalysis != null) {
                            val gColor = gradeColor(reviewAnalysis.grade)
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = gColor.copy(alpha = 0.12f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "${reviewAnalysis.grade.symbol} ${reviewAnalysis.grade.persianLabel} (${reviewAnalysis.playedSan}) • امتیاز: ${if (reviewAnalysis.pointsDelta >= 0) "+${reviewAnalysis.pointsDelta}" else "${reviewAnalysis.pointsDelta}"}".toPersianDigits(),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = gColor,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (reviewAnalysis.grade.isMissedOpportunity) {
                                        Text(
                                            text = "بهتر بود: ${reviewAnalysis.bestPersianDescription} (${reviewAnalysis.bestSan})".toPersianDigits(),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    Text(
                                        text = "دلیل: ${reviewAnalysis.bestReason}".toPersianDigits(),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        } else if (reviewRecord != null) {
                            Text(
                                text = "حرکت ${reviewRecord.moveNumber} (${reviewRecord.color.persianName}): ${reviewRecord.san}".toPersianDigits(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            Text(
                                text = "وضعیت ابتدایی بازی — برای بررسی حرکات از دکمه‌های زیر استفاده کن.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = onReviewFirst,
                                enabled = safeReviewIdx > 0,
                                modifier = Modifier.testTag("review_first_button")
                            ) {
                                Icon(Icons.Filled.LastPage, contentDescription = "شروع بازی")
                            }
                            IconButton(
                                onClick = onReviewPrev,
                                enabled = safeReviewIdx > 0,
                                modifier = Modifier.testTag("review_prev_button")
                            ) {
                                Icon(Icons.Filled.ChevronRight, contentDescription = "حرکت قبلی")
                            }
                            IconButton(
                                onClick = onReviewNext,
                                enabled = safeReviewIdx < state.boardHistory.lastIndex,
                                modifier = Modifier.testTag("review_next_button")
                            ) {
                                Icon(Icons.Filled.ChevronLeft, contentDescription = "حرکت بعدی")
                            }
                            IconButton(
                                onClick = onReviewLast,
                                enabled = safeReviewIdx < state.boardHistory.lastIndex,
                                modifier = Modifier.testTag("review_last_button")
                            ) {
                                Icon(Icons.Filled.FirstPage, contentDescription = "پایان بازی")
                            }
                        }
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 2.dp,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        GameActionButton(
                            icon = Icons.AutoMirrored.Filled.Undo,
                            label = stringResource(R.string.action_undo),
                            enabled = state.boardHistory.size > 1,
                            onClick = onUndo,
                            tag = "action_undo"
                        )
                        if (isGameFinished && state.boardHistory.size > 1) {
                            GameActionButton(
                                icon = Icons.Filled.History,
                                label = "مرور بازی",
                                enabled = true,
                                tint = MaterialTheme.colorScheme.primary,
                                onClick = onEnterReview,
                                tag = "action_review_game"
                            )
                        } else {
                            GameActionButton(
                                icon = Icons.Filled.Lightbulb,
                                label = stringResource(R.string.action_hint),
                                enabled = !state.isEngineThinking && !state.isHintLoading && state.board.turn == state.playerColor && (state.status == GameStatus.PLAYING || state.status == GameStatus.CHECK),
                                isLoading = state.isHintLoading,
                                onClick = onHint,
                                tag = "action_hint"
                            )
                        }
                        GameActionButton(
                            icon = Icons.Filled.SwapVert,
                            label = stringResource(R.string.action_flip),
                            enabled = true,
                            onClick = onFlip,
                            tag = "action_flip"
                        )
                        GameActionButton(
                            icon = Icons.Filled.Flag,
                            label = stringResource(R.string.action_resign),
                            enabled = state.hasActiveGame && !isGameFinished,
                            tint = MaterialTheme.colorScheme.error,
                            onClick = { showResignDialog = true },
                            tag = "action_resign"
                        )
                    }
                }
            }

            // Missed Opportunities Log for current game
            if (state.missedOpportunities.isNotEmpty()) {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.NotificationsActive,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "${stringResource(R.string.missed_log_title)} (${state.missedOpportunities.size})".toPersianDigits(),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        state.missedOpportunities.takeLast(5).reversed().forEach { missed ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.68f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onPreviewMissed(missed) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "حرکت ${missed.moveNumber}: بازی کردی ${missed.playedSan}".toPersianDigits(),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = gradeColor(missed.grade)
                                        )
                                        Text(
                                            text = "بهتر بود: ${missed.bestDescription} (${missed.bestSan})".toPersianDigits(),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = missed.bestReason,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Filled.Visibility,
                                        contentDescription = stringResource(R.string.show_on_board),
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }

    // Promotion Dialog
    state.pendingPromotion?.let { promo ->
        PromotionPickerDialog(
            promotion = promo,
            onSelect = onConfirmPromotion,
            onDismiss = onCancelPromotion
        )
    }

    // Resign Confirmation Dialog
    if (showResignDialog) {
        AlertDialog(
            onDismissRequest = { showResignDialog = false },
            title = { Text("تسلیم در بازی؟", style = MaterialTheme.typography.titleLarge) },
            text = { Text("آیا مطمئنی که می‌خواهی این بازی را واگذار کنی؟ امتیاز فعلی در تاریخچه ثبت می‌شود.", style = MaterialTheme.typography.bodyMedium) },
            confirmButton = {
                Button(
                    onClick = {
                        showResignDialog = false
                        onResign()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("بله، تسلیم")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResignDialog = false }) {
                    Text("ادامه بازی")
                }
            }
        )
    }

    // New Game Confirmation Dialog
    if (showNewGameConfirm) {
        AlertDialog(
            onDismissRequest = { showNewGameConfirm = false },
            title = { Text("شروع بازی جدید؟", style = MaterialTheme.typography.titleLarge) },
            text = { Text("یک بازی ناتمام در حال جریان است. با شروع بازی جدید، حرکت‌های فعلی پاک می‌شوند.", style = MaterialTheme.typography.bodyMedium) },
            confirmButton = {
                Button(
                    onClick = {
                        showNewGameConfirm = false
                        onNewGame()
                    },
                    modifier = Modifier.testTag("confirm_new_game_yes")
                ) {
                    Text("بله، بازی جدید")
                }
            },
            dismissButton = {
                TextButton(onClick = { showNewGameConfirm = false }) {
                    Text("ادامه همین بازی")
                }
            }
        )
    }

    // Game Over Summary Dialog
    if (state.showGameOverDialog && state.gameSummary != null) {
        GameOverSummaryDialog(
            summary = state.gameSummary,
            scoringEnabled = state.scoringModeEnabled,
            onPlayAgain = onNewGame,
            onReviewGame = onEnterReview,
            onDismiss = onDismissGameOver
        )
    }
}

@Composable
private fun MissedMoveNotificationCard(
    missed: MissedOpportunity,
    onShowOnBoard: () -> Unit,
    onRewind: () -> Unit,
    onDismiss: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("missed_move_notification")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.NotificationsActive,
                            contentDescription = null,
                            tint = Color(0xFF2B1C03),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.missed_move_badge),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Text(
                        text = "${stringResource(R.string.you_could_play)} ${missed.bestDescription} (${missed.bestSan})".toPersianDigits(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Text(
                        text = "چرا بهتر بود؟ ${missed.bestReason}".toPersianDigits(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = stringResource(R.string.dismiss),
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onShowOnBoard,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("missed_show_on_board_button")
                ) {
                    Icon(Icons.Filled.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.show_on_board), style = MaterialTheme.typography.labelMedium)
                }
                OutlinedButton(
                    onClick = onRewind,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("missed_rewind_inline_button")
                ) {
                    Text(stringResource(R.string.undo_and_try), style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
private fun PlayerInfoStrip(
    name: String,
    color: PieceColor,
    isTurnActive: Boolean,
    isThinking: Boolean,
    isCheck: Boolean,
    captured: List<PieceType>,
    materialDiff: Int
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = if (isTurnActive) 3.dp else 1.dp,
        border = BorderStroke(
            width = if (isCheck || isTurnActive) 1.5.dp else 1.dp,
            color = when {
                isCheck -> MaterialTheme.colorScheme.error
                isTurnActive -> MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
                else -> MaterialTheme.colorScheme.outlineVariant
            }
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Surface(
                        shape = CircleShape,
                        color = if (color == PieceColor.WHITE) Color(0xFFFAF3E4) else Color(0xFF28211B),
                        border = BorderStroke(1.5.dp, if (isTurnActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline),
                        modifier = Modifier.size(30.dp)
                    ) {
                        ChessPieceGraphic(
                            piece = Piece(color, PieceType.KING),
                            modifier = Modifier.padding(3.dp),
                            showShadow = false
                        )
                    }
                    if (isTurnActive) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(GradeBestColor)
                        )
                    }
                }
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = name,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = if (isTurnActive) FontWeight.Bold else FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (isCheck) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.errorContainer
                            ) {
                                Text(
                                    text = stringResource(R.string.in_check),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    if (captured.isNotEmpty() || materialDiff > 0) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            captured.take(8).forEach { pt ->
                                ChessPieceGraphic(
                                    piece = Piece(color.opposite, pt),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            if (materialDiff > 0) {
                                Text(
                                    text = "+$materialDiff".toPersianDigits(),
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(start = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (isThinking) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CircularProgressIndicator(
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = stringResource(R.string.engine_thinking),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun EvaluationBar(evalWhiteCp: Int) {
    val clamped = evalWhiteCp.coerceIn(-900, 900)
    val targetFraction = (0.5f + clamped / 1800f).coerceIn(0.06f, 0.94f)
    val whiteFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = spring(stiffness = 220f),
        label = "eval_bar"
    )
    val evalText = ChessEngine.formatEvalText(evalWhiteCp).toPersianDigits()

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(16.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF261E18))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(whiteFraction)
                    .fillMaxHeight()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFFFFFCF3), Color(0xFFE8DAC0))
                        )
                    )
            )
            // Center equilibrium tick mark
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .width(2.dp)
                    .fillMaxHeight()
                    .background(Color(0xFFC8A04E).copy(alpha = 0.8f))
            )
            Text(
                text = evalText,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = if (whiteFraction >= 0.5f) Color(0xFF261E18) else Color(0xFFFAF3E4),
                modifier = Modifier
                    .align(if (whiteFraction >= 0.5f) Alignment.CenterStart else Alignment.CenterEnd)
                    .padding(horizontal = 7.dp)
            )
        }
    }
}

@Composable
private fun MoveHistoryStrip(moves: List<MoveRecord>) {
    val scroll = rememberScrollState()
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
                .horizontalScroll(scroll)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            moves.forEach { record ->
                val badgeColor = record.grade?.let { gradeColor(it) }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, badgeColor?.copy(alpha = 0.45f) ?: MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (record.color == PieceColor.WHITE) {
                            Text(
                                text = "${record.moveNumber}.".toPersianDigits(),
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = record.san,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (record.grade != null && badgeColor != null) {
                            Text(
                                text = record.grade.symbol,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = badgeColor
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GameActionButton(
    icon: ImageVector,
    label: String,
    enabled: Boolean,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    isLoading: Boolean = false,
    onClick: () -> Unit,
    tag: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .testTag(tag)
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.primary
            )
        } else {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (enabled) tint else tint.copy(alpha = 0.35f),
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (enabled || isLoading) tint else tint.copy(alpha = 0.35f)
        )
    }
}

@Composable
private fun PromotionPickerDialog(
    promotion: PendingPromotion,
    onSelect: (PieceType) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = stringResource(R.string.promote_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf(PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT).forEach { pt ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .size(62.dp)
                                .clickable { onSelect(pt) }
                                .testTag("promo_${pt.name.lowercase()}")
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                ChessPieceGraphic(
                                    piece = Piece(promotion.color, pt),
                                    modifier = Modifier.size(40.dp)
                                )
                                Text(
                                    text = pt.persianName,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GameOverSummaryDialog(
    summary: GameSummary,
    scoringEnabled: Boolean,
    onPlayAgain: () -> Unit,
    onReviewGame: () -> Unit,
    onDismiss: () -> Unit
) {
    val accent = when (summary.result) {
        GameResultType.WIN -> GradeBestColor
        GameResultType.DRAW -> MaterialTheme.colorScheme.secondary
        GameResultType.LOSS -> GradeBlunderColor
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = accent.copy(alpha = 0.16f),
                    modifier = Modifier.size(64.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }
                Text(
                    text = summary.result.persianLabel,
                    style = MaterialTheme.typography.headlineMedium,
                    color = accent
                )
                Text(
                    text = summary.endReason,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                if (scoringEnabled) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SummaryMetricBox(
                            label = "امتیاز نهایی",
                            value = if (summary.finalScore > 0) "+${summary.finalScore}" else "${summary.finalScore}",
                            color = accent,
                            modifier = Modifier.weight(1f)
                        )
                        SummaryMetricBox(
                            label = "دقت حرکات",
                            value = "${summary.accuracyPercent}%",
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Breakdown chips
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            GradeCountRow("بهترین حرکت (★)", summary.bestMoves, GradeBestColor)
                            GradeCountRow("حرکت عالی (!)", summary.goodMoves, GradeGoodColor)
                            GradeCountRow("دقت کم (?!)", summary.inaccuracyMoves, GradeInaccuracyColor)
                            GradeCountRow("اشتباه (?)", summary.mistakeMoves, GradeMistakeColor)
                            GradeCountRow("اشتباه بزرگ (??)", summary.blunderMoves, GradeBlunderColor)
                            if (summary.missedCount > 0) {
                                GradeCountRow("فرصت از دست رفته", summary.missedCount, MaterialTheme.colorScheme.secondary)
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onReviewGame,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = Color(0xFF231602)
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("game_over_review_button")
                    ) {
                        Icon(Icons.Filled.History, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("مرور تعاملی بازی", fontWeight = FontWeight.Bold)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(stringResource(R.string.close))
                        }
                        Button(
                            onClick = onPlayAgain,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("game_over_play_again")
                        ) {
                            Text(stringResource(R.string.play_again))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryMetricBox(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = color.copy(alpha = 0.1f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.25f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value.toPersianDigits(),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = color
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun GradeCountRow(label: String, count: Int, color: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Text(text = label, style = MaterialTheme.typography.bodySmall)
        }
        Text(
            text = "$count".toPersianDigits(),
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = color
        )
    }
}

private fun gradeColor(grade: MoveGrade): Color = when (grade) {
    MoveGrade.BEST -> GradeBestColor
    MoveGrade.GOOD -> GradeGoodColor
    MoveGrade.OKAY -> GradeOkayColor
    MoveGrade.INACCURACY -> GradeInaccuracyColor
    MoveGrade.MISTAKE -> GradeMistakeColor
    MoveGrade.BLUNDER -> GradeBlunderColor
}
