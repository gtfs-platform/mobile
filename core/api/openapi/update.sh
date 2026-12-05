#!/bin/bash
# Refreshes the spec snapshot the API client is generated from, taking it from a running backend.
# Usage: core/api/openapi/update.sh            (backend at http://localhost:8080)
#        GTFS_API_BASE_URL=https://... core/api/openapi/update.sh
set -euo pipefail

base_url="${GTFS_API_BASE_URL:-http://localhost:8080}"
cd "$(dirname "$0")"

# Keys are sorted so the diff of a refresh shows only what changed in the API.
curl -fsS "$base_url/v3/api-docs" |
  python3 -I -c 'import json, sys; json.dump(json.load(sys.stdin), sys.stdout, ensure_ascii=False, indent=2, sort_keys=True); print()' \
    > gtfs-api.json.tmp
mv gtfs-api.json.tmp gtfs-api.json
echo "Updated $(pwd)/gtfs-api.json from $base_url"
