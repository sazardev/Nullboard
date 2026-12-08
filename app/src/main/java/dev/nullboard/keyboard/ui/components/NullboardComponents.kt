package dev.nullboard.keyboard.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.nullboard.keyboard.data.settings.AccentColor
import dev.nullboard.keyboard.ui.theme.LocalNullboardColors
import dev.nullboard.keyboard.ui.theme.accentColor

/** Nothing-style dot row: the visual signature of the app. */
@Composable
fun DotGlyph(
    modifier: Modifier = Modifier,
    color: Color = LocalNullboardColors.current.accent,
    dots: Int = 5,
    active: Int = 2,
    dotSize: Dp = 4.dp,
    spacing: Dp = 3.dp,
) {
    val width = dotSize * dots.toFloat() + spacing * (dots - 1).toFloat()
    Canvas(modifier = modifier.height(dotSize).width(width)) {
        val radius = dotSize.toPx() / 2f
        val gap = spacing.toPx()
        val total = dots * dotSize.toPx() + (dots - 1) * gap
        var x = (size.width - total) / 2f + radius
        val y = size.height / 2f
        repeat(dots) { index ->
            drawCircle(
                color = if (index == active) color else color.copy(alpha = 0.22f),
                radius = radius,
                center = Offset(x, y),
            )
            x += dotSize.toPx() + gap
        }
    }
}

@Composable
fun SectionHeader(title: String, modifier: Modifier = Modifier) {
    val colors = LocalNullboardColors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 26.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DotGlyph(dots = 3, active = 0, dotSize = 3.dp, spacing = 2.dp, color = colors.accent)
        Spacer(Modifier.width(8.dp))
        Text(
            text = title.uppercase(),
            color = colors.mutedText,
            fontSize = 11.sp,
            letterSpacing = 2.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
fun SettingsGroup(
    title: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = LocalNullboardColors.current
    SectionHeader(title)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.surface, RoundedCornerShape(16.dp))
            .border(1.dp, colors.border, RoundedCornerShape(16.dp))
            .padding(vertical = 4.dp),
        content = content,
    )
}

@Composable
private fun RowDivider() {
    val colors = LocalNullboardColors.current
    Box(
        Modifier
            .padding(start = 16.dp)
            .fillMaxWidth()
            .height(1.dp)
            .background(colors.border.copy(alpha = 0.55f)),
    )
}

@Composable
fun ToggleRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    subtitle: String? = null,
    showDivider: Boolean = true,
) {
    val colors = LocalNullboardColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = colors.keyText, fontSize = 15.sp)
            if (subtitle != null) {
                Text(subtitle, color = colors.mutedText, fontSize = 12.sp, lineHeight = 16.sp)
            }
        }
        Spacer(Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = colors.background,
                checkedTrackColor = colors.accent,
                uncheckedThumbColor = colors.mutedText,
                uncheckedTrackColor = colors.key,
                uncheckedBorderColor = colors.border,
            ),
        )
    }
    if (showDivider) RowDivider()
}

@Composable
fun SliderRow(
    title: String,
    valueLabel: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    steps: Int = 0,
    showDivider: Boolean = true,
) {
    val colors = LocalNullboardColors.current
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(title, color = colors.keyText, fontSize = 15.sp, modifier = Modifier.weight(1f))
            Text(valueLabel, color = colors.accent, fontSize = 13.sp)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            steps = steps,
            colors = SliderDefaults.colors(
                thumbColor = colors.accent,
                activeTrackColor = colors.accent,
                inactiveTrackColor = colors.border,
            ),
        )
    }
    if (showDivider) RowDivider()
}

@Composable
fun ChoiceRow(
    title: String,
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    showDivider: Boolean = true,
) {
    val colors = LocalNullboardColors.current
    Column(Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
        Text(
            title,
            color = colors.keyText,
            fontSize = 15.sp,
            modifier = Modifier.padding(horizontal = 16.dp),
        )
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            options.forEachIndexed { index, option ->
                val selected = index == selectedIndex
                val selectedText = if (colors.accent.luminance() > 0.5f) Color.Black else Color.White
                Box(
                    modifier = Modifier
                        .background(
                            color = if (selected) colors.accent else Color.Transparent,
                            shape = RoundedCornerShape(8.dp),
                        )
                        .border(
                            width = 1.dp,
                            color = if (selected) colors.accent else Color.Transparent,
                            shape = RoundedCornerShape(8.dp),
                        )
                        .clickable { onSelect(index) }
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                ) {
                    Text(
                        text = option,
                        color = if (selected) selectedText else colors.keyText,
                        fontSize = 13.sp,
                    )
                }
            }
        }
    }
    if (showDivider) RowDivider()
}

@Composable
fun AccentRow(
    title: String,
    selected: AccentColor,
    onSelect: (AccentColor) -> Unit,
    showDivider: Boolean = true,
) {
    val colors = LocalNullboardColors.current
    Column(Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
        Text(
            title,
            color = colors.keyText,
            fontSize = 15.sp,
            modifier = Modifier.padding(horizontal = 16.dp),
        )
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            AccentColor.entries.forEach { accent ->
                val isSelected = accent == selected
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .background(accentColor(accent), CircleShape)
                        .then(
                            if (isSelected) {
                                Modifier.border(2.dp, colors.keyText, CircleShape)
                            } else {
                                Modifier
                            },
                        )
                        .clickable { onSelect(accent) },
                )
            }
        }
    }
    if (showDivider) RowDivider()
}

@Composable
fun ActionRow(
    title: String,
    onClick: () -> Unit,
    subtitle: String? = null,
    destructive: Boolean = false,
    showDivider: Boolean = true,
) {
    val colors = LocalNullboardColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                color = if (destructive) colors.accent else colors.keyText,
                fontSize = 15.sp,
            )
            if (subtitle != null) {
                Text(subtitle, color = colors.mutedText, fontSize = 12.sp, lineHeight = 16.sp)
            }
        }
        NbIconView(NbIcon.ChevronRight, colors.mutedText, size = 16.dp)
    }
    if (showDivider) RowDivider()
}

@Composable
fun InfoNote(text: String) {
    val colors = LocalNullboardColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Box(
            Modifier
                .padding(top = 4.dp)
                .size(6.dp)
                .background(colors.accent, CircleShape),
        )
        Spacer(Modifier.width(10.dp))
        Text(text, color = colors.mutedText, fontSize = 12.sp, lineHeight = 17.sp)
    }
}
