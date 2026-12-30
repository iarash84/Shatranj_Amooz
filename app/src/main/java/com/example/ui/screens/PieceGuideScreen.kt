package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.audio.ChessSoundPlayer
import com.example.chess.ChessBoard
import com.example.chess.ChessPieceGuideRepository
import com.example.chess.Move
import com.example.chess.Piece
import com.example.chess.PieceColor
import com.example.chess.PieceMovementLesson
import com.example.chess.PieceType
import com.example.chess.Square
import com.example.data.BoardTheme
import com.example.ui.components.ChessBoardView
import com.example.ui.toPersianDigits
import com.example.ui.components.ChessPieceGraphic
import com.example.ui.components.MiniMoveShapeBadge
import com.example.ui.components.PieceMovementBoard
import com.example.ui.theme.GradeBestColor
import com.example.ui.theme.JetBrainsMonoFontFamily
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs

private val LegendGreen = Color(0xFF1F9D68)
private val LegendRed = Color(0xFFD94A3D)
private val LegendGold = Color(0xFFF5B727)
private val LegendHintBlue = Color(0xFF1E88E5)

private enum class GuideTab { EXPLORE, CHALLENGE, CONCEPTS, QUIZ }
private enum class ExploreFilter(val label: String) {
    ALL("همه"),
    STRAIGHT("صاف (+)"),
    DIAGONAL("کج (×)"),
    PAWN_MOVE("حرکت مستقیم"),
    PAWN_CAPTURE("زدن کج")
}

@Composable
fun PieceGuideScreen(
    boardTheme: BoardTheme,
    soundEnabled: Boolean,
    completedPieces: Set<PieceType>,
    onPieceChallengeCompleted: (PieceType) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val lessons = ChessPieceGuideRepository.allPieces
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    var selectedIndex by remember { mutableIntStateOf(0) }
    val lesson = lessons[selectedIndex]
    val carouselState = rememberLazyListState()

    var activeTab by remember { mutableStateOf(GuideTab.EXPLORE) }
    var exploreFilter by remember { mutableStateOf(ExploreFilter.ALL) }
    var currentBoard by remember { mutableStateOf(ChessBoard.fromFen(lesson.demoFen)) }
    var focusSquare by remember { mutableStateOf(lesson.demoFocusSquare) }
    var lastMove by remember { mutableStateOf<Move?>(null) }
    var challengeSolved by remember { mutableStateOf(false) }
    var showChallengeHint by remember { mutableStateOf(false) }
    var wrongTapSquare by remember { mutableStateOf<Square?>(null) }
    var coachFeedback by remember { mutableStateOf<String?>(null) }
    var isDemoPlaying by remember { mutableStateOf(false) }
    var demoJob by remember { mutableStateOf<Job?>(null) }
    var autoAdvanceJob by remember { mutableStateOf<Job?>(null) }
    var showSetupBoard by remember { mutableStateOf(false) }
    var selectedSetupPiece by remember { mutableStateOf<Piece?>(null) }
    val setupBoard = remember { ChessBoard.startPosition() }

    val scrollState = rememberScrollState()
    val isChallengeMode = activeTab == GuideTab.CHALLENGE

    fun cancelAutoAdvance() {
        autoAdvanceJob?.cancel()
        autoAdvanceJob = null
    }

    fun stopDemo() {
        cancelAutoAdvance()
        demoJob?.cancel()
        demoJob = null
        isDemoPlaying = false
    }

    fun resetBoard(forChallenge: Boolean) {
        stopDemo()
        val startFen = if (forChallenge) lesson.challengeFen else lesson.demoFen
        val startSq = if (forChallenge) lesson.challengeStartSquare else lesson.demoFocusSquare
        currentBoard = ChessBoard.fromFen(startFen)
        focusSquare = startSq
        lastMove = null
        challengeSolved = false
        showChallengeHint = false
        wrongTapSquare = null
        coachFeedback = null
        exploreFilter = ExploreFilter.ALL
    }

    fun goToChallengeStart() {
        stopDemo()
        activeTab = GuideTab.CHALLENGE
        if (selectedIndex == 0) {
            resetBoard(forChallenge = true)
        } else {
            selectedIndex = 0
        }
    }

    fun goToConcepts() {
        stopDemo()
        activeTab = GuideTab.CONCEPTS
    }

    fun goToQuiz() {
        stopDemo()
        activeTab = GuideTab.QUIZ
    }

    fun playAutoDemo() {
        if (isDemoPlaying) {
            stopDemo()
            return
        }
        resetBoard(forChallenge = false)
        isDemoPlaying = true
        coachFeedback = "نگاه کن! الان ${lesson.persianName} حرکت خودش را نشان می‌دهد..."
        demoJob = scope.launch {
            var boardNow = ChessBoard.fromFen(lesson.demoFen)
            var sqNow = lesson.demoFocusSquare
            delay(300)
            for (target in lesson.demoTourSquares) {
                val mv = boardNow.legalMovesFrom(sqNow).firstOrNull { it.to == target } ?: continue
                val wasCapture = boardNow.pieceAt(target) != null
                boardNow = keepWhiteTurn(boardNow.applyMove(mv))
                currentBoard = boardNow
                focusSquare = target
                lastMove = mv
                if (wasCapture) ChessSoundPlayer.playCapture(soundEnabled) else ChessSoundPlayer.playMove(soundEnabled)
                delay(880)
                sqNow = target
            }
            isDemoPlaying = false
            if (selectedIndex == lessons.lastIndex) {
                coachFeedback = "آفرین! بخش حرکت تمام شد؛ حالا بریم سراغ تمرین عملی!"
                cancelAutoAdvance()
                autoAdvanceJob = scope.launch {
                    delay(1150)
                    goToChallengeStart()
                }
            } else {
                coachFeedback = "حالا نوبت توئه! خودت مهره را لمس کن یا بکش."
            }
        }
    }

    LaunchedEffect(activeTab) {
        scrollState.animateScrollTo(0)
    }

    LaunchedEffect(selectedIndex) {
        carouselState.animateScrollToItem(selectedIndex)
        if (activeTab == GuideTab.EXPLORE || activeTab == GuideTab.CHALLENGE) {
            resetBoard(forChallenge = activeTab == GuideTab.CHALLENGE)
        }
    }

    LaunchedEffect(wrongTapSquare) {
        if (wrongTapSquare != null) {
            delay(650)
            wrongTapSquare = null
        }
    }

    val rawLegalMoves = remember(currentBoard, focusSquare) {
        currentBoard.legalMovesFrom(focusSquare)
    }

    val visibleLegalMoves = remember(rawLegalMoves, exploreFilter, activeTab, currentBoard) {
        if (activeTab != GuideTab.EXPLORE) {
            rawLegalMoves
        } else {
            when (exploreFilter) {
                ExploreFilter.ALL -> rawLegalMoves
                ExploreFilter.STRAIGHT -> rawLegalMoves.filter { it.from.row == it.to.row || it.from.col == it.to.col }
                ExploreFilter.DIAGONAL -> rawLegalMoves.filter { abs(it.from.row - it.to.row) == abs(it.from.col - it.to.col) }
                ExploreFilter.PAWN_MOVE -> rawLegalMoves.filter { it.from.col == it.to.col }
                ExploreFilter.PAWN_CAPTURE -> rawLegalMoves.filter { it.from.col != it.to.col }
            }
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Header with RTL-correct ArrowBack (-> points RIGHT in RTL)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = {
                            stopDemo()
                            onBack()
                        },
                        modifier = Modifier.testTag("piece_guide_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "بازگشت",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    Column {
                        Text(
                            text = "مدرسه مهره‌ها",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "لمس کن، بکش و حرکت هر مهره را یاد بگیر",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = LegendGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${completedPieces.size} از ${lessons.size}".toPersianDigits(),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            // 6-Star Visual Mastery Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                lessons.forEachIndexed { idx, item ->
                    val done = item.pieceType in completedPieces
                    val isSelected = idx == selectedIndex && (activeTab == GuideTab.EXPLORE || activeTab == GuideTab.CHALLENGE)
                    val barColor by animateColorAsState(
                        targetValue = when {
                            done -> LegendGold
                            isSelected -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.outlineVariant
                        },
                        animationSpec = tween(220),
                        label = "star_step_color"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(barColor)
                    )
                }
            }

            // 4-Mode Interactive Switch: Explore / Challenge / Special Rules / Quiz
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                GuideModeButton(
                    label = "حرکت",
                    icon = Icons.Filled.TouchApp,
                    selected = activeTab == GuideTab.EXPLORE,
                    onClick = {
                        activeTab = GuideTab.EXPLORE
                        resetBoard(forChallenge = false)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("piece_guide_mode_explore")
                )
                GuideModeButton(
                    label = if (lesson.pieceType in completedPieces) "تمرین ✓" else "تمرین",
                    icon = Icons.Filled.Star,
                    selected = activeTab == GuideTab.CHALLENGE,
                    onClick = {
                        activeTab = GuideTab.CHALLENGE
                        resetBoard(forChallenge = true)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("piece_guide_mode_challenge")
                )
                GuideModeButton(
                    label = "قوانین",
                    icon = Icons.Filled.MenuBook,
                    selected = activeTab == GuideTab.CONCEPTS,
                    onClick = {
                        stopDemo()
                        activeTab = GuideTab.CONCEPTS
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("piece_guide_mode_concepts")
                )
                GuideModeButton(
                    label = "مسابقه",
                    icon = Icons.Filled.Quiz,
                    selected = activeTab == GuideTab.QUIZ,
                    onClick = {
                        stopDemo()
                        activeTab = GuideTab.QUIZ
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("piece_guide_mode_quiz")
                )
            }

            if (activeTab == GuideTab.QUIZ) {
                PieceQuizSection(
                    boardTheme = boardTheme,
                    soundEnabled = soundEnabled
                )
            } else if (activeTab == GuideTab.CONCEPTS) {
                SpecialConceptsSection(
                    boardTheme = boardTheme,
                    soundEnabled = soundEnabled,
                    onAllConceptsFinished = { goToQuiz() }
                )
            } else {
                // Auto-Scrolling 6-Piece Carousel
                LazyRow(
                    state = carouselState,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    itemsIndexed(lessons) { idx, item ->
                        PieceSelectorTile(
                            lesson = item,
                            selected = idx == selectedIndex,
                            completed = item.pieceType in completedPieces,
                            onClick = {
                                stopDemo()
                                selectedIndex = idx
                            }
                        )
                    }
                }

                // Piece Identity Hero Card
                PieceIdentityCard(lesson = lesson)

                // Interactive Filter Chips for Queen & Pawn in Explore Mode
                if (activeTab == GuideTab.EXPLORE && (lesson.pieceType == PieceType.QUEEN || lesson.pieceType == PieceType.PAWN)) {
                    val filters = if (lesson.pieceType == PieceType.QUEEN) {
                        listOf(ExploreFilter.ALL, ExploreFilter.STRAIGHT, ExploreFilter.DIAGONAL)
                    } else {
                        listOf(ExploreFilter.ALL, ExploreFilter.PAWN_MOVE, ExploreFilter.PAWN_CAPTURE)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        filters.forEach { f ->
                            val isSel = exploreFilter == f
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSel) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    if (isSel) 1.5.dp else 1.dp,
                                    if (isSel) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .height(48.dp)
                                    .clickable { exploreFilter = f }
                                    .testTag("explore_filter_${f.name.lowercase()}")
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 14.dp)
                                ) {
                                    Text(
                                        text = f.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSel) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }

                // Dynamic Instruction / Coach Feedback Banner
                val bannerBg = when {
                    isChallengeMode && challengeSolved -> GradeBestColor.copy(alpha = 0.14f)
                    coachFeedback != null && wrongTapSquare != null -> LegendRed.copy(alpha = 0.13f)
                    isChallengeMode && showChallengeHint -> LegendHintBlue.copy(alpha = 0.12f)
                    isChallengeMode -> LegendGold.copy(alpha = 0.16f)
                    else -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f)
                }
                val bannerBorder = when {
                    isChallengeMode && challengeSolved -> GradeBestColor
                    coachFeedback != null && wrongTapSquare != null -> LegendRed.copy(alpha = 0.65f)
                    isChallengeMode && showChallengeHint -> LegendHintBlue.copy(alpha = 0.6f)
                    isChallengeMode -> LegendGold.copy(alpha = 0.75f)
                    else -> MaterialTheme.colorScheme.outlineVariant
                }
                val bannerText = when {
                    isChallengeMode && challengeSolved -> coachFeedback ?: lesson.challengeSuccessText
                    coachFeedback != null -> coachFeedback!!
                    isChallengeMode && showChallengeHint -> lesson.challengeHintText
                    isChallengeMode -> lesson.challengeInstruction
                    else -> "روی خانه‌های نقطه‌دار بزن یا ${lesson.persianName} را بکش و حرکت بده!"
                }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = bannerBg,
                    border = BorderStroke(1.2.dp, bannerBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = when {
                                isChallengeMode && challengeSolved -> Icons.Filled.CheckCircle
                                isChallengeMode && showChallengeHint -> Icons.Filled.Lightbulb
                                isChallengeMode -> Icons.Filled.Star
                                else -> Icons.Filled.TouchApp
                            },
                            contentDescription = null,
                            tint = when {
                                isChallengeMode && challengeSolved -> GradeBestColor
                                coachFeedback != null && wrongTapSquare != null -> LegendRed
                                isChallengeMode && showChallengeHint -> LegendHintBlue
                                isChallengeMode -> Color(0xFFC27B00)
                                else -> MaterialTheme.colorScheme.primary
                            },
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = bannerText,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Interactive Visual Movement Board (Tap OR Drag!)
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    PieceMovementBoard(
                        board = currentBoard,
                        focusSquare = focusSquare,
                        legalMoves = visibleLegalMoves,
                        shapeKind = lesson.shapeKind,
                        boardTheme = boardTheme,
                        isChallengeMode = isChallengeMode,
                        challengeTargetSquare = if (isChallengeMode) lesson.challengeTargetSquare else null,
                        challengeSolved = challengeSolved,
                        showChallengeHint = showChallengeHint,
                        lastMove = lastMove,
                        wrongTapSquare = wrongTapSquare,
                        onSquareTap = { tapped ->
                            if (isDemoPlaying) return@PieceMovementBoard
                            if (isChallengeMode) {
                                if (challengeSolved) return@PieceMovementBoard
                                val matched = rawLegalMoves.firstOrNull { it.to == tapped }
                                if (matched != null && tapped == lesson.challengeTargetSquare) {
                                    val next = currentBoard.applyMove(matched)
                                    currentBoard = keepWhiteTurn(next)
                                    focusSquare = tapped
                                    lastMove = matched
                                    challengeSolved = true
                                    showChallengeHint = false
                                    wrongTapSquare = null
                                    coachFeedback = null
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    ChessSoundPlayer.playWin(soundEnabled)
                                    val allDone = (completedPieces + lesson.pieceType).size >= lessons.size
                                    onPieceChallengeCompleted(lesson.pieceType)
                                    if (selectedIndex == lessons.lastIndex || allDone) {
                                        coachFeedback = "${lesson.challengeSuccessText} حالا بریم سراغ قوانین ویژه!"
                                        cancelAutoAdvance()
                                        autoAdvanceJob = scope.launch {
                                            delay(1250)
                                            goToConcepts()
                                        }
                                    }
                                } else if (tapped != focusSquare) {
                                    wrongTapSquare = tapped
                                    coachFeedback = lesson.wrongMoveTip
                                    ChessSoundPlayer.playCapture(soundEnabled)
                                }
                            } else {
                                val matched = visibleLegalMoves.firstOrNull { it.to == tapped }
                                if (matched != null) {
                                    val wasCapture = currentBoard.pieceAt(tapped) != null
                                    val next = currentBoard.applyMove(matched)
                                    currentBoard = keepWhiteTurn(next)
                                    focusSquare = tapped
                                    lastMove = matched
                                    wrongTapSquare = null
                                    coachFeedback = if (wasCapture) {
                                        "آفرین! ${lesson.persianName} مهره‌ی سیاه را گرفت!"
                                    } else {
                                        "عالی! دوباره روی یک خانه نقطه‌دار بزن یا مهره را بکش."
                                    }
                                    if (wasCapture) {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        ChessSoundPlayer.playCapture(soundEnabled)
                                    } else {
                                        ChessSoundPlayer.playMove(soundEnabled)
                                    }
                                } else if (tapped != focusSquare) {
                                    wrongTapSquare = tapped
                                    coachFeedback = lesson.wrongMoveTip
                                }
                            }
                        },
                        modifier = Modifier.widthIn(max = 430.dp)
                    )
                }

                // Action Bar: Demo/Hint + Reset + Legend
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isChallengeMode) {
                        OutlinedButton(
                            onClick = { showChallengeHint = !showChallengeHint },
                            enabled = !challengeSolved,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, LegendHintBlue.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("piece_guide_hint_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Lightbulb,
                                contentDescription = "راهنما",
                                tint = LegendHintBlue,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (showChallengeHint) "مخفی کن" else "راهنما", style = MaterialTheme.typography.labelLarge)
                        }
                    } else {
                        Button(
                            onClick = ::playAutoDemo,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("piece_guide_demo_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = "نمایش حرکت",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isDemoPlaying) "توقف" else "نشان بده!",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = { resetBoard(forChallenge = isChallengeMode) },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .weight(0.85f)
                            .height(48.dp)
                            .testTag("piece_guide_reset_button")
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = "شروع دوباره", modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("دوباره", style = MaterialTheme.typography.labelLarge)
                    }
                }

                // Compact Color Legend Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isChallengeMode) {
                        LegendPill(color = LegendGold, label = "ستاره‌ی هدف")
                        LegendPill(color = LegendHintBlue, label = "مسیر راهنما")
                    } else {
                        LegendPill(color = LegendGreen, label = "حرکت مجاز")
                        LegendPill(color = LegendRed, label = "زدن مهره")
                        if (lesson.pieceType == PieceType.KNIGHT) {
                            LegendPill(color = LegendGold, label = "پرش L")
                        }
                    }
                }

                // Challenge Completed CTA
                AnimatedVisibility(visible = isChallengeMode && challengeSolved) {
                    val hasNext = selectedIndex < lessons.lastIndex
                    Button(
                        onClick = {
                            cancelAutoAdvance()
                            if (hasNext) {
                                selectedIndex++
                            } else {
                                goToConcepts()
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("piece_guide_solved_next_button")
                    ) {
                        Text(
                            text = if (hasNext) "مهره‌ی بعدی: ${lessons[selectedIndex + 1].persianName}!" else "بریم سراغ قوانین ویژه!",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }

                // 3 Simple Kid-Friendly Rules Card
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "قانون‌های ساده ${lesson.persianName}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        lesson.keyRules.forEachIndexed { idx, rule ->
                            Row(
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.size(26.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "${idx + 1}".toPersianDigits(),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                }
                                Text(
                                    text = rule,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                // Super Power Fun Fact Box
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = LegendGold.copy(alpha = 0.14f),
                    border = BorderStroke(1.2.dp, LegendGold.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = LegendGold.copy(alpha = 0.3f),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = Color(0xFF965E00),
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Column(
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = lesson.superPowerTitle,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = lesson.superPowerText,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // Interactive Starting Setup Helper Card (tap any piece to inspect!)
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showSetupBoard = !showSetupBoard }
                                .padding(vertical = 4.dp)
                                .testTag("piece_guide_setup_toggle"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.GridView,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "چطوری مهره‌ها را اول بازی بچینیم؟",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Icon(
                                imageVector = if (showSetupBoard) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        AnimatedVisibility(
                            visible = showSetupBoard,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "روی هر مهره بزن تا اسمش را ببینی!",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                ChessBoardView(
                                    board = setupBoard,
                                    isFlipped = false,
                                    selectedSquare = null,
                                    legalMovesForSelection = emptyList(),
                                    lastMove = null,
                                    boardTheme = boardTheme,
                                    hintArrow = null,
                                    hintSquare = null,
                                    onSquareClick = { sq ->
                                        val tappedPiece = setupBoard.pieceAt(sq)
                                        if (tappedPiece != null) {
                                            selectedSetupPiece = tappedPiece
                                            ChessSoundPlayer.playMove(soundEnabled)
                                        }
                                    },
                                    onDragMove = null,
                                    modifier = Modifier.widthIn(max = 340.dp)
                                )
                                AnimatedVisibility(visible = selectedSetupPiece != null) {
                                    val sp = selectedSetupPiece
                                    if (sp != null) {
                                        val spLesson = ChessPieceGuideRepository.guideFor(sp.type)
                                        val idx = lessons.indexOfFirst { it.pieceType == sp.type }
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = MaterialTheme.colorScheme.primaryContainer,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    ChessPieceGraphic(piece = sp, modifier = Modifier.size(32.dp))
                                                    Column {
                                                        Text(
                                                            text = "${spLesson.persianName} (${spLesson.countPerPlayer})".toPersianDigits(),
                                                            style = MaterialTheme.typography.labelLarge,
                                                            fontWeight = FontWeight.Bold,
                                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                                        )
                                                        Text(
                                                            text = spLesson.shapeLabel,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                                                        )
                                                    }
                                                }
                                                if (idx >= 0) {
                                                    OutlinedButton(
                                                        onClick = { selectedIndex = idx },
                                                        shape = RoundedCornerShape(10.dp),
                                                        modifier = Modifier.height(48.dp)
                                                    ) {
                                                        Text("آموزش", style = MaterialTheme.typography.labelMedium)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("• گوشه‌ی سمت راستِ هر بازیکن همیشه «روشن» است.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                                    Text("• وزیر سفید روی خانه‌ی روشن و وزیر سیاه روی خانه‌ی تیره می‌نشیند!", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                                    Text("• دو رخ در گوشه‌ها، بعد اسب‌ها، بعد فیل‌ها و جلو همه‌ی آن‌ها ۸ سرباز!", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                                }
                            }
                        }
                    }
                }

                // Bottom Prev / Next Piece Controls (RTL-correct: Prev points RIGHT -> ArrowBack, Next points LEFT -> ArrowForward)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { if (selectedIndex > 0) selectedIndex-- },
                        enabled = selectedIndex > 0,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("piece_guide_prev_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("مهره‌ی قبلی", style = MaterialTheme.typography.labelLarge)
                    }
                    Button(
                        onClick = {
                            cancelAutoAdvance()
                            if (selectedIndex < lessons.lastIndex) {
                                selectedIndex++
                            } else if (activeTab == GuideTab.EXPLORE) {
                                goToChallengeStart()
                            } else {
                                goToConcepts()
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("piece_guide_next_button")
                    ) {
                        Text(
                            text = when {
                                selectedIndex < lessons.lastIndex -> "مهره‌ی بعدی"
                                activeTab == GuideTab.EXPLORE -> "بریم تمرین!"
                                else -> "بریم قوانین!"
                            },
                            style = MaterialTheme.typography.labelLarge
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun PieceSelectorTile(
    lesson: PieceMovementLesson,
    selected: Boolean,
    completed: Boolean,
    onClick: () -> Unit
) {
    val bgColor = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
    val borderColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = bgColor,
        shadowElevation = if (selected) 3.dp else 1.dp,
        border = BorderStroke(if (selected) 2.dp else 1.dp, borderColor),
        modifier = Modifier
            .width(84.dp)
            .clickable(onClick = onClick)
            .testTag("piece_tile_${lesson.pieceType.name.lowercase()}")
    ) {
        Box(modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp)) {
            if (completed) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = "یادگرفته شد",
                    tint = GradeBestColor,
                    modifier = Modifier
                        .size(16.dp)
                        .align(Alignment.TopEnd)
                )
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                ChessPieceGraphic(
                    piece = Piece(PieceColor.WHITE, lesson.pieceType),
                    modifier = Modifier.size(36.dp)
                )
                MiniMoveShapeBadge(
                    shapeKind = lesson.shapeKind,
                    accentColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(28.dp)
                )
                Text(
                    text = lesson.persianName,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun PieceIdentityCard(lesson: PieceMovementLesson) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.primaryContainer
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            MaterialTheme.colorScheme.surface,
                            secondary.copy(alpha = 0.55f)
                        )
                    )
                )
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 3.dp,
                    border = BorderStroke(2.dp, primary.copy(alpha = 0.25f)),
                    modifier = Modifier.size(72.dp)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(8.dp)) {
                        ChessPieceGraphic(
                            piece = Piece(PieceColor.WHITE, lesson.pieceType),
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = lesson.persianName,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "(${lesson.englishName})",
                            style = MaterialTheme.typography.labelMedium,
                            fontFamily = JetBrainsMonoFontFamily,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = primary.copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = lesson.nickname,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = primary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Text(
                        text = lesson.simpleSummary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PieceStatBadge(label = "شکل: ${lesson.shapeLabel}", modifier = Modifier.weight(1.6f))
                PieceStatBadge(label = lesson.countPerPlayer, modifier = Modifier.weight(0.7f))
                PieceStatBadge(label = lesson.valueText, modifier = Modifier.weight(0.9f))
            }
        }
    }
}

@Composable
private fun PieceStatBadge(label: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
        modifier = modifier
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp)
        )
    }
}

@Composable
private fun GuideModeButton(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = if (selected) 2.dp else 0.dp,
        modifier = modifier
            .height(48.dp)
            .clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun LegendPill(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(11.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun keepWhiteTurn(board: ChessBoard): ChessBoard {
    val parts = board.toFen().split(" ").toMutableList()
    if (parts.size >= 2) parts[1] = "w"
    if (parts.size >= 4) parts[3] = "-"
    return ChessBoard.fromFen(parts.joinToString(" "))
}
