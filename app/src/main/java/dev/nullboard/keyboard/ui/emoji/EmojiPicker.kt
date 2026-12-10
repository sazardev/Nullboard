package dev.nullboard.keyboard.ui.emoji

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.nullboard.keyboard.ui.components.NbIcon
import dev.nullboard.keyboard.ui.components.NbIconView
import dev.nullboard.keyboard.ui.localization.LocalAppStrings
import dev.nullboard.keyboard.ui.theme.NullboardColors

@Composable
fun EmojiPicker(
    colors: NullboardColors,
    fontFamily: FontFamily,
    recents: List<String>,
    suggested: List<String> = emptyList(),
    onEmoji: (String) -> Unit,
    onDelete: () -> Unit,
    onLetters: () -> Unit,
    onSpace: () -> Unit,
    onEnter: () -> Unit,
    onMedia: () -> Unit = {},
) {
    // Select by category name: Recents/Suggested appear and disappear, which
    // would silently shift a numeric index to a different category.
    var selectedName by remember { mutableStateOf<String?>(null) }
    val categories = remember(recents, suggested) {
        buildList {
            if (suggested.isNotEmpty()) add(EmojiCategory("Sugeridos", suggested))
            if (recents.isNotEmpty()) add(EmojiCategory("Recientes", recents))
            addAll(EmojiData.categories)
        }
    }
    val index = categories.indexOfFirst { it.name == selectedName }
        .takeIf { it >= 0 } ?: 0

    Column(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            categories.forEachIndexed { itemIndex, category ->
                val selected = itemIndex == index
                val selectedText = if (colors.accent.luminance() > 0.5f) Color.Black else Color.White
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .then(
                            if (selected) Modifier.background(colors.accent) else Modifier,
                        )
                        .clickable { selectedName = category.name }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = LocalAppStrings.current.emojiCategory(category.name),
                        color = if (selected) selectedText else colors.mutedText,
                        fontFamily = fontFamily,
                        fontSize = 11.sp,
                    )
                }
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(colors.accent)
                    .clickable { onMedia() }
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            ) {
                val onAccent = if (colors.accent.luminance() > 0.5f) Color.Black else Color.White
                Text(
                    text = "GIF ▣",
                    color = onAccent,
                    fontFamily = fontFamily,
                    fontSize = 11.sp,
                )
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(8),
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
                .padding(horizontal = 6.dp),
        ) {
            items(categories[index].emojis) { emoji ->
                Box(
                    modifier = Modifier
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onEmoji(emoji) },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(emoji, fontSize = 22.sp)
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .padding(horizontal = 3.dp, vertical = 2.dp),
        ) {
            EmojiControl("ABC", 1.3f, colors, fontFamily, onLetters)
            EmojiControl(null, 1.2f, colors, fontFamily, onDelete, icon = NbIcon.Backspace)
            EmojiControl("· · ·", 3f, colors, fontFamily, onSpace)
            EmojiControl(null, 1.4f, colors, fontFamily, onEnter, icon = NbIcon.Enter)
        }
    }
}

@Composable
private fun RowScope.EmojiControl(
    label: String?,
    weight: Float,
    colors: NullboardColors,
    fontFamily: FontFamily,
    onClick: () -> Unit,
    icon: NbIcon? = null,
) {
    Box(
        modifier = Modifier
            .weight(weight)
            .fillMaxHeight()
            .padding(horizontal = 2.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(colors.specialKey)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (icon != null) {
            NbIconView(icon, colors.specialKeyText, size = 18.dp)
        } else {
            Text(
                text = label.orEmpty(),
                color = colors.specialKeyText,
                fontFamily = fontFamily,
                fontSize = 13.sp,
            )
        }
    }
}
