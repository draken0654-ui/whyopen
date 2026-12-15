package com.example.whyopen.frontend

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.whyopen.storage.SettingsManager
import com.example.whyopen.ui.theme.WhyopenTheme

class OnboardingActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            WhyopenTheme {
                OnboardingScreen(onFinished = {
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                })
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun OnboardingScreen(onFinished: () -> Unit) {
        val context = LocalContext.current
        val settingsManager = remember { SettingsManager(context) }

        var name by remember { mutableStateOf("") }
        var profession by remember { mutableStateOf("") }
        var topics by remember { mutableStateOf("") }
        var selectedLevel by remember { mutableStateOf("Intermediate") }

        val levels = listOf("Beginner / Freshers", "Intermediate / Core", "Advanced / Interview Prep")

        Scaffold(
            containerColor = Color.Black
        ) { padding ->
            LazyColumn(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                item {
                    Spacer(modifier = Modifier.height(24.dp))
                    Text("Welcome to WhyOpen", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Setup your study profile to personalize intentionality prompts.",
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.6f)
                    )
                    Spacer(modifier = Modifier.height(32.dp))
                }

                item {
                    OnboardingInputField(
                        label = "1. What is your name?",
                        value = name,
                        placeholder = "e.g. Alex",
                        onValueChange = { name = it }
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                }

                item {
                    OnboardingInputField(
                        label = "2. What is your Profession or Major?",
                        value = profession,
                        placeholder = "e.g. Computer Science Student, Medical Resident",
                        onValueChange = { profession = it }
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                }

                item {
                    OnboardingInputField(
                        label = "3. What Topics or Subjects are you studying?",
                        value = topics,
                        placeholder = "e.g. Data Structures, Operating Systems, SQL",
                        onValueChange = { topics = it }
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                }

                item {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text("4. Select Challenge Difficulty Level", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color.White)
                        Spacer(modifier = Modifier.height(10.dp))
                        levels.forEach { level ->
                            val isSelected = selectedLevel == level.split(" / ")[0]
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clickable { selectedLevel = level.split(" / ")[0] },
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) Color.White.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.05f)
                                ),
                                border = if (isSelected) androidx.compose.foundation.BorderStroke(1.dp, Color.White) else null
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = isSelected,
                                        onClick = { selectedLevel = level.split(" / ")[0] },
                                        colors = RadioButtonDefaults.colors(selectedColor = Color.White, unselectedColor = Color.Gray)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(level, color = Color.White, fontSize = 14.sp)
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(32.dp))
                }

                item {
                    Button(
                        onClick = {
                            val finalName = if (name.isBlank()) "Focused Mind" else name.trim()
                            val finalProf = if (profession.isBlank()) "Software Engineer" else profession.trim()
                            val finalTopics = if (topics.isBlank()) "Data Structures, Algorithms" else topics.trim()

                            settingsManager.setUserName(finalName)
                            settingsManager.setUserProfession(finalProf)
                            settingsManager.setUserTopics(finalTopics)
                            settingsManager.setDifficultyLevel(selectedLevel)
                            settingsManager.setCustomSubject(finalTopics.split(",").firstOrNull()?.trim() ?: finalTopics)
                            settingsManager.setOnboardingCompleted(true)

                            onFinished()
                        },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
                        enabled = name.isNotBlank() && profession.isNotBlank() && topics.isNotBlank()
                    ) {
                        Text("Get Started & Protect Focus", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }

    @Composable
    fun OnboardingInputField(
        label: String,
        value: String,
        placeholder: String,
        onValueChange: (String) -> Unit
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(label, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color.White)
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                placeholder = { Text(placeholder, color = Color.Gray, fontSize = 13.sp) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = Color.White,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.3f)
                )
            )
        }
    }
}
