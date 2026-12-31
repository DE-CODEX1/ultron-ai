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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.TravelExplore
import androidx.compose.material.icons.filled.Web
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.UpgradeCheckDialog
import com.example.data.NotificationAlertEntity
import com.example.data.RuleEntity
import com.example.data.UltronSettingsState
import com.example.ui.AppScreen
import com.example.ui.components.CyberButton
import com.example.ui.components.CyberOutlinedButton
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.UltronLogoAvatar
import com.example.ui.theme.CardStroke
import com.example.ui.theme.CyanContainer
import com.example.ui.theme.CyberGreen
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.DividerSubtle
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MagentaContainer
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.OrbitronFontFamily
import com.example.ui.theme.PendingAmber
import com.example.ui.theme.ReactorCrimson
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack

/**
 * Screens 9 & 10: Navigation Drawer (Sidebar Menu Parts A & B)
 */
@Composable
fun UltronDrawerContent(
    currentScreen: AppScreen,
    settings: UltronSettingsState,
    onNavigate: (AppScreen) -> Unit
) {
    var showUpgradeDialog by remember { mutableStateOf(false) }

    ModalDrawerSheet(
        drawerContainerColor = DeepObsidian,
        drawerContentColor = TextPrimary,
        modifier = Modifier
            .width(300.dp)
            .fillMaxHeight()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .navigationBarsPadding()
        ) {
            // Drawer Header with attached circular neon Ultron AI avatar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            listOf(CyanContainer.copy(alpha = 0.7f), MagentaContainer.copy(alpha = 0.45f), DeepObsidian)
                        )
                    )
                    .padding(horizontal = 20.dp, vertical = 22.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    UltronLogoAvatar(size = 56.dp, ringWidth = 2.5.dp)
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = "Ultron AI",
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontFamily = OrbitronFontFamily,
                                color = TextPrimary,
                                fontSize = 19.sp
                            )
                        )
                        Text(
                            text = "ULTRON AI // AI ASSISTANT",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                color = ElectricCyan,
                                fontSize = 9.sp,
                                letterSpacing = 0.9.sp
                            )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        StatusPill(text = settings.companionMode.uppercase(), isPositive = true)
                    }
                }
            }

            HorizontalDivider(color = DividerSubtle)

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                item { SectionHeader("HOME", accentColor = ElectricCyan) }
                item { DrawerRow("Home", Icons.Default.Home, currentScreen == AppScreen.Home) { onNavigate(AppScreen.Home) } }
                item { DrawerRow("Features Hub", Icons.Default.GridView, currentScreen == AppScreen.Features) { onNavigate(AppScreen.Features) } }
                item { DrawerRow("Ultron AI Home", Icons.Default.Dashboard, currentScreen == AppScreen.UltronHome) { onNavigate(AppScreen.UltronHome) } }
                item { DrawerRow("Tasks & Memories", Icons.Default.Psychology, currentScreen == AppScreen.Memories) { onNavigate(AppScreen.Memories) } }
                item { DrawerRow("Chat", Icons.Default.ChatBubble, currentScreen == AppScreen.Chat) { onNavigate(AppScreen.Chat) } }
                item { DrawerRow("Teach ULTRON", Icons.Default.Bolt, currentScreen == AppScreen.RoutineBuilder) { onNavigate(AppScreen.RoutineBuilder) } }

                item { SectionHeader("WORKSPACES", accentColor = NeonMagenta) }
                item { DrawerRow("Deep Research", Icons.Default.TravelExplore, currentScreen == AppScreen.DeepResearch) { onNavigate(AppScreen.DeepResearch) } }
                item { DrawerRow("Website / Coding", Icons.Default.Code, currentScreen == AppScreen.WebsiteCoding) { onNavigate(AppScreen.WebsiteCoding) } }
                item { DrawerRow("Image Studio", Icons.Default.Image, currentScreen == AppScreen.PictureStudio) { onNavigate(AppScreen.PictureStudio) } }
                item { DrawerRow("Whiteboard", Icons.Default.School, currentScreen == AppScreen.StudyWhiteboard) { onNavigate(AppScreen.StudyWhiteboard) } }
                item { DrawerRow("Market Watchlist", Icons.AutoMirrored.Filled.ShowChart, currentScreen == AppScreen.Markets) { onNavigate(AppScreen.Markets) } }
                item { DrawerRow("Files & Documents", Icons.Default.Description, currentScreen == AppScreen.Documents) { onNavigate(AppScreen.Documents) } }
                item { DrawerRow("Marketing", Icons.Default.Campaign, currentScreen == AppScreen.Marketing) { onNavigate(AppScreen.Marketing) } }

                item { SectionHeader("SYSTEM & SMART HOME", accentColor = ElectricCyan) }
                item { DrawerRow("Smart Home (Demo)", Icons.Default.Home, currentScreen == AppScreen.SmartHome) { onNavigate(AppScreen.SmartHome) } }
                item { DrawerRow("Settings", Icons.Default.Settings, currentScreen == AppScreen.Settings) { onNavigate(AppScreen.Settings) } }
                item { DrawerRow("Ultron AI Rules", Icons.Default.Gavel, currentScreen == AppScreen.Rules) { onNavigate(AppScreen.Rules) } }
                item { DrawerRow("PC ⇄ Phone", Icons.Default.Computer, currentScreen == AppScreen.PcPhone) { onNavigate(AppScreen.PcPhone) } }

                item { SectionHeader("SHOWCASE & INFO", accentColor = PendingAmber) }
                item { DrawerRow("ULTRON Showcase", Icons.Default.Web, currentScreen == AppScreen.LandingPage) { onNavigate(AppScreen.LandingPage) } }
                item { DrawerRow("Pricing & License", Icons.Default.Bolt, currentScreen == AppScreen.Upgrade) { onNavigate(AppScreen.Upgrade) } }
                item { DrawerRow("Notifications", Icons.Default.Notifications, currentScreen == AppScreen.Notifications) { onNavigate(AppScreen.Notifications) } }
                item { DrawerRow("Privacy Policy", Icons.Default.PrivacyTip, currentScreen == AppScreen.PrivacyPolicy) { onNavigate(AppScreen.PrivacyPolicy) } }
                item { DrawerRow("Upgrade", Icons.Default.SystemUpdate, selected = false) { showUpgradeDialog = true } }
                item { DrawerRow("About", Icons.Default.Info, currentScreen == AppScreen.About) { onNavigate(AppScreen.About) } }
            }

            HorizontalDivider(color = DividerSubtle)
            Text(
                text = "v5.1.9 • Ultron AI",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    color = TextMuted
                ),
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
            )
        }
    }

    if (showUpgradeDialog) {
        UpgradeCheckDialog(
            currentVersionName = "5.1.9",
            onDismiss = { showUpgradeDialog = false }
        )
    }
}

@Composable
private fun DrawerRow(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) CyanContainer else Color.Transparent,
        border = if (selected) BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.5f)) else null,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) ElectricCyan else TextSecondary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = if (selected) ElectricCyan else TextPrimary,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                )
            )
        }
    }
}

/**
 * Screen 11: Ultron AI Rules
 */
@Composable
fun RulesScreen(
    rules: List<RuleEntity>,
    onAddRule: (String) -> Unit,
    onToggleRule: (RuleEntity) -> Unit,
    onDeleteRule: (RuleEntity) -> Unit,
    contentPadding: PaddingValues = PaddingValues()
) {
    var showAdd by remember { mutableStateOf(false) }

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
                Text(
                    text = "Behavioral Rules Engine",
                    style = MaterialTheme.typography.headlineMedium.copy(color = TextPrimary)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Rules shape how Ultron AI speaks, thinks, prioritizes tasks, and responds in every chat and workflow.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                )
                Spacer(modifier = Modifier.height(14.dp))
                CyberButton(
                    text = "+ Add rule",
                    onClick = { showAdd = true },
                    testTag = "rules_add_button",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        if (rules.isEmpty()) {
            item {
                GlassCard {
                    Text(
                        text = "No rules yet — Ultron AI is running on its defaults.",
                        style = MaterialTheme.typography.bodyLarge.copy(color = TextMuted)
                    )
                }
            }
        } else {
            items(rules, key = { it.id }) { rule ->
                GlassCard(
                    borderColor = if (rule.enabled) ElectricCyan.copy(alpha = 0.45f) else CardStroke
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(rule.text, color = TextPrimary, style = MaterialTheme.typography.bodyLarge)
                            Text(
                                text = if (rule.enabled) "Active in system context" else "Paused",
                                color = if (rule.enabled) CyberGreen else TextMuted,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                        Switch(
                            checked = rule.enabled,
                            onCheckedChange = { onToggleRule(rule) },
                            colors = SwitchDefaults.colors(checkedThumbColor = VoidBlack, checkedTrackColor = ElectricCyan)
                        )
                        IconButton(onClick = { onDeleteRule(rule) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete rule", tint = ReactorCrimson, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }
    }

    if (showAdd) {
        var ruleInput by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            containerColor = SurfaceDark,
            title = { Text("Add Behavioral Rule", color = TextPrimary) },
            text = {
                OutlinedTextField(
                    value = ruleInput,
                    onValueChange = { ruleInput = it },
                    placeholder = { Text("e.g. Always reply in short bullet points", color = TextMuted) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                CyberButton(
                    text = "Save rule",
                    onClick = {
                        onAddRule(ruleInput)
                        showAdd = false
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { showAdd = false }) { Text("Cancel", color = TextSecondary) }
            }
        )
    }
}

/**
 * Productivity Workspace Screen (Markets, Marketing, Documents, Website/Coding, Study/Whiteboard)
 */
@Composable
fun ProductivityToolScreen(
    screen: AppScreen,
    isLoading: Boolean,
    output: String?,
    onRunPrompt: (String) -> Unit,
    onClearOutput: () -> Unit,
    contentPadding: PaddingValues = PaddingValues()
) {
    val defaultPrompt = when (screen) {
        AppScreen.Markets -> "Summarize key tech & AI market watchlists, risks, and portfolio diversification checklist."
        AppScreen.Marketing -> "Create a punchy 7-day social media launch campaign with hooks and CTAs."
        AppScreen.Documents -> "Draft a structured executive brief template with Summary, Key Clauses, and Action Items."
        AppScreen.WebsiteCoding -> "Outline a modern responsive landing page architecture in HTML/CSS/Kotlin with clean UX sections."
        AppScreen.StudyWhiteboard -> "Explain recursion with a simple visual whiteboard diagram and 3 quick practice questions."
        AppScreen.DeepResearch -> "Run a deep research briefing on the top breakthroughs in mobile AI agents: executive summary, key comparisons, and practical takeaways."
        AppScreen.LiveGameCommentary -> "Give energetic live esports commentary and tactical callouts for an intense final-circle squad showdown."
        AppScreen.PictureStudio -> "Design a high-detail futuristic neon poster prompt (lighting, camera lens, palette) plus an engaging Instagram/Facebook post caption."
        else -> "How can Ultron AI help me right now?"
    }
    var prompt by remember(screen) { mutableStateOf(defaultPrompt) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack)
            .padding(contentPadding),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GlassCard(borderColor = NeonMagenta.copy(alpha = 0.45f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = ElectricCyan)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("${screen.title} Workspace", style = MaterialTheme.typography.headlineMedium.copy(color = TextPrimary))
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = prompt,
                    onValueChange = { prompt = it },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Task prompt for Ultron AI") }
                )
                Spacer(modifier = Modifier.height(12.dp))
                CyberButton(
                    text = if (isLoading) "Generating..." else "Run Gemini Agent",
                    enabled = !isLoading,
                    onClick = { onRunPrompt(prompt) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        if (isLoading) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(8.dp)) {
                    CircularProgressIndicator(color = ElectricCyan, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Ultron AI sub-agent is thinking...", color = ElectricCyan)
                }
            }
        }

        if (output != null) {
            item {
                GlassCard(borderColor = ElectricCyan.copy(alpha = 0.5f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(text = "AGENT OUTPUT", isPositive = true)
                        TextButton(onClick = onClearOutput) { Text("Clear", color = TextSecondary) }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(output, color = TextPrimary, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

/**
 * Secondary System & Info Screens (UltronHome, PcPhone, PrivacyPolicy, About, Upgrade, Notifications)
 */
@Composable
fun UltronHomeControlScreen(
    settings: UltronSettingsState,
    rulesCount: Int,
    skillsEnabledCount: Int,
    onNavigate: (AppScreen) -> Unit,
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
        item {
            GlassCard(borderColor = ElectricCyan.copy(alpha = 0.5f)) {
                Text("Central Command Hub", style = MaterialTheme.typography.headlineMedium.copy(color = TextPrimary))
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "Active Rules: $rulesCount • Enabled Skills: $skillsEnabledCount • Mode: ${settings.companionMode}",
                    color = ElectricCyan,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
        val items = listOf(
            Triple("Trained Memories", "Multi-step AI workflows", AppScreen.Memories),
            Triple("Vision Scanner", "Live CameraX & Gemini Vision", AppScreen.Scanner),
            Triple("Skills & Store", "$skillsEnabledCount active playbooks", AppScreen.Skills),
            Triple("PC ⇄ Phone Bridge", if (settings.pcBridgePaired) "Paired" else "Not paired", AppScreen.PcPhone),
            Triple("Ultron AI Rules", "$rulesCount active rules", AppScreen.Rules),
            Triple("Backup & Restore", "Export/Import JSON", AppScreen.Backup)
        )
        items(items) { (t, s, target) ->
            GlassCard(onClick = { onNavigate(target) }) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(t, style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary))
                        Text(s, style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
                    }
                    StatusPill(text = "OPEN", isAccent = true)
                }
            }
        }
    }
}

@Composable
fun PcPhoneBridgeScreen(
    settings: UltronSettingsState,
    onUpdateHost: (String, Boolean) -> Unit,
    contentPadding: PaddingValues = PaddingValues()
) {
    var host by remember(settings.pcHostName) { mutableStateOf(settings.pcHostName) }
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
                StatusPill(
                    text = if (settings.pcBridgePaired) "PAIRED" else "STANDBY",
                    isPositive = settings.pcBridgePaired
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("PC ⇄ Phone Bridge", style = MaterialTheme.typography.headlineMedium.copy(color = TextPrimary))
                Text(
                    "Link your desktop companion hostname to organize clipboard & prompt handoff workflows.",
                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = host,
                    onValueChange = { host = it },
                    label = { Text("PC Hostname / Local IP") },
                    placeholder = { Text("192.168.1.42:8765") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CyberButton(
                        text = if (settings.pcBridgePaired) "Update Pair" else "Pair PC",
                        onClick = { onUpdateHost(host, host.isNotBlank()) },
                        modifier = Modifier.weight(1f)
                    )
                    if (settings.pcBridgePaired) {
                        CyberOutlinedButton(
                            text = "Unpair",
                            onClick = { onUpdateHost("", false) },
                            accentColor = ReactorCrimson
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationsScreen(
    alerts: List<NotificationAlertEntity>,
    onMarkAllRead: () -> Unit,
    onClearAll: () -> Unit,
    contentPadding: PaddingValues = PaddingValues()
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack)
            .padding(contentPadding),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CyberOutlinedButton("Mark all read", onClick = onMarkAllRead, modifier = Modifier.weight(1f))
                CyberOutlinedButton("Clear all", onClick = onClearAll, accentColor = ReactorCrimson, modifier = Modifier.weight(1f))
            }
        }
        if (alerts.isEmpty()) {
            item {
                GlassCard {
                    Text("No notifications right now.", color = TextMuted)
                }
            }
        } else {
            items(alerts, key = { it.id }) { n ->
                GlassCard(borderColor = if (n.unread) ElectricCyan.copy(alpha = 0.55f) else CardStroke) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StatusPill(text = n.category, isPositive = !n.unread, isAccent = n.unread)
                        if (n.unread) Text("NEW", color = ReactorCrimson, style = MaterialTheme.typography.labelSmall)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(n.title, color = TextPrimary, style = MaterialTheme.typography.titleMedium)
                    Text(n.message, color = TextSecondary, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
fun InfoPageScreen(
    screen: AppScreen,
    settings: UltronSettingsState,
    onBoostEnergy: () -> Unit,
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
        item {
            GlassCard(borderColor = ElectricCyan.copy(alpha = 0.45f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    UltronLogoAvatar(size = 48.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(screen.title, style = MaterialTheme.typography.headlineMedium.copy(color = TextPrimary))
                        Text("ULTRON AI // AI ASSISTANT v5.1.9", color = ElectricCyan, style = MaterialTheme.typography.labelSmall)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                when (screen) {
                    AppScreen.PrivacyPolicy -> Text(
                        "Your chats, custom rules, workflow memories, and mood entries are stored privately on your device using Room and DataStore. Camera frames and attachments are only sent to Gemini when you explicitly trigger a chat send or Vision Scan. Ultron AI uses the zero-permission Android Photo Picker instead of broad storage permissions.",
                        color = TextSecondary,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    AppScreen.About -> Text(
                        "Ultron AI v5.1.9 combines Gemini multimodal reasoning, CameraX Vision HUD, TextToSpeech voice profiles, trained workflow memories, customizable behavioral rules, and 25 modular skills inside a cyberpunk dark command center.",
                        color = TextSecondary,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    AppScreen.Upgrade -> {
                        Text(
                            "Current Energy Balance: ${settings.energyBalance} ⚡\nFree Mode Remaining: ${settings.freeModeMinutesLeft}:00 min today",
                            color = TextPrimary,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        PricingTierCard("Free Starter", "₹0 / month", "Daily free minutes • Core Gemini chat • Built-in workflows • Voice replies", false)
                        Spacer(modifier = Modifier.height(8.dp))
                        PricingTierCard("Pro Neural", "₹299 / month", "Extended voice & vision • Deep Research • Custom routines • Weak network lite", true)
                        Spacer(modifier = Modifier.height(8.dp))
                        PricingTierCard("Ultron Ultra", "₹799 / month", "All 25 skills • PC ↔ Phone Bridge • Priority sub-agents • Team reports", false)
                        Spacer(modifier = Modifier.height(12.dp))
                        CyberButton(
                            text = "Activate Neural Energy Boost (+2 ⚡)",
                            onClick = onBoostEnergy,
                            accentColor = com.example.ui.theme.ElectricBlue,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    else -> {}
                }
            }
        }
    }
}

@Composable
private fun PricingTierCard(
    tier: String,
    price: String,
    perks: String,
    highlighted: Boolean
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (highlighted) com.example.ui.theme.BlueContainer else SurfaceElevated,
        border = BorderStroke(
            1.dp,
            if (highlighted) com.example.ui.theme.ElectricBlue else CardStroke
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = tier,
                    color = if (highlighted) com.example.ui.theme.BlueGlow else TextPrimary,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                StatusPill(text = price, isPositive = highlighted, isAccent = !highlighted)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(perks, color = TextSecondary, style = MaterialTheme.typography.bodySmall)
        }
    }
}
