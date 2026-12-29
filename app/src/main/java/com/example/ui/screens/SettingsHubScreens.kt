package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.UltronSettingsState
import com.example.ui.AiTestState
import com.example.ui.AppScreen
import com.example.ui.components.CyberButton
import com.example.ui.components.CyberOutlinedButton
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.CardStroke
import com.example.ui.theme.CyanContainer
import com.example.ui.theme.CyberGreen
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.PendingAmber
import com.example.ui.theme.ReactorCrimson
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack

/**
 * Screens 12 & 13: Settings Main Menu (Parts A & B)
 */
@Composable
fun SettingsMenuScreen(
    onOpen: (AppScreen) -> Unit,
    contentPadding: PaddingValues = PaddingValues()
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack)
            .padding(contentPadding),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item { SectionHeader("ACCOUNT", accentColor = ElectricCyan) }
        item {
            SettingsRowCard(
                icon = Icons.Default.AccountCircle,
                title = "Personal",
                subtitle = "Your name, music, Gemini & YouTube keys",
                onClick = { onOpen(AppScreen.PersonalSettings) }
            )
        }

        item { SectionHeader("ASSISTANT", accentColor = NeonMagenta) }
        item {
            SettingsRowCard(
                icon = Icons.Default.AutoAwesome,
                title = "Ultron AI",
                subtitle = "Persona, girlfriend mode, voice, language",
                onClick = { onOpen(AppScreen.UltronConfig) }
            )
        }
        item {
            SettingsRowCard(
                icon = Icons.Default.Extension,
                title = "Skills",
                subtitle = "Installed playbooks & online store",
                onClick = { onOpen(AppScreen.Skills) }
            )
        }
        item {
            SettingsRowCard(
                icon = Icons.Default.Hub,
                title = "Sub-agents",
                subtitle = "Coding models & background agents",
                onClick = { onOpen(AppScreen.SubAgents) }
            )
        }

        item { SectionHeader("WORK & MESSAGES", accentColor = ElectricCyan) }
        item {
            SettingsRowCard(
                icon = Icons.Default.Email,
                title = "Email",
                subtitle = "SMTP server, app password & signature",
                onClick = { onOpen(AppScreen.EmailSettings) }
            )
        }
        item {
            SettingsRowCard(
                icon = Icons.Default.Forum,
                title = "Groups & reports",
                subtitle = "WhatsApp groups & formatted reports",
                onClick = { onOpen(AppScreen.GroupsReports) }
            )
        }
        item {
            SettingsRowCard(
                icon = Icons.Default.Share,
                title = "Social media",
                subtitle = "Handle, Instagram/Facebook, daily stories",
                onClick = { onOpen(AppScreen.SocialMedia) }
            )
        }

        item { SectionHeader("CONNECTED ACCOUNTS", accentColor = PendingAmber) }
        item {
            SettingsRowCard(
                icon = Icons.Default.Link,
                title = "Connectors",
                subtitle = "GitHub, Notion, Telegram and more",
                onClick = { onOpen(AppScreen.Connectors) }
            )
        }

        item { SectionHeader("MEMORY & DATA", accentColor = NeonMagenta) }
        item {
            SettingsRowCard(
                icon = Icons.Default.Backup,
                title = "Backup",
                subtitle = "Export & restore your memories and chats",
                onClick = { onOpen(AppScreen.Backup) }
            )
        }

        item { SectionHeader("SYSTEM", accentColor = ElectricCyan) }
        item {
            SettingsRowCard(
                icon = Icons.Default.Layers,
                title = "Overlay & Widget",
                subtitle = "Floating orb service, permissions & home widget",
                onClick = { onOpen(AppScreen.OverlayWidget) }
            )
        }
        item {
            SettingsRowCard(
                icon = Icons.Default.Security,
                title = "Advanced",
                subtitle = "Behaviour, safety, permissions",
                onClick = { onOpen(AppScreen.Advanced) }
            )
        }
        item {
            SettingsRowCard(
                icon = Icons.Default.Tune,
                title = "Optional",
                subtitle = "Extra integrations — Maps / Places",
                onClick = { onOpen(AppScreen.OptionalIntegrations) }
            )
        }

        item {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Ultron AI v5.1.9",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    color = TextMuted
                ),
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
private fun SettingsRowCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    GlassCard(onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = CyanContainer,
                modifier = Modifier.size(40.dp)
            ) {
                androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(20.dp))
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary))
                Text(subtitle, style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = TextMuted)
        }
    }
}

/**
 * Screens 14, 15, 16: Personal Settings (Identity, Music & Gemini Key, YouTube Channel)
 */
@Composable
fun PersonalSettingsScreen(
    settings: UltronSettingsState,
    aiTestState: AiTestState,
    onUpdate: ((UltronSettingsState) -> UltronSettingsState) -> Unit,
    onTestGemini: () -> Unit,
    onSavedToast: (String) -> Unit,
    contentPadding: PaddingValues = PaddingValues()
) {
    val uriHandler = LocalUriHandler.current
    var name by remember(settings.userName) { mutableStateOf(settings.userName) }
    var phone by remember(settings.userPhone) { mutableStateOf(settings.userPhone) }
    var song by remember(settings.favoriteSong) { mutableStateOf(settings.favoriteSong) }
    var geminiKey by remember(settings.customGeminiKeyHint) { mutableStateOf(settings.customGeminiKeyHint) }
    var showKey by remember { mutableStateOf(false) }
    var ytHandle by remember(settings.youtubeHandle) { mutableStateOf(settings.youtubeHandle) }
    var ytKey by remember(settings.youtubeApiKey) { mutableStateOf(settings.youtubeApiKey) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack)
            .padding(contentPadding),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Screen 14: Identity & Profile
        item {
            GlassCard(borderColor = ElectricCyan.copy(alpha = 0.45f)) {
                Text("Identity & Profile", style = MaterialTheme.typography.headlineMedium.copy(color = TextPrimary))
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Your name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text("You are", style = MaterialTheme.typography.labelLarge.copy(color = TextSecondary))
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf("Male", "Female", "Prefer not to say").forEach { option ->
                        val selected = settings.userGender == option
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (selected) CyanContainer else SurfaceElevated,
                            border = BorderStroke(1.dp, if (selected) ElectricCyan else CardStroke),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clickable { onUpdate { it.copy(userGender = option) } }
                        ) {
                            androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = if (option == "Prefer not to say") "Other" else option,
                                    color = if (selected) ElectricCyan else TextPrimary,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone number") },
                    placeholder = { Text("+91 98765 43210") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                CyberButton(
                    text = "Save profile",
                    onClick = {
                        onUpdate { it.copy(userName = name, userPhone = phone) }
                        onSavedToast("Personal profile saved")
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Screen 15: Music & Gemini Key
        item {
            GlassCard(borderColor = NeonMagenta.copy(alpha = 0.45f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.MusicNote, null, tint = NeonMagenta)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Music Preferences", style = MaterialTheme.typography.titleLarge.copy(color = TextPrimary))
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf("YT Music", "Spotify", "YouTube").forEach { player ->
                        val sel = settings.defaultMusicPlayer == player
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (sel) CyanContainer else SurfaceElevated,
                            border = BorderStroke(1.dp, if (sel) ElectricCyan else CardStroke),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clickable { onUpdate { it.copy(defaultMusicPlayer = player) } }
                        ) {
                            androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
                                Text(player, color = if (sel) ElectricCyan else TextPrimary, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = song,
                    onValueChange = { song = it },
                    label = { Text("Favorite song") },
                    placeholder = { Text("e.g. Kesariya") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                CyberOutlinedButton(
                    text = "Save music settings",
                    onClick = {
                        onUpdate { it.copy(favoriteSong = song) }
                        onSavedToast("Music settings saved")
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        item {
            GlassCard {
                Text("Gemini API Key (Optional Reference)", style = MaterialTheme.typography.titleLarge.copy(color = TextPrimary))
                Text(
                    "Core AI runs automatically via Firebase AI Logic — no manual key needed.",
                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = geminiKey,
                    onValueChange = { geminiKey = it },
                    leadingIcon = { Icon(Icons.Default.Lock, null, tint = ElectricCyan) },
                    trailingIcon = {
                        IconButton(onClick = { showKey = !showKey }) {
                            Icon(if (showKey) Icons.Default.VisibilityOff else Icons.Default.Visibility, null, tint = TextSecondary)
                        }
                    },
                    visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
                    placeholder = { Text("AQ....") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                when (aiTestState) {
                    is AiTestState.Testing -> Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), color = ElectricCyan, strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Testing Gemini core...", color = ElectricCyan, style = MaterialTheme.typography.bodySmall)
                    }
                    is AiTestState.Success -> Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CheckCircle, null, tint = CyberGreen, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(aiTestState.message, color = CyberGreen, style = MaterialTheme.typography.bodySmall)
                    }
                    is AiTestState.Error -> Text(aiTestState.message, color = ReactorCrimson, style = MaterialTheme.typography.bodySmall)
                    else -> {}
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    CyberButton(
                        text = "Save",
                        onClick = {
                            onUpdate { it.copy(customGeminiKeyHint = geminiKey) }
                            onSavedToast("Key note saved")
                        },
                        modifier = Modifier.weight(1f)
                    )
                    CyberOutlinedButton(
                        text = "Test key",
                        onClick = onTestGemini,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                CyberOutlinedButton(
                    text = "Open Google AI Studio",
                    onClick = { uriHandler.openUri("https://aistudio.google.com") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Screen 16: YouTube Channel Integration
        item {
            GlassCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.PlayCircle, null, tint = ReactorCrimson)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("YouTube Channel Integration", style = MaterialTheme.typography.titleLarge.copy(color = TextPrimary))
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = ytHandle,
                    onValueChange = { ytHandle = it },
                    label = { Text("Channel username") },
                    placeholder = { Text("@yourchannel") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = ytKey,
                    onValueChange = { ytKey = it },
                    label = { Text("YouTube Data API key") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                CyberButton(
                    text = "Save",
                    onClick = {
                        onUpdate { it.copy(youtubeHandle = ytHandle, youtubeApiKey = ytKey) }
                        onSavedToast("YouTube integration saved")
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
