package com.example

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai.configureAppCheck
import com.example.ui.AppScreen
import com.example.ui.UltronViewModel
import com.example.ui.components.UltronBottomDock
import com.example.ui.components.UltronTopBar
import com.example.ui.screens.AdvancedOrOptionalScreen
import com.example.ui.screens.BackupScreen
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.CommandHubScreen
import com.example.ui.screens.ConnectorsScreen
import com.example.ui.screens.EmailSettingsScreen
import com.example.ui.screens.GroupsReportsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.InfoPageScreen
import com.example.ui.screens.MemoriesScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.PcPhoneBridgeScreen
import com.example.ui.screens.PersonalSettingsScreen
import com.example.ui.screens.ProductivityToolScreen
import com.example.ui.screens.RulesScreen
import com.example.ui.screens.ScannerScreen
import com.example.ui.screens.SettingsMenuScreen
import com.example.ui.screens.SetupStep1Screen
import com.example.ui.screens.SetupStep2PermissionsScreen
import com.example.ui.screens.SetupStep3ServicesScreen
import com.example.ui.screens.SkillsScreen
import com.example.ui.screens.SocialMediaScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.SubAgentsScreen
import com.example.ui.screens.UltronConfigScreen
import com.example.ui.screens.UltronDrawerContent
import com.example.ui.screens.UltronHomeControlScreen
import com.example.ui.theme.UltronTheme
import com.example.ui.theme.VoidBlack
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent BEFORE UI/ViewModels
        configureAppCheck(this, intent)

        // STEP 2: Enable edge-to-edge cyberpunk canvas
        enableEdgeToEdge()

        setContent {
            UltronTheme {
                UltronAppRoot()
                GitHubUpdateDialogHost(currentVersionName = "1.0")
            }
        }
    }
}

@Composable
private fun UltronAppRoot(
    vm: UltronViewModel = viewModel()
) {
    val currentScreen by vm.currentScreen.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val messages by vm.messages.collectAsStateWithLifecycle()
    val streamingText by vm.streamingText.collectAsStateWithLifecycle()
    val isChatLoading by vm.isChatLoading.collectAsStateWithLifecycle()
    val workflows by vm.workflows.collectAsStateWithLifecycle()
    val workflowRunState by vm.workflowRunState.collectAsStateWithLifecycle()
    val rules by vm.rules.collectAsStateWithLifecycle()
    val skills by vm.skills.collectAsStateWithLifecycle()
    val moods by vm.moods.collectAsStateWithLifecycle()
    val waGroups by vm.whatsappGroups.collectAsStateWithLifecycle()
    val reportFormats by vm.reportFormats.collectAsStateWithLifecycle()
    val notifications by vm.notifications.collectAsStateWithLifecycle()
    val aiTestState by vm.aiTestState.collectAsStateWithLifecycle()
    val smtpTestState by vm.smtpTestState.collectAsStateWithLifecycle()
    val visionState by vm.visionState.collectAsStateWithLifecycle()
    val weatherState by vm.weatherState.collectAsStateWithLifecycle()
    val statusMessage by vm.statusMessage.collectAsStateWithLifecycle()
    val toolOutput by vm.toolOutput.collectAsStateWithLifecycle()
    val isToolLoading by vm.isToolLoading.collectAsStateWithLifecycle()
    val isListening by vm.isListening.collectAsStateWithLifecycle()

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val unreadCount = remember(notifications) { notifications.count { it.unread } }

    LaunchedEffect(statusMessage) {
        statusMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            vm.clearStatusMessage()
        }
    }

    // Real Android Speech-to-Text Launcher for the floating Mic button
    val speechLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        vm.setListening(false)
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                vm.navigateTo(AppScreen.Chat)
                vm.sendChatMessage(spoken, speakReply = true)
            }
        }
    }

    fun launchVoiceCommand() {
        vm.setListening(true)
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to Ultron AI...")
        }
        runCatching {
            speechLauncher.launch(intent)
        }.onFailure {
            vm.setListening(false)
            vm.showToast("Voice recognizer unavailable on this device. Use Chat instead.")
        }
    }

    BackHandler(enabled = drawerState.isOpen) {
        scope.launch { drawerState.close() }
    }
    BackHandler(
        enabled = !drawerState.isOpen &&
            currentScreen != AppScreen.Splash &&
            currentScreen != AppScreen.SetupStep1 &&
            currentScreen != AppScreen.Home
    ) {
        vm.navigateBack()
    }

    when (currentScreen) {
        AppScreen.Splash -> {
            SplashScreen(onFinished = { vm.finishSplash() })
        }

        AppScreen.SetupStep1 -> {
            SetupStep1Screen(
                settings = settings,
                aiTestState = aiTestState,
                onSaveKeyHint = { k -> vm.updateSettings { it.copy(customGeminiKeyHint = k) } },
                onTestKey = { vm.testAiConnection() },
                onContinue = { vm.navigateTo(AppScreen.SetupStep2) }
            )
        }

        AppScreen.SetupStep2 -> {
            SetupStep2PermissionsScreen(
                onContinue = { vm.navigateTo(AppScreen.SetupStep3) },
                onBack = { vm.navigateBack() }
            )
        }

        AppScreen.SetupStep3 -> {
            SetupStep3ServicesScreen(
                onFinish = { vm.completeSetup() }
            )
        }

        else -> {
            ModalNavigationDrawer(
                drawerState = drawerState,
                gesturesEnabled = currentScreen.isMainTab,
                drawerContent = {
                    UltronDrawerContent(
                        currentScreen = currentScreen,
                        settings = settings,
                        onNavigate = { target ->
                            scope.launch { drawerState.close() }
                            vm.navigateTo(target)
                        }
                    )
                }
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(VoidBlack)
                ) {
                    Scaffold(
                        containerColor = VoidBlack,
                        snackbarHost = {
                            SnackbarHost(
                                hostState = snackbarHostState,
                                modifier = Modifier.padding(bottom = if (currentScreen.isMainTab) 90.dp else 0.dp)
                            )
                        },
                        topBar = {
                            UltronTopBar(
                                title = currentScreen.title,
                                showBack = !currentScreen.isMainTab,
                                unreadCount = unreadCount,
                                onMenuOrBackClick = {
                                    if (currentScreen.isMainTab) {
                                        scope.launch { drawerState.open() }
                                    } else {
                                        vm.navigateBack()
                                    }
                                },
                                onNotificationClick = { vm.navigateTo(AppScreen.Notifications) },
                                onAvatarClick = { vm.navigateTo(AppScreen.Settings) }
                            )
                        }
                    ) { innerPadding ->
                        when (currentScreen) {
                            AppScreen.Home -> HomeScreen(
                                settings = settings,
                                weather = weatherState,
                                moods = moods,
                                isListening = isListening,
                                onActivateBoost = { vm.activateFreeModeBoost() },
                                onRefreshWeather = { vm.refreshWeather() },
                                onLogMood = { m, s -> vm.logMood(m, s) },
                                onSelectPersonality = { mode ->
                                    vm.updateSettings { it.copy(personalityMode = mode) }
                                    vm.showToast("Personality: $mode")
                                },
                                onQuickAction = { prompt ->
                                    vm.navigateTo(AppScreen.Chat)
                                    vm.sendChatMessage(prompt)
                                },
                                onSendPrompt = { prompt ->
                                    vm.navigateTo(AppScreen.Chat)
                                    vm.sendChatMessage(prompt)
                                },
                                onOpenScreen = { vm.navigateTo(it) },
                                onMicClick = { launchVoiceCommand() },
                                contentPadding = innerPadding
                            )

                            AppScreen.Chat -> ChatScreen(
                                settings = settings,
                                messages = messages,
                                streamingText = streamingText,
                                isLoading = isChatLoading,
                                onSendMessage = { txt, uri, label, mime ->
                                    vm.sendChatMessage(txt, uri, label, mime)
                                },
                                onMicClick = { launchVoiceCommand() },
                                onSpeak = { vm.speakText(it) },
                                onClearChat = { vm.clearChatHistory() },
                                onCopiedToast = { vm.showToast("Copied to clipboard") },
                                contentPadding = innerPadding
                            )

                            AppScreen.Memories -> MemoriesScreen(
                                workflows = workflows,
                                runState = workflowRunState,
                                onRunWorkflow = { wf, input -> vm.runWorkflow(wf, input) },
                                onDismissRunResult = { vm.dismissWorkflowResult() },
                                onAddWorkflow = { t, s, d -> vm.addCustomWorkflow(t, s, d) },
                                onDeleteWorkflow = { vm.deleteWorkflow(it) },
                                onOpenBackup = { vm.navigateTo(AppScreen.Backup) },
                                contentPadding = innerPadding
                            )

                            AppScreen.Scanner -> ScannerScreen(
                                visionState = visionState,
                                onAnalyzeBitmap = { vm.analyzeBitmapFrame(it) },
                                onAnalyzeUri = { vm.analyzeImageUri(it) },
                                onToggleRecord = { vm.toggleScannerRecording() },
                                onDismissResult = { vm.clearVisionResult() },
                                contentPadding = innerPadding
                            )

                            AppScreen.UltronHome -> CommandHubScreen(
                                settings = settings,
                                rulesCount = rules.count { it.enabled },
                                skillsEnabledCount = skills.count { it.enabled },
                                onNavigate = { vm.navigateTo(it) },
                                onSelectPersonality = { mode ->
                                    vm.updateSettings { it.copy(personalityMode = mode) }
                                    vm.showToast("Personality: $mode")
                                },
                                onToggleWeakNetwork = { enabled ->
                                    vm.updateSettings { it.copy(weakNetworkMode = enabled) }
                                    vm.showToast(if (enabled) "Weak Network Lite Mode ON" else "Standard AI Mode ON")
                                },
                                onMicClick = { launchVoiceCommand() },
                                onActionFeedback = { vm.showToast(it) },
                                contentPadding = innerPadding
                            )

                            AppScreen.Markets,
                            AppScreen.Marketing,
                            AppScreen.Documents,
                            AppScreen.WebsiteCoding,
                            AppScreen.StudyWhiteboard,
                            AppScreen.DeepResearch,
                            AppScreen.LiveGameCommentary,
                            AppScreen.PictureStudio -> ProductivityToolScreen(
                                screen = currentScreen,
                                isLoading = isToolLoading,
                                output = toolOutput,
                                onRunPrompt = { vm.runQuickAiTool(it) },
                                onClearOutput = { vm.clearToolOutput() },
                                contentPadding = innerPadding
                            )

                            AppScreen.Rules -> RulesScreen(
                                rules = rules,
                                onAddRule = { vm.addRule(it) },
                                onToggleRule = { vm.toggleRule(it) },
                                onDeleteRule = { vm.deleteRule(it) },
                                contentPadding = innerPadding
                            )

                            AppScreen.PcPhone -> PcPhoneBridgeScreen(
                                settings = settings,
                                onUpdateHost = { host, paired ->
                                    vm.updateSettings { it.copy(pcHostName = host, pcBridgePaired = paired) }
                                    vm.showToast(if (paired) "PC bridge paired" else "PC bridge unpaired")
                                },
                                contentPadding = innerPadding
                            )

                            AppScreen.PrivacyPolicy,
                            AppScreen.About,
                            AppScreen.Upgrade -> InfoPageScreen(
                                screen = currentScreen,
                                settings = settings,
                                onBoostEnergy = { vm.activateFreeModeBoost() },
                                contentPadding = innerPadding
                            )

                            AppScreen.Notifications -> NotificationsScreen(
                                alerts = notifications,
                                onMarkAllRead = { vm.markAllNotificationsRead() },
                                onClearAll = { vm.clearNotifications() },
                                contentPadding = innerPadding
                            )

                            AppScreen.Settings -> SettingsMenuScreen(
                                onOpen = { vm.navigateTo(it) },
                                contentPadding = innerPadding
                            )

                            AppScreen.PersonalSettings -> PersonalSettingsScreen(
                                settings = settings,
                                aiTestState = aiTestState,
                                onUpdate = { vm.updateSettings(it) },
                                onTestGemini = { vm.testAiConnection() },
                                onSavedToast = { vm.showToast(it) },
                                contentPadding = innerPadding
                            )

                            AppScreen.UltronConfig -> UltronConfigScreen(
                                settings = settings,
                                onUpdate = { vm.updateSettings(it) },
                                onPreviewVoice = { profile, variant -> vm.previewVoice(profile, variant) },
                                onSavedToast = { vm.showToast(it) },
                                contentPadding = innerPadding
                            )

                            AppScreen.Skills -> SkillsScreen(
                                skills = skills,
                                onToggleSkill = { vm.toggleSkill(it) },
                                onInstallSkill = { vm.installSkill(it) },
                                onInstallAll = { vm.installAllSkills() },
                                onRefresh = { vm.refreshSkillCatalog() },
                                contentPadding = innerPadding
                            )

                            AppScreen.SubAgents -> SubAgentsScreen(
                                settings = settings,
                                onUpdate = { vm.updateSettings(it) },
                                onSavedToast = { vm.showToast(it) },
                                contentPadding = innerPadding
                            )

                            AppScreen.EmailSettings -> EmailSettingsScreen(
                                settings = settings,
                                smtpState = smtpTestState,
                                onUpdate = { vm.updateSettings(it) },
                                onCheckConnection = { vm.checkSmtpConnection() },
                                onClearSmtp = { vm.clearSmtpConfig() },
                                onSavedToast = { vm.showToast(it) },
                                contentPadding = innerPadding
                            )

                            AppScreen.GroupsReports -> GroupsReportsScreen(
                                groups = waGroups,
                                formats = reportFormats,
                                onAddGroup = { vm.addWhatsAppGroup(it) },
                                onDeleteGroup = { vm.deleteWhatsAppGroup(it) },
                                onAddFormat = { n, t -> vm.addReportFormat(n, t) },
                                onDeleteFormat = { vm.deleteReportFormat(it) },
                                contentPadding = innerPadding
                            )

                            AppScreen.SocialMedia -> SocialMediaScreen(
                                settings = settings,
                                onUpdate = { vm.updateSettings(it) },
                                onGenerateQuote = { vm.generateMorningQuote() },
                                onSavedToast = { vm.showToast(it) },
                                contentPadding = innerPadding
                            )

                            AppScreen.Connectors -> ConnectorsScreen(
                                settings = settings,
                                onToggleConnector = { vm.toggleConnector(it) },
                                contentPadding = innerPadding
                            )

                            AppScreen.Backup -> BackupScreen(
                                onExportJson = { vm.exportBackupJson() },
                                onImportJson = { vm.importBackupJson(it) },
                                onToast = { vm.showToast(it) },
                                contentPadding = innerPadding
                            )

                            AppScreen.Advanced -> AdvancedOrOptionalScreen(
                                isAdvanced = true,
                                settings = settings,
                                onUpdate = { vm.updateSettings(it) },
                                onOpenPermissions = { vm.navigateTo(AppScreen.SetupStep2) },
                                contentPadding = innerPadding
                            )

                            AppScreen.OptionalIntegrations -> AdvancedOrOptionalScreen(
                                isAdvanced = false,
                                settings = settings,
                                onUpdate = { vm.updateSettings(it) },
                                onOpenPermissions = { vm.navigateTo(AppScreen.SetupStep2) },
                                contentPadding = innerPadding
                            )

                            else -> {}
                        }
                    }

                    // Persistent Floating Bottom Dock on Main Tabs
                    if (currentScreen.isMainTab) {
                        UltronBottomDock(
                            currentScreen = currentScreen,
                            isListening = isListening,
                            onSelectScreen = { vm.navigateTo(it, clearBackStack = (it == AppScreen.Home)) },
                            onMicClick = { launchVoiceCommand() },
                            modifier = Modifier.align(Alignment.BottomCenter)
                        )
                    }
                }
            }
        }
    }
}
