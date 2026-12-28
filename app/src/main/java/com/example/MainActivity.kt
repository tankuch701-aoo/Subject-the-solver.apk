package com.example

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.AttachmentStorage
import com.example.ui.SolverViewModel
import android.os.Build
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.core.content.FileProvider
import com.example.ui.components.MandatoryUpdateDialog
import com.example.ui.components.TutorialPopupDialog
import com.example.ui.screens.AuthGateScreen
import com.example.ui.screens.SolverScreen
import com.example.ui.theme.AppTheme
import com.example.ui.theme.HomeworkSolverTheme
import java.io.File

class MainActivity : ComponentActivity() {

    private val viewModel: SolverViewModel by viewModels()

    override fun onResume() {
        super.onResume()
        viewModel.onAppResumedForUpdates()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.filterTouchesWhenObscured = true
        enableEdgeToEdge()

        setContent {
            val context = LocalContext.current
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val messages by viewModel.messages.collectAsStateWithLifecycle()
            val sessions by viewModel.sessions.collectAsStateWithLifecycle()
            val mcpConnectors by viewModel.mcpConnectors.collectAsStateWithLifecycle()

            var pendingCameraFile by remember { mutableStateOf<File?>(null) }

            val takePictureLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.TakePicture()
            ) { success ->
                val file = pendingCameraFile
                if (success && file != null) {
                    viewModel.onCameraPhotoCaptured(file)
                } else {
                    file?.delete()
                }
                pendingCameraFile = null
            }

            val cameraPermissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission()
            ) { granted ->
                if (granted) {
                    val (uri, file) = AttachmentStorage.createTempCameraUri(context)
                    pendingCameraFile = file
                    runCatching { takePictureLauncher.launch(uri) }
                        .onFailure {
                            file.delete()
                            pendingCameraFile = null
                            Toast.makeText(context, uiState.strings.cameraPermissionNeeded, Toast.LENGTH_SHORT).show()
                        }
                } else {
                    Toast.makeText(
                        context,
                        uiState.strings.cameraPermissionNeeded,
                        Toast.LENGTH_LONG
                    ).show()
                }
            }

            fun launchChatCamera() {
                val hasCamera = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.CAMERA
                ) == PackageManager.PERMISSION_GRANTED
                if (hasCamera) {
                    val (uri, file) = AttachmentStorage.createTempCameraUri(context)
                    pendingCameraFile = file
                    runCatching { takePictureLauncher.launch(uri) }
                        .onFailure {
                            file.delete()
                            pendingCameraFile = null
                            Toast.makeText(context, uiState.strings.cameraPermissionNeeded, Toast.LENGTH_SHORT).show()
                        }
                } else {
                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                }
            }

            val photoPickerLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.PickVisualMedia()
            ) { uri ->
                uri?.let { viewModel.onUriPicked(it) }
            }

            val profilePhotoPickerLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.PickVisualMedia()
            ) { uri ->
                uri?.let { viewModel.onAuthProfilePhotoPicked(it) }
            }

            val profileDocFallbackLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.OpenDocument()
            ) { uri ->
                uri?.let { viewModel.onAuthProfilePhotoPicked(it) }
            }

            val mcpLogoPickerLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.PickVisualMedia()
            ) { uri ->
                uri?.let { viewModel.onMcpCustomLogoPicked(it) }
            }

            val mcpLogoDocFallbackLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.OpenDocument()
            ) { uri ->
                uri?.let { viewModel.onMcpCustomLogoPicked(it) }
            }

            val filePickerLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.OpenDocument()
            ) { uri ->
                uri?.let { viewModel.onUriPicked(it) }
            }

            fun launchProfilePhotoPicker() {
                runCatching {
                    profilePhotoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }.onFailure {
                    runCatching { profileDocFallbackLauncher.launch(arrayOf("image/*")) }
                }
            }

            fun launchMcpLogoPicker() {
                runCatching {
                    mcpLogoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }.onFailure {
                    runCatching { mcpLogoDocFallbackLauncher.launch(arrayOf("image/*")) }
                }
            }

            // Runtime POST_NOTIFICATIONS request (Android 13+) for persistent update reminders
            val notificationPermissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission()
            ) { granted ->
                if (granted) {
                    viewModel.onAppResumedForUpdates()
                }
            }
            LaunchedEffect(Unit) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                ) {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }

            // Textbook Creator Image & Optional Emblem Pickers
            var pendingTextbookImagePageIndex by remember { mutableIntStateOf(0) }
            var pendingTextbookPickIsEmblem by remember { mutableStateOf(false) }

            val textbookPhotoPickerLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.PickVisualMedia()
            ) { uri ->
                uri?.let {
                    if (pendingTextbookPickIsEmblem) {
                        viewModel.setTextbookEmblemUri(pendingTextbookImagePageIndex, it)
                    } else {
                        viewModel.setTextbookImageUri(pendingTextbookImagePageIndex, it)
                    }
                }
            }

            val textbookDocFallbackLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.OpenDocument()
            ) { uri ->
                uri?.let {
                    if (pendingTextbookPickIsEmblem) {
                        viewModel.setTextbookEmblemUri(pendingTextbookImagePageIndex, it)
                    } else {
                        viewModel.setTextbookImageUri(pendingTextbookImagePageIndex, it)
                    }
                }
            }

            fun launchTextbookPicker(pageIndex: Int, isEmblem: Boolean) {
                pendingTextbookImagePageIndex = pageIndex
                pendingTextbookPickIsEmblem = isEmblem
                runCatching {
                    textbookPhotoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }.onFailure {
                    runCatching { textbookDocFallbackLauncher.launch(arrayOf("image/*")) }
                }
            }

            fun openPdfFile(path: String) {
                runCatching {
                    val file = File(path)
                    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                    val intent = Intent(Intent.ACTION_VIEW).apply {
                        setDataAndType(uri, "application/pdf")
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    context.startActivity(Intent.createChooser(intent, "Open PDF"))
                }.onFailure {
                    Toast.makeText(context, "No PDF viewer app found.", Toast.LENGTH_SHORT).show()
                }
            }

            fun sharePdfFile(path: String) {
                runCatching {
                    val file = File(path)
                    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "application/pdf"
                        putExtra(Intent.EXTRA_STREAM, uri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    context.startActivity(Intent.createChooser(intent, "Share Textbook PDF"))
                }.onFailure {
                    Toast.makeText(context, "Could not share PDF.", Toast.LENGTH_SHORT).show()
                }
            }

            var activeSpeechRecognizer by remember { mutableStateOf<SpeechRecognizer?>(null) }

            DisposableEffect(Unit) {
                onDispose {
                    runCatching {
                        activeSpeechRecognizer?.cancel()
                        activeSpeechRecognizer?.destroy()
                    }
                    activeSpeechRecognizer = null
                }
            }

            val voiceIntentLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.StartActivityForResult()
            ) { result ->
                viewModel.setVoiceListening(false)
                if (result.resultCode == Activity.RESULT_OK) {
                    val spoken = result.data
                        ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                        ?.firstOrNull()
                    if (!spoken.isNullOrBlank()) {
                        viewModel.onVoiceTranscript(spoken)
                    }
                }
            }

            fun resolveVoiceLocaleTag(langCode: String): String = when (langCode.lowercase()) {
                "km" -> "km-KH"
                "fr" -> "fr-FR"
                "ja" -> "ja-JP"
                "ko" -> "ko-KR"
                "zh" -> "zh-CN"
                "vi" -> "vi-VN"
                "es" -> "es-ES"
                else -> "en-US"
            }

            fun launchSpeechRecognitionNow() {
                if (uiState.isListeningVoice) {
                    runCatching { activeSpeechRecognizer?.stopListening() }
                    viewModel.setVoiceListening(false)
                    return
                }
                val localeTag = resolveVoiceLocaleTag(uiState.languageCode)
                val recognizerIntent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(
                        RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                        RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                    )
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, localeTag)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, localeTag)
                    putExtra(RecognizerIntent.EXTRA_PROMPT, uiState.strings.voiceListeningLabel)
                }

                if (SpeechRecognizer.isRecognitionAvailable(context)) {
                    runCatching {
                        activeSpeechRecognizer?.destroy()
                        val sr = SpeechRecognizer.createSpeechRecognizer(context)
                        sr.setRecognitionListener(object : RecognitionListener {
                            override fun onReadyForSpeech(params: Bundle?) {
                                viewModel.setVoiceListening(true)
                            }
                            override fun onBeginningOfSpeech() {}
                            override fun onRmsChanged(rmsdB: Float) {}
                            override fun onBufferReceived(buffer: ByteArray?) {}
                            override fun onEndOfSpeech() {}
                            override fun onError(error: Int) {
                                viewModel.setVoiceListening(false)
                                if (error != SpeechRecognizer.ERROR_CLIENT &&
                                    error != SpeechRecognizer.ERROR_SPEECH_TIMEOUT &&
                                    error != SpeechRecognizer.ERROR_NO_MATCH
                                ) {
                                    runCatching { voiceIntentLauncher.launch(recognizerIntent) }
                                        .onFailure {
                                            Toast.makeText(
                                                context,
                                                uiState.strings.voiceUnavailableNotice,
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                }
                            }
                            override fun onResults(results: Bundle?) {
                                viewModel.setVoiceListening(false)
                                val spoken = results
                                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                                    ?.firstOrNull()
                                if (!spoken.isNullOrBlank()) {
                                    viewModel.onVoiceTranscript(spoken)
                                }
                            }
                            override fun onPartialResults(partialResults: Bundle?) {}
                            override fun onEvent(eventType: Int, params: Bundle?) {}
                        })
                        activeSpeechRecognizer = sr
                        viewModel.setVoiceListening(true)
                        sr.startListening(recognizerIntent)
                    }.onFailure {
                        viewModel.setVoiceListening(false)
                        runCatching { voiceIntentLauncher.launch(recognizerIntent) }
                            .onFailure {
                                Toast.makeText(
                                    context,
                                    uiState.strings.voiceUnavailableNotice,
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                    }
                } else {
                    runCatching {
                        viewModel.setVoiceListening(true)
                        voiceIntentLauncher.launch(recognizerIntent)
                    }.onFailure {
                        viewModel.setVoiceListening(false)
                        Toast.makeText(
                            context,
                            uiState.strings.voiceUnavailableNotice,
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }

            val recordAudioPermissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission()
            ) { granted ->
                if (granted) {
                    launchSpeechRecognitionNow()
                } else {
                    viewModel.setVoiceListening(false)
                    Toast.makeText(
                        context,
                        uiState.strings.micPermissionNeeded,
                        Toast.LENGTH_LONG
                    ).show()
                }
            }

            fun onVoiceButtonPressed() {
                if (uiState.isListeningVoice) {
                    runCatching { activeSpeechRecognizer?.stopListening() }
                    viewModel.setVoiceListening(false)
                    return
                }
                val hasMic = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.RECORD_AUDIO
                ) == PackageManager.PERMISSION_GRANTED
                if (hasMic) {
                    launchSpeechRecognitionNow()
                } else {
                    recordAudioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                }
            }

            HomeworkSolverTheme(selectedTheme = uiState.selectedUiTheme) {
                when {
                    !uiState.isAuthLoaded -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(AppTheme.colors.headerContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = AppTheme.colors.headerAccent)
                        }
                    }

                    uiState.currentUser == null -> {
                        var showPreAuthTutorial by remember { mutableStateOf(false) }
                        AuthGateScreen(
                            strings = uiState.strings,
                            languageCode = uiState.languageCode,
                            isProcessing = uiState.isAuthProcessing,
                            authError = uiState.authError,
                            pendingProfilePhotoPath = uiState.pendingAuthProfilePath,
                            authUseOAuth = uiState.authUseOAuth,
                            generatedAccessToken = uiState.generatedAccessToken,
                            onSetUseOAuth = viewModel::setAuthUseOAuth,
                            onGenerateToken = viewModel::generateNewAccessToken,
                            onPickProfilePhoto = ::launchProfilePhotoPicker,
                            onSelectLanguage = viewModel::selectLanguage,
                            onOpenTutorial = { showPreAuthTutorial = true },
                            onSignIn = { email, pwd, useOAuth, token ->
                                viewModel.signInLocalAccount(email, pwd, useOAuth, token)
                            },
                            onSignUp = { name, email, pwd, confirm, useOAuth, token ->
                                viewModel.signUpLocalAccount(name, email, pwd, confirm, useOAuth, token)
                            },
                            onContinueWithGoogle = { clientIdOverride ->
                                viewModel.signInWithGoogleAccount(this@MainActivity, clientIdOverride)
                            },
                            googleWebClientId = uiState.googleWebClientId,
                            onSaveGoogleWebClientId = viewModel::saveGoogleWebClientId,
                            onClearError = viewModel::clearAuthError
                        )
                        if (showPreAuthTutorial) {
                            TutorialPopupDialog(
                                strings = uiState.strings,
                                languageCode = uiState.languageCode,
                                onSelectLanguage = viewModel::selectLanguage,
                                onOpenSettingsForApiKey = { showPreAuthTutorial = false },
                                onOkDismiss = { dontShow ->
                                    showPreAuthTutorial = false
                                    if (dontShow) viewModel.dismissTutorial(true)
                                }
                            )
                        }
                    }

                    else -> {
                        SolverScreen(
                            uiState = uiState,
                            messages = messages,
                            sessions = sessions,
                            mcpConnectors = mcpConnectors,
                            onInputChanged = viewModel::onInputTextChanged,
                            onSendMessage = { viewModel.sendMessage() },
                            onQuickPromptClick = { prompt -> viewModel.sendMessage(overridePrompt = prompt) },
                            onSubjectSelected = viewModel::selectSubject,
                            onModelSelected = viewModel::selectModel,
                            onRefreshLiveModels = { viewModel.refreshAvailableModels() },
                            onEssayLengthSelected = viewModel::selectEssayLength,
                            onCountrySelected = viewModel::selectCountry,
                            onCustomCountrySelected = viewModel::selectCustomCountry,
                            onLanguageSelected = viewModel::selectLanguage,
                            onGradeSelected = viewModel::selectGradeLevel,
                            onToggleAutoSolve = viewModel::setAutoSolveOnAttach,
                            onUiThemeSelected = viewModel::selectUiTheme,
                            onToggleChristmasBackground = viewModel::setChristmasBackgroundEnabled,
                            onToggleDrawingMode = viewModel::setDrawingModeEnabled,
                            onClearAttachment = viewModel::clearPendingAttachment,
                            onTakePhotoClick = ::launchChatCamera,
                            onChoosePhotoClick = {
                                runCatching {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }.onFailure {
                                    runCatching {
                                        filePickerLauncher.launch(arrayOf("image/*"))
                                    }
                                }
                            },
                            onUploadFileClick = {
                                runCatching {
                                    filePickerLauncher.launch(
                                        arrayOf("application/pdf", "image/*", "text/*")
                                    )
                                }
                            },
                            onNewChat = viewModel::startNewSession,
                            onOpenSession = viewModel::openSession,
                            onDeleteSession = viewModel::deleteSession,
                            onAnalyzeCurriculumWithAi = viewModel::loadCurriculumDeepDive,
                            onThailandBlockedNotice = viewModel::triggerThailandBlockedNotice,
                            onDismissThailandNotice = viewModel::dismissThailandBlockedNotice,
                            onDismissError = viewModel::dismissError,
                            onSaveApiKey = viewModel::saveApiKey,
                            onClearApiKey = viewModel::clearApiKey,
                            onVerifyApiKey = viewModel::verifyApiKey,
                            onCheckGetKeyLink = viewModel::checkAndPrepareGetKeyLink,
                            onSelectApiKeyMode = viewModel::selectApiKeyMode,
                            onToggleFreeModelsFilter = viewModel::toggleFreeModelsFilter,
                            onPickMcpCustomLogo = ::launchMcpLogoPicker,
                            onClearPendingMcpLogo = viewModel::clearPendingMcpLogo,
                            onAddBrowserMcpConnector = viewModel::addBrowserConnector,
                            onAddCustomMcpConnector = viewModel::addCustomMcpConnector,
                            onToggleMcpConnectorEnabled = viewModel::toggleMcpConnectorEnabled,
                            onTestMcpConnector = viewModel::testMcpConnector,
                            onDeleteMcpConnector = viewModel::deleteMcpConnector,
                            onClearMcpNotice = viewModel::clearMcpNotice,
                            onSetAuthUseOAuth = viewModel::setAuthUseOAuth,
                            onGenerateToken = viewModel::generateNewAccessToken,
                            onVerifyToken = viewModel::verifyTokenForOAuth,
                            onClearTokenNotice = viewModel::clearTokenNotice,
                            onPickProfilePhoto = ::launchProfilePhotoPicker,
                            onSignInAccount = { email, pwd, useOAuth, token ->
                                viewModel.signInLocalAccount(email, pwd, useOAuth, token)
                            },
                            onSignUpAccount = { name, email, pwd, confirm, useOAuth, token ->
                                viewModel.signUpLocalAccount(name, email, pwd, confirm, useOAuth, token)
                            },
                            onSignOutAccount = viewModel::signOutLocalAccount,
                            onClearAuthError = viewModel::clearAuthError,
                            onDismissTutorial = viewModel::dismissTutorial,
                            onReopenTutorial = viewModel::reopenTutorial,
                            onVoiceRecordClick = ::onVoiceButtonPressed,
                            onStopGenerating = viewModel::stopGenerating,
                            onEditUserMessage = viewModel::startEditingUserMessage,
                            onCancelEditMessage = viewModel::cancelEditingUserMessage,
                            onToggleSpeechMode = viewModel::toggleSpeechMode,
                            onToggleSpeakMessage = viewModel::toggleSpeakMessage,
                            onContinueWithGoogle = { clientIdOverride ->
                                viewModel.signInWithGoogleAccount(this@MainActivity, clientIdOverride)
                            },
                            onSaveGoogleWebClientId = viewModel::saveGoogleWebClientId,
                            onCheckForUpdates = { viewModel.checkForAppUpdates(silent = false) },
                            onOpenUpdateWebsite = viewModel::openUpdateWebsite,
                            onUpdateTextbookMeta = viewModel::updateTextbookMeta,
                            onGenerateTextbookAi = viewModel::generateTextbookPagesAi,
                            onUpdateTextbookPage = viewModel::updateTextbookPage,
                            onGenerateTextbookImageAi = viewModel::generateTextbookIllustrationAi,
                            onApplyTextbookStyle = viewModel::applyTextbookIllustrationStyle,
                            onPickTextbookImageForPage = { idx -> launchTextbookPicker(idx, isEmblem = false) },
                            onPickTextbookEmblemForPage = { idx -> launchTextbookPicker(idx, isEmblem = true) },
                            onAddTextbookPage = viewModel::addTextbookPage,
                            onDuplicateTextbookPage = viewModel::duplicateTextbookPage,
                            onMoveTextbookPage = viewModel::moveTextbookPage,
                            onDeleteTextbookPage = viewModel::deleteTextbookPage,
                            onExportTextbookPdf = viewModel::exportTextbookPdf,
                            onShareTextbookPdf = ::sharePdfFile,
                            onOpenTextbookPdf = ::openPdfFile
                        )
                    }
                }

                // Mandatory Online Update Overlay — non-dismissible until app is updated
                val mandatoryUpdate = uiState.pendingMandatoryUpdate
                if (mandatoryUpdate != null) {
                    MandatoryUpdateDialog(
                        updateInfo = mandatoryUpdate,
                        isKhmer = uiState.languageCode.equals("km", ignoreCase = true),
                        isDownloading = uiState.isDownloadingUpdate,
                        downloadProgress = uiState.updateDownloadProgress,
                        statusMessage = uiState.updateStatusMessage,
                        errorMessage = uiState.updateErrorMessage,
                        hasDownloadedApkReady = !uiState.downloadedUpdateApkPath.isNullOrBlank() &&
                            File(uiState.downloadedUpdateApkPath!!).exists(),
                        onDownloadAndInstall = viewModel::downloadAndInstallPendingUpdate,
                        onOpenWebsite = viewModel::openUpdateWebsite
                    )
                }
            }
        }
    }
}
