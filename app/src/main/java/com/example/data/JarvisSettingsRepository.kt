package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ai.LanguagePreference
import com.example.ai.ResponseStyle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.jarvisDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "jarvis_phase1_settings"
)

data class JarvisUserSettings(
    val languagePreference: LanguagePreference = LanguagePreference.AUTO,
    val responseStyle: ResponseStyle = ResponseStyle.BALANCED,
    val apiKey: String = "",
    val modelName: String = "gemini-2.5-flash",
    val githubOwner: String = "",
    val githubRepo: String = ""
)

interface SettingsRepository {
    val settingsFlow: Flow<JarvisUserSettings>
    suspend fun setLanguagePreference(preference: LanguagePreference)
    suspend fun setResponseStyle(style: ResponseStyle)
    suspend fun setApiKey(apiKey: String)
    suspend fun setModelName(modelName: String)
    suspend fun setGitHubOwner(owner: String)
    suspend fun setGitHubRepo(repo: String)
}

class DataStoreSettingsRepository(
    private val context: Context
) : SettingsRepository {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language_preference")
        val RESPONSE_STYLE = stringPreferencesKey("response_style")
        val API_KEY = stringPreferencesKey("api_key")
        val MODEL_NAME = stringPreferencesKey("model_name")
        val GITHUB_OWNER = stringPreferencesKey("github_owner")
        val GITHUB_REPO = stringPreferencesKey("github_repo")
    }

    override val settingsFlow: Flow<JarvisUserSettings> = context.jarvisDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            val language = prefs[Keys.LANGUAGE]
                ?.let { name -> LanguagePreference.entries.firstOrNull { it.name == name } }
                ?: LanguagePreference.AUTO
            val style = prefs[Keys.RESPONSE_STYLE]
                ?.let { name -> ResponseStyle.entries.firstOrNull { it.name == name } }
                ?: ResponseStyle.BALANCED
            val storedKey = prefs[Keys.API_KEY].orEmpty()
            val modelName = prefs[Keys.MODEL_NAME]?.ifBlank { "gemini-2.5-flash" } ?: "gemini-2.5-flash"
            val githubOwner = prefs[Keys.GITHUB_OWNER]?.ifBlank { "tanwarhimanshu" } ?: "tanwarhimanshu"
            val githubRepo = prefs[Keys.GITHUB_REPO]?.ifBlank { "jarvis-1234" } ?: "jarvis-1234"

            JarvisUserSettings(
                languagePreference = language,
                responseStyle = style,
                apiKey = storedKey,
                modelName = modelName,
                githubOwner = githubOwner,
                githubRepo = githubRepo
            )
        }

    override suspend fun setLanguagePreference(preference: LanguagePreference) {
        context.jarvisDataStore.edit { prefs ->
            prefs[Keys.LANGUAGE] = preference.name
        }
    }

    override suspend fun setResponseStyle(style: ResponseStyle) {
        context.jarvisDataStore.edit { prefs ->
            prefs[Keys.RESPONSE_STYLE] = style.name
        }
    }

    override suspend fun setApiKey(apiKey: String) {
        context.jarvisDataStore.edit { prefs ->
            prefs[Keys.API_KEY] = apiKey.trim()
        }
    }

    override suspend fun setModelName(modelName: String) {
        context.jarvisDataStore.edit { prefs ->
            prefs[Keys.MODEL_NAME] = modelName.trim()
        }
    }

    override suspend fun setGitHubOwner(owner: String) {
        context.jarvisDataStore.edit { prefs ->
            prefs[Keys.GITHUB_OWNER] = owner.trim()
        }
    }

    override suspend fun setGitHubRepo(repo: String) {
        context.jarvisDataStore.edit { prefs ->
            prefs[Keys.GITHUB_REPO] = repo.trim()
        }
    }
}
