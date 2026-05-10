#!/usr/bin/env bash
set -euo pipefail

strict_mode="${APPFACTORY_REQUIRE_EMULATOR_SMOKE:-${APPFACTORY_UI_SMOKE_STRICT:-0}}"

log() {
  printf '%s\n' "$*"
}

if ! command -v adb >/dev/null 2>&1; then
  if [ "$strict_mode" = "1" ]; then
    log "UI smoke failed: adb not found on PATH."
    exit 1
  fi
  log "UI smoke skipped: adb not found on PATH."
  exit 0
fi

serial="$(adb devices | awk 'NR > 1 && $2 == "device" { print $1; exit }')"
if [ -z "$serial" ]; then
  if [ "$strict_mode" = "1" ]; then
    log "UI smoke failed: no running adb device."
    exit 1
  fi
  log "UI smoke skipped: no running adb device."
  exit 0
fi

log "UI smoke using device: $serial"
./gradlew :apps:template-app:app:connectedDebugAndroidTest
