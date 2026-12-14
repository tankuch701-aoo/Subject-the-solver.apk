package com.example.data.local

import com.example.data.curriculum.RegionPolicy
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.ConnectionSpec
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.net.InetAddress
import java.net.URI
import java.util.concurrent.TimeUnit

data class BrowserPlatformPreset(
    val id: String,
    val name: String,
    val url: String,
    val iconKey: String,
    val descriptionKm: String,
    val descriptionEn: String,
    val accentHex: Long
)

data class McpCustomIconOption(
    val key: String,
    val labelKm: String,
    val labelEn: String
)

data class McpConnectionCheckResult(
    val isSuccess: Boolean,
    val statusMessage: String
)

object McpConnectorManager {

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .callTimeout(15, TimeUnit.SECONDS)
        .connectionSpecs(listOf(ConnectionSpec.MODERN_TLS))
        .followRedirects(false)
        .followSslRedirects(false)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    val browserPlatformPresets: List<BrowserPlatformPreset> = listOf(
        BrowserPlatformPreset(
            id = "claude",
            name = "Claude",
            url = "https://claude.ai",
            iconKey = "claude",
            descriptionKm = "ភ្ជាប់ជំនួយការ Anthropic Claude តាម Browser សម្រាប់ការវិភាគ និងសរសេរអត្ថបទ",
            descriptionEn = "Connect Anthropic Claude in browser as an external reasoning & writing helper",
            accentHex = 0xFFD97706
        ),
        BrowserPlatformPreset(
            id = "chatgpt",
            name = "ChatGPT",
            url = "https://chatgpt.com",
            iconKey = "chatgpt",
            descriptionKm = "ភ្ជាប់ជំនួយការ OpenAI ChatGPT តាម Browser សម្រាប់ការពិភាក្សា និងសំណួរបន្ថែម",
            descriptionEn = "Connect OpenAI ChatGPT in browser for cross-checking and study assistance",
            accentHex = 0xFF10A37F
        ),
        BrowserPlatformPreset(
            id = "perplexity",
            name = "Perplexity",
            url = "https://www.perplexity.ai",
            iconKey = "perplexity",
            descriptionKm = "ភ្ជាប់ Perplexity AI ដើម្បីស្វែងរកប្រភពស្រាវជ្រាវតាមអ៊ីនធឺណិត",
            descriptionEn = "Connect Perplexity AI in browser for real-time web research & citations",
            accentHex = 0xFF0284C7
        ),
        BrowserPlatformPreset(
            id = "gemini_web",
            name = "Gemini Web",
            url = "https://gemini.google.com",
            iconKey = "gemini",
            descriptionKm = "ភ្ជាប់ Google Gemini Web ជាជំនួយការបន្ថែមក្នុង Browser",
            descriptionEn = "Connect Google Gemini Web as a side-by-side browser study helper",
            accentHex = 0xFF2563EB
        ),
        BrowserPlatformPreset(
            id = "wolfram",
            name = "WolframAlpha",
            url = "https://www.wolframalpha.com",
            iconKey = "science",
            descriptionKm = "ភ្ជាប់ WolframAlpha ដើម្បីផ្ទៀងផ្ទាត់សមីការគណិត និងរូបវិទ្យា",
            descriptionEn = "Connect WolframAlpha in browser for symbolic math & science computation",
            accentHex = 0xFFDC2626
        ),
        BrowserPlatformPreset(
            id = "github",
            name = "GitHub",
            url = "https://github.com",
            iconKey = "github",
            descriptionKm = "ភ្ជាប់ GitHub សម្រាប់ឯកសារកូដ និងគម្រោងព័ត៌មានវិទ្យា",
            descriptionEn = "Connect GitHub in browser for code repositories & computer science study",
            accentHex = 0xFF334155
        )
    )

    val customIconOptions: List<McpCustomIconOption> = listOf(
        McpCustomIconOption("hub", "មជ្ឈមណ្ឌល MCP", "MCP Hub"),
        McpCustomIconOption("cloud", "Cloud Server", "Cloud Server"),
        McpCustomIconOption("terminal", "Terminal / CLI", "Terminal"),
        McpCustomIconOption("smart_toy", "AI Agent", "AI Agent"),
        McpCustomIconOption("auto_awesome", "AI Tool", "AI Tool"),
        McpCustomIconOption("build", "Tools", "Tools"),
        McpCustomIconOption("bolt", "Fast API", "Fast API"),
        McpCustomIconOption("science", "វិទ្យាសាស្ត្រ", "Science"),
        McpCustomIconOption("extension", "Plugin", "Plugin"),
        McpCustomIconOption("language", "Web Service", "Web Service"),
        McpCustomIconOption("storage", "ទិន្នន័យ", "Data Store"),
        McpCustomIconOption("link", "Custom Link", "Link")
    )

    fun validateConnectorName(rawName: String): Result<String> {
        val clean = rawName.trim()
        if (clean.isEmpty()) {
            return Result.failure(IllegalArgumentException("Please enter a connector name."))
        }
        if (clean.length > 48) {
            return Result.failure(IllegalArgumentException("Connector name must be 48 characters or less."))
        }
        if (RegionPolicy.isDisallowedQueryOrCode(clean)) {
            return Result.failure(IllegalArgumentException("This region or language name is not permitted."))
        }
        return Result.success(clean)
    }

    fun validateMcpUrl(rawUrl: String): Result<String> {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) {
            return Result.failure(IllegalArgumentException("Please enter a valid https:// server or platform URL."))
        }
        val normalized = if (!trimmed.startsWith("https://", ignoreCase = true) &&
            !trimmed.startsWith("http://", ignoreCase = true)
        ) {
            "https://$trimmed"
        } else {
            trimmed
        }

        if (!normalized.startsWith("https://", ignoreCase = true)) {
            return Result.failure(IllegalArgumentException("Only secure HTTPS (https://) URLs are allowed."))
        }
        if (RegionPolicy.isDisallowedQueryOrCode(normalized)) {
            return Result.failure(IllegalArgumentException("This URL host or region is not permitted."))
        }

        val uri = runCatching { URI(normalized) }.getOrNull()
            ?: return Result.failure(IllegalArgumentException("Malformed URL format."))
        val host = uri.host?.lowercase()?.trim()
        if (host.isNullOrBlank() || !host.contains('.')) {
            return Result.failure(IllegalArgumentException("Enter a full public domain URL (e.g. https://mcp.example.com)."))
        }
        if (isPrivateOrLocalHost(host)) {
            return Result.failure(IllegalArgumentException("Localhost and private network URLs are blocked for safety."))
        }
        return Result.success(uri.toString())
    }

    private fun isPrivateOrLocalHost(host: String): Boolean {
        if (host == "localhost" ||
            host.endsWith(".local") ||
            host.endsWith(".internal") ||
            host == "0.0.0.0" ||
            host == "127.0.0.1" ||
            host == "::1" ||
            host == "169.254.169.254"
        ) {
            return true
        }
        if (host.startsWith("10.") || host.startsWith("192.168.") || host.startsWith("127.")) {
            return true
        }
        val match172 = Regex("""^172\.(\d+)\.""").find(host)
        if (match172 != null) {
            val second = match172.groupValues[1].toIntOrNull() ?: 0
            if (second in 16..31) return true
        }
        return runCatching {
            val addr = InetAddress.getByName(host)
            addr.isLoopbackAddress || addr.isSiteLocalAddress || addr.isLinkLocalAddress || addr.isAnyLocalAddress
        }.getOrDefault(false)
    }

    suspend fun testConnector(connector: McpConnectorEntity): McpConnectionCheckResult =
        withContext(Dispatchers.IO) {
            val urlCheck = validateMcpUrl(connector.url)
            val safeUrl = urlCheck.getOrElse { err ->
                return@withContext McpConnectionCheckResult(
                    isSuccess = false,
                    statusMessage = err.localizedMessage ?: "Invalid HTTPS URL"
                )
            }

            if (connector.isBrowserConnector) {
                return@withContext try {
                    val req = Request.Builder()
                        .url(safeUrl)
                        .head()
                        .header("User-Agent", "HomeworkSolver-MCP-Connector/1.7.44")
                        .build()
                    client.newCall(req).execute().use { resp ->
                        if (resp.code in 200..499) {
                            McpConnectionCheckResult(
                                isSuccess = true,
                                statusMessage = "Browser Helper Ready (HTTPS ${resp.code})"
                            )
                        } else {
                            McpConnectionCheckResult(
                                isSuccess = false,
                                statusMessage = "Host returned HTTP ${resp.code}"
                            )
                        }
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    McpConnectionCheckResult(
                        isSuccess = false,
                        statusMessage = e.localizedMessage ?: "Connection check failed"
                    )
                }
            }

            // Custom MCP Server URL: attempt JSON-RPC 2.0 `initialize` probe, with HTTPS GET fallback
            val initPayload = JSONObject().apply {
                put("jsonrpc", "2.0")
                put("id", 1)
                put("method", "initialize")
                put("params", JSONObject().apply {
                    put("protocolVersion", "2024-11-05")
                    put("clientInfo", JSONObject().apply {
                        put("name", "HomeworkSolverKH")
                        put("version", "1.7.44")
                    })
                })
            }.toString()

            return@withContext try {
                val postReq = Request.Builder()
                    .url(safeUrl)
                    .post(initPayload.toRequestBody(jsonMediaType))
                    .header("Accept", "application/json, text/event-stream")
                    .header("User-Agent", "HomeworkSolver-MCP-Client/1.7.44")
                    .build()

                client.newCall(postReq).execute().use { resp ->
                    val rawBody = resp.body?.string().orEmpty()
                    if (resp.isSuccessful) {
                        val serverName = runCatching {
                            JSONObject(rawBody)
                                .optJSONObject("result")
                                ?.optJSONObject("serverInfo")
                                ?.optString("name")
                        }.getOrNull()?.takeIf { it.isNotBlank() }

                        McpConnectionCheckResult(
                            isSuccess = true,
                            statusMessage = if (serverName != null) {
                                "MCP Connected: $serverName (HTTP ${resp.code})"
                            } else {
                                "MCP Server Verified (HTTP ${resp.code})"
                            }
                        )
                    } else if (resp.code == 405 || resp.code == 404) {
                        val getReq = Request.Builder()
                            .url(safeUrl)
                            .get()
                            .header("Accept", "application/json, text/event-stream, text/html")
                            .build()
                        client.newCall(getReq).execute().use { getResp ->
                            if (getResp.code in 200..399) {
                                McpConnectionCheckResult(
                                    isSuccess = true,
                                    statusMessage = "Endpoint Reachable (HTTP ${getResp.code})"
                                )
                            } else {
                                McpConnectionCheckResult(
                                    isSuccess = false,
                                    statusMessage = "Server responded HTTP ${getResp.code}"
                                )
                            }
                        }
                    } else {
                        McpConnectionCheckResult(
                            isSuccess = false,
                            statusMessage = "MCP server responded HTTP ${resp.code}"
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                McpConnectionCheckResult(
                    isSuccess = false,
                    statusMessage = e.localizedMessage ?: "Failed to connect to MCP server"
                )
            }
        }

    fun formatEnabledConnectorsForPrompt(connectors: List<McpConnectorEntity>): String {
        val enabled = connectors.filter { it.isEnabled }
        if (enabled.isEmpty()) return ""
        return buildString {
            appendLine("ACTIVE USER MCP & HELPER CONNECTORS:")
            enabled.take(8).forEach { conn ->
                val kind = if (conn.isBrowserConnector) "Browser Helper" else "Custom MCP Server"
                appendLine("- ${conn.name} [$kind] (${conn.url})")
            }
        }.trim()
    }
}
