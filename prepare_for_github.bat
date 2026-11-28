@echo off
chcp 65001 >nul
echo ==========================================
echo    تحضير المشروع لرفع على GitHub
echo ==========================================
echo.

REM التحقق من وجود الملفات الأساسية
if not exist ".github\workflows\build-apk.yml" (
    echo [خطأ] ملف workflow غير موجود!
    echo تأكد أنك في مجلد BarcodeScannerApp الصحيح
    pause
    exit /b 1
)

echo [معلومات] المشروع جاهز للرفع على GitHub
echo.
echo الخطوات:
echo 1. أنشئ مستودع جديد على GitHub (Public)
echo 2. ارفع محتويات هذا المجلد (وليس المجلد نفسه)
echo 3. اذهب لتبويب Actions وفعّل العمليات
echo 4. شغل Build APK يدوياً أو انتظر الـ Push التلقائي
echo 5. حمل APK من Artifacts بعد انتهاء البناء
echo.

echo ملفات مهمة للتأكد من رفعها:
dir /b .github
echo.
dir /b app\src\main\java\com\example\barcodescanner
echo.
echo build.gradle.kts
echo settings.gradle.kts
echo gradle.properties
echo gradlew.bat
echo.

echo [نصيحة] اسحب محتويات المجلد كاملاً لصفحة GitHub "uploading an existing file"
pause