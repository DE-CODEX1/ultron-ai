package com.example.ui.screens

import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.ai.NetworkStatus
import com.example.data.ChatMessageEntity
import com.example.data.UltronSettingsState
import com.example.ui.components.GlassCard
import com.example.ui.components.NetworkStatusPill
import com.example.ui.components.StatusPill
import com.example.ui.components.UltronLogoAvatar
import com.example.ui.theme.BlueContainer
import com.example.ui.theme.BlueGlow
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CyanContainer
import com.example.ui.theme.ElectricBlue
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

@Composable
fun ChatScreen(
    settings: UltronSettingsState,
    messages: List<ChatMessageEntity>,
    streamingText: String?,
    isLoading: Boolean,
    onSendMessage: (String, Uri?, String?, String?) -> Unit,
    onMicClick: () -> Unit,
    onSpeak: (String) -> Unit,
    onRegenerate: () -> Unit = {},
    onClearChat: () -> Unit,
    onCopiedToast: () -> Unit,
    networkStatus: NetworkStatus = NetworkStatus.ONLINE,
    contentPadding: PaddingValues = PaddingValues()
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val listState = rememberLazyListState()

    var input by remember { mutableStateOf("") }
    var attachedUri by remember { mutableStateOf<Uri?>(null) }
    var attachedLabel by remember { mutableStateOf<String?>(null) }
    var attachedMime by remember { mutableStateOf<String?>(null) }
    var showAttachMenu by remember { mutableStateOf(false) }

    val imagePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            attachedUri = uri
            attachedMime = context.contentResolver.getType(uri) ?: "image/jpeg"
            attachedLabel = "Photo attachment"
        }
    }

    val docPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            attachedUri = uri
            attachedMime = context.contentResolver.getType(uri) ?: "application/octet-stream"
            var displayName = "Document"
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (cursor.moveToFirst() && idx >= 0) {
                    displayName = cursor.getString(idx)
                }
            }
            attachedLabel = displayName
        }
    }

    LaunchedEffect(messages.size, streamingText) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack)
            .padding(contentPadding)
            .padding(bottom = 92.dp)
    ) {
        // Subtle status header strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                StatusPill(
                    text = if (settings.incognitoMode) "INCOGNITO" else settings.personalityMode.uppercase(),
                    isAccent = !settings.incognitoMode,
                    isPositive = false
                )
                NetworkStatusPill(status = networkStatus)
            }
            if (messages.isNotEmpty()) {
                IconButton(
                    onClick = onClearChat,
                    modifier = Modifier.testTag("chat_clear_button")
                ) {
                    Icon(Icons.Default.DeleteSweep, contentDescription = "Clear chat", tint = TextSecondary)
                }
            }
        }

        if (messages.isEmpty() && streamingText == null) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    GlassCard(
                        borderColor = ElectricBlue.copy(alpha = 0.55f),
                        containerColor = SurfaceDark
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            UltronLogoAvatar(size = 64.dp, ringWidth = 2.dp)
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "Ultron AI se kuchh bhi poochho — text likho, ya image / PDF / .md file bhejo.",
                                style = MaterialTheme.typography.bodyLarge.copy(color = TextPrimary),
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Just say it — Ultron AI does it",
                                style = MaterialTheme.typography.labelSmall.copy(color = BlueGlow),
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    val quickPrompts = listOf(
                        "Deep Research: AI Trends" to "Do a concise deep research summary on the biggest AI breakthroughs right now.",
                        "Write Kotlin Code" to "Write a clean Kotlin coroutine retry helper with exponential backoff.",
                        "Game Commentary" to "Act as a hyped esports live game commentator giving tips for winning a clutch 1v3 match.",
                        "Image Poster Idea" to "Create a viral cyberpunk poster prompt and Instagram caption for Ultron AI."
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        quickPrompts.forEach { (label, prompt) ->
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = BlueContainer,
                                border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.5f)),
                                modifier = Modifier
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(50))
                                    .clickable {
                                        onSendMessage(prompt, null, null, null)
                                    }
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 14.dp)
                                ) {
                                    Text(label, color = BlueGlow, style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(messages, key = { it.id }) { msg ->
                    AnimatedVisibility(
                        visible = true,
                        enter = fadeIn(tween(220)) + slideInVertically(tween(220)) { it / 3 }
                    ) {
                        ChatBubble(
                            message = msg,
                            onCopy = {
                                clipboard.setText(AnnotatedString(msg.text))
                                onCopiedToast()
                            },
                            onSpeak = { onSpeak(msg.text) },
                            onRegenerate = onRegenerate
                        )
                    }
                }

                if (streamingText != null) {
                    item(key = "streaming") {
                        ChatBubble(
                            message = ChatMessageEntity(
                                role = "model",
                                text = streamingText
                            ),
                            isStreaming = streamingText.isEmpty(),
                            onCopy = {},
                            onSpeak = {},
                            onRegenerate = {}
                        )
                    }
                }
            }
        }

        // Attachment chip preview
        if (attachedUri != null) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = CyanContainer,
                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.5f)),
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (attachedMime?.startsWith("image/") == true) Icons.Default.Image else Icons.Default.Description,
                        contentDescription = null,
                        tint = ElectricCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = attachedLabel ?: "Attachment",
                        color = TextPrimary,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = {
                            attachedUri = null
                            attachedLabel = null
                            attachedMime = null
                        }
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Remove attachment", tint = TextPrimary, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        // Rounded Voice + Text input dock
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = SurfaceElevated,
            border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.5f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box {
                    IconButton(
                        onClick = { showAttachMenu = true },
                        modifier = Modifier.testTag("chat_attach_button")
                    ) {
                        Icon(Icons.Default.AttachFile, contentDescription = "Attach image or file", tint = BlueGlow)
                    }
                    DropdownMenu(
                        expanded = showAttachMenu,
                        onDismissRequest = { showAttachMenu = false },
                        containerColor = SurfaceDark
                    ) {
                        DropdownMenuItem(
                            text = { Text("Pick Image", color = TextPrimary) },
                            leadingIcon = { Icon(Icons.Default.Image, null, tint = BlueGlow) },
                            onClick = {
                                showAttachMenu = false
                                imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Pick PDF / .md / .txt", color = TextPrimary) },
                            leadingIcon = { Icon(Icons.Default.Description, null, tint = NeonMagenta) },
                            onClick = {
                                showAttachMenu = false
                                docPicker.launch(arrayOf("application/pdf", "text/plain", "text/markdown", "*/*"))
                            }
                        )
                    }
                }

                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = { Text("Ask Ultron AI anything...", color = TextMuted) },
                    maxLines = 4,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chat_input_field")
                )

                IconButton(
                    onClick = onMicClick,
                    modifier = Modifier.testTag("chat_inline_mic_button")
                ) {
                    Icon(Icons.Default.Mic, contentDescription = "Voice input", tint = BlueGlow)
                }

                Surface(
                    shape = CircleShape,
                    color = if (isLoading) SurfaceDark else ElectricBlue,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .clickable(enabled = !isLoading) {
                            onSendMessage(input, attachedUri, attachedLabel, attachedMime)
                            input = ""
                            attachedUri = null
                            attachedLabel = null
                            attachedMime = null
                        }
                        .testTag("chat_send_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = BlueGlow, strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send message", tint = VoidBlack, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(
    message: ChatMessageEntity,
    isStreaming: Boolean = false,
    onCopy: () -> Unit,
    onSpeak: () -> Unit,
    onRegenerate: () -> Unit
) {
    val isUser = message.role == "user"
    val bg = when {
        message.isError -> CrimsonContainer
        isUser -> MagentaContainer
        else -> SurfaceDark
    }
    val border = when {
        message.isError -> ReactorCrimson.copy(alpha = 0.6f)
        isUser -> NeonMagenta.copy(alpha = 0.5f)
        else -> ElectricBlue.copy(alpha = 0.45f)
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Bottom
    ) {
        if (!isUser) {
            UltronLogoAvatar(size = 28.dp, ringWidth = 1.5.dp, modifier = Modifier.padding(end = 8.dp, bottom = 4.dp))
        }

        Surface(
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (isUser) 18.dp else 4.dp,
                bottomEnd = if (isUser) 4.dp else 18.dp
            ),
            color = bg,
            border = BorderStroke(1.dp, border),
            modifier = Modifier.widthIn(max = 292.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                if (!message.attachmentUri.isNullOrBlank() && message.attachmentLabel == "Photo attachment") {
                    AsyncImage(
                        model = message.attachmentUri,
                        contentDescription = "Attached image",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                } else if (!message.attachmentLabel.isNullOrBlank()) {
                    StatusPill(text = message.attachmentLabel, isAccent = true)
                    Spacer(modifier = Modifier.height(6.dp))
                }

                if (isStreaming) {
                    AnimatedAiWaveform()
                } else {
                    Text(
                        text = message.text,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = if (message.isError) ReactorCrimson else TextPrimary
                        )
                    )
                }

                if (!isUser && !isStreaming && !message.isError) {
                    Row(
                        modifier = Modifier.padding(top = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        IconButton(onClick = onCopy) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Copy reply", tint = TextSecondary, modifier = Modifier.size(16.dp))
                        }
                        IconButton(onClick = onSpeak) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Speak reply", tint = BlueGlow, modifier = Modifier.size(16.dp))
                        }
                        IconButton(
                            onClick = onRegenerate,
                            modifier = Modifier.testTag("chat_regenerate_button")
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = "Regenerate reply", tint = ElectricCyan, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}

/**
 * Glowing pulsing neural bars displayed while Ultron AI is composing a response.
 */
@Composable
private fun AnimatedAiWaveform() {
    val transition = rememberInfiniteTransition(label = "ai_wave")
    val barHeights = (0..4).map { idx ->
        transition.animateFloat(
            initialValue = 6f,
            targetValue = 22f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 380 + idx * 70),
                repeatMode = RepeatMode.Reverse
            ),
            label = "bar_$idx"
        )
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.padding(vertical = 4.dp)
    ) {
        barHeights.forEachIndexed { idx, h ->
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(h.value.dp)
                    .background(
                        if (idx % 2 == 0) ElectricBlue else ElectricCyan,
                        RoundedCornerShape(4.dp)
                    )
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text("Ultron AI is thinking...", color = BlueGlow, style = MaterialTheme.typography.bodySmall)
    }
}
