package com.example.chess

/**
 * 34 Easy (Mate-in-1) puzzles ordered smoothly from simplest patterns to richer combinations.
 */
internal val easyPuzzles: List<ChessPuzzle> = listOf(
    ChessPuzzle(
        id = "p_01",
        title = "مات در عرض آخر",
        motif = "مات در ۱",
        difficulty = PuzzleDifficulty.EASY,
        fen = "6k1/5ppp/8/8/8/8/5PPP/4R1K1 w - - 0 1",
        solutionUci = listOf("e1e8"),
        hintText = "شاه سیاه پشت سربازهای خودش حبس شده است؛ از رخ استفاده کن.",
        explanation = "رخ با حرکت به e8 در عرض آخر کیش می‌دهد و سربازها راه فرار شاه را بسته‌اند."
    ),
    ChessPuzzle(
        id = "p_51",
        title = "مات عرض هشتم با رخ گوشه",
        motif = "مات در ۱",
        difficulty = PuzzleDifficulty.EASY,
        fen = "6k1/5ppp/8/8/8/8/5PPP/R5K1 w - - 0 1",
        solutionUci = listOf("a1a8"),
        hintText = "ستون a تا عرض آخر کاملاً باز است؛ رخ را به بالای صفحه برسان.",
        explanation = "Ra8# شاه سیاه را پشت سربازهای خودی غافلگیر و کیش و مات می‌کند."
    ),
    ChessPuzzle(
        id = "p_56",
        title = "مات سریع از ستون d",
        motif = "مات در ۱",
        difficulty = PuzzleDifficulty.EASY,
        fen = "6k1/5ppp/8/8/8/8/5PPP/3R2K1 w - - 0 1",
        solutionUci = listOf("d1d8"),
        hintText = "کل ستون d خالی است؛ با رخ به خانه d8 برو.",
        explanation = "Rd8# یک کیش و مات ساده و کلاسیک در عرض آخر می‌سازد."
    ),
    ChessPuzzle(
        id = "p_04",
        title = "مات نردبانی با دو رخ",
        motif = "مات در ۱",
        difficulty = PuzzleDifficulty.EASY,
        fen = "4k3/R7/8/8/8/8/1R6/6K1 w - - 0 1",
        solutionUci = listOf("b2b8"),
        hintText = "رخ ردیف هفتم راه فرار را بسته؛ با رخ دیگر ضربه آخر را بزن.",
        explanation = "رخ b2 به b8 می‌رود و با همکاری رخ a7، کیش و مات نردبانی می‌سازد."
    ),
    ChessPuzzle(
        id = "p_52",
        title = "مات نردبانی سیاه",
        motif = "مات در ۱",
        difficulty = PuzzleDifficulty.EASY,
        fen = "6k1/6r1/8/8/8/8/7r/4K3 b - - 0 1",
        solutionUci = listOf("g7g1"),
        hintText = "رخ h2 عرض دوم را بسته است؛ با رخ g7 عرض اول را فتح کن.",
        explanation = "Rg1# همراه با رخ h2 یک مات نردبانی دقیق برای سیاه می‌سازد."
    ),
    ChessPuzzle(
        id = "p_06",
        title = "مات گوشه صفحه",
        motif = "مات در ۱",
        difficulty = PuzzleDifficulty.EASY,
        fen = "7k/5Q2/5K2/8/8/8/8/8 w - - 0 1",
        solutionUci = listOf("f7g7"),
        hintText = "وزیر را با حمایت شاه سفید به g7 ببر.",
        explanation = "وزیر در g7 زیر پوشش شاه سفید است و شاه سیاه هیچ حرکت قانونی ندارد."
    ),
    ChessPuzzle(
        id = "p_53",
        title = "مات گوشه سیاه",
        motif = "مات در ۱",
        difficulty = PuzzleDifficulty.EASY,
        fen = "8/8/8/8/8/5k2/5q2/7K b - - 0 1",
        solutionUci = listOf("f2g2"),
        hintText = "شاه سیاه از خانه g2 دفاع می‌کند؛ وزیر را به کنار شاه سفید ببر.",
        explanation = "Qg2# با پشتیبانی شاه f3 تمام خانه‌های فرار شاه سفید را می‌بندد."
    ),
    ChessPuzzle(
        id = "p_03",
        title = "مات وزیر با حمایت شاه",
        motif = "مات در ۱",
        difficulty = PuzzleDifficulty.EASY,
        fen = "4k3/7Q/4K3/8/8/8/8/8 w - - 0 1",
        solutionUci = listOf("h7e7"),
        hintText = "وزیر را دقیقاً جلوی شاه سیاه و با محافظت شاه سفید قرار بده.",
        explanation = "وزیر در e7 توسط شاه e6 محافظت می‌شود و تمام خانه‌های فرار شاه سیاه را می‌بندد."
    ),
    ChessPuzzle(
        id = "p_19",
        title = "مات ساده رخ و شاه",
        motif = "مات در ۱",
        difficulty = PuzzleDifficulty.EASY,
        fen = "k7/2R5/1K6/8/8/8/8/8 w - - 0 1",
        solutionUci = listOf("c7c8"),
        hintText = "شاه سفید راه فرار را به سمت جلو بسته؛ با رخ در عرض هشتم کیش بده.",
        explanation = "Rc8# یکی از پایه‌ای‌ترین و مهم‌ترین الگوهای مات آخربازی است."
    ),
    ChessPuzzle(
        id = "p_54",
        title = "مات رخ و شاه در کناره",
        motif = "مات در ۱",
        difficulty = PuzzleDifficulty.EASY,
        fen = "7k/5K2/8/8/8/8/8/6R1 w - - 0 1",
        solutionUci = listOf("g1h1"),
        hintText = "شاه f7 راه فرار به ستون g را بسته است؛ با رخ در ستون h کیش بده.",
        explanation = "Rh1# با همکاری شاه f7 یک مات کلاسیک آخربازی رخ می‌سازد."
    ),
    ChessPuzzle(
        id = "p_18",
        title = "مات عرض آخر با وزیر",
        motif = "مات در ۱",
        difficulty = PuzzleDifficulty.EASY,
        fen = "6k1/5ppp/8/8/8/8/3Q1PPP/6K1 w - - 0 1",
        solutionUci = listOf("d2d8"),
        hintText = "سربازهای سیاه راه فرار شاهشان را بسته‌اند؛ وزیر را به عرض هشتم بفرست.",
        explanation = "Qd8# در عرض آخر کیش و مات کلاسیک می‌سازد."
    ),
    ChessPuzzle(
        id = "p_55",
        title = "مات وزیر در عرض اول",
        motif = "مات در ۱",
        difficulty = PuzzleDifficulty.EASY,
        fen = "6k1/5ppp/8/8/8/8/3q1PPP/6K1 b - - 0 1",
        solutionUci = listOf("d2d1"),
        hintText = "نوبت سیاه است؛ وزیر را به عرض اول بی‌دفاع سفید برسان.",
        explanation = "Qd1# شاه سفید را پشت سربازهای خودش کیش و مات می‌کند."
    ),
    ChessPuzzle(
        id = "p_05",
        title = "مات سیاه در عرض اول",
        motif = "مات در ۱",
        difficulty = PuzzleDifficulty.EASY,
        fen = "6k1/5ppp/8/8/8/8/r4PPP/6K1 b - - 0 1",
        solutionUci = listOf("a2a1"),
        hintText = "نوبت سیاه است؛ از بی‌دفاع بودن عرض اول سفید استفاده کن.",
        explanation = "رخ سیاه با رفتن به a1، شاه سفید را پشت سربازهای خودش کیش و مات می‌کند."
    ),
    ChessPuzzle(
        id = "p_57",
        title = "یورش وزیر سیاه از a2",
        motif = "مات در ۱",
        difficulty = PuzzleDifficulty.EASY,
        fen = "6k1/5ppp/8/8/8/8/q4PPP/6K1 b - - 0 1",
        solutionUci = listOf("a2a1"),
        hintText = "عرض اول سفید کاملاً خالی است؛ وزیر را به a1 ببر.",
        explanation = "Qa1# با استفاده از ضعف عرض اول سفید فوری مات می‌کند."
    ),
    ChessPuzzle(
        id = "p_27",
        title = "مجازات عرض اول بی‌دفاع",
        motif = "مات در ۱",
        difficulty = PuzzleDifficulty.EASY,
        fen = "4r1k1/R4ppp/8/8/8/8/5PPP/6K1 b - - 0 1",
        solutionUci = listOf("e8e1"),
        hintText = "رخ سفید به حمله رفته و عرض اول را خالی گذاشته است!",
        explanation = "Re1# از ضعف عرض اول سفید نهایت استفاده را می‌برد."
    ),
    ChessPuzzle(
        id = "p_26",
        title = "قدرت باتری روی ستون g",
        motif = "مات در ۱",
        difficulty = PuzzleDifficulty.EASY,
        fen = "6k1/5ppp/8/8/8/6Q1/6R1/6K1 w - - 0 1",
        solutionUci = listOf("g3g7"),
        hintText = "وزیر را با حمایت رخ به خانه g7 برسان.",
        explanation = "Qxg7# با دفاع رخ g2، شاه سیاه را در تله سربازهایش مات می‌کند."
    ),
    ChessPuzzle(
        id = "p_23",
        title = "مات با باتری وزیر و رخ",
        motif = "مات در ۱",
        difficulty = PuzzleDifficulty.EASY,
        fen = "6kr/5ppp/8/8/8/5Q2/5RPP/6K1 w - - 0 1",
        solutionUci = listOf("f3f7"),
        hintText = "وزیر و رخ روی ستون f متحد شده‌اند؛ به f7 حمله کن.",
        explanation = "Qxf7# با پشتیبانی رخ f2، شاه سیاه را بین مهره‌های خودش مات می‌کند."
    ),
    ChessPuzzle(
        id = "p_58",
        title = "باتری سیاه روی g2",
        motif = "مات در ۱",
        difficulty = PuzzleDifficulty.EASY,
        fen = "6k1/5ppp/8/8/8/5q2/5rPP/6K1 b - - 0 1",
        solutionUci = listOf("f3g2"),
        hintText = "رخ f2 از خانه g2 دفاع می‌کند؛ با وزیر ضربه آخر را بزن.",
        explanation = "Qxg2# با حمایت رخ f2، شاه سفید را بدون راه فرار مات می‌کند."
    ),
    ChessPuzzle(
        id = "p_16",
        title = "آتش‌باری وزیر و فیل روی g7",
        motif = "مات در ۱",
        difficulty = PuzzleDifficulty.EASY,
        fen = "5rk1/5ppp/8/8/8/2B5/6Q1/6K1 w - - 0 1",
        solutionUci = listOf("g2g7"),
        hintText = "فیل c3 مستقیم خانه g7 را زیر نظر دارد؛ با وزیر ضربه آخر را بزن.",
        explanation = "Qxg7# با حمایت فیل c3، شاه سیاه را در میان مهره‌های خودش مات می‌کند."
    ),
    ChessPuzzle(
        id = "p_59",
        title = "ضربه وزیر و فیل روی h7",
        motif = "مات در ۱",
        difficulty = PuzzleDifficulty.EASY,
        fen = "r4rk1/5ppp/8/8/8/3B4/7Q/6K1 w - - 0 1",
        solutionUci = listOf("h2h7"),
        hintText = "فیل d3 از خانه h7 محافظت می‌کند؛ وزیر را به h7 ببر.",
        explanation = "Qxh7# یکی از رایج‌ترین الگوهای حمله به قلعه کوچک است."
    ),
    ChessPuzzle(
        id = "p_02",
        title = "مات ناپلئونی",
        motif = "مات در ۱",
        difficulty = PuzzleDifficulty.EASY,
        fen = "r1bqkb1r/pppp1ppp/2n2n2/4p2Q/2B1P3/8/PPPP1PPP/RNB1K1NR w KQkq - 4 4",
        solutionUci = listOf("h5f7"),
        hintText = "به ضعف خانه f7 با حمایت فیل c4 دقت کن!",
        explanation = "وزیر با ضربه به f7 و حمایت فیل c4، شاه سیاه را فوراً کیش و مات می‌کند."
    ),
    ChessPuzzle(
        id = "p_60",
        title = "مات ناپلئونی سیاه",
        motif = "مات در ۱",
        difficulty = PuzzleDifficulty.EASY,
        fen = "rnb1k1nr/pppp1ppp/8/2b1p3/4P2q/2N5/PPPP1PPP/R1BQKBNR b KQkq - 0 1",
        solutionUci = listOf("h4f2"),
        hintText = "فیل c5 مستقیم به خانه ضعیف f2 نگاه می‌کند!",
        explanation = "Qxf2# تصویر آینه‌ای مات ناپلئونی برای مهره‌های سیاه است."
    ),
    ChessPuzzle(
        id = "p_17",
        title = "همکاری وزیر و اسب",
        motif = "مات در ۱",
        difficulty = PuzzleDifficulty.EASY,
        fen = "5rk1/5pp1/8/6N1/8/8/7Q/6K1 w - - 0 1",
        solutionUci = listOf("h2h7"),
        hintText = "اسب g5 از خانه h7 محافظت می‌کند!",
        explanation = "وزیر با ورود به h7 و پوشش اسب g5 تمام خانه‌های فرار شاه سیاه را می‌بندد."
    ),
    ChessPuzzle(
        id = "p_61",
        title = "همکاری وزیر و اسب سیاه",
        motif = "مات در ۱",
        difficulty = PuzzleDifficulty.EASY,
        fen = "6k1/5ppp/8/8/6n1/7q/5PPP/5RK1 b - - 0 1",
        solutionUci = listOf("h3h2"),
        hintText = "اسب g4 به خانه h2 چشم دوخته است؛ با وزیر ضربه را بزن.",
        explanation = "Qxh2# با حمایت اسب g4 و محاصره مهره‌های سفید مات کامل می‌سازد."
    ),
    ChessPuzzle(
        id = "p_62",
        title = "وزیر با پشتیبانی سرباز پیشرفته",
        motif = "مات در ۱",
        difficulty = PuzzleDifficulty.EASY,
        fen = "5rk1/5ppp/5P2/8/8/6Q1/5PPP/6K1 w - - 0 1",
        solutionUci = listOf("g3g7"),
        hintText = "سرباز f6 مثل یک تکیه‌گاه محکم از خانه g7 دفاع می‌کند.",
        explanation = "Qxg7# با حمایت سرباز پیشرفته f6 قلعه سیاه را در هم می‌شکند."
    ),
    ChessPuzzle(
        id = "p_21",
        title = "مات شگفت‌انگیز با سرباز",
        motif = "مات در ۱",
        difficulty = PuzzleDifficulty.EASY,
        fen = "r6k/5Q1p/6P1/8/8/8/5PPP/6K1 w - - 0 1",
        solutionUci = listOf("g6g7"),
        hintText = "حتی یک سرباز کوچک هم می‌تواند با حمایت وزیر مات کند!",
        explanation = "g7# با پوشش وزیر f7 شاه سیاه را در گوشه صفحه مات می‌کند."
    ),
    ChessPuzzle(
        id = "p_24",
        title = "مات خفه‌شده سیاه",
        motif = "مات در ۱",
        difficulty = PuzzleDifficulty.EASY,
        fen = "6k1/5ppp/8/8/8/7n/5PPP/6RK b - - 0 1",
        solutionUci = listOf("h3f2"),
        hintText = "شاه سفید در گوشه کاملاً محاصره شده است؛ با اسب کیش بده.",
        explanation = "Nf2# یک مات خفه‌شده زیبا برای سیاه در گوشه صفحه است."
    ),
    ChessPuzzle(
        id = "p_20",
        title = "ضربه سیاه روی g2",
        motif = "مات در ۱",
        difficulty = PuzzleDifficulty.EASY,
        fen = "6k1/1b3ppp/8/8/8/7q/5PPP/5RK1 b - - 0 1",
        solutionUci = listOf("h3g2"),
        hintText = "فیل b7 کل قطر طولانی را تا خانه g2 کنترل می‌کند.",
        explanation = "Qxg2# با حمایت فیل b7 کیش و مات فوری برای سیاه رقم می‌زند."
    ),
    ChessPuzzle(
        id = "p_64",
        title = "همکاری وزیر و فیل روی a2",
        motif = "مات در ۱",
        difficulty = PuzzleDifficulty.EASY,
        fen = "6k1/5ppp/4b3/8/8/8/P1q5/K7 b - - 0 1",
        solutionUci = listOf("c2a2"),
        hintText = "فیل e6 از خانه a2 محافظت می‌کند!",
        explanation = "Qxa2# با پوشش دقیق فیل e6 شاه سفید را در گوشه مات می‌کند."
    ),
    ChessPuzzle(
        id = "p_25",
        title = "مات کلاسیک با دو فیل",
        motif = "مات در ۱",
        difficulty = PuzzleDifficulty.EASY,
        fen = "7k/p7/4B1K1/8/8/8/3B4/8 w - - 0 1",
        solutionUci = listOf("d2c3"),
        hintText = "فیل تیره‌خانه را روی قطر طولانی b2-h8 قرار بده.",
        explanation = "Bc3# با همکاری فیل e6 و شاه g6، شاه سیاه را در گوشه صفحه مات می‌کند."
    ),
    ChessPuzzle(
        id = "p_63",
        title = "مات هوشمندانه با کمک آچمز",
        motif = "مات در ۱",
        difficulty = PuzzleDifficulty.EASY,
        fen = "6rk/6pp/7R/4N3/8/8/5PPP/6K1 w - - 0 1",
        solutionUci = listOf("e5g6"),
        hintText = "سرباز h7 توسط رخ h6 آچمز شده و نمی‌تواند تکان بخورد!",
        explanation = "Ng6# یک مات دیدنی است؛ سرباز h7 به‌خاطر آچمز مطلق حق گرفتن اسب را ندارد."
    ),
    ChessPuzzle(
        id = "p_65",
        title = "ارتقا و مات در عرض آخر",
        motif = "مات در ۱",
        difficulty = PuzzleDifficulty.EASY,
        fen = "6k1/4Pppp/8/8/8/2B5/5PPP/6K1 w - - 0 1",
        solutionUci = listOf("e7e8q"),
        hintText = "سرباز e7 را به وزیر ارتقا بده تا عرض هشتم مسدود شود!",
        explanation = "e8=Q# به‌سادگی با ارتقای سرباز یک کیش و مات فوری می‌سازد."
    ),
    ChessPuzzle(
        id = "p_66",
        title = "ارتقای سیاه و مات در عرض اول",
        motif = "مات در ۱",
        difficulty = PuzzleDifficulty.EASY,
        fen = "6k1/5ppp/8/8/8/8/4pPPP/6K1 b - - 0 1",
        solutionUci = listOf("e2e1q"),
        hintText = "عرض اول سفید بدون مدافع است؛ سرباز را ارتقا بده!",
        explanation = "e1=Q# شاه سفید را پشت سربازهای خودی کیش و مات می‌کند."
    ),
    ChessPuzzle(
        id = "p_22",
        title = "مات با ارتقای سرباز",
        motif = "مات در ۱",
        difficulty = PuzzleDifficulty.EASY,
        fen = "5rk1/4Pppp/8/2B5/8/8/5PPP/5RK1 w - - 0 1",
        solutionUci = listOf("e7f8q"),
        hintText = "رخ سیاه را بزن و سرباز را به وزیر ارتقا بده! فیل c5 پشتیبان آن است.",
        explanation = "exf8=Q# با باز شدن مسیر فیل c5 و دفاع از وزیر تازه، مستقیماً کیش و مات می‌سازد."
    )
)
