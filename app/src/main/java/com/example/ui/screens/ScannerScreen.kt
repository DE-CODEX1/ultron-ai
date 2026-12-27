package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.ui.VisionAnalysisState
import com.example.ui.components.CyberButton
import com.example.ui.components.CyberOutlinedButton
import com.example.ui.components.GlassCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.CyberGreen
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.ReactorCrimson
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack
import java.nio.ByteBuffer

@Composable
fun ScannerScreen(
    visionState: VisionAnalysisState,
    onAnalyzeBitmap: (Bitmap) -> Unit,
    onAnalyzeUri: (android.net.Uri) -> Unit,
    onToggleRecord: () -> Unit,
    onDismissResult: () -> Unit,
    contentPadding: PaddingValues = PaddingValues()
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var hasCameraPerm by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var useFrontCamera by remember { mutableStateOf(false) }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }

    val permLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { hasCameraPerm = it }

    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onAnalyzeUri(uri)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack)
            .padding(contentPadding)
            .padding(bottom = 92.dp)
    ) {
        if (hasCameraPerm) {
            val previewView = remember { PreviewView(context) }

            DisposableEffect(useFrontCamera, hasCameraPerm) {
                val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
                val executor = ContextCompat.getMainExecutor(context)
                val listener = Runnable {
                    try {
                        val provider = cameraProviderFuture.get()
                        val preview = Preview.Builder().build().also {
                            it.surfaceProvider = previewView.surfaceProvider
                        }
                        val capture = ImageCapture.Builder()
                            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                            .build()
                        imageCapture = capture
                        val selector = if (useFrontCamera) CameraSelector.DEFAULT_FRONT_CAMERA
                        else CameraSelector.DEFAULT_BACK_CAMERA
                        provider.unbindAll()
                        provider.bindToLifecycle(lifecycleOwner, selector, preview, capture)
                    } catch (e: Exception) {
                        Log.e("ScannerScreen", "CameraX bind failed", e)
                    }
                }
                cameraProviderFuture.addListener(listener, executor)
                onDispose {
                    runCatching { cameraProviderFuture.get().unbindAll() }
                }
            }

            AndroidView(
                factory = { previewView },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            // Permission prompt state with Photo Picker fallback
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                GlassCard(borderColor = ElectricCyan.copy(alpha = 0.5f)) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("ULTRON AI VISION", style = MaterialTheme.typography.headlineLarge.copy(color = TextPrimary))
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            "Grant camera permission for live scanning, or pick any photo to analyze with Gemini Vision.",
                            style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        CyberButton(
                            text = "Enable Camera",
                            onClick = { permLauncher.launch(Manifest.permission.CAMERA) },
                            testTag = "scanner_enable_camera",
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        CyberOutlinedButton(
                            text = "Analyze from Gallery",
                            onClick = {
                                galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            testTag = "scanner_pick_photo",
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        // HUD Telemetry Overlays
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = VoidBlack.copy(alpha = 0.72f),
                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.6f))
            ) {
                Text(
                    text = "• ULTRON AI VISION",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        color = ElectricCyan,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = VoidBlack.copy(alpha = 0.72f),
                border = BorderStroke(1.dp, NeonMagenta.copy(alpha = 0.6f))
            ) {
                Text(
                    text = if (useFrontCamera) "FRONT CAM" else "BACK CAM",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        color = NeonMagenta
                    ),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }

        // AI-Feed telemetry badge
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = VoidBlack.copy(alpha = 0.72f),
            border = BorderStroke(1.dp, if (visionState.isAnalyzing || hasCameraPerm) CyberGreen else ReactorCrimson),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 54.dp)
        ) {
            Text(
                text = when {
                    visionState.isAnalyzing -> "AI-FEED ANALYZING..."
                    visionState.isRecording -> "REC • AI-FEED LIVE"
                    hasCameraPerm -> "AI-FEED STANDBY"
                    else -> "AI-FEED OFFLINE"
                },
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    color = if (visionState.isAnalyzing || hasCameraPerm) CyberGreen else ReactorCrimson,
                    letterSpacing = 1.sp
                ),
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
            )
        }

        // Target Reticle Overlay
        Canvas(
            modifier = Modifier
                .size(230.dp)
                .align(Alignment.Center)
        ) {
            val len = 34.dp.toPx()
            val stroke = 3.dp.toPx()
            val w = size.width
            val h = size.height
            // Top-left
            drawLine(ElectricCyan, Offset(0f, 0f), Offset(len, 0f), stroke, StrokeCap.Round)
            drawLine(ElectricCyan, Offset(0f, 0f), Offset(0f, len), stroke, StrokeCap.Round)
            // Top-right
            drawLine(NeonMagenta, Offset(w, 0f), Offset(w - len, 0f), stroke, StrokeCap.Round)
            drawLine(NeonMagenta, Offset(w, 0f), Offset(w, len), stroke, StrokeCap.Round)
            // Bottom-left
            drawLine(NeonMagenta, Offset(0f, h), Offset(len, h), stroke, StrokeCap.Round)
            drawLine(NeonMagenta, Offset(0f, h), Offset(0f, h - len), stroke, StrokeCap.Round)
            // Bottom-right
            drawLine(ElectricCyan, Offset(w, h), Offset(w - len, h), stroke, StrokeCap.Round)
            drawLine(ElectricCyan, Offset(w, h), Offset(w, h - len), stroke, StrokeCap.Round)
            // Center crosshair
            drawLine(ElectricCyan.copy(alpha = 0.6f), Offset(w / 2f - 10.dp.toPx(), h / 2f), Offset(w / 2f + 10.dp.toPx(), h / 2f), 1.5.dp.toPx())
            drawLine(ElectricCyan.copy(alpha = 0.6f), Offset(w / 2f, h / 2f - 10.dp.toPx()), Offset(w / 2f, h / 2f + 10.dp.toPx()), 1.5.dp.toPx())
        }

        // Camera Controls Bottom Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(horizontal = 24.dp, vertical = 18.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // FLIP button
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = VoidBlack.copy(alpha = 0.8f),
                border = BorderStroke(1.dp, ElectricCyan),
                modifier = Modifier
                    .height(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { useFrontCamera = !useFrontCamera }
                    .testTag("scanner_flip_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Cameraswitch, null, tint = ElectricCyan, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("FLIP", color = ElectricCyan, style = MaterialTheme.typography.labelMedium)
                }
            }

            // Center White Capture Shutter
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .border(3.dp, ElectricCyan, CircleShape)
                    .padding(6.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .clickable(enabled = !visionState.isAnalyzing) {
                        val cap = imageCapture
                        if (hasCameraPerm && cap != null) {
                            cap.takePicture(
                                ContextCompat.getMainExecutor(context),
                                object : ImageCapture.OnImageCapturedCallback() {
                                    override fun onCaptureSuccess(image: ImageProxy) {
                                        val bmp = image.toBitmapCompat()
                                        image.close()
                                        if (bmp != null) onAnalyzeBitmap(bmp)
                                    }

                                    override fun onError(exception: ImageCaptureException) {
                                        Log.e("ScannerScreen", "Capture failed", exception)
                                    }
                                }
                            )
                        } else {
                            galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        }
                    }
                    .testTag("scanner_capture_button"),
                contentAlignment = Alignment.Center
            ) {
                if (visionState.isAnalyzing) {
                    CircularProgressIndicator(modifier = Modifier.size(28.dp), color = VoidBlack, strokeWidth = 3.dp)
                }
            }

            // REC toggle button
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = VoidBlack.copy(alpha = 0.8f),
                border = BorderStroke(1.dp, if (visionState.isRecording) ReactorCrimson else TextSecondary),
                modifier = Modifier
                    .height(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onToggleRecord)
                    .testTag("scanner_rec_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.FiberManualRecord,
                        null,
                        tint = if (visionState.isRecording) ReactorCrimson else TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "REC",
                        color = if (visionState.isRecording) ReactorCrimson else TextPrimary,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }

        // Gallery shortcut button top-right below status
        if (hasCameraPerm) {
            Surface(
                shape = CircleShape,
                color = VoidBlack.copy(alpha = 0.72f),
                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.5f)),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = 104.dp)
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable {
                        galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.PhotoLibrary, contentDescription = "Pick photo for Vision AI", tint = ElectricCyan, modifier = Modifier.size(22.dp))
                }
            }
        }
    }

    if (visionState.lastResult != null || visionState.error != null) {
        AlertDialog(
            onDismissRequest = onDismissResult,
            containerColor = SurfaceDark,
            title = {
                Text(
                    text = if (visionState.error != null) "Vision Scan Error" else "Ultron AI Vision Report",
                    color = if (visionState.error != null) ReactorCrimson else ElectricCyan
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (visionState.error != null) {
                        Text(visionState.error, color = ReactorCrimson, style = MaterialTheme.typography.bodySmall)
                    } else if (visionState.lastResult != null) {
                        StatusPill(text = "GEMINI VISION ANALYSIS", isPositive = true)
                        Text(visionState.lastResult, color = TextPrimary, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                CyberButton(text = "Close", onClick = onDismissResult)
            }
        )
    }
}

private fun ImageProxy.toBitmapCompat(): Bitmap? = runCatching {
    val buffer: ByteBuffer = planes[0].buffer
    val bytes = ByteArray(buffer.remaining())
    buffer.get(bytes)
    val raw = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return null
    val matrix = Matrix().apply { postRotate(imageInfo.rotationDegrees.toFloat()) }
    Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, matrix, true)
}.getOrNull()
