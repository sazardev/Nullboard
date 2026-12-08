# Sistema de diseño · Nullboard

## 1. Filosofía

Nullboard traduce el lenguaje de Nothing al español cotidiano: **monocromo,
matriz de puntos y un único acento con intención**. Nada de sombras, gradientes ni
cristal. La jerarquía se construye con tipografía monoespaciada, bordes finos y
espacio negativo.

Cuatro reglas:

1. **Blanco y negro primero.** El color es información, no decoración.
2. **El punto es la firma.** Filas de puntos marcan secciones y estados.
3. **Plano y honesto.** Una tecla parece una tecla; un ajuste hace lo que dice.
4. **Aire.** Densidad baja, objetivos táctiles generosos, texto corto.

## 2. Tokens de color

### 2.1 Roles por tema

| Rol | Mono oscuro | Mono claro | Papel | Alto contraste |
| --- | --- | --- | --- | --- |
| `background` | `#0B0B0B` | `#EDEDED` | `#F2EEE6` | `#000000` |
| `surface` | `#111111` | `#F7F7F7` | `#FAF7F1` | `#000000` |
| `key` | `#1A1A1A` | `#FFFFFF` | `#FFFDF8` | `#000000` |
| `keyPressed` | `#2C2C2C` | `#DCDCDC` | `#E8E1D5` | `#333333` |
| `keyText` | `#F2F2F2` | `#0B0B0B` | `#1B1916` | `#FFFFFF` |
| `specialKey` | `#141414` | `#E3E3E3` | `#EDE6DA` | `#000000` |
| `specialKeyText` | `#E0E0E0` | `#3D3D3D` | `#514A3F` | `#FFFFFF` |
| `border` | `#2A2A2A` | `#D2D2D2` | `#DED5C6` | `#FFFFFF` |
| `mutedText` | `#9E9E9E` | `#626262` | `#6E6557` | `#CCCCCC` |

### 2.2 Acentos

| Nombre | Hex | Uso recomendado |
| --- | --- | --- |
| Rojo Nothing | `#D71921` | Acento de marca por defecto |
| Mono | `#EDEDED` | Máximo contraste, cero color |
| Grafito | `#8A8A8A` | Discreto |
| Ámbar | `#FFB000` | Señal cálida |
| Menta | `#7CE7B2` | Señal fría |

El acento se aplica a: tecla Enter, borde de tecla pulsada, texto de valor en
sliders, pills seleccionadas, micrófono activo, shift activo y el punto activo
del `DotGlyph`.

### 2.3 Reglas

- No introduzcas colores literales en pantallas: usa `nullboardColors()` o
  `LocalNullboardColors`.
- El texto sobre acento elige negro o blanco según la luminancia del acento.
- Los estados nunca dependen solo del color (ver §7).

## 3. Tipografía

| Token | Fuente | Tamaño | Uso |
| --- | --- | --- | --- |
| Tecla | Fuente elegida (Mono por defecto) | 20 sp (14–28) | Caracteres |
| Tecla especial | Fuente elegida | 17 sp | Símbolos, borrar, enter |
| Chip | Fuente elegida | 13 sp | Sugerencias, variantes, historial |
| Etiqueta de sección | Sistema | 11 sp · tracking 2 sp · MAYÚSCULAS | Cabeceras de ajustes |
| Fila de ajuste | Sistema | 15 sp | Títulos |
| Subtítulo | Sistema | 12 sp | Descripciones |
| Valor de slider | Sistema | 13 sp | Valor numérico en acento |

Familias disponibles: **Monoespaciada** (defecto, más Nothing), Sans, Serif y
Cursiva. Las fuentes personalizadas se añadirán en `assets/fonts` en una versión
posterior.

## 4. Forma y espaciado

- Escala de espacio: `2, 3, 4, 6, 8, 10, 12, 14, 16, 20, 26` dp.
- Radios: tecla **10 dp** (squircle), chip **6 dp**, pill **8 dp**, tarjeta
  **16 dp**, círculo para acentos y puntos.
- Formas de tecla: Squircle (10 dp), Redondeada (50 %), Cuadrada (4 dp).
- Altura de fila: 54 dp por defecto, configurable 40–72 dp.
- Espaciado horizontal entre teclas: 2 dp por defecto, configurable 0–6 dp.
- Barra superior: 42 dp.
- Padding de fila: 3 dp horizontal; tecla: espaciado configurado + 3 dp vertical.

## 5. Componentes

### 5.1 Tecla

| Estado | Fondo | Texto | Borde |
| --- | --- | --- | --- |
| Normal | `key` | `keyText` | sin borde (por defecto) |
| Pulsada | `keyPressed` | `keyText` | acento 1 dp |
| Especial | `specialKey` | `specialKeyText` | sin borde |
| Enter | acento | negro/blanco según luminancia | sin borde |
| Shift activo | especial | acento | sin borde |
| Micrófono escuchando | especial | acento | sin borde |

Etiquetas: letras en minúscula; con shift se muestran en MAYÚSCULA. Shift usa
`⇧` y `⇪` con caps lock. Espacio se dibuja como `· · ·`. El resto de teclas
especiales usan iconos vectoriales propios (`NbIcon`): carita, micrófono,
borrar, intro y flechas de mayúsculas.

### 5.2 Barra superior

Una sola altura para cinco modos:

1. **Sugerencias** (defecto): `DotGlyph` + chips + iconos vectoriales de lápiz
   (escritura), reloj (historial) y destello (IA). En modo incógnito el
   `DotGlyph` se sustituye por `⊘` en acento.
2. **Variantes**: caracteres alternativos de la tecla pulsada + `✕`.
3. **Historial**: chip «📋 Pegar» si hay portapapeles + entradas + `🗑` y `✕`.
4. **IA**: acciones de reescritura + `✕`.
5. **Mensaje / voz**: texto de estado o dictado parcial.

Chip: texto e icono sin fondo, radio 6 dp, padding 8×5 dp, texto 13 sp, una línea
con elipsis. Los iconos de la barra usan `keyText` al 85 % (acento cuando están
activos) para maximizar contraste sin ruido.

### 5.3 Selector de emojis

Pestañas desplazables (Recientes si hay + categorías), rejilla de 8 columnas con
celdas cuadradas de 22 sp, 190 dp de alto, y una fila inferior `ABC` · icono
borrar · `· · ·` · icono intro con pesos 1.3 / 1.2 / 3 / 1.4.

### 5.4 Ajustes

- Cabecera: `DotGlyph` de 5 puntos + wordmark `NULLBOARD` (22 sp, tracking 4 sp) +
  tagline de 12 sp.
- Tarjeta de activación: superficie, borde, radio 20 dp, título 16 sp, botones
  outline de 12 dp de radio.
- Vista previa: fila de teclas de muestra (normal, ñ, `?123`, espacio, enter) que
  refleja en vivo tema, acento, forma, fuente, bordes y espaciado.
- Grupo: `SectionHeader` (puntos + etiqueta) + tarjeta con filas separadas por
  líneas de 1 dp al 55 % de opacidad.
- Filas: `ToggleRow`, `SliderRow`, `ChoiceRow` (pills con scroll horizontal),
  `AccentRow` (círculos), `ActionRow` (con chevron `›`, destructivo en acento) e
  `InfoNote` (punto de acento + texto de 12 sp).

### 5.5 DotGlyph

Firma gráfica: fila de puntos del mismo tamaño; el índice activo se pinta con el
acento y el resto al 22 % de opacidad. Se usa en cabeceras, ajustes y barra de
sugerencias (3 puntos).

### 5.6 Pad de escritura a mano

- Lienzo de 150 dp con fondo `key`, borde de 1 dp y radio 14 dp; trazo de 3 dp
  con extremos redondeados, en `keyText` lo ya dibujado y en acento el trazo vivo.
- Fila de candidatos reconocidos (chips con borde de acento), `↶` para deshacer
  el último trazo y `✕` para borrar todo.
- Fila «Enseñar como…» con chips del silabario/alfabeto del idioma: al tocar uno se
  guarda la plantilla normalizada de ese carácter (una por etiqueta).
- Se abre y cierra con el icono `✍` de la barra superior, que se pinta en acento
  cuando está activo.

## 6. Anatomía del teclado

Ejemplo QWERTY español (pesos entre paréntesis):

```
fila 1   q w e r t y u i o p                       (1 cada una)
fila 2   a s d f g h j k l ñ                       (1 cada una)
fila 3   ⇧ z x c v b n m ⌫                         (⇧ 1 · ⌫ 1.2)
fila 4   ?123 ☺ 🎤 [ espacio ] , . ↵
         (1.3) (1) (1) (4) (1) (1) (1.4)
```

- La fila numérica opcional añade `1…0` encima.
- La página de símbolos 1 usa `?123` y `=<`; la 2 usa `?123` para volver.
- Las flechas `←` y `→` viven en la segunda página de símbolos.

### 6.1 Modos de teclado

| Modo | Comportamiento |
| --- | --- |
| Normal | Ancho completo del contenedor |
| Una mano · izq./der. | Ancho configurable (60–100 %), pegado al borde elegido |
| Flotante | Panel redondeado con asa de arrastre; ancho configurable y desplazamiento horizontal |
| Tableta · Automático | Centrado con ancho máximo de 840 dp en pantallas ≥ 600 dp |
| Tableta · Ancho completo | Usa todo el ancho, como en móvil |
| Tableta · Dividido | Filas de letras partidas en dos mitades con hueco central; la fila inferior queda entera |

El asa del teclado flotante es una píldora de 36×3 dp y solo mueve el panel en
horizontal, dentro de los límites de la pantalla.

### 6.2 Idiomas

| Idioma | Disposición | Notas |
| --- | --- | --- |
| Español | QWERTY ES (o la elegida) | Acentos á é í ó ú ü ñ |
| English | QWERTY | Sin variantes de acento |
| Français | La elegida (AZERTY recomendada) | à â ç é è ê ë î ï ô ù û ü ÿ œ |
| Italiano | QWERTY | à è é ì ò ù |
| 日本語 | Kana directo (5 filas) | Dakuten/handakuten y kana pequeños por pulsación larga; candidatos kanji en la barra superior |
| 中文 | QWERTY (pinyin) | Candidatos hanzi en la barra superior; sin tonos |
| 한국어 | Dubeolsik | Composición de hangul; shift da consonantes/vocales dobles |

El kana y el hangul sustituyen a las filas latinas; el resto de páginas (símbolos,
emojis) es común.

## 7. Estados e interacción

- **Pulsación**: la acción ocurre al presionar (no al soltar), para minimizar
  latencia; el estado `pressed` se pinta mientras el dedo está abajo.
- **Repetición**: borrar y flechas repiten a los 420 ms, cada 55 ms.
- **Pulsación larga**: ~500 ms sobre una letra abre sus variantes; sobre una
  entrada del historial la elimina.
- **Barra espaciadora**: un toque inserta espacio; arrastrar en horizontal mueve
  el cursor (un carácter cada 10 dp).
- **Borrar**: mantener ⌫ repite; arrastrar a la izquierda borra palabras
  completas (una cada 20 dp).
- **Deshacer autocorrección**: si pulsas ⌫ en los 5 s siguientes, se restaura la
  palabra original.
- **Doble espacio**: si el segundo espacio llega en < 350 ms, sustituye el
  espacio por «. ».
- **Autocorrección**: al separar una palabra desconocida se sustituye por el
  candidato a distancia de edición 1; nunca toca acrónimos, palabras conocidas ni
  campos sensibles.
- **Predicción**: tras un espacio, la barra propone la siguiente palabra según
  los pares del historial y bigramas integrados.
- **Deslizar**: la estela sigue el dedo con el acento al 55 % de opacidad, trazo
  redondeado de 5 dp; al soltar se inserta la mejor palabra y se borra el
  carácter inicial que ya se había escrito.
- **Shift**: ciclo ⇧ → ⇪ → apagado con toques sucesivos.
- **Historial**: el portapapeles se lee solo al abrir el panel.

## 8. Accesibilidad

- Contraste de texto objetivo AA; el tema Alto contraste es la válvula de escape.
- Objetivos táctiles: tecla mínima 40 dp de alto × ~100 dp de ancho; filas de
  ajuste de 44 dp+.
- El estado de shift no depende del color: cambia `⇧` por `⇪`.
- Soporte RTL en el manifiesto; los textos de la app son cortos y escalables.
- La app de ajustes usa `sp` y respeta el escalado del sistema.

## 9. Movimiento

v0.2 prioriza fluidez sobre animación: no hay transiciones ornamentales. El
feedback es sonoro y háptico, y los cambios de tema se aplican al instante. Las
animaciones se añadirán cuando exista un perfil de rendimiento medido.

## 10. Hacer / No hacer

| Hacer | No hacer |
| --- | --- |
| Usar el acento para señalar una acción | Pintar media interfaz de rojo |
| Bordes de 1 dp y superficies planas | Sombras, desenfoques o degradados |
| Texto mono para la marca y el teclado | Mezclar cinco familias tipográficas |
| Espacio negativo generoso | Rellenar cada hueco con un icono |
| Mostrar `no instalado` cuando un motor falta | Fingir que una IA/whisper existe |
