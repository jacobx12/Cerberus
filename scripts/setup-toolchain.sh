#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
jdk="${JAVA_HOME:-}"
if [[ -z "$jdk" && -x tc/jdk/bin/javac ]]; then jdk="$(readlink -f tc/jdk)"; fi
if [[ -z "$jdk" ]]; then jdk="$(dirname "$(dirname "$(readlink -f "$(command -v javac)")")")"; fi
sdk="${ANDROID_SDK_ROOT:-${ANDROID_HOME:-}}"
if [[ -z "$sdk" && -d tc/sdk ]]; then sdk="$(readlink -f tc/sdk)"; fi
[[ -x "$jdk/bin/javac" ]] || { echo "Set JAVA_HOME to JDK 21."; exit 1; }
[[ -d "$sdk" ]] || { echo "Set ANDROID_SDK_ROOT to an installed Android SDK."; exit 1; }
mkdir -p tc/jars
[[ -e tc/jdk ]] || ln -s "$jdk" tc/jdk
[[ -e tc/sdk ]] || ln -s "$sdk" tc/sdk
if [[ ! -f tc/sdk/platforms/android-34/android.jar || ! -x tc/sdk/build-tools/34.0.0/d8 ]]; then
  manager="$(command -v sdkmanager || true)"
  if [[ -z "$manager" ]]; then manager="$sdk/cmdline-tools/latest/bin/sdkmanager"; fi
  [[ -x "$manager" ]] || { echo "Install Android SDK command-line tools first."; exit 1; }
  "$manager" --sdk_root="$sdk" "platforms;android-34" "build-tools;34.0.0"
fi
central=https://repo.maven.apache.org/maven2
google=https://dl.google.com/dl/android/maven2
fetch(){
  local path="$1" file="${1##*/}"
  [[ -f "tc/jars/$file" ]] && return 0
  curl --fail --silent --show-error --location --proto '=https' --proto-redir '=https' --retry 2 -o "tc/jars/$file.tmp" "$2/$path"
  mv "tc/jars/$file.tmp" "tc/jars/$file"
}
fetch com/google/code/gson/gson/2.10/gson-2.10.jar "$central"
fetch com/android/tools/smali/smali-dexlib2/3.0.3/smali-dexlib2-3.0.3.jar "$google"
fetch com/google/guava/guava/31.1-jre/guava-31.1-jre.jar "$central"
fetch com/google/guava/failureaccess/1.0.1/failureaccess-1.0.1.jar "$central"
fetch com/google/code/findbugs/jsr305/3.0.2/jsr305-3.0.2.jar "$central"
sha256sum -c dependencies.sha256
