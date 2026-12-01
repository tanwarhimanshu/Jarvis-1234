package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.IntegrationInstructions
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material.icons.outlined.IntegrationInstructions
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ai.VoiceEngine
import com.example.data.JarvisDataRepository
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.IntegrationsScreen
import com.example.ui.screens.MemoryScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TasksScreen
import com.example.ui.screens.VoiceScreen
import com.example.ui.theme.JarvisCrimsonSurface
import com.example.ui.theme.JarvisNeonRed
import com.example.ui.theme.JarvisObsidian
import com.example.ui.theme.JarvisTextSecondary
import com.example.ui.theme.JarvisVoidBlack

enum class JarvisTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME(
        route = "home",
        label = "Core",
        selectedIcon = Icons.Filled.Hub,
        unselectedIcon = Icons.Outlined.Hub
    ),
    CHAT(
        route = "chat",
        label = "Chat",
        selectedIcon = Icons.AutoMirrored.Filled.Chat,
        unselectedIcon = Icons.AutoMirrored.Outlined.Chat
    ),
    VOICE(
        route = "voice",
        label = "Voice",
        selectedIcon = Icons.Filled.Mic,
        unselectedIcon = Icons.Outlined.Mic
    ),
    MEMORY(
        route = "memory",
        label = "Memory",
        selectedIcon = Icons.Filled.Memory,
        unselectedIcon = Icons.Outlined.Memory
    ),
    TASKS(
        route = "tasks",
        label = "Tasks",
        selectedIcon = Icons.Filled.TaskAlt,
        unselectedIcon = Icons.Outlined.TaskAlt
    ),
    INTEGRATIONS(
        route = "integrations",
        label = "Integrations",
        selectedIcon = Icons.Filled.IntegrationInstructions,
        unselectedIcon = Icons.Outlined.IntegrationInstructions
    ),
    SETTINGS(
        route = "settings",
        label = "Settings",
        selectedIcon = Icons.Filled.Settings,
        unselectedIcon = Icons.Outlined.Settings
    )
}

@Composable
fun JarvisApp(
    viewModel: JarvisViewModel,
    dataRepository: JarvisDataRepository,
    voiceEngine: VoiceEngine,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var currentTab by rememberSaveable { mutableStateOf(JarvisTab.HOME) }

    BackHandler(enabled = currentTab != JarvisTab.HOME) {
        currentTab = JarvisTab.HOME
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(JarvisVoidBlack)
    ) {
        val useRail = maxWidth >= 840.dp

        if (useRail) {
            Row(modifier = Modifier.fillMaxSize()) {
                NavigationRail(
                    containerColor = JarvisObsidian,
                    modifier = Modifier
                        .fillMaxHeight()
                        .statusBarsPadding()
                ) {
                    JarvisTab.entries.forEach { tab ->
                        val selected = currentTab == tab
                        NavigationRailItem(
                            selected = selected,
                            onClick = { currentTab = tab },
                            icon = {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.label
                                )
                            },
                            label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = JarvisNeonRed,
                                selectedTextColor = MaterialTheme.colorScheme.onSurface,
                                indicatorColor = JarvisCrimsonSurface,
                                unselectedIconColor = JarvisTextSecondary,
                                unselectedTextColor = JarvisTextSecondary
                            ),
                            modifier = Modifier.testTag("nav_item_${tab.route}")
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .statusBarsPadding()
                ) {
                    JarvisScreenContent(
                        currentTab = currentTab,
                        uiState = uiState,
                        viewModel = viewModel,
                        dataRepository = dataRepository,
                        voiceEngine = voiceEngine,
                        onNavigateToChat = { currentTab = JarvisTab.CHAT }
                    )
                }
            }
        } else {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = JarvisVoidBlack,
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    NavigationBar(
                        containerColor = JarvisObsidian,
                        tonalElevation = 0.dp,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        JarvisTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = JarvisNeonRed,
                                    selectedTextColor = MaterialTheme.colorScheme.onSurface,
                                    indicatorColor = JarvisCrimsonSurface,
                                    unselectedIconColor = JarvisTextSecondary,
                                    unselectedTextColor = JarvisTextSecondary
                                ),
                                modifier = Modifier.testTag("nav_item_${tab.route}")
                            )
                        }
                    }
                }
            ) { innerPadding ->
                JarvisScreenContent(
                    currentTab = currentTab,
                    uiState = uiState,
                    viewModel = viewModel,
                    dataRepository = dataRepository,
                    voiceEngine = voiceEngine,
                    onNavigateToChat = { currentTab = JarvisTab.CHAT },
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }
}

@Composable
private fun JarvisScreenContent(
    currentTab: JarvisTab,
    uiState: JarvisUiState,
    viewModel: JarvisViewModel,
    dataRepository: JarvisDataRepository,
    voiceEngine: VoiceEngine,
    onNavigateToChat: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (currentTab) {
        JarvisTab.HOME -> HomeScreen(
            uiState = uiState,
            onOpenChat = onNavigateToChat,
            onLaunchQuickPrompt = { prompt ->
                onNavigateToChat()
                viewModel.sendMessage(promptOverride = prompt)
            },
            onSelectLanguage = viewModel::setLanguagePreference,
            onVerifyConnection = { viewModel.verifyConnection() },
            modifier = modifier
        )

        JarvisTab.CHAT -> ChatScreen(
            uiState = uiState,
            onInputChanged = viewModel::updateInputText,
            onSendMessage = { viewModel.sendMessage() },
            onSendPrompt = { prompt -> viewModel.sendMessage(promptOverride = prompt) },
            onStopGeneration = viewModel::stopGeneration,
            onRetryLastPrompt = viewModel::retryLastPrompt,
            onDismissError = viewModel::dismissError,
            onClearConversation = viewModel::clearConversation,
            onSelectLanguage = viewModel::setLanguagePreference,
            onVerifyConnection = { viewModel.verifyConnection() },
            modifier = modifier
        )

        JarvisTab.VOICE -> VoiceScreen(
            uiState = uiState,
            viewModel = viewModel,
            voiceEngine = voiceEngine,
            modifier = modifier
        )

        JarvisTab.MEMORY -> MemoryScreen(
            dataRepository = dataRepository,
            modifier = modifier
        )

        JarvisTab.TASKS -> TasksScreen(
            dataRepository = dataRepository,
            modifier = modifier
        )

        JarvisTab.INTEGRATIONS -> IntegrationsScreen(
            modifier = modifier
        )

        JarvisTab.SETTINGS -> {
            val context = LocalContext.current
            val updateState by viewModel.updateState.collectAsStateWithLifecycle()
            SettingsScreen(
                uiState = uiState,
                updateState = updateState,
                onSelectLanguage = viewModel::setLanguagePreference,
                onSelectStyle = viewModel::setResponseStyle,
                onSelectModel = viewModel::setModelName,
                onVerifyConnection = { viewModel.verifyConnection() },
                onSetApiKey = viewModel::setApiKey,
                onSetGitHubOwner = viewModel::setGitHubOwner,
                onSetGitHubRepo = viewModel::setGitHubRepo,
                onCheckForUpdates = viewModel::checkForUpdates,
                onDownloadAndInstall = viewModel::downloadAndInstallUpdate,
                onInstallApk = { file -> viewModel.installApk(context, file) },
                modifier = modifier
            )
        }
    }
}
