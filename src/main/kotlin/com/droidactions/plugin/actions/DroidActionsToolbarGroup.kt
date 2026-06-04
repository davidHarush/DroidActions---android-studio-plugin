package com.droidactions.plugin.actions

import com.intellij.icons.AllIcons
import com.intellij.openapi.actionSystem.DefaultActionGroup

class DroidActionsToolbarGroup : DefaultActionGroup() {
    init {
        templatePresentation.icon = AllIcons.RunConfigurations.Application
        isPopup = true
    }
}
