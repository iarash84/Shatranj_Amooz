package com.example.chess

enum class SpecialConceptKind {
    CHECK,
    CHECKMATE,
    CASTLING,
    STALEMATE,
    PROMOTION
}

data class SpecialConceptLesson(
    val kind: SpecialConceptKind,
    val persianTitle: String,
    val englishTitle: String,
    val nickname: String,
    val simpleSummary: String,
    val keyRules: List<String>,
    val superPowerTitle: String,
    val superPowerText: String,
    val demoFen: String,
    val demoSteps: List<Pair<Square, Square>>,
    val demoStepNotes: List<String>,
    val challengeInstruction: String,
    val challengeHintText: String,
    val challengeFen: String,
    val challengeHintMove: Pair<Square, Square>,
    val challengeSuccessText: String,
    val wrongMoveTip: String
)

object ChessSpecialConceptsRepository {
    val allConcepts: List<SpecialConceptLesson> = listOf(
        SpecialConceptLesson(
            kind = SpecialConceptKind.CHECK,
            persianTitle = "کیش",
            englishTitle = "Check",
            nickname = "خطر! شاه در تهدید است",
            simpleSummary = "وقتی مهره‌ی دشمن به شاه حمله می‌کند، می‌گویند «کیش!» — شاه باید همین حالا از خطر نجات پیدا کند!",
            keyRules = listOf(
                "فرار کن: شاه را به یک خانه‌ی امنِ کناری ببر.",
                "سپر بگذار: یک مهره بین شاه و مهاجم قرار بده.",
                "بزن: مهره‌ای که کیش داده است را با یک حرکت بگیر!"
            ),
            superPowerTitle = "یادت باشه: قانون طلایی کیش!",
            superPowerText = "وقتی کیش می‌شوی، تا وقتی که شاه را نجات ندهی حق نداری هیچ مهره‌ی دیگری را در گوشه‌ی دیگر صفحه حرکت بدهی!",
            demoFen = "4r2k/8/8/8/8/8/8/4K3 b - - 0 1",
            demoSteps = listOf(
                Square.fromAlgebraic("e8")!! to Square.fromAlgebraic("e2")!!,
                Square.fromAlgebraic("e1")!! to Square.fromAlgebraic("f1")!!
            ),
            demoStepNotes = listOf(
                "رخ سیاه پایین می‌آید و به شاه سفید حمله می‌کند: کیش!",
                "شاه سفید با یک قدم به راست (f1) از خطر کیش فرار می‌کند!"
            ),
            challengeInstruction = "شاه سفید در خطر کیش است! او را به یک خانه‌ی امن ببر.",
            challengeHintText = "روی شاه (e1) بزن و یک قدم به راست (f1) یا چپ (d1) فرار کن!",
            challengeFen = "7k/8/8/8/8/8/4r3/4K3 w - - 0 1",
            challengeHintMove = Square.fromAlgebraic("e1")!! to Square.fromAlgebraic("f1")!!,
            challengeSuccessText = "آفرین! شاه سفید با هوشمندی از خطر کیش نجات پیدا کرد!",
            wrongMoveTip = "وقتی کیش هستی، فقط حرکتی مجاز است که شاه را از حمله نجات بدهد!"
        ),
        SpecialConceptLesson(
            kind = SpecialConceptKind.CHECKMATE,
            persianTitle = "کیش و مات",
            englishTitle = "Checkmate",
            nickname = "برد بازی! هیچ راهی نیست",
            simpleSummary = "اگر شاه کیش باشد و هیچ راهی برای فرار، سپر گذاشتن یا زدن مهاجم نداشته باشد، بازی با «کیش و مات» تمام می‌شود!",
            keyRules = listOf(
                "شاه زیر حمله (کیش) است.",
                "همه‌ی خانه‌های اطراف شاه مسدود یا زیر حمله‌اند.",
                "هیچ مهره‌ای نمی‌تواند جلوی حمله را بگیرد یا مهاجم را بزند."
            ),
            superPowerTitle = "ترفند باحال: ماتِ عرض آخر!",
            superPowerText = "وقتی سربازهای دشمن مثل دیوار جلوی شاهشان را بسته‌اند، یک رخ در خط آخر می‌تواند بازی را فوری تمام کند!",
            demoFen = "6k1/5ppp/8/8/8/8/5PPP/R5K1 w - - 0 1",
            demoSteps = listOf(
                Square.fromAlgebraic("a1")!! to Square.fromAlgebraic("a8")!!
            ),
            demoStepNotes = listOf(
                "رخ تا آخر صفحه می‌رود! شاه سیاه پشت سربازهای خودش گیر افتاده: کیش و مات!"
            ),
            challengeInstruction = "در یک حرکت، شاه سیاه را کیش و مات کن!",
            challengeHintText = "رخ (a1) را مستقیم تا ردیف آخر (a8) ببر بالا!",
            challengeFen = "6k1/5ppp/8/8/8/8/5PPP/R5K1 w - - 0 1",
            challengeHintMove = Square.fromAlgebraic("a1")!! to Square.fromAlgebraic("a8")!!,
            challengeSuccessText = "هورا! کیش و مات عالی! شاه سیاه دیگر هیچ راه فراری ندارد!",
            wrongMoveTip = "به ردیف بالای صفحه نگاه کن: رخ سفید می‌تواند با یک حرکت شاه سیاه را گیر بیندازد!"
        ),
        SpecialConceptLesson(
            kind = SpecialConceptKind.CASTLING,
            persianTitle = "قلعه کردن",
            englishTitle = "Castling",
            nickname = "حرکت جادویی شاه و رخ",
            simpleSummary = "تنها حرکتی که در آن دو مهره با هم تکان می‌خورند! شاه ۲ خانه به سمت رخ می‌رود و رخ از روی شاه می‌پرد!",
            keyRules = listOf(
                "شاه و رخ هنوز در طول بازی حرکت نکرده باشند.",
                "بین شاه و رخ هیچ مهره‌ای نباشد.",
                "شاه کیش نباشد و از خانه‌ی خطرناک رد نشود."
            ),
            superPowerTitle = "قلعه کوچک و قلعه بزرگ!",
            superPowerText = "اگر به سمت راست بروی «قلعه کوچک» است و اگر به سمت چپ (رخ دورتر) بروی «قلعه بزرگ»! شاه هر بار دقیقاً ۲ خانه می‌رود.",
            demoFen = "4k3/8/8/8/8/8/8/R3K2R w KQ - 0 1",
            demoSteps = listOf(
                Square.fromAlgebraic("e1")!! to Square.fromAlgebraic("g1")!!
            ),
            demoStepNotes = listOf(
                "شاه ۲ خانه به راست رفت (g1) و رخ همزمان پرید کنارش (f1) — قلعه کامل شد!"
            ),
            challengeInstruction = "شاه را ۲ خانه به سمت رخ راست (g1) ببر تا قلعه کنی!",
            challengeHintText = "روی شاه سفید (e1) بزن و سپس روی خانه‌ی g1 کلیک کن!",
            challengeFen = "4k3/8/8/8/8/8/8/R3K2R w KQ - 0 1",
            challengeHintMove = Square.fromAlgebraic("e1")!! to Square.fromAlgebraic("g1")!!,
            challengeSuccessText = "عالی! دیدی چطور شاه و رخ با هم جایشان را عوض کردند؟ شاه حالا امن‌تر است!",
            wrongMoveTip = "برای قلعه کردن، شاه (e1) را ۲ خانه مستقیم به سمت رخ راست (g1) حرکت بده!"
        ),
        SpecialConceptLesson(
            kind = SpecialConceptKind.STALEMATE,
            persianTitle = "پات (مساوی)",
            englishTitle = "Stalemate",
            nickname = "گیر افتادن بدون کیش!",
            simpleSummary = "وقتی نوبت حریف است، شاه او کیش نیست اما هیچ حرکت قانونی هم ندارد! در این حالت بازی «پات» و مساوی می‌شود.",
            keyRules = listOf(
                "در کیش و مات، شاه زیر حمله است و تو می‌بری.",
                "در پات، شاه زیر حمله نیست ولی جایی برای رفتن ندارد.",
                "وقتی خیلی جلویی، مواظب باش حریف را تصادفی پات نکنی!"
            ),
            superPowerTitle = "راز قهرمان‌ها!",
            superPowerText = "قبل از هر حرکت در آخر‌بازی چک کن: آیا این حرکت به شاه حریف «کیش» می‌دهد یا فقط تمام خانه‌هایش را می‌بندد؟",
            demoFen = "k7/2Q5/2K5/8/8/8/8/8 w - - 0 1",
            demoSteps = listOf(
                Square.fromAlgebraic("c7")!! to Square.fromAlgebraic("b6")!!
            ),
            demoStepNotes = listOf(
                "ای وای! وزیر تمام خانه‌های شاه سیاه را بست ولی کیش نداد — این پات و مساوی است!"
            ),
            challengeInstruction = "مواظب باش پات نشود! وزیر را طوری حرکت بده که کیش و مات شود.",
            challengeHintText = "وزیر (c7) را ببر روی b7 تا به شاه سیاه کیش بدهد و ماتش کند!",
            challengeFen = "k7/2Q5/2K5/8/8/8/8/8 w - - 0 1",
            challengeHintMove = Square.fromAlgebraic("c7")!! to Square.fromAlgebraic("b7")!!,
            challengeSuccessText = "ایول! هم کیش دادی و هم راه فرار بستی — یک کیش و ماتِ واقعی، نه پات!",
            wrongMoveTip = "دقت کن! اگر کیش ندهی، ممکن است شاه سیاه هیچ حرکتی نداشته باشد و بازی پات (مساوی) شود."
        ),
        SpecialConceptLesson(
            kind = SpecialConceptKind.PROMOTION,
            persianTitle = "ترفیع سرباز",
            englishTitle = "Promotion",
            nickname = "قهرمان شدنِ سرباز کوچولو!",
            simpleSummary = "وقتی سرباز سفید به ردیف آخر (ردیف ۸) برسد، فوراً تبدیل به یک مهره‌ی قدرتمند مثل وزیر، رخ، فیل یا اسب می‌شود!",
            keyRules = listOf(
                "سرباز وقتی به انتهای صفحه می‌رسد، جایزه می‌گیرد.",
                "معمولاً همه وزیر را انتخاب می‌کنند چون قوی‌ترین مهره است.",
                "می‌توانی هم‌زمان حتی چند وزیر در زمین داشته باشی!"
            ),
            superPowerTitle = "ارزش هر سرباز در آخر بازی!",
            superPowerText = "در آخر بازی اگر از سربازت خوب محافظت کنی، می‌تواند به یک وزیر جدید تبدیل شود و بازی را برایت ببرد!",
            demoFen = "7k/3P4/8/8/8/8/8/4K3 w - - 0 1",
            demoSteps = listOf(
                Square.fromAlgebraic("d7")!! to Square.fromAlgebraic("d8")!!
            ),
            demoStepNotes = listOf(
                "سرباز به ردیف ۸ رسید و در یک چشم به هم زدن به وزیر قدرتمند تبدیل شد!"
            ),
            challengeInstruction = "سرباز d7 را به ردیف آخر (d8) برسان تا تبدیل به وزیر شود!",
            challengeHintText = "روی سرباز سفید (d7) بزن و آن را روی خانه‌ی d8 جلو ببر!",
            challengeFen = "7k/3P4/8/8/8/8/8/4K3 w - - 0 1",
            challengeHintMove = Square.fromAlgebraic("d7")!! to Square.fromAlgebraic("d8")!!,
            challengeSuccessText = "شگفت‌انگیز! سرباز کوچولو حالا یک وزیر قهرمان و قدرتمند شده است!",
            wrongMoveTip = "فقط سرباز سفید (d7) را یک قدم مستقیم به جلو ببر روی خانه‌ی d8!"
        )
    )
}
