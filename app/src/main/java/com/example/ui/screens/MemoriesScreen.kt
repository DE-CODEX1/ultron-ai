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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.WorkflowMemoryEntity
import com.example.ui.WorkflowRunState
import com.example.ui.components.CyberButton
import com.example.ui.components.CyberOutlinedButton
import com.example.ui.components.GlassCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.CyanContainer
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
fun MemoriesScreen(
    workflows: List<WorkflowMemoryEntity>,
    runState: WorkflowRunState,
    onRunWorkflow: (WorkflowMemoryEntity, String) -> Unit,
    onDismissRunResult: () -> Unit,
    onAddWorkflow: (String, Int, String) -> Unit,
    onDeleteWorkflow: (WorkflowMemoryEntity) -> Unit,
    onOpenBackup: () -> Unit,
    contentPadding: PaddingValues = PaddingValues()
) {
    var selectedToRun by remember { mutableStateOf<WorkflowMemoryEntity?>(null) }
    var runInputText by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack)
            .padding(contentPadding),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Trained Workflows",
                        style = MaterialTheme.typography.headlineMedium.copy(color = TextPrimary)
                    )
                    Text(
                        text = "Tap Play to execute multi-step Gemini memory flows.",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                    )
                }
                CyberOutlinedButton(
                    text = "New",
                    onClick = { showAddDialog = true },
                    testTag = "memories_add_button"
                )
            }
        }

        items(workflows, key = { it.id }) { wf ->
            GlassCard(
                borderColor = if (wf.isBuiltIn) ElectricCyan.copy(alpha = 0.4f) else NeonMagenta.copy(alpha = 0.45f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (wf.isBuiltIn) CyanContainer else MagentaContainer,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Psychology,
                                contentDescription = null,
                                tint = if (wf.isBuiltIn) ElectricCyan else NeonMagenta
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = wf.title,
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = "${wf.stepsCount} steps • ${if (wf.isBuiltIn) "built-in" else "custom"}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (wf.isBuiltIn) ElectricCyan else NeonMagenta
                            )
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = wf.description,
                            style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary),
                            maxLines = 2
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    if (!wf.isBuiltIn) {
                        IconButton(onClick = { onDeleteWorkflow(wf) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete workflow", tint = ReactorCrimson, modifier = Modifier.size(20.dp))
                        }
                    }
                    Surface(
                        shape = CircleShape,
                        color = ElectricCyan,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .clickable {
                                selectedToRun = wf
                                runInputText = ""
                            }
                            .testTag("workflow_play_${wf.id}")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.PlayArrow, contentDescription = "Play ${wf.title}", tint = VoidBlack, modifier = Modifier.size(24.dp))
                        }
                    }
                }
            }
        }

        // Footer Cloud Backup & Restore card
        item {
            Spacer(modifier = Modifier.height(6.dp))
            GlassCard(
                borderColor = NeonMagenta.copy(alpha = 0.55f),
                containerColor = MagentaContainer.copy(alpha = 0.45f),
                onClick = onOpenBackup,
                modifier = Modifier.testTag("memories_backup_card")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CloudSync,
                        contentDescription = null,
                        tint = NeonMagenta,
                        modifier = Modifier.size(34.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Backup & restore (migration)",
                            style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary)
                        )
                        Text(
                            text = "Export or import trained memories, rules, and chats as JSON.",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                        )
                    }
                    StatusPill(text = "JSON", isAccent = true)
                }
            }
        }
    }

    // Input prompt dialog before running workflow
    selectedToRun?.let { wf ->
        AlertDialog(
            onDismissRequest = { selectedToRun = null },
            containerColor = SurfaceDark,
            title = { Text("Run '${wf.title}'", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "${wf.stepsCount} automated steps will execute using Gemini AI.",
                        color = TextSecondary,
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = runInputText,
                        onValueChange = { runInputText = it },
                        placeholder = { Text("Topic or prompt (optional)", color = TextMuted) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                CyberButton(
                    text = "Execute",
                    onClick = {
                        selectedToRun = null
                        onRunWorkflow(wf, runInputText)
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { selectedToRun = null }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }

    // Active workflow running / result modal
    if (runState.workflow != null) {
        AlertDialog(
            onDismissRequest = { if (!runState.isRunning) onDismissRunResult() },
            containerColor = SurfaceDark,
            title = {
                Text(
                    text = runState.workflow.title,
                    color = ElectricCyan
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (runState.isRunning) {
                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth(),
                            color = ElectricCyan,
                            trackColor = SurfaceElevated
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = NeonMagenta, strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Executing ${runState.workflow.stepsCount}-step workflow...", color = TextPrimary)
                        }
                    } else if (runState.error != null) {
                        Text("Error: ${runState.error}", color = ReactorCrimson)
                    } else if (runState.result != null) {
                        StatusPill(text = "COMPLETED • ${runState.workflow.stepsCount} STEPS", isPositive = true)
                        Text(runState.result, color = TextPrimary, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                if (!runState.isRunning) {
                    CyberButton(text = "Done", onClick = onDismissRunResult)
                }
            }
        )
    }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var steps by remember { mutableStateOf("6") }
        var desc by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = SurfaceDark,
            title = { Text("Create Workflow Memory", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Workflow name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = steps,
                        onValueChange = { steps = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Step count") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = desc,
                        onValueChange = { desc = it },
                        label = { Text("Blueprint instructions") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                CyberButton(
                    text = "Save",
                    onClick = {
                        onAddWorkflow(title, steps.toIntOrNull() ?: 5, desc)
                        showAddDialog = false
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}
