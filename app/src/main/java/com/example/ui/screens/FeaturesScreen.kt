package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Cast
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.TravelExplore
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Web
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.ai.AndroidActionsHelper
import com.example.ai.NetworkStatus
import com.example.data.UltronSettingsState
import com.example.ui.AppScreen
import com.example.ui.components.GlassCard
import com.example.ui.components.NeonToggleRow
import com.example.ui.components.NetworkStatusPill
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.UltronLogoAvatar
import com.example.ui.theme.BlueContainer
import com.example.ui.theme.BlueGlow
import com.example.ui.theme.CardStroke
import com.example.ui.theme.CyberGreen
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.PendingAmber
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack

private enum class FeatureTab(val label: String) {
    Talk("Talk"),
    Vision("Vision"),
    Work("Work"),
    Private("Private"),
    Phone("Phone")
}

private data class FeatureRowItem(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val badge: String? = null,
    val badgePositive: Boolean = false,
    val badgeAccent: Boolean = true,
    val onClick: () -> Unit
)

@Composable
fun FeaturesScreen(
    settings: UltronSettingsState,
    networkStatus: NetworkStatus,
    rulesCount: Int,
    skillsEnabledCount: Int,
    onNavigate: (AppScreen) -> Unit,
    onSelectPersonality: (String) -> Unit,
    onToggleWakeWord: (Boolean) -> Unit,
    onToggleVoiceGuardian: (Boolean) -> Unit,
    onToggleWeakNetwork: (Boolean) -> Unit,
    onMicClick: () -> Unit,
    onActionFeedback: (String) -> Unit,
    contentPadding: PaddingValues = PaddingValues()
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableStateOf(FeatureTab.Talk) }

    val cameraGranted = remember(context) {
        ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
    }
    val micGranted = remember(context) {
        ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
    }
    val notifGranted = remember(context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }
    val listenerEnabled = remember(context) { isNotificationListenerEnabled(context) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(VoidBlack, DeepObsidian, VoidBlack)))
            .padding(contentPadding)
    ) {
        // Header status strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "CAPABILITY MATRIX",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        color = BlueGlow,
                        letterSpacing = 1.4.sp
                    )
                )
                Text(
                    text = "Just say it — Ultron AI does it.",
                    style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary)
                )
            }
            NetworkStatusPill(status = networkStatus)
        }

        // Category Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FeatureTab.entries.forEach { tab ->
                val active = tab == selectedTab
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (active) ElectricBlue else SurfaceDark,
                    border = BorderStroke(1.dp, if (active) ElectricCyan else CardStroke),
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(50))
                        .clickable { selectedTab = tab }
                        .testTag("features_tab_${tab.name.lowercase()}")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 18.dp)
                    ) {
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = if (active) VoidBlack else TextSecondary,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                            )
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        AnimatedContent(targetState = selectedTab, label = "features_tab_content", modifier = Modifier.weight(1f)) { tab ->
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 116.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                when (tab) {
                    FeatureTab.Talk -> {
                        item {
                            SectionHeader("AI PERSONALITIES & VOICE MODES", accentColor = ElectricBlue)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                PersonalityAvatarCard(
                                    name = "Focus",
                                    tagline = "Crisp & direct",
                                    ringColors = listOf(ElectricBlue, ElectricCyan),
                                    selected = settings.personalityMode.equals("Focus", true),
                                    modifier = Modifier.weight(1f),
                                    onClick = { onSelectPersonality("Focus") }
                                )
                                PersonalityAvatarCard(
                                    name = "Friendly",
                                    tagline = "Warm & casual",
                                    ringColors = listOf(CyberGreen, ElectricCyan),
                                    selected = settings.personalityMode.equals("Friendly", true),
                                    modifier = Modifier.weight(1f),
                                    onClick = { onSelectPersonality("Friendly") }
                                )
                                PersonalityAvatarCard(
                                    name = "Professional",
                                    tagline = "Executive tone",
                                    ringColors = listOf(NeonMagenta, ElectricBlue),
                                    selected = settings.personalityMode.equals("Professional", true),
                                    modifier = Modifier.weight(1f),
                                    onClick = { onSelectPersonality("Professional") }
                                )
                            }
                        }
                        item {
                            SectionHeader("TALK & CONTROL", accentColor = BlueGlow)
                            GlassCard(borderColor = ElectricBlue.copy(alpha = 0.45f)) {
                                NeonToggleRow(
                                    title = "Wake Word & Smart Sleep",
                                    subtitle = if (settings.autoStartWakeWord) "Standby trigger active (background demo)" else "Manual push-to-talk only",
                                    checked = settings.autoStartWakeWord,
                                    onCheckedChange = onToggleWakeWord,
                                    testTag = "feature_wake_word_toggle"
                                )
                            }
                        }
                        val talkItems = listOf(
                            FeatureRowItem(
                                "Real-time Voice",
                                "Live speech input + Ultron voice reply",
                                Icons.Default.Mic,
                                badge = if (micGranted) "Allowed" else "Needs permission",
                                badgePositive = micGranted,
                                onClick = onMicClick
                            ),
                            FeatureRowItem(
                                "Calls Answered by Voice",
                                "Opens dialer; full call-screening requires default phone role",
                                Icons.Default.Call,
                                badge = "Intent Ready",
                                onClick = { onActionFeedback(AndroidActionsHelper.openDialer(context)) }
                            ),
                            FeatureRowItem(
                                "SMS Composer",
                                "Draft and send SMS hands-free",
                                Icons.Default.Message,
                                badge = "Intent Ready",
                                onClick = { onActionFeedback(AndroidActionsHelper.openSmsComposer(context)) }
                            ),
                            FeatureRowItem(
                                "WhatsApp & WA Business",
                                "Quick launch & report templates",
                                Icons.Default.Forum,
                                badge = "Groups",
                                onClick = { onNavigate(AppScreen.GroupsReports) }
                            ),
                            FeatureRowItem(
                                "Voice & Persona Matrix",
                                "Current: ${settings.selectedVoiceProfile} (${settings.selectedVoiceVariant})",
                                Icons.Default.GraphicEq,
                                badge = "Configure",
                                onClick = { onNavigate(AppScreen.UltronConfig) }
                            )
                        )
                        items(talkItems.size) { FeatureActionCard(talkItems[it]) }
                    }

                    FeatureTab.Vision -> {
                        item {
                            SectionHeader("PERMISSION HEALTH", accentColor = ElectricCyan)
                            GlassCard(borderColor = ElectricBlue.copy(alpha = 0.4f)) {
                                PermissionStatusLine("Camera Access", cameraGranted)
                                Spacer(modifier = Modifier.height(6.dp))
                                PermissionStatusLine("Microphone Access", micGranted)
                                Spacer(modifier = Modifier.height(6.dp))
                                PermissionStatusLine("Notifications", notifGranted)
                                Spacer(modifier = Modifier.height(6.dp))
                                PermissionStatusLine("Notification Listener (Auto-reply)", listenerEnabled)
                            }
                        }
                        item { SectionHeader("SEES & ACTS", accentColor = BlueGlow) }
                        val visionItems = listOf(
                            FeatureRowItem(
                                "Camera Vision Scanner",
                                "Point camera at objects, notes, or errors",
                                Icons.Default.CameraAlt,
                                badge = if (cameraGranted) "Allowed" else "Needs permission",
                                badgePositive = cameraGranted,
                                onClick = { onNavigate(AppScreen.Scanner) }
                            ),
                            FeatureRowItem(
                                "Screen Vision",
                                "Upload a screenshot in Chat for Gemini analysis",
                                Icons.Default.Visibility,
                                badge = "Photo Picker",
                                onClick = { onNavigate(AppScreen.Chat) }
                            ),
                            FeatureRowItem(
                                "Live Screen Share",
                                "Opens Android Cast / Display Mirroring",
                                Icons.Default.Cast,
                                badge = "System Cast",
                                onClick = { onActionFeedback(AndroidActionsHelper.openCastScreenShare(context)) }
                            ),
                            FeatureRowItem(
                                "Live Game Commentary",
                                "AI esports callouts & clutch coaching",
                                Icons.Default.SportsEsports,
                                badge = "Open",
                                onClick = { onNavigate(AppScreen.LiveGameCommentary) }
                            ),
                            FeatureRowItem(
                                "Notification Reading & Auto-reply",
                                "Requires Android Notification Access toggle",
                                Icons.Default.Notifications,
                                badge = if (listenerEnabled) "Allowed" else "Needs permission",
                                badgePositive = listenerEnabled,
                                onClick = { onActionFeedback(AndroidActionsHelper.openNotificationSettings(context)) }
                            )
                        )
                        items(visionItems.size) { FeatureActionCard(visionItems[it]) }
                    }

                    FeatureTab.Work -> {
                        item { SectionHeader("DOES REAL WORK", accentColor = ElectricBlue) }
                        val workItems = listOf(
                            FeatureRowItem(
                                "Coding Workspace",
                                "Prompt, Code Editor, Preview & File tree",
                                Icons.Default.Code,
                                badge = "LIVE AI",
                                badgePositive = true,
                                onClick = { onNavigate(AppScreen.WebsiteCoding) }
                            ),
                            FeatureRowItem(
                                "Deep Research",
                                "5-stage research pipeline + shareable report",
                                Icons.Default.TravelExplore,
                                badge = "LIVE AI",
                                badgePositive = true,
                                onClick = { onNavigate(AppScreen.DeepResearch) }
                            ),
                            FeatureRowItem(
                                "Image Studio",
                                "Real Gemini image synthesis (Blaze required)",
                                Icons.Default.Image,
                                badge = "STUDIO",
                                onClick = { onNavigate(AppScreen.PictureStudio) }
                            ),
                            FeatureRowItem(
                                "Whiteboard Teaching",
                                "Draw diagrams & ask Ultron to explain",
                                Icons.Default.Brush,
                                badge = "Canvas",
                                onClick = { onNavigate(AppScreen.StudyWhiteboard) }
                            ),
                            FeatureRowItem(
                                "Files & Documents",
                                "Draft executive briefs & structured docs",
                                Icons.Default.Description,
                                badge = "Workspace",
                                onClick = { onNavigate(AppScreen.Documents) }
                            ),
                            FeatureRowItem(
                                "Market Watchlist",
                                "Sparklines & alerts (informational demo prices)",
                                Icons.AutoMirrored.Filled.ShowChart,
                                badge = "DEMO PRICES",
                                badgeAccent = false,
                                onClick = { onNavigate(AppScreen.Markets) }
                            ),
                            FeatureRowItem(
                                "Email & SMTP",
                                "Configure outgoing SMTP draft checks",
                                Icons.Default.Email,
                                badge = "Config",
                                onClick = { onNavigate(AppScreen.EmailSettings) }
                            )
                        )
                        items(workItems.size) { FeatureActionCard(workItems[it]) }
                    }

                    FeatureTab.Private -> {
                        item {
                            SectionHeader("SECURITY & NETWORK", accentColor = CyberGreen)
                            GlassCard(borderColor = ElectricBlue.copy(alpha = 0.45f)) {
                                NeonToggleRow(
                                    title = "Voice Guardian",
                                    subtitle = "Local safety confirmation flag before sensitive commands",
                                    checked = settings.voiceGuardianEnabled,
                                    onCheckedChange = onToggleVoiceGuardian,
                                    testTag = "feature_voice_guardian_toggle"
                                )
                                NeonToggleRow(
                                    title = "Weak Network Lite Mode",
                                    subtitle = "Routes Gemini calls to faster low-bandwidth model",
                                    checked = settings.weakNetworkMode,
                                    onCheckedChange = onToggleWeakNetwork,
                                    testTag = "feature_weak_network_toggle"
                                )
                            }
                        }
                        item { SectionHeader("YOURS & PRIVATE", accentColor = BlueGlow) }
                        val privateItems = listOf(
                            FeatureRowItem(
                                "Teach ULTRON Routines",
                                "Visual connected-node workflow builder",
                                Icons.Default.Bolt,
                                badge = "Builder",
                                badgePositive = true,
                                onClick = { onNavigate(AppScreen.RoutineBuilder) }
                            ),
                            FeatureRowItem(
                                "Persistent Memory",
                                "$rulesCount rules • $skillsEnabledCount skills active",
                                Icons.Default.Memory,
                                badge = "On-Device",
                                badgePositive = true,
                                onClick = { onNavigate(AppScreen.Memories) }
                            ),
                            FeatureRowItem(
                                "PC ↔ Phone Link",
                                if (settings.pcBridgePaired) "Paired: ${settings.pcHostName}" else "Standby • not paired",
                                Icons.Default.Computer,
                                badge = if (settings.pcBridgePaired) "Paired" else "Setup",
                                badgePositive = settings.pcBridgePaired,
                                onClick = { onNavigate(AppScreen.PcPhone) }
                            ),
                            FeatureRowItem(
                                "ULTRON AI Home",
                                "Central command dashboard & quick pillars",
                                Icons.Default.Home,
                                badge = "Hub",
                                onClick = { onNavigate(AppScreen.UltronHome) }
                            ),
                            FeatureRowItem(
                                "Pricing & License",
                                "Starter, Pro Neural & Ultron Ultra overview",
                                Icons.Default.AutoAwesome,
                                badge = "${settings.energyBalance} ⚡",
                                onClick = { onNavigate(AppScreen.Upgrade) }
                            ),
                            FeatureRowItem(
                                "ULTRON Showcase Page",
                                "Product hero, pillars & latest updates",
                                Icons.Default.Web,
                                badge = "Showcase",
                                onClick = { onNavigate(AppScreen.LandingPage) }
                            )
                        )
                        items(privateItems.size) { FeatureActionCard(privateItems[it]) }
                    }

                    FeatureTab.Phone -> {
                        item { SectionHeader("18 ANDROID CAPABILITIES", accentColor = ElectricBlue) }
                        val capabilities = listOf(
                            Triple("Calls & SMS", "Dialer intent", Icons.Default.Call) to { onActionFeedback(AndroidActionsHelper.openDialer(context)) },
                            Triple("WhatsApp", "Open app", Icons.Default.Forum) to { onActionFeedback(AndroidActionsHelper.openWhatsApp(context)) },
                            Triple("Music & Video", settings.defaultMusicPlayer, Icons.Default.MusicNote) to { onActionFeedback(AndroidActionsHelper.openMusicApp(context)) },
                            Triple("Phone Control", "System settings", Icons.Default.PhoneAndroid) to { onActionFeedback(AndroidActionsHelper.openSystemSettings(context)) },
                            Triple("Screen & Camera", "Vision HUD", Icons.Default.CameraAlt) to { onNavigate(AppScreen.Scanner) },
                            Triple("Alarms", "Set alarm intent", Icons.Default.Alarm) to { onActionFeedback(AndroidActionsHelper.openSetAlarm(context)) },
                            Triple("Notifications", "Alerts center", Icons.Default.Notifications) to { onNavigate(AppScreen.Notifications) },
                            Triple("Files & Docs", "Briefs workspace", Icons.Default.Description) to { onNavigate(AppScreen.Documents) },
                            Triple("Coding", "Editor & preview", Icons.Default.Code) to { onNavigate(AppScreen.WebsiteCoding) },
                            Triple("Deep Research", "5-stage agent", Icons.Default.TravelExplore) to { onNavigate(AppScreen.DeepResearch) },
                            Triple("Location & Maps", "Open Maps", Icons.Default.LocationOn) to { onActionFeedback(AndroidActionsHelper.openMaps(context)) },
                            Triple("Smart Home", "DEMO MODE", Icons.Default.Home) to { onNavigate(AppScreen.SmartHome) },
                            Triple("Memory", "Saved tasks", Icons.Default.Memory) to { onNavigate(AppScreen.Memories) },
                            Triple("Whiteboard", "Study tutor", Icons.Default.School) to { onNavigate(AppScreen.StudyWhiteboard) },
                            Triple("Teach Routines", "Visual nodes", Icons.Default.Bolt) to { onNavigate(AppScreen.RoutineBuilder) },
                            Triple("Voice Modes", settings.selectedVoiceProfile, Icons.Default.RecordVoiceOver) to { onNavigate(AppScreen.UltronConfig) },
                            Triple("Screen Share", "Cast display", Icons.Default.Cast) to { onActionFeedback(AndroidActionsHelper.openCastScreenShare(context)) },
                            Triple("Settings", "Full control", Icons.Default.Settings) to { onNavigate(AppScreen.Settings) }
                        )
                        val rows = capabilities.chunked(2)
                        items(rows.size) { rowIdx ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                rows[rowIdx].forEach { (meta, action) ->
                                    val (title, sub, icon) = meta
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = SurfaceDark,
                                        border = BorderStroke(
                                            1.dp,
                                            if (sub == "DEMO MODE") PendingAmber.copy(alpha = 0.5f)
                                            else ElectricBlue.copy(alpha = 0.35f)
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(74.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .clickable(onClick = action)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(horizontal = 12.dp, vertical = 10.dp),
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
                                                Text(title, color = TextPrimary, style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                Text(
                                                    sub,
                                                    color = if (sub == "DEMO MODE") PendingAmber else TextMuted,
                                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }
                                if (rows[rowIdx].size == 1) Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PersonalityAvatarCard(
    name: String,
    tagline: String,
    ringColors: List<Color>,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (selected) BlueContainer else SurfaceDark,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            brush = Brush.linearGradient(if (selected) ringColors else listOf(CardStroke, CardStroke))
        ),
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("personality_${name.lowercase()}")
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(Brush.sweepGradient(ringColors + ringColors.first()), CircleShape)
                    .padding(2.5.dp)
                    .clip(CircleShape)
                    .background(VoidBlack),
                contentAlignment = Alignment.Center
            ) {
                UltronLogoAvatar(size = 36.dp, ringWidth = 0.dp)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = name,
                style = MaterialTheme.typography.labelLarge.copy(
                    color = if (selected) TextPrimary else TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = tagline,
                style = MaterialTheme.typography.bodySmall.copy(color = TextMuted, fontSize = 9.sp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun FeatureActionCard(item: FeatureRowItem) {
    GlassCard(
        borderColor = ElectricBlue.copy(alpha = 0.35f),
        onClick = item.onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = BlueContainer,
                border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.4f)),
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(item.icon, contentDescription = item.title, tint = BlueGlow, modifier = Modifier.size(20.dp))
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(item.title, color = TextPrimary, style = MaterialTheme.typography.titleMedium)
                Text(item.subtitle, color = TextSecondary, style = MaterialTheme.typography.bodySmall)
            }
            Spacer(modifier = Modifier.width(8.dp))
            if (item.badge != null) {
                StatusPill(
                    text = item.badge,
                    isPositive = item.badgePositive,
                    isAccent = !item.badgePositive && item.badgeAccent
                )
            } else {
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = BlueGlow, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun PermissionStatusLine(label: String, granted: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = TextPrimary, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
        StatusPill(
            text = if (granted) "Allowed" else "Needs permission",
            isPositive = granted,
            isAccent = false
        )
    }
}

private fun isNotificationListenerEnabled(context: Context): Boolean {
    val flat = Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners") ?: return false
    return flat.contains(context.packageName)
}
