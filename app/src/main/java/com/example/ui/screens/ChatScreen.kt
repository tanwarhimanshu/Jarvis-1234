package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ai.AssistantActivityState
import com.example.ai.ChatMessage
import com.example.ai.JarvisCatalog
import com.example.ai.LanguagePreference
import com.example.ai.MessageSender
import com.example.ui.JarvisUiState
import com.example.ui.components.ConnectionStatusPill
import com.example.ui.components.JarvisCoreOrb
import com.example.ui.theme.JarvisCarbon
import com.example.ui.theme.JarvisCrimson
import com.example.ui.theme.JarvisCrimsonBorder
import com.example.ui.theme.JarvisCrimsonSurface
import com.example.ui.theme.JarvisGraphite
import com.example.ui.theme.JarvisNeonRed
import com.example.ui.theme.JarvisObsidian
import com.example.ui.theme.JarvisSteelBorder
import com.example.ui.theme.JarvisTextSecondary
import com.example.ui.theme.JarvisVoidBlack
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ChatScreen(
    uiState: JarvisUiState,
    onInputChanged: (String) -> Unit,
    onSendMessage: () -> Unit,
    onSendPrompt: (String) -> Unit,
    onStopGeneration: () -> Unit,
    onRetryLastPrompt: () -> Unit,
    onDismissError: () -> Unit,
    onClearConversation: () -> Unit,
    onSelectLanguage: (LanguagePreference) -> Unit,
    onVerifyConnection: () -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    var showClearDialog by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.messages.size, uiState.messages.lastOrNull()?.text?.length) {
        if (uiState.messages.isNotEmpty()) {
            listState.animateScrollToItem(uiState.messages.lastIndex)
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            containerColor = JarvisCarbon,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            textContentColor = JarvisTextSecondary,
            title = { Text(stringResource(R.string.chat_clear_dialog_title)) },
            text = { Text(stringResource(R.string.chat_clear_dialog_body)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearDialog = false
                        onClearConversation()
                    },
                    modifier = Modifier.testTag("confirm_clear_chat_button")
                ) {
                    Text(
                        text = stringResource(R.string.chat_clear_confirm),
                        color = JarvisNeonRed
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text(
                        text = stringResource(R.string.chat_cancel),
                        color = JarvisTextSecondary
                    )
                }
            }
        )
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
                .widthIn(max = 720.dp)
                .imePadding()
        ) {
            // Top App Header
            Surface(
                color = JarvisObsidian,
                tonalElevation = 0.dp
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = stringResource(R.string.chat_title),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = when (uiState.activityState) {
                                    AssistantActivityState.IDLE -> stringResource(R.string.status_idle)
                                    AssistantActivityState.THINKING -> stringResource(R.string.status_thinking)
                                    AssistantActivityState.RESPONDING -> stringResource(R.string.status_responding)
                                    AssistantActivityState.ERROR -> stringResource(R.string.status_error)
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (uiState.isGenerating) JarvisNeonRed else JarvisTextSecondary,
                                modifier = Modifier.testTag("chat_activity_status")
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            ConnectionStatusPill(
                                connectionState = uiState.connectionState,
                                onClick = onVerifyConnection
                            )
                            if (uiState.messages.isNotEmpty()) {
                                IconButton(
                                    onClick = { showClearDialog = true },
                                    modifier = Modifier.testTag("clear_chat_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.DeleteOutline,
                                        contentDescription = stringResource(R.string.chat_clear_cd),
                                        tint = JarvisTextSecondary
                                    )
                                }
                            }
                        }
                    }

                    // Quick Language Mode Row
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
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
                                        style = MaterialTheme.typography.labelMedium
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
                                modifier = Modifier.testTag("chat_lang_chip_${pref.name.lowercase()}")
                            )
                        }
                    }

                    if (uiState.isGenerating) {
                        LinearProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(2.dp),
                            color = JarvisNeonRed,
                            trackColor = JarvisCrimsonSurface
                        )
                    } else {
                        HorizontalDivider(color = JarvisSteelBorder.copy(alpha = 0.6f))
                    }
                }
            }

            // Authentic Error Banner
            if (uiState.lastErrorMessage != null) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .testTag("chat_error_banner"),
                    shape = RoundedCornerShape(14.dp),
                    color = JarvisCrimsonSurface,
                    border = BorderStroke(1.dp, JarvisNeonRed.copy(alpha = 0.65f))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.WarningAmber,
                                contentDescription = null,
                                tint = JarvisNeonRed,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = uiState.lastErrorMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(onClick = onDismissError) {
                                Text(
                                    text = stringResource(R.string.chat_dismiss),
                                    color = JarvisTextSecondary
                                )
                            }
                            if (uiState.lastFailedPrompt != null) {
                                TextButton(
                                    onClick = onRetryLastPrompt,
                                    modifier = Modifier.testTag("chat_retry_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Refresh,
                                        contentDescription = null,
                                        tint = JarvisNeonRed,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = stringResource(R.string.chat_retry),
                                        color = JarvisNeonRed
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Messages List or Empty State
            if (uiState.messages.isEmpty()) {
                ChatEmptyState(
                    uiState = uiState,
                    onSelectPrompt = onSendPrompt,
                    modifier = Modifier.weight(1f)
                )
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .testTag("chat_message_list"),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(uiState.messages, key = { it.id }) { message ->
                        ChatMessageBubble(message = message)
                    }
                }
            }

            // Bottom Composer Bar
            ChatComposerBar(
                inputText = uiState.inputText,
                isGenerating = uiState.isGenerating,
                onInputChanged = onInputChanged,
                onSend = onSendMessage,
                onStop = onStopGeneration
            )
        }
    }
}

@Composable
private fun ChatEmptyState(
    uiState: JarvisUiState,
    onSelectPrompt: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        JarvisCoreOrb(
            activityState = uiState.activityState,
            connectionState = uiState.connectionState,
            size = 112.dp
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.chat_empty_title),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.chat_empty_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = JarvisTextSecondary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(20.dp))
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            JarvisCatalog.quickPrompts.take(3).forEach { starter ->
                Surface(
                    onClick = { onSelectPrompt(starter.prompt) },
                    shape = RoundedCornerShape(14.dp),
                    color = JarvisCarbon,
                    border = BorderStroke(1.dp, JarvisSteelBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("chat_empty_starter_${starter.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = starter.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = starter.badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = JarvisNeonRed
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatMessageBubble(message: ChatMessage) {
    val isUser = message.sender == MessageSender.USER
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    val copiedMsg = stringResource(R.string.chat_copied_toast)
    val timeLabel = remember(message.timestampMs) {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(message.timestampMs))
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(if (isUser) "user_message_bubble" else "assistant_message_bubble"),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            modifier = Modifier.widthIn(max = 560.dp),
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (isUser) 18.dp else 4.dp,
                bottomEnd = if (isUser) 4.dp else 18.dp
            ),
            color = if (isUser) JarvisGraphite else JarvisCarbon,
            border = BorderStroke(
                width = 1.dp,
                color = if (isUser) JarvisCrimsonBorder else JarvisSteelBorder
            )
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(if (isUser) JarvisTextSecondary else JarvisNeonRed)
                        )
                        Text(
                            text = if (isUser) {
                                stringResource(R.string.chat_you_label)
                            } else {
                                stringResource(R.string.chat_jarvis_label)
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isUser) JarvisTextSecondary else JarvisNeonRed
                        )
                        Text(
                            text = "· $timeLabel",
                            style = MaterialTheme.typography.labelSmall,
                            color = JarvisTextSecondary
                        )
                    }

                    if (!isUser && !message.isStreaming && message.text.isNotBlank()) {
                        IconButton(
                            onClick = {
                                clipboard.setText(AnnotatedString(message.text))
                                Toast.makeText(context, copiedMsg, Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("copy_message_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ContentCopy,
                                contentDescription = stringResource(R.string.chat_copy_cd),
                                tint = JarvisTextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                SelectionContainer {
                    val bodyText = when {
                        message.text.isEmpty() && message.isStreaming -> "Thinking…"
                        message.isStreaming -> "${message.text} ▍"
                        else -> message.text
                    }
                    Text(
                        text = bodyText,
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (message.text.isEmpty() && message.isStreaming) {
                            JarvisTextSecondary
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ChatComposerBar(
    inputText: String,
    isGenerating: Boolean,
    onInputChanged: (String) -> Unit,
    onSend: () -> Unit,
    onStop: () -> Unit
) {
    Surface(
        color = JarvisObsidian,
        border = BorderStroke(1.dp, JarvisSteelBorder.copy(alpha = 0.7f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = inputText,
                onValueChange = onInputChanged,
                modifier = Modifier
                    .weight(1f)
                    .testTag("chat_input_field"),
                placeholder = {
                    Text(
                        text = stringResource(R.string.chat_input_placeholder),
                        style = MaterialTheme.typography.bodyMedium,
                        color = JarvisTextSecondary
                    )
                },
                maxLines = 5,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = JarvisCarbon,
                    unfocusedContainerColor = JarvisCarbon,
                    focusedBorderColor = JarvisCrimson,
                    unfocusedBorderColor = JarvisSteelBorder,
                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                    cursorColor = JarvisNeonRed
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(
                    onSend = {
                        if (!isGenerating && inputText.isNotBlank()) {
                            onSend()
                        }
                    }
                )
            )

            if (isGenerating) {
                IconButton(
                    onClick = onStop,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = JarvisNeonRed,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier
                        .size(50.dp)
                        .testTag("chat_stop_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Stop,
                        contentDescription = stringResource(R.string.chat_stop_cd)
                    )
                }
            } else {
                val canSend = inputText.isNotBlank()
                IconButton(
                    onClick = onSend,
                    enabled = canSend,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = JarvisCrimson,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        disabledContainerColor = JarvisCarbon,
                        disabledContentColor = JarvisTextSecondary
                    ),
                    modifier = Modifier
                        .size(50.dp)
                        .testTag("chat_send_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = stringResource(R.string.chat_send_cd)
                    )
                }
            }
        }
    }
}
