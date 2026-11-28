# تعليمات بناء تطبيق ماسح الباركود

## المتطلبات
- Android Studio (أحدث إصدار)
- JDK 17 أو أحدث
- Android SDK API Level 34
- جهاز Android أو محاكي للاختبار

## خطوات البناء

### 1. فتح المشروع في Android Studio
1. افتح Android Studio
2. اختر "Open an existing project"
3. اختر مجلد `BarcodeScannerApp`

### 2. مزامنة Gradle
- انتظر حتى تكتمل مزامنة Gradle (قد يستغرق بضع دقائق في المرة الأولى)

### 3. بناء APK
#### خيار أ: بناء APK للتصحيح (Debug)
```
Build → Build Bundle(s) / APK(s) → Build APK(s)
```
سيجد الملف في: `app/build/outputs/apk/debug/app-debug.apk`

#### خيار ب: بناء APK للإصدار (Release)
```
Build → Generate Signed Bundle / APK → APK → Next
```
اختر keystore أو أنشئ واحداً جديداً، ثم اختر `release` و `V1 (Jar Signature)` و `V2 (Full APK Signature)`

### 4. تثبيت التطبيق على الجهاز
#### عبر ADB:
```bash
adb install app/build/outputs/apk/debug/app-debug.apk
```

#### أو مباشرة من Android Studio:
- اضغط على زر "Run" (الأخضر) مع توصيل الجهاز

## هيكل المشروع
```
BarcodeScannerApp/
├── app/
│   ├── src/main/
│   │   ├── java/com/example/barcodescanner/
│   │   │   ├── MainActivity.kt          # شاشة المسح الرئيسية
│   │   │   ├── ResultActivity.kt        # شاشة عرض النتائج
│   │   │   ├── ScannerOverlayView.kt    # واجهة المسح المخصصة
│   │   │   └── model/
│   │   │       └── BarcodeResult.kt     # نموذج بيانات الباركود
│   │   ├── res/
│   │   │   ├── layout/
│   │   │   │   ├── activity_main.xml
│   │   │   │   └── activity_result.xml
│   │   │   ├── drawable/                # الأيقونات والرسومات
│   │   │   ├── values/
│   │   │   │   ├── strings.xml
│   │   │   │   ├── colors.xml
│   │   │   │   └── themes.xml
│   │   │   ├── anim/                    # حركات الانتقال
│   │   │   ├── mipmap-*                 # أيقونات التطبيق
│   │   │   └── xml/                     # إعدادات النسخ الاحتياطي
│   │   └── AndroidManifest.xml
│   ├── build.gradle.kts
│   └── proguard-rules.pro
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
└── gradle/wrapper/gradle-wrapper.properties
```

## الميزات
- ✅ مسح جميع أنواع الباركود الشائعة (QR Code, EAN-13, UPC-A, Code 128, إلخ)
- ✅ واجهة عربية كاملة مع دعم RTL
- ✅ مسح فوري وتلقائي
- ✅ عرض البيانات الكاملة (النص الخام، البيانات المنسقة، النقاط الزاوية)
- ✅ تحليل ذكي للبيانات (روابط، أرقام هواتف، إيميلات، واي فاي، جهات اتصال، أحداث تقويم، إلخ)
- ✅ نسخ ومشاركة النتائج
- ✅ فلاش وكاميرا أمامية/خلفية
- ✅ واجهة Material Design 3 حديثة
- ✅ حركات انتقال سلسة

## الأذونات المطلوبة
- `CAMERA` - للوصول للكاميرا
- `FLASHLIGHT` - للتحكم في الفلاش
- `VIBRATE` - للاهتزاز عند المسح الناجح

## التقنيات المستخدمة
- **Kotlin** - لغة البرمجة
- **CameraX** - للوصول للكاميرا
- **Google ML Kit Barcode Scanning** - للتعرف على الباركود
- **Material Design 3** - لواجهة المستخدم
- **Coroutines** - للعمليات غير المتزامنة

## استكشاف الأخطاء
### الكاميرا لا تعمل
- تأكد من منح إذن الكاميرا
- جرب إعادة تشغيل التطبيق
- تأكد من أن الجهاز يدعم الكاميرا

### المسح لا ينجح
- تأكد من إضاءة جيدة
- أمسك الهاتف بثبات
- تأكد من أن الباركود داخل إطار المسح

### خطأ في البناء
- تأكد من اتصال الإنترنت (لتحميل التبعيات)
- جرب: `File → Invalidate Caches / Restart`
- تأكد من إصدار JDK 17+

## الترخيص
هذا المشروع مفتوح المصدر ومتاح للاستخدام الشخصي والتجاري.