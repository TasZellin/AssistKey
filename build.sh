#!/usr/bin/env bash
# Linux or WSL. Debug keys are private and never stored in this repository.
set -euo pipefail
cd "$(dirname "$0")"
: "${ANDROID_HOME:?Point ANDROID_HOME at the Android SDK}"
T="$ANDROID_HOME/build-tools/35.0.0"
A="$ANDROID_HOME/platforms/android-35/android.jar"
O="$(mktemp -d)"
trap 'rm -rf "$O"' EXIT
mkdir -p "$O/classes" "$O/gen" build
"$T/aapt2" compile --dir res -o "$O/res.zip"
"$T/aapt2" link -I "$A" --manifest AndroidManifest.xml --java "$O/gen" -o "$O/app.apk" "$O/res.zip"
sources=(java/*.java "$O"/gen/io/github/taszellin/assistkey/R.java)
if [[ -n "${ECJ_JAR:-}" ]]; then
    java -jar "$ECJ_JAR" -proc:none -1.8 -encoding UTF-8 -classpath "$A" -d "$O/classes" "${sources[@]}"
else
    javac -proc:none -source 8 -target 8 -encoding UTF-8 -classpath "$A" -d "$O/classes" "${sources[@]}"
fi
"$T/d8" --lib "$A" --min-api 26 --output "$O" "$O"/classes/io/github/taszellin/assistkey/*.class
(cd "$O" && zip -q app.apk classes.dex)
"$T/zipalign" -f 4 "$O/app.apk" "$O/aligned.apk"
if [[ -n "${KEYSTORE:-}" ]]; then
    signing=(--ks "$KEYSTORE")
    if [[ -n "${KS_PASS_FILE:-}" ]]; then signing+=(--ks-pass "file:$KS_PASS_FILE"); fi
else
    key="$HOME/.android/assistkey-debug.p12"
    if [[ ! -f "$key" ]]; then
        mkdir -p "$HOME/.android"
        (umask 077; keytool -genkeypair -keystore "$key" -storepass android -keypass android \
            -alias debug -keyalg RSA -keysize 2048 -validity 3650 -dname 'CN=Android Debug')
    fi
    signing=(--ks "$key" --ks-pass pass:android)
fi
out=build/AssistKey.apk
"$T/apksigner" sign "${signing[@]}" --v4-signing-enabled false --out "$out" "$O/aligned.apk"
"$T/zipalign" -c 4 "$out"
"$T/apksigner" verify --verbose --print-certs "$out"
python3 tests/check.py "$T/aapt2" "$out"
