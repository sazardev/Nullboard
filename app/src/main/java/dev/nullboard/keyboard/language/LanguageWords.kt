package dev.nullboard.keyboard.language

import android.content.Context
import dev.nullboard.keyboard.data.settings.InputLanguage

/**
 * Starter vocabularies per input language, used by the offline suggestion
 * engine. They are deliberately small: the user's own words (learned
 * dictionary and history) always rank first.
 */
object LanguageWords {

    private val spanish = listOf(
        "de", "la", "que", "el", "en", "y", "a", "los", "se", "del", "las", "un",
        "por", "con", "no", "una", "su", "para", "es", "al", "lo", "como", "más",
        "pero", "sus", "le", "ya", "o", "este", "sí", "porque", "esta", "entre",
        "cuando", "muy", "sin", "sobre", "también", "me", "hasta", "hay", "donde",
        "quien", "desde", "todo", "nos", "durante", "todos", "uno", "les", "ni",
        "contra", "otros", "ese", "eso", "ante", "ellos", "esto", "mí", "antes",
        "algunos", "qué", "unos", "yo", "otro", "otra", "él", "tanto", "esa",
        "estos", "mucho", "quienes", "nada", "muchos", "cual", "poco", "ella",
        "estar", "estas", "algunas", "algo", "nosotros", "mi", "mis", "tú", "te",
        "ti", "tu", "tus", "ellas", "os", "mío", "mía", "tuyo", "suyo", "nuestro",
        "hola", "gracias", "por favor", "buenos", "buenas", "tardes",
        "noches", "adiós", "luego", "mañana", "hoy", "ayer", "bien", "mal",
        "bueno", "mala", "grande", "pequeño", "nuevo", "tiempo", "año", "años",
        "día", "días", "semana", "mes", "hora", "casa", "trabajo", "mundo",
        "vida", "gente", "persona", "mujer", "hombre", "niño", "niña", "amigo",
        "amiga", "familia", "ciudad", "país", "lugar", "manera", "forma", "parte",
        "cosa", "cosas", "agua", "comida", "escuela", "amor", "feliz", "triste",
        "bonito", "gato", "perro", "hola qué tal", "mucho gusto",
        "vale", "entonces", "quiero", "puedo", "tengo", "hacer", "decir", "saber",
        "vamos", "está", "estoy", "estás", "ser", "tener", "ir", "ver", "venir",
        "dar", "poner", "salir", "llegar", "pasar", "quedar", "hablar", "escribir",
        "leer", "comer", "beber", "dormir", "trabajar", "jugar", "pensar",
        "sentir", "mirar", "escuchar", "entender", "aprender", "abrir", "cerrar",
        "vivir", "amar", "querer", "deber", "poder", "minuto", "segundo", "momento",
        // Everyday phrases and words a Spanish keyboard should finish first.
        "buenos días", "muchas gracias", "feliz cumpleaños", "cómo estás",
        "hasta luego", "buen provecho", "de nada", "con permiso", "por cierto",
        "sin embargo", "además", "mientras", "aunque", "ojalá", "a veces",
        "hambre", "sed", "cansado", "cansada", "contento", "contenta",
        "enfadado", "preocupado", "seguro", "listo", "temprano", "pronto",
        "después", "ahora mismo", "aquí", "ahí", "allí", "cerca", "lejos",
        "dentro", "fuera", "encima", "debajo", "siempre", "nunca", "ya voy",
        "tengo que", "voy a", "hay que", "se me", "da igual", "claro que sí",
    )

    private val english = listOf(
        "the", "be", "to", "of", "and", "a", "in", "that", "have", "it", "for",
        "not", "on", "with", "he", "as", "you", "do", "at", "this", "but", "his",
        "by", "from", "they", "we", "say", "her", "she", "or", "an", "will", "my",
        "one", "all", "would", "there", "their", "what", "so", "up", "out", "if",
        "about", "who", "get", "which", "go", "me", "when", "make", "can", "like",
        "time", "no", "just", "him", "know", "take", "people", "into", "year",
        "your", "good", "some", "could", "them", "see", "other", "than", "then",
        "now", "look", "only", "come", "over", "think", "also", "back", "after",
        "use", "two", "how", "our", "work", "first", "well", "way", "even", "new",
        "want", "because", "any", "these", "give", "day", "most", "us", "is",
        "are", "was", "were", "been", "has", "had", "did", "done", "hello",
        "thanks", "please", "good morning", "good night", "goodbye", "yes",
        "maybe", "today", "tomorrow", "yesterday", "friend", "family", "house",
        "home", "water", "food", "school", "city", "country", "love", "happy",
        "sad", "beautiful", "big", "small", "cat", "dog", "how are you",
        "going", "need", "feel", "find", "tell", "ask", "seem", "try", "leave",
        "call", "keep", "let", "put", "mean", "become", "show", "hear", "play",
        "run", "move", "live", "believe", "hold", "bring", "happen", "write",
        "provide", "sit", "stand", "lose", "pay", "meet", "include", "continue",
        "learn", "change", "lead", "understand", "watch", "follow", "stop",
        "create", "speak", "read", "spend", "grow", "open", "walk", "win",
        "offer", "remember", "consider", "appear", "buy", "wait", "serve", "die",
        "send", "expect", "build", "stay", "fall", "cut", "reach",
    )

    private val french = listOf(
        "le", "la", "les", "de", "des", "du", "un", "une", "et", "en", "est",
        "que", "qui", "dans", "pour", "pas", "sur", "au", "avec", "ce", "il",
        "elle", "je", "tu", "nous", "vous", "ils", "elles", "son", "sa", "ses",
        "mon", "ma", "mes", "ton", "ta", "tes", "notre", "votre", "leur", "leurs",
        "à", "par", "plus", "mais", "ou", "où", "donc", "ne", "se", "y", "été",
        "avoir", "être", "faire", "dire", "pouvoir", "vouloir", "savoir", "voir",
        "manger", "boire", "aller", "venir", "prendre", "donner", "parler",
        "lire", "écrire", "aimer", "temps", "jour", "nuit", "matin", "soir",
        "hier", "aujourd'hui", "demain", "maison", "travail", "monde", "vie",
        "gens", "personne", "femme", "homme", "enfant", "ami", "amie", "famille",
        "ville", "pays", "chose", "choses", "bonjour", "merci",
        "s'il vous plaît", "bonsoir", "salut", "au revoir", "oui", "non",
        "peut-être", "bien", "mal", "bon", "mauvais", "grand", "petit", "nouveau",
        "beau", "heureux", "triste", "chat", "chien", "eau", "nourriture",
        "école", "amour",
        "suis", "es", "sommes", "êtes", "sont", "ai", "as", "avons", "avez",
        "ont", "vais", "vas", "allons", "allez", "vont", "peux", "peut",
        "pouvons", "voulez", "veut", "sais", "sait", "vois", "voit", "mange",
        "bois", "prends", "donne", "parle", "lis", "écris", "aime",
        "merci beaucoup", "bonne journée", "bonne nuit", "à bientôt",
        "excusez-moi", "pardon",
    )

    private val italian = listOf(
        "il", "lo", "la", "i", "gli", "le", "di", "del", "della", "dei",
        "delle", "un", "uno", "una", "e", "è", "che", "chi", "in", "per", "non",
        "su", "con", "questo", "questa", "io", "tu", "lui", "lei", "noi", "voi",
        "loro", "mio", "mia", "tuo", "tua", "suo", "sua", "nostro", "vostra",
        "a", "da", "più", "ma", "o", "dove", "quindi", "se", "mi", "ti", "ci",
        "vi", "essere", "avere", "fare", "dire", "potere", "volere", "sapere",
        "vedere", "mangiare", "bere", "andare", "venire", "prendere", "dare",
        "parlare", "leggere", "scrivere", "amare", "tempo", "giorno", "notte",
        "mattina", "sera", "ieri", "oggi", "domani", "casa", "lavoro", "mondo",
        "vita", "gente", "persona", "donna", "uomo", "bambino", "amico", "amica",
        "famiglia", "città", "paese", "cosa", "cose", "ciao", "grazie",
        "per favore", "buongiorno", "buonasera", "arrivederci", "sì", "no",
        "forse", "bene", "male", "buono", "cattivo", "grande", "piccolo",
        "nuovo", "bello", "felice", "triste", "gatto", "cane", "acqua", "cibo",
        "scuola", "amore",
        "sono", "sei", "siamo", "siete", "ho", "hai", "abbiamo", "avete",
        "hanno", "vado", "vai", "andiamo", "vengono", "posso", "può", "voglio",
        "vuole", "so", "sa", "vedo", "vede", "mangio", "bevo", "prendo", "do",
        "parlo", "leggo", "scrivo", "amo", "grazie mille", "buonanotte",
        "a presto", "scusa", "per piacere",
    )

    private val japanese = listOf(
        "こんにちは", "ありがとう", "おはよう", "こんばんは", "さようなら",
        "すみません", "おねがい", "はい", "いいえ", "だいじょうぶ", "たべる",
        "のむ", "いく", "くる", "みる", "きく", "はなす", "よむ", "かく",
        "しごと", "がっこう", "でんしゃ", "みず", "ごはん", "ともだち",
        "せんせい", "にほんご", "きょう", "あした", "きのう", "いま", "とき",
        "ひと", "こと", "もの", "ところ", "なに", "だれ", "どこ", "いつ",
        "なぜ", "とても", "すき", "きらい", "おいしい", "たのしい", "かわいい",
        "げんき", "あめ", "そら", "うみ", "やま", "かわ", "ねこ", "いぬ",
        "でんわ", "でんき", "くるま", "いえ", "かぞく", "せかい", "にほん",
        "だいすき", "がんばって",
    )

    private val chinese = listOf(
        "你好", "谢谢", "再见", "中国", "中文", "我们", "什么", "怎么", "可以",
        "对不起", "没关系", "是", "不", "的", "我", "你", "他", "她", "好",
        "人", "大", "小", "中", "国", "天", "日", "月", "年", "时间", "朋友",
        "学校", "家", "水", "饭", "爱", "快乐", "今天", "明天", "昨天", "老师",
        "学生", "工作", "世界", "电话", "电脑", "喜欢", "好吃", "漂亮", "猫",
        "狗", "山", "海", "雨", "天气", "早上好", "晚安", "请问",
    )

    private val korean = listOf(
        "안녕하세요", "감사합니다", "고마워", "미안해", "괜찮아", "네", "아니요",
        "좋아", "싫어", "먹다", "마시다", "가다", "오다", "보다", "듣다",
        "말하다", "읽다", "쓰다", "사람", "시간", "오늘", "내일", "어제",
        "학교", "집", "물", "밥", "친구", "선생님", "한국어", "사랑", "행복",
        "안녕", "잘 자", "맛있다", "예쁘다", "고양이", "강아지", "산", "바다",
        "비", "날씨", "전화", "컴퓨터", "가족", "세계", "좋아해", "괜찮습니다",
    )

    fun words(language: InputLanguage): List<String> = when (language) {
        InputLanguage.Spanish -> spanish
        InputLanguage.English -> english
        InputLanguage.French -> french
        InputLanguage.Italian -> italian
        InputLanguage.Japanese -> japanese
        InputLanguage.Chinese -> chinese
        InputLanguage.Korean -> korean
    }

    /**
     * Curated starter list first (most common words), then the bundled large
     * word bank (assets), when the language has one. The engine ranks by list
     * position, so "amor" must beat obscure alphabetical neighbours.
     */
    fun load(context: Context, language: InputLanguage): List<String> {
        val asset = when (language) {
            InputLanguage.Spanish -> "words/es.txt"
            InputLanguage.English -> "words/en.txt"
            InputLanguage.French -> "words/fr.txt"
            InputLanguage.Italian -> "words/it.txt"
            else -> return words(language)
        }
        val fromAsset = runCatching {
            context.assets.open(asset).bufferedReader().use { it.readLines() }
        }.getOrDefault(emptyList())
        return (words(language) + fromAsset).distinct()
    }
}
