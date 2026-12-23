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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.zephium.browser.data.FocusSession
import app.zephium.browser.data.SiteTimeEntry
import app.zephium.browser.ui.components.ZephiumCard
import app.zephium.browser.ui.components.ZephiumPillButton
import app.zephium.browser.ui.components.zephiumPressClickable
import app.zephium.browser.ui.components.zephiumStageIn
import app.zephium.browser.ui.theme.ZephiumTheme
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun TimeFocusScreen(
    siteTime: List<SiteTimeEntry>,
    focusSession: FocusSession,
    focusedMinutesToday: Long,
    focusGoalMinutes: Int,
    blockedSites: Set<String>,
    onStartFocus: (Int) -> Unit,
    onStopFocus: () -> Unit,
    onUpdateBlockedSites: (Set<String>) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = ZephiumTheme.colors
    var remainingSeconds by remember { mutableLongStateOf(focusSession.remainingSeconds()) }
    var newDomain by remember { mutableStateOf("") }

    LaunchedEffect(focusSession.isActive, focusSession.endsAtMillis) {
        while (focusSession.isActive) {
            remainingSeconds = focusSession.remainingSeconds()
            delay(500L)
        }
    }

    val totalSecondsToday = siteTime.sumOf { it.seconds }
    val maxDomainSeconds = siteTime.maxOfOrNull { it.seconds }?.coerceAtLeast(1L) ?: 1L
    val goalProgress = if (focusGoalMinutes > 0) {
        (focusedMinutesToday.toFloat() / focusGoalMinutes.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas)
            .zephiumStageIn(key = "time_focus")
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text("Time & Focus", style = MaterialTheme.typography.titleLarge, color = colors.text)
                Text("Counted strictly on this device", style = MaterialTheme.typography.labelSmall, color = colors.muted)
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

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Focus timer card
            item {
                ZephiumCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = if (focusSession.isActive) "Focus round active" else "Start a focus round",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.muted,
                        )
                        Text(
                            text = if (focusSession.isActive) {
                                String.format(Locale.getDefault(), "%02d:%02d", remainingSeconds / 60, remainingSeconds % 60)
                            } else {
                                "${focusedMinutesToday}m / ${focusGoalMinutes}m"
                            },
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontSize = 42.sp,
                                fontFeatureSettings = "tnum",
                            ),
                            color = colors.text,
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(CircleShape)
                                .background(colors.fillStrong),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(goalProgress)
                                    .height(5.dp)
                                    .clip(CircleShape)
                                    .background(colors.accent),
                            )
                        }
                        if (focusSession.isActive) {
                            ZephiumPillButton(
                                text = "End round",
                                primary = false,
                                onClick = onStopFocus,
                            )
                        } else {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(25, 45, 60).forEach { mins ->
                                    ZephiumPillButton(
                                        text = "${mins}m",
                                        primary = mins == 25,
                                        onClick = { onStartFocus(mins) },
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Today's web time
            item {
                ZephiumCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("Web time today", style = MaterialTheme.typography.titleMedium, color = colors.text)
                            Text(formatDuration(totalSecondsToday), style = MaterialTheme.typography.labelLarge, color = colors.accent)
                        }
                        if (siteTime.isEmpty()) {
                            Text("Browse a few pages to see your breakdown.", style = MaterialTheme.typography.bodyMedium, color = colors.muted)
                        } else {
                            siteTime.take(8).forEach { entry ->
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(entry.domain, style = MaterialTheme.typography.bodyMedium, color = colors.text)
                                        Text(formatDuration(entry.seconds), style = MaterialTheme.typography.labelSmall, color = colors.muted)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(4.dp)
                                            .clip(CircleShape)
                                            .background(colors.fill),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth((entry.seconds.toFloat() / maxDomainSeconds).coerceIn(0.04f, 1f))
                                                .height(4.dp)
                                                .clip(CircleShape)
                                                .background(colors.accent.copy(alpha = 0.85f)),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Distracting sites paused during focus
            item {
                ZephiumCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text("Sites paused during focus", style = MaterialTheme.typography.titleMedium, color = colors.text)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(colors.fill)
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(modifier = Modifier.weight(1f)) {
                                if (newDomain.isEmpty()) {
                                    Text("Add domain (e.g. youtube.com)", style = MaterialTheme.typography.bodyMedium, color = colors.faint)
                                }
                                BasicTextField(
                                    value = newDomain,
                                    onValueChange = { newDomain = it },
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = colors.text),
                                    cursorBrush = SolidColor(colors.accent),
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                            Icon(
                                Icons.Rounded.Add,
                                contentDescription = "Add",
                                tint = colors.accent,
                                modifier = Modifier
                                    .size(20.dp)
                                    .zephiumPressClickable {
                                        val clean = newDomain.trim().lowercase(Locale.ROOT).removePrefix("https://").removePrefix("http://").removePrefix("www.").substringBefore("/")
                                        if (clean.contains(".")) {
                                            onUpdateBlockedSites(blockedSites + clean)
                                            newDomain = ""
                                        }
                                    },
                            )
                        }
                        blockedSites.sorted().forEach { site ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(site, style = MaterialTheme.typography.bodyMedium, color = colors.labelSecondary)
                                Icon(
                                    Icons.Rounded.Close,
                                    contentDescription = "Remove",
                                    tint = colors.faint,
                                    modifier = Modifier
                                        .size(16.dp)
                                        .zephiumPressClickable { onUpdateBlockedSites(blockedSites - site) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatDuration(seconds: Long): String {
    val hours = seconds / 3600
    val mins = (seconds % 3600) / 60
    return if (hours > 0) "${hours}h ${mins}m" else "${mins}m"
}
