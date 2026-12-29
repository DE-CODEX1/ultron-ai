package com.example.ui.screens

import android.graphics.Bitmap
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
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ai.AndroidActionsHelper
import com.example.ui.ImageGenUiState
import com.example.ui.components.CyberButton
import com.example.ui.components.CyberOutlinedButton
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.BlueContainer
import com.example.ui.theme.BlueGlow
import com.example.ui.theme.CardStroke
import com.example.ui.theme.CyberGreen
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.PendingAmber
import com.example.ui.theme.ReactorCrimson
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack
import kotlinx.coroutines.delay

private data class DrawStroke(val color: Color, val points: List<Offset>)

@Composable
fun WhiteboardScreen(
    isLoading: Boolean,
    output: String?,
    onAskUltron: (String) -> Unit,
    onClearOutput: () -> Unit,
    contentPadding: PaddingValues = PaddingValues()
) {
    val strokes = remember { mutableStateListOf<DrawStroke>() }
    val redoStack = remember { mutableStateListOf<DrawStroke>() }
    var currentPoints by remember { mutableStateOf<List<Offset>>(emptyList()) }
    var selectedColor by remember { mutableStateOf(ElectricCyan) }
    var prompt by remember { mutableStateOf("Explain photosynthesis step-by-step with a diagram guide.") }

    val swatches = listOf(ElectricCyan, ElectricBlue, NeonMagenta, CyberGreen, PendingAmber, Color.White)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack)
            .padding(contentPadding),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GlassCard(borderColor = ElectricBlue.copy(alpha = 0.5f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Interactive Whiteboard", style = MaterialTheme.typography.titleLarge.copy(color = TextPrimary))
                    StatusPill(text = "TOUCH CANVAS", isAccent = true)
                }
                Spacer(modifier = Modifier.height(10.dp))

                // Drawing Canvas
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(SurfaceElevated)
                        .border(1.dp, ElectricBlue.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                        .pointerInput(selectedColor) {
                            detectDragGestures(
                                onDragStart = { offset ->
                                    redoStack.clear()
                                    currentPoints = listOf(offset)
                                },
                                onDrag = { change, _ ->
                                    change.consume()
                                    currentPoints = currentPoints + change.position
                                },
                                onDragEnd = {
                                    if (currentPoints.isNotEmpty()) {
                                        strokes.add(DrawStroke(selectedColor, currentPoints))
                                        currentPoints = emptyList()
                                    }
                                }
                            )
                        }
                        .testTag("whiteboard_canvas")
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        // Subtle blueprint grid
                        val step = 32.dp.toPx()
                        var gx = step
                        while (gx < size.width) {
                            drawLine(Color.White.copy(alpha = 0.04f), Offset(gx, 0f), Offset(gx, size.height), 1f)
                            gx += step
                        }
                        var gy = step
                        while (gy < size.height) {
                            drawLine(Color.White.copy(alpha = 0.04f), Offset(0f, gy), Offset(size.width, gy), 1f)
                            gy += step
                        }

                        fun drawStroke(s: DrawStroke) {
                            if (s.points.size < 2) {
                                s.points.firstOrNull()?.let { drawCircle(s.color, 3.dp.toPx(), it) }
                                return
                            }
                            val path = Path().apply {
                                moveTo(s.points.first().x, s.points.first().y)
                                for (i in 1 until s.points.size) {
                                    lineTo(s.points[i].x, s.points[i].y)
                                }
                            }
                            drawPath(
                                path = path,
                                color = s.color,
                                style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )
                        }

                        strokes.forEach { drawStroke(it) }
                        if (currentPoints.isNotEmpty()) {
                            drawStroke(DrawStroke(selectedColor, currentPoints))
                        }
                    }

                    if (strokes.isEmpty() && currentPoints.isEmpty()) {
                        Text(
                            text = "Sketch here with your finger",
                            color = TextMuted,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Colors + Undo / Redo / Clear
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        swatches.forEach { c ->
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(c)
                                    .border(
                                        width = if (c == selectedColor) 2.5.dp else 1.dp,
                                        color = if (c == selectedColor) ElectricBlue else CardStroke,
                                        shape = CircleShape
                                    )
                                    .clickable { selectedColor = c }
                            )
                        }
                    }
                    Row {
                        IconButton(
                            onClick = {
                                if (strokes.isNotEmpty()) {
                                    redoStack.add(strokes.removeAt(strokes.lastIndex))
                                }
                            }
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Undo", tint = BlueGlow)
                        }
                        IconButton(
                            onClick = {
                                if (redoStack.isNotEmpty()) {
                                    strokes.add(redoStack.removeAt(redoStack.lastIndex))
                                }
                            }
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Redo, contentDescription = "Redo", tint = BlueGlow)
                        }
                        IconButton(
                            onClick = {
                                strokes.clear()
                                redoStack.clear()
                            }
                        ) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "Clear canvas", tint = ReactorCrimson)
                        }
                    }
                }
            }
        }

        item {
            GlassCard(borderColor = ElectricBlue.copy(alpha = 0.4f)) {
                OutlinedTextField(
                    value = prompt,
                    onValueChange = { prompt = it },
                    label = { Text("Ask ULTRON to teach or explain") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                CyberButton(
                    text = if (isLoading) "Explaining..." else "Explain with Gemini Tutor",
                    enabled = !isLoading,
                    onClick = {
                        onAskUltron("Act as a visual whiteboard tutor. Sketch an ASCII/bullet diagram and clearly explain: $prompt")
                    },
                    accentColor = ElectricBlue,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "whiteboard_explain_button"
                )
            }
        }

        if (output != null) {
            item {
                GlassCard(borderColor = CyberGreen.copy(alpha = 0.5f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(text = "TUTOR EXPLANATION", isPositive = true)
                        Text("Clear", color = TextSecondary, modifier = Modifier.clickable(onClick = onClearOutput).padding(8.dp))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(output, color = TextPrimary, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@Composable
fun DeepResearchScreen(
    isLoading: Boolean,
    output: String?,
    onRunResearch: (String) -> Unit,
    onClearOutput: () -> Unit,
    contentPadding: PaddingValues = PaddingValues()
) {
    val context = LocalContext.current
    var topic by remember { mutableStateOf("On-device AI assistants and privacy trends in 2026") }
    var stageIndex by remember { mutableIntStateOf(-1) }
    val stages = listOf("Research topic", "Searching", "Collecting sources", "Analyzing", "Generating report")

    LaunchedEffect(isLoading) {
        if (isLoading) {
            stageIndex = 0
            while (stageIndex < stages.lastIndex) {
                delay(1100L)
                stageIndex += 1
            }
        } else if (output != null) {
            stageIndex = stages.lastIndex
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
            GlassCard(borderColor = ElectricBlue.copy(alpha = 0.55f)) {
                Text("Deep Research Engine", style = MaterialTheme.typography.headlineMedium.copy(color = TextPrimary))
                Text(
                    "Structured multi-stage synthesis powered by Gemini.",
                    style = MaterialTheme.typography.bodySmall.copy(color = BlueGlow)
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = topic,
                    onValueChange = { topic = it },
                    label = { Text("Research topic") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                CyberButton(
                    text = if (isLoading) "Researching..." else "Start Deep Research",
                    enabled = !isLoading && topic.isNotBlank(),
                    onClick = {
                        onRunResearch("Write a comprehensive deep research report on: \"$topic\". Include Executive Summary, Key Findings, Comparative Breakdown, Risks, and Actionable Recommendations.")
                    },
                    accentColor = ElectricBlue,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "deep_research_run_button"
                )
            }
        }

        item {
            GlassCard(borderColor = CardStroke) {
                SectionHeader("RESEARCH PIPELINE", accentColor = ElectricCyan)
                stages.forEachIndexed { idx, label ->
                    val done = stageIndex > idx || (!isLoading && output != null)
                    val active = isLoading && stageIndex == idx
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (active) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = ElectricCyan, strokeWidth = 2.dp)
                        } else {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = if (done) CyberGreen else TextMuted.copy(alpha = 0.4f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "${idx + 1}. $label",
                            color = when {
                                active -> ElectricCyan
                                done -> TextPrimary
                                else -> TextMuted
                            },
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }

        if (output != null) {
            item {
                GlassCard(borderColor = CyberGreen.copy(alpha = 0.5f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(text = "REPORT READY", isPositive = true)
                        Row {
                            IconButton(onClick = { AndroidActionsHelper.shareText(context, output) }) {
                                Icon(Icons.Default.Share, contentDescription = "Share report", tint = BlueGlow)
                            }
                            Text("Clear", color = TextSecondary, modifier = Modifier.clickable(onClick = onClearOutput).padding(12.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(output, color = TextPrimary, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@Composable
fun CodingWorkspaceScreen(
    isLoading: Boolean,
    output: String?,
    onGenerateCode: (String) -> Unit,
    contentPadding: PaddingValues = PaddingValues()
) {
    val context = LocalContext.current
    var activeTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Prompt", "Code", "Preview", "Files")
    var prompt by remember { mutableStateOf("Build a responsive dark futuristic landing page hero section with glowing electric blue CTA button.") }
    var stageIdx by remember { mutableIntStateOf(-1) }
    val stages = listOf("Thinking", "Planning", "Writing code", "Building", "Preview ready")

    LaunchedEffect(isLoading) {
        if (isLoading) {
            stageIdx = 0
            while (stageIdx < stages.lastIndex) {
                delay(900L)
                stageIdx += 1
            }
        } else if (output != null) {
            stageIdx = stages.lastIndex
            activeTab = 1
        }
    }

    val generatedCode = output ?: "// Enter a prompt and tap Generate to synthesize real code."

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack)
            .padding(contentPadding)
            .padding(16.dp)
    ) {
        // Segmented Tabs
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            tabs.forEachIndexed { idx, label ->
                val active = idx == activeTab
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (active) ElectricBlue else SurfaceDark,
                    border = BorderStroke(1.dp, if (active) ElectricCyan else CardStroke),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { activeTab = idx }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            label,
                            color = if (active) VoidBlack else TextSecondary,
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (activeTab) {
                0 -> {
                    item {
                        GlassCard(borderColor = ElectricBlue.copy(alpha = 0.5f)) {
                            Text("AI Website / Code Builder", style = MaterialTheme.typography.titleLarge.copy(color = TextPrimary))
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = prompt,
                                onValueChange = { prompt = it },
                                label = { Text("Describe what to build") },
                                minLines = 4,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            CyberButton(
                                text = if (isLoading) "Building..." else "Generate Project",
                                enabled = !isLoading && prompt.isNotBlank(),
                                onClick = {
                                    onGenerateCode("Generate clean, production-style HTML/CSS or Kotlin code for: $prompt. Briefly list the file structure first, then the main code block.")
                                },
                                accentColor = ElectricBlue,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "coding_generate_button"
                            )
                        }
                    }
                    item {
                        GlassCard {
                            SectionHeader("BUILD PIPELINE", accentColor = BlueGlow)
                            val progress = if (stageIdx < 0) 0f else (stageIdx + 1f) / stages.size
                            LinearProgressIndicator(
                                progress = { progress },
                                color = ElectricCyan,
                                trackColor = SurfaceElevated,
                                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp))
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = if (stageIdx >= 0) stages[stageIdx] else "Ready to build",
                                color = if (stageIdx == stages.lastIndex) CyberGreen else BlueGlow,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }

                1 -> {
                    item {
                        GlassCard(borderColor = ElectricCyan.copy(alpha = 0.5f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Code, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Code Editor Output", color = TextPrimary, style = MaterialTheme.typography.titleMedium)
                                }
                                IconButton(onClick = { AndroidActionsHelper.shareText(context, generatedCode) }) {
                                    Icon(Icons.Default.Share, contentDescription = "Share code", tint = BlueGlow)
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = VoidBlack,
                                border = BorderStroke(1.dp, CardStroke),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = generatedCode,
                                    color = ElectricCyan,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 11.sp,
                                        lineHeight = 16.sp
                                    ),
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }
                }

                2 -> {
                    item {
                        GlassCard(borderColor = ElectricBlue.copy(alpha = 0.5f)) {
                            StatusPill(text = "VISUAL PREVIEW", isPositive = output != null, isAccent = output == null)
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = VoidBlack,
                                border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = if (output != null) "Preview Ready" else "No Build Yet",
                                        color = ElectricCyan,
                                        style = MaterialTheme.typography.headlineMedium
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = prompt,
                                        color = TextSecondary,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    CyberButton(
                                        text = "Open Code Tab",
                                        onClick = { activeTab = 1 },
                                        accentColor = ElectricBlue
                                    )
                                }
                            }
                        }
                    }
                }

                3 -> {
                    item {
                        GlassCard {
                            SectionHeader("PROJECT FILES", accentColor = BlueGlow)
                            listOf("index.html" to "Main layout", "styles.css" to "Dark electric blue theme", "app.js" to "Interactions", "README.md" to "Setup notes").forEach { (f, desc) ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp)
                                        .clickable { activeTab = 1 },
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Description, contentDescription = null, tint = BlueGlow, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(f, color = TextPrimary, style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily, fontSize = 13.sp))
                                        Text(desc, color = TextMuted, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ImageStudioScreen(
    imageState: ImageGenUiState,
    onGenerate: (String) -> Unit,
    onClear: () -> Unit,
    contentPadding: PaddingValues = PaddingValues()
) {
    var prompt by remember { mutableStateOf("Futuristic glowing electric blue AI assistant orb floating in a sleek dark obsidian studio, ultra clean lighting") }
    val pulse by rememberInfiniteTransition(label = "img_shimmer").animateFloat(
        initialValue = 0.2f,
        targetValue = 0.55f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Reverse),
        label = "alpha"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack)
            .padding(contentPadding),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GlassCard(borderColor = ElectricBlue.copy(alpha = 0.5f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("AI Image Studio", style = MaterialTheme.typography.headlineMedium.copy(color = TextPrimary))
                    StatusPill(text = "GEMINI IMAGE", isAccent = true)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "Powered by Firebase AI Logic (gemini-nano-banana-2.1). Image synthesis takes 30–60s and requires Blaze billing enabled on the Firebase project.",
                    color = TextSecondary,
                    style = MaterialTheme.typography.bodySmall
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = prompt,
                    onValueChange = { prompt = it },
                    label = { Text("Image prompt") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    CyberButton(
                        text = if (imageState is ImageGenUiState.Loading) "Synthesizing..." else "Generate",
                        enabled = imageState !is ImageGenUiState.Loading && prompt.isNotBlank(),
                        onClick = { onGenerate(prompt) },
                        accentColor = ElectricBlue,
                        modifier = Modifier.weight(1f),
                        testTag = "image_studio_generate_button"
                    )
                    if (imageState is ImageGenUiState.Success || imageState is ImageGenUiState.Error) {
                        CyberOutlinedButton(
                            text = "Reset",
                            onClick = onClear
                        )
                    }
                }
            }
        }

        item {
            GlassCard(borderColor = CardStroke) {
                when (imageState) {
                    is ImageGenUiState.Idle -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(SurfaceElevated),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = BlueGlow, modifier = Modifier.size(34.dp))
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Enter a prompt and tap Generate", color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }

                    is ImageGenUiState.Loading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(240.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            ElectricBlue.copy(alpha = pulse),
                                            SurfaceElevated,
                                            ElectricCyan.copy(alpha = pulse * 0.8f)
                                        )
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(color = ElectricCyan)
                                Spacer(modifier = Modifier.height(12.dp))
                                Text("Generating image (may take 30–60s)...", color = TextPrimary, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }

                    is ImageGenUiState.Success -> {
                        Image(
                            bitmap = imageState.bitmap.asImageBitmap(),
                            contentDescription = imageState.prompt,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        CyberOutlinedButton(
                            text = "Regenerate",
                            onClick = { onGenerate(prompt) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    is ImageGenUiState.Error -> {
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = ReactorCrimson, modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("Image generation unavailable", color = ReactorCrimson, style = MaterialTheme.typography.titleMedium)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(imageState.message, color = TextSecondary, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        CyberOutlinedButton(
                            text = "Retry",
                            onClick = { onGenerate(prompt) },
                            accentColor = ReactorCrimson,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}
