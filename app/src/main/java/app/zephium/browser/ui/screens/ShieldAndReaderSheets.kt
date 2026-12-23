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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.zephium.browser.data.BlockerStats
import app.zephium.browser.data.ReaderArticle
import app.zephium.browser.ui.components.ZephiumCard
import app.zephium.browser.ui.components.ZephiumSegmentedControl
import app.zephium.browser.ui.components.zephiumPressClickable
import app.zephium.browser.ui.components.zephiumStageIn
import app.zephium.browser.ui.theme.ZephiumTheme

@Composable
fun ShieldScreen(
    stats: BlockerStats,
    blockerEnabled: Boolean,
    currentSiteHost: String,
    currentSiteBlockedCount: Int,
    currentSitePaused: Boolean,
    onToggleGlobalBlocker: (Boolean) -> Unit,
    onToggleCurrentSite: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = ZephiumTheme.colors

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas)
            .zephiumStageIn(key = "shield")
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    Icons.Rounded.Shield,
                    contentDescription = null,
                    tint = if (blockerEnabled && !currentSitePaused) colors.success else colors.muted,
                    modifier = Modifier.size(24.dp),
                )
                Text("Zephium Shield", style = MaterialTheme.typography.titleLarge, color = colors.text)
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
            item {
                ZephiumCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Native ad & tracker blocker", style = MaterialTheme.typography.titleMedium, color = colors.text)
                            Text(
                                if (stats.isReady) "${stats.listCount} bundled lists · ${stats.rulesLoaded} rules"
                                else "Loading EasyList, EasyPrivacy & uBlock…",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.muted,
                            )
                        }
                        Switch(checked = blockerEnabled, onCheckedChange = onToggleGlobalBlocker)
                    }
                }
            }

            if (currentSiteHost.isNotBlank()) {
                item {
                    ZephiumCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(currentSiteHost, style = MaterialTheme.typography.titleMedium, color = colors.text)
                                Text(
                                    if (currentSitePaused) "Protection paused on this site"
                                    else "$currentSiteBlockedCount requests blocked on this tab",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (currentSitePaused) colors.warning else colors.success,
                                )
                            }
                            Switch(checked = !currentSitePaused, onCheckedChange = { onToggleCurrentSite() })
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ZephiumCard(modifier = Modifier.weight(1f)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = stats.todayBlocked.toString(),
                                style = MaterialTheme.typography.headlineMedium,
                                color = colors.success,
                            )
                            Text("Blocked today", style = MaterialTheme.typography.labelSmall, color = colors.muted)
                        }
                    }
                    ZephiumCard(modifier = Modifier.weight(1f)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = stats.totalBlocked.toString(),
                                style = MaterialTheme.typography.headlineMedium,
                                color = colors.text,
                            )
                            Text("All time", style = MaterialTheme.typography.labelSmall, color = colors.muted)
                        }
                    }
                }
            }

            if (stats.topDomains.isNotEmpty()) {
                item {
                    ZephiumCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text("Top blocked hosts", style = MaterialTheme.typography.titleMedium, color = colors.text)
                            stats.topDomains.forEach { (domain, count) ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(domain, style = MaterialTheme.typography.bodyMedium, color = colors.labelSecondary)
                                    Text(count.toString(), style = MaterialTheme.typography.labelLarge, color = colors.success)
                                }
                            }
                        }
                    }
                }
            }

            item {
                ZephiumCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Filter list attribution", style = MaterialTheme.typography.labelLarge, color = colors.text)
                        Text(
                            "Ships unmodified EasyList & EasyPrivacy (CC BY-SA 3.0) and uBlock Origin uAssets filter lists (GPL-3.0-only). Full licenses are bundled in the app.",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.muted,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ReaderModeScreen(
    article: ReaderArticle,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var surfaceMode by remember { mutableIntStateOf(0) } // 0 = Dark, 1 = Sepia, 2 = Light
    var fontSizeSp by remember { mutableFloatStateOf(17f) }

    val (bg, fg, sub) = when (surfaceMode) {
        1 -> Triple(Color(0xFFF6EFE2), Color(0xFF2E261C), Color(0xFF6B5D4C))
        2 -> Triple(Color(0xFFF9F9FB), Color(0xFF1C1C1F), Color(0xFF5D5D66))
        else -> Triple(Color(0xFF1A1A1D), Color(0xFFF0F0F3), Color(0xFFA0A0AA))
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(bg)
            .zephiumStageIn(key = "reader")
            .padding(horizontal = 20.dp, vertical = 14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("Reader", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold), color = fg)
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(fg.copy(alpha = 0.08f))
                    .zephiumPressClickable(onClick = onDismiss),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.Close, contentDescription = "Close reader", tint = fg, modifier = Modifier.size(18.dp))
            }
        }

        Spacer(Modifier.height(10.dp))

        ZephiumSegmentedControl(
            options = listOf("Dark", "Sepia", "Light"),
            selectedIndex = surfaceMode,
            onSelect = { surfaceMode = it },
        )

        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("A", style = MaterialTheme.typography.labelMedium, color = sub)
            Slider(
                value = fontSizeSp,
                onValueChange = { fontSizeSp = it },
                valueRange = 14f..24f,
                modifier = Modifier.weight(1f),
            )
            Text("A", style = MaterialTheme.typography.titleLarge, color = fg)
        }

        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = article.siteName,
                style = MaterialTheme.typography.labelLarge,
                color = sub,
            )
            Text(
                text = article.title,
                style = MaterialTheme.typography.headlineMedium.copy(fontFamily = FontFamily.Serif),
                color = fg,
            )
            if (article.byline.isNotBlank()) {
                Text(text = article.byline, style = MaterialTheme.typography.labelMedium, color = sub)
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(0.8.dp)
                    .background(fg.copy(alpha = 0.12f)),
            )
            article.paragraphs.forEach { para ->
                Text(
                    text = para,
                    color = fg.copy(alpha = 0.92f),
                    fontSize = fontSizeSp.sp,
                    lineHeight = (fontSizeSp * 1.55f).sp,
                    fontFamily = FontFamily.Serif,
                )
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
