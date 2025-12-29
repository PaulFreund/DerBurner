#!/usr/bin/env bash
set -euo pipefail

REPO_ROOT="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
cd "$REPO_ROOT"

if [[ "$REPO_ROOT" == /mnt/* ]]; then
  echo "Note: building from $REPO_ROOT (Windows mount) may be slow in WSL. Consider copying the repo into ~/" >&2
fi

if [[ ! -f "./gradlew" ]]; then
  echo "ERROR: ./gradlew not found. Run this script from the repo root." >&2
  exit 1
fi
if [[ ! -x "./gradlew" ]]; then
  chmod +x ./gradlew
fi

sdk_candidate="${ANDROID_SDK_ROOT:-}"
if [[ -z "$sdk_candidate" ]]; then
  sdk_candidate="${ANDROID_HOME:-}"
fi
if [[ -z "$sdk_candidate" && -d "$HOME/Android/Sdk" ]]; then
  sdk_candidate="$HOME/Android/Sdk"
fi
if [[ -z "$sdk_candidate" && -d "$HOME/android-sdk" ]]; then
  sdk_candidate="$HOME/android-sdk"
fi

if [[ -z "$sdk_candidate" || ! -d "$sdk_candidate" ]]; then
  echo "ERROR: Android SDK not configured for this environment." >&2
  echo "Set ANDROID_SDK_ROOT (recommended) or ANDROID_HOME, or install the SDK into $HOME/Android/Sdk." >&2
  exit 1
fi

# In a dual Windows+WSL setup, the project root is typically shared (e.g. /mnt/d/...).
# local.properties cannot be shared because its sdk.dir is OS-specific, so we never rewrite it here.
# Instead, we set ANDROID_SDK_ROOT/ANDROID_HOME for this process, and let Android Studio manage
# local.properties on Windows.
export ANDROID_SDK_ROOT="$sdk_candidate"
export ANDROID_HOME="$sdk_candidate"

if [[ -f "local.properties" ]]; then
  sdk_dir_line="$(grep -m1 '^sdk.dir=' local.properties 2>/dev/null || true)"
  sdk_dir_raw="${sdk_dir_line#sdk.dir=}"
  sdk_dir_unescaped="${sdk_dir_raw//\\\\/\\}"

  if [[ -n "$sdk_dir_line" && ! -d "$sdk_dir_unescaped" ]]; then
    echo "Note: local.properties sdk.dir is not valid in this environment; using ANDROID_SDK_ROOT=$ANDROID_SDK_ROOT" >&2
  fi
else
  echo "Note: local.properties missing; using ANDROID_SDK_ROOT=$ANDROID_SDK_ROOT" >&2
fi

if [[ $# -eq 0 ]]; then
  set -- :app:assembleDebug
fi

echo "Running: ./gradlew $*" >&2
exec ./gradlew --no-daemon "$@"
