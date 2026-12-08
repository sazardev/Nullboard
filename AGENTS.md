# AGENTS.md

Guía para agentes de IA (y humanos) que trabajen en el repositorio Nullboard.

## Qué es este proyecto

Nullboard es un teclado Android (IME) escrito en Kotlin con Jetpack Compose.
Minimalista, inspirado en el lenguaje visual de Nothing, configurable y diseñado
para funcionar 100 % offline. Paquete: `dev.nullboard.keyboard`.

- `minSdk 26` · `targetSdk 36` · `compileSdk 37` + `compileSdkMinor 1`
- AGP 9.3.1 con **Kotlin integrado** · Gradle 9.8.1 · Kotlin 2.4.10
- Compose BOM 2026.12.00 · Material 3

## Comandos verificados

```bash
# Compilar y probar
gradle assembleDebug          # también ./gradlew cuando la distribución esté descargada
gradle test

# Instalar y activar en un emulador/dispositivo
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell ime enable dev.nullboard.keyboard/.ime.NullboardIme
adb shell ime set dev.nullboard.keyboard/.ime.NullboardIme

# Campo de texto de depuración (solo debug)
adb shell am start -n dev.nullboard.keyboard/.DebugInputActivity

# El AVD suele tener teclado físico; forzar el teclado en pantalla:
adb shell settings put secure show_ime_with_hard_keyboard 1
```

**Trampas conocidas**

- Reinstalar el APK puede restablecer el IME por defecto a Gboard: vuelve a
  ejecutar `ime set` después de cada `adb install`.
- `adb shell am force-stop dev.nullboard.keyboard` desvincula el IME hasta
  volver a seleccionarlo.
- La pantalla de un AVD con `hw.keyboard=yes` oculta el teclado en pantalla.

## Invariantes que no se rompen

1. **Privacidad**: la app no declara `INTERNET`. No añadas analítica, crash
   reporting, cuentas ni sincronización. Cualquier integración de red debe ser
   opcional, estar apagada por defecto y documentarse en `docs/SPEC.md`.
2. **Todo el texto pasa por `KeyboardController`**. Los composables nunca
   tocan `InputConnection` directamente; el servicio solo gestiona el ciclo de
   vida.
3. **Una sola fuente de verdad**: ajustes en `SettingsRepository`, historial en
   `HistoryRepository`, palabras aprendidas en `UserDictionaryRepository`. Nada
   de estado duplicado en paralelo.
4. **Motores detrás de interfaces**: IA (`LocalAiEngine`), voz (`SpeechInput`) y
   GIF (`GifProvider`). La UI no conoce implementaciones concretas.
5. **Tema por tokens**: usa `LocalNullboardColors` / `nullboardColors()`. No
   escribas colores literales en pantallas nuevas.
6. **Persistencia local**: SharedPreferences privadas; nunca almacenes texto en
   logs ni en almacenamiento externo.
7. **AGP 9**: no apliques `org.jetbrains.kotlin.android` (Kotlin es integrado).
   Usa `org.jetbrains.kotlin.plugin.compose` para Compose y el DSL
   `kotlin { compilerOptions { … } }` si necesitas opciones del compilador.

## Estructura

```
app/src/main/java/dev/nullboard/keyboard/
├── NullboardApp.kt          Application + repositorios
├── ai/                      LocalAiEngine, heurístico, stub llama.cpp
├── data/                    settings, history, dictionary, learning, clipboard (local)
├── gif/                     GifProvider (punto de extensión)
├── handwriting/             reconocimiento de trazos por plantillas
├── ime/                     servicio, controlador, owners de Compose
├── language/                vocabulario, hangul, pinyin → hanzi y kana → kanji
├── sound/                   sonido + háptica
├── ui/                      keyboard, emoji, settings, components, theme
└── voice/                   SpeechInput, sistema, stub whisper.cpp

app/src/debug/               actividad y manifiesto solo-debug
docs/                        SPEC, DESIGN, ARCHITECTURE, imágenes
```

## Convenciones

- Kotlin estilo oficial, 4 espacios, comas finales, paquetes por feature.
- La UI de la app está en español en v0.2; la i18n por recursos está pendiente.
- Comenta el *por qué*, no el *qué*.
- Los tests unitarios cubren lógica pura (motores, transformaciones). Todo
  cambio de comportamiento debe mantener `gradle test` en verde.
- Actualiza `README.md`, `docs/SPEC.md`, `docs/DESIGN.md`, `docs/ARCHITECTURE.md`
  y `CHANGELOG.md` cuando cambie el comportamiento o la arquitectura.

## Definición de «hecho»

- `gradle assembleDebug` y `gradle test` pasan.
- No se añaden permisos nuevos (especialmente `INTERNET`).
- La funcionalidad se verificó en emulador cuando afecta al IME.
- La documentación refleja el estado real, incluidas las limitaciones.
