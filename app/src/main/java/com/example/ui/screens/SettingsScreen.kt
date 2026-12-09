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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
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
import com.example.data.ai.WebSearchHost
import com.example.data.curriculum.KhmerEssayLength
import com.example.data.curriculum.LocalizedUiStrings
import com.example.data.local.AppSecurityGuard
import com.example.data.local.LessonMemoryEntity
import com.example.ui.theme.AppTheme
import com.example.ui.theme.AppUiTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    strings: LocalizedUiStrings,
    languageCode: String,
    selectedUiTheme: AppUiTheme,
    drawingModeEnabled: Boolean,
    webSearchHost: WebSearchHost,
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
    lessonMemories: List<LessonMemoryEntity>,
    isImportingMemory: Boolean,
    memoryStatusMessage: String?,
    memoryErrorMessage: String?,
    onSelectUiTheme: (AppUiTheme) -> Unit,
    onToggleDrawingMode: (Boolean) -> Unit,
    onSelectWebSearchHost: (WebSearchHost) -> Unit,
    onSelectModel: (String) -> Unit,
    onRefreshLiveModels: () -> Unit,
    onSelectEssayLength: (KhmerEssayLength) -> Unit,
    onToggleAutoSolve: (Boolean) -> Unit,
    onSaveApiKey: (String) -> Unit,
    onClearApiKey: () -> Unit,
    onVerifyCurrentKey: (String) -> Unit,
    onCheckAndGetKeyLink: () -> Unit,
    onImportLessonFileClick: () -> Unit,
    onImportLessonUrlClick: (String) -> Unit,
    onDeleteLessonMemory: (Long) -> Unit,
    onOpenCountryLanguageSettings: () -> Unit,
    onOpenTutorial: () -> Unit,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)

    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val isKhmer = languageCode.equals("km", ignoreCase = true)

    var draftKey by remember(savedCustomApiKey) { mutableStateOf(savedCustomApiKey) }
    var showKeyPlain by remember { mutableStateOf(false) }
    var draftLessonUrl by remember { mutableStateOf("") }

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
                    .widthIn(max = 760.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Active UI Theme Identity Card
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = AppTheme.colors.headerContainer,
                    border = BorderStroke(1.5.dp, AppTheme.colors.headerAccent.copy(alpha = 0.78f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        AppTheme.colors.headerContainer,
                                        AppTheme.colors.headerGradientMid,
                                        AppTheme.colors.headerContainer
                                    )
                                )
                            )
                            .padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_khmer_logo),
                                contentDescription = strings.appTitle,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(16.dp))
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = strings.appTitle,
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = AppTheme.colors.headerAccent
                                )
                                Text(
                                    text = "${if (isKhmer) selectedUiTheme.titleKm else selectedUiTheme.titleEn} • v${BuildConfig.VERSION_NAME}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.92f)
                                )
                            }
                        }
                    }
                }

                // SECTION 0: 5 WHOLE-APP UI INTERFACES & COLOR STUDIO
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
                                    // Mini UI Interface Preview Tile
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = swatchSurface,
                                        border = BorderStroke(1.25.dp, swatchAccent.copy(alpha = 0.8f)),
                                        modifier = Modifier.size(width = 52.dp, height = 46.dp)
                                    ) {
                                        Column(modifier = Modifier.fillMaxSize()) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(16.dp)
                                                    .background(swatchHeader)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .align(Alignment.CenterEnd)
                                                        .padding(end = 5.dp)
                                                        .size(8.dp)
                                                        .clip(CircleShape)
                                                        .background(swatchAccent)
                                                )
                                            }
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(5.dp),
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth(0.75f)
                                                        .height(5.dp)
                                                        .clip(RoundedCornerShape(3.dp))
                                                        .background(swatchHeader.copy(alpha = 0.65f))
                                                )
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth(0.5f)
                                                        .height(5.dp)
                                                        .clip(RoundedCornerShape(3.dp))
                                                        .background(swatchAccent)
                                                )
                                            }
                                        }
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
                                                text = if (isKhmer) themeOption.titleKm else themeOption.titleEn,
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = if (isThemeSelected) swatchAccent else MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f, fill = false)
                                            )
                                            Surface(
                                                color = if (isThemeSelected) swatchAccent.copy(alpha = 0.22f)
                                                else swatchHeader.copy(alpha = 0.1f),
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Text(
                                                    text = if (isKhmer) themeOption.styleTagKm else themeOption.styleTagEn,
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                                    color = if (isThemeSelected) swatchAccent else swatchHeader,
                                                    maxLines = 1,
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = if (isKhmer) themeOption.descriptionKm else themeOption.descriptionEn,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (isThemeSelected) Color.White.copy(alpha = 0.9f)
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

                // SECTION 1: 5 VERIFIED GEMINI AI MODELS (KHMER HERITAGE UI)
                val activeProfile = GeminiModelCatalog.findById(selectedModelId)

                SettingsSectionCard(
                    title = strings.modelSectionTitle,
                    subtitle = strings.modelSectionSubtitle,
                    icon = Icons.Rounded.AutoAwesome
                ) {
                    // 5 Beautiful Gemini AI Model Cards + Existing Account Live Models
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
                                    color = if (isSelected) AppTheme.colors.headerAccent
                                    else accentColor.copy(alpha = 0.45f)
                                ),
                                tonalElevation = if (isSelected) 4.dp else 1.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("model_option_${index + 1}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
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
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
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
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                        Text(
                                            text = if (isKhmer) model.qualityLabelKm else model.qualityLabelEn,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = if (isSelected) AppTheme.colors.headerAccent.copy(alpha = 0.92f) else accentColor
                                        )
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
                                            "Existing Live Models on API Key (${availableLiveModels.size})"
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

                                if (availableLiveModels.isEmpty() && !isLoadingLiveModels) {
                                    Text(
                                        text = if (isKhmer) {
                                            "បញ្ចូល API Key ខាងក្រោម ហើយចុច ទាញយក ដើម្បីមើលម៉ូដែល Gemini ផ្ទាល់ទាំងអស់សម្រាប់គណនីអ្នក។"
                                        } else {
                                            "Save your API Key below and tap Sync to load all live Gemini models enabled on your account."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                } else {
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

                // SECTION 2: GEMINI API KEY & SECRETS
                SettingsSectionCard(
                    title = if (isKhmer) "Gemini API Key និង Secrets" else "Gemini API Key & Secrets",
                    subtitle = if (isKhmer) {
                        "ប្រើ AI Studio Secrets panel (GEMINI_API_KEY) ឬបញ្ចូល API Key ផ្ទាល់ខ្លួនខាងក្រោម"
                    } else {
                        "Use the AI Studio Secrets panel (GEMINI_API_KEY) OR paste your own Gemini API key below"
                    },
                    icon = Icons.Rounded.Key
                ) {
                    val sourceLabel = when (activeKeySource) {
                        ApiKeySource.IN_APP_CUSTOM -> "Active Source: In-App API Key"
                        ApiKeySource.AI_STUDIO_SECRET -> "Active Source: AI Studio Secrets Panel"
                        ApiKeySource.NONE -> "Active Source: Not Configured"
                    }
                    val sourceBg = when (activeKeySource) {
                        ApiKeySource.NONE -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f)
                        else -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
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
                        onValueChange = { draftKey = it },
                        label = { Text(strings.apiKeyLabel) },
                        placeholder = { Text(strings.apiKeyHint) },
                        singleLine = true,
                        visualTransformation = if (showKeyPlain) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = {
                                        val rawClip = clipboard.getText()?.text.orEmpty()
                                        val sanitizedClip = GeminiApiClient.sanitizeApiKey(rawClip)
                                        if (sanitizedClip.isNotEmpty()) {
                                            draftKey = sanitizedClip
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ContentPaste,
                                        contentDescription = strings.pasteKey
                                    )
                                }
                                IconButton(onClick = { showKeyPlain = !showKeyPlain }) {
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
                            onClick = {
                                val cleaned = GeminiApiClient.sanitizeApiKey(draftKey)
                                draftKey = cleaned
                                onSaveApiKey(cleaned)
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("save_api_key_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Save,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.size(6.dp))
                            Text(strings.saveKey, maxLines = 1)
                        }

                        FilledTonalButton(
                            onClick = {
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
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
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
                            onClick = {
                                val cleaned = GeminiApiClient.sanitizeApiKey(draftKey)
                                if (cleaned.isNotEmpty()) draftKey = cleaned
                                onVerifyCurrentKey(cleaned)
                            },
                            enabled = !isCheckingKey,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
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
                                onClick = {
                                    draftKey = ""
                                    onClearApiKey()
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("clear_api_key_button")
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

                // SECTION 3: LESSON MEMORY & URL IMPORTER
                SettingsSectionCard(
                    title = strings.lessonMemoryTitle,
                    subtitle = strings.lessonMemorySubtitle,
                    icon = Icons.Rounded.AutoStories
                ) {
                    OutlinedTextField(
                        value = draftLessonUrl,
                        onValueChange = { draftLessonUrl = it },
                        label = { Text(strings.lessonUrlHint) },
                        placeholder = { Text("https://...") },
                        leadingIcon = { Icon(Icons.Rounded.Link, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("lesson_url_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                if (draftLessonUrl.isNotBlank()) {
                                    onImportLessonUrlClick(draftLessonUrl.trim())
                                    draftLessonUrl = ""
                                }
                            },
                            enabled = !isImportingMemory && draftLessonUrl.isNotBlank(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("install_url_memory_button")
                        ) {
                            if (isImportingMemory) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Link,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.size(6.dp))
                            Text(strings.installUrlMemory, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }

                        FilledTonalButton(
                            onClick = onImportLessonFileClick,
                            enabled = !isImportingMemory,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("import_lesson_file_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.UploadFile,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.size(6.dp))
                            Text(strings.importLessonFile, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }

                    memoryStatusMessage?.let { msg ->
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    memoryErrorMessage?.let { err ->
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = err,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    if (lessonMemories.isEmpty()) {
                        Text(
                            text = strings.emptyLessonMemory,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            lessonMemories.forEach { mem ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Surface(
                                            color = MaterialTheme.colorScheme.primaryContainer,
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = mem.sourceType.uppercase(),
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = mem.title,
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = mem.extractedText.take(90).replace('\n', ' '),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        IconButton(
                                            onClick = { onDeleteLessonMemory(mem.id) },
                                            modifier = Modifier.size(40.dp)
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

                // SECTION 4: ESSAY LENGTH & SOLVER PREFERENCES
                SettingsSectionCard(
                    title = strings.essayLengthTitle,
                    subtitle = if (isKhmer) {
                        "លំនាំដើម «ស្វ័យប្រវត្តិ»៖ សរសេរតែងសេចក្តីពេញលេញតាមចំនួនបន្ទាត់ ឬទំព័រដែលអ្នកស្នើសុំ (ឧ. ១០០ បន្ទាត់)"
                    } else {
                        "Default Auto matches whatever lines or pages you request, writing the full essay without explaining or cutting short"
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

                    // /websearch URL dropdown: www.google.com vs google.com
                    var webSearchMenuExpanded by remember { mutableStateOf(false) }
                    val selectedHostLabel = if (isKhmer) webSearchHost.labelKm else webSearchHost.labelEn
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.42f),
                        border = BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = strings.webSearchHostTitle,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                                    )
                                    Text(
                                        text = strings.webSearchHostSubtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            ExposedDropdownMenuBox(
                                expanded = webSearchMenuExpanded,
                                onExpandedChange = { webSearchMenuExpanded = !webSearchMenuExpanded },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                OutlinedTextField(
                                    value = selectedHostLabel,
                                    onValueChange = {},
                                    readOnly = true,
                                    singleLine = true,
                                    label = { Text(strings.webSearchHostDropdownLabel) },
                                    trailingIcon = {
                                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = webSearchMenuExpanded)
                                    },
                                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                        .fillMaxWidth()
                                        .testTag("web_search_host_dropdown")
                                )
                                ExposedDropdownMenu(
                                    expanded = webSearchMenuExpanded,
                                    onDismissRequest = { webSearchMenuExpanded = false }
                                ) {
                                    WebSearchHost.entries.forEach { option ->
                                        val optionLabel = if (isKhmer) option.labelKm else option.labelEn
                                        DropdownMenuItem(
                                            text = { Text(optionLabel) },
                                            onClick = {
                                                onSelectWebSearchHost(option)
                                                webSearchMenuExpanded = false
                                            },
                                            modifier = Modifier.testTag("web_search_host_option_${option.host}")
                                        )
                                    }
                                }
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            onClose()
                            onOpenCountryLanguageSettings()
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Public,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(strings.countryAndLanguageTitle)
                    }

                    OutlinedButton(
                        onClick = {
                            onClose()
                            onOpenTutorial()
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_open_tutorial_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoStories,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(strings.viewTutorialAgain)
                    }
                }

                // SECTION 5: SECURITY & VERSION FOOTER
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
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
                                text = "Cert SHA-256: ${securityStatus.certSha256Prefix}… (${securityStatus.certAlgorithmLabel}) • KeyStore AES-256-GCM (${if (securityStatus.isKeyStoreAvailable) "Hardware" else "Active"}) • Release Guard: ${if (securityStatus.isReleaseHardened) "Verified Strict" else "Standard"} • FLAG_SECURE + Tapjacking + TLS 1.2/1.3.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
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
            modifier = Modifier.padding(16.dp),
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
