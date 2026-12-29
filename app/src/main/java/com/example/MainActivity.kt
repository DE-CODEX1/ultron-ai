package com.example

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai.configureAppCheck
import com.example.overlay.UltronOrbState
import com.example.overlay.UltronStateNotifier
import com.example.ui.AppScreen
import com.example.ui.UltronViewModel
import com.example.ui.components.UltronBottomDock
import com.example.ui.components.UltronTopBar
import com.example.ui.screens.AdvancedOrOptionalScreen
import com.example.ui.screens.BackupScreen
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.CodingWorkspaceScreen
import com.example.ui.screens.CommandHubScreen
import com.example.ui.screens.ConnectorsScreen
import com.example.ui.screens.DeepResearchScreen
import com.example.ui.screens.EmailSettingsScreen
import com.example.ui.screens.FeaturesScreen
import com.example.ui.screens.GroupsReportsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ImageStudioScreen
import com.example.ui.screens.InfoPageScreen
import com.example.ui.screens.LandingPageScreen
import com.example.ui.screens.MarketWatchlistScreen
import com.example.ui.screens.MemoriesScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.OverlayAndWidgetScreen
import com.example.ui.screens.PcPhoneBridgeScreen
import com.example.ui.screens.PersonalSettingsScreen
import com.example.ui.screens.ProductivityToolScreen
import com.example.ui.screens.RoutineBuilderScreen
import com.example.ui.screens.RulesScreen
import com.example.ui.screens.ScannerScreen
import com.example.ui.screens.SettingsMenuScreen
import com.example.ui.screens.SetupStep1Screen
import com.example.ui.screens.SetupStep2PermissionsScreen
import com.example.ui.screens.SetupStep3ServicesScreen
import com.example.ui.screens.SkillsScreen
import com.example.ui.screens.SmartHomeScreen
import com.example.ui.screens.SocialMediaScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.SubAgentsScreen
import com.example.ui.screens.UltronConfigScreen
import com.example.ui.screens.UltronDrawerContent
import com.example.ui.screens.WhiteboardScreen
import com.example.ui.theme.UltronTheme
import com.example.ui.theme.VoidBlack
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private var launchVoiceSignal by mutableIntStateOf(0)
    private var launchChatSignal by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent BEFORE UI/ViewModels
        configureAppCheck(this, intent)

        handleExternalTrigger(intent)

        // STEP 2: Enable edge-to-edge cyberpunk canvas
        enableEdgeToEdge()

        setContent {
            UltronTheme {
                UltronAppRoot(
                    launchVoiceSignal = launchVoiceSignal,
                    launchChatSignal = launchChatSignal
                )
                GitHubUpdateDialogHost(currentVersionName = "1.0")
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleExternalTrigger(intent)
    }

    private fun handleExternalTrigger(intent: Intent?) {
        if (intent?.getBooleanExtra(UltronStateNotifier.EXTRA_OPEN_VOICE, false) == true ||
            intent?.getBooleanExtra("trigger_voice", false) == true
        ) {
            intent.removeExtra(UltronStateNotifier.EXTRA_OPEN_VOICE)
            intent.removeExtra("trigger_voice")
            launchVoiceSignal += 1
        }
        if (intent?.getBooleanExtra(UltronStateNotifier.EXTRA_OPEN_CHAT, false) == true) {
            intent.removeExtra(UltronStateNotifier.EXTRA_OPEN_CHAT)
            launchChatSignal += 1
        }
    }
}

@Composable
private fun UltronAppRoot(
    launchVoiceSignal: Int = 0,
    launchChatSignal: Int = 0,
    vm: UltronViewModel = viewModel()
) {
    val context = LocalContext.current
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
    val networkStatus by vm.networkStatus.collectAsStateWithLifecycle()
    val imageGenState by vm.imageGenState.collectAsStateWithLifecycle()

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val liveVoiceManager = remember { UltronLiveVoiceManager(femaleVoiceName = "Aoede") }
    var liveOrbState by remember { mutableStateOf(UltronOrbState.IDLE) }

    val unreadCount = remember(notifications) { notifications.count { it.unread } }

    LaunchedEffect(statusMessage) {
        statusMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            vm.clearStatusMessage()
        }
    }

    fun startGeminiLiveSession() {
        if (liveVoiceManager.isRunning) {
            liveVoiceManager.stopVoice { orb ->
                liveOrbState = orb
                vm.setListening(false)
            }
            return
        }

        vm.setListening(true)
        liveOrbState = UltronOrbState.THINKING
        scope.launch {
            runCatching {
                liveVoiceManager.startVoice { orb ->
                    liveOrbState = orb
                    vm.setListening(orb == UltronOrbState.LISTENING || orb == UltronOrbState.THINKING)
                }
            }.onFailure { err ->
                vm.setListening(false)
                liveOrbState = UltronOrbState.IDLE
                vm.showToast(err.message ?: "Gemini Live voice failed to start.")
            }
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startGeminiLiveSession()
        } else {
            vm.setListening(false)
            liveOrbState = UltronOrbState.IDLE
            vm.showToast("Microphone permission is needed for Gemini Live voice.")
        }
    }

    fun launchVoiceCommand() {
        if (liveVoiceManager.isRunning) {
            startGeminiLiveSession()
            return
        }

        val hasMicPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        if (hasMicPermission) {
            startGeminiLiveSession()
        } else {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            liveVoiceManager.stopVoice()
        }
    }

    LaunchedEffect(isListening, isChatLoading, streamingText, liveOrbState) {
        val nextOrbState = when {
            liveVoiceManager.isRunning -> liveOrbState
            isListening -> UltronOrbState.LISTENING
            isChatLoading && streamingText.isNullOrEmpty() -> UltronOrbState.THINKING
            !streamingText.isNullOrEmpty() -> UltronOrbState.SPEAKING
            else -> UltronOrbState.IDLE
        }
        UltronStateNotifier.notifyState(context, nextOrbState)
    }

    LaunchedEffect(launchVoiceSignal) {
        if (launchVoiceSignal > 0) {
            launchVoiceCommand()
        }
    }

    LaunchedEffect(launchChatSignal) {
        if (launchChatSignal > 0) {
            vm.navigateTo(AppScreen.Chat)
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
                                networkStatus = networkStatus,
                                contentPadding = innerPadding
                            )

                            AppScreen.Features -> FeaturesScreen(
                                settings = settings,
                                networkStatus = networkStatus,
                                rulesCount = rules.count { it.enabled },
                                skillsEnabledCount = skills.count { it.enabled },
                                onNavigate = { vm.navigateTo(it) },
                                onSelectPersonality = { mode ->
                                    vm.updateSettings { it.copy(personalityMode = mode) }
                                    vm.showToast("Personality: $mode")
                                },
                                onToggleWakeWord = { enabled ->
                                    vm.updateSettings { it.copy(autoStartWakeWord = enabled) }
                                },
                                onToggleVoiceGuardian = { enabled ->
                                    vm.updateSettings { it.copy(voiceGuardianEnabled = enabled) }
                                },
                                onToggleWeakNetwork = { enabled ->
                                    vm.updateSettings { it.copy(weakNetworkMode = enabled) }
                                    vm.showToast(if (enabled) "Weak Network Lite Mode ON" else "Standard AI Mode ON")
                                },
                                onMicClick = { launchVoiceCommand() },
                                onActionFeedback = { vm.showToast(it) },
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
                                onRegenerate = { vm.regenerateLastReply() },
                                onClearChat = { vm.clearChatHistory() },
                                onCopiedToast = { vm.showToast("Copied to clipboard") },
                                networkStatus = networkStatus,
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

                            AppScreen.StudyWhiteboard -> WhiteboardScreen(
                                isLoading = isToolLoading,
                                output = toolOutput,
                                onAskUltron = { vm.runQuickAiTool(it) },
                                onClearOutput = { vm.clearToolOutput() },
                                contentPadding = innerPadding
                            )

                            AppScreen.DeepResearch -> DeepResearchScreen(
                                isLoading = isToolLoading,
                                output = toolOutput,
                                onRunResearch = { vm.runQuickAiTool(it) },
                                onClearOutput = { vm.clearToolOutput() },
                                contentPadding = innerPadding
                            )

                            AppScreen.WebsiteCoding -> CodingWorkspaceScreen(
                                isLoading = isToolLoading,
                                output = toolOutput,
                                onGenerateCode = { vm.runQuickAiTool(it) },
                                contentPadding = innerPadding
                            )

                            AppScreen.PictureStudio -> ImageStudioScreen(
                                imageState = imageGenState,
                                onGenerate = { vm.generateStudioImage(it) },
                                onClear = { vm.clearImageGenState() },
                                contentPadding = innerPadding
                            )

                            AppScreen.SmartHome -> SmartHomeScreen(contentPadding = innerPadding)

                            AppScreen.RoutineBuilder -> RoutineBuilderScreen(
                                onSaveWorkflow = { title, stepsCount, desc ->
                                    vm.addCustomWorkflow(title, stepsCount, desc)
                                },
                                onSavedToast = { vm.showToast(it) },
                                contentPadding = innerPadding
                            )

                            AppScreen.Markets -> MarketWatchlistScreen(
                                isLoading = isToolLoading,
                                output = toolOutput,
                                onAnalyzeWatchlist = { vm.runQuickAiTool(it) },
                                contentPadding = innerPadding
                            )

                            AppScreen.LandingPage -> LandingPageScreen(
                                onOpenHome = { vm.navigateTo(AppScreen.Home, clearBackStack = true) },
                                onOpenFeatures = { vm.navigateTo(AppScreen.Features) },
                                onOpenScreen = { vm.navigateTo(it) },
                                contentPadding = innerPadding
                            )

                            AppScreen.Marketing,
                            AppScreen.Documents,
                            AppScreen.LiveGameCommentary -> ProductivityToolScreen(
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

                            AppScreen.OverlayWidget -> OverlayAndWidgetScreen(
                                onToast = { vm.showToast(it) },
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
                            modifier = Modifier.align(Alignment.BottomCenter)
                        )
                    }
                }
            }
        }
    }
}
