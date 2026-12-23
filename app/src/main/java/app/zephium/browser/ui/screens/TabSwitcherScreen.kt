package app.zephium.browser.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.zephium.browser.data.BrowserTab
import app.zephium.browser.data.SearchPolicy
import app.zephium.browser.data.Space
import app.zephium.browser.data.SpaceTint
import app.zephium.browser.ui.components.ZephiumPillButton
import app.zephium.browser.ui.components.ZephiumSegmentedControl
import app.zephium.browser.ui.components.zephiumPressClickable
import app.zephium.browser.ui.components.zephiumStageIn
import app.zephium.browser.ui.theme.ZephiumTheme

@Composable
fun TabSwitcherScreen(
    tabs: List<BrowserTab>,
    activeTabId: String,
    spaces: List<Space>,
    activeSpaceId: String,
    hasRecentlyClosed: Boolean,
    onSelectSpace: (String) -> Unit,
    onAddSpace: (String, SpaceTint) -> Unit,
    onSelectTab: (String) -> Unit,
    onCloseTab: (String) -> Unit,
    onTogglePin: (String) -> Unit,
    onDuplicateTab: (String) -> Unit,
    onNewTab: (Boolean) -> Unit,
    onCloseAll: (Boolean) -> Unit,
    onReopenClosed: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = ZephiumTheme.colors
    var modeIndex by remember { mutableIntStateOf(if (tabs.firstOrNull { it.id == activeTabId }?.isPrivate == true) 1 else 0) }
    val showPrivate = modeIndex == 1
    var showCreateSpace by remember { mutableStateOf(false) }

    val filteredTabs = remember(tabs, showPrivate, activeSpaceId) {
        tabs.filter { tab ->
            if (showPrivate) tab.isPrivate else (!tab.isPrivate && tab.spaceId == activeSpaceId)
        }.sortedWith(compareByDescending<BrowserTab> { it.isPinned }.thenByDescending { it.lastActiveAt })
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas)
            .zephiumStageIn(key = "tab_switcher")
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = if (showPrivate) "Private tabs" else "Tabs & Spaces",
                style = MaterialTheme.typography.titleLarge,
                color = colors.text,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!showPrivate && hasRecentlyClosed) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(colors.fill)
                            .zephiumPressClickable(onClick = onReopenClosed),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.Restore, contentDescription = "Reopen closed tab", tint = colors.text, modifier = Modifier.size(18.dp))
                    }
                }
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(colors.fill)
                        .zephiumPressClickable { onCloseAll(showPrivate) },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.DeleteSweep, contentDescription = "Close all", tint = colors.danger, modifier = Modifier.size(18.dp))
                }
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(colors.fill)
                        .zephiumPressClickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Done", tint = colors.text, modifier = Modifier.size(18.dp))
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        ZephiumSegmentedControl(
            options = listOf("Spaces", "Private"),
            selectedIndex = modeIndex,
            onSelect = { modeIndex = it },
        )

        if (!showPrivate) {
            Spacer(Modifier.height(12.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items(spaces, key = { it.id }) { space ->
                    val active = space.id == activeSpaceId
                    val tintColor = Color(if (colors.isDark) space.tint.darkAccent else space.tint.lightAccent)
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (active) colors.fillActive else colors.fill)
                            .border(
                                width = if (active) 1.dp else 0.5.dp,
                                color = if (active) tintColor else colors.border,
                                shape = CircleShape,
                            )
                            .zephiumPressClickable { onSelectSpace(space.id) }
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(tintColor),
                        )
                        Text(
                            text = space.name,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                            ),
                            color = if (active) colors.text else colors.muted,
                        )
                    }
                }
                item {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(colors.fill)
                            .border(0.5.dp, colors.border, CircleShape)
                            .zephiumPressClickable { showCreateSpace = true }
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "New space", tint = colors.muted, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 16.dp),
            modifier = Modifier.weight(1f),
        ) {
            items(filteredTabs, key = { it.id }) { tab ->
                TabCard(
                    tab = tab,
                    isActive = tab.id == activeTabId,
                    onClick = { onSelectTab(tab.id) },
                    onClose = { onCloseTab(tab.id) },
                    onTogglePin = { onTogglePin(tab.id) },
                    onDuplicate = { onDuplicateTab(tab.id) },
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            ZephiumPillButton(
                text = if (showPrivate) "New private tab" else "New tab",
                primary = true,
                onClick = { onNewTab(showPrivate) },
                modifier = Modifier.weight(1f),
            )
            ZephiumPillButton(
                text = "Done",
                onClick = onDismiss,
            )
        }
    }

    if (showCreateSpace) {
        var name by remember { mutableStateOf("") }
        var selectedTint by remember { mutableStateOf(SpaceTint.SAGE) }
        AlertDialog(
            onDismissRequest = { showCreateSpace = false },
            containerColor = colors.surface,
            title = { Text("New Space", color = colors.text) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        singleLine = true,
                        label = { Text("Space name") },
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(SpaceTint.entries) { tint ->
                            val c = Color(if (colors.isDark) tint.darkAccent else tint.lightAccent)
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(c)
                                    .border(
                                        width = if (selectedTint == tint) 2.5.dp else 0.dp,
                                        color = colors.text,
                                        shape = CircleShape,
                                    )
                                    .zephiumPressClickable { selectedTint = tint },
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onAddSpace(name.ifBlank { "Space" }, selectedTint)
                        showCreateSpace = false
                    },
                ) { Text("Create", color = colors.accent) }
            },
            dismissButton = {
                TextButton(onClick = { showCreateSpace = false }) {
                    Text("Cancel", color = colors.muted)
                }
            },
        )
    }
}

@Composable
private fun TabCard(
    tab: BrowserTab,
    isActive: Boolean,
    onClick: () -> Unit,
    onClose: () -> Unit,
    onTogglePin: () -> Unit,
    onDuplicate: () -> Unit,
) {
    val colors = ZephiumTheme.colors
    val host = if (tab.isNewTab) "Sky new tab" else SearchPolicy.displayHost(tab.url).ifBlank { tab.url }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(148.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(if (isActive) colors.raised else colors.surface)
            .border(
                width = if (isActive) 1.5.dp else 0.5.dp,
                color = if (isActive) colors.accent else colors.border,
                shape = RoundedCornerShape(18.dp),
            )
            .zephiumPressClickable(onClick = onClick)
            .padding(12.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier.weight(1f),
            ) {
                if (tab.isPrivate) {
                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = colors.accent, modifier = Modifier.size(13.dp))
                } else if (tab.isPinned) {
                    Icon(Icons.Rounded.PushPin, contentDescription = null, tint = colors.accent, modifier = Modifier.size(13.dp))
                } else if (tab.isSleeping) {
                    Icon(Icons.Rounded.Bedtime, contentDescription = null, tint = colors.faint, modifier = Modifier.size(13.dp))
                }
                Text(
                    text = host,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(colors.fill)
                    .zephiumPressClickable(onClick = onClose),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.Close, contentDescription = "Close tab", tint = colors.muted, modifier = Modifier.size(14.dp))
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = tab.title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = colors.text,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (tab.blockedCount > 0) {
                Text(
                    text = "${tab.blockedCount} blocked",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.success,
                )
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                Icons.Rounded.PushPin,
                contentDescription = "Pin tab",
                tint = if (tab.isPinned) colors.accent else colors.faint,
                modifier = Modifier
                    .size(16.dp)
                    .zephiumPressClickable(onClick = onTogglePin),
            )
            Spacer(Modifier.width(4.dp))
            Icon(
                Icons.Rounded.ContentCopy,
                contentDescription = "Duplicate tab",
                tint = colors.faint,
                modifier = Modifier
                    .size(16.dp)
                    .zephiumPressClickable(onClick = onDuplicate),
            )
        }
    }
}
