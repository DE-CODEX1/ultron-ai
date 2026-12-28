package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.ReportFormatEntity
import com.example.data.SkillEntity
import com.example.data.UltronSettingsState
import com.example.data.WhatsAppGroupEntity
import com.example.ui.AiTestState
import com.example.ui.components.CyberButton
import com.example.ui.components.CyberOutlinedButton
import com.example.ui.components.GlassCard
import com.example.ui.components.NeonToggleRow
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.CardStroke
import com.example.ui.theme.CyanContainer
import com.example.ui.theme.CyberGreen
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MagentaContainer
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.ReactorCrimson
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack

/**
 * Screens 23, 24, 25: Installed Skills & Skill Store
 */
@Composable
fun SkillsScreen(
    skills: List<SkillEntity>,
    onToggleSkill: (SkillEntity) -> Unit,
    onInstallSkill: (SkillEntity) -> Unit,
    onInstallAll: () -> Unit,
    onRefresh: () -> Unit,
    contentPadding: PaddingValues = PaddingValues()
) {
    val installed = skills.filter { it.installed }
    val store = skills.filter { !it.installed }
    val enabledCount = installed.count { it.enabled }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack)
            .padding(contentPadding),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            GlassCard(borderColor = ElectricCyan.copy(alpha = 0.5f)) {
                Text(
                    text = "Installed skills ($enabledCount/${skills.size} enabled)",
                    style = MaterialTheme.typography.headlineMedium.copy(color = TextPrimary)
                )
                Text(
                    text = "Enabled skills are injected dynamically into Ultron AI's capabilities.",
                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                )
            }
        }

        items(installed, key = { it.id }) { skill ->
            GlassCard(borderColor = if (skill.enabled) ElectricCyan.copy(alpha = 0.4f) else CardStroke) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(skill.name, style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary))
                        Text(skill.description, style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
                    }
                    Switch(
                        checked = skill.enabled,
                        onCheckedChange = { onToggleSkill(skill) },
                        colors = SwitchDefaults.colors(checkedThumbColor = VoidBlack, checkedTrackColor = ElectricCyan)
                    )
                }
            }
        }

        item {
            SectionHeader("SKILL STORE CATALOG", accentColor = NeonMagenta)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CyberButton(
                    text = "Install all",
                    onClick = onInstallAll,
                    accentColor = NeonMagenta,
                    modifier = Modifier.weight(1f)
                )
                CyberOutlinedButton(
                    text = "Refresh",
                    onClick = onRefresh,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (store.isEmpty()) {
            item {
                GlassCard {
                    Text("All catalog skills are installed!", color = CyberGreen)
                }
            }
        } else {
            items(store, key = { it.id }) { skill ->
                GlassCard(borderColor = NeonMagenta.copy(alpha = 0.35f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(skill.name, style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary))
                            Text(skill.description, style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        CyberOutlinedButton(
                            text = "Install",
                            onClick = { onInstallSkill(skill) },
                            accentColor = NeonMagenta
                        )
                    }
                }
            }
        }
    }
}

/**
 * Screen 26: Sub-agents Configuration
 */
@Composable
fun SubAgentsScreen(
    settings: UltronSettingsState,
    onUpdate: ((UltronSettingsState) -> UltronSettingsState) -> Unit,
    onSavedToast: (String) -> Unit,
    contentPadding: PaddingValues = PaddingValues()
) {
    var apiKey by remember(settings.subAgentEndpointKey) { mutableStateOf(settings.subAgentEndpointKey) }
    val providers = listOf("Gemini Free (Default)", "Groq", "OpenRouter", "DeepSeek", "Claude", "Mistral", "OpenAI")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack)
            .padding(contentPadding),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GlassCard(borderColor = ElectricCyan.copy(alpha = 0.5f)) {
                Text("Sub-agent Brain", style = MaterialTheme.typography.headlineMedium.copy(color = TextPrimary))
                NeonToggleRow(
                    title = "Default (Gemini free models)",
                    subtitle = "Automatic rate-limit failover: hydrogen → flash-lite",
                    checked = settings.subAgentGeminiDefault,
                    onCheckedChange = { v -> onUpdate { it.copy(subAgentGeminiDefault = v) } }
                )
            }
        }
        item {
            GlassCard {
                Text("Provider Setup Guide", style = MaterialTheme.typography.titleLarge.copy(color = TextPrimary))
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "Connect optional coding/research endpoints such as Groq, OpenRouter, DeepSeek, Claude, Mistral, or OpenAI. Default Gemini routing stays active automatically.",
                    color = TextSecondary,
                    style = MaterialTheme.typography.bodySmall
                )
                Spacer(modifier = Modifier.height(10.dp))
                providers.forEach { p ->
                    val sel = settings.preferredSubAgentProvider == p
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (sel) CyanContainer else SurfaceElevated,
                        border = BorderStroke(1.dp, if (sel) ElectricCyan else CardStroke),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp)
                            .clickable { onUpdate { it.copy(preferredSubAgentProvider = p) } }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(p, color = if (sel) ElectricCyan else TextPrimary)
                            if (sel) Icon(Icons.Default.CheckCircle, null, tint = CyberGreen, modifier = Modifier.size(18.dp))
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = apiKey,
                    onValueChange = { apiKey = it },
                    label = { Text("Optional Provider API Key") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                CyberButton(
                    text = "Save sub-agent config",
                    onClick = {
                        onUpdate { it.copy(subAgentEndpointKey = apiKey) }
                        onSavedToast("Sub-agent config saved")
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

/**
 * Screens 27 & 28: Email Integration (SMTP Settings Parts A & B)
 */
@Composable
fun EmailSettingsScreen(
    settings: UltronSettingsState,
    smtpState: AiTestState,
    onUpdate: ((UltronSettingsState) -> UltronSettingsState) -> Unit,
    onCheckConnection: () -> Unit,
    onClearSmtp: () -> Unit,
    onSavedToast: (String) -> Unit,
    contentPadding: PaddingValues = PaddingValues()
) {
    var email by remember(settings.smtpEmail) { mutableStateOf(settings.smtpEmail) }
    var pass by remember(settings.smtpAppPassword) { mutableStateOf(settings.smtpAppPassword) }
    var sender by remember(settings.smtpSenderName) { mutableStateOf(settings.smtpSenderName) }
    var sig by remember(settings.smtpSignature) { mutableStateOf(settings.smtpSignature) }
    var host by remember(settings.smtpHost) { mutableStateOf(settings.smtpHost) }
    var port by remember(settings.smtpPort) { mutableStateOf(settings.smtpPort) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack)
            .padding(contentPadding),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GlassCard(borderColor = ElectricCyan.copy(alpha = 0.45f)) {
                Text("Send Email As", style = MaterialTheme.typography.headlineMedium.copy(color = TextPrimary))
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Your email address") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = pass,
                    onValueChange = { pass = it },
                    label = { Text("App password (16-char SMTP)") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = sender, onValueChange = { sender = it }, label = { Text("Name on outgoing mail") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(10.dp))
                when (smtpState) {
                    is AiTestState.Success -> Text(smtpState.message, color = CyberGreen, style = MaterialTheme.typography.bodySmall)
                    is AiTestState.Error -> Text(smtpState.message, color = ReactorCrimson, style = MaterialTheme.typography.bodySmall)
                    else -> {}
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    CyberButton(
                        text = "✓ Check connection",
                        onClick = {
                            onUpdate { it.copy(smtpEmail = email, smtpAppPassword = pass, smtpSenderName = sender, smtpHost = host, smtpPort = port) }
                            onCheckConnection()
                        },
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onClearSmtp) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete SMTP config", tint = ReactorCrimson)
                    }
                }
            }
        }
        item {
            GlassCard {
                Text("Signature", style = MaterialTheme.typography.titleLarge.copy(color = TextPrimary))
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = sig,
                    onValueChange = { sig = it },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        item {
            GlassCard {
                Text("Server (Optional)", style = MaterialTheme.typography.titleLarge.copy(color = TextPrimary))
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = host, onValueChange = { host = it }, placeholder = { Text("smtp.yourcompany.com") }, label = { Text("SMTP host") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = port, onValueChange = { port = it.filter { c -> c.isDigit() } }, label = { Text("Port (465 SSL / 587 STARTTLS)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(10.dp))
                CyberButton(
                    text = "Save SMTP settings",
                    onClick = {
                        onUpdate { it.copy(smtpEmail = email, smtpAppPassword = pass, smtpSenderName = sender, smtpSignature = sig, smtpHost = host, smtpPort = port) }
                        onSavedToast("SMTP settings saved")
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

/**
 * Screen 29: Groups & Reports (WhatsApp Automation)
 */
@Composable
fun GroupsReportsScreen(
    groups: List<WhatsAppGroupEntity>,
    formats: List<ReportFormatEntity>,
    onAddGroup: (String) -> Unit,
    onDeleteGroup: (WhatsAppGroupEntity) -> Unit,
    onAddFormat: (String, String) -> Unit,
    onDeleteFormat: (ReportFormatEntity) -> Unit,
    contentPadding: PaddingValues = PaddingValues()
) {
    var groupInput by remember { mutableStateOf("") }
    var showNewFormat by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack)
            .padding(contentPadding),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GlassCard(borderColor = ElectricCyan.copy(alpha = 0.45f)) {
                Text("Your WhatsApp Groups", style = MaterialTheme.typography.headlineMedium.copy(color = TextPrimary))
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = groupInput,
                        onValueChange = { groupInput = it },
                        placeholder = { Text("Group name in WhatsApp") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    CyberButton(
                        text = "+ Add",
                        onClick = {
                            onAddGroup(groupInput)
                            groupInput = ""
                        }
                    )
                }
            }
        }
        items(groups, key = { it.id }) { g ->
            GlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(g.groupName, color = TextPrimary, style = MaterialTheme.typography.titleMedium)
                    IconButton(onClick = { onDeleteGroup(g) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete group", tint = ReactorCrimson, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
        item {
            GlassCard(borderColor = NeonMagenta.copy(alpha = 0.45f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Report Formats", style = MaterialTheme.typography.titleLarge.copy(color = TextPrimary))
                        Text("${formats.size}/20 saved", color = NeonMagenta, style = MaterialTheme.typography.labelSmall)
                    }
                    CyberOutlinedButton(
                        text = "+ New format",
                        onClick = { showNewFormat = true },
                        accentColor = NeonMagenta
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "Supports curly brace template tokens like {date}, {tasks}, {sales}, {summary}.",
                    color = TextSecondary,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
        items(formats, key = { it.id }) { f ->
            GlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(f.name, color = TextPrimary, fontWeight = FontWeight.Bold)
                        Text(f.template, color = TextSecondary, style = MaterialTheme.typography.bodySmall)
                    }
                    IconButton(onClick = { onDeleteFormat(f) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete format", tint = ReactorCrimson, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }

    if (showNewFormat) {
        var name by remember { mutableStateOf("") }
        var tpl by remember { mutableStateOf("Date: {date}\nHighlights: {summary}\nNext: {tasks}") }
        AlertDialog(
            onDismissRequest = { showNewFormat = false },
            containerColor = SurfaceDark,
            title = { Text("New Report Format", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Format name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = tpl, onValueChange = { tpl = it }, label = { Text("Template") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                CyberButton("Save", onClick = {
                    onAddFormat(name, tpl)
                    showNewFormat = false
                })
            },
            dismissButton = {
                TextButton(onClick = { showNewFormat = false }) { Text("Cancel", color = TextSecondary) }
            }
        )
    }
}

/**
 * Screen 30: Social Media Settings
 */
@Composable
fun SocialMediaScreen(
    settings: UltronSettingsState,
    onUpdate: ((UltronSettingsState) -> UltronSettingsState) -> Unit,
    onGenerateQuote: () -> Unit,
    onSavedToast: (String) -> Unit,
    contentPadding: PaddingValues = PaddingValues()
) {
    var handle by remember(settings.socialHandle) { mutableStateOf(settings.socialHandle) }
    var voice by remember(settings.socialCaptionVoice) { mutableStateOf(settings.socialCaptionVoice) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack)
            .padding(contentPadding),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GlassCard(borderColor = ElectricCyan.copy(alpha = 0.45f)) {
                Text("Your Handle", style = MaterialTheme.typography.titleLarge.copy(color = TextPrimary))
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = handle,
                    onValueChange = { handle = it },
                    placeholder = { Text("@yourname") },
                    label = { Text("Branding watermark") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text("Where Posts Go", style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary))
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf("Instagram", "Facebook").forEach { plat ->
                        val sel = settings.socialPlatform == plat
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (sel) MagentaContainer else SurfaceElevated,
                            border = BorderStroke(1.dp, if (sel) NeonMagenta else CardStroke),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clickable { onUpdate { it.copy(socialPlatform = plat) } }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(plat, color = if (sel) NeonMagenta else TextPrimary, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = voice,
                    onValueChange = { voice = it },
                    label = { Text("Caption Voice") },
                    placeholder = { Text("e.g. funny, simple, motivational") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                CyberButton(
                    text = "Save social settings",
                    onClick = {
                        onUpdate { it.copy(socialHandle = handle, socialCaptionVoice = voice) }
                        onSavedToast("Social media settings saved")
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        item {
            GlassCard(borderColor = NeonMagenta.copy(alpha = 0.5f)) {
                NeonToggleRow(
                    title = "Daily Story",
                    subtitle = "Automated morning quote poster generator",
                    checked = settings.dailyStoryEnabled,
                    onCheckedChange = { v -> onUpdate { it.copy(dailyStoryEnabled = v) } }
                )
                if (settings.dailyStoryQuote.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SurfaceElevated,
                        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = settings.dailyStoryQuote,
                            color = ElectricCyan,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                CyberOutlinedButton(
                    text = "Generate Morning Quote (Gemini)",
                    onClick = onGenerateQuote,
                    accentColor = NeonMagenta,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

/**
 * Connectors, Backup/Restore, Advanced & Optional Integrations
 */
@Composable
fun ConnectorsScreen(
    settings: UltronSettingsState,
    onToggleConnector: (String) -> Unit,
    contentPadding: PaddingValues = PaddingValues()
) {
    val connectors = listOf(
        "Google AI Studio" to "Gemini model ecosystem & prompts",
        "GitHub" to "Repositories, issues & release notes",
        "Notion" to "Notes, wikis & workspace sync",
        "Telegram" to "Bot relays & personal alerts",
        "YouTube" to "Creator analytics & scripts",
        "WhatsApp" to "Group reports & message templates"
    )
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack)
            .padding(contentPadding),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(connectors) { (name, desc) ->
            val connected = name in settings.connectedServices
            GlassCard(borderColor = if (connected) CyberGreen.copy(alpha = 0.45f) else CardStroke) {
                NeonToggleRow(
                    title = name,
                    subtitle = desc,
                    checked = connected,
                    onCheckedChange = { onToggleConnector(name) }
                )
            }
        }
    }
}

@Composable
fun BackupScreen(
    onExportJson: () -> String,
    onImportJson: (String) -> Unit,
    onToast: (String) -> Unit,
    contentPadding: PaddingValues = PaddingValues()
) {
    val context = LocalContext.current

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(onExportJson().toByteArray(Charsets.UTF_8))
                }
                onToast("Backup exported successfully")
            }.onFailure {
                onToast("Export failed: ${it.localizedMessage}")
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                val json = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }.orEmpty()
                onImportJson(json)
            }.onFailure {
                onToast("Import failed: ${it.localizedMessage}")
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack)
            .padding(contentPadding),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GlassCard(borderColor = ElectricCyan.copy(alpha = 0.5f)) {
                Text("Backup & Restore", style = MaterialTheme.typography.headlineMedium.copy(color = TextPrimary))
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "Export your Ultron AI profile, rules, custom workflows, and recent chats into a portable JSON file.",
                    color = TextSecondary,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(14.dp))
                CyberButton(
                    text = "Export Backup JSON",
                    onClick = { exportLauncher.launch("ultron_ai_backup.json") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                CyberOutlinedButton(
                    text = "Restore from JSON",
                    onClick = { importLauncher.launch(arrayOf("application/json", "text/*")) },
                    accentColor = NeonMagenta,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun AdvancedOrOptionalScreen(
    isAdvanced: Boolean,
    settings: UltronSettingsState,
    onUpdate: ((UltronSettingsState) -> UltronSettingsState) -> Unit,
    onOpenPermissions: () -> Unit,
    contentPadding: PaddingValues = PaddingValues()
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack)
            .padding(contentPadding),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (isAdvanced) {
            item {
                GlassCard(borderColor = ElectricCyan.copy(alpha = 0.45f)) {
                    Text("Security & Safety Guards", style = MaterialTheme.typography.headlineMedium.copy(color = TextPrimary))
                    NeonToggleRow(
                        title = "Touch Guard",
                        subtitle = "Require confirmation before sensitive actions",
                        checked = settings.touchGuardEnabled,
                        onCheckedChange = { v -> onUpdate { it.copy(touchGuardEnabled = v) } }
                    )
                    NeonToggleRow(
                        title = "Voice Guardian",
                        subtitle = "Protect critical commands in voice mode",
                        checked = settings.voiceGuardianEnabled,
                        onCheckedChange = { v -> onUpdate { it.copy(voiceGuardianEnabled = v) } }
                    )
                    NeonToggleRow(
                        title = "Weak Network Mode",
                        subtitle = "Route AI through ultra-fast lite responses on slow mobile data",
                        checked = settings.weakNetworkMode,
                        onCheckedChange = { v -> onUpdate { it.copy(weakNetworkMode = v) } }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    CyberOutlinedButton(
                        text = "Manage Phone Permissions",
                        onClick = onOpenPermissions,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        } else {
            item {
                GlassCard(borderColor = NeonMagenta.copy(alpha = 0.45f)) {
                    Text("Optional Integrations", style = MaterialTheme.typography.headlineMedium.copy(color = TextPrimary))
                    NeonToggleRow(
                        title = "Maps / Places Context",
                        subtitle = "Enable location-aware suggestions and local briefings",
                        checked = settings.mapsPlacesEnabled,
                        onCheckedChange = { v -> onUpdate { it.copy(mapsPlacesEnabled = v) } }
                    )
                }
            }
        }
    }
}
