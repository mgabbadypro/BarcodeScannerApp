#!/bin/bash
# Build script for Barcode Scanner App
# Usage: ./build_apk.sh

echo "=========================================="
echo "  Building Barcode Scanner App APK"
echo "=========================================="
echo

# Check for Java
if ! command -v java &> /dev/null; then
    echo "[ERROR] Java not found. Please install JDK 17+"
    exit 1
fi

echo "[INFO] Java version:"
java -version 2>&1 | head -n 1
echo

# Check for gradlew
if [ ! -f "./gradlew" ]; then
    echo "[INFO] Generating Gradle Wrapper..."
    gradle wrapper --gradle-version 8.4
    chmod +x gradlew
fi

echo "[BUILD] Starting Debug APK build..."
echo

./gradlew clean assembleDebug

if [ $? -eq 0 ]; then
    echo
    echo "=========================================="
    echo "[SUCCESS] APK built successfully!"
    echo "=========================================="
    echo
    echo "APK location:"
    echo "app/build/outputs/apk/debug/app-debug.apk"
    echo
    echo "To install on device:"
    echo "adb install app/build/outputs/apk/debug/app-debug.apk"
    echo
else
    echo
    echo "=========================================="
    echo "[ERROR] Build failed"
    echo "=========================================="
    echo
    echo "Please check the errors above"
    exit 1
fi