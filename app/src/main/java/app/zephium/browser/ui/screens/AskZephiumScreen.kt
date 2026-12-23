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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Settings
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.zephium.browser.data.AiMessage
import app.zephium.browser.data.AiProvider
import app.zephium.browser.data.SearchPolicy
import app.zephium.browser.ui.components.ZephiumCard
import app.zephium.browser.ui.components.ZephiumShimmerBar
import app.zephium.browser.ui.components.zephiumPressClickable
import app.zephium.browser.ui.components.zephiumStageIn
import app.zephium.browser.ui.theme.ZephiumTheme

@Composable
fun AskZephiumScreen(
    provider: AiProvider,
    model: String,
    activePageTitle: String?,
    activePageUrl: String?,
    messages: List<AiMessage>,
    isBusy: Boolean,
    onSend: (String) -> Unit,
    onClear: () -> Unit,
    onOpenSettings: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = ZephiumTheme.colors
    var prompt by remember { mutableStateOf("") }

    val quickPrompts = if (!activePageUrl.isNullOrBlank()) {
        listOf(
            "Summarize this page",
            "Key takeaways",
            "Explain simply",
            "Extract action items",
        )
    } else {
        listOf(
            "Plan my day",
            "Compare two laptops",
            "Explain quantum bits simply",
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas)
            .imePadding()
            .zephiumStageIn(key = "ask_zephium")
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
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(colors.accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = colors.accent, modifier = Modifier.size(18.dp))
                }
                Column {
                    Text("Ask Zephium", style = MaterialTheme.typography.titleLarge, color = colors.text)
                    Text(
                        "${provider.displayName} · $model",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.muted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (messages.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(colors.fill)
                            .zephiumPressClickable(onClick = onClear),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Clear", tint = colors.muted, modifier = Modifier.size(18.dp))
                    }
                }
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(colors.fill)
                        .zephiumPressClickable(onClick = onOpenSettings),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.Settings, contentDescription = "AI Settings", tint = colors.muted, modifier = Modifier.size(18.dp))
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

        if (!activePageUrl.isNullOrBlank()) {
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.surface)
                    .border(0.5.dp, colors.border, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "Reading",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.accent,
                )
                Text(
                    text = activePageTitle?.ifBlank { SearchPolicy.displayHost(activePageUrl) } ?: activePageUrl,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.labelSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (messages.isEmpty()) {
                item {
                    ZephiumCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = "Bring any model, stay private",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = colors.text,
                            )
                            Text(
                                text = "Connect OpenAI, Anthropic, Google Gemini, xAI, Mistral, DeepSeek, Groq, Cerebras, OpenRouter, or your local Ollama endpoint in Settings. Keys stay encrypted in Android Keystore.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.muted,
                            )
                        }
                    }
                }
            }

            items(messages, key = { it.id }) { msg ->
                val isUser = msg.role == "user"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(if (isUser) 0.84f else 0.94f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                when {
                                    msg.isError -> colors.danger.copy(alpha = 0.14f)
                                    isUser -> colors.accent.copy(alpha = 0.18f)
                                    else -> colors.surface
                                },
                            )
                            .border(
                                0.5.dp,
                                when {
                                    msg.isError -> colors.danger.copy(alpha = 0.4f)
                                    isUser -> colors.accent.copy(alpha = 0.3f)
                                    else -> colors.border
                                },
                                RoundedCornerShape(16.dp),
                            )
                            .padding(horizontal = 14.dp, vertical = 11.dp),
                    ) {
                        Text(
                            text = msg.content,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (msg.isError) colors.danger else colors.text,
                        )
                    }
                }
            }

            if (isBusy) {
                item {
                    ZephiumCard(modifier = Modifier.fillMaxWidth(0.85f)) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            ZephiumShimmerBar(height = 12.dp)
                            ZephiumShimmerBar(height = 12.dp, modifier = Modifier.fillMaxWidth(0.75f))
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(quickPrompts) { chip ->
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(colors.fill)
                        .border(0.5.dp, colors.border, CircleShape)
                        .zephiumPressClickable(enabled = !isBusy) { onSend(chip) }
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                ) {
                    Text(chip, style = MaterialTheme.typography.labelMedium, color = colors.labelSecondary)
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(colors.raised)
                .border(0.7.dp, colors.borderStrong, RoundedCornerShape(18.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(modifier = Modifier.weight(1f)) {
                if (prompt.isEmpty()) {
                    Text(
                        text = "Ask about this page or anything…",
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.faint,
                    )
                }
                BasicTextField(
                    value = prompt,
                    onValueChange = { prompt = it },
                    maxLines = 4,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.text),
                    cursorBrush = SolidColor(colors.accent),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(
                        onSend = {
                            if (prompt.isNotBlank() && !isBusy) {
                                onSend(prompt)
                                prompt = ""
                            }
                        },
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(if (prompt.isNotBlank() && !isBusy) colors.lit else colors.fill)
                    .zephiumPressClickable(enabled = prompt.isNotBlank() && !isBusy) {
                        onSend(prompt)
                        prompt = ""
                    },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Rounded.Send,
                    contentDescription = "Send",
                    tint = if (prompt.isNotBlank() && !isBusy) colors.onLit else colors.faint,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}
