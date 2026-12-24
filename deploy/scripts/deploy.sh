#!/usr/bin/env bash
# Starts the given version, checks it, and goes back to the previous version if the check fails.
# Usage: deploy.sh <image tag> [image registry]     e.g. deploy.sh 3f2c1ab... ghcr.io/owner/library-management
set -euo pipefail
# shellcheck source=lib.sh
source "$(dirname "$0")/lib.sh"

new_tag=${1:?Usage: deploy.sh <image tag> [image registry]}
registry=${2:-$(env_value IMAGE_REGISTRY)}
old_tag=$(env_value IMAGE_TAG)
old_registry=$(env_value IMAGE_REGISTRY)
history=deploy/history.log
wait_seconds=${DEPLOY_WAIT_SECONDS:-300}

# Two deployments at the same time would overwrite each other's version.
exec 9> deploy/.lock
flock -n 9 || { echo "Another deployment is running." >&2; exit 1; }

use_version() {
  sed -i "s#^IMAGE_REGISTRY=.*#IMAGE_REGISTRY=$1#; s#^IMAGE_TAG=.*#IMAGE_TAG=$2#" .env
}

record() {
  echo "$(date -u +%FT%TZ) $1" | tee -a "$history"
}

# Only the containers whose image or settings changed are replaced.
start() {
  docker compose up -d --no-build --remove-orphans --wait --wait-timeout "$wait_seconds" \
    && deploy/scripts/smoke-test.sh
}

# Images are fetched first: a version that does not exist must not touch the running one.
if [[ ${SKIP_PULL:-false} != true ]]; then
  IMAGE_REGISTRY=$registry IMAGE_TAG=$new_tag docker compose pull --quiet
fi

use_version "$registry" "$new_tag"
if start; then
  record "deployed $registry $new_tag (before: $old_registry $old_tag)"
  exit 0
fi

record "FAILED $registry $new_tag, going back to $old_registry $old_tag"
docker compose ps --all
use_version "$old_registry" "$old_tag"
if start; then
  record "rolled back to $old_registry $old_tag"
else
  record "ROLLBACK FAILED for $old_registry $old_tag, manual action needed"
fi
# The deployment did not succeed, so the pipeline must turn red either way.
exit 1
