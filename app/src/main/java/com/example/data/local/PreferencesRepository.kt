package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.ai.GeminiApiClient
import com.example.data.ai.GeminiModelCatalog
import com.example.data.curriculum.GradeLevel
import com.example.data.curriculum.KhmerEssayLength
import com.example.data.curriculum.RegionPolicy
import com.example.data.curriculum.SubjectCategory
import com.example.ui.theme.AppUiTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "solver_prefs")

data class UserPreferences(
    val countryCode: String,
    val customCountryName: String?,
    val languageCode: String,
    val gradeLevel: GradeLevel,
    val selectedSubject: SubjectCategory,
    val autoSolveOnAttach: Boolean,
    val apiKeyMode: ApiKeyProfileMode,
    val normalGeminiApiKey: String,
    val customGeminiApiKey: String,
    val selectedModelId: String,
    val essayLength: KhmerEssayLength,
    val loggedInUserId: Long?,
    val hideOnboardingTutorial: Boolean,
    val selectedUiTheme: AppUiTheme,
    val drawingModeEnabled: Boolean,
    val christmasBackgroundEnabled: Boolean,
    val generatedAccessToken: String,
    val oauthTokenVerified: Boolean,
    val authUseOAuth: Boolean,
    val pendingUpdateJson: String = "",
    val googleWebClientId: String = ""
) {
    val activeApiKeyInput: String
        get() = when (apiKeyMode) {
            ApiKeyProfileMode.CUSTOM_API_KEY -> customGeminiApiKey
            ApiKeyProfileMode.NORMAL_GEMINI -> normalGeminiApiKey
        }
}

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val COUNTRY_CODE = stringPreferencesKey("country_code")
        val CUSTOM_COUNTRY_NAME = stringPreferencesKey("custom_country_name")
        val LANGUAGE_CODE = stringPreferencesKey("language_code")
        val GRADE_LEVEL = stringPreferencesKey("grade_level")
        val SELECTED_SUBJECT = stringPreferencesKey("selected_subject")
        val AUTO_SOLVE_ON_ATTACH = booleanPreferencesKey("auto_solve_on_attach")
        val API_KEY_MODE = stringPreferencesKey("api_key_profile_mode")
        val NORMAL_GEMINI_API_KEY = stringPreferencesKey("custom_gemini_api_key") // Preserves pre-existing saved normal key
        val CUSTOM_OVERRIDE_API_KEY = stringPreferencesKey("custom_override_api_key")
        val SELECTED_MODEL_ID = stringPreferencesKey("selected_model_id")
        val ESSAY_LENGTH = stringPreferencesKey("khmer_essay_length")
        val LOGGED_IN_USER_ID = longPreferencesKey("logged_in_user_id")
        val HIDE_ONBOARDING_TUTORIAL = booleanPreferencesKey("hide_onboarding_tutorial")
        val UI_THEME_ID = stringPreferencesKey("ui_theme_id")
        val DRAWING_MODE_ENABLED = booleanPreferencesKey("drawing_mode_enabled")
        val CHRISTMAS_BACKGROUND_ENABLED = booleanPreferencesKey("christmas_background_enabled")
        val OAUTH_ACCESS_TOKEN = stringPreferencesKey("oauth_access_token")
        val OAUTH_TOKEN_VERIFIED = booleanPreferencesKey("oauth_token_verified")
        val AUTH_USE_OAUTH = booleanPreferencesKey("auth_use_oauth")
        val PENDING_UPDATE_JSON = stringPreferencesKey("pending_mandatory_update_json")
        val GOOGLE_WEB_CLIENT_ID = stringPreferencesKey("google_web_client_id")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        val rawCountry = prefs[Keys.COUNTRY_CODE] ?: RegionPolicy.resolveSafeDefaultCountryCode()
        val safeCountry = if (RegionPolicy.isDisallowedQueryOrCode(rawCountry)) "KH" else rawCountry

        // Khmer language is permanently active automatically (language switcher removed)
        val safeLang = "km"

        val customCountry = prefs[Keys.CUSTOM_COUNTRY_NAME]?.takeUnless {
            RegionPolicy.isDisallowedQueryOrCode(it)
        }

        val grade = GradeLevel.entries.firstOrNull { it.id == prefs[Keys.GRADE_LEVEL] }
            ?: GradeLevel.UPPER_SECONDARY
        val subject = SubjectCategory.fromId(prefs[Keys.SELECTED_SUBJECT])
        val autoSolve = prefs[Keys.AUTO_SOLVE_ON_ATTACH] ?: true
        val keyMode = ApiKeyProfileMode.fromId(prefs[Keys.API_KEY_MODE])

        val rawNormalKey = prefs[Keys.NORMAL_GEMINI_API_KEY]?.trim().orEmpty()
        val normalApiKey = GeminiApiClient.sanitizeApiKey(ApiKeyCrypto.decrypt(rawNormalKey))

        val rawCustomKey = prefs[Keys.CUSTOM_OVERRIDE_API_KEY]?.trim().orEmpty()
        val customApiKey = GeminiApiClient.sanitizeApiKey(ApiKeyCrypto.decrypt(rawCustomKey))

        val modelId = GeminiModelCatalog.sanitizeOrMigrateModelId(prefs[Keys.SELECTED_MODEL_ID])
        // Khmer subject writing length is permanently locked to Auto mode
        val essayLength = KhmerEssayLength.AUTO
        val loggedInUserId = prefs[Keys.LOGGED_IN_USER_ID]?.takeIf { it > 0L }
        val hideTutorial = prefs[Keys.HIDE_ONBOARDING_TUTORIAL] ?: false
        val uiTheme = AppUiTheme.fromId(prefs[Keys.UI_THEME_ID])
        val drawingMode = prefs[Keys.DRAWING_MODE_ENABLED] ?: true
        val christmasBg = prefs[Keys.CHRISTMAS_BACKGROUND_ENABLED] ?: true

        val rawToken = prefs[Keys.OAUTH_ACCESS_TOKEN]?.trim().orEmpty()
        val generatedToken = OAuthTokenManager.sanitizeToken(ApiKeyCrypto.decrypt(rawToken))
        val tokenVerified = (prefs[Keys.OAUTH_TOKEN_VERIFIED] ?: false) && generatedToken.isNotEmpty()
        val authUseOAuth = prefs[Keys.AUTH_USE_OAUTH] ?: false
        val pendingUpdateJson = prefs[Keys.PENDING_UPDATE_JSON].orEmpty()
        val googleWebClientId = prefs[Keys.GOOGLE_WEB_CLIENT_ID].orEmpty().trim()

        UserPreferences(
            countryCode = safeCountry,
            customCountryName = customCountry,
            languageCode = safeLang,
            gradeLevel = grade,
            selectedSubject = subject,
            autoSolveOnAttach = autoSolve,
            apiKeyMode = keyMode,
            normalGeminiApiKey = normalApiKey,
            customGeminiApiKey = customApiKey,
            selectedModelId = modelId,
            essayLength = essayLength,
            loggedInUserId = loggedInUserId,
            hideOnboardingTutorial = hideTutorial,
            selectedUiTheme = uiTheme,
            drawingModeEnabled = drawingMode,
            christmasBackgroundEnabled = christmasBg,
            generatedAccessToken = generatedToken,
            oauthTokenVerified = tokenVerified,
            authUseOAuth = authUseOAuth,
            pendingUpdateJson = pendingUpdateJson,
            googleWebClientId = googleWebClientId
        )
    }

    suspend fun updateCountry(countryCode: String, customCountryName: String? = null) {
        if (RegionPolicy.isDisallowedQueryOrCode(countryCode) ||
            (!customCountryName.isNullOrBlank() && RegionPolicy.isDisallowedQueryOrCode(customCountryName))
        ) {
            return
        }
        context.dataStore.edit { prefs ->
            prefs[Keys.COUNTRY_CODE] = countryCode
            if (customCountryName.isNullOrBlank()) {
                prefs.remove(Keys.CUSTOM_COUNTRY_NAME)
            } else {
                prefs[Keys.CUSTOM_COUNTRY_NAME] = customCountryName
            }
        }
    }

    suspend fun updateLanguage(languageCode: String) {
        if (RegionPolicy.isDisallowedQueryOrCode(languageCode)) return
        context.dataStore.edit { prefs ->
            prefs[Keys.LANGUAGE_CODE] = "km"
        }
    }

    suspend fun updateGradeLevel(gradeLevel: GradeLevel) {
        context.dataStore.edit { prefs ->
            prefs[Keys.GRADE_LEVEL] = gradeLevel.id
        }
    }

    suspend fun updateSubject(subject: SubjectCategory) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SELECTED_SUBJECT] = subject.id
        }
    }

    suspend fun updateAutoSolve(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.AUTO_SOLVE_ON_ATTACH] = enabled
        }
    }

    suspend fun updateApiKeyMode(mode: ApiKeyProfileMode) {
        context.dataStore.edit { prefs ->
            prefs[Keys.API_KEY_MODE] = mode.id
        }
    }

    suspend fun updateNormalGeminiApiKey(apiKey: String) {
        val cleaned = GeminiApiClient.sanitizeApiKey(apiKey)
        context.dataStore.edit { prefs ->
            if (cleaned.isEmpty()) {
                prefs.remove(Keys.NORMAL_GEMINI_API_KEY)
            } else {
                prefs[Keys.NORMAL_GEMINI_API_KEY] = ApiKeyCrypto.encrypt(cleaned)
            }
        }
    }

    suspend fun updateCustomGeminiApiKey(apiKey: String) {
        val cleaned = GeminiApiClient.sanitizeApiKey(apiKey)
        context.dataStore.edit { prefs ->
            if (cleaned.isEmpty()) {
                prefs.remove(Keys.CUSTOM_OVERRIDE_API_KEY)
            } else {
                prefs[Keys.CUSTOM_OVERRIDE_API_KEY] = ApiKeyCrypto.encrypt(cleaned)
            }
        }
    }

    suspend fun updateSelectedModel(modelId: String) {
        val safeModel = GeminiModelCatalog.sanitizeOrMigrateModelId(modelId)
        context.dataStore.edit { prefs ->
            prefs[Keys.SELECTED_MODEL_ID] = safeModel
        }
    }

    suspend fun updateEssayLength(@Suppress("UNUSED_PARAMETER") length: KhmerEssayLength) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ESSAY_LENGTH] = KhmerEssayLength.AUTO.id
        }
    }

    suspend fun setLoggedInUserId(userId: Long?) {
        context.dataStore.edit { prefs ->
            if (userId == null || userId <= 0L) {
                prefs.remove(Keys.LOGGED_IN_USER_ID)
            } else {
                prefs[Keys.LOGGED_IN_USER_ID] = userId
            }
        }
    }

    suspend fun setHideOnboardingTutorial(hide: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.HIDE_ONBOARDING_TUTORIAL] = hide
        }
    }

    suspend fun updateUiTheme(theme: AppUiTheme) {
        context.dataStore.edit { prefs ->
            prefs[Keys.UI_THEME_ID] = theme.id
        }
    }

    suspend fun updateDrawingModeEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DRAWING_MODE_ENABLED] = enabled
        }
    }

    suspend fun updateChristmasBackgroundEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.CHRISTMAS_BACKGROUND_ENABLED] = enabled
        }
    }

    suspend fun updateGeneratedAccessToken(token: String) {
        val cleaned = OAuthTokenManager.sanitizeToken(token)
        context.dataStore.edit { prefs ->
            if (cleaned.isEmpty()) {
                prefs.remove(Keys.OAUTH_ACCESS_TOKEN)
                prefs[Keys.OAUTH_TOKEN_VERIFIED] = false
            } else {
                prefs[Keys.OAUTH_ACCESS_TOKEN] = ApiKeyCrypto.encrypt(cleaned)
                prefs[Keys.OAUTH_TOKEN_VERIFIED] = false
            }
        }
    }

    suspend fun setOAuthTokenVerified(verified: Boolean, useOAuth: Boolean? = null) {
        context.dataStore.edit { prefs ->
            prefs[Keys.OAUTH_TOKEN_VERIFIED] = verified
            if (useOAuth != null) {
                prefs[Keys.AUTH_USE_OAUTH] = useOAuth
            }
        }
    }

    suspend fun updateAuthUseOAuth(useOAuth: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.AUTH_USE_OAUTH] = useOAuth
        }
    }

    suspend fun updatePendingUpdateJson(json: String?) {
        context.dataStore.edit { prefs ->
            if (json.isNullOrBlank()) {
                prefs.remove(Keys.PENDING_UPDATE_JSON)
            } else {
                prefs[Keys.PENDING_UPDATE_JSON] = json
            }
        }
    }

    suspend fun updateGoogleWebClientId(clientId: String) {
        val clean = clientId.trim()
        context.dataStore.edit { prefs ->
            if (clean.isEmpty()) {
                prefs.remove(Keys.GOOGLE_WEB_CLIENT_ID)
            } else {
                prefs[Keys.GOOGLE_WEB_CLIENT_ID] = clean
            }
        }
    }
}
