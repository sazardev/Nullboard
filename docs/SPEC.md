# Especificación de producto · Nullboard

| Campo | Valor |
| --- | --- |
| Versión del documento | 0.2 |
| Estado | v0.2.4 implementada |
| Plataforma | Android 8.0+ (API 26), compilada contra API 37.1 |
| Paquete | `dev.nullboard.keyboard` |
| Licencia | Apache-2.0 |

## 1. Visión

Un teclado que desaparece: rápido, visualmente silencioso, sin nube y
configurable hasta el último detalle. Nullboard no intenta ser el teclado más
inteligente del mundo; intenta ser el más **claro, privado y tuyo**.

> «Nada sale de este dispositivo.» — promesa central del producto.

## 2. Principios de producto

| # | Principio | Consecuencia de diseño |
| --- | --- | --- |
| P1 | Offline por defecto y por diseño | La red existe solo como excepción opt-in y apagada por defecto (actualizador de GitHub y medios stock); el resto son motores locales detrás de interfaces |
| P2 | Privacidad verificable | Sin cuentas, analítica ni crash reporting; backups desactivados |
| P3 | Minimalismo Nothing | Monocromo, matriz de puntos, acento como señal, cero adornos |
| P4 | Configurable sin fricción | Ajustes con efecto inmediato; nada de menús profundos |
| P5 | Claridad honesta | Cada ajuste hace algo real; los motores no instalados lo dicen |

## 3. Personas y escenarios

- **A. Usuario preocupado por la privacidad.** No quiere que su teclado envíe
  texto, estadísticas ni audio. Quiere saber qué permiso usa y para qué.
- **B. Entusiasta de la personalización.** Cambia tema, acento, fuente, altura y
  distribución hasta encontrar «su» teclado.
- **C. Usuario bilingüe (ES/EN).** Necesita ñ, acentos, sugerencias y varios
  layouts sin cambiar de app.

Escenarios clave: escribir un mensaje, dictar una frase, pegar del
portapapeles, corregir mayúsculas de la última frase, cambiar el tema, borrar el
historial.

## 4. Alcance

### 4.1 En alcance para v0.2

- Teclado completo de caracteres, símbolos y emojis.
- 5 distribuciones, fila numérica opcional, acentos por pulsación larga.
- **Modos de teclado**: normal, una mano (izquierda/derecha), flotante
  arrastrable y diseño de tableta (automático, ancho completo o dividido).
- **Aprendizaje local de palabras** con ranking por frecuencia, límite
  configurable y borrado explícito.
- **Idiomas de entrada**: ES, EN, FR, IT, JA (kana + kanji por diccionario), ZH
  (pinyin básico) y KO (hangul), con vocabulario y acentos propios.
- **Deslizar para escribir** con decodificador local y estela visual.
- **Escritura a mano** en un pad que reconoce los trazos que le enseñes y los
  guarda en el dispositivo.
- **IA local estadística**: n-gramas (palabras, pares y tríos) aprendidos de lo
  que escribes para predecir la siguiente palabra, con borrado explícito.
- **Seguridad**: cifrado en reposo de los datos aprendidos con una clave del
  Android Keystore, modo incógnito y borrado conjunto.
- **Actualización automática opcional** desde GitHub Releases: consulta la última versión, descarga el APK y abre el instalador del sistema. Excepción de red documentada y opt-in.
- **GIF e imágenes stock gratuitas (opt-in, apagado por defecto)**: panel accesible desde la página de emojis (botón «GIF») con fuentes sin clave ni registro — Openverse, Wikimedia Commons y Picsum — detrás de `MediaProvider` (con adaptador a `GifProvider`). Solo se hacen peticiones cuando el ajuste «GIF e imágenes online» está activo y el panel está abierto; las búsquedas son la query del usuario o temas prefijados. Al tocar una pieza se descarga a caché (máx. 15 MB, con verificación del formato real) y se inserta como contenido real vía `commitContent` si el editor lo acepta; si no, se pega el enlace. Cada pieza conserva su licencia: la atribución se muestra en el panel y debe respetarse al compartirla.
- **Configuración**: tema automático del sistema y número de sugerencias.
- **Detalles de escritura**: emojis recientes persistentes, deshacer
  autocorrección, cursor por arrastre en el espacio y borrado individual del historial.
- **Autocorrección conservadora** y **predicción de la siguiente palabra** con
  bigramas del historial, todo en el dispositivo.
- Barra superior con sugerencias, historial, portapapeles, variantes y acciones.
- IA heurística local y voz del sistema (preferencia on-device).
- Ajustes de apariencia, tipografía, feedback, escritura, historial, aprendizaje,
  IA, voz y privacidad.
- Vista previa en vivo del estilo de teclas dentro de los ajustes.
- Actividad de depuración para probar el IME desde adb.

### 4.2 Fuera de alcance (v0.2)

- LLM real instalado (llama.cpp) y whisper.cpp.
- Predicción neuronal y reconocimiento de gestos con modelo probabilístico.
- Conversión morfológica completa de japonés y chino (requiere diccionarios y
  modelos de contexto).
- Reconocimiento automático de escritura a mano con un modelo ML: el pad actual
  usa plantillas que el usuario enseña.
- Sincronización entre dispositivos, cuentas o nube.
- Múltiples idiomas simultáneos por subtipo y temas personalizados por el usuario.

## 5. Requisitos funcionales

| ID | Requisito | Criterio de aceptación |
| --- | --- | --- |
| RF-01 | Entrada de caracteres | Tocar una tecla inserta el carácter; shift alterna ⇧ → ⇪ → apagado; borrar corto y con repetición; enter respeta `imeOptions` del editor |
| RF-02 | Distribuciones | QWERTY, QWERTY ES (ñ), AZERTY, QWERTZ y Dvorak; la fila numérica se activa en ajustes |
| RF-03 | Acentos | Pulsación larga sobre vocal/n/ç/s ofrece variantes en la barra superior; tocar una la inserta |
| RF-04 | Símbolos | Dos páginas con conmutación `?123` / `=<` / `ABC`; incluye flechas de cursor |
| RF-05 | Emojis | Pestañas por categoría, recientes de la sesión, inserción con un toque, controles ABC/⌫/espacio/↵ |
| RF-06 | Sugerencias | Prefijo sobre vocabulario + historial; tocar reemplaza el prefijo actual y añade espacio; respeta el límite de 3 |
| RF-07 | IA local | Motor heurístico con acciones: capitalizar frase, MAYÚSCULAS, minúsculas, título y limpiar espacios; se aplica a la última frase |
| RF-08 | Voz | El micrófono pide permiso si falta; usa el reconocedor del sistema; prefiere el reconocedor on-device (API 31+); muestra resultados parciales; inserta el texto final; informa errores |
| RF-09 | Historial | Guarda palabras al separador, emojis y portapapeles pegado; límite configurable; permite insertar, eliminar y borrar todo |
| RF-10 | Portapapeles | Lectura best-effort; si Android la deniega no hay crash; chip «Pegar» en el historial |
| RF-11 | Ajustes | Todos los de la matriz se aplican al instante y persisten entre arranques |
| RF-12 | Feedback | Sonido y vibración independientes, con volumen e intensidad configurables |
| RF-13 | Privacidad | Sin `INTERNET`; `allowBackup=false`; reglas de extracción vacías; el texto nunca se escribe en logs |
| RF-14 | Onboarding | Tarjeta guiada de primer arranque con 3 pasos y estado real: activar el teclado, seleccionarlo como entrada y micrófono opcional; se cierra con «Empezar» u «Omitir» y no vuelve a mostrarse (se recuerda en ajustes) |
| RF-15 | Compatibilidad | Funciona de API 26 a 37.x; nunca ocupa la pantalla completa (no fullscreen IME); respeta modo oscuro/claro propio |
| RF-16 | Modos de teclado | Normal, una mano izquierda/derecha (ancho 60–100 %), flotante arrastrable en horizontal y tableta con centrado, ancho completo o filas divididas |
| RF-17 | Aprendizaje local | Aprende palabras al separar (espacio, enter, coma, punto) o al aceptar una sugerencia; deduplica sin distinguir mayúsculas, ordena por frecuencia, respeta el límite y se puede borrar |
| RF-18 | Campos sensibles | En contraseñas o editores con `IME_FLAG_NO_PERSONALIZED_LEARNING` no se aprenden palabras, no se guarda historial y no se muestran sugerencias |
| RF-19 | Autocorrección | Opcional y conservadora: al separar una palabra, solo si es desconocida, tiene ≥ 3 letras, no es acrónimo ni contiene puntuación, y existe un candidato cercano; compara sin acentos (solo añade acentos, nunca los quita), conserva la mayúscula inicial, prefiere el candidato que encaja con el contexto y no corrige si hay varios candidatos ambiguos sin contexto; al deshacer con ⌫ aprende la palabra original |
| RF-20 | Predicción | Tras un espacio propone la siguiente palabra: primero los pares vistos en el historial ordenados por frecuencia y luego bigramas bilingües integrados; el ajuste se puede desactivar |
| RF-21 | Idiomas | El selector cambia vocabulario y acentos: latinos completos; JA usa kana con dakuten y candidatos kanji de un diccionario integrado, KO compone hangul desde jamo y ZH muestra candidatos pinyin → hanzi de un diccionario básico |
| RF-22 | Deslizar | Arrastrar sobre las letras dibuja una estela y al soltar decodifica la palabra con mejor puntuación; no se activa en modo dividido, chino ni coreano; el primer carácter pulsado se sustituye por la palabra final |
| RF-23 | Escritura a mano | El pad captura trazos, los normaliza (caja unitaria + remuestreo) y los compara con plantillas guardadas; el usuario enseña un carácter tocándolo en la fila inferior y puede deshacer, borrar o insertar un candidato |
| RF-24 | IA local | Aprende unigramas, bigramas y trigramas de las palabras escritas y predice la siguiente con el contexto más largo disponible; límite acotado, ajuste on/off y borrado desde ajustes |
| RF-25 | Seguridad local | Historial, diccionario, n-gramas y trazos se cifran en reposo con AES-GCM y una clave no exportable del Android Keystore; si el Keystore falla se conserva el texto plano para no perder datos, y el modo incógnito no guarda ni aprende nada |
| RF-26 | Detalles de escritura | Los emojis recientes persisten; ⌫ justo después de una autocorrección la deshace (5 s); arrastrar sobre el espacio mueve el cursor; arrastrar sobre ⌫ borra palabras; mantener una entrada del historial la borra |
| RF-27 | Diagnóstico | Ajustes muestra comprobaciones (INTERNET ausente, Keystore, IME activo, micrófono, rangos de ajustes, datos aprendidos) y un registro técnico en memoria que nunca guarda texto escrito, con acciones de copiar informe y limpiar |
| RF-28 | Actualización | Con el ajuste activo se consulta la última release de GitHub al abrir la app, se compara la versión y, si hay una nueva, se descarga el APK a caché y se abre el instalador del sistema; nunca se instala en silencio. Excepción de red documentada: opt-in, solo a GitHub y sin enviar datos |

## 6. Matriz de ajustes

| Ajuste | Clave | Defecto | Rango / opciones | Efecto |
| --- | --- | --- | --- | --- |
| Tema | `theme` | Mono oscuro | Mono oscuro / Mono claro / Papel / Alto contraste | Paleta del teclado y de la app |
| Seguir al sistema | `follow_system_theme` | No | Sí / No | Alterna Mono oscuro/claro según Android |
| Acento | `accent` | Rojo Nothing | Rojo Nothing / Mono / Grafito / Ámbar / Menta | Color de señal (Enter, controles, selección) |
| Fuente | `font` | Monoespaciada | Mono / Sans / Serif / Cursiva | Tipografía de las teclas |
| Forma de tecla | `key_shape` | Squircle | Squircle / Redondeada / Cuadrada | Radio de las teclas |
| Altura de tecla | `key_height` | 54 dp | 40–72 dp (paso 2) | Altura de cada fila |
| Tamaño de letra | `font_size` | 20 sp | 14–28 sp | Tamaño del texto de las teclas |
| Bordes de tecla | `key_borders` | No | Sí / No | Borde de 1 dp en teclas normales |
| Fila de números | `number_row` | No | Sí / No | Fila 1234567890 sobre las letras |
| Espaciado de tecla | `key_spacing` | 3 dp | 0–6 dp | Separación horizontal entre teclas |
| Modo de teclado | `keyboard_mode` | Normal | Normal / Una mano izq. / Una mano der. / Flotante | Ancho y alineación del teclado; el flotante se arrastra en horizontal |
| Ancho del teclado | `keyboard_width` | 88 % | 60–100 % | Ancho relativo en modo una mano o flotante |
| Diseño en tableta | `tablet_layout` | Automático | Automático / Ancho completo / Dividido | Centrado a 840 dp, ancho total o filas divididas en pantallas ≥ 600 dp |
| Sonido | `key_sound` | Sí | Sí / No | Tono de pulsación |
| Volumen | `sound_volume` | 35 % | 0–100 % | Amplitud del tono |
| Vibración | `haptics` | Sí | Sí / No | Feedback háptico |
| Intensidad | `haptic_strength` | 35 % | 0–100 % | Amplitud de vibración (si el dispositivo la soporta) |
| Distribución | `layout` | QWERTY ES | QWERTY / QWERTY ES / AZERTY / QWERTZ / Dvorak | Letras del teclado |
| Idioma de entrada | `input_language` | Español | ES / EN / FR / IT / JA / ZH / KO | Vocabulario, acentos y disposición kana/hangul |
| Deslizar para escribir | `swipe_typing` | Sí | Sí / No | Gestos sobre las letras (no en modo dividido, chino ni coreano) |
| Sugerencias | `suggestions` | Sí | Sí / No | Barra de sugerencias |
| Sugerencias visibles | `suggestion_count` | 3 | 1–5 | Chips máximos en la barra |
| Autocapitalizar | `auto_caps` | Sí | Sí / No | Shift automático tras fin de frase |
| Doble espacio → punto | `double_space` | Sí | Sí / No | Segundo espacio en < 350 ms inserta «. » |
| Autocorrección | `auto_correct` | No | Sí / No | Corrige palabras desconocidas a un error de distancia |
| Predecir siguiente palabra | `next_word` | Sí | Sí / No | Sugerencias tras un espacio según el historial |
| Guardar historial | `history` | Sí | Sí / No | Persistencia de palabras/emojis |
| Leer portapapeles | `clipboard` | Sí | Sí / No | Lectura del portapapeles al abrir historial |
| Límite de historial | `history_limit` | 80 | 20–200 (paso 20) | Entradas máximas |
| Aprender palabras | `learn_words` | Sí | Sí / No | Diccionario local que alimenta las sugerencias |
| Aprender contexto | `learn_context` | Sí | Sí / No | N-gramas locales para predecir la siguiente palabra |
| Modo incógnito | `incognito` | No | Sí / No | No guarda ni aprende nada de lo escrito |
| Buscar actualizaciones | `check_updates` | Sí | Sí / No | Consulta GitHub al abrir la app (red opt-in)
| GIF e imágenes online | `media_enabled` | **No** | Sí / No | Habilita el panel GIF/fotos (Openverse/Wikimedia/Picsum, gratis y sin clave); apagado por defecto |
| Fuente de medios | `media_source` | Openverse | Openverse / Wikimedia / Picsum | Catálogo usado por el panel de medios |
| Límite del diccionario | `dictionary_limit` | 500 | 100–2000 (paso 100) | Palabras aprendidas máximas |
| IA local | `ai` | Sí | Sí / No | Sugerencias + acciones de reescritura |
| Motor de IA | `ai_engine` | Heurístico | Heurístico / Llama.cpp (no instalado) | Implementación usada |
| Voz | `voice` | Sí | Sí / No | Botón de micrófono |
| Motor de voz | `voice_engine` | Sistema | Sistema / Whisper.cpp (no instalado) | Implementación usada |

## 7. Requisitos no funcionales

| ID | Requisito | Objetivo |
| --- | --- | --- |
| RNF-1 | Latencia de tecla | < 50 ms percibidos (feedback en el mismo frame de la pulsación) |
| RNF-2 | Arranque del IME | Primer frame útil < 300 ms en un dispositivo medio; sin trabajo de disco pesado en el hilo principal |
| RNF-3 | Tamaño | APK debug ligero; sin modelos empaquetados en v0.2 |
| RNF-4 | Memoria | Sin modelos cargados; estado del teclado en memoria acotado |
| RNF-5 | Compatibilidad | API 26–37.1, orientaciones vertical/horizontal y RTL |
| RNF-6 | Accesibilidad | Contraste de texto AA, objetivos táctiles ≥ 44 dp, fuentes escalables en ajustes |
| RNF-7 | Mantenibilidad | Motores pluggables, sin dependencias de red, build reproducible con Gradle wrapper |
| RNF-8 | Seguridad | Servicio protegido por `BIND_INPUT_METHOD`; datos en almacenamiento privado; sin componentes exportados innecesarios |

## 8. Privacidad y datos

| Dato | Se guarda | Dónde | Se comparte |
| --- | --- | --- | --- |
| Texto escrito | Solo si el historial está activo | `SharedPreferences` privadas | Nunca |
| Palabras aprendidas | Solo si el aprendizaje está activo | `SharedPreferences` privadas | Nunca |
| Trazos de escritura a mano | Solo si los enseñas | `SharedPreferences` privadas | Nunca |
| N-gramas de contexto | Solo si el aprendizaje está activo | `SharedPreferences` privadas | Nunca |
| Emojis usados | Solo si el historial está activo | `SharedPreferences` privadas | Nunca |
| Portapapeles pegado | Solo si el historial está activo | `SharedPreferences` privadas | Nunca |
| Audio del dictado | No | — | Nunca |
| Ajustes | Sí | `SharedPreferences` privadas | Nunca |
| Estadísticas / crashes | No | — | Nunca |

Los datos aprendidos (historial, diccionario, n-gramas y trazos) se cifran en
reposo con AES-GCM y una clave no exportable del Android Keystore; si el
Keystore no está disponible se conserva el texto plano para no perder datos.

Permisos declarados: `VIBRATE` (háptica) y `RECORD_AUDIO` (dictado, solicitado en
tiempo de ejecución). `INTERNET` está deliberadamente ausente.

## 9. Criterios de aceptación de v0.2

- [x] El IME se registra en el sistema y se puede seleccionar.
- [x] Se puede escribir texto con las teclas del propio teclado (verificado en
      emulador: se escribió «Hola» con toques reales).
- [x] Los layouts ES muestran ñ y los acentos por pulsación larga.
- [x] El selector de emojis pinta y permite insertar.
- [x] La pantalla de ajustes muestra todas las secciones y persiste cambios.
- [ ] Los modos una mano, flotante y tableta cambian el teclado en vivo (pendiente de emulador).
- [x] El diccionario local aprende, prioriza sugerencias y se puede borrar (tests unitarios).
- [ ] En campos de contraseña no se aprende ni se guarda historial (pendiente de emulador).
- [x] La autocorrección y la predicción se pueden activar/desactivar y están cubiertas por tests.
- [x] El decodificador de gestos, la composición de hangul y los vocabularios están cubiertos por tests.
- [x] Los diccionarios pinyin → hanzi y kana → kanji están cubiertos por tests.
- [x] El reconocedor de plantillas de escritura a mano está cubierto por tests.
- [ ] El pad de escritura a mano y los idiomas funcionan en el IME (pendiente de emulador).
- [ ] El cifrado en reposo, el modo incógnito y el tema automático funcionan en el IME (pendiente de emulador).
- [ ] Los idiomas, el gesto y la composición de hangul funcionan en el IME (pendiente de emulador).
- [x] La privacidad se mantiene: sin `INTERNET`, sin backups.
- [x] `gradle assembleDebug` y `gradle test` pasan.

## 10. Roadmap

1. **v0.3** — Panel GIF/fotos con fuentes gratuitas sin clave (Openverse,
   Wikimedia, Picsum), opt-in y apagado por defecto; más emojis.
2. **v0.4** — Motor llama.cpp real (modelo descargable por el usuario) y
   whisper.cpp embebido con modelos opcionales.
3. **v0.5** — Mejoras del gesto y de la predicción (modelo probabilístico),
   recientes de emoji persistentes y diccionarios CJK ampliables.
4. **v1.0** — i18n por recursos, temas personalizados y catálogo de fuentes
   instalables.

## 11. Glosario

- **IME**: Input Method Editor, el servicio de teclado de Android.
- **Subtype**: variante de entrada declarada en `method.xml`.
- **Motor**: implementación concreta de IA, voz o GIF detrás de una interfaz.
- **Squircle**: forma de tecla intermedia entre cuadrado y círculo.
