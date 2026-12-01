package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ai.AssistantActivityState
import com.example.ai.VoiceEngine
import com.example.service.JarvisVoiceForegroundService
import com.example.ui.JarvisUiState
import com.example.ui.JarvisViewModel
import com.example.ui.components.JarvisCoreOrb
import com.example.ui.theme.JarvisCarbon
import com.example.ui.theme.JarvisCrimson
import com.example.ui.theme.JarvisCrimsonBorder
import com.example.ui.theme.JarvisCrimsonSurface
import com.example.ui.theme.JarvisNeonRed
import com.example.ui.theme.JarvisObsidian
import com.example.ui.theme.JarvisSteelBorder
import com.example.ui.theme.JarvisTextSecondary
import com.example.ui.theme.JarvisVoidBlack

@Composable
fun VoiceScreen(
    uiState: JarvisUiState,
    viewModel: JarvisViewModel,
    voiceEngine: VoiceEngine,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var isListening by remember { mutableStateOf(false) }
    var isHandsFreeActive by remember { mutableStateOf(false) }
    var speechRate by remember { mutableStateOf(1.0f) }
    var voiceTextInput by remember { mutableStateOf("") }
    var assistantSpokenStatus by remember { mutableStateOf("Say something or tap the mic to speak with JARVIS.") }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            isListening = true
            assistantSpokenStatus = "Listening..."
            voiceEngine.setLanguage(uiState.languagePreference)
            voiceEngine.startListening(
                languagePreference = uiState.languagePreference,
                onResult = { recognizedText ->
                    isListening = false
                    assistantSpokenStatus = "User: \"$recognizedText\"\nThinking..."
                    viewModel.sendMessageAndSpeak(
                        promptOverride = recognizedText,
                        onResponseReady = { aiResponse ->
                            assistantSpokenStatus = aiResponse
                            voiceEngine.speak(aiResponse) {
                                // Spoken successfully
                            }
                        }
                    )
                },
                onError = { err ->
                    isListening = false
                    assistantSpokenStatus = err
                }
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(JarvisVoidBlack),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text(
                text = "Voice Assistant",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = JarvisCarbon,
                border = BorderStroke(1.dp, JarvisCrimsonBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    JarvisCoreOrb(
                        activityState = if (isListening) AssistantActivityState.THINKING else uiState.activityState,
                        connectionState = uiState.connectionState,
                        size = 140.dp
                    )

                    Text(
                        text = if (isListening) "Listening for your voice…" else assistantSpokenStatus,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = {
                                if (isListening) {
                                    isListening = false
                                    voiceEngine.stopListening()
                                } else {
                                    micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isListening) JarvisNeonRed else JarvisCrimson
                            ),
                            shape = CircleShape,
                            modifier = Modifier
                                .size(72.dp)
                                .testTag("voice_mic_button")
                        ) {
                            Icon(
                                imageVector = if (isListening) Icons.Filled.MicOff else Icons.Filled.Mic,
                                contentDescription = "Toggle microphone",
                                modifier = Modifier.size(32.dp)
                            )
                        }

                        Button(
                            onClick = {
                                voiceEngine.stopSpeaking()
                                viewModel.stopGeneration()
                                isListening = false
                                assistantSpokenStatus = "Speech & generation stopped."
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = JarvisObsidian),
                            border = BorderStroke(1.dp, JarvisSteelBorder),
                            shape = CircleShape,
                            modifier = Modifier.size(56.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Stop,
                                contentDescription = "Stop speaking",
                                tint = JarvisNeonRed,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = voiceTextInput,
                            onValueChange = { voiceTextInput = it },
                            placeholder = { Text("Type prompt if voice fails...", color = JarvisTextSecondary) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("voice_text_input"),
                            shape = RoundedCornerShape(16.dp),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = JarvisCrimson,
                                unfocusedBorderColor = JarvisSteelBorder,
                                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                            )
                        )
                        Button(
                            onClick = {
                                val prompt = voiceTextInput.trim()
                                if (prompt.isNotEmpty()) {
                                    voiceTextInput = ""
                                    assistantSpokenStatus = "User: \"$prompt\"\nThinking..."
                                    viewModel.sendMessageAndSpeak(
                                        promptOverride = prompt,
                                        onResponseReady = { aiResponse ->
                                            assistantSpokenStatus = aiResponse
                                            voiceEngine.speak(aiResponse)
                                        }
                                    )
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = JarvisCrimson),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.testTag("voice_send_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Send,
                                contentDescription = "Send prompt",
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // Hands-Free Background Service card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = JarvisObsidian,
                border = BorderStroke(1.dp, JarvisSteelBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Hands-Free & Background Voice",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Enables foreground microphone service with persistent notification so JARVIS listens when the app is in the background.",
                        style = MaterialTheme.typography.bodySmall,
                        color = JarvisTextSecondary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Hands-Free Mode",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Switch(
                            checked = isHandsFreeActive,
                            onCheckedChange = { active ->
                                isHandsFreeActive = active
                                val serviceIntent = Intent(context, JarvisVoiceForegroundService::class.java)
                                if (active) {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                        context.startForegroundService(serviceIntent)
                                    } else {
                                        context.startService(serviceIntent)
                                    }
                                } else {
                                    context.stopService(serviceIntent)
                                }
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                checkedTrackColor = JarvisCrimson
                            ),
                            modifier = Modifier.testTag("hands_free_switch")
                        )
                    }
                }
            }

            // Speech Rate Control
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = JarvisObsidian,
                border = BorderStroke(1.dp, JarvisSteelBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Speech Synthesis Speed: ${String.format("%.1f", speechRate)}x",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Slider(
                        value = speechRate,
                        onValueChange = { rate ->
                            speechRate = rate
                            voiceEngine.speakingRate = rate
                        },
                        valueRange = 0.5f..2.0f,
                        steps = 5,
                        colors = SliderDefaults.colors(
                            thumbColor = JarvisNeonRed,
                            activeTrackColor = JarvisCrimson
                        ),
                        modifier = Modifier.testTag("speech_rate_slider")
                    )
                }
            }
        }
    }
}
