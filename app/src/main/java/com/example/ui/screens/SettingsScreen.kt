package com.example.ui.screens

import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.InstallMobile
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.ai.AppCheckRuntimeState
import com.example.ai.ConnectionState
import com.example.ai.GeminiModel
import com.example.ai.LanguagePreference
import com.example.ai.ResponseStyle
import com.example.data.UpdateState
import com.example.ui.JarvisUiState
import com.example.ui.components.ConnectionStatusPill
import com.example.ui.theme.JarvisCarbon
import com.example.ui.theme.JarvisCrimson
import com.example.ui.theme.JarvisCrimsonBorder
import com.example.ui.theme.JarvisCrimsonSurface
import com.example.ui.theme.JarvisNeonRed
import com.example.ui.theme.JarvisSteelBorder
import com.example.ui.theme.JarvisTextSecondary
import com.example.ui.theme.JarvisVoidBlack
import java.io.File

@Composable
fun SettingsScreen(
    uiState: JarvisUiState,
    updateState: UpdateState,
    onSelectLanguage: (LanguagePreference) -> Unit,
    onSelectStyle: (ResponseStyle) -> Unit,
    onSelectModel: (String) -> Unit,
    onVerifyConnection: () -> Unit,
    onSetApiKey: (String) -> Unit,
    onSetGitHubOwner: (String) -> Unit,
    onSetGitHubRepo: (String) -> Unit,
    onCheckForUpdates: () -> Unit,
    onDownloadAndInstall: (String) -> Unit,
    onInstallApk: (File) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val appCheck = AppCheckRuntimeState.diagnostics
    val deviceName = listOf(Build.MANUFACTURER, Build.MODEL)
        .filter { !it.isNullOrBlank() }
        .joinToString(" ")
        .ifBlank { "Android Device" }
    val androidVersion = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})"

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(JarvisVoidBlack),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .testTag("settings_screen_list"),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Text(
                    text = stringResource(R.string.settings_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            // 1. AI Engine & Connection Diagnostics
            item {
                SettingsSectionCard(
                    title = stringResource(R.string.settings_ai_engine_title),
                    icon = Icons.Outlined.Memory
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Status",
                            style = MaterialTheme.typography.bodyMedium,
                            color = JarvisTextSecondary
                        )
                        ConnectionStatusPill(
                            connectionState = uiState.connectionState,
                            onClick = onVerifyConnection,
                            showLatency = true
                        )
                    }

                    if (uiState.connectionState is ConnectionState.ConnectionFailed) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = JarvisCrimsonSurface,
                            border = BorderStroke(1.dp, JarvisCrimsonBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = uiState.connectionState.reason,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    HorizontalDivider(color = JarvisSteelBorder.copy(alpha = 0.6f))

                    // Model Selection
                    Text(
                        text = "Select Gemini Model",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    GeminiModel.entries.forEach { model ->
                        val selected = uiState.modelName == model.modelId
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectModel(model.modelId) }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selected,
                                onClick = { onSelectModel(model.modelId) },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = JarvisNeonRed,
                                    unselectedColor = JarvisTextSecondary
                                )
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = model.displayLabel,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = model.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = JarvisTextSecondary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    DiagnosticRow(
                        label = stringResource(R.string.settings_transport_label),
                        value = if (uiState.apiKey.startsWith("AIza")) "Direct Google AI Studio API (Bypasses App Check)" else "Direct REST Client"
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    var apiKeyInput by remember(uiState.apiKey) { mutableStateOf(uiState.apiKey) }
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Google Gemini API Key (Must start with 'AIza')",
                            style = MaterialTheme.typography.labelSmall,
                            color = JarvisTextSecondary
                        )
                        OutlinedTextField(
                            value = apiKeyInput,
                            onValueChange = { newValue ->
                                apiKeyInput = newValue
                                onSetApiKey(newValue)
                            },
                            placeholder = { Text("Paste AIza... API key here", color = JarvisTextSecondary) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("api_key_input")
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = onVerifyConnection,
                        enabled = uiState.connectionState !is ConnectionState.Connecting,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = JarvisCrimson,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("test_connection_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.connection_test),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }

            // 2. Language Preference
            item {
                SettingsSectionCard(
                    title = stringResource(R.string.settings_language_title),
                    icon = Icons.Outlined.Language
                ) {
                    LanguagePreference.entries.forEach { pref ->
                        val selected = uiState.languagePreference == pref
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectLanguage(pref) }
                                .padding(vertical = 8.dp)
                                .testTag("settings_lang_${pref.name.lowercase()}"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selected,
                                onClick = { onSelectLanguage(pref) },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = JarvisNeonRed,
                                    unselectedColor = JarvisTextSecondary
                                )
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = pref.displayLabel,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = pref.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = JarvisTextSecondary
                                )
                            }
                        }
                    }
                }
            }

            // 3. Response Style
            item {
                SettingsSectionCard(
                    title = stringResource(R.string.settings_style_title),
                    icon = Icons.Outlined.Tune
                ) {
                    ResponseStyle.entries.forEach { style ->
                        val selected = uiState.responseStyle == style
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectStyle(style) }
                                .padding(vertical = 8.dp)
                                .testTag("settings_style_${style.name.lowercase()}"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selected,
                                onClick = { onSelectStyle(style) },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = JarvisNeonRed,
                                    unselectedColor = JarvisTextSecondary
                                )
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = style.displayLabel,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = style.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = JarvisTextSecondary
                                )
                            }
                        }
                    }
                }
            }

            // 4. App Updates (GitHub)
            item {
                SettingsSectionCard(
                    title = "App Updates (GitHub)",
                    icon = Icons.Outlined.SystemUpdate
                ) {
                    DiagnosticRow(
                        label = "Current Installed Version",
                        value = "v${BuildConfig.VERSION_NAME}"
                    )

                    var ownerInput by remember(uiState.githubOwner) { mutableStateOf(uiState.githubOwner) }
                    var repoInput by remember(uiState.githubRepo) { mutableStateOf(uiState.githubRepo) }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = ownerInput,
                            onValueChange = {
                                ownerInput = it
                                onSetGitHubOwner(it)
                            },
                            label = { Text("GitHub Username / Owner", color = JarvisTextSecondary) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = repoInput,
                            onValueChange = {
                                repoInput = it
                                onSetGitHubRepo(it)
                            },
                            label = { Text("GitHub Repository Name", color = JarvisTextSecondary) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    when (val state = updateState) {
                        is UpdateState.Checking -> {
                            Text(text = state.message, style = MaterialTheme.typography.bodySmall, color = JarvisNeonRed)
                        }
                        is UpdateState.UpToDate -> {
                            Text(text = "You are running the latest version (${BuildConfig.VERSION_NAME}).", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                        }
                        is UpdateState.UpdateAvailable -> {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = JarvisCrimsonSurface,
                                border = BorderStroke(1.dp, JarvisCrimsonBorder)
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(text = "New version available: ${state.tagName}", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                    Text(text = state.releaseNotes.take(200), style = MaterialTheme.typography.bodySmall, color = JarvisTextSecondary)
                                    Button(
                                        onClick = { onDownloadAndInstall(state.downloadUrl) },
                                        colors = ButtonDefaults.buttonColors(containerColor = JarvisCrimson),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Icon(Icons.Filled.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Download & Update")
                                    }
                                }
                            }
                        }
                        is UpdateState.Downloading -> {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(text = "Downloading update... ${state.progressPercent}%", style = MaterialTheme.typography.bodySmall, color = JarvisNeonRed)
                                LinearProgressIndicator(
                                    progress = { state.progressPercent / 100f },
                                    modifier = Modifier.fillMaxWidth(),
                                    color = JarvisNeonRed,
                                    trackColor = JarvisCarbon
                                )
                            }
                        }
                        is UpdateState.ReadyToInstall -> {
                            Button(
                                onClick = { onInstallApk(state.apkFile) },
                                colors = ButtonDefaults.buttonColors(containerColor = JarvisCrimson),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Filled.InstallMobile, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Install Update Now")
                            }
                        }
                        is UpdateState.Error -> {
                            Text(text = state.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                        }
                        is UpdateState.Idle -> {}
                    }

                    Button(
                        onClick = onCheckForUpdates,
                        colors = ButtonDefaults.buttonColors(containerColor = JarvisCarbon, contentColor = MaterialTheme.colorScheme.onSurface),
                        border = BorderStroke(1.dp, JarvisSteelBorder),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Check for Updates")
                    }
                }
            }

            // 5. Device & Privacy Info
            item {
                SettingsSectionCard(
                    title = stringResource(R.string.settings_device_title),
                    icon = Icons.Outlined.Devices
                ) {
                    DiagnosticRow(
                        label = stringResource(R.string.settings_device_model),
                        value = deviceName
                    )
                    DiagnosticRow(
                        label = stringResource(R.string.settings_android_version),
                        value = androidVersion
                    )
                    HorizontalDivider(color = JarvisSteelBorder.copy(alpha = 0.6f))
                    Text(
                        text = stringResource(R.string.settings_privacy_note),
                        style = MaterialTheme.typography.bodySmall,
                        color = JarvisTextSecondary
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    icon: ImageVector,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = JarvisCarbon,
        border = BorderStroke(1.dp, JarvisSteelBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = JarvisNeonRed,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            content()
        }
    }
}

@Composable
private fun DiagnosticRow(
    label: String,
    value: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = JarvisTextSecondary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
