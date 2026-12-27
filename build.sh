#!/usr/bin/env bash
set -euo pipefail
sdk="${ANDROID_HOME:-${ANDROID_SDK_ROOT:?Set ANDROID_HOME to the Android SDK}}"
bt="$sdk/build-tools/35.0.0"
api="$sdk/platforms/android-35/android.jar"
temp=$(mktemp -d)
trap 'rm -rf "$temp"' EXIT
mkdir -p out "$temp/classes" "$temp/dex" "$temp/tests"
javac -encoding UTF-8 -d "$temp/tests" src/app/knight/{Vision,Chess,Session}.java tests/Checks.java
java -ea -cp "$temp/tests" app.knight.Checks
"$bt/aapt2" compile --dir res -o "$temp/res.zip"
"$bt/aapt2" link -I "$api" --manifest AndroidManifest.xml -o "$temp/base.apk" "$temp/res.zip"
javac -encoding UTF-8 -source 8 -target 8 -bootclasspath "$api" -d "$temp/classes" src/app/knight/*.java
"$bt/d8" --min-api 30 --lib "$api" --output "$temp/dex" "$temp/classes/app/knight/"*.class
(cd "$temp/dex" && zip -q -0 "$temp/base.apk" classes.dex)
"$bt/zipalign" -f 4 "$temp/base.apk" "$temp/aligned.apk"
export SIGN_PASS="$(openssl rand -hex 26)"
keytool -genkeypair -keystore "$temp/sign.p12" -storetype PKCS12 -alias knight -keyalg RSA -keysize 3072 -validity 10000 -dname 'CN=Knight Training' -storepass:env SIGN_PASS -noprompt
"$bt/apksigner" sign --ks "$temp/sign.p12" --ks-pass env:SIGN_PASS --out out/Knight.apk "$temp/aligned.apk"
"$bt/apksigner" verify --verbose --print-certs out/Knight.apk
"$bt/zipalign" -c 4 out/Knight.apk
"$bt/aapt2" dump badging out/Knight.apk
unzip -tq out/Knight.apk
sha256sum out/Knight.apk
