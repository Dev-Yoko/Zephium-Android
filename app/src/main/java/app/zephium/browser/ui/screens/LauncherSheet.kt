package app.zephium.browser.ui.screens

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tab
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.zephium.browser.data.Bookmark
import app.zephium.browser.data.BrowserTab
import app.zephium.browser.data.HistoryEntry
import app.zephium.browser.data.NoteItem
import app.zephium.browser.data.SearchEngine
import app.zephium.browser.data.SearchPolicy
import app.zephium.browser.data.SearchScope
import app.zephium.browser.ui.components.ZephiumHairline
import app.zephium.browser.ui.components.zephiumPressClickable
import app.zephium.browser.ui.components.zephiumStageIn
import app.zephium.browser.ui.theme.ZephiumTheme

private data class LauncherCommand(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val action: () -> Unit,
)

/**
 * Mobile counterpart of Zephium desktop's `⌘⇧Space` Command Launcher.
 * Supports `!g`, `!d`, `!b`, `!br` search shortcuts, `@tabs`, `@history`,
 * `@notes`, `>` command scope prefixes, and one-tap "Add as task".
 */
@Composable
fun LauncherSheet(
    initialQuery: String,
    defaultEngine: SearchEngine,
    tabs: List<BrowserTab>,
    bookmarks: List<Bookmark>,
    history: List<HistoryEntry>,
    notes: List<NoteItem>,
    onNavigate: (String) -> Unit,
    onSelectTab: (String) -> Unit,
    onNewTab: (Boolean) -> Unit,
    onOpenAsk: () -> Unit,
    onOpenTasks: () -> Unit,
    onOpenNotes: () -> Unit,
    onOpenShield: () -> Unit,
    onStartFocus: () -> Unit,
    onOpenSettings: () -> Unit,
    onCreateTask: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = ZephiumTheme.colors
    var query by remember { mutableStateOf(initialQuery) }
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    val (scope, needle) = remember(query) { SearchPolicy.scopedQuery(query) }
    val qLower = needle.lowercase()

    val commands = remember {
        listOf(
            LauncherCommand("New tab", "Open the Sky new tab", Icons.Rounded.Add) { onNewTab(false) },
            LauncherCommand("New private tab", "No history, cookies, or traces", Icons.Rounded.Lock) { onNewTab(true) },
            LauncherCommand("Ask Zephium", "Summarize or ask about this page", Icons.Rounded.AutoAwesome, onOpenAsk),
            LauncherCommand("Start 25m Focus round", "Pause distracting sites", Icons.Rounded.Schedule, onStartFocus),
            LauncherCommand("Open Shield", "Ad & tracker blocking stats", Icons.Rounded.Shield, onOpenShield),
            LauncherCommand("Open Tasks", "Today, upcoming & linked pages", Icons.Rounded.CheckCircleOutline, onOpenTasks),
            LauncherCommand("Open Notes", "Markdown notes beside browsing", Icons.Rounded.Description, onOpenNotes),
            LauncherCommand("Settings", "Themes, search, privacy & AI", Icons.Rounded.Settings, onOpenSettings),
        )
    }

    val matchingTabs = remember(tabs, qLower, scope) {
        if (scope != SearchScope.ALL && scope != SearchScope.TABS) emptyList()
        else tabs.filter {
            qLower.isEmpty() || it.title.lowercase().contains(qLower) || it.url.lowercase().contains(qLower)
        }.take(if (scope == SearchScope.TABS) 15 else 3)
    }
    val matchingBookmarks = remember(bookmarks, qLower, scope) {
        if (scope != SearchScope.ALL) emptyList()
        else bookmarks.filter {
            qLower.isNotEmpty() && (it.title.lowercase().contains(qLower) || it.url.lowercase().contains(qLower))
        }.take(4)
    }
    val matchingHistory = remember(history, qLower, scope) {
        if (scope != SearchScope.ALL && scope != SearchScope.HISTORY) emptyList()
        else history.filter {
            qLower.isEmpty() || it.title.lowercase().contains(qLower) || it.url.lowercase().contains(qLower)
        }.take(if (scope == SearchScope.HISTORY) 20 else 4)
    }
    val matchingNotes = remember(notes, qLower, scope) {
        if (scope != SearchScope.ALL && scope != SearchScope.NOTES) emptyList()
        else notes.filter {
            qLower.isEmpty() || it.title.lowercase().contains(qLower) || it.content.lowercase().contains(qLower)
        }.take(if (scope == SearchScope.NOTES) 15 else 2)
    }
    val matchingCommands = remember(commands, qLower, scope) {
        if (scope != SearchScope.ALL && scope != SearchScope.COMMANDS) emptyList()
        else commands.filter {
            qLower.isEmpty() || it.title.lowercase().contains(qLower) || it.subtitle.lowercase().contains(qLower)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas)
            .imePadding()
            .zephiumStageIn(key = "launcher")
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        // Search input row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(colors.raised)
                .border(0.8.dp, colors.borderStrong, RoundedCornerShape(18.dp))
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(Icons.Rounded.Search, contentDescription = null, tint = colors.muted, modifier = Modifier.size(20.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text(
                        text = "Search, URL, !g, @tabs, >command…",
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.faint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.text),
                    cursorBrush = SolidColor(colors.accent),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                    keyboardActions = KeyboardActions(
                        onGo = {
                            if (scope == SearchScope.ALL && query.isNotBlank()) {
                                onNavigate(query)
                            }
                        },
                    ),
                    modifier = Modifier.fillMaxWidth().focusRequester(focusRequester),
                )
            }
            if (query.isNotEmpty()) {
                Icon(
                    Icons.Rounded.Close,
                    contentDescription = "Clear",
                    tint = colors.muted,
                    modifier = Modifier
                        .size(20.dp)
                        .zephiumPressClickable { query = "" },
                )
            }
            Text(
                text = "Cancel",
                style = MaterialTheme.typography.labelLarge,
                color = colors.accent,
                modifier = Modifier.zephiumPressClickable(onClick = onDismiss),
            )
        }

        Spacer(Modifier.height(10.dp))

        // Quick scope & engine chips
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            val chips = listOf("!g ", "!d ", "!b ", "!br ", "@tabs ", "@history ", "@notes ", "> ")
            items(chips) { token ->
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(colors.fill)
                        .border(0.5.dp, colors.border, CircleShape)
                        .zephiumPressClickable { query = token }
                        .padding(horizontal = 11.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = token.trim(),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.labelSecondary,
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (scope == SearchScope.ALL && query.isNotBlank()) {
                item {
                    val isUrl = SearchPolicy.looksLikeUrl(query)
                    LauncherRow(
                        icon = if (isUrl) Icons.Rounded.Language else Icons.Rounded.Search,
                        title = query.trim(),
                        subtitle = if (isUrl) "Open address" else "Search with ${SearchPolicy.engineShortcut(query)?.first?.displayName ?: defaultEngine.displayName}",
                        onClick = { onNavigate(query) },
                    )
                }
                item {
                    LauncherRow(
                        icon = Icons.Rounded.CheckCircleOutline,
                        title = "Add as Task: \"${query.trim()}\"",
                        subtitle = "Parses dates, times & priority automatically",
                        onClick = {
                            onCreateTask(query.trim())
                            onDismiss()
                        },
                    )
                }
            }

            if (matchingTabs.isNotEmpty()) {
                item { SectionHeader("Open tabs") }
                items(matchingTabs, key = { "tab_${it.id}" }) { tab ->
                    LauncherRow(
                        icon = Icons.Rounded.Tab,
                        title = tab.title,
                        subtitle = if (tab.isNewTab) "New tab" else SearchPolicy.displayHost(tab.url),
                        onClick = { onSelectTab(tab.id) },
                    )
                }
            }

            if (matchingBookmarks.isNotEmpty()) {
                item { SectionHeader("Bookmarks") }
                items(matchingBookmarks, key = { "bm_${it.id}" }) { bm ->
                    LauncherRow(
                        icon = Icons.Rounded.BookmarkBorder,
                        title = bm.title,
                        subtitle = SearchPolicy.displayHost(bm.url),
                        onClick = { onNavigate(bm.url) },
                    )
                }
            }

            if (matchingHistory.isNotEmpty()) {
                item { SectionHeader("History") }
                items(matchingHistory, key = { "hist_${it.id}" }) { entry ->
                    LauncherRow(
                        icon = Icons.Rounded.History,
                        title = entry.title,
                        subtitle = SearchPolicy.displayHost(entry.url),
                        onClick = { onNavigate(entry.url) },
                    )
                }
            }

            if (matchingNotes.isNotEmpty()) {
                item { SectionHeader("Notes") }
                items(matchingNotes, key = { "note_${it.id}" }) { note ->
                    LauncherRow(
                        icon = Icons.Rounded.Description,
                        title = note.title.ifBlank { "Untitled note" },
                        subtitle = note.content.replace("\n", " ").take(64),
                        onClick = onOpenNotes,
                    )
                }
            }

            if (matchingCommands.isNotEmpty()) {
                item { SectionHeader("Commands") }
                items(matchingCommands, key = { "cmd_${it.title}" }) { cmd ->
                    LauncherRow(
                        icon = cmd.icon,
                        title = cmd.title,
                        subtitle = cmd.subtitle,
                        onClick = cmd.action,
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelMedium,
        color = ZephiumTheme.colors.faint,
        modifier = Modifier.padding(start = 6.dp, top = 12.dp, bottom = 4.dp),
    )
}

@Composable
private fun LauncherRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    val colors = ZephiumTheme.colors
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .zephiumPressClickable(onClick = onClick)
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.fill),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = colors.labelSecondary, modifier = Modifier.size(18.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = colors.text,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (subtitle.isNotBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.muted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        ZephiumHairline(modifier = Modifier.padding(start = 56.dp))
    }
}
