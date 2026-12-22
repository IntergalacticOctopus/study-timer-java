#!/usr/bin/env bash
set -euo pipefail
mkdir -p reports
exec > >(tee reports/e2e.txt) 2>&1
id=$(docker run -d --rm -p 127.0.0.1::8080 "$1")
trap 'docker stop -t 2 "$id" >/dev/null || true' EXIT
address=$(docker port "$id" 8080/tcp)
python3 tests/e2e.py "http://$address"
