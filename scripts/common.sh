# Shared settings, sourced by the other scripts.
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
source "$ROOT/config/upstream.env"
WORK="${GHT_WORK:-$ROOT/work}"
SRC="$WORK/firefox"
export MOZBUILD_STATE_PATH="${MOZBUILD_STATE_PATH:-$WORK/mozbuild}"
export MOZCONFIG="$ROOT/config/mozconfig"
# Take the prebuilt engine from exactly the pinned release.
export MOZ_ARTIFACT_REVISION="$FIREFOX_COMMIT"
export MACH_NO_TERMINAL_FOOTER=1
