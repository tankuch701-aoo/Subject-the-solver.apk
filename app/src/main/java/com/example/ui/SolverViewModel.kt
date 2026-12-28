package com.example.ui

import android.app.Application
import android.net.Uri
import android.util.Log
import android.util.Patterns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.ApiKeyCheckResult
import com.example.data.ai.ApiKeySource
import com.example.data.ai.DiscoveredGeminiModel
import com.example.data.ai.GeminiApiClient
import com.example.data.ai.GeminiModelCatalog
import com.example.data.ai.GetKeyLinkCheckResult
import com.example.data.ai.GoogleArtImageSearcher
import com.example.data.ai.JarvisVoiceSpeaker
import com.example.data.ai.MissingGeminiApiKeyException
import com.example.data.curriculum.AppStrings
import com.example.data.curriculum.CountryCurriculum
import com.example.data.curriculum.CurriculumCatalog
import com.example.data.curriculum.GradeLevel
import com.example.data.curriculum.KhmerEssayLength
import com.example.data.curriculum.LocalizedUiStrings
import com.example.data.curriculum.RegionPolicy
import com.example.data.curriculum.SlashCommandHelper
import android.content.Context
import com.example.BuildConfig
import com.example.data.curriculum.SubjectCategory
import com.example.data.document.IllustrationStyle
import com.example.data.document.KhmerTextbookPrompts
import com.example.data.document.TextbookDocument
import com.example.data.document.TextbookFontFamily
import com.example.data.document.TextbookImageProcessor
import com.example.data.document.TextbookPageObject
import com.example.data.document.TextbookPdfExporter
import com.example.data.local.ApiKeyProfileMode
import com.example.data.local.AppDatabase
import com.example.data.local.AppSecurityGuard
import com.example.data.local.AttachmentStorage
import com.example.data.local.BrowserPlatformPreset
import com.example.data.local.ChatMessageEntity
import com.example.data.local.ChatSessionEntity
import com.example.data.local.GoogleAuthHelper
import com.example.data.local.GoogleSignInResult
import com.example.data.local.LocalUserEntity
import com.example.data.local.McpConnectorEntity
import com.example.data.local.McpConnectorManager
import com.example.data.local.OAuthTokenManager
import com.example.data.local.PasswordHasher
import com.example.data.local.PreferencesRepository
import com.example.data.local.PreparedAttachment
import com.example.data.update.ApkInstallLaunchResult
import com.example.data.update.AppUpdateManager
import com.example.data.update.RemoteUpdateInfo
import com.example.data.update.UpdateNotificationHelper
import com.example.ui.theme.AppUiTheme
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

data class SolverUiState(
    val country: CountryCurriculum = CurriculumCatalog.countries.first(),
    val customCountryName: String? = null,
    val languageCode: String = "km",
    val gradeLevel: GradeLevel = GradeLevel.UPPER_SECONDARY,
    val selectedSubject: SubjectCategory = SubjectCategory.ALL,
    val autoSolveOnAttach: Boolean = true,
    val selectedUiTheme: AppUiTheme = AppUiTheme.OCEAN_BLUE,
    val drawingModeEnabled: Boolean = true,
    val christmasBackgroundEnabled: Boolean = true,
    val selectedModelId: String = GeminiModelCatalog.defaultModel.id,
    val essayLength: KhmerEssayLength = KhmerEssayLength.AUTO,
    val strings: LocalizedUiStrings = AppStrings.forLanguage("km"),
    val sortedSubjects: List<SubjectCategory> = CurriculumCatalog.sortedSubjectsForCountry(CurriculumCatalog.countries.first()),
    val activeSessionId: Long? = null,
    val inputText: String = "",
    val pendingAttachment: PreparedAttachment? = null,
    val isGenerating: Boolean = false,
    val streamingText: String = "",
    val errorNotice: String? = null,
    val isApiKeyMissing: Boolean = false,
    val thailandBlockedNotice: Boolean = false,
    val curriculumDeepDiveText: String? = null,
    val isLoadingCurriculumDeepDive: Boolean = false,
    val apiKeyMode: ApiKeyProfileMode = ApiKeyProfileMode.NORMAL_GEMINI,
    val normalGeminiApiKey: String = "",
    val customOverrideApiKey: String = "",
    val customGeminiApiKey: String = "",
    val showOnlyFreeModels: Boolean = false,
    val activeKeySource: ApiKeySource = ApiKeySource.NONE,
    val keyCheckResult: ApiKeyCheckResult? = null,
    val isCheckingKey: Boolean = false,
    val linkCheckResult: GetKeyLinkCheckResult? = null,
    val isCheckingLink: Boolean = false,
    val availableLiveModels: List<DiscoveredGeminiModel> = emptyList(),
    val isLoadingLiveModels: Boolean = false,
    val liveModelsError: String? = null,
    // MCP Connectors Status & Logo Upload
    val testingMcpConnectorId: Long? = null,
    val mcpActionError: String? = null,
    val mcpActionStatus: String? = null,
    val pendingCustomMcpLogoPath: String? = null,
    // OAuth & Token Studio
    val generatedAccessToken: String = "",
    val oauthTokenVerified: Boolean = false,
    val authUseOAuth: Boolean = false,
    val tokenActionNotice: String? = null,
    val tokenActionError: String? = null,
    // Local Account Auth (Without Firebase)
    val isAuthLoaded: Boolean = false,
    val currentUser: LocalUserEntity? = null,
    val isAuthProcessing: Boolean = false,
    val authError: String? = null,
    val pendingAuthProfilePath: String? = null,
    // First-Join Onboarding Tutorial
    val hideOnboardingTutorial: Boolean = false,
    val showTutorialPopup: Boolean = false,
    // Voice input, Edit-and-replace & AI Speaking Mode
    val isListeningVoice: Boolean = false,
    val editingMessageId: Long? = null,
    val editingSessionId: Long? = null,
    val isSpeechModeEnabled: Boolean = false,
    val isJarvisSpeaking: Boolean = false,
    val speakingMessageId: Long? = null,
    // Google Account Authentication (Jetpack Credential Manager)
    val googleWebClientId: String = "",
    // Mandatory Online Update System
    val pendingMandatoryUpdate: RemoteUpdateInfo? = null,
    val isCheckingUpdate: Boolean = false,
    val isDownloadingUpdate: Boolean = false,
    val updateDownloadProgress: Float = 0f,
    val updateStatusMessage: String? = null,
    val updateErrorMessage: String? = null,
    val downloadedUpdateApkPath: String? = null,
    val awaitingUnknownSourcesPermission: Boolean = false,
    // Khmer Educational Textbook & Illustration Creator
    val textbookDocument: TextbookDocument = KhmerTextbookPrompts.createSampleStarterDocument(isKhmer = true),
    val isGeneratingTextbook: Boolean = false,
    val isGeneratingTextbookImage: Boolean = false,
    val isExportingTextbookPdf: Boolean = false,
    val textbookStatusMessage: String? = null,
    val textbookErrorMessage: String? = null,
    val lastExportedPdfPath: String? = null
) {
    val activeApiKeyInput: String
        get() = when (apiKeyMode) {
            ApiKeyProfileMode.CUSTOM_API_KEY -> customOverrideApiKey
            ApiKeyProfileMode.NORMAL_GEMINI -> normalGeminiApiKey
        }
}

class SolverViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = PreferencesRepository(application)
    private val chatDao = AppDatabase.getInstance(application).chatDao()
    private val geminiClient = GeminiApiClient(
        androidIdentityProvider = { AppSecurityGuard.getPackageAndCertSha1(application) }
    )
    private val googleSearcher = GoogleArtImageSearcher(application)
    private val jarvisSpeaker = JarvisVoiceSpeaker(
        context = application,
        mainScope = viewModelScope,
        geminiClient = geminiClient,
        apiKeyProvider = { _uiState.value.activeApiKeyInput },
        onSpeechNotice = { notice ->
            _uiState.update { it.copy(errorNotice = notice) }
        }
    ) { isSpeaking, msgId ->
        _uiState.update {
            it.copy(
                isJarvisSpeaking = isSpeaking,
                speakingMessageId = msgId
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        jarvisSpeaker.shutdown()
    }

    private val _uiState = MutableStateFlow(
        SolverUiState(
            isApiKeyMissing = !geminiClient.hasValidApiKey(),
            thailandBlockedNotice = RegionPolicy.isDeviceLocaleRestricted()
        )
    )
    val uiState: StateFlow<SolverUiState> = _uiState.asStateFlow()

    val sessions: StateFlow<List<ChatSessionEntity>> = chatDao.getAllSessions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val mcpConnectors: StateFlow<List<McpConnectorEntity>> = chatDao.getAllMcpConnectors()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _activeSessionId = MutableStateFlow<Long?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val messages: StateFlow<List<ChatMessageEntity>> = _activeSessionId
        .flatMapLatest { sessionId ->
            if (sessionId == null) flowOf(emptyList())
            else chatDao.getMessagesForSession(sessionId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private var activeGenerationJob: Job? = null
    private var hasDismissedTutorialThisSession = false
    private var lastLoadedModelsForKey: String? = null
    private var hasRunInitialUpdateCheck = false

    init {
        viewModelScope.launch {
            prefsRepo.preferencesFlow.collect { prefs ->
                val country = CurriculumCatalog.findCountryByCode(prefs.countryCode)
                    ?: CurriculumCatalog.countries.first()
                val user = prefs.loggedInUserId?.let { chatDao.getUserById(it) }
                if (prefs.loggedInUserId != null && user == null) {
                    prefsRepo.setLoggedInUserId(null)
                }

                val activeKeyInput = prefs.activeApiKeyInput
                val resolvedEffectiveKey = geminiClient.resolveEffectiveApiKey(activeKeyInput)
                _uiState.update { state ->
                    val shouldShowTutorial = user != null &&
                        !prefs.hideOnboardingTutorial &&
                        !hasDismissedTutorialThisSession
                    state.copy(
                        country = country,
                        customCountryName = prefs.customCountryName,
                        languageCode = prefs.languageCode,
                        gradeLevel = prefs.gradeLevel,
                        selectedSubject = prefs.selectedSubject,
                        autoSolveOnAttach = prefs.autoSolveOnAttach,
                        selectedUiTheme = prefs.selectedUiTheme,
                        drawingModeEnabled = prefs.drawingModeEnabled,
                        christmasBackgroundEnabled = prefs.christmasBackgroundEnabled,
                        selectedModelId = prefs.selectedModelId,
                        essayLength = prefs.essayLength,
                        strings = AppStrings.forLanguage(prefs.languageCode),
                        sortedSubjects = CurriculumCatalog.sortedSubjectsForCountry(country),
                        apiKeyMode = prefs.apiKeyMode,
                        normalGeminiApiKey = prefs.normalGeminiApiKey,
                        customOverrideApiKey = prefs.customGeminiApiKey,
                        customGeminiApiKey = activeKeyInput,
                        activeKeySource = geminiClient.resolveKeySource(activeKeyInput),
                        isApiKeyMissing = !geminiClient.hasValidApiKey(activeKeyInput),
                        generatedAccessToken = prefs.generatedAccessToken,
                        oauthTokenVerified = prefs.oauthTokenVerified,
                        authUseOAuth = prefs.authUseOAuth,
                        googleWebClientId = prefs.googleWebClientId,
                        isAuthLoaded = true,
                        currentUser = user,
                        hideOnboardingTutorial = prefs.hideOnboardingTutorial,
                        showTutorialPopup = if (state.showTutorialPopup) true else shouldShowTutorial
                    )
                }

                // Restore any persisted mandatory update and auto-clear once installed version catches up
                val persistedUpdate = RemoteUpdateInfo.fromJsonString(prefs.pendingUpdateJson)
                if (persistedUpdate != null) {
                    val stillOutdated = AppUpdateManager.isRemoteNewer(
                        BuildConfig.VERSION_CODE,
                        BuildConfig.VERSION_NAME,
                        persistedUpdate.versionCode,
                        persistedUpdate.versionName
                    )
                    if (stillOutdated) {
                        _uiState.update { it.copy(pendingMandatoryUpdate = persistedUpdate) }
                        UpdateNotificationHelper.showPersistentUpdateNotification(
                            getApplication(),
                            persistedUpdate,
                            prefs.languageCode.equals("km", ignoreCase = true)
                        )
                    } else {
                        prefsRepo.updatePendingUpdateJson(null)
                        UpdateNotificationHelper.cancelUpdateNotification(getApplication())
                        _uiState.update {
                            it.copy(pendingMandatoryUpdate = null, downloadedUpdateApkPath = null)
                        }
                    }
                }

                if (!hasRunInitialUpdateCheck) {
                    hasRunInitialUpdateCheck = true
                    checkForAppUpdates(silent = true)
                }

                if (resolvedEffectiveKey.isNotEmpty() && lastLoadedModelsForKey != resolvedEffectiveKey) {
                    lastLoadedModelsForKey = resolvedEffectiveKey
                    refreshAvailableModels(activeKeyInput)
                } else if (resolvedEffectiveKey.isEmpty()) {
                    lastLoadedModelsForKey = null
                    _uiState.update { it.copy(availableLiveModels = emptyList(), liveModelsError = null) }
                }
            }
        }
    }

    // --- Local Account Authentication (Without Firebase) ---

    fun clearAuthError() {
        _uiState.update { it.copy(authError = null) }
    }

    fun onAuthProfilePhotoPicked(uri: Uri) {
        viewModelScope.launch {
            AttachmentStorage.saveFromUri(getApplication(), uri)
                .onSuccess { attachment ->
                    if (!attachment.isImage) {
                        _uiState.update { it.copy(authError = "Please select an image file for profile photo.") }
                        return@onSuccess
                    }
                    val activeUser = _uiState.value.currentUser
                    if (activeUser != null) {
                        chatDao.updateUserProfile(activeUser.id, activeUser.name, attachment.localPath)
                        val refreshed = chatDao.getUserById(activeUser.id)
                        _uiState.update {
                            it.copy(
                                currentUser = refreshed,
                                pendingAuthProfilePath = attachment.localPath,
                                authError = null
                            )
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                pendingAuthProfilePath = attachment.localPath,
                                authError = null
                            )
                        }
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(authError = err.localizedMessage ?: "Failed to load profile photo.")
                    }
                }
        }
    }

    fun setAuthUseOAuth(useOAuth: Boolean) {
        _uiState.update { it.copy(authUseOAuth = useOAuth, authError = null) }
        viewModelScope.launch {
            prefsRepo.updateAuthUseOAuth(useOAuth)
        }
    }

    fun generateNewAccessToken() {
        val newToken = OAuthTokenManager.generateAccessToken()
        viewModelScope.launch {
            prefsRepo.updateGeneratedAccessToken(newToken)
            _uiState.update {
                it.copy(
                    generatedAccessToken = newToken,
                    oauthTokenVerified = false,
                    tokenActionNotice = if (it.languageCode.equals("km", ignoreCase = true)) {
                        "បានបង្កើត Token ថ្មីរួចរាល់ — ចុចចម្លងដើម្បីប្រើ OAuth"
                    } else {
                        "Generated new Token — copy & match it to authorize OAuth."
                    },
                    tokenActionError = null
                )
            }
        }
    }

    fun verifyTokenForOAuth(candidateToken: String): Boolean {
        val state = _uiState.value
        val matched = OAuthTokenManager.verifyTokenMatch(state.generatedAccessToken, candidateToken)
        if (matched) {
            viewModelScope.launch {
                prefsRepo.setOAuthTokenVerified(verified = true)
            }
            _uiState.update {
                it.copy(
                    oauthTokenVerified = true,
                    tokenActionNotice = it.strings.oauthSuccessBadge,
                    tokenActionError = null
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    oauthTokenVerified = false,
                    tokenActionNotice = null,
                    tokenActionError = it.strings.oauthMismatchError
                )
            }
        }
        return matched
    }

    fun clearTokenNotice() {
        _uiState.update { it.copy(tokenActionNotice = null, tokenActionError = null) }
    }

    fun signUpLocalAccount(
        name: String,
        email: String,
        password: String,
        confirmPassword: String,
        useOAuth: Boolean = _uiState.value.authUseOAuth,
        tokenInput: String = "",
        profilePathOverride: String? = null
    ) {
        val cleanName = name.trim()
        val cleanEmail = email.trim().lowercase()
        if (cleanName.length < 2) {
            _uiState.update { it.copy(authError = "Please enter your full name (at least 2 characters).") }
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            _uiState.update { it.copy(authError = "Please enter a valid email address.") }
            return
        }
        if (password.length < 6) {
            _uiState.update { it.copy(authError = "Password must be at least 6 characters.") }
            return
        }
        if (password != confirmPassword) {
            _uiState.update { it.copy(authError = "Passwords do not match. Please confirm your password.") }
            return
        }
        if (useOAuth && !OAuthTokenManager.verifyTokenMatch(_uiState.value.generatedAccessToken, tokenInput)) {
            _uiState.update { it.copy(authError = it.strings.oauthMismatchError) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isAuthProcessing = true, authError = null) }
            try {
                val existing = chatDao.getUserByEmail(cleanEmail)
                if (existing != null) {
                    _uiState.update {
                        it.copy(
                            isAuthProcessing = false,
                            authError = "An account with this email already exists. Please Sign In."
                        )
                    }
                    return@launch
                }

                val hash = withContext(Dispatchers.Default) {
                    PasswordHasher.hashPassword(password)
                }
                val profilePath = profilePathOverride ?: _uiState.value.pendingAuthProfilePath
                val newId = chatDao.insertUser(
                    LocalUserEntity(
                        name = cleanName,
                        email = cleanEmail,
                        passwordHash = hash,
                        profileImagePath = profilePath
                    )
                )
                val createdUser = chatDao.getUserById(newId)
                prefsRepo.setLoggedInUserId(newId)
                prefsRepo.setOAuthTokenVerified(verified = useOAuth, useOAuth = useOAuth)
                _uiState.update {
                    it.copy(
                        isAuthProcessing = false,
                        currentUser = createdUser,
                        pendingAuthProfilePath = null,
                        authError = null,
                        authUseOAuth = useOAuth,
                        oauthTokenVerified = useOAuth || it.oauthTokenVerified,
                        showTutorialPopup = !it.hideOnboardingTutorial && !hasDismissedTutorialThisSession
                    )
                }
            } catch (e: Exception) {
                Log.e(TAG, "Local sign-up failed", e)
                _uiState.update {
                    it.copy(
                        isAuthProcessing = false,
                        authError = e.localizedMessage ?: "Failed to create local account."
                    )
                }
            }
        }
    }

    fun signInLocalAccount(
        email: String,
        password: String,
        useOAuth: Boolean = _uiState.value.authUseOAuth,
        tokenInput: String = ""
    ) {
        val cleanEmail = email.trim().lowercase()
        if (cleanEmail.isBlank() || password.isBlank()) {
            _uiState.update { it.copy(authError = "Please enter both email and password.") }
            return
        }
        if (useOAuth && !OAuthTokenManager.verifyTokenMatch(_uiState.value.generatedAccessToken, tokenInput)) {
            _uiState.update { it.copy(authError = it.strings.oauthMismatchError) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isAuthProcessing = true, authError = null) }
            try {
                val user = chatDao.getUserByEmail(cleanEmail)
                if (user == null) {
                    _uiState.update {
                        it.copy(
                            isAuthProcessing = false,
                            authError = "No local account found for $cleanEmail. Create one in Sign Up."
                        )
                    }
                    return@launch
                }
                val valid = withContext(Dispatchers.Default) {
                    PasswordHasher.verifyPassword(password, user.passwordHash)
                }
                if (!valid) {
                    _uiState.update {
                        it.copy(
                            isAuthProcessing = false,
                            authError = "Incorrect password. Please try again."
                        )
                    }
                    return@launch
                }

                prefsRepo.setLoggedInUserId(user.id)
                prefsRepo.setOAuthTokenVerified(verified = useOAuth, useOAuth = useOAuth)
                _uiState.update {
                    it.copy(
                        isAuthProcessing = false,
                        currentUser = user,
                        pendingAuthProfilePath = null,
                        authError = null,
                        authUseOAuth = useOAuth,
                        oauthTokenVerified = useOAuth || it.oauthTokenVerified,
                        showTutorialPopup = !it.hideOnboardingTutorial && !hasDismissedTutorialThisSession
                    )
                }
            } catch (e: Exception) {
                Log.e(TAG, "Local sign-in failed", e)
                _uiState.update {
                    it.copy(
                        isAuthProcessing = false,
                        authError = e.localizedMessage ?: "Sign in failed."
                    )
                }
            }
        }
    }

    fun signOutLocalAccount() {
        viewModelScope.launch {
            prefsRepo.setLoggedInUserId(null)
            _uiState.update {
                it.copy(
                    currentUser = null,
                    pendingAuthProfilePath = null,
                    authError = null,
                    showTutorialPopup = false
                )
            }
        }
    }

    // --- First-Join & Reopen Tutorial Popup ---

    fun dismissTutorial(dontShowAgain: Boolean) {
        hasDismissedTutorialThisSession = true
        _uiState.update {
            it.copy(
                showTutorialPopup = false,
                hideOnboardingTutorial = dontShowAgain || it.hideOnboardingTutorial
            )
        }
        if (dontShowAgain) {
            viewModelScope.launch {
                prefsRepo.setHideOnboardingTutorial(true)
            }
        }
    }

    fun reopenTutorial() {
        hasDismissedTutorialThisSession = false
        _uiState.update { it.copy(showTutorialPopup = true) }
    }

    // --- MCP Connectors (Browser Connectors & Real Custom MCP + Server URLs) ---

    fun onMcpCustomLogoPicked(uri: Uri) {
        viewModelScope.launch {
            AttachmentStorage.saveFromUri(getApplication(), uri)
                .onSuccess { attachment ->
                    if (!attachment.isImage) {
                        _uiState.update {
                            it.copy(mcpActionError = "Please choose an image file for connector logo.")
                        }
                        return@onSuccess
                    }
                    _uiState.update {
                        it.copy(pendingCustomMcpLogoPath = attachment.localPath, mcpActionError = null)
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(mcpActionError = err.localizedMessage ?: "Failed to load logo image.")
                    }
                }
        }
    }

    fun clearPendingMcpLogo() {
        _uiState.update { it.copy(pendingCustomMcpLogoPath = null) }
    }

    fun addBrowserConnector(preset: BrowserPlatformPreset) {
        val current = mcpConnectors.value
        val existing = current.firstOrNull {
            it.url.equals(preset.url, ignoreCase = true) ||
                it.name.equals(preset.name, ignoreCase = true)
        }
        viewModelScope.launch {
            if (existing != null) {
                if (!existing.isEnabled) {
                    chatDao.setMcpConnectorEnabled(existing.id, true)
                }
                _uiState.update {
                    it.copy(
                        mcpActionError = null,
                        mcpActionStatus = "${preset.name} is already connected and enabled."
                    )
                }
                return@launch
            }
            val desc = if (_uiState.value.languageCode.equals("km", ignoreCase = true)) {
                preset.descriptionKm
            } else {
                preset.descriptionEn
            }
            val entity = McpConnectorEntity(
                name = preset.name,
                connectorType = "browser",
                url = preset.url,
                serverUrl = preset.url,
                iconKey = preset.iconKey,
                description = desc,
                isEnabled = true,
                lastStatusNote = "Browser Helper Ready"
            )
            chatDao.insertMcpConnector(entity)
            _uiState.update {
                it.copy(
                    mcpActionError = null,
                    mcpActionStatus = "${preset.name} added to MCP Connectors."
                )
            }
        }
    }

    fun addCustomMcpConnector(
        name: String,
        mcpServerUrl: String,
        serverUrl: String,
        customLogoPath: String?,
        useOAuth: Boolean,
        oauthTokenInput: String,
        iconKey: String,
        onSuccess: () -> Unit = {}
    ) {
        val validName = McpConnectorManager.validateConnectorName(name).getOrElse { err ->
            _uiState.update { it.copy(mcpActionError = err.localizedMessage ?: "Invalid connector name.", mcpActionStatus = null) }
            return
        }

        val cleanMcp = mcpServerUrl.trim()
        val cleanServer = serverUrl.trim()
        if (cleanMcp.isEmpty() && cleanServer.isEmpty()) {
            _uiState.update {
                it.copy(
                    mcpActionError = "Please enter an MCP Server URL and/or a normal Server URL.",
                    mcpActionStatus = null
                )
            }
            return
        }

        val validatedMcp = if (cleanMcp.isNotEmpty()) {
            McpConnectorManager.validateMcpUrl(cleanMcp).getOrElse { err ->
                _uiState.update { it.copy(mcpActionError = err.localizedMessage ?: "Invalid MCP Server URL.", mcpActionStatus = null) }
                return
            }
        } else {
            ""
        }

        val validatedServer = if (cleanServer.isNotEmpty()) {
            McpConnectorManager.validateMcpUrl(cleanServer).getOrElse { err ->
                _uiState.update { it.copy(mcpActionError = err.localizedMessage ?: "Invalid Server URL.", mcpActionStatus = null) }
                return
            }
        } else {
            ""
        }

        if (useOAuth && !OAuthTokenManager.verifyTokenMatch(_uiState.value.generatedAccessToken, oauthTokenInput)) {
            _uiState.update {
                it.copy(
                    mcpActionError = it.strings.oauthMismatchError,
                    mcpActionStatus = null
                )
            }
            return
        }

        viewModelScope.launch {
            if (useOAuth) {
                prefsRepo.setOAuthTokenVerified(verified = true)
            }
            val finalLogoPath = customLogoPath?.takeIf { it.isNotBlank() } ?: _uiState.value.pendingCustomMcpLogoPath
            val entity = McpConnectorEntity(
                name = validName,
                connectorType = "custom",
                url = validatedMcp.ifBlank { validatedServer },
                iconKey = iconKey.ifBlank { "hub" },
                description = if (validatedMcp.isNotBlank() && validatedServer.isNotBlank()) {
                    "Real MCP + Server URL"
                } else if (validatedMcp.isNotBlank()) {
                    "Real MCP Server"
                } else {
                    "Normal Server URL"
                },
                isEnabled = true,
                lastStatusNote = "Connecting...",
                customLogoPath = finalLogoPath,
                mcpServerUrl = validatedMcp,
                serverUrl = validatedServer,
                useOAuth = useOAuth,
                oauthVerified = useOAuth
            )
            val newId = chatDao.insertMcpConnector(entity)
            _uiState.update {
                it.copy(
                    pendingCustomMcpLogoPath = null,
                    oauthTokenVerified = useOAuth || it.oauthTokenVerified,
                    mcpActionError = null,
                    mcpActionStatus = "Connector '$validName' added — testing live MCP/Server connection..."
                )
            }
            onSuccess()
            testMcpConnector(entity.copy(id = newId))
        }
    }

    fun toggleMcpConnectorEnabled(connector: McpConnectorEntity) {
        viewModelScope.launch {
            chatDao.setMcpConnectorEnabled(connector.id, !connector.isEnabled)
        }
    }

    fun testMcpConnector(connector: McpConnectorEntity) {
        if (_uiState.value.testingMcpConnectorId != null) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    testingMcpConnectorId = connector.id,
                    mcpActionError = null,
                    mcpActionStatus = null
                )
            }
            val result = McpConnectorManager.testConnector(
                connector = connector,
                bearerToken = _uiState.value.generatedAccessToken
            )
            chatDao.updateMcpConnectorInspection(
                connectorId = connector.id,
                statusNote = result.statusMessage,
                toolsSummary = result.discoveredTools.joinToString(", "),
                oauthVerified = connector.oauthVerified
            )
            _uiState.update {
                it.copy(
                    testingMcpConnectorId = null,
                    mcpActionStatus = if (result.isSuccess) "${connector.name}: ${result.statusMessage}" else null,
                    mcpActionError = if (!result.isSuccess) "${connector.name}: ${result.statusMessage}" else null
                )
            }
        }
    }

    fun deleteMcpConnector(connectorId: Long) {
        viewModelScope.launch {
            chatDao.deleteMcpConnector(connectorId)
            _uiState.update {
                it.copy(mcpActionError = null, mcpActionStatus = null)
            }
        }
    }

    fun clearMcpNotice() {
        _uiState.update { it.copy(mcpActionError = null, mcpActionStatus = null) }
    }

    // --- Solver, API Profile Dropdown & Preferences Controls ---

    fun selectApiKeyMode(mode: ApiKeyProfileMode) {
        lastLoadedModelsForKey = null
        viewModelScope.launch {
            prefsRepo.updateApiKeyMode(mode)
            val newActiveKey = when (mode) {
                ApiKeyProfileMode.CUSTOM_API_KEY -> _uiState.value.customOverrideApiKey
                ApiKeyProfileMode.NORMAL_GEMINI -> _uiState.value.normalGeminiApiKey
            }
            _uiState.update {
                it.copy(
                    apiKeyMode = mode,
                    customGeminiApiKey = newActiveKey,
                    activeKeySource = geminiClient.resolveKeySource(newActiveKey),
                    isApiKeyMissing = !geminiClient.hasValidApiKey(newActiveKey),
                    keyCheckResult = null,
                    liveModelsError = null
                )
            }
            if (geminiClient.resolveEffectiveApiKey(newActiveKey).isNotEmpty()) {
                refreshAvailableModels(newActiveKey)
            }
        }
    }

    fun toggleFreeModelsFilter(onlyFree: Boolean) {
        _uiState.update { it.copy(showOnlyFreeModels = onlyFree) }
    }

    fun selectModel(modelId: String) {
        val safeModel = GeminiModelCatalog.sanitizeOrMigrateModelId(modelId)
        _uiState.update { it.copy(selectedModelId = safeModel) }
        viewModelScope.launch {
            prefsRepo.updateSelectedModel(safeModel)
        }
    }

    fun refreshAvailableModels(candidateKey: String = _uiState.value.activeApiKeyInput) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingLiveModels = true, liveModelsError = null) }
            geminiClient.fetchAvailableModels(candidateKey)
                .onSuccess { liveList ->
                    _uiState.update {
                        it.copy(
                            isLoadingLiveModels = false,
                            availableLiveModels = liveList,
                            liveModelsError = null
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isLoadingLiveModels = false,
                            liveModelsError = err.localizedMessage
                        )
                    }
                }
        }
    }

    fun selectEssayLength(@Suppress("UNUSED_PARAMETER") length: KhmerEssayLength) {
        _uiState.update { it.copy(essayLength = KhmerEssayLength.AUTO) }
        viewModelScope.launch {
            prefsRepo.updateEssayLength(KhmerEssayLength.AUTO)
        }
    }

    fun saveApiKey(rawKey: String) {
        val sanitized = GeminiApiClient.sanitizeApiKey(rawKey)
        val currentMode = _uiState.value.apiKeyMode
        lastLoadedModelsForKey = null
        viewModelScope.launch {
            if (currentMode == ApiKeyProfileMode.CUSTOM_API_KEY) {
                prefsRepo.updateCustomGeminiApiKey(sanitized)
            } else {
                prefsRepo.updateNormalGeminiApiKey(sanitized)
            }
            _uiState.update {
                it.copy(
                    normalGeminiApiKey = if (currentMode == ApiKeyProfileMode.NORMAL_GEMINI) sanitized else it.normalGeminiApiKey,
                    customOverrideApiKey = if (currentMode == ApiKeyProfileMode.CUSTOM_API_KEY) sanitized else it.customOverrideApiKey,
                    customGeminiApiKey = sanitized,
                    activeKeySource = geminiClient.resolveKeySource(sanitized),
                    isApiKeyMissing = !geminiClient.hasValidApiKey(sanitized),
                    isCheckingKey = true
                )
            }
            val result = geminiClient.verifyApiKey(sanitized)
            _uiState.update {
                it.copy(
                    isCheckingKey = false,
                    keyCheckResult = result,
                    isApiKeyMissing = !geminiClient.hasValidApiKey(sanitized)
                )
            }
            if (result.isValid || geminiClient.resolveEffectiveApiKey(sanitized).isNotEmpty()) {
                refreshAvailableModels(sanitized)
            }
        }
    }

    fun clearApiKey() {
        val currentMode = _uiState.value.apiKeyMode
        lastLoadedModelsForKey = null
        viewModelScope.launch {
            if (currentMode == ApiKeyProfileMode.CUSTOM_API_KEY) {
                prefsRepo.updateCustomGeminiApiKey("")
            } else {
                prefsRepo.updateNormalGeminiApiKey("")
            }
            _uiState.update {
                it.copy(
                    normalGeminiApiKey = if (currentMode == ApiKeyProfileMode.NORMAL_GEMINI) "" else it.normalGeminiApiKey,
                    customOverrideApiKey = if (currentMode == ApiKeyProfileMode.CUSTOM_API_KEY) "" else it.customOverrideApiKey,
                    customGeminiApiKey = "",
                    activeKeySource = geminiClient.resolveKeySource(""),
                    isApiKeyMissing = !geminiClient.hasValidApiKey(""),
                    keyCheckResult = null,
                    availableLiveModels = emptyList(),
                    liveModelsError = null
                )
            }
        }
    }

    fun verifyApiKey(candidateKey: String) {
        val sanitizedInput = GeminiApiClient.sanitizeApiKey(candidateKey)
        val currentMode = _uiState.value.apiKeyMode
        val effectiveCandidate = sanitizedInput.ifEmpty { _uiState.value.activeApiKeyInput }
        viewModelScope.launch {
            _uiState.update { it.copy(isCheckingKey = true) }
            val result = geminiClient.verifyApiKey(effectiveCandidate)
            if (result.isValid && sanitizedInput.isNotEmpty()) {
                if (currentMode == ApiKeyProfileMode.CUSTOM_API_KEY) {
                    prefsRepo.updateCustomGeminiApiKey(sanitizedInput)
                } else {
                    prefsRepo.updateNormalGeminiApiKey(sanitizedInput)
                }
            }
            _uiState.update {
                it.copy(
                    isCheckingKey = false,
                    normalGeminiApiKey = if (result.isValid && sanitizedInput.isNotEmpty() && currentMode == ApiKeyProfileMode.NORMAL_GEMINI) sanitizedInput else it.normalGeminiApiKey,
                    customOverrideApiKey = if (result.isValid && sanitizedInput.isNotEmpty() && currentMode == ApiKeyProfileMode.CUSTOM_API_KEY) sanitizedInput else it.customOverrideApiKey,
                    customGeminiApiKey = if (result.isValid && sanitizedInput.isNotEmpty()) sanitizedInput else it.customGeminiApiKey,
                    activeKeySource = if (result.isValid && sanitizedInput.isNotEmpty()) geminiClient.resolveKeySource(sanitizedInput) else it.activeKeySource,
                    keyCheckResult = result,
                    isApiKeyMissing = !geminiClient.hasValidApiKey(effectiveCandidate)
                )
            }
            if (result.isValid) {
                refreshAvailableModels(effectiveCandidate)
            }
        }
    }

    fun checkAndPrepareGetKeyLink() {
        viewModelScope.launch {
            _uiState.update { it.copy(isCheckingLink = true) }
            val res = geminiClient.checkGetKeyLink()
            _uiState.update {
                it.copy(
                    isCheckingLink = false,
                    linkCheckResult = res
                )
            }
        }
    }

    fun onInputTextChanged(text: String) {
        _uiState.update { it.copy(inputText = text) }
    }

    fun selectCountry(country: CountryCurriculum) {
        if (RegionPolicy.isDisallowedQueryOrCode(country.countryCode) ||
            RegionPolicy.isDisallowedQueryOrCode(country.nameEn)
        ) {
            triggerThailandBlockedNotice()
            return
        }
        viewModelScope.launch {
            prefsRepo.updateCountry(country.countryCode, null)
            _uiState.update {
                it.copy(
                    curriculumDeepDiveText = null,
                    thailandBlockedNotice = false
                )
            }
        }
    }

    fun selectCustomCountry(countryName: String) {
        val trimmed = countryName.trim()
        if (trimmed.isEmpty()) return
        if (RegionPolicy.isDisallowedQueryOrCode(trimmed)) {
            triggerThailandBlockedNotice()
            return
        }
        viewModelScope.launch {
            prefsRepo.updateCountry("IB", trimmed)
            _uiState.update {
                it.copy(
                    curriculumDeepDiveText = null,
                    thailandBlockedNotice = false
                )
            }
        }
    }

    fun selectLanguage(langCode: String) {
        if (RegionPolicy.isDisallowedQueryOrCode(langCode)) {
            triggerThailandBlockedNotice()
            return
        }
        viewModelScope.launch {
            prefsRepo.updateLanguage("km")
            _uiState.update {
                it.copy(
                    languageCode = "km",
                    strings = AppStrings.forLanguage("km"),
                    thailandBlockedNotice = false
                )
            }
        }
    }

    fun selectGradeLevel(grade: GradeLevel) {
        viewModelScope.launch {
            prefsRepo.updateGradeLevel(grade)
            _uiState.update { it.copy(curriculumDeepDiveText = null) }
        }
    }

    fun selectSubject(subject: SubjectCategory) {
        viewModelScope.launch {
            prefsRepo.updateSubject(subject)
        }
    }

    fun setAutoSolveOnAttach(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.updateAutoSolve(enabled)
        }
    }

    fun selectUiTheme(theme: AppUiTheme) {
        _uiState.update { it.copy(selectedUiTheme = theme) }
        viewModelScope.launch {
            prefsRepo.updateUiTheme(theme)
        }
    }

    fun setDrawingModeEnabled(enabled: Boolean) {
        _uiState.update { it.copy(drawingModeEnabled = enabled) }
        viewModelScope.launch {
            prefsRepo.updateDrawingModeEnabled(enabled)
        }
    }

    fun setChristmasBackgroundEnabled(enabled: Boolean) {
        _uiState.update { it.copy(christmasBackgroundEnabled = enabled) }
        viewModelScope.launch {
            prefsRepo.updateChristmasBackgroundEnabled(enabled)
        }
    }

    fun triggerThailandBlockedNotice() {
        _uiState.update { it.copy(thailandBlockedNotice = true) }
    }

    fun dismissThailandBlockedNotice() {
        _uiState.update { it.copy(thailandBlockedNotice = false) }
    }

    fun dismissError() {
        _uiState.update { it.copy(errorNotice = null) }
    }

    fun clearPendingAttachment() {
        _uiState.update { it.copy(pendingAttachment = null) }
    }

    fun startNewSession() {
        activeGenerationJob?.cancel()
        activeGenerationJob = null
        jarvisSpeaker.stop()
        _activeSessionId.value = null
        _uiState.update {
            it.copy(
                activeSessionId = null,
                isGenerating = false,
                streamingText = "",
                pendingAttachment = null,
                editingMessageId = null,
                editingSessionId = null,
                errorNotice = null
            )
        }
    }

    fun openSession(sessionId: Long) {
        activeGenerationJob?.cancel()
        activeGenerationJob = null
        jarvisSpeaker.stop()
        _activeSessionId.value = sessionId
        _uiState.update {
            it.copy(
                activeSessionId = sessionId,
                isGenerating = false,
                streamingText = "",
                pendingAttachment = null,
                editingMessageId = null,
                editingSessionId = null,
                errorNotice = null
            )
        }
    }

    fun deleteSession(sessionId: Long) {
        viewModelScope.launch {
            chatDao.deleteSessionById(sessionId)
            if (_activeSessionId.value == sessionId) {
                startNewSession()
            }
        }
    }

    fun setVoiceListening(listening: Boolean) {
        _uiState.update { it.copy(isListeningVoice = listening) }
    }

    fun onVoiceTranscript(spokenText: String) {
        val clean = spokenText.trim()
        if (clean.isEmpty()) return
        _uiState.update { state ->
            val current = state.inputText
            val merged = when {
                current.isBlank() -> clean
                current.endsWith(" ") || current.endsWith("\n") -> "$current$clean"
                else -> "$current $clean"
            }
            state.copy(inputText = merged, errorNotice = null)
        }
    }

    fun stopGenerating() {
        val state = _uiState.value
        if (!state.isGenerating && activeGenerationJob == null) return
        val currentSession = _activeSessionId.value
        val partialText = state.streamingText.trim()
        val searchingPrefix = state.strings.webSearchSearchingNotice.trim()
        activeGenerationJob?.cancel()
        activeGenerationJob = null
        _uiState.update {
            it.copy(
                isGenerating = false,
                streamingText = ""
            )
        }
        if (currentSession != null && partialText.length > 24 && partialText != searchingPrefix) {
            viewModelScope.launch {
                chatDao.insertMessage(
                    ChatMessageEntity(
                        sessionId = currentSession,
                        role = "assistant",
                        text = "$partialText\n\n(${state.strings.stoppedByUserLabel})",
                        curriculumBadge = state.strings.stoppedByUserLabel
                    )
                )
            }
        }
    }

    fun startEditingUserMessage(message: ChatMessageEntity) {
        if (message.role != "user") return
        if (_uiState.value.isGenerating) {
            stopGenerating()
        }
        val restoredAttachment = message.attachmentPath?.let { path ->
            val file = File(path)
            if (file.exists()) {
                val mime = message.attachmentMimeType ?: "image/jpeg"
                PreparedAttachment(
                    localPath = file.absolutePath,
                    mimeType = mime,
                    displayName = message.attachmentName ?: file.name,
                    isImage = mime.startsWith("image/"),
                    sizeBytes = file.length()
                )
            } else {
                null
            }
        }
        _uiState.update {
            it.copy(
                editingMessageId = message.id,
                editingSessionId = message.sessionId,
                inputText = message.text,
                pendingAttachment = restoredAttachment,
                errorNotice = null
            )
        }
    }

    fun cancelEditingUserMessage() {
        _uiState.update {
            it.copy(
                editingMessageId = null,
                editingSessionId = null,
                inputText = "",
                pendingAttachment = null
            )
        }
    }

    fun toggleSpeechMode() {
        val state = _uiState.value
        if (state.isSpeechModeEnabled || state.isJarvisSpeaking) {
            jarvisSpeaker.stop()
            _uiState.update {
                it.copy(
                    isSpeechModeEnabled = false,
                    isJarvisSpeaking = false,
                    speakingMessageId = null
                )
            }
        } else {
            _uiState.update { it.copy(isSpeechModeEnabled = true) }
            val latestSolved = messages.value.lastOrNull {
                it.role == "assistant" && !it.isError && it.text.isNotBlank()
            }
            if (latestSolved != null) {
                jarvisSpeaker.speakSolution(latestSolved.id, latestSolved.text, state.languageCode)
            }
        }
    }

    fun toggleSpeakMessage(message: ChatMessageEntity) {
        val state = _uiState.value
        if (state.isJarvisSpeaking && state.speakingMessageId == message.id) {
            jarvisSpeaker.stop()
            _uiState.update {
                it.copy(
                    isSpeechModeEnabled = false,
                    isJarvisSpeaking = false,
                    speakingMessageId = null
                )
            }
        } else {
            _uiState.update { it.copy(isSpeechModeEnabled = true) }
            jarvisSpeaker.speakSolution(message.id, message.text, state.languageCode)
        }
    }

    fun onUriPicked(uri: Uri) {
        viewModelScope.launch {
            AttachmentStorage.saveFromUri(getApplication(), uri)
                .onSuccess { attachment ->
                    handlePreparedAttachment(attachment)
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(errorNotice = err.localizedMessage ?: "Failed to attach file.")
                    }
                }
        }
    }

    fun onCameraPhotoCaptured(photoFile: File) {
        viewModelScope.launch {
            AttachmentStorage.saveFromCameraFile(getApplication(), photoFile)
                .onSuccess { attachment ->
                    handlePreparedAttachment(attachment)
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(errorNotice = err.localizedMessage ?: "Failed to process captured photo.")
                    }
                }
        }
    }

    private fun handlePreparedAttachment(attachment: PreparedAttachment) {
        val currentState = _uiState.value
        val shouldSolveImmediately = currentState.autoSolveOnAttach && !currentState.isGenerating
        _uiState.update { it.copy(pendingAttachment = attachment, errorNotice = null) }

        if (shouldSolveImmediately) {
            val prompt = currentState.inputText.trim().ifEmpty {
                currentState.strings.solveImmediatelyPrompt
            }
            sendMessage(overridePrompt = prompt, explicitAttachment = attachment)
        }
    }

    fun sendMessage(
        overridePrompt: String? = null,
        explicitAttachment: PreparedAttachment? = null
    ) {
        val state = _uiState.value
        if (state.isGenerating) return

        val text = (overridePrompt ?: state.inputText).trim()
        val attachment = explicitAttachment ?: state.pendingAttachment
        if (text.isEmpty() && attachment == null) return

        if (RegionPolicy.isDisallowedQueryOrCode(text)) {
            _uiState.update { it.copy(thailandBlockedNotice = true) }
        }

        val effectivePrompt = text.ifEmpty { state.strings.solveImmediatelyPrompt }
        val parsedCommand = SlashCommandHelper.parseSlashCommands(effectivePrompt)

        if (parsedCommand.customSubject != null &&
            RegionPolicy.isDisallowedQueryOrCode(parsedCommand.customSubject)
        ) {
            _uiState.update { it.copy(thailandBlockedNotice = true) }
            return
        }

        val activeGrade = parsedCommand.inferredGradeLevel ?: state.gradeLevel
        val safeCustomSubject = parsedCommand.customSubject
        val editMsgId = state.editingMessageId
        val editSessId = state.editingSessionId

        jarvisSpeaker.stop()
        activeGenerationJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    inputText = if (overridePrompt == null) "" else it.inputText,
                    pendingAttachment = null,
                    editingMessageId = null,
                    editingSessionId = null,
                    isGenerating = true,
                    streamingText = "",
                    errorNotice = null
                )
            }

            try {
                if (editMsgId != null && editSessId != null) {
                    chatDao.deleteMessagesFromId(editSessId, editMsgId)
                    _activeSessionId.value = editSessId
                    _uiState.update { it.copy(activeSessionId = editSessId) }
                    val remaining = chatDao.getMessagesForSessionOnce(editSessId)
                    if (remaining.isEmpty()) {
                        val updatedTitle = effectivePrompt.replace("\n", " ").take(48).ifBlank { "Homework Exercise" }
                        chatDao.updateSessionTitle(editSessId, updatedTitle, System.currentTimeMillis())
                    }
                }

                val sessionId = ensureSession(effectivePrompt, state)
                val history = chatDao.getMessagesForSessionOnce(sessionId)
                val enabledMcps = chatDao.getEnabledMcpConnectorsOnce()
                val activeKey = state.activeApiKeyInput

                val userMessage = ChatMessageEntity(
                    sessionId = sessionId,
                    role = "user",
                    text = effectivePrompt,
                    attachmentPath = attachment?.localPath,
                    attachmentMimeType = attachment?.mimeType,
                    attachmentName = attachment?.displayName
                )
                chatDao.insertMessage(userMessage)
                chatDao.touchSession(sessionId, System.currentTimeMillis())

                val mcpContext = McpConnectorManager.executeActiveConnectorsForQuery(
                    connectors = enabledMcps,
                    userQuery = parsedCommand.cleanPrompt,
                    bearerToken = state.generatedAccessToken
                ).ifBlank {
                    McpConnectorManager.formatEnabledConnectorsForPrompt(enabledMcps)
                }

                val countryName = state.customCountryName?.takeIf { it.isNotBlank() } ?: state.country.nameEn
                val subjectTitle = safeCustomSubject
                    ?: (state.strings.subjectNames[state.selectedSubject] ?: state.selectedSubject.name)
                val levelSuffix = parsedCommand.levelLabel?.let { " • $it" }.orEmpty()

                if (parsedCommand.isWebSearchCommand) {
                    if (state.selectedSubject != SubjectCategory.ART) {
                        val noticeText = state.strings.webSearchArtOnlyNotice
                        val noticeId = chatDao.insertMessage(
                            ChatMessageEntity(
                                sessionId = sessionId,
                                role = "assistant",
                                text = noticeText,
                                curriculumBadge = "${state.country.flagEmoji} $countryName • /websearch"
                            )
                        )
                        chatDao.touchSession(sessionId, System.currentTimeMillis())
                        _uiState.update { it.copy(isGenerating = false, streamingText = "") }
                        if (_uiState.value.isSpeechModeEnabled) {
                            jarvisSpeaker.speakSolution(noticeId, noticeText, state.languageCode)
                        }
                        return@launch
                    }

                    _uiState.update {
                        it.copy(streamingText = state.strings.webSearchSearchingNotice)
                    }
                    val isKhmerCtx = state.languageCode.equals("km", ignoreCase = true) ||
                        state.country.countryCode.equals("KH", ignoreCase = true)
                    val searchRes = googleSearcher.searchAndSelectReferenceImage(
                        rawQuery = parsedCommand.webSearchQuery,
                        difficulty = parsedCommand.webSearchDifficulty,
                        isKhmer = isKhmerCtx,
                        customApiKey = activeKey,
                        geminiClient = geminiClient
                    )
                    val candidate = searchRes.getOrElse { err ->
                        throw err
                    }
                    var webGuideText = ""
                    var usedModel = state.selectedModelId
                    geminiClient.streamArtWebSearchGuide(
                        customApiKey = activeKey,
                        modelId = state.selectedModelId,
                        discoveredModelIds = state.availableLiveModels.map { it.id },
                        candidateImage = candidate,
                        topicQuery = parsedCommand.webSearchQuery,
                        difficulty = parsedCommand.webSearchDifficulty,
                        languageCode = state.languageCode,
                        country = state.country
                    ).collect { update ->
                        webGuideText = update.text
                        usedModel = update.usedModelId
                        _uiState.update { it.copy(streamingText = update.text) }
                    }

                    if (webGuideText.isNotBlank()) {
                        val badge = "${state.country.flagEmoji} $countryName • $subjectTitle • /websearch (www.google.com) • $usedModel"
                        val insertedId = chatDao.insertMessage(
                            ChatMessageEntity(
                                sessionId = sessionId,
                                role = "assistant",
                                text = webGuideText,
                                curriculumBadge = badge
                            )
                        )
                        chatDao.touchSession(sessionId, System.currentTimeMillis())
                        if (_uiState.value.isSpeechModeEnabled) {
                            jarvisSpeaker.speakSolution(insertedId, webGuideText, state.languageCode)
                        }
                    }
                    _uiState.update { it.copy(isGenerating = false, streamingText = "") }
                    return@launch
                }

                var finalText = ""
                var resolvedModelUsed = state.selectedModelId
                geminiClient.streamSolveProblem(
                    customApiKey = activeKey,
                    modelId = state.selectedModelId,
                    discoveredModelIds = state.availableLiveModels.map { it.id },
                    history = history,
                    userText = parsedCommand.cleanPrompt,
                    attachmentPath = attachment?.localPath,
                    attachmentMimeType = attachment?.mimeType,
                    attachmentName = attachment?.displayName,
                    country = state.country,
                    customCountryName = state.customCountryName,
                    languageCode = state.languageCode,
                    gradeLevel = activeGrade,
                    selectedSubject = state.selectedSubject,
                    essayLength = state.essayLength,
                    mcpContext = mcpContext,
                    explicitLevelLabel = parsedCommand.levelLabel,
                    customSubjectOverride = safeCustomSubject,
                    drawingModeEnabled = state.drawingModeEnabled
                ).collect { update ->
                    finalText = update.text
                    resolvedModelUsed = update.usedModelId
                    _uiState.update { it.copy(streamingText = update.text) }
                }

                val actualBadge = "${state.country.flagEmoji} $countryName • $subjectTitle$levelSuffix • $resolvedModelUsed"
                if (finalText.isNotBlank()) {
                    val insertedId = chatDao.insertMessage(
                        ChatMessageEntity(
                            sessionId = sessionId,
                            role = "assistant",
                            text = finalText,
                            curriculumBadge = actualBadge
                        )
                    )
                    chatDao.touchSession(sessionId, System.currentTimeMillis())
                    if (_uiState.value.isSpeechModeEnabled) {
                        jarvisSpeaker.speakSolution(insertedId, finalText, state.languageCode)
                    }
                }

                _uiState.update {
                    it.copy(isGenerating = false, streamingText = "")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: MissingGeminiApiKeyException) {
                Log.e(TAG, "Missing Gemini API Key", e)
                val msg = _uiState.value.strings.missingApiKeyNotice
                persistErrorMessageIfSessionExists(msg)
                _uiState.update {
                    it.copy(
                        isGenerating = false,
                        streamingText = "",
                        isApiKeyMissing = true,
                        errorNotice = msg
                    )
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to solve problem", e)
                val msg = e.localizedMessage ?: "Failed to connect to Gemini API."
                persistErrorMessageIfSessionExists(msg)
                _uiState.update {
                    it.copy(
                        isGenerating = false,
                        streamingText = "",
                        errorNotice = msg
                    )
                }
            }
        }
    }

    fun loadCurriculumDeepDive() {
        val state = _uiState.value
        if (state.isLoadingCurriculumDeepDive) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingCurriculumDeepDive = true, errorNotice = null) }
            try {
                val result = geminiClient.fetchCountryCurriculumAnalysis(
                    customApiKey = state.activeApiKeyInput,
                    modelId = state.selectedModelId,
                    country = state.country,
                    customCountryName = state.customCountryName,
                    gradeLevel = state.gradeLevel,
                    languageCode = state.languageCode
                )
                _uiState.update {
                    it.copy(
                        curriculumDeepDiveText = result,
                        isLoadingCurriculumDeepDive = false
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: MissingGeminiApiKeyException) {
                _uiState.update {
                    it.copy(
                        isLoadingCurriculumDeepDive = false,
                        isApiKeyMissing = true,
                        errorNotice = state.strings.missingApiKeyNotice
                    )
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to fetch curriculum details", e)
                _uiState.update {
                    it.copy(
                        isLoadingCurriculumDeepDive = false,
                        errorNotice = e.localizedMessage ?: "Failed to analyze curriculum data."
                    )
                }
            }
        }
    }

    private suspend fun ensureSession(prompt: String, state: SolverUiState): Long {
        val existing = _activeSessionId.value
        if (existing != null) return existing
        val cleanTitle = prompt.replace("\n", " ").take(48).ifBlank { "Homework Exercise" }
        val newId = chatDao.insertSession(
            ChatSessionEntity(
                title = cleanTitle,
                countryCode = state.country.countryCode,
                languageCode = state.languageCode,
                subjectId = state.selectedSubject.id
            )
        )
        _activeSessionId.value = newId
        _uiState.update { it.copy(activeSessionId = newId) }
        return newId
    }

    private suspend fun persistErrorMessageIfSessionExists(errorText: String) {
        val sid = _activeSessionId.value ?: return
        chatDao.insertMessage(
            ChatMessageEntity(
                sessionId = sid,
                role = "assistant",
                text = errorText,
                isError = true
            )
        )
    }

    companion object {
        private const val TAG = "SolverViewModel"
    }

    // --- Google Account Authentication (Jetpack Credential Manager) ---

    fun saveGoogleWebClientId(clientId: String) {
        viewModelScope.launch {
            prefsRepo.updateGoogleWebClientId(clientId.trim())
            _uiState.update { it.copy(googleWebClientId = clientId.trim(), authError = null) }
        }
    }

    fun signInWithGoogleAccount(activityContext: Context, webClientIdOverride: String = "") {
        if (_uiState.value.isAuthProcessing) return
        viewModelScope.launch {
            _uiState.update { it.copy(isAuthProcessing = true, authError = null) }
            val result = GoogleAuthHelper.signInWithGoogle(
                activityContext = activityContext,
                webClientIdOverride = webClientIdOverride.ifBlank { _uiState.value.googleWebClientId }
            )
            when (result) {
                is GoogleSignInResult.Success -> {
                    val profile = result.profile
                    val existing = chatDao.getUserByEmail(profile.email)
                    val userId = if (existing != null) {
                        val updatedPhoto = profile.localPhotoPath ?: existing.profileImagePath
                        chatDao.updateUserProfile(existing.id, profile.displayName, updatedPhoto)
                        existing.id
                    } else {
                        val randomSentinelHash = withContext(Dispatchers.Default) {
                            PasswordHasher.hashPassword(OAuthTokenManager.generateAccessToken() + System.nanoTime())
                        }
                        chatDao.insertUser(
                            LocalUserEntity(
                                name = profile.displayName,
                                email = profile.email,
                                passwordHash = randomSentinelHash,
                                profileImagePath = profile.localPhotoPath
                            )
                        )
                    }
                    val activeUser = chatDao.getUserById(userId)
                    prefsRepo.setLoggedInUserId(userId)
                    prefsRepo.setOAuthTokenVerified(verified = true, useOAuth = true)
                    _uiState.update {
                        it.copy(
                            isAuthProcessing = false,
                            currentUser = activeUser,
                            authError = null,
                            oauthTokenVerified = true,
                            authUseOAuth = true,
                            showTutorialPopup = !it.hideOnboardingTutorial && !hasDismissedTutorialThisSession
                        )
                    }
                }
                is GoogleSignInResult.Cancelled -> {
                    _uiState.update { it.copy(isAuthProcessing = false) }
                }
                is GoogleSignInResult.MissingConfig -> {
                    _uiState.update {
                        it.copy(isAuthProcessing = false, authError = result.message)
                    }
                }
                is GoogleSignInResult.Error -> {
                    _uiState.update {
                        it.copy(isAuthProcessing = false, authError = result.message)
                    }
                }
            }
        }
    }

    // --- Persistent Mandatory Online Update Checker & Auto-Installer ---

    fun onAppResumedForUpdates() {
        val state = _uiState.value
        val pending = state.pendingMandatoryUpdate
        if (pending != null) {
            if (AppUpdateManager.isRemoteNewer(
                    BuildConfig.VERSION_CODE,
                    BuildConfig.VERSION_NAME,
                    pending.versionCode,
                    pending.versionName
                )
            ) {
                UpdateNotificationHelper.showPersistentUpdateNotification(
                    getApplication(),
                    pending,
                    state.languageCode.equals("km", ignoreCase = true)
                )
                if (state.awaitingUnknownSourcesPermission && !state.downloadedUpdateApkPath.isNullOrBlank()) {
                    val apkFile = File(state.downloadedUpdateApkPath)
                    if (apkFile.exists()) {
                        _uiState.update { it.copy(awaitingUnknownSourcesPermission = false) }
                        AppUpdateManager.launchPackageInstaller(getApplication(), apkFile)
                    }
                }
            } else {
                viewModelScope.launch {
                    prefsRepo.updatePendingUpdateJson(null)
                    UpdateNotificationHelper.cancelUpdateNotification(getApplication())
                    _uiState.update { it.copy(pendingMandatoryUpdate = null, downloadedUpdateApkPath = null) }
                }
            }
        } else {
            checkForAppUpdates(silent = true)
        }
    }

    fun checkForAppUpdates(silent: Boolean = false) {
        if (_uiState.value.isCheckingUpdate) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isCheckingUpdate = true,
                    updateErrorMessage = if (silent) it.updateErrorMessage else null,
                    updateStatusMessage = if (silent) it.updateStatusMessage else null
                )
            }
            val result = AppUpdateManager.checkForUpdates(
                currentVersionCode = BuildConfig.VERSION_CODE,
                currentVersionName = BuildConfig.VERSION_NAME
            )
            result.onSuccess { info ->
                if (info != null) {
                    prefsRepo.updatePendingUpdateJson(info.toJsonString())
                    UpdateNotificationHelper.showPersistentUpdateNotification(
                        getApplication(),
                        info,
                        _uiState.value.languageCode.equals("km", ignoreCase = true)
                    )
                    _uiState.update {
                        it.copy(
                            isCheckingUpdate = false,
                            pendingMandatoryUpdate = info,
                            updateStatusMessage = "New update v${info.versionName} available!",
                            updateErrorMessage = null
                        )
                    }
                } else {
                    if (!silent) {
                        _uiState.update {
                            it.copy(
                                isCheckingUpdate = false,
                                updateStatusMessage = "You are on the latest version (KhmerGPT v${BuildConfig.VERSION_NAME})."
                            )
                        }
                    } else {
                        _uiState.update { it.copy(isCheckingUpdate = false) }
                    }
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isCheckingUpdate = false,
                        updateErrorMessage = if (silent) null else (err.localizedMessage ?: "Unable to check updates right now.")
                    )
                }
            }
        }
    }

    fun downloadAndInstallPendingUpdate() {
        val info = _uiState.value.pendingMandatoryUpdate ?: return
        val existingPath = _uiState.value.downloadedUpdateApkPath
        if (!existingPath.isNullOrBlank() && File(existingPath).exists()) {
            handleLaunchInstaller(File(existingPath))
            return
        }
        if (_uiState.value.isDownloadingUpdate) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isDownloadingUpdate = true,
                    updateDownloadProgress = 0f,
                    updateErrorMessage = null,
                    updateStatusMessage = "Downloading KhmerGPT v${info.versionName}..."
                )
            }
            val result = AppUpdateManager.downloadAndVerifyApk(
                context = getApplication(),
                updateInfo = info,
                onProgress = { progress ->
                    _uiState.update { it.copy(updateDownloadProgress = progress) }
                }
            )
            result.onSuccess { apkFile ->
                _uiState.update {
                    it.copy(
                        isDownloadingUpdate = false,
                        updateDownloadProgress = 1f,
                        downloadedUpdateApkPath = apkFile.absolutePath,
                        updateStatusMessage = "Verified! Opening Android installer..."
                    )
                }
                handleLaunchInstaller(apkFile)
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isDownloadingUpdate = false,
                        updateErrorMessage = err.localizedMessage ?: "Download failed. Please open the website to update."
                    )
                }
            }
        }
    }

    private fun handleLaunchInstaller(apkFile: File) {
        when (val launch = AppUpdateManager.launchPackageInstaller(getApplication(), apkFile)) {
            ApkInstallLaunchResult.InstallerOpened -> {
                _uiState.update {
                    it.copy(
                        awaitingUnknownSourcesPermission = false,
                        updateStatusMessage = "Follow Android prompt to finish updating to the new version."
                    )
                }
            }
            is ApkInstallLaunchResult.NeedsInstallPermission -> {
                _uiState.update {
                    it.copy(
                        awaitingUnknownSourcesPermission = true,
                        updateStatusMessage = "Allow 'Install unknown apps' for KhmerGPT, then return to auto-install."
                    )
                }
            }
            is ApkInstallLaunchResult.Error -> {
                _uiState.update { it.copy(updateErrorMessage = launch.message) }
            }
        }
    }

    fun openUpdateWebsite() {
        val url = _uiState.value.pendingMandatoryUpdate?.websiteUrl ?: AppUpdateManager.UPDATE_SITE_URL
        AppUpdateManager.openWebsite(getApplication(), url)
    }

    // --- Khmer Educational Document & Picture Creator ---

    fun updateTextbookMeta(topic: String, sourceNotes: String, gradeLabel: String) {
        _uiState.update {
            it.copy(
                textbookDocument = it.textbookDocument.copy(
                    topic = topic,
                    sourceNotes = sourceNotes,
                    gradeLabel = gradeLabel
                )
            )
        }
    }

    fun updateTextbookPage(index: Int, updatedPage: TextbookPageObject) {
        _uiState.update { state ->
            val pages = state.textbookDocument.pages.toMutableList()
            if (index !in pages.indices) return@update state
            pages[index] = updatedPage
            state.copy(textbookDocument = state.textbookDocument.copy(pages = pages))
        }
    }

    fun addTextbookPage() {
        _uiState.update { state ->
            val isKhmer = state.languageCode.equals("km", ignoreCase = true)
            val newNum = state.textbookDocument.pages.size + 1
            val newPage = TextbookPageObject(
                pageNumber = newNum,
                headerLabel = if (isKhmer) "មេរៀនទី ${KhmerTextbookPrompts.toKhmerNumerals(newNum)}" else "Lesson $newNum",
                title = state.textbookDocument.topic.ifBlank { if (isKhmer) "ចំណងជើងថ្មី" else "New Page" },
                paragraphs = listOf(if (isKhmer) "សរសេរអត្ថបទមេរៀននៅទីនេះ..." else "Write formal educational paragraph here..."),
                fontFamily = state.textbookDocument.pages.lastOrNull()?.fontFamily ?: TextbookFontFamily.NOTO_SERIF_KHMER,
                illustrationStyle = state.textbookDocument.pages.lastOrNull()?.illustrationStyle ?: IllustrationStyle.HISTORICAL_ARCHIVAL_MONO
            )
            state.copy(
                textbookDocument = state.textbookDocument.copy(
                    pages = state.textbookDocument.pages + newPage
                )
            )
        }
    }

    fun duplicateTextbookPage(index: Int) {
        _uiState.update { state ->
            val pages = state.textbookDocument.pages.toMutableList()
            val src = pages.getOrNull(index) ?: return@update state
            val copy = src.copy(
                id = java.util.UUID.randomUUID().toString(),
                pageNumber = pages.size + 1
            )
            pages.add(index + 1, copy)
            state.copy(textbookDocument = state.textbookDocument.copy(pages = renumberPages(pages)))
        }
    }

    fun moveTextbookPage(fromIndex: Int, toIndex: Int) {
        _uiState.update { state ->
            val pages = state.textbookDocument.pages.toMutableList()
            if (fromIndex !in pages.indices || toIndex !in pages.indices) return@update state
            val item = pages.removeAt(fromIndex)
            pages.add(toIndex, item)
            state.copy(textbookDocument = state.textbookDocument.copy(pages = renumberPages(pages)))
        }
    }

    fun deleteTextbookPage(index: Int) {
        _uiState.update { state ->
            val pages = state.textbookDocument.pages.toMutableList()
            if (pages.size <= 1 || index !in pages.indices) return@update state
            pages.removeAt(index)
            state.copy(textbookDocument = state.textbookDocument.copy(pages = renumberPages(pages)))
        }
    }

    private fun renumberPages(pages: List<TextbookPageObject>): List<TextbookPageObject> =
        pages.mapIndexed { idx, p -> p.copy(pageNumber = idx + 1) }

    fun generateTextbookPagesAi(
        topic: String,
        sourceNotes: String,
        gradeLabel: String,
        pageCount: Int,
        style: IllustrationStyle,
        font: TextbookFontFamily
    ) {
        val state = _uiState.value
        if (state.isGeneratingTextbook) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isGeneratingTextbook = true,
                    textbookErrorMessage = null,
                    textbookStatusMessage = if (state.languageCode == "km") "កំពុងសរសេរមេរៀនសៀវភៅពុម្ព..." else "Writing textbook pages..."
                )
            }
            val extraModels = state.availableLiveModels.map { it.id }
            val result = geminiClient.generateTextbookDocument(
                customApiKey = state.activeApiKeyInput,
                preferredModelId = state.selectedModelId,
                topic = topic,
                sourceNotes = sourceNotes,
                gradeLabel = gradeLabel,
                languageCode = state.languageCode,
                requestedPages = pageCount,
                style = style,
                fontFamily = font,
                fallbackModelsList = extraModels
            )
            result.onSuccess { generatedPages ->
                _uiState.update {
                    it.copy(
                        isGeneratingTextbook = false,
                        textbookDocument = it.textbookDocument.copy(
                            topic = topic,
                            sourceNotes = sourceNotes,
                            gradeLabel = gradeLabel,
                            pages = renumberPages(generatedPages)
                        ),
                        textbookStatusMessage = if (state.languageCode == "km") {
                            "បានបង្កើត ${KhmerTextbookPrompts.toKhmerNumerals(generatedPages.size)} ទំព័ររួចរាល់! អ្នកអាចកែសម្រួល និងគូររូបភាពបាន។"
                        } else {
                            "Created ${generatedPages.size} editable textbook page(s)!"
                        }
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isGeneratingTextbook = false,
                        textbookStatusMessage = null,
                        textbookErrorMessage = err.localizedMessage ?: "Failed to generate textbook pages."
                    )
                }
            }
        }
    }

    fun generateTextbookIllustrationAi(
        pageIndex: Int,
        prompt: String,
        style: IllustrationStyle
    ) {
        val state = _uiState.value
        if (state.isGeneratingTextbookImage) return
        val isKhmer = state.languageCode.equals("km", ignoreCase = true)
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isGeneratingTextbookImage = true,
                    textbookErrorMessage = null,
                    textbookStatusMessage = if (isKhmer) "កំពុងគូររូបភាពសៀវភៅពុម្ព..." else "Drawing textbook illustration..."
                )
            }
            val result = geminiClient.generateIllustrationBytes(
                customApiKey = state.activeApiKeyInput,
                prompt = prompt,
                style = style
            )
            result.onSuccess { bytes ->
                val rawPath = withContext(Dispatchers.IO) {
                    TextbookImageProcessor.saveBytesToTextbookImage(getApplication(), bytes, prefix = "ai_raw")
                }
                if (rawPath != null) {
                    val styledPath = withContext(Dispatchers.IO) {
                        TextbookImageProcessor.renderStyledCopy(getApplication(), rawPath, style)
                    } ?: rawPath
                    _uiState.update { st ->
                        val pages = st.textbookDocument.pages.toMutableList()
                        val target = pages.getOrNull(pageIndex) ?: return@update st
                        pages[pageIndex] = target.copy(
                            imagePath = styledPath,
                            rawOriginalImagePath = rawPath,
                            imagePrompt = prompt,
                            illustrationStyle = style,
                            imageIsAiGenerated = true,
                            imageCaption = KhmerTextbookPrompts.defaultCaptionForStyle(style, isAiGenerated = true, isKhmer = isKhmer)
                        )
                        st.copy(
                            isGeneratingTextbookImage = false,
                            textbookDocument = st.textbookDocument.copy(pages = pages),
                            textbookStatusMessage = if (isKhmer) "បានគូររូបភាពរួចរាល់!" else "Illustration generated!"
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isGeneratingTextbookImage = false,
                            textbookErrorMessage = "Could not save generated image."
                        )
                    }
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isGeneratingTextbookImage = false,
                        textbookStatusMessage = null,
                        textbookErrorMessage = err.localizedMessage ?: "AI picture generation unavailable on this API key tier."
                    )
                }
            }
        }
    }

    fun applyTextbookIllustrationStyle(pageIndex: Int, style: IllustrationStyle) {
        val state = _uiState.value
        val page = state.textbookDocument.pages.getOrNull(pageIndex) ?: return
        val isKhmer = state.languageCode.equals("km", ignoreCase = true)
        viewModelScope.launch {
            val sourcePath = page.rawOriginalImagePath ?: page.imagePath
            val updatedPath = if (!sourcePath.isNullOrBlank() && File(sourcePath).exists()) {
                withContext(Dispatchers.IO) {
                    TextbookImageProcessor.renderStyledCopy(getApplication(), sourcePath, style)
                }
            } else {
                page.imagePath
            }
            _uiState.update { st ->
                val pages = st.textbookDocument.pages.toMutableList()
                val target = pages.getOrNull(pageIndex) ?: return@update st
                pages[pageIndex] = target.copy(
                    illustrationStyle = style,
                    imagePath = updatedPath,
                    imageCaption = KhmerTextbookPrompts.defaultCaptionForStyle(
                        style = style,
                        isAiGenerated = target.imageIsAiGenerated,
                        isKhmer = isKhmer
                    )
                )
                st.copy(textbookDocument = st.textbookDocument.copy(pages = pages))
            }
        }
    }

    fun setTextbookImageUri(pageIndex: Int, uri: Uri) {
        val isKhmer = _uiState.value.languageCode.equals("km", ignoreCase = true)
        viewModelScope.launch {
            val savedRaw = withContext(Dispatchers.IO) {
                TextbookImageProcessor.copyUriToTextbookImage(getApplication(), uri, prefix = "user_img")
            } ?: return@launch
            val page = _uiState.value.textbookDocument.pages.getOrNull(pageIndex) ?: return@launch
            val styled = withContext(Dispatchers.IO) {
                TextbookImageProcessor.renderStyledCopy(getApplication(), savedRaw, page.illustrationStyle)
            } ?: savedRaw
            _uiState.update { st ->
                val pages = st.textbookDocument.pages.toMutableList()
                val target = pages.getOrNull(pageIndex) ?: return@update st
                pages[pageIndex] = target.copy(
                    imagePath = styled,
                    rawOriginalImagePath = savedRaw,
                    imageIsAiGenerated = false,
                    imageCaption = KhmerTextbookPrompts.defaultCaptionForStyle(
                        target.illustrationStyle,
                        isAiGenerated = false,
                        isKhmer = isKhmer
                    )
                )
                st.copy(
                    textbookDocument = st.textbookDocument.copy(pages = pages),
                    textbookStatusMessage = if (isKhmer) "បានដាក់រូបភាពរួចរាល់!" else "Image placed on textbook page!"
                )
            }
        }
    }

    fun setTextbookEmblemUri(pageIndex: Int, uri: Uri) {
        viewModelScope.launch {
            val saved = withContext(Dispatchers.IO) {
                TextbookImageProcessor.copyUriToTextbookImage(getApplication(), uri, prefix = "emblem")
            } ?: return@launch
            _uiState.update { st ->
                val pages = st.textbookDocument.pages.toMutableList()
                val target = pages.getOrNull(pageIndex) ?: return@update st
                pages[pageIndex] = target.copy(emblemImagePath = saved)
                st.copy(textbookDocument = st.textbookDocument.copy(pages = pages))
            }
        }
    }

    fun exportTextbookPdf() {
        val state = _uiState.value
        if (state.isExportingTextbookPdf) return
        val isKhmer = state.languageCode.equals("km", ignoreCase = true)
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isExportingTextbookPdf = true,
                    textbookErrorMessage = null,
                    textbookStatusMessage = if (isKhmer) "កំពុងនាំចេញឯកសារ PDF A4..." else "Exporting printable A4 PDF..."
                )
            }
            val result = TextbookPdfExporter.exportDocumentToPdf(
                context = getApplication(),
                document = state.textbookDocument,
                isKhmerNumerals = isKhmer
            )
            result.onSuccess { exported ->
                _uiState.update {
                    it.copy(
                        isExportingTextbookPdf = false,
                        lastExportedPdfPath = exported.file.absolutePath,
                        textbookStatusMessage = if (isKhmer) {
                            "បាននាំចេញ PDF (${KhmerTextbookPrompts.toKhmerNumerals(exported.pageCount)} ទំព័រ) រួចរាល់!"
                        } else {
                            "Exported ${exported.pageCount}-page A4 PDF successfully!"
                        }
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isExportingTextbookPdf = false,
                        textbookStatusMessage = null,
                        textbookErrorMessage = err.localizedMessage ?: "PDF export failed."
                    )
                }
            }
        }
    }
}
