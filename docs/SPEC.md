# Especificación de producto · Nullboard

| Campo | Valor |
| --- | --- |
| Versión del documento | 0.1 |
| Estado | v0.1.0 implementada |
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
| P1 | Offline por defecto y por diseño | Sin permiso `INTERNET`; motores locales detrás de interfaces |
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

### 4.1 En alcance para v0.1

- Teclado completo de caracteres, símbolos y emojis.
- 5 distribuciones, fila numérica opcional, acentos por pulsación larga.
- Barra superior con sugerencias, historial, portapapeles, variantes y acciones.
- IA heurística local y voz del sistema (preferencia on-device).
- Ajustes de apariencia, tipografía, feedback, escritura, historial, IA, voz y
  privacidad.
- Actividad de depuración para probar el IME desde adb.

### 4.2 Fuera de alcance (v0.1)

- LLM real instalado (llama.cpp), whisper.cpp y proveedor GIF.
- Predicción neuronal, autocorrección de diccionario y gestos de deslizamiento.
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
| RF-14 | Onboarding | Tarjeta con «Activar teclado», «Elegir teclado» y «Permitir micrófono» |
| RF-15 | Compatibilidad | Funciona de API 26 a 37.x; nunca ocupa la pantalla completa (no fullscreen IME); respeta modo oscuro/claro propio |

## 6. Matriz de ajustes

| Ajuste | Clave | Defecto | Rango / opciones | Efecto |
| --- | --- | --- | --- | --- |
| Tema | `theme` | Mono oscuro | Mono oscuro / Mono claro / Papel / Alto contraste | Paleta del teclado y de la app |
| Acento | `accent` | Rojo Nothing | Rojo Nothing / Mono / Grafito / Ámbar / Menta | Color de señal (Enter, controles, selección) |
| Fuente | `font` | Monoespaciada | Mono / Sans / Serif / Cursiva | Tipografía de las teclas |
| Forma de tecla | `key_shape` | Squircle | Squircle / Redondeada / Cuadrada | Radio de las teclas |
| Altura de tecla | `key_height` | 54 dp | 40–72 dp (paso 2) | Altura de cada fila |
| Tamaño de letra | `font_size` | 20 sp | 14–28 sp | Tamaño del texto de las teclas |
| Bordes de tecla | `key_borders` | Sí | Sí / No | Borde de 1 dp en teclas normales |
| Fila de números | `number_row` | No | Sí / No | Fila 1234567890 sobre las letras |
| Sonido | `key_sound` | Sí | Sí / No | Tono de pulsación |
| Volumen | `sound_volume` | 35 % | 0–100 % | Amplitud del tono |
| Vibración | `haptics` | Sí | Sí / No | Feedback háptico |
| Intensidad | `haptic_strength` | 35 % | 0–100 % | Amplitud de vibración (si el dispositivo la soporta) |
| Distribución | `layout` | QWERTY ES | QWERTY / QWERTY ES / AZERTY / QWERTZ / Dvorak | Letras del teclado |
| Sugerencias | `suggestions` | Sí | Sí / No | Barra de sugerencias |
| Autocapitalizar | `auto_caps` | Sí | Sí / No | Shift automático tras fin de frase |
| Doble espacio → punto | `double_space` | Sí | Sí / No | Segundo espacio en < 350 ms inserta «. » |
| Guardar historial | `history` | Sí | Sí / No | Persistencia de palabras/emojis |
| Leer portapapeles | `clipboard` | Sí | Sí / No | Lectura del portapapeles al abrir historial |
| Límite de historial | `history_limit` | 80 | 20–200 (paso 20) | Entradas máximas |
| IA local | `ai` | Sí | Sí / No | Sugerencias + acciones de reescritura |
| Motor de IA | `ai_engine` | Heurístico | Heurístico / Llama.cpp (no instalado) | Implementación usada |
| Voz | `voice` | Sí | Sí / No | Botón de micrófono |
| Motor de voz | `voice_engine` | Sistema | Sistema / Whisper.cpp (no instalado) | Implementación usada |

## 7. Requisitos no funcionales

| ID | Requisito | Objetivo |
| --- | --- | --- |
| RNF-1 | Latencia de tecla | < 50 ms percibidos (feedback en el mismo frame de la pulsación) |
| RNF-2 | Arranque del IME | Primer frame útil < 300 ms en un dispositivo medio; sin trabajo de disco pesado en el hilo principal |
| RNF-3 | Tamaño | APK debug ligero; sin modelos empaquetados en v0.1 |
| RNF-4 | Memoria | Sin modelos cargados; estado del teclado en memoria acotado |
| RNF-5 | Compatibilidad | API 26–37.1, orientaciones vertical/horizontal y RTL |
| RNF-6 | Accesibilidad | Contraste de texto AA, objetivos táctiles ≥ 44 dp, fuentes escalables en ajustes |
| RNF-7 | Mantenibilidad | Motores pluggables, sin dependencias de red, build reproducible con Gradle wrapper |
| RNF-8 | Seguridad | Servicio protegido por `BIND_INPUT_METHOD`; datos en almacenamiento privado; sin componentes exportados innecesarios |

## 8. Privacidad y datos

| Dato | Se guarda | Dónde | Se comparte |
| --- | --- | --- | --- |
| Texto escrito | Solo si el historial está activo | `SharedPreferences` privadas | Nunca |
| Emojis usados | Solo si el historial está activo | `SharedPreferences` privadas | Nunca |
| Portapapeles pegado | Solo si el historial está activo | `SharedPreferences` privadas | Nunca |
| Audio del dictado | No | — | Nunca |
| Ajustes | Sí | `SharedPreferences` privadas | Nunca |
| Estadísticas / crashes | No | — | Nunca |

Permisos declarados: `VIBRATE` (háptica) y `RECORD_AUDIO` (dictado, solicitado en
tiempo de ejecución). `INTERNET` está deliberadamente ausente.

## 9. Criterios de aceptación de v0.1

- [x] El IME se registra en el sistema y se puede seleccionar.
- [x] Se puede escribir texto con las teclas del propio teclado (verificado en
      emulador: se escribió «Hola» con toques reales).
- [x] Los layouts ES muestran ñ y los acentos por pulsación larga.
- [x] El selector de emojis pinta y permite insertar.
- [x] La pantalla de ajustes muestra todas las secciones y persiste cambios.
- [x] La privacidad se mantiene: sin `INTERNET`, sin backups.
- [x] `gradle assembleDebug` y `gradle test` pasan.

## 10. Roadmap

1. **v0.2** — Proveedor GIF local + `TenorGifProvider` opcional y explícito; más
   emojis y búsqueda por nombre.
2. **v0.3** — Motor llama.cpp real (modelo descargable por el usuario) y
   whisper.cpp embebido con modelos opcionales.
3. **v0.4** — Autocorrección, diccionario personal, predicción de siguiente
   palabra y gestos.
4. **v1.0** — i18n por recursos, temas personalizados, modo tableta y catálogo
   de fuentes instalables.

## 11. Glosario

- **IME**: Input Method Editor, el servicio de teclado de Android.
- **Subtype**: variante de entrada declarada en `method.xml`.
- **Motor**: implementación concreta de IA, voz o GIF detrás de una interfaz.
- **Squircle**: forma de tecla intermedia entre cuadrado y círculo.
