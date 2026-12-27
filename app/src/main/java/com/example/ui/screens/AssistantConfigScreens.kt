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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.UltronSettingsState
import com.example.ui.components.CyberButton
import com.example.ui.components.GlassCard
import com.example.ui.components.NeonToggleRow
import com.example.ui.components.SectionHeader
import com.example.ui.theme.CardStroke
import com.example.ui.theme.CyanContainer
import com.example.ui.theme.CyberGreen
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MagentaContainer
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack

/**
 * Screens 17 - 22: Ultron AI Configuration (Persona, Companion Mode, Memory, Voice, Alerts, Language, Calls & Driving)
 */
@Composable
fun UltronConfigScreen(
    settings: UltronSettingsState,
    onUpdate: ((UltronSettingsState) -> UltronSettingsState) -> Unit,
    onPreviewVoice: (String, String) -> Unit,
    onSavedToast: (String) -> Unit,
    contentPadding: PaddingValues = PaddingValues()
) {
    var assistantName by remember(settings.assistantName) { mutableStateOf(settings.assistantName) }
    var customTts by remember(settings.customTtsKey) { mutableStateOf(settings.customTtsKey) }
    var drivingReply by remember(settings.drivingAutoReply) { mutableStateOf(settings.drivingAutoReply) }
    var personaExpanded by remember { mutableStateOf(false) }
    var languageExpanded by remember { mutableStateOf(false) }

    val personaOptions = listOf(
        "Smart Cyberpunk Companion",
        "Professional Executive Assistant",
        "Witty Friend & Brainstormer",
        "Focused Study Mentor"
    )
    val languages = listOf(
        "Hinglish (Hindi + English)",
        "English (US)",
        "Bengali (বাংলা + English)",
        "Hindi (हिन्दी)"
    )
    val voiceProfiles = listOf("Ultron AI", "Friday", "Venom", "Jarvis")
    val voiceVariants = listOf(
        "Breezy" to "Aoede",
        "Firm" to "Kore",
        "Youthful" to "Leda",
        "Bright" to "Zephyr"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack)
            .padding(contentPadding),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Screen 17: Persona & Girlfriend Mode
        item {
            SectionHeader("PERSONA & COMPANION MODE", accentColor = ElectricCyan)
            GlassCard(borderColor = ElectricCyan.copy(alpha = 0.45f)) {
                OutlinedTextField(
                    value = assistantName,
                    onValueChange = { assistantName = it },
                    label = { Text("Assistant Name") },
                    placeholder = { Text("e.g. Ultron AI, Aria, Jarvis...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                Box {
                    OutlinedTextField(
                        value = settings.personaVibe,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Persona (Its overall vibe)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { personaExpanded = true }
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable { personaExpanded = true }
                    )
                    DropdownMenu(
                        expanded = personaExpanded,
                        onDismissRequest = { personaExpanded = false },
                        containerColor = SurfaceDark
                    ) {
                        personaOptions.forEach { p ->
                            DropdownMenuItem(
                                text = { Text(p, color = TextPrimary) },
                                onClick = {
                                    onUpdate { it.copy(personaVibe = p) }
                                    personaExpanded = false
                                }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text("Girlfriend Mode", style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary))
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    CompanionModeCard(
                        title = "Friendly",
                        desc = "Warm, close friend, no romance",
                        selected = settings.companionMode == "Friendly",
                        modifier = Modifier.weight(1f),
                        onClick = { onUpdate { it.copy(companionMode = "Friendly") } }
                    )
                    CompanionModeCard(
                        title = "Romantic",
                        desc = "Pet names, affectionate tone",
                        selected = settings.companionMode == "Romantic",
                        modifier = Modifier.weight(1f),
                        onClick = { onUpdate { it.copy(companionMode = "Romantic") } }
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                CyberButton(
                    text = "Save persona",
                    onClick = {
                        onUpdate { it.copy(assistantName = assistantName.ifBlank { "Ultron AI" }) }
                        onSavedToast("Persona updated")
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Screen 18: Memory & Voice Selector
        item {
            SectionHeader("MEMORY & VOICE ENGINE", accentColor = NeonMagenta)
            GlassCard(borderColor = NeonMagenta.copy(alpha = 0.45f)) {
                NeonToggleRow(
                    title = "Let Ultron AI remember on its own",
                    subtitle = "Store context & user preferences locally",
                    checked = settings.autoRemember,
                    onCheckedChange = { v -> onUpdate { it.copy(autoRemember = v) } }
                )
                NeonToggleRow(
                    title = "Incognito",
                    subtitle = "Do not save new chat turns to local history",
                    checked = settings.incognitoMode,
                    onCheckedChange = { v -> onUpdate { it.copy(incognitoMode = v) } }
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text("Voice Character", style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary))
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    voiceProfiles.forEach { vp ->
                        val sel = settings.selectedVoiceProfile == vp
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (sel) MagentaContainer else SurfaceElevated,
                            border = BorderStroke(1.dp, if (sel) NeonMagenta else CardStroke),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clickable { onUpdate { it.copy(selectedVoiceProfile = vp) } }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = vp.substringBefore(" "),
                                    color = if (sel) NeonMagenta else TextPrimary,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                voiceVariants.forEach { (variant, code) ->
                    val sel = settings.selectedVoiceVariant == variant
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (sel) CyanContainer else SurfaceElevated,
                        border = BorderStroke(1.dp, if (sel) ElectricCyan else CardStroke),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp)
                            .clickable { onPreviewVoice(settings.selectedVoiceProfile, variant) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("$variant ($code)", color = TextPrimary, fontWeight = FontWeight.SemiBold)
                                Text("Tap play to preview voice matrix", color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                            }
                            if (sel) {
                                Icon(Icons.Default.CheckCircle, null, tint = CyberGreen, modifier = Modifier.size(20.dp))
                            }
                            IconButton(onClick = { onPreviewVoice(settings.selectedVoiceProfile, variant) }) {
                                Icon(Icons.Default.PlayArrow, contentDescription = "Preview $variant", tint = ElectricCyan)
                            }
                        }
                    }
                }
            }
        }

        // Screen 19: Conversation Mode & Custom TTS
        item {
            SectionHeader("CONVERSATION & TTS", accentColor = ElectricCyan)
            GlassCard {
                NeonToggleRow(
                    title = "Conversation Mode",
                    subtitle = "Speak replies aloud with emotion-adaptive pacing",
                    checked = settings.conversationMode,
                    onCheckedChange = { v -> onUpdate { it.copy(conversationMode = v) } }
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = customTts,
                    onValueChange = { customTts = it },
                    label = { Text("Cloud Text-to-Speech API key (Optional)") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                CyberButton(
                    text = "Save voice key",
                    onClick = {
                        onUpdate { it.copy(customTtsKey = customTts) }
                        onSavedToast("TTS setting saved")
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Screen 20: Message Alerts & Reels Auto-scroll
        item {
            SectionHeader("MESSAGE ALERTS", accentColor = NeonMagenta)
            GlassCard {
                NeonToggleRow(
                    title = "Tell me about new WhatsApp messages",
                    checked = settings.whatsappAlerts,
                    onCheckedChange = { v -> onUpdate { it.copy(whatsappAlerts = v) } }
                )
                NeonToggleRow(
                    title = "Read them aloud while the user is asleep",
                    checked = settings.readAloudSleeping,
                    onCheckedChange = { v -> onUpdate { it.copy(readAloudSleeping = v) } }
                )
                NeonToggleRow(
                    title = "Keep Instagram Auto scroll on",
                    subtitle = "Reels auto-scroll companion preference",
                    checked = settings.instagramAutoScroll,
                    onCheckedChange = { v -> onUpdate { it.copy(instagramAutoScroll = v) } }
                )
            }
        }

        // Screen 21: Language, Wake Word & Proactive Loop
        item {
            SectionHeader("LANGUAGE & PROACTIVE LOOP", accentColor = ElectricCyan)
            GlassCard {
                Box {
                    OutlinedTextField(
                        value = settings.language,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Language") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Box(modifier = Modifier.matchParentSize().clickable { languageExpanded = true })
                    DropdownMenu(
                        expanded = languageExpanded,
                        onDismissRequest = { languageExpanded = false },
                        containerColor = SurfaceDark
                    ) {
                        languages.forEach { lang ->
                            DropdownMenuItem(
                                text = { Text(lang, color = TextPrimary) },
                                onClick = {
                                    onUpdate { it.copy(language = lang) }
                                    languageExpanded = false
                                }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                NeonToggleRow(
                    title = "Bring the wake word back after a stop",
                    checked = settings.autoStartWakeWord,
                    onCheckedChange = { v -> onUpdate { it.copy(autoStartWakeWord = v) } }
                )
                NeonToggleRow(
                    title = "Proactive Ultron AI",
                    subtitle = "Start conversations on its own",
                    checked = settings.proactiveMode,
                    onCheckedChange = { v -> onUpdate { it.copy(proactiveMode = v) } }
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text("Sleep timeout", style = MaterialTheme.typography.labelLarge.copy(color = TextSecondary))
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf("Never", "5 min", "10 min").forEach { t ->
                        val sel = settings.proactiveTimeout == t
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (sel) CyanContainer else SurfaceElevated,
                            border = BorderStroke(1.dp, if (sel) ElectricCyan else CardStroke),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clickable { onUpdate { it.copy(proactiveTimeout = t) } }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(t, color = if (sel) ElectricCyan else TextPrimary, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }
        }

        // Screen 22: Call Announcement & Driving Mode
        item {
            SectionHeader("CALL ANNOUNCEMENT & DRIVING MODE", accentColor = NeonMagenta)
            GlassCard {
                NeonToggleRow(
                    title = "Announce incoming calls",
                    checked = settings.announceCalls,
                    onCheckedChange = { v -> onUpdate { it.copy(announceCalls = v) } }
                )
                NeonToggleRow(
                    title = "Keep my ringtone playing",
                    checked = settings.keepRingtonePlaying,
                    onCheckedChange = { v -> onUpdate { it.copy(keepRingtonePlaying = v) } }
                )
                NeonToggleRow(
                    title = "Reject calls while I'm driving",
                    checked = settings.drivingMode,
                    onCheckedChange = { v -> onUpdate { it.copy(drivingMode = v) } }
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = drivingReply,
                    onValueChange = { drivingReply = it },
                    label = { Text("Auto-reply SMS template") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                CyberButton(
                    text = "Save call rules",
                    onClick = {
                        onUpdate { it.copy(drivingAutoReply = drivingReply) }
                        onSavedToast("Call & driving settings saved")
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun CompanionModeCard(
    title: String,
    desc: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) CyanContainer else SurfaceElevated,
        border = BorderStroke(1.dp, if (selected) ElectricCyan else CardStroke),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, color = if (selected) ElectricCyan else TextPrimary, fontWeight = FontWeight.Bold)
                if (selected) Icon(Icons.Default.CheckCircle, null, tint = CyberGreen, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(desc, color = TextSecondary, style = MaterialTheme.typography.bodySmall)
        }
    }
}
