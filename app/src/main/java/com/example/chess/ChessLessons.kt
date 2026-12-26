package com.example.chess

enum class LessonCategory(val persianLabel: String) {
    OPENING("گشایش"),
    ENDGAME("آخر‌بازی")
}

data class ChessLesson(
    val id: String,
    val title: String,
    val category: LessonCategory,
    val subtitle: String,
    val fen: String,
    val lineUci: List<String>, // sequence of moves demonstrating the opening or endgame
    val stepNotes: List<String> // Persian explanation matching each move
)

object ChessLessonRepository {
    val allLessons: List<ChessLesson> = listOf(
        // === OPENINGS (گشایش‌ها) ===
        ChessLesson(
            id = "l_italian",
            title = "گشایش ایتالیایی",
            category = LessonCategory.OPENING,
            subtitle = "کنترل مرکز و حمله سریع به f7",
            fen = ChessBoard.START_FEN,
            lineUci = listOf("e2e4", "e7e5", "g1f3", "b8c6", "f1c4", "f8c5"),
            stepNotes = listOf(
                "سفید با e4 مرکز را باز کرده و مسیر فیل و وزیر را می‌گشاید.",
                "سیاه با e5 همان فضا را در مرکز می‌گیرد.",
                "اسب به f3 می‌رود و به سرباز e5 حمله می‌کند.",
                "سیاه با اسب c6 از سرباز e5 دفاع می‌کند.",
                "فیل به c4 رفته و مستقیم خانه حساس f7 را هدف می‌گیرد.",
                "سیاه با فیل c5 بازی متقارن و کلاسیک ایتالیایی را کامل می‌کند."
            )
        ),
        ChessLesson(
            id = "l_sicilian",
            title = "دفاع سیسیلی",
            category = LessonCategory.OPENING,
            subtitle = "پاسخ تهاجمی و نامتقارن سیاه به e4",
            fen = ChessBoard.START_FEN,
            lineUci = listOf("e2e4", "c7c5", "g1f3", "d7d6", "d2d4", "c5d4"),
            stepNotes = listOf(
                "سفید بازی را با پیشروی استاندارد سرباز شاه آغاز می‌کند.",
                "سیاه با c5 برای مبارزه نامتقارن با مرکز وارد می‌شود.",
                "سفید اسب را گسترش داده و آماده باز کردن مرکز می‌شود.",
                "سیاه خانه e5 را کنترل کرده و مسیر فیل c8 را باز می‌کند.",
                "سفید با d4 مرکز را به چالش می‌کشد.",
                "سیاه با زدن سرباز d4 یک ستون نیمه‌باز c در اختیار می‌گیرد."
            )
        ),
        ChessLesson(
            id = "l_queens_gambit",
            title = "گامبی وزیر",
            category = LessonCategory.OPENING,
            subtitle = "گسترش قدرتمند و کنترل عمیق مرکز",
            fen = ChessBoard.START_FEN,
            lineUci = listOf("d2d4", "d7d5", "c2c4", "e7e6", "b1c3", "g8f6"),
            stepNotes = listOf(
                "سفید با سرباز وزیر یک مرکز مستحکم بنا می‌کند.",
                "سیاه با d5 جلوی گسترش ساده سفید را می‌گیرد.",
                "گامبی وزیر! سفید با c4 سرباز مرکزی سیاه را به چالش می‌کشد.",
                "رد گامبی وزیر: سیاه با e6 از مرکز خود دفاع می‌کند.",
                "اسب c3 فشار بیشتری روی خانه d5 وارد می‌کند.",
                "سیاه اسب f6 را برای تثبیت کامل مرکز به بازی می‌آورد."
            )
        ),
        ChessLesson(
            id = "l_ruy_lopez",
            title = "گشایش روی لوپز (اسپانیایی)",
            category = LessonCategory.OPENING,
            subtitle = "محبوب‌ترین گشایش استراتژیک تاریخ",
            fen = ChessBoard.START_FEN,
            lineUci = listOf("e2e4", "e7e5", "g1f3", "b8c6", "f1b5", "a7a6"),
            stepNotes = listOf(
                "کنترل سریع مرکز با e4.",
                "پاسخ کلاسیک و محکم سیاه با e5.",
                "حمله اسب سفید به سرباز مرکزی سیاه.",
                "دفاع استاندارد اسب c6.",
                "فیل به b5 رفته و به مدافع سرباز e5 یعنی اسب c6 فشار می‌آورد.",
                "سیاه با a6 فیل سفید را مجبور به تصمیم‌گیری می‌کند."
            )
        ),

        // === ENDGAMES (آخر‌بازی‌ها) ===
        ChessLesson(
            id = "l_rook_mate",
            title = "مات با شاه و رخ",
            category = LessonCategory.ENDGAME,
            subtitle = "الگوی بریدن راه شاه و مات پایانی",
            fen = "4k3/8/4K3/8/8/8/8/R7 w - - 0 1",
            lineUci = listOf("a1a8"),
            stepNotes = listOf(
                "وقتی شاه سفید روبه‌روی شاه سیاه قرار دارد (مقابله)، رخ با رفتن به عرض آخر فوراً کیش و مات می‌کند!"
            )
        ),
        ChessLesson(
            id = "l_pawn_promo",
            title = "ترفیع سرباز پیاده",
            category = LessonCategory.ENDGAME,
            subtitle = "همراهی شاه برای رساندن سرباز به وزیر",
            fen = "8/4P3/4K3/8/8/8/8/4k3 w - - 0 1",
            lineUci = listOf("e6d6", "e1d2", "e7e8q"),
            stepNotes = listOf(
                "شاه سفید با کنار رفتن به d6 مسیر پیشروی و ترفیع سرباز را باز می‌کند.",
                "شاه سیاه دیگر نمی‌تواند به خانه e8 برسد.",
                "سرباز با موفقیت به وزیر ترفیع می‌یابد و بازی برده است!"
            )
        ),
        ChessLesson(
            id = "l_opposition",
            title = "اصل مقابله شاه‌ها",
            category = LessonCategory.ENDGAME,
            subtitle = "تصرف خانه‌های کلیدی در آخر‌بازی",
            fen = "4k3/8/8/4K3/4P3/8/8/8 w - - 0 1",
            lineUci = listOf("e5e6", "e8d8", "e6f7"),
            stepNotes = listOf(
                "سفید با حرکت مستقیم به e6 کنترل فضای مقابل را در دست می‌گیرد (مقابله).",
                "شاه سیاه مجبور به عقب‌نشینی به کنار صفحه می‌شود.",
                "حالا شاه سفید جلوتر می‌رود تا مسیر سرباز e4 را تا ترفیع ایمن کند."
            )
        )
    )
}
