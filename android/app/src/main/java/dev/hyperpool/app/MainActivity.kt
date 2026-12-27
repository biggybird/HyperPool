package dev.hyperpool.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Schedule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val Ink = Color(0xFF101310)
private val Panel = Color(0xFF191D19)
private val PanelRaised = Color(0xFF202520)
private val Line = Color(0xFF303830)
private val Muted = Color(0xFF9BA69B)
private val Lime = Color(0xFFC4F36A)
private val Warm = Color(0xFFFFD27D)

private data class ProviderInfo(
    val id: String,
    val name: String,
    val mark: String,
    val note: String,
    val gpu: Boolean,
)

private val providerCatalog = listOf(
    ProviderInfo("kaggle", "Kaggle", "K", "Notebook GPU · quota varies", true),
    ProviderInfo("colab", "Google Colab", "C", "Notebook GPU · availability varies", true),
    ProviderInfo("huggingface", "Hugging Face", "H", "Spaces · GPU access varies", true),
    ProviderInfo("lightning", "Lightning AI", "L", "Free credits may be available", true),
    ProviderInfo("github", "GitHub Actions", "GH", "CPU workflows", false),
    ProviderInfo("byo", "Your own worker", "+", "Your device or server", true),
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { HyperPoolApp() }
    }
}

@Composable
private fun HyperPoolApp() {
    var selectedProvider by remember { mutableStateOf("kaggle") }
    var command by remember { mutableStateOf("") }
    var connectTarget by remember { mutableStateOf<ProviderInfo?>(null) }
    var running by remember { mutableStateOf(false) }
    var runOutput by remember { mutableStateOf("") }
    var runError by remember { mutableStateOf<String?>(null) }
    val connections = remember { mutableStateMapOf<String, McpConnection>() }
    val scope = rememberCoroutineScope()
    val selectedName = providerCatalog.first { it.id == selectedProvider }.name
    val selectedConnection = connections[selectedProvider]
    val selectedCommandTool = selectedConnection?.let(McpClient::commandTool)

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Lime,
            onPrimary = Ink,
            secondary = Lime,
            background = Ink,
            onBackground = Color.White,
            surface = Panel,
            onSurface = Color.White,
            surfaceVariant = PanelRaised,
            onSurfaceVariant = Muted,
            outline = Line,
        ),
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = Ink) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(top = 22.dp, bottom = 32.dp),
            ) {
                Header()
                Spacer(Modifier.height(24.dp))
                AvailabilityNotice()
                Spacer(Modifier.height(26.dp))
                SectionHeading("Choose a provider", "${providerCatalog.size} options")
                Spacer(Modifier.height(12.dp))

                Column(modifier = Modifier.selectableGroup()) {
                    providerCatalog.forEach { provider ->
                        ProviderCard(
                            provider = provider,
                            selected = selectedProvider == provider.id,
                            connection = connections[provider.id],
                            onSelect = {
                                selectedProvider = provider.id
                                runOutput = ""
                                runError = null
                            },
                            onConnect = { connectTarget = provider },
                        )
                        Spacer(Modifier.height(10.dp))
                    }
                }

                Spacer(Modifier.height(18.dp))
                SectionHeading("Command", "Runs on selected provider")
                Spacer(Modifier.height(12.dp))
                CommandEditor(
                    selectedProviderName = selectedName,
                    command = command,
                    onCommandChange = { command = it },
                )
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = {
                        if (command.isBlank()) {
                            runError = "Enter a command first."
                            return@Button
                        }
                        val connection = selectedConnection ?: return@Button
                        runError = null
                        runOutput = ""
                        running = true
                        scope.launch {
                            try {
                                runOutput = withContext(Dispatchers.IO) {
                                    McpClient.executeCommand(connection, command)
                                }.ifBlank { "(Command completed with no output.)" }
                            } catch (error: Exception) {
                                runError = error.message ?: "Command failed."
                            } finally {
                                running = false
                            }
                        }
                    },
                    enabled = selectedConnection != null && selectedCommandTool != null && !running,
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        disabledContainerColor = Lime.copy(alpha = 0.25f),
                        disabledContentColor = Color(0xFF9AA985),
                    ),
                ) {
                    if (running) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Lime, strokeWidth = 2.dp)
                        Spacer(Modifier.width(10.dp))
                    }
                    Text(if (running) "Running…" else "Run command", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    when {
                        selectedConnection == null -> "Connect a provider to enable command execution."
                        selectedCommandTool == null -> "This server has no supported command tool. Open Manage to inspect its tools."
                        else -> "Runs through MCP tool ${selectedCommandTool.name}."
                    },
                    color = Muted,
                    fontSize = 13.sp,
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                )
                if (runError != null || runOutput.isNotBlank()) {
                    Spacer(Modifier.height(12.dp))
                    CommandResult(error = runError, output = runOutput, toolName = selectedCommandTool?.name)
                }
                Spacer(Modifier.height(26.dp))
                FooterNote(connected = connections.isNotEmpty())
            }
        }
    }

    connectTarget?.let { target ->
        ConnectInfoDialog(
            provider = target,
            existing = connections[target.id],
            onConnected = { connection ->
                connections[target.id] = connection
                connectTarget = null
            },
            onDismiss = { connectTarget = null },
        )
    }
}

@Composable
private fun Header() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .background(Lime, RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Text("H", color = Ink, fontSize = 24.sp, fontWeight = FontWeight.Black)
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text("HyperPool", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
            Text("Compute, gathered in one place", color = Muted, fontSize = 13.sp)
        }
        Box(
            modifier = Modifier
                .background(PanelRaised, CircleShape)
                .padding(horizontal = 12.dp, vertical = 8.dp),
        ) {
            Text("BETA", color = Lime, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        }
    }
}

@Composable
private fun AvailabilityNotice() {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF29251A)),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, Color(0xFF54452A)),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(Icons.Outlined.Schedule, contentDescription = null, tint = Warm, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(12.dp))
            Column {
                Text("Free compute is best-effort", color = Color(0xFFFFE3A9), fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Quotas and GPU availability can change. HyperPool will show unknown when a provider does not expose live status.",
                    color = Color(0xFFC5B99F),
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                )
            }
        }
    }
}

@Composable
private fun SectionHeading(title: String, detail: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(title, color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        Text(detail, color = Muted, fontSize = 12.sp)
    }
}

@Composable
private fun ProviderCard(
    provider: ProviderInfo,
    selected: Boolean,
    connection: McpConnection?,
    onSelect: () -> Unit,
    onConnect: () -> Unit,
) {
    val borderColor = if (selected) Lime.copy(alpha = 0.75f) else Line
    Card(
        modifier = Modifier.fillMaxWidth().selectable(
            selected = selected,
            role = Role.RadioButton,
            onClick = onSelect,
        ),
        colors = CardDefaults.cardColors(containerColor = if (selected) Color(0xFF20281B) else Panel),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, borderColor),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier.size(44.dp).background(PanelRaised, RoundedCornerShape(13.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Text(provider.mark, color = if (selected) Lime else Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(provider.name, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Spacer(Modifier.height(3.dp))
                Text(provider.note, color = Muted, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(7.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(7.dp).background(if (connection == null) Muted else Lime, CircleShape))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        if (connection == null) "Not connected" else "MCP connected · ${connection.tools.size} tools",
                        color = if (connection == null) Muted else Lime,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    if (provider.gpu) "GPU availability: unknown" else "GPU: not offered",
                    color = Muted,
                    fontSize = 11.sp,
                    maxLines = 1,
                )
            }
            Spacer(Modifier.width(8.dp))
            OutlinedButton(
                onClick = onConnect,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Line),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                modifier = Modifier.height(48.dp),
            ) {
                Text(if (connection == null) "Connect" else "Manage", color = Lime, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun CommandEditor(
    selectedProviderName: String,
    command: String,
    onCommandChange: (String) -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Panel),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, Line),
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("$", color = Lime, fontSize = 16.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(8.dp))
                Text("TERMINAL COMMAND", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            }
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = command,
                onValueChange = onCommandChange,
                modifier = Modifier.fillMaxWidth().height(126.dp),
                placeholder = {
                    Text("python train.py --epochs 10", color = Muted.copy(alpha = 0.7f), fontFamily = FontFamily.Monospace, fontSize = 14.sp)
                },
                textStyle = androidx.compose.ui.text.TextStyle(
                    color = Color(0xFFE7EEE5),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 14.sp,
                    lineHeight = 21.sp,
                ),
                shape = RoundedCornerShape(12.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Ink,
                    unfocusedContainerColor = Ink,
                    focusedIndicatorColor = Lime.copy(alpha = 0.7f),
                    unfocusedIndicatorColor = Line,
                    cursorColor = Lime,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                ),
            )
            Spacer(Modifier.height(10.dp))
            Text("Selected provider: $selectedProviderName", color = Muted, fontSize = 12.sp)
        }
    }
}

@Composable
private fun FooterNote(connected: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(14.dp)).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Outlined.Info, contentDescription = null, tint = Lime, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(10.dp))
        Text(
            if (connected) {
                "MCP connection works and tools are listed. Running provider jobs is the next step."
            } else {
                "Connect an MCP server to inspect its tools. HyperPool does not yet submit provider jobs."
            },
            color = Muted,
            fontSize = 12.sp,
            lineHeight = 17.sp,
        )
    }
}

@Composable
private fun ConnectInfoDialog(
    provider: ProviderInfo,
    existing: McpConnection?,
    onConnected: (McpConnection) -> Unit,
    onDismiss: () -> Unit,
) {
    var endpoint by remember(provider.id) { mutableStateOf(existing?.endpoint.orEmpty()) }
    var token by remember(provider.id) { mutableStateOf(existing?.accessToken.orEmpty()) }
    var connecting by remember { mutableStateOf(false) }
    var failure by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PanelRaised,
        title = { Text("Connect ${provider.name}", color = Color.White) },
        text = {
            Column(
                modifier = Modifier
                    .height(360.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                Text("Connect an MCP server for ${provider.name}.", color = Color(0xFFE2E9E0), fontSize = 14.sp)
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = endpoint,
                    onValueChange = { endpoint = it; failure = null },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("MCP server URL") },
                    placeholder = { Text("https://server.example/mcp") },
                    singleLine = true,
                    colors = connectionFieldColors(),
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = token,
                    onValueChange = { token = it; failure = null },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Bearer token (optional)") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    colors = connectionFieldColors(),
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    "HyperPool checks the MCP endpoint and lists its tools. Use a server you trust. The token stays in memory and is not saved to disk.",
                    color = Muted,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                )
                failure?.let {
                    Spacer(Modifier.height(10.dp))
                    Text(it, color = Color(0xFFFFA69A), fontSize = 13.sp, lineHeight = 18.sp)
                }
                if (connecting) {
                    Spacer(Modifier.height(12.dp))
                    Text("Connecting and discovering tools…", color = Lime, fontSize = 13.sp)
                }
                existing?.let {
                    Spacer(Modifier.height(12.dp))
                    Text("Connected: ${it.serverName}", color = Lime, fontSize = 13.sp)
                    if (it.tools.isNotEmpty()) {
                        Spacer(Modifier.height(5.dp))
                        Text("Tools: ${it.tools.joinToString { tool -> tool.name }}", color = Muted, fontSize = 12.sp, lineHeight = 17.sp)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !connecting,
                onClick = {
                    if (endpoint.isBlank()) {
                        failure = "Enter an HTTPS MCP server URL."
                        return@Button
                    }
                    connecting = true
                    failure = null
                    scope.launch {
                        try {
                            val result = withContext(Dispatchers.IO) { McpClient.connect(endpoint, token) }
                            onConnected(result)
                        } catch (error: Exception) {
                            failure = error.message ?: "Could not connect to this MCP server."
                            connecting = false
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Lime,
                    contentColor = Ink,
                    disabledContainerColor = Lime.copy(alpha = 0.25f),
                    disabledContentColor = Color(0xFFB6C99A),
                ),
            ) { Text(if (connecting) "Connecting…" else "Connect", fontWeight = FontWeight.Bold) }
        },
    )
}

@Composable
private fun CommandResult(error: String?, output: String, toolName: String?) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Panel),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, if (error == null) Line else Color(0xFF70413B)),
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
            Text(
                if (error == null) "Command output · ${toolName.orEmpty()}" else "Command failed",
                color = if (error == null) Lime else Color(0xFFFFA69A),
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(8.dp))
            SelectionContainer {
                Text(
                    error ?: output,
                    modifier = Modifier.heightIn(max = 280.dp).verticalScroll(rememberScrollState()),
                    color = Color(0xFFE7EEE5),
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    fontFamily = FontFamily.Monospace,
                )
            }
        }
    }
}

@Composable
private fun connectionFieldColors() = TextFieldDefaults.colors(
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    focusedContainerColor = Ink,
    unfocusedContainerColor = Ink,
    focusedIndicatorColor = Lime,
    unfocusedIndicatorColor = Line,
    focusedLabelColor = Lime,
    unfocusedLabelColor = Muted,
    focusedPlaceholderColor = Muted,
    unfocusedPlaceholderColor = Muted,
    cursorColor = Lime,
)
