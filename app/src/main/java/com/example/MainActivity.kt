package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppThemeMode
import com.example.ui.AppTab
import com.example.ui.ChessViewModel
import com.example.ui.toPersianDigits
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PieceGuideScreen
import com.example.ui.screens.PlayScreen
import com.example.ui.screens.PuzzlesScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.screens.StrategyGuideScreen
import com.example.ui.theme.ShatranjAmuzTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: ChessViewModel = viewModel()
            val gameState by vm.gameState.collectAsStateWithLifecycle()
            val darkTheme = when (gameState.appThemeMode) {
                AppThemeMode.SYSTEM -> isSystemInDarkTheme()
                AppThemeMode.LIGHT -> false
                AppThemeMode.DARK -> true
            }
            ShatranjAmuzTheme(
                darkTheme = darkTheme,
                colorTheme = gameState.appColorTheme
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    ShatranjAmuzApp(viewModel = vm)
                }
            }
        }
    }
}

private data class NavDestination(
    val tab: AppTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val navDestinations = listOf(
    NavDestination(AppTab.HOME, R.string.nav_home, Icons.Filled.Home, Icons.Outlined.Home),
    NavDestination(AppTab.PLAY, R.string.nav_play, Icons.Filled.SportsEsports, Icons.Outlined.SportsEsports),
    NavDestination(AppTab.PUZZLES, R.string.nav_puzzles, Icons.Filled.Extension, Icons.Outlined.Extension),
    NavDestination(AppTab.STATS, R.string.nav_stats, Icons.Filled.BarChart, Icons.Outlined.BarChart),
    NavDestination(AppTab.SETTINGS, R.string.nav_settings, Icons.Filled.Settings, Icons.Outlined.Settings)
)

@Composable
fun ShatranjAmuzApp(viewModel: ChessViewModel = viewModel()) {
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val gameState by viewModel.gameState.collectAsStateWithLifecycle()
    val puzzleState by viewModel.puzzleState.collectAsStateWithLifecycle()
    val gameRecords by viewModel.gameRecords.collectAsStateWithLifecycle()
    val puzzleProgress by viewModel.puzzleProgress.collectAsStateWithLifecycle()
    val gamificationState by viewModel.gamificationState.collectAsStateWithLifecycle()
    var isAboutOpen by remember { mutableStateOf(false) }

    // Handle back button on secondary tabs to return to Home cleanly
    val hasSubScreenBack = isAboutOpen || puzzleState.isPieceGuideOpen || puzzleState.isStrategyGuideOpen ||
        (currentTab == AppTab.PUZZLES && (puzzleState.activePuzzle != null || puzzleState.activeLesson != null)) ||
        (currentTab == AppTab.PLAY && gameState.isReviewMode)
    BackHandler(enabled = currentTab != AppTab.HOME && !hasSubScreenBack) {
        viewModel.selectTab(AppTab.HOME)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useRail) {
                    Column {
                        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
                        NavigationBar(
                            windowInsets = WindowInsets.navigationBars,
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 0.dp
                        ) {
                        navDestinations.forEach { dest ->
                            val selected = currentTab == dest.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    isAboutOpen = false
                                    viewModel.selectTab(dest.tab)
                                },
                                icon = {
                                    if (dest.tab == AppTab.STATS && gamificationState.claimableCount > 0) {
                                        BadgedBox(badge = { Badge { Text("${gamificationState.claimableCount}".toPersianDigits()) } }) {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = stringResource(dest.labelRes)
                                            )
                                        }
                                    } else {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = stringResource(dest.labelRes)
                                        )
                                    }
                                },
                                label = {
                                    Text(
                                        text = stringResource(dest.labelRes),
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                modifier = Modifier.testTag("nav_${dest.tab.route}")
                            )
                        }
                    }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                        navDestinations.forEach { dest ->
                            val selected = currentTab == dest.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    isAboutOpen = false
                                    viewModel.selectTab(dest.tab)
                                },
                                icon = {
                                    if (dest.tab == AppTab.STATS && gamificationState.claimableCount > 0) {
                                        BadgedBox(badge = { Badge { Text("${gamificationState.claimableCount}".toPersianDigits()) } }) {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = stringResource(dest.labelRes)
                                            )
                                        }
                                    } else {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = stringResource(dest.labelRes)
                                        )
                                    }
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag("rail_${dest.tab.route}")
                            )
                        }
                    }
                    VerticalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
                }

                if (isAboutOpen) {
                    AboutScreen(
                        onBack = { isAboutOpen = false },
                        modifier = Modifier.weight(1f)
                    )
                } else if (puzzleState.isPieceGuideOpen) {
                    PieceGuideScreen(
                        boardTheme = gameState.boardTheme,
                        soundEnabled = gameState.soundEnabled,
                        completedPieces = puzzleState.completedPieceGuides,
                        onPieceChallengeCompleted = viewModel::completePieceGuide,
                        onBack = viewModel::closePieceGuide,
                        modifier = Modifier.weight(1f)
                    )
                } else if (puzzleState.isStrategyGuideOpen) {
                    StrategyGuideScreen(
                        boardTheme = gameState.boardTheme,
                        soundEnabled = gameState.soundEnabled,
                        completedLessonIds = puzzleState.completedStrategyGuides,
                        onLessonCompleted = viewModel::completeStrategyGuide,
                        onBack = viewModel::closeStrategyGuide,
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    Crossfade(
                        targetState = currentTab,
                        animationSpec = tween(durationMillis = 220),
                        label = "tab_crossfade",
                        modifier = Modifier.weight(1f)
                    ) { tab ->
                        when (tab) {
                            AppTab.HOME -> HomeScreen(
                                gameState = gameState,
                                gamificationState = gamificationState,
                                gameRecords = gameRecords,
                                puzzleProgress = puzzleProgress,
                                completedPieceGuidesCount = puzzleState.completedPieceGuides.size,
                                completedStrategyGuidesCount = puzzleState.completedStrategyGuides.size,
                                onSelectDifficulty = viewModel::setDifficulty,
                                onSelectColor = viewModel::setPlayerColor,
                                onStartNewGame = { viewModel.startNewGame(navigateToPlay = true) },
                                onContinueGame = viewModel::continueOrStartGame,
                                onOpenPuzzle = viewModel::openPuzzle,
                                onOpenPuzzlesTab = { viewModel.selectTab(AppTab.PUZZLES) },
                                onOpenPieceGuide = viewModel::openPieceGuide,
                                onOpenStrategyGuide = viewModel::openStrategyGuide,
                                onOpenMissions = { viewModel.selectTab(AppTab.STATS) },
                                onOpenSettings = { viewModel.selectTab(AppTab.SETTINGS) }
                            )

                            AppTab.PLAY -> PlayScreen(
                                state = gameState,
                                onSquareClick = viewModel::onSquareTapped,
                                onDragMove = viewModel::onDragMove,
                                onUndo = viewModel::undoMove,
                                onHint = viewModel::requestHint,
                                onFlip = viewModel::flipBoard,
                                onResign = viewModel::resignGame,
                                onNewGame = { viewModel.startNewGame(navigateToPlay = true) },
                                onToggleScoring = viewModel::toggleScoringMode,
                                onToggleMissedAlerts = viewModel::toggleMissedAlerts,
                                onToggleSound = viewModel::toggleSound,
                                onDismissMissedNotification = viewModel::dismissMissedNotification,
                                onPreviewMissed = viewModel::previewMissedOpportunity,
                                onExitMissedPreview = viewModel::exitMissedPreview,
                                onRewindToMissed = viewModel::rewindToMissedAndTryAgain,
                                onConfirmPromotion = viewModel::confirmPromotion,
                                onCancelPromotion = viewModel::cancelPromotion,
                                onDismissGameOver = viewModel::dismissGameOverDialog,
                                onEnterReview = viewModel::enterReviewMode,
                                onExitReview = viewModel::exitReviewMode,
                                onReviewFirst = viewModel::stepReviewFirst,
                                onReviewPrev = viewModel::stepReviewPrev,
                                onReviewNext = viewModel::stepReviewNext,
                                onReviewLast = viewModel::stepReviewLast
                            )

                            AppTab.PUZZLES -> PuzzlesScreen(
                                state = puzzleState,
                                boardTheme = gameState.boardTheme,
                                puzzleProgress = puzzleProgress,
                                onFilterChange = viewModel::setPuzzleFilter,
                                onOpenPuzzle = viewModel::openPuzzle,
                                onClosePuzzle = viewModel::closePuzzle,
                                onSquareClick = viewModel::onPuzzleSquareTapped,
                                onDragMove = viewModel::onPuzzleDragMove,
                                onShowHint = viewModel::showPuzzleHint,
                                onConfirmPromotion = viewModel::confirmPuzzlePromotion,
                                onCancelPromotion = viewModel::cancelPuzzlePromotion,
                                onRetry = viewModel::retryActivePuzzle,
                                onNextPuzzle = viewModel::openNextPuzzle,
                                onOpenLesson = viewModel::openLesson,
                                onCloseLesson = viewModel::closeLesson,
                                onLessonNext = viewModel::lessonNext,
                                onLessonPrev = viewModel::lessonPrev,
                                onLessonReset = viewModel::lessonReset,
                                onOpenPieceGuide = viewModel::openPieceGuide,
                                onOpenStrategyGuide = viewModel::openStrategyGuide
                            )

                            AppTab.STATS -> StatsScreen(
                                gameRecords = gameRecords,
                                puzzleProgress = puzzleProgress,
                                gamificationState = gamificationState,
                                onClaimMission = viewModel::claimMission,
                                onDismissRewardBanner = viewModel::dismissRewardBanner,
                                onStartGame = { viewModel.startNewGame(navigateToPlay = true) },
                                onClearHistory = viewModel::clearHistory
                            )

                            AppTab.SETTINGS -> SettingsScreen(
                                gameState = gameState,
                                gameRecordsCount = gameRecords.size,
                                onSelectAppThemeMode = viewModel::setAppThemeMode,
                                onSelectAppColorTheme = viewModel::setAppColorTheme,
                                onSelectBoardTheme = viewModel::setBoardTheme,
                                onToggleSound = viewModel::toggleSound,
                                onToggleScoring = viewModel::toggleScoringMode,
                                onToggleMissedAlerts = viewModel::toggleMissedAlerts,
                                onResetAppearance = viewModel::resetAppearanceSettings,
                                onClearHistory = viewModel::clearHistory,
                                onOpenAbout = { isAboutOpen = true }
                            )
                        }
                    }
                }
            }
        }
    }
}
