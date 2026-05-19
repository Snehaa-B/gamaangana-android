#!/usr/bin/env bash
# Forward phone localhost:3000 → Mac localhost:3000 (USB debugging).
# Then set dev.server.host=127.0.0.1 in android/local.properties and rebuild.
set -e
adb reverse tcp:3000 tcp:3000
echo "OK: device can reach backend at http://127.0.0.1:3000/"
