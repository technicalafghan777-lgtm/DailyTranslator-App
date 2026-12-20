package com.example.data.local

data class OfflineTranslationMatch(
    val translatedText: String,
    val pronunciation: String = "",
    val note: String = "Offline phrasebook"
)

/**
 * Built-in on-device dictionary/phrasebook for zero-network offline translation
 * across widely used languages. Combines seamlessly with Room cached history.
 */
object OfflinePhrasebook {

    // Canonical English phrase key -> map of languageCode to (translation, pronunciation)
    private val entries: Map<String, Map<String, Pair<String, String>>> = mapOf(
        "hello" to mapOf(
            "es" to ("Hola" to "OH-lah"),
            "fr" to ("Bonjour" to "bohn-ZHOOR"),
            "de" to ("Hallo" to "HAH-loh"),
            "ar" to ("مرحباً" to "mar-HA-ban"),
            "ur" to ("السلام علیکم" to "as-sa-LAAM u-lai-kum"),
            "ps" to ("سلام" to "sa-LAAM"),
            "prs" to ("سلام" to "sa-LAAM"),
            "fa" to ("سلام" to "sa-LAAM"),
            "hi" to ("नमस्ते" to "na-MAS-te"),
            "zh-CN" to ("你好" to "nǐ hǎo"),
            "ja" to ("こんにちは" to "kon-ni-chi-wa"),
            "ko" to ("안녕하세요" to "an-nyeong-ha-se-yo"),
            "tr" to ("Merhaba" to "mer-ha-BAH"),
            "ru" to ("Привет" to "pri-VYET"),
            "pt" to ("Olá" to "oh-LAH"),
            "it" to ("Ciao" to "CHOW")
        ),
        "good morning" to mapOf(
            "es" to ("Buenos días" to "BWEH-nohs DEE-ahs"),
            "fr" to ("Bonjour" to "bohn-ZHOOR"),
            "de" to ("Guten Morgen" to "GOO-ten MOR-gen"),
            "ar" to ("صباح الخير" to "sa-BAHD al-KHAYR"),
            "ur" to ("صبح بخیر" to "sub-ha ba-KHAIR"),
            "ps" to ("سهار مو پخیر" to "sa-HAAR mo pa-KHAIR"),
            "prs" to ("صبح بخیر" to "subh ba-KHAIR"),
            "fa" to ("صبح بخیر" to "sobh be-KHAIR"),
            "hi" to ("सुप्रभात" to "su-pra-BHAAT"),
            "zh-CN" to ("早上好" to "zǎo shang hǎo"),
            "ja" to ("おはようございます" to "o-ha-yō go-za-i-masu"),
            "ko" to ("좋은 아침입니다" to "jo-eun a-chim-im-ni-da"),
            "tr" to ("Günaydın" to "gü-nay-DIN"),
            "ru" to ("Доброе утро" to "DOB-ro-ye OO-tro"),
            "pt" to ("Bom dia" to "bom DEE-ah"),
            "it" to ("Buongiorno" to "bwon-JOR-noh")
        ),
        "good evening" to mapOf(
            "es" to ("Buenas noches" to "BWEH-nahs NOH-chehs"),
            "fr" to ("Bonsoir" to "bohn-SWAHR"),
            "de" to ("Guten Abend" to "GOO-ten AH-bent"),
            "ar" to ("مساء الخير" to "ma-SAA al-KHAYR"),
            "ur" to ("شام بخیر" to "shaam ba-KHAIR"),
            "ps" to ("ماښام مو پخیر" to "maa-SHAAM mo pa-KHAIR"),
            "prs" to ("شام بخیر" to "shaam ba-KHAIR"),
            "fa" to ("عصر بخیر" to "asr be-KHAIR"),
            "hi" to ("शुभ संध्या" to "shubh san-DHYAA"),
            "zh-CN" to ("晚上好" to "wǎn shang hǎo"),
            "ja" to ("こんばんは" to "kon-ban-wa"),
            "ko" to ("안녕하세요" to "an-nyeong-ha-se-yo"),
            "tr" to ("İyi akşamlar" to "ee-yee ak-sham-LAR"),
            "ru" to ("Добрый вечер" to "DOB-ryy VYE-cher"),
            "pt" to ("Boa noite" to "BOH-ah NOY-chee"),
            "it" to ("Buonasera" to "bwoh-nah-SEH-rah")
        ),
        "how are you" to mapOf(
            "es" to ("¿Cómo estás?" to "KOH-moh ehs-TAHS"),
            "fr" to ("Comment allez-vous ?" to "koh-mahn tah-lay VOO"),
            "de" to ("Wie geht es dir?" to "vee gayt es deer"),
            "ar" to ("كيف حالك؟" to "KAY-fa HAA-lak"),
            "ur" to ("آپ کیسے ہیں؟" to "aap kai-se hain"),
            "ps" to ("تاسو څنګه یاست؟" to "taa-so tsan-ga yaast"),
            "prs" to ("شما چطور هستید؟" to "shu-maa chi-tor has-teed"),
            "fa" to ("حالتان چطور است؟" to "haa-le-taan che-tor ast"),
            "hi" to ("आप कैसे हैं?" to "aap kai-se hain"),
            "zh-CN" to ("你好吗？" to "nǐ hǎo ma"),
            "ja" to ("お元気ですか？" to "o-gen-ki desu ka"),
            "ko" to ("어떻게 지내세요?" to "eo-tteo-ke ji-nae-se-yo"),
            "tr" to ("Nasılsınız?" to "na-sil-si-NIZ"),
            "ru" to ("Как дела?" to "kak de-LA"),
            "pt" to ("Como você está?" to "KOH-moh voh-SEH ehs-TAH"),
            "it" to ("Come stai?" to "KOH-meh STAI")
        ),
        "i am fine" to mapOf(
            "es" to ("Estoy bien" to "ehs-TOY byen"),
            "fr" to ("Je vais bien" to "zhuh vay byen"),
            "de" to ("Mir geht es gut" to "meer gayt es goot"),
            "ar" to ("أنا بخير" to "A-na bi-KHAYR"),
            "ur" to ("میں ٹھیک ہوں" to "main theek hoon"),
            "ps" to ("زه ښه یم" to "za kha yam"),
            "prs" to ("من خوب هستم" to "man khoob has-tam"),
            "fa" to ("من خوب هستم" to "man khoob has-tam"),
            "hi" to ("मैं ठीक हूँ" to "main theek hoon"),
            "zh-CN" to ("我很好" to "wǒ hěn hǎo"),
            "ja" to ("元気です" to "gen-ki desu"),
            "ko" to ("잘 지내요" to "jal ji-nae-yo"),
            "tr" to ("İyiyim" to "ee-YEE-yim"),
            "ru" to ("У меня всё хорошо" to "u me-NYA vsyo kho-ro-SHO"),
            "pt" to ("Estou bem" to "ehs-TOH bayn"),
            "it" to ("Sto bene" to "stoh BEH-neh")
        ),
        "thank you" to mapOf(
            "es" to ("Gracias" to "GRAH-syahs"),
            "fr" to ("Merci" to "mer-SEE"),
            "de" to ("Danke" to "DAHN-keh"),
            "ar" to ("شكراً لك" to "SHUK-ran lak"),
            "ur" to ("شکریہ" to "SHUK-ri-ya"),
            "ps" to ("مننه" to "ma-NA-na"),
            "prs" to ("تشکر" to "ta-sha-KOR"),
            "fa" to ("ممنونم" to "mam-NOO-nam"),
            "hi" to ("धन्यवाद" to "dhan-ya-VAAD"),
            "zh-CN" to ("谢谢" to "xiè xie"),
            "ja" to ("ありがとうございます" to "a-ri-ga-tō go-za-i-masu"),
            "ko" to ("감사합니다" to "gam-sa-ham-ni-da"),
            "tr" to ("Teşekkür ederim" to "te-shek-KÜR e-de-rim"),
            "ru" to ("Спасибо" to "spa-SEE-ba"),
            "pt" to ("Obrigado" to "oh-bree-GAH-doh"),
            "it" to ("Grazie" to "GRAHT-syeh")
        ),
        "please" to mapOf(
            "es" to ("Por favor" to "por fah-VOR"),
            "fr" to ("S'il vous plaît" to "seel voo PLEH"),
            "de" to ("Bitte" to "BIT-teh"),
            "ar" to ("من فضلك" to "min FAD-lak"),
            "ur" to ("براہ کرم" to "ba-raa-e KA-ram"),
            "ps" to ("مهرباني وکړئ" to "meh-ra-BAA-nee o-kray"),
            "prs" to ("لطفاً" to "lot-FAN"),
            "fa" to ("لطفاً" to "lot-FAN"),
            "hi" to ("कृपया" to "kri-pa-YAA"),
            "zh-CN" to ("请" to "qǐng"),
            "ja" to ("お願いします" to "o-ne-ga-i shi-masu"),
            "ko" to ("부탁합니다" to "bu-tak-ham-ni-da"),
            "tr" to ("Lütfen" to "LÜT-fen"),
            "ru" to ("Пожалуйста" to "pa-ZHA-lu-sta"),
            "pt" to ("Por favor" to "por fah-VOR"),
            "it" to ("Per favore" to "pehr fah-VOH-reh")
        ),
        "sorry" to mapOf(
            "es" to ("Lo siento" to "loh SYEHN-toh"),
            "fr" to ("Désolé" to "day-zoh-LAY"),
            "de" to ("Entschuldigung" to "ent-SHOOL-di-goong"),
            "ar" to ("آسف" to "AA-sif"),
            "ur" to ("معاف کیجیے" to "maaf KEE-ji-ye"),
            "ps" to ("وبښئ" to "wa-BAKH-shay"),
            "prs" to ("ببخشید" to "be-bakh-SHEED"),
            "fa" to ("ببخشید" to "be-bakh-SHEED"),
            "hi" to ("माफ़ कीजिए" to "maaf KEE-ji-ye"),
            "zh-CN" to ("对不起" to "duì bu qǐ"),
            "ja" to ("ごめんなさい" to "go-men-na-sai"),
            "ko" to ("죄송합니다" to "jwe-song-ham-ni-da"),
            "tr" to ("Özür dilerim" to "ö-zür di-LE-rim"),
            "ru" to ("Извините" to "iz-vi-NEE-tye"),
            "pt" to ("Desculpe" to "des-KOOL-peh"),
            "it" to ("Mi dispiace" to "mee dee-SPYAH-cheh")
        ),
        "yes" to mapOf(
            "es" to ("Sí" to "see"), "fr" to ("Oui" to "wee"), "de" to ("Ja" to "yah"),
            "ar" to ("نعم" to "NA-am"), "ur" to ("جی ہاں" to "jee haan"), "ps" to ("هو" to "ho"),
            "prs" to ("بله" to "ba-LE"), "fa" to ("بله" to "ba-LE"), "hi" to ("हाँ" to "haan"),
            "zh-CN" to ("是" to "shì"), "ja" to ("はい" to "hai"), "ko" to ("네" to "ne"),
            "tr" to ("Evet" to "e-VET"), "ru" to ("Да" to "da"), "pt" to ("Sim" to "seem"), "it" to ("Sì" to "see")
        ),
        "no" to mapOf(
            "es" to ("No" to "noh"), "fr" to ("Non" to "nohn"), "de" to ("Nein" to "nine"),
            "ar" to ("لا" to "laa"), "ur" to ("نہیں" to "na-HEEN"), "ps" to ("نه" to "na"),
            "prs" to ("نخیر" to "na-KHAIR"), "fa" to ("نه" to "na"), "hi" to ("नहीं" to "na-HEEN"),
            "zh-CN" to ("不" to "bù"), "ja" to ("いいえ" to "i-i-e"), "ko" to ("아니요" to "a-ni-yo"),
            "tr" to ("Hayır" to "ha-YIR"), "ru" to ("Нет" to "nyet"), "pt" to ("Não" to "now"), "it" to ("No" to "noh")
        ),
        "where is the hospital" to mapOf(
            "es" to ("¿Dónde está el hospital?" to "DOHN-deh ehs-TAH el ohs-pee-TAHL"),
            "fr" to ("Où est l'hôpital ?" to "oo eh loh-pee-TAHL"),
            "de" to ("Wo ist das Krankenhaus?" to "voh ist das KRAHN-ken-hows"),
            "ar" to ("أين المستشفى؟" to "AY-na al-mus-TASH-faa"),
            "ur" to ("ہسپتال کہاں ہے؟" to "has-pa-taal ka-haan hai"),
            "ps" to ("روغتون چیرته دی؟" to "rogh-toon cheer-ta day"),
            "prs" to ("شفاخانه کجاست؟" to "she-faa-khaa-na ku-jaast"),
            "fa" to ("بیمارستان کجاست؟" to "bee-maa-res-taan ko-jaast"),
            "hi" to ("अस्पताल कहाँ है?" to "as-pa-taal ka-haan hai"),
            "zh-CN" to ("医院在哪里？" to "yī yuàn zài nǎ lǐ"),
            "ja" to ("病院はどこですか？" to "byō-in wa do-ko desu ka"),
            "ko" to ("병원이 어디에 있나요?" to "byeong-won-i eo-di-e it-na-yo"),
            "tr" to ("Hastane nerede?" to "has-ta-ne ne-re-DE"),
            "ru" to ("Где находится больница?" to "gde na-KHO-dit-sya bal-NEE-tsa"),
            "pt" to ("Onde fica o hospital?" to "OHN-jee FEE-kah oo ohs-pee-TAHL"),
            "it" to ("Dov'è l'ospedale?" to "doh-VEH loh-speh-DAH-leh")
        ),
        "i need help" to mapOf(
            "es" to ("Necesito ayuda" to "neh-seh-SEE-toh ah-YOO-dah"),
            "fr" to ("J'ai besoin d'aide" to "zhay buh-ZWAN ded"),
            "de" to ("Ich brauche Hilfe" to "ish BROW-kheh HIL-feh"),
            "ar" to ("أحتاج إلى مساعدة" to "ah-TAAJ i-laa mu-SAA-a-da"),
            "ur" to ("مجھے مدد چاہیے" to "mu-jhe ma-dad chaa-hi-ye"),
            "ps" to ("زه مرستې ته اړتیا لرم" to "za ma-ras-te ta a-r-ti-yaa la-ram"),
            "prs" to ("من به کمک نیاز دارم" to "man ba ko-mak ni-yaaz daa-ram"),
            "fa" to ("من به کمک نیاز دارم" to "man be ko-mak ni-yaaz daa-ram"),
            "hi" to ("मुझे मदद चाहिए" to "mu-jhe ma-dad chaa-hi-ye"),
            "zh-CN" to ("我需要帮助" to "wǒ xū yào bāng zhù"),
            "ja" to ("助けが必要です" to "ta-su-ke ga hi-tsu-yō desu"),
            "ko" to ("도움이 필요해요" to "do-um-i pil-yo-hae-yo"),
            "tr" to ("Yardıma ihtiyacım var" to "yar-di-ma ih-ti-ya-CIM var"),
            "ru" to ("Мне нужна помощь" to "mne nuzh-NA PO-mashch"),
            "pt" to ("Preciso de ajuda" to "preh-SEE-zoh deh ah-ZHOO-dah"),
            "it" to ("Ho bisogno di aiuto" to "oh bee-ZOH-nyoh dee ah-YOO-toh")
        ),
        "how much is this" to mapOf(
            "es" to ("¿Cuánto cuesta esto?" to "KWAHN-toh KWEHS-tah EHS-toh"),
            "fr" to ("Combien ça coûte ?" to "kohm-BYAN sah koot"),
            "de" to ("Wie viel kostet das?" to "vee feel KOS-tet das"),
            "ar" to ("كم سعر هذا؟" to "kam si-ru HAA-dhaa"),
            "ur" to ("اس کی قیمت کیا ہے؟" to "is ki qee-mat kya hai"),
            "ps" to ("د دې بیه څو ده؟" to "da de ba-ya tso da"),
            "prs" to ("قیمت این چند است؟" to "qee-mat-e een chand ast"),
            "fa" to ("قیمت این چقدر است؟" to "qey-mat-e een che-qadr ast"),
            "hi" to ("इसकी कीमत कितनी है?" to "is-kee kee-mat kit-nee hai"),
            "zh-CN" to ("这个多少钱？" to "zhè ge duō shǎo qián"),
            "ja" to ("これはいくらですか？" to "ko-re wa i-ku-ra desu ka"),
            "ko" to ("이거 얼마예요?" to "i-geo eol-ma-ye-yo"),
            "tr" to ("Bu ne kadar?" to "bu ne ka-DAR"),
            "ru" to ("Сколько это стоит?" to "SKOL-ka EH-ta STO-it"),
            "pt" to ("Quanto custa isso?" to "KWAHN-toh KOOS-tah EE-soh"),
            "it" to ("Quanto costa questo?" to "KWAHN-toh KOH-stah KWEH-stoh")
        ),
        "water" to mapOf(
            "es" to ("Agua" to "AH-gwah"), "fr" to ("Eau" to "oh"), "de" to ("Wasser" to "VAH-ser"),
            "ar" to ("ماء" to "maa"), "ur" to ("پانی" to "PAA-nee"), "ps" to ("اوبه" to "o-BA"),
            "prs" to ("آب" to "aab"), "fa" to ("آب" to "aab"), "hi" to ("पानी" to "PAA-nee"),
            "zh-CN" to ("水" to "shuǐ"), "ja" to ("水" to "mi-zu"), "ko" to ("물" to "mul"),
            "tr" to ("Su" to "soo"), "ru" to ("Вода" to "va-DA"), "pt" to ("Água" to "AH-gwah"), "it" to ("Acqua" to "AHK-wah")
        ),
        "goodbye" to mapOf(
            "es" to ("Adiós" to "ah-DYOHS"), "fr" to ("Au revoir" to "oh ruh-VWAHR"), "de" to ("Auf Wiedersehen" to "owf VEE-der-zay-en"),
            "ar" to ("مع السلامة" to "ma-a as-sa-LAA-ma"), "ur" to ("خدا حافظ" to "khu-daa HAA-fiz"), "ps" to ("په مخه دې ښه" to "pa ma-kha de kha"),
            "prs" to ("خدا حافظ" to "khu-daa HAA-fiz"), "fa" to ("خداحافظ" to "kho-daa-HAA-fez"), "hi" to ("अलविदा" to "al-vi-DAA"),
            "zh-CN" to ("再见" to "zài jiàn"), "ja" to ("さようなら" to "sa-yō-na-ra"), "ko" to ("안녕히 가세요" to "an-nyeong-hi ga-se-yo"),
            "tr" to ("Hoşça kalın" to "hosh-cha ka-LIN"), "ru" to ("До свидания" to "da svi-DA-ni-ya"), "pt" to ("Adeus" to "ah-DEH-oos"), "it" to ("Arrivederci" to "ah-ree-veh-DEHR-chee")
        ),
        "welcome" to mapOf(
            "es" to ("Bienvenido" to "byen-veh-NEE-doh"), "fr" to ("Bienvenue" to "byan-vuh-NOO"), "de" to ("Willkommen" to "vil-KOM-men"),
            "ar" to ("أهلاً وسهلاً" to "AH-lan wa SAH-lan"), "ur" to ("خوش آمدید" to "khush aa-ma-DEED"), "ps" to ("ښه راغلاست" to "kha raagh-laast"),
            "prs" to ("خوش آمدید" to "khosh aa-ma-DEED"), "fa" to ("خوش آمدید" to "khosh aa-ma-DEED"), "hi" to ("स्वागत है" to "swaa-gat hai"),
            "zh-CN" to ("欢迎" to "huān yíng"), "ja" to ("ようこそ" to "yō-ko-so"), "ko" to ("환영합니다" to "hwan-yeong-ham-ni-da"),
            "tr" to ("Hoş geldiniz" to "hosh gel-di-NIZ"), "ru" to ("Добро пожаловать" to "da-BRO pa-ZHA-la-vat"), "pt" to ("Bem-vindo" to "bayn VEEN-doh"), "it" to ("Benvenuto" to "behn-veh-NOO-toh")
        ),
        "nice to meet you" to mapOf(
            "es" to ("Mucho gusto" to "MOO-choh GOOS-toh"),
            "fr" to ("Enchanté" to "ahn-shahn-TAY"),
            "de" to ("Freut mich" to "froyt mish"),
            "ar" to ("تشرفت بمعرفتك" to "ta-shar-RAF-tu bi-ma-ri-FA-tik"),
            "ur" to ("آپ سے مل کر خوشی ہوئی" to "aap se mil kar khu-shee hu-ee"),
            "ps" to ("ستاسو په لیدو خوښ شوم" to "staa-so pa lee-do khosh shom"),
            "prs" to ("از دیدنتان خوشحالم" to "az dee-da-ne-taan khosh-haa-lam"),
            "fa" to ("از آشنایی شما خوشوقتم" to "az aash-naa-yee sho-maa khosh-vaq-tam"),
            "hi" to ("आपसे मिलकर खुशी हुई" to "aap-se mil-kar khu-shee hu-ee"),
            "zh-CN" to ("很高兴认识你" to "hěn gāo xìng rèn shi nǐ"),
            "ja" to ("はじめまして" to "ha-ji-me-ma-shi-te"),
            "ko" to ("만나서 반갑습니다" to "man-na-seo ban-gap-seum-ni-da"),
            "tr" to ("Tanıştığımıza memnun oldum" to "ta-nish-ti-gi-mi-za mem-nun ol-dum"),
            "ru" to ("Приятно познакомиться" to "pri-YAT-na paz-na-KO-mit-sya"),
            "pt" to ("Prazer em conhecê-lo" to "prah-ZEHR em koh-nyeh-SEH-loh"),
            "it" to ("Piacere di conoscerti" to "pyah-CHEH-reh dee koh-NOH-shehr-tee")
        ),
        "where is the airport" to mapOf(
            "es" to ("¿Dónde está el aeropuerto?" to "DOHN-deh ehs-TAH el ah-eh-roh-PWEHR-toh"),
            "fr" to ("Où est l'aéroport ?" to "oo eh lah-eh-roh-POR"),
            "de" to ("Wo ist der Flughafen?" to "voh ist dehr FLOOG-hah-fen"),
            "ar" to ("أين المطار؟" to "AY-na al-ma-TAAR"),
            "ur" to ("ہوائی اڈا کہاں ہے؟" to "ha-waa-ee ad-daa ka-haan hai"),
            "ps" to ("هوایي ډګر چیرته دی؟" to "ha-waa-ee da-gar cheer-ta day"),
            "prs" to ("میدان هوایی کجاست؟" to "may-daan-e ha-waa-ee ku-jaast"),
            "fa" to ("فرودگاه کجاست؟" to "fo-rood-gaah ko-jaast"),
            "hi" to ("हवाई अड्डा कहाँ है?" to "ha-waa-ee ad-daa ka-haan hai"),
            "zh-CN" to ("机场在哪里？" to "jī chǎng zài nǎ lǐ"),
            "ja" to ("空港はどこですか？" to "kū-kō wa do-ko desu ka"),
            "ko" to ("공항이 어디에 있나요?" to "gong-hang-i eo-di-e it-na-yo"),
            "tr" to ("Havalimanı nerede?" to "ha-va-li-ma-ni ne-re-DE"),
            "ru" to ("Где аэропорт?" to "gde a-e-ra-PORT"),
            "pt" to ("Onde fica o aeroporto?" to "OHN-jee FEE-kah oo ah-eh-roh-POR-toh"),
            "it" to ("Dov'è l'aeroporto?" to "doh-VEH lah-eh-roh-POR-toh")
        )
    )

    private fun normalize(text: String): String {
        return text.trim()
            .lowercase()
            .replace(Regex("[?!.,;:\"'¿¡؟،。！？]"), "")
            .replace(Regex("\\s+"), " ")
    }

    fun supportedLanguages(): Set<String> {
        return entries.values.flatMap { it.keys }.toSet() + "en"
    }

    fun translate(text: String, sourceCode: String, targetCode: String): OfflineTranslationMatch? {
        val norm = normalize(text)
        if (norm.isBlank()) return null

        // Direct English -> target
        if (sourceCode.startsWith("en")) {
            val row = entries[norm] ?: return null
            val hit = row[targetCode] ?: row[targetCode.substringBefore("-")]
            if (hit != null) {
                return OfflineTranslationMatch(
                    translatedText = hit.first,
                    pronunciation = hit.second,
                    note = "Offline phrasebook"
                )
            }
        }

        // Reverse lookup: source -> English -> target
        val matchingKey = entries.entries.firstOrNull { (_, map) ->
            val srcVal = map[sourceCode]?.first ?: map[sourceCode.substringBefore("-")]?.first
            srcVal != null && normalize(srcVal) == norm
        }?.key ?: return null

        if (targetCode.startsWith("en")) {
            val display = matchingKey.replaceFirstChar { it.uppercase() }
            return OfflineTranslationMatch(translatedText = display, pronunciation = "", note = "Offline phrasebook")
        }

        val targetRow = entries[matchingKey] ?: return null
        val targetHit = targetRow[targetCode] ?: targetRow[targetCode.substringBefore("-")] ?: return null
        return OfflineTranslationMatch(
            translatedText = targetHit.first,
            pronunciation = targetHit.second,
            note = "Offline phrasebook"
        )
    }

    fun phraseCountFor(langCode: String): Int {
        if (langCode.startsWith("en")) return entries.size
        return entries.values.count { it.containsKey(langCode) || it.containsKey(langCode.substringBefore("-")) }
    }
}
