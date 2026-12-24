package com.halo.cea.downloader

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

object SteamDepotDownloader {
    private const val MCC_APP_ID = "976730"
    // Depot ID de Halo CE Anniversary (Halo 1) dentro de Halo: MCC en Steam
    private const val HALO1_DEPOT_ID = "1064220"

    suspend fun downloadHaloCEAnniversary(
        context: Context,
        username: String,
        password: String,
        onProgress: (Float, String) -> Unit,
        onError: (String) -> Unit
    ): Boolean = withContext(Dispatchers.IO) {
        val toolsDir = File(context.filesDir, "tools").apply { mkdirs() }
        val binary = File(toolsDir, "DepotDownloader")
        val targetDir = File(context.getExternalFilesDir(null), "MCC/halo1")
        targetDir.mkdirs()

        // Extrae el binario ARM64 desde assets/tools/ la primera vez
        if (!binary.exists()) {
            try {
                context.assets.open("tools/DepotDownloader").use { input ->
                    binary.outputStream().use { output -> input.copyTo(output) }
                }
                binary.setExecutable(true)
            } catch (e: Exception) {
                onError("No se encontró DepotDownloader dentro del APK: ${e.message}")
                return@withContext false
            }
        }

        if (!binary.canExecute()) {
            onError("Android bloqueó la ejecución de DepotDownloader en files/tools")
            return@withContext false
        }

        val cmd = listOf(
            binary.absolutePath,
            "-app", MCC_APP_ID,
            "-depot", HALO1_DEPOT_ID,
            "-username", username,
            "-password", password,
            "-dir", targetDir.absolutePath
        )

        return@withContext try {
            val process = ProcessBuilder(cmd)
                .redirectErrorStream(true)
                .start()

            val percentRegex = Regex("""(\d{1,3}(?:\.\d{1,2})?)%""")
            process.inputStream.bufferedReader().forEachLine { line ->
                val match = percentRegex.find(line)
                if (match != null) {
                    val pct = (match.groupValues[1].toFloatOrNull() ?: 0f) / 100f
                    onProgress(pct.coerceIn(0f, 1f), "Descargando Halo CE: ${match.groupValues[1]}%")
                } else if (line.isNotBlank()) {
                    onProgress(0f, line.take(60))
                }
            }

            val exitCode = process.waitFor()
            if (exitCode == 0) {
                onProgress(1f, "Descarga completada")
                true
            } else {
                onError("DepotDownloader terminó con código $exitCode")
                false
            }
        } catch (e: Exception) {
            onError("Error al descargar: ${e.message}")
            false
        }
    }
}
