package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ai.NetworkStatus
import com.example.ui.AppScreen
import com.example.ui.theme.BlueGlow
import com.example.ui.theme.CardStroke
import com.example.ui.theme.CyanContainer
import com.example.ui.theme.CyberGreen
import com.example.ui.theme.CyberGreenContainer
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.OrbitronFontFamily
import com.example.ui.theme.PendingAmber
import com.example.ui.theme.PendingAmberContainer
import com.example.ui.theme.ReactorCrimson
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack

/**
 * Circular neon-framed avatar displaying the user's attached Ultron AI logo.
 */
@Composable
fun UltronLogoAvatar(
    size: Dp = 36.dp,
    modifier: Modifier = Modifier,
    ringWidth: Dp = 2.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .background(
                brush = Brush.sweepGradient(
                    colors = listOf(ElectricCyan, NeonMagenta, ReactorCrimson, ElectricCyan)
                ),
                shape = CircleShape
            )
            .padding(ringWidth)
            .clip(CircleShape)
            .background(VoidBlack),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.ultron_logo),
            contentDescription = "Ultron AI Logo Avatar",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
        )
    }
}

/**
 * Top App Bar used across all Ultron AI screens with consistent branding tag,
 * notification bell with unread indicator, and circular neon Ultron logo avatar.
 */
@Composable
fun UltronTopBar(
    title: String,
    showBack: Boolean = false,
    unreadCount: Int = 0,
    onMenuOrBackClick: () -> Unit,
    onNotificationClick: () -> Unit,
    onAvatarClick: () -> Unit
) {
    Surface(
        color = DeepObsidian.copy(alpha = 0.94f),
        tonalElevation = 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onMenuOrBackClick,
                    modifier = Modifier.testTag(if (showBack) "top_back_button" else "top_drawer_button")
                ) {
                    Icon(
                        imageVector = if (showBack) Icons.AutoMirrored.Filled.ArrowBack else Icons.Default.Menu,
                        contentDescription = if (showBack) "Back" else "Open Navigation Drawer",
                        tint = ElectricCyan
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 4.dp)
                ) {
                    Text(
                        text = "ULTRON AI // AI ASSISTANT",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = ElectricCyan,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 9.sp,
                            letterSpacing = 1.2.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontSize = 18.sp,
                            color = TextPrimary
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Box(contentAlignment = Alignment.Center) {
                    IconButton(
                        onClick = onNotificationClick,
                        modifier = Modifier.testTag("top_notifications_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Notifications",
                            tint = TextPrimary
                        )
                    }
                    if (unreadCount > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = (-10).dp, y = 10.dp)
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(ReactorCrimson)
                                .border(1.dp, DeepObsidian, CircleShape)
                        )
                    }
                }

                IconButton(
                    onClick = onAvatarClick,
                    modifier = Modifier.testTag("top_avatar_button")
                ) {
                    UltronLogoAvatar(size = 34.dp, ringWidth = 2.dp)
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                ElectricCyan.copy(alpha = 0.0f),
                                ElectricCyan.copy(alpha = 0.55f),
                                NeonMagenta.copy(alpha = 0.55f),
                                NeonMagenta.copy(alpha = 0.0f)
                            )
                        )
                    )
            )
        }
    }
}

/**
 * Live network status indicator pill (Online / Weak Network / Offline).
 */
@Composable
fun NetworkStatusPill(
    status: NetworkStatus,
    modifier: Modifier = Modifier
) {
    val fg = when (status) {
        NetworkStatus.ONLINE -> CyberGreen
        NetworkStatus.WEAK -> PendingAmber
        NetworkStatus.OFFLINE -> ReactorCrimson
    }
    val bg = when (status) {
        NetworkStatus.ONLINE -> CyberGreenContainer
        NetworkStatus.WEAK -> PendingAmberContainer
        NetworkStatus.OFFLINE -> ReactorCrimson.copy(alpha = 0.16f)
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = bg,
        border = BorderStroke(1.dp, fg.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = if (status == NetworkStatus.OFFLINE) Icons.Default.WifiOff else Icons.Default.Wifi,
                contentDescription = status.label,
                tint = fg,
                modifier = Modifier.size(12.dp)
            )
            Text(
                text = status.label,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = fg,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                maxLines = 1
            )
        }
    }
}

/**
 * Floating electric-blue bottom dock: Home | Chat | [Features] | Tasks | Settings
 */
@Composable
fun UltronBottomDock(
    currentScreen: AppScreen,
    isListening: Boolean,
    onSelectScreen: (AppScreen) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = SurfaceDark.copy(alpha = 0.96f),
            border = BorderStroke(
                width = 1.dp,
                brush = Brush.horizontalGradient(
                    listOf(
                        ElectricBlue.copy(alpha = 0.5f),
                        ElectricCyan.copy(alpha = 0.55f),
                        ElectricBlue.copy(alpha = 0.5f)
                    )
                )
            ),
            shadowElevation = 12.dp,
            modifier = Modifier
                .fillMaxWidth()
                .height(66.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                DockTabItem(
                    label = "Home",
                    selected = currentScreen == AppScreen.Home,
                    selectedIcon = Icons.Default.Home,
                    unselectedIcon = Icons.Outlined.Home,
                    testTag = "nav_home",
                    onClick = { onSelectScreen(AppScreen.Home) }
                )
                DockTabItem(
                    label = "Chat",
                    selected = currentScreen == AppScreen.Chat,
                    selectedIcon = Icons.Default.ChatBubble,
                    unselectedIcon = Icons.Outlined.ChatBubbleOutline,
                    testTag = "nav_chat",
                    onClick = { onSelectScreen(AppScreen.Chat) }
                )

                Spacer(modifier = Modifier.width(64.dp))

                DockTabItem(
                    label = "Tasks",
                    selected = currentScreen == AppScreen.Memories,
                    selectedIcon = Icons.Default.TaskAlt,
                    unselectedIcon = Icons.Outlined.TaskAlt,
                    testTag = "nav_tasks",
                    onClick = { onSelectScreen(AppScreen.Memories) }
                )
                DockTabItem(
                    label = "Settings",
                    selected = currentScreen == AppScreen.Settings,
                    selectedIcon = Icons.Default.Settings,
                    unselectedIcon = Icons.Outlined.Settings,
                    testTag = "nav_settings",
                    onClick = { onSelectScreen(AppScreen.Settings) }
                )
            }
        }

        // Elevated center glowing Features button
        val featuresSelected = currentScreen == AppScreen.Features
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(y = (-8).dp)
        ) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .shadow(
                        elevation = 16.dp,
                        shape = CircleShape,
                        ambientColor = if (isListening) ReactorCrimson else ElectricBlue,
                        spotColor = if (isListening) ReactorCrimson else ElectricCyan
                    )
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            when {
                                isListening -> listOf(ReactorCrimson, NeonMagenta)
                                featuresSelected -> listOf(ElectricCyan, ElectricBlue)
                                else -> listOf(ElectricBlue, BlueGlow)
                            }
                        )
                    )
                    .border(2.dp, VoidBlack, CircleShape)
                    .clickable { onSelectScreen(AppScreen.Features) }
                    .testTag("nav_features"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (featuresSelected) Icons.Default.GridView else Icons.Outlined.GridView,
                    contentDescription = "Features",
                    tint = VoidBlack,
                    modifier = Modifier.size(26.dp)
                )
            }
            Text(
                text = "Features",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = if (featuresSelected) ElectricCyan else TextSecondary,
                    fontWeight = if (featuresSelected) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 9.sp
                ),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun DockTabItem(
    label: String,
    selected: Boolean,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    testTag: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .height(52.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 4.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = if (selected) selectedIcon else unselectedIcon,
            contentDescription = label,
            tint = if (selected) ElectricCyan else TextMuted,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = if (selected) ElectricCyan else TextMuted,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                fontSize = 10.sp
            ),
            maxLines = 1
        )
    }
}

/**
 * Animated circular neon orbital HUD for the Home Dashboard centerpiece.
 */
@Composable
fun UltronOrbitalHud(
    assistantName: String,
    isActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "ultron_hud_anim")
    val outerAngle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isActive) 6000 else 14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "outer_angle"
    )
    val innerAngle by transition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isActive) 4500 else 10000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "inner_angle"
    )
    val pulse by transition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isActive) 800 else 2200),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Box(
        modifier = modifier
            .size(230.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .testTag("home_orbital_hud"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val center = Offset(w / 2f, h / 2f)
            val radius = minOf(w, h) / 2f

            // Ambient radial glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        (if (isActive) ReactorCrimson else ElectricCyan).copy(alpha = 0.28f * pulse),
                        NeonMagenta.copy(alpha = 0.14f * pulse),
                        Color.Transparent
                    ),
                    center = center,
                    radius = radius
                ),
                radius = radius
            )

            // Outer rotating cyan/magenta segmented ring
            rotate(degrees = outerAngle, pivot = center) {
                val stroke = 4.dp.toPx()
                val pad = 8.dp.toPx()
                drawArc(
                    brush = Brush.sweepGradient(
                        listOf(ElectricCyan, Color.Transparent, NeonMagenta, Color.Transparent, ElectricCyan)
                    ),
                    startAngle = 0f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(pad, pad),
                    size = Size(w - pad * 2, h - pad * 2),
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
                drawArc(
                    color = ElectricCyan.copy(alpha = 0.85f),
                    startAngle = 180f,
                    sweepAngle = 110f,
                    useCenter = false,
                    topLeft = Offset(pad, pad),
                    size = Size(w - pad * 2, h - pad * 2),
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
            }

            // Inner counter-rotating reactor ring
            rotate(degrees = innerAngle, pivot = center) {
                val pad = 22.dp.toPx()
                drawArc(
                    color = ReactorCrimson.copy(alpha = if (isActive) 0.95f else 0.65f),
                    startAngle = 20f,
                    sweepAngle = 80f,
                    useCenter = false,
                    topLeft = Offset(pad, pad),
                    size = Size(w - pad * 2, h - pad * 2),
                    style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                )
                drawArc(
                    color = NeonMagenta.copy(alpha = 0.85f),
                    startAngle = 160f,
                    sweepAngle = 120f,
                    useCenter = false,
                    topLeft = Offset(pad, pad),
                    size = Size(w - pad * 2, h - pad * 2),
                    style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            // Core static hairline ring
            drawCircle(
                color = ElectricCyan.copy(alpha = 0.25f),
                radius = radius - 34.dp.toPx(),
                style = Stroke(width = 1.dp.toPx())
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            UltronLogoAvatar(size = 76.dp, ringWidth = 2.5.dp)
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "U.L.T.R.O.N A.I",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = OrbitronFontFamily,
                    color = TextPrimary,
                    fontSize = 13.sp,
                    letterSpacing = 2.2.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = if (isActive) "LISTENING..." else "AI ASSISTANT",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = if (isActive) ReactorCrimson else ElectricCyan,
                    fontSize = 9.sp,
                    letterSpacing = 1.6.sp
                )
            )
            if (assistantName.isNotBlank() && !assistantName.equals("Ultron AI", ignoreCase = true)) {
                Text(
                    text = assistantName.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = NeonMagenta,
                        fontSize = 8.sp
                    )
                )
            }
        }
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    borderColor: Color = CardStroke,
    containerColor: Color = SurfaceDark,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val clickableMod = if (onClick != null) modifier.clickable(onClick = onClick) else modifier
    Surface(
        modifier = clickableMod.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}

@Composable
fun StatusPill(
    text: String,
    isPositive: Boolean = false,
    isAccent: Boolean = false,
    modifier: Modifier = Modifier
) {
    val bg = when {
        isPositive -> CyberGreenContainer
        isAccent -> CyanContainer
        else -> PendingAmberContainer
    }
    val fg = when {
        isPositive -> CyberGreen
        isAccent -> ElectricCyan
        else -> PendingAmber
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = bg,
        border = BorderStroke(1.dp, fg.copy(alpha = 0.5f))
    ) {
        Text(
            text = text,
            color = fg,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.4.sp
            ),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    accentColor: Color = ElectricCyan
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 12.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .height(14.dp)
                .background(accentColor, RoundedCornerShape(2.dp))
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.labelMedium.copy(
                color = accentColor,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp
            )
        )
    }
}

@Composable
fun NeonToggleRow(
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 8.dp)
            .let { if (testTag != null) it.testTag(testTag) else it },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary)
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = VoidBlack,
                checkedTrackColor = ElectricCyan,
                uncheckedThumbColor = TextMuted,
                uncheckedTrackColor = SurfaceElevated,
                uncheckedBorderColor = CardStroke
            )
        )
    }
}

@Composable
fun CyberButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    accentColor: Color = ElectricCyan,
    testTag: String? = null
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = accentColor,
            contentColor = VoidBlack,
            disabledContainerColor = SurfaceElevated,
            disabledContentColor = TextMuted
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        modifier = modifier
            .height(48.dp)
            .let { if (testTag != null) it.testTag(testTag) else it }
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
        )
    }
}

@Composable
fun CyberOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = ElectricCyan,
    testTag: String? = null
) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.7f)),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = accentColor),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
        modifier = modifier
            .height(48.dp)
            .let { if (testTag != null) it.testTag(testTag) else it }
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge
        )
    }
}
