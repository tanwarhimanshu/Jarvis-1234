package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai.VoiceEngine
import com.example.ai.configureAppCheck
import com.example.data.DataStoreSettingsRepository
import com.example.data.JarvisDataRepository
import com.example.ui.JarvisApp
import com.example.ui.JarvisViewModel
import com.example.ui.theme.JarvisTheme

class MainActivity : ComponentActivity() {
    private var voiceEngine: VoiceEngine? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        configureAppCheck(this, intent)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        val settingsRepository = DataStoreSettingsRepository(applicationContext)
        val dataRepository = JarvisDataRepository(applicationContext)
        val engine = VoiceEngine(applicationContext)
        voiceEngine = engine

        setContent {
            JarvisTheme {
                val jarvisViewModel: JarvisViewModel = viewModel(
                    factory = JarvisViewModel.Factory(
                        appContext = applicationContext,
                        settingsRepository = settingsRepository
                    )
                )

                JarvisApp(
                    viewModel = jarvisViewModel,
                    dataRepository = dataRepository,
                    voiceEngine = engine
                )
            }
        }
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        configureAppCheck(this, intent)
    }

    override fun onDestroy() {
        super.onDestroy()
        voiceEngine?.shutdown()
    }
}
