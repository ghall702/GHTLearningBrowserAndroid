#!/usr/bin/env bash
# Reset the app source to upstream, then apply patches, artwork and renaming.
# WARNING: discards uncommitted edits under work/firefox/mobile/android.
source "$(dirname "${BASH_SOURCE[0]}")/common.sh"
cd "$SRC"
git checkout -q -f "$FIREFOX_COMMIT" -- mobile/android
for patch in "$ROOT"/patches/*.patch; do
  echo "Applying $(basename "$patch")"
  git apply --whitespace=nowarn "$patch"
done
cp -R "$ROOT/overlay/." "$SRC/"
python3 "$ROOT/tools/rebrand_strings.py" "$SRC" "$APP_NAME"
