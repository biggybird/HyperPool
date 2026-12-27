package dev.hyperpool.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudQueue
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalTextStyle
import androidx.compose.ui.text.input.PasswordVisualTransformation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

private val Ink = Color(0xFF080B08)
private val Panel = Color(0xFF111712)
private val Raised = Color(0xFF171F18)
private val Input = Color(0xFF090D0A)
private val Line = Color(0xFF29342B)
private val StrongLine = Color(0xFF43533E)
private val Lime = Color(0xFFB7F36B)
private val LimeStrong = Color(0xFF9FEA38)
private val PrimaryText = Color(0xFFF2F5EF)
private val SecondaryText = Color(0xFFA6B0A4)
private val MutedText = Color(0xFF778276)
private val Success = Color(0xFF7DDA8B)
private val Warning = Color(0xFFE8BD69)
private val ErrorColor = Color(0xFFF07878)

private data class ProviderInfo(
    val id: String,
    val name: String,
    val mark: String,
    val note: String,
    val gpu: Boolean,
)

private val providerCatalog = listOf(
    ProviderInfo("kaggle", "Kaggle", "K", "Notebook · GPU access varies", true),
    ProviderInfo("colab", "Google Colab", "C", "Notebook · CPU, GPU, or TPU", true),
    ProviderInfo("huggingface", "Hugging Face", "H", "Spaces · hardware varies", true),
    ProviderInfo("lightning", "Lightning AI", "L", "Free tier and credits vary", true),
    ProviderInfo("github", "GitHub Actions", "GH", "Hosted CPU workflows", false),
    ProviderInfo("byo", "Your own worker", "+", "Your device or server", true),
)

private enum class AppScreen(val title: String) {
    HOME("Home"), PROVIDERS("Providers"), TERMINAL("Terminal"), JOBS("Jobs"),
}

private data class RuntimeEntry(
    val name: String,
    val variant: String,
    val accelerator: String,
    val shape: String,
) {
    val title: String
        get() = when (variant) {
            "GPU" -> "GPU · $accelerator"
            "TPU" -> "TPU · $accelerator"
            "CPU" -> "CPU"
            else -> variant.ifBlank { "Runtime" }
        }
}

private data class RuntimeSpecChoice(
    val key: JSONObject,
    val eligible: Boolean,
    val title: String,
    val detail: String,
) {
    val id: String get() = "$title|$detail"
}

private data class RuntimeChooserState(
    val runtimes: List<RuntimeEntry> = emptyList(),
    val specs: List<RuntimeSpecChoice>? = null,
    val loading: Boolean = false,
    val error: String? = null,
)

private data class JobRun(
    val provider: String,
    val command: String,
    val state: String,
    val output: String,
    val error: Boolean,
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { HyperPoolApp() }
    }
}

@Composable
private fun HyperPoolApp() {
    var selectedProvider by remember { mutableStateOf("colab") }
    var screen by remember { mutableStateOf(AppScreen.HOME) }
    var command by remember { mutableStateOf("") }
    var connectTarget by remember { mutableStateOf<ProviderInfo?>(null) }
    var runtimeChooser by remember { mutableStateOf<RuntimeChooserState?>(null) }
    var running by remember { mutableStateOf(false) }
    var runStatus by remember { mutableStateOf<String?>(null) }
    var runOutput by remember { mutableStateOf("") }
    var runError by remember { mutableStateOf<String?>(null) }
    val connections = remember { mutableStateMapOf<String, McpConnection>() }
    val colabSessions = remember { mutableStateMapOf<String, String>() }
    val pendingRuntimeRequestIds = remember { mutableStateMapOf<String, String>() }
    val jobs = remember { mutableStateListOf<JobRun>() }
    val scope = rememberCoroutineScope()
    val selectedProviderInfo = providerCatalog.first { it.id == selectedProvider }
    val selectedConnection = connections[selectedProvider]
    val selectedCommandTool = selectedConnection?.let(McpClient::commandTool)
    val isColabCode = selectedCommandTool?.let(McpClient::isColabCodeTool) == true

    fun addJob(provider: String, text: String, status: String, output: String, failed: Boolean) {
        jobs.add(0, JobRun(provider, text, status, output, failed))
        while (jobs.size > 20) jobs.removeAt(jobs.lastIndex)
    }

    fun startShellRun(connection: McpConnection) {
        runError = null
        runOutput = ""
        runStatus = "Submitting to ${selectedProviderInfo.name}"
        running = true
        val submittedCommand = command
        val providerName = selectedProviderInfo.name
        val toolName = McpClient.commandTool(connection)?.name.orEmpty()
        scope.launch {
            try {
                val output = withContext(Dispatchers.IO) { McpClient.executeCommand(connection, submittedCommand) }
                runOutput = output.ifBlank { "(Command completed with no output.)" }
                runStatus = "Completed · $toolName"
                addJob(providerName, submittedCommand, "Completed", runOutput, false)
            } catch (error: Exception) {
                runError = error.message ?: "Command failed."
                runStatus = "Failed"
                addJob(providerName, submittedCommand, "Failed", runError.orEmpty(), true)
            } finally {
                running = false
            }
        }
    }

    fun openRuntimeChooser(connection: McpConnection) {
        runError = null
        runOutput = ""
        runtimeChooser = RuntimeChooserState(loading = true)
        scope.launch {
            try {
                val state = withContext(Dispatchers.IO) {
                    requireTool(connection, "list_runtimes")
                    val listed = McpClient.callTool(connection, "list_runtimes", action = "list Colab runtimes")
                    if (listed.isError) throw IllegalStateException(listed.text.ifBlank { "Colab could not list runtimes." })
                    val runtimes = parseRuntimes(listed.payload)
                    if (runtimes.isNotEmpty()) RuntimeChooserState(runtimes = runtimes)
                    else RuntimeChooserState(runtimes = emptyList(), specs = loadRuntimeSpecs(connection))
                }
                runtimeChooser = state
            } catch (error: Exception) {
                runtimeChooser = RuntimeChooserState(error = error.message ?: "Could not load Colab runtimes.")
            }
        }
    }

    fun loadSpecs(connection: McpConnection) {
        runtimeChooser = (runtimeChooser ?: RuntimeChooserState()).copy(loading = true, error = null)
        scope.launch {
            try {
                val specs = withContext(Dispatchers.IO) { loadRuntimeSpecs(connection) }
                runtimeChooser = (runtimeChooser ?: RuntimeChooserState()).copy(specs = specs, loading = false, error = null)
            } catch (error: Exception) {
                runtimeChooser = (runtimeChooser ?: RuntimeChooserState()).copy(
                    loading = false,
                    error = error.message ?: "Could not load eligible runtime types.",
                )
            }
        }
    }

    fun startColabRun(connection: McpConnection, runtime: RuntimeEntry?, spec: RuntimeSpecChoice?) {
        val submittedCode = command
        val providerName = selectedProviderInfo.name
        val createRequestKey = "${connection.endpoint}|${spec?.id.orEmpty()}"
        val createRequestId = if (spec == null) "" else pendingRuntimeRequestIds.getOrPut(createRequestKey) {
            UUID.randomUUID().toString()
        }
        val sessionKey = "${connection.endpoint}|${runtime?.name.orEmpty()}|${spec?.id.orEmpty()}"
        val existingSession = colabSessions[sessionKey]
        runtimeChooser = null
        runError = null
        runOutput = ""
        runStatus = if (spec == null) "Starting Python in Colab" else "Creating Colab runtime"
        running = true
        scope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    var targetRuntime = runtime
                    if (targetRuntime == null) {
                        val selectedSpec = spec ?: throw IllegalStateException("Choose a runtime type first.")
                        requireTool(connection, "create_runtime")
                        val created = McpClient.callTool(
                            connection,
                            "create_runtime",
                            JSONObject()
                                .put("runtime", JSONObject().put("runtimeSpec", selectedSpec.key))
                                .put("requestId", createRequestId),
                            "create Colab runtime",
                        )
                        if (created.isError) throw IllegalStateException(created.text.ifBlank { "Colab could not create this runtime." })
                        val runtimeObject = created.payload.optJSONObject("runtime") ?: created.payload
                        val name = runtimeObject.optString("name").takeIf { it.isNotBlank() }
                            ?: throw IllegalStateException("Colab created a runtime but returned no runtime name.")
                        targetRuntime = parseRuntime(runtimeObject, name)
                    }
                    val chosenRuntime = targetRuntime ?: throw IllegalStateException("No Colab runtime was selected.")
                    val sessionName = existingSession ?: createColabSession(connection, chosenRuntime.name)
                    val execution = McpClient.executeColabCode(connection, submittedCode, sessionName)
                    Triple(chosenRuntime, sessionName, execution)
                }
                colabSessions["${connection.endpoint}|${response.first.name}|"] = response.second
                colabSessions["${connection.endpoint}|${response.first.name}|${spec?.id.orEmpty()}"] = response.second
                if (spec != null) pendingRuntimeRequestIds.remove(createRequestKey)
                runOutput = response.third.output
                runError = response.third.error
                runStatus = if (response.third.error == null) "Completed · ${response.first.title}" else "Python execution failed"
                addJob(providerName, submittedCode, if (response.third.error == null) "Completed" else "Failed", response.third.output, response.third.error != null)
                if (response.third.truncated) runOutput += "\n\n[Output truncated by Colab]"
            } catch (error: Exception) {
                runError = error.message ?: "Colab execution failed."
                runStatus = "Failed"
                addJob(providerName, submittedCode, "Failed", runError.orEmpty(), true)
            } finally {
                running = false
            }
        }
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = LimeStrong,
            onPrimary = Ink,
            secondary = Lime,
            background = Ink,
            onBackground = PrimaryText,
            surface = Panel,
            onSurface = PrimaryText,
            surfaceVariant = Raised,
            onSurfaceVariant = SecondaryText,
            outline = Line,
            error = ErrorColor,
        ),
    ) {
        CompositionLocalProvider(
            LocalTextStyle provides LocalTextStyle.current.copy(fontFamily = FontFamily.SansSerif),
        ) {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = Ink,
                bottomBar = {
                    NavigationBar(containerColor = Panel, contentColor = SecondaryText) {
                        AppScreen.entries.forEach { destination ->
                            val icon = when (destination) {
                                AppScreen.HOME -> Icons.Outlined.Home
                                AppScreen.PROVIDERS -> Icons.Outlined.CloudQueue
                                AppScreen.TERMINAL -> Icons.Outlined.Code
                                AppScreen.JOBS -> Icons.Outlined.History
                            }
                            NavigationBarItem(
                                selected = screen == destination,
                                onClick = { screen = destination },
                                icon = { Icon(icon, contentDescription = destination.title) },
                                label = { Text(destination.title, fontSize = 11.sp) },
                            )
                        }
                    }
                },
            ) { insets ->
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(insets),
                    color = Ink,
                ) {
                    when (screen) {
                        AppScreen.HOME -> HomeScreen(
                            selected = selectedProviderInfo,
                            selectedConnection = selectedConnection,
                            connectedCount = connections.size,
                            latestJobs = jobs.take(2),
                            onOpenTerminal = { screen = AppScreen.TERMINAL },
                            onOpenProviders = { screen = AppScreen.PROVIDERS },
                            onOpenJobs = { screen = AppScreen.JOBS },
                        )
                        AppScreen.PROVIDERS -> ProvidersScreen(
                            selectedId = selectedProvider,
                            connections = connections,
                            onSelect = { selectedProvider = it },
                            onConnect = { connectTarget = it },
                        )
                        AppScreen.TERMINAL -> TerminalScreen(
                            provider = selectedProviderInfo,
                            connection = selectedConnection,
                            commandTool = selectedCommandTool,
                            isColabCode = isColabCode,
                            command = command,
                            onCommandChange = { command = it },
                            running = running,
                            runStatus = runStatus,
                            runError = runError,
                            runOutput = runOutput,
                            onOpenProviders = { screen = AppScreen.PROVIDERS },
                            onRun = {
                                val connection = selectedConnection
                                if (connection == null) {
                                    runError = "Connect an MCP server from Providers to continue."
                                    runStatus = "Not submitted"
                                } else if (command.isBlank()) {
                                    runError = if (isColabCode) "Enter Python code first." else "Enter a command first."
                                    runStatus = "Not submitted"
                                } else if (isColabCode) {
                                    openRuntimeChooser(connection)
                                } else {
                                    startShellRun(connection)
                                }
                            },
                        )
                        AppScreen.JOBS -> JobsScreen(jobs = jobs, onOpenTerminal = { screen = AppScreen.TERMINAL })
                    }
                }
            }
        }
    }

    connectTarget?.let { target ->
        ConnectDialog(
            provider = target,
            existing = connections[target.id],
            onConnected = { connection ->
                connections[target.id] = connection
                selectedProvider = target.id
                connectTarget = null
            },
            onDismiss = { connectTarget = null },
        )
    }

    runtimeChooser?.let { state ->
        ColabRuntimeDialog(
            state = state,
            onDismiss = { runtimeChooser = null },
            onUseRuntime = { runtime ->
                selectedConnection?.let { startColabRun(it, runtime, null) }
            },
            onLoadSpecs = {
                selectedConnection?.let { loadSpecs(it) }
            },
            onCreateAndRun = { spec ->
                selectedConnection?.let { startColabRun(it, null, spec) }
            },
            onRetry = {
                selectedConnection?.let { openRuntimeChooser(it) }
            },
        )
    }
}

@Composable
private fun HomeScreen(
    selected: ProviderInfo,
    selectedConnection: McpConnection?,
    connectedCount: Int,
    latestJobs: List<JobRun>,
    onOpenTerminal: () -> Unit,
    onOpenProviders: () -> Unit,
    onOpenJobs: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(top = 12.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        BrandHeader()
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Compute overview", color = PrimaryText, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Text("$connectedCount connected", color = SecondaryText, fontSize = 12.sp)
        }
        AvailabilityCard()
        CardShell {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Eyebrow("CURRENT PROVIDER")
                        Spacer(Modifier.height(3.dp))
                        Text(selected.name, color = PrimaryText, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                    }
                    StatusPill(
                        label = if (selectedConnection == null) "Not connected" else "Connected",
                        positive = selectedConnection != null,
                    )
                }
                Text(
                    selectedConnection?.let { "${it.tools.size} MCP tools discovered · execution depends on the tools offered." }
                        ?: "Connect a provider to inspect its tools and capabilities.",
                    color = SecondaryText,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                )
                ButtonPrimary("Open terminal", onOpenTerminal, Modifier.fillMaxWidth())
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Recent runs", color = PrimaryText, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            Text("This session", color = MutedText, fontSize = 12.sp, modifier = Modifier.clickable(onClick = onOpenJobs))
        }
        if (latestJobs.isEmpty()) {
            EmptyPanel("No runs yet", "Run output will appear here after a provider accepts execution.", onOpenTerminal, "Open terminal")
        } else {
            latestJobs.forEach { JobCard(it, compact = true) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ButtonSecondary("Providers", onOpenProviders, Modifier.weight(1f))
            ButtonSecondary("All runs", onOpenJobs, Modifier.weight(1f))
        }
    }
}

@Composable
private fun ProvidersScreen(
    selectedId: String,
    connections: Map<String, McpConnection>,
    onSelect: (String) -> Unit,
    onConnect: (ProviderInfo) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(top = 12.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        BrandHeader()
        Row(verticalAlignment = Alignment.Bottom, modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Providers", color = PrimaryText, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text("Choose a provider, then inspect its MCP tools.", color = SecondaryText, fontSize = 13.sp)
            }
            Text("${providerCatalog.size}", color = MutedText, fontSize = 13.sp)
        }
        providerCatalog.forEach { provider ->
            ProviderCard(
                provider = provider,
                selected = selectedId == provider.id,
                connection = connections[provider.id],
                onSelect = { onSelect(provider.id) },
                onConnect = { onConnect(provider) },
            )
        }
        AvailabilityCard(compact = true)
    }
}

@Composable
private fun TerminalScreen(
    provider: ProviderInfo,
    connection: McpConnection?,
    commandTool: McpTool?,
    isColabCode: Boolean,
    command: String,
    onCommandChange: (String) -> Unit,
    running: Boolean,
    runStatus: String?,
    runError: String?,
    runOutput: String,
    onOpenProviders: () -> Unit,
    onRun: () -> Unit,
) {
    val executionSupported = connection != null && commandTool != null
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        BrandHeader()
        Row(verticalAlignment = Alignment.Bottom) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Terminal", color = PrimaryText, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text("Write code and see the real provider output.", color = SecondaryText, fontSize = 13.sp)
            }
            StatusPill(label = if (executionSupported) "Ready" else "Setup needed", positive = executionSupported)
        }
        CardShell(modifier = Modifier.clickable(role = Role.Button, onClick = onOpenProviders)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ProviderMark(provider, selected = executionSupported, size = 36)
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(provider.name, color = PrimaryText, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        when {
                            connection == null -> "Not connected · tap to choose or connect"
                            commandTool == null -> "Connected · no supported execution tool found"
                            isColabCode -> "MCP connected · Python execution via execute_code"
                            else -> "MCP connected · tool ${commandTool.name}"
                        },
                        color = if (executionSupported) SecondaryText else Warning,
                        fontSize = 12.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text("Change", color = Lime, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        CardShell {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(if (isColabCode) "PYTHON CODE" else "COMMAND", color = SecondaryText, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp, modifier = Modifier.weight(1f))
                    Text("Monospace", color = MutedText, fontSize = 11.sp)
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = command,
                    onValueChange = onCommandChange,
                    modifier = Modifier.fillMaxWidth().height(if (isColabCode) 196.dp else 150.dp),
                    textStyle = TextStyle(color = PrimaryText, fontFamily = FontFamily.Monospace, fontSize = 14.sp, lineHeight = 21.sp),
                    placeholder = {
                        Text(
                            if (isColabCode) "print(\"Hello from Colab\")\n2 + 2" else "python train.py --epochs 10",
                            color = MutedText,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 14.sp,
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = inputColors(),
                )
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = onRun,
                    enabled = !running && connection != null && commandTool != null && command.isNotBlank(),
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LimeStrong,
                        contentColor = Ink,
                        disabledContainerColor = Raised,
                        disabledContentColor = MutedText,
                    ),
                ) {
                    if (running) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Lime, strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(if (running) runStatus ?: "Working…" else if (isColabCode) "Run Python" else "Run command", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    when {
                        connection == null -> "Connect an MCP server from Providers to continue."
                        commandTool == null -> "Connected, but this server does not expose a supported execution tool. Manage it to inspect available tools."
                        command.isBlank() -> if (isColabCode) "Enter Python code to enable execution." else "Enter a command to enable execution."
                        isColabCode -> "Run opens a runtime picker. Existing runtimes are reused; creating a runtime can use Colab quota."
                        else -> "Submits this text to ${commandTool.name} on ${provider.name}."
                    },
                    color = if (commandTool == null && connection != null) Warning else MutedText,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                )
            }
        }
        if (runStatus != null) StatusLine(runStatus, runError != null)
        if (runError != null || runOutput.isNotBlank()) {
            OutputPanel(status = runStatus, error = runError, output = runOutput, toolName = commandTool?.name)
        }
        if (connection != null && commandTool == null) {
            InfoPanel("MCP connection succeeded. HyperPool lists the server tools, but it cannot infer an execution contract from an unrelated tool.")
        }
    }
}

@Composable
private fun JobsScreen(jobs: List<JobRun>, onOpenTerminal: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(top = 12.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        BrandHeader()
        Text("Jobs", color = PrimaryText, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text("Execution attempts from this app session.", color = SecondaryText, fontSize = 13.sp)
        if (jobs.isEmpty()) {
            EmptyPanel("No runs yet", "A run appears here after a provider tool is called.", onOpenTerminal, "Open terminal")
        } else {
            jobs.forEach { JobCard(it, compact = false) }
        }
        InfoPanel("History is kept in memory for this session. HyperPool does not yet persist or resume provider jobs.")
    }
}

@Composable
private fun BrandHeader() {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 3.dp)) {
        Box(
            modifier = Modifier.size(34.dp).background(Lime, RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Text("H", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Black)
        }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text("HyperPool", color = PrimaryText, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text("Compute control", color = MutedText, fontSize = 11.sp)
        }
        Box(Modifier.background(Raised, RoundedCornerShape(50)).padding(horizontal = 10.dp, vertical = 6.dp)) {
            Text("BETA", color = Lime, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.7.sp)
        }
    }
}

@Composable
private fun AvailabilityCard(compact: Boolean = false) {
    CardShell(border = BorderStroke(1.dp, Color(0xFF4C4229)), color = Color(0xFF17160F)) {
        Row(verticalAlignment = Alignment.Top) {
            Icon(Icons.Outlined.Info, contentDescription = null, tint = Warning, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(10.dp))
            Column {
                Text("Free compute is best effort", color = Warning, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(3.dp))
                Text(
                    if (compact) "Quotas and GPU access can change. Unknown means the provider does not expose live status."
                    else "Quotas and GPU access can change. HyperPool only shows availability when the provider confirms it.",
                    color = SecondaryText,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                )
            }
        }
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
    val stroke = if (selected) StrongLine else Line
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = if (selected) Color(0xFF141D14) else Panel),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, stroke),
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 11.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ProviderMark(provider, selected, 36)
                Spacer(Modifier.width(10.dp))
                Column(
                    modifier = Modifier.weight(1f).clickable(role = Role.RadioButton, onClick = onSelect),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(provider.name, color = PrimaryText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        if (selected) {
                            Spacer(Modifier.width(6.dp))
                            Text("SELECTED", color = Lime, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.3.sp)
                        }
                    }
                    Text(provider.note, color = SecondaryText, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Spacer(Modifier.width(6.dp))
                OutlinedButton(
                    onClick = onConnect,
                    modifier = Modifier.height(40.dp),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, Line),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                ) {
                    Text(if (connection == null) "Connect" else "Manage", color = Lime, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                StatusDot(connected = connection != null)
                Spacer(Modifier.width(6.dp))
                Text(
                    if (connection == null) "Not connected" else "MCP connected · ${connection.tools.size} tools",
                    color = if (connection == null) MutedText else Success,
                    fontSize = 11.sp,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(if (provider.gpu) "GPU status unknown" else "GPU not offered", color = MutedText, fontSize = 10.sp, maxLines = 1)
            }
        }
    }
}

@Composable
private fun ProviderMark(provider: ProviderInfo, selected: Boolean, size: Int) {
    Box(
        modifier = Modifier.size(size.dp).background(Raised, RoundedCornerShape(11.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Text(provider.mark, color = if (selected) Lime else PrimaryText, fontSize = if (provider.mark.length > 1) 12.sp else 16.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun CardShell(
    modifier: Modifier = Modifier,
    color: Color = Panel,
    border: BorderStroke = BorderStroke(1.dp, Line),
    content: @Composable () -> Unit,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = color),
        shape = RoundedCornerShape(14.dp),
        border = border,
    ) {
        Column(modifier = Modifier.padding(13.dp), content = { content() })
    }
}

@Composable
private fun StatusPill(label: String, positive: Boolean) {
    val foreground = if (positive) Success else MutedText
    Row(
        modifier = Modifier.background(Raised, RoundedCornerShape(50)).padding(horizontal = 9.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StatusDot(connected = positive)
        Spacer(Modifier.width(6.dp))
        Text(label, color = foreground, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun StatusDot(connected: Boolean) {
    Box(Modifier.size(7.dp).background(if (connected) Success else MutedText, CircleShape))
}

@Composable
private fun Eyebrow(text: String) {
    Text(text, color = MutedText, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.7.sp)
}

@Composable
private fun ButtonPrimary(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick,
        modifier = modifier.height(46.dp),
        shape = RoundedCornerShape(11.dp),
        colors = ButtonDefaults.buttonColors(containerColor = LimeStrong, contentColor = Ink),
    ) { Text(label, fontWeight = FontWeight.Bold, fontSize = 14.sp) }
}

@Composable
private fun ButtonSecondary(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(44.dp),
        shape = RoundedCornerShape(11.dp),
        border = BorderStroke(1.dp, Line),
    ) { Text(label, color = Lime, fontWeight = FontWeight.SemiBold, fontSize = 13.sp) }
}

@Composable
private fun StatusLine(status: String, failed: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        StatusDot(connected = !failed)
        Spacer(Modifier.width(7.dp))
        Text(status, color = if (failed) ErrorColor else SecondaryText, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun OutputPanel(status: String?, error: String?, output: String, toolName: String?) {
    CardShell(border = BorderStroke(1.dp, if (error == null) Line else Color(0xFF573532))) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(if (error != null) "Execution error" else "Output", color = if (error != null) ErrorColor else Lime, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                Text(toolName.orEmpty(), color = MutedText, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            status?.let {
                Spacer(Modifier.height(3.dp))
                Text(it, color = SecondaryText, fontSize = 11.sp)
            }
            Spacer(Modifier.height(9.dp))
            SelectionContainer {
                Text(
                    output.ifBlank { error.orEmpty() },
                    modifier = Modifier.heightIn(max = 320.dp).verticalScroll(rememberScrollState()),
                    color = PrimaryText,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                )
            }
        }
    }
}

@Composable
private fun JobCard(job: JobRun, compact: Boolean) {
    CardShell {
        Row(verticalAlignment = Alignment.Top) {
            Column(modifier = Modifier.weight(1f)) {
                Text(job.command.lineSequence().first().take(72), color = PrimaryText, fontFamily = FontFamily.Monospace, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(4.dp))
                Text(job.provider, color = SecondaryText, fontSize = 11.sp)
                if (!compact && job.output.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(job.output.take(600), color = MutedText, fontFamily = FontFamily.Monospace, fontSize = 11.sp, lineHeight = 16.sp, maxLines = 8, overflow = TextOverflow.Ellipsis)
                }
            }
            Spacer(Modifier.width(8.dp))
            StatusPill(job.state, positive = !job.error)
        }
    }
}

@Composable
private fun EmptyPanel(title: String, detail: String, onClick: () -> Unit, action: String) {
    CardShell(color = Raised) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, color = PrimaryText, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Text(detail, color = SecondaryText, fontSize = 12.sp, lineHeight = 17.sp)
            ButtonSecondary(action, onClick, Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun InfoPanel(text: String) {
    Row(
        modifier = Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(12.dp)).padding(12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(Icons.Outlined.Info, contentDescription = null, tint = Lime, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(9.dp))
        Text(text, color = SecondaryText, fontSize = 11.sp, lineHeight = 16.sp)
    }
}

@Composable
private fun ConnectDialog(
    provider: ProviderInfo,
    existing: McpConnection?,
    onConnected: (McpConnection) -> Unit,
    onDismiss: () -> Unit,
) {
    var endpoint by remember(provider.id) {
        mutableStateOf(existing?.endpoint ?: if (provider.id == "colab") "https://colaboratory.googleapis.com/mcp" else "")
    }
    var token by remember(provider.id) { mutableStateOf(existing?.accessToken.orEmpty()) }
    var connecting by remember { mutableStateOf(false) }
    var failure by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Raised,
        title = { Text(if (existing == null) "Connect ${provider.name}" else "Manage ${provider.name}", color = PrimaryText, fontSize = 19.sp) },
        text = {
            Column(modifier = Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState())) {
                Text("Connect an MCP server and inspect the tools it exposes.", color = SecondaryText, fontSize = 13.sp)
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = endpoint,
                    onValueChange = { endpoint = it; failure = null },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("MCP server URL") },
                    singleLine = true,
                    colors = inputColors(),
                )
                Spacer(Modifier.height(9.dp))
                OutlinedTextField(
                    value = token,
                    onValueChange = { token = it; failure = null },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Bearer token (optional)") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    colors = inputColors(),
                )
                Spacer(Modifier.height(9.dp))
                Text("Only connect to a server you trust. The token stays in memory and is not saved to disk.", color = MutedText, fontSize = 11.sp, lineHeight = 16.sp)
                existing?.let { connection ->
                    Spacer(Modifier.height(10.dp))
                    Text("Connected · ${connection.serverName}", color = Success, fontSize = 12.sp)
                    Text(connection.tools.joinToString(" · ") { it.name }, color = SecondaryText, fontSize = 11.sp, lineHeight = 16.sp)
                }
                failure?.let {
                    Spacer(Modifier.height(10.dp))
                    Text(it, color = ErrorColor, fontSize = 12.sp, lineHeight = 17.sp)
                }
                if (connecting) {
                    Spacer(Modifier.height(10.dp))
                    Text("Connecting and reading tool list…", color = Lime, fontSize = 12.sp)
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
                            onConnected(withContext(Dispatchers.IO) { McpClient.connect(endpoint, token) })
                        } catch (error: Exception) {
                            failure = error.message ?: "Could not connect to this MCP server."
                            connecting = false
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = LimeStrong, contentColor = Ink),
            ) { Text(if (connecting) "Connecting…" else "Connect", fontWeight = FontWeight.Bold) }
        },
        dismissButton = { OutlinedButton(onClick = onDismiss) { Text("Close", color = SecondaryText) } },
    )
}

@Composable
private fun ColabRuntimeDialog(
    state: RuntimeChooserState,
    onDismiss: () -> Unit,
    onUseRuntime: (RuntimeEntry) -> Unit,
    onLoadSpecs: () -> Unit,
    onCreateAndRun: (RuntimeSpecChoice) -> Unit,
    onRetry: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Raised,
        title = { Text("Choose a Colab runtime", color = PrimaryText, fontSize = 19.sp) },
        text = {
            Column(modifier = Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState())) {
                Text(
                    "Code runs in a Jupyter kernel on the selected runtime. Reusing a runtime avoids creating another one.",
                    color = SecondaryText,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                )
                if (state.loading) {
                    Spacer(Modifier.height(16.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Lime, strokeWidth = 2.dp)
                        Spacer(Modifier.width(9.dp))
                        Text("Checking Colab…", color = SecondaryText, fontSize = 12.sp)
                    }
                }
                state.error?.let {
                    Spacer(Modifier.height(12.dp))
                    Text(it, color = ErrorColor, fontSize = 12.sp, lineHeight = 17.sp)
                }
                if (!state.loading && state.error == null && state.runtimes.isNotEmpty()) {
                    Spacer(Modifier.height(14.dp))
                    Eyebrow("EXISTING RUNTIMES")
                    Spacer(Modifier.height(6.dp))
                    state.runtimes.forEach { runtime ->
                        RuntimeChoiceButton(
                            title = runtime.title,
                            detail = "${runtime.name.substringAfterLast('/')} · ${runtime.shape.ifBlank { "shape unknown" }}",
                            onClick = { onUseRuntime(runtime) },
                        )
                        Spacer(Modifier.height(6.dp))
                    }
                }
                if (!state.loading && state.error == null && state.runtimes.isEmpty() && state.specs == null) {
                    Spacer(Modifier.height(12.dp))
                    Text("No existing runtimes were listed. Check which runtime types your account can request.", color = SecondaryText, fontSize = 12.sp, lineHeight = 17.sp)
                }
                state.specs?.let { specs ->
                    Spacer(Modifier.height(14.dp))
                    Eyebrow(if (state.runtimes.isEmpty()) "ELIGIBLE RUNTIME TYPES" else "CREATE A RUNTIME")
                    Spacer(Modifier.height(4.dp))
                    Text("Creating a runtime can take several minutes and uses your Colab quota.", color = Warning, fontSize = 11.sp, lineHeight = 16.sp)
                    Spacer(Modifier.height(7.dp))
                    val eligibleSpecs = specs.filter { it.eligible }
                    if (eligibleSpecs.isEmpty()) {
                        Text("Colab reports no eligible runtime types for this account right now.", color = SecondaryText, fontSize = 12.sp, lineHeight = 17.sp)
                    } else eligibleSpecs.forEach { runtimeSpec ->
                        RuntimeChoiceButton(
                            title = runtimeSpec.title,
                            detail = runtimeSpec.detail,
                            onClick = { onCreateAndRun(runtimeSpec) },
                            create = true,
                        )
                        Spacer(Modifier.height(6.dp))
                    }
                }
            }
        },
        confirmButton = {
            when {
                state.error != null -> OutlinedButton(onClick = onRetry) { Text("Retry", color = Lime) }
                state.specs == null && !state.loading -> OutlinedButton(onClick = onLoadSpecs) { Text("Check runtime types", color = Lime) }
            }
        },
        dismissButton = { OutlinedButton(onClick = onDismiss) { Text("Cancel", color = SecondaryText) } },
    )
}

@Composable
private fun RuntimeChoiceButton(title: String, detail: String, onClick: () -> Unit, create: Boolean = false) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, if (create) StrongLine else Line),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 11.dp, vertical = 7.dp),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(if (create) "Create · $title" else title, color = if (create) Lime else PrimaryText, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Text(detail, color = MutedText, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

private fun requireTool(connection: McpConnection, name: String) {
    if (connection.tools.none { it.name.equals(name, ignoreCase = true) }) {
        throw IllegalStateException("This Colab MCP connection does not expose the $name tool.")
    }
}

private fun loadRuntimeSpecs(connection: McpConnection): List<RuntimeSpecChoice> {
    requireTool(connection, "list_runtime_specs")
    val response = McpClient.callTool(connection, "list_runtime_specs", action = "list Colab runtime types")
    if (response.isError) throw IllegalStateException(response.text.ifBlank { "Colab could not list runtime types." })
    val array = response.payload.optJSONArray("runtimeSpecs") ?: JSONArray()
    return (0 until array.length()).mapNotNull { index ->
        val item = array.optJSONObject(index) ?: return@mapNotNull null
        val key = item.optJSONObject("key") ?: return@mapNotNull null
        val variant = itemKeyValue(key, "variant").removePrefix("VARIANT_")
        val accelerator = itemKeyValue(key, "accelerator")
        val shape = itemKeyValue(key, "shape").removePrefix("SHAPE_")
        val isEligible = item.optBoolean("eligible")
        val title = when (variant) {
            "GPU" -> "GPU · $accelerator"
            "TPU" -> "TPU · $accelerator"
            "CPU" -> "CPU"
            else -> variant.ifBlank { "Runtime" }
        }
        RuntimeSpecChoice(key, isEligible, title, shape.ifBlank { "Shape not reported" })
    }
}

private fun parseRuntimes(payload: JSONObject): List<RuntimeEntry> {
    val array = payload.optJSONArray("runtimes") ?: JSONArray()
    return (0 until array.length()).mapNotNull { index ->
        val item = array.optJSONObject(index) ?: return@mapNotNull null
        val name = item.optString("name").takeIf { it.isNotBlank() } ?: return@mapNotNull null
        parseRuntime(item, name)
    }
}

private fun parseRuntime(item: JSONObject, name: String): RuntimeEntry {
    val spec = item.optJSONObject("runtimeSpec") ?: JSONObject()
    val variant = itemKeyValue(spec, "variant").removePrefix("VARIANT_")
    val accelerator = itemKeyValue(spec, "accelerator").let { if (it == "NONE") "" else it }
    val shape = itemKeyValue(spec, "shape").removePrefix("SHAPE_")
    return RuntimeEntry(name, variant, accelerator, shape)
}

private fun itemKeyValue(json: JSONObject, key: String): String = json.optString(key).takeIf { it != "null" }.orEmpty()

private fun createColabSession(connection: McpConnection, runtimeName: String): String {
    requireTool(connection, "create_session")
    val result = McpClient.callTool(
        connection,
        "create_session",
        JSONObject().put("parent", runtimeName),
        "open Colab kernel session",
    )
    if (result.isError) throw IllegalStateException(result.text.ifBlank { "Colab could not open a kernel session." })
    val session = result.payload.optJSONObject("session")
    return (session?.optString("name") ?: result.payload.optString("name"))
        .takeIf { !it.isNullOrBlank() && it != "null" }
        ?: throw IllegalStateException("Colab did not return a kernel session name.")
}

@Composable
private fun inputColors() = TextFieldDefaults.colors(
    focusedTextColor = PrimaryText,
    unfocusedTextColor = PrimaryText,
    focusedContainerColor = Input,
    unfocusedContainerColor = Input,
    focusedIndicatorColor = Lime,
    unfocusedIndicatorColor = Line,
    focusedLabelColor = Lime,
    unfocusedLabelColor = SecondaryText,
    focusedPlaceholderColor = MutedText,
    unfocusedPlaceholderColor = MutedText,
    cursorColor = Lime,
)
