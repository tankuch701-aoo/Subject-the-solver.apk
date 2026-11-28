package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddComment
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import com.example.data.curriculum.CurriculumCatalog
import com.example.data.curriculum.SlashCommandHelper
import com.example.data.curriculum.SubjectCategory
import com.example.data.local.ChatMessageEntity
import com.example.data.local.ChatSessionEntity
import com.example.ui.SolverUiState
import com.example.ui.components.AssistantMessageBubble
import com.example.ui.components.CountryCurriculumSheet
import com.example.ui.components.HistorySheet
import com.example.ui.components.PlusAttachmentSheet
import androidx.compose.material.icons.rounded.Settings
import com.example.ui.components.SettingsSheet
import com.example.ui.components.SlashCommandPluginMenu
import com.example.ui.components.ThailandBlockedNoticeCard
import com.example.ui.components.UserMessageBubble
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SolverScreen(
    uiState: SolverUiState,
    messages: List<ChatMessageEntity>,
    sessions: List<ChatSessionEntity>,
    onInputChanged: (String) -> Unit,
    onSendMessage: () -> Unit,
    onQuickPromptClick: (String) -> Unit,
    onSubjectSelected: (SubjectCategory) -> Unit,
    onCountrySelected: (com.example.data.curriculum.CountryCurriculum) -> Unit,
    onCustomCountrySelected: (String) -> Unit,
    onLanguageSelected: (String) -> Unit,
    onGradeSelected: (com.example.data.curriculum.GradeLevel) -> Unit,
    onToggleAutoSolve: (Boolean) -> Unit,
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
    onCheckGetKeyLink: () -> Unit
) {
    val strings = uiState.strings
    val listState = rememberLazyListState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboardManager.current

    var showPlusMenuSheet by remember { mutableStateOf(false) }
    var showCountrySheet by remember { mutableStateOf(false) }
    var countrySheetInitialTab by remember { mutableIntStateOf(0) }
    var showHistorySheet by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var previewImagePath by remember { mutableStateOf<String?>(null) }
    var dismissedSlashForText by remember { mutableStateOf<String?>(null) }

    val isKhmerSlashContext = uiState.country.countryCode.equals("KH", ignoreCase = true) ||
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

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.statusBars,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                ),
                title = {
                    Column {
                        Text(
                            text = strings.appTitle,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val countryLabel = uiState.customCountryName?.takeIf { it.isNotBlank() }
                            ?: "${uiState.country.flagEmoji} ${uiState.country.nameEn}"
                        val langCodeUpper = uiState.languageCode.uppercase()
                        Text(
                            text = "$countryLabel • ${uiState.country.examSystem} • $langCodeUpper",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            countrySheetInitialTab = 0
                            showCountrySheet = true
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("country_selector_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Public,
                            contentDescription = strings.countryAndLanguageTitle,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(
                        onClick = {
                            countrySheetInitialTab = 1
                            showCountrySheet = true
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("language_selector_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Translate,
                            contentDescription = strings.searchLanguageHint,
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                    IconButton(
                        onClick = { showHistorySheet = true },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("history_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = strings.historyTitle
                        )
                    }
                    IconButton(
                        onClick = { showSettingsSheet = true },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = strings.settingsTitle
                        )
                    }
                    if (messages.isNotEmpty()) {
                        IconButton(
                            onClick = onNewChat,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("new_chat_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AddComment,
                                contentDescription = strings.newChat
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
                // Subject Priority Strip sorted by active country curriculum importance
                SubjectPriorityStrip(
                    sortedSubjects = uiState.sortedSubjects,
                    selectedSubject = uiState.selectedSubject,
                    prioritizedRanks = uiState.country.prioritizedSubjects.associate { it.subject to it.priorityRank },
                    subjectNames = strings.subjectNames,
                    onSelectSubject = onSubjectSelected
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
                        onClick = { showSettingsSheet = true },
                        color = MaterialTheme.colorScheme.tertiaryContainer,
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
                                tint = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            Text(
                                text = strings.missingApiKeyNotice,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }
                }

                // Main Content Area: Welcome State or Active Chat Thread
                Box(modifier = Modifier.weight(1f)) {
                    if (messages.isEmpty() && !uiState.isGenerating) {
                        WelcomeCurriculumDashboard(
                            uiState = uiState,
                            onOpenCurriculumSheet = {
                                countrySheetInitialTab = 2
                                showCountrySheet = true
                            },
                            onSamplePromptClick = onQuickPromptClick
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
                        isKhmer = isKhmerSlashContext,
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

                // Bottom Chat Input Bar with "+" Menu Button & "/" Plugin Trigger
                ChatInputBar(
                    uiState = uiState,
                    isSlashMenuVisible = showSlashMenu,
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

    if (showHistorySheet) {
        HistorySheet(
            sessions = sessions,
            activeSessionId = uiState.activeSessionId,
            strings = strings,
            onSelectSession = onOpenSession,
            onDeleteSession = onDeleteSession,
            onNewChat = onNewChat,
            onDismiss = { showHistorySheet = false }
        )
    }

    if (showSettingsSheet) {
        SettingsSheet(
            strings = strings,
            savedCustomApiKey = uiState.customGeminiApiKey,
            activeKeySource = uiState.activeKeySource,
            keyCheckResult = uiState.keyCheckResult,
            isCheckingKey = uiState.isCheckingKey,
            linkCheckResult = uiState.linkCheckResult,
            isCheckingLink = uiState.isCheckingLink,
            onSaveApiKey = onSaveApiKey,
            onClearApiKey = onClearApiKey,
            onVerifyCurrentKey = onVerifyApiKey,
            onCheckAndGetKeyLink = onCheckGetKeyLink,
            onDismiss = { showSettingsSheet = false }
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
private fun SubjectPriorityStrip(
    sortedSubjects: List<SubjectCategory>,
    selectedSubject: SubjectCategory,
    prioritizedRanks: Map<SubjectCategory, Int>,
    subjectNames: Map<SubjectCategory, String>,
    onSelectSubject: (SubjectCategory) -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            sortedSubjects.forEach { subject ->
                val isSelected = subject == selectedSubject
                val rank = prioritizedRanks[subject]
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelectSubject(subject) },
                    leadingIcon = if (rank != null && rank <= 3) {
                        {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp),
                                tint = if (isSelected) MaterialTheme.colorScheme.onSecondaryContainer
                                else MaterialTheme.colorScheme.tertiary
                            )
                        }
                    } else null,
                    label = {
                        Text(
                            text = subjectNames[subject] ?: subject.name,
                            style = MaterialTheme.typography.labelMedium
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                )
            }
        }
    }
}

@Composable
private fun WelcomeCurriculumDashboard(
    uiState: SolverUiState,
    onOpenCurriculumSheet: () -> Unit,
    onSamplePromptClick: (String) -> Unit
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
                                        Color(0xCC0D1B33)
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
                            color = Color.White
                        )
                        Text(
                            text = "${country.authorityName} • ${country.examSystem}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.88f)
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
                                    .background(MaterialTheme.colorScheme.tertiaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${priority.priorityRank}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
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
                onClick = { onSamplePromptClick(prompt) },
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
    isSlashMenuVisible: Boolean,
    onInputChanged: (String) -> Unit,
    onSlashButtonClick: () -> Unit,
    onPlusClick: () -> Unit,
    onClearAttachment: () -> Unit,
    onSendClick: () -> Unit,
    onDismissError: () -> Unit
) {
    val strings = uiState.strings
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

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Plus "+" Button opening Camera / Photo / File menu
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
