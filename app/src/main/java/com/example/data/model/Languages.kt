package com.example.data.model

enum class LanguageRegion(val label: String) {
    ALL("All"),
    POPULAR("Popular"),
    ASIA("Asia"),
    EUROPE("Europe"),
    MIDDLE_EAST("Middle East"),
    AFRICA("Africa"),
    AMERICAS("Americas"),
    OCEANIA("Oceania")
}

data class LanguageInfo(
    val code: String,
    val bcp47: String,
    val name: String,
    val nativeName: String,
    val flag: String,
    val region: LanguageRegion,
    val offlineSizeMb: Int = 32,
    val isRtl: Boolean = false,
    val isPopular: Boolean = false,
    val hasBuiltInPhrasebook: Boolean = false
)

object LanguageCatalog {
    val all: List<LanguageInfo> = listOf(
        // Popular & Global
        LanguageInfo("en", "en-US", "English", "English", "🇺🇸", LanguageRegion.AMERICAS, 38, isPopular = true, hasBuiltInPhrasebook = true),
        LanguageInfo("es", "es-ES", "Spanish", "Español", "🇪🇸", LanguageRegion.EUROPE, 36, isPopular = true, hasBuiltInPhrasebook = true),
        LanguageInfo("fr", "fr-FR", "French", "Français", "🇫🇷", LanguageRegion.EUROPE, 37, isPopular = true, hasBuiltInPhrasebook = true),
        LanguageInfo("de", "de-DE", "German", "Deutsch", "🇩🇪", LanguageRegion.EUROPE, 39, isPopular = true, hasBuiltInPhrasebook = true),
        LanguageInfo("ar", "ar-SA", "Arabic", "العربية", "🇸🇦", LanguageRegion.MIDDLE_EAST, 42, isRtl = true, isPopular = true, hasBuiltInPhrasebook = true),
        LanguageInfo("zh-CN", "zh-CN", "Chinese (Simplified)", "简体中文", "🇨🇳", LanguageRegion.ASIA, 48, isPopular = true, hasBuiltInPhrasebook = true),
        LanguageInfo("zh-TW", "zh-TW", "Chinese (Traditional)", "繁體中文", "🇹🇼", LanguageRegion.ASIA, 48),
        LanguageInfo("hi", "hi-IN", "Hindi", "हिन्दी", "🇮🇳", LanguageRegion.ASIA, 41, isPopular = true, hasBuiltInPhrasebook = true),
        LanguageInfo("ur", "ur-PK", "Urdu", "اردو", "🇵🇰", LanguageRegion.ASIA, 40, isRtl = true, isPopular = true, hasBuiltInPhrasebook = true),
        LanguageInfo("ps", "ps-AF", "Pashto", "پښتو", "🇦🇫", LanguageRegion.MIDDLE_EAST, 39, isRtl = true, isPopular = true, hasBuiltInPhrasebook = true),
        LanguageInfo("fa", "fa-IR", "Persian (Farsi)", "فارسی", "🇮🇷", LanguageRegion.MIDDLE_EAST, 40, isRtl = true, isPopular = true, hasBuiltInPhrasebook = true),
        LanguageInfo("prs", "fa-AF", "Dari", "دری", "🇦🇫", LanguageRegion.MIDDLE_EAST, 39, isRtl = true, isPopular = true, hasBuiltInPhrasebook = true),
        LanguageInfo("pt", "pt-BR", "Portuguese", "Português", "🇧🇷", LanguageRegion.AMERICAS, 35, isPopular = true, hasBuiltInPhrasebook = true),
        LanguageInfo("ru", "ru-RU", "Russian", "Русский", "🇷🇺", LanguageRegion.EUROPE, 43, isPopular = true, hasBuiltInPhrasebook = true),
        LanguageInfo("ja", "ja-JP", "Japanese", "日本語", "🇯🇵", LanguageRegion.ASIA, 46, isPopular = true, hasBuiltInPhrasebook = true),
        LanguageInfo("ko", "ko-KR", "Korean", "한국어", "🇰🇷", LanguageRegion.ASIA, 44, isPopular = true, hasBuiltInPhrasebook = true),
        LanguageInfo("it", "it-IT", "Italian", "Italiano", "🇮🇹", LanguageRegion.EUROPE, 34, isPopular = true, hasBuiltInPhrasebook = true),
        LanguageInfo("tr", "tr-TR", "Turkish", "Türkçe", "🇹🇷", LanguageRegion.MIDDLE_EAST, 35, isPopular = true, hasBuiltInPhrasebook = true),
        LanguageInfo("nl", "nl-NL", "Dutch", "Nederlands", "🇳🇱", LanguageRegion.EUROPE, 33),
        LanguageInfo("pl", "pl-PL", "Polish", "Polski", "🇵🇱", LanguageRegion.EUROPE, 36),
        LanguageInfo("uk", "uk-UA", "Ukrainian", "Українська", "🇺🇦", LanguageRegion.EUROPE, 38),
        LanguageInfo("vi", "vi-VN", "Vietnamese", "Tiếng Việt", "🇻🇳", LanguageRegion.ASIA, 37),
        LanguageInfo("th", "th-TH", "Thai", "ไทย", "🇹🇭", LanguageRegion.ASIA, 40),
        LanguageInfo("id", "id-ID", "Indonesian", "Bahasa Indonesia", "🇮🇩", LanguageRegion.ASIA, 32),
        LanguageInfo("ms", "ms-MY", "Malay", "Bahasa Melayu", "🇲🇾", LanguageRegion.ASIA, 31),
        LanguageInfo("tl", "fil-PH", "Filipino", "Tagalog", "🇵🇭", LanguageRegion.ASIA, 31),
        LanguageInfo("bn", "bn-BD", "Bengali", "বাংলা", "🇧🇩", LanguageRegion.ASIA, 41),
        LanguageInfo("pa", "pa-IN", "Punjabi", "ਪੰਜਾਬੀ", "🇮🇳", LanguageRegion.ASIA, 37),
        LanguageInfo("ta", "ta-IN", "Tamil", "தமிழ்", "🇮🇳", LanguageRegion.ASIA, 42),
        LanguageInfo("te", "te-IN", "Telugu", "తెలుగు", "🇮🇳", LanguageRegion.ASIA, 41),
        LanguageInfo("mr", "mr-IN", "Marathi", "मराठी", "🇮🇳", LanguageRegion.ASIA, 38),
        LanguageInfo("gu", "gu-IN", "Gujarati", "ગુજરાતી", "🇮🇳", LanguageRegion.ASIA, 38),
        LanguageInfo("kn", "kn-IN", "Kannada", "ಕನ್ನಡ", "🇮🇳", LanguageRegion.ASIA, 39),
        LanguageInfo("ml", "ml-IN", "Malayalam", "മലയാളം", "🇮🇳", LanguageRegion.ASIA, 42),
        LanguageInfo("or", "or-IN", "Odia", "ଓଡ଼ିଆ", "🇮🇳", LanguageRegion.ASIA, 37),
        LanguageInfo("as", "as-IN", "Assamese", "অসমীয়া", "🇮🇳", LanguageRegion.ASIA, 35),
        LanguageInfo("sd", "sd-PK", "Sindhi", "سنڌي", "🇵🇰", LanguageRegion.ASIA, 36, isRtl = true),
        LanguageInfo("ne", "ne-NP", "Nepali", "नेपाली", "🇳🇵", LanguageRegion.ASIA, 35),
        LanguageInfo("si", "si-LK", "Sinhala", "සිංහල", "🇱🇰", LanguageRegion.ASIA, 37),
        LanguageInfo("my", "my-MM", "Burmese", "မြန်မာ", "🇲🇲", LanguageRegion.ASIA, 40),
        LanguageInfo("km", "km-KH", "Khmer", "ខ្មែរ", "🇰🇭", LanguageRegion.ASIA, 39),
        LanguageInfo("lo", "lo-LA", "Lao", "ລາວ", "🇱🇦", LanguageRegion.ASIA, 36),
        LanguageInfo("mn", "mn-MN", "Mongolian", "Монгол", "🇲🇳", LanguageRegion.ASIA, 34),
        LanguageInfo("bo", "bo-CN", "Tibetan", "བོད་སྐད", "🏔️", LanguageRegion.ASIA, 36),
        LanguageInfo("jv", "jv-ID", "Javanese", "Basa Jawa", "🇮🇩", LanguageRegion.ASIA, 30),
        LanguageInfo("su", "su-ID", "Sundanese", "Basa Sunda", "🇮🇩", LanguageRegion.ASIA, 29),
        LanguageInfo("ceb", "ceb-PH", "Cebuano", "Binisaya", "🇵🇭", LanguageRegion.ASIA, 28),
        LanguageInfo("uz", "uz-UZ", "Uzbek", "Oʻzbekcha", "🇺🇿", LanguageRegion.ASIA, 32),
        LanguageInfo("kk", "kk-KZ", "Kazakh", "Қазақ тілі", "🇰🇿", LanguageRegion.ASIA, 34),
        LanguageInfo("ky", "ky-KG", "Kyrgyz", "Кыргызча", "🇰🇬", LanguageRegion.ASIA, 33),
        LanguageInfo("tg", "tg-TJ", "Tajik", "Тоҷикӣ", "🇹🇯", LanguageRegion.ASIA, 33),
        LanguageInfo("tk", "tk-TM", "Turkmen", "Türkmençe", "🇹🇲", LanguageRegion.ASIA, 31),
        LanguageInfo("az", "az-AZ", "Azerbaijani", "Azərbaycan", "🇦🇿", LanguageRegion.ASIA, 33),
        LanguageInfo("hy", "hy-AM", "Armenian", "Հայերեն", "🇦🇲", LanguageRegion.ASIA, 35),
        LanguageInfo("ka", "ka-GE", "Georgian", "ქართული", "🇬🇪", LanguageRegion.ASIA, 35),

        // Middle East
        LanguageInfo("he", "he-IL", "Hebrew", "עברית", "🇮🇱", LanguageRegion.MIDDLE_EAST, 36, isRtl = true),
        LanguageInfo("ku", "ku-TR", "Kurdish (Kurmanji)", "Kurmancî", "☀️", LanguageRegion.MIDDLE_EAST, 32),
        LanguageInfo("ckb", "ckb-IQ", "Kurdish (Sorani)", "کوردی", "☀️", LanguageRegion.MIDDLE_EAST, 34, isRtl = true),
        LanguageInfo("yi", "yi-001", "Yiddish", "ייִדיש", "🌍", LanguageRegion.MIDDLE_EAST, 31, isRtl = true),
        LanguageInfo("ug", "ug-CN", "Uyghur", "ئۇيغۇرچە", "🌍", LanguageRegion.ASIA, 34, isRtl = true),

        // Europe
        LanguageInfo("el", "el-GR", "Greek", "Ελληνικά", "🇬🇷", LanguageRegion.EUROPE, 36),
        LanguageInfo("cs", "cs-CZ", "Czech", "Čeština", "🇨🇿", LanguageRegion.EUROPE, 34),
        LanguageInfo("sk", "sk-SK", "Slovak", "Slovenčina", "🇸🇰", LanguageRegion.EUROPE, 33),
        LanguageInfo("hu", "hu-HU", "Hungarian", "Magyar", "🇭🇺", LanguageRegion.EUROPE, 35),
        LanguageInfo("ro", "ro-RO", "Romanian", "Română", "🇷🇴", LanguageRegion.EUROPE, 34),
        LanguageInfo("bg", "bg-BG", "Bulgarian", "Български", "🇧🇬", LanguageRegion.EUROPE, 35),
        LanguageInfo("hr", "hr-HR", "Croatian", "Hrvatski", "🇭🇷", LanguageRegion.EUROPE, 33),
        LanguageInfo("sr", "sr-RS", "Serbian", "Српски", "🇷🇸", LanguageRegion.EUROPE, 34),
        LanguageInfo("bs", "bs-BA", "Bosnian", "Bosanski", "🇧🇦", LanguageRegion.EUROPE, 32),
        LanguageInfo("sl", "sl-SI", "Slovenian", "Slovenščina", "🇸🇮", LanguageRegion.EUROPE, 32),
        LanguageInfo("mk", "mk-MK", "Macedonian", "Македонски", "🇲🇰", LanguageRegion.EUROPE, 33),
        LanguageInfo("sq", "sq-AL", "Albanian", "Shqip", "🇦🇱", LanguageRegion.EUROPE, 32),
        LanguageInfo("sv", "sv-SE", "Swedish", "Svenska", "🇸🇪", LanguageRegion.EUROPE, 33),
        LanguageInfo("no", "nb-NO", "Norwegian", "Norsk", "🇳🇴", LanguageRegion.EUROPE, 33),
        LanguageInfo("da", "da-DK", "Danish", "Dansk", "🇩🇰", LanguageRegion.EUROPE, 32),
        LanguageInfo("fi", "fi-FI", "Finnish", "Suomi", "🇫🇮", LanguageRegion.EUROPE, 35),
        LanguageInfo("is", "is-IS", "Icelandic", "Íslenska", "🇮🇸", LanguageRegion.EUROPE, 31),
        LanguageInfo("et", "et-EE", "Estonian", "Eesti", "🇪🇪", LanguageRegion.EUROPE, 31),
        LanguageInfo("lv", "lv-LV", "Latvian", "Latviešu", "🇱🇻", LanguageRegion.EUROPE, 31),
        LanguageInfo("lt", "lt-LT", "Lithuanian", "Lietuvių", "🇱🇹", LanguageRegion.EUROPE, 32),
        LanguageInfo("ga", "ga-IE", "Irish", "Gaeilge", "🇮🇪", LanguageRegion.EUROPE, 30),
        LanguageInfo("cy", "cy-GB", "Welsh", "Cymraeg", "🏴", LanguageRegion.EUROPE, 30),
        LanguageInfo("gd", "gd-GB", "Scottish Gaelic", "Gàidhlig", "🏴", LanguageRegion.EUROPE, 29),
        LanguageInfo("ca", "ca-ES", "Catalan", "Català", "🇪🇸", LanguageRegion.EUROPE, 32),
        LanguageInfo("eu", "eu-ES", "Basque", "Euskara", "🇪🇸", LanguageRegion.EUROPE, 31),
        LanguageInfo("gl", "gl-ES", "Galician", "Galego", "🇪🇸", LanguageRegion.EUROPE, 31),
        LanguageInfo("be", "be-BY", "Belarusian", "Беларуская", "🇧🇾", LanguageRegion.EUROPE, 34),
        LanguageInfo("mt", "mt-MT", "Maltese", "Malti", "🇲🇹", LanguageRegion.EUROPE, 29),
        LanguageInfo("lb", "lb-LU", "Luxembourgish", "Lëtzebuergesch", "🇱🇺", LanguageRegion.EUROPE, 28),
        LanguageInfo("fy", "fy-NL", "Frisian", "Frysk", "🇳🇱", LanguageRegion.EUROPE, 27),
        LanguageInfo("co", "co-FR", "Corsican", "Corsu", "🇫🇷", LanguageRegion.EUROPE, 27),
        LanguageInfo("la", "la", "Latin", "Latina", "🏛️", LanguageRegion.EUROPE, 26),
        LanguageInfo("eo", "eo", "Esperanto", "Esperanto", "🌐", LanguageRegion.EUROPE, 26),

        // Africa
        LanguageInfo("sw", "sw-KE", "Swahili", "Kiswahili", "🇰🇪", LanguageRegion.AFRICA, 33),
        LanguageInfo("am", "am-ET", "Amharic", "አማርኛ", "🇪🇹", LanguageRegion.AFRICA, 36),
        LanguageInfo("ti", "ti-ER", "Tigrinya", "ትግርኛ", "🇪🇷", LanguageRegion.AFRICA, 34),
        LanguageInfo("om", "om-ET", "Oromo", "Afaan Oromoo", "🇪🇹", LanguageRegion.AFRICA, 31),
        LanguageInfo("so", "so-SO", "Somali", "Soomaali", "🇸🇴", LanguageRegion.AFRICA, 32),
        LanguageInfo("ha", "ha-NG", "Hausa", "Hausa", "🇳🇬", LanguageRegion.AFRICA, 31),
        LanguageInfo("yo", "yo-NG", "Yoruba", "Yorùbá", "🇳🇬", LanguageRegion.AFRICA, 31),
        LanguageInfo("ig", "ig-NG", "Igbo", "Igbo", "🇳🇬", LanguageRegion.AFRICA, 30),
        LanguageInfo("zu", "zu-ZA", "Zulu", "isiZulu", "🇿🇦", LanguageRegion.AFRICA, 31),
        LanguageInfo("xh", "xh-ZA", "Xhosa", "isiXhosa", "🇿🇦", LanguageRegion.AFRICA, 30),
        LanguageInfo("af", "af-ZA", "Afrikaans", "Afrikaans", "🇿🇦", LanguageRegion.AFRICA, 30),
        LanguageInfo("st", "st-ZA", "Sesotho", "Sesotho", "🇱🇸", LanguageRegion.AFRICA, 28),
        LanguageInfo("sn", "sn-ZW", "Shona", "chiShona", "🇿🇼", LanguageRegion.AFRICA, 29),
        LanguageInfo("ny", "ny-MW", "Chichewa", "Chichewa", "🇲🇼", LanguageRegion.AFRICA, 28),
        LanguageInfo("mg", "mg-MG", "Malagasy", "Malagasy", "🇲🇬", LanguageRegion.AFRICA, 29),
        LanguageInfo("rw", "rw-RW", "Kinyarwanda", "Ikinyarwanda", "🇷🇼", LanguageRegion.AFRICA, 29),
        LanguageInfo("lg", "lg-UG", "Luganda", "Luganda", "🇺🇬", LanguageRegion.AFRICA, 28),
        LanguageInfo("wo", "wo-SN", "Wolof", "Wolof", "🇸🇳", LanguageRegion.AFRICA, 27),

        // Americas & Oceania
        LanguageInfo("ht", "ht-HT", "Haitian Creole", "Kreyòl ayisyen", "🇭🇹", LanguageRegion.AMERICAS, 28),
        LanguageInfo("qu", "qu-PE", "Quechua", "Runasimi", "🇵🇪", LanguageRegion.AMERICAS, 28),
        LanguageInfo("gn", "gn-PY", "Guarani", "Avañe'ẽ", "🇵🇾", LanguageRegion.AMERICAS, 27),
        LanguageInfo("mi", "mi-NZ", "Maori", "Te Reo Māori", "🇳🇿", LanguageRegion.OCEANIA, 28),
        LanguageInfo("sm", "sm-WS", "Samoan", "Gagana Samoa", "🇼🇸", LanguageRegion.OCEANIA, 27),
        LanguageInfo("haw", "haw-US", "Hawaiian", "ʻŌlelo Hawaiʻi", "🌺", LanguageRegion.OCEANIA, 27),
        LanguageInfo("fj", "fj-FJ", "Fijian", "Vosa Vakaviti", "🇫🇯", LanguageRegion.OCEANIA, 26),
        LanguageInfo("to", "to-TO", "Tongan", "Lea Faka-Tonga", "🇹🇴", LanguageRegion.OCEANIA, 26)
    )

    val count: Int get() = all.size

    private val byCode = all.associateBy { it.code.lowercase() }

    fun findByCode(code: String): LanguageInfo {
        return byCode[code.lowercase()]
            ?: byCode[code.substringBefore("-").lowercase()]
            ?: all.first()
    }
}
