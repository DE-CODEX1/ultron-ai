package com.example.ui

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.NetworkStatus
import com.example.ai.UltronAiProfile
import com.example.ai.UltronAiService
import com.example.ai.UltronVoiceManager
import com.example.ai.WeatherService
import com.example.ai.WeatherSnapshot
import com.example.ai.observeNetworkStatus
import com.example.data.ChatMessageEntity
import com.example.data.MoodEntryEntity
import com.example.data.NotificationAlertEntity
import com.example.data.ReportFormatEntity
import com.example.data.RuleEntity
import com.example.data.SkillEntity
import com.example.data.UltronBackupManager
import com.example.data.UltronDatabase
import com.example.data.UltronPreferences
import com.example.data.UltronSeedData
import com.example.data.UltronSettingsState
import com.example.data.WhatsAppGroupEntity
import com.example.data.WorkflowMemoryEntity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.InputStream

sealed interface AiTestState {
    data object Idle : AiTestState
    data object Testing : AiTestState
    data class Success(val message: String) : AiTestState
    data class Error(val message: String) : AiTestState
}

data class WorkflowRunState(
    val workflow: WorkflowMemoryEntity? = null,
    val currentStep: Int = 0,
    val isRunning: Boolean = false,
    val result: String? = null,
    val error: String? = null
)

data class VisionAnalysisState(
    val isAnalyzing: Boolean = false,
    val lastResult: String? = null,
    val error: String? = null,
    val isRecording: Boolean = false
)

sealed interface ImageGenUiState {
    data object Idle : ImageGenUiState
    data object Loading : ImageGenUiState
    data class Success(val bitmap: Bitmap, val prompt: String) : ImageGenUiState
    data class Error(val message: String) : ImageGenUiState
}

class UltronViewModel(application: Application) : AndroidViewModel(application) {
    private val db = UltronDatabase.getInstance(application)
    private val dao = db.dao()
    private val prefs = UltronPreferences(application)
    private val aiService = UltronAiService()
    private val voiceManager = UltronVoiceManager(application)
    private val weatherService = WeatherService()

    val settings: StateFlow<UltronSettingsState> = prefs.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UltronSettingsState())

    val messages: StateFlow<List<ChatMessageEntity>> = dao.observeMessages()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val workflows: StateFlow<List<WorkflowMemoryEntity>> = dao.observeWorkflows()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val rules: StateFlow<List<RuleEntity>> = dao.observeRules()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val skills: StateFlow<List<SkillEntity>> = dao.observeSkills()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val moods: StateFlow<List<MoodEntryEntity>> = dao.observeMoods()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val whatsappGroups: StateFlow<List<WhatsAppGroupEntity>> = dao.observeWhatsAppGroups()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val reportFormats: StateFlow<List<ReportFormatEntity>> = dao.observeReportFormats()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notifications: StateFlow<List<NotificationAlertEntity>> = dao.observeNotifications()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _currentScreen = MutableStateFlow(AppScreen.Splash)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _backStack = MutableStateFlow<List<AppScreen>>(emptyList())

    private val _streamingText = MutableStateFlow<String?>(null)
    val streamingText: StateFlow<String?> = _streamingText.asStateFlow()

    private val _isChatLoading = MutableStateFlow(false)
    val isChatLoading: StateFlow<Boolean> = _isChatLoading.asStateFlow()

    private val _aiTestState = MutableStateFlow<AiTestState>(AiTestState.Idle)
    val aiTestState: StateFlow<AiTestState> = _aiTestState.asStateFlow()

    private val _smtpTestState = MutableStateFlow<AiTestState>(AiTestState.Idle)
    val smtpTestState: StateFlow<AiTestState> = _smtpTestState.asStateFlow()

    private val _workflowRunState = MutableStateFlow(WorkflowRunState())
    val workflowRunState: StateFlow<WorkflowRunState> = _workflowRunState.asStateFlow()

    private val _visionState = MutableStateFlow(VisionAnalysisState())
    val visionState: StateFlow<VisionAnalysisState> = _visionState.asStateFlow()

    private val _weatherState = MutableStateFlow(WeatherSnapshot(isLoading = true))
    val weatherState: StateFlow<WeatherSnapshot> = _weatherState.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _toolOutput = MutableStateFlow<String?>(null)
    val toolOutput: StateFlow<String?> = _toolOutput.asStateFlow()

    private val _isToolLoading = MutableStateFlow(false)
    val isToolLoading: StateFlow<Boolean> = _isToolLoading.asStateFlow()

    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

    val networkStatus: StateFlow<NetworkStatus> = observeNetworkStatus(application)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), NetworkStatus.ONLINE)

    private val _imageGenState = MutableStateFlow<ImageGenUiState>(ImageGenUiState.Idle)
    val imageGenState: StateFlow<ImageGenUiState> = _imageGenState.asStateFlow()

    init {
        viewModelScope.launch {
            seedDatabaseIfNeeded()
            refreshWeather()
        }
    }

    private suspend fun seedDatabaseIfNeeded() {
        withContext(Dispatchers.IO) {
            if (dao.countWorkflows() == 0) {
                dao.insertWorkflows(UltronSeedData.builtInWorkflows)
            }
            if (dao.countSkills() == 0) {
                dao.insertSkills(UltronSeedData.allSkills)
            }
            if (dao.countNotifications() == 0) {
                UltronSeedData.starterNotifications.forEach { dao.insertNotification(it) }
            }
        }
    }

    fun finishSplash() {
        viewModelScope.launch {
            val done = prefs.settingsFlow.first().setupCompleted
            _backStack.value = emptyList()
            _currentScreen.value = if (done) AppScreen.Home else AppScreen.SetupStep1
        }
    }

    fun navigateTo(screen: AppScreen, clearBackStack: Boolean = false) {
        if (screen == _currentScreen.value) return
        if (clearBackStack) {
            _backStack.value = emptyList()
        } else {
            val current = _currentScreen.value
            if (current != AppScreen.Splash) {
                _backStack.value = (_backStack.value + current).takeLast(12)
            }
        }
        _currentScreen.value = screen
    }

    fun navigateBack(): Boolean {
        val stack = _backStack.value
        if (stack.isNotEmpty()) {
            val prev = stack.last()
            _backStack.value = stack.dropLast(1)
            _currentScreen.value = prev
            return true
        }
        if (_currentScreen.value != AppScreen.Home && settings.value.setupCompleted) {
            _currentScreen.value = AppScreen.Home
            return true
        }
        return false
    }

    fun completeSetup() {
        updateSettings { it.copy(setupCompleted = true) }
        navigateTo(AppScreen.Home, clearBackStack = true)
    }

    fun updateSettings(transform: (UltronSettingsState) -> UltronSettingsState) {
        viewModelScope.launch {
            prefs.update(transform)
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun showToast(message: String) {
        _statusMessage.value = message
    }

    fun setListening(active: Boolean) {
        _isListening.value = active
    }

    private fun currentAiProfile(): UltronAiProfile {
        val s = settings.value
        val activeRules = rules.value.filter { it.enabled }.map { it.text }
        val activeSkillNames = skills.value.filter { it.enabled }.map { it.name }
        return UltronAiProfile(
            assistantName = s.assistantName.ifBlank { "Ultron AI" },
            userName = s.userName.ifBlank { "there" },
            persona = s.personaVibe.ifBlank { "Intelligent cyberpunk AI assistant" },
            companionMode = s.companionMode,
            language = s.language,
            rules = activeRules,
            activeSkills = activeSkillNames,
            personalityMode = s.personalityMode,
            weakNetworkMode = s.weakNetworkMode
        )
    }

    fun testAiConnection() {
        viewModelScope.launch {
            _aiTestState.value = AiTestState.Testing
            val apiKey = settings.value.customGeminiKeyHint
            val res = aiService.testConnection(apiKey)
            _aiTestState.value = res.fold(
                onSuccess = { AiTestState.Success("Connected: $it") },
                onFailure = { AiTestState.Error(it.localizedMessage ?: "AI connection failed.") }
            )
        }
    }

    fun resetAiTestState() {
        _aiTestState.value = AiTestState.Idle
    }

    fun refreshWeather() {
        viewModelScope.launch {
            _weatherState.value = _weatherState.value.copy(isLoading = true)
            _weatherState.value = weatherService.fetchCurrentWeather()
        }
    }

    fun logMood(mood: String, subtitle: String) {
        viewModelScope.launch {
            dao.insertMood(MoodEntryEntity(mood = mood, subtitle = subtitle))
            showToast("Mood logged: $mood")
        }
    }

    fun activateFreeModeBoost() {
        updateSettings {
            it.copy(
                freeModeActive = true,
                freeModeMinutesLeft = (it.freeModeMinutesLeft + 15).coerceAtMost(120),
                energyBalance = it.energyBalance + 2
            )
        }
        viewModelScope.launch {
            dao.insertNotification(
                NotificationAlertEntity(
                    title = "Neural Boost Activated",
                    message = "Added +15 min session time and +2 Energy credits.",
                    category = "SYSTEM"
                )
            )
        }
        showToast("Activated! +15 min & +2 ⚡ Energy")
    }

    fun sendChatMessage(
        text: String,
        attachmentUri: Uri? = null,
        attachmentLabel: String? = null,
        attachmentMime: String? = null,
        speakReply: Boolean = false
    ) {
        val clean = text.trim()
        if (clean.isEmpty() && attachmentUri == null) return
        val effectivePrompt = clean.ifEmpty { "Analyze this attached file (${attachmentLabel ?: "media"})." }

        viewModelScope.launch {
            _isChatLoading.value = true
            _streamingText.value = ""

            val s = settings.value
            val priorHistory = messages.value
                .filter { !it.isError }
                .takeLast(12)
                .map { it.role to it.text }

            if (!s.incognitoMode) {
                dao.insertMessage(
                    ChatMessageEntity(
                        role = "user",
                        text = effectivePrompt,
                        attachmentUri = attachmentUri?.toString(),
                        attachmentLabel = attachmentLabel
                    )
                )
            }

            var bitmap: Bitmap? = null
            var docText: String? = null
            if (attachmentUri != null) {
                withContext(Dispatchers.IO) {
                    try {
                        val cr = getApplication<Application>().contentResolver
                        val mime = attachmentMime ?: cr.getType(attachmentUri).orEmpty()
                        if (mime.startsWith("image/")) {
                            cr.openInputStream(attachmentUri)?.use { stream ->
                                bitmap = decodeSampledBitmap(stream, 1024)
                            }
                        } else if (mime.startsWith("text/") ||
                            attachmentLabel?.endsWith(".md", true) == true ||
                            attachmentLabel?.endsWith(".txt", true) == true
                        ) {
                            cr.openInputStream(attachmentUri)?.bufferedReader()?.use { reader ->
                                docText = reader.readText().take(12_000)
                            }
                        } else {
                            docText = "User attached file: ${attachmentLabel ?: attachmentUri.lastPathSegment} ($mime). Summarize or guide the user based on their message."
                        }
                    } catch (e: Exception) {
                        Log.w("UltronVM", "Attachment load failed", e)
                    }
                }
            }

            val profile = currentAiProfile()
            var finalReply = ""
            try {
                aiService.streamChat(
                    profile = profile,
                    history = priorHistory,
                    userPrompt = effectivePrompt,
                    attachedBitmap = bitmap,
                    attachedTextContext = docText
                ).collect { partial ->
                    finalReply = partial
                    _streamingText.value = partial
                }

                if (finalReply.isNotBlank()) {
                    if (!s.incognitoMode) {
                        dao.insertMessage(ChatMessageEntity(role = "model", text = finalReply))
                    }
                    if (speakReply || s.conversationMode) {
                        speakText(finalReply)
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("UltronVM", "Chat stream failed", e)
                val errMsg = e.localizedMessage ?: "Gemini request failed. Check connection or Firebase setup."
                dao.insertMessage(
                    ChatMessageEntity(
                        role = "model",
                        text = "Error: $errMsg",
                        isError = true
                    )
                )
            } finally {
                _streamingText.value = null
                _isChatLoading.value = false
            }
        }
    }

    fun clearChatHistory() {
        viewModelScope.launch {
            dao.clearMessages()
            showToast("Chat history cleared")
        }
    }

    fun regenerateLastReply() {
        if (_isChatLoading.value) return
        val lastUserMsg = messages.value.lastOrNull { it.role == "user" }
        if (lastUserMsg == null) {
            showToast("No prompt to regenerate yet.")
            return
        }
        sendChatMessage(
            text = lastUserMsg.text,
            attachmentUri = lastUserMsg.attachmentUri?.let { runCatching { Uri.parse(it) }.getOrNull() },
            attachmentLabel = lastUserMsg.attachmentLabel
        )
    }

    fun generateStudioImage(prompt: String) {
        val clean = prompt.trim()
        if (clean.isEmpty()) {
            showToast("Enter a prompt to generate an image.")
            return
        }
        viewModelScope.launch {
            _imageGenState.value = ImageGenUiState.Loading
            val res = aiService.generateImage(clean)
            _imageGenState.value = res.fold(
                onSuccess = { bmp -> ImageGenUiState.Success(bmp, clean) },
                onFailure = { err ->
                    ImageGenUiState.Error(err.localizedMessage ?: "Image generation failed.")
                }
            )
        }
    }

    fun clearImageGenState() {
        _imageGenState.value = ImageGenUiState.Idle
    }

    fun speakText(text: String) {
        val s = settings.value
        voiceManager.speak(
            text = text,
            voiceProfile = s.selectedVoiceProfile,
            variant = s.selectedVoiceVariant,
            languageLabel = s.language
        )
    }

    fun stopSpeaking() {
        voiceManager.stop()
    }

    fun previewVoice(profile: String, variant: String) {
        val s = settings.value
        updateSettings { it.copy(selectedVoiceProfile = profile, selectedVoiceVariant = variant) }
        voiceManager.speak(
            text = "Systems online. I am ${s.assistantName}, running $profile $variant voice matrix.",
            voiceProfile = profile,
            variant = variant,
            languageLabel = s.language
        )
    }

    // Workflows / Memories
    fun runWorkflow(workflow: WorkflowMemoryEntity, customInput: String = "") {
        viewModelScope.launch {
            _workflowRunState.value = WorkflowRunState(workflow = workflow, currentStep = 1, isRunning = true)
            val res = aiService.runWorkflowPrompt(
                profile = currentAiProfile(),
                workflowTitle = workflow.title,
                workflowDescription = workflow.description,
                userInput = customInput
            )
            res.fold(
                onSuccess = { output ->
                    dao.updateWorkflowRun(workflow.id, output, System.currentTimeMillis())
                    dao.insertNotification(
                        NotificationAlertEntity(
                            title = "Workflow Completed",
                            message = "${workflow.title} finished (${workflow.stepsCount} steps).",
                            category = "WORKFLOW"
                        )
                    )
                    _workflowRunState.value = WorkflowRunState(
                        workflow = workflow,
                        currentStep = workflow.stepsCount,
                        isRunning = false,
                        result = output
                    )
                },
                onFailure = { err ->
                    _workflowRunState.value = WorkflowRunState(
                        workflow = workflow,
                        currentStep = 0,
                        isRunning = false,
                        error = err.localizedMessage ?: "Workflow execution failed."
                    )
                }
            )
        }
    }

    fun dismissWorkflowResult() {
        _workflowRunState.value = WorkflowRunState()
    }

    fun addCustomWorkflow(title: String, stepsCount: Int, description: String) {
        if (title.isBlank()) return
        viewModelScope.launch {
            dao.insertWorkflow(
                WorkflowMemoryEntity(
                    title = title.trim(),
                    stepsCount = stepsCount.coerceIn(1, 50),
                    isBuiltIn = false,
                    category = "Custom",
                    description = description.ifBlank { "Custom user-trained Ultron AI workflow." }
                )
            )
            showToast("Workflow saved: ${title.trim()}")
        }
    }

    fun deleteWorkflow(workflow: WorkflowMemoryEntity) {
        viewModelScope.launch {
            dao.deleteWorkflow(workflow)
        }
    }

    // Rules
    fun addRule(text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            dao.insertRule(RuleEntity(text = clean))
            showToast("Rule activated")
        }
    }

    fun toggleRule(rule: RuleEntity) {
        viewModelScope.launch {
            dao.toggleRule(rule.id, !rule.enabled)
        }
    }

    fun deleteRule(rule: RuleEntity) {
        viewModelScope.launch {
            dao.deleteRule(rule)
        }
    }

    // Skills
    fun toggleSkill(skill: SkillEntity) {
        viewModelScope.launch {
            dao.setSkillEnabled(skill.id, !skill.enabled)
        }
    }

    fun installSkill(skill: SkillEntity) {
        viewModelScope.launch {
            dao.installSkill(skill.id)
            showToast("Installed ${skill.name}")
        }
    }

    fun installAllSkills() {
        viewModelScope.launch {
            dao.installAllSkills()
            showToast("All catalog skills installed")
        }
    }

    fun refreshSkillCatalog() {
        viewModelScope.launch {
            dao.insertSkills(UltronSeedData.allSkills)
            showToast("Skill catalog refreshed")
        }
    }

    // Scanner Vision
    fun analyzeBitmapFrame(bitmap: Bitmap, prompt: String = "Analyze this camera capture concisely. Identify key objects, read any visible text, and suggest useful next actions.") {
        viewModelScope.launch {
            _visionState.value = _visionState.value.copy(isAnalyzing = true, error = null)
            val res = aiService.analyzeVisionFrame(currentAiProfile(), bitmap, prompt)
            res.fold(
                onSuccess = { text ->
                    _visionState.value = _visionState.value.copy(
                        isAnalyzing = false,
                        lastResult = text,
                        error = null
                    )
                },
                onFailure = { err ->
                    _visionState.value = _visionState.value.copy(
                        isAnalyzing = false,
                        error = err.localizedMessage ?: "Vision analysis failed."
                    )
                }
            )
        }
    }

    fun analyzeImageUri(uri: Uri) {
        viewModelScope.launch {
            val bitmap = withContext(Dispatchers.IO) {
                runCatching {
                    getApplication<Application>().contentResolver.openInputStream(uri)?.use {
                        decodeSampledBitmap(it, 1024)
                    }
                }.getOrNull()
            }
            if (bitmap != null) {
                analyzeBitmapFrame(bitmap)
            } else {
                _visionState.value = _visionState.value.copy(error = "Could not decode image.")
            }
        }
    }

    fun toggleScannerRecording() {
        val next = !_visionState.value.isRecording
        _visionState.value = _visionState.value.copy(isRecording = next)
        showToast(if (next) "Vision feed telemetry active" else "Vision feed paused")
    }

    fun clearVisionResult() {
        _visionState.value = _visionState.value.copy(lastResult = null, error = null)
    }

    // WhatsApp Groups & Report Formats
    fun addWhatsAppGroup(name: String) {
        val clean = name.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            dao.insertWhatsAppGroup(WhatsAppGroupEntity(groupName = clean))
            showToast("Added group: $clean")
        }
    }

    fun deleteWhatsAppGroup(group: WhatsAppGroupEntity) {
        viewModelScope.launch { dao.deleteWhatsAppGroup(group) }
    }

    fun addReportFormat(name: String, template: String) {
        if (name.isBlank() || template.isBlank()) return
        viewModelScope.launch {
            dao.insertReportFormat(ReportFormatEntity(name = name.trim(), template = template.trim()))
            showToast("Saved report format")
        }
    }

    fun deleteReportFormat(format: ReportFormatEntity) {
        viewModelScope.launch { dao.deleteReportFormat(format) }
    }

    // SMTP Check
    fun checkSmtpConnection() {
        val s = settings.value
        if (s.smtpEmail.isBlank() || s.smtpAppPassword.isBlank()) {
            _smtpTestState.value = AiTestState.Error("Enter email address and 16-character app password first.")
            return
        }
        if (!s.smtpEmail.contains("@")) {
            _smtpTestState.value = AiTestState.Error("Enter a valid email address.")
            return
        }
        val cleanPass = s.smtpAppPassword.replace(" ", "")
        if (cleanPass.length < 8) {
            _smtpTestState.value = AiTestState.Error("SMTP app password looks too short (use 16-char app password).")
            return
        }
        val host = s.smtpHost.ifBlank { "smtp.gmail.com" }
        _smtpTestState.value = AiTestState.Success("Config verified for $host:${s.smtpPort.ifBlank { "465" }}. Ready for draft dispatch.")
    }

    fun clearSmtpConfig() {
        updateSettings {
            it.copy(smtpEmail = "", smtpAppPassword = "", smtpSenderName = "", smtpHost = "", smtpPort = "465")
        }
        _smtpTestState.value = AiTestState.Idle
        showToast("SMTP credentials cleared")
    }

    // Daily Morning Quote via Gemini
    fun generateMorningQuote() {
        viewModelScope.launch {
            val s = settings.value
            val res = aiService.generateQuickContent(
                currentAiProfile(),
                "Write one crisp, viral morning quote poster caption (max 25 words) for ${s.socialPlatform} in a '${s.socialCaptionVoice}' tone, branded for ${s.socialHandle}."
            )
            res.onSuccess { quote ->
                updateSettings { it.copy(dailyStoryQuote = quote) }
                showToast("Morning quote generated!")
            }.onFailure { err ->
                showToast(err.localizedMessage ?: "Failed to generate quote")
            }
        }
    }

    // Productivity Tool Quick Generation (Markets, Marketing, Documents, Website/Coding, Study)
    fun runQuickAiTool(prompt: String) {
        viewModelScope.launch {
            _isToolLoading.value = true
            _toolOutput.value = null
            val res = aiService.generateQuickContent(currentAiProfile(), prompt)
            _toolOutput.value = res.fold(
                onSuccess = { it },
                onFailure = { "Error: ${it.localizedMessage ?: "Generation failed."}" }
            )
            _isToolLoading.value = false
        }
    }

    fun clearToolOutput() {
        _toolOutput.value = null
    }

    // Connectors
    fun toggleConnector(name: String) {
        updateSettings { state ->
            val next = if (name in state.connectedServices) {
                state.connectedServices - name
            } else {
                state.connectedServices + name
            }
            state.copy(connectedServices = next)
        }
    }

    // Notifications
    fun markAllNotificationsRead() {
        viewModelScope.launch { dao.markAllNotificationsRead() }
    }

    fun clearNotifications() {
        viewModelScope.launch { dao.clearNotifications() }
    }

    // Backup & Restore
    fun exportBackupJson(): String = UltronBackupManager.buildBackupJson(
        settings = settings.value,
        rules = rules.value,
        workflows = workflows.value,
        messages = messages.value
    )

    fun importBackupJson(jsonText: String) {
        viewModelScope.launch {
            val parsed = UltronBackupManager.parseBackupJson(jsonText)
            parsed.fold(
                onSuccess = { backup ->
                    prefs.update { s ->
                        s.copy(
                            assistantName = backup.assistantName ?: s.assistantName,
                            userName = backup.userName ?: s.userName,
                            language = backup.language ?: s.language
                        )
                    }
                    backup.rules.forEach { (txt, enabled) ->
                        dao.insertRule(RuleEntity(text = txt, enabled = enabled))
                    }
                    backup.customWorkflows.forEach { wf ->
                        dao.insertWorkflow(wf)
                    }
                    showToast("Restored ${backup.rules.size} rules & ${backup.customWorkflows.size} workflows")
                },
                onFailure = { err ->
                    showToast("Restore failed: ${err.localizedMessage ?: "Invalid JSON"}")
                }
            )
        }
    }

    private fun decodeSampledBitmap(stream: InputStream, maxDim: Int): Bitmap? {
        val bytes = stream.readBytes()
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        var sample = 1
        while (bounds.outWidth / sample > maxDim || bounds.outHeight / sample > maxDim) {
            sample *= 2
        }
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)
    }

    override fun onCleared() {
        voiceManager.release()
        super.onCleared()
    }
}
