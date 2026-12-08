# Arquitectura · Nullboard

## 1. Vista general

```
┌─────────────────────────────────────────────────────────────┐
│ InputMethodService  (NullboardIme)                          │
│  · ciclo de vida del IME y de la vista                       │
│  · ComposeView + ImeViewOwners (lifecycle/savedstate/vm)     │
└───────────────┬─────────────────────────────────────────────┘
                │ setContent
┌───────────────▼─────────────────────────────────────────────┐
│ UI Compose                                                   │
│  KeyboardRoot · KeyView · EmojiPicker · SettingsScreen       │
│  lee estado y llama acciones                                │
└───────────────┬─────────────────────────────────────────────┘
                │
┌───────────────▼─────────────────────────────────────────────┐
│ KeyboardController                                           │
│  shift · página · sugerencias · variantes · historial · voz  │
│  única puerta hacia InputConnection                          │
└───────┬───────────────┬───────────────┬─────────────────────┘
        │               │               │
┌───────▼─────┐ ┌───────▼─────┐ ┌───────▼──────────────┐
│ Settings    │ │ History     │ │ Motores              │
│ Repository  │ │ Repository  │ │ LocalAiEngine        │
│ (prefs)     │ │ (prefs)     │ │ SpeechInput          │
└─────────────┘ └─────────────┘ │ GifProvider          │
┌─────────────┐                 └──────────────────────┘
│ UserDict    │
│ Repository  │
│ (prefs)     │
└─────────────┘
```

Regla de oro: **la UI nunca toca `InputConnection`**. Toda edición de texto pasa
por `KeyboardController`, que además actualiza el estado de shift, sugerencias e
historial.

## 2. Paquetes

| Paquete | Responsabilidad | Clases clave |
| --- | --- | --- |
| `ime` | Servicio IME, controlador y owners de Compose | `NullboardIme`, `KeyboardController`, `ImeViewOwners` |
| `ui.keyboard` | Teclado, layouts, teclas y barra superior | `KeyboardRoot`, `KeyboardLayouts`, `KeyView` |
| `ui.emoji` | Selector y catálogo de emojis | `EmojiPicker`, `EmojiData` |
| `ui.settings` | Actividad y pantalla de ajustes | `SettingsActivity`, `SettingsScreen` |
| `ui.components` | Componentes reutilizables | `DotGlyph`, `ToggleRow`, `ChoiceRow`, … |
| `ui.theme` | Tokens, paletas y tema Material | `NullboardTheme`, `NullboardColors` |
| `data.settings` | Modelo y persistencia de ajustes | `KeyboardSettings`, `SettingsRepository` |
| `data.history` | Historial local | `HistoryRepository`, `HistoryEntry` |
| `data.dictionary` | Diccionario aprendido en el dispositivo | `UserDictionaryRepository`, `LearnedWord`, `LearnedWords` |
| `data.learning` | Modelo estadístico de contexto | `NgramModel`, `NgramRepository`, `NgramEntry` |
| `data.security` | Cifrado local de datos en reposo | `LocalVault` |
| `data.diagnostics` | Autocomprobaciones y registro técnico | `HealthCheck`, `DiagnosticsLog` |
| `data.clipboard` | Lectura/escritura del portapapeles | `ClipboardReader` |
| `language` | Vocabulario, composición CJK y diccionarios | `LanguageWords`, `HangulComposer`, `PinyinDictionary`, `KanaDictionary`, `PrefixLookup` |
| `handwriting` | Reconocimiento de trazos offline | `InkRecognizer`, `InkTemplateRepository`, `InkTemplate`, `InkStroke` |
| `ai` | Motor de sugerencias/reescritura | `LocalAiEngine`, `HeuristicAiEngine`, `LlamaCppEngine`, `AiEngineRegistry` |
| `voice` | Dictado | `SpeechInput`, `AndroidSpeechInput`, `WhisperCppSpeechInput` |
| `gif` | Integración GIF | `GifProvider`, `NoGifProvider` |
| `sound` | Sonido y háptica | `FeedbackController` |
| raíz | Arranque y composición de dependencias | `NullboardApp` |

No hay inyección de dependencias externa: `NullboardApp` expone repositorios
perezosos y el servicio/actividad los toman de `application`.

## 3. Ciclo de vida del IME

`InputMethodService` **no es una Activity**, así que `ComposeView` no encuentra
`ViewTreeLifecycleOwner`. `ImeViewOwners` implementa `LifecycleOwner`,
`ViewModelStoreOwner` y `SavedStateRegistryOwner`, y se inyecta en el
`decorView` de la ventana del IME (no solo en el `ComposeView`).

| Evento | Acción |
| --- | --- |
| `onCreate()` | Crear owners, `FeedbackController` y `KeyboardController` |
| `onCreateInputView()` | `owners.onCreate()`, inyectar owners en el decor, crear `ComposeView` + `setContent` |
| `onStartInput()` | `controller.attach(currentInputConnection, editorInfo)` |
| `onStartInputView()` | `owners.onStart()` + `owners.onResume()` |
| `onUpdateSelection()` | Recalcular shift y sugerencias |
| `onWindowHidden()` / `onFinishInputView()` | Pausar/parar owners y `controller.detach()` |
| `onDestroy()` | `controller.release()`, `feedback.release()`, `owners.onDestroy()` |

Detalle crítico: la vista raíz del IME debe **envolver su contenido**
(`wrap_content`). Si se fuerza `fillMaxSize`, la ventana del IME ocupa toda la
pantalla y el teclado se dibuja en la parte superior, fuera de lo esperado.

## 4. Flujo de una pulsación

```
toque en KeyView
  └─ detectTapGestures(onPress)
      ├─ FeedbackController.keyPress(settings)   → tono + vibración
      └─ KeyboardController.onKey(key)
          ├─ Character → typeCharacter()
          │   ├─ commitText()
          │   ├─ shiftOff (salvo caps lock)
          │   ├─ updateShiftFromContext()
          │   └─ refreshSuggestions()
          ├─ Backspace → delete() (repite cada 55 ms tras 420 ms)
          ├─ Enter → performEditorAction() o key event
          ├─ Space → autocorrección opcional → doble espacio → «. »
          ├─ Shift → ciclo ⇧ → ⇪ → off
          ├─ ?123 / =< / ABC / ☺ → cambio de página
          └─ 🎤 → toggleVoice()
```

Deslizar: el contenedor observa el gesto en la pasada `Initial`, consume los
movimientos tras el umbral táctil y dibuja la estela; al soltar pasa la secuencia
de teclas visitadas a `SwipeDecoder`, que puntúa los candidatos del idioma. El
carácter inicial ya se había escrito al pulsar, así que `beginSwipe/finishSwipe`
lo borran antes de insertar la palabra decodificada.

Las teclas se dibujan desde estado Compose (`mutableStateOf` dentro del
controlador), de modo que cualquier cambio se recompone sin hablar con el
servicio.

## 5. Estado y recomposición

- `SettingsRepository.settings` es un `StateFlow<KeyboardSettings>`; la UI lo
  recoge con `collectAsState()`.
- El controlador mantiene estado efímero con propiedades `mutableStateOf`:
  `shiftOn`, `capsLock`, `page`, `suggestions`, `variantKey`, `historyVisible`,
  `aiMenuVisible`, `clipboardText`, `listening`, `voicePartial`, `message`.
- El estado persistente nunca se duplica: se lee del repositorio.
- `HistoryRepository.entries` es `StateFlow<List<HistoryEntry>>`.
- `UserDictionaryRepository.entries` es `StateFlow<List<LearnedWord>>`, ordenado
  por frecuencia; el motor heurístico lo lee mediante un lambda.

## 6. Persistencia

Cinco ficheros de `SharedPreferences` privadas (`MODE_PRIVATE`):

**`nullboard_settings`** (una clave por ajuste; enums por `name`, con fallback al
valor por defecto si el nombre ya no existe). Los valores por defecto viven en
`KeyboardSettings`.

**`nullboard_history`** (`entries`): array JSON de objetos
`{id, text, kind, timestamp}` con `kind ∈ {Typed, Clipboard, Emoji}`. Se limita
al `historyLimit` del usuario y se deduplica por texto + tipo.

**`nullboard_dictionary`** (`entries`): array JSON de `{word, count}` en
minúsculas, ordenado por frecuencia y limitado por `dictionaryLimit`. Se alimenta
al separar palabras y al aceptar una sugerencia; no aprende en campos sensibles.

Los vocabularios por idioma y el diccionario pinyin → hanzi son datos estáticos
del APK (`language`), no se descargan ni se envían a ningún sitio.

**`nullboard_handwriting`** (`templates`): array JSON de plantillas
`{label, strokes: [[x,y,x,y,…], …]}` con coordenadas normalizadas. Solo se
escribe cuando el usuario enseña un carácter desde el pad.

**`nullboard_ngrams`** (`entries`): array JSON de `{tokens: [...], count}` con
unigramas, bigramas y trigramas, ordenado por frecuencia y limitado a 3000
patrones. Se borra desde ajustes y nunca sale del dispositivo.

Todo se escribe con `apply()` (asíncrono) y se lee de forma síncrona al arrancar,
porque el IME necesita su configuración en el primer frame.

Los cuatro almacenes de datos aprendidos se envuelven con `LocalVault`
(AES-GCM/Keystore) al escribir y se abren al leer; los valores antiguos en texto
plano se siguen leyendo y se migran en la siguiente escritura.

## 7. Puntos de extensión

### 7.1 IA local

```kotlin
interface LocalAiEngine {
    val id: String
    val displayName: String
    val isAvailable: Boolean
    fun suggestions(textBeforeCursor: String, limit: Int = 3): List<String>
    fun rewrite(text: String, action: RewriteAction): String
    fun isKnownWord(word: String): Boolean = false
    fun correction(word: String): String? = null
    fun swipeCandidates(): List<String> = emptyList()
}
```

`AiEngineRegistry.resolve(choice, language)` mantiene un motor heurístico por
idioma (cada uno con su vocabulario indexado) y cae al de español si falta.
`extraCandidates` permite que los motores japonés y chino devuelvan kanji o
hanzi para un prefijo kana/pinyin sin romper el filtrado por prefijo de los demás.

### 7.2 Voz

```kotlin
interface SpeechInput {
    val id: String
    val displayName: String
    val isAvailable: Boolean
    fun start(onPartial: (String) -> Unit, onFinal: (String) -> Unit, onError: (String) -> Unit)
    fun stop()
    fun destroy()
}
```

`AndroidSpeechInput` usa `EXTRA_PREFER_OFFLINE` y, en API 31+, prefiere
`createOnDeviceSpeechRecognizer` si existe. `WhisperCppSpeechInput` documenta el
hueco pendiente.

### 7.3 GIF

```kotlin
interface GifProvider {
    val id: String
    val displayName: String
    val requiresNetwork: Boolean
    suspend fun trending(limit: Int): List<GifItem>
    suspend fun search(query: String, limit: Int): List<GifItem>
}
```

v0.2 incluye solo `NoGifProvider`. Un proveedor online implicaría añadir
`INTERNET` y una decisión explícita del usuario; uno local podría leer un pack de
stickers de `assets`.

## 8. Hilos y rendimiento

- Todo el trabajo del IME ocurre en el hilo principal (requisito de
  `InputConnection`, `SpeechRecognizer` y `Vibrator`).
- El vocabulario del motor heurístico se indexa por letra inicial al construirse:
  cada pulsación solo recorre el grupo de esa letra.
- `KeyboardController` memoriza las sugerencias por prefijo para no recalcularlas
  en cada evento de selección.
- El diccionario aprendido se guarda ya ordenado por frecuencia, así que sugerir
  no requiere ordenar en cada tecla.
- La predicción de siguiente palabra solo se calcula en límites de palabra y su
  caché incluye la palabra anterior, no solo el prefijo.
- Los n-gramas se consultan en el mismo límite de palabra y con el contexto más
  largo disponible (trigrama → bigrama), sin recorrer todo el modelo más de una vez.
- El gesto se decodifica una sola vez al soltar, reutilizando los candidatos ya
  ordenados del motor del idioma.
- No hay red ni E/S pesada: el historial y el diccionario JSON son pequeños y los
  ajustes caben en memoria.
- `ToneGenerator` se cachea por volumen y se libera en `onDestroy`.
- La ventana del IME mide lo que mide el contenido: evita medir pantalla completa
  y trabajo de composición innecesario.

## 9. Build y toolchain

| Pieza | Versión |
| --- | --- |
| Gradle | 9.8.1 (wrapper incluido) |
| AGP | 9.3.1 con **Kotlin integrado** |
| Kotlin / Compose compiler | 2.4.10 (`org.jetbrains.kotlin.plugin.compose`) |
| Compose BOM | 2026.12.00 |
| compileSdk | 37 (`compileSdkMinor = 1`) |
| targetSdk / minSdk | 36 / 26 |
| Java target | 17 (Gradle corre sobre JDK 27 en esta máquina) |

AGP 9 no permite aplicar `org.jetbrains.kotlin.android`; el Kotlin Gradle plugin
se alinea automáticamente al declarar el plugin de Compose. `kotlinOptions` fue
eliminado: si hace falta, usa `kotlin { compilerOptions { … } }`.

## 10. Testing y depuración

- `gradle test`: pruebas unitarias de lógica pura (motor heurístico, reglas del
  diccionario aprendido, distancia de edición, decodificador de gestos,
  composición de hangul, pinyin, kana → kanji, vocabularios y reconocedor de
  trazos).
- `DebugInputActivity` (solo `src/debug`): campo de texto para ejercitar el IME
  desde adb sin otra app.
- Checklist manual:
  1. Activar el IME y escribir una palabra con las teclas.
  2. Probar shift simple y caps lock.
  3. Mantener una vocal y elegir un acento.
  4. Abrir símbolos (2 páginas), emojis e historial.
  5. Cambiar tema, acento, fuente, altura y distribución; verificar en vivo.
  6. Dictar con permiso concedido y denegado.
  7. Borrar historial y restablecer ajustes.

## 11. Limitaciones conocidas

- GIF sin proveedor; IA y voz con motores reales pendientes.
- Sin predicción neuronal: la siguiente palabra se predice con bigramas del
  historial e integrados; la autocorrección y el gesto usan heurísticas.
- CJK básico: japonés con diccionario kana → kanji (sin análisis morfológico),
  chino con diccionario pinyin integrado (sin tonos ni frases completas) y
  coreano limitado a la composición estándar de hangul.
- Sin reconocimiento automático de escritura a mano: el pad usa plantillas que el
  usuario enseña (`InkRecognizer`), porque un modelo kanji/hanzi TFLite no está
  empaquetado y no hay API offline de Android para ello.
- El teclado flotante se arrastra solo en horizontal.
- La verificación en emulador de los modos de teclado, gestos, idiomas y campos
  sensibles está pendiente (no había dispositivo conectado al implementarlos).
- Emojis recientes y plantillas de escritura se guardan cifrados en preferencias privadas.
- La interfaz está en español; la i18n por recursos está pendiente.
- Los datos aprendidos están cifrados en reposo, pero la clave vive en el
  Keystore del mismo dispositivo: protege ante extracción de ficheros, no ante un
  dispositivo desbloqueado y comprometido.
- Sin tests instrumentados del IME en CI.
