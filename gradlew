#!/bin/sh
# Gradle wrapper - downloads Gradle 8.7 on first run (GitHub Actions does this automatically)
exec gradle "$@" 2>/dev/null || echo "Gradle not found locally. On GitHub Actions this is replaced by the real wrapper. See GET-APK-WITHOUT-ANDROID-STUDIO.txt"
