package com.halo.cea.updater

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

object AppUpdater {
    private const val RELEASES_API =
        "https://api.github.com/repos/TU_USUARIO/Halo-Ce-Anniversary-Android/releases/latest"

    suspend fun checkForUpdate(currentVersion: String): Pair<String, String>? =
        withContext(Dispatchers.IO) {
            val conn = URL(RELEASES_API).openConnection() as HttpURLConnection
            conn.setRequestProperty("Accept", "application/vnd.github+json")
            try {
                if (conn.responseCode != 200) return@withContext null
                val json = JSONObject(conn.inputStream.bufferedReader().use { it.readText() })
                val latestTag = json.optString("tag_name").removePrefix("v")
                val assets = json.optJSONArray("assets") ?: return@withContext null
                if (latestTag.isNotBlank() && latestTag != currentVersion && assets.length() > 0) {
                    val apkUrl = assets.getJSONObject(0).optString("browser_download_url")
                    if (apkUrl.endsWith(".apk")) return@withContext latestTag to apkUrl
                }
                null
            } finally {
                conn.disconnect()
            }
        }

    fun requestInstallPermissionIfNeeded(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            !context.packageManager.canRequestPackageInstalls()
        ) {
            val intent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            return false
        }
        return true
    }

    suspend fun downloadAndInstallApk(context: Context, apkUrl: String) =
        withContext(Dispatchers.IO) {
            val apkFile = File(context.cacheDir, "update.apk")
            URL(apkUrl).openStream().use { input ->
                apkFile.outputStream().use { output -> input.copyTo(output) }
            }
            val uri = FileProvider.getUriForFile(
                context, "${context.packageName}.fileprovider", apkFile
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
}
