package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.chess.ChessPuzzleRepository
import com.example.chess.DifficultyLevel
import com.example.data.GameRecordEntity
import com.example.data.PuzzleProgressEntity
import com.example.gamification.GamificationUiState
import com.example.ui.components.GamificationStatsSection
import com.example.ui.toPersianDigits
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.GradeBestColor
import com.example.ui.theme.GradeBlunderColor
import com.example.ui.theme.GradeInaccuracyColor
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun StatsScreen(
    gameRecords: List<GameRecordEntity>,
    puzzleProgress: List<PuzzleProgressEntity>,
    gamificationState: GamificationUiState,
    onClaimMission: (String) -> Unit,
    onDismissRewardBanner: () -> Unit,
    onStartGame: () -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    var confirmClear by remember { mutableStateOf(false) }

    val totalGames = gameRecords.size
    val wins = gameRecords.count { it.result == "WIN" }
    val draws = gameRecords.count { it.result == "DRAW" }
    val losses = gameRecords.count { it.result == "LOSS" }
    val avgAccuracy = if (gameRecords.isNotEmpty()) {
        gameRecords.map { it.accuracyPercent }.average().toInt()
    } else 0
    val totalScore = gameRecords.sumOf { it.finalScore } + puzzleProgress.sumOf { it.bestPoints }
    val solvedPuzzles = puzzleProgress.count { it.solved }
    val solvedWithoutHint = puzzleProgress.count { it.solved && it.solvedWithoutHint }
    val totalPuzzles = ChessPuzzleRepository.allPuzzles.size
    val dateFormat = remember { SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.getDefault()) }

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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.stats_title),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    if (gameRecords.isNotEmpty()) {
                        IconButton(
                            onClick = { confirmClear = true },
                            modifier = Modifier.testTag("stats_clear_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DeleteOutline,
                                contentDescription = "پاک کردن تاریخچه",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }

            // Gamification: Rank, Daily/Weekly Missions & Badges
            item {
                GamificationStatsSection(
                    state = gamificationState,
                    onClaimMission = onClaimMission,
                    onDismissRewardBanner = onDismissRewardBanner
                )
            }

            // Summary KPI Grid (2x2)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatsMetricTile(
                            icon = Icons.Filled.Star,
                            label = stringResource(R.string.total_score),
                            value = "$totalScore".toPersianDigits(),
                            accent = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.weight(1f)
                        )
                        StatsMetricTile(
                            icon = Icons.Filled.Insights,
                            label = "میانگین دقت",
                            value = "$avgAccuracy%".toPersianDigits(),
                            accent = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatsMetricTile(
                            icon = Icons.Filled.EmojiEvents,
                            label = stringResource(R.string.games_played),
                            value = "$totalGames".toPersianDigits(),
                            accent = GradeBestColor,
                            modifier = Modifier.weight(1f)
                        )
                        StatsMetricTile(
                            icon = Icons.Filled.Extension,
                            label = "معما (بدون کمک: $solvedWithoutHint)".toPersianDigits(),
                            value = "$solvedPuzzles / $totalPuzzles".toPersianDigits(),
                            accent = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Accuracy Trend Chart (Canvas) for recent games
            if (gameRecords.size >= 2) {
                item {
                    val chronological = remember(gameRecords) {
                        gameRecords.take(12).reversed()
                    }
                    AccuracyTrendChartCard(records = chronological)
                }
            }

            // Win / Draw / Loss Breakdown Bar
            if (totalGames > 0) {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "نمودار نتایج بازی‌ها",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(14.dp)
                                    .clip(RoundedCornerShape(7.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                if (wins > 0) {
                                    Box(
                                        modifier = Modifier
                                            .weight(wins.toFloat())
                                            .fillMaxHeight()
                                            .background(GradeBestColor)
                                    )
                                }
                                if (draws > 0) {
                                    Box(
                                        modifier = Modifier
                                            .weight(draws.toFloat())
                                            .fillMaxHeight()
                                            .background(GradeInaccuracyColor)
                                    )
                                }
                                if (losses > 0) {
                                    Box(
                                        modifier = Modifier
                                            .weight(losses.toFloat())
                                            .fillMaxHeight()
                                            .background(GradeBlunderColor)
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                LegendDot(GradeBestColor, "${stringResource(R.string.win_label)}: $wins".toPersianDigits())
                                LegendDot(GradeInaccuracyColor, "${stringResource(R.string.draw_label)}: $draws".toPersianDigits())
                                LegendDot(GradeBlunderColor, "${stringResource(R.string.loss_label)}: $losses".toPersianDigits())
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = stringResource(R.string.recent_games),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            if (gameRecords.isEmpty()) {
                item {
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
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(56.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.EmojiEvents,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }
                            Text(
                                text = stringResource(R.string.stats_empty_title),
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = stringResource(R.string.stats_empty_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            Button(
                                onClick = onStartGame,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.testTag("stats_start_first_game")
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.start_game))
                            }
                        }
                    }
                }
            } else {
                items(gameRecords, key = { it.id }) { record ->
                    GameHistoryCard(
                        record = record,
                        formattedDate = dateFormat.format(Date(record.timestamp))
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("پاک کردن تاریخچه؟") },
            text = { Text("آیا مطمئنی که می‌خواهی تمام رکوردهای بازی‌ها را حذف کنی؟ پیشرفت معماها حفظ می‌شود.") },
            confirmButton = {
                Button(
                    onClick = {
                        confirmClear = false
                        onClearHistory()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("حذف")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) {
                    Text("انصراف")
                }
            }
        )
    }
}

@Composable
private fun StatsMetricTile(
    icon: ImageVector,
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = accent.copy(alpha = 0.14f),
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = accent,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Column {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(text = label, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun AccuracyTrendChartCard(records: List<GameRecordEntity>) {
    val lineColor = MaterialTheme.colorScheme.primary
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val dotCenter = MaterialTheme.colorScheme.surface
    val accuracies = remember(records) { records.map { it.accuracyPercent.coerceIn(0, 100) } }
    val latest = accuracies.lastOrNull() ?: 0
    val best = accuracies.maxOrNull() ?: 0

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("stats_accuracy_chart")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "روند دقت حرکات (${records.size} بازی اخیر)".toPersianDigits(),
                    style = MaterialTheme.typography.titleSmall
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "بهترین: $best%".toPersianDigits(),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(128.dp)
            ) {
                val padH = 14.dp.toPx()
                val padV = 12.dp.toPx()
                val w = size.width - padH * 2
                val h = size.height - padV * 2

                // Horizontal reference grid lines (0%, 50%, 100%)
                listOf(0f, 0.5f, 1f).forEach { frac ->
                    val y = padV + h * (1f - frac)
                    drawLine(
                        color = gridColor.copy(alpha = 0.65f),
                        start = Offset(padH, y),
                        end = Offset(padH + w, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                val stepX = if (accuracies.size > 1) w / (accuracies.size - 1) else w
                val points = accuracies.mapIndexed { idx, acc ->
                    Offset(
                        x = padH + idx * stepX,
                        y = padV + h * (1f - acc / 100f)
                    )
                }

                if (points.size >= 2) {
                    val linePath = Path().apply {
                        moveTo(points.first().x, points.first().y)
                        for (i in 1 until points.size) {
                            val prev = points[i - 1]
                            val curr = points[i]
                            val cx = (prev.x + curr.x) / 2f
                            cubicTo(cx, prev.y, cx, curr.y, curr.x, curr.y)
                        }
                    }

                    val fillPath = Path().apply {
                        addPath(linePath)
                        lineTo(points.last().x, padV + h)
                        lineTo(points.first().x, padV + h)
                        close()
                    }

                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(lineColor.copy(alpha = 0.28f), lineColor.copy(alpha = 0.02f)),
                            startY = padV,
                            endY = padV + h
                        )
                    )
                    drawPath(
                        path = linePath,
                        color = lineColor,
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }

                points.forEach { p ->
                    drawCircle(color = lineColor, radius = 4.5.dp.toPx(), center = p)
                    drawCircle(color = dotCenter, radius = 2.dp.toPx(), center = p)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "قدیمی‌ترین بازی",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "آخرین دقت: $latest%".toPersianDigits(),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = lineColor
                )
            }
        }
    }
}

@Composable
private fun GameHistoryCard(
    record: GameRecordEntity,
    formattedDate: String
) {
    val (resLabel, resColor) = when (record.result) {
        "WIN" -> stringResource(R.string.win_label) to GradeBestColor
        "LOSS" -> stringResource(R.string.loss_label) to GradeBlunderColor
        else -> stringResource(R.string.draw_label) to GradeInaccuracyColor
    }
    val level = DifficultyLevel.fromId(record.difficultyId)

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = resColor.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = resLabel,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = resColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "سطح ${level.persianTitle} • ${if (record.playerIsWhite) "سفید" else "سیاه"}",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = formattedDate.toPersianDigits(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (record.missedOpportunitiesCount > 0) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.NotificationsActive,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "${record.missedOpportunitiesCount} فرصت از دست رفته".toPersianDigits(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = (if (record.finalScore > 0) "+${record.finalScore}" else "${record.finalScore}").toPersianDigits(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (record.finalScore >= 0) GradeBestColor else GradeBlunderColor
                )
                Text(
                    text = "دقت ${record.accuracyPercent}%".toPersianDigits(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
