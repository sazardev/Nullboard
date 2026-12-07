![Nullboard](docs/images/banner.png)

# Nullboard

Teclado Android minimalista inspirado en el lenguaje visual de Nothing: monocromo,
matriz de puntos, acento con intención y cero ruido. Privado por diseño,
configurable hasta el último detalle y pensado para funcionar **100 % offline**.

> «Nada sale de este dispositivo.»

## Capturas

| Teclado | Emojis | Ajustes |
| --- | --- | --- |
| ![Teclado](docs/images/keyboard.png) | ![Emojis](docs/images/emoji.png) | ![Ajustes](docs/images/settings.png) |

## Principios

- **Offline puro**: la app no declara el permiso `INTERNET`. Ni texto, ni audio, ni
  métricas salen del dispositivo.
- **Privado**: sin cuentas, sin anuncios, sin telemetría, sin copias de seguridad.
  El historial vive en `SharedPreferences` privado y se borra cuando quieras.
- **Configurable**: temas, acentos, tipografías, formas y altura de tecla, sonido,
  vibración, layouts, sugerencias, IA y voz.
- **Open source**: Apache-2.0.

## Funcionalidades (v0.1.0)

- Teclado QWERTY con variantes **QWERTY español, AZERTY, QWERTZ y Dvorak**,
  fila numérica opcional y acentos por pulsación larga.
- Páginas de símbolos (2), emojis por categorías con recientes, borrado con repetición.
- Barra de sugerencias offline, historial de escritura/portapapeles y acciones de
  reescritura (capitalizar, mayúsculas, minúsculas, título, limpiar espacios).
- Dictado por voz con el reconocedor del sistema, forzando el modo offline cuando el
  dispositivo lo soporta.
- Temas: Mono oscuro, Mono claro, Papel y Alto contraste; 5 acentos; 4 fuentes;
  3 formas de tecla.
- Sonido y vibración con volumen/intensidad configurables.
- Ajustes de privacidad, restablecimiento completo y borrado de historial.

La interfaz está en español en esta versión; la i18n por recursos está en el roadmap.

## Privacidad

| Permiso | Uso |
| --- | --- |
| `VIBRATE` | Feedback háptico de las teclas |
| `RECORD_AUDIO` | Solo dictado por voz; se pide explícitamente y el audio no se guarda |

Sin `INTERNET`. Sin backups (`allowBackup=false` + reglas de extracción vacías).

## Stack

- Kotlin 2.4 · Jetpack Compose (BOM 2026.12) · Material 3
- AGP 9.3.1 con Kotlin integrado · Gradle 9.8.1
- `minSdk 26` (Android 8) · `targetSdk 36` · `compileSdk 37.1`

## Documentación

- [Especificación de producto](docs/SPEC.md)
- [Sistema de diseño](docs/DESIGN.md)
- [Arquitectura](docs/ARCHITECTURE.md)
- [Guía para agentes](AGENTS.md) · [Changelog](CHANGELOG.md)

## Estructura

```
app/src/main/java/dev/nullboard/keyboard/
├── ai/          LocalAiEngine, HeuristicAiEngine, LlamaCppEngine (stub), registro
├── data/        ajustes, historial y portapapeles (todo local)
├── gif/         GifProvider (punto de extensión)
├── ime/         NullboardIme, KeyboardController, ImeViewOwners
├── sound/       sonido + háptica
├── ui/          teclado, emojis, ajustes, componentes y tema Nothing
└── voice/       SpeechInput, AndroidSpeechInput, WhisperCpp (stub)
```

La idea central: la UI Compose nunca habla con el `InputConnection` directamente.
`KeyboardController` concentra el estado del IME y `NullboardIme` conecta el ciclo de
vida del servicio; los motores de IA, voz y GIF son interfaces intercambiables.

## Compilar

```bash
# Requiere JDK 17+ y un SDK de Android (local.properties con sdk.dir)
./gradlew assembleDebug
./gradlew test

adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell ime enable dev.nullboard.keyboard/.ime.NullboardIme
adb shell ime set dev.nullboard.keyboard/.ime.NullboardIme
```

Para probar la entrada en debug: `adb shell am start -n dev.nullboard.keyboard/.DebugInputActivity`.

## Añadir motores

```kotlin
// IA: implementa LocalAiEngine y regístralo en AiEngineRegistry
class MiModelo : LocalAiEngine {
    override val id = "mi_modelo"
    override val displayName = "Mi modelo"
    override val isAvailable = true
    override fun suggestions(textBeforeCursor: String, limit: Int) = ...
    override fun rewrite(text: String, action: RewriteAction) = ...
}

// Voz: implementa SpeechInput (whisper.cpp, Vosk, ...)
// GIF: implementa GifProvider (pack local de stickers o proveedor online explícito)
```

## Roadmap

- Motor llama.cpp real y Whisper.cpp embebido (NDK ya disponible en la máquina).
- Proveedor GIF local y, opcional y explícito, uno online.
- Más layouts, fuentes, predicción bilingüe y personalización de gestos.
- Tests instrumentados del IME y capturas en CI.

## Licencia

Apache License 2.0. Ver [LICENSE](LICENSE).

Nullboard no está afiliado a Nothing Technology Limited; la inspiración es
puramente estética.
