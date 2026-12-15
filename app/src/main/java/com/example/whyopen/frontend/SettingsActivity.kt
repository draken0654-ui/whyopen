package com.example.whyopen.frontend

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.whyopen.storage.Difficulty
import com.example.whyopen.storage.Profession
import com.example.whyopen.storage.SettingsManager
import com.example.whyopen.storage.SubTopic
import com.example.whyopen.ui.theme.WhyopenTheme

class SettingsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            WhyopenTheme {
                SettingsScreen()
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun SettingsScreen() {
        val context = LocalContext.current
        val settingsManager = remember { SettingsManager(context) }

        var currentProfession by remember { mutableStateOf(settingsManager.getProfession()) }
        var currentSubTopic by remember { mutableStateOf(settingsManager.getSubTopic()) }
        var currentDifficulty by remember { mutableStateOf(settingsManager.getDifficulty()) }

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
                    SettingsSection("Study Domain & Profession")

                    DomainDropdownSetting(
                        title = "Major / Profession",
                        currentValue = currentProfession.displayName,
                        options = Profession.entries.map { it.displayName },
                        onSelect = { index ->
                            val selected = Profession.entries[index]
                            currentProfession = selected
                            settingsManager.setProfession(selected)
                        }
                    )

                    DomainDropdownSetting(
                        title = "Active Subject / Topic",
                        currentValue = currentSubTopic.displayName,
                        options = SubTopic.entries.map { it.displayName },
                        onSelect = { index ->
                            val selected = SubTopic.entries[index]
                            currentSubTopic = selected
                            settingsManager.setSubTopic(selected)
                        }
                    )

                    DomainDropdownSetting(
                        title = "Challenge Difficulty",
                        currentValue = currentDifficulty.displayName,
                        options = Difficulty.entries.map { it.displayName },
                        onSelect = { index ->
                            val selected = Difficulty.entries[index]
                            currentDifficulty = selected
                            settingsManager.setDifficulty(selected)
                        }
                    )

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
    fun DomainDropdownSetting(
        title: String,
        currentValue: String,
        options: List<String>,
        onSelect: (Int) -> Unit
    ) {
        var expanded by remember { mutableStateOf(false) }

        Card(
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.05f))
        ) {
            Box(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { expanded = true },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(title, color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(currentValue, color = Color.White, fontWeight = FontWeight.Medium, fontSize = 15.sp)
                    }
                    Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = Color.White)
                }

                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    modifier = Modifier.fillMaxWidth(0.8f)
                ) {
                    options.forEachIndexed { index, option ->
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = {
                                onSelect(index)
                                expanded = false
                            }
                        )
                    }
                }
            }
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
