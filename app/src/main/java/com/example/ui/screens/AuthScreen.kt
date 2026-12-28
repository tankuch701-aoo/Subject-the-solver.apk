package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.VpnKey
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.R
import com.example.data.curriculum.LocalizedUiStrings
import com.example.data.local.LocalUserEntity
import com.example.data.local.OAuthTokenManager
import com.example.ui.theme.AppTheme
import java.io.File

@Composable
fun AuthGateScreen(
    strings: LocalizedUiStrings,
    languageCode: String,
    isProcessing: Boolean,
    authError: String?,
    pendingProfilePhotoPath: String?,
    authUseOAuth: Boolean,
    generatedAccessToken: String,
    onSetUseOAuth: (Boolean) -> Unit,
    onGenerateToken: () -> Unit,
    onPickProfilePhoto: () -> Unit,
    onSelectLanguage: (String) -> Unit,
    onOpenTutorial: () -> Unit,
    onSignIn: (email: String, password: String, useOAuth: Boolean, tokenInput: String) -> Unit,
    onSignUp: (name: String, email: String, password: String, confirmPassword: String, useOAuth: Boolean, tokenInput: String) -> Unit,
    onContinueWithGoogle: (webClientIdOverride: String) -> Unit,
    googleWebClientId: String = "",
    onSaveGoogleWebClientId: (String) -> Unit = {},
    onClearError: () -> Unit
) {
    val isKhmer = languageCode.equals("km", ignoreCase = true)

    val themeColors = AppTheme.colors

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        themeColors.headerContainer,
                        themeColors.headerGradientMid,
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .windowInsetsPadding(WindowInsets.statusBars)
            .navigationBarsPadding()
            .imePadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onOpenTutorial) {
                    Text(
                        text = strings.viewTutorialAgain,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = AppTheme.colors.headerAccent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FilterChip(
                        selected = isKhmer,
                        onClick = { onSelectLanguage("km") },
                        label = { Text("ភាសាខ្មែរ") }
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    FilterChip(
                        selected = !isKhmer,
                        onClick = { onSelectLanguage("en") },
                        label = { Text("English") }
                    )
                }
            }

            Image(
                painter = painterResource(id = R.drawable.img_khmer_logo),
                contentDescription = strings.appTitle,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(82.dp)
                    .clip(RoundedCornerShape(22.dp))
            )

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = strings.appTitle,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = AppTheme.colors.headerAccent
                )
                Text(
                    text = strings.authWelcomeTitle,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = Color.White
                )
                Text(
                    text = strings.authSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.25.dp, AppTheme.colors.headerAccent.copy(alpha = 0.6f)),
                tonalElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                AuthFormContent(
                    strings = strings,
                    isProcessing = isProcessing,
                    authError = authError,
                    pendingProfilePhotoPath = pendingProfilePhotoPath,
                    authUseOAuth = authUseOAuth,
                    generatedAccessToken = generatedAccessToken,
                    onSetUseOAuth = onSetUseOAuth,
                    onGenerateToken = onGenerateToken,
                    onPickProfilePhoto = onPickProfilePhoto,
                    onSignIn = onSignIn,
                    onSignUp = onSignUp,
                    onContinueWithGoogle = onContinueWithGoogle,
                    googleWebClientId = googleWebClientId,
                    onSaveGoogleWebClientId = onSaveGoogleWebClientId,
                    onClearError = onClearError
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Security,
                    contentDescription = null,
                    tint = AppTheme.colors.headerAccent,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = strings.authNoFirebaseNote,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun AccountProfileDialog(
    user: LocalUserEntity?,
    strings: LocalizedUiStrings,
    isProcessing: Boolean,
    authError: String?,
    pendingProfilePhotoPath: String?,
    authUseOAuth: Boolean,
    generatedAccessToken: String,
    onSetUseOAuth: (Boolean) -> Unit,
    onGenerateToken: () -> Unit,
    onPickProfilePhoto: () -> Unit,
    onSignIn: (email: String, password: String, useOAuth: Boolean, tokenInput: String) -> Unit,
    onSignUp: (name: String, email: String, password: String, confirmPassword: String, useOAuth: Boolean, tokenInput: String) -> Unit,
    onContinueWithGoogle: (webClientIdOverride: String) -> Unit,
    googleWebClientId: String = "",
    onSaveGoogleWebClientId: (String) -> Unit = {},
    onSignOut: () -> Unit,
    onClearError: () -> Unit,
    onDismiss: () -> Unit
) {
    var showSwitchAuthForm by remember { mutableStateOf(user == null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.5.dp, AppTheme.colors.headerAccent.copy(alpha = 0.65f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp)
                .widthIn(max = 520.dp)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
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
                        Text(
                            text = strings.authAccountDialogTitle,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(40.dp)) {
                        Icon(Icons.Rounded.Close, contentDescription = strings.close)
                    }
                }

                if (user != null && !showSwitchAuthForm) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = AppTheme.colors.headerContainer,
                        border = BorderStroke(1.dp, AppTheme.colors.headerAccent.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            ProfileAvatarBox(
                                imagePath = user.profileImagePath,
                                fallbackName = user.name,
                                sizeDp = 64,
                                onClick = onPickProfilePhoto
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = user.name,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = AppTheme.colors.headerAccent,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = user.email,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.9f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                TextButton(
                                    onClick = onPickProfilePhoto,
                                    contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
                                ) {
                                    Text(
                                        text = strings.authUploadProfilePhoto,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AppTheme.colors.headerAccent
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showSwitchAuthForm = true },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("${strings.authSignInTab} / ${strings.authSignUpTab}", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Button(
                            onClick = {
                                onSignOut()
                                onDismiss()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error,
                                contentColor = MaterialTheme.colorScheme.onError
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("account_sign_out_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Logout,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.size(6.dp))
                            Text(strings.authSignOut, maxLines = 1)
                        }
                    }
                } else {
                    if (user != null) {
                        TextButton(onClick = { showSwitchAuthForm = false }) {
                            Text("← ${user.name}")
                        }
                    }
                    AuthFormContent(
                        strings = strings,
                        isProcessing = isProcessing,
                        authError = authError,
                        pendingProfilePhotoPath = pendingProfilePhotoPath,
                        authUseOAuth = authUseOAuth,
                        generatedAccessToken = generatedAccessToken,
                        onSetUseOAuth = onSetUseOAuth,
                        onGenerateToken = onGenerateToken,
                        onPickProfilePhoto = onPickProfilePhoto,
                        onSignIn = onSignIn,
                        onSignUp = onSignUp,
                        onContinueWithGoogle = onContinueWithGoogle,
                        googleWebClientId = googleWebClientId,
                        onSaveGoogleWebClientId = onSaveGoogleWebClientId,
                        onClearError = onClearError
                    )
                }
            }
        }
    }
}

@Composable
private fun AuthFormContent(
    strings: LocalizedUiStrings,
    isProcessing: Boolean,
    authError: String?,
    pendingProfilePhotoPath: String?,
    authUseOAuth: Boolean,
    generatedAccessToken: String,
    onSetUseOAuth: (Boolean) -> Unit,
    onGenerateToken: () -> Unit,
    onPickProfilePhoto: () -> Unit,
    onSignIn: (email: String, password: String, useOAuth: Boolean, tokenInput: String) -> Unit,
    onSignUp: (name: String, email: String, password: String, confirmPassword: String, useOAuth: Boolean, tokenInput: String) -> Unit,
    onContinueWithGoogle: (webClientIdOverride: String) -> Unit,
    googleWebClientId: String = "",
    onSaveGoogleWebClientId: (String) -> Unit = {},
    onClearError: () -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var isSignUpMode by remember { mutableStateOf(true) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var tokenInput by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var showQuickTokenDialog by remember { mutableStateOf(false) }
    var showGoogleConfigDialog by remember { mutableStateOf(false) }
    var clientIdInput by remember(googleWebClientId) { mutableStateOf(googleWebClientId) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                onClick = {
                    isSignUpMode = false
                    onClearError()
                },
                shape = RoundedCornerShape(12.dp),
                color = if (!isSignUpMode) AppTheme.colors.headerContainer else MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(
                    1.dp,
                    if (!isSignUpMode) AppTheme.colors.headerAccent else Color.Transparent
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("auth_tab_sign_in")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = strings.authSignInTab,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = if (!isSignUpMode) AppTheme.colors.headerAccent else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Surface(
                onClick = {
                    isSignUpMode = true
                    onClearError()
                },
                shape = RoundedCornerShape(12.dp),
                color = if (isSignUpMode) AppTheme.colors.headerContainer else MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(
                    1.dp,
                    if (isSignUpMode) AppTheme.colors.headerAccent else Color.Transparent
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("auth_tab_sign_up")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = strings.authSignUpTab,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = if (isSignUpMode) AppTheme.colors.headerAccent else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        if (isSignUpMode) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ProfileAvatarBox(
                    imagePath = pendingProfilePhotoPath,
                    fallbackName = name.ifBlank { "?" },
                    sizeDp = 64,
                    onClick = onPickProfilePhoto
                )
                OutlinedButton(
                    onClick = onPickProfilePhoto,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("auth_upload_profile_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AddAPhoto,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(strings.authUploadProfilePhoto, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    onClearError()
                },
                label = { Text(strings.authNameLabel) },
                leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("auth_name_input")
            )
        }

        OutlinedTextField(
            value = email,
            onValueChange = {
                email = it
                onClearError()
            },
            label = { Text(strings.authEmailLabel) },
            leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("auth_email_input")
        )

        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                onClearError()
            },
            label = { Text(strings.authPasswordLabel) },
            leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
            trailingIcon = {
                IconButton(onClick = { showPassword = !showPassword }) {
                    Icon(
                        imageVector = if (showPassword) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                        contentDescription = "Toggle password"
                    )
                }
            },
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("auth_password_input")
        )

        if (isSignUpMode) {
            OutlinedTextField(
                value = confirmPassword,
                onValueChange = {
                    confirmPassword = it
                    onClearError()
                },
                label = { Text(strings.authConfirmPasswordLabel) },
                leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("auth_confirm_password_input")
            )
        }

        // OAuth / No OAuth Checkboxes
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
            border = BorderStroke(
                1.dp,
                if (authUseOAuth) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                onSetUseOAuth(true)
                                onClearError()
                            },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = authUseOAuth,
                            onCheckedChange = {
                                onSetUseOAuth(true)
                                onClearError()
                            },
                            modifier = Modifier.testTag("auth_checkbox_oauth")
                        )
                        Text(
                            text = strings.oauthCheckboxLabel,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                onSetUseOAuth(false)
                                onClearError()
                            },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = !authUseOAuth,
                            onCheckedChange = {
                                onSetUseOAuth(false)
                                onClearError()
                            },
                            modifier = Modifier.testTag("auth_checkbox_no_oauth")
                        )
                        Text(
                            text = strings.noOauthCheckboxLabel,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (authUseOAuth) {
                    val tokenMatches = OAuthTokenManager.verifyTokenMatch(generatedAccessToken, tokenInput)
                    OutlinedTextField(
                        value = tokenInput,
                        onValueChange = {
                            tokenInput = it
                            onClearError()
                        },
                        label = { Text(strings.oauthTokenInputLabel) },
                        leadingIcon = { Icon(Icons.Rounded.VpnKey, contentDescription = null) },
                        trailingIcon = {
                            IconButton(
                                onClick = {
                                    val pasted = OAuthTokenManager.sanitizeToken(clipboard.getText()?.text)
                                    if (pasted.isNotEmpty()) {
                                        tokenInput = pasted
                                        onClearError()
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
                            .testTag("auth_oauth_token_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (tokenMatches) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = strings.oauthSuccessBadge,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        } else {
                            Spacer(modifier = Modifier.size(4.dp))
                        }

                        TextButton(
                            onClick = { showQuickTokenDialog = true },
                            modifier = Modifier.testTag("auth_open_token_generator_button")
                        ) {
                            Icon(Icons.Rounded.VpnKey, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.size(4.dp))
                            Text(strings.settingsTabToken + " / " + strings.generateTokenButton)
                        }
                    }
                }
            }
        }

        if (!authError.isNullOrBlank()) {
            Surface(
                color = MaterialTheme.colorScheme.errorContainer,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = authError,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }

        Button(
            onClick = {
                if (isSignUpMode) {
                    onSignUp(name, email, password, confirmPassword, authUseOAuth, tokenInput)
                } else {
                    onSignIn(email, password, authUseOAuth, tokenInput)
                }
            },
            enabled = !isProcessing,
            colors = ButtonDefaults.buttonColors(
                containerColor = AppTheme.colors.headerContainer,
                contentColor = AppTheme.colors.headerAccent
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("auth_submit_button")
        ) {
            if (isProcessing) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = AppTheme.colors.headerAccent
                )
            } else {
                Text(
                    text = if (isSignUpMode) strings.authSubmitSignUp else strings.authSubmitSignIn,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
            }
        }

        // Divider + Continue with Google button (Real Jetpack Credential Manager)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            androidx.compose.material3.HorizontalDivider(modifier = Modifier.weight(1f))
            Text(
                text = "OR",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            androidx.compose.material3.HorizontalDivider(modifier = Modifier.weight(1f))
        }

        OutlinedButton(
            onClick = { onContinueWithGoogle(googleWebClientId) },
            enabled = !isProcessing,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("auth_continue_with_google_button")
        ) {
            GoogleGIcon(modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.size(10.dp))
            Text(
                text = if (strings.authSignInTab.contains("ចូល")) "បន្តជាមួយ Google" else "Continue with Google",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        TextButton(
            onClick = { showGoogleConfigDialog = true },
            modifier = Modifier.testTag("auth_google_client_id_setup_button")
        ) {
            Text(
                text = if (strings.authSignInTab.contains("ចូល")) {
                    "កំណត់ Google Web Client ID (បើត្រូវការ)"
                } else {
                    "Configure Google Web Client ID"
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    if (showGoogleConfigDialog) {
        Dialog(onDismissRequest = { showGoogleConfigDialog = false }) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Google OAuth Web Client ID",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "Paste your Web OAuth 2.0 Client ID (*.apps.googleusercontent.com) from Google Cloud Console or set GOOGLE_WEB_CLIENT_ID in AI Studio Secrets.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = clientIdInput,
                        onValueChange = { clientIdInput = it },
                        label = { Text("Web Client ID") },
                        placeholder = { Text("123456-abc.apps.googleusercontent.com") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showGoogleConfigDialog = false },
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text(strings.close)
                        }
                        Button(
                            onClick = {
                                onSaveGoogleWebClientId(clientIdInput.trim())
                                showGoogleConfigDialog = false
                            },
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text("Save")
                        }
                    }
                }
            }
        }
    }

    if (showQuickTokenDialog) {
        Dialog(onDismissRequest = { showQuickTokenDialog = false }) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.25.dp, AppTheme.colors.headerAccent.copy(alpha = 0.7f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.tokenSectionTitle,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        IconButton(onClick = { showQuickTokenDialog = false }, modifier = Modifier.size(36.dp)) {
                            Icon(Icons.Rounded.Close, contentDescription = strings.close)
                        }
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = generatedAccessToken.ifBlank { strings.tokenEmptyHint },
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            modifier = Modifier.padding(12.dp)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onGenerateToken,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.size(4.dp))
                            Text(strings.generateTokenButton, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(
                            onClick = {
                                if (generatedAccessToken.isNotBlank()) {
                                    clipboard.setText(AnnotatedString(generatedAccessToken))
                                    tokenInput = generatedAccessToken
                                    android.widget.Toast.makeText(context, strings.tokenCopiedToast, android.widget.Toast.LENGTH_SHORT).show()
                                }
                            },
                            enabled = generatedAccessToken.isNotBlank(),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.size(4.dp))
                            Text(strings.copyTokenButton, maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileAvatarBox(
    imagePath: String?,
    fallbackName: String,
    sizeDp: Int = 40,
    onClick: (() -> Unit)? = null
) {
    val file = imagePath?.let { File(it) }?.takeIf { it.exists() && it.isFile }
    val initial = fallbackName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "U"
    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(AppTheme.colors.headerAccent.copy(alpha = 0.22f))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        if (file != null) {
            AsyncImage(
                model = file,
                contentDescription = fallbackName,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                text = initial,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = AppTheme.colors.headerAccent
            )
        }
    }
}

@Composable
private fun GoogleGIcon(modifier: Modifier = Modifier) {
    androidx.compose.foundation.Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = w * 0.2f
        val rect = androidx.compose.ui.geometry.Rect(
            stroke / 2f,
            stroke / 2f,
            w - stroke / 2f,
            h - stroke / 2f
        )
        drawArc(
            color = Color(0xFF4285F4),
            startAngle = -35f,
            sweepAngle = 75f,
            useCenter = false,
            topLeft = rect.topLeft,
            size = rect.size,
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = stroke)
        )
        drawArc(
            color = Color(0xFF34A853),
            startAngle = 40f,
            sweepAngle = 95f,
            useCenter = false,
            topLeft = rect.topLeft,
            size = rect.size,
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = stroke)
        )
        drawArc(
            color = Color(0xFFFBBC05),
            startAngle = 135f,
            sweepAngle = 90f,
            useCenter = false,
            topLeft = rect.topLeft,
            size = rect.size,
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = stroke)
        )
        drawArc(
            color = Color(0xFFEA4335),
            startAngle = 225f,
            sweepAngle = 100f,
            useCenter = false,
            topLeft = rect.topLeft,
            size = rect.size,
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = stroke)
        )
        drawLine(
            color = Color(0xFF4285F4),
            start = androidx.compose.ui.geometry.Offset(w * 0.52f, h * 0.5f),
            end = androidx.compose.ui.geometry.Offset(w - stroke * 0.35f, h * 0.5f),
            strokeWidth = stroke * 0.9f
        )
    }
}
