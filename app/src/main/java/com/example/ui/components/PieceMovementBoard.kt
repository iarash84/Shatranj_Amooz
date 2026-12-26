package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.chess.ChessBoard
import com.example.chess.Move
import com.example.chess.MoveShapeKind
import com.example.chess.Piece
import com.example.chess.PieceType
import com.example.chess.Square
import com.example.data.BoardTheme
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sign
import kotlin.math.sin

private val MoveGuideGreen = Color(0xFF1F9D68)
private val CaptureGuideRed = Color(0xFFD94A3D)
private val StarGold = Color(0xFFF5B727)
private val StarGoldStroke = Color(0xFF8C5800)
private val HintCyan = Color(0xFF1E88E5)
private val GuideGlideEasing = CubicBezierEasing(0.18f, 0.88f, 0.24f, 1.0f)

private data class ConfettiParticle(
    val angleRad: Float,
    val speed: Float,
    val sizeRatio: Float,
    val color: Color,
    val isStar: Boolean
)

/**
 * Compact 5x5 movement-pattern badge displayed inside each piece selector card
 * and quiz prompts so kids recognize +, ×, star, L, pawn-step, and king-ring instantly.
 */
@Composable
fun MiniMoveShapeBadge(
    shapeKind: MoveShapeKind,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val step = w * 0.2f
        val stroke = w * 0.085f
        val captureRed = Color(0xFFD94A3D)

        drawRoundRect(
            color = accentColor.copy(alpha = 0.12f),
            cornerRadius = CornerRadius(w * 0.22f, w * 0.22f)
        )

        when (shapeKind) {
            MoveShapeKind.PAWN_STEP -> {
                drawLine(accentColor, Offset(cx, cy + step * 0.9f), Offset(cx, cy - step * 1.1f), strokeWidth = stroke, cap = StrokeCap.Round)
                drawCircle(accentColor, radius = w * 0.09f, center = Offset(cx, cy - step * 1.1f))
                drawLine(captureRed, Offset(cx, cy + step * 0.1f), Offset(cx - step * 1.0f, cy - step * 0.9f), strokeWidth = stroke * 0.85f, cap = StrokeCap.Round)
                drawLine(captureRed, Offset(cx, cy + step * 0.1f), Offset(cx + step * 1.0f, cy - step * 0.9f), strokeWidth = stroke * 0.85f, cap = StrokeCap.Round)
                drawCircle(captureRed, radius = w * 0.075f, center = Offset(cx - step * 1.0f, cy - step * 0.9f))
                drawCircle(captureRed, radius = w * 0.075f, center = Offset(cx + step * 1.0f, cy - step * 0.9f))
            }
            MoveShapeKind.ROOK_PLUS -> {
                val r = step * 1.55f
                drawLine(accentColor, Offset(cx - r, cy), Offset(cx + r, cy), strokeWidth = stroke, cap = StrokeCap.Round)
                drawLine(accentColor, Offset(cx, cy - r), Offset(cx, cy + r), strokeWidth = stroke, cap = StrokeCap.Round)
                drawCircle(accentColor, radius = w * 0.12f, center = Offset(cx, cy))
            }
            MoveShapeKind.BISHOP_CROSS -> {
                val r = step * 1.32f
                drawLine(accentColor, Offset(cx - r, cy - r), Offset(cx + r, cy + r), strokeWidth = stroke, cap = StrokeCap.Round)
                drawLine(accentColor, Offset(cx - r, cy + r), Offset(cx + r, cy - r), strokeWidth = stroke, cap = StrokeCap.Round)
                drawCircle(accentColor, radius = w * 0.12f, center = Offset(cx, cy))
            }
            MoveShapeKind.QUEEN_STAR -> {
                val r1 = step * 1.5f
                val r2 = step * 1.15f
                drawLine(accentColor, Offset(cx - r1, cy), Offset(cx + r1, cy), strokeWidth = stroke * 0.82f, cap = StrokeCap.Round)
                drawLine(accentColor, Offset(cx, cy - r1), Offset(cx, cy + r1), strokeWidth = stroke * 0.82f, cap = StrokeCap.Round)
                drawLine(accentColor, Offset(cx - r2, cy - r2), Offset(cx + r2, cy + r2), strokeWidth = stroke * 0.82f, cap = StrokeCap.Round)
                drawLine(accentColor, Offset(cx - r2, cy + r2), Offset(cx + r2, cy - r2), strokeWidth = stroke * 0.82f, cap = StrokeCap.Round)
                drawCircle(accentColor, radius = w * 0.13f, center = Offset(cx, cy))
            }
            MoveShapeKind.KNIGHT_L -> {
                val start = Offset(cx - step * 0.65f, cy + step * 1.1f)
                val corner = Offset(cx - step * 0.65f, cy - step * 1.0f)
                val end = Offset(cx + step * 0.9f, cy - step * 1.0f)
                val path = Path().apply {
                    moveTo(start.x, start.y)
                    lineTo(corner.x, corner.y)
                    lineTo(end.x, end.y)
                }
                drawPath(
                    path = path,
                    color = accentColor,
                    style = Stroke(width = stroke * 1.1f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
                drawCircle(accentColor, radius = w * 0.1f, center = start)
                drawCircle(captureRed, radius = w * 0.11f, center = end)
            }
            MoveShapeKind.KING_RING -> {
                val r = step * 1.18f
                for (i in 0 until 8) {
                    val ang = (i * 45.0) * PI / 180.0
                    val x = cx + cos(ang).toFloat() * r
                    val y = cy + sin(ang).toFloat() * r
                    drawCircle(accentColor, radius = w * 0.068f, center = Offset(x, y))
                }
                drawCircle(accentColor, radius = w * 0.14f, center = Offset(cx, cy))
            }
        }
    }
}

/**
 * Interactive educational board supporting BOTH tap and drag-and-drop,
 * bold movement shapes (+, ×, star, L-jump, pawn arrow/captures, king 1-step ring),
 * optional challenge hint path, and a joyful confetti burst on success.
 */
@Composable
fun PieceMovementBoard(
    board: ChessBoard,
    focusSquare: Square,
    legalMoves: List<Move>,
    shapeKind: MoveShapeKind,
    boardTheme: BoardTheme,
    isChallengeMode: Boolean,
    challengeTargetSquare: Square?,
    challengeSolved: Boolean,
    showChallengeHint: Boolean,
    lastMove: Move?,
    wrongTapSquare: Square?,
    onSquareTap: (Square) -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val pulseTransition = rememberInfiniteTransition(label = "guide_pulse")
    val pulse by pulseTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "guide_pulse_value"
    )

    val glideProgress = remember { Animatable(1f) }
    var glidingPiece by remember { mutableStateOf<Piece?>(null) }
    var glideFrom by remember { mutableStateOf<Square?>(null) }
    var glideTo by remember { mutableStateOf<Square?>(null) }
    var lastKnightArc by remember { mutableStateOf<Pair<Square, Square>?>(null) }

    val confettiProgress = remember { Animatable(0f) }
    val confettiParticles = remember {
        val colors = listOf(
            Color(0xFFF5B727),
            Color(0xFF1F9D68),
            Color(0xFF2196F3),
            Color(0xFFE91E63),
            Color(0xFFFF7043)
        )
        List(18) { i ->
            val angle = (i * 20.0 + (i % 3) * 6.0) * PI / 180.0
            ConfettiParticle(
                angleRad = angle.toFloat(),
                speed = 0.85f + (i % 4) * 0.28f,
                sizeRatio = if (i % 2 == 0) 0.13f else 0.085f,
                color = colors[i % colors.size],
                isStar = i % 3 == 0
            )
        }
    }

    // Drag state for tactile pick-and-drop
    var draggingPiece by remember { mutableStateOf<Piece?>(null) }
    var dragFromSquare by remember { mutableStateOf<Square?>(null) }
    var dragFingerOffset by remember { mutableStateOf<Offset?>(null) }
    var dragHoverSquare by remember { mutableStateOf<Square?>(null) }

    val latestBoard by rememberUpdatedState(board)
    val latestFocus by rememberUpdatedState(focusSquare)
    val latestOnSquareTap by rememberUpdatedState(onSquareTap)
    val latestChallengeSolved by rememberUpdatedState(challengeSolved)
    val latestIsChallenge by rememberUpdatedState(isChallengeMode)

    LaunchedEffect(lastMove) {
        if (lastMove != null) {
            val moved = board.pieceAt(lastMove.to)
            if (moved != null) {
                glidingPiece = moved
                glideFrom = lastMove.from
                glideTo = lastMove.to
                lastKnightArc = if (moved.type == PieceType.KNIGHT) lastMove.from to lastMove.to else null
                glideProgress.snapTo(0f)
                glideProgress.animateTo(1f, tween(durationMillis = 320, easing = GuideGlideEasing))
                glidingPiece = null
                glideFrom = null
                glideTo = null
            }
        } else {
            lastKnightArc = null
        }
    }

    LaunchedEffect(challengeSolved) {
        if (challengeSolved) {
            confettiProgress.snapTo(0f)
            confettiProgress.animateTo(1f, tween(durationMillis = 1050, easing = LinearEasing))
        } else {
            confettiProgress.snapTo(0f)
        }
    }

    val pieceBitmapSizePx = with(density) { 80.dp.roundToPx() }.coerceIn(64, 160)
    LaunchedEffect(pieceBitmapSizePx) {
        ChessPieceBitmapCache.warmAll(pieceBitmapSizePx, showShadow = true)
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .shadow(elevation = 7.dp, shape = RoundedCornerShape(18.dp), clip = false)
                .clip(RoundedCornerShape(18.dp))
                .border(2.5.dp, boardTheme.frameDark, RoundedCornerShape(18.dp))
                .background(boardTheme.frameDark)
                .padding(4.dp)
                .testTag("piece_movement_board")
                .semantics {
                    contentDescription = "صفحه تعاملی آموزش حرکت مهره"
                }
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(13.dp))
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            val sqSize = size.width / 8f
                            val startCol = (down.position.x / sqSize).toInt().coerceIn(0, 7)
                            val startRow = (down.position.y / sqSize).toInt().coerceIn(0, 7)
                            val startSq = Square(startRow, startCol)
                            val pieceOnStart = latestBoard.pieceAt(startSq)
                            val canDrag = startSq == latestFocus &&
                                pieceOnStart != null &&
                                !(latestIsChallenge && latestChallengeSolved)

                            var dragged = false
                            var lastPos = down.position

                            while (true) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                lastPos = change.position
                                if (!change.pressed) {
                                    change.consume()
                                    break
                                }
                                if (canDrag) {
                                    val dist = hypot(
                                        change.position.x - down.position.x,
                                        change.position.y - down.position.y
                                    )
                                    if (dist > sqSize * 0.14f) {
                                        dragged = true
                                    }
                                    if (dragged) {
                                        change.consume()
                                        draggingPiece = pieceOnStart
                                        dragFromSquare = startSq
                                        dragFingerOffset = change.position
                                        val hc = (change.position.x / sqSize).toInt().coerceIn(0, 7)
                                        val hr = (change.position.y / sqSize).toInt().coerceIn(0, 7)
                                        dragHoverSquare = Square(hr, hc)
                                    }
                                }
                            }

                            if (dragged) {
                                val dropCol = (lastPos.x / sqSize).toInt().coerceIn(0, 7)
                                val dropRow = (lastPos.y / sqSize).toInt().coerceIn(0, 7)
                                val dropSq = Square(dropRow, dropCol)
                                draggingPiece = null
                                dragFromSquare = null
                                dragFingerOffset = null
                                dragHoverSquare = null
                                if (dropSq != startSq) {
                                    latestOnSquareTap(dropSq)
                                }
                            } else {
                                draggingPiece = null
                                dragFromSquare = null
                                dragFingerOffset = null
                                dragHoverSquare = null
                                latestOnSquareTap(startSq)
                            }
                        }
                    }
            ) {
                val sqSize = size.width / 8f
                val activePiece = board.pieceAt(focusSquare)
                val destMoves = if (isChallengeMode && challengeSolved) emptyList() else legalMoves

                // 1) Draw board squares
                for (r in 0..7) {
                    for (c in 0..7) {
                        val isLight = (r + c) % 2 == 0
                        drawRect(
                            color = if (isLight) boardTheme.lightSquare else boardTheme.darkSquare,
                            topLeft = Offset(c * sqSize, r * sqSize),
                            size = Size(sqSize + 0.5f, sqSize + 0.5f)
                        )
                    }
                }

                // 2) Focus square warm golden aura
                if (activePiece != null) {
                    val fc = Offset((focusSquare.col + 0.5f) * sqSize, (focusSquare.row + 0.5f) * sqSize)
                    drawRect(
                        color = StarGold.copy(alpha = 0.28f),
                        topLeft = Offset(focusSquare.col * sqSize, focusSquare.row * sqSize),
                        size = Size(sqSize, sqSize)
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(StarGold.copy(alpha = 0.45f), Color.Transparent),
                            center = fc,
                            radius = sqSize * 0.68f
                        ),
                        center = fc,
                        radius = sqSize * 0.68f
                    )
                }

                // 3) Hover target highlight while dragging
                val hover = dragHoverSquare
                if (draggingPiece != null && hover != null) {
                    val isLegalHover = destMoves.any { it.to == hover }
                    drawRect(
                        color = (if (isLegalHover) MoveGuideGreen else CaptureGuideRed).copy(alpha = 0.30f),
                        topLeft = Offset(hover.col * sqSize, hover.row * sqSize),
                        size = Size(sqSize, sqSize)
                    )
                    drawRect(
                        color = (if (isLegalHover) MoveGuideGreen else CaptureGuideRed).copy(alpha = 0.78f),
                        topLeft = Offset(hover.col * sqSize + sqSize * 0.04f, hover.row * sqSize + sqSize * 0.04f),
                        size = Size(sqSize * 0.92f, sqSize * 0.92f),
                        style = Stroke(width = sqSize * 0.07f)
                    )
                }

                // 4) Challenge target highlight
                if (isChallengeMode && challengeTargetSquare != null && !challengeSolved) {
                    drawRect(
                        color = StarGold.copy(alpha = 0.34f),
                        topLeft = Offset(challengeTargetSquare.col * sqSize, challengeTargetSquare.row * sqSize),
                        size = Size(sqSize, sqSize)
                    )
                }

                // 5) Wrong tap soft coral highlight
                if (wrongTapSquare != null) {
                    drawRect(
                        color = CaptureGuideRed.copy(alpha = 0.38f),
                        topLeft = Offset(wrongTapSquare.col * sqSize, wrongTapSquare.row * sqSize),
                        size = Size(sqSize, sqSize)
                    )
                }

                // 6) Last Knight jump L-trail
                val knightTrail = lastKnightArc
                if (knightTrail != null && !isChallengeMode) {
                    drawLPath(
                        from = knightTrail.first,
                        to = knightTrail.second,
                        sqSize = sqSize,
                        color = StarGold.copy(alpha = 0.65f),
                        strokeWidth = sqSize * 0.09f,
                        dashed = false
                    )
                }

                // 7) Bold movement paths in Explore mode
                if (!isChallengeMode && activePiece != null && destMoves.isNotEmpty()) {
                    drawMovementPatternPaths(
                        from = focusSquare,
                        moves = destMoves,
                        board = board,
                        shapeKind = shapeKind,
                        sqSize = sqSize
                    )
                }

                // 8) Visual Hint Path in Challenge Mode when child requests a hint
                if (isChallengeMode && showChallengeHint && challengeTargetSquare != null && !challengeSolved) {
                    val hintDash = PathEffect.dashPathEffect(floatArrayOf(sqSize * 0.16f, sqSize * 0.10f), 0f)
                    if (shapeKind == MoveShapeKind.KNIGHT_L) {
                        drawLPath(
                            from = focusSquare,
                            to = challengeTargetSquare,
                            sqSize = sqSize,
                            color = HintCyan.copy(alpha = 0.88f),
                            strokeWidth = sqSize * 0.10f,
                            dashed = true
                        )
                    } else {
                        val s = Offset((focusSquare.col + 0.5f) * sqSize, (focusSquare.row + 0.5f) * sqSize)
                        val e = Offset((challengeTargetSquare.col + 0.5f) * sqSize, (challengeTargetSquare.row + 0.5f) * sqSize)
                        val angle = atan2(e.y - s.y, e.x - s.x)
                        val startPt = Offset(s.x + cos(angle) * sqSize * 0.25f, s.y + sin(angle) * sqSize * 0.25f)
                        val tipPt = Offset(e.x - cos(angle) * sqSize * 0.22f, e.y - sin(angle) * sqSize * 0.22f)
                        drawLine(
                            color = HintCyan.copy(alpha = 0.88f),
                            start = startPt,
                            end = tipPt,
                            strokeWidth = sqSize * 0.10f,
                            cap = StrokeCap.Round,
                            pathEffect = hintDash
                        )
                        drawArrowHead(tipPt, angle, sqSize * 0.24f, HintCyan)
                    }
                }

                // 9) Destination dots in Explore mode
                if (!isChallengeMode) {
                    for (m in destMoves) {
                        val targetPiece = board.pieceAt(m.to)
                        val isCapture = targetPiece != null && targetPiece.color != activePiece?.color
                        val center = Offset((m.to.col + 0.5f) * sqSize, (m.to.row + 0.5f) * sqSize)
                        if (isCapture) {
                            drawCircle(
                                color = CaptureGuideRed.copy(alpha = 0.92f),
                                radius = sqSize * 0.42f * (0.95f + 0.05f * pulse),
                                center = center,
                                style = Stroke(width = sqSize * 0.095f)
                            )
                        } else {
                            drawCircle(
                                color = Color.White.copy(alpha = 0.88f),
                                radius = sqSize * 0.20f * (0.94f + 0.06f * pulse),
                                center = center
                            )
                            drawCircle(
                                color = MoveGuideGreen,
                                radius = sqSize * 0.15f * (0.94f + 0.06f * pulse),
                                center = center
                            )
                        }
                    }
                }

                // 10) Static pieces
                val pad = sqSize * 0.05f
                val drawSize = (sqSize - pad * 2f).roundToInt().coerceAtLeast(1)
                for (r in 0..7) {
                    for (c in 0..7) {
                        val sq = Square(r, c)
                        if (glidingPiece != null && sq == glideTo) continue
                        if (draggingPiece != null && sq == dragFromSquare) continue
                        val p = board.pieceAt(sq) ?: continue
                        val bmp = ChessPieceBitmapCache.get(p, pieceBitmapSizePx, showShadow = true)
                        drawImage(
                            image = bmp,
                            dstOffset = IntOffset((c * sqSize + pad).roundToInt(), (r * sqSize + pad).roundToInt()),
                            dstSize = IntSize(drawSize, drawSize)
                        )
                    }
                }

                // 11) Gliding piece animation (with higher jump arc for Knight!)
                val gPiece = glidingPiece
                val gFrom = glideFrom
                val gTo = glideTo
                if (gPiece != null && gFrom != null && gTo != null) {
                    val bmp = ChessPieceBitmapCache.get(gPiece, pieceBitmapSizePx, showShadow = true)
                    val t = glideProgress.value
                    val fx = gFrom.col * sqSize + pad
                    val fy = gFrom.row * sqSize + pad
                    val tx = gTo.col * sqSize + pad
                    val ty = gTo.row * sqSize + pad
                    val jumpHeight = if (gPiece.type == PieceType.KNIGHT) sqSize * 0.42f else sqSize * 0.09f
                    val lift = sin(t * PI).toFloat() * jumpHeight
                    val scale = if (gPiece.type == PieceType.KNIGHT) 1f + sin(t * PI).toFloat() * 0.16f else 1f
                    withTransform({
                        translate(left = fx + (tx - fx) * t, top = fy + (ty - fy) * t - lift)
                        scale(scale, scale, pivot = Offset(drawSize / 2f, drawSize / 2f))
                    }) {
                        drawImage(
                            image = bmp,
                            dstOffset = IntOffset.Zero,
                            dstSize = IntSize(drawSize, drawSize)
                        )
                    }
                }

                // 12) Dragged piece lifted under finger
                val dPiece = draggingPiece
                val dPos = dragFingerOffset
                if (dPiece != null && dPos != null) {
                    val bmp = ChessPieceBitmapCache.get(dPiece, pieceBitmapSizePx, showShadow = true)
                    val liftSize = (sqSize * 1.06f).roundToInt().coerceAtLeast(1)
                    drawImage(
                        image = bmp,
                        dstOffset = IntOffset(
                            (dPos.x - liftSize / 2f).roundToInt(),
                            (dPos.y - liftSize * 0.62f).roundToInt()
                        ),
                        dstSize = IntSize(liftSize, liftSize)
                    )
                }

                // 13) Gold Star badge on the challenge target square
                if (isChallengeMode && challengeTargetSquare != null && !challengeSolved) {
                    val cx = (challengeTargetSquare.col + 0.5f) * sqSize
                    val cy = (challengeTargetSquare.row + 0.5f) * sqSize
                    drawCircle(
                        color = StarGold.copy(alpha = 0.94f),
                        radius = sqSize * 0.44f * (0.94f + 0.06f * pulse),
                        center = Offset(cx, cy),
                        style = Stroke(width = sqSize * 0.09f)
                    )
                    drawStarIcon(
                        center = Offset(cx + sqSize * 0.27f, cy - sqSize * 0.27f),
                        outerRadius = sqSize * 0.21f * (0.92f + 0.08f * pulse),
                        innerRadius = sqSize * 0.095f * (0.92f + 0.08f * pulse),
                        fillColor = StarGold,
                        strokeColor = StarGoldStroke
                    )
                }

                // 14) Solved celebration ring & confetti burst
                if (isChallengeMode && challengeSolved && challengeTargetSquare != null) {
                    val cx = (challengeTargetSquare.col + 0.5f) * sqSize
                    val cy = (challengeTargetSquare.row + 0.5f) * sqSize
                    drawCircle(
                        color = MoveGuideGreen.copy(alpha = 0.90f),
                        radius = sqSize * 0.45f,
                        center = Offset(cx, cy),
                        style = Stroke(width = sqSize * 0.095f)
                    )
                    drawStarIcon(
                        center = Offset(cx + sqSize * 0.27f, cy - sqSize * 0.27f),
                        outerRadius = sqSize * 0.22f,
                        innerRadius = sqSize * 0.10f,
                        fillColor = StarGold,
                        strokeColor = StarGoldStroke
                    )

                    val cp = confettiProgress.value
                    if (cp in 0.01f..0.99f) {
                        val alpha = (1f - cp).coerceIn(0f, 1f)
                        val maxDist = sqSize * 2.15f
                        for (pt in confettiParticles) {
                            val dist = maxDist * cp * pt.speed
                            val px = cx + cos(pt.angleRad) * dist
                            val py = cy + sin(pt.angleRad) * dist + cp * cp * sqSize * 0.45f
                            val sz = sqSize * pt.sizeRatio * (0.7f + 0.3f * alpha)
                            if (pt.isStar) {
                                drawStarIcon(
                                    center = Offset(px, py),
                                    outerRadius = sz * 1.2f,
                                    innerRadius = sz * 0.55f,
                                    fillColor = pt.color.copy(alpha = alpha),
                                    strokeColor = Color.White.copy(alpha = alpha * 0.6f)
                                )
                            } else {
                                drawCircle(
                                    color = pt.color.copy(alpha = alpha),
                                    radius = sz * 0.7f,
                                    center = Offset(px, py)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawLPath(
    from: Square,
    to: Square,
    sqSize: Float,
    color: Color,
    strokeWidth: Float,
    dashed: Boolean
) {
    val dr = to.row - from.row
    val dc = to.col - from.col
    val fromCenter = Offset((from.col + 0.5f) * sqSize, (from.row + 0.5f) * sqSize)
    val cornerRow = if (abs(dr) == 2) to.row else from.row
    val cornerCol = if (abs(dc) == 2) to.col else from.col
    val corner = Offset((cornerCol + 0.5f) * sqSize, (cornerRow + 0.5f) * sqSize)
    val toCenter = Offset((to.col + 0.5f) * sqSize, (to.row + 0.5f) * sqSize)
    val dash = if (dashed) PathEffect.dashPathEffect(floatArrayOf(sqSize * 0.16f, sqSize * 0.10f), 0f) else null

    val path = Path().apply {
        moveTo(fromCenter.x, fromCenter.y)
        lineTo(corner.x, corner.y)
        lineTo(toCenter.x, toCenter.y)
    }
    drawPath(
        path = path,
        color = color,
        style = Stroke(
            width = strokeWidth,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
            pathEffect = dash
        )
    )
    drawCircle(color = color, radius = strokeWidth * 0.9f, center = corner)
}

private fun DrawScope.drawMovementPatternPaths(
    from: Square,
    moves: List<Move>,
    board: ChessBoard,
    shapeKind: MoveShapeKind,
    sqSize: Float
) {
    val activePiece = board.pieceAt(from) ?: return
    val fromCenter = Offset((from.col + 0.5f) * sqSize, (from.row + 0.5f) * sqSize)

    if (shapeKind == MoveShapeKind.KNIGHT_L) {
        for (m in moves) {
            val targetPiece = board.pieceAt(m.to)
            val isCapture = targetPiece != null && targetPiece.color != activePiece.color
            val color = if (isCapture) CaptureGuideRed else MoveGuideGreen
            drawLPath(
                from = from,
                to = m.to,
                sqSize = sqSize,
                color = color.copy(alpha = if (isCapture) 0.78f else 0.44f),
                strokeWidth = sqSize * (if (isCapture) 0.088f else 0.062f),
                dashed = !isCapture
            )
        }
        return
    }

    val byDirection = moves.groupBy { m ->
        (m.to.row - from.row).sign to (m.to.col - from.col).sign
    }
    val pawnDash = PathEffect.dashPathEffect(floatArrayOf(sqSize * 0.14f, sqSize * 0.09f), 0f)

    for ((dir, dirMoves) in byDirection) {
        val farthest = dirMoves.maxByOrNull { abs(it.to.row - from.row) + abs(it.to.col - from.col) } ?: continue
        val targetPiece = board.pieceAt(farthest.to)
        val isCapture = targetPiece != null && targetPiece.color != activePiece.color
        val endCenter = Offset((farthest.to.col + 0.5f) * sqSize, (farthest.to.row + 0.5f) * sqSize)
        val color = if (isCapture) CaptureGuideRed else MoveGuideGreen
        val isPawnDouble = activePiece.type == PieceType.PAWN && abs(farthest.to.row - from.row) == 2

        val angle = atan2(endCenter.y - fromCenter.y, endCenter.x - fromCenter.x)
        val startOffset = sqSize * 0.24f
        val endTrim = if (isCapture) sqSize * 0.34f else sqSize * 0.16f
        val startPt = Offset(
            fromCenter.x + cos(angle) * startOffset,
            fromCenter.y + sin(angle) * startOffset
        )
        val tipPt = Offset(
            endCenter.x - cos(angle) * endTrim,
            endCenter.y - sin(angle) * endTrim
        )

        drawLine(
            color = color.copy(alpha = if (isCapture) 0.80f else 0.56f),
            start = startPt,
            end = tipPt,
            strokeWidth = sqSize * (if (isCapture) 0.092f else 0.075f),
            cap = StrokeCap.Round,
            pathEffect = if (isPawnDouble && dir.second == 0) pawnDash else null
        )

        drawArrowHead(tipPt, angle, sqSize * 0.19f, color.copy(alpha = if (isCapture) 0.88f else 0.68f))
    }
}

private fun DrawScope.drawArrowHead(
    tip: Offset,
    angle: Float,
    headLen: Float,
    color: Color
) {
    val headAngle = 0.52f
    val p1 = Offset(tip.x - cos(angle - headAngle) * headLen, tip.y - sin(angle - headAngle) * headLen)
    val p2 = Offset(tip.x - cos(angle + headAngle) * headLen, tip.y - sin(angle + headAngle) * headLen)
    val arrowHead = Path().apply {
        moveTo(tip.x, tip.y)
        lineTo(p1.x, p1.y)
        lineTo(p2.x, p2.y)
        close()
    }
    drawPath(arrowHead, color = color)
}

private fun DrawScope.drawStarIcon(
    center: Offset,
    outerRadius: Float,
    innerRadius: Float,
    fillColor: Color,
    strokeColor: Color
) {
    val path = Path()
    val points = 5
    for (i in 0 until points * 2) {
        val r = if (i % 2 == 0) outerRadius else innerRadius
        val angle = (-PI / 2.0) + (i * PI / points)
        val x = center.x + cos(angle).toFloat() * r
        val y = center.y + sin(angle).toFloat() * r
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, color = fillColor)
    drawPath(path, color = strokeColor, style = Stroke(width = outerRadius * 0.14f, join = StrokeJoin.Round))
}
