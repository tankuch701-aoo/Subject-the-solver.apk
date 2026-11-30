package com.example.ui

import android.app.Application
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.ApiKeyCheckResult
import com.example.data.ai.ApiKeySource
import com.example.data.ai.GeminiApiClient
import com.example.data.ai.GeminiModelCatalog
import com.example.data.ai.GetKeyLinkCheckResult
import com.example.data.ai.MissingGeminiApiKeyException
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
import com.example.data.local.AttachmentStorage
import com.example.data.local.ChatMessageEntity
import com.example.data.local.ChatSessionEntity
import com.example.data.local.LessonMemoryEntity
import com.example.data.local.LessonMemoryImporter
import com.example.data.local.PreferencesRepository
import com.example.data.local.PreparedAttachment
import kotlinx.coroutines.CancellationException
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
import java.io.File

data class SolverUiState(
    val country: CountryCurriculum = CurriculumCatalog.countries.first(),
    val customCountryName: String? = null,
    val languageCode: String = "km",
    val gradeLevel: GradeLevel = GradeLevel.UPPER_SECONDARY,
    val selectedSubject: SubjectCategory = SubjectCategory.ALL,
    val autoSolveOnAttach: Boolean = true,
    val selectedModelId: String = GeminiModelCatalog.defaultModel.id,
    val essayLength: KhmerEssayLength = KhmerEssayLength.STANDARD,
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
    val customGeminiApiKey: String = "",
    val activeKeySource: ApiKeySource = ApiKeySource.NONE,
    val keyCheckResult: ApiKeyCheckResult? = null,
    val isCheckingKey: Boolean = false,
    val linkCheckResult: GetKeyLinkCheckResult? = null,
    val isCheckingLink: Boolean = false,
    val isImportingMemory: Boolean = false,
    val memoryStatusMessage: String? = null,
    val memoryErrorMessage: String? = null
)

class SolverViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = PreferencesRepository(application)
    private val chatDao = AppDatabase.getInstance(application).chatDao()
    private val geminiClient = GeminiApiClient()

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

    private val _activeSessionId = MutableStateFlow<Long?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val messages: StateFlow<List<ChatMessageEntity>> = _activeSessionId
        .flatMapLatest { sessionId ->
            if (sessionId == null) flowOf(emptyList())
            else chatDao.getMessagesForSession(sessionId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private var activeGenerationJob: Job? = null

    init {
        viewModelScope.launch {
            prefsRepo.preferencesFlow.collect { prefs ->
                val country = CurriculumCatalog.findCountryByCode(prefs.countryCode)
                    ?: CurriculumCatalog.countries.first()
                _uiState.update { state ->
                    state.copy(
                        country = country,
                        customCountryName = prefs.customCountryName,
                        languageCode = prefs.languageCode,
                        gradeLevel = prefs.gradeLevel,
                        selectedSubject = prefs.selectedSubject,
                        autoSolveOnAttach = prefs.autoSolveOnAttach,
                        selectedModelId = prefs.selectedModelId,
                        essayLength = prefs.essayLength,
                        strings = AppStrings.forLanguage(prefs.languageCode),
                        sortedSubjects = CurriculumCatalog.sortedSubjectsForCountry(country),
                        customGeminiApiKey = prefs.customGeminiApiKey,
                        activeKeySource = geminiClient.resolveKeySource(prefs.customGeminiApiKey),
                        isApiKeyMissing = !geminiClient.hasValidApiKey(prefs.customGeminiApiKey)
                    )
                }
            }
        }
    }

    fun selectModel(modelId: String) {
        viewModelScope.launch {
            prefsRepo.updateSelectedModel(modelId)
        }
    }

    fun selectEssayLength(length: KhmerEssayLength) {
        viewModelScope.launch {
            prefsRepo.updateEssayLength(length)
        }
    }

    fun saveApiKey(rawKey: String) {
        val trimmed = rawKey.trim()
        viewModelScope.launch {
            prefsRepo.updateCustomGeminiApiKey(trimmed)
            verifyApiKey(trimmed)
        }
    }

    fun clearApiKey() {
        viewModelScope.launch {
            prefsRepo.updateCustomGeminiApiKey("")
            _uiState.update { it.copy(keyCheckResult = null) }
        }
    }

    fun verifyApiKey(candidateKey: String) {
        val effectiveCandidate = candidateKey.trim().ifEmpty { _uiState.value.customGeminiApiKey }
        viewModelScope.launch {
            _uiState.update { it.copy(isCheckingKey = true) }
            val result = geminiClient.verifyApiKey(effectiveCandidate)
            _uiState.update {
                it.copy(
                    isCheckingKey = false,
                    keyCheckResult = result,
                    isApiKeyMissing = !geminiClient.hasValidApiKey(effectiveCandidate)
                )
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

    fun clearMemoryNotices() {
        _uiState.update { it.copy(memoryStatusMessage = null, memoryErrorMessage = null) }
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
        _activeSessionId.value = null
        _uiState.update {
            it.copy(
                activeSessionId = null,
                isGenerating = false,
                streamingText = "",
                pendingAttachment = null,
                errorNotice = null
            )
        }
    }

    fun openSession(sessionId: Long) {
        activeGenerationJob?.cancel()
        _activeSessionId.value = sessionId
        _uiState.update {
            it.copy(
                activeSessionId = sessionId,
                isGenerating = false,
                streamingText = "",
                pendingAttachment = null,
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

        // NOTE: Never reset state.selectedSubject on send — it remains active inside the chat box!
        activeGenerationJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    inputText = if (overridePrompt == null) "" else it.inputText,
                    pendingAttachment = null,
                    isGenerating = true,
                    streamingText = "",
                    errorNotice = null
                )
            }

            try {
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
                val modelShort = GeminiModelCatalog.findById(state.selectedModelId).displayName
                val badge = "${state.country.flagEmoji} $countryName • $subjectTitle$levelSuffix • $modelShort"

                var finalText = ""
                geminiClient.streamSolveProblem(
                    customApiKey = state.customGeminiApiKey,
                    modelId = state.selectedModelId,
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
                    customSubjectOverride = safeCustomSubject
                ).collect { partial ->
                    finalText = partial
                    _uiState.update { it.copy(streamingText = partial) }
                }

                if (finalText.isNotBlank()) {
                    chatDao.insertMessage(
                        ChatMessageEntity(
                            sessionId = sessionId,
                            role = "assistant",
                            text = finalText,
                            curriculumBadge = badge
                        )
                    )
                    chatDao.touchSession(sessionId, System.currentTimeMillis())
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
