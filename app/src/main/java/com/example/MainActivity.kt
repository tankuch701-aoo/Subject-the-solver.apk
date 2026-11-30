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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.AttachmentStorage
import com.example.ui.SolverViewModel
import com.example.ui.screens.SolverScreen
import com.example.ui.theme.HomeworkSolverTheme
import java.io.File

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

            val photoPickerLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.PickVisualMedia()
            ) { uri ->
                uri?.let { viewModel.onUriPicked(it) }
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

            HomeworkSolverTheme {
                SolverScreen(
                    uiState = uiState,
                    messages = messages,
                    sessions = sessions,
                    lessonMemories = lessonMemories,
                    onInputChanged = viewModel::onInputTextChanged,
                    onSendMessage = { viewModel.sendMessage() },
                    onQuickPromptClick = { prompt -> viewModel.sendMessage(overridePrompt = prompt) },
                    onSubjectSelected = viewModel::selectSubject,
                    onModelSelected = viewModel::selectModel,
                    onEssayLengthSelected = viewModel::selectEssayLength,
                    onCountrySelected = viewModel::selectCountry,
                    onCustomCountrySelected = viewModel::selectCustomCountry,
                    onLanguageSelected = viewModel::selectLanguage,
                    onGradeSelected = viewModel::selectGradeLevel,
                    onToggleAutoSolve = viewModel::setAutoSolveOnAttach,
                    onClearAttachment = viewModel::clearPendingAttachment,
                    onTakePhotoClick = {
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
                    },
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
                    onCheckGetKeyLink = viewModel::checkAndPrepareGetKeyLink
                )
            }
        }
    }
}
