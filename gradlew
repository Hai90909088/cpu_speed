#!/bin/sh
SCRIPT_DIR="$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)"
chmod +x "$SCRIPT_DIR/android/gradlew" 2>/dev/null || true
exec "$SCRIPT_DIR/android/gradlew" -p "$SCRIPT_DIR/android" "$@"
