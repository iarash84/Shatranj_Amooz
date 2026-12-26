package com.example.chess

/**
 * 30 Hard forced Mate-in-2 puzzles: every opponent reply is strictly forced.
 * Ordered progressively from direct Queen+Knight mates to historic sacrifices and the Opera Game.
 */
internal val hardPuzzles: List<ChessPuzzle> = listOf(
    ChessPuzzle(
        id = "p_15",
        title = "مات دو حرکتی با وزیر و اسب",
        motif = "مات در ۲",
        difficulty = PuzzleDifficulty.HARD,
        fen = "6k1/5ppp/8/4N3/8/5Q2/5PPP/6K1 w - - 0 1",
        solutionUci = listOf("f3f7", "g8h8", "f7f8"),
        hintText = "با حمایت اسب e5 به خانه حساس f7 حمله کن!",
        explanation = "Qxf7+ شاه را مجبور به عقب‌نشینی به h8 می‌کند و سپس Qf8# کیش و مات می‌کند."
    ),
    ChessPuzzle(
        id = "p_47",
        title = "یورش سیاه با وزیر و اسب",
        motif = "مات در ۲",
        difficulty = PuzzleDifficulty.HARD,
        fen = "6k1/5ppp/5q2/8/4n3/8/5PPP/6K1 b - - 0 1",
        solutionUci = listOf("f6f2", "g1h1", "f2f1"),
        hintText = "اسب e4 از خانه f2 دفاع می‌کند؛ با وزیر حمله را شروع کن.",
        explanation = "Qxf2+ شاه سفید را به گوشه h1 می‌فرستد و Qf1# بازی را تمام می‌کند."
    ),
    ChessPuzzle(
        id = "p_40",
        title = "انحراف رخ در عرض آخر",
        motif = "مات در ۲",
        difficulty = PuzzleDifficulty.HARD,
        fen = "3r2k1/5ppp/8/8/8/8/4RPPP/4R1K1 w - - 0 1",
        solutionUci = listOf("e2e8", "d8e8", "e1e8"),
        hintText = "با یکی از رخ‌ها قربانی بده تا رخ دفاعی حریف از سر راه برداشته شود.",
        explanation = "Re8+ رخ سیاه را به e8 می‌کشاند و با Rxe8# بازی تمام می‌شود."
    ),
    ChessPuzzle(
        id = "p_85",
        title = "انحراف رخ از جناح وزیر",
        motif = "مات در ۲",
        difficulty = PuzzleDifficulty.HARD,
        fen = "2r3k1/5ppp/8/8/8/8/4RPPP/4R1K1 w - - 0 1",
        solutionUci = listOf("e2e8", "c8e8", "e1e8"),
        hintText = "تنها مدافع عرض هشتم رخ c8 است؛ آن را منحرف کن!",
        explanation = "Re8+ رخ c8 را مجبور به گرفتن می‌کند و Rxe8# کیش و مات کامل است."
    ),
    ChessPuzzle(
        id = "p_43",
        title = "ضربه سیاه با دو رخ",
        motif = "مات در ۲",
        difficulty = PuzzleDifficulty.HARD,
        fen = "4r1k1/4rppp/8/8/8/8/5PPP/3R2K1 b - - 0 1",
        solutionUci = listOf("e7e1", "d1e1", "e8e1"),
        hintText = "نوبت سیاه است؛ رخ جلویی را قربانی کن تا عرض اول سفید فرو بریزد.",
        explanation = "Re1+ تنها دفاع سفید را نابود می‌کند و Rxe1# کیش و مات است."
    ),
    ChessPuzzle(
        id = "p_86",
        title = "انحراف رخ b1 سفید",
        motif = "مات در ۲",
        difficulty = PuzzleDifficulty.HARD,
        fen = "4r1k1/4rppp/8/8/8/8/5PPP/1R4K1 b - - 0 1",
        solutionUci = listOf("e7e1", "b1e1", "e8e1"),
        hintText = "رخ b1 تنها نگهبان عرض اول است؛ با قربانی رخ آن را بردار.",
        explanation = "Re1+! پس از Rxe1 اجباری، Rxe1# بازی را می‌بندد."
    ),
    ChessPuzzle(
        id = "p_41",
        title = "هجوم مرگبار روی h7",
        motif = "مات در ۲",
        difficulty = PuzzleDifficulty.HARD,
        fen = "5rk1/5ppp/8/5N2/8/7Q/8/6KR w - - 0 1",
        solutionUci = listOf("f5e7", "g8h8", "h3h7"),
        hintText = "ابتدا با اسب شاه را به گوشه h8 بران؛ سپس ضربه نهایی با وزیر!",
        explanation = "Ne7+ شاه را مجبور به Kh8 می‌کند و Qxh7# با پشتیبانی رخ h1 مات کامل است."
    ),
    ChessPuzzle(
        id = "p_42",
        title = "آسیاب و کیش دوگانه روی g8",
        motif = "مات در ۲",
        difficulty = PuzzleDifficulty.HARD,
        fen = "5rk1/5ppp/8/8/8/2B5/6R1/6QK w - - 0 1",
        solutionUci = listOf("g2g7", "g8h8", "g7g8"),
        hintText = "با رخ در g7 کیش بده و سپس برای یک کیش دوگانه جادویی آماده شو!",
        explanation = "Rxg7+ شاه را به h8 می‌راند و Rg8# با کیش دوگانه فیل c3 و حمایت وزیر g1 مات می‌کند."
    ),
    ChessPuzzle(
        id = "p_93",
        title = "کیش دوگانه از قطر b2",
        motif = "مات در ۲",
        difficulty = PuzzleDifficulty.HARD,
        fen = "5rk1/5ppp/8/8/8/8/1B4R1/6QK w - - 0 1",
        solutionUci = listOf("g2g7", "g8h8", "g7g8"),
        hintText = "فیل b2 روی قطر طولانی منتظر لحظه‌ی کیش دوگانه است!",
        explanation = "Rxg7+ Kh8 اجباری است و Rg8# با کیش دوگانه فیل b2 مات می‌کند."
    ),
    ChessPuzzle(
        id = "p_48",
        title = "کیش دوگانه سیاه روی g1",
        motif = "مات در ۲",
        difficulty = PuzzleDifficulty.HARD,
        fen = "6qk/6r1/2b5/8/8/8/5PPP/5RK1 b - - 0 1",
        solutionUci = listOf("g7g2", "g1h1", "g2g1"),
        hintText = "با رخ روی g2 بزن تا زمینه یک کیش دوگانه با فیل c6 آماده شود!",
        explanation = "Rxg2+ Kh1 اجباری است و سپس Rg1# با کیش دوگانه فیل c6 و دفاع وزیر g8 مات می‌شود."
    ),
    ChessPuzzle(
        id = "p_94",
        title = "آسیاب سیاه از قطر b7",
        motif = "مات در ۲",
        difficulty = PuzzleDifficulty.HARD,
        fen = "6qk/1b4r1/8/8/8/8/5PPP/5RK1 b - - 0 1",
        solutionUci = listOf("g7g2", "g1h1", "g2g1"),
        hintText = "فیل b7 خط مرگباری به سمت h1 دارد؛ حمله را با رخ شروع کن!",
        explanation = "Rxg2+ Kh1 و سپس Rg1# با کیش دوگانه فیل b7 کیش و مات است."
    ),
    ChessPuzzle(
        id = "p_13",
        title = "قربانی وزیر در عرض آخر",
        motif = "مات در ۲",
        difficulty = PuzzleDifficulty.HARD,
        fen = "r5k1/5ppp/8/8/8/8/4QPPP/4R1K1 w - - 0 1",
        solutionUci = listOf("e2e8", "a8e8", "e1e8"),
        hintText = "شجاع باش! با قربانی وزیر، رخ حریف را به دام بینداز.",
        explanation = "پس از Qe8+! تنها پاسخ سیاه Rxe8 است و سپس Rxe8# کیش و مات کامل می‌شود."
    ),
    ChessPuzzle(
        id = "p_87",
        title = "قربانی وزیر مقابل رخ b8",
        motif = "مات در ۲",
        difficulty = PuzzleDifficulty.HARD,
        fen = "1r4k1/5ppp/8/8/8/8/4QPPP/4R1K1 w - - 0 1",
        solutionUci = listOf("e2e8", "b8e8", "e1e8"),
        hintText = "وزیر را فدا کن تا رخ سیاه از دفاع عرض هشتم جدا شود!",
        explanation = "Qe8+! Rxe8 اجباری است و Rxe8# کیش و مات بدون دفاع می‌سازد."
    ),
    ChessPuzzle(
        id = "p_91",
        title = "قربانی وزیر در ستون d",
        motif = "مات در ۲",
        difficulty = PuzzleDifficulty.HARD,
        fen = "r5k1/5ppp/8/8/8/8/3Q1PPP/3R2K1 w - - 0 1",
        solutionUci = listOf("d2d8", "a8d8", "d1d8"),
        hintText = "ستون d باز است؛ با قربانی وزیر ضربه آخر را با رخ آماده کن.",
        explanation = "Qd8+! Rxd8 و سپس Rxd8# عرض هشتم را کاملاً تسخیر می‌کند."
    ),
    ChessPuzzle(
        id = "p_88",
        title = "قربانی وزیر سیاه در عرض اول",
        motif = "مات در ۲",
        difficulty = PuzzleDifficulty.HARD,
        fen = "4r1k1/4qppp/8/8/8/8/5PPP/R5K1 b - - 0 1",
        solutionUci = listOf("e7e1", "a1e1", "e8e1"),
        hintText = "نوبت سیاه است؛ وزیر را روی e1 قربانی کن تا رخ a1 منحرف شود!",
        explanation = "Qe1+! Rxe1 و سپس Rxe1# کیش و مات کامل برای سیاه است."
    ),
    ChessPuzzle(
        id = "p_92",
        title = "قربانی وزیر سیاه در ستون d",
        motif = "مات در ۲",
        difficulty = PuzzleDifficulty.HARD,
        fen = "3r2k1/5ppp/8/8/8/8/3q1PPP/R5K1 b - - 0 1",
        solutionUci = listOf("d2d1", "a1d1", "d8d1"),
        hintText = "سفید پشت سربازهای خودش حبس است؛ با قربانی وزیر خط d را پاک کن!",
        explanation = "Qd1+! Rxd1 اجباری است و Rxd1# بازی را به پایان می‌رساند."
    ),
    ChessPuzzle(
        id = "p_46",
        title = "قربانی ارتقا به وزیر",
        motif = "مات در ۲",
        difficulty = PuzzleDifficulty.HARD,
        fen = "5rk1/4Pppp/2B5/8/8/8/5PPP/4R1K1 w - - 0 1",
        solutionUci = listOf("e7f8q", "g8f8", "e1e8"),
        hintText = "با گرفتن رخ و ارتقا به وزیر، شاه سیاه را مجبور به آمدن به f8 کن!",
        explanation = "exf8=Q+ Kxf8 و سپس Re8# با پوشش فیل c6 کیش و مات زیبا می‌سازد."
    ),
    ChessPuzzle(
        id = "p_49",
        title = "قربانی ارتقای سیاه",
        motif = "مات در ۲",
        difficulty = PuzzleDifficulty.HARD,
        fen = "4r1k1/5ppp/8/8/8/2b5/4pPPP/5RK1 b - - 0 1",
        solutionUci = listOf("e2f1q", "g1f1", "e8e1"),
        hintText = "فیل c3 خانه e1 را کنترل می‌کند؛ با قربانی ارتقا شاه را به دام بینداز!",
        explanation = "exf1=Q+ Kxf1 اجباری است و سپس Re1# با حمایت فیل c3 کیش و مات است."
    ),
    ChessPuzzle(
        id = "p_89",
        title = "قربانی وزیر در مات عربی",
        motif = "مات در ۲",
        difficulty = PuzzleDifficulty.HARD,
        fen = "5r1k/8/5N2/8/8/8/6Q1/6RK w - - 0 1",
        solutionUci = listOf("g2g8", "f8g8", "g1g8"),
        hintText = "اسب f6 از خانه g8 محافظت می‌کند؛ با وزیر شروع کن!",
        explanation = "Qg8+!! Rxg8 اجباری است و سپس Rxg8# الگوی درخشان مات عربی می‌سازد."
    ),
    ChessPuzzle(
        id = "p_90",
        title = "قربانی وزیر سیاه در مات عربی",
        motif = "مات در ۲",
        difficulty = PuzzleDifficulty.HARD,
        fen = "6rk/6q1/8/8/8/5n2/8/5R1K b - - 0 1",
        solutionUci = listOf("g7g1", "f1g1", "g8g1"),
        hintText = "اسب f3 هم از خانه g1 دفاع می‌کند و هم راه h2 را بسته است!",
        explanation = "Qg1+!! Rxg1 اجباری است و Rxg1# یک مات عربی تمام‌عیار می‌سازد."
    ),
    ChessPuzzle(
        id = "p_45",
        title = "قربانی وزیر آناستازیا",
        motif = "مات در ۲",
        difficulty = PuzzleDifficulty.HARD,
        fen = "7k/4Npp1/8/8/8/3Q4/6K1/R7 w - - 0 1",
        solutionUci = listOf("d3h7", "h8h7", "a1h1"),
        hintText = "یک قربانی شجاعانه با وزیر در خانه h7 همه چیز را برای رخ آماده می‌کند!",
        explanation = "Qh7+!! Kxh7 تنها حرکت است و سپس Rh1# الگوی درخشان مات آناستازیا را می‌سازد."
    ),
    ChessPuzzle(
        id = "p_97",
        title = "قربانی آناستازیا در گوشه وزیر",
        motif = "مات در ۲",
        difficulty = PuzzleDifficulty.HARD,
        fen = "k7/1ppN4/8/8/8/4Q3/1K6/7R w - - 0 1",
        solutionUci = listOf("e3a7", "a8a7", "h1a1"),
        hintText = "اسب d7 راه‌های فرار شاه به سمت ستون b را کاملاً بسته است!",
        explanation = "Qa7+!! Kxa7 اجباری است و سپس Ra1# مات آناستازیای خیره‌کننده را رقم می‌زند."
    ),
    ChessPuzzle(
        id = "p_98",
        title = "قربانی آناستازیا (سیاه)",
        motif = "مات در ۲",
        difficulty = PuzzleDifficulty.HARD,
        fen = "r7/6k1/3q4/8/8/8/4nPP1/7K b - - 0 1",
        solutionUci = listOf("d6h2", "h1h2", "a8h8"),
        hintText = "وزیر را در h2 قربانی کن تا رخ a8 مسیر ستون h را تمام کند!",
        explanation = "Qh2+!! Kxh2 اجباری است و سپس Rh8# کیش و مات زیبا می‌سازد."
    ),
    ChessPuzzle(
        id = "p_14",
        title = "میراث فیلی‌دور",
        motif = "مات در ۲",
        difficulty = PuzzleDifficulty.HARD,
        fen = "5r1k/6pp/7N/8/8/1Q6/5PPP/6K1 w - - 0 1",
        solutionUci = listOf("b3g8", "f8g8", "h6f7"),
        hintText = "با قربانی خیره‌کننده وزیر روی g8 راه مات خفه‌شده را باز کن!",
        explanation = "Qg8+!! سیاه را مجبور به Rxg8 می‌کند و سپس Nf7# مات خفه‌شده افسانه‌ای است."
    ),
    ChessPuzzle(
        id = "p_95",
        title = "میراث فیلی‌دور در گوشه وزیر",
        motif = "مات در ۲",
        difficulty = PuzzleDifficulty.HARD,
        fen = "k1r5/pp6/N7/8/8/6Q1/PPP5/1K6 w - - 0 1",
        solutionUci = listOf("g3b8", "c8b8", "a6c7"),
        hintText = "با قربانی وزیر روی b8، رخ سیاه را در کنار شاه خودش زندانی کن!",
        explanation = "Qb8+!! Rxb8 اجباری است و سپس Nc7# مات خفه‌شده کلاسیک می‌سازد."
    ),
    ChessPuzzle(
        id = "p_44",
        title = "میراث فیلی‌دور (سیاه)",
        motif = "مات در ۲",
        difficulty = PuzzleDifficulty.HARD,
        fen = "6k1/5ppp/1q6/8/8/7n/6PP/5R1K b - - 0 1",
        solutionUci = listOf("b6g1", "f1g1", "h3f2"),
        hintText = "وزیر سیاه را روی g1 قربانی کن تا رخ سفید خودش شاه را حبس کند!",
        explanation = "Qg1+!! Rxg1 اجباری است و سپس Nf2# شاه سفید را خفه و مات می‌کند."
    ),
    ChessPuzzle(
        id = "p_96",
        title = "میراث فیلی‌دور سیاه (گوشه وزیر)",
        motif = "مات در ۲",
        difficulty = PuzzleDifficulty.HARD,
        fen = "1k6/ppp5/6q1/8/8/n7/PP6/K1R5 b - - 0 1",
        solutionUci = listOf("g6b1", "c1b1", "a3c2"),
        hintText = "وزیر سیاه را به b1 بفرست تا شاه سفید کاملاً خفه شود!",
        explanation = "Qb1+!! Rxb1 اجباری است و سپس Nc2# مات خفه‌شده بی‌نظیر می‌سازد."
    ),
    ChessPuzzle(
        id = "p_50",
        title = "قربانی جاودان اپرا (مورفی)",
        motif = "مات در ۲",
        difficulty = PuzzleDifficulty.HARD,
        fen = "4kb1r/3n1ppp/p7/6B1/8/1Q6/5PPP/3R2K1 w - - 0 1",
        solutionUci = listOf("b3b8", "d7b8", "d1d8"),
        hintText = "از مشهورترین حرکت تاریخ شطرنج الهام بگیر: وزیر را جلوی اسب و رخ قربانی کن!",
        explanation = "Qb8+!! Nxb8 اجباری است و سپس Rd8# با پشتیبانی فیل g5، مات تاریخی اپرا را رقم می‌زند."
    ),
    ChessPuzzle(
        id = "p_99",
        title = "ضربه اپرا با مهره سیاه",
        motif = "مات در ۲",
        difficulty = PuzzleDifficulty.HARD,
        fen = "3r2k1/5ppp/1q6/8/6b1/P7/3N1PPP/4KB1R b - - 0 1",
        solutionUci = listOf("b6b1", "d2b1", "d8d1"),
        hintText = "وزیر را در b1 قربانی کن تا مسیر ستون d برای رخ و فیل g4 باز شود!",
        explanation = "Qb1+!! Nxb1 اجباری است و سپس Rd1# با پوشش فیل g4 مات تاریخی اپرا را برای سیاه می‌سازد."
    ),
    ChessPuzzle(
        id = "p_100",
        title = "معمای صدم: نبرد جاودان اپرا (۱۸۵۸)",
        motif = "مات در ۲",
        difficulty = PuzzleDifficulty.HARD,
        fen = "4kb1r/p2n1ppp/4q3/4p1B1/4P3/1Q6/PPP2PPP/2KR4 w k - 0 1",
        solutionUci = listOf("b3b8", "d7b8", "d1d8"),
        hintText = "پوزیشن واقعی بازی معروف پل مورفی در سال ۱۸۵۸! با یک قربانی ابدی بازی را تمام کن.",
        explanation = "Qb8+!! Nxb8 تنها حرکت است و Rd8# یکی از ماندگارترین کیش و مات‌های تاریخ شطرنج است."
    )
)
