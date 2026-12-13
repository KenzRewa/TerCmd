@echo off
setlocal
echo =====================================
echo          TERCMD DEBUG BUILDER
echo =====================================
where gradle >nul 2>nul
if errorlevel 1 (
  echo Gradle tidak ditemukan di PATH.
  echo Buka folder ini melalui Android Studio, atau pasang Gradle dan JDK 17.
  pause
  exit /b 1
)
gradle assembleDebug
if errorlevel 1 (
  echo Build gagal. Periksa pesan Gradle di atas.
  pause
  exit /b 1
)
echo APK berhasil dibuat:
echo app\build\outputs\apk\debug\app-debug.apk
pause
