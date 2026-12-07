# Changelog

Formato basado en [Keep a Changelog](https://keepachangelog.com/es-ES/1.1.0/).
Versionado semántico.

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
