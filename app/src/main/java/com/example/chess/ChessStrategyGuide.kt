package com.example.chess

enum class StrategyTier(val id: String, val persianLabel: String, val subtitle: String) {
    BEGINNER("beginner", "مبتدی", "اصول شروع بازی و تاکتیک‌های پایه"),
    INTERMEDIATE("intermediate", "متوسط", "برتری مهره‌ها و تاکتیک‌های ترکیبی"),
    ADVANCED("advanced", "پیشرفته", "تفکر راهبردی و ترکیب‌های استادانه")
}

data class StrategyLesson(
    val id: String,
    val tier: StrategyTier,
    val title: String,
    val englishTag: String,
    val summary: String,
    val principles: List<String>,
    val proTip: String,
    val commonMistake: String,
    val demoFen: String,
    val demoMoves: List<Pair<Square, Square>>,
    val demoNotes: List<String>,
    val challengeInstruction: String,
    val challengeHintText: String,
    val challengeFen: String,
    val challengeSolution: Pair<Square, Square>,
    val challengeSuccessText: String,
    val isFlipped: Boolean = false
)

object ChessStrategyRepository {
    val allLessons: List<StrategyLesson> = listOf(
        // ==================== BEGINNER (4) ====================
        StrategyLesson(
            id = "str_center_control",
            tier = StrategyTier.BEGINNER,
            title = "کنترل مرکز صفحه",
            englishTag = "Center Control",
            summary = "چهار خانه مرکزی (e4, d4, e5, d5) مثل قلب شطرنج هستند. مهره‌هایی که مرکز را در دست بگیرند سریع‌تر به همه جای صفحه می‌رسند!",
            principles = listOf(
                "در شروع بازی با سرباز e2 یا d2 به مرکز برو.",
                "مرکز باعث می‌شود فیل‌ها و وزیرت راحت‌تر بیرون بیایند.",
                "هر چه کنترل بیشتری در مرکز داشته باشی، حریف فضای کمتری دارد."
            ),
            proTip = "دو سرباز کنار هم در مرکز (مثل e4 و d4) یک دیوار دفاعی و تهاجمی عالی می‌سازند!",
            commonMistake = "شروع کردن بازی با سربازهای کناری (مثل a3 یا h3) باعث می‌شود مرکز را رایگان به حریف بدهی.",
            demoFen = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1",
            demoMoves = listOf(
                Square.fromAlgebraic("e2")!! to Square.fromAlgebraic("e4")!!,
                Square.fromAlgebraic("e7")!! to Square.fromAlgebraic("e5")!!,
                Square.fromAlgebraic("g1")!! to Square.fromAlgebraic("f3")!!,
                Square.fromAlgebraic("b8")!! to Square.fromAlgebraic("c6")!!,
                Square.fromAlgebraic("d2")!! to Square.fromAlgebraic("d4")!!
            ),
            demoNotes = listOf(
                "سفید سریع قلب صفحه را می‌گیرد و راه فیل و وزیر را باز می‌کند.",
                "سیاه هم برای اینکه عقب نماند، مرکز را جواب می‌دهد.",
                "اسب سفید با فشار آوردن روی سرباز مرکز (e5) وارد بازی می‌شود.",
                "سیاه از مرکز دفاع می‌کند و اسبش را فعال می‌سازد.",
                "سفید با d4 کل مرکز را به چالش می‌کشد!"
            ),
            challengeInstruction = "سیاه به مرکز آمده است. با حرکت یک سربازِ دیگر، به مرکز فشار بیاور!",
            challengeHintText = "سرباز d2 را دو خانه جلو ببر (d4) تا به e5 حمله کنی!",
            challengeFen = "rnbqkbnr/pppp1ppp/8/4p3/4P3/8/PPPP1PPP/RNBQKBNR w KQkq - 0 2",
            challengeSolution = Square.fromAlgebraic("d2")!! to Square.fromAlgebraic("d4")!!,
            challengeSuccessText = "عالی! با d4 مرکز را به چالش کشیدی و راه فیل سیاه‌رو را هم باز کردی!"
        ),
        StrategyLesson(
            id = "str_development",
            tier = StrategyTier.BEGINNER,
            title = "گسترش سریع مهره‌ها",
            englishTag = "Piece Development",
            summary = "یک سرباز یا یک مهره نمی‌تواند به تنهایی بجنگد! قبل از حمله کردن، اسب‌ها و فیل‌هایت را سریع وارد میدان کن.",
            principles = listOf(
                "در ۱۰ حرکت اول، سعی کن هر اسب و فیل را به یک خانه فعال ببری.",
                "قبل از آوردن وزیر، اول مهره‌های سبک (اسب و فیل) را گسترش بده.",
                "تا جایی که مجبور نشدی، یک مهره را دو بار در شروع بازی تکان نده."
            ),
            proTip = "از خودت بپرس: «کدام مهره‌ام هنوز در خانه‌ی شروع خوابیده؟» همان را به مرکز نزدیک کن!",
            commonMistake = "درگیر شدن در حرکت‌های اضافی با یک اسب در حالی که بقیه مهره‌ها هنوز بیرون نیامده‌اند.",
            demoFen = "rnbqkbnr/pppp1ppp/8/4p3/4P3/5N2/PPPP1PPP/RNBQKB1R b KQkq - 1 2",
            demoMoves = listOf(
                Square.fromAlgebraic("b8")!! to Square.fromAlgebraic("c6")!!,
                Square.fromAlgebraic("f1")!! to Square.fromAlgebraic("c4")!!,
                Square.fromAlgebraic("g8")!! to Square.fromAlgebraic("f6")!!
            ),
            demoNotes = listOf(
                "سیاه اسبش را فعال می‌کند و هم‌زمان از e5 محافظت می‌کند.",
                "فیل سفید بیرون می‌آید و خانه‌ی حساس f7 را نشانه می‌گیرد.",
                "سیاه با گسترش اسب دوم آماده قلعه کردن می‌شود."
            ),
            challengeInstruction = "آخرین مهره‌ی سبک سفید (اسب b1) را به بهترین خانه‌ی مرکزی ببر!",
            challengeHintText = "اسب b1 را ببر روی c3 تا به مرکز و خانه‌ی d5 کنترل بدهد.",
            challengeFen = "r1bqkb1r/pppp1ppp/2n2n2/4p3/2B1P3/5N2/PPPP1PPP/RNBQK2R w KQkq - 4 4",
            challengeSolution = Square.fromAlgebraic("b1")!! to Square.fromAlgebraic("c3")!!,
            challengeSuccessText = "فوق‌العاده! تمام مهره‌های سبک سفید حالا در مرکز فعال شده‌اند!"
        ),
        StrategyLesson(
            id = "str_king_safety",
            tier = StrategyTier.BEGINNER,
            title = "امنیت شاه و قلعه زودهنگام",
            englishTag = "King Safety",
            summary = "شاه در وسط صفحه هدف آسانی برای حمله‌هاست! معمولاً تا حرکت ۱۰ با قلعه کردن شاه را به جای امن ببر.",
            principles = listOf(
                "شاه را پشت سپر سربازهای کناری پنهان کن.",
                "قلعه کردن هم‌زمان رخ را هم وارد بازی می‌کند!",
                "سربازهای جلوی شاهِ قلعه‌کرده را بدون دلیل جلو نده."
            ),
            proTip = "قبل از اینکه وسط صفحه باز شود، شاهت را قلعه کن تا از کیش‌های غافلگیرکننده در امان باشی.",
            commonMistake = "جا گذاشتن شاه در مرکز و شروع کردن حمله در حالی که رخ‌هایت هنوز قفل هستند.",
            demoFen = "r1bqk2r/pppp1ppp/2n2n2/2b1p3/2B1P3/5N2/PPPP1PPP/RNBQK2R w KQkq - 4 4",
            demoMoves = listOf(
                Square.fromAlgebraic("e1")!! to Square.fromAlgebraic("g1")!!,
                Square.fromAlgebraic("e8")!! to Square.fromAlgebraic("g8")!!
            ),
            demoNotes = listOf(
                "سفید سریع قلعه کوچک می‌رود: شاه امن می‌شود و رخ به مرکز نزدیک‌تر!",
                "سیاه هم دقیقاً همین کار عاقلانه را انجام می‌دهد."
            ),
            challengeInstruction = "هر دو اسب و فیل سفید آماده‌اند. همین حالا شاه سفید را به جای امن ببر!",
            challengeHintText = "روی شاه سفید (e1) بزن و روی خانه‌ی g1 قلعه کن!",
            challengeFen = "r1bqk2r/pppp1ppp/2n2n2/2b1p3/2B1P3/3P1N2/PPP2PPP/RNBQK2R w KQkq - 5 5",
            challengeSolution = Square.fromAlgebraic("e1")!! to Square.fromAlgebraic("g1")!!,
            challengeSuccessText = "آفرین! شاه سفید پشت دیوار سربازها امن شد و رخ به بازی آمد!"
        ),
        StrategyLesson(
            id = "str_no_early_queen",
            tier = StrategyTier.BEGINNER,
            title = "خطر بیرون آوردن زودهنگام وزیر",
            englishTag = "Early Queen Trap",
            summary = "وزیر خیلی ارزشمند است! اگر زیادی زود به میدان بیاید، مهره‌های کوچک حریف مدام به آن حمله می‌کنند و زمان می‌گیرند.",
            principles = listOf(
                "وزیر را تا وقتی بقیه مهره‌ها گسترش نیافته‌اند در پشت خط نگه دار.",
                "اگر حریف وزیرش را زود آورد، با مهره‌های سبک به او حمله کن و زمان بخر!",
                "به تهدیدهای ساده‌ی کیش و مات مثل خانه‌ی f7 همیشه دقت کن."
            ),
            proTip = "حمله به وزیر حریف با مهره‌های کوچک‌تر به آن «کسب تمپو (سرعت)» می‌گویند — هم گسترش می‌دهی، هم حریف عقب می‌رود!",
            commonMistake = "فرستادن وزیر به h5 در شروع بازی فقط به امید یک تله ساده.",
            demoFen = "rnbqkbnr/pppp1ppp/8/4p3/4P3/8/PPPP1PPP/RNBQKBNR w KQkq - 0 2",
            demoMoves = listOf(
                Square.fromAlgebraic("d1")!! to Square.fromAlgebraic("h5")!!,
                Square.fromAlgebraic("b8")!! to Square.fromAlgebraic("c6")!!,
                Square.fromAlgebraic("f1")!! to Square.fromAlgebraic("c4")!!,
                Square.fromAlgebraic("g7")!! to Square.fromAlgebraic("g6")!!,
                Square.fromAlgebraic("h5")!! to Square.fromAlgebraic("f3")!!,
                Square.fromAlgebraic("g8")!! to Square.fromAlgebraic("f6")!!
            ),
            demoNotes = listOf(
                "سفید خیلی زود وزیر را به حمله می‌فرستد.",
                "سیاه خونسرد است: با گسترش اسب از سرباز e5 دفاع می‌کند.",
                "سفید تهدید مات روی f7 می‌کند.",
                "سیاه با g6 هم جلوی مات را می‌گیرد و هم وزیر سفید را بیرون می‌کند!",
                "وزیر سفید مجبور است عقب‌نشینی کند.",
                "سیاه با خیال راحت اسب دوم را می‌آورد و از نظر گسترش جلو است!"
            ),
            challengeInstruction = "نوبت سیاه است! تهدید مات سفید را خنثی کن و وزیرش را عقب بران!",
            challengeHintText = "سرباز g7 را یک خانه جلو ببر (g6) تا هم خط وزیر بسته شود و هم به وزیر حمله کنی!",
            challengeFen = "r1bqkbnr/pppp1ppp/2n5/4p2Q/2B1P3/8/PPPP1PPP/RNBQK1NR b KQkq - 3 3",
            challengeSolution = Square.fromAlgebraic("g7")!! to Square.fromAlgebraic("g6")!!,
            challengeSuccessText = "عالی بود! هم مات را خنثی کردی و هم با کسب تمپو وزیر سفید را فراری دادی!",
            isFlipped = true
        ),

        // ==================== INTERMEDIATE (4) ====================
        StrategyLesson(
            id = "str_open_files",
            tier = StrategyTier.INTERMEDIATE,
            title = "تصرف ستون‌های باز با رخ",
            englishTag = "Open Files",
            summary = "ستونی که هیچ سربازی در آن نیست «ستون باز» نام دارد. رخ‌ها در ستون‌های باز مثل بزرگراه حرکت می‌کنند!",
            principles = listOf(
                "رخ‌هایت را همیشه پشت ستون‌های باز یا نیمه‌باز بگذار.",
                "مراقب باش رخ حریف به تنهایی ستون باز را تصاحب نکند.",
                "در صورت امکان، دو رخ را روی یک ستون باز پشت سر هم بچین (دوبل رخ)."
            ),
            proTip = "قبل از حرکت در وسط بازی، به دنبال ستونی بگرد که هیچ سربازی داخلش نیست!",
            commonMistake = "نگه داشتن رخ در گوشه صفحه پشت سربازهای خودی جایی که هیچ نقشی ندارد.",
            demoFen = "6k1/pp3ppp/2p5/8/8/2P5/PP3PPP/R5K1 w - - 0 1",
            demoMoves = listOf(
                Square.fromAlgebraic("a1")!! to Square.fromAlgebraic("d1")!!,
                Square.fromAlgebraic("g8")!! to Square.fromAlgebraic("f8")!!,
                Square.fromAlgebraic("d1")!! to Square.fromAlgebraic("d7")!!
            ),
            demoNotes = listOf(
                "سفید فوراً تنها ستون باز صفحه (ستون d) را می‌گیرد!",
                "شاه سیاه سعی می‌کند به مرکز نزدیک شود.",
                "رخ سفید از ستون باز وارد ردیف هفتم سیاه می‌شود و به سربازها فشار می‌آورد!"
            ),
            challengeInstruction = "ستون d کاملاً باز است! رخ سفید را برای تصرف این بزرگراه حرکت بده.",
            challengeHintText = "رخ a1 را روی خانه‌ی d1 بگذار تا کنترل ستون باز را بگیری!",
            challengeFen = "6k1/pp3ppp/2p5/8/8/2P5/PP3PPP/R5K1 w - - 0 1",
            challengeSolution = Square.fromAlgebraic("a1")!! to Square.fromAlgebraic("d1")!!,
            challengeSuccessText = "دقیق! رخ سفید حالا کل ستون d را کنترل می‌کند و تهدید به نفوذ دارد!"
        ),
        StrategyLesson(
            id = "str_seventh_rank",
            tier = StrategyTier.INTERMEDIATE,
            title = "رخ در عرض هفتم",
            englishTag = "Rook on 7th Rank",
            summary = "وقتی رخ به ردیف هفتم حریف نفوذ می‌کند، هم شاه را در عرض آخر حبس می‌کند و هم مستقیم به سربازهای حریف حمله می‌برد!",
            principles = listOf(
                "در عرض هفتم، بیشتر سربازهای عقب‌مانده‌ی حریف در تیررس رخ قرار دارند.",
                "رخ در عرض هفتم می‌تواند شاه حریف را روی خط هشتم زندانی کند.",
                "نفوذ هر دو رخ در عرض هفتم یکی از قوی‌ترین الگوهای برنده در شطرنج است."
            ),
            proTip = "از ستون باز به عنوان پل استفاده کن تا رخت را سریع به عرض هفتم حریف برسانی!",
            commonMistake = "معامله کردن رخ فعال خودت با رخ بی‌تحرک حریف بدون دلیل.",
            demoFen = "6k1/ppp2ppp/8/8/8/8/PPP2PPP/3R2K1 w - - 0 1",
            demoMoves = listOf(
                Square.fromAlgebraic("d1")!! to Square.fromAlgebraic("d7")!!,
                Square.fromAlgebraic("g8")!! to Square.fromAlgebraic("f8")!!,
                Square.fromAlgebraic("d7")!! to Square.fromAlgebraic("c7")!!
            ),
            demoNotes = listOf(
                "رخ سفید وارد عرض هفتم می‌شود و هم‌زمان c7 و f7 را تهدید می‌کند!",
                "سیاه شاه را می‌آورد تا دفاع کند.",
                "سفید یک سرباز می‌زند و هم‌زمان حمله را ادامه می‌دهد!"
            ),
            challengeInstruction = "رخ سفید را به قوی‌ترین عرضِ تهاجمی برسان تا سربازهای سیاه را نشانه بگیری!",
            challengeHintText = "رخ d1 را مستقیم بالا ببر روی خانه‌ی d7 (عرض هفتم).",
            challengeFen = "r5k1/ppp2ppp/8/8/8/8/PPP2PPP/3R2K1 w - - 0 1",
            challengeSolution = Square.fromAlgebraic("d1")!! to Square.fromAlgebraic("d7")!!,
            challengeSuccessText = "فوق‌العاده! رخ در عرض هفتم مثل یک گرگ در گله‌ی سربازهاست!"
        ),
        StrategyLesson(
            id = "str_outpost_knight",
            tier = StrategyTier.INTERMEDIATE,
            title = "پایگاه طلایی اسب (Outpost)",
            englishTag = "Knight Outpost",
            summary = "یک خانه‌ی قوی در مرکز یا خاک حریف که هیچ سرباز حریفی نتواند اسب تو را از آنجا بیرون کند، یک «پایگاه طلایی» است!",
            principles = listOf(
                "اسب در گوشه‌ی صفحه ضعیف است، اما در مرکز به ۸ جهت می‌پرد!",
                "بهترین پایگاه، خانه‌ای است که با سرباز خودی محافظت شده باشد.",
                "یک اسب در پایگاه طلایی گاهی حتی از یک رخ هم خطرناک‌تر می‌شود."
            ),
            proTip = "قبل از اینکه اسبت را جابجا کنی، چک کن که آیا سربازهای کناری حریف می‌توانند او را بزنند یا نه.",
            commonMistake = "فرستادن اسب به وسط بدون اینکه راه عقب‌نشینی یا پشتیبانی سرباز داشته باشد.",
            demoFen = "4r1k1/pp3ppp/8/8/8/2N5/PP3PPP/4R1K1 w - - 0 1",
            demoMoves = listOf(
                Square.fromAlgebraic("c3")!! to Square.fromAlgebraic("d5")!!
            ),
            demoNotes = listOf(
                "اسب سفید در قلب صفحه (d5) می‌نشیند! هیچ سرباز سیاهی نمی‌تواند آن را بیرون کند!"
            ),
            challengeInstruction = "اسب سفید را روی خانه‌ی مرکزی بگذار که هیچ سرباز سیاهی نتواند او را براند!",
            challengeHintText = "اسب c3 را با حرکت L ببر روی خانه‌ی مرکزی d5!",
            challengeFen = "4r1k1/pp3ppp/8/8/8/2N5/PP3PPP/4R1K1 w - - 0 1",
            challengeSolution = Square.fromAlgebraic("c3")!! to Square.fromAlgebraic("d5")!!,
            challengeSuccessText = "عالی! اسب در d5 تمام مرکز را قفل کرده و مثل یک هیولا عمل می‌کند!"
        ),
        StrategyLesson(
            id = "str_pawn_structure",
            tier = StrategyTier.INTERMEDIATE,
            title = "ساختار سربازی و سرباز رونده",
            englishTag = "Passed Pawn",
            summary = "سربازی که هیچ سرباز حریفی در جلو یا ستون‌های کنارش ندارد، «سرباز رونده» است — یک تهدید مستقیم برای وزیر شدن!",
            principles = listOf(
                "از ایجاد سربازهای جفت‌شده (دو تا در یک ستون) بدون دلیل پرهیز کن.",
                "سرباز رونده را جلو بران و با مهره‌هایت از پشتش حمایت کن!",
                "در آخر‌بازی، یک سرباز رونده می‌تواند کل ارتش حریف را مشغول نگه دارد."
            ),
            proTip = "همیشه رخ‌هایت را «پشت» سرباز رونده بگذار تا هر چه جلوتر می‌رود فضای بیشتری باز شود.",
            commonMistake = "به باد دادن ساختار سربازی خودت با تعویض‌های عجولانه.",
            demoFen = "6k1/p4p1p/8/8/1PP5/8/6PP/6K1 w - - 0 1",
            demoMoves = listOf(
                Square.fromAlgebraic("c4")!! to Square.fromAlgebraic("c5")!!,
                Square.fromAlgebraic("g8")!! to Square.fromAlgebraic("f8")!!,
                Square.fromAlgebraic("b4")!! to Square.fromAlgebraic("b5")!!
            ),
            demoNotes = listOf(
                "سرباز رونده c پیشروی می‌کند و راهش به سمت وزیر شدن باز است!",
                "شاه سیاه سعی می‌کند خود را برساند.",
                "سرباز دوم هم حرکت می‌کند تا دو سرباز متصل و توقف‌ناپذیر ساخته شود!"
            ),
            challengeInstruction = "با یک حرکت سربازی، سرباز سیاه را از سر راه بردار و یک سرباز رونده‌ی قدرتمند بساز!",
            challengeHintText = "سرباز c4 می‌تواند سرباز سیاه روی d5 را بزند (cxd5).",
            challengeFen = "6k1/5p1p/6p1/3p4/2P5/8/5PPP/6K1 w - - 0 1",
            challengeSolution = Square.fromAlgebraic("c4")!! to Square.fromAlgebraic("d5")!!,
            challengeSuccessText = "آفرین! حالا سفید یک سرباز رونده‌ی خطرناک در مرکز صفحه دارد!"
        ),

        // ==================== ADVANCED (4) ====================
        StrategyLesson(
            id = "str_weak_squares",
            tier = StrategyTier.ADVANCED,
            title = "بهره‌برداری از خانه‌های ضعیف",
            englishTag = "Weak Squares",
            summary = "هر حرکت سربازی یک خانه را برای همیشه بدون دفاع می‌گذارد! استادان این حفره‌های ضعیف را شناسایی و تسخیر می‌کنند.",
            principles = listOf(
                "وقتی سربازی جلو می‌رود، دیگر هرگز نمی‌تواند به عقب برگردد.",
                "حرکت دادن سرباز g6 جلوی شاه، خانه‌های سیاه f6 و h6 را ضعیف می‌کند.",
                "مهره‌هایت را طوری هدایت کن که روی همین خانه‌های ضعیف مستقر شوند."
            ),
            proTip = "وقتی دیدی حریف سرباز جلوی شاهش را تکان داده، به رنگ خانه‌های بی‌دفاع اطراف شاه نگاه کن!",
            commonMistake = "ایجاد حفره‌های همیشگی جلوی شاه خودت بدون داشتن فیل دفاعی آن رنگ.",
            demoFen = "4r1k1/pp3p1p/6p1/8/4N3/8/PP3PPP/3R2K1 w - - 0 1",
            demoMoves = listOf(
                Square.fromAlgebraic("e4")!! to Square.fromAlgebraic("f6")!!
            ),
            demoNotes = listOf(
                "سرباز g6 باعث ضعف همیشگی خانه‌ی سیاه f6 شد! اسب با چنگال به شاه و رخ می‌پرد!"
            ),
            challengeInstruction = "حریف با ...g6 خانه‌های سیاه اطراف شاه را ضعیف کرده است. اسب را به نقطه‌ی ضعف بفرست!",
            challengeHintText = "اسب e4 را ببر روی خانه‌ی ضعیف f6 (کیش و حمله هم‌زمان به رخ e8)!",
            challengeFen = "4r1k1/pp3p1p/6p1/8/4N3/8/PP3PPP/3R2K1 w - - 0 1",
            challengeSolution = Square.fromAlgebraic("e4")!! to Square.fromAlgebraic("f6")!!,
            challengeSuccessText = "ضربه‌ی استادانه! حرکت ...g6 دقیقاً همین خانه‌ی f6 را به نقطه‌ی ضعف مرگبار تبدیل کرد!"
        ),
        StrategyLesson(
            id = "str_good_bad_bishop",
            tier = StrategyTier.ADVANCED,
            title = "فیل خوب در برابر فیل بد",
            englishTag = "Good vs Bad Bishop",
            summary = "فیلی که با سربازهای هم‌رنگ خودش محبوس شده «فیل بد» است! یکی از بهترین روش‌های برد، تبدیل موقعیت به برتری روی رنگ مخالف است.",
            principles = listOf(
                "سربازهای مرکزی‌ات را تا جای ممکن روی رنگ مخالفِ فیل خودت بچین.",
                "اگر حریف فیل بد دارد، مهره‌هایت را روی خانه‌های بی‌دفاع رنگ دیگر متمرکز کن.",
                "مراقب باش در آخر‌بازی اسب قوی خودت را بی‌جهت با فیل بد حریف عوض نکنی!"
            ),
            proTip = "قبل از قفل کردن مرکز، رنگ سربازهایت و رنگ فیل حریف را مقایسه کن.",
            commonMistake = "تعویض کردن فیل خوب و فعال خودت با فیل زندانی حریف.",
            demoFen = "6k1/1b3p2/2p1p3/3pP3/3P4/1N6/5PPP/6K1 w - - 0 1",
            demoMoves = listOf(
                Square.fromAlgebraic("b3")!! to Square.fromAlgebraic("c5")!!
            ),
            demoNotes = listOf(
                "فیل سیاه پشت سربازهای سفیدرنگ خودش گیر کرده! اسب سفید به c5 می‌رود و فشار را به اوج می‌رساند."
            ),
            challengeInstruction = "فیل سیاه در b7 پشت سربازهای خودش زندانی است. اسب را به بهترین خانه‌ی فشار ببر!",
            challengeHintText = "اسب b3 را ببر روی خانه‌ی قوی c5 تا مستقیم به فیل بد b7 حمله کنی!",
            challengeFen = "6k1/1b3p2/2p1p3/3pP3/3P4/1N6/5PPP/6K1 w - - 0 1",
            challengeSolution = Square.fromAlgebraic("b3")!! to Square.fromAlgebraic("c5")!!,
            challengeSuccessText = "عالی! اسب در c5 کاملاً بر فیل زندانی سیاه مسلط شده است!"
        ),
        StrategyLesson(
            id = "str_minority_attack",
            tier = StrategyTier.ADVANCED,
            title = "حمله اقلیت (Minority Attack)",
            englishTag = "Minority Attack",
            summary = "حتی وقتی در یک جناح تعداد سربازهایت کمتر است (مثلاً ۲ در برابر ۳)، می‌توانی آن‌ها را جلو بدهی تا ساختار حریف را بشکنی و ضعف بسازی!",
            principles = listOf(
                "هدف حمله اقلیت تصرف فضا نیست، بلکه ایجاد یک «سرباز عقب‌مانده» در جبهه حریف است.",
                "پشت سربازی که قرار است با سرباز حریف برخورد کند، از یک رخ و سرباز دیگر حمایت کن.",
                "بعد از باز شدن ستون، رخ‌هایت را به هدفِ ضعیف‌شده (معمولاً سرباز c6 یا b7) بکوب!"
            ),
            proTip = "با ۲ سرباز (a4 و b4) به ۳ سرباز (a6، b7، c6) فشار بیاور تا همیشه یک ضعف همیشگی در اردوگاه حریف بماند.",
            commonMistake = "جلو راندن سرباز b5 بدون حمایت سرباز a4 که فقط باعث از دست رفتن سرباز می‌شود.",
            demoFen = "3r2k1/1p3ppp/p1p1p3/3p4/PP1P4/4P3/5PPP/1R4K1 w - - 0 1",
            demoMoves = listOf(
                Square.fromAlgebraic("b4")!! to Square.fromAlgebraic("b5")!!
            ),
            demoNotes = listOf(
                "سفید با حمایت a4 و رخ b1 فشار را روی c6 می‌گذارد — چه سیاه بزند و چه نزند، ساختار جناح وزیرش می‌شکند!"
            ),
            challengeInstruction = "حمله اقلیت را آغاز کن تا ساختار سربازهای جناح وزیر سیاه را بشکنی!",
            challengeHintText = "سرباز b4 را یک خانه جلو ببر (b5) تا با c6 درگیر شود!",
            challengeFen = "3r2k1/1p3ppp/p1p1p3/3p4/PP1P4/4P3/5PPP/1R4K1 w - - 0 1",
            challengeSolution = Square.fromAlgebraic("b4")!! to Square.fromAlgebraic("b5")!!,
            challengeSuccessText = "فوق‌العاده! این دقیقاً همان حمله اقلیت کلاسیک استادان بزرگ است!"
        ),
        StrategyLesson(
            id = "str_prophylaxis",
            tier = StrategyTier.ADVANCED,
            title = "پیشگیری و خنثی کردن نقشه حریف",
            englishTag = "Prophylaxis",
            summary = "تفاوت یک بازیکن خوب با یک استاد در این است که قبل از اجرای نقشه‌ی خودش، می‌پرسد: «نقشه‌ی حریف چیست؟» و اول آن را خنثی می‌کند!",
            principles = listOf(
                "قبل از هر حرکتی، چند ثانیه به تهدید احتمالی حریف فکر کن.",
                "گاهی یک حرکت کوچک مثل h3 می‌تواند کل حمله‌ی حریف را متوقف کند.",
                "با باز کردن یک سوراخ هوا (Luft) مثل h3 برای شاه، همیشه از مات عرض آخر جلوگیری می‌کنی."
            ),
            proTip = "از خودت بپرس: «اگر الان نوبت حریف بود، بهترین حرکتش چه بود؟» اگر خطرناک است، اول جلویش را بگیر!",
            commonMistake = "فقط نگاه کردن به نقشه‌ی خودت و غافل شدن از آچمزها و تهدیدهای ساده‌ی حریف.",
            demoFen = "r1bq1rk1/ppp2ppp/2np1n2/4p3/2B1P3/2NP1N2/PPP2PPP/R1BQ1RK1 w - - 0 1",
            demoMoves = listOf(
                Square.fromAlgebraic("h2")!! to Square.fromAlgebraic("h3")!!
            ),
            demoNotes = listOf(
                "حرکت هوشمندانه h3 جلوی آچمز آزاردهنده‌ی ...Bg4 را می‌گیرد و یک خانه فرار هم برای شاه می‌سازد!"
            ),
            challengeInstruction = "سیاه قصد دارد با فیل به g4 بیاید و اسب f3 را آچمز کند. با یک حرکت پیشگیرانه جلویش را بگیر!",
            challengeHintText = "سرباز h2 را یک خانه جلو ببر (h3) تا فیل سیاه نتواند به g4 بیاید!",
            challengeFen = "r1bq1rk1/ppp2ppp/2np1n2/4p3/2B1P3/2NP1N2/PPP2PPP/R1BQ1RK1 w - - 0 1",
            challengeSolution = Square.fromAlgebraic("h2")!! to Square.fromAlgebraic("h3")!!,
            challengeSuccessText = "تبریک! مثل یک استاد بزرگ قبل از ایجاد مشکل، نقشه‌ی حریف را خنثی کردی!"
        )
    ) + ChessStrategyTacticsCatalog.beginnerTactics +
        ChessStrategyTacticsCatalog.intermediateTactics +
        ChessStrategyTacticsCatalog.advancedTactics

    fun lessonsFor(tier: StrategyTier): List<StrategyLesson> =
        allLessons.filter { it.tier == tier }
}
