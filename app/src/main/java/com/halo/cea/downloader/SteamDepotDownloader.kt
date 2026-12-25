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
        val prootBinary = File(context.applicationInfo.nativeLibraryDir, "libproot.so")
        val rootfsDir = File(context.filesDir, "rootfs")
        val targetDir = File(context.getExternalFilesDir(null), "MCC/halo1").apply { mkdirs() }

        if (!prootBinary.exists()) {
            onError("Falta libproot.so (ARM64 Android) en app/src/main/jniLibs/arm64-v8a/")
            return@withContext false
        }

        if (!RootfsInstaller.ensureRootfsInstalled(context, onProgress, onError)) {
            return@withContext false
        }

        val depotArgs = listOf(
            "-app", MCC_APP_ID,
            "-depot", HALO1_DEPOT_ID,
            "-username", username,
            "-password", password,
            "-dir", "/game"
        )

        val cmd = PRootRunner.buildCommand(
            context = context,
            rootfsDir = rootfsDir,
            targetDir = targetDir,
            depotArgs = depotArgs
        )

        return@withContext try {
            val libsDir = File(context.cacheDir, "libs").apply { mkdirs() }
            val tallocSrc = File(context.applicationInfo.nativeLibraryDir, "libtalloc.so")
            val tallocDst = File(libsDir, "libtalloc.so.2")
            if (tallocSrc.exists() && !tallocDst.exists()) {
                tallocSrc.copyTo(tallocDst, overwrite = true)
            }

            val prootTmp = File(context.filesDir, "proot-tmp").apply { mkdirs() }
            val pb = ProcessBuilder(cmd).redirectErrorStream(true)
            pb.environment()["LD_LIBRARY_PATH"] =
                "${libsDir.absolutePath}:${context.applicationInfo.nativeLibraryDir}"
            pb.environment()["PROOT_TMP_DIR"] = prootTmp.absolutePath
            pb.environment()["PROOT_NO_SECCOMP"] = "1"
            val process = pb.start()

            val percentRegex = Regex("""(\d{1,3}(?:\.\d{1,2})?)%""")
            val errorLines = mutableListOf<String>()
            process.inputStream.bufferedReader().forEachLine { line ->
                if (line.isNotBlank()) {
                    errorLines.add(line.trim())
                    if (errorLines.size > 4) errorLines.removeAt(0)
                }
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
                onError("Error ($exitCode): ${errorLines.joinToString(" | ").take(220)}")
                false
            }
        } catch (e: Exception) {
            onError("Error al descargar: ${e.message}")
            false
        }
    }
}
