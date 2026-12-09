package com.example.data.ai

import android.content.Context
import android.util.Base64
import android.util.Log
import com.example.data.curriculum.RegionPolicy
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.ConnectionSpec
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.URLEncoder
import java.util.UUID
import java.util.concurrent.TimeUnit

enum class WebSearchHost(
    val host: String,
    val baseUrl: String,
    val labelKm: String,
    val labelEn: String
) {
    WWW_GOOGLE_COM(
        host = "www.google.com",
        baseUrl = "https://www.google.com",
        labelKm = "www.google.com (លំនាំដើម)",
        labelEn = "www.google.com (Default)"
    ),
    GOOGLE_COM(
        host = "google.com",
        baseUrl = "https://google.com",
        labelKm = "google.com (ខ្លី / Direct)",
        labelEn = "google.com (Direct)"
    );

    companion object {
        fun fromHost(raw: String?): WebSearchHost {
            val clean = raw?.trim()?.lowercase()
                ?.removePrefix("https://")
                ?.removePrefix("http://")
                ?.trimEnd('/')
            return entries.firstOrNull { it.host.equals(clean, ignoreCase = true) }
                ?: WWW_GOOGLE_COM
        }
    }
}

enum class ArtDifficulty(val id: String, val labelEn: String, val labelKm: String) {
    EASY("easy", "Easy Draw", "យកស្រួលគូរ"),
    HARD("hard", "Hard / Long-Time Draw", "យកពិបាកគូរ"),
    AUTO("auto", "Art Reference", "រូបគំរូគូរ")
}

data class WebSearchImageData(
    val imageUrl: String,
    val localPath: String,
    val query: String,
    val difficultyId: String,
    val difficultyLabel: String,
    val sourceLabel: String
)

data class ParsedWebSearchSolution(
    val imageCard: WebSearchImageData?,
    val textWithoutCard: String
)

object WebSearchImageParser {
    private val blockRegex = Regex(
        """\[WEBSEARCH_IMAGE]\s*(.*?)\s*\[/WEBSEARCH_IMAGE]""",
        setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE)
    )

    fun parse(rawText: String): ParsedWebSearchSolution {
        val match = blockRegex.find(rawText)
            ?: return ParsedWebSearchSolution(imageCard = null, textWithoutCard = rawText)

        val blockBody = match.groupValues[1]
        var url = ""
        var localPath = ""
        var query = ""
        var difficultyId = "auto"
        var difficultyLabel = "Art Reference"
        var sourceLabel = "www.google.com"

        blockBody.lines().forEach { line ->
            val trimmed = line.trim()
            when {
                trimmed.startsWith("URL:", ignoreCase = true) ->
                    url = trimmed.substringAfter(":").trim()
                trimmed.startsWith("LOCAL_PATH:", ignoreCase = true) ->
                    localPath = trimmed.substringAfter(":").trim()
                trimmed.startsWith("QUERY:", ignoreCase = true) ->
                    query = trimmed.substringAfter(":").trim()
                trimmed.startsWith("DIFFICULTY_ID:", ignoreCase = true) ->
                    difficultyId = trimmed.substringAfter(":").trim().lowercase()
                trimmed.startsWith("DIFFICULTY_LABEL:", ignoreCase = true) ->
                    difficultyLabel = trimmed.substringAfter(":").trim()
                trimmed.startsWith("SOURCE:", ignoreCase = true) ->
                    sourceLabel = trimmed.substringAfter(":").trim()
            }
        }

        val cleanedText = rawText.replace(match.value, "").trim()
        val card = if (url.isNotBlank() || localPath.isNotBlank()) {
            WebSearchImageData(
                imageUrl = url,
                localPath = localPath,
                query = query,
                difficultyId = difficultyId,
                difficultyLabel = difficultyLabel,
                sourceLabel = sourceLabel.ifBlank { "www.google.com" }
            )
        } else {
            null
        }
        return ParsedWebSearchSolution(imageCard = card, textWithoutCard = cleanedText)
    }

    fun formatBlock(data: WebSearchImageData): String = buildString {
        appendLine("[WEBSEARCH_IMAGE]")
        appendLine("URL: ${data.imageUrl}")
        appendLine("LOCAL_PATH: ${data.localPath}")
        appendLine("QUERY: ${data.query}")
        appendLine("DIFFICULTY_ID: ${data.difficultyId}")
        appendLine("DIFFICULTY_LABEL: ${data.difficultyLabel}")
        appendLine("SOURCE: ${data.sourceLabel}")
        append("[/WEBSEARCH_IMAGE]")
    }
}

data class SearchCandidateImage(
    val url: String,
    val localFile: File,
    val mimeType: String,
    val bytes: ByteArray
)

class GoogleArtImageSearcher(private val context: Context) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(18, TimeUnit.SECONDS)
        .callTimeout(25, TimeUnit.SECONDS)
        .connectionSpecs(listOf(ConnectionSpec.MODERN_TLS))
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    companion object {
        private const val TAG = "GoogleArtImageSearcher"
        private const val DESKTOP_UA =
            "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36"

        fun buildGoogleSearchQuery(cleanTopic: String, difficulty: ArtDifficulty): String {
            val base = cleanTopic.trim().ifBlank { "art landscape flower temple" }
            val modifier = when (difficulty) {
                ArtDifficulty.EASY -> "easy simple step by step pencil drawing sketch"
                ArtDifficulty.HARD -> "detailed realistic intricate fine art drawing"
                ArtDifficulty.AUTO -> "drawing reference illustration art"
            }
            return "$base $modifier"
        }

        fun extractCandidateImageUrlsFromHtml(html: String): List<String> {
            if (html.isBlank()) return emptyList()
            val found = LinkedHashSet<String>()

            // 1. Direct full-resolution image URLs inside Google Images JSON payloads
            val fullImgRegex = Regex(
                """https://[^\s"'<>\\]+\.(?:jpg|jpeg|png|webp)(?:\?[^\s"'<>\\]*)?""",
                RegexOption.IGNORE_CASE
            )
            fullImgRegex.findAll(html).forEach { match ->
                val raw = unescapeJsonUrl(match.value)
                if (isSafeCandidateUrl(raw) && !raw.contains("gstatic.com/images") &&
                    !raw.contains("google.com/images/branding")
                ) {
                    found += raw
                }
            }

            // 2. Google hosted encrypted thumbnail URLs (very reliable fallback without hotlink blocks)
            val gstaticRegex = Regex(
                """https://encrypted-tbn\d+\.gstatic\.com/images\?[^\s"'<>\\]+""",
                RegexOption.IGNORE_CASE
            )
            gstaticRegex.findAll(html).forEach { match ->
                val raw = unescapeJsonUrl(match.value)
                if (isSafeCandidateUrl(raw)) {
                    found += raw
                }
            }

            return found.take(18)
        }

        private fun unescapeJsonUrl(raw: String): String {
            return raw
                .replace("\\u003d", "=")
                .replace("\\u0026", "&")
                .replace("\\u002F", "/")
                .replace("\\/", "/")
                .replace("&amp;", "&")
                .trimEnd(',', '"', '\'', '\\', ']')
        }

        private fun isSafeCandidateUrl(url: String): Boolean {
            if (!url.startsWith("https://", ignoreCase = true)) return false
            if (url.length > 600) return false
            val lower = url.lowercase()
            if (lower.contains("favicon") || lower.contains("logo") || lower.contains("sprite")) return false
            if (RegionPolicy.isDisallowedQueryOrCode(lower)) return false
            return true
        }
    }

    suspend fun searchAndSelectReferenceImage(
        rawQuery: String,
        difficulty: ArtDifficulty,
        isKhmer: Boolean,
        customApiKey: String,
        geminiClient: GeminiApiClient,
        searchHost: WebSearchHost = WebSearchHost.WWW_GOOGLE_COM
    ): Result<SearchCandidateImage> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanedTopic = rawQuery.trim().ifBlank {
                if (isKhmer) "ផ្កា ឬ ទេសភាព" else "landscape sketch"
            }
            if (RegionPolicy.isDisallowedQueryOrCode(cleanedTopic)) {
                throw IllegalArgumentException("This region or language is not permitted.")
            }

            val searchQuery = buildGoogleSearchQuery(cleanedTopic, difficulty)
            val encodedQ = URLEncoder.encode(searchQuery, "UTF-8")
            val googleUrl = "${searchHost.baseUrl}/search?tbm=isch&safe=active&hl=en&q=$encodedQ"

            val searchReq = Request.Builder()
                .url(googleUrl)
                .header("User-Agent", DESKTOP_UA)
                .header("Accept", "text/html,application/xhtml+xml")
                .header("Accept-Language", "en-US,en;q=0.9,km;q=0.8")
                .get()
                .build()

            val html = client.newCall(searchReq).execute().use { resp ->
                if (!resp.isSuccessful) {
                    throw IllegalStateException("Google search (${searchHost.host}) returned HTTP ${resp.code}.")
                }
                resp.body?.string().orEmpty()
            }

            val urls = extractCandidateImageUrlsFromHtml(html)
            if (urls.isEmpty()) {
                throw IllegalStateException("No matching images found on ${searchHost.host} for \"$cleanedTopic\".")
            }

            val artCacheDir = File(context.filesDir, "art_refs").apply { mkdirs() }
            val downloaded = mutableListOf<SearchCandidateImage>()

            for (url in urls) {
                if (downloaded.size >= 4) break
                runCatching {
                    val imgReq = Request.Builder()
                        .url(url)
                        .header("User-Agent", DESKTOP_UA)
                        .header("Referer", "${searchHost.baseUrl}/")
                        .get()
                        .build()
                    client.newCall(imgReq).execute().use { imgResp ->
                        if (!imgResp.isSuccessful) return@use
                        val contentType = imgResp.header("Content-Type").orEmpty().lowercase()
                        val bodyBytes = imgResp.body?.bytes() ?: return@use
                        if (bodyBytes.size !in 1800..(6 * 1024 * 1024)) return@use
                        val detectedMime = detectMime(bodyBytes, contentType) ?: return@use
                        val ext = when (detectedMime) {
                            "image/png" -> "png"
                            "image/webp" -> "webp"
                            else -> "jpg"
                        }
                        val outFile = File(artCacheDir, "art_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}.$ext")
                        outFile.writeBytes(bodyBytes)
                        downloaded += SearchCandidateImage(
                            url = url,
                            localFile = outFile,
                            mimeType = detectedMime,
                            bytes = bodyBytes
                        )
                    }
                }.onFailure { err ->
                    Log.d(TAG, "Skipped image candidate $url: ${err.message}")
                }
            }

            if (downloaded.isEmpty()) {
                throw IllegalStateException("Could not download a usable reference image from Google results.")
            }

            if (downloaded.size == 1 || !geminiClient.hasValidApiKey(customApiKey)) {
                return@runCatching downloaded.first()
            }

            // Use Gemini Vision to inspect the candidate Google images and pick the one matching Easy vs Hard difficulty
            val bestIdx = pickBestMatchingIndexWithGemini(
                candidates = downloaded,
                topic = cleanedTopic,
                difficulty = difficulty,
                customApiKey = customApiKey,
                geminiClient = geminiClient
            )
            val chosen = downloaded[bestIdx.coerceIn(downloaded.indices)]
            downloaded.forEachIndexed { idx, item ->
                if (idx != bestIdx) {
                    runCatching { item.localFile.delete() }
                }
            }
            chosen
        }
    }

    private suspend fun pickBestMatchingIndexWithGemini(
        candidates: List<SearchCandidateImage>,
        topic: String,
        difficulty: ArtDifficulty,
        customApiKey: String,
        geminiClient: GeminiApiClient
    ): Int {
        val key = geminiClient.resolveEffectiveApiKey(customApiKey)
        if (key.isEmpty()) return 0

        return runCatching {
            val parts = JSONArray()
            candidates.forEachIndexed { idx, item ->
                parts.put(JSONObject().put("text", "Candidate Image Index $idx:"))
                parts.put(
                    JSONObject().put(
                        "inline_data",
                        JSONObject().apply {
                            put("mime_type", item.mimeType)
                            put("data", Base64.encodeToString(item.bytes, Base64.NO_WRAP))
                        }
                    )
                )
            }
            val difficultyRule = when (difficulty) {
                ArtDifficulty.EASY ->
                    "Pick the cleanest, SIMPLEST image for a beginner student to draw easily by hand (យកស្រួលគូរ — clear outlines, minimal clutter, easy shapes)."
                ArtDifficulty.HARD ->
                    "Pick the MOST DETAILED, intricate, realistic, challenging artistic image that takes long focus and skilled shading to draw (យកពិបាកគូរ — rich textures, deep shading, detailed composition)."
                ArtDifficulty.AUTO ->
                    "Pick the clearest, best-quality art reference picture for \"$topic\"."
            }
            parts.put(
                JSONObject().put(
                    "text",
                    "Look closely at all ${candidates.size} images for art topic \"$topic\". $difficultyRule Respond with ONLY a JSON object like {\"bestIndex\": 0}."
                )
            )

            val payload = JSONObject().apply {
                put(
                    "contents",
                    JSONArray().put(
                        JSONObject().apply {
                            put("role", "user")
                            put("parts", parts)
                        }
                    )
                )
                put(
                    "generationConfig",
                    JSONObject().apply {
                        put("temperature", 0.1)
                        put("maxOutputTokens", 128)
                    }
                )
            }.toString()

            val req = Request.Builder()
                .url("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.8-flash:generateContent")
                .addHeader("x-goog-api-key", key)
                .addHeader("Content-Type", "application/json")
                .post(payload.toRequestBody("application/json; charset=utf-8".toMediaType()))
                .build()

            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use 0
                val bodyStr = resp.body?.string().orEmpty()
                val text = JSONObject(bodyStr)
                    .optJSONArray("candidates")
                    ?.optJSONObject(0)
                    ?.optJSONObject("content")
                    ?.optJSONArray("parts")
                    ?.optJSONObject(0)
                    ?.optString("text", "")
                    .orEmpty()
                val numMatch = Regex("""\d+""").find(text)?.value?.toIntOrNull()
                if (numMatch != null && numMatch in candidates.indices) numMatch else 0
            }
        }.getOrDefault(0)
    }

    private fun detectMime(bytes: ByteArray, contentType: String): String? {
        if (bytes.size >= 8 &&
            bytes[0] == 0x89.toByte() &&
            bytes[1] == 0x50.toByte() &&
            bytes[2] == 0x4E.toByte() &&
            bytes[3] == 0x47.toByte()
        ) return "image/png"

        if (bytes.size >= 3 &&
            bytes[0] == 0xFF.toByte() &&
            bytes[1] == 0xD8.toByte() &&
            bytes[2] == 0xFF.toByte()
        ) return "image/jpeg"

        if (bytes.size >= 12 &&
            bytes[0] == 'R'.code.toByte() &&
            bytes[1] == 'I'.code.toByte() &&
            bytes[2] == 'F'.code.toByte() &&
            bytes[3] == 'F'.code.toByte() &&
            bytes[8] == 'W'.code.toByte() &&
            bytes[9] == 'E'.code.toByte()
        ) return "image/webp"

        return when {
            contentType.contains("png") -> "image/png"
            contentType.contains("jpeg") || contentType.contains("jpg") -> "image/jpeg"
            contentType.contains("webp") -> "image/webp"
            else -> null
        }
    }
}
