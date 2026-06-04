package com.droidactions.plugin.actions

import com.droidactions.plugin.adb.AdbExecutor
import com.droidactions.plugin.settings.DroidActionsSettings
import com.droidactions.plugin.ui.Notifications
import com.intellij.icons.AllIcons
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.application.ApplicationManager
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlin.io.path.name

class CaptureScreenshotAction : BaseDroidAction(
    text = "Capture Screenshot",
    description = "Capture a screenshot from the selected device",
    icon = AllIcons.Actions.MenuSaveall,
) {
    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        withDevice(project) { device ->
            runSafely(project) {
                val settings = ApplicationManager.getApplication().getService(DroidActionsSettings::class.java)
                val fileName = "screenshot_${timestamp()}.png"
                val outputFile = settings.screenshotFolder().resolve(fileName)
                AdbExecutor.captureScreenshot(device.serial, outputFile)
                Notifications.screenshotSaved(project, outputFile.name, outputFile.parent)
            }
        }
    }

    private fun timestamp(): String =
        LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"))
}
