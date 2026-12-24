#!/usr/bin/env bash
# Goes back to the version that ran before the last successful deployment, or to a given tag.
# Usage: rollback.sh [image tag [image registry]]
set -euo pipefail
# shellcheck source=lib.sh
source "$(dirname "$0")/lib.sh"

if [[ $# -gt 0 ]]; then
  exec deploy/scripts/deploy.sh "$@"
fi
previous=$(sed -n 's/^[^ ]* deployed .*(before: \([^ ]*\) \([^)]*\))$/\2 \1/p' deploy/history.log 2> /dev/null | tail -n 1)
if [[ -z $previous ]]; then
  echo "deploy/history.log has no earlier version; pass the image tag." >&2
  exit 1
fi
read -r tag registry <<< "$previous"
exec deploy/scripts/deploy.sh "$tag" "$registry"
