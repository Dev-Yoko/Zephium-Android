package app.zephium.browser.ui.screens

import android.media.MediaPlayer
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.unit.dp
import app.zephium.browser.R
import app.zephium.browser.data.SearchEngine
import app.zephium.browser.data.ThemePresets
import app.zephium.browser.ui.components.ZephiumPillButton
import app.zephium.browser.ui.components.ZephiumWordmark
import app.zephium.browser.ui.components.zephiumPressClickable
import app.zephium.browser.ui.components.zephiumRise
import app.zephium.browser.ui.components.zephiumRiseAfter

@Composable
fun OnboardingScreen(
    onFinish: (displayName: String, engine: SearchEngine, themePresetId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var selectedEngine by remember { mutableStateOf(SearchEngine.DUCKDUCKGO) }
    var selectedPreset by remember { mutableStateOf("zephium") }

    // Play Zephium's bundled intro chime once on welcome (optional)
    LaunchedEffect(Unit) {
        runCatching {
            val mp = MediaPlayer.create(context, R.raw.intro)
            mp?.setOnCompletionListener { it.release() }
            mp?.start()
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.sky_night),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0x880A1020), Color(0xBB0D111C)),
                    ),
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 48.dp),
            ) {
                ZephiumWordmark(
                    color = Color.White,
                    modifier = Modifier
                        .fillMaxWidth(0.74f)
                        .zephiumRise(key = "onboard_mark"),
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "Calm, fast, private browsing.\nWith Spaces, Shield, Tasks, Notes & Ask Zephium.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.80f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.zephiumRiseAfter(key = "onboard_sub"),
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xCC121622))
                    .border(0.7.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(24.dp))
                    .padding(20.dp)
                    .zephiumRiseAfter(key = "onboard_card", delayMs = 200),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    singleLine = true,
                    label = { Text("Your first name (optional)", color = Color.White.copy(alpha = 0.7f)) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color.White,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Default search", style = MaterialTheme.typography.labelLarge, color = Color.White.copy(alpha = 0.8f))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(SearchEngine.entries.filterNot { it == SearchEngine.CUSTOM }) { engine ->
                            val active = engine == selectedEngine
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (active) Color.White else Color.White.copy(alpha = 0.12f))
                                    .zephiumPressClickable { selectedEngine = engine }
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                            ) {
                                Text(
                                    engine.displayName,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (active) Color(0xFF161619) else Color.White,
                                )
                            }
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Theme palette", style = MaterialTheme.typography.labelLarge, color = Color.White.copy(alpha = 0.8f))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(ThemePresets.all.take(8), key = { it.id }) { preset ->
                            val active = preset.id == selectedPreset
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color(preset.dark.bg))
                                    .border(
                                        width = if (active) 2.5.dp else 1.dp,
                                        color = if (active) Color(preset.dark.accent) else Color.White.copy(alpha = 0.25f),
                                        shape = CircleShape,
                                    )
                                    .zephiumPressClickable { selectedPreset = preset.id },
                                contentAlignment = Alignment.Center,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(Color(preset.dark.accent)),
                                )
                            }
                        }
                    }
                }

                ZephiumPillButton(
                    text = "Start browsing",
                    primary = true,
                    onClick = { onFinish(name, selectedEngine, selectedPreset) },
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                )
            }
        }
    }
}
