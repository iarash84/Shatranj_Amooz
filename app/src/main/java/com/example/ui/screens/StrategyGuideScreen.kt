package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.audio.ChessSoundPlayer
import com.example.chess.ChessBoard
import com.example.chess.ChessStrategyRepository
import com.example.chess.Move
import com.example.chess.PieceType
import com.example.chess.Square
import com.example.chess.StrategyLesson
import com.example.chess.StrategyTier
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

private val StrategyGold = Color(0xFFF5B727)
private val StrategyHintBlue = Color(0xFF1E88E5)

@Composable
fun StrategyGuideScreen(
    boardTheme: BoardTheme,
    soundEnabled: Boolean,
    completedLessonIds: Set<String>,
    onLessonCompleted: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val allLessons = ChessStrategyRepository.allLessons
    var selectedTier by remember { mutableStateOf(StrategyTier.BEGINNER) }
    var activeLesson by remember { mutableStateOf<StrategyLesson?>(null) }

    val active = activeLesson
    if (active != null) {
        BackHandler { activeLesson = null }
        val activeIndex = allLessons.indexOfFirst { it.id == active.id }
        ActiveStrategyLessonView(
            lesson = active,
            boardTheme = boardTheme,
            soundEnabled = soundEnabled,
            isCompleted = active.id in completedLessonIds,
            hasPrev = activeIndex > 0,
            hasNext = activeIndex in 0 until allLessons.lastIndex,
            onPrevLesson = { if (activeIndex > 0) activeLesson = allLessons[activeIndex - 1] },
            onNextLesson = { if (activeIndex < allLessons.lastIndex) activeLesson = allLessons[activeIndex + 1] },
            onLessonCompleted = { onLessonCompleted(active.id) },
            onBack = { activeLesson = null },
            modifier = modifier
        )
        return
    }

    BackHandler(onBack = onBack)
    val totalCount = allLessons.size
    val completedCount = completedLessonIds.count { id -> allLessons.any { it.id == id } }
    val tierLessons = remember(selectedTier) { ChessStrategyRepository.lessonsFor(selectedTier) }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header with RTL-correct ArrowBack
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("strategy_back_button")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "بازگشت",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    Column {
                        Text(
                            text = "مدرسه استراتژی",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "از اصول مبتدی تا تفکر راهبردی استادان",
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
                        Icon(Icons.Filled.Star, contentDescription = null, tint = StrategyGold, modifier = Modifier.size(16.dp))
                        Text(
                            text = "$completedCount از $totalCount".toPersianDigits(),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            // Overall Progress Bar Card
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    MaterialTheme.colorScheme.surface,
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                )
                            )
                        )
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Psychology,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "مسیر یادگیری استراتژی",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        LinearProgressIndicator(
                            progress = { if (totalCount > 0) completedCount.toFloat() / totalCount else 0f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                        Text(
                            text = (if (completedCount == totalCount) "تبریک! همه‌ی اصول استراتژی را کامل کردی!" else "$completedCount درس از $totalCount تکمیل شده").toPersianDigits(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // 3 Progressive Tier Selector Tabs
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StrategyTier.entries.forEach { tier ->
                    val selected = tier == selectedTier
                    val tierList = ChessStrategyRepository.lessonsFor(tier)
                    val tierDone = tierList.count { it.id in completedLessonIds }
                    val accent = tierAccentColor(tier)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) accent else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            if (selected) 1.5.dp else 1.dp,
                            if (selected) accent else MaterialTheme.colorScheme.outlineVariant
                        ),
                        shadowElevation = if (selected) 2.dp else 0.dp,
                        modifier = Modifier
                            .weight(1f)
                            .height(62.dp)
                            .clickable { selectedTier = tier }
                            .testTag("strategy_tier_${tier.id}")
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 6.dp)
                        ) {
                            Text(
                                text = tier.persianLabel,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "$tierDone از ${tierList.size}".toPersianDigits(),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) Color.White.copy(alpha = 0.9f) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Text(
                text = "سطح ${selectedTier.persianLabel} • ${selectedTier.subtitle}",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            // Lesson Cards for Selected Tier
            tierLessons.forEachIndexed { idx, lesson ->
                val done = lesson.id in completedLessonIds
                val accent = tierAccentColor(lesson.tier)
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    border = BorderStroke(
                        if (done) 1.5.dp else 1.dp,
                        if (done) GradeBestColor.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { activeLesson = lesson }
                        .testTag("strategy_lesson_${lesson.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = if (done) GradeBestColor.copy(alpha = 0.16f) else accent.copy(alpha = 0.14f),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (done) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = "تکمیل شده", tint = GradeBestColor, modifier = Modifier.size(24.dp))
                                } else {
                                    Text(
                                        text = "${idx + 1}".toPersianDigits(),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = accent
                                    )
                                }
                            }
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = lesson.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = lesson.englishTag,
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = JetBrainsMonoFontFamily,
                                color = accent
                            )
                            Text(
                                text = lesson.summary,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.Filled.ChevronLeft,
                            contentDescription = "شروع درس",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun ActiveStrategyLessonView(
    lesson: StrategyLesson,
    boardTheme: BoardTheme,
    soundEnabled: Boolean,
    isCompleted: Boolean,
    hasPrev: Boolean,
    hasNext: Boolean,
    onPrevLesson: () -> Unit,
    onNextLesson: () -> Unit,
    onLessonCompleted: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val accent = tierAccentColor(lesson.tier)

    var isChallengeMode by remember { mutableStateOf(false) }
    var demoStep by remember { mutableIntStateOf(0) }
    var isDemoPlaying by remember { mutableStateOf(false) }
    var demoJob by remember { mutableStateOf<Job?>(null) }

    var challengeBoard by remember { mutableStateOf(ChessBoard.fromFen(lesson.challengeFen)) }
    var selectedSquare by remember { mutableStateOf<Square?>(null) }
    var challengeLastMove by remember { mutableStateOf<Move?>(null) }
    var challengeSolved by remember { mutableStateOf(false) }
    var showHint by remember { mutableStateOf(false) }
    var wrongFeedback by remember { mutableStateOf<String?>(null) }

    // Precompute demo board snapshots
    val demoSnapshots = remember(lesson) {
        val list = mutableListOf<Pair<ChessBoard, Move?>>()
        var b = ChessBoard.fromFen(lesson.demoFen)
        list.add(b to null)
        for ((from, to) in lesson.demoMoves) {
            val mv = b.generateLegalMoves().firstOrNull {
                it.from == from && it.to == to && (it.promotion == null || it.promotion == PieceType.QUEEN)
            } ?: break
            b = b.applyMove(mv)
            list.add(b to mv)
        }
        list
    }

    fun stopDemo() {
        demoJob?.cancel()
        demoJob = null
        isDemoPlaying = false
    }

    fun reset(forChallenge: Boolean) {
        stopDemo()
        isChallengeMode = forChallenge
        demoStep = 0
        challengeBoard = ChessBoard.fromFen(lesson.challengeFen)
        selectedSquare = null
        challengeLastMove = null
        challengeSolved = false
        showHint = false
        wrongFeedback = null
    }

    fun playAutoDemo() {
        if (isDemoPlaying) {
            stopDemo()
            return
        }
        isChallengeMode = false
        demoStep = 0
        isDemoPlaying = true
        demoJob = scope.launch {
            delay(300)
            for (s in 1..demoSnapshots.lastIndex) {
                demoStep = s
                val b = demoSnapshots[s].first
                when {
                    b.isInCheck(b.turn) -> ChessSoundPlayer.playCheck(soundEnabled)
                    else -> ChessSoundPlayer.playMove(soundEnabled)
                }
                delay(1150)
            }
            isDemoPlaying = false
        }
    }

    fun tryChallengeMove(from: Square, to: Square) {
        if (!isChallengeMode || challengeSolved) return
        val mv = challengeBoard.generateLegalMoves().firstOrNull {
            it.from == from && it.to == to && (it.promotion == null || it.promotion == PieceType.QUEEN)
        }
        if (mv == null) {
            selectedSquare = null
            return
        }
        if (mv.from == lesson.challengeSolution.first && mv.to == lesson.challengeSolution.second) {
            challengeBoard = challengeBoard.applyMove(mv)
            challengeLastMove = mv
            selectedSquare = null
            challengeSolved = true
            showHint = false
            wrongFeedback = null
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            ChessSoundPlayer.playWin(soundEnabled)
            onLessonCompleted()
        } else {
            selectedSquare = null
            wrongFeedback = "حرکت خوبی نبود! به اصول درس دقت کن یا دکمه «راهنما» را بزن."
            ChessSoundPlayer.playCapture(soundEnabled)
        }
    }

    LaunchedEffect(lesson.id) {
        reset(forChallenge = false)
    }

    val safeStep = demoStep.coerceIn(0, demoSnapshots.lastIndex)
    val displayedBoard = if (isChallengeMode) challengeBoard else demoSnapshots[safeStep].first
    val displayedLastMove = if (isChallengeMode) challengeLastMove else demoSnapshots[safeStep].second
    val legalForSel = remember(challengeBoard, selectedSquare, isChallengeMode, challengeSolved) {
        if (!isChallengeMode || challengeSolved || selectedSquare == null) emptyList()
        else challengeBoard.legalMovesFrom(selectedSquare!!)
    }
    val nextDemoMoveArrow = if (!isChallengeMode && safeStep < lesson.demoMoves.size) {
        val (f, t) = lesson.demoMoves[safeStep]
        BoardArrow(f, t, isMissedHighlight = false)
    } else null
    val hintArrow = if (isChallengeMode && showHint && !challengeSolved) {
        BoardArrow(lesson.challengeSolution.first, lesson.challengeSolution.second, isMissedHighlight = false)
    } else nextDemoMoveArrow

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(onClick = { stopDemo(); onBack() }, modifier = Modifier.testTag("strategy_lesson_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت")
                    }
                    Column {
                        Text(
                            text = lesson.title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "سطح ${lesson.tier.persianLabel} • ${lesson.englishTag}",
                            style = MaterialTheme.typography.bodySmall,
                            color = accent
                        )
                    }
                }
                if (isCompleted) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = "تکمیل شده", tint = GradeBestColor, modifier = Modifier.size(26.dp))
                }
            }

            // Summary Card
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = lesson.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(14.dp)
                )
            }

            // Mode Switch
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (!isChallengeMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, if (!isChallengeMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clickable { reset(forChallenge = false) }
                        .testTag("strategy_mode_demo")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                        Icon(
                            Icons.Filled.PlayArrow,
                            contentDescription = null,
                            tint = if (!isChallengeMode) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            "نمایش استراتژی",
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
                        .testTag("strategy_mode_challenge")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                        Icon(
                            Icons.Filled.Star,
                            contentDescription = null,
                            tint = if (isChallengeMode) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            if (isCompleted) "امتحان کن! ✓" else "امتحان کن!",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (isChallengeMode) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Dynamic Note Banner
            val bannerBg = when {
                isChallengeMode && challengeSolved -> GradeBestColor.copy(alpha = 0.14f)
                isChallengeMode && wrongFeedback != null -> GradeBlunderColor.copy(alpha = 0.12f)
                isChallengeMode && showHint -> StrategyHintBlue.copy(alpha = 0.12f)
                isChallengeMode -> StrategyGold.copy(alpha = 0.16f)
                else -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
            }
            val bannerText = when {
                isChallengeMode && challengeSolved -> lesson.challengeSuccessText
                isChallengeMode && wrongFeedback != null -> wrongFeedback!!
                isChallengeMode && showHint -> lesson.challengeHintText
                isChallengeMode -> lesson.challengeInstruction
                safeStep == 0 -> "برای دیدن اجرای استراتژی، «بعدی» یا «نشان بده!» را بزن."
                else -> lesson.demoNotes.getOrElse(safeStep - 1) { "" }
            }
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = bannerBg,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (isChallengeMode && challengeSolved) Icons.Filled.CheckCircle else Icons.Filled.Lightbulb,
                        contentDescription = null,
                        tint = if (isChallengeMode && challengeSolved) GradeBestColor else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = bannerText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Live Board
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                ChessBoardView(
                    board = displayedBoard,
                    isFlipped = lesson.isFlipped,
                    selectedSquare = selectedSquare,
                    legalMovesForSelection = legalForSel,
                    lastMove = displayedLastMove,
                    boardTheme = boardTheme,
                    hintArrow = hintArrow,
                    onSquareClick = { sq ->
                        if (!isChallengeMode || challengeSolved) return@ChessBoardView
                        val sel = selectedSquare
                        if (sel != null && legalForSel.any { it.to == sq }) {
                            tryChallengeMove(sel, sq)
                        } else if (challengeBoard.pieceAt(sq)?.color == challengeBoard.turn) {
                            selectedSquare = sq
                        } else {
                            selectedSquare = null
                        }
                    },
                    onDragMove = { from, to -> tryChallengeMove(from, to) },
                    modifier = Modifier.widthIn(max = 430.dp)
                )
            }

            // Controls
            if (isChallengeMode) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { showHint = !showHint },
                        enabled = !challengeSolved,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, StrategyHintBlue.copy(alpha = 0.6f)),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("strategy_hint_button")
                    ) {
                        Icon(Icons.Filled.Lightbulb, contentDescription = null, tint = StrategyHintBlue, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (showHint) "مخفی کن" else "راهنما")
                    }
                    OutlinedButton(
                        onClick = { reset(forChallenge = true) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(0.85f).height(48.dp).testTag("strategy_reset_button")
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("دوباره")
                    }
                }
            } else {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { stopDemo(); if (safeStep > 0) demoStep-- },
                        enabled = safeStep > 0,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(0.8f).height(48.dp)
                    ) {
                        Icon(Icons.Filled.ChevronRight, contentDescription = null)
                        Text("قبلی")
                    }
                    Button(
                        onClick = ::playAutoDemo,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1.1f).height(48.dp).testTag("strategy_demo_play_button")
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isDemoPlaying) "توقف" else "نشان بده!")
                    }
                    OutlinedButton(
                        onClick = { stopDemo(); if (safeStep < demoSnapshots.lastIndex) demoStep++ },
                        enabled = safeStep < demoSnapshots.lastIndex,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(0.8f).height(48.dp)
                    ) {
                        Text("بعدی")
                        Icon(Icons.Filled.ChevronLeft, contentDescription = null)
                    }
                }
            }

            AnimatedVisibility(visible = isChallengeMode && challengeSolved && hasNext) {
                Button(
                    onClick = onNextLesson,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("strategy_solved_next_button")
                ) {
                    Text("درس بعدی استراتژی", fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            }

            // 3 Core Principles Card
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("اصول کلیدی این استراتژی", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    lesson.principles.forEachIndexed { idx, p ->
                        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Surface(shape = CircleShape, color = accent.copy(alpha = 0.16f), modifier = Modifier.size(26.dp)) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("${idx + 1}".toPersianDigits(), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = accent)
                                }
                            }
                            Text(text = p, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            // Pro Tip Box
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = StrategyGold.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, StrategyGold.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = Color(0xFF965E00), modifier = Modifier.size(22.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("نکته‌ی طلایی استاد", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(lesson.proTip, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            // Common Mistake Box
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = GradeBlunderColor.copy(alpha = 0.10f),
                border = BorderStroke(1.dp, GradeBlunderColor.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Filled.Warning, contentDescription = null, tint = GradeBlunderColor, modifier = Modifier.size(22.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("اشتباه رایج که باید دوری کنی", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = GradeBlunderColor)
                        Text(lesson.commonMistake, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            // Prev / Next Lesson Controls (RTL-correct)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = { stopDemo(); onPrevLesson() },
                    enabled = hasPrev,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("درس قبلی")
                }
                Button(
                    onClick = { stopDemo(); onNextLesson() },
                    enabled = hasNext,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text("درس بعدی")
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

private fun tierAccentColor(tier: StrategyTier): Color = when (tier) {
    StrategyTier.BEGINNER -> GradeBestColor
    StrategyTier.INTERMEDIATE -> GradeInaccuracyColor
    StrategyTier.ADVANCED -> Color(0xFF6B4EFF)
}
