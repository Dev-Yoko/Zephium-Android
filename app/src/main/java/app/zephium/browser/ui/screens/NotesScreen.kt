package app.zephium.browser.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.zephium.browser.data.NoteItem
import app.zephium.browser.data.NoteTint
import app.zephium.browser.ui.components.ZephiumSegmentedControl
import app.zephium.browser.ui.components.zephiumPressClickable
import app.zephium.browser.ui.components.zephiumStageIn
import app.zephium.browser.ui.theme.ZephiumTheme

@Composable
fun NotesScreen(
    notes: List<NoteItem>,
    onUpsertNote: (NoteItem) -> Unit,
    onDeleteNote: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = ZephiumTheme.colors
    var editingId by remember { mutableStateOf<String?>(null) }
    val activeNote = notes.firstOrNull { it.id == editingId }

    if (activeNote != null) {
        NoteEditorView(
            note = activeNote,
            onChange = onUpsertNote,
            onDelete = {
                onDeleteNote(activeNote.id)
                editingId = null
            },
            onBack = { editingId = null },
            modifier = modifier,
        )
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas)
            .zephiumStageIn(key = "notes_list")
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text("Notes", style = MaterialTheme.typography.titleLarge, color = colors.text)
                Text("${notes.size} Markdown notes on device", style = MaterialTheme.typography.labelSmall, color = colors.muted)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(colors.lit)
                        .zephiumPressClickable {
                            val fresh = NoteItem(title = "Untitled note", content = "")
                            onUpsertNote(fresh)
                            editingId = fresh.id
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "New note", tint = colors.onLit, modifier = Modifier.size(18.dp))
                }
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(colors.fill)
                        .zephiumPressClickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = colors.text, modifier = Modifier.size(18.dp))
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(notes, key = { it.id }) { note ->
                val bg = Color(if (colors.isDark) note.tint.darkColor else note.tint.lightColor)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(bg)
                        .border(0.5.dp, colors.border, RoundedCornerShape(16.dp))
                        .zephiumPressClickable { editingId = note.id }
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = note.title.ifBlank { "Untitled note" },
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.text,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = note.content.replace("\n", " ").ifBlank { "Empty note" },
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.muted,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun NoteEditorView(
    note: NoteItem,
    onChange: (NoteItem) -> Unit,
    onDelete: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = ZephiumTheme.colors
    val context = LocalContext.current
    var mode by remember { mutableIntStateOf(0) } // 0 = Edit, 1 = Preview
    val bg = Color(if (colors.isDark) note.tint.darkColor else note.tint.lightColor)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(bg)
            .imePadding()
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(colors.fill)
                    .zephiumPressClickable(onClick = onBack),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = colors.text, modifier = Modifier.size(18.dp))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(colors.fill)
                        .zephiumPressClickable {
                            val send = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, note.title)
                                putExtra(Intent.EXTRA_TEXT, "${note.title}\n\n${note.content}")
                            }
                            context.startActivity(Intent.createChooser(send, "Share note"))
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = "Share", tint = colors.text, modifier = Modifier.size(18.dp))
                }
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(colors.fill)
                        .zephiumPressClickable(onClick = onDelete),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = colors.danger, modifier = Modifier.size(18.dp))
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        ZephiumSegmentedControl(
            options = listOf("Edit", "Preview"),
            selectedIndex = mode,
            onSelect = { mode = it },
        )

        Spacer(Modifier.height(10.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(NoteTint.entries) { tint ->
                val swatch = Color(if (colors.isDark) tint.darkColor else tint.lightColor)
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(swatch)
                        .border(
                            width = if (note.tint == tint) 2.dp else 0.7.dp,
                            color = if (note.tint == tint) colors.accent else colors.borderStrong,
                            shape = CircleShape,
                        )
                        .zephiumPressClickable { onChange(note.copy(tint = tint)) },
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        if (mode == 0) {
            BasicTextField(
                value = note.title,
                onValueChange = { onChange(note.copy(title = it)) },
                singleLine = true,
                textStyle = MaterialTheme.typography.headlineMedium.copy(color = colors.text),
                cursorBrush = SolidColor(colors.accent),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(10.dp))
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                if (note.content.isEmpty()) {
                    Text(
                        text = "Write Markdown here…",
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.faint,
                    )
                }
                BasicTextField(
                    value = note.content,
                    onValueChange = { onChange(note.copy(content = it)) },
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        color = colors.labelSecondary,
                        fontFamily = FontFamily.Monospace,
                    ),
                    cursorBrush = SolidColor(colors.accent),
                    modifier = Modifier.fillMaxSize(),
                )
            }
        } else {
            Column(
                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(note.title.ifBlank { "Untitled note" }, style = MaterialTheme.typography.headlineMedium, color = colors.text)
                MarkdownPreview(note.content)
            }
        }
    }
}

@Composable
private fun MarkdownPreview(markdown: String) {
    val colors = ZephiumTheme.colors
    markdown.lines().forEach { rawLine ->
        val line = rawLine.trimEnd()
        when {
            line.startsWith("# ") -> Text(
                line.removePrefix("# "),
                style = MaterialTheme.typography.titleLarge,
                color = colors.text,
            )
            line.startsWith("## ") -> Text(
                line.removePrefix("## "),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = colors.text,
            )
            line.startsWith("> ") -> Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(colors.fill)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            ) {
                Text(line.removePrefix("> "), style = MaterialTheme.typography.bodyMedium, color = colors.labelSecondary)
            }
            line.startsWith("- ") || line.startsWith("* ") -> Text(
                "•  ${line.substring(2).replace("**", "")}",
                style = MaterialTheme.typography.bodyLarge,
                color = colors.labelSecondary,
            )
            line.isNotBlank() -> Text(
                line.replace("**", "").replace("`", ""),
                style = MaterialTheme.typography.bodyLarge,
                color = colors.labelSecondary,
            )
            else -> Spacer(Modifier.height(4.dp))
        }
    }
}
