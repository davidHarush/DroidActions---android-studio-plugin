package com.droidactions.plugin.settings

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.fileChooser.FileChooserDescriptorFactory
import com.intellij.openapi.options.SearchableConfigurable
import com.intellij.openapi.ui.TextFieldWithBrowseButton
import com.intellij.ui.JBColor
import com.intellij.ui.components.JBPanel
import com.intellij.ui.components.JBLabel
import com.intellij.ui.components.JBTextArea
import com.intellij.util.ui.JBFont
import com.intellij.util.ui.JBUI
import java.awt.BorderLayout
import java.awt.FlowLayout
import javax.swing.JComponent
import javax.swing.JPanel

class DroidActionsConfigurable : SearchableConfigurable {
    companion object {
        private const val PLUGIN_NAME = "Discount Plugin"
    }

    private val settings: DroidActionsSettings
        get() = ApplicationManager.getApplication().getService(DroidActionsSettings::class.java)

    private val screenshotFolderField = TextFieldWithBrowseButton()

    override fun getId(): String = "com.droidactions.plugin.settings"

    override fun getDisplayName(): String = PLUGIN_NAME

    override fun createComponent(): JComponent {
        screenshotFolderField.addBrowseFolderListener(
            "Screenshot Folder",
            "Choose where $PLUGIN_NAME saves screenshots.",
            null,
            FileChooserDescriptorFactory.createSingleFolderDescriptor(),
        )
        screenshotFolderField.button.text = "Browse"

        val titleLabel = JBLabel(PLUGIN_NAME).apply {
            font = JBFont.h1().asBold()
        }

        val helperLabel = JBLabel("ADB shortcuts and screenshot preferences for your active Android Studio device.").apply {
            foreground = JBColor.GRAY
            font = JBFont.small()
        }

        val description = JBTextArea(
            "Choose where screenshots are saved when you capture them from the device selected in Android Studio.",
        ).apply {
            isEditable = false
            isOpaque = false
            lineWrap = true
            wrapStyleWord = true
            font = JBFont.medium()
        }

        val headerPanel = sectionPanel().apply {
            layout = BorderLayout(0, JBUI.scale(6))
            add(titleLabel, BorderLayout.NORTH)
            add(helperLabel, BorderLayout.CENTER)
            add(description, BorderLayout.SOUTH)
        }

        val pathLabel = JBLabel("Screenshot folder").apply {
            font = JBFont.label().asBold()
        }

        val fieldPanel = JPanel(BorderLayout(0, JBUI.scale(8))).apply {
            isOpaque = false
            add(screenshotFolderField, BorderLayout.CENTER)
        }

        val footerPanel = JPanel(FlowLayout(FlowLayout.LEFT, 0, 0)).apply {
            isOpaque = false
            add(
                JBLabel("Creator: David Harush").apply {
                    foreground = JBColor.GRAY
                    font = JBFont.small()
                },
            )
        }

        return JPanel(BorderLayout()).apply {
            border = JBUI.Borders.empty(16)
            isOpaque = false
            add(headerPanel, BorderLayout.NORTH)
            add(
                sectionPanel().apply {
                    add(
                        JPanel(BorderLayout(0, JBUI.scale(8))).apply {
                            isOpaque = false
                            add(pathLabel, BorderLayout.NORTH)
                            add(fieldPanel, BorderLayout.CENTER)
                        },
                        BorderLayout.NORTH,
                    )
                },
                BorderLayout.CENTER,
            )
            add(footerPanel, BorderLayout.SOUTH)
        }
    }

    override fun isModified(): Boolean =
        screenshotFolderField.text.trim() != settings.state.screenshotFolder

    override fun reset() {
        screenshotFolderField.text = settings.state.screenshotFolder
    }

    override fun apply() {
        settings.loadState(
            DroidActionsSettings.State(
                screenshotFolder = screenshotFolderField.text.trim().ifBlank {
                    DroidActionsSettings.defaultScreenshotFolder().toString()
                },
            ),
        )
    }

    private fun sectionPanel(): JBPanel<*> =
        JBPanel<JBPanel<*>>(BorderLayout()).apply {
            border = JBUI.Borders.compound(
                JBUI.Borders.customLine(JBColor.border(), 1),
                JBUI.Borders.empty(14),
            )
            background = JBColor.PanelBackground
        }
}
