package com.droidactions.plugin.androidcli

import com.droidactions.plugin.ui.Notifications
import com.intellij.execution.configurations.GeneralCommandLine
import com.intellij.execution.process.CapturingProcessHandler
import com.intellij.ide.BrowserUtil
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.project.Project
import java.nio.file.Files
import java.nio.file.Path

object AndroidCliSupport {
    const val DOCS_URL: String = "https://developer.android.com/tools/agents/android-cli"
    const val ARCHIVE_URL: String = "https://developer.android.com/tools/agents/android-cli/archive"

    fun isInstalled(): Boolean = resolveExecutablePath() != null

    fun openDocs() {
        BrowserUtil.browse(DOCS_URL)
    }

    fun install(project: Project?, onFinished: () -> Unit = {}) {
        val command = installInvocation()
        if (command == null) {
            Notifications.error(project, "Automatic android-cli installation is supported only on macOS and Linux.")
            return
        }

        Notifications.info(project, "Installing android-cli...")

        ApplicationManager.getApplication().executeOnPooledThread {
            val result = CapturingProcessHandler(
                GeneralCommandLine(command),
            ).runProcess(120_000)

            ApplicationManager.getApplication().invokeLater {
                if (!result.isTimeout && result.exitCode == 0 && isInstalled()) {
                    Notifications.info(project, "android-cli installed successfully.")
                } else {
                    val details = result.stderr.trim().ifBlank { result.stdout.trim() }
                    Notifications.error(
                        project,
                        buildString {
                            append("android-cli installation failed.")
                            if (details.isNotBlank()) {
                                append(" ")
                                append(details.lineSequence().first())
                            }
                            append(" Manual instructions: ")
                            append(ARCHIVE_URL)
                        },
                    )
                }
                onFinished()
            }
        }
    }

    private fun resolveExecutablePath(): String? {
        val result = CapturingProcessHandler(
            GeneralCommandLine("/bin/zsh", "-lc", "command -v android"),
        ).runProcess(5_000)

        if (result.isTimeout || result.exitCode != 0) {
            return null
        }

        return result.stdout.trim().ifBlank { null }
    }

    private fun installCommand(): String? {
        val osName = System.getProperty("os.name").lowercase()
        val osArch = System.getProperty("os.arch").lowercase()
        val useGlobalInstall = needsGlobalInstall()

        return when {
            osName.contains("mac") && (osArch.contains("arm64") || osArch.contains("aarch64")) ->
                if (useGlobalInstall) {
                    "curl -fsSL https://dl.google.com/android/cli/latest/darwin_arm64/install_root.sh | bash"
                } else {
                    "curl -fsSL https://dl.google.com/android/cli/latest/darwin_arm64/install.sh | bash"
                }
            osName.contains("mac") && osArch.contains("x86_64") ->
                if (useGlobalInstall) {
                    "curl -fsSL https://dl.google.com/android/cli/latest/darwin_x86_64/install_root.sh | bash"
                } else {
                    "curl -fsSL https://dl.google.com/android/cli/latest/darwin_x86_64/install.sh | bash"
                }
            osName.contains("linux") ->
                if (useGlobalInstall) {
                    "curl -fsSL https://dl.google.com/android/cli/latest/linux_x86_64/install_root.sh | bash"
                } else {
                    "curl -fsSL https://dl.google.com/android/cli/latest/linux_x86_64/install.sh | bash"
                }
            else -> null
        }
    }

    private fun installInvocation(): List<String>? {
        val osName = System.getProperty("os.name").lowercase()
        val command = installCommand() ?: return null

        return if (osName.contains("mac") && needsGlobalInstall()) {
            listOf(
                "osascript",
                "-e",
                """do shell script "$command" with administrator privileges""",
            )
        } else {
            listOf("/bin/zsh", "-lc", command)
        }
    }

    private fun needsGlobalInstall(): Boolean {
        val localBin = Path.of(System.getProperty("user.home"), ".local", "bin")
        val parentDir = localBin.parent ?: return false

        return when {
            Files.exists(localBin) -> !Files.isWritable(localBin)
            Files.exists(parentDir) -> !Files.isWritable(parentDir)
            else -> false
        }
    }
}
