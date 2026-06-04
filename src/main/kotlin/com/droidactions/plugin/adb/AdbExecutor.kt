package com.droidactions.plugin.adb

import com.intellij.execution.configurations.GeneralCommandLine
import com.intellij.execution.process.CapturingProcessHandler
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.createDirectories

object AdbExecutor {
    fun listDevices(): List<ConnectedDevice> {
        val output = run(listOf(AdbLocator.adbPath(), "devices", "-l"))
        return output.lineSequence()
            .drop(1)
            .map(String::trim)
            .filter(String::isNotBlank)
            .mapNotNull(::parseDeviceLine)
            .filter { it.state == "device" }
            .toList()
    }

    fun captureScreenshot(serial: String, outputFile: Path) {
        outputFile.parent?.createDirectories()
        val commandLine = GeneralCommandLine(
            AdbLocator.adbPath(),
            "-s",
            serial,
            "exec-out",
            "screencap",
            "-p",
        ).withCharset(StandardCharsets.ISO_8859_1)
        val process = commandLine.createProcess()
        val bytes = process.inputStream.readBytes()
        val stderr = process.errorStream.bufferedReader().readText()
        val exitCode = process.waitFor()
        if (exitCode != 0) {
            throw AdbException(stderr.ifBlank { "Failed to capture screenshot." })
        }
        Files.write(outputFile, bytes)
    }

    fun uninstall(serial: String, packageName: String) {
        val output = run(listOf(AdbLocator.adbPath(), "-s", serial, "uninstall", packageName))
        ensureSuccess(output, "Uninstall failed for $packageName.")
    }

    fun resetApp(serial: String, packageName: String) {
        run(listOf(AdbLocator.adbPath(), "-s", serial, "shell", "am", "force-stop", packageName))
        val clearOutput = run(listOf(AdbLocator.adbPath(), "-s", serial, "shell", "pm", "clear", packageName))
        ensureSuccess(clearOutput, "App data reset failed for $packageName.")
        run(listOf(AdbLocator.adbPath(), "-s", serial, "shell", "monkey", "-p", packageName, "1"))
    }

    fun coldBoot(serial: String) {
        val avdName = resolveAvdName(serial)
        run(listOf(AdbLocator.adbPath(), "-s", serial, "emu", "kill"))
        GeneralCommandLine(
            AdbLocator.emulatorPath(),
            "-avd",
            avdName,
            "-no-snapshot-load",
        ).createProcess()
    }

    private fun resolveAvdName(serial: String): String {
        val output = run(listOf(AdbLocator.adbPath(), "-s", serial, "emu", "avd", "name"))
        return output.lineSequence()
            .map(String::trim)
            .firstOrNull { it.isNotBlank() && !it.startsWith("OK") }
            ?: throw AdbException("Could not resolve AVD name for emulator $serial.")
    }

    private fun ensureSuccess(output: String, fallbackMessage: String) {
        if (output.contains("Failure", ignoreCase = true) || output.contains("Exception", ignoreCase = true)) {
            throw AdbException(output.trim().ifBlank { fallbackMessage })
        }
    }

    private fun run(command: List<String>): String {
        val result = CapturingProcessHandler(GeneralCommandLine(command)).runProcess(60_000)
        if (result.isTimeout) {
            throw AdbException("Command timed out: ${command.joinToString(" ")}")
        }
        if (result.exitCode != 0) {
            throw AdbException(
                result.stderr.trim().ifBlank {
                    result.stdout.trim().ifBlank { "Command failed: ${command.joinToString(" ")}" }
                },
            )
        }
        return result.stdout
    }

    private fun parseDeviceLine(line: String): ConnectedDevice? {
        val tokens = line.split(Regex("\\s+"))
        if (tokens.size < 2) return null
        val serial = tokens[0]
        val state = tokens[1]
        val model = tokens.firstOrNull { it.startsWith("model:") }?.substringAfter("model:")?.replace('_', ' ')
        return ConnectedDevice(
            serial = serial,
            state = state,
            model = model,
            isEmulator = serial.startsWith("emulator-"),
        )
    }
}
