package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ai.AssistantActivityState
import com.example.ai.ConnectionState
import com.example.ai.JarvisCatalog
import com.example.ai.LanguagePreference
import com.example.ai.QuickPrompt
import com.example.ui.JarvisUiState
import com.example.ui.components.ConnectionStatusPill
import com.example.ui.components.JarvisCoreOrb
import com.example.ui.theme.JarvisCarbon
import com.example.ui.theme.JarvisCrimson
import com.example.ui.theme.JarvisCrimsonBorder
import com.example.ui.theme.JarvisCrimsonSurface
import com.example.ui.theme.JarvisNeonRed
import com.example.ui.theme.JarvisObsidian
import com.example.ui.theme.JarvisStatusConnected
import com.example.ui.theme.JarvisSteelBorder
import com.example.ui.theme.JarvisTextSecondary
import com.example.ui.theme.JarvisVoidBlack

@Composable
fun HomeScreen(
    uiState: JarvisUiState,
    onOpenChat: () -> Unit,
    onLaunchQuickPrompt: (String) -> Unit,
    onSelectLanguage: (LanguagePreference) -> Unit,
    onVerifyConnection: () -> Unit,
    modifier: Modifier = Modifier
) {
    var roadmapExpanded by rememberSaveable { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF130507),
                        JarvisVoidBlack,
                        JarvisVoidBlack
                    )
                )
            ),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .testTag("home_screen_list"),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // 1. Header Bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.jarvis_app_icon_fg_1795944071042),
                            contentDescription = stringResource(R.string.cd_jarvis_emblem),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                        Column {
                            Text(
                                text = stringResource(R.string.brand_wordmark),
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = stringResource(R.string.brand_subtitle),
                                style = MaterialTheme.typography.labelSmall,
                                color = JarvisTextSecondary
                            )
                        }
                    }

                    ConnectionStatusPill(
                        connectionState = uiState.connectionState,
                        onClick = onVerifyConnection
                    )
                }
            }

            // 2. Central JARVIS Core Hero Card
            item {
                CoreHeroCard(
                    uiState = uiState,
                    onOpenChat = onOpenChat,
                    onVerifyConnection = onVerifyConnection
                )
            }

            // 3. Language Quick Selector
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = stringResource(R.string.home_language_mode),
                        style = MaterialTheme.typography.titleSmall,
                        color = JarvisTextSecondary
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(LanguagePreference.entries) { pref ->
                            val selected = uiState.languagePreference == pref
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectLanguage(pref) },
                                label = {
                                    Text(
                                        text = pref.shortLabel,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = JarvisCarbon,
                                    labelColor = JarvisTextSecondary,
                                    selectedContainerColor = JarvisCrimsonSurface,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = JarvisSteelBorder,
                                    selectedBorderColor = JarvisCrimson
                                ),
                                modifier = Modifier.testTag("home_lang_chip_${pref.name.lowercase()}")
                            )
                        }
                    }
                }
            }

            // 4. Current Session Preview (only if user already chatted)
            if (uiState.messages.isNotEmpty()) {
                item {
                    val latestMessage = uiState.messages.last()
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable(onClick = onOpenChat)
                            .testTag("home_recent_session_card"),
                        shape = RoundedCornerShape(18.dp),
                        color = JarvisCarbon,
                        border = BorderStroke(1.dp, JarvisCrimsonBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.home_recent_session),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = JarvisNeonRed
                                )
                                Text(
                                    text = latestMessage.text.ifBlank { "..." },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = stringResource(
                                        R.string.home_messages_count,
                                        uiState.messages.size
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = JarvisTextSecondary
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = stringResource(R.string.home_continue_chat),
                                tint = JarvisNeonRed
                            )
                        }
                    }
                }
            }

            // 5. Quick Starters (Bilingual & Reasoning)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = stringResource(R.string.home_quick_starters),
                        style = MaterialTheme.typography.titleSmall,
                        color = JarvisTextSecondary
                    )
                    JarvisCatalog.quickPrompts.forEach { quickPrompt ->
                        QuickPromptCard(
                            quickPrompt = quickPrompt,
                            onClick = { onLaunchQuickPrompt(quickPrompt.prompt) }
                        )
                    }
                }
            }

            // 6. Transparent Phase 1–8 Roadmap
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = JarvisObsidian,
                    border = BorderStroke(1.dp, JarvisSteelBorder)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { roadmapExpanded = !roadmapExpanded }
                                .padding(16.dp)
                                .testTag("home_roadmap_toggle"),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = stringResource(R.string.home_roadmap_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = stringResource(R.string.home_roadmap_subtitle),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = JarvisTextSecondary
                                )
                            }
                            Icon(
                                imageVector = if (roadmapExpanded) {
                                    Icons.Filled.ExpandLess
                                } else {
                                    Icons.Filled.ExpandMore
                                },
                                contentDescription = null,
                                tint = JarvisTextSecondary
                            )
                        }

                        AnimatedVisibility(visible = roadmapExpanded) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                JarvisCatalog.roadmap.forEach { item ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.Top,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .padding(top = 6.dp)
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (item.isActive) JarvisStatusConnected
                                                    else JarvisSteelBorder
                                                )
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Text(
                                                    text = "Phase ${item.phaseNumber} · ${item.title}",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = if (item.isActive) {
                                                        MaterialTheme.colorScheme.onSurface
                                                    } else {
                                                        JarvisTextSecondary
                                                    }
                                                )
                                                Text(
                                                    text = item.statusLabel,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (item.isActive) JarvisNeonRed else JarvisTextSecondary
                                                )
                                            }
                                            Text(
                                                text = item.summary,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = JarvisTextSecondary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun CoreHeroCard(
    uiState: JarvisUiState,
    onOpenChat: () -> Unit,
    onVerifyConnection: () -> Unit
) {
    val statusText = when {
        uiState.connectionState is ConnectionState.ConnectionFailed ->
            stringResource(R.string.connection_failed)
        uiState.activityState == AssistantActivityState.THINKING ->
            stringResource(R.string.status_thinking)
        uiState.activityState == AssistantActivityState.RESPONDING ->
            stringResource(R.string.status_responding)
        uiState.activityState == AssistantActivityState.ERROR ->
            stringResource(R.string.status_error)
        else -> stringResource(R.string.status_idle)
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = JarvisCarbon,
        border = BorderStroke(
            width = 1.dp,
            color = if (uiState.connectionState is ConnectionState.ConnectionFailed) {
                JarvisNeonRed.copy(alpha = 0.6f)
            } else {
                JarvisCrimsonBorder.copy(alpha = 0.7f)
            }
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            JarvisCoreOrb(
                activityState = uiState.activityState,
                connectionState = uiState.connectionState,
                size = 152.dp
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = when (val conn = uiState.connectionState) {
                        is ConnectionState.Connected ->
                            "${conn.modelName} · ${conn.latencyMs} ms verified"
                        ConnectionState.Connecting ->
                            "Verifying ${uiState.modelName} via Firebase AI Logic…"
                        is ConnectionState.ConnectionFailed ->
                            conn.reason
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = if (uiState.connectionState is ConnectionState.ConnectionFailed) {
                        JarvisNeonRed
                    } else {
                        JarvisTextSecondary
                    },
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (uiState.connectionState is ConnectionState.ConnectionFailed) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onVerifyConnection,
                        border = BorderStroke(1.dp, JarvisCrimson),
                        modifier = Modifier.testTag("home_retry_connection_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = JarvisNeonRed
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.connection_retry),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Button(
                        onClick = onOpenChat,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = JarvisCrimson,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.testTag("home_open_chat_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Chat,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = stringResource(R.string.home_open_chat))
                    }
                }
            } else {
                Button(
                    onClick = onOpenChat,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = JarvisCrimson,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_open_chat_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Chat,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (uiState.messages.isEmpty()) {
                            stringResource(R.string.home_open_chat)
                        } else {
                            stringResource(R.string.home_continue_chat)
                        },
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickPromptCard(
    quickPrompt: QuickPrompt,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("quick_prompt_${quickPrompt.id}"),
        shape = RoundedCornerShape(16.dp),
        color = JarvisCarbon,
        border = BorderStroke(1.dp, JarvisSteelBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(JarvisCrimsonSurface),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Bolt,
                    contentDescription = null,
                    tint = JarvisNeonRed,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = quickPrompt.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = JarvisObsidian,
                        border = BorderStroke(1.dp, JarvisCrimsonBorder)
                    ) {
                        Text(
                            text = quickPrompt.badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = JarvisNeonRed,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = quickPrompt.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = JarvisTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = JarvisTextSecondary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
