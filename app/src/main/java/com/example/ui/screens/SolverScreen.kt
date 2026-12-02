package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddComment
import androidx.compose.material.icons.rounded.Architecture
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PostAdd
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Translate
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
import com.example.data.local.ChatMessageEntity
import com.example.data.local.ChatSessionEntity
import com.example.data.local.CreatedLessonPostEntity
import com.example.data.local.LessonMemoryEntity
import com.example.ui.MainContentTab
import com.example.ui.SolverUiState
import com.example.ui.components.AssistantMessageBubble
import com.example.ui.components.CountryCurriculumSheet
import com.example.ui.components.HistoryAndMemoryPanel
import com.example.ui.components.PlusAttachmentSheet
import com.example.ui.components.SlashCommandPluginMenu
import com.example.ui.components.ThailandBlockedNoticeCard
import com.example.ui.components.TutorialPopupDialog
import com.example.ui.components.UserMessageBubble
import com.example.ui.theme.AngkorLogoDeep
import com.example.ui.theme.KbachGoldBright
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SolverScreen(
    uiState: SolverUiState,
    messages: List<ChatMessageEntity>,
    sessions: List<ChatSessionEntity>,
    lessonMemories: List<LessonMemoryEntity>,
    publicPosts: List<CreatedLessonPostEntity>,
    myPosts: List<CreatedLessonPostEntity>,
    onTabSelected: (MainContentTab) -> Unit,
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
    onClearAttachment: () -> Unit,
    onTakePhotoClick: () -> Unit,
    onChoosePhotoClick: () -> Unit,
    onUploadFileClick: () -> Unit,
    onImportLessonFileClick: () -> Unit,
    onImportLessonUrlClick: (String) -> Unit,
    onDeleteLessonMemory: (Long) -> Unit,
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
    // Create & Online List Callbacks
    onCreateTitleChanged: (String) -> Unit,
    onCreateSubjectSelected: (SubjectCategory) -> Unit,
    onCreateNotesChanged: (String) -> Unit,
    onCreateTargetPagesSelected: (Int) -> Unit,
    onPickCreateImagesClick: () -> Unit,
    onTakePhotoForCreateClick: () -> Unit,
    onRemoveCreateImage: (String) -> Unit,
    onGenerateCreateWithAi: () -> Unit,
    onCreateGeneratedContentChanged: (String) -> Unit,
    onToggleCreatePublic: (Boolean) -> Unit,
    onSubmitCreatePost: () -> Unit,
    onSavePublicPostToMemory: (CreatedLessonPostEntity) -> Unit,
    onTogglePostVisibility: (CreatedLessonPostEntity) -> Unit,
    onDeleteCreatedPost: (CreatedLessonPostEntity) -> Unit,
    onClearOnlineListNotice: () -> Unit,
    // Account & Tutorial Callbacks
    onPickProfilePhoto: () -> Unit,
    onSignInAccount: (String, String) -> Unit,
    onSignUpAccount: (String, String, String, String) -> Unit,
    onSignOutAccount: () -> Unit,
    onClearAuthError: () -> Unit,
    onDismissTutorial: (Boolean) -> Unit,
    onReopenTutorial: () -> Unit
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
    var showAccountDialog by remember { mutableStateOf(false) }
    var previewImagePath by remember { mutableStateOf<String?>(null) }
    var dismissedSlashForText by remember { mutableStateOf<String?>(null) }

    BackHandler(enabled = uiState.activeMainTab != MainContentTab.CHAT) {
        onTabSelected(MainContentTab.CHAT)
    }

    val isKhmerContext = uiState.country.countryCode.equals("KH", ignoreCase = true) ||
        uiState.languageCode.equals("km", ignoreCase = true)
    val allSlashCommands = remember(uiState.country.countryCode, uiState.languageCode) {
        SlashCommandHelper.buildCommandsForContext(uiState.country, uiState.languageCode)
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
                        containerColor = AngkorLogoDeep,
                        titleContentColor = Color.White,
                        actionIconContentColor = Color.White
                    ),
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { showAccountDialog = true }
                                .padding(vertical = 2.dp, horizontal = 2.dp)
                                .testTag("topbar_logo_account_button")
                        ) {
                            Box {
                                Image(
                                    painter = painterResource(id = R.drawable.img_khmer_logo),
                                    contentDescription = strings.authAccountDialogTitle,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(9.dp))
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
                                    color = KbachGoldBright,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = {
                                countrySheetInitialTab = 0
                                showCountrySheet = true
                            },
                            modifier = Modifier
                                .size(44.dp)
                                .testTag("country_selector_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Public,
                                contentDescription = strings.countryAndLanguageTitle,
                                tint = KbachGoldBright
                            )
                        }
                        IconButton(
                            onClick = {
                                countrySheetInitialTab = 1
                                showCountrySheet = true
                            },
                            modifier = Modifier
                                .size(44.dp)
                                .testTag("language_selector_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Translate,
                                contentDescription = strings.searchLanguageHint,
                                tint = Color.White
                            )
                        }
                        IconButton(
                            onClick = { showHistoryPanel = true },
                            modifier = Modifier
                                .size(44.dp)
                                .testTag("history_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.History,
                                contentDescription = strings.historyTitle,
                                tint = Color.White
                            )
                        }
                        IconButton(
                            onClick = { showSettingsPage = true },
                            modifier = Modifier
                                .size(44.dp)
                                .testTag("settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = strings.settingsTitle,
                                tint = KbachGoldBright
                            )
                        }
                        if (messages.isNotEmpty()) {
                            IconButton(
                                onClick = onNewChat,
                                modifier = Modifier
                                    .size(44.dp)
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
                    // 3-Tab Contents Row: Chat | Create | Online List
                    MainContentsTabRow(
                        activeTab = uiState.activeMainTab,
                        publicCount = publicPosts.size,
                        strings = strings,
                        onSelectTab = onTabSelected
                    )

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
                            onClick = { showSettingsPage = true },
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

                    // Main Content Area switched across Chat / Create / Online List
                    when (uiState.activeMainTab) {
                        MainContentTab.CHAT -> {
                            Box(modifier = Modifier.weight(1f)) {
                                if (messages.isEmpty() && !uiState.isGenerating) {
                                    WelcomeCurriculumDashboard(
                                        uiState = uiState,
                                        memoryCount = lessonMemories.size,
                                        onOpenCurriculumSheet = {
                                            countrySheetInitialTab = 2
                                            showCountrySheet = true
                                        },
                                        onOpenSettingsMemory = { showSettingsPage = true },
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
                                                    onImageClick = { previewImagePath = it }
                                                )
                                            } else {
                                                AssistantMessageBubble(
                                                    text = msg.text,
                                                    curriculumBadge = msg.curriculumBadge,
                                                    isError = msg.isError,
                                                    isStreaming = false,
                                                    strings = strings,
                                                    onCopyClick = { copied ->
                                                        clipboard.setText(AnnotatedString(copied))
                                                        scope.launch {
                                                            snackbarHostState.showSnackbar(strings.copiedToast)
                                                        }
                                                    },
                                                    onFollowUpClick = { followUp ->
                                                        onQuickPromptClick(followUp)
                                                    }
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
                                                    onCopyClick = {},
                                                    onFollowUpClick = {}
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

                            // Bottom Chat Input Box with In-Box Searchable Subject Dropdown + Persistent Selection
                            ChatInputBar(
                                uiState = uiState,
                                isKhmer = isKhmerContext,
                                isSlashMenuVisible = showSlashMenu,
                                onSubjectSelected = onSubjectSelected,
                                onModelSelected = onModelSelected,
                                onRefreshLiveModels = onRefreshLiveModels,
                                onEssayLengthSelected = onEssayLengthSelected,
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
                                onClearAttachment = onClearAttachment,
                                onSendClick = onSendMessage,
                                onDismissError = onDismissError
                            )
                        }

                        MainContentTab.CREATE -> {
                            Box(modifier = Modifier.weight(1f)) {
                                CreateLessonTab(
                                    uiState = uiState,
                                    onTitleChanged = onCreateTitleChanged,
                                    onSubjectSelected = onCreateSubjectSelected,
                                    onModelSelected = onModelSelected,
                                    onNotesChanged = onCreateNotesChanged,
                                    onTargetPagesSelected = onCreateTargetPagesSelected,
                                    onPickMultipleImagesClick = onPickCreateImagesClick,
                                    onTakePhotoForCreateClick = onTakePhotoForCreateClick,
                                    onRemoveImage = onRemoveCreateImage,
                                    onPreviewImageClick = { previewImagePath = it },
                                    onGenerateCleanPagesWithAi = onGenerateCreateWithAi,
                                    onGeneratedContentChanged = onCreateGeneratedContentChanged,
                                    onTogglePublic = onToggleCreatePublic,
                                    onSubmitPost = onSubmitCreatePost
                                )
                            }
                        }

                        MainContentTab.ONLINE_LIST -> {
                            Box(modifier = Modifier.weight(1f)) {
                                OnlineListTab(
                                    strings = strings,
                                    currentUserId = uiState.currentUser?.id,
                                    publicPosts = publicPosts,
                                    myPosts = myPosts,
                                    noticeMessage = uiState.onlineListNotice,
                                    onSaveToMemory = onSavePublicPostToMemory,
                                    onToggleVisibility = onTogglePostVisibility,
                                    onDeletePost = onDeleteCreatedPost,
                                    onPreviewImageClick = { previewImagePath = it },
                                    onClearNotice = onClearOnlineListNotice
                                )
                            }
                        }
                    }
                }
            }
        }

        // Smooth Left-to-Right Slide Animation for Saved Chats & Lesson Memory
        AnimatedVisibility(
            visible = showHistoryPanel,
            enter = slideInHorizontally(animationSpec = tween(320)) { -it } + fadeIn(tween(240)),
            exit = slideOutHorizontally(animationSpec = tween(260)) { -it } + fadeOut(tween(200))
        ) {
            HistoryAndMemoryPanel(
                sessions = sessions,
                lessonMemories = lessonMemories,
                activeSessionId = uiState.activeSessionId,
                strings = strings,
                isImportingMemory = uiState.isImportingMemory,
                onSelectSession = onOpenSession,
                onDeleteSession = onDeleteSession,
                onNewChat = onNewChat,
                onImportLessonFileClick = onImportLessonFileClick,
                onImportLessonUrlClick = onImportLessonUrlClick,
                onDeleteLessonMemory = onDeleteLessonMemory,
                onDismiss = { showHistoryPanel = false }
            )
        }

        // Smooth Left-to-Right Slide Animation for Full-Screen Settings Page
        AnimatedVisibility(
            visible = showSettingsPage,
            enter = slideInHorizontally(animationSpec = tween(340)) { -it } + fadeIn(tween(260)),
            exit = slideOutHorizontally(animationSpec = tween(280)) { -it } + fadeOut(tween(220))
        ) {
            SettingsScreen(
                strings = strings,
                languageCode = uiState.languageCode,
                selectedModelId = uiState.selectedModelId,
                availableLiveModels = uiState.availableLiveModels,
                isLoadingLiveModels = uiState.isLoadingLiveModels,
                liveModelsError = uiState.liveModelsError,
                essayLength = uiState.essayLength,
                autoSolveOnAttach = uiState.autoSolveOnAttach,
                savedCustomApiKey = uiState.customGeminiApiKey,
                activeKeySource = uiState.activeKeySource,
                keyCheckResult = uiState.keyCheckResult,
                isCheckingKey = uiState.isCheckingKey,
                linkCheckResult = uiState.linkCheckResult,
                isCheckingLink = uiState.isCheckingLink,
                lessonMemories = lessonMemories,
                isImportingMemory = uiState.isImportingMemory,
                memoryStatusMessage = uiState.memoryStatusMessage,
                memoryErrorMessage = uiState.memoryErrorMessage,
                onSelectModel = onModelSelected,
                onRefreshLiveModels = onRefreshLiveModels,
                onSelectEssayLength = onEssayLengthSelected,
                onToggleAutoSolve = onToggleAutoSolve,
                onSaveApiKey = onSaveApiKey,
                onClearApiKey = onClearApiKey,
                onVerifyCurrentKey = onVerifyApiKey,
                onCheckAndGetKeyLink = onCheckGetKeyLink,
                onImportLessonFileClick = onImportLessonFileClick,
                onImportLessonUrlClick = onImportLessonUrlClick,
                onDeleteLessonMemory = onDeleteLessonMemory,
                onOpenCountryLanguageSettings = {
                    countrySheetInitialTab = 0
                    showCountrySheet = true
                },
                onOpenTutorial = onReopenTutorial,
                onClose = { showSettingsPage = false }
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
            onPickProfilePhoto = onPickProfilePhoto,
            onSignIn = onSignInAccount,
            onSignUp = onSignUpAccount,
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
            onOpenSettingsForApiKey = { showSettingsPage = true },
            onOkDismiss = onDismissTutorial
        )
    }

    if (!previewImagePath.isNullOrBlank()) {
        Dialog(onDismissRequest = { previewImagePath = null }) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface
            ) {
                Box {
                    AsyncImage(
                        model = File(previewImagePath!!),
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
private fun MainContentsTabRow(
    activeTab: MainContentTab,
    publicCount: Int,
    strings: com.example.data.curriculum.LocalizedUiStrings,
    onSelectTab: (MainContentTab) -> Unit
) {
    Surface(
        color = AngkorLogoDeep,
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val tabs = listOf(
                Triple(MainContentTab.CHAT, strings.tabChat, Icons.Rounded.Forum),
                Triple(MainContentTab.CREATE, strings.tabCreate, Icons.Rounded.PostAdd),
                Triple(
                    MainContentTab.ONLINE_LIST,
                    if (publicCount > 0) "${strings.tabOnlineList} ($publicCount)" else strings.tabOnlineList,
                    Icons.Rounded.Public
                )
            )
            tabs.forEach { (tab, label, icon) ->
                val isSelected = tab == activeTab
                Surface(
                    onClick = { onSelectTab(tab) },
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) KbachGoldBright else Color.White.copy(alpha = 0.1f),
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) KbachGoldBright else KbachGoldBright.copy(alpha = 0.25f)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("main_tab_${tab.name.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            tint = if (isSelected) AngkorLogoDeep else Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.size(5.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
                            ),
                            color = if (isSelected) AngkorLogoDeep else Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WelcomeCurriculumDashboard(
    uiState: SolverUiState,
    memoryCount: Int,
    onOpenCurriculumSheet: () -> Unit,
    onOpenSettingsMemory: () -> Unit,
    onSamplePromptClick: (SubjectCategory, String) -> Unit
) {
    val strings = uiState.strings
    val country = uiState.country

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.5.dp, KbachGoldBright.copy(alpha = 0.65f)),
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_scholar_banner),
                        contentDescription = strings.appTitle,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(172.dp)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(172.dp)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color(0xDD24050D)
                                    )
                                )
                            )
                    )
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
                            color = KbachGoldBright
                        )
                        Text(
                            text = "${country.authorityName} • ${country.examSystem}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.92f)
                        )
                    }
                }
            }
        }

        // Quick Lesson Memory card shortcut
        item {
            Surface(
                onClick = onOpenSettingsMemory,
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoStories,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${strings.lessonMemoryTitle} ($memoryCount)",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = strings.lessonMemorySubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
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
    onInputChanged: (String) -> Unit,
    onSlashButtonClick: () -> Unit,
    onPlusClick: () -> Unit,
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

    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 4.dp,
        shadowElevation = 6.dp,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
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

            // IN-BOX SUBJECT DROPDOWN + SEARCH BAR (loads persistently inside the chat box, NOT inside typed text, and NEVER resets on Send)
            Row(
                modifier = Modifier.fillMaxWidth(),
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
                        color = AngkorLogoDeep,
                        border = BorderStroke(1.dp, KbachGoldBright.copy(alpha = 0.7f)),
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
                                color = KbachGoldBright,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Icon(
                                imageVector = Icons.Rounded.ExpandMore,
                                contentDescription = "Select AI Model",
                                tint = KbachGoldBright,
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
                                    color = if (isSel) AngkorLogoDeep else Color.Transparent,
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
                                                color = if (isSel) KbachGoldBright else MaterialTheme.colorScheme.onSurface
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
                                                tint = KbachGoldBright,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Context indicator pill inside chat box for special subject modes
                if (uiState.selectedSubject == SubjectCategory.LITERATURE) {
                    val nextLength = when (uiState.essayLength) {
                        KhmerEssayLength.STANDARD -> KhmerEssayLength.LINES_100
                        KhmerEssayLength.LINES_100 -> KhmerEssayLength.PAGES_3
                        KhmerEssayLength.PAGES_3 -> KhmerEssayLength.PAGES_5
                        KhmerEssayLength.PAGES_5 -> KhmerEssayLength.STANDARD
                    }
                    Surface(
                        onClick = { onEssayLengthSelected(nextLength) },
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                        modifier = Modifier.testTag("essay_length_quick_toggle")
                    ) {
                        Text(
                            text = if (isKhmer) uiState.essayLength.labelKm else uiState.essayLength.labelEn,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp)
                        )
                    }
                } else if (uiState.selectedSubject == SubjectCategory.MATHEMATICS_ALGEBRA) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                    ) {
                        Text(
                            text = if (isKhmer) "ពិជគណិត • គ្មានរូប" else "Algebra • Steps",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                        )
                    }
                } else if (uiState.selectedSubject == SubjectCategory.MATHEMATICS_GEOMETRY ||
                    uiState.selectedSubject == SubjectCategory.HOME_ECONOMICS
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.75f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Architecture,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (isKhmer) "គូររូប & ផ្គុំ" else "Visual & Fusion",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                maxLines = 1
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
                    onClick = { if (hasContent && !uiState.isGenerating) onSendClick() },
                    enabled = hasContent && !uiState.isGenerating,
                    shape = CircleShape,
                    color = if (hasContent && !uiState.isGenerating) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    },
                    contentColor = if (hasContent && !uiState.isGenerating) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier
                        .size(48.dp)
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
