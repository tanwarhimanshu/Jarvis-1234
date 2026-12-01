package com.example

import com.example.ai.AssistantActivityState
import com.example.ai.ChatMessage
import com.example.ai.ConnectionState
import com.example.ai.DEFAULT_GEMINI_MODEL
import com.example.ai.JarvisAiClient
import com.example.ai.LanguagePreference
import com.example.ai.MessageSender
import com.example.ai.ResponseStyle
import com.example.data.JarvisUserSettings
import com.example.data.SettingsRepository
import com.example.ui.JarvisViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class JarvisViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private class FakeSettingsRepository : SettingsRepository {
        val state = MutableStateFlow(JarvisUserSettings())
        override val settingsFlow: Flow<JarvisUserSettings> = state
        override suspend fun setLanguagePreference(preference: LanguagePreference) {
            state.value = state.value.copy(languagePreference = preference)
        }
        override suspend fun setResponseStyle(style: ResponseStyle) {
            state.value = state.value.copy(responseStyle = style)
        }
    }

    private class FakeAiClient : JarvisAiClient {
        override val modelName: String = DEFAULT_GEMINI_MODEL
        var verificationResult: Result<Long> = Result.success(120L)
        var shouldFailStream: Boolean = false
        var streamErrorMessage: String = "No internet connection."
        var streamChunks: List<String> = listOf("Hello ", "from Gemini.")
        var chunkDelayMs: Long = 0L
        var lastLanguageUsed: LanguagePreference? = null
        var lastStyleUsed: ResponseStyle? = null
        var lastHistorySize: Int = -1

        override suspend fun verifyConnection(): Result<Long> = verificationResult

        override fun sendMessageStream(
            history: List<ChatMessage>,
            userPrompt: String,
            languagePreference: LanguagePreference,
            responseStyle: ResponseStyle
        ): Flow<String> = flow {
            lastLanguageUsed = languagePreference
            lastStyleUsed = responseStyle
            lastHistorySize = history.size
            if (shouldFailStream) {
                throw IllegalStateException(streamErrorMessage)
            }
            for (chunk in streamChunks) {
                if (chunkDelayMs > 0L) delay(chunkDelayMs)
                emit(chunk)
            }
        }
    }

    @Test
    fun verifyConnection_reportsConnectedOnlyAfterRealSuccess() = runTest {
        val client = FakeAiClient().apply {
            verificationResult = Result.success(88L)
        }
        val vm = JarvisViewModel(client, FakeSettingsRepository(), autoVerifyOnInit = true)
        assertTrue(vm.uiState.value.connectionState is ConnectionState.Connecting)

        advanceUntilIdle()
        val state = vm.uiState.value.connectionState
        assertTrue(state is ConnectionState.Connected)
        assertEquals(88L, (state as ConnectionState.Connected).latencyMs)
        assertEquals(DEFAULT_GEMINI_MODEL, state.modelName)
    }

    @Test
    fun verifyConnection_reportsConnectionFailedWhenBackendUnavailable() = runTest {
        val client = FakeAiClient().apply {
            verificationResult = Result.failure(IllegalStateException("Network offline"))
        }
        val vm = JarvisViewModel(client, FakeSettingsRepository(), autoVerifyOnInit = true)
        advanceUntilIdle()

        val state = vm.uiState.value.connectionState
        assertTrue(state is ConnectionState.ConnectionFailed)
        assertEquals("Network offline", (state as ConnectionState.ConnectionFailed).reason)
    }

    @Test
    fun sendMessage_streamsChunksAndPreservesMultiTurnHistory() = runTest {
        val client = FakeAiClient().apply {
            streamChunks = listOf("2 + 2 = ", "4.")
        }
        val settings = FakeSettingsRepository()
        val vm = JarvisViewModel(client, settings, autoVerifyOnInit = false)

        vm.updateInputText("What is 2 + 2?")
        vm.sendMessage()
        advanceUntilIdle()

        val firstTurn = vm.uiState.value
        assertEquals("", firstTurn.inputText)
        assertEquals(AssistantActivityState.IDLE, firstTurn.activityState)
        assertEquals(2, firstTurn.messages.size)
        assertEquals(MessageSender.USER, firstTurn.messages[0].sender)
        assertEquals("What is 2 + 2?", firstTurn.messages[0].text)
        assertEquals(MessageSender.ASSISTANT, firstTurn.messages[1].sender)
        assertEquals("2 + 2 = 4.", firstTurn.messages[1].text)
        assertEquals(0, client.lastHistorySize)

        // Second turn in Hindi should carry previous 2 messages in history
        vm.setLanguagePreference(LanguagePreference.HINDI)
        client.streamChunks = listOf("बिल्कुल, ", "आगे बताइए।")
        vm.sendMessage(promptOverride = "हिन्दी में जवाब दो")
        advanceUntilIdle()

        assertEquals(LanguagePreference.HINDI, client.lastLanguageUsed)
        assertEquals(2, client.lastHistorySize)
        assertEquals(4, vm.uiState.value.messages.size)
        assertEquals("बिल्कुल, आगे बताइए।", vm.uiState.value.messages.last().text)
    }

    @Test
    fun sendMessage_surfacesRealErrorAndRetriesWithoutDuplicatingPrompt() = runTest {
        val client = FakeAiClient().apply {
            shouldFailStream = true
            streamErrorMessage = "No internet connection."
        }
        val vm = JarvisViewModel(client, FakeSettingsRepository(), autoVerifyOnInit = false)

        vm.sendMessage(promptOverride = "Explain gravity")
        advanceUntilIdle()

        val failedState = vm.uiState.value
        assertEquals(AssistantActivityState.ERROR, failedState.activityState)
        assertEquals("No internet connection.", failedState.lastErrorMessage)
        assertEquals("Explain gravity", failedState.lastFailedPrompt)
        assertTrue(failedState.connectionState is ConnectionState.ConnectionFailed)
        assertEquals(1, failedState.messages.size)

        // Now network recovers and user taps Retry
        client.shouldFailStream = false
        client.streamChunks = listOf("Gravity pulls masses together.")
        vm.retryLastPrompt()
        advanceUntilIdle()

        val recovered = vm.uiState.value
        assertEquals(AssistantActivityState.IDLE, recovered.activityState)
        assertNull(recovered.lastErrorMessage)
        assertTrue(recovered.connectionState is ConnectionState.Connected)
        assertEquals(2, recovered.messages.size)
        assertEquals("Explain gravity", recovered.messages[0].text)
        assertEquals("Gravity pulls masses together.", recovered.messages[1].text)
    }

    @Test
    fun stopGeneration_cancelsActiveStreamAndKeepsPartialOutput() = runTest {
        val client = FakeAiClient().apply {
            streamChunks = listOf("Part one. ", "Part two.")
            chunkDelayMs = 500L
        }
        val vm = JarvisViewModel(client, FakeSettingsRepository(), autoVerifyOnInit = false)

        vm.sendMessage(promptOverride = "Write a long answer")
        advanceTimeBy(600L)
        vm.stopGeneration()
        advanceUntilIdle()

        val state = vm.uiState.value
        assertEquals(AssistantActivityState.IDLE, state.activityState)
        assertEquals(2, state.messages.size)
        assertEquals("Part one.", state.messages[1].text)
        assertEquals(false, state.messages[1].isStreaming)
    }

    @Test
    fun settingsPersistLanguageAndResponseStyle() = runTest {
        val settings = FakeSettingsRepository()
        val vm = JarvisViewModel(FakeAiClient(), settings, autoVerifyOnInit = false)

        vm.setLanguagePreference(LanguagePreference.HINGLISH)
        vm.setResponseStyle(ResponseStyle.CONCISE)
        advanceUntilIdle()

        assertEquals(LanguagePreference.HINGLISH, settings.state.value.languagePreference)
        assertEquals(ResponseStyle.CONCISE, settings.state.value.responseStyle)
        assertEquals(LanguagePreference.HINGLISH, vm.uiState.value.languagePreference)
        assertEquals(ResponseStyle.CONCISE, vm.uiState.value.responseStyle)
    }
}
