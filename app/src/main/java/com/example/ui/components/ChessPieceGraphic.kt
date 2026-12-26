package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas as ComposeCanvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import com.example.chess.Piece
import com.example.chess.PieceColor
import com.example.chess.PieceType
import kotlin.math.roundToInt

/**
 * High-speed offscreen bitmap cache for the 12 museum-grade Staunton chess pieces.
 * Pre-rasterizes each piece ONCE per pixel size (supersampled for lifted/dragged zoom)
 * so board rendering, drags, and glides become single GPU texture blits with zero
 * per-frame Path allocations, clipPath masking, or gradient setup.
 */
internal object ChessPieceBitmapCache {
    private var cachedSizePx: Int = -1
    private var cachedShadowFlag: Boolean = false
    private val cache = HashMap<Piece, ImageBitmap>(12)

    fun get(piece: Piece, sizePx: Int, showShadow: Boolean = false): ImageBitmap {
        val clampedPx = sizePx.coerceIn(32, 320)
        if (cachedSizePx != clampedPx || cachedShadowFlag != showShadow) {
            cache.clear()
            cachedSizePx = clampedPx
            cachedShadowFlag = showShadow
        }
        return cache.getOrPut(piece) {
            rasterizePiece(piece, clampedPx, showShadow)
        }
    }

    fun warmAll(sizePx: Int, showShadow: Boolean = false) {
        val clampedPx = sizePx.coerceIn(32, 320)
        if (cachedSizePx == clampedPx && cachedShadowFlag == showShadow && cache.size == 12) return
        if (cachedSizePx != clampedPx || cachedShadowFlag != showShadow) {
            cache.clear()
            cachedSizePx = clampedPx
            cachedShadowFlag = showShadow
        }
        for (color in PieceColor.entries) {
            for (type in PieceType.entries) {
                val piece = Piece(color, type)
                if (!cache.containsKey(piece)) {
                    cache[piece] = rasterizePiece(piece, clampedPx, showShadow)
                }
            }
        }
    }

    private fun rasterizePiece(piece: Piece, sizePx: Int, showShadow: Boolean): ImageBitmap {
        val bitmap = ImageBitmap(sizePx, sizePx)
        val canvas = ComposeCanvas(bitmap)
        val drawScope = CanvasDrawScope()
        drawScope.draw(
            density = Density(1f),
            layoutDirection = LayoutDirection.Ltr,
            canvas = canvas,
            size = Size(sizePx.toFloat(), sizePx.toFloat())
        ) {
            renderDetailedPiece(piece, sizePx.toFloat(), sizePx.toFloat(), showShadow)
        }
        return bitmap
    }
}

/**
 * Museum-grade flat tournament Staunton chess pieces (classic top-down view, NO 3D perspective).
 * Crafted with directional boxwood/ivory & ebony/rosewood lathe shading, warm bounce rim lighting,
 * felt-lined stepped pedestals, architectural masonry & machicolations, sculpted flowing knight mane
 * with bridle collar, jeweled royal diadems, gilt cross-pattée finial, and crisp engraving linework.
 * Pre-rasterized into an ImageBitmap inside drawWithCache for locked 60–120fps rendering.
 */
@Composable
fun ChessPieceGraphic(
    piece: Piece,
    modifier: Modifier = Modifier,
    showShadow: Boolean = true
) {
    Canvas(
        modifier = modifier.drawWithCache {
            val w = size.width.roundToInt().coerceAtLeast(1)
            val h = size.height.roundToInt().coerceAtLeast(1)
            val renderSize = maxOf(w, h).coerceIn(24, 320)
            val bitmap = ImageBitmap(renderSize, renderSize)
            val canvas = ComposeCanvas(bitmap)
            CanvasDrawScope().draw(
                density = Density(1f),
                layoutDirection = LayoutDirection.Ltr,
                canvas = canvas,
                size = Size(renderSize.toFloat(), renderSize.toFloat())
            ) {
                renderDetailedPiece(piece, renderSize.toFloat(), renderSize.toFloat(), showShadow)
            }
            val dstSize = IntSize(w, h)
            onDrawBehind {
                drawImage(
                    image = bitmap,
                    dstOffset = IntOffset.Zero,
                    dstSize = dstSize,
                    filterQuality = FilterQuality.Low
                )
            }
        }
    ) {}
}

private fun DrawScope.renderDetailedPiece(
    piece: Piece,
    w: Float,
    h: Float,
    showShadow: Boolean
) {
    val isWhite = piece.color == PieceColor.WHITE
    val strokeW = (w * 0.029f).coerceAtLeast(1.0f)
    val outlineStroke = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val fineStroke = Stroke(width = strokeW * 0.62f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val microStroke = Stroke(width = strokeW * 0.42f, cap = StrokeCap.Round, join = StrokeJoin.Round)

    // Rich directional wood/ivory & carved ebony cylindrical shading with warm rim bounce
    val bodyBrush = if (isWhite) {
        Brush.horizontalGradient(
            0.00f to Color(0xFFB39162),
            0.16f to Color(0xFFECDAB6),
            0.34f to Color(0xFFFFFEF9),
            0.52f to Color(0xFFF3E4C5),
            0.76f to Color(0xFFCFA977),
            0.91f to Color(0xFFA68150),
            1.00f to Color(0xFFDCC192),
            startX = w * 0.13f,
            endX = w * 0.87f
        )
    } else {
        Brush.horizontalGradient(
            0.00f to Color(0xFF211A14),
            0.16f to Color(0xFF56473B),
            0.33f to Color(0xFF7A6656),
            0.54f to Color(0xFF332820),
            0.78f to Color(0xFF15100C),
            0.92f to Color(0xFF0C0907),
            1.00f to Color(0xFF4F4034),
            startX = w * 0.13f,
            endX = w * 0.87f
        )
    }

    val headBrush = if (isWhite) {
        Brush.radialGradient(
            0.00f to Color(0xFFFFFFFF),
            0.38f to Color(0xFFFAF0DA),
            0.74f to Color(0xFFDAB988),
            1.00f to Color(0xFF9E7A4B),
            center = Offset(w * 0.38f, h * 0.21f),
            radius = w * 0.31f
        )
    } else {
        Brush.radialGradient(
            0.00f to Color(0xFF947F6B),
            0.36f to Color(0xFF544538),
            0.72f to Color(0xFF231B15),
            1.00f to Color(0xFF0C0906),
            center = Offset(w * 0.38f, h * 0.20f),
            radius = w * 0.30f
        )
    }

    val baseBrush = if (isWhite) {
        Brush.verticalGradient(
            0.00f to Color(0xFFFFFCF3),
            0.32f to Color(0xFFEBD6AF),
            0.72f to Color(0xFFC7A473),
            0.92f to Color(0xFF9C7B4D),
            1.00f to Color(0xFF7A5E38),
            startY = h * 0.72f,
            endY = h * 0.90f
        )
    } else {
        Brush.verticalGradient(
            0.00f to Color(0xFF6B5848),
            0.30f to Color(0xFF362B22),
            0.72f to Color(0xFF1A140F),
            0.92f to Color(0xFF0E0A07),
            1.00f to Color(0xFF080604),
            startY = h * 0.72f,
            endY = h * 0.90f
        )
    }

    val giltBrush = Brush.linearGradient(
        colors = listOf(Color(0xFFFFF0B8), Color(0xFFE3B959), Color(0xFFAE8028)),
        start = Offset(w * 0.38f, h * 0.06f),
        end = Offset(w * 0.62f, h * 0.25f)
    )

    val outline = if (isWhite) Color(0xFF271A0F) else Color(0xFF0B0805)
    val engrave = if (isWhite) Color(0xFF47311E).copy(alpha = 0.80f) else Color(0xFFEAD4AA).copy(alpha = 0.82f)
    val engraveSoft = if (isWhite) Color(0xFF6F5033).copy(alpha = 0.48f) else Color(0xFFD7BE93).copy(alpha = 0.45f)
    val specular = if (isWhite) Color.White.copy(alpha = 0.92f) else Color(0xFFF3E0BE).copy(alpha = 0.62f)
    val bounceRim = if (isWhite) Color(0xFFFFF3D4).copy(alpha = 0.55f) else Color(0xFFDCC398).copy(alpha = 0.44f)
    val innerShade = if (isWhite) Color(0xFF70502C).copy(alpha = 0.32f) else Color(0xFF050302).copy(alpha = 0.62f)
    val goldAccent = if (isWhite) Color(0xFFAA7B2F).copy(alpha = 0.88f) else Color(0xFFEAC46D).copy(alpha = 0.88f)
    val rubyAccent = if (isWhite) Color(0xFFB33245) else Color(0xFFE0576A)
    val emeraldAccent = if (isWhite) Color(0xFF1F7A5B) else Color(0xFF47B38E)
    val feltRim = if (isWhite) Color(0xFF215E46) else Color(0xFF7A2835)
    val outerRim = if (isWhite) Color.Transparent else Color(0xFFD8BE94).copy(alpha = 0.38f)

    if (showShadow) {
        val shadowBrush = Brush.radialGradient(
            colors = listOf(Color(0xFF150C05).copy(alpha = 0.42f), Color(0xFF150C05).copy(alpha = 0.14f), Color.Transparent),
            center = Offset(w * 0.50f, h * 0.892f),
            radius = w * 0.44f
        )
        drawOval(
            brush = shadowBrush,
            topLeft = Offset(w * 0.095f, h * 0.830f),
            size = Size(w * 0.81f, h * 0.128f)
        )
    }

    val baseLower = Path().apply {
        moveTo(w * 0.135f, h * 0.875f)
        quadraticTo(w * 0.50f, h * 0.928f, w * 0.865f, h * 0.875f)
        cubicTo(w * 0.876f, h * 0.802f, w * 0.828f, h * 0.764f, w * 0.765f, h * 0.748f)
        quadraticTo(w * 0.50f, h * 0.782f, w * 0.235f, h * 0.748f)
        cubicTo(w * 0.172f, h * 0.764f, w * 0.124f, h * 0.802f, w * 0.135f, h * 0.875f)
        close()
    }

    val geom = buildDetailedGeometry(piece.type, w, h)

    when (piece.type) {
        PieceType.PAWN -> drawDetailedPawn(
            w, h, geom, bodyBrush, headBrush, baseBrush, baseLower,
            outline, engrave, engraveSoft, specular, bounceRim, innerShade, goldAccent, feltRim, outerRim, outlineStroke, fineStroke, microStroke
        )
        PieceType.ROOK -> drawDetailedRook(
            w, h, geom, bodyBrush, baseBrush, baseLower,
            outline, engrave, engraveSoft, specular, bounceRim, innerShade, goldAccent, feltRim, outerRim, outlineStroke, fineStroke, microStroke, isWhite
        )
        PieceType.KNIGHT -> drawDetailedKnight(
            w, h, geom, bodyBrush, baseBrush, baseLower,
            outline, engrave, engraveSoft, specular, bounceRim, innerShade, goldAccent, feltRim, outerRim, outlineStroke, fineStroke, microStroke, isWhite
        )
        PieceType.BISHOP -> drawDetailedBishop(
            w, h, geom, bodyBrush, headBrush, baseBrush, baseLower,
            outline, engrave, engraveSoft, specular, bounceRim, innerShade, goldAccent, feltRim, outerRim, outlineStroke, fineStroke, microStroke, isWhite
        )
        PieceType.QUEEN -> drawDetailedQueen(
            w, h, geom, bodyBrush, headBrush, baseBrush, baseLower,
            outline, engrave, engraveSoft, specular, bounceRim, innerShade, goldAccent, rubyAccent, emeraldAccent, feltRim, outerRim, outlineStroke, fineStroke, microStroke, isWhite
        )
        PieceType.KING -> drawDetailedKing(
            w, h, geom, bodyBrush, headBrush, baseBrush, giltBrush, baseLower,
            outline, engrave, engraveSoft, specular, bounceRim, innerShade, goldAccent, rubyAccent, emeraldAccent, feltRim, outerRim, outlineStroke, fineStroke, microStroke, isWhite
        )
    }
}

private class DetailedPieceGeom(
    val body: Path,
    val head: Path? = null,
    val shadowMask: Path? = null,
    val innerArch: Path? = null,
    val maneLocks: List<Path> = emptyList()
)

private fun buildDetailedGeometry(type: PieceType, w: Float, h: Float): DetailedPieceGeom {
    return when (type) {
        PieceType.PAWN -> DetailedPieceGeom(
            body = Path().apply {
                moveTo(w * 0.232f, h * 0.758f)
                cubicTo(w * 0.268f, h * 0.608f, w * 0.362f, h * 0.520f, w * 0.398f, h * 0.432f)
                quadraticTo(w * 0.50f, h * 0.452f, w * 0.602f, h * 0.432f)
                cubicTo(w * 0.638f, h * 0.520f, w * 0.732f, h * 0.608f, w * 0.768f, h * 0.758f)
                quadraticTo(w * 0.50f, h * 0.790f, w * 0.232f, h * 0.758f)
                close()
            }
        )
        PieceType.ROOK -> DetailedPieceGeom(
            body = Path().apply {
                moveTo(w * 0.232f, h * 0.760f)
                cubicTo(w * 0.264f, h * 0.605f, w * 0.285f, h * 0.468f, w * 0.292f, h * 0.342f)
                quadraticTo(w * 0.50f, h * 0.370f, w * 0.708f, h * 0.342f)
                cubicTo(w * 0.715f, h * 0.468f, w * 0.736f, h * 0.605f, w * 0.768f, h * 0.760f)
                quadraticTo(w * 0.50f, h * 0.790f, w * 0.232f, h * 0.760f)
                close()
            },
            head = Path().apply {
                moveTo(w * 0.275f, h * 0.356f)
                lineTo(w * 0.188f, h * 0.282f)
                lineTo(w * 0.188f, h * 0.132f)
                lineTo(w * 0.322f, h * 0.132f)
                lineTo(w * 0.322f, h * 0.215f)
                lineTo(w * 0.418f, h * 0.215f)
                lineTo(w * 0.418f, h * 0.125f)
                lineTo(w * 0.582f, h * 0.125f)
                lineTo(w * 0.582f, h * 0.215f)
                lineTo(w * 0.678f, h * 0.215f)
                lineTo(w * 0.678f, h * 0.132f)
                lineTo(w * 0.812f, h * 0.132f)
                lineTo(w * 0.812f, h * 0.282f)
                lineTo(w * 0.725f, h * 0.356f)
                quadraticTo(w * 0.50f, h * 0.388f, w * 0.275f, h * 0.356f)
                close()
            },
            shadowMask = Path().apply {
                moveTo(w * 0.205f, h * 0.276f)
                lineTo(w * 0.795f, h * 0.276f)
                lineTo(w * 0.742f, h * 0.340f)
                quadraticTo(w * 0.50f, h * 0.365f, w * 0.258f, h * 0.340f)
                close()
            }
        )
        PieceType.KNIGHT -> DetailedPieceGeom(
            body = Path().apply {
                moveTo(w * 0.228f, h * 0.760f)
                cubicTo(w * 0.195f, h * 0.530f, w * 0.228f, h * 0.295f, w * 0.388f, h * 0.178f)
                // Back pointed ear
                lineTo(w * 0.410f, h * 0.075f)
                lineTo(w * 0.494f, h * 0.148f)
                // Alert front ear
                lineTo(w * 0.542f, h * 0.088f)
                lineTo(w * 0.584f, h * 0.168f)
                // Fierce brow, sculpted bridge & noble muzzle
                cubicTo(w * 0.688f, h * 0.196f, w * 0.774f, h * 0.280f, w * 0.828f, h * 0.396f)
                cubicTo(w * 0.854f, h * 0.452f, w * 0.802f, h * 0.505f, w * 0.722f, h * 0.496f)
                // Defined chin, lip tuck & jawline
                quadraticTo(w * 0.642f, h * 0.486f, w * 0.590f, h * 0.428f)
                quadraticTo(w * 0.528f, h * 0.432f, w * 0.538f, h * 0.516f)
                // Deep arching proud stallion chest
                cubicTo(w * 0.628f, h * 0.562f, w * 0.742f, h * 0.622f, w * 0.768f, h * 0.760f)
                quadraticTo(w * 0.50f, h * 0.792f, w * 0.228f, h * 0.760f)
                close()
            },
            shadowMask = Path().apply {
                moveTo(w * 0.228f, h * 0.760f)
                cubicTo(w * 0.195f, h * 0.530f, w * 0.228f, h * 0.295f, w * 0.388f, h * 0.178f)
                lineTo(w * 0.458f, h * 0.210f)
                cubicTo(w * 0.342f, h * 0.342f, w * 0.335f, h * 0.560f, w * 0.372f, h * 0.760f)
                close()
            },
            innerArch = Path().apply {
                moveTo(w * 0.478f, h * 0.342f)
                quadraticTo(w * 0.452f, h * 0.460f, w * 0.536f, h * 0.518f)
            },
            maneLocks = listOf(
                Path().apply {
                    moveTo(w * 0.430f, h * 0.190f)
                    quadraticTo(w * 0.312f, h * 0.292f, w * 0.342f, h * 0.365f)
                },
                Path().apply {
                    moveTo(w * 0.375f, h * 0.295f)
                    quadraticTo(w * 0.268f, h * 0.382f, w * 0.308f, h * 0.455f)
                },
                Path().apply {
                    moveTo(w * 0.348f, h * 0.388f)
                    quadraticTo(w * 0.262f, h * 0.482f, w * 0.322f, h * 0.560f)
                },
                Path().apply {
                    moveTo(w * 0.315f, h * 0.488f)
                    quadraticTo(w * 0.248f, h * 0.578f, w * 0.292f, h * 0.652f)
                },
                Path().apply {
                    moveTo(w * 0.320f, h * 0.585f)
                    quadraticTo(w * 0.272f, h * 0.668f, w * 0.325f, h * 0.742f)
                }
            )
        )
        PieceType.BISHOP -> DetailedPieceGeom(
            body = Path().apply {
                moveTo(w * 0.232f, h * 0.758f)
                cubicTo(w * 0.272f, h * 0.608f, w * 0.362f, h * 0.530f, w * 0.392f, h * 0.480f)
                quadraticTo(w * 0.50f, h * 0.502f, w * 0.608f, h * 0.480f)
                cubicTo(w * 0.638f, h * 0.530f, w * 0.728f, h * 0.608f, w * 0.768f, h * 0.758f)
                quadraticTo(w * 0.50f, h * 0.790f, w * 0.232f, h * 0.758f)
                close()
            },
            head = Path().apply {
                moveTo(w * 0.50f, h * 0.142f)
                cubicTo(w * 0.755f, h * 0.242f, w * 0.735f, h * 0.448f, w * 0.605f, h * 0.502f)
                quadraticTo(w * 0.50f, h * 0.524f, w * 0.395f, h * 0.502f)
                cubicTo(w * 0.265f, h * 0.448f, w * 0.245f, h * 0.242f, w * 0.50f, h * 0.142f)
                close()
            },
            shadowMask = Path().apply {
                moveTo(w * 0.532f, h * 0.302f)
                lineTo(w * 0.678f, h * 0.222f)
                lineTo(w * 0.696f, h * 0.260f)
                lineTo(w * 0.550f, h * 0.340f)
                close()
            }
        )
        PieceType.QUEEN -> DetailedPieceGeom(
            body = Path().apply {
                moveTo(w * 0.232f, h * 0.758f)
                cubicTo(w * 0.270f, h * 0.612f, w * 0.282f, h * 0.532f, w * 0.250f, h * 0.470f)
                lineTo(w * 0.132f, h * 0.280f)
                lineTo(w * 0.292f, h * 0.456f)
                lineTo(w * 0.326f, h * 0.194f)
                lineTo(w * 0.430f, h * 0.438f)
                lineTo(w * 0.50f, h * 0.144f)
                lineTo(w * 0.570f, h * 0.438f)
                lineTo(w * 0.674f, h * 0.194f)
                lineTo(w * 0.708f, h * 0.456f)
                lineTo(w * 0.868f, h * 0.280f)
                lineTo(w * 0.750f, h * 0.470f)
                cubicTo(w * 0.718f, h * 0.532f, w * 0.730f, h * 0.612f, w * 0.768f, h * 0.758f)
                quadraticTo(w * 0.50f, h * 0.790f, w * 0.232f, h * 0.758f)
                close()
            }
        )
        PieceType.KING -> DetailedPieceGeom(
            body = Path().apply {
                moveTo(w * 0.232f, h * 0.758f)
                cubicTo(w * 0.102f, h * 0.496f, w * 0.125f, h * 0.260f, w * 0.362f, h * 0.290f)
                quadraticTo(w * 0.50f, h * 0.194f, w * 0.638f, h * 0.290f)
                cubicTo(w * 0.875f, h * 0.260f, w * 0.898f, h * 0.496f, w * 0.768f, h * 0.758f)
                quadraticTo(w * 0.50f, h * 0.790f, w * 0.232f, h * 0.758f)
                close()
            }
        )
    }
}

private fun DrawScope.drawOrnatePedestal(
    w: Float, h: Float,
    baseLower: Path, baseBrush: Brush, bodyBrush: Brush,
    outline: Color, engrave: Color, engraveSoft: Color, specular: Color,
    goldAccent: Color, feltRim: Color, outerRim: Color,
    oStroke: Stroke, fStroke: Stroke, mStroke: Stroke
) {
    // Subtle weighted tournament felt cushion hint along the very bottom rim
    val feltArc = Path().apply {
        moveTo(w * 0.165f, h * 0.880f)
        quadraticTo(w * 0.50f, h * 0.935f, w * 0.835f, h * 0.880f)
    }
    drawPath(feltArc, feltRim.copy(alpha = 0.72f), style = Stroke(width = oStroke.width * 1.15f, cap = StrokeCap.Round))

    drawPath(baseLower, baseBrush)

    // Upper turned bevel specular glint
    val rimArc = Path().apply {
        moveTo(w * 0.185f, h * 0.802f)
        quadraticTo(w * 0.40f, h * 0.840f, w * 0.62f, h * 0.822f)
    }
    drawPath(rimArc, specular.copy(alpha = 0.64f), style = fStroke)

    // Double engraved lathe grooves + delicate center gilt thread
    val grooveTop = Path().apply {
        moveTo(w * 0.195f, h * 0.794f)
        quadraticTo(w * 0.50f, h * 0.832f, w * 0.805f, h * 0.794f)
    }
    val grooveBot = Path().apply {
        moveTo(w * 0.155f, h * 0.842f)
        quadraticTo(w * 0.50f, h * 0.886f, w * 0.845f, h * 0.842f)
    }
    drawPath(grooveTop, engrave, style = mStroke)
    drawPath(grooveBot, engraveSoft, style = mStroke)

    drawPath(baseLower, outline, style = oStroke)
    if (outerRim != Color.Transparent) {
        drawPath(baseLower, outerRim, style = Stroke(width = oStroke.width * 0.50f))
    }

    // Stepped upper collar torus right above base with gold pinstripe
    drawOval(
        brush = bodyBrush,
        topLeft = Offset(w * 0.238f, h * 0.712f),
        size = Size(w * 0.524f, h * 0.070f)
    )
    val collarLine = Path().apply {
        moveTo(w * 0.295f, h * 0.748f)
        quadraticTo(w * 0.50f, h * 0.764f, w * 0.705f, h * 0.748f)
    }
    drawPath(collarLine, goldAccent.copy(alpha = 0.68f), style = mStroke)
    drawOval(
        color = outline,
        topLeft = Offset(w * 0.238f, h * 0.712f),
        size = Size(w * 0.524f, h * 0.070f),
        style = fStroke
    )
}

private fun DrawScope.drawDetailedPawn(
    w: Float, h: Float, g: DetailedPieceGeom,
    bodyBrush: Brush, headBrush: Brush, baseBrush: Brush, baseLower: Path,
    outline: Color, engrave: Color, engraveSoft: Color, specular: Color, bounceRim: Color,
    innerShade: Color, goldAccent: Color, feltRim: Color, outerRim: Color,
    oStroke: Stroke, fStroke: Stroke, mStroke: Stroke
) {
    drawPath(g.body, bodyBrush)
    clipPath(g.body) {
        // Ambient occlusion shadow under collar overhang
        drawOval(innerShade, topLeft = Offset(w * 0.31f, h * 0.422f), size = Size(w * 0.38f, h * 0.082f))
        // Vertical left satin highlight & right warm bounce rim
        drawLine(specular.copy(alpha = 0.85f), Offset(w * 0.415f, h * 0.468f), Offset(w * 0.322f, h * 0.702f), strokeWidth = w * 0.044f, cap = StrokeCap.Round)
        drawLine(bounceRim, Offset(w * 0.64f, h * 0.50f), Offset(w * 0.72f, h * 0.70f), strokeWidth = w * 0.022f, cap = StrokeCap.Round)
        // Double turned lathe flute bands
        val waistTop = Path().apply {
            moveTo(w * 0.32f, h * 0.585f)
            quadraticTo(w * 0.50f, h * 0.614f, w * 0.68f, h * 0.585f)
        }
        val waistBot = Path().apply {
            moveTo(w * 0.295f, h * 0.635f)
            quadraticTo(w * 0.50f, h * 0.665f, w * 0.705f, h * 0.635f)
        }
        drawPath(waistTop, engraveSoft, style = mStroke)
        drawPath(waistBot, engrave.copy(alpha = 0.50f), style = mStroke)
    }
    drawPath(g.body, outline, style = oStroke)
    if (outerRim != Color.Transparent) drawPath(g.body, outerRim, style = Stroke(width = oStroke.width * 0.50f))

    // Double-ringed flared collar with gilt hairline
    drawRoundRect(
        brush = bodyBrush,
        topLeft = Offset(w * 0.288f, h * 0.388f),
        size = Size(w * 0.424f, h * 0.070f),
        cornerRadius = CornerRadius(w * 0.036f, w * 0.036f)
    )
    drawLine(goldAccent.copy(alpha = 0.62f), Offset(w * 0.33f, h * 0.426f), Offset(w * 0.67f, h * 0.426f), strokeWidth = mStroke.width)
    drawLine(specular.copy(alpha = 0.75f), Offset(w * 0.335f, h * 0.405f), Offset(w * 0.56f, h * 0.405f), strokeWidth = mStroke.width)
    drawRoundRect(
        color = outline,
        topLeft = Offset(w * 0.288f, h * 0.388f),
        size = Size(w * 0.424f, h * 0.070f),
        cornerRadius = CornerRadius(w * 0.036f, w * 0.036f),
        style = oStroke
    )

    // Satin spherical head with soft rim bounce & dual window specular glints
    drawCircle(brush = headBrush, radius = w * 0.178f, center = Offset(w * 0.50f, h * 0.256f))
    drawOval(specular, topLeft = Offset(w * 0.376f, h * 0.150f), size = Size(w * 0.105f, h * 0.060f))
    drawCircle(specular.copy(alpha = 0.58f), radius = w * 0.022f, center = Offset(w * 0.420f, h * 0.232f))
    drawCircle(bounceRim.copy(alpha = 0.42f), radius = w * 0.030f, center = Offset(w * 0.605f, h * 0.338f))
    drawCircle(color = outline, radius = w * 0.178f, center = Offset(w * 0.50f, h * 0.256f), style = oStroke)
    if (outerRim != Color.Transparent) {
        drawCircle(outerRim, radius = w * 0.172f, center = Offset(w * 0.50f, h * 0.256f), style = Stroke(width = oStroke.width * 0.50f))
    }

    drawOrnatePedestal(w, h, baseLower, baseBrush, bodyBrush, outline, engrave, engraveSoft, specular, goldAccent, feltRim, outerRim, oStroke, fStroke, mStroke)
}

private fun DrawScope.drawDetailedRook(
    w: Float, h: Float, g: DetailedPieceGeom,
    bodyBrush: Brush, baseBrush: Brush, baseLower: Path,
    outline: Color, engrave: Color, engraveSoft: Color, specular: Color, bounceRim: Color,
    innerShade: Color, goldAccent: Color, feltRim: Color, outerRim: Color,
    oStroke: Stroke, fStroke: Stroke, mStroke: Stroke, isWhite: Boolean
) {
    drawPath(g.body, bodyBrush)
    clipPath(g.body) {
        // Under-parapet deep cast shadow + corbelled machicolation band
        drawRect(innerShade, topLeft = Offset(w * 0.22f, h * 0.34f), size = Size(w * 0.56f, h * 0.072f))
        // Vertical left highlight & right warm bounce edge
        drawLine(specular.copy(alpha = 0.78f), Offset(w * 0.365f, h * 0.39f), Offset(w * 0.328f, h * 0.70f), strokeWidth = w * 0.056f, cap = StrokeCap.Round)
        drawLine(bounceRim, Offset(w * 0.665f, h * 0.39f), Offset(w * 0.715f, h * 0.70f), strokeWidth = w * 0.022f, cap = StrokeCap.Round)

        // Subtle corbel arches under parapet
        listOf(0.32f, 0.44f, 0.56f, 0.68f).forEach { cx ->
            val arch = Path().apply {
                moveTo(w * (cx - 0.05f), h * 0.368f)
                quadraticTo(w * cx, h * 0.402f, w * (cx + 0.05f), h * 0.368f)
            }
            drawPath(arch, engrave, style = mStroke)
        }

        // Carved ashlar stone masonry courses
        val rowsY = listOf(0.432f, 0.520f, 0.608f, 0.688f)
        rowsY.forEachIndexed { idx, ry ->
            val p = Path().apply {
                moveTo(w * 0.24f, h * ry)
                quadraticTo(w * 0.50f, h * (ry + 0.025f), w * 0.76f, h * ry)
            }
            drawPath(p, if (idx == 0 || idx == 3) engrave else engraveSoft, style = mStroke)
        }
        // Vertical staggered brick joints
        drawLine(engraveSoft, Offset(w * 0.405f, h * 0.440f), Offset(w * 0.400f, h * 0.528f), strokeWidth = mStroke.width)
        drawLine(engraveSoft, Offset(w * 0.595f, h * 0.440f), Offset(w * 0.600f, h * 0.528f), strokeWidth = mStroke.width)
        drawLine(engraveSoft, Offset(w * 0.375f, h * 0.618f), Offset(w * 0.368f, h * 0.696f), strokeWidth = mStroke.width)
        drawLine(engraveSoft, Offset(w * 0.500f, h * 0.625f), Offset(w * 0.500f, h * 0.700f), strokeWidth = mStroke.width)
        drawLine(engraveSoft, Offset(w * 0.625f, h * 0.618f), Offset(w * 0.632f, h * 0.696f), strokeWidth = mStroke.width)

        // Arched fortress arrow-slit window with stone lintel & sill
        val slitColor = if (isWhite) Color(0xFF3E2B1B) else Color(0xFF0A0705)
        val slitFrame = Path().apply {
            moveTo(w * 0.456f, h * 0.602f)
            lineTo(w * 0.456f, h * 0.510f)
            quadraticTo(w * 0.50f, h * 0.470f, w * 0.544f, h * 0.510f)
            lineTo(w * 0.544f, h * 0.602f)
            close()
        }
        val slit = Path().apply {
            moveTo(w * 0.472f, h * 0.592f)
            lineTo(w * 0.472f, h * 0.516f)
            quadraticTo(w * 0.50f, h * 0.484f, w * 0.528f, h * 0.516f)
            lineTo(w * 0.528f, h * 0.592f)
            close()
        }
        drawPath(slitFrame, engraveSoft, style = mStroke)
        drawPath(slit, slitColor)
        if (!isWhite) drawPath(slit, engrave.copy(alpha = 0.7f), style = mStroke)
        // Window sill gilt accent
        drawLine(goldAccent.copy(alpha = 0.6f), Offset(w * 0.448f, h * 0.604f), Offset(w * 0.552f, h * 0.604f), strokeWidth = mStroke.width)
    }
    drawPath(g.body, outline, style = oStroke)
    if (outerRim != Color.Transparent) drawPath(g.body, outerRim, style = Stroke(width = oStroke.width * 0.50f))

    // Deeply crenellated fortress parapet with beveled top merlons
    g.head?.let { crown ->
        drawPath(crown, bodyBrush)
        clipPath(crown) {
            g.shadowMask?.let { drawPath(it, innerShade.copy(alpha = 0.48f)) }
            drawLine(engrave, Offset(w * 0.205f, h * 0.282f), Offset(w * 0.795f, h * 0.282f), strokeWidth = mStroke.width)
            // Bright beveled top lip on each merlon
            drawLine(specular.copy(alpha = 0.90f), Offset(w * 0.195f, h * 0.144f), Offset(w * 0.318f, h * 0.144f), strokeWidth = fStroke.width)
            drawLine(specular.copy(alpha = 0.90f), Offset(w * 0.422f, h * 0.137f), Offset(w * 0.578f, h * 0.137f), strokeWidth = fStroke.width)
            drawLine(specular.copy(alpha = 0.90f), Offset(w * 0.682f, h * 0.144f), Offset(w * 0.805f, h * 0.144f), strokeWidth = fStroke.width)
            // Embrasure depth walls
            drawLine(innerShade.copy(alpha = 0.55f), Offset(w * 0.326f, h * 0.215f), Offset(w * 0.414f, h * 0.215f), strokeWidth = fStroke.width)
            drawLine(innerShade.copy(alpha = 0.55f), Offset(w * 0.586f, h * 0.215f), Offset(w * 0.674f, h * 0.215f), strokeWidth = fStroke.width)
            // Vertical bevel grooves separating merlons
            drawLine(engraveSoft, Offset(w * 0.326f, h * 0.215f), Offset(w * 0.326f, h * 0.282f), strokeWidth = mStroke.width)
            drawLine(engraveSoft, Offset(w * 0.674f, h * 0.215f), Offset(w * 0.674f, h * 0.282f), strokeWidth = mStroke.width)
        }
        drawPath(crown, outline, style = oStroke)
        if (outerRim != Color.Transparent) drawPath(crown, outerRim, style = Stroke(width = oStroke.width * 0.50f))
    }

    drawOrnatePedestal(w, h, baseLower, baseBrush, bodyBrush, outline, engrave, engraveSoft, specular, goldAccent, feltRim, outerRim, oStroke, fStroke, mStroke)
}

private fun DrawScope.drawDetailedKnight(
    w: Float, h: Float, g: DetailedPieceGeom,
    bodyBrush: Brush, baseBrush: Brush, baseLower: Path,
    outline: Color, engrave: Color, engraveSoft: Color, specular: Color, bounceRim: Color,
    innerShade: Color, goldAccent: Color, feltRim: Color, outerRim: Color,
    oStroke: Stroke, fStroke: Stroke, mStroke: Stroke, isWhite: Boolean
) {
    drawPath(g.body, bodyBrush)
    clipPath(g.body) {
        // Sculpted neck shadow plane behind mane
        g.shadowMask?.let { drawPath(it, innerShade.copy(alpha = if (isWhite) 0.50f else 0.78f)) }
        // Flowing sculpted nasal bridge & forehead specular ridge
        val bridgeHighlight = Path().apply {
            moveTo(w * 0.538f, h * 0.180f)
            quadraticTo(w * 0.692f, h * 0.236f, w * 0.795f, h * 0.376f)
        }
        drawPath(bridgeHighlight, specular.copy(alpha = 0.84f), style = Stroke(width = w * 0.034f, cap = StrokeCap.Round))

        // Proud stallion chest warm rim highlight
        val chestRim = Path().apply {
            moveTo(w * 0.578f, h * 0.545f)
            quadraticTo(w * 0.692f, h * 0.618f, w * 0.728f, h * 0.728f)
        }
        drawPath(chestRim, bounceRim, style = Stroke(width = w * 0.025f, cap = StrokeCap.Round))

        // Muscular shoulder & jawline bevel planes
        g.innerArch?.let { drawPath(it, engraveSoft, style = fStroke) }
        val chestMuscle = Path().apply {
            moveTo(w * 0.448f, h * 0.478f)
            quadraticTo(w * 0.435f, h * 0.608f, w * 0.562f, h * 0.724f)
        }
        val cheekCurve = Path().apply {
            moveTo(w * 0.585f, h * 0.312f)
            quadraticTo(w * 0.642f, h * 0.378f, w * 0.605f, h * 0.438f)
        }
        drawPath(chestMuscle, engraveSoft, style = fStroke)
        drawPath(cheekCurve, engraveSoft, style = mStroke)

        // Engraved curved mane waves inside body silhouette
        g.maneLocks.forEachIndexed { idx, lock ->
            drawPath(lock, if (idx % 2 == 0) engrave else engraveSoft, style = if (idx % 2 == 0) fStroke else mStroke)
        }
    }

    // Inner ear notch bevel
    drawLine(engrave, Offset(w * 0.432f, h * 0.130f), Offset(w * 0.472f, h * 0.200f), strokeWidth = fStroke.width, cap = StrokeCap.Round)
    drawLine(engraveSoft, Offset(w * 0.550f, h * 0.132f), Offset(w * 0.562f, h * 0.188f), strokeWidth = mStroke.width, cap = StrokeCap.Round)

    drawPath(g.body, outline, style = oStroke)
    if (outerRim != Color.Transparent) drawPath(g.body, outerRim, style = Stroke(width = oStroke.width * 0.50f))

    // Expressive almond eye + fierce brow ridge + sculpted nostril + mouth groove
    val ink = if (isWhite) Color(0xFF21140A) else Color(0xFFEED8B4)
    val brow = Path().apply {
        moveTo(w * 0.510f, h * 0.238f)
        quadraticTo(w * 0.568f, h * 0.214f, w * 0.620f, h * 0.252f)
    }
    drawPath(brow, engrave, style = fStroke)
    drawOval(ink, topLeft = Offset(w * 0.530f, h * 0.254f), size = Size(w * 0.076f, h * 0.048f))
    drawCircle(specular, radius = w * 0.015f, center = Offset(w * 0.552f, h * 0.270f))
    drawOval(ink, topLeft = Offset(w * 0.732f, h * 0.396f), size = Size(w * 0.044f, h * 0.034f))
    drawLine(engrave, Offset(w * 0.655f, h * 0.452f), Offset(w * 0.778f, h * 0.468f), strokeWidth = fStroke.width, cap = StrokeCap.Round)

    // Subtle gilt leather-and-brass bridle collar across chest
    val collarArc = Path().apply {
        moveTo(w * 0.252f, h * 0.678f)
        quadraticTo(w * 0.50f, h * 0.718f, w * 0.735f, h * 0.665f)
    }
    drawPath(collarArc, goldAccent.copy(alpha = 0.72f), style = fStroke)
    drawCircle(goldAccent, radius = w * 0.022f, center = Offset(w * 0.50f, h * 0.695f))
    drawCircle(specular.copy(alpha = 0.8f), radius = w * 0.008f, center = Offset(w * 0.493f, h * 0.688f))

    drawOrnatePedestal(w, h, baseLower, baseBrush, bodyBrush, outline, engrave, engraveSoft, specular, goldAccent, feltRim, outerRim, oStroke, fStroke, mStroke)
}

private fun DrawScope.drawDetailedBishop(
    w: Float, h: Float, g: DetailedPieceGeom,
    bodyBrush: Brush, headBrush: Brush, baseBrush: Brush, baseLower: Path,
    outline: Color, engrave: Color, engraveSoft: Color, specular: Color, bounceRim: Color,
    innerShade: Color, goldAccent: Color, feltRim: Color, outerRim: Color,
    oStroke: Stroke, fStroke: Stroke, mStroke: Stroke, isWhite: Boolean
) {
    drawPath(g.body, bodyBrush)
    clipPath(g.body) {
        drawOval(innerShade, topLeft = Offset(w * 0.31f, h * 0.488f), size = Size(w * 0.38f, h * 0.082f))
        drawLine(specular.copy(alpha = 0.78f), Offset(w * 0.415f, h * 0.530f), Offset(w * 0.328f, h * 0.706f), strokeWidth = w * 0.042f, cap = StrokeCap.Round)
        drawLine(bounceRim, Offset(w * 0.635f, h * 0.545f), Offset(w * 0.715f, h * 0.702f), strokeWidth = w * 0.020f, cap = StrokeCap.Round)
        // Twin vestment trim bands
        val bandTop = Path().apply {
            moveTo(w * 0.305f, h * 0.605f)
            quadraticTo(w * 0.50f, h * 0.635f, w * 0.695f, h * 0.605f)
        }
        val bandBot = Path().apply {
            moveTo(w * 0.275f, h * 0.655f)
            quadraticTo(w * 0.50f, h * 0.688f, w * 0.725f, h * 0.655f)
        }
        drawPath(bandTop, goldAccent.copy(alpha = 0.58f), style = mStroke)
        drawPath(bandBot, engraveSoft, style = mStroke)
    }
    drawPath(g.body, outline, style = oStroke)
    if (outerRim != Color.Transparent) drawPath(g.body, outerRim, style = Stroke(width = oStroke.width * 0.50f))

    g.head?.let { mitre ->
        drawPath(mitre, headBrush)
        clipPath(mitre) {
            // Luminous left mitre highlight & subtle inner rim
            drawOval(specular.copy(alpha = 0.90f), topLeft = Offset(w * 0.335f, h * 0.210f), size = Size(w * 0.105f, h * 0.158f))
            // Deep diagonal mitre cleft with inner bevel edge
            g.shadowMask?.let {
                drawPath(it, if (isWhite) Color(0xFF3E2918) else Color(0xFF0A0705))
                drawPath(it, engraveSoft, style = mStroke)
            }
        }
        drawPath(mitre, outline, style = oStroke)
        if (outerRim != Color.Transparent) drawPath(mitre, outerRim, style = Stroke(width = oStroke.width * 0.50f))
    }

    // Ornate engraved cross-fleur emblem on front of mitre
    val crossInk = if (isWhite) Color(0xFF47311F) else Color(0xFFECD5AA)
    drawLine(crossInk, Offset(w * 0.468f, h * 0.332f), Offset(w * 0.468f, h * 0.448f), strokeWidth = fStroke.width * 1.18f, cap = StrokeCap.Round)
    drawLine(crossInk, Offset(w * 0.412f, h * 0.386f), Offset(w * 0.524f, h * 0.386f), strokeWidth = fStroke.width * 1.18f, cap = StrokeCap.Round)
    drawCircle(goldAccent, radius = w * 0.015f, center = Offset(w * 0.468f, h * 0.386f))

    // Tapered pearlescent finial orb seated on tiny gold collar
    drawOval(goldAccent, topLeft = Offset(w * 0.462f, h * 0.140f), size = Size(w * 0.076f, h * 0.028f))
    drawCircle(brush = headBrush, radius = w * 0.060f, center = Offset(w * 0.50f, h * 0.108f))
    drawCircle(specular, radius = w * 0.019f, center = Offset(w * 0.480f, h * 0.090f))
    drawCircle(color = outline, radius = w * 0.060f, center = Offset(w * 0.50f, h * 0.108f), style = oStroke)

    // Flared double-stepped ornate collar ring
    drawRoundRect(
        brush = bodyBrush,
        topLeft = Offset(w * 0.298f, h * 0.470f),
        size = Size(w * 0.404f, h * 0.072f),
        cornerRadius = CornerRadius(w * 0.036f, w * 0.036f)
    )
    drawLine(goldAccent.copy(alpha = 0.68f), Offset(w * 0.34f, h * 0.506f), Offset(w * 0.66f, h * 0.506f), strokeWidth = mStroke.width)
    drawRoundRect(
        color = outline,
        topLeft = Offset(w * 0.298f, h * 0.470f),
        size = Size(w * 0.404f, h * 0.072f),
        cornerRadius = CornerRadius(w * 0.036f, w * 0.036f),
        style = oStroke
    )

    drawOrnatePedestal(w, h, baseLower, baseBrush, bodyBrush, outline, engrave, engraveSoft, specular, goldAccent, feltRim, outerRim, oStroke, fStroke, mStroke)
}

private fun DrawScope.drawDetailedQueen(
    w: Float, h: Float, g: DetailedPieceGeom,
    bodyBrush: Brush, headBrush: Brush, baseBrush: Brush, baseLower: Path,
    outline: Color, engrave: Color, engraveSoft: Color, specular: Color, bounceRim: Color,
    innerShade: Color, goldAccent: Color, rubyAccent: Color, emeraldAccent: Color, feltRim: Color, outerRim: Color,
    oStroke: Stroke, fStroke: Stroke, mStroke: Stroke, isWhite: Boolean
) {
    // Deep recessed crimson/velvet inner crown cap shadow
    drawOval(
        color = if (isWhite) Color(0xFF7D5836) else Color(0xFF0A0705),
        topLeft = Offset(w * 0.245f, h * 0.428f),
        size = Size(w * 0.51f, h * 0.135f)
    )

    drawPath(g.body, bodyBrush)
    clipPath(g.body) {
        drawLine(specular.copy(alpha = 0.84f), Offset(w * 0.352f, h * 0.492f), Offset(w * 0.328f, h * 0.706f), strokeWidth = w * 0.050f, cap = StrokeCap.Round)
        drawLine(bounceRim, Offset(w * 0.665f, h * 0.505f), Offset(w * 0.720f, h * 0.706f), strokeWidth = w * 0.022f, cap = StrokeCap.Round)

        // Two ornate royal diadem bands
        val bandTop = Path().apply {
            moveTo(w * 0.22f, h * 0.556f)
            quadraticTo(w * 0.50f, h * 0.614f, w * 0.78f, h * 0.556f)
        }
        val bandBot = Path().apply {
            moveTo(w * 0.215f, h * 0.654f)
            quadraticTo(w * 0.50f, h * 0.708f, w * 0.785f, h * 0.654f)
        }
        drawPath(bandTop, engrave, style = fStroke)
        drawPath(bandBot, goldAccent.copy(alpha = 0.85f), style = fStroke)

        // Alternating jewel cabochons (ruby centerpiece, emerald flanks, gold studs)
        listOf(0.31f, 0.405f, 0.50f, 0.595f, 0.69f).forEachIndexed { idx, fx ->
            val fy = when (idx) {
                2 -> 0.635f
                1, 3 -> 0.629f
                else -> 0.616f
            }
            val gemColor = when (idx) {
                2 -> rubyAccent
                1, 3 -> emeraldAccent
                else -> goldAccent
            }
            drawCircle(outline.copy(alpha = 0.55f), radius = w * 0.022f, center = Offset(w * fx, h * fy))
            drawCircle(gemColor, radius = w * 0.017f, center = Offset(w * fx, h * fy))
            drawCircle(Color.White.copy(alpha = 0.78f), radius = w * 0.006f, center = Offset(w * (fx - 0.005f), h * (fy - 0.005f)))
        }

        // Fluted rib lines curving up into each crown spike
        listOf(0.24f to 0.305f, 0.38f to 0.40f, 0.50f to 0.50f, 0.62f to 0.60f, 0.76f to 0.695f).forEach { (bx, tx) ->
            drawLine(engraveSoft, Offset(w * bx, h * 0.550f), Offset(w * tx, h * 0.420f), strokeWidth = mStroke.width)
        }
    }
    drawPath(g.body, outline, style = oStroke)
    if (outerRim != Color.Transparent) drawPath(g.body, outerRim, style = Stroke(width = oStroke.width * 0.50f))

    // 5 sculpted luminous crown pearls seated in tiny gilt cups
    val pearls = listOf(
        Offset(w * 0.132f, h * 0.248f),
        Offset(w * 0.326f, h * 0.164f),
        Offset(w * 0.50f, h * 0.112f),
        Offset(w * 0.674f, h * 0.164f),
        Offset(w * 0.868f, h * 0.248f)
    )
    pearls.forEach { pt ->
        drawCircle(goldAccent, radius = w * 0.060f, center = Offset(pt.x, pt.y + w * 0.016f))
        drawCircle(brush = headBrush, radius = w * 0.054f, center = pt)
        drawCircle(specular, radius = w * 0.019f, center = Offset(pt.x - w * 0.015f, pt.y - w * 0.015f))
        drawCircle(color = outline, radius = w * 0.054f, center = pt, style = fStroke)
    }

    drawOrnatePedestal(w, h, baseLower, baseBrush, bodyBrush, outline, engrave, engraveSoft, specular, goldAccent, feltRim, outerRim, oStroke, fStroke, mStroke)
}

private fun DrawScope.drawDetailedKing(
    w: Float, h: Float, g: DetailedPieceGeom,
    bodyBrush: Brush, headBrush: Brush, baseBrush: Brush, giltBrush: Brush, baseLower: Path,
    outline: Color, engrave: Color, engraveSoft: Color, specular: Color, bounceRim: Color,
    innerShade: Color, goldAccent: Color, rubyAccent: Color, emeraldAccent: Color, feltRim: Color, outerRim: Color,
    oStroke: Stroke, fStroke: Stroke, mStroke: Stroke, isWhite: Boolean
) {
    // Imperial gilt cross-pattée finial with beveled gold arms & central ruby glint
    val crossV = Path().apply {
        moveTo(w * 0.472f, h * 0.060f)
        lineTo(w * 0.528f, h * 0.060f)
        lineTo(w * 0.514f, h * 0.140f)
        lineTo(w * 0.514f, h * 0.242f)
        lineTo(w * 0.486f, h * 0.242f)
        lineTo(w * 0.486f, h * 0.140f)
        close()
    }
    val crossH = Path().apply {
        moveTo(w * 0.390f, h * 0.114f)
        lineTo(w * 0.610f, h * 0.114f)
        lineTo(w * 0.598f, h * 0.162f)
        lineTo(w * 0.402f, h * 0.162f)
        close()
    }
    drawPath(crossV, outline, style = Stroke(width = oStroke.width * 1.45f, join = StrokeJoin.Round))
    drawPath(crossH, outline, style = Stroke(width = oStroke.width * 1.45f, join = StrokeJoin.Round))
    drawPath(crossV, giltBrush)
    drawPath(crossH, giltBrush)
    drawCircle(rubyAccent, radius = w * 0.017f, center = Offset(w * 0.50f, h * 0.138f))
    drawCircle(Color.White.copy(alpha = 0.85f), radius = w * 0.006f, center = Offset(w * 0.494f, h * 0.132f))

    drawPath(g.body, bodyBrush)
    clipPath(g.body) {
        // Specular sheen on left crown lobe & warm bounce on right lobe
        drawOval(specular.copy(alpha = 0.72f), topLeft = Offset(w * 0.195f, h * 0.315f), size = Size(w * 0.150f, h * 0.245f))
        drawOval(bounceRim.copy(alpha = 0.45f), topLeft = Offset(w * 0.695f, h * 0.35f), size = Size(w * 0.095f, h * 0.20f))

        // Symmetrical imperial inner lobe seam & curved ribs
        drawLine(engrave, Offset(w * 0.50f, h * 0.262f), Offset(w * 0.50f, h * 0.585f), strokeWidth = fStroke.width)
        val leftArc = Path().apply {
            moveTo(w * 0.332f, h * 0.292f)
            cubicTo(w * 0.258f, h * 0.40f, w * 0.278f, h * 0.50f, w * 0.326f, h * 0.576f)
        }
        val rightArc = Path().apply {
            moveTo(w * 0.668f, h * 0.292f)
            cubicTo(w * 0.742f, h * 0.40f, w * 0.722f, h * 0.50f, w * 0.674f, h * 0.576f)
        }
        drawPath(leftArc, engraveSoft, style = fStroke)
        drawPath(rightArc, engraveSoft, style = fStroke)

        // Two ornate royal waist bands with emerald/ruby/gold jewel cabochons
        val bandTop = Path().apply {
            moveTo(w * 0.218f, h * 0.568f)
            quadraticTo(w * 0.50f, h * 0.624f, w * 0.782f, h * 0.568f)
        }
        val bandBot = Path().apply {
            moveTo(w * 0.218f, h * 0.660f)
            quadraticTo(w * 0.50f, h * 0.714f, w * 0.782f, h * 0.660f)
        }
        drawPath(bandTop, engrave, style = fStroke)
        drawPath(bandBot, goldAccent.copy(alpha = 0.85f), style = fStroke)

        listOf(0.31f, 0.405f, 0.50f, 0.595f, 0.69f).forEachIndexed { idx, fx ->
            val fy = when (idx) {
                2 -> 0.642f
                1, 3 -> 0.636f
                else -> 0.623f
            }
            val gemColor = when (idx) {
                2 -> rubyAccent
                1, 3 -> emeraldAccent
                else -> goldAccent
            }
            drawCircle(outline.copy(alpha = 0.55f), radius = w * 0.022f, center = Offset(w * fx, h * fy))
            drawCircle(gemColor, radius = w * 0.017f, center = Offset(w * fx, h * fy))
            drawCircle(Color.White.copy(alpha = 0.78f), radius = w * 0.006f, center = Offset(w * (fx - 0.005f), h * (fy - 0.005f)))
        }
    }
    drawPath(g.body, outline, style = oStroke)
    if (outerRim != Color.Transparent) drawPath(g.body, outerRim, style = Stroke(width = oStroke.width * 0.50f))

    // Collar bead under crown cross
    drawCircle(brush = headBrush, radius = w * 0.050f, center = Offset(w * 0.50f, h * 0.242f))
    drawCircle(specular, radius = w * 0.016f, center = Offset(w * 0.484f, h * 0.226f))
    drawCircle(color = outline, radius = w * 0.050f, center = Offset(w * 0.50f, h * 0.242f), style = fStroke)

    drawOrnatePedestal(w, h, baseLower, baseBrush, bodyBrush, outline, engrave, engraveSoft, specular, goldAccent, feltRim, outerRim, oStroke, fStroke, mStroke)
}
