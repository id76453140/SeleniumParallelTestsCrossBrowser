#!/bin/sh
set -e

HUB_URL="${HUB_URL:-http://localhost:4444}"
EXPECTED_NODES="${EXPECTED_NODES:-1}"

echo "Waiting for Selenium Grid at ${HUB_URL} (nodes: ${EXPECTED_NODES})..."
i=0
until [ "$(curl -sf "${HUB_URL}/status" | grep -o '"availability": *"UP"' | wc -l)" -ge "${EXPECTED_NODES}" ]; do
  i=$((i+1))
  if [ "$i" -gt 60 ]; then
    echo "Grid is not ready after 120s"
    exit 1
  fi
  sleep 2
done
echo "Grid is ready"

exec mvn -B test -Dhub.url="${HUB_URL}" "$@"