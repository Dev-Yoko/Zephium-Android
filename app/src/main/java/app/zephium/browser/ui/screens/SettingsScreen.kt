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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import app.zephium.browser.BuildConfig
import app.zephium.browser.data.AiProvider
import app.zephium.browser.data.AppSettings
import app.zephium.browser.data.ClockFormat
import app.zephium.browser.data.SearchEngine
import app.zephium.browser.data.SearchPolicy
import app.zephium.browser.data.ThemeMode
import app.zephium.browser.data.ThemePresets
import app.zephium.browser.data.ToolbarPosition
import app.zephium.browser.ui.components.ZephiumCard
import app.zephium.browser.ui.components.ZephiumHairline
import app.zephium.browser.ui.components.ZephiumPillButton
import app.zephium.browser.ui.components.ZephiumSegmentedControl
import app.zephium.browser.ui.components.zephiumPressClickable
import app.zephium.browser.ui.components.zephiumStageIn
import app.zephium.browser.ui.theme.ZephiumTheme

@Composable
fun SettingsScreen(
    settings: AppSettings,
    readApiKey: (AiProvider) -> String,
    onSaveApiKey: (AiProvider, String) -> Unit,
    onUpdateSettings: ((AppSettings) -> AppSettings) -> Unit,
    onClearBrowsingData: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = ZephiumTheme.colors
    var apiKeyDraft by remember(settings.aiProvider) { mutableStateOf(readApiKey(settings.aiProvider)) }
    var keySavedNotice by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas)
            .zephiumStageIn(key = "settings")
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("Settings", style = MaterialTheme.typography.titleLarge, color = colors.text)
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
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Appearance
            item {
                SettingsSection("Appearance") {
                    Text("Theme mode", style = MaterialTheme.typography.labelLarge, color = colors.muted)
                    Spacer(Modifier.height(6.dp))
                    ZephiumSegmentedControl(
                        options = ThemeMode.entries.map { it.label },
                        selectedIndex = ThemeMode.entries.indexOf(settings.themeMode),
                        onSelect = { idx ->
                            onUpdateSettings { it.copy(themeMode = ThemeMode.entries[idx]) }
                        },
                    )
                    Spacer(Modifier.height(14.dp))
                    Text("Zephium palette (13 desktop presets)", style = MaterialTheme.typography.labelLarge, color = colors.muted)
                    Spacer(Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(ThemePresets.all, key = { it.id }) { preset ->
                            val active = preset.id == settings.themePresetId
                            val bg = Color(if (colors.isDark) preset.dark.bg else preset.light.bg)
                            val acc = Color(if (colors.isDark) preset.dark.accent else preset.light.accent)
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.zephiumPressClickable {
                                    onUpdateSettings { it.copy(themePresetId = preset.id) }
                                },
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(bg)
                                        .border(
                                            width = if (active) 2.5.dp else 0.7.dp,
                                            color = if (active) acc else colors.borderStrong,
                                            shape = CircleShape,
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(acc),
                                    ) {
                                        if (active) {
                                            Icon(
                                                Icons.Rounded.Check,
                                                contentDescription = null,
                                                tint = bg,
                                                modifier = Modifier.size(12.dp).align(Alignment.Center),
                                            )
                                        }
                                    }
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(preset.name, style = MaterialTheme.typography.labelSmall, color = if (active) colors.text else colors.muted)
                            }
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Text("Address bar position", style = MaterialTheme.typography.labelLarge, color = colors.muted)
                    Spacer(Modifier.height(6.dp))
                    ZephiumSegmentedControl(
                        options = ToolbarPosition.entries.map { it.label },
                        selectedIndex = ToolbarPosition.entries.indexOf(settings.toolbarPosition),
                        onSelect = { idx ->
                            onUpdateSettings { it.copy(toolbarPosition = ToolbarPosition.entries[idx]) }
                        },
                    )
                    Spacer(Modifier.height(8.dp))
                    ToggleRow("Reduce motion", "Collapse animations to a single frame", settings.reduceMotion) { checked ->
                        onUpdateSettings { it.copy(reduceMotion = checked) }
                    }
                    ToggleRow("Dark mode for web pages", "Apply algorithmic darkening where supported", settings.forceDarkWebPages) { checked ->
                        onUpdateSettings { it.copy(forceDarkWebPages = checked) }
                    }
                }
            }

            // New Tab customization
            item {
                SettingsSection("Sky new tab") {
                    OutlinedTextField(
                        value = settings.displayName,
                        onValueChange = { v -> onUpdateSettings { it.copy(displayName = v) } },
                        singleLine = true,
                        label = { Text("First name for greeting") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(8.dp))
                    ZephiumSegmentedControl(
                        options = ClockFormat.entries.map { it.label },
                        selectedIndex = ClockFormat.entries.indexOf(settings.newTabClockFormat),
                        onSelect = { idx ->
                            onUpdateSettings { it.copy(newTabClockFormat = ClockFormat.entries[idx]) }
                        },
                    )
                    ToggleRow("Show wordmark", null, settings.showNewTabWordmark) { c -> onUpdateSettings { it.copy(showNewTabWordmark = c) } }
                    ToggleRow("Show clock & date", null, settings.showNewTabClock) { c -> onUpdateSettings { it.copy(showNewTabClock = c) } }
                    ToggleRow("Show greeting", null, settings.showNewTabGreeting) { c -> onUpdateSettings { it.copy(showNewTabGreeting = c) } }
                    ToggleRow("Include my name", null, settings.showNewTabName) { c -> onUpdateSettings { it.copy(showNewTabName = c) } }
                    ToggleRow("Trackers blocked figure", null, settings.showNewTabTrackers) { c -> onUpdateSettings { it.copy(showNewTabTrackers = c) } }
                    ToggleRow("Focus progress figure", null, settings.showNewTabFocus) { c -> onUpdateSettings { it.copy(showNewTabFocus = c) } }
                    ToggleRow("Tasks due figure", null, settings.showNewTabTasks) { c -> onUpdateSettings { it.copy(showNewTabTasks = c) } }
                }
            }

            // Search
            item {
                SettingsSection("Search") {
                    SearchEngine.entries.forEach { engine ->
                        val active = settings.searchEngine == engine
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .zephiumPressClickable { onUpdateSettings { it.copy(searchEngine = engine) } }
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column {
                                Text(engine.displayName, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium), color = colors.text)
                                engine.shortcut?.let {
                                    Text("Shortcut: $it", style = MaterialTheme.typography.labelSmall, color = colors.muted)
                                }
                            }
                            if (active) Icon(Icons.Rounded.Check, contentDescription = null, tint = colors.accent, modifier = Modifier.size(18.dp))
                        }
                        ZephiumHairline()
                    }
                    if (settings.searchEngine == SearchEngine.CUSTOM) {
                        Spacer(Modifier.height(8.dp))
                        val isValid = settings.customSearchTemplate.isBlank() || SearchPolicy.validTemplate(settings.customSearchTemplate)
                        OutlinedTextField(
                            value = settings.customSearchTemplate,
                            onValueChange = { v -> onUpdateSettings { it.copy(customSearchTemplate = v) } },
                            singleLine = true,
                            isError = !isValid,
                            label = { Text("HTTPS template with {searchTerms}") },
                            supportingText = {
                                if (!isValid) Text("Must be https:// with one {searchTerms} in query")
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            // Privacy & Shield
            item {
                SettingsSection("Privacy & Shield") {
                    ToggleRow("Ad & tracker blocker", "EasyList, EasyPrivacy & uBlock lists", settings.blockerEnabled) { c ->
                        onUpdateSettings { it.copy(blockerEnabled = c) }
                    }
                    ToggleRow("Block third-party cookies", null, settings.blockThirdPartyCookies) { c ->
                        onUpdateSettings { it.copy(blockThirdPartyCookies = c) }
                    }
                    ToggleRow("Send Do Not Track / GPC", null, settings.doNotTrack) { c ->
                        onUpdateSettings { it.copy(doNotTrack = c) }
                    }
                    ToggleRow("JavaScript", "Disable for strict static reading", settings.javascriptEnabled) { c ->
                        onUpdateSettings { it.copy(javascriptEnabled = c) }
                    }
                    Spacer(Modifier.height(8.dp))
                    ZephiumPillButton(
                        text = "Clear history, cookies & cache",
                        onClick = onClearBrowsingData,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            // Ask Zephium AI (BYOK)
            item {
                SettingsSection("Ask Zephium AI (BYOK)") {
                    Text(
                        "API keys are encrypted in Android Keystore and excluded from cloud backups.",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.muted,
                    )
                    Spacer(Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(AiProvider.entries) { provider ->
                            val active = provider == settings.aiProvider
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (active) colors.lit else colors.fill)
                                    .zephiumPressClickable {
                                        onUpdateSettings {
                                            it.copy(
                                                aiProvider = provider,
                                                aiModel = provider.defaultModel,
                                                aiBaseUrl = provider.defaultBaseUrl,
                                            )
                                        }
                                        apiKeyDraft = readApiKey(provider)
                                        keySavedNotice = false
                                    }
                                    .padding(horizontal = 12.dp, vertical = 7.dp),
                            ) {
                                Text(
                                    provider.displayName,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (active) colors.onLit else colors.labelSecondary,
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = settings.aiModel,
                        onValueChange = { v -> onUpdateSettings { it.copy(aiModel = v) } },
                        singleLine = true,
                        label = { Text("Model") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = settings.aiBaseUrl,
                        onValueChange = { v -> onUpdateSettings { it.copy(aiBaseUrl = v) } },
                        singleLine = true,
                        label = { Text("API base URL") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = apiKeyDraft,
                        onValueChange = {
                            apiKeyDraft = it
                            keySavedNotice = false
                        },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        label = { Text(if (settings.aiProvider.requiresKey) "API Key" else "API Key (optional)") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(8.dp))
                    ZephiumPillButton(
                        text = if (keySavedNotice) "Saved securely" else "Save API key",
                        primary = true,
                        onClick = {
                            onSaveApiKey(settings.aiProvider, apiKeyDraft)
                            keySavedNotice = true
                        },
                    )
                }
            }

            // Built-in productivity
            item {
                SettingsSection("Built-in tools") {
                    ToggleRow("Tasks", null, settings.enableTasks) { c -> onUpdateSettings { it.copy(enableTasks = c) } }
                    ToggleRow("Notes", null, settings.enableNotes) { c -> onUpdateSettings { it.copy(enableNotes = c) } }
                    ToggleRow("Time & Focus", null, settings.enableTime) { c -> onUpdateSettings { it.copy(enableTime = c) } }
                }
            }

            // About & Licenses
            item {
                SettingsSection("About Zephium Android") {
                    Text(
                        "Version ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = colors.text,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Open-source under MPL-2.0. Bundled blocker lists include EasyList & EasyPrivacy (CC-BY-SA-3.0) and uBlock Origin uAssets (GPL-3.0-only). Zero first-party telemetry.",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.muted,
                    )
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun SettingsSection(
    title: String,
    content: @Composable () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = ZephiumTheme.colors.muted,
            modifier = Modifier.padding(start = 4.dp),
        )
        ZephiumCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                content()
            }
        }
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String?,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val colors = ZephiumTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, color = colors.text)
            if (!subtitle.isNullOrBlank()) {
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = colors.muted)
            }
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
