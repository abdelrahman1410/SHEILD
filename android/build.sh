#!/usr/bin/env bash
# يبني ملف SHEILD.apk من ملفات الموقع الحالية.
# الاستخدام:  KS_PASS='كلمة السر' android/build.sh /path/to/sheild-release.jks
# المتطلبات (Ubuntu): openjdk, aapt, dalvik-exchange, zipalign, apksigner, android-sdk-platform-23
set -euo pipefail

KEYSTORE="${1:?ضع مسار ملف التوقيع sheild-release.jks}"
: "${KS_PASS:?ضع كلمة سر ملف التوقيع في المتغير KS_PASS}"

HERE="$(cd "$(dirname "$0")" && pwd)"
ROOT="$(dirname "$HERE")"
ANDROID_JAR="${ANDROID_JAR:-/usr/lib/android-sdk/platforms/android-23/android.jar}"
OUT="$HERE/build"

rm -rf "$OUT"
mkdir -p "$OUT/assets/www/fonts" "$OUT/classes" "$OUT/dex"

# 1) ملفات الموقع + الخط داخل التطبيق (يعمل بدون إنترنت)
cp "$ROOT/index.html" "$ROOT/logo-192.png" "$ROOT/logo-512.png" "$OUT/assets/www/"
cp "$HERE/fonts/"* "$OUT/assets/www/fonts/"
python3 - "$OUT/assets/www/index.html" <<'PY'
import sys
p = sys.argv[1]; s = open(p, encoding='utf-8').read()
old = '<link href="https://fonts.googleapis.com/css2?family=Cairo:wght@400;600;700;900&display=swap" rel="stylesheet">'
if s.count(old) != 1:
    sys.exit('Google Fonts link not found in index.html')
s = s.replace(old, '<link href="fonts/cairo.css" rel="stylesheet">')
open(p, 'w', encoding='utf-8').write(s)
PY

# 2) الكود
javac -encoding UTF-8 -source 8 -target 8 -Xlint:-options \
    -bootclasspath "$ANDROID_JAR" -d "$OUT/classes" \
    $(find "$HERE/src" -name '*.java')
dalvik-exchange --dex --min-sdk-version=21 --output="$OUT/dex/classes.dex" "$OUT/classes"

# 3) التجميع
aapt package -f -M "$HERE/AndroidManifest.xml" -S "$HERE/res" -A "$OUT/assets" \
    -I "$ANDROID_JAR" -F "$OUT/unsigned.apk" -0 arsc
(cd "$OUT/dex" && aapt add -f "$OUT/unsigned.apk" classes.dex >/dev/null)

# 4) المحاذاة والتوقيع
zipalign -f -p 4 "$OUT/unsigned.apk" "$OUT/aligned.apk"
apksigner sign --ks "$KEYSTORE" --ks-pass env:KS_PASS --out "$OUT/SHEILD.apk" "$OUT/aligned.apk"
apksigner verify "$OUT/SHEILD.apk"
echo "✅ $OUT/SHEILD.apk"
