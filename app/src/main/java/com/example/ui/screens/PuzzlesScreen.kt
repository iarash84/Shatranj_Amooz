package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.launch
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.chess.ChessLesson
import com.example.chess.ChessLessonRepository
import com.example.chess.ChessPuzzle
import com.example.chess.ChessPuzzleRepository
import com.example.chess.LessonCategory
import com.example.chess.Piece
import com.example.chess.PieceColor
import com.example.chess.PuzzleDifficulty
import com.example.chess.PieceType
import com.example.chess.Square
import com.example.data.BoardTheme
import com.example.data.PuzzleProgressEntity
import com.example.ui.BoardArrow
import com.example.ui.ChessViewModel
import com.example.ui.PendingPromotion
import com.example.ui.PuzzleFilter
import com.example.ui.PuzzleStatus
import com.example.ui.PuzzleUiState
import com.example.ui.toPersianDigits
import com.example.ui.components.ChessBoardView
import com.example.ui.components.ChessPieceGraphic
import com.example.ui.theme.GradeBestColor
import com.example.ui.theme.GradeBlunderColor
import com.example.ui.theme.GradeInaccuracyColor
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun PuzzlesScreen(
    state: PuzzleUiState,
    boardTheme: BoardTheme,
    puzzleProgress: List<PuzzleProgressEntity>,
    onFilterChange: (PuzzleFilter) -> Unit,
    onOpenPuzzle: (ChessPuzzle) -> Unit,
    onClosePuzzle: () -> Unit,
    onSquareClick: (Square) -> Unit,
    onDragMove: (Square, Square) -> Unit,
    onShowHint: () -> Unit,
    onConfirmPromotion: (PieceType) -> Unit,
    onCancelPromotion: () -> Unit,
    onRetry: () -> Unit,
    onNextPuzzle: () -> Unit,
    onOpenLesson: (ChessLesson) -> Unit,
    onCloseLesson: () -> Unit,
    onLessonNext: () -> Unit,
    onLessonPrev: () -> Unit,
    onLessonReset: () -> Unit,
    onOpenPieceGuide: () -> Unit,
    onOpenStrategyGuide: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeLesson = state.activeLesson
    if (activeLesson != null) {
        BackHandler(onBack = onCloseLesson)
        ActiveLessonView(
            lesson = activeLesson,
            state = state,
            boardTheme = boardTheme,
            onBack = onCloseLesson,
            onPrev = onLessonPrev,
            onNext = onLessonNext,
            onReset = onLessonReset,
            modifier = modifier
        )
        return
    }

    val active = state.activePuzzle
    if (active != null) {
        BackHandler(onBack = onClosePuzzle)
        ActivePuzzleView(
            puzzle = active,
            state = state,
            boardTheme = boardTheme,
            onBack = onClosePuzzle,
            onSquareClick = onSquareClick,
            onDragMove = onDragMove,
            onShowHint = onShowHint,
            onConfirmPromotion = onConfirmPromotion,
            onCancelPromotion = onCancelPromotion,
            onRetry = onRetry,
            onNext = onNextPuzzle,
            modifier = modifier
        )
        return
    }

    val progressMap = remember(puzzleProgress) {
        puzzleProgress.associateBy { it.puzzleId }
    }
    val solvedIds = remember(puzzleProgress, state.sessionSolvedIds) {
        progressMap.values.asSequence().filter { it.solved }.map { it.puzzleId }.toSet() + state.sessionSolvedIds
    }
    val firstUnsolvedIdx = remember(solvedIds) {
        ChessPuzzleRepository.firstUnsolvedIndex(solvedIds)
    }
    val filtered = remember(state.filter, progressMap) {
        ChessViewModel.getFilteredPuzzles(state.filter, progressMap)
    }
    val totalCount = ChessPuzzleRepository.allPuzzles.size
    val solvedCount = solvedIds.size.coerceAtMost(totalCount)
    val progressRatio = if (totalCount > 0) solvedCount.toFloat() / totalCount else 0f
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val isCurrentFilterTierLocked = when (state.filter) {
        PuzzleFilter.MEDIUM -> !ChessPuzzleRepository.isDifficultyUnlocked(PuzzleDifficulty.MEDIUM, solvedIds)
        PuzzleFilter.HARD -> !ChessPuzzleRepository.isDifficultyUnlocked(PuzzleDifficulty.HARD, solvedIds)
        else -> false
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(155.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_puzzle_art),
                            contentDescription = "بنر معماهای تاکتیکی",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        val bannerTint = MaterialTheme.colorScheme.primary
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            bannerTint.copy(alpha = 0.14f),
                                            bannerTint.copy(alpha = 0.80f)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.puzzles_header),
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White
                            )
                            Text(
                                text = stringResource(R.string.puzzles_subtitle),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "$solvedCount از $totalCount حل شده".toPersianDigits(),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFFFFE5B4)
                                )
                                if (state.streak > 0) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.secondary
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.LocalFireDepartment,
                                                contentDescription = null,
                                                tint = Color(0xFF2B1C03),
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = "زنجیره ${state.streak}".toPersianDigits(),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF2B1C03)
                                            )
                                        }
                                    }
                                }
                            }
                            LinearProgressIndicator(
                                progress = { progressRatio },
                                color = Color(0xFFE8B95C),
                                trackColor = Color.White.copy(alpha = 0.25f),
                                modifier = Modifier
                                    .width(180.dp)
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp))
                            )
                        }
                    }
                }
            }

            // Featured Piece School Entry Card
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenPieceGuide)
                        .testTag("puzzles_piece_guide_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(4.dp)) {
                                ChessPieceGraphic(
                                    piece = com.example.chess.Piece(PieceColor.WHITE, PieceType.QUEEN),
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.School,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "مدرسه مهره‌ها (${state.completedPieceGuides.size} از ۶)".toPersianDigits(),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = "حرکت ۶ مهره، کیش و مات، قلعه کردن و مسابقه‌ی تعاملی",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.Filled.ChevronLeft,
                            contentDescription = "ورود به مدرسه مهره‌ها",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Featured Strategy School Entry Card
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenStrategyGuide)
                        .testTag("puzzles_strategy_guide_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(4.dp)) {
                                ChessPieceGraphic(
                                    piece = com.example.chess.Piece(PieceColor.WHITE, PieceType.KING),
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Psychology,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "مدرسه استراتژی (${state.completedStrategyGuides.size} از ${com.example.chess.ChessStrategyRepository.allLessons.size})".toPersianDigits(),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = "آچمز، چنگال، سیخ، انحراف، قربانی، مات خفه و تفکر راهبردی",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.Filled.ChevronLeft,
                            contentDescription = "ورود به مدرسه استراتژی",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Openings & Endgames Interactive Lessons Carousel
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MenuBook,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(19.dp)
                        )
                        Text(
                            text = "آموزش گشایش و آخر‌بازی",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ChessLessonRepository.allLessons.forEach { lesson ->
                            LessonCarouselCard(
                                lesson = lesson,
                                onClick = { onOpenLesson(lesson) }
                            )
                        }
                    }
                }
            }

            // Filter Chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PuzzleFilter.entries.forEach { f ->
                        val selected = state.filter == f
                        val isChipLocked = when (f) {
                            PuzzleFilter.MEDIUM -> !ChessPuzzleRepository.isDifficultyUnlocked(PuzzleDifficulty.MEDIUM, solvedIds)
                            PuzzleFilter.HARD -> !ChessPuzzleRepository.isDifficultyUnlocked(PuzzleDifficulty.HARD, solvedIds)
                            else -> false
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                            shadowElevation = if (selected) 0.dp else 1.dp,
                            border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .height(48.dp)
                                .clickable { onFilterChange(f) }
                                .testTag("puzzle_filter_${f.name.lowercase()}")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier.padding(horizontal = 14.dp)
                            ) {
                                if (isChipLocked) {
                                    Icon(
                                        imageVector = Icons.Filled.Lock,
                                        contentDescription = "قفل شده",
                                        tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                                Text(
                                    text = f.persianLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            if (isCurrentFilterTierLocked) {
                item {
                    val prerequisiteLabel = if (state.filter == PuzzleFilter.MEDIUM) "آسان" else "متوسط"
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("puzzle_tier_locked_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "برای باز شدن معماهای این سطح، ابتدا همه معماهای سطح $prerequisiteLabel را به ترتیب حل کن (معمای بعدی: شماره ${(firstUnsolvedIdx + 1).coerceAtMost(totalCount)}).".toPersianDigits(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 2.dp,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = GradeBestColor,
                                modifier = Modifier.size(40.dp)
                            )
                            Text(
                                text = "آفرین! تمام معماهای این دسته حل شده‌اند",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                }
            } else {
                items(filtered, key = { it.id }) { puzzle ->
                    val progress = progressMap[puzzle.id]
                    val idx = ChessPuzzleRepository.indexOf(puzzle.id)
                    val isSolved = puzzle.id in solvedIds
                    val isUnlocked = idx in 0..firstUnsolvedIdx
                    val isCurrent = idx == firstUnsolvedIdx && !isSolved
                    val lockMsg = if (!isUnlocked) ChessPuzzleRepository.lockReason(puzzle, solvedIds) else null
                    PuzzleListItemCard(
                        orderNumber = idx + 1,
                        puzzle = puzzle,
                        isSolved = isSolved,
                        isCurrent = isCurrent,
                        isUnlocked = isUnlocked,
                        solvedWithoutHint = progress?.solvedWithoutHint == true,
                        lockReason = lockMsg,
                        onClick = {
                            if (isUnlocked) {
                                onOpenPuzzle(puzzle)
                            } else if (lockMsg != null) {
                                scope.launch {
                                    snackbarHostState.currentSnackbarData?.dismiss()
                                    snackbarHostState.showSnackbar(lockMsg.toPersianDigits())
                                }
                            }
                        }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        )
    }
}

@Composable
private fun LessonCarouselCard(
    lesson: ChessLesson,
    onClick: () -> Unit
) {
    val isOpening = lesson.category == LessonCategory.OPENING
    val badgeBg = if (isOpening) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer
    val badgeFg = if (isOpening) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSecondaryContainer

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .width(210.dp)
            .clickable(onClick = onClick)
            .testTag("lesson_card_${lesson.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = badgeBg
            ) {
                Text(
                    text = lesson.category.persianLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = badgeFg,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
            Text(
                text = lesson.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = lesson.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2
            )
            Text(
                text = "${lesson.lineUci.size} حرکت آموزشی".toPersianDigits(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun PuzzleListItemCard(
    orderNumber: Int,
    puzzle: ChessPuzzle,
    isSolved: Boolean,
    isCurrent: Boolean,
    isUnlocked: Boolean,
    solvedWithoutHint: Boolean,
    lockReason: String?,
    onClick: () -> Unit
) {
    val diffColor = when (puzzle.difficulty) {
        PuzzleDifficulty.EASY -> GradeBestColor
        PuzzleDifficulty.MEDIUM -> GradeInaccuracyColor
        PuzzleDifficulty.HARD -> GradeBlunderColor
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isUnlocked) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isUnlocked) 2.dp else 0.dp),
        border = BorderStroke(
            width = when {
                isCurrent -> 1.8.dp
                isSolved -> 1.5.dp
                else -> 1.dp
            },
            color = when {
                isCurrent -> MaterialTheme.colorScheme.primary
                isSolved -> GradeBestColor.copy(alpha = 0.5f)
                else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f)
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (isUnlocked) 1f else 0.78f)
            .clickable(onClick = onClick)
            .testTag("puzzle_card_${puzzle.id}")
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
                color = when {
                    isSolved -> GradeBestColor.copy(alpha = 0.14f)
                    isCurrent -> MaterialTheme.colorScheme.primary
                    !isUnlocked -> MaterialTheme.colorScheme.surfaceVariant
                    else -> diffColor.copy(alpha = 0.14f)
                },
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    when {
                        isSolved -> Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "حل شده",
                            tint = GradeBestColor,
                            modifier = Modifier.size(24.dp)
                        )
                        !isUnlocked -> Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = "قفل شده",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                        else -> Text(
                            text = "$orderNumber".toPersianDigits(),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isCurrent) MaterialTheme.colorScheme.onPrimary else diffColor
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "$orderNumber. ${puzzle.title}".toPersianDigits(),
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isUnlocked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (isCurrent) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = "فعلی",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (isUnlocked) diffColor.copy(alpha = 0.12f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                    ) {
                        Text(
                            text = puzzle.difficulty.persianLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isUnlocked) diffColor else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = puzzle.motif,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "• نوبت ${puzzle.sideToMove.persianName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (isSolved) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (solvedWithoutHint) GradeBestColor.copy(alpha = 0.14f) else MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = if (solvedWithoutHint) "حل‌شده بدون کمک ★" else "حل‌شده با کمک",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (solvedWithoutHint) GradeBestColor else MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                } else if (!isUnlocked && lockReason != null) {
                    Text(
                        text = lockReason.toPersianDigits(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (isUnlocked) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = "+${puzzle.rewardPoints}".toPersianDigits(),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ActivePuzzleView(
    puzzle: ChessPuzzle,
    state: PuzzleUiState,
    boardTheme: BoardTheme,
    onBack: () -> Unit,
    onSquareClick: (Square) -> Unit,
    onDragMove: (Square, Square) -> Unit,
    onShowHint: () -> Unit,
    onConfirmPromotion: (PieceType) -> Unit,
    onCancelPromotion: () -> Unit,
    onRetry: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier
) {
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
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header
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
                        onClick = onBack,
                        modifier = Modifier.testTag("puzzle_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "بازگشت"
                        )
                    }
                    val orderNumber = ChessPuzzleRepository.orderNumberOf(puzzle.id)
                    val totalPuzzles = ChessPuzzleRepository.allPuzzles.size
                    Column {
                        Text(
                            text = puzzle.title,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "معمای $orderNumber از $totalPuzzles • ${puzzle.motif} • سطح ${puzzle.difficulty.persianLabel}".toPersianDigits(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = "+${puzzle.rewardPoints} امتیاز".toPersianDigits(),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            // Status Banner
            val (bannerBg, bannerFg, bannerText) = when (state.status) {
                PuzzleStatus.SOLVED -> Triple(
                    GradeBestColor.copy(alpha = 0.14f),
                    GradeBestColor,
                    "${stringResource(R.string.puzzle_solved)} (+${state.earnedPoints} امتیاز)".toPersianDigits()
                )
                PuzzleStatus.WRONG_MOVE -> Triple(
                    GradeBlunderColor.copy(alpha = 0.14f),
                    GradeBlunderColor,
                    stringResource(R.string.puzzle_wrong)
                )
                PuzzleStatus.PLAYING -> Triple(
                    MaterialTheme.colorScheme.primaryContainer,
                    MaterialTheme.colorScheme.onPrimaryContainer,
                    "نوبت ${puzzle.sideToMove.persianName} — بهترین حرکت تاکتیکی را پیدا کن!"
                )
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = bannerBg,
                border = BorderStroke(1.dp, bannerFg.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = when (state.status) {
                            PuzzleStatus.SOLVED -> Icons.Filled.CheckCircle
                            PuzzleStatus.WRONG_MOVE -> Icons.Filled.ErrorOutline
                            PuzzleStatus.PLAYING -> Icons.Filled.Lightbulb
                        },
                        contentDescription = null,
                        tint = bannerFg,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = bannerText,
                        style = MaterialTheme.typography.titleSmall,
                        color = bannerFg
                    )
                }
            }

            // Board
            ChessBoardView(
                board = state.board,
                isFlipped = state.isFlipped,
                selectedSquare = state.selectedSquare,
                legalMovesForSelection = state.legalMovesForSelection,
                lastMove = state.lastMove,
                boardTheme = boardTheme,
                hintArrow = state.hintArrow,
                hintSquare = state.hintSquare,
                onSquareClick = onSquareClick,
                onDragMove = onDragMove
            )

            // Hint Text (shown after pressing hint)
            AnimatedVisibility(visible = state.usedHint && state.status != PuzzleStatus.SOLVED) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "راهنمایی: ${puzzle.hintText}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            // Explanation Card after solving
            AnimatedVisibility(visible = state.status == PuzzleStatus.SOLVED) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 2.dp,
                    border = BorderStroke(1.dp, GradeBestColor.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "تحلیل تاکتیک",
                            style = MaterialTheme.typography.titleSmall,
                            color = GradeBestColor
                        )
                        Text(
                            text = puzzle.explanation,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (state.status == PuzzleStatus.SOLVED) {
                    val isLastPuzzle = ChessPuzzleRepository.orderNumberOf(puzzle.id) >= ChessPuzzleRepository.allPuzzles.size
                    Button(
                        onClick = onNext,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("puzzle_next_button")
                    ) {
                        Text(
                            text = if (isLastPuzzle) "بازگشت به فهرست معماها" else stringResource(R.string.next_puzzle),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    OutlinedButton(
                        onClick = onRetry,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(stringResource(R.string.retry_puzzle))
                    }
                } else {
                    OutlinedButton(
                        onClick = onShowHint,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSecondaryContainer),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("puzzle_hint_button")
                    ) {
                        Icon(
                            Icons.Filled.Lightbulb,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.puzzle_hint))
                    }
                    OutlinedButton(
                        onClick = onRetry,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("puzzle_retry_button")
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.retry_puzzle))
                    }
                }
            }
        }

        state.pendingPromotion?.let { promo ->
            PuzzlePromotionDialog(
                promotion = promo,
                onSelect = onConfirmPromotion,
                onDismiss = onCancelPromotion
            )
        }
    }
}

@Composable
private fun PuzzlePromotionDialog(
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
                                .testTag("puzzle_promo_${pt.name.lowercase()}")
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
private fun ActiveLessonView(
    lesson: ChessLesson,
    state: PuzzleUiState,
    boardTheme: BoardTheme,
    onBack: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    val boards = state.lessonBoards
    val stepIdx = state.lessonStepIndex.coerceIn(0, (boards.size - 1).coerceAtLeast(0))
    val currentBoard = boards.getOrNull(stepIdx) ?: return
    val lastMove = if (stepIdx > 0) state.lessonMoves.getOrNull(stepIdx - 1) else null
    val nextMove = state.lessonMoves.getOrNull(stepIdx)
    val nextArrow = nextMove?.let { BoardArrow(it.from, it.to, isMissedHighlight = false) }
    val currentNote = if (stepIdx == 0) {
        "برای دیدن حرکت اول و آموزش گام‌به‌گام دکمه «بعدی» را بزن."
    } else {
        lesson.stepNotes.getOrNull(stepIdx - 1) ?: ""
    }
    val currentSan = if (stepIdx > 0) state.lessonSans.getOrNull(stepIdx - 1) else null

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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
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
                        onClick = onBack,
                        modifier = Modifier.testTag("lesson_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "بازگشت"
                        )
                    }
                    Column {
                        Text(text = lesson.title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "${lesson.category.persianLabel} • ${lesson.subtitle}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "$stepIdx / ${(boards.size - 1).coerceAtLeast(0)}".toPersianDigits(),
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            ChessBoardView(
                board = currentBoard,
                isFlipped = currentBoard.turn == PieceColor.BLACK && stepIdx == 0 && lesson.fen.contains(" b "),
                selectedSquare = null,
                legalMovesForSelection = emptyList(),
                lastMove = lastMove,
                boardTheme = boardTheme,
                hintArrow = nextArrow,
                onSquareClick = {}
            )

            // Explanation Card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.38f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MenuBook,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (currentSan != null) "توضیح حرکت ($currentSan)" else "شروع درس",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Text(
                        text = currentNote,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // Stepper Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onPrev,
                    enabled = stepIdx > 0,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("lesson_prev_button")
                ) {
                    Icon(Icons.Filled.ChevronRight, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("قبلی")
                }
                IconButton(
                    onClick = onReset,
                    modifier = Modifier.testTag("lesson_reset_button")
                ) {
                    Icon(Icons.Filled.Replay, contentDescription = "از ابتدا")
                }
                Button(
                    onClick = onNext,
                    enabled = stepIdx < boards.lastIndex,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("lesson_next_button")
                ) {
                    Text("بعدی")
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(Icons.Filled.ChevronLeft, contentDescription = null)
                }
            }
        }
    }
}
