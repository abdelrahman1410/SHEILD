# تطبيق SHEILD للأندرويد

نسخة الموقع كاملة داخل تطبيق أندرويد. تعمل بدون إنترنت، وروابط واتساب تفتح تطبيق واتساب مباشرة.

## إعادة بناء ملف APK بعد تعديل الموقع

على Ubuntu:

```bash
sudo apt-get install -y openjdk-21-jdk-headless aapt dalvik-exchange zipalign apksigner android-sdk-platform-23
KS_PASS='كلمة سر ملف التوقيع' android/build.sh /path/to/sheild-release.jks
```

الناتج: `android/build/SHEILD.apk`

- قبل كل إصدار جديد زوّد `android:versionCode` (و`versionName`) في `AndroidManifest.xml`، وإلا الموبايل هيرفض التحديث.
- **لازم** تستخدم نفس ملف التوقيع `sheild-release.jks` في كل إصدار، وإلا التحديث مش هيتسطب فوق النسخة القديمة.
- ممنوع رفع ملف التوقيع أو كلمة السر على GitHub (ملف `.gitignore` بيمنع ده).

الخط Cairo مرخّص بـ SIL Open Font License (`fonts/OFL.txt`).
