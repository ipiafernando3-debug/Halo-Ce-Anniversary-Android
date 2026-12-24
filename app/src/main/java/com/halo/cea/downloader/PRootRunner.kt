package com.halo.cea.downloader

import android.content.Context
import java.io.File

object PRootRunner {
    fun buildCommand(
        context: Context,
        rootfsDir: File,
        targetDir: File,
        depotArgs: List<String>
    ): List<String> {
        val proot = File(context.applicationInfo.nativeLibraryDir, "libproot.so")
        val tmpDir = File(context.cacheDir, "proot-tmp").apply { mkdirs() }

        return listOf(
            proot.absolutePath,
            "-r", rootfsDir.absolutePath,
            "-b", "/dev",
            "-b", "/proc",
            "-b", "/sys",
            "-b", "${targetDir.absolutePath}:/game",
            "-w", "/",
            "/usr/bin/env",
            "PROOT_TMP_DIR=${tmpDir.absolutePath}",
            "/tools/DepotDownloader"
        ) + depotArgs
    }
}
