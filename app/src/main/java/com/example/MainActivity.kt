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
import com.example.ui.components.TutorialPopupDialog
import com.example.ui.screens.AuthGateScreen
import com.example.ui.screens.SolverScreen
import com.example.ui.theme.AppTheme
import com.example.ui.theme.HomeworkSolverTheme
import java.io.File

private enum class CameraCaptureTarget {
    CHAT,
    CREATE
}

class MainActivity : ComponentActivity() {

    private val viewModel: SolverViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.filterTouchesWhenObscured = true
        enableEdgeToEdge()

        setContent {
            val context = LocalContext.current
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val messages by viewModel.messages.collectAsStateWithLifecycle()
            val sessions by viewModel.sessions.collectAsStateWithLifecycle()
            val lessonMemories by viewModel.lessonMemories.collectAsStateWithLifecycle()
            val publicPosts by viewModel.publicPosts.collectAsStateWithLifecycle()
            val myPosts by viewModel.myPosts.collectAsStateWithLifecycle()

            var pendingCameraFile by remember { mutableStateOf<File?>(null) }
            var pendingCameraTarget by remember { mutableStateOf(CameraCaptureTarget.CHAT) }

            val takePictureLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.TakePicture()
            ) { success ->
                val file = pendingCameraFile
                if (success && file != null) {
                    when (pendingCameraTarget) {
                        CameraCaptureTarget.CHAT -> viewModel.onCameraPhotoCaptured(file)
                        CameraCaptureTarget.CREATE -> viewModel.addCreateCameraPhoto(file)
                    }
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

            fun launchCameraFor(target: CameraCaptureTarget) {
                pendingCameraTarget = target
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

            val createMultiImagePickerLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.PickMultipleVisualMedia(10)
            ) { uris ->
                if (uris.isNotEmpty()) {
                    viewModel.addCreateImagesFromUris(uris)
                }
            }

            val createMultiDocFallbackLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.OpenMultipleDocuments()
            ) { uris ->
                if (uris.isNotEmpty()) {
                    viewModel.addCreateImagesFromUris(uris)
                }
            }

            val filePickerLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.OpenDocument()
            ) { uri ->
                uri?.let { viewModel.onUriPicked(it) }
            }

            val lessonFilePickerLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.OpenDocument()
            ) { uri ->
                uri?.let { viewModel.importLessonFromFileUri(it) }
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
                            onPickProfilePhoto = ::launchProfilePhotoPicker,
                            onSelectLanguage = viewModel::selectLanguage,
                            onOpenTutorial = { showPreAuthTutorial = true },
                            onSignIn = viewModel::signInLocalAccount,
                            onSignUp = { name, email, pwd, confirm ->
                                viewModel.signUpLocalAccount(name, email, pwd, confirm)
                            },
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
                            lessonMemories = lessonMemories,
                            publicPosts = publicPosts,
                            myPosts = myPosts,
                            onTabSelected = viewModel::selectMainTab,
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
                            onToggleDrawingMode = viewModel::setDrawingModeEnabled,
                            onWebSearchHostSelected = viewModel::selectWebSearchHost,
                            onClearAttachment = viewModel::clearPendingAttachment,
                            onTakePhotoClick = { launchCameraFor(CameraCaptureTarget.CHAT) },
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
                            onImportLessonFileClick = {
                                runCatching {
                                    lessonFilePickerLauncher.launch(
                                        arrayOf("text/*", "application/pdf", "image/*")
                                    )
                                }
                            },
                            onImportLessonUrlClick = viewModel::importLessonFromUrl,
                            onDeleteLessonMemory = viewModel::deleteLessonMemory,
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
                            onCreateTitleChanged = viewModel::updateCreateTitle,
                            onCreateSubjectSelected = viewModel::updateCreateSubject,
                            onCreateNotesChanged = viewModel::updateCreateNotes,
                            onCreateTargetPagesSelected = viewModel::updateCreateTargetPages,
                            onPickCreateImagesClick = {
                                runCatching {
                                    createMultiImagePickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }.onFailure {
                                    runCatching { createMultiDocFallbackLauncher.launch(arrayOf("image/*")) }
                                }
                            },
                            onTakePhotoForCreateClick = { launchCameraFor(CameraCaptureTarget.CREATE) },
                            onRemoveCreateImage = viewModel::removeCreateImage,
                            onGenerateCreateWithAi = viewModel::generateCreateLessonWithAi,
                            onCreateGeneratedContentChanged = viewModel::updateCreateGeneratedContent,
                            onToggleCreatePublic = viewModel::updateCreatePublicFlag,
                            onSubmitCreatePost = viewModel::submitCreatedPost,
                            onSavePublicPostToMemory = viewModel::savePublicPostToLessonMemory,
                            onTogglePostVisibility = viewModel::togglePostVisibility,
                            onDeleteCreatedPost = viewModel::deleteCreatedPost,
                            onClearOnlineListNotice = viewModel::clearOnlineListNotice,
                            onPickProfilePhoto = ::launchProfilePhotoPicker,
                            onSignInAccount = viewModel::signInLocalAccount,
                            onSignUpAccount = { name, email, pwd, confirm ->
                                viewModel.signUpLocalAccount(name, email, pwd, confirm)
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
                            onToggleSpeakMessage = viewModel::toggleSpeakMessage
                        )
                    }
                }
            }
        }
    }
}
