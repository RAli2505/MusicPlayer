# ============================================================
# MusicPlayer - Automatic Screenshot Script (PowerShell)
# ============================================================
# Requirements: ADB in PATH, emulator/device connected, app installed
# Usage: .\take_screenshots.ps1
# ============================================================

$ErrorActionPreference = "Continue"

$PKG = "com.example.musicplayer4"
$SCREENSHOT_DIR = "screenshots"
$DEVICE_SCREENSHOT = "/sdcard/screenshot.png"

# ---- Helper Functions ----

function Log-Success($msg) {
    Write-Host "[OK] $msg" -ForegroundColor Green
}

function Log-Warn($msg) {
    Write-Host "[!] $msg" -ForegroundColor Yellow
}

function Log-Error($msg) {
    Write-Host "[X] $msg" -ForegroundColor Red
    exit 1
}

function Check-Adb {
    $adbPath = Get-Command adb -ErrorAction SilentlyContinue
    if (-not $adbPath) {
        Log-Error "ADB not found. Make sure Android SDK platform-tools is in your PATH."
    }
    $devices = adb devices | Select-String "device$"
    if (-not $devices) {
        Log-Error "No device/emulator connected. Start an emulator or connect a device."
    }
    $count = ($devices | Measure-Object).Count
    Log-Success "ADB connected ($count device(s))"
}

function Take-Screenshot($filename) {
    $filepath = Join-Path $SCREENSHOT_DIR $filename
    adb shell screencap -p $DEVICE_SCREENSHOT
    adb pull $DEVICE_SCREENSHOT $filepath 2>$null | Out-Null
    adb shell rm $DEVICE_SCREENSHOT
    Log-Success "Screenshot saved: $filepath"
}

function Wait-ForActivity($activity, $maxWait = 10) {
    for ($i = 0; $i -lt $maxWait; $i++) {
        $current = adb shell dumpsys activity activities | Select-String "mResumedActivity"
        if ($current -match $activity) {
            return
        }
        Start-Sleep -Milliseconds 500
    }
    Log-Warn "Timeout waiting for $activity (continuing anyway)"
}

function Launch-Activity($activity) {
    adb shell am start -n "$PKG/$PKG.$activity" 2>$null | Out-Null
    Start-Sleep -Seconds 2
    Wait-ForActivity $activity
}

function Go-Back {
    adb shell input keyevent KEYCODE_BACK
    Start-Sleep -Seconds 1
}

function Tap-ById($resourceId) {
    $fullId = "${PKG}:id/$resourceId"

    adb shell uiautomator dump /sdcard/ui_dump.xml 2>$null | Out-Null
    Start-Sleep -Milliseconds 500

    $xml = adb shell cat /sdcard/ui_dump.xml

    # Find element bounds by resource-id
    if ($xml -match "resource-id=`"$fullId`"[^>]*bounds=`"\[(\d+),(\d+)\]\[(\d+),(\d+)\]`"") {
        $x1 = [int]$Matches[1]
        $y1 = [int]$Matches[2]
        $x2 = [int]$Matches[3]
        $y2 = [int]$Matches[4]
        $cx = [math]::Floor(($x1 + $x2) / 2)
        $cy = [math]::Floor(($y1 + $y2) / 2)

        adb shell input tap $cx $cy
        Start-Sleep -Seconds 1
        return $true
    }
    else {
        Log-Warn "Element not found: $resourceId"
        return $false
    }
}

function Tap-ByText($text) {
    adb shell uiautomator dump /sdcard/ui_dump.xml 2>$null | Out-Null
    Start-Sleep -Milliseconds 500

    $xml = adb shell cat /sdcard/ui_dump.xml

    if ($xml -match "text=`"$text`"[^>]*bounds=`"\[(\d+),(\d+)\]\[(\d+),(\d+)\]`"") {
        $x1 = [int]$Matches[1]
        $y1 = [int]$Matches[2]
        $x2 = [int]$Matches[3]
        $y2 = [int]$Matches[4]
        $cx = [math]::Floor(($x1 + $x2) / 2)
        $cy = [math]::Floor(($y1 + $y2) / 2)

        adb shell input tap $cx $cy
        Start-Sleep -Seconds 1
        return $true
    }
    else {
        Log-Warn "Text not found: $text"
        return $false
    }
}

function Set-AppTheme($themeIndex) {
    $xmlContent = "<?xml version=\`"1.0\`" encoding=\`"utf-8\`" standalone=\`"yes\`" ?><map><int name=\`"themeIndex\`" value=\`"$themeIndex\`" /></map>"
    adb shell "run-as $PKG sh -c 'mkdir -p /data/data/$PKG/shared_prefs && echo `"$xmlContent`" > /data/data/$PKG/shared_prefs/THEMES.xml'"
    Log-Success "Theme set to index $themeIndex"
}

function Set-AppLanguage($lang) {
    $xmlContent = "<?xml version=\`"1.0\`" encoding=\`"utf-8\`" standalone=\`"yes\`" ?><map><string name=\`"My_Lang\`">$lang</string></map>"
    adb shell "run-as $PKG sh -c 'mkdir -p /data/data/$PKG/shared_prefs && echo `"$xmlContent`" > /data/data/$PKG/shared_prefs/Settings.xml'"
    Log-Success "Language set to $lang"
}

function Restart-App {
    adb shell am force-stop $PKG
    Start-Sleep -Seconds 1
    adb shell am start -n "$PKG/$PKG.MainActivity" 2>$null | Out-Null
    Start-Sleep -Seconds 3
    Wait-ForActivity "MainActivity"
}

# ---- Main Script ----

Write-Host ""
Write-Host "============================================" -ForegroundColor Cyan
Write-Host "  MusicPlayer Screenshot Tool (PowerShell)" -ForegroundColor Cyan
Write-Host "============================================" -ForegroundColor Cyan
Write-Host ""

# Check prerequisites
Check-Adb

# Create screenshot directory
if (-not (Test-Path $SCREENSHOT_DIR)) {
    New-Item -ItemType Directory -Path $SCREENSHOT_DIR | Out-Null
}
Log-Success "Screenshot directory: $SCREENSHOT_DIR/"

# Check if app is installed
$packageCheck = adb shell pm list packages $PKG
if (-not ($packageCheck -like "*$PKG*")) {
    Log-Error "App $PKG is not installed. Build and install it first."
}
Log-Success "App $PKG is installed"

# =============================================
Write-Host ""
Write-Host "--- Phase 1: Dark Theme Screenshots ---" -ForegroundColor Magenta
Write-Host ""

# Set dark theme + English
Set-AppTheme 0
Set-AppLanguage "en"
Restart-App

# 1. Dark Theme - Main Screen (Alphabet)
Start-Sleep -Seconds 1
Take-Screenshot "01_dark_theme.png"

# 2. Alphabet List (same view)
Take-Screenshot "03_alphabet_list.png"

# 3. Genre List
Tap-ById "chipGenre"
Start-Sleep -Seconds 1
Take-Screenshot "04_genre_list.png"

# 4. Date List
Tap-ById "chipDate"
Start-Sleep -Seconds 1
Take-Screenshot "05_date_list.png"

# Go back to Alphabet
Tap-ById "chipAlphabetical"
Start-Sleep -Seconds 1

# 5. All Playlists
Launch-Activity "PlaylistActivity"
Start-Sleep -Seconds 1
Take-Screenshot "06_all_playlists.png"

# 6. Playlist Details
adb shell uiautomator dump /sdcard/ui_dump.xml 2>$null | Out-Null
Start-Sleep -Milliseconds 500
$xml = adb shell cat /sdcard/ui_dump.xml
$hasPlaylist = $xml -match "resource-id=`"${PKG}:id/playlistName`""

if ($hasPlaylist) {
    Tap-ById "playlistName"
    Start-Sleep -Seconds 1
    Take-Screenshot "07_playlist_view.png"

    # 7. Edit Playlist Songs
    $found = Tap-ById "addSongBtn"
    if (-not $found) { $found = Tap-ById "editBtn" }
    if (-not $found) { $found = Tap-ById "shuffleBtn" }
    Start-Sleep -Seconds 1

    $current = adb shell dumpsys activity activities | Select-String "mResumedActivity"
    if ($current -match "SelectionActivity") {
        Take-Screenshot "08_edit_playlist_songs.png"
        Go-Back
    }
    else {
        Log-Warn "SelectionActivity not reached, taking current screen"
        Take-Screenshot "08_edit_playlist_songs.png"
    }
    Go-Back
}
else {
    Log-Warn "No playlists found. Screenshots 07 and 08 may need manual update."
    Take-Screenshot "07_playlist_view.png"
    Take-Screenshot "08_edit_playlist_songs.png"
}

# 8. Favorites
Launch-Activity "FavouriteActivity"
Start-Sleep -Seconds 1
Take-Screenshot "09_favourites.png"

# 9. Settings
Launch-Activity "SettingsActivity"
Start-Sleep -Seconds 1
Take-Screenshot "10_settings.png"

# 10. Listening History
Launch-Activity "AuditionHistoryActivity"
Start-Sleep -Seconds 1
Take-Screenshot "11_listening_history.png"

# =============================================
Write-Host ""
Write-Host "--- Phase 2: Light Theme Screenshot ---" -ForegroundColor Magenta
Write-Host ""

Set-AppTheme 1
Set-AppLanguage "en"
Restart-App

Start-Sleep -Seconds 1
Take-Screenshot "02_light_theme.png"

# =============================================
Write-Host ""
Write-Host "--- Phase 3: Language Screenshots ---" -ForegroundColor Magenta
Write-Host ""

# Russian
Set-AppTheme 0
Set-AppLanguage "ru"
Restart-App
Start-Sleep -Seconds 1
Take-Screenshot "12_russian.png"

# English
Set-AppLanguage "en"
Restart-App
Start-Sleep -Seconds 1
Take-Screenshot "13_english.png"

# Cleanup
adb shell rm -f /sdcard/ui_dump.xml 2>$null

Write-Host ""
Write-Host "============================================" -ForegroundColor Cyan
Write-Host "  All screenshots saved to $SCREENSHOT_DIR/" -ForegroundColor Cyan
Write-Host "============================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Files created:"
Get-ChildItem $SCREENSHOT_DIR | Format-Table Name, Length, LastWriteTime
Write-Host ""
Log-Success "Done! README.md already references these files."
