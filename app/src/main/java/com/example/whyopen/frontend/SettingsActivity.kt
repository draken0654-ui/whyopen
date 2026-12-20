package com.example.whyopen.frontend

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.whyopen.BuildConfig
import com.example.whyopen.backend.AiQuestionEngine
import com.example.whyopen.storage.SettingsManager
import com.example.whyopen.storage.WhyOpenRepository
import com.example.whyopen.ui.theme.WhyopenTheme
import com.example.whyopen.viewmodel.SettingsViewModel
import kotlinx.coroutines.launch

class SettingsActivity : ComponentActivity() {
    private lateinit var viewModel: SettingsViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repository = WhyOpenRepository(SettingsManager(this))
        viewModel = SettingsViewModel(repository)
        viewModel.loadSettings()

        setContent {
            WhyopenTheme {
                SettingsScreen(viewModel = viewModel)
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun SettingsScreen(viewModel: SettingsViewModel) {
        val context = LocalContext.current
        val settingsManager = remember { SettingsManager(context) }
        val uiState by viewModel.uiState.collectAsState()
        val levels = listOf("Beginner", "Intermediate", "Advanced")
        val coroutineScope = rememberCoroutineScope()

        var aiServiceStatus by remember { mutableStateOf("Checking...") }
        var questionGenStatus by remember { mutableStateOf("Checking...") }
        var answerVerifStatus by remember { mutableStateOf("Checking...") }
        var backendFailureReason by remember { mutableStateOf<String?>(null) }

        var backendUrlInput by remember { mutableStateOf(settingsManager.getBackendUrl()) }
        var urlValidationError by remember { mutableStateOf<String?>(null) }

        var isTestingBackend by remember { mutableStateOf(false) }
        var testResultStatus by remember { mutableStateOf<String?>(null) }

        LaunchedEffect(Unit) {
            try {
                val status = AiQuestionEngine.checkStatus(context, settingsManager)
                aiServiceStatus = status.aiService
                questionGenStatus = status.questionGeneration
                answerVerifStatus = status.answerVerification
                backendFailureReason = status.failureReason
            } catch (e: Exception) {
                aiServiceStatus = "Disconnected"
                questionGenStatus = "Unavailable"
                answerVerifStatus = "Unavailable"
                backendFailureReason = e.message ?: "Failed to connect to backend server."
            }
        }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Settings", color = Color.White) },
                    navigationIcon = {
                        IconButton(onClick = { finish() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = Color.White)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Black)
                )
            },
            containerColor = Color.Black
        ) { padding ->
            LazyColumn(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .padding(horizontal = 24.dp)
            ) {
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    SettingsSection("Edit Study Profile")

                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.05f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Your Name", color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            OutlinedTextField(
                                value = uiState.name,
                                onValueChange = { viewModel.updateName(it) },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedBorderColor = Color.White,
                                    unfocusedBorderColor = Color.White.copy(alpha = 0.3f)
                                )
                            )

                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Profession / Major", color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            OutlinedTextField(
                                value = uiState.profession,
                                onValueChange = { viewModel.updateProfession(it) },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedBorderColor = Color.White,
                                    unfocusedBorderColor = Color.White.copy(alpha = 0.3f)
                                )
                            )

                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Study Topics (comma-separated)", color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            OutlinedTextField(
                                value = uiState.topics,
                                onValueChange = { viewModel.updateTopics(it) },
                                placeholder = { Text("e.g. Data Structures, OS, SQL", color = Color.Gray) },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedBorderColor = Color.White,
                                    unfocusedBorderColor = Color.White.copy(alpha = 0.3f)
                                )
                            )

                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Difficulty Level", color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                levels.forEach { l ->
                                    val isSelected = uiState.difficulty == l
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = { viewModel.updateDifficulty(l) },
                                        label = { Text(l, fontSize = 12.sp) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = Color.White,
                                            selectedLabelColor = Color.Black,
                                            containerColor = Color.White.copy(alpha = 0.1f),
                                            labelColor = Color.White
                                        )
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Question prompts update immediately when you edit your topics.", color = Color.White.copy(alpha = 0.4f), fontSize = 11.sp)
                        }
                    }

                    // Developer Backend Configuration - ONLY visible in Debug / Development builds
                    if (BuildConfig.IS_DEVELOPMENT_BUILD) {
                        Spacer(modifier = Modifier.height(24.dp))
                        SettingsSection("Developer Backend Configuration")

                        Card(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.05f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Developer Server URL", color = Color.White, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    "Emulator: http://10.0.2.2:8080 | Physical Device: http://<Computer-LAN-IP>:8080",
                                    color = Color.White.copy(alpha = 0.6f),
                                    fontSize = 11.sp
                                )
                                Spacer(modifier = Modifier.height(12.dp))

                                OutlinedTextField(
                                    value = backendUrlInput,
                                    onValueChange = {
                                        backendUrlInput = it
                                        urlValidationError = null
                                    },
                                    label = { Text("Development Server Base URL") },
                                    placeholder = { Text("http://10.0.2.2:8080") },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true,
                                    isError = urlValidationError != null,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White,
                                        focusedBorderColor = Color.White,
                                        unfocusedBorderColor = Color.White.copy(alpha = 0.3f)
                                    )
                                )

                                urlValidationError?.let { err ->
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(err, color = Color.Red, fontSize = 11.sp)
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            val trimmed = backendUrlInput.trim()
                                            if (!AiQuestionEngine.isValidBackendUrl(trimmed)) {
                                                urlValidationError = "Invalid URL. Must start with http:// or https:// (e.g. http://192.168.1.5:8080)"
                                            } else {
                                                settingsManager.setBackendUrl(trimmed)
                                                urlValidationError = null
                                                Toast.makeText(context, "Backend URL saved", Toast.LENGTH_SHORT).show()
                                                coroutineScope.launch {
                                                    isTestingBackend = true
                                                    try {
                                                        val status = AiQuestionEngine.checkStatus(context, settingsManager)
                                                        aiServiceStatus = status.aiService
                                                        questionGenStatus = status.questionGeneration
                                                        answerVerifStatus = status.answerVerification
                                                        backendFailureReason = status.failureReason
                                                    } catch (e: Exception) {
                                                        aiServiceStatus = "Disconnected"
                                                        questionGenStatus = "Unavailable"
                                                        answerVerifStatus = "Unavailable"
                                                        backendFailureReason = e.message
                                                    } finally {
                                                        isTestingBackend = false
                                                    }
                                                }
                                            }
                                        },
                                        modifier = Modifier.weight(1f),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                                    ) {
                                        Text("Save URL", fontSize = 12.sp)
                                    }

                                    OutlinedButton(
                                        onClick = {
                                            val defaultUrl = "http://10.0.2.2:8080"
                                            backendUrlInput = defaultUrl
                                            settingsManager.setBackendUrl(defaultUrl)
                                            urlValidationError = null
                                            Toast.makeText(context, "Reset to default emulator URL", Toast.LENGTH_SHORT).show()
                                        },
                                        modifier = Modifier.weight(1f),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White.copy(alpha = 0.7f))
                                    ) {
                                        Text("Reset Emulator", fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                    SettingsSection("AI Service Status")

                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.05f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("AI Backend Service", color = Color.White, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                if (BuildConfig.IS_DEVELOPMENT_BUILD) "Target: ${AiQuestionEngine.getBackendBaseUrl(settingsManager)}" else "Status: Production Managed Service",
                                color = Color.White.copy(alpha = 0.5f),
                                fontSize = 11.sp
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            StatusRow(label = "AI Service", status = aiServiceStatus)
                            Spacer(modifier = Modifier.height(8.dp))
                            StatusRow(label = "Question Generation", status = questionGenStatus)
                            Spacer(modifier = Modifier.height(8.dp))
                            StatusRow(label = "Answer Verification", status = answerVerifStatus)

                            val failureReason = backendFailureReason
                            if (!failureReason.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color.Red.copy(alpha = 0.15f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            "Connection Failure Detail:",
                                            color = Color.Red,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            failureReason,
                                            color = Color.White.copy(alpha = 0.9f),
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = {
                                    coroutineScope.launch {
                                        isTestingBackend = true
                                        testResultStatus = null
                                        try {
                                            val status = AiQuestionEngine.checkStatus(context, settingsManager)
                                            aiServiceStatus = status.aiService
                                            questionGenStatus = status.questionGeneration
                                            answerVerifStatus = status.answerVerification
                                            backendFailureReason = status.failureReason
                                            testResultStatus = if (status.aiService == "Connected") {
                                                "Connected to AI service."
                                            } else {
                                                "Connection check failed."
                                            }
                                        } catch (e: Exception) {
                                            aiServiceStatus = "Disconnected"
                                            questionGenStatus = "Unavailable"
                                            answerVerifStatus = "Unavailable"
                                            backendFailureReason = e.message ?: "Status check failed."
                                            testResultStatus = e.message ?: "Status check failed."
                                        } finally {
                                            isTestingBackend = false
                                        }
                                    }
                                },
                                enabled = !isTestingBackend,
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black)
                            ) {
                                if (isTestingBackend) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color.Black)
                                } else {
                                    Text("Test Connection")
                                }
                            }

                            testResultStatus?.let { msg ->
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    msg,
                                    color = if (aiServiceStatus == "Connected") Color.Green else Color.Red,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.05f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text("Test Question Generation", color = Color.White, fontWeight = FontWeight.Bold)
                                    Text("Generate a live question for: ${uiState.topics}", color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp)
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedButton(
                                onClick = {
                                    coroutineScope.launch {
                                        try {
                                            val generated = AiQuestionEngine.generateQuestion(context, settingsManager)
                                            Toast.makeText(context, "AI generated a question for your topics.", Toast.LENGTH_SHORT).show()
                                            testResultStatus = "Generated successfully: ${generated.text}"
                                        } catch (e: Exception) {
                                            testResultStatus = e.message ?: "Question generation failed."
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                            ) {
                                Text("Test Question Generation")
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                    SettingsSection("Interruption Rules")
                    SettingsToggle("Lock Categories", "Group apps by category", true)
                    SettingsToggle("Relock Automatically", "Lock app after time expires", true)

                    Spacer(modifier = Modifier.height(24.dp))
                    SettingsSection("Account & Bypass")
                    SettingsItem("Sync Progress", "Backup your focus data")
                    SettingsItem("Emergency Bypass", "Set a 4-digit PIN for bypass")
                    Spacer(modifier = Modifier.height(48.dp))
                }
            }
        }
    }

    @Composable
    fun StatusRow(label: String, status: String) {
        val isPositive = status == "Connected" || status == "Available"
        val isNegative = status == "Disconnected" || status == "Unavailable"
        val color = when {
            isPositive -> Color.Green
            isNegative -> Color.Red
            else -> Color.Yellow
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
            Text(
                status,
                color = color,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
        }
    }

    @Composable
    fun SettingsSection(title: String) {
        Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Spacer(modifier = Modifier.height(12.dp))
    }

    @Composable
    fun SettingsToggle(title: String, desc: String, default: Boolean) {
        var checked by remember { mutableStateOf(default) }
        Card(
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.05f))
        ) {
            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, color = Color.White, fontWeight = FontWeight.Medium)
                    Text(desc, color = Color.White.copy(alpha = 0.5f), fontSize = 12.sp)
                }
                Switch(
                    checked = checked, 
                    onCheckedChange = { checked = it }, 
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = Color.White.copy(alpha = 0.5f),
                        uncheckedThumbColor = Color.Gray,
                        uncheckedTrackColor = Color.Black
                    )
                )
            }
        }
    }

    @Composable
    fun SettingsItem(title: String, desc: String) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.05f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(title, color = Color.White, fontWeight = FontWeight.Medium)
                Text(desc, color = Color.White.copy(alpha = 0.5f), fontSize = 12.sp)
            }
        }
    }
}
