package com.droidactions.plugin.adb

import com.intellij.execution.configurations.GeneralCommandLine
import com.intellij.execution.process.CapturingProcessHandler
import java.io.File
import java.nio.file.Files
import java.nio.file.Path
import java.util.Properties

object AdbLocator {
    fun adbPath(): String = findTool("platform-tools", platformBinaryName("adb"))
        ?: resolveFromPath("adb")
        ?: throw AdbException(
            "Could not find adb. Install Android Platform Tools or define ANDROID_SDK_ROOT/ANDROID_HOME/sdk.dir.",
        )

    fun emulatorPath(): String = findTool("emulator", platformBinaryName("emulator"))
        ?: resolveFromPath("emulator")
        ?: throw AdbException(
            "Could not find emulator. Install the Android Emulator package or define ANDROID_SDK_ROOT/ANDROID_HOME/sdk.dir.",
        )

    private fun findTool(folder: String, binary: String): String? {
        return sdkRoots()
            .map { it.resolve(folder).resolve(binary) }
            .firstOrNull(Files::isRegularFile)
            ?.toString()
    }

    private fun sdkRoots(): Sequence<Path> =
        sequenceOf(
            sdkDirFromLocalProperties(),
            System.getenv("ANDROID_SDK_ROOT")?.let(Path::of),
            System.getenv("ANDROID_HOME")?.let(Path::of),
            macDefaultSdkPath(),
            linuxDefaultSdkPath(),
            windowsDefaultSdkPath(),
        )
            .filterNotNull()
            .distinct()

    private fun sdkDirFromLocalProperties(): Path? {
        val localPropertiesFile = Path.of(System.getProperty("user.dir"), "local.properties")
        if (!Files.isRegularFile(localPropertiesFile)) return null

        return runCatching {
            val properties = Properties()
            Files.newInputStream(localPropertiesFile).use(properties::load)
            properties.getProperty("sdk.dir")
                ?.takeIf(String::isNotBlank)
                ?.let(::normalizePath)
                ?.let(Path::of)
        }.getOrNull()
    }

    private fun normalizePath(path: String): String =
        path.replace("\\:", ":").replace("\\\\", "\\")

    private fun resolveFromPath(binary: String): String? {
        val executable = platformBinaryName(binary)
        val command = if (isWindows()) "where $executable" else "command -v $executable"
        val shell = if (isWindows()) listOf("cmd", "/c", command) else listOf("/bin/zsh", "-lc", command)
        val result = CapturingProcessHandler(GeneralCommandLine(shell)).runProcess(5_000)
        if (result.isTimeout || result.exitCode != 0) return null
        return result.stdout.lineSequence().map(String::trim).firstOrNull(String::isNotBlank)
    }

    private fun platformBinaryName(binary: String): String =
        if (isWindows()) "$binary.exe" else binary

    private fun isWindows(): Boolean =
        System.getProperty("os.name").lowercase().contains("win")

    private fun macDefaultSdkPath(): Path? =
        if (System.getProperty("os.name").lowercase().contains("mac")) {
            Path.of(System.getProperty("user.home"), "Library", "Android", "sdk")
        } else {
            null
        }

    private fun linuxDefaultSdkPath(): Path? =
        if (System.getProperty("os.name").lowercase().contains("linux")) {
            Path.of(System.getProperty("user.home"), "Android", "Sdk")
        } else {
            null
        }

    private fun windowsDefaultSdkPath(): Path? {
        if (!isWindows()) return null
        val localAppData = System.getenv("LOCALAPPDATA") ?: return null
        return Path.of(localAppData, "Android", "Sdk")
    }
}
