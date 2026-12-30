package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.audio.ChessSoundPlayer
import com.example.chess.ChessBoard
import com.example.chess.ChessPieceGuideRepository
import com.example.chess.Piece
import com.example.chess.PieceColor
import com.example.chess.PieceType
import com.example.data.BoardTheme
import com.example.ui.components.ChessBoardView
import com.example.ui.toPersianDigits
import com.example.ui.components.ChessPieceGraphic
import com.example.ui.components.MiniMoveShapeBadge
import com.example.ui.theme.GradeBestColor
import com.example.ui.theme.GradeBlunderColor

private val QuizGold = Color(0xFFF5B727)

@Composable
fun PieceQuizSection(
    boardTheme: BoardTheme,
    soundEnabled: Boolean,
    modifier: Modifier = Modifier
) {
    val allQuestions = remember { ChessPieceGuideRepository.quizQuestions }
    val haptic = LocalHapticFeedback.current
    var quizSeed by remember { mutableIntStateOf(0) }
    val questions = remember(quizSeed) { allQuestions.shuffled(kotlin.random.Random(quizSeed + 17)) }

    var questionIndex by remember { mutableIntStateOf(0) }
    var selectedPiece by remember { mutableStateOf<PieceType?>(null) }
    var selectedTextIdx by remember { mutableStateOf<Int?>(null) }
    var score by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }

    fun restart(shuffleNew: Boolean = true) {
        if (shuffleNew) quizSeed++
        questionIndex = 0
        selectedPiece = null
        selectedTextIdx = null
        score = 0
        finished = false
    }

    if (finished) {
        val ratio = score.toFloat() / questions.size.coerceAtLeast(1)
        val badgeTitle = when {
            score == questions.size -> "قهرمان تمام‌عیار شطرنج!"
            ratio >= 0.78f -> "آفرین! خیلی حرفه‌ای یاد گرفتی!"
            ratio >= 0.50f -> "خوب بود! یک دور دیگه تمرین کن!"
            else -> "شروع عالی! هر بار بهتر می‌شی!"
        }
        val starCount = (ratio * 5f).toInt().coerceIn(1, 5)
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.5.dp, QuizGold.copy(alpha = 0.7f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            modifier = modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = QuizGold.copy(alpha = 0.2f),
                    modifier = Modifier.size(72.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = null,
                            tint = Color(0xFFC27B00),
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }
                Text(
                    text = badgeTitle,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(5) { i ->
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = if (i < starCount) QuizGold else MaterialTheme.colorScheme.outlineVariant,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
                Text(
                    text = "امتیاز تو: $score از ${questions.size}".toPersianDigits(),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { restart(shuffleNew = true) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("piece_quiz_restart_button")
                    ) {
                        Icon(Icons.Filled.Shuffle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ترتیب جدید!", style = MaterialTheme.typography.labelLarge)
                    }
                    OutlinedButton(
                        onClick = { restart(shuffleNew = false) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("دوباره", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
        return
    }

    val question = questions[questionIndex]
    val isTextMode = question.textOptions.isNotEmpty()
    val isAnswered = if (isTextMode) selectedTextIdx != null else selectedPiece != null
    val isCorrect = if (isTextMode) {
        selectedTextIdx == question.correctTextIndex
    } else {
        selectedPiece == question.correctType
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Progress Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "سؤال ${questionIndex + 1} از ${questions.size}".toPersianDigits(),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = question.categoryLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = QuizGold.copy(alpha = 0.2f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Filled.Star, contentDescription = null, tint = Color(0xFFB57200), modifier = Modifier.size(15.dp))
                    Text(
                        text = "$score امتیاز".toPersianDigits(),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
        LinearProgressIndicator(
            progress = { (questionIndex + 1).toFloat() / questions.size },
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(4.dp))
        )

        // Prompt Card (with shape badge OR live chessboard snippet!)
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (question.boardFen != null) {
                    val board = remember(question.boardFen) { ChessBoard.fromFen(question.boardFen) }
                    ChessBoardView(
                        board = board,
                        isFlipped = false,
                        selectedSquare = question.focusSquare,
                        legalMovesForSelection = emptyList(),
                        lastMove = null,
                        boardTheme = boardTheme,
                        onSquareClick = {},
                        onDragMove = null,
                        modifier = Modifier.widthIn(max = 260.dp)
                    )
                } else if (question.shapeKind != null) {
                    MiniMoveShapeBadge(
                        shapeKind = question.shapeKind,
                        accentColor = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(88.dp)
                    )
                }
                Text(
                    text = question.prompt,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Options: either 2x2 Visual Piece Cards OR clean Text Option Cards
        if (isTextMode) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                question.textOptions.forEachIndexed { idx, label ->
                    val isThisSelected = selectedTextIdx == idx
                    val isThisCorrect = idx == question.correctTextIndex
                    val bgColor = when {
                        !isAnswered -> MaterialTheme.colorScheme.surface
                        isThisCorrect -> GradeBestColor.copy(alpha = 0.16f)
                        isThisSelected -> GradeBlunderColor.copy(alpha = 0.14f)
                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                    }
                    val borderColor = when {
                        !isAnswered -> MaterialTheme.colorScheme.outlineVariant
                        isThisCorrect -> GradeBestColor
                        isThisSelected -> GradeBlunderColor
                        else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = bgColor,
                        border = BorderStroke(if (isAnswered && (isThisCorrect || isThisSelected)) 2.dp else 1.dp, borderColor),
                        shadowElevation = if (!isAnswered) 1.dp else 0.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = !isAnswered) {
                                selectedTextIdx = idx
                                if (idx == question.correctTextIndex) {
                                    score++
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    ChessSoundPlayer.playWin(soundEnabled)
                                } else {
                                    ChessSoundPlayer.playCapture(soundEnabled)
                                }
                            }
                            .testTag("piece_quiz_text_option_$idx")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = if (isAnswered && isThisCorrect) GradeBestColor else MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(28.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "${idx + 1}".toPersianDigits(),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isAnswered && isThisCorrect) Color.White else MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            if (isAnswered && isThisCorrect) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = GradeBestColor, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }
        } else {
            val rows = question.options.chunked(2)
            rows.forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    pair.forEach { optionType ->
                        val optionLesson = ChessPieceGuideRepository.guideFor(optionType)
                        val isThisSelected = selectedPiece == optionType
                        val isThisCorrect = optionType == question.correctType
                        val bgColor = when {
                            !isAnswered -> MaterialTheme.colorScheme.surface
                            isThisCorrect -> GradeBestColor.copy(alpha = 0.16f)
                            isThisSelected -> GradeBlunderColor.copy(alpha = 0.14f)
                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                        }
                        val borderColor = when {
                            !isAnswered -> MaterialTheme.colorScheme.outlineVariant
                            isThisCorrect -> GradeBestColor
                            isThisSelected -> GradeBlunderColor
                            else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        }
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = bgColor,
                            border = BorderStroke(if (isAnswered && (isThisCorrect || isThisSelected)) 2.dp else 1.dp, borderColor),
                            shadowElevation = if (!isAnswered) 2.dp else 0.dp,
                            modifier = Modifier
                                .weight(1f)
                                .clickable(enabled = !isAnswered) {
                                    selectedPiece = optionType
                                    if (optionType == question.correctType) {
                                        score++
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        ChessSoundPlayer.playWin(soundEnabled)
                                    } else {
                                        ChessSoundPlayer.playCapture(soundEnabled)
                                    }
                                }
                                .testTag("piece_quiz_option_${optionType.name.lowercase()}")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 14.dp, horizontal = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                ChessPieceGraphic(
                                    piece = Piece(PieceColor.WHITE, optionType),
                                    modifier = Modifier.size(50.dp)
                                )
                                Text(
                                    text = optionLesson.persianName,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        // Instant Explanation & Next Button
        AnimatedVisibility(visible = isAnswered) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = (if (isCorrect) GradeBestColor else GradeBlunderColor).copy(alpha = 0.14f),
                    border = BorderStroke(1.2.dp, if (isCorrect) GradeBestColor else GradeBlunderColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (isCorrect) Icons.Filled.CheckCircle else Icons.Filled.ErrorOutline,
                            contentDescription = null,
                            tint = if (isCorrect) GradeBestColor else GradeBlunderColor,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = if (isCorrect) "درست گفتی! ${question.explanation}" else "این بار نشد! ${question.explanation}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Button(
                    onClick = {
                        if (questionIndex < questions.lastIndex) {
                            questionIndex++
                            selectedPiece = null
                            selectedTextIdx = null
                        } else {
                            finished = true
                            ChessSoundPlayer.playWin(soundEnabled)
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("piece_quiz_next_button")
                ) {
                    Text(
                        text = if (questionIndex < questions.lastIndex) "سؤال بعدی" else "دیدن امتیاز من",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}
