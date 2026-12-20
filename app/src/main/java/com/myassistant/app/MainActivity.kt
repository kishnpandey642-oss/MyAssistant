package com.myassistant.app

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.myassistant.app.actions.ActionExecutor
import com.myassistant.app.ai.GeminiClient
import com.myassistant.app.voice.VoiceManager
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                AssistantScreen()
            }
        }
    }
}

@Composable
fun AssistantScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = remember { context.getSharedPreferences("myassistant_prefs", Context.MODE_PRIVATE) }

    var apiKey by remember { mutableStateOf(prefs.getString("gemini_api_key", "") ?: "") }
    var showSettings by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf("Mic dabao aur bolo") }
    var lastUserText by remember { mutableStateOf("") }
    var lastReplyText by remember { mutableStateOf("") }

    val actionExecutor = remember { ActionExecutor(context) }

    val voiceManager = remember {
        VoiceManager(
            context = context,
            onPartialOrState = { state -> statusText = state },
            onResult = { spoken ->
                lastUserText = spoken
                val localReply = actionExecutor.tryLocalCommand(spoken)
                if (localReply != null) {
                    lastReplyText = localReply
                    statusText = "Done"
                } else {
                    statusText = "Soch raha hoon..."
                    scope.launch {
                        val reply = GeminiClient(apiKey).ask(spoken)
                        lastReplyText = reply
                        statusText = "Ready"
                    }
                }
            },
            onError = { err -> statusText = err }
        )
    }

    LaunchedEffect(lastReplyText) {
        if (lastReplyText.isNotBlank()) {
            voiceManager.speak(lastReplyText)
        }
    }

    DisposableEffect(Unit) {
        onDispose { voiceManager.release() }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) voiceManager.startListening()
        else statusText = "Mic permission zaroori hai."
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B1020))
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "MyAssistant",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            IconButton(onClick = { showSettings = true }) {
                Icon(Icons.Default.Settings, contentDescription = "Settings", tint = Color.White)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = statusText,
            color = Color(0xFF7DD3FC),
            fontSize = 16.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        if (lastUserText.isNotBlank()) {
            Surface(
                color = Color(0xFF1E293B),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Tum: $lastUserText",
                    color = Color.White,
                    modifier = Modifier.padding(14.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        if (lastReplyText.isNotBlank()) {
            Surface(
                color = Color(0xFF0F2A44),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "AI: $lastReplyText",
                    color = Color(0xFFE0F2FE),
                    modifier = Modifier.padding(14.dp)
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = {
                val hasMic = ContextCompat.checkSelfPermission(
                    context, Manifest.permission.RECORD_AUDIO
                ) == PackageManager.PERMISSION_GRANTED
                if (hasMic) voiceManager.startListening()
                else micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            },
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
            modifier = Modifier.size(88.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Mic,
                contentDescription = "Speak",
                tint = Color.White,
                modifier = Modifier.size(38.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }

    if (showSettings) {
        var tempKey by remember { mutableStateOf(apiKey) }
        AlertDialog(
            onDismissRequest = { showSettings = false },
            title = { Text("Gemini API Key") },
            text = {
                OutlinedTextField(
                    value = tempKey,
                    onValueChange = { tempKey = it },
                    label = { Text("Paste API Key") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    apiKey = tempKey.trim()
                    prefs.edit().putString("gemini_api_key", apiKey).apply()
                    showSettings = false
                }) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSettings = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
