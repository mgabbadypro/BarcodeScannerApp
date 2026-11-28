# بناء APK مجاناً عبر GitHub Actions

هذا الدليل يشرح كيف تحصل على ملف **APK جاهز للتثبيت** دون تثبيت Android Studio أو أي أدوات على جهازك - يتم البناء في السحابة مجاناً!

---

## 🚀 الخطوات (5 دقائق فقط):

### 1. إنشاء حساب GitHub (إذا لم يكن لديك)
- اذهب إلى: https://github.com/signup
- أنشئ حساب مجاني

### 2. إنشاء مستودع (Repository) جديد
1. اضغط على **+** في الزاوية العلوية اليمنى → **New repository**
2. اسم المستودع: `BarcodeScannerApp` (أو أي اسم)
3. اجعله **Public** (مجاني بالكامل) أو Private
4. **لا** تحدد README أو .gitignore أو License (المشروع جاهز)
5. اضغط **Create repository**

### 3. رفع ملفات المشروع
**الطريقة الأسهل - عبر المتصفح:**
1. في صفحة المستودع الجديد، اضغط **uploading an existing file**
2. اسحب **محتويات مجلد BarcodeScannerApp** (وليس المجلد نفسه) إلى المتصفح
   - تأكد من وجود ملف `.github` في الجذر
3. اكتب رسالة commit: `Initial commit - Barcode Scanner App`
4. اضغط **Commit changes**

**أو عبر سطر الأوامر (إذا تعرف Git):**
```bash
cd BarcodeScannerApp
git init
git add .
git commit -m "Initial commit - Barcode Scanner App"
git branch -M main
git remote add origin https://github.com/YOUR_USERNAME/BarcodeScannerApp.git
git push -u origin main
```

### 4. تفعيل GitHub Actions
1. اذهب إلى تبويب **Actions** في المستودع
2. إذا ظهرت رسالة "Workflows aren't being run..." اضغط **I understand my workflows, go ahead and enable them**

### 5. بدء البناء!
**الطريقة التلقائية:** البناء سيبدأ تلقائياً عند كل Push

**الطريقة اليدوية (أسرع للاختبار):**
1. في تبويب **Actions** اختر **Build APK** من القائمة اليسرى
2. اضغط **Run workflow** → **Run workflow** (اختر branch main)
3. انتظر 3-5 دقائق...

---

## 📥 تحميل APK الجاهز

### بعد انتهاء البناء (أيقونة خضراء ✅):
1. ادخل على الـ workflow المنفذ (اضغط على اسمه)
2. في أسفل الصفحة تحت **Artifacts** ستجد:
   - `barcode-scanner-debug-apk` ← **هذا هو الملف اللي تحتاجه**
3. اضغط عليه للتحميل (سيحمل ملف ZIP)
4. افتح الـ ZIP وستجد `app-debug.apk`

### أو من صفحة الـ Releases (إذا عملت Tag):
1. اذهب إلى **Releases** في الجانب الأيمن
2. ستجد الإصدار مع APK مرفق

---

## 🎯 نصائح مهمة:

| النقطة | التفاصيل |
|----------|-----------|
| **مجاني بالكامل** | GitHub Actions يعطي 2000 دقيقة/شهر مجاناً للمستودعات العامة |
| **APK Debug** | موقع للتجربة، موقع بـ "Debug" في الاسم، قابل للتثبيت مباشرة |
| **APK Release** | غير موقع (Unsigned) - تحتاج توقيعه للنشر على متجر Play |
| **صلاحية Artifact** | रहता 30 يوم (محدد في الـ workflow) |
| **إعادة البناء** | أي تعديل على الكود → Push → بناء تلقائي جديد |

---

## 🔧 استكشاف الأخطاء:

### البناء يفشل؟
1. تحقق من تبويب **Actions** → اضغط على الـ workflow الفاشل
2. اضغط على خطوة `Build Debug APK` لرؤية اللوجز
3. أسباب شائعة:
   - خطأ في كود Kotlin (Syntax error)
   - مشكلة في ملفات الموارد (XML)
   - نسيان ملف `.github/workflows/build-apk.yml`

### لا يظهر Artifact؟
- تأكد أن البناء نجح (أيقونة خضراء)
- قد يستغرق دقيقة بعد انتهاء الخطوة الأخيرة

### تريد APK موقع للنشر؟
- تحتاج إنشاء **Keystore** وإضافته كـ **GitHub Secret**
- ثم تعديل الـ workflow لتوقيع الـ Release APK

---

## 📱 تثبيت APK على الهاتف:

1. انقل ملف `app-debug.apk` لهاتفك (بلوتوث، كابل، إيميل، Telegram، إلخ)
2. افتح الملف من مدير الملفات
3. إذا ظهرت "Install unknown apps" → فعّل الإذن للمصدر (Chrome، Files، إلخ)
4. اضغط **Install** → **Open**

---

## 🎉 تم!
الآن لديك تطبيق ماسح باركود يعمل على هاتفك دون تثبيت أي أدوات تطوير!

---

## 📞 تحتاج مساعدة؟
- راجع **Actions logs** للتفاصيل
- تأكد من رفع **جميع الملفات** بما فيها مجلد `.github`
- جرب عمل **Commit** صغير (تعديل في README) لتحفيز بناء جديد