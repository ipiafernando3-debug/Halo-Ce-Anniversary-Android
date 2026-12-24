package com.halo.cea.downloader

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

object RootfsInstaller {
    private const val ROOTFS_URL =
        "https://cdimage.ubuntu.com/ubuntu-base/releases/22.04/release/ubuntu-base-22.04.5-base-arm64.tar.gz"

    suspend fun ensureRootfsInstalled(
        context: Context,
        onProgress: (Float, String) -> Unit,
        onError: (String) -> Unit
    ): Boolean = withContext(Dispatchers.IO) {
        val rootfsDir = File(context.filesDir, "rootfs")
        val toolsDir = File(rootfsDir, "tools")
        val depotTarget = File(toolsDir, "DepotDownloader")

        if (File(rootfsDir, "lib").exists() && depotTarget.exists()) {
            return@withContext true
        }

        rootfsDir.mkdirs()
        toolsDir.mkdirs()

        val tarFile = File(context.cacheDir, "ubuntu-base-arm64.tar.gz")
        try {
            onProgress(0.05f, "Descargando entorno Linux ARM64...")
            val conn = URL(ROOTFS_URL).openConnection() as HttpURLConnection
            conn.connectTimeout = 15000
            conn.readTimeout = 30000
            if (conn.responseCode != 200) {
                onError("No se pudo descargar el rootfs (HTTP ${conn.responseCode})")
                return@withContext false
            }

            val totalBytes = conn.contentLengthLong.coerceAtLeast(1L)
            var downloadedBytes = 0L

            conn.inputStream.use { input ->
                tarFile.outputStream().use { output ->
                    val buffer = ByteArray(16 * 1024)
                    var read: Int
                    while (input.read(buffer).also { read = it } != -1) {
                        output.write(buffer, 0, read)
                        downloadedBytes += read
                        val pct = (downloadedBytes.toFloat() / totalBytes).coerceIn(0f, 1f)
                        onProgress(pct * 0.7f, "Descargando rootfs: ${(pct * 100).toInt()}%")
                    }
                }
            }
            conn.disconnect()

            onProgress(0.75f, "Extrayendo entorno Linux...")
            val process = ProcessBuilder(
                "tar",
                "-xzf", tarFile.absolutePath,
                "-C", rootfsDir.absolutePath,
                "--no-same-owner",
                "--no-same-permissions",
                "--exclude=dev/*"
            ).redirectErrorStream(true).start()

            val lastLine = process.inputStream.bufferedReader().readLines().lastOrNull() ?: ""
            val extractExit = process.waitFor()
            tarFile.delete()

            if (extractExit != 0 && !File(rootfsDir, "lib").exists()) {
                onError("Error al extraer rootfs ($extractExit): ${lastLine.take(60)}")
                return@withContext false
            }

            onProgress(0.95f, "Preparando DepotDownloader...")
            val srcDepot = File(context.applicationInfo.nativeLibraryDir, "libDepotDownloader.so")
            if (!srcDepot.exists()) {
                onError("Falta libDepotDownloader.so en nativeLibraryDir")
                return@withContext false
            }
            srcDepot.copyTo(depotTarget, overwrite = true)
            depotTarget.setExecutable(true)

            onProgress(1f, "Entorno Linux listo")
            true
        } catch (e: Exception) {
            onError("Error preparando rootfs: ${e.message}")
            false
        }
    }
}
