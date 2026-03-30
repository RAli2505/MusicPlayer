#!/bin/bash
# ============================================================
# MusicPlayer - Automatic Screenshot Script
# ============================================================
# This script takes screenshots of all app screens for README.md
# Requirements: ADB connected device/emulator with the app installed
# Usage: bash take_screenshots.sh
# ============================================================

set -e

PKG="com.example.musicplayer4"
SCREENSHOT_DIR="screenshots"
DEVICE_SCREENSHOT="/sdcard/screenshot.png"

# Colors for output
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m' # No Color

# ---- Helper Functions ----

log() {
    echo -e "${GREEN}[✓]${NC} $1"
}

warn() {
    echo -e "${YELLOW}[!]${NC} $1"
}

err() {
    echo -e "${RED}[✗]${NC} $1"
    exit 1
}

# Check ADB connection
check_adb() {
    if ! command -v adb &> /dev/null; then
        err "ADB not found. Make sure Android SDK platform-tools is in your PATH."
    fi

    DEVICE_COUNT=$(adb devices | grep -c -E "device$")
    if [ "$DEVICE_COUNT" -eq 0 ]; then
        err "No device/emulator connected. Start an emulator or connect a device."
    fi
    log "ADB connected (${DEVICE_COUNT} device(s))"
}

# Take a screenshot and save locally
take_screenshot() {
    local filename="$1"
    local filepath="${SCREENSHOT_DIR}/${filename}"

    adb shell screencap -p "$DEVICE_SCREENSHOT"
    adb pull "$DEVICE_SCREENSHOT" "$filepath" > /dev/null 2>&1
    adb shell rm "$DEVICE_SCREENSHOT"
    log "Screenshot saved: ${filepath}"
}

# Wait for activity to be in foreground
wait_for_activity() {
    local activity="$1"
    local max_wait=10
    local waited=0
    while [ $waited -lt $max_wait ]; do
        local current=$(adb shell dumpsys activity activities | grep "mResumedActivity" | head -1)
        if echo "$current" | grep -q "$activity"; then
            return 0
        fi
        sleep 0.5
        waited=$((waited + 1))
    done
    warn "Timeout waiting for $activity (continuing anyway)"
}

# Launch an activity
launch_activity() {
    local activity="$1"
    adb shell am start -n "${PKG}/${PKG}.${activity}" > /dev/null 2>&1
    sleep 2
    wait_for_activity "$activity"
}

# Press back button
go_back() {
    adb shell input keyevent KEYCODE_BACK
    sleep 1
}

# Tap element by resource ID using uiautomator
tap_by_id() {
    local resource_id="$1"
    local full_id="${PKG}:id/${resource_id}"

    # Dump UI hierarchy
    adb shell uiautomator dump /sdcard/ui_dump.xml > /dev/null 2>&1
    sleep 0.5

    # Extract bounds for the element
    local bounds=$(adb shell cat /sdcard/ui_dump.xml | grep -o "resource-id=\"${full_id}\"[^>]*bounds=\"\[[0-9]*,[0-9]*\]\[[0-9]*,[0-9]*\]\"" | grep -o "bounds=\"\[[0-9]*,[0-9]*\]\[[0-9]*,[0-9]*\]\"" | head -1)

    if [ -z "$bounds" ]; then
        warn "Element not found: ${resource_id}"
        return 1
    fi

    # Parse bounds [x1,y1][x2,y2] and calculate center
    local x1=$(echo "$bounds" | grep -o '\[[0-9]*,' | head -1 | tr -d '[,')
    local y1=$(echo "$bounds" | grep -o ',[0-9]*\]' | head -1 | tr -d ',]')
    local x2=$(echo "$bounds" | grep -o '\[[0-9]*,' | tail -1 | tr -d '[,')
    local y2=$(echo "$bounds" | grep -o ',[0-9]*\]' | tail -1 | tr -d ',]')

    local cx=$(( (x1 + x2) / 2 ))
    local cy=$(( (y1 + y2) / 2 ))

    adb shell input tap "$cx" "$cy"
    sleep 1
    return 0
}

# Tap element by text using uiautomator
tap_by_text() {
    local text="$1"

    adb shell uiautomator dump /sdcard/ui_dump.xml > /dev/null 2>&1
    sleep 0.5

    local bounds=$(adb shell cat /sdcard/ui_dump.xml | grep -o "text=\"${text}\"[^>]*bounds=\"\[[0-9]*,[0-9]*\]\[[0-9]*,[0-9]*\]\"" | grep -o "bounds=\"\[[0-9]*,[0-9]*\]\[[0-9]*,[0-9]*\]\"" | head -1)

    if [ -z "$bounds" ]; then
        warn "Text not found: ${text}"
        return 1
    fi

    local x1=$(echo "$bounds" | grep -o '\[[0-9]*,' | head -1 | tr -d '[,')
    local y1=$(echo "$bounds" | grep -o ',[0-9]*\]' | head -1 | tr -d ',]')
    local x2=$(echo "$bounds" | grep -o '\[[0-9]*,' | tail -1 | tr -d '[,')
    local y2=$(echo "$bounds" | grep -o ',[0-9]*\]' | tail -1 | tr -d ',]')

    local cx=$(( (x1 + x2) / 2 ))
    local cy=$(( (y1 + y2) / 2 ))

    adb shell input tap "$cx" "$cy"
    sleep 1
    return 0
}

# Set theme via SharedPreferences (0 = Dark/coolPink, 1 = Light/coolBlue)
set_theme() {
    local theme_index="$1"
    adb shell "run-as ${PKG} sh -c 'mkdir -p /data/data/${PKG}/shared_prefs && cat > /data/data/${PKG}/shared_prefs/THEMES.xml << XMLEOF
<?xml version=\"1.0\" encoding=\"utf-8\" standalone=\"yes\" ?>
<map>
    <int name=\"themeIndex\" value=\"${theme_index}\" />
</map>
XMLEOF'"
    log "Theme set to index ${theme_index}"
}

# Set language via SharedPreferences ("en" or "ru")
set_language() {
    local lang="$1"
    adb shell "run-as ${PKG} sh -c 'mkdir -p /data/data/${PKG}/shared_prefs && cat > /data/data/${PKG}/shared_prefs/Settings.xml << XMLEOF
<?xml version=\"1.0\" encoding=\"utf-8\" standalone=\"yes\" ?>
<map>
    <string name=\"My_Lang\">${lang}</string>
</map>
XMLEOF'"
    log "Language set to ${lang}"
}

# Force stop and restart app
restart_app() {
    adb shell am force-stop "$PKG"
    sleep 1
    adb shell am start -n "${PKG}/${PKG}.MainActivity" > /dev/null 2>&1
    sleep 3
    wait_for_activity "MainActivity"
}

# ---- Main Script ----

echo ""
echo "============================================"
echo "  MusicPlayer Screenshot Tool"
echo "============================================"
echo ""

# Check prerequisites
check_adb

# Create screenshot directory
mkdir -p "$SCREENSHOT_DIR"
log "Screenshot directory: ${SCREENSHOT_DIR}/"

# Check if app is installed
if ! adb shell pm list packages | grep -q "$PKG"; then
    err "App ${PKG} is not installed. Build and install it first."
fi

echo ""
echo "--- Phase 1: Dark Theme Screenshots ---"
echo ""

# Set dark theme + English
set_theme 0
set_language "en"
restart_app

# 1. Dark Theme - Main Screen (Alphabet)
sleep 1
take_screenshot "01_dark_theme.png"

# 2. Main Screen - Alphabet List (same as dark theme but for library section)
take_screenshot "03_alphabet_list.png"

# 3. Genre List - tap Genre chip
tap_by_id "chipGenre"
sleep 1
take_screenshot "04_genre_list.png"

# 4. Date List - tap Date chip
tap_by_id "chipDate"
sleep 1
take_screenshot "05_date_list.png"

# Go back to Alphabet
tap_by_id "chipAlphabetical"
sleep 1

# 5. Playlists
launch_activity "PlaylistActivity"
sleep 1
take_screenshot "06_all_playlists.png"

# 6. Playlist Details - try to tap on first playlist if exists
adb shell uiautomator dump /sdcard/ui_dump.xml > /dev/null 2>&1
sleep 0.5
# Try clicking on the first playlist item in the RecyclerView
HAS_PLAYLIST=$(adb shell cat /sdcard/ui_dump.xml | grep -c "resource-id=\"${PKG}:id/playlistName\"" || true)
if [ "$HAS_PLAYLIST" -gt 0 ]; then
    tap_by_id "playlistName"
    sleep 1
    take_screenshot "07_playlist_view.png"

    # 7. Edit Playlist Songs (Selection) - look for add/edit button
    # Try the FAB or edit button
    tap_by_id "addSongBtn" 2>/dev/null || tap_by_id "editBtn" 2>/dev/null || tap_by_id "shuffleBtn" 2>/dev/null || warn "Could not find add songs button"
    sleep 1

    # Check if SelectionActivity opened
    CURRENT=$(adb shell dumpsys activity activities | grep "mResumedActivity" | head -1)
    if echo "$CURRENT" | grep -q "SelectionActivity"; then
        take_screenshot "08_edit_playlist_songs.png"
        go_back
    else
        warn "SelectionActivity not reached, taking current screen"
        take_screenshot "08_edit_playlist_songs.png"
    fi
    go_back
else
    warn "No playlists found. Screenshots 07 and 08 will need manual creation."
    take_screenshot "07_playlist_view.png"
    take_screenshot "08_edit_playlist_songs.png"
fi

# 8. Favorites
launch_activity "FavouriteActivity"
sleep 1
take_screenshot "09_favourites.png"

# 9. Settings
launch_activity "SettingsActivity"
sleep 1
take_screenshot "10_settings.png"

# 10. Listening History
launch_activity "AuditionHistoryActivity"
sleep 1
take_screenshot "11_listening_history.png"

echo ""
echo "--- Phase 2: Light Theme Screenshot ---"
echo ""

# Switch to light theme
set_theme 1
set_language "en"
restart_app

# 11. Light Theme - Main Screen
sleep 1
take_screenshot "02_light_theme.png"

echo ""
echo "--- Phase 3: Language Screenshots ---"
echo ""

# 12. Russian language
set_theme 0
set_language "ru"
restart_app
sleep 1
take_screenshot "12_russian.png"

# 13. English language
set_language "en"
restart_app
sleep 1
take_screenshot "13_english.png"

# Cleanup
adb shell rm -f /sdcard/ui_dump.xml 2>/dev/null

echo ""
echo "============================================"
echo "  All screenshots saved to ${SCREENSHOT_DIR}/"
echo "============================================"
echo ""
echo "Files created:"
ls -la "${SCREENSHOT_DIR}/"
echo ""
log "Done! Now updating README.md..."
