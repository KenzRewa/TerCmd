# TERCMD

TERCMD is an Android terminal app starter. It provides an Android local shell and a Windows laptop SSH terminal screen. No Android root is required.

## Current version: 0.3.0

### Implemented in source
- Dark Android terminal UI with persistent `/system/bin/sh` session.
- Command history, help, and clear built-ins.
- Windows SSH screen using JSch with password authentication and an interactive first-time host-key confirmation.
- SSH terminal channel requests a PTY; remote commands execute on the Windows laptop, not on Android.
- Android app sandbox; no root privileges.

### Not implemented yet
- Ubuntu/Debian/PRoot installation and root filesystem.
- A full-featured local terminal emulator with complete terminal escape-sequence support.
- WSL2 on Android (WSL2 is not natively supported by Android).
- SSH key management and saved connection profiles.

The Android local shell is not Ubuntu. A Linux distribution on a non-rooted Android device needs a compatible PRoot implementation and verified root filesystem.

## Connect TERCMD to a Windows 10/11 laptop

Both devices should be on the same trusted Wi-Fi network for the initial setup. Do not expose SSH port 22 directly to the public internet.

1. On Windows, open **PowerShell as Administrator**.
2. Install OpenSSH Server (if not already installed):

```powershell
Add-WindowsCapability -Online -Name OpenSSH.Server~~~~0.0.1.0
```

3. Start it and enable automatic startup:

```powershell
Start-Service sshd
Set-Service -Name sshd -StartupType Automatic
```

4. Ensure the Windows firewall rule exists:

```powershell
if (-not (Get-NetFirewallRule -Name sshd -ErrorAction SilentlyContinue)) {
  New-NetFirewallRule -Name sshd -DisplayName "OpenSSH Server (sshd)" -Enabled True -Direction Inbound -Protocol TCP -Action Allow -LocalPort 22
}
```

5. Find the laptop's Wi-Fi IPv4 address:

```cmd
ipconfig
```

Use the **IPv4 Address** under the active Wi-Fi adapter, for example `192.168.1.10`.
6. Find the Windows account name with:

```cmd
whoami
```

7. Open TERCMD on Android, tap **CONNECT TO WINDOWS LAPTOP VIA SSH**, and enter the laptop IP, Windows username, and that account's password. The first connection asks you to trust the SSH host key. Accept only when you are certain the IP belongs to your laptop.
8. Type commands into the SSH terminal. The default Windows OpenSSH shell is usually PowerShell or CMD depending on the server configuration.

If the connection fails, check that the laptop is awake, both devices can reach each other, the `sshd` service is running, and TCP port 22 is allowed on the private network profile.

## Build APK on GitHub (no Git installed locally)

1. Open the repository's **Actions** tab.
2. Select **Build TERCMD APK**.
3. Open the latest run and wait until it completes successfully.
4. Under **Artifacts**, download **TERCMD-debug-apk**.
5. Extract the ZIP and install `app-debug.apk` on Android.

GitHub Actions builds a debug APK. It is not signed for Play Store release.

## Build locally

Requirements: JDK 17, Android SDK Platform 35, Gradle 8.11.1.

```bash
gradle --no-daemon assembleDebug
```

APK output: `app/build/outputs/apk/debug/app-debug.apk`

## App details

- Application ID: `com.tercmd.app`
- Minimum Android: 6.0 (API 23)
- Target SDK: 35
- Version: 0.3.0

## Security notes

- SSH passwords are used for the connection and are not written to a connection profile by this implementation.
- Verify the SSH host key prompt before accepting it.
- Use SSH only on trusted networks or through a properly configured VPN.
- Commands on Android run with the app's UID; Windows commands run with the Windows account's permissions. Neither mode automatically grants administrator/root privileges.
