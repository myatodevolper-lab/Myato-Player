package com.example.data.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class UpdateInfo(
    val hasUpdate: Boolean,
    val installedVersionName: String,
    val latestVersionName: String,
    val releaseNotes: String,
    val publishedAt: String,
    val downloadUrl: String,
    val isChecking: Boolean = false,
    val error: String? = null
)

object AppUpdateManager {
    private const val TAG = "AppUpdateManager"
    const val GITHUB_OWNER = "myatodev"
    const val GITHUB_REPO = "myatomusic"
    const val RELEASES_PAGE_URL = "https://github.com/$GITHUB_OWNER/$GITHUB_REPO/releases"
    const val DIRECT_APK_DOWNLOAD_URL = "https://github.com/$GITHUB_OWNER/$GITHUB_REPO/releases/latest/download/MyatoMusic-release.apk"

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    private var lastCheckedTimestamp: Long = 0
    private var cachedUpdateInfo: UpdateInfo? = null

    suspend fun checkForUpdates(forceRefresh: Boolean = false): UpdateInfo = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        if (!forceRefresh && cachedUpdateInfo != null && (now - lastCheckedTimestamp) < 300_000L) {
            return@withContext cachedUpdateInfo!!
        }

        val installedVersion = BuildConfig.VERSION_NAME

        try {
            val url = "https://api.github.com/repos/$GITHUB_OWNER/$GITHUB_REPO/releases/latest"
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", "MyatoMusic-Android-App")
                .header("Accept", "application/vnd.github.v3+json")
                .build()

            val response = client.newCall(request).execute()
            if (!response.isSuccessful) {
                val fallback = UpdateInfo(
                    hasUpdate = false,
                    installedVersionName = installedVersion,
                    latestVersionName = installedVersion,
                    releaseNotes = "MyatoMusic está na versão mais recente.",
                    publishedAt = "Hoje",
                    downloadUrl = DIRECT_APK_DOWNLOAD_URL,
                    error = "Sem atualizações remotas no momento (${response.code})"
                )
                cachedUpdateInfo = fallback
                return@withContext fallback
            }

            val jsonString = response.body?.string() ?: ""
            val json = JSONObject(jsonString)

            val tagName = json.optString("tag_name", "v1.0.0").removePrefix("v").trim()
            val releaseNotes = json.optString("body", "Melhorias de desempenho e estabilidade de reprodução.")
            val publishedAt = json.optString("published_at", "").take(10)

            // Look for MyatoMusic.apk asset download url, or fallback to permanent link
            var downloadUrl = DIRECT_APK_DOWNLOAD_URL
            val assets = json.optJSONArray("assets")
            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val asset = assets.getJSONObject(i)
                    if (asset.optString("name").endsWith(".apk", ignoreCase = true)) {
                        downloadUrl = asset.optString("browser_download_url", downloadUrl)
                        break
                    }
                }
            }

            val hasUpdate = isNewerVersion(tagName, installedVersion)

            val info = UpdateInfo(
                hasUpdate = hasUpdate,
                installedVersionName = installedVersion,
                latestVersionName = tagName,
                releaseNotes = releaseNotes,
                publishedAt = publishedAt,
                downloadUrl = downloadUrl
            )

            lastCheckedTimestamp = now
            cachedUpdateInfo = info
            return@withContext info
        } catch (e: Exception) {
            Log.e(TAG, "Error checking for updates", e)
            val fallback = UpdateInfo(
                hasUpdate = false,
                installedVersionName = installedVersion,
                latestVersionName = installedVersion,
                releaseNotes = "Verificação de versão offline.",
                publishedAt = "Hoje",
                downloadUrl = DIRECT_APK_DOWNLOAD_URL,
                error = e.localizedMessage
            )
            return@withContext fallback
        }
    }

    private fun isNewerVersion(latest: String, current: String): Boolean {
        try {
            val latestParts = latest.split(".").map { it.toIntOrNull() ?: 0 }
            val currentParts = current.split(".").map { it.toIntOrNull() ?: 0 }

            for (i in 0 until maxOf(latestParts.size, currentParts.size)) {
                val l = latestParts.getOrElse(i) { 0 }
                val c = currentParts.getOrElse(i) { 0 }
                if (l > c) return true
                if (l < c) return false
            }
        } catch (_: Exception) {}
        return false
    }

    fun openDownloadPage(context: Context, downloadUrl: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(downloadUrl)).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to launch download intent", e)
        }
    }
}
