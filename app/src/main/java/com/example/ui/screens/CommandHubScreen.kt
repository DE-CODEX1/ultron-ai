package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.TravelExplore
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Workspaces
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ai.AndroidActionsHelper
import com.example.data.UltronSettingsState
import com.example.ui.AppScreen
import com.example.ui.components.GlassCard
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
import com.example.ui.theme.OrbitronFontFamily
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack

private data class PillarItem(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val features: List<String>,
    val primaryActionLabel: String,
    val targetScreen: AppScreen
)

private data class CapabilityTile(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val onClick: () -> Unit
)

@Composable
fun CommandHubScreen(
    settings: UltronSettingsState,
    rulesCount: Int,
    skillsEnabledCount: Int,
    onNavigate: (AppScreen) -> Unit,
    onSelectPersonality: (String) -> Unit,
    onToggleWeakNetwork: (Boolean) -> Unit,
    onMicClick: () -> Unit,
    onActionFeedback: (String) -> Unit,
    contentPadding: PaddingValues = PaddingValues()
) {
    val context = LocalContext.current
    var expandedPillarIndex by remember { mutableStateOf(0) }

    val pillars = remember {
        listOf(
            PillarItem(
                title = "Talk & Control",
                subtitle = "Real-time voice, calls & hands-free control",
                icon = Icons.Default.RecordVoiceOver,
                features = listOf(
                    "Real-time voice conversation & TTS replies",
                    "Calls answered by voice & driving SMS",
                    "WhatsApp & WA Business workflows",
                    "Full Android control via safe Intents",
                    "Wake word & smart sleep timeout",
                    "Three personalities: Friendly / Pro / Companion"
                ),
                primaryActionLabel = "Open Voice Config",
                targetScreen = AppScreen.UltronConfig
            ),
            PillarItem(
                title = "Sees & Acts",
                subtitle = "Vision HUD, screen share & game commentary",
                icon = Icons.Default.Visibility,
                features = listOf(
                    "Screen & Camera Vision via Gemini",
                    "Live Screen Share / Cast launcher",
                    "Live Game Commentary co-pilot",
                    "Smart Notifications & auto-reply rules"
                ),
                primaryActionLabel = "Launch Vision HUD",
                targetScreen = AppScreen.Scanner
            ),
            PillarItem(
                title = "Does Real Work",
                subtitle = "Code, research, visuals, markets & teaching",
                icon = Icons.Default.Workspaces,
                features = listOf(
                    "Writes its own code & website blueprints",
                    "Deep Research & knowledge synthesis",
                    "Makes & posts picture caption workflows",
                    "Documents, SMTP Email & report templates",
                    "Markets & live watchlist analysis",
                    "Whiteboard interactive teaching"
                ),
                primaryActionLabel = "Open Deep Research",
                targetScreen = AppScreen.DeepResearch
            ),
            PillarItem(
                title = "Yours & Private",
                subtitle = "Guardian security, memory & PC link",
                icon = Icons.Default.Security,
                features = listOf(
                    "Voice Guardian & Touch Guard safety",
                    "Persistent Long-term Memory (on-device)",
                    "Background routines & smart alerts",
                    "Teach it custom automation routines",
                    "PC ↔ Phone Bridge handoff",
                    "Weak network fast-lite AI mode"
                ),
                primaryActionLabel = "Manage Privacy",
                targetScreen = AppScreen.Advanced
            )
        )
    }

    val androidCapabilities = listOf(
        CapabilityTile("Calls & SMS", "Dialer & messages", Icons.Default.Call) {
            onActionFeedback(AndroidActionsHelper.openDialer(context))
        },
        CapabilityTile("WhatsApp", "Open or automate", Icons.Default.Forum) {
            onActionFeedback(AndroidActionsHelper.openWhatsApp(context))
        },
        CapabilityTile("Music & Video", settings.defaultMusicPlayer, Icons.Default.MusicNote) {
            onActionFeedback(AndroidActionsHelper.openMusicApp(context))
        },
        CapabilityTile("Phone Control", "System shortcuts", Icons.Default.PhoneAndroid) {
            onActionFeedback(AndroidActionsHelper.openSystemSettings(context))
        },
        CapabilityTile("Screen & Camera", "Gemini Vision", Icons.Default.CameraAlt) {
            onNavigate(AppScreen.Scanner)
        },
        CapabilityTile("Alarms & Reminders", "Set smart alarm", Icons.Default.Alarm) {
            onActionFeedback(AndroidActionsHelper.openSetAlarm(context))
        },
        CapabilityTile("Notifications", "Alerts & rules", Icons.Default.Notifications) {
            onNavigate(AppScreen.Notifications)
        },
        CapabilityTile("Files & Docs", "Briefs & PDFs", Icons.Default.Description) {
            onNavigate(AppScreen.Documents)
        },
        CapabilityTile("Coding & Websites", "Build & debug", Icons.Default.Code) {
            onNavigate(AppScreen.WebsiteCoding)
        },
        CapabilityTile("Knowledge & Info", "Deep research", Icons.Default.TravelExplore) {
            onNavigate(AppScreen.DeepResearch)
        },
        CapabilityTile("Location & Maps", "Open Maps", Icons.Default.LocationOn) {
            onActionFeedback(AndroidActionsHelper.openMaps(context))
        },
        CapabilityTile("Smart Home", "Routine hub", Icons.Default.Home) {
            onActionFeedback("Smart Home routine ready — configure connectors.")
            onNavigate(AppScreen.Connectors)
        },
        CapabilityTile("Memory", "Long-term flows", Icons.Default.Memory) {
            onNavigate(AppScreen.Memories)
        },
        CapabilityTile("Study Mode", "Whiteboard tutor", Icons.Default.School) {
            onNavigate(AppScreen.StudyWhiteboard)
        },
        CapabilityTile("Task Macros", "Teach routines", Icons.Default.Bolt) {
            onNavigate(AppScreen.Memories)
        },
        CapabilityTile("Personas & Voice", settings.selectedVoiceProfile, Icons.Default.GraphicEq) {
            onNavigate(AppScreen.UltronConfig)
        },
        CapabilityTile("Screen Share", "Cast display", Icons.Default.Cast) {
            onActionFeedback(AndroidActionsHelper.openCastScreenShare(context))
        },
        CapabilityTile("System & Settings", "Full control", Icons.Default.Settings) {
            onNavigate(AppScreen.Settings)
        }
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(VoidBlack, DeepObsidian, VoidBlack)
                )
            )
            .padding(contentPadding)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Hero Banner
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = SurfaceDark,
                    border = BorderStroke(
                        1.dp,
                        Brush.horizontalGradient(
                            listOf(ElectricBlue.copy(alpha = 0.7f), ElectricCyan.copy(alpha = 0.5f))
                        )
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            UltronLogoAvatar(size = 52.dp, ringWidth = 2.dp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "ULTRON AI COMMAND HUB",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        color = BlueGlow,
                                        letterSpacing = 1.2.sp
                                    )
                                )
                                Text(
                                    text = "Just say it — Ultron AI does it",
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            StatusPill(text = "$skillsEnabledCount SKILLS", isAccent = true)
                            StatusPill(text = "$rulesCount RULES", isPositive = true)
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (settings.weakNetworkMode) BlueContainer else SurfaceElevated,
                                border = BorderStroke(
                                    1.dp,
                                    if (settings.weakNetworkMode) ElectricBlue else CardStroke
                                ),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { onToggleWeakNetwork(!settings.weakNetworkMode) }
                                    .testTag("hub_weak_network_chip")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Default.NetworkCheck,
                                        contentDescription = null,
                                        tint = if (settings.weakNetworkMode) BlueGlow else TextMuted,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (settings.weakNetworkMode) "LITE NET ON" else "STD NET",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = if (settings.weakNetworkMode) BlueGlow else TextMuted,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "PERSONALITY MODE",
                            style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            listOf("Friendly", "Professional", "Companion").forEach { mode ->
                                val active = settings.personalityMode == mode
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (active) BlueContainer else SurfaceElevated,
                                    border = BorderStroke(1.dp, if (active) ElectricBlue else CardStroke),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(12.dp))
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
                }
            }

            // 4 Core Capability Pillars
            item {
                SectionHeader("CORE CAPABILITY PILLARS", accentColor = ElectricBlue)
            }

            pillars.forEachIndexed { idx, pillar ->
                item(key = "pillar_${pillar.title}") {
                    val expanded = expandedPillarIndex == idx
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = SurfaceDark,
                        border = BorderStroke(
                            1.dp,
                            if (expanded) ElectricBlue.copy(alpha = 0.65f) else CardStroke
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateContentSize(spring())
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { expandedPillarIndex = if (expanded) -1 else idx }
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = BlueContainer,
                                    border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.4f)),
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = pillar.icon,
                                            contentDescription = null,
                                            tint = BlueGlow,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${idx + 1}. ${pillar.title}",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            color = TextPrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    Text(
                                        text = pillar.subtitle,
                                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                                    )
                                }
                                Icon(
                                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = if (expanded) "Collapse" else "Expand",
                                    tint = BlueGlow
                                )
                            }

                            AnimatedVisibility(visible = expanded) {
                                Column(modifier = Modifier.padding(top = 12.dp)) {
                                    pillar.features.forEach { feat ->
                                        Row(
                                            modifier = Modifier.padding(vertical = 3.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(6.dp)
                                                    .background(ElectricBlue, CircleShape)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = feat,
                                                style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = BlueContainer,
                                        border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.6f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable { onNavigate(pillar.targetScreen) }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = pillar.primaryActionLabel,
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
                    }
                }
            }

            // Latest Updates Section
            item {
                SectionHeader("LATEST UPDATES", accentColor = BlueGlow)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    UpdateChipCard("Deep Research", "Multi-source AI", Icons.Default.TravelExplore) {
                        onNavigate(AppScreen.DeepResearch)
                    }
                    UpdateChipCard("Live Watchlist", "Markets pulse", Icons.AutoMirrored.Filled.ShowChart) {
                        onNavigate(AppScreen.Markets)
                    }
                    UpdateChipCard("Game Commentary", "Live AI coach", Icons.Default.SportsEsports) {
                        onNavigate(AppScreen.LiveGameCommentary)
                    }
                    UpdateChipCard("Whiteboard", "Visual tutor", Icons.Default.Brush) {
                        onNavigate(AppScreen.StudyWhiteboard)
                    }
                    UpdateChipCard("Picture Studio", "Prompt & post", Icons.Default.Palette) {
                        onNavigate(AppScreen.PictureStudio)
                    }
                    UpdateChipCard("Web Builder", "Code sites", Icons.Default.Code) {
                        onNavigate(AppScreen.WebsiteCoding)
                    }
                    UpdateChipCard("PC ↔ Phone", "Device link", Icons.Default.Computer) {
                        onNavigate(AppScreen.PcPhone)
                    }
                }
            }

            // 18 Android Capabilities Grid (2 columns)
            item {
                SectionHeader("ANDROID CAPABILITIES (18)", accentColor = ElectricBlue)
            }

            val rows = androidCapabilities.chunked(2)
            items(rows.size) { rowIdx ->
                val pair = rows[rowIdx]
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    pair.forEach { cap ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = SurfaceDark,
                            border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.28f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(74.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable(onClick = cap.onClick)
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
                                        Icon(
                                            imageVector = cap.icon,
                                            contentDescription = null,
                                            tint = BlueGlow,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = cap.title,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            color = TextPrimary,
                                            fontSize = 12.sp
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = cap.subtitle,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = TextMuted,
                                            fontSize = 10.sp
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            // Pricing / License Teaser Card
            item {
                Spacer(modifier = Modifier.height(4.dp))
                GlassCard(
                    borderColor = ElectricBlue.copy(alpha = 0.55f),
                    containerColor = BlueContainer.copy(alpha = 0.4f),
                    onClick = { onNavigate(AppScreen.Upgrade) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Pricing & License Tiers",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Text(
                                text = "Free Starter • Pro Neural • Ultron Ultra — Energy: ${settings.energyBalance} ⚡",
                                style = MaterialTheme.typography.bodySmall.copy(color = BlueGlow)
                            )
                        }
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "View plans",
                            tint = BlueGlow
                        )
                    }
                }
            }
        }

        // Big Bottom Glowing Blue Action Button
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, VoidBlack.copy(alpha = 0.96f), VoidBlack)
                    )
                )
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Button(
                onClick = onMicClick,
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ElectricBlue,
                    contentColor = VoidBlack
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .shadow(
                        elevation = 16.dp,
                        shape = RoundedCornerShape(18.dp),
                        ambientColor = ElectricBlue,
                        spotColor = BlueGlow
                    )
                    .testTag("hub_primary_voice_cta")
            ) {
                Icon(Icons.Default.Mic, contentDescription = null, modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "LAUNCH ULTRON AI VOICE",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = OrbitronFontFamily,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                )
            }
        }
    }
}

@Composable
private fun UpdateChipCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SurfaceDark,
        border = BorderStroke(1.dp, BlueGlow.copy(alpha = 0.4f)),
        modifier = Modifier
            .width(142.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(icon, contentDescription = null, tint = BlueGlow, modifier = Modifier.size(18.dp))
                Text(
                    text = "NEW",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = CyberGreen,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(color = TextPrimary),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(color = TextMuted, fontSize = 11.sp),
                maxLines = 1
            )
        }
    }
}
