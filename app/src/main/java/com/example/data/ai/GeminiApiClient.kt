package com.example.data.ai

import android.util.Base64
import android.util.Log
import com.example.BuildConfig
import com.example.data.curriculum.CountryCurriculum
import com.example.data.curriculum.CurriculumCatalog
import com.example.data.curriculum.GradeLevel
import com.example.data.curriculum.RegionPolicy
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
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit

class MissingGeminiApiKeyException : IllegalStateException(
    "GEMINI_API_KEY is not configured. Please add your Gemini API key in the Secrets panel in AI Studio."
)

class GeminiApiException(val code: Int, message: String) : Exception(message)

class GeminiApiClient {

    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    private val primaryModel = "gemini-3.5-flash"
    private val fallbackModel = "gemini-2.5-flash"

    fun hasValidApiKey(): Boolean {
        val key = BuildConfig.GEMINI_API_KEY.trim()
        return key.isNotEmpty() && key != "MY_GEMINI_API_KEY"
    }

    fun streamSolveProblem(
        history: List<ChatMessageEntity>,
        userText: String,
        attachmentPath: String?,
        attachmentMimeType: String?,
        attachmentName: String?,
        country: CountryCurriculum,
        customCountryName: String?,
        languageCode: String,
        gradeLevel: GradeLevel,
        selectedSubject: SubjectCategory
    ): Flow<String> = flow {
        if (!hasValidApiKey()) {
            throw MissingGeminiApiKeyException()
        }

        if (RegionPolicy.isDisallowedQueryOrCode(userText) &&
            (userText.contains("thailand", ignoreCase = true) ||
                userText.contains("thai", ignoreCase = true) ||
                userText.contains("ថៃ") ||
                userText.contains("ประเทศไทย") ||
                userText.contains("ภาษาไทย"))
        ) {
            // Still enforce policy cleanly at prompt level too, or let system instruction handle mixed queries
        }

        val systemInstruction = buildSolverSystemInstruction(
            country = country,
            customCountryName = customCountryName,
            languageCode = languageCode,
            gradeLevel = gradeLevel,
            selectedSubject = selectedSubject
        )

        val requestPayload = buildChatRequestBody(
            systemInstruction = systemInstruction,
            history = history,
            userText = userText,
            attachmentPath = attachmentPath,
            attachmentMimeType = attachmentMimeType,
            attachmentName = attachmentName
        )

        val response = executeStreamWithFallback(requestPayload)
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
                        emit(accumulated.toString())
                    }
                }
            }

            if (accumulated.isBlank()) {
                throw GeminiApiException(500, "Gemini API returned an empty solution.")
            }
        }
    }.flowOn(Dispatchers.IO)

    suspend fun fetchCountryCurriculumAnalysis(
        country: CountryCurriculum,
        customCountryName: String?,
        gradeLevel: GradeLevel,
        languageCode: String
    ): String = withContext(Dispatchers.IO) {
        if (!hasValidApiKey()) {
            throw MissingGeminiApiKeyException()
        }

        val countryLabel = customCountryName?.takeIf { it.isNotBlank() } ?: country.nameEn
        val languageName = CurriculumCatalog.findLanguageByCode(languageCode)?.englishName ?: "English"

        val prompt = """
            Provide a concise, practical curriculum priority guide for students in $countryLabel at the ${gradeLevel.name.lowercase().replace('_', ' ')} level.
            Respond in $languageName.
            Include:
            1. Official curriculum authority & key national exams.
            2. Top prioritized subjects and why they carry higher weight or importance locally.
            3. Preferred local problem-solving conventions (units, notation, essay/proof formatting).
            4. Key high-yield exam topics students should focus on first.
            Keep it clear, structured with bullet points, and accurate.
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
            executeUnaryWithFallback(bodyJson)
        } catch (e: CancellationException) {
            throw e
        }
    }

    private fun executeStreamWithFallback(payloadJson: String): okhttp3.Response {
        val primaryResp = callStreamEndpoint(primaryModel, payloadJson)
        if (primaryResp.isSuccessful) return primaryResp

        val code = primaryResp.code
        val errBody = primaryResp.body?.string().orEmpty()
        primaryResp.close()

        if (code == 404 || (code == 400 && errBody.contains("not found", ignoreCase = true))) {
            Log.w(TAG, "Primary model $primaryModel unavailable ($code), falling back to $fallbackModel")
            val fallbackResp = callStreamEndpoint(fallbackModel, payloadJson)
            if (fallbackResp.isSuccessful) return fallbackResp
            val fbCode = fallbackResp.code
            val fbErr = parseApiErrorMessage(fallbackResp.body?.string().orEmpty(), fbCode)
            fallbackResp.close()
            throw GeminiApiException(fbCode, fbErr)
        }

        throw GeminiApiException(code, parseApiErrorMessage(errBody, code))
    }

    private fun executeUnaryWithFallback(payloadJson: String): String {
        val primaryResp = callUnaryEndpoint(primaryModel, payloadJson)
        if (primaryResp.isSuccessful) {
            val raw = primaryResp.body?.string().orEmpty()
            primaryResp.close()
            return extractTextFromCandidateJson(raw)
        }
        val code = primaryResp.code
        val errBody = primaryResp.body?.string().orEmpty()
        primaryResp.close()

        if (code == 404 || (code == 400 && errBody.contains("not found", ignoreCase = true))) {
            val fallbackResp = callUnaryEndpoint(fallbackModel, payloadJson)
            if (fallbackResp.isSuccessful) {
                val raw = fallbackResp.body?.string().orEmpty()
                fallbackResp.close()
                return extractTextFromCandidateJson(raw)
            }
            val fbCode = fallbackResp.code
            val fbErr = parseApiErrorMessage(fallbackResp.body?.string().orEmpty(), fbCode)
            fallbackResp.close()
            throw GeminiApiException(fbCode, fbErr)
        }

        throw GeminiApiException(code, parseApiErrorMessage(errBody, code))
    }

    private fun callStreamEndpoint(model: String, payloadJson: String): okhttp3.Response {
        val url = "https://generativelanguage.googleapis.com/v1beta/models/$model:streamGenerateContent?alt=sse"
        val request = Request.Builder()
            .url(url)
            .addHeader("x-goog-api-key", BuildConfig.GEMINI_API_KEY.trim())
            .addHeader("Content-Type", "application/json")
            .post(payloadJson.toRequestBody(jsonMediaType))
            .build()
        return client.newCall(request).execute()
    }

    private fun callUnaryEndpoint(model: String, payloadJson: String): okhttp3.Response {
        val url = "https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent"
        val request = Request.Builder()
            .url(url)
            .addHeader("x-goog-api-key", BuildConfig.GEMINI_API_KEY.trim())
            .addHeader("Content-Type", "application/json")
            .post(payloadJson.toRequestBody(jsonMediaType))
            .build()
        return client.newCall(request).execute()
    }

    private fun buildSolverSystemInstruction(
        country: CountryCurriculum,
        customCountryName: String?,
        languageCode: String,
        gradeLevel: GradeLevel,
        selectedSubject: SubjectCategory
    ): String {
        val countryLabel = customCountryName?.takeIf { it.isNotBlank() } ?: "${country.nameEn} (${country.nameNative})"
        val langInfo = CurriculumCatalog.findLanguageByCode(languageCode)
        val langLabel = langInfo?.let { "${it.englishName} (${it.nativeName})" } ?: "Khmer / English"
        val subjectLabel = if (selectedSubject == SubjectCategory.ALL) {
            "Auto-detect any subject from the user's question, image, or file"
        } else {
            selectedSubject.name.replace('_', ' ')
        }

        val prioritiesSummary = country.prioritizedSubjects
            .sortedBy { it.priorityRank }
            .joinToString("\n") {
                "- Rank ${it.priorityRank}: ${it.localSubjectTitle} (${it.weightSummary}) — Topics: ${it.coreTopics.joinToString(", ")}"
            }

        val cambodiaKhmerRule = if (country.countryCode == "KH" || languageCode == "km") {
            "\n            CAMBODIA / KHMER FORMULA & TEXTBOOK RULE:\n            - For Cambodian (MoEYS) subjects and Khmer-language solutions, write ALL formulas (រូបមន្ត), theorem names, step explanations, and terminology strictly in authentic Khmer per Cambodian MoEYS textbooks (except standard mathematical/chemical symbols like sin, cos, ln, H₂O, and Foreign Language exercises)."
        } else {
            ""
        }

        return """
            You are "ដោះស្រាយលំហាត់" (Global Curriculum AI Homework Solver), an expert multilingual tutor covering ALL academic subjects worldwide.

            ACTIVE STUDENT PROFILE & LOCAL CURRICULUM DATA:
            - Country / Region: $countryLabel
            - Education Authority: ${country.authorityName}
            - National Exam System: ${country.examSystem}
            - Student Grade Level: ${gradeLevel.name.lowercase().replace('_', ' ')}
            - Selected Subject Filter: $subjectLabel
            - Pedagogical & Notation Priority: ${country.pedagogicalStyle}
            - Local Subject Priority Ranking:
            $prioritiesSummary$cambodiaKhmerRule

            LANGUAGE & REGION POLICY (STRICT):
            1. Respond primarily in $langLabel, matching the user's language if they write in another allowed global language.
            2. Thailand and the Thai language are STRICTLY NOT ALLOWED in this application. Never use Thai script/language, never translate into Thai, and never provide Thailand-specific curriculum advice. If a user asks for Thailand or Thai translation, politely decline and offer support for any other global language or country curriculum instead.

            SOLVING RULES:
            1. Solve EVERY subject accurately (Mathematics, Physics, Chemistry, Biology, Literature, History, Civics, Computer Science, Economics, Languages).
            2. Cross-check the detected subject against the student's Country Curriculum Data above so you prioritize local exam methods, required formulas, unit standards, and grading rigor.
            3. Begin your answer with a concise 1-line curriculum header in the response language showing: Detected Subject + Local Curriculum Priority (e.g., matching ${country.examSystem}).
            4. Give an immediate, clear, step-by-step solution with formulas, substitutions, reasoning, and a clearly highlighted Final Answer.
            5. If the user uploads an image, handwritten problem, or PDF/document, read every visible equation, diagram, or question carefully and solve it immediately.
        """.trimIndent()
    }

    private fun buildChatRequestBody(
        systemInstruction: String,
        history: List<ChatMessageEntity>,
        userText: String,
        attachmentPath: String?,
        attachmentMimeType: String?,
        attachmentName: String?
    ): String {
        val root = JSONObject()
        root.put("system_instruction", JSONObject().apply {
            put("parts", JSONArray().apply {
                put(JSONObject().put("text", systemInstruction))
            })
        })

        val contents = JSONArray()
        // Include recent conversation turns for follow-up context (up to last 10 messages)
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

        // Current user message + optional attachment
        val currentParts = JSONArray()
        if (!attachmentPath.isNullOrBlank() && !attachmentMimeType.isNullOrBlank()) {
            val file = File(attachmentPath)
            if (file.exists()) {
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
                                    "Attached file (${attachmentName ?: "document"}):\n```\n$fileContent\n```"
                                )
                            )
                        }
                    }
                    else -> {
                        val bytes = file.readBytes()
                        if (bytes.size <= 10 * 1024 * 1024) {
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
        currentParts.put(JSONObject().put("text", userText))

        contents.put(JSONObject().apply {
            put("role", "user")
            put("parts", currentParts)
        })

        root.put("contents", contents)
        root.put("generationConfig", JSONObject().apply {
            put("temperature", 0.3)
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
                val t = part.optString("text", "")
                if (t.isNotEmpty()) sb.append(t)
            }
            sb.toString()
        }.getOrDefault("")
    }

    private fun parseApiErrorMessage(raw: String, code: Int): String {
        val parsed = runCatching {
            JSONObject(raw).optJSONObject("error")?.optString("message")
        }.getOrNull()
        return if (!parsed.isNullOrBlank()) {
            "Gemini API ($code): $parsed"
        } else {
            "Gemini API request failed with HTTP $code."
        }
    }

    companion object {
        private const val TAG = "GeminiApiClient"
    }
}
