package com.example.chess

/**
 * 36 Medium tactical puzzles: captures, knight/queen/bishop forks, skewers, pins,
 * discovered checks, classic named checkmates, and tactical underpromotions.
 */
internal val mediumPuzzles: List<ChessPuzzle> = listOf(
    ChessPuzzle(
        id = "p_12",
        title = "شکار وزیر بی‌دفاع",
        motif = "برتری مادی",
        difficulty = PuzzleDifficulty.MEDIUM,
        fen = "r1b1k3/pp3ppp/8/3q4/8/2N5/PPP2PPP/R3K2R w KQq - 0 1",
        solutionUci = listOf("c3d5"),
        hintText = "به مرکز صفحه نگاه کن؛ آیا اسب سفید می‌تواند وزیر سیاه را بزند؟",
        explanation = "اسب با گرفتن وزیر در d5 برتری قاطع مادی به دست می‌آورد."
    ),
    ChessPuzzle(
        id = "p_67",
        title = "گرفتن رخ سرگردان",
        motif = "برتری مادی",
        difficulty = PuzzleDifficulty.MEDIUM,
        fen = "r3k3/pp3ppp/8/8/3r4/5N2/PPP2PPP/R3K2R w KQq - 0 1",
        solutionUci = listOf("f3d4"),
        hintText = "رخ سیاه بدون هیچ محافظی در مرکز صفحه ایستاده است!",
        explanation = "Nxd4 یک رخ کامل را رایگان می‌برد و بازی را از نظر مادی تعیین می‌کند."
    ),
    ChessPuzzle(
        id = "p_07",
        title = "چنگال شاه و رخ",
        motif = "چنگال اسب",
        difficulty = PuzzleDifficulty.MEDIUM,
        fen = "r3k3/8/8/3N4/8/8/8/4K3 w - - 0 1",
        solutionUci = listOf("d5c7"),
        hintText = "خانه‌ای پیدا کن که اسب همزمان به شاه و رخ سیاه حمله کند.",
        explanation = "اسب با رفتن به c7، چنگال سلطنتی به شاه e8 و رخ a8 می‌زند و رخ را برنده می‌شود."
    ),
    ChessPuzzle(
        id = "p_68",
        title = "چنگال محافظت‌شده با فیل",
        motif = "چنگال اسب",
        difficulty = PuzzleDifficulty.MEDIUM,
        fen = "3k3r/8/8/4N3/2B5/8/5PPP/6K1 w - - 0 1",
        solutionUci = listOf("e5f7"),
        hintText = "فیل c4 از خانه f7 دفاع می‌کند؛ با اسب کیش و چنگال بزن!",
        explanation = "Nf7+ با حمایت فیل c4، شاه d8 و رخ h8 را همزمان هدف می‌گیرد."
    ),
    ChessPuzzle(
        id = "p_08",
        title = "چنگال شاه و وزیر",
        motif = "چنگال اسب",
        difficulty = PuzzleDifficulty.MEDIUM,
        fen = "4k3/5q2/8/8/4N3/8/8/4K3 w - - 0 1",
        solutionUci = listOf("e4d6"),
        hintText = "اسب می‌تواند همزمان کیش بدهد و وزیر سیاه را هدف بگیرد!",
        explanation = "اسب در d6 یک چنگال مرگبار روی شاه e8 و وزیر f7 می‌زند."
    ),
    ChessPuzzle(
        id = "p_69",
        title = "چنگال سیاه روی شاه و وزیر",
        motif = "چنگال اسب",
        difficulty = PuzzleDifficulty.MEDIUM,
        fen = "4k3/8/8/4n3/8/8/3Q1P1P/4K3 b - - 0 1",
        solutionUci = listOf("e5f3"),
        hintText = "اسب سیاه می‌تواند به خانه f3 بپرد و همزمان کیش و حمله به وزیر بدهد!",
        explanation = "Nf3+ یک چنگال طلایی روی شاه e1 و وزیر d2 می‌زند."
    ),
    ChessPuzzle(
        id = "p_28",
        title = "چنگال سیاه روی شاه و رخ",
        motif = "چنگال اسب",
        difficulty = PuzzleDifficulty.MEDIUM,
        fen = "4k3/8/8/4n3/8/8/5R2/4K3 b - - 0 1",
        solutionUci = listOf("e5d3"),
        hintText = "با اسب سیاه طوری کیش بده که رخ سفید هم همزمان هدف باشد.",
        explanation = "Nd3+ چنگال همزمان روی شاه e1 و رخ f2 می‌زند و رخ سفید را می‌برد."
    ),
    ChessPuzzle(
        id = "p_70",
        title = "چنگال در گوشه وزیر",
        motif = "چنگال اسب",
        difficulty = PuzzleDifficulty.MEDIUM,
        fen = "4k3/8/8/8/1n6/8/5PPP/R3K3 b - - 0 1",
        solutionUci = listOf("b4c2"),
        hintText = "با اسب سیاه روی خانه c2 فرود بیا!",
        explanation = "Nc2+ همزمان شاه e1 و رخ a1 را مورد حمله قرار می‌دهد."
    ),
    ChessPuzzle(
        id = "p_29",
        title = "چنگال خانوادگی",
        motif = "چنگال اسب",
        difficulty = PuzzleDifficulty.MEDIUM,
        fen = "r3k3/8/4q3/3N4/8/8/5PPP/6K1 w - - 0 1",
        solutionUci = listOf("d5c7"),
        hintText = "خانه‌ای وجود دارد که اسب همزمان به شاه، وزیر و رخ سیاه حمله می‌کند!",
        explanation = "Nc7+ یک چنگال سه‌گانه رؤیایی روی شاه e8، وزیر e6 و رخ a8 می‌زند."
    ),
    ChessPuzzle(
        id = "p_35",
        title = "چنگال سیاه روی وزیر و رخ",
        motif = "چنگال اسب",
        difficulty = PuzzleDifficulty.MEDIUM,
        fen = "6k1/5pp1/7p/2n5/1R6/8/5PPP/4Q1K1 b - - 0 1",
        solutionUci = listOf("c5d3"),
        hintText = "اسب سیاه می‌تواند به یک خانه کلیدی برود و همزمان وزیر و رخ را تهدید کند.",
        explanation = "Nd3 چنگال تمیزی روی وزیر e1 و رخ b4 می‌زند و برتری مادی قطعی می‌آورد."
    ),
    ChessPuzzle(
        id = "p_72",
        title = "چنگال دوقلوی فیل روی دو رخ",
        motif = "چنگال فیل",
        difficulty = PuzzleDifficulty.MEDIUM,
        fen = "6k1/5ppp/1r3r2/8/8/2P1B3/5PPP/6K1 w - - 0 1",
        solutionUci = listOf("e3d4"),
        hintText = "فیل را با پشتیبانی سرباز c3 به مرکزی‌ترین خانه بین دو رخ سیاه ببر.",
        explanation = "Bd4 دو رخ b6 و f6 را همزمان هدف می‌گیرد و یک کیفیت یا رخ می‌برد."
    ),
    ChessPuzzle(
        id = "p_37",
        title = "چنگال وزیر روی شاه و رخ",
        motif = "چنگال وزیر",
        difficulty = PuzzleDifficulty.MEDIUM,
        fen = "r7/7k/7p/8/8/8/4QPPP/6K1 w - - 0 1",
        solutionUci = listOf("e2e4"),
        hintText = "از مرکز صفحه هم به شاه سیاه کیش بده و هم رخ بی‌دفاع a8 را هدف بگیر.",
        explanation = "Qe4+ همزمان شاه h7 را کیش می‌دهد و رخ بی‌دفاع a8 را شکار می‌کند."
    ),
    ChessPuzzle(
        id = "p_71",
        title = "چنگال قطری وزیر سیاه",
        motif = "چنگال وزیر",
        difficulty = PuzzleDifficulty.MEDIUM,
        fen = "6k1/5ppp/8/5q2/8/8/5PPK/R7 b - - 0 1",
        solutionUci = listOf("f5e5"),
        hintText = "مرکز صفحه بهترین جا برای حمله همزمان به شاه h2 و رخ a1 است!",
        explanation = "Qe5+ هم شاه سفید را کیش می‌دهد و هم رخ بی‌دفاع a1 را می‌برد."
    ),
    ChessPuzzle(
        id = "p_30",
        title = "سیخ ویرانگر رخ",
        motif = "سیخ",
        difficulty = PuzzleDifficulty.MEDIUM,
        fen = "4k2q/8/8/8/8/8/8/R5K1 w - - 0 1",
        solutionUci = listOf("a1a8"),
        hintText = "شاه و وزیر سیاه هر دو در عرض هشتم قرار دارند!",
        explanation = "Ra8+ شاه را مجبور به کنار رفتن می‌کند و در حرکت بعد وزیر h8 شکار می‌شود."
    ),
    ChessPuzzle(
        id = "p_73",
        title = "سیخ عرض هفتم",
        motif = "سیخ",
        difficulty = PuzzleDifficulty.MEDIUM,
        fen = "8/5k1r/8/8/8/8/R4PPP/6K1 w - - 0 1",
        solutionUci = listOf("a2a7"),
        hintText = "شاه و رخ سیاه هر دو روی عرض هفتم ایستاده‌اند!",
        explanation = "Ra7+ شاه سیاه را کنار می‌زند و رخ h7 را از پشت سر آن شکار می‌کند."
    ),
    ChessPuzzle(
        id = "p_74",
        title = "سیخ رخ سیاه روی وزیر",
        motif = "سیخ",
        difficulty = PuzzleDifficulty.MEDIUM,
        fen = "8/6k1/8/8/8/8/1r3PPP/4K2Q b - - 0 1",
        solutionUci = listOf("b2b1"),
        hintText = "شاه و وزیر سفید روی عرض اول هم‌خط هستند!",
        explanation = "Rb1+ با یک سیخ دقیق در عرض اول وزیر h1 را می‌برد."
    ),
    ChessPuzzle(
        id = "p_09",
        title = "سیخ قطر بزرگ با فیل",
        motif = "سیخ",
        difficulty = PuzzleDifficulty.MEDIUM,
        fen = "7r/6k1/8/8/8/8/5B2/6K1 w - - 0 1",
        solutionUci = listOf("f2d4"),
        hintText = "فیل را طوری کیش بده که رخ سیاه در پشت سر شاه قرار بگیرد.",
        explanation = "حرکت Bd4+ شاه سیاه و رخ h8 را در یک قطر قرار می‌دهد و رخ را به دست می‌آورد."
    ),
    ChessPuzzle(
        id = "p_75",
        title = "چنگال اسب روی وزیر و شاه",
        motif = "چنگال اسب",
        difficulty = PuzzleDifficulty.MEDIUM,
        fen = "2q3k1/5ppp/6N1/8/8/8/5PPP/6K1 w - - 0 1",
        solutionUci = listOf("g6e7"),
        hintText = "اسب می‌تواند همزمان شاه g8 را کیش بدهد و وزیر c8 را هدف بگیرد!",
        explanation = "Ne7+ یک چنگال دقیق روی شاه g8 و وزیر c8 می‌زند و وزیر سیاه را می‌برد."
    ),
    ChessPuzzle(
        id = "p_39",
        title = "سیخ فیل سیاه",
        motif = "سیخ",
        difficulty = PuzzleDifficulty.MEDIUM,
        fen = "8/5k2/6b1/8/8/8/6K1/7R b - - 0 1",
        solutionUci = listOf("g6e4"),
        hintText = "شاه و رخ سفید روی یک قطر قرار گرفته‌اند؛ با فیل کیش بده!",
        explanation = "Be4+ شاه سفید را از جلو برمی‌دارد و رخ بی‌دفاع h1 را به دست می‌آورد."
    ),
    ChessPuzzle(
        id = "p_76",
        title = "سیخ فیل روی وزیر در گوشه",
        motif = "سیخ",
        difficulty = PuzzleDifficulty.MEDIUM,
        fen = "8/3B4/8/1P1k4/8/8/4K3/7q w - - 0 1",
        solutionUci = listOf("d7c6"),
        hintText = "فیل را به c6 ببر؛ سرباز b5 از آن حمایت می‌کند و وزیر h1 پشت شاه است!",
        explanation = "Bc6+ با حمایت سرباز b5 شاه d5 را از سر راه برمی‌دارد و وزیر h1 را شکار می‌کند."
    ),
    ChessPuzzle(
        id = "p_31",
        title = "آچمز مطلق وزیر",
        motif = "آچمز",
        difficulty = PuzzleDifficulty.MEDIUM,
        fen = "4k3/8/3p4/4q3/8/8/5B2/R5K1 w - - 0 1",
        solutionUci = listOf("a1e1"),
        hintText = "شاه و وزیر سیاه هر دو در ستون e هستند؛ از فیل f2 برای پشتیبانی رخ کمک بگیر.",
        explanation = "Re1 وزیر سیاه را به شاه e8 آچمز می‌کند و در بدترین حالت وزیر در برابر رخ واگذار می‌شود."
    ),
    ChessPuzzle(
        id = "p_77",
        title = "آچمز مطلق رخ با فیل",
        motif = "آچمز",
        difficulty = PuzzleDifficulty.MEDIUM,
        fen = "7k/8/5r2/8/8/4B3/5PPP/6K1 w - - 0 1",
        solutionUci = listOf("e3d4"),
        hintText = "رخ f6 و شاه h8 روی یک قطر هستند؛ آن را آچمز کن!",
        explanation = "Bd4 رخ سیاه را کاملاً به شاه h8 آچمز می‌کند و مهره را به دست می‌آورد."
    ),
    ChessPuzzle(
        id = "p_78",
        title = "آچمز قطری فیل سیاه",
        motif = "آچمز",
        difficulty = PuzzleDifficulty.MEDIUM,
        fen = "6k1/5ppp/4b3/8/8/8/6R1/7K b - - 0 1",
        solutionUci = listOf("e6d5"),
        hintText = "فیل را در مسیر قطر a8-h1 قرار بده تا رخ سفید قفل شود.",
        explanation = "Bd5 رخ g2 را به‌صورت مطلق به شاه h1 آچمز می‌کند."
    ),
    ChessPuzzle(
        id = "p_36",
        title = "کیش برگردان و شکار وزیر",
        motif = "کیش برگردان",
        difficulty = PuzzleDifficulty.MEDIUM,
        fen = "q3k3/8/8/8/4B3/8/5PPP/4R1K1 w - - 0 1",
        solutionUci = listOf("e4c6"),
        hintText = "فیل را طوری حرکت بده که مسیر رخ e1 باز شود و وزیر a8 هم زیر ضرب برود!",
        explanation = "Bc6+ کیش دوگانه می‌دهد و بلافاصله پس از حرکت شاه، وزیر سیاه در a8 گرفته می‌شود."
    ),
    ChessPuzzle(
        id = "p_79",
        title = "کیش برگردان سیاه",
        motif = "کیش برگردان",
        difficulty = PuzzleDifficulty.MEDIUM,
        fen = "4r1k1/8/8/7Q/4b3/8/5PPP/4K3 b - - 0 1",
        solutionUci = listOf("e4g6"),
        hintText = "فیل e4 را طوری حرکت بده که هم مسیر رخ e8 باز شود و هم وزیر h5 تهدید شود!",
        explanation = "Bg6+ با کیش برگردان رخ e8 همزمان وزیر سفید را در h5 شکار می‌کند."
    ),
    ChessPuzzle(
        id = "p_10",
        title = "مات خفه‌شده با اسب",
        motif = "مات خفه‌شده",
        difficulty = PuzzleDifficulty.MEDIUM,
        fen = "6rk/6pp/7N/8/8/8/5PPP/6K1 w - - 0 1",
        solutionUci = listOf("h6f7"),
        hintText = "شاه سیاه کاملاً بین مهره‌های خودش محاصره شده است!",
        explanation = "اسب با رفتن به f7، یکی از زیباترین الگوهای کیش و مات یعنی مات خفه‌شده را می‌سازد."
    ),
    ChessPuzzle(
        id = "p_83",
        title = "مات خفه‌شده در گوشه وزیر",
        motif = "مات خفه‌شده",
        difficulty = PuzzleDifficulty.MEDIUM,
        fen = "6k1/8/8/8/1n6/8/PP6/KR6 b - - 0 1",
        solutionUci = listOf("b4c2"),
        hintText = "مهره‌های سفید تمام راه‌های فرار شاهشان را بسته‌اند؛ با اسب کیش بده!",
        explanation = "Nc2# یک مات خفه‌شده تمیز برای سیاه در گوشه سمت وزیر است."
    ),
    ChessPuzzle(
        id = "p_11",
        title = "مات عربی با رخ و اسب",
        motif = "مات عربی",
        difficulty = PuzzleDifficulty.MEDIUM,
        fen = "7k/R7/5N2/8/8/8/8/6K1 w - - 0 1",
        solutionUci = listOf("a7h7"),
        hintText = "اسب f6 هم از خانه h7 دفاع می‌کند و هم راه g8 را می‌بندد!",
        explanation = "رخ با حمایت اسب در h7، الگوی کلاسیک مات عربی را اجرا می‌کند."
    ),
    ChessPuzzle(
        id = "p_80",
        title = "مات عربی سیاه",
        motif = "مات عربی",
        difficulty = PuzzleDifficulty.MEDIUM,
        fen = "6k1/8/8/8/8/2n5/7r/K7 b - - 0 1",
        solutionUci = listOf("h2a2"),
        hintText = "اسب c3 هم از a2 دفاع می‌کند و هم خانه b1 را می‌بندد!",
        explanation = "Ra2# الگوی کلاسیک مات عربی را برای مهره‌های سیاه اجرا می‌کند."
    ),
    ChessPuzzle(
        id = "p_33",
        title = "مات دوش‌پوش (اپولت)",
        motif = "مات اپولت",
        difficulty = PuzzleDifficulty.MEDIUM,
        fen = "3rkr2/8/8/8/8/1Q6/5PPP/6K1 w - - 0 1",
        solutionUci = listOf("b3e6"),
        hintText = "رخ‌های سیاه راه فرار طرفین شاه خودشان را بسته‌اند!",
        explanation = "Qe6# الگوی کلاسیک مات دوش‌پوش است که در آن دو رخ مانع فرار شاه می‌شوند."
    ),
    ChessPuzzle(
        id = "p_82",
        title = "مات دوش‌پوش سیاه",
        motif = "مات اپولت",
        difficulty = PuzzleDifficulty.MEDIUM,
        fen = "6k1/8/8/8/8/5q2/8/3RKR2 b - - 0 1",
        solutionUci = listOf("f3e3"),
        hintText = "دو رخ سفید مثل دوش‌پوش راه فرار شاهشان را سد کرده‌اند!",
        explanation = "Qe3# تمام مسیرهای فرار شاه سفید را می‌بندد و مات دوش‌پوش می‌سازد."
    ),
    ChessPuzzle(
        id = "p_34",
        title = "مات آناستازیا",
        motif = "مات آناستازیا",
        difficulty = PuzzleDifficulty.MEDIUM,
        fen = "8/4Nppk/8/R7/8/8/8/6K1 w - - 0 1",
        solutionUci = listOf("a5h5"),
        hintText = "اسب e7 تمام مسیرهای فرار شاه سیاه به سمت ستون g را بسته است.",
        explanation = "Rh5# الگوی زیبا و مشهور مات آناستازیا را در یک حرکت اجرا می‌کند."
    ),
    ChessPuzzle(
        id = "p_81",
        title = "مات آناستازیا (سیاه)",
        motif = "مات آناستازیا",
        difficulty = PuzzleDifficulty.MEDIUM,
        fen = "6k1/8/8/8/r7/8/4nPPK/8 b - - 0 1",
        solutionUci = listOf("a4h4"),
        hintText = "اسب e2 خانه‌های g1 و g3 را قفل کرده؛ رخ را به ستون h ببر!",
        explanation = "Rh4# الگوی معروف مات آناستازیا را برای سیاه رقم می‌زند."
    ),
    ChessPuzzle(
        id = "p_32",
        title = "مات با کیش دوگانه",
        motif = "مات دوگانه",
        difficulty = PuzzleDifficulty.MEDIUM,
        fen = "3rkr2/3p1p2/4N3/8/8/8/8/4R1K1 w - - 0 1",
        solutionUci = listOf("e6c7"),
        hintText = "اسب را طوری حرکت بده که هم خودش و هم رخ e1 کیش بدهند!",
        explanation = "Nc7# یک کیش دوگانه مرگبار می‌سازد و شاه محاصرشده سیاه هیچ حرکتی ندارد."
    ),
    ChessPuzzle(
        id = "p_38",
        title = "ارتقای هوشمندانه به اسب",
        motif = "ارتقا",
        difficulty = PuzzleDifficulty.MEDIUM,
        fen = "8/4P1k1/5q2/8/8/8/5PPP/6K1 w - - 0 1",
        solutionUci = listOf("e7e8n"),
        hintText = "مراقب مات Qa1# باش! فقط یک ارتقای خاص با کیش، وزیر را چنگال می‌زند.",
        explanation = "e8=N+ با چنگال شاه g7 و وزیر f6 نه تنها جلوی مات را می‌گیرد، بلکه وزیر را برنده می‌شود!"
    ),
    ChessPuzzle(
        id = "p_84",
        title = "ارتقای اسب سیاه و شکار وزیر",
        motif = "ارتقا",
        difficulty = PuzzleDifficulty.MEDIUM,
        fen = "6k1/5ppp/8/8/8/5Q2/4p1K1/8 b - - 0 1",
        solutionUci = listOf("e2e1n"),
        hintText = "خطر Qa8# در کمین است! سرباز را به چه مهره‌ای ارتقا دهی تا کیش و چنگال شود؟",
        explanation = "e1=N+ با چنگال شاه g2 و وزیر f3، تهدید مات را خنثی کرده و وزیر را می‌برد!"
    )
)
