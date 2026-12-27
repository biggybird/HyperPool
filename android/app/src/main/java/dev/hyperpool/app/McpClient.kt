package dev.hyperpool.app

import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

internal data class McpConnection(
    val endpoint: String,
    val accessToken: String,
    val serverName: String,
    val protocolVersion: String,
    val sessionId: String?,
    val modernProtocol: Boolean,
    val tools: List<String>,
)

internal object McpClient {
    private const val MODERN_VERSION = "2026-07-28"
    private const val LEGACY_VERSION = "2025-11-25"
    private const val CLIENT_NAME = "HyperPool Android"
    private const val CLIENT_VERSION = "0.1.0"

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
                toolNames(toolsResult.response),
            )
        }

        if (modernProbe.status == 401 || modernProbe.status == 403) {
            throw IllegalStateException("The MCP server rejected the connection. Check its URL and access token.")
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
            toolNames(toolsResult.response),
        )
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
    ): RpcResponse {
        val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 15_000
            readTimeout = 25_000
            instanceFollowRedirects = false
            doOutput = true
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("Accept", "application/json, text/event-stream")
            if (token.isNotBlank()) setRequestProperty("Authorization", "Bearer ${token.trim()}")
            if (sessionId != null) setRequestProperty("Mcp-Session-Id", sessionId)
            if (modern) {
                setRequestProperty("MCP-Protocol-Version", protocolVersion)
                setRequestProperty("Mcp-Method", method)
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
            throw IllegalStateException(response.error?.let { "Could not $action: $it" } ?: "Could not $action (HTTP ${response.status}).")
        }
        if (response.response?.has("error") == true) {
            throw IllegalStateException(response.error?.let { "Could not $action: $it" } ?: "MCP server returned an error.")
        }
    }

    private fun toolNames(response: JSONObject?): List<String> {
        val tools: JSONArray = response?.optJSONObject("result")?.optJSONArray("tools") ?: JSONArray()
        return (0 until tools.length()).mapNotNull { index ->
            tools.optJSONObject(index)?.optString("name")?.takeIf { it.isNotBlank() }
        }
    }
}
