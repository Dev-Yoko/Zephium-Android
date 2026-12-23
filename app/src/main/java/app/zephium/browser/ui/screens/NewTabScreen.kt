package app.zephium.browser.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.text.format.DateFormat
import app.zephium.browser.R
import app.zephium.browser.data.AppSettings
import app.zephium.browser.data.BlockerStats
import app.zephium.browser.data.Bookmark
import app.zephium.browser.data.ClockFormat
import app.zephium.browser.data.FocusSession
import app.zephium.browser.data.SearchPolicy
import app.zephium.browser.ui.components.ZephiumWordmark
import app.zephium.browser.ui.components.zephiumPressClickable
import app.zephium.browser.ui.components.zephiumRise
import app.zephium.browser.ui.components.zephiumRiseAfter
import app.zephium.browser.ui.components.zephiumSettle
import app.zephium.browser.ui.theme.ZephiumMotion
import app.zephium.browser.ui.theme.ZephiumTheme
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun NewTabScreen(
    isPrivate: Boolean,
    settings: AppSettings,
    blockerStats: BlockerStats,
    keptSites: List<Bookmark>,
    focusSession: FocusSession,
    focusedMinutesToday: Long,
    tasksDueCount: Int,
    onOpenLauncher: () -> Unit,
    onOpenUrl: (String) -> Unit,
    onOpenShield: () -> Unit,
    onOpenTime: () -> Unit,
    onOpenTasks: () -> Unit,
    onOpenAsk: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = ZephiumTheme.colors
    val context = LocalContext.current
    var now by remember { mutableStateOf(LocalDateTime.now()) }

    LaunchedEffect(Unit) {
        while (true) {
            now = LocalDateTime.now()
            delay(15_000L)
        }
    }

    val use24Hour = when (settings.newTabClockFormat) {
        ClockFormat.HOUR_24 -> true
        ClockFormat.HOUR_12 -> false
        ClockFormat.SYSTEM -> DateFormat.is24HourFormat(context)
    }
    val timeText = remember(now, use24Hour) {
        val pattern = if (use24Hour) "HH:mm" else "h:mm"
        now.format(DateTimeFormatter.ofPattern(pattern, Locale.getDefault()))
    }
    val dateText = remember(now) {
        now.format(DateTimeFormatter.ofPattern("EEEE, MMMM d", Locale.getDefault()))
    }
    val greeting = remember(now.hour, settings.displayName, settings.showNewTabName, isPrivate) {
        val base = SearchPolicy.greetingForHour(now.hour)
        val firstName = settings.displayName.trim().substringBefore(" ")
        if (!isPrivate && settings.showNewTabName && firstName.isNotEmpty()) "$base, $firstName" else base
    }

    val skyRes = if (colors.isDark || isPrivate) R.drawable.sky_night else R.drawable.sky_day
    val skyScrim = if (colors.isDark || isPrivate) {
        Brush.verticalGradient(
            listOf(
                Color(0x660A1020),
                Color(0x330A1020),
                Color(0x990A1020),
            ),
        )
    } else {
        Brush.verticalGradient(
            listOf(
                Color(0x220E2448),
                Color(0x140E2448),
                Color(0x55122854),
            ),
        )
    }

    val focusShare = if (settings.focusGoalMinutes > 0) {
        (focusedMinutesToday.toFloat() / settings.focusGoalMinutes.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(if (isPrivate) Color(0xFF15131B) else colors.skyPaper)
            .zephiumSettle(key = if (isPrivate) "private" else "sky"),
    ) {
        if (!isPrivate) {
            Image(
                painter = painterResource(id = skyRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(skyScrim),
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF211B2E), Color(0xFF14111A)),
                        ),
                    ),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Top bar: private badge + Ask + Settings
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (isPrivate) {
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.12f))
                            .border(0.5.dp, Color.White.copy(alpha = 0.2f), CircleShape)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = "Private",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                        )
                    }
                } else {
                    Spacer(Modifier.width(1.dp))
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f))
                            .border(0.5.dp, Color.White.copy(alpha = 0.24f), CircleShape)
                            .zephiumPressClickable(onClick = onOpenAsk),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = "Ask Zephium",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f))
                            .border(0.5.dp, Color.White.copy(alpha = 0.24f), CircleShape)
                            .zephiumPressClickable(onClick = onOpenSettings),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "Customize New Tab",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }

            Spacer(Modifier.weight(0.55f))

            // Wordmark rising out of blur (exact Zephium desktop choreography)
            if (settings.showNewTabWordmark) {
                ZephiumWordmark(
                    color = Color.White.copy(alpha = 0.94f),
                    modifier = Modifier
                        .fillMaxWidth(0.68f)
                        .zephiumRise(key = if (isPrivate) "priv_mark" else "sky_mark"),
                )
                Spacer(Modifier.height(14.dp))
            }

            // Clock & Greeting rising a beat behind the wordmark
            if (!isPrivate && settings.showNewTabClock) {
                Text(
                    text = timeText,
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontSize = 46.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = (-1.4).sp,
                        fontFeatureSettings = "tnum",
                    ),
                    color = Color.White,
                    modifier = Modifier.zephiumRiseAfter(key = "clock"),
                )
                Text(
                    text = dateText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.80f),
                    modifier = Modifier.zephiumRiseAfter(key = "date", delayMs = ZephiumMotion.RISE_AFTER_DELAY_MS + 30),
                )
                Spacer(Modifier.height(6.dp))
            }

            if (isPrivate) {
                Text(
                    text = "Private browsing keeps nothing",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White.copy(alpha = 0.88f),
                    modifier = Modifier.zephiumRiseAfter(key = "priv_copy"),
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Tabs, history, and cookies clear when you close this tab.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.58f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.zephiumRiseAfter(key = "priv_sub"),
                )
            } else if (settings.showNewTabGreeting) {
                Text(
                    text = greeting,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
                    color = Color.White.copy(alpha = 0.90f),
                    modifier = Modifier.zephiumRiseAfter(key = "greeting"),
                )
            }

            Spacer(Modifier.height(22.dp))

            // Sky search notch
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xB8101628))
                    .border(0.7.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(20.dp))
                    .zephiumPressClickable(onClick = onOpenLauncher)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .zephiumRiseAfter(key = "search_notch", delayMs = 160),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.72f),
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = "Search with ${settings.searchEngine.displayName} or enter URL",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.72f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(Modifier.height(20.dp))

            // Kept sites grid (normal mode)
            if (!isPrivate && keptSites.isNotEmpty()) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(vertical = 4.dp),
                    userScrollEnabled = false,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp)
                        .zephiumRiseAfter(key = "kept_sites", delayMs = 200),
                ) {
                    items(keptSites.take(8), key = { it.id }) { site ->
                        KeptSiteTile(
                            title = site.title,
                            onClick = { onOpenUrl(site.url) },
                        )
                    }
                }
            }

            Spacer(Modifier.weight(1f))

            // Bottom day figures (matching Zephium desktop NewTab foot)
            if (!isPrivate) {
                val showAnyFigure = settings.showNewTabTrackers || settings.showNewTabFocus || settings.showNewTabTasks
                if (showAnyFigure) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .zephiumRiseAfter(key = "figures", delayMs = 240),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (settings.showNewTabTrackers) {
                            DayFigureCard(
                                icon = {
                                    Icon(
                                        Icons.Rounded.Shield,
                                        contentDescription = null,
                                        tint = Color(0xFF7FCAA1),
                                        modifier = Modifier.size(16.dp),
                                    )
                                },
                                value = blockerStats.todayBlocked.toString(),
                                label = "Blocked",
                                onClick = onOpenShield,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        if (settings.showNewTabFocus && settings.enableTime) {
                            val focusText = if (focusSession.isActive) {
                                val rem = focusSession.remainingSeconds()
                                String.format(Locale.getDefault(), "%d:%02d", rem / 60, rem % 60)
                            } else {
                                "${focusedMinutesToday}m"
                            }
                            DayFigureCard(
                                icon = {
                                    Icon(
                                        Icons.Rounded.Schedule,
                                        contentDescription = null,
                                        tint = Color(0xFF7FB3F5),
                                        modifier = Modifier.size(16.dp),
                                    )
                                },
                                value = focusText,
                                label = if (focusSession.isActive) "Focusing" else "Focus",
                                progress = focusShare,
                                onClick = onOpenTime,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        if (settings.showNewTabTasks && settings.enableTasks) {
                            DayFigureCard(
                                icon = {
                                    Icon(
                                        Icons.Rounded.CheckCircleOutline,
                                        contentDescription = null,
                                        tint = Color(0xFFE9B872),
                                        modifier = Modifier.size(16.dp),
                                    )
                                },
                                value = tasksDueCount.toString(),
                                label = "Tasks",
                                onClick = onOpenTasks,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KeptSiteTile(
    title: String,
    onClick: () -> Unit,
) {
    val initial = title.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "Z"
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.zephiumPressClickable(onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xA6101628))
                .border(0.6.dp, Color.White.copy(alpha = 0.20f), RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = initial,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                color = Color.White,
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.90f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun DayFigureCard(
    icon: @Composable () -> Unit,
    value: String,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    progress: Float? = null,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xAD0C1224))
            .border(0.6.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(16.dp))
            .zephiumPressClickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            icon()
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontFeatureSettings = "tnum",
                ),
                color = Color.White,
                maxLines = 1,
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.65f),
            maxLines = 1,
        )
        if (progress != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.18f)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress.coerceIn(0f, 1f))
                        .height(3.dp)
                        .clip(CircleShape)
                        .background(Color.White),
                )
            }
        }
    }
}
