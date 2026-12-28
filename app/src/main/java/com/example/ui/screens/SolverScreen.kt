package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddComment
import androidx.compose.material.icons.rounded.Architecture
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.VoiceOverOff
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.R
import com.example.data.ai.GeminiModelCatalog
import com.example.data.curriculum.AppStrings
import com.example.data.curriculum.CurriculumCatalog
import com.example.data.curriculum.KhmerEssayLength
import com.example.data.curriculum.SlashCommandHelper
import com.example.data.curriculum.SubjectCategory
import com.example.data.local.ApiKeyProfileMode
import com.example.data.local.BrowserPlatformPreset
import com.example.data.local.ChatMessageEntity
import com.example.data.local.ChatSessionEntity
import com.example.data.local.McpConnectorEntity
import com.example.ui.SolverUiState
import com.example.ui.components.AssistantMessageBubble
import com.example.ui.components.CountryCurriculumSheet
import com.example.ui.components.PlusAttachmentSheet
import com.example.ui.components.SavedChatsPanel
import com.example.ui.components.SlashCommandPluginMenu
import com.example.ui.components.ThailandBlockedNoticeCard
import com.example.ui.components.TutorialPopupDialog
import com.example.ui.components.UserMessageBubble
import com.example.ui.theme.AppTheme
import com.example.ui.theme.luminousGlow
import com.example.ui.theme.rememberGlowPulse
import com.example.ui.theme.AppUiTheme
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SolverScreen(
    uiState: SolverUiState,
    messages: List<ChatMessageEntity>,
    sessions: List<ChatSessionEntity>,
    mcpConnectors: List<McpConnectorEntity>,
    onInputChanged: (String) -> Unit,
    onSendMessage: () -> Unit,
    onQuickPromptClick: (String) -> Unit,
    onSubjectSelected: (SubjectCategory) -> Unit,
    onModelSelected: (String) -> Unit,
    onRefreshLiveModels: () -> Unit,
    onEssayLengthSelected: (KhmerEssayLength) -> Unit,
    onCountrySelected: (com.example.data.curriculum.CountryCurriculum) -> Unit,
    onCustomCountrySelected: (String) -> Unit,
    onLanguageSelected: (String) -> Unit,
    onGradeSelected: (com.example.data.curriculum.GradeLevel) -> Unit,
    onToggleAutoSolve: (Boolean) -> Unit,
    onUiThemeSelected: (AppUiTheme) -> Unit,
    onToggleChristmasBackground: (Boolean) -> Unit,
    onToggleDrawingMode: (Boolean) -> Unit,
    onClearAttachment: () -> Unit,
    onTakePhotoClick: () -> Unit,
    onChoosePhotoClick: () -> Unit,
    onUploadFileClick: () -> Unit,
    onNewChat: () -> Unit,
    onOpenSession: (Long) -> Unit,
    onDeleteSession: (Long) -> Unit,
    onAnalyzeCurriculumWithAi: () -> Unit,
    onThailandBlockedNotice: () -> Unit,
    onDismissThailandNotice: () -> Unit,
    onDismissError: () -> Unit,
    onSaveApiKey: (String) -> Unit,
    onClearApiKey: () -> Unit,
    onVerifyApiKey: (String) -> Unit,
    onCheckGetKeyLink: () -> Unit,
    onSelectApiKeyMode: (ApiKeyProfileMode) -> Unit,
    onToggleFreeModelsFilter: (Boolean) -> Unit,
    // MCP Connectors Callbacks
    onPickMcpCustomLogo: () -> Unit,
    onClearPendingMcpLogo: () -> Unit,
    onAddBrowserMcpConnector: (BrowserPlatformPreset) -> Unit,
    onAddCustomMcpConnector: (
        name: String,
        mcpServerUrl: String,
        serverUrl: String,
        customLogoPath: String?,
        useOAuth: Boolean,
        oauthTokenInput: String,
        iconKey: String,
        onSuccess: () -> Unit
    ) -> Unit,
    onToggleMcpConnectorEnabled: (McpConnectorEntity) -> Unit,
    onTestMcpConnector: (McpConnectorEntity) -> Unit,
    onDeleteMcpConnector: (Long) -> Unit,
    onClearMcpNotice: () -> Unit,
    // Token & OAuth Callbacks
    onSetAuthUseOAuth: (Boolean) -> Unit,
    onGenerateToken: () -> Unit,
    onVerifyToken: (String) -> Boolean,
    onClearTokenNotice: () -> Unit,
    // Account & Tutorial Callbacks
    onPickProfilePhoto: () -> Unit,
    onSignInAccount: (String, String, Boolean, String) -> Unit,
    onSignUpAccount: (String, String, String, String, Boolean, String) -> Unit,
    onSignOutAccount: () -> Unit,
    onClearAuthError: () -> Unit,
    onDismissTutorial: (Boolean) -> Unit,
    onReopenTutorial: () -> Unit,
    // Voice input, Stop generating, Edit-replace & AI Speaking Mode
    onVoiceRecordClick: () -> Unit,
    onStopGenerating: () -> Unit,
    onEditUserMessage: (ChatMessageEntity) -> Unit,
    onCancelEditMessage: () -> Unit,
    onToggleSpeechMode: () -> Unit,
    onToggleSpeakMessage: (ChatMessageEntity) -> Unit,
    // Google Sign-In & Online Updates
    onContinueWithGoogle: (String) -> Unit = {},
    onSaveGoogleWebClientId: (String) -> Unit = {},
    onCheckForUpdates: () -> Unit = {},
    onOpenUpdateWebsite: () -> Unit = {},
    // Khmer Educational Textbook Creator
    onUpdateTextbookMeta: (String, String, String) -> Unit = { _, _, _ -> },
    onGenerateTextbookAi: (String, String, String, Int, com.example.data.document.IllustrationStyle, com.example.data.document.TextbookFontFamily) -> Unit = { _, _, _, _, _, _ -> },
    onUpdateTextbookPage: (Int, com.example.data.document.TextbookPageObject) -> Unit = { _, _ -> },
    onGenerateTextbookImageAi: (Int, String, com.example.data.document.IllustrationStyle) -> Unit = { _, _, _ -> },
    onApplyTextbookStyle: (Int, com.example.data.document.IllustrationStyle) -> Unit = { _, _ -> },
    onPickTextbookImageForPage: (Int) -> Unit = {},
    onPickTextbookEmblemForPage: (Int) -> Unit = {},
    onAddTextbookPage: () -> Unit = {},
    onDuplicateTextbookPage: (Int) -> Unit = {},
    onMoveTextbookPage: (Int, Int) -> Unit = { _, _ -> },
    onDeleteTextbookPage: (Int) -> Unit = {},
    onExportTextbookPdf: () -> Unit = {},
    onShareTextbookPdf: (String) -> Unit = {},
    onOpenTextbookPdf: (String) -> Unit = {}
) {
    val strings = uiState.strings
    val listState = rememberLazyListState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboardManager.current

    var showPlusMenuSheet by remember { mutableStateOf(false) }
    var showCountrySheet by remember { mutableStateOf(false) }
    var countrySheetInitialTab by remember { mutableIntStateOf(0) }
    var showHistoryPanel by remember { mutableStateOf(false) }
    var showSettingsPage by remember { mutableStateOf(false) }
    var showTextbookCreator by remember { mutableStateOf(false) }
    var settingsInitialTab by remember { mutableStateOf(SettingsSidebarTab.API) }
    var showAccountDialog by remember { mutableStateOf(false) }
    var previewImagePath by remember { mutableStateOf<String?>(null) }
    var dismissedSlashForText by remember { mutableStateOf<String?>(null) }

    val isKhmerContext = uiState.country.countryCode.equals("KH", ignoreCase = true) ||
        uiState.languageCode.equals("km", ignoreCase = true)
    val allSlashCommands = remember(uiState.country.countryCode, uiState.languageCode, uiState.selectedSubject) {
        SlashCommandHelper.buildCommandsForContext(
            country = uiState.country,
            languageCode = uiState.languageCode,
            selectedSubject = uiState.selectedSubject
        )
    }
    val activeSlashToken = remember(uiState.inputText) {
        SlashCommandHelper.extractActiveSlashQuery(uiState.inputText)
    }
    val filteredSlashCommands = remember(allSlashCommands, activeSlashToken) {
        if (activeSlashToken == null) emptyList()
        else SlashCommandHelper.filterCommands(allSlashCommands, activeSlashToken)
    }
    val showSlashMenu = activeSlashToken != null &&
        filteredSlashCommands.isNotEmpty() &&
        dismissedSlashForText != uiState.inputText

    LaunchedEffect(uiState.inputText) {
        if (dismissedSlashForText != null && dismissedSlashForText != uiState.inputText) {
            dismissedSlashForText = null
        }
    }

    LaunchedEffect(messages.size, uiState.streamingText) {
        val total = messages.size + if (uiState.isGenerating) 1 else 0
        if (total > 0) {
            listState.animateScrollToItem(total - 1)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.statusBars,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = AppTheme.colors.headerContainer,
                        titleContentColor = Color.White,
                        actionIconContentColor = Color.White
                    ),
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { showAccountDialog = true }
                                .padding(vertical = 2.dp, horizontal = 2.dp)
                                .testTag("topbar_logo_account_button")
                        ) {
                            val headerGlow = rememberGlowPulse(durationMillis = 2400, minValue = 0.28f, maxValue = 0.72f)
                            Box(
                                modifier = Modifier.luminousGlow(
                                    glowColor = AppTheme.colors.glowAccent,
                                    elevation = 10.dp,
                                    shape = RoundedCornerShape(12.dp),
                                    alpha = headerGlow * 0.65f
                                )
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_khmer_logo),
                                    contentDescription = strings.authAccountDialogTitle,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(11.dp))
                                )
                                uiState.currentUser?.let { user ->
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                    ) {
                                        ProfileAvatarBox(
                                            imagePath = user.profileImagePath,
                                            fallbackName = user.name,
                                            sizeDp = 16
                                        )
                                    }
                                }
                            }
                            Column {
                                Text(
                                    text = strings.appTitle,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val countryLabel = uiState.customCountryName?.takeIf { it.isNotBlank() }
                                    ?: "${uiState.country.flagEmoji} ${uiState.country.nameEn}"
                                val modelInfo = GeminiModelCatalog.findById(uiState.selectedModelId)
                                val modelShort = if (isKhmerContext) modelInfo.khmerName else modelInfo.displayName
                                val accountLabel = uiState.currentUser?.name?.let { "$it • " }.orEmpty()
                                Text(
                                    text = "$accountLabel$countryLabel • $modelShort",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AppTheme.colors.headerAccent,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    },
                    actions = {
                        val speechActive = uiState.isSpeechModeEnabled || uiState.isJarvisSpeaking
                        IconButton(
                            onClick = onToggleSpeechMode,
                            modifier = Modifier
                                .size(42.dp)
                                .testTag("jarvis_speech_mode_button")
                        ) {
                            Icon(
                                imageVector = if (speechActive) {
                                    Icons.Rounded.RecordVoiceOver
                                } else {
                                    Icons.Rounded.VoiceOverOff
                                },
                                contentDescription = if (speechActive) {
                                    strings.jarvisSpeechModeOn
                                } else {
                                    strings.jarvisSpeechModeOff
                                },
                                tint = if (speechActive) AppTheme.colors.headerAccent else Color.White.copy(alpha = 0.85f)
                            )
                        }
                        IconButton(
                            onClick = { showTextbookCreator = true },
                            modifier = Modifier
                                .size(42.dp)
                                .testTag("open_textbook_creator_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                contentDescription = if (isKhmerContext) "បង្កើតសៀវភៅពុម្ព" else "Textbook Creator",
                                tint = AppTheme.colors.headerAccent
                            )
                        }
                        IconButton(
                            onClick = {
                                countrySheetInitialTab = 0
                                showCountrySheet = true
                            },
                            modifier = Modifier
                                .size(42.dp)
                                .testTag("country_selector_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Public,
                                contentDescription = "ប្រទេស និងកម្មវិធីសិក្សា",
                                tint = AppTheme.colors.headerAccent
                            )
                        }
                        IconButton(
                            onClick = { showHistoryPanel = true },
                            modifier = Modifier
                                .size(42.dp)
                                .testTag("history_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.History,
                                contentDescription = strings.historyTitle,
                                tint = Color.White
                            )
                        }
                        IconButton(
                            onClick = {
                                settingsInitialTab = SettingsSidebarTab.API
                                showSettingsPage = true
                            },
                            modifier = Modifier
                                .size(42.dp)
                                .testTag("settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = strings.settingsTitle,
                                tint = AppTheme.colors.headerAccent
                            )
                        }
                        if (messages.isNotEmpty()) {
                            IconButton(
                                onClick = onNewChat,
                                modifier = Modifier
                                    .size(42.dp)
                                    .testTag("new_chat_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AddComment,
                                    contentDescription = strings.newChat,
                                    tint = Color.White
                                )
                            }
                        }
                    }
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .imePadding()
                    .navigationBarsPadding(),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 840.dp)
                        .fillMaxSize()
                ) {
                    AnimatedVisibility(visible = uiState.thailandBlockedNotice) {
                        Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                ThailandBlockedNoticeCard(strings = strings)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    TextButton(onClick = onDismissThailandNotice) {
                                        Text(strings.close)
                                    }
                                }
                            }
                        }
                    }

                    AnimatedVisibility(visible = uiState.isApiKeyMissing && uiState.errorNotice == null) {
                        Surface(
                            onClick = {
                                settingsInitialTab = SettingsSidebarTab.API
                                showSettingsPage = true
                            },
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Info,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Text(
                                    text = strings.missingApiKeyNotice,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }

                    // Main Chat & Christmas Background Workspace
                    Box(modifier = Modifier.weight(1f)) {
                        if (uiState.christmasBackgroundEnabled) {
                            ChristmasWorkspaceBackdrop(isDark = AppTheme.colors.isDark)
                        }

                        if (messages.isEmpty() && !uiState.isGenerating) {
                            WelcomeCurriculumDashboard(
                                uiState = uiState,
                                isKhmer = isKhmerContext,
                                enabledMcpCount = mcpConnectors.count { it.isEnabled },
                                onOpenCurriculumSheet = {
                                    countrySheetInitialTab = 2
                                    showCountrySheet = true
                                },
                                onOpenUiSettings = {
                                    settingsInitialTab = SettingsSidebarTab.UI
                                    showSettingsPage = true
                                },
                                onOpenMcpSettings = {
                                    settingsInitialTab = SettingsSidebarTab.MCP
                                    showSettingsPage = true
                                },
                                onToggleSpeechMode = onToggleSpeechMode,
                                onSelectSubject = onSubjectSelected,
                                onToggleDrawingMode = onToggleDrawingMode,
                                onSamplePromptClick = { subject, prompt ->
                                    onSubjectSelected(subject)
                                    onQuickPromptClick(prompt)
                                }
                            )
                        } else {
                            LazyColumn(
                                state = listState,
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(messages, key = { it.id }) { msg ->
                                    if (msg.role == "user") {
                                        UserMessageBubble(
                                            message = msg,
                                            strings = strings,
                                            onImageClick = { previewImagePath = it },
                                            onCopyClick = { copied ->
                                                clipboard.setText(AnnotatedString(copied))
                                                scope.launch {
                                                    snackbarHostState.showSnackbar(strings.copiedToast)
                                                }
                                            },
                                            onEditClick = onEditUserMessage,
                                            modifier = Modifier.animateItem()
                                        )
                                    } else {
                                        AssistantMessageBubble(
                                            text = msg.text,
                                            curriculumBadge = msg.curriculumBadge,
                                            isError = msg.isError,
                                            isStreaming = false,
                                            strings = strings,
                                            isThisMessageSpeaking = uiState.isJarvisSpeaking &&
                                                uiState.speakingMessageId == msg.id,
                                            onToggleSpeakClick = { onToggleSpeakMessage(msg) },
                                            onImageClick = { previewImagePath = it },
                                            onCopyClick = { copied ->
                                                clipboard.setText(AnnotatedString(copied))
                                                scope.launch {
                                                    snackbarHostState.showSnackbar(strings.copiedToast)
                                                }
                                            },
                                            onFollowUpClick = { followUp ->
                                                onQuickPromptClick(followUp)
                                            },
                                            modifier = Modifier.animateItem()
                                        )
                                    }
                                }

                                if (uiState.isGenerating) {
                                    item(key = "streaming_bubble") {
                                        val badgeCountry = uiState.customCountryName?.takeIf { it.isNotBlank() }
                                            ?: uiState.country.nameEn
                                        val badgeSubject = strings.subjectNames[uiState.selectedSubject]
                                            ?: uiState.selectedSubject.name
                                        AssistantMessageBubble(
                                            text = uiState.streamingText,
                                            curriculumBadge = "${uiState.country.flagEmoji} $badgeCountry • $badgeSubject",
                                            isError = false,
                                            isStreaming = true,
                                            strings = strings,
                                            onImageClick = { previewImagePath = it },
                                            onCopyClick = {},
                                            onFollowUpClick = {},
                                            modifier = Modifier.animateItem()
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (uiState.isGenerating) {
                        LinearProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(2.dp),
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }

                    AnimatedVisibility(visible = uiState.isSpeechModeEnabled || uiState.isJarvisSpeaking) {
                        Surface(
                            onClick = onToggleSpeechMode,
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.9f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("jarvis_active_banner")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = if (uiState.isJarvisSpeaking) {
                                            Icons.Rounded.GraphicEq
                                        } else {
                                            Icons.Rounded.RecordVoiceOver
                                        },
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = if (uiState.isJarvisSpeaking) {
                                            strings.jarvisSpeakingNow
                                        } else {
                                            "${strings.jarvisSpeechModeOn} • ${strings.jarvisSpeechModeDesc}"
                                        },
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = strings.jarvisStopButton,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }

                    AnimatedVisibility(visible = showSlashMenu) {
                        SlashCommandPluginMenu(
                            commands = filteredSlashCommands,
                            isKhmer = isKhmerContext,
                            onSelectCommand = { item ->
                                val updated = SlashCommandHelper.applySlashCommand(
                                    currentInput = uiState.inputText,
                                    activeToken = activeSlashToken,
                                    item = item
                                )
                                dismissedSlashForText = updated
                                onInputChanged(updated)
                            },
                            onDismiss = { dismissedSlashForText = uiState.inputText }
                        )
                    }

                    // Bottom Chat Input Box with Subject Dropdown, Model Switcher, Drawing Mode, Voice & Stop
                    ChatInputBar(
                        uiState = uiState,
                        isKhmer = isKhmerContext,
                        isSlashMenuVisible = showSlashMenu,
                        onSubjectSelected = onSubjectSelected,
                        onModelSelected = onModelSelected,
                        onRefreshLiveModels = onRefreshLiveModels,
                        onEssayLengthSelected = onEssayLengthSelected,
                        onToggleDrawingMode = onToggleDrawingMode,
                        onInputChanged = { newText ->
                            dismissedSlashForText = null
                            onInputChanged(newText)
                        },
                        onSlashButtonClick = {
                            if (showSlashMenu) {
                                dismissedSlashForText = uiState.inputText
                            } else if (activeSlashToken != null) {
                                dismissedSlashForText = null
                            } else {
                                val current = uiState.inputText
                                val next = when {
                                    current.isEmpty() -> "/"
                                    current.last().isWhitespace() -> "$current/"
                                    else -> "$current /"
                                }
                                dismissedSlashForText = null
                                onInputChanged(next)
                            }
                        },
                        onPlusClick = { showPlusMenuSheet = true },
                        onVoiceRecordClick = onVoiceRecordClick,
                        onStopGenerating = onStopGenerating,
                        onCancelEditMessage = onCancelEditMessage,
                        onClearAttachment = onClearAttachment,
                        onSendClick = onSendMessage,
                        onDismissError = onDismissError
                    )
                }
            }
        }

        // Smooth Left-to-Right Slide Animation for Saved Chats
        AnimatedVisibility(
            visible = showHistoryPanel,
            enter = slideInHorizontally(animationSpec = tween(320)) { -it } + fadeIn(tween(240)),
            exit = slideOutHorizontally(animationSpec = tween(260)) { -it } + fadeOut(tween(200))
        ) {
            SavedChatsPanel(
                sessions = sessions,
                activeSessionId = uiState.activeSessionId,
                strings = strings,
                onSelectSession = onOpenSession,
                onDeleteSession = onDeleteSession,
                onNewChat = onNewChat,
                onDismiss = { showHistoryPanel = false }
            )
        }

        // Smooth Left-to-Right Slide Animation for Full-Screen Sidebar Settings Page
        AnimatedVisibility(
            visible = showSettingsPage,
            enter = slideInHorizontally(animationSpec = tween(340)) { -it } + fadeIn(tween(260)),
            exit = slideOutHorizontally(animationSpec = tween(280)) { -it } + fadeOut(tween(220))
        ) {
            SettingsScreen(
                initialSidebarTab = settingsInitialTab,
                strings = strings,
                languageCode = uiState.languageCode,
                selectedUiTheme = uiState.selectedUiTheme,
                christmasBackgroundEnabled = uiState.christmasBackgroundEnabled,
                drawingModeEnabled = uiState.drawingModeEnabled,
                selectedModelId = uiState.selectedModelId,
                availableLiveModels = uiState.availableLiveModels,
                isLoadingLiveModels = uiState.isLoadingLiveModels,
                liveModelsError = uiState.liveModelsError,
                showOnlyFreeModels = uiState.showOnlyFreeModels,
                essayLength = uiState.essayLength,
                autoSolveOnAttach = uiState.autoSolveOnAttach,
                apiKeyMode = uiState.apiKeyMode,
                savedCustomApiKey = uiState.activeApiKeyInput,
                activeKeySource = uiState.activeKeySource,
                keyCheckResult = uiState.keyCheckResult,
                isCheckingKey = uiState.isCheckingKey,
                linkCheckResult = uiState.linkCheckResult,
                isCheckingLink = uiState.isCheckingLink,
                mcpConnectors = mcpConnectors,
                testingMcpConnectorId = uiState.testingMcpConnectorId,
                mcpActionStatus = uiState.mcpActionStatus,
                mcpActionError = uiState.mcpActionError,
                pendingCustomMcpLogoPath = uiState.pendingCustomMcpLogoPath,
                generatedAccessToken = uiState.generatedAccessToken,
                oauthTokenVerified = uiState.oauthTokenVerified,
                tokenActionNotice = uiState.tokenActionNotice,
                tokenActionError = uiState.tokenActionError,
                onSelectUiTheme = onUiThemeSelected,
                onToggleChristmasBackground = onToggleChristmasBackground,
                onToggleDrawingMode = onToggleDrawingMode,
                onSelectModel = onModelSelected,
                onToggleFreeModelsFilter = onToggleFreeModelsFilter,
                onRefreshLiveModels = onRefreshLiveModels,
                onSelectEssayLength = onEssayLengthSelected,
                onToggleAutoSolve = onToggleAutoSolve,
                onSelectApiKeyMode = onSelectApiKeyMode,
                onSaveApiKey = onSaveApiKey,
                onClearApiKey = onClearApiKey,
                onVerifyCurrentKey = onVerifyApiKey,
                onCheckAndGetKeyLink = onCheckGetKeyLink,
                onPickMcpCustomLogo = onPickMcpCustomLogo,
                onClearPendingMcpLogo = onClearPendingMcpLogo,
                onAddBrowserMcpConnector = onAddBrowserMcpConnector,
                onAddCustomMcpConnector = onAddCustomMcpConnector,
                onToggleMcpConnectorEnabled = onToggleMcpConnectorEnabled,
                onTestMcpConnector = onTestMcpConnector,
                onDeleteMcpConnector = onDeleteMcpConnector,
                onClearMcpNotice = onClearMcpNotice,
                onGenerateToken = onGenerateToken,
                onVerifyToken = onVerifyToken,
                onClearTokenNotice = onClearTokenNotice,
                onOpenCountryLanguageSettings = {
                    countrySheetInitialTab = 0
                    showCountrySheet = true
                },
                onOpenTutorial = onReopenTutorial,
                onCheckForUpdates = onCheckForUpdates,
                onOpenUpdateWebsite = onOpenUpdateWebsite,
                isCheckingUpdate = uiState.isCheckingUpdate,
                updateStatusMessage = uiState.updateStatusMessage,
                updateErrorMessage = uiState.updateErrorMessage,
                onClose = { showSettingsPage = false }
            )
        }

        AnimatedVisibility(
            visible = showTextbookCreator,
            enter = slideInHorizontally(animationSpec = tween(320)) { it } + fadeIn(tween(240)),
            exit = slideOutHorizontally(animationSpec = tween(260)) { it } + fadeOut(tween(200))
        ) {
            TextbookCreatorScreen(
                document = uiState.textbookDocument,
                languageCode = uiState.languageCode,
                isGeneratingDoc = uiState.isGeneratingTextbook,
                isGeneratingImage = uiState.isGeneratingTextbookImage,
                isExportingPdf = uiState.isExportingTextbookPdf,
                statusMessage = uiState.textbookStatusMessage,
                errorMessage = uiState.textbookErrorMessage,
                lastExportedPdfPath = uiState.lastExportedPdfPath,
                onBack = { showTextbookCreator = false },
                onUpdateDocumentMeta = onUpdateTextbookMeta,
                onGenerateDocumentAi = onGenerateTextbookAi,
                onUpdatePage = onUpdateTextbookPage,
                onGenerateIllustrationForPage = onGenerateTextbookImageAi,
                onApplyStyleToPageImage = onApplyTextbookStyle,
                onPickImageForPage = onPickTextbookImageForPage,
                onPickEmblemForPage = onPickTextbookEmblemForPage,
                onAddPage = onAddTextbookPage,
                onDuplicatePage = onDuplicateTextbookPage,
                onMovePage = onMoveTextbookPage,
                onDeletePage = onDeleteTextbookPage,
                onExportPdf = onExportTextbookPdf,
                onSharePdf = onShareTextbookPdf,
                onOpenPdf = onOpenTextbookPdf
            )
        }
    }

    if (showPlusMenuSheet) {
        PlusAttachmentSheet(
            strings = strings,
            autoSolveOnAttach = uiState.autoSolveOnAttach,
            onToggleAutoSolve = onToggleAutoSolve,
            onTakePhotoClick = onTakePhotoClick,
            onChoosePhotoClick = onChoosePhotoClick,
            onUploadFileClick = onUploadFileClick,
            onDismiss = { showPlusMenuSheet = false }
        )
    }

    if (showCountrySheet) {
        CountryCurriculumSheet(
            initialTab = countrySheetInitialTab,
            activeCountry = uiState.country,
            customCountryName = uiState.customCountryName,
            activeLanguageCode = uiState.languageCode,
            activeGradeLevel = uiState.gradeLevel,
            strings = strings,
            curriculumDeepDiveText = uiState.curriculumDeepDiveText,
            isLoadingDeepDive = uiState.isLoadingCurriculumDeepDive,
            onSelectCountry = onCountrySelected,
            onSelectCustomCountry = onCustomCountrySelected,
            onSelectLanguage = onLanguageSelected,
            onSelectGradeLevel = onGradeSelected,
            onAnalyzeCurriculumWithAi = onAnalyzeCurriculumWithAi,
            onThailandQueryDetected = onThailandBlockedNotice,
            onDismiss = { showCountrySheet = false }
        )
    }

    if (showAccountDialog) {
        AccountProfileDialog(
            user = uiState.currentUser,
            strings = strings,
            isProcessing = uiState.isAuthProcessing,
            authError = uiState.authError,
            pendingProfilePhotoPath = uiState.pendingAuthProfilePath,
            authUseOAuth = uiState.authUseOAuth,
            generatedAccessToken = uiState.generatedAccessToken,
            onSetUseOAuth = onSetAuthUseOAuth,
            onGenerateToken = onGenerateToken,
            onPickProfilePhoto = onPickProfilePhoto,
            onSignIn = onSignInAccount,
            onSignUp = onSignUpAccount,
            onContinueWithGoogle = onContinueWithGoogle,
            googleWebClientId = uiState.googleWebClientId,
            onSaveGoogleWebClientId = onSaveGoogleWebClientId,
            onSignOut = onSignOutAccount,
            onClearError = onClearAuthError,
            onDismiss = { showAccountDialog = false }
        )
    }

    if (uiState.showTutorialPopup && !showSettingsPage) {
        TutorialPopupDialog(
            strings = strings,
            languageCode = uiState.languageCode,
            onSelectLanguage = onLanguageSelected,
            onOpenSettingsForApiKey = {
                settingsInitialTab = SettingsSidebarTab.API
                showSettingsPage = true
            },
            onOkDismiss = onDismissTutorial
        )
    }

    if (!previewImagePath.isNullOrBlank()) {
        val targetPath = previewImagePath!!
        val previewModel: Any = if (targetPath.startsWith("http://") || targetPath.startsWith("https://")) {
            targetPath
        } else {
            File(targetPath)
        }
        Dialog(onDismissRequest = { previewImagePath = null }) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface
            ) {
                Box {
                    AsyncImage(
                        model = previewModel,
                        contentDescription = "Problem image preview",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp)
                    )
                    IconButton(
                        onClick = { previewImagePath = null },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.8f), CircleShape)
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = strings.close)
                    }
                }
            }
        }
    }
}

@Composable
private fun ChristmasWorkspaceBackdrop(isDark: Boolean) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("christmas_workspace_backdrop")
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_christmas_bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    MaterialTheme.colorScheme.background.copy(
                        alpha = if (isDark) 0.58f else 0.78f
                    )
                )
        )
        Canvas(modifier = Modifier.fillMaxSize()) {
            val flakes = listOf(
                Triple(0.08f, 0.08f, 5f),
                Triple(0.22f, 0.14f, 3.5f),
                Triple(0.38f, 0.05f, 4.5f),
                Triple(0.55f, 0.12f, 3f),
                Triple(0.74f, 0.07f, 5.5f),
                Triple(0.90f, 0.16f, 4f),
                Triple(0.14f, 0.85f, 4.5f),
                Triple(0.86f, 0.82f, 5f),
                Triple(0.93f, 0.45f, 3.5f),
                Triple(0.06f, 0.52f, 3.5f)
            )
            flakes.forEach { (fx, fy, radiusPx) ->
                drawCircle(
                    color = Color.White.copy(alpha = if (isDark) 0.34f else 0.48f),
                    radius = radiusPx.dp.toPx() * 0.45f,
                    center = Offset(size.width * fx, size.height * fy)
                )
            }
        }
    }
}

@Composable
private fun WelcomeCurriculumDashboard(
    uiState: SolverUiState,
    isKhmer: Boolean,
    enabledMcpCount: Int,
    onOpenCurriculumSheet: () -> Unit,
    onOpenUiSettings: () -> Unit,
    onOpenMcpSettings: () -> Unit,
    onToggleSpeechMode: () -> Unit,
    onSelectSubject: (SubjectCategory) -> Unit,
    onToggleDrawingMode: (Boolean) -> Unit,
    onSamplePromptClick: (SubjectCategory, String) -> Unit
) {
    val strings = uiState.strings
    val country = uiState.country
    val activeModel = GeminiModelCatalog.findById(uiState.selectedModelId)

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Redesigned Hero Studio Banner with Luminous White & Blue Glow
        item {
            val heroGlow = rememberGlowPulse(durationMillis = 2600, minValue = 0.25f, maxValue = 0.58f)
            val heroShape = RoundedCornerShape(24.dp)
            Surface(
                shape = heroShape,
                border = BorderStroke(1.5.dp, AppTheme.colors.glowAccent.copy(alpha = 0.55f)),
                tonalElevation = 0.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .luminousGlow(
                        glowColor = AppTheme.colors.glowPrimary,
                        elevation = 14.dp,
                        shape = heroShape,
                        alpha = heroGlow
                    )
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(
                            id = if (uiState.christmasBackgroundEnabled) R.drawable.img_christmas_bg else R.drawable.img_scholar_banner
                        ),
                        contentDescription = strings.appTitle,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(186.dp)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(186.dp)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        AppTheme.colors.headerContainer.copy(alpha = 0.40f),
                                        AppTheme.colors.heroOverlayBottom
                                    )
                                )
                            )
                    )

                    // Top Status Strip inside Hero
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            onClick = onOpenUiSettings,
                            shape = RoundedCornerShape(10.dp),
                            color = AppTheme.colors.headerContainer.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, AppTheme.colors.headerAccent.copy(alpha = 0.7f)),
                            modifier = Modifier.testTag("hero_theme_switcher_chip")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = if (uiState.christmasBackgroundEnabled) Icons.Rounded.AcUnit else Icons.Rounded.Palette,
                                    contentDescription = null,
                                    tint = AppTheme.colors.headerAccent,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = if (uiState.christmasBackgroundEnabled) {
                                        strings.christmasBgBadge
                                    } else {
                                        if (isKhmer) uiState.selectedUiTheme.styleTagKm else uiState.selectedUiTheme.styleTagEn
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    maxLines = 1
                                )
                            }
                        }

                        Surface(
                            onClick = { onToggleDrawingMode(!uiState.drawingModeEnabled) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (uiState.drawingModeEnabled) {
                                AppTheme.colors.headerAccent
                            } else {
                                Color.Black.copy(alpha = 0.55f)
                            },
                            modifier = Modifier.testTag("hero_drawing_mode_chip")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Brush,
                                    contentDescription = null,
                                    tint = if (uiState.drawingModeEnabled) AppTheme.colors.headerContainer else Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = if (uiState.drawingModeEnabled) strings.drawingModeOnLabel else strings.drawingModeOffLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (uiState.drawingModeEnabled) AppTheme.colors.headerContainer else Color.White,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val langLabel = CurriculumCatalog.findLanguageByCode(uiState.languageCode)?.nativeName
                            ?: uiState.languageCode.uppercase()
                        Text(
                            text = "${country.flagEmoji} ${uiState.customCountryName ?: country.nameNative} • $langLabel",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = AppTheme.colors.headerAccent
                        )
                        Text(
                            text = "${country.authorityName} • ${if (isKhmer) activeModel.khmerName else activeModel.displayName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.94f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // 1-Tap Subject Studio (Highlighting សិល្បៈ, English, Math, Khmer, Physics, Chemistry...)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (isKhmer) "ជ្រើសរើសមុខវិជ្ជា និងស្ទូឌីយោគូររូបភាព" else "Subject Studio & Drawing Workspace",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
                val featuredSubjects = remember(uiState.sortedSubjects) {
                    val priorityOrder = listOf(
                        SubjectCategory.ART,
                        SubjectCategory.ENGLISH,
                        SubjectCategory.MATHEMATICS_ALGEBRA,
                        SubjectCategory.MATHEMATICS_GEOMETRY,
                        SubjectCategory.LITERATURE,
                        SubjectCategory.PHYSICS,
                        SubjectCategory.CHEMISTRY,
                        SubjectCategory.HOME_ECONOMICS,
                        SubjectCategory.BIOLOGY
                    )
                    priorityOrder.filter { it in uiState.sortedSubjects }
                }
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(featuredSubjects, key = { it.id }) { subject ->
                        val isSelected = subject == uiState.selectedSubject
                        val isNewBadge = subject == SubjectCategory.ART || subject == SubjectCategory.ENGLISH
                        val cardShape = RoundedCornerShape(16.dp)
                        Surface(
                            onClick = { onSelectSubject(subject) },
                            shape = cardShape,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else if (!AppTheme.colors.isDark) {
                                Color.White
                            } else {
                                MaterialTheme.colorScheme.surface
                            },
                            border = BorderStroke(
                                width = if (isSelected) 1.75.dp else 1.dp,
                                color = if (isSelected) AppTheme.colors.glowPrimary
                                else AppTheme.colors.glowPrimary.copy(alpha = 0.20f)
                            ),
                            tonalElevation = 0.dp,
                            modifier = Modifier
                                .widthIn(min = 128.dp, max = 180.dp)
                                .then(
                                    if (isSelected) {
                                        Modifier.luminousGlow(
                                            glowColor = AppTheme.colors.glowPrimary,
                                            elevation = 10.dp,
                                            shape = cardShape,
                                            alpha = 0.36f
                                        )
                                    } else {
                                        Modifier.luminousGlow(
                                            glowColor = AppTheme.colors.glowPrimary,
                                            elevation = 4.dp,
                                            shape = cardShape,
                                            alpha = 0.14f
                                        )
                                    }
                                )
                                .testTag("studio_subject_card_${subject.id}")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = if (subject == SubjectCategory.ART || uiState.drawingModeEnabled) {
                                            Icons.Rounded.Brush
                                        } else {
                                            Icons.Rounded.School
                                        },
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    if (isNewBadge) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = MaterialTheme.colorScheme.secondaryContainer
                                        ) {
                                            Text(
                                                text = if (isKhmer) "ថ្មី" else "NEW",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = strings.subjectNames[subject] ?: subject.name,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // Quick MCP Connectors & AI Speaking Mode Feature Strip
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    onClick = onOpenMcpSettings,
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.75f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("dashboard_mcp_shortcut")
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Hub,
                            contentDescription = strings.settingsTabMcp,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${strings.settingsTabMcp} ($enabledMcpCount)",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1
                            )
                            Text(
                                text = strings.mcpAddConnectButton,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                val isSpeechOn = uiState.isSpeechModeEnabled || uiState.isJarvisSpeaking
                Surface(
                    onClick = onToggleSpeechMode,
                    shape = RoundedCornerShape(16.dp),
                    color = if (isSpeechOn) AppTheme.colors.headerContainer
                    else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                    border = BorderStroke(
                        1.dp,
                        if (isSpeechOn) AppTheme.colors.headerAccent
                        else MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("dashboard_speaking_mode_shortcut")
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (isSpeechOn) Icons.Rounded.RecordVoiceOver else Icons.Rounded.VoiceOverOff,
                            contentDescription = strings.jarvisSpeechModeOn,
                            tint = if (isSpeechOn) AppTheme.colors.headerAccent else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isSpeechOn) strings.jarvisSpeechModeOn else strings.jarvisSpeechModeOff,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = if (isSpeechOn) AppTheme.colors.headerAccent else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = strings.jarvisSpeechModeDesc,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSpeechOn) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        item {
            Surface(
                onClick = onOpenCurriculumSheet,
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                tonalElevation = 1.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("curriculum_priority_card")
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.School,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = strings.curriculumBannerTitle,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                        Text(
                            text = strings.viewFullCurriculum,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }

                    val top3 = country.prioritizedSubjects.sortedBy { it.priorityRank }.take(3)
                    top3.forEach { priority ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.secondaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${priority.priorityRank}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = priority.localSubjectTitle,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                                )
                                Text(
                                    text = priority.weightSummary,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = strings.quickSamplesTitle,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        items(strings.samplePrompts) { (subject, prompt) ->
            Surface(
                onClick = { onSamplePromptClick(subject, prompt) },
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = strings.subjectNames[subject] ?: subject.name,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = prompt,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun ChatInputBar(
    uiState: SolverUiState,
    isKhmer: Boolean,
    isSlashMenuVisible: Boolean,
    onSubjectSelected: (SubjectCategory) -> Unit,
    onModelSelected: (String) -> Unit,
    onRefreshLiveModels: () -> Unit,
    onEssayLengthSelected: (KhmerEssayLength) -> Unit,
    onToggleDrawingMode: (Boolean) -> Unit,
    onInputChanged: (String) -> Unit,
    onSlashButtonClick: () -> Unit,
    onPlusClick: () -> Unit,
    onVoiceRecordClick: () -> Unit,
    onStopGenerating: () -> Unit,
    onCancelEditMessage: () -> Unit,
    onClearAttachment: () -> Unit,
    onSendClick: () -> Unit,
    onDismissError: () -> Unit
) {
    val strings = uiState.strings
    val englishSubjectNames = remember { AppStrings.forLanguage("en").subjectNames }
    val prioritizedRanks = remember(uiState.country) {
        uiState.country.prioritizedSubjects.associate { it.subject to it.priorityRank }
    }

    var isSubjectDropdownOpen by remember { mutableStateOf(false) }
    var isModelDropdownOpen by remember { mutableStateOf(false) }
    var subjectSearchQuery by remember { mutableStateOf("") }

    val filteredSubjects = remember(uiState.sortedSubjects, subjectSearchQuery, strings.subjectNames) {
        if (subjectSearchQuery.isBlank()) {
            uiState.sortedSubjects
        } else {
            val q = subjectSearchQuery.trim().lowercase()
            uiState.sortedSubjects.filter { subj ->
                val localName = (strings.subjectNames[subj] ?: subj.name).lowercase()
                val enName = (englishSubjectNames[subj] ?: subj.name).lowercase()
                localName.contains(q) || enName.contains(q) || subj.id.contains(q)
            }
        }
    }

    val hasContent = uiState.inputText.isNotBlank() || uiState.pendingAttachment != null
    var textFieldValueState by remember {
        mutableStateOf(
            TextFieldValue(
                text = uiState.inputText,
                selection = TextRange(uiState.inputText.length)
            )
        )
    }
    val syncedTextFieldValue = if (textFieldValueState.text == uiState.inputText) {
        textFieldValueState
    } else {
        TextFieldValue(
            text = uiState.inputText,
            selection = TextRange(uiState.inputText.length)
        )
    }

    val composerShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    Surface(
        color = if (!AppTheme.colors.isDark) Color.White else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, AppTheme.colors.glowPrimary.copy(alpha = 0.22f)),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        shape = composerShape,
        modifier = Modifier
            .fillMaxWidth()
            .luminousGlow(
                glowColor = AppTheme.colors.glowPrimary,
                elevation = 14.dp,
                shape = composerShape,
                alpha = 0.22f
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (uiState.editingMessageId != null) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("editing_message_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = strings.editingBannerLabel,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        TextButton(
                            onClick = onCancelEditMessage,
                            modifier = Modifier.testTag("cancel_edit_button")
                        ) {
                            Text(strings.cancelEditLabel)
                        }
                    }
                }
            }

            if (uiState.isListeningVoice) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("voice_listening_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.GraphicEq,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = strings.voiceListeningLabel,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            if (!uiState.errorNotice.isNullOrBlank()) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = uiState.errorNotice,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = onDismissError,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = strings.close,
                                tint = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            uiState.pendingAttachment?.let { attachment ->
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (attachment.isImage) {
                            AsyncImage(
                                model = File(attachment.localPath),
                                contentDescription = attachment.displayName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Description,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Text(
                            text = attachment.displayName,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = onClearAttachment,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = strings.clearAttachment,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // IN-BOX SUBJECT DROPDOWN + MODEL SWITCHER + 1-TAP DRAWING MODE TOGGLE (scrolls cleanly on narrow screens)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box {
                    val activeSubjectName = strings.subjectNames[uiState.selectedSubject]
                        ?: uiState.selectedSubject.name
                    Surface(
                        onClick = {
                            subjectSearchQuery = ""
                            isSubjectDropdownOpen = true
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = if (uiState.selectedSubject == SubjectCategory.ALL) {
                            MaterialTheme.colorScheme.surfaceVariant
                        } else {
                            MaterialTheme.colorScheme.secondaryContainer
                        },
                        border = BorderStroke(
                            1.dp,
                            if (uiState.selectedSubject == SubjectCategory.ALL) {
                                MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                            } else {
                                MaterialTheme.colorScheme.secondary
                            }
                        ),
                        modifier = Modifier.testTag("chat_box_subject_dropdown")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                contentDescription = strings.subjectSelectorLabel,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "${strings.subjectSelectorLabel}: $activeSubjectName",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Icon(
                                imageVector = Icons.Rounded.ExpandMore,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = isSubjectDropdownOpen,
                        onDismissRequest = { isSubjectDropdownOpen = false },
                        modifier = Modifier
                            .widthIn(min = 270.dp, max = 340.dp)
                            .background(MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = subjectSearchQuery,
                                onValueChange = { subjectSearchQuery = it },
                                placeholder = {
                                    Text(
                                        text = strings.searchSubjectHint,
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Search,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("subject_dropdown_search")
                            )

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 260.dp)
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                filteredSubjects.forEach { subject ->
                                    val isSelected = subject == uiState.selectedSubject
                                    val rank = prioritizedRanks[subject]
                                    val localName = strings.subjectNames[subject] ?: subject.name
                                    val enName = englishSubjectNames[subject] ?: subject.name
                                    val subLabel = if (localName != enName) enName else null

                                    Surface(
                                        onClick = {
                                            onSubjectSelected(subject)
                                            isSubjectDropdownOpen = false
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (isSelected) {
                                            MaterialTheme.colorScheme.secondaryContainer
                                        } else {
                                            Color.Transparent
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("subject_dropdown_item_${subject.id}")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            if (rank != null && rank <= 3) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Star,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.secondary,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = localName,
                                                    style = MaterialTheme.typography.labelLarge.copy(
                                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                                    )
                                                )
                                                if (subLabel != null) {
                                                    Text(
                                                        text = subLabel,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                            if (isSelected) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Quick In-Box AI Model Switcher Dropdown
                Box {
                    val activeModel = GeminiModelCatalog.findById(uiState.selectedModelId)
                    Surface(
                        onClick = {
                            if (uiState.availableLiveModels.isEmpty() && !uiState.isApiKeyMissing) {
                                onRefreshLiveModels()
                            }
                            isModelDropdownOpen = true
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = AppTheme.colors.headerContainer,
                        border = BorderStroke(1.dp, AppTheme.colors.headerAccent.copy(alpha = 0.72f)),
                        modifier = Modifier.testTag("chat_box_model_dropdown")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = activeModel.id,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = AppTheme.colors.headerAccent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Icon(
                                imageVector = Icons.Rounded.ExpandMore,
                                contentDescription = "Select AI Model",
                                tint = AppTheme.colors.headerAccent,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = isModelDropdownOpen,
                        onDismissRequest = { isModelDropdownOpen = false },
                        modifier = Modifier
                            .widthIn(min = 250.dp, max = 330.dp)
                            .background(MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 320.dp)
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = strings.modelSectionTitle,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                            val allQuickModels = (GeminiModelCatalog.models.map { it.id } + uiState.availableLiveModels.map { it.id }).distinct()
                            allQuickModels.forEach { mId ->
                                val opt = GeminiModelCatalog.findById(mId)
                                val isSel = activeModel.id == mId
                                Surface(
                                    onClick = {
                                        onModelSelected(mId)
                                        isModelDropdownOpen = false
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isSel) AppTheme.colors.headerContainer else Color.Transparent,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (isKhmer) opt.khmerName else opt.displayName,
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                color = if (isSel) AppTheme.colors.headerAccent else MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = opt.apiModelId,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (isSel) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        if (isSel) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = null,
                                                tint = AppTheme.colors.headerAccent,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Universal 1-Tap Drawing Pictures Mode Toggle Pill (Works for ALL Subjects)
                Surface(
                    onClick = { onToggleDrawingMode(!uiState.drawingModeEnabled) },
                    shape = RoundedCornerShape(12.dp),
                    color = if (uiState.drawingModeEnabled) {
                        MaterialTheme.colorScheme.tertiaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    },
                    border = BorderStroke(
                        1.dp,
                        if (uiState.drawingModeEnabled) MaterialTheme.colorScheme.tertiary
                        else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                    ),
                    modifier = Modifier.testTag("chat_box_drawing_mode_toggle")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (uiState.drawingModeEnabled) Icons.Rounded.Brush else Icons.Rounded.Architecture,
                            contentDescription = strings.drawingModeTitle,
                            tint = if (uiState.drawingModeEnabled) MaterialTheme.colorScheme.onTertiaryContainer
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (uiState.drawingModeEnabled) strings.drawingModeOnLabel else strings.drawingModeOffLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (uiState.drawingModeEnabled) MaterialTheme.colorScheme.onTertiaryContainer
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }

                // Locked Auto Mode indicator pill for Khmer Literature (cannot be changed)
                if (uiState.selectedSubject == SubjectCategory.LITERATURE) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, AppTheme.colors.glowPrimary.copy(alpha = 0.45f)),
                        modifier = Modifier.testTag("essay_length_auto_locked_badge")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = "Auto locked",
                                tint = AppTheme.colors.glowPrimary,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "ស្វ័យប្រវត្តិ (Auto)",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    onClick = onPlusClick,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("plus_menu_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = strings.plusMenuTitle,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }

                OutlinedTextField(
                    value = syncedTextFieldValue,
                    onValueChange = { newValue ->
                        textFieldValueState = newValue
                        onInputChanged(newValue.text)
                    },
                    placeholder = {
                        Text(
                            text = strings.chatPlaceholder,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    trailingIcon = {
                        IconButton(
                            onClick = onSlashButtonClick,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("slash_plugin_button")
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isSlashMenuVisible) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.secondaryContainer
                                }
                            ) {
                                Text(
                                    text = "/",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = if (isSlashMenuVisible) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onSecondaryContainer
                                    },
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    },
                    maxLines = 4,
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(
                        onSend = { if (hasContent && !uiState.isGenerating) onSendClick() }
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chat_input_field")
                )

                Surface(
                    onClick = onVoiceRecordClick,
                    shape = CircleShape,
                    color = if (uiState.isListeningVoice) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.secondaryContainer
                    },
                    contentColor = if (uiState.isListeningVoice) {
                        MaterialTheme.colorScheme.onError
                    } else {
                        MaterialTheme.colorScheme.onSecondaryContainer
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("voice_record_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (uiState.isListeningVoice) {
                                Icons.Rounded.Stop
                            } else {
                                Icons.Rounded.Mic
                            },
                            contentDescription = strings.voiceRecordLabel,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }

                if (uiState.isGenerating) {
                    Surface(
                        onClick = onStopGenerating,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("stop_generation_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Stop,
                                contentDescription = strings.stopGeneratingLabel,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                } else {
                    val sendGlow = if (hasContent) {
                        rememberGlowPulse(durationMillis = 1700, minValue = 0.35f, maxValue = 0.78f)
                    } else {
                        0f
                    }
                    Surface(
                        onClick = { if (hasContent) onSendClick() },
                        enabled = hasContent,
                        shape = CircleShape,
                        color = if (hasContent) {
                            AppTheme.colors.glowPrimary
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        },
                        contentColor = if (hasContent) {
                            Color.White
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .then(
                                if (hasContent) {
                                    Modifier.luminousGlow(
                                        glowColor = AppTheme.colors.glowAccent,
                                        elevation = 10.dp,
                                        shape = CircleShape,
                                        alpha = sendGlow
                                    )
                                } else {
                                    Modifier
                                }
                            )
                            .testTag("send_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = "Send",
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
