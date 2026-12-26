package com.example.data

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.ui.graphics.Color
import org.json.JSONArray
import org.json.JSONObject

enum class BoardTheme(
    val id: String,
    val persianName: String,
    val lightSquare: Color,
    val darkSquare: Color,
    val frameLight: Color,
    val frameDark: Color,
    val coordOnLight: Color,
    val coordOnDark: Color,
    val inlayColor: Color
) {
    WALNUT(
        id = "walnut",
        persianName = "چوب گردو",
        lightSquare = Color(0xFFF0D9B5),
        darkSquare = Color(0xFFB58863),
        frameLight = Color(0xFF634631),
        frameDark = Color(0xFF332215),
        coordOnLight = Color(0xFF8C6342),
        coordOnDark = Color(0xFFF3E2C5),
        inlayColor = Color(0xFFD0A752)
    ),
    EMERALD(
        id = "emerald",
        persianName = "سبز تورنمنت",
        lightSquare = Color(0xFFEEEED2),
        darkSquare = Color(0xFF769656),
        frameLight = Color(0xFF285540),
        frameDark = Color(0xFF143124),
        coordOnLight = Color(0xFF537239),
        coordOnDark = Color(0xFFEEEED2),
        inlayColor = Color(0xFFCBB16D)
    ),
    SAPPHIRE(
        id = "sapphire",
        persianName = "آبی کلاسیک",
        lightSquare = Color(0xFFDEE3E6),
        darkSquare = Color(0xFF6B8DA6),
        frameLight = Color(0xFF2B4357),
        frameDark = Color(0xFF162531),
        coordOnLight = Color(0xFF4F6F87),
        coordOnDark = Color(0xFFEAF0F4),
        inlayColor = Color(0xFFC0C9D1)
    ),
    MARBLE(
        id = "marble",
        persianName = "سنگ مرمر",
        lightSquare = Color(0xFFF2EFE9),
        darkSquare = Color(0xFF8C8F94),
        frameLight = Color(0xFF4A4D52),
        frameDark = Color(0xFF25272A),
        coordOnLight = Color(0xFF676A6F),
        coordOnDark = Color(0xFFF2EFE9),
        inlayColor = Color(0xFFD0B87A)
    );

    companion object {
        fun fromId(id: String?): BoardTheme = entries.find { it.id == id } ?: WALNUT
    }
}

enum class AppColorTheme(
    val id: String,
    val persianName: String,
    val previewPrimary: Color,
    val previewSecondary: Color,
    val previewBgLight: Color
) {
    EMERALD(
        id = "emerald",
        persianName = "زمردی روشن",
        previewPrimary = Color(0xFF1F7A5B),
        previewSecondary = Color(0xFFD19428),
        previewBgLight = Color(0xFFFBF9F4)
    ),
    ROYAL_BLUE(
        id = "royal_blue",
        persianName = "آبی آسمانی",
        previewPrimary = Color(0xFF1F65A6),
        previewSecondary = Color(0xFF0E9AA7),
        previewBgLight = Color(0xFFF5F8FD)
    ),
    WARM_AMBER(
        id = "warm_amber",
        persianName = "کهربایی گرم",
        previewPrimary = Color(0xFFB86B1F),
        previewSecondary = Color(0xFF2D7A6E),
        previewBgLight = Color(0xFFFCF8F2)
    ),
    SOFT_ROSE(
        id = "soft_rose",
        persianName = "یاقوتی ملایم",
        previewPrimary = Color(0xFF9B4163),
        previewSecondary = Color(0xFFD08C3A),
        previewBgLight = Color(0xFFFBF6F8)
    );

    companion object {
        fun fromId(id: String?): AppColorTheme = entries.find { it.id == id } ?: EMERALD
    }
}

enum class AppThemeMode(val id: String, val persianLabel: String) {
    LIGHT("light", "روشن"),
    DARK("dark", "تاریک"),
    SYSTEM("system", "خودکار");

    companion object {
        fun fromId(id: String?): AppThemeMode = entries.find { it.id == id } ?: LIGHT
    }
}

data class SavedActiveGame(
    val difficultyId: Int,
    val playerIsWhite: Boolean,
    val scoringModeEnabled: Boolean,
    val missedAlertsEnabled: Boolean,
    val gameScore: Int,
    val moveUcis: List<String>
)

class GamePreferences(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("shatranj_amuz_prefs", Context.MODE_PRIVATE)

    fun getBoardTheme(): BoardTheme = BoardTheme.fromId(prefs.getString(KEY_BOARD_THEME, null))

    fun setBoardTheme(theme: BoardTheme) {
        prefs.edit().putString(KEY_BOARD_THEME, theme.id).apply()
    }

    fun getAppColorTheme(): AppColorTheme = AppColorTheme.fromId(prefs.getString(KEY_APP_COLOR_THEME, null))

    fun setAppColorTheme(theme: AppColorTheme) {
        prefs.edit().putString(KEY_APP_COLOR_THEME, theme.id).apply()
    }

    fun getThemeMode(): AppThemeMode = AppThemeMode.fromId(prefs.getString(KEY_THEME_MODE, null))

    fun setThemeMode(mode: AppThemeMode) {
        prefs.edit().putString(KEY_THEME_MODE, mode.id).apply()
    }

    fun isSoundEnabled(): Boolean = prefs.getBoolean(KEY_SOUND_ENABLED, true)

    fun setSoundEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SOUND_ENABLED, enabled).apply()
    }

    fun isScoringEnabled(): Boolean = prefs.getBoolean(KEY_SCORING_ENABLED, true)

    fun setScoringEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SCORING_ENABLED, enabled).apply()
    }

    fun isMissedAlertsEnabled(): Boolean = prefs.getBoolean(KEY_MISSED_ALERTS_ENABLED, true)

    fun setMissedAlertsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_MISSED_ALERTS_ENABLED, enabled).apply()
    }

    fun getCompletedPieceGuides(): Set<String> =
        prefs.getStringSet(KEY_COMPLETED_PIECE_GUIDES, emptySet())?.toSet() ?: emptySet()

    fun setCompletedPieceGuides(ids: Set<String>) {
        prefs.edit().putStringSet(KEY_COMPLETED_PIECE_GUIDES, ids).apply()
    }

    fun getCompletedStrategyGuides(): Set<String> =
        prefs.getStringSet(KEY_COMPLETED_STRATEGY_GUIDES, emptySet())?.toSet() ?: emptySet()

    fun setCompletedStrategyGuides(ids: Set<String>) {
        prefs.edit().putStringSet(KEY_COMPLETED_STRATEGY_GUIDES, ids).apply()
    }

    fun saveActiveGame(game: SavedActiveGame) {
        try {
            val obj = JSONObject().apply {
                put("difficultyId", game.difficultyId)
                put("playerIsWhite", game.playerIsWhite)
                put("scoring", game.scoringModeEnabled)
                put("missedAlerts", game.missedAlertsEnabled)
                put("gameScore", game.gameScore)
                put("moves", JSONArray(game.moveUcis))
            }
            prefs.edit().putString(KEY_ACTIVE_GAME, obj.toString()).apply()
        } catch (_: Throwable) {
            // Safe ignore
        }
    }

    fun loadActiveGame(): SavedActiveGame? {
        val raw = prefs.getString(KEY_ACTIVE_GAME, null) ?: return null
        return try {
            val obj = JSONObject(raw)
            val arr = obj.getJSONArray("moves")
            val moves = mutableListOf<String>()
            for (i in 0 until arr.length()) {
                moves.add(arr.getString(i))
            }
            if (moves.isEmpty()) return null
            SavedActiveGame(
                difficultyId = obj.getInt("difficultyId"),
                playerIsWhite = obj.getBoolean("playerIsWhite"),
                scoringModeEnabled = obj.optBoolean("scoring", true),
                missedAlertsEnabled = obj.optBoolean("missedAlerts", true),
                gameScore = obj.optInt("gameScore", 0),
                moveUcis = moves
            )
        } catch (_: Throwable) {
            null
        }
    }

    fun clearActiveGame() {
        prefs.edit().remove(KEY_ACTIVE_GAME).apply()
    }

    companion object {
        private const val KEY_BOARD_THEME = "board_theme"
        private const val KEY_APP_COLOR_THEME = "app_color_theme"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_SOUND_ENABLED = "sound_enabled"
        private const val KEY_SCORING_ENABLED = "scoring_enabled"
        private const val KEY_MISSED_ALERTS_ENABLED = "missed_alerts_enabled"
        private const val KEY_COMPLETED_PIECE_GUIDES = "completed_piece_guides"
        private const val KEY_COMPLETED_STRATEGY_GUIDES = "completed_strategy_guides"
        private const val KEY_ACTIVE_GAME = "active_game_json"
    }
}
