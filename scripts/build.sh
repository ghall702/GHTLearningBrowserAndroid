#!/usr/bin/env bash
# Build the release APK into dist/. Run fetch.sh and apply.sh first.
#
# Without a keystore the APK is signed with this machine's debug key: fine for
# testing, but not for distribution. To sign properly set GHT_KEYSTORE,
# GHT_KEY_ALIAS and GHT_KEYSTORE_PASS.
source "$(dirname "${BASH_SOURCE[0]}")/common.sh"
cd "$SRC"
./mach --no-interactive build
# Gradle caches the build folder but does not notice when GHT_TARGET changes,
# and would silently build for the previous processor type.
rm -rf .gradle/mach-environment-cache .gradle/configuration-cache
./mach gradle fenix:assembleRelease

outputs=(objdir-ght-*/gradle/build/mobile/android/fenix/app/outputs/apk/release/*.apk)
mkdir -p "$ROOT/dist"
version="$(cat mobile/android/version.txt)"
for apk in "${outputs[@]}"; do
  abi="$(basename "$apk" .apk | sed -E 's/^(app|fenix)-//; s/-release.*$//')"
  out="$ROOT/dist/ght-learning-browser-$version-$abi.apk"
  cp "$apk" "$out"
  if [ -n "${GHT_KEYSTORE:-}" ]; then
    signer="$(ls "$MOZBUILD_STATE_PATH"/android-sdk-*/build-tools/*/apksigner | sort -V | tail -1)"
    "$signer" sign --ks "$GHT_KEYSTORE" --ks-key-alias "$GHT_KEY_ALIAS" --ks-pass env:GHT_KEYSTORE_PASS "$out"
  fi
  echo "Built $out"
done
