package com.example.data.local

import android.content.Context
import android.net.Uri
import com.example.data.ai.GeminiApiClient
import com.example.data.curriculum.RegionPolicy
import com.example.data.curriculum.SubjectCategory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.CacheControl
import okhttp3.ConnectionSpec
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.net.InetAddress
import java.util.concurrent.TimeUnit

object LessonMemoryImporter {

    private const val MAX_URL_BYTES = 512 * 1024 // 512 KB max text download
    private const val MAX_STORED_CHARS = 22_000
    private const val MAX_PROMPT_INJECT_CHARS = 6_000

    private val urlClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .callTimeout(25, TimeUnit.SECONDS)
            .connectionSpecs(listOf(ConnectionSpec.MODERN_TLS))
            .followRedirects(false)
            .followSslRedirects(false)
            .build()
    }

    fun validatePublicHttpsUrl(rawUrl: String): Result<HttpUrl> = runCatching {
        val trimmed = rawUrl.trim()
        require(trimmed.isNotEmpty()) { "Please enter a valid https:// lesson URL." }
        if (RegionPolicy.isDisallowedQueryOrCode(trimmed)) {
            error("Thailand/Thai URLs are not permitted by app region policy.")
        }
        val normalized = if (trimmed.startsWith("https://", ignoreCase = true)) {
            trimmed
        } else if (trimmed.startsWith("http://", ignoreCase = true)) {
            error("Only secure https:// links are allowed.")
        } else {
            "https://$trimmed"
        }

        val httpUrl = normalized.toHttpUrlOrNull()
            ?: error("Invalid URL format.")
        require(httpUrl.isHttps) { "Only https:// URLs are allowed." }

        val host = httpUrl.host.lowercase()
        require(host.isNotBlank() && !isPrivateOrLocalHost(host)) {
            "Private or local network URLs are not allowed."
        }
        httpUrl
    }

    private fun isPrivateOrLocalHost(host: String): Boolean {
        if (host == "localhost" ||
            host == "127.0.0.1" ||
            host == "0.0.0.0" ||
            host == "::1" ||
            host.endsWith(".local") ||
            host.endsWith(".internal") ||
            host.endsWith(".localhost")
        ) {
            return true
        }
        val ipv4Parts = host.split('.')
        if (ipv4Parts.size == 4 && ipv4Parts.all { it.toIntOrNull() in 0..255 }) {
            val a = ipv4Parts[0].toInt()
            val b = ipv4Parts[1].toInt()
            if (a == 10 || a == 127 || a == 0) return true
            if (a == 169 && b == 254) return true
            if (a == 172 && b in 16..31) return true
            if (a == 192 && b == 168) return true
        }
        return false
    }

    suspend fun importFromUrl(
        rawUrl: String,
        subject: SubjectCategory
    ): Result<LessonMemoryEntity> = withContext(Dispatchers.IO) {
        runCatching {
            val httpUrl = validatePublicHttpsUrl(rawUrl).getOrThrow()
            // Verify DNS resolution does not point to private/loopback addresses (SSRF defense)
            val resolved = InetAddress.getAllByName(httpUrl.host)
            require(resolved.isNotEmpty()) { "Unable to resolve website host." }
            for (addr in resolved) {
                if (addr.isAnyLocalAddress ||
                    addr.isLoopbackAddress ||
                    addr.isLinkLocalAddress ||
                    addr.isSiteLocalAddress ||
                    addr.isMulticastAddress
                ) {
                    error("Resolved destination is a private network address.")
                }
            }

            val request = Request.Builder()
                .url(httpUrl)
                .cacheControl(CacheControl.FORCE_NETWORK)
                .addHeader("Accept", "text/html, text/plain, application/xhtml+xml;q=0.9")
                .addHeader("User-Agent", "DorsrayLomhat/${com.example.BuildConfig.VERSION_NAME} (Educational Lesson Importer)")
                .get()
                .build()

            urlClient.newCall(request).execute().use { resp ->
                if (resp.code in 300..399) {
                    val redirectLoc = resp.header("Location").orEmpty()
                    error("Redirect blocked for safety (${resp.code}). Please paste the final https:// URL directly: $redirectLoc")
                }
                if (!resp.isSuccessful) {
                    error("Failed to fetch URL (HTTP ${resp.code}).")
                }
                val body = resp.body ?: error("Empty response from URL.")
                val contentType = resp.header("Content-Type").orEmpty().lowercase()
                val rawBytes = body.source().use { source ->
                    source.request(MAX_URL_BYTES.toLong())
                    val buffer = source.buffer
                    val readCount = minOf(buffer.size, MAX_URL_BYTES.toLong()).toInt()
                    val arr = ByteArray(readCount)
                    buffer.readFully(arr)
                    arr
                }
                val rawText = String(rawBytes, Charsets.UTF_8)
                val (title, cleanText) = if (contentType.contains("html") || rawText.contains("<html", ignoreCase = true)) {
                    extractTitleAndTextFromHtml(rawText, httpUrl.host)
                } else {
                    httpUrl.host to cleanPlainText(rawText)
                }

                if (cleanText.isBlank()) {
                    error("No readable lesson text was found at that link.")
                }

                LessonMemoryEntity(
                    title = title.take(90),
                    sourceType = "url",
                    sourceRef = httpUrl.toString().take(300),
                    subjectId = subject.id,
                    extractedText = cleanText.take(MAX_STORED_CHARS)
                )
            }
        }
    }

    suspend fun importFromFile(
        context: Context,
        uri: Uri,
        subject: SubjectCategory,
        customApiKey: String,
        modelId: String,
        geminiClient: GeminiApiClient
    ): Result<LessonMemoryEntity> = withContext(Dispatchers.IO) {
        runCatching {
            val attachment = AttachmentStorage.saveFromUri(context, uri).getOrThrow()
            val file = File(attachment.localPath)
            val extracted = when {
                attachment.mimeType.startsWith("text/") ||
                    attachment.displayName.endsWith(".html", ignoreCase = true) ||
                    attachment.displayName.endsWith(".htm", ignoreCase = true) -> {
                    val raw = file.readText(Charsets.UTF_8)
                    if (attachment.displayName.endsWith(".html", ignoreCase = true) ||
                        attachment.displayName.endsWith(".htm", ignoreCase = true)
                    ) {
                        extractTitleAndTextFromHtml(raw, attachment.displayName).second
                    } else {
                        cleanPlainText(raw)
                    }
                }
                geminiClient.hasValidApiKey(customApiKey) -> {
                    geminiClient.extractLessonMemoryFromFile(
                        customApiKey = customApiKey,
                        modelId = modelId,
                        file = file,
                        mimeType = attachment.mimeType,
                        displayName = attachment.displayName
                    )
                }
                else -> {
                    error("Please set your Gemini API key in Settings first so PDF/image lessons can be read into Memory, or import a .txt/.md/.html lesson file.")
                }
            }

            if (extracted.isBlank()) {
                error("Could not extract readable lesson content from ${attachment.displayName}.")
            }

            LessonMemoryEntity(
                title = attachment.displayName.take(90),
                sourceType = "file",
                sourceRef = attachment.displayName.take(200),
                subjectId = subject.id,
                extractedText = extracted.take(MAX_STORED_CHARS)
            )
        }
    }

    fun extractTitleAndTextFromHtml(html: String, fallbackTitle: String): Pair<String, String> {
        val titleMatch = Regex("""<title[^>]*>(.*?)</title>""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
            .find(html)
        val title = decodeBasicHtmlEntities(
            titleMatch?.groupValues?.get(1)?.replace(Regex("""<[^>]+>"""), "")?.trim().orEmpty()
        ).ifBlank { fallbackTitle }

        var cleaned = html
            .replace(Regex("""<(script|style|noscript|svg|header|footer|nav)[^>]*>.*?</\1>""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)), " ")
            .replace(Regex("""<(br|p|div|li|h[1-6]|tr)[^>]*>""", RegexOption.IGNORE_CASE), "\n")
            .replace(Regex("""<[^>]+>"""), " ")

        cleaned = decodeBasicHtmlEntities(cleaned)
        return title to cleanPlainText(cleaned)
    }

    private fun decodeBasicHtmlEntities(text: String): String = text
        .replace("&nbsp;", " ")
        .replace("&amp;", "&")
        .replace("&lt;", "<")
        .replace("&gt;", ">")
        .replace("&quot;", "\"")
        .replace("&#39;", "'")
        .replace("&apos;", "'")

    private fun cleanPlainText(raw: String): String {
        return raw.lines()
            .map { it.trim().replace(Regex("""[ \t]+"""), " ") }
            .filter { it.isNotEmpty() }
            .joinToString("\n")
            .take(MAX_STORED_CHARS)
    }

    fun selectRelevantMemoriesForPrompt(
        allMemories: List<LessonMemoryEntity>,
        selectedSubject: SubjectCategory,
        query: String
    ): List<LessonMemoryEntity> {
        if (allMemories.isEmpty()) return emptyList()
        val queryTokens = query.lowercase()
            .split(Regex("""[\s,.;:!?()\[\]/]+"""))
            .filter { it.length >= 2 }
            .toSet()

        return allMemories
            .map { mem ->
                var score = 0
                if (selectedSubject != SubjectCategory.ALL && mem.subjectId == selectedSubject.id) {
                    score += 5
                }
                val titleLower = mem.title.lowercase()
                val textSample = mem.extractedText.take(4000).lowercase()
                queryTokens.forEach { tok ->
                    if (titleLower.contains(tok)) score += 4
                    if (textSample.contains(tok)) score += 2
                }
                mem to score
            }
            .sortedWith(compareByDescending<Pair<LessonMemoryEntity, Int>> { it.second }.thenByDescending { it.first.createdAt })
            .take(3)
            .map { it.first }
    }

    fun formatMemoriesForSystemPrompt(memories: List<LessonMemoryEntity>): String {
        if (memories.isEmpty()) return ""
        val sb = StringBuilder()
        sb.append("USER'S IMPORTED LESSON MEMORY (Use these installed notes/lessons first when relevant for faster & exact class alignment):\n")
        var remaining = MAX_PROMPT_INJECT_CHARS
        for (mem in memories) {
            if (remaining <= 150) break
            val header = "- [Lesson: ${mem.title} (${mem.sourceType})]:\n"
            val takeLen = minOf(remaining - header.length - 2, mem.extractedText.length)
            if (takeLen <= 0) break
            sb.append(header)
            sb.append(mem.extractedText.take(takeLen))
            sb.append("\n\n")
            remaining -= (header.length + takeLen + 2)
        }
        return sb.toString().trim()
    }
}
