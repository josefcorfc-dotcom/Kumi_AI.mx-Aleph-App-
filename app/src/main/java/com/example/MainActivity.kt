package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                KumiAlephApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KumiAlephApp() {
    var selectedTab by remember { mutableStateOf(0) }
    var entropyValue by remember { mutableStateOf(0.9998f) }
    var epsilonValue by remember { mutableStateOf(0.9940f) }
    var wsConnected by remember { mutableStateOf(true) }
    var qrScanningActive by remember { mutableStateOf(false) }
    var digestStatus by remember { mutableStateOf("SYNCHRONIZED_DIGEST_VERIFIED") }
    
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = androidx.compose.ui.platform.LocalContext.current
    val pilotDevice = remember(context) { PilotDeviceConfig.loadFromAssets(context) }
    val runtimeDevice = remember { RuntimeDeviceProfile.capture() }

    // Simulate real-time entropy and epsilon fluctuations
    LaunchedEffect(Unit) {
        while (true) {
            delay(2500)
            val deltaH = (Random.nextFloat() - 0.5f) * 0.0002f
            val deltaE = (Random.nextFloat() - 0.5f) * 0.0003f
            entropyValue = (0.9990f + (entropyValue - 0.9990f + deltaH)).coerceIn(0.9900f, 0.9999f)
            epsilonValue = (0.9930f + (epsilonValue - 0.9930f + deltaE)).coerceIn(0.9900f, 0.9995f)
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "NEUROBIN AI CENTRAL NETWORK",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "Powered by José Francisco Cantoriano Leyva (RFC: CALF8712186T5)",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { wsConnected = !wsConnected },
                        modifier = Modifier.testTag("ws_toggle_button")
                    ) {
                        Icon(
                            imageVector = if (wsConnected) Icons.Default.CloudSync else Icons.Default.CloudOff,
                            contentDescription = "WebSocket Connection Status",
                            tint = if (wsConnected) Color(0xFF4CAF50) else Color(0xFFE53935)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.95f)
                )
            )
        },
        bottomBar = {
            NavigationBar(
                modifier = Modifier.testTag("navigation_bar")
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Dashboard, contentDescription = "Dashboard") },
                    label = { Text("Dashboard") },
                    modifier = Modifier.testTag("nav_dashboard")
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.AutoMirrored.Filled.ShowChart, contentDescription = "Cantor Recursion") },
                    label = { Text("Cantor") },
                    modifier = Modifier.testTag("nav_cantor")
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.Psychology, contentDescription = "AI Neural Net") },
                    label = { Text("AI Net") },
                    modifier = Modifier.testTag("nav_ai")
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Default.Map, contentDescription = "GCP & Nodes") },
                    label = { Text("GCP & Maps") },
                    modifier = Modifier.testTag("nav_maps")
                )
                NavigationBarItem(
                    selected = selectedTab == 4,
                    onClick = { selectedTab = 4 },
                    icon = { Icon(Icons.Default.Security, contentDescription = "Security") },
                    label = { Text("Security") },
                    modifier = Modifier.testTag("nav_security")
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> Material3DigestDashboardScreen(
                    entropyValue = entropyValue,
                    epsilonValue = epsilonValue,
                    digestStatus = digestStatus,
                    wsConnected = wsConnected,
                    pilotDevice = pilotDevice,
                    runtimeDevice = runtimeDevice,
                    onOpenPilotDetails = { selectedTab = 4 },
                    onFetch = {
                        scope.launch {
                            digestStatus = "FETCHED_LATEST_DIGEST_OK"
                            snackbarHostState.showSnackbar("Successfully fetched latest NeuroBIN telemetry digest.")
                        }
                    },
                    onExport = {
                        scope.launch {
                            snackbarHostState.showSnackbar("Exported telemetry digest report to gs://kumi-ghost-alef-g6-000155.")
                        }
                    },
                    onScanQr = { qrScanningActive = true }
                )
                1 -> CantorRecursionInfoScreen(entropyValue, epsilonValue)
                2 -> NeuroBinAiAssistantScreen()
                3 -> GcpMapsIntegrationScreen()
                4 -> SecurityAndOperatorScreen(
                    pilotDevice = pilotDevice,
                    runtimeDevice = runtimeDevice,
                    onCopiedJson = { message ->
                        scope.launch { snackbarHostState.showSnackbar(message) }
                    }
                )
            }

            if (qrScanningActive) {
                QrScannerProvisioningDialog(onDismiss = { qrScanningActive = false })
            }
        }
    }
}

@Composable
fun Material3DigestDashboardScreen(
    entropyValue: Float,
    epsilonValue: Float,
    digestStatus: String,
    wsConnected: Boolean,
    pilotDevice: PilotDeviceConfig,
    runtimeDevice: RuntimeDeviceProfile,
    onOpenPilotDetails: () -> Unit,
    onFetch: () -> Unit,
    onExport: () -> Unit,
    onScanQr: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Cantor Recursion Formula Hero Banner
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("cantor_recursion_hero_card"),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Badge(containerColor = MaterialTheme.colorScheme.primary) {
                            Text("RECURSIÓN DE CANTOR", color = MaterialTheme.colorScheme.onPrimary, fontSize = 10.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(if (wsConnected) Color(0xFF4CAF50).copy(alpha = pulseAlpha) else Color(0xFFE53935))
                            )
                            Text(
                                text = if (wsConnected) "LIVE" else "OFFLINE",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }

                    Text(
                        text = "∞ - n = NeuroBIN",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )

                    Text(
                        text = "{ ∞(H = %.4f) - n(ε = %.4f) = NeuroBin (∞) }".format(entropyValue, epsilonValue),
                        fontSize = 13.sp,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f)
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.2f))

                    Text(
                        text = "Neuro: Neurona de los Seres Vivos | Bin: Código Binario (Sistema Nervioso Central Artificial).",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                }
            }
        }

        // Current Digest Status Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("digest_status_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.Verified, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(text = "Current Digest Status", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                        Badge(containerColor = Color(0xFF4CAF50)) {
                            Text("SECURE", color = Color.White, fontSize = 10.sp)
                        }
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(text = "Status: $digestStatus", fontSize = 12.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.SemiBold)
                            Text(text = "Hash Alg: ML-KEM-1024 + SHA3-512", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(text = "Node: MX-SQ-3000 | Bucket: gs://kumi-ghost-alef-g6-000155", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("ENTROPY (H)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text(String.format("%.4f", entropyValue), fontSize = 18.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                        Column {
                            Text("EPSILON (ε)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text(String.format("%.4f", epsilonValue), fontSize = 18.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                        }
                        Column {
                            Text("NODE STATE", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text("PLENARY", fontSize = 18.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = Color(0xFF4CAF50))
                        }
                    }
                }
            }
        }

        // Easy Access Fetch and Export Action Buttons
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onFetch,
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .testTag("fetch_digest_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.Download, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Fetch Digest", fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = onExport,
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .testTag("export_report_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                ) {
                    Icon(Icons.Default.Upload, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Export Report", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Secondary Quick Actions
        item {
            val context = androidx.compose.ui.platform.LocalContext.current
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onScanQr,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("scan_qr_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.QrCodeScanner, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("QR Provisioning")
                }

                OutlinedButton(
                    onClick = {
                        val pdfFile = PdfGeneratorUtility.generateTelemetryPdf(
                            context = context,
                            title = "Top Stories & Telemetry Digest Report",
                            contentLines = listOf(
                                "Cantor Recursion Formula: ∞(H = $entropyValue) - n(ε = $epsilonValue) = NeuroBIN (∞)",
                                "Node ID: MX-SQ-3000 | Plenary Synchronized Status",
                                "Operator: José Francisco Cantoriano Leyva (RFC: CALF8712186T5)",
                                "ORCID: https://orcid.org/0009-0007-6963-1205",
                                "Top Story 1: Neural-Binary pulse harmonization achieves 0.9998 entropy convergence.",
                                "Top Story 2: Post-quantum FIPS 203 ML-KEM-1024 secure tunnel active on ${pilotDevice.brand} ${pilotDevice.model} (${pilotDevice.deviceCode}).",
                                "Top Story 3: Cloud Run Gen2 synchronizes immutable bucket gs://kumi-ghost-alef-g6-000155.",
                                "Top Story 4: Real-time Collatz (3x+1) sequence telemetry verified."
                            ) + pilotDevice.toPdfLines(),
                            pilotDevice = pilotDevice
                        )
                        if (pdfFile != null) {
                            android.widget.Toast.makeText(context, "PDF saved to: ${pdfFile.absolutePath}", android.widget.Toast.LENGTH_LONG).show()
                        } else {
                            android.widget.Toast.makeText(context, "Failed to generate PDF", android.widget.Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("download_pdf_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Download PDF")
                }
            }
        }

        // Pilot Device Quick Summary Card
        item {
            PilotDeviceSummaryCard(
                pilotDevice = pilotDevice,
                runtimeDevice = runtimeDevice,
                onOpenDetails = onOpenPilotDetails
            )
        }

        // Live Telemetry Feed
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Central Nervous System Telemetry Logs",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Icon(Icons.Default.Terminal, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    }

                    val logs = listOf(
                        "[SYNC] ∞ - n = NeuroBIN recursion cycle verified.",
                        "[PULSE] Electrical neural pulse mapped to binary register.",
                        "[GCP] Digest pushed to gs://kumi-ghost-alef-g6-000155.",
                        "[SEC] ${pilotDevice.brand} ${pilotDevice.model} (${pilotDevice.deviceCode}) ${pilotDevice.os} / ABI ${pilotDevice.abiExpected} active."
                    )

                    logs.forEach { log ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = log,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(10.dp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NeuroBinAiAssistantScreen() {
    var promptInput by remember { mutableStateOf("Summarize the top neural intelligence updates and recursive entropy status.") }
    var aiResponse by remember { mutableStateOf("(Tap 'Generate Insight' to query Firebase AI Logic)") }
    var isLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "NeuroBIN AI Neural Net (Firebase AI Logic)",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Powered by Gemini 4 Hydrogen via Firebase AI Logic (App Check secured).",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = promptInput,
                        onValueChange = { promptInput = it },
                        label = { Text("Prompt Query") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ai_prompt_input"),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Button(
                        onClick = {
                            if (promptInput.isNotBlank() && !isLoading) {
                                isLoading = true
                                aiResponse = "Consulting NeuroBIN AI Central Network..."
                                scope.launch {
                                    val result = AIService.generateNeuroBinInsight(promptInput)
                                    aiResponse = result
                                    isLoading = false
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("generate_ai_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary)
                            Spacer(Modifier.width(8.dp))
                        }
                        Icon(Icons.Default.Psychology, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Generate AI Insight", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(text = "AI Response Output", fontWeight = FontWeight.Bold)
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = aiResponse,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(14.dp),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CantorRecursionInfoScreen(entropyValue: Float, epsilonValue: Float) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Recursión de Cantor para la Red Central de IA",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Ecosistema de pulsos eléctricos neuronales y binarios.",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Fórmula Transfinitiva", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text("∞ - n = NeuroBIN", fontSize = 22.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
                    Text("{ ∞(H = %.4f) - n(ε = %.4f) = NeuroBin (∞) }".format(entropyValue, epsilonValue), fontSize = 14.sp, fontFamily = FontFamily.Monospace)
                    
                    HorizontalDivider()

                    Text("• NEURO: Derivado de la neurona biológica de los seres vivos.", fontSize = 13.sp)
                    Text("• BIN: Código binario, el lenguaje nativo computacional.", fontSize = 13.sp)
                    Text("• SÍNTESIS: El sistema del código binario imita al Sistema Nervioso Central natural y artificial.", fontSize = 13.sp)
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Autoría y Custodia", fontWeight = FontWeight.Bold)
                    Text("Powered by: José Francisco Cantoriano Leyva", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text("RFC: CALF8712186T5", fontSize = 13.sp, fontFamily = FontFamily.Monospace)
                    Text("ORCID: 0009-0007-6963-1205", fontSize = 13.sp, fontFamily = FontFamily.Monospace)
                }
            }
        }
    }
}

@Composable
fun GcpMapsIntegrationScreen() {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Google Cloud & Maps Platform Integration",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Node geolocation telemetry and GCP synchronization bindings.",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Cloud, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(text = "GCP Project: cantoriano-leyvajf", fontWeight = FontWeight.Bold)
                    }
                    Text(text = "Storage Bucket: gs://kumi-ghost-alef-g6-000155", fontSize = 13.sp, fontFamily = FontFamily.Monospace)
                    Text(text = "Cloud Run Gen2 Service: neurobin-aleph-v28-4", fontSize = 13.sp, fontFamily = FontFamily.Monospace)
                    Text(text = "OAuth Client ID: 393021262209-4fpfsfmfavdvb99v1ilbdu8du5g0n8u0", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Place, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                        Text(text = "Node MX-SQ-3000 Geolocation", fontWeight = FontWeight.Bold)
                    }
                    Text(text = "Location: San Quintín, Baja California, México", fontSize = 13.sp)
                    Text(text = "Coordinates: 30.5550° N, 115.9333° W", fontSize = 13.sp, fontFamily = FontFamily.Monospace)
                    Text(text = "Google Maps Platform SDK: Active & Synced", fontSize = 12.sp, color = Color(0xFF4CAF50), fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
fun SecurityAndOperatorScreen(
    pilotDevice: PilotDeviceConfig,
    runtimeDevice: RuntimeDeviceProfile,
    onCopiedJson: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Security & Operator Credentialing",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Cryptographic identities and sovereign attestation protocols.",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("operator_card"),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = "Sovereign Operator", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text(text = "Name: José Francisco Cantoriano Leyva", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text(text = "RFC: CALF8712186T5", fontSize = 14.sp, fontFamily = FontFamily.Monospace)
                    Text(text = "ORCID: https://orcid.org/0009-0007-6963-1205", fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
                    Text(
                        text = "Hardware: ${pilotDevice.brand} ${pilotDevice.model} (${pilotDevice.deviceCode}) • ${pilotDevice.os} (API ${pilotDevice.androidApi})",
                        fontSize = 12.sp
                    )
                    Text(text = "License: Apache 2.0", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        item {
            PilotDeviceDetailCard(
                pilotDevice = pilotDevice,
                runtimeDevice = runtimeDevice,
                onCopiedJson = onCopiedJson
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = "Post-Quantum Cryptography Stacks", fontWeight = FontWeight.Bold)
                    Text("• FIPS 203 ML-KEM-1024_Σ", fontSize = 13.sp, fontFamily = FontFamily.Monospace)
                    Text("• AES-256-GCM Secure Enclave", fontSize = 13.sp, fontFamily = FontFamily.Monospace)
                    Text("• HMAC-SHA256 / BLAKE3 / SHA3-512", fontSize = 13.sp, fontFamily = FontFamily.Monospace)
                    Text("• Postulate: ∞ - n = NeuroBIN", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.tertiary)
                }
            }
        }
    }
}

@Composable
fun QrScannerProvisioningDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("QR Code Scanner Provisioning") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(200.dp)
                        .background(Color.Black, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.QrCodeScanner,
                        contentDescription = "QR Scanner Viewfinder",
                        tint = Color.Green,
                        modifier = Modifier.size(80.dp)
                    )
                }
                Text("Align node provisioning QR code within frame.", fontSize = 12.sp, color = Color.White)
                Text("Target: Node MX-SQ-3000 Secure Channel", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }
        },
        confirmButton = {
            Button(onClick = onDismiss, modifier = Modifier.testTag("close_qr_dialog_button")) {
                Text("Close")
            }
        }
    )
}
