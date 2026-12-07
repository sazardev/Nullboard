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
                                └──────────────────────┘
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
| `data.clipboard` | Lectura/escritura del portapapeles | `ClipboardReader` |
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
          ├─ Space → doble espacio → «. »
          ├─ Shift → ciclo ⇧ → ⇪ → off
          ├─ ?123 / =< / ABC / ☺ → cambio de página
          └─ 🎤 → toggleVoice()
```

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

## 6. Persistencia

Dos ficheros de `SharedPreferences` privadas (`MODE_PRIVATE`):

**`nullboard_settings`** (una clave por ajuste; enums por `name`, con fallback al
valor por defecto si el nombre ya no existe). Los valores por defecto viven en
`KeyboardSettings`.

**`nullboard_history`** (`entries`): array JSON de objetos
`{id, text, kind, timestamp}` con `kind ∈ {Typed, Clipboard, Emoji}`. Se limita
al `historyLimit` del usuario y se deduplica por texto + tipo.

Todo se escribe con `apply()` (asíncrono) y se lee de forma síncrona al arrancar,
porque el IME necesita su configuración en el primer frame.

## 7. Puntos de extensión

### 7.1 IA local

```kotlin
interface LocalAiEngine {
    val id: String
    val displayName: String
    val isAvailable: Boolean
    fun suggestions(textBeforeCursor: String, limit: Int = 3): List<String>
    fun rewrite(text: String, action: RewriteAction): String
}
```

`AiEngineRegistry.resolve(choice)` devuelve siempre un motor usable: si el
elegido no está disponible (por ejemplo Llama.cpp), cae en el heurístico. Para
integrar un modelo real: implementa la interfaz, registra la instancia en
`NullboardApp.aiEngines` y añade la opción al enum `AiEngineChoice`.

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

v0.1 incluye solo `NoGifProvider`. Un proveedor online implicaría añadir
`INTERNET` y una decisión explícita del usuario; uno local podría leer un pack de
stickers de `assets`.

## 8. Hilos y rendimiento

- Todo el trabajo del IME ocurre en el hilo principal (requisito de
  `InputConnection`, `SpeechRecognizer` y `Vibrator`).
- No hay red ni E/S pesada: el historial JSON es pequeño y los ajustes caben en
  memoria.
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

- `gradle test`: pruebas unitarias de lógica pura (motor heurístico).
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
- Sin autocorrección ni diccionario de usuario; las sugerencias son de prefijo.
- Los emojis recientes se conservan solo durante la sesión del IME.
- La interfaz está en español; la i18n por recursos está pendiente.
- El historial no está cifrado (vive en prefs privadas del proceso).
- Sin tests instrumentados del IME en CI.
