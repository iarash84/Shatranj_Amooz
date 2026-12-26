package com.example.chess

enum class MoveShapeKind {
    PAWN_STEP,
    ROOK_PLUS,
    BISHOP_CROSS,
    QUEEN_STAR,
    KNIGHT_L,
    KING_RING
}

data class PieceQuizQuestion(
    val id: String,
    val categoryLabel: String,
    val prompt: String,
    val shapeKind: MoveShapeKind? = null,
    val boardFen: String? = null,
    val focusSquare: Square? = null,
    val correctType: PieceType? = null,
    val options: List<PieceType> = emptyList(),
    val textOptions: List<String> = emptyList(),
    val correctTextIndex: Int? = null,
    val explanation: String
)

data class PieceMovementLesson(
    val pieceType: PieceType,
    val persianName: String,
    val englishName: String,
    val nickname: String,
    val shapeKind: MoveShapeKind,
    val shapeLabel: String,
    val countPerPlayer: String,
    val valueText: String,
    val simpleSummary: String,
    val keyRules: List<String>,
    val superPowerTitle: String,
    val superPowerText: String,
    val wrongMoveTip: String,
    val demoFen: String,
    val demoFocusSquare: Square,
    val demoTourSquares: List<Square>,
    val challengeInstruction: String,
    val challengeHintText: String,
    val challengeFen: String,
    val challengeStartSquare: Square,
    val challengeTargetSquare: Square,
    val challengeSuccessText: String
)

object ChessPieceGuideRepository {
    /**
     * Ordered pedagogically for an 8-year-old beginner:
     * Pawn -> Rook -> Bishop -> Queen -> Knight -> King
     */
    val allPieces: List<PieceMovementLesson> = listOf(
        PieceMovementLesson(
            pieceType = PieceType.PAWN,
            persianName = "سرباز",
            englishName = "Pawn",
            nickname = "قدم‌زنِ شجاع",
            shapeKind = MoveShapeKind.PAWN_STEP,
            shapeLabel = "جلو مستقیم ↑ • زدن کج ↗↖",
            countPerPlayer = "۸ عدد",
            valueText = "۱ امتیاز",
            simpleSummary = "سرباز همیشه مستقیم به جلو راه می‌رود، ولی وقتی می‌خواهد مهره‌ای را بگیرد، یک قدم کج می‌زند!",
            keyRules = listOf(
                "در حرکت اول خودش می‌تواند ۲ خانه جلو برود.",
                "بعد از حرکت اول، هر بار فقط ۱ خانه مستقیم جلو می‌رود.",
                "سرباز هیچ‌وقت به عقب برنمی‌گردد و فقط ۱ خانه کج می‌زند."
            ),
            superPowerTitle = "قدرت ویژه: قهرمان شدن!",
            superPowerText = "اگر سرباز کوچولو تا آخرِ صفحه (خانه مقابل) پیش برود، می‌تواند به وزیر، رخ، فیل یا اسب تبدیل شود!",
            wrongMoveTip = "سرباز فقط مستقیم جلو می‌رود و برای زدن مهره، یک قدم کج (↗ یا ↖) می‌زند!",
            demoFen = "8/8/8/5p2/8/3p1p2/4P3/8 w - - 0 1",
            demoFocusSquare = Square.fromAlgebraic("e2")!!,
            demoTourSquares = listOf(
                Square.fromAlgebraic("e4")!!,
                Square.fromAlgebraic("f5")!!
            ),
            challengeInstruction = "سرباز کج می‌زند! مهره‌ی سیاه روی خانه f3 را بزن.",
            challengeHintText = "از e2 یک خانه به جلو و یک خانه به راست بپر روی f3!",
            challengeFen = "8/8/8/8/8/5p2/4P3/8 w - - 0 1",
            challengeStartSquare = Square.fromAlgebraic("e2")!!,
            challengeTargetSquare = Square.fromAlgebraic("f3")!!,
            challengeSuccessText = "آفرین! سرباز مستقیم راه می‌رود اما دقیقاً مثل همین حرکت، کج می‌زند!"
        ),
        PieceMovementLesson(
            pieceType = PieceType.ROOK,
            persianName = "رخ",
            englishName = "Rook",
            nickname = "برجِ مستقیم‌رو",
            shapeKind = MoveShapeKind.ROOK_PLUS,
            shapeLabel = "شکل به اضافه (+)",
            countPerPlayer = "۲ عدد",
            valueText = "۵ امتیاز",
            simpleSummary = "رخ مثل یک قطار سریع روی خط‌های صاف حرکت می‌کند: بالا، پایین، چپ و راست!",
            keyRules = listOf(
                "هر چقدر خانه باز باشد، می‌تواند مستقیم جلو، عقب یا کنار برود.",
                "حرکت کج (قطری) برای رخ ممنوع است.",
                "نمی‌تواند از روی سر مهره‌های دیگر بپرد."
            ),
            superPowerTitle = "قدرت ویژه: قلعه رفتن با شاه!",
            superPowerText = "رخ و شاه یک حرکت دوتایی مخصوص دارند که به آن «قلعه» می‌گویند و شاه را سریع به جای امن می‌برد!",
            wrongMoveTip = "رخ مثل قطار فقط صاف می‌رود (بالا، پایین، چپ، راست) و کج حرکت نمی‌کند!",
            demoFen = "8/4p3/8/8/1p2R2p/8/8/8 w - - 0 1",
            demoFocusSquare = Square.fromAlgebraic("e4")!!,
            demoTourSquares = listOf(
                Square.fromAlgebraic("e6")!!,
                Square.fromAlgebraic("b6")!!,
                Square.fromAlgebraic("b4")!!
            ),
            challengeInstruction = "با رخ روی خط مستقیم حرکت کن و ستاره روی e5 را بگیر!",
            challengeHintText = "روی همین ستون صاف برو بالا تا برسی به خانه‌ی e5.",
            challengeFen = "8/8/8/4p3/8/8/8/4R3 w - - 0 1",
            challengeStartSquare = Square.fromAlgebraic("e1")!!,
            challengeTargetSquare = Square.fromAlgebraic("e5")!!,
            challengeSuccessText = "عالی بود! رخ مثل یک موشک مستقیم در عرض‌ها و ستون‌ها حرکت می‌کند!"
        ),
        PieceMovementLesson(
            pieceType = PieceType.BISHOP,
            persianName = "فیل",
            englishName = "Bishop",
            nickname = "دونده‌ی کج‌رو",
            shapeKind = MoveShapeKind.BISHOP_CROSS,
            shapeLabel = "شکل ضربدر (×)",
            countPerPlayer = "۲ عدد",
            valueText = "۳ امتیاز",
            simpleSummary = "فیل همیشه کج (قطری) حرکت می‌کند و تا آخرِ عمرش روی همان رنگ خانه باقی می‌ماند!",
            keyRules = listOf(
                "به شکل ضربدر (×) هر چند خانه که راه باز باشد می‌رود.",
                "فیل خانه روشن فقط روی خانه‌های روشن راه می‌رود.",
                "نمی‌تواند مستقیم برود یا از روی مهره‌ای بپرد."
            ),
            superPowerTitle = "قدرت ویژه: زوجِ فیل!",
            superPowerText = "هر بازیکن یک فیل برای خانه‌های روشن و یک فیل برای خانه‌های تیره دارد؛ با هم تمام صفحه را می‌بینند!",
            wrongMoveTip = "فیل همیشه روی همان رنگ خانه می‌ماند و فقط مثل ضربدر (×) کج می‌رود!",
            demoFen = "8/1p6/6p1/8/4B3/8/2p3p1/8 w - - 0 1",
            demoFocusSquare = Square.fromAlgebraic("e4")!!,
            demoTourSquares = listOf(
                Square.fromAlgebraic("g6")!!,
                Square.fromAlgebraic("c2")!!,
                Square.fromAlgebraic("a4")!!
            ),
            challengeInstruction = "با فیل به‌صورت کج حرکت کن و ستاره‌ی g6 را بزن!",
            challengeHintText = "روی خط کج (ضربدر) از c2 تا g6 برو بالا!",
            challengeFen = "8/8/6p1/8/8/8/2B5/8 w - - 0 1",
            challengeStartSquare = Square.fromAlgebraic("c2")!!,
            challengeTargetSquare = Square.fromAlgebraic("g6")!!,
            challengeSuccessText = "هورا! دقیقاً یاد گرفتی فیل چطور مثل حرف × حرکت می‌کند!"
        ),
        PieceMovementLesson(
            pieceType = PieceType.QUEEN,
            persianName = "وزیر",
            englishName = "Queen",
            nickname = "قهرمانِ همه‌کاره",
            shapeKind = MoveShapeKind.QUEEN_STAR,
            shapeLabel = "ستاره‌ای (+ و ×)",
            countPerPlayer = "۱ عدد",
            valueText = "۹ امتیاز",
            simpleSummary = "وزیر قوی‌ترین مهره‌ی شطرنج است! هم مثل رخ مستقیم می‌رود و هم مثل فیل کج حرکت می‌کند!",
            keyRules = listOf(
                "می‌تواند به ۸ جهت (بالا، پایین، چپ، راست و ۴ طرف کج) برود.",
                "هر چقدر راه باز باشد، سریع حرکت می‌کند.",
                "نمی‌تواند مثل اسب بپرد؛ پس مراقب مهره‌های سر راه باش."
            ),
            superPowerTitle = "قدرت ویژه: ترکیب رخ و فیل!",
            superPowerText = "اگر رخ و فیل را با هم ترکیب کنی، یک وزیر می‌سازی! مواظبش باش چون از دست دادنش خیلی سخته!",
            wrongMoveTip = "وزیر هم صاف می‌رود (+) و هم کج (×)، اما مثل اسب نمی‌تواند بپرد یا L برود!",
            demoFen = "8/4p3/6p1/8/1p2Q2p/8/2p5/8 w - - 0 1",
            demoFocusSquare = Square.fromAlgebraic("e4")!!,
            demoTourSquares = listOf(
                Square.fromAlgebraic("e7")!!,
                Square.fromAlgebraic("b4")!!,
                Square.fromAlgebraic("h4")!!
            ),
            challengeInstruction = "با وزیر قدرتمند در یک حرکت کج، ستاره روی h5 را بگیر!",
            challengeHintText = "مثل یک فیل، کج از d1 حرکت کن تا به h5 برسی!",
            challengeFen = "8/8/8/7p/8/8/8/3Q4 w - - 0 1",
            challengeStartSquare = Square.fromAlgebraic("d1")!!,
            challengeTargetSquare = Square.fromAlgebraic("h5")!!,
            challengeSuccessText = "فوق‌العاده! وزیر همه‌ی جهت‌های صاف و کج را کنترل می‌کند!"
        ),
        PieceMovementLesson(
            pieceType = PieceType.KNIGHT,
            persianName = "اسب",
            englishName = "Knight",
            nickname = "سوارکارِ جهنده",
            shapeKind = MoveShapeKind.KNIGHT_L,
            shapeLabel = "شکل حرف انگلیسی L",
            countPerPlayer = "۲ عدد",
            valueText = "۳ امتیاز",
            simpleSummary = "اسب باحال‌ترین حرکت شطرنج را دارد: ۲ خانه مستقیم می‌پرد و بعد ۱ خانه به بغل می‌رود (مثل حرف L)!",
            keyRules = listOf(
                "به‌شکل L حرکت می‌کند: ۲ قدم به یک طرف + ۱ قدم به بغل.",
                "تنها مهره‌ای است که از روی سر مهره‌های دیگر می‌پرد!",
                "در هر پرش، رنگ خانه‌اش عوض می‌شود (روشن ← تیره)."
            ),
            superPowerTitle = "قدرت ویژه: پرش جادویی!",
            superPowerText = "حتی اگر دورتادور اسب پر از مهره باشد، او به راحتی از روی همه می‌پرد و به مقصد می‌رسد!",
            wrongMoveTip = "بشمار: ۲ قدم مستقیم + ۱ قدم به بغل مثل حرف L! اسب می‌تواند از روی مهره‌ها بپرد.",
            demoFen = "8/8/3p4/4P1p1/3PNP2/4P3/8/8 w - - 0 1",
            demoFocusSquare = Square.fromAlgebraic("e4")!!,
            demoTourSquares = listOf(
                Square.fromAlgebraic("f6")!!,
                Square.fromAlgebraic("d7")!!,
                Square.fromAlgebraic("c5")!!
            ),
            challengeInstruction = "از روی سربازها بپر! با حرکت L به ستاره‌ی روی f6 برس!",
            challengeHintText = "۲ خانه بالا برو و ۱ خانه به راست بپیچ تا روی f6 بپری!",
            challengeFen = "8/8/5p2/4P3/3PNP2/4P3/8/8 w - - 0 1",
            challengeStartSquare = Square.fromAlgebraic("e4")!!,
            challengeTargetSquare = Square.fromAlgebraic("f6")!!,
            challengeSuccessText = "ایول! اسب از روی همه‌ی سربازها پرید و دقیق مثل حرف L فرود آمد!"
        ),
        PieceMovementLesson(
            pieceType = PieceType.KING,
            persianName = "شاه",
            englishName = "King",
            nickname = "پادشاهِ مهم و محتاط",
            shapeKind = MoveShapeKind.KING_RING,
            shapeLabel = "۱ قدم به هر طرف",
            countPerPlayer = "۱ عدد",
            valueText = "ارزش کل بازی",
            simpleSummary = "شاه مهم‌ترین مهره‌ی بازی است! به همه‌ی جهت‌ها می‌رود اما خیلی آرام: هر بار فقط ۱ قدم!",
            keyRules = listOf(
                "می‌تواند ۱ خانه به جلو، عقب، کنار یا کج حرکت کند.",
                "هرگز نمی‌تواند به خانه‌ای برود که زیر حمله دشمن است.",
                "شاه گرفته نمی‌شود؛ وقتی هیچ راه فراری نداشته باشد، «کیش و مات» می‌شویم!"
            ),
            superPowerTitle = "قدرت ویژه: هدف اصلی شطرنج!",
            superPowerText = "اگر همه‌ی مهره‌ها را هم داشته باشی ولی شاهت مات شود، بازی تمام می‌شود. همیشه شاهت را امن نگه دار!",
            wrongMoveTip = "شاه خیلی باوقار و آرام است: هر بار فقط ۱ قدم به خانه‌ی کنارش می‌رود!",
            demoFen = "8/8/8/5p2/4K3/8/8/8 w - - 0 1",
            demoFocusSquare = Square.fromAlgebraic("e4")!!,
            demoTourSquares = listOf(
                Square.fromAlgebraic("e5")!!,
                Square.fromAlgebraic("f5")!!,
                Square.fromAlgebraic("e4")!!
            ),
            challengeInstruction = "شاه فقط یک قدم می‌رود! با یک حرکت ستاره‌ی f5 را بگیر.",
            challengeHintText = "فقط یک خانه به صورت کج به بالا و راست برو (f5)!",
            challengeFen = "8/8/8/5p2/4K3/8/8/8 w - - 0 1",
            challengeStartSquare = Square.fromAlgebraic("e4")!!,
            challengeTargetSquare = Square.fromAlgebraic("f5")!!,
            challengeSuccessText = "آفرین! حالا تمام ۶ مهره‌ی شطرنج را مثل یک قهرمان می‌شناسی!"
        )
    )

    val quizQuestions: List<PieceQuizQuestion> = listOf(
        PieceQuizQuestion(
            id = "q_knight",
            categoryLabel = "شکل حرکت",
            prompt = "کدام مهره مثل حرف L می‌پرد و از روی سر بقیه رد می‌شود؟",
            shapeKind = MoveShapeKind.KNIGHT_L,
            correctType = PieceType.KNIGHT,
            options = listOf(PieceType.KNIGHT, PieceType.BISHOP, PieceType.ROOK, PieceType.PAWN),
            explanation = "اسب تنها مهره‌ای است که از روی بقیه می‌پرد و حرکتش شبیه حرف L است!"
        ),
        PieceQuizQuestion(
            id = "q_rook",
            categoryLabel = "شکل حرکت",
            prompt = "این شکل به اضافه (+) حرکت کدام مهره است؟",
            shapeKind = MoveShapeKind.ROOK_PLUS,
            correctType = PieceType.ROOK,
            options = listOf(PieceType.QUEEN, PieceType.ROOK, PieceType.KING, PieceType.BISHOP),
            explanation = "رخ مثل قطار مستقیم بالا، پایین، چپ و راست می‌رود یعنی شکل (+)!"
        ),
        PieceQuizQuestion(
            id = "q_bishop",
            categoryLabel = "شکل حرکت",
            prompt = "کدام مهره همیشه کج (×) حرکت می‌کند و رنگ خانه‌اش عوض نمی‌شود؟",
            shapeKind = MoveShapeKind.BISHOP_CROSS,
            correctType = PieceType.BISHOP,
            options = listOf(PieceType.PAWN, PieceType.KNIGHT, PieceType.BISHOP, PieceType.ROOK),
            explanation = "فیل همیشه به‌صورت ضربدر (×) حرکت می‌کند و تا آخر بازی روی همان رنگ می‌ماند!"
        ),
        PieceQuizQuestion(
            id = "q_board_pawn_capture",
            categoryLabel = "روی صفحه",
            prompt = "در این تصویر، کدام مهره می‌تواند با یک قدم کج، سرباز سیاه را بزند؟",
            boardFen = "8/8/8/8/8/5p2/4P3/8 w - - 0 1",
            focusSquare = Square.fromAlgebraic("e2")!!,
            correctType = PieceType.PAWN,
            options = listOf(PieceType.PAWN, PieceType.ROOK, PieceType.KNIGHT, PieceType.KING),
            explanation = "سرباز همیشه مستقیم می‌رود ولی دقیقاً مثل این تصویر یک خانه کج مهره می‌زند!"
        ),
        PieceQuizQuestion(
            id = "q_queen",
            categoryLabel = "شکل حرکت",
            prompt = "این مهره‌ی ستاره‌ای هم مثل رخ می‌رود (+) و هم مثل فیل (×). اسمش چیست؟",
            shapeKind = MoveShapeKind.QUEEN_STAR,
            correctType = PieceType.QUEEN,
            options = listOf(PieceType.KING, PieceType.ROOK, PieceType.QUEEN, PieceType.BISHOP),
            explanation = "وزیر قوی‌ترین مهره‌ی صفحه است و قدرت رخ و فیل را با هم دارد!"
        ),
        PieceQuizQuestion(
            id = "q_castling_rule",
            categoryLabel = "قوانین ویژه",
            prompt = "در کدام حرکت شگفت‌انگیز، شاه و رخ همزمان جابجا می‌شوند؟",
            textOptions = listOf("قلعه کردن", "پات شدن", "ترفیع سرباز", "کیش ساده"),
            correctTextIndex = 0,
            explanation = "در قلعه کردن، شاه ۲ خانه به سمت رخ می‌رود و رخ از روی او می‌پرد!"
        ),
        PieceQuizQuestion(
            id = "q_king",
            categoryLabel = "شکل حرکت",
            prompt = "مهم‌ترین مهره بازی که هر بار فقط ۱ قدم به هر طرف می‌رود کدام است؟",
            shapeKind = MoveShapeKind.KING_RING,
            correctType = PieceType.KING,
            options = listOf(PieceType.QUEEN, PieceType.KING, PieceType.PAWN, PieceType.ROOK),
            explanation = "شاه فقط یک خانه در هر جهت حرکت می‌کند و اگر کیش و مات شود بازی تمام می‌شود!"
        ),
        PieceQuizQuestion(
            id = "q_queen_value",
            categoryLabel = "امتیاز و چیدمان",
            prompt = "قوی‌ترین مهره‌ی شطرنج (وزیر) چند امتیاز ارزش دارد؟",
            textOptions = listOf("۵ امتیاز", "۹ امتیاز", "۳ امتیاز", "۱ امتیاز"),
            correctTextIndex = 1,
            explanation = "وزیر ۹ امتیاز دارد؛ تقریباً به اندازه یک رخ و دو مهره یا ۲ رخ!"
        ),
        PieceQuizQuestion(
            id = "q_board_checkmate",
            categoryLabel = "قوانین ویژه",
            prompt = "رخ سفید به ردیف آخر (a8) رفته است. چه اتفاقی افتاده؟",
            boardFen = "R5k1/5ppp/8/8/8/8/5PPP/6K1 b - - 0 1",
            focusSquare = Square.fromAlgebraic("g8")!!,
            textOptions = listOf("پات (مساوی)", "کیش و مات!", "قلعه کردن", "هیچ خطری نیست"),
            correctTextIndex = 1,
            explanation = "شاه سیاه پشت سربازهای خودش گیر افتاده و زیر حمله است: این کیش و مات است!"
        ),
        PieceQuizQuestion(
            id = "q_pawn_promotion",
            categoryLabel = "قوانین ویژه",
            prompt = "اگر سرباز کوچولو تا ردیف آخرِ صفحه (ردیف ۸) جلو برود چه می‌شود؟",
            textOptions = listOf("از صفحه خارج می‌شود", "برمی‌گردد خانه اول", "به وزیر، رخ، فیل یا اسب تبدیل می‌شود", "بازی مساوی می‌شود"),
            correctTextIndex = 2,
            explanation = "به این اتفاق «ترفیع سرباز» می‌گویند و بیشتر بازیکنان وزیر را انتخاب می‌کنند!"
        ),
        PieceQuizQuestion(
            id = "q_stalemate_rule",
            categoryLabel = "قوانین ویژه",
            prompt = "اگر شاه حریف کیش نباشد اما هیچ حرکت قانونی نداشته باشد، نتیجه چیست؟",
            textOptions = listOf("برد سفید", "پات و مساوی", "برد سیاه", "یک حرکت اضافه"),
            correctTextIndex = 1,
            explanation = "در حالت پات چون شاه زیر حمله نیست اما راهی ندارد، بازی مساوی می‌شود!"
        ),
        PieceQuizQuestion(
            id = "q_board_setup_rook",
            categoryLabel = "امتیاز و چیدمان",
            prompt = "در چیدمان شروع بازی، کدام مهره‌ها در ۴ گوشه‌ی صفحه شطرنج می‌نشینند؟",
            correctType = PieceType.ROOK,
            options = listOf(PieceType.BISHOP, PieceType.KNIGHT, PieceType.ROOK, PieceType.QUEEN),
            explanation = "دو رخ همیشه در گوشه‌های صفحه می‌نشینند، بعد اسب‌ها و بعد فیل‌ها!"
        ),
        PieceQuizQuestion(
            id = "q_knight_color",
            categoryLabel = "روی صفحه",
            prompt = "هر بار که اسب از روی صفحه می‌پرد، رنگ خانه‌اش چطور عوض می‌شود؟",
            boardFen = "8/8/8/4P3/3PNP2/4P3/8/8 w - - 0 1",
            focusSquare = Square.fromAlgebraic("e4")!!,
            textOptions = listOf("همیشه همان رنگ می‌ماند", "از روشن به تیره یا برعکس عوض می‌شود", "فقط روی خانه‌های سفید می‌پرد", "فقط روی خانه‌های سیاه می‌پرد"),
            correctTextIndex = 1,
            explanation = "اسب همیشه از خانه روشن به تیره و از خانه تیره به روشن می‌پرد!"
        ),
        PieceQuizQuestion(
            id = "q_check_solutions",
            categoryLabel = "قوانین ویژه",
            prompt = "وقتی شاه تو کیش می‌شود، کدام گزینه یکی از راه‌های درست نجات است؟",
            textOptions = listOf("یک سرباز در گوشه‌ی دیگر حرکت بدهم", "شاه را به یک خانه‌ی امن ببرم", "دوبار حرکت کنم", "چشمم را ببندم!"),
            correctTextIndex = 1,
            explanation = "برای فرار از کیش ۳ راه داری: فرار شاه، سپر گذاشتن یا زدن مهره‌ی مهاجم!"
        )
    )

    fun guideFor(type: PieceType): PieceMovementLesson =
        allPieces.first { it.pieceType == type }
}
