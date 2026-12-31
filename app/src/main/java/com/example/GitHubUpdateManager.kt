package com.example

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

data class GitHubReleaseInfo(
    val tagName: String,
    val apkDownloadUrl: String,
    val releaseNotes: String
)

object GitHubUpdateManager {
    private const val LATEST_RELEASE_URL =
        "https://api.github.com/repos/DE-CODEX1/ultron-ai/releases/latest"

    suspend fun fetchLatestRelease(currentVersionName: String): GitHubReleaseInfo? =
        withContext(Dispatchers.IO) {
            var connection: HttpURLConnection? = null
            try {
                connection = (URL(LATEST_RELEASE_URL).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    setRequestProperty("Accept", "application/vnd.github+json")
                    connectTimeout = 10000
                    readTimeout = 10000
                }

                if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                    return@withContext null
                }

                val responseText = connection.inputStream.bufferedReader().use { it.readText() }
                val json = JSONObject(responseText)
                val tagName = json.optString("tag_name", "").trim()
                val body = json.optString("body", "New improvements and fixes are ready.")
                val assets = json.optJSONArray("assets") ?: return@withContext null

                var apkUrl = ""
                for (i in 0 until assets.length()) {
                    val asset = assets.optJSONObject(i) ?: continue
                    val name = asset.optString("name", "")
                    val url = asset.optString("browser_download_url", "")
                    if (name.endsWith(".apk", ignoreCase = true) && url.isNotBlank()) {
                        apkUrl = url
                        break
                    }
                }

                if (tagName.isBlank() || apkUrl.isBlank()) {
                    return@withContext null
                }

                val cleanCurrent = currentVersionName.removePrefix("v").trim()
                val cleanLatest = tagName.removePrefix("v").trim()

                if (cleanLatest.isNotEmpty() && cleanLatest != cleanCurrent) {
                    GitHubReleaseInfo(
                        tagName = tagName,
                        apkDownloadUrl = apkUrl,
                        releaseNotes = body
                    )
                } else {
                    null
                }
            } catch (_: Exception) {
                null
            } finally {
                connection?.disconnect()
            }
        }

    suspend fun downloadAndInstallApk(activity: Activity, apkUrl: String): String? =
        withContext(Dispatchers.IO) {
            var connection: HttpURLConnection? = null
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
                    !activity.packageManager.canRequestPackageInstalls()
                ) {
                    withContext(Dispatchers.Main) {
                        val settingsIntent = Intent(
                            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                            Uri.parse("package:${activity.packageName}")
                        )
                        activity.startActivity(settingsIntent)
                    }
                    return@withContext "Allow 'Install unknown apps' for Ultron AI, then tap Update again."
                }

                val updatesDir = File(activity.cacheDir, "updates").apply { mkdirs() }
                val apkFile = File(updatesDir, "ultron-update.apk")

                connection = (URL(apkUrl).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 15000
                    readTimeout = 30000
                }

                if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                    return@withContext "Failed to download APK (HTTP ${connection.responseCode})."
                }

                connection.inputStream.use { input ->
                    FileOutputStream(apkFile).use { output ->
                        val buffer = ByteArray(8192)
                        while (true) {
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                        }
                        output.flush()
                    }
                }

                val apkUri = FileProvider.getUriForFile(
                    activity,
                    "${activity.packageName}.fileprovider",
                    apkFile
                )

                val installIntent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(apkUri, "application/vnd.android.package-archive")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }

                withContext(Dispatchers.Main) {
                    activity.startActivity(installIntent)
                }
                null
            } catch (e: Exception) {
                e.localizedMessage ?: "Update installation failed."
            } finally {
                connection?.disconnect()
            }
        }
}

@Composable
fun UpgradeCheckDialog(
    currentVersionName: String,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val scope = rememberCoroutineScope()

    var isChecking by remember { mutableStateOf(true) }
    var releaseInfo by remember { mutableStateOf<GitHubReleaseInfo?>(null) }
    var isDownloading by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(currentVersionName) {
        isChecking = true
        statusMessage = null
        releaseInfo = GitHubUpdateManager.fetchLatestRelease(currentVersionName)
        isChecking = false
    }

    AlertDialog(
        onDismissRequest = {
            if (!isDownloading) onDismiss()
        },
        title = {
            Text(
                text = when {
                    isChecking -> "Checking for Upgrade..."
                    releaseInfo != null -> "Upgrade Available (${releaseInfo!!.tagName})"
                    else -> "No New Upgrade"
                }
            )
        },
        text = {
            Text(
                text = when {
                    statusMessage != null -> statusMessage!!
                    isChecking -> "Checking GitHub releases for new features and fixes..."
                    releaseInfo != null -> releaseInfo!!.releaseNotes.take(300)
                    else -> "You are already using the latest version ($currentVersionName)."
                }
            )
        },
        confirmButton = {
            if (releaseInfo != null) {
                Button(
                    enabled = !isDownloading && activity != null,
                    onClick = {
                        val targetActivity = activity ?: return@Button
                        isDownloading = true
                        statusMessage = "Downloading update..."
                        scope.launch {
                            val err = GitHubUpdateManager.downloadAndInstallApk(
                                activity = targetActivity,
                                apkUrl = releaseInfo!!.apkDownloadUrl
                            )
                            isDownloading = false
                            if (err != null) {
                                statusMessage = err
                            }
                        }
                    }
                ) {
                    Text(if (isDownloading) "Downloading..." else "Upgrade Now")
                }
            } else {
                TextButton(onClick = onDismiss) {
                    Text("OK")
                }
            }
        },
        dismissButton = {
            if (releaseInfo != null && !isDownloading) {
                TextButton(onClick = onDismiss) {
                    Text("Later")
                }
            }
        }
    )
}

@Composable
fun UpgradeDrawerButton(
    currentVersionName: String,
    onCloseDrawer: () -> Unit = {}
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val scope = rememberCoroutineScope()

    var availableRelease by remember { mutableStateOf<GitHubReleaseInfo?>(null) }
    var showDialog by remember { mutableStateOf(false) }
    var isChecking by remember { mutableStateOf(false) }
    var isDownloading by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(currentVersionName) {
        availableRelease = GitHubUpdateManager.fetchLatestRelease(currentVersionName)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !isChecking && !isDownloading) {
                val existing = availableRelease
                if (existing != null) {
                    statusMessage = null
                    showDialog = true
                    onCloseDrawer()
                } else {
                    isChecking = true
                    scope.launch {
                        val found = GitHubUpdateManager.fetchLatestRelease(currentVersionName)
                        isChecking = false
                        if (found != null) {
                            availableRelease = found
                            statusMessage = null
                            showDialog = true
                            onCloseDrawer()
                        } else {
                            statusMessage = "You are already on the latest version ($currentVersionName)."
                            showDialog = true
                        }
                    }
                }
            }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.SystemUpdate,
            contentDescription = "Upgrade",
            tint = if (availableRelease != null) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            modifier = Modifier.size(22.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = when {
                    isChecking -> "Checking Update..."
                    availableRelease != null -> "Upgrade (${availableRelease!!.tagName})"
                    else -> "Upgrade"
                },
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (availableRelease != null) FontWeight.SemiBold else FontWeight.Normal,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = if (availableRelease != null) {
                    "New version ready to install"
                } else {
                    "Check for new features & fixes"
                },
                style = MaterialTheme.typography.bodySmall,
                color = if (availableRelease != null) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        }
    }

    if (showDialog) {
        val release = availableRelease
        AlertDialog(
            onDismissRequest = {
                if (!isDownloading) {
                    showDialog = false
                }
            },
            title = {
                Text(
                    text = if (release != null) {
                        "New Update Available (${release.tagName})"
                    } else {
                        "App Upgrade"
                    }
                )
            },
            text = {
                Text(
                    text = statusMessage
                        ?: release?.releaseNotes?.take(300)
                        ?: "No new release found right now."
                )
            },
            confirmButton = {
                if (release != null) {
                    Button(
                        enabled = !isDownloading && activity != null,
                        onClick = {
                            val targetActivity = activity ?: return@Button
                            isDownloading = true
                            statusMessage = "Downloading update..."
                            scope.launch {
                                val errorMsg = GitHubUpdateManager.downloadAndInstallApk(
                                    activity = targetActivity,
                                    apkUrl = release.apkDownloadUrl
                                )
                                isDownloading = false
                                if (errorMsg != null) {
                                    statusMessage = errorMsg
                                }
                            }
                        }
                    ) {
                        Text(if (isDownloading) "Downloading..." else "Upgrade Now")
                    }
                } else {
                    TextButton(onClick = { showDialog = false }) {
                        Text("OK")
                    }
                }
            },
            dismissButton = {
                if (release != null && !isDownloading) {
                    TextButton(onClick = { showDialog = false }) {
                        Text("Later")
                    }
                }
            }
        )
    }
}

@Composable
fun GitHubUpdateDialogHost(currentVersionName: String) {
    val context = LocalContext.current
    val activity = context as? Activity
    val scope = rememberCoroutineScope()

    var availableRelease by remember { mutableStateOf<GitHubReleaseInfo?>(null) }
    var isDownloading by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(currentVersionName) {
        availableRelease = GitHubUpdateManager.fetchLatestRelease(currentVersionName)
    }

    val release = availableRelease ?: return

    AlertDialog(
        onDismissRequest = {
            if (!isDownloading) {
                availableRelease = null
            }
        },
        title = {
            Text(text = "New Update Available (${release.tagName})")
        },
        text = {
            Text(
                text = statusMessage ?: release.releaseNotes.take(300)
            )
        },
        confirmButton = {
            Button(
                enabled = !isDownloading && activity != null,
                onClick = {
                    val targetActivity = activity ?: return@Button
                    isDownloading = true
                    statusMessage = "Downloading update..."
                    scope.launch {
                        val errorMsg = GitHubUpdateManager.downloadAndInstallApk(
                            activity = targetActivity,
                            apkUrl = release.apkDownloadUrl
                        )
                        isDownloading = false
                        if (errorMsg != null) {
                            statusMessage = errorMsg
                        }
                    }
                }
            ) {
                Text(if (isDownloading) "Downloading..." else "Update Now")
            }
        },
        dismissButton = {
            if (!isDownloading) {
                TextButton(onClick = { availableRelease = null }) {
                    Text("Later")
                }
            }
        }
    )
}
