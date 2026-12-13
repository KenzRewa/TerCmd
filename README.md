# TERCMD — Android Terminal Starter

Versi 0.1.0 • Tanpa root • Android 6.0+ (minSdk 23) • Professional Linux Terminal

## Fitur awal
- UI terminal Linux.
- Menjalankan perintah melalui Android `/system/bin/sh`.
- Perintah bawaan: `help`, `pwd`, `cd`, `clear`, `history`, `whoami`, `uname`.
- Output perintah dan exit code.
- Proses berjalan sebagai UID aplikasi Android, bukan root.

## Batasan
Ini starter project, bukan implementasi penuh Termux, Windows CMD, WSL, atau Ubuntu. Android tidak menyediakan WSL. Distro Linux tanpa root umumnya dijalankan melalui PRoot/userland.
Versi ini belum menyertakan PTY interaktif, SSH, package manager Linux, PRoot binary, atau root filesystem Ubuntu. Ketersediaan perintah Android berbeda menurut perangkat.
`apt`, `pkg`, `sudo`, `systemctl`, `mount`, dan perintah Windows belum tersedia sebagai fitur.

## Build APK
Persyaratan: Android Studio, JDK 17, Android SDK Platform 35. Proyek memakai Android Gradle Plugin 8.9.2 dan Kotlin 2.1.10.

1. Buka folder proyek di Android Studio.
2. Tunggu Gradle Sync dan gunakan Gradle JDK 17.
3. Pilih Build > Build Bundle(s) / APK(s) > Build APK(s).
4. APK debug: `app/build/outputs/apk/debug/app-debug.apk`.

## CMD
Jika Gradle tersedia di PATH, jalankan `gradle assembleDebug` dari folder proyek.

## Install
Pindahkan APK ke HP dan buka file tersebut, lalu izinkan instalasi dari sumber itu bila diminta. Atau jalankan `adb install -r app\\build\\outputs\\apk\\debug\\app-debug.apk`.

## Roadmap
PTY terminal persisten, file manager via Storage Access Framework, PRoot + rootfs Ubuntu/Debian/Alpine, verifikasi SHA-256, SSH/SFTP, dan tab terminal.

## Keamanan
Perintah dijalankan sebagai proses aplikasi Android. Jangan menjalankan skrip dari sumber yang tidak dipercaya.
