package com.example.data.local

import com.example.data.curriculum.RegionPolicy
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.ConnectionSpec
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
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
    val statusMessage: String,
    val discoveredTools: List<String> = emptyList()
)

private data class DiscoveredMcpTool(
    val name: String,
    val description: String,
    val firstParamKey: String?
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
    private const val PROTOCOL_VERSION = "2024-11-05"
    private const val CLIENT_NAME = "KhmerGPT"
    private const val CLIENT_VERSION = "1.7.8"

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

    fun extractJsonCandidateFromSseOrBody(rawBody: String): String? {
        val trimmed = rawBody.trim()
        if (trimmed.isEmpty()) return null
        if (trimmed.startsWith("{") && trimmed.endsWith("}")) {
            return trimmed
        }
        val lines = trimmed.lines()
        val dataBuffer = StringBuilder()
        var lastCandidate: String? = null
        for (line in lines) {
            val clean = line.trim()
            if (clean.startsWith("data:")) {
                val payload = clean.removePrefix("data:").trim()
                if (payload.isNotEmpty() && payload != "[DONE]") {
                    dataBuffer.append(payload)
                    val current = dataBuffer.toString().trim()
                    if (current.startsWith("{") && current.endsWith("}")) {
                        lastCandidate = current
                        dataBuffer.clear()
                    }
                }
            } else if (clean.isEmpty() && dataBuffer.isNotEmpty()) {
                val current = dataBuffer.toString().trim()
                if (current.startsWith("{") && current.endsWith("}")) {
                    lastCandidate = current
                }
                dataBuffer.clear()
            }
        }
        if (lastCandidate == null && dataBuffer.isNotEmpty()) {
            val current = dataBuffer.toString().trim()
            if (current.startsWith("{") && current.endsWith("}")) {
                lastCandidate = current
            }
        }
        return lastCandidate
    }

    fun extractJsonRpcPayload(rawBody: String): JSONObject? {
        val candidate = extractJsonCandidateFromSseOrBody(rawBody) ?: return null
        return runCatching { JSONObject(candidate) }.getOrNull()
    }

    private fun postJsonRpc(
        endpointUrl: String,
        method: String,
        params: JSONObject? = null,
        id: Int? = 1,
        sessionId: String? = null,
        bearerToken: String? = null
    ): Triple<Int, JSONObject?, String?> {
        val bodyJson = JSONObject().apply {
            put("jsonrpc", "2.0")
            if (id != null) put("id", id)
            put("method", method)
            if (params != null) put("params", params)
        }.toString()

        val builder = Request.Builder()
            .url(endpointUrl)
            .post(bodyJson.toRequestBody(jsonMediaType))
            .header("Accept", "application/json, text/event-stream")
            .header("Content-Type", "application/json")
            .header("User-Agent", "$CLIENT_NAME-MCP-Client/$CLIENT_VERSION")

        if (!sessionId.isNullOrBlank()) {
            builder.header("Mcp-Session-Id", sessionId)
        }
        if (!bearerToken.isNullOrBlank()) {
            builder.header("Authorization", "Bearer $bearerToken")
        }

        client.newCall(builder.build()).execute().use { resp ->
            val raw = resp.body?.string().orEmpty()
            val newSession = resp.header("Mcp-Session-Id")?.takeIf { it.isNotBlank() } ?: sessionId
            val json = extractJsonRpcPayload(raw)
            return Triple(resp.code, json, newSession)
        }
    }

    private fun parseToolsList(json: JSONObject?): List<DiscoveredMcpTool> {
        val toolsArr = json?.optJSONObject("result")?.optJSONArray("tools") ?: return emptyList()
        val list = mutableListOf<DiscoveredMcpTool>()
        for (i in 0 until toolsArr.length()) {
            val obj = toolsArr.optJSONObject(i) ?: continue
            val name = obj.optString("name", "").trim()
            if (name.isEmpty()) continue
            val desc = obj.optString("description", "").trim()
            val props = obj.optJSONObject("inputSchema")?.optJSONObject("properties")
            val candidateKeys = listOf("query", "q", "prompt", "question", "text", "input", "topic", "search", "message")
            val matchedKey = candidateKeys.firstOrNull { props?.has(it) == true }
                ?: props?.keys()?.asSequence()?.firstOrNull()
            list.add(DiscoveredMcpTool(name = name, description = desc, firstParamKey = matchedKey))
        }
        return list
    }

    suspend fun testConnector(
        connector: McpConnectorEntity,
        bearerToken: String? = null
    ): McpConnectionCheckResult = withContext(Dispatchers.IO) {
        if (connector.useOAuth && !connector.oauthVerified) {
            return@withContext McpConnectionCheckResult(
                isSuccess = false,
                statusMessage = "OAuth required: match token from Token tab first."
            )
        }

        val activeToken = if (connector.useOAuth) bearerToken?.takeIf { it.isNotBlank() } else null
        val mcpUrlRaw = connector.effectiveMcpEndpoint
        val normalUrlRaw = connector.effectiveServerEndpoint

        val notes = mutableListOf<String>()
        val discoveredToolNames = mutableListOf<String>()
        var anySuccess = false

        if (mcpUrlRaw.isNotBlank()) {
            val mcpUrl = validateMcpUrl(mcpUrlRaw).getOrElse { err ->
                return@withContext McpConnectionCheckResult(
                    isSuccess = false,
                    statusMessage = err.localizedMessage ?: "Invalid MCP Server URL"
                )
            }
            try {
                val initParams = JSONObject().apply {
                    put("protocolVersion", PROTOCOL_VERSION)
                    put("capabilities", JSONObject())
                    put("clientInfo", JSONObject().apply {
                        put("name", CLIENT_NAME)
                        put("version", CLIENT_VERSION)
                    })
                }
                val (initCode, initJson, sessionId) = postJsonRpc(
                    endpointUrl = mcpUrl,
                    method = "initialize",
                    params = initParams,
                    id = 1,
                    bearerToken = activeToken
                )

                if (initCode in 200..299 && initJson != null && !initJson.has("error")) {
                    anySuccess = true
                    val serverName = initJson.optJSONObject("result")
                        ?.optJSONObject("serverInfo")
                        ?.optString("name")
                        ?.takeIf { it.isNotBlank() } ?: "MCP Server"

                    // Send MCP notifications/initialized notification
                    runCatching {
                        postJsonRpc(
                            endpointUrl = mcpUrl,
                            method = "notifications/initialized",
                            params = JSONObject(),
                            id = null,
                            sessionId = sessionId,
                            bearerToken = activeToken
                        )
                    }

                    // Discover real MCP tools
                    val (toolsCode, toolsJson, _) = runCatching {
                        postJsonRpc(
                            endpointUrl = mcpUrl,
                            method = "tools/list",
                            params = JSONObject(),
                            id = 2,
                            sessionId = sessionId,
                            bearerToken = activeToken
                        )
                    }.getOrElse { Triple(0, null, sessionId) }

                    val tools = if (toolsCode in 200..299) parseToolsList(toolsJson) else emptyList()
                    discoveredToolNames.addAll(tools.map { it.name })
                    val toolsInfo = if (tools.isNotEmpty()) {
                        "${tools.size} tools (${tools.take(3).joinToString { it.name }})"
                    } else {
                        "JSON-RPC ready"
                    }
                    notes.add("MCP Connected: $serverName • $toolsInfo")
                } else {
                    val rpcErr = initJson?.optJSONObject("error")?.optString("message")
                    notes.add(
                        if (!rpcErr.isNullOrBlank()) "MCP error ($initCode): $rpcErr"
                        else "MCP HTTP $initCode"
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                notes.add("MCP connect error: ${e.localizedMessage ?: "unreachable"}")
            }
        }

        if (normalUrlRaw.isNotBlank()) {
            val safeServerUrl = validateMcpUrl(normalUrlRaw).getOrElse { err ->
                return@withContext McpConnectionCheckResult(
                    isSuccess = false,
                    statusMessage = err.localizedMessage ?: "Invalid Server URL"
                )
            }
            try {
                val reqBuilder = Request.Builder()
                    .url(safeServerUrl)
                    .get()
                    .header("Accept", "application/json, text/plain, text/html")
                    .header("User-Agent", "$CLIENT_NAME-Connector/$CLIENT_VERSION")
                if (!activeToken.isNullOrBlank()) {
                    reqBuilder.header("Authorization", "Bearer $activeToken")
                }
                client.newCall(reqBuilder.build()).execute().use { resp ->
                    val ok = resp.code in 200..399 || (connector.isBrowserConnector && resp.code in 200..499)
                    if (ok) {
                        anySuccess = true
                        val label = if (connector.isBrowserConnector) "Browser Ready" else "Server URL OK"
                        notes.add("$label (HTTP ${resp.code})")
                    } else {
                        notes.add("Server URL HTTP ${resp.code}")
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                notes.add("Server URL error: ${e.localizedMessage ?: "failed"}")
            }
        }

        val combinedNote = notes.joinToString(" | ").ifBlank { "No valid endpoint configured" }
        McpConnectionCheckResult(
            isSuccess = anySuccess,
            statusMessage = combinedNote,
            discoveredTools = discoveredToolNames
        )
    }

    suspend fun executeActiveConnectorsForQuery(
        connectors: List<McpConnectorEntity>,
        userQuery: String,
        bearerToken: String? = null
    ): String = withContext(Dispatchers.IO) {
        val active = connectors.filter { it.isEnabled && (!it.useOAuth || it.oauthVerified) }
        if (active.isEmpty()) return@withContext ""

        val sections = mutableListOf<String>()
        val browserHelpers = mutableListOf<String>()

        for (conn in active.take(4)) {
            if (conn.isBrowserConnector) {
                browserHelpers.add("- ${conn.name} [Browser Helper] (${conn.primaryDisplayUrl})")
                continue
            }

            val token = if (conn.useOAuth) bearerToken?.takeIf { it.isNotBlank() } else null
            val mcpUrl = conn.effectiveMcpEndpoint
            val serverUrl = conn.effectiveServerEndpoint
            val connOutputs = mutableListOf<String>()

            if (mcpUrl.isNotBlank()) {
                val validMcp = validateMcpUrl(mcpUrl).getOrNull()
                if (validMcp != null) {
                    withTimeoutOrNull(6500L) {
                        runCatching {
                            val initParams = JSONObject().apply {
                                put("protocolVersion", PROTOCOL_VERSION)
                                put("capabilities", JSONObject())
                                put("clientInfo", JSONObject().apply {
                                    put("name", CLIENT_NAME)
                                    put("version", CLIENT_VERSION)
                                })
                            }
                            val (initCode, initJson, sessionId) = postJsonRpc(
                                endpointUrl = validMcp,
                                method = "initialize",
                                params = initParams,
                                id = 1,
                                bearerToken = token
                            )
                            if (initCode in 200..299 && initJson != null && !initJson.has("error")) {
                                runCatching {
                                    postJsonRpc(
                                        endpointUrl = validMcp,
                                        method = "notifications/initialized",
                                        params = JSONObject(),
                                        id = null,
                                        sessionId = sessionId,
                                        bearerToken = token
                                    )
                                }
                                val (_, toolsJson, _) = postJsonRpc(
                                    endpointUrl = validMcp,
                                    method = "tools/list",
                                    params = JSONObject(),
                                    id = 2,
                                    sessionId = sessionId,
                                    bearerToken = token
                                )
                                val tools = parseToolsList(toolsJson)
                                if (tools.isNotEmpty()) {
                                    connOutputs.add("MCP Tools: ${tools.joinToString { it.name }}")
                                    // Call the first compatible query tool with real arguments
                                    val callable = tools.firstOrNull { it.firstParamKey != null } ?: tools.first()
                                    val args = JSONObject().apply {
                                        if (callable.firstParamKey != null) {
                                            put(callable.firstParamKey, userQuery.take(300))
                                        }
                                    }
                                    val (callCode, callJson, _) = postJsonRpc(
                                        endpointUrl = validMcp,
                                        method = "tools/call",
                                        params = JSONObject().apply {
                                            put("name", callable.name)
                                            put("arguments", args)
                                        },
                                        id = 3,
                                        sessionId = sessionId,
                                        bearerToken = token
                                    )
                                    if (callCode in 200..299 && callJson != null) {
                                        val contentArr = callJson.optJSONObject("result")?.optJSONArray("content")
                                        val textJoined = extractToolContentText(contentArr)
                                        if (textJoined.isNotBlank()) {
                                            connOutputs.add("Live MCP Tool [${callable.name}] Output:\n${textJoined.take(1200)}")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (serverUrl.isNotBlank()) {
                val validServer = validateMcpUrl(serverUrl).getOrNull()
                if (validServer != null) {
                    withTimeoutOrNull(5000L) {
                        runCatching {
                            val reqBuilder = Request.Builder()
                                .url(validServer)
                                .get()
                                .header("Accept", "application/json, text/plain, text/html")
                                .header("User-Agent", "$CLIENT_NAME-ServerConnector/$CLIENT_VERSION")
                            if (!token.isNullOrBlank()) {
                                reqBuilder.header("Authorization", "Bearer $token")
                            }
                            client.newCall(reqBuilder.build()).execute().use { resp ->
                                if (resp.isSuccessful) {
                                    val snippet = cleanServerResponseSnippet(resp.body?.string().orEmpty())
                                    if (snippet.isNotBlank()) {
                                        connOutputs.add("Live Server URL (${validServer}) Data:\n$snippet")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (connOutputs.isNotEmpty()) {
                sections.add("[Connector: ${conn.name}]\n${connOutputs.joinToString("\n")}")
            } else {
                sections.add("- ${conn.name} (${conn.primaryDisplayUrl})")
            }
        }

        if (sections.isEmpty() && browserHelpers.isEmpty()) return@withContext ""
        buildString {
            appendLine("ACTIVE REAL MCP & SERVER CONNECTORS CONTEXT:")
            browserHelpers.forEach { appendLine(it) }
            sections.forEach { appendLine(it) }
        }.trim()
    }

    private fun extractToolContentText(contentArr: JSONArray?): String {
        if (contentArr == null) return ""
        val parts = mutableListOf<String>()
        for (i in 0 until contentArr.length()) {
            val item = contentArr.optJSONObject(i) ?: continue
            val txt = item.optString("text", "").trim()
            if (txt.isNotEmpty()) parts.add(txt)
        }
        return parts.joinToString("\n")
    }

    private fun cleanServerResponseSnippet(raw: String): String {
        val stripped = raw
            .replace(Regex("""<script[\s\S]*?</script>""", RegexOption.IGNORE_CASE), " ")
            .replace(Regex("""<style[\s\S]*?</style>""", RegexOption.IGNORE_CASE), " ")
            .replace(Regex("""<[^>]+>"""), " ")
            .replace(Regex("""\s+"""), " ")
            .trim()
        return stripped.take(900)
    }

    fun formatEnabledConnectorsForPrompt(connectors: List<McpConnectorEntity>): String {
        val enabled = connectors.filter { it.isEnabled && (!it.useOAuth || it.oauthVerified) }
        if (enabled.isEmpty()) return ""
        return buildString {
            appendLine("ACTIVE USER MCP & HELPER CONNECTORS:")
            enabled.take(8).forEach { conn ->
                val kind = when {
                    conn.isBrowserConnector -> "Browser Helper"
                    conn.effectiveMcpEndpoint.isNotBlank() && conn.effectiveServerEndpoint.isNotBlank() ->
                        "Custom MCP + Server URL"
                    conn.effectiveMcpEndpoint.isNotBlank() -> "Custom MCP Server"
                    else -> "Server URL"
                }
                val auth = if (conn.useOAuth) " [OAuth Bearer]" else ""
                appendLine("- ${conn.name} [$kind$auth] (${conn.primaryDisplayUrl})")
            }
        }.trim()
    }
}
