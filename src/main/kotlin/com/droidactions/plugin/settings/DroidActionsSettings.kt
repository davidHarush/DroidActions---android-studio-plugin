package com.droidactions.plugin.settings

import com.intellij.openapi.application.PathManager
import com.intellij.openapi.components.PersistentStateComponent
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage
import java.nio.file.Path

@Service(Service.Level.APP)
@State(name = "DroidActionsSettings", storages = [Storage("droidActions.xml")])
class DroidActionsSettings : PersistentStateComponent<DroidActionsSettings.State> {
    data class State(
        var screenshotFolder: String = defaultScreenshotFolder().toString(),
    )

    private var state = State()

    override fun getState(): State = state

    override fun loadState(state: State) {
        this.state = state
    }

    fun screenshotFolder(): Path = Path.of(state.screenshotFolder)

    fun setScreenshotFolder(folder: String) {
        state.screenshotFolder = folder
    }

    companion object {
        fun defaultScreenshotFolder(): Path =
            Path.of(PathManager.getHomePath(), "droidactions-screenshots")
    }
}
