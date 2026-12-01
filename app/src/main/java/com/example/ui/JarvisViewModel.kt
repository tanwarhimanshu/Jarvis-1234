package com.example.ui

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ai.AssistantActivityState
import com.example.ai.ChatMessage
import com.example.ai.ConnectionState
import com.example.ai.DEFAULT_GEMINI_MODEL
import com.example.ai.FirebaseJarvisAiClient
import com.example.ai.JarvisAiClient
import com.example.ai.LanguagePreference
import com.example.ai.MessageSender
import com.example.ai.ResponseStyle
import com.example.data.AppUpdateManager
import com.example.data.SettingsRepository
import com.example.data.UpdateState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import java.io.File

private const val TAG = "JarvisViewModel"
private const val CONNECTION_TIMEOUT_MS = 60_000L
private const val GENERATION_TIMEOUT_MS = 60_000L

data class JarvisUiState(
    val modelName: String = DEFAULT_GEMINI_MODEL,
    val connectionState: ConnectionState = ConnectionState.Connecting,
    val activityState: AssistantActivityState = AssistantActivityState.IDLE,
    val messages: List<ChatMessage> = emptyList(),
    val inputText: String = "",
    val languagePreference: LanguagePreference = LanguagePreference.AUTO,
    val responseStyle: ResponseStyle = ResponseStyle.BALANCED,
    val lastErrorMessage: String? = null,
    val lastFailedPrompt: String? = null,
    val apiKey: String = "",
    val githubOwner: String = "",
    val githubRepo: String = ""
) {
    val isGenerating: Boolean
        get() = activityState == AssistantActivityState.THINKING ||
            activityState == AssistantActivityState.RESPONDING
}

class JarvisViewModel(
    private val appContext: Context,
    private val settingsRepository: SettingsRepository,
    autoVerifyOnInit: Boolean = true
) : ViewModel() {

    private var currentApiKey = ""
    private var currentModelName = DEFAULT_GEMINI_MODEL

    private val aiClient: JarvisAiClient
        get() = FirebaseJarvisAiClient(appContext, modelName = currentModelName, apiKeyProvider = { currentApiKey })

    private val appUpdateManager = AppUpdateManager(appContext)
    val updateState: StateFlow<UpdateState> = appUpdateManager.updateState

    private val _uiState = MutableStateFlow(
        JarvisUiState(modelName = DEFAULT_GEMINI_MODEL)
    )
    val uiState: StateFlow<JarvisUiState> = _uiState.asStateFlow()

    private var connectionJob: Job? = null
    private var generationJob: Job? = null
    private var userRequestedStop: Boolean = false

    init {
        viewModelScope.launch {
            settingsRepository.settingsFlow.collect { settings ->
                currentApiKey = settings.apiKey
                currentModelName = settings.modelName.ifBlank { DEFAULT_GEMINI_MODEL }
                _uiState.update { current ->
                    current.copy(
                        languagePreference = settings.languagePreference,
                        responseStyle = settings.responseStyle,
                        apiKey = settings.apiKey,
                        modelName = currentModelName,
                        githubOwner = settings.githubOwner,
                        githubRepo = settings.githubRepo
                    )
                }
            }
        }
        if (autoVerifyOnInit) {
            verifyConnection(initialDelayMs = 350L)
        }
    }

    fun verifyConnection(initialDelayMs: Long = 0L) {
        connectionJob?.cancel()
        connectionJob = viewModelScope.launch {
            _uiState.update { it.copy(connectionState = ConnectionState.Connecting) }
            if (initialDelayMs > 0L) {
                kotlinx.coroutines.delay(initialDelayMs)
            }
            try {
                val result = withTimeout(CONNECTION_TIMEOUT_MS) {
                    aiClient.verifyConnection()
                }
                result.fold(
                    onSuccess = { latencyMs ->
                        _uiState.update {
                            it.copy(
                                connectionState = ConnectionState.Connected(
                                    modelName = aiClient.modelName,
                                    latencyMs = latencyMs,
                                    verifiedAtMs = System.currentTimeMillis()
                                )
                            )
                        }
                    },
                    onFailure = { err ->
                        val reason = err.localizedMessage
                            ?: "Unable to verify connection to Gemini."
                        _uiState.update {
                            it.copy(
                                connectionState = ConnectionState.ConnectionFailed(
                                    reason = reason,
                                    checkedAtMs = System.currentTimeMillis()
                                )
                            )
                        }
                    }
                )
            } catch (e: TimeoutCancellationException) {
                safeLogWarn("Connection verification timed out after ${CONNECTION_TIMEOUT_MS}ms")
                _uiState.update {
                    it.copy(
                        connectionState = ConnectionState.ConnectionFailed(
                            reason = "Connection verification timed out. Check your internet and tap Retry.",
                            checkedAtMs = System.currentTimeMillis()
                        )
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                safeLogError("Unexpected error verifying connection", e)
                _uiState.update {
                    it.copy(
                        connectionState = ConnectionState.ConnectionFailed(
                            reason = e.localizedMessage ?: "Connection verification failed.",
                            checkedAtMs = System.currentTimeMillis()
                        )
                    )
                }
            }
        }
    }

    fun updateInputText(newText: String) {
        _uiState.update { it.copy(inputText = newText) }
    }

    fun sendMessage(promptOverride: String? = null) {
        val currentState = _uiState.value
        if (currentState.isGenerating) return

        val prompt = (promptOverride ?: currentState.inputText).trim()
        if (prompt.isEmpty()) return

        connectionJob?.cancel()

        val historySnapshot = currentState.messages.filter { !it.isError && !it.isStreaming }
        val userMessage = ChatMessage(
            sender = MessageSender.USER,
            text = prompt
        )
        val assistantPlaceholder = ChatMessage(
            sender = MessageSender.ASSISTANT,
            text = "",
            isStreaming = true
        )

        userRequestedStop = false
        _uiState.update { state ->
            state.copy(
                inputText = if (promptOverride == null) "" else state.inputText,
                messages = state.messages + userMessage + assistantPlaceholder,
                activityState = AssistantActivityState.THINKING,
                lastErrorMessage = null,
                lastFailedPrompt = null
            )
        }

        val requestStartMs = System.currentTimeMillis()
        generationJob = viewModelScope.launch {
            val accumulated = StringBuilder()
            try {
                withTimeout(GENERATION_TIMEOUT_MS) {
                    aiClient.sendMessageStream(
                        history = historySnapshot,
                        userPrompt = prompt,
                        languagePreference = _uiState.value.languagePreference,
                        responseStyle = _uiState.value.responseStyle
                    ).collect { chunk ->
                        accumulated.append(chunk)
                        val updatedText = accumulated.toString()
                        _uiState.update { state ->
                            state.copy(
                                activityState = AssistantActivityState.RESPONDING,
                                messages = state.messages.map { msg ->
                                    if (msg.id == assistantPlaceholder.id) {
                                        msg.copy(text = updatedText, isStreaming = true)
                                    } else {
                                        msg
                                    }
                                }
                            )
                        }
                    }
                }

                val finalText = accumulated.toString().trim()
                if (finalText.isEmpty()) {
                    handleGenerationFailure(
                        placeholderId = assistantPlaceholder.id,
                        prompt = prompt,
                        errorMessage = "Gemini returned an empty response. Please try again."
                    )
                } else {
                    val latencyMs = (System.currentTimeMillis() - requestStartMs).coerceAtLeast(1L)
                    _uiState.update { state ->
                        state.copy(
                            activityState = AssistantActivityState.IDLE,
                            connectionState = ConnectionState.Connected(
                                modelName = aiClient.modelName,
                                latencyMs = latencyMs,
                                verifiedAtMs = System.currentTimeMillis()
                            ),
                            messages = state.messages.map { msg ->
                                if (msg.id == assistantPlaceholder.id) {
                                    msg.copy(text = finalText, isStreaming = false)
                                } else {
                                    msg
                                }
                            }
                        )
                    }
                }
            } catch (e: TimeoutCancellationException) {
                safeLogError("AI generation timed out", e)
                handleGenerationFailure(
                    placeholderId = assistantPlaceholder.id,
                    prompt = prompt,
                    errorMessage = "Response timed out after 60 seconds. Check your connection and retry."
                )
            } catch (e: CancellationException) {
                if (userRequestedStop) {
                    val partial = accumulated.toString().trim()
                    _uiState.update { state ->
                        val updatedMessages = if (partial.isNotEmpty()) {
                            state.messages.map { msg ->
                                if (msg.id == assistantPlaceholder.id) {
                                    msg.copy(text = partial, isStreaming = false)
                                } else {
                                    msg
                                }
                            }
                        } else {
                            state.messages.filterNot { it.id == assistantPlaceholder.id }
                        }
                        state.copy(
                            activityState = AssistantActivityState.IDLE,
                            messages = updatedMessages
                        )
                    }
                }
                throw e
            } catch (e: Exception) {
                safeLogError("AI message generation failed", e)
                handleGenerationFailure(
                    placeholderId = assistantPlaceholder.id,
                    prompt = prompt,
                    errorMessage = e.localizedMessage ?: "Failed to generate a response."
                )
            }
        }
    }

    fun sendMessageAndSpeak(promptOverride: String? = null, onResponseReady: (String) -> Unit) {
        val currentState = _uiState.value
        if (currentState.isGenerating) return

        val prompt = (promptOverride ?: currentState.inputText).trim()
        if (prompt.isEmpty()) return

        connectionJob?.cancel()

        val historySnapshot = currentState.messages.filter { !it.isError && !it.isStreaming }
        val userMessage = ChatMessage(sender = MessageSender.USER, text = prompt)
        val assistantPlaceholder = ChatMessage(sender = MessageSender.ASSISTANT, text = "", isStreaming = true)

        userRequestedStop = false
        _uiState.update { state ->
            state.copy(
                inputText = if (promptOverride == null) "" else state.inputText,
                messages = state.messages + userMessage + assistantPlaceholder,
                activityState = AssistantActivityState.THINKING,
                lastErrorMessage = null,
                lastFailedPrompt = null
            )
        }

        generationJob = viewModelScope.launch {
            val accumulated = StringBuilder()
            try {
                withTimeout(GENERATION_TIMEOUT_MS) {
                    aiClient.sendMessageStream(
                        history = historySnapshot,
                        userPrompt = prompt,
                        languagePreference = _uiState.value.languagePreference,
                        responseStyle = _uiState.value.responseStyle
                    ).collect { chunk ->
                        accumulated.append(chunk)
                        val updatedText = accumulated.toString()
                        _uiState.update { state ->
                            state.copy(
                                activityState = AssistantActivityState.RESPONDING,
                                messages = state.messages.map { msg ->
                                    if (msg.id == assistantPlaceholder.id) {
                                        msg.copy(text = updatedText, isStreaming = true)
                                    } else {
                                        msg
                                    }
                                }
                            )
                        }
                    }
                }

                val finalText = accumulated.toString().trim()
                if (finalText.isEmpty()) {
                    handleGenerationFailure(
                        placeholderId = assistantPlaceholder.id,
                        prompt = prompt,
                        errorMessage = "JARVIS received an empty response."
                    )
                } else {
                    _uiState.update { state ->
                        state.copy(
                            activityState = AssistantActivityState.IDLE,
                            messages = state.messages.map { msg ->
                                if (msg.id == assistantPlaceholder.id) {
                                    msg.copy(text = finalText, isStreaming = false)
                                } else {
                                    msg
                                }
                            }
                        )
                    }
                    onResponseReady(finalText)
                }
            } catch (e: Exception) {
                safeLogError("Voice AI message generation failed", e)
                handleGenerationFailure(
                    placeholderId = assistantPlaceholder.id,
                    prompt = prompt,
                    errorMessage = e.localizedMessage ?: "Failed to generate a response."
                )
            }
        }
    }

    private fun safeLogError(message: String, throwable: Throwable) {
        runCatching { Log.e(TAG, message, throwable) }
    }

    private fun safeLogWarn(message: String) {
        runCatching { Log.w(TAG, message) }
    }

    private fun handleGenerationFailure(
        placeholderId: String,
        prompt: String,
        errorMessage: String
    ) {
        _uiState.update { state ->
            state.copy(
                activityState = AssistantActivityState.ERROR,
                connectionState = ConnectionState.ConnectionFailed(
                    reason = errorMessage,
                    checkedAtMs = System.currentTimeMillis()
                ),
                lastErrorMessage = errorMessage,
                lastFailedPrompt = prompt,
                messages = state.messages.filterNot { it.id == placeholderId }
            )
        }
    }

    fun stopGeneration() {
        if (!_uiState.value.isGenerating) return
        userRequestedStop = true
        generationJob?.cancel()
    }

    fun retryLastPrompt() {
        val prompt = _uiState.value.lastFailedPrompt ?: return
        _uiState.update { state ->
            val trimmedMessages = if (
                state.messages.lastOrNull()?.sender == MessageSender.USER &&
                state.messages.lastOrNull()?.text == prompt
            ) {
                state.messages.dropLast(1)
            } else {
                state.messages
            }
            state.copy(
                messages = trimmedMessages,
                lastErrorMessage = null,
                lastFailedPrompt = null,
                activityState = AssistantActivityState.IDLE
            )
        }
        sendMessage(promptOverride = prompt)
    }

    fun dismissError() {
        _uiState.update { state ->
            state.copy(
                lastErrorMessage = null,
                activityState = if (state.activityState == AssistantActivityState.ERROR) {
                    AssistantActivityState.IDLE
                } else {
                    state.activityState
                }
            )
        }
    }

    fun clearConversation() {
        if (_uiState.value.isGenerating) {
            stopGeneration()
        }
        _uiState.update { state ->
            state.copy(
                messages = emptyList(),
                lastErrorMessage = null,
                lastFailedPrompt = null,
                activityState = AssistantActivityState.IDLE
            )
        }
    }

    fun setLanguagePreference(preference: LanguagePreference) {
        _uiState.update { it.copy(languagePreference = preference) }
        viewModelScope.launch {
            settingsRepository.setLanguagePreference(preference)
        }
    }

    fun setResponseStyle(style: ResponseStyle) {
        _uiState.update { it.copy(responseStyle = style) }
        viewModelScope.launch {
            settingsRepository.setResponseStyle(style)
        }
    }

    fun setApiKey(apiKey: String) {
        currentApiKey = apiKey.trim()
        _uiState.update { it.copy(apiKey = currentApiKey) }
        viewModelScope.launch {
            settingsRepository.setApiKey(currentApiKey)
        }
    }

    fun setModelName(modelName: String) {
        currentModelName = modelName.trim()
        _uiState.update { it.copy(modelName = currentModelName) }
        viewModelScope.launch {
            settingsRepository.setModelName(currentModelName)
        }
        verifyConnection()
    }

    fun setGitHubOwner(owner: String) {
        _uiState.update { it.copy(githubOwner = owner) }
        viewModelScope.launch {
            settingsRepository.setGitHubOwner(owner)
        }
    }

    fun setGitHubRepo(repo: String) {
        _uiState.update { it.copy(githubRepo = repo) }
        viewModelScope.launch {
            settingsRepository.setGitHubRepo(repo)
        }
    }

    fun checkForUpdates() {
        val state = _uiState.value
        viewModelScope.launch {
            appUpdateManager.checkForUpdates(state.githubOwner, state.githubRepo)
        }
    }

    fun downloadAndInstallUpdate(downloadUrl: String) {
        viewModelScope.launch {
            appUpdateManager.downloadAndPrepareUpdate(downloadUrl)
        }
    }

    fun installApk(context: Context, file: File) {
        appUpdateManager.installApk(context, file)
    }

    class Factory(
        private val appContext: Context,
        private val settingsRepository: SettingsRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(JarvisViewModel::class.java)) {
                return JarvisViewModel(appContext, settingsRepository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
