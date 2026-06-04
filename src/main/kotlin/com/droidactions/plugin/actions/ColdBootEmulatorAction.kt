package com.droidactions.plugin.actions

import com.droidactions.plugin.adb.AdbException
import com.droidactions.plugin.adb.AdbExecutor
import com.droidactions.plugin.ui.Notifications
import com.intellij.icons.AllIcons
import com.intellij.openapi.actionSystem.AnActionEvent

class ColdBootEmulatorAction : BaseDroidAction(
    text = "Cold Boot Emulator",
    description = "Restart the selected emulator without restoring a snapshot",
    icon = AllIcons.Actions.Execute,
) {
    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        withDevice(project) { device ->
            runSafely(project) {
                if (!device.isEmulator) {
                    throw AdbException("Cold Boot is available only for emulator devices.")
                }
                AdbExecutor.coldBoot(device.serial)
                Notifications.info(project, "Cold boot started for ${device.serial}.")
            }
        }
    }
}
