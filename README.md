# Discount Plugin

Discount Plugin is an Android Studio plugin that turns common ADB commands into quick toolbar actions.

## MVP

- Capture screenshots from a connected device or emulator
- Reset the current app by force-stopping, clearing data, and relaunching it
- Uninstall the current app from a selected device
- Cold boot an emulator without snapshot restore
- Configure the screenshot output folder in `Settings > Tools > Discount Plugin`

## How it works

- Actions target the device currently selected in the Android Studio run target, with `adb devices -l` used as a fallback when only one device is connected
- Package name detection is inferred from the open Android project's `applicationId` or manifest package
- Screenshots are saved with timestamp-based filenames

## Development

Run the plugin in a sandbox IDE:

```bash
./gradlew runIde
```

Build the distributable plugin ZIP:

```bash
./gradlew build
```
