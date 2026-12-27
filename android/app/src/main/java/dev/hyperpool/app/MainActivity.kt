package dev.hyperpool.app

import android.os.Bundle
import android.os.Build
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.view.View
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Image
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CloudQueue
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Computer
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.Typography
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.input.PasswordVisualTransformation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

private data class HyperPalette(
    val background: Color,
    val surface: Color,
    val raised: Color,
    val input: Color,
    val line: Color,
    val strongLine: Color,
    val accent: Color,
    val strongAccent: Color,
    val onAccent: Color,
    val primaryText: Color,
    val secondaryText: Color,
    val mutedText: Color,
    val success: Color,
    val warning: Color,
    val error: Color,
    val warningSurface: Color,
    val warningBorder: Color,
    val errorSurface: Color,
    val errorBorder: Color,
    val selectedSurface: Color,
)

private val DarkPalette = HyperPalette(
    background = Color(0xFF0A0C09), surface = Color(0xFF141915), raised = Color(0xFF1B211C),
    input = Color(0xFF0C100D), line = Color(0xFF39443A), strongLine = Color(0xFF586857),
    accent = Color(0xFFA3E635), strongAccent = Color(0xFF8BCB25), onAccent = Color(0xFF0A0C09),
    primaryText = Color(0xFFF1F4EE), secondaryText = Color(0xFFB4BCB1), mutedText = Color(0xFF929C90),
    success = Color(0xFF4ADE80), warning = Color(0xFFFBBF24), error = Color(0xFFF87171),
    warningSurface = Color(0xFF1B1A12), warningBorder = Color(0xFF51472B),
    errorSurface = Color(0xFF1C1313), errorBorder = Color(0xFF573532), selectedSurface = Color(0xFF192018),
)

private val LightPalette = HyperPalette(
    background = Color(0xFFF4F6F1), surface = Color(0xFFFFFFFF), raised = Color(0xFFE8EDE6),
    input = Color(0xFFFFFFFF), line = Color(0xFF71846D), strongLine = Color(0xFF526A4B),
    accent = Color(0xFF315900), strongAccent = Color(0xFF315900), onAccent = Color(0xFFFFFFFF),
    primaryText = Color(0xFF152016), secondaryText = Color(0xFF3E4A3F), mutedText = Color(0xFF586458),
    success = Color(0xFF17612D), warning = Color(0xFF784900), error = Color(0xFFAA2528),
    warningSurface = Color(0xFFFFF5DF), warningBorder = Color(0xFFD6B66D),
    errorSurface = Color(0xFFFFEEEE), errorBorder = Color(0xFFD58B8B), selectedSurface = Color(0xFFEAF2E3),
)

private var activePalette by mutableStateOf(DarkPalette)
private val Ink get() = activePalette.background
private val Panel get() = activePalette.surface
private val Raised get() = activePalette.raised
private val Input get() = activePalette.input
private val Line get() = activePalette.line
private val StrongLine get() = activePalette.strongLine
private val Lime get() = activePalette.accent
private val LimeStrong get() = activePalette.strongAccent
private val OnAccent get() = activePalette.onAccent
private val PrimaryText get() = activePalette.primaryText
private val SecondaryText get() = activePalette.secondaryText
private val MutedText get() = activePalette.mutedText
private val Success get() = activePalette.success
private val Warning get() = activePalette.warning
private val ErrorColor get() = activePalette.error

private enum class ThemeMode(val title: String) { SYSTEM("System default"), LIGHT("Light"), DARK("Dark") }
private enum class AccentMode(val title: String) { LIME("Lime"), BLUE("Blue"), VIOLET("Violet") }

private fun makePalette(mode: ThemeMode, accent: AccentMode, systemDark: Boolean): HyperPalette {
    val dark = when (mode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val base = if (dark) DarkPalette else LightPalette
    val colors = when (accent) {
        AccentMode.LIME -> if (dark) Color(0xFFB7F36B) to Color(0xFF9FEA38) else Color(0xFF315900) to Color(0xFF315900)
        AccentMode.BLUE -> if (dark) Color(0xFF83D2FF) to Color(0xFF55B7F0) else Color(0xFF075F89) to Color(0xFF075F89)
        AccentMode.VIOLET -> if (dark) Color(0xFFD1B6FF) to Color(0xFFB88CFF) else Color(0xFF5930A4) to Color(0xFF5930A4)
    }
    return base.copy(accent = colors.first, strongAccent = colors.second)
}
private val DefaultTypography = Typography()
private val HyperPoolTypography = Typography(
    displayLarge = DefaultTypography.displayLarge.copy(fontFamily = FontFamily.SansSerif),
    displayMedium = DefaultTypography.displayMedium.copy(fontFamily = FontFamily.SansSerif),
    displaySmall = DefaultTypography.displaySmall.copy(fontFamily = FontFamily.SansSerif),
    headlineLarge = DefaultTypography.headlineLarge.copy(fontFamily = FontFamily.SansSerif),
    headlineMedium = DefaultTypography.headlineMedium.copy(fontFamily = FontFamily.SansSerif),
    headlineSmall = DefaultTypography.headlineSmall.copy(fontFamily = FontFamily.SansSerif),
    titleLarge = DefaultTypography.titleLarge.copy(fontFamily = FontFamily.SansSerif),
    titleMedium = DefaultTypography.titleMedium.copy(fontFamily = FontFamily.SansSerif),
    titleSmall = DefaultTypography.titleSmall.copy(fontFamily = FontFamily.SansSerif),
    bodyLarge = DefaultTypography.bodyLarge.copy(fontFamily = FontFamily.SansSerif),
    bodyMedium = DefaultTypography.bodyMedium.copy(fontFamily = FontFamily.SansSerif),
    bodySmall = DefaultTypography.bodySmall.copy(fontFamily = FontFamily.SansSerif),
    labelLarge = DefaultTypography.labelLarge.copy(fontFamily = FontFamily.SansSerif),
    labelMedium = DefaultTypography.labelMedium.copy(fontFamily = FontFamily.SansSerif),
    labelSmall = DefaultTypography.labelSmall.copy(fontFamily = FontFamily.SansSerif),
)

private data class ProviderInfo(
    val id: String,
    val name: String,
    val logoRes: Int?,
    val note: String,
    val gpu: Boolean,
    val auth: ProviderAuthPresentation = ProviderAuthPresentation(),
)

private data class ProviderAuthPresentation(
    val tokenLabel: String = "Bearer token (optional)",
    val connectIntro: String = "Connect an MCP server and inspect the tools it exposes.",
    val explanation: String = "Only connect to a server you trust. HyperPool sends the token only to this MCP endpoint.",
    val docsLabel: String? = null,
    val docsUrl: String? = null,
    val defaultEndpoint: String = "",
)

private val providerCatalog = listOf(
    ProviderInfo("kaggle", "Kaggle", R.drawable.provider_kaggle, "Notebook · GPU access varies", true),
    ProviderInfo(
        "colab", "Google Colab", R.drawable.provider_colab, "Notebook · CPU, GPU, or TPU", true,
        ProviderAuthPresentation(
            tokenLabel = "Google OAuth access token",
            connectIntro = "Connect to Colab and inspect its tools. Listing tools does not confirm that runtime calls are authorized.",
            explanation = "Colab calls need a current OAuth token with https://www.googleapis.com/auth/colaboratory. HyperPool does not yet launch Google sign-in.",
            docsLabel = "Colab authorization guide",
            docsUrl = "https://developers.google.com/colab/api/reference/mcp",
            defaultEndpoint = "https://colaboratory.googleapis.com/mcp",
        ),
    ),
    ProviderInfo("huggingface", "Hugging Face", R.drawable.provider_huggingface, "Spaces · hardware varies", true),
    ProviderInfo("lightning", "Lightning AI", R.drawable.provider_lightning, "Free tier and credits vary", true),
    ProviderInfo("github", "GitHub Actions", R.drawable.provider_github_actions, "Hosted CPU workflows", false),
    ProviderInfo("byo", "Your own worker", null, "Your device or server", true),
)

private enum class AppScreen(val title: String) {
    HOME("Home"), PROVIDERS("Providers"), TERMINAL("Run"), JOBS("Jobs"), SETTINGS("Settings"), TOOLS("MCP tools"),
    HELP("Help"), ABOUT("About"), JOB_DETAIL("Job details"),
}

private val mainScreens = listOf(AppScreen.HOME, AppScreen.PROVIDERS, AppScreen.TERMINAL, AppScreen.JOBS)

private enum class AccessState { UNVERIFIED, CONFIRMED, AUTH_REQUIRED }

private sealed interface ProviderConnectionState {
    val label: String

    data object Disconnected : ProviderConnectionState { override val label = "Not connected" }
    data object Anonymous : ProviderConnectionState { override val label = "Connected anonymously" }
    data object ToolsListed : ProviderConnectionState { override val label = "Tools listed" }
    data object AccessUnverified : ProviderConnectionState { override val label = "Access unverified" }
    data object AuthorizationRequired : ProviderConnectionState { override val label = "Authorization required" }
    data object AccessConfirmed : ProviderConnectionState { override val label = "Access confirmed" }
    data object Ready : ProviderConnectionState { override val label = "Ready" }
}

private fun providerConnectionState(
    connection: McpConnection?,
    access: AccessState,
    executionSupported: Boolean,
): ProviderConnectionState = when {
    access == AccessState.AUTH_REQUIRED -> ProviderConnectionState.AuthorizationRequired
    connection == null -> ProviderConnectionState.Disconnected
    connection.accessToken.isBlank() -> ProviderConnectionState.Anonymous
    access == AccessState.CONFIRMED && executionSupported -> ProviderConnectionState.Ready
    access == AccessState.CONFIRMED -> ProviderConnectionState.AccessConfirmed
    executionSupported -> ProviderConnectionState.AccessUnverified
    else -> ProviderConnectionState.ToolsListed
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

internal data class JobRun(
    val provider: String,
    val command: String,
    val state: String,
    val output: String,
    val error: Boolean,
    val createdAtMillis: Long = System.currentTimeMillis(),
)

class MainActivity : ComponentActivity() {
    private val resumeVersion = mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { HyperPoolApp(resumeVersion.intValue) }
    }

    override fun onResume() {
        super.onResume()
        resumeVersion.intValue += 1
    }
}

@Composable
private fun HyperPoolApp(resumeVersion: Int) {
    val activityContext = LocalContext.current
    val context = activityContext.applicationContext
    val preferences = remember { context.getSharedPreferences("hyperpool_preferences", Context.MODE_PRIVATE) }
    val credentialVault = remember { ConnectionVault(context) }
    val jobHistoryStore = remember { JobHistoryStore(context) }
    var themeMode by remember {
        mutableStateOf(runCatching { ThemeMode.valueOf(preferences.getString("theme", "SYSTEM").orEmpty()) }.getOrDefault(ThemeMode.SYSTEM))
    }
    var accentMode by remember {
        mutableStateOf(runCatching { AccentMode.valueOf(preferences.getString("accent", "LIME").orEmpty()) }.getOrDefault(AccentMode.LIME))
    }
    var rememberConnections by remember { mutableStateOf(preferences.getBoolean("remember_connections", false)) }
    var saveJobHistory by remember { mutableStateOf(preferences.getBoolean("save_job_history", false)) }
    var showFirstUseNotice by remember { mutableStateOf(!preferences.getBoolean("best_effort_notice_seen", false)) }
    var settingsBusy by remember { mutableStateOf(false) }
    var settingsBusyMessage by remember { mutableStateOf<String?>(null) }
    var settingsMessage by remember { mutableStateOf<String?>(null) }
    val systemDark = isSystemInDarkTheme()
    val useDarkPalette = when (themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val appPalette = makePalette(themeMode, accentMode, systemDark)
    SideEffect {
        if (activePalette != appPalette) activePalette = appPalette
        (activityContext as? ComponentActivity)?.window?.let { window ->
            window.statusBarColor = appPalette.background.toArgb()
            window.navigationBarColor = appPalette.background.toArgb()
            window.decorView.systemUiVisibility = if (useDarkPalette) 0 else {
                View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
            }
        }
    }
    var selectedProvider by remember { mutableStateOf("colab") }
    var screen by remember { mutableStateOf(AppScreen.HOME) }
    var settingsReturnScreen by remember { mutableStateOf(AppScreen.HOME) }
    var toolsReturnScreen by remember { mutableStateOf(AppScreen.SETTINGS) }
    var auxiliaryReturnScreen by remember { mutableStateOf(AppScreen.HOME) }
    var jobsReturnScreen by remember { mutableStateOf(AppScreen.JOBS) }
    var selectedJob by remember { mutableStateOf<JobRun?>(null) }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val commandDrafts = remember { mutableStateMapOf<String, String>() }
    var connectTarget by remember { mutableStateOf<ProviderInfo?>(null) }
    var runtimeChooser by remember { mutableStateOf<RuntimeChooserState?>(null) }
    var running by remember { mutableStateOf(false) }
    var runStatus by remember { mutableStateOf<String?>(null) }
    var runOutput by remember { mutableStateOf("") }
    var runError by remember { mutableStateOf<String?>(null) }
    var toolProviderId by remember { mutableStateOf("colab") }
    var selectedToolName by remember { mutableStateOf<String?>(null) }
    var toolArguments by remember { mutableStateOf("{}") }
    var toolRunning by remember { mutableStateOf(false) }
    var toolOutput by remember { mutableStateOf("") }
    var toolError by remember { mutableStateOf<String?>(null) }
    var retryAfterColabAuth by remember { mutableStateOf(false) }
    val connections = remember { mutableStateMapOf<String, McpConnection>() }
    val savedConnectionDrafts = remember { mutableStateMapOf<String, StoredConnection>() }
    val accessStates = remember { mutableStateMapOf<String, AccessState>() }
    val colabSessions = remember { mutableStateMapOf<String, String>() }
    val pendingRuntimeRequestIds = remember { mutableStateMapOf<String, String>() }
    val jobs = remember {
        mutableStateListOf<JobRun>().also { list ->
            if (saveJobHistory) list.addAll(runCatching { jobHistoryStore.loadRecent() }.getOrDefault(emptyList()))
        }
    }
    val scope = rememberCoroutineScope()
    val selectedProviderInfo = providerCatalog.first { it.id == selectedProvider }
    val selectedConnection = connections[selectedProvider]
    val command = commandDrafts[selectedProvider].orEmpty()
    val selectedCommandTool = selectedConnection?.let(McpClient::commandTool)
    val isColabCode = selectedCommandTool?.let(McpClient::isColabCodeTool) == true

    fun showSettings() {
        settingsReturnScreen = screen
        screen = AppScreen.SETTINGS
    }

    fun showTools() {
        toolsReturnScreen = screen
        if (connections[toolProviderId] == null) {
            toolProviderId = providerCatalog.firstOrNull { connections[it.id] != null }?.id ?: selectedProvider
        }
        screen = AppScreen.TOOLS
    }

    fun showAuxiliary(target: AppScreen) {
        auxiliaryReturnScreen = screen
        screen = target
    }

    fun openJobDetails(job: JobRun) {
        jobsReturnScreen = screen
        selectedJob = job
        screen = AppScreen.JOB_DETAIL
    }

    fun accessError(providerId: String, error: Throwable): String {
        val detail = error.message.orEmpty()
        val authorizationFailure = (error is McpHttpException && (error.statusCode == 401 || error.statusCode == 403)) ||
            (providerId == "colab" && Regex("\\b(401|403)\\b|unauthorized|forbidden|invalid credentials|invalid access token", RegexOption.IGNORE_CASE).containsMatchIn(detail))
        if (authorizationFailure) {
            accessStates[providerId] = AccessState.AUTH_REQUIRED
            val statusCode = (error as? McpHttpException)?.statusCode
                ?: Regex("\\b(401|403)\\b").find(detail)?.value?.toIntOrNull()
            return if (providerId == "colab") {
                if (statusCode == 401) {
                    "Google Colab rejected this request (HTTP 401). The access token may be expired or invalid. Add a current Google OAuth token with the Colab scope in Providers → Manage Google Colab, then retry."
                } else if (statusCode == 403) {
                    "Google Colab denied this request (HTTP 403). Check that the token includes the Colab scope, Colab API access is enabled, and a quota project is configured if Google requires one."
                } else {
                    detail.ifBlank { "Google Colab requires valid authorization. Update the token, then retry." }
                }
            } else {
                "The provider rejected this request${statusCode?.let { " (HTTP $it)" }.orEmpty()}. Update its credentials in Providers → Manage, then retry."
            }
        }
        return detail.ifBlank { "The provider request failed." }
    }

    fun recordAccessSuccess(providerId: String) {
        accessStates[providerId] = AccessState.CONFIRMED
    }

    fun validateColabAccess(connection: McpConnection) {
        if (connection.accessToken.isBlank()) {
            accessStates["colab"] = AccessState.AUTH_REQUIRED
            return
        }
        accessStates["colab"] = AccessState.UNVERIFIED
        scope.launch {
            try {
                val result = withContext(Dispatchers.IO) {
                    McpClient.callTool(connection, "list_runtimes", action = "check Colab access")
                }
                if (result.isError) throw IllegalStateException(result.text.ifBlank { "Colab rejected the runtime access check." })
                recordAccessSuccess("colab")
            } catch (error: Exception) {
                accessError("colab", error)
            }
        }
    }

    LaunchedEffect(resumeVersion) {
        connections["colab"]?.let(::validateColabAccess)
    }

    LaunchedEffect(Unit) {
        if (!rememberConnections) return@LaunchedEffect
        settingsBusy = true
        settingsBusyMessage = "Restoring saved provider connections…"
        settingsMessage = null
        try {
            val storedConnections = withContext(Dispatchers.IO) { credentialVault.read() }
            storedConnections.forEach { stored ->
                val provider = providerCatalog.firstOrNull { it.id == stored.providerId } ?: return@forEach
                savedConnectionDrafts[provider.id] = stored
                try {
                    val connection = withContext(Dispatchers.IO) {
                        McpClient.connect(stored.endpoint, stored.accessToken)
                    }
                    connections[provider.id] = connection
                    savedConnectionDrafts.remove(provider.id)
                    accessStates[provider.id] = if (provider.id == "colab" && stored.accessToken.isBlank()) {
                        AccessState.AUTH_REQUIRED
                    } else {
                        AccessState.UNVERIFIED
                    }
                    if (provider.id == "colab" && stored.accessToken.isNotBlank()) validateColabAccess(connection)
                } catch (error: Exception) {
                    accessError(provider.id, error)
                    settingsMessage = "Could not restore ${provider.name}: ${error.message ?: "connection failed"}"
                }
            }
        } catch (error: Exception) {
            settingsMessage = error.message ?: "Could not read saved provider credentials. Turn off connection storage to remove them."
        } finally {
            settingsBusy = false
            settingsBusyMessage = null
        }
    }

    BackHandler(enabled = screen in setOf(AppScreen.SETTINGS, AppScreen.TOOLS, AppScreen.HELP, AppScreen.ABOUT, AppScreen.JOB_DETAIL)) {
        screen = when (screen) {
            AppScreen.TOOLS -> toolsReturnScreen
            AppScreen.JOB_DETAIL -> jobsReturnScreen
            AppScreen.SETTINGS -> settingsReturnScreen
            else -> auxiliaryReturnScreen
        }
    }

    fun addJob(provider: String, text: String, status: String, output: String, failed: Boolean) {
        val job = JobRun(provider, text, status, output, failed)
        jobs.add(0, job)
        while (jobs.size > 100) jobs.removeAt(jobs.lastIndex)
        if (saveJobHistory) scope.launch(Dispatchers.IO) { runCatching { jobHistoryStore.append(job) } }
    }

    fun setRememberConnections(enabled: Boolean) {
        if (settingsBusy) return
        settingsBusy = true
        settingsBusyMessage = "Updating encrypted connection storage…"
        settingsMessage = null
        val connectionSnapshot = connections.toMap()
        scope.launch {
            try {
                withContext(Dispatchers.IO) {
                    if (enabled) credentialVault.write(connectionSnapshot) else credentialVault.clear()
                }
                preferences.edit().putBoolean("remember_connections", enabled).apply()
                rememberConnections = enabled
                if (!enabled) savedConnectionDrafts.clear()
                settingsMessage = if (enabled) "Provider credentials are encrypted with Android Keystore." else "Saved provider credentials were removed from this device."
            } catch (error: Exception) {
                settingsMessage = error.message ?: "Could not update connection storage."
            } finally {
                settingsBusy = false
                settingsBusyMessage = null
            }
        }
    }

    fun forgetProvider(providerId: String) {
        connections.remove(providerId)
        savedConnectionDrafts.remove(providerId)
        accessStates.remove(providerId)
        if (providerId == "colab") {
            colabSessions.clear()
            pendingRuntimeRequestIds.clear()
            runtimeChooser = null
        }
        if (selectedProvider == providerId) {
            runStatus = null
            runOutput = ""
            runError = null
        }
        if (toolProviderId == providerId) {
            selectedToolName = null
            toolArguments = "{}"
            toolOutput = ""
            toolError = null
        }
        connectTarget = null
        val providerName = providerCatalog.firstOrNull { it.id == providerId }?.name ?: "provider"
        settingsMessage = if (rememberConnections) {
            "Disconnected $providerName from HyperPool. Removing the saved endpoint and token from this device…"
        } else {
            "Disconnected $providerName from HyperPool. Session-only connection data was discarded. Provider-side sessions and account authorization remain active."
        }
        if (rememberConnections) {
            scope.launch {
                try {
                    withContext(Dispatchers.IO) { credentialVault.remove(providerId) }
                    settingsMessage = "Disconnected $providerName from HyperPool. The saved endpoint and token were removed from this device; provider-side sessions and account authorization remain active."
                } catch (error: Exception) {
                    settingsMessage = "Disconnected from HyperPool, but could not remove the saved credential: ${error.message ?: "storage error"}"
                }
            }
        }
    }

    fun setSaveJobHistory(enabled: Boolean) {
        if (settingsBusy) return
        settingsBusy = true
        settingsBusyMessage = "Updating local job history…"
        settingsMessage = null
        val jobSnapshot = jobs.toList()
        scope.launch {
            try {
                withContext(Dispatchers.IO) {
                    if (enabled) jobHistoryStore.saveRecent(jobSnapshot) else jobHistoryStore.clear()
                }
                preferences.edit().putBoolean("save_job_history", enabled).apply()
                saveJobHistory = enabled
                settingsMessage = if (enabled) "Job history is saved only on this device." else "Saved job history was removed from this device."
            } catch (error: Exception) {
                settingsMessage = error.message ?: "Could not update job history storage."
            } finally {
                settingsBusy = false
                settingsBusyMessage = null
            }
        }
    }

    fun selectProvider(id: String) {
        if (providerCatalog.none { it.id == id }) return
        selectedProvider = id
        runStatus = null
        runOutput = ""
        runError = null
        if (id == "colab") connections[id]?.let(::validateColabAccess)
    }

    fun clearLocalData() {
        if (settingsBusy) return
        settingsBusy = true
        settingsBusyMessage = "Removing saved connections and job history…"
        settingsMessage = null
        scope.launch {
            try {
                withContext(Dispatchers.IO) {
                    credentialVault.clear()
                    jobHistoryStore.clear()
                }
                connections.clear()
                savedConnectionDrafts.clear()
                accessStates.clear()
                colabSessions.clear()
                pendingRuntimeRequestIds.clear()
                jobs.clear()
                runStatus = null
                runOutput = ""
                runError = null
                toolOutput = ""
                toolError = null
                selectedToolName = null
                toolArguments = "{}"
                runtimeChooser = null
                connectTarget = null
                rememberConnections = false
                saveJobHistory = false
                preferences.edit()
                    .putBoolean("remember_connections", false)
                    .putBoolean("save_job_history", false)
                    .apply()
                settingsMessage = "Saved connections and job history were removed from this device."
            } catch (error: Exception) {
                settingsMessage = error.message ?: "Could not clear all local data."
            } finally {
                settingsBusy = false
                settingsBusyMessage = null
            }
        }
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
                recordAccessSuccess(selectedProvider)
                runOutput = output.ifBlank { "(Command completed with no output.)" }
                runStatus = "Completed · $toolName"
                addJob(providerName, submittedCommand, "Completed", runOutput, false)
            } catch (error: Exception) {
                runError = accessError(selectedProvider, error)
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
                recordAccessSuccess("colab")
                runtimeChooser = state
            } catch (error: Exception) {
                runtimeChooser = RuntimeChooserState(error = accessError("colab", error))
            }
        }
    }

    fun loadSpecs(connection: McpConnection) {
        runtimeChooser = (runtimeChooser ?: RuntimeChooserState()).copy(loading = true, error = null)
        scope.launch {
            try {
                val specs = withContext(Dispatchers.IO) { loadRuntimeSpecs(connection) }
                recordAccessSuccess("colab")
                runtimeChooser = (runtimeChooser ?: RuntimeChooserState()).copy(specs = specs, loading = false, error = null)
            } catch (error: Exception) {
                runtimeChooser = (runtimeChooser ?: RuntimeChooserState()).copy(
                    loading = false,
                    error = accessError("colab", error),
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
                recordAccessSuccess("colab")
                if (spec != null) pendingRuntimeRequestIds.remove(createRequestKey)
                runOutput = response.third.output
                runError = response.third.error
                runStatus = if (response.third.error == null) "Completed · ${response.first.title}" else "Python execution failed"
                addJob(providerName, submittedCode, if (response.third.error == null) "Completed" else "Failed", response.third.output, response.third.error != null)
                if (response.third.truncated) runOutput += "\n\n[Output truncated by Colab]"
            } catch (error: Exception) {
                runError = accessError("colab", error)
                runStatus = "Failed"
                addJob(providerName, submittedCode, "Failed", runError.orEmpty(), true)
            } finally {
                running = false
            }
        }
    }

    fun invokeMcpTool(connection: McpConnection, provider: ProviderInfo, tool: McpTool, argumentsText: String) {
        val arguments = try {
            JSONObject(argumentsText)
        } catch (_: Exception) {
            toolError = "Arguments must be a valid JSON object, for example: {\"name\": \"value\"}."
            toolOutput = ""
            return
        }
        validateToolArguments(tool, arguments)?.let { validationError ->
            toolError = validationError
            toolOutput = ""
            return
        }
        toolRunning = true
        toolOutput = ""
        toolError = null
        scope.launch {
            try {
                val result = withContext(Dispatchers.IO) {
                    McpClient.callTool(connection, tool.name, arguments, "call ${tool.name}")
                }
                recordAccessSuccess(provider.id)
                if (result.isError) throw IllegalStateException(result.text.ifBlank { "The provider reported that this tool call failed." })
                toolOutput = result.text.ifBlank { result.payload.toString(2) }
                    .ifBlank { "(Tool completed with no text output.)" }
                addJob(provider.name, "MCP · ${tool.name}", "Completed", toolOutput, false)
            } catch (error: Exception) {
                toolError = accessError(provider.id, error)
                addJob(provider.name, "MCP · ${tool.name}", "Failed", toolError.orEmpty(), true)
            } finally {
                toolRunning = false
            }
        }
    }

    val scheme = if (useDarkPalette) darkColorScheme(
        primary = appPalette.strongAccent,
        onPrimary = appPalette.onAccent,
        secondary = appPalette.accent,
        background = appPalette.background,
        onBackground = appPalette.primaryText,
        surface = appPalette.surface,
        onSurface = appPalette.primaryText,
        surfaceVariant = appPalette.raised,
        onSurfaceVariant = appPalette.secondaryText,
        outline = appPalette.line,
        error = appPalette.error,
    ) else lightColorScheme(
        primary = appPalette.strongAccent,
        onPrimary = appPalette.onAccent,
        secondary = appPalette.accent,
        background = appPalette.background,
        onBackground = appPalette.primaryText,
        surface = appPalette.surface,
        onSurface = appPalette.primaryText,
        surfaceVariant = appPalette.raised,
        onSurfaceVariant = appPalette.secondaryText,
        outline = appPalette.line,
        error = appPalette.error,
    )

    MaterialTheme(
        colorScheme = scheme,
        typography = HyperPoolTypography,
    ) {
        CompositionLocalProvider(
            LocalTextStyle provides LocalTextStyle.current.copy(fontFamily = FontFamily.SansSerif),
        ) {
            ModalNavigationDrawer(
                drawerState = drawerState,
                gesturesEnabled = screen !in setOf(AppScreen.SETTINGS, AppScreen.TOOLS, AppScreen.HELP, AppScreen.ABOUT, AppScreen.JOB_DETAIL),
                drawerContent = {
                    AppDrawer(
                        selectedProvider = selectedProviderInfo,
                        connections = connections,
                        accessStates = accessStates,
                        screen = screen,
                        version = appVersionLabel(activityContext),
                        onSelectProvider = { selectProvider(it); scope.launch { drawerState.close() } },
                        onOpenTools = { scope.launch { drawerState.close() }; toolProviderId = selectedProvider; showTools() },
                        onOpenSettings = { scope.launch { drawerState.close() }; showSettings() },
                        onOpenHelp = { scope.launch { drawerState.close() }; showAuxiliary(AppScreen.HELP) },
                        onOpenAbout = { scope.launch { drawerState.close() }; showAuxiliary(AppScreen.ABOUT) },
                    )
                },
            ) {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = Ink,
                    topBar = {
                        AppTopBar(
                            screen = screen,
                            provider = if (screen == AppScreen.TOOLS) providerCatalog.firstOrNull { it.id == toolProviderId } ?: selectedProviderInfo else selectedProviderInfo,
                            connectionState = run {
                                val chromeId = if (screen == AppScreen.TOOLS) toolProviderId else selectedProvider
                                val chromeConnection = connections[chromeId]
                                providerConnectionState(chromeConnection, accessStates[chromeId] ?: AccessState.UNVERIFIED, chromeConnection?.let(McpClient::commandTool) != null)
                            },
                            onMenu = { scope.launch { drawerState.open() } },
                            onBack = {
                                screen = when (screen) {
                                    AppScreen.TOOLS -> toolsReturnScreen
                                    AppScreen.JOB_DETAIL -> jobsReturnScreen
                                    AppScreen.SETTINGS -> settingsReturnScreen
                                    else -> auxiliaryReturnScreen
                                }
                            },
                        )
                    },
                    bottomBar = {
                        if (screen in mainScreens) {
                            NavigationBar(containerColor = Panel, contentColor = SecondaryText) {
                                mainScreens.forEach { destination ->
                                    val icon = when (destination) {
                                        AppScreen.HOME -> Icons.Outlined.Home
                                        AppScreen.PROVIDERS -> Icons.Outlined.CloudQueue
                                        AppScreen.TERMINAL -> Icons.Outlined.Code
                                        else -> Icons.Outlined.History
                                    }
                                    NavigationBarItem(
                                        selected = screen == destination,
                                        onClick = { screen = destination },
                                        icon = { Icon(icon, contentDescription = destination.title) },
                                        label = { Text(destination.title, fontSize = 11.sp) },
                                    )
                                }
                            }
                        }
                    },
                ) { insets ->
                    Surface(modifier = Modifier.fillMaxSize().padding(insets), color = Ink) {
                        when (screen) {
                            AppScreen.HOME -> HomeScreen(
                                selectedProviderId = selectedProvider,
                                connections = connections,
                                accessStates = accessStates,
                                latestJobs = jobs.take(2),
                                showBestEffortNotice = showFirstUseNotice,
                                onDismissNotice = {
                                    showFirstUseNotice = false
                                    preferences.edit().putBoolean("best_effort_notice_seen", true).apply()
                                },
                                onOpenHelp = { showAuxiliary(AppScreen.HELP) },
                                onSelectProvider = ::selectProvider,
                                onConnectProvider = { provider -> selectProvider(provider.id); connectTarget = provider },
                                onOpenRun = { screen = AppScreen.TERMINAL },
                                onOpenTools = { id -> toolProviderId = id; showTools() },
                                onOpenJobs = { screen = AppScreen.JOBS },
                                onOpenJob = ::openJobDetails,
                                onOpenProviders = { screen = AppScreen.PROVIDERS },
                            )
                            AppScreen.PROVIDERS -> ProvidersScreen(
                                selectedId = selectedProvider,
                                connections = connections,
                                accessStates = accessStates,
                                onSelect = ::selectProvider,
                                onConnect = { selectProvider(it.id); connectTarget = it },
                            )
                            AppScreen.TERMINAL -> TerminalScreen(
                                provider = selectedProviderInfo,
                                connection = selectedConnection,
                                commandTool = selectedCommandTool,
                                isColabCode = isColabCode,
                                command = command,
                                onCommandChange = { commandDrafts[selectedProvider] = it },
                                running = running,
                                runStatus = runStatus,
                                runError = runError,
                                runOutput = runOutput,
                                accessState = accessStates[selectedProvider] ?: AccessState.UNVERIFIED,
                                onOpenProviders = { screen = AppScreen.PROVIDERS },
                                onOpenTools = { toolProviderId = selectedProvider; showTools() },
                                onManageAccess = {
                                    retryAfterColabAuth = isColabCode
                                    connectTarget = selectedProviderInfo
                                },
                                onRun = {
                                    val connection = selectedConnection
                                    if (connection == null) {
                                        runError = "Connect an MCP server from Providers to continue."
                                        runStatus = "Not submitted"
                                    } else if (accessStates[selectedProvider] == AccessState.AUTH_REQUIRED || (isColabCode && connection.accessToken.isBlank())) {
                                        retryAfterColabAuth = isColabCode
                                        connectTarget = selectedProviderInfo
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
                            AppScreen.JOBS -> JobsScreen(
                                jobs = jobs,
                                historySaved = saveJobHistory,
                                onOpenSettings = { showSettings() },
                                onOpenTerminal = { screen = AppScreen.TERMINAL },
                                onOpenJob = ::openJobDetails,
                            )
                            AppScreen.SETTINGS -> SettingsScreen(
                                themeMode = themeMode,
                                accentMode = accentMode,
                                rememberConnections = rememberConnections,
                                saveJobHistory = saveJobHistory,
                                busy = settingsBusy,
                                busyMessage = settingsBusyMessage,
                                message = settingsMessage,
                                onOpenAbout = { showAuxiliary(AppScreen.ABOUT) },
                                onOpenTools = { showTools() },
                                onThemeChange = { value ->
                                    themeMode = value
                                    preferences.edit().putString("theme", value.name).apply()
                                },
                                onAccentChange = { value ->
                                    accentMode = value
                                    preferences.edit().putString("accent", value.name).apply()
                                },
                                onRememberConnectionsChange = ::setRememberConnections,
                                onSaveJobHistoryChange = ::setSaveJobHistory,
                                onClearLocalData = ::clearLocalData,
                            )
                            AppScreen.TOOLS -> ToolsScreen(
                                providers = providerCatalog,
                                connections = connections,
                                accessStates = accessStates,
                                selectedProviderId = toolProviderId,
                                selectedToolName = selectedToolName,
                                arguments = toolArguments,
                                running = toolRunning,
                                output = toolOutput,
                                error = toolError,
                                onOpenProviders = { screen = AppScreen.PROVIDERS },
                                onProviderSelected = { id ->
                                    toolProviderId = id
                                    selectedToolName = null
                                    toolArguments = "{}"
                                    toolOutput = ""
                                    toolError = null
                                },
                                onSelectTool = { tool ->
                                    selectedToolName = tool.name
                                    toolArguments = argumentTemplate(tool)
                                    toolOutput = ""
                                    toolError = null
                                },
                                onArgumentsChange = { toolArguments = it; toolError = null },
                                onInvoke = { connection, provider, tool -> invokeMcpTool(connection, provider, tool, toolArguments) },
                                onManageProvider = { connectTarget = it },
                            )
                            AppScreen.HELP -> HelpScreen(
                                onOpenProviders = { screen = AppScreen.PROVIDERS },
                                onOpenTools = { toolProviderId = selectedProvider; showTools() },
                            )
                            AppScreen.ABOUT -> AboutScreen(version = appVersionLabel(activityContext))
                            AppScreen.JOB_DETAIL -> selectedJob?.let { job ->
                                JobDetailScreen(
                                    job = job,
                                    onUseInRun = {
                                        val providerId = providerCatalog.firstOrNull { it.name == job.provider }?.id ?: selectedProvider
                                        selectProvider(providerId)
                                        commandDrafts[providerId] = job.command
                                        screen = AppScreen.TERMINAL
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    connectTarget?.let { target ->
        ConnectDialog(
            provider = target,
            existing = connections[target.id],
            saved = savedConnectionDrafts[target.id],
            persistent = rememberConnections,
            failureMessage = { error -> accessError(target.id, error) },
            onConnected = { connection ->
                connections[target.id] = connection
                savedConnectionDrafts.remove(target.id)
                if (rememberConnections) {
                    val connectionSnapshot = connections.toMap()
                    scope.launch {
                        try {
                            withContext(Dispatchers.IO) { credentialVault.write(connectionSnapshot) }
                        } catch (error: Exception) {
                            settingsMessage = error.message ?: "Could not save encrypted provider credentials."
                        }
                    }
                }
                val resumeAfterAuthorization = target.id == "colab" && retryAfterColabAuth && connection.accessToken.isNotBlank()
                retryAfterColabAuth = false
                accessStates[target.id] = if (target.id == "colab" && connection.accessToken.isBlank()) {
                    AccessState.AUTH_REQUIRED
                } else {
                    AccessState.UNVERIFIED
                }
                selectedProvider = target.id
                toolProviderId = target.id
                connectTarget = null
                runStatus = null
                runOutput = ""
                runError = null
                if (target.id == "colab" && connection.accessToken.isNotBlank()) {
                    if (resumeAfterAuthorization) openRuntimeChooser(connection) else validateColabAccess(connection)
                }
            },
            onDisconnect = { forgetProvider(target.id) },
            onDismiss = { connectTarget = null },
        )
    }

    runtimeChooser?.let { state ->
        ColabRuntimeDialog(
            state = state,
            onDismiss = { runtimeChooser = null },
            onManageAccess = {
                runtimeChooser = null
                retryAfterColabAuth = true
                connectTarget = providerCatalog.first { it.id == "colab" }
            },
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

private fun appVersionLabel(context: Context): String = runCatching {
    @Suppress("DEPRECATION")
    val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
    "${packageInfo.versionName ?: "Unknown"} · build ${if (Build.VERSION.SDK_INT >= 28) packageInfo.longVersionCode else packageInfo.versionCode.toLong()}"
}.getOrDefault("Version unavailable")

@Composable
private fun AppTopBar(
    screen: AppScreen,
    provider: ProviderInfo,
    connectionState: ProviderConnectionState,
    onMenu: () -> Unit,
    onBack: () -> Unit,
) {
    Surface(color = Panel, tonalElevation = 0.dp) {
        Row(
            modifier = Modifier.fillMaxWidth().statusBarsPadding().heightIn(min = 60.dp).padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = if (screen in mainScreens) onMenu else onBack, modifier = Modifier.size(48.dp)) {
                Icon(
                    if (screen in mainScreens) Icons.Outlined.Menu else Icons.Outlined.ArrowBack,
                    contentDescription = if (screen in mainScreens) "Open navigation menu" else "Back",
                    tint = SecondaryText,
                )
            }
            Text(screen.title, color = PrimaryText, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (screen in mainScreens) {
                val providerLabel = when (provider.id) {
                    "colab" -> "Colab"
                    "huggingface" -> "Hugging Face"
                    "lightning" -> "Lightning"
                    "github" -> "GitHub"
                    "byo" -> "Worker"
                    else -> provider.name
                }
                val statusLabel = when (connectionState) {
                    ProviderConnectionState.Disconnected -> "Offline"
                    ProviderConnectionState.Anonymous -> "Anonymous"
                    ProviderConnectionState.ToolsListed -> "Connected"
                    ProviderConnectionState.AccessUnverified -> "Checking"
                    ProviderConnectionState.AuthorizationRequired -> "Auth needed"
                    ProviderConnectionState.AccessConfirmed -> "Authorized"
                    ProviderConnectionState.Ready -> "Ready"
                }
                StatusPill(
                    label = "$providerLabel · $statusLabel",
                    positive = connectionState is ProviderConnectionState.Ready || connectionState is ProviderConnectionState.AccessConfirmed,
                    error = connectionState is ProviderConnectionState.AuthorizationRequired,
                    modifier = Modifier.padding(end = 8.dp).widthIn(max = 142.dp),
                )
            }
        }
    }
}

@Composable
private fun AppDrawer(
    selectedProvider: ProviderInfo,
    connections: Map<String, McpConnection>,
    accessStates: Map<String, AccessState>,
    screen: AppScreen,
    version: String,
    onSelectProvider: (String) -> Unit,
    onOpenTools: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenHelp: () -> Unit,
    onOpenAbout: () -> Unit,
) {
    var providerExpanded by remember { mutableStateOf(false) }
    ModalDrawerSheet(drawerContainerColor = Panel) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 8.dp)) {
                Image(painterResource(R.drawable.hyperpool_logo), contentDescription = "HyperPool logo", modifier = Modifier.size(40.dp))
                Spacer(Modifier.width(10.dp))
                Column {
                    Text("HyperPool", color = PrimaryText, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text("Compute control", color = MutedText, fontSize = 11.sp)
                }
            }
            HorizontalDivider(color = Line)
            Eyebrow("CURRENT PROVIDER")
            Box {
                OutlinedButton(
                    onClick = { providerExpanded = true },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                    border = BorderStroke(1.dp, Line),
                ) {
                    ProviderMark(selectedProvider, selected = false, size = 30)
                    Spacer(Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.Start) {
                        Text(selectedProvider.name, color = PrimaryText, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Text(if (connections[selectedProvider.id] == null) "Not connected" else "${connections[selectedProvider.id]?.tools?.size ?: 0} tools connected", color = SecondaryText, fontSize = 10.sp)
                    }
                    Icon(Icons.Outlined.ExpandMore, contentDescription = "Choose provider", tint = SecondaryText)
                }
                DropdownMenu(expanded = providerExpanded, onDismissRequest = { providerExpanded = false }) {
                    providerCatalog.forEach { provider ->
                        val connection = connections[provider.id]
                        val state = providerConnectionState(connection, accessStates[provider.id] ?: AccessState.UNVERIFIED, connection?.let(McpClient::commandTool) != null)
                        DropdownMenuItem(
                            text = { Text("${provider.name} · ${if (connection == null) "Not connected" else state.label}") },
                            onClick = { providerExpanded = false; onSelectProvider(provider.id) },
                        )
                    }
                }
            }
            HorizontalDivider(color = Line, modifier = Modifier.padding(vertical = 4.dp))
            DrawerAction("MCP tools", Icons.Outlined.Code, selected = screen == AppScreen.TOOLS, onClick = onOpenTools)
            DrawerAction("Settings", Icons.Outlined.Settings, selected = screen == AppScreen.SETTINGS, onClick = onOpenSettings)
            DrawerAction("Help & report a bug", Icons.Outlined.HelpOutline, selected = screen == AppScreen.HELP, onClick = onOpenHelp)
            DrawerAction("About", Icons.Outlined.Info, selected = screen == AppScreen.ABOUT, onClick = onOpenAbout)
            Spacer(Modifier.height(4.dp))
            Text(version, color = MutedText, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 12.dp))
        }
    }
}

@Composable
private fun DrawerAction(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, selected: Boolean, onClick: () -> Unit) {
    NavigationDrawerItem(
        label = { Text(label, fontSize = 13.sp) },
        icon = { Icon(icon, contentDescription = null) },
        selected = selected,
        onClick = onClick,
        modifier = Modifier.heightIn(min = 48.dp),
    )
}

@Composable
private fun HomeScreen(
    selectedProviderId: String,
    connections: Map<String, McpConnection>,
    accessStates: Map<String, AccessState>,
    latestJobs: List<JobRun>,
    showBestEffortNotice: Boolean,
    onDismissNotice: () -> Unit,
    onOpenHelp: () -> Unit,
    onSelectProvider: (String) -> Unit,
    onConnectProvider: (ProviderInfo) -> Unit,
    onOpenRun: () -> Unit,
    onOpenTools: (String) -> Unit,
    onOpenJobs: () -> Unit,
    onOpenJob: (JobRun) -> Unit,
    onOpenProviders: () -> Unit,
) {
    val connected = providerCatalog.filter { connections[it.id] != null }
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(top = 12.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Compute overview", color = PrimaryText, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Text("${connected.size} connected", color = SecondaryText, fontSize = 12.sp)
        }
        if (showBestEffortNotice) AvailabilityCard(onDismiss = onDismissNotice, onHelp = onOpenHelp)
        if (connected.isEmpty()) {
            CardShell(color = Raised) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Connect your first provider", color = PrimaryText, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    Text("Add a trusted MCP endpoint to inspect its tools and see what it can run.", color = SecondaryText, fontSize = 13.sp, lineHeight = 18.sp)
                    ButtonPrimary("Browse providers", onOpenProviders, Modifier.fillMaxWidth())
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Quick connect", color = PrimaryText, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                TextButtonLike("All providers", onOpenProviders)
            }
            providerCatalog.take(3).forEach { provider ->
                CardShell {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ProviderMark(provider, selected = false, size = 38)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(provider.name, color = PrimaryText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            Text(provider.note, color = SecondaryText, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        ButtonSecondary("Connect", { onConnectProvider(provider) })
                    }
                }
            }
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Connected", color = PrimaryText, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                Text("${connected.size} provider${if (connected.size == 1) "" else "s"}", color = MutedText, fontSize = 12.sp)
            }
            connected.forEach { provider ->
                val connection = connections.getValue(provider.id)
                val executionSupported = McpClient.commandTool(connection) != null
                val connectionState = providerConnectionState(connection, accessStates[provider.id] ?: AccessState.UNVERIFIED, executionSupported)
                CardShell(color = if (provider.id == selectedProviderId) activePalette.selectedSurface else Panel) {
                    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            ProviderMark(provider, provider.id == selectedProviderId, 38)
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(provider.name, color = PrimaryText, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                                Text("${connection.tools.size} MCP tools · ${connectionState.label}", color = if (connectionState is ProviderConnectionState.AuthorizationRequired) ErrorColor else SecondaryText, fontSize = 11.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                            StatusPill(
                                label = connectionState.label,
                                positive = connectionState is ProviderConnectionState.Ready || connectionState is ProviderConnectionState.AccessConfirmed,
                                error = connectionState is ProviderConnectionState.AuthorizationRequired,
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ButtonPrimary(
                                if (executionSupported) "Run" else "Open tools",
                                {
                                    onSelectProvider(provider.id)
                                    if (executionSupported) onOpenRun() else onOpenTools(provider.id)
                                },
                                Modifier.weight(1f),
                            )
                            ButtonSecondary("Manage", { onSelectProvider(provider.id); onOpenProviders() }, Modifier.weight(1f))
                        }
                    }
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Recent runs", color = PrimaryText, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            TextButtonLike("See all", onOpenJobs)
        }
        if (latestJobs.isEmpty()) {
            CardShell(color = Raised) {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("No runs yet", color = PrimaryText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Text("Provider calls and their output will appear here.", color = SecondaryText, fontSize = 12.sp, lineHeight = 17.sp)
                }
            }
        } else latestJobs.forEach { job -> JobCard(job, compact = true, onClick = { onOpenJob(job) }) }
    }
}

@Composable
private fun TextButtonLike(label: String, onClick: () -> Unit) {
    Text(label, color = Lime, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.clickable(role = Role.Button, onClick = onClick).padding(8.dp))
}

@Composable
private fun AvailabilityCard(onDismiss: (() -> Unit)? = null, onHelp: (() -> Unit)? = null, compact: Boolean = false) {
    CardShell(border = BorderStroke(1.dp, activePalette.warningBorder), color = activePalette.warningSurface) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Icon(Icons.Outlined.Info, contentDescription = null, tint = Warning, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(10.dp))
                Column {
                    Text("Free compute is best effort", color = Warning, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(3.dp))
                    Text(
                        if (compact) "Quotas and GPU access can change. Unknown means the provider does not expose live status."
                        else "Quotas and GPU access can change. HyperPool only shows availability when the provider confirms it.",
                        color = SecondaryText, fontSize = 12.sp, lineHeight = 17.sp,
                    )
                }
            }
            if (onDismiss != null || onHelp != null) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    onDismiss?.let { ButtonSecondary("Got it", it, Modifier.weight(1f)) }
                    onHelp?.let { ButtonSecondary("Help", it, Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
private fun ProvidersScreen(
    selectedId: String,
    connections: Map<String, McpConnection>,
    accessStates: Map<String, AccessState>,
    onSelect: (String) -> Unit,
    onConnect: (ProviderInfo) -> Unit,
) {
    val connected = providerCatalog.filter { connections[it.id] != null }
    val available = providerCatalog.filter { connections[it.id] == null }
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(top = 12.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(verticalAlignment = Alignment.Bottom, modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Providers", color = PrimaryText, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text("Connect a trusted MCP endpoint, then inspect its tools.", color = SecondaryText, fontSize = 13.sp)
            }
            Text("${providerCatalog.size}", color = MutedText, fontSize = 13.sp)
        }
        if (connected.isNotEmpty()) {
            Eyebrow("CONNECTED · ${connected.size}")
            connected.forEach { provider ->
                val connection = connections[provider.id]
                ProviderCard(
                    provider = provider,
                    selected = selectedId == provider.id,
                    connection = connection,
                    connectionState = providerConnectionState(connection, accessStates[provider.id] ?: AccessState.UNVERIFIED, connection?.let(McpClient::commandTool) != null),
                    onSelect = { onSelect(provider.id) },
                    onConnect = { onConnect(provider) },
                )
            }
        }
        Eyebrow("AVAILABLE · ${available.size}")
        available.forEach { provider ->
            ProviderCard(
                provider = provider,
                selected = selectedId == provider.id,
                connection = null,
                connectionState = ProviderConnectionState.Disconnected,
                onSelect = { onSelect(provider.id) },
                onConnect = { onConnect(provider) },
            )
        }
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
    accessState: AccessState,
    onOpenProviders: () -> Unit,
    onOpenTools: () -> Unit,
    onManageAccess: () -> Unit,
    onRun: () -> Unit,
) {
    val executionSupported = connection != null && commandTool != null
    val connectionState = providerConnectionState(connection, accessState, executionSupported)
    val authorizationRequired = connectionState is ProviderConnectionState.AuthorizationRequired
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            when {
                connection == null -> "Connect a provider to run code or browse its tools."
                commandTool == null -> "This provider exposes MCP tools but no supported command runner."
                isColabCode -> "Run Python in a Colab runtime you choose."
                else -> "Send a command to ${provider.name}."
            },
            color = SecondaryText, fontSize = 13.sp, lineHeight = 18.sp,
        )
        if (connection != null) {
            CardShell(modifier = Modifier.clickable(role = Role.Button, onClick = onOpenProviders)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ProviderMark(provider, selected = executionSupported, size = 36)
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(provider.name, color = PrimaryText, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        Text(
                            when {
                                commandTool == null -> "${connection.tools.size} tools · no command runner"
                                isColabCode -> "Python execution via execute_code"
                                else -> "Command tool · ${commandTool.name}"
                            },
                            color = SecondaryText, fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Text("Change", color = Lime, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        if (commandTool != null) {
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
                        enabled = !authorizationRequired,
                        textStyle = TextStyle(color = PrimaryText, fontFamily = FontFamily.Monospace, fontSize = 14.sp, lineHeight = 21.sp),
                        placeholder = { Text(if (isColabCode) "print(\"Hello from Colab\")\n2 + 2" else "python train.py --epochs 10", color = MutedText, fontFamily = FontFamily.Monospace, fontSize = 14.sp) },
                        shape = RoundedCornerShape(12.dp), colors = inputColors(),
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = onRun,
                        enabled = !running && connection != null && (authorizationRequired || command.isNotBlank()),
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = LimeStrong, contentColor = OnAccent, disabledContainerColor = Raised, disabledContentColor = MutedText),
                    ) {
                        if (running) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Lime, strokeWidth = 2.dp)
                            Spacer(Modifier.width(8.dp))
                        }
                        Text(if (running) runStatus ?: "Working…" else if (authorizationRequired) "Authorize to run" else if (isColabCode) "Run Python" else "Run command", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        when {
                            authorizationRequired -> "Update provider credentials to unlock execution."
                            command.isBlank() -> if (isColabCode) "Enter Python code to enable execution." else "Enter a command to enable execution."
                            isColabCode -> "Run opens a runtime picker. Creating a runtime can use Colab quota."
                            else -> "Submits this text to ${commandTool.name} on ${provider.name}."
                        },
                        color = MutedText, fontSize = 12.sp, lineHeight = 17.sp,
                    )
                }
            }
        } else if (connection == null) {
            EmptyPanel("No provider connected", "Choose a provider and connect its MCP endpoint to get started.", onOpenProviders, "Choose a provider")
        } else {
            EmptyPanel("MCP tools are available", "${connection.tools.size} tools are available from ${provider.name}. Browse the list to find an action.", onOpenTools, "Open MCP tools")
        }
        if (authorizationRequired) ButtonSecondary("Manage ${provider.name} access", onManageAccess, Modifier.fillMaxWidth())
        if (runStatus != null) StatusLine(runStatus, runError != null)
        if (commandTool != null && (runError != null || runOutput.isNotBlank())) OutputPanel(runStatus, runError, runOutput, commandTool.name)
    }
}

@Composable
private fun JobsScreen(
    jobs: List<JobRun>,
    historySaved: Boolean,
    onOpenSettings: () -> Unit,
    onOpenTerminal: () -> Unit,
    onOpenJob: (JobRun) -> Unit,
) {
    var filter by remember { mutableStateOf("All") }
    val visible = when (filter) {
        "Completed" -> jobs.filterNot { it.error }
        "Failed" -> jobs.filter { it.error }
        else -> jobs
    }
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(top = 12.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(if (historySaved) "Saved locally on this device." else "Execution attempts from this app session.", color = SecondaryText, fontSize = 13.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("All", "Completed", "Failed").forEach { option ->
                JobFilterButton(label = option, selected = filter == option, onClick = { filter = option }, modifier = Modifier.weight(1f))
            }
        }
        if (visible.isEmpty()) {
            EmptyPanel("No ${if (filter == "All") "runs" else filter.lowercase() + " runs"} yet", "A provider call appears here after you run a command or use an MCP tool.", onOpenTerminal, "Open Run")
        } else visible.forEach { job -> JobCard(job, compact = false, onClick = { onOpenJob(job) }) }
        if (historySaved) {
            InfoPanel("The latest 100 job records are stored on this device. Output is encrypted with Android Keystore; provider and command metadata stays in SQLite.")
        } else {
            CardShell(color = Raised) {
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text("History is session only", color = PrimaryText, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text("Turn on saved history to keep encrypted output after the app closes.", color = SecondaryText, fontSize = 12.sp, lineHeight = 17.sp)
                    ButtonSecondary("Open privacy settings", onOpenSettings, Modifier.fillMaxWidth())
                }
            }
        }
    }
}

@Composable
private fun JobFilterButton(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(10.dp)
    if (selected) {
        Button(
            onClick = onClick,
            modifier = modifier.heightIn(min = 48.dp),
            shape = shape,
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp, vertical = 0.dp),
            colors = ButtonDefaults.buttonColors(containerColor = LimeStrong, contentColor = OnAccent),
        ) {
            Text(label, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    } else {
        OutlinedButton(
            onClick = onClick,
            modifier = modifier.heightIn(min = 48.dp),
            shape = shape,
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp, vertical = 0.dp),
            border = BorderStroke(1.dp, Line),
        ) {
            Text(label, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Lime)
        }
    }
}

@Composable
private fun SettingsScreen(
    themeMode: ThemeMode,
    accentMode: AccentMode,
    rememberConnections: Boolean,
    saveJobHistory: Boolean,
    busy: Boolean,
    busyMessage: String?,
    message: String?,
    onOpenAbout: () -> Unit,
    onOpenTools: () -> Unit,
    onThemeChange: (ThemeMode) -> Unit,
    onAccentChange: (AccentMode) -> Unit,
    onRememberConnectionsChange: (Boolean) -> Unit,
    onSaveJobHistoryChange: (Boolean) -> Unit,
    onClearLocalData: () -> Unit,
) {
    var developerExpanded by remember { mutableStateOf(false) }
    var confirmClear by remember { mutableStateOf(false) }
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Choose how HyperPool looks and what it keeps on this device.", color = SecondaryText, fontSize = 13.sp)
        CardShell {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Eyebrow("APPEARANCE")
                PreferenceDropdown("Theme", themeMode.title, ThemeMode.entries.map { it.title }) { title -> ThemeMode.entries.firstOrNull { it.title == title }?.let(onThemeChange) }
                PreferenceDropdown("Accent color", accentMode.title, AccentMode.entries.map { it.title }) { title -> AccentMode.entries.firstOrNull { it.title == title }?.let(onAccentChange) }
            }
        }
        CardShell {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Eyebrow("PRIVACY & DATA")
                PreferenceSwitch("Remember provider connections", "Encrypt endpoints and bearer tokens with Android Keystore. HyperPool reconnects on the next launch.", rememberConnections, !busy, onRememberConnectionsChange)
                PreferenceSwitch("Save job history", "Keep the latest 100 call records locally. Job output is encrypted with Android Keystore.", saveJobHistory, !busy, onSaveJobHistoryChange)
                if (busy) Text(busyMessage ?: "Saving settings…", color = Lime, fontSize = 11.sp)
                message?.let { Text(it, color = if (it.startsWith("Could not")) ErrorColor else Success, fontSize = 11.sp, lineHeight = 16.sp) }
                ButtonSecondary("Clear saved connections and job history", { confirmClear = true }, Modifier.fillMaxWidth())
            }
        }
        CardShell {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Eyebrow("ABOUT")
                Text("HyperPool is an open-source Android control app for compute providers connected through MCP.", color = SecondaryText, fontSize = 12.sp, lineHeight = 17.sp)
                ButtonSecondary("About HyperPool", onOpenAbout, Modifier.fillMaxWidth())
            }
        }
        CardShell {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Developer tools", color = PrimaryText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Text("Advanced MCP inspection", color = SecondaryText, fontSize = 11.sp)
                }
                OutlinedButton(onClick = { developerExpanded = !developerExpanded }, modifier = Modifier.heightIn(min = 48.dp), border = BorderStroke(1.dp, Line)) {
                    Text(if (developerExpanded) "Hide" else "Show", color = Lime, fontSize = 11.sp)
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.Outlined.ExpandMore, contentDescription = null, tint = SecondaryText)
                }
            }
            if (developerExpanded) {
                Spacer(Modifier.height(8.dp))
                Text("Inspect provider tool schemas and make direct MCP tool calls.", color = SecondaryText, fontSize = 12.sp, lineHeight = 17.sp)
                ButtonPrimary("Open MCP tool console", onOpenTools, Modifier.fillMaxWidth())
            }
        }
    }
    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("Clear local data?") },
            text = { Text("This disconnects providers in HyperPool and removes saved connection details and saved job history from this device. It does not revoke access at a provider.") },
            confirmButton = { Button(onClick = { confirmClear = false; onClearLocalData() }, enabled = !busy) { Text("Clear data") } },
            dismissButton = { OutlinedButton(onClick = { confirmClear = false }) { Text("Cancel") } },
        )
    }
}

@Composable
private fun PreferenceDropdown(label: String, value: String, options: List<String>, onSelected: (String) -> Unit) {
    var expanded by remember(label) { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, color = SecondaryText, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Box {
            OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp), border = BorderStroke(1.dp, Line)) {
                Text(value, color = PrimaryText, modifier = Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.Start)
                Icon(Icons.Outlined.ExpandMore, contentDescription = null, tint = SecondaryText)
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                options.forEach { option -> DropdownMenuItem(text = { Text(option) }, onClick = { expanded = false; onSelected(option) }) }
            }
        }
    }
}

@Composable
private fun PreferenceSwitch(title: String, detail: String, checked: Boolean, enabled: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().heightIn(min = 60.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f).padding(vertical = 8.dp, horizontal = 2.dp)) {
            Text(title, color = PrimaryText, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text(detail, color = SecondaryText, fontSize = 11.sp, lineHeight = 15.sp)
        }
        Switch(checked = checked, enabled = enabled, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun ToolsScreen(
    providers: List<ProviderInfo>,
    connections: Map<String, McpConnection>,
    accessStates: Map<String, AccessState>,
    selectedProviderId: String,
    selectedToolName: String?,
    arguments: String,
    running: Boolean,
    output: String,
    error: String?,
    onOpenProviders: () -> Unit,
    onProviderSelected: (String) -> Unit,
    onSelectTool: (McpTool) -> Unit,
    onArgumentsChange: (String) -> Unit,
    onInvoke: (McpConnection, ProviderInfo, McpTool) -> Unit,
    onManageProvider: (ProviderInfo) -> Unit,
) {
    val provider = providers.firstOrNull { it.id == selectedProviderId } ?: providers.first()
    val connection = connections[selectedProviderId]
    val accessState = accessStates[selectedProviderId] ?: AccessState.UNVERIFIED
    val connectionState = providerConnectionState(connection, accessState, connection?.let(McpClient::commandTool) != null)
    val selectedTool = connection?.tools?.firstOrNull { it.name == selectedToolName }
    var search by remember { mutableStateOf("") }
    var providerMenuExpanded by remember { mutableStateOf(false) }
    var showRawArguments by remember(selectedToolName) { mutableStateOf(false) }
    var showSchema by remember(selectedToolName) { mutableStateOf(false) }
    val argumentDrafts = remember(selectedToolName) { mutableStateMapOf<String, String>() }
    val numericDraftsValid = selectedTool?.let { !hasInvalidNumericDraft(it, argumentDrafts) } ?: true
    val connectedProviders = providers.filter { connections[it.id] != null }
    val matchingTools = connection?.tools.orEmpty().filter {
        search.isBlank() || it.name.contains(search, ignoreCase = true) || it.description.contains(search, ignoreCase = true)
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Browse and call tools exposed by a connected provider.", color = SecondaryText, fontSize = 13.sp)
            }
            Text("${connection?.tools?.size ?: 0} tools", color = MutedText, fontSize = 11.sp)
        }

        if (connectedProviders.isEmpty()) {
            EmptyPanel("No provider connected", "Connect an MCP endpoint to browse and call its tools.", onOpenProviders, "Open providers")
        } else {
            Box {
                OutlinedButton(
                    onClick = { providerMenuExpanded = true },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    border = BorderStroke(1.dp, Line),
                    shape = RoundedCornerShape(11.dp),
                ) {
                    ProviderMark(provider, selected = false, size = 28)
                    Spacer(Modifier.width(8.dp))
                    Text(provider.name, color = PrimaryText, modifier = Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.Start)
                    Text("Change", color = Lime, fontSize = 11.sp)
                }
                DropdownMenu(expanded = providerMenuExpanded, onDismissRequest = { providerMenuExpanded = false }) {
                    connectedProviders.forEach { option ->
                        DropdownMenuItem(
                            text = { Text("${option.name} · ${connections[option.id]?.tools?.size ?: 0} tools") },
                            onClick = { providerMenuExpanded = false; onProviderSelected(option.id) },
                        )
                    }
                }
            }

            if (connectionState is ProviderConnectionState.AuthorizationRequired) {
                CardShell(border = BorderStroke(1.dp, activePalette.errorBorder), color = activePalette.errorSurface) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Provider authorization is required", color = ErrorColor, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Text("Tool calls are currently rejected. Update this provider's credentials, then retry.", color = SecondaryText, fontSize = 12.sp)
                        ButtonSecondary("Manage ${provider.name}", { onManageProvider(provider) }, Modifier.fillMaxWidth())
                    }
                }
            }

            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Search tools") },
                singleLine = true,
                colors = inputColors(),
            )

            selectedTool?.let { tool ->
                CardShell(border = BorderStroke(1.dp, StrongLine)) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(tool.name.replace('_', ' ').replace('-', ' ').replaceFirstChar { it.uppercase() }, color = PrimaryText, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        Text(tool.name, color = MutedText, fontFamily = FontFamily.Monospace, fontSize = 10.sp)
                        if (tool.description.isNotBlank()) {
                            Text(tool.description, color = SecondaryText, fontSize = 12.sp, lineHeight = 17.sp)
                        }
                        val required = tool.inputSchema.optJSONArray("required")
                        val requiredText = if (required == null || required.length() == 0) "No required fields" else
                            (0 until required.length()).joinToString(", ") { required.optString(it) }
                        Text("Required: $requiredText", color = MutedText, fontSize = 11.sp)
                        SchemaArgumentForm(
                            tool = tool,
                            arguments = arguments,
                            drafts = argumentDrafts,
                            onArgumentsChange = onArgumentsChange,
                        )
                        OutlinedButton(
                            onClick = { showRawArguments = !showRawArguments },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp),
                            border = BorderStroke(1.dp, Line),
                        ) {
                            Text(if (showRawArguments) "Hide advanced JSON" else "Edit advanced JSON", color = Lime, fontSize = 12.sp)
                        }
                        if (showRawArguments) {
                            OutlinedTextField(
                                value = arguments,
                                onValueChange = { argumentDrafts.clear(); onArgumentsChange(it) },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 110.dp, max = 230.dp),
                                label = { Text("Arguments (JSON)") },
                                textStyle = TextStyle(color = PrimaryText, fontFamily = FontFamily.Monospace, fontSize = 12.sp, lineHeight = 18.sp),
                                colors = inputColors(),
                            )
                        }
                        OutlinedButton(
                            onClick = { showSchema = !showSchema },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp),
                            border = BorderStroke(1.dp, Line),
                        ) { Text(if (showSchema) "Hide schema details" else "Show schema details", color = SecondaryText, fontSize = 12.sp) }
                        if (showSchema) {
                            SelectionContainer {
                                Text(tool.inputSchema.toString(2), color = MutedText, fontFamily = FontFamily.Monospace, fontSize = 10.sp, lineHeight = 14.sp, modifier = Modifier.fillMaxWidth().heightIn(max = 180.dp).verticalScroll(rememberScrollState()))
                            }
                        }
                        Text(
                            "This sends a request to ${provider.name}. Some tools can change account resources or consume quota.",
                            color = Warning,
                            fontSize = 11.sp,
                            lineHeight = 16.sp,
                        )
                        Button(
                            onClick = { if (connection != null) onInvoke(connection, provider, tool) },
                            enabled = connection != null && !running && numericDraftsValid,
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(11.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = LimeStrong, contentColor = OnAccent, disabledContainerColor = Raised, disabledContentColor = MutedText),
                        ) {
                            if (running) CircularProgressIndicator(modifier = Modifier.size(18.dp), color = OnAccent, strokeWidth = 2.dp)
                            else if (!numericDraftsValid) Text("Enter a valid number", fontWeight = FontWeight.Bold)
                            else Text("Call tool", fontWeight = FontWeight.Bold)
                        }
                        if (error != null || output.isNotBlank()) {
                            Text(if (error != null) "Call failed" else "Tool response", color = if (error != null) ErrorColor else Success, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            SelectionContainer {
                                Text(
                                    error ?: output,
                                    color = PrimaryText,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    lineHeight = 16.sp,
                                    modifier = Modifier.fillMaxWidth().heightIn(max = 250.dp).verticalScroll(rememberScrollState()),
                                )
                            }
                        }
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Eyebrow("AVAILABLE TOOLS")
                Spacer(Modifier.weight(1f))
                Text("${matchingTools.size} shown", color = MutedText, fontSize = 10.sp)
            }
            if (matchingTools.isEmpty()) {
                InfoPanel(if (connection == null) "Connect this provider to load its tools." else "No tools match this search.")
            } else {
                matchingTools.take(24).forEach { tool ->
                    CardShell(
                        modifier = Modifier.heightIn(min = 48.dp).clickable(role = Role.Button) { onSelectTool(tool) },
                        color = if (tool.name == selectedToolName) activePalette.selectedSurface else Panel,
                        border = BorderStroke(1.dp, if (tool.name == selectedToolName) StrongLine else Line),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(tool.name, color = PrimaryText, fontFamily = FontFamily.Monospace, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            if (tool.description.isNotBlank()) {
                                Text(tool.description, color = SecondaryText, fontSize = 11.sp, lineHeight = 15.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
                if (matchingTools.size > 24) InfoPanel("Showing the first 24 matches. Search by tool name or description to narrow the list.")
            }
        }
    }
}

@Composable
private fun SchemaArgumentForm(
    tool: McpTool,
    arguments: String,
    drafts: MutableMap<String, String>,
    onArgumentsChange: (String) -> Unit,
) {
    val properties = tool.inputSchema.optJSONObject("properties")
    val names = properties?.keys()?.asSequence()?.toList().orEmpty()
    val requiredArray = tool.inputSchema.optJSONArray("required") ?: JSONArray()
    val required = (0 until requiredArray.length()).map { requiredArray.optString(it) }.toSet()
    val currentArguments = runCatching { JSONObject(arguments) }.getOrElse { JSONObject() }

    if (names.isEmpty()) {
        Text("This tool has no simple fields. Use advanced JSON to provide its arguments.", color = MutedText, fontSize = 11.sp, lineHeight = 16.sp)
        return
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Input fields", color = SecondaryText, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        names.forEach { name ->
            val schema = properties?.optJSONObject(name) ?: JSONObject()
            val type = schema.optString("type")
            val label = name + if (name in required) " *" else ""
            val enumValues = schema.optJSONArray("enum")
            when {
                enumValues != null && enumValues.length() > 0 -> {
                    var expanded by remember(tool.name, name) { mutableStateOf(false) }
                    val selected = if (currentArguments.has(name)) currentArguments.opt(name)?.toString().orEmpty() else "Choose $name"
                    Box {
                        OutlinedButton(
                            onClick = { expanded = true },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                            border = BorderStroke(1.dp, Line),
                        ) {
                            Text("$label: $selected", color = PrimaryText, modifier = Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.Start)
                        }
                        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            (0 until enumValues.length()).forEach { index ->
                                val value = enumValues.opt(index)
                                DropdownMenuItem(
                                    text = { Text(value.toString()) },
                                    onClick = {
                                        expanded = false
                                        onArgumentsChange(updateArgumentJson(arguments, name, value))
                                    },
                                )
                            }
                        }
                    }
                }
                type == "boolean" -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(label, color = PrimaryText, fontSize = 12.sp, modifier = Modifier.weight(1f))
                        Switch(
                            checked = currentArguments.optBoolean(name, false),
                            onCheckedChange = { onArgumentsChange(updateArgumentJson(arguments, name, it)) },
                        )
                    }
                }
                type == "integer" || type == "number" -> {
                    val value = drafts[name] ?: if (currentArguments.has(name)) currentArguments.optString(name).takeUnless { it == "null" }.orEmpty() else ""
                    val parsed = if (type == "integer") value.toLongOrNull() else value.toDoubleOrNull()
                    OutlinedTextField(
                        value = value,
                        onValueChange = { draft ->
                            drafts[name] = draft
                            val parsedValue: Any? = if (type == "integer") draft.toLongOrNull() else draft.toDoubleOrNull()
                            if (parsedValue != null) onArgumentsChange(updateArgumentJson(arguments, name, parsedValue))
                            else if (draft.isBlank() && name !in required) onArgumentsChange(updateArgumentJson(arguments, name, null))
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(label) },
                        singleLine = true,
                        isError = value.isNotBlank() && parsed == null,
                        keyboardOptions = KeyboardOptions(keyboardType = if (type == "integer") KeyboardType.Number else KeyboardType.Decimal),
                        supportingText = schema.optString("description").takeIf { it.isNotBlank() }?.let { description ->
                            { Text(description, maxLines = 2, overflow = TextOverflow.Ellipsis) }
                        },
                        colors = inputColors(),
                    )
                }
                type == "string" || type.isBlank() -> {
                    OutlinedTextField(
                        value = if (currentArguments.has(name)) currentArguments.optString(name).takeUnless { it == "null" }.orEmpty() else "",
                        onValueChange = { onArgumentsChange(updateArgumentJson(arguments, name, it)) },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(label) },
                        singleLine = true,
                        supportingText = schema.optString("description").takeIf { it.isNotBlank() }?.let { description ->
                            { Text(description, maxLines = 2, overflow = TextOverflow.Ellipsis) }
                        },
                        colors = inputColors(),
                    )
                }
                else -> Text("$label uses a nested $type value. Edit it in advanced JSON.", color = MutedText, fontSize = 11.sp)
            }
        }
        Text("* Required field", color = MutedText, fontSize = 10.sp)
    }
}

private fun hasInvalidNumericDraft(tool: McpTool, drafts: Map<String, String>): Boolean {
    val properties = tool.inputSchema.optJSONObject("properties") ?: return false
    return drafts.any { (name, value) ->
        when (properties.optJSONObject(name)?.optString("type")) {
            "integer" -> value.toLongOrNull() == null
            "number" -> value.toDoubleOrNull() == null
            else -> false
        }
    }
}

@Composable
private fun HelpScreen(onOpenProviders: () -> Unit, onOpenTools: () -> Unit) {
    val uriHandler = LocalUriHandler.current
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        CardShell {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Connect and use a provider", color = PrimaryText, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Text("Choose a provider, add an MCP endpoint and optional token, then connect. HyperPool shows the tools that endpoint offers. Providers that do not expose a command runner can still be used from MCP tools.", color = SecondaryText, fontSize = 12.sp, lineHeight = 18.sp)
                ButtonPrimary("Choose a provider", onOpenProviders, Modifier.fillMaxWidth())
                ButtonSecondary("Browse MCP tools", onOpenTools, Modifier.fillMaxWidth())
            }
        }
        AvailabilityCard(compact = true)
        InfoPanel("GPU status is shown as unknown unless a provider confirms it. Free quotas can change and may expire while a job is running.")
        CardShell {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Need help?", color = PrimaryText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Text("Include the provider name, the action you tried and the visible error. Remove tokens and private data before sharing logs.", color = SecondaryText, fontSize = 12.sp, lineHeight = 17.sp)
                ButtonSecondary("Report a bug", { uriHandler.openUri("https://github.com/biggybird/HyperPool/issues/new") }, Modifier.fillMaxWidth())
                ButtonSecondary("Open project README", { uriHandler.openUri("https://github.com/biggybird/HyperPool#readme") }, Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun AboutScreen(version: String) {
    val uriHandler = LocalUriHandler.current
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        CardShell {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(painterResource(R.drawable.hyperpool_logo), contentDescription = "HyperPool logo", modifier = Modifier.size(44.dp))
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("HyperPool", color = PrimaryText, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                        Text(version, color = MutedText, fontSize = 11.sp)
                    }
                }
                Text("An open-source Android control app for discovering compute providers and working with their MCP tools.", color = SecondaryText, fontSize = 13.sp, lineHeight = 18.sp)
                Text("Native Google Colab sign-in is not included. Connect using an MCP endpoint and credentials you already have.", color = SecondaryText, fontSize = 12.sp, lineHeight = 17.sp)
                Text("Developer: Biggybird · License: MIT", color = MutedText, fontSize = 11.sp)
                ButtonPrimary("GitHub repository", { uriHandler.openUri("https://github.com/biggybird/HyperPool") }, Modifier.fillMaxWidth())
                ButtonSecondary("Report a bug", { uriHandler.openUri("https://github.com/biggybird/HyperPool/issues/new") }, Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun JobDetailScreen(job: JobRun, onUseInRun: () -> Unit) {
    val context = LocalContext.current
    val isMcpCall = job.command.startsWith("MCP ·")
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(job.provider, color = PrimaryText, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Text(relativeJobTime(job.createdAtMillis), color = MutedText, fontSize = 11.sp)
            }
            StatusPill(job.state, positive = !job.error, error = job.error)
        }
        CardShell {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Eyebrow("INPUT")
                SelectionContainer {
                    Text(job.command, color = PrimaryText, fontFamily = FontFamily.Monospace, fontSize = 12.sp, lineHeight = 18.sp)
                }
                if (isMcpCall) Text("Arguments are not stored for MCP calls, so this action cannot be replayed from history.", color = SecondaryText, fontSize = 11.sp, lineHeight = 16.sp)
                else ButtonSecondary("Use input in Run", onUseInRun, Modifier.fillMaxWidth())
            }
        }
        CardShell(border = BorderStroke(1.dp, if (job.error) activePalette.errorBorder else Line)) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Eyebrow(if (job.error) "ERROR OUTPUT" else "OUTPUT")
                SelectionContainer {
                    Text(job.output.ifBlank { "(No output was returned.)" }, color = PrimaryText, fontFamily = FontFamily.Monospace, fontSize = 12.sp, lineHeight = 18.sp)
                }
                ButtonSecondary(
                    "Copy output",
                    {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("HyperPool job output", job.output))
                    },
                    Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

private fun relativeJobTime(timestampMillis: Long): String {
    val elapsed = (System.currentTimeMillis() - timestampMillis).coerceAtLeast(0L)
    val minutes = elapsed / 60_000L
    return when {
        minutes < 1 -> "Just now"
        minutes < 60 -> "$minutes min ago"
        minutes < 24 * 60 -> "${minutes / 60} hr ago"
        else -> "${minutes / (24 * 60)} days ago"
    }
}

@Composable
private fun ProviderCard(
    provider: ProviderInfo,
    selected: Boolean,
    connection: McpConnection?,
    connectionState: ProviderConnectionState,
    onSelect: () -> Unit,
    onConnect: () -> Unit,
) {
    val stroke = if (selected) StrongLine else Line
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = if (selected) activePalette.selectedSurface else Panel),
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
                    modifier = Modifier.heightIn(min = 48.dp),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, Line),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                ) {
                    Text(
                        if (connection == null && connectionState !is ProviderConnectionState.AuthorizationRequired) "Connect" else "Manage",
                        color = Lime,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                StatusDot(connected = connection != null)
                Spacer(Modifier.width(6.dp))
                Text(
                    if (connection == null) connectionState.label else "${connection.tools.size} tools · ${connectionState.label}",
                    color = when {
                        connection == null && connectionState is ProviderConnectionState.AuthorizationRequired -> ErrorColor
                        connection == null -> MutedText
                        connectionState is ProviderConnectionState.Ready || connectionState is ProviderConnectionState.AccessConfirmed -> Success
                        connectionState is ProviderConnectionState.AuthorizationRequired -> ErrorColor
                        else -> Warning
                    },
                    fontSize = 11.sp,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (connection != null || !provider.gpu) {
                    Text(if (provider.gpu) "GPU status unknown" else "GPU not offered", color = MutedText, fontSize = 10.sp, maxLines = 1)
                }
            }
            connection?.let {
                Spacer(Modifier.height(4.dp))
                Text("Tools last checked ${relativeCheckTime(it.toolsDiscoveredAtMillis)}", color = MutedText, fontSize = 10.sp)
            }
            if (connection == null) {
                Spacer(Modifier.height(4.dp))
                Text(
                    if (provider.id == "colab") "Built-in Colab MCP endpoint · add your token to connect" else "Needs your MCP endpoint",
                    color = SecondaryText,
                    fontSize = 10.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

private fun relativeCheckTime(timestampMillis: Long): String {
    val minutes = ((System.currentTimeMillis() - timestampMillis).coerceAtLeast(0L) / 60_000L)
    return when {
        minutes < 1 -> "just now"
        minutes < 60 -> "$minutes min ago"
        minutes < 24 * 60 -> "${minutes / 60} hr ago"
        else -> "${minutes / (24 * 60)} days ago"
    }
}

@Composable
private fun ProviderMark(provider: ProviderInfo, selected: Boolean, size: Int) {
    Box(
        modifier = Modifier.size(size.dp).background(Raised, RoundedCornerShape(11.dp)),
        contentAlignment = Alignment.Center,
    ) {
        if (provider.logoRes != null) {
            Image(
                painter = painterResource(provider.logoRes),
                contentDescription = null,
                modifier = Modifier.size((size * 0.62f).dp),
            )
        } else {
            Icon(
                Icons.Outlined.Computer,
                contentDescription = null,
                tint = if (selected) Lime else PrimaryText,
                modifier = Modifier.size((size * 0.55f).dp),
            )
        }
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
private fun StatusPill(label: String, positive: Boolean, error: Boolean = false, modifier: Modifier = Modifier) {
    val foreground = when {
        error -> ErrorColor
        positive -> Success
        else -> MutedText
    }
    Row(
        modifier = modifier.background(Raised, RoundedCornerShape(50)).padding(horizontal = 9.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        when {
            error -> Icon(Icons.Outlined.ErrorOutline, contentDescription = null, tint = foreground, modifier = Modifier.size(13.dp))
            positive -> Icon(Icons.Outlined.CheckCircleOutline, contentDescription = null, tint = foreground, modifier = Modifier.size(13.dp))
            else -> StatusDot(connected = false)
        }
        Spacer(Modifier.width(5.dp))
        Text(label, color = foreground, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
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
        modifier = modifier.heightIn(min = 48.dp),
        shape = RoundedCornerShape(11.dp),
        colors = ButtonDefaults.buttonColors(containerColor = LimeStrong, contentColor = OnAccent),
    ) { Text(label, fontWeight = FontWeight.Bold, fontSize = 14.sp) }
}

@Composable
private fun ButtonSecondary(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        shape = RoundedCornerShape(11.dp),
        border = BorderStroke(1.dp, Line),
    ) { Text(label, color = Lime, fontWeight = FontWeight.SemiBold, fontSize = 13.sp) }
}

@Composable
private fun StatusLine(status: String, failed: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (failed) Icon(Icons.Outlined.ErrorOutline, contentDescription = "Failed", tint = ErrorColor, modifier = Modifier.size(15.dp))
        else Icon(Icons.Outlined.CheckCircleOutline, contentDescription = "Completed", tint = Success, modifier = Modifier.size(15.dp))
        Spacer(Modifier.width(6.dp))
        Text(status, color = if (failed) ErrorColor else SecondaryText, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun OutputPanel(status: String?, error: String?, output: String, toolName: String?) {
    CardShell(border = BorderStroke(1.dp, if (error == null) Line else activePalette.errorBorder)) {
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
private fun JobCard(job: JobRun, compact: Boolean, onClick: () -> Unit) {
    CardShell(modifier = Modifier.clickable(role = Role.Button, onClick = onClick)) {
        Row(verticalAlignment = Alignment.Top) {
            Column(modifier = Modifier.weight(1f)) {
                Text(job.command.lineSequence().first().take(72), color = PrimaryText, fontFamily = FontFamily.Monospace, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(4.dp))
                Text("${job.provider} · ${relativeJobTime(job.createdAtMillis)}", color = SecondaryText, fontSize = 11.sp)
                if (!compact) Text("Tap for input and output", color = MutedText, fontSize = 10.sp)
            }
            Spacer(Modifier.width(8.dp))
            StatusPill(job.state, positive = !job.error, error = job.error)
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
    saved: StoredConnection?,
    persistent: Boolean,
    failureMessage: (Throwable) -> String,
    onConnected: (McpConnection) -> Unit,
    onDisconnect: () -> Unit,
    onDismiss: () -> Unit,
) {
    var endpoint by remember(provider.id) {
        mutableStateOf(existing?.endpoint ?: saved?.endpoint ?: provider.auth.defaultEndpoint)
    }
    var token by remember(provider.id) { mutableStateOf(existing?.accessToken ?: saved?.accessToken.orEmpty()) }
    var connecting by remember { mutableStateOf(false) }
    var failure by remember { mutableStateOf<String?>(null) }
    var showDisconnectConfirmation by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val uriHandler = LocalUriHandler.current

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Raised,
        title = { Text(if (existing == null && saved == null) "Connect ${provider.name}" else "Manage ${provider.name}", color = PrimaryText, fontSize = 19.sp) },
        text = {
            Column(modifier = Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState())) {
                Text(
                    provider.auth.connectIntro,
                    color = SecondaryText,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                )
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
                    label = { Text(provider.auth.tokenLabel) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    colors = inputColors(),
                )
                Spacer(Modifier.height(9.dp))
                Text(
                    provider.auth.explanation + if (persistent) {
                        " Saved credentials are encrypted with Android Keystore."
                    } else {
                        " The token stays in memory for this app session."
                    },
                    color = MutedText,
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                )
                provider.auth.docsUrl?.let { docsUrl ->
                    Spacer(Modifier.height(6.dp))
                    ButtonSecondary(provider.auth.docsLabel ?: "Authorization documentation", { uriHandler.openUri(docsUrl) }, Modifier.fillMaxWidth())
                }
                existing?.let { connection ->
                    Spacer(Modifier.height(10.dp))
                    Text("Endpoint reachable · ${connection.serverName}", color = Warning, fontSize = 12.sp)
                    Text(connection.tools.joinToString(" · ") { it.name }, color = SecondaryText, fontSize = 11.sp, lineHeight = 16.sp)
                }
                if (existing != null || saved != null) {
                    Spacer(Modifier.height(12.dp))
                    ButtonSecondary("Disconnect and forget on this device", { showDisconnectConfirmation = true }, Modifier.fillMaxWidth())
                }
                if (existing == null && saved != null) {
                    Spacer(Modifier.height(10.dp))
                    Text("The saved connection did not restore. Check the endpoint and token, then reconnect.", color = Warning, fontSize = 12.sp, lineHeight = 17.sp)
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
                            failure = failureMessage(error)
                            connecting = false
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = LimeStrong, contentColor = OnAccent),
            ) { Text(if (connecting) "Connecting…" else if (existing == null && saved == null) "Connect" else "Update connection", fontWeight = FontWeight.Bold) }
        },
        dismissButton = { OutlinedButton(onClick = onDismiss) { Text("Close", color = SecondaryText) } },
    )

    if (showDisconnectConfirmation) {
        AlertDialog(
            onDismissRequest = { showDisconnectConfirmation = false },
            containerColor = Raised,
            title = { Text("Disconnect ${provider.name}?", color = PrimaryText, fontSize = 18.sp) },
            text = {
                Text(
                    "HyperPool will forget this endpoint and token on this device. This does not revoke provider account authorization or stop provider-side runtimes.",
                    color = SecondaryText,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                )
            },
            confirmButton = {
                Button(
                    onClick = onDisconnect,
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorColor, contentColor = Color.White),
                ) { Text("Disconnect and forget", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                OutlinedButton(onClick = { showDisconnectConfirmation = false }) {
                    Text("Keep connection", color = SecondaryText)
                }
            },
        )
    }
}

@Composable
private fun ColabRuntimeDialog(
    state: RuntimeChooserState,
    onDismiss: () -> Unit,
    onManageAccess: () -> Unit,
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
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (state.error != null) {
                    OutlinedButton(onClick = onManageAccess) { Text("Manage access", color = Lime, fontSize = 11.sp) }
                }
                OutlinedButton(onClick = onDismiss) { Text("Cancel", color = SecondaryText) }
            }
        },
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

private fun argumentTemplate(tool: McpTool): String {
    val properties = tool.inputSchema.optJSONObject("properties") ?: return "{}"
    val required = tool.inputSchema.optJSONArray("required") ?: return "{}"
    val template = JSONObject()
    for (index in 0 until required.length()) {
        val name = required.optString(index)
        val property = properties.optJSONObject(name) ?: continue
        val enumValues = property.optJSONArray("enum")
        val value: Any = when {
            property.has("default") -> property.get("default")
            enumValues != null && enumValues.length() > 0 -> enumValues.get(0)
            else -> when (property.optString("type")) {
                "integer", "number" -> 0
                "boolean" -> false
                "array" -> JSONArray()
                "object" -> JSONObject()
                else -> ""
            }
        }
        template.put(name, value)
    }
    return template.toString(2)
}

private fun updateArgumentJson(source: String, key: String, value: Any?): String {
    val arguments = runCatching { JSONObject(source) }.getOrElse { JSONObject() }
    if (value == null) arguments.remove(key) else arguments.put(key, value)
    return arguments.toString(2)
}

private fun validateToolArguments(tool: McpTool, arguments: JSONObject): String? {
    val properties = tool.inputSchema.optJSONObject("properties") ?: JSONObject()
    val required = tool.inputSchema.optJSONArray("required") ?: JSONArray()
    for (index in 0 until required.length()) {
        val name = required.optString(index)
        if (!arguments.has(name) || arguments.isNull(name)) return "Add the required field '$name'."
    }

    val keys = arguments.keys()
    while (keys.hasNext()) {
        val name = keys.next()
        val schema = properties.optJSONObject(name) ?: continue
        val value = arguments.opt(name) ?: continue
        if (value == JSONObject.NULL) continue
        val type = schema.optString("type")
        val valid = when (type) {
            "string" -> value is String
            "integer" -> value is Number && value.toDouble() % 1.0 == 0.0
            "number" -> value is Number
            "boolean" -> value is Boolean
            "array" -> value is JSONArray
            "object" -> value is JSONObject
            else -> true
        }
        if (!valid) return "'$name' must be ${if (type == "integer") "an integer" else "a $type"}."

        schema.optJSONArray("enum")?.let { enumValues ->
            val found = (0 until enumValues.length()).any { index ->
                val allowed = enumValues.opt(index)
                if (allowed is Number && value is Number) allowed.toDouble() == value.toDouble() else allowed == value
            }
            if (!found) return "Choose a supported value for '$name'."
        }
    }
    return null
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
