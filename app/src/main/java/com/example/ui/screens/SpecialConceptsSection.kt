package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.audio.ChessSoundPlayer
import com.example.chess.ChessBoard
import com.example.chess.ChessSpecialConceptsRepository
import com.example.chess.Move
import com.example.chess.PieceType
import com.example.chess.SpecialConceptKind
import com.example.chess.SpecialConceptLesson
import com.example.chess.Square
import com.example.data.BoardTheme
import com.example.ui.BoardArrow
import com.example.ui.toPersianDigits
import com.example.ui.components.ChessBoardView
import com.example.ui.theme.GradeBestColor
import com.example.ui.theme.GradeBlunderColor
import com.example.ui.theme.GradeInaccuracyColor
import com.example.ui.theme.JetBrainsMonoFontFamily
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val ConceptGold = Color(0xFFF5B727)
private val ConceptHintBlue = Color(0xFF1E88E5)

@Composable
fun SpecialConceptsSection(
    boardTheme: BoardTheme,
    soundEnabled: Boolean,
    onAllConceptsFinished: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val concepts = remember { ChessSpecialConceptsRepository.allConcepts }
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    var selectedIdx by remember { mutableIntStateOf(0) }
    val concept = concepts[selectedIdx]

    var isChallengeMode by remember { mutableStateOf(false) }
    var solvedConcepts by remember { mutableStateOf(setOf<SpecialConceptKind>()) }
    var board by remember { mutableStateOf(ChessBoard.fromFen(concept.demoFen)) }
    var selectedSquare by remember { mutableStateOf<Square?>(null) }
    var lastMove by remember { mutableStateOf<Move?>(null) }
    var showHint by remember { mutableStateOf(false) }
    var solvedCurrent by remember { mutableStateOf(false) }
    var feedbackText by remember { mutableStateOf<String?>(null) }
    var isWarningFeedback by remember { mutableStateOf(false) }
    var isDemoPlaying by remember { mutableStateOf(false) }
    var demoJob by remember { mutableStateOf<Job?>(null) }
    var autoAdvanceJob by remember { mutableStateOf<Job?>(null) }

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

    fun reset(forChallenge: Boolean) {
        stopDemo()
        isChallengeMode = forChallenge
        board = ChessBoard.fromFen(if (forChallenge) concept.challengeFen else concept.demoFen)
        selectedSquare = null
        lastMove = null
        showHint = false
        solvedCurrent = false
        feedbackText = null
        isWarningFeedback = false
    }

    fun playDemo() {
        if (isDemoPlaying) {
            stopDemo()
            return
        }
        reset(forChallenge = false)
        isDemoPlaying = true
        demoJob = scope.launch {
            var b = ChessBoard.fromFen(concept.demoFen)
            delay(320)
            for (i in concept.demoSteps.indices) {
                val (from, to) = concept.demoSteps[i]
                val move = b.generateLegalMoves().firstOrNull {
                    it.from == from && it.to == to && (it.promotion == null || it.promotion == PieceType.QUEEN)
                } ?: continue
                b = b.applyMove(move)
                board = b
                lastMove = move
                feedbackText = concept.demoStepNotes.getOrNull(i)
                isWarningFeedback = concept.kind == SpecialConceptKind.STALEMATE
                when {
                    isCheckmateBoard(b) -> ChessSoundPlayer.playWin(soundEnabled)
                    b.isInCheck(b.turn) -> ChessSoundPlayer.playCheck(soundEnabled)
                    else -> ChessSoundPlayer.playMove(soundEnabled)
                }
                delay(1250)
            }
            isDemoPlaying = false
        }
    }

    fun tryMove(from: Square, to: Square) {
        if (!isChallengeMode || solvedCurrent || isDemoPlaying) return
        val candidate = board.generateLegalMoves().firstOrNull {
            it.from == from && it.to == to && (it.promotion == null || it.promotion == PieceType.QUEEN)
        }
        if (candidate == null) {
            selectedSquare = null
            feedbackText = concept.wrongMoveTip
            isWarningFeedback = true
            return
        }
        val next = board.applyMove(candidate)
        val success = when (concept.kind) {
            SpecialConceptKind.CHECK -> !next.isInCheck(board.turn)
            SpecialConceptKind.CHECKMATE -> isCheckmateBoard(next)
            SpecialConceptKind.CASTLING -> candidate.isCastleKingside || candidate.isCastleQueenside
            SpecialConceptKind.STALEMATE -> isCheckmateBoard(next)
            SpecialConceptKind.PROMOTION -> candidate.promotion == PieceType.QUEEN
        }
        if (success) {
            board = next
            selectedSquare = null
            lastMove = candidate
            solvedCurrent = true
            showHint = false
            feedbackText = concept.challengeSuccessText
            isWarningFeedback = false
            val updatedSolved = solvedConcepts + concept.kind
            solvedConcepts = updatedSolved
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            ChessSoundPlayer.playWin(soundEnabled)
            if (selectedIdx == concepts.lastIndex || updatedSolved.size >= concepts.size) {
                feedbackText = "${concept.challengeSuccessText} حالا بریم سراغ مسابقه!"
                cancelAutoAdvance()
                autoAdvanceJob = scope.launch {
                    delay(1250)
                    onAllConceptsFinished()
                }
            }
        } else {
            val accidentalStalemate = concept.kind == SpecialConceptKind.STALEMATE && isStalemateBoard(next)
            feedbackText = if (accidentalStalemate) {
                "وای! این حرکت بازی را «پات (مساوی)» کرد چون شاه سیاه کیش نشد! دوباره تلاش کن."
            } else {
                concept.wrongMoveTip
            }
            isWarningFeedback = true
            selectedSquare = null
            ChessSoundPlayer.playCapture(soundEnabled)
        }
    }

    LaunchedEffect(selectedIdx) {
        reset(forChallenge = false)
    }

    val legalMovesForSelection = remember(board, selectedSquare, isChallengeMode, solvedCurrent) {
        if (!isChallengeMode || solvedCurrent || selectedSquare == null) emptyList()
        else board.legalMovesFrom(selectedSquare!!)
    }

    val hintArrow = if (isChallengeMode && showHint && !solvedCurrent) {
        BoardArrow(concept.challengeHintMove.first, concept.challengeHintMove.second, isMissedHighlight = false)
    } else null

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Horizontal concept selector
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            concepts.forEachIndexed { idx, item ->
                val selected = idx == selectedIdx
                val done = item.kind in solvedConcepts
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        if (selected) 2.dp else 1.dp,
                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                    ),
                    shadowElevation = if (selected) 2.dp else 1.dp,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .height(48.dp)
                        .clickable { selectedIdx = idx }
                        .testTag("concept_chip_${item.kind.name.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = conceptIcon(item.kind),
                            contentDescription = null,
                            tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = item.persianTitle,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                        )
                        if (done) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "یادگرفته شد",
                                tint = GradeBestColor,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
            }
        }

        // Concept Hero Card
        ConceptIdentityCard(concept = concept)

        // Demo vs Challenge toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (!isChallengeMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, if (!isChallengeMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clickable { reset(forChallenge = false) }
                    .testTag("concept_mode_demo")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null,
                        tint = if (!isChallengeMode) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "نمایش مثال",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (!isChallengeMode) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isChallengeMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, if (isChallengeMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clickable { reset(forChallenge = true) }
                    .testTag("concept_mode_challenge")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = if (isChallengeMode) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (concept.kind in solvedConcepts) "امتحان کن! ✓" else "امتحان کن!",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (isChallengeMode) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // Dynamic Instruction / Feedback Banner
        val bannerBg = when {
            solvedCurrent -> GradeBestColor.copy(alpha = 0.14f)
            isWarningFeedback && feedbackText != null -> GradeInaccuracyColor.copy(alpha = 0.14f)
            isChallengeMode && showHint -> ConceptHintBlue.copy(alpha = 0.12f)
            isChallengeMode -> ConceptGold.copy(alpha = 0.16f)
            else -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
        }
        val bannerBorder = when {
            solvedCurrent -> GradeBestColor
            isWarningFeedback && feedbackText != null -> GradeBlunderColor.copy(alpha = 0.6f)
            isChallengeMode && showHint -> ConceptHintBlue.copy(alpha = 0.6f)
            isChallengeMode -> ConceptGold.copy(alpha = 0.7f)
            else -> MaterialTheme.colorScheme.outlineVariant
        }
        val bannerText = when {
            feedbackText != null -> feedbackText!!
            isChallengeMode && showHint -> concept.challengeHintText
            isChallengeMode -> concept.challengeInstruction
            else -> "دکمه‌ی «نشان بده!» را بزن تا ${concept.persianTitle} را روی صفحه ببینی!"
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
                        solvedCurrent -> Icons.Filled.CheckCircle
                        isWarningFeedback && feedbackText != null -> Icons.Filled.Warning
                        isChallengeMode && showHint -> Icons.Filled.Lightbulb
                        else -> Icons.Filled.Shield
                    },
                    contentDescription = null,
                    tint = when {
                        solvedCurrent -> GradeBestColor
                        isWarningFeedback && feedbackText != null -> GradeBlunderColor
                        isChallengeMode && showHint -> ConceptHintBlue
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

        // Interactive ChessBoard
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            ChessBoardView(
                board = board,
                isFlipped = false,
                selectedSquare = selectedSquare,
                legalMovesForSelection = legalMovesForSelection,
                lastMove = lastMove,
                boardTheme = boardTheme,
                hintArrow = hintArrow,
                onSquareClick = { sq ->
                    if (!isChallengeMode || solvedCurrent) return@ChessBoardView
                    val sel = selectedSquare
                    if (sel != null && legalMovesForSelection.any { it.to == sq }) {
                        tryMove(sel, sq)
                    } else if (board.pieceAt(sq)?.color == board.turn) {
                        selectedSquare = sq
                    } else {
                        selectedSquare = null
                    }
                },
                onDragMove = { from, to ->
                    tryMove(from, to)
                },
                modifier = Modifier.widthIn(max = 430.dp)
            )
        }

        // Action Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (isChallengeMode) {
                OutlinedButton(
                    onClick = { showHint = !showHint },
                    enabled = !solvedCurrent,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ConceptHintBlue.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("concept_hint_button")
                ) {
                    Icon(Icons.Filled.Lightbulb, contentDescription = null, tint = ConceptHintBlue, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (showHint) "مخفی کن" else "راهنما", style = MaterialTheme.typography.labelLarge)
                }
            } else {
                Button(
                    onClick = ::playDemo,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("concept_demo_button")
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isDemoPlaying) "توقف" else "نشان بده!", style = MaterialTheme.typography.labelLarge)
                }
            }
            OutlinedButton(
                onClick = { reset(forChallenge = isChallengeMode) },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(0.85f)
                    .height(48.dp)
                    .testTag("concept_reset_button")
            ) {
                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("دوباره", style = MaterialTheme.typography.labelLarge)
            }
        }

        AnimatedVisibility(visible = solvedCurrent) {
            val hasNext = selectedIdx < concepts.lastIndex
            Button(
                onClick = {
                    cancelAutoAdvance()
                    if (hasNext) {
                        selectedIdx++
                    } else {
                        onAllConceptsFinished()
                    }
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("concept_solved_next_button")
            ) {
                Text(
                    text = if (hasNext) "قانون بعدی: ${concepts[selectedIdx + 1].persianTitle}" else "بریم سراغ مسابقه‌ی مهره‌ها!",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
            }
        }

        // 3 Simple Rules Card
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "نکات طلایی ${concept.persianTitle}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                concept.keyRules.forEachIndexed { idx, rule ->
                    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.size(26.dp)) {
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

        // Golden Tip Box
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = ConceptGold.copy(alpha = 0.14f),
            border = BorderStroke(1.2.dp, ConceptGold.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(shape = RoundedCornerShape(12.dp), color = ConceptGold.copy(alpha = 0.3f), modifier = Modifier.size(40.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = Color(0xFF965E00), modifier = Modifier.size(22.dp))
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
                    Text(
                        text = concept.superPowerTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = concept.superPowerText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // RTL-correct Prev / Next buttons
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
                onClick = { if (selectedIdx > 0) selectedIdx-- },
                enabled = selectedIdx > 0,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f).height(48.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("قانون قبلی", style = MaterialTheme.typography.labelLarge)
            }
            Button(
                onClick = {
                    cancelAutoAdvance()
                    if (selectedIdx < concepts.lastIndex) {
                        selectedIdx++
                    } else {
                        onAllConceptsFinished()
                    }
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("concept_next_button")
            ) {
                Text(
                    text = if (selectedIdx < concepts.lastIndex) "قانون بعدی" else "بریم مسابقه!",
                    style = MaterialTheme.typography.labelLarge
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun ConceptIdentityCard(concept: SpecialConceptLesson) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.primaryContainer
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(listOf(MaterialTheme.colorScheme.surface, secondary.copy(alpha = 0.55f))))
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 3.dp,
                border = BorderStroke(2.dp, primary.copy(alpha = 0.25f)),
                modifier = Modifier.size(62.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = conceptIcon(concept.kind),
                        contentDescription = null,
                        tint = primary,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = concept.persianTitle,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "(${concept.englishTitle})",
                        style = MaterialTheme.typography.labelMedium,
                        fontFamily = JetBrainsMonoFontFamily,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(shape = RoundedCornerShape(10.dp), color = primary.copy(alpha = 0.12f)) {
                    Text(
                        text = concept.nickname,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Text(
                    text = concept.simpleSummary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

private fun conceptIcon(kind: SpecialConceptKind): ImageVector = when (kind) {
    SpecialConceptKind.CHECK -> Icons.Filled.Warning
    SpecialConceptKind.CHECKMATE -> Icons.Filled.EmojiEvents
    SpecialConceptKind.CASTLING -> Icons.Filled.SwapHoriz
    SpecialConceptKind.STALEMATE -> Icons.Filled.Balance
    SpecialConceptKind.PROMOTION -> Icons.Filled.TrendingUp
}

private fun isCheckmateBoard(b: ChessBoard): Boolean =
    b.isInCheck(b.turn) && b.generateLegalMoves().isEmpty()

private fun isStalemateBoard(b: ChessBoard): Boolean =
    !b.isInCheck(b.turn) && b.generateLegalMoves().isEmpty()
