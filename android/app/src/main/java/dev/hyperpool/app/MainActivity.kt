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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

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
    val selectedName = providerCatalog.first { it.id == selectedProvider }.name

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = Ink) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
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

                providerCatalog.forEach { provider ->
                    ProviderCard(
                        provider = provider,
                        selected = selectedProvider == provider.id,
                        onSelect = { selectedProvider = provider.id },
                        onConnect = { connectTarget = provider },
                    )
                    Spacer(Modifier.height(10.dp))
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
                    onClick = { },
                    enabled = false,
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        disabledContainerColor = Lime.copy(alpha = 0.25f),
                        disabledContentColor = Color(0xFF9AA985),
                    ),
                ) {
                    Text("Run command", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "Connect a provider to enable command execution.",
                    color = Muted,
                    fontSize = 13.sp,
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                )
                Spacer(Modifier.height(26.dp))
                FooterNote()
            }
        }
    }

    connectTarget?.let { target ->
        ConnectInfoDialog(provider = target, onDismiss = { connectTarget = null })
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
            Text("◷", color = Warm, fontSize = 19.sp, fontWeight = FontWeight.Bold)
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
    onSelect: () -> Unit,
    onConnect: () -> Unit,
) {
    val borderColor = if (selected) Lime.copy(alpha = 0.75f) else Line
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onSelect),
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
                    if (selected) {
                        Spacer(Modifier.width(8.dp))
                        Text("SELECTED", color = Lime, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
                    }
                }
                Spacer(Modifier.height(3.dp))
                Text(provider.note, color = Muted, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(7.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(7.dp).background(Muted, CircleShape))
                    Spacer(Modifier.width(6.dp))
                    Text("Not connected", color = Muted, fontSize = 11.sp)
                    Spacer(Modifier.width(9.dp))
                    Text("·", color = Muted, fontSize = 11.sp)
                    Spacer(Modifier.width(9.dp))
                    Text("Availability unknown", color = Muted, fontSize = 11.sp)
                }
            }
            Spacer(Modifier.width(8.dp))
            OutlinedButton(
                onClick = onConnect,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Line),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                modifier = Modifier.height(40.dp),
            ) {
                Text("Connect", color = Lime, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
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
private fun FooterNote() {
    Row(
        modifier = Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(14.dp)).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("ⓘ", color = Lime, fontSize = 16.sp)
        Spacer(Modifier.width(10.dp))
        Text(
            "Provider connections and job dispatch are coming next. No provider account is connected yet.",
            color = Muted,
            fontSize = 12.sp,
            lineHeight = 17.sp,
        )
    }
}

@Composable
private fun ConnectInfoDialog(provider: ProviderInfo, onDismiss: () -> Unit) {
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PanelRaised,
        title = { Text("Connect ${provider.name}", color = Color.White) },
        text = {
            Column {
                Text("Provider connection is not implemented yet.", color = Color(0xFFE2E9E0), fontSize = 14.sp)
                Spacer(Modifier.height(10.dp))
                Text(
                    "HyperPool will use a supported provider integration or an MCP server when one is available. This provider is not connected, and its live availability is unknown.",
                    color = Muted,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = Lime, contentColor = Ink),
            ) { Text("Got it", fontWeight = FontWeight.Bold) }
        },
    )
}
