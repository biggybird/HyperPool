package dev.hyperpool.app

import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID
import java.util.concurrent.atomic.AtomicInteger

internal data class McpConnection(
    val endpoint: String,
    val accessToken: String,
    val serverName: String,
    val protocolVersion: String,
    val sessionId: String?,
    val modernProtocol: Boolean,
    val tools: List<McpTool>,
    val toolsDiscoveredAtMillis: Long = System.currentTimeMillis(),
)

internal data class McpTool(
    val name: String,
    val description: String,
    val inputSchema: JSONObject,
)

internal data class McpToolCall(
    val payload: JSONObject,
    val text: String,
    val isError: Boolean,
)

internal data class ColabExecution(
    val output: String,
    val error: String?,
    val truncated: Boolean,
)

internal class McpHttpException(
    val statusCode: Int,
    action: String,
    detail: String?,
) : IllegalStateException(
    detail?.takeIf { it.isNotBlank() }?.let { "Could not $action: $it" }
        ?: "Could not $action (HTTP $statusCode).",
)

internal object McpClient {
    private const val MODERN_VERSION = "2026-07-28"
    private const val LEGACY_VERSION = "2025-11-25"
    private const val CLIENT_NAME = "HyperPool Android"
    private const val CLIENT_VERSION = "0.1.0"
    private val nextRequestId = AtomicInteger(100)

    fun connect(endpointText: String, accessToken: String): McpConnection {
        val endpoint = endpointText.trim()
        val url = URL(endpoint)
        require(url.protocol.equals("https", ignoreCase = true)) {
            "Use an HTTPS MCP endpoint. HTTP endpoints are not accepted in this build."
        }
        require(url.userInfo == null) { "Do not put credentials in the URL. Use the access token field." }
        require(url.host.isNotBlank()) { "Enter a valid MCP server URL." }

        val modernProbe = request(
            endpoint = endpoint,
            token = accessToken,
            protocolVersion = MODERN_VERSION,
            sessionId = null,
            method = "server/discover",
            id = 1,
            params = JSONObject().put("_meta", modernMeta(MODERN_VERSION)),
            modern = true,
        )

        val discovery = modernProbe.response?.optJSONObject("result")
        val versions = discovery?.optJSONArray("supportedVersions")
        if (modernProbe.status in 200..299 && discovery != null && versions != null) {
            val supportedVersions = (0 until versions.length()).mapNotNull { versions.optString(it, null) }
            val serverVersion = supportedVersions.firstOrNull { it == MODERN_VERSION }
                ?: throw IllegalStateException("This server supports MCP ${supportedVersions.joinToString()}, which HyperPool does not support yet.")
            val serverInfo = discovery.optJSONObject("_meta")
                ?.optJSONObject("io.modelcontextprotocol/serverInfo")
            val serverName = serverInfo?.optString("name")?.takeIf { it.isNotBlank() } ?: "MCP server"
            val toolsResult = request(
                endpoint, accessToken, serverVersion, modernProbe.sessionId, "tools/list", 2,
                JSONObject().put("_meta", modernMeta(serverVersion)), modern = true,
            )
            ensureSuccess(toolsResult, "list tools")
            return McpConnection(
                endpoint, accessToken, serverName, serverVersion, modernProbe.sessionId, true,
                tools(toolsResult.response),
            )
        }

        if (modernProbe.status == 401 || modernProbe.status == 403) {
            throw McpHttpException(modernProbe.status, "connect to MCP server", modernProbe.error)
        }

        val initParams = JSONObject()
            .put("protocolVersion", LEGACY_VERSION)
            .put("capabilities", JSONObject())
            .put("clientInfo", JSONObject().put("name", CLIENT_NAME).put("version", CLIENT_VERSION))
        val initialized = request(
            endpoint, accessToken, LEGACY_VERSION, null, "initialize", 1, initParams, modern = false,
        )
        ensureSuccess(initialized, "initialize MCP connection")
        val initResult = initialized.response?.optJSONObject("result")
            ?: throw IllegalStateException("MCP initialize returned no result.")
        val selectedVersion = initResult.optString("protocolVersion", LEGACY_VERSION)
        val sessionId = initialized.sessionId

        request(
            endpoint, accessToken, selectedVersion, sessionId, "notifications/initialized", null,
            JSONObject(), modern = false,
        )

        val toolsResult = request(
            endpoint, accessToken, selectedVersion, sessionId, "tools/list", 2,
            JSONObject(), modern = false,
        )
        ensureSuccess(toolsResult, "list tools")
        val serverName = initResult.optJSONObject("serverInfo")?.optString("name")
            ?.takeIf { it.isNotBlank() } ?: "MCP server"
        return McpConnection(
            endpoint, accessToken, serverName, selectedVersion, sessionId, false,
            tools(toolsResult.response),
        )
    }

    fun commandTool(connection: McpConnection): McpTool? = connection.tools.firstOrNull { tool ->
        if (isColabCodeTool(tool)) return@firstOrNull false
        val normalizedName = tool.name.lowercase().replace('-', '_')
        if (normalizedName !in setOf(
                "run_command", "execute_command", "exec_command", "run_shell",
                "execute_shell", "shell", "shell_execute", "terminal_run",
            )
        ) return@firstOrNull false

        val properties = tool.inputSchema.optJSONObject("properties") ?: return@firstOrNull false
        val commandField = listOf("command", "cmd", "command_line", "script")
            .firstOrNull { key -> properties.optJSONObject(key)?.optString("type") == "string" }
            ?: return@firstOrNull false
        val required = tool.inputSchema.optJSONArray("required") ?: JSONArray()
        (0 until required.length()).all { required.optString(it) == commandField }
    } ?: connection.tools.firstOrNull { tool ->
        if (!isColabCodeTool(tool)) return@firstOrNull false
        val properties = tool.inputSchema.optJSONObject("properties") ?: return@firstOrNull false
        properties.optJSONObject("code")?.optString("type") == "string" &&
            (properties.has("session") || properties.has("runtime"))
    }

    fun executeCommand(connection: McpConnection, command: String): String {
        require(command.isNotBlank()) { "Enter a command first." }
        val tool = commandTool(connection)
            ?: throw IllegalStateException("This MCP server does not expose a supported command-execution tool.")
        require(!isColabCodeTool(tool)) { "Choose a Colab runtime before running Python code." }
        val properties = tool.inputSchema.optJSONObject("properties") ?: JSONObject()
        val commandField = listOf("command", "cmd", "command_line", "script")
            .firstOrNull { key -> properties.optJSONObject(key)?.optString("type") == "string" }
            ?: throw IllegalStateException("The command tool has no supported string input.")
        val arguments = JSONObject().put(commandField, command)
        val result = callTool(connection, tool.name, arguments, "run command")
        if (result.isError) throw IllegalStateException(result.text.ifBlank { "The MCP command tool reported an error." })
        return result.text.ifBlank { result.payload.toString() }
    }

    fun isColabCodeTool(tool: McpTool): Boolean = tool.name.equals("execute_code", ignoreCase = true)

    fun callTool(
        connection: McpConnection,
        toolName: String,
        arguments: JSONObject = JSONObject(),
        action: String = "call MCP tool",
    ): McpToolCall {
        val params = JSONObject().put("name", toolName).put("arguments", arguments)
        val timeout = when (toolName.lowercase()) {
            "execute_code", "create_runtime" -> 620_000
            else -> 30_000
        }
        val response = request(
            connection.endpoint,
            connection.accessToken,
            connection.protocolVersion,
            connection.sessionId,
            "tools/call",
            nextRequestId.getAndIncrement(),
            params,
            connection.modernProtocol,
            toolName,
            readTimeoutMs = timeout,
        )
        ensureSuccess(response, action)
        val result = response.response?.optJSONObject("result")
            ?: throw IllegalStateException("MCP tool returned no result.")
        val text = contentText(result)
        val structured = result.optJSONObject("structuredContent")
        val parsedText = if (structured == null && text.isNotBlank()) runCatching { JSONObject(text) }.getOrNull() else null
        val payload = structured ?: parsedText ?: JSONObject().put("text", text)
        val isError = result.optBoolean("isError")
        return McpToolCall(payload, text, isError)
    }

    fun executeColabCode(connection: McpConnection, code: String, session: String): ColabExecution {
        require(code.isNotBlank()) { "Enter Python code first." }
        require(session.isNotBlank()) { "Select a Colab runtime first." }
        val arguments = JSONObject()
            .put("code", code)
            .put("session", session)
            .put("executionId", UUID.randomUUID().toString())
        val result = try {
            callTool(connection, "execute_code", arguments, "run code in Colab")
        } catch (error: Exception) {
            if (!isRetryableColabExecution(error.message)) throw error
            callTool(connection, "execute_code", arguments, "reattach to Colab execution")
        }
        if (result.isError && isRetryableColabExecution(result.text)) {
            val reattached = callTool(connection, "execute_code", arguments, "reattach to Colab execution")
            return colabExecution(reattached)
        }
        return colabExecution(result)
    }

    private fun colabExecution(result: McpToolCall): ColabExecution {
        if (result.isError) throw IllegalStateException(result.text.ifBlank { "Colab could not run this code." })
        val payload = result.payload
        val output = buildList {
            payload.optString("stdout").takeIf { it.isNotBlank() }?.let(::add)
            payload.optString("stderr").takeIf { it.isNotBlank() }?.let { add("stderr:\n$it") }
            payload.optString("result").takeIf { it.isNotBlank() }?.let(::add)
            payload.optString("executionError").takeIf { it.isNotBlank() }?.let { add("Python error:\n$it") }
            if (isEmpty()) result.text.takeIf { it.isNotBlank() }?.let(::add)
        }.joinToString("\n")
        return ColabExecution(
            output = output.ifBlank { "(Execution completed with no text output.)" },
            error = payload.optString("executionError").takeIf { it.isNotBlank() },
            truncated = payload.optBoolean("outputTruncated"),
        )
    }

    private fun isRetryableColabExecution(message: String?): Boolean {
        val normalized = message.orEmpty().uppercase()
        return normalized.contains("DEADLINE_EXCEEDED") || normalized.contains("UNAVAILABLE") ||
            normalized.contains("TIMED OUT") || normalized.contains("TIMEOUT")
    }

    private data class RpcResponse(
        val status: Int,
        val response: JSONObject?,
        val sessionId: String?,
        val error: String?,
    )

    private fun request(
        endpoint: String,
        token: String,
        protocolVersion: String,
        sessionId: String?,
        method: String,
        id: Int?,
        params: JSONObject,
        modern: Boolean,
        toolName: String? = null,
        readTimeoutMs: Int = 30_000,
    ): RpcResponse {
        val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 15_000
            readTimeout = readTimeoutMs
            instanceFollowRedirects = false
            doOutput = true
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("Accept", "application/json, text/event-stream")
            if (token.isNotBlank()) setRequestProperty("Authorization", "Bearer ${token.trim()}")
            if (sessionId != null) setRequestProperty("Mcp-Session-Id", sessionId)
            if (modern) {
                setRequestProperty("MCP-Protocol-Version", protocolVersion)
                setRequestProperty("Mcp-Method", method)
                if (toolName != null) setRequestProperty("Mcp-Name", toolName)
            } else if (method != "initialize" && method != "notifications/initialized") {
                setRequestProperty("MCP-Protocol-Version", protocolVersion)
            }
        }

        try {
            val payload = JSONObject().put("jsonrpc", "2.0").put("method", method)
            if (id != null) payload.put("id", id)
            if (modern) params.put("_meta", modernMeta(protocolVersion))
            if (params.length() > 0) payload.put("params", params)
            connection.outputStream.use { it.write(payload.toString().toByteArray(Charsets.UTF_8)) }
            val status = connection.responseCode
            val stream = if (status in 200..299) connection.inputStream else connection.errorStream
            val rawBody = stream?.use { input ->
                val bytes = input.readNBytes(2 * 1024 * 1024 + 1)
                if (bytes.size > 2 * 1024 * 1024) throw IllegalStateException("MCP response is larger than 2 MB.")
                String(bytes, Charsets.UTF_8)
            }.orEmpty()
            val response = parseJsonRpcResponse(rawBody, id)
            val error = response?.optJSONObject("error")?.optString("message")
            return RpcResponse(status, response, connection.getHeaderField("Mcp-Session-Id"), error)
        } finally {
            connection.disconnect()
        }
    }

    private fun modernMeta(version: String): JSONObject = JSONObject()
        .put("io.modelcontextprotocol/protocolVersion", version)
        .put("io.modelcontextprotocol/clientInfo", JSONObject().put("name", CLIENT_NAME).put("version", CLIENT_VERSION))
        .put("io.modelcontextprotocol/clientCapabilities", JSONObject())

    private fun parseJsonRpcResponse(body: String, requestId: Int?): JSONObject? {
        if (body.isBlank()) return null
        val candidates = mutableListOf<String>()
        if (body.trimStart().startsWith("{")) candidates += body
        else {
            body.lineSequence().filter { it.startsWith("data:") }
                .map { it.removePrefix("data:").trim() }
                .filter { it.startsWith("{") }
                .forEach(candidates::add)
        }
        return candidates.firstNotNullOfOrNull { candidate ->
            runCatching { JSONObject(candidate) }.getOrNull()?.takeIf { obj ->
                requestId == null || obj.optInt("id", -1) == requestId
            }
        }
    }

    private fun ensureSuccess(response: RpcResponse, action: String) {
        if (response.status !in 200..299) {
            if (response.status == 401 || response.status == 403) {
                throw McpHttpException(response.status, action, response.error)
            }
            throw IllegalStateException(response.error?.let { "Could not $action: $it" } ?: "Could not $action (HTTP ${response.status}).")
        }
        if (response.response?.has("error") == true) {
            val normalized = response.error.orEmpty().uppercase()
            if (normalized.contains("UNAUTHENTICATED") || normalized.contains("INVALID_TOKEN")) {
                throw McpHttpException(401, action, response.error)
            }
            if (normalized.contains("PERMISSION_DENIED") || normalized.contains("INSUFFICIENT_SCOPE")) {
                throw McpHttpException(403, action, response.error)
            }
            throw IllegalStateException(response.error?.let { "Could not $action: $it" } ?: "MCP server returned an error.")
        }
    }

    private fun tools(response: JSONObject?): List<McpTool> {
        val tools: JSONArray = response?.optJSONObject("result")?.optJSONArray("tools") ?: JSONArray()
        return (0 until tools.length()).mapNotNull { index ->
            tools.optJSONObject(index)?.let { item ->
                item.optString("name").takeIf { it.isNotBlank() }?.let { name ->
                    McpTool(
                        name = name,
                        description = item.optString("description"),
                        inputSchema = item.optJSONObject("inputSchema") ?: JSONObject(),
                    )
                }
            }
        }
    }

    private fun contentText(result: JSONObject): String {
        val content = result.optJSONArray("content") ?: return ""
        return (0 until content.length()).mapNotNull { index ->
            content.optJSONObject(index)?.takeIf { it.optString("type") == "text" }?.optString("text")
        }.joinToString("\n")
    }
}
