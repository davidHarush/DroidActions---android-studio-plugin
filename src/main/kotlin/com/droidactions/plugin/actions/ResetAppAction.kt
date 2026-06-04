package com.droidactions.plugin.actions

import com.droidactions.plugin.adb.AdbExecutor
import com.droidactions.plugin.project.AndroidProjectLocator
import com.droidactions.plugin.ui.Notifications
import com.intellij.icons.AllIcons
import com.intellij.openapi.actionSystem.AnActionEvent

class ResetAppAction : BaseDroidAction(
    text = "Reset App",
    description = "Force stop, clear app data, and relaunch the current app",
    icon = AllIcons.Actions.Restart,
) {
    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        withDevice(project) { device ->
            runSafely(project) {
                val packageName = AndroidProjectLocator.detectPackageName(project)
                AdbExecutor.resetApp(device.serial, packageName)
                Notifications.info(project, "Reset app for $packageName on ${device.serial}.")
            }
        }
    }
}
