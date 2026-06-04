package com.droidactions.plugin.toolwindow

import com.droidactions.plugin.androidcli.AndroidCliSupport
import com.droidactions.plugin.settings.DroidActionsSettings
import com.droidactions.plugin.ui.Notifications
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.fileChooser.FileChooser
import com.intellij.openapi.fileChooser.FileChooserDescriptorFactory
import com.intellij.openapi.project.Project
import com.intellij.openapi.util.IconLoader
import com.intellij.openapi.vfs.LocalFileSystem
import com.intellij.ui.JBColor
import com.intellij.ui.components.JBPanel
import com.intellij.ui.components.JBLabel
import com.intellij.ui.components.JBTextArea
import com.intellij.util.ui.JBFont
import com.intellij.util.ui.JBUI
import java.awt.BorderLayout
import java.awt.Component
import java.awt.FlowLayout
import java.awt.Desktop
import java.nio.file.Files
import javax.swing.Box
import javax.swing.BoxLayout
import javax.swing.JButton
import javax.swing.JComponent
import javax.swing.JEditorPane
import javax.swing.JPanel
import javax.swing.event.HyperlinkEvent

class DroidActionsToolWindowPanel(private val project: Project) : JPanel(BorderLayout()) {
    companion object {
        private const val PLUGIN_NAME = "Discount Plugin"
    }

    private val settings = ApplicationManager.getApplication().getService(DroidActionsSettings::class.java)
    private val screenshotFolderText = pathTextArea()
    private val changeFolderButton = JButton("Change")
    private val openFolderButton = JButton("Open Folder")
    private val androidCliStatusValue = JBLabel()
    private val installAndroidCliButton = JButton("Install")

    init {
        val pluginIcon = IconLoader.getIcon("/META-INF/pluginIcon.svg", javaClass)
        changeFolderButton.addActionListener { chooseScreenshotFolder() }

        openFolderButton.addActionListener {
            val folder = settings.screenshotFolder()
            Files.createDirectories(folder)
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(folder.toFile())
            }
        }

        installAndroidCliButton.addActionListener { AndroidCliSupport.install(project) { syncUi() } }

        val titleLabel = JBLabel(PLUGIN_NAME, pluginIcon, JBLabel.LEADING).apply {
            font = JBFont.h1().asBold()
            iconTextGap = JBUI.scale(10)
        }

        val helperLabel = JBLabel("Quick ADB actions and screenshot preferences in one place.").apply {
            foreground = JBColor.GRAY
            font = JBFont.medium()
        }

        val headerPanel = sectionPanel().apply {
            layout = BorderLayout(0, JBUI.scale(6))
            add(titleLabel, BorderLayout.NORTH)
            add(helperLabel, BorderLayout.CENTER)
        }

        val pathLabel = JBLabel("Save location").apply {
            font = JBFont.label().asBold()
        }

        val pathDescription = JBLabel("Read-only path. Use Change to pick a different screenshot folder.").apply {
            foreground = JBColor.GRAY
            font = JBFont.small()
        }

        val fieldPanel = JPanel(BorderLayout(0, JBUI.scale(8))).apply {
            isOpaque = false
            add(pathDescription, BorderLayout.NORTH)
            add(pathValuePanel(screenshotFolderText), BorderLayout.CENTER)
        }

        val actionsPanel = JPanel(FlowLayout(FlowLayout.LEFT, JBUI.scale(8), 0)).apply {
            isOpaque = false
            add(changeFolderButton)
            add(openFolderButton)
        }

        val androidCliLabel = JBLabel("android-cli").apply {
            font = JBFont.label().asBold()
        }

        val androidCliStatusPanel = JPanel(FlowLayout(FlowLayout.LEFT, JBUI.scale(8), 0)).apply {
            isOpaque = false
            add(JBLabel("Status:").apply { font = JBFont.medium().asBold() })
            add(androidCliStatusValue)
            add(installAndroidCliButton)
        }

        val androidCliHelp = createDocsLink()

        val folderSection = sectionPanel().apply {
            add(
                JPanel().apply {
                    isOpaque = false
                    layout = BoxLayout(this, BoxLayout.Y_AXIS)
                    alignmentX = Component.LEFT_ALIGNMENT
                    add(
                        JPanel(BorderLayout(0, JBUI.scale(8))).apply {
                            isOpaque = false
                            alignmentX = Component.LEFT_ALIGNMENT
                            add(wrap(pathLabel), BorderLayout.NORTH)
                            add(fieldPanel, BorderLayout.CENTER)
                            add(actionsPanel, BorderLayout.SOUTH)
                            maximumSize = preferredSize
                        },
                    )
                    add(Box.createVerticalStrut(JBUI.scale(12)))
                    add(sectionDivider())
                    add(Box.createVerticalStrut(JBUI.scale(12)))
                    add(
                        JPanel(BorderLayout(0, JBUI.scale(8))).apply {
                            isOpaque = false
                            alignmentX = Component.LEFT_ALIGNMENT
                            add(wrap(androidCliLabel), BorderLayout.NORTH)
                            add(androidCliStatusPanel, BorderLayout.CENTER)
                            add(androidCliHelp, BorderLayout.SOUTH)
                            maximumSize = preferredSize
                        },
                    )
                },
                BorderLayout.NORTH,
            )
        }

        val footerPanel = JPanel(FlowLayout(FlowLayout.LEFT, 0, 0)).apply {
            isOpaque = false
            add(
                JBLabel("Creator: David Harush").apply {
                    foreground = JBColor.GRAY
                    font = JBFont.h3()
                },
            )
        }

        add(
            JPanel().apply {
                layout = BorderLayout(0, JBUI.scale(12))
                border = JBUI.Borders.empty(14)
                isOpaque = false
                add(headerPanel, BorderLayout.NORTH)
                add(folderSection, BorderLayout.CENTER)
                add(footerPanel, BorderLayout.SOUTH)
            },
            BorderLayout.CENTER,
        )

        syncUi()
    }

    private fun sectionPanel(): JBPanel<*> =
        JBPanel<JBPanel<*>>(BorderLayout()).apply {
            border = JBUI.Borders.compound(
                JBUI.Borders.customLine(JBColor.border(), 1),
                JBUI.Borders.empty(12),
            )
            background = JBColor.PanelBackground
        }

    private fun wrap(component: JComponent): JPanel =
        JPanel(BorderLayout()).apply {
            isOpaque = false
            add(component, BorderLayout.CENTER)
        }

    private fun pathTextArea(): JBTextArea =
        JBTextArea().apply {
            isEditable = false
            isOpaque = false
            lineWrap = true
            wrapStyleWord = false
            font = JBFont.medium()
            border = JBUI.Borders.empty(0)
        }

    private fun pathValuePanel(content: JBTextArea): JPanel =
        JPanel(BorderLayout()).apply {
            isOpaque = false
            border = JBUI.Borders.emptyTop(2)
            add(content, BorderLayout.CENTER)
            maximumSize = preferredSize
        }

    private fun sectionDivider(): JComponent =
        JPanel(BorderLayout()).apply {
            isOpaque = false
            border = JBUI.Borders.customLineTop(JBColor.border())
            maximumSize = java.awt.Dimension(Int.MAX_VALUE, JBUI.scale(1))
            preferredSize = java.awt.Dimension(0, JBUI.scale(1))
        }

    private fun createDocsLink(): JEditorPane =
        JEditorPane(
            "text/html",
            """<html><body style="font-family:sans-serif;font-size:12px;">
                Learn more about <a href="${AndroidCliSupport.DOCS_URL}">&lt;android-cli&gt;</a>
                </body></html>""".trimIndent(),
        ).apply {
            isEditable = false
            isOpaque = false
            border = JBUI.Borders.empty()
            addHyperlinkListener { event ->
                if (event.eventType == HyperlinkEvent.EventType.ACTIVATED) {
                    AndroidCliSupport.openDocs()
                }
            }
        }

    private fun chooseScreenshotFolder() {
        val descriptor = FileChooserDescriptorFactory.createSingleFolderDescriptor()
        val initialFolder = LocalFileSystem.getInstance().findFileByPath(settings.state.screenshotFolder)
        val selectedFolder = FileChooser.chooseFile(descriptor, project, initialFolder) ?: return
        settings.setScreenshotFolder(selectedFolder.path)
        Notifications.info(project, "$PLUGIN_NAME screenshot folder updated.")
        syncUi()
    }

    private fun syncUi() {
        screenshotFolderText.text = settings.state.screenshotFolder
        val installed = AndroidCliSupport.isInstalled()
        androidCliStatusValue.text = if (installed) "Installed" else "Not installed"
        androidCliStatusValue.foreground = if (installed) JBColor.GREEN else JBColor.GRAY
        installAndroidCliButton.isVisible = !installed
    }
}
