#!/usr/bin/env sh
set -eu
if ! command -v gradle >/dev/null 2>&1; then
  echo "Gradle is required. Install Gradle 8.7+ and Android SDK Platform 35, then rerun." >&2
  exit 1
fi
gradle assembleDebug
