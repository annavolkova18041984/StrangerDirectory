package com.example.strangerdirectory

data class QuizQuestion(
    val question: String,
    val options: List<String>,
    val correctOptionIndex: Int,
    val explanation: String
)

data class HawkinsLocation(
    val id: String,
    val name: String,
    val description: String,
    val entityIds: List<Int>,
    val xNorm: Float = 0.5f,
    val yNorm: Float = 0.5f,
    val emoji: String = "📍",
    val category: String = "Город",
    val dangerStars: Int = 3,
    val accentColor: Long = 0xFFE50914,
    val upsideDownTitle: String = "",
    val labelOnTop: Boolean = false
)

object DataRepository {

    // ==========================================
    // ЛОКАЦИИ ХОУКИНСА
    // ==========================================
    val locations = listOf(
        HawkinsLocation(
            id = "lab",
            name = "Национальная лаборатория",
            description = "Место, где всё началось. Здесь ставили эксперименты над Оди и открыли Врата в Изнанку.",
            entityIds = listOf(1, 22, 23, 103, 101),
            xNorm = 0.2556f,
            yNorm = 0.4285f,
            emoji = "🔬",
            category = "Секретно",
            dangerStars = 5,
            accentColor = 0xFFFF1744,
            upsideDownTitle = "ЭПИЦЕНТР: ВРАТА В ИЗНАНКУ"
        ),
        HawkinsLocation(
            id = "starcourt",
            name = "ТЦ «Старкорт»",
            description = "Яркий фасад 80-х, под которым скрывалась секретная советская база и тело Истязателя Разума.",
            entityIds = listOf(8, 11, 7, 2, 6, 111, 26),
            xNorm = 0.7444f,
            yNorm = 0.5389f,
            emoji = "🏬",
            category = "Город",
            dangerStars = 4,
            accentColor = 0xFFFF5252,
            upsideDownTitle = "ГНЕЗДО ИСТЯЗАТЕЛЯ РАЗУМА"
        ),
        HawkinsLocation(
            id = "wheelers",
            name = "Дом Уиллеров",
            description = "Штаб-квартира Майка и его друзей. Подвал, где проходили главные кампании D&D и пряталась Оди.",
            entityIds = listOf(2, 9, 28, 29, 30, 1),
            xNorm = 0.3673f,
            yNorm = 0.2573f,
            emoji = "🏠",
            category = "База героев",
            dangerStars = 2,
            accentColor = 0xFF00E5FF,
            upsideDownTitle = "ШТАБ МАЙКА (ПОДВАЛ D&D)",
            labelOnTop = true
        ),
        HawkinsLocation(
            id = "school",
            name = "Школа Хоукинса",
            description = "Обычная школа днем, эпицентр битвы с Демогоргоном ночью и база Клуба Адского Пламени.",
            entityIds = listOf(2, 3, 4, 5, 6, 12, 15, 32),
            xNorm = 0.7165f,
            yNorm = 0.3457f,
            emoji = "🏫",
            category = "Город",
            dangerStars = 3,
            accentColor = 0xFFFFB300,
            upsideDownTitle = "СПОРТЗАЛ И БАЗА HELLFIRE",
            labelOnTop = true
        ),
        HawkinsLocation(
            id = "creel_house",
            name = "Дом Крилов",
            description = "Проклятый заброшенный особняк. Логово Векны в Изнанке с зловещими напольными часами.",
            entityIds = listOf(103, 6, 12, 14, 45, 9),
            xNorm = 0.5489f,
            yNorm = 0.5500f,
            emoji = "🕰️",
            category = "Аномалия",
            dangerStars = 5,
            accentColor = 0xFFD500F9,
            upsideDownTitle = "ЛОГОВО ВЕКНЫ (ЧЕРДАК КРИЛОВ)"
        ),
        HawkinsLocation(
            id = "hoppers_cabin",
            name = "Хижина Хоппера",
            description = "Убежище в глухом лесу, окруженное растяжками с сигнализацией. Здесь шериф прятал Оди от властей.",
            entityIds = listOf(1, 18, 19),
            xNorm = 0.1578f,
            yNorm = 0.5224f,
            emoji = "🌲",
            category = "База героев",
            dangerStars = 2,
            accentColor = 0xFF00E676,
            upsideDownTitle = "ЛЕСНОЕ УБЕЖИЩЕ ШЕРИФА"
        ),
        HawkinsLocation(
            id = "junkyard",
            name = "Свалка машин",
            description = "Кладбище брошенных авто и ржавый автобус, где Стив с битой держал оборону от демопсов.",
            entityIds = listOf(8, 4, 5, 6, 104, 108),
            xNorm = 0.4930f,
            yNorm = 0.5500f,
            emoji = "🚌",
            category = "Город",
            dangerStars = 4,
            accentColor = 0xFFFF9100,
            upsideDownTitle = "ОБОРОНА СТИВА В АВТОБУСЕ",
            labelOnTop = true
        ),
        HawkinsLocation(
            id = "cemetery",
            name = "Кладбище Хоукинса",
            description = "Место упокоения Билли, где Макс спаслась от смертельных чар Векны под звуки кассетного плеера.",
            entityIds = listOf(6, 13, 103, 18),
            xNorm = 0.8450f,
            yNorm = 0.4750f,
            emoji = "⚰️",
            category = "Аномалия",
            dangerStars = 4,
            accentColor = 0xFFAB47BC,
            upsideDownTitle = "СПАСЕНИЕ МАКС (RUNNING UP THAT HILL)"
        ),
        HawkinsLocation(
            id = "cerebro",
            name = "Холм «Церебро»",
            description = "Самая высокая точка округа. Радиомачта Дастина для связи со Сьюзи и перехвата секретных кодов.",
            entityIds = listOf(4, 27, 2, 3, 5),
            xNorm = 0.5559f,
            yNorm = 0.2794f,
            emoji = "📡",
            category = "База героев",
            dangerStars = 2,
            accentColor = 0xFF40C4FF,
            upsideDownTitle = "РАДИОМАЧТА ВЕЗЕРТОП",
            labelOnTop = true
        ),
        HawkinsLocation(
            id = "family_video",
            name = "Family Video",
            description = "Штаб расследований 1986 года. Стив и Робин за стойкой, перематывающие пленки и ищущие зацепки.",
            entityIds = listOf(8, 11, 9, 46),
            xNorm = 0.6885f,
            yNorm = 0.4230f,
            emoji = "📼",
            category = "Город",
            dangerStars = 1,
            accentColor = 0xFFFFD600,
            upsideDownTitle = "ВИДЕОПРОКАТ СТИВА И РОБИН"
        ),
        HawkinsLocation(
            id = "kamchatka",
            name = "Тюрьма Камчатки",
            description = "Секретный советский форпост в снегах, где держали Хоппера и проводили гладиаторские бои с монстром.",
            entityIds = listOf(18, 24, 25, 101),
            xNorm = 0.7723f,
            yNorm = 0.2297f,
            emoji = "❄️",
            category = "Секретно",
            dangerStars = 5,
            accentColor = 0xFF80D8FF,
            upsideDownTitle = "ГУЛАГ СССР: АРЕНА ДЕМОГОРГОНА"
        )
    )

    // ==========================================
    // ВИКТОРИНА (КВИЗ - 15 ВОПРОСОВ)
    // ==========================================
    val quizQuestions = listOf(
        QuizQuestion(
            "Как называется параллельное измерение, где обитают монстры?",
            listOf("Изнанка (The Upside Down)", "Пустота", "Черная дыра", "Бездна"),
            0,
            "Именно так мальчики окрестили мрачное измерение в честь концепции из Dungeons & Dragons."
        ),
        QuizQuestion(
            "Какая любимая еда у Одиннадцатой (Оди)?",
            listOf("Пицца", "Бургеры", "Вафли Eggo", "Шоколад"),
            2,
            "Оди обожает замороженные вафли Eggo с самого первого сезона, когда сбежала из лаборатории."
        ),
        QuizQuestion(
            "Как Дастин назвал своего питомца-демопса?",
            listOf("Рекс", "Дарт (Д'Артаньян)", "Демо", "Клыкастик"),
            1,
            "Дастин назвал его в честь персонажа из книги «Три мушкетера» и кормил батончиками."
        ),
        QuizQuestion(
            "Какую песню слушала Макс, чтобы спастись от Векны?",
            listOf("Should I Stay or Should I Go", "Thriller", "Master of Puppets", "Running Up That Hill"),
            3,
            "Хит Кейт Буш «Running Up That Hill» открыл для Макс путь к спасению из иллюзии Векны."
        ),
        QuizQuestion(
            "Где работал Стив Харрингтон вместе с Робин в 3-м сезоне?",
            listOf("В видеопрокате Family Video", "В магазине мороженого Scoops Ahoy", "В пиццерии Surfer Boy Pizza", "В кинотеатре"),
            1,
            "Стив и Робин носили матросскую форму в Scoops Ahoy в торговом центре Starcourt."
        ),
        QuizQuestion(
            "Какую композицию исполнил Эдди Мансон на крыше трейлера в Изнанке?",
            listOf("The Final Countdown", "Master of Puppets", "Smoke on the Water", "Sweet Child O' Mine"),
            1,
            "Эдди сыграл легендарное соло Metallica «Master of Puppets», отвлекая стаю демолетучих мышей."
        ),
        QuizQuestion(
            "Какое оружие стало визитной карточкой Стива Харрингтона?",
            listOf("Дробовик шерифа", "Бейсбольная бита с гвоздями", "Рогатка Лукаса", "Огнемет"),
            1,
            "Бейсбольная бита, утыканная гвоздями, не раз спасала команду от Демогоргона и демопсов."
        ),
        QuizQuestion(
            "Как называется клуб любителей D&D под руководством Эдди Мансона?",
            listOf("Клуб Адского Пламени (Hellfire Club)", "Орден Феникса", "Рыцари Хоукинса", "Подземелье Дракона"),
            0,
            "Hellfire Club — клуб старшеклассников, в который вступили Майк, Дастин и Лукас."
        ),
        QuizQuestion(
            "Какое физическое число потребовала Сьюзи в обмен на код от сейфа?",
            listOf("Число Пи", "Скорость света", "Постоянная Планка", "Число Авогадро"),
            2,
            "Сьюзи знала постоянную Планка (6.62607004), необходимую для открытия советского бункера."
        ),
        QuizQuestion(
            "Какой предмет в реальном мире предвещает ментальное нападение Векны?",
            listOf("Мигающая лампочка", "Старинные напольные часы", "Телефонный звонок", "Снегопад"),
            1,
            "Жертвы Векны слышат бой и видят старинные напольные дедушкины часы семьи Крил."
        ),
        QuizQuestion(
            "Какой напиток со вкусом вишни обожал советский ученый Алексей?",
            listOf("Кока-кола", "Вишневый Slurpee (Слаш)", "Доктор Пеппер", "Лимонад"),
            1,
            "Алексей отказался сотрудничать, пока Хоппер не достал ему правильный вишневый слаш."
        ),
        QuizQuestion(
            "Что физически чувствует Уилл Байерс, когда рядом находится Истязатель Разума?",
            listOf("Звон в ушах", "Озноб и мурашки на затылке", "Потерю сознания", "Жар в ладонях"),
            1,
            "После плена в Изнанке Уилл чувствует леденящий холод на шее при приближении зла."
        ),
        QuizQuestion(
            "Как звали кота семьи Хендерсон, ставшего первой жертвой Дарта?",
            listOf("Мьюз (Mews)", "Барсик", "Снежок", "Люцифер"),
            0,
            "Кот Мьюз погиб, когда Дарт вырос до третьей стадии и показал свою хищную природу."
        ),
        QuizQuestion(
            "Как звали отца Генри Крила (Векны), выжившего после трагедии 1959 года?",
            listOf("Мартин Крил", "Виктор Крил", "Сэм Крил", "Эдвард Крил"),
            1,
            "Виктора Крила ошибочно обвинили в убийстве семьи и поместили в психиатрическую клинику Пеннхёрст."
        ),
        QuizQuestion(
            "С помощью чего Джойс Байерс впервые наладила контакт с Уиллом в 1-м сезоне?",
            listOf("Рации", "Рождественских гирлянд и букв на стене", "Магнитофона", "Зеркала"),
            1,
            "Джойс нарисовала алфавит на обоях и развесила лампочки, через которые Уилл передавал послания."
        )
    )

    // ==========================================
    // МОНСТРЫ И СУЩНОСТИ ИЗНАНКИ
    // ==========================================
    val monsters = listOf(
        StrangerEntity(
            id = 101, name = "Демогоргон", role = "Хищник Изнанки", isMonster = true,
            description = "Двуногий гуманоидный сверххищник Изнанки. Имеет безликую голову-цветок с рядами острых зубов. Обладает нечеловеческой силой, чует кровь сквозь измерения и способен пробивать бреши между мирами.",
            imageRes = R.drawable.monster_101,
            imageUrl = "https://images.ctfassets.net/4n1xkczxntm7/5v9E2qI5YxZ29VnFfA1q8W/2a5df60e1e07b8a13a8fc647f2e1a3bc/Demogorgon.jpg",
            audioResId = null, gender = "Монстр"
        ),
        StrangerEntity(
            id = 102, name = "Истязатель Разума", role = "Теневой властелин", isMonster = true,
            description = "Древний теневой властелин Изнанки. Разум Улья, контролирующий всех монстров темного измерения. Способен подчинять волю людей и создавать гигантское тело из биомассы обращенных.",
            imageRes = R.drawable.monster_102,
            imageUrl = "https://static.wikia.nocookie.net/strangerthings8712/images/4/4e/Mind_Flayer_S3.png",
            audioResId = null, gender = "Монстр"
        ),
        StrangerEntity(
            id = 103, name = "Векна (001 / Генри Крил)", role = "Создатель Изнанки", isMonster = true,
            description = "Генри Крил — Объект 001. Первый и самый опасный пациент доктора Бреннера. Изгнанный Одиннадцатой в Изнанку, он стал генералом темных сил, питающимся страхами и чувством вины своих жертв.",
            imageRes = R.drawable.monster_103,
            imageUrl = "https://static.wikia.nocookie.net/strangerthings8712/images/8/86/Vecna_Profile.png",
            audioResId = null, gender = "Монстр"
        ),
        StrangerEntity(104, "Демопсы", "Молодые особи", true, description = "Четвероногие Демогоргоны на 5-й стадии развития. Охотятся слаженными стаями под телепатическим контролем Разума Улья. Уязвимы к огню и яркому солнечному свету.", imageRes = R.drawable.monster_104, audioResId = null, gender = "Монстр"),
        StrangerEntity(105, "Демолетучие мыши", "Стражи Векны", true, description = "Крылатые твари Изнанки с острыми как бритва зубами и удушающими хвостами. Патрулируют небеса вокруг логова Векны и атакуют роем.", imageRes = R.drawable.monster_105, audioResId = null, gender = "Монстр"),
        StrangerEntity(106, "Монстр-паук", "Слияние плоти", true, description = "Колоссальное физическое воплощение Истязателя Разума в 3-м сезоне, собранное из растворенной биомассы десятков жителей Хоукинса.", imageRes = R.drawable.monster_106, audioResId = null, gender = "Монстр"),
        StrangerEntity(107, "Больничный монстр", "Слияние Тома и Брюса", true, description = "Уродливое порождение Истязателя Разума, возникшее в коридорах больницы Хоукинса в результате слияния тел двух одержимых журналистов.", imageRes = R.drawable.monster_107, audioResId = null, gender = "Монстр"),
        StrangerEntity(108, "Дарт (Д’Артаньян)", "Питомец Дастина", true, description = "Демопес-подросток, которого Дастин приютил в мусорном баке. Благодаря заботе и шоколадным батончикам «Три Мушкетера» узнал Дастина в туннелях и пропустил детей.", imageRes = R.drawable.monster_108, audioResId = null, gender = "Монстр"),
        StrangerEntity(109, "Лозы Изнанки", "Живые тентакли", true, description = "Живая сосудистая сеть Изнанки, опутавшая альтернативный Хоукинс. Чувствительна к прикосновениям и немедленно передает сигнал тревоги хозяину измерения.", imageRes = R.drawable.monster_109, audioResId = null, gender = "Монстр"),
        StrangerEntity(110, "Обращенные (The Flayed)", "Контролируемые люди", true, description = "Жители Хоукинса, поглотившие химикаты и частицы Истязателя Разума. Лишены собственной воли и слепо выполняют волю монстра.", imageRes = R.drawable.monster_110, audioResId = null, gender = "Монстр"),
        StrangerEntity(111, "Теневой Монстр", "Форма из частиц", true, description = "Изначальный вихревой силуэт Истязателя Разума над Хоукинсом в 1984 году, состоящий из черной пыли, бурь и красных молний.", imageRes = R.drawable.monster_111, audioResId = null, gender = "Монстр")
    )

    // ==========================================
    // ПЕРСОНАЖИ
    // ==========================================
    val characters = listOf(
        // Девушки и женщины
        StrangerEntity(1, "Одиннадцатая (Оди)", "Объект 011", false, description = "Главная героиня, сбежавшая из секретной лаборатории. Обладает мощным телекинезом, телепатией и способностью путешествовать в ментальную Пустоту. Приемная дочь Джима Хоппера.", imageRes = R.drawable.char_1, audioResId = null, gender = "Женщина"),
        StrangerEntity(6, "Макс Мейфилд", "Безумная Макс (Зумер)", false, description = "Бесстрашная бунтарка на скейтборде и мастер аркадной игры Dig Dug. Пережила тяжелейшую психологическую травму из-за гибели Билли и проявила нечеловеческую силу воли в битве с Векной.", imageRes = R.drawable.char_6, audioResId = null, gender = "Женщина"),
        StrangerEntity(7, "Эрика Синклер", "Младшая сестра Лукаса", false, description = "Остроумная, предприимчивая и дерзкая девчонка. Помогла проникнуть в вентиляцию Старкорта за бесплатное мороженое на всю жизнь, а позже стала ключевым стратегом Клуба Адского Пламени.", imageRes = R.drawable.char_7, audioResId = null, gender = "Женщина"),
        StrangerEntity(9, "Нэнси Уиллер", "Журналистка / Стрелок", false, description = "Старшая сестра Майка. Блестящая журналистка с обостренным чувством справедливости и хладнокровный стрелок из любого огнестрельного оружия.", imageRes = R.drawable.char_9, audioResId = null, gender = "Женщина"),
        StrangerEntity(11, "Робин Бакли", "Коллега Стива / Лингвист", false, description = "Сотрудница Scoops Ahoy и Family Video. Полиглот, в совершенстве расшифровавшая радиоперехват советских военных. Верная и преданная подруга Стива.", imageRes = R.drawable.char_11, audioResId = null, gender = "Женщина"),
        StrangerEntity(14, "Крисси Каннингем", "Чирлидерша", false, description = "Капитан группы поддержки школы Хоукинса. Добрая и ранимая девушка, ставшая первой трагической жертвой проклятия Векны.", imageRes = R.drawable.char_14, audioResId = null, gender = "Женщина"),
        StrangerEntity(17, "Барбара (Барб) Холланд", "Лучшая подруга Нэнси", false, description = "Преданная подруга Нэнси, чье загадочное исчезновение у бассейна Стива положило начало разоблачению тайн лаборатории.", imageRes = R.drawable.char_17, audioResId = null, gender = "Женщина"),
        StrangerEntity(19, "Джойс Байерс", "Мать Уилла и Джонатана", false, description = "Невероятно любящая мать, никогда не сдающаяся перед лицом опасности. Догадалась использовать гирлянды для связи с сыном в Изнанке и спасла Хоппера из сибирского плена.", imageRes = R.drawable.char_19, audioResId = null, gender = "Женщина"),
        StrangerEntity(27, "Сьюзи", "Девушка Дастина (Хакер)", false, description = "Гениальная подруга Дастина из мормонской семьи в Солт-Лейк-Сити. Первоклассный радиолюбитель и компьютерный хакер, помнящая константу Планка наизусть.", imageRes = R.drawable.char_27, audioResId = null, gender = "Женщина"),
        StrangerEntity(28, "Карен Уиллер", "Мать Майка и Нэнси", false, description = "Заботливая мать семейства Уиллеров, готовая защищать своих детей в критический момент.", imageRes = R.drawable.char_28, audioResId = null, gender = "Женщина"),
        StrangerEntity(30, "Холли Уиллер", "Младшая сестра Майка", false, description = "Младшая дочь Уиллеров, которая в детстве первой заметила шевеление стен в доме Байерсов.", imageRes = R.drawable.char_30, audioResId = null, gender = "Женщина"),
        StrangerEntity(35, "Флоренс", "Секретарь в участке", false, description = "Бессменный диспетчер и секретарь полицейского участка Хоукинса, поддерживающая порядок среди офицеров.", imageRes = R.drawable.char_35, audioResId = null, gender = "Женщина"),
        StrangerEntity(36, "Кали Прасад (Восьмая)", "Объект 008", false, description = "«Сестра» Одиннадцатой из лаборатории Хоукинса. Способна проецировать мощные ментальные иллюзии в сознание окружающих людей.", imageRes = R.drawable.char_36, audioResId = null, gender = "Женщина"),
        StrangerEntity(37, "Терри Айвз", "Биологическая мать Оди", false, description = "Участница секретных правительственных экспериментов «МК-Ультра» под руководством доктора Бреннера. Находится в кататоническом состоянии.", imageRes = R.drawable.char_37, audioResId = null, gender = "Женщина"),
        StrangerEntity(38, "Бекки Айвз", "Тетя Оди", false, description = "Сестра Терри Айвз, заботящаяся о ней и раскрывшая правду о рождении Джейн (Одиннадцатой).", imageRes = R.drawable.char_38, audioResId = null, gender = "Женщина"),
        StrangerEntity(41, "Кэрол Перкинс", "Подруга Томми", false, description = "Школьная сплетница и задира из старой компании Стива Харрингтона.", imageRes = R.drawable.char_41, audioResId = null, gender = "Женщина"),
        StrangerEntity(46, "Вики", "Девушка из оркестра", false, description = "Участница школьного оркестра, играющая на кларнете, к которой Робин испытывает романтические чувства.", imageRes = R.drawable.char_46, audioResId = null, gender = "Женщина"),
        StrangerEntity(47, "Анжела", "Задира из Калифорнии", false, description = "Школьная хулиганка из школы Ленора-Хиллз, издевавшаяся над Оди на роллердроме.", imageRes = R.drawable.char_47, audioResId = null, gender = "Женщина"),
        StrangerEntity(48, "Хизер Холлоуэй", "Спасательница в бассейне", false, description = "Коллега Билли в общественном бассейне Хоукинса, ставшая одной из первых жертв Истязателя Разума.", imageRes = R.drawable.char_48, audioResId = null, gender = "Женщина"),

        // Мужчины
        StrangerEntity(2, "Майк Уиллер", "Лидер группы (Паладин)", false, description = "Паладин и сердце команды. Именно Майк дал приют беглой Одиннадцатой, дал ей имя и стал для нее главной опорой в нашем мире.", imageRes = R.drawable.char_2, audioResId = null),
        StrangerEntity(3, "Уилл Байерс", "Связанный с Изнанкой (Клерик)", false, description = "Клерик. Мальчик, переживший недельное выживание в Изнанке в 1983 году. Сохранил невидимую сенсорную связь с коллективным разумом темного измерения.", imageRes = R.drawable.char_3, audioResId = null),
        StrangerEntity(4, "Дастин Хендерсон", "Мозг группы (Бард)", false, description = "Бард и научный гений компании. Инженер, построивший Cerebro, знаток D&D и дипломат, приручивший детеныша демопса шоколадом.", imageRes = R.drawable.char_4, audioResId = null),
        StrangerEntity(5, "Лукас Синклер", "Рейнджер", false, description = "Рейнджер с метким глазом и рогаткой. Уравновешенный и верный друг, ставший защитником Макс в самые темные дни ее жизни.", imageRes = R.drawable.char_5, audioResId = null),
        StrangerEntity(8, "Стив Харрингтон", "Нянька / Бывший король школы", false, description = "Любимец публики и лучшая «нянька» Хоукинса. Всегда готов защитить детей с верной шипованной битой в руках.", imageRes = R.drawable.char_8, audioResId = null),
        StrangerEntity(10, "Джонатан Байерс", "Фотограф / Брат Уилла", false, description = "Старший брат Уилла. Талантливый фотограф, меломан и верный защитник своей семьи, готовый на все ради матери и брата.", imageRes = R.drawable.char_10, audioResId = null),
        StrangerEntity(12, "Эдди Мансон", "Лидер Клуба Адского Пламени", false, description = "Гитарист группы Corroded Coffin и мастер D&D. Ложно обвиненный в убийствах Векны, он погиб смертью героя, дав друзьям шанс победить зло.", imageRes = R.drawable.char_12, audioResId = null),
        StrangerEntity(13, "Билли Харгроув", "Сводный брат Макс", false, description = "Агрессивный бунтарь на Chevrolet Camaro. Оказавшись под контролем Истязателя Разума, в финальный миг пожертвовал собой, чтобы спасти Оди и сестру.", imageRes = R.drawable.char_13, audioResId = null),
        StrangerEntity(15, "Джейсон Карвер", "Капитан баскетбольной команды", false, description = "Капитан «Тайгерс». После гибели Крисси потерял рассудок от горя и поднял город на охоту на ведьм против Клуба Адского Пламени.", imageRes = R.drawable.char_15, audioResId = null),
        StrangerEntity(16, "Аргайл", "Доставщик пиццы Surfer Boy", false, description = "Калифорнийский друг Джонатана. Жизнерадостный водитель фургона пиццерии, спасший друзей от федеральных агентов.", imageRes = R.drawable.char_16, audioResId = null),
        StrangerEntity(18, "Джим Хоппер", "Шериф Хоукинса", false, description = "Шериф Хоукинса и приемный отец Оди. Прошел через войну во Вьетнаме, советский концлагерь на Камчатке и бой с Демогоргоном с мечом в руках.", imageRes = R.drawable.char_18, audioResId = null),
        StrangerEntity(20, "Мюррей Бауман", "Частный детектив", false, description = "Бывший журналист, помешанный на теориях заговора. В совершенстве владеет русским языком и черным поясом по карате.", imageRes = R.drawable.char_20, audioResId = null),
        StrangerEntity(21, "Боб Ньюби", "Менеджер RadioShack", false, description = "«Боб-супергерой». Добрейший возлюбленный Джойс, специалист по бейсику, пожертвовавший жизнью ради спасения остальных в лаборатории.", imageRes = R.drawable.char_21, audioResId = null),
        StrangerEntity(22, "Мартин Бреннер", "Доктор / «Папа»", false, description = "Главный ученый лаборатории Хоукинса и проекта «МК-Ультра». Человек, открывший врата в Изнанку ценой жизней детей-подопытных.", imageRes = R.drawable.char_22, audioResId = null),
        StrangerEntity(23, "Сэм Оуэнс", "Доктор Министерства энергетики", false, description = "Преемник Бреннера, искренне пытавшийся исправить ошибки предшественника и спасти жизнь Одиннадцатой.", imageRes = R.drawable.char_23, audioResId = null),
        StrangerEntity(24, "Дмитрий (Энзо) Антонов", "Охранник на Камчатке", false, description = "Советский тюремщик, согласившийся за взятку помочь Хопперу сбежать из тюрьмы, ставший его верным боевым товарищем.", imageRes = R.drawable.char_24, audioResId = null),
        StrangerEntity(25, "Юрий Исмаилов", "Контрабандист", false, description = "Эксцентричный советский пилот и контрабандист арахисовой пасты, летающий на вертолете «Катюша».", imageRes = R.drawable.char_25, audioResId = null),
        StrangerEntity(26, "Алексей Смирнов", "Ученый (Любитель Slurpee)", false, description = "Советский ученый-физик, строивший портальную установку «Ключ» под Старкортом. Полюбил американский вишневый слаш и ярмарку.", imageRes = R.drawable.char_26, audioResId = null),
        StrangerEntity(29, "Тед Уиллер", "Отец Майка", false, description = "Флегматичный глава семьи Уиллеров, мечтающий лишь спокойно вздремнуть в своем любимом кресле.", imageRes = R.drawable.char_29, audioResId = null),
        StrangerEntity(31, "Мэр Клайн", "Мэр города Хоукинс", false, description = "Коррумпированный мэр города, продавший земли торгового центра Starcourt советским агентам.", imageRes = R.drawable.char_31, audioResId = null),
        StrangerEntity(32, "Скотт Кларк", "Учитель естествознания", false, description = "Любимый учитель ребят, умеющий объяснить принципы межпространственных путешествий на примере блохи и акробата.", imageRes = R.drawable.char_32, audioResId = null),
        StrangerEntity(33, "Офицер Пауэлл", "Полицейский", false, description = "Напарник Каллахана, ставший шерифом Хоукинса после исчезновения Джима Хоппера.", imageRes = R.drawable.char_33, audioResId = null),
        StrangerEntity(34, "Офицер Каллахан", "Полицейский", false, description = "Не самый сообразительный помощник шерифа, часто попадающий в комичные ситуации.", imageRes = R.drawable.char_34, audioResId = null),
        StrangerEntity(39, "Лонни Байерс", "Бывший муж Джойс", false, description = "Эгоистичный отец Уилла и Джонатана, пытавшийся нажиться на страховке после исчезновения сына.", imageRes = R.drawable.char_39, audioResId = null),
        StrangerEntity(40, "Томми Хэган", "Бывший друг Стива", false, description = "Высокомерный школьный хулиган, отвернувшийся от Стива после его исправления.", imageRes = R.drawable.char_40, audioResId = null),
        StrangerEntity(42, "Трой Уолш", "Школьный хулиган", false, description = "Школьный обидчик Дастина и Майка, которого Оди проучила телекинезом у обрыва карьера.", imageRes = R.drawable.char_42, audioResId = null),
        StrangerEntity(43, "Джеймс Данте", "Друг Троя", false, description = "Подельник Троя по школьным издевательствам над ребятами.", imageRes = R.drawable.char_43, audioResId = null),
        StrangerEntity(44, "Уэйн Мансон", "Дядя Эдди", false, description = "Дядя Эдди Мансона, рабочий завода, искренне веривший в невиновность своего племянника.", imageRes = R.drawable.char_44, audioResId = null),
        StrangerEntity(45, "Фред Бенсон", "Журналист школьной газеты", false, description = "Коллега Нэнси по школьной газете, ставший второй жертвой проклятия Векны из-за чувства вины за аварию.", imageRes = R.drawable.char_45, audioResId = null),
        StrangerEntity(49, "Том Холлоуэй", "Редактор Hawkins Post", false, description = "Главный редактор местной газеты и отец Хизер, ставший одной из первых жертв влияния Истязателя Разума.", imageRes = R.drawable.char_49, audioResId = null),
        StrangerEntity(50, "Брюс Лоу", "Журналист Hawkins Post", false, description = "Язвительный журналист, насмехавшийся над Нэнси, позже слившийся с Томом в единого Больничного Монстра.", imageRes = R.drawable.char_50, audioResId = null)
    ).sortedBy { it.id }

    val allEntities = characters + monsters
}
