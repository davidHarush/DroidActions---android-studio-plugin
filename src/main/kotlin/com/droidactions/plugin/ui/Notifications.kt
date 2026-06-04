package com.droidactions.plugin.ui

import com.intellij.notification.NotificationAction
import com.intellij.notification.NotificationGroupManager
import com.intellij.notification.NotificationType
import com.intellij.openapi.project.Project
import java.awt.Desktop
import java.nio.file.Files
import java.nio.file.Path

object Notifications {
    private const val GROUP_ID = "DroidActions"

    fun info(project: Project?, content: String) {
        notify(project, content, NotificationType.INFORMATION)
    }

    fun error(project: Project?, content: String) {
        notify(project, content, NotificationType.ERROR)
    }

    fun screenshotSaved(project: Project?, fileName: String, folder: Path) {
        val notification = NotificationGroupManager.getInstance()
            .getNotificationGroup(GROUP_ID)
            .createNotification("Screenshot saved to $fileName.", NotificationType.INFORMATION)

        notification.addAction(
            NotificationAction.createSimpleExpiring("Open Folder") {
                Files.createDirectories(folder)
                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().open(folder.toFile())
                }
            },
        )

        notification.notify(project)
    }

    private fun notify(project: Project?, content: String, type: NotificationType) {
        NotificationGroupManager.getInstance()
            .getNotificationGroup(GROUP_ID)
            .createNotification(content, type)
            .notify(project)
    }
}
