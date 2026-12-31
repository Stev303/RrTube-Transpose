package com.example.data.firebase.repository


import android.content.Context
import com.example.domain.repository.UpdateInfo
import com.example.domain.repository.UpdateRepository
import com.example.util.Logger
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UpdateRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : UpdateRepository {

    override suspend fun checkForUpdate(): UpdateInfo? = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            connection = URL(LATEST_RELEASE_API).openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 10_000
            connection.readTimeout = 10_000
            connection.setRequestProperty("Accept", "application/vnd.github+json")
            connection.setRequestProperty("User-Agent", "RrTube-Transpose-Android")
            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                throw IllegalStateException("GitHub returned HTTP ${connection.responseCode}")
            }

            val release = connection.inputStream.bufferedReader().use { JSONObject(it.readText()) }
            val latestVersion = release.optString("tag_name")
                .removePrefix("v")
                .removePrefix("V")
            if (latestVersion.isBlank()) return@withContext null

            val currentVersion = getCurrentVersion()
            val releaseUrl = release.optString("html_url", LATEST_RELEASE_PAGE)
                .ifBlank { LATEST_RELEASE_PAGE }
            val assets = release.optJSONArray("assets")
            val apkDownloadUrl = (0 until (assets?.length() ?: 0))
                .mapNotNull { assets?.optJSONObject(it) }
                .firstOrNull { it.optString("name").endsWith(".apk", ignoreCase = true) }
                ?.optString("browser_download_url")
                .orEmpty()

            UpdateInfo(
                currentVersion = currentVersion,
                latestVersion = latestVersion,
                isUpdateAvailable = isVersionLower(currentVersion, latestVersion),
                updateUrl = releaseUrl,
                apkDownloadUrl = apkDownloadUrl,
                releaseNotesEn = release.optString("body")
            )
        } catch (e: Exception) {
            Logger.e("UpdateRepository: Error", e)
            null
        } finally {
            connection?.disconnect()
        }
    }

    private fun getCurrentVersion(): String {
        return try {
            context.packageManager
                .getPackageInfo(context.packageName, 0)
                .versionName
        } catch (e: Exception) {
            "1.0.0"
        }
    }

    private fun isVersionLower(current: String, latest: String): Boolean {
        try {
            val currentParts = current.removePrefix("v").removePrefix("V")
                .split(".").map { it.toIntOrNull() ?: 0 }
            val latestParts = latest.removePrefix("v").removePrefix("V")
                .split(".").map { it.toIntOrNull() ?: 0 }

            for (i in 0 until maxOf(currentParts.size, latestParts.size)) {
                val currentPart = currentParts.getOrNull(i) ?: 0
                val latestPart = latestParts.getOrNull(i) ?: 0

                if (currentPart < latestPart) return true
                if (currentPart > latestPart) return false
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return false
    }
}

private const val LATEST_RELEASE_API =
    "https://api.github.com/repos/Stev303/RrTube-Transpose/releases/latest"
private const val LATEST_RELEASE_PAGE =
    "https://github.com/Stev303/RrTube-Transpose/releases/latest"



