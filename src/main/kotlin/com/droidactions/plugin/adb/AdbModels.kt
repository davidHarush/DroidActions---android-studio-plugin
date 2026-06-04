package com.droidactions.plugin.adb

data class ConnectedDevice(
    val serial: String,
    val state: String,
    val model: String?,
    val isEmulator: Boolean,
) {
    val displayName: String
        get() = buildString {
            append(serial)
            if (!model.isNullOrBlank()) {
                append(" • ")
                append(model)
            }
            if (isEmulator) {
                append(" • emulator")
            }
        }

    override fun toString(): String = displayName
}
