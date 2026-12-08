#!/bin/sh
SCRIPT_DIR="$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)"
chmod +x "$SCRIPT_DIR/android/gradlew" 2>/dev/null || true
"$SCRIPT_DIR/android/gradlew" -p "$SCRIPT_DIR/android" "$@"
STATUS=$?
if [ "$STATUS" -eq 0 ] && [ -d "$SCRIPT_DIR/android/app/build/outputs/apk" ]; then
  mkdir -p "$SCRIPT_DIR/app/build/outputs"
  cp -rf "$SCRIPT_DIR/android/app/build/outputs/apk" "$SCRIPT_DIR/app/build/outputs/"
fi
exit "$STATUS"
