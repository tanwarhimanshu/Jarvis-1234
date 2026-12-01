package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.ai.ChatMessage
import com.example.ai.DEFAULT_GEMINI_MODEL
import com.example.ai.JarvisAiClient
import com.example.ai.LanguagePreference
import com.example.ai.ResponseStyle
import com.example.ai.VoiceEngine
import com.example.data.JarvisDataRepository
import com.example.data.JarvisUserSettings
import com.example.data.SettingsRepository
import com.example.ui.JarvisApp
import com.example.ui.JarvisViewModel
import com.example.ui.theme.JarvisTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun appNameResourceMatchesJarvisAi() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Jarvis AI", appName)
    }

    @Test
    fun navigationAndChatFlowRenderWithoutCrash() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val fakeClient = object : JarvisAiClient {
            override val modelName: String = DEFAULT_GEMINI_MODEL
            override suspend fun verifyConnection(): Result<Long> = Result.success(42L)
            override fun sendMessageStream(
                history: List<ChatMessage>,
                userPrompt: String,
                languagePreference: LanguagePreference,
                responseStyle: ResponseStyle
            ): Flow<String> = flowOf("नमस्ते! ", "How can I assist you today?")
        }
        val fakeSettings = object : SettingsRepository {
            private val state = MutableStateFlow(JarvisUserSettings())
            override val settingsFlow: Flow<JarvisUserSettings> = state
            override suspend fun setLanguagePreference(preference: LanguagePreference) {
                state.value = state.value.copy(languagePreference = preference)
            }
            override suspend fun setResponseStyle(style: ResponseStyle) {
                state.value = state.value.copy(responseStyle = style)
            }
        }
        val viewModel = JarvisViewModel(
            aiClient = fakeClient,
            settingsRepository = fakeSettings,
            autoVerifyOnInit = true
        )
        val dataRepository = JarvisDataRepository(context)
        val voiceEngine = VoiceEngine(context)

        composeTestRule.setContent {
            JarvisTheme {
                JarvisApp(
                    viewModel = viewModel,
                    dataRepository = dataRepository,
                    voiceEngine = voiceEngine
                )
            }
        }
        composeTestRule.waitForIdle()

        // Home screen renders wordmark and connection status
        composeTestRule.onNodeWithText("JARVIS").assertIsDisplayed()
        composeTestRule.onNodeWithTag("connection_status_pill").assertIsDisplayed()

        // Navigate to Chat screen and send a bilingual message
        composeTestRule.onNodeWithTag("nav_item_chat").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("chat_input_field").performTextInput("Hello JARVIS")
        composeTestRule.onNodeWithTag("chat_send_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Hello JARVIS").assertIsDisplayed()
        composeTestRule.onNodeWithText("नमस्ते! How can I assist you today?").assertIsDisplayed()

        // Navigate to Settings screen and verify diagnostics card is displayed
        composeTestRule.onNodeWithTag("nav_item_settings").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("test_connection_button").assertIsDisplayed()
    }
}
