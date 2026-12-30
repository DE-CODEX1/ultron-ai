package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.speech.tts.TextToSpeech
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.UltronSettingsState
import com.example.ui.AiTestState
import com.example.ui.components.CyberButton
import com.example.ui.components.CyberOutlinedButton
import com.example.ui.components.GlassCard
import com.example.ui.components.StatusPill
import com.example.ui.components.UltronLogoAvatar
import com.example.ui.theme.CardStroke
import com.example.ui.theme.CyanContainer
import com.example.ui.theme.CyberGreen
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.PendingAmber
import com.example.ui.theme.ReactorCrimson
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack
import java.util.Locale

@Composable
private fun SetupStepHeader(
    step: Int,
    title: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            UltronLogoAvatar(size = 40.dp, ringWidth = 2.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "ULTRON AI // AI ASSISTANT",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = ElectricCyan,
                        letterSpacing = 1.1.sp
                    )
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineLarge.copy(
                        color = TextPrimary,
                        fontSize = 18.sp
                    )
                )
            }
            Text(
                text = "STEP $step/3",
                style = MaterialTheme.typography.labelMedium.copy(color = NeonMagenta)
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (i in 1..3) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(4.dp)
                        .background(
                            if (i <= step) Brush.horizontalGradient(listOf(ElectricCyan, NeonMagenta))
                            else Brush.horizontalGradient(listOf(SurfaceElevated, SurfaceElevated)),
                            RoundedCornerShape(4.dp)
                        )
                )
            }
        }
    }
}

/**
 * Screen 1: Setup Ultron AI (Step 1 of 3 — Gemini Engine & optional API key note)
 */
@Composable
fun SetupStep1Screen(
    settings: UltronSettingsState,
    aiTestState: AiTestState,
    onSaveKeyHint: (String) -> Unit,
    onTestKey: () -> Unit,
    onContinue: () -> Unit
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    var keyText by remember(settings.customGeminiKeyHint) { mutableStateOf(settings.customGeminiKeyHint) }
    var showKey by remember { mutableStateOf(false) }

    val step1VoicePrompt = remember {
        "Step 1 of 3. Set up Ultron AI. Gemini core is already ready, so no API key is needed. " +
            "Optionally, you can tap Get a free key, add an API key reference, and tap Test key to verify AI core. " +
            "When you are ready, tap Save and continue to move to the next step."
    }

    val ttsHolder = remember { arrayOfNulls<TextToSpeech>(1) }

    DisposableEffect(context) {
        val engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                ttsHolder[0]?.let { tts ->
                    tts.language = Locale.US
                    tts.setPitch(0.9f)
                    tts.setSpeechRate(0.98f)
                    tts.speak(step1VoicePrompt, TextToSpeech.QUEUE_FLUSH, null, "ultron_step1_guide")
                }
            }
        }
        ttsHolder[0] = engine

        onDispose {
            ttsHolder[0]?.stop()
            ttsHolder[0]?.shutdown()
            ttsHolder[0] = null
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack)
            .navigationBarsPadding()
    ) {
        SetupStepHeader(step = 1, title = "Set up Ultron AI")

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                GlassCard(borderColor = ElectricCyan.copy(alpha = 0.5f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        StatusPill(text = "GEMINI CORE READY", isPositive = true)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "No API key needed",
                            style = MaterialTheme.typography.labelMedium.copy(color = ElectricCyan)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Add your Gemini key",
                        style = MaterialTheme.typography.headlineMedium.copy(color = TextPrimary)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Ultron AI is already connected to Gemini through secure Firebase AI Logic. Optionally save a personal key note below if you use Google AI Studio workflows.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    StepInstructionRow("1", "Tap 'Get a free key' to visit Google AI Studio.")
                    StepInstructionRow("2", "Copy your API key (optional reference label).")
                    StepInstructionRow("3", "Run 'Test core' to verify live Gemini AI responses.")
                    Spacer(modifier = Modifier.height(12.dp))
                    CyberOutlinedButton(
                        text = "Get a free key",
                        onClick = { uriHandler.openUri("https://aistudio.google.com/apikey") },
                        testTag = "setup_get_key_button",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            item {
                GlassCard {
                    Text(
                        text = "Optional API Key Reference",
                        style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = keyText,
                        onValueChange = { keyText = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("setup_api_key_input"),
                        placeholder = { Text("AQ.... (optional — Gemini works automatically)", color = TextMuted) },
                        leadingIcon = {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = ElectricCyan)
                        },
                        trailingIcon = {
                            IconButton(onClick = { showKey = !showKey }) {
                                Icon(
                                    imageVector = if (showKey) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "Toggle key visibility",
                                    tint = TextSecondary
                                )
                            }
                        },
                        visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricCyan,
                            unfocusedBorderColor = CardStroke,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedContainerColor = SurfaceElevated,
                            unfocusedContainerColor = SurfaceElevated
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    when (aiTestState) {
                        is AiTestState.Testing -> Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = ElectricCyan, strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Verifying Ultron AI Gemini link...", color = ElectricCyan, style = MaterialTheme.typography.bodySmall)
                        }
                        is AiTestState.Success -> Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = CyberGreen, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(aiTestState.message, color = CyberGreen, style = MaterialTheme.typography.bodySmall)
                        }
                        is AiTestState.Error -> Text(
                            text = aiTestState.message,
                            color = ReactorCrimson,
                            style = MaterialTheme.typography.bodySmall
                        )
                        else -> {}
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    CyberOutlinedButton(
                        text = "Test key / Verify AI Core",
                        onClick = {
                            onSaveKeyHint(keyText)
                            onTestKey()
                        },
                        testTag = "setup_test_key_button",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CyberButton(
                text = "Save & continue",
                onClick = {
                    ttsHolder[0]?.stop()
                    onSaveKeyHint(keyText)
                    onContinue()
                },
                testTag = "setup_save_continue_button",
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun StepInstructionRow(number: String, text: String) {
    Row(
        modifier = Modifier.padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = CyanContainer,
            modifier = Modifier.size(24.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = number,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = ElectricCyan,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary)
        )
    }
}

/**
 * Screens 2 & 3: Setup Ultron AI (Step 2 of 3 — Standard Phone Permissions Parts A & B)
 */
@Composable
fun SetupStep2PermissionsScreen(
    onContinue: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    fun checkPerm(permission: String): Boolean =
        ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED

    var micGranted by remember { mutableStateOf(checkPerm(Manifest.permission.RECORD_AUDIO)) }
    var notifGranted by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
                checkPerm(Manifest.permission.POST_NOTIFICATIONS)
            else true
        )
    }
    var cameraGranted by remember { mutableStateOf(checkPerm(Manifest.permission.CAMERA)) }
    var locationGranted by remember { mutableStateOf(checkPerm(Manifest.permission.ACCESS_COARSE_LOCATION)) }
    var contactsGranted by remember { mutableStateOf(checkPerm(Manifest.permission.READ_CONTACTS)) }
    var bluetoothGranted by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
                checkPerm(Manifest.permission.BLUETOOTH_CONNECT)
            else true
        )
    }

    val multiLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        results[Manifest.permission.RECORD_AUDIO]?.let { micGranted = it }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            results[Manifest.permission.POST_NOTIFICATIONS]?.let { notifGranted = it }
        }
        results[Manifest.permission.CAMERA]?.let { cameraGranted = it }
        results[Manifest.permission.ACCESS_COARSE_LOCATION]?.let { locationGranted = it }
        results[Manifest.permission.READ_CONTACTS]?.let { contactsGranted = it }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            results[Manifest.permission.BLUETOOTH_CONNECT]?.let { bluetoothGranted = it }
        }
    }

    val singleMicLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { micGranted = it }

    val singleCameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { cameraGranted = it }

    val singleNotifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { notifGranted = it }

    val singleLocationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { locationGranted = it }

    val singleContactsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { contactsGranted = it }

    val singleBtLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { bluetoothGranted = it }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack)
            .navigationBarsPadding()
    ) {
        SetupStepHeader(step = 2, title = "Let Ultron AI use your phone")

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Text(
                    text = "Grant access so Ultron AI can hear voice commands, scan objects with vision, and assist hands-free.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                )
                Spacer(modifier = Modifier.height(6.dp))
            }

            item {
                PermissionRowCard(
                    icon = Icons.Default.Mic,
                    title = "Microphone (Required)",
                    subtitle = "Voice commands, live conversation, wake words",
                    allowed = micGranted,
                    onClick = { singleMicLauncher.launch(Manifest.permission.RECORD_AUDIO) }
                )
            }
            item {
                PermissionRowCard(
                    icon = Icons.Default.Notifications,
                    title = "Notifications",
                    subtitle = "Alerts for reminders, briefings, and workflows",
                    allowed = notifGranted,
                    onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            singleNotifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    }
                )
            }
            item {
                PermissionRowCard(
                    icon = Icons.Default.CameraAlt,
                    title = "Camera",
                    subtitle = "Ultron AI Vision HUD scanner & multimodal Q&A",
                    allowed = cameraGranted,
                    onClick = { singleCameraLauncher.launch(Manifest.permission.CAMERA) }
                )
            }
            item {
                PermissionRowCard(
                    icon = Icons.Default.Call,
                    title = "Phone calls",
                    subtitle = "Launch dialer actions safely with user confirmation",
                    allowed = true,
                    statusLabel = "Intent Ready",
                    onClick = { }
                )
            }
            item {
                PermissionRowCard(
                    icon = Icons.Default.Contacts,
                    title = "Contacts",
                    subtitle = "Lookup names for quick voice messaging drafts",
                    allowed = contactsGranted,
                    onClick = { singleContactsLauncher.launch(Manifest.permission.READ_CONTACTS) }
                )
            }

            item {
                Spacer(modifier = Modifier.height(4.dp))
                PermissionRowCard(
                    icon = Icons.Default.Sms,
                    title = "SMS & Quick Replies",
                    subtitle = "Compose SMS via system messenger intent",
                    allowed = true,
                    statusLabel = "Allowed",
                    onClick = { }
                )
            }
            item {
                PermissionRowCard(
                    icon = Icons.Default.LocationOn,
                    title = "Location",
                    subtitle = "Local weather & smart contextual reminders",
                    allowed = locationGranted,
                    onClick = { singleLocationLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION) }
                )
            }
            item {
                PermissionRowCard(
                    icon = Icons.Default.FolderOpen,
                    title = "Gallery & files",
                    subtitle = "Zero-permission Android Photo Picker & SAF documents",
                    allowed = true,
                    statusLabel = "Picker Ready",
                    onClick = { }
                )
            }
            item {
                PermissionRowCard(
                    icon = Icons.Default.Bluetooth,
                    title = "Bluetooth",
                    subtitle = "Connect wireless headsets and PC bridge devices",
                    allowed = bluetoothGranted,
                    onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            singleBtLauncher.launch(Manifest.permission.BLUETOOTH_CONNECT)
                        }
                    }
                )
            }
            item {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (micGranted) "Microphone active — ready to continue."
                    else "Continue unlocks once the microphone is allowed (or tap Allow later).",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = if (micGranted) CyberGreen else PendingAmber
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CyberOutlinedButton(
                text = "Allow all",
                onClick = {
                    val req = buildList {
                        add(Manifest.permission.RECORD_AUDIO)
                        add(Manifest.permission.CAMERA)
                        add(Manifest.permission.ACCESS_COARSE_LOCATION)
                        add(Manifest.permission.READ_CONTACTS)
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            add(Manifest.permission.POST_NOTIFICATIONS)
                        }
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            add(Manifest.permission.BLUETOOTH_CONNECT)
                        }
                    }.toTypedArray()
                    multiLauncher.launch(req)
                },
                testTag = "setup_allow_all_button",
                modifier = Modifier.fillMaxWidth()
            )
            CyberButton(
                text = "Continue",
                onClick = onContinue,
                testTag = "setup_step2_continue_button",
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun PermissionRowCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    allowed: Boolean,
    statusLabel: String = if (allowed) "Allowed" else "Pending",
    onClick: () -> Unit
) {
    GlassCard(
        borderColor = if (allowed) CyberGreen.copy(alpha = 0.4f) else PendingAmber.copy(alpha = 0.4f),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (allowed) CyanContainer else SurfaceElevated,
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (allowed) CyberGreen else PendingAmber,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary))
                Text(subtitle, style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
            }
            Spacer(modifier = Modifier.width(8.dp))
            StatusPill(text = statusLabel, isPositive = allowed)
        }
    }
}

/**
 * Screen 4: Setup Ultron AI (Step 3 of 3 — Background Persistence & Services)
 */
@Composable
fun SetupStep3ServicesScreen(
    onFinish: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    fun isOverlayGranted(): Boolean = Settings.canDrawOverlays(context)

    fun isNotificationAccessGranted(): Boolean =
        NotificationManagerCompat
            .getEnabledListenerPackages(context)
            .contains(context.packageName)

    fun isAccessibilityServiceGranted(): Boolean {
        val enabledServices = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false

        return enabledServices
            .split(':')
            .any { it.startsWith("${context.packageName}/", ignoreCase = true) }
    }

    var overlayAllowed by remember { mutableStateOf(isOverlayGranted()) }
    var notificationAccessAllowed by remember { mutableStateOf(isNotificationAccessGranted()) }
    var accessibilityAllowed by remember { mutableStateOf(isAccessibilityServiceGranted()) }

    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                overlayAllowed = isOverlayGranted()
                notificationAccessAllowed = isNotificationAccessGranted()
                accessibilityAllowed = isAccessibilityServiceGranted()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    fun openSystemAction(action: String) {
        runCatching {
            val intent = Intent(action)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack)
            .navigationBarsPadding()
    ) {
        SetupStepHeader(step = 3, title = "Keep Ultron AI alive")

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Text(
                    text = "Optional Android services that let Ultron AI stay responsive for quick actions and notifications.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                )
                Spacer(modifier = Modifier.height(6.dp))
            }
            item {
                PermissionRowCard(
                    icon = Icons.Default.BatteryChargingFull,
                    title = "Battery — no optimisation",
                    subtitle = "Prevent aggressive background sleep during tasks",
                    allowed = true,
                    onClick = { openSystemAction(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS) }
                )
            }
            item {
                PermissionRowCard(
                    icon = Icons.Default.Layers,
                    title = "Display over other apps",
                    subtitle = "Show floating orbital HUD quick actions",
                    allowed = overlayAllowed,
                    statusLabel = if (overlayAllowed) "Allowed" else "Optional",
                    onClick = {
                        runCatching {
                            val i = Intent(
                                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                Uri.parse("package:${context.packageName}")
                            )
                            context.startActivity(i)
                        }
                    }
                )
            }
            item {
                PermissionRowCard(
                    icon = Icons.Default.NotificationsActive,
                    title = "Notification access",
                    subtitle = "Summarize alerts & trigger proactive routines",
                    allowed = notificationAccessAllowed,
                    statusLabel = if (notificationAccessAllowed) "Allowed" else "Pending",
                    onClick = { openSystemAction(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS) }
                )
            }
            item {
                PermissionRowCard(
                    icon = Icons.Default.TouchApp,
                    title = "Accessibility service",
                    subtitle = "Optional Touch Guard & voice navigation actions",
                    allowed = accessibilityAllowed,
                    statusLabel = if (accessibilityAllowed) "Allowed" else "Pending",
                    onClick = { openSystemAction(Settings.ACTION_ACCESSIBILITY_SETTINGS) }
                )
            }
            item {
                PermissionRowCard(
                    icon = Icons.AutoMirrored.Filled.OpenInNew,
                    title = "Default assistant",
                    subtitle = "Launch Ultron AI from power button or voice gesture",
                    allowed = true,
                    statusLabel = "Allowed",
                    onClick = { openSystemAction(Settings.ACTION_VOICE_INPUT_SETTINGS) }
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            CyberButton(
                text = "Finish",
                onClick = onFinish,
                accentColor = ElectricCyan,
                testTag = "setup_finish_button",
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
