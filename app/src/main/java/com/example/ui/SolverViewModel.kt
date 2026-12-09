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
import com.example.data.ai.WebSearchHost
import com.example.data.curriculum.AppStrings
import com.example.data.curriculum.CountryCurriculum
import com.example.data.curriculum.CurriculumCatalog
import com.example.data.curriculum.GradeLevel
import com.example.data.curriculum.KhmerEssayLength
import com.example.data.curriculum.LocalizedUiStrings
import com.example.data.curriculum.RegionPolicy
import com.example.data.curriculum.SlashCommandHelper
import com.example.data.curriculum.SubjectCategory
import com.example.data.local.AppDatabase
import com.example.data.local.AppSecurityGuard
import com.example.data.local.AttachmentStorage
import com.example.data.local.ChatMessageEntity
import com.example.data.local.ChatSessionEntity
import com.example.data.local.CreatedLessonPostEntity
import com.example.data.local.LessonMemoryEntity
import com.example.data.local.LessonMemoryImporter
import com.example.data.local.LocalUserEntity
import com.example.data.local.PasswordHasher
import com.example.data.local.PreferencesRepository
import com.example.data.local.PreparedAttachment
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

enum class MainContentTab {
    CHAT,
    CREATE,
    ONLINE_LIST
}

data class SolverUiState(
    val country: CountryCurriculum = CurriculumCatalog.countries.first(),
    val customCountryName: String? = null,
    val languageCode: String = "km",
    val gradeLevel: GradeLevel = GradeLevel.UPPER_SECONDARY,
    val selectedSubject: SubjectCategory = SubjectCategory.ALL,
    val autoSolveOnAttach: Boolean = true,
    val selectedUiTheme: AppUiTheme = AppUiTheme.OCEAN_BLUE,
    val drawingModeEnabled: Boolean = true,
    val webSearchHost: WebSearchHost = WebSearchHost.WWW_GOOGLE_COM,
    val selectedModelId: String = GeminiModelCatalog.defaultModel.id,
    val essayLength: KhmerEssayLength = KhmerEssayLength.AUTO,
    val strings: LocalizedUiStrings = AppStrings.forLanguage("km"),
    val sortedSubjects: List<SubjectCategory> = CurriculumCatalog.sortedSubjectsForCountry(CurriculumCatalog.countries.first()),
    val activeMainTab: MainContentTab = MainContentTab.CHAT,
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
    val customGeminiApiKey: String = "",
    val activeKeySource: ApiKeySource = ApiKeySource.NONE,
    val keyCheckResult: ApiKeyCheckResult? = null,
    val isCheckingKey: Boolean = false,
    val linkCheckResult: GetKeyLinkCheckResult? = null,
    val isCheckingLink: Boolean = false,
    val availableLiveModels: List<DiscoveredGeminiModel> = emptyList(),
    val isLoadingLiveModels: Boolean = false,
    val liveModelsError: String? = null,
    val isImportingMemory: Boolean = false,
    val memoryStatusMessage: String? = null,
    val memoryErrorMessage: String? = null,
    // Local Account Auth (Without Firebase)
    val isAuthLoaded: Boolean = false,
    val currentUser: LocalUserEntity? = null,
    val isAuthProcessing: Boolean = false,
    val authError: String? = null,
    val pendingAuthProfilePath: String? = null,
    // First-Join Onboarding Tutorial
    val hideOnboardingTutorial: Boolean = false,
    val showTutorialPopup: Boolean = false,
    // Create Tab State
    val createTitle: String = "",
    val createSubject: SubjectCategory = SubjectCategory.ALL,
    val createNotes: String = "",
    val createTargetPages: Int = 2,
    val createImagePaths: List<String> = emptyList(),
    val createGeneratedContent: String = "",
    val isCreatePublic: Boolean = true,
    val isGeneratingPost: Boolean = false,
    val createStatusMessage: String? = null,
    val createErrorMessage: String? = null,
    val onlineListNotice: String? = null,
    // Voice input, Edit-and-replace & Jarvis Speech Mode (v1.7)
    val isListeningVoice: Boolean = false,
    val editingMessageId: Long? = null,
    val editingSessionId: Long? = null,
    val isSpeechModeEnabled: Boolean = false,
    val isJarvisSpeaking: Boolean = false,
    val speakingMessageId: Long? = null
)

class SolverViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = PreferencesRepository(application)
    private val chatDao = AppDatabase.getInstance(application).chatDao()
    private val geminiClient = GeminiApiClient(
        androidIdentityProvider = { AppSecurityGuard.getPackageAndCertSha1(application) }
    )
    private val googleSearcher = GoogleArtImageSearcher(application)
    private val jarvisSpeaker = JarvisVoiceSpeaker(
        context = application,
        mainScope = viewModelScope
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

    val lessonMemories: StateFlow<List<LessonMemoryEntity>> = chatDao.getAllLessonMemories()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val publicPosts: StateFlow<List<CreatedLessonPostEntity>> = chatDao.getPublicCreatedPosts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _loggedInUserId = MutableStateFlow<Long?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val myPosts: StateFlow<List<CreatedLessonPostEntity>> = _loggedInUserId
        .flatMapLatest { uid ->
            if (uid == null) flowOf(emptyList())
            else chatDao.getCreatedPostsByAuthor(uid)
        }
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

    init {
        viewModelScope.launch {
            prefsRepo.preferencesFlow.collect { prefs ->
                val country = CurriculumCatalog.findCountryByCode(prefs.countryCode)
                    ?: CurriculumCatalog.countries.first()
                _loggedInUserId.value = prefs.loggedInUserId
                val user = prefs.loggedInUserId?.let { chatDao.getUserById(it) }
                if (prefs.loggedInUserId != null && user == null) {
                    prefsRepo.setLoggedInUserId(null)
                }

                val resolvedEffectiveKey = geminiClient.resolveEffectiveApiKey(prefs.customGeminiApiKey)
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
                        webSearchHost = prefs.webSearchHost,
                        selectedModelId = prefs.selectedModelId,
                        essayLength = prefs.essayLength,
                        strings = AppStrings.forLanguage(prefs.languageCode),
                        sortedSubjects = CurriculumCatalog.sortedSubjectsForCountry(country),
                        customGeminiApiKey = prefs.customGeminiApiKey,
                        activeKeySource = geminiClient.resolveKeySource(prefs.customGeminiApiKey),
                        isApiKeyMissing = !geminiClient.hasValidApiKey(prefs.customGeminiApiKey),
                        isAuthLoaded = true,
                        currentUser = user,
                        hideOnboardingTutorial = prefs.hideOnboardingTutorial,
                        showTutorialPopup = if (state.showTutorialPopup) true else shouldShowTutorial
                    )
                }

                if (resolvedEffectiveKey.isNotEmpty() && lastLoadedModelsForKey != resolvedEffectiveKey) {
                    lastLoadedModelsForKey = resolvedEffectiveKey
                    refreshAvailableModels(prefs.customGeminiApiKey)
                } else if (resolvedEffectiveKey.isEmpty()) {
                    lastLoadedModelsForKey = null
                    _uiState.update { it.copy(availableLiveModels = emptyList(), liveModelsError = null) }
                }
            }
        }
    }

    fun selectMainTab(tab: MainContentTab) {
        _uiState.update { it.copy(activeMainTab = tab) }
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
                        chatDao.syncAuthorProfileOnPosts(activeUser.id, activeUser.name, attachment.localPath)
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

    fun signUpLocalAccount(
        name: String,
        email: String,
        password: String,
        confirmPassword: String,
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
                _uiState.update {
                    it.copy(
                        isAuthProcessing = false,
                        currentUser = createdUser,
                        pendingAuthProfilePath = null,
                        authError = null,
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

    fun signInLocalAccount(email: String, password: String) {
        val cleanEmail = email.trim().lowercase()
        if (cleanEmail.isBlank() || password.isBlank()) {
            _uiState.update { it.copy(authError = "Please enter both email and password.") }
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
                _uiState.update {
                    it.copy(
                        isAuthProcessing = false,
                        currentUser = user,
                        pendingAuthProfilePath = null,
                        authError = null,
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

    // --- First-Join Tutorial Popup ---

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

    // --- Create Page & Online List ---

    fun updateCreateTitle(title: String) {
        _uiState.update { it.copy(createTitle = title, createErrorMessage = null) }
    }

    fun updateCreateSubject(subject: SubjectCategory) {
        _uiState.update { it.copy(createSubject = subject) }
    }

    fun updateCreateNotes(notes: String) {
        _uiState.update { it.copy(createNotes = notes, createErrorMessage = null) }
    }

    fun updateCreateTargetPages(pages: Int) {
        _uiState.update { it.copy(createTargetPages = pages.coerceIn(1, 10)) }
    }

    fun updateCreateGeneratedContent(content: String) {
        _uiState.update { it.copy(createGeneratedContent = content, createErrorMessage = null) }
    }

    fun updateCreatePublicFlag(isPublic: Boolean) {
        _uiState.update { it.copy(isCreatePublic = isPublic) }
    }

    fun addCreateImagesFromUris(uris: List<Uri>) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            val added = mutableListOf<String>()
            var lastError: String? = null
            for (uri in uris.take(10)) {
                AttachmentStorage.saveFromUri(getApplication(), uri)
                    .onSuccess { attachment ->
                        if (attachment.isImage) {
                            added.add(attachment.localPath)
                        }
                    }
                    .onFailure { err ->
                        lastError = err.localizedMessage
                    }
            }
            _uiState.update { state ->
                val merged = (state.createImagePaths + added).distinct().take(12)
                state.copy(
                    createImagePaths = merged,
                    createErrorMessage = if (added.isEmpty()) lastError ?: "Could not load selected images." else null
                )
            }
        }
    }

    fun addCreateCameraPhoto(photoFile: File) {
        viewModelScope.launch {
            AttachmentStorage.saveFromCameraFile(getApplication(), photoFile)
                .onSuccess { attachment ->
                    _uiState.update { state ->
                        state.copy(
                            createImagePaths = (state.createImagePaths + attachment.localPath).distinct().take(12),
                            createErrorMessage = null
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(createErrorMessage = err.localizedMessage ?: "Failed to attach photo.")
                    }
                }
        }
    }

    fun removeCreateImage(path: String) {
        _uiState.update { state ->
            state.copy(createImagePaths = state.createImagePaths.filterNot { it == path })
        }
    }

    fun clearCreateMessages() {
        _uiState.update { it.copy(createStatusMessage = null, createErrorMessage = null) }
    }

    fun generateCreateLessonWithAi() {
        val state = _uiState.value
        if (state.isGeneratingPost) return
        if (state.createImagePaths.isEmpty() && state.createNotes.isBlank()) {
            _uiState.update {
                it.copy(createErrorMessage = "Please add at least 1 picture or short note before asking AI to rewrite.")
            }
            return
        }
        val subjectLabel = state.strings.subjectNames[state.createSubject] ?: state.createSubject.name

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isGeneratingPost = true,
                    createErrorMessage = null,
                    createStatusMessage = null
                )
            }
            try {
                val result = geminiClient.generateCleanLessonPages(
                    customApiKey = state.customGeminiApiKey,
                    modelId = state.selectedModelId,
                    discoveredModelIds = state.availableLiveModels.map { it.id },
                    title = state.createTitle,
                    subjectName = subjectLabel,
                    targetPages = state.createTargetPages,
                    sourceNotes = state.createNotes,
                    imagePaths = state.createImagePaths,
                    country = state.country,
                    languageCode = state.languageCode
                )
                val rewritten = result.content
                _uiState.update {
                    it.copy(
                        isGeneratingPost = false,
                        createGeneratedContent = rewritten,
                        createTitle = it.createTitle.ifBlank {
                            rewritten.lineSequence().firstOrNull { line -> line.isNotBlank() }?.take(60).orEmpty()
                        },
                        createStatusMessage = if (it.languageCode == "km") {
                            "AI (${result.usedModelId}) បានអានរូបភាព និងសរសេរឡើងវិញជា ${it.createTargetPages} ទំព័រស្អាតរួចរាល់!"
                        } else {
                            "AI (${result.usedModelId}) rewrote your images/notes into ${it.createTargetPages} clean page(s)!"
                        }
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: MissingGeminiApiKeyException) {
                _uiState.update {
                    it.copy(
                        isGeneratingPost = false,
                        isApiKeyMissing = true,
                        createErrorMessage = state.strings.missingApiKeyNotice
                    )
                }
            } catch (e: Exception) {
                Log.e(TAG, "Create AI rewrite failed", e)
                _uiState.update {
                    it.copy(
                        isGeneratingPost = false,
                        createErrorMessage = e.localizedMessage ?: "Failed to generate clean lesson pages."
                    )
                }
            }
        }
    }

    fun submitCreatedPost() {
        val state = _uiState.value
        val user = state.currentUser
        if (user == null) {
            _uiState.update { it.copy(createErrorMessage = "Please sign in first to submit lessons.") }
            return
        }
        val bodyText = state.createGeneratedContent.trim().ifBlank { state.createNotes.trim() }
        if (bodyText.isBlank() && state.createImagePaths.isEmpty()) {
            _uiState.update {
                it.copy(createErrorMessage = "Add pictures or generate/write lesson pages before submitting.")
            }
            return
        }
        val effectiveTitle = state.createTitle.trim().ifBlank {
            bodyText.lineSequence().firstOrNull { it.isNotBlank() }?.take(56)
                ?: "Study Lesson (${state.createImagePaths.size} photos)"
        }
        if (RegionPolicy.isDisallowedQueryOrCode(effectiveTitle) ||
            RegionPolicy.isDisallowedQueryOrCode(bodyText)
        ) {
            triggerThailandBlockedNotice()
            return
        }

        val isPublic = state.isCreatePublic
        viewModelScope.launch {
            val entity = CreatedLessonPostEntity(
                authorUserId = user.id,
                authorName = user.name,
                authorAvatarPath = user.profileImagePath,
                title = effectiveTitle,
                subjectId = state.createSubject.id,
                sourceNotes = state.createNotes.trim(),
                imagePathsJoined = CreatedLessonPostEntity.encodeImagePaths(state.createImagePaths),
                generatedPagesContent = bodyText,
                pageCount = state.createTargetPages,
                isPublic = isPublic
            )
            chatDao.insertCreatedPost(entity)
            _uiState.update {
                it.copy(
                    createTitle = "",
                    createNotes = "",
                    createImagePaths = emptyList(),
                    createGeneratedContent = "",
                    createStatusMessage = if (isPublic) {
                        if (it.languageCode == "km") "បានដាក់ស្នើជាសាធារណៈទៅក្នុង Online List រួចរាល់!"
                        else "Published globally to Online List!"
                    } else {
                        if (it.languageCode == "km") "បានរក្សាទុកជាឯកជន (Private) រួចរាល់!"
                        else "Saved as Private in your account!"
                    },
                    createErrorMessage = null,
                    activeMainTab = if (isPublic) MainContentTab.ONLINE_LIST else MainContentTab.CREATE
                )
            }
        }
    }

    fun togglePostVisibility(post: CreatedLessonPostEntity) {
        val uid = _uiState.value.currentUser?.id ?: return
        if (post.authorUserId != uid) return
        viewModelScope.launch {
            chatDao.updateCreatedPostVisibility(post.id, uid, !post.isPublic)
        }
    }

    fun deleteCreatedPost(post: CreatedLessonPostEntity) {
        val uid = _uiState.value.currentUser?.id ?: return
        if (post.authorUserId != uid) return
        viewModelScope.launch {
            chatDao.deleteCreatedPost(post.id, uid)
        }
    }

    fun savePublicPostToLessonMemory(post: CreatedLessonPostEntity) {
        viewModelScope.launch {
            chatDao.insertLessonMemory(
                LessonMemoryEntity(
                    title = post.title,
                    sourceType = "online",
                    sourceRef = "Author: ${post.authorName}",
                    subjectId = post.subjectId,
                    extractedText = post.generatedPagesContent.take(15_000)
                )
            )
            _uiState.update {
                it.copy(onlineListNotice = it.strings.onlineSavedToMemoryToast)
            }
        }
    }

    fun clearOnlineListNotice() {
        _uiState.update { it.copy(onlineListNotice = null) }
    }

    // --- Existing Solver & Preferences Controls ---

    fun selectModel(modelId: String) {
        val safeModel = GeminiModelCatalog.sanitizeOrMigrateModelId(modelId)
        _uiState.update { it.copy(selectedModelId = safeModel) }
        viewModelScope.launch {
            prefsRepo.updateSelectedModel(safeModel)
        }
    }

    fun refreshAvailableModels(candidateKey: String = _uiState.value.customGeminiApiKey) {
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

    fun selectEssayLength(length: KhmerEssayLength) {
        viewModelScope.launch {
            prefsRepo.updateEssayLength(length)
        }
    }

    fun saveApiKey(rawKey: String) {
        val sanitized = GeminiApiClient.sanitizeApiKey(rawKey)
        lastLoadedModelsForKey = null
        viewModelScope.launch {
            prefsRepo.updateCustomGeminiApiKey(sanitized)
            _uiState.update {
                it.copy(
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
            if (result.isValid) {
                refreshAvailableModels(sanitized)
            }
        }
    }

    fun clearApiKey() {
        lastLoadedModelsForKey = null
        viewModelScope.launch {
            prefsRepo.updateCustomGeminiApiKey("")
            _uiState.update {
                it.copy(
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
        val effectiveCandidate = sanitizedInput.ifEmpty { _uiState.value.customGeminiApiKey }
        viewModelScope.launch {
            _uiState.update { it.copy(isCheckingKey = true) }
            val result = geminiClient.verifyApiKey(effectiveCandidate)
            if (result.isValid && sanitizedInput.isNotEmpty() && sanitizedInput != _uiState.value.customGeminiApiKey) {
                prefsRepo.updateCustomGeminiApiKey(sanitizedInput)
            }
            _uiState.update {
                it.copy(
                    isCheckingKey = false,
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

    fun importLessonFromUrl(rawUrl: String) {
        val state = _uiState.value
        if (state.isImportingMemory) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isImportingMemory = true,
                    memoryErrorMessage = null,
                    memoryStatusMessage = null
                )
            }
            LessonMemoryImporter.importFromUrl(rawUrl, state.selectedSubject)
                .onSuccess { entity ->
                    chatDao.insertLessonMemory(entity)
                    _uiState.update {
                        it.copy(
                            isImportingMemory = false,
                            memoryStatusMessage = "Installed to memory: ${entity.title}"
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isImportingMemory = false,
                            memoryErrorMessage = err.localizedMessage ?: "Failed to import lesson URL."
                        )
                    }
                }
        }
    }

    fun importLessonFromFileUri(uri: Uri) {
        val state = _uiState.value
        if (state.isImportingMemory) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isImportingMemory = true,
                    memoryErrorMessage = null,
                    memoryStatusMessage = null
                )
            }
            LessonMemoryImporter.importFromFile(
                context = getApplication(),
                uri = uri,
                subject = state.selectedSubject,
                customApiKey = state.customGeminiApiKey,
                modelId = state.selectedModelId,
                geminiClient = geminiClient
            )
                .onSuccess { entity ->
                    chatDao.insertLessonMemory(entity)
                    _uiState.update {
                        it.copy(
                            isImportingMemory = false,
                            memoryStatusMessage = "Installed lesson file: ${entity.title}"
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isImportingMemory = false,
                            memoryErrorMessage = err.localizedMessage ?: "Failed to import lesson file."
                        )
                    }
                }
        }
    }

    fun deleteLessonMemory(memoryId: Long) {
        viewModelScope.launch {
            chatDao.deleteLessonMemory(memoryId)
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
            prefsRepo.updateLanguage(langCode)
            _uiState.update { it.copy(thailandBlockedNotice = false) }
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

    fun selectWebSearchHost(host: WebSearchHost) {
        _uiState.update { it.copy(webSearchHost = host) }
        viewModelScope.launch {
            prefsRepo.updateWebSearchHost(host)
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
                activeMainTab = MainContentTab.CHAT,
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
                activeMainTab = MainContentTab.CHAT,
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

        // NOTE: Never reset state.selectedSubject on send — it remains active inside the chat box!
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
                val allMemories = chatDao.getAllLessonMemoriesOnce()
                val relevantMemories = LessonMemoryImporter.selectRelevantMemoriesForPrompt(
                    allMemories = allMemories,
                    selectedSubject = state.selectedSubject,
                    query = parsedCommand.cleanPrompt
                )
                val memoryContext = LessonMemoryImporter.formatMemoriesForSystemPrompt(relevantMemories)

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
                        it.copy(
                            streamingText = state.strings.webSearchSearchingNotice
                                .replace("www.google.com", state.webSearchHost.host)
                        )
                    }
                    val isKhmerCtx = state.languageCode.equals("km", ignoreCase = true) ||
                        state.country.countryCode.equals("KH", ignoreCase = true)
                    val searchRes = googleSearcher.searchAndSelectReferenceImage(
                        rawQuery = parsedCommand.webSearchQuery,
                        difficulty = parsedCommand.webSearchDifficulty,
                        isKhmer = isKhmerCtx,
                        customApiKey = state.customGeminiApiKey,
                        geminiClient = geminiClient,
                        searchHost = state.webSearchHost
                    )
                    val candidate = searchRes.getOrElse { err ->
                        throw err
                    }
                    var webGuideText = ""
                    var usedModel = state.selectedModelId
                    geminiClient.streamArtWebSearchGuide(
                        customApiKey = state.customGeminiApiKey,
                        modelId = state.selectedModelId,
                        discoveredModelIds = state.availableLiveModels.map { it.id },
                        candidateImage = candidate,
                        topicQuery = parsedCommand.webSearchQuery,
                        difficulty = parsedCommand.webSearchDifficulty,
                        languageCode = state.languageCode,
                        country = state.country,
                        searchHost = state.webSearchHost
                    ).collect { update ->
                        webGuideText = update.text
                        usedModel = update.usedModelId
                        _uiState.update { it.copy(streamingText = update.text) }
                    }

                    if (webGuideText.isNotBlank()) {
                        val badge = "${state.country.flagEmoji} $countryName • $subjectTitle • /websearch (${state.webSearchHost.host}) • $usedModel"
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
                    customApiKey = state.customGeminiApiKey,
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
                    lessonMemoryContext = memoryContext,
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
                    customApiKey = state.customGeminiApiKey,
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
}
