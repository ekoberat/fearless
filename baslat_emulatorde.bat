@echo off
title FearLess Emulator Starter
echo ========================================================
echo   FEARLESS - EMULATORE YUKLEME VE BASLATMA ARACI
echo ========================================================
echo.
set JAVA_HOME=C:\Program Files\Android\Android Studio\jbr
set ANDROID_HOME=%LOCALAPPDATA%\Android\Sdk
set PATH=%JAVA_HOME%\bin;%ANDROID_HOME%\platform-tools;%PATH%
set EMULATOR=%ANDROID_HOME%\emulator\emulator.exe
set ADB=%ANDROID_HOME%\platform-tools\adb.exe
set APK=%~dp0app\build\outputs\apk\debug\app-debug.apk
cd /d %~dp0
if not exist "%APK%" (
    echo [BILGI] APK bulunamadi. Once derleniyor...
    call gradlew.bat assembleDebug
)
echo.
echo [1/4] Android Emulator kontrol ediliyor...
"%ADB%" devices | findstr /i "emulator" >nul
if %ERRORLEVEL% NEQ 0 (
    echo [BILGI] Medium_Phone emulatoru baslatiliyor...
    start "" "%EMULATOR%" -avd Medium_Phone -no-boot-anim
    echo [BILGI] Emulatorun hazir olmasi bekleniyor...
    "%ADB%" wait-for-device
    ping -n 8 127.0.0.1 >nul
)
echo [2/4] FearLess APK yukleniyor...
"%ADB%" install -r "%APK%"
echo [3/4] Ekran ustu pencere izni veriliyor...
"%ADB%" shell appops set com.fearless.app.debug SYSTEM_ALERT_WINDOW allow
echo [4/4] FearLess baslatiliyor...
"%ADB%" shell am start -n com.fearless.app.debug/com.fearless.app.MainActivity
echo.
echo ========================================================
echo   FEARLESS BASARIYLA BASLATILDI!
echo ========================================================
echo.
pause
