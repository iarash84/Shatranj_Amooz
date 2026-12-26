package com.example.gamification

import android.content.Context
import android.content.SharedPreferences
import com.example.chess.ChessPuzzleRepository
import com.example.chess.DifficultyLevel
import com.example.chess.GameResultType
import com.example.chess.PuzzleDifficulty
import com.example.data.GameRecordEntity
import com.example.data.PuzzleProgressEntity
import java.util.Calendar

data class ClaimOutcome(
    val missionTitle: String,
    val xpGained: Int,
    val newRankTitle: String?,
    val newlyUnlockedBadges: List<String>
)

class GamificationStore(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("shatranj_amuz_gamification", Context.MODE_PRIVATE)

    private fun currentDayKey(): Int {
        val cal = Calendar.getInstance()
        return cal.get(Calendar.YEAR) * 1000 + cal.get(Calendar.DAY_OF_YEAR)
    }

    private fun currentWeekKey(): Int {
        val cal = Calendar.getInstance()
        return cal.get(Calendar.YEAR) * 100 + cal.get(Calendar.WEEK_OF_YEAR)
    }

    private fun isYesterday(prevDayKey: Int, todayKey: Int): Boolean {
        if (prevDayKey <= 0) return false
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -1)
        val yesterdayKey = cal.get(Calendar.YEAR) * 1000 + cal.get(Calendar.DAY_OF_YEAR)
        return prevDayKey == yesterdayKey
    }

    private fun ensurePeriodFresh() {
        val today = currentDayKey()
        val week = currentWeekKey()
        val editor = prefs.edit()
        var dirty = false

        if (prefs.getInt(KEY_DAY, 0) != today) {
            editor.putInt(KEY_DAY, today)
            GamificationCatalog.dailyMissions.forEach { m ->
                editor.putInt(progressKey(m.id), 0)
                editor.putBoolean(claimedKey(m.id), false)
            }
            dirty = true
        }

        if (prefs.getInt(KEY_WEEK, 0) != week) {
            editor.putInt(KEY_WEEK, week)
            GamificationCatalog.weeklyMissions.forEach { m ->
                editor.putInt(progressKey(m.id), 0)
                editor.putBoolean(claimedKey(m.id), false)
            }
            dirty = true
        }

        if (dirty) editor.apply()
    }

    private fun touchStreak() {
        val today = currentDayKey()
        val lastDay = prefs.getInt(KEY_LAST_ACTIVE_DAY, 0)
        val currentStreak = prefs.getInt(KEY_STREAK, 0)
        if (lastDay == today) return

        val nextStreak = when {
            isYesterday(lastDay, today) -> currentStreak + 1
            else -> 1
        }
        prefs.edit()
            .putInt(KEY_LAST_ACTIVE_DAY, today)
            .putInt(KEY_STREAK, nextStreak)
            .apply()
    }

    private fun addProgress(missionId: String, amount: Int = 1) {
        val def = GamificationCatalog.allMissions.find { it.id == missionId } ?: return
        val cur = prefs.getInt(progressKey(missionId), 0)
        val updated = (cur + amount).coerceAtMost(def.target)
        if (updated != cur) {
            prefs.edit().putInt(progressKey(missionId), updated).apply()
        }
    }

    private fun unlockedBadgesSet(): MutableSet<String> {
        return prefs.getStringSet(KEY_UNLOCKED_BADGES, emptySet())?.toMutableSet() ?: mutableSetOf()
    }

    private fun completedLessonsSet(): MutableSet<String> {
        return prefs.getStringSet(KEY_COMPLETED_LESSONS, emptySet())?.toMutableSet() ?: mutableSetOf()
    }

    private fun evaluateAndUnlockBadges(
        gameRecords: List<GameRecordEntity>,
        puzzleProgress: List<PuzzleProgressEntity>
    ): List<String> {
        val unlocked = unlockedBadgesSet()
        val newlyUnlocked = mutableListOf<String>()
        var bonusXp = 0

        fun tryUnlock(badgeId: String, condition: Boolean) {
            if (condition && badgeId !in unlocked) {
                val badge = GamificationCatalog.badges.find { it.id == badgeId } ?: return
                unlocked.add(badgeId)
                bonusXp += badge.xpReward
                newlyUnlocked.add(badge.title)
            }
        }

        val easyIds = ChessPuzzleRepository.allPuzzles
            .filter { it.difficulty == PuzzleDifficulty.EASY }
            .map { it.id }
            .toSet()
        val solvedIds = puzzleProgress.filter { it.solved }.map { it.puzzleId }.toSet()

        tryUnlock("b_first_win", gameRecords.any { it.result == "WIN" })
        tryUnlock("b_no_blunder", gameRecords.any { it.totalPlayerMoves >= 3 && it.blunderMoves == 0 })
        tryUnlock("b_easy_puzzles", easyIds.isNotEmpty() && easyIds.all { it in solvedIds })
        tryUnlock("b_streak_3", prefs.getInt(KEY_STREAK, 0) >= 3)
        tryUnlock("b_lesson_fan", completedLessonsSet().size >= 2)
        tryUnlock("b_rank_knight", prefs.getInt(KEY_XP, 0) + bonusXp >= 350)

        if (newlyUnlocked.isNotEmpty()) {
            val newXp = prefs.getInt(KEY_XP, 0) + bonusXp
            prefs.edit()
                .putStringSet(KEY_UNLOCKED_BADGES, unlocked)
                .putInt(KEY_XP, newXp)
                .apply()
            // Re-check rank badge if newly gained XP crossed 350
            if ("b_rank_knight" !in unlocked && newXp >= 350) {
                unlocked.add("b_rank_knight")
                val knightBonus = GamificationCatalog.badges.find { it.id == "b_rank_knight" }?.xpReward ?: 0
                prefs.edit()
                    .putStringSet(KEY_UNLOCKED_BADGES, unlocked)
                    .putInt(KEY_XP, newXp + knightBonus)
                    .apply()
                newlyUnlocked.add("نشان شوالیه")
            }
        }

        return newlyUnlocked
    }

    fun recordBestMove() {
        ensurePeriodFresh()
        touchStreak()
        addProgress("d_best_moves", 1)
    }

    fun recordGameFinished(
        result: GameResultType,
        difficultyId: Int,
        accuracyPercent: Int,
        blunderCount: Int,
        gameRecords: List<GameRecordEntity>,
        puzzleProgress: List<PuzzleProgressEntity>
    ): List<String> {
        ensurePeriodFresh()
        touchStreak()
        addProgress("d_play_game", 1)
        addProgress("w_play_3", 1)
        if (result == GameResultType.WIN && difficultyId >= DifficultyLevel.CLUB.id) {
            addProgress("w_win_club", 1)
        }
        if (accuracyPercent >= 75) {
            addProgress("w_high_accuracy", 1)
        }
        // Grant small passive XP for completing a game
        val baseXp = when (result) {
            GameResultType.WIN -> 25
            GameResultType.DRAW -> 15
            GameResultType.LOSS -> 10
        }
        prefs.edit().putInt(KEY_XP, prefs.getInt(KEY_XP, 0) + baseXp).apply()
        val synthetic = gameRecords + GameRecordEntity(
            difficultyId = difficultyId,
            playerIsWhite = true,
            result = result.name,
            finalScore = 0,
            accuracyPercent = accuracyPercent,
            bestMoves = 0,
            goodMoves = 0,
            inaccuracyMoves = 0,
            mistakeMoves = 0,
            blunderMoves = blunderCount,
            missedOpportunitiesCount = 0,
            totalPlayerMoves = 5
        )
        return evaluateAndUnlockBadges(synthetic, puzzleProgress)
    }

    fun recordPuzzleSolved(
        withoutHint: Boolean,
        gameRecords: List<GameRecordEntity>,
        puzzleProgress: List<PuzzleProgressEntity>
    ): List<String> {
        ensurePeriodFresh()
        touchStreak()
        addProgress("w_solve_3_puzzles", 1)
        if (withoutHint) {
            addProgress("d_puzzle_no_hint", 1)
        }
        val baseXp = if (withoutHint) 18 else 8
        prefs.edit().putInt(KEY_XP, prefs.getInt(KEY_XP, 0) + baseXp).apply()
        return evaluateAndUnlockBadges(gameRecords, puzzleProgress)
    }

    fun recordLessonCompleted(
        lessonId: String,
        gameRecords: List<GameRecordEntity>,
        puzzleProgress: List<PuzzleProgressEntity>
    ): List<String> {
        ensurePeriodFresh()
        touchStreak()
        addProgress("d_lesson_done", 1)
        val lessons = completedLessonsSet()
        if (lessons.add(lessonId)) {
            prefs.edit()
                .putStringSet(KEY_COMPLETED_LESSONS, lessons)
                .putInt(KEY_XP, prefs.getInt(KEY_XP, 0) + 12)
                .apply()
        }
        return evaluateAndUnlockBadges(gameRecords, puzzleProgress)
    }

    fun claimMission(
        missionId: String,
        gameRecords: List<GameRecordEntity>,
        puzzleProgress: List<PuzzleProgressEntity>
    ): ClaimOutcome? {
        ensurePeriodFresh()
        val def = GamificationCatalog.allMissions.find { it.id == missionId } ?: return null
        val prog = prefs.getInt(progressKey(missionId), 0)
        val alreadyClaimed = prefs.getBoolean(claimedKey(missionId), false)
        if (prog < def.target || alreadyClaimed) return null

        val oldXp = prefs.getInt(KEY_XP, 0)
        val oldRank = GamificationCatalog.rankForXp(oldXp)
        val newXp = oldXp + def.xpReward

        prefs.edit()
            .putBoolean(claimedKey(missionId), true)
            .putInt(KEY_XP, newXp)
            .apply()

        val unlockedBadges = evaluateAndUnlockBadges(gameRecords, puzzleProgress)
        val finalRank = GamificationCatalog.rankForXp(prefs.getInt(KEY_XP, newXp))
        val rankUp = if (finalRank.level > oldRank.level) finalRank.title else null

        return ClaimOutcome(
            missionTitle = def.title,
            xpGained = def.xpReward,
            newRankTitle = rankUp,
            newlyUnlockedBadges = unlockedBadges
        )
    }

    fun buildUiState(
        gameRecords: List<GameRecordEntity>,
        puzzleProgress: List<PuzzleProgressEntity>,
        recentMessage: String? = null
    ): GamificationUiState {
        ensurePeriodFresh()
        evaluateAndUnlockBadges(gameRecords, puzzleProgress)

        val xp = prefs.getInt(KEY_XP, 0)
        val rank = GamificationCatalog.rankForXp(xp)
        val (fraction, into, needed) = GamificationCatalog.rankProgress(xp)
        val streak = activeDisplayStreak()

        val daily = GamificationCatalog.dailyMissions.map { def ->
            MissionStatus(
                definition = def,
                progress = prefs.getInt(progressKey(def.id), 0),
                claimed = prefs.getBoolean(claimedKey(def.id), false)
            )
        }
        val weekly = GamificationCatalog.weeklyMissions.map { def ->
            MissionStatus(
                definition = def,
                progress = prefs.getInt(progressKey(def.id), 0),
                claimed = prefs.getBoolean(claimedKey(def.id), false)
            )
        }
        val unlockedSet = unlockedBadgesSet()
        val badges = GamificationCatalog.badges.map { def ->
            BadgeStatus(
                definition = def,
                unlocked = def.id in unlockedSet
            )
        }
        val claimable = (daily + weekly).count { it.canClaim }

        return GamificationUiState(
            xp = xp,
            rank = rank,
            rankProgressFraction = fraction,
            xpIntoRank = into,
            xpNeededForNextRank = needed,
            streakDays = streak,
            dailyMissions = daily,
            weeklyMissions = weekly,
            badges = badges,
            claimableCount = claimable,
            unlockedBadgesCount = badges.count { it.unlocked },
            recentRewardMessage = recentMessage
        )
    }

    private fun activeDisplayStreak(): Int {
        val last = prefs.getInt(KEY_LAST_ACTIVE_DAY, 0)
        val today = currentDayKey()
        return if (last == today || isYesterday(last, today)) {
            prefs.getInt(KEY_STREAK, 0)
        } else {
            0
        }
    }

    companion object {
        private const val KEY_XP = "xp_total"
        private const val KEY_DAY = "active_day_key"
        private const val KEY_WEEK = "active_week_key"
        private const val KEY_STREAK = "streak_days"
        private const val KEY_LAST_ACTIVE_DAY = "last_active_day_key"
        private const val KEY_UNLOCKED_BADGES = "unlocked_badges"
        private const val KEY_COMPLETED_LESSONS = "completed_lessons"

        private fun progressKey(id: String) = "mission_prog_$id"
        private fun claimedKey(id: String) = "mission_claim_$id"
    }
}
