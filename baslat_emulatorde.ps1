# FearLess - Emülatörde Başlatma ve Yükleme Scripti (PowerShell)
$ErrorActionPreference = "Stop"
Write-Host "========================================================" -ForegroundColor Cyan
Write-Host "  FEARLESS - EMULATORE YUKLEME VE BASLATMA ARACI" -ForegroundColor Cyan
Write-Host "========================================================" -ForegroundColor Cyan
Write-Host ""

$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
$env:PATH = "$env:JAVA_HOME\bin;$env:ANDROID_HOME\platform-tools;$env:PATH"

$projectDir = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $projectDir

$emulator = "$env:ANDROID_HOME\emulator\emulator.exe"
$adb = "$env:ANDROID_HOME\platform-tools\adb.exe"
$apk = Join-Path $projectDir "app\build\outputs\apk\debug\app-debug.apk"

if (-not (Test-Path $apk)) {
    Write-Host "[BILGI] APK bulunamadi. Once derleniyor..." -ForegroundColor Yellow
    & .\gradlew.bat assembleDebug
}

Write-Host "[1/4] Android Emulator kontrol ediliyor..." -ForegroundColor Green
$devices = & $adb devices
if ($devices -notmatch "emulator") {
    Write-Host "[BILGI] Medium_Phone emulatoru baslatiliyor..." -ForegroundColor Yellow
    Start-Process -FilePath $emulator -ArgumentList "-avd Medium_Phone -no-boot-anim"
    Write-Host "[BILGI] Emulatorun hazir olmasi bekleniyor (20-30 sn)..." -ForegroundColor Yellow
    & $adb wait-for-device
    Start-Sleep -Seconds 8
}

Write-Host "[2/4] FearLess APK yukleniyor..." -ForegroundColor Green
& $adb install -r $apk

Write-Host "[3/4] Ekran ustu pencere izni veriliyor..." -ForegroundColor Green
& $adb shell appops set com.fearless.app.debug SYSTEM_ALERT_WINDOW allow

Write-Host "[4/4] FearLess baslatiliyor..." -ForegroundColor Green
& $adb shell am start -n com.fearless.app.debug/com.fearless.app.MainActivity

Write-Host ""
Write-Host "========================================================" -ForegroundColor Cyan
Write-Host "  FEARLESS BASARIYLA BASLATILDI!" -ForegroundColor Green
Write-Host "========================================================" -ForegroundColor Cyan
Read-Host "Devam etmek icin Enter tusuna basin..."
