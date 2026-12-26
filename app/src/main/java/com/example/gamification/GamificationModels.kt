package com.example.gamification

enum class MissionPeriod(val persianLabel: String) {
    DAILY("روزانه"),
    WEEKLY("هفتگی")
}

data class PlayerRank(
    val level: Int,
    val title: String,
    val minXp: Int,
    val nextXp: Int?
)

data class MissionDefinition(
    val id: String,
    val title: String,
    val description: String,
    val period: MissionPeriod,
    val target: Int,
    val xpReward: Int
)

data class MissionStatus(
    val definition: MissionDefinition,
    val progress: Int,
    val claimed: Boolean
) {
    val isCompleted: Boolean
        get() = progress >= definition.target

    val canClaim: Boolean
        get() = isCompleted && !claimed

    val fraction: Float
        get() = if (definition.target <= 0) 1f else (progress.toFloat() / definition.target).coerceIn(0f, 1f)
}

data class BadgeDefinition(
    val id: String,
    val title: String,
    val description: String,
    val xpReward: Int
)

data class BadgeStatus(
    val definition: BadgeDefinition,
    val unlocked: Boolean
)

data class GamificationUiState(
    val xp: Int = 0,
    val rank: PlayerRank = GamificationCatalog.ranks.first(),
    val rankProgressFraction: Float = 0f,
    val xpIntoRank: Int = 0,
    val xpNeededForNextRank: Int = 150,
    val streakDays: Int = 0,
    val dailyMissions: List<MissionStatus> = emptyList(),
    val weeklyMissions: List<MissionStatus> = emptyList(),
    val badges: List<BadgeStatus> = emptyList(),
    val claimableCount: Int = 0,
    val unlockedBadgesCount: Int = 0,
    val recentRewardMessage: String? = null
)

object GamificationCatalog {
    val ranks: List<PlayerRank> = listOf(
        PlayerRank(level = 1, title = "نوآموز", minXp = 0, nextXp = 150),
        PlayerRank(level = 2, title = "پیاده‌سوار", minXp = 150, nextXp = 350),
        PlayerRank(level = 3, title = "شوالیه", minXp = 350, nextXp = 650),
        PlayerRank(level = 4, title = "استراتژیست", minXp = 650, nextXp = 1050),
        PlayerRank(level = 5, title = "فرمانده", minXp = 1050, nextXp = 1600),
        PlayerRank(level = 6, title = "استاد باشگاه", minXp = 1600, nextXp = 2300),
        PlayerRank(level = 7, title = "استاد بزرگ", minXp = 2300, nextXp = null)
    )

    val dailyMissions: List<MissionDefinition> = listOf(
        MissionDefinition(
            id = "d_play_game",
            title = "یک بازی کامل",
            description = "امروز ۱ بازی را تا پایان ادامه بده",
            period = MissionPeriod.DAILY,
            target = 1,
            xpReward = 40
        ),
        MissionDefinition(
            id = "d_best_moves",
            title = "چشم تیزبین",
            description = "۵ بهترین حرکت (★) در بازی‌ها ثبت کن",
            period = MissionPeriod.DAILY,
            target = 5,
            xpReward = 35
        ),
        MissionDefinition(
            id = "d_puzzle_no_hint",
            title = "حل معما بدون کمک",
            description = "۱ معمای تاکتیکی را بدون راهنمایی حل کن",
            period = MissionPeriod.DAILY,
            target = 1,
            xpReward = 45
        ),
        MissionDefinition(
            id = "d_lesson_done",
            title = "یادگیری یک درس",
            description = "۱ درس گشایش یا آخر‌بازی را تا انتها ببین",
            period = MissionPeriod.DAILY,
            target = 1,
            xpReward = 30
        )
    )

    val weeklyMissions: List<MissionDefinition> = listOf(
        MissionDefinition(
            id = "w_play_3",
            title = "استمرار هفتگی",
            description = "۳ بازی کامل در این هفته به پایان برسان",
            period = MissionPeriod.WEEKLY,
            target = 3,
            xpReward = 120
        ),
        MissionDefinition(
            id = "w_win_club",
            title = "پیروزی ارزشمند",
            description = "در سطح متوسط یا بالاتر حریف را شکست بده",
            period = MissionPeriod.WEEKLY,
            target = 1,
            xpReward = 150
        ),
        MissionDefinition(
            id = "w_high_accuracy",
            title = "دقت استادانه",
            description = "یک بازی را با دقت ۷۵٪ یا بیشتر تمام کن",
            period = MissionPeriod.WEEKLY,
            target = 1,
            xpReward = 130
        ),
        MissionDefinition(
            id = "w_solve_3_puzzles",
            title = "قهرمان تاکتیک",
            description = "۳ معمای تاکتیکی در این هفته حل کن",
            period = MissionPeriod.WEEKLY,
            target = 3,
            xpReward = 110
        )
    )

    val allMissions: List<MissionDefinition> = dailyMissions + weeklyMissions

    val badges: List<BadgeDefinition> = listOf(
        BadgeDefinition(
            id = "b_first_win",
            title = "اولین پیروزی",
            description = "اولین برد در برابر حریف هوشمند",
            xpReward = 50
        ),
        BadgeDefinition(
            id = "b_no_blunder",
            title = "بازیکن دقیق",
            description = "پایان یک بازی بدون اشتباه بزرگ (??)",
            xpReward = 75
        ),
        BadgeDefinition(
            id = "b_easy_puzzles",
            title = "شکارچی مات",
            description = "حل تمام معماهای سطح آسان",
            xpReward = 90
        ),
        BadgeDefinition(
            id = "b_streak_3",
            title = "زنجیره ۳ روزه",
            description = "تمرین در ۳ روز پیاپی",
            xpReward = 60
        ),
        BadgeDefinition(
            id = "b_lesson_fan",
            title = "دانشجوی شطرنج",
            description = "مرور کامل ۲ درس گشایش یا آخر‌بازی",
            xpReward = 55
        ),
        BadgeDefinition(
            id = "b_rank_knight",
            title = "نشان شوالیه",
            description = "رسیدن به لقب شوالیه یا بالاتر",
            xpReward = 80
        )
    )

    fun rankForXp(xp: Int): PlayerRank {
        val safeXp = xp.coerceAtLeast(0)
        return ranks.lastOrNull { safeXp >= it.minXp } ?: ranks.first()
    }

    fun rankProgress(xp: Int): Triple<Float, Int, Int> {
        val rank = rankForXp(xp)
        val next = rank.nextXp ?: return Triple(1f, (xp - rank.minXp).coerceAtLeast(0), 0)
        val span = (next - rank.minXp).coerceAtLeast(1)
        val into = (xp - rank.minXp).coerceIn(0, span)
        return Triple(into.toFloat() / span.toFloat(), into, span)
    }
}
