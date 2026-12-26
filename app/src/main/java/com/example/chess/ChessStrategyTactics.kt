package com.example.chess

/**
 * 18 tactical & combinational strategy lessons organized across BEGINNER, INTERMEDIATE, and ADVANCED tiers:
 * - Beginner (4): Fork, Double Attack, Back Rank Mate, Pin
 * - Intermediate (7): Skewer, Discovered Attack, Discovered/Double Check, Removing the Defender,
 *   Deflection, Overloading, Trapping
 * - Advanced (7): Decoy, Interference, X-Ray Attack, Zwischenzug, Sacrifice, Smothered Mate, Quiet Move
 */
internal object ChessStrategyTacticsCatalog {
    val beginnerTactics: List<StrategyLesson> = listOf(
        StrategyLesson(
            id = "str_fork",
            tier = StrategyTier.BEGINNER,
            title = "چنگال (Fork)",
            englishTag = "Fork",
            summary = "حمله هم‌زمان یک مهره به دو یا چند مهره ارزشمند حریف — مخصوصاً چنگال اسب که هم شاه و هم وزیر یا رخ را نشانه می‌گیرد!",
            principles = listOf(
                "همیشه به خانه‌هایی دقت کن که اسب تو می‌تواند هم‌زمان دو مهره را بزند.",
                "چنگال همراه با «کیش» قوی‌ترین نوع چنگال است چون حریف مجبور است اول شاه را نجات دهد.",
                "مواظب باش شاه و وزیر یا رخ‌های خودت روی چنگال اسب حریف قرار نگیرند!"
            ),
            proTip = "اگر شاه و یک مهره‌ی باارزش حریف روی خانه‌های هم‌رنگ هستند، فوراً دنبال یک خانه‌ی چنگال برای اسب بگرد!",
            commonMistake = "رها کردن اسب در خانه‌ای که با سرباز یا مهره حریف گرفته شود و هدف دوم هم فرار کند.",
            demoFen = "r3k3/pp3ppp/8/3N4/8/8/PP3PPP/6K1 w - - 0 1",
            demoMoves = listOf(
                Square.fromAlgebraic("d5")!! to Square.fromAlgebraic("c7")!!,
                Square.fromAlgebraic("e8")!! to Square.fromAlgebraic("f8")!!,
                Square.fromAlgebraic("c7")!! to Square.fromAlgebraic("a8")!!
            ),
            demoNotes = listOf(
                "چنگال طلایی! اسب سفید هم‌زمان به شاه (e8) کیش می‌دهد و به رخ (a8) حمله می‌کند.",
                "شاه سیاه مجبور است از کیش فرار کند و نمی‌تواند رخ را نجات دهد.",
                "سفید با خیال راحت رخ بی‌دفاع حریف را می‌زند!"
            ),
            challengeInstruction = "اسب سفید را به خانه‌ای بپر تا هم‌زمان شاه و وزیر سیاه را چنگال بزنی!",
            challengeHintText = "اسب f5 را ببر روی e7 (کیش به g8 و حمله به وزیر c8)!",
            challengeFen = "2q3k1/pp3ppp/8/5N2/8/8/PP3PPP/6K1 w - - 0 1",
            challengeSolution = Square.fromAlgebraic("f5")!! to Square.fromAlgebraic("e7")!!,
            challengeSuccessText = "فوق‌العاده! این یک چنگال سلطنتی است — شاه مجبور به فرار است و وزیر سیاه می‌افتد!"
        ),
        StrategyLesson(
            id = "str_double_attack",
            tier = StrategyTier.BEGINNER,
            title = "حمله دوگانه (Double Attack)",
            englishTag = "Double Attack",
            summary = "ایجاد دو تهدید هم‌زمان با یک حرکت (معمولاً با وزیر یا مهره‌ی دوربرد) تا حریف نتواند به هر دو پاسخ دهد!",
            principles = listOf(
                "حمله دوگانه می‌تواند روی یک مهره بی‌دفاع و یک کیش، یا دو مهره‌ی بی‌دفاع باشد.",
                "وزیر به دلیل حرکت در ۸ جهت، سلطان حمله‌های دوگانه در صفحه شطرنج است.",
                "وقتی تهدیدی روی صفحه داری، ببین آیا می‌توانی هم‌زمان تهدید دومی هم بسازی!"
            ),
            proTip = "مهره‌های بی‌دفاع حریف در گوشه‌های صفحه بهترین طعمه‌ها برای حمله دوگانه‌ی وزیر همراه با کیش هستند!",
            commonMistake = "تمرکز فقط روی یک تهدید و از دست دادن موقعیت کیش و زدن مهره بی‌دفاع حریف.",
            demoFen = "r5k1/6pp/8/8/8/8/PP3PPP/3Q2K1 w - - 0 1",
            demoMoves = listOf(
                Square.fromAlgebraic("d1")!! to Square.fromAlgebraic("d5")!!,
                Square.fromAlgebraic("g8")!! to Square.fromAlgebraic("f8")!!,
                Square.fromAlgebraic("d5")!! to Square.fromAlgebraic("a8")!!
            ),
            demoNotes = listOf(
                "وزیر سفید به مرکز می‌آید: هم به شاه (g8) کیش می‌دهد و هم رخ بی‌دفاع (a8) را تهدید می‌کند!",
                "سیاه مجبور است شاه را فراری دهد و رخ تنها می‌ماند.",
                "وزیر سفید در یک ضربه رخ سیاه را می‌زند!"
            ),
            challengeInstruction = "با وزیر سفید یک حرکت انجام بده که هم کیش بدهد و هم رخ سیاه را هدف بگیرد!",
            challengeHintText = "وزیر c2 را ببر روی خانه‌ی a4 تا روی قطر a4-e8 کیش بدهی و در ستون a رخ را بزنی!",
            challengeFen = "r3k3/1p3ppp/8/8/8/8/2Q2PPP/6K1 w - - 0 1",
            challengeSolution = Square.fromAlgebraic("c2")!! to Square.fromAlgebraic("a4")!!,
            challengeSuccessText = "عالی! حمله دوگانه‌ی وزیر هم شاه سیاه را کیش داد و هم رخ a8 را به دام انداخت!"
        ),
        StrategyLesson(
            id = "str_back_rank_mate",
            tier = StrategyTier.BEGINNER,
            title = "مات ردیف آخر (Back Rank Mate)",
            englishTag = "Back Rank Mate",
            summary = "وقتی شاه پشت دیوار سربازهای خودش حبس شده باشد، یک رخ یا وزیر در ردیف آخر می‌تواند فوراً کیش و ماتش کند!",
            principles = listOf(
                "اگر شاه در ردیف آخر هیچ خانه‌ی فراری (Luft) نداشته باشد، همیشه مراقب رخ و وزیر حریف باش.",
                "با یک حرکت ساده مثل h6 یا g6 می‌توانی دریچه‌ی فرار برای شاهت باز کنی.",
                "همیشه بررسی کن چه مهره‌هایی از ردیف آخر حریف دفاع می‌کنند."
            ),
            proTip = "قبل از وارد شدن به آخر بازی یا شروع حمله‌های بزرگ، برای شاه خودت یک سوراخ هوا باز کن!",
            commonMistake = "غافل شدن از خالی بودن ردیف آخر و مات شدن با یک حرکت ساده‌ی رخ حریف.",
            demoFen = "6k1/pp3ppp/8/8/8/8/PP3PPP/3R2K1 b - - 0 1",
            demoMoves = listOf(
                Square.fromAlgebraic("a7")!! to Square.fromAlgebraic("a6")!!,
                Square.fromAlgebraic("d1")!! to Square.fromAlgebraic("d8")!!
            ),
            demoNotes = listOf(
                "سیاه فراموش می‌کند یک خانه فرار برای شاه بسازد و یک حرکت بی‌تفاوت انجام می‌دهد.",
                "رخ سفید به ردیف هشتم می‌کوبد — کیش و مات! سربازهای سیاه راه فرار شاه خودشان را بسته‌اند!"
            ),
            challengeInstruction = "شاه سیاه پشت سربازهای خودش گیر افتاده است. همین الان مات ردیف آخر را اجرا کن!",
            challengeHintText = "رخ e1 را مستقیم بالا ببر روی خانه‌ی e8 تا کیش و مات شود!",
            challengeFen = "6k1/5ppp/8/8/8/6P1/5P1P/4R1K1 w - - 0 1",
            challengeSolution = Square.fromAlgebraic("e1")!! to Square.fromAlgebraic("e8")!!,
            challengeSuccessText = "کیش و مات زیبا! سفید برای شاهش دریچه‌ی فرار داشت ولی سیاه در ردیف آخر حبس شد!"
        ),
        StrategyLesson(
            id = "str_pin",
            tier = StrategyTier.BEGINNER,
            title = "آچمز (Pin)",
            englishTag = "Pin",
            summary = "وقتی مهره‌ای نتواند تکان بخورد چون پشت سرش شاه (آچمز مطلق) یا مهره‌ی باارزش‌تری (آچمز نسبی) قرار دارد، به آن «آچمز» می‌گویند!",
            principles = listOf(
                "مهره‌های دوربرد (فیل، رخ و وزیر) می‌توانند آچمز بسازند.",
                "روی مهره‌ی آچمز‌شده با مهره‌های کوچک‌تر (به‌خصوص سرباز) فشار بیاور تا آن را ببری!",
                "وقتی یکی از مهره‌هایت آچمز شد، تا می‌توانی آن را با دفاع بیشتر یا فرار دادن شاه آزاد کن."
            ),
            proTip = "قانون طلایی: «به مهره‌ی آچمز‌شده با سرباز حمله کن!» چون مهره‌ی آچمز نمی‌تواند فرار کند و به راحتی می‌افتد.",
            commonMistake = "فراموش کردن اینکه مهره‌ی آچمز‌شده نمی‌تواند از مهره‌های دیگر دفاع کند یا حرکت کند.",
            demoFen = "4k3/pp3ppp/8/4n3/8/8/PP3PPP/3R2K1 w - - 0 1",
            demoMoves = listOf(
                Square.fromAlgebraic("d1")!! to Square.fromAlgebraic("e1")!!,
                Square.fromAlgebraic("f7")!! to Square.fromAlgebraic("f6")!!,
                Square.fromAlgebraic("f2")!! to Square.fromAlgebraic("f4")!!
            ),
            demoNotes = listOf(
                "آچمز مطلق! رخ سفید اسب سیاه (e5) را به شاه (e8) آچمز می‌کند — اسب دیگر اجازه حرکت ندارد.",
                "سیاه با سرباز f6 سعی می‌کند از اسب آچمز‌شده محافظت کند.",
                "سفید با سرباز f4 دوباره به مهره‌ی آچمز‌شده فشار می‌آورد و اسب بی‌حرکت سیاه را می‌برد!"
            ),
            challengeInstruction = "با فیل سفید اسب سیاه (c6) را به شاه سیاه (e8) آچمز کن!",
            challengeHintText = "فیل c4 را ببر روی b5 تا روی قطر b5-e8 اسب c6 را میخکوب کنی!",
            challengeFen = "4k3/pp3ppp/2n5/8/2B5/8/PP3PPP/6K1 w - - 0 1",
            challengeSolution = Square.fromAlgebraic("c4")!! to Square.fromAlgebraic("b5")!!,
            challengeSuccessText = "دقیق! اسب سیاه روی c6 کاملاً آچمز شده و نمی‌تواند از خط شاه تکان بخورد!"
        )
    )

    val intermediateTactics: List<StrategyLesson> = listOf(
        StrategyLesson(
            id = "str_skewer",
            tier = StrategyTier.INTERMEDIATE,
            title = "سیخ (Skewer)",
            englishTag = "Skewer",
            summary = "برعکس آچمز! در سیخ، مهره‌ی ارزشمندتر (مثل شاه یا وزیر) در جلو است؛ حمله می‌کنی تا مجبور به فرار شود و مهره‌ی پشت سرش را می‌گیری!",
            principles = listOf(
                "سیخ با رخ، فیل و وزیر انجام می‌شود — هر سه مهره‌ی خطی.",
                "وقتی شاه یا وزیر جلو باشد و رخ یا وزیر دیگری در همان خط پشتش باشد، دنبال سیخ بگرد!",
                "در آخر‌بازی‌ها، سیخ‌های رخ و فیل اغلب بازی را در یک حرکت تمام می‌کنند."
            ),
            proTip = "یادت بماند: در «آچمز» مهره ضعیف جلو است، در «سیخ» مهره قوی‌تر (مثل شاه) جلو است!",
            commonMistake = "کنار گذاشتن شاه و رخ در یک قطر یا ستون واحد در آخر‌بازی.",
            demoFen = "4q3/8/8/4k3/8/8/8/R5K1 w - - 0 1",
            demoMoves = listOf(
                Square.fromAlgebraic("a1")!! to Square.fromAlgebraic("e1")!!,
                Square.fromAlgebraic("e5")!! to Square.fromAlgebraic("d6")!!,
                Square.fromAlgebraic("e1")!! to Square.fromAlgebraic("e8")!!
            ),
            demoNotes = listOf(
                "سیخ ویرانگر! رخ سفید به شاه سیاه (e5) کیش می‌دهد و مستقیماً وزیر پشت سرش (e8) را نشانه می‌گیرد.",
                "شاه سیاه مجبور است کنار برود و راه رخ باز می‌شود.",
                "رخ سفید وزیر سیاه را از انتهای ستون شکار می‌کند!"
            ),
            challengeInstruction = "فیل سفید را طوری حرکت بده که شاه سیاه (f6) و رخ پشت سرش (h8) را به سیخ بکشد!",
            challengeHintText = "فیل b6 را ببر روی خانه‌ی d4 تا روی قطر بلند کیش بدهی و رخ h8 را بگیری!",
            challengeFen = "7r/8/1B3k2/8/8/8/8/6K1 w - - 0 1",
            challengeSolution = Square.fromAlgebraic("b6")!! to Square.fromAlgebraic("d4")!!,
            challengeSuccessText = "فوق‌العاده! فیل روی d4 شاه سیاه را مجبور به فرار کرد و رخ h8 از دست رفت!"
        ),
        StrategyLesson(
            id = "str_discovered_attack",
            tier = StrategyTier.INTERMEDIATE,
            title = "حمله کشف‌شده (Discovered Attack)",
            englishTag = "Discovered Attack",
            summary = "وقتی یک مهره را جابجا می‌کنی و با این کار مسیر حمله مهره‌ی دوربردی که پشت سرش کمین کرده بود باز می‌شود!",
            principles = listOf(
                "مهره‌ی جلویی می‌تواند با کیش یا حمله به یک هدف دیگر برود و حریف را غافلگیر کند.",
                "همیشه به خط‌هایی نگاه کن که دو مهره‌ی خودی پشت سر هم در راستای مهره باارزش حریف قرار دارند.",
                "حمله کشف‌شده مثل دو حرکت در یک نوبت است — دفاع از هر دو تهدید تقریباً غیرممکن است!"
            ),
            proTip = "اگر مهره‌ی جلویی با کیش حرکت کند، حریف حتی وقت نمی‌کند مهره‌ی ارزشمندی که پشتش لو رفته را نجات دهد!",
            commonMistake = "چیدن وزیر و شاه روبروی یک رخ حریف حتی وقتی چند مهره وسط آن‌ها فاصله است.",
            demoFen = "3q2k1/5ppp/8/3B4/8/8/5PPP/3R2K1 w - - 0 1",
            demoMoves = listOf(
                Square.fromAlgebraic("d5")!! to Square.fromAlgebraic("f7")!!,
                Square.fromAlgebraic("g8")!! to Square.fromAlgebraic("f7")!!,
                Square.fromAlgebraic("d1")!! to Square.fromAlgebraic("d8")!!
            ),
            demoNotes = listOf(
                "حمله کشف‌شده! فیل با کیش به f7 می‌زند و ناگهان خط رخ d1 روی وزیر سیاه (d8) باز می‌شود!",
                "سیاه مجبور است به کیش رسیدگی کند و فیل را می‌گیرد.",
                "حالا رخ سفید وزیر بی‌دفاع سیاه را روی d8 می‌زند!"
            ),
            challengeInstruction = "فیل سفید روی e4 جلوی رخ e1 را گرفته است. با یک حمله کشف‌شده، وزیر سیاه (e8) را شکار کن!",
            challengeHintText = "فیل e4 را با کیش روی h7 بزن تا رخ e1 وزیر e8 را آزادانه بگیرد!",
            challengeFen = "4q1k1/5ppp/8/8/4B3/8/5PPP/4R1K1 w - - 0 1",
            challengeSolution = Square.fromAlgebraic("e4")!! to Square.fromAlgebraic("h7")!!,
            challengeSuccessText = "ضربه‌ی استادانه! سیاه مجبور شد کیش h7 را جواب دهد و وزیرش روی e8 سقوط کرد!"
        ),
        StrategyLesson(
            id = "str_double_check",
            tier = StrategyTier.INTERMEDIATE,
            title = "کیش کشف‌شده و کیش دوگانه",
            englishTag = "Double Check",
            summary = "وقتی با حرکت دادن یک مهره، هم خود آن مهره و هم مهره‌ی پشت سرش هم‌زمان کیش می‌دهند! تنها راه فرار از کیش دوگانه حرکت شاه است.",
            principles = listOf(
                "در کیش دوگانه حریف نمی‌تواند هیچ‌کدام از دو مهاجم را بزند یا بینشان سپر بگذارد.",
                "به همین دلیل کیش دوگانه اغلب به مات سریع یا بردن مهره‌های بزرگ می‌انجامد.",
                "کیش کشف‌شده زمانی رخ می‌دهد که فقط مهره‌ی پشتی کیش بدهد؛ کیش دوگانه وقتی است که هر دو کیش دهند!"
            ),
            proTip = "از کیش دوگانه مثل یک سلاح اتمی استفاده کن — حتی اگر مهره‌ی جلویی را جلوی وزیر حریف بگذاری، حریف اجازه ندارد آن را بزند!",
            commonMistake = "در دسترس قرار دادن شاه در خط یک رخ یا فیل پنهان حریف.",
            demoFen = "r3k3/8/4N3/8/8/8/8/4R1K1 w - - 0 1",
            demoMoves = listOf(
                Square.fromAlgebraic("e6")!! to Square.fromAlgebraic("c7")!!,
                Square.fromAlgebraic("e8")!! to Square.fromAlgebraic("f8")!!,
                Square.fromAlgebraic("c7")!! to Square.fromAlgebraic("a8")!!
            ),
            demoNotes = listOf(
                "کیش دوگانه! هم اسب (c7) و هم رخ (e1) هم‌زمان به شاه سیاه کیش می‌دهند و رخ a8 هم زیر حمله است.",
                "شاه سیاه تنها راه دفاع را دارد: فرار! نمی‌تواند اسب را بزند یا جلوی رخ سپر بگذارد.",
                "اسب سفید آزادانه رخ a8 را تصاحب می‌کند!"
            ),
            challengeInstruction = "تنها حرکت کیش دوگانه را پیدا کن تا هم‌زمان وزیر سیاه (c8) هم زیر ضربه برود!",
            challengeHintText = "اسب g6 را بپر روی e7 — هم اسب و هم رخ g1 کیش می‌دهند و وزیر c8 قفل می‌شود!",
            challengeFen = "2q3k1/8/6N1/8/8/8/8/6RK w - - 0 1",
            challengeSolution = Square.fromAlgebraic("g6")!! to Square.fromAlgebraic("e7")!!,
            challengeSuccessText = "عالی! کیش دوگانه اجازه‌ی زدن اسب با وزیر را به سیاه نمی‌دهد و وزیر c8 می‌افتد!"
        ),
        StrategyLesson(
            id = "str_removing_defender",
            tier = StrategyTier.INTERMEDIATE,
            title = "حذف مدافع (Removing the Defender)",
            englishTag = "Removing the Defender",
            summary = "قبل از اینکه به هدف اصلی حمله کنی، اول تنها مهره‌ای را که از آن دفاع می‌کند حذف کن تا هدف بی‌دفاع بیفتد!",
            principles = listOf(
                "وقتی یک مهره حریف خیلی خوب دفاع شده، نگاه کن «چند تا» و «کدام» مهره پشتش هستند.",
                "اگر بتوانی تنها مدافع را بزنی، مهره‌ی اصلی بلافاصله رایگان می‌شود.",
                "حذف مدافع حتی برای باز کردن خانه‌ی کیش و مات (مثلاً گرفتن اسب f6) هم کاربرد فراوان دارد."
            ),
            proTip = "قبل از اینکه از یک حمله صرف‌نظر کنی، بپرس: «اگر اول مدافعش را بردارم چه اتفاقی می‌افتد؟»",
            commonMistake = "حمله مستقیم به مهره‌ی دفاع‌شده و از دست دادن مهره خودت در یک تعویض اشتباه.",
            demoFen = "6k1/5ppp/5n2/3q2B1/8/8/5PPP/R2R2K1 w - - 0 1",
            demoMoves = listOf(
                Square.fromAlgebraic("g5")!! to Square.fromAlgebraic("f6")!!,
                Square.fromAlgebraic("g7")!! to Square.fromAlgebraic("f6")!!,
                Square.fromAlgebraic("d1")!! to Square.fromAlgebraic("d5")!!
            ),
            demoNotes = listOf(
                "تنها مدافع وزیر سیاه (d5)، اسب f6 است! فیل سفید اول مدافع را حذف می‌کند.",
                "سیاه با سرباز فیل را پس می‌گیرد — اما وزیرش دیگر محافظ ندارد!",
                "رخ سفید وزیر بی‌دفاع سیاه را از روی d5 می‌زند!"
            ),
            challengeInstruction = "تنها مدافع رخ سیاه (d7) اسب e5 است. مدافع را حذف کن تا برتری را به دست بیاوری!",
            challengeHintText = "فیل b2 را ببر روی e5 و اسب مدافع را بردار!",
            challengeFen = "6k1/3r1ppp/8/4n3/8/8/1B3PPP/R2R2K1 w - - 0 1",
            challengeSolution = Square.fromAlgebraic("b2")!! to Square.fromAlgebraic("e5")!!,
            challengeSuccessText = "دقیق! با حذف اسب e5، رخ سیاه بی‌دفاع شد و سفید برتری قاطع گرفت!"
        ),
        StrategyLesson(
            id = "str_deflection",
            tier = StrategyTier.INTERMEDIATE,
            title = "انحراف (Deflection)",
            englishTag = "Deflection",
            summary = "دور کردن یا پرت کردن حواس یک مهره‌ی مدافع از خانه یا وظیفه‌ی حیاتی‌اش تا پشت سرش فرو بریزد!",
            principles = listOf(
                "برخلاف حذف مدافع که مدافع را می‌گیری، در انحراف او را با تهدید یا قربانی مجبور به ترک پستش می‌کنی.",
                "بهترین هدف‌ها مهره‌هایی هستند که جلوی کیش و مات ردیف آخر یا گرفتن یک مهره را گرفته‌اند.",
                "حتی یک قربانی کوچک برای دور کردن وزیر یا رخ مدافع ارزش بردن بازی را دارد!"
            ),
            proTip = "از خودت بپرس: «اگر این مهره‌ی مدافع یک خانه آن‌طرف‌تر می‌رفت، چه ماتی داشتم؟» همان‌جا او را منحرف کن!",
            commonMistake = "رها کردن مدافع کلیدی برای گرفتن یک مهره کم‌ارزش وقتی حریف تهدید مات دارد.",
            demoFen = "2nr2k1/2q2ppp/8/8/8/8/3R1PPP/1Q2R1K1 w - - 0 1",
            demoMoves = listOf(
                Square.fromAlgebraic("b1")!! to Square.fromAlgebraic("b7")!!,
                Square.fromAlgebraic("c7")!! to Square.fromAlgebraic("b7")!!,
                Square.fromAlgebraic("d2")!! to Square.fromAlgebraic("d8")!!
            ),
            demoNotes = listOf(
                "وزیر سفید قربانی می‌دهد تا وزیر سیاه (c7) را از دفاع رخ d8 منحرف کند!",
                "سیاه وسوسه می‌شود و وزیر را می‌زند، اما از دفاع ردیف هشتم جا می‌ماند.",
                "رخ سفید فوراً وارد d8 می‌شود — کیش و مات!"
            ),
            challengeInstruction = "رخ سیاه (d8) نگهبان ردیف آخر است. با یک حرکت آن را منحرف کن تا مات ردیف آخر شود!",
            challengeHintText = "رخ e2 را قربانی بده روی e8 تا رخ d8 از پستش کنار برود و رخ e1 مات کند!",
            challengeFen = "3r2k1/5ppp/8/8/8/8/4RPPP/4R1K1 w - - 0 1",
            challengeSolution = Square.fromAlgebraic("e2")!! to Square.fromAlgebraic("e8")!!,
            challengeSuccessText = "فوق‌العاده! بعد از Rxe8، حرکت Rxe8# کیش و مات توقف‌ناپذیر است!"
        ),
        StrategyLesson(
            id = "str_overloading",
            tier = StrategyTier.INTERMEDIATE,
            title = "اضافه‌بار دفاعی (Overloading)",
            englishTag = "Overloading",
            summary = "وقتی یک مهره به تنهایی مجبور است از دو نقطه یا دو مهره‌ی مهم دفاع کند، دچار «اضافه‌بار» می‌شود و نمی‌تواند هر دو وظیفه را انجام دهد!",
            principles = listOf(
                "نگاه کن کدام مهره‌ی حریف بیشتر از یک وظیفه‌ی مهم دفاعی دارد.",
                "با حمله به یکی از دو هدف، آن مهره را وادار کن هدف دوم را رها کند!",
                "معمولاً با کیش یا زدن مهره‌ی سنگین‌تر حمله را شروع کن تا حریف انتخابی نداشته باشد."
            ),
            proTip = "هر بار وزیر حریف را دیدی که هم‌زمان دو تا از مهره‌هایش را محافظت می‌کند، لبخند بزن — بوی اضافه‌بار می‌آید!",
            commonMistake = "وابسته کردن کل دفاع موقعیت خودت به یک مهره‌ی تنها که ممکن است دچار اضافه‌بار شود.",
            demoFen = "4r1k1/1n1q1ppp/8/8/8/1Q5P/5PP1/4R1K1 w - - 0 1",
            demoMoves = listOf(
                Square.fromAlgebraic("e1")!! to Square.fromAlgebraic("e8")!!,
                Square.fromAlgebraic("d7")!! to Square.fromAlgebraic("e8")!!,
                Square.fromAlgebraic("b3")!! to Square.fromAlgebraic("b7")!!
            ),
            demoNotes = listOf(
                "وزیر سیاه (d7) دو وظیفه دارد: دفاع از رخ e8 و دفاع از اسب b7! سفید با Rxe8+ فشار می‌آورد.",
                "وزیر سیاه مجبور است رخ را پس بگیرد و ناچار اسب b7 را بی‌دفاع رها می‌کند.",
                "سفید یک اسب کامل و رایگان روی b7 برنده می‌شود!"
            ),
            challengeInstruction = "وزیر سیاه (b8) هم‌زمان از رخ c8 و فیل e5 دفاع می‌کند! اضافه‌بار دفاعی‌اش را بشکن!",
            challengeHintText = "اول با رخ c1 روی c8 کیش بزن تا وزیر سیاه مجبور شود فیل e5 را رها کند!",
            challengeFen = "1qr3k1/5ppp/8/4b3/8/4Q2P/5PP1/2R3K1 w - - 0 1",
            challengeSolution = Square.fromAlgebraic("c1")!! to Square.fromAlgebraic("c8")!!,
            challengeSuccessText = "عالی! بعد از Qxc8، وزیر دیگر از e5 دفاع نمی‌کند و Qxe5 یک فیل رایگان می‌برد!"
        ),
        StrategyLesson(
            id = "str_trapping",
            tier = StrategyTier.INTERMEDIATE,
            title = "تله‌گذاری (Trapping)",
            englishTag = "Trapping",
            summary = "بستن تمام راه‌های فرار یک مهره حریف (مثل فیل یا وزیر) تا درون صفحه‌ی خودی گرفتار شود!",
            principles = listOf(
                "فیل‌ها و وزیرهایی که زیادی داخل اردوگاه حریف نفوذ می‌کنند بیشترین خطر تله را دارند.",
                "با سربازها قفس بساز و قبل از حمله نهایی، تک‌تک خانه‌های فرار مهره را بشمار.",
                "قبل از گرفتن یک سرباز مسموم در گوشه صفحه، مطمئن شو راه برگشت مهره‌ات بسته نمی‌شود!"
            ),
            proTip = "قبل از اینکه مهره حریف را ببری، ببین آیا خودش هنوز یک دریچه‌ی فرار کوچک دارد یا نه — اول دریچه را ببند!",
            commonMistake = "فرستادن فیل به ته زمین حریف برای زدن یک سرباز کناری و زندانی شدنش.",
            demoFen = "6k1/4pppp/6b1/8/4P1P1/3P1P2/7P/6K1 w - - 0 1",
            demoMoves = listOf(
                Square.fromAlgebraic("f3")!! to Square.fromAlgebraic("f4")!!,
                Square.fromAlgebraic("g8")!! to Square.fromAlgebraic("f8")!!,
                Square.fromAlgebraic("f4")!! to Square.fromAlgebraic("f5")!!
            ),
            demoNotes = listOf(
                "سفید آرام درِ قفس فیل سیاه را آماده می‌کند!",
                "سیاه متوجه خطر تله نمی‌شود و شاه را حرکت می‌دهد.",
                "تق! با f5 تمام خانه‌های فرار فیل g6 بسته شد — فیل رسماً به تله افتاد!"
            ),
            challengeInstruction = "نوبت سیاه است! «تله کشتی نوح» کلاسیک را اجرا کن و فیل سفید (b3) را کامل زندانی کن!",
            challengeHintText = "سرباز c5 را یک خانه جلو ببر (c4) تا هم به فیل حمله کنی و هم تمام راه‌های فرارش بسته شود!",
            challengeFen = "6k1/5ppp/p2p4/1pp5/3PP3/1B6/PPP2PPP/6K1 b - - 0 1",
            challengeSolution = Square.fromAlgebraic("c5")!! to Square.fromAlgebraic("c4")!!,
            challengeSuccessText = "فوق‌العاده! این همان تله‌ی مشهور «کشتی نوح» است — فیل سفید دیگر هیچ راه نجاتی ندارد!",
            isFlipped = true
        )
    )

    val advancedTactics: List<StrategyLesson> = listOf(
        StrategyLesson(
            id = "str_decoy",
            tier = StrategyTier.ADVANCED,
            title = "فریب و کشاندن مهره (Decoy)",
            englishTag = "Decoy",
            summary = "کشاندن شاه یا مهره‌ی مهم حریف به یک خانه‌ی مرگبار — معمولاً با قربانی کردن یک مهره — تا در دام چنگال یا مات بیفتد!",
            principles = listOf(
                "در انحراف، مهره را از یک خانه «دور» می‌کنیم؛ در فریب، آن را به یک خانه‌ی خاص «می‌کشانیم»!",
                "شاه حریف وقتی مجبور به گرفتن قربانی می‌شود، اغلب درست روی خانه‌ی چنگال اسب می‌رود.",
                "همیشه اول نتیجه‌ی نهایی (چنگال یا مات) را تصور کن و بعد قربانی کشاندن را محاسبه کن."
            ),
            proTip = "از خودت بپرس: «کاش شاه حریف الان یک خانه آن‌طرف‌تر بود تا چنگالش بزنم!» بعد ببین چطور با قربانی او را به همان خانه بکشی.",
            commonMistake = "قبول کردن چشم‌بسته‌ی قربانی‌های وسوسه‌انگیز حریف بدون بررسی چنگال یا مات بعدی.",
            demoFen = "7k/5p1p/2q5/5N2/8/6R1/5P1P/6K1 w - - 0 1",
            demoMoves = listOf(
                Square.fromAlgebraic("g3")!! to Square.fromAlgebraic("g8")!!,
                Square.fromAlgebraic("h8")!! to Square.fromAlgebraic("g8")!!,
                Square.fromAlgebraic("f5")!! to Square.fromAlgebraic("e7")!!
            ),
            demoNotes = listOf(
                "فریب شاهانه! سفید رخ را روی g8 قربانی می‌دهد تا شاه سیاه را به همان خانه‌ی شوم بکشد!",
                "شاه سیاه هیچ راه دیگری ندارد و مجبور است رخ را روی g8 بگیرد.",
                "بوم! چنگال سلطنتی Ne7+ هم شاه و هم وزیر سیاه (c6) را در یک حرکت شکار می‌کند!"
            ),
            challengeInstruction = "رخ سفید را قربانی کن تا شاه سیاه را به خانه‌ی چنگال اسب بکشانی و وزیرش (f6) را ببری!",
            challengeHintText = "رخ b1 را روی b8 قربانی کن! بعد از Kxb8، اسب روی d7 شاه و وزیر را چنگال می‌زند!",
            challengeFen = "k7/p7/5q2/4N3/8/8/5PPP/1R4K1 w - - 0 1",
            challengeSolution = Square.fromAlgebraic("b1")!! to Square.fromAlgebraic("b8")!!,
            challengeSuccessText = "استادانه! بعد از Kxb8، حرکت Nd7+ چنگال ویرانگری روی شاه و وزیر سیاه می‌زند!"
        ),
        StrategyLesson(
            id = "str_interference",
            tier = StrategyTier.ADVANCED,
            title = "قطع ارتباط (Interference)",
            englishTag = "Interference",
            summary = "قرار دادن یک مهره درست در میان مسیر دو مهره‌ی حریف که از هم دفاع می‌کنند تا ارتباط آن‌ها قطع شود!",
            principles = listOf(
                "این تاکتیک وقتی کار می‌کند که دو مهره حریف در خط‌های متقاطع از یک نقطه حیاتی محافظت کنند.",
                "مهره‌ای که وسط می‌گذاری خودش می‌تواند قربانی شود، اما هر دو مهره حریف برای زدن آن دچار مشکل می‌شوند!",
                "به نقطه‌ی تقاطع خط‌های دفاعی حریف نگاه کن — همان‌جا کلید پیروزی است."
            ),
            proTip = "اگر یک فیل یا اسب تو در نقطه‌ی برخورد مسیر دفاعی دو مهره حریف بنشیند، مثل بستن یک سد وسط بزرگراه است!",
            commonMistake = "رها کردن ارتباط مهره‌های خودی با گذاشتن مهره‌ی اشتباه وسط مسیرشان.",
            demoFen = "4r2k/6pp/6q1/8/2B5/7P/4RPP1/4R1K1 w - - 0 1",
            demoMoves = listOf(
                Square.fromAlgebraic("c4")!! to Square.fromAlgebraic("f7")!!,
                Square.fromAlgebraic("g6")!! to Square.fromAlgebraic("f7")!!,
                Square.fromAlgebraic("e2")!! to Square.fromAlgebraic("e8")!!,
                Square.fromAlgebraic("f7")!! to Square.fromAlgebraic("e8")!!,
                Square.fromAlgebraic("e1")!! to Square.fromAlgebraic("e8")!!
            ),
            demoNotes = listOf(
                "قطع ارتباط! فیل روی f7 درست میان وزیر (g6) و رخ (e8) می‌نشیند و به هر دو حمله می‌کند!",
                "وزیر سیاه ناچار است فیل را بگیرد اما ارتباط ردیف هشتم به هم می‌ریزد.",
                "حالا رخ سفید به e8 می‌کوبد!",
                "وزیر سیاه مجبور است از بین برود.",
                "رخ دوم سفید کیش و مات را تمام می‌کند!"
            ),
            challengeInstruction = "فیل سفید را طوری وسط خط وزیر (a6) و رخ (c8) بگذار که ارتباط دفاعی‌شان قطع شود!",
            challengeHintText = "فیل f3 را ببر روی b7 تا هم به وزیر a6 حمله کنی و هم ارتباطش با رخ c8 را قطع کنی!",
            challengeFen = "2r3k1/5ppp/q7/8/8/5B2/2R2PPP/2R3K1 w - - 0 1",
            challengeSolution = Square.fromAlgebraic("f3")!! to Square.fromAlgebraic("b7")!!,
            challengeSuccessText = "فوق‌العاده! بعد از Qxb7، دو رخ سفید با Rxc8+ و Rxc8# کیش و مات می‌کنند!"
        ),
        StrategyLesson(
            id = "str_xray_attack",
            tier = StrategyTier.ADVANCED,
            title = "حمله اشعه ایکس (X-Ray Attack)",
            englishTag = "X-Ray Attack",
            summary = "حمله یا دفاع کردن از یک خانه «از پشت» یک مهره‌ی دیگر در همان ستون، عرض یا قطر — انگار مهره‌هایت دید اشعه ایکس دارند!",
            principles = listOf(
                "مهره‌ی خطی (رخ، فیل، وزیر) حتی وقتی یک مهره‌ی حریف سر راهش است، روی خانه‌ی پشتی فشار می‌آورد.",
                "در نبرد رخ‌ها در ستون یا عرض هشتم، دفاع اشعه ایکس اغلب سرنوشت مات را تعیین می‌کند.",
                "همیشه پشت مهره‌های سر راه را هم نگاه کن تا دفاع یا تهدید پنهان را ببینی!"
            ),
            proTip = "قبل از تعویض یک مهره در عرض هشتم یا یک ستون باز، چک کن چه مهره‌ای با «اشعه ایکس» از پشت حمایت می‌کند!",
            commonMistake = "تصور کردن اینکه یک مهره وسط خط، خط حمله یا دفاع حریف را برای همیشه از بین برده است.",
            demoFen = "1r4k1/5ppp/8/1q6/8/8/5PPP/1R2R1K1 w - - 0 1",
            demoMoves = listOf(
                Square.fromAlgebraic("b1")!! to Square.fromAlgebraic("b5")!!,
                Square.fromAlgebraic("b8")!! to Square.fromAlgebraic("b5")!!,
                Square.fromAlgebraic("e1")!! to Square.fromAlgebraic("e8")!!
            ),
            demoNotes = listOf(
                "رخ سفید (b1) از پشت وزیر سیاه (b5)، رخ b8 را با اشعه ایکس نشانه گرفته است! سفید با Rxb5 شروع می‌کند.",
                "سیاه مجبور است با رخ b8 پس بگیرد و ردیف آخرش را ترک کند!",
                "رخ سفید فوراً در e8 کیش و مات می‌کند!"
            ),
            challengeInstruction = "وزیر سفید (c2) با حمایت اشعه ایکس رخ c1 روی c8 چشم دوخته است. ضربه‌ی نهایی را بزن!",
            challengeHintText = "وزیر c2 را روی رخ c8 بزن (Qxc8)؛ رخ c1 از پشت دفاع اشعه ایکس دارد!",
            challengeFen = "2rr2k1/5ppp/8/8/8/8/2Q2PPP/2R3K1 w - - 0 1",
            challengeSolution = Square.fromAlgebraic("c2")!! to Square.fromAlgebraic("c8")!!,
            challengeSuccessText = "ضربه‌ی تمیز! بعد از Rxc8، رخ c1 از پشت با اشعه ایکس کیش و مات می‌کند!"
        ),
        StrategyLesson(
            id = "str_zwischenzug",
            tier = StrategyTier.ADVANCED,
            title = "حمله بینابینی (Zwischenzug)",
            englishTag = "Zwischenzug",
            summary = "یک حرکت غافلگیرکننده (معمولاً یک کیش یا تهدید مرگبار) که درست قبل از پس گرفتن مهره‌ای که انتظار می‌رود بازی می‌شود!",
            principles = listOf(
                "هرگز به شکل خودکار و بدون فکر مهره‌ی حریف را پس نگیر!",
                "قبل از بازپس‌گیری، چک کن آیا کیش قوی‌تر یا حمله‌ی بینابینی داری یا نه.",
                "بیشتر اشتباهات بازیکنان متوسط از بازپس‌گیری عجولانه و نادیده گرفتن کیش بینابینی است."
            ),
            proTip = "وقتی حریف مهره‌ای زد یا هدیه داد، ۳ ثانیه صبر کن و بپرس: «آیا اول یک کیش یا تهدید بدتر دارم؟»",
            commonMistake = "انجام خودکار بازپس‌گیری بدون چک کردن کیش و مات احتمالی در ردیف آخر!",
            demoFen = "4r1k1/5ppp/3q4/8/3b4/8/3Q1PPP/4R1K1 w - - 0 1",
            demoMoves = listOf(
                Square.fromAlgebraic("e1")!! to Square.fromAlgebraic("e8")!!,
                Square.fromAlgebraic("d6")!! to Square.fromAlgebraic("f8")!!,
                Square.fromAlgebraic("e8")!! to Square.fromAlgebraic("f8")!!,
                Square.fromAlgebraic("g8")!! to Square.fromAlgebraic("f8")!!,
                Square.fromAlgebraic("d2")!! to Square.fromAlgebraic("d4")!!
            ),
            demoNotes = listOf(
                "اگر سفید عجولانه Qxd4 می‌زد، با Rxe1# مات می‌شد! پس اول کیش بینابینی Rxe8+ را بازی می‌کند.",
                "تنها حرکت قانونی سیاه قرار دادن وزیر جلوی کیش است!",
                "سفید وزیر سیاه را هم با کیش می‌گیرد!",
                "شاه سیاه مجبور به پس گرفتن رخ است.",
                "حالا سفید با خیال راحت فیل d4 را هم می‌زند و یک ترکیب طلایی را کامل می‌کند!"
            ),
            challengeInstruction = "گرفتن فیل e4 با وزیر یک تله‌ی مرگبار است (مات در ردیف آخر!). حرکت بینابینی برنده را پیدا کن!",
            challengeHintText = "اول با رخ a1 روی a8 بزن (Rxa8) تا ردیف آخر سیاه فرو بریزد!",
            challengeFen = "r5k1/5ppp/8/3q4/4b3/8/4QPPP/R3R1K1 w - - 0 1",
            challengeSolution = Square.fromAlgebraic("a1")!! to Square.fromAlgebraic("a8")!!,
            challengeSuccessText = "فکر استادانه! حرکت بینابینی Rxa8 تمام نقشه‌ی سیاه را نابود کرد و مات ردیف آخر را تحمیل می‌کند!"
        ),
        StrategyLesson(
            id = "str_sacrifice",
            tier = StrategyTier.ADVANCED,
            title = "قربانی (Sacrifice)",
            englishTag = "Sacrifice",
            summary = "دادن عمدی یک مهره (فیل، رخ یا حتی وزیر) برای درهم شکستن دیوار دفاعی شاه حریف و ایجاد یک حمله‌ی مهلک!",
            principles = listOf(
                "در قربانی واقعی، نه برای شانس بلکه بر اساس محاسبه‌ی دقیق و ایجاد حمله قاطع مهره می‌دهی.",
                "مشهورترین قربانی حمله به شاه، قربانی «هدیه‌ی یونانی» (Bxh7+) است!",
                "مطمئن شو بعد از قربانی، مهره‌های دیگر (اسب و وزیر) سریع وارد حمله می‌شوند."
            ),
            proTip = "وقتی شاه حریف قلعه‌کرده بدون اسب مدافع روی f6 است، همیشه قربانی Bxh7+ را بررسی کن!",
            commonMistake = "قربانی دادن بی‌حساب و امید به اشتباه حریف بدون دیدن ادامه حمله.",
            demoFen = "r1bq1rk1/ppp2ppp/2n1p3/8/3P4/3B1N2/PPP2PPP/R2Q1RK1 w - - 0 1",
            demoMoves = listOf(
                Square.fromAlgebraic("d3")!! to Square.fromAlgebraic("h7")!!,
                Square.fromAlgebraic("g8")!! to Square.fromAlgebraic("h7")!!,
                Square.fromAlgebraic("f3")!! to Square.fromAlgebraic("g5")!!,
                Square.fromAlgebraic("h7")!! to Square.fromAlgebraic("g8")!!,
                Square.fromAlgebraic("d1")!! to Square.fromAlgebraic("h5")!!
            ),
            demoNotes = listOf(
                "قربانی هدیه‌ی یونانی (Bxh7+)! فیل سپر دفاعی شاه سیاه را متلاشی می‌کند.",
                "سیاه قربانی را می‌پذیرد.",
                "اسب سفید با کیش به g5 می‌پرد و حمله را شعله‌ور می‌کند!",
                "شاه سیاه به g8 عقب می‌نشیند.",
                "وزیر به h5 می‌آید و تهدید مرگبار Qh7# را ایجاد می‌کند!"
            ),
            challengeInstruction = "اسب مدافع f6 وجود ندارد! قربانی کلاسیک «هدیه‌ی یونانی» را روی دیوار شاه سیاه اجرا کن!",
            challengeHintText = "با فیل d3 سرباز h7 را قربانی بزن (Bxh7+) تا دژ سیاه بشکند!",
            challengeFen = "r2qr1k1/p1pn1ppp/1p2p3/8/3P4/3B1N2/PPP2PPP/R2Q1RK1 w - - 0 1",
            challengeSolution = Square.fromAlgebraic("d3")!! to Square.fromAlgebraic("h7")!!,
            challengeSuccessText = "باشکوه! بعد از Kxh7، ترکیب Ng5+ و Qh5 حمله‌ی توقف‌ناپذیری می‌سازد!"
        ),
        StrategyLesson(
            id = "str_smothered_mate",
            tier = StrategyTier.ADVANCED,
            title = "مات خفه (Smothered Mate)",
            englishTag = "Smothered Mate",
            summary = "یکی از زیباترین مات‌های شطرنج! شاه در گوشه توسط مهره‌های خودش محاصره (خفه) می‌شود و یک اسب تنها او را مات می‌کند!",
            principles = listOf(
                "در مات خفه، چون اسب از روی مهره‌ها می‌پرد، حتی مهره‌های خودِ حریف هم نمی‌توانند کیش آن را مسدود کنند.",
                "الگوی افسانه‌ای فیلیدور: Nf7+، سپس کیش دوگانه Nh6+، قربانی وزیر Qg8+ و مات با Nf7#!",
                "همیشه به قطر a2-g8 و وضعیت شاه حریف در گوشه h8 دقت کن."
            ),
            proTip = "اگر شاه حریف در h8 است و اسب و وزیرت هماهنگ هستند، به فکر قربانی وزیر روی g8 باش!",
            commonMistake = "حبس کردن شاه در گوشه‌ی h8 با رخ و سربازها بدون بررسی خطر اسب حریف.",
            demoFen = "r4r1k/6pp/8/6N1/8/1Q6/5PPP/6K1 w - - 0 1",
            demoMoves = listOf(
                Square.fromAlgebraic("g5")!! to Square.fromAlgebraic("f7")!!,
                Square.fromAlgebraic("h8")!! to Square.fromAlgebraic("g8")!!,
                Square.fromAlgebraic("f7")!! to Square.fromAlgebraic("h6")!!,
                Square.fromAlgebraic("g8")!! to Square.fromAlgebraic("h8")!!,
                Square.fromAlgebraic("b3")!! to Square.fromAlgebraic("g8")!!,
                Square.fromAlgebraic("f8")!! to Square.fromAlgebraic("g8")!!,
                Square.fromAlgebraic("h6")!! to Square.fromAlgebraic("f7")!!
            ),
            demoNotes = listOf(
                "آغاز ترکیب جاودانه‌ی فیلیدور! اسب با کیش روی f7 می‌پرد.",
                "شاه سیاه به g8 می‌رود.",
                "کیش دوگانه Nh6+! هم اسب و هم وزیر (b3) کیش می‌دهند!",
                "شاه سیاه مجبور است دوباره به گوشه برگردد.",
                "قربانی خیره‌کننده‌ی وزیر Qg8+! شاه نمی‌تواند بزند چون اسب از g8 دفاع می‌کند.",
                "رخ سیاه ناچار است وزیر را بگیرد و آخرین راه فرار شاه خودش را ببندد!",
                "Nf7# — مات خفه‌ی باشکوه! یک اسب تنها همه‌ی ارتش سیاه را کیش و مات کرد!"
            ),
            challengeInstruction = "صحنه برای مات خفه‌ی افسانه‌ای آماده است! حرکت قربانی نهایی را پیدا کن!",
            challengeHintText = "وزیر b3 را روی g8 قربانی بده (Qg8+) تا رخ راه فرار شاه را ببندد و Nf7# مات شود!",
            challengeFen = "r4r1k/6pp/7N/8/8/1Q6/5PPP/6K1 w - - 0 1",
            challengeSolution = Square.fromAlgebraic("b3")!! to Square.fromAlgebraic("g8")!!,
            challengeSuccessText = "شاهکار! بعد از Rxg8، ضربه‌ی Nf7# زیباترین مات خفه در تاریخ شطرنج است!"
        ),
        StrategyLesson(
            id = "str_quiet_move",
            tier = StrategyTier.ADVANCED,
            title = "حرکت آرام و غافلگیرکننده",
            englishTag = "Quiet Move",
            summary = "یک حرکت بی‌سروصدا — بدون کیش و بدون گرفتن مهره — که در کمال آرامش یک تهدید مات یا دام توقف‌ناپذیر می‌سازد!",
            principles = listOf(
                "همه‌ی ترکیب‌های قوی با کیش شروع نمی‌شوند! گاهی یک حرکت ساکت خیلی مرگبارتر است.",
                "وقتی همه‌ی کیش‌هایت جواب دارند، یک حرکت آرام پیدا کن که کل وضعیت را قفل کند.",
                "سرباز جلو‌رفته (مثل f6 یا h6) در کنار وزیر می‌تواند دژ حریف را در سکوت کامل فلج کند."
            ),
            proTip = "تفاوت استادان بزرگ با بقیه همین‌جاست: بعد از بررسی کیش‌ها و زدن‌ها، همیشه یک «حرکت آرام» هم جستجو کن!",
            commonMistake = "فقط دنبال کیش دادن گشتن و از دست دادن حرکت‌های آرامی که حریف هیچ دفاعی در برابرشان ندارد.",
            demoFen = "5rk1/5p1p/5Pp1/8/8/4Q2P/5PP1/6K1 w - - 0 1",
            demoMoves = listOf(
                Square.fromAlgebraic("e3")!! to Square.fromAlgebraic("h6")!!,
                Square.fromAlgebraic("f8")!! to Square.fromAlgebraic("e8")!!,
                Square.fromAlgebraic("h6")!! to Square.fromAlgebraic("g7")!!
            ),
            demoNotes = listOf(
                "حرکت آرام Qh6! نه کیش است و نه مهره‌ای می‌زند — اما تهدید Qg7# کاملاً غیرقابل دفاع است!",
                "سیاه حتی اگر رخ را حرکت دهد، راهی برای جلوگیری از مات ندارد.",
                "Qg7# — کیش و مات با حمایت سرباز شجاع f6!"
            ),
            challengeInstruction = "کیش مستقیمی نداری! با یک حرکت آرام و غافلگیرکننده، مات توقف‌ناپذیر بساز!",
            challengeHintText = "وزیر d2 را در سکوت ببر روی خانه‌ی h6 تا تهدید Qg7# را بسازی!",
            challengeFen = "r5k1/5p1p/5Pp1/8/8/7P/3Q1PP1/6K1 w - - 0 1",
            challengeSolution = Square.fromAlgebraic("d2")!! to Square.fromAlgebraic("h6")!!,
            challengeSuccessText = "فکر درخشان! حرکت آرام Qh6 بدون هیچ کیشی، مات Qg7# را در حرکت بعد حتمی کرد!"
        )
    )
}
