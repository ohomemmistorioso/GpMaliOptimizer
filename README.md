# GpMali Optimizer (GPMO)

A minimal Android game-optimization toolkit focused on devices with Mali GPUs.

## Current status

**0.1.0-alpha — project foundation**

- Minimal black interface
- Lists launchable apps for selection
- Opens the selected app
- Detects whether Shizuku is running
- Requests Shizuku permission
- GitHub Actions workflow to build a debug APK

## Planned modules

- Graphics profiles and resolution experiments
- FPS/performance profile (without promising FPS beyond a game's own limits)
- PAZD: careful background-process and memory management

Features marked experimental or in development are not active optimizations yet. Android may restrict per-app resolution changes and process management; changes will be tested before activation.

## Build

GitHub Actions builds the debug APK on every push to `main`, or manually through **Actions → Build GPMO APK → Run workflow**. The APK is available in the workflow run's Artifacts section.

## Requirements

- Android 8.0 or newer
- Shizuku for privileged features (not required just to open the app)

## Application ID

`com.gpmo.optimizer`

No license has been selected yet.
