package app.zephium.browser.ui.screens

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.zephium.browser.data.Bookmark
import app.zephium.browser.data.DownloadRecord
import app.zephium.browser.data.HistoryEntry
import app.zephium.browser.data.SearchPolicy
import app.zephium.browser.ui.components.ZephiumHairline
import app.zephium.browser.ui.components.ZephiumPillButton
import app.zephium.browser.ui.components.ZephiumSegmentedControl
import app.zephium.browser.ui.components.zephiumPressClickable
import app.zephium.browser.ui.components.zephiumStageIn
import app.zephium.browser.ui.theme.ZephiumTheme

@Composable
fun LibraryScreen(
    initialTab: Int,
    bookmarks: List<Bookmark>,
    history: List<HistoryEntry>,
    downloads: List<DownloadRecord>,
    onOpenUrl: (String) -> Unit,
    onDeleteBookmark: (String) -> Unit,
    onDeleteHistory: (String) -> Unit,
    onClearHistory: () -> Unit,
    onDeleteDownload: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = ZephiumTheme.colors
    val context = LocalContext.current
    var tabIndex by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 2)) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas)
            .zephiumStageIn(key = "library")
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("Library", style = MaterialTheme.typography.titleLarge, color = colors.text)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (tabIndex == 1 && history.isNotEmpty()) {
                    ZephiumPillButton(text = "Clear", onClick = onClearHistory)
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

        ZephiumSegmentedControl(
            options = listOf("Bookmarks", "History", "Downloads"),
            selectedIndex = tabIndex,
            onSelect = { tabIndex = it },
        )

        Spacer(Modifier.height(12.dp))

        LazyColumn(modifier = Modifier.weight(1f)) {
            when (tabIndex) {
                0 -> {
                    if (bookmarks.isEmpty()) {
                        item { EmptyLibraryHint("No bookmarks saved yet.") }
                    } else {
                        items(bookmarks, key = { it.id }) { bm ->
                            LibraryRow(
                                icon = { Icon(Icons.Rounded.Bookmark, contentDescription = null, tint = colors.accent, modifier = Modifier.size(18.dp)) },
                                title = bm.title,
                                subtitle = SearchPolicy.displayHost(bm.url),
                                onClick = { onOpenUrl(bm.url) },
                                onDelete = { onDeleteBookmark(bm.id) },
                            )
                        }
                    }
                }
                1 -> {
                    if (history.isEmpty()) {
                        item { EmptyLibraryHint("Your browsing history is empty.") }
                    } else {
                        items(history, key = { it.id }) { entry ->
                            LibraryRow(
                                icon = { Icon(Icons.Rounded.History, contentDescription = null, tint = colors.labelSecondary, modifier = Modifier.size(18.dp)) },
                                title = entry.title,
                                subtitle = SearchPolicy.displayHost(entry.url),
                                onClick = { onOpenUrl(entry.url) },
                                onDelete = { onDeleteHistory(entry.id) },
                            )
                        }
                    }
                }
                else -> {
                    if (downloads.isEmpty()) {
                        item { EmptyLibraryHint("No downloads yet.") }
                    } else {
                        items(downloads, key = { it.id }) { dl ->
                            LibraryRow(
                                icon = { Icon(Icons.Rounded.Download, contentDescription = null, tint = colors.info, modifier = Modifier.size(18.dp)) },
                                title = dl.fileName,
                                subtitle = "${dl.status} · ${SearchPolicy.displayHost(dl.url)}",
                                onClick = {
                                    runCatching {
                                        val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
                                        val uri = dm.getUriForDownloadedFile(dl.systemDownloadId)
                                        if (uri != null) {
                                            val view = Intent(Intent.ACTION_VIEW).apply {
                                                setDataAndType(uri, dl.mimeType)
                                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                            }
                                            context.startActivity(view)
                                        } else {
                                            context.startActivity(Intent(DownloadManager.ACTION_VIEW_DOWNLOADS))
                                        }
                                    }
                                },
                                onDelete = { onDeleteDownload(dl.id) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyLibraryHint(text: String) {
    Box(
        modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = MaterialTheme.typography.bodyMedium, color = ZephiumTheme.colors.muted)
    }
}

@Composable
private fun LibraryRow(
    icon: @Composable () -> Unit,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    onDelete: () -> Unit,
) {
    val colors = ZephiumTheme.colors
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .zephiumPressClickable(onClick = onClick)
                .padding(horizontal = 6.dp, vertical = 11.dp),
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
                icon()
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = colors.text,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                Icons.Rounded.DeleteOutline,
                contentDescription = "Remove",
                tint = colors.faint,
                modifier = Modifier
                    .size(18.dp)
                    .zephiumPressClickable(onClick = onDelete),
            )
        }
        ZephiumHairline(modifier = Modifier.padding(start = 52.dp))
    }
}
