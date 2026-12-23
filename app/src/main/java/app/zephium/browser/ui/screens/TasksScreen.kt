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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.zephium.browser.data.SearchPolicy
import app.zephium.browser.data.TaskItem
import app.zephium.browser.data.TaskPriority
import app.zephium.browser.ui.components.ZephiumHairline
import app.zephium.browser.ui.components.zephiumPressClickable
import app.zephium.browser.ui.components.zephiumStageIn
import app.zephium.browser.ui.theme.ZephiumTheme
import java.time.LocalDate

@Composable
fun TasksScreen(
    tasks: List<TaskItem>,
    activePageUrl: String?,
    activePageTitle: String?,
    onAddTask: (raw: String, linkPage: Boolean) -> Unit,
    onToggleDone: (String) -> Unit,
    onDeleteTask: (String) -> Unit,
    onOpenUrl: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = ZephiumTheme.colors
    var input by remember { mutableStateOf("") }
    var linkCurrentPage by remember { mutableStateOf(!activePageUrl.isNullOrBlank()) }

    val todayIso = remember { LocalDate.now().toString() }
    val tomorrowIso = remember { LocalDate.now().plusDays(1).toString() }

    val todayTasks = tasks.filter { !it.isDone && it.dueDateIso == todayIso }
    val tomorrowTasks = tasks.filter { !it.isDone && it.dueDateIso == tomorrowIso }
    val upcomingTasks = tasks.filter { !it.isDone && it.dueDateIso != todayIso && it.dueDateIso != tomorrowIso }
    val completedTasks = tasks.filter { it.isDone }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas)
            .imePadding()
            .zephiumStageIn(key = "tasks")
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text("Tasks", style = MaterialTheme.typography.titleLarge, color = colors.text)
                Text(
                    "${tasks.count { !it.isDone }} open · natural dates & priority",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.muted,
                )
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

        Spacer(Modifier.height(14.dp))

        // Quick natural-language add bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(colors.raised)
                .border(0.7.dp, colors.borderStrong, RoundedCornerShape(16.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(modifier = Modifier.weight(1f)) {
                if (input.isEmpty()) {
                    Text(
                        text = "e.g. Call Anna tomorrow at 3 !high",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.faint,
                    )
                }
                BasicTextField(
                    value = input,
                    onValueChange = { input = it },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = colors.text),
                    cursorBrush = SolidColor(colors.accent),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            if (input.isNotBlank()) {
                                onAddTask(input, linkCurrentPage)
                                input = ""
                            }
                        },
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (!activePageUrl.isNullOrBlank()) {
                Icon(
                    Icons.Rounded.Link,
                    contentDescription = "Link current page",
                    tint = if (linkCurrentPage) colors.accent else colors.faint,
                    modifier = Modifier
                        .size(20.dp)
                        .zephiumPressClickable { linkCurrentPage = !linkCurrentPage },
                )
            }
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(if (input.isNotBlank()) colors.lit else colors.fill)
                    .zephiumPressClickable(enabled = input.isNotBlank()) {
                        onAddTask(input, linkCurrentPage)
                        input = ""
                    },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Rounded.Add,
                    contentDescription = "Add task",
                    tint = if (input.isNotBlank()) colors.onLit else colors.faint,
                    modifier = Modifier.size(18.dp),
                )
            }
        }

        if (!activePageUrl.isNullOrBlank() && linkCurrentPage) {
            Text(
                text = "Linked to: ${activePageTitle?.ifBlank { SearchPolicy.displayHost(activePageUrl) } ?: activePageUrl}",
                style = MaterialTheme.typography.labelSmall,
                color = colors.accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 6.dp, start = 4.dp),
            )
        }

        Spacer(Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            if (tasks.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "No tasks yet. Write one the way you would say it.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.muted,
                        )
                    }
                }
            }

            if (todayTasks.isNotEmpty()) {
                item { TaskSectionLabel("Today") }
                items(todayTasks, key = { it.id }) { task ->
                    TaskRow(task, onToggleDone, onDeleteTask, onOpenUrl)
                }
            }
            if (tomorrowTasks.isNotEmpty()) {
                item { TaskSectionLabel("Tomorrow") }
                items(tomorrowTasks, key = { it.id }) { task ->
                    TaskRow(task, onToggleDone, onDeleteTask, onOpenUrl)
                }
            }
            if (upcomingTasks.isNotEmpty()) {
                item { TaskSectionLabel("Upcoming & Inbox") }
                items(upcomingTasks, key = { it.id }) { task ->
                    TaskRow(task, onToggleDone, onDeleteTask, onOpenUrl)
                }
            }
            if (completedTasks.isNotEmpty()) {
                item { TaskSectionLabel("Completed") }
                items(completedTasks, key = { it.id }) { task ->
                    TaskRow(task, onToggleDone, onDeleteTask, onOpenUrl)
                }
            }
        }
    }
}

@Composable
private fun TaskSectionLabel(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelMedium,
        color = ZephiumTheme.colors.faint,
        modifier = Modifier.padding(top = 12.dp, bottom = 4.dp, start = 4.dp),
    )
}

@Composable
private fun TaskRow(
    task: TaskItem,
    onToggleDone: (String) -> Unit,
    onDeleteTask: (String) -> Unit,
    onOpenUrl: (String) -> Unit,
) {
    val colors = ZephiumTheme.colors
    val priorityColor = when (task.priority) {
        TaskPriority.HIGH -> colors.danger
        TaskPriority.MEDIUM -> colors.warning
        TaskPriority.LOW -> colors.info
        TaskPriority.NONE -> colors.borderStrong
    }

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(if (task.isDone) colors.lit else colors.fill)
                    .border(1.5.dp, if (task.isDone) colors.lit else priorityColor, CircleShape)
                    .zephiumPressClickable { onToggleDone(task.id) },
                contentAlignment = Alignment.Center,
            ) {
                if (task.isDone) {
                    Icon(Icons.Rounded.Check, contentDescription = null, tint = colors.onLit, modifier = Modifier.size(14.dp))
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Medium,
                        textDecoration = if (task.isDone) TextDecoration.LineThrough else TextDecoration.None,
                    ),
                    color = if (task.isDone) colors.faint else colors.text,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val meta = listOfNotNull(task.dueDateIso, task.dueTimeLabel).joinToString(" · ")
                    if (meta.isNotBlank()) {
                        Text(meta, style = MaterialTheme.typography.labelSmall, color = colors.muted)
                    }
                    if (!task.linkedUrl.isNullOrBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            modifier = Modifier.zephiumPressClickable { onOpenUrl(task.linkedUrl) },
                        ) {
                            Icon(Icons.Rounded.Link, contentDescription = null, tint = colors.accent, modifier = Modifier.size(12.dp))
                            Text(
                                text = SearchPolicy.displayHost(task.linkedUrl),
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.accent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
            Icon(
                Icons.Rounded.DeleteOutline,
                contentDescription = "Delete",
                tint = colors.faint,
                modifier = Modifier
                    .size(18.dp)
                    .zephiumPressClickable { onDeleteTask(task.id) },
            )
        }
        ZephiumHairline(modifier = Modifier.padding(start = 38.dp))
    }
}
