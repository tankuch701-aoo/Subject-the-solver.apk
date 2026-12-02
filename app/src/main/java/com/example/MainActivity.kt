package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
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
                            onReopenTutorial = viewModel::reopenTutorial
                        )
                    }
                }
            }
        }
    }
}
