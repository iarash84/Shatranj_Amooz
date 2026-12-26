package com.example.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas as ComposeCanvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.chess.ChessBoard
import com.example.chess.Move
import com.example.chess.Piece
import com.example.chess.PieceType
import com.example.chess.Square
import com.example.data.BoardTheme
import com.example.ui.BoardArrow
import com.example.ui.theme.BoardCheckGlow
import com.example.ui.theme.BoardHintArrow
import com.example.ui.theme.BoardLastMoveDark
import com.example.ui.theme.BoardLastMoveLight
import com.example.ui.theme.BoardMissedArrow
import com.example.ui.theme.BoardSelectedSquare
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

// Tournament glide easing: instant crisp takeoff with silky velvet deceleration
private val SmoothGlideEasing = CubicBezierEasing(0.16f, 0.88f, 0.22f, 1.0f)

private data class SlidePieceAnim(
    val from: Square,
    val to: Square,
    val piece: Piece
)

private data class CapturedFadeAnim(
    val square: Square,
    val piece: Piece
)

private data class ReturnSnapAnim(
    val startPx: Offset,
    val endPx: Offset,
    val piece: Piece,
    val isInvalidReturn: Boolean
)

/**
 * Mutable non-Compose animation controller guaranteeing ZERO 1-frame teleport flashes:
 * board diffs are computed synchronously BEFORE frame 0 draws, so the piece immediately
 * starts at `from` on frame 0 while LaunchedEffect drives the smooth sub-pixel glide.
 */
private class BoardAnimState {
    var prevBoard: ChessBoard? = null
    var prevMove: Move? = null
    var skipNextSlide: Boolean = false

    // Active slide transition state
    var slideGeneration: Int = 0
    var animatingSlideGeneration: Int = 0
    var slideDurationMs: Int = 220
    var activeSlides: List<SlidePieceAnim> = emptyList()
    var capturedFade: CapturedFadeAnim? = null
    var landingRippleSquare: Square? = null
    var landingWasCapture: Boolean = false
    var pendingRippleAfterSlide: Square? = null
    var pendingRippleImmediately: Boolean = false

    // Active drag-release snap / spring-back state
    var snapGeneration: Int = 0
    var animatingSnapGeneration: Int = 0
    var returnSnapAnim: ReturnSnapAnim? = null
    var returnHiddenSquare: Square? = null

    fun syncBoard(board: ChessBoard, lastMove: Move?) {
        val oldBoard = prevBoard
        val oldMove = prevMove
        if (board === oldBoard && lastMove == oldMove) return

        prevBoard = board
        prevMove = lastMove

        if (skipNextSlide) {
            skipNextSlide = false
            activeSlides = emptyList()
            capturedFade = null
            landingRippleSquare = null
            pendingRippleAfterSlide = null
            pendingRippleImmediately = false

            if (lastMove != null && oldBoard != null) {
                val capSq = if (lastMove.isEnPassant) Square(lastMove.from.row, lastMove.to.col) else lastMove.to
                val capPiece = oldBoard.pieceAt(capSq)
                val movedPiece = board.pieceAt(lastMove.to)
                landingWasCapture = capPiece != null && movedPiece != null && capPiece.color != movedPiece.color
                if (capPiece != null && capSq != lastMove.to && movedPiece != null && capPiece.color != movedPiece.color) {
                    capturedFade = CapturedFadeAnim(capSq, capPiece)
                }
                if (lastMove.isCastleKingside || lastMove.isCastleQueenside) {
                    val rFromCol = if (lastMove.isCastleKingside) 7 else 0
                    val rToCol = if (lastMove.isCastleKingside) 5 else 3
                    val rookFrom = Square(lastMove.from.row, rFromCol)
                    val rookTo = Square(lastMove.from.row, rToCol)
                    val rookPiece = board.pieceAt(rookTo)
                    if (rookPiece != null) {
                        activeSlides = listOf(SlidePieceAnim(rookFrom, rookTo, rookPiece))
                        slideDurationMs = 210
                        pendingRippleAfterSlide = lastMove.to
                        slideGeneration++
                        return
                    }
                }
                landingRippleSquare = lastMove.to
                pendingRippleImmediately = true
                slideGeneration++
            }
            return
        }

        val shouldAnimate = lastMove != null && lastMove != oldMove && oldBoard != null
        if (!shouldAnimate) {
            activeSlides = emptyList()
            capturedFade = null
            landingRippleSquare = null
            pendingRippleAfterSlide = null
            pendingRippleImmediately = false
            return
        }

        val fromPiece = oldBoard.pieceAt(lastMove.from)
        val movedPiece = board.pieceAt(lastMove.to)
        if (fromPiece == null || movedPiece == null || fromPiece.color != movedPiece.color) {
            activeSlides = emptyList()
            capturedFade = null
            landingRippleSquare = null
            pendingRippleAfterSlide = null
            pendingRippleImmediately = false
            return
        }

        val slides = ArrayList<SlidePieceAnim>(2)
        slides.add(SlidePieceAnim(lastMove.from, lastMove.to, movedPiece))
        if (lastMove.isCastleKingside || lastMove.isCastleQueenside) {
            val rFromCol = if (lastMove.isCastleKingside) 7 else 0
            val rToCol = if (lastMove.isCastleKingside) 5 else 3
            val rookFrom = Square(lastMove.from.row, rFromCol)
            val rookTo = Square(lastMove.from.row, rToCol)
            val rookPiece = board.pieceAt(rookTo)
            if (rookPiece != null) {
                slides.add(SlidePieceAnim(rookFrom, rookTo, rookPiece))
            }
        }

        val capSq = if (lastMove.isEnPassant) Square(lastMove.from.row, lastMove.to.col) else lastMove.to
        val capPiece = oldBoard.pieceAt(capSq)?.takeIf { it.color != movedPiece.color }

        val sqDist = hypot(
            (lastMove.to.col - lastMove.from.col).toFloat(),
            (lastMove.to.row - lastMove.from.row).toFloat()
        )
        slideDurationMs = (175f + sqDist * 20f).roundToInt().coerceIn(190, 290)
        activeSlides = slides
        capturedFade = capPiece?.let { CapturedFadeAnim(capSq, it) }
        landingWasCapture = capPiece != null
        landingRippleSquare = null
        pendingRippleAfterSlide = lastMove.to
        pendingRippleImmediately = false
        slideGeneration++
    }
}

private class BoardBackgroundCache {
    private var keyTheme: BoardTheme? = null
    private var keyFlipped: Boolean = false
    private var keySizePx: Int = -1
    private var bitmap: ImageBitmap? = null

    fun get(boardTheme: BoardTheme, isFlipped: Boolean, sizePx: Int): ImageBitmap {
        val clamped = sizePx.coerceIn(64, 1440)
        val existing = bitmap
        if (existing != null && keyTheme == boardTheme && keyFlipped == isFlipped && keySizePx == clamped) {
            return existing
        }
        val created = renderBoardBackground(boardTheme, isFlipped, clamped)
        keyTheme = boardTheme
        keyFlipped = isFlipped
        keySizePx = clamped
        bitmap = created
        return created
    }
}

private fun renderBoardBackground(
    boardTheme: BoardTheme,
    isFlipped: Boolean,
    sizePx: Int
): ImageBitmap {
    val bitmap = ImageBitmap(sizePx, sizePx)
    val canvas = ComposeCanvas(bitmap)
    val drawScope = CanvasDrawScope()
    val fSize = sizePx.toFloat()
    val cellW = fSize / 8f
    val cellH = fSize / 8f

    drawScope.draw(
        density = Density(1f),
        layoutDirection = LayoutDirection.Ltr,
        canvas = canvas,
        size = Size(fSize, fSize)
    ) {
        val grainLight = Color(0xFF5D4632).copy(alpha = if (boardTheme == BoardTheme.WALNUT) 0.06f else 0.03f)
        val grainDark = Color(0xFF1A1410).copy(alpha = if (boardTheme == BoardTheme.WALNUT) 0.09f else 0.042f)
        val topHighlight = Color.White.copy(alpha = 0.09f)
        val botEdge = Color.Black.copy(alpha = 0.06f)

        val coordPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = (cellW * 0.21f).coerceIn(10f, 30f)
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            isSubpixelText = true
        }

        for (dRow in 0..7) {
            val row = if (isFlipped) 7 - dRow else dRow
            for (dCol in 0..7) {
                val col = if (isFlipped) 7 - dCol else dCol
                val isLight = (row + col) % 2 == 0
                val topLeft = Offset(dCol * cellW, dRow * cellH)

                drawRect(
                    color = if (isLight) boardTheme.lightSquare else boardTheme.darkSquare,
                    topLeft = topLeft,
                    size = Size(cellW + 0.75f, cellH + 0.75f)
                )

                val gColor = if (isLight) grainLight else grainDark
                val phase = ((dRow * 7 + dCol * 13) % 5) * 0.042f
                drawLine(
                    color = gColor,
                    start = Offset(topLeft.x, topLeft.y + cellH * (0.20f + phase)),
                    end = Offset(topLeft.x + cellW, topLeft.y + cellH * (0.24f + phase)),
                    strokeWidth = 1.4f
                )
                drawLine(
                    color = gColor.copy(alpha = gColor.alpha * 0.7f),
                    start = Offset(topLeft.x, topLeft.y + cellH * (0.48f + phase * 0.35f)),
                    end = Offset(topLeft.x + cellW, topLeft.y + cellH * (0.45f + phase * 0.35f)),
                    strokeWidth = 1.0f
                )
                drawLine(
                    color = gColor,
                    start = Offset(topLeft.x, topLeft.y + cellH * (0.72f - phase * 0.45f)),
                    end = Offset(topLeft.x + cellW, topLeft.y + cellH * (0.68f - phase * 0.45f)),
                    strokeWidth = 1.15f
                )
                drawLine(
                    color = topHighlight,
                    start = Offset(topLeft.x, topLeft.y + 0.6f),
                    end = Offset(topLeft.x + cellW, topLeft.y + 0.6f),
                    strokeWidth = 1.0f
                )
                drawLine(
                    color = botEdge,
                    start = Offset(topLeft.x, topLeft.y + cellH - 0.6f),
                    end = Offset(topLeft.x + cellW, topLeft.y + cellH - 0.6f),
                    strokeWidth = 1.0f
                )

                val coordColor = if (isLight) boardTheme.coordOnLight else boardTheme.coordOnDark
                coordPaint.color = coordColor.toArgb()

                if (dCol == 0) {
                    coordPaint.textAlign = Paint.Align.LEFT
                    val rankText = (8 - row).toString()
                    drawContext.canvas.nativeCanvas.drawText(
                        rankText,
                        topLeft.x + cellW * 0.065f,
                        topLeft.y + coordPaint.textSize * 0.98f,
                        coordPaint
                    )
                }
                if (dRow == 7) {
                    coordPaint.textAlign = Paint.Align.RIGHT
                    val fileText = ('a' + col).toString()
                    drawContext.canvas.nativeCanvas.drawText(
                        fileText,
                        topLeft.x + cellW - cellW * 0.065f,
                        topLeft.y + cellH - cellH * 0.075f,
                        coordPaint
                    )
                }
            }
        }

        // Studio lighting vignette & subtle frame inner recess shadow
        drawRect(
            brush = Brush.radialGradient(
                0.00f to Color.White.copy(alpha = 0.06f),
                0.62f to Color.Transparent,
                1.00f to Color.Black.copy(alpha = 0.14f),
                center = Offset(fSize * 0.48f, fSize * 0.46f),
                radius = fSize * 0.74f
            )
        )
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.Black.copy(alpha = 0.16f), Color.Transparent),
                startY = 0f,
                endY = cellH * 0.28f
            ),
            size = Size(fSize, cellH * 0.28f)
        )
        drawRect(
            brush = Brush.horizontalGradient(
                colors = listOf(Color.Black.copy(alpha = 0.12f), Color.Transparent),
                startX = 0f,
                endX = cellW * 0.22f
            ),
            size = Size(cellW * 0.22f, fSize)
        )
    }

    return bitmap
}

/**
 * Ultra-smooth classic flat tournament chessboard (NO 3D perspective).
 * Architecture tuned for locked 60–120fps gameplay even inside emulators:
 * - Static wood/stone board + grain + coordinates cached in ONE ImageBitmap
 * - All 12 detailed Staunton pieces pre-rasterized once into supersampled ImageBitmaps
 * - Synchronous zero-flash transition diffing (frame 0 renders at `from`, never `to`)
 * - Sub-pixel Float coordinates via `withTransform` (zero IntOffset stairstep judder)
 * - ZERO Compose recompositions or layout passes during glides or active drags
 * - Immediate touch ownership on movable pieces so parent verticalScroll never hijacks drags
 * - Detached dynamic ground shadow stays on the board surface as pieces lift/glide/drag
 */
@Composable
fun ChessBoardView(
    board: ChessBoard,
    isFlipped: Boolean,
    selectedSquare: Square?,
    legalMovesForSelection: List<Move>,
    lastMove: Move?,
    boardTheme: BoardTheme = BoardTheme.WALNUT,
    hintArrow: BoardArrow? = null,
    hintSquare: Square? = null,
    onSquareClick: (Square) -> Unit,
    onDragMove: ((from: Square, to: Square) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()

    val legalDestinations = remember(legalMovesForSelection) {
        legalMovesForSelection.map { it.to }.toSet()
    }
    val kingInCheckSquare = remember(board) {
        if (board.isInCheck(board.turn)) board.findKing(board.turn) else null
    }

    val latestBoard by rememberUpdatedState(board)
    val latestOnSquareClick by rememberUpdatedState(onSquareClick)
    val latestOnDragMove by rememberUpdatedState(onDragMove)
    val isDraggable = onDragMove != null

    val animState = remember { BoardAnimState() }
    val bgCache = remember { BoardBackgroundCache() }

    // Synchronously detect board transition BEFORE frame 0 draws -> ZERO 1-frame teleport flash!
    animState.syncBoard(board, lastMove)
    val slideGenSnapshot = animState.slideGeneration

    // Animation drivers (read EXCLUSIVELY inside Canvas onDraw -> ZERO recompositions!)
    val moveProgress = remember { Animatable(1f) }
    val rippleProgress = remember { Animatable(1f) }
    val snapProgress = remember { Animatable(1f) }
    val selectedPop = remember { Animatable(1f) }

    // Drag states (read EXCLUSIVELY inside Canvas onDraw -> ZERO recompositions while dragging!)
    val dragFromSquareState = remember { mutableStateOf<Square?>(null) }
    val dragPieceState = remember { mutableStateOf<Piece?>(null) }
    val dragFingerOffsetState = remember { mutableStateOf(Offset.Zero) }
    val dragHoverSquareState = remember { mutableStateOf<Square?>(null) }
    val dragLegalDestsState = remember { mutableStateOf<Set<Square>>(emptySet()) }
    // Tiny invalidation tick only bumped when a non-Animatable overlay reference clears
    val overlayTick = remember { mutableIntStateOf(0) }

    // Pre-allocated normalized shadow brush (drawn inside withTransform -> zero per-frame allocations!)
    val pieceGroundShadowBrush = remember {
        Brush.radialGradient(
            colors = listOf(Color(0xFF150C05).copy(alpha = 0.44f), Color(0xFF150C05).copy(alpha = 0.14f), Color.Transparent),
            center = Offset.Zero,
            radius = 1f
        )
    }

    LaunchedEffect(selectedSquare) {
        if (selectedSquare != null) {
            selectedPop.snapTo(1f)
            selectedPop.animateTo(1.095f, spring(dampingRatio = 0.56f, stiffness = 460f))
        } else {
            selectedPop.snapTo(1f)
        }
    }

    LaunchedEffect(slideGenSnapshot) {
        if (slideGenSnapshot == 0) return@LaunchedEffect

        if (animState.activeSlides.isNotEmpty()) {
            moveProgress.snapTo(0f)
            animState.animatingSlideGeneration = slideGenSnapshot
            moveProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = animState.slideDurationMs, easing = SmoothGlideEasing)
            )
            if (animState.slideGeneration == slideGenSnapshot) {
                animState.activeSlides = emptyList()
                animState.capturedFade = null
                val rippleSq = animState.pendingRippleAfterSlide
                animState.pendingRippleAfterSlide = null
                if (rippleSq != null) {
                    animState.landingRippleSquare = rippleSq
                    rippleProgress.snapTo(0f)
                    overlayTick.intValue++
                    rippleProgress.animateTo(1f, tween(260, easing = FastOutSlowInEasing))
                    if (animState.slideGeneration == slideGenSnapshot) {
                        animState.landingRippleSquare = null
                        overlayTick.intValue++
                    }
                } else {
                    overlayTick.intValue++
                }
            }
        } else if (animState.pendingRippleImmediately && animState.landingRippleSquare != null) {
            animState.animatingSlideGeneration = slideGenSnapshot
            animState.pendingRippleImmediately = false
            rippleProgress.snapTo(0f)
            overlayTick.intValue++
            rippleProgress.animateTo(1f, tween(250, easing = FastOutSlowInEasing))
            if (animState.slideGeneration == slideGenSnapshot) {
                animState.landingRippleSquare = null
                animState.capturedFade = null
                overlayTick.intValue++
            }
        } else {
            animState.animatingSlideGeneration = slideGenSnapshot
            moveProgress.snapTo(1f)
            rippleProgress.snapTo(1f)
        }
    }

    // Only allocate infinite pulse transitions when check/hint is actually visible!
    val needsPulse = kingInCheckSquare != null || hintSquare != null || hintArrow != null
    val pulseProvider: () -> Float = if (needsPulse) {
        val transition = rememberInfiniteTransition(label = "board_pulse")
        val pulseState = transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(700, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "board_pulse_val"
        )
        remember(pulseState) { { pulseState.value } }
    } else {
        remember { { 0.5f } }
    }

    val dragSlopPx = remember(density) { with(density) { 8.dp.toPx() } }

    // Always render chessboard Left-To-Right per international FIDE standard
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .shadow(
                    elevation = 16.dp,
                    shape = RoundedCornerShape(16.dp),
                    ambientColor = Color(0xFF1A1008),
                    spotColor = Color(0xFF1A1008)
                )
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.linearGradient(
                        0.0f to boardTheme.frameLight,
                        0.5f to boardTheme.frameDark,
                        1.0f to Color(0xFF160E08)
                    )
                )
                .border(1.5.dp, boardTheme.frameDark, RoundedCornerShape(16.dp))
                .padding(1.5.dp)
                .border(0.8.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(14.5.dp))
                .padding(6.5.dp)
                .semantics { contentDescription = "صفحه شطرنج" }
                .testTag("chess_board")
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(9.dp))
                    .border(1.5.dp, boardTheme.inlayColor.copy(alpha = 0.78f), RoundedCornerShape(9.dp))
                    .pointerInput(isFlipped, isDraggable) {
                        val cellPx = size.width / 8f

                        fun offsetToSquare(pos: Offset): Square? {
                            if (pos.x < 0f || pos.y < 0f || pos.x >= size.width || pos.y >= size.height) return null
                            val dCol = floor(pos.x / cellPx).toInt().coerceIn(0, 7)
                            val dRow = floor(pos.y / cellPx).toInt().coerceIn(0, 7)
                            val row = if (isFlipped) 7 - dRow else dRow
                            val col = if (isFlipped) 7 - dCol else dCol
                            return Square(row, col)
                        }

                        fun squareCenterPx(sq: Square): Offset {
                            val dRow = if (isFlipped) 7 - sq.row else sq.row
                            val dCol = if (isFlipped) 7 - sq.col else sq.col
                            return Offset((dCol + 0.5f) * cellPx, (dRow + 0.5f) * cellPx)
                        }

                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            val startSq = offsetToSquare(down.position) ?: return@awaitEachGesture
                            val startPos = down.position
                            val curBoard = latestBoard
                            val piece = curBoard.pieceAt(startSq)
                            val canDrag = isDraggable && piece != null && piece.color == curBoard.turn

                            // Claim down immediately on movable pieces so parent verticalScroll
                            // never steals vertical pawn/rook/queen drags!
                            if (canDrag) {
                                down.consume()
                            }

                            var dragged = false
                            var dragLegal: Set<Square> = emptySet()
                            var lastPos = down.position

                            while (true) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                lastPos = change.position

                                if (!change.pressed) {
                                    if (dragged && canDrag && piece != null) {
                                        val targetSq = offsetToSquare(lastPos)
                                        val valid = targetSq != null && targetSq in dragLegal
                                        val liftOffsetPx = cellPx * 0.34f
                                        val releaseCenter = Offset(lastPos.x, lastPos.y - liftOffsetPx)

                                        dragFromSquareState.value = null
                                        dragPieceState.value = null
                                        dragHoverSquareState.value = null
                                        dragLegalDestsState.value = emptySet()

                                        val isPromo = valid && targetSq != null &&
                                            piece.type == PieceType.PAWN && (targetSq.row == 0 || targetSq.row == 7)

                                        if (valid && targetSq != null && !isPromo) {
                                            animState.skipNextSlide = true
                                            val snapGen = ++animState.snapGeneration
                                            animState.returnHiddenSquare = targetSq
                                            animState.returnSnapAnim = ReturnSnapAnim(
                                                startPx = releaseCenter,
                                                endPx = squareCenterPx(targetSq),
                                                piece = piece,
                                                isInvalidReturn = false
                                            )
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            latestOnDragMove?.invoke(startSq, targetSq)
                                            scope.launch {
                                                snapProgress.snapTo(0f)
                                                animState.animatingSnapGeneration = snapGen
                                                snapProgress.animateTo(1f, tween(90, easing = SmoothGlideEasing))
                                                if (animState.snapGeneration == snapGen) {
                                                    animState.returnSnapAnim = null
                                                    animState.returnHiddenSquare = null
                                                    overlayTick.intValue++
                                                }
                                            }
                                        } else {
                                            val snapGen = ++animState.snapGeneration
                                            animState.returnHiddenSquare = startSq
                                            animState.returnSnapAnim = ReturnSnapAnim(
                                                startPx = releaseCenter,
                                                endPx = squareCenterPx(startSq),
                                                piece = piece,
                                                isInvalidReturn = !isPromo
                                            )
                                            if (isPromo && targetSq != null) {
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                latestOnDragMove?.invoke(startSq, targetSq)
                                            }
                                            scope.launch {
                                                snapProgress.snapTo(0f)
                                                animState.animatingSnapGeneration = snapGen
                                                snapProgress.animateTo(1f, tween(160, easing = SmoothGlideEasing))
                                                if (animState.snapGeneration == snapGen) {
                                                    animState.returnSnapAnim = null
                                                    animState.returnHiddenSquare = null
                                                    overlayTick.intValue++
                                                }
                                            }
                                        }
                                    } else if (!change.isConsumed || canDrag) {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        latestOnSquareClick(startSq)
                                    }
                                    break
                                }

                                if (change.positionChanged()) {
                                    if (!dragged && canDrag && piece != null) {
                                        val dist = hypot(lastPos.x - startPos.x, lastPos.y - startPos.y)
                                        if (dist > dragSlopPx) {
                                            dragged = true
                                            dragLegal = curBoard.legalMovesFrom(startSq).map { it.to }.toSet()
                                            dragFromSquareState.value = startSq
                                            dragPieceState.value = piece
                                            dragLegalDestsState.value = dragLegal
                                            dragFingerOffsetState.value = lastPos
                                            dragHoverSquareState.value = offsetToSquare(lastPos)
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        }
                                    }
                                    if (dragged) {
                                        dragFingerOffsetState.value = lastPos
                                        dragHoverSquareState.value = offsetToSquare(lastPos)
                                        change.consume()
                                    }
                                }
                            }
                        }
                    }
            ) {
                val boardPx = remember(maxWidth, density) {
                    with(density) { maxWidth.toPx() }.roundToInt().coerceAtLeast(64)
                }
                val cellPx = boardPx / 8f
                val pieceBitmapPx = remember(cellPx) {
                    // Supersample at 1.24x so lifted/dragged pieces stay razor-sharp with zero blur
                    ceil(cellPx * 1.24f).toInt().coerceIn(48, 320)
                }

                // Pre-warm background and all 12 piece bitmaps once per size/theme
                val bgBitmap = remember(boardTheme, isFlipped, boardPx) {
                    bgCache.get(boardTheme, isFlipped, boardPx)
                }
                remember(pieceBitmapPx) {
                    ChessPieceBitmapCache.warmAll(pieceBitmapPx, showShadow = false)
                    true
                }

                // Layer 1: Single static cached wood/stone board + coordinates texture
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawImage(
                        image = bgBitmap,
                        dstOffset = IntOffset.Zero,
                        dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt()),
                        filterQuality = FilterQuality.Low
                    )
                }

                // Layer 2: GPU-composited dynamic game layer (zero recomposition during drags & glides!)
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer()
                ) {
                    // Observe overlay invalidation tick purely inside draw phase
                    @Suppress("UNUSED_VARIABLE")
                    val tick = overlayTick.intValue

                    val cw = size.width / 8f
                    val ch = size.height / 8f
                    val basePieceDrawPx = cw * 0.92f
                    val pulseT = if (needsPulse) pulseProvider() else 0.5f

                    fun displayRow(row: Int) = if (isFlipped) 7 - row else row
                    fun displayCol(col: Int) = if (isFlipped) 7 - col else col
                    fun centerOf(sq: Square): Offset = Offset(
                        (displayCol(sq.col) + 0.5f) * cw,
                        (displayRow(sq.row) + 0.5f) * ch
                    )

                    val activeDragFrom = dragFromSquareState.value
                    val activeDragPiece = dragPieceState.value
                    val activeDragHover = dragHoverSquareState.value
                    val activeDragLegal = dragLegalDestsState.value
                    val effectiveLegalDests = if (activeDragFrom != null) activeDragLegal else legalDestinations

                    val slides = animState.activeSlides
                    val captured = animState.capturedFade
                    val rippleSq = animState.landingRippleSquare
                    val returnSnap = animState.returnSnapAnim
                    val returnHidden = animState.returnHiddenSquare

                    // Zero-flash guard: frame 0 before LaunchedEffect starts always evaluates at t = 0f!
                    val slideT = if (animState.slideGeneration != animState.animatingSlideGeneration) {
                        0f
                    } else {
                        moveProgress.value
                    }
                    val snapT = if (animState.snapGeneration != animState.animatingSnapGeneration) {
                        0f
                    } else {
                        snapProgress.value
                    }

                    // 2a. Square overlays (last move, selected, drag hover, check glow, hint border)
                    if (lastMove != null) {
                        val fLight = (lastMove.from.row + lastMove.from.col) % 2 == 0
                        val tLight = (lastMove.to.row + lastMove.to.col) % 2 == 0
                        drawRect(
                            color = (if (fLight) BoardLastMoveLight else BoardLastMoveDark).copy(alpha = 0.58f),
                            topLeft = Offset(displayCol(lastMove.from.col) * cw, displayRow(lastMove.from.row) * ch),
                            size = Size(cw + 0.5f, ch + 0.5f)
                        )
                        drawRect(
                            color = (if (tLight) BoardLastMoveLight else BoardLastMoveDark).copy(alpha = 0.58f),
                            topLeft = Offset(displayCol(lastMove.to.col) * cw, displayRow(lastMove.to.row) * ch),
                            size = Size(cw + 0.5f, ch + 0.5f)
                        )
                    }

                    val highlightSel = activeDragFrom ?: selectedSquare
                    if (highlightSel != null) {
                        drawRect(
                            color = BoardSelectedSquare.copy(alpha = 0.68f),
                            topLeft = Offset(displayCol(highlightSel.col) * cw, displayRow(highlightSel.row) * ch),
                            size = Size(cw + 0.5f, ch + 0.5f)
                        )
                    }

                    if (activeDragHover != null && activeDragHover in activeDragLegal) {
                        val hx = displayCol(activeDragHover.col) * cw
                        val hy = displayRow(activeDragHover.row) * ch
                        drawRect(
                            color = BoardSelectedSquare.copy(alpha = 0.86f),
                            topLeft = Offset(hx, hy),
                            size = Size(cw + 0.5f, ch + 0.5f)
                        )
                        val bStroke = cw * 0.058f
                        drawRect(
                            color = Color.White.copy(alpha = 0.90f),
                            topLeft = Offset(hx + bStroke * 0.5f, hy + bStroke * 0.5f),
                            size = Size(cw - bStroke, ch - bStroke),
                            style = Stroke(width = bStroke)
                        )
                    }

                    if (kingInCheckSquare != null) {
                        val kc = centerOf(kingInCheckSquare)
                        val glowAlpha = 0.68f + 0.32f * pulseT
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    BoardCheckGlow.copy(alpha = 0.94f * glowAlpha),
                                    BoardCheckGlow.copy(alpha = 0.35f * glowAlpha),
                                    Color.Transparent
                                ),
                                center = kc,
                                radius = cw * 0.62f
                            ),
                            radius = cw * 0.62f,
                            center = kc
                        )
                    }

                    if (hintSquare != null) {
                        val hx = displayCol(hintSquare.col) * cw
                        val hy = displayRow(hintSquare.row) * ch
                        val hStroke = cw * 0.068f
                        drawRect(
                            color = BoardMissedArrow.copy(alpha = 0.48f + 0.48f * pulseT),
                            topLeft = Offset(hx + hStroke * 0.5f, hy + hStroke * 0.5f),
                            size = Size(cw - hStroke, ch - hStroke),
                            style = Stroke(width = hStroke)
                        )
                    }

                    // 2b. Static pieces (GPU bitmap blit + grounded board contact shadow)
                    val selScale = selectedPop.value
                    for (r in 0..7) {
                        for (c in 0..7) {
                            val piece = board.pieceAt(r, c) ?: continue
                            val sq = Square(r, c)

                            if (sq == activeDragFrom || sq == returnHidden) continue
                            var hiddenBySlide = false
                            for (i in slides.indices) {
                                if (slides[i].to == sq) {
                                    hiddenBySlide = true
                                    break
                                }
                            }
                            if (hiddenBySlide) continue

                            val center = centerOf(sq)
                            val isSel = activeDragFrom == null && selectedSquare == sq
                            val s = if (isSel) selScale else 1f
                            val liftY = if (isSel) -cw * 0.055f * ((selScale - 1f) / 0.095f).coerceIn(0f, 1f) else 0f

                            drawPieceGroundShadow(
                                brush = pieceGroundShadowBrush,
                                centerX = center.x,
                                centerY = center.y + basePieceDrawPx * 0.39f,
                                radiusX = basePieceDrawPx * (if (isSel) 0.43f else 0.40f),
                                radiusY = basePieceDrawPx * (if (isSel) 0.080f else 0.068f),
                                alpha = if (isSel) 0.78f else 0.92f
                            )
                            drawCachedPiece(
                                piece = piece,
                                bitmapPx = pieceBitmapPx,
                                centerX = center.x,
                                centerY = center.y + liftY,
                                drawSize = basePieceDrawPx,
                                scale = s,
                                alpha = 1f
                            )
                        }
                    }

                    // 2c. Graceful captured piece fade-out (including en passant)
                    if (captured != null) {
                        val cCenter = centerOf(captured.square)
                        val fadeT = (slideT * 1.45f).coerceIn(0f, 1f)
                        val alpha = 1f - fadeT
                        if (alpha > 0.01f) {
                            drawCachedPiece(
                                piece = captured.piece,
                                bitmapPx = pieceBitmapPx,
                                centerX = cCenter.x,
                                centerY = cCenter.y,
                                drawSize = basePieceDrawPx,
                                scale = 1f - 0.26f * fadeT,
                                alpha = alpha
                            )
                        }
                    }

                    // 2d. Legal destination dots / capture rings
                    if (effectiveLegalDests.isNotEmpty()) {
                        for (dest in effectiveLegalDests) {
                            val dc = centerOf(dest)
                            val hasPiece = board.pieceAt(dest) != null || (lastMove != null && board.enPassantTarget == dest)
                            if (hasPiece) {
                                drawCircle(
                                    color = Color(0xFF14523D).copy(alpha = 0.22f),
                                    radius = cw * 0.455f,
                                    center = dc,
                                    style = Stroke(width = cw * 0.115f)
                                )
                                drawCircle(
                                    color = Color(0xFF1A6149).copy(alpha = 0.62f),
                                    radius = cw * 0.435f,
                                    center = dc,
                                    style = Stroke(width = cw * 0.082f)
                                )
                            } else {
                                drawCircle(
                                    color = Color.Black.copy(alpha = 0.12f),
                                    radius = cw * 0.17f,
                                    center = dc
                                )
                                drawCircle(
                                    color = Color(0xFF195A44).copy(alpha = 0.56f),
                                    radius = cw * 0.15f,
                                    center = dc
                                )
                            }
                        }
                    }

                    // 2e. Subtle landing ripple ring
                    if (rippleSq != null) {
                        val rt = rippleProgress.value
                        val rAlpha = (1f - rt) * (if (animState.landingWasCapture) 0.72f else 0.46f)
                        if (rAlpha > 0.01f) {
                            val rc = centerOf(rippleSq)
                            val rColor = (if (animState.landingWasCapture) Color(0xFFE09F3E) else Color.White).copy(alpha = rAlpha)
                            val radius = cw * (0.28f + 0.28f * rt)
                            val strokeW = (1f - rt) * cw * (if (animState.landingWasCapture) 0.105f else 0.068f)
                            if (strokeW > 0.5f) {
                                drawCircle(color = rColor, radius = radius, center = rc, style = Stroke(width = strokeW))
                            }
                        }
                    }

                    // 2f. Silky sub-pixel sliding pieces (king + rook simultaneously for castling!)
                    if (slides.isNotEmpty()) {
                        val arc = sin(slideT * PI).toFloat()
                        val liftScale = 1f + 0.11f * arc
                        val liftOffsetY = -cw * 0.09f * arc
                        for (i in slides.indices) {
                            val slide = slides[i]
                            val fromC = centerOf(slide.from)
                            val toC = centerOf(slide.to)
                            val curX = fromC.x + (toC.x - fromC.x) * slideT
                            val curY = fromC.y + (toC.y - fromC.y) * slideT

                            // Shadow stays grounded on the board, spreads slightly and softens under lifted piece
                            drawPieceGroundShadow(
                                brush = pieceGroundShadowBrush,
                                centerX = curX,
                                centerY = curY + basePieceDrawPx * (0.39f + 0.07f * arc),
                                radiusX = basePieceDrawPx * (0.40f + 0.10f * arc),
                                radiusY = basePieceDrawPx * (0.068f + 0.032f * arc),
                                alpha = 0.88f - 0.28f * arc
                            )
                            drawCachedPiece(
                                piece = slide.piece,
                                bitmapPx = pieceBitmapPx,
                                centerX = curX,
                                centerY = curY + liftOffsetY,
                                drawSize = basePieceDrawPx,
                                scale = liftScale,
                                alpha = 1f
                            )
                        }
                    }

                    // 2g. Smooth drag-release drop-snap / invalid spring-back
                    if (returnSnap != null) {
                        val curX = returnSnap.startPx.x + (returnSnap.endPx.x - returnSnap.startPx.x) * snapT
                        val curY = returnSnap.startPx.y + (returnSnap.endPx.y - returnSnap.startPx.y) * snapT
                        val liftFrac = 1f - snapT
                        val s = 1f + 0.18f * liftFrac

                        drawPieceGroundShadow(
                            brush = pieceGroundShadowBrush,
                            centerX = curX,
                            centerY = curY + basePieceDrawPx * (0.39f + 0.14f * liftFrac),
                            radiusX = basePieceDrawPx * (0.40f + 0.12f * liftFrac),
                            radiusY = basePieceDrawPx * (0.068f + 0.042f * liftFrac),
                            alpha = 0.90f - 0.30f * liftFrac
                        )
                        drawCachedPiece(
                            piece = returnSnap.piece,
                            bitmapPx = pieceBitmapPx,
                            centerX = curX,
                            centerY = curY,
                            drawSize = basePieceDrawPx,
                            scale = s,
                            alpha = 1f
                        )
                    }

                    // 2h. Floating dragged piece following finger at true sub-pixel Float precision
                    if (activeDragPiece != null) {
                        val finger = dragFingerOffsetState.value
                        val liftOffsetPx = cw * 0.34f
                        val pieceCenterX = finger.x
                        val pieceCenterY = finger.y - liftOffsetPx

                        drawPieceGroundShadow(
                            brush = pieceGroundShadowBrush,
                            centerX = finger.x,
                            centerY = finger.y + cw * 0.08f,
                            radiusX = cw * 0.44f,
                            radiusY = cw * 0.13f,
                            alpha = 0.62f
                        )
                        drawCachedPiece(
                            piece = activeDragPiece,
                            bitmapPx = pieceBitmapPx,
                            centerX = pieceCenterX,
                            centerY = pieceCenterY,
                            drawSize = basePieceDrawPx,
                            scale = 1.24f,
                            alpha = 1f
                        )
                    }

                    // 2i. Hint / missed-move arrow overlay
                    if (hintArrow != null) {
                        drawBoardArrow(
                            hintArrow = hintArrow,
                            cellW = cw,
                            alpha = 0.72f + 0.24f * pulseT,
                            centerOf = ::centerOf
                        )
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawPieceGroundShadow(
    brush: Brush,
    centerX: Float,
    centerY: Float,
    radiusX: Float,
    radiusY: Float,
    alpha: Float
) {
    withTransform({
        translate(left = centerX, top = centerY)
        scale(scaleX = radiusX, scaleY = radiusY, pivot = Offset.Zero)
    }) {
        drawCircle(
            brush = brush,
            radius = 1f,
            center = Offset.Zero,
            alpha = alpha
        )
    }
}

private fun DrawScope.drawCachedPiece(
    piece: Piece,
    bitmapPx: Int,
    centerX: Float,
    centerY: Float,
    drawSize: Float,
    scale: Float,
    alpha: Float
) {
    val bmp = ChessPieceBitmapCache.get(piece, bitmapPx, showShadow = false)
    val dstPx = drawSize.roundToInt().coerceAtLeast(1)
    val half = dstPx / 2
    withTransform({
        translate(left = centerX, top = centerY)
        scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero)
    }) {
        drawImage(
            image = bmp,
            srcOffset = IntOffset.Zero,
            srcSize = IntSize(bmp.width, bmp.height),
            dstOffset = IntOffset(-half, -half),
            dstSize = IntSize(dstPx, dstPx),
            alpha = alpha,
            filterQuality = FilterQuality.Low
        )
    }
}

private fun DrawScope.drawBoardArrow(
    hintArrow: BoardArrow,
    cellW: Float,
    alpha: Float,
    centerOf: (Square) -> Offset
) {
    val start = centerOf(hintArrow.from)
    val end = centerOf(hintArrow.to)
    val angle = atan2(end.y - start.y, end.x - start.x)
    val headLength = cellW * 0.40f
    val headAngle = 0.52f
    val color = (if (hintArrow.isMissedHighlight) BoardMissedArrow else BoardHintArrow).copy(alpha = alpha)
    val shadow = Color(0xFF1A1006).copy(alpha = 0.34f * alpha)
    val lineEnd = Offset(end.x - headLength * 0.62f * cos(angle), end.y - headLength * 0.62f * sin(angle))
    val arrowHead = Path().apply {
        moveTo(end.x, end.y)
        lineTo(end.x - headLength * cos(angle - headAngle), end.y - headLength * sin(angle - headAngle))
        lineTo(end.x - headLength * cos(angle + headAngle), end.y - headLength * sin(angle + headAngle))
        close()
    }
    val shadowShift = Offset(cellW * 0.03f, cellW * 0.045f)
    drawLine(shadow, start + shadowShift, lineEnd + shadowShift, strokeWidth = cellW * 0.16f, cap = StrokeCap.Round)
    drawCircle(shadow, radius = cellW * 0.16f, center = start + shadowShift)
    drawCircle(color, radius = cellW * 0.16f, center = start)
    drawLine(color, start, lineEnd, strokeWidth = cellW * 0.155f, cap = StrokeCap.Round)
    drawPath(arrowHead, color)
}
