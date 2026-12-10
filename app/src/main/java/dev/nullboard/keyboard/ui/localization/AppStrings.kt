package dev.nullboard.keyboard.ui.localization

import androidx.compose.runtime.compositionLocalOf
import dev.nullboard.keyboard.data.settings.UiLanguage
import java.util.Locale

/**
 * Every user-visible string, in Spanish (source), English, French, Italian
 * and Portuguese. Provided through [LocalAppStrings]; the keyboard controller
 * resolves it from the same settings for its status messages.
 */
data class AppStrings(
    val languageCode: String,
    val tagline: String,
    val appearance: String,
    val theme: String,
    val followSystem: String,
    val followSystemSub: String,
    val accent: String,
    val keyShape: String,
    val keyHeight: String,
    val numberRow: String,
    val keyBorders: String,
    val positionSize: String,
    val keyboardMode: String,
    val keyboardWidth: String,
    val tabletLayout: String,
    val keySpacing: String,
    val typography: String,
    val font: String,
    val fontSize: String,
    val soundVibration: String,
    val keySound: String,
    val volume: String,
    val vibration: String,
    val intensity: String,
    val writing: String,
    val uiLanguage: String,
    val inputLanguage: String,
    val inputLanguageNote: String,
    val layout: String,
    val suggestions: String,
    val visibleSuggestions: String,
    val autoCapitalize: String,
    val doubleSpacePeriod: String,
    val autoCorrect: String,
    val autoCorrectSub: String,
    val nextWord: String,
    val nextWordSub: String,
    val swipeTyping: String,
    val swipeTypingSub: String,
    val historyClipboard: String,
    val keepHistory: String,
    val keepHistorySub: String,
    val readClipboard: String,
    val historyLimit: String,
    val historyLimitTemplate: String,
    val clearHistory: String,
    val historySavedTemplate: String,
    val localLearning: String,
    val learnWords: String,
    val learnWordsSub: String,
    val learnContext: String,
    val learnContextSub: String,
    val dictionaryLimit: String,
    val dictionaryLimitTemplate: String,
    val clearLearned: String,
    val learnedSavedTemplate: String,
    val clearContext: String,
    val contextPatternsTemplate: String,
    val clearInkTemplates: String,
    val inkCharsTemplate: String,
    val tipsAi: String,
    val aiLearnedTemplate: String,
    val topWordTemplate: String,
    val tipLongPress: String,
    val tipSwipePad: String,
    val tipPrediction: String,
    val aiVoice: String,
    val localAi: String,
    val localAiSub: String,
    val aiEngine: String,
    val voiceDictation: String,
    val voiceEngine: String,
    val micGranted: String,
    val micAllow: String,
    val micReadySub: String,
    val micNeededSub: String,
    val integrations: String,
    val integrationsGif: String,
    val integrationsPluggable: String,
    val integrationsEmoji: String,
    val privacy: String,
    val privacyNoInternet: String,
    val privacyPassword: String,
    val privacyInk: String,
    val incognito: String,
    val incognitoSub: String,
    val clearAllLearned: String,
    val clearAllLearnedSub: String,
    val backupsNote: String,
    val resetAllSettings: String,
    val updates: String,
    val checkOnOpen: String,
    val checkOnOpenSub: String,
    val checkNow: String,
    val searching: String,
    val searchingShort: String,
    val updateFailed: String,
    val newVersionTemplate: String,
    val upToDateTemplate: String,
    val downloadInstallTemplate: String,
    val downloadInstallSub: String,
    val downloading: String,
    val downloadError: String,
    val openingInstaller: String,
    val allowUnknownSources: String,
    val diagnostics: String,
    val copyReport: String,
    val copyReportSub: String,
    val clearLog: String,
    val noEvents: String,
    val about: String,
    val aboutVersion: String,
    val aboutStack: String,
    val preview: String,
    val setupWelcome: String,
    val setupIntro: String,
    val step1Title: String,
    val step1Pending: String,
    val stepDone: String,
    val actionActivate: String,
    val step2Title: String,
    val step2Pending: String,
    val stepSelected: String,
    val actionChoose: String,
    val step3Title: String,
    val step3Pending: String,
    val stepGranted: String,
    val actionAllow: String,
    val actionReady: String,
    val startUsing: String,
    val skipForNow: String,
    val listening: String,
    val historyEmpty: String,
    val paste: String,
    val saveClip: String,
    val copy: String,
    val cut: String,
    val selectAll: String,
    val remember: String,
    val listen: String,
    val translate: String,
    val msgClipboardEmpty: String,
    val msgSavedClip: String,
    val msgRemembered: String,
    val msgNothingToRemember: String,
    val msgNothingToCopy: String,
    val msgCopied: String,
    val msgCouldNotCopy: String,
    val msgSelectToCut: String,
    val msgCouldNotCut: String,
    val msgCut: String,
    val msgNothingToRewrite: String,
    val msgSensitiveField: String,
    val msgIncognitoBlocked: String,
    val msgAiDisabled: String,
    val msgVoiceDisabled: String,
    val msgMicGuide: String,
    val msgEngineUnavailableTemplate: String,
    val msgSpeaking: String,
    val msgNothingToSpeak: String,
    val msgNothingToTranslate: String,
    val voiceErrAudio: String,
    val voiceErrPermission: String,
    val voiceErrNetwork: String,
    val voiceErrNoMatch: String,
    val voiceErrBusy: String,
    val voiceErrServer: String,
    val voiceErrTimeout: String,
    val voiceErrClient: String,
    val voiceErrGenericTemplate: String,
    val emojiSuggested: String,
    val emojiRecents: String,
    val catFaces: String,
    val catGestures: String,
    val catAnimals: String,
    val catFood: String,
    val catObjects: String,
    val catSymbols: String,
    val catFlags: String,
    val spacingVertical: String,
    val spacingPreset: String,
    val previewLive: String,
    val previewTapHint: String,
    val previewPlaceholder: String,
    val previewClear: String,
    val downloadLatest: String,
    val downloadLatestSub: String,
) {
    fun historyLimitValue(count: Int): String = historyLimitTemplate.replace("%d", count.toString())
    fun dictionaryLimitValue(count: Int): String = dictionaryLimitTemplate.replace("%d", count.toString())
    fun historySaved(count: Int): String = historySavedTemplate.replace("%d", count.toString())
    fun learnedSaved(count: Int): String = learnedSavedTemplate.replace("%d", count.toString())
    fun contextPatterns(count: Int): String = contextPatternsTemplate.replace("%d", count.toString())
    fun inkChars(count: Int): String = inkCharsTemplate.replace("%d", count.toString())
    fun aiLearned(patterns: Int, words: Int): String =
        aiLearnedTemplate.replaceFirst("%d", patterns.toString()).replaceFirst("%d", words.toString())
    fun topWord(word: String, count: Int): String =
        topWordTemplate.replace("%s", word).replace("%d", count.toString())
    fun newVersion(version: String): String = newVersionTemplate.replace("%s", version)
    fun upToDate(version: String): String = upToDateTemplate.replace("%s", version)
    fun downloadInstall(version: String): String = downloadInstallTemplate.replace("%s", version)
    fun engineUnavailable(name: String): String = msgEngineUnavailableTemplate.replace("%s", name)

    /** SpeechRecognizer error codes (1..9), see android.speech.SpeechRecognizer. */
    fun voiceError(code: Int): String = when (code) {
        1, 2 -> voiceErrNetwork
        3 -> voiceErrAudio
        4 -> voiceErrServer
        5 -> voiceErrClient
        6 -> voiceErrTimeout
        7 -> voiceErrNoMatch
        8 -> voiceErrBusy
        9 -> voiceErrPermission
        else -> voiceErrGenericTemplate.replace("%d", code.toString())
    }

    fun emojiCategory(canonicalName: String): String = when (canonicalName) {
        "Sugeridos" -> emojiSuggested
        "Recientes" -> emojiRecents
        "Caras" -> catFaces
        "Gestos" -> catGestures
        "Animales" -> catAnimals
        "Comida" -> catFood
        "Objetos" -> catObjects
        "Símbolos" -> catSymbols
        "Banderas" -> catFlags
        else -> canonicalName
    }

    fun spacingPresetLabels(): List<String> = when (languageCode) {
        "en" -> listOf("Compact", "Normal", "Wide", "Extra wide")
        "fr" -> listOf("Compact", "Normal", "Large", "Très large")
        "it" -> listOf("Compatto", "Normale", "Ampio", "Molto ampio")
        "pt" -> listOf("Compacto", "Normal", "Amplo", "Muito amplo")
        else -> listOf("Compacto", "Normal", "Amplio", "Muy amplio")
    }

    fun themeLabels(): List<String> = when (languageCode) {
        "en" -> listOf("Mono dark", "Mono light", "Paper", "High contrast")
        "fr" -> listOf("Mono sombre", "Mono clair", "Papier", "Contraste élevé")
        "it" -> listOf("Mono scuro", "Mono chiaro", "Carta", "Contrasto elevato")
        "pt" -> listOf("Mono escuro", "Mono claro", "Papel", "Alto contraste")
        else -> listOf("Mono oscuro", "Mono claro", "Papel", "Alto contraste")
    }

    fun accentLabels(): List<String> = when (languageCode) {
        "en" -> listOf("Nothing Red", "Mono", "Graphite", "Amber", "Mint")
        "fr" -> listOf("Rouge Nothing", "Mono", "Graphite", "Ambre", "Menthe")
        "it" -> listOf("Rosso Nothing", "Mono", "Grafite", "Ambra", "Menta")
        "pt" -> listOf("Vermelho Nothing", "Mono", "Grafite", "Âmbar", "Menta")
        else -> listOf("Rojo Nothing", "Mono", "Grafito", "Ámbar", "Menta")
    }

    fun keyShapeLabels(): List<String> = when (languageCode) {
        "en" -> listOf("Squircle", "Rounded", "Square")
        "fr" -> listOf("Squircle", "Arrondie", "Carrée")
        "it" -> listOf("Squircle", "Arrotondata", "Quadrata")
        "pt" -> listOf("Squircle", "Arredondada", "Quadrada")
        else -> listOf("Squircle", "Redondeada", "Cuadrada")
    }

    fun keyboardModeLabels(): List<String> = when (languageCode) {
        "en" -> listOf("Normal", "One-handed · left", "One-handed · right", "Floating")
        "fr" -> listOf("Normal", "Une main · gauche", "Une main · droite", "Flottant")
        "it" -> listOf("Normale", "Una mano · sin.", "Una mano · des.", "Galleggiante")
        "pt" -> listOf("Normal", "Uma mão · esq.", "Uma mão · dir.", "Flutuante")
        else -> listOf("Normal", "Una mano · izq.", "Una mano · der.", "Flotante")
    }

    fun tabletLayoutLabels(): List<String> = when (languageCode) {
        "en" -> listOf("Auto", "Full width", "Split")
        "fr" -> listOf("Automatique", "Pleine largeur", "Divisé")
        "it" -> listOf("Automatico", "Larghezza completa", "Diviso")
        "pt" -> listOf("Automático", "Largura total", "Dividido")
        else -> listOf("Automático", "Ancho completo", "Dividido")
    }

    fun fontLabels(): List<String> = when (languageCode) {
        "en" -> listOf("Monospace", "Sans", "Serif", "Cursive")
        "fr" -> listOf("Monospace", "Sans", "Serif", "Manuscrite")
        "it" -> listOf("Monospaziata", "Sans", "Serif", "Corsivo")
        "pt" -> listOf("Monoespaçada", "Sans", "Serif", "Cursiva")
        else -> listOf("Monoespaciada", "Sans", "Serif", "Cursiva")
    }

    fun layoutLabels(): List<String> = when (languageCode) {
        "en" -> listOf("QWERTY", "Spanish QWERTY", "AZERTY", "QWERTZ", "Dvorak")
        "fr" -> listOf("QWERTY", "QWERTY espagnol", "AZERTY", "QWERTZ", "Dvorak")
        "it" -> listOf("QWERTY", "QWERTY spagnolo", "AZERTY", "QWERTZ", "Dvorak")
        "pt" -> listOf("QWERTY", "QWERTY espanhol", "AZERTY", "QWERTZ", "Dvorak")
        else -> listOf("QWERTY", "QWERTY español", "AZERTY", "QWERTZ", "Dvorak")
    }

    fun aiEngineLabels(): List<String> = when (languageCode) {
        "en" -> listOf("Offline heuristic", "Llama.cpp (not installed)")
        "fr" -> listOf("Heuristique hors ligne", "Llama.cpp (non installé)")
        "it" -> listOf("Euristico offline", "Llama.cpp (non installato)")
        "pt" -> listOf("Heurístico offline", "Llama.cpp (não instalado)")
        else -> listOf("Heurístico offline", "Llama.cpp (no instalado)")
    }

    fun voiceEngineLabels(): List<String> = when (languageCode) {
        "en" -> listOf("System voice", "Whisper.cpp (not installed)")
        "fr" -> listOf("Voix du système", "Whisper.cpp (non installé)")
        "it" -> listOf("Voce di sistema", "Whisper.cpp (non installato)")
        "pt" -> listOf("Voz do sistema", "Whisper.cpp (não instalado)")
        else -> listOf("Voz del sistema", "Whisper.cpp (no instalado)")
    }

    companion object {
        fun resolve(setting: UiLanguage, systemLocale: Locale): AppStrings {
            val code = when (setting) {
                UiLanguage.System -> when (systemLocale.language) {
                    "en", "fr", "it", "pt" -> systemLocale.language
                    else -> "es"
                }
                else -> setting.code
            }
            return forCode(code)
        }

        fun forCode(code: String): AppStrings = when (code) {
            "en" -> english()
            "fr" -> french()
            "it" -> italian()
            "pt" -> portuguese()
            else -> spanish()
        }

        fun spanish() = AppStrings(
            languageCode = "es",
            tagline = "Teclado minimalista · privado · configurable",
            appearance = "Apariencia", theme = "Tema", followSystem = "Seguir al sistema",
            followSystemSub = "Alterna claro/oscuro con Android", accent = "Acento",
            keyShape = "Forma de tecla", keyHeight = "Altura de tecla", numberRow = "Fila de números",
            keyBorders = "Bordes de tecla", positionSize = "Posición y tamaño", keyboardMode = "Modo de teclado",
            keyboardWidth = "Ancho del teclado", tabletLayout = "Diseño en tableta", keySpacing = "Espacio horizontal",
            typography = "Tipografía", font = "Fuente", fontSize = "Tamaño de letra",
            soundVibration = "Sonido y vibración", keySound = "Sonido de tecla", volume = "Volumen",
            vibration = "Vibración", intensity = "Intensidad", writing = "Escritura",
            uiLanguage = "Idioma de la interfaz", inputLanguage = "Idioma de entrada",
            inputLanguageNote = "Japonés: kana directo (sin conversión a kanji). Coreano: composición de hangul. Chino: diccionario pinyin básico integrado. La conversión completa necesita motores adicionales.",
            layout = "Distribución", suggestions = "Sugerencias", visibleSuggestions = "Sugerencias visibles",
            autoCapitalize = "Mayúscula automática", doubleSpacePeriod = "Doble espacio → punto",
            autoCorrect = "Autocorrección", autoCorrectSub = "Solo palabras desconocidas a un error de distancia",
            nextWord = "Predecir siguiente palabra", nextWordSub = "Aprende de tus frases del historial, todo local",
            swipeTyping = "Deslizar para escribir",
            swipeTypingSub = "Traza una palabra sobre las letras; no en chino/coreano ni en modo dividido",
            historyClipboard = "Historial y portapapeles", keepHistory = "Guardar historial de escritura",
            keepHistorySub = "Solo en el almacenamiento privado de la app", readClipboard = "Leer portapapeles",
            historyLimit = "Límite de historial", historyLimitTemplate = "%d entradas", clearHistory = "Borrar historial",
            historySavedTemplate = "%d entradas guardadas", localLearning = "Aprendizaje local",
            learnWords = "Aprender al escribir",
            learnWordsSub = "Tus palabras mejoran las sugerencias; nunca salen del dispositivo",
            learnContext = "Aprender contexto",
            learnContextSub = "Pares y tríos de palabras para predecir la siguiente",
            dictionaryLimit = "Límite del diccionario", dictionaryLimitTemplate = "%d palabras",
            clearLearned = "Borrar palabras aprendidas", learnedSavedTemplate = "%d palabras guardadas",
            clearContext = "Borrar contexto aprendido", contextPatternsTemplate = "%d patrones de IA local",
            clearInkTemplates = "Borrar plantillas de escritura", inkCharsTemplate = "%d caracteres dibujados",
            tipsAi = "Trucos e IA local",
            aiLearnedTemplate = "Tu IA local ha aprendido %d patrones de contexto y %d palabras. Todo se queda en el dispositivo.",
            topWordTemplate = "Palabra más usada: «%s» (%d veces).",
            tipLongPress = "Mantén una tecla para acentos y variantes; doble espacio añade un punto.",
            tipSwipePad = "Desliza sobre las letras para escribir; el icono del lápiz abre el pad de escritura a mano.",
            tipPrediction = "La predicción de la siguiente palabra usa tu historial y lo que aprendes aquí.",
            aiVoice = "IA y voz", localAi = "IA local",
            localAiSub = "Sugerencias y reescritura sin salir del dispositivo", aiEngine = "Motor de IA",
            voiceDictation = "Dictado por voz", voiceEngine = "Motor de voz",
            micGranted = "Micrófono concedido", micAllow = "Permitir micrófono",
            micReadySub = "El dictado está listo",
            micNeededSub = "Necesario para dictar; el audio se procesa en el dispositivo",
            integrations = "Integraciones",
            integrationsGif = "GIFs y stickers: la interfaz GifProvider está preparada, pero no se incluye ningún proveedor para mantener la app 100 % offline. Puedes añadir uno local o uno online explícito.",
            integrationsPluggable = "IA y voz son pluggables: nuevos motores en los paquetes ai y voice sin tocar la UI.",
            integrationsEmoji = "Emojis incluidos con categorías y recientes.",
            privacy = "Privacidad",
            privacyNoInternet = "Sin permiso de INTERNET. Nada sale de este dispositivo: ni texto, ni audio, ni estadísticas.",
            privacyPassword = "En campos de contraseña no se guardan palabras, historial ni sugerencias.",
            privacyInk = "Los trazos de escritura a mano se guardan normalizados en el almacenamiento privado y puedes borrarlos desde aquí.",
            incognito = "Modo incógnito", incognitoSub = "No guarda ni aprende nada de lo que escribes",
            clearAllLearned = "Borrar todo lo aprendido", clearAllLearnedSub = "Historial, diccionario, contexto y trazos",
            backupsNote = "Copias de seguridad desactivadas. El historial vive en SharedPreferences privado y puedes borrarlo cuando quieras.",
            resetAllSettings = "Restablecer todos los ajustes", updates = "Actualizaciones",
            checkOnOpen = "Buscar al abrir la app", checkOnOpenSub = "Consulta GitHub; la instalación la confirmas tú",
            checkNow = "Buscar actualización ahora", searching = "Buscando en GitHub…", searchingShort = "Buscando…",
            updateFailed = "No se pudo consultar GitHub", newVersionTemplate = "Nueva versión: %s",
            upToDateTemplate = "Al día · %s", downloadInstallTemplate = "Descargar e instalar %s",
            downloadInstallSub = "Se abrirá el instalador de Android", downloading = "Descargando…",
            downloadError = "Error al descargar", openingInstaller = "Abriendo instalador…",
            allowUnknownSources = "Permite instalar apps desconocidas",
            diagnostics = "Diagnóstico", copyReport = "Copiar informe",
            copyReportSub = "Comprobaciones y registro reciente, sin texto escrito",
            clearLog = "Limpiar registro", noEvents = "Sin eventos todavía.",
            about = "Acerca de", aboutVersion = "Nullboard 0.3.0 · Código abierto bajo licencia Apache-2.0.",
            aboutStack = "Kotlin + Jetpack Compose. Sin anuncios, sin cuentas, sin telemetría.",
            preview = "Vista previa", setupWelcome = "Bienvenido a Nullboard",
            setupIntro = "Tres pasos y listo. Todo se queda en tu dispositivo.",
            step1Title = "Activar el teclado", step1Pending = "Añádelo como teclado del sistema",
            stepDone = "Activado", actionActivate = "Activar", step2Title = "Elegirlo como entrada",
            step2Pending = "Elige Nullboard en el selector", stepSelected = "Seleccionado", actionChoose = "Elegir",
            step3Title = "Micrófono (opcional)", step3Pending = "Solo para dictado, en el dispositivo",
            stepGranted = "Concedido", actionAllow = "Permitir", actionReady = "Listo",
            startUsing = "Empezar a usar Nullboard", skipForNow = "Omitir por ahora",
            listening = "Escuchando…", historyEmpty = "Historial vacío", paste = "Pegar", saveClip = "Guardar clip",
            copy = "Copiar", cut = "Cortar", selectAll = "Seleccionar todo", remember = "Recordar",
            listen = "Escuchar", translate = "Traducir", msgClipboardEmpty = "Portapapeles vacío",
            msgSavedClip = "Clip guardado", msgRemembered = "Recordado", msgNothingToRemember = "Nada que recordar",
            msgNothingToCopy = "Nada que copiar", msgCopied = "Copiado", msgCouldNotCopy = "No se pudo copiar",
            msgSelectToCut = "Selecciona texto para cortar", msgCouldNotCut = "No se pudo cortar", msgCut = "Cortado",
            msgNothingToRewrite = "Nada que reescribir", msgSensitiveField = "Campo sensible",
            msgIncognitoBlocked = "No se guarda en modo incógnito", msgAiDisabled = "IA desactivada en ajustes",
            msgVoiceDisabled = "Voz desactivada en ajustes", msgMicGuide = "Concede el micrófono en Nullboard › Ajustes",
            msgEngineUnavailableTemplate = "%s no disponible", msgSpeaking = "Leyendo en voz alta…",
            msgNothingToSpeak = "Nada que leer", msgNothingToTranslate = "Nada que traducir",
            voiceErrAudio = "Error de audio", voiceErrPermission = "Permiso de micrófono denegado",
            voiceErrNetwork = "El reconocedor intentó usar la red", voiceErrNoMatch = "No se entendió",
            voiceErrBusy = "Reconocedor ocupado", voiceErrServer = "Error del servicio de voz",
            voiceErrTimeout = "Sin voz detectada", voiceErrClient = "Error del cliente de voz",
            voiceErrGenericTemplate = "Error de voz (%d)",
            emojiSuggested = "Sugeridos", emojiRecents = "Recientes", catFaces = "Caras", catGestures = "Gestos",
            catAnimals = "Animales", catFood = "Comida", catObjects = "Objetos", catSymbols = "Símbolos",
            catFlags = "Banderas",
            spacingVertical = "Espacio vertical", spacingPreset = "Espaciado rápido",
            previewLive = "Vista previa en vivo", previewTapHint = "Toca las teclas para probarlas",
            previewPlaceholder = "Empieza a escribir…", previewClear = "Borrar muestra",
            downloadLatest = "Descargar APK (última versión)",
            downloadLatestSub = "Un solo archivo, todo incluido",
        )

        fun english() = AppStrings(
            languageCode = "en",
            tagline = "Minimalist keyboard · private · configurable",
            appearance = "Appearance", theme = "Theme", followSystem = "Follow system",
            followSystemSub = "Switch light/dark with Android", accent = "Accent",
            keyShape = "Key shape", keyHeight = "Key height", numberRow = "Number row",
            keyBorders = "Key borders", positionSize = "Position and size", keyboardMode = "Keyboard mode",
            keyboardWidth = "Keyboard width", tabletLayout = "Tablet layout", keySpacing = "Horizontal spacing",
            typography = "Typography", font = "Font", fontSize = "Font size",
            soundVibration = "Sound and vibration", keySound = "Key sound", volume = "Volume",
            vibration = "Vibration", intensity = "Strength", writing = "Writing",
            uiLanguage = "Interface language", inputLanguage = "Input language",
            inputLanguageNote = "Japanese: direct kana (no kanji conversion). Korean: hangul composition. Chinese: built-in basic pinyin dictionary. Full conversion needs additional engines.",
            layout = "Layout", suggestions = "Suggestions", visibleSuggestions = "Visible suggestions",
            autoCapitalize = "Auto-capitalize", doubleSpacePeriod = "Double space → period",
            autoCorrect = "Auto-correct", autoCorrectSub = "Only unknown words one edit away",
            nextWord = "Predict next word", nextWordSub = "Learns from your history phrases, fully local",
            swipeTyping = "Swipe typing",
            swipeTypingSub = "Trace a word over the letters; not in Chinese/Korean or split mode",
            historyClipboard = "History and clipboard", keepHistory = "Save typing history",
            keepHistorySub = "Only in the app's private storage", readClipboard = "Read clipboard",
            historyLimit = "History limit", historyLimitTemplate = "%d entries", clearHistory = "Clear history",
            historySavedTemplate = "%d entries saved", localLearning = "Local learning",
            learnWords = "Learn as you type",
            learnWordsSub = "Your words improve suggestions; they never leave the device",
            learnContext = "Learn context",
            learnContextSub = "Word pairs and triples to predict the next word",
            dictionaryLimit = "Dictionary limit", dictionaryLimitTemplate = "%d words",
            clearLearned = "Clear learned words", learnedSavedTemplate = "%d words saved",
            clearContext = "Clear learned context", contextPatternsTemplate = "%d local AI patterns",
            clearInkTemplates = "Clear writing templates", inkCharsTemplate = "%d drawn characters",
            tipsAi = "Tips and local AI",
            aiLearnedTemplate = "Your local AI learned %d context patterns and %d words. Everything stays on the device.",
            topWordTemplate = "Most used word: \"%s\" (%d times).",
            tipLongPress = "Long-press a key for accents and variants; double space adds a period.",
            tipSwipePad = "Swipe over the letters to type; the pencil icon opens the handwriting pad.",
            tipPrediction = "Next-word prediction uses your history and what you learn here.",
            aiVoice = "AI and voice", localAi = "Local AI",
            localAiSub = "Suggestions and rewriting without leaving the device", aiEngine = "AI engine",
            voiceDictation = "Voice dictation", voiceEngine = "Voice engine",
            micGranted = "Microphone granted", micAllow = "Allow microphone",
            micReadySub = "Dictation is ready",
            micNeededSub = "Needed for dictation; audio is processed on the device",
            integrations = "Integrations",
            integrationsGif = "GIFs and stickers: the GifProvider interface is ready, but no provider is included to keep the app 100% offline. You can add a local one or an explicit online one.",
            integrationsPluggable = "AI and voice are pluggable: new engines in the ai and voice packages without touching the UI.",
            integrationsEmoji = "Emojis included with categories and recents.",
            privacy = "Privacy",
            privacyNoInternet = "No INTERNET permission. Nothing leaves this device: no text, audio or statistics.",
            privacyPassword = "In password fields no words, history or suggestions are stored.",
            privacyInk = "Handwriting strokes are stored normalized in private storage and can be deleted here.",
            incognito = "Incognito mode", incognitoSub = "Stores and learns nothing from what you type",
            clearAllLearned = "Clear everything learned", clearAllLearnedSub = "History, dictionary, context and strokes",
            backupsNote = "Backups disabled. History lives in private SharedPreferences and can be deleted anytime.",
            resetAllSettings = "Reset all settings", updates = "Updates",
            checkOnOpen = "Check when opening the app", checkOnOpenSub = "Queries GitHub; you confirm the install",
            checkNow = "Check for updates now", searching = "Checking GitHub…", searchingShort = "Checking…",
            updateFailed = "Could not reach GitHub", newVersionTemplate = "New version: %s",
            upToDateTemplate = "Up to date · %s", downloadInstallTemplate = "Download and install %s",
            downloadInstallSub = "The Android installer will open", downloading = "Downloading…",
            downloadError = "Download failed", openingInstaller = "Opening installer…",
            allowUnknownSources = "Allow installing unknown apps",
            diagnostics = "Diagnostics", copyReport = "Copy report",
            copyReportSub = "Recent checks and log, without typed text",
            clearLog = "Clear log", noEvents = "No events yet.",
            about = "About", aboutVersion = "Nullboard 0.3.0 · Open source under Apache-2.0.",
            aboutStack = "Kotlin + Jetpack Compose. No ads, no accounts, no telemetry.",
            preview = "Preview", setupWelcome = "Welcome to Nullboard",
            setupIntro = "Three steps and done. Everything stays on your device.",
            step1Title = "Enable the keyboard", step1Pending = "Add it as a system keyboard",
            stepDone = "Enabled", actionActivate = "Enable", step2Title = "Choose it as input",
            step2Pending = "Pick Nullboard in the selector", stepSelected = "Selected", actionChoose = "Choose",
            step3Title = "Microphone (optional)", step3Pending = "Dictation only, on the device",
            stepGranted = "Granted", actionAllow = "Allow", actionReady = "Done",
            startUsing = "Start using Nullboard", skipForNow = "Skip for now",
            listening = "Listening…", historyEmpty = "Empty history", paste = "Paste", saveClip = "Save clip",
            copy = "Copy", cut = "Cut", selectAll = "Select all", remember = "Remember clip",
            listen = "Listen", translate = "Translate", msgClipboardEmpty = "Clipboard is empty",
            msgSavedClip = "Clip saved", msgRemembered = "Remembered", msgNothingToRemember = "Nothing to remember",
            msgNothingToCopy = "Nothing to copy", msgCopied = "Copied", msgCouldNotCopy = "Could not copy",
            msgSelectToCut = "Select text to cut", msgCouldNotCut = "Could not cut", msgCut = "Cut",
            msgNothingToRewrite = "Nothing to rewrite", msgSensitiveField = "Sensitive field",
            msgIncognitoBlocked = "Not saved in incognito mode", msgAiDisabled = "AI is off in settings",
            msgVoiceDisabled = "Voice is off in settings", msgMicGuide = "Grant the microphone in Nullboard › Settings",
            msgEngineUnavailableTemplate = "%s not available", msgSpeaking = "Reading aloud…",
            msgNothingToSpeak = "Nothing to read", msgNothingToTranslate = "Nothing to translate",
            voiceErrAudio = "Audio error", voiceErrPermission = "Microphone permission denied",
            voiceErrNetwork = "The recognizer tried to use the network", voiceErrNoMatch = "Not understood",
            voiceErrBusy = "Recognizer busy", voiceErrServer = "Voice service error",
            voiceErrTimeout = "No voice detected", voiceErrClient = "Speech client error",
            voiceErrGenericTemplate = "Voice error (%d)",
            emojiSuggested = "Suggested", emojiRecents = "Recents", catFaces = "Faces", catGestures = "Gestures",
            catAnimals = "Animals", catFood = "Food", catObjects = "Objects", catSymbols = "Symbols",
            catFlags = "Flags",
            spacingVertical = "Vertical spacing", spacingPreset = "Quick spacing",
            previewLive = "Live preview", previewTapHint = "Tap the keys to try them",
            previewPlaceholder = "Start typing…", previewClear = "Clear sample",
            downloadLatest = "Download APK (latest version)",
            downloadLatestSub = "One single file, everything included",
        )

        fun french() = AppStrings(
            languageCode = "fr",
            tagline = "Clavier minimaliste · privé · configurable",
            appearance = "Apparence", theme = "Thème", followSystem = "Suivre le système",
            followSystemSub = "Bascule clair/sombre avec Android", accent = "Accent",
            keyShape = "Forme des touches", keyHeight = "Hauteur des touches", numberRow = "Rangée de chiffres",
            keyBorders = "Bordures des touches", positionSize = "Position et taille", keyboardMode = "Mode du clavier",
            keyboardWidth = "Largeur du clavier", tabletLayout = "Disposition tablette", keySpacing = "Espacement horizontal",
            typography = "Typographie", font = "Police", fontSize = "Taille de police",
            soundVibration = "Son et vibration", keySound = "Son des touches", volume = "Volume",
            vibration = "Vibration", intensity = "Intensité", writing = "Écriture",
            uiLanguage = "Langue de l’interface", inputLanguage = "Langue de saisie",
            inputLanguageNote = "Japonais : kana direct (sans conversion kanji). Coréen : composition hangul. Chinois : dictionnaire pinyin basique intégré. La conversion complète nécessite des moteurs supplémentaires.",
            layout = "Disposition", suggestions = "Suggestions", visibleSuggestions = "Suggestions visibles",
            autoCapitalize = "Majuscule automatique", doubleSpacePeriod = "Double espace → point",
            autoCorrect = "Correction automatique", autoCorrectSub = "Uniquement les mots inconnus à une édition de distance",
            nextWord = "Prédire le mot suivant", nextWordSub = "Apprend de l’historique, tout en local",
            swipeTyping = "Écriture par glissement",
            swipeTypingSub = "Tracez un mot sur les lettres ; pas en chinois/coréen ni en mode divisé",
            historyClipboard = "Historique et presse-papiers", keepHistory = "Enregistrer l’historique de frappe",
            keepHistorySub = "Uniquement dans le stockage privé de l’app", readClipboard = "Lire le presse-papiers",
            historyLimit = "Limite de l’historique", historyLimitTemplate = "%d entrées", clearHistory = "Effacer l’historique",
            historySavedTemplate = "%d entrées enregistrées", localLearning = "Apprentissage local",
            learnWords = "Apprendre en écrivant",
            learnWordsSub = "Vos mots améliorent les suggestions ; ils ne quittent jamais l’appareil",
            learnContext = "Apprendre le contexte",
            learnContextSub = "Paires et trios de mots pour prédire le suivant",
            dictionaryLimit = "Limite du dictionnaire", dictionaryLimitTemplate = "%d mots",
            clearLearned = "Effacer les mots appris", learnedSavedTemplate = "%d mots enregistrés",
            clearContext = "Effacer le contexte appris", contextPatternsTemplate = "%d motifs d’IA locale",
            clearInkTemplates = "Effacer les modèles d’écriture", inkCharsTemplate = "%d caractères dessinés",
            tipsAi = "Astuces et IA locale",
            aiLearnedTemplate = "Votre IA locale a appris %d motifs de contexte et %d mots. Tout reste sur l’appareil.",
            topWordTemplate = "Mot le plus utilisé : « %s » (%d fois).",
            tipLongPress = "Appui long sur une touche pour accents et variantes ; double espace ajoute un point.",
            tipSwipePad = "Glissez sur les lettres pour écrire ; l’icône crayon ouvre le pad d’écriture manuscrite.",
            tipPrediction = "La prédiction du mot suivant utilise votre historique et vos apprentissages.",
            aiVoice = "IA et voix", localAi = "IA locale",
            localAiSub = "Suggestions et réécriture sans quitter l’appareil", aiEngine = "Moteur d’IA",
            voiceDictation = "Dictée vocale", voiceEngine = "Moteur vocal",
            micGranted = "Micro accordé", micAllow = "Autoriser le micro",
            micReadySub = "La dictée est prête",
            micNeededSub = "Nécessaire pour dicter ; l’audio est traité sur l’appareil",
            integrations = "Intégrations",
            integrationsGif = "GIF et autocollants : l’interface GifProvider est prête, mais aucun fournisseur n’est inclus pour garder l’app 100 % hors ligne. Vous pouvez en ajouter un local ou un explicite en ligne.",
            integrationsPluggable = "L’IA et la voix sont modulaires : de nouveaux moteurs dans les paquets ai et voice sans toucher l’UI.",
            integrationsEmoji = "Emojis inclus avec catégories et récents.",
            privacy = "Confidentialité",
            privacyNoInternet = "Aucune permission INTERNET. Rien ne quitte cet appareil : ni texte, ni audio, ni statistiques.",
            privacyPassword = "Dans les champs de mot de passe, aucun mot, historique ni suggestion n’est enregistré.",
            privacyInk = "Les traits d’écriture manuscrite sont stockés normalisés en stockage privé et supprimables ici.",
            incognito = "Mode incognito", incognitoSub = "N’enregistre ni n’apprend rien de ce que vous écrivez",
            clearAllLearned = "Tout effacer", clearAllLearnedSub = "Historique, dictionnaire, contexte et traits",
            backupsNote = "Sauvegardes désactivées. L’historique vit dans les SharedPreferences privées, supprimable à tout moment.",
            resetAllSettings = "Réinitialiser tous les réglages", updates = "Mises à jour",
            checkOnOpen = "Vérifier à l’ouverture", checkOnOpenSub = "Interroge GitHub ; vous confirmez l’installation",
            checkNow = "Vérifier les mises à jour", searching = "Vérification sur GitHub…", searchingShort = "Vérification…",
            updateFailed = "GitHub injoignable", newVersionTemplate = "Nouvelle version : %s",
            upToDateTemplate = "À jour · %s", downloadInstallTemplate = "Télécharger et installer %s",
            downloadInstallSub = "L’installeur Android s’ouvrira", downloading = "Téléchargement…",
            downloadError = "Échec du téléchargement", openingInstaller = "Ouverture de l’installeur…",
            allowUnknownSources = "Autorisez l’installation d’apps inconnues",
            diagnostics = "Diagnostic", copyReport = "Copier le rapport",
            copyReportSub = "Vérifications et journal récent, sans texte saisi",
            clearLog = "Effacer le journal", noEvents = "Aucun événement pour l’instant.",
            about = "À propos", aboutVersion = "Nullboard 0.3.0 · Code ouvert sous licence Apache-2.0.",
            aboutStack = "Kotlin + Jetpack Compose. Sans pubs, sans comptes, sans télémétrie.",
            preview = "Aperçu", setupWelcome = "Bienvenue sur Nullboard",
            setupIntro = "Trois étapes et c’est prêt. Tout reste sur votre appareil.",
            step1Title = "Activer le clavier", step1Pending = "Ajoutez-le comme clavier système",
            stepDone = "Activé", actionActivate = "Activer", step2Title = "Le choisir comme saisie",
            step2Pending = "Choisissez Nullboard dans le sélecteur", stepSelected = "Sélectionné", actionChoose = "Choisir",
            step3Title = "Micro (optionnel)", step3Pending = "Pour la dictée uniquement, sur l’appareil",
            stepGranted = "Accordé", actionAllow = "Autoriser", actionReady = "Prêt",
            startUsing = "Commencer avec Nullboard", skipForNow = "Passer pour l’instant",
            listening = "Écoute…", historyEmpty = "Historique vide", paste = "Coller", saveClip = "Enregistrer le clip",
            copy = "Copier", cut = "Couper", selectAll = "Tout sélectionner", remember = "Mémoriser",
            listen = "Écouter", translate = "Traduire", msgClipboardEmpty = "Presse-papiers vide",
            msgSavedClip = "Clip enregistré", msgRemembered = "Mémorisé", msgNothingToRemember = "Rien à mémoriser",
            msgNothingToCopy = "Rien à copier", msgCopied = "Copié", msgCouldNotCopy = "Copie impossible",
            msgSelectToCut = "Sélectionnez du texte à couper", msgCouldNotCut = "Coupe impossible", msgCut = "Coupé",
            msgNothingToRewrite = "Rien à réécrire", msgSensitiveField = "Champ sensible",
            msgIncognitoBlocked = "Non enregistré en mode incognito", msgAiDisabled = "IA désactivée dans les réglages",
            msgVoiceDisabled = "Voix désactivée dans les réglages", msgMicGuide = "Accordez le micro dans Nullboard › Réglages",
            msgEngineUnavailableTemplate = "%s non disponible", msgSpeaking = "Lecture à voix haute…",
            msgNothingToSpeak = "Rien à lire", msgNothingToTranslate = "Rien à traduire",
            voiceErrAudio = "Erreur audio", voiceErrPermission = "Permission du micro refusée",
            voiceErrNetwork = "Le moteur a tenté d’utiliser le réseau", voiceErrNoMatch = "Non compris",
            voiceErrBusy = "Moteur vocal occupé", voiceErrServer = "Erreur du service vocal",
            voiceErrTimeout = "Aucune voix détectée", voiceErrClient = "Erreur du client vocal",
            voiceErrGenericTemplate = "Erreur vocale (%d)",
            emojiSuggested = "Suggérés", emojiRecents = "Récents", catFaces = "Visages", catGestures = "Gestes",
            catAnimals = "Animaux", catFood = "Nourriture", catObjects = "Objets", catSymbols = "Symboles",
            catFlags = "Drapeaux",
            spacingVertical = "Espacement vertical", spacingPreset = "Espacement rapide",
            previewLive = "Aperçu en direct", previewTapHint = "Touchez les touches pour les essayer",
            previewPlaceholder = "Commencez à écrire…", previewClear = "Effacer l’exemple",
            downloadLatest = "Télécharger l’APK (dernière version)",
            downloadLatestSub = "Un seul fichier, tout inclus",
        )

        fun italian() = AppStrings(
            languageCode = "it",
            tagline = "Tastiera minimalista · privata · configurabile",
            appearance = "Aspetto", theme = "Tema", followSystem = "Segui il sistema",
            followSystemSub = "Alterna chiaro/scuro con Android", accent = "Accento",
            keyShape = "Forma dei tasti", keyHeight = "Altezza dei tasti", numberRow = "Riga numeri",
            keyBorders = "Bordi dei tasti", positionSize = "Posizione e dimensione", keyboardMode = "Modalità tastiera",
            keyboardWidth = "Larghezza tastiera", tabletLayout = "Layout tablet", keySpacing = "Spaziatura orizzontale",
            typography = "tipografia", font = "Carattere", fontSize = "Dimensione carattere",
            soundVibration = "Suono e vibrazione", keySound = "Suono dei tasti", volume = "Volume",
            vibration = "Vibrazione", intensity = "Intensità", writing = "Scrittura",
            uiLanguage = "Lingua dell’interfaccia", inputLanguage = "Lingua di input",
            inputLanguageNote = "Giapponese: kana diretto (senza conversione kanji). Coreano: composizione hangul. Cinese: dizionario pinyin base integrato. La conversione completa richiede motori aggiuntivi.",
            layout = "Layout", suggestions = "Suggerimenti", visibleSuggestions = "Suggerimenti visibili",
            autoCapitalize = "Maiuscola automatica", doubleSpacePeriod = "Doppio spazio → punto",
            autoCorrect = "Correzione automatica", autoCorrectSub = "Solo parole sconosciute a una modifica di distanza",
            nextWord = "Prevedi parola successiva", nextWordSub = "Impara dalle frasi della cronologia, tutto locale",
            swipeTyping = "Scrittura a scorrimento",
            swipeTypingSub = "Traccia una parola sulle lettere; non in cinese/coreano né in modalità divisa",
            historyClipboard = "Cronologia e appunti", keepHistory = "Salva cronologia di digitazione",
            keepHistorySub = "Solo nello spazio privato dell’app", readClipboard = "Leggi appunti",
            historyLimit = "Limite cronologia", historyLimitTemplate = "%d voci", clearHistory = "Cancella cronologia",
            historySavedTemplate = "%d voci salvate", localLearning = "Apprendimento locale",
            learnWords = "Impara digitando",
            learnWordsSub = "Le tue parole migliorano i suggerimenti; non lasciano mai il dispositivo",
            learnContext = "Impara il contesto",
            learnContextSub = "Coppie e terzi di parole per prevedere la successiva",
            dictionaryLimit = "Limite dizionario", dictionaryLimitTemplate = "%d parole",
            clearLearned = "Cancella parole imparate", learnedSavedTemplate = "%d parole salvate",
            clearContext = "Cancella contesto appreso", contextPatternsTemplate = "%d modelli IA locale",
            clearInkTemplates = "Cancella modelli di scrittura", inkCharsTemplate = "%d caratteri disegnati",
            tipsAi = "Trucchi e IA locale",
            aiLearnedTemplate = "La tua IA locale ha imparato %d modelli di contesto e %d parole. Tutto resta sul dispositivo.",
            topWordTemplate = "Parola più usata: «%s» (%d volte).",
            tipLongPress = "Tieni premuto un tasto per accenti e varianti; doppio spazio aggiunge un punto.",
            tipSwipePad = "Scorri sulle lettere per scrivere; l’icona matita apre il pad di scrittura a mano.",
            tipPrediction = "La previsione usa la cronologia e ciò che impari qui.",
            aiVoice = "IA e voce", localAi = "IA locale",
            localAiSub = "Suggerimenti e riscrittura senza lasciare il dispositivo", aiEngine = "Motore IA",
            voiceDictation = "Dettatura vocale", voiceEngine = "Motore vocale",
            micGranted = "Microfono concesso", micAllow = "Consenti microfono",
            micReadySub = "La dettatura è pronta",
            micNeededSub = "Necessario per dettare; l’audio è elaborato sul dispositivo",
            integrations = "Integrazioni",
            integrationsGif = "GIF e sticker: l’interfaccia GifProvider è pronta, ma nessun fornitore è incluso per mantenere l’app 100% offline. Puoi aggiungerne uno locale o uno online esplicito.",
            integrationsPluggable = "IA e voce sono modulari: nuovi motori nei pacchetti ai e voice senza toccare la UI.",
            integrationsEmoji = "Emoji inclusi con categorie e recenti.",
            privacy = "Privacy",
            privacyNoInternet = "Nessun permesso INTERNET. Nulla lascia questo dispositivo: né testo, né audio, né statistiche.",
            privacyPassword = "Nei campi password non vengono salvati parole, cronologia né suggerimenti.",
            privacyInk = "I tratti di scrittura a mano sono salvati normalizzati nello spazio privato e cancellabili qui.",
            incognito = "Modalità incognito", incognitoSub = "Non salva né impara nulla di ciò che scrivi",
            clearAllLearned = "Cancella tutto l’appreso", clearAllLearnedSub = "Cronologia, dizionario, contesto e tratti",
            backupsNote = "Backup disabilitati. La cronologia vive in SharedPreferences private e si cancella quando vuoi.",
            resetAllSettings = "Reimposta tutte le impostazioni", updates = "Aggiornamenti",
            checkOnOpen = "Controlla all’avvio", checkOnOpenSub = "Interroga GitHub; confermi tu l’installazione",
            checkNow = "Controlla aggiornamenti", searching = "Ricerca su GitHub…", searchingShort = "Ricerca…",
            updateFailed = "GitHub non raggiungibile", newVersionTemplate = "Nuova versione: %s",
            upToDateTemplate = "Aggiornato · %s", downloadInstallTemplate = "Scarica e installa %s",
            downloadInstallSub = "Si aprirà il programma di installazione Android", downloading = "Download…",
            downloadError = "Download non riuscito", openingInstaller = "Apertura installatore…",
            allowUnknownSources = "Consenti l’installazione di app sconosciute",
            diagnostics = "Diagnostica", copyReport = "Copia rapporto",
            copyReportSub = "Controlli e registro recenti, senza testo scritto",
            clearLog = "Pulisci registro", noEvents = "Nessun evento ancora.",
            about = "Informazioni", aboutVersion = "Nullboard 0.3.0 · Open source con licenza Apache-2.0.",
            aboutStack = "Kotlin + Jetpack Compose. Senza pubblicità, account o telemetria.",
            preview = "Anteprima", setupWelcome = "Benvenuto in Nullboard",
            setupIntro = "Tre passaggi e fatto. Tutto resta sul tuo dispositivo.",
            step1Title = "Attiva la tastiera", step1Pending = "Aggiungi come tastiera di sistema",
            stepDone = "Attivata", actionActivate = "Attiva", step2Title = "Sceglila come input",
            step2Pending = "Scegli Nullboard nel selettore", stepSelected = "Selezionata", actionChoose = "Scegli",
            step3Title = "Microfono (opzionale)", step3Pending = "Solo per la dettatura, sul dispositivo",
            stepGranted = "Concesso", actionAllow = "Consenti", actionReady = "Pronto",
            startUsing = "Inizia a usare Nullboard", skipForNow = "Salta per ora",
            listening = "Ascolto…", historyEmpty = "Cronologia vuota", paste = "Incolla", saveClip = "Salva clip",
            copy = "Copia", cut = "Taglia", selectAll = "Seleziona tutto", remember = "Ricorda",
            listen = "Ascolta", translate = "Traduci", msgClipboardEmpty = "Appunti vuoti",
            msgSavedClip = "Clip salvata", msgRemembered = "Ricordato", msgNothingToRemember = "Nulla da ricordare",
            msgNothingToCopy = "Nulla da copiare", msgCopied = "Copiato", msgCouldNotCopy = "Impossibile copiare",
            msgSelectToCut = "Seleziona il testo da tagliare", msgCouldNotCut = "Impossibile tagliare", msgCut = "Tagliato",
            msgNothingToRewrite = "Nulla da riscrivere", msgSensitiveField = "Campo sensibile",
            msgIncognitoBlocked = "Non salvato in incognito", msgAiDisabled = "IA disabilitata nelle impostazioni",
            msgVoiceDisabled = "Voce disabilitata nelle impostazioni", msgMicGuide = "Concedi il microfono in Nullboard › Impostazioni",
            msgEngineUnavailableTemplate = "%s non disponibile", msgSpeaking = "Lettura ad alta voce…",
            msgNothingToSpeak = "Nulla da leggere", msgNothingToTranslate = "Nulla da tradurre",
            voiceErrAudio = "Errore audio", voiceErrPermission = "Permesso microfono negato",
            voiceErrNetwork = "Il riconoscimento ha provato a usare la rete", voiceErrNoMatch = "Non capito",
            voiceErrBusy = "Riconoscitore occupato", voiceErrServer = "Errore del servizio vocale",
            voiceErrTimeout = "Nessuna voce rilevata", voiceErrClient = "Errore del client vocale",
            voiceErrGenericTemplate = "Errore vocale (%d)",
            emojiSuggested = "Suggeriti", emojiRecents = "Recenti", catFaces = "Volti", catGestures = "Gesti",
            catAnimals = "Animali", catFood = "Cibo", catObjects = "Oggetti", catSymbols = "Simboli",
            catFlags = "Bandiere",
            spacingVertical = "Spaziatura verticale", spacingPreset = "Spaziatura rapida",
            previewLive = "Anteprima dal vivo", previewTapHint = "Tocca i tasti per provarli",
            previewPlaceholder = "Inizia a scrivere…", previewClear = "Cancella esempio",
            downloadLatest = "Scarica APK (ultima versione)",
            downloadLatestSub = "Un solo file, tutto incluso",
        )

        fun portuguese() = AppStrings(
            languageCode = "pt",
            tagline = "Teclado minimalista · privado · configurável",
            appearance = "Aparência", theme = "Tema", followSystem = "Seguir o sistema",
            followSystemSub = "Alterna claro/escuro com o Android", accent = "Destaque",
            keyShape = "Forma das teclas", keyHeight = "Altura das teclas", numberRow = "Linha de números",
            keyBorders = "Bordas das teclas", positionSize = "Posição e tamanho", keyboardMode = "Modo do teclado",
            keyboardWidth = "Largura do teclado", tabletLayout = "Layout de tablet", keySpacing = "Espaçamento horizontal",
            typography = "Tipografia", font = "Fonte", fontSize = "Tamanho da fonte",
            soundVibration = "Som e vibração", keySound = "Som das teclas", volume = "Volume",
            vibration = "Vibração", intensity = "Intensidade", writing = "Escrita",
            uiLanguage = "Idioma da interface", inputLanguage = "Idioma de entrada",
            inputLanguageNote = "Japonês: kana direto (sem conversão para kanji). Coreano: composição de hangul. Chinês: dicionário pinyin básico integrado. A conversão completa precisa de motores adicionais.",
            layout = "Layout", suggestions = "Sugestões", visibleSuggestions = "Sugestões visíveis",
            autoCapitalize = "Maiúscula automática", doubleSpacePeriod = "Espaço duplo → ponto",
            autoCorrect = "Correção automática", autoCorrectSub = "Só palavras desconhecidas a uma edição de distância",
            nextWord = "Prever próxima palavra", nextWordSub = "Aprende com as frases do histórico, tudo local",
            swipeTyping = "Digitar deslizando",
            swipeTypingSub = "Trace uma palavra sobre as letras; não em chinês/coreano nem no modo dividido",
            historyClipboard = "Histórico e área de transferência", keepHistory = "Salvar histórico de digitação",
            keepHistorySub = "Apenas no armazenamento privado do app", readClipboard = "Ler a área de transferência",
            historyLimit = "Limite do histórico", historyLimitTemplate = "%d entradas", clearHistory = "Limpar histórico",
            historySavedTemplate = "%d entradas salvas", localLearning = "Aprendizado local",
            learnWords = "Aprender ao digitar",
            learnWordsSub = "Suas palavras melhoram as sugestões; nunca saem do dispositivo",
            learnContext = "Aprender contexto",
            learnContextSub = "Pares e trios de palavras para prever a seguinte",
            dictionaryLimit = "Limite do dicionário", dictionaryLimitTemplate = "%d palavras",
            clearLearned = "Limpar palavras aprendidas", learnedSavedTemplate = "%d palavras salvas",
            clearContext = "Limpar contexto aprendido", contextPatternsTemplate = "%d padrões de IA local",
            clearInkTemplates = "Limpar modelos de escrita", inkCharsTemplate = "%d caracteres desenhados",
            tipsAi = "Dicas e IA local",
            aiLearnedTemplate = "Sua IA local aprendeu %d padrões de contexto e %d palavras. Tudo fica no dispositivo.",
            topWordTemplate = "Palavra mais usada: “%s” (%d vezes).",
            tipLongPress = "Segure uma tecla para acentos e variantes; espaço duplo adiciona um ponto.",
            tipSwipePad = "Deslize sobre as letras para digitar; o ícone de lápis abre o bloco de escrita à mão.",
            tipPrediction = "A previsão usa seu histórico e o que você aprende aqui.",
            aiVoice = "IA e voz", localAi = "IA local",
            localAiSub = "Sugestões e reescrita sem sair do dispositivo", aiEngine = "Motor de IA",
            voiceDictation = "Ditada por voz", voiceEngine = "Motor de voz",
            micGranted = "Microfone concedido", micAllow = "Permitir microfone",
            micReadySub = "O ditado está pronto",
            micNeededSub = "Necessário para ditar; o áudio é processado no dispositivo",
            integrations = "Integrações",
            integrationsGif = "GIFs e stickers: a interface GifProvider está pronta, mas nenhum provedor é incluído para manter o app 100% offline. Você pode adicionar um local ou um online explícito.",
            integrationsPluggable = "IA e voz são plugáveis: novos motores nos pacotes ai e voice sem tocar na UI.",
            integrationsEmoji = "Emojis incluídos com categorias e recentes.",
            privacy = "Privacidade",
            privacyNoInternet = "Sem permissão INTERNET. Nada sai deste dispositivo: nem texto, nem áudio, nem estatísticas.",
            privacyPassword = "Em campos de senha não se salvam palavras, histórico nem sugestões.",
            privacyInk = "Os traços de escrita à mão são salvos normalizados no armazenamento privado e podem ser apagados aqui.",
            incognito = "Modo incógnito", incognitoSub = "Não salva nem aprende nada do que você digita",
            clearAllLearned = "Apagar tudo o aprendido", clearAllLearnedSub = "Histórico, dicionário, contexto e traços",
            backupsNote = "Backups desativados. O histórico vive em SharedPreferences privado e pode ser apagado quando quiser.",
            resetAllSettings = "Redefinir todos os ajustes", updates = "Atualizações",
            checkOnOpen = "Verificar ao abrir o app", checkOnOpenSub = "Consulta o GitHub; você confirma a instalação",
            checkNow = "Verificar atualizações", searching = "Buscando no GitHub…", searchingShort = "Buscando…",
            updateFailed = "Não foi possível consultar o GitHub", newVersionTemplate = "Nova versão: %s",
            upToDateTemplate = "Atualizado · %s", downloadInstallTemplate = "Baixar e instalar %s",
            downloadInstallSub = "O instalador do Android será aberto", downloading = "Baixando…",
            downloadError = "Erro ao baixar", openingInstaller = "Abrindo o instalador…",
            allowUnknownSources = "Permita instalar apps desconhecidos",
            diagnostics = "Diagnóstico", copyReport = "Copiar relatório",
            copyReportSub = "Verificações e registro recente, sem texto digitado",
            clearLog = "Limpar registro", noEvents = "Sem eventos ainda.",
            about = "Sobre", aboutVersion = "Nullboard 0.3.0 · Código aberto sob licença Apache-2.0.",
            aboutStack = "Kotlin + Jetpack Compose. Sem anúncios, contas ou telemetria.",
            preview = "Prévia", setupWelcome = "Bem-vindo ao Nullboard",
            setupIntro = "Três passos e pronto. Tudo fica no seu dispositivo.",
            step1Title = "Ativar o teclado", step1Pending = "Adicione como teclado do sistema",
            stepDone = "Ativado", actionActivate = "Ativar", step2Title = "Escolher como entrada",
            step2Pending = "Escolha o Nullboard no seletor", stepSelected = "Selecionado", actionChoose = "Escolher",
            step3Title = "Microfone (opcional)", step3Pending = "Só para ditado, no dispositivo",
            stepGranted = "Concedido", actionAllow = "Permitir", actionReady = "Pronto",
            startUsing = "Começar a usar o Nullboard", skipForNow = "Pular por enquanto",
            listening = "Ouvindo…", historyEmpty = "Histórico vazio", paste = "Colar", saveClip = "Salvar clip",
            copy = "Copiar", cut = "Recortar", selectAll = "Selecionar tudo", remember = "Lembrar",
            listen = "Ouvir", translate = "Traduzir", msgClipboardEmpty = "Área de transferência vazia",
            msgSavedClip = "Clip salvo", msgRemembered = "Lembrado", msgNothingToRemember = "Nada para lembrar",
            msgNothingToCopy = "Nada para copiar", msgCopied = "Copiado", msgCouldNotCopy = "Não foi possível copiar",
            msgSelectToCut = "Selecione o texto para recortar", msgCouldNotCut = "Não foi possível recortar", msgCut = "Recortado",
            msgNothingToRewrite = "Nada para reescrever", msgSensitiveField = "Campo sensível",
            msgIncognitoBlocked = "Não é salvo no incógnito", msgAiDisabled = "IA desativada nos ajustes",
            msgVoiceDisabled = "Voz desativada nos ajustes", msgMicGuide = "Conceda o microfone no Nullboard › Ajustes",
            msgEngineUnavailableTemplate = "%s indisponível", msgSpeaking = "Lendo em voz alta…",
            msgNothingToSpeak = "Nada para ler", msgNothingToTranslate = "Nada para traduzir",
            voiceErrAudio = "Erro de áudio", voiceErrPermission = "Permissão do microfone negada",
            voiceErrNetwork = "O reconhecedor tentou usar a rede", voiceErrNoMatch = "Não entendido",
            voiceErrBusy = "Reconhecedor ocupado", voiceErrServer = "Erro do serviço de voz",
            voiceErrTimeout = "Nenhuma voz detectada", voiceErrClient = "Erro do cliente de voz",
            voiceErrGenericTemplate = "Erro de voz (%d)",
            emojiSuggested = "Sugeridos", emojiRecents = "Recentes", catFaces = "Rostos", catGestures = "Gestos",
            catAnimals = "Animais", catFood = "Comida", catObjects = "Objetos", catSymbols = "Símbolos",
            catFlags = "Bandeiras",
            spacingVertical = "Espaçamento vertical", spacingPreset = "Espaçamento rápido",
            previewLive = "Prévia ao vivo", previewTapHint = "Toque as teclas para testá-las",
            previewPlaceholder = "Comece a digitar…", previewClear = "Limpar amostra",
            downloadLatest = "Baixar APK (versão mais recente)",
            downloadLatestSub = "Um único arquivo, tudo incluído",
        )
    }
}

val LocalAppStrings = compositionLocalOf { AppStrings.spanish() }
