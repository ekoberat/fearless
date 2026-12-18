@echo off
title FearLess APK Build
echo ========================================================
echo   FEARLESS - APK DERLEME ARACI
echo ========================================================
echo.
set JAVA_HOME=C:\Program Files\Android\Android Studio\jbr
set ANDROID_HOME=%LOCALAPPDATA%\Android\Sdk
set PATH=%JAVA_HOME%\bin;%ANDROID_HOME%\platform-tools;%PATH%
cd /d %~dp0
echo [1/2] Gradle ile derleme baslatiliyor...
call gradlew.bat assembleDebug
if %ERRORLEVEL% NEQ 0 (
    echo.
    echo [HATA] Derleme basarisiz oldu!
    pause
    exit /b %ERRORLEVEL%
)
echo.
echo [2/2] APK Basariyla Olusturuldu!
echo Dosya: app\build\outputs\apk\debug\app-debug.apk
echo.
pause
