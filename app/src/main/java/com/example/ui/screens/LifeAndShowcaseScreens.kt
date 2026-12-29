package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Speaker
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Workspaces
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.AppScreen
import com.example.ui.components.CyberButton
import com.example.ui.components.CyberOutlinedButton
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
import com.example.ui.theme.OrbitronFontFamily
import com.example.ui.theme.PendingAmber
import com.example.ui.theme.ReactorCrimson
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack

private data class SmartDeviceItem(
    val id: String,
    val name: String,
    val room: String,
    val icon: ImageVector,
    val isOn: Boolean
)

@Composable
fun SmartHomeScreen(
    contentPadding: PaddingValues = PaddingValues()
) {
    val devices = remember {
        mutableStateListOf(
            SmartDeviceItem("lights", "Studio Lights", "Living Room", Icons.Default.Lightbulb, true),
            SmartDeviceItem("tv", "Smart OLED TV", "Living Room", Icons.Default.Tv, false),
            SmartDeviceItem("ac", "Air Conditioner", "Bedroom", Icons.Default.AcUnit, true),
            SmartDeviceItem("speakers", "Spatial Speakers", "Desk", Icons.Default.Speaker, false),
            SmartDeviceItem("locks", "Front Door Lock", "Entrance", Icons.Default.Lock, true),
            SmartDeviceItem("sensors", "Motion Sensors", "Hallway", Icons.Default.Sensors, true)
        )
    }
    var acTemp by remember { mutableFloatStateOf(22f) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack)
            .padding(contentPadding),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GlassCard(borderColor = PendingAmber.copy(alpha = 0.65f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Smart Home Control", style = MaterialTheme.typography.headlineMedium.copy(color = TextPrimary))
                    StatusPill(text = "DEMO MODE", isPositive = false, isAccent = false)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "Simulated device states for preview. Real hardware control requires connecting Home Assistant, Google Home, or Matter.",
                    color = PendingAmber,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        items(devices.size) { idx ->
            val d = devices[idx]
            GlassCard(
                borderColor = if (d.isOn) ElectricBlue.copy(alpha = 0.6f) else CardStroke
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (d.isOn) BlueContainer else SurfaceElevated,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(d.icon, contentDescription = d.name, tint = if (d.isOn) BlueGlow else TextMuted, modifier = Modifier.size(22.dp))
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(d.name, color = TextPrimary, style = MaterialTheme.typography.titleMedium)
                        Text("${d.room} • ${if (d.isOn) "Active" else "Standby"}", color = TextSecondary, style = MaterialTheme.typography.bodySmall)
                    }
                    Switch(
                        checked = d.isOn,
                        onCheckedChange = { checked -> devices[idx] = d.copy(isOn = checked) },
                        colors = SwitchDefaults.colors(checkedThumbColor = VoidBlack, checkedTrackColor = ElectricBlue)
                    )
                }
                if (d.id == "ac" && d.isOn) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Target Temp: ${acTemp.toInt()}°C", color = BlueGlow, style = MaterialTheme.typography.labelSmall)
                    Slider(
                        value = acTemp,
                        onValueChange = { acTemp = it },
                        valueRange = 16f..30f,
                        colors = SliderDefaults.colors(thumbColor = ElectricCyan, activeTrackColor = ElectricBlue)
                    )
                }
            }
        }
    }
}

@Composable
fun RoutineBuilderScreen(
    onSaveWorkflow: (title: String, stepsCount: Int, description: String) -> Unit,
    onSavedToast: (String) -> Unit,
    contentPadding: PaddingValues = PaddingValues()
) {
    var title by remember { mutableStateOf("Good Morning") }
    var triggerPhrase by remember { mutableStateOf("When I say 'Good Morning'") }
    val steps = remember {
        mutableStateListOf("Read weather forecast", "Summarize unread alerts", "Start focus playlist")
    }
    var newStep by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack)
            .padding(contentPadding),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GlassCard(borderColor = ElectricBlue.copy(alpha = 0.55f)) {
                Text("Teach ULTRON Routines", style = MaterialTheme.typography.headlineMedium.copy(color = TextPrimary))
                Text(
                    "Build visual connected-node workflows saved permanently to Tasks & Memories.",
                    color = TextSecondary,
                    style = MaterialTheme.typography.bodySmall
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CyberOutlinedButton(
                        text = "Good Morning",
                        onClick = {
                            title = "Good Morning"
                            triggerPhrase = "When I say 'Good Morning'"
                            steps.clear()
                            steps.addAll(listOf("Read weather forecast", "Summarize unread alerts", "Start focus playlist"))
                        },
                        modifier = Modifier.weight(1f)
                    )
                    CyberOutlinedButton(
                        text = "Arrive Home",
                        onClick = {
                            title = "Arrive Home"
                            triggerPhrase = "When I say 'I am home'"
                            steps.clear()
                            steps.addAll(listOf("Toggle evening lighting (demo)", "Switch phone to Wi-Fi reminder", "Read evening briefing"))
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        item {
            GlassCard(borderColor = ElectricCyan.copy(alpha = 0.45f)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Routine Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = triggerPhrase,
                    onValueChange = { triggerPhrase = it },
                    label = { Text("Trigger (WHEN I SAY)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Visual Node Flow
        item {
            SectionHeader("VISUAL WORKFLOW NODES", accentColor = BlueGlow)
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = BlueContainer,
                border = BorderStroke(1.dp, ElectricBlue),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Bolt, contentDescription = null, tint = ElectricCyan)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("TRIGGER: $triggerPhrase", color = TextPrimary, style = MaterialTheme.typography.titleMedium)
                }
            }
        }

        items(steps.size) { idx ->
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.ArrowDownward, contentDescription = null, tint = BlueGlow, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.height(4.dp))
                GlassCard(borderColor = ElectricBlue.copy(alpha = 0.4f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("STEP ${idx + 1}: ${steps[idx]}", color = TextPrimary, modifier = Modifier.weight(1f))
                        Text(
                            "Remove",
                            color = ReactorCrimson,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier
                                .clickable { steps.removeAt(idx) }
                                .padding(8.dp)
                        )
                    }
                }
            }
        }

        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = newStep,
                    onValueChange = { newStep = it },
                    placeholder = { Text("Add action step...", color = TextMuted) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = {
                        if (newStep.isNotBlank()) {
                            steps.add(newStep.trim())
                            newStep = ""
                        }
                    }
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add step", tint = ElectricCyan)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            CyberButton(
                text = "Save Routine to Tasks",
                enabled = title.isNotBlank() && steps.isNotEmpty(),
                onClick = {
                    val desc = "Trigger: $triggerPhrase. Steps: ${steps.joinToString(" -> ")}"
                    onSaveWorkflow(title, steps.size, desc)
                    onSavedToast("Routine '$title' saved!")
                },
                accentColor = ElectricBlue,
                modifier = Modifier.fillMaxWidth(),
                testTag = "routine_save_button"
            )
        }
    }
}

private data class WatchlistTicker(
    val symbol: String,
    val name: String,
    val price: String,
    val changePct: String,
    val positive: Boolean,
    val series: List<Float>
)

@Composable
fun MarketWatchlistScreen(
    isLoading: Boolean,
    output: String?,
    onAnalyzeWatchlist: (String) -> Unit,
    contentPadding: PaddingValues = PaddingValues()
) {
    var query by remember { mutableStateOf("") }
    val alertsEnabled = remember { mutableStateListOf("NVDA", "BTC") }

    val tickers = remember {
        listOf(
            WatchlistTicker("NIFTY 50", "India Index", "24,812.40", "+0.62%", true, listOf(24.1f, 24.3f, 24.2f, 24.6f, 24.5f, 24.8f)),
            WatchlistTicker("NVDA", "NVIDIA Corp", "$142.30", "+2.18%", true, listOf(136f, 138f, 137f, 140f, 141f, 142.3f)),
            WatchlistTicker("GOOGL", "Alphabet Inc", "$191.50", "+1.04%", true, listOf(188f, 189f, 188.5f, 190f, 190.8f, 191.5f)),
            WatchlistTicker("BTC", "Bitcoin", "$96,420", "-0.85%", false, listOf(98f, 97.6f, 97.9f, 96.8f, 97.1f, 96.4f)),
            WatchlistTicker("ETH", "Ethereum", "$3,410", "+0.44%", true, listOf(3320f, 3360f, 3340f, 3390f, 3380f, 3410f))
        )
    }

    val filtered = tickers.filter {
        query.isBlank() || it.symbol.contains(query, true) || it.name.contains(query, true)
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
            GlassCard(borderColor = PendingAmber.copy(alpha = 0.6f)) {
                StatusPill(text = "INFORMATIONAL • DEMO PRICES", isPositive = false, isAccent = false)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "Simulated market snapshots for informational overview only — not financial advice or live exchange execution.",
                    color = PendingAmber,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = BlueGlow) },
                placeholder = { Text("Search ticker (NVDA, BTC, NIFTY...)", color = TextMuted) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        items(filtered.size) { idx ->
            val t = filtered[idx]
            val hasAlert = t.symbol in alertsEnabled
            GlassCard(borderColor = if (t.positive) CyberGreen.copy(alpha = 0.4f) else ReactorCrimson.copy(alpha = 0.4f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(t.symbol, color = TextPrimary, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        Text(t.name, color = TextMuted, style = MaterialTheme.typography.bodySmall)
                    }
                    // Sparkline
                    Canvas(modifier = Modifier.width(68.dp).height(28.dp)) {
                        val minV = t.series.minOrNull() ?: 0f
                        val maxV = t.series.maxOrNull() ?: 1f
                        val range = (maxV - minV).coerceAtLeast(0.01f)
                        val path = Path()
                        t.series.forEachIndexed { i, v ->
                            val x = size.width * i / (t.series.size - 1).coerceAtLeast(1)
                            val y = size.height * (1f - (v - minV) / range)
                            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                        }
                        drawPath(
                            path = path,
                            color = if (t.positive) CyberGreen else ReactorCrimson,
                            style = Stroke(width = 2.dp.toPx())
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(horizontalAlignment = Alignment.End) {
                        Text(t.price, color = TextPrimary, style = MaterialTheme.typography.titleMedium)
                        Text(
                            t.changePct,
                            color = if (t.positive) CyberGreen else ReactorCrimson,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                    IconButton(
                        onClick = {
                            if (hasAlert) alertsEnabled.remove(t.symbol) else alertsEnabled.add(t.symbol)
                        }
                    ) {
                        Icon(
                            Icons.Default.NotificationsActive,
                            contentDescription = "Toggle alert for ${t.symbol}",
                            tint = if (hasAlert) PendingAmber else TextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        item {
            CyberButton(
                text = if (isLoading) "Analyzing..." else "Ask Gemini Watchlist Insight",
                enabled = !isLoading,
                onClick = {
                    onAnalyzeWatchlist("Provide a balanced, informational (non-financial-advice) overview of key risks and macro trends watching tech equities (NVDA, GOOGL), NIFTY 50, and crypto (BTC, ETH).")
                },
                accentColor = ElectricBlue,
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (output != null) {
            item {
                GlassCard(borderColor = ElectricBlue.copy(alpha = 0.5f)) {
                    StatusPill(text = "INFORMATIONAL BRIEF", isAccent = true)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(output, color = TextPrimary, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@Composable
fun LandingPageScreen(
    onOpenHome: () -> Unit,
    onOpenFeatures: () -> Unit,
    onOpenScreen: (AppScreen) -> Unit,
    contentPadding: PaddingValues = PaddingValues()
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(VoidBlack, DeepObsidian, VoidBlack)))
            .padding(contentPadding),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = SurfaceDark,
                border = BorderStroke(
                    1.dp,
                    Brush.horizontalGradient(listOf(ElectricBlue, ElectricCyan, ElectricBlue))
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    UltronLogoAvatar(size = 86.dp, ringWidth = 3.dp)
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "ULTRON AI",
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontFamily = OrbitronFontFamily,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Just say it — ULTRON AI does it.",
                        color = BlueGlow,
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    CyberButton(
                        text = "Get ULTRON AI for Android",
                        onClick = onOpenHome,
                        accentColor = ElectricBlue,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "landing_get_app_cta"
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    CyberOutlinedButton(
                        text = "Explore Features",
                        onClick = onOpenFeatures,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        item {
            SectionHeader("4 CORE PILLARS", accentColor = ElectricBlue)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                PillarPreviewRow("Talk & Control", "Voice, calls, WhatsApp & 3 AI personalities", Icons.Default.RecordVoiceOver) { onOpenFeatures() }
                PillarPreviewRow("Sees & Acts", "CameraX vision, screen share & game coach", Icons.Default.Visibility) { onOpenScreen(AppScreen.Scanner) }
                PillarPreviewRow("Does Real Work", "Coding IDE, Deep Research, Whiteboard & Docs", Icons.Default.Workspaces) { onOpenScreen(AppScreen.DeepResearch) }
                PillarPreviewRow("Yours & Private", "Voice Guardian, Teach Routines & PC Link", Icons.Default.Security) { onOpenScreen(AppScreen.RoutineBuilder) }
            }
        }

        item {
            SectionHeader("LATEST UPDATES", accentColor = CyberGreen)
            GlassCard(borderColor = ElectricCyan.copy(alpha = 0.45f)) {
                Text("v5.2 — Electric Blue Command Suite", color = TextPrimary, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Added 5-tab navigation, Interactive Whiteboard, 5-stage Deep Research, Coding Workspace, Teach ULTRON node builder, Smart Home demo panel, Market Watchlist, and live network status monitor.",
                    color = TextSecondary,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun PillarPreviewRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    GlassCard(borderColor = ElectricBlue.copy(alpha = 0.4f), onClick = onClick) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(BlueContainer, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = BlueGlow, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = TextPrimary, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, color = TextSecondary, style = MaterialTheme.typography.bodySmall)
            }
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = BlueGlow)
        }
    }
}
