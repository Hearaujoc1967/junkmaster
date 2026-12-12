#!/data/data/com.termux/files/usr/bin/bash
set -euo pipefail
cd "$(dirname "$0")"
SDK="$HOME/android-sdk"
for p in openjdk-17 aapt2 android-tools curl unzip; do
  dpkg -s "$p" >/dev/null 2>&1 || pkg install -y "$p"
done
if [ ! -x "$SDK/cmdline-tools/latest/bin/sdkmanager" ]; then
  R=https://dl.google.com/android/repository
  Z=$(curl -fsSL $R/repository2-3.xml | grep -o 'commandlinetools-linux-[0-9]*_latest\.zip' | sort -t- -k3 -n | tail -n1)
  T=$(mktemp -d)
  curl -fL "$R/$Z" -o "$T/c.zip"
  unzip -q "$T/c.zip" -d "$T"
  mkdir -p "$SDK/cmdline-tools"
  mv "$T/cmdline-tools" "$SDK/cmdline-tools/latest"
fi
SM="$SDK/cmdline-tools/latest/bin/sdkmanager"
yes | "$SM" --licenses >/dev/null || true
"$SM" "platforms;android-36" "build-tools;35.0.0"
[ -f local.properties ] || echo "sdk.dir=$SDK" > local.properties
G="$HOME/.gradle/gradle.properties"
mkdir -p "$HOME/.gradle"
if ! grep -q aapt2FromMavenOverride "$G" 2>/dev/null; then
  [ -f "$G" ] && cp "$G" "$G.bak"
  printf '\nandroid.aapt2FromMavenOverride=%s/bin/aapt2\n' "$PREFIX" >> "$G"
fi
echo "Listo. Compila con: ./gradlew assembleDebug"
