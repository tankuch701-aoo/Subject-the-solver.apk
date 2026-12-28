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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.VpnKey
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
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
import com.example.data.local.ApiKeyProfileMode
import com.example.data.local.AppSecurityGuard
import com.example.data.local.BrowserPlatformPreset
import com.example.data.local.McpConnectorEntity
import com.example.ui.theme.AppTheme
import com.example.ui.theme.AppUiTheme
import com.example.ui.theme.luminousGlow

enum class SettingsSidebarTab {
    API,
    UI,
    MCP,
    TOKEN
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
    showOnlyFreeModels: Boolean,
    essayLength: KhmerEssayLength,
    autoSolveOnAttach: Boolean,
    apiKeyMode: ApiKeyProfileMode,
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
    pendingCustomMcpLogoPath: String?,
    generatedAccessToken: String,
    oauthTokenVerified: Boolean,
    tokenActionNotice: String?,
    tokenActionError: String?,
    onSelectUiTheme: (AppUiTheme) -> Unit,
    onToggleChristmasBackground: (Boolean) -> Unit,
    onToggleDrawingMode: (Boolean) -> Unit,
    onSelectModel: (String) -> Unit,
    onToggleFreeModelsFilter: (Boolean) -> Unit,
    onRefreshLiveModels: () -> Unit,
    onSelectEssayLength: (KhmerEssayLength) -> Unit,
    onToggleAutoSolve: (Boolean) -> Unit,
    onSelectApiKeyMode: (ApiKeyProfileMode) -> Unit,
    onSaveApiKey: (String) -> Unit,
    onClearApiKey: () -> Unit,
    onVerifyCurrentKey: (String) -> Unit,
    onCheckAndGetKeyLink: () -> Unit,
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
    onGenerateToken: () -> Unit,
    onVerifyToken: (String) -> Boolean,
    onClearTokenNotice: () -> Unit,
    onOpenCountryLanguageSettings: () -> Unit,
    onOpenTutorial: () -> Unit,
    onCheckForUpdates: () -> Unit = {},
    onOpenUpdateWebsite: () -> Unit = {},
    isCheckingUpdate: Boolean = false,
    updateStatusMessage: String? = null,
    updateErrorMessage: String? = null,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)

    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val isKhmer = languageCode.equals("km", ignoreCase = true)

    var selectedSidebarTab by remember(initialSidebarTab) { mutableStateOf(initialSidebarTab) }
    var draftKey by remember(savedCustomApiKey, apiKeyMode) { mutableStateOf(savedCustomApiKey) }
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
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_khmer_logo),
                            contentDescription = strings.appTitle,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                        Column {
                            Text(
                                text = strings.settingsTitle,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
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
            // Compact Left SidebarLayout Column: API | UI | MCP | Token
            SettingsSidebarColumn(
                selectedTab = selectedSidebarTab,
                strings = strings,
                mcpCount = mcpConnectors.count { it.isEnabled },
                oauthVerified = oauthTokenVerified,
                onSelectTab = { selectedSidebarTab = it }
            )

            VerticalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 680.dp)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    when (selectedSidebarTab) {
                        SettingsSidebarTab.API -> {
                            ApiSidebarTabContent(
                                strings = strings,
                                isKhmer = isKhmer,
                                apiKeyMode = apiKeyMode,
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
                                showOnlyFreeModels = showOnlyFreeModels,
                                onSelectApiKeyMode = onSelectApiKeyMode,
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
                                onToggleFreeModelsFilter = onToggleFreeModelsFilter,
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
                                },
                                isCheckingUpdate = isCheckingUpdate,
                                updateStatusMessage = updateStatusMessage,
                                updateErrorMessage = updateErrorMessage,
                                onCheckForUpdates = onCheckForUpdates,
                                onOpenUpdateWebsite = onOpenUpdateWebsite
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

                        SettingsSidebarTab.TOKEN -> {
                            TokenSidebarTabContent(
                                strings = strings,
                                isKhmer = isKhmer,
                                generatedToken = generatedAccessToken,
                                oauthVerified = oauthTokenVerified,
                                noticeMessage = tokenActionNotice,
                                errorMessage = tokenActionError,
                                onGenerateToken = onGenerateToken,
                                onVerifyToken = onVerifyToken,
                                onDismissNotice = onClearTokenNotice
                            )
                        }
                    }

                    // Compact Security & Version Footer
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Security,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(18.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "v${BuildConfig.VERSION_NAME} • ${securityStatus.signatureSchemeLabel}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = "SHA-256: ${securityStatus.certSha256Prefix}… • AES-256-GCM (${if (securityStatus.isKeyStoreAvailable) "HW" else "Active"})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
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
            pendingCustomLogoPath = pendingCustomMcpLogoPath,
            generatedAccessToken = generatedAccessToken,
            onPickCustomLogo = onPickMcpCustomLogo,
            onClearCustomLogo = onClearPendingMcpLogo,
            onSelectBrowserPreset = { preset ->
                onAddBrowserMcpConnector(preset)
                showAddMcpDialog = false
            },
            onAddCustomConnector = { name, mcpUrl, serverUrl, logoPath, useOAuth, oauthToken, iconKey ->
                onAddCustomMcpConnector(name, mcpUrl, serverUrl, logoPath, useOAuth, oauthToken, iconKey) {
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
                onClearPendingMcpLogo()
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
    oauthVerified: Boolean,
    onSelectTab: (SettingsSidebarTab) -> Unit
) {
    val navItems = listOf(
        Triple(SettingsSidebarTab.API, strings.settingsTabApi, Icons.Rounded.Key),
        Triple(SettingsSidebarTab.UI, strings.settingsTabUi, Icons.Rounded.Palette),
        Triple(SettingsSidebarTab.MCP, strings.settingsTabMcp, Icons.Rounded.Hub),
        Triple(SettingsSidebarTab.TOKEN, strings.settingsTabToken, Icons.Rounded.VpnKey)
    )

    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        modifier = Modifier
            .width(68.dp)
            .fillMaxHeight()
            .testTag("settings_sidebar_column")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            navItems.forEach { (tab, label, icon) ->
                val isSelected = tab == selectedTab
                Surface(
                    onClick = { onSelectTab(tab) },
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) AppTheme.colors.headerContainer else Color.Transparent,
                    border = if (isSelected) {
                        BorderStroke(1.25.dp, AppTheme.colors.headerAccent.copy(alpha = 0.85f))
                    } else null,
                    shadowElevation = if (isSelected) 2.dp else 0.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("settings_sidebar_${tab.name.lowercase()}")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 2.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(contentAlignment = Alignment.TopEnd) {
                            Icon(
                                imageVector = icon,
                                contentDescription = label,
                                tint = if (isSelected) AppTheme.colors.headerAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(19.dp)
                            )
                            if ((tab == SettingsSidebarTab.MCP && mcpCount > 0) ||
                                (tab == SettingsSidebarTab.TOKEN && oauthVerified)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(AppTheme.colors.headerAccent)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(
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
    apiKeyMode: ApiKeyProfileMode,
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
    showOnlyFreeModels: Boolean,
    onSelectApiKeyMode: (ApiKeyProfileMode) -> Unit,
    onDraftKeyChange: (String) -> Unit,
    onToggleKeyVisibility: () -> Unit,
    onPasteFromClipboard: () -> Unit,
    onSaveApiKey: () -> Unit,
    onVerifyCurrentKey: () -> Unit,
    onClearApiKey: () -> Unit,
    onOpenGetKeyLink: () -> Unit,
    onOpenTutorial: () -> Unit,
    onSelectModel: (String) -> Unit,
    onToggleFreeModelsFilter: (Boolean) -> Unit,
    onRefreshLiveModels: () -> Unit
) {
    var showModeDropdown by remember { mutableStateOf(false) }

    // Compact Studio Banner
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = AppTheme.colors.headerContainer,
        border = BorderStroke(1.25.dp, AppTheme.colors.headerAccent.copy(alpha = 0.78f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(AppTheme.colors.headerContainer, AppTheme.colors.headerGradientMid)
                    )
                )
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(AppTheme.colors.headerAccent.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Key,
                        contentDescription = null,
                        tint = AppTheme.colors.headerAccent,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isKhmer) "ស្ទូឌីយោ API Key & Models" else "API Key & Free Model Studio",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = AppTheme.colors.headerAccent
                    )
                    Text(
                        text = if (isKhmer) "ជ្រើស Normal Gemini ឬ Custom API Key ដើម្បីស្វែងរកម៉ូដែល Free"
                        else "Switch Normal Gemini or Custom API Key to discover existing & free models",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }

            FilledTonalButton(
                onClick = onOpenTutorial,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("settings_open_tutorial_button")
            ) {
                Icon(Icons.Rounded.AutoStories, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.size(6.dp))
                Text(strings.viewTutorialAgain, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }

    // API Key Dropdown + Input Card
    SettingsSectionCard(
        title = strings.apiKeyModeLabel,
        subtitle = if (isKhmer) "អ៊ិនគ្រីបដោយ AES-256-GCM" else "Hardware AES-256-GCM Protected",
        icon = Icons.Rounded.VerifiedUser
    ) {
        // Dropdown Selector: Normal Gemini API Key vs Custom API Key
        Box(modifier = Modifier.fillMaxWidth()) {
            Surface(
                onClick = { showModeDropdown = true },
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("api_key_mode_dropdown")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (apiKeyMode == ApiKeyProfileMode.CUSTOM_API_KEY) {
                            strings.apiKeyModeCustomKey
                        } else {
                            strings.apiKeyModeNormalGemini
                        },
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(Icons.Rounded.ArrowDropDown, contentDescription = strings.apiKeyModeLabel)
                }
            }

            DropdownMenu(
                expanded = showModeDropdown,
                onDismissRequest = { showModeDropdown = false }
            ) {
                DropdownMenuItem(
                    text = { Text(strings.apiKeyModeNormalGemini) },
                    onClick = {
                        showModeDropdown = false
                        onSelectApiKeyMode(ApiKeyProfileMode.NORMAL_GEMINI)
                    },
                    modifier = Modifier.testTag("api_key_mode_opt_normal")
                )
                DropdownMenuItem(
                    text = { Text(strings.apiKeyModeCustomKey) },
                    onClick = {
                        showModeDropdown = false
                        onSelectApiKeyMode(ApiKeyProfileMode.CUSTOM_API_KEY)
                    },
                    modifier = Modifier.testTag("api_key_mode_opt_custom")
                )
            }
        }

        val activeFieldLabel = if (apiKeyMode == ApiKeyProfileMode.CUSTOM_API_KEY) {
            strings.customApiKeyLabel
        } else {
            strings.apiKeyLabel
        }

        val sourceLabel = when (activeKeySource) {
            ApiKeySource.IN_APP_CUSTOM -> if (apiKeyMode == ApiKeyProfileMode.CUSTOM_API_KEY) {
                "Active: Custom API Key"
            } else {
                "Active: Normal Gemini API Key"
            }
            ApiKeySource.AI_STUDIO_SECRET -> "Active: AI Studio Secret"
            ApiKeySource.NONE -> if (isKhmer) "មិនទាន់ដាក់ API Key" else "API Key Not Configured"
        }

        Surface(
            color = if (activeKeySource == ApiKeySource.NONE) {
                MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f)
            } else {
                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
            },
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = sourceLabel,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
            )
        }

        OutlinedTextField(
            value = draftKey,
            onValueChange = onDraftKeyChange,
            label = { Text(activeFieldLabel) },
            placeholder = { Text(strings.apiKeyHint) },
            singleLine = true,
            visualTransformation = if (showKeyPlain) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onPasteFromClipboard) {
                        Icon(Icons.Rounded.ContentPaste, contentDescription = strings.pasteKey)
                    }
                    IconButton(onClick = onToggleKeyVisibility) {
                        Icon(
                            imageVector = if (showKeyPlain) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                            contentDescription = "Toggle key visibility"
                        )
                    }
                }
            },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("api_key_input")
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Button(
                onClick = onSaveApiKey,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("save_api_key_button")
            ) {
                Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.size(4.dp))
                Text(strings.saveKey, maxLines = 1)
            }

            FilledTonalButton(
                onClick = onOpenGetKeyLink,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("get_key_button")
            ) {
                if (isCheckingLink) {
                    CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                } else {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                }
                Spacer(modifier = Modifier.size(4.dp))
                Text(strings.getKeyShort, maxLines = 1)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            OutlinedButton(
                onClick = onVerifyCurrentKey,
                enabled = !isCheckingKey,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("verify_api_key_button")
            ) {
                if (isCheckingKey) {
                    CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                } else {
                    Icon(Icons.Rounded.VerifiedUser, contentDescription = null, modifier = Modifier.size(16.dp))
                }
                Spacer(modifier = Modifier.size(4.dp))
                Text(strings.verifyKey, maxLines = 1)
            }

            if (savedCustomApiKey.isNotBlank() || draftKey.isNotBlank()) {
                OutlinedButton(
                    onClick = onClearApiKey,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("clear_api_key_button")
                ) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.size(4.dp))
                    Text(strings.clearKey, maxLines = 1)
                }
            }
        }

        linkCheckResult?.let { linkRes ->
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "${linkRes.statusNote} (${linkRes.url})",
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(8.dp)
                )
            }
        }

        keyCheckResult?.let { res ->
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (res.isValid) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.errorContainer,
                border = BorderStroke(
                    1.dp,
                    if (res.isValid) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error.copy(alpha = 0.5f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (res.isValid) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                        contentDescription = null,
                        tint = if (res.isValid) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = res.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (res.isValid) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
        }
    }

    // AI Models & Free Models Discovery Card
    val activeProfile = GeminiModelCatalog.findById(selectedModelId)
    val displayedLiveModels = remember(availableLiveModels, showOnlyFreeModels) {
        if (showOnlyFreeModels) availableLiveModels.filter { it.isFreeTierFriendly } else availableLiveModels
    }
    val displayedCatalogModels = remember(showOnlyFreeModels) {
        if (showOnlyFreeModels) GeminiModelCatalog.models.filter { GeminiModelCatalog.isFreeTierModel(it.apiModelId) }
        else GeminiModelCatalog.models
    }

    SettingsSectionCard(
        title = strings.modelSectionTitle,
        subtitle = strings.modelSectionSubtitle,
        icon = Icons.Rounded.AutoAwesome
    ) {
        // Filter Chips: All Models vs Free Models
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilterChip(
                selected = !showOnlyFreeModels,
                onClick = { onToggleFreeModelsFilter(false) },
                label = { Text(strings.allModelsFilterLabel) },
                modifier = Modifier.testTag("filter_all_models_chip")
            )
            FilterChip(
                selected = showOnlyFreeModels,
                onClick = { onToggleFreeModelsFilter(true) },
                label = { Text(strings.freeModelsFilterLabel) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = AppTheme.colors.headerContainer,
                    selectedLabelColor = AppTheme.colors.headerAccent
                ),
                modifier = Modifier.testTag("filter_free_models_chip")
            )
        }

        // Live Discovered Models from Active / Custom API Key
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
            border = BorderStroke(1.dp, AppTheme.colors.cardBorderTint.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isKhmer) {
                            "ម៉ូដែលពី Key (${displayedLiveModels.size})"
                        } else {
                            "Found on API Key (${displayedLiveModels.size})"
                        },
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.weight(1f)
                    )
                    FilledTonalButton(
                        onClick = onRefreshLiveModels,
                        enabled = !isLoadingLiveModels,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .height(40.dp)
                            .testTag("refresh_live_models_button")
                    ) {
                        if (isLoadingLiveModels) {
                            CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(15.dp))
                        }
                        Spacer(modifier = Modifier.size(4.dp))
                        Text(if (isKhmer) "ស្វែងរក" else "Find", maxLines = 1)
                    }
                }

                if (!liveModelsError.isNullOrBlank()) {
                    Text(
                        text = liveModelsError,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                if (displayedLiveModels.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        displayedLiveModels.forEach { liveModel ->
                            val isLiveSelected = activeProfile.id == liveModel.id
                            val labelSuffix = if (liveModel.tierBadge.isNotBlank()) " • ${liveModel.tierBadge}" else ""
                            FilterChip(
                                selected = isLiveSelected,
                                onClick = { onSelectModel(liveModel.id) },
                                label = {
                                    Text(
                                        text = "${liveModel.id}$labelSuffix",
                                        style = MaterialTheme.typography.labelSmall.copy(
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

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            displayedCatalogModels.forEachIndexed { index, model ->
                val isSelected = model.id == activeProfile.id
                val accentColor = Color(model.accentHex)
                val freeTag = if (GeminiModelCatalog.isFreeTierModel(model.apiModelId)) "Free" else "Pro"
                Surface(
                    onClick = { onSelectModel(model.id) },
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) AppTheme.colors.headerContainer else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) AppTheme.colors.headerAccent else accentColor.copy(alpha = 0.45f)
                    ),
                    tonalElevation = if (isSelected) 3.dp else 0.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("model_option_${index + 1}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) AppTheme.colors.headerAccent else accentColor.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${index + 1}",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = if (isSelected) AppTheme.colors.headerContainer else accentColor
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    text = if (isKhmer) model.khmerName else model.displayName,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = if (isSelected) AppTheme.colors.headerAccent else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                Surface(
                                    color = if (isSelected) AppTheme.colors.headerAccent.copy(alpha = 0.2f)
                                    else accentColor.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = freeTag,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = if (isSelected) AppTheme.colors.headerAccent else accentColor,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                    )
                                }
                            }
                            Text(
                                text = if (isKhmer) model.descriptionKm else model.descriptionEn,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSelected) Color.White.copy(alpha = 0.88f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = AppTheme.colors.headerAccent,
                                modifier = Modifier.size(18.dp)
                            )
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
    onOpenCountryLanguageSettings: () -> Unit,
    isCheckingUpdate: Boolean = false,
    updateStatusMessage: String? = null,
    updateErrorMessage: String? = null,
    onCheckForUpdates: () -> Unit = {},
    onOpenUpdateWebsite: () -> Unit = {}
) {
    // Compact Christmas Background Card
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (christmasBackgroundEnabled) AppTheme.colors.headerContainer else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.25.dp,
            if (christmasBackgroundEnabled) AppTheme.colors.headerAccent else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_christmas_bg),
                contentDescription = strings.christmasBgTitle,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(10.dp))
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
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
                Text(
                    text = strings.christmasBgTitle,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = if (christmasBackgroundEnabled) Color.White else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = strings.christmasBgSubtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (christmasBackgroundEnabled) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2
                )
            }
            Switch(
                checked = christmasBackgroundEnabled,
                onCheckedChange = onToggleChristmasBackground,
                modifier = Modifier.testTag("christmas_bg_switch")
            )
        }
    }

    // 5 UI Interfaces
    SettingsSectionCard(
        title = strings.uiThemeSectionTitle,
        subtitle = strings.uiThemeSectionSubtitle,
        icon = Icons.Rounded.Palette
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            AppUiTheme.entries.forEachIndexed { idx, themeOption ->
                val isThemeSelected = themeOption == selectedUiTheme
                val swatchHeader = Color(themeOption.previewHeaderHex)
                val swatchAccent = Color(themeOption.previewAccentHex)
                val swatchSurface = Color(themeOption.previewSurfaceHex)

                Surface(
                    onClick = { onSelectUiTheme(themeOption) },
                    shape = RoundedCornerShape(12.dp),
                    color = if (isThemeSelected) swatchHeader else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        width = if (isThemeSelected) 1.5.dp else 1.dp,
                        color = if (isThemeSelected) swatchAccent else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ui_theme_option_${idx + 1}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = swatchSurface,
                            border = BorderStroke(1.dp, swatchAccent.copy(alpha = 0.8f)),
                            modifier = Modifier.size(width = 40.dp, height = 34.dp)
                        ) {
                            Column(modifier = Modifier.fillMaxSize()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(11.dp)
                                        .background(swatchHeader)
                                )
                                Box(
                                    modifier = Modifier
                                        .padding(4.dp)
                                        .fillMaxWidth(0.6f)
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(swatchAccent)
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = if (isKhmer) themeOption.titleKm else themeOption.titleEn,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = if (isThemeSelected) swatchAccent else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isKhmer) themeOption.descriptionKm else themeOption.descriptionEn,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isThemeSelected) Color.White.copy(alpha = 0.88f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (isThemeSelected) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = swatchAccent,
                                modifier = Modifier.size(18.dp)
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
        subtitle = if (isKhmer) "លំនាំដើម «ស្វ័យប្រវត្តិ»៖ សរសេរពេញតាមចំនួនបន្ទាត់ដែលស្នើ"
        else "Auto matches exact requested lines/pages without cutting short",
        icon = Icons.Rounded.Bolt
    ) {
        // Permanently locked to Auto mode for Khmer subject
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
            border = BorderStroke(1.dp, AppTheme.colors.glowPrimary.copy(alpha = 0.42f)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("settings_khmer_auto_locked_card")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = "Auto locked",
                    tint = AppTheme.colors.glowPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "ស្វ័យប្រវត្តិ (Auto) • ចាក់សោ",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "មុខវិជ្ជាភាសាខ្មែរប្រើរបៀប Auto ជានិច្ច ដោយសរសេរពេញតាមចំនួនបន្ទាត់/ទំព័រដែលអ្នកស្នើ",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Surface(
            color = if (drawingModeEnabled) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Brush,
                    contentDescription = null,
                    tint = if (drawingModeEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.drawingModeTitle,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                    )
                    Text(
                        text = strings.drawingModeSubtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2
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
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = strings.autoSolveLabel,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.weight(1f)
                )
                Switch(checked = autoSolveOnAttach, onCheckedChange = onToggleAutoSolve)
            }
        }

        OutlinedButton(
            onClick = onOpenCountryLanguageSettings,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Icon(Icons.Rounded.Public, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.size(6.dp))
            Text("ប្រទេស និងកម្មវិធីសិក្សា", maxLines = 1, overflow = TextOverflow.Ellipsis)
        }

        // Compact Online Update Card (v1.8)
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "KhmerGPT v${BuildConfig.VERSION_NAME} (Code ${BuildConfig.VERSION_CODE})",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
                if (!updateStatusMessage.isNullOrBlank()) {
                    Text(
                        text = updateStatusMessage,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                if (!updateErrorMessage.isNullOrBlank()) {
                    Text(
                        text = updateErrorMessage,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onCheckForUpdates,
                        enabled = !isCheckingUpdate,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("settings_check_updates_button")
                    ) {
                        Text(
                            text = if (isCheckingUpdate) {
                                if (isKhmer) "កំពុងពិនិត្យ..." else "Checking..."
                            } else {
                                if (isKhmer) "ពិនិត្យកំណែថ្មី" else "Check Update"
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    OutlinedButton(
                        onClick = onOpenUpdateWebsite,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text(
                            text = if (isKhmer) "គេហទំព័រ" else "Website",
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
private fun SettingsSectionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    content: @Composable () -> Unit
) {
    val cardShape = RoundedCornerShape(16.dp)
    Surface(
        shape = cardShape,
        color = if (!AppTheme.colors.isDark) Color.White else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, AppTheme.colors.glowPrimary.copy(alpha = 0.25f)),
        tonalElevation = 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .luminousGlow(
                glowColor = AppTheme.colors.glowPrimary,
                elevation = 8.dp,
                shape = cardShape,
                alpha = 0.16f
            )
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(17.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            content()
        }
    }
}
