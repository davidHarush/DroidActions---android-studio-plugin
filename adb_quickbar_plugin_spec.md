# ADB Quickbar

Android Studio plugin for fast daily ADB actions directly from the IDE toolbar.

---

# Goal

Provide quick one-click actions for common Android development tasks without opening terminal or running adb commands manually.

The plugin focuses on:
- speed
- simplicity
- daily usability
- minimal UI friction

---

# MVP Features

## 1. Screenshot Capture

Toolbar button that:
- captures screenshot from selected/running device
- saves automatically to configured folder
- generates timestamp-based filename

### Example filename

```text
checkout_2026-05-17_14-32-11.png
```

### Optional additions
- open screenshot folder
- copy image path
- copy image to clipboard

### Technical implementation

```bash
adb exec-out screencap -p
```

---

## 2. Uninstall App

One-click uninstall for current application.

### Behavior
- detects current applicationId/packageName
- uninstalls from selected device

### Command

```bash
adb uninstall <packageName>
```

---

## 3. Reset App

Quick app reset action.

### Behavior
- force stop app
- clear app data/cache
- relaunch app

### Commands

```bash
adb shell am force-stop <packageName>

adb shell pm clear <packageName>

adb shell monkey -p <packageName> 1
```

### Goal

Allow clean-state testing instantly without:
- navigating settings
- reinstalling app
- manual relaunch

---

## 4. Cold Boot Emulator

Available only when selected device is an emulator.

### Behavior
- fully restart emulator
- disable snapshot restore
- simulate fresh boot state

### Possible implementation

Kill emulator:

```bash
adb -s <emulatorId> emu kill
```

Restart emulator:

```bash
emulator -avd <avdName> -no-snapshot-load
```

### Notes

Requires:
- emulator detection
- AVD name resolution

---

# UI

## Toolbar Buttons

Main actions shown near Run/Debug buttons:

- Screenshot
- Reset App
- Uninstall App
- Cold Boot

---

# Settings Panel

Configurable options:

## Screenshot Folder

User chooses output directory.

### Example

```text
~/Desktop/android-screenshots
```

---

# Device Handling

Plugin should:
- work with multiple connected devices
- use currently selected/running device
- support both physical devices and emulators

---

# Suggested Architecture

## Tech Stack

- Kotlin
- IntelliJ Platform SDK
- Gradle IntelliJ Plugin
- ADB integration

---

# Main Value Proposition

Save Android developers time by turning repetitive adb terminal commands into one-click IDE actions.

---

