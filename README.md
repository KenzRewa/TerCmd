# TERCMD

TERCMD is an Android shell starter focused on a Linux-style command-line experience. It does not require root.

## Current version: 0.2.0

### Implemented
- Dark terminal interface with command input.
- Persistent Android `/system/bin/sh` process for a session (commands share shell state, including `cd` and exported variables).
- Live stdout/stderr display.
- Command history navigation using the on-screen arrows.
- Help and clear built-ins.
- Android app sandbox; no root privileges.

### Not implemented yet
- A true PTY terminal emulator. Interactive full-screen programs such as `vim`, `top`, and interactive SSH sessions may not work correctly.
- Ubuntu, Debian, Kali, PRoot, or a Linux package manager.
- Windows CMD, PowerShell, or WSL.
- Root access.

Android does not run Microsoft WSL2 natively. A Linux distribution on a non-rooted Android device generally needs a compatible PRoot implementation and a verified root filesystem. Do not treat the Android shell as Ubuntu.

## Build APK on GitHub (no Git installed locally)

1. Open the repository's **Actions** tab.
2. Select **Build TERCMD APK**.
3. If the workflow has not run, click **Run workflow**.
4. Open the completed workflow run.
5. Under **Artifacts**, download **TERCMD-debug-apk**.
6. Extract the ZIP to get `app-debug.apk`, then install it on your Android device.

The workflow also runs automatically whenever code is pushed to the `main` branch. GitHub Actions builds a debug APK; it is not a Play Store-signed release.

## Build locally

Requirements:
- JDK 17
- Android SDK Platform 35
- Gradle 8.11.1

Run:
```bash
gradle --no-daemon assembleDebug
```

APK output:
`app/build/outputs/apk/debug/app-debug.apk`

## App details
- Application ID: `com.tercmd.app`
- Minimum Android: 6.0 (API 23)
- Target SDK: 35
- Version: 0.2.0

## Security
Commands run under the Android app's own UID and permissions. They do not gain root access. Avoid pasting commands from untrusted sources.
