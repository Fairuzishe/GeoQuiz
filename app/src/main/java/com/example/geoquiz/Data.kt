package com.example.geoquiz

data class Country(
    val name: String,
    val flag: String,
    val capital: String,
    val region: String,
    val language: String,
    val fact: String
)

data class LanguageQuestion(
    val phrase: String,
    val language: String,
    val example: String,
    val region: String,
    val countryName: String
)

data class GameQuestion(
    val type: GameMode,
    val country: Country?,
    val langQuestion: LanguageQuestion?,
    val correctAnswer: String,
    val options: List<String>,
    val infoText: String
)

data class UserProfile(
    val nickname: String = "",
    val record: Int = 0,
    val totalGames: Int = 0,
    val streak: Int = 0,
    val regionStats: Map<String, Int> = mapOf(
        "Европа" to 0, "Азия" to 0, "Америка" to 0, "Африка" to 0, "Океан" to 0
    ),
    val regionTotal: Map<String, Int> = mapOf(
        "Европа" to 0, "Азия" to 0, "Америка" to 0, "Африка" to 0, "Океан" to 0
    ),
    val difficultyStats: Map<String, Int> = mapOf(
        "EASY" to 0, "MEDIUM" to 0, "HARD" to 0
    ),
    val difficultyTotal: Map<String, Int> = mapOf(
        "EASY" to 0, "MEDIUM" to 0, "HARD" to 0
    )
)

enum class Screen { LOGIN, REGISTER, MENU, REGION_SELECT, GAME, RESULT, STATS }
enum class GameMode { FLAG, LANGUAGE, CAPITAL, TIME_ATTACK }
enum class Difficulty { EASY, MEDIUM, HARD }

object GameData {
    val countries = listOf(
        Country("Япония", "🇯🇵", "Токио", "Азия", "Японский", "Япония — островное государство в Вост. Азии. Столица: Токио."),
        Country("Китай", "🇨🇳", "Пекин", "Азия", "Китайский", "Китай — самая населённая страна мира. Столица: Пекин."),
        Country("Корея", "🇰🇷", "Сеул", "Азия", "Корейский", "Южная Корея — страна утренней свежести. Столица: Сеул."),
        Country("Вьетнам", "🇻🇳", "Ханой", "Азия", "Вьетнамский", "Вьетнам известен рисовыми террасами. Столица: Ханой."),
        Country("Таиланд", "🇹🇭", "Бангкок", "Азия", "Тайский", "Таиланд — страна улыбок. Столица: Бангкок."),
        Country("Индия", "🇮🇳", "Нью-Дели", "Азия", "Хинди", "Индия — вторая по населению страна. Столица: Нью-Дели."),
        Country("Бразилия", "🇧🇷", "Бразилиа", "Америка", "Португальский", "Бразилия — крупнейшая страна Юж. Америки."),
        Country("Аргентина", "🇦🇷", "Буэнос-Айрес", "Америка", "Испанский", "Аргентина — страна танго и футбола."),
        Country("Чили", "🇨🇱", "Сантьяго", "Америка", "Испанский", "Чили — самая длинная страна мира."),
        Country("Перу", "🇵🇪", "Лима", "Америка", "Испанский", "Перу — родина империи инков. Столица: Лима."),
        Country("США", "🇺🇸", "Вашингтон", "Америка", "Английский", "США — третья по населению страна мира."),
        Country("Канада", "🇨🇦", "Оттава", "Америка", "Английский", "Канада — вторая по площади страна."),
        Country("Германия", "🇩🇪", "Берлин", "Европа", "Немецкий", "Германия — крупнейшая экономика Европы."),
        Country("Франция", "🇫🇷", "Париж", "Европа", "Французский", "Франция — страна моды и искусства."),
        Country("Италия", "🇮🇹", "Рим", "Европа", "Итальянский", "Италия — колыбель Ренессанса."),
        Country("Испания", "🇪🇸", "Мадрид", "Европа", "Испанский", "Испания — страна фламенко и корриды."),
        Country("Великобритания", "🇬🇧", "Лондон", "Европа", "Английский", "Великобритания — островное государство."),
        Country("Россия", "🇷🇺", "Москва", "Европа", "Русский", "Россия — крупнейшая страна мира."),
        Country("Польша", "🇵🇱", "Варшава", "Европа", "Польский", "Польша — страна в центре Европы."),
        Country("Египет", "🇪🇬", "Каир", "Африка", "Арабский", "Египет — страна пирамид. Столица: Каир."),
        Country("ЮАР", "🇿🇦", "Претория", "Африка", "Английский", "ЮАР — страна на юге Африки."),
        Country("Нигерия", "🇳🇬", "Абуджа", "Африка", "Английский", "Нигерия — самая населённая страна Африки."),
        Country("Кения", "🇰🇪", "Найроби", "Африка", "Суахили", "Кения — страна сафари. Столица: Найроби."),
        Country("Марокко", "🇲🇦", "Рабат", "Африка", "Арабский", "Марокко — страна на севере Африки."),
        Country("Австралия", "🇦🇺", "Канберра", "Океан", "Английский", "Австралия — страна-континент."),
        Country("Новая Зеландия", "🇳🇿", "Веллингтон", "Океан", "Английский", "Новая Зеландия — страна хоббитов."),
        Country("Фиджи", "🇫🇯", "Сува", "Океан", "Английский", "Фиджи — островное государство в Тихом океане."),
        Country("Папуа-Новая Гвинея", "🇵🇬", "Порт-Морсби", "Океан", "Английский", "Папуа-Новая Гвинея — страна с наибольшим разнообразием языков."),
        Country("Самоа", "🇼🇸", "Апия", "Океан", "Самоанский", "Самоа — полинезийское островное государство."),
        Country("Тонга", "🇹🇴", "Нукуалофа", "Океан", "Тонганский", "Тонга — единственная монархия в Океании."),
        Country("Вануату", "🇻🇺", "Порт-Вила", "Океан", "Бислама", "Вануату — архипелаг из 83 островов.")
    )

    val languagePhrases = mapOf(
        "Японский" to ("こんにちは！お元気ですか？" to "Konnichiwa! Ogenki desu ka?"),
        "Китайский" to ("你好！你好吗？" to "Nǐ hǎo! Nǐ hǎo ma?"),
        "Корейский" to ("안녕하세요! 어떻게 지내세요?" to "Annyeonghaseyo! Eotteoke jinaeseyo?"),
        "Вьетнамский" to ("Xin chào! Bạn khỏe không?" to "Xin chào! Bạn khỏe không?"),
        "Тайский" to ("สวัสดี! สบายดีไหม?" to "Sawatdee! Sabaidii mai?"),
        "Хинди" to ("नमस्ते! आप कैसे हैं?" to "Namaste! Aap kaise hain?"),
        "Португальский" to ("Olá! Como vai você?" to "Olá! Como vai você?"),
        "Испанский" to ("¡Hola! ¿Cómo estás?" to "¡Hola! ¿Cómo estás?"),
        "Английский" to ("Hello! How are you?" to "Hello! How are you?"),
        "Немецкий" to ("Guten Tag! Wie geht es dir?" to "Guten Tag! Wie geht es dir?"),
        "Французский" to ("Bonjour! Comment ça va?" to "Bonjour! Comment ça va?"),
        "Итальянский" to ("Ciao! Come stai?" to "Ciao! Come stai?"),
        "Русский" to ("Привет! Как дела?" to "Privet! Kak dela?"),
        "Польский" to ("Cześć! Jak się masz?" to "Cześć! Jak się masz?"),
        "Арабский" to ("مرحبا! كيف حالك؟" to "Marhaban! Kayf halak?"),
        "Суахили" to ("Jambo! Habari yako?" to "Jambo! Habari yako?"),
        "Самоанский" to ("Talofa! O le a mai oe?" to "Talofa! O le a mai oe?"),
        "Тонганский" to ("Malo e lelei! Fēfē hake?" to "Malo e lelei! Fēfē hake?"),
        "Бислама" to ("Halo! Yu olsem wanem?" to "Halo! Yu olsem wanem?")
    )

    fun getLanguageQuestionsForRegion(region: String): List<LanguageQuestion> {
        val countriesForRegion = if (region == "Все") countries else countries.filter { it.region == region }
        return countriesForRegion.mapNotNull { country ->
            languagePhrases[country.language]?.let { (phrase, example) ->
                LanguageQuestion(phrase, country.language, example, country.region, country.name)
            }
        }.distinctBy { it.language }
    }

    fun getAllLanguages(): List<String> = countries.map { it.language }.distinct()
}
fun generateQuestion(
    gameMode: GameMode,
    countries: List<Country>,
    langQuestions: List<LanguageQuestion>,
    index: Int
): GameQuestion? {
    if (countries.isEmpty() && langQuestions.isEmpty()) return null

    return when (gameMode) {
        GameMode.FLAG -> {
            if (countries.isEmpty()) return null
            val country = countries[index % countries.size]
            val wrong = countries.filter { it.name != country.name }
                .shuffled().take(3).map { it.name }
            GameQuestion(
                type = GameMode.FLAG,
                country = country,
                langQuestion = null,
                correctAnswer = country.name,
                options = (listOf(country.name) + wrong).shuffled(),
                infoText = country.fact
            )
        }

        GameMode.LANGUAGE -> {
            if (langQuestions.isEmpty()) return null
            val langQ = langQuestions[index % langQuestions.size]
            val allLangs = GameData.getAllLanguages()
            val wrong = allLangs.filter { it != langQ.language }.shuffled().take(3)
            GameQuestion(
                type = GameMode.LANGUAGE,
                country = null,
                langQuestion = langQ,
                correctAnswer = langQ.language,
                options = (listOf(langQ.language) + wrong).shuffled(),
                infoText = "Пример: «${langQ.example}» (язык страны ${langQ.countryName})"
            )
        }

        GameMode.CAPITAL -> {
            if (countries.isEmpty()) return null
            val country = countries[index % countries.size]
            val wrong = countries.filter { it.capital != country.capital }
                .shuffled().take(3).map { it.capital }
            GameQuestion(
                type = GameMode.CAPITAL,
                country = country,
                langQuestion = null,
                correctAnswer = country.capital,
                options = (listOf(country.capital) + wrong).shuffled(),
                infoText = "Столица ${country.name} — ${country.capital}."
            )
        }

        GameMode.TIME_ATTACK -> null
    }
}

fun generateTimeAttackQuestions(region: String): List<GameQuestion> {
    val countries = if (region == "Все") GameData.countries
    else GameData.countries.filter { it.region == region }
    val langQuestions = GameData.getLanguageQuestionsForRegion(region)
    val allLangs = GameData.getAllLanguages()
    val questions = mutableListOf<GameQuestion>()

    for (country in countries) {
        val wrong = countries.filter { it.name != country.name }
            .shuffled().take(3).map { it.name }
        val options = if (wrong.size < 3) {
            val extra = GameData.countries
                .filter { !countries.contains(it) && it.name != country.name }
                .shuffled().take(3 - wrong.size).map { it.name }
            (listOf(country.name) + wrong + extra).shuffled()
        } else (listOf(country.name) + wrong).shuffled()

        questions.add(
            GameQuestion(
                type = GameMode.FLAG,
                country = country,
                langQuestion = null,
                correctAnswer = country.name,
                options = options,
                infoText = country.fact
            )
        )
    }

    for (langQ in langQuestions) {
        val wrong = allLangs.filter { it != langQ.language }.shuffled().take(3)
        questions.add(
            GameQuestion(
                type = GameMode.LANGUAGE,
                country = null,
                langQuestion = langQ,
                correctAnswer = langQ.language,
                options = (listOf(langQ.language) + wrong).shuffled(),
                infoText = "Пример: «${langQ.example}» (язык страны ${langQ.countryName})"
            )
        )
    }

    for (country in countries) {
        val wrong = countries.filter { it.capital != country.capital }
            .shuffled().take(3).map { it.capital }
        val options = if (wrong.size < 3) {
            val extra = GameData.countries
                .filter { !countries.contains(it) && it.capital != country.capital }
                .shuffled().take(3 - wrong.size).map { it.capital }
            (listOf(country.capital) + wrong + extra).shuffled()
        } else (listOf(country.capital) + wrong).shuffled()

        questions.add(
            GameQuestion(
                type = GameMode.CAPITAL,
                country = country,
                langQuestion = null,
                correctAnswer = country.capital,
                options = options,
                infoText = "Столица ${country.name} — ${country.capital}."
            )
        )
    }

    return questions.shuffled()
}