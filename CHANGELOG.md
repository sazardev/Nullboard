# Changelog

Formato basado en [Keep a Changelog](https://keepachangelog.com/es-ES/1.1.0/).
Versionado semántico.

## [0.2.4] - 2026-12-08

### Añadido

- Web oficial en `site/`, desplegada en Cloudflare en `nullboard.sazardev.stream`,
  con vista previa del teclado construida con los tokens de la app.

## [0.2.3] - 2026-12-08

### Mejorado

- **Onboarding de primer arranque**: pasos guiados con estado real del teclado y
  del micrófono, cerrable y recordado.
- **Bancos de palabras ampliados** también para francés (220 000) e italiano
  (89 000), además de español e inglés.
- **Rendimiento**: vocabulario ordenado con búsqueda binaria en sugerencias y
  comprobación de palabras; el índice por letra inicial solo se crea si se usa el
  corrector.

## [0.2.2] - 2026-12-08

### Mejorado

- **Actualización desde GitHub**: consulta la última release, descarga el APK y abre el instalador del sistema (opt-in; única función de red, documentada).
- **Diagnóstico integrado**: comprobaciones de salud (permiso de red, Keystore,
  IME activo, micrófono, rangos de ajustes, datos aprendidos) y registro técnico
  en memoria sin texto escrito, copiable desde ajustes.
- Más espacio entre teclas (3 dp por defecto) y barra espaciadora más ancha.

## [0.2.1] - 2026-12-08

### Mejorado

- **Corrector más seguro**: comparación sin acentos (solo añade, nunca quita),
  sin correcciones ambiguas cuando no hay contexto y aprendizaje de la palabra
  original al deshacer una corrección.
- Vocabularios latinos ampliados con verbos y formas de uso frecuente.

## [0.2.0] - 2026-12-07

### Añadido

- **Modos de teclado**: normal, una mano (izquierda/derecha), flotante
  arrastrable con ancho ajustable y diseño de tableta (automático, ancho
  completo o dividido en dos mitades).
- **Diccionario local de aprendizaje**: aprende tus palabras al escribir y al
  aceptar sugerencias, las prioriza por frecuencia, con límite configurable y
  borrado desde ajustes. Todo permanece en el dispositivo.
- Ajustes de espaciado entre teclas y ancho del teclado.
- Vista previa en vivo del estilo de teclas en los ajustes.
- Protección de campos sensibles: sin aprendizaje, historial, sugerencias ni
  autocapitalización en contraseñas o editores que lo piden.
- Atajo de rendimiento: vocabulario indexado por letra inicial y caché de
  sugerencias por prefijo.
- **Autocorrección local** opcional y conservadora: solo palabras desconocidas a
  un error de distancia, respetando mayúsculas, acrónimos y campos sensibles.
- **Predicción de la siguiente palabra** a partir de los pares de tu historial y
  bigramas bilingües integrados, con ajuste para desactivarla.
- **Idiomas de entrada**: español, inglés, francés, italiano, japonés (kana
  directo con dakuten y conversión a kanji por diccionario), chino (pinyin →
  hanzi básico) y coreano (composición de hangul), con vocabulario y acentos por
  idioma.
- **Deslizar para escribir** con estela visual y decodificador local; se
  desactiva en el modo dividido.
- Diccionarios CJK ampliados (kana → kanji y más entradas pinyin) con búsqueda
  por prefijo compartida.
- **Escritura a mano**: pad de dibujo con reconocimiento por plantillas
  normalizadas (estilo $1), entrenable por el usuario, con candidatos, deshacer y
  borrado; las plantillas viven en preferencias privadas.
- **IA local estadística**: modelo de n-gramas (palabras, pares y tríos) que
  aprende del contexto de escritura, mejora la predicción de la siguiente palabra
  y se puede borrar desde ajustes; panel de trucos y estadísticas de lo aprendido.
- **Seguridad**: los datos aprendidos (historial, diccionario, n-gramas y
  trazos) se cifran en reposo con AES-GCM y una clave del Android Keystore;
  modo incógnito y borrado conjunto desde ajustes.
- **Configuración**: tema automático según el sistema y número de sugerencias
  visibles (1–5).
- **Predicción**: las sugerencias por prefijo se reordenan con el contexto
  predicho por el modelo de n-gramas, y la autocorrección elige entre candidatos
  equivalentes con ese mismo contexto.
- **Detalles de escritura**: emojis recientes persistentes, deshacer la
  autocorrección con ⌫, cursor arrastrando sobre el espacio, borrado de palabras
  arrastrando sobre ⌫ y borrado de entradas del historial con pulsación larga.
- **Rediseño visual**: iconos vectoriales propios (`NbIcon`) en lugar de emojis
  y glifos ASCII en teclas, barra superior y pad; esquinas más cuadradas, chips
  sin borde y animación de escala al pulsar teclas.
- Tests unitarios de la distancia Damerau-Levenshtein, del decodificador de
  gestos, de la composición de hangul, de los diccionarios pinyin y kana, del
  reconocedor de trazos, del modelo de n-gramas y del nuevo motor.

### Cambiado

- Las sugerencias priorizan el diccionario aprendido, luego el historial y por
  último el vocabulario integrado.
- Al aceptar una sugerencia se respeta el estado de mayúsculas.
- Versión 0.2.0 (versionCode 2).

## [0.1.0] - 2026-12-06

Primera versión funcional del teclado.

### Añadido

- IME Compose completo (`NullboardIme`) con ciclo de vida propio para la vista.
- Layouts QWERTY, QWERTY español, AZERTY, QWERTZ y Dvorak; fila numérica
  opcional; acentos por pulsación larga.
- Páginas de símbolos (2), selector de emojis por categorías con recientes.
- Barra superior con sugerencias offline, historial, portapapeles, variantes de
  tecla y acciones de reescritura.
- Borrado con repetición al mantener pulsado y doble espacio → punto.
- Historial local de escritura/emojis/portapapeles con límite configurable.
- IA heurística offline (`HeuristicAiEngine`) y punto de extensión para llama.cpp.
- Dictado con el reconocedor del sistema, prefiriendo el modo on-device, y punto
  de extensión para whisper.cpp.
- Ajustes completos: 4 temas, 5 acentos, 4 fuentes, forma y altura de tecla,
  sonido, vibración, distribuciones, sugerencias, privacidad e IA/voz.
- Sonido y háptica configurables.
- Actividad de depuración para probar el IME desde adb.
- Tests unitarios del motor heurístico.

### Notas

- Sin permiso de `INTERNET`; copias de seguridad desactivadas.
- GIF: solo interfaz `GifProvider`, sin proveedor incluido.
