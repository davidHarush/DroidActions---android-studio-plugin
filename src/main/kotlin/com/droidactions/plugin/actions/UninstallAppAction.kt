package com.droidactions.plugin.actions

import com.droidactions.plugin.adb.AdbExecutor
import com.droidactions.plugin.project.AndroidProjectLocator
import com.droidactions.plugin.ui.Notifications
import com.intellij.icons.AllIcons
import com.intellij.openapi.actionSystem.AnActionEvent

class UninstallAppAction : BaseDroidAction(
    text = "Uninstall App",
    description = "Uninstall the current app from the selected device",
    icon = AllIcons.Actions.GC,
) {
    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        withDevice(project) { device ->
            runSafely(project) {
                val packageName = AndroidProjectLocator.detectPackageName(project)
                AdbExecutor.uninstall(device.serial, packageName)
                Notifications.info(project, "Uninstalled $packageName from ${device.serial}.")
            }
        }
    }
}
