package com.example.ui.screens

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.TravelExplore
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.BuildConfig
import com.example.R
import com.example.data.ai.ApiKeyCheckResult
import com.example.data.ai.ApiKeySource
import com.example.data.ai.DiscoveredGeminiModel
import com.example.data.ai.GeminiApiClient
import com.example.data.ai.GeminiModelCatalog
import com.example.data.ai.GetKeyLinkCheckResult
import com.example.data.curriculum.KhmerEssayLength
import com.example.data.curriculum.LocalizedUiStrings
import com.example.data.local.AppSecurityGuard
import com.example.data.local.BrowserPlatformPreset
import com.example.data.local.McpConnectorEntity
import com.example.data.local.McpConnectorManager
import com.example.ui.theme.AppTheme
import com.example.ui.theme.AppUiTheme

enum class SettingsSidebarTab {
    API,
    UI,
    MCP
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    initialSidebarTab: SettingsSidebarTab = SettingsSidebarTab.API,
    strings: LocalizedUiStrings,
    languageCode: String,
    selectedUiTheme: AppUiTheme,
    christmasBackgroundEnabled: Boolean,
    drawingModeEnabled: Boolean,
    selectedModelId: String,
    availableLiveModels: List<DiscoveredGeminiModel>,
    isLoadingLiveModels: Boolean,
    liveModelsError: String?,
    essayLength: KhmerEssayLength,
    autoSolveOnAttach: Boolean,
    savedCustomApiKey: String,
    activeKeySource: ApiKeySource,
    keyCheckResult: ApiKeyCheckResult?,
    isCheckingKey: Boolean,
    linkCheckResult: GetKeyLinkCheckResult?,
    isCheckingLink: Boolean,
    mcpConnectors: List<McpConnectorEntity>,
    testingMcpConnectorId: Long?,
    mcpActionStatus: String?,
    mcpActionError: String?,
    onSelectUiTheme: (AppUiTheme) -> Unit,
    onToggleChristmasBackground: (Boolean) -> Unit,
    onToggleDrawingMode: (Boolean) -> Unit,
    onSelectModel: (String) -> Unit,
    onRefreshLiveModels: () -> Unit,
    onSelectEssayLength: (KhmerEssayLength) -> Unit,
    onToggleAutoSolve: (Boolean) -> Unit,
    onSaveApiKey: (String) -> Unit,
    onClearApiKey: () -> Unit,
    onVerifyCurrentKey: (String) -> Unit,
    onCheckAndGetKeyLink: () -> Unit,
    onAddBrowserMcpConnector: (BrowserPlatformPreset) -> Unit,
    onAddCustomMcpConnector: (name: String, url: String, iconKey: String, onSuccess: () -> Unit) -> Unit,
    onToggleMcpConnectorEnabled: (McpConnectorEntity) -> Unit,
    onTestMcpConnector: (McpConnectorEntity) -> Unit,
    onDeleteMcpConnector: (Long) -> Unit,
    onClearMcpNotice: () -> Unit,
    onOpenCountryLanguageSettings: () -> Unit,
    onOpenTutorial: () -> Unit,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)

    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val isKhmer = languageCode.equals("km", ignoreCase = true)

    var selectedSidebarTab by remember(initialSidebarTab) { mutableStateOf(initialSidebarTab) }
    var draftKey by remember(savedCustomApiKey) { mutableStateOf(savedCustomApiKey) }
    var showKeyPlain by remember { mutableStateOf(false) }
    var showAddMcpDialog by remember { mutableStateOf(false) }

    val securityStatus = remember(context) { AppSecurityGuard.inspectSecurityPosture(context) }

    // Protect secrets screen with FLAG_SECURE and hide Recents preview while Settings is visible
    DisposableEffect(context) {
        val activity = context as? Activity
        activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            activity?.setRecentsScreenshotEnabled(false)
        }
        onDispose {
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                activity?.setRecentsScreenshotEnabled(true)
            }
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .testTag("full_settings_screen"),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.statusBars,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AppTheme.colors.headerContainer,
                    titleContentColor = Color.White,
                    navigationIconContentColor = AppTheme.colors.headerAccent
                ),
                navigationIcon = {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("settings_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = strings.close
                        )
                    }
                },
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_khmer_logo),
                            contentDescription = strings.appTitle,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                        Column {
                            Text(
                                text = strings.settingsTitle,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${strings.appTitle} • v${BuildConfig.VERSION_NAME}",
                                style = MaterialTheme.typography.labelSmall,
                                color = AppTheme.colors.headerAccent
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .navigationBarsPadding()
        ) {
            // Left SidebarLayout Column: API | UI | MCP
            SettingsSidebarColumn(
                selectedTab = selectedSidebarTab,
                strings = strings,
                mcpCount = mcpConnectors.count { it.isEnabled },
                onSelectTab = { selectedSidebarTab = it }
            )

            VerticalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

            // Main Detail Pane for Selected Sidebar Tab
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 720.dp)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    when (selectedSidebarTab) {
                        SettingsSidebarTab.API -> {
                            ApiSidebarTabContent(
                                strings = strings,
                                isKhmer = isKhmer,
                                draftKey = draftKey,
                                showKeyPlain = showKeyPlain,
                                savedCustomApiKey = savedCustomApiKey,
                                activeKeySource = activeKeySource,
                                keyCheckResult = keyCheckResult,
                                isCheckingKey = isCheckingKey,
                                linkCheckResult = linkCheckResult,
                                isCheckingLink = isCheckingLink,
                                selectedModelId = selectedModelId,
                                availableLiveModels = availableLiveModels,
                                isLoadingLiveModels = isLoadingLiveModels,
                                liveModelsError = liveModelsError,
                                onDraftKeyChange = { draftKey = it },
                                onToggleKeyVisibility = { showKeyPlain = !showKeyPlain },
                                onPasteFromClipboard = {
                                    val rawClip = clipboard.getText()?.text.orEmpty()
                                    val sanitizedClip = GeminiApiClient.sanitizeApiKey(rawClip)
                                    if (sanitizedClip.isNotEmpty()) {
                                        draftKey = sanitizedClip
                                    }
                                },
                                onSaveApiKey = {
                                    val cleaned = GeminiApiClient.sanitizeApiKey(draftKey)
                                    draftKey = cleaned
                                    onSaveApiKey(cleaned)
                                },
                                onVerifyCurrentKey = {
                                    val cleaned = GeminiApiClient.sanitizeApiKey(draftKey)
                                    if (cleaned.isNotEmpty()) draftKey = cleaned
                                    onVerifyCurrentKey(cleaned)
                                },
                                onClearApiKey = {
                                    draftKey = ""
                                    onClearApiKey()
                                },
                                onOpenGetKeyLink = {
                                    onCheckAndGetKeyLink()
                                    val intent = Intent(
                                        Intent.ACTION_VIEW,
                                        Uri.parse(GeminiApiClient.GET_API_KEY_URL)
                                    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    runCatching { context.startActivity(intent) }
                                        .onFailure {
                                            Toast.makeText(
                                                context,
                                                "Open ${GeminiApiClient.GET_API_KEY_URL} in your browser",
                                                Toast.LENGTH_LONG
                                            ).show()
                                        }
                                },
                                onOpenTutorial = {
                                    onClose()
                                    onOpenTutorial()
                                },
                                onSelectModel = onSelectModel,
                                onRefreshLiveModels = onRefreshLiveModels
                            )
                        }

                        SettingsSidebarTab.UI -> {
                            UiSidebarTabContent(
                                strings = strings,
                                isKhmer = isKhmer,
                                selectedUiTheme = selectedUiTheme,
                                christmasBackgroundEnabled = christmasBackgroundEnabled,
                                drawingModeEnabled = drawingModeEnabled,
                                essayLength = essayLength,
                                autoSolveOnAttach = autoSolveOnAttach,
                                onSelectUiTheme = onSelectUiTheme,
                                onToggleChristmasBackground = onToggleChristmasBackground,
                                onToggleDrawingMode = onToggleDrawingMode,
                                onSelectEssayLength = onSelectEssayLength,
                                onToggleAutoSolve = onToggleAutoSolve,
                                onOpenCountryLanguageSettings = {
                                    onClose()
                                    onOpenCountryLanguageSettings()
                                }
                            )
                        }

                        SettingsSidebarTab.MCP -> {
                            McpSidebarTabContent(
                                strings = strings,
                                isKhmer = isKhmer,
                                mcpConnectors = mcpConnectors,
                                testingConnectorId = testingMcpConnectorId,
                                statusMessage = mcpActionStatus,
                                errorMessage = mcpActionError,
                                onAddConnectClick = {
                                    onClearMcpNotice()
                                    showAddMcpDialog = true
                                },
                                onToggleEnabled = onToggleMcpConnectorEnabled,
                                onTestConnector = onTestMcpConnector,
                                onOpenUrlInBrowser = { rawUrl ->
                                    val intent = Intent(
                                        Intent.ACTION_VIEW,
                                        Uri.parse(rawUrl)
                                    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    runCatching { context.startActivity(intent) }
                                        .onFailure {
                                            Toast.makeText(context, "Open $rawUrl in browser", Toast.LENGTH_SHORT).show()
                                        }
                                },
                                onDeleteConnector = onDeleteMcpConnector,
                                onDismissNotice = onClearMcpNotice
                            )
                        }
                    }

                    // Security & Version Footer
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Security,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "v${BuildConfig.VERSION_NAME} • ${securityStatus.signatureSchemeLabel}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = "Cert SHA-256: ${securityStatus.certSha256Prefix}… (${securityStatus.certAlgorithmLabel}) • KeyStore AES-256-GCM (${if (securityStatus.isKeyStoreAvailable) "Hardware" else "Active"}) • Release Guard: ${if (securityStatus.isReleaseHardened) "Verified Strict" else "Standard"}.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                }
            }
        }
    }

    if (showAddMcpDialog) {
        AddMcpConnectorDialog(
            strings = strings,
            isKhmer = isKhmer,
            existingConnectors = mcpConnectors,
            externalError = mcpActionError,
            onSelectBrowserPreset = { preset ->
                onAddBrowserMcpConnector(preset)
                showAddMcpDialog = false
            },
            onAddCustomConnector = { name, url, iconKey ->
                onAddCustomMcpConnector(name, url, iconKey) {
                    showAddMcpDialog = false
                }
            },
            onOpenBrowserUrl = { rawUrl ->
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(rawUrl))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                runCatching { context.startActivity(intent) }
            },
            onDismiss = {
                onClearMcpNotice()
                showAddMcpDialog = false
            }
        )
    }
}

@Composable
private fun SettingsSidebarColumn(
    selectedTab: SettingsSidebarTab,
    strings: LocalizedUiStrings,
    mcpCount: Int,
    onSelectTab: (SettingsSidebarTab) -> Unit
) {
    val navItems = listOf(
        Triple(SettingsSidebarTab.API, strings.settingsTabApi, Icons.Rounded.Key),
        Triple(SettingsSidebarTab.UI, strings.settingsTabUi, Icons.Rounded.Palette),
        Triple(SettingsSidebarTab.MCP, strings.settingsTabMcp, Icons.Rounded.Hub)
    )

    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
        modifier = Modifier
            .width(84.dp)
            .fillMaxHeight()
            .testTag("settings_sidebar_column")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            navItems.forEach { (tab, label, icon) ->
                val isSelected = tab == selectedTab
                Surface(
                    onClick = { onSelectTab(tab) },
                    shape = RoundedCornerShape(16.dp),
                    color = if (isSelected) AppTheme.colors.headerContainer else Color.Transparent,
                    border = if (isSelected) {
                        BorderStroke(1.25.dp, AppTheme.colors.headerAccent.copy(alpha = 0.85f))
                    } else null,
                    shadowElevation = if (isSelected) 3.dp else 0.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(68.dp)
                        .testTag("settings_sidebar_${tab.name.lowercase()}")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 4.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(contentAlignment = Alignment.TopEnd) {
                            Icon(
                                imageVector = icon,
                                contentDescription = label,
                                tint = if (isSelected) AppTheme.colors.headerAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp)
                            )
                            if (tab == SettingsSidebarTab.MCP && mcpCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(AppTheme.colors.headerAccent)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
                            ),
                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ApiSidebarTabContent(
    strings: LocalizedUiStrings,
    isKhmer: Boolean,
    draftKey: String,
    showKeyPlain: Boolean,
    savedCustomApiKey: String,
    activeKeySource: ApiKeySource,
    keyCheckResult: ApiKeyCheckResult?,
    isCheckingKey: Boolean,
    linkCheckResult: GetKeyLinkCheckResult?,
    isCheckingLink: Boolean,
    selectedModelId: String,
    availableLiveModels: List<DiscoveredGeminiModel>,
    isLoadingLiveModels: Boolean,
    liveModelsError: String?,
    onDraftKeyChange: (String) -> Unit,
    onToggleKeyVisibility: () -> Unit,
    onPasteFromClipboard: () -> Unit,
    onSaveApiKey: () -> Unit,
    onVerifyCurrentKey: () -> Unit,
    onClearApiKey: () -> Unit,
    onOpenGetKeyLink: () -> Unit,
    onOpenTutorial: () -> Unit,
    onSelectModel: (String) -> Unit,
    onRefreshLiveModels: () -> Unit
) {
    // New-style API Key Studio Header Card
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = AppTheme.colors.headerContainer,
        border = BorderStroke(1.5.dp, AppTheme.colors.headerAccent.copy(alpha = 0.8f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            AppTheme.colors.headerContainer,
                            AppTheme.colors.headerGradientMid
                        )
                    )
                )
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(AppTheme.colors.headerAccent.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Key,
                        contentDescription = null,
                        tint = AppTheme.colors.headerAccent
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isKhmer) "ស្ទូឌីយោ Gemini API Key" else "Gemini API Key Studio",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = AppTheme.colors.headerAccent
                    )
                    Text(
                        text = if (isKhmer) {
                            "រៀបចំ Key ផ្ទាល់ខ្លួនយ៉ាងឆាប់រហ័ស ឬប្រើ AI Studio Secrets"
                        } else {
                            "Modern studio setup for your personal Gemini API key or AI Studio Secret"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }

            // 3 Quick Step Pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val steps = if (isKhmer) {
                    listOf("១. Get Key", "២. បិទភ្ជាប់", "៣. រក្សាទុក & ពិនិត្យ")
                } else {
                    listOf("1. Get Key", "2. Paste Key", "3. Save & Verify")
                }
                steps.forEach { step ->
                    Surface(
                        color = Color.White.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = step,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Launch New Tutorials Popup directly from API Tab
            FilledTonalButton(
                onClick = onOpenTutorial,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("settings_open_tutorial_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoStories,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(strings.viewTutorialAgain, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }

    // API Key Input & Controls Card
    SettingsSectionCard(
        title = strings.apiKeyLabel,
        subtitle = if (isKhmer) {
            "សោត្រូវបានការពារដោយ Android KeyStore AES-256-GCM លើឧបករណ៍ផ្ទាល់"
        } else {
            "Protected locally with hardware-backed AES-256-GCM encryption"
        },
        icon = Icons.Rounded.VerifiedUser
    ) {
        val sourceLabel = when (activeKeySource) {
            ApiKeySource.IN_APP_CUSTOM -> if (isKhmer) "ប្រភពសកម្ម៖ API Key ផ្ទាល់ខ្លួន" else "Active Source: In-App API Key"
            ApiKeySource.AI_STUDIO_SECRET -> if (isKhmer) "ប្រភពសកម្ម៖ AI Studio Secrets" else "Active Source: AI Studio Secrets Panel"
            ApiKeySource.NONE -> if (isKhmer) "ស្ថានភាព៖ មិនទាន់ដាក់ API Key" else "Status: API Key Not Configured"
        }
        val sourceBg = when (activeKeySource) {
            ApiKeySource.NONE -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f)
            else -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
        }

        Surface(
            color = sourceBg,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = sourceLabel,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                modifier = Modifier.padding(12.dp)
            )
        }

        OutlinedTextField(
            value = draftKey,
            onValueChange = onDraftKeyChange,
            label = { Text(strings.apiKeyLabel) },
            placeholder = { Text(strings.apiKeyHint) },
            singleLine = true,
            visualTransformation = if (showKeyPlain) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onPasteFromClipboard) {
                        Icon(
                            imageVector = Icons.Rounded.ContentPaste,
                            contentDescription = strings.pasteKey
                        )
                    }
                    IconButton(onClick = onToggleKeyVisibility) {
                        Icon(
                            imageVector = if (showKeyPlain) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                            contentDescription = "Toggle key visibility"
                        )
                    }
                }
            },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("api_key_input")
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onSaveApiKey,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("save_api_key_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Save,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.size(6.dp))
                Text(strings.saveKey, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }

            FilledTonalButton(
                onClick = onOpenGetKeyLink,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("get_key_button")
            ) {
                if (isCheckingLink) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                } else {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.size(6.dp))
                Text(strings.getKeyShort, maxLines = 1)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onVerifyCurrentKey,
                enabled = !isCheckingKey,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("verify_api_key_button")
            ) {
                if (isCheckingKey) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                } else {
                    Icon(
                        imageVector = Icons.Rounded.VerifiedUser,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.size(6.dp))
                Text(strings.verifyKey, maxLines = 1)
            }

            if (savedCustomApiKey.isNotBlank() || draftKey.isNotBlank()) {
                OutlinedButton(
                    onClick = onClearApiKey,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("clear_api_key_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(4.dp))
                    Text(strings.clearKey, maxLines = 1)
                }
            }
        }

        linkCheckResult?.let { linkRes ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Key Setup Link: ${linkRes.statusNote}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                    )
                    Text(
                        text = "${linkRes.url} — Create key, copy, paste above, and tap ${strings.saveKey}.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        keyCheckResult?.let { res ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (res.isValid) MaterialTheme.colorScheme.secondaryContainer
                else MaterialTheme.colorScheme.errorContainer,
                border = BorderStroke(
                    1.dp,
                    if (res.isValid) MaterialTheme.colorScheme.secondary
                    else MaterialTheme.colorScheme.error.copy(alpha = 0.5f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (res.isValid) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                        contentDescription = null,
                        tint = if (res.isValid) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error
                    )
                    Text(
                        text = res.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (res.isValid) MaterialTheme.colorScheme.onSecondaryContainer
                        else MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
        }
    }

    // 5 Gemini AI Models Section inside API Tab
    val activeProfile = GeminiModelCatalog.findById(selectedModelId)
    SettingsSectionCard(
        title = strings.modelSectionTitle,
        subtitle = strings.modelSectionSubtitle,
        icon = Icons.Rounded.AutoAwesome
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            GeminiModelCatalog.models.forEachIndexed { index, model ->
                val isSelected = model.id == activeProfile.id
                val accentColor = Color(model.accentHex)
                Surface(
                    onClick = { onSelectModel(model.id) },
                    shape = RoundedCornerShape(16.dp),
                    color = if (isSelected) AppTheme.colors.headerContainer else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        width = if (isSelected) 2.dp else 1.25.dp,
                        color = if (isSelected) AppTheme.colors.headerAccent else accentColor.copy(alpha = 0.45f)
                    ),
                    tonalElevation = if (isSelected) 4.dp else 1.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("model_option_${index + 1}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isSelected) AppTheme.colors.headerAccent
                                    else accentColor.copy(alpha = 0.16f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${index + 1}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (isSelected) AppTheme.colors.headerContainer else accentColor
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = if (isKhmer) model.khmerName else model.displayName,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (isSelected) AppTheme.colors.headerAccent
                                    else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                Surface(
                                    color = if (isSelected) AppTheme.colors.headerAccent.copy(alpha = 0.2f)
                                    else accentColor.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = if (isKhmer) model.khmerBadge else model.badge,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = if (isSelected) AppTheme.colors.headerAccent else accentColor,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        maxLines = 1
                                    )
                                }
                            }
                            Text(
                                text = if (isKhmer) model.descriptionKm else model.descriptionEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isSelected) Color.White.copy(alpha = 0.88f)
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = AppTheme.colors.headerAccent
                            )
                        }
                    }
                }
            }

            // Existing Live Models from the User's Gemini API Key
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, AppTheme.colors.cardBorderTint.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (isKhmer) {
                                "ម៉ូដែល AI មានស្រាប់ពី API Key (${availableLiveModels.size})"
                            } else {
                                "Live Models on API Key (${availableLiveModels.size})"
                            },
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.weight(1f)
                        )
                        FilledTonalButton(
                            onClick = onRefreshLiveModels,
                            enabled = !isLoadingLiveModels,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("refresh_live_models_button")
                        ) {
                            if (isLoadingLiveModels) {
                                CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.size(4.dp))
                            Text(if (isKhmer) "ទាញយក" else "Sync", maxLines = 1)
                        }
                    }

                    if (!liveModelsError.isNullOrBlank()) {
                        Text(
                            text = liveModelsError,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    if (availableLiveModels.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            availableLiveModels.forEach { liveModel ->
                                val isLiveSelected = activeProfile.id == liveModel.id
                                FilterChip(
                                    selected = isLiveSelected,
                                    onClick = { onSelectModel(liveModel.id) },
                                    label = {
                                        Text(
                                            text = liveModel.id,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = if (isLiveSelected) FontWeight.Bold else FontWeight.Medium
                                            )
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = AppTheme.colors.headerContainer,
                                        selectedLabelColor = AppTheme.colors.headerAccent
                                    ),
                                    modifier = Modifier.testTag("live_model_chip_${liveModel.id}")
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UiSidebarTabContent(
    strings: LocalizedUiStrings,
    isKhmer: Boolean,
    selectedUiTheme: AppUiTheme,
    christmasBackgroundEnabled: Boolean,
    drawingModeEnabled: Boolean,
    essayLength: KhmerEssayLength,
    autoSolveOnAttach: Boolean,
    onSelectUiTheme: (AppUiTheme) -> Unit,
    onToggleChristmasBackground: (Boolean) -> Unit,
    onToggleDrawingMode: (Boolean) -> Unit,
    onSelectEssayLength: (KhmerEssayLength) -> Unit,
    onToggleAutoSolve: (Boolean) -> Unit,
    onOpenCountryLanguageSettings: () -> Unit
) {
    // Christmas Update Background Card
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = if (christmasBackgroundEnabled) AppTheme.colors.headerContainer else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.5.dp,
            if (christmasBackgroundEnabled) AppTheme.colors.headerAccent else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
        ),
        tonalElevation = 3.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_christmas_bg),
                contentDescription = strings.christmasBgTitle,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(14.dp))
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Surface(
                    color = AppTheme.colors.headerAccent.copy(alpha = 0.22f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AcUnit,
                            contentDescription = null,
                            tint = AppTheme.colors.headerAccent,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = strings.christmasBgBadge,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (christmasBackgroundEnabled) AppTheme.colors.headerAccent else MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Text(
                    text = strings.christmasBgTitle,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (christmasBackgroundEnabled) Color.White else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = strings.christmasBgSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (christmasBackgroundEnabled) Color.White.copy(alpha = 0.85f)
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(
                checked = christmasBackgroundEnabled,
                onCheckedChange = onToggleChristmasBackground,
                modifier = Modifier.testTag("christmas_bg_switch")
            )
        }
    }

    // 5 Whole-App UI Interfaces
    SettingsSectionCard(
        title = strings.uiThemeSectionTitle,
        subtitle = strings.uiThemeSectionSubtitle,
        icon = Icons.Rounded.Palette
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            AppUiTheme.entries.forEachIndexed { idx, themeOption ->
                val isThemeSelected = themeOption == selectedUiTheme
                val swatchHeader = Color(themeOption.previewHeaderHex)
                val swatchAccent = Color(themeOption.previewAccentHex)
                val swatchSurface = Color(themeOption.previewSurfaceHex)

                Surface(
                    onClick = { onSelectUiTheme(themeOption) },
                    shape = RoundedCornerShape(16.dp),
                    color = if (isThemeSelected) swatchHeader else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        width = if (isThemeSelected) 2.dp else 1.25.dp,
                        color = if (isThemeSelected) swatchAccent else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                    ),
                    tonalElevation = if (isThemeSelected) 4.dp else 1.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ui_theme_option_${idx + 1}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = swatchSurface,
                            border = BorderStroke(1.25.dp, swatchAccent.copy(alpha = 0.8f)),
                            modifier = Modifier.size(width = 48.dp, height = 42.dp)
                        ) {
                            Column(modifier = Modifier.fillMaxSize()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(14.dp)
                                        .background(swatchHeader)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.CenterEnd)
                                            .padding(end = 5.dp)
                                            .size(7.dp)
                                            .clip(CircleShape)
                                            .background(swatchAccent)
                                    )
                                }
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(4.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(0.75f)
                                            .height(4.dp)
                                            .clip(RoundedCornerShape(3.dp))
                                            .background(swatchHeader.copy(alpha = 0.65f))
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(0.5f)
                                            .height(4.dp)
                                            .clip(RoundedCornerShape(3.dp))
                                            .background(swatchAccent)
                                    )
                                }
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = if (isKhmer) themeOption.titleKm else themeOption.titleEn,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (isThemeSelected) swatchAccent else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isKhmer) themeOption.descriptionKm else themeOption.descriptionEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isThemeSelected) Color.White.copy(alpha = 0.88f)
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (isThemeSelected) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = swatchAccent
                            )
                        }
                    }
                }
            }
        }
    }

    // Solver Display & Preferences
    SettingsSectionCard(
        title = strings.essayLengthTitle,
        subtitle = if (isKhmer) {
            "លំនាំដើម «ស្វ័យប្រវត្តិ»៖ សរសេរតែងសេចក្តីពេញលេញតាមចំនួនបន្ទាត់ ឬទំព័រដែលអ្នកស្នើសុំ"
        } else {
            "Auto matches exact requested lines/pages without summarizing or cutting short"
        },
        icon = Icons.Rounded.Bolt
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            KhmerEssayLength.entries.forEach { option ->
                val selected = option == essayLength
                FilterChip(
                    selected = selected,
                    onClick = { onSelectEssayLength(option) },
                    label = {
                        Text(if (isKhmer) option.labelKm else option.labelEn)
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                )
            }
        }

        Surface(
            color = if (drawingModeEnabled) {
                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
            },
            border = BorderStroke(
                1.dp,
                if (drawingModeEnabled) MaterialTheme.colorScheme.secondary.copy(alpha = 0.65f)
                else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Brush,
                    contentDescription = null,
                    tint = if (drawingModeEnabled) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.drawingModeTitle,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                    )
                    Text(
                        text = strings.drawingModeSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = drawingModeEnabled,
                    onCheckedChange = onToggleDrawingMode,
                    modifier = Modifier.testTag("drawing_mode_switch")
                )
            }
        }

        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = strings.autoSolveLabel,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f)
                )
                Switch(
                    checked = autoSolveOnAttach,
                    onCheckedChange = onToggleAutoSolve
                )
            }
        }

        OutlinedButton(
            onClick = onOpenCountryLanguageSettings,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Public,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.size(8.dp))
            Text(strings.countryAndLanguageTitle)
        }
    }
}

@Composable
private fun McpSidebarTabContent(
    strings: LocalizedUiStrings,
    isKhmer: Boolean,
    mcpConnectors: List<McpConnectorEntity>,
    testingConnectorId: Long?,
    statusMessage: String?,
    errorMessage: String?,
    onAddConnectClick: () -> Unit,
    onToggleEnabled: (McpConnectorEntity) -> Unit,
    onTestConnector: (McpConnectorEntity) -> Unit,
    onOpenUrlInBrowser: (String) -> Unit,
    onDeleteConnector: (Long) -> Unit,
    onDismissNotice: () -> Unit
) {
    // Header Card with '+' Add Connect button
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = AppTheme.colors.headerContainer,
        border = BorderStroke(1.5.dp, AppTheme.colors.headerAccent.copy(alpha = 0.8f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            AppTheme.colors.headerContainer,
                            AppTheme.colors.headerGradientMid
                        )
                    )
                )
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(AppTheme.colors.headerAccent.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Hub,
                        contentDescription = null,
                        tint = AppTheme.colors.headerAccent
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.mcpSectionTitle,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = AppTheme.colors.headerAccent
                    )
                    Text(
                        text = strings.mcpSectionSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }

            Button(
                onClick = onAddConnectClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AppTheme.colors.headerAccent,
                    contentColor = AppTheme.colors.headerContainer
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("mcp_add_connect_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = strings.mcpAddConnectButton,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.size(6.dp))
                Text(
                    text = "+ ${strings.mcpAddConnectButton}",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }

    statusMessage?.let { msg ->
        Surface(
            color = MaterialTheme.colorScheme.secondaryContainer,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = msg,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onDismissNotice, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Rounded.Close, contentDescription = strings.close, modifier = Modifier.size(16.dp))
                }
            }
        }
    }

    errorMessage?.let { err ->
        Surface(
            color = MaterialTheme.colorScheme.errorContainer,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = err,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onDismissNotice, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Rounded.Close, contentDescription = strings.close, modifier = Modifier.size(16.dp))
                }
            }
        }
    }

    if (mcpConnectors.isEmpty()) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Rounded.Hub,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(36.dp)
                )
                Text(
                    text = strings.mcpEmptyState,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            mcpConnectors.forEach { connector ->
                val isTesting = testingConnectorId == connector.id
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        1.25.dp,
                        if (connector.isEnabled) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                        else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                    ),
                    tonalElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("mcp_connector_card_${connector.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (connector.isEnabled) MaterialTheme.colorScheme.primaryContainer
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = resolveMcpVectorIcon(connector.iconKey),
                                    contentDescription = connector.name,
                                    tint = if (connector.isEnabled) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = connector.name,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Surface(
                                        color = if (connector.isBrowserConnector) {
                                            MaterialTheme.colorScheme.secondaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.tertiaryContainer
                                        },
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = if (connector.isBrowserConnector) {
                                                if (isKhmer) "Browser" else "Browser"
                                            } else {
                                                "MCP"
                                            },
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = connector.url,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                connector.lastStatusNote?.takeIf { it.isNotBlank() }?.let { note ->
                                    Text(
                                        text = note,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Switch(
                                checked = connector.isEnabled,
                                onCheckedChange = { onToggleEnabled(connector) }
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FilledTonalButton(
                                onClick = { onTestConnector(connector) },
                                enabled = !isTesting,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                                    .testTag("mcp_test_${connector.id}")
                            ) {
                                if (isTesting) {
                                    CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                                } else {
                                    Icon(Icons.Rounded.VerifiedUser, contentDescription = null, modifier = Modifier.size(16.dp))
                                }
                                Spacer(modifier = Modifier.size(5.dp))
                                Text(strings.mcpTestConnectionButton, maxLines = 1)
                            }

                            OutlinedButton(
                                onClick = { onOpenUrlInBrowser(connector.url) },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                                    .testTag("mcp_open_${connector.id}")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.size(5.dp))
                                Text(strings.mcpOpenBrowserButton, maxLines = 1)
                            }

                            IconButton(
                                onClick = { onDeleteConnector(connector.id) },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("mcp_delete_${connector.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = strings.delete,
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddMcpConnectorDialog(
    strings: LocalizedUiStrings,
    isKhmer: Boolean,
    existingConnectors: List<McpConnectorEntity>,
    externalError: String?,
    onSelectBrowserPreset: (BrowserPlatformPreset) -> Unit,
    onAddCustomConnector: (name: String, url: String, iconKey: String) -> Unit,
    onOpenBrowserUrl: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var modeTab by remember { mutableIntStateOf(0) } // 0 = Browser Connector, 1 = Custom Connector
    var customName by remember { mutableStateOf("") }
    var customUrl by remember { mutableStateOf("") }
    var selectedIconKey by remember { mutableStateOf(McpConnectorManager.customIconOptions.first().key) }
    var localError by remember { mutableStateOf<String?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.5.dp, AppTheme.colors.headerAccent.copy(alpha = 0.8f)),
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .widthIn(max = 560.dp)
                .testTag("add_mcp_connector_dialog")
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Dialog Header
                Surface(
                    color = AppTheme.colors.headerContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Hub,
                                contentDescription = null,
                                tint = AppTheme.colors.headerAccent
                            )
                            Text(
                                text = strings.mcpDialogTitle,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = strings.close,
                                tint = Color.White
                            )
                        }
                    }
                }

                // Mode Switcher Pills: Browser Connector | Custom Connector
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        onClick = {
                            modeTab = 0
                            localError = null
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = if (modeTab == 0) AppTheme.colors.headerContainer else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(
                            1.dp,
                            if (modeTab == 0) AppTheme.colors.headerAccent else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("mcp_tab_browser")
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                            Text(
                                text = strings.mcpBrowserTab,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = if (modeTab == 0) AppTheme.colors.headerAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Surface(
                        onClick = {
                            modeTab = 1
                            localError = null
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = if (modeTab == 1) AppTheme.colors.headerContainer else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(
                            1.dp,
                            if (modeTab == 1) AppTheme.colors.headerAccent else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("mcp_tab_custom")
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                            Text(
                                text = strings.mcpCustomTab,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = if (modeTab == 1) AppTheme.colors.headerAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.18f))

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (modeTab == 0) {
                        // Browser Connector Presets (Claude, ChatGPT, Perplexity, Gemini Web, WolframAlpha, GitHub)
                        Text(
                            text = strings.mcpBrowserHint,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        McpConnectorManager.browserPlatformPresets.forEach { preset ->
                            val alreadyAdded = existingConnectors.any {
                                it.url.equals(preset.url, ignoreCase = true) || it.name.equals(preset.name, ignoreCase = true)
                            }
                            val accentColor = Color(preset.accentHex)

                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.38f),
                                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("mcp_browser_preset_${preset.id}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(accentColor.copy(alpha = 0.16f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = resolveMcpVectorIcon(preset.iconKey),
                                                contentDescription = preset.name,
                                                tint = accentColor
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = preset.name,
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                            )
                                            Text(
                                                text = if (isKhmer) preset.descriptionKm else preset.descriptionEn,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Button(
                                            onClick = { onSelectBrowserPreset(preset) },
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(44.dp)
                                                .testTag("mcp_connect_preset_${preset.id}")
                                        ) {
                                            Text(
                                                text = if (alreadyAdded) strings.mcpAlreadyAddedLabel else strings.mcpConnectButton,
                                                maxLines = 1
                                            )
                                        }
                                        OutlinedButton(
                                            onClick = { onOpenBrowserUrl(preset.url) },
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.height(44.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                                contentDescription = strings.mcpOpenBrowserButton,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        // Custom Connector: Icon Picker + Custom Name + Server MCP URL + Add button
                        Text(
                            text = strings.mcpCustomIconLabel,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            McpConnectorManager.customIconOptions.forEach { option ->
                                val isIconSelected = option.key == selectedIconKey
                                Surface(
                                    onClick = { selectedIconKey = option.key },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isIconSelected) AppTheme.colors.headerContainer
                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    border = BorderStroke(
                                        1.5.dp,
                                        if (isIconSelected) AppTheme.colors.headerAccent
                                        else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                                    ),
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("mcp_icon_opt_${option.key}")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = resolveMcpVectorIcon(option.key),
                                            contentDescription = if (isKhmer) option.labelKm else option.labelEn,
                                            tint = if (isIconSelected) AppTheme.colors.headerAccent
                                            else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                            }
                        }

                        OutlinedTextField(
                            value = customName,
                            onValueChange = {
                                customName = it
                                localError = null
                            },
                            label = { Text(strings.mcpCustomNameLabel) },
                            placeholder = { Text(strings.mcpCustomNameHint) },
                            leadingIcon = {
                                Icon(
                                    imageVector = resolveMcpVectorIcon(selectedIconKey),
                                    contentDescription = null
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("mcp_custom_name_input")
                        )

                        OutlinedTextField(
                            value = customUrl,
                            onValueChange = {
                                customUrl = it
                                localError = null
                            },
                            label = { Text(strings.mcpCustomUrlLabel) },
                            placeholder = { Text(strings.mcpCustomUrlHint) },
                            leadingIcon = {
                                Icon(Icons.Rounded.Link, contentDescription = null)
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("mcp_custom_url_input")
                        )

                        val shownError = localError ?: externalError
                        if (!shownError.isNullOrBlank()) {
                            Surface(
                                color = MaterialTheme.colorScheme.errorContainer,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = shownError,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TextButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Text(strings.cancelEditLabel)
                            }
                            Button(
                                onClick = {
                                    val nameRes = McpConnectorManager.validateConnectorName(customName)
                                    if (nameRes.isFailure) {
                                        localError = nameRes.exceptionOrNull()?.localizedMessage
                                        return@Button
                                    }
                                    val urlRes = McpConnectorManager.validateMcpUrl(customUrl)
                                    if (urlRes.isFailure) {
                                        localError = urlRes.exceptionOrNull()?.localizedMessage
                                        return@Button
                                    }
                                    onAddCustomConnector(
                                        nameRes.getOrThrow(),
                                        urlRes.getOrThrow(),
                                        selectedIconKey
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("mcp_custom_add_button")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.size(6.dp))
                                Text(strings.mcpAddButton)
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun resolveMcpVectorIcon(iconKey: String): ImageVector {
    return when (iconKey.lowercase()) {
        "claude" -> Icons.Rounded.AutoAwesome
        "chatgpt" -> Icons.Rounded.SmartToy
        "perplexity" -> Icons.Rounded.TravelExplore
        "gemini" -> Icons.Rounded.AutoAwesome
        "github" -> Icons.Rounded.Code
        "science" -> Icons.Rounded.Science
        "cloud" -> Icons.Rounded.CloudQueue
        "terminal" -> Icons.Rounded.Terminal
        "smart_toy" -> Icons.Rounded.SmartToy
        "auto_awesome" -> Icons.Rounded.AutoAwesome
        "build" -> Icons.Rounded.Build
        "bolt" -> Icons.Rounded.Bolt
        "extension" -> Icons.Rounded.Extension
        "language" -> Icons.Rounded.Language
        "storage" -> Icons.Rounded.Storage
        "link" -> Icons.Rounded.Link
        else -> Icons.Rounded.Hub
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            content()
        }
    }
}
