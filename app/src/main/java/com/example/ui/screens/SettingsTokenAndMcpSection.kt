package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.TravelExplore
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.VpnKey
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.curriculum.LocalizedUiStrings
import com.example.data.local.BrowserPlatformPreset
import com.example.data.local.McpConnectorEntity
import com.example.data.local.McpConnectorManager
import com.example.data.local.OAuthTokenManager
import com.example.ui.theme.AppTheme
import java.io.File

@Composable
fun TokenSidebarTabContent(
    strings: LocalizedUiStrings,
    isKhmer: Boolean,
    generatedToken: String,
    oauthVerified: Boolean,
    noticeMessage: String?,
    errorMessage: String?,
    onGenerateToken: () -> Unit,
    onVerifyToken: (String) -> Boolean,
    onDismissNotice: () -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var candidateInput by remember { mutableStateOf("") }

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
                        imageVector = Icons.Rounded.VpnKey,
                        contentDescription = null,
                        tint = AppTheme.colors.headerAccent,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.tokenSectionTitle,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = AppTheme.colors.headerAccent
                    )
                    Text(
                        text = strings.tokenSectionSubtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color.White.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, AppTheme.colors.headerAccent.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                SelectionContainer {
                    Text(
                        text = generatedToken.ifBlank { strings.tokenEmptyHint },
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontFamily = if (generatedToken.isNotBlank()) FontFamily.Monospace else FontFamily.Default
                        ),
                        color = if (generatedToken.isNotBlank()) AppTheme.colors.headerAccent else Color.White.copy(alpha = 0.75f),
                        modifier = Modifier
                            .padding(horizontal = 10.dp, vertical = 10.dp)
                            .testTag("generated_token_display")
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        onGenerateToken()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AppTheme.colors.headerAccent,
                        contentColor = AppTheme.colors.headerContainer
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("token_generate_button")
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.size(4.dp))
                    Text(strings.generateTokenButton, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }

                FilledTonalButton(
                    onClick = {
                        if (generatedToken.isNotBlank()) {
                            clipboard.setText(AnnotatedString(generatedToken))
                            Toast.makeText(context, strings.tokenCopiedToast, Toast.LENGTH_SHORT).show()
                        }
                    },
                    enabled = generatedToken.isNotBlank(),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("token_copy_button")
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.size(4.dp))
                    Text(strings.copyTokenButton, maxLines = 1)
                }
            }
        }
    }

    // Match / Verify OAuth Token Key Card
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (oauthVerified) Icons.Rounded.CheckCircle else Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = if (oauthVerified) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = if (oauthVerified) {
                        strings.oauthSuccessBadge
                    } else if (isKhmer) {
                        "ផ្ទៀងផ្ទាត់ Token ដើម្បីបើក OAuth"
                    } else {
                        "Verify Token Match for OAuth"
                    },
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = if (oauthVerified) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface
                )
            }

            OutlinedTextField(
                value = candidateInput,
                onValueChange = {
                    candidateInput = it
                    onDismissNotice()
                },
                label = { Text(strings.oauthTokenInputLabel) },
                trailingIcon = {
                    IconButton(
                        onClick = {
                            val pasted = OAuthTokenManager.sanitizeToken(clipboard.getText()?.text)
                            if (pasted.isNotEmpty()) {
                                candidateInput = pasted
                                onDismissNotice()
                            }
                        }
                    ) {
                        Icon(Icons.Rounded.ContentPaste, contentDescription = strings.pasteKey)
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("token_verify_input")
            )

            Button(
                onClick = { onVerifyToken(candidateInput) },
                enabled = generatedToken.isNotBlank() && candidateInput.isNotBlank(),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("token_verify_button")
            ) {
                Icon(Icons.Rounded.VerifiedUser, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.size(6.dp))
                Text(strings.oauthTokenVerifyButton, maxLines = 1)
            }

            noticeMessage?.let { msg ->
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            errorMessage?.let { err ->
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                        Text(
                            text = err,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun McpSidebarTabContent(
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
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = AppTheme.colors.headerContainer,
        border = BorderStroke(1.25.dp, AppTheme.colors.headerAccent.copy(alpha = 0.8f)),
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
                        imageVector = Icons.Rounded.Hub,
                        contentDescription = null,
                        tint = AppTheme.colors.headerAccent,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.mcpSectionTitle,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = AppTheme.colors.headerAccent
                    )
                    Text(
                        text = strings.mcpSectionSubtitle,
                        style = MaterialTheme.typography.labelSmall,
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
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("mcp_add_connect_button")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = strings.mcpAddConnectButton, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.size(4.dp))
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
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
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
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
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
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Rounded.Hub,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(30.dp)
                )
                Text(
                    text = strings.mcpEmptyState,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            mcpConnectors.forEach { connector ->
                val isTesting = testingConnectorId == connector.id
                val logoFile = remember(connector.customLogoPath) {
                    connector.customLogoPath?.takeIf { it.isNotBlank() }?.let { File(it) }?.takeIf { it.exists() }
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        1.dp,
                        if (connector.isEnabled) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                        else MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)
                    ),
                    tonalElevation = 1.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("mcp_connector_card_${connector.id}")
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
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (connector.isEnabled) MaterialTheme.colorScheme.primaryContainer
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (logoFile != null) {
                                    AsyncImage(
                                        model = logoFile,
                                        contentDescription = connector.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Icon(
                                        imageVector = resolveMcpVectorIcon(connector.iconKey),
                                        contentDescription = connector.name,
                                        tint = if (connector.isEnabled) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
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
                                            text = if (connector.isBrowserConnector) "Browser" else "MCP",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                        )
                                    }
                                    if (connector.useOAuth) {
                                        Surface(
                                            color = if (connector.oauthVerified) MaterialTheme.colorScheme.secondaryContainer
                                            else MaterialTheme.colorScheme.errorContainer,
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = if (connector.oauthVerified) "OAuth OK" else "OAuth Lock",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                            )
                                        }
                                    }
                                }
                                if (connector.effectiveMcpEndpoint.isNotBlank()) {
                                    Text(
                                        text = "MCP: ${connector.effectiveMcpEndpoint}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (connector.effectiveServerEndpoint.isNotBlank()) {
                                    Text(
                                        text = "URL: ${connector.effectiveServerEndpoint}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (connector.discoveredToolsJson.isNotBlank()) {
                                    Text(
                                        text = "Tools: ${connector.discoveredToolsJson}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.secondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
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
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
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
                                    Icon(Icons.Rounded.VerifiedUser, contentDescription = null, modifier = Modifier.size(15.dp))
                                }
                                Spacer(modifier = Modifier.size(4.dp))
                                Text(strings.mcpTestConnectionButton, maxLines = 1)
                            }

                            OutlinedButton(
                                onClick = { onOpenUrlInBrowser(connector.primaryDisplayUrl) },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                                    .testTag("mcp_open_${connector.id}")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.size(4.dp))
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
fun AddMcpConnectorDialog(
    strings: LocalizedUiStrings,
    isKhmer: Boolean,
    existingConnectors: List<McpConnectorEntity>,
    externalError: String?,
    pendingCustomLogoPath: String?,
    generatedAccessToken: String,
    onPickCustomLogo: () -> Unit,
    onClearCustomLogo: () -> Unit,
    onSelectBrowserPreset: (BrowserPlatformPreset) -> Unit,
    onAddCustomConnector: (
        name: String,
        mcpServerUrl: String,
        serverUrl: String,
        customLogoPath: String?,
        useOAuth: Boolean,
        oauthTokenInput: String,
        iconKey: String
    ) -> Unit,
    onOpenBrowserUrl: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val clipboard = LocalClipboardManager.current
    var modeTab by remember { mutableIntStateOf(0) } // 0 = Browser, 1 = Custom MCP
    var customName by remember { mutableStateOf("") }
    var mcpServerUrl by remember { mutableStateOf("") }
    var normalServerUrl by remember { mutableStateOf("") }
    var useOAuth by remember { mutableStateOf(false) }
    var oauthTokenInput by remember { mutableStateOf("") }
    var selectedIconKey by remember { mutableStateOf(McpConnectorManager.customIconOptions.first().key) }
    var localError by remember { mutableStateOf<String?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.25.dp, AppTheme.colors.headerAccent.copy(alpha = 0.8f)),
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 18.dp)
                .widthIn(max = 560.dp)
                .testTag("add_mcp_connector_dialog")
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Surface(
                    color = AppTheme.colors.headerContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Hub, contentDescription = null, tint = AppTheme.colors.headerAccent)
                            Text(
                                text = strings.mcpDialogTitle,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Rounded.Close, contentDescription = strings.close, tint = Color.White)
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        onClick = {
                            modeTab = 0
                            localError = null
                        },
                        shape = RoundedCornerShape(10.dp),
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
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp)) {
                            Text(
                                text = strings.mcpBrowserTab,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = if (modeTab == 0) AppTheme.colors.headerAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }

                    Surface(
                        onClick = {
                            modeTab = 1
                            localError = null
                        },
                        shape = RoundedCornerShape(10.dp),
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
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp)) {
                            Text(
                                text = strings.mcpCustomTab,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = if (modeTab == 1) AppTheme.colors.headerAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.18f))

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (modeTab == 0) {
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
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.38f),
                                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("mcp_browser_preset_${preset.id}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(accentColor.copy(alpha = 0.16f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = resolveMcpVectorIcon(preset.iconKey),
                                                contentDescription = preset.name,
                                                tint = accentColor,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = preset.name,
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                            )
                                            Text(
                                                text = if (isKhmer) preset.descriptionKm else preset.descriptionEn,
                                                style = MaterialTheme.typography.labelSmall,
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
                                                .height(42.dp)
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
                                            modifier = Modifier.height(42.dp)
                                        ) {
                                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = strings.mcpOpenBrowserButton, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        Text(
                            text = strings.mcpCustomIconLabel,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )

                        // Custom Logo / Profile Upload Row
                        val uploadedLogoFile = remember(pendingCustomLogoPath) {
                            pendingCustomLogoPath?.takeIf { it.isNotBlank() }?.let { File(it) }?.takeIf { it.exists() }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(AppTheme.colors.headerContainer)
                                    .clickable { onPickCustomLogo() },
                                contentAlignment = Alignment.Center
                            ) {
                                if (uploadedLogoFile != null) {
                                    AsyncImage(
                                        model = uploadedLogoFile,
                                        contentDescription = strings.mcpUploadLogoButton,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Icon(
                                        imageVector = resolveMcpVectorIcon(selectedIconKey),
                                        contentDescription = null,
                                        tint = AppTheme.colors.headerAccent,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }

                            OutlinedButton(
                                onClick = onPickCustomLogo,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("mcp_upload_logo_button")
                            ) {
                                Icon(Icons.Rounded.AddAPhoto, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.size(6.dp))
                                Text(strings.mcpUploadLogoButton, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }

                            if (uploadedLogoFile != null) {
                                IconButton(onClick = onClearCustomLogo, modifier = Modifier.size(48.dp)) {
                                    Icon(Icons.Rounded.Close, contentDescription = strings.clearAttachment)
                                }
                            }
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            McpConnectorManager.customIconOptions.forEach { option ->
                                val isIconSelected = option.key == selectedIconKey
                                Surface(
                                    onClick = { selectedIconKey = option.key },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isIconSelected) AppTheme.colors.headerContainer
                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    border = BorderStroke(
                                        1.dp,
                                        if (isIconSelected) AppTheme.colors.headerAccent
                                        else MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)
                                    ),
                                    modifier = Modifier
                                        .size(44.dp)
                                        .testTag("mcp_icon_opt_${option.key}")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = resolveMcpVectorIcon(option.key),
                                            contentDescription = if (isKhmer) option.labelKm else option.labelEn,
                                            tint = if (isIconSelected) AppTheme.colors.headerAccent
                                            else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(20.dp)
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
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("mcp_custom_name_input")
                        )

                        OutlinedTextField(
                            value = mcpServerUrl,
                            onValueChange = {
                                mcpServerUrl = it
                                localError = null
                            },
                            label = { Text(strings.mcpServerUrlLabel) },
                            placeholder = { Text(strings.mcpServerUrlHint) },
                            leadingIcon = { Icon(Icons.Rounded.Hub, contentDescription = null) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("mcp_custom_url_input")
                        )

                        OutlinedTextField(
                            value = normalServerUrl,
                            onValueChange = {
                                normalServerUrl = it
                                localError = null
                            },
                            label = { Text(strings.normalServerUrlLabel) },
                            placeholder = { Text(strings.normalServerUrlHint) },
                            leadingIcon = { Icon(Icons.Rounded.Link, contentDescription = null) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("mcp_custom_server_url_input")
                        )

                        // OAuth / No OAuth Checkboxes for MCP
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable {
                                                useOAuth = true
                                                localError = null
                                            },
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Checkbox(
                                            checked = useOAuth,
                                            onCheckedChange = {
                                                useOAuth = true
                                                localError = null
                                            },
                                            modifier = Modifier.testTag("mcp_checkbox_oauth")
                                        )
                                        Text(
                                            text = strings.oauthCheckboxLabel,
                                            style = MaterialTheme.typography.labelMedium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Row(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable {
                                                useOAuth = false
                                                localError = null
                                            },
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Checkbox(
                                            checked = !useOAuth,
                                            onCheckedChange = {
                                                useOAuth = false
                                                localError = null
                                            },
                                            modifier = Modifier.testTag("mcp_checkbox_no_oauth")
                                        )
                                        Text(
                                            text = strings.noOauthCheckboxLabel,
                                            style = MaterialTheme.typography.labelMedium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                if (useOAuth) {
                                    val matched = OAuthTokenManager.verifyTokenMatch(generatedAccessToken, oauthTokenInput)
                                    OutlinedTextField(
                                        value = oauthTokenInput,
                                        onValueChange = {
                                            oauthTokenInput = it
                                            localError = null
                                        },
                                        label = { Text(strings.oauthTokenInputLabel) },
                                        leadingIcon = { Icon(Icons.Rounded.VpnKey, contentDescription = null) },
                                        trailingIcon = {
                                            IconButton(
                                                onClick = {
                                                    val pasted = OAuthTokenManager.sanitizeToken(clipboard.getText()?.text)
                                                    if (pasted.isNotEmpty()) {
                                                        oauthTokenInput = pasted
                                                        localError = null
                                                    }
                                                }
                                            ) {
                                                Icon(Icons.Rounded.ContentPaste, contentDescription = strings.pasteKey)
                                            }
                                        },
                                        singleLine = true,
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("mcp_oauth_token_input")
                                    )
                                    if (matched) {
                                        Text(
                                            text = strings.oauthSuccessBadge,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                }
                            }
                        }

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
                                    val cleanMcp = mcpServerUrl.trim()
                                    val cleanServer = normalServerUrl.trim()
                                    if (cleanMcp.isEmpty() && cleanServer.isEmpty()) {
                                        localError = "Enter MCP Server URL and/or Server URL."
                                        return@Button
                                    }
                                    val validMcp = if (cleanMcp.isNotEmpty()) {
                                        McpConnectorManager.validateMcpUrl(cleanMcp).getOrElse { err ->
                                            localError = err.localizedMessage
                                            return@Button
                                        }
                                    } else ""
                                    val validServer = if (cleanServer.isNotEmpty()) {
                                        McpConnectorManager.validateMcpUrl(cleanServer).getOrElse { err ->
                                            localError = err.localizedMessage
                                            return@Button
                                        }
                                    } else ""
                                    if (useOAuth && !OAuthTokenManager.verifyTokenMatch(generatedAccessToken, oauthTokenInput)) {
                                        localError = strings.oauthMismatchError
                                        return@Button
                                    }

                                    onAddCustomConnector(
                                        nameRes.getOrThrow(),
                                        validMcp,
                                        validServer,
                                        pendingCustomLogoPath,
                                        useOAuth,
                                        oauthTokenInput,
                                        selectedIconKey
                                    )
                                },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("mcp_custom_add_button")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.size(4.dp))
                                Text(strings.mcpAddButton)
                            }
                        }
                    }
                }
            }
        }
    }
}

fun resolveMcpVectorIcon(iconKey: String): ImageVector {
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
