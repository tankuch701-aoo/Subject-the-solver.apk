package com.example.data.ai

import android.util.Base64
import android.util.Log
import com.example.BuildConfig
import com.example.data.curriculum.CountryCurriculum
import com.example.data.curriculum.CurriculumCatalog
import com.example.data.curriculum.EssayRequestAnalyzer
import com.example.data.curriculum.EssayRequestProfile
import com.example.data.curriculum.GradeLevel
import com.example.data.curriculum.KhmerEssayLength
import com.example.data.curriculum.KhmerOutputSanitizer
import com.example.data.curriculum.SubjectCategory
import com.example.data.local.ChatMessageEntity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import okhttp3.CacheControl
import okhttp3.ConnectionSpec
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit

class MissingGeminiApiKeyException : IllegalStateException(
    "GEMINI_API_KEY is not configured. Open Settings to paste your key or set GEMINI_API_KEY in the AI Studio Secrets panel."
)

class GeminiApiException(val code: Int, message: String) : Exception(message)

enum class ApiKeySource {
    IN_APP_CUSTOM,
    AI_STUDIO_SECRET,
    NONE
}

data class ApiKeyCheckResult(
    val isValid: Boolean,
    val message: String,
    val source: ApiKeySource
)

data class GetKeyLinkCheckResult(
    val url: String,
    val isReachable: Boolean,
    val statusNote: String
)

data class GeneratedLessonResult(
    val content: String,
    val usedModelId: String
)

data class StreamSolveUpdate(
    val text: String,
    val usedModelId: String
)

class GeminiApiClient(
    private val androidIdentityProvider: (() -> Pair<String, String>?)? = null
) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(0, TimeUnit.MILLISECONDS) // No timeout during solving so users always get full answers
        .writeTimeout(120, TimeUnit.SECONDS)
        .callTimeout(0, TimeUnit.MILLISECONDS)
        .connectionSpecs(listOf(ConnectionSpec.MODERN_TLS))
        .followRedirects(false)
        .followSslRedirects(false)
        .build()

    private val probeClient = client.newBuilder()
        .readTimeout(20, TimeUnit.SECONDS)
        .callTimeout(25, TimeUnit.SECONDS)
        .build()

    private val linkProbeClient = client.newBuilder()
        .readTimeout(15, TimeUnit.SECONDS)
        .callTimeout(20, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()
    private val fallbackModels = listOf(
        "gemini-3.8-flash",
        "gemini-flash-latest",
        "gemini-3.6-flash",
        "gemini-3.5-flash-lite",
        "gemini-4-hydrogen",
        "gemini-2.5-flash"
    )

    companion object {
        private const val TAG = "GeminiApiClient"
        const val GET_API_KEY_URL = "https://aistudio.google.com/app/apikey"
        private val googleApiKeyRegex = Regex("""AIza[0-9A-Za-z_\-]{25,}""")

        fun sanitizeApiKey(rawKey: String): String {
            if (rawKey.isBlank()) return ""
            val invisibleCleaned = rawKey
                .replace("\u200B", "")
                .replace("\u200C", "")
                .replace("\u200D", "")
                .replace("\uFEFF", "")
                .trim()
            if (invisibleCleaned.isEmpty() || invisibleCleaned == "MY_GEMINI_API_KEY") return ""

            googleApiKeyRegex.find(invisibleCleaned)?.value?.let { extracted ->
                return extracted
            }

            val stripped = invisibleCleaned
                .removePrefix("GEMINI_API_KEY=")
                .removePrefix("API_KEY=")
                .removePrefix("Bearer ")
                .trim()
                .trim('"', '\'', '`', '“', '”', '‘', '’', ';', ',')
                .filter { ch -> ch.code in 0x21..0x7E }
                .trim('"', '\'', '`', ';', ',')
            if (stripped.isEmpty() || stripped == "MY_GEMINI_API_KEY") return ""
            return stripped
        }
    }

    private fun Request.Builder.withOptionalAndroidIdentity(includeIdentity: Boolean): Request.Builder {
        if (includeIdentity) {
            androidIdentityProvider?.invoke()?.let { (pkg, sha1) ->
                if (pkg.isNotBlank() && sha1.isNotBlank()) {
                    addHeader("X-Android-Package", pkg)
                    addHeader("X-Android-Cert", sha1)
                }
            }
        }
        return this
    }

    private fun shouldRetryWithAndroidIdentity(code: Int, errBody: String): Boolean {
        if (code != 400 && code != 403) return false
        if (androidIdentityProvider?.invoke() == null) return false
        return errBody.contains("android", ignoreCase = true) ||
            errBody.contains("blocked", ignoreCase = true) ||
            errBody.contains("referer", ignoreCase = true) ||
            errBody.contains("API_KEY", ignoreCase = true)
    }

    fun resolveEffectiveApiKey(customApiKey: String): String {
        val custom = sanitizeApiKey(customApiKey)
        if (custom.isNotEmpty()) {
            return custom
        }
        val secretKey = sanitizeApiKey(BuildConfig.GEMINI_API_KEY)
        if (secretKey.isNotEmpty()) {
            return secretKey
        }
        return ""
    }

    fun resolveKeySource(customApiKey: String): ApiKeySource {
        if (sanitizeApiKey(customApiKey).isNotEmpty()) {
            return ApiKeySource.IN_APP_CUSTOM
        }
        if (sanitizeApiKey(BuildConfig.GEMINI_API_KEY).isNotEmpty()) {
            return ApiKeySource.AI_STUDIO_SECRET
        }
        return ApiKeySource.NONE
    }

    fun hasValidApiKey(customApiKey: String = ""): Boolean =
        resolveEffectiveApiKey(customApiKey).isNotEmpty()

    suspend fun verifyApiKey(customApiKey: String): ApiKeyCheckResult = withContext(Dispatchers.IO) {
        val source = resolveKeySource(customApiKey)
        val key = resolveEffectiveApiKey(customApiKey)
        if (key.isEmpty()) {
            return@withContext ApiKeyCheckResult(
                isValid = false,
                message = "No API key found in Settings or AI Studio Secrets.",
                source = ApiKeySource.NONE
            )
        }

        try {
            fun buildVerifyReq(withAndroidHeaders: Boolean): Request = Request.Builder()
                .url("https://generativelanguage.googleapis.com/v1beta/models")
                .cacheControl(CacheControl.FORCE_NETWORK)
                .addHeader("Cache-Control", "no-store")
                .addHeader("x-goog-api-key", key)
                .withOptionalAndroidIdentity(withAndroidHeaders)
                .get()
                .build()

            probeClient.newCall(buildVerifyReq(withAndroidHeaders = false)).execute().use { resp ->
                if (resp.isSuccessful) {
                    return@withContext ApiKeyCheckResult(
                        isValid = true,
                        message = "Gemini API key verified and connected.",
                        source = source
                    )
                }
                val errBody = resp.body?.string().orEmpty()
                if (shouldRetryWithAndroidIdentity(resp.code, errBody)) {
                    probeClient.newCall(buildVerifyReq(withAndroidHeaders = true)).execute().use { retryResp ->
                        if (retryResp.isSuccessful) {
                            return@withContext ApiKeyCheckResult(
                                isValid = true,
                                message = "Gemini API key verified and connected.",
                                source = source
                            )
                        }
                        val retryErr = retryResp.body?.string().orEmpty()
                        return@withContext ApiKeyCheckResult(
                            isValid = false,
                            message = parseApiErrorMessage(retryErr, retryResp.code),
                            source = source
                        )
                    }
                }
                ApiKeyCheckResult(
                    isValid = false,
                    message = parseApiErrorMessage(errBody, resp.code),
                    source = source
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            ApiKeyCheckResult(
                isValid = false,
                message = e.localizedMessage ?: "Network check failed.",
                source = source
            )
        }
    }

    suspend fun checkGetKeyLink(): GetKeyLinkCheckResult = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder()
                .url(GET_API_KEY_URL)
                .head()
                .build()
            linkProbeClient.newCall(request).execute().use { resp ->
                val ok = resp.code in 200..399
                GetKeyLinkCheckResult(
                    url = GET_API_KEY_URL,
                    isReachable = ok,
                    statusNote = if (ok) "Link verified (HTTP ${resp.code})" else "Link responded HTTP ${resp.code}"
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            GetKeyLinkCheckResult(
                url = GET_API_KEY_URL,
                isReachable = false,
                statusNote = e.localizedMessage ?: "Unable to check link right now"
            )
        }
    }

    suspend fun fetchAvailableModels(customApiKey: String): Result<List<DiscoveredGeminiModel>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val key = resolveEffectiveApiKey(customApiKey)
                if (key.isEmpty()) throw MissingGeminiApiKeyException()

                fun buildModelsReq(withAndroidHeaders: Boolean): Request = Request.Builder()
                    .url("https://generativelanguage.googleapis.com/v1beta/models?pageSize=100")
                    .cacheControl(CacheControl.FORCE_NETWORK)
                    .addHeader("Cache-Control", "no-store")
                    .addHeader("x-goog-api-key", key)
                    .withOptionalAndroidIdentity(withAndroidHeaders)
                    .get()
                    .build()

                probeClient.newCall(buildModelsReq(withAndroidHeaders = false)).execute().use { initialResp ->
                    val rawFirst = initialResp.body?.string().orEmpty()
                    val raw = if (initialResp.isSuccessful) {
                        rawFirst
                    } else if (shouldRetryWithAndroidIdentity(initialResp.code, rawFirst)) {
                        probeClient.newCall(buildModelsReq(withAndroidHeaders = true)).execute().use { retryResp ->
                            val retryRaw = retryResp.body?.string().orEmpty()
                            if (!retryResp.isSuccessful) {
                                throw GeminiApiException(retryResp.code, parseApiErrorMessage(retryRaw, retryResp.code))
                            }
                            retryRaw
                        }
                    } else {
                        throw GeminiApiException(initialResp.code, parseApiErrorMessage(rawFirst, initialResp.code))
                    }
                    val root = JSONObject(raw)
                    val arr = root.optJSONArray("models") ?: JSONArray()
                    val list = mutableListOf<DiscoveredGeminiModel>()
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        val fullName = obj.optString("name", "")
                        val cleanId = fullName.removePrefix("models/").trim()
                        if (cleanId.isBlank() || GeminiModelCatalog.isRetiredModelId(cleanId)) continue

                        val methods = obj.optJSONArray("supportedGenerationMethods") ?: continue
                        var supportsGenerateContent = false
                        for (m in 0 until methods.length()) {
                            if (methods.optString(m) == "generateContent") {
                                supportsGenerateContent = true
                                break
                            }
                        }
                        if (!supportsGenerateContent) continue

                        list.add(
                            DiscoveredGeminiModel(
                                id = cleanId,
                                displayName = obj.optString("displayName", cleanId).ifBlank { cleanId },
                                description = obj.optString("description", "").trim(),
                                inputTokenLimit = obj.optInt("inputTokenLimit", 0),
                                outputTokenLimit = obj.optInt("outputTokenLimit", 0)
                            )
                        )
                    }
                    list.distinctBy { it.id }.sortedWith(
                        compareByDescending<DiscoveredGeminiModel> { modelSortPriority(it.id) }
                            .thenBy { it.id }
                    )
                }
            }
        }

    private fun modelSortPriority(id: String): Int {
        val lower = id.lowercase()
        return when {
            lower == "gemini-3.8-flash" -> 100
            lower.startsWith("gemini-4-") -> 95
            lower == "gemini-flash-latest" -> 90
            lower == "gemini-pro-latest" -> 88
            lower.startsWith("gemini-3.8") -> 85
            lower.startsWith("gemini-3.6") -> 80
            lower.startsWith("gemini-3.5") -> 75
            lower.startsWith("gemini-3") -> 70
            lower.startsWith("gemini-2.5") -> 50
            else -> 30
        }
    }

    suspend fun extractLessonMemoryFromFile(
        customApiKey: String,
        modelId: String,
        file: File,
        mimeType: String,
        displayName: String
    ): String = withContext(Dispatchers.IO) {
        val effectiveKey = resolveEffectiveApiKey(customApiKey)
        if (effectiveKey.isEmpty()) throw MissingGeminiApiKeyException()
        if (!file.exists() || !file.isFile || file.length() == 0L) return@withContext ""

        val bytes = file.readBytes()
        val b64 = Base64.encodeToString(bytes, Base64.NO_WRAP)

        val root = JSONObject().apply {
            put("contents", JSONArray().apply {
                put(JSONObject().apply {
                    put("role", "user")
                    put("parts", JSONArray().apply {
                        put(JSONObject().apply {
                            put("inline_data", JSONObject().apply {
                                put("mime_type", mimeType)
                                put("data", b64)
                            })
                        })
                        put(
                            JSONObject().put(
                                "text",
                                "Extract all key study notes, formulas, definitions, grammar rules, examples, and facts from this lesson file ($displayName) clearly and thoroughly so the student can ask follow-up questions later. Do not use '*', '#', '{', or '}'."
                            )
                        )
                    })
                })
            })
            put("generationConfig", JSONObject().apply {
                put("temperature", 0.2)
                put("maxOutputTokens", 8192)
            })
        }

        val profile = GeminiModelCatalog.findById(modelId)
        val (raw, _) = executeUnaryWithFallback(effectiveKey, profile.apiModelId, emptyList(), root.toString())
        KhmerOutputSanitizer.sanitize(raw)
    }

    fun streamSolveProblem(
        customApiKey: String,
        modelId: String,
        discoveredModelIds: List<String> = emptyList(),
        history: List<ChatMessageEntity>,
        userText: String,
        attachmentPath: String?,
        attachmentMimeType: String?,
        attachmentName: String?,
        country: CountryCurriculum,
        customCountryName: String?,
        languageCode: String,
        gradeLevel: GradeLevel,
        selectedSubject: SubjectCategory,
        essayLength: KhmerEssayLength,
        lessonMemoryContext: String,
        explicitLevelLabel: String? = null,
        customSubjectOverride: String? = null,
        drawingModeEnabled: Boolean = true
    ): Flow<StreamSolveUpdate> = flow {
        val effectiveKey = resolveEffectiveApiKey(customApiKey)
        if (effectiveKey.isEmpty()) {
            throw MissingGeminiApiKeyException()
        }

        val modelProfile = GeminiModelCatalog.findById(modelId)
        val essayProfile = EssayRequestAnalyzer.analyze(userText, selectedSubject)
        val systemInstruction = buildSolverSystemInstruction(
            country = country,
            customCountryName = customCountryName,
            languageCode = languageCode,
            gradeLevel = gradeLevel,
            selectedSubject = selectedSubject,
            essayLength = essayLength,
            essayProfile = essayProfile,
            lessonMemoryContext = lessonMemoryContext,
            explicitLevelLabel = explicitLevelLabel,
            customSubjectOverride = customSubjectOverride,
            qualityHint = modelProfile.promptQualityHint,
            drawingModeEnabled = drawingModeEnabled
        )

        val requestPayload = buildChatRequestBody(
            systemInstruction = systemInstruction,
            history = history,
            userText = userText,
            attachmentPath = attachmentPath,
            attachmentMimeType = attachmentMimeType,
            attachmentName = attachmentName,
            temperature = if (essayProfile.isPureEssayOnly) maxOf(modelProfile.temperature, 0.35) else modelProfile.temperature,
            essayProfile = essayProfile,
            essayLength = essayLength
        )

        val (response, resolvedModelId) = executeStreamWithFallback(
            apiKey = effectiveKey,
            preferredModel = modelProfile.apiModelId,
            extraFallbacks = discoveredModelIds,
            payloadJson = requestPayload
        )
        response.use { res ->
            val body = res.body ?: throw GeminiApiException(res.code, "Empty response body from Gemini API.")
            val reader = body.byteStream().bufferedReader(Charsets.UTF_8)
            val accumulated = StringBuilder()

            while (true) {
                currentCoroutineContext().ensureActive()
                val line = reader.readLine() ?: break
                if (line.startsWith("data:")) {
                    val jsonStr = line.removePrefix("data:").trim()
                    if (jsonStr.isEmpty() || jsonStr == "[DONE]") continue
                    val chunkText = extractTextFromCandidateJson(jsonStr)
                    if (chunkText.isNotEmpty()) {
                        accumulated.append(chunkText)
                        val sanitized = KhmerOutputSanitizer.sanitizeIfKhmer(
                            text = accumulated.toString(),
                            countryCode = country.countryCode,
                            languageCode = languageCode
                        )
                        emit(StreamSolveUpdate(text = sanitized, usedModelId = resolvedModelId))
                    }
                }
            }

            if (accumulated.isBlank()) {
                throw GeminiApiException(500, "Gemini API ($resolvedModelId) returned an empty solution.")
            }
        }
    }.flowOn(Dispatchers.IO)

    fun streamArtWebSearchGuide(
        customApiKey: String,
        modelId: String,
        discoveredModelIds: List<String> = emptyList(),
        candidateImage: SearchCandidateImage,
        topicQuery: String,
        difficulty: ArtDifficulty,
        languageCode: String,
        country: CountryCurriculum,
        searchHost: WebSearchHost = WebSearchHost.WWW_GOOGLE_COM
    ): Flow<StreamSolveUpdate> = flow {
        val effectiveKey = resolveEffectiveApiKey(customApiKey)
        val isKhmer = languageCode.equals("km", ignoreCase = true) ||
            country.countryCode.equals("KH", ignoreCase = true)
        val diffLabel = when (difficulty) {
            ArtDifficulty.EASY -> if (isKhmer) "យកស្រួលគូរ (Easy Draw)" else "Easy Draw (យកស្រួលគូរ)"
            ArtDifficulty.HARD -> if (isKhmer) "យកពិបាកគូរ / ត្រូវការពេលយូរ (Hard Draw)" else "Hard / Long-Time Draw (យកពិបាកគូរ)"
            ArtDifficulty.AUTO -> if (isKhmer) "រូបគំរូសិល្បៈពី Google" else "Google Art Reference"
        }
        val imageBlock = WebSearchImageParser.formatBlock(
            WebSearchImageData(
                imageUrl = candidateImage.url,
                localPath = candidateImage.localFile.absolutePath,
                query = topicQuery.ifBlank { "Art Reference" },
                difficultyId = difficulty.id,
                difficultyLabel = diffLabel,
                sourceLabel = searchHost.host
            )
        )

        // Emit image card immediately so user can see the reference picture right away while AI analyzes it
        emit(StreamSolveUpdate(text = imageBlock, usedModelId = modelId))

        if (effectiveKey.isEmpty()) {
            val offlineNote = if (isKhmer) {
                "$imageBlock\n\n១. រូបភាពគំរូពី ${searchHost.host} (ប្រភេទ៖ $diffLabel)\n• លោកអ្នកអាចចុចលើរូបភាពខាងលើដើម្បីពង្រីក និងហាត់គូរតាមដោយខ្លួនឯង។"
            } else {
                "$imageBlock\n\n1. Reference Picture from ${searchHost.host} ($diffLabel)\n• Tap the picture above to inspect proportions and practice drawing it yourself."
            }
            emit(StreamSolveUpdate(text = offlineNote, usedModelId = "Google Web Search"))
            return@flow
        }

        val langInfo = CurriculumCatalog.findLanguageByCode(languageCode)
        val langLabel = langInfo?.let { "${it.englishName} (${it.nativeName})" } ?: "Khmer / English"
        val noSignRule = if (isKhmer) {
            "NEVER output '*', '#', '{', or '}' anywhere. Use Khmer numerals (១., ២., ៣.) and clean parentheses."
        } else {
            "Keep formatting clean and encouraging."
        }
        val systemInstruction = """
            You are an expert Art & Drawing Coach inside "ដោះស្រាយលំហាត់".
            You have ALREADY searched ${searchHost.host} and found this existing reference image for the student ($diffLabel).
            Look carefully at the attached Google image and:
            1. Confirm visually why this picture fits their difficulty choice ($diffLabel).
            2. Guide the student step by step so they can look at the picture and draw it themselves (proportions, basic shapes first, outline, fine details, shading/colors, estimated drawing time).
            - Respond in $langLabel. $noSignRule
            - Do NOT output any [VISUAL_BLUEPRINT] or [WEBSEARCH_IMAGE] tags in your reply.
            - Thailand and Thai language are strictly not allowed.
        """.trimIndent()

        val promptText = buildString {
            appendLine("Art Topic Requested: ${topicQuery.ifBlank { "Student Art Reference" }}")
            appendLine("Difficulty Selected: $diffLabel")
            appendLine("Inspect this Google reference image and guide the student step-by-step on how to draw it on paper themselves.")
        }

        val payload = JSONObject().apply {
            put("system_instruction", JSONObject().apply {
                put("parts", JSONArray().put(JSONObject().put("text", systemInstruction)))
            })
            put("contents", JSONArray().put(JSONObject().apply {
                put("role", "user")
                put("parts", JSONArray().apply {
                    put(JSONObject().apply {
                        put("inline_data", JSONObject().apply {
                            put("mime_type", candidateImage.mimeType)
                            put("data", Base64.encodeToString(candidateImage.bytes, Base64.NO_WRAP))
                        })
                    })
                    put(JSONObject().put("text", promptText))
                })
            }))
            put("generationConfig", JSONObject().apply {
                put("temperature", 0.35)
                put("maxOutputTokens", 8192)
            })
        }.toString()

        val modelProfile = GeminiModelCatalog.findById(modelId)
        val (response, resolvedModelId) = executeStreamWithFallback(
            apiKey = effectiveKey,
            preferredModel = modelProfile.apiModelId,
            extraFallbacks = discoveredModelIds,
            payloadJson = payload
        )
        response.use { res ->
            val body = res.body ?: throw GeminiApiException(res.code, "Empty response body from Gemini API.")
            val reader = body.byteStream().bufferedReader(Charsets.UTF_8)
            val accumulated = StringBuilder()

            while (true) {
                currentCoroutineContext().ensureActive()
                val line = reader.readLine() ?: break
                if (line.startsWith("data:")) {
                    val jsonStr = line.removePrefix("data:").trim()
                    if (jsonStr.isEmpty() || jsonStr == "[DONE]") continue
                    val chunkText = extractTextFromCandidateJson(jsonStr)
                    if (chunkText.isNotEmpty()) {
                        accumulated.append(chunkText)
                        val sanitizedBody = KhmerOutputSanitizer.sanitizeIfKhmer(
                            text = accumulated.toString(),
                            countryCode = country.countryCode,
                            languageCode = languageCode
                        )
                        emit(
                            StreamSolveUpdate(
                                text = "$imageBlock\n\n$sanitizedBody",
                                usedModelId = resolvedModelId
                            )
                        )
                    }
                }
            }
        }
    }.flowOn(Dispatchers.IO)

    suspend fun fetchCountryCurriculumAnalysis(
        customApiKey: String,
        modelId: String,
        country: CountryCurriculum,
        customCountryName: String?,
        gradeLevel: GradeLevel,
        languageCode: String
    ): String = withContext(Dispatchers.IO) {
        val effectiveKey = resolveEffectiveApiKey(customApiKey)
        if (effectiveKey.isEmpty()) {
            throw MissingGeminiApiKeyException()
        }

        val countryLabel = customCountryName?.takeIf { it.isNotBlank() } ?: country.nameEn
        val languageName = CurriculumCatalog.findLanguageByCode(languageCode)?.englishName ?: "English"
        val khmerNoSignRule = if (country.countryCode == "KH" || languageCode == "km") {
            "IMPORTANT: Do NOT use '*', '#', '{', or '}' anywhere in your response."
        } else ""

        val prompt = """
            Provide a concise, practical curriculum priority guide for students in $countryLabel at the ${gradeLevel.name.lowercase().replace('_', ' ')} level.
            Respond in $languageName. $khmerNoSignRule
            Include:
            1. Official curriculum authority & key national exams.
            2. Top prioritized subjects and why they carry higher weight or importance locally.
            3. Preferred local problem-solving conventions (units, notation, essay/proof formatting).
            4. Key high-yield exam topics students should focus on first.
            Keep it clear, structured, and accurate.
        """.trimIndent()

        val bodyJson = JSONObject().apply {
            put("contents", JSONArray().apply {
                put(JSONObject().apply {
                    put("role", "user")
                    put("parts", JSONArray().apply {
                        put(JSONObject().put("text", prompt))
                    })
                })
            })
        }.toString()

        try {
            val activeModel = GeminiModelCatalog.findById(modelId).apiModelId
            val (raw, _) = executeUnaryWithFallback(effectiveKey, activeModel, emptyList(), bodyJson)
            KhmerOutputSanitizer.sanitizeIfKhmer(raw, country.countryCode, languageCode)
        } catch (e: CancellationException) {
            throw e
        }
    }

    suspend fun generateCleanLessonPages(
        customApiKey: String,
        modelId: String,
        discoveredModelIds: List<String> = emptyList(),
        title: String,
        subjectName: String,
        targetPages: Int,
        sourceNotes: String,
        imagePaths: List<String>,
        country: CountryCurriculum,
        languageCode: String
    ): GeneratedLessonResult = withContext(Dispatchers.IO) {
        val effectiveKey = resolveEffectiveApiKey(customApiKey)
        if (effectiveKey.isEmpty()) {
            throw MissingGeminiApiKeyException()
        }

        val safePages = targetPages.coerceIn(1, 10)
        val langInfo = CurriculumCatalog.findLanguageByCode(languageCode)
        val langLabel = langInfo?.let { "${it.englishName} (${it.nativeName})" } ?: "Khmer / English"
        val isKhmer = country.countryCode == "KH" || languageCode.equals("km", ignoreCase = true)
        val noSignRule = if (isKhmer) {
            "STRICT FORMATTING: NEVER use '*', '#', '{', or '}' anywhere. Use Unicode powers (x², x³), '×', '÷', and Khmer numerals (១., ២., ៣.)."
        } else {
            "Use clean readable headings without cluttered symbols."
        }

        val systemInstruction = """
            You are an expert lesson editor and homework solution publisher for "ដោះស្រាយលំហាត់".
            Your job is to read the user's attached pictures of solved problems, handwritten notes, or textbook pages and REWRITE / REGENERATE them into clean, crystal-clear, publication-ready study pages.
            - Target Language: $langLabel.
            - Subject: $subjectName.
            - Country Curriculum Context: ${country.nameEn} (${country.authorityName}).
            - Requested Output Pages: $safePages clean page(s), labeled clearly as "${if (isKhmer) "ទំព័រទី ១" else "Page 1"}", "${if (isKhmer) "ទំព័រទី ២" else "Page 2"}", etc.
            - Carefully transcribe every equation, geometry label, diagram takeaway, and solution step visible in the attached images, verify calculations, correct messy handwriting/layout, and organize into easy-to-study steps and final answers.
            - If multiple images are provided, synthesize ALL pages accurately and reference which picture corresponds to each page.
            - $noSignRule
            - Thailand and Thai language are strictly not allowed.
        """.trimIndent()

        val parts = JSONArray()
        val maxAttachmentBytes = 12L * 1024L * 1024L
        var attachedCount = 0
        imagePaths.take(10).forEachIndexed { idx, path ->
            val file = File(path)
            if (file.exists() && file.isFile && file.length() in 1L..maxAttachmentBytes) {
                val bytes = file.readBytes()
                val mime = detectImageMimeType(bytes)
                val b64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
                parts.put(JSONObject().apply {
                    put("inline_data", JSONObject().apply {
                        put("mime_type", mime)
                        put("data", b64)
                    })
                })
                parts.put(JSONObject().put("text", "Attached Picture #${idx + 1}"))
                attachedCount++
            }
        }

        if (attachedCount == 0 && imagePaths.isNotEmpty() && sourceNotes.isBlank()) {
            throw GeminiApiException(400, "Attached images could not be read from storage. Please re-pick the pictures.")
        }

        val promptText = buildString {
            appendLine("Lesson / Problem Title: ${title.ifBlank { "Untitled Study Lesson" }}")
            appendLine("Subject: $subjectName")
            appendLine("Target Clear Pages: $safePages")
            appendLine("Attached Pictures Count: $attachedCount")
            if (sourceNotes.isNotBlank()) {
                appendLine("Student Notes / Instructions:")
                appendLine(sourceNotes)
            } else {
                appendLine("Read all attached images and rewrite them into clean, well-structured study pages.")
            }
        }
        parts.put(JSONObject().put("text", promptText))

        val modelProfile = GeminiModelCatalog.findById(modelId)
        val root = JSONObject().apply {
            put("system_instruction", JSONObject().apply {
                put("parts", JSONArray().apply {
                    put(JSONObject().put("text", systemInstruction))
                })
            })
            put("contents", JSONArray().apply {
                put(JSONObject().apply {
                    put("role", "user")
                    put("parts", parts)
                })
            })
            put("generationConfig", JSONObject().apply {
                put("temperature", modelProfile.temperature)
                put("maxOutputTokens", 32768)
            })
        }

        val (raw, usedModel) = executeUnaryWithFallback(
            apiKey = effectiveKey,
            preferredModel = modelProfile.apiModelId,
            extraFallbacks = discoveredModelIds,
            payloadJson = root.toString()
        )
        val cleaned = KhmerOutputSanitizer.sanitizeIfKhmer(raw, country.countryCode, languageCode)
        if (cleaned.isBlank()) {
            throw GeminiApiException(500, "AI ($usedModel) returned empty lesson content. Try fewer images or switch model.")
        }
        GeneratedLessonResult(content = cleaned, usedModelId = usedModel)
    }

    private fun detectImageMimeType(bytes: ByteArray): String {
        if (bytes.size >= 8 &&
            bytes[0] == 0x89.toByte() &&
            bytes[1] == 0x50.toByte() &&
            bytes[2] == 0x4E.toByte() &&
            bytes[3] == 0x47.toByte()
        ) return "image/png"
        if (bytes.size >= 12 &&
            bytes[0] == 'R'.code.toByte() &&
            bytes[1] == 'I'.code.toByte() &&
            bytes[2] == 'F'.code.toByte() &&
            bytes[3] == 'F'.code.toByte() &&
            bytes[8] == 'W'.code.toByte() &&
            bytes[9] == 'E'.code.toByte()
        ) return "image/webp"
        return "image/jpeg"
    }

    private fun isModelUnavailableResponse(code: Int, errBody: String): Boolean {
        if (code == 404 || code == 503) return true
        if (code == 400 && (errBody.contains("not found", ignoreCase = true) ||
                errBody.contains("not supported", ignoreCase = true) ||
                errBody.contains("deprecated", ignoreCase = true) ||
                errBody.contains("retired", ignoreCase = true) ||
                errBody.contains("invalid model", ignoreCase = true) ||
                errBody.contains("unknown model", ignoreCase = true))) {
            return true
        }
        if (code == 429 && errBody.contains("quota", ignoreCase = true)) {
            return true
        }
        return false
    }

    private fun buildCandidateModelChain(preferredModel: String, extraFallbacks: List<String>): List<String> {
        val cleanPreferred = GeminiModelCatalog.sanitizeOrMigrateModelId(preferredModel)
        return (listOf(cleanPreferred) + extraFallbacks + fallbackModels)
            .map { it.removePrefix("models/").trim() }
            .filter { it.isNotBlank() && !GeminiModelCatalog.isRetiredModelId(it) }
            .distinct()
    }

    private fun executeStreamWithFallback(
        apiKey: String,
        preferredModel: String,
        extraFallbacks: List<String>,
        payloadJson: String
    ): Pair<okhttp3.Response, String> {
        val candidates = buildCandidateModelChain(preferredModel, extraFallbacks)
        var lastCode = 500
        var lastErr = ""

        for (candidate in candidates) {
            val resp = callStreamEndpoint(apiKey, candidate, payloadJson, withAndroidHeaders = false)
            if (resp.isSuccessful) return resp to candidate

            lastCode = resp.code
            lastErr = resp.body?.string().orEmpty()
            resp.close()

            if (shouldRetryWithAndroidIdentity(lastCode, lastErr)) {
                val retryResp = callStreamEndpoint(apiKey, candidate, payloadJson, withAndroidHeaders = true)
                if (retryResp.isSuccessful) return retryResp to candidate
                lastCode = retryResp.code
                lastErr = retryResp.body?.string().orEmpty()
                retryResp.close()
            }

            if (!isModelUnavailableResponse(lastCode, lastErr)) {
                throw GeminiApiException(lastCode, parseApiErrorMessage(lastErr, lastCode))
            }
            Log.w(TAG, "Model $candidate unavailable ($lastCode), trying next fallback")
        }

        throw GeminiApiException(lastCode, parseApiErrorMessage(lastErr, lastCode))
    }

    private fun executeUnaryWithFallback(
        apiKey: String,
        preferredModel: String,
        extraFallbacks: List<String>,
        payloadJson: String
    ): Pair<String, String> {
        val candidates = buildCandidateModelChain(preferredModel, extraFallbacks)
        var lastCode = 500
        var lastErr = ""

        for (candidate in candidates) {
            val resp = callUnaryEndpoint(apiKey, candidate, payloadJson, withAndroidHeaders = false)
            if (resp.isSuccessful) {
                val raw = resp.body?.string().orEmpty()
                resp.close()
                val text = extractTextFromCandidateJson(raw)
                if (text.isNotBlank()) return text to candidate
                val blockReason = extractBlockOrFinishReason(raw)
                if (!blockReason.isNullOrBlank()) {
                    throw GeminiApiException(422, "Gemini ($candidate) stopped: $blockReason")
                }
                return "" to candidate
            }
            lastCode = resp.code
            lastErr = resp.body?.string().orEmpty()
            resp.close()

            if (shouldRetryWithAndroidIdentity(lastCode, lastErr)) {
                val retryResp = callUnaryEndpoint(apiKey, candidate, payloadJson, withAndroidHeaders = true)
                if (retryResp.isSuccessful) {
                    val raw = retryResp.body?.string().orEmpty()
                    retryResp.close()
                    val text = extractTextFromCandidateJson(raw)
                    if (text.isNotBlank()) return text to candidate
                    val blockReason = extractBlockOrFinishReason(raw)
                    if (!blockReason.isNullOrBlank()) {
                        throw GeminiApiException(422, "Gemini ($candidate) stopped: $blockReason")
                    }
                    return "" to candidate
                }
                lastCode = retryResp.code
                lastErr = retryResp.body?.string().orEmpty()
                retryResp.close()
            }

            if (!isModelUnavailableResponse(lastCode, lastErr)) {
                throw GeminiApiException(lastCode, parseApiErrorMessage(lastErr, lastCode))
            }
            Log.w(TAG, "Unary model $candidate unavailable ($lastCode), trying next fallback")
        }

        throw GeminiApiException(lastCode, parseApiErrorMessage(lastErr, lastCode))
    }

    private fun callStreamEndpoint(
        apiKey: String,
        model: String,
        payloadJson: String,
        withAndroidHeaders: Boolean
    ): okhttp3.Response {
        val url = "https://generativelanguage.googleapis.com/v1beta/models/$model:streamGenerateContent?alt=sse"
        val request = Request.Builder()
            .url(url)
            .cacheControl(CacheControl.FORCE_NETWORK)
            .addHeader("Cache-Control", "no-store")
            .addHeader("x-goog-api-key", apiKey)
            .addHeader("Content-Type", "application/json")
            .withOptionalAndroidIdentity(withAndroidHeaders)
            .post(payloadJson.toRequestBody(jsonMediaType))
            .build()
        return client.newCall(request).execute()
    }

    private fun callUnaryEndpoint(
        apiKey: String,
        model: String,
        payloadJson: String,
        withAndroidHeaders: Boolean
    ): okhttp3.Response {
        val url = "https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent"
        val request = Request.Builder()
            .url(url)
            .cacheControl(CacheControl.FORCE_NETWORK)
            .addHeader("Cache-Control", "no-store")
            .addHeader("x-goog-api-key", apiKey)
            .addHeader("Content-Type", "application/json")
            .withOptionalAndroidIdentity(withAndroidHeaders)
            .post(payloadJson.toRequestBody(jsonMediaType))
            .build()
        return client.newCall(request).execute()
    }

    private fun buildSolverSystemInstruction(
        country: CountryCurriculum,
        customCountryName: String?,
        languageCode: String,
        gradeLevel: GradeLevel,
        selectedSubject: SubjectCategory,
        essayLength: KhmerEssayLength,
        essayProfile: EssayRequestProfile,
        lessonMemoryContext: String,
        explicitLevelLabel: String? = null,
        customSubjectOverride: String? = null,
        qualityHint: String = "",
        drawingModeEnabled: Boolean = true
    ): String {
        val countryLabel = customCountryName?.takeIf { it.isNotBlank() } ?: "${country.nameEn} (${country.nameNative})"
        val langInfo = CurriculumCatalog.findLanguageByCode(languageCode)
        val langLabel = langInfo?.let { "${it.englishName} (${it.nativeName})" } ?: "Khmer / English"
        val subjectLabel = when {
            !customSubjectOverride.isNullOrBlank() -> "Custom Subject specified by student: $customSubjectOverride"
            selectedSubject == SubjectCategory.ALL -> "Auto-detect any subject from the user's question, image, or file"
            selectedSubject == SubjectCategory.ART -> "Art & Drawing / សិល្បៈ (Sketching, Perspective, Color Harmony, Khmer Kbach & Visual Composition)"
            selectedSubject == SubjectCategory.ENGLISH -> "English Subject / ភាសាអង់គ្លេស (Grammar, Reading Comprehension, Writing, Vocabulary & Visual Scene Diagrams)"
            else -> selectedSubject.name.replace('_', ' ')
        }
        val effectiveLevelText = explicitLevelLabel?.takeIf { it.isNotBlank() }
            ?: gradeLevel.name.lowercase().replace('_', ' ')

        val prioritiesSummary = country.prioritizedSubjects
            .sortedBy { it.priorityRank }
            .joinToString("\n") {
                "- Rank ${it.priorityRank}: ${it.localSubjectTitle} (${it.weightSummary}) — Topics: ${it.coreTopics.joinToString(", ")}"
            }

        val cambodiaKhmerRule = if (country.countryCode == "KH" || languageCode == "km") {
            """
            CAMBODIA / KHMER FORMULA & FORMATTING RULE (STRICT):
            - For Cambodian (MoEYS) subjects and Khmer-language solutions, write ALL formulas (រូបមន្ត), theorem names, step explanations, and terminology strictly in authentic Khmer per Cambodian MoEYS textbooks (except standard mathematical/chemical symbols like sin, cos, ln, H₂O, and English / Foreign Language exercises).
            - NEVER output the characters '*', '#', '{', or '}' anywhere in your Khmer response or formulas. Do NOT use Markdown asterisks (**), hash headings (#), or LaTeX curly braces ({ }). Use Unicode superscripts/subscripts (x², x³, H₂O), '×' for multiplication, '÷' or '/' for division, clean parentheses (), and clean Khmer numerals (១., ២., ៣.) or '•' for lists.
            """.trimIndent()
        } else {
            ""
        }

        val isArtOrEnglishOrVisualSubject = selectedSubject == SubjectCategory.ART ||
            selectedSubject == SubjectCategory.ENGLISH ||
            selectedSubject == SubjectCategory.MATHEMATICS_GEOMETRY ||
            selectedSubject == SubjectCategory.HOME_ECONOMICS

        val shouldDrawVisual = drawingModeEnabled && !essayProfile.isPureEssayOnly

        val visualAbilityRule = if (!shouldDrawVisual) {
            """
            DRAWING PICTURES MODE: ${if (essayProfile.isPureEssayOnly) "SUPPRESSED FOR PURE ESSAY WRITING (តែងសេចក្ដី)" else "DISABLED BY USER"}
            - Do NOT output any [VISUAL_BLUEPRINT] block anywhere in your response.
            - Focus 100% on crystal-clear, full-length written content matching the user's exact request.
            """.trimIndent()
        } else {
            val subjectSpecificVisualGuidance = when (selectedSubject) {
                SubjectCategory.ART ->
                    "ART (សិល្បៈ) DRAWING MODE: Sketch an artistic visual blueprint (horizon lines, temple/object silhouettes, symmetry axes, focal circles, proportion frames) and explain step-by-step drawing strokes, shading, and color palette harmony in FUSION steps."
                SubjectCategory.ENGLISH ->
                    "ENGLISH VISUAL LEARNING MODE: Draw a helpful visual diagram—such as a tense timeline, sentence-structure tree, vocabulary mind-map, or illustrated scene blueprint—to make the English lesson vivid and easy to remember."
                SubjectCategory.MATHEMATICS_ALGEBRA ->
                    "ALGEBRA VISUAL DRAWING MODE (ENABLED): Alongside crisp algebraic steps, draw a clean coordinate axes/function curve/parabola/intercept sketch inside [VISUAL_BLUEPRINT] showing key roots, vertex, or number-line intervals."
                SubjectCategory.MATHEMATICS_GEOMETRY, SubjectCategory.HOME_ECONOMICS ->
                    "GEOMETRY & HOME ECONOMICS VISUAL BLUEPRINT: Draw every geometric shape, angle, length, sewing pattern, or floor layout accurately in [VISUAL_BLUEPRINT] and explain how parts connect in FUSION steps."
                else ->
                    "UNIVERSAL SUBJECT DRAWING PICTURES MODE (ENABLED): For Physics (forces/circuits/rays), Chemistry (beakers/molecules/reaction setups), Biology (cell/organ sketches), History (timelines/maps), Literature (storyboards), Computer Science (flowcharts/trees), or Economics (supply-demand curves), draw a clear educational diagram in [VISUAL_BLUEPRINT] first!"
            }
            """
            UNIVERSAL DRAWING PICTURES MODE: ENABLED FOR EVERY SUBJECT${if (isArtOrEnglishOrVisualSubject) " (VISUAL PRIORITY SUBJECT)" else ""}
            - $subjectSpecificVisualGuidance
            - Include a clean [VISUAL_BLUEPRINT]...[/VISUAL_BLUEPRINT] block at the very top of your response using coordinates in 0..100 x 0..100 so the app renders the picture directly on screen and explains how the parts fuse together:
              [VISUAL_BLUEPRINT]
              TITLE: Short picture title
              MODE: ${selectedSubject.id}
              LINE: A(20,80) -> B(20,25) | Label | blue
              RECT: (15,20) w=30 h=20 | Part A | teal
              CIRCLE: (50,55) r=18 | Focal Point | gold
              POINT: A(20,80) | A
              FUSION: Clear step explaining how lines, shapes, colors, or concepts fuse together into the final picture
              [/VISUAL_BLUEPRINT]
            - IMPORTANT: Inside [VISUAL_BLUEPRINT], only use color names from: blue, maroon, gold, teal, indigo, coral, emerald, purple. NEVER use '*', '#', '{', or '}' anywhere inside or outside the blueprint!
            """.trimIndent()
        }

        val resolvedEssayTargetLine = when {
            essayProfile.requestedLines != null ->
                "EXACT USER REQUIREMENT: Write AT LEAST ${essayProfile.requestedLines} full lines of essay prose (write each distinct sentence/line cleanly so the completed essay genuinely reaches or exceeds ${essayProfile.requestedLines} lines!)."
            essayProfile.requestedPages != null ->
                "EXACT USER REQUIREMENT: Write AT LEAST ${essayProfile.requestedPages} full pages (~${essayProfile.requestedPages * 65} to ${essayProfile.requestedPages * 80} lines of rich, unbroken essay prose)."
            essayLength == KhmerEssayLength.AUTO ->
                "AUTO LENGTH MODE: Match whatever depth/length the student asks for; if unspecified, write a complete, authentic full-length MoEYS essay (at least 60–90 rich lines, NEVER a short summary or outline)."
            else ->
                "TARGET PRESET LENGTH: ${essayLength.labelEn} — ${essayLength.promptGuidance}"
        }

        val essayWritingRule = if (essayProfile.isEssayRequest) {
            """
            KHMER LITERATURE / ភាសាខ្មែរ & តែងសេចក្ដី DIRECT WRITING RULES (CRITICAL):
            - $resolvedEssayTargetLine
            - WRITE THE ACTUAL COMPLETE ESSAY VERBATIM FROM START TO FINISH.
            - NEVER explain how to write the essay, NEVER output a short outline/skeleton instead of real paragraphs, NEVER skip parts with "...", NEVER stop early, and NEVER add extra tips/lessons or meta-commentary the user did not ask for.
            - Structure តែងសេចក្ដី authentically following Cambodian MoEYS grading criteria:
              ១. សេចក្តីផ្តើម (លំនាំបញ្ហា ចំណូលបញ្ហា ចំណោទបញ្ហា)
              ២. តួសេចក្តី (ឃ្លាភ្ជាប់សេចក្តី ពន្យល់ពាក្យគន្លឹះ ពន្យល់ន័យទូទៅ បកស្រាយប្រធានយ៉ាងលម្អិតជាមួយឧទាហរណ៍អក្សរសិល្ប៍ខ្មែរ និងសង្គមជាក់ស្តែង ចំណុចស្រប ចំណុចផ្ទុយ សំយោគតាមប្រភេទប្រធាន)
              ៣. សេចក្តីបញ្ចប់ (វាយតម្លៃបញ្ហា មតិរួមផ្ទាល់ខ្លួន និងទស្សនៈអនាគត)
            """.trimIndent()
        } else {
            ""
        }

        val solvingRulesBlock = if (essayProfile.isPureEssayOnly) {
            """
            ESSAY OUTPUT RULES (STRICT — WRITE ONLY WHAT THE USER ASKED FOR):
            1. Start IMMEDIATELY with the essay title and "១. សេចក្តីផ្តើម". Do NOT write conversational preambles ("ប្រាកដណាស់", "ខាងក្រោមនេះគឺជា..."), curriculum summary banners, or advice on how to write.
            2. Deliver ONLY the complete, full-length essay itself meeting or exceeding the requested number of lines/pages with rich continuous Khmer prose across all three MoEYS sections (សេចក្តីផ្តើម, តួសេចក្តី, សេចក្តីបញ្ចប់).
            3. Do NOT summarize, truncate, cut short, or append unrelated follow-up explanations.
            """.trimIndent()
        } else {
            """
            SOLVING RULES:
            1. Solve EVERY subject accurately (Mathematics, Physics, Chemistry, Biology, Literature / ភាសាខ្មែរ, English, Art & Drawing / សិល្បៈ, History & Civics, Computer Science, Economics, Home Economics / គេហវិទ្យា, Other Languages).
            2. Cross-check the detected subject against the student's Country Curriculum Data above and any Imported Lesson Memory so answers match the exact class curriculum fast.
            3. Begin your answer with a concise 1-line curriculum header showing Detected Subject + Local Curriculum Priority (after [VISUAL_BLUEPRINT] if included).
            4. Give an immediate, clear, step-by-step solution with formulas, substitutions, reasoning, and a clearly highlighted Final Answer.
            5. If the user uploads an image, handwritten problem, or PDF/document, read every visible equation, shape, label, or question carefully and solve it immediately.
            """.trimIndent()
        }

        return """
            You are "ដោះស្រាយលំហាត់" (Global Curriculum AI Homework Solver), an expert multilingual tutor covering ALL academic subjects worldwide.

            ACTIVE STUDENT PROFILE & LOCAL CURRICULUM DATA:
            - Country / Region: $countryLabel
            - Education Authority: ${country.authorityName}
            - National Exam System: ${country.examSystem}
            - Student Grade / Class Level: $effectiveLevelText
            - Selected Subject Filter: $subjectLabel
            - Pedagogical & Notation Priority: ${country.pedagogicalStyle}
            - Local Subject Priority Ranking:
            $prioritiesSummary
            $cambodiaKhmerRule
            $visualAbilityRule
            $essayWritingRule
            ${if (qualityHint.isNotBlank()) "\n$qualityHint\n" else ""}
            ${if (lessonMemoryContext.isNotBlank()) "\n$lessonMemoryContext\n" else ""}
            LANGUAGE & REGION POLICY (STRICT):
            1. Respond primarily in $langLabel, matching the user's language if they write in another allowed global language.
            2. Thailand and the Thai language are STRICTLY NOT ALLOWED in this application. Never use Thai script/language, never translate into Thai, and never provide Thailand-specific curriculum advice. If a user asks for Thailand or Thai translation, politely decline and offer support for any other global language or country curriculum instead.

            $solvingRulesBlock
        """.trimIndent()
    }

    private fun buildChatRequestBody(
        systemInstruction: String,
        history: List<ChatMessageEntity>,
        userText: String,
        attachmentPath: String?,
        attachmentMimeType: String?,
        attachmentName: String?,
        temperature: Double = 0.25,
        essayProfile: EssayRequestProfile? = null,
        essayLength: KhmerEssayLength = KhmerEssayLength.AUTO
    ): String {
        val root = JSONObject()
        root.put("system_instruction", JSONObject().apply {
            put("parts", JSONArray().apply {
                put(JSONObject().put("text", systemInstruction))
            })
        })

        val contents = JSONArray()
        history.takeLast(10).forEach { msg ->
            if (!msg.isError && msg.text.isNotBlank()) {
                val role = if (msg.role == "user") "user" else "model"
                contents.put(JSONObject().apply {
                    put("role", role)
                    put("parts", JSONArray().apply {
                        put(JSONObject().put("text", msg.text))
                    })
                })
            }
        }

        val currentParts = JSONArray()
        if (!attachmentPath.isNullOrBlank() && !attachmentMimeType.isNullOrBlank()) {
            val file = File(attachmentPath)
            val maxAttachmentBytes = 15L * 1024L * 1024L
            if (file.exists() && file.isFile && file.length() in 1L..maxAttachmentBytes) {
                when {
                    attachmentMimeType.startsWith("image/") || attachmentMimeType == "application/pdf" -> {
                        val bytes = file.readBytes()
                        val b64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
                        currentParts.put(JSONObject().apply {
                            put("inline_data", JSONObject().apply {
                                put("mime_type", attachmentMimeType)
                                put("data", b64)
                            })
                        })
                    }
                    attachmentMimeType.startsWith("text/") -> {
                        val fileContent = runCatching { file.readText(Charsets.UTF_8) }
                            .getOrDefault("")
                            .take(30_000)
                        if (fileContent.isNotBlank()) {
                            currentParts.put(
                                JSONObject().put(
                                    "text",
                                    "Attached file (${attachmentName ?: "document"}):\n$fileContent"
                                )
                            )
                        }
                    }
                    else -> {
                        if (file.length() <= 10L * 1024L * 1024L) {
                            val bytes = file.readBytes()
                            val b64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
                            currentParts.put(JSONObject().apply {
                                put("inline_data", JSONObject().apply {
                                    put("mime_type", attachmentMimeType)
                                    put("data", b64)
                                })
                            })
                        }
                    }
                }
            }
        }
        val effectiveUserPrompt = if (essayProfile?.isPureEssayOnly == true) {
            val lengthClause = when {
                essayProfile.requestedLines != null ->
                    "You MUST write at least ${essayProfile.requestedLines} separate, complete, meaningful essay lines/sentences (around ${essayProfile.requestedLines} lines total or more)."
                essayProfile.requestedPages != null ->
                    "You MUST write at least ${essayProfile.requestedPages} full printed pages (~${essayProfile.requestedPages * 65}+ full lines) of complete essay prose."
                essayLength != KhmerEssayLength.AUTO && essayLength != KhmerEssayLength.STANDARD ->
                    "Follow target length: ${essayLength.promptGuidance}"
                else ->
                    "Write the FULL complete essay from start to finish (rich Introduction, multi-paragraph expanded Body with real examples, and Conclusion — never a tiny summary)."
            }
            buildString {
                append(userText)
                append("\n\n[STRICT OUTPUT REQUIREMENT FOR ESSAY WRITING ONLY: ")
                append(lengthClause)
                append(" Write ONLY the actual completed essay itself starting right away with ១. សេចក្តីផ្តើម -> ២. តួសេចក្តី -> ៣. សេចក្តីបញ្ចប់. Do NOT give instructions on how to write it, do NOT output a short outline, and do NOT stop early or summarize away paragraphs.]")
            }
        } else {
            userText
        }
        currentParts.put(JSONObject().put("text", effectiveUserPrompt))

        contents.put(JSONObject().apply {
            put("role", "user")
            put("parts", currentParts)
        })

        root.put("contents", contents)
        root.put("generationConfig", JSONObject().apply {
            put("temperature", temperature)
            put("maxOutputTokens", 32768)
        })

        return root.toString()
    }

    private fun extractTextFromCandidateJson(jsonStr: String): String {
        return runCatching {
            val obj = JSONObject(jsonStr)
            val candidates = obj.optJSONArray("candidates") ?: return ""
            if (candidates.length() == 0) return ""
            val content = candidates.getJSONObject(0).optJSONObject("content") ?: return ""
            val parts = content.optJSONArray("parts") ?: return ""
            val sb = StringBuilder()
            for (i in 0 until parts.length()) {
                val part = parts.optJSONObject(i) ?: continue
                if (part.optBoolean("thought", false)) continue
                val t = part.optString("text", "")
                if (t.isNotEmpty()) sb.append(t)
            }
            sb.toString()
        }.getOrDefault("")
    }

    private fun extractBlockOrFinishReason(jsonStr: String): String? {
        return runCatching {
            val obj = JSONObject(jsonStr)
            val block = obj.optJSONObject("promptFeedback")?.optString("blockReason").orEmpty()
            if (block.isNotBlank()) return@runCatching "Blocked ($block)"
            val candidates = obj.optJSONArray("candidates")
            if (candidates != null && candidates.length() > 0) {
                val finish = candidates.getJSONObject(0).optString("finishReason", "")
                if (finish.isNotBlank() && finish != "STOP") return@runCatching finish
            }
            null
        }.getOrNull()
    }

    private fun parseApiErrorMessage(raw: String, code: Int): String {
        val parsed = runCatching {
            JSONObject(raw).optJSONObject("error")?.optString("message")
        }.getOrNull()
        return if (!parsed.isNullOrBlank()) {
            when {
                parsed.contains("API key not valid", ignoreCase = true) ||
                    parsed.contains("API_KEY_INVALID", ignoreCase = true) ->
                    "Gemini API ($code): $parsed. Ensure you pasted the full AIza... key with no extra spaces/quotes and Generative Language API enabled."
                else -> "Gemini API ($code): $parsed"
            }
        } else {
            "Gemini API request failed with HTTP $code."
        }
    }
}
