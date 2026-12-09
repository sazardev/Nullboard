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
  El historial, el diccionario, el contexto y los trazos se cifran en reposo con
  una clave del Android Keystore y se borran cuando quieras. Modo incógnito para
  no guardar nada.
- **Configurable**: temas, acentos, tipografías, formas y altura de tecla, sonido,
  vibración, layouts, sugerencias, IA y voz.
- **Open source**: Apache-2.0.

## Funcionalidades (v0.2.4)

- Teclado QWERTY con variantes **QWERTY español, AZERTY, QWERTZ y Dvorak**,
  fila numérica opcional y acentos por pulsación larga.
- **Modos de teclado**: normal, una mano (izquierda/derecha), flotante
  (arrastrable y con ancho ajustable) y diseño de tableta (centrado, ancho
  completo o dividido en dos mitades).
- **Aprendizaje local**: diccionario privado que aprende tus palabras al escribir
  y prioriza las sugerencias; límite configurable y borrado desde ajustes.
- Páginas de símbolos (2), emojis por categorías con recientes, borrado con repetición.
- Barra de sugerencias offline, historial de escritura/portapapeles y acciones de
  reescritura (capitalizar, mayúsculas, minúsculas, título, limpiar espacios).
- **Idiomas de entrada**: español, inglés, francés, italiano, japonés (kana +
  conversión a kanji por diccionario), chino (pinyin → hanzi básico) y coreano
  (composición de hangul), cada uno con su vocabulario y acentos.
- **Diccionarios enormes** empaquetados en el APK: español (56 000), inglés (102 000), francés (220 000) e italiano (89 000) palabras, que alimentan sugerencias y corrección.
- **IA local que aprende**: modelo de n-gramas en el dispositivo (palabras,
  pares y tríos) que mejora la predicción de la siguiente palabra y se puede
  borrar desde ajustes.
- **Seguridad local**: datos aprendidos cifrados en reposo (AES-GCM + Android
  Keystore), modo incógnito, sin aprendizaje en campos sensibles.
- **Configuración viva**: tema siguiendo al sistema, número de sugerencias,
  ancho/espaciado/modo del teclado y vista previa.
- **Escritura a mano**: pad de dibujo con reconocimiento por plantillas que
  aprende los caracteres que le enseñes, sin modelo ni red.
- **Detalles de escritura**: emojis recientes persistentes, deshacer la
  autocorrección con ⌫, cursor moviéndose al arrastrar sobre la barra espaciadora,
  borrado de palabras arrastrando sobre ⌫ y borrado de entradas del historial con
  pulsación larga.
- **Deslizar para escribir**: traza una palabra sobre las letras y se decodifica
  localmente con estela visual; se puede desactivar.
- **Autocorrección local** (opcional) y **predicción de la siguiente palabra** a
  partir de tus frases, sin enviar nada fuera.
- Dictado por voz con el reconocedor del sistema, forzando el modo offline cuando el
  dispositivo lo soporta.
- Temas: Mono oscuro, Mono claro, Papel y Alto contraste; 5 acentos; 4 fuentes;
  3 formas de tecla; altura y espaciado de tecla.
- Sonido y vibración con volumen/intensidad configurables.
- **Campos sensibles**: en contraseñas no se guardan palabras, historial ni
  sugerencias.
- Ajustes de privacidad, vista previa del teclado, restablecimiento completo y
  borrado de historial y diccionario.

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
├── data/        ajustes, historial, diccionario, contexto y portapapeles (local)
├── gif/         GifProvider (punto de extensión)
├── handwriting/ reconocimiento de trazos por plantillas (offline)
├── ime/         NullboardIme, KeyboardController, ImeViewOwners
├── language/    vocabulario, composición de hangul y pinyin → hanzi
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

- Conversión real de japonés (kanji) y chino (hanzi con frase completa), y
  diccionarios ampliables.
- Motor llama.cpp real y Whisper.cpp embebido (NDK ya disponible en la máquina).
- Proveedor GIF local y, opcional y explícito, uno online.
- Más layouts y fuentes, personalización de gestos y tests instrumentados del IME.

## Licencia

Apache License 2.0. Ver [LICENSE](LICENSE).

Nullboard no está afiliado a Nothing Technology Limited; la inspiración es
puramente estética.
