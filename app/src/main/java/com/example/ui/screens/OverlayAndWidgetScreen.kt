package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.overlay.FloatingOrbService
import com.example.overlay.OverlayPermissionHelper
import com.example.overlay.UltronOrbState
import com.example.overlay.UltronOrbView
import com.example.overlay.UltronOverlayController
import com.example.overlay.UltronStateNotifier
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
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.OrbitronFontFamily
import com.example.ui.theme.PendingAmber
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack

/**
 * Hosts the upgraded native glass-core UltronOrbView directly in Jetpack Compose
 * so the in-app preview matches FloatingOrbService pixel-for-pixel across all 6 states.
 */
@Composable
fun UltronOrbPainter(
    state: UltronOrbState,
    size: Dp = 180.dp,
    modifier: Modifier = Modifier,
    onTap: (() -> Unit)? = null
) {
    AndroidView(
        factory = { ctx ->
            UltronOrbView(ctx).apply {
                ultronState = state
                onOrbTap = onTap
            }
        },
        update = { view ->
            view.ultronState = state
            view.onOrbTap = onTap
        },
        modifier = modifier.size(size)
    )
}

@Composable
fun OverlayAndWidgetScreen(
    onToast: (String) -> Unit,
    contentPadding: PaddingValues = PaddingValues()
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val orbState by UltronStateNotifier.state.collectAsStateWithLifecycle()
    val overlayRunning by UltronStateNotifier.overlayRunning.collectAsStateWithLifecycle()
    var canDrawOverlay by remember { mutableStateOf(OverlayPermissionHelper.canDrawOverlays(context)) }
    val pinSupported = remember(context) { OverlayPermissionHelper.isPinWidgetSupported(context) }

    // Re-check overlay permission whenever user returns from Android Settings
    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                canDrawOverlay = OverlayPermissionHelper.canDrawOverlays(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(VoidBlack, DeepObsidian, VoidBlack)))
            .padding(contentPadding),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Live UltronOrbPainter Preview & State Sync
        item {
            GlassCard(borderColor = Color(orbState.colorHex).copy(alpha = 0.6f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Live Orb Painter",
                        style = MaterialTheme.typography.headlineMedium.copy(color = TextPrimary)
                    )
                    StatusPill(
                        text = orbState.label,
                        isPositive = orbState == UltronOrbState.SPEAKING || orbState == UltronOrbState.COMPLETED || orbState == UltronOrbState.LISTENING,
                        isAccent = orbState == UltronOrbState.IDLE || orbState == UltronOrbState.THINKING
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    UltronOrbPainter(
                        state = orbState,
                        size = 190.dp,
                        onTap = {
                            val values = UltronOrbState.entries
                            val next = values[(values.indexOf(orbState) + 1) % values.size]
                            UltronStateNotifier.notifyState(context, next)
                            onToast("Orb state: ${next.label}")
                        }
                    )
                }
                Text(
                    text = "Tap the orb or pick a state below to sync live across UltronOrbView, FloatingOrbService, and pinned widgets.",
                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    UltronOrbState.entries.chunked(3).forEach { rowStates ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowStates.forEach { st ->
                                val active = st == orbState
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (active) Color(st.colorHex).copy(alpha = 0.22f) else SurfaceElevated,
                                    border = BorderStroke(
                                        1.dp,
                                        if (active) Color(st.colorHex) else CardStroke
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            UltronStateNotifier.notifyState(context, st)
                                            onToast("Orb state synced: ${st.label}")
                                        }
                                        .testTag("orb_state_${st.name.lowercase()}")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = st.label.lowercase().replaceFirstChar { it.uppercase() },
                                            color = if (active) Color(st.colorHex) else TextSecondary,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                                fontSize = 11.sp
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
        }

        // Floating Overlay Orb Controls
        item {
            SectionHeader("FLOATING OVERLAY SERVICE", accentColor = ElectricBlue)
            GlassCard(borderColor = ElectricBlue.copy(alpha = 0.5f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.Layers, contentDescription = null, tint = BlueGlow)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Display Over Other Apps", color = TextPrimary, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = if (canDrawOverlay) "Permission granted" else "Overlay permission required",
                                color = if (canDrawOverlay) CyberGreen else PendingAmber,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                    StatusPill(
                        text = if (canDrawOverlay) "Allowed" else "Needs permission",
                        isPositive = canDrawOverlay,
                        isAccent = false
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                        Text("Floating ULTRON Orb", color = TextPrimary, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = if (overlayRunning) "Active • drag to move, tap to speak" else "Off • toggle to launch foreground orb",
                            color = TextSecondary,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Switch(
                        checked = overlayRunning,
                        onCheckedChange = { enable ->
                            if (enable) {
                                val hasPermission = UltronOverlayController.isOverlayPermissionGranted(context)
                                if (!hasPermission) {
                                    onToast("Grant overlay permission first.")
                                    UltronOverlayController.requestOverlayPermission(context)
                                } else {
                                    val started = UltronOverlayController.setFloatingOrbEnabled(context, true)
                                    if (started) {
                                        UltronOverlayController.updateOrbState(context, "IDLE")
                                        onToast("Floating ULTRON Orb started!")
                                    } else {
                                        onToast("Could not start overlay service.")
                                    }
                                }
                            } else {
                                UltronOverlayController.setFloatingOrbEnabled(context, false)
                                onToast("Floating ULTRON Orb stopped.")
                            }
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = VoidBlack,
                            checkedTrackColor = ElectricBlue
                        ),
                        modifier = Modifier.testTag("overlay_service_toggle")
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    CyberButton(
                        text = if (canDrawOverlay) "Manage Overlay" else "Grant Permission",
                        onClick = {
                            val ok = UltronOverlayController.requestOverlayPermission(context)
                            if (!ok) onToast("Could not open system overlay settings.")
                        },
                        accentColor = ElectricBlue,
                        modifier = Modifier.weight(1f),
                        testTag = "overlay_permission_button"
                    )
                    CyberOutlinedButton(
                        text = "App Settings",
                        onClick = { OverlayPermissionHelper.openAppSettings(context) }
                    )
                }
            }
        }

        // Home Screen AppWidget Controls
        item {
            SectionHeader("HOME SCREEN APP WIDGET", accentColor = ElectricCyan)
            GlassCard(borderColor = ElectricCyan.copy(alpha = 0.5f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Widgets, contentDescription = null, tint = ElectricCyan)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("UltronAppWidgetProvider", color = TextPrimary, style = MaterialTheme.typography.titleMedium)
                }
                Spacer(modifier = Modifier.height(10.dp))

                // Live visual preview mimicking widget_ultron_orb.xml
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = SurfaceDark,
                    border = BorderStroke(1.5.dp, ElectricBlue),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        UltronLogoAvatar(size = 44.dp, ringWidth = 1.5.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ULTRON AI",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = OrbitronFontFamily,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = BlueContainer,
                                border = BorderStroke(1.dp, Color(orbState.colorHex))
                            ) {
                                Text(
                                    text = orbState.label,
                                    color = Color(orbState.colorHex),
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ElectricBlue
                        ) {
                            Text(
                                text = "Talk",
                                color = VoidBlack,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    CyberButton(
                        text = if (pinSupported) "Pin Widget" else "Add via Launcher",
                        onClick = {
                            if (pinSupported) {
                                val ok = OverlayPermissionHelper.requestPinWidget(context)
                                onToast(
                                    if (ok) "Follow launcher prompt to place widget."
                                    else "Long-press home screen → Widgets → Ultron AI."
                                )
                            } else {
                                onToast("Long-press home screen → Widgets → Ultron AI.")
                            }
                        },
                        accentColor = ElectricBlue,
                        modifier = Modifier.weight(1f),
                        testTag = "widget_pin_button"
                    )
                    CyberOutlinedButton(
                        text = "Refresh",
                        onClick = {
                            UltronStateNotifier.refreshWidgets(context)
                            onToast("Broadcast sent to refresh widgets.")
                        }
                    )
                }
            }
        }

        // Architecture Wiring Summary
        item {
            SectionHeader("NATIVE BRIDGE STATUS", accentColor = CyberGreen)
            GlassCard(borderColor = CardStroke) {
                ArchLine("UltronOrbPainter", "Compose Canvas • 4 states", true)
                ArchLine("UltronStateNotifier", "StateFlow + scoped broadcasts", true)
                ArchLine("FloatingOrbService", "Foreground specialUse + drag/snap", overlayRunning)
                ArchLine("UltronAppWidgetProvider", "RemoteViews + Immutable intents", true)
                ArchLine("OverlayPermissionHelper", "canDrawOverlays + Settings Intent", canDrawOverlay)
            }
        }
    }
}

@Composable
private fun ArchLine(name: String, detail: String, active: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = name,
                color = TextPrimary,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.SemiBold
                )
            )
            Text(detail, color = TextMuted, style = MaterialTheme.typography.labelSmall)
        }
        StatusPill(text = if (active) "READY" else "STANDBY", isPositive = active, isAccent = !active)
    }
}
