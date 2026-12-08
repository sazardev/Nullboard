package dev.nullboard.keyboard.ui.handwriting

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.nullboard.keyboard.data.settings.InputLanguage
import dev.nullboard.keyboard.handwriting.InkPoint
import dev.nullboard.keyboard.handwriting.InkRecognizer
import dev.nullboard.keyboard.handwriting.InkStroke
import dev.nullboard.keyboard.handwriting.InkTemplate
import dev.nullboard.keyboard.language.PinyinDictionary
import dev.nullboard.keyboard.ui.components.NbIcon
import dev.nullboard.keyboard.ui.components.NbIconView
import dev.nullboard.keyboard.ui.theme.NullboardColors

/**
 * Drawing pad with offline template recognition. The candidate row inserts a
 * recognized character; the bottom row teaches the current drawing under a
 * label. There is no bundled ML model, so recognition starts once you teach it.
 */
@Composable
fun HandwritingPad(
    colors: NullboardColors,
    fontFamily: FontFamily,
    language: InputLanguage,
    templates: List<InkTemplate>,
    onInsert: (String) -> Unit,
    onLearn: (String, List<InkStroke>) -> Unit,
) {
    var strokes by remember { mutableStateOf<List<List<Offset>>>(emptyList()) }
    var current by remember { mutableStateOf<List<Offset>>(emptyList()) }

    val inkStrokes = strokes.map { path ->
        InkStroke(path.map { InkPoint(it.x, it.y) })
    }
    val candidates = remember(strokes, templates) {
        if (strokes.isEmpty()) emptyList() else InkRecognizer.recognize(templates, inkStrokes)
    }
    val palette = remember(language) { paletteFor(language) }

    Column(Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp)) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(colors.key)
                .border(1.dp, colors.border, RoundedCornerShape(12.dp))
                .pointerInput(Unit) {
                    awaitEachGesture {
                        val down = awaitFirstDown()
                        down.consume()
                        current = listOf(down.position)
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            if (change.positionChanged()) {
                                current = current + change.position
                                change.consume()
                            }
                            if (change.changedToUp()) break
                        }
                        if (current.size > 1) strokes = strokes + listOf(current)
                        current = emptyList()
                    }
                },
        ) {
            val strokeWidth = 3.dp.toPx()

            fun drawPath(path: List<Offset>, color: Color) {
                for (i in 1 until path.size) {
                    drawLine(
                        color = color,
                        start = path[i - 1],
                        end = path[i],
                        strokeWidth = strokeWidth,
                        cap = StrokeCap.Round,
                    )
                }
            }
            strokes.forEach { drawPath(it, colors.keyText) }
            drawPath(current, colors.accent)
        }

        Row(
            modifier = Modifier.fillMaxWidth().height(40.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (candidates.isEmpty()) {
                Text(
                    text = if (strokes.isEmpty()) {
                        "Dibuja un carácter"
                    } else {
                        "Sin coincidencias · enséñalo abajo"
                    },
                    color = colors.mutedText,
                    fontFamily = fontFamily,
                    fontSize = 12.sp,
                )
            } else {
                candidates.forEach { label ->
                    PadChip(label, colors, fontFamily, highlighted = true) {
                        onInsert(label)
                        strokes = emptyList()
                    }
                }
            }
            Spacer(Modifier.weight(1f))
            PadIcon(NbIcon.Undo, colors) {
                strokes = strokes.dropLast(1)
            }
            PadIcon(NbIcon.Close, colors) {
                strokes = emptyList()
                current = emptyList()
            }
        }

        Text(
            text = "Enseñar como…",
            color = colors.mutedText,
            fontFamily = fontFamily,
            fontSize = 11.sp,
            modifier = Modifier.padding(horizontal = 4.dp),
        )
        LazyRow(
            modifier = Modifier.fillMaxWidth().height(38.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            items(palette) { label ->
                PadChip(
                    label = label,
                    colors = colors,
                    fontFamily = fontFamily,
                    highlighted = false,
                    enabled = strokes.isNotEmpty(),
                ) {
                    onLearn(label, inkStrokes)
                    strokes = emptyList()
                }
            }
        }
    }
}

@Composable
private fun PadChip(
    label: String,
    colors: NullboardColors,
    fontFamily: FontFamily,
    highlighted: Boolean,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .border(
                width = 1.dp,
                color = when {
                    highlighted -> colors.accent
                    enabled -> colors.border
                    else -> colors.border.copy(alpha = 0.4f)
                },
                shape = RoundedCornerShape(9.dp),
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
    ) {
        Text(
            text = label,
            color = if (enabled) colors.keyText else colors.mutedText.copy(alpha = 0.5f),
            fontFamily = fontFamily,
            fontSize = 14.sp,
        )
    }
}

@Composable
private fun PadIcon(
    icon: NbIcon,
    colors: NullboardColors,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp),
    ) {
        NbIconView(icon, colors.mutedText, size = 16.dp)
    }
}

private fun paletteFor(language: InputLanguage): List<String> = when (language) {
    InputLanguage.Japanese ->
        "あいうえおかきくけこさしすせそたちつてとなにぬねのはひふへほまみむめもやゆよらりるれろわをんー".map { it.toString() }

    InputLanguage.Chinese -> PinyinDictionary.characters()

    InputLanguage.Korean ->
        "ㄱㄴㄷㄹㅁㅂㅅㅇㅈㅊㅋㅌㅍㅎㅏㅑㅓㅕㅗㅛㅜㅠㅡㅣ".map { it.toString() }

    InputLanguage.French ->
        (('a'..'z') + listOf('á', 'à', 'â', 'ç', 'é', 'è', 'ê', 'ë', 'î', 'ï', 'ô', 'ù', 'û', 'ü', 'ÿ', 'œ'))
            .map { it.toString() }

    InputLanguage.Italian ->
        (('a'..'z') + listOf('à', 'è', 'é', 'ì', 'ò', 'ù')).map { it.toString() }

    InputLanguage.Spanish ->
        (('a'..'z') + listOf('á', 'é', 'í', 'ó', 'ú', 'ñ', 'ü')).map { it.toString() }

    InputLanguage.English -> ('a'..'z').map { it.toString() }
}
