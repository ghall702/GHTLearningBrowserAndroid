#!/usr/bin/env bash
# Download the pinned Firefox source, then the build tools and Android SDK.
# Installing the SDK accepts Google's Android SDK licences on your behalf.
source "$(dirname "${BASH_SOURCE[0]}")/common.sh"
mkdir -p "$MOZBUILD_STATE_PATH"
if [ ! -d "$SRC/.git" ]; then
  git -c advice.detachedHead=false clone --depth 1 --branch "$FIREFOX_TAG" "$FIREFOX_REPO" "$SRC"
elif [ "$(git -C "$SRC" rev-parse HEAD)" != "$FIREFOX_COMMIT" ]; then
  git -C "$SRC" fetch --depth 1 origin tag "$FIREFOX_TAG"
  git -C "$SRC" checkout -f --detach "$FIREFOX_TAG"
fi
actual="$(git -C "$SRC" rev-parse HEAD)"
if [ "$actual" != "$FIREFOX_COMMIT" ]; then
  echo "error: $FIREFOX_TAG is $actual, expected $FIREFOX_COMMIT" >&2
  exit 1
fi
cd "$SRC"
./mach --no-interactive bootstrap --application-choice mobile_android_artifact_mode --no-system-changes
./mach python python/mozboot/mozboot/android.py --artifact-mode --no-interactive
