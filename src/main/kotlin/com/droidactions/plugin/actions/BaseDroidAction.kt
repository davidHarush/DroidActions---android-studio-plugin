package com.droidactions.plugin.actions

import com.android.tools.idea.execution.common.AndroidExecutionTarget
import com.droidactions.plugin.adb.AdbException
import com.droidactions.plugin.adb.AdbExecutor
import com.droidactions.plugin.adb.ConnectedDevice
import com.intellij.execution.ExecutionTargetManager
import com.droidactions.plugin.ui.Notifications
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.Presentation
import com.intellij.openapi.util.IconLoader
import com.intellij.openapi.project.DumbAwareAction
import com.intellij.openapi.project.Project
import javax.swing.Icon

abstract class BaseDroidAction(
    text: String,
    description: String,
    icon: Icon,
) : DumbAwareAction(text, description, icon) {
    override fun update(e: AnActionEvent) {
        e.presentation.isEnabledAndVisible = e.project != null
        customize(e.presentation)
    }

    protected open fun customize(presentation: Presentation) = Unit

    protected fun withDevice(project: Project, onDevice: (ConnectedDevice) -> Unit) {
        try {
            val devices = AdbExecutor.listDevices()
            when {
                devices.isEmpty() -> Notifications.error(project, "No connected Android devices found.")
                else -> resolveSelectedDevice(project, devices)?.let(onDevice)
            }
        } catch (t: Throwable) {
            Notifications.error(project, t.message ?: "ADB action failed.")
        }
    }

    protected inline fun runSafely(project: Project, block: () -> Unit) {
        try {
            block()
        } catch (e: AdbException) {
            Notifications.error(project, e.message ?: "ADB action failed.")
        } catch (t: Throwable) {
            Notifications.error(project, t.message ?: "Unexpected error.")
        }
    }

    private fun resolveSelectedDevice(
        project: Project,
        connectedDevices: List<ConnectedDevice>,
    ): ConnectedDevice? {
        val selectedDevices = (ExecutionTargetManager.getActiveTarget(project) as? AndroidExecutionTarget)
            ?.getRunningDevices()
            ?.map { runningDevice ->
                connectedDevices.firstOrNull { it.serial == runningDevice.serialNumber }
                    ?: ConnectedDevice(
                        serial = runningDevice.serialNumber,
                        state = "device",
                        model = null,
                        isEmulator = runningDevice.isEmulator,
                    )
            }
            ?.distinctBy(ConnectedDevice::serial)
            .orEmpty()

        return when {
            selectedDevices.size == 1 -> selectedDevices.first()
            connectedDevices.size == 1 -> connectedDevices.first()
            selectedDevices.size > 1 -> {
                Notifications.error(
                    project,
                    "Select a single device in the Android Studio device selector and try again.",
                )
                null
            }
            else -> {
                Notifications.error(
                    project,
                    "No active Android Studio device was resolved. Select a device from the run target and try again.",
                )
                null
            }
        }
    }
}
