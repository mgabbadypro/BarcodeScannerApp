@echo off
chcp 65001 >nul
echo ==========================================
echo    بناء تطبيق ماسح الباركود - Barcode Scanner
echo ==========================================
echo.

REM التحقق من وجود Java
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo [خطأ] Java غير مثبت أو غير مضاف للمسار (PATH)
    echo يرجى تثبيت JDK 17+ وإضافته للمتغيرات البيئية
    pause
    exit /b 1
)

echo [معلومات] تم العثور على Java:
java -version 2>&1 | findstr /r "version"
echo.

REM التحقق من وجود gradlew
if not exist "gradlew.bat" (
    echo [معلومات] إنشاء Gradle Wrapper...
    gradle wrapper --gradle-version 8.4
)

echo [بناء] بدء بناء APK (Debug)...
echo.

call gradlew.bat clean assembleDebug

if %errorlevel% equ 0 (
    echo.
    echo ==========================================
    echo [نجاح] تم بناء APK بنجاح!
    echo ==========================================
    echo.
    echo موقع الملف:
    echo app\build\outputs\apk\debug\app-debug.apk
    echo.
    echo يمكنك تثبيته عبر:
    echo adb install app\build\outputs\apk\debug\app-debug.apk
    echo.
) else (
    echo.
    echo ==========================================
    echo [خطأ] فشل في بناء APK
    echo ==========================================
    echo.
    echo يرجى مراجعة الأخطاء أعلاه
)

pause