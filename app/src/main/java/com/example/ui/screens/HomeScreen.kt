package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Mood
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Workspaces
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ai.NetworkStatus
import com.example.ai.WeatherSnapshot
import com.example.data.MoodEntryEntity
import com.example.data.UltronSettingsState
import com.example.ui.AppScreen
import com.example.ui.components.GlassCard
import com.example.ui.components.NetworkStatusPill
import com.example.ui.components.SectionHeader
import com.example.ui.components.UltronOrbitalHud
import com.example.ui.theme.BlueContainer
import com.example.ui.theme.BlueGlow
import com.example.ui.theme.CardStroke
import com.example.ui.theme.CyberGreen
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MagentaContainer
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.PendingAmber
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    settings: UltronSettingsState,
    weather: WeatherSnapshot,
    moods: List<MoodEntryEntity>,
    isListening: Boolean,
    onActivateBoost: () -> Unit,
    onRefreshWeather: () -> Unit,
    onLogMood: (String, String) -> Unit,
    onSelectPersonality: (String) -> Unit,
    onQuickAction: (String) -> Unit,
    onSendPrompt: (String) -> Unit,
    onOpenScreen: (AppScreen) -> Unit,
    onMicClick: () -> Unit,
    networkStatus: NetworkStatus = NetworkStatus.ONLINE,
    contentPadding: PaddingValues = PaddingValues()
) {
    var inputText by remember { mutableStateOf("") }
    var showMoodDialog by remember { mutableStateOf(false) }

    val hour = remember { Calendar.getInstance().get(Calendar.HOUR_OF_DAY) }
    val greetingPrefix = when (hour) {
        in 5..11 -> "Good morning"
        in 12..16 -> "Good afternoon"
        in 17..21 -> "Good evening"
        else -> "Good night"
    }
    val dateDayNum = remember { SimpleDateFormat("dd", Locale.getDefault()).format(Date()) }
    val dateDaySub = remember { SimpleDateFormat("EEE, MMM", Locale.getDefault()).format(Date()) }
    val latestMood = moods.firstOrNull()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(VoidBlack, SurfaceDark.copy(alpha = 0.4f), VoidBlack)
                )
            )
            .padding(contentPadding),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Status Banners Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SurfaceDark,
                    border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.45f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Free mode • ${settings.freeModeMinutesLeft}:00 min left",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (settings.weakNetworkMode) "Weak network lite mode" else "today • neural standby",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = BlueGlow,
                                    fontSize = 9.sp
                                )
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = ElectricBlue,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(onClick = onActivateBoost)
                                .testTag("home_activate_button")
                        ) {
                            Text(
                                text = "Activate",
                                color = VoidBlack,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MagentaContainer,
                    border = BorderStroke(1.dp, NeonMagenta.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onOpenScreen(AppScreen.Upgrade) }
                        .testTag("home_energy_chip")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bolt,
                            contentDescription = "Energy",
                            tint = PendingAmber,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = "${settings.energyBalance}",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }
        }

        // Greeting + Hero Tagline
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "$greetingPrefix, ${settings.userName.ifBlank { "there" }}.",
                    style = MaterialTheme.typography.headlineMedium.copy(color = TextPrimary),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Just say it — ${settings.assistantName} does it",
                    style = MaterialTheme.typography.bodyMedium.copy(color = BlueGlow, fontWeight = FontWeight.SemiBold),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                NetworkStatusPill(status = networkStatus)
            }
        }

        // Center Orbital HUD
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                UltronOrbitalHud(
                    assistantName = settings.assistantName,
                    isActive = isListening,
                    onClick = onMicClick
                )
            }
        }

        // 3 Personality Mode Pills
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Friendly", "Professional", "Companion").forEach { mode ->
                    val active = settings.personalityMode == mode
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (active) BlueContainer else SurfaceDark,
                        border = BorderStroke(1.dp, if (active) ElectricBlue else CardStroke),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(50))
                            .clickable { onSelectPersonality(mode) }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = mode,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = if (active) BlueGlow else TextSecondary,
                                    fontSize = 12.sp
                                ),
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // Quick Action Chips
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickChip(
                    label = "Music",
                    icon = Icons.Default.MusicNote,
                    modifier = Modifier.weight(1f),
                    testTag = "quick_music",
                    onClick = {
                        onQuickAction("Suggest a great playlist on ${settings.defaultMusicPlayer} featuring vibes like '${settings.favoriteSong}'.")
                    }
                )
                QuickChip(
                    label = "Study",
                    icon = Icons.Default.School,
                    modifier = Modifier.weight(1f),
                    testTag = "quick_study",
                    onClick = { onOpenScreen(AppScreen.StudyWhiteboard) }
                )
                QuickChip(
                    label = "Journal",
                    icon = Icons.Default.Book,
                    modifier = Modifier.weight(1f),
                    testTag = "quick_journal",
                    onClick = {
                        onQuickAction("Help me write a short evening reflection journal entry based on my mood: ${latestMood?.mood ?: "Warm"}.")
                    }
                )
            }
        }

        // Quick Voice + Text Input Bar
        item {
            GlassCard(
                borderColor = ElectricBlue.copy(alpha = 0.5f),
                containerColor = SurfaceElevated
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { onOpenScreen(AppScreen.Chat) },
                        modifier = Modifier.testTag("home_attach_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AttachFile,
                            contentDescription = "Attach file in Chat",
                            tint = TextSecondary
                        )
                    }
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = {
                            Text(
                                "Ask ${settings.assistantName} anything...",
                                color = TextMuted,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_prompt_input")
                    )
                    IconButton(
                        onClick = onMicClick,
                        modifier = Modifier.testTag("home_inline_mic")
                    ) {
                        Icon(Icons.Default.Mic, contentDescription = "Voice Input", tint = BlueGlow)
                    }
                    Surface(
                        shape = CircleShape,
                        color = ElectricBlue,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .clickable {
                                val prompt = inputText.trim()
                                if (prompt.isNotEmpty()) {
                                    inputText = ""
                                    onSendPrompt(prompt)
                                } else {
                                    onOpenScreen(AppScreen.Chat)
                                }
                            }
                            .testTag("home_send_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "Send prompt",
                                tint = VoidBlack,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }

        // 3-Card Widget Grid (Weather | Today | Mood tracker)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = SurfaceDark,
                    border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .weight(1f)
                        .height(108.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(onClick = onRefreshWeather)
                        .testTag("widget_weather")
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Cloud, contentDescription = null, tint = BlueGlow, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Weather", style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary))
                        }
                        if (weather.isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = BlueGlow, strokeWidth = 2.dp)
                        } else {
                            Text(
                                text = weather.tempCelsius,
                                style = MaterialTheme.typography.headlineLarge.copy(color = TextPrimary, fontSize = 22.sp)
                            )
                        }
                        Text(
                            text = weather.condition,
                            style = MaterialTheme.typography.bodySmall.copy(color = BlueGlow),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = SurfaceDark,
                    border = BorderStroke(1.dp, NeonMagenta.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .weight(1f)
                        .height(108.dp)
                        .testTag("widget_today")
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CalendarToday, contentDescription = null, tint = NeonMagenta, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Today", style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary))
                        }
                        Text(
                            text = dateDayNum,
                            style = MaterialTheme.typography.headlineLarge.copy(color = TextPrimary, fontSize = 22.sp)
                        )
                        Text(
                            text = dateDaySub,
                            style = MaterialTheme.typography.bodySmall.copy(color = NeonMagenta),
                            maxLines = 1
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = SurfaceDark,
                    border = BorderStroke(1.dp, CyberGreen.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .weight(1f)
                        .height(108.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { showMoodDialog = true }
                        .testTag("widget_mood")
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Mood, contentDescription = null, tint = CyberGreen, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Mood", style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary))
                        }
                        Text(
                            text = latestMood?.mood ?: "Warm",
                            style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary),
                            maxLines = 1
                        )
                        Text(
                            text = latestMood?.subtitle ?: "All good",
                            style = MaterialTheme.typography.bodySmall.copy(color = CyberGreen),
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // 4 Core Capability Pillars Quick Grid + Explore All 18 Capabilities CTA
        item {
            SectionHeader("ULTRON AI SYSTEM PILLARS", accentColor = ElectricBlue)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    HomePillarCard("Talk & Control", "Voice, Calls, WA", Icons.Default.RecordVoiceOver, Modifier.weight(1f)) {
                        onOpenScreen(AppScreen.UltronHome)
                    }
                    HomePillarCard("Sees & Acts", "Vision & Games", Icons.Default.Visibility, Modifier.weight(1f)) {
                        onOpenScreen(AppScreen.Scanner)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    HomePillarCard("Does Real Work", "Code & Research", Icons.Default.Workspaces, Modifier.weight(1f)) {
                        onOpenScreen(AppScreen.DeepResearch)
                    }
                    HomePillarCard("Yours & Private", "Guardian & PC", Icons.Default.Security, Modifier.weight(1f)) {
                        onOpenScreen(AppScreen.Advanced)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = BlueContainer,
                    border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onOpenScreen(AppScreen.Features) }
                        .testTag("home_explore_hub_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Explore All 18 Capabilities & Updates",
                            color = BlueGlow,
                            style = MaterialTheme.typography.labelLarge
                        )
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = BlueGlow,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }

    if (showMoodDialog) {
        val moodOptions = listOf(
            "Warm" to "All good",
            "Focused" to "Deep work",
            "Energized" to "Ready to build",
            "Calm" to "Peaceful",
            "Stressed" to "Need a break"
        )
        AlertDialog(
            onDismissRequest = { showMoodDialog = false },
            containerColor = SurfaceDark,
            title = { Text("Log current mood", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    moodOptions.forEach { (m, sub) ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SurfaceElevated,
                            border = BorderStroke(1.dp, CardStroke),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onLogMood(m, sub)
                                    showMoodDialog = false
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(m, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                                Text(sub, color = ElectricCyan, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showMoodDialog = false }) {
                    Text("Close", color = ElectricCyan)
                }
            }
        )
    }
}

@Composable
private fun HomePillarCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SurfaceDark,
        border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.35f)),
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = BlueContainer,
                modifier = Modifier.size(34.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = BlueGlow, modifier = Modifier.size(18.dp))
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.labelLarge.copy(color = TextPrimary, fontSize = 12.sp), maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(subtitle, style = MaterialTheme.typography.bodySmall.copy(color = TextMuted, fontSize = 10.sp), maxLines = 1)
            }
        }
    }
}

@Composable
private fun QuickChip(
    label: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = BlueContainer,
        border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.5f)),
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, tint = BlueGlow, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(color = TextPrimary),
                maxLines = 1
            )
        }
    }
}
