package com.example.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

sealed interface UpdateState {
    data object Idle : UpdateState
    data class Checking(val message: String) : UpdateState
    data class UpdateAvailable(val tagName: String, val releaseNotes: String, val downloadUrl: String) : UpdateState
    data object UpToDate : UpdateState
    data class Downloading(val progressPercent: Int) : UpdateState
    data class ReadyToInstall(val apkFile: File) : UpdateState
    data class Error(val message: String) : UpdateState
}

class AppUpdateManager(private val context: Context) {
    private val client = OkHttpClient()
    private val _updateState = MutableStateFlow<UpdateState>(UpdateState.Idle)
    val updateState: StateFlow<UpdateState> = _updateState.asStateFlow()

    suspend fun checkForUpdates(owner: String, repo: String) {
        val cleanOwner = owner.trim().removeSuffix("/")
        val cleanRepo = repo.trim().removeSuffix("/").removePrefix("/")

        if (cleanOwner.isBlank() || cleanRepo.isBlank()) {
            _updateState.value = UpdateState.Error("Please enter a valid GitHub Owner and Repository name.")
            return
        }

        _updateState.value = UpdateState.Checking("Checking GitHub releases for $cleanOwner/$cleanRepo...")

        withContext(Dispatchers.IO) {
            try {
                val url = "https://api.github.com/repos/$cleanOwner/$cleanRepo/releases/latest"
                val request = Request.Builder()
                    .url(url)
                    .header("Accept", "application/vnd.github+json")
                    .build()

                val response = client.newCall(request).execute()
                val bodyStr = response.body?.string().orEmpty()

                if (response.code == 404) {
                    _updateState.value = UpdateState.Error("GitHub repository not found (HTTP 404). Please verify that owner '$cleanOwner' and repo '$cleanRepo' are correct and public.")
                    return@withContext
                }

                if (!response.isSuccessful) {
                    _updateState.value = UpdateState.Error("GitHub API error (HTTP ${response.code}): Check repository name or rate limit.")
                    return@withContext
                }

                val json = JSONObject(bodyStr)
                val tagName = json.optString("tag_name", "v1.0")
                val releaseNotes = json.optString("body", "No release notes provided.")

                val assets = json.optJSONArray("assets") ?: JSONArray()
                var downloadUrl = ""
                for (i in 0 until assets.length()) {
                    val asset = assets.getJSONObject(i)
                    val name = asset.optString("name", "")
                    if (name.endsWith(".apk", ignoreCase = true)) {
                        downloadUrl = asset.optString("browser_download_url", "")
                        break
                    }
                }

                if (downloadUrl.isBlank()) {
                    _updateState.value = UpdateState.Error("Repository '$cleanOwner/$cleanRepo' exists, but no .apk release asset was found in the latest release.")
                    return@withContext
                }

                val remoteClean = tagName.removePrefix("v").trim()
                val currentClean = BuildConfig.VERSION_NAME.removePrefix("v").trim()

                if (remoteClean != currentClean && remoteClean.isNotEmpty()) {
                    _updateState.value = UpdateState.UpdateAvailable(tagName, releaseNotes, downloadUrl)
                } else {
                    _updateState.value = UpdateState.UpToDate
                }
            } catch (e: Exception) {
                _updateState.value = UpdateState.Error("Failed to check updates: ${e.localizedMessage ?: "Network error"}")
            }
        }
    }

    suspend fun downloadAndPrepareUpdate(downloadUrl: String) {
        _updateState.value = UpdateState.Downloading(0)

        withContext(Dispatchers.IO) {
            try {
                val request = Request.Builder().url(downloadUrl).build()
                val response = client.newCall(request).execute()
                val body = response.body ?: throw IOException("Empty response body from download URL")

                if (!response.isSuccessful) {
                    throw IOException("Download failed with HTTP ${response.code}")
                }

                val contentLength = body.contentLength()
                val apkFile = File(context.cacheDir, "update_latest.apk")
                if (apkFile.exists()) apkFile.delete()

                val inputStream = body.byteStream()
                val outputStream = FileOutputStream(apkFile)
                val buffer = ByteArray(8192)
                var bytesDownloaded = 0L
                var read: Int

                while (inputStream.read(buffer).also { read = it } != -1) {
                    outputStream.write(buffer, 0, read)
                    bytesDownloaded += read
                    if (contentLength > 0) {
                        val progress = ((bytesDownloaded * 100) / contentLength).toInt()
                        _updateState.value = UpdateState.Downloading(progress.coerceIn(0, 100))
                    }
                }

                outputStream.flush()
                outputStream.close()
                inputStream.close()

                _updateState.value = UpdateState.ReadyToInstall(apkFile)
            } catch (e: Exception) {
                _updateState.value = UpdateState.Error("Download failed: ${e.localizedMessage ?: "Unknown error"}")
            }
        }
    }

    fun installApk(context: Context, apkFile: File) {
        try {
            val apkUri: Uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(apkUri, "application/vnd.android.package-archive")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            _updateState.value = UpdateState.Error("Installation failed: ${e.localizedMessage ?: "Permission or intent error"}")
        }
    }
}
