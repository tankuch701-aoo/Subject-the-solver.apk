package com.example.data.local

import android.content.Context
import android.util.Base64
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.security.SecureRandom
import java.util.concurrent.TimeUnit

data class GoogleSignInProfile(
    val email: String,
    val displayName: String,
    val pictureUrl: String?,
    val emailVerified: Boolean,
    val localPhotoPath: String?
)

sealed class GoogleSignInResult {
    data class Success(val profile: GoogleSignInProfile) : GoogleSignInResult()
    data class MissingConfig(val message: String) : GoogleSignInResult()
    data object Cancelled : GoogleSignInResult()
    data class Error(val message: String) : GoogleSignInResult()
}

object GoogleAuthHelper {

    private val avatarClient = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .followRedirects(false)
        .build()

    private fun randomNonce(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return Base64.encodeToString(bytes, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
    }

    fun resolveWebClientId(overrideClientId: String = ""): String {
        val cleanOverride = overrideClientId.trim()
        if (cleanOverride.endsWith(".apps.googleusercontent.com")) return cleanOverride
        // Check generated BuildConfig field dynamically so builds succeed even when GOOGLE_WEB_CLIENT_ID is empty
        return runCatching {
            val clazz = Class.forName("com.example.BuildConfig")
            val field = clazz.getDeclaredField("GOOGLE_WEB_CLIENT_ID")
            val value = (field.get(null) as? String)?.trim().orEmpty()
            if (value.endsWith(".apps.googleusercontent.com")) value else ""
        }.getOrDefault("")
    }

    suspend fun signInWithGoogle(
        activityContext: Context,
        webClientIdOverride: String = ""
    ): GoogleSignInResult {
        val clientId = resolveWebClientId(webClientIdOverride)
        if (clientId.isEmpty()) {
            return GoogleSignInResult.MissingConfig(
                "Google Sign-In requires a Web OAuth Client ID (GOOGLE_WEB_CLIENT_ID in AI Studio Secrets or enter it in the Google setup dialog)."
            )
        }

        return try {
            val credentialManager = CredentialManager.create(activityContext)
            val option = GetSignInWithGoogleOption.Builder(clientId)
                .setNonce(randomNonce())
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(option)
                .build()
            val response = credentialManager.getCredential(
                request = request,
                context = activityContext
            )
            val cred = response.credential
            if (cred is CustomCredential &&
                cred.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleCred = GoogleIdTokenCredential.createFrom(cred.data)
                val email = googleCred.id.trim().lowercase()
                if (email.isBlank() || !email.contains('@')) {
                    return GoogleSignInResult.Error("Google account did not return a valid email address.")
                }
                val jwtVerified = parseEmailVerifiedFromJwt(googleCred.idToken)
                val name = googleCred.displayName?.trim().takeUnless { it.isNullOrBlank() }
                    ?: email.substringBefore('@')
                val picUrl = googleCred.profilePictureUri?.toString()
                    ?.takeIf { it.startsWith("https://", ignoreCase = true) }
                val cachedPhoto = if (picUrl != null) downloadGoogleAvatar(activityContext, picUrl) else null

                GoogleSignInResult.Success(
                    GoogleSignInProfile(
                        email = email,
                        displayName = name,
                        pictureUrl = picUrl,
                        emailVerified = jwtVerified,
                        localPhotoPath = cachedPhoto
                    )
                )
            } else {
                GoogleSignInResult.Error("Unexpected credential type received from Google.")
            }
        } catch (_: GetCredentialCancellationException) {
            GoogleSignInResult.Cancelled
        } catch (_: NoCredentialException) {
            GoogleSignInResult.Error("No Google account found on this device. Add a Google account in device Settings and try again.")
        } catch (e: GetCredentialException) {
            GoogleSignInResult.Error(e.errorMessage?.toString() ?: "Google Sign-In failed on this device.")
        } catch (e: Exception) {
            GoogleSignInResult.Error(e.localizedMessage ?: "Unable to start Google Sign-In.")
        }
    }

    internal fun parseEmailVerifiedFromJwt(idToken: String): Boolean {
        val parts = idToken.split('.')
        if (parts.size < 2) return false
        return runCatching {
            val decoded = Base64.decode(parts[1], Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
            val json = JSONObject(String(decoded, Charsets.UTF_8))
            val exp = json.optLong("exp", 0L)
            val nowSec = System.currentTimeMillis() / 1000L
            val notExpired = exp == 0L || exp > nowSec - 60L
            notExpired && json.optBoolean("email_verified", true)
        }.getOrDefault(false)
    }

    private suspend fun downloadGoogleAvatar(context: Context, httpsUrl: String): String? = withContext(Dispatchers.IO) {
        if (!httpsUrl.startsWith("https://", ignoreCase = true)) return@withContext null
        runCatching {
            val host = java.net.URI(httpsUrl).host?.lowercase().orEmpty()
            if (!host.endsWith("googleusercontent.com") && !host.endsWith("google.com")) return@withContext null
            val req = Request.Builder().url(httpsUrl).get().build()
            avatarClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@withContext null
                val body = resp.body?.bytes() ?: return@withContext null
                if (body.size > 2_000_000) return@withContext null
                val dir = File(context.filesDir, "avatars")
                if (!dir.exists()) dir.mkdirs()
                val out = File(dir, "google_avatar_${System.currentTimeMillis()}.jpg")
                FileOutputStream(out).use { it.write(body) }
                out.absolutePath
            }
        }.getOrNull()
    }
}
