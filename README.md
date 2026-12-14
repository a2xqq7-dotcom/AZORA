# AZORA — مراقب الإنترنت والبطارية

تطبيق Android أصلي (Kotlin + Jetpack Compose) بتصميم Glassmorphism وواجهة عربية RTL.
لا يرسل أي بيانات إلى خوادم، ولا يطلب صلاحية الإنترنت.

## الرفع إلى GitHub من Termux
```bash
pkg install git
cd AZORA
git init
git add .
git commit -m "AZORA 1.0"
git branch -M main
git remote add origin https://github.com/<USERNAME>/AZORA.git
git push -u origin main      # استخدم Personal Access Token ككلمة مرور
```
بعد الرفع افتح تبويب **Actions** ← **Build AZORA APK** ← داخل التشغيل الناجح نزّل **AZORA-debug-apk** من قسم Artifacts، فك الضغط وثبّت `app-debug.apk`.

## بعد التثبيت
1. افتح التطبيق وامنح إذن الإشعارات.
2. من الرئيسية أو الإعدادات اضغط «منح الإذن» ← فعّل AZORA في «الوصول إلى بيانات الاستخدام».

## تغيير اسم المطوّر
عدّل `DEVELOPER_NAME` في `app/src/main/java/com/bluvo/azora/AppConfig.kt`.

## حدود Android (موثّقة داخل التطبيق)
- لا يمكن لتطبيق عادي قطع الإنترنت عند بلوغ الحد، فالميزة مراقبة وتنبيه فقط.
- لا توجد واجهة رسمية لاستهلاك البطارية لكل تطبيق؛ يعرض التطبيق مدة الاستخدام على الشاشة كمؤشر تقريبي.
- «فرض الإيقاف» يتم يدوياً من صفحة معلومات التطبيق في النظام.
- فحص الخلفية كل 15 دقيقة تقريباً (حد WorkManager).
- أقل إصدار مدعوم: Android 10 (API 29).

## إضافة الإنجليزية لاحقاً
انسخ `res/values/strings.xml` إلى `res/values-en/strings.xml` وترجمه، ثم اجعل اتجاه الواجهة في `ui/theme/Theme.kt` يتبع لغة الجهاز.
